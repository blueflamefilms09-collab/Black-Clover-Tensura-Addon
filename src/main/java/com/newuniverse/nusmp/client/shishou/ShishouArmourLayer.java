package com.newuniverse.nusmp.client.shishou;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.client.SafeAdditive;
import com.newuniverse.nusmp.shishou.ShishouComponents;
import com.newuniverse.nusmp.shishou.ShishouConfig;
import com.newuniverse.nusmp.shishou.ShishouForms;
import com.newuniverse.nusmp.shishou.ShishouItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Why (owner, 2026-12-19): the Armour form of Form Transformation is a full set worn by the wielder. While the wielder holds Shishou in the Armour form (the form is on the held stack, so every client that
 * sees the stack sees the armour), this layer draws a helm, plate, arms and greaves in the sword's silver, gold and cyan, plus an additive cyan crack pass. Textures from tools/shishou/gen_shishou_armour.py
 * (a script, not an art app). Cost per wearer in view: two model renders (about 80 quads each) plus the glow pass; nothing drawn for anyone not in the form. NOT seen in a running game.
 */
public final class ShishouArmourLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation L1 = tex("layer_1"), L2 = tex("layer_2"), G1 = tex("layer_1_glow"), G2 = tex("layer_2_glow");
    private final HumanoidModel<AbstractClientPlayer> outer, inner;

    private static ResourceLocation tex(String n) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/shishou_armour/" + n + ".png"); }

    public ShishouArmourLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, EntityModelSet models) {
        super(parent);
        outer = new HumanoidModel<>(models.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
        inner = new HumanoidModel<>(models.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR));
    }

    private static boolean worn(AbstractClientPlayer p) {
        if (!ShishouConfig.realForms()) return false;
        for (ItemStack s : new ItemStack[]{p.getMainHandItem(), p.getOffhandItem()}) if (s.getItem() instanceof ShishouItem && ShishouComponents.form(s) == ShishouForms.ARMOUR) return true;
        return false;
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, float swing, float amount, float partial, float age, float headYaw, float headPitch) {
        if (p.isInvisible() || p.isSpectator() || !worn(p)) return;
        part(pose, buffers, light, p, outer, L1, G1, true);
        part(pose, buffers, light, p, inner, L2, G2, false);
    }

    private void part(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, HumanoidModel<AbstractClientPlayer> m, ResourceLocation tex, ResourceLocation glow, boolean main) {
        getParentModel().copyPropertiesTo(m);
        m.setAllVisible(true);
        if (!main) { m.head.visible = false; m.hat.visible = false; m.leftArm.visible = false; m.rightArm.visible = false; }      // leggings only the body part + legs
        m.renderToBuffer(pose, buffers.getBuffer(RenderType.armorCutoutNoCull(tex)), light, OverlayTexture.NO_OVERLAY, -1);
        m.renderToBuffer(pose, buffers.getBuffer(SafeAdditive.additive(glow)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
    }
}
