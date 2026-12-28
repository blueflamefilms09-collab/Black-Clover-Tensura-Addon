package com.newuniverse.nusmp.client.blackcat;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.saiyan.SaiyanTail;
import com.newuniverse.nusmp.saiyan.SaiyanTree;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.io.Reader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why: draws a young Saiyan's monkey tail the Black Cat's way (a cube chain from {@code saiyan_tail/STEP.geo.json}, made by tools/saiyan/gen_tail_parts.py, swayed by {@link CatSway}). Cost: at most
 * 16 cubes (under 100 quads) per Saiyan with a tail, nothing past 64 blocks, nothing for anyone else; each model is baked once.
 */
@EventBusSubscriber(modid = NUSMP.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SaiyanTailClient {
    private SaiyanTailClient() {}

    private static final Map<UUID, Integer> TAILS = new HashMap<>();
    private static final Map<UUID, CatSway> SWAYS = new HashMap<>();
    private static final Map<Integer, BlackCatClient.Parts> CACHE = new HashMap<>();
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "textures/entity/saiyan_tails.png");

    @SubscribeEvent
    static void setup(FMLClientSetupEvent e) {
        SaiyanTail.clientSink = m -> {
            if (m.tail() == 0) { TAILS.remove(m.player()); SWAYS.remove(m.player()); } else TAILS.put(m.player(), m.tail());
        };
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post t) -> tick());
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut out) -> { TAILS.clear(); SWAYS.clear(); });
    }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.AddLayers e) {
        CACHE.clear();
        for (var skin : e.getSkins()) if (e.getSkin(skin) instanceof PlayerRenderer r) r.addLayer(new Layer(r));
    }

    private static BlackCatClient.Parts parts(int tail) {
        return CACHE.computeIfAbsent(tail, t -> {
            ResourceLocation at = ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "saiyan_tail/" + SaiyanTree.ALL.get(t - 1).id() + ".geo.json");
            try (Reader r = Minecraft.getInstance().getResourceManager().getResourceOrThrow(at).openAsReader()) {
                return BlackCatClient.bake(0, JsonParser.parseReader(r).getAsJsonObject());
            } catch (Exception ex) {
                com.mojang.logging.LogUtils.getLogger().warn("Saiyan tail {} not loaded ({})", at, ex.toString());
                return new BlackCatClient.Parts(null, null, List.of(), List.of(), List.of());
            }
        });
    }

    /** The tree step whose tail this client draws on the player ("" = none); the multiplayer test asks. */
    public static String shown(UUID player) {
        Integer tail = TAILS.get(player);
        return tail == null ? "" : SaiyanTree.ALL.get(tail - 1).id();
    }

    private static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused() || TAILS.isEmpty()) return;
        var eye = mc.gameRenderer.getMainCamera().getPosition();
        for (UUID id : TAILS.keySet()) {
            var p = mc.level.getPlayerByUUID(id);
            if (p == null || eye.distanceToSqr(p.position()) > 64 * 64) { SWAYS.remove(id); continue; }
            SWAYS.computeIfAbsent(id, k -> new CatSway(p.yBodyRot)).tick(p.yBodyRot, (float) (p.getY() - p.yo), Math.min(1, p.walkAnimation.speed()), p.isPassenger(), p.isVisuallySwimming() || p.isFallFlying());
        }
    }

    private static final class Layer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
        Layer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, float swing, float swingAmount, float partial, float age, float yaw, float pitch) {
            Integer tail = TAILS.get(p.getUUID());
            if (tail == null || p.isInvisible() || Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(p.position()) > 64 * 64) return;
            BlackCatClient.Parts parts = parts(tail);
            if (parts.body() == null) return;
            BlackCatClient.Layer.swing(parts, SWAYS.get(p.getUUID()), swing, swingAmount, partial, age);
            BlackCatClient.Layer.draw(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), getParentModel().body, parts.body(), light, LivingEntityRenderer.getOverlayCoords(p, 0));
        }
    }
}
