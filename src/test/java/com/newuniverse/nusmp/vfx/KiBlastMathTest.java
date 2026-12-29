package com.newuniverse.nusmp.vfx;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Why: the 5.12.0 redo of Ki Blast, Rapid Barrage and the Flight Trail (docs/saiyan_ki_blast_trail.md): the budgets and the trail rules are pure numbers, pinned here, and the wiring (the shape appended
 * last, the layer, the server hook, the two settings) is pinned by reading the sources.
 */
class KiBlastMathTest {
    private static final Path SRC = Path.of("").toAbsolutePath().resolve("src/main/java/com/newuniverse/nusmp");

    private static String code(String rel) throws IOException {
        return Files.readString(SRC.resolve(rel), StandardCharsets.UTF_8).replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\n]*", "");
    }

    @Test
    void aBlastNeverPassesTheEngineCapAtAnyVolleySize() {
        for (int n = 1; n <= 8; n++) assertTrue(KiBlastMath.maxBlastQuads(n) <= 100, "volley " + n);
        assertEquals(35, KiBlastMath.maxBlastQuads(1));
        assertEquals(76, KiBlastMath.maxBlastQuads(8));
        assertTrue(KiBlastMath.maxBlastQuads(8) > KiBlastMath.maxBlastQuads(2));
        assertEquals(KiBlastMath.maxBlastQuads(8), KiBlastMath.maxBlastQuads(99), "more than eight orbs are cut to eight");
    }

    @Test
    void orbsAreOneToEightAndAVolleyIsSmaller() {
        assertEquals(1, KiBlastMath.orbs(0f));
        assertEquals(1, KiBlastMath.orbs(1f));
        assertEquals(5, KiBlastMath.orbs(5f));
        assertEquals(8, KiBlastMath.orbs(30f));
        assertTrue(KiBlastMath.orbScale(1) > KiBlastMath.orbScale(2));
        assertEquals(2f, KiBlastMath.travel(0f));
        assertEquals(6f, KiBlastMath.travel(100f));
        assertTrue(KiBlastMath.travel(18f) > KiBlastMath.travel(12f));
    }

    @Test
    void theTrailLeavesNothingForAHoverOrATeleport() {
        assertFalse(KiBlastMath.trailWanted(0f));
        assertFalse(KiBlastMath.trailWanted(0.79));
        assertTrue(KiBlastMath.trailWanted(0.8));
        assertTrue(KiBlastMath.trailWanted(4.0));
        assertTrue(KiBlastMath.trailWanted(14.0));
        assertFalse(KiBlastMath.trailWanted(14.1));
        assertFalse(KiBlastMath.trailWanted(Double.NaN));
    }

    @Test
    void theTrailCostIsBoundedPerFlyerAndPerSecond() {
        assertEquals(0, KiBlastMath.TRAIL_EVERY * (20 / KiBlastMath.TRAIL_EVERY) - 20, "5 looks a second");
        assertTrue(KiBlastMath.trailTick(0) && KiBlastMath.trailTick(4) && !KiBlastMath.trailTick(3));
        assertEquals(5, KiBlastMath.LIVE_PIECES, "pieces alive at once for one flyer");
        assertTrue(KiBlastMath.TRAIL_BURST_QUADS <= 100 && KiBlastMath.TRAIL_QUADS < KiBlastMath.TRAIL_BURST_QUADS);
        assertEquals(4 * 8 + 25, KiBlastMath.maxTrailQuadsPerFlyer());
        assertTrue(KiBlastMath.maxTrailQuadsPerFlyer() <= 100, "one flyer's whole trail stays under one effect's cap of quads");
        assertEquals(2f, KiBlastMath.trailPower(true));
        assertEquals(1f, KiBlastMath.trailPower(false));
        assertTrue(KiBlastMath.trailWidth(true, 1f) > KiBlastMath.trailWidth(false, 1f));
        assertTrue(KiBlastMath.trailWidth(false, 1f) > KiBlastMath.trailWidth(false, 0f));
        assertTrue(KiBlastMath.trailWidth(false, -3f) > 0f, "a piece is thin at the end but never negative");
    }

    @Test
    void theShapeIsAppendedLastAndEveryPieceIsWired() throws IOException {
        VfxShape[] v = VfxShape.values();
        assertEquals(VfxShape.MAGI_PHASE.ordinal() + 1, VfxShape.KI_TRAIL.ordinal(), "KI_TRAIL is appended right after MAGI_PHASE (6.4.2: later shapes, the Naruto ones, follow it)");
        assertEquals(VfxShape.KI_TRAIL.ordinal() + 4, VfxShape.WAVE_LASH.ordinal(), "the three Naruto shapes follow KI_TRAIL; the Wavecaller shapes are appended after them");
        assertEquals(VfxShape.NARUTO_CLONE.ordinal() + 1, VfxShape.WAVE_LASH.ordinal(), "WAVE_LASH follows the Naruto shapes");
        assertEquals(VfxShape.WAVE_AURA.ordinal() + 1, VfxShape.NEW_ORDER.ordinal(), "New Order (7.11.0) is appended after the Wavecaller shapes (6.14.0 / 6.15.0)");
        assertEquals(VfxShape.NEW_ORDER.ordinal() + 1, VfxShape.BLACK_THUNDER_AURA.ordinal(), "the Black Cat lightning shapes are appended after New Order");
        assertEquals(VfxShape.CAT_SOVEREIGN_STRIKE.ordinal() + 1, VfxShape.FOLLOWER_FX.ordinal(), "the follower effects are appended after the Black Cat shapes");
        assertEquals(VfxShape.FOLLOWER_FX.ordinal() + 1, VfxShape.BLUE_ROSE_PARADISE.ordinal(), "the 3D Briar spells follow the follower effects");
        assertEquals(VfxShape.BLUE_ROSE_PARADISE.ordinal() + 23, VfxShape.MIX_BEAM.ordinal(), "the mixed magics follow the 23 Briar shapes");
        assertEquals(VfxShape.MIX_RAIN.ordinal() + 1, VfxShape.GRIMOIRE_ARRIVAL.ordinal(), "the grimoire of light (7.56.0) follows the mixed magics");
        assertEquals(VfxShape.GRIMOIRE_ARRIVAL.ordinal() + 1, VfxShape.ONE_FOR_ALL.ordinal(), "One For All follows them");
        assertEquals(VfxShape.ONE_FOR_ALL.ordinal() + 1, VfxShape.HALF_COLD_HALF_HOT.ordinal(), "Half-Cold Half-Hot follows it");
        assertEquals(VfxShape.HALF_COLD_HALF_HOT.ordinal() + 1, VfxShape.THUNDER_GLOVES.ordinal(), "the Thunder God's gloves and boots follow it");
        assertEquals(VfxShape.THUNDER_BOOTS.ordinal() + 4, VfxShape.SEAL_BOX.ordinal(), "the four closed seals follow the gloves and boots");
        assertEquals(VfxShape.SEAL_BOX.ordinal() + 15, VfxShape.STORM_FX3.ordinal(), "Sand, Mist, Magma, Explosion and Storm Magic follow the seals");
        assertEquals(VfxShape.STORM_FX3.ordinal() + 1, VfxShape.AVATAR_FX.ordinal(), "the avatar effects follow the five magics");
        assertEquals(VfxShape.AVATAR_FX.ordinal() + 1, VfxShape.PARTY_FX.ordinal(), "the party effects follow the avatar effects");
        assertEquals(VfxShape.PARTY_FX.ordinal() + 3, VfxShape.STEEL_FX3.ordinal(), "Steel Magic follows them");
        assertEquals(VfxShape.STEEL_FX3.ordinal() + 3, VfxShape.SWORD_FX3.ordinal(), "Sword Magic follows Steel");
        assertEquals(VfxShape.SWORD_FX3.ordinal() + 1, VfxShape.KI3_AURA.ordinal(), "the solid Ki aura is appended after Sword");
        assertEquals(VfxShape.KI3_AURA.ordinal() + 1, VfxShape.CAT_SWORD_BOND.ordinal(), "the Black Cat's sword bond is appended after the solid Ki aura");
        assertEquals(VfxShape.CAT_SWORD_BOND.ordinal() + 1, VfxShape.STAFF_MOVE.ordinal(), "the staff moves follow it");
        assertEquals(VfxShape.STAFF_MOVE, v[v.length - 1], "and they are the last");

        String layer = code("vfx/client/layer/KiLayer.java");
        assertTrue(layer.contains("VfxShape.KI_TRAIL") && layer.contains("KiBlastFx.blast(inst, ctx, buf)") && layer.contains("KiBlastFx.trail(inst, ctx, buf)"));
        assertTrue(layer.indexOf("KiVfx.blast2()") < layer.indexOf("RobloxFx.draw(inst, ctx, buf)"), "the redone look is asked before the toolkit, the toolkit stays behind it");
        assertTrue(layer.contains("KiVfx.classic()"), "saiyan.classicVfx still wins");

        String fx = code("vfx/client/layer/KiBlastFx.java");
        assertTrue(fx.contains("KiBlastMath.orbs") && fx.contains("KiBlastMath.IMPACT_TICKS") && fx.contains("KiBlastMath.trailWidth"), "the layer reads the pure numbers");
        assertFalse(fx.contains("net.minecraft.client.Minecraft"), "no Minecraft.getInstance in the layer (rule 9)");

        String flight = code("saiyan/SaiyanFlight.java");
        assertTrue(flight.contains("static void trailTick") && flight.contains("KiBlastMath.trailWanted") && flight.contains("SaiyanConfig.flightTrail()"));
        assertTrue(code("saiyan/SaiyanManager.java").contains("SaiyanFlight.trailTick(p, r, now)"), "the trail runs from the player tick");
        assertTrue(code("saiyan/SaiyanConfig.java").contains(".define(\"trail\", true)"), "the server switch is on by default");
        assertTrue(code("client/aura/SaiyanLookClientConfig.java").contains(".define(\"kiBlast2\", true)") && code("client/aura/SaiyanLookClientConfig.java").contains("setBlast2"));
    }

    @Test
    void theRibbonSkipsStandingStillAndTeleports() {
        assertTrue(KiBlastMath.trailStretch(1.8));
        assertFalse(KiBlastMath.trailStretch(0.0));
        assertFalse(KiBlastMath.trailStretch(KiBlastMath.TRAIL_MAX_GAP + 1));
    }
}
