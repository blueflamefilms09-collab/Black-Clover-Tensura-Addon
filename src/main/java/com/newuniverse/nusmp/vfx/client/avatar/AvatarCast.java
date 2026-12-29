package com.newuniverse.nusmp.vfx.client.avatar;

import static com.newuniverse.nusmp.vfx.client.avatar.Actor.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Who does what in the seven effects of the avatar skill (20 film ticks = 1 second when it was filmed): the pose and the visible part of the real bodies ({@link #act}), and the bodies of light that are drawn besides them
 * ({@link #lights}). Pure: no game class, so it is tested without one. {@link AvatarScenes} draws the magic round them.
 */
public final class AvatarCast {
    public static final int CREATE = 0, POSSESS = 1, PROJECT = 2, SWAP = 3, LEGION = 4, CONVERGE = 5, GOD = 6;
    /** How a {@link Light} is drawn: as the real body, see-through in its own picture, made of threads, or every face for itself. */
    public static final int REAL = 0, GHOST = 1, WOVEN = 2, PLATES = 3;
    /** Whose body: the main one, that one in the skin it had before, or 0 to 4. */
    public static final int MAIN = -1, MAIN_BEFORE = -2;
    /** At most this many bodies of light at once. */
    public static final int LIGHTS = 14;
    static final float PI = 3.1416f, TAU = 6.2832f;
    private static final int SOUL = AvatarMagic.SOUL, GOLD = AvatarMagic.GOLD, WHITE = AvatarMagic.WHITE, PALE = AvatarMagic.PALE;
    private static final int[] COL = AvatarMagic.SELF;

    public static final class Light {
        public int who, kind, argb;
        public float lo, hi, slide;
        /** Its own place and pose. */
        public final Actor as = new Actor();
    }

    public final int kind;
    /** Between the two ends: along the ground, and how much higher the second is. */
    public final float z, rise;
    public final Actor main = new Actor();
    public final Actor[] other = {new Actor(), new Actor(), new Actor(), new Actor(), new Actor()};
    public int others;
    public final Light[] light = new Light[LIGHTS];
    public int count;

    public AvatarCast(int kind, float z, float rise) {
        this.kind = kind; this.z = z; this.rise = rise;
        for (int i = 0; i < LIGHTS; i++) light[i] = new Light();
        main.rest();
        for (Actor a : other) a.rest();
    }

    /** Fills the pose of one body (who: {@link #MAIN} or 0 to 4) for film time t; its place is the caller's. */
    public Actor act(int who, float t) {
        Actor a = (who < 0 ? main : other[who]).rest();
        switch (kind) {
            case CREATE -> {
                if (who < 0) {
                    float lift = smooth(t / 12) * (1 - smooth((t - 86) / 14)), work = 0.10f * sin(t * 0.45f);
                    a.hold = lift; a.set(ARM_R, 1.45f + work, 0.23f).set(ARM_L, 1.45f - work, 0.23f);
                } else {
                    float line = line(t), woven = clamp((t - 36) / 5), wake = smooth((t - 80) / 6), free = clamp((t - 86) / 18);
                    a.lift = 0.10f * woven * (1 - smooth((t - 92) / 8)); a.hold = 1 - free;
                    a.head(0.55f * (1 - wake)).arms(0.03f, 0.10f + 0.55f * wake);
                    if (line < 2.04f) a.hi = line <= 0.01f ? -9 : line;
                }
            }
            case POSSESS -> {
                if (who < 0) {
                    float slump = smooth((t - 22) / 14), away = smooth((t - 14) / 10), k = away * (1 - slump);
                    a.hold = smooth(t / 10) * (1 - smooth((t - 78) / 12));
                    a.dark = 1 - 0.45f * slump * a.hold; a.lean = 0.10f * slump * a.hold;
                    a.head(0.45f * slump - 0.25f * k).arms(0.5f * k + 0.12f * slump, 0.06f + 0.45f * k);
                } else {
                    float in = smooth((t - 45) / 8), arch = in * (1 - smooth((t - 52) / 5));
                    a.lift = 0.35f * smooth((t - 44) / 8) * (1 - smooth((t - 62) / 8)); a.lean = -0.16f * arch;
                    a.hold = smooth(t / 8) * (1 - smooth((t - 60) / 10));
                    a.head(0.38f * (1 - in) - 0.45f * arch).arms(-0.35f * arch, 0.06f + 1.1f * arch);
                }
            }
            case PROJECT -> {
                float up = smooth((t - 2) / 10), done = smooth((t - 48) / 6), line = 2.1f * smooth((t - 42) / 9);
                a.hold = up * (1 - smooth((t - 60) / 10)); a.lift = 0.32f * smooth((t - 6) / 14) * (1 - smooth((t - 56) / 7));
                a.head(0.35f * (1 - done)).arms(0.03f, 0.81f);
                if (line < 2.09f) a.hi = line <= 0.01f ? -9 : line;
            }
            case SWAP -> {
                float in = smooth((t - 52) / 7), line = 2.15f * smooth((t - 44) / 13);
                a.lift = 0.30f * smooth((t - 6) / 12) * (1 - smooth((t - 62) / 9)); a.hold = 1 - smooth((t - 60) / 10);
                a.head(0.42f * (1 - in)).arms(0.03f, 0.06f + 0.5f * (1 - in));
                if (line < 2.14f) a.hi = line <= 0.01f ? -9 : line;
            }
            case LEGION -> {
                float hit = smooth((t - 80) / 4) * (1 - smooth((t - 98) / 10));
                if (who < 0) {
                    float raise = smooth((t - 3) / 8) * (1 - smooth((t - 74) / 6));
                    a.hold = Math.max(raise, hit); a.set(ARM_R, 2.85f * raise + 1.45f * hit, 0.12f).head(-0.12f * raise);
                    a.limb[ARM_L][0] = 0.03f; a.limb[ARM_L][2] = 0.08f;
                } else {
                    float at = 12 + who * 7, step = smooth((t - at - 11) / 20), moving = clamp((t - at - 10) / 3) * (1 - clamp((t - at - 29) / 3)), s = sin(t * 0.62f) * 0.62f * moving;
                    a.back = 2.7f * (1 - step); a.hold = Math.max(moving, hit);
                    a.set(ARM_R, s + 1.3f * hit, 0.06f).set(ARM_L, -s, 0.06f).set(LEG_R, -s, 0.02f).set(LEG_L, s, 0.02f);
                    if (step <= 0.2f) a.hi = -9;
                }
            }
            case CONVERGE -> {
                if (who < 0) {
                    float hold = smooth((t - 66) / 9), after = smooth((t - 80) / 6), curl = hold * (1 - after), wide = smooth((t - 16) / 16) * (1 - hold) + after * (1 - smooth((t - 100) / 12));
                    a.lift = 1.15f * smooth((t - 14) / 40) * (1 - smooth((t - 100) / 12)); a.hold = smooth((t - 6) / 12) * (1 - smooth((t - 104) / 12));
                    a.arms(0.2f * wide + 1.1f * curl, 0.06f + 1.05f * wide).head(0.75f * curl - 0.3f * wide).set(LEG_R, 0.15f * wide + 0.5f * curl, 0.05f).set(LEG_L, -0.1f * wide + 0.3f * curl, 0.05f);
                } else {
                    float line = pour(who, t), home = 2.15f * smooth((t - 101 - who) / 13);                  // when all is done they stand there again
                    a.hold = smooth((t - 12 - who * 3) / 8) * (1 - smooth((t - 104 - who) / 10)); a.arms(1.4f, 0.1f);
                    if (t < 100) { if (line > 0.01f) a.lo = line; if (line >= 2.14f) a.hi = -9; } else if (home < 2.14f) a.hi = home <= 0.01f ? -9 : home;
                }
            }
            default -> {
                float after = smooth((t - 119) / 6), wide = smooth((t - 60) / 16) * (1 - smooth((t - 104) / 14)) + after;
                a.lift = 1.6f * smooth((t - 20) / 50) - 0.9f * smooth((t - 146) / 16) - 0.7f * smooth((t - 158) / 11); a.hold = smooth((t - 4) / 12) * (1 - smooth((t - 156) / 13));
                a.head(0.4f * smooth((t - 6) / 10) * (1 - smooth((t - 52) / 14)) - 0.35f * smooth((t - 60) / 14) * (1 - after)).arms(0.25f * wide, 0.08f + 0.85f * wide);
                float hang = smooth((t - 20) / 20); a.set(LEG_R, 0.12f * hang, 0.04f).set(LEG_L, -0.1f * hang, 0.04f);
            }
        }
        a.points();
        return a;
    }

    /** How high the new body is woven (create), and how much of a self has flowed away (converge). */
    static float line(float t) { return 2.05f * smooth((t - 38) / 38); }
    static float pour(int i, float t) { return 2.15f * smooth((t - 20 - i * 5) / 22); }

    private void add(int who, int kind, Actor as, int argb, float lo, float hi, float slide) {
        if (count == LIGHTS || kind != REAL && argb >>> 24 < 3 || hi <= lo || as.lo > 0 && as.lo >= 2.1f) return;
        Light l = light[count++];
        l.who = who; l.kind = kind; l.argb = argb; l.lo = lo; l.hi = hi; l.slide = slide;
        Actor to = l.as.at(as.x, as.y, as.z, as.yaw, as.scale);
        to.lift = as.lift; to.lean = as.lean; to.back = as.back; to.dark = as.dark; to.hold = as.hold;
        for (int i = 0; i < 6; i++) System.arraycopy(as.limb[i], 0, to.limb[i], 0, 3);
    }

    private final Actor soul = new Actor();

    /** A soul on its way in the swap: i 0 runs from the first end to the second. */
    Actor swapSoul(int i, float t) {
        float out = smooth((t - 14) / 10), go = smooth((t - 26) / 28), in = smooth((t - 52) / 7), hang = 0.30f * smooth((t - 6) / 12) * (1 - smooth((t - 62) / 9));
        float f = i == 0 ? go : 1 - go, g = go * TAU + i * PI, r = 0.85f * sin(go * PI), s = sin(go * PI);
        soul.rest().at(cos(g) * r, hang + rise * f + 0.55f * out * (1 - in) + 0.75f * s + sin(g) * r * 0.5f, z * f, i == 0 ? 0 : PI, 0.94f);
        soul.lean = s; soul.hold = 1;
        soul.head(-0.4f * s).arms(0.3f + 1.9f * s, 0.3f).set(LEG_R, -0.3f * s, 0.05f).set(LEG_L, 0.05f, 0.05f).points();
        return soul;
    }

    /** The soul that leaves the player's own body in the possession. */
    Actor possessSoul(float t) {
        float f = smooth((t - 26) / 20), away = smooth((t - 14) / 10), s = sin(f * PI);
        soul.rest().at(0, rise * f + 0.25f * away + 1.15f * s + 0.1f * f, 0.35f * away + (z - 0.35f) * f, 0, 0.94f);
        soul.lean = 1.15f * s; soul.hold = 1;
        soul.head(-0.5f * s).arms(0.3f + 2.3f * s, 0.25f).set(LEG_R, -0.25f * s, 0.05f).set(LEG_L, 0.1f * s, 0.05f).points();
        return soul;
    }

    /** The giant behind the one who becomes the God of Avatars. */
    Actor giant(float t) {
        float up = main.lift, build = smooth((t - 34) / 46), bend = smooth((t - 92) / 16), fold = smooth((t - 104) / 14), a = 0.10f + 0.75f * build - 0.45f * bend;
        soul.rest().at(0, mix(-0.2f, up, fold), mix(-3.6f, 0, fold), 0, mix(4.6f, 0.96f, fold));
        soul.lean = 0.22f * bend * (1 - fold); soul.hold = 1;
        soul.head(0.55f * bend - 0.15f * build * (1 - bend)).arms(0.35f * build + 0.75f * bend, a).points();
        return soul;
    }

    /** One of the selves round the giant; null while it does not show. */
    Actor self(int i, float t) {
        float show = span(t, 58 + i * 4, 68 + i * 4, 104, 114), pull = smooth((t - 100) / 14), g = i == 0 ? -1.35f : i == 1 ? -0.88f : i == 2 ? 0 : i == 3 ? 0.88f : 1.35f, r = mix(6.8f, 0.3f, pull);
        if (show <= 0.02f) return null;
        soul.rest().at(sin(g) * r, mix(i == 2 ? 9.7f : i % 4 == 0 ? 2.4f : 5.2f, main.lift, pull) + 0.15f * sin(t * 0.1f + i), mix(-1.6f, 0, pull) - (1 - pull) * cos(g) * 1.4f, 0, mix(1.35f, 0.9f, pull));
        soul.hold = 1; soul.arms(0.3f, 0.35f).points();
        return soul;
    }

    /** Every body of light of this moment. {@link #act} must have run for all bodies first. */
    public void lights(float t) {
        count = 0;
        switch (kind) {
            case CREATE -> {
                float line = line(t), woven = clamp((t - 36) / 5), out = 1 - smooth((t - 78) / 10);
                if (!other[0].there || woven <= 0 || t >= 90) return;
                add(0, WOVEN, other[0], alpha(SOUL, 0.95f * woven * out), line, line + 0.75f * woven, -t * 0.02f);
                add(0, WOVEN, other[0], alpha(SOUL, 0.6f * out), line - 0.45f, line, t * 0.02f);
            }
            case POSSESS -> {
                float in = smooth((t - 45) / 8), away = smooth((t - 14) / 10), on = away * (1 - smooth((t - 43) / 5));
                if (other[0].there && in > 0 && t < 66) add(0, WOVEN, other[0], alpha(SOUL, in * (1 - smooth((t - 54) / 11))), -1, 9, t * 0.05f);
                if (away <= 0 || t >= 48) return;
                Actor s = possessSoul(t);
                add(MAIN, GHOST, s, alpha(0xFF9FFCEF, 0.80f * on), -1, 9, 0);
                add(MAIN, WOVEN, s, alpha(SOUL, 0.35f * on), -1, 9, t * 0.04f);
            }
            case PROJECT -> {
                float line = 2.1f * smooth((t - 42) / 9);
                if (!main.there) return;
                if (line < 2.09f) add(MAIN_BEFORE, REAL, main, -1, line <= 0.01f ? -9 : line, 99, 0);
                if (t <= 8 || t >= 58) return;
                add(MAIN, PLATES, main, 0xFFFFE2A8, -9, 99, t);
                add(MAIN, WOVEN, main, alpha(GOLD, 0.55f * smooth((t - 26) / 14) * (1 - smooth((t - 50) / 7))), line, 9, -t * 0.03f);
            }
            case SWAP -> {
                float out = smooth((t - 14) / 10), in = smooth((t - 52) / 7), gone = 2.15f * smooth((t - 14) / 16), line = 2.15f * smooth((t - 44) / 13), on = out * (1 - smooth((t - 54) / 5));
                for (int i = 0; i < 2; i++) {                                                   // i 0: the first end. The one who stands there now was at the other end before
                    Actor here = i == 0 ? other[0] : main, was = i == 0 ? main : other[0];
                    int mine = i == 0 ? SOUL : COL[1], comes = i == 0 ? COL[1] : SOUL;
                    if (was.there && gone < 2.14f) {
                        soul.rest().at(0, i * rise, i * z, i == 0 ? 0 : PI, was.scale).lift = main.lift; soul.hold = 1; soul.head(0.42f * out).arms(0.03f, 0.06f + 0.5f * out);
                        add(i == 0 ? MAIN : 0, REAL, soul, -1, gone <= 0.01f ? -9 : gone, 99, 0);
                        add(i == 0 ? MAIN : 0, WOVEN, soul, alpha(mine, 0.9f * smooth((t - 6) / 8)), gone, gone + 0.6f, t * 0.04f);
                    }
                    if (here.there && line > 0 && t < 74) add(i == 0 ? 0 : MAIN, WOVEN, here, alpha(comes, 0.95f * (1 - smooth((t - 60) / 14))), line - 0.7f, line < 2.14f ? line + 0.4f : 9, -t * 0.04f);
                }
                if (out > 0 && in < 1) for (int i = 0; i < 2; i++) {
                    if (!(i == 0 ? main : other[0]).there) continue;
                    Actor s = swapSoul(i, t); int c = i == 0 ? SOUL : COL[1];
                    add(i == 0 ? MAIN : 0, GHOST, s, alpha(blend(c, WHITE, 0.5f), 0.75f * on), -1, 9, 0);
                    add(i == 0 ? MAIN : 0, WOVEN, s, alpha(c, 0.4f * on), -1, 9, t * 0.04f);
                }
            }
            case LEGION -> {
                for (int i = 0; i < others; i++) {
                    float at = 12 + i * 7, step = smooth((t - at - 11) / 20), shine = clamp(step * 4 - 0.8f) * (1 - smooth((t - at - 26) / 12));
                    if (other[i].there && step > 0.2f) add(i, WOVEN, other[i], alpha(COL[i], shine), -1, 9, t * 0.03f);
                }
            }
            case CONVERGE -> {
                for (int i = 0; i < others; i++) {
                    if (!other[i].there) continue;
                    float line = pour(i, t), left = 1 - smooth((t - 42 - i * 5) / 6), home = 2.15f * smooth((t - 101 - i) / 13); int k = COL[i];
                    if (t < 100 && left > 0) add(i, WOVEN, other[i], alpha(k, 0.8f * smooth((t - 12 - i * 3) / 8) * left), line - 0.8f, line + 0.5f, t * 0.04f);
                    else if (home > 0.01f && home < 2.14f) add(i, WOVEN, other[i], alpha(k, 0.9f), home - 0.5f, home + 0.4f, -t * 0.03f);
                }
            }
            default -> {
                float build = smooth((t - 34) / 46), on = 1 - smooth((t - 119) / 6), line = 2.2f * build;
                if (main.there && build > 0 && on > 0) {
                    Actor g = giant(t);
                    add(MAIN, GHOST, g, alpha(0xFFFFD890, 0.62f * on), -1, line, 0);
                    add(MAIN, WOVEN, g, alpha(GOLD, 0.75f * on), -1, line + 0.16f, t * 0.008f);
                }
                for (int i = 0; i < others; i++) {
                    Actor s = self(i, t); if (s == null) continue;
                    float show = span(t, 58 + i * 4, 68 + i * 4, 104, 114);
                    add(i, GHOST, s, alpha(blend(COL[i], WHITE, 0.55f), 0.75f * show), -1, 9, 0);
                    add(i, WOVEN, s, alpha(COL[i], 0.55f * show), -1, 9, t * 0.02f);
                }
            }
        }
    }

    /** {@link #PLATES}: face n at height h (0-2) at film time t: how far out it still is (0 = in place), and how bright. */
    public static float plateAway(int n, float h, float t) { return 1.5f * (1 - ease(plate(n, h, t))); }
    public static float plateLight(int n, float h, float t) {
        float k = plate(n, h, t), at = 14 + h * 11 + 6 * rnd(n, 7);
        return Math.min(1, clamp((t - at + 1) / 4) * (0.95f - 0.35f * k + 0.8f * clamp(1 - Math.abs(t - at - 11) / 3)) * (1 - smooth((t - 48) / 9)));
    }
    private static float plate(int n, float h, float t) { return clamp((t - 14 - h * 11 - 6 * rnd(n, 7)) / 11); }
}
