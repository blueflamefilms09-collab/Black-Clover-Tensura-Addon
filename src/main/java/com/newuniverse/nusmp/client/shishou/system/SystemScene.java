package com.newuniverse.nusmp.client.shishou.system;

import com.mojang.blaze3d.systems.RenderSystem;
import com.newuniverse.nusmp.core.magic.profile.SafeCast;
import com.newuniverse.nusmp.shishou.system.SystemNet;
import com.newuniverse.nusmp.shishou.system.SystemRules;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Why: the System Lady's scene, drawn only for the wielder (the server sends one small packet per beat; the world never pauses). Custom style inspired by the anime: letterbox, a blue-glass tint, her typed lines in
 * 《 》 brackets, the forecast counters, the skill cards that fly together, a faceless white angel with wings and a halo inside a green barrier with three wolf sigils (the Sanctuary), the farewell with "recoverability 2%",
 * and the dissolve into sparkles while the sky goes from twilight to day. Pure drawing from a few statics: no allocation per frame beyond text, no world access.
 */
public final class SystemScene {
    private SystemScene() {}

    private static final ResourceLocation ANGEL = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/system/angel.png");
    private static final ResourceLocation RING = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/system/rune_ring.png");
    private static final ResourceLocation WOLF = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/system/wolf.png");
    private static final long SCENE_MS = 90_000L;

    private static int beat, a, b;
    private static long beatAt, sceneAt;

    static void onBeat(SystemNet.Cutscene c) {
        beat = c.beat();
        a = c.a();
        b = c.b();
        beatAt = System.currentTimeMillis();
        if (beat == 1) sceneAt = beatAt;
        if (beat >= 10) sceneAt = beatAt - SCENE_MS + 4000L;                         // the end card lingers four seconds
    }

    public static void render(GuiGraphics g, DeltaTracker delta) { SafeCast.client("shishou.system_scene", () -> draw(g)); }

    private static int argb(int rgb, float al) { return (Math.max(0, Math.min(255, (int) (al * 255))) << 24) | (rgb & 0xFFFFFF); }

    private static float ease(float x) { x = Math.max(0f, Math.min(1f, x)); return x * x * (3f - 2f * x); }

    private static void draw(GuiGraphics g) {
        if (beat == 0) return;
        long now = System.currentTimeMillis();
        if (now - sceneAt > SCENE_MS || now - beatAt > 45_000L) { beat = 0; return; }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        Font font = mc.font;
        int w = g.guiWidth(), h = g.guiHeight();
        float bt = (now - beatAt) / 1000f;                                            // seconds in this beat
        float st = (now - sceneAt) / 1000f;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        boolean farewell = beat >= SystemRulesBeat.FAREWELL;
        // sky: twilight to day during the dissolve
        if (beat == SystemRulesBeat.DISSOLVE || beat == SystemRulesBeat.END) {
            float k = beat == SystemRulesBeat.END ? 1f : ease(bt / 6f);
            g.fillGradient(0, 0, w, h, argb(lerp(0x2A2A5A, 0x9FD8FF, k), 0.55f * (1f - 0.4f * k)), argb(lerp(0x7A4A7A, 0xFFF2C8, k), 0.45f));
        } else if (beat <= SystemRulesBeat.ANGEL) {
            g.fillGradient(0, 0, w, h, argb(0x0A1430, 0.45f), argb(0x0A1430, 0.2f));
        }
        // letterbox
        float bars = beat == SystemRulesBeat.FIGHT ? 1f - ease(bt / 1.2f) : beat >= SystemRulesBeat.END ? 1f - ease(bt / 1.5f) : ease(st / 0.8f);
        int bh = (int) (h * 0.11f * bars);
        g.fill(0, 0, w, bh, 0xFF000000);
        g.fill(0, h - bh, w, h, 0xFF000000);
        int cx = w / 2, cy = h / 2;
        switch (beat) {
            case 1 -> {                                                                // glow: a white-gold flash that settles
                float f = 1f - ease(bt / 1.4f);
                g.fill(0, 0, w, h, argb(0xFFF4C2, 0.7f * f));
                line(g, font, cx, h - bh - 40, "《Potential Release detected.》", bt, 0f);
            }
            case 2 -> line(g, font, cx, h - bh - 40, "《Situation critical. Requesting priority access.》", bt, 0f);
            case 3 -> {
                line(g, font, cx, h - bh - 40, "《Forecast.》", bt, 0f);
                int shown = (int) (a * ease(bt / 1.6f)), pct = (int) (b * ease(bt / 1.6f));
                g.drawCenteredString(font, "Time until the sword breaks:  " + shown + " s", cx, cy - 14, 0xFFFFE0A0);
                g.drawCenteredString(font, "Chance the wielder dies:  " + pct + " %", cx, cy + 2, 0xFFFF8F8F);
            }
            case 4 -> {
                line(g, font, cx, h - bh - 40, "《Transfer ability-use authority?》", bt, 0f);
                g.drawCenteredString(font, bt > 2.0f ? "[ Accepted ]" : "[ Yes ]   [ No ]", cx, cy, bt > 2.0f ? 0xFF9FF0C8 : 0xFFFFFFFF);
            }
            case 5 -> consolidation(g, font, cx, cy, bt, h - bh - 40);
            case 6 -> angel(g, font, cx, cy, h, bt, 1f, true);
            case 7 -> {                                                                // authority: small banner
                float fade = 1f - ease((bt - 26f) / 4f);
                g.drawCenteredString(font, "《Authority active》", cx, 18 + bh, argb(0xE8F4FF, fade));
                line(g, font, cx, h - bh - 40, "《I will protect my master.》", bt, 0f);
            }
            case 8 -> {
                angel(g, font, cx, cy, h, bt, 0.85f, false);
                g.drawCenteredString(font, "Recoverability: " + a + " %", cx, cy + 74, 0xFFFFD0D0);
                line(g, font, cx, h - bh - 40, bt < 4f ? "《I am proud to have served.》" : "《May the God of Wisdom watch over your journey.》", bt % 4f, 0f);
            }
            case 9 -> {
                float k = ease(bt / 5f);
                angel(g, font, cx, cy, h, bt, 0.85f * (1f - k), false);
                sparkles(g, cx, cy, h, bt, k);
            }
            default -> {
                float fade = 1f - ease((bt - 3f) / 1f);
                g.drawCenteredString(font, "A Smiling Farewell", cx, cy - 18, argb(0xFFFFFF, fade));
                g.drawCenteredString(font, "Remaining: Information Notice, Language Translation", cx, cy, argb(0xB8D0F0, fade));
            }
        }
        g.setColor(1f, 1f, 1f, 1f);
        if (farewell && beat == 8) { /* the strings swell in the sound track; nothing to draw */ }
    }

    private static int lerp(int c0, int c1, float k) {
        int r = (int) (((c0 >> 16) & 255) * (1 - k) + ((c1 >> 16) & 255) * k), gg = (int) (((c0 >> 8) & 255) * (1 - k) + ((c1 >> 8) & 255) * k), bb = (int) ((c0 & 255) * (1 - k) + (c1 & 255) * k);
        return (r << 16) | (gg << 8) | bb;
    }

    /** Her typed line: the text appears letter by letter inside a dark glass strip. */
    private static void line(GuiGraphics g, Font font, int cx, int y, String text, float bt, float delay) {
        int n = Math.max(0, Math.min(text.length(), (int) ((bt - delay) * 38f)));
        int tw = font.width(text) + 20;
        g.fill(cx - tw / 2, y - 6, cx + tw / 2, y + 16, argb(0x06102A, 0.8f));
        g.renderOutline(cx - tw / 2, y - 6, tw, 22, argb(0x5ACEEA, 0.7f));
        g.drawString(font, text.substring(0, n), cx - font.width(text) / 2, y + 2, 0xFFFFFFFF, true);
    }

    private static final String[] CARDS = {"Form Transformation", "Parallel Thought", "Heavensight", "Doppelganger Creation", "Complex Doppelganger SP", "Inferno Burst", "Skill Taker SP"};

    private static void consolidation(GuiGraphics g, Font font, int cx, int cy, float bt, int lineY) {
        line(g, font, cx, lineY, bt < 4f ? "《Consolidating skills.》" : "《Consolidation complete.》", bt % 4f, 0f);
        for (int i = 0; i < CARDS.length; i++) {
            float k = ease((bt - i * 0.35f) / 1.2f);                                   // each card flies from the edge to its slot, then they merge to the centre
            float merge = ease((bt - 3.2f) / 1.0f);
            int tx = (int) (cx + ((i % 2 == 0 ? -1 : 1) * 70) * (1f - merge)), ty = (int) (cy - 50 + i * 15 * (1f - merge) + 34 * merge);
            int sx = i % 2 == 0 ? -120 : g.guiWidth() + 20;
            int x = (int) (sx + (tx - sx) * k), y = ty;
            g.fill(x - 62, y - 1, x + 62, y + 12, argb(0x10204A, 0.9f * (1f - merge * 0.6f)));
            g.renderOutline(x - 62, y - 1, 124, 13, argb(0x5ACEEA, 0.8f));
            g.drawCenteredString(font, CARDS[i], x, y + 2, 0xFFFFFFFF);
        }
        g.drawCenteredString(font, "Evolution points left: " + (int) (a + (80 - a) * (1f - ease((bt - 3.4f) / 1.4f))), cx, cy + 62, 0xFFFFE0A0);
    }

    private static void angel(GuiGraphics g, Font font, int cx, int cy, int h, float bt, float alpha, boolean sanctuary) {
        float bob = (float) Math.sin(bt * 1.4f) * 4f;
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(bt * 6f));
        g.setColor(1f, 1f, 1f, 0.5f * alpha);
        g.blit(RING, -120, -120, 240, 240, 0, 0, 256, 256, 256, 256);
        g.pose().popPose();
        if (sanctuary) {                                                               // the green barrier and the light rays of the Sanctuary
            float pulse = 0.5f + 0.5f * (float) Math.sin(bt * 3f);
            for (int r = 0; r < 3; r++) g.renderOutline(cx - 70 - r * 3, cy - 70 - r * 3, 140 + r * 6, 140 + r * 6, argb(0x00FF66, (0.5f - r * 0.15f) * (0.6f + 0.4f * pulse)));
            for (int i = -2; i <= 2; i++) g.fillGradient(cx + i * 22 - 3, cy - 110, cx + i * 22 + 3, cy + 70, argb(0xCFFFE0, 0.0f), argb(0xCFFFE0, 0.18f * alpha));
            g.setColor(1f, 1f, 1f, alpha);
            for (int i = 0; i < 3; i++) g.blit(WOLF, cx - 60 + i * 44, cy - 108 + (int) bob / 2, 32, 32, 0, 0, 32, 32, 32, 32);
        }
        g.setColor(1f, 1f, 1f, alpha);
        g.blit(ANGEL, cx - 80, cy - 100 + (int) bob, 160, 200, 0, 0, 160, 200, 160, 200);
        g.setColor(1f, 1f, 1f, 1f);
    }

    private static void sparkles(GuiGraphics g, int cx, int cy, int h, float bt, float k) {
        for (int i = 0; i < 48; i++) {
            float ang = i * 2.399f, rr = 10 + (i * 37 % 70);
            float rise = bt * (14f + (i % 7) * 5f);
            int x = (int) (cx + Math.cos(ang) * rr * (0.6f + k)), y = (int) (cy + 30 - rise + Math.sin(ang) * 16);
            float tw = 0.5f + 0.5f * (float) Math.sin(bt * 5f + i);
            g.fill(x, y, x + 2, y + 2, argb(i % 3 == 0 ? 0xFFE9A8 : 0xFFFFFF, (1f - k * 0.6f) * tw));
            g.fill(x - 1, y + 1, x + 3, y + 2, argb(0xFFFFFF, 0.5f * tw * (1f - k * 0.6f)));
        }
    }

    /** The beat numbers of {@code SystemService} (kept equal; a test checks the two lists). */
    static final class SystemRulesBeat {
        static final int ANGEL = 6, FIGHT = 7, FAREWELL = 8, DISSOLVE = 9, END = 10;
    }
}
