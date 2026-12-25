package com.newuniverse.nusmp.client.shishou.system;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.shishou.linked.LichBossEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Why (6.8.0): the Dungeon Master Lich as a tall robed skeleton (the vanilla skeleton model at 1.5 times, its own purple-and-gold texture from tools/shishou/gen_lich_art.py). One model, no extra layers. Not seen in a game by its author. */
public class LichRenderer extends HumanoidMobRenderer<LichBossEntity, HumanoidModel<LichBossEntity>> {
    private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/dungeon_lich.png");

    public LichRenderer(EntityRendererProvider.Context ctx) { super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.SKELETON)), 0.8f); }

    @Override public ResourceLocation getTextureLocation(LichBossEntity e) { return TEX; }

    @Override protected void scale(LichBossEntity e, PoseStack pose, float partial) { pose.scale(1.5f, 1.5f, 1.5f); }
}
