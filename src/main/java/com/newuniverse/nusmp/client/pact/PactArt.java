package com.newuniverse.nusmp.client.pact;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * The drawing parts of the two scroll screens, client only. The pack's pieces (textures/gui/silver_tongue, drawn 3 times as fine as the game's pixels) are drawn at a third of their size, in the pack's own 384 x 232
 * coordinates. Strips have 12 frames below each other, 3 ticks each. Buttons, boxes and switches are drawn in code (raised, lit from the upper left, shadow below). Nothing here allocates per frame beyond a few
 * ints; the eye and the blood are skipped when the player asked for fewer moving things.
 */
final class PactArt {
    private PactArt() {}

    static final int W = 384, H = 232, FRAMES = 12;

    /** The two skins: unique (Silver Tongue, parchment) and ultimate (Mephisto, burnt black). ARGB. */
    record Skin(boolean ultimate, int ink, int accent, int trim, int soft, int glow, int tint, int button, int buttonText, String suffix) {}

    static final Skin UNIQUE = new Skin(false, 0xFF422816, 0xFFB01A22, 0xFFCE963A, 0xFF967042, 0xFFFFD678, 0x22783C1E, 0xFF9C2A2E, 0xFFFFF4DC, "unique");
    static final Skin ULTIMATE = new Skin(true, 0xFFECD6C8, 0xFFFF5458, 0xFF84202A, 0xFF742234, 0xFFFF3C3C, 0x6E000000, 0xFFC4182C, 0xFFFFE8DC, "ultimate");

    static Skin skin(boolean ultimate) { return ultimate ? ULTIMATE : UNIQUE; }

    private static final java.util.Set<ResourceLocation> SMOOTH = new java.util.HashSet<>();

    /** The pack's art is drawn 3 times as fine as the game's pixels and shown at a third of its size: with the game's default nearest-neighbour filter that shimmers and tears, so each texture is switched to linear filtering once. */
    static ResourceLocation smooth(ResourceLocation t) {
        if (SMOOTH.add(t)) {
            try { Minecraft.getInstance().getTextureManager().getTexture(t).setFilter(true, false); } catch (RuntimeException e) { SMOOTH.remove(t); }
        }
        return t;
    }

    static ResourceLocation tex(String name) { return smooth(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/silver_tongue/" + name + ".png")); }

    static int frame(long ticks) { return (int) ((ticks / 3) % FRAMES); }

    static void whole(GuiGraphics g, ResourceLocation t, int x, int y, int w, int h, int tw, int th) {
        g.blit(t, x, y, w, h, 0f, 0f, tw, th, tw, th);
    }

    /** One frame of a 12 frame strip, drawn square at size w. */
    static void strip(GuiGraphics g, ResourceLocation t, int x, int y, int w, int srcW, int frame) {
        g.blit(t, x, y, w, w, 0f, (float) (frame * srcW), srcW, srcW, srcW, srcW * FRAMES);
    }

    static void paper(GuiGraphics g, Skin s, long ticks) {
        if (s.ultimate()) g.fill(14, 14, W - 14, H - 12, 0xFF46000A);
        whole(g, tex("paper_" + s.suffix()), 0, 0, W, H, 1152, 696);
        if (s.ultimate()) {
            int a = 40 + (int) (30 * Math.sin(ticks / 12.0));
            g.setColor(1f, 1f, 1f, a / 255f);
            whole(g, tex("claw_glow"), 0, 0, W, H, 1152, 696);
            g.setColor(1f, 1f, 1f, 1f);
        }
    }

    /** Rods on both sides, the knobs or the demons on their corners (the knob is turned over at the bottom, the demon is not). */
    static void rods(GuiGraphics g, Skin s, long ticks) {
        ResourceLocation rod = tex("rod_" + s.suffix());
        whole(g, rod, 2, 0, 26, H, 78, 696);
        whole(g, rod, W - 28, 0, 26, H, 78, 696);
        int f = frame(ticks);
        if (!s.ultimate()) {
            ResourceLocation k = tex("knob");
            for (int side = 0; side < 2; side++) {
                int cx = side == 0 ? 15 : W - 15;
                strip(g, k, cx - 14, -1, 28, 84, f);
                g.pose().pushPose();
                g.pose().translate(cx, 217, 0);
                g.pose().scale(1f, -1f, 1f);
                strip(g, k, -14, -14, 28, 84, f);
                g.pose().popPose();
            }
        } else {
            ResourceLocation d = tex("demon");
            for (int side = 0; side < 2; side++) {
                int cx = side == 0 ? 20 : W - 20;
                strip(g, d, cx - 20, 2, 40, 120, f);
                strip(g, d, cx - 20, H - 42, 40, 120, f);
            }
        }
    }

    /** The moving blood of the second stage: the drips on the corners. Left out for "fewer moving things". */
    static void blood(GuiGraphics g, long ticks) {
        ResourceLocation d = tex("drip");
        int[][] at = {{33, 15, 38}, {58, 15, 18}, {342, 46, 24}, {354, 15, 30}, {44, 206, 10}};
        for (int i = 0; i < at.length; i++) {
            double t = ((ticks / 2.0 + i * 17) % 60) / 60.0;
            int len = (int) (at[i][2] * t);
            g.fill(at[i][0] - 1, at[i][1], at[i][0] + 1, at[i][1] + len, 0xAAC4001A);
            g.blit(d, at[i][0] - 4, at[i][1] + len, 8, 8, 0f, 0f, 24, 24, 24, 24);
        }
    }

    /** The scale, leaning to one side: lean -1 (the target gives much more: robbed) to 1. The pack's strip leans one way, so a lean the other way is drawn mirrored. */
    static void scale(GuiGraphics g, Skin s, int x, int y, int w, double lean, long ticks) {
        ResourceLocation t = tex("scale_" + s.suffix());
        int f = frame(ticks);
        g.pose().pushPose();
        if (lean > 0) { g.pose().translate(x + w, y, 0); g.pose().scale(-1f, 1f, 1f); strip(g, t, 0, 0, w, 288, f); }
        else strip(g, t, x, y, w, 288, f);
        g.pose().popPose();
    }

    static void stamp(GuiGraphics g, Skin s, int cx, int cy, long ticks) {
        strip(g, tex("stamp_" + s.suffix()), cx - 17, cy - 17, 34, 102, frame(ticks));
    }

    /** The eye of Mephisto: 25 frames in 5 rows by 5 columns of looking directions, 3 blink frames below. dx, dy in -1..1. */
    static void eye(GuiGraphics g, int cx, int cy, double dx, double dy, boolean blink) {
        int col = Mth.clamp((int) Math.round((dx + 1) * 2), 0, 4), row = Mth.clamp((int) Math.round((dy + 1) * 2), 0, 4);
        g.blit(tex("eye"), cx - 20, cy - 20, 40, 40, 0f, (float) ((row * 5 + col) * 120), 120, 120, 120, 3000);
        if (blink) g.blit(tex("eye_lid"), cx - 20, cy - 20, 40, 40, 0f, 0f, 120, 120, 120, 360);
    }

    // ------------------------------------------------------------------ raised parts, drawn in code

    /** A raised rectangle: light on the upper left, shadow on the lower right, a dark line beneath. */
    static void raised(GuiGraphics g, int x, int y, int x2, int y2, int fill, boolean down) {
        int light = lighten(fill, 70), dark = darken(fill, 70);
        g.fill(x + 1, y + 2, x2 + 1, y2 + 2, 0x66000000);
        g.fill(x, y, x2, y2, 0xFF2A1808);
        g.fill(x + 1, y + 1, x2 - 1, y2 - 1, down ? dark : light);
        g.fill(x + 2, y + 2, x2 - 1, y2 - 1, down ? darken(fill, 30) : dark);
        g.fill(x + 2, y + 2, x2 - 2, y2 - 2, fill);
        if (!down) g.fill(x + 2, y + 2, x2 - 2, y + 3 + (y2 - y) / 4, lighten(fill, 28));
    }

    static void sunk(GuiGraphics g, Skin s, int x, int y, int x2, int y2) {
        g.fill(x, y, x2, y2, s.tint());
        g.renderOutline(x, y, x2 - x, y2 - y, s.trim());
        g.renderOutline(x + 1, y + 1, x2 - x - 2, y2 - y - 2, darken(s.trim(), 60));
        for (int[] c : new int[][]{{x, y}, {x2 - 1, y}, {x, y2 - 1}, {x2 - 1, y2 - 1}}) g.fill(c[0] - 1, c[1] - 1, c[0] + 2, c[1] + 2, s.trim());
    }

    static int lighten(int c, int n) { return 0xFF000000 | Math.min(255, (c >> 16 & 255) + n) << 16 | Math.min(255, (c >> 8 & 255) + n) << 8 | Math.min(255, (c & 255) + n); }
    static int darken(int c, int n) { return 0xFF000000 | Math.max(0, (c >> 16 & 255) - n) << 16 | Math.max(0, (c >> 8 & 255) - n) << 8 | Math.max(0, (c & 255) - n); }

    /** One clean pass (a second shifted copy made the letters look doubled and smeared). */
    static void text(GuiGraphics g, Font f, String s, int x, int y, int col, boolean shadowLight) {
        g.drawString(f, s, x, y, col, false);
    }

    /** Small centred text (a scaled font), for labels that would overlap at full size. */
    static void small(GuiGraphics g, Font f, String s, int cx, int y, float scale, int col) {
        g.pose().pushPose();
        g.pose().translate(cx, y, 0);
        g.pose().scale(scale, scale, 1f);
        g.drawString(f, s, -f.width(s) / 2, 0, col, false);
        g.pose().popPose();
    }

    static void centered(GuiGraphics g, Font f, String s, int cx, int y, int col, boolean shadowLight) {
        text(g, f, s, cx - f.width(s) / 2, y, col, shadowLight);
    }

    static void big(GuiGraphics g, Font f, String s, int cx, int y, float scale, int col) {
        g.pose().pushPose();
        g.pose().translate(cx, y, 0);
        g.pose().scale(scale, scale, 1f);
        int w = f.width(s);
        g.drawString(f, s, -w / 2 + 1, 1, 0xAA200808, false);
        g.drawString(f, s, -w / 2, 0, col, false);
        g.pose().popPose();
    }

    static boolean fewer() {
        try { return Minecraft.getInstance().options.particles().get() == net.minecraft.client.ParticleStatus.MINIMAL; } catch (RuntimeException e) { return false; }
    }
}
