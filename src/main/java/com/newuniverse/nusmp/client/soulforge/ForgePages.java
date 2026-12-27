package com.newuniverse.nusmp.client.soulforge;

import com.newuniverse.nusmp.client.gacha.menu.GachaCanvas;
import com.newuniverse.nusmp.client.soulforge.ForgeModel.Row;
import com.newuniverse.nusmp.client.soulforge.ForgeModel.Word;
import com.newuniverse.nusmp.client.ui.art.ArtInk;

import java.util.List;

import static com.newuniverse.nusmp.client.ui.art.ArtInk.*;

/** The Soul Forge screen (look: tools/soulforge_ui). A cold forge is one picture; every light on it is its own, so light can run through the channels and turn from violet to gold. Pure numbers, no game class. Cost: about 700 quads per frame. */
final class ForgePages {
    static final int ROW = 1, GIVE = 2, FORGE = 3, NOTHING = 0;
    private static final float CX = 302, CY = 98, LX = 204, RX = 400, STEP = 43;
    private static final int VIOLET = 0xB973FF, GOLD = 0xFFC96A, CYAN = 0x72DCFF, INK = 0xECE2FF, DIM = 0xA594C8, SUN = 0xFFE2A0, GREEN = 0x96EBAA, RED = 0xFF7878, AMBER = 0xFFC46E, SHADE = 0x4A4066, NIGHT = 0x2E2648;
    private static final float[] SOCKET = {208, 302, 396};
    private static final float[][] PATH = {{208, 184, 208, 170, 278, 146, 290, 121}, {302, 184, 302, 118}, {396, 184, 396, 170, 326, 146, 314, 121}, {224, 98, 280, 98}, {324, 98, 368, 98}};
    private static final int[][][] GLOW = {{ForgeAtlas.UP0_H, ForgeAtlas.UP0_H_AT, ForgeAtlas.UP0_C, ForgeAtlas.UP0_C_AT}, {ForgeAtlas.UP1_H, ForgeAtlas.UP1_H_AT, ForgeAtlas.UP1_C, ForgeAtlas.UP1_C_AT}, {ForgeAtlas.UP2_H, ForgeAtlas.UP2_H_AT, ForgeAtlas.UP2_C, ForgeAtlas.UP2_C_AT},
            {ForgeAtlas.RUN0_H, ForgeAtlas.RUN0_H_AT, ForgeAtlas.RUN0_C, ForgeAtlas.RUN0_C_AT}, {ForgeAtlas.RUN1_H, ForgeAtlas.RUN1_H_AT, ForgeAtlas.RUN1_C, ForgeAtlas.RUN1_C_AT}};
    private static final Sheet LIGHT = new Sheet("soulforge_menu/light", ForgeAtlas.W, ForgeAtlas.H), BASE = new Sheet("soulforge_menu/base", ForgeAtlas.BW, ForgeAtlas.BH), WALL = new Sheet("soulforge_menu/wall", 1, 1);
    /** The strike of the hammer, seconds after the server said yes. */
    static final double STRIKE = 1.1;

    final ArtInk k;
    final ForgeModel m;
    double mx = -1, my = -1;             // the mouse, in menu units
    double born = -1;                    // when the forging began, -1 = no forging
    boolean calm;                        // no flash (the game's own "hide lightning flashes")
    Object tipItem; List<String> tip = List.of();
    private final float[] on = new float[5];     // how far the light has run: the three lines up, into the core, out of the core
    private double last = -1, opened = -1;

    ForgePages(GachaCanvas c, ForgeModel m) { this.m = m; k = new ArtInk(c, new Letters(new Sheet("soulforge_menu/letters", ForgeAtlas.LW, ForgeAtlas.LH), ForgeAtlas.SIZE, ForgeAtlas.CAP, ForgeAtlas.SPACE, ForgeAtlas.FONT)); }

    /** Another skill was chosen: the light runs again from the start. */
    void relight() { java.util.Arrays.fill(on, 0); }
    /** Everything as it is after a while (test pictures). */
    void settle() { java.util.Arrays.fill(on, 1); last = -1; }
    boolean struck(double t) { return born >= 0 && t - born >= STRIKE; }

    // ---------------------------------------------------------------- the mouse
    private boolean in(double x, double y, double w, double h) { return mx >= x && my >= y && mx < x + w && my < y + h; }
    /** What lies under the mouse: kind * 1000 + number. */
    int hit(double t) {
        if (born >= 0) return struck(t) && anvil() ? FORGE * 1000 : NOTHING;
        for (int i = 0; i < ForgeModel.SHOWN && i + m.scroll < m.rows.size(); i++) if (in(18, 31 + i * STEP, 102, 38)) return ROW * 1000 + i + m.scroll;
        if (m.row() != null && m.canGive() && in(295, 201.5, 54, 11)) return GIVE * 1000;
        return m.ready(m.row()) && anvil() ? FORGE * 1000 : NOTHING;
    }
    private boolean anvil() { return in(190, 228, 194, 19) || in(246, 247, 112, 20); }

    // ---------------------------------------------------------------- lights
    private void glow(int[] h, int[] ha, int[] c, int[] ca, int rgb, float a, float dy) {
        part(h, ha, rgb, a, dy, 1e6f, -1e6f); if (c != null) part(c, ca, 0xFFFFFF, a, dy, 1e6f, -1e6f);
    }
    private void part(int[] r, int[] at, int rgb, float a, float dy, float x1, float y0) {      // nothing right of x1 or above y0
        float w = Math.min(at[2], x1 - at[0]), cut = Math.max(0, y0 - at[1]); if (w <= 0 || cut >= at[3]) return;
        k.pic(LIGHT, true, at[0], at[1] + cut + dy, w, at[3] - cut, r[0], r[1] + r[3] * cut / at[3], r[2] * w / at[2], r[3] * (1 - cut / at[3]), rgb, a);
    }
    private void glow(int[] h, int[] ha, int[] c, int[] ca, int rgb, float a) { glow(h, ha, c, ca, rgb, a, 0f); }
    private void orb(float x, float y, float r, int rgb, float a) { k.light(LIGHT, ForgeAtlas.ORB, x, y, 2 * r, 2 * r, rgb, a); }
    private void spark(float x, float y, float r, int rgb, float a) { k.light(LIGHT, ForgeAtlas.SPARK, x, y, 2 * r, 2 * r, rgb, a); }
    /** The point at {@code q} (0 to 1) of a channel. */
    static float[] along(int line, float q) {
        float[] p = PATH[line]; float all = 0; for (int i = 0; i + 3 < p.length; i += 2) all += (float) Math.hypot(p[i + 2] - p[i], p[i + 3] - p[i + 1]);
        float d = clamp(q) * all;
        for (int i = 0; ; i += 2) { float l = (float) Math.hypot(p[i + 2] - p[i], p[i + 3] - p[i + 1]); if (d <= l || i + 5 >= p.length) return new float[]{p[i] + (p[i + 2] - p[i]) * Math.min(1, d / l), p[i + 1] + (p[i + 3] - p[i + 1]) * Math.min(1, d / l)}; d -= l; }
    }
    private void channel(int i, int hot, float a, double t) {
        float q = on[i]; if (q <= 0) return;
        int[][] g = GLOW[i]; float[] p = along(i, q);
        part(g[0], g[1], hot, a * q * (.88f + .12f * sin(t * 3 + i * 1.7)), 0, 1e6f, -1e6f); part(g[2], g[3], 0xFFFFFF, a, 0, i > 2 && q < 1 ? p[0] : 1e6f, i < 3 && q < 1 ? p[1] : -1e6f);
        if (q < 1) { orb(p[0], p[1], 9, hot, 1); spark(p[0], p[1], 7, 0xFFFFFF, 1); return; }
        for (int j = 0; j < 2; j++) { float z = frac(t * .32 + j * .5 + i * .23); float[] s = along(i, z); orb(s[0], s[1], 4.2f, mix(hot, 0xFFFFFF, .5f), .8f * sin(z * Math.PI)); }      // bright drops that run with it
    }
    private static final float[] DUST = new float[46 * 4];
    static { var r = new java.util.Random(8); for (int i = 0; i < DUST.length; i++) DUST[i] = r.nextFloat(); }
    private void embers(double t, int hot, int n, float x, float wide) {
        float h = k.bottom - k.top;
        for (int i = 0; i < n; i++) { float z = frac(DUST[i * 4 + 2] + t * (.03 + .05 * DUST[i * 4 + 1])); spark(x + (DUST[i * 4] - .5f) * wide + 6 * sin(t * .7 + i), k.bottom - z * h, 1.3f + 2.2f * DUST[i * 4 + 3], mix(hot, 0xFFFFFF, .3f), .9f * sin(z * Math.PI) * (.6f + .4f * sin(t * 4 + i * 2.1))); }
    }

    // ---------------------------------------------------------------- the screen
    void draw(double t) {
        if (opened < 0) opened = t;
        float dt = last < 0 ? 0 : (float) Math.min(.1, t - last); last = t;
        Row r = m.row(); boolean forging = born >= 0, struck = struck(t), ready = forging || m.ready(r); float after = struck ? (float) (t - born - STRIKE) : -1, gold = struck ? smooth(after * 2.2f) : 0, charge = forging && !struck ? smooth((float) ((t - born) / STRIKE)) : 0;
        int hot = mix(VIOLET, GOLD, gold); tip = List.of(); tipItem = null; int under = hit(t);
        boolean[] met = {r != null && m.mastered(r), r != null && m.soul(), r != null && m.paid(r)}; if (forging) met = new boolean[]{true, true, true};
        for (int i = 0; i < 5; i++) { boolean want = i < 3 ? met[i] : i == 3 ? r != null : ready && on[0] >= 1 && on[1] >= 1 && on[2] >= 1; on[i] = clamp(on[i] + (want ? dt * 1.7f : -dt * 4)); }
        float lit = on[4], breath = .5f + .5f * sin(t * 1.9);

        float q = Math.max(1, Math.max((k.right - k.left) / 640, (k.bottom - k.top) / 360)); k.pic(WALL, false, W / 2 - 320 * q, H / 2 - 180 * q, 640 * q, 360 * q, 0, 0, 1, 1, 0xFFFFFF, 1);
        k.pic(LIGHT, false, RX - 34, CY - 34, 68, 68, ForgeAtlas.WHITE[0] + 4, ForgeAtlas.WHITE[1] + 4, 8, 8, 0x0B0814, 1);
        if (r != null) k.icon(r.to(), RX, CY, 64, struck ? 0xFFFFFF : mix(NIGHT, 0xFFFFFF, lit), 1);
        k.pic(BASE, false, 0, 0, W, H, 0, 0, BASE.w(), BASE.w() * H / W, 0xFFFFFF, 1);

        embers(t, hot, 16 + Math.round(24 * lit), CX, 330);
        glow(ForgeAtlas.HEARTH_H, ForgeAtlas.HEARTH_H_AT, null, null, hot, (r == null ? .12f : .30f) + lit * (.28f + .12f * breath) + charge * .3f);
        glow(ForgeAtlas.CRYSTAL0_H, ForgeAtlas.CRYSTAL0_H_AT, ForgeAtlas.CRYSTAL0_C, ForgeAtlas.CRYSTAL0_C_AT, hot, .62f + .2f * sin(t * 1.3)); glow(ForgeAtlas.CRYSTAL1_H, ForgeAtlas.CRYSTAL1_H_AT, ForgeAtlas.CRYSTAL1_C, ForgeAtlas.CRYSTAL1_C_AT, hot, .62f + .2f * sin(t * 1.3 + 2));
        for (int i = 0; i < 5; i++) channel(i, hot, 1, t);
        for (int i = 0; i < 3; i++) glow(ForgeAtlas.SOCKET_H, ForgeAtlas.SOCKET_H_AT, ForgeAtlas.SOCKET_C, ForgeAtlas.SOCKET_C_AT, hot, met[i] ? .85f : 0, i);
        glow(ForgeAtlas.GEMS_H, ForgeAtlas.GEMS_H_AT, ForgeAtlas.GEMS_C, ForgeAtlas.GEMS_C_AT, hot, lit * (.8f + .2f * breath));
        core(t, hot, r == null ? .35f : .55f + .45f * lit + charge, lit);
        boolean press = under == FORGE * 1000; if (ready) glow(ForgeAtlas.ANVIL_H, ForgeAtlas.ANVIL_H_AT, ForgeAtlas.ANVIL_C, ForgeAtlas.ANVIL_C_AT, hot, lit * (press ? 1 : .72f + .12f * breath) * (forging && !struck ? .5f : 1));

        list(t, hot, under, struck);
        if (r != null) { k.icon(r.from(), LX, CY, 40, struck ? mix(0xFFFFFF, SHADE, gold) : 0xFFFFFF, 1); names(r, struck); sockets(r, met, forging, struck, under); }
        String say = struck ? m.say(Word.SAY_CHANGED) : m.headline(); k.text(say, CX, 53, 6.4f, struck ? SUN : ready ? 0xC4B2FF : AMBER, 0, forging && !struck ? 0 : 1, 112);
        k.text(m.say(Word.TITLE), CX, 21.8f, 12, SUN, 0, 1, 260); k.text(m.say(Word.LIST), 69, 23, 7.2f, SUN, 0, 1, 94);
        String button = m.say(struck ? Word.DONE : ready ? Word.FORGE : Word.NOT_YET); k.text(button, 308, 241.5f, ready ? 9.5f : 8, ready ? press ? 0xFFFFFF : 0xFFF0D6 : 0x786C92, 0, forging && !struck ? .4f : 1, 140);
        if (forging) forging(t, charge, after, hot);
        if (r == null && in(150, 40, 304, 124)) tip = List.of(m.say(Word.TIP_NONE)); else if (r != null && r.special() && in(170, 44, 264, 14)) tip = List.of(m.say(Word.TIP_AVATARS));
        float dark = 1 - clamp((float) (t - opened) * 4); if (dark > 0) k.pic(LIGHT, false, k.left, k.top, k.right - k.left, k.bottom - k.top, ForgeAtlas.WHITE[0] + 4, ForgeAtlas.WHITE[1] + 4, 8, 8, 0x05030A, dark);
    }
    private void glow(int[] h, int[] ha, int[] c, int[] ca, int rgb, float a, int socket) {      // the baked socket is the first one
        float d = SOCKET[socket] - SOCKET[0]; if (a <= 0) return;
        k.pic(LIGHT, true, ha[0] + d, ha[1], ha[2], ha[3], h[0], h[1], h[2], h[3], rgb, a); k.pic(LIGHT, true, ca[0] + d, ca[1], ca[2], ca[3], c[0], c[1], c[2], c[3], 0xFFFFFF, a);
    }

    private void core(double t, int hot, float a, float lit) {
        orb(CX, CY, 30 + 3 * sin(t * 1.9), hot, .22f * a);
        k.light(LIGHT, ForgeAtlas.GLASS, CX, CY, 33, 33, hot, .5f + .4f * a); k.turned(LIGHT, ForgeAtlas.SWIRL0, CX, CY, 16.5f, 16.5f, t * .35, mix(hot, 0xFFFFFF, .2f), .5f * a); k.turned(LIGHT, ForgeAtlas.SWIRL1, CX, CY, 16.5f, 16.5f, -t * .5, hot, .5f * a);
        orb(CX, CY, 13, 0xFFFFFF, lit * .30f + Math.max(0, a - 1) * .8f); k.light(LIGHT, ForgeAtlas.SHINE, CX, CY, 33, 33, 0xFFFFFF, .9f);
        for (int i = 0; i < 16; i++) { double z = i * TAU / 16 + t * (.12 + .25 * lit); orb(CX + 23 * cos(z), CY + 23 * sin(z), i % 4 == 0 ? 3 : 2, mix(hot, 0xFFFFFF, .55f), .4f + .4f * a); }
    }

    private void list(double t, int hot, int under, boolean struck) {
        for (int i = 0; i < ForgeModel.SHOWN && i + m.scroll < m.rows.size(); i++) {
            Row r = m.rows.get(i + m.scroll); boolean pick = i + m.scroll == m.pick, full = m.mastered(r), done = pick && struck; float y = i * STEP, a = pick ? 1 : under == ROW * 1000 + i + m.scroll ? .4f : 0;
            if (a > 0) glow(ForgeAtlas.ROW_H, ForgeAtlas.ROW_H_AT, ForgeAtlas.ROW_C, ForgeAtlas.ROW_C_AT, hot, a, y);
            float end = 54 + 60 * r.mastery() / 100f; if (r.mastery() > 0) { int[] h = ForgeAtlas.BAR_H, at = ForgeAtlas.BAR_H_AT; float q = (end - 54) / 60; k.pic(LIGHT, true, 54 + (at[0] - 54) * q, at[1] + y, at[2] * q, at[3], h[0], h[1], h[2], h[3], full ? hot : CYAN, .8f * smooth(q * 2.5f)); part(ForgeAtlas.BAR_C, ForgeAtlas.BAR_C_AT, mix(full ? hot : CYAN, 0xFFFFFF, .7f), .9f, y, end, -1e6f); if (!full) orb(end, 60.2f + y, 3, CYAN, .8f); }
            k.icon(done ? r.to() : r.from(), 36, 50 + y, 24, full || pick ? 0xFFFFFF : 0x9A8CC0, 1);
            k.text(done ? r.toName() : r.fromName(), 54, 46 + y, 6.8f, pick || full ? INK : DIM, -1, 1, 62); k.text(done ? m.say(Word.CHANGED) : m.status(r), 54, 55 + y, 5.4f, done || m.ready(r) ? GREEN : full ? AMBER : DIM, -1, 1, 62);
        }
        int more = m.rows.size() - ForgeModel.SHOWN; if (more > 0) { float h = 215f * ForgeModel.SHOWN / m.rows.size(), y = 31 + (210 - h) * m.scroll / more; k.pic(LIGHT, false, 122.5f, y, 1.2f, h, ForgeAtlas.WHITE[0] + 4, ForgeAtlas.WHITE[1] + 4, 8, 8, mix(hot, 0xFFFFFF, .3f), .5f); }
    }
    private void names(Row r, boolean struck) {
        k.text(r.fromName(), LX, 148, 8, struck ? DIM : INK, 0, 1, 86); k.text(m.say(Word.UNIQUE), LX, 157, 5.6f, DIM, 0, 1, 80); k.text(r.toName(), RX, 154, 9.5f, SUN, 0, 1, 104); k.text(m.say(Word.ULTIMATE), RX, 162, 5.6f, DIM, 0, 1, 80);
    }
    private void sockets(Row r, boolean[] met, boolean forging, boolean struck, int under) {
        boolean gone = forging && !m.free;
        k.icon(r.from(), SOCKET[0] - 24, 196, 24, met[0] ? 0xFFFFFF : 0x8074A8, 1); if (!gone) { item(m.core, SOCKET[1], met[1]); item(r.offering(), SOCKET[2], met[2]); }
        socket(0, m.say(Word.MASTERY), Math.min(100, r.mastery()) + "%", met[0], m.say(met[0] ? Word.FULL : Word.TOO_LOW), DIM);
        String soul = m.free ? m.say(Word.FREE) : gone ? m.say(Word.USED) : Math.min(1, m.cores) + " / 1"; boolean give = !forging && m.canGive(), no = !forging && !met[1] && !give;
        socket(1, m.say(Word.SOUL), soul, met[1], give ? "" : no ? m.say(m.empty > 0 ? Word.WEAK : Word.NO_CORE) : m.say(Word.CORE), no ? AMBER : DIM);
        socket(2, r.offeringName(), m.free ? m.say(Word.FREE) : gone ? m.say(Word.USED) : Math.min(r.need(), r.have()) + " / " + r.need(), met[2], m.say(Word.OFFERING), DIM);
        if (give) {
            boolean hot = under == GIVE * 1000; k.pic(BASE, false, 294, 200.5f, 56, 13, ForgeAtlas.GIVE[0], ForgeAtlas.GIVE[1], ForgeAtlas.GIVE[2], ForgeAtlas.GIVE[3], 0xFFFFFF, 1); if (hot) orb(322, 207, 22, VIOLET, .7f);
            k.text(m.hearts > 0 ? m.say(Word.GIVE, m.hearts) : m.say(Word.GIVE_FREE), 322, 209, 5.8f, 0xFFF0FF, 0, 1, 47);
        }
        if (in(262, 180, 90, 34)) tip = m.empty > 0 || m.cores > 0 ? List.of(m.say(Word.TIP_SOUL), m.say(Word.TIP_SOUL_HOW, m.hearts)) : List.of(m.say(Word.TIP_SOUL), m.say(Word.TIP_CORE)); else if (in(358, 182, 28, 28) && !gone) tipItem = r.offering();
    }
    private void item(Object o, float x, boolean met) { k.c.item(o, x - 24, 196, 20); if (!met) k.pic(LIGHT, false, x - 37, 183, 26, 26, ForgeAtlas.WHITE[0] + 4, ForgeAtlas.WHITE[1] + 4, 8, 8, 0x0B0814, .55f); }
    private void socket(int i, String name, String much, boolean met, String sub, int col) { float x = SOCKET[i] - 6; k.text(name, x, 190, 6.2f, INK, -1, 1, 54); k.text(much, x, 199.5f, 7.2f, met ? GREEN : RED, -1, 1, 54); k.text(sub, x, 208, 5.4f, col, -1, 1, 54); }

    /** The forging: the light gathers in the core, the hammer falls, the Ultimate stands there in gold. */
    private void forging(double t, float charge, float after, int hot) {
        if (after < 0) {
            for (int i = 0; i < 24; i++) { float z = frac(DUST[i * 4] + (t - born) * 1.2), a = DUST[i * 4 + 1] * TAU, d = (1 - z) * (40 + 50 * DUST[i * 4 + 2]); spark(CX + cos(a) * d, CY + sin(a) * d, 2 + 2 * z, 0xE6D2FF, z * charge); }
            orb(CX, CY, 20 + 26 * charge, 0xFFFFFF, charge * .8f); return;
        }
        float in = smooth(after * 2.5f), stay = .55f + .45f * (float) Math.exp(-after * 1.2);
        glow(ForgeAtlas.BORN_H, ForgeAtlas.BORN_H_AT, null, null, GOLD, in * stay);
        for (int i = 0; i < 18; i++) {
            float wide = 5 + 9 * DUST[i * 4], len = (90 + 80 * DUST[i * 4 + 1]) * in; double a = i * TAU / 18 + DUST[i * 4 + 2] * .2 + t * .07; float x = RX + cos(a) * (40 + len / 2), y = CY + sin(a) * (40 + len / 2);
            k.turned(LIGHT, ForgeAtlas.RAY, x, y, wide, len / 2, a - Math.PI / 2, 0xFFE0A0, .30f * in * stay * (.7f + .3f * sin(t * 1.3 + i * 2)));
        }
        for (int i = 0; i < 40; i++) { float z = after * (.5f + DUST[i * 4 + 1]), a = DUST[i * 4] * TAU, d = 30 + 90 * (1 - (float) Math.exp(-z * 2)); if (z < 2.2f) spark(RX + cos(a) * d, CY + sin(a) * d + 14 * z * z, 2 + 3 * DUST[i * 4 + 2], 0xFFE6AA, 1 - z / 2.2f); }
        float ring = after * 1.6f; if (ring < 1) for (int i = 0; i < 48; i++) { double a = i * TAU / 48; orb(RX + cos(a) * (34 + 90 * ring), CY + sin(a) * (34 + 90 * ring), 8, GOLD, (1 - ring) * .8f); }
        spark(RX, CY - 45, 20 + 4 * sin(t * 2), 0xFFF4D8, in); spark(RX + 41, CY + 19, 9 + 2 * sin(t * 2.7), 0xFFF0C8, in * .8f);
        if (!calm && after < .5f) k.pic(LIGHT, true, k.left, k.top, k.right - k.left, k.bottom - k.top, ForgeAtlas.WHITE[0] + 4, ForgeAtlas.WHITE[1] + 4, 8, 8, 0xFFF0D0, .55f * (1 - after * 2) * (1 - after * 2));
    }
}
