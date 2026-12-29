package com.newuniverse.nusmp.client.relics.worn.lib;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** 6.47.0 (guide 08): the new fit of worn relics. Pure: shells are built here, nothing is read from the jar. */
class WornFitV2Test {
    /** a round shell with n sides: the shape that fails on a square arm or head */
    static float[] ring(int n, float cx, float rx, float rz, float y0, float y1, boolean lidBottom) {
        List<Float> p = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            double a = (i + .5) * 2 * Math.PI / n, b = (i + 1.5) * 2 * Math.PI / n;
            float ax = cx + rx * (float) Math.cos(a), az = rz * (float) Math.sin(a), bx = cx + rx * (float) Math.cos(b), bz = rz * (float) Math.sin(b);
            for (float v : new float[]{ax, y0, az, bx, y0, bz, bx, y1, bz, ax, y1, az}) p.add(v);
            if (lidBottom) for (float v : new float[]{ax, y1, az, bx, y1, bz, cx, y1, 0, cx, y1, 0}) p.add(v);
        }
        float[] r = new float[p.size()];
        for (int i = 0; i < r.length; i++) r[i] = p.get(i);
        return r;
    }

    private static void fits(String name, float[] mesh, float[] box) {
        float[] keep = mesh.clone(), f = WornFit.fit(mesh, box);
        assertTrue(WornFit.clipped(mesh, box) > .05f, name + ": the test piece should clip before");
        assertEquals(0f, WornFit.clipped(f, box), 0f, name + " still clips");
        assertArrayEquals(keep, mesh, name + ": the input changed");
        for (int i = 0; i < f.length; i++) { assertTrue(Float.isFinite(f[i])); assertTrue(Math.abs(f[i] - mesh[i]) < 3, name + " moved too far"); }
    }

    @Test
    void roundShellsNoLongerClipTheBody() {
        fits("glove right", ring(8, -1, 2.4f, 2.4f, 6, 10.1f, true), WornFit.RIGHT_ARM);
        fits("glove left", ring(8, 1, 2.4f, 2.4f, 6, 10.1f, true), WornFit.LEFT_ARM);
        fits("glove slim", ring(8, -.5f, 1.9f, 2.4f, 6, 10.1f, true), WornFit.RIGHT_ARM_SLIM);
        fits("bracer", ring(8, -1, 2.5f, 2.5f, 4, 8, false), WornFit.RIGHT_ARM);
        fits("hat", ring(8, 0, 4.9f, 4.9f, -8.3f, -5, false), WornFit.HEAD);
        fits("boot", ring(8, 0, 2.5f, 2.5f, 7, 12.1f, true), WornFit.LEG);
    }

    @Test
    void partsThatStickOutAreOnlyScaledAndAFloatingCrownStaysPut() {
        float[] wing = {-6, 2, 0, -12, 0, 0, -12, 8, 0, -6, 8, 0};
        assertEquals(-1 + -11 * WornFit.LIMB_SCALE, WornFit.fit(wing, WornFit.RIGHT_ARM)[3], .001f);
        float[] halo = ring(8, 0, 5, 5, -14, -12, false);
        assertArrayEquals(halo, WornFit.fit(halo, WornFit.HEAD), "a floating crown must stay as it is");
    }

    @Test
    void onlyRealShellsAreWrapped() {
        for (String s : new String[]{"glove_cuffed", "bracer_plated", "hat_wizard", "greaves_plated", "boots_cuffed", "x3/glove_cuffed"}) assertTrue(WornFit.closedShell(s), s);
        for (String s : new String[]{"helm_horned", "circlet_gem", "pendant_round", "cape_long", null}) assertFalse(WornFit.closedShell(s), String.valueOf(s));
    }

    @Test
    void theNewPlacementKeepsTheBodyAndShrinksLimbsLess() {
        assertEquals(WornPlacer.Placement.NONE, WornPlacer.fitV2(WornAnchor.HEAD));
        assertEquals(1f, WornPlacer.fitV2(WornAnchor.BODY).scale(), 0f);
        for (WornAnchor a : new WornAnchor[]{WornAnchor.RIGHT_ARM, WornAnchor.LEFT_ARM, WornAnchor.RIGHT_LEG, WornAnchor.LEFT_LEG}) {
            WornPlacer.Placement p = WornPlacer.fitV2(a);
            assertEquals(.94f, p.scale(), 0f);
            assertTrue(p.scale() > WornPlacer.BODY_SCALE * .94f, "bigger than the old 0.8 of gauntlets");
        }
        // the limb axis stays put: a point on the axis of each arm is not moved by the scale
        WornPlacer.Placement r = WornPlacer.fitV2(WornAnchor.RIGHT_ARM), l = WornPlacer.fitV2(WornAnchor.LEFT_ARM);
        assertEquals(-1f, r.scale() * -1f + r.dx(), 1e-6f);
        assertEquals(1f, l.scale() * 1f + l.dx(), 1e-6f);
        assertEquals(0f, WornPlacer.fitV2(WornAnchor.RIGHT_LEG).dx(), 0f);
        // gauntlets and bracers are no longer shoved into the arm
        assertEquals(.94f, WornPlacer.fit(WornAnchor.RIGHT_ARM, "gauntlet_plate", 8f, false, true).scale(), 0f);
        assertEquals(WornPlacer.fit(WornAnchor.RIGHT_ARM, "gauntlet_plate", 8f, true), WornPlacer.fit(WornAnchor.RIGHT_ARM, "gauntlet_plate", 8f, true, false), "off = the old fit");
    }

    @Test
    void theHipChargeStillDrops() {
        float lowered = WornPlacer.fit(WornAnchor.BODY, "charm_flask", 12.6f, true, true).dy();
        assertEquals(WornPlacer.HIP_DROP, lowered, .001f);
    }

    @Test
    void contactKeepsTheMiddleOfTheModel() {
        WornPlacer.Placement p = WornPlacer.fit(WornAnchor.RIGHT_ARM, "glove_cuffed", 8f, true, true);
        assertEquals(8f, p.scale() * 8f + p.dy(), 1e-5f, "the middle of the glove stays where its file put it");
    }
}
