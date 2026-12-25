package com.newuniverse.nusmp.client.gacha;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.client.SafeAdditive;
import com.newuniverse.nusmp.gacha.FollowerGear;
import com.newuniverse.nusmp.gacha.GachaFollowerEntity;
import com.newuniverse.nusmp.vfx.client.VfxManager;
import com.newuniverse.nusmp.vfx.client.follower.FollowerFxData;
import com.newuniverse.nusmp.vfx.client.follower.FollowerLookData;
import com.newuniverse.nusmp.vfx.client.follower.FollowerLookPose;
import com.newuniverse.nusmp.vfx.client.layer.FollowerFxLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slf4j.Logger;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * The approved looks of the sixteen followers with a kit (docs/owner/handoff/gacha-skills.md): their skin on the vanilla player model, everything worn and held from the file tools/followers/bake_looks.py wrote, their way of
 * standing, and the pose of the move they are casting. {@code followers.newLooks} off = the looks from before. Two draw calls more than a plain skin; at most {@link #WHOLE} followers a frame are drawn whole (2,700 quads each at
 * the most, about 1,600 on average), {@link #SIMPLER} more without their smallest faces, the rest and those beyond 48 blocks with their largest faces only (420 at the most). Render thread only.
 */
public final class FollowerLook {
    private FollowerLook() {}

    private static final Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static final Set<String> IDS = Set.of("aurora_maid", "cinder_sage", "clockwork", "crimson_sovereign", "dawnbreaker", "ember_archmage", "fenrir", "gale_lancer", "hollow_star", "last_bulwark", "moonblade", "stonehide",
            "veil_empress", "void_fletcher", "war_doll", "winterfang", "world_tree_guardian", "eclipse_queen", "heavenpiercer", "primordial_dragon", "grace_of_the_first_dawn");
    private static final int WHOLE = 8, SIMPLER = 16;
    private static final float WHOLE_WITHIN_SQR = 24 * 24, SIMPLE_BEYOND_SQR = 48 * 48;
    private static final Map<String, CompletableFuture<FollowerLookData>> FILES = new HashMap<>();
    private static volatile boolean on = true;

    public static void setOn(boolean v) { on = v; }

    /** The look of a card, or null when it has none, it is still being read, or the setting is off. */
    static FollowerLookData get(String card) {
        if (!on || !IDS.contains(card)) return null;
        CompletableFuture<FollowerLookData> f = FILES.get(card);
        if (f == null) {
            ResourceLocation at = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "follower_look/" + card + ".look.gz");
            var resources = Minecraft.getInstance().getResourceManager();
            f = CompletableFuture.supplyAsync(() -> {
                try (var in = resources.open(at)) {
                    return FollowerLookData.read(in);
                } catch (IOException | RuntimeException e) {
                    LOG.warn("The follower look {} cannot be read", at, e);
                    return null;
                }
            }, net.minecraft.Util.backgroundExecutor());
            FILES.put(card, f);
        }
        return f.getNow(null);
    }

    private static ResourceLocation picture(String name) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/gacha/look/" + name + ".png"); }

    /** The vanilla player model, standing and casting the way the look says. */
    static final class Model extends PlayerModel<GachaFollowerEntity> {
        private final boolean slim;
        FollowerLookData look;

        Model(ModelPart root, boolean slim) { super(root, slim); this.slim = slim; }

        ModelPart limb(int i) {
            return switch (i) {
                case FollowerFxData.ARM_R -> rightArm;
                case FollowerFxData.ARM_L -> leftArm;
                case FollowerFxData.LEG_R -> rightLeg;
                case FollowerFxData.LEG_L -> leftLeg;
                case FollowerFxData.HEAD -> head;
                default -> body;
            };
        }

        @Override
        public void setupAnim(GachaFollowerEntity e, float walk, float speed, float age, float headYaw, float headPitch) {
            super.setupAnim(e, walk, speed, age, headYaw, headPitch);
            rightArm.y = leftArm.y = slim ? 2.5f : 2f;                                              // vanilla puts slim arms half a pixel too high once it moves them
            float hit = attackTime <= 0f ? 0f : Math.min(1f, 5f * Math.min(attackTime, 1f - attackTime)), swing = Mth.cos(walk * 0.6662f + Mth.PI) * speed;
            if (!riding) { arm(rightArm, 0, swing, 1f, age, hit); arm(leftArm, 1, -swing, -1f, age, hit); }
            FollowerFxLayer.Cast cast = FollowerFxLayer.cast(e.getId());
            FollowerFxData d = cast == null ? null : cast.data();
            if (d != null) {
                float t = cast.time(Mth.frac(age)), w = Mth.clamp(Math.min(t, d.ticks - t) / 3f, 0f, 1f);
                for (int i = 0; i < FollowerLookData.LIMBS; i++) {
                    if (d.limb[i] == null) continue;
                    float k = i == FollowerFxData.LEG_R || i == FollowerFxData.LEG_L ? w * (1f - Math.min(1f, speed * 2f)) : w;      // a follower that walks while it casts keeps its stride
                    ModelPart p = limb(i);
                    p.xRot = Mth.lerp(k, p.xRot, d.angle(i, 0, t));
                    p.yRot = Mth.lerp(k, p.yRot, d.angle(i, 1, t));
                    p.zRot = Mth.lerp(k, p.zRot, d.angle(i, 2, t));
                }
                float up = d.lift(t) * w * 16f;
                if (up != 0f) for (int i = 0; i < FollowerLookData.LIMBS; i++) limb(i).y -= up;        // vanilla sets every y again next frame
            }
            hat.copyFrom(head); jacket.copyFrom(body); rightSleeve.copyFrom(rightArm); leftSleeve.copyFrom(leftArm); rightPants.copyFrom(rightLeg); leftPants.copyFrom(leftLeg);
        }

        private void arm(ModelPart p, int side, float swing, float outward, float age, float hit) {
            float x = p.xRot, y = p.yRot, z = p.zRot, s = swing * look.swing[side];
            int r = (side == 0 ? FollowerFxData.ARM_R : FollowerFxData.ARM_L) * 3;
            p.xRot = look.rest[r] + s;
            p.yRot = look.rest[r + 1];
            p.zRot = look.rest[r + 2] + outward * Math.max(0f, s) * look.out[side];
            AnimationUtils.bobModelPart(p, age, outward);
            if (hit > 0f) { p.xRot = Mth.lerp(hit, p.xRot, x); p.yRot = Mth.lerp(hit, p.yRot, y); p.zRot = Mth.lerp(hit, p.zRot, z); }
        }
    }

    static final class Renderer extends MobRenderer<GachaFollowerEntity, PlayerModel<GachaFollowerEntity>> {
        private final Model look;

        Renderer(EntityRendererProvider.Context ctx, boolean slim) {
            super(ctx, new Model(ctx.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim), 0.4f);
            look = (Model) model;
            addLayer(new GachaFollowerRenderer.Ring<>(this));
            addLayer(new Worn(this, look));
            addLayer(new ItemInHandLayer<>(this, ctx.getItemInHandRenderer()) {
                @Override
                protected void renderArmWithItem(LivingEntity e, ItemStack held, ItemDisplayContext how, HumanoidArm arm, PoseStack pose, MultiBufferSource buffers, int light) {
                    if (e instanceof GachaFollowerEntity f && FollowerGear.ownWeapon(f.cardInfo(), held)) return;         // the look draws its own
                    super.renderArmWithItem(e, held, how, arm, pose, buffers, light);
                }
            });
        }

        void render(GachaFollowerEntity e, FollowerLookData d, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            look.look = d;
            render(e, yaw, partial, pose, buffers, light);
        }

        @Override public ResourceLocation getTextureLocation(GachaFollowerEntity e) { return picture(e.cardInfo().id()); }
    }

    /** Hair, armour, weapon: everything of the look that is not the skin. */
    private static final class Worn extends RenderLayer<GachaFollowerEntity, PlayerModel<GachaFollowerEntity>> {
        /** How far the followers of this frame are; the ranks of the last frame decide who is drawn whole. */
        private static final float[] AWAY = new float[256];
        private static int frame, drawn;
        private static float wholeTo = Float.MAX_VALUE, simpleTo = Float.MAX_VALUE;
        private final Model model;
        private final FollowerLookPose moved = new FollowerLookPose();
        private final float[] limb = new float[FollowerLookData.LIMBS * 3];
        private final Matrix4f[] at = new Matrix4f[FollowerLookPose.MAX], limbs = new Matrix4f[FollowerLookData.LIMBS];
        private final boolean[] hidden = new boolean[FollowerLookPose.MAX];
        private final Vector3f v = new Vector3f(), n = new Vector3f();

        Worn(RenderLayerParent<GachaFollowerEntity, PlayerModel<GachaFollowerEntity>> parent, Model model) {
            super(parent);
            this.model = model;
            for (int i = 0; i < at.length; i++) at[i] = new Matrix4f();
            for (int i = 0; i < limbs.length; i++) limbs[i] = new Matrix4f();
        }

        /** 0 whole, 1 without the smallest faces, 2 the largest faces only, still and without glow. */
        private static int detail(GachaFollowerEntity e) {
            if (frame != VfxManager.frame()) {
                frame = VfxManager.frame();
                java.util.Arrays.sort(AWAY, 0, drawn);
                wholeTo = drawn > WHOLE ? AWAY[WHOLE - 1] : Float.MAX_VALUE;
                simpleTo = drawn > WHOLE + SIMPLER ? AWAY[WHOLE + SIMPLER - 1] : Float.MAX_VALUE;
                drawn = 0;
            }
            float far = (float) Minecraft.getInstance().getEntityRenderDispatcher().distanceToSqr(e);
            if (drawn < AWAY.length) AWAY[drawn++] = far;
            return far > SIMPLE_BEYOND_SQR || far > simpleTo ? 2 : far > WHOLE_WITHIN_SQR || far > wholeTo ? 1 : 0;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, GachaFollowerEntity e, float walk, float speed, float partial, float age, float headYaw, float headPitch) {
            FollowerLookData d = model.look;
            if (e.isInvisible()) return;
            int detail = detail(e);
            for (int i = 0; i < limbs.length; i++) {
                ModelPart p = model.limb(i);
                limb[i * 3] = p.xRot;
                limb[i * 3 + 1] = p.yRot;
                limb[i * 3 + 2] = p.zRot;
                pose.pushPose();
                p.translateAndRotate(pose);
                limbs[i].set(pose.last().pose());
                pose.popPose();
            }
            FollowerFxLayer.Cast cast = FollowerFxLayer.cast(e.getId());
            FollowerFxData fx = cast == null ? null : cast.data();
            boolean turns = fx != null && !fx.turns.isEmpty();
            if (turns) for (int g = 0; g < d.groups(); g++) {
                float[] r = fx.turns.get(d.name(g));
                float t = cast.time(partial), w = Mth.clamp(Math.min(t, fx.ticks - t) / 3f, 0f, 1f);
                if (r != null) for (int a = 0; a < 3; a++) moved.cast[g * 3 + a] = fx.slide(r, a, t) * w;
            }
            moved.set(d, limb, age, Math.min(1f, speed), detail < 2);
            if (turns) java.util.Arrays.fill(moved.cast, 0f);
            boolean mine = FollowerGear.ownWeapon(e.cardInfo(), e.getMainHandItem()), other = FollowerGear.ownWeapon(e.cardInfo(), e.getOffhandItem());
            for (int g = 0; g < d.groups(); g++) {
                float[] m = moved.m;
                int o = g * 12;
                at[g].set(m[o], m[o + 4], m[o + 8], 0f, m[o + 1], m[o + 5], m[o + 9], 0f, m[o + 2], m[o + 6], m[o + 10], 0f, m[o + 3], m[o + 7], m[o + 11], 1f);
                limbs[d.limb(g)].mul(at[g], at[g]);
                hidden[g] = d.held(g) == FollowerLookData.MAIN_HAND && !mine || d.held(g) == FollowerLookData.OFF_HAND && !other;
                if (fx != null) for (FollowerFxData.Away a : fx.away) if (cast.time(partial) >= a.from() && cast.time(partial) <= a.to() && a.group().equals(d.name(g))) hidden[g] = true;
            }
            ResourceLocation tex = picture(e.cardInfo().id() + "_look");
            int overlay = LivingEntityRenderer.getOverlayCoords(e, 0f);
            for (FollowerLookData.Run r : d.runs) {
                if (r.add && detail == 2) continue;
                VertexConsumer vc = buffers.getBuffer(r.add ? SafeAdditive.additive(tex) : RenderType.entityCutoutNoCull(tex));
                int rgb = 0xFFFFFFFF;
                if (r.add) {
                    float k = Mth.clamp(r.pulse.at(age), 0f, 1f);
                    rgb = 0xFF000000 | (int) ((r.pulse.rgb() >> 16 & 255) * k) << 16 | (int) ((r.pulse.rgb() >> 8 & 255) * k) << 8 | (int) ((r.pulse.rgb() & 255) * k);
                }
                draw(r, detail == 0 ? r.count : detail == 1 ? r.mid : r.far, vc, rgb, light, overlay);
            }
        }

        private void draw(FollowerLookData.Run r, int count, VertexConsumer vc, int rgb, int light, int overlay) {
            for (int q = 0; q < count; q++) {
                int g = r.group[q];
                if (hidden[g]) continue;
                boolean lit = r.add || r.bright[q];
                if (lit) n.set(0f, 1f, 0f);                                                          // straight up: the game's two suns give it their full light
                else at[g].transformDirection(r.normal[q * 3], r.normal[q * 3 + 1], r.normal[q * 3 + 2], n).normalize();
                int l = lit ? LightTexture.FULL_BRIGHT : light;
                for (int k = q * 20, end = k + 20; k < end; k += 5) {
                    at[g].transformPosition(r.vertex[k], r.vertex[k + 1], r.vertex[k + 2], v);
                    vc.addVertex(v.x, v.y, v.z, rgb, r.vertex[k + 3], r.vertex[k + 4], overlay, l, n.x, n.y, n.z);
                }
            }
        }
    }
}
