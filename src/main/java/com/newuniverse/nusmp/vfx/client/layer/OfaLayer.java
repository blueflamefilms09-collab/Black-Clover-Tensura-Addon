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
    private static final int CAP = OrderMesh.MAX_QUADS * 4, AIR = 0xFFF4F8FF, SHADE = 0xFFC8E6D8, RED = 0xFFFF3A2E, GREEN = 0xFF5CF08A, STONE = 0xFF6E7688, STONE_LIT = 0xFF9AA2B4, CORE = 0xFFD8FFE6;

    private final OrderMesh mesh = new OrderMesh();

    @Override public Set<VfxShape> shapes() { return Set.of(VfxShape.ONE_FOR_ALL); }
    @Override public int hardVertexCap(VfxShape shape) { return CAP; }
    @Override public int vertexBudget(VfxShape shape) { return CAP; }
    @Override public int defaultColor(VfxShape shape) { return GREEN; }

    @Override
    public void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        float age = inst.ageTicks(ctx.partialTick), k = Mth.clamp(age / inst.duration, 0f, 1f);
        Vector3f at = ctx.rel(inst.from(ctx));
        if (at.lengthSquared() > 48 * 48) return;
        int phase = (int) inst.seed;
        mesh.begin(phase == OfaRules.FX_COWL ? 1f : 1f - k * k);
        switch (phase) {
            case OfaRules.FX_COWL -> {
                var mc = net.minecraft.client.Minecraft.getInstance();
                if (mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity() != null && inst.payload.followEntity() == mc.getCameraEntity().getId()) return;
                lightning(at, (long) (ctx.level.getGameTime() / 2) * 31 + inst.payload.followEntity());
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
        for (int b = 0; b < 9; b++) {
            float a = random.nextFloat() * Mth.TWO_PI, y = 0.2f + random.nextFloat() * 1.4f;
            Vector3f from = new Vector3f(Mth.cos(a) * 0.5f, y, Mth.sin(a) * 0.5f).add(feet);
            for (int s = 0; s < 4; s++) {
                a += (random.nextFloat() - 0.3f) * 0.9f;
                y += (random.nextFloat() - 0.5f) * 0.45f;
                Vector3f to = new Vector3f(Mth.cos(a) * (0.42f + random.nextFloat() * 0.35f), y, Mth.sin(a) * (0.42f + random.nextFloat() * 0.35f)).add(feet);
                mesh.bar(from, to, s == 0 ? 0.06f : 0.045f, b % 3 == 0 ? CORE : GREEN);
                from = to;
            }
        }
        for (int l = 0; l < 4; l++) {
            float a = Mth.HALF_PI * l + 0.7f, x = Mth.cos(a) * 0.3f, z = Mth.sin(a) * 0.3f, y = l % 2 == 0 ? 0.1f : 0.8f;
            mesh.bar(new Vector3f(x, y, z).add(feet), new Vector3f(x * 0.9f, y + 0.62f, z * 0.9f).add(feet), 0.032f, RED);
        }
    }
}
