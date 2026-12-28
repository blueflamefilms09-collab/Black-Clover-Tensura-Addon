package com.newuniverse.nusmp.vfx.client.flow;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.newuniverse.nusmp.vfx.SpellLooks;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import org.junit.jupiter.api.Test;

class PaintSpellsTest {
    /** Each spell's own drawing shows something and stays under the mesh limit, at full and low detail. */
    @Test void facesStayUnderTheLimit() {
        int[][] parts = {{SpellLooks.BRUSH, SpellLooks.CAST}, {SpellLooks.BRUSH, SpellLooks.ZONE}, {SpellLooks.SPRING, SpellLooks.CAST}, {SpellLooks.SPRING, SpellLooks.ZONE},
                {SpellLooks.CAMO, SpellLooks.BURST}, {SpellLooks.HEAT_ICE, SpellLooks.CAST}};
        MagicMesh m = new MagicMesh();
        for (int[] part : parts) for (float detail : new float[]{1, 0.2f}) {
            int id = (FlowTrios.SPELLS + part[0]) * 3 + part[1], most = 0;
            for (float t = 0; t < 100; t += 0.7f) {
                m.begin(0, 2, 6, 1, 0, 0, 0, 1, 0, 1, detail);
                FlowTrios.draw(m, id, t, 100, 16, 3, 0x6A4AFF);
                most = Math.max(most, m.quads());
                for (int i = 0; i < m.quads() * 12; i++) assertTrue(Math.abs(m.pos[i]) < 200, id + " at " + t);
            }
            assertTrue(most > 10 && most < MagicMesh.MAX_QUADS, id + " faces: " + most);
        }
    }
}
