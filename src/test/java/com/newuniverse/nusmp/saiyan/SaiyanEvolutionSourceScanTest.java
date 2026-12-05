package com.newuniverse.nusmp.saiyan;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Why (5.11.0, rules 9 and 11): the evolution moment is server code that runs once per evolution; pin that it uses only vanilla packets, is behind its setting, runs at the two evolution points and never per tick. */
class SaiyanEvolutionSourceScanTest {
    private static String read(String p) throws IOException { return Files.readString(Path.of(p)); }

    @Test
    void theEvolutionMomentIsServerSafeBehindItsSettingAndWiredAtBothEvolutionPoints() throws IOException {
        String fx = read("src/main/java/com/newuniverse/nusmp/saiyan/SaiyanEvolutionFx.java");
        assertFalse(fx.contains("net.minecraft.client") || fx.contains("blaze3d") || fx.contains("nusmp.client"), "no client class on the server");
        assertFalse(fx.contains("static final java.util") || fx.contains("HashMap") || fx.contains("tick("), "nothing stored, nothing per tick");
        assertTrue(fx.contains("ClientboundSetTitleTextPacket") && fx.contains("Fx.sprayTinted("), "vanilla title packets and the budgeted Fx motes");
        String cfg = read("src/main/java/com/newuniverse/nusmp/saiyan/SaiyanPhaseConfig.java");
        assertTrue(cfg.contains(".define(\"evolutionFx\", true)") && cfg.contains(".define(\"realRace\", true)"), "evolutions on by default, both switchable");
        assertTrue(read("src/main/java/com/newuniverse/nusmp/saiyan/SaiyanFormEngine.java").contains("SaiyanEvolutionFx.form("), "the form unlock");
        assertTrue(read("src/main/java/com/newuniverse/nusmp/saiyan/SaiyanRace.java").contains("SaiyanEvolutionFx.stage("), "the race stage rise");
    }
}
