package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.*;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.Set;

/**
 * Why (6.4.0, the Naruto line): the looks of three Naruto effects, drawn with the Ki textures that {@link KiLayer} already owns (no new texture file, nothing of the Time Magic look touched):
 * <ul>
 * <li>{@code NARUTO_CHIDORI}: a hand full of crackling blue-white lightning. from = the hand (follows), to = the aim (to == from: only the hand; otherwise a jagged bolt lance to the aim and a flash there), power = size.</li>
 * <li>{@code NARUTO_RIPPLE}: space rippling and being pulled shut, for stepping into the Kamui dimension (and out): rings of distortion expanding from a black core, a spiral of streaks curling inward, a violet rim.
 *     from = the centre, power = radius in blocks, duration = ticks.</li>
 * <li>{@code NARUTO_CLONE}: the puff of smoke of a Shadow Clone appearing or vanishing. from = the centre, power = size.</li>
 * </ul>
 * Worst-case draw per instance: Chidori 7 arcs of 4 beam parts + 5 billboards (about 40 quads), Ripple 4 rings of 24 segments + 12 streaks + 4 billboards (about 120 quads, 60 at low detail), Clone 8 puffs. Looks only: no damage, no server cost.
 * {@code saiyan.classicVfx = true} (the Ki look switch) draws nothing for them.
 */
public final class NarutoLayer extends AbstractVfxLayer {
    @Override
    public Set<VfxShape> shapes() { return EnumSet.of(VfxShape.NARUTO_CHIDORI, VfxShape.NARUTO_RIPPLE, VfxShape.NARUTO_CLONE); }

    @Override
    public int defaultDuration(VfxShape shape) { return shape == VfxShape.NARUTO_RIPPLE ? 36 : shape == VfxShape.NARUTO_CLONE ? 16 : 40; }

    @Override
    public int defaultColor(VfxShape shape) { return shape == VfxShape.NARUTO_RIPPLE ? 0xFF8A3CFF : shape == VfxShape.NARUTO_CLONE ? 0xFFE8E8F0 : 0xFF9FD8FF; }

    private static int al(int argb, float a) { return VfxVertexBuffer.withAlpha(argb, Mth.clamp(a, 0, 1)); }

    private static int hot(int argb, float t) { return VfxVertexBuffer.whiten(argb, t); }

    /** A repeatable number in [-1, 1) from two ints (no allocation, no Random). */
    private static float h(int a, int b) {
        int x = a * 374761393 + b * 668265263; x = (x ^ (x >>> 13)) * 1274126177; x ^= x >>> 16;
        return (x & 0xFFFF) / 32768f - 1f;
    }

    @Override
    public void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        if (KiVfx.classic()) return;
        float age = inst.ageTicks(ctx.partialTick);
        float life = Math.max(1, inst.duration);
        float fade = Mth.clamp((life - age) / Math.max(4f, life * 0.35f), 0, 1);
        if (fade <= 0.01f) return;
        switch (inst.shape) {
            case NARUTO_CHIDORI -> chidori(inst, ctx, buf, age, fade);
            case NARUTO_RIPPLE -> ripple(inst, ctx, buf, age, life, fade);
            default -> clone(inst, ctx, buf, age, life, fade);
        }
    }

    /** One jagged bolt: {@code n} segments from {@code from} along {@code dir}, each bent a little; a thick blue glow ribbon under a thin white core; a fork leaves at the third point (depth 1 only). */
    private static void bolt(VfxRenderContext ctx, VfxVertexBuffer buf, Vector3f from, Vector3f dir, float len, int n, int seed, int col, int white, float fade, int depth) {
        Vector3f at = new Vector3f(from), fork = null, forkDir = null;
        float step = len / n;
        for (int j = 0; j < n; j++) {
            Vector3f next = new Vector3f(at).add(new Vector3f(dir).mul(step))
                    .add(h(seed, j * 3 + 1) * 0.45f * step, h(seed, j * 3 + 2) * 0.45f * step, h(seed, j * 3 + 3) * 0.45f * step);
            float t = (float) j / n, wg = (0.22f - 0.12f * t) * (depth == 1 ? 1f : 0.6f), wc = wg * 0.35f;
            buf.beam(ctx, KiLayer.BEAM, VfxBlend.ADD, at, next, wg, wg * 0.8f, 1, 0, al(col, 0.75f * fade * (1f - 0.4f * t)), al(col, 0.6f * fade * (1f - 0.4f * t)));
            buf.beam(ctx, KiLayer.BEAM, VfxBlend.ADD, at, next, wc, wc * 0.8f, 1, 0, al(white, 0.95f * fade), al(white, 0.85f * fade));
            if (j == 1) { fork = new Vector3f(next); forkDir = new Vector3f(dir).add(h(seed, 99) * 0.9f, h(seed, 98) * 0.9f, h(seed, 97) * 0.9f).normalize(); }
            at = next;
        }
        buf.billboard(ctx, KiLayer.SPARK, VfxBlend.ADD, at, 0.2f, 0, al(white, 0.8f * fade));
        if (depth == 1 && fork != null) bolt(ctx, buf, fork, forkDir, Math.min(len * 0.55f, 1.8f), 2, seed + 1013, col, white, fade, 0);
    }

    private void chidori(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf, float age, float fade) {
        float s = Mth.clamp(inst.power, 0.5f, 3f);
        Vector3f hand = ctx.rel(inst.from(ctx));
        int col = inst.color, white = hot(col, 0.85f);
        int flick = (int) (age * 0.5f);                                           // the arcs jump every second tick
        float pulse = 0.85f + 0.15f * VfxAnim.pulse(age, 4f);
        buf.billboard(ctx, KiLayer.HALO, VfxBlend.ADD, hand, 1.6f * s * pulse, 0, al(col, 0.55f * fade));
        buf.billboard(ctx, KiLayer.CORE, VfxBlend.ADD, hand, 0.55f * s * pulse, 0, al(white, 0.95f * fade));
        boolean thrust = ctx.rel(inst.to(ctx)).distanceSquared(hand) > 0.25f;
        for (int k = 0, nb = thrust ? 2 : 5; k < nb; k++) {                         // forked bolts round the hand: a thick blue glow under a thin white core, each fork splitting once
            float ax = h(flick, k * 3 + 1), ay = h(flick, k * 3 + 2), az = h(flick, k * 3 + 3);
            Vector3f dir = new Vector3f(ax, ay, az);
            if (dir.lengthSquared() < 1e-4f) dir.set(0, 1, 0);
            dir.normalize();
            bolt(ctx, buf, hand, dir, s * (0.9f + 0.5f * Math.abs(h(flick, k + 60))), 4, flick * 31 + k * 7, col, white, fade, 1);
        }
        buf.billboard(ctx, KiLayer.FLASH, VfxBlend.ADD, hand, 1.1f * s * pulse, age * 0.3f, al(white, 0.55f * fade));
        Vector3f aim = ctx.rel(inst.to(ctx));
        if (aim.distanceSquared(hand) > 0.25f) {                                     // a thrust: the bolt lance to the aim
            Vector3f dirL = new Vector3f(aim).sub(hand);
            float lenL = dirL.length();
            dirL.div(lenL);
            bolt(ctx, buf, hand, dirL, lenL, 8, flick * 13 + 5, col, white, fade, 1);
            buf.billboard(ctx, KiLayer.FLASH, VfxBlend.ADD, aim, 2.2f * s, 0, al(white, 0.8f * fade));
            buf.ring(KiLayer.RING, VfxBlend.ADD, VfxPose.ground(new Vector3f(aim).add(0, 0.05f, 0)), 0.4f * s, 0.6f * s + age * 0.05f, ctx.seg(16, 8), 1, 0, al(col, 0.6f * fade));
        }
    }

    private void ripple(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf, float age, float life, float fade) {
        float R = Mth.clamp(inst.power, 0.8f, 6f);
        Vector3f c = ctx.rel(inst.from(ctx));
        Vector3f toCam = new Vector3f(c).negate();
        if (toCam.lengthSquared() < 1e-4f) toCam.set(0, 0, 1);
        toCam.normalize();
        VfxPose face = VfxPose.facing(c, toCam);
        float t = age / life;                                                         // 0..1
        int col = inst.color, dark = 0xFF05000C, rim = hot(col, 0.4f);
        float open = Mth.clamp(t * 3f, 0, 1) * (1f - Mth.clamp((t - 0.7f) / 0.3f, 0, 1));    // the hole opens fast, shuts at the end
        buf.billboard(ctx, KiLayer.HALO, VfxBlend.ALPHA, c, R * 1.5f * open, 0, al(dark, 0.9f * fade));          // the black core
        buf.billboard(ctx, KiLayer.CORE, VfxBlend.ADD, c, R * 0.35f * open, 0, al(hot(col, 0.9f), 0.8f * fade));
        for (int k = 0; k < 3; k++) {                                                 // rings of distortion expanding, each a little later
            float p = Mth.frac(t * 1.4f - k * 0.18f);
            float r = R * (0.25f + 1.6f * p), a = (1f - p) * fade * 0.8f;
            buf.ring(KiLayer.RING, VfxBlend.ADD, face, r, r + R * (0.10f + 0.10f * p), ctx.seg(14, 8), 3, age * 0.04f * (k % 2 == 0 ? 1 : -1), al(k == 0 ? rim : col, a));
        }
        for (int k = 0; k < 12; k++) {                                                // streaks of space curling into the centre
            float ph = Mth.frac(t * 2f + k / 12f), ang = k * 0.5236f + ph * 2.2f, rad = R * (1.7f - 1.5f * ph);
            Vector3f right = new Vector3f(toCam).cross(0, 1, 0);
            if (right.lengthSquared() < 1e-4f) right.set(1, 0, 0);
            right.normalize();
            Vector3f up = new Vector3f(right).cross(toCam).normalize();
            Vector3f p0 = new Vector3f(c).add(new Vector3f(right).mul(Mth.cos(ang) * rad)).add(new Vector3f(up).mul(Mth.sin(ang) * rad));
            float ang2 = ang - 0.35f, rad2 = rad + R * 0.12f;
            Vector3f p1 = new Vector3f(c).add(new Vector3f(right).mul(Mth.cos(ang2) * rad2)).add(new Vector3f(up).mul(Mth.sin(ang2) * rad2));
            buf.beam(ctx, KiLayer.STREAK, VfxBlend.ADD, p0, p1, R * 0.08f, 0f, 1, 0, al(hot(col, 0.5f), 0.7f * (1f - ph) * fade), al(col, 0f));
        }
    }

    private void clone(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf, float age, float life, float fade) {
        float s = Mth.clamp(inst.power, 0.5f, 3f);
        Vector3f c = ctx.rel(inst.from(ctx)).add(0, 0.9f * s, 0);
        float t = age / life;
        buf.billboard(ctx, KiLayer.FLASH, VfxBlend.ADD, c, 1.4f * s * (1f - t), 0, al(0xFFFFFFFF, 0.6f * fade * (1f - t)));
        for (int k = 0; k < 8; k++) {                                                  // puffs thrown outward and rising, then fading
            float ang = k * 0.785f + h(k, 7) * 0.3f, d = (0.2f + 0.9f * t) * s * (0.7f + 0.3f * Math.abs(h(k, 9)));
            Vector3f p = new Vector3f(c).add(Mth.cos(ang) * d, (h(k, 3) * 0.5f + 0.3f) * t * s, Mth.sin(ang) * d);
            buf.billboard(ctx, KiLayer.HALO, VfxBlend.ALPHA, p, (0.9f + 0.7f * t) * s, age * 0.05f * (k % 2 == 0 ? 1 : -1), al(inst.color, 0.75f * fade * (1f - t * 0.6f)));
        }
    }
}
