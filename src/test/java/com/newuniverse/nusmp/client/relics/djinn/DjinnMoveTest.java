package com.newuniverse.nusmp.client.relics.djinn;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.newuniverse.nusmp.client.relics.djinn.DjinnMeshes.Piece;
import com.newuniverse.nusmp.relics.djinn.Djinn;
import com.newuniverse.nusmp.visual.grip.GripMath;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** The table of the Djinns' summoning moves is whole, every move lets the player go again, and the fist of the own view lies on the grip. */
class DjinnMoveTest {
    private static final Path ASSETS = Path.of("src", "main", "resources", "assets", "anime_multiverse");

    private static Map<String, DjinnMove> moves() throws Exception {
        try (var in = Files.newBufferedReader(ASSETS.resolve("djinn/summon_moves.txt"))) { return DjinnMove.parse(in); }
    }

    @Test
    void theServerAndTheTableAgreeWhoMovesAndNoTwoMoveAlike() throws Exception {
        Map<String, DjinnMove> all = moves();
        Set<String> looks = new HashSet<>();
        for (Djinn d : Djinn.values()) assertEquals(all.containsKey(d.id()), com.newuniverse.nusmp.relics.djinn.DjinnLook.movesItself(d, true), d.id());
        for (Djinn d : Djinn.values()) assertTrue(com.newuniverse.nusmp.relics.djinn.DjinnLook.ownEntrance(d, true), d.id() + ": every Dark Djinn has an entrance of its own");
        assertEquals(30, all.size());
        assertEquals(17, java.util.Arrays.stream(Djinn.values()).filter(d -> com.newuniverse.nusmp.relics.djinn.DjinnLook.movesItself(d, false)).count(), "the light armour of Magi's Djinns goes on as before");
        for (var e : all.entrySet()) for (int s = 0; s < 2; s++) assertTrue(looks.add(Arrays.toString(e.getValue().keys[s])), e.getKey() + " copies another move");
    }

    @Test
    void everyMoveTakesHoldAndLetsGo() throws Exception {
        float[] v = new float[DjinnMove.NUMBERS];
        for (var e : moves().entrySet()) {
            DjinnMove m = e.getValue();
            for (int s = 0; s < 2; s++) {
                float[] t = m.ticks[s];
                for (int i = 1; i < t.length; i++) assertTrue(t[i] > t[i - 1], e.getKey() + ": the ticks rise");
                float end = t[t.length - 1] + DjinnMove.FADE;
                assertTrue(end < DjinnMove.OVER, e.getKey());
                assertEquals(0f, m.at(s, 0f, v), 1e-6f);
                assertEquals(1f, m.at(s, t[1], v), 1e-6f);
                assertEquals(m.keys[s][DjinnMove.NUMBERS + 4], v[4], 1e-4f, e.getKey() + ": a key is met on its tick");
                assertEquals(0f, m.at(s, end, v), 1e-6f, e.getKey() + ": the player has the body back");
                for (Piece p : Piece.values()) assertTrue(m.when(p, s) + DjinnMove.ARRIVE < end, e.getKey() + " " + p);
            }
            assertEquals(0f, m.grown(0f));
            assertEquals(1f, m.grown(m.ticks[0][m.ticks[0].length - 1]), 1e-4f, e.getKey() + ": the weapon is whole before the move ends");
        }
    }

    @Test
    void theElementStaysNearAndEnds() {
        Vector3f fist = new Vector3f(-5f, 10f, -8f), at = new Vector3f();
        for (DjinnMove.Way w : DjinnMove.Way.values()) {
            boolean seen = false;
            for (int i = 0; i < 34; i++) for (float a = 0f; a < 30f; a += 0.5f) {
                float size = DjinnMove.place(w, i, 34, a, fist, at);
                assertTrue(size >= 0f && size <= 1f, w + " " + size);
                if (size > 0f) { seen = true; assertTrue(at.length() < 48f, w + " " + at); }
                if (a >= 24f) assertEquals(0f, size);
            }
            assertTrue(seen, w.name());
        }
    }

    @Test
    void everyDjinnHasItsLittlePicture() throws Exception {
        var img = ImageIO.read(ASSETS.resolve("textures/entity/djinn/summon.png").toFile());
        for (var e : moves().entrySet()) {
            int c = e.getValue().cell, n = 0;
            for (int y = 0; y < 8; y++) for (int x = 0; x < 8; x++) if (img.getRGB(c % 8 * 8 + x, c / 8 * 8 + y) >>> 24 > 0) n++;
            assertTrue(n >= 5, e.getKey());
        }
    }

    @Test
    void theFistOfTheOwnViewLiesOnTheGrip() throws Exception {
        for (var dj : com.newuniverse.nusmp.relics.djinn.Djinn.values()) for (String id : new String[]{dj.id(), dj.id() + "_dark"}) {
            if (id.startsWith("marchosias")) continue;                                   // a claw: no fist is drawn
            var fp = JsonParser.parseString(Files.readString(ASSETS.resolve("models/item/djinn_weapon_" + id + ".json"))).getAsJsonObject().getAsJsonObject("display").getAsJsonObject("firstperson_righthand");
            JsonArray r = fp.getAsJsonArray("rotation"), t = fp.getAsJsonArray("translation");
            var d = new GripMath.Display(r.get(0).getAsFloat(), r.get(1).getAsFloat(), r.get(2).getAsFloat(), t.get(0).getAsFloat(), t.get(1).getAsFloat(), t.get(2).getAsFloat(), fp.getAsJsonArray("scale").get(0).getAsFloat());
            float[] place = null, grip = null, hold = null;
            for (String l : Files.readAllLines(ASSETS.resolve("weapon_meshes/djinn_weapon_" + id + ".txt"))) {
                if (l.startsWith("place ")) place = numbers(l);
                if (l.startsWith("gripxyz ")) grip = numbers(l);
                if (l.startsWith("fpgrip ")) hold = numbers(l);
            }
            assertNotNull(hold, id);
            float[] s = GripMath.shift(place, hold, GripMath.firstPersonTarget(d, false)), g = GripMath.cubePoint(place[0], place[1], place[2], place[3], place[4], grip[0], grip[1], grip[2]);
            float[] at = GripMath.camera(d, false, g[0] + s[0], g[1] + s[1], g[2] + s[2]);
            for (int i = 0; i < 3; i++) assertEquals(DjinnFirstPerson.GRIP[i], at[i], 0.03f, id);
        }
    }

    private static float[] numbers(String line) {
        String[] v = line.trim().split("\\s+");
        float[] out = new float[v.length - 1];
        for (int i = 0; i < out.length; i++) out[i] = Float.parseFloat(v[i + 1]);
        return out;
    }
}
