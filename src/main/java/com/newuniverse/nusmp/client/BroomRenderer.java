package com.newuniverse.nusmp.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.newuniverse.nusmp.flight.BroomEntity;
import com.newuniverse.nusmp.flight.Flight;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The ridden Flying Broom: the item's own 3D model, handle first, bobbing a little and leaning into its flight. */
public class BroomRenderer extends EntityRenderer<BroomEntity> {
    private ItemStack stack = ItemStack.EMPTY;

    public BroomRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

    public static void register(EntityRenderersEvent.RegisterRenderers e) { e.registerEntityRenderer(Flight.BROOM_ENTITY.get(), BroomRenderer::new); }

    @Override
    public ResourceLocation getTextureLocation(BroomEntity e) { return TextureAtlas.LOCATION_BLOCKS; }

    @Override
    public void render(BroomEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (stack.isEmpty()) stack = new ItemStack(Flight.BROOM.get());
        float t = e.tickCount + partial;
        pose.pushPose();
        pose.translate(0, 0.42 + Mth.sin(t * 0.12f) * 0.03, 0);
        pose.mulPose(Axis.YP.rotationDegrees(180f - Mth.rotLerp(partial, e.yRotO, e.getYRot())));
        pose.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partial, e.xRotO, e.getXRot())));
        pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(t * 0.09f) * 2f));
        pose.scale(1.6f, 1.6f, 1.6f);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffers, e.level(), e.getId());
        pose.popPose();
        super.render(e, yaw, partial, pose, buffers, light);
    }
}
