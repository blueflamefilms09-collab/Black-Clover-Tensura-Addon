package com.newuniverse.nusmp.client.nameless.hall;

import com.newuniverse.nusmp.client.gacha.menu.GachaCanvas;
import com.newuniverse.nusmp.client.nameless.hall.HallModel.Skill;
import com.newuniverse.nusmp.client.nameless.hall.HallModel.Word;
import com.newuniverse.nusmp.client.ui.art.ArtInk;

import static com.newuniverse.nusmp.client.ui.art.ArtInk.*;

/** The Veldanava hall: a still picture of the throne hall, in it the living dragon and one stand per skill ({@link HallScene}), over it the words. His head follows the pointer; when the pointer rests he looks at the chosen skill. Pure numbers, no game class. */
final class HallPages {
    static final int NOTHING = 0, SKILL = 1, TAKE = 2, MUSIC = 3, SOUNDS = 4;
    /** Seconds the skill takes to come down to the player. */
    static final double GIFT = 1.9;
    private static final Sheet LIGHT = new Sheet("veldanava_menu/light", 264, 128), HALL = new Sheet("veldanava_menu/hall", 512, 288), FRONT = new Sheet("veldanava_menu/front", 512, 288), DESK = new Sheet("veldanava_menu/desk", 132, 110);
    private static final int[] ORB = {0, 0, 128, 128}, SPARK = {128, 0, 128, 128};
    private static final int WHITE = 0xE8ECF6, GOLD = 0xFFD67A, GREY = 0xA0A8BE, SKY = 0x96CDFF;
    private static final int[] STEP = {0xD6DEEC, 0x78C8FF, 0xBE82FF, 0xFF7846, 0xFF3838};
    private static final float P = .75f;                                  // one pixel of the letters and plates
    /** The burning candles of the picture, in the hall's own space. */
    private static final double[][] CANDLE = {{3.9, -2.9, 1.2}, {6.6, -5.6, .7}, {7.9, -1.6, .8}};

    final ArtInk k;
    final HallModel m;
    final HallScene scene;
    final HallLife life = new HallLife();
    private final GachaCanvas c;
    double mx = -1, my = -1, moved = -99;  // the pointer, and when it last moved
    double given = -1;                    // when the server said yes, -1 = still choosing
    boolean calm;                         // no flash (the game's own "hide lightning flashes")
    private final float[] warm = new float[8], at = new float[3];
    private double last = -1, opened = Double.NaN, standsAt, rising = 9, lx = -1, ly = -1;
    private Object shown;                 // the skills whose stands have risen

    HallPages(GachaCanvas c, HallModel m) { this.c = c; this.m = m; scene = new HallScene(c); k = new ArtInk(c, new Letters(new Sheet("veldanava_menu/letters", HallAtlas.LW, HallAtlas.LH), HallAtlas.SIZE, HallAtlas.CAP, HallAtlas.SPACE, HallAtlas.FONT)); }

    static double standX(int i, int n) { return (i - (n - 1) / 2.0) * (n <= 2 ? 5.2 : n == 3 ? 4.35 : n == 4 ? 3.1 : 2.75); }
    /** While the hall wakes up nothing can be chosen; a click or a key ends it. */
    boolean waking(double t) { return opened != opened || t - opened < HallLife.BOOT; }
    void wake(double t) { opened = Math.min(opened != opened ? t : opened, t - HallLife.BOOT - .01); standsAt = t - 9; }
    boolean done(double t) { return given >= 0 && t - given >= GIFT; }

    // ---------------------------------------------------------------- places
    private float textY() { return k.bottom - 34; }
    private float plateY() { return Math.min(135 + 80 * scene.zoom, textY() - 20); }
    private float plateW() { return m.skills.size() > 3 ? 66 * Math.min(1.15f, scene.zoom) : 78; }
    private boolean in(double x, double y, double w, double h) { return mx >= x && my >= y && mx < x + w && my < y + h; }
    /** What lies under the pointer: kind * 1000 + number. */
    int hit() {
        for (int i = 0; i < 2; i++) if (in(k.right - 40 + 18 * i, k.top + 6, 16, 16)) return (MUSIC + i) * 1000;
        if (given >= 0 || waking(last)) return NOTHING;
        if (m.open() != null && in(240 - 38, k.bottom - 26, 76, 17)) return TAKE * 1000;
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
        if (opened != opened) opened = t; if (shown != m.skills) { standsAt = shown == null ? Math.min(t, opened) + (t - opened < HallLife.BOOT ? 2.35 : -9) : t; shown = m.skills; }
        if ((mx != lx || my != ly) && last >= 0) moved = t; lx = mx; ly = my; float dt = last < 0 ? 9 : (float) Math.min(.1, t - last); last = t;
        int n = m.skills.size(), under = hit(); float gift = given < 0 ? 0 : (float) (t - given); double since = t - opened;
        life.guest = m.guest() != null; life.step(since, given >= 0); if (rising < .05 && t - standsAt >= .05 && t - standsAt < 1) life.cue.accept("stand"); rising = t - standsAt; int room = mix(0x000000, 0xFFFFFF, life.room);
        scene.zoom = Math.max(1, Math.max((k.right - k.left) / 512, (k.bottom - k.top) / 288)); float z = scene.zoom;
        rect(k.left, k.top, k.right - k.left, k.bottom - k.top, 0x04050A, 1); k.pic(HALL, false, 240 - 256 * z, 135 - 144 * z, 512 * z, 288 * z, 0, 0, 512, 288, room, 1); sky(t);
        String guest = m.guest(); if (guest == null) { scene.wings(life, life.room); front(0, 0, 512, 288, room); fog(t); }
        // where he looks: the pointer; when it rests for a while, the chosen skill; else the player
        double tx = 240, ty = 150;
        if (given >= 0) { tx = gift < .9 ? plateX(Math.max(0, m.pick), Math.max(1, n)) : 240; ty = gift < .9 ? 170 : 250; } else if (t - moved < 3.5 && mx >= k.left) { tx = mx; ty = my; } else if (m.chosen() != null) { tx = plateX(m.pick, n); ty = 175; }
        float nod = given < 0 ? 0 : gift < .5 ? smooth(gift * 2) * .4f : gift < 1.3 ? .4f + .6f * smooth((gift - .5f) * 1.6f) : 1 - smooth((gift - 1.3f) * 1.7f);
        scene.look(t, tx, ty, nod, dt > 5); double b = t % 5.3; boolean blink = life.shut || since > HallLife.BOOT && (b > 5.12 || t % 13.7 > 13.55);
        if (guest != null) { scene.begin(); scene.guest(guest, t, blink, life); scene.endGuest(); front(0, 0, 512, 118, room); front(0, 118, 190, 110, room); front(322, 118, 190, 110, room); front(0, 228, 512, 60, room); k.pic(DESK, false, 240 - 66 * z, 135 - 26 * z, 132 * z, 110 * z, 0, 0, 132, 110, room, 1); fog(t); }
        candles(t, since);
        for (int i = 0; i < n; i++) { scene.project(standX(i, n), HallScene.SY, 0, at); k.pic(LIGHT, false, at[0] - 40 * z, at[1] - 9 * z, 80 * z, 18 * z, 0, 0, 128, 128, 0x000000, .95f * HallLife.stand(t - standsAt, i)); }
        scene.begin(); if (guest != null) { scene.guestArms(guest, t, life, nod); scene.endGuest(); } else { scene.dragon(t, blink, life); if (life.gust) scene.dust(); scene.smoke(t, life); }
        for (int i = 0; i < n; i++) {
            float want = i == m.pick ? 1 : under == SKILL * 1000 + i ? .45f : 0; warm[i & 7] += (want - warm[i & 7]) * (1 - (float) Math.exp(-dt * 9)); float w = warm[i & 7];
            float up = HallLife.stand(t - standsAt, i); if (up > .01f) scene.stand(standX(i, n), m.skills.get(i).great(), lift(i, t), 4.4 * (1 - up), mix(0xAEB6C8, 0xFFF4DE, w));
        }
        scene.end();
        if (!blink && guest == null) for (int s = -1; s <= 1; s += 2) if (scene.eye(s, at)) orb(at[0], at[1], (7 + 5 * nod + 9 * (1 - life.room)) * z, 0xFFA030, life.eyes * (.30f + .06f * sin(t * 2.3) + .5f * nod + .6f * (1 - life.room)));
        smoke();
        for (int i = 0; i < n; i++) icon(i, n, t, gift);
        motes(t); k.alpha = life.words; shade(); words(t, under, gift); k.alpha = smooth((float) ((since - .4) / .6)); button(0, NOTE, m.music, under == MUSIC * 1000); button(1, SPEAKER, m.sounds, under == SOUNDS * 1000);
        k.alpha = 1;
    }
    /** A piece of the hall's front half, in the picture's own units. */
    private void front(int x, int y, int w, int h, int room) { float z = scene.zoom; k.pic(FRONT, false, 240 + (x - 256) * z, 135 + (y - 144) * z, w * z, h * z, x, y, w, h, room, 1); }
    /** What the stand carries: an icon, or the real item (which cannot fade, so it shrinks). */
    private void show(Skill s, float x, float y, float size, int tint, float a) { if (s.item() == null) k.icon(s.icon(), x, y, size, tint, a); else if (a > .02f) c.item(s.item(), x, y, size * Math.min(1, .35f + .65f * a)); }
    private float lift(int i, double t) { float w = warm[i & 7]; return .13f * w + .035f * w * sin(t * 2.2); }

    /** Behind his wings: stars that twinkle, thin clouds before the moon, now and then a falling star. */
    private void sky(double t) {
        float z = scene.zoom, on = life.room;
        for (int i = 0; i < 26; i++) { float x = 240 + (HUSH[i * 2] - .5f) * 196 * z, y = 135 + (HUSH[i * 2 + 1] * 118 - 126) * z, a = sin(t * (1.1 + HUSH[i * 2 + 1]) + i * 2.4); spark(x, y, (1.8f + 1.9f * HUSH[(i * 7 + 3) % 52]) * z, 0xBFD6FF, on * Math.max(0, a) * .8f); }
        for (int i = 0; i < 3; i++) { float x = frac((float) (t * .006 + i * .37)); k.pic(LIGHT, false, 240 + (x * 300 - 215) * z, 135 + (i * 24 - 104) * z, 120 * z, 26 * z, 0, 0, 128, 128, 0x1A2546, .34f * on * sin(x * Math.PI)); }
        double f = t % 9.3; if (f < .7) { int j = (int) (t / 9.3) % 5; float q = (float) (f / .7), x = 240 + (HUSH[j * 3] * 90 - 20 + 70 * q) * z, y = 135 + (-124 + 14 * j % 30 + 26 * q) * z; k.turned(LIGHT, ORB, x, y, 26 * z * sin(q * Math.PI), 1.5f * z, .36, 0xDCE8FF, on * sin(q * Math.PI)); spark(x + 22 * z * sin(q * Math.PI), y + 8 * z * sin(q * Math.PI), 4 * z, 0xFFFFFF, on * sin(q * Math.PI)); }
    }
    private static final float[] HUSH = new float[52];
    static { var r = new java.util.Random(12); for (int i = 0; i < HUSH.length; i++) HUSH[i] = r.nextFloat(); }
    /** Slow mist along the floor. */
    private void fog(double t) { float z = scene.zoom; for (int i = 0; i < 5; i++) { float x = frac((float) (t * (.010 + .003 * i) + i * .23)); k.pic(LIGHT, true, 240 + (x * 560 - 380) * z, 135 + (42 + 13 * (i % 3)) * z, 200 * z, 44 * z, 0, 0, 128, 128, 0x5C78B4, .16f * life.room * sin(x * Math.PI)); } }
    private void smoke() {
        for (float[] p : scene.puffs) if (p[6] < p[7]) { float q = p[6] / p[7]; scene.project(p[0], p[1], p[2], at); float r = (float) (p[8] * (1 + 2.2 * q) * 240 / .72 / at[2] * scene.zoom), a = (1 - q) * Math.min(1, q * 8) * life.room; k.pic(LIGHT, false, at[0] - r, at[1] - r, 2 * r, 2 * r, 0, 0, 128, 128, 0x7F8CAC, .34f * a); float b = Math.max(P, Math.round(r * .34f / P) * P), d = r * .45f, u = p[8] * 40;
            for (int i = 0; i < 3; i++) rect(at[0] + d * cos(u + i * 2.1) - b / 2, at[1] + d * sin(u + i * 2.1) - b / 2, b, b, i == 0 ? 0xC4CEE4 : 0x97A4C4, .42f * a); }
    }

    private void candles(double t, double since) {
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < CANDLE.length; i++) {
            double[] q = CANDLE[i]; float f = .75f + .13f * sin(t * 7.3 + i * 2 + s) + .12f * sin(t * 12.1 + i * 5 + s * 2); scene.project(s * q[0], q[1], q[2], at); float lit = HallLife.candle(since, 2 - i), pop = 1 + 1.2f * sin(Math.PI * clamp((float) (since - .85 - .24 * (2 - i)) * 2.5f)); f *= lit * pop; orb(at[0], at[1], 17 * scene.zoom, 0xFF9A3C, .34f * f); orb(at[0], at[1], 4 * scene.zoom, 0xFFE0A0, .5f * f);
            if (lit > .9f) { float e = frac((float) (t * .31 + i * .4 + s * .17)); spark(at[0] + 5 * sin(e * 6 + i) * scene.zoom, at[1] - 26 * e * scene.zoom, 1.7f, 0xFFB45A, .7f * sin(e * Math.PI)); }
        }
    }
    private void icon(int i, int n, double t, float gift) {
        Skill s = m.skills.get(i); float up = HallLife.stand(t - standsAt, i); if (up <= .01f) return; double x = standX(i, n), y = 3.02 + lift(i, t) - 4.4 * (1 - up); float w = warm[i & 7]; boolean mine = given >= 0 && i == m.pick;
        scene.project(x, HallScene.SY - .3, y, at); float cx = at[0], cy = at[1], r = (float) (.6 * 240 / .72 / at[2] * scene.zoom);
        boolean shut = s.why() != null && s.why() != Word.WHY_HERE;
        if (!mine) { show(s, cx, cy, 2 * r, mix(0xB4BACA, 0xFFFFFF, Math.max(w, s.great() ? .5f : 0)), (given >= 0 ? 1 - .5f * smooth(gift * 2) : 1) * up); if (shut) lock(cx, cy, r * up); }
        int hot = s.great() ? 0x6EB4FF : 0xFFB450; orb(cx, cy, r * 2.5f, hot, .42f * w); orb(cx, cy + r * 3.1f, r * 2.2f, hot, .30f * w);
        if (w > .3f && given < 0) for (int j = 0; j < 5; j++) { float q = frac(t * .4 + j * .2 + i * .37); spark(cx + (frac(j * .618) - .5f) * r * 2.8f, cy + r * 1.4f - q * r * 3.2f, 2.4f, hot, w * sin(q * Math.PI)); }
        if (!mine) return;                                                 // the gift: the picture leaves its frame and comes to the player
        float q = smooth((gift - .25f) / 1.1f), big = r * (1 + 1.1f * q), X = cx + (240 - cx) * q, Y = cy + (k.bottom - 74 - cy) * q - 34 * sin(q * Math.PI), out = 1 - smooth((gift - 1.45f) / .4f);
        orb(X, Y, big * 2.6f, hot, .75f * out); if (!calm) { float f = smooth(gift * 5) * (1 - smooth((gift - .2f) * 2)); orb(cx, cy, 70, 0xFFE8B0, .8f * f); }
        show(s, X, Y, 2 * big, 0xFFFFFF, out); for (int j = 0; j < 14; j++) { float a = j * TAU / 14 + (float) t * .7f, d = big * (1.2f + .9f * frac(gift * .9 + j * .27)); spark(X + cos(a) * d, Y + sin(a) * d, 3.2f, j % 2 == 0 ? hot : 0xFFFFFF, out * smooth(gift * 2)); }
    }
    private static final int[] LOCK = {0b0011100, 0b0100010, 0b0100010, 0b1111111, 0b1110111, 0b1110111, 0b1111111};
    /** A closed difficulty: the picture lies in shadow behind a padlock. */
    private void lock(float x, float y, float r) {
        rect(x - r, y - r, 2 * r, 2 * r, 0x0A0B12, .62f); float d = r / 6;
        for (int s = 1; s >= 0; s--) for (int j = 0; j < 7; j++) for (int q = 0; q < 7; q++) if ((LOCK[j] >> 6 - q & 1) != 0) rect(x + (q - 3.5f) * d, y + (j - 3.5f + s * .7f) * d, d, d, s == 1 ? 0x0A0A10 : j < 3 ? 0xAEB6C8 : 0xE9BA5C, 1);
    }
    private static final float[] DUST = new float[30 * 4];
    static { var r = new java.util.Random(5); for (int i = 0; i < DUST.length; i++) DUST[i] = r.nextFloat(); }
    private void motes(double t) {
        float w = k.right - k.left, h = k.bottom - k.top;
        for (int i = 0; i < 30; i++) { float z = frac(DUST[i * 4 + 2] + t * (.012 + .02 * DUST[i * 4 + 1])); spark(k.left + DUST[i * 4] * w + 9 * sin(t * .3 + i), k.bottom - z * h, 1 + 1.6f * DUST[i * 4 + 3], i % 3 == 0 ? 0xFFC878 : 0x9FC0FF, .5f * sin(z * Math.PI) * (.6f + .4f * sin(t * 1.7 + i * 2))); }
    }
    private static final int[] NOTE = {0b0011111, 0b0010001, 0b0010001, 0b0010001, 0b0110011, 0b1110111, 0b0100010}, SPEAKER = {0b0001000, 0b0011000, 0b1111000, 0b1111000, 0b1111000, 0b0011000, 0b0001000};
    /** The two buttons at the top right: off, quiet, on. The lights under the picture show which. */
    private void button(int i, int[] pic, int level, boolean hot) {
        float x = k.right - 40 + 18 * i, y = k.top + 6; int ink = level == 0 ? 0x5C647A : hot ? GOLD : WHITE; plate(x + 8, y + 8, 16, 16, hot ? 1 : 0);
        for (int r = 0; r < 7; r++) for (int q = 0; q < 7; q++) if ((pic[r] >> 6 - q & 1) != 0) rect(x + 5.4f + q * P, y + 4 + r * P, P, P, ink, 1);
        for (int j = 0; j < 2; j++) rect(x + 5.8f + 2.6f * j, y + 11.4f, 1.8f, P, j < level ? GOLD : 0x3A4050, 1);
    }
    private final float[] xs = new float[4], ys = new float[4];
    private void shade() {
        xs[0] = xs[1] = k.left; xs[2] = xs[3] = k.right; ys[0] = ys[3] = k.bottom - 62; ys[1] = ys[2] = k.bottom; int lo = Math.round(178 * k.alpha) << 24 | 0x06070C;
        c.quad(LIGHT.tex(), false, xs, ys, 258f / 264, 2f / 128, 262f / 264, 6f / 128, 0x06070C, lo, lo, 0x06070C);
    }

    private void words(double t, int under, float gift) {
        int n = m.skills.size(); float w = plateW(), y = plateY(), off = given >= 0 ? 1 - smooth(gift * 3) : 1, was = k.alpha; k.alpha = was * off;
        for (int i = 0; i < n; i++) {
            k.alpha = was * off * HallLife.stand(t - standsAt, i); Skill s = m.skills.get(i); float x = plateX(i, n), on = warm[i & 7]; int ink = mix(s.great() ? SKY : WHITE, GOLD, i == m.pick ? 1 : 0); String[] q = two(s.name(), w - 9); float h = n > 3 ? 21 : 13.5f;
            plate(x, y, w, h, on); if (q.length == 1) say(q[0], x, y, 9, ink, 0, 1, w - 8); else { say(q[0], x, y - 4, 9, ink, 0, 1, w - 8); say(q[1], x, y + 4.2f, 9, ink, 0, 1, w - 8); }
            if (s.great()) { float gy = 135 - 2 * scene.zoom; k.pic(LIGHT, false, x - 48, gy - 11, 96, 22, 0, 0, 128, 128, 0x05070E, .85f); say(m.say(Word.GREAT), x, gy, 10, mix(0xBFE2FF, 0xFFFFFF, .5f + .5f * sin(t * 2.4)), 0, 1, 90); }
        }
        k.alpha = was * off; Skill p = m.chosen(), look = under / 1000 == SKILL ? m.skills.get(under % 1000) : p; boolean no = m.refused && look != null && look == p; String about = look == null ? m.say(m.ask()) : no ? m.say(m.no()) : look.text(); int ink = look == null ? GREY : no ? 0xFF8A6A : WHITE;
        String[] lines = m.kind == HallModel.SKILLS || k.width(about, 9) <= 240 ? new String[]{about} : half(about); if (look != null && look.why() != null) lines = new String[]{look.text(), m.say(look.why())}; for (int i = 0; i < lines.length; i++) say(lines[i], 240, textY() + (lines.length == 1 ? 0 : i == 0 ? -4.4f : 4.4f), 9, i == 1 && look != null && look.why() != null ? look.why() == Word.WHY_HERE ? GOLD : 0xFF8A6A : ink, 0, 1, m.kind == HallModel.SKILLS ? 300 : 250);
        if (m.open() != null) { float hot = under == TAKE * 1000 ? 1 : 0; if (hot > 0) k.pic(LIGHT, true, 240 - 60, k.bottom - 36, 120, 37, 0, 0, 128, 128, 0xFFB450, .5f); plate(240, k.bottom - 17.5f, 76, 17, 1); say(m.say(m.taking()), 240, k.bottom - 17.5f, 12, mix(GOLD, 0xFFF6DC, hot), 0, 1, 66); }
        float x = k.left + 15; if (m.kind != HallModel.SKILLS) { if (look != null && look.side() != null) { say(m.corner(look), x, k.bottom - 28.5f, 9, GREY, -1, 1, 130); say(look.side(), x, k.bottom - 16.5f, 12, m.kind == HallModel.GRIMOIRES ? GOLD : m.kind == HallModel.PATHS && look.index() > 0 ? 0xFF8A6A : SKY, -1, 1, 130); } } else difficulty(x);
        say(m.picks > 1 ? m.say(Word.MORE, m.picks) : m.say(m.choose()), k.right - 15, k.bottom - 28.5f, 9, WHITE, 1, 1, 130); say(m.say(m.later()), k.right - 15, k.bottom - 16.5f, 9, GREY, 1, 1, 130);
        k.alpha = was; if (given >= 0 && p != null) { float a = smooth((gift - .7f) * 3) * (1 - smooth((gift - 1.6f) / .3f)); say(m.say(m.yours(), p.name()), 240, k.bottom - 24, 14, GOLD, 0, a, 300); }
    }
    private void difficulty(float x) {
        int step = Math.max(0, Math.min(4, m.step)); String name = m.say(HallModel.STEP[step]);
        say(m.say(Word.DIFFICULTY), x, k.bottom - 28.5f, 9, GREY, -1, 1, 130); say(name, x, k.bottom - 16.5f, 12, STEP[step], -1, 1, 90); x += Math.min(90, k.width(name, 12)) + 8;
        for (int i = 0; i < 5; i++) for (int e = 1; e >= 0; e--) { float r = (e + 3) * P; for (int j = -3 - e; j <= 3 + e; j++) { float half = (3 + e - Math.abs(j) + .5f) * P; rect(x + i * 8.25f - half + 3, k.bottom - 16.5f + (j - .5f) * P, 2 * half, P, e == 1 ? 0x0A0A10 : i <= step ? STEP[step] : 0x343846, 1); } }
    }
    private static String[] half(String s) {
        int best = -1; for (int i = 0; i < s.length(); i++) if (s.charAt(i) == ' ' && (best < 0 || Math.abs(i - s.length() / 2) < Math.abs(best - s.length() / 2))) best = i;
        return best < 0 ? new String[]{s} : new String[]{s.substring(0, best), s.substring(best + 1)};
    }
    /** A long name in two lines, cut at the space nearest to its middle. */
    private String[] two(String s, float room) {
        return m.skills.size() < 4 || k.width(s, 9) <= room ? new String[]{s} : half(s);
    }
}
