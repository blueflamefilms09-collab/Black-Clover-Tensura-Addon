package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Magma Magic: heavy, slow, never a flame. Every body is melt with a crust of basalt over it; where the crust is thin or torn the red shows, and what lies still turns to stone. */
final class MagmaSpells extends MagicArt {
    private static final String[] PAGES = {"magma_pool", "eruption", "ultimate_magma", "magma_bullet", "lava_lance", "volcanic_bomb", "ember_splash", "lava_whip", "molten_stride", "lava_flow", "pyroclastic_surge", "magma_geyser", "slag_shower", "molten_fist", "supervolcano", "obsidian_crust"};
    private static final float TAU = 6.2832f, PI = 3.1416f, G = -1.48f, WIND_UP = 190;
    /** Three painted firm pictures (they hide what is behind them): plates of basalt, ropes of melt, and the sheet with the six blocks. */
    private static final int CRUST = picture("magic_kit_magma_crust"), MELT = picture("magic_kit_magma_melt"), ASH = picture("magic_kit_magma_ash");
    private static final int SOOT = 0xFF2A2422, SMOG = 0xFF4A4441, EMBER = 0xFFFF6A22, BURNT = 0xFF120D0A;
    private static final int BASALT = picture("magic_kit_magma");
    private static final PaintFigure ROCK = new PaintFigure("magma_rocks", picture("magic_kit_magma")), GLASS = new PaintFigure("obsidian_skin", picture("magic_kit_magma"));
    @Override String[] pages() { return PAGES; }
    /** Obsidian Crust is worn: it turns, walks and strikes with its wearer. */
    @Override boolean caster(int spell) { return spell == 15; }
    @Override boolean turns(int spell) { return spell == 15; }
    /** The tick of the hit for each page, -1 = the screen stays still. The Ultimate strikes with its release, not in its wind-up. */
    private static final float[] HITS = {6, 2.8f, 1, -1, -1, 12, 2.4f, 4.6f, 2, 1.4f, 2, 1.4f, -1, 4.8f, 2.4f, -1};
    @Override float blow(int spell, float dur) { return spell == 2 && dur > 80 || HITS[spell] >= dur ? -1 : HITS[spell]; }

    // ------------------------------------------------------------------ the movement of the body
    /** Angles in degrees. A row: tick | lift (blocks), forward (blocks) | body turn (+ = to the right), chest turn, chest lean | right arm: turn, height | left arm: turn, height | legs: right, left (+ = forward). An arm at 0, 0 points straight ahead, height -90 hangs down. */
    static final float[][][] MOVES = {
        {   // Magma Pool: the flat right hand presses something heavy down, slowly, the knees go with it; then he turns the palm up and lifts it a little, and it wells up
            {0, 0, 0, 0, 14, -4, 10, 40, -30, -60, 6, -6}, {3, -.02f, 0, 0, 18, -6, 6, 52, -34, -56, 8, -10}, {8, -.22f, .04f, 0, -4, 20, 0, -34, -30, -60, 30, -28}, {14, -.24f, .04f, 0, -4, 22, 0, -40, -30, -60, 32, -30}, {22, -.10f, 0, 0, 6, 4, 4, -6, -24, -66, 20, -18}, {32, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}, {200, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}},
        {   // Eruption: he lifts the right knee high and stamps; both fists go down with the foot, and then he heaves them up in front of him as if the ground hung on them
            {0, .02f, -.04f, 0, 10, -8, 20, 20, -20, 20, 50, -6}, {1.4f, .06f, 0, 0, 14, -12, 16, 50, -16, 50, 78, -8}, {2.6f, -.26f, .14f, 0, -4, 30, 16, -50, -16, -50, 40, -38}, {5, -.26f, .14f, 0, 0, 26, 14, -44, -14, -44, 40, -38}, {10, -.10f, .06f, 0, 0, -8, 12, 34, -12, 34, 26, -26}, {17, -.08f, .04f, 0, 0, -10, 16, 42, -16, 42, 22, -22}, {28, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}, {200, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}},
        {   // Planet's Core: he sinks on one knee, both hands on the ground, and pulls at it; the pull comes back three times, each deeper; at the release he tears the arms up, and stands with them open until the stone has set
            {0, 0, 0, 0, 0, 0, 20, -80, -20, -80, 2, -2}, {14, -.34f, 0, 0, 0, 34, 24, -58, -24, -58, 44, -44}, {50, -.36f, 0, 0, 6, 36, 28, -56, -28, -56, 46, -46}, {62, -.26f, 0, 0, -4, 24, 40, -44, -40, -44, 40, -40}, {74, -.38f, 0, 0, 0, 38, 24, -60, -24, -60, 47, -47}, {104, -.38f, 0, 0, -6, 38, 26, -58, -26, -58, 47, -47}, {116, -.24f, 0, 0, 4, 20, 44, -38, -44, -38, 38, -38}, {128, -.40f, 0, 0, 0, 40, 24, -60, -24, -60, 48, -48}, {166, -.40f, 0, 0, 0, 40, 26, -58, -26, -58, 48, -48}, {186, -.32f, 0, 0, 0, 30, 34, -48, -34, -48, 42, -42},
            {191, .02f, 0, 0, 0, -18, 30, 62, -30, 62, 16, -16}, {198, -.10f, 0, 0, 0, 10, 50, 6, -50, 6, 24, -24}, {201.5f, .02f, 0, 0, 0, -16, 34, 60, -34, 60, 16, -16}, {208, -.10f, 0, 0, 0, 10, 52, 6, -52, 6, 24, -24}, {212, .04f, 0, 0, 0, -22, 40, 74, -40, 74, 14, -14}, {228, .02f, 0, 0, 0, -10, 64, 30, -64, 30, 12, -12}, {246, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}, {400, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}},
        {   // Magma Bullet: the right arm is the barrel, the left hand holds it at the wrist; he braces, and the shot kicks both arms up and sets him back on his rear leg
            {0, -.06f, 0, 0, 16, 6, 0, -30, 30, -30, 20, -24}, {1.2f, -.12f, .04f, 0, 14, 8, 0, 0, 34, -6, 26, -30}, {2.0f, -.12f, .06f, 0, 14, 8, 0, 2, 34, -4, 26, -30}, {3.2f, -.10f, -.14f, 0, 20, -14, 2, 52, 30, 44, 22, -40}, {6, -.08f, -.12f, 0, 16, -6, 2, 30, 26, 20, 20, -36}, {11, -.04f, -.04f, 0, 6, 2, 6, -20, 0, -40, 12, -16}, {18, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}, {200, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}},
        {   // Lava Lance: fists together at the chest, he pulls them far apart and the melt is drawn out between them like hot glass; then a javelin throw over the shoulder, the whole body behind it
            {0, -.06f, 0, 0, 20, 4, -30, 0, 34, 0, 14, -14}, {1.6f, -.04f, -.06f, 0, 50, -8, 118, 14, -14, 14, 10, -24}, {2.2f, -.04f, -.10f, 0, 58, -14, 130, 30, -8, 20, 24, -30}, {3.4f, -.14f, .20f, 0, -30, 26, -14, 6, -70, -40, -30, 40}, {5.5f, -.16f, .22f, 0, -40, 34, -34, -40, -80, -50, -34, 42}, {11, -.06f, .08f, 0, -10, 10, 0, -60, -40, -60, -12, 16}, {18, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}, {200, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}},
        {   // Volcanic Bomb: both hands over the head carry a weight that grows, the knees give; then he heaves it away with the whole back, as one throws a sack over a wall
            {0, -.10f, 0, 0, 0, -4, 10, 60, -10, 60, 14, -14}, {1.4f, -.20f, -.06f, 0, 0, -20, 6, 108, -6, 108, 24, -28}, {2.4f, -.24f, -.08f, 0, 0, -26, 6, 118, -6, 118, 28, -32}, {4, .02f, .16f, 0, 0, 30, 4, 34, -4, 34, 14, -34}, {7, -.12f, .20f, 0, 0, 38, 8, -20, -8, -20, 32, -34}, {13, -.04f, .06f, 0, 0, 12, 14, -60, -14, -60, 14, -14}, {20, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}, {200, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}},
        {   // Ember Splash: the right hand dips low across the body and flings what clings to it off, backhand, from left to right, as one flings water from wet fingers
            {0, -.12f, 0, 0, -30, 14, -70, -40, -30, -50, 16, -16}, {1.2f, -.16f, .02f, 0, -46, 18, -84, -30, -40, -50, 20, -20}, {3.4f, -.08f, .08f, 0, 40, -4, 74, 14, -50, -40, 28, -26}, {6, -.08f, .06f, 0, 52, -8, 96, 24, -46, -40, 26, -26}, {11, -.03f, .02f, 0, 16, 0, 50, -40, -30, -66, 10, -12}, {18, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}, {200, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}},
        {   // Lava Whip: arm far back over the head, body bent like a bow; the lash comes straight down in front of him; then he leans back and hauls the rope home along the ground
            {0, -.02f, -.04f, 0, 26, -14, 20, 100, -40, 0, 10, -20}, {2, .02f, -.10f, 0, 34, -24, 24, 128, -44, 10, 16, -34}, {4.2f, -.20f, .16f, 0, -18, 30, 0, -16, -70, -50, 36, -40}, {7, -.22f, .16f, 0, -20, 30, 0, -26, -70, -50, 38, -40}, {11, -.14f, -.08f, 0, 26, -14, 30, -34, -40, -40, 24, -34}, {15, -.10f, -.08f, 0, 34, -14, 50, -50, -34, -50, 20, -30}, {24, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}, {200, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}},
        {   // Molten Stride: a speed skater: deep, chest forward, one long push with the left leg, one with the right, the arms swing against them; he brakes sideways
            {0, -.20f, 0, 0, 10, 30, 30, -60, -30, -20, 30, -20}, {1.2f, -.30f, 0, 0, -20, 40, 110, -30, 20, -20, 46, -30}, {3, -.28f, 0, -10, 20, 44, 10, -10, -130, -20, 40, -62}, {5, -.28f, 0, 10, -20, 44, 130, -20, -10, -10, -62, 40}, {7, -.26f, 0, 64, 0, 10, 80, -10, -60, 10, 40, -46}, {11, -.16f, 0, 60, 0, 6, 60, -40, -50, -30, 30, -34}, {18, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}, {200, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}},
        {   // Obsidian Crust: arms crossed before the chest, he bends and bears it while it runs down him and sets; then he straightens with a jerk, fists down, and what is loose breaks off
            {0, 0, 0, 0, 0, 0, -20, -20, 20, -20, 4, -4}, {3, -.14f, 0, 0, 0, 22, -50, 6, 50, 0, 18, -18}, {13, -.24f, 0, 0, 0, 32, -54, 0, 54, -6, 26, -26}, {15.5f, .02f, 0, 0, 0, -12, 56, -46, -56, -46, 14, -14}, {22, -.04f, 0, 0, 0, -4, 40, -54, -40, -54, 14, -14}, {34, 0, 0, 0, 0, 0, 24, -70, -24, -70, 4, -4}, {400, 0, 0, 0, 0, 0, 24, -70, -24, -70, 4, -4}},
        {   // Lava Flow: he goes down on it with both palms and shoves, low, step by step, like a man who pushes a cart out of the mud
            {0, -.10f, -.04f, 0, 0, 10, 16, 0, -16, 0, 14, -20}, {1.2f, -.26f, -.02f, 0, 0, 24, 20, -46, -20, -46, 36, -40}, {4, -.26f, .14f, 0, 8, 34, 10, -22, -10, -22, 44, -46}, {8, -.24f, .18f, 0, -8, 34, 8, -18, -8, -18, -40, 44}, {13, -.22f, .20f, 0, 6, 30, 8, -12, -8, -12, 42, -44}, {19, -.12f, .10f, 0, 0, 14, 16, -40, -16, -40, 24, -26}, {27, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}, {200, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}},
        {   // Pyroclastic Surge: both arms are flung back and up, then thrown down and forward, the head low behind them, as one throws a sheet over a fire; he stays down until it has passed
            {0, 0, -.06f, 0, 0, -12, 60, 70, -60, 70, 14, -20}, {1.0f, -.06f, -.02f, 0, 0, -6, 46, 80, -46, 80, 24, -26}, {2.6f, -.30f, .16f, 0, 0, 42, 24, -34, -24, -34, 50, -48}, {7, -.32f, .18f, 0, 0, 44, 44, -24, -44, -24, 52, -50}, {13, -.24f, .10f, 0, 0, 28, 50, -46, -50, -46, 40, -40}, {24, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}, {200, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}},
        {   // Magma Geyser: the fist is driven into the ground, and then, each time harder, he jerks it up: three times, the third with the whole body
            {0, -.10f, 0, 0, 10, 16, 6, 20, -40, -50, 20, -20}, {1.2f, -.30f, .06f, 0, -8, 36, 2, -66, -40, -40, 46, -44}, {2.8f, -.16f, 0, 0, 4, 8, 6, 4, -40, -50, 28, -28}, {7.6f, -.28f, .04f, 0, -6, 32, 4, -58, -40, -40, 42, -42}, {9.6f, -.08f, 0, 0, 6, -4, 6, 40, -44, -40, 22, -24}, {14.6f, -.32f, .06f, 0, -10, 38, 2, -66, -44, -30, 48, -46}, {17, .06f, 0, 0, 10, -18, 8, 96, -50, -50, 8, -10}, {22, 0, 0, 0, 8, -10, 10, 80, -40, -60, 8, -8}, {30, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}, {200, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}},
        {   // Slag Shower: a scoop with both hands out of the ground, from the left hip, and the swing goes on up to the right, like shovelling hay over a fence
            {0, -.16f, 0, 0, -20, 26, -30, -50, -44, -50, 26, -26}, {1.2f, -.26f, .02f, 0, -34, 36, -40, -58, -52, -56, 40, -40}, {2.4f, -.10f, .10f, 0, 0, 10, 0, -8, -16, -8, 34, -30}, {4.2f, .02f, .12f, 0, 32, -10, 30, 48, 14, 44, 20, -34}, {8, -.02f, .08f, 0, 36, -6, 44, 40, 20, 30, 16, -28}, {17, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}, {200, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}},
        {   // Molten Fist: weight on the back leg, the right fist drawn to the ear, the left arm holds distance; then hip, shoulder, fist, the whole man a line behind it
            {0, -.06f, -.04f, 0, 30, 2, 70, -20, -10, 0, -16, 26}, {1.8f, -.16f, -.14f, 0, 56, -10, 130, 8, 6, 4, -30, 36}, {2.4f, -.16f, -.08f, 0, 44, 0, 90, 4, 0, 0, -20, 34}, {3.6f, -.20f, .30f, 0, -44, 18, 6, 0, -80, -40, -44, 44}, {8, -.20f, .30f, 0, -42, 18, 6, -4, -80, -46, -44, 44}, {16, -.06f, .08f, 0, -10, 6, 14, -50, -40, -66, -14, 16}, {23, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}, {200, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}},
        {   // Supervolcano: he claps both fists together over his head and drives them down between his feet; the ring answers; then he turns the palms outwards and pushes it away from him to all sides
            {0, 0, 0, 0, 0, -8, 4, 104, -4, 104, 6, -6}, {1.6f, -.34f, 0, 0, 0, 44, 6, -56, -6, -56, 46, -46}, {5, -.34f, 0, 0, 0, 44, 8, -56, -8, -56, 46, -46}, {7.5f, -.06f, 0, 0, 0, -8, 80, 6, -80, 6, 20, -20}, {18, -.08f, 0, 0, 0, -6, 88, 10, -88, 10, 22, -22}, {28, -.02f, 0, 0, 0, 0, 50, -40, -50, -40, 10, -10}, {36, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}, {200, 0, 0, 0, 0, 0, 20, -78, -20, -78, 2, -2}},
    };
    private static final float[] P = new float[11], sr = new float[3], sl = new float[3], dr = new float[3], dl = new float[3], hand = new float[3], left = new float[3];
    private static boolean first;
    static void pose(int move, float t) {
        float[][] k = MOVES[move]; int i = 0; while (i < k.length - 2 && t > k[i + 1][0]) i++;
        float f = clamp((t - k[i][0]) / (k[i + 1][0] - k[i][0])); f = k[i + 1][0] - k[i][0] < 3 ? f : smooth(f);
        for (int j = 0; j < 11; j++) P[j] = mix(k[i][j + 1], k[i + 1][j + 1], f);
        aim(dr, P[5], P[6]); aim(dl, P[7], P[8]); float yaw = -(P[2] + P[3]) * PI / 180, lean = P[4] * PI / 180;
        shoulder(sr, -5.9f, yaw, lean); shoulder(sl, 5.9f, yaw, lean);
        if (first) { sr[0] = sl[0] = 0.10f; sr[1] = sl[1] = 1.30f; sr[2] = 0.46f; sl[2] = -0.46f; }
        for (int c = 0; c < 3; c++) { hand[c] = sr[c] + dr[c] * 0.64f; left[c] = sl[c] + dl[c] * 0.64f; }
    }
    private static void aim(float[] d, float turn, float high) { float a = turn * PI / 180, b = high * PI / 180; d[0] = cos(a) * cos(b); d[1] = sin(b); d[2] = sin(a) * cos(b); }
    private static void shoulder(float[] s, float x, float yaw, float lean) { float y = 10.6f * cos(lean), z = 10.6f * sin(lean), X = x * cos(yaw) + z * sin(yaw), Z = -x * sin(yaw) + z * cos(yaw); s[0] = P[1] + Z / 16; s[1] = P[0] + (12 + y) / 16; s[2] = -X / 16; }


    // ------------------------------------------------------------------ frames
    private static boolean eyes(MagicMesh m, float up) { float a = m.eye(0), b = m.eye(1) - 1.62f + up, c = m.eye(2); return first = a * a + b * b + c * c < 0.5f; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        first = false;
        switch (spell) { case 0 -> pool(m, t, dur, r); case 2 -> { eyes(m, 0); core(m, dur < 100 ? WIND_UP + t : t, 60, r); } case 11 -> geyser(m, t, dur, r); case 14 -> { eyes(m, 0); ring(m, t, dur, r); } case 15 -> { eyes(m, 0); crust(m, t, dur); } default -> { return false; } }
        return true;
    }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        eyes(m, 1.48f);
        switch (spell) { case 1 -> eruption(m, t, dur, len); case 3 -> bullet(m, t, dur, len); case 4 -> lance(m, t, dur, len); case 5 -> bomb(m, t, dur, len); case 6 -> splash(m, t, dur, len); case 7 -> whip(m, t, dur, len); case 8 -> slide(m, t, dur, len); case 9 -> flow(m, t, dur, len); case 10 -> surge(m, t, dur, len); case 12 -> slag(m, t, dur, len); case 13 -> fist(m, t, dur, len); default -> { return false; } }
        return true;
    }

    // ------------------------------------------------------------------ melt under crust
    private static final int MOST = 640;
    /** The grid of the body that is being drawn: place, where the picture lies on it, how hot it is (0 stone .. 1 white) and how hard its crust is (0 none .. 1 closed). */
    private static final float[] X = new float[MOST], Y = new float[MOST], Z = new float[MOST], U = new float[MOST], V = new float[MOST], HOT = new float[MOST], HARD = new float[MOST], KEEP = new float[MOST];
    private static final float[] F = new float[10];
    private static int knots, fold = 99;
    private static float stemX, stemZ;
    private static void knot(float x, float y, float z, float u, float v, float hot, float hard) { if (knots >= MOST) return; int i = knots++; X[i] = x; Y[i] = y; Z[i] = z; U[i] = u; V[i] = v; HOT[i] = hot; HARD[i] = hard; KEEP[i] = 1; }
    /** Wears the last knot away: 1 whole .. 0 gone, along the grain of its picture, so the edge comes out ragged. */
    private static void wear(float keep) { if (knots > 0) KEEP[knots - 1] = clamp(keep); }
    /** What the melt is painted with: black, rust, vermilion, orange, a little pale yellow at the very hottest. */
    private static int heat(float h) { h = clamp(h) * 4; return h < 1 ? blend(0xFF1C0F0C, 0xFF7A1A0C, h) : h < 2 ? blend(0xFF7A1A0C, 0xFFD23A10, h - 1) : h < 3 ? blend(0xFFD23A10, 0xFFFF7C1C, h - 2) : blend(0xFFFF7C1C, 0xFFFFE08C, h - 3); }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    /** What stands right before the eye lets go. */
    private static float near(MagicMesh m, float x, float y, float z) { return clamp((len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - 1.1f) * 0.6f); }
    /** The body: the melt, and over it, {@code thick} blocks further out along the surface, the crust. {@code flip} 1 or -1 = which side is out; from row {@code fold} on out is away from the stem and up. left: 1 there .. 0 fallen to bits along its own joints. */
    private static void body(MagicMesh m, int across, float thick, float flip, float drift, float left) {
        int rows = knots / across;
        for (int i = 0; i < knots; i++) m.node(X[i], Y[i], Z[i], U[i] * 0.5f + drift, V[i] * 0.5f, alpha(heat(HOT[i]), smooth(left * 1.4f) * KEEP[i] * near(m, X[i], Y[i], Z[i])));
        m.net(MELT, false, across);
        for (int i = 0; i < knots; i++) {
            int r = i / across, c = i % across, a = c > 0 ? i - 1 : i, b = c < across - 1 ? i + 1 : i, d = r > 0 ? i - across : i, e = r < rows - 1 ? i + across : i;
            float ax = X[b] - X[a], ay = Y[b] - Y[a], az = Z[b] - Z[a], bx = X[e] - X[d], by = Y[e] - Y[d], bz = Z[e] - Z[d], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, k = (r < fold ? flip : nx * (X[i] - stemX) + nz * (Z[i] - stemZ) + ny * 0.5f > 0 ? 1 : -1) * thick / Math.max(1e-4f, len(nx, ny, nz)), up = ny * k / thick;
            m.node(X[i] + nx * k, Y[i] + ny * k, Z[i] + nz * k, U[i], V[i], alpha(blend(0xFF4C4648, blend(0xFFFFE6D8, 0xFF7C9AA4, clamp(1.15f - HOT[i] * 2.6f)), 0.45f + 0.55f * clamp(0.6f + 0.6f * up)), clamp(HARD[i]) * left * KEEP[i] * near(m, X[i], Y[i], Z[i])));
        }
        m.net(CRUST, false, across); knots = 0; fold = 99;
    }
    private static void rock(MagicMesh m, float x, float y, float z, float s, float a, int kind) { if (s < 0.02f) return; PaintFigure.bend(kind, a, a * 0.7f + kind, a * 0.4f); ROCK.part(m, kind, x, y, z, s / 8); }
    /** A heavy drop: a fat head that hangs from its own thread. dx, dy, dz = the way it goes. */
    private static void drop(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float fat, float hot, float left) {
        float e = left * near(m, x, y, z); if (e < 0.05f) return; int c = heat(hot), d = heat(hot - 0.35f);
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, l = Math.max(0.01f, len(dx, dy, dz)), end = smooth((Math.abs(dx * vx + dy * vy + dz * vz) / (l * Math.max(0.1f, len(vx, vy, vz))) - 0.72f) / 0.20f); dx = mix(dx, 0, end); dy = mix(dy, fat * (dy < 0 ? -1.6f : 1.6f), end); dz = mix(dz, 0, end); /* seen end on it is a round clot, not a spike */ l = Math.max(0.01f, len(dx, dy, dz)); float k = Math.max(1.8f * fat / l, Math.min(1, 4.5f * fat / l)), g = fat / l; dx *= k; dy *= k; dz *= k; g /= k; m.point(x - dx, y - dy, z - dz, 0.16f * fat, alpha(d, e)); m.point(x - dx * 0.5f, y - dy * 0.5f, z - dz * 0.5f, 0.42f * fat, alpha(d, e)); m.point(x, y, z, 0.95f * fat, alpha(c, e)); m.point(x + dx * g * 0.7f, y + dy * g * 0.7f, z + dz * g * 0.7f, 0.80f * fat, alpha(c, e)); m.point(x + dx * g * 1.15f, y + dy * g * 1.15f, z + dz * g * 1.15f, 0.35f * fat, alpha(d, e)); m.ribbon(MELT, false, 0.3f, x * 0.37f);
    }
    /** Red light that lies on the ground and in the air round something hot. */
    private static void glow(MagicMesh m, float x, float y, float z, float r, float a) { if (a > 0.02f) m.sprite(SOFT, true, x, y, z, r, 0, alpha(EMBER, a * near(m, x, y, z))); }
    private static void soot(MagicMesh m, float x, float y, float z, float r, float turn, float a) { if (a > 0.02f) m.sprite(SMOKE, false, x, y, z, r, turn, alpha(blend(SOOT, SMOG, frac(turn)), a * near(m, x, y, z))); }
    /** Grass that has turned black round it. */
    private static void burnt(MagicMesh m, float x, float y, float z, float rx, float rz, float a) { int n = 20; for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float g = i % n * TAU / n, w = (j == 0 ? 0 : j == 1 ? 0.78f : 1.12f) * (1 + 0.07f * sin(g * 5 + 1) + 0.05f * sin(g * 8)); m.node(x + rx * w * cos(g), y, z + rz * w * sin(g), 0.5f, 0.5f, alpha(BURNT, j == 2 ? 0 : a)); } m.net(SOFT, false, n + 1); }

    // ------------------------------------------------------------------ Magma Pool
    /** The turf swells, tears like a scab and lets it through. The melt creeps out toe by toe under a black skin; every second it heaves from the middle, and the skin breaks from the inside outwards. At the end it goes dark and is stone. */
    private static void pool(MagicMesh m, float t, float dur, float r) {
        float open = ease((t + 0.5f) / 7), cold = smooth((t - dur + 22) / 14), left = 1 - smooth((t - dur + 7) / 6.5f), swell = smooth(t / 3.2f) * (1 - smooth((t - 4) / 7)); int n = m.some(32, 22), rows = 9;
        burnt(m, 0, 0.02f, 0, r * (0.35f + 0.85f * open), r * (0.35f + 0.85f * open), 0.80f * smooth(t / 3) * left);
        for (int j = 0; j <= rows; j++) for (int i = 0; i <= n; i++) {
            float a = i % n * TAU / n, f = j / (float) rows, toe = 1 + 0.10f * sin(a * 3 + 0.6f) + 0.07f * sin(a * 7 + 0.05f * t) + 0.05f * sin(a * 11 - 0.03f * t), q = Math.max(0.05f, r * (0.12f + 0.90f * open) * toe * f), beat = 0, tear = 0;
            for (int k = 0; k < 5; k++) { float w = t - 6 - 20 * k, out = w * 0.30f; if (w < 0 || w > 18) continue; float g = (q - out) / 0.75f, b = (float) Math.exp(-g * g) * (1 - w / 18); beat += b; float in = 1 - smooth((q - out) / 0.8f); tear += in * (1 - smooth(w / 16)); }
            float y = 0.03f + (0.30f * (float) Math.sqrt(Math.max(0, 1 - f * f * f * f)) + 0.34f * beat + 0.07f * sin(q * 2.2f + a * 2 - 0.12f * t)) * Math.min(1, 0.25f + open) * (f > 0.99f ? 0 : 1), hot = clamp((0.92f - 0.42f * f + 0.35f * beat) * (1 - 0.95f * cold)), hard = clamp(0.50f + 0.34f * f * f - 0.55f * tear - 0.22f * beat + 0.65f * cold + 0.10f * sin(a * 2 + 0.05f * t));
            if (t < 7) { hard = Math.min(hard, 0.35f + 0.5f * f); y += 0.5f * swell * (1 - f * f); }
            knot(q * cos(a), Math.max(0.02f, y), q * sin(a), i * 6f / n, 0.12f * r * f * 2.2f - 0.006f * t * (1 - cold), hot, hard);
        }
        body(m, n + 1, 0.035f, 1, 0.004f * t, left);
        for (int b = 0; b < 4; b++) {                                             // blisters: the skin is pushed up, tears, and it spits
            float life = (t - 9 - b * 5.5f) / 22f, g = frac(life); int k = (int) Math.floor(life); if (life < 0 || t > dur - 20) continue; float a = 2.4f * (k * 3 + b * 1.7f) + b, q = r * (0.25f + 0.45f * rnd(k * 5 + b, 11)), x = q * cos(a), z = q * sin(a), up = smooth(g / 0.62f), pop = smooth((g - 0.62f) / 0.12f), s = (0.42f + 0.34f * rnd(k + b * 7, 12)) * up;
            if (pop < 1) { for (int j = 0; j <= 4; j++) for (int i = 0; i <= 10; i++) { float c = i % 10 * TAU / 10, f = j / 4f * PI / 2, d = s * cos(f) * (1 + 0.12f * sin(c * 3 + b)); knot(x + d * cos(c), 0.22f + s * 0.95f * sin(f), z + d * sin(c), i * 0.2f + b * 0.3f, j * 0.10f, 0.55f + 0.4f * g, 0.80f - 0.35f * up - 0.8f * pop); } body(m, 11, 0.03f, -1, 0.01f * t, 1); }
            if (g > 0.62f) for (int i = 0; i < 7; i++) { float w = (g - 0.62f) * 22, c = i * 2.4f + b, v = 0.05f + 0.07f * rnd(i + k * 7, 13), y = 0.35f + s * 0.6f + (0.26f + 0.16f * rnd(i + b * 9, 14)) * w - 0.045f * w * w, vy = 0.26f - 0.09f * w; if (y > 0.1f) drop(m, x + (0.2f + v * w) * cos(c), y, z + (0.2f + v * w) * sin(c), v * 2.2f * cos(c), vy * 1.6f, v * 2.2f * sin(c), 0.07f + 0.08f * rnd(i, 15), 0.9f - 0.05f * w, 1); }
        }
        for (int i = 0; i < 14; i++) {                                            // turf and stone that broke up and floats, tilts, goes under
            float a = i * 2.39996f, q0 = r * (0.30f + 0.62f * rnd(i, 16)), w = t - 3 - 4 * rnd(i, 17); if (w < 0) continue; float q = q0 + 0.25f * r * ease(w / 60) * (1 - q0 / r), sink = i % 3 == 0 ? smooth((w - 40) / 30) : 0, jump = Math.max(0, 0.30f * w - 0.040f * w * w) * (1 - q0 / r * 0.5f), y = 0.18f + jump + 0.06f * sin(0.13f * t + i) - 0.7f * sink, s = (0.28f + 0.30f * rnd(i, 18)) * left; rock(m, q * cos(a), y, q * sin(a), s, 0.35f * sin(0.07f * t + i * 2) + (jump > 0 ? 0.5f * w : 3.6f), i % 5 == 0 ? 5 : i % 3 == 0 ? 0 : i % 3 == 1 ? 1 : 2);
        }
        glow(m, 0, 0.5f, 0, r * 1.35f, 0.34f * open * (1 - cold)); for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.4f; glow(m, r * 0.75f * cos(a), 0.3f, r * 0.75f * sin(a), r * 0.55f, 0.20f * open * (1 - cold)); }
        for (int i = 0; i < 8; i++) { float g = frac(t * 0.018f + i * 0.137f), a = i * 2.4f; soot(m, r * 0.7f * cos(a), 0.5f + 2.6f * g, r * 0.7f * sin(a), 0.5f + 0.9f * g, a + g, (0.24f + 0.20f * cold) * sin(PI * g) * open * smooth(left * 2)); }
        float h = m.eye(1); if (h > 1.35f && h < 1.85f && t < 60) { m.facing(0, 1.6f, 0, F); for (int i = 0; i < 14; i++) { float s = i % 2 * 2 - 1, g = frac(t * 0.022f + i * 0.37f), o = s * (1.35f + 0.8f * rnd(i, 22)) + 0.12f * sin(t * 0.15f + i), d = 1.9f + 0.7f * rnd(i, 23), e = open * (1 - smooth((t - 45) / 15)) * sin(PI * g); m.streak(SOFT, false, m.eye(0) - F[0] * d + F[3] * o, h + 0.9f - 1.9f * g, m.eye(2) - F[2] * d + F[5] * o, 0.03f, -0.07f, 0.02f, 0.018f + 0.02f * rnd(i, 24), alpha(i % 4 == 0 ? EMBER : SMOG, 0.9f * e), alpha(i % 4 == 0 ? EMBER : SOOT, 0.8f * e)); } } // ash that comes down left and right of whoever stands and looks
        for (int i = 0, c = m.some(26, 10); i < c; i++) { float g = frac(t * (0.02f + 0.02f * rnd(i, 19)) + rnd(i, 20)), a = i * 2.39996f, q = r * rnd(i, 21); m.streak(SOFT, false, q * cos(a) + 0.2f * sin(t * 0.1f + i), 0.3f + 2.2f * g, q * sin(a), 0, 0.06f, 0, 0.03f, alpha(EMBER, open * (1 - cold) * (1 - g)), alpha(0xFFFFB050, open * (1 - cold) * (1 - g))); }
    }

    // ------------------------------------------------------------------ Eruption
    /** Five vents tear open one after the other, each bigger. What comes up is thick as dough: it climbs, leans over under its own weight, hangs in ropes, and sets to black stone while it falls. */
    private static void eruption(MagicMesh m, float t, float dur, float len) {
        float u = t - 1.6f, run = ease(u / 4.4f), left = 1 - smooth((t - dur + 6) / 5.5f), cold = smooth((t - 15) / 10); if (u < 0) { for (int i = 0; i < 14; i++) { float a = i * 2.39996f, q = 0.5f + 0.7f * rnd(i, 30); rock(m, q * cos(a), G + 0.05f + 0.20f * t * rnd(i, 31), q * sin(a), 0.08f + 0.08f * rnd(i, 32), t + i, i % 2 * 5); } return; }
        int n = m.some(22, 14);                                                   // the crack: it runs out from his foot and its lips curl up
        burnt(m, 1.6f, G + 0.02f, 0, 1.3f, 1.0f, 0.7f * left); burnt(m, 0.5f + len * 0.5f * run, G + 0.015f, 0, len * 0.54f * run, 1.35f, 0.75f * left);
        for (int j = 0; j <= 4; j++) for (int i = 0; i <= n; i++) { float f = i / (float) n, x = 0.8f + (len - 0.4f) * run * f, wide = (0.22f + 0.40f * f + 0.10f * sin(x * 3.1f)) * smooth(f * 7) * smooth((1 - f) * 6), s = (j - 2) / 2f; knot(x, G + 0.03f + (j == 1 || j == 3 ? 0.16f : j == 2 ? 0.07f : 0) * smooth(f * 7) * smooth((1 - f) * 6), 0.30f * sin(x * 1.7f) + s * wide * 1.5f, x * 0.25f, s * 0.22f, (j == 2 ? 0.95f : 0.6f) * (1 - 0.9f * cold), j == 2 ? 0.20f + 0.75f * cold : j == 0 || j == 4 ? 0.9f : 0.62f + 0.4f * cold); } body(m, n + 1, 0.03f, -1, -0.02f * t, left);
        for (int k = 0; k < 5; k++) {
            float w = u - 0.5f - 0.95f * k; if (w < 0) continue; float big = (0.52f + 0.17f * k) * Math.min(1, 0.45f + len * 0.045f), cx = 3.0f + (len - 3.5f) * k / 4f, cz = (k % 2 == 0 ? -1 : 1) * (1.15f - 0.16f * k), set = smooth((w - 11) / 7), rise = ease(w / 5), sag = smooth((w - 5) / 9), H = (1.45f + 0.65f * k) * rise * (1 - 0.30f * sag), lean = (k % 2 == 0 ? -1 : 1) * (0.25f + 0.10f * k) * sag, out = (0.30f + 0.62f * sag) * big; int c = m.some(17, 9), rows = 9;
            for (int j = 0; j <= rows; j++) for (int i = 0; i <= c; i++) {
                float a = i % c * TAU / c, f = j / (float) rows, q, y, rope = smooth(0.5f + 0.42f * sin(a * 3 + k * 2) + 0.30f * sin(a * 5 + 1 + k));
                if (f <= 0.6f) { float g = f / 0.6f; q = big * (0.30f + 0.62f * (1 - g) * (1 - g) + 0.07f * sin(g * 9 - w * 0.5f + a)); y = H * g; }                         // the trunk
                else { float g = (f - 0.6f) / 0.4f, b = g * 2.6f; q = big * 0.30f + out * (sin(Math.min(b, 1.7f)) * (1 + 0.35f * rope)) * (b > 1.7f ? 1 : 1); y = H + 0.34f * big * sin(b * 1.2f) - sag * (0.25f + 2.1f * rope) * big * g * g; if (g > 0.5f) q *= 1 - 0.16f * (g - 0.5f) * rope; }  // the head that hangs over
                if (sag < 0.3f && f > 0.6f) { float g = (f - 0.6f) / 0.4f, z = 1 - sag / 0.3f; q = mix(q, big * 0.34f * cos(g * PI / 2) + 0.02f, z); y = mix(y, H + 0.42f * big * sin(g * PI / 2), z); }                                        // before it tips: a round blunt top
                float g = smooth(y / Math.max(0.3f, H)); knot(cx + q * cos(a) + 0.10f * g * sin(k), G + Math.max(0.02f, y), cz + q * sin(a) + lean * g * g, i * 2f / c + k * 0.3f, f * 0.95f * big + k * 0.17f - 0.02f * Math.min(w, 9), (0.80f - 0.22f * f + 0.2f * (1 - rise)) * (1 - 0.94f * set), clamp(0.46f + 0.34f * sag * (0.4f + 0.6f * (1 - rope)) + 0.12f * f + 0.6f * set)); if (j >= rows - 1) { wear(1 - (j == rows ? 1 : 0.20f + 0.55f * rnd(i % c + k * 20, 41)) * smooth(sag * 1.8f)); if (j == rows - 1) { TX[i] = X[knots - 1]; TY[i] = Y[knots - 1]; TZ[i] = Z[knots - 1]; TH[i] = HOT[knots - 1]; } }
            }
            fold = 7; stemX = cx; stemZ = cz; body(m, c + 1, 0.045f, -1, -0.05f * Math.min(w, 9), left);
            if (sag > 0.15f) for (int i = 0; i < c * 2; i++) { int a = i / 2, b = a + 1; float f = i % 2 * 0.5f + 0.4f * rnd(i + k * 40, 42), x = mix(TX[a], TX[b], f), y = mix(TY[a], TY[b], f), z = mix(TZ[a], TZ[b], f), l = big * sag * (0.25f + 0.75f * rnd(i + k * 40, 43) * rnd(i, 44)); int o = alpha(blend(heat(TH[a]), 0xFF4A4648, 0.8f * set), left * near(m, x, y, z)); m.streak(MELT, false, x, y + 0.06f, z, 0, -Math.min(l, y - G), 0, 0.055f * big, o, o); m.pos[(m.quads() - 1) * 12 + 6] = x; m.pos[(m.quads() - 1) * 12 + 8] = z; m.pos[(m.quads() - 1) * 12 + 9] = x; m.pos[(m.quads() - 1) * 12 + 11] = z; } // the rim runs out in thin drips that set as black teeth
            for (int i = 0; i < 7; i++) { float a = i * 2.39996f + k, v = (0.07f + 0.10f * rnd(i + k * 7, 33)) * (0.7f + 0.12f * k), h0 = H * 0.8f, y = G + 0.6f * big + (0.42f + 0.10f * k + 0.18f * rnd(i + k * 5, 34)) * w - 0.045f * w * w, vy = 0.45f - 0.09f * w; if (y > G + 0.08f) drop(m, cx + (0.2f + v * w) * cos(a), y, cz + (0.2f + v * w) * sin(a), v * 2 * cos(a), vy * 1.3f, v * 2 * sin(a), (0.08f + 0.11f * rnd(i, 35)) * big, 0.95f - 0.05f * w, 1); }
            for (int i = 0; i < 3; i++) { float a = i * 1.7f + k * 2.1f, v = 0.10f + 0.07f * rnd(i + k * 4, 36), y = G + 0.15f + 0.40f * w - 0.043f * w * w; boolean lie = y < G + 0.12f && w > 4; if (lie) y = G + 0.12f; float d = v * Math.min(w, 9.5f) + 0.4f; rock(m, cx + d * cos(a), y, cz + d * sin(a), (0.20f + 0.22f * rnd(i + k, 37)) * big * left, lie ? 9.5f + i : w + i, i == 0 ? 5 : i == 1 ? 1 : i == 2 ? 3 : 0); }
            glow(m, cx, G + H * 0.6f, cz, 1.6f * big + 0.4f * H, 0.38f * smooth(w) * (1 - set)); glow(m, cx, G + 0.15f, cz, 1.8f * big, 0.30f * smooth(w) * (1 - set));
            for (int i = 0; i < 3; i++) { float g = clamp((w - 4 - 3 * i) / 14); soot(m, cx + 0.4f * sin(i * 3 + k), G + H + 0.3f + 1.6f * g, cz + lean, (0.5f + 0.9f * g) * big, i + k + 0.6f * g, 0.42f * sin(PI * g)); }
        }
        if (first) for (int i = 0; i < 9; i++) { float s = i % 2 * 2 - 1, w = t - 3 - 1.3f * i; if (w < 0 || w > 9) continue; drop(m, 1.7f + 0.2f * i % 1, 0.9f - 0.028f * w * w - 0.12f * w + 0.3f * rnd(i, 38), s * (1.35f + 0.5f * rnd(i, 39)), 0, -0.10f - 0.05f * w, 0, 0.035f + 0.03f * rnd(i, 40), 0.85f, 1); } // drips at the edges of the view
    }

    // ------------------------------------------------------------------ Planet's Core Eruption
    /** Slowly the land turns to a plate of basalt round him, and the plate begins to breathe. What is under it wants out: the joints gape wider with every breath. Then it stands up, three times, as a wall that walks outwards; the third one sets where it stands, a crown of black stone. */
    private static void core(MagicMesh m, float t, float dur, float r) {
        float u = t - WIND_UP, isle = 1.75f, end = u < 0 ? 0 : smooth((u - 24) / 16), left = u < 0 ? 1 : 1 - smooth((u - dur + 9) / 8.5f), reach = u < 0 ? mix(isle + 0.4f, r * 1.05f, smooth(t / 95)) : r * 1.05f, near = smooth((t - 60) / 125), breath = u < 0 ? 0.5f + 0.5f * sin(t * (0.10f + 0.0006f * t)) : 0, pull = u < 0 ? smooth((t - WIND_UP + 14) / 13) : 0; int n = m.some(u < 0 ? 40 : 34, 24), rows = u < 0 ? 9 : 7;
        burnt(m, 0, 0.015f, 0, 2.3f, 2.3f, 0.75f * smooth(t / 8) * left); burnt(m, 0, 0.012f, 0, reach * 1.02f, reach * 1.02f, 0.85f * smooth(t / 8) * left);
        for (int j = 0; j <= rows; j++) for (int i = 0; i <= n; i++) {
            float a = i % n * TAU / n, f = j / (float) rows, edge = 1 + 0.05f * sin(a * 5) + 0.04f * sin(a * 9 + 2), q = mix(isle * (1 + 0.05f * sin(a * 6)), reach * edge, (float) Math.pow(f, 1.25f)), wave = sin(q * 1.1f + a * 2 - 0.09f * t) * 0.5f + sin(q * 0.7f - a * 3 + 0.05f * t) * 0.5f, tear = 0, lift = 0;
            if (u >= 0) for (int k = 0; k < 3; k++) { float w = u - 10 * k; if (w < 0) continue; float at = front(k, w, r); tear += (1 - smooth((q - at) / 1.6f)) * (1 - smooth(w / 13)); }
            float y = (j == 0 || j == rows ? 0.03f : 0.14f + (0.16f + 0.42f * near) * (0.35f + 0.65f * breath) * (0.5f + 0.5f * wave) + 0.55f * pull * f * (1 - f) * 4) * (j == 0 || j == rows ? 1 : 1 - 0.6f * end), rift = u < 0 ? smooth((t - 92 - 5 * sin(a * 2 + 1)) / 12) : 1 - smooth(u / 5), lip = j == 4 || j == 6 ? rift * (0.55f + 0.45f * sin(a * 7 + j)) : 0, hot = clamp((0.42f + 0.28f * near + 0.14f * breath * near + 0.10f * tear + 0.18f * pull) * (1 - 0.25f * f) * (1 - 0.95f * end)), hard = clamp(0.96f - 0.20f * near - 0.12f * breath * near - 0.14f * pull - 0.22f * tear + 0.6f * end + (j == rows ? 0.1f : 0));
            if (j == 5) { y = mix(y, 0.10f + 0.12f * breath, rift); hot = mix(hot, 0.98f, rift); hard = mix(hard, 0.12f, rift); q += 0.35f * rift * sin(a * 5); } y += 0.75f * Math.max(0, lip); hard += 0.10f * Math.max(0, lip); if (u < 0 && j > 6) { y += 0.35f * rift * (0.5f + 0.5f * sin(a * 4 + j)); }
            knot(q * cos(a), y, q * sin(a), 0.21f * q * cos(a), 0.21f * q * sin(a), hot, hard);
        }
        body(m, n + 1, 0.05f, 1, 0.002f * t, left);
        for (int i = 0; i <= 28; i++) { float a = i % 14 * TAU / 14, s = 0.34f + 0.20f * rnd(i, 50); if (i < 14) rock(m, (isle + 0.05f) * cos(a), 0.05f + 0.12f * rnd(i, 51), (isle + 0.05f) * sin(a), s * smooth(t / 6 - 0.3f * rnd(i, 52)) * left, 0.4f * rnd(i, 53) + i, i % 3 == 0 ? 1 : 0); }  // the rim of his own ground
        if (u < 0 || u < 40) for (int k = 0; k < 8; k++) {                        // bundles of six-sided basalt that the pressure pushes up, step by step, their heads broken off slanting
            float a = k * 2.39996f + 0.5f, q = 4.2f + (r - 6) * rnd(k, 54), up = smooth((t - 40 - 12 * k) / 40), jolt = 0.05f * sin(t * 1.9f + k) * near * (u < 0 ? 1 : 0), fall = u < 0 ? 0 : smooth((u - 2 - q / 2.2f) / 6), s = 0.85f + 0.35f * rnd(k, 55), h = (1.0f + 1.5f * rnd(k, 56)) * up; if (up <= 0 || fall >= 1) continue;
            for (int i = 0; i < 4; i++) { float g = i * 2.1f + k, o = i == 0 ? 0 : 0.92f * s, x = q * cos(a) + o * cos(g), z = q * sin(a) + o * sin(g), H = h * (i == 0 ? 1.25f : i == 1 ? 0.86f : i == 2 ? 0.58f : 0.32f), out = fall * (1.2f + 0.5f * i); hexa(m, x + out * cos(a) + jolt, -0.1f - 1.2f * fall * fall, z + out * sin(a), 0.52f * s, H + 0.1f, fall * (0.8f + 0.25f * i) * (i % 2 == 0 ? 1 : -0.7f) * cos(a), fall * (0.8f + 0.25f * i) * sin(a), k * 7 + i, near * (1 - fall)); }
            glow(m, q * cos(a), 0.3f, q * sin(a), 1.5f, 0.30f * up * (1 - fall));
        }
        if (u < 6) for (int k = 0; k < 3; k++) {                                   // the last stage: three great blisters that swell in the rift until the skin over them is stretched thin
            float up = smooth((t - 128 - 9 * k) / 40), pop = u < 0 ? 0 : smooth(u / 5), a = 0.75f + k * 2.2f, q = 7.4f, s = (1.5f + 0.35f * k) * up * (1 + 0.06f * sin(t * (0.3f + 0.2f * near))) * (1 + 0.5f * pop), x = q * cos(a), z = q * sin(a); if (up <= 0) continue;
            for (int j = 0; j <= 5; j++) for (int i = 0; i <= 12; i++) { float c = i % 12 * TAU / 12, f = j / 5f * PI / 2, d = s * cos(f) * (1.1f + 0.10f * sin(c * 3 + k)); knot(x + d * cos(c), 0.1f + s * 0.95f * sin(f), z + d * sin(c), i / 6f, j * 0.16f, 0.55f + 0.4f * near + 0.1f * breath, 0.95f - 0.50f * up * near - 0.12f * breath - 0.8f * pop); } body(m, 13, 0.05f, -1, 0, 1 - pop); glow(m, x, 0.6f, z, 2.2f * s, 0.26f * up * (1 - pop));
        }
        if (u < 0) for (int i = 0; i < 12; i++) { float rift = smooth((t - 96) / 12), life = frac(t * 0.045f + i * 0.37f), a = i * 2.39996f + 3 * (float) Math.floor(t * 0.045f + i * 0.37f), w = life * 22, y = 0.2f + (0.40f + 0.10f * (i % 3)) * w - 0.026f * w * w, x = 7.5f * cos(a), z = 7.5f * sin(a); if (rift > 0.1f && y > 0.1f) drop(m, x, y, z, 0.02f, (0.45f - 0.052f * w) * 2, 0.02f, (0.13f + 0.12f * rnd(i, 68)) * rift, 0.98f - 0.02f * w, 1); }
        if (u < 0) { // drops leap out of the joints, each breath more
            for (int i = 0, c = 26; i < c; i++) { float life = 26, w = (t + i * 7.3f) % life; int k = (int) ((t + i * 7.3f) / life); if (rnd(i + k * 31, 57) > near * 1.1f) continue; float a = rnd(i + k * 17, 58) * TAU, q = isle + 1.5f + (reach - isle - 2) * rnd(i + k * 13, 59), v = 0.24f + 0.26f * rnd(i + k, 60), y = 0.2f + v * w - 0.026f * w * w; if (y > 0.1f) drop(m, q * cos(a), y, q * sin(a), 0.02f, (v - 0.052f * w) * 1.6f, 0.02f, 0.09f + 0.10f * rnd(i, 61), 0.95f - 0.03f * w, 1); }
        } else for (int k = 0; k < 3; k++) {                                      // the three walls
            float w = u - 10 * k; if (w < 0) continue; boolean last = k == 2; float at = front(k, w, r), up = ease(w / 5), die = last ? 0 : smooth((w - 8) / 7), H = (2.1f + 0.95f * k) * up * (1 - die), set = last ? smooth((w - 6) / 9) : 0, curl = last ? 0.55f * smooth(w / 8) : 0.8f * smooth((w - 3) / 8); if (die >= 1) continue; int c = m.some(last ? 44 : 34, 24), h = 6;
            for (int j = 0; j <= h; j++) for (int i = 0; i <= c; i++) {
                float a = i % c * TAU / c, f = j / (float) h, tooth = 0.72f + 0.15f * sin(a * 3 + k * 2) + 0.13f * sin(a * 7 + k) + (last ? 0.12f * (i % 2 * 2 - 1) * f : 0), y = H * tooth * sin(Math.min(PI * 0.62f, f * PI * 0.62f)) / 0.93f * (f > 0.85f && !last ? 0.90f : 1), q = at + (0.9f * f * f + 0.5f * sin(f * 3)) * curl * (1 + 0.2f * k) - 0.7f * (1 - f) * (1 - f) + 0.18f * sin(a * 7 + f * 4 + k);
                knot(q * cos(a), 0.03f + Math.max(0, y), q * sin(a), i * (last ? 14f : 12f) / c + k * 0.3f, f * 0.55f - 0.012f * Math.min(w, 9) + k * 0.2f, (0.86f - 0.34f * f) * (1 - 0.93f * set) * (1 - 0.4f * die), clamp(0.44f + 0.26f * f * smooth(w / 7) + 0.30f * die + 0.70f * set));
            }
            body(m, c + 1, 0.06f, 1, -0.04f * Math.min(w, 10), left * (1 - smooth((die - 0.6f) / 0.4f)));
            for (int i = 0, z = m.some(16, 9); i < z; i++) { float a = i * 2.39996f + k, v = 0.16f + 0.16f * rnd(i + k * 9, 62), x = w - 3 * rnd(i, 63), y = 0.6f * H + (0.34f + 0.26f * rnd(i + k * 11, 64)) * x - 0.032f * x * x, q = front(k, w - x, r) + 0.5f + (v + 0.15f) * x; if (x > 0 && y > 0.1f) drop(m, q * cos(a), y, q * sin(a), v * 2 * cos(a), (0.45f - 0.064f * x) * 1.2f, v * 2 * sin(a), 0.12f + 0.14f * rnd(i, 65), 0.98f - 0.03f * x, 1); }
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + k * 0.5f, x = w - 1.5f, y = 0.3f + (0.5f + 0.1f * k) * x - 0.034f * x * x, q = at * 0.8f + 0.20f * x; if (x > 0 && y > 0) rock(m, q * cos(a), y, q * sin(a), 0.5f + 0.5f * rnd(i + k * 6, 66), 0.4f * x + i, i % 4); }
            for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + k * 0.3f; glow(m, at * cos(a), 0.5f + 0.3f * H, at * sin(a), 2.6f + 0.5f * k, 0.30f * up * (1 - die) * (1 - set)); }
            for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + k, g = clamp((w - 5 - (last ? 1.2f * i : 0)) / 20); soot(m, (at + 0.6f) * cos(a), H + 0.4f + 2.2f * g, (at + 0.6f) * sin(a), 1.2f + 1.6f * g, i + 0.4f * g, 0.40f * sin(PI * g)); }
        }
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8, q = isle + 2.2f; glow(m, q * cos(a), 0.2f, q * sin(a), 2.4f, (0.10f + 0.24f * near * (0.5f + 0.5f * breath)) * smooth(t / 20) * (1 - end)); }
        for (int i = 0; i < 10; i++) { float g = frac(t * 0.012f + i * 0.31f), a = i * 2.4f, q = isle + 2 + (reach - isle - 2) * rnd(i, 67); if (u < 0) soot(m, q * cos(a), 0.4f + 3 * g, q * sin(a), 0.8f + 1.4f * g, a + g, 0.26f * near * sin(PI * g)); }
    }
    /** How far out the wall k stands w ticks after it rose. */
    private static float front(int k, float w, float r) { return 2.8f + (r * (0.52f + 0.20f * k) - 2.8f) * ease(w / (11 + k)); }

    // ------------------------------------------------------------------ parts of the smaller pages
    /** A six-sided column of basalt, flat faces, the head broken off slanting. lx, lz: how far its head leans over. */
    private static void hexa(MagicMesh m, float x, float y, float z, float r, float h, float lx, float lz, int seed, float glow) {
        float turn = rnd(seed, 70) * TAU, sl = 0.35f * r * (0.5f + rnd(seed, 71)), sa = rnd(seed, 72) * TAU, e = near(m, x, y + h * 0.6f, z); if (e < 0.05f || h < 0.12f) return;
        for (int i = 0; i < 6; i++) { float a = turn + i * TAU / 6, b = a + TAU / 6, c = 0.5f + 0.5f * cos((a + b) / 2 - 0.9f); int top = blend(0xFF8A8284, 0xFFFFFFFF, c), low = blend(top, 0xFFFF6A2A, 0.85f * glow);
            for (int j = 0; j < 3; j++) for (int s = 0; s < 2; s++) { float g = s == 0 ? a : b, f = j / 2f, yy = f * (h + sl * cos(g - sa)); m.node(x + r * cos(g) + lx * yy, y + yy * (1 - 0.3f * (lx * lx + lz * lz)), z + r * sin(g) + lz * yy, 0.0004f + 0.0148f * s + 0.015625f * ((i + seed) % 4), 0.5473f + 0.0148f * (j % 2), alpha(j == 0 ? low : top, e)); } m.net(BASALT, false, 2); }
        for (int j = 0; j < 2; j++) for (int i = 0; i <= 6; i++) { float g = turn + i % 6 * TAU / 6, yy = h + (j == 0 ? sl * cos(g - sa) : 0), q = j == 0 ? r : 0; m.node(x + q * cos(g) + lx * yy, y + yy * (1 - 0.3f * (lx * lx + lz * lz)), z + q * sin(g) + lz * yy, 0.0078f + 0.0070f * (j == 0 ? cos(g) : 0), 0.5547f + 0.0070f * (j == 0 ? sin(g) : 0), alpha(0xFFFFFFFF, e)); } m.net(BASALT, false, 7);
    }
    /** The line of the next rope: place, half its thickness, heat, crust, how much of it is left. */
    private static final float[] TX = new float[40], TY = new float[40], TZ = new float[40], TR = new float[40], TH = new float[40], TK = new float[40], TL = new float[40];
    private static int links;
    private static void link(float x, float y, float z, float r, float hot, float hard, float left) { if (links >= 40) return; int i = links++; TX[i] = x; TY[i] = y; TZ[i] = z; TR[i] = r; TH[i] = hot; TK[i] = hard; TL[i] = left; }
    /** A round body along that line, a little lumpy. grain: how often the plates repeat along one block. */
    private static void rope(MagicMesh m, int sides, float grain, float drift, float thick) {
        float run = drift;
        for (int j = 0; j < links; j++) {
            int p = Math.max(0, j - 1), n = Math.min(links - 1, j + 1); float dx = TX[n] - TX[p], dy = TY[n] - TY[p], dz = TZ[n] - TZ[p], l = Math.max(1e-4f, len(dx, dy, dz)), h = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dz * dz)); if (j > 0) run += len(TX[j] - TX[j - 1], TY[j] - TY[j - 1], TZ[j] - TZ[j - 1]) * grain; dx /= l; dy /= l; dz /= l; h /= l;
            float ax = h < 0.02f ? 0 : -dz / h, az = h < 0.02f ? 1 : dx / h, bx = dy * az, by = dz * ax - dx * az, bz = -dy * ax;
            for (int i = 0; i <= sides; i++) { float a = i % sides * TAU / sides, c = cos(a), s = sin(a), q = TR[j] * (1 + 0.14f * sin(a * 2 + run * 5) + 0.10f * sin(a * 3 - run * 9)); knot(TX[j] + q * (ax * c + bx * s), TY[j] + q * (by * s), TZ[j] + q * (az * c + bz * s), run, i * 0.5f / sides + 0.13f, TH[j], TK[j]); wear(TL[j]); }
        }
        links = 0; body(m, sides + 1, thick, 1, 0, 1);
    }
    /** A lump, tumbling: melt with plates of crust on it. */
    private static void ball(MagicMesh m, float x, float y, float z, float r, float roll, float hot, float hard, int sides, int rows, float cut, float left) {
        float cr = cos(roll), sr = sin(roll);
        for (int j = 0; j <= rows; j++) for (int i = 0; i <= sides; i++) { float a = i % sides * TAU / sides, f = mix(-PI / 2, PI / 2 * cut, j / (float) rows), q = r * (1 + 0.07f * sin(a * 3 + f * 2) + 0.05f * sin(a * 5 - f * 3)) * (cut < 1 && j == rows ? 1.06f + 0.10f * sin(a * 5) : 1), X = q * cos(f) * cos(a), Y = q * sin(f), Z = q * cos(f) * sin(a); knot(x + X * cr - Y * sr, y + X * sr + Y * cr, z + Z, i * (r > 0.4f ? 2f : 1f) / sides, f * (r > 0.4f ? 0.40f : 0.25f), hot, hard + 0.12f * sin(a * 2 + f * 3)); if (cut < 1 && j == rows) wear(0.55f); }
        body(m, sides + 1, 0.05f * r + 0.01f, -1, 0, left);
    }
    /** A clot that has fallen: flat, round, black before long. */
    private static void clot(MagicMesh m, float x, float y, float z, float r, float hot, float left, int seed) {
        float e = left * near(m, x, y, z); if (r < 0.03f || e < 0.05f) return;
        for (int j = 0; j < 3; j++) for (int i = 0; i <= 9; i++) { float a = i % 9 * TAU / 9, q = r * j * 0.5f * (1 + 0.20f * sin(a * 3 + seed) + 0.12f * sin(a * 4 + seed * 2)); m.node(x + q * cos(a), y + (j == 0 ? 0.10f : j == 1 ? 0.08f : 0.012f) * Math.min(1, r * 3), z + q * sin(a), 0.3f * q * cos(a) + seed * 0.3f, 0.5f * q * sin(a), alpha(heat(hot * (1 - 0.35f * j)), e)); } m.net(MELT, false, 10);
    }
    /** A whole throw of fat drops from one place. up: how high, out: how far a tick. */
    private static void spray(MagicMesh m, int n, int seed, float x, float y, float z, float w, float out, float up, float fat, float low, float bx) {
        if (w < 0) return; for (int i = 0; i < n; i++) { float a = i * 2.39996f + seed, v = out * (0.45f + 0.75f * rnd(i + seed, 73)), h = up * (0.5f + 0.7f * rnd(i + seed, 74)), Y = y + h * w - 0.042f * w * w, vx = v * cos(a) + bx, vz = v * sin(a); if (Y > low) drop(m, x + vx * w, Y, z + vz * w, vx * 1.6f, (h - 0.084f * w) * 1.6f, vz * 1.6f, fat * (0.5f + 0.8f * rnd(i + seed, 75)), 0.98f - 0.05f * w, 1); }
    }
    /** The hands of this caster, in the frame of a cast (0 = the height of the hand). */
    private static void hands(int move, float t) { pose(move, t); hand[1] += G; left[1] += G; }

    // ------------------------------------------------------------------ Magma Bullet
    /** In the hand a lump cools until its shell is shut and it wants out; then the back of the shell bursts and drives the slug down the arm. It strips its plates on the way, lands flat like dough on whoever it meets, runs down and sets. */
    private static void bullet(MagicMesh m, float t, float dur, float len) {
        float hit = Math.min(dur * 0.60f, 2 + len / 1.4f), u = t - hit, x0 = mix(1.1f, len, clamp((t - 2) / Math.max(1, hit - 2))); hands(3, Math.min(t, 2));
        float hx = hand[0] + (first ? 1.5f : 0.32f), hy = hand[1] - (first ? 0.35f : 0), hz = hand[2] * (first ? 1.7f : 1);
        if (t < 2) { float s = smooth(t / 1.4f); ball(m, hx, hy, hz, 0.25f * s, 0.4f * t, 0.95f - 0.15f * s, 0.2f + 0.72f * s, 10, 6, 1, 1); glow(m, hx, hy, hz, 0.9f * s, 0.35f); for (int i = 0; i < 9; i++) { float a = i * 2.4f + t, q = 0.9f - 0.36f * t; rock(m, hx + q * cos(a), hy + 0.6f * q * sin(a * 1.3f), hz + q * sin(a), 0.07f, t * 2 + i, i % 3); } return; }
        float w = t - 2;                                                          // the shell that burst: it flies back past his arm
        for (int i = 0; i < 10; i++) { float a = i * 2.39996f, v = 0.10f + 0.12f * rnd(i, 80), y = hy + v * 1.4f * sin(a) * w + 0.10f * w - 0.035f * w * w; if (y > G && w < 14) rock(m, hx + (0.06f - 0.16f * rnd(i, 81)) * w, y, hz + v * 1.6f * cos(a) * w, (0.10f + 0.11f * rnd(i, 82)) * (first ? 0.6f : 1) * smooth((14 - w) / 5), w * 0.9f + i, i % 4 == 0 ? 3 : i % 2 == 0 ? 0 : 4); }
        for (int i = 0; i < 5; i++) { float g = clamp((w - 0.3f * i) / 9); soot(m, hx + 0.5f * g * (i - 2), hy + 0.5f * g + 0.12f * i, hz + 0.3f * sin(i * 2) * (1 + g), 0.22f + 0.55f * g, i + g, 0.40f * sin(PI * g) * (first ? 0.4f : 1)); }
        if (w < 3) glow(m, hx + 0.3f, hy, hz, 1.5f, 0.55f * (1 - w / 3));
        float z1 = u < 0 ? hz * (1 - smooth(w / 3)) : 0, y1 = u < 0 ? hy * (1 - smooth(w / 3)) : 0;
        if (u < 0.8f) { float s = 1 - smooth(u / 0.8f); if (s > 0.05f) { for (int j = 0; j <= 10; j++) { float f = j / 10f, x = x0 + 0.45f - 2.5f * f * smooth(w * 0.7f + 0.2f); link(x, y1 + 0.03f * sin(x * 4 - t) * f, z1 + 0.05f * sin(x * 3) * f, 0.36f * s * (f < 0.12f ? 0.35f + 5 * f : (1 - f) * (1 - 0.3f * f) + 0.10f * sin(f * 14) * f), 0.98f - 0.55f * f, 0.36f + 0.5f * f - 0.03f * w, (1 - 0.5f * f * f) * smooth((x - 0.6f) * 2)); } rope(m, 9, 0.55f, -0.08f * t, 0.035f); } glow(m, x0, y1, z1, 1.3f, 0.45f); }
        for (int i = 0; i < 20; i++) { float x = 1.4f + (len - 1.6f) * i / 20f, age = 2 + (x - 1.1f) / 1.4f; age = t - age; if (age < 0) continue; float y = 0.02f - 0.05f * age - 0.040f * age * age, z = 0.10f * sin(i * 5); if (y > G + 0.05f) { if (i % 3 == 1) rock(m, x, y + 0.12f, z * 3 + 0.05f * age * (i % 2 * 2 - 1), 0.13f, age + i, i % 2 * 4); else drop(m, x, y, z, 0.10f, -0.05f - 0.08f * age, 0, 0.05f + 0.05f * rnd(i, 83), 0.9f - 0.08f * age, 1); } else clot(m, x, G + 0.01f, z, 0.17f, 0.8f - 0.10f * (age - 5), 1 - smooth((t - dur + 6) / 5), i); }
        for (int i = 0; i < 8; i++) { float x = x0 - 0.8f - 0.9f * i, g = clamp((t - 2 - (x - 1) / 1.4f) / 9); if (x > 1.8f) soot(m, x, 0.15f + 0.5f * g, 0.2f * sin(i * 2), 0.16f + 0.42f * g, i + g, 0.36f * sin(PI * g) * (u > 0 ? 1 - smooth(u / 5) : 1)); }
        if (u < 0) return;
        float cold = smooth((u - 3) / 7), end = smooth((t - dur + 6) / 5.5f), R = 0.95f * ease(u / 2.2f); int n = 16;
        for (int j = 0; j <= 5; j++) for (int i = 0; i <= n; i++) { float a = i % n * TAU / n, f = j / 5f, arm = 0.80f + 0.20f * sin(a * 2 + 1) + 0.17f * sin(a * 3 + 2.2f) + 0.10f * sin(a * 7), q = R * f * mix(1, arm, f), y = q * sin(a), run = Math.max(0, -sin(a)) * f * 0.085f * Math.min(u, 11) * (0.55f + 0.65f * sin(a * 9)); knot(len - 0.42f + 0.34f * q * q + 0.02f * j - 0.20f * (1 - f) * (1 - 0.5f * smooth(u / 5)), Math.max(G + 0.04f, y - Math.max(0, run)), q * cos(a), i * 3f / n, f * 0.30f + 0.01f * u, (1 - 0.35f * f) * (1 - 0.95f * cold), 0.10f + 0.35f * f + 0.65f * cold); if (j == 5) wear(0.75f); }
        body(m, n + 1, 0.035f, 1, 0, 1 - end); glow(m, len - 0.6f, 0, 0, 1.9f, 0.55f * (1 - cold));
        spray(m, 16, 3, len - 0.5f, 0, 0, u, 0.24f, 0.36f, 0.10f, G, -0.05f);
        for (int i = 0; i < 9; i++) { float a = i * 2.39996f, d = 0.20f * Math.min(u, 7) * (0.5f + 0.7f * rnd(i, 84)), y = Math.max(G + 0.08f, 0.1f + (0.18f + 0.2f * rnd(i, 85)) * u - 0.042f * u * u); rock(m, len - 0.5f - 0.5f * d + 0.4f * d * cos(a), y, d * sin(a), (0.14f + 0.14f * rnd(i, 86)) * (1 - end), Math.min(u, 8) + i, i % 4); }
        if (end > 0) for (int i = 0; i < 10; i++) { float a = i * 2.39996f, q = 0.75f * rnd(i, 87), y = q * sin(a) - 1.3f * end * end * (1.2f + rnd(i, 88)); rock(m, len - 0.45f - 0.2f * end, Math.max(G + 0.06f, y), q * cos(a), 0.20f * (1 - 0.7f * end), i + 3 * end, i % 2 * 4); }
    }

    // ------------------------------------------------------------------ Lava Lance
    /** He pulls the melt out between his fists like hot glass, long and thin, and throws it. A thread stays hanging in the air behind it and falls to beads. It goes through its target and stands out behind, black from the point back, until it snaps. */
    private static void lance(MagicMesh m, float t, float dur, float len) {
        float go = 2.6f, hit = Math.min(dur * 0.55f, go + len / 2.0f), u = t - hit, w = t - go;
        if (w < 0) { hands(4, t); float s = smooth(t / 1.7f), dx = left[0] - hand[0], dy = left[1] - hand[1], dz = left[2] - hand[2], ox = first ? 0.5f : 0; for (int j = 0; j <= 12; j++) { float f = mix(-0.55f * s, 1 + 0.75f * s, j / 12f), k = j / 12f; link(ox + hand[0] + dx * f, hand[1] + dy * f - 0.10f * sin(PI * k) * (1 - s), hand[2] + dz * f, mix(0.20f, 0.10f, s) * (0.25f + (float) Math.sqrt(sin(PI * Math.min(1, 0.04f + 0.94f * k)))), 1 - 0.1f * k, 0.12f + 0.38f * s, 1); } rope(m, 7, 0.7f, 0, 0.02f); glow(m, ox + hand[0] + dx * 0.5f, hand[1] + dy * 0.5f, hand[2] + dz * 0.5f, 1.2f, 0.4f); for (int i = 0; i < 6; i++) { float f = rnd(i, 90), g = frac(t * 0.5f + i * 0.3f); drop(m, ox + hand[0] + dx * f, hand[1] + dy * f - 0.9f * g * g, hand[2] + dz * f, 0, -0.10f - 0.2f * g, 0, 0.04f, 0.95f, 1); } return; }
        float past = 1.5f, x0 = u < 0 ? mix(2.4f, len, w / (hit - go)) : len + past * ease(u / 2.2f), L = 3.7f, set = smooth((u - 2) / 8), snap = smooth((t - dur + 7) / 6.5f), ys = u < 0 ? 0.12f * (1 - smooth(w / 3)) : 0, tip = u < 0 ? 0 : 0.03f * sin(u * 2.6f) * (1 - smooth(u / 5));
        for (int part = 0; part < (snap > 0 ? 4 : 1); part++) {                   // whole, and at the end in four lengths that drop
            float f0 = snap > 0 ? part / 4f : 0, f1 = snap > 0 ? (part + 1) / 4f : 1, fall = snap > 0 ? 1.45f * snap * snap * (1 + 0.25f * (part % 2)) : 0, tilt = snap * (part % 2 * 2 - 1) * 0.7f; int c = snap > 0 ? 4 : 16;
            for (int j = 0; j <= c; j++) { float f = mix(f0, f1, j / (float) c), mid = (f0 + f1) / 2, back = f * L, thick = f < 0.05f ? 0.02f + 1.4f * f : 0.17f * (1 - 0.55f * f) * (1 + 0.22f * sin(f * 21)) + (f > 0.12f && f < 0.20f ? 0.07f : 0), cool = clamp(set * 1.7f - f * 0.7f); link(x0 - back, Math.max(G + 0.08f, ys + tip * (1 - f) * 3 - fall + (f - mid) * L * tilt), 0.04f * sin(f * 9), thick * 1.25f * (1 - 0.6f * smooth((snap - 0.6f) * 2.5f)), (1.02f - 0.35f * f) * (1 - 0.97f * cool), 0.30f + 0.30f * f + 0.70f * cool, first ? smooth((x0 - back - 1.3f) / 1.5f) : 1); }
            rope(m, 8, 0.6f, part * 0.3f, 0.028f);
        }
        if (u < 0) glow(m, x0 - 0.3f, ys, 0, 1.1f, 0.6f); else glow(m, len, 0, 0, 1.7f, 0.55f * (1 - set));
        float end = 1 - smooth((t - dur + 9) / 6);                                // the thread it leaves behind
        for (int k = 0; k < 3; k++) { for (int j = 0; j <= 40; j++) { float f = j / 40f, x = mix(1.3f, Math.min(x0, len) - L * 0.8f, f), age = Math.max(0, w - (x + 2) / 2.0f), y = 0.07f * sin(x * 1.3f + k * 2) - 0.020f * age * age * (1 + 0.35f * sin(x * 1.1f + k * 2)) + (k - 1) * 0.09f, bead = 0.5f + 0.5f * sin(x * 7 + k * 2.1f); m.point(x, Math.max(G + 0.03f, y), 0.10f * sin(x * 1.7f + k * 2.4f), 0.045f * mix(1, 0.2f + 1.5f * bead, smooth(age / 5)), alpha(heat(0.95f - 0.11f * age), x0 > L ? end * smooth(f * 6) * (age > 5 && bead < 0.35f ? 0 : 1) * near(m, x, y, 0) : 0)); } m.ribbon(MELT, false, 4, 0); }
        for (int i = 0; i < 14; i++) { float x = 1.8f + (len - 3) * rnd(i, 91), age = w - (x + 1) / 2.0f, y = -0.05f - 0.05f * age - 0.035f * age * age; if (age > 0) { if (y > G + 0.05f) drop(m, x, y, 0.15f * sin(i * 3), 0.05f, -0.10f - 0.07f * age, 0, 0.055f, 0.95f - 0.06f * age, 1); else clot(m, x, G + 0.01f, 0.15f * sin(i * 3), 0.14f, 0.7f - 0.08f * (age - 5), end, i); } }
        if (u < 0) return;
        spray(m, 9, 5, len - 0.3f, 0.05f, 0, u, 0.13f, 0.30f, 0.08f, G, -0.12f); spray(m, 14, 40, len + 0.4f, 0, 0, u, 0.10f, 0.26f, 0.09f, G, 0.24f);
        for (int s = -1; s <= 1; s += 2) { for (int j = 0; j < 3; j++) for (int i = 0; i <= 12; i++) { float a = i % 12 * TAU / 12, f = j / 2f, q = 0.13f + (0.16f + (s > 0 ? 0.42f : 0.20f) * ease(u / 2.5f)) * f * (0.80f + 0.30f * sin(a * 2 + s) + 0.25f * sin(a * 3 + 1)); knot(len + s * (0.30f + 0.32f * f * (s > 0 ? 1.7f : 0.8f)), q * sin(a) - 0.05f * Math.min(u, 9) * f * f, q * cos(a), i / 4f, 0.2f * f, (1 - 0.3f * f) * (1 - 0.95f * set), 0.2f + 0.3f * f + 0.6f * set); if (j == 2) wear(0.55f); } body(m, 13, 0.025f, s, 0, 1 - snap); } // the collars where it went in and came out
        for (int i = 0; i < 8; i++) { float a = i * 2.39996f, d = 0.16f * Math.min(u, 8) * (0.6f + rnd(i, 92)), y = Math.max(G + 0.06f, 0.05f + (0.16f + 0.16f * rnd(i, 93)) * u - 0.042f * u * u); rock(m, len + (i % 2 == 0 ? d : -0.6f * d), y, d * 0.7f * sin(a), (0.10f + 0.12f * rnd(i, 94)) * (1 - snap), Math.min(u, 9) + i, i % 2 * 4); }
        for (int i = 0; i < 4; i++) { float g = clamp((u - i) / 11); soot(m, len + 0.5f * (i - 1), 0.3f + 1.1f * g, 0.3f * sin(i * 2), 0.3f + 0.6f * g, i + g, 0.36f * sin(PI * g)); }
    }

    // ------------------------------------------------------------------ Volcanic Bomb
    /** A lump as big as a man's chest, heaved. It turns slowly, its skin cracks wider the longer it flies; where it lands the skin cannot hold it: a crown of melt leaps up out of it, falls over, and the broken shell is left standing as a black bowl. */
    private static void bomb(MagicMesh m, float t, float dur, float len) {
        float go = 2.8f, hit = Math.min(dur * 0.5f, 2 + len), u = t - hit, end = smooth((t - dur + 7) / 6.5f), low = G + 0.42f;
        if (u < 0) {
            float w = t - go, f = clamp(w / (hit - go)), R = 0.68f * smooth(t / 2.2f), x, y, z = 0;
            if (w < 0) { hands(5, t); x = (hand[0] + left[0]) / 2 + (first ? 2.6f : 0); y = (hand[1] + left[1]) / 2 + R * 0.95f - (first ? 0.4f : 0); } else { hands(5, go); float hx = (hand[0] + left[0]) / 2 + 0.5f * f + (first ? 2.6f : 0), hy = (hand[1] + left[1]) / 2 + (first ? 0.0f : 0.64f); x = mix(hx, len, f); y = mix(hy, low, f) + (first ? 3.0f : 6.4f) * f * (1 - f); }
            ball(m, x, y, z, R, -0.26f * Math.max(0, w), 0.80f + 0.18f * f, 0.96f - 0.42f * f + (w < 0 ? -0.35f * (1 - smooth(t / 2)) : 0), 14, 8, 1, first ? smooth((x - 0.8f) / 0.9f) * 0.999f + 0.001f : 1); glow(m, x, y, z, 1.7f, 0.26f + 0.3f * f);
            for (int i = 0; i < 18; i++) { float a = i * 0.72f, q = w - a; if (q < 0) break; float g = clamp((q > 0 ? a : 0) / 8), s = clamp((w - a) / (hit - go)), X = mix(0.4f, len, s), Y = mix(0.9f, low, s) + (first ? 3.0f : 6.4f) * s * (1 - s); if (i % 2 == 0) soot(m, X, Y + 0.7f * g, 0.25f * sin(i * 2) * (1 + g), 0.40f + 0.75f * g, i + g, 0.55f * (1 - g) * (first ? smooth((X - 2) / 3) : 1)); else if (g < 0.9f) { float dn = 0.045f * a * a + 0.05f * a; if (Y - dn > G) drop(m, X, Y - dn, 0.3f * sin(i * 1.7f), 0.10f, -0.08f - 0.09f * a, 0, 0.10f, 0.95f - 0.06f * a, 1); } }
            if (w < 0) for (int i = 0; i < 12; i++) { float a = i * 2.39996f + t, q = 1.7f * (1 - t / 3); rock(m, x + q * cos(a), y - 0.4f + 0.5f * q * sin(i), z + q * sin(a), 0.16f, t * 2 + i, i % 4); }
            burnt(m, len, G + 0.012f, 0, 0.9f * f, 0.9f * f, 0.45f * f); return;
        }
        float cold = smooth((u - 7) / 9), up = ease(u / 3.6f), die = smooth((u - 6) / 7), left1 = 1 - end;
        burnt(m, len, G + 0.012f, 0, 4.3f * ease(u / 4), 4.3f * ease(u / 4), 0.85f * left1);
        ball(m, len, G + 0.36f, 0, 0.72f + 0.10f * up, 0.25f, 0.95f * (1 - 0.95f * cold), 0.62f + 0.4f * cold, 14, 5, 0.18f, left1);             // what stays of the shell
        int n = m.some(30, 18);                                                   // the crown
        for (int j = 0; j <= 6; j++) for (int i = 0; i <= n; i++) { float a = i % n * TAU / n, f = j / 6f, tooth = 0.55f + 0.30f * sin(a * 4 + 1) + 0.24f * sin(a * 9 + 2), H = 2.5f * up * (1 - die), q = 0.5f + (1.5f * ease(u / 5) + 1.9f * smooth(u / 11)) * f * (0.75f + 0.35f * tooth) , y = G + 0.05f + H * tooth * sin(Math.min(2.5f, f * (1.7f + 0.9f * smooth((u - 2) / 5)))) + (f == 0 ? 0.2f : 0); knot(len + q * cos(a), y, q * sin(a), i * 6f / n, 0.55f * f - 0.02f * Math.min(u, 9), (1 - 0.30f * f) * (1 - 0.96f * cold), 0.22f + 0.30f * f + 0.10f * smooth(u / 6) + 0.6f * cold); if (j == 6) wear(0.6f - 0.3f * sin(a * 9 + 2)); }
        body(m, n + 1, 0.05f, 1, 0, left1); glow(m, len, G + 0.8f, 0, 4.0f, 0.55f * (1 - smooth(u / 11)));
        spray(m, 22, 9, len, G + 0.6f, 0, u, 0.36f, 0.62f, 0.17f, G + 0.05f, 0);
        for (int i = 0; i < 12; i++) { float a = i * 2.39996f, w = Math.min(u, 9 + 4 * rnd(i, 95)), d = 0.5f + (0.16f + 0.20f * rnd(i, 96)) * w, y = Math.max(G + 0.10f, G + 0.5f + (0.45f + 0.25f * rnd(i, 97)) * u - 0.045f * u * u); rock(m, len + d * cos(a), y, d * sin(a), (0.26f + 0.32f * rnd(i, 98)) * (1 - 0.95f * end), w * 0.6f + i, i % 5 == 0 ? 3 : i % 5 == 1 ? 1 : i % 2 * 4); }
        for (int i = 0; i < 9; i++) { float a = i * 2.39996f + 1, q = 2.4f + 1.5f * rnd(i, 99), w = u - 5 - 3 * rnd(i, 100); if (w > 0) clot(m, len + q * cos(a), G + 0.02f, q * sin(a), (0.25f + 0.25f * rnd(i, 101)) * ease(w / 2), 0.95f - 0.07f * w, left1, i); }
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9, g = clamp((u - 0.5f - 0.4f * (i % 3)) / 20); soot(m, len + (0.8f + 1.4f * g) * cos(a), G + 1.0f + 3.2f * g * (0.7f + 0.3f * (i % 3)), (0.8f + 1.4f * g) * sin(a), 1.1f + 1.8f * g, i + g, 0.75f * sin(PI * g)); }
    }

    // ------------------------------------------------------------------ Ember Splash
    /** What clings to his hand is flung off as one sheet; it stretches, holes open in it, it becomes strings, the strings become drops, and every drop burns its own spot into the grass. */
    private static void splash(MagicMesh m, float t, float dur, float len) {
        float u = t - 1.2f, half = 1.0f, left1 = 1 - smooth((t - dur + 6) / 5.5f); hands(6, t);
        if (t < 3.6f) { float s = smooth(t / 0.8f) * (1 - smooth((t - 2.2f) / 1.4f)); if (!first) ball(m, hand[0], hand[1], hand[2], 0.19f * s + 0.02f, t, 0.95f, 0.25f, 8, 5, 1, 1); glow(m, hand[0], hand[1], hand[2], 0.8f, 0.35f * s); }
        if (u < 0) return;
        int n = 22, rows = 9;
        if (u < 10) { for (int j = 0; j <= rows; j++) for (int i = 0; i <= n; i++) {
            float f = i / (float) n, a = mix(-half, half, f), w = Math.max(0, u - 1.7f * f), g = j / (float) rows, tong = 0.78f + 0.16f * sin(a * 7 + 1) + 0.13f * sin(a * 17 + 2), r1 = 0.7f + (len - 0.7f) * ease(w / 5.5f) * tong, r0 = 0.6f + (len - 1.2f) * tong * smooth((w - 1.0f) / 6), q = mix(r0, r1, g), v = 0.12f + 0.10f * g, y = Math.max(G + 0.04f, -0.10f + (v + 0.03f * sin(a * 9)) * w * (0.4f + g) - 0.052f * w * w * (0.6f + 0.6f * g) + 0.09f * sin(a * 6 + g * 5) + (first ? (0.10f * g - 0.70f * (1 - g)) * smooth(w / 1.5f) * (1 - smooth((w - 3) / 5)) : 0));
            knot(q * cos(a), y, q * sin(a), g * 0.9f - 0.03f * u, f * 3.2f, 1.0f - 0.35f * g * smooth(w / 5) - 0.05f * w, 0.34f - 0.18f * g + 0.06f * w * (1 - g)); wear((w <= 0 ? 0 : 1) * (1 - smooth((w - 0.4f) / 2.6f) * (0.80f + 0.13f * sin(a * 23 + 3 * g))) * (1 - smooth((w - 5) / 3)) * (first ? smooth((q - 1.5f) / 1.3f) : 1)); }
            body(m, n + 1, 0.07f, 1, 0, 1); }
        for (int i = 0; i < 46; i++) {                                            // the rim breaks into drops, each with its string
            float f = (i + 0.5f * rnd(i, 110)) / 46f, a = mix(-half, half, f), w = u - 1.7f * f - 1.4f * rnd(i, 111), q1 = len * (0.45f + 0.62f * rnd(i, 112)), T = 4 + 3.5f * rnd(i, 113); if (w < 0) continue; float g = w / T;
            if (g < 1) { float q = mix(0.9f, q1, g * (1.3f - 0.3f * g)), top = (first ? 0.45f : 0.7f) + 0.5f * rnd(i, 114), y = mix(-0.1f, G + 0.05f, g) + top * 4 * g * (1 - g) * 0.55f, dy = (G + 0.1f + top * 2.2f * (1 - 2 * g)) / T; if (!first || q > 1.6f) drop(m, q * cos(a), y, q * sin(a), q1 / T * 1.9f * cos(a), dy * 1.9f, q1 / T * 1.9f * sin(a), 0.055f + 0.07f * rnd(i, 115), 1 - 0.25f * g, 1); }
            else { float c = w - T, r = (0.10f + 0.20f * rnd(i, 115)) * ease(c / 1.2f); if (i % 3 != 2) clot(m, q1 * cos(a), G + 0.012f, q1 * sin(a), r, 0.95f - 0.075f * c, left1, i); if (i % 3 == 0) soot(m, q1 * cos(a), G + 0.15f + 0.09f * c, q1 * sin(a), 0.10f + 0.03f * c, i, 0.38f * clamp(1 - c / 9)); if (c < 2.5f) glow(m, q1 * cos(a), G + 0.1f, q1 * sin(a), 0.55f, 0.5f * (1 - c / 2.5f)); }
        }
        for (int i = 0; i < 12; i++) { float a = mix(-half, half, rnd(i, 116)), w = u - 1.5f - 2 * rnd(i, 117), y = -0.2f + 0.30f * w - 0.05f * w * w, q = 1.2f + 0.45f * w; if (w > 0 && y > G) rock(m, q * cos(a), y, q * sin(a), (first ? 0.6f : 1) * (0.07f + 0.08f * rnd(i, 118)), w + i, i % 2 * 4); }
    }

    // ------------------------------------------------------------------ Lava Whip
    /** A rope too heavy for a whip: it hangs behind him, rolls over in one great loop and comes down along its whole length. The end breaks the ground. He hauls it home, it cuts a groove, grows stiff, and falls to pieces. */
    private static void whip(MagicMesh m, float t, float dur, float len) {
        hands(7, t); float roll = clamp((t - 2) / 2.6f), u = t - 4.6f, haul = smooth((t - 8) / 7), cold = smooth((t - 10) / 8), end = smooth((t - dur + 7) / 6.5f), sw = roll * 1.45f, x = first ? 0.75f : hand[0], y = first ? -0.55f : hand[1], z = first ? 0.55f : hand[2], step = len * 1.04f * smooth(t / 1.6f + 0.25f) / 30f; int n = 30;
        for (int i = 0; i <= n; i++) {
            float s = i / (float) n, front = mix(-0.09f - 0.20f * (1 - s) * smooth(u / 2), 0, 0), back = 2.55f + 0.9f * s * sin(t * 0.9f + s * 4) * (1 - roll), th = mix(back, front, smooth((sw - s) / 0.34f)), r = (0.075f + 0.085f * sin(PI * Math.min(1, 0.15f + s * 0.95f)) + 0.028f * sin(s * 40)) * (s > 0.93f ? 1.5f - 14 * (s - 0.93f) * 0.9f : 1);
            float X = x, Y = y, Z = z * (1 - smooth(s * 1.6f)); if (u > 0) { float g = smooth(u / 1.6f + 0.4f - 0.5f * s), lie = G + 0.12f; Y = mix(Y, Math.min(Y, mix(y, lie, smooth(s * 3.2f))), g); X -= haul * (len * 0.42f) * smooth(s * 1.4f); Z += haul * 0.55f * sin(s * 9 + 1) * smooth(s * 2) + 0.10f * sin(s * 11) * g; }
            link(X, Math.max(G + 0.11f, Y - 1.3f * end * end * (1 - smooth(s * 3))), Z, Math.max(0.02f, r) * (1 - 0.5f * end), (0.96f - 0.30f * s + 0.18f * sin(s * 25) * s) * (1 - 0.94f * cold), 0.36f + 0.28f * sin(s * 31) * sin(s * 13) + 0.62f * cold, (first ? smooth((X - 0.7f) / 1.1f) : 1) * (end > 0 ? clamp(1.4f - 1.5f * end - 0.6f * (0.5f + 0.5f * sin(s * 44))) : 1));
            x += step * cos(th); y += step * sin(th);
        }
        rope(m, 7, 0.45f, 0, 0.028f); if (!first) glow(m, hand[0], hand[1], hand[2], 0.7f, 0.25f * (1 - cold));
        for (int i = 0; i < 14; i++) { float s = rnd(i, 120), w = (t * 0.9f + i * 1.7f) % 7, X = 1 + (len - 1.5f) * s * (1 - 0.42f * haul), Y = (t < 4 ? 1.7f * sin(PI * s) + 0.2f : G + 0.9f * (1 - s)) - 0.05f * w * w; if (t > 2.6f && t < 14 && Y > G + 0.05f) drop(m, X, Y, 0.05f * i % 0.3f, 0, -0.08f - 0.09f * w, 0, 0.055f, 0.95f - 0.05f * w, 1); }
        if (u < 0) return;
        for (int j = 0; j < 5; j++) for (int i = 0; i <= 20; i++) { float f = i / 20f, X = mix(2.0f, len + 0.2f, f), s = (j - 2) / 2f, wide = (0.20f + 0.22f * f + 0.08f * sin(X * 3)) * smooth(f * 5) * smooth((1 - f) * 8 + 0.2f) * smooth(u / 1.2f + 0.4f); knot(X, G + 0.02f + (j == 1 || j == 3 ? 0.13f * smooth(u / 2) : 0) * smooth(f * 5), 0.10f * sin(X * 1.3f) + s * wide * 1.4f, X * 0.3f, s * 0.18f, (j == 2 ? 0.92f : 0.45f) * (1 - 0.95f * smooth((u - 3) / 9)), j == 2 ? 0.25f + 0.7f * smooth((u - 3) / 9) : 0.85f); } body(m, 21, 0.025f, -1, 0, 1 - end); // the groove
        burnt(m, len * 0.55f, G + 0.01f, 0, len * 0.5f, 0.7f, 0.65f * (1 - end)); burnt(m, len, G + 0.014f, 0, 1.5f * ease(u / 3), 1.5f * ease(u / 3), 0.8f * (1 - end));
        glow(m, len, G + 0.4f, 0, 2.0f, 0.6f * (1 - smooth(u / 6))); spray(m, 18, 60, len, G + 0.2f, 0, u, 0.20f, 0.50f, 0.12f, G + 0.04f, 0.02f);
        for (int k = 0; k < 2; k++) spray(m, 6, 80 + k * 9, len * (0.40f + 0.28f * k), G + 0.15f, 0, u + 0.4f - 0.3f * k, 0.10f, 0.30f, 0.08f, G + 0.04f, 0);
        for (int i = 0; i < 12; i++) { float a = i * 2.39996f, w = Math.min(u, 9), d = (0.08f + 0.14f * rnd(i, 121)) * w, Y = Math.max(G + 0.08f, G + 0.1f + (0.34f + 0.2f * rnd(i, 122)) * u - 0.045f * u * u); rock(m, len + d * cos(a), Y, d * sin(a), (0.18f + 0.2f * rnd(i, 123)) * (1 - end), w + i, i % 3 == 0 ? 5 : i % 3 == 1 ? 0 : 1); }
        for (int i = 0; i < 6; i++) { float g = clamp((u - 0.6f * i) / 13); soot(m, len - 0.9f * i, G + 0.3f + 1.4f * g, 0.3f * sin(i * 2), 0.35f + 0.8f * g, i + g, 0.40f * sin(PI * g)); }
    }

    // ------------------------------------------------------------------ Molten Stride
    static float stride(float t) { return ease((t - 1.2f) / 5.4f); }
    /** Melt runs out under his soles and he rides on it: a bow wave left and right of his shins, a black skin that shuts behind him and breaks up into floes. Where he brakes the wave goes on without him and sets as it stands. */
    private static void slide(MagicMesh m, float t, float dur, float len) {
        final float G = -0.98f;      // a dash is measured one block over the ground, not from the hand
        boolean here = Math.abs(m.eye(0) - len) < 1.6f && Math.abs(m.eye(1) - 0.14f) < 0.6f && Math.abs(m.eye(2)) < 0.6f; float go = here ? 1 : stride(t), at = len * go, end = smooth((t - dur + 7) / 6.5f), run = clamp((t - 1.2f) / 5.4f), fast = sin(PI * Math.min(0.74f, run * 0.92f + 0.05f)) * (1 - smooth((t - 7) / 3)); first = Math.abs(m.eye(0) - at) < 1.6f && Math.abs(m.eye(1) - 0.14f) < 0.6f && Math.abs(m.eye(2)) < 0.6f; int n = 22;
        burnt(m, at * 0.5f, G + 0.01f, 0, at * 0.5f + 0.9f, 1.25f, 0.8f * smooth(t) * (1 - end));
        for (int j = 0; j < 7; j++) for (int i = 0; i <= n; i++) { float f = i / (float) n, x = mix(-0.45f, at + (first ? 3.9f : 0.75f), f), s = (j - 3) / 3f, age = Math.max(0, t - 1.2f - 5.4f * (1 - (float) Math.pow(Math.max(0.0001f, 1 - clamp(x / len)), 0.33f))), wide = (0.62f + 0.14f * sin(x * 2.3f) + 0.10f * sin(x * 5.1f + s)) * smooth(f * 6 + 0.1f) * smooth((1 - f) * 9 + 0.15f) * smooth(t / 1.2f), cool = smooth((age - 1.5f) / 7), break1 = smooth((age - 7) / 6);
            knot(x, G + 0.03f + (Math.abs(s) > 0.9f ? 0 : 0.10f + 0.05f * sin(x * 4 + s * 3)) * (1 + 0.6f * break1 * sin(x * 7 + s * 5)), 0.22f * sin(PI * 2 * x / len) + s * wide, x * 0.33f, s * 0.24f, (0.98f - 0.4f * s * s) * (1 - 0.93f * cool), 0.05f + 0.35f * s * s + 0.90f * cool - 0.35f * break1 * (1 - cool)); if (j == 0 || j == 6) wear(0.7f); } body(m, n + 1, 0.035f, -1, 0, 1 - end);
        if (here) fast = Math.max(fast, smooth((t + 0.6f) / 1.4f) * (1 - smooth((t - 7) / 3))); float brake = smooth((t - 5.6f) / 3), set = smooth((t - 9) / 6), high = 0.95f * Math.max(fast, brake * 0.9f) * (1 - 0.35f * set);
        if (t > 0.8f || here) for (int side = -1; side <= 1; side += 2) {                   // the two wings of the bow wave
            for (int j = 0; j <= 5; j++) for (int i = 0; i <= 13; i++) { float f = i / 13f, g = j / 5f, back = 2.9f * f * smooth((t - (here ? -2 : 0.8f)) / 3) * (1 - 0.4f * brake), x = at + 0.55f + 0.5f * brake - back, y = high * (0.35f + 0.65f * sin(PI * Math.min(1, 0.22f + 0.85f * f))) * (0.85f + 0.20f * sin(f * 11 + side) + 0.06f * sin(f * 23)), b = g * 2.1f, o = 0.30f + 0.62f * f + 0.55f * (1 - cos(b)) * y; float yy = G + 0.04f + y * sin(b * 0.95f); if (first) { x += 3.4f; o += 0.65f - 0.25f * f; yy = G + 0.04f + 1.15f * y * sin(b * 0.95f); }
                knot(x - 0.35f * g * f, yy, side * o + 0.22f * sin(PI * 2 * clamp(x / len)), f * 1.1f - 0.03f * t, g * 0.40f, (1 - 0.32f * g) * (1 - 0.95f * set), 0.12f + 0.30f * g + 0.25f * f + 0.6f * set); wear((j == 5 ? 0.45f + 0.25f * sin(f * 40) : 1) * smooth((1 - f) * 5)); } body(m, 14, 0.03f, side, 0, (1 - end) * (here ? 1 : smooth((t - 0.8f) * 1.5f))); }
        for (int i = 0; i < 26; i++) { float born = 1.2f + 6.2f * rnd(i, 130), w = t - born, s = i % 2 * 2 - 1, x = len * stride(born) - 0.3f + 0.10f * w, y = G + 0.2f + (0.26f + 0.24f * rnd(i, 131)) * w - 0.044f * w * w; if (w < 0) continue; if (y > G + 0.04f) drop(m, x, y, s * (0.5f + (0.09f + 0.10f * rnd(i, 132)) * w), 0.1f, (0.36f - 0.088f * w) * 1.5f, s * 0.28f, 0.05f + 0.07f * rnd(i, 133), 0.98f - 0.05f * w, 1); }
        for (int i = 0; i < 10; i++) { float x = len * (i + 0.5f) / 10f, w = t - 5 - 0.6f * i; if (w < 0) continue; rock(m, x, G + 0.10f + 0.10f * Math.abs(sin(w * 0.5f)) * (1 - smooth(w / 9)), (i % 2 * 2 - 1) * (0.25f + 0.4f * rnd(i, 134)), (0.16f + 0.16f * rnd(i, 135)) * smooth(w / 2) * (1 - end), 0.2f * sin(w * 0.4f) + i, i % 2 * 4); }
        if (!first) glow(m, at + 0.2f, G + 0.3f, 0, 1.5f, 0.5f * fast); for (int i = 0; i < 7; i++) { float x = at - 0.8f - 0.8f * i, g = clamp((t - 2 - 0.6f * (7 - i)) / 12); if (x > 0) soot(m, x, G + 0.35f + 0.9f * g, 0.4f * sin(i * 2), 0.25f + 0.6f * g, i + g, 0.36f * sin(PI * g)); }
    }

    // ------------------------------------------------------------------ Lava Flow
    /** It does not run, it is pushed: toe after toe breaks out of the skin of the one before, and under the skin a bulge travels to the front and tears it open. What is on its way stands knee-deep in it. Then it wrinkles like cloth and is rock. */
    private static void flow(MagicMesh m, float t, float dur, float len) {
        float u = Math.max(0, t - 1.2f), cold = smooth((t - 20) / 14), end = smooth((t - dur + 7) / 6.5f), front = 1.3f + (len - 1.3f) * (0.80f * ease(u / 9) + 0.20f * smooth(u / 18)); int n = 26, w = 9;
        burnt(m, 0.8f + front * 0.5f, G + 0.01f, 0, front * 0.52f, 2.6f * ease(u / 6), 0.8f * (1 - end));
        if (t < 3) for (int i = 0; i < 12; i++) { float a = i * 2.4f; rock(m, 1.6f + 0.5f * cos(a), G + 0.1f + 0.32f * t * rnd(i, 160) + 0.1f * t, 0.9f * sin(a), 0.14f + 0.12f * rnd(i, 161), t + i, i % 2 * 5); }
        for (int j = 0; j <= w; j++) for (int i = 0; i <= n; i++) {
            float f = i / (float) n, x = 0.9f + (front - 0.9f) * f, s = 2f * j / w - 1, S = Math.signum(s), late = Math.max(0, u - x / len * 9), toe = 1 + 0.20f * sin(x * 1.3f + S * 2) + 0.15f * sin(x * 2.9f + S) + 0.08f * sin(x * 6.1f - S * 2), wide = (0.75f + 1.45f * smooth(x / 7)) * toe * (0.45f + 0.55f * smooth(late / 5)) * (0.12f + 0.88f * (float) Math.sqrt(clamp((1 - f) * 5)));
            float hump = (float) Math.sqrt(Math.max(0, 1 - Math.pow(Math.abs(s), 3))), beat = 0; for (int k = 0; k < 3; k++) { float g = (x - (u - 3 - 6 * k) * 1.25f) / 0.9f; beat += (float) Math.exp(-g * g) * (u > 3 + 6 * k ? 1 : 0); } beat *= 1 - cold;
            float fold = sin((x + 0.8f * s * s) * 5.5f + 0.7f * sin(x)) * 0.075f * smooth(late / 6) * (1 - 0.5f * s * s), y = hump * ((0.42f + 0.18f * smooth(x / 6)) * smooth(f * 6) * (0.35f + 0.65f * (float) Math.sqrt(clamp((1 - f) * 7))) + 0.24f * beat) + fold;
            knot(x + 0.25f * (1 - s * s) * smooth((f - 0.8f) * 5), G + Math.max(0.02f, y), 0.35f * sin(x * 0.55f) * smooth(x / 5) + s * wide, x * 0.34f - 0.02f * u * (1 - cold), s * wide * 0.32f, (0.95f - 0.30f * smooth(late / 7) + 0.3f * beat + 0.25f * smooth((f - 0.88f) * 9)) * (1 - 0.95f * cold), 0.28f + 0.50f * smooth(late / 7) - 0.45f * beat - 0.30f * smooth((f - 0.88f) * 9) * (1 - cold) + 0.45f * cold); if (first) wear(smooth((x - 1.2f) * 1.2f));
        }
        body(m, n + 1, 0.05f, -1, 0, 1 - end);
        for (int k = 0; k < 11; k++) {                                            // toes that break out at the edge
            float x = 2.6f + (len - 2.8f) * k / 10f, w0 = u - x / len * 9 - 1.5f - 2 * rnd(k, 162), S = k % 2 * 2 - 1, g = ease(w0 / 6); if (w0 <= 0) continue; float z = 0.35f * sin(x * 0.55f) * smooth(x / 5) + S * (0.75f + 1.30f * smooth(x / 7)) * (0.75f + 0.35f * g), r = (0.42f + 0.32f * rnd(k, 163)) * g, c = clamp(cold + smooth((w0 - 8) / 9));
            for (int j = 0; j <= 5; j++) for (int i = 0; i <= 10; i++) { float a = i % 10 * TAU / 10, b = j / 5f * PI / 2, q = r * cos(b) * (1 + 0.10f * sin(a * 3 + k)); knot(x + q * 1.15f * cos(a), G + 0.02f + 0.60f * r * sin(b) * (1 + 0.10f * sin(a * 2 + b * 6)), z + q * sin(a), i * 0.2f + k * 0.3f, j * 0.10f, (1 - 0.3f * g) * (1 - 0.95f * c), 0.18f + 0.45f * g * sin(b) + 0.6f * c); } body(m, 11, 0.035f, -1, 0, 1 - end);
        }
        for (int k = 0; k < 4; k++) glow(m, front * (0.35f + 0.22f * k), G + 0.5f, 0, 1.9f, 0.26f * (1 - cold) * smooth(u / 3));
        for (int i = 0; i < 16; i++) { float x = 2 + (front - 2) * rnd(i, 164), g = frac(t * 0.035f + i * 0.31f); soot(m, x, G + 0.6f + 1.7f * g, 1.5f * sin(i * 2), 0.35f + 0.7f * g, i + g, (0.25f + 0.25f * cold) * sin(PI * g) * smooth(u / 5) * (1 - end)); }
        for (int i = 0; i < 9; i++) { float a = 0.07f * t + i * 0.7f, x = Math.min(front - 0.4f, 1.8f + 1.35f * i), up = smooth((u - x / len * 9) / 2); if (up > 0) rock(m, x, G + 0.50f + 0.05f * sin(a), 0.9f * sin(i * 2.2f), (0.26f + 0.2f * rnd(i, 165)) * up * (1 - end), 0.3f * sin(a) + i, i % 3 == 0 ? 5 : i % 3); }
        if (u > 0 && u < 14) spray(m, 12, 170, front, G + 0.3f, 0, u % 5, 0.10f, 0.26f, 0.09f, G + 0.04f, 0.10f);
    }

    // ------------------------------------------------------------------ Pyroclastic Surge
    /** One billow of ash: heavy, round, lumped like a cauliflower, grey on its back and red where it touches the ground. */
    private static void puff(MagicMesh m, float x, float y, float z, float rx, float ry, float roll, float hot, float left, int seed) {
        float e = left * smooth((len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - rx - 0.35f) * 1.2f); if (e < 0.04f || rx < 0.05f) return; int n = 10, rows = 6;
        for (int j = 0; j <= rows; j++) for (int i = 0; i <= n; i++) {
            float a = i % n * TAU / n, b = mix(-0.5f, PI / 2, j / (float) rows), k = 1 + 0.13f * sin(a * 3 + seed + roll) * cos(b) + 0.09f * sin(a * 5 - roll * 2 + b * 4), X = rx * k * cos(b) * cos(a), Y = ry * k * sin(b), Z = rx * k * cos(b) * sin(a), lit = clamp(0.36f + 0.46f * sin(b) - 0.20f * cos(b) * cos(a) + 0.16f * cos(b) * sin(a) + 0.5f * (k - 1));
            m.node(x + X, Math.max(G + 0.02f, y + Y), z + Z, i * 2f / n + seed * 0.37f, b * 0.42f - roll * 0.16f, alpha(blend(blend(0xFF383236, 0xFFE4DAD0, lit), 0xFFFF6420, hot * clamp(0.75f - 1.2f * sin(b))), e * (1 - 0.25f * smooth(1 - lit * 2))));
        }
        m.net(ASH, false, n + 1);
    }
    /** A slope that lets go. It does not rise, it falls forward: a low front of rolling ash, faster than a man, glowing underneath. It is past before one can turn; behind it everything lies grey. */
    private static void surge(MagicMesh m, float t, float dur, float len) {
        float u = Math.max(0, t - 1.0f), run = ease(u / 8), end = smooth((t - dur + 13) / 12), thin = smooth((u - 6) / 9), half = 1.12f; if (u <= 0) return;
        float q = 1.2f + (len - 0.9f) * run; int n = 20;
        for (int j = 0; j < 5; j++) for (int i = 0; i <= n; i++) { float a = mix(-half - 0.1f, half + 0.1f, i / (float) n), f = j / 4f, d = mix(0.9f, q + 0.4f, f) * (1 + 0.05f * sin(a * 9) * f); m.node(d * cos(a), G + 0.015f, d * sin(a), 0.5f, 0.5f, alpha(blend(BURNT, 0xFF5E5753, 0.6f * thin), (j == 0 || j == 4 || i == 0 || i == n ? 0 : 0.80f) * (1 - smooth((t - dur + 6) / 6)))); } m.net(SOFT, false, n + 1); // what it leaves: grey ground
        int c0 = 34, rows0 = 8; float tall = (0.55f + 0.50f * smooth(u / 4)) * (1 - 0.72f * thin), deep = 0.8f + 2.6f * run; // the front: one mass, no gaps, its brow hangs over
        for (int j = 0; j <= rows0; j++) for (int i = 0; i <= c0; i++) {
            float a = mix(-half - 0.06f, half + 0.06f, i / (float) c0), g = j / (float) rows0, roll = u * 0.9f, side = (float) Math.sqrt(clamp((1 - Math.abs(2f * i / c0 - 1)) * 5)), lump = 0.5f * sin(a * 11 + 1.3f * sin(g * 5 + roll)) + 0.3f * sin(a * 23 - roll + g * 7) + 0.2f * sin(g * 13 - roll * 1.7f + a * 5), low = g < 0.45f ? g / 0.45f : 1 - (g - 0.45f) / 0.55f;
            float x = g < 0.45f ? q - 0.10f + 0.42f * sin(low * 2.4f) : q - 0.05f - deep * (g - 0.45f) / 0.55f, d = Math.max(0.7f, x + 0.26f * lump * (0.4f + low) + 0.35f * sin(a * 4 + 2)), y = tall * side * (float) Math.pow(low, 0.6) * (1 + 0.42f * lump), lit = clamp(0.30f + 0.42f * low * (g < 0.45f ? 0.8f : 1) + 0.38f * lump + 0.12f * sin(a)), see = (j == rows0 ? 0.25f : 1) * (first && Math.abs(a) < 0.5f ? smooth((d - 2.2f) / 1.5f) : first ? smooth(d - 1.2f) : 1);
            m.node(d * cos(a), G + Math.max(0.015f, y), d * sin(a), i * 0.20f, g * 1.3f - u * 0.10f, alpha(blend(blend(0xFF383236, 0xFFE4DAD0, lit), 0xFFFF6420, g < 0.45f ? (1 - thin) * clamp(0.95f - 1.5f * low - 0.6f * lump) : 0), see * (1 - 0.70f * smooth((thin - 0.25f) / 0.75f)) * (1 - end)));
        }
        m.net(ASH, false, c0 + 1);
        for (int row = 0; row < 3; row++) for (int k = 0, c = row == 0 ? 8 : row == 1 ? 7 : 5; k < c; k++) {
            int s = k + row * 13; float a = mix(-half, half, (k + 0.5f) / c) + 0.07f * sin(s * 2.3f), late = row * 1.3f + 0.7f * rnd(s, 180), w = u - late; if (w <= 0) continue; float r1 = (0.8f + (len - 1.7f - 1.2f * row) * ease(w / 8)) * (0.92f + 0.14f * rnd(s, 181)), big = (0.70f + 0.45f * rnd(s, 182)) * (0.45f + 0.55f * smooth(w / 5)) * (1 + 0.45f * thin), keep = smooth((r1 / q - 0.42f) * 5), low = (row == 0 ? 0.80f : 0.95f) * (1 - 0.55f * thin) * (1 + 0.14f * sin(t * 0.8f + s)), away = first ? smooth((r1 - 2.0f) / 1.8f) : 1;
            big *= keep; puff(m, r1 * cos(a), G + 0.22f * big, r1 * sin(a), big, big * low, 0.75f * w * (1 - 0.5f * run) + s, (row == 0 ? 0.95f : 0.6f) * (1 - thin), (1 - 0.70f * smooth((thin - 0.25f) / 0.75f)) * (1 - end) * (first && Math.abs(a) < 0.45f ? away : first ? smooth((r1 - 1.1f) / 0.7f) : 1), s);
        }
        for (int i = 0, c = m.some(26, 12); i < c; i++) { float a = mix(-half, half, rnd(i, 183)), w = u - 3 * rnd(i, 184); if (w < 0) continue; float d = (len - 0.6f) * ease(w / 8) * (0.55f + 0.5f * rnd(i, 185)), g = w / 16; if (g < 1 && (!first || d > 3)) soot(m, d * cos(a), G + 0.6f + 0.8f * g, d * sin(a), 0.45f + 1.0f * g, i + g, 0.50f * (1 - g)); }
        for (int i = 0; i < 34; i++) { float a = mix(-half, half, frac(i * 0.618f)), w = (u * (0.8f + 0.4f * rnd(i, 186)) + i * 0.37f) % 9, d = 1.2f + (len - 1) * ease(w / 8), y = G + 0.15f + 0.8f * rnd(i, 187) + 0.03f * w; if (u < 14 && w < u) m.streak(SOFT, false, d * cos(a), y, d * sin(a), (0.8f - 0.07f * w) * cos(a), 0.05f, (0.8f - 0.07f * w) * sin(a), 0.025f + 0.03f * rnd(i, 188), alpha(i % 3 == 0 ? EMBER : 0xFFB9AEA6, 0), alpha(i % 3 == 0 ? 0xFFFFA040 : 0xFF8D8480, 0.9f * near(m, d * cos(a), y, d * sin(a)))); } // hot air tears grains along
        for (int i = 0; i < 16; i++) { float a = mix(-half, half, (i + 0.5f) / 16), w = u - 1.2f * rnd(i, 189), d = Math.min(len + 1, 1 + (len - 1) * ease(w / 8) + 0.4f), y = G + 0.10f + Math.abs(sin(w * 0.8f + i)) * 0.75f * (1 - smooth(w / 13)); if (w > 0 && (!first || d > 3)) rock(m, d * cos(a), y, d * sin(a), (0.15f + 0.24f * rnd(i, 190)) * (1 - end), Math.min(w, 13) * 0.8f + i, i % 4 == 0 ? 1 : i % 3 == 0 ? 0 : 2); }
        for (int k = -2; k <= 2; k++) glow(m, q * cos(k * 0.5f), G + 0.2f, q * sin(k * 0.5f), 1.7f, 0.38f * (1 - thin));
        if (first && u < 9) for (int i = 0; i < 14; i++) { float s = i % 2 * 2 - 1, g = frac(u * 0.13f + i * 0.17f), x = 0.6f + 2.6f * g; soot(m, x, -0.55f + 0.12f * (i % 5) - 0.25f * g, s * (1.05f + 0.55f * g + 0.08f * (i % 3)), 0.24f + 0.25f * g, i + g, 0.85f * sin(PI * g) * (1 - smooth((u - 5) / 4))); } // left and right it shoots past him
    }

    // ------------------------------------------------------------------ Magma Geyser
    /** Pressure: it holds its breath, spits, holds, spits higher, and the third time it goes up like a mast. What falls back sticks where it lands and builds the black chimney it leaves behind. */
    private static void geyser(MagicMesh m, float t, float dur, float r) {
        float cold = smooth((t - 24) / 9), end = smooth((t - dur + 7) / 6.5f), wall = 0; for (int k = 0; k < 3; k++) wall += smooth((t - 4 - 7 * k) / 6) / 3;
        burnt(m, 0, 0.012f, 0, r * 0.95f * ease(t / 4), r * 0.95f * ease(t / 4), 0.8f * (1 - end));
        for (int j = 0; j <= 7; j++) for (int i = 0; i <= 16; i++) { float a = i % 16 * TAU / 16, f = j / 7f, H = 0.25f + 1.25f * wall, step = 0.07f * sin(f * 19 + a * 2), q = f < 0.72f ? mix(1.75f, 0.62f, (float) Math.pow(f / 0.72f, 0.65f)) * (0.35f + 0.65f * smooth(t / 5)) * (1 + 0.09f * sin(a * 4 + f * 8) + step) : mix(0.60f, 0.34f, (f - 0.72f) / 0.28f), y = f < 0.72f ? H * f / 0.72f * (1 + 0.13f * sin(a * 3 + 1)) : H * (1 - 0.6f * (f - 0.72f) / 0.28f); knot(q * cos(a), Math.max(0.02f, y), q * sin(a), i * 4f / 16, f * 0.75f, (0.55f + 0.45f * smooth((f - 0.6f) * 4)) * (1 - 0.95f * cold), f < 0.7f ? 0.66f + 0.12f * sin(a * 3 + j) + 0.3f * cold : 0.08f + 0.9f * cold); } fold = 6; stemX = stemZ = 0; body(m, 17, 0.05f, -1, 0, 1 - end); // the chimney of its own spatter
        float H0 = 0.25f + 1.25f * wall;
        for (int k = 0; k < 3; k++) {
            float w = t - 0.4f - 7 * k, top = 3.7f + 2.2f * k, up = ease((w + 0.8f) / 2.6f), down = smooth((w - 5.5f) / 4); if (w < 0 || down >= 1) continue; int c = 12, rows = 9;
            for (int j = 0; j <= rows; j++) for (int i = 0; i <= c; i++) { float a = i % c * TAU / c, f = j / (float) rows, tongue = 0.82f + 0.12f * sin(a * 3 + k) + 0.07f * sin(a * 5 + 2 * k), h = mix(H0 * 0.55f, H0 + top * up * mix(1, tongue, smooth((f - 0.45f) * 2)), f), pinch = 0.46f + 0.08f * k + 0.09f * sin(f * 12 - t * 1.4f + a) + 0.22f * f * f + 0.55f * smooth((f - 0.72f) * 3.5f) * smooth(w / 5); h -= down * f * top * 0.35f + 0.55f * smooth((f - 0.82f) * 5) * smooth((w - 2) / 4); knot(pinch * cos(a + f * 0.5f), h, pinch * sin(a + f * 0.5f), i * 2f / c, f * (1 + 0.5f * k) - 0.16f * t, 1.02f - 0.35f * f, 0.10f + 0.26f * f + 0.2f * down); wear((1 - down * (0.4f + 0.7f * f)) * (j == rows ? 0.35f : j == rows - 1 ? 0.8f : 1)); }
            body(m, c + 1, 0.035f, -1, 0, 1);
            spray(m, 13 + 5 * k, 200 + 30 * k, 0, H0 + top * 0.55f, 0, w, 0.16f + 0.03f * k, 0.42f + 0.08f * k, 0.13f, 0.08f, 0); glow(m, 0, H0 + top * 0.4f, 0, 2.2f + 0.6f * k, 0.45f * (1 - down));
        }
        for (int i = 0; i < 20; i++) { int k = i % 3; float w = t - 9 - 7 * k * 0.9f - 4 * rnd(i, 191), a = i * 2.39996f, q = 1.3f + (r - 1.2f) * rnd(i, 192); if (w > 0) clot(m, q * cos(a), 0.012f, q * sin(a), (0.16f + 0.26f * rnd(i, 193)) * ease(w / 1.5f), 1 - 0.09f * w, 1 - end, i); }
        for (int i = 0; i < 12; i++) { float a = i * 2.39996f, d = 0.7f + (0.13f + 0.10f * rnd(i, 194)) * Math.min(t, 13), y = Math.max(0.10f, 0.1f + (0.50f + 0.25f * rnd(i, 195)) * t - 0.045f * t * t); rock(m, d * cos(a), y, d * sin(a), (0.2f + 0.25f * rnd(i, 196)) * (1 - end), Math.min(t, 13) * 0.6f + i, i % 3 == 0 ? 5 : i % 3 == 1 ? 0 : 1); }
        for (int i = 0; i < 10; i++) { float g = clamp((t - 8 - 1.6f * i) / 14), a = i * 2.4f; soot(m, (0.3f + 0.8f * g) * cos(a), H0 + 0.6f + 3.4f * g, (0.3f + 0.8f * g) * sin(a), 0.5f + 1.1f * g, i + g, 0.62f * sin(PI * g)); }
    }

    // ------------------------------------------------------------------ Slag Shower
    /** Dross, shovelled: one wide scoop out of the ground, and five lumps leave it, no two alike, each with its tail of sparks and scale. Each lands for itself, flat and ugly, and spits once more. */
    private static void slag(MagicMesh m, float t, float dur, float len) {
        float go = 2.2f, end = smooth((t - dur + 6) / 5.5f); hands(13, t);
        if (t < 5) for (int i = 0; i < 16; i++) { float a = i * 2.4f, w = Math.max(0, t - 0.8f); rock(m, 0.9f + (0.20f + 0.1f * rnd(i, 200)) * w, Math.max(G + 0.08f, G + 0.1f + (0.45f + 0.2f * rnd(i, 201)) * w - 0.06f * w * w), 0.8f * sin(a) + 0.05f * w * sin(a), (0.10f + 0.14f * rnd(i, 202)) * smooth((5 - t) / 2), t + i, i % 3 == 0 ? 5 : i % 3); }
        if (t < go) { float s = smooth(t / 1.6f), x = Math.max(0.75f, (hand[0] + left[0]) / 2 + 0.55f), y = Math.min(-0.45f, (hand[1] + left[1]) / 2 - 0.2f), z = (hand[2] + left[2]) / 2; for (int k = 0; k < 5; k++) ball(m, x + 0.16f * cos(k * 2.4f) + (first ? 0.9f : 0), y + 0.10f * sin(k * 3), z + (k - 2) * 0.20f, (0.15f + 0.05f * (k % 3)) * s, k + t * 0.3f, 0.95f, 0.45f, 8, 5, 1, 1); glow(m, x, y, z, 1.2f, 0.4f * s); }
        for (int k = 0; k < 5; k++) {
            float a = (k - 2) * 0.14f, spd = 1.8f, L = len / cos(a) * (0.86f + 0.07f * ((k * 2) % 5)), hit = go + L / spd, u = t - hit, w = t - go - 0.25f * (k % 3), big = 0.24f + 0.06f * ((k * 3) % 4), ca = cos(a), sa = sin(a); if (w < 0) continue;
            if (u < 0) { float d = Math.min(L, 0.95f + spd * w * (L - 0.95f) / L), f = d / L, y = mix(-0.15f, G + 0.15f, f * f) + 0.9f * f * (1 - f) * (1 + 0.4f * (k % 2)); ball(m, d * ca, y, d * sa, big, 0.8f * w * (k % 2 * 2 - 1) + k, 0.92f - 0.03f * w, 0.42f + 0.05f * k, 9, 6, 1, first ? smooth((d - 1.6f) / 1.8f) : 1); glow(m, d * ca, y, d * sa, 0.9f, 0.4f);
                for (int j = 0; j <= 7; j++) { float b = Math.max(0.8f, d - 0.42f * j), g = b / L; m.point(b * ca, mix(-0.15f, G + 0.15f, g * g) + 0.9f * g * (1 - g) * (1 + 0.4f * (k % 2)) + 0.05f * sin(j * 2 + t), b * sa, big * 0.8f * (1 - j / 7f) * (0.8f + 0.3f * sin(j * 3 + k)), alpha(heat(0.95f - 0.09f * j), (1 - j / 8f) * (first ? smooth((b - 2.5f) / 2) : 1))); } m.ribbon(MELT, false, 2, -0.2f * t); }
            else { float c = smooth((u - 2) / 8), X = L * ca, Z = L * sa, sp = ease(u / 1.8f); burnt(m, X, G + 0.012f, Z, 1.1f * sp, 1.0f * sp, 0.8f * (1 - end));
                for (int j = 0; j <= 4; j++) for (int i = 0; i <= 11; i++) { float b = i % 11 * TAU / 11, f = j / 4f, q = (0.30f + 1.7f * big * sp) * f * (1 + 0.28f * sin(b * 3 + k * 2) + 0.18f * sin(b * 5 + k)); knot(X + q * cos(b) * 1.2f, G + 0.02f + (0.75f * big + 0.3f * sin(PI * clamp(u / 4))) * (1 - f * f) * (1 + 0.3f * sin(b * 4 + f * 5)), Z + q * sin(b), i * 2f / 11, f * 0.3f + k * 0.2f, (1 - 0.35f * f) * (1 - 0.95f * c), 0.35f + 0.2f * f + 0.55f * c); if (j == 4) wear(0.7f); } body(m, 12, 0.035f, 1, 0, 1 - end);
                spray(m, 9, 210 + 11 * k, X, G + 0.2f, Z, u, 0.17f, 0.42f, 0.09f, G + 0.04f, 0.03f * k); glow(m, X, G + 0.3f, Z, 1.3f, 0.5f * (1 - smooth(u / 5)));
                for (int i = 0; i < 4; i++) { float b = i * 1.7f + k, v = 0.10f + 0.08f * rnd(i + k * 5, 203), y = Math.max(G + 0.07f, G + 0.2f + 0.40f * u - 0.05f * u * u); rock(m, X + v * Math.min(u, 9) * cos(b), y, Z + v * Math.min(u, 9) * sin(b), (0.14f + 0.12f * rnd(i + k, 204)) * (1 - end), Math.min(u, 9) + i, i % 2 * 4 + (i == 2 ? 1 : 0)); } soot(m, X, G + 0.4f + 0.10f * u, Z, 0.35f + 0.07f * u, k + u * 0.05f, 0.45f * smooth(u / 2) * (1 - smooth((u - 5) / 8))); }
            for (int i = 0; i < 5; i++) { float b = (k * 5 + i) * 1.7f, s = (i + 0.6f) / 5.5f, x = L * s, q = w - x / spd, y = mix(-0.15f, G + 0.15f, s * s) + 0.9f * s * (1 - s) - 0.055f * q * q; if (q > 0 && y > G + 0.05f && (!first || x > 1.5f)) rock(m, x * ca, y, x * sa + 0.05f * q * sin(b), 0.09f + 0.05f * rnd(i, 205), q + b, i % 2 * 3); }
        }
    }

    // ------------------------------------------------------------------ Molten Fist
    /** The fist of the melt: four fingers rolled in, a thumb laid over them, the back of the hand under plates. (x, y, z) = the middle of the hand, it strikes along +x. */
    private static void knuckles(MagicMesh m, float x, float y, float z, float s, float hot, float hard, float left, float open) {
        for (int k = 0; k < 4; k++) { float o = (k - 1.5f) * 0.47f * s, big = s * (k == 1 || k == 2 ? 0.29f : 0.25f), high = (k == 1 || k == 2 ? 0.06f : 0) * s; for (int j = 0; j <= 7; j++) { float a = mix(2.3f, -2.5f, j / 7f) * (1 - 0.45f * open); link(x + s * (0.34f + 0.36f * cos(a) - (j == 0 ? 0.25f : 0)), y + high + s * 0.40f * sin(a) + (j == 0 ? 0.05f : 0) * s, z + o * (1 + 0.5f * open), big * (j == 7 ? 0.45f : j == 0 ? 0.8f : 1.04f - 0.10f * (j % 3 == 1 ? 1 : 0)), hot - 0.12f * sin(a), hard + 0.22f * sin(a), left); } rope(m, 7, 0.55f / s, k * 0.3f, 0.05f * s); }
        for (int j = 0; j <= 5; j++) { float f = j / 5f; link(x + s * (0.05f + 0.62f * f), y - s * (0.10f + 0.40f * sin(f * 2.2f)), z - s * (0.95f - 0.75f * f), s * (0.27f - 0.05f * f), hot, hard, left); } rope(m, 7, 0.55f / s, 0.5f, 0.05f * s);
        for (int j = 0; j <= 7; j++) for (int i = 0; i <= 12; i++) { float a = i % 12 * TAU / 12, f = j == 7 ? 1.33f : j == 6 ? 1.28f : j / 5f, q = s * (j == 7 ? 0.03f : j == 6 ? 0.50f : f < 0.2f ? 0.30f + 2.4f * f : 0.78f - 0.02f * j), c = cos(a), d = sin(a); knot(x + s * (0.45f - (first ? 0.62f : 1.35f) * f), y + q * (f > 0.6f ? 0.70f : 0.62f) * c * (1 - 0.35f * smooth((f - 0.5f) * 2)), z + q * 1.15f * d * (1 - 0.45f * smooth((f - 0.45f) * 2)), i / 6f, f * 0.8f, hot - 0.15f * c, hard + 0.10f + 0.28f * c + 0.1f * sin(a * 3) + 0.42f * smooth((f - 0.45f) * 2)); } body(m, 13, 0.06f * s, -1, 0, left); // palm, back of the hand, torn wrist
    }
    /** It runs up his arm to the elbow and swells; he hits, and the fist goes on where his own stops, as big as a cart. It breaks on what it meets, knuckles first. */
    private static void fist(MagicMesh m, float t, float dur, float len) {
        float go = 2.4f, u = t - go, reach = Math.min(len, 3.5f), w = u - 2.4f, end = smooth((t - dur + 6) / 5.5f); hands(14, t); float hx = hand[0], hy = hand[1], hz = hand[2];
        if (u < 2.4f) { float s = u < 0 ? 0.34f * smooth(t / 2) : mix(0.36f, 1.0f, ease(u / 2)), f = Math.max(0, u) / 2.4f, x = u < 0 ? hx + (first ? 1.0f : 0.05f) : mix(hx + 0.2f, reach - 0.65f, ease(f)), y = u < 0 ? hy - (first ? 0.3f : 0) : mix(hy, first ? -0.40f : 0.05f, f), z = u < 0 ? hz * (first ? 1.5f : 1) : hz * (1 - f);
            knuckles(m, x, y, z, s, 0.98f - 0.2f * f, 0.25f + 0.32f * f, 1, 0); glow(m, x, y, z, 1.6f * s + 0.3f, 0.45f);
            if (u > 0) for (int k = 0; k < 6; k++) { float a = k * TAU / 6; for (int j = 0; j <= 7; j++) { float g = j / 7f, X = mix(x - s * 0.7f, hx + 0.1f, g); m.point(X, mix(y, hy, g) + s * 0.55f * (1 - g) * cos(a + g * 2) + 0.05f * sin(j * 2 + k), mix(z, hz, g) + s * 0.65f * (1 - g) * sin(a + g * 2), 0.14f * s * (1 - 0.6f * g) * (0.7f + 0.4f * sin(j * 3 + k)), alpha(heat(0.9f - 0.4f * g), first ? 0.8f * smooth((X - 1.7f) * 2) * (1 - g) : 1 - 0.7f * g)); } m.ribbon(MELT, false, 1.5f, -0.2f * t); }
            for (int i = 0; i < 8; i++) { float g = frac(t * 0.4f + i * 0.3f); drop(m, x - 0.5f * s + 0.5f * rnd(i, 220), y - 0.4f * s - 1.0f * g * g, z + s * (rnd(i, 221) - 0.5f), 0, -0.1f - 0.25f * g, 0, 0.06f, 0.95f, 1); } }
        if (w < 0) return;
        float cold = smooth((w - 4) / 7), X = reach - 0.65f + 0.30f * ease(w / 3);
        if (w < 5) knuckles(m, X, (first ? -0.40f : 0.05f) - 0.03f * w * w, 0, 1.0f + 0.16f * w, 0.95f, 0.62f - 0.04f * w, (1 - smooth((w - 0.6f) / 4)) * (first ? 0.8f : 1), smooth(w / 4));
        glow(m, reach, 0, 0, 2.6f, 0.6f * (1 - smooth(w / 6)));
        for (int k = 0; k < 9; k++) {                                             // it flies to all sides in thick tongues, on into the cone
            float a = k * TAU / 9 + 0.3f, v = 0.7f + 0.4f * rnd(k, 222), L = 1.9f * v * ease(w / 4); for (int j = 0; j <= 7; j++) { float f = j / 7f, d = L * f, y = 0.05f + (d * 1.0f) * sin(a) * 0.8f - 0.030f * w * w * f; link(reach - 0.3f + 1.4f * L * f * (0.5f + 0.3f * cos(a * 2)), Math.max(G + 0.08f, y), d * cos(a), (0.24f * (1 - 0.65f * f) + (j == 6 ? 0.07f : 0)) * (1 - 0.3f * end), (0.98f - 0.2f * f) * (1 - 0.95f * cold), 0.25f + 0.25f * f + 0.6f * cold, (1 - end) * (j == 0 ? 0.6f : 1) * smooth((13 - w) / 5)); } rope(m, 6, 0.5f, k * 0.3f, 0.03f); }
        spray(m, 22, 230, reach, 0, 0, w, 0.24f, 0.44f, 0.12f, G + 0.04f, 0.14f);
        for (int i = 0; i < 16; i++) { float a = i * 2.39996f, q = Math.min(w, 11), d = (0.10f + 0.20f * rnd(i, 223)) * q, y = Math.max(G + 0.09f, 0.1f + 0.6f * sin(a) * 0.5f + (0.16f + 0.3f * rnd(i, 224)) * w - 0.045f * w * w); rock(m, reach + 0.10f * q + 0.5f * d * cos(a), y, d * sin(a), (0.18f + 0.26f * rnd(i, 225)) * (1 - end), q * 0.7f + i, i % 4 == 0 ? 3 : i % 4 == 1 ? 1 : i % 2 * 4); }
        for (int i = 0; i < 10; i++) { float a = i * 2.4f, q = w - 4 - 4 * rnd(i, 226); if (q > 0) clot(m, reach + 0.8f + 1.5f * rnd(i, 227) * cos(a), G + 0.015f, 1.7f * rnd(i, 228) * sin(a), 0.2f + 0.2f * rnd(i, 229), 0.95f - 0.08f * q, 1 - end, i); } burnt(m, reach + 0.4f, G + 0.01f, 0, 2.2f * ease(w / 5), 1.9f * ease(w / 5), 0.75f * (1 - end));
        for (int i = 0; i < 5; i++) { float g = clamp((w - 0.6f * i) / 12); soot(m, reach + 0.3f * i, 0.3f + 1.3f * g, 0.5f * sin(i * 2), 0.4f + 0.9f * g, i + g, 0.45f * sin(PI * g)); }
    }

    // ------------------------------------------------------------------ Supervolcano
    /** Not one mountain: a ring of them, and he stands in the middle on green grass. Eight mouths push up round him, all turned away from him, clear their throats one after the other and spit outwards, over the heads of whoever came close. */
    private static void ring(MagicMesh m, float t, float dur, float r) {
        float cold = smooth((t - 24) / 12), end = smooth((t - dur + 8) / 7); int many = 8;
        for (int j = 0; j < 4; j++) for (int i = 0; i <= 32; i++) { float a = i % 32 * TAU / 32, q = (j == 0 ? 0.36f : j == 1 ? 0.52f : j == 2 ? 0.88f : 1.12f) * r * (1 + 0.05f * sin(a * 7) + 0.04f * sin(a * 11)); m.node(q * cos(a), 0.012f, q * sin(a), 0.5f, 0.5f, alpha(BURNT, (j == 0 || j == 3 ? 0 : 0.82f) * smooth(t / 4) * (1 - end))); } m.net(SOFT, false, 33);
        for (int k = 0; k < many; k++) {
            float A = (k + 0.5f) * TAU / many + 0.10f * sin(k * 5), ord = (k * 3) % many, w = t - 0.35f * ord, S = (1.05f + 0.40f * rnd(k, 240)), rise = ease(w / 4.5f), Q = r * (0.56f + 0.07f * sin(k * 2.7f)), ca = cos(A), sa = sin(A), tilt = 0.75f * smooth(w / 5), H = 1.75f * S * rise, roar = smooth((w - 2.2f) / 1.6f) * (1 - smooth((t - 19 - 0.4f * ord) / 7)), throb = 1 + 0.12f * sin(t * 1.3f + k); if (w <= 0) continue; int c = m.some(8, 6);
            for (int j = 0; j <= 7; j++) for (int i = 0; i <= c; i++) {            // foot, neck, lip, throat
                float a = i % c * TAU / c, f = j / 7f, q, h, lip = 0.16f * sin(a * 3 + k) + 0.12f * sin(a * 5 + 2 * k);
                if (j <= 5) { float g = j / 5f; q = S * (0.62f + 0.95f * (1 - g) * (1 - g) + 0.06f * sin(a * 4 + g * 9)) * (0.5f + 0.5f * rise) * (j == 5 ? 1.12f : 1); h = H * g * (1 + (g > 0.7f ? lip : 0)); } else { q = S * (j == 6 ? 0.44f : 0.16f); h = H * (j == 6 ? 0.86f : 0.45f); }
                float lean = tilt * h / Math.max(0.4f, H), X = q * cos(a) * cos(lean) + h * sin(lean) * 0.95f, Y = h * cos(lean) - q * cos(a) * sin(lean) * (h / Math.max(0.4f, H)), Z = q * sin(a);
                knot((Q + X) * ca - Z * sa, Math.max(0.02f, Y), (Q + X) * sa + Z * ca, i * 3f / c + k * 0.3f, f * 1.1f, (j > 5 ? 1 : 0.50f + 0.35f * smooth((f - 0.45f) * 4)) * (1 - 0.95f * cold), j > 5 ? 0.05f + 0.9f * cold : 0.74f - 0.28f * roar * smooth((f - 0.35f) * 3) + 0.12f * sin(a * 3 + j) + 0.3f * cold);
            }
            fold = 6; stemX = Q * ca; stemZ = Q * sa; body(m, c + 1, 0.06f, -1, 0, 1 - end);
            float mx = Q + H * sin(tilt) * 0.9f, my = H * cos(tilt) * 0.92f, reach = (r * 1.10f - mx) * (0.85f + 0.3f * rnd(k, 241)); glow(m, (mx + 0.2f) * ca, my, (mx + 0.2f) * sa, 1.5f * S, 0.55f * roar);
            if (roar > 0.02f) { float go = ease((w - 2.2f) / 4); for (int j = 0; j <= 7; j++) { float f = j / 7f * go, d = mx - 0.15f + (reach + 0.2f) * f, y = my + 2.5f * S * f * (1 - f) * 1.4f - my * f * f, side = 0.22f * sin(f * 6 - t * 0.8f + k) * f; link(d * ca - side * sa, Math.max(0.06f, y), d * sa + side * ca, S * (0.36f + 0.10f * sin(f * 11 - t * 1.6f) - 0.10f * f) * throb * (0.25f + 0.75f * roar), 1.02f - 0.28f * f, 0.12f + 0.38f * f, roar < 0.5f ? roar * 2 : 1); } rope(m, m.some(5, 4), 0.5f, -0.22f * t, 0.04f); // the stream
                for (int i = 0, n = m.some(3, 1); i < n; i++) { float q = (w * 1.0f + i * 2.8f) % 8.5f, v = (0.24f + 0.12f * rnd(i + k * 5, 242)), d = mx + v * q, y = my + (0.42f + 0.14f * rnd(i + k * 3, 243)) * q - 0.05f * q * q, z = (rnd(i + k * 7, 244) - 0.5f) * 0.3f * q; if (y > 0.08f && w > 3) drop(m, d * ca - z * sa, y, d * sa + z * ca, v * 1.7f * ca, (0.48f - 0.10f * q) * 1.4f, v * 1.7f * sa, 0.11f + 0.10f * rnd(i, 245), 0.98f - 0.05f * q, 1); } }
            for (int i = 0; i < 3; i++) { float b = A + (i - 1) * 0.16f, q = w - 4.5f - 2.2f * i, d = r * (0.98f + 0.13f * i); if (q > 0) clot(m, d * cos(b), 0.015f, d * sin(b), (0.45f + 0.35f * rnd(i + k * 3, 246)) * ease(q / 5), 1 - 0.95f * cold, 1 - end, i + k); }
            for (int i = 0, n = m.some(3, 1); i < n; i++) { float b = i * 2.2f + k, q = Math.min(w, 11), d = Q + 0.8f + (0.12f + 0.10f * rnd(i + k * 3, 247)) * q, z = 0.12f * q * sin(b); rock(m, d * ca - z * sa, Math.max(0.12f, 0.1f + (0.45f + 0.2f * rnd(i + k, 248)) * w - 0.05f * w * w), d * sa + z * ca, (0.26f + 0.28f * rnd(i + k * 2, 249)) * (1 - end), q * 0.6f + i, i == 0 ? 5 : i == 1 ? 0 : 1); }
            for (int i = 0; i < 2; i++) { float g = clamp((w - 5 - 5 * i) / 17); soot(m, (mx + 0.3f + 1.2f * g) * ca, my + 0.5f + 2.8f * g, (mx + 0.3f + 1.2f * g) * sa, 0.7f + 1.4f * g, k + i + g, 0.62f * sin(PI * g)); }
        }
    }

    // ------------------------------------------------------------------ Obsidian Crust
    /** The seven parts of the crust in the pose the wearer holds now, as the game swings the limbs. */
    private static void worn() {
        CastSite s = SITE; PaintFigure.rest(); if (!s.caster) return;
        float a = cos(s.step * 0.6662f) * s.stride, h = 1 - s.blow, lean = s.sneaks ? 0.5f : 0, back = s.sneaks ? 0.4f : 0; h = sin((1 - h * h * h * h) * PI) * 1.2f;
        PaintFigure.bend(1, lean, 0, 0); PaintFigure.bend(2, s.nod - lean, -s.head, 0); PaintFigure.bend(3, back - lean - a - h, 0, 0); PaintFigure.bend(4, back - lean + a, 0, 0); PaintFigure.bend(5, 1.4f * a, 0, 0); PaintFigure.bend(6, -1.4f * a, 0, 0);
    }
    /** It runs down him from the shoulders, red and slow; where it has been it is black glass. With a jerk what is loose breaks off; at the end it all cracks off him from the head down. */
    private static void crust(MagicMesh m, float t, float dur) {
        float y1 = mix(2.0f, -0.1f, smooth(t / 9)), y2 = mix(2.05f, -0.1f, smooth((t - 3) / 9.5f)), jerk = t - 14, off = smooth((t - dur + 13) / 9);
        if (!first) {
            worn(); GLASS.draw(m, SITE.caster && SITE.sneaks ? -0.23f : 0, 0, 0, 0.9375f / 16, PI / 2, 0, y2, off > 0 ? mix(2.5f, -0.2f, off) : 9, 0.05f, 0xFFFFFFFF);
            for (int k = 0, many = m.some(9, 5); k < many && t < 14; k++) {      // the streams that run down him
                float a = k * TAU / many + 0.3f, w = (k % 3) * 0.13f, rx = 0.20f + 0.05f * sin(k * 2), rz = 0.38f, yb = Math.max(0.03f, y1 - w - 0.25f * rnd(k, 140)), yt = Math.min(1.45f - 0.12f * Math.abs(sin(a)), Math.max(yb, y2 - 0.15f)); if (yt - yb < 0.05f) continue;
                for (int j = 0; j <= 10; j++) { float f = j / 10f, y = mix(yt, yb, f); link(rx * cos(a) * (y < 0.7f ? 0.8f : 1.1f), y, rz * sin(a) * (y < 0.7f ? 0.72f : 1) + 0.02f * sin(y * 9 + k), (0.050f + 0.028f * sin(y * 7 + k)) * (f > 0.86f ? 1.5f : 1), 0.98f - 0.5f * (1 - f), 0.15f + 0.75f * (1 - f) * (1 - f), 1); }
                rope(m, 6, 0.8f, k * 0.3f, 0.018f);
            }
            glow(m, 0.1f, Math.min(1.2f, y1 + 0.2f), 0, 1, 0.40f * smooth(t / 2) * (1 - smooth((t - 9) / 5)));
            if (t < 30) for (int i = 0; i < 7; i++) clot(m, (0.18f + 0.40f * rnd(i, 139)) * cos(i * 2.4f), 0.012f, (0.22f + 0.40f * rnd(i, 139)) * sin(i * 2.4f), (0.16f + 0.24f * rnd(i, 138)) * smooth((t - 6 - 0.4f * i) / 3), 0.95f - 0.09f * (t - 7), 1 - smooth((t - 24) / 6), i);
        } else if (t < 26) {      // his own eyes: glass grows in from both edges of the view and breaks off with the jerk; after that nothing stands before them
            float in = ease((t - 1) / 7), out = jerk > 0 ? jerk : 0;
            for (int i = 0; i < 16; i++) { float s = i % 2 * 2 - 1, y = 0.95f + 0.084f * i, x = 1.55f + 0.25f * rnd(i, 141), z = s * (1.62f - (0.46f + 0.24f * rnd(i, 142)) * in * smooth((t - 1 - 0.3f * (i % 5)) / 5)) * x / 1.5f, yy = y + 0.05f * out - 0.030f * out * out; if (yy <= 0) continue;
                PaintFigure.bend(6 + i % 2, s * (1.2f + 0.5f * rnd(i, 143)) + 0.25f * out, i * 1.7f, s * (1 + 0.7f * sin(i * 2)) + 0.3f * out); ROCK.part(m, 6 + i % 2, x + 0.05f * out, yy, z + s * 0.05f * out, (0.036f + 0.024f * rnd(i, 144)) * smooth(t / 2)); }
            if (t < 11) for (int i = 0; i < 8; i++) { float s = i % 2 * 2 - 1, g = frac(t * 0.09f + i * 0.31f); drop(m, 1.7f, 2.45f - 1.7f * g, s * (1.05f + 0.35f * rnd(i, 145)), 0, -0.14f, 0, 0.035f, 0.95f, 1); }
        }
        if (jerk > 0 && jerk < 14) for (int i = 0; i < 26; i++) chip(m, i, 0.4f + (0.13f + 0.17f * rnd(i, 146)) * jerk, 0.5f + 1.2f * rnd(i, 147) + (0.12f + 0.22f * rnd(i, 148)) * jerk - 0.043f * jerk * jerk, jerk * 0.7f + i, 0.010f + 0.013f * rnd(i, 149));
        if (off > 0) for (int i = 0; i < 34; i++) { float w = t - dur + 13 - 0.21f * i, y = 1.85f * (1 - i / 34f) + 0.05f * w - 0.040f * w * w; if (w > 0) chip(m, i, 0.34f + 0.05f * w, Math.max(0.05f, y), y < 0.05f ? 1.5f : w * 0.5f + i, (0.012f + 0.012f * rnd(i, 150)) * (1 - smooth((t - dur + 3) / 3))); }
        if (jerk > 0 && jerk < 6) burnt(m, 0, 0.012f, 0, 1.1f, 1.1f, 0.5f * (1 - jerk / 6));
    }
    /** One splinter of the crust, {@code d} away from him. */
    private static void chip(MagicMesh m, int i, float d, float y, float roll, float size) { float a = i * 2.39996f; if (y < 0.05f || near(m, d * cos(a), y, d * sin(a)) < 0.6f) return; PaintFigure.bend(6 + i % 2, roll, i, roll * 0.7f); ROCK.part(m, 6 + i % 2, d * cos(a), y, d * sin(a), size); }
}
