package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The flowing magic of the party heroes' casts, over their solid shapes (assets .../party_fx): the same pieces the follower moves are made of. The caster stands at 0,0,0 looking along +z; a thrown move is
 * drawn to z = 12 and stretched or moved to the real place. Cost: client only, drawn by the follower effect layer under its caps.
 */
final class PartyMagic {
    private PartyMagic() {}

    static final int HOT = 0xFFFFE070, EMBER = 0xFFFF8A24, FIRE = 0xFFFF4A10, RED = 0xFFB81404, PALE = 0xFFFFEFC0, VIOLET = 0xFF9048F4, DEEP = 0xFF4A1C9C, LILAC = 0xFFCDA6FF;
    static final int WHITE = 0xFFFFF8FF, NIGHT = 0xFF0E0620, ROSE = 0xFFE868D8, GOLD = 0xFFFFC85A,
            ICE1 = 0xFFD8F6FF, ICE2 = 0xFF6CC0FF, BOLTY = 0xFFFFF27A, BOLTO = 0xFFFFB818,
            MINT = 0xFFCFFFE0, LEAF1 = 0xFF4CD888, BLUE = 0xFF4E86FF, SKY = 0xFFA8D4FF;
    static final float TAU = 6.2832f, HAND = 1.35f;

    /** Whether this move has flowing magic here. */
    static boolean has(String move) { return ALL.contains(move) || DogoraMagic.ALL.contains(move) || KrenaMagic.ALL.contains(move) || KeelMagic.ALL.contains(move) || SophieMagic.ALL.contains(move) || FormarMagic.ALL.contains(move) || MerleMagic.ALL.contains(move) || LukeMagic.ALL.contains(move) || RosalinaMagic.ALL.contains(move) || IgunomasMagic.ALL.contains(move) || ShiaMagic.ALL.contains(move); }

    private static final java.util.Set<String> ALL = java.util.Set.of("party_cecile_meteor", "party_cecile_great_meteor", "party_cecile_twin_meteor", "party_cecile_fire", "party_cecile_ice", "party_cecile_lightning",
            "party_cecile_light", "party_cecile_wind", "party_cecile_star_spark", "party_cecile_star_veil", "party_cecile_mana_ring", "party_cecile_store", "party_cecile_mind", "party_cecile_abyss", "party_cecile_chain");

    static void draw(String move, MagicMesh m, float t) {
        if (DogoraMagic.ALL.contains(move)) { DogoraMagic.draw(move, m, t); return; }
        if (KrenaMagic.ALL.contains(move)) { KrenaMagic.draw(move, m, t); return; }
        if (KeelMagic.ALL.contains(move)) { KeelMagic.draw(move, m, t); return; }
        if (SophieMagic.ALL.contains(move)) { SophieMagic.draw(move, m, t); return; }
        if (FormarMagic.ALL.contains(move)) { FormarMagic.draw(move, m, t); return; }
        if (MerleMagic.ALL.contains(move)) { MerleMagic.draw(move, m, t); return; }
        if (LukeMagic.ALL.contains(move)) { LukeMagic.draw(move, m, t); return; }
        if (RosalinaMagic.ALL.contains(move)) { RosalinaMagic.draw(move, m, t); return; }
        if (IgunomasMagic.ALL.contains(move)) { IgunomasMagic.draw(move, m, t); return; }
        if (ShiaMagic.ALL.contains(move)) { ShiaMagic.draw(move, m, t); return; }
        switch (move) {
            case "party_cecile_meteor" -> meteor(m, t, 0, 12, -5, 13, 6, 1.1f, 17, 0);
            case "party_cecile_great_meteor" -> meteor(m, t, 0, 12, -3, 17, 4, 2.3f, 24, 3);
            case "party_cecile_twin_meteor" -> { meteor(m, t, -1.6f, 11, -8, 13, 5, 1f, 17, 5); meteor(m, t - 3, 1.6f, 13, 8, 14, 7, 1f, 17, 9); }
            case "party_cecile_fire" -> fire(m, t);
            case "party_cecile_ice" -> ice(m, t);
            case "party_cecile_lightning" -> lightning(m, t);
            case "party_cecile_light" -> lightBeam(m, t);
            case "party_cecile_wind" -> wind(m, t);
            case "party_cecile_star_spark" -> starSpark(m, t);
            case "party_cecile_star_veil" -> veil(m, t);
            case "party_cecile_mana_ring" -> manaRing(m, t);
            case "party_cecile_store" -> store(m, t);
            case "party_cecile_mind" -> mind(m, t);
            case "party_cecile_abyss" -> abyss(m, t);
            case "party_cecile_chain" -> chain(m, t);
            default -> { }
        }
    }

    // ------------------------------------------------------------------ shared
    /** 0 to 1 as it opens, back to 0 as the move ends at {@code n}. */
    static float life(float t, float n, float out) { return smooth(t / 4) * (1 - smooth((t - n + out) / out)); }

    static void sparks(MagicMesh m, float x, float y, float z, float age, float r, int hot, int cool, int n, int salt) {
        if (age <= 0 || age >= 1) return;
        float left = 1 - age, e = ease(age);
        for (int i = 0, k = m.some(n, n / 2); i < k; i++) {
            float up = 1 - 2 * rnd(i, salt), a = i * 2.4f, w = (float) Math.sqrt(Math.max(0, 1 - up * up)), d = r * e * (0.4f + 0.6f * rnd(i, salt + 1)), dx = cos(a) * w, dy = Math.abs(up), dz = sin(a) * w;
            m.streak(SPARK, true, x + dx * d, y + dy * d - r * 0.5f * age * age, z + dz * d, dx * left * r * 0.25f, (dy - age) * left * r * 0.25f, dz * left * r * 0.25f, 0.06f + 0.05f * left, alpha(cool, left), alpha(hot, left));
        }
    }

    /** A blow that lands: a flash, two waves on the ground, the cracked earth, a burst of fire or light and smoke. */
    static void impact(MagicMesh m, float x, float z, float age, float r, int hot, int mid, int dark, boolean scorch) {
        if (age < 0 || age >= 1) return;
        float left = 1 - age, open = ease(age * 3);
        m.sign(SOFT, true, x, 0.05f, z, 0, 1, 0, r * 1.2f * open, 0, alpha(mid, 0.75f * left));
        if (scorch) { m.sign(CRACK, false, x, 0.06f, z, 0, 1, 0, r * 1.05f * open, x, alpha(NIGHT, 0.8f * smooth(left * 2))); m.sign(CRACK, true, x, 0.08f, z, 0, 1, 0, r * 1.05f * open, x, alpha(blend(hot, mid, age), smooth(left * 2))); }
        m.wave(x, 0.14f, z, 0, 1, 0, r * 1.35f, clamp(age * 1.6f), hot);
        m.wave(x, 0.5f, z, 0, 1, 0, r * 0.9f, clamp(age * 1.6f - 0.2f), mid);
        m.light(x, r * 0.35f, z, r * 0.9f * left * left + 0.2f, mid, 0.5f * left);      // kept low: a bright flash here washed the fire out to white in the game
        m.sprite(SPARK, true, x, r * 0.3f, z, r * 1.1f * left * left * left, 0, alpha(PALE, 0.7f * left));
        for (int i = 0, n = m.some(11, 6); i < n; i++) {                        // tongues of fire or light standing in it
            float a = i * 2.4f, d = r * 0.75f * (float) Math.sqrt(rnd(i, 71)) * open, h = r * (0.7f + 1.1f * rnd(i, 72)) * ease(age * 4) * left;
            if (h < 0.1f) continue;
            for (int q = 0; q <= 4; q++) { float f = q / 4f; m.point(x + cos(a) * d + 0.15f * h * f * sin(age * 30 + i), 0.05f + h * f, z + sin(a) * d, r * 0.17f * (0.5f + 1.6f * f - 2f * f * f), alpha(f < 0.35f ? blend(hot, mid, f * 3) : blend(mid, dark, (f - 0.35f) * 1.6f), left * 0.85f * (1 - 0.6f * f))); }
            m.ribbon(FLAME, true, 0.8f, age * 3 + i * 0.37f);
        }
        for (int i = 0, n = m.some(9, 5); i < n; i++) {
            float a = i * 2.4f + 1, d = r * (0.3f + 1.0f * ease(age));
            m.sprite(SMOKE, false, x + cos(a) * d, 0.3f + r * 0.5f * age * (0.5f + rnd(i, 73)), z + sin(a) * d, r * (0.25f + 0.35f * age), a + age, alpha(blend(dark, NIGHT, 0.6f), 0.6f * smooth(age * 6) * left));
        }
        sparks(m, x, 0.3f, z, age, r * 2.0f, hot, mid, 26, 74);
    }

    /** The small circle at her hand that the bolt leaves through. */
    static void hand(MagicMesh m, float t, int sigil, int outer, int inner, float r) {
        float open = clamp(t / 4), broken = smooth((t - 9) / 6);
        if (broken >= 1) return;
        m.sigil(sigil, 0, HAND, 0.95f, 0, 0, 1, r, t * 0.12f, 0.12f, open, broken, outer, inner);
        m.light(0, HAND, 1.0f, r * 0.9f * (1 - broken), inner, 0.6f * (1 - broken));
    }

    static float head(float t) { return 0.9f + 11.1f * clamp((t - 2) / 8); }

    /** A tail that streams from {@code z} back toward the hand: a soft sheath and two twisting strands. */
    static void tail(MagicMesh m, float t, float z, float len, float half, int hot, int mid, int dark, int picture, float on) {
        float from = Math.max(1f, z - len);
        if (z - from < 0.2f || on <= 0) return;
        for (int o = 0; o < 3; o++) {
            for (int q = 0; q <= 12; q++) {
                float f = q / 12f, Z = mix(from, z, f), turn = Z * 2.4f - t * 0.9f + o * TAU / 2, off = o == 0 ? 0 : half * 0.7f * (1 - f);
                m.point(cos(turn) * off, HAND + sin(turn) * off, Z, half * (o == 0 ? 1.6f : 0.6f) * (0.1f + 0.9f * f), alpha(o == 0 ? blend(dark, mid, f) : blend(mid, hot, f), on * f * (o == 0 ? 0.8f : 0.95f)));
            }
            m.ribbon(o == 0 ? picture : RIBBON, true, o == 0 ? 1.6f : 3f, -t * 0.14f + o * 0.31f);
        }
    }

    /** A crescent cut: a band along an arc in the plane of u and v, thick in the middle, a white edge outside. */
    static void slash(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float r, float width, float from, float to, int col, int edge, float on) {
        if (to - from < 0.05f || on <= 0.02f) return;
        float ul = (float) Math.sqrt(ux * ux + uy * uy + uz * uz), vl = (float) Math.sqrt(vx * vx + vy * vy + vz * vz);
        ux /= ul; uy /= ul; uz /= ul; vx /= vl; vy /= vl; vz /= vl;
        for (int o = 0; o < 3; o++) {
            float k = o == 0 ? r - width * 0.3f : o == 1 ? r : r + width * 0.45f;
            for (int q = 0; q <= 14; q++) {
                float f = q / 14f, a = mix(from, to, f), c = cos(a) * k, d = sin(a) * k, w = width * (float) Math.sin(3.1416f * (0.06f + 0.88f * f)) * (o == 0 ? 1.1f : o == 1 ? 0.55f : 0.09f);
                m.point(x + ux * c + vx * d, y + uy * c + vy * d, z + uz * c + vz * d, w, alpha(o == 2 ? edge : col, on * (o == 0 ? 0.55f : 1) * (0.25f + 0.75f * f)));
            }
            m.ribbon(o == 0 ? FLAME : o == 1 ? STREAK : RIBBON, true, o == 0 ? 2f : 1f, -from * 0.3f);
        }
    }

    /** Fire, light or spirit standing round a place: tongues that flicker up from a ring. */
    static void aura(MagicMesh m, float t, float x, float y, float z, float r, float h, int hot, int mid, int dark, int n, float on) {
        if (on <= 0.02f) return;
        for (int i = 0, k = m.some(n, n / 2); i < k; i++) {
            float a = i * 2.4f, e = frac(t * 0.07f + rnd(i, 41)), d = r * (0.75f + 0.45f * rnd(i, 42)) * (1 - 0.3f * e), tall = h * (0.45f + 0.7f * rnd(i, 43)) * (1 - 0.5f * e), base = y + h * 0.45f * e;
            for (int q = 0; q <= 5; q++) { float f = q / 5f; m.point(x + cos(a) * d * (1 - 0.3f * f) + 0.12f * f * sin(t * 0.6f + i + f * 3), base + tall * f, z + sin(a) * d * (1 - 0.3f * f), r * 0.3f * (0.3f + 1.7f * f - 1.9f * f * f), alpha(f < 0.35f ? blend(hot, mid, f * 2.8f) : blend(mid, dark, (f - 0.35f) * 1.6f), on * (1 - 0.65f * f) * (1 - e))); }
            m.ribbon(FLAME, true, 0.8f, t * 0.09f + i * 0.37f);
        }
    }

    /** A circle under the feet (or anywhere flat): the sigil writes itself, a soft light lies on it, it breaks up at the end. */
    static void circle(MagicMesh m, int sigil, float x, float z, float r, float t, float in, float out, float end, int outer, int inner) {
        float on = smooth(t / Math.max(1, in)) * (1 - smooth((t - end + out) / out));
        if (on <= 0.02f) return;
        m.sigil(sigil, x, 0.07f, z, 0, 1, 0, r, t * 0.03f, 0.03f, clamp(t / Math.max(1, in)), smooth((t - end + out) / out), outer, inner);
        m.sign(SOFT, true, x, 0.05f, z, 0, 1, 0, r * 1.15f, 0, alpha(outer, 0.45f * on));
    }

    /** A column of light: a white core, a coloured sheath, a soft outer glow, from the ground up to {@code h}. */
    static void pillar(MagicMesh m, float t, float x, float y, float z, float r, float h, int col, int pale, float on) {
        if (on <= 0.02f) return;
        for (int o = 0; o < 3; o++) {
            float k = o == 0 ? 0.3f : o == 1 ? 0.75f : 1.4f;
            m.ring(0, r * k * 1.3f, alpha(o == 0 ? WHITE : col, on)); m.ring(h * 0.15f, r * k, alpha(o == 0 ? WHITE : o == 1 ? col : pale, on * (o == 2 ? 0.45f : 0.95f))); m.ring(h, r * k * 0.7f, alpha(col, 0));
            m.turned(o == 0 ? RIBBON : o == 1 ? STREAK : SOFT, true, x, y, z, 0, 1, 0, 14, o == 2 ? 2 : 3, 2.2f, -t * (0.2f - 0.05f * o), t * 0.03f * (o - 1), 0.5f, CORE);
        }
        m.light(x, y + 0.6f, z, r * 3f, col, 0.6f * on);
    }

    /** Small signs of light that ride round and up: petals, notes, motes. */
    static void motes(MagicMesh m, float t, float x, float z, float r, float h, int a, int b, int n, float size, float rise, float on) {
        if (on <= 0.02f) return;
        for (int i = 0, k = m.some(n, n / 2); i < k; i++) {
            float g = i * 2.4f + t * 0.03f, d = r * (0.25f + 0.75f * rnd(i, 51)), e = frac(t * rise + rnd(i, 52));
            m.sprite(SPARK, true, x + cos(g) * d, h * e, z + sin(g) * d, size * (0.6f + rnd(i, 53)), t * 0.1f + i, alpha(i % 2 == 0 ? a : b, on * (1 - e) * smooth(e * 8)));
        }
    }

    /** A flying head with its trail from the hand to z = 12, and its burst there. */
    static void comet(MagicMesh m, float t, float start, float flight, float x, float hot0, int hot, int mid, int dark, int picture, float size) {
        float q = (t - start) / flight;
        if (q >= 0 && q < 1) {
            float z = 1 + 11 * q;
            for (int o = 0; o < 2; o++) {
                for (int k = 0; k <= 10; k++) { float f = k / 10f, Z = Math.max(1, z - (1 - f) * 4f); m.point(x + (o == 1 ? 0.12f * sin(Z * 3 - t) : 0), HAND + hot0 + (o == 1 ? 0.12f * cos(Z * 3 - t) : 0), Z, size * (o == 0 ? 0.55f : 0.2f) * (0.1f + 0.9f * f), alpha(o == 0 ? blend(dark, mid, f) : blend(mid, hot, f), f)); }
                m.ribbon(o == 0 ? picture : RIBBON, true, 2f, -t * 0.13f);
            }
            m.halo(x, HAND + hot0, z, size * 0.3f, size * 1.5f, alpha(mid, 0.75f)); m.sprite(SPARK, true, x, HAND + hot0, z, size * 1.2f, t * 0.2f, WHITE);
        }
        float a = (t - start - flight) / 8;
        if (a >= 0 && a < 1) { m.wave(x, HAND, 12, 0, 0, 1, size * 3, a, hot); m.light(x, HAND, 12, size * 3f * (1 - a) + 0.2f, mid, 1 - a); m.sprite(SPARK, true, x, HAND, 12, size * 4f * (1 - a), a, alpha(WHITE, 1 - a)); sparks(m, x, HAND, 12, a, size * 4, WHITE, mid, 22, (int) (x * 7) + 61); }
    }

    // ------------------------------------------------------------------ the meteors
    private static void meteor(MagicMesh m, float t, float tx, float tz, float sx, float sy, float sz, float r, float hit, int salt) {
        if (t < 0) return;
        float dx = tx - sx, dy = -sy, dz = tz - sz, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= l; dy /= l; dz /= l;
        float sky = smooth(t / 5), gone = smooth((t - hit + 3) / 5);
        if (gone < 1) m.sigil(SIGIL_STAR, sx, sy, sz, dx, dy, dz, r * 2.9f, t * 0.06f + salt, 0.35f, clamp(t / 6), gone, VIOLET, LILAC);
        m.light(sx, sy, sz, r * 2.4f * sky * (1 - gone), VIOLET, 0.6f * (1 - gone));
        float mark = smooth((t - 2) / 6) * (1 - smooth((t - hit) / 2));
        if (mark > 0) { m.sigil(SIGIL_DRAGON, tx, 0.07f, tz, 0, 1, 0, r * 2.6f, -t * 0.08f, 0.02f, clamp((t - 2) / 8), 0, alpha(FIRE, mark), alpha(HOT, 0.8f * mark)); m.sign(SOFT, true, tx, 0.04f, tz, 0, 1, 0, r * 2.8f, 0, alpha(RED, 0.5f * mark)); }
        if (t > 3 && t < hit) {
            float f = (float) Math.pow(clamp((t - 3) / (hit - 3)), 1.6), x = sx + (tx - sx) * f, y = sy * (1 - f), z = sz + (tz - sz) * f, len = r * 8 * clamp(f * 2.2f);
            for (int o = 0; o < 3; o++) {                                       // smoke-red coat, fire, white heart
                for (int q = 0; q <= 12; q++) {
                    float k = q / 12f, back = len * (1 - k), wob = r * (o == 0 ? 0.35f : 0.12f) * (1 - k) * sin(k * 13 + t * 1.1f + o + salt);
                    m.point(x - dx * back + wob, y - dy * back, z - dz * back + wob, r * (o == 0 ? 1.45f : o == 1 ? 0.95f : 0.34f) * (0.08f + 0.92f * k) * (1 - 0.7f * smooth((k - 0.75f) * 4)), alpha(o == 0 ? blend(RED, FIRE, k) : o == 1 ? blend(FIRE, HOT, k) : blend(EMBER, WHITE, k), 0.2f + 0.8f * k));
                }
                m.ribbon(o == 2 ? RIBBON : FLAME, true, 1.4f + o * 0.5f, -t * (0.1f + 0.04f * o));
            }
            for (int k = 0; k < 2; k++) {                                       // the torn coat of flame round the stone
                m.ring(r * 1.35f, 0.05f, alpha(HOT, 0.95f)); m.ring(r * 0.7f, r * (1.0f + 0.2f * k), alpha(EMBER, 0.85f)); m.ring(-r * 0.6f, r * (1.25f + 0.2f * k), alpha(FIRE, 0.8f)); m.ring(-r * 3.4f, r * 0.45f, alpha(RED, 0.05f));
                m.turned(FLAME, true, x, y, z, dx, dy, dz, 14, 2, 1.3f, t * (0.14f + 0.05f * k), t * 0.04f * (k == 0 ? 1 : -1), 0.4f, CORE);
            }
            m.halo(x, y, z, r, r * 3.6f, alpha(FIRE, 0.65f));
            m.light(x + dx * r, y + dy * r, z + dz * r, r * 1.9f, HOT, 0.8f);
            for (int i = 0, n = m.some(16, 8); i < n; i++) {
                float e = frac(t * 0.13f + rnd(i, 30 + salt)), a = i * 2.4f, d = r * (0.7f + 2 * e), back = len * 0.7f * e;
                m.streak(SPARK, true, x - dx * back + cos(a) * d, y - dy * back + sin(a) * d * 0.6f, z - dz * back + sin(a) * d, -dx * r, -dy * r, -dz * r, 0.07f * r, alpha(HOT, 1 - e), alpha(RED, 0.6f * (1 - e)));
            }
            for (int i = 0; i < 5; i++) { float e = (i + 1) / 6f; m.sprite(SMOKE, false, x - dx * len * e, y - dy * len * e, z - dz * len * e, r * (0.6f + e), i + t * 0.05f, alpha(0xFF3A1A18, 0.55f * (1 - e) * clamp(f * 3))); }
        }
        impact(m, tx, tz, (t - hit) / 13, r * 3.2f, HOT, FIRE, RED, true);
    }

    // ------------------------------------------------------------------ the five bolts and the star spark
    private static void fire(MagicMesh m, float t) {
        hand(m, t, SIGIL_DRAGON, FIRE, HOT, 0.95f);
        float z = head(t);
        if (t >= 2 && t < 10) {
            tail(m, t, z, 4.5f, 0.42f, HOT, FIRE, RED, FLAME, 1);
            for (int k = 0; k < 2; k++) { m.ring(0.55f, 0.03f, HOT); m.ring(0.15f, 0.42f + 0.08f * k, alpha(EMBER, 0.9f)); m.ring(-0.5f, 0.38f, alpha(FIRE, 0.8f)); m.ring(-1.5f, 0.1f, alpha(RED, 0.05f)); m.turned(FLAME, true, 0, HAND, z, 0, 0, 1, 12, 2, 1.2f, t * (0.2f + 0.07f * k), t * 0.1f * (k == 0 ? 1 : -1), 0.5f, CORE); }
            m.halo(0, HAND, z, 0.25f, 1.3f, alpha(EMBER, 0.8f)); m.sprite(SPARK, true, 0, HAND, z, 1.0f, t * 0.3f, WHITE);
        }
        float a = (t - 10) / 9;
        if (a >= 0 && a < 1) {
            float left = 1 - a;
            m.wave(0, HAND, 12, 0, 0, 1, 2.4f, a, HOT); m.light(0, HAND, 12, 3f * left * left + 0.2f, EMBER, left); m.sprite(SPARK, true, 0, HAND, 12, 3.6f * left * left, 0, alpha(PALE, left));
            for (int i = 0, n = m.some(12, 6); i < n; i++) { float g = i * 2.4f, d = 1.7f * ease(a) * (0.4f + 0.6f * rnd(i, 3)); m.sprite(FLAME, true, cos(g) * d, HAND + sin(g) * d * 0.7f + a, 12 + sin(g * 1.7f) * d * 0.5f, 0.3f + 0.8f * left, g + a * 2, alpha(blend(HOT, RED, a * 1.3f), left)); }
            sparks(m, 0, HAND, 12, a, 3f, HOT, FIRE, 22, 5);
        }
    }

    private static void ice(MagicMesh m, float t) {
        hand(m, t, SIGIL_FROST, ICE2, ICE1, 0.95f);
        float z = head(t);
        if (t >= 2 && t < 10) {
            tail(m, t, z, 4f, 0.3f, ICE1, ICE2, BLUE, STREAK, 0.9f);
            for (int i = 0; i < 6; i++) { float a = t * 0.6f + TAU * i / 6; m.shard(cos(a) * 0.45f, HAND + sin(a) * 0.45f, z - 0.3f * (i % 2), cos(a) * 0.15f, sin(a) * 0.15f, 1.0f, 0.11f, a, alpha(ICE1, 0.95f)); }
            m.shard(0, HAND, z, 0, 0, 1.9f, 0.26f, t * 0.3f, WHITE); m.halo(0, HAND, z, 0.3f, 1.2f, alpha(ICE2, 0.75f));
            for (int i = 0, n = m.some(14, 7); i < n; i++) m.sprite(SPARK, true, (rnd(i, 1) - 0.5f) * 1.4f, HAND + (rnd(i, 2) - 0.5f) * 1.4f, Math.max(1, z - 4 * rnd(i, 3)), 0.1f + 0.12f * rnd(i, 4), t, alpha(WHITE, 0.9f));
        }
        float g = ease((t - 10) / 4), gone = smooth((t - 19) / 6);
        if (t >= 10 && gone < 1) {
            float on = 1 - gone;
            m.sign(RIME, true, 0, 0.07f, 12, 0, 1, 0, 0.01f, 0, ICE1);
            m.sigil(SIGIL_FROST, 0, 0.09f, 12, 0, 1, 0, 2.6f * g, t * 0.03f, 0.02f, g, gone, ICE2, ICE1);
            m.sign(SOFT, true, 0, 0.05f, 12, 0, 1, 0, 3.0f * g, 0, alpha(BLUE, 0.6f * on));
            for (int i = 0, n = m.some(13, 8); i < n; i++) {                     // crystals that stand out of the ground
                float a = i * 2.4f, r = 0.3f + 1.5f * rnd(i, 5), h = (0.8f + 2.0f * rnd(i, 6) * (1.6f - r)) * g * on;
                if (h > 0.1f) m.shard(cos(a) * r, h * 0.45f, 12 + sin(a) * r, cos(a) * r * 0.25f * h, h, sin(a) * r * 0.25f * h, 0.16f + 0.1f * rnd(i, 7), a, alpha(i % 3 == 0 ? ICE1 : ICE2, 0.92f));
            }
            m.wave(0, 0.2f, 12, 0, 1, 0, 3.2f, clamp((t - 10) / 9), ICE1); m.light(0, 1, 12, 2.6f * (1 - smooth((t - 10) / 10)) + 0.3f, ICE1, 0.8f * on);
            sparks(m, 0, 0.6f, 12, (t - 10) / 12, 3f, WHITE, ICE2, 22, 8);
            for (int i = 0, n = m.some(10, 5); i < n; i++) m.sprite(CLOUD, false, cos(i * 2.4f) * (0.8f + g), 0.35f, 12 + sin(i * 2.4f) * (0.8f + g), 0.5f + 0.5f * g, i + t * 0.02f, alpha(0xFFBFE6FF, 0.35f * on));
        }
    }

    /** A jagged bolt from one point to another, redrawn every other tick. */
    static void strike(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float half, float sway, int salt, float on) {
        if (on <= 0.02f) return;
        for (int o = 0; o < 3; o++) {
            for (int q = 0; q <= 10; q++) {
                float f = q / 10f, k = q == 0 || q == 10 ? 0 : sway;
                m.point(mix(ax, bx, f) + (rnd(q, salt) - 0.5f) * k, mix(ay, by, f) + (rnd(q, salt + 1) - 0.5f) * k, mix(az, bz, f) + (rnd(q, salt + 2) - 0.5f) * k, half * (o == 0 ? 4f : o == 1 ? 1.5f : 0.6f), alpha(o == 0 ? BOLTO : o == 1 ? BOLTY : WHITE, on * (o == 0 ? 0.45f : 1)));
            }
            m.ribbon(o == 0 ? SOFT : o == 1 ? BOLT : RIBBON, true, o == 0 ? 0 : 3, o == 0 ? 0.5f : salt * 0.1f);
        }
    }

    private static void lightning(MagicMesh m, float t) {
        hand(m, t, SIGIL_STORM, BOLTO, BOLTY, 0.95f);
        int s = (int) (t / 2) * 7;
        float on = 1 - smooth((t - 9) / 3);
        if (t >= 2) { strike(m, 0, HAND, 1, 0, HAND, 12, 0.1f, 1.1f, s, on); strike(m, 0, HAND, 1, 0, HAND, 12, 0.045f, 2.0f, s + 31, on * 0.8f); }
        float a = (t - 7) / 11;
        if (a >= 0 && a < 1) {
            float left = 1 - a, flash = left * left;
            m.sigil(SIGIL_STORM, 0, 11, 12.5f, 0, 1, 0, 3f, t * 0.2f, 0.2f, clamp(a * 4), smooth(a * 1.6f - 0.3f), BOLTO, BOLTY);
            for (int i = 0; i < 6; i++) m.sprite(CLOUD, false, cos(i * 1.05f) * 2, 11.4f, 12.5f + sin(i * 1.05f) * 2, 2.2f, i, alpha(0xFF2A2440, 0.7f * left));
            strike(m, 0, 11, 12.5f, 0, 0, 12, 0.22f * left + 0.05f, 2.0f, s + 61, 1 - smooth(a * 1.8f - 0.4f));
            impact(m, 0, 12, a, 2.8f, WHITE, BOLTY, BOLTO, true);
            m.halo(0, 1.2f, 12, 0.5f, 4f * flash + 0.3f, alpha(BOLTY, flash));
        }
    }

    private static void lightBeam(MagicMesh m, float t) {
        float open = smooth((t - 3) / 3), w = open * (1 - smooth((t - 11) / 5));
        float broken = smooth((t - 12) / 5);
        if (broken < 1) { m.sigil(SIGIL_HEAVEN, 0, HAND, 0.95f, 0, 0, 1, 1.5f, t * 0.09f, 0.25f, clamp(t / 4), broken, GOLD, PALE); m.sigil(SIGIL_DAWN, 0, HAND, 2.2f, 0, 0, 1, 0.9f, -t * 0.14f, 0.1f, clamp((t - 1) / 4), broken, GOLD, WHITE); }
        if (w <= 0) return;
        for (int o = 0; o < 3; o++) {                                            // white core, gold sheath, soft outer light
            float r = o == 0 ? 0.16f : o == 1 ? 0.42f : 0.8f;
            m.ring(0, 0.05f, alpha(WHITE, w)); m.ring(0.5f, r * w, alpha(o == 0 ? WHITE : o == 1 ? GOLD : PALE, w * (o == 2 ? 0.45f : 1))); m.ring(10.8f, r * w, alpha(o == 0 ? WHITE : o == 1 ? GOLD : PALE, w * (o == 2 ? 0.45f : 1))); m.ring(11.4f, r * 0.4f * w, alpha(GOLD, w * 0.6f));
            m.turned(o == 0 ? RIBBON : o == 1 ? STREAK : SOFT, true, 0, HAND, 1, 0, 0, 1, 14, o == 0 ? 2 : 3, 2.4f, -t * (0.3f - 0.07f * o), t * 0.05f * (o - 1), 0.6f, CORE);
        }
        for (int i = 0; i < 4; i++) { float z = 2 + ((t * 1.5f + i * 2.7f) % 10); m.wave(0, HAND, z, 0, 0, 1, 1.1f * w, frac(t * 0.11f + i * 0.25f), PALE); }
        m.sprite(SPARK, true, 0, HAND, 12.3f, 2.6f * w, t * 0.1f, alpha(WHITE, w)); m.sprite(SPARK, true, 0, HAND, 12.3f, 1.5f * w, 0.785f - t * 0.1f, alpha(GOLD, w));
        m.light(0, HAND, 12.2f, 2.2f * w, GOLD, 0.8f * w); m.light(0, HAND, 1.1f, 1.4f * w, PALE, 0.8f * w);
        sparks(m, 0, HAND, 12.2f, (t - 6) / 10, 3.2f, WHITE, GOLD, 24, 9);
    }

    private static void wind(MagicMesh m, float t) {
        hand(m, t, SIGIL_NATURE, LEAF1, MINT, 0.95f);
        float z = head(t), fade = 1 - smooth((t - 14) / 5);
        if (t < 2 || fade <= 0) return;
        for (int k = 0; k < 4; k++) {
            for (int q = 0; q <= 18; q++) {
                float f = q / 18f, Z = Math.max(1, z - (1 - f) * 6.5f), a = Z * 1.25f + TAU * k / 4 - t * 0.7f, r = 0.2f + 0.8f * (1 - f) + 0.25f * f;
                m.point(cos(a) * r, HAND + sin(a) * r, Z, (0.04f + 0.3f * (float) Math.sin(3.1416f * f)) * (k < 2 ? 1 : 0.6f), alpha(k % 2 == 0 ? MINT : LEAF1, fade * (0.15f + 0.85f * f)));
            }
            m.ribbon(k < 2 ? STREAK : RIBBON, true, 2f, -t * 0.16f + k * 0.27f);
        }
        for (int k = 0; k < 3; k++) { m.ring(0, 0.2f, alpha(WHITE, 0)); m.ring(0.4f, 0.55f + 0.18f * k, alpha(k == 0 ? WHITE : MINT, 0.7f * fade)); m.ring(0.9f, 0.9f + 0.2f * k, alpha(LEAF1, 0)); m.turned(STREAK, true, 0, HAND, z - 0.6f - 0.5f * k, 0, 0, 1, 16, 3, 0.8f, t * (0.15f + 0.05f * k), t * 0.12f, 0.3f, EVEN); }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float a = t * 0.7f + i * 2.4f, d = 0.5f + 0.9f * rnd(i, 1), Z = Math.max(1, z - 5 * rnd(i, 2)); m.sprite(LEAF, false, cos(a) * d, HAND + sin(a) * d * 0.8f, Z, 0.12f + 0.08f * rnd(i, 3), a * 2, alpha(i % 2 == 0 ? LEAF1 : 0xFF9CE860, fade)); }
        m.wave(0, HAND, 12, 0, 0, 1, 2.6f, clamp((t - 11) / 8), MINT); sparks(m, 0, HAND, 12, (t - 11) / 8, 2.6f, WHITE, LEAF1, 20, 11);
    }

    private static void starSpark(MagicMesh m, float t) {
        hand(m, t, SIGIL_STAR, BLUE, SKY, 0.95f);
        for (int i = 0; i < 5; i++) {                                            // five small comets that corkscrew out
            float at = 2 + i * 0.7f, q = clamp((t - at) / 8);
            if (t < at || q >= 1) continue;
            for (int k = 0; k <= 10; k++) {
                float p = Math.max(0, q - 0.3f * (1 - k / 10f)), a = p * 7 + TAU * i / 5, r = 0.95f * (float) Math.sin(3.1416f * p);
                m.point(cos(a) * r, HAND + sin(a) * r, 1 + 11 * p, 0.02f + 0.14f * k / 10f, alpha(k > 7 ? WHITE : i % 2 == 0 ? BLUE : LILAC, k / 10f));
            }
            m.ribbon(FLAME, true, 0.9f, -t * 0.12f);
            float a = q * 7 + TAU * i / 5, r = 0.95f * (float) Math.sin(3.1416f * q), x = cos(a) * r, y = HAND + sin(a) * r, z = 1 + 11 * q;
            m.sprite(SPARK, true, x, y, z, 0.75f, t * 0.2f + i, WHITE); m.sprite(SPARK, true, x, y, z, 0.45f, 0.785f - t * 0.2f, SKY); m.halo(x, y, z, 0.1f, 0.65f, alpha(BLUE, 0.7f));
        }
        float a = (t - 12) / 8;
        if (a >= 0 && a < 1) { float left = 1 - a; m.sprite(SPARK, true, 0, HAND, 12, 3.8f * left, a, alpha(WHITE, left)); m.sprite(SPARK, true, 0, HAND, 12, 2.4f * left, 0.785f, alpha(SKY, left)); m.wave(0, HAND, 12, 0, 0, 1, 2.2f, a, SKY); m.light(0, HAND, 12, 2.4f * left, BLUE, left); sparks(m, 0, HAND, 12, a, 2.8f, WHITE, BLUE, 24, 13); }
    }

    // ------------------------------------------------------------------ the magic round her
    private static void veil(MagicMesh m, float t) {
        float on = life(t, 40, 7);
        m.sigil(SIGIL_STAR, 0, 0.07f, 0, 0, 1, 0, 2.3f, t * 0.03f, 0.03f, clamp(t / 7), smooth((t - 33) / 7), VIOLET, LILAC);
        if (on <= 0.02f) return;
        m.sign(SOFT, true, 0, 0.05f, 0, 0, 1, 0, 2.6f, 0, alpha(DEEP, 0.7f * on));
        for (int k = 0; k < 2; k++) {                                            // two bands of star runes turn against each other
            float y = k == 0 ? 0.7f : 1.75f, r = k == 0 ? 1.65f : 1.35f;
            m.ring(-0.17f, r, alpha(LILAC, on)); m.ring(0.17f, r, alpha(VIOLET, on));
            m.turned(STAR_RUNES, true, 0, y, 0, 0, 1, 0, 26, 2, 1f, 0, t * (k == 0 ? 0.012f : -0.016f), 0, EVEN);
        }
        for (int i = 0; i < 8; i++) {                                            // stars that ride round her with their trails
            float a = t * (0.14f + 0.02f * (i % 3)) + TAU * i / 8, r = 1.75f - 0.2f * (i % 3), y = 0.6f + 0.55f * (i % 4);
            for (int q = 0; q <= 8; q++) { float b = a - 0.09f * (8 - q); m.point(cos(b) * r, y + 0.25f * sin(b * 2 + i), sin(b) * r, 0.02f + 0.09f * q / 8f, alpha(i % 2 == 0 ? LILAC : SKY, on * q / 8f)); }
            m.ribbon(FLAME, true, 0.8f, -t * 0.08f);
            m.sprite(SPARK, true, cos(a) * r, y + 0.25f * sin(a * 2 + i), sin(a) * r, 0.55f * on, t * 0.1f + i, alpha(WHITE, on));
        }
        m.halo(0, 1.2f, 0, 0.6f, 2.4f, alpha(VIOLET, 0.35f * on));
    }

    private static void manaRing(MagicMesh m, float t) {
        float on = life(t, 48, 8);
        m.sigil(SIGIL_HEAVEN, 0, 0.07f, 0, 0, 1, 0, 2.7f, t * 0.02f, 0.05f, clamp(t / 8), smooth((t - 40) / 8), BLUE, SKY);
        if (on <= 0.02f) return;
        m.sign(SOFT, true, 0, 0.05f, 0, 0, 1, 0, 3f, 0, alpha(BLUE, 0.55f * on));
        for (int k = 0; k < 3; k++) {                                            // rune rings rise off the circle
            float h = frac(t * 0.045f + k / 3f), a = on * (float) Math.sin(3.1416f * h), r = 1.6f - 0.5f * h;
            m.ring(-0.14f, r, alpha(SKY, a)); m.ring(0.14f, r, alpha(BLUE, a));
            m.turned(STAR_RUNES, true, 0, 0.15f + 2.6f * h, 0, 0, 1, 0, 24, 2, 1f, 0, t * 0.02f * (k % 2 == 0 ? 1 : -1), 0, EVEN);
        }
        m.ring(0, 1.7f, alpha(SKY, 0.55f * on)); m.ring(1.6f, 1.45f, alpha(BLUE, 0.3f * on)); m.ring(3.2f, 1.2f, alpha(BLUE, 0));
        m.turned(AURORA, true, 0, 0, 0, 0, 1, 0, 22, 5, 1f, -t * 0.03f, t * 0.008f, 0.2f, EVEN);
        for (int i = 0, n = m.some(26, 12); i < n; i++) { float a = i * 2.4f, h = frac(t * 0.035f + rnd(i, 1)), r = 0.5f + 1.7f * rnd(i, 2); m.sprite(SPARK, true, cos(a) * r, 3.2f * h, sin(a) * r, 0.1f + 0.16f * rnd(i, 3), 0, alpha(i % 4 == 0 ? WHITE : SKY, on * (1 - h))); }
    }

    private static void store(MagicMesh m, float t) {
        float on = life(t, 44, 7), fill = smooth(t / 34);
        m.sigil(SIGIL_VOID, 0, 0.07f, 0, 0, 1, 0, 2.2f, -t * 0.04f, 0.03f, clamp(t / 7), smooth((t - 37) / 7), DEEP, LILAC);
        if (on <= 0.02f) return;
        for (int i = 0; i < 9; i++) {                                            // streams of mana wound in from all round
            float run = frac(t * 0.05f + rnd(i, 1)), a0 = TAU * i / 9 + t * 0.03f;
            for (int q = 0; q <= 12; q++) {
                float v = clamp(run - 0.4f * (1 - q / 12f)), a = a0 + 2.4f * v, r = 4.0f * (1 - v) + 0.25f;
                m.point(cos(a) * r, 1.15f + (rnd(i, 2) - 0.5f) * 3f * (1 - v), sin(a) * r, 0.02f + 0.17f * (float) Math.sin(3.1416f * q / 12f), alpha(blend(i % 3 == 0 ? ROSE : VIOLET, WHITE, v * v), on * q / 12f * clamp(v * 6) * clamp((1 - v) * 6)));
            }
            m.ribbon(FLAME, true, 1.2f, -t * 0.09f + i * 0.2f);
        }
        float core = (0.25f + 0.35f * fill) * on * (1 + 0.08f * sin(t * 0.9f));
        for (int k = 0; k < 2; k++) { m.ring(core * 1.5f, 0.02f, alpha(LILAC, on)); m.ring(0, core * 1.15f, alpha(VIOLET, 0.85f * on)); m.ring(-core * 1.5f, 0.02f, alpha(DEEP, on)); m.turned(FLAME, true, 0, 1.15f, 0, k, 1 - k, 0.3f, 16, 2, 1f, t * 0.05f, t * 0.04f * (k == 0 ? 1 : -1), 0.4f, EVEN); }
        m.halo(0, 1.15f, 0, core, core * 3.5f, alpha(VIOLET, 0.6f * on)); m.sprite(SPARK, true, 0, 1.15f, 0, core * 3, t * 0.07f, alpha(WHITE, on));
        m.wave(0, 1.15f, 0, 0, 1, 0, 2.6f, clamp((t - 36) / 8), LILAC); sparks(m, 0, 1.15f, 0, (t - 36) / 8, 3f, WHITE, VIOLET, 24, 3);
    }

    private static void mind(MagicMesh m, float t) {
        float on = life(t, 36, 7);
        m.sigil(SIGIL_ECLIPSE, 0, 2.65f, 0, 0, 1, 0, 1.25f, t * 0.09f, 0.12f, clamp(t / 6), smooth((t - 29) / 7), VIOLET, LILAC);
        if (on <= 0.02f) return;
        m.halo(0, 2.65f, 0, 0.25f, 1.6f, alpha(VIOLET, 0.55f * on)); m.sprite(SPARK, true, 0, 2.65f, 0, 1.2f * on, 0, alpha(WHITE, on)); m.sprite(SPARK, true, 0, 2.65f, 0, 0.7f * on, 0.785f, alpha(LILAC, on));
        m.ring(0, 0.85f, alpha(LILAC, 0.5f * on)); m.ring(1.3f, 0.75f, alpha(VIOLET, 0.35f * on)); m.ring(2.5f, 0.2f, alpha(DEEP, 0));
        m.turned(STREAK, true, 0, 0.1f, 0, 0, 1, 0, 20, 6, 1f, t * 0.06f, t * 0.01f, 0.15f, EVEN);            // the focus pours down over her
        for (int k = 0; k < 2; k++) m.wave(0, 1.9f, 0, 0, 1, 0, 1.3f, frac(t * 0.06f + k * 0.5f), LILAC);
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.4f + t * 0.08f, h = frac(t * 0.07f + rnd(i, 1)); m.streak(SPARK, true, cos(a) * 0.9f, 2.6f - 2.4f * h, sin(a) * 0.9f, 0, -0.45f, 0, 0.05f, alpha(VIOLET, 0), alpha(WHITE, on * (1 - h))); }
        m.sign(SOFT, true, 0, 0.05f, 0, 0, 1, 0, 1.8f, 0, alpha(DEEP, 0.7f * on));
    }

    private static void abyss(MagicMesh m, float t) {
        float on = life(t, 40, 8), cz = 5, cy = 1.9f, r = 1.35f * smooth(t / 8) * (1 - smooth((t - 31) / 4));
        m.sigil(SIGIL_VOID, 0, 0.07f, cz, 0, 1, 0, 3.4f, -t * 0.05f, 0.03f, clamp(t / 8), smooth((t - 31) / 8), VIOLET, LILAC);
        m.sign(SOFT, false, 0, 0.04f, cz, 0, 1, 0, 4f, 0, alpha(NIGHT, 0.7f * on));
        if (r > 0.05f) {
            float fx = m.eye(0), fy = m.eye(1) - cy, fz = m.eye(2) - cz;
            m.halo(0, cy, cz, r, r * 3.2f, alpha(VIOLET, 0.5f * on));
            m.orb(MOON, false, 0, cy, cz, r, 0, 0xFF05010A, EVEN, 26);
            m.ring(0, r * 0.98f, alpha(WHITE, on)); m.ring(0, r * 1.08f, alpha(LILAC, 0.85f * on)); m.ring(0, r * 1.3f, alpha(VIOLET, 0.08f * on));
            m.turned(STREAK, true, 0, cy, cz, fx, fy, fz, 28, 3, 0.4f, t * 0.03f, t * 0.04f, 0.05f, EVEN);                // the light it has caught
            for (int k = 0; k < 3; k++) {                                        // the leaning disc that streams into it
                float in = r * 1.1f, out = r * (3.0f - 0.6f * k);
                for (int q = 0; q <= 4; q++) { float f = q / 4f; m.ring((k - 1) * 0.08f, mix(in, out, f), alpha(blend(k == 2 ? WHITE : LILAC, k == 0 ? DEEP : VIOLET, f * 1.25f), on * (q == 4 ? 0.04f : 0.8f * (1 - 0.35f * f)))); }
                m.turned(k == 2 ? STREAK : FLAME, true, 0, cy, cz, -0.2f, 0.94f, -0.28f, 30, k == 2 ? 2 : 3 + k, 0.8f, t * 0.015f, -t * (0.02f + 0.012f * k), 0.65f, EVEN);
            }
            for (int i = 0; i < 10; i++) {                                       // threads of the world going in
                float run = frac(t * 0.045f + rnd(i, 1)), a0 = TAU * i / 10;
                for (int q = 0; q <= 10; q++) { float v = clamp(run - 0.45f * (1 - q / 10f)), a = a0 + 2.6f * v, d = 6.5f * (1 - v) + r * 0.9f; m.point(cos(a) * d, mix(0.2f + 2.5f * rnd(i, 2), cy, v), cz + sin(a) * d, 0.02f + 0.14f * (float) Math.sin(3.1416f * q / 10f), alpha(i % 3 == 0 ? WHITE : i % 3 == 1 ? LILAC : ROSE, on * q / 10f * clamp(v * 5) * clamp((1 - v) * 5))); }
                m.ribbon(i % 2 == 0 ? RIBBON : FLAME, true, 1.4f, -t * 0.07f);
            }
        }
        float a = (t - 32) / 8;
        if (a >= 0 && a < 1) {                                                   // it closes, and what it held breaks out
            float left = 1 - a, f = left * left;
            m.light(0, cy, cz, 4f * f + 0.3f, LILAC, f); m.sprite(SPARK, true, 0, cy, cz, 6.5f * f + 0.4f, 0, alpha(WHITE, left)); m.sprite(SPARK, true, 0, cy, cz, 4f * f, 0.785f, alpha(LILAC, left));
            m.wave(0, cy, cz, 0, 0, 1, 4.5f, a, LILAC); m.wave(0, 0.15f, cz, 0, 1, 0, 6f, a, VIOLET); sparks(m, 0, cy, cz, a, 5f, WHITE, VIOLET, 34, 15);
        }
    }

    private static void chain(MagicMesh m, float t) {
        hand(m, t, SIGIL_VOID, VIOLET, LILAC, 0.95f);
        float z = head(t), fade = 1 - smooth((t - 16) / 5);
        if (t < 2 || fade <= 0) return;
        for (int k = 0; k < 3; k++) {                                            // three chains of light that wind round each other
            for (int q = 0; q <= 22; q++) {
                float f = q / 22f, Z = mix(1, Math.max(1.05f, z), f), a = Z * 0.75f + TAU * k / 3 + t * 0.35f, r = 0.45f * (float) Math.sin(3.1416f * Math.min(1, f * 1.05f));
                m.point(cos(a) * r, HAND + sin(a) * r, Z, k == 0 ? 0.2f : 0.14f, alpha(k == 0 ? WHITE : k == 1 ? LILAC : VIOLET, fade));
            }
            m.ribbon(CHAIN, true, (z - 1) / 1.3f, -t * 0.12f);
            for (int q = 0; q <= 10; q++) { float f = q / 10f; m.point(0, HAND, mix(1, Math.max(1.05f, z), f), 0.5f - 0.1f * k, alpha(VIOLET, 0.18f * fade)); }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
        m.sprite(SPARK, true, 0, HAND, z + 0.3f, 1.3f * fade, t * 0.3f, alpha(WHITE, fade)); m.halo(0, HAND, z, 0.2f, 1.2f, alpha(VIOLET, 0.8f * fade));
        if (t >= 9) {
            float g = ease((t - 9) / 4);
            m.sigil(SIGIL_VOID, 0, 1.2f, 12, 0, 0, 1, 1.9f * g, t * 0.15f, 0.2f, g, smooth((t - 17) / 5), VIOLET, LILAC);
            for (int k = 0; k < 2; k++) {                                        // the links close round them
                float y = 0.8f + 0.9f * k, rr = 1.5f - 0.5f * g;
                for (int q = 0; q <= 20; q++) { float a = TAU * q / 20 + t * (k == 0 ? 0.3f : -0.3f); m.point(cos(a) * rr, y + 0.25f * sin(a + k * 3), 12 + sin(a) * rr, 0.17f, alpha(k == 0 ? LILAC : WHITE, fade * g)); }
                m.ribbon(CHAIN, true, 7, t * 0.05f);
            }
            m.wave(0, 0.15f, 12, 0, 1, 0, 3f, clamp((t - 9) / 9), LILAC); sparks(m, 0, 1.2f, 12, (t - 9) / 10, 2.6f, WHITE, VIOLET, 20, 17);
        }
    }
}
