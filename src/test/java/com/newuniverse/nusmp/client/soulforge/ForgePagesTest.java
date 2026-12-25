package com.newuniverse.nusmp.client.soulforge;

import com.newuniverse.nusmp.client.gacha.menu.GachaCanvas;
import com.newuniverse.nusmp.client.soulforge.ForgeModel.Row;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The Soul Forge screen without the game: which skill is chosen, when each button answers, and what a frame costs. */
class ForgePagesTest {
    private static final class Count implements GachaCanvas {
        int quads;
        @Override public void quad(String t, boolean add, float[] x, float[] y, float u0, float v0, float u1, float v1, int c0, int c1, int c2, int c3) {
            quads++;
            for (int i = 0; i < 4; i++) assertTrue(Float.isFinite(x[i]) && Float.isFinite(y[i]), t);
            assertTrue(Math.min(u0, u1) >= -.001 && Math.max(u0, u1) <= 1.001 && Math.min(v0, v1) >= -.001 && Math.max(v0, v1) <= 1.001, t + " is read outside its picture");
        }
        @Override public void warm(String t) { }
        @Override public void item(Object o, float cx, float cy, float size) { }
        @Override public void held(Object o, float cx, float cy, float size, double t) { }
        @Override public void plain(String t, float x, float y, float size, int argb) { }
        @Override public float plainWidth(String t, float size) { return t.length() * size / 2; }
        @Override public void clip(float x, float y, float w, float h) { }
        @Override public void unclip() { }
        @Override public float pixels() { return 2.6f; }
    }
    private static Row row(String id, int mastery, int have) { return new Row(id, "icon:a", "icon:b", id, id + "!", mastery, "item", "Bell", 2, have, 0, false); }
    private static int at(ForgePages p, double x, double y) { p.mx = x; p.my = y; return p.hit(100); }

    @Test void choosesAndKeeps() {
        ForgeModel m = new ForgeModel(); m.cores = 1; List<Row> l = new ArrayList<>();
        for (int i = 0; i < 8; i++) l.add(row("s" + i, i > 5 ? 100 : 40, i > 5 ? 2 : 0));
        m.rows(l); assertEquals(6, m.pick, "the first skill that is ready is chosen"); assertTrue(m.scroll <= 6 && 6 < m.scroll + ForgeModel.SHOWN);
        l.remove(0); m.rows(l); assertEquals("s6", m.row().id());
        l.remove(5); m.rows(l); assertNotNull(m.row()); m.rows(List.of()); assertNull(m.row()); assertEquals(0, m.scroll);
    }

    @Test void buttonsAnswerOnlyWhenTheyCan() {
        ForgeModel m = new ForgeModel(); ForgePages p = new ForgePages(new Count(), m); m.rows(List.of(row("a", 100, 0), row("b", 99, 2)));
        assertEquals(0, at(p, 290, 236), "no anvil without the price"); assertEquals(0, at(p, 322, 207), "no core to fill");
        m.empty = 1; assertEquals(ForgePages.GIVE * 1000, at(p, 322, 207)); m.strong = false; assertEquals(0, at(p, 322, 207)); m.strong = true;
        assertEquals(ForgePages.ROW * 1000 + 1, at(p, 60, 90)); assertEquals(0, at(p, 60, 130));
        m.cores = 1; m.rows(List.of(row("a", 100, 2), row("b", 99, 2))); assertEquals(ForgePages.FORGE * 1000, at(p, 290, 236)); assertEquals(0, at(p, 322, 207), "a soul is here already");
        m.pick(1); assertEquals(0, at(p, 290, 236), "99% is not mastered"); m.free = true; m.pick(0); m.cores = 0; assertEquals(ForgePages.FORGE * 1000, at(p, 290, 236));
        p.born = 99.5; assertEquals(0, at(p, 290, 236), "nothing answers while the light gathers"); assertEquals(0, at(p, 60, 90)); p.born = 90; assertEquals(ForgePages.FORGE * 1000, at(p, 290, 236));
    }

    @Test void aFrameStaysCheap() {
        ForgeModel m = new ForgeModel(); m.cores = 1; List<Row> l = new ArrayList<>(); for (int i = 0; i < 40; i++) l.add(row("skill number " + i, i * 3, 2)); m.rows(l);
        Count c = new Count(); ForgePages p = new ForgePages(c, m); int worst = 0;
        for (int f = 0; f < 200; f++) { if (f == 80) p.born = f * .05; c.quads = 0; p.draw(f * .05); worst = Math.max(worst, c.quads); }
        assertTrue(worst < 1100, worst + " quads in one frame");
    }

    @Test void everyTextIsInTheLanguageFile() throws Exception {
        String lang = Files.readString(Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json"));
        for (ForgeModel.Word w : ForgeModel.Word.values()) assertTrue(lang.contains("\"" + w.key() + "\": \"" + w.english + "\""), w.key());
    }
}
