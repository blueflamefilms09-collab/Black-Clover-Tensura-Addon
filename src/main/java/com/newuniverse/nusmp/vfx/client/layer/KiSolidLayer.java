package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.perf.PerfSettings;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Dragon Ball Ki as real 3D models (the owner's 3D rule): flames, beams, balls, the dragon and the disc are solid pieces with sides, drawn with VfxBlend.SOLID in hard pixels. Only light is flat: glow,
 * flashes, rings. Solid things never fade, they shrink. Each ki3d texture is 8 palettes side by side (16 px each) and repeats along V, so energy can run along a beam.
 *
 * <p>It draws the shapes the old {@link KiLayer} drew, from the same packets; {@code saiyan.solidKi = false} hands them back to it. Effects that are re-sent while they last (aura, charge, gathering ball,
 * the turning beam) are one picture: the newest packet of a creature replaces the one before and carries on from its age, place and size ({@link Slot}).
 *
 * <p>Cost: one effect writes at most {@link #MAX_QUADS} faces (measured: aura 613, beam 459, Spirit Bomb 556, dragon 512); at most {@link #FULL_AURAS} auras a frame are drawn in full, the rest and everything
 * farther away in the light version. The points come out of a pool that is used again every time, so a frame makes only a few small objects.
 */
public class KiSolidLayer extends AbstractVfxLayer {
    private static final ResourceLocation FLOW = VfxTextures.byName("ki3d_flow"), CORE = VfxTextures.byName("ki3d_core"), FLAME = VfxTextures.byName("ki3d_flame"), SCALE = VfxTextures.byName("ki3d_scale"),
            HOT = VfxTextures.byName("ki3d_hot"), ROCK = VfxTextures.byName("ki3d_rock");
    private static final ResourceLocation GLOW = VfxTextures.byName("ki3d_glow"), STAR = VfxTextures.byName("ki_flash"), RING = VfxTextures.byName("ki_ring");
    private static final int WHITE = 0xFFFFFFFF, MAX_QUADS = 1200, FULL_AURAS = 4, RED_KI = 0xFFFF3A28;
    /** palettes: the columns of every texture */
    static final int BLUE = 0, GOLD = 1, RED = 2, CYAN = 3, SILVER = 4, PURPLE = 5, GODRED = 6, DRAGON = 7;
    private static final Vector3f UP = new Vector3f(0, 1, 0);

    private static final KiLayer OLD = new KiLayer();

    @Override public Set<VfxShape> shapes() {
        return EnumSet.of(VfxShape.KI3_AURA, VfxShape.KI_BLAST, VfxShape.KI_BEAM, VfxShape.KI_CHARGE, VfxShape.KI_SPHERE, VfxShape.KI_SHOCKWAVE, VfxShape.KI_BIND, VfxShape.KI_DRAGON);
    }
    /** With the old look chosen nobody draws KI3_AURA: it becomes the plain dust. */
    @Override public boolean handles(VfxShape s) { return KiVfx.solid() || s != VfxShape.KI3_AURA; }
    @Override public int defaultDuration(VfxShape s) { return s == VfxShape.KI3_AURA ? AURA_TICKS : OLD.defaultDuration(s); }
    @Override public int defaultColor(VfxShape s) { return OLD.defaultColor(s); }
    @Override public int hardVertexCap(VfxShape s) { return KiVfx.solid() ? MAX_QUADS * 4 : OLD.hardVertexCap(s); }
    @Override public int vertexBudget(VfxShape s) { return KiVfx.solid() ? MAX_QUADS * 4 : OLD.vertexBudget(s); }

    /** What it really writes, not the cap: else two effects would fill the frame allowance of a weak machine. */
    @Override public int planCost(VfxInstance inst, double distance) {
        if (!KiVfx.solid()) return OLD.planCost(inst, distance);
        Slot s = live(inst);
        if (s != null && s.inst != inst) return 0;
        int full = switch (inst.shape) { case KI3_AURA -> 2500; case KI_BEAM -> 2000; case KI_SPHERE -> inst.power < SMALL ? 300 : 2300; case KI_DRAGON -> 2100; case KI_SHOCKWAVE -> 1400; default -> 800; };
        return (int) (full * Math.max(.3f, PerfSettings.vfxQuality().detailAt(distance) * near(distance)));
    }

    // ================================================================ effects that go on
    static final int AURA_TICKS = 26, AURA_EVERY = 20;
    private static final float SMALL = .6f;
    /** The newest effect of a creature (or of a place) and the one it took over from. */
    private static final class Slot { VfxInstance inst, prev; long born, end; float step = 1; }
    private static final Map<Long, Slot> SLOTS = new HashMap<>();

    private static long key(VfxShape shape, int entity) { return (long) shape.ordinal() << 40 | entity; }
    private static Slot slot(VfxInstance in) {
        VfxPayload p = in.payload;
        boolean lasts = in.shape == VfxShape.KI3_AURA || in.shape == VfxShape.KI_CHARGE || in.shape == VfxShape.KI_SPHERE || in.shape == VfxShape.KI_BEAM;
        if (!lasts) return null;
        if (p.followEntity() >= 0) return SLOTS.computeIfAbsent(key(in.shape, p.followEntity()), k -> new Slot());
        return in.shape == VfxShape.KI_SPHERE && p.from().distanceToSqr(p.to()) < 1e-4 ? SLOTS.computeIfAbsent(key(in.shape, BlockPos.containing(p.from()).hashCode() | 1 << 31) , k -> new Slot()) : null;
    }
    /** The slot of an effect that is being drawn; an empty one (the map was cleared) is taken by it. */
    private static Slot live(VfxInstance in) {
        Slot s = slot(in);
        if (s != null && s.inst == null) { s.inst = in; s.born = now() - in.age(); s.end = s.born + in.duration; }
        return s;
    }
    private static long now() { var l = Minecraft.getInstance().level; return l == null ? 0 : l.getGameTime(); }

    @Override public void onSpawn(VfxInstance in) {
        if (!KiVfx.solid()) { OLD.onSpawn(in); return; }
        if (in.shape == VfxShape.KI_BEAM) KiVfx.fire(in.payload.from().x, in.payload.from().y, in.payload.from().z, now() + in.duration - 1);
        if (SLOTS.size() > 256) SLOTS.clear();
        Slot s = slot(in);
        if (s != null) {
            boolean on = s.inst != null && !s.inst.done() && (in.shape != VfxShape.KI_BEAM || s.inst.age() <= 6), falls = in.shape == VfxShape.KI_SPHERE && in.payload.from().distanceToSqr(in.payload.to()) > .25;
            s.prev = on ? s.inst : null;
            s.step = on && !falls ? Mth.clamp(s.inst.age(), 1, AURA_EVERY) : 1;
            if (!on) s.born = now();
            s.inst = in;
            s.end = Math.max(s.end, now() + in.duration);
            if (on) return;                                                     // it goes on: no second shake
        }
        OLD.onSpawn(in);
    }
    @Override public void onTick(VfxInstance in) {
        if (!KiVfx.solid()) { OLD.onTick(in); return; }
        if (in.age() + 1 >= in.duration) SLOTS.values().removeIf(s -> s.inst == in && s.end <= now() + 1);   // a short one that ends first must not wake the longer one it replaced
    }

    /** Keeps the aura of a creature burning from the client's own side (a transformed Saiyan: no packet). False: the caller draws the old one. */
    public static boolean keepAura(LivingEntity e, int rgb, int flags) {
        if (!KiVfx.solid() || Minecraft.getInstance().options.particles().get() == ParticleStatus.MINIMAL) return false;
        Slot s = SLOTS.get(key(VfxShape.KI3_AURA, e.getId()));
        int argb = 0xFF000000 | rgb;
        if (s == null || s.inst == null || s.inst.done() || s.inst.age() >= AURA_EVERY || s.inst.color != argb || s.inst.power != 1 + flags)
            VfxManager.get().spawn(new VfxPayload(VfxShape.KI3_AURA.ordinal(), e.position(), e.position(), argb, AURA_TICKS, 1 + flags, e.getId(), 0L));
        return true;
    }

    /** How much detail an effect keeps at a distance. */
    private static float near(double d) { return d < 24 ? 1 : d < 48 ? .5f : .3f; }

    private interface Path { Vector3f at(float t); }
    private interface Width { float at(float t); }
    private VfxInstance in;
    private VfxRenderContext ctx;
    private VfxVertexBuffer buf;
    /** age = the clock of the picture; left = ticks until it ends; det = the detail of this one, 1 = full. */
    private float age, D, left, det;
    private int pal, col;
    private long seed;
    private boolean own;
    private static int auraFrame, auras;

    /** The points of one drawing: used again from the start every time. */
    private static Vector3f[] pool = new Vector3f[0];
    private static int used;

    // ================================================================ small maths
    private static float cl(float x) { return Mth.clamp(x, 0, 1); }
    private static float sm(float x) { x = cl(x); return x * x * (3 - 2 * x); }
    private static float cub(float x) { return VfxAnim.easeOutCubic(cl(x)); }
    private static float back(float x) { return x <= 0 ? 0 : VfxAnim.easeOutBack(cl(x)); }
    private static Vector3f v(Vector3f a) { return v(a.x, a.y, a.z); }
    private static Vector3f v(float x, float y, float z) {
        if (used == pool.length) { int n = pool.length; pool = Arrays.copyOf(pool, n + 4096); for (int i = n; i < pool.length; i++) pool[i] = new Vector3f(); }
        return pool[used++].set(x, y, z);
    }
    private static Vector3f mix(Vector3f a, Vector3f b, float t) { return v(a).lerp(b, t); }
    private int part(int full, int min) { return Math.max(min, Math.round(full * det)); }
    private static int al(int c, float k) { return VfxVertexBuffer.withAlpha(c, cl(k)); }
    private float h(int k, int salt) { return ElementFx.hash(seed, k, salt); }
    private static Vector3f side(Vector3f t) { return v(t).cross(Math.abs(t.y) > .9f * t.length() ? v(1, 0, 0) : UP).normalize(); }

    /** The palette nearest to a ki colour. */
    static int palette(int rgb) {
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255, hi = Math.max(r, Math.max(g, b)), lo = Math.min(r, Math.min(g, b));
        if (hi - lo < 46) return SILVER;
        if (b >= r && b >= g) return r > g + 24 ? PURPLE : g > 200 && r < 90 ? CYAN : BLUE;
        if (r >= g) return b > g + 30 ? GODRED : g > r * .62f ? GOLD : RED;
        return CYAN;
    }

    // ================================================================ solid pieces
    /** One face. in = a point inside the piece (faces that look away are skipped), null = seen from both sides. lit = how much the side of the face matters (energy lights itself). */
    private void face(ResourceLocation tex, int p, Vector3f a, Vector3f b, Vector3f c, Vector3f d, Vector3f in, float u0, float v0, float u1, float v1, float shade, float lit) {
        float ex = c.x - a.x, ey = c.y - a.y, ez = c.z - a.z, fx = d.x - b.x, fy = d.y - b.y, fz = d.z - b.z;
        float nx = ey * fz - ez * fy, ny = ez * fx - ex * fz, nz = ex * fy - ey * fx, l = Mth.sqrt(nx * nx + ny * ny + nz * nz);
        if (l < 1e-7f) return;
        float mx = (a.x + b.x + c.x + d.x) / 4, my = (a.y + b.y + c.y + d.y) / 4, mz = (a.z + b.z + c.z + d.z) / 4;
        float s = in == null ? -(nx * mx + ny * my + nz * mz) : nx * (mx - in.x) + ny * (my - in.y) + nz * (mz - in.z);
        if (s < 0) { nx = -nx; ny = -ny; nz = -nz; }
        if (in != null && nx * mx + ny * my + nz * mz > 0) return;
        float sun = (nx * .38f + ny * .82f + nz * .42f) / l, k = shade * (1 - lit * (.34f - .34f * sun));
        int g = Mth.clamp((int) (255 * k), 0, 255), argb = 0xFF000000 | g << 16 | g << 8 | g;
        final float e = .03f;
        buf.quad(tex, VfxBlend.SOLID, a, b, c, d, (p + Mth.lerp(u0, e, 1 - e)) / 8, v0, (p + Mth.lerp(u1, e, 1 - e)) / 8, v1, argb, argb);
    }

    /** How much a point of a round thing is seen from the side: 0 = it faces the eye, 1 = its edge. */
    private static float rim(Vector3f p, Vector3f n) { float l = p.length() * n.length(); return l < 1e-6f ? 0 : 1 - Math.abs(p.dot(n)) / l; }
    /** The colour of solid energy: a white heart, the ki colour, a deep edge. */
    private int hot(float rim) { int deep = VfxVertexBuffer.lerpColor(col, 0xFF000000, .30f); return rim < .22f ? WHITE : rim < .62f ? VfxVertexBuffer.lerpColor(WHITE, col, (rim - .22f) / .40f) : VfxVertexBuffer.lerpColor(col, deep, (rim - .62f) / .38f); }
    private void put(ResourceLocation tex, VfxBlend bl, Vector3f a, Vector3f b, Vector3f c, Vector3f d, int p, float u0, float v0, float u1, float v1, int c0, int c1, int c2, int c3) {
        final float e = .03f; buf.quad(tex, bl, a, b, c, d, (p + Mth.lerp(u0, e, 1 - e)) / 8, v0, (p + Mth.lerp(u1, e, 1 - e)) / 8, v1, c0, c1, c2, c3);
    }
    /** A round pipe of energy. */
    private void energy(Path f, int n, int s, Width w, float vPer, float vOff) {
        Vector3f[] c = new Vector3f[n + 1]; Vector3f[][] q = new Vector3f[n + 1][s]; int[][] k = new int[n + 1][s]; for (int i = 0; i <= n; i++) c[i] = f.at((float) i / n);
        for (int i = 0; i <= n; i++) { Vector3f t = v(c[Math.min(n, i + 1)]).sub(c[Math.max(0, i - 1)]).normalize(), x = side(t), y = v(t).cross(x); float r = w.at((float) i / n);
            for (int j = 0; j < s; j++) { float a = j * Mth.TWO_PI / s; Vector3f o = v(x).mul(Mth.cos(a)).fma(Mth.sin(a), y); q[i][j] = v(c[i]).fma(r, o); Vector3f e = v(q[i][j]).fma(-q[i][j].dot(t), t); k[i][j] = hot(rim(e, o)); } }
        float run = vOff;
        for (int i = 0; i < n; i++) { float v1 = run + c[i].distance(c[i + 1]) * vPer;
            for (int j = 0; j < s; j++) { int m = (j + 1) % s; Vector3f mid = mix(c[i], c[i + 1], .5f), fc = mix(q[i][j], q[i + 1][m], .5f); if (v(fc).sub(mid).dot(fc) > 0) continue; put(FLOW, VfxBlend.SOLID, q[i][j], q[i][m], q[i + 1][m], q[i + 1][j], SILVER, (j % 2) * .5f, run, (j % 2) * .5f + .5f, v1, k[i][j], k[i][m], k[i + 1][m], k[i + 1][j]); }
            run = v1; }
    }
    /** A ball of energy: the skin boils and flows. */
    private void orb(Vector3f c, float r, int n, float spin, float tilt, float bump) {
        if (r < .02f) return; float cs = Mth.cos(spin), sn = Mth.sin(spin), ct = Mth.cos(tilt), st = Mth.sin(tilt); Vector3f[][] q = new Vector3f[n + 1][n + 1]; int[][] k = new int[n + 1][n + 1];
        for (int f = 0; f < 6; f++) {
            for (int i = 0; i <= n; i++) for (int j = 0; j <= n; j++) { float a = Mth.sin((i * 2f / n - 1) * .7854f) * 1.4142f, b = Mth.sin((j * 2f / n - 1) * .7854f) * 1.4142f;
                Vector3f d = switch (f) { case 0 -> v(1, a, b); case 1 -> v(-1, a, -b); case 2 -> v(a, 1, b); case 3 -> v(a, -1, -b); case 4 -> v(-a, b, 1); default -> v(a, b, -1); }; d.normalize();
                float g = Mth.sin(d.x * 5 + age * .5f) * Mth.sin(d.y * 6 - age * .37f) * Mth.sin(d.z * 5 + 1), x = d.x * cs + d.z * sn, z = -d.x * sn + d.z * cs, y = d.y * ct - z * st; z = d.y * st + z * ct;
                Vector3f o = v(x, y, z); q[i][j] = v(c).fma(r * (1 + bump * g), o); k[i][j] = hot(cl(rim(q[i][j], o) + .30f * g)); }
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) { Vector3f fc = mix(q[i][j], q[i + 1][j + 1], .5f); if (v(fc).sub(c).dot(fc) > 0) continue; put(CORE, VfxBlend.SOLID, q[i][j], q[i + 1][j], q[i + 1][j + 1], q[i][j + 1], SILVER, (float) i / n, (float) j / n + age * .02f, (i + 1f) / n, (j + 1f) / n + age * .02f, k[i][j], k[i + 1][j], k[i + 1][j + 1], k[i][j + 1]); }
        }
    }
    /** Where the skin of an aura is: t from the feet (0) to its point (1), a round the body. */
    private Vector3f skin(Vector3f F, float H, float R, float t, float a) {
        float pr = t < .30f ? .66f + 1.13f * t : (float) Math.pow(Math.max(0, 1 - (t - .30f) / .70f), .62f), sw = t * t;
        return v(F).add(Mth.cos(a) * R * pr + .13f * sw * Mth.sin(age * .31f + t * 3), H * t, Mth.sin(a) * R * pr + .13f * sw * Mth.cos(age * .27f + t * 3));
    }
    /** The body of light of an aura: you look through its middle and see its edge, from every side. */
    private void shell(Vector3f F, float H, float R, int n, int s, float speed, float k, int argb, VfxBlend bl) {
        Vector3f[][] q = new Vector3f[n + 1][s]; int[][] c = new int[n + 1][s];
        for (int i = 0; i <= n; i++) for (int j = 0; j < s; j++) { float t = (float) i / n, a = j * Mth.TWO_PI / s, e; q[i][j] = skin(F, H, R, t, a); e = rim(v(q[i][j].x, 0, q[i][j].z), v(Mth.cos(a), 0, Mth.sin(a))); c[i][j] = al(argb, k * (.12f + .88f * e * e) * (1 - .75f * t) * sm(t * 9 + .5f)); }
        for (int i = 0; i < n; i++) for (int j = 0; j < s; j++) { int m = (j + 1) % s; put(FLOW, bl, q[i][j], q[i][m], q[i + 1][m], q[i + 1][j], SILVER, (j % 2) * .5f, i * .2f - age * speed, (j % 2) * .5f + .5f, (i + 1) * .2f - age * speed, c[i][j], c[i][m], c[i + 1][m], c[i + 1][j]); }
    }
    /** The flames of an aura: tongues that climb its skin, bend out and tear off. They are strong at its edge and thin in front of the fighter, so you still see him. */
    private void licks(Vector3f F, float H, float R, int count, float speed, float size, float k, int argb) {
        final int n = 5; Vector3f[] c = new Vector3f[n + 1]; int deep = VfxVertexBuffer.lerpColor(argb, 0xFF000000, .16f), light = VfxVertexBuffer.lerpColor(argb, WHITE, .72f);
        for (int i = 0; i < count; i++) {
            float life = Mth.frac(age * speed + i * .754878f), a = i * 3.580412f + h(i, 41) * .4f + .25f * Mth.sin(age * .1f + i), t0 = .01f + .74f * life, len = (.26f + .16f * h(i, 43)) * size, big = sm(life * 5) * sm((1 - life) * 3.2f); if (big < .04f) continue;
            Vector3f o = v(Mth.cos(a), 0, Mth.sin(a)), sd = v(-o.z, 0, o.x); float bend = (.10f + .22f * h(i, 44)) * size, curl = (h(i, 45) - .5f) * .30f;
            for (int j = 0; j <= n; j++) { float u = (float) j / n; c[j] = skin(F, H, R, Math.min(1, t0 + len * u), a + curl * u * u).fma(bend * (u * u - .15f), o).add(0, H * Math.max(0, t0 + len * u - 1), 0); }
            float e = rim(v(c[1].x, 0, c[1].z), o), w = .30f * size * big * (1 - .45f * t0), alpha = k * (.05f + .95f * sm(e * 1.25f)) * Math.min(1, big * 1.4f); if (alpha < .03f) continue;
            Vector3f[] lo = null; for (int j = 0; j <= n; j++) { float u = (float) j / n, z = w * (u < .25f ? .45f + 2.2f * u : (float) Math.pow((1 - u) / .75f, 1.15f)); Vector3f[] q = {v(c[j]).fma(z, sd), v(c[j]).fma(z * .55f, o), v(c[j]).fma(-z, sd), v(c[j]).fma(-z * .55f, o)};
                if (lo != null) { float u0 = (j - 1f) / n; int k0 = al(VfxVertexBuffer.lerpColor(light, deep, u0), alpha * (.55f + .45f * u0)), k1 = al(VfxVertexBuffer.lerpColor(light, deep, u), alpha * (.55f + .45f * u));
                    for (int x = 0; x < 4; x++) { int m = (x + 1) % 4; Vector3f mid = mix(c[j - 1], c[j], .5f), fc = mix(lo[x], q[m], .5f); if (v(fc).sub(mid).dot(fc) > 0) continue; put(FLOW, VfxBlend.ALPHA, lo[x], lo[m], q[m], q[x], SILVER, (x % 2) * .5f, u0 - age * .07f, (x % 2) * .5f + .5f, u - age * .07f, k0, k0, k1, k1); } }
                lo = q; }
        }
    }

    /** A pipe with n steps and s sides along a path; roll = turn of the frame along it. */
    private void tube(ResourceLocation tex, int p, Path f, int n, int s, Width w, float roll, float vPer, float vOff, float shade, float lit) {
        Vector3f[] c = new Vector3f[n + 1];
        Vector3f[][] q = new Vector3f[n + 1][s];
        for (int i = 0; i <= n; i++) c[i] = f.at((float) i / n);
        Vector3f r = null;
        for (int i = 0; i <= n; i++) {
            Vector3f t = v(c[Math.min(n, i + 1)]).sub(c[Math.max(0, i - 1)]);
            if (t.lengthSquared() < 1e-9f) t.set(0, 1, 0);
            t.normalize();
            if (r == null) r = side(t); else { r.fma(-r.dot(t), t); if (r.lengthSquared() < 1e-6f) r = side(t); else r.normalize(); }
            Vector3f u = v(t).cross(r);
            float k = Math.max(0, w.at((float) i / n));
            for (int j = 0; j < s; j++) { float a = roll * i + j * Mth.TWO_PI / s; q[i][j] = v(c[i]).fma(k * Mth.cos(a), r).fma(k * Mth.sin(a), u); }
        }
        float run = vOff;
        for (int i = 0; i < n; i++) {
            Vector3f m = mix(c[i], c[i + 1], .5f);
            float v1 = run + c[i].distance(c[i + 1]) * vPer;
            for (int j = 0; j < s; j++) { int k = (j + 1) % s; face(tex, p, q[i][j], q[i][k], q[i + 1][k], q[i + 1][j], m, (j % 2) * .5f, run, (j % 2) * .5f + .5f, v1, shade, lit); }
            run = v1;
        }
    }

    /** A ball made of a rounded cube: n x n faces a side; it turns round the up axis. */
    private void ball(ResourceLocation tex, int p, Vector3f c, float r, int n, float spin, float tilt, float vOff, float shade, float lit, float bump) {
        if (r < .02f) return;
        float cs = Mth.cos(spin), sn = Mth.sin(spin), ct = Mth.cos(tilt), st = Mth.sin(tilt);
        for (int f = 0; f < 6; f++) {
            Vector3f[][] q = new Vector3f[n + 1][n + 1];
            for (int i = 0; i <= n; i++) for (int j = 0; j <= n; j++) {
                float a = Mth.sin((i * 2f / n - 1) * .7854f) * 1.4142f, b = Mth.sin((j * 2f / n - 1) * .7854f) * 1.4142f;
                Vector3f d = switch (f) { case 0 -> v(1, a, b); case 1 -> v(-1, a, -b); case 2 -> v(a, 1, b); case 3 -> v(a, -1, -b); case 4 -> v(-a, b, 1); default -> v(a, b, -1); };
                d.normalize();
                float k = r * (1 + bump * Mth.sin(d.x * 5 + age * .5f) * Mth.sin(d.y * 6 - age * .37f) * Mth.sin(d.z * 5 + 1));
                float x = d.x * cs + d.z * sn, z = -d.x * sn + d.z * cs, y = d.y * ct - z * st; z = d.y * st + z * ct;
                q[i][j] = v(c).add(x * k, y * k, z * k);
            }
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) face(tex, p, q[i][j], q[i + 1][j], q[i + 1][j + 1], q[i][j + 1], c, (float) i / n, vOff + (float) j / n, (i + 1f) / n, vOff + (j + 1f) / n, shade, lit);
        }
    }

    /** A tongue of flame: foot, tip, bend sideways; four sides, wide at a third of its length, pointed at the end. */
    private void flame(int p, Vector3f a, Vector3f tip, Vector3f bend, float w, int steps, float shade) {
        if (w < .015f || a.distanceSquared(tip) < .001f) return;
        tube(FLAME, p, t -> mix(a, tip, t).fma(4 * t * (1 - t) * .5f + t * t * .35f, bend), steps, 4, t -> w * (t < .3f ? .72f + .93f * t : (1 - t) * 1.43f), .22f, 0, 0, shade, .55f);
    }
    /** The colour of a flame at t from its foot: white, the ki colour, deep at the tip. */
    private int tint(int p, float t, float shade) { int c = p == pal ? col : p == RED ? 0xFFFF3420 : p == GOLD ? 0xFFFFC020 : 0xFFE8F0FF, d = VfxVertexBuffer.lerpColor(c, 0xFF000000, .38f); return VfxVertexBuffer.lerpColor(0xFF000000, t < .45f ? VfxVertexBuffer.lerpColor(WHITE, c, t / .45f) : VfxVertexBuffer.lerpColor(c, d, (t - .45f) / .55f), Math.min(1, shade)); }
    /** the same with the picture stretched once from foot to tip */
    private void tongue(int p, Vector3f a, Vector3f tip, Vector3f bend, float w, int n, float shade) {
        if (w < .015f) return;
        Vector3f[] c = new Vector3f[n + 1];
        for (int i = 0; i <= n; i++) { float t = (float) i / n; c[i] = mix(a, tip, t).fma(4 * t * (1 - t) * .5f + t * t * .35f, bend); }
        Vector3f d = v(tip).sub(a), r = side(d), u = v(d).normalize().cross(r);
        Vector3f[] lo = null;
        for (int i = 0; i <= n; i++) {
            float t = (float) i / n, k = w * (t < .3f ? .70f + t : (1 - t) * 1.43f);
            Vector3f[] q = {v(c[i]).fma(k, r), v(c[i]).fma(k, u), v(c[i]).fma(-k, r), v(c[i]).fma(-k, u)};
            if (lo != null) for (int j = 0; j < 4; j++) { int m = (j + 1) % 4; Vector3f mid = mix(c[i - 1], c[i], .5f), fc = mix(lo[j], q[m], .5f); if (v(fc).sub(mid).dot(fc) > 0) continue; float sh = shade * (j % 2 == 0 ? 1 : .86f); int a0 = tint(p, (i - 1f) / n, sh), a1 = tint(p, t, sh);
                put(FLOW, VfxBlend.SOLID, lo[j], lo[m], q[m], q[j], SILVER, (j % 2) * .5f, (i - 1f) / n - age * .09f, (j % 2) * .5f + .5f, t - age * .09f, a0, a0, a1, a1); }
            lo = q;
        }
    }
    /** A crystal of ki: eight sides. */
    private void shard(ResourceLocation tex, int p, Vector3f c, Vector3f ax, float len, float w, float shade) {
        if (len < .02f) return;
        Vector3f d = v(ax).normalize(), r = side(d), u = v(d).cross(r), a = v(c).fma(len, d), b = v(c).fma(-len, d);
        Vector3f[] q = {v(c).fma(w, r), v(c).fma(w, u), v(c).fma(-w, r), v(c).fma(-w, u)};
        for (int j = 0; j < 4; j++) { int m = (j + 1) % 4; face(tex, p, q[j], q[m], a, a, c, 0, 0, 1, 1, shade, .7f); face(tex, p, q[j], q[m], b, b, c, 0, 0, 1, 1, shade, .7f); }
    }
    /** A lightning bolt: a thin three-sided rod that jumps every other tick. */
    private void bolt(int p, Vector3f a, Vector3f b, float w, float jag, int n, int salt) {
        int t = (int) (age / 2);
        Vector3f d = v(b).sub(a), r = side(d), u = v(d).normalize().cross(r);
        tube(HOT, p, x -> { int i = Math.round(x * n); float k = i == 0 || i == n ? 0 : jag; return mix(a, b, x).fma(k * (h(i + t * 31, salt) * 2 - 1), r).fma(k * (h(i + t * 31, salt + 1) * 2 - 1), u); }, n, 3, x -> w * (1 - .7f * x), 0, 1, 0, 1, .15f);
    }
    private void slab(Vector3f c, Vector3f x, Vector3f y, Vector3f z, float shade) {
        Vector3f[] q = new Vector3f[8];
        for (int i = 0; i < 8; i++) q[i] = v(c).fma((i & 1) == 0 ? -1 : 1, x).fma((i & 2) == 0 ? -1 : 1, y).fma((i & 4) == 0 ? -1 : 1, z);
        int[][] f = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
        for (int[] g : f) face(ROCK, 0, q[g[0]], q[g[1]], q[g[2]], q[g[3]], c, 0, 0, 1, 1, shade, 1);
    }

    // ---------------------------------------------------------------- light (flat, see-through)
    private void glow(Vector3f c, float s, int argb, float k) { if (k > .01f) buf.billboard(ctx, GLOW, VfxBlend.ADD, c, s, 0, al(argb, k)); }
    private void star(Vector3f c, float s, float rot, int argb, float k) { if (k > .01f) buf.billboard(ctx, STAR, VfxBlend.ADD, c, s, rot, al(argb, k)); }
    private void ring(Vector3f c, Vector3f n, float r, float w, int argb, float k) { if (k > .01f && r > .05f) buf.ring(RING, VfxBlend.ADD, VfxPose.facing(c, n), Math.max(0, r - w), r, 24, 4, 0, al(argb, k)); }

    @Override
    public void render(VfxInstance inst, VfxRenderContext c, VfxVertexBuffer b) {
        if (!KiVfx.solid()) { if (inst.shape != VfxShape.KI_BLAST || inst.power < 12) OLD.render(inst, c, b); return; }
        VfxPayload p = inst.payload;
        if (p.followEntity() >= 0 && Float.isNaN(inst.followYaw(c))) return;                 // the followed creature is gone: the effect ends with it
        Slot s = live(inst);
        if (s != null && s.inst != inst) return;                                             // a newer one goes on for it
        used = 0;
        in = inst; ctx = c; buf = b; age = inst.ageTicks(c.partialTick); D = Math.max(4, inst.duration); left = inst.duration - age; col = 0xFF000000 | inst.color; pal = palette(col); seed = inst.seed;
        Vec3 feet = inst.shape == VfxShape.KI3_AURA && c.level.getEntity(p.followEntity()) instanceof LivingEntity e ? e.getPosition(c.partialTick) : null;   // not the packet's offset: it is wrong when he has just teleported
        Vector3f F = c.rel(feet != null ? feet : inst.from(c)), T = c.rel(inst.shape == VfxShape.KI_DRAGON ? p.to() : inst.to(c));       // the dragon leaves from the fist, wherever the foe is thrown
        float power = inst.power, dist = Math.min(F.length(), T.length());
        det = Math.min(1, c.detail) * near(dist - 2 * power);
        own = c.camera.getEntity().getId() == p.followEntity() && !c.camera.isDetached();
        if (s != null) {
            float u = s.prev == null ? 1 : cl(age / s.step);
            if (u < 1 && feet == null) { F = c.rel(s.prev.from(c)).lerp(F, u); T = c.rel(s.prev.to(c)).lerp(T, u); power = Mth.lerp(u, s.prev.power, power); }
            seed = p.followEntity() * 31L + inst.shape.ordinal();
            age = c.level.getGameTime() - s.born + c.partialTick;
        }
        switch (inst.shape) {
            case KI3_AURA -> { if (!own) aura(F, power); }
            case KI_CHARGE -> charge(F, power);
            case KI_BEAM -> beam(F, T, power);
            case KI_SPHERE -> sphere(F, T, power);
            case KI_DRAGON -> dragon(F, T, power);
            case KI_BLAST -> blast(F, T, power);
            case KI_BIND -> bind(F, power);
            case KI_SHOCKWAVE -> shock(F, power);
            default -> { }
        }
    }

    // ================================================================ the aura: F = the feet; power = 1 (+ 1 = lightning, + 2 = calm and tall like Ultra Instinct, + 4 = the red flames of Kaio-ken outside)
    private void aura(Vector3f F, float power) {
        int kind = Math.round(power) - 1;
        boolean electric = (kind & 1) != 0, calm = (kind & 2) != 0, kaio = (kind & 4) != 0;
        if (auraFrame != VfxManager.frame()) { auraFrame = VfxManager.frame(); auras = 0; }
        if (++auras > FULL_AURAS) det = Math.min(det, .35f);
        float k = sm(age / 5) * sm(left / 5), sp = calm ? .05f : .10f;
        glow(v(F).add(0, 1.0f, 0), 3.6f, col, .30f * k);
        ring(v(F).add(0, .05f, 0), UP, 1.0f + .12f * Mth.sin(age * .5f), .35f, col, .6f * k);
        float H = calm ? 3.4f : 2.95f, R = calm ? .84f : .92f;
        shell(v(F).add(0, -.05f, 0), H * .92f, R * .95f, part(9, 5), part(14, 8), sp, .55f * k, col, VfxBlend.ADD);
        licks(v(F).add(0, -.05f, 0), H, R, part(calm ? 34 : kaio ? 30 : 48, 12), sp * .36f, calm ? 1.05f : 1.3f, k, col);
        if (kaio) licks(v(F).add(0, -.05f, 0), H * 1.12f, R * 1.22f, part(26, 8), .045f, 1.35f, k, RED_KI);
        for (int i = 0; i < part(7, 2); i++) {                                         // sparks of flame that tear off and rise
            float ph = Mth.frac(age * sp * .8f + h(i, 11)), a = h(i, 12) * Mth.TWO_PI + ph;
            Vector3f d = v(Mth.cos(a), 0, Mth.sin(a)), p = v(F).fma(.72f - .3f * ph, d).add(0, .5f + 2.5f * ph, 0);
            shard(FLAME, pal, p, v(d.x * .2f, 1, d.z * .2f), .20f * sm(ph * 5) * (1 - ph) * k + .001f, .07f * (1 - ph) * k, 1.05f);
        }
        if (electric) for (int i = 0; i < part(4, 1); i++) {
            float a = h(i + (int) (age / 4) * 7, 20) * Mth.TWO_PI, y = .3f + 1.5f * h(i + (int) (age / 4) * 7, 21);
            Vector3f p = v(F).add(Mth.cos(a) * .62f, y, Mth.sin(a) * .62f), q = v(F).add(Mth.cos(a + .9f) * .95f, y + .75f, Mth.sin(a + .9f) * .95f);
            bolt(BLUE, p, q, .035f * k, .17f, 5, 30 + i);
        }
    }

    // ================================================================ the charge in the hands: power 0..1
    private void charge(Vector3f F, float power) {
        float g = cl(power), r = (.12f + .26f * g) * sm(age / 4) * sm(left / 4); if (r < .02f) return;
        orb(F, r, 3, age * .35f, .5f, .05f);
        for (int i = 0; i < part(10, 3); i++) {                                        // light is drawn in: shards fly to the hands
            float ph = Mth.frac(age * .07f + h(i, 1)), a = h(i, 2) * Mth.TWO_PI, e = h(i, 3) * 2 - 1;
            Vector3f d = v(Mth.cos(a), e, Mth.sin(a)).normalize();
            shard(FLOW, pal, v(F).fma(r + 1.5f * (1 - ph) * (1 - ph), d), d, .15f * sm(ph * 4) * (.4f + g), .035f, 1);
        }
        for (int j = 0; j < 2; j++) { float o = age * .45f + j * 1.57f; Vector3f n = v(Mth.cos(o), j == 0 ? .5f : -.6f, Mth.sin(o)).normalize(); hoop(F, n, r * 1.75f, .028f, 12); }
        for (int i = 0; i < 2; i++) { float a = h(i + (int) (age / 3) * 5, 5) * 6.28f; bolt(pal, F, v(F).add(Mth.cos(a) * .7f * (.4f + g), .5f * h(i + (int) (age / 3) * 5, 6), Mth.sin(a) * .7f * (.4f + g)), .025f, .12f, 4, 40 + i); }
        glow(F, r * 7.5f, col, .55f + .15f * Mth.sin(age));
        star(F, r * (5 + 2 * Mth.sin(age * 1.3f)), age * .1f, WHITE, .35f + .4f * g);
    }
    /** a solid hoop round a point */
    private void hoop(Vector3f c, Vector3f n, float r, float w, int seg) {
        VfxPose p = VfxPose.facing(c, n);
        tube(HOT, pal, t -> p.point(Mth.cos(t * Mth.TWO_PI) * r, Mth.sin(t * Mth.TWO_PI) * r), seg, 4, t -> w, 0, 1, 0, 1, .4f);
    }

    // ================================================================ the Kamehameha: power = half-width, + 10 = one thick strand (Special Beam Cannon), + 20 = three beams (Tri-Beam); a Kaio-ken red one is a blue beam in red flames
    private void beam(Vector3f a, Vector3f b, float power) {
        int rgb = col & 0xFFFFFF, style = (int) (power / 10); boolean kaio = rgb == 0xFF4060 || rgb == 0xE03020, eyes = !ctx.camera.isDetached() && a.length() < 2.2f; float w0 = power % 10 * (eyes ? .55f : .78f);
        if (kaio) { col = 0xFF5EC8FF; pal = BLUE; }
        Vector3f dir = v(b).sub(a); float len = dir.length(); if (len < .1f) return; dir.div(len);
        if (!eyes) { float ahead = Math.min(w0 * 1.3f * sm(left / 7), len * .3f); a = v(a).fma(ahead, dir); len -= ahead; }     // the ball sits in front of the hands, so he stays in sight
        final Vector3f from = a;
        float ext = cub(age / 5), out = sm(left / 7), w = w0 * (.25f + .75f * back(age / 4)) * out * (1 + .05f * Mth.sin(age * 2.1f)), L = len * ext;
        Vector3f head = v(from).fma(L, dir), x = side(dir), y = v(dir).cross(x);
        int n = Mth.clamp((int) (L / 1.1f), 3, 14);
        // the body: eight sides, swelling in waves that run to the end
        if (style == 2) for (int s = 0; s < 3; s++) { float q = s * Mth.TWO_PI / 3 + age * .06f; Vector3f o = v(x).mul(Mth.cos(q) * w * 1.1f).fma(Mth.sin(q) * w * 1.1f, y); energy(t -> v(from).add(o).fma(L * t, dir), n, 6, t -> w * .55f, .3f, -age * .34f); }
        else energy(t -> v(from).fma(L * t, dir), n, part(12, 6), t -> w * (1 + .10f * Mth.sin(t * L * 1.6f - age * 1.4f)) * (t < .08f ? .8f + 2.5f * t : 1), .30f, -age * .34f);
        // three strands wound round it
        for (int s = 0; s < (style == 1 ? 1 : 3); s++) { float o = s * Mth.TWO_PI / 3, th = style == 1 ? .30f : .11f;
            tube(FLOW, kaio ? RED : style == 1 ? pal : SILVER, t -> { float q = o + t * L * .85f - age * .55f, r = w * ((style == 1 ? 1.7f : 1.28f) + .10f * Mth.sin(t * 9 + age + o)); return v(from).fma(L * t, dir).fma(Mth.cos(q) * r, x).fma(Mth.sin(q) * r, y); }, n * 2, 4, t -> w * th * (1 - .3f * t), .3f, 1.1f, -age * .3f, .95f, .55f); }
        // the big ball at the hands with flames swept back
        float r = w * (eyes ? .8f : 1.62f);
        orb(from, r, 5, age * .3f, .4f, .06f);
        if (!eyes) for (int i = 0; i < 9; i++) { float q = i * Mth.TWO_PI / 9 + age * .16f; Vector3f d = v(x).mul(Mth.cos(q)).fma(Mth.sin(q), y);
            tongue(kaio ? RED : pal, v(from).fma(r * .80f, d).fma(.1f * r, dir), v(from).fma(r * (1.75f + .4f * Mth.sin(age * .9f + i * 2)), d).fma(-r * (.75f + .3f * Mth.sin(age * .7f + i)), dir), v(dir).mul(.45f * r), r * .22f * out, 3, 1); }
        // the head: a dome and a crown of flames that the wind lays back
        if (ext < .995f) { orb(head, w * 1.5f, 4, age * .3f, 0, .05f);
            for (int i = 0; i < 8; i++) { float q = i * Mth.TWO_PI / 8; Vector3f d = v(x).mul(Mth.cos(q)).fma(Mth.sin(q), y); tongue(pal, v(head).fma(w, d), v(head).fma(w * 1.9f, d).fma(-w * 2.6f, dir), v(d).mul(w * .3f), w * .30f, 3, 1); } }
        else {                                                                         // the hit: a flower of solid light and stones that fly
            float t = age - 5, o = sm(left / 8), g = back(t / 5);
            orb(b, w * 1.9f * g, 5, -age * .25f, .3f, .10f);
            for (int i = 0; i < part(14, 6); i++) { float q = i * 2.39996f + (int) (age / 3) * .6f, e = -.25f - .75f * h(i, 7); Vector3f d = v(x).mul(Mth.cos(q)).fma(Mth.sin(q), y).fma(e, dir).normalize();
                tongue(kaio && i % 2 == 0 ? RED : pal, v(b).fma(w * 1.2f * g, d), v(b).fma(w * (3.0f + 1.5f * h(i + (int) (age / 3), 8)) * g * o, d), v(0, .35f * w, 0), w * .42f * g * o, 3, 1); }
            for (int i = 0; i < 9; i++) { float ph = t / 16 - .05f * i; if (ph <= 0 || ph >= 1) continue; float q = h(i, 12) * 6.28f; Vector3f d = v(x).mul(Mth.cos(q)).fma(Mth.sin(q), y).fma(-.5f, dir);
                Vector3f p = v(b).fma(w * 1.4f + 3.4f * ph, d).add(0, 2.6f * ph - 5.2f * ph * ph, 0); float z = (.10f + .12f * h(i, 13)) * (1 - ph * .6f), c = age * .5f + i; slab(p, v(Mth.cos(c), .3f, Mth.sin(c)).mul(z), v(-.2f, 1, .1f).mul(z), v(-Mth.sin(c), .1f, Mth.cos(c)).mul(z), 1); }
            star(b, w * (6 + Mth.sin(age * 1.9f)), age * .2f, VfxVertexBuffer.whiten(col, .5f), .8f * o); glow(b, w * 9, col, .6f * o);
            ring(b, v(dir).negate(), w * (2 + .55f * t), w * .8f, col, 1 - t / 14);
        }
        buf.beam(ctx, GLOW, VfxBlend.ADD, a, head, w * 4.6f, w * 4.6f, 1, .5f, al(col, .30f * out), al(col, .30f * out));
        glow(a, r * 5.2f, col, .55f * out); star(a, r * 4.4f, age * .15f, WHITE, .6f * out);
    }

    // ================================================================ the Spirit Bomb: F = its middle, power = radius; T away from F = it flies there
    private void sphere(Vector3f F, Vector3f T, float R) {
        boolean fly = in.payload.from().distanceToSqr(in.payload.to()) > .25; float t = cl(1 - left / D), r = fly ? R : R * sm(age / 5) * sm(left / 4); if (r < .02f) return;
        Vector3f c = fly ? mix(F, T, t) : F;
        if (R < SMALL) { orb(c, r, 3, age * .1f, .4f, .06f); hoop(c, v(Mth.cos(age * .2f), 1.2f, Mth.sin(age * .2f)).normalize(), r * 1.5f, .025f, 10); glow(c, r * 6, col, .55f + .2f * Mth.sin(age * .5f)); return; }
        glow(c, r * 4.4f, col, .50f);
        orb(c, r, part(9, 5), age * .035f, .35f, .02f);
        for (int i = 0; i < part(7, 2); i++) {                                                  // arcs of energy that rise from its skin and dive back
            float a = h(i, 1) * 6.28f + age * .03f, e = h(i, 2) * 2.4f - 1.2f, ph = Mth.frac(age * .03f + h(i, 3)), lift = .34f * Mth.sin(ph * Mth.PI), span = .55f + .3f * h(i, 4);
            Vector3f d = v(Mth.cos(a) * Mth.cos(e), Mth.sin(e), Mth.sin(a) * Mth.cos(e)), s = side(d).rotateAxis(h(i, 5) * 6.28f, d.x, d.y, d.z);
            tube(HOT, pal, x -> { float q = (x - .5f) * 2 * span; return v(c).fma(r * (.97f + lift * Mth.sin(x * Mth.PI)) * Mth.cos(q), d).fma(r * (.97f + lift * Mth.sin(x * Mth.PI)) * Mth.sin(q), s); }, 7, 4, x -> r * .035f * (.3f + Mth.sin(x * Mth.PI)), .2f, .5f, -age * .1f, 1, .4f);
        }
        if (!fly) for (int i = 0; i < part(26, 6); i++) {                                       // everyone's energy comes: wisps with tails
            float ph = Mth.frac(age * .022f + h(i, 11)), a = h(i, 12) * 6.28f + ph * 1.1f, y = -1.15f * r - (.4f + 2.6f * h(i, 13)) * (1 - ph) * 1.4f, q = r * (1.0f + (1.4f + 2.2f * h(i, 14)) * (1 - ph) * (1 - ph));
            Vector3f p = v(c).add(Mth.cos(a) * q, Mth.lerp(ph * ph, y, .5f * r * (h(i, 15) * 2 - 1)), Mth.sin(a) * q), d = v(c).sub(p); float z = sm(ph * 6) * sm((1 - ph) * 5) * (.6f + .7f * h(i, 16)) * (.5f + .18f * r);
            d.normalize(); shard(HOT, pal, p, d, .13f * z, .075f * z, 1); tongue(pal, p, v(p).fma(-.75f * z, d), v(0, -.12f * z, 0), .06f * z, 2, 1); if (i % 3 == 0) glow(p, .8f * z, col, .5f);
        }
        else for (int i = 0; i < 12; i++) { Vector3f d = v(T).sub(F).normalize(), x = side(d), y = v(d).cross(x); float q = i * Mth.TWO_PI / 12 + age * .05f; Vector3f o = v(x).mul(Mth.cos(q)).fma(Mth.sin(q), y);
            tongue(pal, v(c).fma(r * .86f, o).fma(-.3f * r, d), v(c).fma(r * .9f, o).fma(-r * (1.9f + .5f * Mth.sin(age * .8f + i * 2)), d), v(o).mul(.3f * r), r * .20f, 4, 1); }
        for (int i = 0; i < 3; i++) { int s = i + (int) (age / 5) * 3; float a = h(s, 21) * 6.28f, e = h(s, 22) * 2 - 1; Vector3f d = v(Mth.cos(a), e, Mth.sin(a)).normalize(); bolt(pal, v(c).fma(r * .98f, d), v(c).fma(r * 1.5f, v(d).add(.3f, .2f, 0).normalize()), .03f + .02f * r, .22f * r, 5, 50 + i); }
    }

    // ================================================================ Dragon Fist: T = the foe's feet, F = the fist (the same point: the dragon comes from the side); power = the foe's height
    private void dragon(Vector3f feet, Vector3f fist, float power) {
        final Vector3f T = v(feet).add(0, .55f * power, 0), F = fist.distanceSquared(feet) > 1 ? fist : v(T).add(4 * Mth.cos(h(1, 1) * 6.28f), .4f, 4 * Mth.sin(h(1, 1) * 6.28f)); float s = Mth.clamp(.8f * power, 1, 2.4f);
        Vector3f dir = v(T).sub(F); dir.y = 0; float dist = Math.max(1, dir.length()); dir.div(dist); Vector3f x = v(dir).cross(UP).normalize();
        float go = cl(age / (D - 8)), lead = 1.34f * sm(go * .55f + .45f * go), out = sm(left / 6); s *= out; if (s < .03f) return;
        // the flight: out of the fist, through the foe, one great coil round it, then up to the sky
        Path way = t -> { if (t < .42f) { float u = t / .42f; return mix(F, T, u).fma(.35f * Mth.sin(u * 7), x).add(0, .35f * Mth.sin(u * 5), 0); }
            float u = (t - .42f) / .92f, a = u * 8.2f, r = 2.3f * sm(u * 4) * (1 - .35f * u); return v(T).fma(r * Mth.sin(a), dir).fma(r * (1 - Mth.cos(a)) * .9f, x).add(0, 5.4f * u * u + .8f * u, 0); };
        float tail = Math.max(0, lead - .74f); int n = part(30, 14); final float S = s, l0 = tail, l1 = lead; int g = pal == GOLD ? DRAGON : pal; skin = g;
        Width fat = t -> S * .34f * (t < .55f ? .12f + 1.6f * t : 1 - .35f * sm((t - .85f) / .15f));
        if (l1 - l0 < .03f) return;
        tube(SCALE, g, t -> way.at(Mth.lerp(t, l0, l1)), n, 6, fat, 0, .9f, -age * .02f, 1.02f, .8f);
        for (int i = 2; i < n; i += 1) {                                                // the comb on its back
            float t = (float) i / n; Vector3f p = way.at(Mth.lerp(t, l0, l1)), q = way.at(Mth.lerp(t + .02f, l0, l1)), d = v(q).sub(p).normalize(), up = v(UP).fma(-d.y, d); if (up.lengthSquared() < .01f) up = side(d); up.normalize(); float f = fat.at(t);
            shard(FLAME, GOLD, v(p).fma(f * 1.12f, up).fma(-f * .25f, d), v(up).fma(-.8f, d), f * .72f, f * .22f, 1); }
        for (int k = 0; k < 2; k++) { float t = k == 0 ? .82f : .46f; Vector3f p = way.at(Mth.lerp(t, l0, l1)), q = way.at(Mth.lerp(t + .02f, l0, l1)), d = v(q).sub(p).normalize(), r = side(d); float f = fat.at(t);      // four legs with claws
            for (int m = -1; m < 2; m += 2) { Vector3f knee = v(p).fma(m * f * 2.1f, r).fma(-f * .5f, d).add(0, -f * .5f, 0), foot = v(knee).fma(f * 1.5f, d).add(0, -f * .8f + f * .4f * Mth.sin(age * .6f + m), 0);
                tube(SCALE, g, u -> u < .5f ? mix(p, knee, u * 2) : mix(knee, foot, u * 2 - 1), 4, 4, u -> f * (.42f - .16f * u), 0, .8f, 0, .95f, .85f);
                for (int c = -1; c < 2; c++) shard(HOT, GOLD, v(foot).fma(f * .25f, d).fma(c * f * .28f, r), v(d).fma(c * .4f, r).add(0, -.35f, 0), f * .42f, f * .10f, 1); } }
        head(way.at(l1), v(way.at(l1)).sub(way.at(l1 - .02f)).normalize(), s * .40f, .55f + .45f * Mth.sin(age * .5f));
        glow(way.at(l1), s * 4.6f, 0xFFFFC040, .55f); for (int i = 0; i < 5; i++) glow(way.at(Mth.lerp(i / 5f, l0, l1)), s * 2.8f, 0xFFFFA020, .28f);
        for (int i = 0; i < 14; i++) { float ph = Mth.frac(age * .06f + h(i, 3)), t = h(i, 4); Vector3f p = way.at(Mth.lerp(t, l0, l1)); p.add((h(i, 5) - .5f) * 1.6f, ph * 1.3f, (h(i, 6) - .5f) * 1.6f); shard(FLAME, GOLD, p, UP, .16f * (1 - ph) * s, .05f * (1 - ph), 1); }
        float hit = age - .42f / 1.34f * (D - 8) * 1.0f; if (hit > 0 && hit < 10) { float o = 1 - hit / 10; star(T, 5.5f * (.6f + .4f * cub(hit / 4)), .3f, 0xFFFFF0B0, o); ring(T, v(dir).negate(), 1 + 3.5f * cub(hit / 9), 1, 0xFFFFC040, o); }
    }
    private int skin = DRAGON;
    /** The head of a dragon: snout, open jaw, brow, eyes, horns, mane, whiskers. z = where it looks. */
    private void head(Vector3f c, Vector3f z, float s, float open) {
        Vector3f x = side(z), y = v(x).cross(z).normalize(); if (y.y < 0) { y.negate(); x.negate(); }
        final Vector3f X = x, Y = y;
        prism(c, x, y, z, s, -1.0f, .55f, .95f, .80f, .75f, .62f, 0, .05f);                                    // skull
        prism(c, x, y, z, s, .45f, 2.05f, .62f, .40f, .42f, .26f, .12f, .0f);                                  // upper jaw
        Vector3f jz = v(z).mul(Mth.cos(.55f * open)).fma(-Mth.sin(.55f * open), y), jy = v(x).cross(jz).normalize(); if (jy.dot(y) < 0) jy.negate();
        prism(v(c).fma(-.42f * s, y), x, jy, jz, s, .2f, 1.8f, .50f, .32f, .20f, .14f, 0, 0);                  // lower jaw
        for (int mm = -1; mm < 2; mm += 2) { final int m = mm;
            for (int i = 0; i < 4; i++) { shard(HOT, SILVER, v(c).fma(s * (.75f + .36f * i), z).fma(m * s * (.46f - .05f * i), x).fma(-.26f * s, y), v(y).negate(), s * (i == 3 ? .36f : .24f), s * .09f, 1); }      // teeth
            shard(HOT, RED, v(c).fma(.42f * s, z).fma(m * .74f * s, x).fma(.42f * s, y), z, s * .26f, s * .15f, 1.1f);                                                                              // eye
            shard(SCALE, skin, v(c).fma(.40f * s, z).fma(m * .60f * s, x).fma(.74f * s, y), v(z).fma(.25f, y), s * .55f, s * .20f, .85f);                                                          // brow
            Vector3f h0 = v(c).fma(-.45f * s, z).fma(m * .45f * s, x).fma(.65f * s, y), h1 = v(h0).fma(-1.9f * s, z).fma(m * .55f * s, x).fma(1.5f * s, y);
            tube(HOT, SILVER, t -> mix(h0, h1, t).fma(.5f * s * Mth.sin(t * 3.1f), Y), 5, 4, t -> s * .19f * (1 - .85f * t), .2f, .6f, 0, .92f, .8f);                                              // horn
            Vector3f w0 = v(c).fma(1.85f * s, z).fma(m * .38f * s, x).fma(.12f * s, y);
            tube(HOT, GOLD, t -> v(w0).fma(m * s * (1.5f * t), X).fma(-s * 2.6f * t * t, z).fma(s * .45f * Mth.sin(t * 5 - age * .5f), Y), 7, 3, t -> s * .07f * (1 - .7f * t), 0, .6f, 0, 1, .5f);      // whisker
            for (int i = 0; i < 4; i++) { Vector3f a = v(c).fma(-.8f * s, z).fma(m * s * (.30f + .22f * i), x).fma(s * (.62f - .38f * i), y); tongue(GOLD, a, v(a).fma(-1.5f * s, z).fma(m * .75f * s, x).fma(s * (.55f - .3f * i), y), v(y).mul(.3f * s), s * .24f, 3, 1); }      // mane
        }
    }
    /** a box from z0 to z1 whose front is smaller */
    private void prism(Vector3f c, Vector3f x, Vector3f y, Vector3f z, float s, float z0, float z1, float w0, float w1, float h0, float h1, float drop, float lift) {
        Vector3f a = v(c).fma(z0 * s, z).fma(lift * s, y), b = v(c).fma(z1 * s, z).fma(-drop * s, y), m = mix(a, b, .5f); Vector3f[] p = new Vector3f[4], q = new Vector3f[4];
        for (int i = 0; i < 4; i++) { float sx = i == 0 || i == 3 ? -1 : 1, sy = i < 2 ? -1 : 1; p[i] = v(a).fma(sx * w0 * s, x).fma(sy * h0 * s, y); q[i] = v(b).fma(sx * w1 * s, x).fma(sy * h1 * s, y); }
        for (int i = 0; i < 4; i++) { int k = (i + 1) % 4; face(SCALE, skin, p[i], p[k], q[k], q[i], m, 0, 0, 1, (z1 - z0) * .5f, 1.04f, .85f); }
        face(SCALE, skin, p[0], p[1], p[2], p[3], m, 0, 0, 1, 1, 1, .85f); face(SCALE, skin, q[0], q[1], q[2], q[3], m, 0, 0, 1, 1, 1.05f, .85f);
    }

    // ================================================================ ki blasts: power = how many orbs fly F -> T (1-8); 10 = a disc, 11 = a disc that comes back, 12 = the disc held up, 13 = Solar Flare; F = T: a hit
    private void blast(Vector3f F, Vector3f T, float power) {
        if (power >= 13) { flare(F); return; }
        if (power >= 10) { disc(F, T, (int) power); return; }
        float len = F.distance(T); if (len < .3f) { pop(F, age / D, 1.2f); return; }
        int n = Mth.clamp(Math.round(power), 1, 8); float travel = Mth.clamp(len / 6, 2, 6), spread = n > 1 ? Math.min(1.4f, .1f * len) : 0;
        if (age < 3) star(F, 1.1f, age * .4f, col, 1 - age / 3);
        for (int i = 0; i < n; i++) { float t = (age - i * 1.2f) / travel; if (t < 0) continue;
            Vector3f end = i == 0 ? T : v(T).add((h(i, 1) * 2 - 1) * spread, (h(i, 2) * 2 - 1) * spread * .6f, (h(i, 3) * 2 - 1) * spread);
            if (t > 1) { pop(end, (t - 1) * travel / 6, .8f); continue; }
            Vector3f p = mix(F, end, t), d = v(end).sub(F).normalize(); orb(p, .19f, 2, age * .5f + i, .4f, 0); tongue(pal, v(p).fma(-.10f, d), v(p).fma(-Math.min(1.3f, len * t), d), v(0, .06f, 0), .15f, 3, 1); glow(p, 1.3f, col, .6f); }
    }
    /** Something of ki breaks: splinters fly, a flash. t = 0..1 */
    private void pop(Vector3f c, float t, float s) {
        if (t < 0 || t >= 1) return; float o = 1 - t, g = cub(t);
        for (int i = 0; i < part(9, 4); i++) { float a = i * 2.39996f, y = 1 - 2 * (i + .5f) / 9, q = Mth.sqrt(1 - y * y); Vector3f d = v(q * Mth.cos(a), y, q * Mth.sin(a)); shard(FLOW, pal, v(c).fma(s * (.25f + .9f * g), d), d, .30f * s * o, .07f * s * o, 1); }
        orb(c, .28f * s * o, 2, age * .3f, 0, 0); star(c, s * (1.2f + 1.6f * g), .4f, WHITE, o); glow(c, s * 2.6f, col, .7f * o);
    }

    /** The Destructo Disc: a saw of ki with a thick middle. */
    private void disc(Vector3f F, Vector3f T, int mode) {
        float t = cl(1 - left / D), k = mode == 11 ? (t < .5f ? t * 2 : 2 - t * 2) : t, g = mode == 12 ? sm(age / D) : back(age / 4) * (mode == 11 ? 1 : sm(left / 3)), r = .95f * g;
        if (r < .05f) return;
        Vector3f c = mode == 12 ? F : mix(F, T, mode == 11 ? 1 - (1 - k) * (1 - k) : k), n = v(.10f * Mth.sin(age * .4f), 1, .10f * Mth.cos(age * .4f)).normalize(); VfxPose p = VfxPose.facing(c, n);
        float spin = age * .95f; Vector3f up = v(c).fma(.13f * g, n), dn = v(c).fma(-.13f * g, n); int N = 16;
        for (int i = 0; i < N; i++) { float a = spin + i * Mth.TWO_PI / N, b = spin + (i + 1) * Mth.TWO_PI / N, m = a + .16f; Vector3f q0 = p.point(Mth.cos(a) * r * .82f, Mth.sin(a) * r * .82f), q1 = p.point(Mth.cos(b) * r * .82f, Mth.sin(b) * r * .82f), tip = p.point(Mth.cos(m + .38f) * r * 1.16f, Mth.sin(m + .38f) * r * 1.16f);
            face(FLOW, pal, q0, q1, up, up, c, 0, 0, 1, 1, 1.05f, .5f); face(FLOW, pal, q0, q1, dn, dn, c, 0, 0, 1, 1, .85f, .5f); face(HOT, pal, q0, q1, tip, tip, null, 0, 0, 1, 1, 1, .2f); }
        glow(c, r * 3.4f, col, .5f); star(c, r * 1.8f, age * .2f, WHITE, .35f);
        if (mode != 12 && k > .02f) { Vector3f d = v(T).sub(F).normalize(), x = side(d); if (t > .5f && mode == 11) d.negate(); for (int m = -1; m < 2; m++) tongue(pal, v(c).fma(m * r * .7f, x).fma(-.3f * r, d), v(c).fma(m * r * .6f, x).fma(-r * (2.4f + .4f * Mth.sin(age + m)), d), v(0, .1f, 0), .10f, 3, 1); }
    }

    /** Solar Flare: a small sun at his brow, its rays shoot out. */
    private void flare(Vector3f c) {
        float t = age / D, g = back(age / 5), o = 1 - t; orb(c, .75f * g * sm(o * 1.6f), 5, age * .1f, .3f, .05f);
        for (int i = 0; i < 26; i++) { float a = i * 2.39996f, y = 1 - 2 * (i + .5f) / 26, q = Mth.sqrt(1 - y * y); Vector3f d = v(q * Mth.cos(a), y, q * Mth.sin(a)); float l = (1.6f + 2.6f * h(i, 1)) * g * sm(o * 1.3f); shard(HOT, GOLD, v(c).fma(.6f * g + l + 2.5f * t, d), d, l, .10f * o + .02f, 1.1f); }
        star(c, 13 * g, age * .05f, WHITE, sm(o * 1.5f)); star(c, 8 * g, -age * .08f, 0xFFFFF0B0, sm(o * 1.5f)); glow(c, 16 * g, 0xFFFFF6D0, sm(o * 1.4f)); ring(c, v(c).negate().normalize(), 12 * cub(t), 1.6f, 0xFFFFF6D0, o);
    }

    // ================================================================ God Bind: F = the feet of the held one, power = its height
    private void bind(Vector3f F, float height) {
        float o = sm(left / 5);
        for (int i = 0; i < 3; i++) { float g = cl((age - i * 3) / 6); if (g <= 0) continue; float y = height * (.22f + .28f * i), r = Mth.lerp(back(g), 2.2f, .62f), a = age * (.05f + .02f * i) * (i % 2 == 0 ? 1 : -1);
            Vector3f c = v(F).add(0, y, 0); hoop(c, v(.16f * Mth.cos(a), 1, .16f * Mth.sin(a)).normalize(), r, .075f * o * g, part(20, 10));
            for (int j = 0; j < 4; j++) { float q = a * 3 + j * Mth.HALF_PI; Vector3f d = v(Mth.cos(q), 0, Mth.sin(q)); shard(HOT, pal, v(c).fma(r + .10f, d), UP, .22f * o * g, .08f * o * g, 1); } }
        ring(v(F).add(0, .05f, 0), UP, 1.3f, .5f, col, .7f * o); glow(v(F).add(0, height * .5f, 0), 2.6f, col, .35f * o);
    }

    // ================================================================ a landing blast or a change of form: F = the ground, power = radius
    private void shock(Vector3f F, float R) {
        float t = age / D, e = cub(t * 1.4f), o = 1 - t, z0 = Math.min(1, R / 4), lit = Math.min(R, 9); BlockPos at = BlockPos.containing(in.payload.from()); boolean ground = !ctx.level.getBlockState(at).isAir() || !ctx.level.getBlockState(at.below()).isAir();
        if (R >= 8) shell(F, R * .8f * e, R * e, 8, 18, .08f, 1.5f * o, col, VfxBlend.ADD);                                                  // the dome of a big one
        if (ground) for (int i = 0; i < part(14, 6); i++) { float a = i * Mth.TWO_PI / 14 + h(i, 1) * .3f, q = R * (.35f + .30f * h(i, 2)), up = back(age / 5) * sm(left / 7) * (.5f + .5f * h(i, 3)) * Math.min(1.2f, R * .22f); Vector3f d = v(Mth.cos(a), 0, Mth.sin(a)), c = v(F).fma(q, d).add(0, up * .5f - .25f, 0);      // broken ground tips up
            slab(c, v(-d.z, 0, d.x).mul((.30f + .22f * h(i, 4)) * z0), v(d.x * .55f, .84f, d.z * .55f).mul(up + .05f), v(d.x * .84f, -.55f, d.z * .84f).mul(.14f * z0), .95f); }
        for (int i = 0; i < part(18, 8); i++) { float a = i * 2.39996f, q = R * (.25f + .85f * e * (.6f + .4f * h(i, 6))); Vector3f d = v(Mth.cos(a), 0, Mth.sin(a)), c = v(F).fma(q, d); tongue(pal, c, v(c).fma(.7f, d).add(0, (1.0f + 1.5f * h(i, 7)) * o * Math.min(1.6f, R * .3f), 0), v(d).mul(.3f), .26f * sm(o * 1.6f) * Math.min(1.6f, R * .3f), 3, 1); }
        if (ground) for (int i = 0; i < part(12, 4); i++) { float ph = t * (1.0f + .4f * h(i, 9)); if (ph >= 1) continue; float a = h(i, 10) * 6.28f, z = (.08f + .13f * h(i, 11)) * (1 - .4f * ph), c = age * .4f + i; Vector3f p = v(F).add(Mth.cos(a) * R * ph, 1.2f * R * (ph - ph * ph) + .1f, Mth.sin(a) * R * ph); slab(p, v(Mth.cos(c), .2f, Mth.sin(c)).mul(z), v(.1f, 1, 0).mul(z), v(-Mth.sin(c), 0, Mth.cos(c)).mul(z), 1); }
        ring(v(F).add(0, .07f, 0), UP, R * 1.25f * e, R * .3f, col, o); star(v(F).add(0, .8f, 0), lit * 2.2f * (.7f + .3f * e), .2f, WHITE, o * o); glow(v(F).add(0, .8f, 0), lit * 2.8f, col, .7f * o);
    }
}
