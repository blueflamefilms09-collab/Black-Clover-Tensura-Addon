package com.newuniverse.nusmp.labyrinth.mega.path;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.hall.HallServer;
import com.newuniverse.nusmp.labyrinth.Labyrinth;
import com.newuniverse.nusmp.labyrinth.mega.MegaDungeon;
import com.newuniverse.nusmp.labyrinth.mega.Room;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import com.newuniverse.nusmp.labyrinth.mega.enc.DepthConfig;
import com.newuniverse.nusmp.labyrinth.mega.goal.GoalText;
import com.newuniverse.nusmp.labyrinth.mega.path.PathRules.Curse;
import com.newuniverse.nusmp.labyrinth.mega.path.PathRules.Path;
import com.newuniverse.nusmp.labyrinth.mega.path.PathRules.State;
import com.newuniverse.nusmp.labyrinth.mega.safe.RegenMath;
import com.newuniverse.nusmp.labyrinth.mega.system.SystemSync;
import com.newuniverse.nusmp.modeladder.LadderRules;
import com.newuniverse.nusmp.modeladder.ModeLadder;
import com.newuniverse.nusmp.quests.NusmpEvents;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Why: the safe, hard and cursed paths (docs/labyrinth/paths.md, rules in {@link PathRules}). On the stairs down from a boss floor the player is asked for a modification of the next ten floors (every floor: {@code noSkipping.pathsEveryFloor}); the choice and its penalties belong to the
 * player (persisted data, survives death and logout), because the floors are shared by everybody. What a path does: {@code GuaranteedSquads} gives every squad woken with such a player in the room an
 * elite, {@code ChestLootModifier} rolls again for the player who opens the chest, and the hooks here are the penalties and the gains (luck, melee damage, armour). Off ({@code noSkipping.paths = false}) nobody is asked and nothing counts.
 * Cost: once a second a player one tag read and four attribute looks; a tag read per heal and per look of a monster; a player standing on the stairs gets one action-bar line a second. No entities.
 */
public final class DungeonPaths {
    private DungeonPaths() {}

    private static final String KEY = "nusmp_dungeon_path";
    private static final ResourceLocation DRAINED = ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "path_drained"), GAIN = ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "path_gain");
    /** Ticks a player who picks nothing stands on the stairs before the safe path takes them, and the gap after which stepping on the stairs asks again. */
    private static final long WAIT = 300L, GONE = 40L;

    private static final class Ask {
        final int sector;
        final long since;
        final Curse curse;
        long seen;
        Path pick;
        /** The hall is open (or was closed without a choice, {@code stay}): no countdown then. {@code go}: when the way opens, so the hall can close first. */
        boolean hall, stay;
        long go;

        Ask(int sector, long since, Curse curse) {
            this.sector = sector;
            this.since = since;
            this.seen = since;
            this.curse = curse;
        }
    }

    private static final Map<UUID, Ask> ASKED = new HashMap<>();

    public static void register(IEventBus bus) {
        bus.addListener(DungeonPaths::onHeal);
        bus.addListener(DungeonPaths::onVisibility);
        bus.addListener(DungeonPaths::onPlayerTick);
        bus.addListener(DungeonPaths::onCommands);
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> ASKED.remove(e.getEntity().getUUID()));
    }

    private static boolean on() { return DepthConfig.get(DepthConfig.PATHS); }

    private static boolean everyFloor() { return DepthConfig.get(DepthConfig.PATHS_EVERY_FLOOR); }

    // ------------------------------------------------------------------ what a player carries
    static State state(ServerPlayer p) {
        CompoundTag t = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(KEY);
        if (t.isEmpty()) return State.NONE;
        return new State(t.getInt("floor"), named(Path.values(), t.getString("path"), Path.SAFE), t.getInt("weak"), named(Curse.values(), t.getString("curse"), null), t.getInt("cursed"));
    }

    private static <E extends Enum<E>> E named(E[] all, String name, E none) {
        for (E e : all) if (e.name().equalsIgnoreCase(name)) return e;
        return none;
    }

    static void save(ServerPlayer p, State s) {
        CompoundTag root = p.getPersistentData(), all = root.getCompound(Player.PERSISTED_NBT_TAG), t = new CompoundTag();
        t.putInt("floor", s.floor());
        t.putString("path", s.path().name());
        t.putInt("weak", s.weakUntil());
        if (s.curse() != null) t.putString("curse", s.curse().name());
        t.putInt("cursed", s.curseUntil());
        all.put(KEY, t);
        root.put(Player.PERSISTED_NBT_TAG, all);
        refresh(p);
    }

    /** The path this player walks on floor {@code floor}; SAFE for nobody, with the setting off, and on every floor the choice does not reach. */
    public static Path on(ServerPlayer p, int floor) { return p == null || !on() ? Path.SAFE : state(p).on(floor, everyFloor()); }

    /** Does a squad woken in this room now get an elite whatever its number: is somebody in it on a hard or cursed path? */
    public static boolean hardSquad(ServerLevel level, Sector s, Room r) {
        if (!on()) return false;
        for (ServerPlayer p : level.players()) if (!p.isSpectator() && r.contains(p.blockPosition()) && on(p, s.firstFloor()) != Path.SAFE) return true;
        return false;
    }

    // ------------------------------------------------------------------ the choice at the stairs
    /** Called while the player stands on open stairs from {@code s} to {@code t}: true when they may go on now (nothing to choose, chosen, or waited long enough). */
    public static boolean chosen(ServerLevel level, ServerPlayer p, Sector s, Sector t) {
        if (!on() || !SystemSync.hasConnection(p) || !PathRules.forks(s.firstFloor(), t.firstFloor(), everyFloor())) return true;
        long now = level.getGameTime();
        Ask a = ASKED.get(p.getUUID());
        if (a == null || a.sector != s.id || now - a.seen > GONE) {
            ASKED.put(p.getUUID(), a = new Ask(s.id, now, PathRules.offersCursed(t.seed, t.firstFloor(), deep(p)) ? PathRules.curse(t.seed, t.firstFloor()) : null));
            a.hall = DepthConfig.get(DepthConfig.PATH_HALL) && HallServer.paths(p, (int) Math.round(100 * DepthConfig.get(DepthConfig.PATH_WEAK_HEALING)), a.curse == null ? null : a.curse.id(), PathRules.bossFloor(t.firstFloor()), false);
            if (!a.hall) offer(p, a.curse, t.firstFloor());
        }
        a.seen = now;
        long left = WAIT - (now - a.since);
        if (a.pick != null && now < a.go) return false;
        if (a.pick == null && a.hall) {
            if (a.stay && now % 20 < 4) p.displayClientMessage(text(GoalText.PATH_STAY).withStyle(ChatFormatting.GRAY), true);
            return false;
        }
        if (a.pick == null && left > 0) {
            if ((left + 19) / 20 != (left + 23) / 20) p.displayClientMessage(text(GoalText.PATH_WAIT, (left + 19) / 20).withStyle(ChatFormatting.GRAY), true);
            return false;
        }
        ASKED.remove(p.getUUID());
        take(p, a.pick == null ? Path.SAFE : a.pick, a.curse, t.firstFloor());
        return true;
    }

    private static boolean deep(ServerPlayer p) {
        int step = ModeLadder.state(p).step();
        return step == LadderRules.HELL || step == LadderRules.HEAVEN;
    }

    static void take(ServerPlayer p, Path path, Curse curse, int floor) {
        State s = state(p).take(path, curse, floor);
        save(p, s);
        if (path == Path.SAFE) return;
        NusmpEvents.fire(p, "mega.path", path.id());
        if (SystemSync.hasConnection(p)) {
            p.sendSystemMessage(gain(path, floor).withStyle(ChatFormatting.GREEN));
            p.sendSystemMessage(penalty(path, curse, floor).withStyle(ChatFormatting.RED));
        }
    }

    private static MutableComponent text(String key, Object... args) { return Component.translatableWithFallback(key, GoalText.english(key), args); }

    private static MutableComponent gain(Path path, int floor) {
        return text(GoalText.PATH_GAIN, PathRules.bossFloor(floor), path.luck(), Math.round(100 * path.damage()), path.armour());
    }

    private static MutableComponent penalty(Path path, Curse curse, int floor) {
        return text(GoalText.PATH_PENALTY, PathRules.bossFloor(floor), path == Path.HARD ? text(GoalText.PATH_WEAK) : text(GoalText.curse(curse.id())));
    }

    private static void offer(ServerPlayer p, Curse curse, int floor) {
        p.sendSystemMessage(text(GoalText.PATH_ASK, Math.abs(floor)).withStyle(ChatFormatting.GOLD));
        for (Path path : Path.values()) {
            if (path == Path.CURSED && curse == null) continue;
            ChatFormatting colour = path == Path.SAFE ? ChatFormatting.GREEN : path == Path.HARD ? ChatFormatting.YELLOW : ChatFormatting.DARK_PURPLE;
            MutableComponent line = Component.literal(" [").append(text(GoalText.path(path.id()))).append("] ").withStyle(st -> st.withColor(colour).withBold(true)
                    .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/multiverse path " + path.id())));
            line.append(text(GoalText.pathSub(path.id())).withStyle(st -> st.withColor(ChatFormatting.GRAY).withBold(false)));
            if (path != Path.SAFE) line.append(" ").append(gain(path, floor).withStyle(st -> st.withColor(ChatFormatting.GREEN).withBold(false))).append(" ").append(penalty(path, curse, floor).withStyle(st -> st.withColor(ChatFormatting.RED).withBold(false)));
            p.sendSystemMessage(line);
        }
    }

    /** The choice made in the hall; the way opens when its closing animation is over. False: the player no longer stands on the stairs. */
    public static boolean fromHall(ServerPlayer p, String path) {
        Path x = named(Path.values(), path, null);
        if (x == null || pick(p, x) == 0) return false;
        ASKED.get(p.getUUID()).go = p.serverLevel().getGameTime() + 38;
        return true;
    }

    /** The hall was closed without a choice: the player stays on this floor until they step on the stairs again. */
    public static void left(ServerPlayer p) {
        Ask a = ASKED.get(p.getUUID());
        if (a != null) a.stay = true;
    }

    // ------------------------------------------------------------------ the penalties
    private static int floor(ServerPlayer p) { return on() && Labyrinth.inMega(p.level()) && !p.isCreative() && !p.isSpectator() ? MegaDungeon.floorAt(p.level(), p.blockPosition()) : 0; }

    private static boolean cursed(ServerPlayer p, Curse c) {
        State s = state(p);
        return s.curse() == c && s.cursed(floor(p), c);
    }

    /** What a heal of this size gives the player now: weaker after a hard path, and nothing for the small steps of natural healing under the curse of open wounds. */
    static float healed(ServerPlayer p, float amount) {
        State s = state(p);
        if (s == State.NONE) return amount;
        int f = floor(p);
        if (s.weak(f)) amount *= (float) (1.0 - DepthConfig.get(DepthConfig.PATH_WEAK_HEALING));
        return s.cursed(f, Curse.WOUNDS) ? RegenMath.scaleHeal(amount, 0.0, p.hasEffect(MobEffects.REGENERATION)) : amount;
    }

    private static void onHeal(LivingHealEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getAmount() > 0f)) return;
        float after = healed(p, e.getAmount());
        if (after <= 0f) e.setCanceled(true);
        else if (after != e.getAmount()) e.setAmount(after);
    }

    private static void onVisibility(LivingEvent.LivingVisibilityEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && cursed(p, Curse.WATCHED)) e.modifyVisibility(DepthConfig.get(DepthConfig.PATH_WATCHED));
    }

    private static void onPlayerTick(PlayerTickEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer p && p.tickCount % 20 == 11) refresh(p);
    }

    private static void gain(ServerPlayer p, Holder<Attribute> attribute, double amount, AttributeModifier.Operation op) {
        AttributeInstance a = p.getAttribute(attribute);
        if (a == null) return;
        AttributeModifier has = a.getModifier(GAIN);
        if ((has == null ? 0.0 : has.amount()) == amount) return;
        if (amount == 0.0) a.removeModifier(GAIN);
        else a.addOrUpdateTransientModifier(new AttributeModifier(GAIN, amount, op));
    }

    /** Puts the gains of the path and the magicule penalty on or takes them off (transient: never saved, so they cannot outlive the dungeon). */
    static void refresh(ServerPlayer p) {
        Path path = on(p, floor(p));
        gain(p, Attributes.LUCK, path.luck(), AttributeModifier.Operation.ADD_VALUE);
        gain(p, Attributes.ARMOR, path.armour(), AttributeModifier.Operation.ADD_VALUE);
        gain(p, Attributes.ATTACK_DAMAGE, path.damage(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        AttributeInstance a = p.getAttribute(TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER);
        if (a == null) return;
        boolean want = cursed(p, Curse.DRAINED);
        if (want == a.hasModifier(DRAINED)) return;
        if (want) a.addOrUpdateTransientModifier(new AttributeModifier(DRAINED, -0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        else a.removeModifier(DRAINED);
    }

    // ------------------------------------------------------------------ commands
    /** {@code /multiverse path safe | hard | cursed}: what a click on the offer sends. Counts only for a player who is being asked on the stairs right now. */
    private static void onCommands(RegisterCommandsEvent e) {
        LiteralArgumentBuilder<CommandSourceStack> path = Commands.literal("path");
        for (Path x : Path.values()) path.then(Commands.literal(x.id()).executes(c -> pick(c.getSource().getPlayerOrException(), x)));
        e.getDispatcher().register(Commands.literal("multiverse").then(path));
    }

    private static int pick(ServerPlayer p, Path path) {
        Ask a = ASKED.get(p.getUUID());
        if (a == null || p.serverLevel().getGameTime() - a.seen > GONE || path == Path.CURSED && a.curse == null) {
            p.displayClientMessage(text(GoalText.PATH_NOT_NOW).withStyle(ChatFormatting.RED), true);
            return 0;
        }
        a.pick = path;
        return 1;
    }

    /** {@code /multiverse mega path status | set <player> <path> [curse] | clear <player>} (permission 2). {@code set} takes the path on the floor the player stands on. */
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("path").requires(s -> s.hasPermission(2))
                .then(Commands.literal("status").then(Commands.argument("player", EntityArgument.player()).executes(c -> say(c.getSource(), EntityArgument.getPlayer(c, "player")))))
                .then(Commands.literal("clear").then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                    save(EntityArgument.getPlayer(c, "player"), State.NONE);
                    return say(c.getSource(), EntityArgument.getPlayer(c, "player"));
                })))
                .then(Commands.literal("set").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("path", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Path.values()).map(Path::id), b))
                        .executes(c -> set(c.getSource(), EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "path"), Curse.WOUNDS.id()))
                        .then(Commands.argument("curse", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Curse.values()).map(Curse::id), b))
                                .executes(c -> set(c.getSource(), EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "path"), StringArgumentType.getString(c, "curse")))))));
    }

    private static int set(CommandSourceStack src, ServerPlayer p, String path, String curse) {
        Path x = named(Path.values(), path, null);
        Curse c = named(Curse.values(), curse, null);
        int f = MegaDungeon.in(p.level()) ? MegaDungeon.floorAt(p.level(), p.blockPosition()) : 0;
        if (x == null || c == null || f == 0) {
            src.sendFailure(Component.literal(f == 0 ? "The player must stand on a floor of the Mega-Dungeon." : "Paths: safe, hard, cursed. Curses: wounds, drained, watched."));
            return 0;
        }
        take(p, x, c, f);
        return say(src, p);
    }

    private static int say(CommandSourceStack src, ServerPlayer p) {
        State s = state(p);
        src.sendSuccess(() -> Component.literal(p.getGameProfile().getName() + ": path " + s.path().id() + " from floor " + s.floor() + (everyFloor() ? " (that floor only)" : " to " + PathRules.bossFloor(s.floor())) + ", weaker healing until floor " + s.weakUntil()
                + ", curse " + (s.curse() == null ? "none" : s.curse().id() + " until floor " + s.curseUntil()) + (on() ? "" : " (paths are switched off)")).withStyle(ChatFormatting.AQUA), false);
        return 1;
    }
}
