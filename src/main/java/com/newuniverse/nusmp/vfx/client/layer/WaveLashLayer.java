package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.Set;

/**
 * Why (Wavecaller Adept, docs/gacha/follower_skills_spec.md): the look of Wave Lash, built from the Iron's-Spells-style recipe written down in docs/research/irons/spells.md and drawn only with
 * OUR textures (wave_lash_ribbon / wave_lash_ring / wave_lash_drop, tools/vfx/gen_wave_lash_textures.py): a textured ribbon that whips out from the hand to the impact along a travelling wave (a wide
 * soft pass under a thin white core), a flat expanding foam ring on the ground where it lands plus a second fainter one, flung droplets falling under gravity, and a soft flash at the hand and at the impact.
 * {@code WAVE_LASH}: from = the hand, to = the impact, power = width scale, duration = ticks (default 14).
 * Worst-case draw per instance (counted from the code): ribbon 8 segments x 2 passes = 16 quads, rings 2 x 20 segments = 40 quads (16 at low detail), 10 droplets, 3 flashes = about 69 quads = 276 vertices,
 * under the 400-vertex activation cap; the buffer's own budget cuts anything above. Looks only: no damage, no server cost beyond the one budgeted packet.
 */
public final class WaveLashLayer extends AbstractVfxLayer {
    private static final ResourceLocation RIBBON = VfxTextures.byName("wave_lash_ribbon");
    private static final ResourceLocation RING = VfxTextures.byName("wave_lash_ring");
    private static final ResourceLocation DROP = VfxTextures.byName("wave_lash_drop");

    @Override
    public Set<VfxShape> shapes() { return EnumSet.of(VfxShape.WAVE_LASH, VfxShape.WAVE_BARRIER, VfxShape.WAVE_DASH, VfxShape.WAVE_MAELSTROM, VfxShape.WAVE_TSUNAMI, VfxShape.WAVE_PEARL, VfxShape.WAVE_WARD, VfxShape.WAVE_AURA); }

    @Override
    public int defaultDuration(VfxShape shape) {
        return switch (shape) { case WAVE_BARRIER -> 40; case WAVE_MAELSTROM -> 40; case WAVE_TSUNAMI -> 24; case WAVE_WARD -> 200; case WAVE_AURA -> 30; case WAVE_PEARL -> 10; default -> 14; };
    }

    @Override
    public int defaultColor(VfxShape shape) { return 0xFF4FC3E8; }

    private static int al(int argb, float a) { return VfxVertexBuffer.withAlpha(argb, Mth.clamp(a, 0, 1)); }

    /** A repeatable number in [-1, 1) from two ints (no allocation, no Random). */
    private static float h(int a, int b) {
        int x = a * 374761393 + b * 668265263; x = (x ^ (x >>> 13)) * 1274126177; x ^= x >>> 16;
        return (x & 0xFFFF) / 32768f - 1f;
    }

    @Override
    public void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        switch (inst.shape) {
            case WAVE_BARRIER -> barrier(inst, ctx, buf);
            case WAVE_DASH -> dash(inst, ctx, buf);
            case WAVE_MAELSTROM -> maelstrom(inst, ctx, buf);
            case WAVE_TSUNAMI -> tsunami(inst, ctx, buf);
            case WAVE_PEARL -> pearl(inst, ctx, buf);
            case WAVE_WARD -> ward(inst, ctx, buf);
            case WAVE_AURA -> aura(inst, ctx, buf);
            default -> lash(inst, ctx, buf);
        }
    }

    private void lash(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        float age = inst.ageTicks(ctx.partialTick);
        float life = Math.max(1, inst.duration);
        float t = age / life;                                                   // 0..1
        float fade = Mth.clamp((life - age) / Math.max(3f, life * 0.4f), 0, 1);
        if (fade <= 0.01f) return;
        float s = Mth.clamp(inst.power, 0.5f, 3f);
        int col = inst.color, white = VfxVertexBuffer.whiten(col, 0.85f);

        Vector3f hand = ctx.rel(inst.from(ctx)), tip = ctx.rel(inst.to(ctx));
        Vector3f dir = new Vector3f(tip).sub(hand);
        float len = dir.length();
        if (len < 0.2f) return;
        dir.div(len);
        Vector3f toCam = new Vector3f(hand).add(tip).mul(0.5f).negate();
        if (toCam.lengthSquared() < 1e-4f) toCam.set(0, 0, 1);
        toCam.normalize();
        Vector3f side = new Vector3f(dir).cross(toCam);
        if (side.lengthSquared() < 1e-4f) side.set(1, 0, 0);
        side.normalize();

        // the whip: leaves the hand in the first 35% of its life and reaches the impact, then thins out
        float reach = Mth.clamp(t / 0.35f, 0f, 1f);
        float ease = 1f - (1f - reach) * (1f - reach);
        int n = ctx.seg(8, 3);
        Vector3f prev = new Vector3f(hand);
        for (int i = 1; i <= n; i++) {
            float u = (float) i / n;
            if (u > ease) break;
            float arc = Mth.sin(u * Mth.PI);                                    // the lash bows out in the middle...
            float wob = Mth.sin(u * 9f - age * 1.1f) * (1f - t) * 0.35f * s;    // ...and a wave runs along it
            Vector3f at = new Vector3f(hand).add(new Vector3f(dir).mul(len * u)).add(new Vector3f(side).mul(wob + arc * 0.6f * (1f - reach * 0.7f)));
            float w = (0.55f - 0.3f * u) * s * (1f - t * 0.5f);
            buf.beam(ctx, RIBBON, VfxBlend.ADD, prev, at, w * 1.6f, w * 1.3f, 1, -age * 0.07f + i * 0.31f, al(col, 0.7f * fade), al(col, 0.55f * fade));
            buf.beam(ctx, RIBBON, VfxBlend.ADD, prev, at, w * 0.55f, w * 0.45f, 1, -age * 0.12f + i * 0.17f, al(white, 0.95f * fade), al(white, 0.8f * fade));
            prev = at;
        }
        buf.billboard(ctx, RING, VfxBlend.ADD, hand, 0.9f * s * (1f - t), 0, al(white, 0.5f * fade));   // a flash where the lash leaves the hand

        if (reach < 0.9f) return;                                              // the impact only shows once the whip has landed
        float it = Mth.clamp((t - 0.3f) / 0.7f, 0f, 1f);                        // 0..1 over the impact
        Vector3f gp = new Vector3f(tip).add(0, 0.06f, 0);
        VfxPose ground = VfxPose.ground(gp);
        for (int k = 0; k < 2; k++) {                                          // two foam rings, the second later and fainter
            float p = Mth.clamp(it * 1.3f - k * 0.25f, 0f, 1f);
            if (p <= 0f) continue;
            float r = (0.5f + 2.2f * p) * s;
            buf.ring(RING, VfxBlend.ADD, ground, r, r + (0.45f - 0.2f * p) * s, ctx.seg(20, 8), 1, age * 0.02f * (k == 0 ? 1 : -1), al(k == 0 ? white : col, (1f - p) * fade * (k == 0 ? 0.9f : 0.6f)));
        }
        buf.billboard(ctx, RING, VfxBlend.ADD, new Vector3f(tip).add(0, 0.3f, 0), 1.6f * s * (1f - it), 0, al(white, 0.55f * fade));   // the splash flash at the impact
        int drops = ctx.seg(10, 4);
        for (int k = 0; k < drops; k++) {                                      // droplets thrown up and out, then falling
            float ang = k * 2.4f + h(k, 5) * 0.6f, out = (0.5f + 1.4f * Math.abs(h(k, 3))) * s;
            float tt = it * 1.1f;
            Vector3f p = new Vector3f(tip).add(Mth.cos(ang) * out * tt, 0.4f + (2.2f * tt - 4.2f * tt * tt) * (0.6f + 0.4f * Math.abs(h(k, 9))) * s, Mth.sin(ang) * out * tt);
            buf.billboard(ctx, DROP, VfxBlend.ADD, p, 0.22f * s * (1f - it * 0.5f), ang, al(white, 0.85f * fade));
        }
    }

    // ---------------------------------------------------------------- the rest of the Adept set (6.15.0)
    /** Common timing: returns age, or -1 when the effect is over. fade is written to f[0]. */
    private static float[] timing(VfxInstance inst, VfxRenderContext ctx) {
        float age = inst.ageTicks(ctx.partialTick), life = Math.max(1, inst.duration);
        float fade = Mth.clamp((life - age) / Math.max(3f, life * 0.3f), 0, 1);
        return new float[]{age, life, fade};
    }

    /** Tidal Barrier: three foam rings stacked round the caster, turning, plus a soft dome flash (about 60 quads). */
    private void barrier(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        float[] tm = timing(inst, ctx);
        if (tm[2] <= 0.01f) return;
        float R = Mth.clamp(inst.power, 1f, 5f), t = tm[0] / tm[1];
        Vector3f c = ctx.rel(inst.from(ctx));
        int col = inst.color, white = VfxVertexBuffer.whiten(col, 0.8f);
        float grow = Mth.clamp(t * 4f, 0f, 1f);
        for (int k = 0; k < 3; k++) {
            float y = 0.15f + k * 0.85f, r = R * grow * (1f - 0.18f * Math.abs(k - 1));
            buf.ring(RING, VfxBlend.ADD, VfxPose.ground(new Vector3f(c).add(0, y, 0)), r, r + 0.35f, ctx.seg(20, 8), 2, tm[0] * 0.05f * (k % 2 == 0 ? 1 : -1), al(k == 1 ? white : col, 0.8f * tm[2]));
        }
        buf.billboard(ctx, RING, VfxBlend.ADD, new Vector3f(c).add(0, 1f, 0), R * 1.4f * grow, 0, al(col, 0.18f * tm[2]));
    }

    /** Riptide Dash: a fast ribbon along the path with a foam ring at each end (about 48 quads). */
    private void dash(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        float[] tm = timing(inst, ctx);
        if (tm[2] <= 0.01f) return;
        Vector3f a = ctx.rel(inst.from(ctx)), b = ctx.rel(inst.to(ctx));
        Vector3f dir = new Vector3f(b).sub(a);
        float len = dir.length();
        if (len < 0.3f) return;
        dir.div(len);
        Vector3f toCam = new Vector3f(a).add(b).mul(0.5f).negate();
        if (toCam.lengthSquared() < 1e-4f) toCam.set(0, 0, 1);
        Vector3f side = new Vector3f(dir).cross(toCam.normalize());
        if (side.lengthSquared() < 1e-4f) side.set(1, 0, 0);
        side.normalize();
        int col = inst.color, white = VfxVertexBuffer.whiten(col, 0.85f), n = ctx.seg(8, 3);
        Vector3f prev = new Vector3f(a);
        for (int i = 1; i <= n; i++) {
            float u = (float) i / n;
            Vector3f at = new Vector3f(a).add(new Vector3f(dir).mul(len * u)).add(new Vector3f(side).mul(Mth.sin(u * 7f - tm[0]) * 0.3f * (1f - tm[0] / tm[1])));
            float w = 0.7f * (1f - u * 0.6f);
            buf.beam(ctx, RIBBON, VfxBlend.ADD, prev, at, w * 1.5f, w * 1.3f, 1, -tm[0] * 0.1f + i * 0.3f, al(col, 0.65f * tm[2]), al(col, 0.45f * tm[2]));
            buf.beam(ctx, RIBBON, VfxBlend.ADD, prev, at, w * 0.5f, w * 0.4f, 1, -tm[0] * 0.15f + i * 0.2f, al(white, 0.9f * tm[2]), al(white, 0.7f * tm[2]));
            prev = at;
        }
        float p = Mth.clamp(tm[0] / tm[1] * 1.4f, 0f, 1f);
        for (Vector3f e : new Vector3f[]{a, b}) buf.ring(RING, VfxBlend.ADD, VfxPose.ground(new Vector3f(e).add(0, -0.9f, 0)), 0.4f + 1.4f * p, 0.8f + 1.4f * p, ctx.seg(16, 8), 1, 0, al(white, (1f - p) * tm[2]));
    }

    /** Maelstrom: three spiral arms drawn into a dark centre with two foam rings on the water (about 70 quads). */
    private void maelstrom(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        float[] tm = timing(inst, ctx);
        if (tm[2] <= 0.01f) return;
        float R = Mth.clamp(inst.power, 1.5f, 7f), t = tm[0] / tm[1];
        Vector3f c = ctx.rel(inst.from(ctx)).add(0, 0.08f, 0);
        int col = inst.color, white = VfxVertexBuffer.whiten(col, 0.8f);
        float open = Mth.clamp(t * 4f, 0f, 1f);
        VfxPose ground = VfxPose.ground(c);
        for (int k = 0; k < 2; k++) {
            float r = R * open * (1f - 0.35f * k);
            buf.ring(RING, VfxBlend.ADD, ground, r * 0.8f, r, ctx.seg(20, 8), 2, tm[0] * 0.06f * (k == 0 ? 1 : -1), al(k == 0 ? white : col, 0.85f * tm[2]));
        }
        int n = ctx.seg(8, 4);
        for (int arm = 0; arm < 3; arm++) {
            Vector3f prev = null;
            for (int i = 0; i <= n; i++) {
                float u = (float) i / n, ang = arm * 2.0944f + u * 5f - tm[0] * 0.35f, rad = R * open * (1f - u * 0.85f);
                Vector3f at = new Vector3f(c).add(Mth.cos(ang) * rad, 0.04f + 0.5f * u, Mth.sin(ang) * rad);
                if (prev != null) buf.beam(ctx, RIBBON, VfxBlend.ADD, prev, at, 0.5f * (1f - u * 0.5f), 0.45f * (1f - u * 0.5f), 1, -tm[0] * 0.1f + i * 0.2f, al(col, 0.7f * tm[2]), al(white, 0.6f * tm[2]));
                prev = at;
            }
        }
        buf.billboard(ctx, RING, VfxBlend.ALPHA, new Vector3f(c).add(0, 0.2f, 0), R * 0.5f * open, 0, al(0xFF05182A, 0.6f * tm[2]));
    }

    /** Tsunami Call: a row of upright foam crests rolling forward with a foam ring at the front and thrown droplets (about 40 quads). */
    private void tsunami(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        float[] tm = timing(inst, ctx);
        if (tm[2] <= 0.01f) return;
        Vector3f a = ctx.rel(inst.from(ctx)), b = ctx.rel(inst.to(ctx));
        Vector3f dir = new Vector3f(b).sub(a);
        float len = dir.length();
        if (len < 0.5f) return;
        dir.div(len);
        Vector3f side = new Vector3f(dir).cross(0, 1, 0);
        if (side.lengthSquared() < 1e-4f) side.set(1, 0, 0);
        side.normalize();
        float t = tm[0] / tm[1], front = Mth.clamp(t * 1.2f, 0f, 1f);
        int col = inst.color, white = VfxVertexBuffer.whiten(col, 0.85f), cols = ctx.seg(6, 3);
        Vector3f head = new Vector3f(a).add(new Vector3f(dir).mul(len * front));
        for (int k = 0; k < cols; k++) {
            float off = (k - (cols - 1) / 2f) * 0.9f, lag = Math.abs(off) * 0.12f;
            Vector3f base = new Vector3f(head).add(new Vector3f(side).mul(off)).sub(new Vector3f(dir).mul(lag));
            float h = (2.6f - Math.abs(off) * 0.25f) * (1f - t * 0.3f) + Mth.sin(tm[0] * 0.9f + k) * 0.2f;
            Vector3f top = new Vector3f(base).add(0, h, 0).add(new Vector3f(dir).mul(0.5f));
            buf.beam(ctx, RIBBON, VfxBlend.ADD, new Vector3f(base).add(0, -0.3f, 0), top, 1.5f, 1.0f, 1, -tm[0] * 0.08f + k * 0.13f, al(col, 0.65f * tm[2]), al(white, 0.55f * tm[2]));
            buf.billboard(ctx, DROP, VfxBlend.ADD, top, 0.45f, tm[0] * 0.1f + k, al(white, 0.8f * tm[2]));
        }
        buf.ring(RING, VfxBlend.ADD, VfxPose.ground(new Vector3f(head).add(0, 0.05f, 0)), 0.8f, 1.8f, ctx.seg(16, 8), 1, 0, al(white, 0.8f * tm[2]));
        for (int k = 0; k < ctx.seg(8, 3); k++) buf.billboard(ctx, DROP, VfxBlend.ADD, new Vector3f(head).add(h(k, 1) * 1.5f, 0.5f + Math.abs(h(k, 2)) * 2f * (1f - t), h(k, 3) * 1.5f), 0.2f, k, al(white, 0.7f * tm[2]));
    }

    /** Pearl Salvo: one glowing pearl with a short streak flying hand to target, a splash flash on arrival (about 8 quads). */
    private void pearl(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        float[] tm = timing(inst, ctx);
        if (tm[2] <= 0.01f) return;
        Vector3f a = ctx.rel(inst.from(ctx)), b = ctx.rel(inst.to(ctx));
        float t = Mth.clamp(tm[0] / (tm[1] * 0.6f), 0f, 1f);
        int col = inst.color, white = VfxVertexBuffer.whiten(col, 0.9f);
        Vector3f p = new Vector3f(a).lerp(b, t), tail = new Vector3f(a).lerp(b, Math.max(0f, t - 0.25f));
        buf.beam(ctx, RIBBON, VfxBlend.ADD, tail, p, 0.35f, 0.2f, 1, -tm[0] * 0.2f, al(col, 0.6f * tm[2]), al(white, 0.9f * tm[2]));
        buf.billboard(ctx, RING, VfxBlend.ADD, p, 0.5f, 0, al(white, 0.8f * tm[2]));
        buf.billboard(ctx, DROP, VfxBlend.ADD, p, 0.3f, 0, al(white, 1f * tm[2]));
        if (t >= 1f) buf.billboard(ctx, RING, VfxBlend.ADD, b, 1.2f * (1f - (tm[0] / tm[1])), 0, al(white, 0.7f * tm[2]));
    }

    /** Pearl Ward: six pearls orbiting the caster on two heights with a faint ring at the feet (about 22 quads). */
    private void ward(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        float[] tm = timing(inst, ctx);
        if (tm[2] <= 0.01f) return;
        Vector3f c = ctx.rel(inst.from(ctx));
        int col = inst.color, white = VfxVertexBuffer.whiten(col, 0.9f);
        float rise = Mth.clamp(tm[0] / 12f, 0f, 1f);
        for (int k = 0; k < 6; k++) {
            float ang = k * 1.0472f + tm[0] * 0.09f * (k % 2 == 0 ? 1 : -1), y = (k % 2 == 0 ? 0.7f : 1.4f) * rise + Mth.sin(tm[0] * 0.2f + k) * 0.08f;
            Vector3f p = new Vector3f(c).add(Mth.cos(ang) * 1.1f, y, Mth.sin(ang) * 1.1f);
            buf.billboard(ctx, RING, VfxBlend.ADD, p, 0.5f, 0, al(col, 0.45f * tm[2]));
            buf.billboard(ctx, DROP, VfxBlend.ADD, p, 0.28f, ang, al(white, 0.95f * tm[2]));
        }
        buf.ring(RING, VfxBlend.ADD, VfxPose.ground(new Vector3f(c).add(0, 0.05f, 0)), 1.0f, 1.5f, ctx.seg(16, 8), 1, tm[0] * 0.03f, al(col, 0.4f * tm[2]));
    }

    /** The Dominion switching on: two foam rings pulsing outward from the feet and a few rising droplets (about 40 quads). */
    private void aura(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        float[] tm = timing(inst, ctx);
        if (tm[2] <= 0.01f) return;
        Vector3f c = ctx.rel(inst.from(ctx)).add(0, 0.06f, 0);
        int col = inst.color, white = VfxVertexBuffer.whiten(col, 0.85f);
        float t = tm[0] / tm[1];
        for (int k = 0; k < 2; k++) {
            float p = Mth.clamp(t * 1.3f - k * 0.3f, 0f, 1f);
            if (p <= 0f) continue;
            float r = 0.6f + 3.2f * p;
            buf.ring(RING, VfxBlend.ADD, VfxPose.ground(c), r, r + 0.5f - 0.2f * p, ctx.seg(20, 8), 2, tm[0] * 0.04f, al(k == 0 ? white : col, (1f - p) * 0.9f * tm[2]));
        }
        for (int k = 0; k < ctx.seg(8, 3); k++) {
            float ang = k * 0.785f + h(k, 4) * 0.4f, r = 0.5f + 1.2f * t;
            buf.billboard(ctx, DROP, VfxBlend.ADD, new Vector3f(c).add(Mth.cos(ang) * r, 0.2f + 1.8f * t * (0.6f + 0.4f * Math.abs(h(k, 6))), Mth.sin(ang) * r), 0.2f, ang, al(white, 0.8f * (1f - t) * tm[2]));
        }
    }
}
