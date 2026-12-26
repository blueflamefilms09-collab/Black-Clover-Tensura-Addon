package com.newuniverse.nusmp.client.relics.djinn;

import com.newuniverse.nusmp.client.relics.djinn.DjinnAct.Clock;
import com.newuniverse.nusmp.client.relics.djinn.DjinnMeshes.Piece;
import com.newuniverse.nusmp.relics.djinn.Djinn;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** The timetable of the acted equips: everything arrives, stays on, and is gone when it says so; and the remade armour's files are whole. */
class DjinnActTest {
    private static final Path ASSETS = Path.of("src", "main", "resources", "assets", "anime_multiverse");

    @Test
    void theServerAndTheClientAgreeWhoActs() {
        for (Djinn d : Djinn.values()) {
            assertEquals(DjinnAct.of(d) != null, com.newuniverse.nusmp.relics.djinn.DjinnLook.actsItself(d, false), d.id());
            assertFalse(com.newuniverse.nusmp.relics.djinn.DjinnLook.actsItself(d, true), "a Dark Djinn keeps the shared forging");
            assertEquals(DjinnAct.of(d) != null, Files.exists(ASSETS.resolve("djinn/n_" + d.id() + "/chest.txt")), "an act needs its armour and the other way round: " + d.id());
        }
    }

    @Test
    void theHalfEquipDressesOneArmAndTheFullEquipTheRest() {
        for (Djinn d : Djinn.values()) {
            DjinnAct a = DjinnAct.of(d);
            if (a == null) continue;
            Clock c = new Clock().set(2, 1, 0f, 0f);
            for (Piece p : a.on.keySet()) assertTrue(a.arrived(p, c) < 0f, "nothing is worn at the first tick: " + p);
            assertEquals(0f, a.weapon(c));
            c.set(2, 1, 60f, 60f);
            assertEquals(1f, a.weapon(c), 1e-4f);
            for (Piece p : a.on.keySet()) assertEquals(DjinnAct.ofHalf(p), a.arrived(p, c) > 0f, p + " in the Half Equip");
            c.set(3, 2, 60f, 60f);
            for (Piece p : a.on.keySet()) assertTrue(a.arrived(p, c) > 12f && a.leaving(p, c) < 0f, p + " is on, cooled and stays");
            c.set(4, 3, 0f, 0f);
            for (Piece p : a.on.keySet()) assertTrue(a.arrived(p, c) > 12f, "the Extreme Magic does not undress anyone: " + p);
        }
    }

    @Test
    void theDismissalEndsAndTheWeaponGoesLast() {
        for (Djinn d : Djinn.values()) {
            DjinnAct a = DjinnAct.of(d);
            if (a == null) continue;
            Clock c = new Clock().set(0, 3, a.end(), 0f);
            float last = 0f;
            for (Piece p : a.go.keySet()) {
                assertTrue(a.leaving(p, c) >= 9f, p + " is gone before the end");
                last = Math.max(last, a.go.get(p));
            }
            assertFalse(a.ghostWeapon(c));
            assertTrue(a.ghostWeapon(c.set(0, 3, last, 0f)), "the weapon outlasts the last plate");
            c.set(2, 3, 40f, 0f);
            assertEquals(1f, a.weapon(c), 1e-4f, "back to the Half Equip the weapon stays");
            assertTrue(a.leaving(Piece.PAULDRON_R, c) < 0f && a.leaving(Piece.HELM, c) > 0f);
            c.set(0, 2, 0f, 0f);
            assertTrue(a.ghostWeapon(c));
            assertTrue(a.leaving(Piece.CREST, c) <= 0f, "no plate jumps on the first tick");
        }
    }

    @Test
    void everyActHasItsSounds() throws Exception {
        String json = Files.readString(ASSETS.resolve("sounds.json"));
        for (Djinn d : Djinn.values()) {
            if (DjinnAct.of(d) == null) continue;
            for (String step : new String[]{"half", "full", "off"}) {
                assertTrue(json.contains("\"djinn." + d.id() + "_" + step + "\""), d.id() + " " + step);
                assertTrue(Files.size(ASSETS.resolve("sounds/djinn/" + d.id() + "_" + step + ".ogg")) < 64 * 1024, "one light sound a step");
            }
        }
    }

    @Test
    void theArmsAreFreeOnceTheActIsOver() {
        float[] v = new float[4];
        for (Djinn d : Djinn.values()) {
            DjinnAct a = DjinnAct.of(d);
            if (a == null) continue;
            boolean moved = false;
            for (float t = 0; t < 30; t++) { a.turn(new Clock().set(3, 2, t, t), DjinnAct.Limb.MAIN_ARM, v); moved |= v[3] > 0.9f; }
            assertTrue(moved, d.id() + " lifts its weapon");
            for (DjinnAct.Limb l : DjinnAct.Limb.values())
                for (int[] ph : new int[][]{{2, 1}, {3, 2}, {4, 3}, {0, 3}, {0, 2}, {2, 3}}) {
                    a.turn(new Clock().set(ph[0], ph[1], 60f, 60f), l, v);
                    assertEquals(0f, v[3], 1e-4f, d.id() + " " + l + " " + ph[0] + "<" + ph[1]);
                }
        }
        assertEquals(Piece.PAULDRON_R, DjinnAct.key(Piece.PAULDRON_L, false), "left-handed: the left arm is dressed first");
    }

    @Test
    void theRemadeArmourIsWholeAndLight() throws Exception {
        for (Djinn d : Djinn.values()) {
            DjinnAct a = DjinnAct.of(d);
            if (a == null) continue;
            int quads = 0;
            for (Piece p : Piece.values()) {
                Path f = ASSETS.resolve("djinn/n_" + d.id() + "/" + p.file() + ".txt");
                boolean worn = a.on.containsKey(p) || (a.swims() ? p == Piece.FIN : p.file().startsWith("wing_")) || p == Piece.BACKDROP;
                assertTrue(!worn || Files.exists(f), "missing " + f);
                if (!Files.exists(f)) continue;
                for (String line : Files.readAllLines(f)) {
                    if (!line.startsWith("qn ")) continue;
                    assertEquals(34, line.trim().split("\\s+").length, f.toString());
                    quads += p == Piece.DRUM ? 8 : p == Piece.FIN ? 2 : 1;
                }
            }
            assertTrue(quads > 500 && quads < 2600, d.id() + " draws " + quads);
            for (boolean glow : new boolean[]{false, true}) assertEquals(256, ImageIO.read(ASSETS.resolve(DjinnLook.skinPath(d.id(), DjinnLook.NEW, glow)).toFile()).getWidth());
        }
    }
}
