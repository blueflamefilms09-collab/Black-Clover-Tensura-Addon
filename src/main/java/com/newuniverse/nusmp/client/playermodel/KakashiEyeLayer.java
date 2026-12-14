package com.newuniverse.nusmp.client.playermodel;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.client.sharingan.SharinganEyeLayer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;

/**
 * Why (5.93.0): the Sharingan on the Kakashi boss. His left eye glows on the face: three tomoe while the band is pushed up for a move, the Kamui Mangekyo from phase 3 and in the Susano'o look.
 * Covered by the hitai-ate otherwise. Cost: one emissive quad per frame, only while the eye is bare, nothing beyond 48 blocks or while invisible. Client only; reads the look the renderer chose.
 * Not seen in a running game by its author.
 */
public final class KakashiEyeLayer<T extends LivingEntity> extends RenderLayer<T, PlayerModel<T>> {
    private static final double FAR2 = 48.0 * 48.0;
    private static final ResourceLocation TOMOE3 = SharinganEyeLayer.tex("eye_3"), MANGEKYO = SharinganEyeLayer.tex("eye_mk_right");
    private final PlayerModelRenderer.Body<T> owner;

    public KakashiEyeLayer(PlayerModelRenderer.Body<T> owner) {
        super(owner);
        this.owner = owner;
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T e, float limbSwing, float limbSwingAmount, float partial, float age, float netHeadYaw, float headPitch) {
        PlayerLook look = owner.look();
        if (look == null || e.isInvisible() || e.isDeadOrDying() || KakashiLooks.COVERED.equals(look.id())) return;
        if (!KakashiLooks.isKakashi(look.id())) return;
        if (net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher().distanceToSqr(e) > FAR2) return;
        ResourceLocation tex = KakashiLooks.OPEN.equals(look.id()) ? TOMOE3 : MANGEKYO;
        pose.pushPose();
        getParentModel().head.translateAndRotate(pose);
        pose.scale(1f / 16f, 1f / 16f, 1f / 16f);
        Matrix4f m = pose.last().pose();
        SharinganEyeLayer.quad(buffers, m, tex, 1.1f);          // his left eye (the viewer's right of the face)
        pose.popPose();
    }
}
