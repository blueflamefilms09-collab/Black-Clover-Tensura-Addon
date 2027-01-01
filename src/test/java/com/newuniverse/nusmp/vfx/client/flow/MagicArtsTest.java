package com.newuniverse.nusmp.vfx.client.flow;

import static org.junit.jupiter.api.Assertions.*;

import com.newuniverse.nusmp.vfx.SpellArts;
import com.newuniverse.nusmp.vfx.ElementFlow;
import com.newuniverse.nusmp.vfx.SpellLooks;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import org.junit.jupiter.api.Test;

/** Spells with a drawing of their own: every row of spell_arts.txt is read, has its drawing, and no drawing passes the limit of the mesh. */
class MagicArtsTest {
    @Test void everyRowIsReadAndDrawn() throws Exception {
        long lines = Files.readAllLines(Path.of("src/main/resources/assets/anime_multiverse/spell_arts.txt")).stream().map(String::strip).filter(l -> !l.isEmpty() && !l.startsWith("#") && !l.startsWith("@")).count();
        assertEquals(lines, SpellArts.ROWS.size(), "a row could not be read");
        assertTrue(SpellLooks.COUNT + lines < 4096, "a look has 12 bits");
        var seen = new HashSet<String>();
        for (SpellArts.Row r : SpellArts.ROWS) {
            assertTrue(seen.add(r.book() + "/" + r.page()), "twice: " + r.page());
            assertNotNull(MagicArts.ALL.get(r.art()), "no drawings called " + r.art());
            assertTrue(Arrays.asList(MagicArts.art(r.art()).pages()).contains(r.page()), r.art() + " does not draw " + r.page());
        }
    }

    @Test void theTagArrives() {
        for (int look : new int[]{0, SpellLooks.COUNT - 1}) for (int part = 0; part < 8; part++) {
            long s = SpellLooks.tag(look, part, 0x123456789ABCDEFL);
            assertEquals(look, SpellLooks.look(s)); assertEquals(part, SpellLooks.part(s));
        }
        assertEquals(-1, SpellLooks.look(0x5AB1L << 48));
        for (float yaw : new float[]{0, 90, -90, 180, 725, -400}) {                             // +x is turned to where he looks: x = -sin, z = cos
            float a = SpellLooks.turn(SpellLooks.tag(3, 9, SpellLooks.turned(yaw, 77)));
            assertEquals(-Math.sin(Math.toRadians(yaw)), Math.cos(a), 0.02); assertEquals(Math.cos(Math.toRadians(yaw)), -Math.sin(a), 0.02);
        }
    }

    /** Every part a row asks for draws something, within the limit, at the sizes and times the books send. */
    @Test void noDrawingIsEmptyOrTooLarge() {
        MagicMesh m = new MagicMesh();
        for (int row = 0; row < SpellArts.ROWS.size(); row++) {
            SpellArts.Row r = SpellArts.ROWS.get(row);
            for (int part = 0; part < 3; part++) {
                boolean asked = false;
                for (SpellArts.Use u : r.uses()) asked |= u != null && (u.part() & 3) == part;
                for (SpellArts.Use u : r.more()) asked |= (u.part() & 3) == part;
                if (!asked) continue;
                int most = 0;
                for (float dur : part == 2 ? new float[]{12, 16, 20, 40, 100} : new float[]{12, 20, 40, 100}) for (float size : new float[]{0.5f, 1, 2, 6}) for (float len : new float[]{2, 9, 24}) for (int k = 0; k < 12; k++) {
                    m.begin(-4, 1.6f, 0.3f, 0, 0, 1, 0, 1, 0, 1, 1);
                    MagicArts.draw(m, row, part, dur * k / 12f, dur, len, size, 0xFF8040);
                    most = Math.max(most, m.quads());
                }
                assertTrue(most > 0, r.page() + " draws nothing for part " + part);
                assertTrue(most < MagicMesh.MAX_QUADS, r.page() + " part " + part + " reaches the limit of the mesh");
            }
        }
    }

    /** What the server sends with a drawing is undone on a client that keeps the old look: a seed nobody takes for a tag or for a marked one. */
    @Test void withTheOldLookTheTagIsGone() {
        for (int low = 0; low < 65536; low++) {
            long s = SpellArts.plain(VfxShape.TREE_ROOTS.ordinal(), SpellLooks.tag(SpellLooks.COUNT, SpellLooks.BURST, SpellLooks.turned(123, low)));
            assertEquals(-1, SpellLooks.look(s));
            assertNotEquals(1, s >> 40, "read as a mark of ElementFlow");
            assertEquals(low, s & 0xFFFF, "what a seed says in its low bits (roots, dice, words) stays");
            if (low < 16) assertEquals(low, s); else assertTrue(s < 0 || s >= 65536);
        }
        SpellArts.Row r = SpellArts.ROWS.get(0);
        assertFalse(SpellArts.shown(r), "the old look is the default");
        SpellArts.show(SpellArts.arts());
        try { assertTrue(SpellArts.shown(r)); } finally { SpellArts.show(java.util.Set.of()); }
    }

    /** A tagged effect of ElementFlow plays the very same older shape, as often as before, on a client that keeps the old look. */
    @Test void theOlderShapeComesBack() {
        assertTrue(VfxShape.values().length <= 1024, "ten bits for the older shape in SpellArts.bits");
        for (VfxShape own : VfxShape.values()) {
            if (!ElementFlow.owns(own)) continue;
            long[] sent = {ElementFlow.seed(VfxShape.FLAME_TRAIL, 0), ElementFlow.seed(VfxShape.values()[VfxShape.values().length - 1], 25), 0x123456789ABCDEFL};      // an attack, a field every 25 ticks, a command that names the new shape
            for (long seed : sent) {
                long back = SpellArts.plain(own.ordinal(), SpellLooks.tag(SpellLooks.COUNT, SpellLooks.ZONE, SpellLooks.turned(123, SpellArts.bits(own.ordinal(), seed))));
                assertEquals(ElementFlow.before(own, seed), ElementFlow.before(own, back), own.name());
                assertEquals(ElementFlow.every(seed), ElementFlow.every(back), own.name());
            }
        }
    }

    @Test void theWordsOfARow() throws Exception {
        SpellArts.Row lance = row("frost_lance"), prison = row("ice_prison"), fangs = row("endless_ice_fangs");
        assertTrue(lance.shot() && !prison.shot());
        assertTrue(lance.more().get(0).body() && !lance.more().get(0).level() && lance.more().get(0).blocks() == 24);
        assertTrue(fangs.more().get(0).level());
        SpellArts.Row blades = row("judgment"), speed = row("light_speed");                    // !prop: the drawing takes the place of what the page puts into the world, on clients that show it
        assertTrue(blades.prop() && !speed.prop());
        int at = SpellArts.ROWS.indexOf(blades);
        SpellArts.during(SpellArts.of("book_light", "judgment", 0), () -> { assertEquals(at, SpellArts.propRow()); return true; });
        SpellArts.during(SpellArts.of("book_light", "light_speed", 0), () -> { assertEquals(-1, SpellArts.propRow()); return true; });
        assertEquals(-1, SpellArts.propRow());
        assertFalse(SpellArts.hidesProp(at) || SpellArts.hidesProp(-1) || SpellArts.hidesProp(9999));
        SpellArts.show(SpellArts.arts());
        try {
            assertTrue(SpellArts.hidesProp(at) && SpellArts.hidesProp(at, 9999, 100));
            int march = SpellArts.ROWS.indexOf(row("pawn_march")), snare = SpellArts.ROWS.indexOf(row("soldier_snare"));      // !prop:22 and !prop:-42
            assertTrue(SpellArts.hidesProp(march, 21, 200) && !SpellArts.hidesProp(march, 22, 200));
            assertTrue(SpellArts.hidesProp(snare, 157, 200) && !SpellArts.hidesProp(snare, 158, 200));
        } finally { SpellArts.show(java.util.Set.of()); }
        SpellArts.Use held = prison.uses()[com.newuniverse.nusmp.vfx.VfxShape.ICE_FX2.ordinal()];
        assertEquals(74, held.lasts(60)); assertEquals(45, lance.more().get(0).lasts(20)); assertEquals(18, new SpellArts.Use(0, 1, 0, false, -1, false, false, SpellArts.Use.CAST).lasts(18));
        SpellArts.Use coffin = row("ultimate_ice").more().get(0);
        assertTrue(!coffin.due(135, 170) && coffin.due(136, 170) && coffin.due(0, 20), "34 ticks before the release, at once if the wind-up is shorter");
        assertTrue(!lance.more().get(0).due(500, 100), "sent with the cast of its page, never by a wind-up");
        assertTrue(new SpellArts.Use(0, 1, 0, false, -1, false, false, SpellArts.Use.START).due(0, 170));
        assertTrue(SpellArts.stops(SpellLooks.tag(SpellLooks.COUNT, SpellLooks.HIDE | SpellLooks.EXTRA, 5)) && !SpellArts.stops(SpellLooks.tag(SpellLooks.COUNT, SpellLooks.HIDE, 5)));
    }

    /** Luck's look of a shared page comes with his grimoire only; a page without a look of his is the same for everybody. */
    @Test void aCharactersOwnLook() {
        assertEquals("lightning_surge/luck", SpellArts.of("book_lightning", "lightning_surge", "luck", 0).page());
        for (String who : new String[]{null, "gadjah", "noelle"}) assertEquals("lightning_surge", SpellArts.of("book_lightning", "lightning_surge", who, 0).page());
        assertEquals("chain", SpellArts.of("book_lightning", "chain", "luck", 0).page());
        assertNull(SpellArts.of("book_lightning", "thunder_fiend", "luck", 0));
    }

    /** What a page draws on the bodies it names, and a flight that lasts as long as its way. */
    @Test void onABody() {
        SpellArts.Use mark = row("seal").more().get(0);
        assertTrue(mark.part() == SpellLooks.MARK_BODY && mark.at() == SpellArts.Use.BODY && !mark.due(500, 100), "sent by the page for each body, never by a wind-up");
        assertEquals(100, mark.lasts(100)); assertEquals(20, mark.lasts(20));
        long seed = SpellLooks.tag(SpellLooks.COUNT, SpellLooks.MARK_BODY, 5);
        assertTrue(SpellLooks.part(seed) == SpellLooks.MARK_BODY && !SpellArts.stops(seed));
        assertEquals(1.6f, row("seal_stamp").more().get(0).pace());
        assertTrue(java.util.Arrays.stream(row("seal").uses()).allMatch(java.util.Objects::isNull), "the approved Seal is left alone");
    }
    private static SpellArts.Row row(String page) { return SpellArts.ROWS.stream().filter(r -> r.page().equals(page)).findFirst().orElseThrow(); }

    /** At most 2300 faces for one cast, no memory taken while drawing, and as many at once as are allowed within what one frame may have. */
    @Test void theCostOfADrawing() {
        MagicMesh m = new MagicMesh();
        var memory = (com.sun.management.ThreadMXBean) java.lang.management.ManagementFactory.getThreadMXBean();
        long me = Thread.currentThread().threadId();
        int[] full = new int[SpellArts.ROWS.size()], half = new int[full.length], fifth = new int[full.length];
        for (int row = 0; row < full.length; row++) {
            for (float detail : new float[]{1, 0.5f, 0.2f}) for (int part = 0; part < 3; part++) {
                if (!asks(SpellArts.ROWS.get(row), part)) continue;
                int most = 0;
                long least = Long.MAX_VALUE;                                             // the JVM itself takes a little now and then: up to four runs of 1440 frames, one without any is the proof
                for (int run = 0; run < 4 && least > 256; run++) { long before = memory.getThreadAllocatedBytes(me); most = frames(m, row, part, detail); least = Math.min(least, memory.getThreadAllocatedBytes(me) - before); }
                int[] into = detail == 1 ? full : detail == 0.5f ? half : fifth;
                into[row] = Math.max(into[row], most);
                assertTrue(least <= 256, SpellArts.ROWS.get(row).page() + " takes memory for every frame: " + least);
            }
            System.out.println("art " + SpellArts.ROWS.get(row).page() + " " + full[row] + " " + half[row] + " " + fifth[row]);
            if (!asks(SpellArts.ROWS.get(row), 0) && !asks(SpellArts.ROWS.get(row), 1) && !asks(SpellArts.ROWS.get(row), 2)) continue;      // only marks bodies (SealCracks: 24 faces each)
            assertTrue(full[row] > 0 && full[row] < 2300, SpellArts.ROWS.get(row).page() + ": " + full[row] + " faces");
        }
        int f = Arrays.stream(full).max().orElse(0), h = Arrays.stream(half).max().orElse(0);
        int all = f + (SpellArts.MAX_AT_ONCE - 1) * h;
        System.out.println("at once: at most " + all + " faces");
        assertTrue(all <= com.newuniverse.nusmp.perf.VfxQuality.HIGH.frameVertices / 4, "at once: " + all);
    }
    private static boolean asks(SpellArts.Row r, int part) {
        for (SpellArts.Use u : r.uses()) if (u != null && (u.part() & 3) == part) return true;
        for (SpellArts.Use u : r.more()) if ((u.part() & 3) == part) return true;
        return false;
    }
    private static final float[] LONG = {32, 46, 80, 200}, WIDE = {0.9f, 2.4f, 5, 8}, HUGE = {4, 14, 20, 24}, FAR = {4, 10, 24};
    private static int frames(MagicMesh m, int row, int part, float detail) {
        int most = 0;
        for (float dur : LONG) for (float size : SpellArts.ROWS.get(row).page().startsWith("ultimate_") ? HUGE : WIDE) for (float len : FAR) for (int k = 0; k < 30; k++) {
            m.begin(-6, 1.6f, 0.3f, 0, 0, 1, 0, 1, 0, 1, detail);
            MagicArts.draw(m, row, part, dur * k / 30f, dur, len, size, 0xFF8040);
            most = Math.max(most, m.quads());
        }
        return most;
    }

    /** The screen darkens, by at most a quarter and for at most eight ticks, and never lights up. */
    @Test void theScreenOnlyDarkens() {
        for (float t = -5; t < 30; t += 0.25f) { float d = MagicArts.dark(t, 1); assertTrue(d >= 0 && d <= 0.25f, "at " + t); if (t >= 8) assertEquals(0, d); }
        for (int row = 0; row < SpellArts.ROWS.size(); row++) { float b = MagicArts.blow(row, 74); assertTrue(b == -1 || b > 0, SpellArts.ROWS.get(row).page() + " " + b); }
    }

    /** The colour switch: up once and down once, at most 22 ticks, never two within three seconds, only near; and what the drawings ask for fits in them. */
    @Test void theScreenTurnsOnceAndBack() {
        for (int ticks = 0; ticks <= 40; ticks++) {
            var c = new ScreenColours(0, ticks, 0, 0xFFFFFF);
            assertTrue(c.ticks() <= ScreenColours.MOST && ScreenColours.MOST < ScreenColours.PAUSE);
            float before = 0, step = 0; int turns = 0; boolean up = true;
            for (float t = -1; t < 30; t += 0.1f) {
                float k = c.strength(t), d = k - before;
                assertTrue(k >= 0 && k <= 1 && (t < c.ticks() || k == 0), ticks + " at " + t);
                if (d != 0 && d > 0 != up) { up = !up; turns++; }
                if (d < 0) step = Math.max(step, -d);
                before = k;
            }
            assertEquals(1, turns, "one wave, no flicker: " + ticks);
            assertEquals(1, c.strength(ScreenColours.IN), 1e-6);
            assertTrue(step < 0.06f, "soft out: " + ticks + " " + step);
        }
        assertTrue(ScreenColours.may(40, 24, 60) && ScreenColours.may(3, 40, 60) && !ScreenColours.may(25, 25, 60) && !ScreenColours.may(3, 3, 59));
        for (int row = 0; row < SpellArts.ROWS.size(); row++) { var c = MagicArts.colours(row, 74); assertTrue(c == null || c.at() >= 0 && c.at() < 74, SpellArts.ROWS.get(row).page()); }
    }

    /** An Ultimate is drawn as wide as it hits: its radius in blocks is not cut, and one that rises from the ground is not lifted off it. */
    @Test void anUltimateKeepsItsRadius() {
        for (int row = 0; row < SpellArts.ROWS.size(); row++) {
            int id = (FlowTrios.SPELLS + SpellLooks.COUNT + row) * 3;
            for (int part : new int[]{SpellLooks.ZONE, SpellLooks.BURST}) assertEquals(20, FlowTrios.size(id + part, 20, 100, 1));
            assertEquals(4, FlowTrios.size(id + SpellLooks.CAST, 20, 100, 24));
            float lift = MagicArts.lift(row);
            assertTrue(lift == 0 || lift == 1, "a burst stands on the ground or one block over it: " + SpellArts.ROWS.get(row).page());
        }
    }

    /** The words that reach a foe: at its feet, or climbing to it with everything in it upright. */
    @Test void theWordsForAFoe() throws Exception {
        var read = SpellArts.class.getDeclaredMethod("use", String.class);
        read.setAccessible(true);
        SpellArts.Use feet = (SpellArts.Use) read.invoke(null, "feet*1.5:60"), slope = (SpellArts.Use) read.invoke(null, "slope@18>*1.5:46"), turned = (SpellArts.Use) read.invoke(null, "frontfeet@9>"), run = (SpellArts.Use) read.invoke(null, "run@18"), zone = (SpellArts.Use) read.invoke(null, "front");
        assertTrue(feet.feet() && feet.part() == SpellLooks.ZONE && feet.lasts(20) == 60 && !feet.slope());
        assertTrue(turned.feet() && turned.part() == (SpellLooks.ZONE | SpellLooks.FRONT) && turned.body());
        assertTrue(slope.slope() && !slope.level() && !slope.feet() && (slope.part() & 3) == SpellLooks.CAST && slope.body());
        assertTrue(!run.slope() && !run.feet() && !zone.feet() && !zone.slope());
        long s = SpellLooks.tag(SpellLooks.COUNT, SpellLooks.ZONE | SpellLooks.EXTRA, SpellLooks.turned(90, SpellLooks.by(70000, 0x123456789ABL)));
        assertTrue(SpellLooks.by(s, 70000) && !SpellLooks.by(s, 70001) && SpellLooks.part(s) == (SpellLooks.ZONE | SpellLooks.EXTRA), "an extra drawing says who cast it");
    }

    /** What a drawing may ask of its place: nobody there without a game; with foes, a caster and a ground every drawing keeps to its limit, is made of real numbers and takes no memory. */
    @Test void aDrawingInItsPlace() {
        CastSite s = MagicArt.SITE;
        assertEquals(-1, s.foes);
        assertEquals(0xFF123456, s.ground(0, 0, 0, 0xFF123456));
        MagicMesh m = new MagicMesh();
        var memory = (com.sun.management.ThreadMXBean) java.lang.management.ManagementFactory.getThreadMXBean();
        long me = Thread.currentThread().threadId();
        for (int row = 0; row < SpellArts.ROWS.size(); row++) for (int part = 0; part < 3; part++) {
            if (!asks(SpellArts.ROWS.get(row), part) || MagicArts.seek(row, part, 5) <= 0 && !MagicArts.caster(row)) continue;
            for (int foes : new int[]{0, 1, 12}) {
                s.foes = foes; s.caster = true; s.cx = -2; s.cy = -1.5f; s.body = 0.4f; s.stride = 0.7f; s.shot = foes;
                for (int i = 0; i < foes; i++) { s.x[i] = i % 4 * 2 - 3; s.z[i] = i / 4 * 2 - 2; s.y[i] = -1.5f; s.high[i] = i % 5 == 4 ? 0.5f : 1.8f; s.wide[i] = 0.6f; s.turn[i] = i; }
                try {
                    long least = Long.MAX_VALUE;
                    for (int run = 0; run < 3; run++) { long before = memory.getThreadAllocatedBytes(me); int most = frames(m, row, part, 1); least = Math.min(least, memory.getThreadAllocatedBytes(me) - before); assertTrue(most < 2300, SpellArts.ROWS.get(row).page() + " with " + foes + " foes: " + most); }
                    assertTrue(least <= 256, SpellArts.ROWS.get(row).page() + " takes memory for every frame: " + least);
                    for (int i = 0; i < m.quads() * 12; i++) assertTrue(Math.abs(m.pos[i]) < 1000, SpellArts.ROWS.get(row).page() + " with " + foes + " foes: a point that is no place");
                } finally { s.clear(); }
            }
        }
        m.begin(4, 1.6f, 1, 0, 0, 1, 0, 1, 0, 1, 1);
        CasterDouble.draw(m, 0, 0, 0, 0, -1, CasterDouble.ALL, true);
        assertTrue(m.quads() > 12 && m.quads() <= 36, "the double: " + m.quads());
        for (int i = 0; i < m.quads(); i++) assertEquals(CasterDouble.SKIN, m.tex[i]);
    }
}
