package com.newuniverse.nusmp.client.shishou;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.client.aura.AuraRender;
import com.newuniverse.nusmp.client.geo.GeoDraw;
import com.newuniverse.nusmp.client.playermodel.ExtraModels;
import com.newuniverse.nusmp.client.playermodel.PlayerAssets;
import com.newuniverse.nusmp.client.playermodel.PlayerLook;
import com.newuniverse.nusmp.client.prop.PropDraw;
import com.newuniverse.nusmp.shishou.ShishouComponents;
import com.newuniverse.nusmp.shishou.ShishouConfig;
import com.newuniverse.nusmp.shishou.ShishouForms;
import com.newuniverse.nusmp.shishou.ShishouItem;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Why (owner, 2026-12-19): the Armour form of Form Transformation is a real armour set built the way the owner's guide says (npc_skin_guide/02_ARMOUR.md, Hinata's style: double shells, big shoulders, hanging plates,
 * the face left free, a circlet with cat ears, the sword's beast head on the chest, silver-grey plate with blue cracks as in the anime). It is the mod's own player-model "extras" geo ({@code geo/entity/pmx_shishou_armour.geo.json},
 * bones x_head, x_body, x_arm_r ...; built by tools/shishou/gen_shishou_armour.py with the guide's kit) drawn on the vanilla parts of the player with the same {@link GeoDraw} the NPC looks use, plus an additive cyan glow of its cracks
 * and gem. Drawn while the wielder holds Shishou in the Armour form (the form is on the held stack, so every client that sees it sees the armour). Cost per wearer in view: about 26 boxes (about 600 quads) and the glow pass; nothing
 * for anyone not in the form. Not seen in a running game by its author: the client screenshot run (tag [clientshot]) shows it.
 */
public final class ShishouArmourLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final String MODEL = "pmx_shishou_armour";

    public ShishouArmourLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, net.minecraft.client.model.geom.EntityModelSet models) { super(parent); }

    private static boolean worn(AbstractClientPlayer p) {
        if (!ShishouConfig.realForms()) return false;
        for (ItemStack s : new ItemStack[]{p.getMainHandItem(), p.getOffhandItem()}) if (s.getItem() instanceof ShishouItem && ShishouComponents.form(s) == ShishouForms.ARMOUR) return true;
        return false;
    }

    private ModelPart part(PlayerLook.Anchor a) {
        PlayerModel<AbstractClientPlayer> m = getParentModel();
        return switch (a) { case HEAD -> m.head; case BODY -> m.body; case ARM_R -> m.rightArm; case ARM_L -> m.leftArm; case LEG_R -> m.rightLeg; case LEG_L -> m.leftLeg; };
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, float swing, float amount, float partial, float age, float headYaw, float headPitch) {
        if (p.isInvisible() || p.isSpectator() || !worn(p)) return;
        ExtraModels.Ready r = ExtraModels.of(MODEL);
        if (r.empty()) return;
        ResourceLocation tex = PlayerAssets.extraTexture(MODEL, false), glowTex = PlayerAssets.extraTexture(MODEL, true);
        boolean glow = PlayerAssets.exists(glowTex);
        var body = buffers.getBuffer(AuraRender.cutout(tex));
        for (var e : r.views.entrySet()) {
            ModelPart part = part(e.getKey());
            pose.pushPose();
            part.translateAndRotate(pose);
            pose.translate(-part.x / 16f, -part.y / 16f, -part.z / 16f);
            GeoDraw.draw(pose, body, e.getValue(), null, 0f, GeoDraw.Space.PLAYER, light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            if (glow) GeoDraw.draw(pose, buffers.getBuffer(AuraRender.additive(glowTex)), e.getValue(), null, 0f, GeoDraw.Space.PLAYER, PropDraw.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            pose.popPose();
        }
    }
}
