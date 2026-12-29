package com.newuniverse.nusmp.grimoire;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * The sign of a mixed magic, for the left page of its book: made from the two magics' own ink drawings, the same for the same pair whichever half comes first. By the owner's research pack the more solid magic leads:
 * its drawing is the body, the other one grows into it (one of {@link Way}) and leaves its surface on the leader's outline (thorns, frost, drips, ...). Presence and surface of a magic: grimoire_clover/signs.txt.
 * Works on sheets of levels (see {@link CloverPainter}); the drawings stand in the foot of each sheet, painted by tools/blender/grimoire_plates.py. Pure: no game classes.
 */
public final class SymbolMaker {
    /** How the second drawing joins the first: in the freest place beside it, looking out from behind it, in its heart, as its other half across a curved seam, circling it, in the three freest places round it. */
    public enum Way { CROWN, BEHIND, HEART, HALVES, CIRCLE, BUDS }

    /** What a pair's sign is made of. */
    public record Plan(String leader, String follower, Way way, String surface, String mark, int seed) {}

    private record Trait(int presence, String surface) {}

    static final int[] BIG = {160, 320, 54, 54}, MEDIUM = {216, 320, 30, 30}, SMALL = {216, 352, 15, 15};
    static final byte INK = 1, BARE = 2, WASH = 3, WASH_B = 4, SHADE = 5, LIT = 6;      // 7 and 8: shade and light of the second wash
    private static final int[] L = CloverPainter.PAGE_L;
    private static final float CX = 48, CY = 55, U = 96 / 9.8f;            // the middle of the plate and its unit (grimoire_plates.left_page)
    private static volatile Map<String, Trait> traits;

    private SymbolMaker() {}

    private static Map<String, Trait> traits() {
        Map<String, Trait> m = traits;
        if (m != null) return m;
        m = new HashMap<>();
        try (InputStream in = SymbolMaker.class.getResourceAsStream("/assets/anime_multiverse/grimoire_clover/signs.txt")) {
            if (in != null) {
                BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                for (String line; (line = r.readLine()) != null; ) {
                    String[] t = line.strip().split("\\s+");
                    if (t.length == 3 && !t[0].startsWith("#")) m.put(t[0], new Trait(Integer.parseInt(t[1]), t[2]));
                }
            }
        } catch (IOException broken) {
            m.clear();
        }
        return traits = m;
    }

    /** The plan of a pair; the order of the two does not matter. */
    public static Plan plan(String a, String b) {
        Trait none = new Trait(5, "plain"), ta = traits().getOrDefault(a, none), tb = traits().getOrDefault(b, none);
        boolean first = ta.presence != tb.presence ? ta.presence > tb.presence : a.compareTo(b) <= 0;
        String lead = first ? a : b, follow = first ? b : a;
        int h = (lead + ":" + follow).hashCode() * 0x9E3779B9;
        h ^= h >>> 15;
        return new Plan(lead, follow, Way.values()[(h & 0x7FFFFFFF) % Way.values().length], (first ? tb : ta).surface, (first ? ta : tb).surface, h);
    }

    /** The first half's sheet with the pair's own sign on its left page; the sheet itself where the drawings are missing. In the result 3 is the wash of the first half's colour (5 in the shade, 6 in the light) and 4 of the second's (7, 8). */
    static byte[] page(byte[] a, byte[] b, String nameA, String nameB) { return empty(a, CloverPainter.scale(a)) || empty(b, CloverPainter.scale(a)) ? a : draw(a, b, nameA, nameB, true); }

    /** The sign alone, at the top left of an empty sheet (its middle where {@link #page} has it), with the levels of a page. */
    static byte[] sign(byte[] a, byte[] b, String nameA, String nameB) {
        byte[] page = draw(a, b, nameA, nameB, false);
        int s = CloverPainter.scale(a), w = CloverPainter.W * s;
        byte[] out = new byte[page.length];
        for (int y = 0; y < L[3] * s; y++) System.arraycopy(page, (L[1] * s + y) * w + L[0] * s, out, y * w, L[2] * s);
        return out;
    }

    private static byte[] draw(byte[] a, byte[] b, String nameA, String nameB, boolean framed) {
        int s = CloverPainter.scale(a);
        Plan p = plan(nameA, nameB);
        boolean aLeads = p.leader.equals(nameA);
        byte[] lead = aLeads ? a : b, follow = aLeads ? b : a, out = a.clone();
        Ink k = new Ink(out, s, aLeads ? WASH : WASH_B, aLeads ? WASH_B : WASH);
        if (framed) k.frame((p.seed >>> 8 & 1) == 0 ? lead : follow, lead, follow);
        else k.bare();
        float side = (p.seed >>> 9 & 1) == 0 ? -1 : 1;
        switch (p.way) {
            case CROWN -> {
                float way = k.free(lead, -Math.PI / 2, 9, null), c = (float) Math.cos(way), d = (float) Math.sin(way);
                k.stamp(lead, BIG, CX - c * 4, CY - d * 4, false, false, 0); k.surface(p, lead, CX - c * 4, CY - d * 4); k.stamp(follow, MEDIUM, CX + c * 20, CY + d * 20, true, false, 2);
            }
            case BEHIND -> {
                for (int i = -1; i <= 1; i++) k.stamp(follow, MEDIUM, CX + i * 19, CY - 15 - (i == 0 ? 6 : 0), true, i < 0, 1);
                k.stamp(lead, BIG, CX, CY + 5, false, false, 2); k.surface(p, lead, CX, CY + 5);
            }
            case HEART -> { k.stamp(lead, BIG, CX, CY, false, false, 0); k.surface(p, lead, CX, CY); k.stamp(follow, MEDIUM, CX, CY + 2, true, false, 2); }
            case HALVES -> { k.seam(side); k.stamp(lead, MEDIUM, CX - side * 12.5f, CY - 7, false, false, 1); k.stamp(follow, MEDIUM, CX + side * 12.5f, CY + 7, true, false, 1); }
            case CIRCLE -> {
                int n = 6 + (p.seed >>> 10 & 1);
                for (int i = 0; i < n; i++) { double t = Math.PI * 2 * i / n - Math.PI / 2; k.stamp(follow, SMALL, CX + 23.5f * (float) Math.cos(t), CY + 23.5f * (float) Math.sin(t), true, Math.cos(t) < -.01, 0); }
                k.stamp(lead, MEDIUM, CX, CY, false, false, 1);
            }
            case BUDS -> {
                k.stamp(lead, BIG, CX, CY, false, false, 0); k.surface(p, lead, CX, CY);
                float[] taken = {99, 99, 99};
                for (int i = 0; i < 3; i++) { float t = taken[i] = k.free(lead, -Math.PI / 2, 4, taken); k.stamp(follow, SMALL, CX + 24 * (float) Math.cos(t), CY + 24 * (float) Math.sin(t), true, Math.cos(t) < 0, 1); }
            }
        }
        return out;
    }

    /** A level of a drawing in one of the two washes. */
    private static int tone(int v, byte wash) { return v == WASH ? wash : (v == SHADE || v == LIT) && wash == WASH_B ? v + 2 : v; }

    static boolean empty(byte[] sheet, int s) {
        for (int y = 0; y < BIG[3] * s; y++) for (int x = 0; x < BIG[2] * s; x++) if (at(sheet, s, BIG, x, y) != 0) return false;
        return true;
    }

    private static int at(byte[] m, int s, int[] r, int x, int y) { return x < 0 || y < 0 || x >= r[2] * s || y >= r[3] * s ? 0 : m[(r[1] * s + y) * CloverPainter.W * s + r[0] * s + x]; }

    /** A pen on the left page; places are in its 96 x 128 units. */
    private static final class Ink {
        private final byte[] out;
        private final int s;
        private final byte wash, washB;

        Ink(byte[] out, int s, byte wash, byte washB) { this.out = out; this.s = s; this.wash = wash; this.washB = washB; }

        private void set(int x, int y, int v) { if (x >= 0 && y >= 0 && x < L[2] * s && y < L[3] * s) out[(L[1] * s + y) * CloverPainter.W * s + L[0] * s + x] = (byte) v; }

        void bare() { for (int y = 0; y < L[3] * s; y++) for (int x = 0; x < L[2] * s; x++) set(x, y, 0); }

        /** The page of one of the two, its drawing taken out, the small signs in the corners shared between them. */
        void frame(byte[] page, byte[] lead, byte[] follow) {
            float clear = 3.12f * U * s;
            for (int y = 0; y < L[3] * s; y++) for (int x = 0; x < L[2] * s; x++) {
                float dx = x - CX * s, dy = y - CY * s;
                boolean corner = Math.hypot(Math.abs(dx) - 3.45f * U * s, Math.abs(y - 57.2f * s) - 37.7f * s) < 7.6f * s;
                byte[] from = !corner ? page : dx < 0 == dy < 0 ? lead : follow;
                int v = dx * dx + dy * dy < clear * clear ? 0 : at(from, s, L, x, y);
                set(x, y, tone(v, from == lead ? wash : washB));
            }
        }

        /** A drawing with its middle at (cx, cy); halo = how far the page round it is wiped, so it stands in front. */
        void stamp(byte[] sheet, int[] r, float cx, float cy, boolean second, boolean mirrored, int halo) {
            int w = r[2] * s, x0 = Math.round(cx * s - w / 2f), y0 = Math.round(cy * s - w / 2f), h = halo * s;
            if (h > 0) for (int y = 0; y < w; y++) for (int x = 0; x < w; x++) if (at(sheet, s, r, mirrored ? w - 1 - x : x, y) != 0)
                for (int j = -h; j <= h; j++) for (int i = -h; i <= h; i++) if (i * i + j * j <= h * h) set(x0 + x + i, y0 + y + j, 0);
            for (int y = 0; y < w; y++) for (int x = 0; x < w; x++) {
                int v = at(sheet, s, r, mirrored ? w - 1 - x : x, y);
                if (v != 0) set(x0 + x, y0 + y, v == BARE ? 0 : tone(v, second ? washB : wash));
            }
        }

        /** The direction where a drawing leaves most room, so that a second one hides little of it; a little rather near {@code wish}, {@code taken} = ones already used. */
        float free(byte[] sheet, double wish, float pull, float[] taken) {
            float best = 0, least = Float.MAX_VALUE;
            for (int i = 0; i < 16; i++) {
                double a = Math.PI * 2 * i / 16 - Math.PI;
                boolean used = false;
                if (taken != null) for (float t : taken) used |= t < 9 && Math.cos(a - t) > .1;
                if (used) continue;
                float full = 0, cx = BIG[2] / 2f + 19 * (float) Math.cos(a), cy = BIG[3] / 2f + 19 * (float) Math.sin(a);
                for (int y = -10; y <= 10; y += 2) for (int x = -10; x <= 10; x += 2) if (at(sheet, s, BIG, Math.round((cx + x) * s), Math.round((cy + y) * s)) != 0) full++;
                full -= pull * (float) Math.cos(a - wish);
                if (full < least) { least = full; best = (float) a; }
            }
            return best;
        }

        /** The curved line between two halves. */
        void seam(float side) {
            for (int i = 0; i <= 90; i++) { float t = i / 45f - 1; dot(CX + side * 15 * (float) Math.sin(Math.PI * t) * -.62f + side * t * 9, CY - t * 28.5f, .75f, INK); }
        }

        /** The farthest dot of the big drawing in a direction, from its middle. */
        float[] rim(byte[] sheet, double a) {
            float c = (float) Math.cos(a), d = (float) Math.sin(a), half = BIG[2] / 2f;
            for (float t = half * 1.4f; t > 4; t -= .5f) if (at(sheet, s, BIG, Math.round((half + c * t) * s), Math.round((half + d * t) * s)) != 0) return new float[]{c * t, d * t};
            return new float[]{c * 4, d * 4};
        }

        /** The follower's surface along the leader's outline. */
        void surface(Plan p, byte[] lead, float cx, float cy) {
            int n = 15 + (p.seed >>> 12 & 3);
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2 * (i + .35 * Math.sin(p.seed + i * 2.4)) / n;
                float[] q = rim(lead, a);
                mark(p, p.surface, cx + q[0], cy + q[1], (float) a, i);
            }
        }

        private void dot(float x, float y, float r, int v) {
            for (int j = (int) Math.floor((y - r) * s); j <= (y + r) * s; j++) for (int i = (int) Math.floor((x - r) * s); i <= (x + r) * s; i++) {
                float dx = i + .5f - x * s, dy = j + .5f - y * s;
                if (dx * dx + dy * dy <= r * r * s * s) set(i, j, v);
            }
        }

        /** A stroke that starts w0 and ends w1 wide. */
        private void line(float x0, float y0, float x1, float y1, float w0, float w1, int v) {
            int n = Math.max(1, Math.round((float) Math.hypot(x1 - x0, y1 - y0) * s * 1.5f));
            for (int i = 0; i <= n; i++) { float t = i / (float) n; dot(x0 + (x1 - x0) * t, y0 + (y1 - y0) * t, Math.max(.28f, (w0 + (w1 - w0) * t) / 2), v); }
        }

        /** One mark at a place of the outline, a = the way out. */
        private void mark(Plan p, String surface, float x, float y, float a, int i) {
            float c = (float) Math.cos(a), d = (float) Math.sin(a), z = 1 + .25f * ((p.seed >>> (i % 16)) & 1);
            switch (surface) {
                case "thorns" -> { line(x - c, y - d, x + c * 3.4f * z - d, y + d * 3.4f * z + c, 2.2f, .3f, INK); }
                case "bristle" -> { for (int k = -1; k <= 1; k++) line(x - k * d * 1.3f, y + k * c * 1.3f, x + c * 2.8f * z - k * d * 2.2f, y + d * 2.8f * z + k * c * 2.2f, .8f, .3f, INK); }
                case "sparks" -> { if (i % 2 == 0) { float x1 = x + c * 2.6f - d * 1.1f, y1 = y + d * 2.6f + c * 1.1f, x2 = x + c * 2.8f + d * .8f, y2 = y + d * 2.8f - c * .8f; line(x + c, y + d, x1, y1, .9f, .7f, INK); line(x1, y1, x2, y2, .7f, .7f, INK); line(x2, y2, x + c * 5.4f, y + d * 5.4f, .7f, .3f, INK); } }
                case "petals" -> { if (i % 2 == 0) { for (int k = 0; k < 5; k++) { double t = Math.PI * 2 * k / 5 + a; dot(x + 1.35f * (float) Math.cos(t), y + 1.35f * (float) Math.sin(t), 1.25f, INK); } for (int k = 0; k < 5; k++) { double t = Math.PI * 2 * k / 5 + a; dot(x + 1.35f * (float) Math.cos(t), y + 1.35f * (float) Math.sin(t), .75f, washB); } dot(x, y, .55f, INK); } }
                case "frost" -> { if (i % 2 == 0) for (int k = 0; k < 3; k++) { double t = a + Math.PI * k / 3; float e = (float) Math.cos(t) * 2.3f * z, f = (float) Math.sin(t) * 2.3f * z; line(x + c - e, y + d - f, x + c + e, y + d + f, .75f, .75f, INK); } else line(x, y, x + c * 3, y + d * 3, 1.3f, .3f, INK); }
                case "drips" -> { if (d > -.35f) { float len = 2 + 2.4f * z * (1 + i % 3 * .5f); line(x, y - 1, x, y + len, 1.5f, .8f, INK); dot(x, y + len, 1.15f, INK); dot(x, y + len, .55f, washB); } }
                case "scales" -> { line(x - d * 1.8f, y + c * 1.8f, x + c * 1.8f, y + d * 1.8f, .8f, .8f, INK); line(x + c * 1.8f, y + d * 1.8f, x + d * 1.8f, y - c * 1.8f, .8f, .8f, INK); }
                case "smoke" -> { if (i % 2 == 0) for (int k = 0; k < 16; k++) { double t = a + k * .36; float r = 2.7f - k * .13f; dot(x + c * 2.2f + r * (float) Math.cos(t), y + d * 2.2f + r * (float) Math.sin(t), .42f, INK); } }
                case "moss" -> { for (int k = -1; k <= 1; k++) dot(x - k * d * 1.7f, y + k * c * 1.7f, 1.3f, INK); for (int k = -1; k <= 1; k++) dot(x - k * d * 1.7f - .2f, y + k * c * 1.7f - .2f, .75f, washB); }
                case "stitch" -> { line(x - c * 1.9f, y - d * 1.9f, x + c * 1.9f, y + d * 1.9f, .85f, .85f, INK); dot(x + c * 1.9f, y + d * 1.9f, .65f, INK); }
                case "glint" -> { if (i % 3 == 0) { float X = x + c * 2.6f, Y = y + d * 2.6f; for (int k = 0; k < 4; k++) line(X, Y, X + (k % 2 == 0 ? 0 : k == 1 ? 2.3f : -2.3f), Y + (k % 2 == 1 ? 0 : k == 0 ? 2.9f : -2.9f), 1.4f, .3f, INK); } }
                case "runes" -> { if (i % 2 == 0) { float X = x + c * 3.2f, Y = y + d * 3.2f; line(X, Y - 1.9f, X, Y + 1.9f, .75f, .75f, INK); int g = p.seed >>> (i % 12) & 3; float o = g % 2 == 0 ? 1.4f : -1.4f; line(X, Y - 1.6f, X + o, Y - .3f, .75f, .75f, INK); if (g > 1) line(X, Y + 1.4f, X - o, Y + .2f, .75f, .75f, INK); else line(X, Y + .4f, X + o, Y + 1.5f, .75f, .75f, INK); } }
                case "ink" -> { dot(x + c * 1.2f, y + d * 1.2f, 1.1f * z, INK); dot(x + c * 3.4f - d * (i % 3 - 1), y + d * 3.4f + c * (i % 3 - 1), .7f, INK); if (i % 2 == 0) dot(x + c * 5, y + d * 5, .42f, INK); }
                case "rust" -> { for (int k = 0; k < 3; k++) dot(x - c * (1.5f + k * 1.7f) - d * (k - 1) * 1.6f, y - d * (1.5f + k * 1.7f) + c * (k - 1) * 1.6f, .75f, k % 2 == 0 ? washB : INK); }
                case "cracks" -> { if (i % 2 == 0) { float x1 = x - c * 3 - d * 1.4f, y1 = y - d * 3 + c * 1.4f, x2 = x - c * 5.4f + d * .9f, y2 = y - d * 5.4f - c * .9f; line(x + c, y + d, x1, y1, 1.4f, 1.1f, 0); line(x1, y1, x2, y2, 1.1f, .8f, 0); line(x2, y2, x - c * 8.5f - d, y - d * 8.5f + c, .8f, .3f, 0); } }
                case "veins" -> { if (i % 2 == 0) { float x1 = x - c * 3 + d * 1.3f, y1 = y - d * 3 - c * 1.3f; line(x, y, x1, y1, 1.1f, .8f, washB); line(x1, y1, x - c * 6.2f, y - d * 6.2f, .8f, .4f, washB); line(x1, y1, x - c * 4.8f + d * 3, y - d * 4.8f - c * 3, .7f, .3f, washB); line(x + c * .4f, y + d * .4f, x + c * 2.4f, y + d * 2.4f, 1.1f, .3f, INK); } }
                default -> { if (i % 2 == 0) { line(x + c * 2 - d * 2.4f, y + d * 2 + c * 2.4f, x + c * 3, y + d * 3, .3f, .8f, INK); line(x + c * 3, y + d * 3, x + c * 2 + d * 2.4f, y + d * 2 - c * 2.4f, .8f, .3f, INK); } }
            }
        }
    }
}
