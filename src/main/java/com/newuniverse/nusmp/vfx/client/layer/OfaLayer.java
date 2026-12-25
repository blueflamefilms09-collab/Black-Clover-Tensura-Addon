package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.skill.ofa.OfaRules;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.AbstractVfxLayer;
import com.newuniverse.nusmp.vfx.client.OrderMesh;
import com.newuniverse.nusmp.vfx.client.VfxInstance;
import com.newuniverse.nusmp.vfx.client.VfxRenderContext;
import com.newuniverse.nusmp.vfx.client.VfxVertexBuffer;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

import java.util.Set;

/** One For All: green lightning over the body and red lines on the limbs (Full Cowl), solid blocky rings of pushed air (the Smash). Nothing on the ground, nothing flat. At most 400 quads an effect. */
public final class OfaLayer extends AbstractVfxLayer {
    private static final int CAP = OrderMesh.MAX_QUADS * 16, AIR = 0xFFF4F8FF, SHADE = 0xFFC8E6D8, RED = 0xFFFF3A2E, GREEN = 0xFF5CF08A, STONE = 0xFF6E7688, STONE_LIT = 0xFF9AA2B4, CORE = 0xFFD8FFE6, BLACK = 0xFF14161E, TEAL = 0xFF4FE0C8, PINK = 0xFFFF9AD0, PINK_LIT = 0xFFFFD6EC;

    private final OrderMesh mesh = new OrderMesh();
    private float thin = 1f;

    @Override public Set<VfxShape> shapes() { return Set.of(VfxShape.ONE_FOR_ALL); }
    @Override public int hardVertexCap(VfxShape shape) { return CAP; }
    @Override public int vertexBudget(VfxShape shape) { return CAP; }
    @Override public int defaultColor(VfxShape shape) { return GREEN; }

    @Override
    public void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        float age = inst.ageTicks(ctx.partialTick), k = Mth.clamp(age / inst.duration, 0f, 1f);
        Vector3f at = ctx.rel(inst.from(ctx));
        int phase = (int) inst.seed;
        if (at.lengthSquared() > (phase == OfaRules.FX_SMOKE ? 64 * 64 : 48 * 48)) return;
        mesh.begin(phase == OfaRules.FX_COWL || phase >= OfaRules.FX_WHIP ? 1f : 1f - k * k);
        switch (phase) {
            case OfaRules.FX_COWL -> {
                var mc = net.minecraft.client.Minecraft.getInstance();
                if (mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity() != null && inst.payload.followEntity() == mc.getCameraEntity().getId()) return;
                thin = inst.payload.to().y - inst.payload.from().y > 0.5 ? 0.45f : 1f;
                lightning(at, (long) (ctx.level.getGameTime() / 2) * 31 + inst.payload.followEntity());
                thin = 1f;
            }
            case OfaRules.FX_BLAST -> {                                       // three rings of blocks fly out, each wider than the last
                Vector3f dir = ctx.rel(inst.to(ctx)).sub(at);
                float len = dir.length();
                if (len < 0.1f) return;
                dir.normalize();
                for (int r = 0; r < 3; r++) {
                    float t = k * 1.4f - r * 0.2f;
                    if (t > 0 && t < 1) ring(new Vector3f(dir).mul(0.8f + t * len).add(at), dir, inst.power * (0.35f + t * 0.75f), 0.08f * (1f - t * 0.45f), 14, age * 0.2f + r);
                }
            }
            case OfaRules.FX_AIR -> {                                         // one bullet of air with a tail, inside a ring
                Vector3f to = ctx.rel(inst.to(ctx)), dir = new Vector3f(to).sub(at);
                if (dir.lengthSquared() > 0.01f) ring(new Vector3f(dir).mul(Mth.clamp(k * 1.2f, 0.12f, 1f)).add(at), new Vector3f(dir).normalize(), inst.power * 2.2f, 0.08f, 12, age * 0.5f);
                for (int n = 0; n < 10; n++) {
                    float t = Mth.clamp(k * 1.2f - n * 0.05f, 0f, 1f);
                    mesh.cube(new Vector3f(dir).mul(t).add(at), inst.power * (1f - n * 0.075f), n < 2 ? AIR : SHADE);
                }
            }
            case OfaRules.FX_SPIN -> ring(new Vector3f(at).add(0, 0.9f, 0), new Vector3f(0, 1, 0), inst.power * (0.3f + 0.7f * k), 0.12f, 24, age * 0.6f);
            case OfaRules.FX_FLOAT -> {                                       // five thin whips out of the back and shoulders, drifting round the body; hidden in your own first person
                var mc = net.minecraft.client.Minecraft.getInstance();
                if (mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity() != null && inst.payload.followEntity() == mc.getCameraEntity().getId()) return;
                float yaw = inst.followYaw(ctx);
                if (Float.isNaN(yaw)) return;
                floating(at, yaw * Mth.DEG_TO_RAD, (ctx.level.getGameTime() + ctx.partialTick) * 0.09f + inst.payload.followEntity());
            }
            case OfaRules.FX_HOVER -> {                                       // small cubes of pink air fall from the soles (the world's clock, so the effects join); no ring
                float time = (ctx.level.getGameTime() + ctx.partialTick) * 0.06f;
                for (int n = 0; n < 16; n++) {
                    float fall = (time + n * 0.0625f) % 1f, a = n * 2.4f, r = 0.1f + fall * 0.22f;
                    mesh.cube(new Vector3f(at).add(Mth.cos(a) * r + (n % 2 == 0 ? -0.14f : 0.14f), -fall * 0.9f, Mth.sin(a) * r), 0.055f * (1f - fall * 0.6f), n % 3 == 0 ? PINK_LIT : PINK);
                }
            }
            case OfaRules.FX_DASH -> {                                        // four pink streaks behind the body
                Vector3f back = ctx.rel(inst.to(ctx)).sub(at);
                for (int n = 0; n < 4; n++) {
                    Vector3f from = new Vector3f(at).add(n % 2 == 0 ? -0.35f : 0.35f, 0.5f + n * 0.3f, 0);
                    mesh.bar(from, new Vector3f(back).mul(0.6f + 0.13f * n).add(from), 0.045f, inst.payload.color() == PINK ? (n % 2 == 0 ? PINK : PINK_LIT) : inst.payload.color());
                }
            }
            case OfaRules.FX_SMOKE -> {                                       // one soft violet mass: light on top, dark below, faint at the edge, rolling out in its first second
                var mc = net.minecraft.client.Minecraft.getInstance();
                var cam = mc.getCameraEntity();
                Vector3f eye = cam != null && inst.payload.followEntity() == cam.getId() && mc.options.getCameraType().isFirstPerson() ? ctx.rel(cam.getEyePosition(ctx.partialTick)) : null;
                float since = (float) (inst.payload.to().y - inst.payload.from().y) + age, grow = Math.min(1f, since / 20f), r = inst.power * (0.3f + 0.7f * grow);
                float time = (ctx.level.getGameTime() + ctx.partialTick) * 0.015f;
                for (int batch = 0; batch < 3; batch++) {                  // two cubes a puff, 96 puffs, under one mesh's quads a batch
                    if (batch > 0) { mesh.draw(buf); mesh.begin(1f); }
                    for (int m = batch; m < 96; m += 3) {
                        float u = (m + 0.5f) / 96f, a = m * 2.399963f + time * (m % 2 == 0 ? 1 : -1), out = Mth.sqrt(u) * r;
                        float high = ((m * 7) % 11) / 11f * r * 0.5f * (1f - u * 0.65f) + 0.35f + 0.18f * Mth.sin(time * 5 + m);
                        Vector3f c = new Vector3f(at).add(Mth.cos(a) * out, high, Mth.sin(a) * out);
                        float half = (0.32f + r * 0.045f) * (1f - 0.35f * u) * (0.8f + 0.2f * ((m * 5) % 4) / 3f);
                        if (eye != null && c.distance(eye) < half * 2f + 1.6f) continue;   // never over the holder's own screen
                        int rgb = high > r * 0.24f + 0.35f ? 0xE2C6FA : high > 0.8f ? 0xBC93E6 : 0x8A62B8;
                        mesh.cube(c, half, ((int) (165 - 85 * u) << 24) | rgb);
                        mesh.cube(new Vector3f(c).add(half * 0.9f * Mth.cos(m), half * 0.7f, half * 0.9f * Mth.sin(m)), half * 0.62f, ((int) (130 - 70 * u) << 24) | 0xE2C6FA);
                    }
                }
            }
            case OfaRules.FX_FAJIN -> {                                       // the legs glow from the boots up with the charge: red, white-hot when full
                float yaw = inst.followYaw(ctx);
                if (Float.isNaN(yaw)) return;
                Vector3f right = new Vector3f(-Mth.cos(yaw * Mth.DEG_TO_RAD), 0, -Mth.sin(yaw * Mth.DEG_TO_RAD));
                int cubes = Math.round(inst.power * 8);
                for (int side = -1; side <= 1; side += 2)
                    for (int n = 0; n < cubes; n++)
                        mesh.cube(new Vector3f(at).add(new Vector3f(right).mul(side * 0.15f)).add(0, 0.08f + n * 0.095f, 0), 0.165f - n * 0.004f, inst.power >= 1f ? 0x66FFF0E0 : 0x55FF3A2E);   // wider than the leg, so it shows
            }
            case OfaRules.FX_GEAR -> {                                        // blue sparks at the hair, a thin blue line with a hard corner behind
                float yaw = inst.followYaw(ctx);
                if (Float.isNaN(yaw)) return;
                float t = (ctx.level.getGameTime() + ctx.partialTick) * 0.4f;
                Vector3f back = new Vector3f(Mth.sin(yaw * Mth.DEG_TO_RAD), 0, -Mth.cos(yaw * Mth.DEG_TO_RAD)), side = new Vector3f(-back.z, 0, back.x);
                var mc = net.minecraft.client.Minecraft.getInstance();
                if (!(mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity() != null && inst.payload.followEntity() == mc.getCameraEntity().getId()))
                    for (int n = 0; n < 6; n++) mesh.cube(new Vector3f(at).add(Mth.cos(n * 1.05f + t) * 0.3f, 1.95f + 0.1f * Mth.sin(t * 2 + n), Mth.sin(n * 1.05f + t) * 0.3f), 0.035f, 0xFF4FA8FF);
                Vector3f a = new Vector3f(at).add(0, 0.9f, 0).add(new Vector3f(back).mul(0.35f)), b = new Vector3f(a).add(new Vector3f(back).mul(0.7f * inst.power + 0.3f)).add(new Vector3f(side).mul(0.3f)), c = new Vector3f(b).add(new Vector3f(back).mul(1.2f * inst.power));
                mesh.bar(a, b, 0.02f, 0xFF4FA8FF);
                mesh.bar(b, c, 0.02f, 0xFF4FA8FF);
            }
            case OfaRules.FX_SHIFT -> {                                       // a blue line with two hard corners to what was shifted
                Vector3f to = ctx.rel(inst.to(ctx)), one = new Vector3f(at).lerp(to, 0.35f).add(0, 0.4f, 0), two = new Vector3f(at).lerp(to, 0.7f).add(0, -0.3f, 0);
                mesh.bar(at, one, 0.04f, 0xFF4FA8FF);
                mesh.bar(one, two, 0.04f, 0xFF4FA8FF);
                mesh.bar(two, to, 0.04f, 0xFF4FA8FF);
                for (int n = 0; n < 8; n++) mesh.cube(new Vector3f(to).add(Mth.cos(n * 0.785f) * (0.4f + k), Mth.sin(n * 0.785f) * (0.4f + k), 0), 0.06f, 0xFFBFE0FF);
            }
            case OfaRules.FX_DRIVE -> {                                       // Overdrive: a thick straight blue beam behind, one arm red to white
                float yaw = inst.followYaw(ctx);
                if (Float.isNaN(yaw)) return;
                Vector3f back = new Vector3f(Mth.sin(yaw * Mth.DEG_TO_RAD), 0, -Mth.cos(yaw * Mth.DEG_TO_RAD)), right = new Vector3f(-Mth.cos(yaw * Mth.DEG_TO_RAD), 0, -Mth.sin(yaw * Mth.DEG_TO_RAD));
                Vector3f from = new Vector3f(at).add(0, 1.1f, 0).add(new Vector3f(back).mul(0.45f));
                mesh.bar(from, new Vector3f(from).add(new Vector3f(back).mul(2.6f)), 0.09f, 0x884FA8FF);
                mesh.bar(from, new Vector3f(from).add(new Vector3f(back).mul(2.6f)), 0.035f, 0xFFE8F4FF);
                for (int n = 0; n < 6; n++) mesh.cube(new Vector3f(at).add(new Vector3f(right).mul(0.38f)).add(0, 1.35f - n * 0.11f, 0), 0.085f, n < 3 ? 0x99FF3A2E : 0x99FFF0E0);
            }
            case OfaRules.FX_OVERLAY -> {                                     // Deku Overlay: thin black branches out of the back with teal edges, green-ringed white eyes
                float yaw = inst.followYaw(ctx);
                if (Float.isNaN(yaw)) return;
                float t = (ctx.level.getGameTime() + ctx.partialTick) * 0.08f;
                Vector3f back = new Vector3f(Mth.sin(yaw * Mth.DEG_TO_RAD), 0, -Mth.cos(yaw * Mth.DEG_TO_RAD)), right = new Vector3f(-Mth.cos(yaw * Mth.DEG_TO_RAD), 0, -Mth.sin(yaw * Mth.DEG_TO_RAD));
                for (int arm = 0; arm < 8; arm++) {
                    Vector3f a = new Vector3f(at).add(0, 1.25f, 0).add(new Vector3f(back).mul(0.25f));
                    float side = arm % 2 == 0 ? 1 : -1, up = (arm / 2) * 0.55f - 0.55f;
                    for (int seg = 1; seg <= 4; seg++) {
                        Vector3f b = new Vector3f(a).add(new Vector3f(right).mul(side * 0.42f)).add(new Vector3f(back).mul(0.14f)).add(0, up * 0.5f + 0.22f * Mth.sin(t * 3 + arm + seg * 2), 0);
                        mesh.bar(a, b, 0.05f - seg * 0.008f, 0xFF12161C);
                        mesh.bar(new Vector3f(a).add(0, 0.05f, 0), new Vector3f(b).add(0, 0.05f, 0), 0.008f, 0xFF2FB7A8);
                        a = b;
                    }
                }
                for (int side = -1; side <= 1; side += 2) mesh.cube(new Vector3f(at).add(new Vector3f(right).mul(side * 0.13f)).add(new Vector3f(back).mul(-0.28f)).add(0, 1.68f, 0), 0.045f, 0xFFEFFFF4);
            }
            case OfaRules.FX_SENSE -> {                                       // a blocky bolt: beside the head for others; in your own first person at the side of the screen the danger is on
                var mc = net.minecraft.client.Minecraft.getInstance();
                var cam = mc.getCameraEntity();
                Vector3f toFoe = ctx.rel(inst.to(ctx)).sub(at);
                double foeYaw = Math.atan2(-toFoe.x, toFoe.z);
                int colour = inst.payload.color();
                if (cam != null && mc.options.getCameraType().isFirstPerson() && inst.payload.followEntity() == cam.getId()) {
                    float turn = (float) foeYaw - cam.getViewYRot(ctx.partialTick) * Mth.DEG_TO_RAD;
                    var v = cam.getViewVector(ctx.partialTick);
                    Vector3f look = new Vector3f((float) v.x, (float) v.y, (float) v.z), right = new Vector3f(look).cross(0, 1, 0).normalize(), up = new Vector3f(right).cross(look);
                    Vector3f mid = ctx.rel(cam.getEyePosition(ctx.partialTick)).add(new Vector3f(look).mul(1.2f))
                            .add(new Vector3f(right).mul(Mth.sin(turn) * 0.65f)).add(new Vector3f(up).mul(Mth.cos(turn) * 0.34f));
                    bolt(mid, right, up, 0.15f, colour);
                } else {
                    Vector3f side = new Vector3f(-Mth.sin((float) foeYaw), 0, Mth.cos((float) foeYaw));
                    float yaw = cam == null ? 0 : cam.getViewYRot(ctx.partialTick) * Mth.DEG_TO_RAD;   // flat to the viewer, never edge-on
                    bolt(new Vector3f(at).add(0, 2.15f, 0).add(new Vector3f(side).mul(0.45f)), new Vector3f(-Mth.cos(yaw), 0, -Mth.sin(yaw)), new Vector3f(0, 1, 0), 0.3f, colour);
                }
            }
            case OfaRules.FX_WHIP, OfaRules.FX_WHIP3 -> {
                int id = (int) inst.payload.power();
                var foe = id > 0 ? ctx.level.getEntity(id) : null;
                Vector3f end = ctx.rel(foe != null ? foe.getPosition(ctx.partialTick).add(0, foe.getBbHeight() * 0.55, 0) : inst.payload.to());
                Vector3f start = new Vector3f(at).add(0, 1.15f, 0);
                if (end.distanceSquared(start) > 40 * 40) return;
                int n = phase == OfaRules.FX_WHIP3 ? 3 : 1;
                float out = Mth.clamp(age / 3f, 0f, 1f);                       // it shoots out in three ticks
                var mc = net.minecraft.client.Minecraft.getInstance();                    // your own whips start at your feet of view: half as thick, or they fill the screen
                float thick = mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity() != null && inst.payload.followEntity() == mc.getCameraEntity().getId() ? 0.45f : 1f;
                for (int w = 0; w < n; w++) rope(start, new Vector3f(start).lerp(end, out), age * 0.5f + w * 2.1f, n == 1 ? 10 : 8, thick);
                if (foe != null && out >= 1f) for (int c = 0; c < 2; c++) coil(new Vector3f(end).add(0, c * 0.34f - 0.3f, 0), foe.getBbWidth() * 0.75f);
            }
            case OfaRules.FX_BREAK -> {                                       // stone chunks burst out of the wall the foe is thrown at
                var random = new java.util.Random(inst.payload.followEntity() + (long) (at.x * 31));
                for (int n = 0; n < 20; n++) {
                    Vector3f v = new Vector3f(random.nextFloat() - 0.5f, random.nextFloat() - 0.3f, random.nextFloat() - 0.5f).mul(2.6f * inst.power * k);
                    mesh.cube(v.add(0, -1.2f * k * k, 0).add(at), 0.09f + random.nextFloat() * 0.1f, n % 2 == 0 ? STONE : STONE_LIT);
                }
            }
            default -> {                                                      // the axe kick: a wall of chips thrown up and out
                for (int n = 0; n < 24; n++) {
                    float a = Mth.TWO_PI * n / 24, r = inst.power * (0.2f + 0.8f * k), h = Mth.sin(k * Mth.PI) * (0.4f + (n % 3) * 0.35f);
                    mesh.cube(new Vector3f(Mth.cos(a) * r, 0.15f + h, Mth.sin(a) * r).add(at), 0.14f, n % 2 == 0 ? AIR : SHADE);
                }
            }
        }
        mesh.draw(buf);
    }

    /** Each row: where it leaves the body (right, up), how far it reaches, how much it rises, its side. The clock is the world's, so the half-second effects join without a jump. */
    private static final float[][] FLOAT = {{-.2f, 1.35f, 1.25f, .55f, -1}, {.2f, 1.35f, 1.25f, .55f, 1}, {0, 1.15f, 1.45f, .05f, 0}, {-.15f, .95f, 1.15f, -.55f, -1}, {.15f, .95f, 1.15f, -.55f, 1}};

    private void floating(Vector3f feet, float yaw, float time) {
        Vector3f right = new Vector3f(-Mth.cos(yaw), 0, -Mth.sin(yaw)), forward = new Vector3f(-Mth.sin(yaw), 0, Mth.cos(yaw));
        for (int w = 0; w < FLOAT.length; w++) {
            float[] f = FLOAT[w];
            float ph = time + w * 1.3f;
            float ex = f[4] * f[2] * (0.85f + 0.15f * Mth.sin(ph)) + (f[4] == 0 ? 0.35f * Mth.sin(ph) : 0), ey = f[1] + f[3] + 0.18f * Mth.sin(ph + 1), ez = 0.25f + 0.55f * Mth.cos(ph);
            Vector3f last = null;
            for (int i = 0; i <= 6; i++) {
                float u = i / 6f, bend = Mth.sin(u * Mth.PI);
                float x = Mth.lerp(u, f[0], ex) + Mth.sin(u * 6 + ph) * 0.16f * bend + Mth.sin(ph + u * 9) * 0.12f * u * u;
                float y = Mth.lerp(u, f[1], ey) + Mth.cos(u * 6 + ph) * 0.16f * bend + Mth.cos(ph + u * 9) * 0.12f * u * u;
                float z = Mth.lerp(u, -0.15f, ez) - 0.45f * bend;
                Vector3f next = new Vector3f(feet).add(new Vector3f(right).mul(x)).add(0, y, 0).add(new Vector3f(forward).mul(z));
                if (last != null) {
                    mesh.bar(last, next, 0.028f, BLACK);
                    mesh.bar(new Vector3f(last).add(0, 0.036f, 0), new Vector3f(next).add(0, 0.036f, 0), 0.01f, TEAL);
                }
                last = next;
            }
        }
    }

    /** Three thick bars in a zig-zag. */
    private void bolt(Vector3f mid, Vector3f right, Vector3f up, float s, int colour) {
        float[][] k = {{0.35f, 1f}, {-0.3f, 0.05f}, {0.3f, -0.05f}, {-0.35f, -1f}};
        Vector3f last = null;
        for (float[] c : k) {
            Vector3f next = new Vector3f(mid).add(new Vector3f(right).mul(c[0] * s)).add(new Vector3f(up).mul(c[1] * s));
            if (last != null) mesh.bar(last, next, s * 0.14f, colour);
            last = next;
        }
    }

    /** A thick black rib with a bright teal edge, bending like rope; straight at both ends. */
    private void rope(Vector3f from, Vector3f to, float phase, int parts, float thick) {
        Vector3f dir = new Vector3f(to).sub(from);
        if (dir.lengthSquared() < 0.01f) return;
        Vector3f side = (Math.abs(dir.y) > dir.length() * 0.95f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).cross(dir).normalize(), up = new Vector3f(dir).cross(side).normalize();
        Vector3f last = new Vector3f(from);
        for (int i = 1; i <= parts; i++) {
            float t = i / (float) parts, bend = Mth.sin(t * Mth.PI) * 0.45f;
            Vector3f next = new Vector3f(from).lerp(to, t).add(new Vector3f(side).mul(Mth.sin(t * 7f + phase) * bend)).add(new Vector3f(up).mul(Mth.cos(t * 7f + phase) * bend));
            mesh.bar(last, next, 0.055f * thick, BLACK);
            mesh.bar(new Vector3f(last).add(0, 0.07f * thick, 0), new Vector3f(next).add(0, 0.07f * thick, 0), 0.018f * thick, TEAL);
            last = next;
        }
    }

    private void coil(Vector3f c, float r) {
        for (int i = 0; i < 8; i++) {
            float a = Mth.TWO_PI * i / 8, b = Mth.TWO_PI * (i + 1) / 8;
            Vector3f from = new Vector3f(Mth.cos(a) * r, 0, Mth.sin(a) * r).add(c), to = new Vector3f(Mth.cos(b) * r, 0.04f, Mth.sin(b) * r).add(c);
            mesh.bar(from, to, 0.05f, i % 2 == 0 ? BLACK : TEAL);
        }
    }

    private void ring(Vector3f c, Vector3f axis, float r, float half, int n, float turn) {
        Vector3f x = (Math.abs(axis.y) > 0.95f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).cross(axis).normalize(), y = new Vector3f(axis).cross(x).normalize();
        for (int i = 0; i < n; i++) {
            float a = turn + Mth.TWO_PI * i / n;
            mesh.cube(new Vector3f(x).mul(Mth.cos(a) * r).add(new Vector3f(y).mul(Mth.sin(a) * r)).add(c), half * (i % 3 == 0 ? 1.3f : 1f), i % 2 == 0 ? AIR : SHADE);
        }
    }

    /** Jagged green bolts round the body and four thin red lines down the limbs; they jump every other tick. */
    private void lightning(Vector3f feet, long seed) {
        var random = new java.util.Random(seed);
        for (int b = 0; b < (thin < 1f ? 5 : 9); b++) {
            float a = random.nextFloat() * Mth.TWO_PI, y = 0.2f + random.nextFloat() * 1.4f;
            Vector3f from = new Vector3f(Mth.cos(a) * 0.5f, y, Mth.sin(a) * 0.5f).add(feet);
            for (int s = 0; s < 4; s++) {
                a += (random.nextFloat() - 0.3f) * 0.9f;
                y += (random.nextFloat() - 0.5f) * 0.45f;
                Vector3f to = new Vector3f(Mth.cos(a) * (0.42f + random.nextFloat() * 0.35f), y, Mth.sin(a) * (0.42f + random.nextFloat() * 0.35f)).add(feet);
                mesh.bar(from, to, (s == 0 ? 0.06f : 0.045f) * thin, b % 3 == 0 ? CORE : GREEN);
                from = to;
            }
        }
        for (int l = 0; l < 4; l++) {
            float a = Mth.HALF_PI * l + 0.7f, x = Mth.cos(a) * 0.3f, z = Mth.sin(a) * 0.3f, y = l % 2 == 0 ? 0.1f : 0.8f;
            mesh.bar(new Vector3f(x, y, z).add(feet), new Vector3f(x * 0.9f, y + 0.62f, z * 0.9f).add(feet), 0.032f * thin, RED);
        }
    }
}
