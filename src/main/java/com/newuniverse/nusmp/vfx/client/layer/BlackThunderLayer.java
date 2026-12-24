package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.AbstractVfxLayer;
import com.newuniverse.nusmp.vfx.client.VfxBlend;
import com.newuniverse.nusmp.vfx.client.VfxInstance;
import com.newuniverse.nusmp.vfx.client.VfxRenderContext;
import com.newuniverse.nusmp.vfx.client.VfxVertexBuffer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.Set;

/**
 * Why: Fran's black lightning. Nothing here is a picture: every bolt is a jagged path built fresh every two ticks and drawn as a black core with two violet rims, and the Fang is real tapered
 * geometry. Cost per effect: at most {@link #CAP} vertices (500 quads); the aura uses about 700 vertices, the strike 900, the fang 1,800.
 */
public final class BlackThunderLayer extends AbstractVfxLayer {
    public static final int CAP = 2000;
    private static final ResourceLocation SOLID = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/particle/black_thunder_solid.png");
    private static final int CORE = 0xFF08030E, RIM = 0xFF8C32F0;

    @Override public Set<VfxShape> shapes() {
        return EnumSet.of(VfxShape.BLACK_THUNDER_AURA, VfxShape.BLACK_THUNDER_BURST, VfxShape.BLACK_THUNDER_STEP, VfxShape.BLACK_THUNDER_FANG, VfxShape.BLACK_THUNDER_ARC);
    }

    @Override public int hardVertexCap(VfxShape shape) { return CAP; }
    @Override public int vertexBudget(VfxShape shape) { return CAP; }
    @Override public int defaultColor(VfxShape shape) { return RIM; }

    @Override
    public void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        float age = inst.ageTicks(ctx.partialTick), t = inst.progress(ctx.partialTick);
        float fade = Mth.clamp((1 - t) * 3, 0, 1), p = inst.power;
        long flick = inst.seed * 31 + (long) (age / 2);            // a new shape every two ticks
        Vector3f a = ctx.rel(inst.from(ctx)), b = ctx.rel(inst.to(ctx));
        switch (inst.shape) {
            case BLACK_THUNDER_AURA -> {
                int n = ctx.seg(6, 3);
                for (int i = 0; i < n; i++) {                        // bolts crawling over the body
                    Vector3f s = around(a, flick, i, 0.45f * p, 2.0f * hash(flick, i, 1));
                    Vector3f e = around(a, flick, i + 40, 0.75f * p, Mth.clamp(s.y - a.y + (hash(flick, i, 2) - 0.35f) * 1.5f, 0, 2.4f));
                    bolt(buf, ctx, s, e, 0.045f * p, 0.18f, 3, flick + i, 1, i % 2 == 0);
                }
                int g = ctx.seg(5, 3);
                for (int i = 0; i < g; i++) {                        // and jumping out along the ground
                    Vector3f s = around(a, flick, i + 80, 0.25f, 0.04f);
                    Vector3f e = around(a, flick, i + 120, (0.9f + hash(flick, i, 3)) * p, 0.04f);
                    bolt(buf, ctx, s, e, 0.035f, 0.14f, 3, flick + 100 + i, 0.8f, false);
                }
            }
            case BLACK_THUNDER_BURST -> {
                Vector3f sky = new Vector3f(a).add(0, 9, 0);
                float w = 0.22f * p * (age < 4 ? 1 : 0.6f);
                bolt(buf, ctx, sky, a, w, 0.8f, 4, flick, fade, true);             // the strike that wakes her
                bolt(buf, ctx, sky, a, w * 0.4f, 1.2f, 4, flick + 7, fade, false);
                float reach = 3.2f * p * Math.min(1, age / 5f);
                int n = ctx.seg(8, 5);
                for (int i = 0; i < n; i++) {                        // the shock along the ground
                    float ang = Mth.TWO_PI * (i + 0.5f * hash(inst.seed, i, 4)) / n;
                    Vector3f e = new Vector3f(a).add(Mth.cos(ang) * reach, 0.05f, Mth.sin(ang) * reach);
                    bolt(buf, ctx, new Vector3f(a).add(0, 0.05f, 0), e, 0.07f, 0.3f, 3, flick + i, fade, i % 2 == 0);
                }
            }
            case BLACK_THUNDER_STEP -> {
                bolt(buf, ctx, a, b, 0.2f * p * fade, 0.35f, 4, flick, fade, true);
                bolt(buf, ctx, new Vector3f(a).add(0, 0.55f, 0), new Vector3f(b).add(0, 0.25f, 0), 0.06f * p, 0.5f, 4, flick + 1, fade, false);
                bolt(buf, ctx, new Vector3f(a).add(0, -0.55f, 0), new Vector3f(b).add(0, -0.2f, 0), 0.06f * p, 0.5f, 4, flick + 2, fade, false);
                for (int i = 0; i < 5; i++) {                        // where she was, and where she lands
                    Vector3f end = i < 2 ? a : b;
                    bolt(buf, ctx, end, around(end, flick, i + 10, 0.9f, (hash(flick, i, 5) - 0.5f) * 1.6f), 0.045f, 0.2f, 3, flick + 20 + i, fade, false);
                }
            }
            case BLACK_THUNDER_FANG -> fang(buf, ctx, a, b, age, fade, p, flick);
            case BLACK_THUNDER_ARC -> {
                bolt(buf, ctx, a, b, 0.09f * p, 0.3f, 4, flick, fade, true);
                bolt(buf, ctx, a, b, 0.03f, 0.55f, 3, flick + 5, fade, false);
            }
            default -> { }
        }
    }

    /** Jaws of black lightning that snap shut on the target: two long canines and two small teeth above and below, seen from where the caster stands. */
    private static void fang(VfxVertexBuffer buf, VfxRenderContext ctx, Vector3f from, Vector3f at, float age, float fade, float p, long flick) {
        Vector3f f = new Vector3f(at).sub(from);
        f.y = 0;
        if (f.lengthSquared() < 1e-4f) f.set(0, 0, 1);
        f.normalize();
        Vector3f r = new Vector3f(-f.z, 0, f.x), up = new Vector3f(0, 1, 0);
        float shut = Mth.clamp((age - 1) / 4f, 0, 1);
        float gap = Mth.lerp(shut * shut, 1.5f, 0.12f) * p;                    // slow to start, hard at the end
        for (int jaw = -1; jaw <= 1; jaw += 2) {
            for (int side = -1; side <= 1; side += 2) {
                tooth(buf, ctx, at, r, up, f, side * 0.55f * p, jaw, gap, 1.25f * p, 0.19f * p, fade);
                tooth(buf, ctx, at, r, up, f, side * 0.16f * p, jaw, gap + 0.25f * p, 0.5f * p, 0.09f * p, fade);
            }
            // the gum line: a crackling bar the teeth grow from
            bolt(buf, ctx, new Vector3f(at).add(new Vector3f(r).mul(-0.85f * p)).add(0, jaw * (gap + 1.2f * p), 0),
                    new Vector3f(at).add(new Vector3f(r).mul(0.85f * p)).add(0, jaw * (gap + 1.2f * p), 0), 0.07f * p, 0.16f, 3, flick + jaw, fade, false);
        }
        if (shut >= 1) for (int i = 0; i < 7; i++) {                          // the bite lands
            float ang = Mth.TWO_PI * i / 7 + hash(flick, i, 6);
            Vector3f e = new Vector3f(at).add(new Vector3f(r).mul(Mth.cos(ang) * 1.5f * p)).add(0, Mth.sin(ang) * 1.3f * p, 0);
            bolt(buf, ctx, at, e, 0.05f, 0.25f, 3, flick + 30 + i, fade, false);
        }
    }

    /** One curved, tapered fang: it starts at the gum, hooks inward and ends in a point at the bite line. Black faces, violet edges. */
    private static void tooth(VfxVertexBuffer buf, VfxRenderContext ctx, Vector3f at, Vector3f r, Vector3f up, Vector3f f, float x, int jaw, float gap, float len, float thick, float fade) {
        Vector3f[] prev = null;
        for (int i = 0; i <= 4; i++) {
            float u = i / 4f;                                                  // 0 = gum, 1 = point
            float w = thick * (1 - u * u);
            Vector3f c = new Vector3f(at).add(new Vector3f(r).mul(x * (1 - 0.3f * u * u)))
                    .add(new Vector3f(up).mul(jaw * (gap + len * (1 - u)))).add(new Vector3f(f).mul(-0.35f * len * Mth.sin(u * Mth.PI)));
            Vector3f[] ring = {new Vector3f(c).add(new Vector3f(r).mul(w)), new Vector3f(c).add(new Vector3f(f).mul(w * 0.7f)),
                    new Vector3f(c).sub(new Vector3f(r).mul(w)), new Vector3f(c).sub(new Vector3f(f).mul(w * 0.7f))};
            if (prev != null) for (int k = 0; k < 4; k++) {
                int n = (k + 1) & 3;
                quad(buf, VfxBlend.ALPHA, prev[k], prev[n], ring[n], ring[k], alpha(CORE, fade));
                ribbon(buf, ctx, prev[k], ring[k], 0.018f, alpha(RIM, fade * 0.9f));
            }
            prev = ring;
        }
    }

    /** A jagged bolt: the path is split in halves and pushed sideways each time, then drawn as a black core between two violet rims, with an optional fork. */
    private static void bolt(VfxVertexBuffer buf, VfxRenderContext ctx, Vector3f from, Vector3f to, float width, float jag, int splits, long seed, float fade, boolean fork) {
        int n = 1 << Math.max(1, Math.round(splits * Math.min(1, ctx.detail + 0.25f)));
        Vector3f[] pts = new Vector3f[n + 1];
        pts[0] = from;
        pts[n] = to;
        float push = jag * Math.min(1.6f, from.distance(to) * 0.45f);
        for (int step = n; step > 1; step /= 2, push *= 0.55f)
            for (int i = 0; i + step <= n; i += step) {
                int mid = i + step / 2;
                pts[mid] = new Vector3f(pts[i]).add(pts[i + step]).mul(0.5f)
                        .add((hash(seed, mid, step) - 0.5f) * 2 * push, (hash(seed, mid, step + 1) - 0.5f) * 2 * push, (hash(seed, mid, step + 2) - 0.5f) * 2 * push);
            }
        for (int i = 0; i < n; i++) {
            float w = width * (1 - 0.6f * i / n);                              // thinner towards the end
            Vector3f side = sideOf(pts[i], pts[i + 1]);
            Vector3f over = new Vector3f(pts[i + 1]).sub(pts[i]);             // segments overlap a little, so the corners do not split
            if (over.lengthSquared() > 1e-8f) over.normalize().mul(w * 0.7f);
            Vector3f s0 = new Vector3f(pts[i]).sub(over), s1 = new Vector3f(pts[i + 1]).add(over);
            ribbon(buf, VfxBlend.ALPHA, s0, s1, side, 0, w * 1.15f, alpha(CORE, fade));
            ribbon(buf, VfxBlend.ADD, pts[i], pts[i + 1], side, w * 1.5f, w * 0.5f, alpha(RIM, fade));
            ribbon(buf, VfxBlend.ADD, pts[i], pts[i + 1], side, -w * 1.45f, w * 0.3f, alpha(RIM, fade * 0.6f));
        }
        if (fork && n >= 4) {
            Vector3f s = pts[n / 2];
            Vector3f e = new Vector3f(to).sub(from).mul(0.3f).add(s).add((hash(seed, 1, 9) - 0.5f) * push * 40, (hash(seed, 2, 9) - 0.5f) * push * 40, (hash(seed, 3, 9) - 0.5f) * push * 40);
            if (e.distance(s) > from.distance(to) * 0.5f) e.sub(s).normalize().mul(from.distance(to) * 0.35f).add(s);
            bolt(buf, ctx, s, e, width * 0.5f, jag, 2, seed + 991, fade, false);
        }
    }

    /** The camera (at the origin) facing side direction of a segment. */
    private static Vector3f sideOf(Vector3f a, Vector3f b) {
        Vector3f s = new Vector3f(b).sub(a).cross(new Vector3f(a).add(b));
        if (s.lengthSquared() < 1e-8f) s.set(1, 0, 0);
        return s.normalize();
    }

    private static void ribbon(VfxVertexBuffer buf, VfxBlend blend, Vector3f a, Vector3f b, Vector3f side, float offset, float half, int argb) {
        Vector3f o = new Vector3f(side).mul(offset), h = new Vector3f(side).mul(half);
        quad(buf, blend, new Vector3f(a).add(o).sub(h), new Vector3f(a).add(o).add(h), new Vector3f(b).add(o).add(h), new Vector3f(b).add(o).sub(h), argb);
    }

    private static void ribbon(VfxVertexBuffer buf, VfxRenderContext ctx, Vector3f a, Vector3f b, float half, int argb) {
        ribbon(buf, VfxBlend.ADD, a, b, sideOf(a, b), 0, half, argb);
    }

    private static void quad(VfxVertexBuffer buf, VfxBlend blend, Vector3f a, Vector3f b, Vector3f c, Vector3f d, int argb) {
        buf.quad(SOLID, blend, a, b, c, d, 0, 0, 1, 1, argb, argb);
    }

    private static int alpha(int argb, float a) { return VfxVertexBuffer.withAlpha(argb, Mth.clamp(a, 0, 1)); }

    private static Vector3f around(Vector3f feet, long seed, int i, float radius, float height) {
        float ang = hash(seed, i, 7) * Mth.TWO_PI;
        return new Vector3f(feet).add(Mth.cos(ang) * radius, height, Mth.sin(ang) * radius);
    }

    private static float hash(long seed, int i, int salt) { return ElementFx.hash(seed, i, salt); }
}
