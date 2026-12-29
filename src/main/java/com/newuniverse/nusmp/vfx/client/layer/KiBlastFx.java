package com.newuniverse.nusmp.vfx.client.layer;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import com.newuniverse.nusmp.vfx.KiBlastMath;
import com.newuniverse.nusmp.vfx.client.VfxAnim;
import com.newuniverse.nusmp.vfx.client.VfxBlend;
import com.newuniverse.nusmp.vfx.client.VfxInstance;
import com.newuniverse.nusmp.vfx.client.VfxPose;
import com.newuniverse.nusmp.vfx.client.VfxRenderContext;
import com.newuniverse.nusmp.vfx.client.VfxVertexBuffer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;

/**
 * Why: the 5.12.0 redo of Ki Blast, Rapid Barrage and the Flight Trail (docs/saiyan_ki_blast_trail.md), drawn by {@link KiLayer} when the client setting {@code saiyan.kiBlast2} is on (default); off gives
 * the older Ki look (the Roblox-style toolkit or the 3.x cel shapes), so the old effects stay. Only the textures of the Ki look are used (no new files).
 * <ul>
 *   <li><b>Ki Blast</b> (KI_BLAST, power 1): a muzzle flash with an expanding ring at the hand; the orb flies as a pulsing hot core in a saturated halo with a slow swirl round it, a tapered streak behind it
 *       and three fading ghosts of itself along the line; the pop is a star flash, a shock ring facing back along the shot, four sparks flung back off the surface and a puff of dust.</li>
 *   <li><b>Rapid Barrage</b> (KI_BLAST, power 2 to 8): the same orb smaller (0.75) and lighter (streak and ghosts), fired 1.2 ticks apart with a little spread; each lands with a flash and sparks, the last
 *       one with the ring, so a volley reads as a rattle of hits that ends in one bigger one.</li>
 *   <li><b>Flight Trail</b> (KI_TRAIL, power 1 or 2 = burst dash): the server sends one piece every 4 ticks while a Saiyan flies and has moved; a piece is a tapered ribbon (saturated) with a hot core
 *       from where the flyer was to where it is, three speed lines sliding back round it and a glow at the head that fade over 14 ticks; a burst piece adds a flash and an expanding ring.</li>
 * </ul>
 * <b>Worst case (rule 11)</b>: {@link KiBlastMath#maxBlastQuads} (35 for one shot, 76 for eight orbs) and {@link KiBlastMath#TRAIL_QUADS} / {@link KiBlastMath#TRAIL_BURST_QUADS} per trail piece, always under
 * the engine's cap of 100 quads per effect (every ring and ribbon also checks {@code hasBudget}). Every loop is a constant or a {@code ctx.seg} of at most 8. The per-frame allocation is the short-lived
 * pose vectors of every layer; nothing is kept between frames, so nothing has to be cleaned up on logout, death or a change of dimension. Every random comes from the effect's seed, so every client sees the same
 * picture. Render thread only.
 */
final class KiBlastFx {
    private KiBlastFx() {}

    private static int al(int argb, float a) { return VfxVertexBuffer.withAlpha(argb, Mth.clamp(a, 0f, 1f)); }

    private static int hot(int argb, float t) { return VfxVertexBuffer.whiten(argb, t); }

    private static Vector3f dirOr(Vector3f a, Vector3f b, Vector3f fallback) {
        Vector3f d = new Vector3f(b).sub(a);
        return d.lengthSquared() < 1e-6f ? new Vector3f(fallback) : d.normalize();
    }

    private static Vector3f randomDir(RandomSource r) {
        float u = r.nextFloat() * 2 - 1, phi = r.nextFloat() * Mth.TWO_PI, s = Mth.sqrt(1 - u * u);
        return new Vector3f(s * Mth.cos(phi), u, s * Mth.sin(phi));
    }

    /** A star flash with a coloured halo behind it. 2 quads. */
    private static void flash(VfxRenderContext ctx, VfxVertexBuffer buf, Vector3f c, float size, float rot, int col, float alpha) {
        if (alpha <= 0.01f || size <= 0.001f) return;
        buf.billboard(ctx, KiLayer.HALO, VfxBlend.ADD, c, size * 1.3f, 0, al(col, 0.5f * alpha));
        buf.billboard(ctx, KiLayer.FLASH, VfxBlend.ADD, c, size, rot, al(hot(col, 0.8f), alpha));
    }

    /** A flat ring facing {@code normal}: {@code ctx.seg(segs, 6)} quads at most ({@link KiBlastMath#RING_SEGS} for the big ones, {@link KiBlastMath#MUZZLE_RING_SEGS} for the muzzle). */
    private static void ring(VfxRenderContext ctx, VfxVertexBuffer buf, Vector3f at, Vector3f normal, float inner, float outer, int col, float alpha, int segs) {
        if (alpha <= 0.01f) return;
        buf.ring(KiLayer.RING, VfxBlend.ADD, VfxPose.facing(at, normal), inner, outer, ctx.seg(segs, 6), 2, 0, al(hot(col, 0.5f), alpha));
    }

    // ------------------------------------------------------------------ KI_BLAST
    static void blast(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        float age = inst.ageTicks(ctx.partialTick);
        int col = inst.color, n = KiBlastMath.orbs(inst.power);
        boolean volley = n > 1;
        float sc = KiBlastMath.orbScale(n);
        Vector3f a = ctx.rel(inst.from(ctx)), b = ctx.rel(inst.to(ctx));
        Vector3f aim = dirOr(a, b, new Vector3f(0, 0, 1)), back = new Vector3f(aim).negate();
        float len = a.distance(b), travel = KiBlastMath.travel(len);
        float spread = volley ? Math.min(1.6f, 0.12f * len) : 0f;
        RandomSource r = inst.random();

        if (age < 4f) {                                                                 // the muzzle: a flash and a ring opening round the hand
            float k = 1f - age / 4f;
            flash(ctx, buf, a, (0.8f + age * 0.3f) * (volley ? 0.85f : 1f), age * 0.5f, col, k);
            ring(ctx, buf, a, aim, 0.15f + age * 0.18f, 0.3f + age * 0.3f, col, 0.8f * k, KiBlastMath.MUZZLE_RING_SEGS);
        }
        for (int i = 0; i < n; i++) {
            Vector3f end = new Vector3f(b).add((r.nextFloat() - 0.5f) * 2 * spread, (r.nextFloat() - 0.5f) * 1.2f * spread, (r.nextFloat() - 0.5f) * 2 * spread);
            float rot = r.nextFloat() * Mth.TWO_PI;
            Vector3f s0 = randomDir(r), s1 = randomDir(r), s2 = randomDir(r), s3 = randomDir(r);
            if (i == 0) end.set(b);
            float t = (age - i * KiBlastMath.STAGGER) / travel;
            if (t < 0f) continue;
            if (t <= 1f) {
                orbInFlight(ctx, buf, a, end, t, age + i * 1.7f, sc, volley, col);
            } else {
                float p = (age - i * KiBlastMath.STAGGER - travel) / KiBlastMath.IMPACT_TICKS;
                if (p >= 1f) continue;
                pop(ctx, buf, end, aim, back, p, rot, sc, volley, i == n - 1, col, s0, s1, s2, s3);
            }
        }
    }

    /** One orb on its way: the pulsing orb with a swirl, the streak behind it, the ghosts. {@link KiBlastMath#FLIGHT_SINGLE} / {@link KiBlastMath#FLIGHT_VOLLEY} quads. */
    private static void orbInFlight(VfxRenderContext ctx, VfxVertexBuffer buf, Vector3f a, Vector3f end, float t, float clock, float sc, boolean volley, int col) {
        Vector3f pos = new Vector3f(a).lerp(end, t);
        float pulse = 1f + 0.12f * Mth.sin(clock * 2.1f);
        float r = 0.17f * sc * pulse;
        Vector3f tail = new Vector3f(a).lerp(end, Math.max(0f, t - 0.45f));
        buf.beam(ctx, KiLayer.BEAM, VfxBlend.ADD, tail, pos, 0.03f, 0.36f * sc, volley ? 2 : 3, 0f, al(col, 0.05f), al(hot(col, 0.35f), 0.9f));
        buf.billboard(ctx, KiLayer.HALO, VfxBlend.ALPHA, pos, r * 4.4f, 0, al(col, 0.75f));
        buf.billboard(ctx, KiLayer.CORE, VfxBlend.ADD, pos, r * 2.3f, 0, al(hot(col, 0.85f), 1f));
        for (int g = 1; g <= (volley ? 2 : 3); g++) {                                    // ghosts of the orb along the line
            Vector3f gp = new Vector3f(a).lerp(end, Math.max(0f, t - 0.09f * g));
            float f = 1f - g / (volley ? 3f : 4f);
            buf.billboard(ctx, KiLayer.HALO, VfxBlend.ADD, gp, r * (3.4f - g * 0.6f), 0, al(col, 0.45f * f));
        }
        if (!volley) {
            buf.billboard(ctx, KiLayer.FLASH, VfxBlend.ADD, pos, r * 3.4f, clock * 0.4f, al(hot(col, 0.7f), 0.55f));          // star flare
            buf.billboard(ctx, KiLayer.SWIRL, VfxBlend.ADD, pos, r * 5f, clock * 0.55f, al(col, 0.5f));                        // slow swirl round it
        }
    }

    /** The pop where an orb lands. {@link KiBlastMath#IMPACT_SINGLE} / {@link KiBlastMath#IMPACT_VOLLEY} quads (+ {@link KiBlastMath#IMPACT_VOLLEY_RING} for a volley's last orb). */
    private static void pop(VfxRenderContext ctx, VfxVertexBuffer buf, Vector3f end, Vector3f aim, Vector3f back, float p, float rot, float sc, boolean volley, boolean last, int col,
                            Vector3f s0, Vector3f s1, Vector3f s2, Vector3f s3) {
        float f = 1f - p, e = VfxAnim.easeOutCubic(p);
        flash(ctx, buf, end, (0.8f + 1.7f * e) * sc, rot + p * 1.5f, col, f);
        Vector3f[] dirs = volley ? new Vector3f[]{s0, s1, s2} : new Vector3f[]{s0, s1, s2, s3};
        for (Vector3f d : dirs) {
            if (d.dot(aim) > 0f) d.reflect(aim);                                         // sparks fly back off the surface
            buf.billboard(ctx, KiLayer.SPARK, VfxBlend.ADD, new Vector3f(d).mul((0.3f + 1.4f * e) * sc).add(end), 0.34f * f * sc + 0.05f, rot + p * 3f, al(hot(col, 0.6f), f));
        }
        if (!volley) {
            ring(ctx, buf, end, back, (0.3f + 1.2f * e) * 0.7f, 0.3f + 1.5f * e, col, 0.85f * f, KiBlastMath.RING_SEGS);
            buf.billboard(ctx, KiLayer.DUST, VfxBlend.ALPHA, end, 0.7f + 1.6f * e, rot, al(0xFFC8BCA8, 0.35f * f));
        } else if (last) {
            ring(ctx, buf, end, back, (0.25f + 1.0f * e) * 0.7f, 0.25f + 1.2f * e, col, 0.85f * f, KiBlastMath.RING_SEGS);
        }
    }

    // ------------------------------------------------------------------ KI_TRAIL
    /** Where one flyer has been, tick by tick, as this client saw them. The pieces of one flyer share it, so they join into one ribbon. */
    private static final class Path {
        final TreeMap<Long, Vec3> at = new TreeMap<>();
        VfxInstance newest;
        Object flyer;          // times are the flyer's own tick count: the world clock jumps when the server re-syncs it
    }

    private static final Map<Integer, Path> PATHS = new HashMap<>();

    /** Once a tick for every live piece: notes where its flyer is. At most 24 ticks per flyer; flyers not seen for two seconds are dropped. */
    static void remember(VfxInstance inst) {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        int id = inst.payload.followEntity();
        var e = level == null || id < 0 ? null : level.getEntity(id);
        if (e == null) return;
        long now = e.tickCount;
        if (PATHS.size() > 32) PATHS.values().removeIf(q -> !(q.flyer instanceof net.minecraft.world.entity.Entity f) || f.isRemoved() || f.level() != level);
        Path path = PATHS.computeIfAbsent(id, k -> new Path());
        if (path.flyer != e) {
            path.at.clear();
            path.flyer = e;
            path.newest = null;
        }
        path.at.put(now, e.position().add(0.0, e.getBbHeight() * 0.5, 0.0));
        path.at.headMap(now - 24).clear();
        if (path.newest == null || inst.age() <= path.newest.age()) path.newest = inst;
    }

    /** One piece's stretch of the ribbon; the newest piece also reaches to where the flyer is in this very frame. */
    private static void ribbon(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        Path path = PATHS.get(inst.payload.followEntity());
        var e = ctx.level == null ? null : ctx.level.getEntity(inst.payload.followEntity());
        if (path == null || e == null || path.flyer != e) return;
        long now = e.tickCount, born = now - inst.age();
        boolean newest = path.newest == inst, burst = inst.power >= 2f;
        int col = inst.color;
        Vec3 last = null;
        float lastLife = 0f;
        for (var s : path.at.subMap(born - KiBlastMath.TRAIL_EVERY, true, newest ? now - 1 : born, true).entrySet()) {
            float life = Mth.clamp(1f - (now - s.getKey() + ctx.partialTick) / KiBlastMath.TRAIL_TICKS, 0f, 1f);
            stretch(ctx, buf, last, s.getValue(), lastLife, life, col, burst);
            last = s.getValue();
            lastLife = life;
        }
        if (!newest) return;
        Vec3 head = e.getPosition(ctx.partialTick).add(0.0, e.getBbHeight() * 0.5, 0.0);
        stretch(ctx, buf, last, head, lastLife, 1f, col, burst);
        buf.billboard(ctx, KiLayer.HALO, VfxBlend.ADD, ctx.rel(head), KiBlastMath.trailWidth(burst, 1f) * 2.2f, 0, al(hot(col, 0.3f), 0.3f));
    }

    private static void stretch(VfxRenderContext ctx, VfxVertexBuffer buf, Vec3 from, Vec3 to, float lifeFrom, float lifeTo, int col, boolean burst) {
        if (from == null || !KiBlastMath.trailStretch(from.distanceTo(to))) return;
        Vector3f a = ctx.rel(from), b = ctx.rel(to);
        float wa = KiBlastMath.trailWidth(burst, lifeFrom), wb = KiBlastMath.trailWidth(burst, lifeTo);
        buf.beam(ctx, KiLayer.BEAM, VfxBlend.ALPHA, a, b, wa, wb, 1, 0, al(col, 0.9f * lifeFrom), al(col, 0.9f * lifeTo));
        buf.beam(ctx, KiLayer.BEAM, VfxBlend.ADD, a, b, wa * 0.5f, wb * 0.5f, 1, 0, al(hot(col, 0.9f), lifeFrom), al(hot(col, 0.9f), lifeTo));
    }

    static void trail(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        float age = inst.ageTicks(ctx.partialTick);
        float life = Mth.clamp(1f - age / Math.max(1, inst.duration), 0f, 1f);
        if (life <= 0.02f) return;
        if (inst.payload.followEntity() >= 0) {
            ribbon(inst, ctx, buf);
            return;
        }
        int col = inst.color;
        boolean burst = inst.power >= 2f;
        Vector3f a = ctx.rel(inst.from(ctx)), b = ctx.rel(inst.to(ctx));
        float len = a.distance(b);
        if (len < 0.05f) return;
        Vector3f dir = new Vector3f(b).sub(a).normalize();
        Vector3f tail = new Vector3f(dir).mul(-0.25f * len).add(a);                       // a little overlap with the piece before, so the ribbon has no gaps
        float w = KiBlastMath.trailWidth(burst, life);
        float k = life * life;                                                            // brightness falls faster than the width, so the tail goes out thin
        buf.beam(ctx, KiLayer.BEAM, VfxBlend.ALPHA, tail, b, w * 0.3f, w, 2, -age * 0.15f, al(col, 0.1f), al(col, 0.9f * life));
        buf.beam(ctx, KiLayer.BEAM, VfxBlend.ADD, tail, b, w * 0.12f, w * 0.5f, 2, -age * 0.25f, al(hot(col, 0.7f), 0.1f), al(hot(col, 0.9f), 1f * Math.max(k, 0.25f * life)));

        Vector3f side = new Vector3f(dir).cross(0, 1, 0);                                  // the speed lines round the axis
        if (side.lengthSquared() < 1e-4f) side.set(1, 0, 0);
        side.normalize();
        Vector3f up = new Vector3f(side).cross(dir).normalize();
        RandomSource r = inst.random();
        for (int i = 0; i < 3; i++) {
            float ang = r.nextFloat() * Mth.TWO_PI, off = (0.45f + r.nextFloat() * 0.5f) * (burst ? 1.4f : 1f), ph = Mth.frac(r.nextFloat() + age * 0.07f);
            Vector3f o = new Vector3f(side).mul(Mth.cos(ang) * off).add(new Vector3f(up).mul(Mth.sin(ang) * off));
            Vector3f p0 = new Vector3f(dir).mul(len * (0.2f + 0.5f * ph) - len * 0.6f).add(b).add(o);
            Vector3f p1 = new Vector3f(dir).mul(len * 0.7f).add(p0);
            buf.beam(ctx, KiLayer.STREAK, VfxBlend.ADD, p0, p1, 0.04f, 0.14f, 1, 0, al(col, 0f), al(hot(col, 0.6f), 0.85f * Math.max(k, 0.3f * life)));
        }
        buf.billboard(ctx, KiLayer.HALO, VfxBlend.ADD, b, w * 2.6f, 0, al(hot(col, 0.3f), 0.35f * life));                  // one soft glow at the head (no beads along the ribbon)

        if (burst && age < 8f) {                                                           // the burst dash: a flash and a ring opening behind the flyer
            float f = 1f - age / 8f, e = VfxAnim.easeOutCubic(Mth.clamp(age / 8f, 0f, 1f));
            buf.billboard(ctx, KiLayer.FLASH, VfxBlend.ADD, b, 1.2f + 0.8f * e, age * 0.3f, al(hot(col, 0.8f), 0.8f * f));
            ring(ctx, buf, b, dir, 0.3f + 0.7f * e, 0.45f + 1.0f * e, col, 0.8f * f, KiBlastMath.RING_SEGS);
        }
    }
}
