package com.newuniverse.nusmp.client.shishou.system;

import com.newuniverse.nusmp.core.magic.profile.SafeCast;
import com.newuniverse.nusmp.shishou.system.SystemCastRules;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Why (research file, the S2 ep 5 clip: Heavensight turns the screen "grey, sketch-like (monochrome) with white aura trails"; Quick Zone: "desaturate to #9FB3C8, everything outside moves slowly"): the two screen looks
 * of the wielder. They start when the cast's own effect packet arrives within 3 blocks of the local player (so only the caster sees them), last 10 s (Heavenly Eye) or 4 s (Quick Zone), fade in and out, and are drawn
 * as a few translucent fills (a grey wash, dark vignette bands and thin white sketch lines for the eye): about 14 fills a frame while active, nothing otherwise, no shader. A true per-pixel desaturation is not
 * done (that needs a post shader); the wash is an approximation and is said so in the hand-over.
 */
public final class SystemSightOverlay {
    private SystemSightOverlay() {}

    private static int kind;                       // 0 none, 1 Heavenly Eye, 2 Quick Zone
    private static long until, since;

    public static void onFx(int cast, double x, double y, double z) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.distanceToSqr(x, y - 1.0, z) > 9.0) return;
        long now = System.currentTimeMillis();
        if (cast == SystemCastRules.Cast.HEAVENLY_EYE.ordinal()) { kind = 1; since = now; until = now + 10_000L; }
        else if (cast == SystemCastRules.Cast.QUICK_ZONE.ordinal()) { kind = 2; since = now; until = now + 4_000L; }
    }

    public static void render(GuiGraphics g, DeltaTracker delta) { SafeCast.client("shishou.system_sight", () -> draw(g)); }

    private static int argb(int rgb, float a) { return (Math.max(0, Math.min(255, (int) (a * 255))) << 24) | (rgb & 0xFFFFFF); }

    private static void draw(GuiGraphics g) {
        if (kind == 0) return;
        long now = System.currentTimeMillis();
        if (now >= until) { kind = 0; return; }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui && false) return;
        float in = Math.min(1f, (now - since) / 400f), out = Math.min(1f, (until - now) / 600f), k = Math.min(in, out);
        int w = g.guiWidth(), h = g.guiHeight();
        if (kind == 1) {                                                                                   // Heavensight: a grey sketch look, dark edges, white trails
            g.fill(0, 0, w, h, argb(0x8A9096, 0.34f * k));
            g.fillGradient(0, 0, w, h / 4, argb(0x000000, 0.45f * k), argb(0x000000, 0f));
            g.fillGradient(0, h - h / 4, w, h, argb(0x000000, 0f), argb(0x000000, 0.45f * k));
            for (int i = 0; i < 6; i++) {                                                                 // white aura trails drifting across the picture
                float t = ((now / 900f) + i * 0.37f) % 1f;
                int x = (int) (t * (w + 80)) - 40, y = (int) (h * (0.15f + 0.12f * i));
                g.fill(x, y, x + 60, y + 1, argb(0xFFFFFF, 0.55f * k));
            }
        } else {                                                                                           // Quick Zone: the world drains to #9FB3C8 and holds still
            g.fill(0, 0, w, h, argb(0x9FB3C8, 0.30f * k));
            g.fillGradient(0, 0, w, h, argb(0x000000, 0.0f), argb(0x1A2A44, 0.22f * k));
        }
    }
}
