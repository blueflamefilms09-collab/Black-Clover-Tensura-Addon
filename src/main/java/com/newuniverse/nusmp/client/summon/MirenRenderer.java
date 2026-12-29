package com.newuniverse.nusmp.client.summon;

import com.newuniverse.nusmp.skill.summon.MirenEntity;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * Why: draws Miren, the Cardless, with the pack's person model ({@code summon_miren_new}: geo, texture, glow mask, the clips idle / walk / attack / ability). Client draw only: one model of a few hundred quads and one
 * glow pass, skipped beyond 64 blocks; the resource locations are built once. Not seen in a running game by its author.
 */
public final class MirenRenderer extends GeoEntityRenderer<MirenEntity> {
    private static final double CULL = 64.0;
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "geo/entity/summon_miren_new.geo.json");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/summon_miren_new.png");
    private static final ResourceLocation ANIM = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "animations/entity/summon_miren_new.animation.json");

    public MirenRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GeoModel<>() {
            @Override public ResourceLocation getModelResource(MirenEntity e) { return MODEL; }
            @Override public ResourceLocation getTextureResource(MirenEntity e) { return TEXTURE; }
            @Override public ResourceLocation getAnimationResource(MirenEntity e) { return ANIM; }
        });
        this.shadowRadius = 0.4f;
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public boolean shouldRender(MirenEntity e, Frustum frustum, double x, double y, double z) { return e.distanceToSqr(x, y, z) < CULL * CULL; }
}
