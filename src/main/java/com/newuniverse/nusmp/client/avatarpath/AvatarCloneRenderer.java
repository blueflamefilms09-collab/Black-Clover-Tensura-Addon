package com.newuniverse.nusmp.client.avatarpath;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.client.aura.AuraRender;
import com.newuniverse.nusmp.client.geo.GeoDraw;
import com.newuniverse.nusmp.client.playermodel.ExtraModels;
import com.newuniverse.nusmp.client.playermodel.PlayerAssets;
import com.newuniverse.nusmp.client.playermodel.PlayerLook;
import com.newuniverse.nusmp.skill.avatarpath.AvatarLooks;
import com.newuniverse.nusmp.skill.avatarpath.AvatarPathNet;
import io.github.manasmods.tensura.client.entity.human.CloneRenderer;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Draws an avatar of a painted race with that race's body, its head pieces and the chosen colours; every other clone (and every other avatar) is left to Tensura's renderer.
 * Cost per painted avatar in view: one player model, its armour, at most 12 small boxes. Textures are made once per race and colour choice and kept.
 */
public final class AvatarCloneRenderer extends CloneRenderer {
    /** What the server said about each entity id it shows us. */
    static final Map<Integer, AvatarPathNet.Look> LOOKS = new HashMap<>();
    private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();

    private final Painted wide, slim;

    public AvatarCloneRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        wide = new Painted(ctx, false);
        slim = new Painted(ctx, true);
    }

    @Override
    public void render(CloneEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        AvatarPathNet.Look look = LOOKS.get(e.getId());
        AvatarLooks.Body body = look == null ? null : AvatarLooks.BODIES.get(look.family());
        if (body == null) super.render(e, yaw, partial, pose, buffers, light);
        else (body.slim() ? slim : wide).render(e, yaw, partial, pose, buffers, light);
    }

    /** The creation screen's body (a negative id, never a real entity) wears no name tag. */
    @Override
    protected boolean shouldShowName(CloneEntity e) { return e.getId() >= 0 && super.shouldShowName(e); }

    /** The texture at {@code path} with the chosen hair and eye colours. */
    private static ResourceLocation texture(String path, AvatarLooks.Body body, int hair, int eyes) {
        ResourceLocation from = ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, path);
        if (hair == 0 && eyes == 0) return from;
        return TEXTURES.computeIfAbsent(path + "#" + hair + "#" + eyes, key -> {
            try (var in = Minecraft.getInstance().getResourceManager().open(from)) {
                NativeImage image = NativeImage.read(in);
                for (int x = 0; x < image.getWidth(); x++)
                    for (int y = 0; y < image.getHeight(); y++) {
                        int abgr = image.getPixelRGBA(x, y), rgb = (abgr & 0xFF) << 16 | (abgr & 0xFF00) | (abgr >> 16 & 0xFF);
                        int to = AvatarLooks.recolour(body, hair, eyes, rgb);
                        if (to != rgb) image.setPixelRGBA(x, y, abgr & 0xFF000000 | (to & 0xFF) << 16 | (to & 0xFF00) | to >> 16);
                    }
                return Minecraft.getInstance().getTextureManager().register("avatar_look", new DynamicTexture(image));
            } catch (IOException missing) {
                return from;
            }
        });
    }

    /** The leather clothes every avatar is born in would hide the painted outfit, so they are not drawn; any other armour is. */
    private static final class Armour extends HumanoidArmorLayer<CloneEntity, PlayerModel<CloneEntity>, HumanoidArmorModel<CloneEntity>> {
        Armour(Painted parent, EntityRendererProvider.Context ctx, boolean slim) {
            super(parent, new HumanoidArmorModel<>(ctx.bakeLayer(slim ? ModelLayers.PLAYER_SLIM_INNER_ARMOR : ModelLayers.PLAYER_INNER_ARMOR)),
                    new HumanoidArmorModel<>(ctx.bakeLayer(slim ? ModelLayers.PLAYER_SLIM_OUTER_ARMOR : ModelLayers.PLAYER_OUTER_ARMOR)), ctx.getModelManager());
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, CloneEntity e, float swing, float amount, float partial, float age, float headYaw, float headPitch) {
            for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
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
            AvatarPathNet.Look look = LOOKS.get(e.getId());
            if (e.isInvisible() || look == null) return;
            String model = "pmx_avatar_" + look.family().toLowerCase(java.util.Locale.ROOT);
            ExtraModels.Ready ready = ExtraModels.of(model);
            var cubes = ready.empty() ? null : ready.views.get(PlayerLook.Anchor.HEAD);
            if (cubes == null) return;
            ResourceLocation tex = texture("textures/entity/" + model + ".png", AvatarLooks.BODIES.get(look.family()), look.hair(), 0);
            var head = getParentModel().head;
            pose.pushPose();
            head.translateAndRotate(pose);
            pose.translate(-head.x / 16f, -head.y / 16f, -head.z / 16f);
            GeoDraw.draw(pose, buffers.getBuffer(AuraRender.cutout(tex)), cubes, null, 0f, GeoDraw.Space.PLAYER, light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            pose.popPose();
        }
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
            return texture("textures/entity/avatar/" + look.family().toLowerCase(java.util.Locale.ROOT) + ".png", AvatarLooks.BODIES.get(look.family()), look.hair(), look.eyes());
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
