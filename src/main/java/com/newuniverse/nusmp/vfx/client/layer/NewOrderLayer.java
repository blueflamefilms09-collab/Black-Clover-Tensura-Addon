package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.skill.neworder.OrderRules;
import com.newuniverse.nusmp.skill.neworder.OrderRules.Rule;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.AbstractVfxLayer;
import com.newuniverse.nusmp.vfx.client.FlagSword;
import com.newuniverse.nusmp.vfx.client.OrderLookConfig;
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
    /** The looks the server sends again while a rule stands: the newest one of each key draws, on the clock of the first. */
    private final Map<Long, Live> live = new HashMap<>();
    private record Live(VfxInstance inst, long since) {}
    /** Who has a body of steel right now: entity id -> the key of the rule and when its last look runs out. */
    private static final Map<Integer, long[]> STEEL = new HashMap<>();

    /** How strongly the steel shows on this entity, 0 to 1 (the player renderer asks: client/neworder/SteelLayer). */
    public static float steel(int entity, float time) {
        return shows(STEEL, entity, time);
    }

    /** The Giants that stand, kept as the steel bodies are (client/neworder/GiantCopy draws them). */
    private static final Map<Integer, long[]> GIANTS = new HashMap<>();
    public static float giant(int entity, float time) { return shows(GIANTS, entity, time); }

    /** A blow of a Giant on its way: whose, where, since when. */
    public record Strike(int owner, net.minecraft.world.phys.Vec3 at, long start) {}
    public static final int STRIKES = 16;
    private static final java.util.List<Strike> STRIKING = new java.util.ArrayList<>();
    public static java.util.List<Strike> strikes() { return STRIKING; }

    private static float shows(Map<Integer, long[]> worn, int entity, float time) {
        long[] s = worn.isEmpty() ? null : worn.get(entity);
        return s == null ? 0f : smooth((s[1] - time) / 8f) * smooth((time - s[2]) / 8f);
    }

    private static void wear(Map<Integer, long[]> worn, VfxInstance inst, long key, long now) {
        worn.values().removeIf(s -> s[1] < now);
        long[] was = worn.get(inst.payload.followEntity());
        worn.put(inst.payload.followEntity(), new long[]{key, now + inst.duration, was == null ? now : was[2]});
    }
    private float frame = -1f;
    private long frameTick;
    private int full;

    @Override public Set<VfxShape> shapes() { return Set.of(VfxShape.NEW_ORDER); }
    @Override public int hardVertexCap(VfxShape shape) { return CAP; }
    @Override public int vertexBudget(VfxShape shape) { return CAP; }
    @Override public int defaultColor(VfxShape shape) { return 0xFFFFC74A; }

    private static boolean standing(int phase) { return phase == OrderRules.FX_START || phase == OrderRules.FX_HOLD || phase == OrderRules.FX_STAY; }

    @Override
    public void onSpawn(VfxInstance inst) {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        int phase = OrderRules.fxPhase(inst.seed);
        long key = OrderRules.fxKey(inst.seed);
        if (level == null) return;
        if (standing(phase)) {
            if (live.size() > 128) live.values().removeIf(l -> l.inst.done());
            Live old = phase == OrderRules.FX_STAY ? live.get(key) : null;
            live.put(key, new Live(inst, old == null ? level.getGameTime() : old.since));
            if (OrderRules.fxRule(inst.seed) == Rule.BODY && OrderRules.fxShape(inst.seed) == OrderRules.BodyShape.TOUGH.ordinal()) {
                wear(STEEL, inst, key, level.getGameTime());
            }
            if (OrderRules.fxRule(inst.seed) == Rule.GIANT && OrderLookConfig.giantCopy()) wear(GIANTS, inst, key, level.getGameTime());
        }
        if (phase == OrderRules.FX_HIT && OrderRules.fxRule(inst.seed) == Rule.GIANT && OrderLookConfig.giantCopy()) {
            STRIKING.removeIf(s -> level.getGameTime() - s.start > 60 || s.start > level.getGameTime());
            var by = inst.payload.to();                                       // the blow is sent with where its owner stood
            var owner = level.getNearestPlayer(by.x, by.y, by.z, 3, false);
            if (owner != null && STRIKING.size() < STRIKES) STRIKING.add(new Strike(owner.getId(), inst.payload.from(), level.getGameTime()));
        }
        if (phase != OrderRules.FX_END) return;
        if (ended.size() > 128) ended.clear();
        ended.put(key, level.getGameTime());
        for (long[] s : STEEL.values()) if (s[0] == key) s[1] = Math.min(s[1], level.getGameTime() + 8);
        for (long[] s : GIANTS.values()) if (s[0] == key) s[1] = Math.min(s[1], level.getGameTime() + 8);
    }

    private final Vector3f face = new Vector3f();                            // the viewer's level look while their own effect is drawn in first person, else zero

    @Override
    public void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        int phase = OrderRules.fxPhase(inst.seed);
        if (phase == OrderRules.FX_END) return;
        Live now = standing(phase) ? live.get(OrderRules.fxKey(inst.seed)) : null;
        if (now != null && now.inst != inst) return;                           // a newer one has taken over
        float age = inst.ageTicks(ctx.partialTick), out = smooth((inst.duration - age) / 8f);
        if (now != null && phase == OrderRules.FX_STAY) age = ctx.level.getGameTime() - now.since + ctx.partialTick;
        float in = smooth(age / 8f);
        Long end = ended.isEmpty() || !standing(phase) ? null : ended.get(OrderRules.fxKey(inst.seed));
        if (end != null) out = Math.min(out, smooth(1f - (ctx.level.getGameTime() - end + ctx.partialTick) / 8f));
        if (out <= 0f) return;

        if (frameTick != ctx.level.getGameTime() || frame != ctx.partialTick) { frameTick = ctx.level.getGameTime(); frame = ctx.partialTick; full = 0; }
        Vector3f at = ctx.rel(inst.from(ctx));
        Rule rule = OrderRules.fxRule(inst.seed);
        boolean mine = own(inst, rule);
        face.zero();
        if (mine) {
            var look = net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getLookVector();
            face.set(look.x(), 0, look.z());
            if (face.lengthSquared() > 1e-6f) face.normalize();
        }
        mesh.begin(age > 60f && mine && rule != Rule.WEAPON ? out * 0.3f : out);       // faint swords looked broken: they stay solid
        mesh.noRings(mine && !OrderRules.ownRingsSeen);
        float gap = Math.max(0f, at.length() - inst.power);                 // from a wide field you measure to its edge
        if (gap * gap > SIMPLE_BEYOND_SQR || ++full > FULL) mesh.ring(up(at, 0.3f), UP, inst.power * in, 0.08f + inst.power * 0.015f, inst.color, 20);
        else scene(rule, phase, at, phase == OrderRules.FX_HOLD ? ctx.rel(inst.to(ctx)).sub(at) : way(inst, ctx, at), inst.power, age, in, out, inst.color, ctx.detail, inst.seed);
        mesh.draw(buf);
    }

    /** Your own runes, seen through your own eyes: no rings round you, and after three seconds the rest turns faint, so you can see where you are going. */
    private static boolean own(VfxInstance inst, Rule rule) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        return rule != Rule.SANCTUARY && mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity() != null && inst.payload.followEntity() == mc.getCameraEntity().getId();
    }

    /** The level direction the rule looks: the body of the one who carries it, else from its place to its second point. */
    private static Vector3f way(VfxInstance inst, VfxRenderContext ctx, Vector3f at) {
        float yaw = OrderRules.fxPhase(inst.seed) != OrderRules.FX_HOLD ? inst.followYaw(ctx) : Float.NaN;
        Vector3f d = Float.isNaN(yaw) ? ctx.rel(inst.to(ctx)).sub(at) : new Vector3f(-Mth.sin(yaw * Mth.DEG_TO_RAD), 0, Mth.cos(yaw * Mth.DEG_TO_RAD));
        d.y = 0;
        return d.lengthSquared() < 1e-4f ? new Vector3f(0, 0, 1) : d.normalize();
    }

    /** Builds one effect into the mesh. {@code dir} = the level way it looks (chains: up, as long as the target is tall), {@code size} = the radius in blocks, {@code in} / {@code out} = 0..1 opening and closing. */
    void scene(Rule rule, int phase, Vector3f at, Vector3f dir, float size, float age, float in, float out, int col, float detail, long seed) {
        int segs = Math.max(12, Math.round(24 * detail)), shape = OrderRules.fxShape(seed), row = OrderRules.row(rule, shape);
        if (phase == OrderRules.FX_SPEAK) {
            float close = 1f - 0.45f * smooth(age / OrderRules.SPEAK_TICKS);
            mesh.ribbon(row, up(at, 1.2f), tilt(0.3f, age * 0.1f), size * close * 1.4f, 0.13f, age * 0.12f, col, segs);
            mesh.ring(up(at, 1.2f), tilt(-0.5f, age * 0.13f), size * close * 1.1f, 0.03f, PALE, segs);
            return;
        }
        switch (rule) {
            case VACUUM -> {                                                  // the colour tells what the air does: blue = none, green = poison, gold = no healing
                boolean none = shape == OrderRules.AIRLESS;
                Vector3f c = up(at, size * 0.35f);
                float r = size * in * (0.6f + 0.4f * out);
                int tone = none ? col : shape == OrderRules.POISON ? GREEN : 0xFFFFC74A;
                if (c.length() < r * 1.05f) mesh.dome(c, r, none ? 0xFF3E62C8 : tone, 0.30f, age * 0.012f % 1f, 5, segs, true);
                else {
                    mesh.ball(c, r * 0.97f, none ? 0xFF0B1540 : shape == OrderRules.POISON ? 0xFF0E3318 : 0xFF3A2A08, 0.30f, 0.55f, 3, segs);
                    mesh.ball(c, r, tone, 0.05f, 0.85f, 5, segs);
                }
                mesh.before(0.85f);
                gyro(row, c, r, r * 0.09f, age, col, segs, 2);
                sucked(shape == OrderRules.STOLEN_HEALING ? up(c, r * 0.6f) : c, r, age, none ? col : tone, seed, Math.round(18 * detail));
            }
            case BIND -> {
                if (phase == OrderRules.FX_HOLD) { chains(row, at, Mth.clamp(dir.y, 0.5f, size * 2f), size, age, out, col, detail, seed); break; }
                if (phase == OrderRules.FX_HIT) {                        // three written rings close round the body
                    float r = size * (2.3f - 1.4f * smooth(age / 5f));
                    for (int i = 0; i < 3; i++) mesh.ribbon(row, up(at, 0.45f + 0.45f * i), tilt(0.12f * (i - 1), i), r, 0.15f, age * 0.09f * (i % 2 == 0 ? 1 : -1) + i, col, segs);
                    burst(up(at, 1f), age / 12f, 1.6f, PALE, seed, Math.round(12 * detail));
                } else {                                                    // it waits: one ring turns over the head
                    mesh.ring(up(at, 2.4f + 0.05f * Mth.sin(age * 0.2f)), tilt(0.2f, age * 0.08f), 0.35f * in, 0.04f, col, segs);
                }
                field(-1, at, size * 1.1f * in, age, col, detail);
            }
            case WEAPON -> {
                if (size % 1f != 0f) {                                   // flagSwords=false: the server sends no whole count, so the old blades of light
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
                    break;
                }
                int blade = Math.round(255 * 0.93f);
                if (phase == OrderRules.FX_HIT) {                        // one sword flies in point first, two faint ones trail it, then sparks
                    for (int i = 2; i >= 0; i--) {
                        float t = smooth((age - i * 1.2f) / 5f);
                        Vector3f u = new Vector3f(dir).negate().add(0, -0.15f, 0).normalize();
                        Vector3f hilt = up(at, 1.15f).add(new Vector3f(dir).mul(1.0f + 2.2f * (1f - t)));
                        FlagSword.draw(mesh, hilt, u, new Vector3f(0, 1, 0).cross(u).normalize(), 0.9f * OrderLookConfig.swordSize(), i == 0 ? blade : 110 - 40 * i, i == 0);
                    }
                    burst(up(at, 1.2f), (age - 4f) / 8f, 1.4f, PALE, seed, Math.round(16 * detail));
                } else {                                                    // they circle you, flat side out, rising into place
                    int n = Mth.clamp(Math.round(size), 1, 5);
                    float scale = 1.1f * OrderLookConfig.swordSize() * in;
                    for (int i = 0; i < n; i++) {
                        float turn = age * 0.045f + Mth.TWO_PI * i / n;
                        Vector3f out1 = new Vector3f(Mth.cos(turn), 0, Mth.sin(turn)), tangent = new Vector3f(-out1.z, 0, out1.x);
                        if (out1.dot(face) > 0.75f) continue;                  // a sword of your own right before your eyes
                        Vector3f hilt = up(at, 0.45f + 0.35f * in + 0.09f * Mth.sin(age * 0.11f + i * 2.1f)).add(new Vector3f(out1).mul(1.3f));
                        FlagSword.draw(mesh, hilt, new Vector3f(out1).mul(0.16f).add(0, 1, 0), tangent, scale, blade, n <= 3 && detail > 0.6f);
                        if (n <= 3) mesh.ring(up(hilt, -0.42f * scale), UP, 0.11f * scale, 0.012f, PALE, 10);
                    }
                }
            }
            case GIANT -> {
                Vector3f side = new Vector3f(-dir.z, 0, dir.x);
                if (phase == OrderRules.FX_HIT) {                        // a red warning circle closes for one second, then the fist
                    float t = age / OrderRules.GIANT_WARN_TICKS;
                    if (t < 1f) {
                        field(-1, at, size * in, age * 2f, RED, detail);
                        mesh.ring(up(at, 0.45f), UP, size * (1f - 0.85f * t), 0.06f, PALE, segs);
                    }
                    float drop = Mth.clamp((age - OrderRules.GIANT_WARN_TICKS + 5f) / 5f, 0f, 1f), h = 7f * (1f - drop * drop);
                    if (drop > 0f && !OrderLookConfig.giantCopy()) {          // else the arm of the copy falls (GiantCopy)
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
                    if (!OrderLookConfig.giantCopy()) {                        // the figure of air; the copy of the player is GiantCopy
                        part(g, side, dir, 0f, 1.13f + sway, 0f, 0.25f, 0.36f, 0.14f, k, 0x708FC8FF);
                        part(g, side, dir, 0f, 1.74f + sway, 0f, 0.24f, 0.24f, 0.24f, k, 0x90B8DDFF);
                        for (int i = -1; i <= 1; i += 2) {
                            part(g, side, dir, 0.37f * i, 1.12f + sway, 0.05f, 0.11f, 0.37f, 0.12f, k, 0x808FC8FF);
                            part(g, side, dir, 0.13f * i, 0.38f, 0f, 0.115f, 0.38f, 0.125f, k, 0x608FC8FF);
                            part(g, side, dir, 0.09f * i, 1.77f + sway, 0.25f, 0.05f, 0.035f, 0.02f, k, WHITE);
                        }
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
            case CATCH -> {                                                  // it waits: one written band round the body; then the shot hangs inside a golden ball
                if (phase == OrderRules.FX_HOLD) { mesh.ribbon(row, up(at, 1f), tilt(0.3f, age * 0.05f), 0.95f * in, 0.1f, age * 0.07f, col, segs); break; }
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
                burst(up(at, 1.4f), gone, 2.6f, col, seed, Math.round(16 * detail));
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
                    field(-1, at, 1.1f * in, age, col, detail);
                }
            }
            case HAZARD -> {                                                  // the orb keeps turning round you as long as the rule stands; its sparks are what cannot hurt you
                Vector3f c = up(at, 1.0f);
                int from = shape == 0 ? 0xFFFF8A3C : shape == 1 ? 0xFFDDF3FF : 0xFF4A8CFF;
                mesh.ball(c, 1.3f * in, col, 0.04f, 0.75f, 5, segs);
                gyro(row, c, 1.15f * in, 0.12f, age, col, segs, 2);
                rising(at, 1.7f, 2.6f, age, from, seed, Math.round(16 * detail));
            }
            case FOOTING -> {
                if (phase == OrderRules.FX_HIT) {                        // one step of hard air: it lights up under you and fades
                    Vector3f p = up(at, -0.09f);
                    mesh.box(p, new Vector3f(0.47f, 0, 0), new Vector3f(0, 0.06f, 0), new Vector3f(0, 0, 0.47f), 0x905FE0DC);
                    for (int i = 0; i < 4; i++) {
                        float x = i < 2 ? (i * 2 - 1) * 0.47f : 0, z = i < 2 ? 0 : (i * 2 - 5) * 0.47f;
                        mesh.box(new Vector3f(p.x + x, p.y + 0.03f, p.z + z), new Vector3f(i < 2 ? 0.03f : 0.47f, 0, 0), new Vector3f(0, 0.045f, 0), new Vector3f(0, 0, i < 2 ? 0.47f : 0.03f), PALE);
                    }
                    mesh.ring(up(at, 0.05f), UP, 0.3f + 0.5f * smooth(age / 12f), 0.04f * out, WHITE, 14);
                    return;
                }
                gyro(row, up(at, 0.22f), 0.55f * in, 0.08f, age, col, segs, 1);
                rising(up(at, -0.6f), 0.6f, 0.7f, -age, col, seed, Math.round(8 * detail));
            }
            case SLICK -> {                                                  // water that lies there: an uneven sheet, brighter patches that drift, light that glides over it, rings and drops
                float r = size * in * out, flow = age * 0.09f;
                mesh.puddle(up(at, 0.045f), r * 1.035f, 0.02f, flow, 0x90E6F6FF, segs + 12);              // the light edge of the water
                mesh.before(0.95f);
                mesh.puddle(up(at, 0.07f), r, 0.045f, flow, ICE, segs + 12);
                mesh.before(0.9f);
                mesh.puddle(up(at, 0.10f), r * 0.80f, 0.01f, flow, 0x302F6FC0, segs);             // deeper in the middle
                mesh.before(0.85f);
                for (int i = 0; i < 3; i++) {
                    float a = i * 2.1f + age * 0.012f, d = r * (0.42f + 0.1f * i);
                    mesh.puddle(up(at, 0.12f + 0.01f * i).add(Mth.cos(a) * d, 0, Mth.sin(a) * d), r * (0.24f - 0.04f * i), 0.01f, flow + i * 2f, 0x50B8EAFF, 12);
                }
                mesh.before(0.8f);
                for (int i = 0; i < 9; i++) {                              // the shine: long thin strokes that follow the shore and glide
                    float u = Mth.frac(rnd(seed, i) + age * 0.006f), a = -2.6f + 2.2f * u, d = r * (0.22f + 0.66f * rnd(seed, i + 9)), l = 0.09f + 0.09f * rnd(seed, i + 18), glow = Mth.sin(u * Mth.PI);
                    for (int k = 0; k < 3; k++)
                        mesh.bar(new Vector3f(at.x + Mth.cos(a + l * k) * d, at.y + 0.17f, at.z + Mth.sin(a + l * k) * d), new Vector3f(at.x + Mth.cos(a + l * (k + 1)) * d, at.y + 0.17f, at.z + Mth.sin(a + l * (k + 1)) * d), (k == 1 ? 0.045f : 0.026f) * glow * out, WHITE);
                }
                for (int i = 0; i < 3; i++) {                              // rings where a drop falls
                    float u = Mth.frac(age * 0.022f + i / 3f);
                    int hit = (int) (age * 0.022f + i / 3f);
                    float a = rnd(seed, hit * 7 + i) * Mth.TWO_PI, d = r * 0.6f * rnd(seed, hit * 11 + i);
                    Vector3f p = up(at, 0.16f).add(Mth.cos(a) * d, 0, Mth.sin(a) * d);
                    mesh.ring(p, UP, 0.15f + 0.9f * u, 0.03f * (1f - u) * out, WHITE, 14);
                    if (u < 0.35f) for (int k = 0; k < 4; k++) { float b = k * Mth.HALF_PI + i, t = u / 0.35f; mesh.cube(new Vector3f(p.x + Mth.cos(b) * 0.4f * t, p.y + 1.6f * t * (1f - t), p.z + Mth.sin(b) * 0.4f * t), 0.045f, 0xFFBFE8FF); }
                }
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
            case HEAL_CUT -> {                                               // a band round the chest: every healing cross breaks on it, and the wounds under it never close
                Vector3f side = new Vector3f(-dir.z, 0, dir.x);
                float wall = 1.32f;
                mesh.ribbon(row, up(at, wall), tilt(0.10f, 0.6f), 0.66f * in, 0.085f, age * 0.05f, col, segs);
                for (int i = 0; i < 5; i++) {
                    float u = Mth.frac(age * 0.016f + i / 5f), a = i * 2.51f, x = at.x + Mth.cos(a) * 0.66f, z = at.z + Mth.sin(a) * 0.66f;
                    if (u < 0.6f) { cross(new Vector3f(x, at.y + 0.1f + (wall - 0.25f) * u / 0.6f, z), side, 0.085f * Math.min(1f, u * 6f) * in, GREEN); continue; }
                    float t = (u - 0.6f) / 0.4f;                         // broken: two halves fall apart, red
                    for (int k = -1; k <= 1; k += 2)
                        mesh.box(new Vector3f(side).mul(k * (0.05f + 0.22f * t)).add(x, at.y + wall - 0.15f + 0.25f * t - 0.9f * t * t, z), new Vector3f(side).mul(0.045f * (1f - t)).add(0, 0.04f * k * t, 0), new Vector3f(0, 0.028f * (1f - t), 0), new Vector3f(dir).mul(0.025f * (1f - t)), RED);
                }
                for (int i = 0; i < 3; i++) for (int k = -1; k <= 1; k += 2) {         // three cuts across the body, front and back: a dark edge, a burning heart
                    float beat = 0.6f + 0.4f * Mth.sin(age * 0.18f + i * 1.3f), half = (0.24f - 0.03f * i) * in, y = 1.10f - 0.17f * i;
                    Vector3f m = up(at, y).add(new Vector3f(dir).mul(0.145f * k));
                    Vector3f l = new Vector3f(side).mul(-half).add(m).add(0, 0.07f, 0), h = new Vector3f(side).mul(half).add(m).add(0, -0.07f, 0);
                    mesh.bar(l, h, 0.030f, 0xFF5A0D14);
                    Vector3f push = new Vector3f(dir).mul(0.022f * k);
                    mesh.bar(l.add(push), h.add(push), 0.010f + 0.010f * beat, 0xFFFF6A50);
                    float d = Mth.frac(age * 0.03f + i * 0.37f + (k > 0 ? 0.5f : 0f));      // a red spark drips from its low end
                    mesh.cube(new Vector3f(h).add(0, -0.9f * d * d, 0), 0.022f * (1f - d) * in, RED);
                }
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
                if (rule == Rule.SANCTUARY) {                                // friends stand inside: a soft dome and one written ring
                    mesh.dome(at, r, col, 0.10f, age * 0.01f % 1f, 3, segs, false);
                    field(row, at, r, age, col, detail);
                    rising(at, r * 0.8f, 5f, age * 0.4f, col, seed, Math.round(12 * detail));
                    break;
                }
                mesh.dome(at, r, 0xFF4B2BD6, 0.55f, age * 0.010f % 1f, 5, 20, false);          // the World: a sky of glass in a golden frame, the law written round it twice, pillars at its edge, the ban overhead
                boolean inside = at.length() < r;
                float edge = inside ? 0.95f : 1.03f, build = smooth(age / 24f);
                mesh.before(0.85f);
                mesh.ring(up(at, r * 0.97f), UP, r * 0.19f, r * 0.012f, 0xFFFFC74A, 12);
                for (int i = 0; i < 8; i++) {
                    float a = Mth.TWO_PI * i / 8f + 0.2f, c = Mth.cos(a), n = Mth.sin(a), h = r * 0.13f * smooth(age / 20f - i * 0.06f);
                    Vector3f p = new Vector3f(at.x + c * r * 0.88f, at.y + h, at.z + n * r * 0.88f), o = new Vector3f(c, 0, n).mul(r * 0.018f), w = new Vector3f(-n, 0, c).mul(r * 0.018f);
                    mesh.box(p, o, new Vector3f(0, h, 0), w, 0xFF2A2050);
                    mesh.box(up(p, h), new Vector3f(o).mul(1.6f), new Vector3f(0, r * 0.010f, 0), new Vector3f(w).mul(1.6f), 0xFFFFC74A);
                    for (int k = 0; k < 3; k++) {                              // a rib from every pillar to the golden crown
                        float e0 = 0.30f + 1.02f * build * k / 3f, e1 = 0.30f + 1.02f * build * (k + 1) / 3f, d = r * 0.985f;
                        mesh.bar(new Vector3f(at.x + c * Mth.cos(e0) * d, at.y + Mth.sin(e0) * d, at.z + n * Mth.cos(e0) * d), new Vector3f(at.x + c * Mth.cos(e1) * d, at.y + Mth.sin(e1) * d, at.z + n * Mth.cos(e1) * d), r * 0.0055f, 0xFFFFC74A);
                    }
                }
                mesh.before(0.8f);
                mesh.ribbon(row, up(at, r * 0.15f), UP, r * 0.985f * edge, r * 0.05f, age * 0.006f, col, 28);
                mesh.ribbon(row, up(at, r * 0.62f), UP, r * 0.785f * edge, r * 0.05f, -age * 0.008f, col, 22);
                ban(shape, up(at, Math.max(6f, r * 0.34f)), Math.max(1.8f, r * 0.10f) * in, age);
            }
            case GRAVITY -> {                                                // a dark ball overhead, everything falls away from it
                float r = size * in;
                mesh.dome(at, r, 0xFF5A3AC0, 0.22f, 1f - age * 0.03f % 1f, 3, 20, false);
                Vector3f o = up(at, 5.5f);
                field(row, at, r, age, col, detail);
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
            case BODY -> body(row, shape, at, dir, age, in, col, detail, seed);
            default -> {
                field(-1, at, 1.25f * in, age, col, detail);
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

    /** The edge of a place: two thick rings that float at two heights and, with a row, the rule written round them. No teeth, stars or balls: this is a power, not a magic circle. */
    private void field(int row, Vector3f at, float r, float age, int col, float detail) {
        if (r <= 0.05f) return;
        float k = Math.min(1.6f, 0.75f + r * 0.17f), y = 0.2f + 0.03f * Mth.sin(age * 0.12f);
        int segs = Math.max(14, Math.round((r > 7f ? 40 : 26) * detail));
        mesh.ring(up(at, y), UP, r, 0.05f * k, col, segs);
        if (r <= 7f) mesh.ring(up(at, y + 0.16f * k), UP, r * 0.8f, 0.035f * k, PALE, segs);
        if (row >= 0) mesh.ribbon(row, up(at, y + 0.35f * k), UP, r * 1.05f, 0.17f * k, age * 0.03f, col, segs);
    }

    /** The runes of a Body stay where its strength is: round both arms (Strong), in tight bands and plates round the chest (Tough), one spinning round each leg (Swift), rising round the body with green crosses (Mend). */
    private void body(int row, int shape, Vector3f at, Vector3f dir, float age, float in, int col, float detail, long seed) {
        Vector3f side = new Vector3f(-dir.z, 0, dir.x);
        int segs = Math.max(10, Math.round(14 * detail));
        switch (OrderRules.BodyShape.values()[shape]) {
            case STRONG -> {                                                 // one small rune round each forearm, a few sparks from the fists
                for (int i = -1; i <= 1; i += 2) {
                    Vector3f arm = up(at, 0f).add(new Vector3f(side).mul(0.36f * i));
                    mesh.ribbon(row, up(arm, 0.92f), tilt(0.12f * i, age * 0.04f), 0.21f * in, 0.042f, age * 0.07f * i, col, segs);
                }
                rising(up(at, 0.7f), 0.5f, 0.7f, age, col, seed, Math.round(5 * detail));
            }
            case TOUGH -> mesh.ribbon(row, up(at, 0.80f), UP, 0.40f * in, 0.05f, age * 0.025f, 0xFFD5DBE8, 18);             // a thin belt: the steel itself lies on the player (SteelLayer)
            case SWIFT -> {
                for (int i = -1; i <= 1; i += 2) {
                    Vector3f leg = up(at, 0f).add(new Vector3f(side).mul(0.14f * i));
                    mesh.ribbon(row, up(leg, 0.42f + 0.05f * i), tilt(0.22f * i, age * 0.12f), 0.24f * in, 0.065f, age * 0.32f * i, col, segs);
                }
                float flap = 0.25f * Mth.sin(age * 0.35f);
                for (int i = -1; i <= 1; i += 2) for (int k = 0; k < 4; k++) {         // a small wing on the outside of each ankle: four feathers, the top one longest, that beat
                    float rise = 0.95f - 0.33f * k + flap * (1f - 0.2f * k), l = (0.26f - 0.04f * k) * in;
                    Vector3f along = new Vector3f(dir).mul(-Mth.cos(rise)).add(0, Mth.sin(rise), 0).add(new Vector3f(side).mul(0.35f * i)).normalize();
                    Vector3f out = new Vector3f(side).mul(i), wide = new Vector3f(along).cross(out).normalize().mul(0.046f * in);
                    Vector3f root = up(at, 0.17f - 0.025f * k).add(new Vector3f(side).mul(0.27f * i)).sub(new Vector3f(dir).mul(0.05f));
                    mesh.box(new Vector3f(along).mul(l).add(root), new Vector3f(along).mul(l), wide, new Vector3f(wide).cross(along).normalize().mul(0.010f * in), k == 0 ? WHITE : k % 2 == 0 ? 0xFFE3F4FF : 0xFFBFE6FF);
                }
                for (int i = 0; i < 8; i++) {                              // wind that runs off behind the feet
                    float u = Mth.frac(rnd(seed, i) + age * 0.06f), x = (rnd(seed, i + 20) - 0.5f) * 0.8f;
                    Vector3f p = up(at, 0.08f + 0.5f * rnd(seed, i + 40)).add(new Vector3f(side).mul(x)).sub(new Vector3f(dir).mul(0.25f + 1.1f * u));
                    mesh.bar(p, new Vector3f(p).sub(new Vector3f(dir).mul(0.45f)), 0.018f * Mth.sin(u * Mth.PI) * in, i % 2 == 0 ? WHITE : 0xFF9ADCFF);
                }
            }
            case MEND -> {                                                   // two strands of green light climb round the body, one written ring climbs with them, small crosses rise off
                for (int i = 0; i < 2; i++) for (int k = 0; k < 9; k++) {
                    float u = Mth.frac(age * 0.010f) + k * 0.05f, v = u + 0.05f, a = u * 9f + i * Mth.PI, b = v * 9f + i * Mth.PI;
                    if (v > 1.4f) continue;
                    mesh.bar(new Vector3f(at.x + Mth.cos(a) * 0.52f, at.y + 0.1f + 1.4f * u, at.z + Mth.sin(a) * 0.52f), new Vector3f(at.x + Mth.cos(b) * 0.52f, at.y + 0.1f + 1.4f * v, at.z + Mth.sin(b) * 0.52f),
                            0.022f * Mth.sin((k + 1) / 10f * Mth.PI) * Mth.clamp((1.4f - v) * 5f, 0f, 1f) * in, k > 5 ? 0xFFE6FFE0 : GREEN);
                }
                float w = Mth.frac(age * 0.010f);
                mesh.ribbon(row, up(at, 0.25f + 1.4f * w), tilt(0.10f, age * 0.04f), 0.56f * in * Math.min(1f, Mth.sin(w * Mth.PI) * 3f), 0.06f, age * 0.05f, col, segs + 4);
                for (int i = 0; i < 5; i++) {
                    float u = Mth.frac(age * 0.014f + i / 5f), a = i * 2.4f + age * 0.02f;
                    cross(new Vector3f(at.x + Mth.cos(a) * 0.66f, at.y + 0.3f + 1.8f * u, at.z + Mth.sin(a) * 0.66f), side, 0.075f * Mth.sin(u * Mth.PI) * in, GREEN);
                }
            }
        }
    }

    /** A small plus sign with a light heart, turned to {@code side}. */
    private void cross(Vector3f p, Vector3f side, float s, int argb) {
        if (s < 0.004f) return;
        Vector3f deep = new Vector3f(side.z, 0, -side.x).mul(0.3f * s);
        mesh.box(p, new Vector3f(side).mul(s), new Vector3f(0, 0.33f * s, 0), deep, argb);
        mesh.box(p, new Vector3f(side).mul(0.33f * s), new Vector3f(0, s, 0), deep, argb);
    }

    /** What the World forbids hangs under its sky and always faces you, behind a red bar: somebody who steps into a gate (warping), a magicule with its sparks (casting), a sword (striking). */
    private void ban(int shape, Vector3f c, float r, float age) {
        Vector3f n = new Vector3f(-c.x, 0, -c.z);
        if (n.lengthSquared() < 1e-4f) n.set(0, 0, 1);
        n.normalize();
        Vector3f x = new Vector3f(n.z, 0, -n.x);
        mesh.before(0.6f);
        for (int i = 0; i < 2; i++) plate(flat(c, x, n, 0, 0, -0.12f * r), x, n, 0, 0, 0.72f * r, 0.72f * r, i * Mth.HALF_PI / 2f, 0xFF0E1435);       // the navy board behind the sign
        mesh.before(0.59f);
        mesh.ring(c, n, r, r * 0.09f, 0xFFFFC74A, 16);
        switch (shape) {
            case OrderRules.WARPING -> {
                Vector3f gate = flat(c, x, n, 0.22f * r, 0.02f * r, 0);
                mesh.ball(gate, r * 0.50f, 0xFF7A3CFF, 0.55f, 1f, 1, 12);
                mesh.before(0.58f);
                mesh.ring(gate, n, r * 0.52f, r * 0.07f, 0xFFB06CFF, 12);
                mesh.before(0.55f);
                float step = 0.03f * r * Mth.sin(age * 0.15f);                 // the one who wants to leave: head, body, two legs, an arm already inside
                plate(c, x, n, -0.40f * r + step, 0.34f * r, 0.13f * r, 0.13f * r, 0, WHITE);
                plate(c, x, n, -0.40f * r + step, 0.03f * r, 0.12f * r, 0.17f * r, 0, WHITE);
                plate(c, x, n, -0.16f * r + step, 0.10f * r, 0.17f * r, 0.055f * r, 0, WHITE);
                plate(c, x, n, -0.52f * r + step, -0.30f * r, 0.06f * r, 0.19f * r, -0.4f, WHITE);
                plate(c, x, n, -0.28f * r + step, -0.30f * r, 0.06f * r, 0.19f * r, 0.4f, WHITE);
            }
            case OrderRules.CASTING -> {
                float beat = 1f + 0.06f * Mth.sin(age * 0.2f);
                mesh.ball(c, r * 0.42f * beat, 0xFF5FC8FF, 0.45f, 1f, 2, 12);
                mesh.before(0.57f);
                plate(c, x, n, 0, 0, 0.15f * r * beat, 0.15f * r * beat, age * 0.04f, 0xFFEAF6FF);
                plate(c, x, n, 0, 0, 0.15f * r * beat, 0.15f * r * beat, age * 0.04f + Mth.HALF_PI / 2f, 0xFFBFE0FF);
                for (int i = 0; i < 9; i++) {                              // sparks on three crossing paths
                    float q = i * Mth.TWO_PI / 3f + age * 0.07f, t = i / 3 * Mth.PI / 3f, u = Mth.cos(q) * 0.70f * r, v = Mth.sin(q) * 0.24f * r;
                    float s = (i % 3 == 0 ? 0.095f : 0.065f) * r;
                    plate(c, x, n, u * Mth.cos(t) - v * Mth.sin(t), u * Mth.sin(t) + v * Mth.cos(t), s, s, Mth.HALF_PI / 2f, i % 2 == 0 ? 0xFF9FD4FF : 0xFFC9A0FF);
                }
            }
            default -> {
                float t = -Mth.HALF_PI / 2f, d = 0.7071f * r;                   // the sword stands across the bar
                plate(c, x, n, 0.20f * d, 0.20f * d, 0.10f * r, 0.46f * r, t, 0xFFDDE6F5);
                mesh.before(0.57f);
                plate(c, x, n, 0.20f * d, 0.20f * d, 0.028f * r, 0.44f * r, t, WHITE);
                plate(c, x, n, 0.68f * d, 0.68f * d, 0.070f * r, 0.070f * r, 0, 0xFFDDE6F5);
                plate(c, x, n, -0.31f * d, -0.31f * d, 0.26f * r, 0.055f * r, t, 0xFFFFC74A);
                plate(c, x, n, -0.50f * d, -0.50f * d, 0.050f * r, 0.15f * r, t, 0xFF9A5A32);
                plate(c, x, n, -0.70f * d, -0.70f * d, 0.085f * r, 0.085f * r, t, 0xFFFFC74A);
            }
        }
        mesh.before(0.5f);
        mesh.bar(flat(c, x, n, -0.68f * r, 0.68f * r, 0.1f * r), flat(c, x, n, 0.68f * r, -0.68f * r, 0.1f * r), r * 0.075f, RED);
    }

    /** The point (right, high, near) of a sign that hangs at c. */
    private static Vector3f flat(Vector3f c, Vector3f x, Vector3f n, float right, float high, float near) { return new Vector3f(x).mul(right).add(n.x * near, high, n.z * near).add(c); }

    /** One thick piece of a sign: where, half its width and height, and how far it is turned. */
    private void plate(Vector3f c, Vector3f x, Vector3f n, float right, float high, float wide, float tall, float turn, int col) {
        float cs = Mth.cos(turn), sn = Mth.sin(turn);
        mesh.box(flat(c, x, n, right, high, 0), new Vector3f(x).mul(cs * wide).add(0, sn * wide, 0), new Vector3f(x).mul(-sn * tall).add(0, cs * tall, 0), new Vector3f(n).mul(0.05f * Math.min(wide, tall) + 0.02f), col);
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

    /** Four chains shoot out of the ground, close on two iron bands round the body and pull it down; at the end they fall back into the ground. */
    private void chains(int row, Vector3f at, float height, float size, float age, float out, int col, float detail, long seed) {
        float reach = smooth(age / 6f) * out, tight = smooth((age - 5f) / 4f), pull = 0.03f * Mth.sin(age * 0.9f) * tight;
        int links = Math.max(4, Math.round(6 * detail)), dark = 0xFFB9822A;
        for (int i = 0; i < 4; i++) {
            float a = Mth.HALF_PI * i + 0.785f, c = Mth.cos(a), s = Mth.sin(a);
            Vector3f foot = new Vector3f(at.x + c * size * 1.55f, at.y + 0.08f, at.z + s * size * 1.55f);
            Vector3f hold = new Vector3f(at.x + c * size * 0.56f, at.y + height * (i % 2 == 0 ? 0.66f : 0.36f) + pull, at.z + s * size * 0.56f);
            mesh.box(foot, new Vector3f(0.11f * c, 0, 0.11f * s), new Vector3f(0, 0.14f, 0), new Vector3f(-0.11f * s, 0, 0.11f * c), 0xFF5A4A36);      // the stake
            Vector3f d = new Vector3f(hold).sub(foot).mul(reach);
            float step = d.length() / links;
            if (step < 0.02f) continue;
            Vector3f n = new Vector3f(d).normalize(), x = new Vector3f(-s, 0, c), y = new Vector3f(n).cross(x);
            for (int k = 0; k < links; k++) link(new Vector3f(d).mul((k + 0.5f) / links).add(foot), n, k % 2 == 0 ? x : y, k % 2 == 0 ? y : x, step * 0.62f, k % 2 == 0 ? col : dark);
        }
        int segs = Math.max(10, Math.round(12 * detail));
        for (int i = 0; i < 2; i++) mesh.ring(up(at, height * (i == 0 ? 0.66f : 0.36f) + pull), UP, size * (0.95f - 0.38f * tight), 0.055f, dark, segs);
        mesh.ribbon(row, up(at, height * 0.51f + pull), UP, size * (1.1f - 0.5f * tight), 0.1f, age * 0.05f, col, segs);
        burst(up(at, 0.15f), age / 10f, size * 1.9f, STONE, seed, Math.round(10 * detail));
    }

    /** One chain link: a flat ring of four bars. {@code n} = along the chain, {@code w} = its width, {@code t} = its thickness (unit vectors), {@code half} = half its length. */
    private void link(Vector3f c, Vector3f n, Vector3f w, Vector3f t, float half, int col) {
        float bar = 0.028f, wide = 0.075f;
        for (int i = -1; i <= 1; i += 2) {
            mesh.box(new Vector3f(w).mul(wide * i).add(c), new Vector3f(n).mul(half), new Vector3f(w).mul(bar), new Vector3f(t).mul(bar), col);
            mesh.box(new Vector3f(n).mul((half - bar) * i).add(c), new Vector3f(w).mul(wide - bar), new Vector3f(n).mul(bar), new Vector3f(t).mul(bar), col);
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
