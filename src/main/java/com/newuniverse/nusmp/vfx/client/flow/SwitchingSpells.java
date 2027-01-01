package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.Veil.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Switching Magic: two places trade. Space tears open, a gold place and a blue one; through each tear you look into the other, and what stood here comes out there. */
final class SwitchingSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "switching_place_swap", "blink_switch", "switching_inversion_pulse", "ailment_swap", "aggro_switch", "foe_swap", "up_down_switch", "switching_tangle_field", "shuffling_barrage", "grand_reversal", "ultimate_switching"};
    private static final int BOLT = 0, CUT = 1, FIELD = 2, DOMAIN = 3, GUARD = 4, SWAP = 5, BLINK = 6, PULSE = 7, AILMENT = 8, AGGRO = 9, FOES = 10, UPDOWN = 11, TANGLE = 12, BARRAGE = 13, REVERSAL = 14, ULTIMATE = 15;
    private static final int GOLD = 0xFFFFB81E, SUN = 0xFFFFE79A, BRASS = 0xFF7A3E00, BLUE = 0xFF2E78FF, SKY = 0xFFB4DCFF, NAVY = 0xFF0A1C6E, WHITE = 0xFFFFFFFF, MURK = 0xFF7A9A2A;
    /** What lies behind a tear: the night of the blue place, the glow of the golden one. */
    private static final int NIGHT = 0xFF050C38, DUSK = 0xFF16409E, HEARTH = 0xFFB05A06, NOON = 0xFFFFC040;
    private static final int KIT = picture("magic_kit_switching");
    private static final PaintFigure CARD = new PaintFigure("switching_card", KIT), ANGER = new PaintFigure("switching_anger", KIT);
    private static final float HY = -0.34f, HZ = 0.36f;
    @Override String[] pages() { return PAGES; }
    @Override boolean turns(int spell) { return spell == GUARD; }
    @Override float blow(int spell, float dur) { return spell == ULTIMATE && dur > 180 ? 130 : -1; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        n = 0; switch (spell) { case BOLT -> bolt(m, t, dur, len); case CUT -> cut(m, t, dur, len); case BLINK -> blink(m, t, dur, len); case AILMENT -> { ailment(m, t, dur, len); OwnEye.out(m, 0, -1.5f); } case BARRAGE -> barrage(m, t, dur, len); case FIELD, DOMAIN, UPDOWN, TANGLE, FOES -> hands(m, t, dur); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        n = 0; switch (spell) { case FIELD -> field(m, t, dur, r); case DOMAIN -> domain(m, t, dur, r); case GUARD -> { guard(m, t, dur); OwnEye.calm(m, t, dur); } case PULSE -> pulse(m, t, dur, r); case AGGRO -> glare(m, t, dur, r); case FOES -> foes(m, t, dur, r); case UPDOWN -> upDown(m, t, dur, r); case TANGLE -> tangle(m, t, dur, r); case REVERSAL -> reversal(m, t, dur, r); case ULTIMATE -> total(m, t, dur, r); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        n = 0; switch (spell) { case BOLT -> struck(m, t, dur, p); case SWAP -> swap(m, t, dur, p); case AGGRO -> anger(m, t, dur, p); case FOES -> traded(m, t, dur, p); case BARRAGE -> cardHit(m, t, dur, p); case REVERSAL -> turned(m, t, dur, p); default -> { return false; } } return true;
    }

    /** A person of the golden or the blue place. */
    private static void one(MagicMesh m, boolean gold, float x, float y, float z, float yaw, float size, float walk, float reach, float k, float from) { if (k < 0.03f) return; body(gold ? BRASS : NAVY, gold ? SUN : SKY, k, y + from, y + from + 0.5f); person(m, x, y, z, yaw, size, walk, reach); }
    /** A tear that stands: a gold place seen from the blue one, or the other way round. */
    private static void door(MagicMesh m, boolean gold, float x, float y, float z, float h, float w, float lean, float sx, float sz, float open, float t, int seed) { gate(m, x, y, z, h, w, lean, sx, sz, open, gold ? HEARTH : NIGHT, gold ? NOON : DUSK, gold ? GOLD : BLUE, gold ? SUN : SKY, t, seed); }

    /** Bolt: a golden and a blue comet race round each other and keep changing places. */
    private static void bolt(MagicMesh m, float t, float dur, float len) {
        float f = clamp((t + 0.6f) / Math.max(4, dur * 0.72f)), k = 1 - smooth((t - dur * 0.75f) / (dur * 0.25f)), x = mix(1.1f, len, f);
        for (int s = 0; s < 2; s++) { float r = 0f, a = 0; for (int i = 0; i <= 16; i++) { float q = i / 16f, X = mix(Math.max(0.9f, x - 4.5f), x, q); a = X * 1.7f + s * PI; r = 0.55f * smooth((X - 0.8f) / 2) * (1 - 0.65f * smooth((X / len - 0.8f) * 5)); to(X, mix(HY, 0, clamp(X / len * 3)) + sin(a) * r, mix(HZ, 0, clamp(X / len * 3)) + cos(a) * r, 0.05f + 0.21f * q); } flow(m, s == 0 ? BRASS : NAVY, s == 0 ? GOLD : BLUE, WHITE, 0, k, -t * 0.12f); float b = clamp(x / len * 3); glow(m, x + 0.05f, mix(HY, 0, b) + sin(a) * r, mix(HZ, 0, b) + cos(a) * r, 0.62f, s == 0 ? GOLD : BLUE, k); }
        for (int i = 0; i < 3; i++) { float X = len * (0.25f + 0.24f * i), e = t - dur * 0.72f * (0.25f + 0.24f * i); if (e > 0 && e < 9) door(m, i % 2 == 0, X, -0.75f, 0, 1.4f, 0.16f, 0.2f, 0, 1, sin(PI * clamp(e / 9)), t, 60 + i); }
    }
    /** The hit: one tear before the body and one behind it; gold goes in, blue comes out. */
    private static void struck(MagicMesh m, float t, float dur, float p) {
        float s = Math.max(0.8f, Math.min(1.7f, p)), q = clamp((t + 1) / dur), o = ease(q * 4) * (1 - smooth((q - 0.55f) / 0.45f)); door(m, true, -0.35f, 0.15f - 1.15f * s, 0, 2.3f * s, 0.55f * s, 0.25f, 0, 1, o, t, 3); door(m, false, 0.7f * s, 0.15f - 1.05f * s, 0, 2.1f * s, 0.5f * s, -0.25f, 0, 1, ease((q - 0.1f) * 4) * (1 - smooth((q - 0.6f) / 0.4f)), t, 9);
        sparks(m, 0.7f * s, 0.15f, 0, 1, 0, 0, t, 13, 18, 1.6f * s, 0.07f, SKY, BLUE, 5); sparks(m, -0.35f, 0.15f, 0, -1, 0.2f, 0, t + 1, 10, 12, 1.0f * s, 0.06f, SUN, GOLD, 6); glow(m, 0, 0.15f, 0, 1.1f * s, SUN, 1 - clamp(t / 4));
    }
    /** Manifestation: the tear itself is thrown, wide and leaning, gold above and blue below. */
    private static void cut(MagicMesh m, float t, float dur, float len) {
        float f = clamp((t + 0.6f) / (dur * 0.62f)), k = ease((t + 1) / 3) * (1 - smooth((t - dur * 0.6f) / (dur * 0.4f))), x = mix(1.9f, len, f), H = 1.3f + 0.9f * f; for (int i = 0; i <= 18; i++) { float o = i / 9f - 1; to(x - 0.9f * o * o * H * 0.5f, -0.1f - 0.36f * o * H, o * H, 0.34f * (float) Math.pow(1 - o * o, 0.8)); } tear(m, 0.25f, 0.92f, 0.30f, k, 0.5f, NIGHT, DUSK, GOLD, BLUE, t, 21);
        for (int s = -1; s < 2; s += 2) { for (int i = 0; i <= 10; i++) { float q = i / 10f, X = mix(Math.max(1.2f, x - 3.2f), x - 0.4f, q); to(X, -0.1f - 0.36f * s * H * 0.8f, s * H * 0.8f * (0.7f + 0.3f * q), 0.14f * q); } flow(m, s < 0 ? BRASS : NAVY, s < 0 ? GOLD : BLUE, WHITE, 0, 0.9f * k, -t * 0.1f); }
        sparks(m, len, -0.1f, 0, -0.4f, 0.3f, 0, t - dur * 0.6f, dur * 0.4f, 16, 1.4f, 0.06f, SUN, BLUE, 8);
    }
    /** The caster's hands: gold in one, blue in the other, and they cross over. */
    private static void hands(MagicMesh m, float t, float dur) {
        float q = clamp((t + 1) / (dur * 0.8f)), k = 1 - smooth((q - 0.6f) / 0.4f); for (int s = 0; s < 2; s++) { float a = PI * smooth(q * 1.3f) + s * PI; for (int i = 0; i <= 12; i++) { float b = a - 1.9f * (1 - i / 12f) * smooth(q * 4); to(2.3f + 0.35f * sin(b), -0.55f + 0.18f * sin(b), 1.05f * cos(b), 0.03f + 0.11f * i / 12f); } flow(m, s == 0 ? BRASS : NAVY, s == 0 ? GOLD : BLUE, WHITE, 0, k, -t * 0.1f); glow(m, 2.3f + 0.35f * sin(a), -0.55f + 0.18f * sin(a), 1.05f * cos(a), 0.38f, s == 0 ? GOLD : BLUE, k); }
    }
    /** Two pieces of ground that lift, cross over in a high arc and settle in each other's place. {@code q} 0..1. */
    private static void patch(MagicMesh m, float x0, float z0, float x1, float z1, float q, float half, float high, float k, float t, int seed) {
        float g = smooth((q - 0.18f) / 0.6f), up = smooth(q / 0.18f) * (1 - smooth((q - 0.8f) / 0.2f));
        for (int s = 0; s < 2; s++) { float f = s == 0 ? g : 1 - g, b = 4 * g * (1 - g), side = (s == 0 ? 1 : -1) * 0.5f * b, x = mix(x0, x1, f) - (z1 - z0) * side * 0.5f, z = mix(z0, z1, f) + (x1 - x0) * side * 0.5f, y = 0.25f * up + high * b * (s == 0 ? 1 : 0.62f), h = half * k * (0.35f + 0.65f * Math.max(up, b)); int c = s == 0 ? GOLD : BLUE; if (up < 0.02f) continue;
            block(m, KIT, x, y - half * (1 - up), z, h, seed + g * 3 * (s == 0 ? 1 : -1), 0.5f * b, EARTH, SOD); glow(m, x, y - h * 0.4f, z, half * 1.9f, c, 0.55f * k * up); if (b > 0.05f) arc(m, s == 0 ? x0 : x1, 0.2f, s == 0 ? z0 : z1, s == 0 ? x1 : x0, 0.2f, s == 0 ? z1 : z0, high * (s == 0 ? 1 : 0.62f), g - 0.35f, g, 0.13f, 0.1f, s == 0 ? BRASS : NAVY, c, WHITE, 0.8f * k * b, t);
            pool(m, s == 0 ? x0 : x1, 0, s == 0 ? z0 : z1, half * 1.7f, s == 0 ? NIGHT : HEARTH, s == 0 ? BLUE : GOLD, k * up * 0.9f, t, seed + s); }
    }
    /** Field: piece after piece of the ground trades its place with the one across from it. */
    private static void field(MagicMesh m, float t, float dur, float r) {
        float k = smooth((t + 1) / 5) * (1 - smooth((t - dur + 10) / 10)); swell(m, 0, 0, 0, r * ease((t + 1) / 8), 0.35f, 0.12f, DUSK, SUN, 0.55f * k, 2);
        for (int i = 0, c = m.some(5, 3); i < c; i++) { float w = (t + 8 + i * 6.7f) / 26, q = frac(w), a = TAU * i / c + 1.3f * (int) w, d = r * (0.5f + 0.32f * rnd(i + (int) w, 4)); patch(m, cos(a) * d, sin(a) * d, cos(a + 2.3f) * d, sin(a + 2.3f) * d, q, 0.36f, 1.5f, k, t, i); }
    }
    /** Domain: tears open all round, and everything between them is thrown across the middle to the other side. */
    private static void domain(MagicMesh m, float t, float dur, float r) {
        float o = ease((t + 1) / 6) * (1 - smooth((t - dur * 0.62f) / (dur * 0.36f))), g = smooth((t - 4) / (dur * 0.5f)); swell(m, 0, 0, 0, r * (0.25f + 0.75f * ease((t + 1) / 10)), 0.7f, 0.35f, DUSK, SUN, 0.7f * o, 4);
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.52f, x = cos(a) * r * 0.86f, z = sin(a) * r * 0.86f; boolean gold = i % 2 == 0; door(m, gold, x, 0, z, 3.0f, 0.75f, 0.12f * (i % 2 * 2 - 1), -sin(a), cos(a), o, t, 30 + i); arc(m, x, 1.4f, z, -x, 1.4f, -z, 2.6f + 0.5f * (i % 3), g * 1.35f - 0.35f, g * 1.35f, 0.24f, 0.25f, gold ? BRASS : NAVY, gold ? GOLD : BLUE, WHITE, o, t); if (i < 4) { float b = clamp(g * 1.1f), f = 4 * b * (1 - b); if (b > 0 && b < 1) block(m, KIT, mix(x, -x, b), 1.2f + f * (2.4f + 0.4f * i), mix(z, -z, b), 0.34f, t * 0.2f + i, t * 0.15f, i % 2 == 0 ? EARTH : STONE, i % 2 == 0 ? SOD : STONE); } }
        sparks(m, 0, 2.4f, 0, 0, 0, 0, t - dur * 0.25f, dur * 0.4f, 26, r * 0.4f, 0.08f, SUN, SKY, 12);
    }
    /** Guard: a golden and a blue likeness stand half inside the body and keep trading places, so no blow finds the right one. */
    private static void guard(MagicMesh m, float t, float dur) {
        float k = smooth((t + 1) / 6) * (1 - smooth((t - dur + 12) / 12)), a = PI * smooth(frac(t / 36) * 2.2f - 0.6f) + PI * (int) (t / 36); if (own(m)) { boolean f = (int) (t / 36 + 0.5f) % 2 == 0; float b = 0.45f + 0.55f * Math.abs(cos(a)); edges(m, 1.55f, t, f ? BRASS : NAVY, f ? GOLD : BLUE, f ? NAVY : BRASS, f ? BLUE : GOLD, WHITE, 0.8f * k * b, 6); return; }
        for (int s = 0; s < 2; s++) { float b = a + s * PI, x = 0.30f * sin(b), z = 0.42f * cos(b); one(m, s == 0, x, 0, z, 0, 1.05f, 0, 0, 0.55f * k, 0.05f); for (int i = 0; i <= 12; i++) { float f = i / 12f, c = b - 2.2f * (1 - f); to(0.95f * cos(c), 0.55f + 0.9f * f, 0.95f * sin(c), 0.03f + 0.11f * f); } flow(m, s == 0 ? BRASS : NAVY, s == 0 ? GOLD : BLUE, WHITE, 0, 0.85f * k, -t * 0.08f); glow(m, 0.95f * cos(b), 1.45f, 0.95f * sin(b), 0.3f, s == 0 ? GOLD : BLUE, 0.8f * k); }
    }
    /** Place Swap, at each end: space splits from head to foot, the one who stood here is drawn thin into it, the other comes out. Small power = the caster's end. */
    private static void swap(MagicMesh m, float t, float dur, float p) {
        boolean mine = p < 1; float q = clamp((t + 1) / dur), o = ease(q * 4.5f) * (1 - smooth((q - 0.55f) / 0.45f)), g = smooth((q - 0.12f) / 0.35f), k = 1 - smooth((q - 0.75f) / 0.25f);
        if (own(m)) { for (int s = -1; s < 2; s += 2) { float d = 3.0f, w = s * (0.12f + 0.68f * ease(q * 1.6f)), c = cos(w), e = sin(w); door(m, s < 0, c * d, -0.9f, e * d, 3.4f, 0.50f, 0.10f * s, -e, c, o * smooth(Math.abs(w) * 3 - 0.8f), t, 41 + s); } sparks(m, 3, 0.4f, 0, 0.3f, 0, 0, t, 12, 18, 2.6f, 0.05f, SUN, SKY, 13); return; }
        door(m, !mine, 0, -0.95f, 0, 2.9f, 0.85f, 0.06f, 0, 1, o, t, 41); one(m, mine, 0.15f, -0.95f, 0, 0, 1.05f * (1 - 0.35f * g), 0, 0.2f, 0.9f * (1 - g) * k, 0); one(m, !mine, -0.45f - 0.5f * g, -0.95f, 0, PI, 1.05f * (0.6f + 0.4f * g), 0.7f * g, 0.1f, 0.9f * g * k, 0);
        int A = mine ? BRASS : NAVY, B = mine ? GOLD : BLUE; for (int s = 0; s < 4; s++) { for (int i = 0; i <= 12; i++) { float f = i / 12f, a = s * TAU / 4 + f * 3 + t * 0.25f, d = 1.5f * (1 - f) * (1 - 0.6f * g) + 0.1f; to(-0.1f, 0.3f + sin(a) * d * 1.1f, cos(a) * d, 0.03f + 0.11f * f); } flow(m, s % 2 == 0 ? A : mine ? NAVY : BRASS, s % 2 == 0 ? B : mine ? BLUE : GOLD, WHITE, 0, o, -t * 0.1f); }
        pool(m, 0, -0.95f, 0, 1.3f * ease(q * 3), mine ? NIGHT : HEARTH, mine ? BLUE : GOLD, 0.85f * k, t, 5); sparks(m, 0, 0.3f, 0, -0.5f, 0.2f, 0, t - 2, dur * 0.55f, 22, 1.6f, 0.06f, SUN, SKY, 14); glow(m, 0, 0.3f, 0, 1.6f, mine ? GOLD : BLUE, sin(PI * clamp((q - 0.05f) / 0.3f)));
    }
    /** Blink Switch: the caster falls into one tear and steps out of another; the way between is only a thread of light. */
    private static void blink(MagicMesh m, float t, float dur, float len) {
        float q = clamp((t + 1) / dur), k = 1 - smooth((q - 0.6f) / 0.4f), y = -1.5f; door(m, false, 0.2f, y, 0, 2.6f, 0.7f, 0.1f, 0, 1, ease(q * 6) * (1 - smooth((q - 0.3f) / 0.4f)), t, 51); door(m, true, len, y, 0, 3.0f, 0.95f, -0.08f, 0, 1, ease((q - 0.06f) * 5) * k, t, 57);
        one(m, false, 0.2f, y, 0, 0, 1.05f, 0.6f, 0, 0.85f * (1 - smooth(q * 2.6f)), 0); one(m, true, len + 0.6f * smooth(q * 1.6f), y, 0, 0, 1.05f, 0.8f, 0, 0.9f * smooth((q - 0.12f) * 5) * k, 0);
        for (int s = 0; s < 2; s++) arc(m, 0.6f, -0.2f, 0, len, -0.1f, 0, 0.35f * (s * 2 - 1), q * 2.4f - 0.7f, q * 2.4f, 0.16f, 0.35f * (s * 2 - 1), s == 0 ? BRASS : NAVY, s == 0 ? GOLD : BLUE, WHITE, k, t);
        sparks(m, len, -0.2f, 0, 0.8f, 0.2f, 0, t - 1.5f, 14, 22, 1.8f, 0.07f, SUN, GOLD, 15); pool(m, len, y, 0, 1.4f * ease(q * 3), HEARTH, GOLD, 0.8f * k, t, 5);
    }
    /** Inversion Pulse: a ring of the ground's edge lights up far out, turns inside out, and everything loose is hauled to the caster. */
    private static void pulse(MagicMesh m, float t, float dur, float r) {
        float q = clamp((t + 1) / dur), out = ease(q * 4), in = smooth((q - 0.22f) / 0.6f), R = r * out * (1 - 0.72f * in), k = 1 - smooth((q - 0.7f) / 0.3f); swell(m, 0, 0, 0, R, 0.7f, 0.55f, in < 0.05f ? BRASS : NAVY, in < 0.05f ? SUN : SKY, 0.85f * k, 7); swell(m, 0, 0, 0, Math.min(r, R * 1.45f), 0.5f, 0.28f, BRASS, GOLD, 0.6f * k * in, 11);
        for (int i = 0, c = m.some(16, 9); i < c; i++) { float a = TAU * (i + 0.6f * rnd(i, 1)) / c, g = clamp(in * 1.5f - 0.5f * rnd(i, 2)), d1 = mix(r * 1.05f, 2.1f, g), d0 = Math.min(r * 1.05f, d1 + 2.6f * sin(PI * g) + 0.05f), h = 0.35f + 1.1f * rnd(i, 3), v = 0.8f * (1 - g); boolean gold = i % 2 == 0; if (g <= 0 || g >= 1) continue; for (int j = 0; j <= 8; j++) { float f = j / 8f, d = mix(d0, d1, f), b = a + (d - 2) * 0.14f; to(cos(b) * d, h * (0.6f + 0.4f * f), sin(b) * d, 0.03f + 0.13f * f); } flow(m, gold ? BRASS : NAVY, gold ? GOLD : BLUE, WHITE, 0, k, -t * 0.1f);
            if (i % 2 == 0) block(m, KIT, cos(a + (d1 - 2) * 0.14f) * d1, h * 0.8f + 0.2f, sin(a + (d1 - 2) * 0.14f) * d1, 0.15f + 0.09f * rnd(i, 5), t * 0.3f + i, t * 0.22f, i % 4 == 0 ? STONE : EARTH, i % 4 == 0 ? STONE : EARTH); }
        for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + 0.78f; door(m, i % 2 == 0, cos(a) * r, 0, sin(a) * r, 1.9f, 0.45f, 0, -sin(a), cos(a), ease(q * 5) * (1 - smooth((q - 0.45f) / 0.35f)), t, 70 + i); }
    }
    /** Ailment Swap: the sickness is drawn out of the caster as a murky cloud and goes to the foe; clean light comes back the same way. */
    private static void ailment(MagicMesh m, float t, float dur, float len) {
        float q = clamp((t + 1) / (dur * 0.72f)), k = 1 - smooth((t - dur * 0.78f) / (dur * 0.22f)), g = smooth(q); for (int i = 0, c = m.some(16, 9); i < c; i++) { float f = clamp(g * 1.35f - 0.35f * rnd(i, 1)), a = i * 2.4f + t * 0.18f, d = 0.42f + 0.35f * sin(PI * f); mist(m, mix(0.6f, len, f), mix(-0.6f, 0, f) + 1.0f * f * (1 - f) * 2 + sin(a) * d, cos(a) * d + 0.7f * sin(PI * f), 0.42f + 0.22f * rnd(i, 2), i % 3 == 0 ? 0xFF5A2A78 : i % 3 == 1 ? MURK : 0xFF3E5A18, 0.95f * k, i, t); if (i < 6) glow(m, mix(0.6f, len, f), mix(-0.6f, 0, f) + 2 * f * (1 - f) + sin(a) * d * 0.5f, cos(a) * d * 0.5f + 0.7f * sin(PI * f), 0.16f, 0xFFB8F03A, 0.7f * k); }
        for (int s = 0; s < 2; s++) arc(m, len, 0, 0, 0.9f, -0.5f, -0.2f, -0.35f, g * 1.4f - 0.55f, g * 1.4f, 0.20f, 0.22f * (s * 2 - 1), s == 0 ? BRASS : NAVY, s == 0 ? GOLD : BLUE, WHITE, k, t); float o = sin(PI * clamp(q * 1.05f)); door(m, false, len + 0.1f, -1.4f, 0, 2.4f, 0.6f, 0.1f, 0, 1, o, t, 81);
        if (q > 0.7f) sparks(m, len, 0, 0, 0, 0.2f, 0, t - dur * 0.5f, dur * 0.4f, 16, 1.2f, 0.06f, 0xFFB8F03A, MURK, 16);
    }
    /** Aggro Switch, over each creature: its anger is turned over like a card and comes up looking at somebody else. */
    private static void anger(MagicMesh m, float t, float dur, float p) {
        float s = Math.max(0.9f, Math.min(1.5f, p)), q = clamp((t + 1) / dur), pop = ease(q * 6) * (1 - smooth((q - 0.8f) / 0.2f)), turn = PI * smooth((q - 0.25f) / 0.3f), y = 1.75f + 0.08f * sin(t * 0.4f), k = (1 - smooth((q - 0.75f) / 0.25f)); ANGER.draw(m, 0, y, 0, 0.056f * s * pop, -PI / 2 + turn * 2, 0, -99, 99, 0.1f, WHITE);
        for (int e = 0; e < 2; e++) { for (int i = 0; i <= 12; i++) { float f = i / 12f, a = e * PI + turn * 2 + f * 2.6f + t * 0.1f; to(cos(a) * 0.95f * s, y + 0.3f * sin(a * 0.5f), sin(a) * 0.95f * s, 0.03f + 0.10f * f); } flow(m, e == 0 ? BRASS : NAVY, e == 0 ? GOLD : BLUE, WHITE, 0, k * pop, -t * 0.08f); }
        for (int i = 0; i < 8; i++) { float f = frac(t / 14f + rnd(i, 1)), a = TAU * rnd(i, 2); mist(m, cos(a) * 0.45f, 0.9f + 1.1f * f, sin(a) * 0.45f, 0.26f, 0xFFD0281C, 0.55f * k * sin(PI * f), i, t); } glow(m, 0, y, 0, 0.9f * s, 0xFFFF5030, 0.45f * k * pop); if (q > 0.3f) sparks(m, 0, y, 0, 0, 0.3f, 0, t - dur * 0.3f, 12, 14, 0.9f * s, 0.05f, 0xFFFF7040, SUN, 17);
    }
    /** Round the caster: the red glare that was on them is thrown off to all sides. */
    private static void glare(MagicMesh m, float t, float dur, float r) {
        float q = clamp((t + 1) / dur), k = 1 - smooth((q - 0.55f) / 0.45f); swell(m, 0, 0, 0, r * ease(q * 1.5f), 0.5f, 0.35f * (1 - q), 0xFF6A0E10, 0xFFFF8A50, 0.75f * k, 5); for (int i = 0, c = m.some(12, 7); i < c; i++) { float a = TAU * (i + 0.4f * rnd(i, 1)) / c, g = clamp(q * 1.6f - 0.3f * rnd(i, 2)); boolean gold = i % 2 == 0; if (g <= 0) continue; for (int j = 0; j <= 9; j++) { float f = j / 9f, b = Math.max(0, g - 0.45f * (1 - f)), d = 0.7f + (r * 1.1f) * b; to(cos(a + b * 0.5f) * d, 1.2f + 1.0f * sin(PI * b) - 0.7f * b, sin(a + b * 0.5f) * d, 0.02f + 0.12f * f); } flow(m, 0xFF6A0E10, i % 3 == 0 ? GOLD : 0xFFFF4A30, SUN, 0, k, -t * 0.1f); }
        for (int i = 0; i < 10; i++) { float a = TAU * rnd(i, 4), d = 0.8f + r * 0.8f * ease(q); mist(m, cos(a) * d, 0.5f + 0.9f * rnd(i, 5), sin(a) * d, 0.42f, i % 2 == 0 ? 0xFFC03020 : 0xFFE07040, 0.5f * k, i, t); }
    }
    /** Foe Swap, on each: gone in a blink, only the hole in space where it stood. */
    private static void traded(MagicMesh m, float t, float dur, float p) {
        float s = Math.max(1, Math.min(1.5f, p)), q = clamp((t + 1) / dur), o = ease(q * 5) * (1 - smooth((q - 0.6f) / 0.4f)), k = 1 - smooth((q - 0.7f) / 0.3f); door(m, true, 0, 0.1f - 1.15f * s, 0.10f, 2.5f * s, 0.55f * s, 0.55f, 0, 1, o, t, 91); door(m, false, 0.05f, 0.1f - 1.15f * s, -0.10f, 2.5f * s, 0.55f * s, -0.55f, 0, 1, ease((q - 0.08f) * 5) * (1 - smooth((q - 0.65f) / 0.35f)), t, 95);
        pool(m, 0, -0.95f, 0, 1.2f * s * ease(q * 3), NIGHT, GOLD, 0.8f * k, t, 8); sparks(m, 0, 0.2f, 0, 0, 0.3f, 0, t - 1, dur * 0.6f, 24, 1.4f * s, 0.07f, SUN, SKY, 18);
    }
    /** Between them: two likenesses fly through each other, gold to the one side and blue to the other. */
    private static void foes(MagicMesh m, float t, float dur, float r) {
        float q = clamp((t + 1) / dur), g = smooth((q - 0.08f) / 0.66f), k = 1 - smooth((q - 0.75f) / 0.25f), R = r * 0.85f; for (int s = 0; s < 2; s++) { float e = s == 0 ? 1 : -1, z = -R * e * (1 - 2 * g), x = 0.9f * e * sin(PI * g); one(m, s == 0, x, 0.35f * sin(PI * g), z, e * PI / 2, 1.12f, t * 0.7f, 0.5f, 0.95f * k, 0); arc(m, 0.2f * e, 1.1f, -R * e, 0.2f * e, 1.1f, R * e, 0.4f, g - 0.6f, g, 0.24f, 0.35f * e, s == 0 ? BRASS : NAVY, s == 0 ? GOLD : BLUE, WHITE, k, t); door(m, s == 0, 0, 0, -R * e, 2.7f, 0.75f, 0.1f * e, 1, 0, ease(q * 5) * k, t, 101 + s); }
        glow(m, 0, 1.2f, 0, 1.4f, SUN, sin(PI * clamp((q - 0.28f) / 0.26f))); if (g > 0.5f) sparks(m, 0, 1.2f, 0, 0, 0.2f, 0, t - dur * 0.4f, dur * 0.35f, 22, 1.7f, 0.08f, SUN, SKY, 19);
    }
    /** Up-Down Switch: the ground goes up and a piece of the sky comes down in its place. */
    private static void upDown(MagicMesh m, float t, float dur, float r) {
        float q = clamp((t + 1) / dur), g = smooth((q - 0.05f) / 0.55f), k = 1 - smooth((q - 0.72f) / 0.28f), H = 4.6f; pool(m, 0, 0, 0, r * ease(q * 4), 0xFF3A78D8, SKY, 0.8f * k, t, 9);
        for (int i = 0, c = m.some(13, 8); i < c; i++) { float a = i * 2.4f + 0.3f, d = r * (0.55f + 0.45f * (float) Math.sqrt((i + 0.5f) / c)), f = clamp(g * 1.25f - 0.25f * rnd(i, 2)), x = cos(a) * d, z = sin(a) * d; if (f <= 0) continue; float y = 0.1f + H * f * (0.75f + 0.35f * rnd(i, 3)), u = cos(a + 0.4f) * d * 0.95f, v = sin(a + 0.4f) * d * 0.95f;
            block(m, KIT, x, y, z, (0.24f + 0.16f * rnd(i, 4)) * k, a + t * 0.05f, PI * f, EARTH, SOD); arc(m, x, 0, z, x, y, z, 0, 0.35f, 1, 0.12f, 0.05f, BRASS, GOLD, WHITE, 0.8f * k * sin(PI * clamp(f * 1.02f)), t); for (int j = 0; j < 2; j++) mist(m, u + 0.35f * j, H * (1 - f) + 0.35f, v + 0.25f * j, 0.46f - 0.1f * j, j == 0 ? 0xFFEAF4FF : SKY, 0.85f * k, i + j, t); if (i % 2 == 0) arc(m, u, H + 1.5f, v, u, H * (1 - f) + 0.5f, v, 0, 0.45f, 1, 0.10f, 0.05f, NAVY, BLUE, WHITE, 0.8f * k * sin(PI * clamp(f * 1.02f)), t); }
        for (int s = -1; s < 2; s += 2) if (r > 1.5f) { n = 0; for (int i = 0; i <= 12; i++) { float f = i / 6f - 1; to(2.9f, 0.2f + 3.8f * (s < 0 ? g : 1 - g), s * 2.3f + f * 0.9f, 0.26f * (float) Math.sqrt(Math.max(0, 1 - f * f))); } tear(m, 1, 0, 0, sin(PI * clamp(q * 1.15f)), 0.4f, s < 0 ? NIGHT : HEARTH, s < 0 ? DUSK : NOON, GOLD, BLUE, t, 110 + s); }
    }
    /** Tangle Field: ropes of gold and blue light lie over the ground, knotted; their knots keep jumping to other places. */
    private static void tangle(MagicMesh m, float t, float dur, float r) {
        float k = smooth((t + 1) / 8) * (1 - smooth((t - dur + 12) / 12)), R = r * ease((t + 1) / 9); swell(m, 0, 0, 0, R, 0.4f, 0.12f, NAVY, SUN, 0.5f * k, 6);
        for (int i = 0, c = m.some(9, 5); i < c; i++) { boolean gold = i % 2 == 0; float a = TAU * i / c + t * 0.012f * (gold ? 1 : -1), b = a + 2.1f + 0.5f * rnd(i, 1); for (int j = 0; j <= 20; j++) { float f = j / 20f, d0 = 0.96f, X = mix(cos(a), cos(b), f) * d0, Z = mix(sin(a), sin(b), f) * d0, w = 0.13f * sin(f * 12 + t * 0.14f + i * 1.7f); to((X - Z * w) * R, 0.16f + 0.24f * (0.5f + 0.5f * sin(f * 15 + i * 2 + t * 0.1f)), (Z + X * w) * R, 0.13f * sin(PI * clamp(0.06f + 0.88f * f))); } flow(m, gold ? BRASS : NAVY, gold ? GOLD : BLUE, WHITE, k, k, -t * 0.09f * (gold ? 1 : -1)); }
        for (int i = 0, c = m.some(6, 4); i < c; i++) { float w = (t + i * 5) / 19, f = frac(w), a = TAU * rnd(i + (int) w * 7, 5), d = R * (0.3f + 0.55f * rnd(i + (int) w * 7, 6)), o = sin(PI * f); door(m, i % 2 == 0, cos(a) * d, 0.05f, sin(a) * d, 1.5f, 0.38f, 0.3f * (i % 2 * 2 - 1), -sin(a), cos(a), smooth(o * 1.6f) * k, t, 120 + i); if (f < 0.6f) sparks(m, cos(a) * d, 0.7f, sin(a) * d, 0, 0.4f, 0, f * 19, 11, 7, 0.8f, 0.05f, SUN, SKY, 21 + i); }
    }
    /** Shuffling Barrage: a hand of cards is flicked off; each slips into a tear and comes out of another in a different place. */
    private static void barrage(MagicMesh m, float t, float dur, float len) {
        for (int i = 0; i < 5; i++) { float g = clamp((t + 1 - i * 1.4f) / (dur * 0.55f)), o = (i - 2) * 0.55f, o2 = ((i * 3 + 1) % 5 - 2) * 0.55f; if (g <= 0 || g >= 1) continue; boolean gold = i % 2 == 0, late = g > 0.5f; float x = mix(1.6f, len, g), z = late ? mix(o2 * 1.7f, 0, g * 2 - 1) : mix(HZ * 0.5f, o * 1.7f, g * 2), y = late ? mix(0.35f * sin(i * 2.4f), 0, g * 2 - 1) : mix(HY, 0.35f * cos(i * 1.7f), g * 2); int c = late == gold ? BLUE : GOLD;
            CARD.draw(m, x, y, z, 0.034f * smooth(g * 6), PI / 2 + t * 0.9f + i, 0.35f, -99, 99, 0.1f, WHITE); for (int j = 0; j <= 8; j++) { float f = j / 8f; to(mix(Math.max(1.3f, x - 2.4f), x, f), y, z, 0.02f + 0.15f * f); } flow(m, c == GOLD ? BRASS : NAVY, c, WHITE, 0, 0.95f, -t * 0.1f);
            float e = 1 - Math.abs(g - 0.5f) * 4; if (e > 0) { float X = mix(1.6f, len, 0.5f); door(m, gold, X, 0.35f * cos(i * 1.7f) - 0.75f, o * 1.7f, 1.5f, 0.32f, 0, 0, 1, smooth(e * 1.5f), t, 130 + i); door(m, !gold, X + 0.3f, 0.35f * sin(i * 2.4f) - 0.75f, o2 * 1.7f, 1.5f, 0.32f, 0, 0, 1, smooth(e * 1.5f), t, 140 + i); } }
        if (t > dur * 0.8f) sparks(m, len, 0, 0, -0.5f, 0.3f, 0, t - dur * 0.8f, dur * 0.2f + 1, 8, 0.8f, 0.05f, SUN, SKY, 22);
    }
    private static void cardHit(MagicMesh m, float t, float dur, float p) {
        float s = Math.max(0.8f, Math.min(1.8f, p * 0.7f)), q = clamp((t + 1) / dur), k = 1 - smooth((q - 0.6f) / 0.4f); for (int i = 0; i <= 12; i++) { float f = i / 6f - 1; to(-0.3f, 0.2f + 0.55f * f * s * 1.4f, f * s * 1.3f, 0.26f * s * (float) Math.sqrt(Math.max(0, 1 - f * f))); } tear(m, 0, 0.92f, -0.39f, ease(q * 5) * (1 - smooth((q - 0.45f) / 0.5f)), 0.5f, NIGHT, DUSK, GOLD, BLUE, t, 150);
        for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + 0.6f, d = s * 1.6f * ease(q * 1.3f); CARD.draw(m, -0.2f + 0.3f * i * q, 0.2f + sin(a) * d - 0.8f * q * q, cos(a) * d, 0.020f * s * k, PI / 2 + t * 0.6f + i, t * 0.5f, -99, 99, 0.1f, WHITE); } sparks(m, 0, 0.2f, 0, 0.3f, 0.2f, 0, t + 1, dur * 0.7f, 20, 1.5f * s, 0.07f, SUN, SKY, 23); glow(m, 0, 0.2f, 0, 1.2f * s, GOLD, 1 - clamp(t / 4));
    }
    /** Grand Reversal, on each: caught between two tears that turn round it, one from above and one from below. */
    private static void turned(MagicMesh m, float t, float dur, float p) {
        float s = Math.max(1, Math.min(1.6f, p)), q = clamp((t + 1) / dur), a = PI * smooth(q * 1.4f), o = ease(q * 5) * (1 - smooth((q - 0.62f) / 0.38f)); for (int e = 0; e < 2; e++) { float b = a + e * PI, cx = sin(b) * 0.95f * s, cy = 0.2f + cos(b) * 1.05f * s; for (int i = 0; i <= 12; i++) { float f = i / 6f - 1; to(cx * 0.35f, cy, cx + f * 0.95f * s, 0.24f * s * (float) Math.sqrt(Math.max(0, 1 - f * f))); } tear(m, 0.5f, 0.87f, 0, o, 0.45f, e == 0 ? HEARTH : NIGHT, e == 0 ? NOON : DUSK, e == 0 ? GOLD : BLUE, e == 0 ? SUN : SKY, t, 160 + e);
            for (int i = 0; i <= 12; i++) { float f = i / 12f, c = b - 2.4f * (1 - f); to(0, 0.2f + cos(c) * 1.45f * s, sin(c) * 1.45f * s, 0.02f + 0.15f * f); } flow(m, e == 0 ? BRASS : NAVY, e == 0 ? GOLD : BLUE, WHITE, 0, o, -t * 0.1f); }
        sparks(m, 0, 0.2f, 0, 0, 0, 0, t - dur * 0.35f, dur * 0.45f, 22, 1.5f * s, 0.07f, SUN, SKY, 24);
    }
    /** Under them the ground itself goes round: a golden half and a blue half that change sides, with a tear along the seam. */
    private static void reversal(MagicMesh m, float t, float dur, float r) {
        float q = clamp((t + 1) / dur), a = PI * smooth((q - 0.1f) / 0.6f), k = smooth(q * 8) * (1 - smooth((q - 0.78f) / 0.22f)), R = r * ease(q * 5); int s = m.some(18, 10);
        for (int h = 0; h < 2; h++) { for (int j = 0; j < 4; j++) for (int i = 0; i <= s; i++) { float b = a + h * PI + PI * i / s, d = R * (j == 0 ? 0.05f : j == 1 ? 0.6f : j == 2 ? 0.93f : 1.08f), x = cos(b) * d, z = sin(b) * d; m.node(x, 0.04f, z, 0.5f, 0.5f, alpha(j < 2 ? h == 0 ? HEARTH : NIGHT : h == 0 ? GOLD : BLUE, near(m, x, 0.04f, z) * k * (j == 3 ? 0 : j == 2 ? 0.95f : 0.62f))); } m.net(SOFT, false, s + 1);
            for (int e = 0; e < 3; e++) { for (int i = 0; i <= 14; i++) { float f = i / 14f, b = a + h * PI + 0.35f + e * 0.95f - 1.0f * (1 - f), d = R * (0.92f - 0.2f * e); to(cos(b) * d, 0.25f + 0.5f * f * (e + 1) * 0.6f, sin(b) * d, 0.02f + 0.19f * f); } flow(m, h == 0 ? BRASS : NAVY, h == 0 ? GOLD : BLUE, WHITE, 0, 0.95f * k * sin(PI * clamp(q * 1.25f)), -t * 0.1f); }
            for (int e = 0; e < 4; e++) { float b = a + h * PI + 0.4f + 0.75f * e, d = R * (0.55f + 0.1f * (e % 3)), y = 0.3f + 1.5f * sin(PI * clamp(q * 1.2f)) * (0.6f + 0.4f * rnd(e, h)); block(m, KIT, cos(b) * d, y, sin(b) * d, 0.27f * k, b + t * 0.1f, 0.3f + a, h == 0 ? EARTH : STONE, h == 0 ? SOD : STONE); } door(m, h == 0, cos(a + h * PI) * R * 0.94f, 0, sin(a + h * PI) * R * 0.94f, 3.2f, 0.8f, 0.1f, -sin(a), cos(a), k, t, 170 + h); }
    }
    /** Total Swap: a tear from the ground to the sky parts the place into a golden and a blue half; at the stroke the halves change sides. */
    private static void total(MagicMesh m, float t, float dur, float r) {
        float hit = Math.min(130, dur * 0.59f), up = smooth((t + 2) / (hit * 0.6f)), e = t - hit, g = smooth(e / (hit * 0.17f)), k = 1 - smooth((t - hit * 1.4f) / (dur - hit * 1.4f)); boolean done = e > hit * 0.085f; int s = m.some(16, 9);
        for (int h = 0; h < 2; h++) { boolean gold = h == 0 != done; for (int j = 0; j < 4; j++) for (int i = 0; i <= s; i++) { float b = h * PI + PI * i / s, d = r * up * (j == 0 ? 0.03f : j == 1 ? 0.6f : j == 2 ? 0.95f : 1.05f), x = cos(b) * d, z = sin(b) * d; m.node(x, 0.04f, z, 0.5f, 0.5f, alpha(j < 2 ? gold ? HEARTH : NIGHT : gold ? GOLD : BLUE, near(m, x, 0.04f, z) * k * (j == 3 ? 0 : j == 2 ? 0.95f : 0.55f))); } m.net(SOFT, false, s + 1); }
        for (int w = -1; w < 2; w += 2) { int c = 15; float H = r * 0.95f * up; for (int i = 0; i < c; i++) { float f = i / (c - 1f), o = 2 * f - 1; to(w * r * 0.62f + 0.6f * (rnd(i, 7 + w) - 0.5f), H * f, 0.5f * (rnd(i, 9 + w) - 0.5f), (0.25f + 1.35f * sin(PI * clamp(e / 16 + 0.1f)) * (e > 0 ? 1 : 0.12f) + 0.35f * up) * (float) Math.pow(Math.max(0, 1 - o * o), 0.7)); } tear(m, w * 0.35f, 0, 0.94f, up * k * (e > 16 ? 1 - smooth((e - 16) / 20) : 1), 0.45f, NIGHT, DUSK, GOLD, BLUE, t, 180 + w); }
        for (int i = 0, c = m.some(14, 9); i < c; i++) { float a = TAU * (i + 0.5f) / c, d = r * (0.5f + 0.38f * rnd(i, 3)), lift = smooth((t - hit * 0.3f - i * 2) / (hit * 0.4f)), x = cos(a) * d, z = sin(a) * d * (1 - 2 * g), b = 4 * g * (1 - g), y = 0.3f + (1.6f + 1.4f * rnd(i, 4)) * lift + 3.2f * b * rnd(i, 5) - 3 * smooth((e - hit * 0.2f) / 12); boolean gold = z > 0 == !done; if (y > -0.4f) block(m, KIT, x, y, z, 0.5f * lift * k, a + t * 0.04f, 0.3f * sin(t * 0.06f + i) + PI * g, i % 2 == 0 ? EARTH : STONE, i % 2 == 0 ? SOD : STONE);
            if (b > 0.02f) arc(m, x, y, sin(a) * d, x, y, -sin(a) * d, 1.5f, g - 0.45f, g, 0.30f, 0.3f, sin(a) > 0 ? BRASS : NAVY, sin(a) > 0 ? GOLD : BLUE, WHITE, k, t); else if (e < 0) glow(m, x, y - 0.5f, z, 0.9f, z > 0 ? GOLD : BLUE, 0.6f * lift); }
        if (e > 0) { float o = clamp((e - 8) / 28); if (o > 0) swell(m, 0, 0, 0, r * ease(o), 1.4f, 1.5f * (1 - o), DUSK, SUN, 1 - o, 3); sparks(m, 0, 2, 0, 0, 0.3f, 0, e - 6, 30, 44, r * 0.45f, 0.13f, SUN, SKY, 34); } else for (int w = 0, c = m.some(6, 4); w < c; w++) { float a = TAU * w / c + t * 0.03f; for (int i = 0; i <= 12; i++) { float f = i / 12f, b = a - 0.9f * (1 - f), d = r * (0.9f - 0.1f * f) * up; to(cos(b) * d, 0.3f + 1.3f * f, sin(b) * d, 0.03f + 0.2f * f); } flow(m, w % 2 == 0 ? BRASS : NAVY, w % 2 == 0 ? GOLD : BLUE, WHITE, 0, 0.9f * up, -t * 0.08f); }
    }
}
