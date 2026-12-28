package com.newuniverse.nusmp.vfx.client.flow;

import com.google.gson.JsonParser;
import com.newuniverse.nusmp.blackcat.BlackCatBond;
import com.newuniverse.nusmp.client.geo.GeoModelData;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The pictures of the sword bond stay under their plan, end when they should, keep to the numbers the server sends, and the plates are the 21 of the sword's own armour without the helmet. */
class SwordBondTest {
    private static final float[][] EYES = {{0, 1.6f, -4}, {4.6f, 2, 0.6f}, {0.1f, 5, 4}, {0, 1.62f, 0.01f}};
    private static final float[] PLACES = new float[63];
    static { for (int i = 0; i < 21; i++) { PLACES[i * 3] = 0.4f * (float) Math.sin(i * 2.1); PLACES[i * 3 + 1] = 0.2f + 0.07f * i; PLACES[i * 3 + 2] = 0.25f * (float) Math.cos(i * 2.1); } }

    private static int most(float detail, float ticks, java.util.function.BiConsumer<MagicMesh, Object[]> draw) {
        MagicMesh m = new MagicMesh();
        int most = 0;
        for (float[] e : EYES) for (int k = 0; k < 2; k++) for (float t = 0; t < ticks; t += 0.5f) {
            float l = (float) Math.sqrt(e[0] * e[0] + e[2] * e[2]);
            m.begin(e[0], e[1], e[2], e[2] / l, 0, -e[0] / l, 0, 1, 0, 1, detail);
            hold(k == 0);
            draw.accept(m, new Object[]{t, k == 1});
            for (int i = 0; i < m.quads() * 12; i++) if (!(Math.abs(m.pos[i]) < 12)) throw new AssertionError("at " + t + ": " + m.pos[i]);
            most = Math.max(most, m.quads());
        }
        return most;
    }
    private static void hold(boolean up) {
        SwordBond.gx = -0.4f; SwordBond.gy = 0.9f; SwordBond.gz = 0.4f; SwordBond.dx = 0; SwordBond.dy = up ? 1 : 0.6f; SwordBond.dz = up ? 0 : 0.8f; SwordBond.sx = 1; SwordBond.sy = SwordBond.sz = 0; SwordBond.len = up ? 1.42f : 0.6f;
        SwordBond.foeY = 1.1f; SwordBond.foeZ = 2.1f; SwordBond.front = 0.3f; SwordBond.foe = up ? 1 : 2.5f; SwordBond.rested = false;
    }

    @Test
    void facesStayUnderThePlan() {
        StringBuilder all = new StringBuilder();
        boolean good = true;
        for (float d : new float[]{1, 0.2f}) {
            int meet = most(d, SwordBond.MEET, (m, a) -> SwordBond.meet(m, (float) a[0], (boolean) a[1])), twin = most(d, 100, (m, a) -> SwordBond.twin(m, (float) a[0], 100 - (float) a[0], (float) a[0], (boolean) a[1])),
                    cross = most(d, SwordBond.CROSS, (m, a) -> SwordBond.cross(m, (float) a[0], (float) a[0], (boolean) a[1])), suit = most(d, 212, (m, a) -> SwordBond.armour(m, (float) a[0], 200, (float) a[0] % 30 < 8 ? 1 - (float) a[0] % 30 / 8 : 0, PLACES, 21, (float) a[0], (boolean) a[1])),
                    steady = most(d, 160, (m, a) -> SwordBond.armour(m, 30 + (float) a[0], 200, 1 - (float) a[0] % 8 / 8, PLACES, 21, (float) a[0], (boolean) a[1])),
                    blade = most(d, 60, (m, a) -> SwordBond.blade(m, 1, (float) a[0], (boolean) a[1])), moon = most(d, 12, (m, a) -> SwordBond.cut(m, (float) a[0], 1, 1.2f, (boolean) a[1], 0xFF05030B, 0xFF8A3DFF, 0xFFF0E2FF));
            all.append("meet ").append(meet).append(" twin ").append(twin).append(" cross ").append(cross).append(" armour ").append(suit).append(" worn ").append(steady).append(" blade ").append(blade).append(" moon ").append(moon).append(" | ");
            good &= Math.max(meet, blade) <= 250 && Math.max(twin, cross) <= 400 && suit <= 850 && steady <= 400 && moon <= 125 && Math.min(Math.min(meet, twin), Math.min(cross, moon)) > 20;
        }
        System.out.println(all);
        assertTrue(good, all.toString());
    }

    @Test
    void everyPictureEnds() {
        MagicMesh m = new MagicMesh();
        m.begin(0, 1.6f, -4, -1, 0, 0, 0, 1, 0, 1, 1);
        hold(true);
        SwordBond.meet(m, SwordBond.MEET, false); SwordBond.twin(m, 100, 0, 100, false);
        assertEquals(0, SwordBond.DOUBLE[6]);
        SwordBond.cross(m, SwordBond.CROSS, 0, false); SwordBond.armour(m, 211.1f, 200, 0, PLACES, 21, 0, false); SwordBond.blade(m, 0, 0, false); SwordBond.cut(m, 11.1f, 1, 1, false, 0, 0, 0);
        assertEquals(0, m.quads());
        for (int i = 0; i < 21; i++) { assertEquals(1, SwordBond.away(i, 21, 0, 200)); assertEquals(0, SwordBond.away(i, 21, 20, 200)); assertEquals(1, SwordBond.away(i, 21, 210, 200)); }
    }

    @Test
    void theDoubleLeavesFromWhereItWasSeen() {
        MagicMesh m = new MagicMesh();
        m.begin(0, 1.6f, -4, -1, 0, 0, 0, 1, 0, 1, 1);
        hold(true);
        float[] at = {0.5f, 1.9f, -0.4f, 0, 0, 1};
        System.arraycopy(at, 0, SwordBond.REST, 0, 6); SwordBond.rested = true;
        SwordBond.cross(m, 0, 0, false);
        SwordBond.rested = false;
        for (int i = 0; i < 6; i++) assertEquals(at[i], SwordBond.DOUBLE[i], 1e-4f);
    }

    @Test
    void theServerSendsWhatTheClientReads() throws Exception {
        String s = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/blackcat/BlackCatBond.java"));
        assertTrue(s.contains("MEET_TICKS = " + (int) SwordBond.MEET + ", CROSS_TICKS = " + (int) SwordBond.CROSS + ", MOON_TICKS = 12, LOOSE = " + (int) (SwordBond.LOOSE + 2)));
        assertEquals(7, BlackCatBond.BLADE);
    }

    @Test
    void twentyOnePlatesWithoutTheHelmet() throws Exception {
        GeoModelData g = GeoModelData.parse("armour", JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/anime_multiverse/geo/entity/pmx_shishou_armour.geo.json"))).getAsJsonObject());
        int n = 0;
        for (GeoModelData.Bone b : g.roots) {
            assertTrue(b.children.isEmpty() && b.rx == 0 && b.ry == 0 && b.rz == 0, b.name);
            if (!b.name.equals("x_head")) for (GeoModelData.Cube c : b.cubes) { n++; var mid = BondFlow.middle(c); assertTrue(Math.abs(mid.x) < 0.8f && mid.y > -0.3f && mid.y < 1.6f && Math.abs(mid.z) < 0.5f, b.name + mid); }
        }
        assertEquals(21, n);
    }
}
