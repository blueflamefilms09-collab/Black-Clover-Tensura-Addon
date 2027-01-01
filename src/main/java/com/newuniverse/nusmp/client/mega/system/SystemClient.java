package com.newuniverse.nusmp.client.mega.system;

import com.newuniverse.nusmp.labyrinth.mega.system.SystemNet;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Why: the one client entry point of the dungeon's pop-up lines and floor report: the GUI layer, the client config, the floor report with its key, and the payload handler. Client only: reached from
 * the client block of the mod class and, by name inside a lambda, from the payload registration, so a dedicated server never loads it.
 */
public final class SystemClient {
    private SystemClient() {}

    /** Call once from the client section of the mod constructor. */
    public static void init(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SystemClientConfig.SPEC, "anime_multiverse/labyrinth-mega-system-client.toml");
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "system_overlay"), SystemOverlay::render));
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> ClientSystem.clear());
        FloorCardClient.init(modBus);
    }

    /** One pop-up line (called on the client thread); dropped at once when the player switched pop-ups off, so none waits to appear later. */
    public static void receiveToast(SystemNet.Toast p) {
        if (SystemClientConfig.toasts()) ClientSystem.pushToast(p);
    }
}
