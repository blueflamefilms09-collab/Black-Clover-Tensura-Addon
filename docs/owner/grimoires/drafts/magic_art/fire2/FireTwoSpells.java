package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** The second half of Flame Magic: Magna's bat and chain, Mereoleona's arms, Leopold's spirals and the book's later pages. Thick painted flames in deep red, orange and gold. */
final class FireTwoSpells extends MagicArt {
    private static final String[] PAGES = {"grand_slam", "soul_chain_deathmatch", "mereoleona_brachium_barrage", "mereoleona_purgatory", "mereoleona_purgatory_abyss", "mereoleona_hellfire_incarnate",
        "leopold_deep_spiral_flame", "leopold_crimson_eruption", "flame_rope_binding_formation", "gamblers_base_run", "cinder_jab", "prison_kill_buckshot", "smoulder_veil", "purgatory_cremation",
        "flame_lightning_explosive_cannon", "excelitius_leonum", "purgatory_flame_burial"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure LION = new PaintFigure("fire2_lion", KIT), HEAD = new PaintFigure("fire2_lionhead", KIT), FIST = new PaintFigure("fire2_fist", KIT), BAT = new PaintFigure("fire2_bat", KIT);
    private static final int DEEP = 0xFF8A1204, CRIM = 0xFFC8240A, ORANGE = 0xFFFF6A0C, GOLD = 0xFFFFB41C, HOT = 0xFFFFEC9C, SOOT = 0xFF241010, COAL = 0xFF180A08, WHITE = 0xFFFFFFFF;
    private static final float TAU = PI * 2;
    @Override String[] pages() { return PAGES; }

    private static float back(float x) { x = clamp(x) - 1; return 1 + 2.7f * x * x * x + 1.7f * x * x; }

    // ------------------------------------------------------------------ painted fire
    /** One painted flame: a deep red coat, an orange body and a gold heart, from its foot along d. 3 faces. */
    private static void lick(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float a, float t, int seed) {
        if (a < .03f || half < .01f) return;
        float w = .5f * half * sin(t * .9f + seed * 2.1f), s = 1 + .16f * sin(t * .7f + seed * 1.3f), X1 = x + dx * s + w, Y1 = y + dy * s, Z1 = z + dz * s - w * .6f;
        m.streak(LICK, false, X1, Y1, Z1, x - X1, y - Y1, z - Z1, half * 1.25f, alpha(DEEP, a), alpha(CRIM, a));
        float ax = mix(x, X1, .8f), ay = mix(y, Y1, .8f), az = mix(z, Z1, .8f);
        m.streak(LICK, false, ax, ay, az, x - ax, y - ay, z - az, half * .86f, alpha(CRIM, a), alpha(ORANGE, a));
        float bx = mix(x, X1, .56f), by = mix(y, Y1, .56f), bz = mix(z, Z1, .56f);
        m.streak(LICK, true, bx, by, bz, x - bx, y - by, z - bz, half * .48f, alpha(ORANGE, a * .8f), alpha(GOLD, a * .9f));
    }
    /** A thick rope of flame through the first n points of X, Y, Z, W: deep red coat, orange body, gold core. */
    private static void flow(MagicMesh m, int n, float a, float scroll) { flow(m, n, a, scroll, CRIM, ORANGE, GOLD); }
    private static void flow(MagicMesh m, int n, float a, float scroll, int coat, int body, int core) {
        if (a < .03f || n < 2) return;
        for (int o = 0; o < 3; o++) {
            float k = o == 0 ? 1 : o == 1 ? .66f : .26f; int c = o == 0 ? coat : o == 1 ? body : core;
            for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i] * k * (1 + (o < 2 ? .22f * sin(i * 2.3f + scroll * 9 + o) : 0)), alpha(c, a * (i == 0 || i == n - 1 ? .2f : 1)));
            m.ribbon(o == 2 ? RIBBON : FLAME, o == 2, o == 2 ? 1.2f : 2.6f, -scroll * (1 + o * .4f) + o * .31f);
        }
    }
    /** The abyss's own flame: black-red with a crimson heart. */
    private static void darkLick(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float a, float t, int seed) {
        float w = .5f * half * sin(t * .9f + seed * 2.1f), X1 = x + dx + w, Y1 = y + dy * (1 + .16f * sin(t * .7f + seed)), Z1 = z + dz - w * .6f;
        m.streak(LICK, false, X1, Y1, Z1, x - X1, y - Y1, z - Z1, half * 1.25f, alpha(0xFF160004, a), alpha(0xFF5A0006, a));
        float ax = mix(x, X1, .66f), ay = mix(y, Y1, .66f), az = mix(z, Z1, .66f);
        m.streak(LICK, false, ax, ay, az, x - ax, y - ay, z - az, half * .7f, alpha(0xFF8E0404, a), alpha(0xFFE8260A, a));
    }
    /** A ring of painted flames, dragged round by {@code swirl} and leaning out by {@code out}. */
    private static void ringFire(MagicMesh m, float y, float r, int n, float high, float half, float spin, float swirl, float out, float a, float t, int salt) {
        for (int i = 0; i < n; i++) {
            float g = spin + i * TAU / n, c = cos(g), s = sin(g), h = high * (.65f + .7f * rnd(i, salt)) * (.82f + .18f * sin(t * .45f + i * 2.3f));
            lick(m, c * r, y, s * r, (c * out - s * swirl) * h, h, (s * out + c * swirl) * h, half, a, t, i + salt);
        }
    }
    /** A boiling fireball with flames torn back from it against (dx,dy,dz). */
    private static void ball(MagicMesh m, float x, float y, float z, float r, float dx, float dy, float dz, float a, float t, int seed) {
        if (a < .03f || r < .02f) return;
        m.halo(x, y, z, r, r * 2.6f, alpha(ORANGE, .45f * a));
        for (int i = 0, n = m.some(7, 4); i < n; i++) {
            float g = i * TAU / n + t * .5f + seed, u = cos(g) * r * .7f, v = sin(g) * r * .7f, l = r * (2.6f + 1.8f * rnd(i, seed));
            lick(m, x + (dy + dz) * u * .5f, y + v, z + dx * u, -dx * l + 0, -dy * l + v * .6f, -dz * l + dx * u * .6f, r * .55f, a, t + i, seed + i);
        }
        FlowSoft.lump(m, x, y, z, r * a, .74f, SOOT, seed, t);
        m.sprite(SOFT, true, x, y, z, r * .85f, 0, alpha(GOLD, .65f * a));
    }
    /** An explosion of radius R: a boiling heart, flames thrown outward, dark smoke, a ring along the ground at {@code floor}. */
    private static void blast(MagicMesh m, float x, float y, float z, float R, float time, float life, float floor, int salt) {
        if (time < 0) return; float e = clamp(time / life); if (e >= 1) return;
        float grow = ease(e * 2.2f), left = 1 - smooth((e - .5f) / .5f);
        m.halo(x, y, z, R * .2f, R * 1.3f * (1 - clamp(e * 2.5f)), alpha(HOT, .8f));
        for (int i = 0, n = m.some(6, 3); i < n; i++) {      // smoke behind the fire
            float g = i * 2.4f + salt; m.sprite(SMOKE, false, x + cos(g) * R * .55f * grow, y + R * (.25f + .5f * e * rnd(i, salt + 3)), z + sin(g) * R * .55f * grow, R * (.3f + .4f * e), g + e, alpha(0xFF3C1C12, .45f * smooth(e * 4) * left));
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float u = -.15f + 1.15f * rnd(i, salt), g = i * 2.39996f + salt, s = (float) Math.sqrt(Math.max(0, 1 - u * u)), cx = cos(g) * s, cz = sin(g) * s, d = R * (.15f + .45f * grow), l = R * (.35f + .35f * rnd(i, salt + 1)) * grow;
            lick(m, x + cx * d, y + u * d, z + cz * d, cx * l, u * l, cz * l, R * .17f * (1 - .5f * e), left, time + i, i + salt);
        }
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float g = i * TAU / n + salt, d = R * .42f * grow; FlowSoft.lump(m, x + cos(g) * d, y + R * .14f * sin(i * 3.1f), z + sin(g) * d, R * .14f * grow * (1 - e), .6f - e * .4f, SOOT, salt + i, time); }
        FlowSoft.lump(m, x, y, z, R * .18f * grow * (1 - smooth((e - .35f) / .5f)), .7f - e * .5f, SOOT, salt, time);
        m.wave(x, floor + .08f, z, 0, 1, 0, R * 1.15f, clamp(time / (life * .55f)), GOLD);
        sparks(m, x, y, z, R * 1.3f, e, m.some(20, 8), salt, HOT, ORANGE);
    }
    private static void scorch(MagicMesh m, float x, float y, float z, float r, float a) {
        m.sign(SOFT, false, x, y + .02f, z, 0, 1, 0, r * 1.15f, 0, alpha(0xFF100604, .6f * a)); m.sign(CRACK, false, x, y + .035f, z, 0, 1, 0, r, .6f, alpha(0xFF100503, a)); m.sign(CRACK, true, x, y + .05f, z, 0, 1, 0, r * .8f, .6f, alpha(ORANGE, .8f * a));
    }

    // ------------------------------------------------------------------ the three parts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> grandSlam(m, t, dur, len);
            case 1 -> soulChain(m, t, dur, len);
            case 2 -> barrage(m, t, dur, len);
            case 6 -> deepSpiral(m, t, dur, len);
            case 8 -> flameRope(m, t, dur, len);
            case 9 -> baseRun(m, t, dur, len);
            case 10 -> cinderJab(m, t, dur, len);
            case 11 -> buckshot(m, t, dur, len);
            case 14 -> cannon(m, t, dur, len);
            case 15 -> lionRun(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 3 -> purgatory(m, t, dur, r);
            case 4 -> abyss(m, t, dur, r);
            case 5 -> incarnate(m, t, dur, r);
            case 7 -> formula(m, t, dur, r);
            case 12 -> veil(m, t, dur);
            case 13 -> cremation(m, t, dur, r);
            case 16 -> burial(m, t, dur);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> homeRun(m, t, dur, p);
            case 1 -> soulBrand(m, t, dur, p);
            case 2 -> finisher(m, t, dur, p);
            case 3 -> ignition(m, t, dur, p);
            case 4 -> shock(m, t, dur, p);
            case 5 -> eruption(m, t, dur, p);
            case 6 -> fourSeal(m, t, dur, p);
            case 7 -> crimson(m, t, dur, p);
            case 11 -> prison(m, t, dur, p);
            case 15 -> pounce(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ Grand Slam: the flame bat is swung and three fire baseballs fly in a fan
    private void grandSlam(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 4) / 4), sw = ease(t / 4.5f), yaw = -.55f + 4.1f * sw, a = out * (1 - smooth((t - 7) / 4));
        float px = 1.9f, py = -.6f, pz = .5f;
        if (a > .03f) {
            PaintFigure.rest(); BAT.draw(m, px, py, pz, .09f * (.5f + .5f * smooth(t / 1.5f)), yaw, -.12f, -99, 99, .1f, alpha(WHITE, a));
            int n = 14;                                                         // the crescent it cuts through the air, under and behind the bat
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = Math.max(-.6f, yaw - .28f - (1 - f) * 2.2f * (1 - smooth((t - 4) / 4))); X[i] = px + sin(g) * 2.1f; Y[i] = py - .34f; Z[i] = pz + cos(g) * 2.1f; W[i] = .03f + .3f * f * f; }
            flow(m, n, a, t * .2f, DEEP, CRIM, ORANGE);
            m.halo(px + sin(yaw) * 1.8f, py, pz + cos(yaw) * 1.8f, .6f, 1.2f, alpha(HOT, .45f * a));
            lick(m, px + sin(yaw) * 2.6f, py, pz + cos(yaw) * 2.6f, -cos(yaw) * .5f, .45f, sin(yaw) * .5f, .2f, a, t, 1);
        }
        if (t > 1.5f && t < 9) {      // the crack of the bat: a wide ring of fire and a star of light
            float e = ease((t - 1.5f) / 4), live = 1 - smooth((t - 5) / 4), q = .9f + 1.6f * e;
            for (int i = 0, n = m.some(12, 7); i < n; i++) { float g = i * TAU / n + .2f, c = cos(g), s = sin(g); lick(m, 2.3f, -.3f + s * q, c * q, .3f, s * (i % 2 == 0 ? 1.1f : .7f), c * (i % 2 == 0 ? 1.1f : .7f), .34f, live, t + i, i + 60); }
            ripple(m, 2.3f, -.3f, 0, 1, 0, 0, 2.6f, clamp((t - 1.5f) / 7), alpha(HOT, 1));
        }
        float go = t - 1.5f; if (go < 0) return;
        for (int k = -1; k <= 1; k++) {
            float dz = .12f * k, l = (float) Math.sqrt(1 + dz * dz), far = 2.4f + go * 2.0f, d = Math.min(far, len), x = d / l, y = -.25f * (1 - clamp(d / 8)), z = dz * d / l + .25f * (1 - clamp(d / 4));
            float left = (1 - smooth((far - len) / 2.5f)) * out;
            if (left < .03f) continue;
            float r = .9f * smooth(.3f + go / 2);
            int n = 9;                                                          // the long tail
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), q = Math.max(1.8f, d - (1 - f) * 6.5f); X[i] = q / l; Y[i] = -.25f * (1 - clamp(q / 8)) + .08f * sin(q * 1.7f + k) * (1 - f); Z[i] = dz * q / l + .1f * cos(q * 1.3f + k * 2) * (1 - f); W[i] = r * (.1f + 1.25f * f * f); }
            flow(m, n, left, t * .3f + k);
            ball(m, x, y, z, r, 1 / l, 0, dz / l, left, t, 3 + k);
            seam(m, x, y, z, r * 1.04f, t * .9f + k * 2, left);
        }
    }
    /** The stitched seam of a baseball, turning round a fireball. */
    private static void seam(MagicMesh m, float x, float y, float z, float r, float spin, float a) {
        for (int i = 0, n = m.some(16, 10); i < n; i++) {
            float g = i * TAU / n, lat = .62f * sin(2 * g), lon = g + spin, dx = cos(lat) * cos(lon), dy = sin(lat), dz = cos(lat) * sin(lon);
            if (dx * (m.eye(0) - x) + dy * (m.eye(1) - y) + dz * (m.eye(2) - z) < 0) continue;
            m.sprite(SOFT, false, x + dx * r, y + dy * r, z + dz * r, r * .17f, 0, alpha(0xFF3A0400, a));
        }
    }
    /** The hit: the ball bursts, its two halves fly and a star of light flashes. */
    private void homeRun(MagicMesh m, float t, float dur, float p) {
        float R = 2.5f * p, e = t / dur, out = 1 - smooth((e - .75f) / .25f);
        scorch(m, 0, -1, 0, R * .8f * ease(t / 3), out);
        blast(m, 0, -.1f, 0, R, t, dur, -1, 5);
        for (int i = 0; i < 3; i++) { float g = i * TAU / 3 + 1; lick(m, cos(g) * .3f, -.3f, sin(g) * .3f, cos(g) * .5f, R * (1.25f - .15f * i) * ease(t / 3), sin(g) * .5f, R * .2f, out * (1 - smooth((t - 9) / 6)), t + i, i + 70); }
        float f = 1 - clamp(t / 6);
        if (f > 0) for (int i = 0; i < 8; i++) { float g = i * TAU / 8, l = R * (i % 2 == 0 ? 1.5f : .8f) * ease(t / 2), c = cos(g), s = sin(g); m.facing(0, 0, 0, FACE); m.streak(STREAK, true, 0, 0, 0, (FACE[3] * c + FACE[6] * s) * l, (FACE[4] * c + FACE[7] * s) * l, (FACE[5] * c + FACE[8] * s) * l, .22f * R * f, alpha(HOT, f), alpha(GOLD, 0)); }
    }
    private static final float[] FACE = new float[10];

    // ------------------------------------------------------------------ Soul Chain Tag Deathmatch: a fireball, a rune array on both and a burning chain between
    private void soulChain(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 10) / 10), hit = 5, shot = t / hit;
        if (shot < 1.3f) { float f = clamp(shot), x = mix(1.8f, len, f), a = 1 - smooth((shot - 1) / .3f); ball(m, x, -.4f + .4f * f, .3f * (1 - f), .38f, 1, 0, 0, a, t, 9); }
        float tie = ease((t - hit + 2) / 8); if (tie <= 0) return;
        float ax = 1.75f, az = .42f, reachX = mix(len - .45f, ax, tie);                                        // the chain shoots back from the foe to the caster
        int n = 20;
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), x = mix(len - .45f, reachX, f), k = clamp((len - x) / (len - ax));
            X[i] = x; Y[i] = -.12f - .55f * k - .45f * sin(PI * k) * (.8f + .2f * sin(t * .09f)) + .06f * sin(t * .35f + i); Z[i] = az * k + .07f * sin(t * .27f + i * .8f); W[i] = .26f;
        }
        chain(m, n, 2.8f, 46, 0xFF5A1004, 0xFFFF8A18, 0xFFFFE890, frac(t * .035f), .12f, out);
        for (int i = 0; i + 1 < n; i += 2) lick(m, X[i], Y[i] + .05f, Z[i], .15f, .6f + .3f * rnd(i, 2), 0, .18f, out, t + i, i);
        for (int k = 0; k < 2; k++) {                                                          // the two souls that make the chain run toward each other
            float f = k == 0 ? frac(t * .025f) : 1 - frac(t * .025f); float at = f * (n - 1); int i = Math.min(n - 2, (int) at); float q = at - i;
            float x = mix(X[i], X[i + 1], q), y = mix(Y[i], Y[i + 1], q), z = mix(Z[i], Z[i + 1], q);
            if (tie > .9f && x > 2.4f) soul(m, x, y + .28f, z, k == 0 ? -1 : 1, t + k * 9, out);
        }
        float open = ease((t - hit) / 8);
        m.sigil(SIGIL_DAWN, len - .42f, 0, 0, -1, 0, 0, .85f * open, t * .05f, .05f, open, 0, alpha(ORANGE, out), alpha(GOLD, out));
        ground(m, len, -1.48f, 0, 1.35f * open, t, out); ground(m, 0, -1.48f, 0, 1.35f * open, -t, out);
    }
    /** A little soul of fire: a round head and a tail. */
    private static void soul(MagicMesh m, float x, float y, float z, float way, float t, float a) {
        lick(m, x, y - .02f, z, -1.3f * way, .3f + .1f * sin(t), 0, .33f, a, t, 4);
        FlowSoft.lump(m, x, y, z, .3f * a, .92f, SOOT, 4, t);
        for (int k = -1; k <= 1; k += 2) m.sprite(SOFT, false, x + .3f * way, y + .05f, z + .11f * k, .07f, 0, alpha(COAL, a));
        m.halo(x, y, z, .3f, .9f, alpha(GOLD, .5f * a));
    }
    /** A rune ring burnt into the ground, with low flames on it. */
    private static void ground(MagicMesh m, float x, float y, float z, float r, float t, float a) {
        if (r < .05f) return;
        m.sign(SOFT, false, x, y, z, 0, 1, 0, r * 1.2f, 0, alpha(COAL, .55f * a));
        m.sigil(SIGIL_DAWN, x, y + .03f, z, 0, 1, 0, r, t * .03f, 0, 1, 0, alpha(CRIM, a), alpha(GOLD, a));
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float g = i * TAU / n + t * .03f; lick(m, x + cos(g) * r, y, z + sin(g) * r, 0, .38f + .2f * rnd(i, 7), 0, .14f, a, t + i, i); }
    }
    private void soulBrand(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, out = 1 - smooth((e - .7f) / .3f), R = 2.0f * p;
        blast(m, 0, 0, 0, R * .9f, t, Math.min(16, dur), -1, 11);
        float open = ease((t - 2) / 8);
        ground(m, 0, -.98f, 0, R * .8f * open, t, out);
        for (int i = 0, n = m.some(7, 5); i < n; i++) { float g = i * TAU / n + t * .05f; lick(m, cos(g) * 1.1f, -1, sin(g) * 1.1f, cos(g) * .35f, (i % 2 == 0 ? 3.0f : 2.0f) * open * (.85f + .15f * sin(t * .6f + i)), sin(g) * .35f, .36f, out, t + i, i + 80); }      // the pillar of the two souls
        for (int k = 0; k < 3; k++) {                                                          // chains of fire clamp round the body
            float y = -.45f + .45f * k, r = mix(1.9f, .55f, ease((t - 3 - k) / 7)), spin = t * (k == 1 ? -.11f : .11f);
            if (t < 3 + k) continue;
            for (int i = 0; i < 17; i++) { float g = spin + i * TAU / 16; X[i] = cos(g) * r; Y[i] = y + .22f * sin(g + k * 2); Z[i] = sin(g) * r; }
            chain(m, 17, 2.2f, 20, 0xFF5A1004, 0xFFFF8A18, 0xFFFFE890, frac(t * .05f), .1f, out);
        }
    }

    // ------------------------------------------------------------------ Calidus Brachium Barrage: her blazing arm punches in from one side (sent four times)
    private void barrage(MagicMesh m, float t, float dur, float len) {
        float hit = dur * .55f, f = clamp(t / hit), tip = mix(1.0f, len - .35f, f * f * .6f + f * .4f), out = 1 - smooth((t - hit - 1) / (dur - hit - 1)), size = .105f * mix(.55f, 1, f);
        if (out > .03f) {
            float x = tip - 13 * size;
            PaintFigure.rest(); FIST.draw(m, x, 0, 0, size, PI / 2, 0, -99, 99, .1f, alpha(WHITE, out));
            m.halo(x, 0, 0, .9f, 1.7f, alpha(ORANGE, .5f * out));
            for (int i = 0, n = m.some(10, 6); i < n; i++) {                                   // the fire that drags behind the arm
                float g = i * TAU / n + t * .7f, r = .55f * size / .105f, l = 1.2f + 1.6f * rnd(i, 3);
                lick(m, x - .5f, cos(g) * r * .75f, sin(g) * r * .75f, -l * 1.25f, cos(g) * .18f, sin(g) * .18f, .34f, out, t + i, i);
            }
            int n = 8;
            for (int i = 0; i < n; i++) { float q = i / (n - 1f); X[i] = mix(x - 4.5f, x - 1.1f, q); Y[i] = .12f * sin(q * 7 - t); Z[i] = .12f * cos(q * 6 - t); W[i] = .05f + .7f * q; }
            flow(m, n, out * f, t * .3f);
        }
        float w = t - hit; if (w < 0) return; float e = clamp(w / (dur - hit)), left = 1 - e * e;
        m.wave(len - .35f, 0, 0, 1, 0, 0, 2.1f, e, GOLD); m.halo(len, 0, 0, .4f, 2.2f * (1 - e), alpha(HOT, .7f));
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float g = i * TAU / n + 1, d = .3f + .9f * ease(e), l = 1.1f * ease(e * 2) + .2f; lick(m, len - .3f, cos(g) * d, sin(g) * d, .2f, cos(g) * l, sin(g) * l, .32f, left, t, i + 20); }
    }
    /** The last blow: three arms of flame hammer the spot from above and it goes up. */
    private void finisher(MagicMesh m, float t, float dur, float p) {
        float R = 1.75f * p, out = 1 - smooth((t / dur - .72f) / .28f), slam = ease(t / 3);
        scorch(m, 0, -1, 0, R * .9f * slam, out);
        for (int k = 0; k < 3; k++) {
            float g = k * TAU / 3 + .6f, rad = mix(2.7f, 1.25f, slam), x = cos(g) * rad, z = sin(g) * rad, y = mix(3.3f, .25f, slam), size = .085f, a = 1 - smooth((t - 7) / 5);
            if (a < .03f) continue;
            float yaw = (float) Math.atan2(-x, -z), tip = .85f;
            PaintFigure.rest(); FIST.draw(m, x, y, z, size, yaw, tip, -99, 99, .1f, alpha(WHITE, a));
            for (int i = 0; i < 4; i++) lick(m, x * 1.25f + .2f * sin(i * 2.1f), y + .9f, z * 1.25f + .2f * cos(i * 2.7f), x * .7f, 1.7f, z * .7f, .34f, a, t + i, i + k * 5);
        }
        blast(m, 0, -.2f, 0, R * 1.15f, t - 2, dur - 2, -1, 21);
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float g = i * TAU / n, h = R * (1.1f + .4f * rnd(i, 8)) * ease((t - 3) / 6); if (t > 3) lick(m, cos(g) * .45f, -1, sin(g) * .45f, cos(g) * .4f, h, sin(g) * .4f, R * .22f, out, t + i, i + 40); }
    }

    // ------------------------------------------------------------------ Calidus Brachium Purgatory: a rolling wheel of flame and two blazing arms circling her
    private void purgatory(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 10), a = smooth(t / 4) * (1 - smooth((t - dur + 16) / 16)), R = r * (.35f + .65f * in);
        m.sigil(SIGIL_DAWN, 0, .04f, 0, 0, 1, 0, R, t * .025f, 0, in, 0, alpha(CRIM, a), alpha(GOLD, a * .8f));
        ringFire(m, 0, R, m.some(28, 14), 1.25f, .3f, t * .055f, .75f, .1f, a, t, 1);
        ringFire(m, 0, R * .72f, m.some(16, 8), .5f, .16f, -t * .08f, -.7f, .1f, a, t, 2);
        for (int k = 0; k < 4; k++) {                                                        // the wheel: long manes of fire rolling along the rim
            int n = 10;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = t * .11f + k * TAU / 4 - (1 - f) * 1.3f; X[i] = cos(g) * R; Y[i] = .25f + .65f * f * f; Z[i] = sin(g) * R; W[i] = .03f + .33f * f; }
            flow(m, n, a, t * .15f + k);
        }
        for (int k = 0; k < 2; k++) {                                                        // the arms of flame that go with her
            float g = t * .06f + k * PI, punch = Math.max(0, sin(t * .2f + k * PI)), rad = 2.0f + .55f * punch * punch, x = cos(g) * rad, z = sin(g) * rad, y = .6f, yaw = (float) Math.atan2(-sin(g), cos(g));
            PaintFigure.rest(); FIST.draw(m, x, y, z, .063f * in, yaw, 0, -99, 99, .1f, alpha(WHITE, a));
            for (int i = 0; i < 4; i++) { float back = .55f + .3f * i, q = g - back / rad; lick(m, cos(q) * rad, y + .08f * sin(i * 2f + t * .5f), sin(q) * rad, sin(q) * .7f, .25f, -cos(q) * .7f, .27f - .04f * i, a, t + i, i + k * 9); }
        }
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float f = frac(t * .035f + rnd(i, 11)), g = rnd(i, 12) * TAU + t * .02f, q = R * (.6f + .5f * rnd(i, 13)); m.sprite(SPARK, true, cos(g) * q, 2.4f * f, sin(g) * q, .09f * (1 - f), g, alpha(GOLD, a * (1 - f))); }
    }
    /** She becomes the flame: great curved claws of fire rise round her. */
    private void ignition(MagicMesh m, float t, float dur, float p) {
        float R = 1.85f * p, up = ease(t / 6), out = 1 - smooth((t / dur - .65f) / .35f);
        m.wave(0, -.92f, 0, 0, 1, 0, R * 1.9f, clamp(t / 12), GOLD);
        for (int k = 0, c = m.some(7, 5); k < c; k++) {
            float g = k * TAU / c + .45f; int n = 10;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f) * up, rad = R * (.55f + .75f * sin(PI * f * .85f)) - R * .2f * f, q = g + f * .9f;
                X[i] = cos(q) * rad; Y[i] = -1 + 3.2f * f * p / 1.3f; Z[i] = sin(q) * rad; W[i] = .31f * sin(PI * (.12f + .86f * i / (n - 1f))) * (.8f + .2f * sin(t + k));
            }
            flow(m, n, out, t * .18f + k);
            for (int i = 2; i < n; i += 3) lick(m, X[i], Y[i], Z[i], X[i] * .25f, .75f * up, Z[i] * .25f, .25f, out, t + i, k + i);
        }
        ringFire(m, -1, R, m.some(14, 9), .9f * up, .28f, t * .1f, .4f, .4f, out, t, 5);
        sparks(m, 0, -.3f, 0, R * 1.5f, t / dur, m.some(20, 8), 4, HOT, ORANGE);
    }

    // ------------------------------------------------------------------ Purgatory: Abyss: the ground opens into a black-red whirlpool and the fire curls down into it
    private void abyss(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 12), a = smooth(t / 4) * (1 - smooth((t - dur + 16) / 16)), R = r * (.4f + .6f * in);
        m.sign(SOFT, false, 0, .02f, 0, 0, 1, 0, R * 1.3f, 0, alpha(0xFF0E0004, .95f * a)); m.sign(SOFT, false, 0, .03f, 0, 0, 1, 0, R * .75f, 0, alpha(0xFF040000, .9f * a));
        m.ring(.04f, R * 1.08f, alpha(0xFF3A0006, 0)); m.ring(.045f, R * .8f, alpha(0xFF160004, a)); m.ring(.05f, R * .4f, alpha(0xFF060000, a)); m.ring(.055f, .02f, alpha(0xFF000000, a));
        m.turned(FLAME, false, 0, 0, 0, 0, 1, 0, 30, 6, 1, t * .02f, -t * .03f, 1.4f, EVEN);
        m.ring(.09f, R * 1.04f, alpha(0xFFB00C04, 0)); m.ring(.3f, R * 1.0f, alpha(0xFFFF2408, a)); m.ring(.55f, R * .97f, alpha(0xFF5A0004, 0));
        m.turned(FLAME, true, 0, 0, 0, 0, 1, 0, 30, 12, 1, -t * .05f, t * .01f, .5f, EVEN);
        m.sign(CRACK, true, 0, .06f, 0, 0, 1, 0, R * 1.05f, t * .006f, alpha(0xFFC01808, a));
        for (int k = 0; k < 6; k++) {                                                         // arms of the whirlpool, turning inward
            int n = 12;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = k * TAU / 6 + t * .09f + (1 - f) * 2.6f, q = R * (.18f + .82f * f); X[i] = cos(g) * q; Y[i] = .09f + .12f * f * f; Z[i] = sin(g) * q; W[i] = .04f + .4f * f * sin(PI * Math.min(.95f, f)) + .06f; }
            flow(m, n, a, -t * .06f + k * .4f, 0xFF160006, 0xFF5A0008, 0xFFD81C08);
        }
        for (int i = 0, n = m.some(14, 9); i < n; i++) {                                      // tall fangs of flame at the rim that bend down toward the middle
            float g = i * TAU / n - t * .025f, c = cos(g), s = sin(g), h = (1.25f + .65f * rnd(i, 3)) * (.85f + .15f * sin(t * .3f + i * 2)) * in; int k = 7;
            for (int j = 0; j < k; j++) { float f = j / (k - 1f), q = R * (1 - .42f * f * f); X[j] = cos(g + f * f * .35f) * q; Y[j] = h * sin(f * 2.25f); Z[j] = sin(g + f * f * .35f) * q; W[j] = .29f * (1 - .85f * f); }
            flow(m, k, a, t * .2f + i, 0xFF200008, 0xFF8E0606, 0xFFFF4A10);
            darkLick(m, c * R, 0, s * R, c * .2f, h * .75f, s * .2f, .34f, a, t, i);
        }
        for (int i = 0, n = m.some(20, 8); i < n; i++) { float f = frac(t * .02f + rnd(i, 4)), g = rnd(i, 5) * TAU + t * .09f + f * 4, q = R * (1 - f) * (.5f + .5f * rnd(i, 6)) + .7f; m.sprite(SMOKE, false, cos(g) * q, .25f + .2f * sin(f * 9), sin(g) * q, .35f * (1 - f) + .1f, g, alpha(0xFF1A0204, .65f * a * sin(PI * f))); m.sprite(SPARK, true, cos(g + .3f) * q, .35f, sin(g + .3f) * q, .1f, g, alpha(ORANGE, a * (1 - f))); }
    }
    /** The shock that throws them back: a standing wall of crimson fire runs out to seven blocks. */
    private void shock(MagicMesh m, float t, float dur, float p) {
        float R = 4.7f * p, e = t / dur, run = ease(t / (dur * .6f)), out = 1 - smooth((e - .55f) / .45f), at = .9f + (R - .9f) * run;
        m.sign(SOFT, false, 0, -.97f, 0, 0, 1, 0, at * 1.1f, 0, alpha(0xFF100002, .7f * out));
        m.sign(CRACK, true, 0, -.95f, 0, 0, 1, 0, at, .3f, alpha(0xFFB01406, out));
        for (int i = 0, n = m.some(26, 14); i < n; i++) {
            float g = i * TAU / n, c = cos(g), s = sin(g), h = (2.8f + 1.6f * rnd(i, 2)) * (1 - .4f * e);
            lick(m, c * at, -1, s * at, c * h * .4f, h, s * h * .4f, .85f, out, t + i, i);
            darkLick(m, c * (at - .55f), -1, s * (at - .55f), c * h * .3f, h * .85f, s * h * .3f, .7f, out, t + i, i + 7);
            if (i % 2 == 0) m.sprite(SMOKE, false, c * (at - 1.3f), -.2f + e, s * (at - 1.3f), .9f + 1.0f * e, g + e, alpha(0xFF200608, .5f * out * smooth(e * 5)));
        }
        m.wave(0, -.85f, 0, 0, 1, 0, R * 1.15f, clamp(t / (dur * .6f)), 0xFFFF3A10);
        m.halo(0, .2f, 0, .2f, 4 * (1 - clamp(t / 6)), alpha(ORANGE, .5f));
        sparks(m, 0, -.6f, 0, R, e, m.some(30, 10), 8, ORANGE, CRIM);
    }

    // ------------------------------------------------------------------ Hellfire Incarnate: a colossal lion of hellfire stands over her
    private void incarnate(MagicMesh m, float t, float dur, float r) {
        float in = back(t / 14), a = smooth(t / 5) * (1 - smooth((t - dur + 18) / 18));
        float roar = span(frac(t / 60f) * 60, 4, 10, 24, 34), y = 2.55f + .12f * sin(t * .12f), size = .11f * (.3f + .7f * in);
        float yaw = PI / 2 + 1.25f * sin(t * .05f + .9f), fx = sin(yaw), fz = cos(yaw), hx = -.4f * fx, hz = -.4f * fz;      // it looks about over her, so every side sees the beast
        PaintFigure.rest(); PaintFigure.bend(0, -.06f - .14f * roar, 0, 0); PaintFigure.bend(1, .1f + .55f * roar, 0, 0); PaintFigure.bend(2, 0, 0, .05f * sin(t * .1f));
        HEAD.draw(m, hx, y, hz, size, yaw, .05f, -99, 99, .1f, alpha(WHITE, a));
        float cy = y + 7 * size;
        m.halo(hx, cy, hz, 2.0f, 3.6f * in, alpha(ORANGE, .3f * a));
        for (int i = 0, n = m.some(15, 10); i < n; i++) {                                     // the mane burns all round the head
            float g = i * TAU / n + .15f * sin(t * .1f), c = cos(g), s = sin(g), l = (.8f + .6f * rnd(i, 3) + .2f * sin(t * .4f + i * 2)) * in, q = 1.6f * in;
            if (s < -.6f) continue;
            float x = hx - fx * .75f + fz * c * q, z = hz - fz * .75f - fx * c * q;
            lick(m, x, cy + s * q, z, (-fx * .2f + fz * c) * l * 1.25f, s * l * 1.25f + .2f, (-fz * .2f - fx * c) * l * 1.25f, .42f * in, a, t + i, i);
        }
        for (int k = -1; k <= 1; k += 2) {                                                    // streams from the mane down into her
            int n = 12;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f); float side = k * (1.2f * (1 - f) + .6f + .22f * sin(f * 8 - t * .4f)); X[i] = hx * (1 - f) + fz * side - .25f; Y[i] = mix(cy - 1.0f, .1f, f); Z[i] = hz * (1 - f) - fx * side; W[i] = .3f * (1 - .5f * f) * in; }
            flow(m, n, a, t * .25f + k);
        }
        float open = ease(t / 12), R = r * (.4f + .6f * open);
        m.sigil(SIGIL_DAWN, 0, .04f, 0, 0, 1, 0, R, -t * .02f, 0, open, 0, alpha(CRIM, a), alpha(GOLD, a));
        ringFire(m, 0, R, m.some(24, 14), 1.1f, .3f, -t * .03f, -.3f, .25f, a, t, 6);
        for (int k = 0; k < 6; k++) {                                                          // six pillars of hellfire on the rim
            float g = k * TAU / 6 + .52f, c = cos(g), s = sin(g), h = (3.0f + .5f * sin(t * .33f + k * 2)) * open; int n = 9;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), w = .2f * sin(f * 6 - t * .5f + k) * f; X[i] = c * R - s * w; Y[i] = h * f; Z[i] = s * R + c * w; W[i] = .55f * (1 - .75f * f * f); }
            flow(m, n, a, t * .2f + k);
        }
        ringFire(m, 0, .8f, m.some(9, 6), .75f, .2f, t * .12f, .5f, .15f, a, t, 7);
    }
    /** The eruption that starts it: three rings of fire columns burst up one after another out to nine blocks. */
    private void eruption(MagicMesh m, float t, float dur, float p) {
        float R = 4.4f * p, e = t / dur;
        scorch(m, 0, -1, 0, R * ease(t / 8), 1 - smooth((e - .75f) / .25f));
        for (int k = 0; k < 3; k++) {
            float start = k * 4, age = t - start, a = smooth(age / 2) * (1 - smooth((t - dur * .6f - start * .6f) / (dur * .3f)));
            if (age <= 0 || a < .03f) continue;
            float rad = R * (.34f + .33f * k), up = back(age / 6), h = (2.6f + 1.2f * k) * up;
            for (int i = 0, n = 6 + 2 * m.some(k * 2, 0); i < n; i++) {
                float g = (i + .5f) * TAU / n, c = cos(g), s = sin(g), hi = h * (.7f + .5f * rnd(i, k)); int q = 8;
                for (int j = 0; j < q; j++) { float f = j / (q - 1f), w = .25f * sin(f * 7 - t * .6f + i); X[j] = c * rad - s * w * f; Y[j] = -1 + hi * f; Z[j] = s * rad + c * w * f; W[j] = .52f * (1 - .8f * f); }
                flow(m, q, a, t * .25f + i);
                lick(m, c * rad, -1, s * rad, c * .5f, hi * .55f, s * .5f, .45f, a, t + i, i);
            }
            m.wave(0, -.85f + .05f * k, 0, 0, 1, 0, rad * 1.25f, clamp(age / 9), k == 0 ? HOT : GOLD);
        }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float g = i * 2.4f, q = R * (.3f + .7f * rnd(i, 9)) * ease(e * 1.4f), h = 5 * rnd(i, 10) * (2.2f * e - 2.0f * e * e); if (e < .95f) box(m, cos(g) * q, -1 + h + .2f, sin(g) * q, .1f, 0, 0, 0, .1f * cos(t + i), .1f * sin(t + i), 0, -.1f * sin(t + i), .1f * cos(t + i), 0xFF140606, 0xFF8A2A08, 1 - smooth((e - .75f) / .2f)); }
        sparks(m, 0, 0, 0, R, e, m.some(30, 10), 12, HOT, ORANGE);
    }

    // ------------------------------------------------------------------ Deep Spiral Flame: a twisting drill of fire behind the Heart Kingdom formula (sent four ways)
    private void deepSpiral(MagicMesh m, float t, float dur, float len) {
        float head = mix(1.6f, len, ease(t / 7)), out = 1 - smooth((t - dur + 6) / 6), spin = t * .75f;
        m.sigil(SIGIL_STORM, 1.7f, -.55f, 0, 1, 0, 0, .48f * ease(t / 4), t * .2f, .08f, ease(t / 4), smooth((t - dur + 6) / 6), alpha(CRIM, 1), alpha(GOLD, 1));
        for (int k = 0; k < 2; k++) {
            int n = 34;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), x = mix(1.55f, head, f), grow = clamp((x - 1.4f) / 3.5f), rad = .12f + 1.0f * grow, g = x * 1.8f - spin + k * PI;
                X[i] = x; Y[i] = cos(g) * rad - .35f * (1 - grow); Z[i] = sin(g) * rad; W[i] = (.1f + .47f * grow) * (i > n - 4 ? (n - i) / 4f : 1);
            }
            flow(m, n, out, t * .2f + k * .5f);
            for (int i = 8; i < n - 2; i += 4) lick(m, X[i], Y[i], Z[i], -.8f, Y[i] * .7f - Z[i] * .4f, Z[i] * .7f + Y[i] * .4f, .2f, out, t + i, i + k);
        }
        for (int i = 0; i < 24; i++) { float f = i / 23f, x = mix(1.55f, head, f); X[i] = x; Y[i] = -.35f * (1 - clamp((x - 1.4f) / 3.5f)); Z[i] = 0; W[i] = .07f + .24f * clamp((x - 1.4f) / 4); }
        flow(m, 24, out * .85f, t * .4f);
        m.ring(0, .05f, alpha(HOT, out)); m.ring(.45f, .45f, alpha(GOLD, out)); m.ring(1.35f, 1.05f, alpha(CRIM, 0));      // the drill's point
        m.turned(FLAME, false, head + .7f, 0, 0, -1, 0, 0, 14, 3, 1, -t * .12f, -t * .2f, .5f, EVEN);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float g = i * TAU / n - spin, c = cos(g), s = sin(g); lick(m, head - .2f, c * .65f, s * .65f, -1.3f, c * .8f - s * .5f, s * .8f + c * .5f, .26f, out, t + i, i); }
    }
    /** The formula at his feet: four spiral seeds point the four ways. */
    private void fourSeal(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, out = 1 - smooth((e - .65f) / .35f), R = 2.0f * p, open = ease(t / 5);
        m.sigil(SIGIL_STORM, 0, -.94f, 0, 0, 1, 0, R * open, t * .09f, 0, open, 0, alpha(CRIM, out), alpha(GOLD, out));
        for (int k = 0; k < 4; k++) {
            float g = k * PI / 2 + PI / 4; int n = 12;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), q = .3f + (R * 1.25f - .3f) * f * open, w = g + (1 - f) * 2.4f - t * .05f; X[i] = cos(w) * q; Y[i] = -.85f + .5f * f * f; Z[i] = sin(w) * q; W[i] = .03f + .3f * f; }
            flow(m, n, out, t * .25f + k);
            lick(m, X[n - 1], Y[n - 1], Z[n - 1], cos(g) * .35f, .9f, sin(g) * .35f, .3f, out, t, k);
        }
        m.wave(0, -.9f, 0, 0, 1, 0, R * 1.5f, clamp(t / 10), GOLD);
    }

    // ------------------------------------------------------------------ Crimson Eruption: the formula is written over the ground, then the whole circle goes up
    private void formula(MagicMesh m, float t, float dur, float r) {
        float write = clamp(t / (dur * .7f)), charge = smooth((t - dur * .3f) / (dur * .5f)), a = 1 - smooth((t - dur + 4) / 4);
        m.sign(SOFT, false, 0, .02f, 0, 0, 1, 0, r * 1.2f * ease(t / 6), 0, alpha(0xFF1C0204, (.45f + .3f * charge) * a));
        m.sigil(SIGIL_DAWN, 0, .05f, 0, 0, 1, 0, r, t * .018f, 0, write, 0, alpha(0xFFE01C0A, a), alpha(GOLD, a));
        m.sigil(SIGIL_DAWN, 0, .08f, 0, 0, 1, 0, r * .995f, t * .018f, 0, write, 0, alpha(0xFFC01004, a), alpha(ORANGE, a));
        int n = m.some(40, 20);
        for (int o = 0; o < 2; o++) {                                                          // the rim burns as the pen goes round it
            for (int i = 0, k = Math.max(2, (int) (n * write)); i <= k; i++) { float g = i * TAU / n; m.point(cos(g) * r * 1.03f, .12f, sin(g) * r * 1.03f, o == 0 ? .24f : .08f, alpha(o == 0 ? CRIM : GOLD, a)); if (i == 32) break; }
            m.ribbon(o == 0 ? FLAME : STREAK, o == 1, 4, t * .1f);
        }
        for (int i = 0, k = m.some(22, 12); i < k; i++) { float g = i * TAU / k, f = i / (float) k; if (f < write) lick(m, cos(g) * r, 0, sin(g) * r, 0, .35f + 1.0f * charge * (.6f + .4f * rnd(i, 4)), 0, .2f + .14f * charge, a, t + i, i); }
        for (int i = 0, k = m.some(30, 12); i < k; i++) { float f = frac(t * .06f + rnd(i, 5)), q = r * (float) Math.sqrt(rnd(i, 6)), g = rnd(i, 7) * TAU; m.streak(SPARK, true, cos(g) * q, 3.2f * f * charge, sin(g) * q, 0, .5f * charge + .05f, 0, .07f, alpha(HOT, a * (1 - f) * charge), alpha(ORANGE, a * (1 - f) * charge)); }
    }
    /** The circle erupts: one great column in the middle, a crown of columns round it, rock and black smoke. */
    private void crimson(MagicMesh m, float t, float dur, float p) {
        float R = 3.3f * p, e = t / dur, up = back(t / 6), out = 1 - smooth((e - .6f) / .4f);
        scorch(m, 0, -1, 0, R * ease(t / 4), 1 - smooth((e - .8f) / .2f));
        m.halo(0, 2, 0, 1, R * 1.4f * (1 - clamp(t / 7)), alpha(HOT, .7f));
        float wide = R * .34f * (.55f + .45f * ease(t / 4)) * (1 - .45f * smooth((e - .45f) / .55f)), high = R * 1.55f * up;
        for (int o = 0; o < 3; o++) {                                                          // the great column: three coats of flame
            float k = o == 0 ? 1 : o == 1 ? .72f : .38f; int col = o == 0 ? DEEP : o == 1 ? ORANGE : GOLD;
            for (int i = 0; i < 8; i++) { float f = i / 7f, q = k * wide * (1.25f - .75f * sin(PI * Math.min(.8f, f)) * .7f + .55f * smooth((f - .65f) / .3f)); m.ring(high * f * (o == 0 ? 1.05f : 1), i == 7 ? q * .35f : q, alpha(col, out * (i == 7 ? 0 : 1))); }
            m.turned(o == 1 ? FLAME : o == 0 ? LICK : FLAME, o == 2, 0, -1, 0, 0, 1, 0, 18, o == 0 ? 5 : 3, o == 0 ? 1 : 1.4f, -t * (.09f + .03f * o), t * .04f * (o + 1), .3f, EVEN);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                                       // the crown at the top
            float g = i * TAU / n + t * .06f, c = cos(g), s = sin(g);
            lick(m, c * wide * .8f, -1 + high * .82f, s * wide * .8f, c * R * .38f, R * .3f - R * .25f * e, s * R * .38f, R * .14f, out, t + i, i);
        }
        for (int k = 0; k < 2; k++) for (int i = 0, n = m.some(7 + k * 4, 5); i < n; i++) {
            float g = i * TAU / n + k, c = cos(g), s = sin(g), rad = R * (k == 0 ? .58f : .92f), age = t - 1 - k * 2, h = R * (k == 0 ? .7f : .45f) * back(age / 6) * (.7f + .5f * rnd(i, k + 2));
            if (age <= 0) continue;
            lick(m, c * rad, -1, s * rad, c * h * .12f, h, s * h * .12f, R * (k == 0 ? .14f : .11f), out, t + i * 2, i + k * 20);
        }
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float g = i * 2.4f, f = clamp((e - .12f) * 1.3f); m.sprite(SMOKE, false, cos(g) * R * (.2f + .5f * f), -1 + R * (1.0f + .7f * f + .3f * rnd(i, 3)), sin(g) * R * (.2f + .5f * f), R * (.3f + .3f * f), g, alpha(0xFF2E1610, .5f * smooth(e * 4) * (1 - smooth((e - .7f) / .3f)))); }
        for (int i = 0, n = m.some(16, 6); i < n; i++) { float g = i * 2.4f + 1, q = R * (.4f + .8f * rnd(i, 9)) * ease(e * 1.5f), h = R * (.6f + .8f * rnd(i, 10)) * (2.4f * e - 2.3f * e * e), s = R * .014f * (1 + rnd(i, 11)); if (e < .9f) box(m, cos(g) * q, -1 + h, sin(g) * q, s, 0, 0, 0, s * cos(t * .4f + i), s * sin(t * .4f + i), 0, -s * sin(t * .4f + i), s * cos(t * .4f + i), 0xFF160606, 0xFF9A3008, 1); }
        m.wave(0, -.85f, 0, 0, 1, 0, R * 1.5f, clamp(t / 12), GOLD); m.wave(0, -.75f, 0, 0, 1, 0, R * 1.2f, clamp((t - 3) / 14), ORANGE);
        sparks(m, 0, 1, 0, R * 1.5f, e, m.some(28, 10), 14, HOT, ORANGE);
    }

    // ------------------------------------------------------------------ Flame Rope Binding Formation: a braided rope of fire that winds round the foe
    private void flameRope(MagicMesh m, float t, float dur, float len) {
        float reach = ease(t / 5), wind = ease((t - 4) / 7), out = 1 - smooth((t - dur + 6) / 6), tight = 1 + .5f * (1 - ease((t - 9) / 5)) + .05f * sin(t * .5f);
        float end = mix(1.7f, len - .5f, reach);
        for (int k = 0; k < 2; k++) {
            int n = 34;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), x = mix(1.7f, end, f), g = x * 4.2f - t * .25f + k * PI, rad = .13f + .42f * sin(PI * clamp((x - 1.7f) / Math.max(.1f, len - 2.2f))), q = clamp((x - 1.7f) / Math.max(.1f, len - 2.2f));
                X[i] = x; Y[i] = -.45f * (1 - q) - .28f * sin(PI * q) + cos(g) * rad; Z[i] = .35f * (1 - q) + sin(g) * rad; W[i] = .21f * (.55f + .45f * clamp((x - 1.7f) / 2));
            }
            rimmed(m, n, 4, k == 0 ? 0xFFFF8A10 : 0xFFD83008, k == 0 ? 0xFFB02806 : 0xFF580A02, out);
        }
        for (int i = 1; i < 12; i++) { float f = i / 12f, x = mix(1.7f, end, f), q = clamp((x - 1.7f) / Math.max(.1f, len - 2.2f)); lick(m, x, -.45f * (1 - q) - .28f * sin(PI * q) + .1f, .35f * (1 - q), -.18f, .34f + .2f * rnd(i, 1), 0, .11f, out, t + i * 2, i); }
        float spun = 1 - smooth((t - 9) / 6);
        if (spun > .03f) {      // the loop of rope still whirling over the hand
            float q = 2.0f * ease(t / 4) + .2f, turn = t * .75f; int n = 30;
            for (int i = 0; i < n; i++) { float g = turn + i * TAU / (n - 3); X[i] = 2.1f + .25f * sin(g * 2); Y[i] = -.1f + sin(g) * q * .8f; Z[i] = cos(g) * q; W[i] = .17f; }
            rimmed(m, n, 4, 0xFFFF8A10, 0xFFB02806, out * spun);
            for (int i = 0; i < n; i++) { float g = turn + i * TAU / (n - 3), w = 1 + .1f * sin(i * 2.1f); X[i] = 2.1f - .25f * sin(g * 2); Y[i] = -.1f + sin(g) * q * .8f * w; Z[i] = cos(g) * q * w; W[i] = .1f; }
            rimmed(m, n, 4, 0xFFD83008, 0xFF580A02, out * spun);
            for (int i = 0; i < n; i += 3) lick(m, X[i], Y[i], Z[i], 0, sin(turn + i * TAU / 27 - 1) * .7f, cos(turn + i * TAU / 27 - 1) * .7f, .2f, out * spun, t + i, i + 90);
        }
        if (wind <= 0) return;
        for (int k = 0; k < 2; k++) {                                                          // the coils that close round the body
            int n = 40;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f) * wind, g = PI + f * TAU * 3.25f + k * .55f, rad = .9f * tight;
                X[i] = len + cos(g) * rad; Y[i] = -.72f + 1.32f * f + .13f * k + .05f * sin(g * 2); Z[i] = sin(g) * rad; W[i] = .19f;
            }
            rimmed(m, n, 4, k == 0 ? 0xFFFF8A10 : 0xFFD83008, k == 0 ? 0xFFB02806 : 0xFF580A02, out);
            for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], .3f, alpha(ORANGE, .5f * out));
            m.ribbon(FLAME, true, 5, -t * .12f);
        }
        for (int k = -1; k <= 1; k += 2) {                                                     // two loose ends lash up over its head
            int n = 14;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), up = f * 2.4f * wind; X[i] = len + .5f * sin(f * 6 - t * .4f + k) * f; Y[i] = .5f + up; Z[i] = k * (.6f + 1.3f * f * f) + .2f * sin(f * 9 - t * .5f) * f; W[i] = .17f * (1 - .75f * f); }
            rimmed(m, n, 4, 0xFFFF8A10, 0xFFB02806, out);
            lick(m, X[n - 1], Y[n - 1], Z[n - 1], 0, .8f, k * .25f, .2f, out * wind, t, k + 7);
        }
        float kx = len - .9f * tight;                                                         // the knot, with its two loose ends
        FlowSoft.lump(m, kx, -.1f, 0, .2f * wind * out, .78f, SOOT, 2, t);
        for (int k = -1; k <= 1; k += 2) lick(m, kx, -.1f, 0, -.35f, .45f * k, .3f * k, .17f, out * wind, t, k + 3);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float g = i * TAU / n + t * .08f; lick(m, len + cos(g) * .9f * tight, -.6f + 1.1f * rnd(i, 4), sin(g) * .9f * tight, cos(g) * .3f, 1.1f, sin(g) * .3f, .24f, out * wind, t + i, i); }
        m.wave(len, 0, 0, 1, 0, 0, 1.3f, clamp((t - 10) / 8), GOLD);
    }

    // ------------------------------------------------------------------ Gambler's Base Run: burning footprints, a slide of fire and a blazing base where she arrives
    private void baseRun(MagicMesh m, float t, float dur, float len) {
        float g = -.98f, out = 1 - smooth((t - dur + 5) / 5);
        for (int i = 0, n = Math.max(4, (int) (len / .95f)); i < n; i++) {                       // footprints, one after another
            float x = .5f + (len - 1.6f) * i / (n - 1f), z = (i % 2 == 0 ? .34f : -.34f), on = smooth((t - i * .35f) / 1.5f);
            if (on <= 0) continue;
            float a = on * out;
            m.sign(SOFT, false, x, g + .01f, z, 0, 1, 0, .42f, 0, alpha(COAL, .8f * a)); m.sign(SOFT, true, x + .12f, g + .03f, z, 0, 1, 0, .2f, 0, alpha(ORANGE, a)); m.sign(SOFT, true, x - .17f, g + .03f, z, 0, 1, 0, .13f, 0, alpha(GOLD, a));
            lick(m, x, g, z, -.35f, .9f + .7f * rnd(i, 1), 0, .27f, a, t + i, i);
            lick(m, x - .18f, g, z * 1.2f, -.55f, .35f, z * .4f, .14f, a, t - i, i + 9);
        }
        for (int k = -1; k <= 1; k += 2) {                                                      // the two streaks from her legs
            int n = 12;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = mix(.3f, len, f * ease(t / 3)); X[i] = x; Y[i] = g + .38f + .3f * f + .09f * sin(x * 2.3f + k - t * .6f); Z[i] = k * (.85f + .35f * (1 - f)); W[i] = .03f + .36f * f; }
            flow(m, n, out, t * .3f + k);
        }
        for (int i = 0, n = m.some(12, 8); i < n; i++) {                                          // the start: two fans of fire thrown out and back
            float s = i % 2 == 0 ? 1 : -1, f = (i / 2) / 5f, live = 1 - smooth((t - 6 - f * 3) / 5);
            lick(m, 1.6f + .4f * f, g, s * (.9f + .3f * f), -.5f - .4f * f, (2.3f - 1.3f * f) * ease(t / 3), s * (1.0f + 1.4f * f) * ease(t / 3), .42f, out * live, t + i, i + 30);
        }
        ripple(m, .8f, g + .15f, 0, 0, 1, 0, 3.0f, clamp(t / 8), alpha(HOT, 1));
        float home = ease((t - 2) / 3);                                                          // the base she slides into
        if (home <= 0) return;
        float s = 1.25f * home, x = len;
        m.sign(SOFT, false, x, g, 0, 0, 1, 0, s * 1.7f, 0, alpha(COAL, .7f * out));
        box(m, x, g + .09f, 0, s * .62f, 0, s * .62f, 0, .08f, 0, -s * .62f, 0, s * .62f, 0xFFB86A10, 0xFFFFF0B0, out);
        box(m, x, g + .19f, 0, s * .4f, 0, s * .4f, 0, .02f, 0, -s * .4f, 0, s * .4f, 0xFFE8A020, 0xFFFFFFE0, out);
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float f = i / (float) n, q = f * 4, c = q < 1 ? 1 - 2 * frac(q) : q < 2 ? -1 : q < 3 ? -1 + 2 * frac(q) : 1, d = q < 1 ? 1 : q < 2 ? 1 - 2 * frac(q) : q < 3 ? -1 : -1 + 2 * frac(q); lick(m, x + (c + d) * s * .62f, g, (d - c) * s * .62f, (c + d) * .3f, (.9f + .6f * rnd(i, 3)) * home, (d - c) * .3f, .27f, out, t + i, i); }
        m.wave(x, g + .1f, 0, 0, 1, 0, 2.2f, clamp((t - 2) / 9), GOLD);
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float f = clamp((t - 2) / 10), q = i * TAU / n; m.sprite(SMOKE, false, x + cos(q) * 1.6f * ease(f), g + .25f + .4f * f, sin(q) * 1.6f * ease(f), .25f + .35f * f, q, alpha(0xFF6A5A48, .7f * (1 - f))); }
    }

    // ------------------------------------------------------------------ Cinder Jab: a short punch of fire, a cone of cinders and black coals
    private void cinderJab(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / 3.5f), e = t / dur, out = 1 - smooth((e - .45f) / .55f), tip = mix(1.7f, len, go), y0 = -.35f, z0 = .28f;
        for (int o = 0; o < 3; o++) {                                                            // the cone the fist drives out
            float k = o == 0 ? 1 : o == 1 ? .72f : .4f; int c = o == 0 ? DEEP : o == 1 ? ORANGE : GOLD;
            for (int i = 0; i < 6; i++) { float f = i / 5f; m.ring((tip - 1.5f) * f, .08f + 1.75f * k * f * (.6f + .4f * smooth(e * 2)), alpha(c, out * (1 - .55f * f * f) * (i == 0 ? .5f : 1))); }
            m.turned(FLAME, o == 2, 1.5f, y0, z0, 1, -.0f - y0 / len, -z0 / len, 14, 3 + o, 1.2f, -t * .22f, o * .3f, .15f, EVEN);
        }
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float g = i * TAU / n, c = cos(g), s = sin(g); lick(m, mix(1.7f, tip, .72f), y0 * .3f + c * .55f * go, z0 * .3f + s * .55f * go, 1.3f * go, c * 1.05f, s * 1.05f, .34f, out, t + i, i); }
        for (int i = 0, n = m.some(18, 10); i < n; i++) {                                        // the cinders: chips of coal with a red heart
            float f = ease(e * (1.4f + rnd(i, 1))), g = i * 2.4f, sp = .25f + 1.5f * rnd(i, 2), x = 1.7f + (len - .9f) * f * (.6f + .5f * rnd(i, 3)), y = y0 * (1 - f) + cos(g) * sp * f - .5f * e * e, z = z0 * (1 - f) + sin(g) * sp * f, s = .06f + .08f * rnd(i, 4), a = t * .7f + i;
            box(m, x, y, z, s * cos(a), s * sin(a), 0, -s * sin(a), s * cos(a), 0, 0, 0, s, 0xFF120404, i % 3 == 0 ? 0xFFFF8A10 : 0xFF6A1808, 1 - smooth((e - .7f) / .3f));
        }
        for (int k = 0; k < 2; k++) ripple(m, mix(1.8f, len, .35f + .45f * k), y0 * .3f, z0 * .3f, 1, 0, 0, .9f + .5f * k, clamp((t - 1 - k * 1.5f) / 7), alpha(HOT, 1));
        m.halo(1.8f, y0, z0, .4f, 1.0f * (1 - clamp(t / 5)), alpha(HOT, .7f));
        m.sprite(SPARK, true, tip, y0 * .1f, z0 * .1f, .65f * out, t * .9f, alpha(HOT, out));
    }

    // ------------------------------------------------------------------ Prison Kill Buckshot: a curving fire ball in a swarm of pellets (five of them); it shuts a cage of flame
    private void buckshot(MagicMesh m, float t, float dur, float len) {
        float way = dur * .72f, go = clamp(t / way), side = rnd((int) (len * 13), 3) * TAU, amp = 1.1f + 1.3f * rnd((int) (len * 17), 5), a = 1 - smooth((t - way) / (dur - way));
        int seed = (int) (len * 7);
        int n = 10;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = Math.max(0, go - (1 - f) * .45f), bow = sin(PI * g); X[i] = mix(1.7f, len, g); Y[i] = -.3f * (1 - g) + Math.abs(cos(side)) * amp * bow; Z[i] = sin(side) * amp * bow * 1.3f; W[i] = .05f + .5f * f * f; }
        float x = X[n - 1], y = Y[n - 1], z = Z[n - 1], dx = x - X[n - 3], dy = y - Y[n - 3], dz = z - Z[n - 3], l = Math.max(1e-3f, len(dx, dy, dz));
        flow(m, n, a, t * .3f + seed);
        ball(m, x, y, z, .75f, dx / l, dy / l, dz / l, a, t, seed);
        for (int i = 0, k = m.some(6, 4); i < k; i++) {                                          // the shot that flies with it
            float g = i * TAU / k + t * .55f, r = 1.45f + .25f * sin(t * .4f + i);
            float px = x - .2f * rnd(i, 1), py = y + cos(g) * r, pz = z + sin(g) * r;
            m.streak(STREAK, true, px - dx / l * .7f, py - dy / l * .7f, pz - dz / l * .7f, dx / l * .7f, dy / l * .7f, dz / l * .7f, .1f, alpha(CRIM, 0), alpha(GOLD, a));
            FlowSoft.lump(m, px, py, pz, .3f * a, .85f, SOOT, i, t);
        }
    }
    private void prison(MagicMesh m, float t, float dur, float p) {
        float shut = ease(t / 4), e = t / dur, out = 1 - smooth((e - .8f) / .2f), R = 1.35f * p, boom = smooth((t - dur * .5f) / 2), top = 2.1f, drop = (1 - shut) * 2.2f;
        for (int k = 0; k < 8; k++) {                                                            // bars slam down
            float g = k * TAU / 8 + .2f, rad = R * (1 + 1.5f * boom * boom); int n = 5;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = cos(g) * (rad + boom * f * .6f); Y[i] = -1 + f * (top + 1) + drop - boom * f * .5f; Z[i] = sin(g) * (rad + boom * f * .6f); W[i] = .14f * (1 - boom * .6f); }
            rimmed(m, n, 4, 0xFFFF9414, 0xFF7A1002, out * (1 - boom));
            lick(m, X[n - 1], Y[n - 1], Z[n - 1], 0, 1.1f, 0, .26f, out * (1 - boom), t + k, k);
        }
        for (int h = 0; h < 2; h++) {                                                            // the two hoops that hold them
            float y = h == 0 ? -.5f : 1.6f;
            if (boom < .7f && shut > .5f) hoop(m, 0, y + drop, 0, 0, 1, 0, R * (1 + 1.2f * boom), .12f, .18f, t * .03f, m.some(14, 10), 0xFF7A1002, 0xFFFFB020, out * (1 - boom));
        }
        blast(m, 0, .2f, 0, 2.4f * p, t - dur * .5f, dur * .5f, -1, 31);
        m.wave(0, -.92f, 0, 0, 1, 0, R * 2, clamp((t - 2) / 7), GOLD);
    }

    // ------------------------------------------------------------------ Smoulder Veil: six hanging banners of dim fire with burning hems turn round you, under your eyes
    private void veil(MagicMesh m, float t, float dur) {
        float a = smooth(t / 8) * (1 - smooth((t - dur + 14) / 14)), R = 1.55f;
        for (int k = 0; k < 6; k++) {                                                              // the banners: arched at the top, hanging in two points
            float from = k * TAU / 6 + t * .03f, wave = sin(t * .12f + k * 2.1f);
            for (int row = 0; row < 4; row++) for (int i = 0; i <= 6; i++) {
                float u = i / 6f, f = row / 3f, g = from + u * .52f, q = R * (1 + .16f * (1 - f) + .05f * sin(u * 7 + t * .14f + k)), top = 1.22f + .2f * sin(PI * u), low = .12f + .34f * Math.abs(sin(u * PI * 2)) + .08f * wave;
                m.node(cos(g) * q, mix(low, top, f), sin(g) * q, u * .9f, f * .7f - t * .012f, alpha(row == 0 ? 0xFFFF7A0C : row == 1 ? 0xFFB82206 : row == 2 ? 0xFF70100A : 0xFF4A0C08, a * a * (row == 0 ? 1 : row == 1 ? .8f : .62f)));
            }
            m.net(MOON, false, 7);
            for (int o = 0; o < 2; o++) {                                                          // the burning hem and the gold rim
                for (int i = 0; i <= 8; i++) {
                    float u = i / 8f, g = from + u * .52f, q = R * (o == 0 ? 1.17f : 1.01f), y = o == 0 ? .12f + .34f * Math.abs(sin(u * PI * 2)) + .08f * wave : 1.24f + .2f * sin(PI * u);
                    m.point(cos(g) * q, y, sin(g) * q, o == 0 ? .1f : .065f, alpha(o == 0 ? GOLD : ORANGE, a));
                }
                m.ribbon(RIBBON, false, 1, t * .05f + k);
            }
            for (int i = 0; i < 3; i++) { float g = from + i * .26f, q = R * 1.17f; lick(m, cos(g) * q, .16f + (i == 1 ? .02f : .3f), sin(g) * q, cos(g) * .25f, -.45f - .2f * rnd(k * 3 + i, 2), sin(g) * .25f, .17f, a, t + i + k, k * 3 + i); }
        }
        for (int i = 0, n = m.some(12, 8); i < n; i++) {                                           // great live coals that circle outside it
            float g = i * TAU / n - t * .05f, q = 2.05f + .2f * sin(i * 2.3f + t * .09f), y = .2f + 1.2f * rnd(i, 3) + .12f * sin(t * .2f + i), s = .07f + .06f * rnd(i, 4), glow = .5f + .5f * sin(t * .3f + i * 1.7f), c = cos(t * .2f + i), d = sin(t * .2f + i);
            box(m, cos(g) * q, y, sin(g) * q, s * c, 0, s * d, 0, s * .8f, 0, -s * d, 0, s * c, blend(0xFF2A0604, CRIM, glow), blend(0xFFB02A06, HOT, glow * glow), a);
            lick(m, cos(g) * q, y, sin(g) * q, sin(g) * .65f, .28f, -cos(g) * .65f, s, a, t + i, i + 120);
        }
        for (int i = 0, n = m.some(20, 8); i < n; i++) { float f = frac(t * .018f + rnd(i, 7)), g = rnd(i, 8) * TAU + t * .045f + f, q = R + .3f * f; m.sprite(SPARK, true, cos(g) * q, .2f + 1.8f * f, sin(g) * q, .08f, g * 3, alpha(GOLD, a * sin(PI * f))); }
        m.wave(0, .06f, 0, 0, 1, 0, 2.6f, clamp(t / 12), alpha(ORANGE, a));
    }

    // ------------------------------------------------------------------ Purgatory: Cremation: the fire grows hotter second by second, red to gold to white, searing in pulses
    private void cremation(MagicMesh m, float t, float dur, float r) {
        float heat = clamp(t / (dur - 12)), a = smooth(t / 3) * (1 - smooth((t - dur + 8) / 8)), R = r * (.5f + .5f * ease(t / 9)), high = .55f + 1.8f * heat;
        m.sign(SOFT, false, 0, .02f, 0, 0, 1, 0, R * 1.2f, 0, alpha(blend(0xFF240402, 0xFF8A3004, heat), .6f * a));
        for (int k = 0; k < 3; k++) {                                                             // three furnace rings, the inner ones light up later
            float rr = R * (1 - .28f * k), on = smooth((heat - .22f * k) * 3 + (k == 0 ? 1 : 0)) * a;
            if (on < .03f) continue;
            ringFire(m, 0, rr, m.some(26 - k * 7, 12 - k * 3), high * (1.25f - .22f * k) * (k == 0 ? 1 : .65f), .3f + .2f * heat, (k == 1 ? -1 : 1) * t * .02f, 0, -.12f * k, on, t * (1 + heat), k + 2);
        }
        for (int o = 0; o < 2; o++) {                                                              // the furnace wall
            int c = o == 0 ? blend(DEEP, GOLD, heat) : blend(ORANGE, HOT, heat);
            for (int i = 0; i < 4; i++) m.ring(high * (o == 0 ? .75f : .4f) * i / 3f, R * (1.02f - .02f * o + .03f * i * i / 3f), alpha(c, a * (i == 3 ? 0 : 1)));
            m.turned(FLAME, o == 1, 0, 0, 0, 0, 1, 0, 30, o == 0 ? 11 : 7, 1, -t * (.03f + .05f * heat) * (1 + o * .5f), t * .006f, .2f, EVEN);
        }
        float white = smooth((heat - .5f) * 2.2f);
        if (white > 0) for (int i = 0, n = m.some(26, 14); i < n; i++) { float g = i * TAU / n + t * .02f, h = high * (.35f + .3f * rnd(i, 9)); m.streak(LICK, true, cos(g) * R, h, sin(g) * R, 0, -h, 0, .2f, alpha(HOT, white * a), alpha(WHITE, white * a)); }
        float beat = frac(t / 20f);                                                                // one pulse a second
        m.wave(0, .15f, 0, 0, 1, 0, r * 1.15f, beat * 1.3f < 1 ? beat * 1.3f : 1, alpha(blend(ORANGE, HOT, heat), a));
        m.sign(CRACK, true, 0, .05f, 0, 0, 1, 0, R, .9f, alpha(blend(CRIM, HOT, heat), a * (.45f + .55f * (1 - beat))));
        for (int i = 0, n = m.some(34, 12); i < n; i++) {                                          // ash and embers going up
            float f = frac(t * (.02f + .02f * heat) + rnd(i, 3)), g = rnd(i, 4) * TAU + f * 2, q = R * (.35f + .65f * rnd(i, 5)), s = .02f + .025f * rnd(i, 6), y = .1f + (1.6f + 2 * heat) * f;
            if (i % 2 == 0) box(m, cos(g) * q, y, sin(g) * q, s * cos(t * .3f + i), s * sin(t * .3f + i), 0, -s * sin(t * .3f + i) * .3f, s * cos(t * .3f + i) * .3f, 0, 0, 0, s, 0xFF201818, 0xFF9A8A84, a * (1 - f));
            else m.sprite(SPARK, true, cos(g) * q, y, sin(g) * q, .1f, g, alpha(blend(ORANGE, HOT, heat), a * (1 - f)));
        }
    }

    // ------------------------------------------------------------------ Flame-Lightning Explosive Cannon: one fat beam of fire with lightning wound round it
    private void cannon(MagicMesh m, float t, float dur, float len) {
        float reach = ease(t / 3), out = 1 - smooth((t - dur + 6) / 6), end = mix(2.0f, len, reach), y0 = -.45f, z0 = .2f, thick = (.85f + .08f * sin(t * 2.3f)) * (1 - .6f * smooth((t - dur + 8) / 8));
        for (int o = 0; o < 3; o++) {
            float k = o == 0 ? 1.15f : o == 1 ? .82f : .42f; int c = o == 0 ? CRIM : o == 1 ? ORANGE : HOT;
            for (int i = 0; i < 12; i++) { float f = i / 11f, x = 1.8f + (end - 1.8f) * f, w = thick * k * (.22f + .78f * smooth((x - 1.8f) / 4.5f)) * (1 + .1f * sin(x * 2 - t * 2.1f)); m.ring(x - 1.8f, i == 11 ? w * .6f : w, alpha(c, out * (i == 0 ? .7f : 1) * (o == 0 ? .9f : 1))); }
            m.turned(o == 2 ? STREAK : FLAME, o == 2, 1.8f, y0 * .5f, z0 * .5f, 1, 0, 0, 16, o == 0 ? 4 : 3, len / 5f, -t * (.28f + .08f * o), t * .05f * o, .6f, EVEN);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float f = frac(i / (float) n + t * .06f), x = 2.4f + (end - 2.4f) * f, g = i * 2.4f, c = cos(g), s = sin(g); lick(m, x, c * thick * .8f, s * thick * .8f, -1.6f, c * .7f, s * .7f, .35f, out, t + i, i); }
        int beat = (int) (t * .7f);
        for (int k = 0; k < 3; k++) {                                                             // the lightning
            float px = 1.8f, py = y0 * .5f, pz = z0 * .5f;
            for (int i = 1; i <= 4; i++) {
                float x = 1.8f + (end - 1.8f) * i / 4f, g = i * 1.9f + k * TAU / 3 + beat * 1.7f, q = i == 4 ? .25f : thick * (1.15f + .45f * rnd(beat + i, k)), y = cos(g) * q, z = sin(g) * q;
                arc(m, px, py, pz, x, y, z, 6, .75f, .045f, beat * 13 + k * 31 + i, 1, out, 0xFF2448D0, 0xFF8AD0FF, 0xFFFFFFFF);
                px = x; py = y; pz = z;
            }
        }
        ball(m, 1.95f, y0, z0, .4f * ease(t / 2) * out, 1, 0, 0, out, t, 5);
        for (int i = 0; i < 3; i++) arc(m, 1.95f, y0, z0, 1.95f + .2f, y0 + .8f * cos(i * 2.1f + beat), z0 + .8f * sin(i * 2.1f + beat), 5, .35f, .025f, beat + i * 7, 1, out * .9f, 0xFF2448D0, 0xFF8AD0FF, 0xFFFFFFFF);
        ripple(m, 2.6f, 0, 0, 1, 0, 0, 2.8f, clamp(t / 9), alpha(HOT, 1));
        float mouth = 1 - smooth((t - 5) / 6);
        if (mouth > .03f) for (int i = 0; i < 8; i++) {      // fire and lightning thrown out round the muzzle
            float g = i * TAU / 8 + .2f, c = cos(g), s = sin(g), q = 2.4f * ease(t / 3);
            if (i % 2 == 0) arc(m, 2.2f, c * .5f, s * .5f, 2.5f, c * q, s * q, 6, .5f, .06f, beat + i * 3, 1, mouth * out, 0xFF2448D0, 0xFF8AD0FF, 0xFFFFFFFF);
            else lick(m, 2.3f, c * .6f, s * .6f, -.2f, c * q * .8f, s * q * .8f, .4f, mouth * out, t + i, i + 100);
        }
        blast(m, len, 0, 0, 2.6f, t - 2.5f, dur - 2.5f, -1.5f, 41);
    }

    // ------------------------------------------------------------------ Excelitius Leonum: a lion of flame, the soul of a fallen comrade, runs its foe down (four of them)
    private void lionRun(MagicMesh m, float t, float dur, float len) {
        float way = dur * .8f, go = clamp(t / way), born = smooth(t / 2.5f), out = 1 - smooth((t - way) / (dur - way));
        float size = .125f * (.45f + .55f * born), x = mix(3.4f, Math.max(3.6f, len - .9f), go * (.5f + .5f * go)), run = t * 1.25f, hop = Math.max(0, sin(run)) * .28f, y = -1.35f + hop;
        float fore = sin(run + .6f), hind = sin(run + PI + .6f);
        PaintFigure.rest(); PaintFigure.bend(0, .14f * sin(run + 1.6f), 0, 0); PaintFigure.bend(1, -.12f * sin(run + 1.6f), 0, 0); PaintFigure.bend(2, .3f, 0, 0);
        PaintFigure.bend(3, -.65f * fore, 0, 0); PaintFigure.bend(4, -.65f * sin(run + .1f), 0, 0); PaintFigure.bend(5, -.6f * hind, 0, 0); PaintFigure.bend(6, -.6f * sin(run + PI + .1f), 0, 0); PaintFigure.bend(7, .3f * sin(run), .25f * sin(run * .6f), 0);
        LION.draw(m, x, y, 0, size, PI / 2, 0, -99, 99, .1f, alpha(WHITE, out));
        float s = size / .062f;
        for (int i = 0, n = m.some(5, 4); i < n; i++) {                                            // mane and back stream with fire
            float g = i / (float) (n - 1);
            lick(m, x + (.3f - 1.6f * g) * s, y + (1.7f - .25f * g) * s, .5f * sin(i * 2.6f) * s, -(.7f + .5f * rnd(i, 1)) * s, .55f * s, .6f * sin(i * 2.6f), .22f * s, out * born, t + i, i);
        }
        int n = 11;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), q = mix(1.9f, x - .9f * s, f); X[i] = q; Y[i] = -.75f + .22f * sin(q * 1.5f - t * .5f) * (1 - f); Z[i] = .15f * sin(q * 1.1f + t * .4f) * (1 - f); W[i] = .03f + .38f * f * f; }
        flow(m, n, out * born, t * .3f);
        for (int i = 0; i < 3; i++) { float q = x - .9f - i * 1.3f; if (q > 2.2f) { m.sign(SOFT, false, q, -1.48f, i % 2 == 0 ? .3f : -.3f, 0, 1, 0, .3f, 0, alpha(COAL, .7f * out)); lick(m, q, -1.5f, i % 2 == 0 ? .3f : -.3f, -.25f, .55f, 0, .18f, out * (1 - .2f * i), t + i, i); } }
        if (born < 1) for (int i = 0; i < 6; i++) { float g = i * TAU / 6; lick(m, 3.0f + cos(g) * .5f, -1.3f, sin(g) * .5f, -cos(g) * .2f, 2.2f * born, -sin(g) * .2f, .28f, 1 - born * born, t, i); }
    }
    /** The pounce: three claw marks of fire rake across the foe and it goes up in flames. */
    private void pounce(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, out = 1 - smooth((e - .55f) / .45f), R = 2.0f * p;
        m.facing(0, 0, 0, FACE);
        for (int k = -1; k <= 1; k++) {
            float cut = ease((t - 1 - k * .7f - .7f) / 3.5f); if (cut <= 0) continue; int n = 10;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f) * cut, u = (-.95f + 1.7f * f + k * .62f) * p * 1.5f, v = (1.35f - 2.35f * f + .3f * sin(PI * f) + k * .14f) * p * 1.3f + .35f, w = .7f;
                X[i] = FACE[3] * u + FACE[6] * v + FACE[0] * w; Y[i] = FACE[4] * u + FACE[7] * v + FACE[1] * w; Z[i] = FACE[5] * u + FACE[8] * v + FACE[2] * w; W[i] = .36f * p * sin(PI * (.04f + .92f * i / (n - 1f))) * (1 - .4f * e);
            }
            flow(m, n, out, t * .2f + k);
        }
        blast(m, 0, -.2f, 0, R * .85f, t - 3, dur - 3, -1, 51);
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float g = i * TAU / n; lick(m, cos(g) * .5f, -1, sin(g) * .5f, 0, (1.2f + rnd(i, 2)) * ease((t - 4) / 5), 0, .3f, out * smooth(t - 4), t + i, i); }
    }

    // ------------------------------------------------------------------ Purgatory: Flame Burial: the fiercest flame wraps her tight, with blazing gauntlets at her sides
    private void burial(MagicMesh m, float t, float dur) {
        float a = smooth(t / 6) * (1 - smooth((t - dur + 14) / 14)), in = ease(t / 10);
        m.sign(SOFT, false, 0, .02f, 0, 0, 1, 0, 1.25f, 0, alpha(0xFF2A0602, .65f * a));
        for (int k = 0; k < 4; k++) {                                                              // white-hot bands winding up from her feet
            int n = 16;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), climb = f * 1.4f * in, g = k * TAU / 4 + t * .17f + f * 3.6f, q = .7f - .22f * sin(PI * f * .8f);
                X[i] = cos(g) * q; Y[i] = .06f + climb; Z[i] = sin(g) * q; W[i] = .15f * sin(PI * (.08f + .84f * f)) + .02f;
            }
            flow(m, n, a, t * .3f + k * .3f);
            for (int i = 0; i < n; i++) m.point(X[i], Y[i] + .02f, Z[i], W[i] * .22f, alpha(HOT, a * (i == 0 || i == n - 1 ? 0 : 1)));
            m.ribbon(STREAK, true, 1.5f, -t * .2f);
        }
        ringFire(m, 0, .72f, m.some(14, 9), .4f, .15f, t * .09f, .35f, .25f, a, t, 8);
        for (int k = -1; k <= 1; k += 2) {                                                         // the gauntlets
            float y = .78f + .07f * sin(t * .16f + k), z = k * 1.3f;
            PaintFigure.rest(); FIST.draw(m, .15f, y, z, .05f * in, PI / 2, -.08f, -99, 99, .1f, alpha(WHITE, a));
            for (int i = 0; i < 5; i++) lick(m, -.32f - .09f * i, y - .05f, z + .07f * sin(i * 2.1f), -.4f - .1f * i, .42f - .05f * i, k * .06f, .2f, a, t + i * 2, i + k * 6);
            m.halo(.15f, y, z, .3f, .8f, alpha(ORANGE, .35f * a));
        }
        for (int i = 0, n = m.some(8, 5); i < n; i++) {                                            // a mantle of flame down her back
            float g = PI + (i / (n - 1f) - .5f) * 1.9f, c = cos(g), s = sin(g);
            lick(m, c * .62f, .35f + .14f * sin(i * 2f), s * .62f, c * .55f, .85f, s * .55f, .26f, a, t + i, i + 30);
        }
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float f = frac(t * .04f + rnd(i, 3)), g = rnd(i, 4) * TAU + t * .1f, q = .75f + .5f * f; m.sprite(SPARK, true, cos(g) * q, 2.2f * f, sin(g) * q, .07f, g, alpha(HOT, a * (1 - f))); }
    }
}
