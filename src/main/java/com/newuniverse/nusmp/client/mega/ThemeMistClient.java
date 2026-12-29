package com.newuniverse.nusmp.client.mega;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

/** 7.80.0: the coloured mist of a dungeon theme: the far end of a hall fades into the theme's colour. Two numbers changed per frame, nothing drawn. */
public final class ThemeMistClient {
    private ThemeMistClient() {}

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ON;
    private static final float NEAR = 10, FAR = 84;
    private static int colour = -1;
    private static float strength, r, g, b;
    private static ResourceKey<Level> where;

    static {
        ModConfigSpec.Builder c = new ModConfigSpec.Builder();
        ON = c.comment("The coloured mist of a dungeon theme (green in a spider warren, blue in a frost hall). false = the air stays clear, as before 7.80.0.").define("dungeonThemeMist", true);
        SPEC = c.build();
    }

    public static void init(IEventBus game) {
        game.addListener(ThemeMistClient::onColour);
        game.addListener(ThemeMistClient::onFog);
        game.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> { colour = -1; strength = 0; });
    }

    public static void receive(int to) {
        colour = to;
        where = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.dimension();
    }

    private static void onColour(ViewportEvent.ComputeFogColor e) {
        Level level = Minecraft.getInstance().level;
        boolean on = colour >= 0 && level != null && level.dimension() == where && ON.get();
        strength = Mth.clamp(strength + (on ? .02f : -.04f), 0, 1);
        if (strength <= 0) return;
        if (on) {
            float k = strength < .05f ? 1 : .04f;
            r = Mth.lerp(k, r, (colour >> 16 & 255) / 255f);
            g = Mth.lerp(k, g, (colour >> 8 & 255) / 255f);
            b = Mth.lerp(k, b, (colour & 255) / 255f);
        }
        if (e.getCamera().getFluidInCamera() != FogType.NONE) return;
        e.setRed(Mth.lerp(strength, e.getRed(), r));
        e.setGreen(Mth.lerp(strength, e.getGreen(), g));
        e.setBlue(Mth.lerp(strength, e.getBlue(), b));
    }

    private static void onFog(ViewportEvent.RenderFog e) {
        if (strength <= 0 || e.getType() != FogType.NONE || e.getMode() != FogRenderer.FogMode.FOG_TERRAIN || e.getFarPlaneDistance() <= FAR) return;      // blindness and darkness are nearer: leave them
        e.setNearPlaneDistance(Mth.lerp(strength, e.getNearPlaneDistance(), NEAR));
        e.setFarPlaneDistance(Mth.lerp(strength, e.getFarPlaneDistance(), FAR));
        e.setCanceled(true);                                                              // NeoForge applies the event's values only when it is cancelled
    }
}
