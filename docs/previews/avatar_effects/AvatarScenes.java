import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** The seven powers of the avatar skill, played out moment by moment (20 ticks = 1 second). */
final class AvatarScenes extends AvatarFilm {
    static final String[] SELVES = {"samurai", "paladin", "sorcerer", "druid", "ninja"};
    static final int[] COL = AvatarMagic.SELF;
    static final int SOUL = AvatarMagic.SOUL, GOLD = AvatarMagic.GOLD, WHITE = AvatarMagic.WHITE, PALE = AvatarMagic.PALE;
    static final float PI = 3.1416f, TAU = 6.2832f;

    /** yaw pitch across cx cy cz */
    static float[] camera(String s, float t) {
        return switch (s) {
            case "create" -> new float[]{-50 + t * .10f - 82 * smooth((t - 56) / 26), 9, mix(9.4f, 7.6f, smooth((t - 30) / 45)), 0, 1.75f, mix(2.1f, 2.9f, smooth((t - 30) / 45))};
            case "possess" -> new float[]{-62 + t * .12f - 66 * smooth((t - 32) / 22), 8, 9.4f, 0, 1.75f, 3};
            case "project" -> new float[]{-28 + t * .25f, 7, 6.8f, 0, 1.55f, 0};
            case "swap" -> new float[]{-68 + t * .10f - 56 * smooth((t - 34) / 26), 13, 10.2f, 0, 1.75f, 3.25f};
            case "legion" -> new float[]{-14 + t * .13f, 11, 13.2f, 0, 1.9f, -1.2f};
            case "converge" -> new float[]{-24 + t * .14f, 17, mix(11.2f, 13.5f, smooth((t - 76) / 8)) - 5 * smooth((t - 98) / 16), 0, 2.0f, 0};
            default -> new float[]{-16 + t * .12f, 8, mix(12, 23, smooth((t - 22) / 40)) + 1.5f * smooth((t - 116) / 5) - 16.5f * smooth((t - 126) / 22), 0, mix(2.0f, 6.1f, smooth((t - 22) / 40)) - 3.7f * smooth((t - 126) / 22), 0};
        };
    }
    static void play(String s, MagicMesh m, float t) {
        switch (s) { case "create" -> create(m, t); case "possess" -> possess(m, t); case "project" -> project(m, t); case "swap" -> swap(m, t); case "legion" -> legion(m, t); case "converge" -> converge(m, t); default -> god(m, t); }
    }

    /** A sigil that writes itself on the ground, eight threads pinned to it from your hands, a cage of threads, and the body is woven from the feet up. */
    static void create(MagicMesh m, float t) {
        float Z = 4.2f, lift = smooth(t / 12) * (1 - smooth((t - 86) / 14)), work = lift * .10f * sin(t * .45f);
        Body you = new Body("you").idle(t); you.set(ARM_R, 1.45f * lift + work, 0, .18f * lift + .05f).set(ARM_L, 1.45f * lift - work, 0, .18f * lift + .05f).solid();
        float[] a = you.hand(ARM_R), b = you.hand(ARM_L);
        float line = 2.05f * smooth((t - 38) / 38), woven = clamp((t - 36) / 5), wake = smooth((t - 80) / 6), free = clamp((t - 86) / 18);
        Body it = new Body("mage").at(0, .10f * woven * (1 - smooth((t - 92) / 8)), Z, PI).idle(t); it.head(.55f * (1 - wake), 0).set(ARM_R, .03f, 0, .10f + .55f * wake * (1 - free)).set(ARM_L, .03f, 0, .10f + .55f * wake * (1 - free));
        if (line > .01f) it.solid(-1, line >= 2.04f ? 9 : line);
        if (woven > 0 && t < 90) { float ahead = line + .75f * woven; it.woven(alpha(SOUL, .95f * woven * (1 - smooth((t - 78) / 10))), line, ahead, -t * .02f); it.woven(alpha(SOUL, .6f * (1 - smooth((t - 78) / 10))), line - .45f, line, t * .02f); }
        m.sigil(AvatarMagic.LOOM, 0, .05f, Z, 0, 1, 0, 1.9f, t * .022f, .05f, clamp((t - 6) / 24), free, SOUL, GOLD);
        for (int k = 0; k < 2; k++) { float[] h = k == 0 ? a : b; m.light(h[0], h[1], h[2], .42f, SOUL, lift * (1 - free)); m.sigil(AvatarMagic.LOOM, h[0], h[1], h[2] + .16f, 0, 0, 1, .34f, t * .05f * (k == 0 ? 1 : -1), .03f, clamp((t - 2) / 9), clamp((t - 84) / 10), SOUL, GOLD); }
        for (int i = 0; i < 8; i++) {                                                 // the pins on the ring, the threads to them and the cage over it
            float g = TAU * i / 8 + t * .022f, px = sin(g) * 1.7f, pz = Z + cos(g) * 1.7f, from = 10 + i * 2.2f, pin = clamp((t - from - 6) / 3) * (1 - free); float[] h = i % 2 == 0 ? a : b;
            AvatarMagic.thread(m, t, i, h[0], h[1], h[2], px, .07f, pz, -.9f, .05f, clamp((t - from) / 7), clamp((t - 84 - i) / 8), i % 2 == 0 ? SOUL : GOLD);
            if (pin > 0) { m.sprite(SPARK, true, px, .12f, pz, .30f * pin + .5f * (1 - clamp((t - from - 6) / 8)), t * .05f, WHITE); m.light(px, .1f, pz, .35f, SOUL, pin); }
            float up = clamp((t - 28 - i) / 9), off = 1 + 1.6f * free; if (up > 0 && free < 1) AvatarMagic.thread(m, t, 20 + i, px * off, .07f, Z + (pz - Z) * off, px * .12f * (1 + 9 * free), 3.5f + free, Z + (pz - Z) * .12f * (1 + 9 * free), .0f, .045f, up, 0, alpha(i % 2 == 0 ? SOUL : PALE, 1 - free));
            if (woven > 0 && line < 2.04f) AvatarMagic.thread(m, t, 40 + i, px * .75f, line + .9f, Z + (pz - Z) * .75f, px * .16f, line + .1f, Z + (pz - Z) * .16f, .12f, .03f, woven, 0, i % 2 == 0 ? GOLD : PALE);
        }
        if (t > 28 && free < 1) { m.light(0, 3.55f, Z, .8f, GOLD, clamp((t - 30) / 8) * (1 - free)); m.sprite(SPARK, true, 0, 3.55f, Z, .55f * clamp((t - 34) / 6) * (1 - free), t * .06f, WHITE); }
        if (line < 2.04f) AvatarMagic.loomRing(m, t, 0, line + .1f, Z, line < .75f ? .42f : line < 1.5f ? .62f : .48f, .8f * woven, SOUL);
        AvatarMagic.gather(m, t, 0, 1.2f, Z, 2.6f, woven * (1 - smooth((t - 72) / 8)), 10, SOUL);
        AvatarMagic.eyes(m, it.eye(-1), it.eye(1), wake * (1 - smooth((t - 100) / 12)), clamp((t - 81) / 3) * (1 - smooth((t - 85) / 9)), SOUL);
        AvatarMagic.burst(m, t, 0, 1.2f, Z, 3.6f, (t - 86) / 22, SOUL, GOLD);
    }

    /** Your soul is lifted out of you, runs over as a river of light and takes the other body; one silver cord stays between you. */
    static void possess(MagicMesh m, float t) {
        float Z = 6, slump = smooth((t - 22) / 14), away = smooth((t - 14) / 10), go = smooth((t - 26) / 20), in = smooth((t - 45) / 8), wake = smooth((t - 52) / 5);
        Body you = new Body("you").idle(t); you.dark = 1 - .45f * slump; you.head(.45f * slump - .25f * away * (1 - slump), 0).set(ARM_R, .5f * away * (1 - slump) + .12f * slump, 0, .06f + .45f * away * (1 - slump)).set(ARM_L, .5f * away * (1 - slump) + .12f * slump, 0, .06f + .45f * away * (1 - slump)); you.lean = .10f * slump; you.solid();
        float arch = in * (1 - wake); Body it = new Body("samurai").at(0, .35f * smooth((t - 44) / 8) * (1 - smooth((t - 62) / 8)), Z, PI).idle(t); it.head(.38f * (1 - in) - .45f * arch, 0).set(ARM_R, -.35f * arch + 1.25f * smooth((t - 66) / 8), 0, .06f + 1.1f * arch).set(ARM_L, -.35f * arch, 0, .06f + 1.1f * arch); it.lean = -.16f * arch; it.solid();
        if (in > 0 && t < 66) it.woven(alpha(SOUL, in * (1 - smooth((t - 54) / 11))), -1, 9, t * .05f);
        float[] a = you.heart(), b = it.heart();
        if (away > 0 && t < 48) {                                                       // the soul itself
            float f = go, s = sin(f * PI); Body soul = new Body("you").at(0, .25f * away + 1.15f * s + .1f * f, .35f * away + (Z - .35f) * f, 0); soul.lean = 1.15f * s; soul.head(-.5f * s, 0).set(ARM_R, .3f + 2.3f * s, 0, .25f).set(ARM_L, .3f + 2.3f * s, 0, .25f).set(LEG_R, -.25f * s, 0, .05f).set(LEG_L, .1f * s, 0, .05f);
            float on = away * (1 - smooth((t - 43) / 5)); soul.ghost(alpha(0xFF9FFCEF, .80f * on), -1, 9); soul.woven(alpha(SOUL, .35f * on), -1, 9, t * .04f); float[] c = soul.heart(); m.halo(c[0], c[1], c[2], .5f, 1.5f, alpha(SOUL, .5f * on)); m.light(c[0], c[1], c[2], .45f, SOUL, on);
            AvatarMagic.stream(m, t, a[0], a[1], a[2], b[0], b[1], b[2], 1.45f, .20f, clamp(go * 1.02f), clamp(go * 1.5f - .62f), SOUL, 3);
        }
        AvatarMagic.gather(m, t, a[0], a[1], a[2], 1.6f, smooth(t / 8) * (1 - smooth((t - 18) / 8)), 9, SOUL);
        m.sigil(AvatarMagic.LOOM, 0, .05f, 0, 0, 1, 0, 1.25f, t * .03f, .04f, clamp((t - 2) / 16), clamp((t - 66) / 20), SOUL, PALE);
        m.sigil(AvatarMagic.LOOM, 0, .05f, Z, 0, 1, 0, 1.25f, -t * .03f, .04f, clamp((t - 22) / 18), clamp((t - 70) / 20), COL[1], GOLD);
        AvatarMagic.thread(m, t, 3, a[0], a[1], a[2], b[0], b[1], b[2], .55f, .035f, clamp((t - 46) / 8), 0, alpha(0xFFE6F2FF, .9f));
        m.light(b[0], b[1], b[2], 1.1f, SOUL, in * (1 - smooth((t - 56) / 10)));
        if (arch > .02f) m.shell(FLAME, true, 0, 1.35f, Z, 1.35f - .35f * in, t * .07f, alpha(SOUL, arch), RIM);
        AvatarMagic.eyes(m, it.eye(-1), it.eye(1), wake, clamp((t - 53) / 3) * (1 - smooth((t - 58) / 9)), SOUL);
        AvatarMagic.burst(m, t, 0, 1.3f, Z, 3.1f, (t - 54) / 24, SOUL, COL[1]);
        AvatarMagic.aura(m, t, 0, .02f, Z, .62f, 2.5f, smooth((t - 58) / 10), SOUL);
    }

    /** Your avatar comes to you in pieces of light, they circle in and close round you, and you are it. */
    static void project(MagicMesh m, float t) {
        float up = smooth((t - 2) / 10), done = smooth((t - 48) / 6), line = 2.1f * smooth((t - 42) / 9), rest = smooth((t - 60) / 10);
        float lift = .32f * smooth((t - 6) / 14) * (1 - smooth((t - 56) / 7)); String who = "paladin"; Body you = new Body("you"), it = new Body(who);
        for (Body b : new Body[]{you, it}) { b.at(0, lift, 0, 0).idle(t).head(.35f * up * (1 - done), 0); float s = .75f * up * (1 - rest); b.set(ARM_R, .03f + 1.35f * smooth((t - 64) / 8), 0, .06f + s).set(ARM_L, .03f, 0, .06f + s); }
        you.solid(line - .001f, 9); if (line > .01f) it.solid(-1, line > 2.09f ? 9 : line);
        if (t > 8 && t < 58) {
            it.plates(alpha(0xFFFFE2A8, 1), (i, h) -> { float at = 14 + h * 11 + 6 * rnd(i, 7), k = clamp((t - at) / 11), o = 1 - ease(k); return new float[]{o * 1.5f, clamp((t - at + 1) / 4) * (.95f - .35f * k + .8f * clamp(1 - Math.abs(t - at - 11) / 3)) * (1 - smooth((t - 48) / 9))}; });
            it.woven(alpha(GOLD, .55f * smooth((t - 26) / 14) * (1 - smooth((t - 50) / 7))), line, 9, -t * .03f);
        }
        m.sigil(AvatarMagic.LOOM, 0, 1.55f + lift, -.95f, 0, 0, 1, 1.75f, t * .03f, -.16f, clamp((t - 2) / 20), clamp((t - 56) / 14), GOLD, SOUL);
        m.sigil(AvatarMagic.LOOM, 0, .05f, 0, 0, 1, 0, 1.35f, -t * .03f, .05f, clamp((t - 6) / 18), clamp((t - 60) / 16), SOUL, GOLD);
        for (int k = 0; k < 6; k++) {                                                   // the paths of the pieces: three pairs of threads that wind closer
            float on = span(t, 8 + k, 16 + k, 40, 48); if (on <= .02f) continue; float shrink = 1 - .62f * smooth((t - 14) / 30);
            for (int q = 0; q <= 26; q++) { float f = q / 26f, g = k * TAU / 6 + f * 4.4f + t * .16f, r = (1.75f - .5f * f) * shrink; m.point(sin(g) * r, .1f + lift + f * 2.3f, cos(g) * r, .06f * sin(PI * clamp(f * .96f + .02f)), alpha(k % 2 == 0 ? GOLD : SOUL, on)); }
            m.ribbon(RIBBON, true, 3.5f, -t * .1f);
        }
        if (line > .02f && line < 2.09f) AvatarMagic.loomRing(m, t, 0, line + lift, 0, .62f, 1, GOLD);
        AvatarMagic.burst(m, t, 0, 1.2f, 0, 3.2f, (t - 51) / 22, GOLD, SOUL);
        AvatarMagic.eyes(m, it.eye(-1), it.eye(1), smooth((t - 50) / 3) * (1 - smooth((t - 72) / 10)), clamp((t - 50) / 3) * (1 - smooth((t - 55) / 8)), GOLD);
        AvatarMagic.aura(m, t, 0, .02f, 0, .70f, 2.7f, smooth((t - 56) / 9), GOLD);
    }

    /** Two linked sigils; both souls rise, pass each other in the middle and go home into the wrong body. The colours of the sigils change places with them. */
    static void swap(MagicMesh m, float t) {
        float Z = 6.5f, out = smooth((t - 14) / 10), go = smooth((t - 26) / 28), in = smooth((t - 52) / 7), limp = out * (1 - in), hang = .30f * smooth((t - 6) / 12) * (1 - smooth((t - 62) / 9)); int A = SOUL, B = COL[1];
        Body[] b = {new Body("you").at(0, hang, 0, 0), new Body("ranger").at(0, hang, Z, PI)};
        for (int i = 0; i < 2; i++) { b[i].idle(t + i * 9).head(.42f * limp - .2f * smooth((t - 58) / 5) * (1 - smooth((t - 66) / 8)), 0).set(ARM_R, .03f, 0, .06f + .5f * limp).set(ARM_L, .03f + (i == 0 ? 1.2f : 0) * smooth((t - 70) / 7) * (1 - smooth((t - 84) / 6)), 0, .06f + .5f * limp); b[i].dark = 1 - .35f * limp; b[i].solid(); int mine = i == 0 ? A : B, other = i == 0 ? B : A; b[i].woven(alpha(mine, .8f * span(t, 6, 14, 18, 26)), -1, 9, t * .04f); b[i].woven(alpha(other, span(t, 52, 58, 60, 74)), -1, 9, -t * .04f); }
        float link = clamp((t - 8) / 14), fade = clamp((t - 66) / 18);
        for (int i = 0; i < 2; i++) { int c = blend(i == 0 ? A : B, i == 0 ? B : A, smooth((t - 38) / 8)); m.sigil(AvatarMagic.TWINS, 0, .05f, i * Z, 0, 1, 0, 1.6f, t * .035f * (i == 0 ? 1 : -1), .05f, clamp((t - 1) / 18), fade, c, blend(A, B, i == 0 ? smooth((t - 38) / 8) * .0f + (1 - smooth((t - 38) / 8)) : smooth((t - 38) / 8))); m.light(0, .2f, i * Z, 1.3f, c, .5f * link * (1 - fade)); }
        for (int k = 0; k < 4; k++) {                                                   // the path on the ground: a lying eight through both sigils, and light that runs on it
            for (int q = 0; q <= 48; q++) { float f = q / 48f, g = f * TAU, w = (k < 2 ? 1 : 1.12f) * 1.05f; m.point(sin(g * 2) * .95f * w, .07f, Z / 2 - cos(g) * (Z / 2 + 1.15f) * (k < 2 ? 1 : 1.05f), k < 2 ? .07f : .03f, alpha(blend(A, B, (k % 2 == 0 ? f : 1 - f)), link * (1 - fade) * (.35f + .65f * (.5f + .5f * sin(g * 3 - t * .45f + k * PI))))); }
            m.ribbon(RIBBON, true, 9, -t * .06f);
        }
        if (out > 0 && in < 1) for (int i = 0; i < 2; i++) {
            float f = i == 0 ? go : 1 - go, g = go * TAU * 1.0f + i * PI, r = .85f * sin(go * PI), on = out * (1 - smooth((t - 54) / 5)), s = sin(go * PI); int c = i == 0 ? A : B;
            Body soul = new Body(i == 0 ? "you" : "ranger").at(cos(g) * r * (i == 0 ? 1 : 1), hang + .55f * out * (1 - in) + .75f * s + sin(g) * r * .5f, Z * f, i == 0 ? 0 : PI); soul.lean = 1.0f * s; soul.head(-.4f * s, 0).set(ARM_R, .3f + 1.9f * s, 0, .3f).set(ARM_L, .3f + 1.9f * s, 0, .3f).set(LEG_R, -.3f * s, 0, .05f).set(LEG_L, .05f, 0, .05f);
            soul.ghost(alpha(blend(c, WHITE, .5f), .75f * on), -1, 9); soul.woven(alpha(c, .4f * on), -1, 9, t * .04f); float[] h = soul.heart(); m.halo(h[0], h[1], h[2], .4f, 1.35f, alpha(c, .55f * on)); m.light(h[0], h[1], h[2], .4f, c, on);
            for (int k = 0; k < 4; k++) { for (int q = 0; q <= 16; q++) { float e = q / 16f, back = clamp(go - e * .34f), G = back * TAU + i * PI, R = .85f * sin(back * PI), F = i == 0 ? back : 1 - back, wind = k * TAU / 3 + e * 9 - t * .3f, o = k == 0 ? 0 : .20f * e; m.point(cos(G) * R + cos(wind) * o, hang + 1.2f + .55f * out * (1 - in) + .75f * sin(back * PI) + sin(G) * R * .5f + sin(wind) * o, Z * F, (k == 0 ? .34f : .045f) * sin(PI * clamp(e * .9f + .08f)), alpha(k == 0 ? c : blend(c, WHITE, .5f), on * (1 - e) * clamp(go * 8))); } m.ribbon(k == 0 ? FLAME : RIBBON, true, 2.4f, t * .12f); }
        }
        float meet = clamp((t - 37) / 14); AvatarMagic.burst(m, t, 0, 2.3f, Z / 2, 2.3f, meet, A, B);
        for (int i = 0; i < 2; i++) { int c = i == 0 ? B : A; AvatarMagic.burst(m, t, 0, 1.3f, i * Z, 2.6f, (t - 58) / 22, c, WHITE); AvatarMagic.eyes(m, b[i].eye(-1), b[i].eye(1), smooth((t - 58) / 3), clamp((t - 58) / 3) * (1 - smooth((t - 63) / 8)), c); }
    }

    /** One raised hand, five doors of threads, and out of each door steps one of you. */
    static void legion(MagicMesh m, float t) {
        float[] X = {0, -2.7f, 2.7f, -5.4f, 5.4f}, Zs = {-4.0f, -3.5f, -3.5f, -2.5f, -2.5f}; float raise = smooth((t - 3) / 8) * (1 - smooth((t - 74) / 6)), hit = smooth((t - 80) / 4);
        Body you = new Body("you").at(0, 0, 1.2f, 0).idle(t).set(ARM_R, 2.85f * raise + 1.45f * hit, 0, .12f).head(-.12f * raise, 0); you.solid(); float[] h = you.hand(ARM_R);
        m.sigil(AvatarMagic.SELVES, 0, .05f, 1.2f, 0, 1, 0, 1.9f, t * .025f, .05f, clamp((t - 1) / 20), clamp((t - 88) / 20), SOUL, GOLD); m.light(h[0], h[1] + .1f, h[2], .55f, SOUL, raise); m.sprite(SPARK, true, h[0], h[1] + .15f, h[2], .5f * raise, t * .08f, WHITE);
        for (int i = 0; i < 5; i++) {
            float at = 12 + i * 7, open = clamp((t - at) / 9), part = smooth((t - at - 9) / 7), step = smooth((t - at - 11) / 20), close = smooth((t - at - 34) / 10), land = clamp((t - at - 31) / 12); int c = COL[i];
            AvatarMagic.thread(m, t, 60 + i, h[0], h[1] + .1f, h[2], X[i], 2.87f, Zs[i], -.7f, .055f, clamp((t - at + 6) / 7), clamp((t - at - 6) / 9), c);
            AvatarMagic.door(m, t, X[i], Zs[i], open, part, close, c);
            m.sigil(AvatarMagic.LOOM, X[i], .05f, Zs[i] + 1.7f, 0, 1, 0, 1.0f, t * .04f, .04f, clamp((t - at - 14) / 12), clamp((t - 88) / 18), c, WHITE);
            if (part > 0) { float moving = clamp((t - at - 10) / 3) * (1 - clamp((t - at - 29) / 3)); Body it = new Body(SELVES[i]).at(X[i], 0, Zs[i] - 1.0f + 2.7f * step, 0).idle(t + i * 13).walk(t, moving); it.limb[ARM_R][0] += 1.3f * hit; if (step > .2f) it.solid(); float shine = clamp(step * 4 - .8f) * (1 - smooth((t - at - 26) / 12)); if (step > .2f) { it.woven(alpha(c, shine), -1, 9, t * .03f); AvatarMagic.eyes(m, it.eye(-1), it.eye(1), clamp(step * 3 - 1), clamp(1 - Math.abs(t - 82) / 5), c); } AvatarMagic.aura(m, t + i * 7, X[i], .02f, Zs[i] + 1.7f, .58f, 2.2f, .9f * hit, c); }
            if (land > 0 && land < 1) m.wave(X[i], .06f, Zs[i] + 1.7f, 0, 1, 0, 1.7f, land, c);
        }
        float o = (t - 80) / 26; if (o > 0 && o < 1) { for (int i = 0; i < 5; i++) m.wave(0, .06f + i * .05f, -1, 0, 1, 0, 9.5f - i, clamp(o * 1.1f - i * .04f), COL[i]); m.light(0, 1.5f, 0, 5, SOUL, .7f * (1 - o) * (1 - o)); }
    }

    /** Your avatars stand round you on the great web, turn to light one after the other and pour into you; for a breath everything is still, then it all breaks out at once. */
    static void converge(MagicMesh m, float t) {
        float up = 1.15f * smooth((t - 14) / 40) * (1 - smooth((t - 100) / 12)), full = smooth((t - 30) / 36), hold = smooth((t - 66) / 9), out = clamp((t - 78) / 30), after = smooth((t - 80) / 6);
        Body you = new Body("you").at(0, up, 0, 0).idle(t); float curl = hold * (1 - after), wide = smooth((t - 16) / 16) * (1 - hold) + after * (1 - smooth((t - 100) / 12)); you.set(ARM_R, .2f * wide + 1.1f * curl, 0, .06f + 1.05f * wide).set(ARM_L, .2f * wide + 1.1f * curl, 0, .06f + 1.05f * wide).head(.75f * curl - .3f * wide, 0).set(LEG_R, .15f * wide + .5f * curl, 0, .05f).set(LEG_L, -.1f * wide + .3f * curl, 0, .05f); you.solid();
        float[] c = you.heart();
        m.sigil(AvatarMagic.SELVES, 0, .05f, 0, 0, 1, 0, 4.4f, t * .012f, .06f, clamp(t / 26), clamp((t - 80) / 18), SOUL, GOLD);
        for (int i = 0; i < 5; i++) {
            float g = TAU * i / 5 + .63f, x = sin(g) * 3.5f, z = cos(g) * 3.5f, at = 20 + i * 5, line = 2.15f * smooth((t - at) / 22), gone = smooth((t - at - 22) / 6); int k = COL[i];
            if (gone < 1) { Body it = new Body(SELVES[i]).at(x, 0, z, g + PI).idle(t + 9 * i); float give = smooth((t - 12 - i * 3) / 8); it.set(ARM_R, 1.4f * give, 0, .1f).set(ARM_L, 1.4f * give, 0, .1f); if (line < 2.14f) { it.solid(line - .001f, 9); it.woven(alpha(k, .8f * give), line, line + .5f, t * .03f); } it.ghost(alpha(blend(k, WHITE, .2f), .45f * clamp(line * 2) * (1 - gone)), line - .7f, line); it.woven(alpha(k, .8f * clamp(line * 2) * (1 - gone)), line - 1.0f, line, t * .05f); if (line > .02f) AvatarMagic.loomRing(m, t + i * 5, x, line, z, .5f, clamp(line * 4) * (1 - gone), k); }
            AvatarMagic.stream(m, t + i * 11, x, mix(.2f, 1.5f, clamp(line / 2)), z, c[0], c[1], c[2], 1.0f + .3f * (i % 2), .15f, clamp((t - at) / 11), smooth((t - at - 24) / 12), k, 2);
            m.sigil(AvatarMagic.LOOM, x, .08f, z, 0, 1, 0, .95f, -t * .04f, .04f, clamp((t - 6 - i * 2) / 14), clamp((t - at - 24) / 12), k, WHITE);
        }
        float ball = (.35f + .75f * full) * (1 - .72f * hold) * (1 - after);                // the heap of souls in front of the heart
        if (full > .01f && after < 1) { for (int i = 0; i < 5; i++) for (int q = 0; q <= 22; q++) { float f = q / 22f, g = f * TAU, a = i * .63f + t * .03f, X = cos(g) * ball, Y = sin(g) * ball; m.point(c[0] + X * cos(a), c[1] + Y, c[2] + X * sin(a), .06f + .05f * full, alpha(COL[i], full * (.5f + .5f * sin(g + t * .5f + i)))); if (q == 22) m.ribbon(RIBBON, true, 3, -t * .12f); } m.shell(FLAME, true, c[0], c[1], c[2], ball * 1.05f, t * .08f, alpha(PALE, .8f * full), RIM); m.light(c[0], c[1], c[2], 1.1f * ball + .5f * hold, WHITE, full); }
        AvatarMagic.gather(m, t * 1.7f, c[0], c[1], c[2], 4.5f, hold * (1 - after), 16, GOLD);
        if (out > 0) {
            for (int i = 0; i < 5; i++) { float o = clamp(out * 1.25f - i * .06f); if (o > 0 && o < 1) m.wave(0, .06f + .05f * i, 0, 0, 1, 0, 9 - i * .8f, o, COL[i]); }
            AvatarMagic.burst(m, t, c[0], c[1], c[2], 5.2f, out, WHITE, GOLD); AvatarMagic.pillar(m, t, 0, 0, 1.15f * (1 - .5f * out), 13, clamp((t - 78) / 3) * (1 - smooth((t - 92) / 14)), SOUL);
        }
        for (int i = 0; i < 5; i++) {                                                   // what stays: five lights that circle behind your shoulders
            float g = TAU * i / 5 + t * .06f, on = smooth((t - 86) / 8), x = sin(g) * 1.15f, y = up + 1.35f + .25f * sin(g * 2), z = cos(g) * 1.15f; if (on <= 0) continue; m.light(x, y, z, .34f, COL[i], on); m.sprite(SPARK, true, x, y, z, .26f, t * .05f, alpha(WHITE, on));
            for (int q = 0; q <= 10; q++) { float G = g - q * .11f; m.point(sin(G) * 1.15f, up + 1.35f + .25f * sin(G * 2), cos(G) * 1.15f, .09f * (1 - q / 11f), alpha(COL[i], on * (1 - q / 11f))); } m.ribbon(RIBBON, true, 1, 0);
        }
        AvatarMagic.aura(m, t, 0, up, 0, .72f, 2.9f, after, GOLD); AvatarMagic.eyes(m, you.eye(-1), you.eye(1), after, clamp((t - 79) / 3) * (1 - smooth((t - 84) / 10)), GOLD);
    }

    /** The web of selves spreads over the ground, threads go up into the sky, and out of them a giant is woven behind you, every avatar you have ever been round it. It bends down, folds itself into you, and the crown closes over your head. */
    static void god(MagicMesh m, float t) {
        float up = 1.6f * smooth((t - 20) / 50) - .9f * smooth((t - 146) / 16), build = smooth((t - 34) / 46), bend = smooth((t - 92) / 16), fold = smooth((t - 104) / 14), after = smooth((t - 119) / 6), wide = smooth((t - 60) / 16) * (1 - fold) + after;
        Body you = new Body("you").at(0, up, 0, 0).idle(t).head(.4f * smooth((t - 6) / 10) * (1 - smooth((t - 52) / 14)) - .35f * smooth((t - 60) / 14) * (1 - after), 0); you.set(ARM_R, .25f * wide, 0, .08f + .85f * wide).set(ARM_L, .25f * wide, 0, .08f + .85f * wide).set(LEG_R, .12f * smooth((t - 20) / 20), 0, .04f).set(LEG_L, -.1f * smooth((t - 20) / 20), 0, .04f); you.solid(); float[] c = you.heart();
        m.sigil(AvatarMagic.SELVES, 0, .05f, 0, 0, 1, 0, mix(3, 6.5f, smooth(t / 40)), t * .010f, .07f, clamp(t / 34), clamp((t - 128) / 26), GOLD, SOUL);
        float s = mix(4.6f, 1.02f, fold), gy = mix(-.2f, up, fold), gz = mix(-3.6f, 0, fold); Body giant = new Body("you").at(0, gy, gz, 0); giant.scale = s; giant.lean = .22f * bend * (1 - fold); giant.head(.55f * bend - .15f * build * (1 - bend), 0).set(ARM_R, .35f * build + .75f * bend, 0, .10f + .75f * build - .45f * bend).set(ARM_L, .35f * build + .75f * bend, 0, .10f + .75f * build - .45f * bend);
        float line = 2.2f * build, on = 1 - after;
        if (build > 0 && on > 0) { giant.ghost(alpha(0xFFFFD890, .62f * on), -1, line); giant.woven(alpha(GOLD, .75f * on), -1, line, t * .008f); giant.woven(alpha(PALE, .9f * on), line, line + .16f, t * .02f);
            if (build < .995f) AvatarMagic.loomRing(m, t * .5f, 0, gy + line * s, gz, 2.3f, clamp(build * 6), GOLD); AvatarMagic.eyes(m, giant.eye(-1), giant.eye(1), smooth((t - 82) / 5) * on, clamp((t - 83) / 4) * (1 - smooth((t - 90) / 10)), SOUL); float[] e1 = giant.eye(-1), e2 = giant.eye(1); float look = smooth((t - 82) / 5) * (1 - fold); m.light(e1[0], e1[1], e1[2], .9f, SOUL, look); m.light(e2[0], e2[1], e2[2], .9f, SOUL, look); }
        for (int i = 0; i < 12; i++) {                                                  // threads from the web to the sky, that the giant is made of
            float g = TAU * i / 12 + t * .010f, r = mix(5.9f, 3.0f, build), x = sin(g) * r, z = cos(g) * r, hi = 12.5f; AvatarMagic.thread(m, t * .6f, 80 + i, x, .07f, z, x * .75f, hi, gz + z * .75f, 0, .075f, clamp((t - 18 - i * 1.4f) / 16), clamp((t - 98 - i * .6f) / 12), i % 3 == 0 ? SOUL : i % 3 == 1 ? GOLD : PALE);
        }
        for (int k = 0; k < 2; k++) { float[] h = giant.hand(k == 0 ? ARM_R : ARM_L); if (build > .6f && fold < 1) { AvatarMagic.thread(m, t, 100 + k, h[0], h[1], h[2], c[0], c[1], c[2], .5f, .06f, clamp((t - 70) / 12), clamp((t - 106) / 9), SOUL); m.light(h[0], h[1], h[2], 1.2f, GOLD, clamp(build * 3 - 1.8f) * (1 - fold)); } }
        for (int i = 0; i < 5; i++) {                                                   // the others you are, as lights of their own shape in a wide ring
            float show = span(t, 58 + i * 4, 68 + i * 4, 104, 114), pull = smooth((t - 100) / 14), g = new float[]{-1.35f, -.88f, 0, .88f, 1.35f}[i], r = mix(6.8f, .3f, pull); if (show <= .02f) continue;
            Body o = new Body(SELVES[i]).at(sin(g) * r, mix(i == 2 ? 9.7f : i % 4 == 0 ? 2.4f : 5.2f, up, pull) + .15f * sin(t * .1f + i), mix(-1.6f, 0, pull) - (1 - pull) * cos(g) * 1.4f, 0); o.scale = mix(1.35f, .9f, pull); o.idle(t + i * 7).set(ARM_R, .3f, 0, .35f).set(ARM_L, .3f, 0, .35f); o.ghost(alpha(blend(COL[i], WHITE, .55f), .75f * show), -1, 9); o.woven(alpha(COL[i], .55f * show), -1, 9, t * .02f); float[] h = o.heart(); m.halo(h[0], h[1], h[2], .5f, 1.6f, alpha(COL[i], .4f * show)); AvatarMagic.thread(m, t, 120 + i, h[0], h[1], h[2], c[0], c[1], c[2], .6f, .05f, clamp((t - 72 - i * 3) / 12), clamp((t - 104) / 10), COL[i]);
        }
        AvatarMagic.gather(m, t, c[0], c[1], c[2], 5.5f, smooth((t - 98) / 8) * (1 - after), 16, GOLD); m.light(c[0], c[1], c[2], 1.5f * fold + .3f, GOLD, smooth((t - 60) / 20) * (1 - after));
        float out = clamp((t - 119) / 32); AvatarMagic.burst(m, t, c[0], c[1], c[2], 7, out, GOLD, SOUL); for (int i = 0; i < 5; i++) { float o = clamp(out * 1.3f - .08f * i); if (o > 0 && o < 1) m.wave(0, .1f + .05f * i, 0, 0, 1, 0, 11 - i, o, COL[i]); }
        AvatarMagic.pillar(m, t, 0, 0, 1.5f * (1 - .4f * out), 18, clamp((t - 119) / 3) * (1 - smooth((t - 136) / 16)), GOLD);
        float crown = smooth((t - 128) / 14); if (crown > .01f) {                        // the crown: a woven ring over the head with twelve points of light, the web behind the shoulders
            float hy = up + 2.35f, r = .62f; for (int k = 0; k < 3; k++) { for (int q = 0; q <= 36; q++) { float f = q / 36f, g = TAU * f * Math.min(1, crown * 1.1f) + t * .03f, w = .05f * sin(g * 8 + k * TAU / 3); m.point(sin(g) * (r + w), hy + .05f * cos(g * 8 + k * TAU / 3), cos(g) * (r + w), .04f, alpha(k == 0 ? WHITE : k == 1 ? GOLD : SOUL, crown)); } m.ribbon(RIBBON, true, 6, t * .05f); }
            for (int i = 0; i < 12; i++) { float g = TAU * i / 12 + t * .03f, tall = (i % 3 == 0 ? .52f : .26f) * smooth((t - 132 - i) / 8); if (tall > .01f) { for (int q = 0; q <= 6; q++) { float k = q / 6f, R = r + tall * (.38f * k * k); m.point(sin(g + .10f * sin(k * PI)) * R, hy + tall * k, cos(g + .10f * sin(k * PI)) * R, .055f * (1 - k * .9f), alpha(blend(GOLD, WHITE, k * .7f), crown)); } m.ribbon(FLAME, true, .8f, -t * .03f);  m.sprite(SPARK, true, sin(g) * (r + tall * .38f), hy + tall, cos(g) * (r + tall * .38f), i % 3 == 0 ? .16f : .09f, 0, alpha(i % 3 == 0 ? COL[i / 3] : WHITE, crown)); } }
            m.sigil(AvatarMagic.SELVES, 0, up + 1.5f, -.85f, 0, 0, 1, 1.7f, t * .02f, -.12f, clamp((t - 128) / 18), 0, GOLD, SOUL);
        }
        AvatarMagic.aura(m, t, 0, up, 0, .78f, 3.1f, after, GOLD); AvatarMagic.eyes(m, you.eye(-1), you.eye(1), after, clamp((t - 121) / 3) * (1 - smooth((t - 126) / 10)), GOLD);
    }
}
