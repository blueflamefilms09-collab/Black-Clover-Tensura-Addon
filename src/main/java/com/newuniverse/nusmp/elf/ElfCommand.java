package com.newuniverse.nusmp.elf;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Function;

/**
 * Why (5.47.0): {@code /multiverse elves ...}. {@code status}, {@code join}, {@code decline}, {@code bond} and {@code release} are for players (the invitation's buttons run them);
 * {@code start} (at your feet) and {@code stop} are for operators.
 */
public final class ElfCommand {
    private ElfCommand() {}

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("elves")
                .then(Commands.literal("status").executes(ctx -> say(ctx.getSource(), ElfEvent.status())))
                .then(player("join", ElfEvent::join))
                .then(player("decline", ElfEvent::decline))
                .then(player("bond", ElfEvent::bond))
                .then(player("release", ElfEvent::release))
                .then(Commands.literal("start").requires(s -> s.hasPermission(2)).executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    String no = ElfEvent.start(p.server, p.serverLevel(), p.position());
                    return say(ctx.getSource(), no == null ? "The Elf Reincarnation begins. The invitation is out." : no);
                }))
                .then(Commands.literal("palace").requires(s -> s.hasPermission(2)).executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    var server = p.server;
                    var lvl = com.newuniverse.nusmp.elf.palace.PalaceService.level(server);
                    if (lvl == null) return say(ctx.getSource(), "The shadow_palace dimension is not loaded.");
                    if (!com.newuniverse.nusmp.elf.palace.PalaceService.built(server)) {
                        com.newuniverse.nusmp.elf.palace.PalaceService.ensureBuilt(server);
                        return say(ctx.getSource(), "The palace is being built (about a minute). Run this again after.");
                    }
                    var a = com.newuniverse.nusmp.elf.palace.PalaceService.arrival(0);
                    p.teleportTo(lvl, a.x, a.y, a.z, 0f, 0f);
                    return say(ctx.getSource(), "Welcome to the Shadow Palace.");
                }))
                .then(Commands.literal("stop").requires(s -> s.hasPermission(2)).executes(ctx -> {
                    ElfEvent.stop(ctx.getSource().getServer(), "The event was stopped.");
                    return say(ctx.getSource(), "Stopped.");
                }));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> player(String name, Function<ServerPlayer, String> action) {
        return Commands.literal(name).executes(ctx -> say(ctx.getSource(), action.apply(ctx.getSource().getPlayerOrException())));
    }

    private static int say(CommandSourceStack src, String text) {
        src.sendSuccess(() -> Component.literal(text), false);
        return 1;
    }
}
