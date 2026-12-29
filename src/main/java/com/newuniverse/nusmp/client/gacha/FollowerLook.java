package com.newuniverse.nusmp.client.gacha;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.client.SafeAdditive;
import com.newuniverse.nusmp.gacha.FollowerGear;
import com.newuniverse.nusmp.gacha.GachaFollowerEntity;
import com.newuniverse.nusmp.vfx.client.VfxManager;
import com.newuniverse.nusmp.vfx.client.follower.BeastMotion;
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
 * The approved looks of the followers (docs/owner/handoff/gacha-skills.md): their skin on the vanilla player model, everything worn and held from the file tools/followers/bake_looks.py wrote, their way of
 * standing, and the pose of the move they are casting. {@code followers.newLooks} off = the looks from before. Two draw calls more than a plain skin; at most {@link #WHOLE} followers a frame are drawn whole (2,700 quads each at
 * the most, about 1,600 on average), {@link #SIMPLER} more without their smallest faces, the rest and those beyond 48 blocks with their largest faces only (420 at the most). Render thread only.
 */
public final class FollowerLook {
    private FollowerLook() {}

    private static final Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static final Set<String> IDS = Set.of("aurora_maid", "cinder_sage", "clockwork", "crimson_sovereign", "dawnbreaker", "ember_archmage", "fenrir", "gale_lancer", "hollow_star", "last_bulwark", "moonblade", "stonehide",
            "veil_empress", "void_fletcher", "war_doll", "winterfang", "world_tree_guardian", "eclipse_queen", "heavenpiercer", "primordial_dragon", "grace_of_the_first_dawn",
            "hearthguard", "thornbow", "dusk_acolyte", "ironvine", "sparkwright", "mistwalker", "abyss_harpooner", "stormcaller_regent", "phoenix_vestal", "obsidian_juggernaut",
            "shadow_ronin", "starforge_artificer", "dragonbane_templar", "tempest_archon", "verdant_oracle", "nightfall_huntress", "titan_of_ash", "celestial_lancer",
            "emberwing_knight", "frostweaver", "sunpetal_cleric", "ravenshot", "granite_warden", "tempest_dancer", "runebound_scholar");
    private static final int WHOLE = 8, SIMPLER = 16;
    private static final float WHOLE_WITHIN_SQR = 24 * 24, SIMPLE_BEYOND_SQR = 48 * 48;
    private static final Map<String, CompletableFuture<FollowerLookData>> FILES = new HashMap<>();
    private static volatile boolean on = true;

    public static void setOn(boolean v) { on = v; }

    /** Followers that are animals: a body on four legs of its own ({@code follower_look/beast}, {@code textures/entity/gacha/look/beast}). {@code followers.animalForms} off = the same two on two legs. */
    private static final Set<String> BEASTS = Set.of("fenrir", "primordial_dragon");
    private static volatile boolean animals = true;
    public static void setAnimals(boolean v) { animals = v; }
    /** Whether this follower is drawn with an animal's body now. */
    public static boolean beast(net.minecraft.world.entity.Entity e) { return e instanceof GachaFollowerEntity f && on && beast(f.cardInfo().id()); }
    private static boolean beast(String card) { return animals && FollowerFxLayer.remade() && BEASTS.contains(card); }
    private static ResourceLocation asset(String folder, String card, String file) {
        return beast(card) ? ResourceLocation.fromNamespaceAndPath("anime_multiverse", folder + "/beast/" + file) : FollowerFxLayer.asset(Minecraft.getInstance().getResourceManager(), folder, file);
    }

    /** Whether a card has a look of its own, whatever the setting says. */
    public static boolean has(String card) { return IDS.contains(card); }

    /** The look of a card, or null when it has none, it is still being read, or the setting is off. */
    static FollowerLookData get(String card) {
        if (!on || !IDS.contains(card)) return null;
        return (beast(card) ? file("beast " + card, asset("follower_look", card, card + ".look.gz")) : FollowerFxLayer.remade() ? file(card) : file("first " + card, asset("follower_look", card, card + ".look.gz"))).getNow(null);
    }

    /** What a card looks like now, whatever the settings say (its armour is drawn from it). */
    static CompletableFuture<FollowerLookData> file(String card) { return file(card, ResourceLocation.fromNamespaceAndPath("anime_multiverse", "follower_look/" + card + ".look.gz")); }

    private static CompletableFuture<FollowerLookData> file(String key, ResourceLocation at) {
        CompletableFuture<FollowerLookData> f = FILES.get(key);
        if (f == null) {
            var resources = Minecraft.getInstance().getResourceManager();
            f = CompletableFuture.supplyAsync(() -> {
                try (var in = resources.open(at)) {
                    return FollowerLookData.read(in);
                } catch (IOException | RuntimeException e) {
                    LOG.warn("The follower look {} cannot be read", at, e);
                    return null;
                }
            }, net.minecraft.Util.backgroundExecutor());
            FILES.put(key, f);
        }
        return f;
    }

    private static final Map<String, ResourceLocation> NEW = new HashMap<>(), FIRST = new HashMap<>(), BEAST = new HashMap<>();
    private static ResourceLocation picture(String card, String part) {
        return (beast(card) ? BEAST : FollowerFxLayer.remade() ? NEW : FIRST).computeIfAbsent(card + part, k -> asset("textures/entity/gacha/look", card, k + ".png"));
    }

    /** The plain shot of an archer ({@code <card>_shoot}, 60 ticks): 0 the arrow leaves, 14 the next is laid on, 26 drawn, 30 as at 0, 34 to 48 back to rest. The hits come every 30 ticks, so shot follows shot without a seam. */
    private static final int SHOT_OVER = 48;
    /** The archers with a shot of their own. */
    private static final Set<String> ARCHERS = Set.of("void_fletcher", "veil_empress", "heavenpiercer", "thornbow", "nightfall_huntress", "mistwalker", "abyss_harpooner", "ravenshot");
    private static FollowerFxData shot(GachaFollowerEntity e, float partial) {
        String card = e.cardInfo().id();
        return e.sinceShot(partial) >= SHOT_OVER || !FollowerFxLayer.remade() || !ARCHERS.contains(card) || !FollowerGear.ownWeapon(e.cardInfo(), e.getMainHandItem()) ? null : FollowerFxLayer.file(card + "_shoot").getNow(null);
    }
    /** How a follower stands ({@code <card>_idle}, a loop): added to the way it rests, gone while it walks or casts. */
    private static FollowerFxData idle(GachaFollowerEntity e) {
        return !FollowerFxLayer.remade() || !IDS.contains(e.cardInfo().id()) || e.isPassenger() || beast(e) ? null : FollowerFxLayer.file(e.cardInfo().id() + "_idle").getNow(null);
    }
    /** Two of the same card do not move as one. */
    private static float idleTime(GachaFollowerEntity e, FollowerFxData d, float partial) { return ((e.tickCount + e.getId() * 37L) % d.ticks) + partial; }
    private static float stands(float speed) { return 1f - Math.min(1f, speed * 2.5f); }

    /** How the animals move: one {@link BeastMotion} each, gone with its entity. */
    private static final Map<GachaFollowerEntity, Mover> MOVERS = new java.util.WeakHashMap<>();
    private static final class Mover {
        final BeastMotion motion;
        final FollowerLookData look;
        int at;
        boolean swung, hurt;
        /** The groups of the body, which a move with acts of its own leaves to {@link BeastMotion}. */
        final boolean[] own;
        Mover(FollowerLookData d, GachaFollowerEntity e) { look = d; motion = new BeastMotion(d, e.getId() * 7919); at = e.tickCount - 1; own = new boolean[d.groups()]; for (int g = 0; g < own.length; g++) own[g] = BeastMotion.owns(d.name(g)); }

        /** Catches up with the ticks since the last frame, five at most. */
        void follow(GachaFollowerEntity e, boolean casts) {
            int n = Math.min(5, e.tickCount - at);
            at = e.tickCount;
            if (n <= 0) return;
            if (e.swinging && !swung) motion.strike();
            if (e.hurtTime > 0 && !hurt) motion.flinch();
            swung = e.swinging;
            hurt = e.hurtTime > 0;
            boolean rides = e.isPassenger();
            float x = (float) (e.getX() - e.xo), z = (float) (e.getZ() - e.zo), up = (float) (e.getY() - e.yo), turned = Mth.wrapDegrees(e.yBodyRot - e.yBodyRotO) * Mth.DEG_TO_RAD;
            for (; n > 0; n--) motion.tick(rides ? 0f : Mth.sqrt(x * x + z * z), rides ? 0f : up, turned, rides || e.onGround(), e.isInWater() && !e.onGround(), !casts);
        }
    }
    private static Mover mover(GachaFollowerEntity e, FollowerLookData d, boolean casts) {
        Mover m = MOVERS.get(e);
        if (m == null || m.look != d) MOVERS.put(e, m = new Mover(d, e));
        m.follow(e, casts);
        return m;
    }

    /** How much of the pose of a move counts at a moment: it comes and goes within three ticks. */
    private static float share(float t, float ticks) { return Mth.clamp(Math.min(t, ticks - t) / 3f, 0f, 1f); }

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
            head.zRot = body.xRot = body.zRot = 0f;                                                  // vanilla leaves these as the last follower had them: what is added below would pile up
            rightArm.y = leftArm.y = slim ? 2.5f : 2f;                                              // vanilla puts slim arms half a pixel too high once it moves them
            float hit = attackTime <= 0f ? 0f : Math.min(1f, 5f * Math.min(attackTime, 1f - attackTime)), swing = Mth.cos(walk * 0.6662f + Mth.PI) * speed;
            if (!riding) { arm(rightArm, 0, swing, 1f, age, hit); arm(leftArm, 1, -swing, -1f, age, hit); }
            FollowerFxData stand = idle(e);
            float still = stand == null ? 0f : stands(speed) * (1f - hit), rise = 0f;
            if (still > 0f) {
                float t = idleTime(e, stand, Mth.frac(age));
                for (int i = 0; i < FollowerLookData.LIMBS; i++) {
                    if (stand.limb[i] == null) continue;
                    ModelPart p = limb(i);
                    p.xRot += stand.angle(i, 0, t) * still;
                    p.yRot += stand.angle(i, 1, t) * still;
                    p.zRot += stand.angle(i, 2, t) * still;
                }
                rise = stand.lift(t) * still;
            }
            FollowerFxLayer.Cast cast = FollowerFxLayer.cast(e.getId());
            FollowerFxData d = cast == null ? shot(e, Mth.frac(age)) : cast.data();
            if (d != null) {
                float t = cast == null ? e.sinceShot(Mth.frac(age)) : cast.time(Mth.frac(age)), w = cast == null ? e.shotShare(t) : share(t, d.ticks);
                for (int i = 0; i < FollowerLookData.LIMBS; i++) {
                    if (d.limb[i] == null) continue;
                    float k = i == FollowerFxData.LEG_R || i == FollowerFxData.LEG_L ? w * (1f - Math.min(1f, speed * 2f)) : w;      // a follower that walks while it casts keeps its stride
                    ModelPart p = limb(i);
                    p.xRot = Mth.lerp(k, p.xRot, d.angle(i, 0, t));
                    p.yRot = Mth.lerp(k, p.yRot, d.angle(i, 1, t));
                    p.zRot = Mth.lerp(k, p.zRot, d.angle(i, 2, t));
                }
                rise = Mth.lerp(w, rise, d.lift(t));
            }
            if (rise != 0f) for (int i = 0; i < FollowerLookData.LIMBS; i++) limb(i).y -= rise * 16f;    // vanilla sets every y again next frame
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
                    if (e instanceof GachaFollowerEntity f && (beast(f) || FollowerGear.ownWeapon(f.cardInfo(), held))) return;         // the look draws its own, and an animal has no hand for another
                    super.renderArmWithItem(e, held, how, arm, pose, buffers, light);
                }
            });
        }

        void render(GachaFollowerEntity e, FollowerLookData d, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            look.look = d;
            render(e, yaw, partial, pose, buffers, light);
        }

        /** The turn of the whole body a move asks for: an archer stands side-on to what it aims at. */
        @Override
        protected void setupRotations(GachaFollowerEntity e, PoseStack pose, float bob, float yBodyRot, float partial, float scale) {
            super.setupRotations(e, pose, bob, yBodyRot, partial, scale);
            FollowerFxLayer.Cast cast = FollowerFxLayer.cast(e.getId());
            FollowerFxData fx = cast == null ? shot(e, partial) : cast.data();
            FollowerFxData stand = idle(e);
            float[] root = fx == null ? null : fx.turns.get("root"), rest = stand == null ? null : stand.turns.get("root");
            if (root == null && rest == null) return;
            float t = fx == null ? 0f : cast == null ? e.sinceShot(partial) : cast.time(partial), w = fx == null ? 0f : cast == null ? e.shotShare(t) : share(t, fx.ticks);
            float yaw = (root == null ? 0f : fx.slide(root, 1, t) * w) + (rest == null ? 0f : stand.slide(rest, 1, idleTime(e, stand, partial)) * stands(e.walkAnimation.speed(partial)) * (1f - w));
            pose.mulPose(com.mojang.math.Axis.YP.rotation(yaw));
        }

        @Override public ResourceLocation getTextureLocation(GachaFollowerEntity e) { return picture(e.cardInfo().id(), ""); }

        @Override protected float getShadowRadius(GachaFollowerEntity e) { return beast(e) ? 1.1f : super.getShadowRadius(e); }

        /** Above the horns and the ears. */
        @Override
        protected void renderNameTag(GachaFollowerEntity e, net.minecraft.network.chat.Component name, PoseStack pose, MultiBufferSource buffers, int light, float partial) {
            pose.pushPose();
            if (beast(e)) pose.translate(0f, 1.3f, 0f);
            super.renderNameTag(e, name, pose, buffers, light, partial);
            pose.popPose();
        }
    }

    /** How far the followers, and those who wear their armour, of this frame are; the ranks of the last frame decide who is drawn whole. */
    private static final float[] AWAY = new float[256];
    private static int frame, drawn, last, lastDetail;
    private static float wholeTo = Float.MAX_VALUE, simpleTo = Float.MAX_VALUE;

    /** 0 whole, 1 without the smallest faces, 2 the largest faces only, still and without glow. The pieces of one wearer come one after the other and count once. */
    static int detail(LivingEntity e) {
        if (frame != VfxManager.frame()) {
            frame = VfxManager.frame();
            java.util.Arrays.sort(AWAY, 0, drawn);
            wholeTo = drawn > WHOLE ? AWAY[WHOLE - 1] : Float.MAX_VALUE;
            simpleTo = drawn > WHOLE + SIMPLER ? AWAY[WHOLE + SIMPLER - 1] : Float.MAX_VALUE;
            drawn = 0;
        } else if (drawn > 0 && last == e.getId()) return lastDetail;
        float far = (float) Minecraft.getInstance().getEntityRenderDispatcher().distanceToSqr(e);
        if (drawn < AWAY.length) AWAY[drawn++] = far;
        last = e.getId();
        return lastDetail = far > SIMPLE_BEYOND_SQR || far > simpleTo ? 2 : far > WHOLE_WITHIN_SQR || far > wholeTo ? 1 : 0;
    }

    /** Hair, armour, weapon: everything of the look that is not the skin. */
    private static final class Worn extends RenderLayer<GachaFollowerEntity, PlayerModel<GachaFollowerEntity>> {
        private final Model model;
        private final FollowerLookPose moved = new FollowerLookPose();
        private final float[] limb = new float[FollowerLookData.LIMBS * 3];
        private final Matrix4f[] at = new Matrix4f[FollowerLookPose.MAX], limbs = new Matrix4f[FollowerLookData.LIMBS];
        private final boolean[] hidden = new boolean[FollowerLookPose.MAX];
        private final Vector3f v = new Vector3f(), n = new Vector3f();
        private float pull;

        Worn(RenderLayerParent<GachaFollowerEntity, PlayerModel<GachaFollowerEntity>> parent, Model model) {
            super(parent);
            this.model = model;
            for (int i = 0; i < at.length; i++) at[i] = new Matrix4f();
            for (int i = 0; i < limbs.length; i++) limbs[i] = new Matrix4f();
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
            FollowerFxData fx = cast == null ? shot(e, partial) : cast.data();
            float t = fx == null ? 0f : cast == null ? e.sinceShot(partial) : cast.time(partial), w = fx == null ? 0f : cast == null ? e.shotShare(t) : share(t, fx.ticks);
            FollowerFxData stand = detail < 2 ? idle(e) : null;
            Mover animal = beast(e) && d.find("beast") >= 0 ? mover(e, d, fx != null) : null;
            if (animal != null) animal.motion.cast(cast == null || fx == null ? null : cast.id(), t, fx == null ? 0f : fx.lift(t));
            boolean[] own = animal != null && animal.motion.acts() ? animal.own : null;
            boolean turns = fx != null && !fx.turns.isEmpty(), sways = stand != null && !stand.turns.isEmpty();
            float at0 = sways ? idleTime(e, stand, partial) : 0f, still = sways ? stands(speed) * (1f - w) : 0f;
            if (turns || sways) for (int g = 0; g < d.groups(); g++) {
                float[] r = turns && (own == null || !own[g]) ? fx.turns.get(d.name(g)) : null, s = sways ? stand.turns.get(d.name(g)) : null;
                for (int a = 0; a < 3; a++) moved.cast[g * 3 + a] = (r == null ? 0f : fx.slide(r, a, t) * w) + (s == null ? 0f : stand.slide(s, a, at0) * still);
            }
            if (animal != null) {
                animal.motion.apply(moved, partial, 1f - w);
                java.util.Arrays.fill(limb, FollowerFxData.LEG_R * 3, FollowerFxData.LEG_R * 3 + 3, 0f);                // its legs are not the player model's
                java.util.Arrays.fill(limb, FollowerFxData.LEG_L * 3, FollowerFxData.LEG_L * 3 + 3, 0f);
            }
            moved.set(d, limb, age, Math.min(1f, speed), detail < 2);
            if (turns || sways || animal != null) java.util.Arrays.fill(moved.cast, 0f);
            if (animal != null) java.util.Arrays.fill(moved.shift, 0f);
            boolean mine = beast(e) || FollowerGear.ownWeapon(e.cardInfo(), e.getMainHandItem()), other = FollowerGear.ownWeapon(e.cardInfo(), e.getOffhandItem());
            for (int g = 0; g < d.groups(); g++) {
                float[] m = moved.m;
                int o = g * 12;
                at[g].set(m[o], m[o + 4], m[o + 8], 0f, m[o + 1], m[o + 5], m[o + 9], 0f, m[o + 2], m[o + 6], m[o + 10], 0f, m[o + 3], m[o + 7], m[o + 11], 1f);
                limbs[d.limb(g)].mul(at[g], at[g]);
                hidden[g] = d.held(g) == FollowerLookData.MAIN_HAND && !mine || d.held(g) == FollowerLookData.OFF_HAND && !other;
                if (fx != null) for (FollowerFxData.Away a : fx.away) if (t >= a.from() && t <= a.to() && a.group().equals(d.name(g))) hidden[g] = true;
                if (animal != null && animal.motion.mouth() > 0.3f && d.name(g).equals("jaw_blade")) hidden[g] = true;      // it lets go of the blade to howl and to bite
            }
            float[] bow = turns ? fx.turns.get("draw") : null;                                        // how far the string is back, and whether an arrow lies on it
            pull = bow == null ? 0f : fx.slide(bow, 0, t) * w;
            boolean arrow = bow != null && w > 0.5f && fx.slide(bow, 1, t) > 0.5f;
            if (d.bow) for (int g = 0; g < d.groups(); g++) if (!arrow && d.name(g).equals("arrow")) hidden[g] = true;
            ResourceLocation tex = picture(e.cardInfo().id(), "_look");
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
                float[] far = pull == 0f || r.pulled == null ? null : r.pulled[q];
                for (int k = q * 20, end = k + 20, s = 0; k < end; k += 5, s += 3) {
                    if (far == null) at[g].transformPosition(r.vertex[k], r.vertex[k + 1], r.vertex[k + 2], v);
                    else at[g].transformPosition(r.vertex[k] + far[s] * pull, r.vertex[k + 1] + far[s + 1] * pull, r.vertex[k + 2] + far[s + 2] * pull, v);
                    vc.addVertex(v.x, v.y, v.z, rgb, r.vertex[k + 3], r.vertex[k + 4], overlay, l, n.x, n.y, n.z);
                }
            }
        }
    }
}
