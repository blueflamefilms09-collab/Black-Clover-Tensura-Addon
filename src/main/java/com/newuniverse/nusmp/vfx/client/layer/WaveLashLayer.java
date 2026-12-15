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
    public Set<VfxShape> shapes() { return EnumSet.of(VfxShape.WAVE_LASH); }

    @Override
    public int defaultDuration(VfxShape shape) { return 14; }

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
}
