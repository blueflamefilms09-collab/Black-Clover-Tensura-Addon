package com.newuniverse.nusmp.client.relics.djinn;

import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.relics.Relics;
import com.newuniverse.nusmp.relics.djinn.Djinn;
import com.newuniverse.nusmp.relics.djinn.DjinnComponents;
import com.newuniverse.nusmp.relics.djinn.VesselAccess;
import com.newuniverse.nusmp.client.relics.djinn.gui.DjinnGui;
import com.newuniverse.nusmp.client.relics.djinn.gui.DjinnGuiConfig;
import net.minecraft.ChatFormatting;
import com.newuniverse.nusmp.client.particle.rukh.RukhClientFx;
import com.newuniverse.nusmp.particle.rukh.RukhFx.Alignment;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * The client half of the Djinn system, registered in one call from the client section of the mod constructor ({@code DjinnClient.init(modEventBus)}):
 * the keys, the armour layer on both player skins, the HUD layer, the field-of-view and shake events, the first-person arms, the vessel tooltip and the
 * assembling bursts.
 */
public final class DjinnClient {
    private DjinnClient() {}

    public static void init(IEventBus modBus) {
        registerGuiConfig();
        DjinnWeaponClient.init(modBus);                                                  // 1.34.0: the 24 temporary Djinn weapons drawn in 3D
        com.newuniverse.nusmp.client.relics.djinn.tiny.TinyDjinnClient.init(modBus);     // 1.105.0: the Lesser Summon as a real tiny Djinn (client/relics/djinn/tiny)
        modBus.addListener(DjinnKeys::register);
        modBus.addListener(DjinnClient::addLayers);
        modBus.addListener((RegisterGuiLayersEvent e) -> {
            e.registerAbove(net.neoforged.neoforge.client.gui.VanillaGuiLayers.AIR_LEVEL, ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "djinn_hud_place"), DjinnScreenFx::reserve);
            e.registerAboveAll(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "djinn_hud"), DjinnScreenFx::render);
        });
        modBus.addListener((ModelEvent.BakingCompleted e) -> DjinnMeshes.clear());
        NeoForge.EVENT_BUS.addListener(DjinnKeys::onClientTick);
        NeoForge.EVENT_BUS.addListener(DjinnScreenFx::onFov);
        NeoForge.EVENT_BUS.addListener(DjinnScreenFx::onCameraAngles);
        NeoForge.EVENT_BUS.addListener(DjinnFirstPerson::onRenderArm);
        NeoForge.EVENT_BUS.addListener(DjinnActClient::onLevel);
        NeoForge.EVENT_BUS.addListener(DjinnGrand::onLevel);
        NeoForge.EVENT_BUS.addListener(DjinnFirstPerson::onRenderHand);
        NeoForge.EVENT_BUS.addListener(DjinnClient::onTooltip);
        NeoForge.EVENT_BUS.addListener(DjinnActClient::underArmour);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> { DjinnClientState.clear(); DjinnAmbient.clear(); DjinnGui.clear(); });
    }

    /** The client options of the active Djinn panel (style NEW or CLASSIC, anchor): anime_multiverse/djinn-gui-client.toml. */
    private static void registerGuiConfig() {
        try {
            ModContainer container = ModLoadingContext.get().getActiveContainer();
            if (container != null) container.registerConfig(ModConfig.Type.CLIENT, DjinnGuiConfig.SPEC, "anime_multiverse/djinn-gui-client.toml");
        } catch (RuntimeException | LinkageError e) {
            // the options are a convenience: the panel falls back to its defaults (style NEW, bottom centre)
        }
    }

    private static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            EntityRenderer<? extends Player> renderer = event.getSkin(skin);
            if (renderer instanceof PlayerRenderer r) r.addLayer(new DjinnArmorLayer(r));
        }
    }

    /** A vessel says what sleeps in it; a relic that could be one says so. At most two short lines (the core's tooltip handles the rest). */
    public static void onTooltip(ItemTooltipEvent e) {
        ItemStack s = e.getItemStack();
        if (s.isEmpty() || Relics.defOf(s) == null) return;
        String id = s.get(DjinnComponents.BOUND.get());
        Djinn d = id == null ? null : Djinn.byName(id);
        if (d != null) {
            e.getToolTip().add(Component.literal("Metal Vessel: " + d.fullName()).withColor(d.color()));
            e.getToolTip().add(Component.literal(d.affinity().label + " Djinn. Wear or hold it, then press the Djinn key.").withStyle(ChatFormatting.GRAY));
        } else if (VesselAccess.isVessel(s)) {
            e.getToolTip().add(Component.literal("Can hold a Djinn (Metal Vessel)").withStyle(ChatFormatting.DARK_PURPLE));
        }
    }

    /** The assembling and shattering burst: a ring of the Djinn's light round the player (client particles, a few dozen once). */
    static void burst(int entityId, Djinn d, boolean up) { burst(entityId, d, up, false); }

    /** The same ring for a Dark Djinn is black rukh: black-violet dust and ink instead of the Djinn's light. */
    static void burst(int entityId, Djinn d, boolean up, boolean dark) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !dark && DjinnAct.of(d) != null && DjinnLook.remade(DjinnMeshes.setOf(d, false))) return;      // its own act is the burst
        if (up && !dark && com.newuniverse.nusmp.relics.djinn.DjinnLook.movesItself(d, false) && DjinnMeshes.setOf(d, false) == DjinnLook.BLENDER) return;      // so is its own move
        Entity en = mc.level.getEntity(entityId);
        if (en == null) return;
        Alignment al = Alignment.of(dark);
        var rnd = mc.level.getRandom();
        // The Magi Rukh gathering: when the Djinn is put on (up) a flock converges on the player; light for a light Djinn, dark for the dark state.
        if (up && en instanceof LivingEntity living) RukhClientFx.gather(mc.level, living, al, 12);
        for (int i = 0; i < 24; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, r = up ? 2.2 : 0.4, y = rnd.nextDouble() * en.getBbHeight();
            double vx = Math.cos(a) * (up ? -0.12 : 0.18), vz = Math.sin(a) * (up ? -0.12 : 0.18);
            RukhClientFx.spray(mc.level, al, en.getX() + Math.cos(a) * r, en.getY() + y, en.getZ() + Math.sin(a) * r, 1, vx, 0.02 + rnd.nextDouble() * 0.05, vz, 1.0);
        }
    }
}
