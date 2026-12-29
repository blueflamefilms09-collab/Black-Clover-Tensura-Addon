package com.newuniverse.nusmp.client.devil;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.arc.npc.BlackBullsNpcs;
import com.newuniverse.nusmp.blackclover.ModeArmor;
import com.newuniverse.nusmp.client.playermodel.PlayerAssets;
import com.newuniverse.nusmp.client.playermodel.PlayerBody;
import com.newuniverse.nusmp.client.playermodel.PlayerLook;
import com.newuniverse.nusmp.client.playermodel.PlayerModelRenderer;
import com.newuniverse.nusmp.client.shadow.DevilOverlay;
import com.newuniverse.nusmp.devil.phase2.DevilTrialEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

/** Nacht Faust in the training of the full Devil Union (book.AstaUnion): his own look with the Unite Mode: Canis overlay a player's Shadow magic wears. */
final class NachtUniteBody implements PlayerBody<DevilTrialEntity> {
    @Override
    public PlayerLook look(DevilTrialEntity e) { return PlayerAssets.look(PlayerAssets.bcId(BlackBullsNpcs.NACHT.id())); }

    @Override
    public void layers(PlayerModelRenderer.Body<DevilTrialEntity> body, EntityRendererProvider.Context ctx) {
        body.addLayer(new RenderLayer<DevilTrialEntity, PlayerModel<DevilTrialEntity>>(body) {
            @Override
            @SuppressWarnings("unchecked")
            public void render(PoseStack pose, MultiBufferSource buffers, int light, DevilTrialEntity e, float limbSwing, float limbSwingAmount, float partial, float age, float yaw, float pitch) {
                if (!e.isInvisible()) DevilOverlay.draw(ModeArmor.Mode.DEVIL_CANIS, pose, buffers, light, (PlayerModel<AbstractClientPlayer>) (PlayerModel<?>) getParentModel(), age, 1, limbSwingAmount);
            }
        });
    }
}
