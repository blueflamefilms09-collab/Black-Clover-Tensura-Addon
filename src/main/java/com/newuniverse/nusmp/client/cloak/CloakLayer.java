package com.newuniverse.nusmp.client.cloak;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.cloak.CloakConfig;
import com.newuniverse.nusmp.cloak.CloakDesign;
import com.newuniverse.nusmp.cloak.CloakItem;
import com.newuniverse.nusmp.cloak.CloakPower;
import com.newuniverse.nusmp.cloak.CloakRules;
import com.newuniverse.nusmp.vfx.client.FlatPropsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Draws the cloak someone wears (players and armour stands): at most 12 boxes and one picture, up to 64 blocks away, in one draw call. The cloak in a player's Curios place is looked up twice a second. */
public final class CloakLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    public CloakLayer(RenderLayerParent<T, M> parent) { super(parent); }

    /** The table shows what is being made on the player: set only while its screen draws the figure. */
    static CloakDesign preview;

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T e, float swing, float amount, float partial, float age, float yaw, float pitch) {
        boolean show = preview != null && e == Minecraft.getInstance().player;
        if (!show && (e.isInvisible() || !CloakConfig.on() || !FlatPropsConfig.ownCloaks())) return;
        CloakDesign d = preview;
        if (!show) {
            if (Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(e.position()) > 64 * 64) return;
            ItemStack s = CloakPower.worn(e, 10); if (s.isEmpty()) return;
            d = CloakDesign.of(s);
        }
        boolean up = CloakRules.get(d.cut(), CloakRules.UP) > 0 && (show || e.getItemBySlot(EquipmentSlot.HEAD).isEmpty());
        int cut = CloakRules.with(d.cut(), CloakRules.UP, up ? 1 : 0); ItemStack chest = e.getItemBySlot(EquipmentSlot.CHEST);
        ResourceLocation tex = CloakLook.texture(cut, d.badge()); if (tex == null) return;
        VertexConsumer to = buffers.getBuffer(RenderType.entityCutoutNoCull(tex)); int overlay = net.minecraft.client.renderer.entity.LivingEntityRenderer.getOverlayCoords(e, 0);
        for (CloakLook.Piece p : CloakLook.model(cut, up, !chest.isEmpty() && !(chest.getItem() instanceof CloakItem))) {
            @SuppressWarnings("unchecked") HumanoidModel<T> m = (HumanoidModel<T>) p.model();
            getParentModel().copyPropertiesTo(m); m.setAllVisible(true);
            if (p.tail()) {                                                            // the lower cape lags behind the legs; it hangs from the shoulders, so it turns with the body and a little more
                m.body.xRot += amount * (.42f + .10f * Mth.cos(swing * .6662f * 2)) + .015f * Mth.sin(age * .06f);
            }
            m.renderToBuffer(pose, to, light, overlay == 0 ? OverlayTexture.NO_OVERLAY : overlay, -1);
        }
    }
}
