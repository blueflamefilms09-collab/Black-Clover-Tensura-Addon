package com.newuniverse.nusmp.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.client.heroweapon.HeroClientConfig;
import com.newuniverse.nusmp.item.SheathSync;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.Map;

/**
 * The katana on the hip: its sheath on the left side of the body, with the sword's hilt in it while the katana is put away (the main hand holds something else). The server says which katana
 * (item/SheathSync). Meshes: tools/weaponkit/port_katanas.py, in blocks, the sheath's mouth at 0. Two draws per visible player within {@link #RANGE} blocks; nothing with vassalForms.classicKatanas.
 */
public final class KatanaSheathLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    static final double RANGE = 32.0;
    /** The mouth of the sheath in the body's model space (x = the player's left, y down from the neck, -z in front), and where the sheath points: down and back, the cutting edge up. */
    private static final float MOUTH_X = 5.6f / 16, MOUTH_Y = 10.8f / 16, MOUTH_Z = -3f / 16;
    private static final Quaternionf HIP = HellblazeSayaLayer.pose(0.10f, 0.42f, 0.90f, 0f, 1f, 0f);
    private static final Map<String, WeaponRenderer.Mesh> MESHES = new HashMap<>();

    private KatanaSheathLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.AddLayers e) -> {
            for (PlayerSkin.Model skin : e.getSkins())
                if (e.getSkin(skin) instanceof PlayerRenderer r) r.addLayer(new KatanaSheathLayer(r));
        });
        modBus.addListener((ModelEvent.BakingCompleted e) -> MESHES.clear());
    }

    private static WeaponRenderer.Mesh mesh(String katana, String part, String skin) {
        String id = katana + "__" + part;
        if (!MESHES.containsKey(id))
            MESHES.put(id, WeaponRenderer.read(id, "weapon_meshes/sheath/" + id + ".txt", DemonSlayerRenderer.rl("textures/entity/weapon/" + skin + ".png"),
                    DemonSlayerRenderer.rl("textures/entity/weapon/" + skin + "_glow.png")));
        return MESHES.get(id);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, float limbSwing, float limbSwingAmount, float partial, float age, float netHeadYaw, float headPitch) {
        String katana = SheathSync.WORN.get(p.getId());
        if (katana == null || !SheathSync.KATANAS.contains(katana) || p.isInvisible() || p.isSpectator() || HeroClientConfig.classicKatanas()
                || p.distanceToSqr(Minecraft.getInstance().player) > RANGE * RANGE) return;
        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        pose.translate(MOUTH_X, MOUTH_Y, MOUTH_Z);
        pose.mulPose(HIP);
        draw(pose, buffers, light, mesh(katana, "saya", "sheath/" + katana + "__saya"));
        if (!BuiltInRegistries.ITEM.getKey(p.getMainHandItem().getItem()).getPath().equals(katana)) draw(pose, buffers, light, mesh(katana, "hilt", katana));
        pose.popPose();
    }

    private static void draw(PoseStack pose, MultiBufferSource buffers, int light, WeaponRenderer.Mesh m) {
        if (m != null) WeaponRenderer.emit(pose.last(), buffers.getBuffer(RenderType.entityCutout(m.tex)), m.layers[WeaponRenderer.BODY], 0xFFFFFFFF, light, OverlayTexture.NO_OVERLAY);
    }
}
