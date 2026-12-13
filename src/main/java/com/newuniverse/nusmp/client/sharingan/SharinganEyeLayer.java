package com.newuniverse.nusmp.client.sharingan;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.perf.PerfProbe;
import com.newuniverse.nusmp.skill.SharinganNet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

/**
 * Why (5.69.0): the Sharingan eyes on the face. Two small emissive quads (one per eye, 2 x 2 face pixels, a hair in front of the head) in the texture of the state the server sent ({@link SharinganNet}):
 * 1 to 3 tomoe, the Mangekyo patterns (the Kamui pinwheel on the right eye, its mirror pattern on the left, the combined star when both are awake). Drawn at full brightness so they glow in the dark.
 * Cost: nothing for a player with no entry; for one with eyes, 2 quads per frame. Players further than 32 blocks, invisible and spectating players are skipped; the table is capped at 256 and cleared on logout.
 * Textures: tools/gen_sharingan_eyes.py (hand-coded with Pillow, not painted in an art app). Not seen in a running game by its author.
 */
public final class SharinganEyeLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final PerfProbe.Section SECTION = PerfProbe.section("c.sharingan.eyes");
    private static final double FAR2 = 32.0 * 32.0;
    private static final Map<Integer, Integer> STATE = new HashMap<>();
    private static final ResourceLocation[] TOMOE = {tex("eye_1"), tex("eye_2"), tex("eye_3")};
    private static final ResourceLocation MK_RIGHT = tex("eye_mk_right"), MK_LEFT = tex("eye_mk_left"), MK_BOTH = tex("eye_mk_both");

    /** Bit 16 of the state: Susano'o is up (read by {@link SusanooLayer}). */
    static boolean susanoo(int entity) { Integer s = STATE.get(entity); return s != null && (s & 16) != 0; }

    private static ResourceLocation tex(String n) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/sharingan/" + n + ".png"); }

    private SharinganEyeLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.AddLayers e) -> {
            for (var skin : e.getSkins()) if (e.getSkin(skin) instanceof PlayerRenderer r) r.addLayer(new SharinganEyeLayer(r));
        });
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> STATE.clear());
        SharinganNet.client = p -> { if (p.state() == 0) STATE.remove(p.entity()); else if (STATE.size() < 256 || STATE.containsKey(p.entity())) STATE.put(p.entity(), p.state()); };
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, float limbSwing, float limbSwingAmount, float partial, float age, float netHeadYaw, float headPitch) {
        Integer st = STATE.get(p.getId());
        if (st == null || (st & 15) == 0 || p.isInvisible() || p.isSpectator()) return;
        Minecraft mc = Minecraft.getInstance();
        if (p != mc.player && mc.getEntityRenderDispatcher().distanceToSqr(p) > FAR2) return;
        long t0 = PerfProbe.begin();
        try {
            int s = st & 15;
            ResourceLocation right = s <= 3 ? TOMOE[Math.max(0, s - 1)] : s == 4 ? MK_RIGHT : s == 5 ? TOMOE[2] : MK_BOTH;
            ResourceLocation left = s <= 3 ? right : s == 4 ? TOMOE[2] : s == 5 ? MK_LEFT : MK_BOTH;
            pose.pushPose();
            getParentModel().head.translateAndRotate(pose);
            pose.scale(1f / 16f, 1f / 16f, 1f / 16f);
            Matrix4f m = pose.last().pose();
            quad(buffers, m, right, -3.1f);          // the player's right eye is on the viewer's left of the face
            quad(buffers, m, left, 1.1f);
            pose.popPose();
        } finally {
            PerfProbe.end(SECTION, t0);
        }
    }

    private static void quad(MultiBufferSource buffers, Matrix4f m, ResourceLocation tex, float x0) {
        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(tex));
        float x1 = x0 + 2f, y0 = -4.4f, y1 = -2.4f, z = -4.03f;
        int full = LightTexture.FULL_BRIGHT, no = OverlayTexture.NO_OVERLAY;
        vc.addVertex(m, x0, y1, z).setColor(255, 255, 255, 255).setUv(0f, 1f).setOverlay(no).setLight(full).setNormal(0f, 0f, -1f);
        vc.addVertex(m, x1, y1, z).setColor(255, 255, 255, 255).setUv(1f, 1f).setOverlay(no).setLight(full).setNormal(0f, 0f, -1f);
        vc.addVertex(m, x1, y0, z).setColor(255, 255, 255, 255).setUv(1f, 0f).setOverlay(no).setLight(full).setNormal(0f, 0f, -1f);
        vc.addVertex(m, x0, y0, z).setColor(255, 255, 255, 255).setUv(0f, 0f).setOverlay(no).setLight(full).setNormal(0f, 0f, -1f);
    }
}
