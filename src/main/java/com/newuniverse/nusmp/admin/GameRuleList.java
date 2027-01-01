package com.newuniverse.nusmp.admin;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Why (6.36.0, owner rule 23): NeoForge 21.1 cannot add a game-rule category of its own, so the mod's game rules (all {@code animeMultiverse...}, see NUGameRules) are gathered here instead:
 * {@code /multiverse rules [filter]} lists every one with its value and how to change it (op level 2). It reads the rules the world really has (so a rule added later shows up with no edit).
 * Cost: one pass over the game rules per command, no tick work, no packet.
 */
public final class GameRuleList {
    private GameRuleList() {}

    public static final String PREFIX = com.newuniverse.nusmp.migrate.OldNames.RULE;

    public static void register(IEventBus gameBus) { gameBus.addListener(GameRuleList::onRegister); }

    private static void onRegister(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("multiverse").then(Commands.literal("rules").requires(s -> s.hasPermission(2))
                .executes(c -> list(c.getSource(), ""))
                .then(Commands.argument("filter", StringArgumentType.word()).executes(c -> list(c.getSource(), StringArgumentType.getString(c, "filter"))))));
    }

    /** The sorted lines "name = value" of the mod's rules in {@code all} (a name to value map), filtered by a part of the name. Pure, tested. */
    public static List<String> lines(java.util.Map<String, String> all, String filter) {
        String f = filter == null ? "" : filter.toLowerCase(java.util.Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (var en : all.entrySet()) {
            if (!en.getKey().startsWith(PREFIX) || !en.getKey().toLowerCase(java.util.Locale.ROOT).contains(f)) continue;
            out.add(en.getKey() + " = " + en.getValue());
        }
        Collections.sort(out);
        return out;
    }

    private static int list(net.minecraft.commands.CommandSourceStack src, String filter) {
        CompoundTag tag = src.getServer().getGameRules().createTag();
        java.util.Map<String, String> all = new java.util.HashMap<>();
        for (String k : tag.getAllKeys()) all.put(k, tag.getString(k));
        List<String> l = lines(all, filter);
        src.sendSuccess(() -> Component.literal("Anime Multiverse game rules (" + l.size() + "): change one with /gamerule <name> <value>"), false);
        for (String s : l) src.sendSuccess(() -> Component.literal("  " + s), false);
        return l.size();
    }
}
