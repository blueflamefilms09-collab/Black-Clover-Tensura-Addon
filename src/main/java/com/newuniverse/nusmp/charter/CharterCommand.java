package com.newuniverse.nusmp.charter;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.newuniverse.nusmp.core.discovery.DiscoveryKeys;
import com.newuniverse.nusmp.core.discovery.DiscoveryRules;
import com.newuniverse.nusmp.core.discovery.DiscoveryTracker;
import com.newuniverse.nusmp.grimoire.CanonBook;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;
import java.util.Map;

/**
 * {@code /multiverse charter ...}: attached to the multiverse root as {@code CharterCommand.addTo(root)}.
 * <ul>
 *   <li>{@code status}: who claimed which Charter Grimoire (anyone);</li>
 *   <li>{@code give <player> <bossId>} (permission 2): gives a grimoire without touching the world's lock;</li>
 *   <li>{@code master show [book]}, {@code master release <book>}, {@code master hand <book> <player>} (permission 2): the one-of-one lock of the character grimoires ({@link CanonLock});</li>
 *   <li>{@code reset <bossId>} (permission 4): clears the lock of one boss, for a grimoire that was lost for good. Logged as a warning.</li>
 * </ul>
 */
public final class CharterCommand {
    private CharterCommand() {}

    public static void addTo(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(node("charter"));
        root.then(node("canon"));      // the book is called the Canon Grimoire now: /multiverse canon ... does the same as /multiverse charter ... (the old word stays: scripts and datapacks use it)
    }

    private static LiteralArgumentBuilder<CommandSourceStack> node(String word) {
        return Commands.literal(word)
                .then(Commands.literal("status").executes(CharterCommand::status))
                .then(Commands.literal("give").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("boss", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(CharterTable.ids(), b))
                                        .executes(CharterCommand::give))))
                .then(Commands.literal("master").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("show").executes(CharterCommand::masters).then(book().executes(ctx -> withBook(ctx, CharterCommand::showMaster))))
                        .then(Commands.literal("release").then(book().executes(ctx -> withBook(ctx, CharterCommand::releaseMaster))))
                        .then(Commands.literal("hand").then(book().then(Commands.argument("player", EntityArgument.player()).executes(ctx -> withBook(ctx, CharterCommand::handMaster))))))
                .then(Commands.literal("reset").requires(s -> s.hasPermission(4))
                        .then(Commands.argument("boss", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(CharterTable.ids(), b))
                                .executes(CharterCommand::reset)));
    }

    // ---------------------------------------------------------------- the one-of-one character grimoires
    private interface OnBook { int run(CommandContext<CommandSourceStack> ctx, CanonBook book) throws CommandSyntaxException; }

    private static RequiredArgumentBuilder<CommandSourceStack, String> book() {
        return Commands.argument("book", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(CanonBook.values()).map(CanonBook::id), b));
    }

    private static int withBook(CommandContext<CommandSourceStack> ctx, OnBook run) throws CommandSyntaxException {
        CanonBook book = CanonBook.byId(StringArgumentType.getString(ctx, "book"));
        if (book != null) return run.run(ctx, book);
        ctx.getSource().sendFailure(Component.literal("Unknown character grimoire. Try one of the suggestions."));
        return 0;
    }

    private static int masters(CommandContext<CommandSourceStack> ctx) {
        Map<String, DropLedger.Claim> all = ModWorldDropData.get(ctx.getSource().getServer()).masters();
        ctx.getSource().sendSuccess(() -> Component.literal(all.isEmpty() ? "No character grimoire has a master yet." : "Character grimoires with a master:").withStyle(ChatFormatting.GOLD), false);
        all.forEach((id, c) -> ctx.getSource().sendSuccess(() -> Component.literal(" " + id + ": " + c.name() + ", since day " + c.day()), false));
        return all.size();
    }

    private static int showMaster(CommandContext<CommandSourceStack> ctx, CanonBook book) {
        DropLedger.Claim c = ModWorldDropData.get(ctx.getSource().getServer()).master(book.id());
        ctx.getSource().sendSuccess(() -> Component.literal(book.owner + "'s grimoire: " + (c == null ? "no master yet" : c.name() + ", since day " + c.day())), false);
        return c == null ? 0 : 1;
    }

    private static int releaseMaster(CommandContext<CommandSourceStack> ctx, CanonBook book) {
        DropLedger.Claim old = CanonLock.hand(ctx.getSource().getServer(), book, null, ctx.getSource().getTextName());
        if (old == null) {
            ctx.getSource().sendFailure(Component.literal(book.owner + "'s grimoire has no master."));
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Component.literal(book.owner + "'s grimoire is free again (it was " + old.name() + "'s). A copy " + old.name() + " still carries keeps working and claims it again at their next login unless someone binds it first."), true);
        return 1;
    }

    private static int handMaster(CommandContext<CommandSourceStack> ctx, CanonBook book) throws CommandSyntaxException {
        ServerPlayer to = EntityArgument.getPlayer(ctx, "player");
        DropLedger.Claim old = CanonLock.hand(ctx.getSource().getServer(), book, to, ctx.getSource().getTextName());
        ctx.getSource().sendSuccess(() -> Component.literal("Only " + to.getGameProfile().getName() + " can bind " + book.owner + "'s grimoire now" + (old == null ? "." : " (it was " + old.name() + "'s; a copy already bound is not taken away).")), true);
        return 1;
    }

    private static int status(CommandContext<CommandSourceStack> ctx) {
        MinecraftServer server = ctx.getSource().getServer();
        ModWorldDropData data = ModWorldDropData.get(server);
        ctx.getSource().sendSuccess(() -> Component.literal("Canon Grimoires:").withStyle(ChatFormatting.GOLD), false);
        for (CharterTable.Boss b : CharterTable.all()) {
            DropLedger.Claim c = data.claim(b.id());
            // 1.27.0 (discovery): a boss the player has not met (no grimoire of it found) stays "???"; operators and the console see all
            if (!DiscoveryTracker.canSee(ctx.getSource(), DiscoveryKeys.modItem(b.itemId())) && !DiscoveryTracker.canSee(ctx.getSource(), DiscoveryRules.bossKey(b.id()))) {
                ctx.getSource().sendSuccess(() -> Component.literal(" " + DiscoveryRules.QUESTION), false);
                continue;
            }
            ctx.getSource().sendSuccess(() -> Component.literal(" " + b.id() + ": " + (c == null ? "unclaimed" : "claimed by " + c.name() + " on day " + c.day())), false);
        }
        return data.all().size();
    }

    private static int give(CommandContext<CommandSourceStack> ctx) {
        try {
            ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
            String boss = StringArgumentType.getString(ctx, "boss");
            if (CharterTable.byId(boss) == null || !CharterEvents.give(p, CharterTable.byId(boss).id())) {
                ctx.getSource().sendFailure(Component.literal("Unknown boss '" + boss + "'. Known: " + String.join(", ", CharterTable.ids())));
                return 0;
            }
            ctx.getSource().sendSuccess(() -> Component.literal("Gave the Canon Grimoire of " + boss + " to " + p.getGameProfile().getName() + " (the world's lock is untouched)."), true);
            return 1;
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException bad) {
            ctx.getSource().sendFailure(Component.literal("No such player."));
            return 0;
        }
    }

    private static int reset(CommandContext<CommandSourceStack> ctx) {
        String boss = StringArgumentType.getString(ctx, "boss");
        CharterTable.Boss b = CharterTable.byId(boss);
        if (b == null) {
            ctx.getSource().sendFailure(Component.literal("Unknown boss '" + boss + "'. Known: " + String.join(", ", CharterTable.ids())));
            return 0;
        }
        MinecraftServer server = ctx.getSource().getServer();
        ModWorldDropData data = ModWorldDropData.get(server);
        DropLedger.Claim old = data.adminClear(b.id(), ctx.getSource().getTextName());
        if (old == null) {
            ctx.getSource().sendFailure(Component.literal("The Canon Grimoire of " + b.id() + " is not claimed."));
            return 0;
        }
        CanonBook book = CharterMagic.canonOf(b);
        if (book != null) data.clearMaster(book.id(), ctx.getSource().getTextName());      // the drop lock and the one-of-one lock always agree
        CharterNet.sendAll(data);
        ctx.getSource().sendSuccess(() -> Component.literal("The lock of the Canon Grimoire of " + b.id() + " is cleared (it was " + old.name() + "'s). The next kill rolls again."), true);
        return 1;
    }
}
