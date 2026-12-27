package com.newuniverse.nusmp.arc.nameless;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.newuniverse.nusmp.arc.ArcSpawner;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Why: the operator's door to Nameless ({@code /multiverse nameless_boss ...}, permission 2, also the admin test tool of rule 21): {@code spawn [pos]} puts one at the spot (the same checks as
 * every other door: the {@code enabled} setting and the global cap), {@code status} lists the live ones with phase, lock, grudge and health, {@code breaklock} breaks the Untouchable lock of
 * every live one (the stand-in for the steal and the furnace until those exist), {@code clear} removes them all. The normal arc doors ({@code /multiverse arc summon nameless_lich}, the
 * spawn egg) go through the same checks.
 */
public final class NamelessCommand {
    private NamelessCommand() {}

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("nameless_boss").requires(s -> s.hasPermission(2))
                .then(Commands.literal("spawn").executes(ctx -> spawn(ctx, null))
                        .then(Commands.argument("pos", Vec3Argument.vec3()).executes(ctx -> spawn(ctx, Vec3Argument.getVec3(ctx, "pos")))))
                .then(Commands.literal("dungeon")
                        .then(Commands.literal("build").then(Commands.argument("floor", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 10)).executes(ctx -> {
                            int fl = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "floor");
                            net.minecraft.core.BlockPos at = net.minecraft.core.BlockPos.containing(ctx.getSource().getPosition());
                            String no = DungeonBuilder.start(ctx.getSource().getLevel(), fl, at);
                            return no != null ? fail(ctx, no) : ok(ctx, "Building floor " + fl + " (" + DungeonPlan.cellCount(fl) + " blocks, about " + (DungeonPlan.cellCount(fl) / DungeonBuilder.PER_TICK / 20 + 1) + " s) with its centre where you stand.");
                        })))
                        .then(Commands.literal("build_all").executes(ctx -> {
                            String no = DungeonBuilder.startAll(ctx.getSource().getLevel(), net.minecraft.core.BlockPos.containing(ctx.getSource().getPosition()));
                            return no != null ? fail(ctx, no) : ok(ctx, "Building all ten floors downward from here (floor 1 at your feet), joined by ladders. This takes about a minute and carves " + (DungeonPlan.floorY(1) - DungeonPlan.floorY(10)) + " blocks below you.");
                        }))
                        .then(Commands.literal("trap")
                                .then(Commands.literal("falling").executes(ctx -> trap(ctx, DungeonTraps.Kind.FALLING)))
                                .then(Commands.literal("poison").executes(ctx -> trap(ctx, DungeonTraps.Kind.POISON)))
                                .then(Commands.literal("teleport").executes(ctx -> trap(ctx, DungeonTraps.Kind.TELEPORT)))
                                .then(Commands.literal("safe").executes(ctx -> trap(ctx, DungeonTraps.Kind.SAFE)))
                                .then(Commands.literal("waves").executes(ctx -> trap(ctx, DungeonTraps.Kind.WAVES))))
                        .then(Commands.literal("populate").then(Commands.argument("floor", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 10)).executes(ctx -> populate(ctx, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "floor")))))
                        .then(Commands.literal("status").executes(ctx -> ok(ctx, DungeonBuilder.pending() + " floor(s) waiting to be built."))))
                .then(Commands.literal("floor")
                        .then(Commands.literal("knight").executes(ctx -> floor(ctx, LegendarySkeleton.CHARACTER)))
                        .then(Commands.literal("spearer").executes(ctx -> floor(ctx, ElderSpearer.CHARACTER)))
                        .then(Commands.literal("ogre").executes(ctx -> floor(ctx, OgreZombie.CHARACTER))))
                .then(Commands.literal("status").executes(NamelessCommand::status))
                .then(Commands.literal("breaklock").executes(NamelessCommand::breakLock))
                .then(Commands.literal("clear").executes(NamelessCommand::clear))
                .then(Commands.literal("grantpick").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> grantPick(ctx, EntityArgument.getPlayer(ctx, "player"), -1, false))
                        .then(Commands.argument("difficulty", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 4)).executes(ctx -> grantPick(ctx, EntityArgument.getPlayer(ctx, "player"), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "difficulty"), false))
                                .then(Commands.literal("great").executes(ctx -> grantPick(ctx, EntityArgument.getPlayer(ctx, "player"), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "difficulty"), true))))))
                .then(Commands.literal("clearpicks").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> { NamelessReward.clear(EntityArgument.getPlayer(ctx, "player")); return ok(ctx, "Every pending Veldanava pick is gone."); })))
                .then(Commands.literal("sceptre").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> { NamelessReward.giveSceptre(EntityArgument.getPlayer(ctx, "player")); return ok(ctx, "Gave the Hollow Sovereign's Sceptre."); })))
                .then(Commands.literal("menu").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> { NamelessReward.offer(EntityArgument.getPlayer(ctx, "player")); return ok(ctx, "Opened the Veldanava menu (only if a pick is pending)."); })))
                .then(Commands.literal("jean")
                        .then(Commands.literal("reset").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> { JeanQuest.reset(EntityArgument.getPlayer(ctx, "player")); return ok(ctx, "Jean's favour forgotten."); })))
                        .then(Commands.literal("finish").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> { JeanQuest.finish(EntityArgument.getPlayer(ctx, "player")); return ok(ctx, "Jean's favour finished (he will take them up)."); })))
                        .then(Commands.literal("island").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> { var pl = EntityArgument.getPlayer(ctx, "player"); return JeanQuest.ascend(pl, List.of()) ? ok(ctx, "Carried to the island.") : fail(ctx, "The island could not be reached."); })))
                        .then(Commands.literal("progress").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> { var pl = EntityArgument.getPlayer(ctx, "player"); return ok(ctx, pl.getName().getString() + ": stage " + com.newuniverse.nusmp.arc.story.ArcStory.questStage(pl, JeanDuVix.ID) + ", " + JeanQuest.kills(pl) + " / " + NamelessConfig.jeanKills() + " undead."); }))))
                .then(Commands.literal("picks").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> ok(ctx, EntityArgument.getPlayer(ctx, "player").getName().getString() + " has " + NamelessReward.pending(EntityArgument.getPlayer(ctx, "player")) + " pick(s) pending."))));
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
        Vec3 pos = at != null ? at : ctx.getSource().getPosition();
        ArcSpawner.Result r = ArcSpawner.summon(sl, NamelessBoss.CHARACTER, pos, ctx.getSource().getRotation().y, List.of(), true);
        return switch (r.outcome()) {
            case SPAWNED -> ok(ctx, "Nameless, King of the Dead, appears.");
            case DISABLED -> fail(ctx, "The Nameless boss is switched off (anime_multiverse/nameless-boss-server.toml: enabled).");
            case ALREADY_PRESENT -> fail(ctx, "Another Nameless already stands within " + (int) NamelessBosses.ARENA_CLEARANCE + " blocks of there (one boss per arena).");
            case FAILED -> fail(ctx, "Nameless could not be summoned: " + NamelessConfig.globalCap() + " of him already stand, or there is no room here.");
            default -> fail(ctx, "Nameless could not be summoned (" + r.outcome() + ").");
        };
    }

    /** Admin: spawns one of the island's floor bosses where the admin stands (floor 9 knight, floor 8 spearer, floor 2 ogre). */
    private static int floor(CommandContext<CommandSourceStack> ctx, com.newuniverse.nusmp.arc.ArcCharacter who) {
        ArcSpawner.Result r = ArcSpawner.summon(ctx.getSource().getLevel(), who, ctx.getSource().getPosition(), ctx.getSource().getRotation().y, List.of(), true);
        return r.outcome() == ArcSpawner.Outcome.SPAWNED ? ok(ctx, who.name() + " appears.") : fail(ctx, who.name() + " could not be summoned (" + r.outcome() + ").");
    }

    /** Admin: puts a floor's occupant (elite or boss) where the admin stands. */
    private static int populate(CommandContext<CommandSourceStack> ctx, int floor) {
        String id = DungeonPlan.occupant(floor);
        com.newuniverse.nusmp.arc.ArcCharacter who = id == null ? null : com.newuniverse.nusmp.arc.ArcRoster.byId(id);
        if (who == null) return fail(ctx, "Floor " + floor + " has no occupant registered.");
        ArcSpawner.Result r = ArcSpawner.summon(ctx.getSource().getLevel(), who, ctx.getSource().getPosition(), ctx.getSource().getRotation().y, List.of(), true);
        return r.outcome() == ArcSpawner.Outcome.SPAWNED ? ok(ctx, who.name() + " stands on floor " + floor + ".") : fail(ctx, who.name() + " could not be summoned (" + r.outcome() + ").");
    }

    /** Admin: lays a 3x3 test tile of a trap under the admin's feet (the falling floor also gets its pit). */
    private static int trap(CommandContext<CommandSourceStack> ctx, DungeonTraps.Kind kind) {
        net.minecraft.core.BlockPos at = net.minecraft.core.BlockPos.containing(ctx.getSource().getPosition()).below();
        DungeonTraps.lay(ctx.getSource().getLevel(), at.offset(4, 0, 0), kind);
        return ok(ctx, "A " + kind.name().toLowerCase() + " trap tile lies 4 blocks east of you (step on it in survival).");
    }

    private static int status(CommandContext<CommandSourceStack> ctx) {
        List<NamelessBoss> all = NamelessBoss.live();
        if (all.isEmpty()) return ok(ctx, "No Nameless boss stands in the world.");
        for (NamelessBoss b : all) {
            ok(ctx, "Nameless at " + (int) b.getX() + " " + (int) b.getY() + " " + (int) b.getZ() + ": phase " + (b.phaseIdx() + 1) + " (" + NamelessMath.PHASE_NAMES[b.phaseIdx()] + "), lock "
                    + (b.lockUp() ? "UP" : "broken") + ", grudge " + b.grudge() + ", health " + (int) b.getHealth() + "/" + (int) b.getMaxHealth());
        }
        return all.size();
    }

    private static int breakLock(CommandContext<CommandSourceStack> ctx) {
        int n = 0;
        for (NamelessBoss b : NamelessBoss.live()) if (b.breakLock(NamelessMath.Cause.ADMIN)) n++;
        return n > 0 ? ok(ctx, "Broke the lock of " + n + " Nameless boss(es).") : fail(ctx, "No Nameless boss has a lock up.");
    }

    private static int grantPick(CommandContext<CommandSourceStack> ctx, net.minecraft.server.level.ServerPlayer p, int step, boolean great) {
        if (step < 0) NamelessReward.pay(List.of(p), java.util.Set.of(), () -> 1.0);   // a pick and the menu; the roll value 1.0 never wins the sceptre unless the chance is 1
        else { NamelessReward.grant(p, 1, step, great); NamelessReward.offer(p); }      // 0 Normal, 1 Trial, 2 Purgatory, 3 Abyss, 4 Hell
        return ok(ctx, "Granted a Veldanava pick to " + p.getName().getString() + ".");
    }

    private static int clear(CommandContext<CommandSourceStack> ctx) {
        int n = 0;
        for (NamelessBoss b : NamelessBoss.live()) {
            b.discard();
            n++;
        }
        return ok(ctx, "Removed " + n + " Nameless boss(es).");
    }
}
