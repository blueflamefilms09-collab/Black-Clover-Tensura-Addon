package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.skill.neworder.OrderRules;
import com.newuniverse.nusmp.skill.neworder.OrderRules.Rule;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.AbstractVfxLayer;
import com.newuniverse.nusmp.vfx.client.OrderMesh;
import com.newuniverse.nusmp.vfx.client.VfxInstance;
import com.newuniverse.nusmp.vfx.client.VfxRenderContext;
import com.newuniverse.nusmp.vfx.client.VfxVertexBuffer;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Every effect of New Order and Themis (docs/new_order.md): solid balls, thick floating rings and turning ribbons that carry the spoken rule. Nothing lies on the ground and nothing is a flat picture.
 * At most {@link #FULL} effects a frame are drawn whole (400 quads each); the rest, and those far away, draw one ring.
 */
public final class NewOrderLayer extends AbstractVfxLayer {
    private static final int FULL = 12, CAP = OrderMesh.MAX_QUADS * 4, PALE = 0xFFFFE6A8, WHITE = 0xFFF4F8FF, RED = 0xFFFF4A3A, GREEN = 0xFF6BE07A, STONE = 0xFF6B5B48, ICE = 0xA03E86D8;
    private static final double SIMPLE_BEYOND_SQR = 48 * 48;
    private static final Vector3f UP = new Vector3f(0, 1, 0);

    private final OrderMesh mesh = new OrderMesh();
    /** Effects the server ended early: their key -> the game time they began to fade. */
    private final Map<Long, Long> ended = new HashMap<>();
    private float frame = -1f;
    private long frameTick;
    private int full;

    @Override public Set<VfxShape> shapes() { return Set.of(VfxShape.NEW_ORDER); }
    @Override public int hardVertexCap(VfxShape shape) { return CAP; }
    @Override public int vertexBudget(VfxShape shape) { return CAP; }
    @Override public int defaultColor(VfxShape shape) { return 0xFFFFC74A; }

    @Override
    public void onSpawn(VfxInstance inst) {
        if (OrderRules.fxPhase(inst.seed) != OrderRules.FX_END || net.minecraft.client.Minecraft.getInstance().level == null) return;
        if (ended.size() > 128) ended.clear();
        ended.put(OrderRules.fxKey(inst.seed), net.minecraft.client.Minecraft.getInstance().level.getGameTime());
    }

    @Override
    public void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        int phase = OrderRules.fxPhase(inst.seed);
        if (phase == OrderRules.FX_END) return;
        float age = inst.ageTicks(ctx.partialTick), in = smooth(age / 8f), out = smooth((inst.duration - age) / 8f);
        Long end = ended.isEmpty() || phase != OrderRules.FX_START ? null : ended.get(OrderRules.fxKey(inst.seed));
        if (end != null) out = Math.min(out, smooth(1f - (ctx.level.getGameTime() - end + ctx.partialTick) / 8f));
        if (out <= 0f) return;

        if (frameTick != ctx.level.getGameTime() || frame != ctx.partialTick) { frameTick = ctx.level.getGameTime(); frame = ctx.partialTick; full = 0; }
        Vector3f at = ctx.rel(inst.from(ctx));
        Rule rule = OrderRules.fxRule(inst.seed);
        mesh.begin(out);
        float gap = Math.max(0f, at.length() - inst.power);                 // from a wide field you measure to its edge
        if (gap * gap > SIMPLE_BEYOND_SQR || ++full > FULL) mesh.ring(up(at, 0.3f), UP, inst.power * in, 0.08f + inst.power * 0.015f, inst.color, 20);
        else scene(rule, phase, at, way(inst, ctx, at), inst.power, age, in, out, inst.color, ctx.detail, inst.seed);
        mesh.draw(buf);
    }

    /** The level direction the rule looks: the body of the one who carries it, else from its place to its second point. */
    private static Vector3f way(VfxInstance inst, VfxRenderContext ctx, Vector3f at) {
        float yaw = OrderRules.fxPhase(inst.seed) == OrderRules.FX_START ? inst.followYaw(ctx) : Float.NaN;
        Vector3f d = Float.isNaN(yaw) ? ctx.rel(inst.to(ctx)).sub(at) : new Vector3f(-Mth.sin(yaw * Mth.DEG_TO_RAD), 0, Mth.cos(yaw * Mth.DEG_TO_RAD));
        d.y = 0;
        return d.lengthSquared() < 1e-4f ? new Vector3f(0, 0, 1) : d.normalize();
    }

    /** Builds one effect into the mesh. {@code dir} = the level way it looks, {@code size} = the radius in blocks, {@code in} / {@code out} = 0..1 opening and closing. */
    void scene(Rule rule, int phase, Vector3f at, Vector3f dir, float size, float age, float in, float out, int col, float detail, long seed) {
        int segs = Math.max(12, Math.round(24 * detail)), row = rule.ordinal();
        if (phase == OrderRules.FX_SPEAK) {
            float close = 1f - 0.45f * smooth(age / OrderRules.SPEAK_TICKS);
            mesh.ribbon(row, up(at, 1.2f), tilt(0.3f, age * 0.1f), size * close * 1.4f, 0.13f, age * 0.12f, col, segs);
            mesh.ring(up(at, 1.2f), tilt(-0.5f, age * 0.13f), size * close * 1.1f, 0.03f, PALE, segs);
            return;
        }
        switch (rule) {
            case VACUUM -> {
                Vector3f c = up(at, size * 0.35f);
                float r = size * in * (0.6f + 0.4f * out);
                mesh.ball(c, r * 0.97f, 0xFF0B1540, 0.30f, 0.55f, 3, segs);
                mesh.ball(c, r, col, 0.05f, 0.85f, 5, segs);
                gyro(row, c, r, r * 0.09f, age, col, segs, 2);
                sucked(c, r, age, col, seed, Math.round(18 * detail));
            }
            case BIND -> {
                if (phase == OrderRules.FX_HIT) {                        // three written rings close round the body
                    float r = size * (2.3f - 1.4f * smooth(age / 5f));
                    for (int i = 0; i < 3; i++) mesh.ribbon(row, up(at, 0.45f + 0.45f * i), tilt(0.12f * (i - 1), i), r, 0.15f, age * 0.09f * (i % 2 == 0 ? 1 : -1) + i, col, segs);
                    burst(up(at, 1f), age / 12f, 1.6f, PALE, seed, Math.round(12 * detail));
                } else {                                                    // it waits: one ring turns over the head
                    mesh.ring(up(at, 2.4f + 0.05f * Mth.sin(age * 0.2f)), tilt(0.2f, age * 0.08f), 0.35f * in, 0.04f, col, segs);
                }
                field(row, at, size * 1.1f * in, age, col, detail, false);
            }
            case WEAPON -> {
                Vector3f side = new Vector3f(-dir.z, 0, dir.x);
                if (phase == OrderRules.FX_HIT) {                        // the second blow: two blades of light sweep through, then sparks
                    for (int i = 0; i < 2; i++) {
                        float t = Mth.clamp((age - i * 1.5f) / 6f, 0f, 1f), a = 1.9f - 3.1f * smooth(t);
                        if (t <= 0f || t >= 1f) continue;
                        Vector3f d = new Vector3f(dir).mul(-0.45f).add(new Vector3f(side).mul(Mth.sin(a))).add(0, Mth.cos(a), 0).normalize();
                        Vector3f grip = up(at, 1.1f).add(new Vector3f(dir).mul(0.7f)).add(new Vector3f(d).mul(0.25f));
                        mesh.bar(grip, new Vector3f(d).mul(1.7f).add(grip), 0.07f, i == 0 ? WHITE : col);
                    }
                    burst(up(at, 1.2f), (age - 3f) / 9f, 1.5f, col, seed, Math.round(20 * detail));
                    mesh.ring(up(at, 1.2f), dir, 1.1f * smooth(age / 8f), 0.05f * out, WHITE, segs);
                } else {                                                    // two ghost blades wait at your sides
                    gyro(row, up(at, 1.0f), 0.8f * in, 0.12f, age, col, segs, 1);
                    for (int i = -1; i <= 1; i += 2) {
                        Vector3f g = up(at, 0.8f + 0.06f * Mth.sin(age * 0.12f + i)).add(new Vector3f(side).mul(0.75f * i));
                        mesh.bar(g, up(g, 1.15f * in), 0.045f, i < 0 ? col : WHITE);
                        mesh.box(up(g, 0.05f), new Vector3f(dir).mul(0.17f * in), new Vector3f(0, 0.04f, 0), new Vector3f(side).mul(0.05f), PALE);
                    }
                }
            }
            case GIANT -> {
                Vector3f side = new Vector3f(-dir.z, 0, dir.x);
                if (phase == OrderRules.FX_HIT) {                        // a red warning circle closes for one second, then the fist
                    float t = age / OrderRules.GIANT_WARN_TICKS;
                    if (t < 1f) {
                        field(row, at, size * in, age * 2f, RED, detail, false);
                        mesh.ring(up(at, 0.45f), UP, size * (1f - 0.85f * t), 0.06f, PALE, segs);
                    }
                    float drop = Mth.clamp((age - OrderRules.GIANT_WARN_TICKS + 5f) / 5f, 0f, 1f), h = 7f * (1f - drop * drop);
                    if (drop > 0f) {
                        Vector3f f = up(at, 0.75f + h);
                        mesh.box(f, new Vector3f(side).mul(0.8f), new Vector3f(0, 0.7f, 0), new Vector3f(dir).mul(0.8f), 0xD08FC8FF);
                        for (int i = 0; i < 4; i++) mesh.box(up(f, -0.55f).add(new Vector3f(side).mul(0.6f - 0.4f * i)).add(new Vector3f(dir).mul(-0.75f)), new Vector3f(side).mul(0.17f), new Vector3f(0, 0.3f, 0), new Vector3f(dir).mul(0.25f), WHITE);
                        mesh.bar(up(f, 0.7f), up(f, 3.6f).add(new Vector3f(dir).mul(1.6f)), 0.5f, 0x908FC8FF);
                    }
                    float s = Mth.clamp((age - OrderRules.GIANT_WARN_TICKS) / 14f, 0f, 1f);
                    if (s > 0f) for (int i = 0; i < 2; i++) mesh.ring(up(at, 0.25f + 0.25f * i), UP, size * (1.3f - 0.4f * i) * smooth(s), 0.14f * (1f - s), i == 0 ? WHITE : col, segs);
                    burst(up(at, 0.3f), s, size * 1.1f, STONE, seed, Math.round(20 * detail));
                } else {                                                    // it stands behind you, three times your size, see-through
                    Vector3f g = new Vector3f(at).sub(new Vector3f(dir).mul(1.9f));
                    float k = 3f * in, sway = 0.04f * Mth.sin(age * 0.1f);
                    part(g, side, dir, 0f, 1.13f + sway, 0f, 0.25f, 0.36f, 0.14f, k, 0x708FC8FF);
                    part(g, side, dir, 0f, 1.74f + sway, 0f, 0.24f, 0.24f, 0.24f, k, 0x90B8DDFF);
                    for (int i = -1; i <= 1; i += 2) {
                        part(g, side, dir, 0.37f * i, 1.12f + sway, 0.05f, 0.11f, 0.37f, 0.12f, k, 0x808FC8FF);
                        part(g, side, dir, 0.13f * i, 0.38f, 0f, 0.115f, 0.38f, 0.125f, k, 0x608FC8FF);
                        part(g, side, dir, 0.09f * i, 1.77f + sway, 0.25f, 0.05f, 0.035f, 0.02f, k, WHITE);
                    }
                    gyro(row, up(g, 1.15f * k), 0.62f * k, 0.3f * in, age, col, segs, 2);
                    rising(g, 1.7f, 5f, age, col, seed, Math.round(14 * detail));
                }
            }
            case VOLLEY -> {                                                 // a written gate, and lines of light that leave it
                float t = age / 14f;
                Vector3f c = up(at, 1.4f).add(new Vector3f(dir).mul(1.6f)), side = new Vector3f(-dir.z, 0, dir.x);
                float r = 1.2f * in * Mth.clamp(3f - t * 1.4f, 0f, 1f);
                mesh.ribbon(row, c, dir, r, 0.16f, age * 0.12f, col, segs);
                mesh.ring(c, dir, r * 0.85f, 0.04f, PALE, segs);
                for (int i = 0; i < 8; i++) {
                    float u = (t - i * 0.05f) * 9f;
                    if (u <= 0f || u > 14f) continue;
                    Vector3f p = new Vector3f(side).mul((i % 4 - 1.5f) * 0.32f).add(0, (i / 4) * 0.36f - 0.18f, 0).add(c).add(new Vector3f(dir).mul(u));
                    mesh.bar(new Vector3f(p).sub(new Vector3f(dir).mul(1.3f)), p, 0.05f * (1f - u / 14f), i % 2 == 0 ? col : PALE);
                }
                burst(c, age / 12f, 1.3f, PALE, seed, Math.round(14 * detail));
            }
            case CATCH -> {                                                  // the shot hangs inside a golden ball
                float r = size * 1.05f * in * out;
                mesh.ball(at, r * 0.45f, 0xFFFF9A3C, 0.75f, 1f, 3, 12);
                mesh.ball(at, r, col, 0.06f, 0.85f, 5, segs);
                gyro(row, at, r, 0.09f, age * 1.6f, col, segs, 2);
                sucked(at, r * 1.6f, age, PALE, seed, Math.round(12 * detail));
            }
            case WALL -> {                                                   // bricks of hard air, laid row by row; when it ends they fly apart
                Vector3f side = new Vector3f(-dir.z, 0, dir.x);
                float gone = 1f - out;
                for (int j = 0; j < 5; j++) for (int i = -3; i <= 3; i++) {
                    int id = j * 7 + i + 3;
                    float lay = smooth((age - j * 1.6f) / 5f), x = (i + (j % 2 == 0 ? 0f : 0.5f)) * 0.7f, a = rnd(seed, id), b = rnd(seed, id + 40);
                    if (Math.abs(x) > OrderRules.WALL_HALF_WIDTH || lay <= 0f) continue;
                    float glow = 0.5f + 0.5f * Mth.sin(age * 0.12f + id * 1.7f);
                    Vector3f p = up(at, 0.28f + j * 0.56f - 0.5f * (1f - lay) + gone * (b * 1.2f - 0.6f)).add(new Vector3f(side).mul(x * (1f + gone * 0.5f))).add(new Vector3f(dir).mul(gone * (a - 0.3f) * 2f));
                    mesh.box(p, new Vector3f(side).mul(0.342f * lay), new Vector3f(0, 0.272f * lay, 0), new Vector3f(dir).mul(0.13f * lay), glow > 0.85f ? 0xD0CFE8FF : 0xA08FC8FF);
                }
                Vector3f c = up(at, 1.4f);
                mesh.ribbon(row, c, tilt(0.1f, age * 0.05f), (float) OrderRules.WALL_HALF_WIDTH * 1.12f * in, 0.17f, age * 0.05f, col, segs);
                burst(c, gone, 2.6f, col, seed, Math.round(16 * detail));
            }
            case REBEL -> {
                Vector3f c = up(at, 1.2f);
                if (phase == OrderRules.FX_HIT) {                        // the ball turns red, grows spikes and bursts
                    float s = smooth(age / 4f) * out, r = 0.55f * (1f + 0.25f * Mth.sin(age * 1.3f) * s);
                    mesh.ball(c, r, RED, 0.35f, 1f, 4, 16);
                    for (int i = 0; i < 18; i++) {
                        float z = 1f - 2f * (i + 0.5f) / 18f, a = i * 2.4f, q = Mth.sqrt(1f - z * z);
                        Vector3f d = new Vector3f(Mth.cos(a) * q, z, Mth.sin(a) * q);
                        mesh.bar(new Vector3f(d).mul(r * 0.8f).add(c), new Vector3f(d).mul(r + 0.95f * s).add(c), 0.05f * s, i % 3 == 0 ? 0xFFFFA08A : RED);
                    }
                    mesh.ring(c, tilt(0.3f, age * 0.1f), 1.9f * smooth(age / 14f), 0.09f * out, RED, segs);
                    burst(c, age / 20f, 2.4f, RED, seed, Math.round(22 * detail));
                } else {                                                    // a small guarded heart that circles you
                    float a = age * 0.05f;
                    Vector3f h = new Vector3f(c.x + Mth.cos(a) * 0.85f, c.y + 0.1f * Mth.sin(age * 0.13f), c.z + Mth.sin(a) * 0.85f);
                    mesh.ball(h, 0.11f * in, RED, 0.8f, 1f, 3, 10);
                    mesh.ball(h, 0.24f * in, col, 0.08f, 0.85f, 4, 16);
                    gyro(row, h, 0.26f * in, 0.05f, age, col, segs, 2);
                    field(row, at, 1.1f * in, age, col, detail, false);
                }
            }
            case HAZARD -> {
                Vector3f c = up(at, 1.0f);
                mesh.ball(c, 1.3f * in, col, 0.04f, 0.75f, 5, segs);
                gyro(row, c, 1.15f * in, 0.12f, age, col, segs, 2);
                mesh.ring(up(at, 0.2f), UP, 0.95f * in, 0.05f, col, segs);
                rising(at, 1.7f, 2.6f, age, 0xFFFF8A3C, seed, Math.round(16 * detail));
            }
            case FOOTING -> {                                                // a floating step under your feet, with a bright frame; the ring opens as you tread
                Vector3f p = up(at, -0.09f);
                float h = 0.48f * in, w = age * 0.05f % 1f;
                mesh.box(p, new Vector3f(h, 0, 0), new Vector3f(0, 0.06f, 0), new Vector3f(0, 0, h), 0x905FE0DC);
                for (int i = 0; i < 4; i++) {
                    float x = i < 2 ? (i * 2 - 1) * h : 0, z = i < 2 ? 0 : (i * 2 - 5) * h;
                    mesh.box(new Vector3f(p.x + x, p.y + 0.03f, p.z + z), new Vector3f(i < 2 ? 0.035f : h, 0, 0), new Vector3f(0, 0.05f, 0), new Vector3f(0, 0, i < 2 ? h : 0.035f), PALE);
                }
                mesh.ring(up(at, 0.12f), UP, 0.35f + 0.6f * w, 0.05f * (1f - w), col, segs);
                gyro(row, up(at, 0.35f), 0.68f * in, 0.09f, age, col, segs, 1);
                rising(up(at, -1.5f), 0.7f, 1.4f, -age, col, seed, Math.round(14 * detail));
            }
            case SLICK -> {
                float r = size * in * out;
                mesh.disc(up(at, 0.1f), r * 0.93f, 0.07f, ICE, segs);
                for (int i = 0; i < 6; i++) {                              // a six-pointed star of ice bars, with a small ball that rolls at four places
                    float a = Mth.TWO_PI * i / 6f + age * 0.01f, b = a + Mth.TWO_PI / 3f;
                    mesh.bar(new Vector3f(at.x + Mth.cos(a) * r * 0.78f, at.y + 0.24f, at.z + Mth.sin(a) * r * 0.78f), new Vector3f(at.x + Mth.cos(b) * r * 0.78f, at.y + 0.24f, at.z + Mth.sin(b) * r * 0.78f), 0.05f, WHITE);
                    if (i < 4) mesh.ball(new Vector3f(at.x + Mth.cos(-age * 0.03f + i * Mth.HALF_PI) * r * 0.6f, at.y + 0.42f, at.z + Mth.sin(-age * 0.03f + i * Mth.HALF_PI) * r * 0.6f), 0.2f, col, 0.8f, 1f, 2, 8);
                }
                for (int i = 0; i < 9; i++) {                              // ice that stands up at the rim
                    float a = Mth.TWO_PI * i / 9f + rnd(seed, i), h = (0.25f + 0.4f * rnd(seed, i + 20)) * in * out;
                    Vector3f b = new Vector3f(at.x + Mth.cos(a) * r * 0.9f, at.y + 0.1f, at.z + Mth.sin(a) * r * 0.9f);
                    mesh.bar(b, new Vector3f(b.x + Mth.cos(a) * h * 0.4f, b.y + h, b.z + Mth.sin(a) * h * 0.4f), 0.08f, WHITE);
                }
                float w = age * 0.03f % 1f;
                mesh.ring(up(at, 0.28f), UP, r * w, 0.06f * (1f - w), WHITE, segs);
                mesh.ring(up(at, 0.3f), UP, r, 0.07f, col, segs);
                mesh.ribbon(row, up(at, 0.75f), UP, r * 1.02f, 0.22f, age * 0.025f, col, segs);
            }
            case SHOVE -> {                                                  // a ball of wind rolls out, rings of writing round it
                float t = Mth.clamp(age / 14f, 0f, 1f), f = 1f - (1f - t) * (1f - t), r = 0.4f + 1.5f * f;
                if (t >= 1f) return;
                Vector3f c = up(at, 1.15f).add(new Vector3f(dir).mul(0.8f + (float) OrderRules.SHOVE_REACH * 0.85f * f));
                mesh.begin(1f - t * t);
                mesh.ball(c, r, WHITE, 0.05f, 0.8f, 5, segs);
                for (int i = 0; i < 2; i++) mesh.ribbon(row, new Vector3f(c).sub(new Vector3f(dir).mul(0.5f + 0.7f * i)), dir, r * (1.1f - 0.2f * i), 0.16f, age * 0.2f * (i == 0 ? 1 : -1), col, segs);
                mesh.ring(new Vector3f(c).add(new Vector3f(dir).mul(r * 0.5f)), dir, r * 0.95f, 0.07f, WHITE, segs);
                for (int i = 0; i < 14; i++) {
                    float a = rnd(seed, i) * Mth.TWO_PI, d = r * (0.5f + 0.6f * rnd(seed, i + 30)), back = 0.5f + 2.5f * rnd(seed, i + 60);
                    Vector3f p = new Vector3f(c).sub(new Vector3f(dir).mul(back * f)).add(-dir.z * Mth.cos(a) * d, Mth.sin(a) * d, dir.x * Mth.cos(a) * d);
                    mesh.bar(p, new Vector3f(p).add(new Vector3f(dir).mul(0.7f)), 0.03f, i % 2 == 0 ? WHITE : col);
                }
            }
            case HEAL_CUT -> {                                               // a ring round the chest: half of the green crosses never get past it
                Vector3f c = up(at, 1.75f);
                mesh.ribbon(row, c, tilt(0.18f, 0.6f), 0.95f * in, 0.15f, age * 0.06f, col, segs);
                mesh.ring(c, tilt(0.18f, 0.6f), 0.78f * in, 0.035f, WHITE, segs);
                for (int i = 0; i < 6; i++) {
                    float u = Mth.frac(age * 0.02f + i / 6f), a = i * 2.4f, y = 0.1f + 2.6f * u;
                    float s = Math.min(1f, u * 5f) * (i % 2 == 0 ? Mth.clamp((1.75f - y) * 5f, 0f, 1f) : Mth.clamp((1f - u) * 6f, 0f, 1f)) * in;
                    if (s <= 0.02f) continue;
                    Vector3f p = new Vector3f(at.x + Mth.cos(a) * 0.62f, at.y + y, at.z + Mth.sin(a) * 0.62f);
                    mesh.box(p, new Vector3f(0.15f * s, 0, 0), new Vector3f(0, 0.05f * s, 0), new Vector3f(0, 0, 0.05f * s), GREEN);
                    mesh.box(p, new Vector3f(0.05f * s, 0, 0), new Vector3f(0, 0.15f * s, 0), new Vector3f(0, 0, 0.05f * s), GREEN);
                }
                burst(c, age * 0.04f % 1f, 0.9f, GREEN, seed, Math.round(10 * detail));
            }
            case WORLD, SANCTUARY -> {
                if (phase == OrderRules.FX_HIT) {                        // the judgement: a pillar of light on the one who broke the rule
                    float k = smooth(age / 3f) * out;
                    mesh.bar(up(at, 0.05f), up(at, 9f), 0.12f * k, WHITE);
                    for (int i = 0; i < 3; i++) mesh.ring(up(at, 0.4f + 2.2f * i + age * 0.05f), UP, 0.75f * k, 0.06f, i % 2 == 0 ? PALE : col, segs);
                    mesh.ribbon(row, up(at, 1.2f), tilt(0.25f, age * 0.1f), 0.95f * k, 0.16f, age * 0.1f, PALE, segs);
                    mesh.ring(up(at, 0.25f), UP, 2f * smooth(age / 14f), 0.1f * out, PALE, segs);
                    burst(up(at, 0.6f), age / 18f, 1.9f, PALE, seed, Math.round(18 * detail));
                    return;
                }
                float r = size * in;
                field(row, at, r, age, col, detail, true);
                int arches = rule == Rule.WORLD ? 2 : 1;                     // the arches of the dome, seen from the inside as well
                for (int i = 0; i < arches; i++) { float a = age * 0.004f + i * Mth.HALF_PI; mesh.ring(at, new Vector3f(Mth.cos(a), 0, Mth.sin(a)), r, 0.09f, rule == Rule.WORLD ? PALE : col, 28, true); }
                rising(at, r * 0.8f, 5f, age * 0.4f, col, seed, Math.round((rule == Rule.WORLD ? 5 : 12) * detail));
                mesh.ball(at, r, col, 0.03f, 0.45f, 3, segs);
            }
            case GRAVITY -> {                                                // a dark ball overhead, everything falls away from it
                float r = size * in;
                Vector3f o = up(at, 5.5f);
                field(row, at, r, age, col, detail, true);
                mesh.ball(o, 0.7f * in, 0xFF10061C, 1f, 1f, 2, 14);
                mesh.ball(o, 1.05f * in, col, 0.05f, 0.9f, 4, 14);
                for (int i = 0; i < 2; i++) { float u = Mth.frac(age * 0.025f + i / 2f); mesh.ring(up(at, 5.2f * (1f - u) + 0.3f), UP, (0.8f + (r - 0.8f) * u * u) * in, 0.07f * Mth.sin(u * Mth.PI), col, 12); }
                for (int i = 0; i < 9; i++) {
                    float a = rnd(seed, i) * Mth.TWO_PI, d = r * Mth.sqrt(rnd(seed, i + 30)), y = 5f * (1f - Mth.frac(rnd(seed, i + 60) + age * 0.05f));
                    Vector3f p = new Vector3f(at.x + Mth.cos(a) * d, at.y + y, at.z + Mth.sin(a) * d);
                    mesh.bar(p, up(p, 0.8f), 0.03f, i % 3 == 0 ? PALE : col);
                }
            }
            case REFUSE -> {
                Vector3f c = up(at, 1.05f);
                if (phase == OrderRules.FX_HIT) {                        // the bad thing bounces off the shield
                    float t = age / 20f;
                    Vector3f b = new Vector3f(dir).mul(1.3f + 2f * t).add(c).add(0, 3f * t - 1.6f * t * t, 0);
                    mesh.ball(c, 1.35f, col, 0.05f, 0.95f * out, 5, segs);
                    mesh.ribbon(row, new Vector3f(dir).mul(0.75f).add(c), dir, 1.12f, 0.14f, age * 0.12f, col, segs);
                    mesh.ring(new Vector3f(dir).mul(1.3f).add(c), dir, 1.1f * smooth(t * 1.6f), 0.08f * out, WHITE, segs);
                    mesh.ball(b, 0.2f, 0xFF2A0A48, 1f, 1f, 3, 12);
                    mesh.ball(b, 0.33f, GREEN, 0.1f, 0.95f, 3, 14);
                    burst(b, (t - 0.5f) * 2f, 1.2f, GREEN, seed, Math.round(16 * detail));
                } else {
                    gyro(row, c, 0.95f * in, 0.11f, age, col, segs, 2);
                    for (int i = 0; i < 3; i++) { float a = age * 0.06f + i * Mth.TWO_PI / 3f; mesh.ball(new Vector3f(c.x + Mth.cos(a) * 1.05f, c.y + 0.25f * Mth.sin(a * 2f), c.z + Mth.sin(a) * 1.05f), 0.13f * in, i == 0 ? PALE : col, 0.6f, 1f, 3, 10); }
                }
            }
            default -> {
                field(row, at, 1.25f * in, age, col, detail, false);
                gyro(row, up(at, 1.05f), 0.95f * in, 0.12f, age, col, segs, 2);
                rising(at, 1f, 2.4f, age, col, seed, Math.round(14 * detail));
            }
        }
    }

    // ------------------------------------------------------------------ the parts every rule is built from
    /** Written rings that turn on their own tilt, like the number rings of the time magic. */
    private void gyro(int row, Vector3f c, float r, float half, float age, int col, int segs, int n) {
        for (int i = 0; i < n; i++) mesh.ribbon(row, c, tilt(i == 0 ? 0.45f : -0.62f, i * 1.1f), r * (1.12f + 0.1f * i), half, age * 0.045f * (i == 0 ? 1 : -1), col, segs);
    }

    /** An area circle: two thick rings that float at two heights, teeth that stand up, small balls that turn, and the rule written round the rim. */
    private void field(int row, Vector3f at, float r, float age, int col, float detail, boolean written) {
        if (r <= 0.05f) return;
        float k = Math.min(1.6f, 0.75f + r * 0.17f), y = 0.2f + 0.03f * Mth.sin(age * 0.12f);
        boolean wide = r > 7f;                                               // a wide circle needs more corners and leaves its small parts out
        int segs = Math.max(14, Math.round((wide ? 40 : 26) * detail)), teeth = Math.max(6, Math.round(12 * detail));
        mesh.ring(up(at, y), UP, r, 0.05f * k, col, segs);
        if (!wide) mesh.ring(up(at, y + 0.16f * k), UP, r * 0.8f, 0.035f * k, PALE, segs);
        for (int i = 0; i < teeth; i++) {
            float a = Mth.TWO_PI * i / teeth + age * 0.02f, c = Mth.cos(a), s = Mth.sin(a), h = (i % 3 == 0 ? 0.17f : 0.09f) * k;
            mesh.box(new Vector3f(at.x + c * r * 0.9f, at.y + y + h, at.z + s * r * 0.9f), new Vector3f(c, 0, s).mul(0.045f * k), new Vector3f(0, h, 0), new Vector3f(-s, 0, c).mul(0.03f * k), i % 3 == 0 ? col : PALE);
        }
        if (!wide) for (int i = 0; i < 4; i++) {
            float a = Mth.HALF_PI * i + 0.785f + age * 0.02f;
            mesh.ball(new Vector3f(at.x + Mth.cos(a) * r * 0.58f, at.y + y + 0.2f * k, at.z + Mth.sin(a) * r * 0.58f), Math.min(0.35f, 0.05f + r * 0.05f), col, 0.8f, 1f, 2, 8);
        }
        if (written) mesh.ribbon(row, up(at, y + 0.35f * k), UP, r * 1.05f, 0.17f * k, age * 0.03f, col, segs);
    }

    /** One block of the air giant: where it sits on a player-sized body, how big, times {@code k}. */
    private void part(Vector3f g, Vector3f side, Vector3f dir, float x, float y, float z, float hx, float hy, float hz, float k, int col) {
        mesh.box(up(g, y * k).add(new Vector3f(side).mul(x * k)).add(new Vector3f(dir).mul(z * k)), new Vector3f(side).mul(hx * k), new Vector3f(0, hy * k, 0), new Vector3f(dir).mul(hz * k), col);
    }

    private void rising(Vector3f at, float r, float h, float age, int col, long seed, int n) {
        for (int i = 0; i < n; i++) {
            float a = rnd(seed, i * 3) * Mth.TWO_PI + age * 0.05f, d = r * (0.5f + 0.4f * rnd(seed, i * 3 + 1)), u = Mth.frac(rnd(seed, i * 3 + 2) + age * 0.02f);
            mesh.cube(new Vector3f(at.x + Mth.cos(a) * d, at.y + u * h, at.z + Mth.sin(a) * d), 0.045f * Mth.sin(u * Mth.PI), col);
        }
    }

    private void sucked(Vector3f c, float r, float age, int col, long seed, int n) {
        for (int i = 0; i < n; i++) {
            float u = Mth.frac(rnd(seed, i * 3 + 2) + age * 0.03f), a = rnd(seed, i * 3) * Mth.TWO_PI + u * 2f, e = (rnd(seed, i * 3 + 1) - 0.5f) * 2.6f, d = r * (1f - u);
            mesh.cube(new Vector3f(c.x + Mth.cos(a) * Mth.cos(e) * d, c.y + Mth.sin(e) * d, c.z + Mth.sin(a) * Mth.cos(e) * d), 0.025f * r * Mth.sin(u * Mth.PI) * 0.7f, col);
        }
    }

    /** Pieces that fly out once. {@code t} runs 0..1. */
    private void burst(Vector3f c, float t, float r, int col, long seed, int n) {
        if (t <= 0f || t >= 1f) return;
        for (int i = 0; i < n; i++) {
            float a = rnd(seed, i * 3) * Mth.TWO_PI, e = (rnd(seed, i * 3 + 1) - 0.3f) * 1.8f, d = r * (1f - (1f - t) * (1f - t)) * (0.5f + 0.5f * rnd(seed, i * 3 + 2));
            mesh.cube(new Vector3f(c.x + Mth.cos(a) * Mth.cos(e) * d, c.y + Mth.sin(e) * d, c.z + Mth.sin(a) * Mth.cos(e) * d), 0.06f * (1f - t), col);
        }
    }

    OrderMesh mesh() { return mesh; }

    private static Vector3f up(Vector3f p, float d) { return new Vector3f(p.x, p.y + d, p.z); }
    private static Vector3f tilt(float angle, float turn) { float s = Mth.sin(angle); return new Vector3f(s * Mth.cos(turn), Mth.cos(angle), s * Mth.sin(turn)); }
    private static float smooth(float x) { float t = Mth.clamp(x, 0f, 1f); return t * t * (3f - 2f * t); }
    /** A fixed 0..1 number for this effect and index (the same on every client, no object made). */
    private static float rnd(long seed, int i) { long h = (seed + i * 0x9E3779B97F4A7C15L) * 0xBF58476D1CE4E5B9L; h ^= h >>> 31; return ((h * 0x94D049BB133111EBL) >>> 40) / (float) (1 << 24); }
}
