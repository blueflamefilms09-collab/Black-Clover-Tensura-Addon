package com.newuniverse.nusmp.gacha;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Why (rule 23): admin way to test the Unlimited Gacha without waiting for the day or the cooldown. {@code /multiverse gacha status|rolls <player> <n>|shards <player> <n>|cooldown <player>|reset <player>} (permission 2).
 * {@code rolls} gives back n of today's rolls, {@code shards} adds Fate Shards (negative takes them), {@code cooldown} clears the roll cooldown, {@code reset} gives all of today's rolls, the cooldown and the pity back. No tick work.
 */
public final class GachaCommand {
    private GachaCommand() {}

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("gacha").requires(s -> s.hasPermission(2))
                .then(Commands.literal("status").then(Commands.argument("player", EntityArgument.player()).executes(GachaCommand::status)))
                .then(Commands.literal("rolls").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("n", IntegerArgumentType.integer(1, 1000)).executes(c -> rolls(c, IntegerArgumentType.getInteger(c, "n"))))))
                .then(Commands.literal("shards").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("n", IntegerArgumentType.integer(-1000000, 1000000)).executes(GachaCommand::shards))))
                .then(Commands.literal("cooldown").then(Commands.argument("player", EntityArgument.player()).executes(GachaCommand::cooldown)))
                .then(Commands.literal("density").then(Commands.argument("value", IntegerArgumentType.integer(0, 6)).executes(GachaCommand::density)))
                .then(Commands.literal("reset").then(Commands.argument("player", EntityArgument.player()).executes(c -> rolls(c, 100000))));
    }

    private static int status(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        GachaState s = GachaService.adminState(p);
        int today = GachaRules.dayOf(System.currentTimeMillis());
        c.getSource().sendSuccess(() -> Component.literal(p.getName().getString() + ": rolls today " + s.rollsToday(today) + ", Fate Shards " + s.shards() + ", pity UR " + s.pityUr() + " / SUR " + s.pitySur() + ", cards " + s.owned()), false);
        return 1;
    }

    private static int rolls(CommandContext<CommandSourceStack> c, int n) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        GachaState s = GachaService.adminState(p);
        s.refundRolls(GachaRules.dayOf(System.currentTimeMillis()), n);
        if (n >= 100000) { s.clearCooldown(); s.setPity(new int[]{0, 0}); }
        c.getSource().sendSuccess(() -> Component.literal("Gave " + p.getName().getString() + (n >= 100000 ? " a full gacha reset." : " " + n + " rolls back today.")), true);
        return 1;
    }

    private static int shards(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        int n = IntegerArgumentType.getInteger(c, "n");
        GachaService.adminState(p).addShards(n);
        c.getSource().sendSuccess(() -> Component.literal("Fate Shards of " + p.getName().getString() + " changed by " + n + "."), true);
        return 1;
    }

    /** 0 = the place decides (default), 1-6 = every density-aware system uses this one. Sets the game rule nusmpDensityOverride. */
    private static int density(CommandContext<CommandSourceStack> c) {
        int v = IntegerArgumentType.getInteger(c, "value");
        var rule = com.newuniverse.nusmp.NUGameRules.DENSITY_OVERRIDE;
        if (rule != null) c.getSource().getServer().getGameRules().getRule(rule).set(v, c.getSource().getServer());
        c.getSource().sendSuccess(() -> Component.literal(v == 0 ? "Mana density follows the place again." : "Mana density is fixed at " + v + " everywhere."), true);
        return 1;
    }

    private static int cooldown(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        GachaService.adminState(p).clearCooldown();
        c.getSource().sendSuccess(() -> Component.literal("Roll cooldown cleared for " + p.getName().getString() + "."), true);
        return 1;
    }
}
