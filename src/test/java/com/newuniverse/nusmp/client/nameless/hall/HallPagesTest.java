package com.newuniverse.nusmp.client.nameless.hall;

import com.newuniverse.nusmp.client.gacha.menu.GachaCanvas;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The Veldanava hall without the game: his head follows the pointer, the stands answer, and what a frame costs. */
class HallPagesTest {
    private static final class Count implements GachaCanvas {
        int quads, mesh; float left = 9999, right = -9999;
        @Override public void quad(String t, boolean add, float[] x, float[] y, float u0, float v0, float u1, float v1, int c0, int c1, int c2, int c3) {
            quads++;
            for (int i = 0; i < 4; i++) assertTrue(Float.isFinite(x[i]) && Float.isFinite(y[i]), t);
            assertTrue(Math.min(u0, u1) >= -.001 && Math.max(u0, u1) <= 1.001 && Math.min(v0, v1) >= -.001 && Math.max(v0, v1) <= 1.001, t + " is read outside its picture");
        }
        @Override public void mesh(String t, float[] m, int n, int[] rgb) {
            mesh += n; left = 9999; right = -9999;
            for (int i = 0; i < n * 4; i++) { for (int j = 0; j < 5; j++) assertTrue(Float.isFinite(m[i * 5 + j])); assertTrue(m[i * 5 + 2] > 1 && m[i * 5 + 2] < 40, "distance " + m[i * 5 + 2]); assertTrue(m[i * 5 + 3] >= 0 && m[i * 5 + 3] <= 1 && m[i * 5 + 4] >= 0 && m[i * 5 + 4] <= 1); if (m[i * 5 + 1] < 110) { left = Math.min(left, m[i * 5]); right = Math.max(right, m[i * 5]); } }
        }
        @Override public void item(Object o, float cx, float cy, float size) { }
        @Override public void held(Object o, float cx, float cy, float size, double t) { }
        @Override public void plain(String t, float x, float y, float size, int argb) { }
        @Override public float plainWidth(String t, float size) { return t.length() * size / 2; }
        @Override public void clip(float x, float y, float w, float h) { }
        @Override public void unclip() { }
        @Override public float pixels() { return 2.6f; }
    }
    private static HallPages pages(Count c, int n) {
        HallModel m = new HallModel(); List<HallModel.Skill> l = new ArrayList<>(); for (int i = 0; i < n; i++) l.add(new HallModel.Skill(i, "Ultraspeed Regeneration", "text", "icon:a", i == 4)); m.skills = l; return new HallPages(c, m);
    }

    @Test void theModelIsThere() {
        for (String s : new String[]{"head", "jaw", "eye", "lid", "neck0", "neck8", "base", "frame", "base_star", "frame_star"}) assertTrue(HallMesh.parts().containsKey(s) && HallMesh.parts().get(s).length > 0, s);
    }

    @Test void everyGuestIsThereAndAnswers() {
        for (int h = 1; h < HallModel.HOST.length; h++) for (int kind = 0; kind < 5; kind++) {
            String g = HallModel.HOST[h]; for (String s : new String[]{"head", "face", "lid", "body", "arm0", "arm1", "fore0", "fore1", "at"}) assertTrue(HallMesh.parts().containsKey(g + "." + s) && HallMesh.parts().get(g + "." + s).length > 0, g + "." + s);
            Count c = new Count(); HallPages p = pages(c, 3); p.m.host = h; p.m.kind = kind; List<String> heard = new ArrayList<>(); p.life.cue = heard::add; p.mx = 240; p.my = 190; int worst = 0;
            for (double t = 0; t < 50; t += .05) { c.quads = c.mesh = 0; if (t > 46) p.given = 46; p.m.pick = 1; p.draw(t); worst = Math.max(worst, c.quads + c.mesh); }
            assertTrue(worst < 2400, g + ": " + worst + " squares in one frame"); assertFalse(heard.contains("sneeze") || heard.contains("breath") || heard.contains("wing"), "a dragon's sounds: " + heard); assertTrue(heard.contains("tap") && heard.contains("stand"));
        }
    }

    @Test void theHostsAreTheOnesTheServerNames() {
        assertEquals(com.newuniverse.nusmp.hall.HallRules.HOSTS, HallModel.HOST.length); assertEquals("miren", HallModel.HOST[com.newuniverse.nusmp.hall.HallRules.MIREN]); assertEquals("asta", HallModel.HOST[com.newuniverse.nusmp.hall.HallRules.ASTA]); assertEquals("noelle", HallModel.HOST[com.newuniverse.nusmp.hall.HallRules.NOELLE]);
        assertEquals(com.newuniverse.nusmp.hall.HallRules.GRIMOIRES, HallModel.GRIMOIRES); assertEquals(com.newuniverse.nusmp.hall.HallRules.RELICS, HallModel.RELICS); assertEquals(com.newuniverse.nusmp.hall.HallRules.PATHS, HallModel.PATHS); assertEquals(com.newuniverse.nusmp.hall.HallRules.MODES, HallModel.MODES);
    }

    @Test void hisHeadFollowsThePointer() {
        Count c = new Count(); HallPages p = pages(c, 3); p.my = 150; p.mx = 240; p.wake(0); p.draw(0);
        p.mx = 20; for (double t = 0; t < 2.5; t += .05) p.draw(t); float l = (c.left + c.right) / 2;
        p.mx = 460; for (double t = 2.5; t < 5; t += .05) p.draw(t); float r = (c.left + c.right) / 2;
        assertTrue(l < 215 && r > 265, "he leans to the pointer: " + l + " and " + r);
    }

    @Test void everyStandAnswersInEveryWindow() {
        for (float[] w : new float[][]{{0, 0, 480, 270}, {0, -45, 480, 315}, {-75, 0, 555, 270}}) for (int n = 2; n <= 5; n++) {
            Count c = new Count(); HallPages p = pages(c, n); p.k.left = w[0]; p.k.top = w[1]; p.k.right = w[2]; p.k.bottom = w[3]; p.wake(0); p.draw(0); boolean[] seen = new boolean[n]; boolean take = false; p.m.pick = 0;
            for (p.my = w[1]; p.my < w[3]; p.my += 3) for (p.mx = w[0]; p.mx < w[2]; p.mx += 3) { int h = p.hit(); if (h / 1000 == HallPages.SKILL) { seen[h % 1000] = true; assertFalse(p.my > w[3] - 27, "a stand lies under the button"); } take |= h / 1000 == HallPages.TAKE; }
            for (boolean b : seen) assertTrue(b, n + " stands"); assertTrue(take); p.m.pick = -1; p.mx = 240; p.my = w[3] - 17; assertEquals(HallPages.NOTHING, p.hit(), "nothing to take before a choice"); p.given = 1; assertEquals(HallPages.NOTHING, p.hit());
        }
    }

    /** 7.67.0: the paths and difficulties read what HallServer sends; a closed difficulty can be looked at, not taken. */
    @Test void pathsAndDifficulties() {
        Count c = new Count(); HallPages p = pages(c, 0); HallModel m = p.m; m.kind = HallModel.PATHS;
        m.skills = List.of(m.way(0, "safe:", "20", null), m.way(1, "hard:25", "20", null), m.way(2, "cursed:drained", "20", null));
        assertEquals("None", m.skills.get(0).side()); assertEquals("25 % weaker healing", m.skills.get(1).side()); assertEquals("Half the magicules", m.skills.get(2).side());
        assertEquals("The price", m.corner(m.skills.get(0))); assertEquals("Price until floor 20", m.corner(m.skills.get(2))); assertEquals("Go down", m.say(m.taking()));
        m.kind = HallModel.MODES; List<HallModel.Skill> l = new ArrayList<>(); String[] ids = {"normal:here", "extra:open", "hell:step", "heaven:seal"}, sides = {"0", "50", "100", "25"};
        for (int i = 0; i < 4; i++) l.add(m.way(i, ids[i], sides[i], null)); m.skills = l; assertEquals("+50 %", l.get(1).side()); assertEquals(HallModel.Word.WHY_HERE, l.get(0).why()); assertEquals(HallModel.Word.WHY_STEP, l.get(2).why()); assertNull(m.way(9, "x", "0", null));
        p.wake(0); p.draw(0); p.mx = 240; p.my = p.k.bottom - 17;
        for (int i = 0; i < 4; i++) { m.pick = i; p.draw(1 + i); assertEquals(i == 1 ? HallPages.TAKE * 1000 : HallPages.NOTHING, p.hit(), ids[i]); }
        for (String why : new String[]{"top", "seal", "step", "wait", "skill", "here"}) assertNotEquals(HallModel.Word.NO_MODE, m.way(0, "normal:" + why, "0", null).why(), why);
    }

    @Test void aFrameStaysCheap() {
        Count c = new Count(); HallPages p = pages(c, 5); p.m.pick = 4; int worst = 0;
        for (int f = 0; f < 200; f++) { if (f == 150) p.given = f * .05; c.quads = c.mesh = 0; p.mx = f * 2.4; p.my = 170; p.draw(f * .05); worst = Math.max(worst, c.quads + c.mesh); }
        assertTrue(worst < 3400, worst + " squares in one frame");
    }

    @Test void theHallWakesUpFirst() {
        Count c = new Count(); HallPages p = pages(c, 3); List<String> heard = new ArrayList<>(); p.life.cue = heard::add; p.mx = 240; p.my = 190; int worst = 0;
        for (double t = 0; t < 50; t += .05) { c.quads = c.mesh = 0; p.draw(t); worst = Math.max(worst, c.quads + c.mesh); if (t < HallLife.BOOT - .1) assertEquals(HallPages.NOTHING, p.hit(), "nothing to choose while he wakes up"); }
        for (String s : new String[]{"rumble", "candle", "wing", "stand", "breath", "tap", "sneeze", "flutter"}) assertTrue(heard.contains(s), s + " in " + heard);
        assertEquals(1, heard.stream().filter("stand"::equals).count()); assertTrue(worst < 3400, worst + " squares in one frame");
        p.mx = 480 - 40 + 8; p.my = 14; assertEquals(HallPages.MUSIC * 1000, p.hit()); p.mx += 18; assertEquals(HallPages.SOUNDS * 1000, p.hit());
        HallPages q = pages(new Count(), 3); q.draw(0); assertTrue(q.waking(1)); q.wake(1); q.draw(1); assertFalse(q.waking(1), "a click ends it");
    }

    @Test void everySoundIsThere() throws Exception {
        String json = Files.readString(Path.of("src/main/resources/assets/anime_multiverse/sounds.json"));
        for (String n : new String[]{"music", "rumble", "candle", "wing", "flutter", "breath", "tap", "sneeze", "stand", "hover", "choose", "refuse", "gift"})
            assertTrue(json.contains("\"veldanava." + n + "\"") && Files.exists(Path.of("src/main/resources/assets/anime_multiverse/sounds/veldanava/" + n + ".ogg")), n);
    }

    @Test void everyTextIsInTheLanguageFile() throws Exception {
        String lang = Files.readString(Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json"));
        for (HallModel.Word w : HallModel.Word.values()) assertTrue(lang.contains("\"" + w.key() + "\": \"" + w.english + "\""), w.key());
    }
}
