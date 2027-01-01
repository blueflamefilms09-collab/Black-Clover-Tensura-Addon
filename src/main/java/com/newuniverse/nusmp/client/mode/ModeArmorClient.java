package com.newuniverse.nusmp.client.mode;

import com.newuniverse.nusmp.blackclover.ModeArmor;
import com.newuniverse.nusmp.vfx.client.flow.SpiritForms;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.HashMap;
import java.util.Map;

/**
 * Client side of the transformation armour overlays (0.38): which player wears which mode until when (from
 * {@link ModeArmor.ModePayload}), and the {@link ModeArmorLayer} added to both player skins.
 */
public final class ModeArmorClient {
    /** entity id -> {mode ordinal, start game time, end game time, which of the five spirit forms (0 = none)}. */
    private static final Map<Integer, long[]> WORN = new HashMap<>();

    private ModeArmorClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(ModeArmorClient::addLayers);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> { WORN.clear(); AIR.clear(); });
        SpiritFormHands.init();                                                          // Yuno's spirit forms: the armoured arm before your own eyes
        ModeArmorValkyrieEvents.init();                                                  // the Valkyrie armour v2: first person arm pieces, the Mermaid look's hidden legs
        AstaHandLayer.init();                                                            // the black and red hand of Anti-Magic
    }

    private static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            EntityRenderer<? extends Player> renderer = event.getSkin(skin);
            if (renderer instanceof PlayerRenderer r) {
                r.addLayer(new ModeArmorLayer(r));
                r.addLayer(new AstaHandLayer(r));
            }
        }
    }

    /** entity id -> {how much the wearer flies 0..1, when that was looked at}; an entry lives as long as the one in WORN. */
    private static final Map<Integer, float[]> AIR = new HashMap<>();

    public static void receive(int entityId, int told, int ticks) {
        int mode = told & (1 << ModeArmor.FORM_BITS) - 1, form = Math.min(5, told >>> ModeArmor.FORM_BITS);
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        if (mode <= 0 || mode >= ModeArmor.Mode.values().length || ticks <= 0) { WORN.remove(entityId); AIR.remove(entityId); return; }
        long now = mc.level.getGameTime();
        long[] old = WORN.get(entityId);
        long start = old != null && old[0] == mode && old[3] == form && now < old[2] ? old[1] : now;      // a refresh keeps its start (no re-grow)
        WORN.put(entityId, new long[]{mode, start, now + ticks, form});
    }

    /** The mode player {@code entityId} wears now, or NONE. */
    static ModeArmor.Mode mode(int entityId, long now) {
        long[] w = WORN.get(entityId);
        if (w == null) return ModeArmor.Mode.NONE;
        if (now >= w[2]) { WORN.remove(entityId); AIR.remove(entityId); return ModeArmor.Mode.NONE; }
        return ModeArmorWindV2.shown(ModeArmor.Mode.values()[(int) w[0]]);
    }

    /** Which of Yuno's five spirit forms player {@code entityId} wears in the new look (0 Zephyr .. 4 Saint), or -1: none, or {@code newLooks.yuno_forms} is off. */
    public static int form(int entityId, long now) {
        long[] w = WORN.get(entityId);
        return w == null || w[3] == 0 || now >= w[2] || !SpiritForms.on() ? -1 : (int) w[3] - 1;
    }

    /** How much the wearer is flying, 0..1, a third of a second from one to the other. Your own flight is known; of others only that they are off the ground and neither climb nor swim. */
    static float air(Player p, float now) {
        boolean up = p.isFallFlying() || p.getAbilities().flying || !p.isLocalPlayer() && !p.onGround() && !p.isInWater() && !p.onClimbable() && !p.isPassenger();
        float[] a = AIR.computeIfAbsent(p.getId(), k -> new float[]{0, now});
        float step = Math.min(20, Math.max(0, now - a[1])) / 7f; a[1] = now;
        return a[0] = up ? Math.min(1, a[0] + step) : Math.max(0, a[0] - step);
    }

    /** Ticks since the mode went on (for the materialise-in growth). */
    static float age(int entityId, float now) {
        long[] w = WORN.get(entityId);
        return w == null ? 0f : now - w[1];
    }

    /** Ticks until the mode ends (for the fade-out). */
    static float left(int entityId, float now) {
        long[] w = WORN.get(entityId);
        return w == null ? 0f : w[2] - now;
    }
}
