package com.newuniverse.nusmp.skill.pact;

import net.minecraft.server.level.ServerPlayer;

/** Public door to the package-private storage, for the Vault power. */
public final class PactVaultBridge {
    private PactVaultBridge() {}

    public static void open(ServerPlayer p) { PactStorage.open(p, true); }
}
