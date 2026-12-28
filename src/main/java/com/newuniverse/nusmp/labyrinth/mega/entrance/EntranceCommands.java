package com.newuniverse.nusmp.labyrinth.mega.entrance;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.labyrinth.gen.LabyrinthLocate;
import com.newuniverse.nusmp.multiverse.WorldSites;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;

/** 7.73.0: {@code /multiverse entrance jump | place confirm | forget | edit on|off} (operators): go there, put the new entrance into an old world, let go of one, change its blocks. */
public final class EntranceCommands {
    private EntranceCommands() {}

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("entrance").requires(s -> s.hasPermission(2))
                .then(Commands.literal("jump").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    ServerLevel over = p.server.overworld();
                    BlockPos a = LabyrinthLocate.nearestGate(over, p.level() == over ? p.blockPosition() : over.getSharedSpawnPos());
                    if (a == null) return fail(ctx.getSource(), "No way into the dungeon within " + LabyrinthLocate.LOCATE_RADIUS_CHUNKS + " chunks.");
                    p.teleportTo(over, a.getX() + 0.5, a.getY(), a.getZ() + 0.5, 115f, 10f);
                    return say(ctx.getSource(), "You stand at the dungeon's entrance.");
                }))
                .then(Commands.literal("place").executes(ctx -> say(ctx.getSource(), "This builds the dungeon's entrance where you stand: 87 x 87 blocks, 62 high and 36 deep. What stands there now is lost. Sure? /multiverse entrance place confirm"))
                        .then(Commands.literal("confirm").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            ServerLevel level = p.serverLevel();
                            if (level != p.server.overworld()) return fail(ctx.getSource(), "The entrance stands in the Overworld.");
                            BlockPos a = p.blockPosition();
                            if (a.getY() + EntrancePlan.TOP >= level.getMaxBuildHeight() || a.getY() + EntrancePlan.BOTTOM <= level.getMinBuildHeight()) return fail(ctx.getSource(), "Too high or too low here: it needs 62 blocks above you and 36 below.");
                            if (EntranceSite.near(level, a, 2 * EntrancePlan.REACH) != null) return fail(ctx.getSource(), "An entrance stands here already.");
                            if (com.newuniverse.nusmp.wizard.tower.TowerSite.near(level, a, 150) != null) return fail(ctx.getSource(), "The great Grimoire Tower stands too close.");
                            CommandSourceStack src = ctx.getSource();
                            int x = a.getX() + EntrancePlan.REACH + 4;                            // out of the way: the shaft comes where they stand
                            level.getChunk(x >> 4, a.getZ() >> 4);
                            p.teleportTo(level, x + 0.5, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, a.getZ()), a.getZ() + 0.5, 90f, -20f);
                            EntranceBuilder.place(level, a, () -> { EntranceSite.record(level.dimension(), a); say(src, "The entrance stands."); });
                            return say(src, "The entrance is being built. It takes about four seconds.");
                        })))
                .then(Commands.literal("forget").executes(ctx -> {
                    BlockPos a = EntranceSite.near(ctx.getSource().getLevel(), BlockPos.containing(ctx.getSource().getPosition()), 100);
                    if (a == null) return fail(ctx.getSource(), "No entrance within 100 blocks.");
                    WorldSites.get(ctx.getSource().getServer()).forget(WorldSites.Kind.DUNGEON_ENTRANCE, a);
                    return say(ctx.getSource(), "This entrance is only blocks now and can be changed by everyone. Its gate still works. Nothing was removed.");
                }))
                .then(Commands.literal("edit")
                        .then(Commands.literal("on").executes(ctx -> { EntranceSite.editing(true); return say(ctx.getSource(), "The entrance can be changed by everyone until /multiverse entrance edit off, or until the server restarts."); }))
                        .then(Commands.literal("off").executes(ctx -> { EntranceSite.editing(false); return say(ctx.getSource(), "The entrance is held again."); })));
    }

    private static int say(CommandSourceStack s, String line) { s.sendSuccess(() -> Component.literal(line), true); return 1; }

    private static int fail(CommandSourceStack s, String line) { s.sendFailure(Component.literal(line)); return 0; }
}
