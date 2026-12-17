package com.newuniverse.nusmp.client.ui.codex;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

/**
 * Why: the one wiring point of the data-driven Codex. Called from {@code UiThemeClient.init(modBus)} (already part of the client section of the
 * mod constructor), so the mod constructor needs no new line. The listener goes on the mod bus because {@code RegisterClientReloadListenersEvent}
 * is a mod-bus event.
 */
public final class CodexClient {
    private CodexClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterClientReloadListenersEvent e) -> e.registerReloadListener(new CodexReloadListener()));
        // /wikisearch [words]: opens the searchable wiki on those words (client command, the admin/test way in; works whatever the setting says)
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RegisterClientCommandsEvent e) ->
                e.getDispatcher().register(net.minecraft.commands.Commands.literal("wikisearch")
                        .executes(c -> { openSearch(""); return 1; })
                        .then(net.minecraft.commands.Commands.argument("words", com.mojang.brigadier.arguments.StringArgumentType.greedyString())
                                .executes(c -> { openSearch(com.mojang.brigadier.arguments.StringArgumentType.getString(c, "words")); return 1; }))));
    }

    /**
     * Opens the Codex on the Wiki tab (client only; the Multiverse Wiki book calls this behind {@code level.isClientSide()}). Hub v2: with {@code ui.hub} on (the default) that is the hub's Codex page; with it off, the
     * old book exactly as before ({@link com.newuniverse.nusmp.client.hub.MultiverseHubClient#openCodex}).
     */
    private static volatile boolean wikiSearch = true;

    /** Written by the client config only ({@code visual.wikiSearch}); off = the Wiki book opens the old Codex tab. */
    public static void setWikiSearch(boolean on) { wikiSearch = on; }

    /** Opens the searchable wiki book with this text already typed in the search box. */
    public static void openSearch(String query) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        // a command runs while the chat is open: schedule the screen change for after it closes
        mc.tell(() -> mc.setScreen(new WikiBookScreen(null, query)));
    }

    public static void openWiki() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (wikiSearch) { mc.setScreen(new WikiBookScreen(mc.screen, "")); return; }
        mc.setScreen(com.newuniverse.nusmp.client.hub.MultiverseHubClient.openCodex(mc.screen, CodexSources.sectionTitle("wiki")));
    }
}
