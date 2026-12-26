package com.newuniverse.nusmp.client.nameless.hall;

import com.newuniverse.nusmp.client.gacha.menu.GachaCanvas;
import com.newuniverse.nusmp.client.nameless.hall.HallModel.Skill;
import com.newuniverse.nusmp.client.nameless.hall.HallModel.Word;
import com.newuniverse.nusmp.client.ui.art.ArtInk;

import static com.newuniverse.nusmp.client.ui.art.ArtInk.*;

/** The Veldanava hall: a still picture of the throne hall, in it the living dragon and one stand per skill ({@link HallScene}), over it the words. His head follows the pointer; when the pointer rests he looks at the chosen skill. Pure numbers, no game class. */
final class HallPages {
    static final int NOTHING = 0, SKILL = 1, TAKE = 2;
    /** Seconds the skill takes to come down to the player. */
    static final double GIFT = 1.9;
    private static final Sheet LIGHT = new Sheet("veldanava_menu/light", 264, 128), HALL = new Sheet("veldanava_menu/hall", 512, 288);
    private static final int[] ORB = {0, 0, 128, 128}, SPARK = {128, 0, 128, 128};
    private static final int WHITE = 0xE8ECF6, GOLD = 0xFFD67A, GREY = 0xA0A8BE, SKY = 0x96CDFF;
    private static final int[] STEP = {0xD6DEEC, 0x78C8FF, 0xBE82FF, 0xFF7846, 0xFF3838};
    private static final float P = .75f;                                  // one pixel of the letters and plates
    /** The burning candles of the picture, in the hall's own space. */
    private static final double[][] CANDLE = {{3.9, -2.9, 1.2}, {6.6, -5.6, .7}, {7.9, -1.6, .8}};

    final ArtInk k;
    final HallModel m;
    final HallScene scene;
    private final GachaCanvas c;
    double mx = -1, my = -1, moved = -99;  // the pointer, and when it last moved
    double given = -1;                    // when the server said yes, -1 = still choosing
    boolean calm;                         // no flash (the game's own "hide lightning flashes")
    private final float[] warm = new float[8], at = new float[3];
    private double last = -1, opened = -1, lx = -1, ly = -1;

    HallPages(GachaCanvas c, HallModel m) { this.c = c; this.m = m; scene = new HallScene(c); k = new ArtInk(c, new Letters(new Sheet("veldanava_menu/letters", HallAtlas.LW, HallAtlas.LH), HallAtlas.SIZE, HallAtlas.CAP, HallAtlas.SPACE, HallAtlas.FONT)); }

    static double standX(int i, int n) { return (i - (n - 1) / 2.0) * (n <= 2 ? 5.2 : n == 3 ? 4.35 : n == 4 ? 3.1 : 2.75); }
    boolean done(double t) { return given >= 0 && t - given >= GIFT; }

    // ---------------------------------------------------------------- places
    private float textY() { return k.bottom - 34; }
    private float plateY() { return Math.min(135 + 80 * scene.zoom, textY() - 20); }
    private float plateW() { return m.skills.size() > 3 ? 66 * Math.min(1.15f, scene.zoom) : 78; }
    private boolean in(double x, double y, double w, double h) { return mx >= x && my >= y && mx < x + w && my < y + h; }
    /** What lies under the pointer: kind * 1000 + number. */
    int hit() {
        if (given >= 0) return NOTHING;
        if (m.chosen() != null && in(240 - 38, k.bottom - 26, 76, 17)) return TAKE * 1000;
        int n = m.skills.size(); float w = plateW(), y = plateY();
        for (int i = 0; i < n; i++) {
            scene.project(standX(i, n), HallScene.SY - .3, 3.02, at); float r = 24 * scene.zoom;
            if (in(at[0] - r, at[1] - r, 2 * r, 2 * r) || in(plateX(i, n) - w / 2, y - 11, w, 22)) return SKILL * 1000 + i;
        }
        return NOTHING;
    }
    private float plateX(int i, int n) { scene.project(standX(i, n), HallScene.SY - .3, 3.02, at); return at[0]; }

    // ---------------------------------------------------------------- brushes
    private void rect(float x, float y, float w, float h, int rgb, float a) { k.pic(LIGHT, false, x, y, w, h, 258, 2, 4, 4, rgb, a); }
    /** A stone plate with chipped corners and a metal lip. */
    private void plate(float cx, float cy, float w, float h, float on) {
        float x = cx - w / 2, y = cy - h / 2; int lip = mix(0x5C647A, 0xE9BA5C, on), low = mix(0x2E3240, 0x7A521E, on), fill = mix(0x181A24, 0x261E1E, on);
        rect(x + 2 * P, y, w - 4 * P, h, 0x0A0A10, 1); rect(x, y + 2 * P, w, h - 4 * P, 0x0A0A10, 1); rect(x + 2 * P, y + P, w - 4 * P, h - 2 * P, low, 1); rect(x + P, y + 2 * P, w - 2 * P, h - 4 * P, low, 1);
        rect(x + 2 * P, y + P, w - 4 * P, P, lip, 1); rect(x + P, y + 2 * P, P, h - 4 * P, lip, 1); rect(x + 3 * P, y + 3 * P, w - 6 * P, h - 6 * P, fill, 1);
        for (int i = 0; i < 4; i++) rect(i % 2 == 0 ? x + 2 * P : x + w - 4 * P, i < 2 ? y + 2 * P : y + h - 4 * P, 2 * P, 2 * P, lip, 1);
    }
    private void say(String s, float x, float y, float size, int rgb, int side, float a, float room) { k.text(s, x, y + size * .33f, size, rgb, side, a, room); }
    private void orb(float x, float y, float r, int rgb, float a) { k.light(LIGHT, ORB, x, y, 2 * r, 2 * r, rgb, a); }
    private void spark(float x, float y, float r, int rgb, float a) { k.light(LIGHT, SPARK, x, y, 2 * r, 2 * r, rgb, a); }

    // ---------------------------------------------------------------- the screen
    void draw(double t) {
        if (opened < 0) opened = t;
        if ((mx != lx || my != ly) && last >= 0) moved = t; lx = mx; ly = my; float dt = last < 0 ? 9 : (float) Math.min(.1, t - last); last = t;
        int n = m.skills.size(), under = hit(); float in = smooth((float) (t - opened) / .7f), gift = given < 0 ? 0 : (float) (t - given);
        scene.zoom = Math.max(1, Math.max((k.right - k.left) / 512, (k.bottom - k.top) / 288)); float z = scene.zoom;
        rect(k.left, k.top, k.right - k.left, k.bottom - k.top, 0x04050A, 1); k.alpha = in; k.pic(HALL, false, 240 - 256 * z, 135 - 144 * z, 512 * z, 288 * z, 0, 0, 512, 288, 0xFFFFFF, 1);
        candles(t);
        for (int i = 0; i < n; i++) { scene.project(standX(i, n), HallScene.SY, 0, at); k.pic(LIGHT, false, at[0] - 40 * z, at[1] - 9 * z, 80 * z, 18 * z, 0, 0, 128, 128, 0x000000, .95f); }
        // where he looks: the pointer; when it rests for a while, the chosen skill; else the player
        double tx = 240, ty = 150;
        if (given >= 0) { tx = gift < .9 ? plateX(Math.max(0, m.pick), Math.max(1, n)) : 240; ty = gift < .9 ? 170 : 250; } else if (t - moved < 3.5 && mx >= k.left) { tx = mx; ty = my; } else if (m.chosen() != null) { tx = plateX(m.pick, n); ty = 175; }
        float nod = given < 0 ? 0 : gift < .5 ? smooth(gift * 2) * .4f : gift < 1.3 ? .4f + .6f * smooth((gift - .5f) * 1.6f) : 1 - smooth((gift - 1.3f) * 1.7f);
        scene.look(t, tx, ty, nod, dt > 5); double b = t % 5.3; boolean blink = b > 5.12 || t % 13.7 > 13.55;
        scene.begin(); scene.dragon(t, blink, Math.max(0, sin(t * .8)) * .12);
        for (int i = 0; i < n; i++) {
            float want = i == m.pick ? 1 : under == SKILL * 1000 + i ? .45f : 0; warm[i & 7] += (want - warm[i & 7]) * (1 - (float) Math.exp(-dt * 9)); float w = warm[i & 7];
            scene.stand(standX(i, n), m.skills.get(i).great(), lift(i, t), mix(0xAEB6C8, 0xFFF4DE, w));
        }
        if (in > .98f) scene.end(); else { rect(k.left, k.top, k.right - k.left, k.bottom - k.top, 0x04050A, 0); if (in > .35f) scene.end(); rect(k.left, k.top, k.right - k.left, k.bottom - k.top, 0x04050A, in > .35f ? (1 - in) / Math.max(.01f, in) : 0); }
        if (!blink) for (int s = -1; s <= 1; s += 2) if (scene.eye(s, at)) orb(at[0], at[1], (7 + 5 * nod) * z, 0xFFA030, .30f + .06f * sin(t * 2.3) + .5f * nod);
        for (int i = 0; i < n; i++) icon(i, n, t, gift);
        motes(t); shade(); words(t, under, gift);
        k.alpha = 1;
    }
    private float lift(int i, double t) { float w = warm[i & 7]; return .13f * w + .035f * w * sin(t * 2.2); }

    private void candles(double t) {
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < CANDLE.length; i++) {
            double[] q = CANDLE[i]; float f = .75f + .13f * sin(t * 7.3 + i * 2 + s) + .12f * sin(t * 12.1 + i * 5 + s * 2); scene.project(s * q[0], q[1], q[2], at); orb(at[0], at[1], 17 * scene.zoom, 0xFF9A3C, .34f * f); orb(at[0], at[1], 4 * scene.zoom, 0xFFE0A0, .5f * f);
        }
    }
    private void icon(int i, int n, double t, float gift) {
        Skill s = m.skills.get(i); double x = standX(i, n), y = 3.02 + lift(i, t); float w = warm[i & 7]; boolean mine = given >= 0 && i == m.pick;
        scene.project(x, HallScene.SY - .3, y, at); float cx = at[0], cy = at[1], r = (float) (.6 * 240 / .72 / at[2] * scene.zoom);
        if (!mine) { k.icon(s.icon(), cx, cy, 2 * r, mix(0xB4BACA, 0xFFFFFF, Math.max(w, s.great() ? .5f : 0)), given >= 0 ? 1 - .5f * smooth(gift * 2) : 1); }
        int hot = s.great() ? 0x6EB4FF : 0xFFB450; orb(cx, cy, r * 2.5f, hot, .42f * w); orb(cx, cy + r * 3.1f, r * 2.2f, hot, .30f * w);
        if (w > .3f && given < 0) for (int j = 0; j < 5; j++) { float q = frac(t * .4 + j * .2 + i * .37); spark(cx + (frac(j * .618) - .5f) * r * 2.8f, cy + r * 1.4f - q * r * 3.2f, 2.4f, hot, w * sin(q * Math.PI)); }
        if (!mine) return;                                                 // the gift: the picture leaves its frame and comes to the player
        float q = smooth((gift - .25f) / 1.1f), big = r * (1 + 1.1f * q), X = cx + (240 - cx) * q, Y = cy + (k.bottom - 74 - cy) * q - 34 * sin(q * Math.PI), out = 1 - smooth((gift - 1.45f) / .4f);
        orb(X, Y, big * 2.6f, hot, .75f * out); if (!calm) { float f = smooth(gift * 5) * (1 - smooth((gift - .2f) * 2)); orb(cx, cy, 70, 0xFFE8B0, .8f * f); }
        k.icon(s.icon(), X, Y, 2 * big, 0xFFFFFF, out); for (int j = 0; j < 14; j++) { float a = j * TAU / 14 + (float) t * .7f, d = big * (1.2f + .9f * frac(gift * .9 + j * .27)); spark(X + cos(a) * d, Y + sin(a) * d, 3.2f, j % 2 == 0 ? hot : 0xFFFFFF, out * smooth(gift * 2)); }
    }
    private static final float[] DUST = new float[30 * 4];
    static { var r = new java.util.Random(5); for (int i = 0; i < DUST.length; i++) DUST[i] = r.nextFloat(); }
    private void motes(double t) {
        float w = k.right - k.left, h = k.bottom - k.top;
        for (int i = 0; i < 30; i++) { float z = frac(DUST[i * 4 + 2] + t * (.012 + .02 * DUST[i * 4 + 1])); spark(k.left + DUST[i * 4] * w + 9 * sin(t * .3 + i), k.bottom - z * h, 1 + 1.6f * DUST[i * 4 + 3], i % 3 == 0 ? 0xFFC878 : 0x9FC0FF, .5f * sin(z * Math.PI) * (.6f + .4f * sin(t * 1.7 + i * 2))); }
    }
    private final float[] xs = new float[4], ys = new float[4];
    private void shade() {
        xs[0] = xs[1] = k.left; xs[2] = xs[3] = k.right; ys[0] = ys[3] = k.bottom - 62; ys[1] = ys[2] = k.bottom; int lo = Math.round(178 * k.alpha) << 24 | 0x06070C;
        c.quad(LIGHT.tex(), false, xs, ys, 258f / 264, 2f / 128, 262f / 264, 6f / 128, 0x06070C, lo, lo, 0x06070C);
    }

    private void words(double t, int under, float gift) {
        int n = m.skills.size(); float w = plateW(), y = plateY(), off = given >= 0 ? 1 - smooth(gift * 3) : 1, was = k.alpha; k.alpha = was * off;
        for (int i = 0; i < n; i++) {
            Skill s = m.skills.get(i); float x = plateX(i, n), on = warm[i & 7]; int ink = mix(s.great() ? SKY : WHITE, GOLD, i == m.pick ? 1 : 0); String[] q = two(s.name(), w - 9); float h = n > 3 ? 21 : 13.5f;
            plate(x, y, w, h, on); if (q.length == 1) say(q[0], x, y, 9, ink, 0, 1, w - 8); else { say(q[0], x, y - 4, 9, ink, 0, 1, w - 8); say(q[1], x, y + 4.2f, 9, ink, 0, 1, w - 8); }
            if (s.great()) say(m.say(Word.GREAT), x, 135 - 2 * scene.zoom, 9, SKY, 0, .8f + .2f * sin(t * 2.4), 80);
        }
        Skill p = m.chosen(), look = under / 1000 == SKILL ? m.skills.get(under % 1000) : p; boolean no = m.refused && look != null && look == p; say(look == null ? m.say(Word.ASK) : no ? m.say(Word.REFUSED) : look.text(), 240, textY(), 9, look == null ? GREY : no ? 0xFF8A6A : WHITE, 0, 1, 300);
        if (p != null) { float hot = under == TAKE * 1000 ? 1 : 0; if (hot > 0) k.pic(LIGHT, true, 240 - 60, k.bottom - 36, 120, 37, 0, 0, 128, 128, 0xFFB450, .5f); plate(240, k.bottom - 17.5f, 76, 17, 1); say(m.say(Word.TAKE), 240, k.bottom - 17.5f, 12, mix(GOLD, 0xFFF6DC, hot), 0, 1, 66); }
        float x = k.left + 15; int step = Math.max(0, Math.min(4, m.step)); String name = m.say(HallModel.STEP[step]);
        say(m.say(Word.DIFFICULTY), x, k.bottom - 28.5f, 9, GREY, -1, 1, 130); say(name, x, k.bottom - 16.5f, 12, STEP[step], -1, 1, 90); x += Math.min(90, k.width(name, 12)) + 8;
        for (int i = 0; i < 5; i++) for (int e = 1; e >= 0; e--) { float r = (e + 3) * P; for (int j = -3 - e; j <= 3 + e; j++) { float half = (3 + e - Math.abs(j) + .5f) * P; rect(x + i * 8.25f - half + 3, k.bottom - 16.5f + (j - .5f) * P, 2 * half, P, e == 1 ? 0x0A0A10 : i <= step ? STEP[step] : 0x343846, 1); } }
        say(m.picks > 1 ? m.say(Word.MORE, m.picks) : m.say(Word.CHOOSE), k.right - 15, k.bottom - 28.5f, 9, WHITE, 1, 1, 130); say(m.say(Word.LATER), k.right - 15, k.bottom - 16.5f, 9, GREY, 1, 1, 130);
        k.alpha = was; if (given >= 0 && p != null) { float a = smooth((gift - .7f) * 3) * (1 - smooth((gift - 1.6f) / .3f)); say(m.say(Word.YOURS, p.name()), 240, k.bottom - 24, 14, GOLD, 0, a, 300); }
    }
    /** A long name in two lines, cut at the space nearest to its middle. */
    private String[] two(String s, float room) {
        if (m.skills.size() < 4 || k.width(s, 9) <= room || s.indexOf(' ') < 0) return new String[]{s};
        int best = -1; for (int i = 0; i < s.length(); i++) if (s.charAt(i) == ' ' && (best < 0 || Math.abs(i - s.length() / 2) < Math.abs(best - s.length() / 2))) best = i;
        return new String[]{s.substring(0, best), s.substring(best + 1)};
    }
}
