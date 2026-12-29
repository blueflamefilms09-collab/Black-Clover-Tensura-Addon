package com.newuniverse.nusmp.thread;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Function;

/** Why: {@code /multiverse rouge open|close|roll <player>} (permission 2), so an admin can test Rouge's unlock without fighting the Witch Queen. */
public final class RougeCommand {
    private RougeCommand() {}

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("rouge").requires(s -> s.hasPermission(2))
                .then(action("open", p -> RougeUnlock.open(p) ? "Rouge's page is open for good" : "no Thread grimoire"))
                .then(action("close", p -> RougeUnlock.close(p) ? "Rouge's page is closed" : "no Thread grimoire (a win on record was forgotten)"))
                .then(action("roll", p -> {
                    int percent = (int) Math.round(RougeUnlock.chance(p) * 100);
                    return switch (RougeUnlock.roll(p)) {
                        case NO_THREAD -> "no Thread grimoire";
                        case ALREADY_OPEN -> "Rouge's page is already open";
                        case WON -> "won Rouge (" + percent + "% chance)";
                        case LOST -> "did not win Rouge (" + percent + "% chance)";
                    };
                }));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> action(String word, Function<ServerPlayer, String> run) {
        return Commands.literal(word).then(Commands.argument("player", EntityArgument.player()).executes(ctx -> say(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), run)));
    }

    private static int say(CommandSourceStack s, ServerPlayer p, Function<ServerPlayer, String> run) {
        String line = p.getGameProfile().getName() + ": " + run.apply(p) + ".";
        s.sendSuccess(() -> Component.literal(line), true);
        return 1;
    }
}
