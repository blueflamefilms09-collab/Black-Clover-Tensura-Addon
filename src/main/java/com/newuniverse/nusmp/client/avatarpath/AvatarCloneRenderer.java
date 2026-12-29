package com.newuniverse.nusmp.client.avatarpath;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.client.aura.AuraRender;
import com.newuniverse.nusmp.client.geo.GeoDraw;
import com.newuniverse.nusmp.client.geo.GeoModelData;
import com.newuniverse.nusmp.client.playermodel.ExtraModels;
import com.newuniverse.nusmp.client.playermodel.PlayerLook;
import com.newuniverse.nusmp.skill.avatarpath.AvatarLooks;
import com.newuniverse.nusmp.skill.avatarpath.AvatarPathNet;
import io.github.manasmods.tensura.client.entity.human.CloneRenderer;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Map;

/**
 * Draws an avatar of a painted race with that race's body, its head pieces and the chosen colours; every other clone (and every other avatar) is left to Tensura's renderer.
 * Cost per painted avatar in view: one player model, its armour, at most 12 small boxes of its race, 32 of its outfit, 68 of its hairstyle (76 when it swings) and wings: 202 quads for a daemon, 326 for a harpy. Textures are made
 * once per look and kept (AvatarWardrobe).
 */
public final class AvatarCloneRenderer extends CloneRenderer {
    /** What the server said about each entity id it shows us. */
    static final Map<Integer, AvatarPathNet.Look> LOOKS = new HashMap<>();

    private final Painted wide, slim;

    public AvatarCloneRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        wide = new Painted(ctx, false);
        slim = new Painted(ctx, true);
    }

    @Override
    public void render(CloneEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (AvatarStage.draw(e, yaw, partial, pose, buffers, light)) return;
        AvatarPathNet.Look look = LOOKS.get(e.getId());
        if (look != null && !look.race().isEmpty() && AvatarPuppet.usable()) {
            if (AvatarPuppet.of(e, look).draw(e.getHeight() * e.getScale(), yaw, partial, pose, buffers, light)) {
                if (shouldShowName(e)) renderNameTag(e, e.getDisplayName(), pose, buffers, light, partial);
                return;
            }
        }
        AvatarLooks.Body body = look == null ? null : AvatarLooks.BODIES.get(look.family());
        if (body == null) super.render(e, yaw, partial, pose, buffers, light);
        else (body.slim() ? slim : wide).render(e, yaw, partial, pose, buffers, light);
    }

    @Override
    protected float getShadowRadius(CloneEntity e) { return AvatarStage.unborn(e) ? 0 : super.getShadowRadius(e); }

    /** The creation screen's body (a negative id, never a real entity) wears no name tag. */
    @Override
    protected boolean shouldShowName(CloneEntity e) { return e.getId() >= 0 && super.shouldShowName(e); }

    static ResourceLocation bodyTexture(AvatarPathNet.Look look) { return AvatarWardrobe.of(look).body(); }

    private static boolean undead(String family) { return family.equals("WIGHT") && AvatarLookConfig.undeadWight(); }

    static String file(String family) { return undead(family) ? "wight_undead" : family.toLowerCase(java.util.Locale.ROOT); }

    /** The painted body this client shows for a family; null for one that has none. */
    static AvatarLooks.Body paint(String family) { return undead(family) ? AvatarLooks.UNDEAD : AvatarLooks.BODIES.get(family); }

    /** The leather clothes every avatar is born in would hide the painted outfit, so they are not drawn; any other armour is. */
    private static final class Armour extends HumanoidArmorLayer<CloneEntity, PlayerModel<CloneEntity>, HumanoidArmorModel<CloneEntity>> {
        Armour(Painted parent, EntityRendererProvider.Context ctx, boolean slim) {
            super(parent, new HumanoidArmorModel<>(ctx.bakeLayer(slim ? ModelLayers.PLAYER_SLIM_INNER_ARMOR : ModelLayers.PLAYER_INNER_ARMOR)),
                    new HumanoidArmorModel<>(ctx.bakeLayer(slim ? ModelLayers.PLAYER_SLIM_OUTER_ARMOR : ModelLayers.PLAYER_OUTER_ARMOR)), ctx.getModelManager());
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, CloneEntity e, float swing, float amount, float partial, float age, float headYaw, float headPitch) {
            for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack worn = e.getItemBySlot(s);
                if (!worn.isEmpty() && !worn.is(Items.LEATHER_CHESTPLATE) && !worn.is(Items.LEATHER_LEGGINGS) && !worn.is(Items.LEATHER_BOOTS)) {
                    super.render(pose, buffers, light, e, swing, amount, partial, age, headYaw, headPitch);
                    return;
                }
            }
        }
    }

    private static final class Pieces extends RenderLayer<CloneEntity, PlayerModel<CloneEntity>> {
        Pieces(Painted parent) { super(parent); }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, CloneEntity e, float swing, float amount, float partial, float age, float headYaw, float headPitch) {
            pieces(LOOKS.get(e.getId()), e, getParentModel(), pose, buffers, light, swing, amount);
        }
    }

    /** The same on a puppet, on top of the game's own player renderer. */
    static final class PuppetPieces extends RenderLayer<net.minecraft.client.player.AbstractClientPlayer, PlayerModel<net.minecraft.client.player.AbstractClientPlayer>> {
        PuppetPieces(net.minecraft.client.renderer.entity.player.PlayerRenderer parent) { super(parent); }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, net.minecraft.client.player.AbstractClientPlayer e, float swing, float amount, float partial, float age, float headYaw, float headPitch) {
            if (e instanceof AvatarPuppet p && p.body() != null) pieces(p.look, e, getParentModel(), pose, buffers, light, swing, amount);
        }
    }

    private static void pieces(AvatarPathNet.Look look, LivingEntity e, PlayerModel<?> body, PoseStack pose, MultiBufferSource buffers, int light, float swing, float amount) {
        if (e.isInvisible() || look == null) return;
        AvatarWardrobe.Dress d = AvatarWardrobe.of(look);
        AvatarLooks.Style s = look.style();
        ItemStack chest = e.getItemBySlot(EquipmentSlot.CHEST), legs = e.getItemBySlot(EquipmentSlot.LEGS);
        boolean chestOn = !chest.isEmpty() && !chest.is(Items.LEATHER_CHESTPLATE), legsOn = !legs.isEmpty() && !legs.is(Items.LEATHER_LEGGINGS);          // real armour covers what sits under it
        boolean helmet = !e.getItemBySlot(EquipmentSlot.HEAD).isEmpty();
        String f = look.family();
        if (!(f.equals("WIGHT") && (s.cut() > 0 || d.hat() != null))) head(d.raceHead(), d.raceTexture(), body, pose, buffers, light);      // its hood would sit in the new hair or hat
        if (d.race() != null) parts(d.race(), d.raceTexture(), body, false, s.outfit() == 0 && !chestOn, s.outfit() == 0 && !chestOn, pose, buffers, light);
        if (d.outfit() != null) {
            parts(d.outfit(), d.outfitTexture(), body, AvatarLooks.BODIES.get(f).slim(), !chestOn, !chestOn && !legsOn, pose, buffers, light);
            if (!chestOn) {
                cape(d, body, pose, buffers, light, swing, amount);
                floats(d, body, pose, buffers);
            }
        }
        if (!helmet) {
            if (d.hat() != null) head(ExtraModels.of(d.hat()).views.get(PlayerLook.Anchor.HEAD), d.hatTexture(), body, pose, buffers, light);
            AvatarHair.move(d.joints(), e, body.head, swing, amount);
            head(d.cutHead(), d.cutTexture(), body, pose, buffers, light);
        }
        boolean harpy = f.equals("HARPY");
        if ((harpy ? AvatarLookConfig.harpyWings() : f.equals("DAEMON") && AvatarLookConfig.daemonWings()) && !chest.is(Items.ELYTRA)) AvatarWings.draw(harpy, e, look.entity() < 0, d.cape() != null && !chestOn, body.body, pose, buffers, light);
    }

    private static void head(GeoModelData view, ResourceLocation tex, PlayerModel<?> body, PoseStack pose, MultiBufferSource buffers, int light) {
        if (view != null) part(view, tex, body.head, 0, pose, buffers, light);
    }

    /** Everything of a model but its head pieces. */
    private static void parts(String model, ResourceLocation tex, PlayerModel<?> body, boolean slim, boolean torso, boolean legs, PoseStack pose, MultiBufferSource buffers, int light) {
        ExtraModels.Ready ready = ExtraModels.of(model);
        if (ready.empty()) return;
        for (var view : ready.views.entrySet()) {
            PlayerLook.Anchor at = view.getKey();
            if (at == PlayerLook.Anchor.HEAD || !(at == PlayerLook.Anchor.LEG_R || at == PlayerLook.Anchor.LEG_L ? legs : torso)) continue;
            ModelPart part = switch (at) {
                case HEAD -> body.head;
                case BODY -> body.body;
                case ARM_R -> body.rightArm;
                case ARM_L -> body.leftArm;
                case LEG_R -> body.rightLeg;
                case LEG_L -> body.leftLeg;
            };
            float in = !slim ? 0 : at == PlayerLook.Anchor.ARM_R ? 0.5f : at == PlayerLook.Anchor.ARM_L ? -0.5f : 0;      // sleeves are made for 4 pixel arms
            part(view.getValue(), tex, part, in, pose, buffers, light);
        }
    }

    private static void part(GeoModelData view, ResourceLocation tex, ModelPart part, float in, PoseStack pose, MultiBufferSource buffers, int light) {
        var rest = part.getInitialPose();                     // the pieces are built round the standing pose, so a crouch moves them along
        pose.pushPose();
        part.translateAndRotate(pose);
        pose.translate((in - rest.x) / 16f, -rest.y / 16f, -rest.z / 16f);
        GeoDraw.draw(pose, buffers.getBuffer(AuraRender.cutout(tex)), view, null, 0f, GeoDraw.Space.PLAYER, light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        pose.popPose();
    }

    /** The cloth on the back lifts as the avatar walks, hinged at the shoulders. */
    private static void cape(AvatarWardrobe.Dress d, PlayerModel<?> body, PoseStack pose, MultiBufferSource buffers, int light, float swing, float amount) {
        if (d.cape() == null) return;
        float go = Math.min(1, amount);
        pose.pushPose();
        body.body.translateAndRotate(pose);
        pose.translate(0, 1 / 16f, 2.5f / 16f);
        pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(go * (34 + 6 * net.minecraft.util.Mth.sin(swing * 0.66f))));
        pose.translate(0, -1 / 16f, -2.5f / 16f);
        GeoDraw.draw(pose, buffers.getBuffer(AuraRender.cutout(d.outfitTexture())), d.cape(), null, 0f, GeoDraw.Space.PLAYER, light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        pose.popPose();
    }

    /** A sorcerer's runes, beetles, flames ... circle the chest once in 40 s and bob a little; they glow. */
    private static void floats(AvatarWardrobe.Dress d, PlayerModel<?> body, PoseStack pose, MultiBufferSource buffers) {
        if (d.floats() == null) return;
        float turn = net.minecraft.Util.getMillis() % 40000 / 40000f * net.minecraft.util.Mth.TWO_PI;
        pose.pushPose();
        body.body.translateAndRotate(pose);
        pose.translate(0, net.minecraft.util.Mth.sin(turn * 10) / 16f, 0);
        pose.mulPose(com.mojang.math.Axis.YP.rotation(turn));
        GeoDraw.draw(pose, buffers.getBuffer(AuraRender.cutout(d.outfitTexture())), d.floats(), null, 0f, GeoDraw.Space.PLAYER, net.minecraft.client.renderer.LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        pose.popPose();
    }

    private static final class Painted extends LivingEntityRenderer<CloneEntity, PlayerModel<CloneEntity>> {
        Painted(EntityRendererProvider.Context ctx, boolean slim) {
            super(ctx, new PlayerModel<>(ctx.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim), 0.5f);
            addLayer(new Armour(this, ctx, slim));
            addLayer(new ItemInHandLayer<>(this, ctx.getItemInHandRenderer()));
            addLayer(new Pieces(this));
        }

        @Override
        public ResourceLocation getTextureLocation(CloneEntity e) {
            AvatarPathNet.Look look = LOOKS.get(e.getId());
            return bodyTexture(look);
        }

        @Override
        protected boolean shouldShowName(CloneEntity e) { return e.getId() >= 0 && super.shouldShowName(e); }

        @Override
        protected void scale(CloneEntity e, PoseStack pose, float partial) {
            float s = 0.9375f * e.getHeight();
            pose.scale(s, s, s);
        }
    }
}
