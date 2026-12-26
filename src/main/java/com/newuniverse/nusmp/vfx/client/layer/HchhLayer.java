package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.skill.hchh.HeatRules;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.AbstractVfxLayer;
import com.newuniverse.nusmp.vfx.client.VfxBlend;
import com.newuniverse.nusmp.vfx.client.VfxBloom;
import com.newuniverse.nusmp.vfx.client.VfxInstance;
import com.newuniverse.nusmp.vfx.client.VfxRenderContext;
import com.newuniverse.nusmp.vfx.client.VfxTextures;
import com.newuniverse.nusmp.vfx.client.VfxVertexBuffer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.Set;

/**
 * Half-Cold Half-Hot: real fire and real ice. Fire is a dense stream of animated billows (our own 8-frame art, tools/gen_hchh_art.py) that grow as they fly, the young ones glowing;
 * ice is faceted crystals in the vanilla ice textures and a casing round a frozen foe. At most 250 quads an effect (1,000 vertices). The seed is the phase (HeatRules.FX_*). Looks only.
 */
public final class HchhLayer extends AbstractVfxLayer {
    private static final ResourceLocation FIRE = VfxTextures.byName("hchh_fire"), CASE = VfxTextures.byName("hchh_ice_case"), SMOKE = VfxTextures.byName("flamefx_smoke"), EMBER = VfxTextures.byName("flamefx_ember"),
            SNOW = VfxTextures.byName("snow_flake"), GLINT = VfxTextures.byName("snow_glint"), MIST = VfxTextures.byName("snow_puff");
    private static final ResourceLocation[] ICE = {block("packed_ice"), block("blue_ice"), block("ice")};
    private static final int HOT = 0xFFFFE7A0, ORANGE = 0xFFFF8A20, RED = 0xFFD23A0A, ASH = 0xFF3A302C, FROST = 0xFFDFF2FF;

    private static ResourceLocation block(String name) { return ResourceLocation.withDefaultNamespace("textures/block/" + name + ".png"); }

    @Override public Set<VfxShape> shapes() { return Set.of(VfxShape.HALF_COLD_HALF_HOT); }
    @Override public int defaultColor(VfxShape shape) { return ORANGE; }

    private static float rnd(int n, int salt) { return Mth.frac(Mth.sin(n * 12.9898f + salt * 78.233f) * 43758.547f); }

    /** One billow of fire: flipbook frame by {@code life} 0..1, turned by {@code turn}, facing the camera. */
    private static void billow(VfxRenderContext ctx, VfxVertexBuffer buf, VfxBlend blend, Vector3f c, float size, float life, float turn, int argb) {
        float cs = Mth.cos(turn) * size * 0.5f, sn = Mth.sin(turn) * size * 0.5f;
        Vector3f r = new Vector3f(ctx.camRight).mul(cs).add(new Vector3f(ctx.camUp).mul(sn)), u = new Vector3f(ctx.camUp).mul(cs).sub(new Vector3f(ctx.camRight).mul(sn));
        float u0 = Math.min(7, (int) (life * 8)) / 8f;
        buf.quad(FIRE, blend, new Vector3f(c).sub(r).sub(u), new Vector3f(c).add(r).sub(u), new Vector3f(c).add(r).add(u), new Vector3f(c).sub(r).add(u), u0, 0, u0 + 0.125f, 1, argb, argb);
    }

    /** A billow of fire, with a white-hot bloom while young. {@code n} keeps each one's tilt. */
    private static void flame(VfxRenderContext ctx, VfxVertexBuffer buf, Vector3f c, float size, float life, int n, float alpha) {
        float turn = (rnd(n, 8) - 0.5f) * 1.6f;
        billow(ctx, buf, VfxBlend.ALPHA, c, size * 1.7f, life, turn, VfxVertexBuffer.withAlpha(0xFFFFFFFF, alpha * (life > 0.7f ? (1f - life) * 3f : 1f)));
        if (life < 0.4f && n % 2 == 0) billow(ctx, buf, VfxBlend.ADD, c, size, life, turn, VfxVertexBuffer.withAlpha(HOT, alpha * (0.4f - life)));
    }

    /** A stream of billows from {@code from} along {@code dir}: they swell from a tight white throat into a rolling wall of fire. Drawn oldest first so the young ones sit on top. */
    private static void blast(VfxRenderContext ctx, VfxVertexBuffer buf, Vector3f from, Vector3f dir, float length, float spread, float grown, float time, float speed, int count, float reached, float alpha) {
        float run = time * speed * count, part = Mth.frac(run);
        for (int i = count - 1; i >= 0; i--) {
            float t = (i + part) / count;
            if (t > reached) continue;                                     // the front runs out from the source
            int n = Math.floorMod(Mth.floor(run) - i, 521);      // small: rnd() loses its randomness on big numbers and the flames line up into streaks
            float wide = 0.1f + t * spread;
            Vector3f c = new Vector3f(dir).mul(t * length).add(from).add((rnd(n, 1) - 0.5f) * wide, (rnd(n, 2) - 0.5f) * wide + t * t * 0.7f, (rnd(n, 3) - 0.5f) * wide);
            flame(ctx, buf, c, (0.2f + grown * (float) Math.sqrt(t)) * (0.7f + rnd(n, 4) * 0.6f), t, n, alpha);
        }
    }

    private static void embers(VfxRenderContext ctx, VfxVertexBuffer buf, Vector3f from, Vector3f dir, float spread, float time, int count, float alpha) {
        for (int n = 0; n < count; n++) {
            float t = Mth.frac(rnd(n, 11) + time * 0.04f);
            Vector3f c = new Vector3f(dir).mul(t).add(from).add((rnd(n, 12) - 0.5f) * spread * t, t * 0.8f + (rnd(n, 13) - 0.5f) * spread * t, (rnd(n, 14) - 0.5f) * spread * t);
            buf.billboard(ctx, EMBER, VfxBlend.ADD, c, 0.16f * (1f - t), 0, VfxVertexBuffer.withAlpha(HOT, alpha * (1f - t)));
        }
    }

    /** A pointed four-sided ice crystal from {@code foot} to {@code tip}: a short flare from the foot to the shoulder, then facets to the point, each side a different shade. */
    private static void crystal(VfxVertexBuffer buf, Vector3f foot, Vector3f tip, float wide, int n, float alpha) {
        Vector3f axis = new Vector3f(tip).sub(foot);
        Vector3f side = new Vector3f(axis).cross(Math.abs(axis.y) > axis.length() * 0.9f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).normalize(wide);
        Vector3f other = new Vector3f(axis).cross(side).normalize(wide);
        Vector3f[] ring = {new Vector3f(side), new Vector3f(other), new Vector3f(side).negate(), new Vector3f(other).negate()};
        Vector3f neck = new Vector3f(axis).mul(0.62f).add(foot);
        ResourceLocation tex = ICE[n % 2];
        for (int f = 0; f < 4; f++) {
            Vector3f a = ring[f], b = ring[(f + 1) % 4];
            int low = VfxVertexBuffer.withAlpha(f % 2 == 0 ? 0xFF9CC8EE : 0xFFC4E2FA, alpha), high = VfxVertexBuffer.withAlpha(f % 2 == 0 ? 0xFFDDF0FF : 0xFFFFFFFF, alpha);
            Vector3f a0 = new Vector3f(a).mul(0.7f).add(foot), b0 = new Vector3f(b).mul(0.7f).add(foot), a1 = new Vector3f(a).add(neck), b1 = new Vector3f(b).add(neck);
            buf.quad(tex, VfxBlend.ALPHA, a0, b0, b1, a1, 0, 0.35f, 0.5f, 1, low, high);
            buf.quad(tex, VfxBlend.ALPHA, a1, b1, tip, tip, 0, 0, 0.5f, 0.35f, high, VfxVertexBuffer.withAlpha(0xFFFFFFFF, alpha));
        }
    }

    /** An uneven nine-sided shell of ice: wide at the foot, drawn in at the shoulders, broken points on top, each facet its own shade. */
    private static void shell(VfxVertexBuffer buf, Vector3f at, float w, float high, float alpha) {
        int sides = 9;
        float[] wide = {1.2f, 0.95f, 0.82f}, up = {0f, 0.45f, 0.82f};
        Vector3f[][] ring = new Vector3f[3][sides];
        for (int l = 0; l < 3; l++)
            for (int k = 0; k < sides; k++) {
                float a = k * Mth.TWO_PI / sides + (rnd(k, 20 + l) - 0.5f) * 0.35f, r = w * wide[l] * (0.82f + rnd(k, 30 + l) * 0.36f);
                ring[l][k] = new Vector3f(at).add(Mth.cos(a) * r, high * up[l] * (l == 0 ? 1f : 0.85f + rnd(k, 40 + l) * 0.3f), Mth.sin(a) * r);
            }
        for (int k = 0; k < sides; k++) {
            int m = (k + 1) % sides;
            int shade = k % 3 == 0 ? 0xFFFFFFFF : k % 3 == 1 ? 0xFFC9E6FF : 0xFFA8D2F8, col = VfxVertexBuffer.withAlpha(shade, alpha * 0.85f);
            for (int l = 0; l < 2; l++) buf.quad(CASE, VfxBlend.ALPHA, ring[l][k], ring[l][m], ring[l + 1][m], ring[l + 1][k], 0, 0, 1, 1, col, col);
            Vector3f point = new Vector3f(ring[2][k]).lerp(ring[2][m], 0.5f).add(0, high * (0.1f + rnd(k, 50) * 0.3f), 0);
            buf.quad(CASE, VfxBlend.ALPHA, ring[2][k], ring[2][m], point, point, 0, 0, 1, 1, col, VfxVertexBuffer.withAlpha(0xFFFFFFFF, alpha));
        }
    }

    /** Fire needs many sprites: 250 quads (the default 100 cut the blasts off). Still under the frame's own budget. */
    @Override public int hardVertexCap(VfxShape shape) { return 1000; }
    @Override public int vertexBudget(VfxShape shape) { return 1000; }

    @Override
    public void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        float age = inst.ageTicks(ctx.partialTick), k = Mth.clamp(age / inst.duration, 0f, 1f), time = ctx.level.getGameTime() % 24000 + ctx.partialTick;
        int phase = (int) inst.seed;
        var on = inst.payload.followEntity() < 0 ? null : ctx.level.getEntity(inst.payload.followEntity());
        Vector3f at = ctx.rel(on != null ? on.getPosition(ctx.partialTick) : inst.payload.from()), aim = ctx.rel(inst.payload.to());
        if (at.lengthSquared() > 64 * 64) return;
        var me = net.minecraft.client.Minecraft.getInstance();
        boolean own = on != null && on == me.getCameraEntity() && me.options.getCameraType().isFirstPerson();
        float alpha = Mth.clamp((1f - k) * 5f, 0f, 1f);
        switch (phase) {
            case HeatRules.FX_FLAME -> {
                if (on != null) {                                          // a breath of fire from the left hand, where the holder looks
                    Vec3 v = on.getViewVector(ctx.partialTick);
                    Vector3f dir = new Vector3f((float) v.x, (float) v.y, (float) v.z), left = new Vector3f(dir.z, 0, -dir.x);
                    if (left.lengthSquared() > 1e-4f) left.normalize();
                    Vector3f hand = new Vector3f(at).add(0, on.getEyeHeight() - 0.35f, 0).add(new Vector3f(left).mul(0.35f)).add(new Vector3f(dir).mul(own ? 1.3f : 0.6f));
                    blast(ctx, buf, hand, dir, inst.power, 2.2f, 1.5f, time, 0.075f, ctx.seg(120, 40), age * 2.5f / inst.power, alpha);
                    VfxBloom.glow(ctx, buf, hand, 0.35f, ORANGE, alpha);
                    embers(ctx, buf, hand, new Vector3f(dir).mul(inst.power), 2.5f, time, ctx.seg(20, 6), alpha);
                } else {                                                    // the wall of flames: tall tongues rising from a fan that runs outward
                    Vector3f dir = new Vector3f(aim).sub(at);
                    float yaw = (float) Math.atan2(dir.z, dir.x), far = Math.min(1f, k * 2.5f) * inst.power;
                    int flames = ctx.seg(130, 50);
                    for (int n = 0; n < flames; n++) {
                        float a = yaw + (rnd(n, 1) - 0.5f) * 1.75f, up = Mth.frac(rnd(n, 3) + time * 0.07f), r = far * (n % 4 == 0 ? rnd(n, 2) : 0.85f + rnd(n, 2) * 0.15f);
                        flame(ctx, buf, new Vector3f(at).add(Mth.cos(a) * r, 0.3f + up * 2.8f, Mth.sin(a) * r), 1.1f * (1f - up * 0.4f), up, n, alpha);
                    }
                    VfxBloom.glow(ctx, buf, new Vector3f(at).add(Mth.cos(yaw) * far * 0.8f, 0.6f, Mth.sin(yaw) * far * 0.8f), 1.4f, ORANGE, alpha * 0.7f);
                }
            }
            case HeatRules.FX_JET -> {                                      // the jet: a white-hot throat at the hand and feet, fire and smoke left behind
                if (on == null || own) return;
                Vec3 v = on.getDeltaMovement();
                Vector3f back = new Vector3f((float) -v.x, (float) -v.y, (float) -v.z);
                if (back.lengthSquared() < 1e-3f) back.set(0, -1, 0);
                back.normalize();
                Vector3f side = new Vector3f(back.z, 0, -back.x);
                if (side.lengthSquared() > 1e-4f) side.normalize(0.45f);
                Vector3f hand = new Vector3f(at).add(side).add(0, 0.9f, 0), feet = new Vector3f(at).add(0, 0.1f, 0);
                blast(ctx, buf, hand, back, 2.6f, 0.9f, 0.6f, time, 0.16f, ctx.seg(40, 14), 1f, alpha);
                blast(ctx, buf, feet, back, 3.5f, 1.3f, 0.9f, time + 3f, 0.16f, ctx.seg(60, 20), 1f, alpha);
                VfxBloom.glow(ctx, buf, hand, 0.35f, ORANGE, alpha);
                VfxBloom.glow(ctx, buf, feet, 0.5f, ORANGE, alpha);
            }
            case HeatRules.FX_GRIP -> {                                      // ice grows up the foe: crystals round the feet, or a jagged casing to the head
                float wide = on != null ? on.getBbWidth() * 0.6f : 0.4f, tall = on != null ? on.getBbHeight() : 2f, grow = Math.min(1f, age / 5f);
                boolean full = inst.power >= 2f;
                float solid = k > 0.85f ? (1f - k) / 0.15f : 0.92f;
                int count = full ? 16 : 14;
                for (int n = 0; n < count; n++) {
                    float a = n * 2.399963f, lift = full && n >= 14 ? rnd(n, 1) * tall * 0.6f : 0, out = wide * (n % 2 == 0 ? 1f : 1.35f);
                    Vector3f foot = new Vector3f(at).add(Mth.cos(a) * out, lift, Mth.sin(a) * out);
                    float h = (full ? 0.4f + rnd(n, 2) * tall * 0.3f : 0.3f + rnd(n, 2) * 0.45f) * grow;
                    Vector3f tip = new Vector3f(foot).add(Mth.cos(a) * h * 0.35f, h, Mth.sin(a) * h * 0.35f);
                    crystal(buf, foot, tip, (0.07f + rnd(n, 3) * 0.08f) * (full ? 1.3f : 1f), n, solid);
                }
                float high = full ? tall * 1.05f : Math.min(0.55f, tall * 0.35f);       // a jagged shell of ice up to the head, or round the feet
                float w = (on != null ? on.getBbWidth() : 0.6f) * (full ? 0.95f : 0.85f);
                shell(buf, at, w, high * grow, solid);
                if (full) for (int n = 0; n < 6; n++) {                                  // shards breaking out of the shell
                    float a = n * 2.399963f + 1f, y = high * (0.25f + rnd(n, 6) * 0.55f) * grow;
                    Vector3f foot = new Vector3f(at).add(Mth.cos(a) * w * 0.7f, y, Mth.sin(a) * w * 0.7f);
                    crystal(buf, foot, new Vector3f(foot).add(Mth.cos(a) * w * 0.9f, 0.25f + rnd(n, 7) * 0.3f, Mth.sin(a) * w * 0.9f), 0.09f, n, solid);
                }
                for (int n = 0; n < 8; n++) {                                  // glints and cold air
                    float a = n * 2.4f, up = Mth.frac(rnd(n, 5) + time * 0.02f);
                    buf.billboard(ctx, GLINT, VfxBlend.ADD, new Vector3f(at).add(Mth.cos(a) * wide * 1.4f, up * (full ? tall : 0.8f), Mth.sin(a) * wide * 1.4f), 0.2f * (1f - up), 0, VfxVertexBuffer.withAlpha(FROST, solid));
                    if (n < 5) buf.billboard(ctx, MIST, VfxBlend.ALPHA, new Vector3f(at).add(Mth.cos(a * 2) * wide * 1.6f, 0.15f, Mth.sin(a * 2) * wide * 1.6f), 0.7f + up * 0.4f, a, VfxVertexBuffer.withAlpha(FROST, solid * 0.3f));
                }
            }
            case HeatRules.FX_FROST -> {                                     // the freeze runs out along the ground: a crest of crystals, snow and mist
                Vector3f dir = new Vector3f(aim).sub(at), flat = new Vector3f(-dir.z, 0, dir.x);
                if (flat.lengthSquared() > 1e-4f) flat.normalize();
                float front = Math.min(1f, k * 1.8f);
                for (int n = 0; n < 22; n++) {
                    float t = n / 21f;
                    if (t > front) continue;
                    float side = (n % 2 == 0 ? 1 : -1) * (0.45f + rnd(n, 1) * 0.4f) * inst.power, h = (0.25f + rnd(n, 2) * 0.55f) * Mth.clamp((front - t) * 5f, 0f, 1f);
                    Vector3f foot = new Vector3f(dir).mul(t).add(at).add(new Vector3f(flat).mul(side));
                    crystal(buf, foot, new Vector3f(foot).add(flat.x * side * 0.4f, h, flat.z * side * 0.4f), 0.07f + rnd(n, 3) * 0.06f, n, alpha);
                }
                for (int n = 0; n < 24; n++) {
                    float t = Mth.clamp(front - rnd(n, 4) * 0.35f, 0f, 1f);
                    Vector3f c = new Vector3f(dir).mul(t).add(at).add((rnd(n, 5) - 0.5f) * inst.power * 1.6f, rnd(n, 6) * 0.9f, (rnd(n, 7) - 0.5f) * inst.power * 1.6f);
                    if (n % 4 == 0) buf.billboard(ctx, MIST, VfxBlend.ALPHA, c, 0.9f * inst.power, n, VfxVertexBuffer.withAlpha(FROST, alpha * 0.3f));
                    else buf.billboard(ctx, n % 2 == 0 ? SNOW : GLINT, VfxBlend.ADD, c, 0.16f + rnd(n, 8) * 0.14f, time * 0.1f + n, VfxVertexBuffer.withAlpha(FROST, alpha));
                }
            }
            case HeatRules.FX_WARM -> {                                      // small flames rise round the body; held, a ring of fire runs out
                boolean ring = inst.power > 1f;
                float r = ring ? inst.power * Math.min(1f, age / 8f) : 0.6f;
                int flames = ring ? ctx.seg(60, 24) : ctx.seg(22, 10);
                for (int n = 0; n < flames; n++) {
                    float a = n * (ring ? Mth.TWO_PI / flames : 2.399963f) + time * 0.02f, up = Mth.frac(rnd(n, 1) + time * 0.04f);
                    flame(ctx, buf, new Vector3f(at).add(Mth.cos(a) * r, 0.1f + up * (ring ? 0.9f : 1.8f), Mth.sin(a) * r), (ring ? 0.45f : 0.17f) * (1f - up * 0.4f), up * 0.8f, n, alpha);
                }
                VfxBloom.glow(ctx, buf, new Vector3f(at).add(0, 1f, 0), 0.6f, ORANGE, alpha * 0.45f);
            }
            case HeatRules.FX_STEAM -> {
                for (int n = 0; n < 24; n++) {
                    float a = n * 2.399963f, up = Mth.frac(rnd(n, 1) + time * 0.05f);
                    buf.billboard(ctx, SMOKE, VfxBlend.ALPHA, new Vector3f(at).add(Mth.cos(a) * (0.3f + up), 0.8f + up * 1.6f, Mth.sin(a) * (0.3f + up)), 0.4f + up * 0.6f, n, VfxVertexBuffer.withAlpha(FROST, alpha * (1f - up) * 0.7f));
                }
            }
            default -> { }
        }
    }
}
