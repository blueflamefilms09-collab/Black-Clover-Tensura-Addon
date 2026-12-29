package com.newuniverse.nusmp.labyrinth.mega.system;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Why: the owner's hands on the dungeon's report and the shadows, under {@code /multiverse mega} (permission 2): {@code floor [player]} shows the floor report, {@code core give [player]} hands
 * over a Shadow Core, {@code minions clear [player]} releases every shadow.
 */
public final class SystemCommand {
    private SystemCommand() {}

    @FunctionalInterface
    private interface PlayerAction {
        int run(CommandSourceStack src, ServerPlayer target) throws CommandSyntaxException;
    }

    /** The {@code system} node: {@code floor | core | minions}. */
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("system").requires(s -> s.hasPermission(2))
                .then(withPlayer("floor", SystemCommand::floorReport))
                .then(Commands.literal("core").then(withPlayer("give", SystemCommand::giveCore)))
                .then(Commands.literal("minions").then(withPlayer("clear", SystemCommand::clearMinions)));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> withPlayer(String name, PlayerAction action) {
        return Commands.literal(name)
                .executes(ctx -> action.run(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                .then(Commands.argument("player", EntityArgument.player()).executes(ctx -> action.run(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"))));
    }

    private static int ok(CommandSourceStack s, MutableComponent c) {
        s.sendSuccess(() -> c, false);
        return 1;
    }

    private static int error(CommandSourceStack s, MutableComponent c) {
        s.sendFailure(c);
        return 0;
    }

    private static Component who(ServerPlayer p) { return p.getDisplayName(); }

    // ================================================================ 1.94.0: the floor report
    /** {@code floor [player]}: builds the floor report (theme, mechanics, depth) for the place the player stands on, sends it to their window and prints it to the operator. */
    private static int floorReport(CommandSourceStack src, ServerPlayer p) {
        int floor = FloorInfo.floorOf(p);
        if (floor == 0) return error(src, SystemMsg.text(FloorInfoText.CMD_NOT_HERE));
        FloorCard card = FloorInfo.build(p, floor, 0, FloorInfoRules.Reason.REQUEST);
        FloorInfo.show(p, floor, 0, FloorInfoRules.Reason.REQUEST);
        ok(src, SystemMsg.text(FloorInfoText.CMD_SENT, who(p)));
        for (FloorCardLines.Line l : FloorCardLines.compose(card, FloorInfo.serverTr(), "", false)) ok(src, Component.literal(l.text()));
        return 1;
    }

    private static int giveCore(CommandSourceStack src, ServerPlayer p) {
        ItemStack core = ShadowCoreItem.create();
        if (!p.getInventory().add(core)) p.drop(core, false);
        return ok(src, SystemMsg.text(SystemText.CMD_CORE_GIVEN, who(p)));
    }

    private static int clearMinions(CommandSourceStack src, ServerPlayer p) {
        int n = ShadowMinions.dismissAll(src.getServer(), p.getUUID());
        return ok(src, SystemMsg.text(SystemText.CMD_MINIONS_CLEARED, n, who(p)));
    }
}
