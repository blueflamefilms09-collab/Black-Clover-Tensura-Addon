package com.newuniverse.nusmp.vfx.client.avatar;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.avatar.AvatarMagic.ground;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The magic of the seven effects of the avatar skill, moment by moment, round the bodies of an {@link AvatarCast}. The approved films (docs/previews/avatar_effects) with the places of the real bodies put in.
 * At most {@link MagicMesh#MAX_QUADS} faces each, a third of that far away (AvatarScenesTest), nothing allocated in a frame.
 */
public final class AvatarScenes {
    private AvatarScenes() {}

    private static final int[] COL = AvatarMagic.SELF;
    private static final int SOUL = AvatarMagic.SOUL, GOLD = AvatarMagic.GOLD, WHITE = AvatarMagic.WHITE, PALE = AvatarMagic.PALE;
    private static final float PI = 3.1416f, TAU = 6.2832f;

    /** {@link AvatarCast#act} must have run for every body of this moment. */
    public static void play(MagicMesh m, float t, AvatarCast who) {
        ground = 0;
        switch (who.kind) {
            case AvatarCast.CREATE -> create(m, t, who);
            case AvatarCast.POSSESS -> possess(m, t, who);
            case AvatarCast.PROJECT -> project(m, t, who);
            case AvatarCast.SWAP -> swap(m, t, who);
            case AvatarCast.LEGION -> legion(m, t, who);
            case AvatarCast.CONVERGE -> converge(m, t, who);
            default -> god(m, t, who);
        }
    }

    /** A sigil that writes itself on the ground, eight threads pinned to it from your hands, a cage of threads, and the body is woven from the feet up. */
    private static void create(MagicMesh m, float t, AvatarCast who) {
        float Z = who.z, Y = who.rise, lift = smooth(t / 12) * (1 - smooth((t - 86) / 14));
        Actor you = who.main, it = who.other[0]; float[] a = you.handR, b = you.handL;
        float line = AvatarCast.line(t), s = it.scale, woven = clamp((t - 36) / 5), wake = smooth((t - 80) / 6), free = clamp((t - 86) / 18);
        m.sigil(AvatarMagic.LOOM, 0, Y + .05f, Z, 0, 1, 0, 1.9f, t * .022f, .05f, clamp((t - 6) / 24), free, SOUL, GOLD);
        for (int k = 0; k < 2; k++) { float[] h = k == 0 ? a : b; m.light(h[0], h[1], h[2], .42f, SOUL, lift * (1 - free)); m.sigil(AvatarMagic.LOOM, h[0], h[1], h[2] + .16f, 0, 0, 1, .34f, t * .05f * (k == 0 ? 1 : -1), .03f, clamp((t - 2) / 9), clamp((t - 84) / 10), SOUL, GOLD); }
        for (int i = 0; i < 8; i++) {                                                 // the pins on the ring, the threads to them and the cage over it
            float g = TAU * i / 8 + t * .022f, px = sin(g) * 1.7f, pz = Z + cos(g) * 1.7f, from = 10 + i * 2.2f, pin = clamp((t - from - 6) / 3) * (1 - free); float[] h = i % 2 == 0 ? a : b;
            AvatarMagic.thread(m, t, i, h[0], h[1], h[2], px, Y + .07f, pz, -.9f, .05f, clamp((t - from) / 7), clamp((t - 84 - i) / 8), i % 2 == 0 ? SOUL : GOLD);
            if (pin > 0) { m.sprite(SPARK, true, px, Y + .12f, pz, .30f * pin + .5f * (1 - clamp((t - from - 6) / 8)), t * .05f, WHITE); m.light(px, Y + .1f, pz, .35f, SOUL, pin); }
            float up = clamp((t - 28 - i) / 9), off = 1 + 1.6f * free; if (up > 0 && free < 1) AvatarMagic.thread(m, t, 20 + i, px * off, Y + .07f, Z + (pz - Z) * off, px * .12f * (1 + 9 * free), Y + 3.5f + free, Z + (pz - Z) * .12f * (1 + 9 * free), .0f, .045f, up, 0, alpha(i % 2 == 0 ? SOUL : PALE, 1 - free));
            if (woven > 0 && line < 2.04f) AvatarMagic.thread(m, t, 40 + i, px * .75f, Y + line * s + .9f, Z + (pz - Z) * .75f, px * .16f, Y + line * s + .1f, Z + (pz - Z) * .16f, .12f, .03f, woven, 0, i % 2 == 0 ? GOLD : PALE);
        }
        if (t > 28 && free < 1) { m.light(0, Y + 3.55f, Z, .8f, GOLD, clamp((t - 30) / 8) * (1 - free)); m.sprite(SPARK, true, 0, Y + 3.55f, Z, .55f * clamp((t - 34) / 6) * (1 - free), t * .06f, WHITE); }
        if (line < 2.04f) AvatarMagic.loomRing(m, t, 0, Y + line * s + .1f, Z, line < .75f ? .42f : line < 1.5f ? .62f : .48f, .8f * woven, SOUL);
        AvatarMagic.gather(m, t, 0, Y + 1.2f, Z, 2.6f, woven * (1 - smooth((t - 72) / 8)), 10, SOUL);
        AvatarMagic.eyes(m, it.eyeR, it.eyeL, wake * (1 - smooth((t - 100) / 12)), clamp((t - 81) / 3) * (1 - smooth((t - 85) / 9)), SOUL);
        ground = Y;
        AvatarMagic.burst(m, t, 0, Y + 1.2f, Z, 3.6f, (t - 86) / 22, SOUL, GOLD);
    }

    /** Your soul is lifted out of you, runs over as a river of light and takes the other body; one silver cord stays between you. */
    private static void possess(MagicMesh m, float t, AvatarCast who) {
        float Z = who.z, Y = who.rise, away = smooth((t - 14) / 10), go = smooth((t - 26) / 20), in = smooth((t - 45) / 8), wake = smooth((t - 52) / 5), arch = in * (1 - wake);
        Actor you = who.main, it = who.other[0]; float[] a = you.heart, b = it.heart;
        if (away > 0 && t < 48) {                                                       // the soul itself is AvatarCast.possessSoul
            float on = away * (1 - smooth((t - 43) / 5)); float[] c = who.possessSoul(t).heart; m.halo(c[0], c[1], c[2], .5f, 1.5f, alpha(SOUL, .5f * on)); m.light(c[0], c[1], c[2], .45f, SOUL, on);
            AvatarMagic.stream(m, t, a[0], a[1], a[2], b[0], b[1], b[2], 1.45f, .20f, clamp(go * 1.02f), clamp(go * 1.5f - .62f), SOUL, 3);
        }
        AvatarMagic.gather(m, t, a[0], a[1], a[2], 1.6f, smooth(t / 8) * (1 - smooth((t - 18) / 8)), 9, SOUL);
        m.sigil(AvatarMagic.LOOM, 0, .05f, 0, 0, 1, 0, 1.25f, t * .03f, .04f, clamp((t - 2) / 16), clamp((t - 66) / 20), SOUL, PALE);
        m.sigil(AvatarMagic.LOOM, 0, Y + .05f, Z, 0, 1, 0, 1.25f, -t * .03f, .04f, clamp((t - 22) / 18), clamp((t - 70) / 20), COL[1], GOLD);
        AvatarMagic.thread(m, t, 3, a[0], a[1], a[2], b[0], b[1], b[2], .55f, .035f, clamp((t - 46) / 8), clamp((t - 82) / 10), alpha(0xFFE6F2FF, .9f));
        m.light(b[0], b[1], b[2], 1.1f, SOUL, in * (1 - smooth((t - 56) / 10)));
        if (arch > .02f) m.shell(FLAME, true, 0, Y + 1.35f, Z, 1.35f - .35f * in, t * .07f, alpha(SOUL, arch), RIM);
        AvatarMagic.eyes(m, it.eyeR, it.eyeL, wake * (1 - smooth((t - 78) / 12)), clamp((t - 53) / 3) * (1 - smooth((t - 58) / 9)), SOUL);
        ground = Y;
        AvatarMagic.burst(m, t, 0, Y + 1.3f, Z, 3.1f, (t - 54) / 24, SOUL, COL[1]);
        AvatarMagic.aura(m, t, 0, Y + .02f, Z, .62f, 2.5f, smooth((t - 58) / 10) * (1 - smooth((t - 80) / 12)), SOUL);
    }

    /** Your avatar comes to you in pieces of light, they circle in and close round you, and you are it. */
    private static void project(MagicMesh m, float t, AvatarCast who) {
        Actor it = who.main; float line = 2.1f * smooth((t - 42) / 9), lift = it.lift;
        m.sigil(AvatarMagic.LOOM, 0, 1.55f + lift, -.95f, 0, 0, 1, 1.75f, t * .03f, -.16f, clamp((t - 2) / 20), clamp((t - 56) / 14), GOLD, SOUL);
        m.sigil(AvatarMagic.LOOM, 0, .05f, 0, 0, 1, 0, 1.35f, -t * .03f, .05f, clamp((t - 6) / 18), clamp((t - 60) / 16), SOUL, GOLD);
        for (int k = 0; k < 6; k++) {                                                   // the paths of the pieces: three pairs of threads that wind closer
            float on = span(t, 8 + k, 16 + k, 40, 48); if (on <= .02f) continue; float shrink = 1 - .62f * smooth((t - 14) / 30);
            for (int q = 0; q <= 26; q++) { float f = q / 26f, g = k * TAU / 6 + f * 4.4f + t * .16f, r = (1.75f - .5f * f) * shrink; m.point(sin(g) * r, .1f + lift + f * 2.3f, cos(g) * r, .06f * sin(PI * clamp(f * .96f + .02f)), alpha(k % 2 == 0 ? GOLD : SOUL, on)); }
            m.ribbon(RIBBON, true, 3.5f, -t * .1f);
        }
        if (line > .02f && line < 2.09f) AvatarMagic.loomRing(m, t, 0, line + lift, 0, .62f, 1, GOLD);
        ground = 0;
        AvatarMagic.burst(m, t, 0, 1.2f, 0, 3.2f, (t - 51) / 22, GOLD, SOUL);
        AvatarMagic.eyes(m, it.eyeR, it.eyeL, smooth((t - 50) / 3) * (1 - smooth((t - 72) / 10)), clamp((t - 50) / 3) * (1 - smooth((t - 55) / 8)), GOLD);
        AvatarMagic.aura(m, t, 0, .02f, 0, .70f, 2.7f, smooth((t - 56) / 9) * (1 - smooth((t - 74) / 10)), GOLD);
    }

    /** Two linked sigils; both souls rise, pass each other in the middle and go home into the wrong body. The colours of the sigils change places with them. */
    private static void swap(MagicMesh m, float t, AvatarCast who) {
        float Z = who.z, Y = who.rise, out = smooth((t - 14) / 10), go = smooth((t - 26) / 28), in = smooth((t - 52) / 7), hang = .30f * smooth((t - 6) / 12) * (1 - smooth((t - 62) / 9)); int A = SOUL, B = COL[1];
        float link = clamp((t - 8) / 14), fade = clamp((t - 66) / 18);
        for (int i = 0; i < 2; i++) { int c = blend(i == 0 ? A : B, i == 0 ? B : A, smooth((t - 38) / 8)); m.sigil(AvatarMagic.TWINS, 0, i * Y + .05f, i * Z, 0, 1, 0, 1.6f, t * .035f * (i == 0 ? 1 : -1), .05f, clamp((t - 1) / 18), fade, c, blend(A, B, i == 0 ? smooth((t - 38) / 8) * .0f + (1 - smooth((t - 38) / 8)) : smooth((t - 38) / 8))); m.light(0, i * Y + .2f, i * Z, 1.3f, c, .5f * link * (1 - fade)); }
        for (int k = 0; k < 4; k++) {                                                   // the path on the ground: a lying eight through both sigils, and light that runs on it
            for (int q = 0; q <= 48; q++) { float f = q / 48f, g = f * TAU, w = (k < 2 ? 1 : 1.12f) * 1.05f; m.point(sin(g * 2) * .95f * w, .07f + Y * (.5f - .5f * cos(g)), Z / 2 - cos(g) * (Z / 2 + 1.15f) * (k < 2 ? 1 : 1.05f), k < 2 ? .07f : .03f, alpha(blend(A, B, (k % 2 == 0 ? f : 1 - f)), link * (1 - fade) * (.35f + .65f * (.5f + .5f * sin(g * 3 - t * .45f + k * PI))))); }
            m.ribbon(RIBBON, true, 9, -t * .06f);
        }
        if (out > 0 && in < 1) for (int i = 0; i < 2; i++) {
            float on = out * (1 - smooth((t - 54) / 5)); int c = i == 0 ? A : B;
            float[] h = who.swapSoul(i, t).heart; m.halo(h[0], h[1], h[2], .4f, 1.35f, alpha(c, .55f * on)); m.light(h[0], h[1], h[2], .4f, c, on);
            for (int k = 0; k < 4; k++) { for (int q = 0; q <= 16; q++) { float e = q / 16f, back = clamp(go - e * .34f), G = back * TAU + i * PI, R = .85f * sin(back * PI), F = i == 0 ? back : 1 - back, wind = k * TAU / 3 + e * 9 - t * .3f, o = k == 0 ? 0 : .20f * e; m.point(cos(G) * R + cos(wind) * o, hang + Y * F + 1.2f + .55f * out * (1 - in) + .75f * sin(back * PI) + sin(G) * R * .5f + sin(wind) * o, Z * F, (k == 0 ? .34f : .045f) * sin(PI * clamp(e * .9f + .08f)), alpha(k == 0 ? c : blend(c, WHITE, .5f), on * (1 - e) * clamp(go * 8))); } m.ribbon(k == 0 ? FLAME : RIBBON, true, 2.4f, t * .12f); }
        }
        float meet = clamp((t - 37) / 14); ground = Y / 2; AvatarMagic.burst(m, t, 0, Y / 2 + 2.3f, Z / 2, 2.3f, meet, A, B);
        for (int i = 0; i < 2; i++) { int c = i == 0 ? B : A; Actor it = i == 0 ? who.other[0] : who.main; ground = i * Y; AvatarMagic.burst(m, t, 0, i * Y + 1.3f, i * Z, 2.6f, (t - 58) / 22, c, WHITE); AvatarMagic.eyes(m, it.eyeR, it.eyeL, smooth((t - 58) / 3) * (1 - smooth((t - 76) / 12)), clamp((t - 58) / 3) * (1 - smooth((t - 63) / 8)), c); }
    }

    /** One raised hand, five doors of threads, and out of each door steps one of you. */
    private static void legion(MagicMesh m, float t, AvatarCast who) {
        float raise = smooth((t - 3) / 8) * (1 - smooth((t - 74) / 6)), hit = smooth((t - 80) / 4) * (1 - smooth((t - 98) / 10)); float[] h = who.main.handR;
        m.sigil(AvatarMagic.SELVES, 0, .05f, 0, 0, 1, 0, 1.9f, t * .025f, .05f, clamp((t - 1) / 20), clamp((t - 88) / 20), SOUL, GOLD); m.light(h[0], h[1] + .1f, h[2], .55f, SOUL, raise); m.sprite(SPARK, true, h[0], h[1] + .15f, h[2], .5f * raise, t * .08f, WHITE);
        for (int i = 0; i < who.others; i++) {
            Actor it = who.other[i]; if (!it.there) continue;
            float X = it.x, Y = it.y, Z = it.z, at = 12 + i * 7, open = clamp((t - at) / 9), part = smooth((t - at - 9) / 7), step = smooth((t - at - 11) / 20), close = smooth((t - at - 34) / 10), land = clamp((t - at - 31) / 12); int c = COL[i];
            AvatarMagic.thread(m, t, 60 + i, h[0], h[1] + .1f, h[2], X, Y + 2.87f, Z + 1.7f, -.7f, .055f, clamp((t - at + 6) / 7), clamp((t - at - 6) / 9), c);
            ground = Y; AvatarMagic.door(m, t, X, Z + 1.7f, -1, open, part, close, c);
            m.sigil(AvatarMagic.LOOM, X, Y + .05f, Z, 0, 1, 0, 1.0f, t * .04f, .04f, clamp((t - at - 14) / 12), clamp((t - 88) / 18), c, WHITE);
            if (step > .2f) AvatarMagic.eyes(m, it.eyeR, it.eyeL, clamp(step * 3 - 1) * (1 - smooth((t - 98) / 10)), clamp(1 - Math.abs(t - 82) / 5), c);
            AvatarMagic.aura(m, t + i * 7, X, Y + .02f, Z, .58f, 2.2f, .9f * hit, c);
            if (land > 0 && land < 1) AvatarMagic.ripple(m, X, Y + .06f, Z, 1.7f, land, c);
        }
        float o = (t - 80) / 26; if (o > 0 && o < 1) { for (int i = 0; i < m.some(5, 2); i++) AvatarMagic.ripple(m, 0, .06f + i * .05f, 2, 9.5f - i, clamp(o * 1.1f - i * .04f), COL[i]); m.light(0, 1.5f, 1, 5, SOUL, .7f * (1 - o) * (1 - o)); }
    }

    /** Your avatars stand round you on the great web, turn to light one after the other and pour into you; for a breath everything is still, then it all breaks out at once. */
    private static void converge(MagicMesh m, float t, AvatarCast who) {
        float up = who.main.lift, full = smooth((t - 30) / 36), hold = smooth((t - 66) / 9), out = clamp((t - 78) / 30), after = smooth((t - 80) / 6);
        float[] c = who.main.heart;
        m.sigil(AvatarMagic.SELVES, 0, .05f, 0, 0, 1, 0, 4.4f, t * .012f, .06f, clamp(t / 26), clamp((t - 80) / 18), SOUL, GOLD);
        for (int i = 0; i < who.others; i++) {
            Actor it = who.other[i]; if (!it.there) continue;
            float x = it.x, Y = it.y, z = it.z, at = 20 + i * 5, line = AvatarCast.pour(i, t), gone = smooth((t - at - 22) / 6); int k = COL[i];
            if (gone < 1 && line > .02f) AvatarMagic.loomRing(m, t + i * 5, x, Y + line * it.scale, z, .5f, clamp(line * 4) * (1 - gone), k);
            float home = 2.15f * smooth((t - 101 - i) / 13); if (home > .01f && home < 2.14f) AvatarMagic.loomRing(m, t + i * 5, x, Y + home * it.scale, z, .5f, .8f, k);
            AvatarMagic.stream(m, t + i * 11, x, Y + mix(.2f, 1.5f, clamp(line / 2)), z, c[0], c[1], c[2], 1.0f + .3f * (i % 2), .15f, clamp((t - at) / 11), smooth((t - at - 24) / 12), k, 2);
            m.sigil(AvatarMagic.LOOM, x, Y + .08f, z, 0, 1, 0, .95f, -t * .04f, .04f, clamp((t - 6 - i * 2) / 14), clamp((t - at - 24) / 12), k, WHITE);
        }
        float ball = (.35f + .75f * full) * (1 - .72f * hold) * (1 - after);                // the heap of souls in front of the heart
        if (full > .01f && after < 1) { for (int i = 0; i < 5; i++) for (int q = 0; q <= 22; q++) { float f = q / 22f, g = f * TAU, a = i * .63f + t * .03f, X = cos(g) * ball, Y = sin(g) * ball; m.point(c[0] + X * cos(a), c[1] + Y, c[2] + X * sin(a), .06f + .05f * full, alpha(COL[i], full * (.5f + .5f * sin(g + t * .5f + i)))); if (q == 22) m.ribbon(RIBBON, true, 3, -t * .12f); } m.shell(FLAME, true, c[0], c[1], c[2], ball * 1.05f, t * .08f, alpha(PALE, .8f * full), RIM); m.light(c[0], c[1], c[2], 1.1f * ball + .5f * hold, WHITE, full); }
        AvatarMagic.gather(m, t * 1.7f, c[0], c[1], c[2], 4.5f, hold * (1 - after), 16, GOLD);
        if (out > 0) {
            for (int i = 0; i < m.some(5, 2); i++) { float o = clamp(out * 1.25f - i * .06f); if (o > 0 && o < 1) AvatarMagic.ripple(m, 0, .06f + .05f * i, 0, 9 - i * .8f, o, COL[i]); }
            ground = 0; AvatarMagic.burst(m, t, c[0], c[1], c[2], 5.2f, out, WHITE, GOLD); AvatarMagic.pillar(m, t, 0, 0, 1.15f * (1 - .5f * out), 13, clamp((t - 78) / 3) * (1 - smooth((t - 92) / 14)), SOUL);
        }
        for (int i = 0; i < 5; i++) {                                                   // what stays: five lights that circle behind your shoulders
            float g = TAU * i / 5 + t * .06f, on = smooth((t - 86) / 8) * (1 - smooth((t - 112) / 10)), x = sin(g) * 1.15f, y = up + 1.35f + .25f * sin(g * 2), z = cos(g) * 1.15f; if (on <= 0) continue; m.light(x, y, z, .34f, COL[i], on); m.sprite(SPARK, true, x, y, z, .26f, t * .05f, alpha(WHITE, on));
            for (int q = 0; q <= 10; q++) { float G = g - q * .11f; m.point(sin(G) * 1.15f, up + 1.35f + .25f * sin(G * 2), cos(G) * 1.15f, .09f * (1 - q / 11f), alpha(COL[i], on * (1 - q / 11f))); } m.ribbon(RIBBON, true, 1, 0);
        }
        AvatarMagic.aura(m, t, 0, up, 0, .72f, 2.9f, after * (1 - smooth((t - 108) / 14)), GOLD); AvatarMagic.eyes(m, who.main.eyeR, who.main.eyeL, after * (1 - smooth((t - 108) / 14)), clamp((t - 79) / 3) * (1 - smooth((t - 84) / 10)), GOLD);
    }

    /** The web of selves spreads over the ground, threads go up into the sky, and out of them a giant is woven behind you, every avatar you have ever been round it. It bends down, folds itself into you, and the crown closes over your head. */
    private static void god(MagicMesh m, float t, AvatarCast who) {
        float up = who.main.lift, build = smooth((t - 34) / 46), fold = smooth((t - 104) / 14), after = smooth((t - 119) / 6), end = 1 - smooth((t - 152) / 16);
        float[] c = who.main.heart;
        m.sigil(AvatarMagic.SELVES, 0, .05f, 0, 0, 1, 0, mix(3, 6.5f, smooth(t / 40)), t * .010f, .07f, clamp(t / 34), clamp((t - 128) / 26), GOLD, SOUL);
        Actor giant = who.giant(t); float s = giant.scale, gy = giant.y, gz = giant.z, line = 2.2f * build, on = 1 - after;
        if (build > 0 && on > 0) {
            if (build < .995f) AvatarMagic.loomRing(m, t * .5f, 0, gy + line * s, gz, 2.3f, clamp(build * 6), GOLD);
            float look = smooth((t - 82) / 5) * (1 - fold); AvatarMagic.eyes(m, giant.eyeR, giant.eyeL, smooth((t - 82) / 5) * on, clamp((t - 83) / 4) * (1 - smooth((t - 90) / 10)), SOUL);
            m.light(giant.eyeR[0], giant.eyeR[1], giant.eyeR[2], .9f, SOUL, look); m.light(giant.eyeL[0], giant.eyeL[1], giant.eyeL[2], .9f, SOUL, look);
        }
        for (int i = 0; i < 12; i++) {                                                  // threads from the web to the sky, that the giant is made of
            float g = TAU * i / 12 + t * .010f, r = mix(5.9f, 3.0f, build), x = sin(g) * r, z = cos(g) * r, hi = 12.5f; AvatarMagic.thread(m, t * .6f, 80 + i, x, .07f, z, x * .75f, hi, gz + z * .75f, 0, .075f, clamp((t - 18 - i * 1.4f) / 16), clamp((t - 98 - i * .6f) / 12), i % 3 == 0 ? SOUL : i % 3 == 1 ? GOLD : PALE);
        }
        for (int k = 0; k < 2; k++) { float[] h = k == 0 ? giant.handR : giant.handL; if (build > .6f && fold < 1) { AvatarMagic.thread(m, t, 100 + k, h[0], h[1], h[2], c[0], c[1], c[2], .5f, .06f, clamp((t - 70) / 12), clamp((t - 106) / 9), SOUL); m.light(h[0], h[1], h[2], 1.2f, GOLD, clamp(build * 3 - 1.8f) * (1 - fold)); } }
        for (int i = 0; i < who.others; i++) {                                          // the others you are: their bodies of light are AvatarCast.self
            Actor o = who.self(i, t); if (o == null) continue; float show = span(t, 58 + i * 4, 68 + i * 4, 104, 114); float[] h = o.heart;
            m.halo(h[0], h[1], h[2], .5f, 1.6f, alpha(COL[i], .4f * show)); AvatarMagic.thread(m, t, 120 + i, h[0], h[1], h[2], c[0], c[1], c[2], .6f, .05f, clamp((t - 72 - i * 3) / 12), clamp((t - 104) / 10), COL[i]);
        }
        AvatarMagic.gather(m, t, c[0], c[1], c[2], 5.5f, smooth((t - 98) / 8) * (1 - after), 16, GOLD); m.light(c[0], c[1], c[2], 1.5f * fold + .3f, GOLD, smooth((t - 60) / 20) * (1 - after));
        float out = clamp((t - 119) / 32); ground = 0; AvatarMagic.burst(m, t, c[0], c[1], c[2], 7, out, GOLD, SOUL); for (int i = 0; i < m.some(5, 2); i++) { float o = clamp(out * 1.3f - .08f * i); if (o > 0 && o < 1) AvatarMagic.ripple(m, 0, .1f + .05f * i, 0, 11 - i, o, COL[i]); }
        AvatarMagic.pillar(m, t, 0, 0, 1.5f * (1 - .4f * out), 18, clamp((t - 119) / 3) * (1 - smooth((t - 136) / 16)), GOLD);
        float crown = smooth((t - 128) / 14) * end; if (crown > .01f) {                        // the crown: a woven ring over the head with twelve points of light, the web behind the shoulders
            float hy = up + 2.35f, r = .62f; for (int k = 0; k < 3; k++) { for (int q = 0; q <= 36; q++) { float f = q / 36f, g = TAU * f * Math.min(1, crown * 1.1f) + t * .03f, w = .05f * sin(g * 8 + k * TAU / 3); m.point(sin(g) * (r + w), hy + .05f * cos(g * 8 + k * TAU / 3), cos(g) * (r + w), .04f, alpha(k == 0 ? WHITE : k == 1 ? GOLD : SOUL, crown)); } m.ribbon(RIBBON, true, 6, t * .05f); }
            for (int i = 0; i < 12; i++) { float g = TAU * i / 12 + t * .03f, tall = (i % 3 == 0 ? .52f : .26f) * smooth((t - 132 - i) / 8); if (tall > .01f) { for (int q = 0; q <= 6; q++) { float k = q / 6f, R = r + tall * (.38f * k * k); m.point(sin(g + .10f * sin(k * PI)) * R, hy + tall * k, cos(g + .10f * sin(k * PI)) * R, .055f * (1 - k * .9f), alpha(blend(GOLD, WHITE, k * .7f), crown)); } m.ribbon(FLAME, true, .8f, -t * .03f);  m.sprite(SPARK, true, sin(g) * (r + tall * .38f), hy + tall, cos(g) * (r + tall * .38f), i % 3 == 0 ? .16f : .09f, 0, alpha(i % 3 == 0 ? COL[i / 3] : WHITE, crown)); } }
            m.sigil(AvatarMagic.SELVES, 0, up + 1.5f, -.85f, 0, 0, 1, 1.7f, t * .02f, -.12f, clamp((t - 128) / 18), 1 - end, GOLD, SOUL);
        }
        AvatarMagic.aura(m, t, 0, up, 0, .78f, 3.1f, after * end, GOLD); AvatarMagic.eyes(m, who.main.eyeR, who.main.eyeL, after * end, clamp((t - 121) / 3) * (1 - smooth((t - 126) / 10)), GOLD);
    }
}
