package com.newuniverse.nusmp.vfx.client.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.newuniverse.nusmp.vfx.SpellLooks;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import org.junit.jupiter.api.Test;

class PaintSpellsTest {
    /** What the server sends as the aim is what the drawing reads. */
    @Test void theAimArrives() {
        for (float x : new float[]{-90, -30, 0, 45, 90}) assertEquals(-x * Math.PI / 180, PaintLegends.pitch(SpellLooks.aim(x, 44)), 0.01);
        assertEquals(44, PaintLegends.reach(SpellLooks.aim(10, 44.9)));
        assertEquals(255, PaintLegends.reach(SpellLooks.aim(-90, 1e6)));
    }

    /** Each spell's own drawing shows something and stays under the mesh limit, at full and low detail. */
    @Test void facesStayUnderTheLimit() {
        int[][] parts = {{SpellLooks.BRUSH, SpellLooks.CAST}, {SpellLooks.BRUSH, SpellLooks.ZONE}, {SpellLooks.SPRING, SpellLooks.CAST}, {SpellLooks.SPRING, SpellLooks.ZONE},
                {SpellLooks.CAMO, SpellLooks.BURST}, {SpellLooks.HEAT_ICE, SpellLooks.CAST}, {SpellLooks.GIANT_ARM, SpellLooks.CAST}, {SpellLooks.TEMPESTS, SpellLooks.BURST},
                {SpellLooks.GODS_GAME, SpellLooks.BURST}, {SpellLooks.GODS_GAME, SpellLooks.CAST}, {SpellLooks.VALHALLA, SpellLooks.CAST}, {SpellLooks.QUINTET, SpellLooks.CAST},
                {SpellLooks.GROUNDSWELL, SpellLooks.CAST}, {SpellLooks.SIRENS, SpellLooks.CAST}, {SpellLooks.LINDWORM, SpellLooks.CAST}, {SpellLooks.VOUIVRE, SpellLooks.CAST},
                {SpellLooks.VOUIVRE, SpellLooks.BURST}, {SpellLooks.EARTH_GIANT, SpellLooks.CAST}, {SpellLooks.TWILIGHT, SpellLooks.ZONE}};
        MagicMesh m = new MagicMesh();
        for (int[] part : parts) for (float detail : new float[]{1, 0.2f}) {
            int id = (FlowTrios.SPELLS + part[0]) * 3 + part[1], most = 0;
            for (float t = 0; t < 100; t += 0.7f) {
                m.begin(0, 2, 6, 1, 0, 0, 0, 1, 0, 1, detail);
                for (int colour : new int[]{0xFFF6C8, 0xFF5A3A, 0x4AA8FF, 0x7CF0B0, 0xB0864A, 0xFFE65A}) {
                if (colour != 0xFFF6C8 && part[0] != SpellLooks.QUINTET) break;
                m.begin(0, 2, 6, 1, 0, 0, 0, 1, 0, 1, detail);
                FlowTrios.draw(m, id, t, 100, 16, part[0] == SpellLooks.TWILIGHT ? 6 : 3, part[0] == SpellLooks.LINDWORM || part[0] == SpellLooks.VOUIVRE ? SpellLooks.aim(-20, 44) : colour);
                most = Math.max(most, m.quads());
                for (int i = 0; i < m.quads() * 12; i++) assertTrue(Math.abs(m.pos[i]) < 200, id + " at " + t);
                }
            }
            boolean figure = part[0] == SpellLooks.GIANT_ARM || part[0] == SpellLooks.VALHALLA || part[0] == SpellLooks.GODS_GAME && part[1] == SpellLooks.BURST || part[0] >= SpellLooks.GROUNDSWELL && part[1] != SpellLooks.BURST;
            assertTrue(most > (figure ? 800 : 10) && most < MagicMesh.MAX_QUADS, id + " faces: " + most);
        }
    }
}
