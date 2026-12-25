package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.skill.ofa.OfaRules;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.VfxBlend;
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
    private static final int PUFFS = 96;                        // 96 quads at most for one cloud
    private static final net.minecraft.resources.ResourceLocation PUFF = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/particle/ofa_puff.png");
    private float thin = 1f;

    @Override public Set<VfxShape> shapes() { return Set.of(VfxShape.ONE_FOR_ALL); }
    @Override public int hardVertexCap(VfxShape shape) { return CAP; }
    @Override public int vertexBudget(VfxShape shape) { return CAP; }
    @Override public int defaultColor(VfxShape shape) { return GREEN; }

    @Override
    public void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        float age = inst.ageTicks(ctx.partialTick), k = Mth.clamp(age / inst.duration, 0f, 1f);
        int phase = (int) inst.seed;
        // On the body: take the player's place THIS frame. The sent point lags a moving player, so anything built from it trails behind. The cloud and the blast stay where they were made.
        var on = phase == OfaRules.FX_SMOKE || phase == OfaRules.FX_BLAST || inst.payload.followEntity() < 0 ? null : ctx.level.getEntity(inst.payload.followEntity());
        Vector3f at = ctx.rel(on != null ? on.getPosition(ctx.partialTick) : inst.payload.from());
        Vector3f aim = phase == OfaRules.FX_DASH || phase == OfaRules.FX_SENSE
                ? new Vector3f(at).add(ctx.rel(inst.payload.to()).sub(ctx.rel(inst.payload.from()))) : ctx.rel(inst.payload.to());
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
                Vector3f dir = new Vector3f(aim).sub(at);
                float len = dir.length();
                if (len < 0.1f) return;
                dir.normalize();
                for (int r = 0; r < 3; r++) {
                    float t = k * 2.4f - r * 0.2f;                        // the rings are quick; the pieces outlast them
                    if (t > 0 && t < 1) ring(new Vector3f(dir).mul(0.8f + t * len).add(at), dir, inst.power * (0.35f + t * 0.75f), 0.08f * (1f - t * 0.45f), 14, age * 0.2f + r);
                }
                mesh.draw(buf); mesh.begin(1f - k * k * k * k);               // and the air shatters: big pieces tumble forward
                var random = new java.util.Random(inst.payload.followEntity() + (long) (inst.payload.from().x * 31 + inst.payload.from().z * 7));
                for (int n = 0; n < 36; n++) {
                    Vector3f v = new Vector3f(dir).mul(len * (0.25f + random.nextFloat())).add((random.nextFloat() - 0.5f) * inst.power * 4.5f, (random.nextFloat() - 0.3f) * inst.power * 3f, (random.nextFloat() - 0.5f) * inst.power * 4.5f);
                    mesh.cube(v.mul(Math.min(1f, k * 2.2f)).add(at), (0.11f + random.nextFloat() * 0.17f) * (1f - k * 0.35f), n % 3 == 0 ? CORE : n % 3 == 1 ? AIR : SHADE);
                }
            }
            case OfaRules.FX_AIR -> {                                         // one bullet of air with a tail, inside a ring
                Vector3f to = new Vector3f(aim), dir = new Vector3f(to).sub(at);
                if (dir.lengthSquared() > 0.01f) ring(new Vector3f(dir).mul(Mth.clamp(k * 1.2f, 0.12f, 1f)).add(at), new Vector3f(dir).normalize(), inst.power * 2.2f, 0.08f, 12, age * 0.5f);
                for (int n = 0; n < 10; n++) {
                    float t = Mth.clamp(k * 1.2f - n * 0.05f, 0f, 1f);
                    smallCube(new Vector3f(dir).mul(t).add(at), inst.power * (1f - n * 0.075f), n < 2 ? AIR : SHADE);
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
                for (int n = 0; n < 28; n++) {
                    float fall = (time + n / 28f) % 1f, a = n * 2.4f, r = 0.15f + fall * 0.5f;
                    smallCube(new Vector3f(at).add(Mth.cos(a) * r + (n % 2 == 0 ? -0.14f : 0.14f), -fall * 1.6f, Mth.sin(a) * r), 0.15f * (1f - fall * 0.6f), n % 3 == 0 ? PINK_LIT : PINK);
                }
            }
            case OfaRules.FX_DASH -> {                                        // four pink streaks behind the body
                var me = net.minecraft.client.Minecraft.getInstance();        // your own streaks would cross your eyes
                if (me.options.getCameraType().isFirstPerson() && me.getCameraEntity() != null && inst.payload.followEntity() == me.getCameraEntity().getId()) return;
                Vector3f back = new Vector3f(aim).sub(at);
                for (int n = 0; n < 4; n++) {
                    Vector3f from = new Vector3f(at).add(n % 2 == 0 ? -0.35f : 0.35f, 0.5f + n * 0.3f, 0);
                    thinBar(from, new Vector3f(back).mul(1.1f + 0.25f * n).add(from), 0.12f, inst.payload.color() == PINK ? (n % 2 == 0 ? PINK : PINK_LIT) : inst.payload.color());
                }
            }
            case OfaRules.FX_SMOKE -> {                                       // one soft violet mass: light on top, dark below, faint at the edge, rolling out in its first second
                var cam = net.minecraft.client.Minecraft.getInstance().getCameraEntity();
                boolean own = cam != null && inst.payload.followEntity() == cam.getId();
                float since = (float) (inst.payload.to().y - inst.payload.from().y) + age, grow = Math.min(1f, since / 20f), r = inst.power * (0.3f + 0.7f * grow);
                float time = (ctx.level.getGameTime() + ctx.partialTick) * 0.012f, tall = Math.min(3.4f, 1.6f + r * 0.25f);
                for (int m = 0; m < PUFFS; m++) {                          // one billow of round puffs, one quad each: dark violet low down, lilac on top
                    float u = (m + 0.5f) / PUFFS, a = m * 2.399963f + time * (m % 2 == 0 ? 1 : -1), out = Mth.sqrt(u) * r;
                    float level = ((m * 7) % 11) / 10f, high = level * tall * (1f - u * 0.45f) + 0.45f + 0.15f * Mth.sin(time * 6 + m);
                    Vector3f c = new Vector3f(at).add(Mth.cos(a) * out, high, Mth.sin(a) * out);
                    float size = (1.7f + r * 0.14f) * (1f - 0.25f * u) * (0.75f + 0.25f * ((m * 5) % 4) / 3f) * (0.5f + 0.5f * grow);
                    if (own && c.length() < size * 0.5f + 1.4f) continue;    // never over the holder's own screen
                    int rgb = level > 0.7f ? 0xDDBBFF : level > 0.45f ? 0xC093F0 : level > 0.2f ? 0x9E6FD6 : 0x7A50B4;
                    buf.billboard(ctx, PUFF, VfxBlend.ALPHA, c, size, 0.25f * Mth.sin(time * 4 + m), ((int) (215 - 60 * u) << 24) | rgb);
                }
            }
            case OfaRules.FX_FAJIN -> {                                       // the legs light up red (white when full), sparks jump off the boots, two red arcs from half charge
                com.newuniverse.nusmp.client.ofa.OfaGlowLayer.glow(inst.payload.followEntity(), inst.power >= 1f ? com.newuniverse.nusmp.client.ofa.OfaGlowLayer.FAJIN_FULL : com.newuniverse.nusmp.client.ofa.OfaGlowLayer.FAJIN);
                float t = (ctx.level.getGameTime() + ctx.partialTick) * 0.12f;
                for (int n = 0; n < Math.round(8 + 14 * inst.power); n++) {
                    float up = (t + n * 0.137f) % 1f, a = n * 2.4f;
                    mesh.cube(new Vector3f(at).add(Mth.cos(a) * (0.3f + up * 0.45f), up * 0.8f, Mth.sin(a) * (0.3f + up * 0.45f)), 0.05f * (1f - up), n % 3 == 0 ? 0xFFFFD0C0 : 0xEEFF4A3E);
                }
                if (inst.power >= 0.5f) for (int side = 0; side < 2; side++)
                    for (int n = 0; n < 6; n++) {
                        float a0 = t * 2 + side * Mth.PI + n * 0.28f, a1 = a0 + 0.28f;
                        mesh.bar(new Vector3f(at).add(Mth.cos(a0) * 0.75f, 0.7f + 0.09f * n, Mth.sin(a0) * 0.75f), new Vector3f(at).add(Mth.cos(a1) * 0.75f, 0.79f + 0.09f * n, Mth.sin(a1) * 0.75f), 0.022f * (1f - n * 0.12f), 0xEEFF6A5A);
                    }
            }
            case OfaRules.FX_GEAR -> {                                        // blue sparks at the hair, a thin blue line with a hard corner behind
                float yaw = inst.followYaw(ctx);
                if (Float.isNaN(yaw)) return;
                float t = (ctx.level.getGameTime() + ctx.partialTick) * 0.4f;
                Vector3f back = new Vector3f(Mth.sin(yaw * Mth.DEG_TO_RAD), 0, -Mth.cos(yaw * Mth.DEG_TO_RAD)), side = new Vector3f(-back.z, 0, back.x);
                var mc = net.minecraft.client.Minecraft.getInstance();
                com.newuniverse.nusmp.client.ofa.OfaGlowLayer.glow(inst.payload.followEntity(), com.newuniverse.nusmp.client.ofa.OfaGlowLayer.GEAR);
                if (!(mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity() != null && inst.payload.followEntity() == mc.getCameraEntity().getId())) {
                    for (int n = 0; n < 14; n++)                              // the hair stands up in cyan spikes
                        thinBar(new Vector3f(at).add(Mth.cos(n * 0.9f) * 0.2f, 1.95f, Mth.sin(n * 0.9f) * 0.2f), new Vector3f(at).add(Mth.cos(n * 0.9f) * 0.34f, 2.15f + 0.07f * ((n * 5) % 3) + 0.04f * Mth.sin(t * 3 + n), Mth.sin(n * 0.9f) * 0.34f), 0.035f, n % 3 == 0 ? 0xFFE0FBFF : 0xFF66E6FF);
                    for (int n = 0; n < 12; n++) {                            // blue flame cubes lick up from the feet
                        float up = (t * 0.25f + n / 12f) % 1f;
                        smallCube(new Vector3f(at).add(Mth.cos(n * 2.4f) * 0.42f, up * 1.3f, Mth.sin(n * 2.4f) * 0.42f), 0.07f * (1f - up * 0.6f), up < 0.5f ? 0xCC4FA8FF : 0xAAA8E4FF);
                    }
                }
                Vector3f a = new Vector3f(at).add(0, 0.9f, 0).add(new Vector3f(back).mul(0.35f)), b = new Vector3f(a).add(new Vector3f(back).mul(0.7f * inst.power + 0.3f)).add(new Vector3f(side).mul(0.3f)), c = new Vector3f(b).add(new Vector3f(back).mul(1.2f * inst.power));
                for (int n = 0; n < 3; n++) {                                 // three sharp streaks behind, each with a hard corner
                    Vector3f lift = new Vector3f(side).mul((n - 1) * 0.28f).add(0, (n - 1) * 0.35f, 0);
                    thinBar(new Vector3f(a).add(lift), new Vector3f(b).add(lift), 0.04f - 0.008f * n, 0xDD4FA8FF);
                    thinBar(new Vector3f(b).add(lift), new Vector3f(c).add(lift), 0.022f, 0xAA8FD0FF);
                }
            }
            case OfaRules.FX_SHIFT -> {                                       // a blue line with two hard corners to what was shifted
                Vector3f to = new Vector3f(aim), one = new Vector3f(at).lerp(to, 0.35f).add(0, 0.4f, 0), two = new Vector3f(at).lerp(to, 0.7f).add(0, -0.3f, 0);
                thinBar(at, one, 0.04f, 0xFF4FA8FF);
                thinBar(one, two, 0.04f, 0xFF4FA8FF);
                thinBar(two, to, 0.04f, 0xFF4FA8FF);
                for (int n = 0; n < 8; n++) smallCube(new Vector3f(to).add(Mth.cos(n * 0.785f) * (0.4f + k), Mth.sin(n * 0.785f) * (0.4f + k), 0), 0.06f, 0xFFBFE0FF);
            }
            case OfaRules.FX_FEINT -> {                                       // three after-images peel off to both sides of where you stopped, then fade
                Vector3f ahead = new Vector3f(aim).sub(at), side = new Vector3f(-ahead.z, 0, ahead.x);
                mesh.draw(buf); mesh.begin(1f - k * k * k);
                for (int n = -1; n <= 1; n++) {
                    Vector3f c = new Vector3f(at).add(new Vector3f(side).mul(n * (0.9f + 1.6f * k))).add(new Vector3f(ahead).mul((n == 0 ? 1f : -0.6f) * (0.4f + k)));
                    for (float[] b : new float[][]{{0, 1.4f, 2.0f, 0.25f}, {0, 0.7f, 1.4f, 0.28f}, {-0.13f, 0, 0.7f, 0.12f}, {0.13f, 0, 0.7f, 0.12f}}) {   // head, body, legs
                        Vector3f mid = new Vector3f(c).add(new Vector3f(side).mul(b[0]));
                        for (int e = -1; e <= 1; e += 2) {
                            mesh.bar(new Vector3f(mid).add(new Vector3f(side).mul(e * b[3])).add(0, b[1], 0), new Vector3f(mid).add(new Vector3f(side).mul(e * b[3])).add(0, b[2], 0), 0.055f, 0xFF4FA8FF);
                            mesh.bar(new Vector3f(mid).add(new Vector3f(side).mul(-b[3])).add(0, e < 0 ? b[1] : b[2], 0), new Vector3f(mid).add(new Vector3f(side).mul(b[3])).add(0, e < 0 ? b[1] : b[2], 0), 0.055f, 0xFFBFE0FF);
                        }
                    }
                }
            }
            case OfaRules.FX_DRIVE -> {                                       // Overdrive: a thick straight blue beam behind, one arm red to white
                float yaw = inst.followYaw(ctx);
                if (Float.isNaN(yaw)) return;
                Vector3f back = new Vector3f(Mth.sin(yaw * Mth.DEG_TO_RAD), 0, -Mth.cos(yaw * Mth.DEG_TO_RAD)), right = new Vector3f(-Mth.cos(yaw * Mth.DEG_TO_RAD), 0, -Mth.sin(yaw * Mth.DEG_TO_RAD));
                com.newuniverse.nusmp.client.ofa.OfaGlowLayer.glow(inst.payload.followEntity(), com.newuniverse.nusmp.client.ofa.OfaGlowLayer.DRIVE);
                float spin = (ctx.level.getGameTime() + ctx.partialTick) * 0.35f;
                for (int ring = 0; ring < 3; ring++) {                        // broken light-blue rings turn round the body
                    float rr = 0.95f + 0.2f * (ring % 2), y = 0.25f + 0.75f * ring;
                    for (int n = 0; n < 12; n++) {
                        float a0 = spin * (ring % 2 == 0 ? 1 : -1) + n * Mth.TWO_PI / 12, a1 = a0 + 0.34f;
                        thinBar(new Vector3f(at).add(Mth.cos(a0) * rr, y, Mth.sin(a0) * rr), new Vector3f(at).add(Mth.cos(a1) * rr, y, Mth.sin(a1) * rr), 0.045f, n % 3 == 0 ? 0xEEE8FBFF : 0xCC7FD4FF);
                    }
                }
                for (int n = 0; n < 18; n++) {                                // red sparks off the burning arm's side, blue ones everywhere
                    float up = (spin * 0.12f + n / 18f) % 1f, a = n * 2.4f;
                    smallCube(new Vector3f(at).add(Mth.cos(a) * (0.5f + up * 0.4f), up * 2.4f, Mth.sin(a) * (0.5f + up * 0.4f)), 0.075f * (1f - up * 0.7f), n % 4 == 0 ? 0xDDFF6A5A : 0xCC8FDCFF);
                }
                Vector3f from = new Vector3f(at).add(0, 1.1f, 0).add(new Vector3f(back).mul(0.45f));
                thinBar(from, new Vector3f(from).add(new Vector3f(back).mul(2.6f)), 0.09f, 0x884FA8FF);
                thinBar(from, new Vector3f(from).add(new Vector3f(back).mul(2.6f)), 0.035f, 0xFFE8F4FF);
                for (int n = 0; n < 6; n++) smallCube(new Vector3f(at).add(new Vector3f(right).mul(0.38f)).add(0, 1.35f - n * 0.11f, 0), 0.085f, n < 3 ? 0x99FF3A2E : 0x99FFF0E0);
            }
            case OfaRules.FX_OVERLAY -> {                                     // Deku Overlay: thin black branches out of the back with teal edges, green-ringed white eyes
                float yaw = inst.followYaw(ctx);
                if (Float.isNaN(yaw)) return;
                float t = (ctx.level.getGameTime() + ctx.partialTick) * 0.08f;
                Vector3f back = new Vector3f(Mth.sin(yaw * Mth.DEG_TO_RAD), 0, -Mth.cos(yaw * Mth.DEG_TO_RAD)), right = new Vector3f(-Mth.cos(yaw * Mth.DEG_TO_RAD), 0, -Mth.sin(yaw * Mth.DEG_TO_RAD));
                com.newuniverse.nusmp.client.ofa.OfaGlowLayer.glow(inst.payload.followEntity(), com.newuniverse.nusmp.client.ofa.OfaGlowLayer.OVERLAY);
                for (int arm = 0; arm < 12; arm++) {                           // long jagged whips out of the back, in every direction but the face
                    if (arm % 4 == 0 && arm > 0) { mesh.draw(buf); mesh.begin(1f); }
                    Vector3f a = new Vector3f(at).add(0, 1.25f, 0).add(new Vector3f(back).mul(0.25f)), from = new Vector3f(a);
                    float angle = Mth.TWO_PI * arm / 12 + 0.26f, wide = 1.6f + 0.45f * ((arm * 5) % 3), twist = arm % 2 == 0 ? 1.3f : -1.3f;
                    for (int seg = 1; seg <= 8; seg++) {                        // out in every direction round the body, each curling over and writhing
                        float u = seg / 8f, wave = Mth.sin(u * 8 + t * 7 + arm) * 0.55f * u, turn = angle + twist * u * u + 0.8f * Mth.sin(t * 4 + arm * 1.7f) * u;
                        Vector3f b = new Vector3f(from).add(new Vector3f(right).mul(Mth.cos(turn) * (wide * u + wave))).add(new Vector3f(back).mul(0.9f * Mth.sin(u * Mth.PI) - 0.6f * u * u)).add(0, Mth.sin(turn) * (wide * u + wave), 0).add(new Vector3f(back).mul(((arm * 7) % 5 - 2) * 0.45f * u));   // some reach forward, some trail: not a flat fan from the side
                        b.y = Math.max(b.y, at.y + 0.15f);                       // they never lie flat under the floor
                        float half = 0.075f - seg * 0.007f;
                        mesh.bar(a, b, half, 0xFF12161C);
                        mesh.bar(new Vector3f(a).add(0, half + 0.012f, 0), new Vector3f(b).add(0, half + 0.012f, 0), 0.032f, TEAL);
                        a = b;
                    }
                }
                for (int side = -1; side <= 1; side += 2) smallCube(new Vector3f(at).add(new Vector3f(right).mul(side * 0.13f)).add(new Vector3f(back).mul(-0.28f)).add(0, 1.68f, 0), 0.045f, 0xFFEFFFF4);
            }
            case OfaRules.FX_SENSE -> {                                       // nothing in the world (owner): a bolt on the holder's own screen, toward the side the danger is on
                var cam = net.minecraft.client.Minecraft.getInstance().getCameraEntity();
                if (cam == null || inst.payload.followEntity() != cam.getId()) return;
                Vector3f toFoe = new Vector3f(aim).sub(at);
                com.newuniverse.nusmp.client.ofa.OfaHud.sense((float) Math.atan2(-toFoe.x, toFoe.z) - cam.getViewYRot(ctx.partialTick) * Mth.DEG_TO_RAD, inst.payload.color());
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
                float yawNow = inst.followYaw(ctx);
                if (thick == 1f && !Float.isNaN(yawNow)) {                  // seen from outside: the whips leave the upper back, over both shoulders
                    Vector3f behind = new Vector3f(Mth.sin(yawNow * Mth.DEG_TO_RAD), 0, -Mth.cos(yawNow * Mth.DEG_TO_RAD)).mul(0.3f), over = new Vector3f(-behind.z, 0, behind.x).mul(2.4f);
                    for (int w = 0; w < n + 1; w++)
                        rope(new Vector3f(at).add(0, 1.4f, 0).add(behind).add(new Vector3f(over).mul(w % 2 == 0 ? 1f : -1f)), new Vector3f(start).lerp(end, out), age * 0.5f + w * 2.1f, 10, 0.9f, 0.9f + 0.35f * (w / 2));
                } else for (int w = 0; w < n; w++) rope(start, new Vector3f(start).lerp(end, out), age * 0.5f + w * 2.1f, n == 1 ? 10 : 8, thick, 0f);
                if (foe != null && out >= 1f) for (int c = 0; c < 2; c++) coil(new Vector3f(end).add(0, c * 0.34f - 0.3f, 0), foe.getBbWidth() * 0.75f);
            }
            case OfaRules.FX_BREAK -> {                                       // stone chunks burst out of the wall the foe is thrown at
                var random = new java.util.Random(inst.payload.followEntity() + (long) (at.x * 31));
                for (int n = 0; n < 20; n++) {
                    Vector3f v = new Vector3f(random.nextFloat() - 0.5f, random.nextFloat() - 0.3f, random.nextFloat() - 0.5f).mul(2.6f * inst.power * k);
                    smallCube(v.add(0, -1.2f * k * k, 0).add(at), 0.09f + random.nextFloat() * 0.1f, n % 2 == 0 ? STONE : STONE_LIT);
                }
            }
            default -> {                                                      // the axe kick: a wall of chips thrown up and out
                for (int n = 0; n < 24; n++) {
                    float a = Mth.TWO_PI * n / 24, r = inst.power * (0.2f + 0.8f * k), h = Mth.sin(k * Mth.PI) * (0.4f + (n % 3) * 0.35f);
                    smallCube(new Vector3f(Mth.cos(a) * r, 0.15f + h, Mth.sin(a) * r).add(at), 0.14f, n % 2 == 0 ? AIR : SHADE);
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
                    thinBar(last, next, 0.028f, BLACK);
                    thinBar(new Vector3f(last).add(0, 0.036f, 0), new Vector3f(next).add(0, 0.036f, 0), 0.01f, TEAL);
                }
                last = next;
            }
        }
    }


    /** A thick black rib with a bright teal edge, bending like rope; straight at both ends. */
    private void rope(Vector3f from, Vector3f to, float phase, int parts, float thick, float arch) {
        Vector3f dir = new Vector3f(to).sub(from);
        if (dir.lengthSquared() < 0.01f) return;
        Vector3f side = (Math.abs(dir.y) > dir.length() * 0.95f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).cross(dir).normalize(), up = new Vector3f(dir).cross(side).normalize();
        Vector3f last = new Vector3f(from);
        for (int i = 1; i <= parts; i++) {
            float t = i / (float) parts, bend = Mth.sin(t * Mth.PI) * 0.45f;
            Vector3f next = new Vector3f(from).lerp(to, t).add(new Vector3f(side).mul(Mth.sin(t * 7f + phase) * bend)).add(new Vector3f(up).mul(Mth.cos(t * 7f + phase) * bend)).add(0, Mth.sin(t * Mth.PI) * arch, 0);
            thinBar(last, next, 0.055f * thick, BLACK);
            thinBar(new Vector3f(last).add(0, 0.07f * thick, 0), new Vector3f(next).add(0, 0.07f * thick, 0), 0.032f * thick, TEAL);
            last = next;
        }
    }

    private void coil(Vector3f c, float r) {
        for (int i = 0; i < 8; i++) {
            float a = Mth.TWO_PI * i / 8, b = Mth.TWO_PI * (i + 1) / 8;
            Vector3f from = new Vector3f(Mth.cos(a) * r, 0, Mth.sin(a) * r).add(c), to = new Vector3f(Mth.cos(b) * r, 0.04f, Mth.sin(b) * r).add(c);
            thinBar(from, to, 0.05f, i % 2 == 0 ? BLACK : TEAL);
        }
    }

    private void ring(Vector3f c, Vector3f axis, float r, float half, int n, float turn) {
        Vector3f x = (Math.abs(axis.y) > 0.95f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).cross(axis).normalize(), y = new Vector3f(axis).cross(x).normalize();
        for (int i = 0; i < n; i++) {
            float a = turn + Mth.TWO_PI * i / n;
            smallCube(new Vector3f(x).mul(Mth.cos(a) * r).add(new Vector3f(y).mul(Mth.sin(a) * r)).add(c), half * (i % 3 == 0 ? 1.3f : 1f), i % 2 == 0 ? AIR : SHADE);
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
                thinBar(from, to, (s == 0 ? 0.06f : 0.045f) * thin, b % 3 == 0 ? CORE : GREEN);
                from = to;
            }
        }
        for (int l = 0; l < 4; l++) {
            float a = Mth.HALF_PI * l + 0.7f, x = Mth.cos(a) * 0.3f, z = Mth.sin(a) * 0.3f, y = l % 2 == 0 ? 0.1f : 0.8f;
            thinBar(new Vector3f(x, y, z).add(feet), new Vector3f(x * 0.9f, y + 0.62f, z * 0.9f).add(feet), 0.032f * thin, RED);
        }
    }

    /** The owner found the powers too thick: every bar at half width, every loose cube a bit smaller. */
    private void thinBar(Vector3f a, Vector3f b, float half, int argb) { mesh.bar(a, b, half * 0.5f, argb); }

    private void smallCube(Vector3f c, float half, int argb) { mesh.cube(c, half * 0.6f, argb); }
}
