package com.newuniverse.nusmp.wizard.tower;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.multiverse.WorldSites;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;

/** 7.26.0: {@code /multiverse tower ...} (operators): find it, go there, put one into an old world, edit it, refill the secret, line up the mages, hear the wizard call again. */
public final class GreatTowerCommands {
    private GreatTowerCommands() {}

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("tower").requires(s -> s.hasPermission(2))
                .then(Commands.literal("where").executes(ctx -> {
                    BlockPos a = find(ctx.getSource());
                    return a == null ? fail(ctx.getSource(), "This world has no great tower: its place was already explored land. /multiverse tower place puts one where you stand.")
                            : say(ctx.getSource(), "The great tower: " + a.getX() + " " + a.getY() + " " + a.getZ() + (standing(ctx.getSource(), a) ? "." : " (nobody has been there yet)."));
                }))
                .then(Commands.literal("jump").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    BlockPos a = find(ctx.getSource());
                    if (a == null) return fail(ctx.getSource(), "This world has no great tower.");
                    p.teleportTo(p.server.overworld(), a.getX() + 0.5, a.getY(), a.getZ() + 70.5, 180f, -15f);
                    return say(ctx.getSource(), "You stand on the tower's road.");
                }))
                .then(Commands.literal("place").executes(ctx -> say(ctx.getSource(), "This puts the great tower where you stand (you are moved to the end of its road), 113 x 153 blocks and 139 high, and what stands there now is gone for good. Sure? /multiverse tower place confirm"))
                        .then(Commands.literal("confirm").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            ServerLevel level = p.serverLevel();
                            if (level != p.server.overworld()) return fail(ctx.getSource(), "The tower stands in the Overworld.");
                            BlockPos a = p.blockPosition();
                            if (a.getY() + TowerPlan.get().y1 >= level.getMaxBuildHeight() || a.getY() + TowerPlan.get().y0 <= level.getMinBuildHeight()) return fail(ctx.getSource(), "Too high or too low here: the tower is 139 blocks tall.");
                            if (TowerSite.near(level, a, 260) != null) return fail(ctx.getSource(), "A great tower stands here already.");
                            CommandSourceStack src = ctx.getSource();
                            int z = a.getZ() + TowerPlan.get().z1 + 4;                                    // out of the way: the foundation comes where they stand
                            level.getChunk(a.getX() >> 4, z >> 4);
                            p.teleportTo(level, a.getX() + 0.5, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, a.getX(), z), z + 0.5, 180f, -20f);
                            TowerBuilder.place(level, a, () -> { TowerSite.record(level.dimension(), a); say(src, "The great tower stands."); });
                            return say(src, "The tower is being built. It takes about ten seconds.");
                        })))
                .then(Commands.literal("forget").executes(ctx -> {
                    BlockPos a = near(ctx.getSource());
                    if (a == null) return fail(ctx.getSource(), "No great tower within 160 blocks.");
                    WorldSites.get(ctx.getSource().getServer()).forget(WorldSites.Kind.GREAT_TOWER, a);
                    return say(ctx.getSource(), "This tower is only blocks now: not held, no wizard, no mages. Nothing was removed.");
                }))
                .then(Commands.literal("edit")
                        .then(Commands.literal("on").executes(ctx -> { TowerSite.editing(true); return say(ctx.getSource(), "The tower can be changed by everyone until /multiverse tower edit off, or until the server restarts."); }))
                        .then(Commands.literal("off").executes(ctx -> { TowerSite.editing(false); return say(ctx.getSource(), "The tower is held again."); })))
                .then(Commands.literal("light")
                        .then(Commands.literal("on").executes(ctx -> light(ctx.getSource(), true)))
                        .then(Commands.literal("off").executes(ctx -> light(ctx.getSource(), false))))
                .then(Commands.literal("secret").executes(ctx -> {
                    BlockPos a = near(ctx.getSource());
                    if (a == null) return fail(ctx.getSource(), "No great tower within 160 blocks.");
                    return TowerBuilder.fillSecret(ctx.getSource().getLevel(), a) ? say(ctx.getSource(), "The hidden chest holds its one item again.") : fail(ctx.getSource(), "The hidden chest is gone, or tower.secretItem names no item.");
                }))
                .then(Commands.literal("mages")
                        .executes(ctx -> say(ctx.getSource(), TowerMage.line(ctx.getSource().getPlayerOrException(), false) + " mages stand in front of you for one minute."))
                        .then(Commands.literal("reading").executes(ctx -> say(ctx.getSource(), TowerMage.line(ctx.getSource().getPlayerOrException(), true) + " mages read in front of you for one minute."))))
                .then(Commands.literal("call").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> {
                    ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                    TowerLife.forget(p);
                    return say(ctx.getSource(), "The wizard calls " + p.getName().getString() + " again as soon as they stand in the hall.");
                })));
    }

    private static int light(CommandSourceStack s, boolean on) {
        com.newuniverse.nusmp.multiverse.MultiverseConfig.TOWER_BRIGHT_INSIDE.set(on);
        com.newuniverse.nusmp.multiverse.MultiverseConfig.TOWER_BRIGHT_INSIDE.save();
        TowerBuilder.relight();
        return say(s, on ? "The great tower is bright inside. Its lights come on within a few seconds while somebody is in it." : "The great tower has only its candles again, within a few seconds while somebody is in it.");
    }

    private static BlockPos find(CommandSourceStack s) { return TowerSite.find(s.getServer(), BlockPos.containing(s.getPosition())); }

    private static BlockPos near(CommandSourceStack s) { return TowerSite.near(s.getLevel(), BlockPos.containing(s.getPosition()), 160); }

    private static boolean standing(CommandSourceStack s, BlockPos a) { return TowerSite.near(s.getServer().overworld(), a, 1) != null; }

    private static int say(CommandSourceStack s, String line) { s.sendSuccess(() -> Component.literal(line), true); return 1; }

    private static int fail(CommandSourceStack s, String line) { s.sendFailure(Component.literal(line)); return 0; }
}
