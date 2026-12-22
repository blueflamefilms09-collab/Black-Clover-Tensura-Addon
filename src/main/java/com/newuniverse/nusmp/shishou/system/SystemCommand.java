package com.newuniverse.nusmp.shishou.system;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;

/**
 * Why (owner rule 21, admin tools for every system): {@code /multiverse shishou system ...} for operators (permission 2) to reproduce any state of the Shinso System / System Lady without playing for it: show the record,
 * set the story stage, give points, set Authority, set the Shinso System mastery of the command's player, grant or revoke a node, end the timers and rests. It only edits the one world record on the server and then
 * re-syncs skills and the screen of the wielder; nothing here runs per tick.
 */
public final class SystemCommand {
    private SystemCommand() {}

    private static String[] nodeIds() { return Arrays.stream(SystemRules.Node.values()).map(n -> n.id).toArray(String[]::new); }

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("system").requires(s -> s.hasPermission(2))
                .then(Commands.literal("status").executes(SystemCommand::status))
                .then(Commands.literal("stage").then(Commands.argument("n", IntegerArgumentType.integer(0, SystemState.STAGE_GOD)).executes(SystemCommand::stage)))
                .then(Commands.literal("points").then(Commands.argument("n", IntegerArgumentType.integer(0, 100000)).executes(SystemCommand::points)))
                .then(Commands.literal("authority").then(Commands.argument("n", LongArgumentType.longArg(0L, AuthorityRules.MAX)).executes(SystemCommand::authority)))
                .then(Commands.literal("mastery").then(Commands.argument("percent", IntegerArgumentType.integer(0, 100)).executes(SystemCommand::mastery)))
                .then(Commands.literal("node")
                        .then(Commands.literal("grant").then(Commands.argument("id", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(nodeIds(), b)).executes(c -> node(c, true))))
                        .then(Commands.literal("revoke").then(Commands.argument("id", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(nodeIds(), b)).executes(c -> node(c, false)))))
                .then(Commands.literal("auto").then(Commands.argument("cast", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(SystemCastRules.Cast.values()).map(x -> x.id).toArray(String[]::new), b))
                        .then(Commands.literal("on").executes(c -> auto(c, true))).then(Commands.literal("off").executes(c -> auto(c, false)))))
                .then(Commands.literal("switch").then(Commands.argument("which", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(new String[]{"chatter", "top_priority", "forecast", "sword_ai"}, b))
                        .then(Commands.literal("on").executes(c -> sw(c, true))).then(Commands.literal("off").executes(c -> sw(c, false)))))
                .then(Commands.literal("cast").then(Commands.argument("cast", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(SystemCastRules.Cast.values()).map(x -> x.id).toArray(String[]::new), b)).executes(SystemCommand::castNow)))
                .then(Commands.literal("library")
                        .then(Commands.literal("learn").then(Commands.argument("book", IntegerArgumentType.integer(0, SystemLibraryRules.BOOKS - 1)).then(Commands.argument("skill", IntegerArgumentType.integer(0, SystemLibraryRules.SKILLS_PER_BOOK - 1)).executes(SystemCommand::libLearn))))
                        .then(Commands.literal("xp").then(Commands.argument("skill", IntegerArgumentType.integer(0, SystemLibraryRules.SKILLS - 1)).then(Commands.argument("xp", IntegerArgumentType.integer(0, SystemLibraryRules.MAX_XP)).executes(SystemCommand::libXp))))
                        .then(Commands.literal("clear").executes(c -> libSet(c, 0L, "cleared")))
                        .then(Commands.literal("all").executes(c -> libSet(c, -1L, "all learned")))
                        .then(Commands.literal("rest").then(Commands.argument("seconds", IntegerArgumentType.integer(0, 86400)).executes(SystemCommand::libRest)))
                        .then(Commands.literal("status").executes(SystemCommand::libStatus)))
                .then(Commands.literal("mastery").then(Commands.argument("points", IntegerArgumentType.integer(0, SystemCastRules.MASTERY_MAX)).executes(SystemCommand::mastery)))
                .then(Commands.literal("form").then(Commands.argument("id", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(com.newuniverse.nusmp.shishou.ShishouForms.values()).map(x -> x.id).toArray(String[]::new), b)).executes(SystemCommand::formNow)))
                .then(Commands.literal("pet").executes(SystemCommand::pet))
                .then(Commands.literal("timers").executes(SystemCommand::timers));
    }

    private static int say(CommandContext<CommandSourceStack> c, String text) { c.getSource().sendSuccess(() -> Component.literal(text), false); return 1; }
    private static int fail(CommandContext<CommandSourceStack> c, String text) { c.getSource().sendFailure(Component.literal(text)); return 0; }

    private static SystemState state(CommandContext<CommandSourceStack> c) { MinecraftServer s = c.getSource().getServer(); return s == null ? null : SystemData.get(s).state(); }

    /** After an edit: save, give or take the skills of the wielder, refresh the screen if it is open. */
    private static void done(CommandContext<CommandSourceStack> c) {
        MinecraftServer s = c.getSource().getServer();
        SystemData.get(s).touch();
        ServerPlayer w = SystemService.adminWielder(s);
        if (w != null) { SystemService.syncSkills(w); SystemService.sendView(w, false, 0); }
    }

    private static int status(CommandContext<CommandSourceStack> c) {
        SystemState s = state(c);
        if (s == null) return fail(c, "No server.");
        long now = c.getSource().getLevel().getGameTime();
        return say(c, "System: stage " + s.stage() + ", rank " + s.rank() + ", stone value " + s.stone() + ", points " + s.points() + ", nodes 0x" + Long.toHexString(s.owned())
                + ", Authority " + s.authorityValue(now) + (s.authorityLocked(now) ? " (locked)" : "") + ", release " + (s.released(now) ? "running" : s.canRelease(now) ? "ready" : "resting")
                + ", echoes " + s.echoes());
    }

    private static int stage(CommandContext<CommandSourceStack> c) {
        SystemState s = state(c);
        if (s == null) return fail(c, "No server.");
        int n = IntegerArgumentType.getInteger(c, "n");
        s.setStage(n);
        done(c);
        return say(c, "Stage set to " + s.stage() + " (0 none, 1 Shinso System, 2 System Lady, 3 silence, 4 God).");
    }

    private static int points(CommandContext<CommandSourceStack> c) {
        SystemState s = state(c);
        if (s == null) return fail(c, "No server.");
        s.givePoints(IntegerArgumentType.getInteger(c, "n"));
        done(c);
        return say(c, "Evolution points now " + s.points() + ".");
    }

    /** /multiverse shishou system auto <cast> on|off: whether she may use that cast on her own (the Casts page switch). */
    private static int auto(CommandContext<CommandSourceStack> c, boolean on) {
        SystemState s = state(c);
        if (s == null) return fail(c, "No server.");
        String id = StringArgumentType.getString(c, "cast");
        for (SystemCastRules.Cast k : SystemCastRules.Cast.values()) {
            if (!k.id.equals(id)) continue;
            if (SystemCastRules.autoOff(s.castOff(), k.ordinal()) == !on) { done(c); return say(c, k.english + " is already " + (on ? "on" : "off") + "."); }
            s.setCastOff(SystemCastRules.toggleAuto(s.castOff(), k.ordinal()));
            done(c);
            return say(c, k.english + " set " + (on ? "on" : "off") + " for her own use.");
        }
        return fail(c, "Unknown cast: " + id);
    }

    /** /multiverse shishou system switch chatter|top_priority|forecast on|off: the behaviour switches of the Casts page. */
    private static int sw(CommandContext<CommandSourceStack> c, boolean on) {
        SystemState s = state(c);
        if (s == null) return fail(c, "No server.");
        int i = switch (StringArgumentType.getString(c, "which")) { case "chatter" -> SystemCastRules.SW_CHATTER; case "top_priority" -> SystemCastRules.SW_TOP_PRIORITY; case "forecast" -> SystemCastRules.SW_FORECAST; case "sword_ai" -> SystemCastRules.SW_SWORD_AI; default -> -1; };
        if (i < 0) return fail(c, "Unknown switch.");
        if (SystemCastRules.switchOff(s.castOff(), i) == !on) { done(c); return say(c, "Already " + (on ? "on" : "off") + "."); }
        s.setCastOff(SystemCastRules.toggleSwitch(s.castOff(), i));
        done(c);
        return say(c, StringArgumentType.getString(c, "which") + " set " + (on ? "on" : "off") + ".");
    }

    private static int authority(CommandContext<CommandSourceStack> c) {
        SystemState s = state(c);
        if (s == null) return fail(c, "No server.");
        long now = c.getSource().getLevel().getGameTime();
        s.adminSetAuthority(now, LongArgumentType.getLong(c, "n"));
        done(c);
        return say(c, "Authority set to " + s.authorityValue(now) + ".");
    }

    private static int mastery(CommandContext<CommandSourceStack> c) {
        ServerPlayer p = c.getSource().getPlayer();
        if (p == null) return fail(c, "Run this as a player who has the Shinso System (/skilltest grant).");
        int pct = IntegerArgumentType.getInteger(c, "percent");
        return SystemService.adminSetMastery(p, pct) ? say(c, "Shinso System mastery set to " + pct + "%.") : fail(c, "You do not have the Shinso System skill (use /skilltest grant).");
    }

    private static int node(CommandContext<CommandSourceStack> c, boolean grant) {
        SystemState s = state(c);
        if (s == null) return fail(c, "No server.");
        String id = StringArgumentType.getString(c, "id");
        SystemRules.Node n = Arrays.stream(SystemRules.Node.values()).filter(x -> x.id.equals(id)).findFirst().orElse(null);
        if (n == null) return fail(c, "Unknown node '" + id + "'. Nodes: " + String.join(", ", nodeIds()));
        if (grant) s.adminGrant(n); else s.adminRevoke(n);
        done(c);
        return say(c, (grant ? "Granted " : "Revoked ") + n.english + ".");
    }

    /** /multiverse shishou system cast <id>: runs that cast now for the command's player, free of Authority and of the release lock and ignoring its node (an admin test of every cast, rule 21/23). */
    /** /multiverse shishou system form <longsword|katana|spear|twin|armour>: puts the sword in your hand into that form (rules 21, 23). */
    private static int formNow(CommandContext<CommandSourceStack> c) {
        ServerPlayer p = c.getSource().getPlayer();
        if (p == null) return fail(c, "Run this as a player.");
        com.newuniverse.nusmp.shishou.ShishouForms f = com.newuniverse.nusmp.shishou.ShishouForms.byId(StringArgumentType.getString(c, "id"));
        if (f == null) return fail(c, "Unknown form.");
        return com.newuniverse.nusmp.shishou.ShishouFormService.set(p, f) ? say(c, "Form: " + f.english) : fail(c, "Hold your Shishou sword.");
    }

    private static int castNow(CommandContext<CommandSourceStack> c) {
        ServerPlayer p = c.getSource().getPlayer();
        if (p == null) return fail(c, "Run this as a player.");
        String id = StringArgumentType.getString(c, "cast");
        for (SystemCastRules.Cast k : SystemCastRules.Cast.values()) if (k.id.equals(id)) return SystemCast.exec(p, k.ordinal(), true) ? say(c, k.english + " cast.") : fail(c, k.english + " did not cast (rest or no target).");
        return fail(c, "Unknown cast: " + id);
    }

    /** /multiverse shishou system library learn <book> <skill> | clear | all | rest <seconds> | status: the Library state for tests (rule 21/23). */
    /** /multiverse shishou system library xp <skill 0-55> <xp>: learns the skill if needed and sets its XP (level = thresholds 10/30/60/100/150). */
    /** Admin test: every cast and form move to this mastery. */
    private static int mastery(com.mojang.brigadier.context.CommandContext<CommandSourceStack> c) {
        SystemData data = SystemData.get(c.getSource().getServer());
        int v = IntegerArgumentType.getInteger(c, "points");
        for (int i = 0; i < SystemCastRules.Cast.values().length; i++) data.state().setCastMastery(i, v);
        for (int i = 0; i < com.newuniverse.nusmp.shishou.ShishouForms.values().length; i++) data.state().setFormMastery(i, v);
        data.touch();
        c.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("Every skill and form move is at mastery " + v + "."), true);
        return 1;
    }

    private static int libXp(CommandContext<CommandSourceStack> c) {
        SystemState s = state(c);
        if (s == null) return fail(c, "No server.");
        s.adminXp(IntegerArgumentType.getInteger(c, "skill"), IntegerArgumentType.getInteger(c, "xp"));
        done(c);
        return say(c, "Library skill " + IntegerArgumentType.getInteger(c, "skill") + " now level " + SystemLibraryRules.levelOf(s.libXp()[IntegerArgumentType.getInteger(c, "skill")]));
    }

    private static int libLearn(CommandContext<CommandSourceStack> c) {
        SystemState s = state(c);
        if (s == null) return fail(c, "No server.");
        s.libLearn(IntegerArgumentType.getInteger(c, "book"), IntegerArgumentType.getInteger(c, "skill"));
        done(c);
        return say(c, "Library skills learned: " + SystemLibraryRules.learnedCount(s.libLearned()) + " of " + SystemLibraryRules.BOOKS * SystemLibraryRules.SKILLS_PER_BOOK + ".");
    }

    private static int libSet(CommandContext<CommandSourceStack> c, long mask, String what) {
        SystemState s = state(c);
        if (s == null) return fail(c, "No server.");
        s.adminLibrary(mask, 0L, 0);
        done(c);
        return say(c, "Library " + what + "; the desk is free and the pity is reset.");
    }

    private static int libRest(CommandContext<CommandSourceStack> c) {
        SystemState s = state(c);
        if (s == null) return fail(c, "No server.");
        long now = c.getSource().getLevel().getGameTime();
        s.libRest(now + IntegerArgumentType.getInteger(c, "seconds") * 20L);
        done(c);
        return say(c, "The desk rests for " + IntegerArgumentType.getInteger(c, "seconds") + " s.");
    }

    private static int libStatus(CommandContext<CommandSourceStack> c) {
        SystemState s = state(c);
        if (s == null) return fail(c, "No server.");
        long now = c.getSource().getLevel().getGameTime();
        return say(c, "Library: " + SystemLibraryRules.learnedCount(s.libLearned()) + " skills (mask 0x" + Long.toHexString(s.libLearned()) + "), desk " + (now < s.libReadyAt() ? "resting " + SystemRules.seconds(s.libReadyAt() - now) + " s" : "free") + ", failed tries " + s.libFails() + ".");
    }

    private static int timers(CommandContext<CommandSourceStack> c) {
        SystemState s = state(c);
        if (s == null) return fail(c, "No server.");
        s.adminResetTimers();
        done(c);
        return say(c, "Potential Release and Authority timers and rests cleared.");
    }

    /** Why a thrown sword does or does not fight: prints his body's state (owner found, form, pet state, order, target, mana share, the setting). For testing (permission 2). */
    private static int pet(CommandContext<CommandSourceStack> c) {
        MinecraftServer server = c.getSource().getServer();
        if (!com.newuniverse.nusmp.shishou.ShishouData.bound()) return fail(c, "No Shishou data.");
        var cap = com.newuniverse.nusmp.shishou.ShishouData.get().cap();
        say(c, "Form " + cap.form() + ", owner " + cap.owner() + ", body " + cap.entity() + ", dim " + cap.dim() + ", pet.mode " + com.newuniverse.nusmp.shishou.ShishouConfig.petMode() + ", leash " + com.newuniverse.nusmp.shishou.ShishouConfig.minionLeash());
        if (cap.entity() == null) return say(c, "No body in the world (he is in a hand or an inventory).");
        for (net.minecraft.server.level.ServerLevel l : server.getAllLevels()) {
            if (l.getEntity(cap.entity()) instanceof com.newuniverse.nusmp.shishou.ShishouEntity e) {
                var t = e.getTarget();
                return say(c, "Body in " + l.dimension().location() + " at " + e.blockPosition().toShortString() + ": minion " + e.isMinion() + ", pet " + e.isPet() + ", owner online " + (e.owner() != null) + ", order " + e.order() + ", state " + e.petState()
                        + ", target " + (t == null ? "none" : t.getType().toShortString() + " valid=" + e.isValidTarget(t)) + ", dormant " + e.isDormant());
            }
        }
        return say(c, "The body is not in a loaded dimension.");
    }
}
