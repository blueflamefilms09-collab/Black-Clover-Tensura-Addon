package com.newuniverse.nusmp.arc.goku;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import com.newuniverse.nusmp.arc.ArcSpawner;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Why: the operator's door to the Goku boss ({@code /multiverse goku_boss ...}, permission 2): {@code spawn [pos]} puts one at the spot (at your feet by default; the same checks as every other
 * door: the {@code enabled} setting and the global cap of {@code globalCap}), {@code status} lists the live ones with their form, scaling reading and health, {@code clear} removes them all.
 * The normal arc doors ({@code /multiverse arc summon goku_boss}, the spawn egg) go through the same checks.
 */
public final class GokuBossCommand {
    private GokuBossCommand() {}

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("goku_boss").requires(s -> s.hasPermission(2))
                .then(Commands.literal("spawn").executes(ctx -> spawn(ctx, null))
                        .then(Commands.argument("pos", Vec3Argument.vec3()).executes(ctx -> spawn(ctx, Vec3Argument.getVec3(ctx, "pos")))))
                .then(Commands.literal("status").executes(GokuBossCommand::status))
                .then(Commands.literal("clear").executes(GokuBossCommand::clear))
                .then(Commands.literal("cc").executes(GokuBossCommand::ccStatus))
                .then(Commands.literal("form").then(Commands.argument("place", IntegerArgumentType.integer(0, 13)).executes(ctx -> ccForm(ctx, IntegerArgumentType.getInteger(ctx, "place")))))
                .then(Commands.literal("ep")
                        .then(Commands.literal("clear").executes(ctx -> ccEp(ctx, -1.0)))
                        .then(Commands.argument("value", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg(0.0, 1.0e30)).executes(ctx -> ccEp(ctx, com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(ctx, "value")))))
                .then(Commands.literal("moves").executes(GokuBossCommand::ccMoves))
                .then(Commands.literal("bosses").executes(GokuBossCommand::ccBosses))
                .then(Commands.literal("cast").then(Commands.argument("move", com.mojang.brigadier.arguments.StringArgumentType.word()).executes(ctx -> ccCast(ctx, com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "move")))))
                .then(levelNode());
    }

    /** {@code /multiverse goku level [set N]} (operators): Goku Omega's level, his experience, what he trained and what he has unlocked; {@code set N} puts him at the start of level N. Same as {@code goku_boss level}. */
    public static LiteralArgumentBuilder<CommandSourceStack> omegaNode() {
        return Commands.literal("goku").requires(s -> s.hasPermission(2)).then(levelNode());
    }

    private static LiteralArgumentBuilder<CommandSourceStack> levelNode() {
        return Commands.literal("level").executes(GokuBossCommand::level)
                .then(Commands.literal("set").then(Commands.argument("n", IntegerArgumentType.integer(1, GokuOmegaMath.HARD_MAX_LEVEL)).executes(ctx -> setLevel(ctx, IntegerArgumentType.getInteger(ctx, "n")))));
    }

    private static int level(CommandContext<CommandSourceStack> ctx) {
        GokuWorld w = GokuWorld.get(ctx.getSource().getServer());
        GokuOmegaMath.Progress p = w.progress;
        int cap = GokuBossConfig.omegaLevelCap(), lv = p.level(cap);
        ok(ctx, "Goku Omega is " + (GokuBossConfig.omega() ? "ON" : "OFF (setting goku_boss.omega.enabled)") + ": level " + lv + "/" + cap + ", " + p.xp + " experience"
                + (lv < cap ? ", " + (GokuOmegaMath.totalXpFor(lv + 1) - p.xp) + " to the next" : ", at the cap") + ".");
        ok(ctx, "Trained today " + p.trainToday + "/" + GokuBossConfig.get(GokuBossConfig.OMEGA_TRAINING_DAILY) + " (training " + (GokuBossConfig.omegaTraining() ? "on" : "off")
                + "), fights today " + p.fightToday + "/" + GokuBossConfig.get(GokuBossConfig.OMEGA_FIGHT_DAILY) + "; he beat players in " + p.wins + " fight(s), took his bow " + p.farewells + " time(s), " + p.survived + " fight(s) ended with nobody left.");
        StringBuilder sb = new StringBuilder();
        for (GokuOmegaMath.Hack h : GokuOmegaMath.Hack.values()) sb.append(sb.length() > 0 ? ", " : "").append(h.name().toLowerCase(java.util.Locale.ROOT)).append(h.unlocked(lv) ? "" : " (level " + h.unlock + ")");
        return ok(ctx, "Hacks: " + sb + ".");
    }

    private static int setLevel(CommandContext<CommandSourceStack> ctx, int n) {
        GokuWorld w = GokuWorld.get(ctx.getSource().getServer());
        w.progress.setLevel(n);
        w.setDirty();
        for (GokuBoss b : GokuBoss.live()) {
            b.omega().refreshLevel();
            b.rescanSoon();
        }
        return ok(ctx, "Goku is now at the start of level " + w.level() + (n > GokuBossConfig.omegaLevelCap() ? " (the setting goku_boss.omega.levelCap holds him at " + GokuBossConfig.omegaLevelCap() + ")" : "") + ".");
    }

    private static int fail(CommandContext<CommandSourceStack> ctx, String text) {
        ctx.getSource().sendFailure(Component.literal(text));
        return 0;
    }

    private static int ok(CommandContext<CommandSourceStack> ctx, String text) {
        ctx.getSource().sendSuccess(() -> Component.literal(text), false);
        return 1;
    }

    private static int spawn(CommandContext<CommandSourceStack> ctx, Vec3 at) {
        ServerLevel sl = ctx.getSource().getLevel();
        if (at == null && ctx.getSource().getPlayer() != null && com.newuniverse.nusmp.arc.realm.BossRealm.open(ctx.getSource().getPlayer(), GokuBoss.CHARACTER)) return 1;   // the boss realm; an explicit position still spawns in place
        Vec3 pos = at != null ? at : ctx.getSource().getPosition();
        ArcSpawner.Result r = ArcSpawner.summon(sl, GokuBoss.CHARACTER, pos, ctx.getSource().getRotation().y, List.of(), true);
        return switch (r.outcome()) {
            case SPAWNED -> ok(ctx, "Son Goku appears. He is read at the strongest players near him (Existence Points first).");
            case DISABLED -> fail(ctx, "The Goku boss is switched off (anime_multiverse/goku-boss-server.toml: enabled).");
            case ALREADY_PRESENT -> fail(ctx, "Another Goku already stands within " + (int) GokuBosses.ARENA_CLEARANCE + " blocks of there (one boss per arena).");
            case FAILED -> fail(ctx, "Goku could not be summoned: " + GokuBossConfig.globalCap() + " of him already stand, or there is no room here.");
            default -> fail(ctx, "Goku could not be summoned (" + r.outcome() + ").");
        };
    }

    private static int status(CommandContext<CommandSourceStack> ctx) {
        List<GokuBoss> all = GokuBoss.live();
        if (all.isEmpty()) return ok(ctx, "No Goku boss stands in the world.");
        for (GokuBoss b : all) {
            ok(ctx, "Goku at " + (int) b.getX() + " " + (int) b.getY() + " " + (int) b.getZ() + ": " + GokuBoss.formName(b.formIdx()) + ", health " + (int) b.getHealth() + "/" + (int) b.getMaxHealth()
                    + ", read " + Math.round(b.reading().ep()) + " EP (" + b.reading().source().name().toLowerCase(java.util.Locale.ROOT) + "), " + b.countedPlayers() + " player(s), health x"
                    + String.format(java.util.Locale.ROOT, "%.2f", b.healthFactor()) + ", damage x" + String.format(java.util.Locale.ROOT, "%.2f", b.damageFactorValue()));
        }
        return all.size();
    }

    private static int clear(CommandContext<CommandSourceStack> ctx) {
        int n = 0;
        for (GokuBoss b : GokuBoss.live()) {
            b.discard();
            n++;
        }
        return ok(ctx, "Removed " + n + " Goku boss(es).") ;
    }

    // ================================================================ CC Goku (rule 23): see and reproduce everything without waiting
    private static int ccStatus(CommandContext<CommandSourceStack> ctx) {
        ok(ctx, "CC Goku is " + (GokuBossConfig.ccGoku() ? "ON" : "OFF (setting goku_boss.ccGoku)") + ": ccBaseEp " + GokuBossConfig.ccBaseEp() + ", ccPlayerMultiplier " + GokuBossConfig.ccPlayerMultiplier()
                + ", ccCapMargin " + GokuBossConfig.ccCapMargin() + ", ccNewMoves " + GokuBossConfig.ccNewMoves() + ", strongerThanGoku [" + GokuBossConfig.strongerThanGoku() + "], Tensura base EP cap "
                + String.format(java.util.Locale.ROOT, "%.4g", GokuEpCap.tensuraCap()) + ".");
        List<GokuBoss> all = GokuBoss.live();
        if (all.isEmpty()) return ok(ctx, "No Goku boss stands in the world (/multiverse goku_boss spawn).");
        for (GokuBoss b : all) {
            ok(ctx, "Goku: " + GokuBoss.formName(b.formIdx()) + " (place " + b.rank() + "/" + b.topRank() + ", " + (b.cc() ? "CC" : "old") + "), health " + (int) b.getHealth() + "/" + (int) b.getMaxHealth()
                    + ", health x" + String.format(java.util.Locale.ROOT, "%.2f", b.healthFactor()) + ", damage x" + String.format(java.util.Locale.ROOT, "%.2f", b.damageFactorValue()) + ", punch " + String.format(java.util.Locale.ROOT, "%.1f", b.base()));
            ok(ctx, "  EP: " + b.epReport());
            ok(ctx, String.format(java.util.Locale.ROOT, "  100 times (ccStrength %.0f): every hit on him is divided by %.1f (spiritual hits by %.1f); his attack factor is %.0f x his base punch of %d", GokuBossConfig.ccStrength(), b.toughness(), b.spiritToughness(), b.damageFactorValue(), (int) GokuBoss.CHARACTER.attack()));
        }
        return all.size();
    }

    private static int ccForm(CommandContext<CommandSourceStack> ctx, int place) {
        List<GokuBoss> all = GokuBoss.live();
        for (GokuBoss b : all) b.adminSetRank(place);
        return ok(ctx, "Put " + all.size() + " Goku boss(es) at place " + place + " of his order of play (0 Base ... 13 Mastered Ultra Instinct).");
    }

    private static int ccEp(CommandContext<CommandSourceStack> ctx, double value) {
        List<GokuBoss> all = GokuBoss.live();
        for (GokuBoss b : all) b.adminPlayerEp(value);
        return ok(ctx, value < 0 ? "Goku reads the real players again (" + all.size() + " boss(es))." : "Goku reads a strongest player with " + String.format(java.util.Locale.ROOT, "%.4g", value) + " EP (" + all.size() + " boss(es)).");
    }

    private static int ccMoves(CommandContext<CommandSourceStack> ctx) {
        List<GokuBoss> all = GokuBoss.live();
        int rank = all.isEmpty() ? 0 : all.get(0).rank();
        for (CcGokuMoveTable.Row r : CcGokuMoveTable.ROWS) {
            boolean in = CcGokuMoveTable.allowedAt(r.id(), rank), coded = !r.isNew() || CcGokuMoves.coded(r.id());
            ok(ctx, (in ? "[now] " : "      ") + r.id() + (r.isNew() ? " (new" + (coded ? "" : ", not coded yet") + ")" : "") + ": hit x" + r.hit() + ", at most " + Math.round(r.share() * 100) + " % of a player's health, wait " + r.waitSeconds() + " s, from " + r.fromForm() + (r.lastForm().isEmpty() ? "" : " to " + r.lastForm()));
        }
        return CcGokuMoveTable.ROWS.size();
    }

    private static int ccCast(CommandContext<CommandSourceStack> ctx, String id) {
        var player = ctx.getSource().getPlayer();
        List<GokuBoss> all = GokuBoss.live();
        if (all.isEmpty()) return fail(ctx, "No Goku boss stands in the world.");
        if (player == null) return fail(ctx, "Run this as a player: he casts it at you.");
        GokuBoss b = all.get(0);
        for (GokuBoss o : all) if (o.distanceToSqr(player) < b.distanceToSqr(player)) b = o;
        if (!b.adminCast(id, player)) return fail(ctx, "He has no move called " + id + " (see /multiverse goku_boss moves).");
        return ok(ctx, "Goku casts " + id + " at you now (warning first, then the move; no cooldown, no form check).");
    }

    /** Goku against every other boss alive in the loaded levels (step 6): EP against 90 % of his Base EP, health and damage against his own. Reaches the labyrinth guardians and anything else that carries the boss identity. */
    private static int ccBosses(CommandContext<CommandSourceStack> ctx) {
        var server = ctx.getSource().getServer();
        double top = com.newuniverse.nusmp.boss.rules.BossEpScale.readPlayers(ctx.getSource().getLevel())[0];
        double base = CcGokuRules.baseEp(top, GokuBossConfig.ccBaseEp(), GokuBossConfig.ccPlayerMultiplier());
        var sheet = GokuOmega.sheet();
        double hp = sheet.health() * Math.max(1.0, GokuOmega.floors()[0]), atk = sheet.attack() * Math.max(1.0, GokuOmega.floors()[1]);
        ok(ctx, String.format(java.util.Locale.ROOT, "Goku here (strongest player %.4g EP): Base EP %.4g, other bosses at most %.4g EP; his health floor is about %.0f and his hit floor about %.1f before EP scaling.", top, base, base * CcGokuRules.OTHERS, hp, atk));
        List<GokuBossAudit.Live> live = GokuBossAudit.live(server, 40);
        int over = 0;
        for (GokuBossAudit.Live b : live) {
            boolean listed = CcGokuRules.listed(GokuBossConfig.strongerThanGoku(), b.id()), tooStrong = !listed && b.ep() > base * CcGokuRules.OTHERS + 1.0;
            if (tooStrong) over++;
            ok(ctx, (tooStrong ? "[OVER] " : "       ") + b.id() + ": EP " + String.format(java.util.Locale.ROOT, "%.4g", b.ep()) + ", health " + (int) b.health() + ", attack " + String.format(java.util.Locale.ROOT, "%.1f", b.attack()) + (listed ? " (on strongerThanGoku)" : ""));
        }
        return ok(ctx, live.size() + " other boss(es) alive; " + over + " above the EP rule (the boss sweep lowers them within 5 s). Types read for health and damage: " + GokuBossAudit.typeSheets().size() + ".");
    }
}
