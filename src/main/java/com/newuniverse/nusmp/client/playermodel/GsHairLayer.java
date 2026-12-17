package com.newuniverse.nusmp.client.playermodel;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.arc.ArcBoss;
import com.newuniverse.nusmp.arc.goku.GokuBoss;
import com.newuniverse.nusmp.arc.goku.GokuLadder;
import com.newuniverse.nusmp.client.aura.SaiyanLookClientConfig;
import com.newuniverse.nusmp.client.aura.StrandHairModel;
import com.newuniverse.nusmp.saiyan.SaiyanHair;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

/**
 * Why (5.10.0, owner: "the hair redesign should apply to the Goku boss as well"): the strand hair of the Saiyan players ({@link StrandHairModel}) on the Goku boss's redesigned player-model body, one hair
 * per step of his ladder ({@link SaiyanHair#bossHair}: Base black, the golden forms, the long Super Saiyan 3 mane, God red, Blue, the silver Ultra Instinct forms). Same settings as the players' hair
 * ({@code saiyan.hair} and {@code saiyan.strandHair}; off = the painted skin hair as before, nothing is removed), same distance levels (full copy and glow inside 24 blocks, the light copy to 48, nothing
 * beyond) and it is hidden while the boss is invisible. One boss draws at most one hair: at most 150 cubes (900 quads) plus the same for the glow, nothing allocated here per frame. Client only.
 */
public class GsHairLayer extends RenderLayer<ArcBoss, PlayerModel<ArcBoss>> {
    private static final double FULL2 = 24.0 * 24.0, FAR2 = 48.0 * 48.0;

    public GsHairLayer(PlayerModelRenderer.Body<ArcBoss> owner) { super(owner); }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, ArcBoss e, float limbSwing, float limbSwingAmount, float partial, float age, float netHeadYaw, float headPitch) {
        if (!(e instanceof GokuBoss g) || e.isInvisible() || !SaiyanLookClientConfig.hair() || !SaiyanLookClientConfig.strandHair()) return;
        double d2 = net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(e.getX(), e.getY(), e.getZ());
        if (d2 > FAR2) return;
        if ((g.formIdx() == 0 || g.formIdx() == 11) && SaiyanLookClientConfig.gokuNpcLook() && com.newuniverse.nusmp.client.playermodel.PlayerAssets.hasLook(GsLooks.GOKU_NPC)) return;     // the NPC look carries its own hair wedges
        int step = Math.max(0, Math.min(GokuLadder.CC_TOTAL - 1, g.formIdx()));
        String hid = GokuLadder.stepAny(step).id();
        if (step == 11) hid = "base";                                                                    // CC Kaio-ken: the Base hair
        else if (step == 12) hid = "super_saiyan_blue_kaioken";                                          // CC x20 and Universe Tree: the Blue hair
        else if (step == 13) hid = "super_saiyan_blue";
        SaiyanHair.Hair h = SaiyanHair.bossHair(hid);
        if (h == null) return;
        boolean full = d2 <= FULL2;
        int lit = h.lit() ? LightTexture.pack(Math.max(LightTexture.block(light), 11), LightTexture.sky(light)) : light;
        int a = Math.min(255, (int) (h.glowK() * 255f + 0.5f));
        com.newuniverse.nusmp.saiyan.HairFlow.Flow flow = full ? StrandHairModel.flowFor(e, step, partial) : null;
        StrandHairModel.draw(pose, buffers, getParentModel().head, age, limbSwingAmount, SaiyanHair.shapeIndex(h.shape()), full, full, 1f, SaiyanHair.loose(h.shape()), lit, h.tint(), (a << 24) | (h.glow() & 0xFFFFFF), flow);
    }
}
