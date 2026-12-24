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
    private static int entity = -1;

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(RETURN));
        AvatarPathNet.clientFocus = id -> entity = id;
        AvatarPathNet.clientLook = look -> AvatarCloneRenderer.LOOKS.put(look.entity(), look);
        modBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, (net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers e) ->
                e.registerEntityRenderer(io.github.manasmods.tensura.registry.entity.HumanEntityTypes.CLONE.get(), AvatarCloneRenderer::new));
        AvatarPathNet.clientWeb = (state, open) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.screen instanceof AvatarCreatorScreen maker) maker.update(state);
            else if (open && state.getBoolean("creator")) mc.setScreen(new AvatarCreatorScreen(state, 0));
            else if (mc.screen instanceof MindWebScreen web) web.update(state);
            else if (open) mc.setScreen(new MindWebScreen(state));
        };
        NeoForge.EVENT_BUS.addListener(AvatarPathClient::tick);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> {
            entity = -1;
            AvatarCloneRenderer.LOOKS.clear();
        });
    }

    private static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean back = false;
        while (RETURN.consumeClick()) back = true;
        if (mc.player == null || mc.level == null || mc.getConnection() == null) return;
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
