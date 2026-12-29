package com.newuniverse.nusmp.ultimate;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.newuniverse.nusmp.book.GrimoireBook;
import com.newuniverse.nusmp.skill.NUSkills;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Why: an admin must be able to try any Ultimate without its gate, mana, cooldown and ten second wind-up: {@code /multiverse ultimatetest <page id> [wind-up ticks]} (permission 2). */
final class UltimateTestCommand {
    private UltimateTestCommand() {}

    static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("multiverse").then(Commands.literal("ultimatetest").requires(s -> s.hasPermission(2))
                .then(Commands.argument("id", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(UltimateRegistry.all().stream().map(UltimateDef::id), b))
                        .executes(c -> cast(c, 40))
                        .then(Commands.argument("ticks", IntegerArgumentType.integer(1, UltimateRules.MAX_WINDUP_TICKS)).executes(c -> cast(c, IntegerArgumentType.getInteger(c, "ticks")))))));
    }

    private static int cast(CommandContext<CommandSourceStack> c, int ticks) throws CommandSyntaxException {
        UltimateDef def = UltimateRegistry.byId(StringArgumentType.getString(c, "id"));
        GrimoireBook book = null;
        if (def != null) for (var h : NUSkills.BOOKS) if (h.getId().getPath().equals(def.bookPath())) book = h.get();
        if (book == null || !UltimateManager.startForTest(c.getSource().getPlayerOrException(), def, book, book.createDefaultInstance(), ticks)) {
            c.getSource().sendFailure(Component.literal(book == null ? "No such Ultimate." : "A cast is already running, or the server cap is reached."));
            return 0;
        }
        return 1;
    }
}
