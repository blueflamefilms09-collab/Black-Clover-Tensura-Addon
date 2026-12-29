package com.newuniverse.nusmp.skill;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.rules.MirenRules;
import com.newuniverse.nusmp.skill.summon.MirenEntities;
import com.newuniverse.nusmp.skill.summon.MirenEntity;
import com.newuniverse.nusmp.skill.summon.SummonBeast;
import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireCatalog;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Comparator;
import java.util.List;

/**
 * Miren, the Cardless (pack file 4): the server side of her three trials, her daily card duel and her card skins. Everything is decided here and kept per player (by UUID, in the player's own data under
 * {@code nusmp_miren}); the entity {@link MirenEntity} only fights. Trial 1 (before the Ultimate): beat her five Rank C creatures with at most five of your own followers; reward a free choice of one Rank B card. Trial 2
 * (half-grown book): Generals; reward passive 10 (Chain of Command) opens early. Trial 3 (mastered): her book is back, nine types; reward the Blank Card recipe (and two cards). Afterwards she sells card skins for
 * marks (earned in trials and duels) and gives one card duel a day (a real calendar day).
 *
 * <p>Settings (SERVER): {@code summonerMiren} (false = she is gone and nothing here runs), {@code summonerMirenWander} (false = she only comes by an admin's command). Admin (permission 2):
 * {@code /multiverse miren spawn|skip <n> [player]|reset trials|duel|skins|all|marks <n>|end|win|status}. Player commands (what the chat buttons run, each checks that she is near and the rules again):
 * {@code trial <n>}, {@code duel}, {@code pick <card>}, {@code skins}, {@code buy <n>}, {@code wear <n>}.
 *
 * <p>Cost (rule 11): nothing per tick for players without the book; a wanderer check once per 5 minutes per Summoner (one entity query); a fight is one entity, at most {@link MirenRules#MAX_FOES} creatures and
 * once-a-second followers check; chat lines only on a click.
 */
public final class MirenTrials {
    private MirenTrials() {}

    static final String K = "nusmp_miren", K_DONE = "done", K_DUEL = "duel", K_MARKS = "marks", K_SKINS = "skins", K_SKIN = "skin", K_PICK = "pick", K_MET = "met";
    private static final String CMD = "/multiverse miren ";

    // ---------------------------------------------------------------- the player's record
    private static CompoundTag rec(ServerPlayer p) {
        CompoundTag d = p.getPersistentData();
        if (!d.contains(K, 10)) d.put(K, new CompoundTag());
        return d.getCompound(K);
    }

    public static int doneMask(ServerPlayer p) { return rec(p).getInt(K_DONE); }

    /** Passive 10 (Chain of Command) opens early once trial 2 is won (read by {@link SummonerPassives}). */
    static boolean chainEarly(ServerPlayer p) { return NUConfig.summonerMiren() && MirenRules.done(rec(p).getInt(K_DONE), MirenRules.TRIAL_2); }

    /** Sets the skin the owner wears on a creature they call (once, when it is tracked). */
    static void applySkin(ServerPlayer owner, Mob mob) {
        if (!(mob instanceof SummonBeast b) || !NUConfig.summonerMiren()) return;
        CompoundTag r = owner.getPersistentData().getCompound(K);
        int skin = r.getInt(K_SKIN);
        if (skin > 0 && MirenRules.ownsSkin(r.getInt(K_SKINS), skin)) b.setSkin(skin);
    }

    /** A creature of hers is wanted only while Miren is alive and in a fight. */
    public static boolean foeWanted(SummonBeast b) {
        var d = b.getPersistentData();
        if (!d.hasUUID(MirenEntity.FOE_KEY) || !(b.level() instanceof ServerLevel lvl)) return true;
        return lvl.getEntity(d.getUUID(MirenEntity.FOE_KEY)) instanceof MirenEntity m && m.isAlive() && m.busy();
    }

    private record Who(boolean holds, boolean ultimate, double frac, boolean mastered) {}

    private static Who who(ServerPlayer p) {
        ManasSkillInstance inst = SummonerSkill.holder(p);
        if (inst == null || !(inst.getSkill() instanceof NUSkill n)) return new Who(false, false, 0, false);
        return new Who(true, n.tier(inst, p).ultimate(), NUSkill.masteryFrac(inst), inst.isMastered(p));
    }

    // ---------------------------------------------------------------- talking
    private static MutableComponent link(String label, String command, ChatFormatting color) {
        return Component.literal(label).withStyle(Style.EMPTY.withColor(color).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)));
    }

    private static void say(ServerPlayer p, String text) { p.sendSystemMessage(Component.literal("Miren: " + text).withStyle(ChatFormatting.LIGHT_PURPLE)); }

    private static String nice(String id) {
        String s = id.replace('_', ' ');
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /** Right-click on her: the menu of what she offers, as clickable lines. */
    public static void talk(ServerPlayer p, MirenEntity m) {
        if (!NUConfig.summonerMiren()) return;
        if (m.busy()) { say(p, m.challenger().equals(p.getUUID()) ? "Eyes on the cards, not on me." : "I am in the middle of a hand. Wait your turn."); return; }
        CompoundTag r = rec(p);
        Who w = who(p);
        if (!r.getBoolean(K_MET)) { r.putBoolean(K_MET, true); com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "miren.meet"); say(p, "Another book-bearer. I lost mine, so I paint my cards in the air. Show me what yours can do."); }
        else say(p, "Back for another hand?");
        int done = r.getInt(K_DONE);
        for (int t = 1; t <= MirenRules.TRIALS; t++) {
            String why = MirenRules.why(t, w.holds(), w.ultimate(), w.frac(), w.mastered(), done);
            String label = switch (t) { case 1 -> "Trial 1: five Rank C cards, five followers at most"; case 2 -> "Trial 2: my Generals"; default -> "Trial 3: my book is back"; };
            if (why.isEmpty()) p.sendSystemMessage(link("  [" + label + "]", CMD + "trial " + t, ChatFormatting.GOLD));
            else p.sendSystemMessage(Component.literal("  " + label + " - " + why).withStyle(ChatFormatting.DARK_GRAY));
        }
        if (done != 0 && w.holds()) {
            boolean ready = MirenRules.mayDuel(MirenRules.epochDay(System.currentTimeMillis()), r.getLong(K_DUEL));
            if (ready) p.sendSystemMessage(link("  [Card duel (once a day)]", CMD + "duel", ChatFormatting.AQUA));
            else p.sendSystemMessage(Component.literal("  Card duel - you had yours today.").withStyle(ChatFormatting.DARK_GRAY));
            p.sendSystemMessage(link("  [Card skins]", CMD + "skins", ChatFormatting.LIGHT_PURPLE));
        }
        if (r.getBoolean(K_PICK)) pickMenu(p);
        p.sendSystemMessage(Component.literal("  Marks: " + r.getInt(K_MARKS)).withStyle(ChatFormatting.GRAY));
    }

    private static MirenEntity nearest(ServerPlayer p) {
        List<MirenEntity> l = p.serverLevel().getEntitiesOfClass(MirenEntity.class, p.getBoundingBox().inflate(10.0), MirenEntity::isAlive);
        l.sort(Comparator.comparingDouble(e -> e.distanceToSqr(p)));
        return l.isEmpty() ? null : l.get(0);
    }

    // ---------------------------------------------------------------- starting a fight
    /** A trial (1..3) or, with {@code duel}, the daily duel. Returns whether a fight started. */
    static boolean begin(ServerPlayer p, int trial, boolean duel) {
        if (!NUConfig.summonerMiren()) { say(p, "I am not here."); return false; }
        MirenEntity m = nearest(p);
        if (m == null) { p.sendSystemMessage(Component.literal("Miren is not near you.").withStyle(ChatFormatting.GRAY)); return false; }
        if (m.busy()) { say(p, "I am in the middle of a hand."); return false; }
        CompoundTag r = rec(p);
        Who w = who(p);
        int done = r.getInt(K_DONE);
        if (duel) {
            if (!w.holds() || done == 0) { say(p, "Beat one of my trials first."); return false; }
            long today = MirenRules.epochDay(System.currentTimeMillis());
            if (!MirenRules.mayDuel(today, r.getLong(K_DUEL))) { say(p, "One duel a day. Come back tomorrow."); return false; }
            if (Summons.owned(p).size() > MirenRules.TRIAL_1_PLAYER_LIMIT) { say(p, "A duel is five followers at most. Recall some first."); return false; }
            r.putLong(K_DUEL, today);
            int best = MirenRules.done(done, 3) ? 3 : MirenRules.done(done, 2) ? 2 : 1;
            say(p, "Three cards each. Play!");
            m.startFight(p, best, MirenRules.duelRoster(done), true);
            return true;
        }
        String why = MirenRules.why(trial, w.holds(), w.ultimate(), w.frac(), w.mastered(), done);
        if (!why.isEmpty()) { say(p, why); return false; }
        if (trial == MirenRules.TRIAL_1 && Summons.owned(p).size() > MirenRules.TRIAL_1_PLAYER_LIMIT) { say(p, "Five followers at most for this trial. Recall some first."); return false; }
        say(p, switch (trial) { case 1 -> "Five Rank C cards against your five. Play!"; case 2 -> "My Generals take the field."; default -> "My book is back. All nine types. Do not blink."; });
        m.startFight(p, trial, MirenRules.roster(trial), false);
        return true;
    }

    /** Called every second of a fight: trial 1 and the duel hold the challenger to five followers; the newest ones beyond that are sent home. */
    public static void enforce(ServerPlayer p, MirenEntity m) {
        if (m.trial() != MirenRules.TRIAL_1 && !m.isDuel()) return;
        List<Mob> own = Summons.owned(p);
        if (own.size() <= MirenRules.TRIAL_1_PLAYER_LIMIT) return;
        own.sort(Comparator.comparingInt(Mob::getId));
        for (int i = MirenRules.TRIAL_1_PLAYER_LIMIT; i < own.size(); i++) own.get(i).discard();
        p.displayClientMessage(Component.literal("Five followers at most in this fight: the others went home."), true);
    }

    // ---------------------------------------------------------------- the ends
    /** The challenger won (her cards fell or she yielded). */
    public static void won(ServerPlayer p, MirenEntity m, int trial, boolean duel) {
        if (p == null) return;
        if (duel) {
            addMarks(p, MirenRules.marksForDuel());
            say(p, "Good hand. Two marks.");
            com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "miren.duel");
        } else reward(p, trial);
    }

    /** The challenger lost, left or fled. */
    public static void lost(ServerPlayer p, MirenEntity m, int trial, boolean duel, String why) {
        if (p != null) say(p, "fell".equals(why) ? "Down already? Try again when you are ready." : "Hand over. My cards go back in the air.");
    }

    /** Pays a trial's reward (also what the admin skip runs). */
    static void reward(ServerPlayer p, int trial) {
        CompoundTag r = rec(p);
        r.putInt(K_DONE, MirenRules.markDone(r.getInt(K_DONE), trial));
        addMarks(p, MirenRules.marksForTrial(trial));
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "miren.trial", String.valueOf(trial));
        switch (trial) {
            case MirenRules.TRIAL_1 -> { r.putBoolean(K_PICK, true); say(p, "You beat my five. Choose one Rank B card, any one."); pickMenu(p); }
            case MirenRules.TRIAL_2 -> {
                SummonerPassives.refresh(p);
                SummonerBlessings.refresh(p);
                say(p, "My Generals bow. Chain of Command is open to you now: if a King falls, a General takes the crown.");
            }
            case MirenRules.TRIAL_3 -> {
                var rm = p.getServer() == null ? null : p.getServer().getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "blank_card"));
                if (rm != null && rm.isPresent()) { java.util.List<net.minecraft.world.item.crafting.RecipeHolder<?>> l = new java.util.ArrayList<>(); l.add(rm.get()); p.awardRecipes(l); }
                for (int i = 0; i < 2; i++) {
                    ItemStack s = new ItemStack(com.newuniverse.nusmp.item.NUItems.BLANK_CARD.get());
                    if (!p.getInventory().add(s)) p.drop(s, false);
                }
                say(p, "You have earned the Blank Card's recipe: four magic stones, one empty card. Here are two to start.");
            }
            default -> { }
        }
    }

    private static void addMarks(ServerPlayer p, int n) { CompoundTag r = rec(p); r.putInt(K_MARKS, Math.max(0, Math.min(9999, r.getInt(K_MARKS) + n))); }

    // ---------------------------------------------------------------- the free Rank B card
    private static void pickMenu(ServerPlayer p) {
        int[] choices = MirenRules.rankBChoices(GrimoireCatalog.RANK, GrimoireCatalog.FUSIONS_FROM, GrimoireCatalog.FUSIONS_FROM);
        MutableComponent line = Component.literal("  Rank B: ").withStyle(ChatFormatting.GRAY);
        for (int i : choices) line.append(link("[" + nice(GrimoireCatalog.IDS[i]) + "] ", CMD + "pick " + GrimoireCatalog.IDS[i], ChatFormatting.GREEN));
        p.sendSystemMessage(line);
    }

    static boolean pick(ServerPlayer p, String id) {
        CompoundTag r = rec(p);
        if (!NUConfig.summonerMiren() || !r.getBoolean(K_PICK)) { p.sendSystemMessage(Component.literal("You have no card to choose.").withStyle(ChatFormatting.GRAY)); return false; }
        int i = GrimoireCatalog.index(id);
        if (i < 0 || i >= GrimoireCatalog.FUSIONS_FROM || GrimoireCatalog.RANK[i] != 6) { p.sendSystemMessage(Component.literal("That is not a Rank B card.").withStyle(ChatFormatting.GRAY)); return false; }
        r.putBoolean(K_PICK, false);
        GrimoireServer.addCard(p, id, 1);
        say(p, nice(id) + " is yours. Keep it close.");
        return true;
    }

    // ---------------------------------------------------------------- card skins
    static void skinsMenu(ServerPlayer p) {
        CompoundTag r = rec(p);
        if (r.getInt(K_DONE) == 0) { say(p, "Beat one of my trials first."); return; }
        int owned = r.getInt(K_SKINS), wearing = r.getInt(K_SKIN);
        p.sendSystemMessage(Component.literal("  Card skins (marks: " + r.getInt(K_MARKS) + "), worn by every creature you call from now on:").withStyle(ChatFormatting.GRAY));
        p.sendSystemMessage(link("  [No skin]", CMD + "wear 0", wearing == 0 ? ChatFormatting.GREEN : ChatFormatting.WHITE));
        for (int i = 1; i <= MirenRules.skinCount(); i++) {
            MirenRules.Skin s = MirenRules.skin(i);
            if (MirenRules.ownsSkin(owned, i)) p.sendSystemMessage(link("  [" + nice(s.id()) + (wearing == i ? "] (worn)" : "] wear"), CMD + "wear " + i, wearing == i ? ChatFormatting.GREEN : ChatFormatting.WHITE));
            else p.sendSystemMessage(link("  [" + nice(s.id()) + "] buy for " + s.price() + " marks", CMD + "buy " + i, r.getInt(K_MARKS) >= s.price() ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY));
        }
    }

    static boolean buy(ServerPlayer p, int index) {
        CompoundTag r = rec(p);
        if (!NUConfig.summonerMiren() || nearest(p) == null) { p.sendSystemMessage(Component.literal("Miren is not near you.").withStyle(ChatFormatting.GRAY)); return false; }
        if (r.getInt(K_DONE) == 0) { say(p, "Beat one of my trials first."); return false; }
        if (!MirenRules.mayBuy(r.getInt(K_MARKS), r.getInt(K_SKINS), index)) { say(p, "You cannot buy that one."); return false; }
        r.putInt(K_MARKS, r.getInt(K_MARKS) - MirenRules.skin(index).price());
        r.putInt(K_SKINS, MirenRules.withSkin(r.getInt(K_SKINS), index));
        r.putInt(K_SKIN, index);
        say(p, "The " + MirenRules.skin(index).id() + " skin is yours, and you are wearing it.");
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "miren.skin");
        return true;
    }

    static boolean wear(ServerPlayer p, int index) {
        CompoundTag r = rec(p);
        if (!MirenRules.mayWear(r.getInt(K_SKINS), index)) { say(p, "You do not own that skin."); return false; }
        r.putInt(K_SKIN, index);
        say(p, index == 0 ? "Plain cards again." : "The " + MirenRules.skin(index).id() + " skin it is. It shows on creatures you call from now on.");
        return true;
    }

    // ---------------------------------------------------------------- she comes by
    /** Once every five minutes for a Summoner (called from the player tick): maybe Miren walks up, 14 blocks away, on the surface. */
    static void wander(ServerPlayer p) {
        if (!NUConfig.summonerMiren() || !NUConfig.summonerMirenWander() || SummonerSkill.holder(p) == null) return;
        ServerLevel lvl = p.serverLevel();
        if (lvl.dimension() != Level.OVERWORLD || p.getRandom().nextDouble() >= MirenRules.WANDER_CHANCE) return;
        if (!lvl.getEntitiesOfClass(MirenEntity.class, p.getBoundingBox().inflate(64.0)).isEmpty()) return;
        double a = p.getRandom().nextDouble() * Math.PI * 2;
        int x = Mth.floor(p.getX() + Math.cos(a) * 14), z = Mth.floor(p.getZ() + Math.sin(a) * 14);
        if (!lvl.hasChunkAt(new BlockPos(x, 64, z))) return;
        int y = lvl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (Math.abs(y - p.getY()) > 8) return;
        MirenEntity m = MirenEntities.MIREN.get().create(lvl);
        if (m == null) return;
        m.moveTo(x + 0.5, y, z + 0.5, p.getYRot() + 180f, 0f);
        if (!lvl.noCollision(m)) return;
        if (lvl.addFreshEntity(m)) p.sendSystemMessage(Component.literal("A painted card drifts down beside you. Miren, the Cardless, waits nearby.").withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    // ---------------------------------------------------------------- commands
    private static boolean player(CommandSourceStack s) { return s.getEntity() instanceof ServerPlayer; }

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("miren")
                .then(Commands.literal("trial").then(Commands.argument("n", IntegerArgumentType.integer(1, MirenRules.TRIALS)).executes(c -> player(c.getSource()) && begin((ServerPlayer) c.getSource().getEntity(), IntegerArgumentType.getInteger(c, "n"), false) ? 1 : 0)))
                .then(Commands.literal("duel").executes(c -> player(c.getSource()) && begin((ServerPlayer) c.getSource().getEntity(), 0, true) ? 1 : 0))
                .then(Commands.literal("pick").then(Commands.argument("card", StringArgumentType.word()).executes(c -> player(c.getSource()) && pick((ServerPlayer) c.getSource().getEntity(), StringArgumentType.getString(c, "card")) ? 1 : 0)))
                .then(Commands.literal("skins").executes(c -> { if (!player(c.getSource())) return 0; skinsMenu((ServerPlayer) c.getSource().getEntity()); return 1; }))
                .then(Commands.literal("buy").then(Commands.argument("n", IntegerArgumentType.integer(1, 32)).executes(c -> player(c.getSource()) && buy((ServerPlayer) c.getSource().getEntity(), IntegerArgumentType.getInteger(c, "n")) ? 1 : 0)))
                .then(Commands.literal("wear").then(Commands.argument("n", IntegerArgumentType.integer(0, 32)).executes(c -> player(c.getSource()) && wear((ServerPlayer) c.getSource().getEntity(), IntegerArgumentType.getInteger(c, "n")) ? 1 : 0)))
                // ---- admin (permission 2): spawn her, skip a trial, reset the daily duel, give marks, end or win the fight, look at the record
                .then(Commands.literal("spawn").requires(s -> s.hasPermission(2)).executes(c -> {
                    if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                    ServerLevel lvl = p.serverLevel();
                    MirenEntity m = MirenEntities.MIREN.get().create(lvl);
                    if (m == null) return 0;
                    var look = p.getViewVector(1.0f);
                    m.moveTo(p.getX() + look.x * 3, p.getY(), p.getZ() + look.z * 3, p.getYRot() + 180f, 0f);
                    m.setStay(true);
                    lvl.addFreshEntity(m);
                    c.getSource().sendSuccess(() -> Component.literal("Miren is here (she stays until removed)."), true);
                    return 1; }))
                .then(Commands.literal("skip").requires(s -> s.hasPermission(2)).then(Commands.argument("n", IntegerArgumentType.integer(1, MirenRules.TRIALS))
                        .executes(c -> skip(c.getSource(), IntegerArgumentType.getInteger(c, "n"), c.getSource().getEntity() instanceof ServerPlayer sp ? sp : null))
                        .then(Commands.argument("player", EntityArgument.player()).executes(c -> skip(c.getSource(), IntegerArgumentType.getInteger(c, "n"), EntityArgument.getPlayer(c, "player"))))))
                .then(Commands.literal("reset").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("duel").executes(c -> edit(c.getSource(), r -> r.putLong(K_DUEL, 0L), "The daily duel is ready again.")))
                        .then(Commands.literal("trials").executes(c -> edit(c.getSource(), r -> { r.putInt(K_DONE, 0); r.putBoolean(K_PICK, false); }, "All three trials are open again.")))
                        .then(Commands.literal("skins").executes(c -> edit(c.getSource(), r -> { r.putInt(K_SKINS, 0); r.putInt(K_SKIN, 0); }, "Card skins cleared.")))
                        .then(Commands.literal("all").executes(c -> edit(c.getSource(), r -> { for (String k : new String[]{K_DONE, K_DUEL, K_MARKS, K_SKINS, K_SKIN, K_PICK, K_MET}) r.remove(k); }, "Miren's record is cleared."))))
                .then(Commands.literal("marks").requires(s -> s.hasPermission(2)).then(Commands.argument("n", IntegerArgumentType.integer(-9999, 9999)).executes(c -> {
                    int n = IntegerArgumentType.getInteger(c, "n");
                    return edit(c.getSource(), r -> r.putInt(K_MARKS, Math.max(0, Math.min(9999, r.getInt(K_MARKS) + n))), "Marks changed by " + n + ".");
                })))
                .then(Commands.literal("end").requires(s -> s.hasPermission(2)).executes(c -> fights(c.getSource(), false)))
                .then(Commands.literal("win").requires(s -> s.hasPermission(2)).executes(c -> fights(c.getSource(), true)))
                .then(Commands.literal("status").requires(s -> s.hasPermission(2)).executes(c -> {
                    if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                    CompoundTag r = rec(p);
                    String line = "trials done mask " + r.getInt(K_DONE) + ", marks " + r.getInt(K_MARKS) + ", skins " + r.getInt(K_SKINS) + " (worn " + r.getInt(K_SKIN) + "), duel day " + r.getLong(K_DUEL)
                            + " (today " + MirenRules.epochDay(System.currentTimeMillis()) + "), pick pending " + r.getBoolean(K_PICK) + ", setting " + NUConfig.summonerMiren();
                    c.getSource().sendSuccess(() -> Component.literal(line), false);
                    return 1; }));
    }

    private interface Edit { void apply(CompoundTag r); }

    private static int edit(CommandSourceStack s, Edit e, String done) {
        if (!(s.getEntity() instanceof ServerPlayer p)) return 0;
        e.apply(rec(p));
        s.sendSuccess(() -> Component.literal(done), true);
        return 1;
    }

    private static int skip(CommandSourceStack s, int trial, ServerPlayer target) {
        if (target == null) return 0;
        reward(target, trial);
        s.sendSuccess(() -> Component.literal("Trial " + trial + " counted as won for " + target.getGameProfile().getName() + "."), true);
        return 1;
    }

    private static int fights(CommandSourceStack s, boolean win) {
        if (!(s.getEntity() instanceof ServerPlayer p)) return 0;
        MirenEntity m = nearest(p);
        if (m == null || !m.busy()) { s.sendFailure(Component.literal("No fight is running near you.")); return 0; }
        if (win) m.adminWin(); else m.adminEnd();
        s.sendSuccess(() -> Component.literal(win ? "The fight is won." : "The fight is ended."), true);
        return 1;
    }
}
