package com.newuniverse.nusmp.realm;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

/** Why (5.33.0): the single entry point of the realm gates, called once from the mod constructor on both sides, before {@code NUItems.ITEMS.register}. */
public final class RealmSystem {
    private RealmSystem() {}

    private static boolean done;

    public static synchronized void init(IEventBus modBus, ModContainer container) {
        if (done) return;
        done = true;
        RealmItems.init();
        container.registerConfig(ModConfig.Type.SERVER, RealmConfig.SPEC, "anime_multiverse/realms-server.toml");
        RealmService.register(NeoForge.EVENT_BUS);
        com.newuniverse.nusmp.elf.ElfEvent.register(NeoForge.EVENT_BUS);
        com.newuniverse.nusmp.elf.palace.PalaceService.register(NeoForge.EVENT_BUS);   // 5.48.0: the Shadow Palace   // 5.47.0: the Elf Reincarnation event
        RealmSelfTests.register();
        com.newuniverse.nusmp.floordrops.FloorDrops.register(NeoForge.EVENT_BUS);   // 5.34.0: floor-type guardian drops                                      // keys realm.*, expected by the server smoke test
    }
}
