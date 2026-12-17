package com.newuniverse.nusmp.skill.pact;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;

/**
 * Why: Silver Tongue and Mephisto (docs/owner/silver_tongue_pack/SILVER_TONGUE.md) are one self-contained feature, so they have one entry point: the single line the mod constructor calls.
 * It registers the SERVER config {@code nusmp/nusmp-pact-server.toml} ({@link PactConfig}) and, as the steps land, the item, the packets, the commands and the self-tests. Safe to call twice.
 */
public final class PactBoot {
    private PactBoot() {}

    private static boolean done;

    public static synchronized void init(IEventBus modBus, ModContainer container) {
        if (done) return;
        done = true;
        container.registerConfig(ModConfig.Type.SERVER, PactConfig.SPEC, "nusmp/nusmp-pact-server.toml");
    }
}
