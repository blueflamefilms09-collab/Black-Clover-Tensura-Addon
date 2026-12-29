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
            assertFalse(com.newuniverse.nusmp.relics.djinn.DjinnLook.actsItself(d, true), "a Dark Djinn's spells are drawn the shared way");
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
        String json = Files.readString(ASSETS.resolve("sounds.json")).replaceAll("\\s+", "");      // however the file is laid out
        for (Djinn d : Djinn.values()) {
            if (DjinnAct.of(d) == null) continue;
            for (String step : new String[]{"half", "full", "off", "charge", "strike"}) {
                assertTrue(json.contains("\"djinn." + d.id() + "_" + step + "\""), d.id() + " " + step);
                if (d == Djinn.BAAL) { assertTrue(json.contains("\"djinn.baal_" + step + "\":{\"subtitle\":\"subtitles.anime_multiverse.djinn.baal_" + step + "\",\"sounds\":[{\"name\":\"minecraft:"), step + ": Minecraft's own thunder"); continue; }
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
                boolean worn = a.on.containsKey(p) || p == Piece.BACKDROP || switch (d) {
                    case VINEA -> p == Piece.FIN;
                    case AMON -> p == Piece.CLOAK_A || p == Piece.CLOAK_B;
                    case FOCALOR -> p == Piece.FEATHER;
                    case ZAGAN -> p == Piece.PETAL || p == Piece.HEART;
                    case ZEPAR -> p == Piece.TAIL || p.file().startsWith("wing_");
                    default -> p.file().startsWith("wing_");
                };
                assertTrue(!worn || Files.exists(f), "missing " + f);
                if (!Files.exists(f)) continue;
                for (String line : Files.readAllLines(f)) {
                    if (!line.startsWith("qn ")) continue;
                    assertEquals(34, line.trim().split("\\s+").length, f.toString());
                    quads += p == Piece.DRUM ? 8 : p == Piece.FIN ? 2 : p == Piece.FEATHER || p == Piece.PETAL ? 14 : 1;
                }
            }
            assertTrue(quads > 500 && quads < 3300, d.id() + " draws " + quads);
            for (boolean glow : new boolean[]{false, true}) assertEquals(256, ImageIO.read(ASSETS.resolve(DjinnLook.skinPath(d.id(), DjinnLook.NEW, glow)).toFile()).getWidth());
        }
    }

    @Test
    void theSecondLookFitsTheActsAndHasALightVersion() throws Exception {
        for (Djinn d : new Djinn[]{Djinn.BAAL, Djinn.AMON, Djinn.FOCALOR, Djinn.ZAGAN, Djinn.ZEPAR, Djinn.VALEFOR, Djinn.VEPAR, Djinn.CROCELL, Djinn.FURFUR,
                Djinn.VINEA, Djinn.PAIMON, Djinn.AGARES, Djinn.VASSAGO, Djinn.BARBATOS, Djinn.GUSION, Djinn.DANTALION, Djinn.ALLOCES, Djinn.GLASYA_LABOLAS, Djinn.BELIAL,
                Djinn.MARCHOSIAS, Djinn.SITRI, Djinn.BIFRON, Djinn.BAEL, Djinn.SHAX, Djinn.BUER, Djinn.ANDREALPHUS, Djinn.KIMARIS, Djinn.AMDUSIAS, Djinn.DECARABIA, Djinn.SEERE, Djinn.ANDROMALIUS, Djinn.HAAGENTI,
                Djinn.FURCAS, Djinn.BALAM, Djinn.CAMIO, Djinn.MURMUR}) {
            boolean calm = !Files.exists(ASSETS.resolve("djinn/n_" + d.id()));         // no blocky set before it
            int near = 0, far = 0;
            for (Piece p : Piece.values()) {
                Path f = ASSETS.resolve("djinn/b_" + d.id() + "/" + p.file() + ".txt");
                if (!calm && Files.exists(ASSETS.resolve("djinn/n_" + d.id() + "/" + p.file() + ".txt"))) assertTrue(Files.exists(f), "every piece of the first blocky set: " + f);
                if (!Files.exists(f)) continue;
                DjinnMeshes.Data m;
                try (var in = Files.newBufferedReader(f)) { m = DjinnMeshes.parse(in, DjinnLook.BLENDER); }
                assertFalse(m.isEmpty(), f.toString());
                assertTrue(m.bodyFar % 32 == 0 && m.glowFar % 32 == 0 && m.bodyFar <= m.body.length && m.glowFar <= m.glow.length, f.toString());
                int n = p == Piece.FEATHER || p == Piece.PETAL ? 14 : 1;
                near += (m.body.length + m.glow.length) / 32 * n;
                far += (m.bodyFar + m.glowFar) / 32 * n;
            }
            System.out.println(d.id() + ": " + near + " quads, far away " + far);
            assertTrue(near > 1000 && near <= 6000 && far < near * 0.6f, d.id() + " draws " + near + ", far away " + far);
            for (boolean glow : new boolean[]{false, true}) assertEquals(384, ImageIO.read(ASSETS.resolve(DjinnLook.skinPath(d.id(), DjinnLook.BLENDER, glow)).toFile()).getWidth());
        }
    }

    /** A Dark Djinn wears the light models in a black skin of its own; one that no longer covers the same pixels was made before its light skin changed (run tools/blender/djinn/dark_armour.py again). */
    @Test
    void everyDarkSkinFitsTheLightModel() throws Exception {
        for (Djinn d : Djinn.values()) {
            assertEquals(DjinnLook.dir(d.id(), DjinnLook.BLENDER), DjinnLook.dir(d.id(), DjinnLook.BLENDER_DARK));
            var light = ImageIO.read(ASSETS.resolve(DjinnLook.skinPath(d.id(), DjinnLook.BLENDER, false)).toFile());
            var dark = ImageIO.read(ASSETS.resolve(DjinnLook.skinPath(d.id(), DjinnLook.BLENDER_DARK, false)).toFile());
            assertEquals(light.getWidth(), ImageIO.read(ASSETS.resolve(DjinnLook.skinPath(d.id(), DjinnLook.BLENDER_DARK, true)).toFile()).getWidth(), d.id());
            long a = 0, b = 0;
            for (int y = 0; y < 384; y++) for (int x = 0; x < 384; x++) {
                int l = light.getRGB(x, y), k = dark.getRGB(x, y);
                assertEquals(l >>> 24, k >>> 24, d.id() + " at " + x + ", " + y);
                if (l >>> 24 == 0) continue;
                a += (l >> 16 & 255) + (l >> 8 & 255) + (l & 255);
                b += (k >> 16 & 255) + (k >> 8 & 255) + (k & 255);
            }
            assertTrue(b < a, d.id() + " is not darker than the light one");
        }
    }

    /** Draws nothing: counts the quads, and stops at the first corner that is no number or lies absurdly far away. */
    private static final class Counter implements com.mojang.blaze3d.vertex.VertexConsumer {
        int corners;
        @Override public com.mojang.blaze3d.vertex.VertexConsumer addVertex(float x, float y, float z) {
            assertTrue(Math.abs(x) < 900 && Math.abs(y) < 900 && Math.abs(z) < 900, x + " " + y + " " + z);
            corners++;
            return this;
        }
        @Override public com.mojang.blaze3d.vertex.VertexConsumer setColor(int r, int g, int b, int a) { return this; }
        @Override public com.mojang.blaze3d.vertex.VertexConsumer setUv(float u, float v) { return this; }
        @Override public com.mojang.blaze3d.vertex.VertexConsumer setUv1(int u, int v) { return this; }
        @Override public com.mojang.blaze3d.vertex.VertexConsumer setUv2(int u, int v) { return this; }
        @Override public com.mojang.blaze3d.vertex.VertexConsumer setNormal(float x, float y, float z) { return this; }
    }

    private static int quads(java.util.function.Consumer<DjinnSolid> shape) {
        Counter n = new Counter();
        com.mojang.blaze3d.vertex.PoseStack aside = new com.mojang.blaze3d.vertex.PoseStack();
        aside.translate(150f, 120f, -260f);                                    // seen from outside and above, where three sides of a block show
        for (boolean light : new boolean[]{false, true}) shape.accept(DjinnSolid.measure(aside, n, light));
        return n.corners / 4;
    }

    @Test
    void noMomentOfAnActIsHeavy() {
        StringBuilder table = new StringBuilder();
        int worst = 0;
        for (Djinn d : Djinn.values()) {
            DjinnAct a = DjinnAct.of(d);
            if (a == null) continue;
            assertEquals(0, quads(x -> a.grand(x, DjinnAct.AFTER, 1234)), d.id() + ": nothing is left when the picture ends");
            table.append('\n').append(d.id()).append(": Extreme Magic");
            for (int t = -60, top = 0; t <= DjinnAct.AFTER; t++) {
                float b = t + 0.4f;
                int q = quads(x -> a.grand(x, b, 1234));
                worst = Math.max(worst, q);
                if ((top = Math.max(top, q)) == q || t % 10 == 0) table.append(' ').append(t).append('=').append(q);
            }
            for (int[] ph : new int[][]{{2, 1}, {3, 2}, {0, 3}, {0, 2}, {2, 3}, {4, 3}}) {      // on the ground, then flying and striking a blow with it all on
                int top = 0, at = 0;
                for (int t = 0; t < 90; t++) {
                    Clock c = new Clock().set(ph[0], ph[1], t + 0.4f, 500f);
                    c.now = 777 + t;
                    DjinnAct.BODY.plain(a, c, true);
                    DjinnAct.BODY.swim = ph[0] == 4 ? 1f : 0f;
                    DjinnAct.BODY.pace = 1f;
                    DjinnAct.BODY.lash = ph[0] == 4 ? 0.4f : 0f;
                    int q = quads(x -> { a.element(x, c, false); a.worn(x, c, false); });
                    if (q > top) { top = q; at = t; }
                }
                worst = Math.max(worst, top);
                table.append("\n   step ").append(ph[1]).append(" to ").append(ph[0]).append(": ").append(top).append(" at ").append(at);
            }
        }
        System.out.println(table);
        assertTrue(worst <= 1400, table.toString());
    }
}
