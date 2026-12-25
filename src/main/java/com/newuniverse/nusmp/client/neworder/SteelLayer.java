package com.newuniverse.nusmp.client.neworder;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.client.NURenderTypes;
import com.newuniverse.nusmp.vfx.client.layer.NewOrderLayer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Body of steel: the player's own model once more in brushed steel, and a light that runs over it. Cost: one map lookup a player a frame; two more model draws while the rule stands. */
final class SteelLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final RenderType STEEL = RenderType.entityTranslucent(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/neworder/steel.png"));
    private static final ResourceLocation GLINT = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/neworder/steel_glint.png");

    /** The steps of the running light, each made once. */
    private static final RenderType[] RUN = new RenderType[128];

    private SteelLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }

    static void addLayers(EntityRenderersEvent.AddLayers e) { for (var skin : e.getSkins()) if (e.getSkin(skin) instanceof PlayerRenderer r) r.addLayer(new SteelLayer(r)); }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, float swing, float amount, float partial, float age, float yaw, float pitch) {
        if (p.isInvisible()) return;
        float show = NewOrderLayer.steel(p.getId(), p.level().getGameTime() + partial);
        if (show <= 0f) return;
        getParentModel().renderToBuffer(pose, buffers.getBuffer(STEEL), light, LivingEntityRenderer.getOverlayCoords(p, 0f), (int) (150 * show) << 24 | 0xFFFFFF);
        int run = (int) (age * 0.012f * RUN.length) & RUN.length - 1;
        if (RUN[run] == null) RUN[run] = NURenderTypes.spiritSwirl(GLINT, run / (float) RUN.length, run / (float) RUN.length);
        int glow = (int) (150 * show);                                       // this pass is additive: its strength is in the colour
        getParentModel().renderToBuffer(pose, buffers.getBuffer(RUN[run]), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFF000000 | glow << 16 | glow << 8 | glow);
    }
}
