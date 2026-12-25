package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.skill.hchh.HeatRules;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.AbstractVfxLayer;
import com.newuniverse.nusmp.vfx.client.OrderMesh;
import com.newuniverse.nusmp.vfx.client.VfxInstance;
import com.newuniverse.nusmp.vfx.client.VfxRenderContext;
import com.newuniverse.nusmp.vfx.client.VfxVertexBuffer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.Set;

/** Half-Cold Half-Hot: blocky flame and frost. At most 40 cubes (240 quads) an effect; the seed is the phase (HeatRules.FX_*). */
public final class HchhLayer extends AbstractVfxLayer {
    private static final int CAP = OrderMesh.MAX_QUADS * 16;
    private static final int[] FIRE = {0xFFFFF2B0, 0xFFFFC23A, 0xFFFF7A1E, 0xFFE03A10};
    private static final int ICE = 0xFFBFE4FF, ICE_LIT = 0xFFF2FBFF, ICE_DEEP = 0xFF6FB6F0, STEAM = 0xCCE8EEF2;

    private final OrderMesh mesh = new OrderMesh();

    @Override public Set<VfxShape> shapes() { return Set.of(VfxShape.HALF_COLD_HALF_HOT); }
    @Override public int hardVertexCap(VfxShape shape) { return CAP; }
    @Override public int vertexBudget(VfxShape shape) { return CAP; }
    @Override public int defaultColor(VfxShape shape) { return FIRE[2]; }

    private static float rnd(int n, int salt) { return Mth.frac(Mth.sin(n * 12.9898f + salt * 78.233f) * 43758.547f); }

    @Override
    public void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        float age = inst.ageTicks(ctx.partialTick), k = Mth.clamp(age / inst.duration, 0f, 1f), time = ctx.level.getGameTime() % 24000 + ctx.partialTick;
        int phase = (int) inst.seed;
        var on = inst.payload.followEntity() < 0 ? null : ctx.level.getEntity(inst.payload.followEntity());
        Vector3f at = ctx.rel(on != null ? on.getPosition(ctx.partialTick) : inst.payload.from()), aim = ctx.rel(inst.payload.to());
        if (at.lengthSquared() > 64 * 64) return;
        var me = net.minecraft.client.Minecraft.getInstance();
        boolean own = on != null && on == me.getCameraEntity() && me.options.getCameraType().isFirstPerson();
        mesh.begin(phase == HeatRules.FX_GRIP ? (k > 0.85f ? (1f - k) / 0.15f : 1f) : 1f - k * k * k);
        switch (phase) {
            case HeatRules.FX_FLAME -> {
                if (on != null) {                                          // the stream follows where the holder looks, from the left hand
                    Vec3 v = on.getViewVector(ctx.partialTick);
                    Vector3f dir = new Vector3f((float) v.x, (float) v.y, (float) v.z), left = new Vector3f(dir.z, 0, -dir.x);
                    if (left.lengthSquared() > 1e-4f) left.normalize();
                    Vector3f hand = new Vector3f(at).add(0, on.getEyeHeight() - 0.35f, 0).add(new Vector3f(left).mul(0.35f)).add(new Vector3f(dir).mul(own ? 1.3f : 0.6f));
                    for (int n = 0; n < 40; n++) {
                        float t = Mth.frac(n / 40f + time * 0.09f), wide = 0.1f + t * 1.5f;
                        if (t * inst.power > age * 2.5f) continue;           // the front runs out from the hand
                        Vector3f c = new Vector3f(dir).mul(t * inst.power).add(hand).add((rnd(n, 1) - 0.5f) * wide, (rnd(n, 2) - 0.5f) * wide, (rnd(n, 3) - 0.5f) * wide);
                        mesh.cube(c, (0.13f + t * 0.34f) * (0.7f + rnd(n, 4) * 0.6f), FIRE[Math.min(3, (int) (t * 3 + rnd(n, 5)))]);
                    }
                } else {                                                    // the wall of flames: a fan that runs out and climbs
                    Vector3f dir = new Vector3f(aim).sub(at);
                    float yaw = (float) Math.atan2(dir.z, dir.x), far = Math.min(1f, k * 2.5f) * inst.power;
                    for (int n = 0; n < 40; n++) {
                        float a = yaw + (rnd(n, 1) - 0.5f) * 1.75f, r = far * (0.45f + rnd(n, 2) * 0.55f), up = Mth.frac(rnd(n, 3) + time * 0.08f);
                        Vector3f c = new Vector3f(at).add(Mth.cos(a) * r, up * 2.6f, Mth.sin(a) * r);
                        mesh.cube(c, 0.46f * (1f - up * 0.6f), FIRE[Math.min(3, (int) (up * 3 + rnd(n, 4)))]);
                    }
                }
            }
            case HeatRules.FX_JET -> {                                      // flames pour from the left hand and feet against the flight
                if (on == null || own) return;
                Vec3 v = on.getDeltaMovement();
                Vector3f back = new Vector3f((float) -v.x, (float) -v.y, (float) -v.z);
                if (back.lengthSquared() < 1e-3f) back.set(0, -1, 0);
                back.normalize();
                for (int n = 0; n < 32; n++) {
                    float t = Mth.frac(n / 32f + time * 0.17f);
                    Vector3f c = new Vector3f(back).mul(t * 2.6f).add(at).add((rnd(n, 1) - 0.5f) * (0.2f + t), 0.5f + (rnd(n, 2) - 0.5f) * t, (rnd(n, 3) - 0.5f) * (0.2f + t));
                    mesh.cube(c, 0.26f * (1f - t * 0.7f), FIRE[Math.min(3, (int) (t * 4))]);
                }
            }
            case HeatRules.FX_GRIP -> {                                      // ice spikes stuck on the foe: round the feet, or up to the head
                float wide = on != null ? on.getBbWidth() * 0.6f : 0.4f, tall = on != null ? on.getBbHeight() : 2f;
                float high = inst.power >= 2f ? tall : Math.min(0.7f, tall * 0.4f), grow = Math.min(1f, age / 6f);
                int spikes = inst.power >= 2f ? 30 : 14;
                for (int n = 0; n < spikes; n++) {
                    float a = n * 2.399963f, y = inst.power >= 2f ? rnd(n, 1) * high * 0.85f : 0;
                    Vector3f foot = new Vector3f(at).add(Mth.cos(a) * wide, y, Mth.sin(a) * wide);
                    Vector3f tip = new Vector3f(foot).add(Mth.cos(a) * 0.16f * grow, (0.2f + rnd(n, 2) * 0.45f) * grow * (inst.power >= 2f ? 1f : high * 1.6f), Mth.sin(a) * 0.16f * grow);
                    mesh.bar(foot, tip, 0.05f + rnd(n, 3) * 0.05f, n % 3 == 0 ? ICE_LIT : n % 3 == 1 ? ICE : ICE_DEEP);
                }
            }
            case HeatRules.FX_FROST -> {                                     // frost flecks run out along the ground to where the ice grows
                Vector3f dir = new Vector3f(aim).sub(at);
                for (int n = 0; n < 36; n++) {
                    float t = Math.min(1f, rnd(n, 1) * 0.6f + k);
                    Vector3f c = new Vector3f(dir).mul(t).add(at).add((rnd(n, 2) - 0.5f) * inst.power * 1.4f, rnd(n, 3) * 0.5f * (1f - k), (rnd(n, 4) - 0.5f) * inst.power * 1.4f);
                    mesh.cube(c, 0.09f * (1f - k * 0.5f), n % 3 == 0 ? ICE_LIT : ICE);
                }
            }
            case HeatRules.FX_WARM -> {                                      // small orange embers rise round the body, or round a ring
                for (int n = 0; n < 40; n++) {
                    float a = n * 2.399963f + time * 0.03f, up = Mth.frac(rnd(n, 1) + time * 0.04f), r = inst.power > 1f ? inst.power * Math.min(1f, age / 8f) : 0.55f;
                    mesh.cube(new Vector3f(at).add(Mth.cos(a) * r, up * 1.9f, Mth.sin(a) * r), (inst.power > 1f ? 0.18f : 0.08f) * (1f - up * 0.6f), FIRE[1 + n % 2]);
                }
            }
            case HeatRules.FX_STEAM -> {
                for (int n = 0; n < 24; n++) {
                    float a = n * 2.399963f, up = Mth.frac(rnd(n, 1) + time * 0.05f);
                    mesh.cube(new Vector3f(at).add(Mth.cos(a) * (0.3f + up), 0.8f + up * 1.6f, Mth.sin(a) * (0.3f + up)), 0.09f + up * 0.1f, STEAM);
                }
            }
            default -> { }
        }
        mesh.draw(buf);
    }
}
