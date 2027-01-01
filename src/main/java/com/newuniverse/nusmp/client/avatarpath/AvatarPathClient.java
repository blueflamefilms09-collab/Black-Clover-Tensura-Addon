package com.newuniverse.nusmp.client.avatarpath;

import com.mojang.blaze3d.platform.InputConstants;
import com.newuniverse.nusmp.skill.avatarpath.AvatarPathNet;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** The client half of Focus: sends the keys and look while the server says we steer an avatar, and the Return key. It only asks; the server decides. */
public final class AvatarPathClient {
    private AvatarPathClient() {}

    private static final KeyMapping RETURN = new KeyMapping("key.anime_multiverse.avatar_return", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_COMMA, "key.categories.anime_multiverse.avatars");
    /** Two keys, two screens: shape a new avatar, or look after those you have. */
    private static final KeyMapping MAKE = new KeyMapping("key.anime_multiverse.avatar_make", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_MINUS, "key.categories.anime_multiverse.avatars");
    private static final KeyMapping MENU = new KeyMapping("key.anime_multiverse.avatar_menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_EQUAL, "key.categories.anime_multiverse.avatars");
    private static int entity = -1;

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent e) -> {
            e.register(RETURN);
            e.register(MAKE);
            e.register(MENU);
        });
        AvatarStage.init();
        AvatarPathNet.clientFocus = id -> entity = id;
        AvatarPathNet.clientLook = look -> {
            if (!look.race().isEmpty()) AvatarCloneRenderer.LOOKS.put(look.entity(), look);
            else {
                AvatarCloneRenderer.LOOKS.remove(look.entity());
                AvatarPuppet.forget(look.entity());
            }
        };
        modBus.addListener((net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers e) -> {
            for (var skin : e.getSkins()) if (e.getSkin(skin) instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer r) r.addLayer(new AvatarCloneRenderer.PuppetPieces(r));
        });
        NeoForge.EVENT_BUS.addListener(AvatarPathClient::drawInside);
        NeoForge.EVENT_BUS.addListener(AvatarPathClient::drawArm);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderNameTagEvent e) -> {
            if (e.getEntity() instanceof AvatarPuppet) e.setCanRender(net.neoforged.neoforge.common.util.TriState.FALSE);      // whoever draws the puppet writes the name
        });
        modBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, (net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers e) ->
                e.registerEntityRenderer(io.github.manasmods.tensura.registry.entity.HumanEntityTypes.CLONE.get(), AvatarCloneRenderer::new));
        AvatarPathNet.clientWeb = (state, open) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.screen instanceof AvatarCreatorScreen maker) maker.update(state);
            else if (open && state.getBoolean("creator")) mc.setScreen(new AvatarCreatorScreen(state, 0, false));
            else if (mc.screen instanceof MindWebScreen web) web.update(state);
            else if (open) mc.setScreen(new MindWebScreen(state));
        };
        NeoForge.EVENT_BUS.addListener(AvatarPathClient::tick);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> {
            entity = -1;
            AvatarCloneRenderer.LOOKS.clear();
            AvatarWardrobe.trim(0);
            AvatarStage.clear();
            AvatarPuppet.forget(true);
        });
    }

    /** A player inside an avatar is drawn as that avatar. */
    private static void drawInside(net.neoforged.neoforge.client.event.RenderPlayerEvent.Pre e) {
        if (e.getEntity() instanceof AvatarPuppet || AvatarStage.before) return;
        AvatarPathNet.Look look = AvatarCloneRenderer.LOOKS.get(e.getEntity().getId());
        if (look == null || !AvatarPuppet.usable()) return;
        if (AvatarPuppet.of(e.getEntity(), look).draw(e.getEntity().getScale(), 0, e.getPartialTick(), e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight())) e.setCanceled(true);
    }

    /** The bare arm in first person. */
    private static void drawArm(net.neoforged.neoforge.client.event.RenderArmEvent e) {
        if (e.getPlayer() instanceof AvatarPuppet) return;
        AvatarPathNet.Look look = AvatarCloneRenderer.LOOKS.get(e.getPlayer().getId());
        if (look == null || !AvatarPuppet.usable()) return;
        AvatarPuppet p = AvatarPuppet.of(e.getPlayer(), look);
        if (!((Object) p.renderer() instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer r)) return;
        if (e.getArm() == net.minecraft.world.entity.HumanoidArm.RIGHT) r.renderRightHand(e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight(), p);
        else r.renderLeftHand(e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight(), p);
        e.setCanceled(true);
    }

    private static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean back = false, make = false, menu = false;
        while (MAKE.consumeClick()) make = true;
        while (MENU.consumeClick()) menu = true;
        while (RETURN.consumeClick()) back = true;
        if (mc.player == null || mc.level == null || mc.getConnection() == null) return;
        if (mc.level.getGameTime() % 100 == 0) { AvatarPuppet.forget(false); AvatarWardrobe.trim(256); AvatarStage.trim(mc.level.getGameTime()); }
        if (make) PacketDistributor.sendToServer(new AvatarPathNet.Act("workshop", 0, ""));
        else if (menu) PacketDistributor.sendToServer(new AvatarPathNet.Act("open", 0, ""));
        if (back) PacketDistributor.sendToServer(new AvatarPathNet.Return());     // out of a watched or a possessed body
        if (entity < 0) return;
        float yaw = mc.player.getYRot(), pitch = mc.player.getXRot();
        if (mc.level.getEntity(entity) instanceof LivingEntity body) {       // looks smooth here; the server has the last word
            body.setYHeadRot(yaw);
            body.setYRot(yaw);
            body.setXRot(pitch);
        }
        Options o = mc.options;
        int keys = 0;
        if (mc.screen == null) {
            if (o.keyUp.isDown()) keys |= AvatarPathNet.FORWARD;
            if (o.keyDown.isDown()) keys |= AvatarPathNet.BACK;
            if (o.keyLeft.isDown()) keys |= AvatarPathNet.LEFT;
            if (o.keyRight.isDown()) keys |= AvatarPathNet.RIGHT;
            if (o.keyJump.isDown()) keys |= AvatarPathNet.JUMP;
            if (o.keySprint.isDown()) keys |= AvatarPathNet.SPRINT;
            if (o.keyAttack.isDown()) keys |= AvatarPathNet.ATTACK;
        }
        PacketDistributor.sendToServer(new AvatarPathNet.Input(yaw, pitch, keys));
    }
}
