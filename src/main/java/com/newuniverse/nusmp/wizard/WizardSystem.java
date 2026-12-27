package com.newuniverse.nusmp.wizard;


import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.blackclover.Devil;
import com.newuniverse.nusmp.blackclover.GrimoireAcceptance;
import com.newuniverse.nusmp.blackclover.GrimoireCover;
import com.newuniverse.nusmp.blackclover.GrimoireItem;
import com.newuniverse.nusmp.blackclover.GrimoirePages;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.blackclover.NightmareSouls;
import com.newuniverse.nusmp.book.SpellRuntime;
import com.newuniverse.nusmp.entity.NUEntities;
import com.newuniverse.nusmp.item.NUItems;
import com.newuniverse.nusmp.mana.Heritage;
import com.newuniverse.nusmp.multiverse.Ceremony;
import com.newuniverse.nusmp.multiverse.MultiverseConfig;
import com.newuniverse.nusmp.multiverse.MultiverseProfile;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import com.newuniverse.nusmp.wizard.TowerChoice.Road;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import com.newuniverse.nusmp.particle.fx.Fx;
import com.newuniverse.nusmp.particle.fx.FxThemes;
import com.newuniverse.nusmp.particle.fx.FxTone;

/**
 * 1.6.0: how a mage gets their grimoire in the Black Clover way. When you come of age (enough play time) and/or have grown enough (enough
 * experience levels) you are given a <b>summons</b> to a Grimoire Tower. At the tower the <b>Tower Wizard</b> sets a randomly drawn
 * questionnaire; your answers decide your magic attribute(s), your kingdom and the blood of a Tensura race mixed into yours; then
 * the grimoire floats to you. Config: wizard.* in anime_multiverse/multiverse-server.toml (wizard mode can be switched off for the older ceremony).
 */
public final class WizardSystem {
    private WizardSystem() {}

    /** What the wizard waits for: the answers to {@code sheet}, or (sheet null, 7.25.0) one of the three roads with a magic of {@code offer}. */
    private record Pending(Questionnaire.Sheet sheet, List<MagicType> offer, long at, Vec3 where) {}

    private static final Map<UUID, Pending> PENDING = new HashMap<>();
    /** 7.25.0: until this game time a grimoire is flying to the player: asking again before it lands would give a second one. */
    private static final Map<UUID, Long> COMING = new HashMap<>();
    private static final int MAX_FLIGHT_STEPS = 160;

    static boolean coming(ServerPlayer p) { return p.level().getGameTime() < COMING.getOrDefault(p.getUUID(), 0L); }

    // ---------------------------------------------------------------- the summons
    private static CompoundTag data(Player p) {
        CompoundTag pd = p.getPersistentData();
        if (!pd.contains(Player.PERSISTED_NBT_TAG, 10)) pd.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        CompoundTag root = pd.getCompound(Player.PERSISTED_NBT_TAG);
        if (!root.contains("nusmp_wizard", 10)) root.put("nusmp_wizard", new CompoundTag());
        return root.getCompound("nusmp_wizard");
    }

    public static boolean summoned(Player p) { return data(p).getBoolean("Summoned"); }

    private static boolean grownEnough(ServerPlayer p) {
        if (MultiverseConfig.get(MultiverseConfig.GRIMOIRE_MIN_EP) > 0) return true;                        // 3.50.0: EP decides (Ceremony.isEligible checks it), not level or age
        int minLevel = MultiverseConfig.get(MultiverseConfig.SUMMONS_MIN_LEVEL), minMinutes = MultiverseConfig.get(MultiverseConfig.SUMMONS_MIN_MINUTES);
        boolean levelOk = minLevel <= 0 || p.experienceLevel >= minLevel;
        long ticks = p.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME));
        boolean ageOk = minMinutes <= 0 || ticks >= minMinutes * 1200L;
        if (minLevel <= 0 && minMinutes <= 0) return true;
        return MultiverseConfig.get(MultiverseConfig.SUMMONS_NEED_BOTH) ? levelOk && ageOk : (minLevel > 0 && levelOk) || (minMinutes > 0 && ageOk);
    }

    /** Hands out the summons (admin command or the age / level trigger). */
    public static void summon(ServerPlayer p) {
        data(p).putBoolean("Summoned", true);
        p.getInventory().placeItemBackInInventory(new ItemStack(NUItems.GRIMOIRE_SUMMONS.get()));
        p.sendSystemMessage(Component.literal("You have come of age: a Grimoire Summons is in your pack. NEXT: right-click it. " + (libraryOnly()
                ? "It carries you to the Tower Wizard's library, where you answer his questions and your grimoire comes to you."
                : "It tells you the way to the Grimoire Tower. Walk in: the Tower Wizard will call you, and your grimoire comes to you.")).withStyle(ChatFormatting.GOLD));
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket(10, 100, 20));
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(Component.literal("Right-click the Grimoire Summons in your pack").withStyle(ChatFormatting.YELLOW)));
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(Component.literal("You are summoned").withStyle(ChatFormatting.GOLD)));
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.2f, 0.8f);
    }

    /** Every 5 s: come of age and you are summoned. */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !MultiverseConfig.get(MultiverseConfig.WIZARD_MODE)) return;
        if (p.tickCount % 2400 == 41 && summoned(p) && !WizardLibrary.inLibrary(p) && GrimoirePages.grimoireOf(p).isEmpty())                  // a reminder of the next step
            p.displayClientMessage(Component.literal(libraryOnly() ? "Your Grimoire Summons is waiting: right-click it to visit the Tower Wizard." : "Your Grimoire Summons is waiting: right-click it to read the way to the Grimoire Tower.").withStyle(ChatFormatting.YELLOW), true);
        if (p.tickCount % 12000 == 41 && !summoned(p) && GrimoirePages.grimoireOf(p).isEmpty() && !Ceremony.hasEnoughEp(p))
            p.displayClientMessage(Component.literal("A grimoire calls a soul of " + MultiverseConfig.get(MultiverseConfig.GRIMOIRE_MIN_EP) + " EP. Grow stronger.").withStyle(ChatFormatting.GRAY), true);
        if (p.tickCount % 100 != 41) return;
        if (summoned(p) || !Ceremony.isEligible(p) || !grownEnough(p)) return;
        summon(p);
    }

    // ---------------------------------------------------------------- the wizard
    /** A wizard stands at the tower (spawned the first time an eligible mage comes near). */
    public static void ensureWizard(ServerLevel level, BlockPos at) {
        if (!level.isLoaded(at)) return;                                                                    // 3.59.1: not while the chunk is still loading its saved wizard
        if (!level.getEntitiesOfClass(TowerWizardEntity.class, new AABB(at).inflate(24)).isEmpty()) return;
        TowerWizardEntity w = NUEntities.TOWER_WIZARD.get().create(level);
        if (w == null) return;
        BlockPos spot = at.above();
        for (BlockPos c : new BlockPos[]{at.east().above(), at.west().above(), at.south().above(), at.north().above(), at.above(2)}) {
            if (level.noCollision(w.getType().getDimensions().makeBoundingBox(c.getX() + 0.5, c.getY(), c.getZ() + 0.5))) { spot = c; break; }
        }
        w.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0f, 0f);
        level.addFreshEntity(w);
    }

    /** The player speaks to the wizard. */
    /** Already given a grimoire: the skill is held, or the player was accepted once (a grimoire stored in a chest or the ender chest, or its skill dropped, no longer opens a second roll; only the admin reset clears it). The rebirth rite stays allowed. */
    static boolean alreadyChosen(ServerPlayer p) {
        if (com.newuniverse.nusmp.rebirth.RebirthWizardHooks.pending(p)) return false;
        return GrimoirePages.grimoireOf(p).isPresent() || MultiverseProfile.accepted(p);
    }

    public static void talk(ServerPlayer p, TowerWizardEntity wizard) {
        if (WizardLibrary.inLibrary(p) && p.isShiftKeyDown()) { say(p, "Go, then. The door is always open."); WizardLibrary.leave(p); return; }
        if (!libraryOnly() && p.isShiftKeyDown()) { say(p, "My own library? Come, then. Sneak and touch my sleeve again when you want to leave."); WizardLibrary.enter(p); return; }      // 7.26.0: the letter no longer leads there by itself
        begin(p, wizard);
    }

    /** 7.26.0: true when the letter leads to the library alone, as it did before the great tower. */
    static boolean libraryOnly() { return MultiverseConfig.get(MultiverseConfig.TOWER_MODE) == MultiverseConfig.TowerMode.LIBRARY; }

    /** 7.26.0: what the wizard calls down the hall of the great tower when this player walks in. */
    public static String greeting(ServerPlayer p) {
        if (alreadyChosen(p)) return "Welcome back, mage! The books still talk about you.";
        String no = refusal(p);
        if (no != null) return "A visitor! Come in, look around! " + no;
        return "OH! You are here for your grimoire ceremony! Come, come! Up the stairs, to me!";
    }

    /** Why there is no ceremony for this player yet; null when it can begin. */
    private static String refusal(ServerPlayer p) {
        if (!MultiverseConfig.get(MultiverseConfig.WIZARD_MODE)) return "The tower chooses its mages in the old way now: pray at the altar.";
        if (!Ceremony.hasEnoughEp(p)) return "Your soul is still too small for a grimoire. Come back with " + MultiverseConfig.get(MultiverseConfig.GRIMOIRE_MIN_EP) + " EP.";
        if (!Ceremony.isEligible(p) && !com.newuniverse.nusmp.rebirth.RebirthWizardHooks.pending(p)) return "The grimoires have not called you.";
        return summoned(p) || p.hasPermissions(2) ? null : "You come without a summons. Grow a little more, and one will find you.";
    }

    /** 7.26.0: the player has climbed the stairway of the great tower: the ceremony begins without a click. Who has a grimoire, or one on its way, is left in peace. */
    public static void greetAtTop(ServerPlayer p, TowerWizardEntity wizard) { if (!alreadyChosen(p) && !coming(p)) begin(p, wizard); }

    private static void begin(ServerPlayer p, TowerWizardEntity wizard) {
        if (alreadyChosen(p)) {
            say(p, "You already carry a grimoire. Go, and use it well.");
            if (WizardLibrary.inLibrary(p)) WizardLibrary.leave(p);
            return;
        }
        if (coming(p)) { say(p, "Patience. Your grimoire is on its way."); return; }
        String no = refusal(p);
        if (no != null) { say(p, no); return; }
        if (MultiverseConfig.get(MultiverseConfig.TOWER_CHOICE) && roads() != 1) openRoads(p, wizard.position()); else openSheet(p, wizard.position());      // 7.57.0: with only the Full Trial open there is nothing to choose
    }

    /** 7.57.0: the roads this server offers ({@link TowerChoice#mask}). */
    static int roads() { return TowerChoice.mask(MultiverseConfig.get(MultiverseConfig.TOWER_ROAD_FULL), MultiverseConfig.get(MultiverseConfig.TOWER_ROAD_CHOSEN), MultiverseConfig.get(MultiverseConfig.TOWER_ROAD_FATE)); }

    /** 7.25.0: shows the three roads. Closing the screen loses nothing: speak to the wizard again. */
    static void openRoads(ServerPlayer p, Vec3 where) {
        List<MagicType> offer = offer(p);
        PENDING.put(p.getUUID(), new Pending(null, offer, p.level().getGameTime(), where));
        int open = roads();
        say(p, switch (TowerChoice.open(open).size()) { case 1 -> "One book left its shelf. This is your road."; case 2 -> "Two books left their shelves. Take one road. You choose once."; default -> "Three books left their shelves. Take one road. You choose once."; });
        PacketDistributor.sendToPlayer(p, new WizardNet.RoadsPayload(MagicShelves.toTag(offer, MultiverseConfig.get(MultiverseConfig.TOWER_FATE_GIFT), MultiverseConfig.get(MultiverseConfig.LONG_QUESTIONNAIRE), open)));
    }

    /** The Full Trial: draws the questions and shows them. */
    static void openSheet(ServerPlayer p, Vec3 where) {
        var sheet = Questionnaire.draw(p.getRandom(), MultiverseConfig.get(MultiverseConfig.LONG_QUESTIONNAIRE));        // false = the old 12-question sheet
        PENDING.put(p.getUUID(), new Pending(sheet, List.of(), p.level().getGameTime(), where));
        say(p, "Answer honestly, child. The grimoire reads the heart.");
        p.displayClientMessage(Component.literal("Click an answer for each question. (Sneak and right-click the wizard to leave.)").withStyle(ChatFormatting.GRAY), true);
        PacketDistributor.sendToPlayer(p, new WizardNet.OpenPayload(sheet.toTag()));
    }

    /** True when a time limit is set (minutes, 0 = none) and the sheet is older than it. */
    static boolean expired(long now, long at, int limitMinutes) { return limitMinutes > 0 && now - at > limitMinutes * 1200L; }

    /** A player who leaves forgets their open sheet (no time limit, so nothing else would clear it). */
    public static void onLogout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) {
        PENDING.remove(e.getEntity().getUUID());
        COMING.remove(e.getEntity().getUUID());
    }

    public static void say(ServerPlayer p, String msg) {
        p.sendSystemMessage(Component.literal("[Tower Wizard] ").withStyle(ChatFormatting.DARK_PURPLE).append(Component.literal(msg).withStyle(ChatFormatting.WHITE)));
    }

    /** The magics this player's grimoire can have. */
    private static List<MagicType> offer(ServerPlayer p) {
        var pool = MultiverseConfig.get(MultiverseConfig.ALL_MAGICS) ? MagicFlavors.pool() : GrimoireAcceptance.starterPool(NightmareSouls.soulTypeOf(p));   // 1.16.0: every magic
        return com.newuniverse.nusmp.rebirth.RebirthWizardHooks.poolFor(p, pool);
    }

    /** 7.25.0: a road was taken. One answer per talk: with no open choice (a repeated or made-up packet) nothing happens, so sending many costs one lookup each. */
    static void choose(ServerPlayer p, int road, String magic) {
        Pending pend = PENDING.get(p.getUUID());
        if (pend == null || pend.sheet() != null) return;
        PENDING.remove(p.getUUID());
        if (!p.isAlive() || p.position().distanceToSqr(pend.where()) > 20 * 20) { say(p, "Speak to me again."); return; }
        if (alreadyChosen(p)) return;
        if (road < 0 || road >= Road.values().length || !TowerChoice.open(roads()).contains(Road.values()[road])) { say(p, "That is not a road I offered."); return; }      // 7.57.0: shut by an admin
        if (road == Road.FULL.ordinal()) { openSheet(p, pend.where()); return; }
        MagicType wish = road == Road.CHOSEN.ordinal() ? pend.offer().stream().filter(m -> m.name().equals(magic)).findFirst().orElse(null) : null;
        var r = wish != null || road == Road.FATE.ordinal() ? TowerChoice.result(wish, pend.offer(), p.getRandom()) : null;
        if (r == null) { say(p, "That is not a road I offered."); return; }
        finish(p, r, pend.where(), Road.values()[road], false);
    }

    /** Admin: walks this road at once, where the player stands ({@code wish} null = rolled, {@code leaves} 0 = rolled). What is wrong, or null. */
    static String force(ServerPlayer p, Road road, MagicType wish, int leaves) {
        if (alreadyChosen(p)) return "already has a grimoire (/multiverse ceremony reset <player> takes it away)";
        if (coming(p)) return "has a grimoire on its way";
        if (road == Road.FULL) { openSheet(p, p.position()); return null; }
        var r = TowerChoice.result(wish, offer(p), p.getRandom());
        if (r == null) return "cannot be given that magic";
        finish(p, leaves == 0 ? r : TowerChoice.withLeaves(r, leaves), p.position(), road, false);
        return null;
    }

    /** The answers come back. */
    public static void answer(ServerPlayer p, int[] answers) {
        Pending pend = PENDING.remove(p.getUUID());
        if (pend != null && pend.sheet() == null) pend = null;
        int limit = MultiverseConfig.get(MultiverseConfig.ANSWER_LIMIT_MINUTES);                                  // 4.89.1: 0 = no time limit (was a fixed 5 minutes)
        if (pend == null || expired(p.level().getGameTime(), pend.at(), limit) || p.position().distanceToSqr(pend.where()) > 20 * 20) { say(p, pend != null && expired(p.level().getGameTime(), pend.at(), limit) ? "You took too long. Speak to me again." : "Speak to me again."); return; }
        if (alreadyChosen(p)) return;
        var r = Questionnaire.result(pend.sheet(), answers, offer(p), NUGameRules.forbiddenStart(p.level()),
                MultiverseConfig.get(MultiverseConfig.DUAL_ATTRIBUTE_CHANCE), MultiverseConfig.get(MultiverseConfig.FIRE_WATER_NEVER_MIX), p.getRandom());
        if (r == null) { say(p, "That is not an answer I asked for."); return; }
        finish(p, r, pend.where(), Road.FULL, pend.sheet().longMode());
    }

    /** Every road ends here: the kingdom and the blood are set and the grimoire flies to the player. {@code tell}: the wizard says in words what the answers showed. */
    private static void finish(ServerPlayer p, Questionnaire.Result r, Vec3 where, Road road, boolean tell) {
        if (coming(p)) return;
        GrimoireCover cover = r.kingdom().coverFor(r.leaves());
        Devil devil = cover.isForbidden() ? GrimoireAcceptance.randomDevil(p.getRandom()) : null;
        if (!com.newuniverse.nusmp.rebirth.RebirthWizardHooks.isSecond(p)) Heritage.set(p, r.kingdom(), r.blood());   // the Second Book rite adds a book and leaves kingdom and blood alone
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "wizard.questionnaire");
        ServerLevel sl = p.serverLevel();
        VfxSpawn.sendFollowing(sl, VfxShape.MAGIC_CIRCLE, p, p.position().add(0, 0.08, 0), 0xFFFFD86B, 90, 1.8f);
        say(p, "Yes... I see it. Your grimoire comes.");
        if (r.detail() != null) {                                                                                  // long sheet: what the answers said, in words
            ResolveScore.set(p, r.detail().resolve(), r.detail().resolveMax());
            if (tell) for (String line : Questionnaire.summary(r)) p.sendSystemMessage(Component.literal("  " + line).withStyle(ChatFormatting.GRAY));
        }
        ItemStack visual = GrimoireItem.create(p, cover, r.primary(), devil);
        COMING.put(p.getUUID(), sl.getGameTime() + 2 * MAX_FLIGHT_STEPS + 20);
        flight(sl, p, com.newuniverse.nusmp.wizard.tower.TowerLife.shelf(p, where), visual, cover, r.primary(), () -> {
            COMING.remove(p.getUUID());
            if (arrive(p, r, cover, devil)) settle(p, r, road);
        });
    }

    // ---------------------------------------------------------------- the book floats to you
    private static void flight(ServerLevel sl, ServerPlayer p, Vec3 from, ItemStack visual, GrimoireCover cover, com.newuniverse.nusmp.blackclover.MagicType magic, Runnable arrive) {
        if (MultiverseConfig.get(MultiverseConfig.TOWER_LIGHT_GRIMOIRE)) {
            int ticks = light(p, from, cover, magic);
            SpellRuntime.later(sl, ticks, () -> { if (p.isAlive()) arrive.run(); });
            return;
        }
        ItemEntity book = new ItemEntity(sl, from.x, from.y, from.z, visual);
        book.setNoGravity(true);
        book.setNeverPickUp();
        book.setDeltaMovement(Vec3.ZERO);
        sl.addFreshEntity(book);
        sl.playSound(null, BlockPos.containing(from), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.4f, 0.7f);
        step(sl, p, book, arrive, 0);
    }

    /** 7.56.0: the grimoire of light, one packet to who is near and three sounds; nothing is given here. How many ticks it takes. */
    static int light(ServerPlayer p, Vec3 from, GrimoireCover cover, com.newuniverse.nusmp.blackclover.MagicType magic) {
        ServerLevel sl = p.serverLevel();
        int ticks = ArrivalShape.duration(from.distanceTo(p.position()));
        VfxSpawn.sendFollowing(sl, VfxShape.GRIMOIRE_ARRIVAL, p, from, BornMagic.colorOf(magic), ticks, 1 + cover.ordinal());
        sl.playSound(null, BlockPos.containing(from), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.4f, 0.7f);
        SpellRuntime.later(sl, ticks - ArrivalShape.HOVER, () -> sl.playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.2f, 0.8f));
        SpellRuntime.later(sl, ticks - ArrivalShape.DISSOLVE, () -> sl.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.4f, 0.9f));
        return ticks;
    }

    private static void step(ServerLevel sl, ServerPlayer p, ItemEntity book, Runnable arrive, int i) {
        Vec3 target = p.getEyePosition().add(0, -0.4, 0), to = target.subtract(book.position());
        if (!book.isAlive() || !p.isAlive() || i > MAX_FLIGHT_STEPS || to.length() < 1.3) {
            book.discard();
            if (p.isAlive()) arrive.run();
            return;
        }
        book.setDeltaMovement(to.normalize().scale(Math.min(0.32, 0.04 + i * 0.008)));
        book.hurtMarked = true;
        if (i % 4 == 0) Fx.spray(sl, FxThemes.WIZARD, FxTone.LIGHT, book.getX(), book.getY() + 0.3, book.getZ(), 6, 0.2, 0.2, 0.2, 0.4);
        SpellRuntime.later(sl, 2, () -> step(sl, p, book, arrive, i + 1));
    }

    /** 7.25.0: the grimoire is really there: the road counts, and Fate pays. */
    static void settle(ServerPlayer p, Questionnaire.Result r, Road road) {
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "tower.choice", road.id());
        if (road == Road.FATE && MultiverseConfig.get(MultiverseConfig.TOWER_FATE_GIFT)) TowerGift.roll(p, r.primary());
    }

    /** True when the player got the book; false when another mod refused it. */
    static boolean arrive(ServerPlayer p, Questionnaire.Result r, GrimoireCover cover, Devil devil) {
        if (com.newuniverse.nusmp.rebirth.RebirthWizardHooks.onArrive(p, r)) return !com.newuniverse.nusmp.rebirth.RebirthWizardHooks.pending(p);                       // rebirth rites (docs/rebirth.md): the Second Book rite ends here, the Rebirth mark is cleared
        // Star nodes (server setting star.dualMode, default FUSION = exactly the code below): with SECOND_GRIMOIRE a tie that involves Star gives two real grimoires, the other attribute's and a Star one
        com.newuniverse.nusmp.star.StarRules.DualPlan dual = cover.isForbidden() ? new com.newuniverse.nusmp.star.StarRules.DualPlan(r.primary().name(), null, r.fused())
                : com.newuniverse.nusmp.star.StarRules.dualPlan(com.newuniverse.nusmp.star.StarConfig.dualMode(), r.primary().name(), r.parentA() == null ? null : r.parentA().name(), r.parentB() == null ? null : r.parentB().name());
        dual = com.newuniverse.nusmp.rebirth.RebirthWizardHooks.twinPlan(dual, r, cover);                // setting twoBooksOnFusion (default off): a strong fused result becomes two real grimoires
        boolean split = dual.extra() != null;
        com.newuniverse.nusmp.blackclover.MagicType first = split ? com.newuniverse.nusmp.blackclover.MagicType.valueOf(dual.first()) : r.primary();
        GrimoireAcceptance.grantExact(p, cover, first, devil);
        if (GrimoirePages.grimoireOf(p).isEmpty()) return false;                                    // another mod refused the skill
        // 1.16.0: two attributes fuse into the one grimoire (no second book): its fused look, its Signature Spell and, when the pair has no
        // blend in the game, a magic of its own born of them
        String bornName = !split && r.born() ? BornMagic.nameOf(r.parentA(), r.parentB()) : null;
        String signature = GrimoireAcceptance.applyFusion(p, first, split ? null : r.parentA(), split ? null : r.parentB(), bornName);
        if (split && "STAR".equals(dual.extra())) GrimoireAcceptance.grantExtra(p, cover, com.newuniverse.nusmp.blackclover.MagicType.STAR);      // the real second grimoire: Star, with the same cover (a Spade mage can become the Grinberryall heir)
        else if (split) GrimoireAcceptance.grantExtra(p, cover, com.newuniverse.nusmp.blackclover.MagicType.valueOf(dual.extra()));                  // twoBooksOnFusion (rebirth): the second attribute of the pair
        for (int i = 0; i < p.getInventory().getContainerSize(); i++)                  // the summons has done its work
            if (p.getInventory().getItem(i).is(NUItems.GRIMOIRE_SUMMONS.get())) p.getInventory().setItem(i, ItemStack.EMPTY);
        MultiverseProfile.setSocialClass(p, r.social());
        MultiverseProfile.setAccepted(p, true, "the Grimoire Tower");
        Ceremony.finish(p, "the Tower Wizard");
        var kt = Heritage.kingdomTrait(r.kingdom());
        var bt = Heritage.bloodTrait(r.blood());
        if (split) {
            p.sendSystemMessage(Component.literal("Two attributes answered you: " + first.displayName + " and " + com.newuniverse.nusmp.blackclover.MagicType.valueOf(dual.extra()).displayName + ". You carry two grimoires.").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
        } else if (r.fused()) {
            p.sendSystemMessage(Component.literal("Two attributes answered you: " + r.parentA().displayName + " and " + r.parentB().displayName + ". They have fused into one grimoire.")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
            p.sendSystemMessage(Component.literal(r.born() ? "A magic that did not exist before is born: " + bornName + " Magic."
                    : "Together they are " + r.primary().displayName + ".").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
        }
        p.sendSystemMessage(Component.literal("Your magic: " + (r.born() && !split ? bornName + " Magic" : first.displayName + (split ? " + " + com.newuniverse.nusmp.blackclover.MagicType.valueOf(dual.extra()).displayName : "")) + "  |  " + cover.displayName()).withStyle(ChatFormatting.AQUA));
        if (com.newuniverse.nusmp.grimoire.CanonLeaves.on()) p.sendSystemMessage(Component.translatableWithFallback(com.newuniverse.nusmp.grimoire.GrimoireMeaning.key(cover), com.newuniverse.nusmp.grimoire.GrimoireMeaning.text(cover)).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));      // canon leaves: what the cover means
        if (com.newuniverse.nusmp.grimoire.CanonLeaves.on() && cover.tier == 4) p.sendSystemMessage(Component.translatableWithFallback("anime_multiverse.canon.fifth_leaf", "The fifth leaf is not handed out. It is earned through despair, or a devil.").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));      // canon leaves: a Wizard five is capped at four
        p.sendSystemMessage(Component.literal("No two wizards' magic is the same. Yours is called " + signature + ": " + com.newuniverse.nusmp.mana.Signature.describe(p)
                + ". Its Signature Spell is the last page of your grimoire.").withStyle(ChatFormatting.AQUA));
        var sct = Heritage.socialTrait(r.social());
        p.sendSystemMessage(Component.literal("Your family stands among the " + r.social().displayName + ".  + " + sct.buff() + "  - " + sct.debuff()).withStyle(ChatFormatting.YELLOW));
        p.sendSystemMessage(Component.literal("You hail from the " + r.kingdom().displayName + ".  + " + kt.buff() + "  - " + kt.debuff()).withStyle(ChatFormatting.GOLD));
        p.sendSystemMessage(Component.literal("The blood of the " + r.blood().displayName + " is mixed into yours.  + " + bt.buff() + "  - " + bt.debuff()).withStyle(ChatFormatting.LIGHT_PURPLE));
        p.sendSystemMessage(Component.literal("NEXT: your grimoire is in your pack. Open the Tensura menu and click the Four Kingdoms slot to see everything about yourself in one book. Summon your grimoire with its first page, and train: your stage rises with your rank.").withStyle(ChatFormatting.GREEN));
        if (WizardLibrary.inLibrary(p)) {
            p.sendSystemMessage(Component.literal("The wizard will send you home in a few seconds.").withStyle(ChatFormatting.GRAY));
            SpellRuntime.later(p.serverLevel(), 160, () -> { if (p.isAlive()) WizardLibrary.leave(p); });
        }
        return true;
    }
}
