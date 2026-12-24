package com.newuniverse.nusmp.client.neworder;

import com.mojang.blaze3d.systems.RenderSystem;
import com.newuniverse.nusmp.skill.NewOrderSkill;
import com.newuniverse.nusmp.skill.neworder.OrderRules;
import com.newuniverse.nusmp.skill.neworder.OrderRules.Rule;
import com.newuniverse.nusmp.skill.neworder.OrderText;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/** The stars-and-stripes cards of New Order: what a rule gives (beside the wheel) and the plates of the drop question. The art is one sheet, made by tools/neworder/gen_card.py. */
final class OrderCard {
    private OrderCard() {}

    private static final ResourceLocation SHEET = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/neworder/card.png");
    /** The plates of the sheet: 16 px each from x = 112, y = 8. */
    static final int ROW = 0, CHOSEN = 1, VALUE = 2, KEY = 3, DROP = 4, IDLE = 5;
    private static final int MAGICULE = 14, CLOCK = 15, MOON = 16, FOREVER = 17, STAR = 18;
    private static final float SMALL = 0.75f;
    static final int HEAD = 34;

    // ------------------------------------------------------------------ pieces
    /** A plate that grows: the corners stay, the sides and the middle repeat. */
    private static void nine(GuiGraphics g, int x, int y, int w, int h, int u, int v, int size, int corner) {
        int mid = size - 2 * corner;
        for (int j = 0; j < 3; j++) for (int i = 0; i < 3; i++) {
            int px = i == 0 ? x : i == 1 ? x + corner : x + w - corner, py = j == 0 ? y : j == 1 ? y + corner : y + h - corner, pw = i == 1 ? w - 2 * corner : corner, ph = j == 1 ? h - 2 * corner : corner;
            if (pw > 0 && ph > 0) g.blit(SHEET, px, py, pw, ph, u + (i == 0 ? 0 : i == 1 ? corner : corner + mid), v + (j == 0 ? 0 : j == 1 ? corner : corner + mid), i == 1 ? mid : corner, j == 1 ? mid : corner, 256, 256);
        }
    }

    static void plate(GuiGraphics g, int kind, int x, int y, int w, int h) { nine(g, x, y, w, h, 112 + kind * 16, 8, 16, 3); }

    private static void icon(GuiGraphics g, int n, float x, float y, float size) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(size / 16f, size / 16f, 1f);
        g.blit(SHEET, 0, 0, n % 16 * 16, 64 + n / 16 * 16, 16, 16, 256, 256);
        g.pose().popPose();
    }

    /** The picture of one shape of a rule; -1 = the rule has only one. */
    private static int icon(Rule r, int shape) { return switch (r) { case BODY -> shape; case VACUUM -> 4 + shape; case HAZARD -> 8 + shape; case WORLD -> 11 + shape; default -> -1; }; }

    /** The golden frame with its cloth of stars and its striped hem; the cloth drifts slowly. */
    static void frame(GuiGraphics g, int x, int y, int w, int h, float time) {
        RenderSystem.enableBlend();
        g.fill(x + 3, y + 4, x + w + 3, y + h + 4, 0x70000000);
        nine(g, x, y, w, h, 0, 0, 48, 16);
        int drift = (int) (time / 5f) % 64, left = x + 5, right = x + w - 5;
        for (int px = left, u = drift; px < right; ) { int n = Math.min(64 - u, right - px); g.blit(SHEET, px, y + 5, 48 + u, 0, n, HEAD - 7, 256, 256); px += n; u = 0; }
        for (int px = left; px < right; px += 32) g.blit(SHEET, px, y + HEAD - 3, 112, 0, Math.min(32, right - px), 7, 256, 256);
        for (int i = 0; i < 4; i++) g.blit(SHEET, i % 2 == 0 ? x : x + w - 13, i < 2 ? y : y + h - 13, i % 2 == 0 ? 0 : 35, i < 2 ? 0 : 35, 13, 13, 256, 256);            // the studs lie on the cloth
    }

    /** The dark band under a title, so no star shines through the words. */
    private static void band(GuiGraphics g, int x, int y, int w) { g.fill(x + 48, y + 6, x + w - 14, y + 30, 0xD0101A4E); }

    /** Text at a scale, from the left. */
    private static void small(Font font, GuiGraphics g, FormattedCharSequence t, float x, float y, float k, int colour) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(k, k, 1f);
        g.drawString(font, t, 0, 0, colour);
        g.pose().popPose();
    }

    private static Component t(String key, String fallback, Object... args) { return Component.translatableWithFallback("anime_multiverse.neworder.card." + key, fallback, args); }

    // ------------------------------------------------------------------ the card of a rule
    private record Row(int icon, Component name, List<FormattedCharSequence> text, boolean chosen, boolean open) { int tall() { return Math.max(22, (name == null ? 6 : 15) + text.size() * 8); } }

    /** Beside a seat of the wheel: the rule, what each shape gives with your own numbers (gold = the shape a tap has chosen), what it costs, and the keys. It shrinks to fit a small window. */
    static void rule(Font font, GuiGraphics g, Rule r, float seatX, float seatY, float seat, int width, int height, float time, OrderWheelScreen s) {
        boolean always = OrderRules.passive(r), open = always || OrderRules.open(r, s.themis, s.mastery);
        int w = 206, shapes = OrderRules.shapes(r).length, now = NewOrderSkill.shape(s.skill, r), colour = OrderClient.colour(r), body = 0;
        List<Row> rows = new ArrayList<>();
        for (int k = 0; k < Math.max(1, shapes); k++) {
            int icon = icon(r, k);
            Row row = new Row(icon, shapes == 0 ? null : NewOrderSkill.shapeName(r, k), font.split(OrderText.gives(r, k, s.themis, s.mastery), (int) ((w - (icon < 0 ? 30 : 50)) / SMALL)), shapes > 0 && k == now, OrderRules.shapeOpen(r, k, s.mastery));
            rows.add(row);
            body += row.tall() + 2;
        }
        boolean keys = open && !always;
        int h = HEAD + 8 + body + 20 + (keys ? 20 : 0) + 8;
        float fit = Math.min(1f, Math.min((height - 8f) / h, (width * 0.5f) / w));
        float x = Mth.clamp(seatX < width / 2f ? seatX + seat * 0.85f : seatX - seat * 0.85f - w * fit, 4, Math.max(4, width - w * fit - 4)), y = Mth.clamp(seatY - h * fit / 2f, 4, Math.max(4, height - h * fit - 4));
        g.pose().pushPose();
        g.pose().translate(x, y, 300);
        g.pose().scale(fit, fit, 1f);
        frame(g, 0, 0, w, h, time);
        band(g, 0, 0, w);
        OrderClient.chosen(g, r, 26, 19, 38, time, open ? 1f : 0.35f);
        OrderWheelScreen.text(font, g, OrderWheelScreen.name(r), 48 + (w - 62) / 2f, 8, w - 62, 1.3f, colour);
        OrderWheelScreen.text(font, g, OrderWheelScreen.about(r), 48 + (w - 62) / 2f, 21, w - 62, SMALL, 0xFFFFFFFF);

        int top = HEAD + 8;
        for (Row row : rows) {
            plate(g, row.chosen ? CHOSEN : ROW, 8, top, w - 16, row.tall());
            int left = 14;
            if (row.icon >= 0) { if (!row.open) g.setColor(0.4f, 0.4f, 0.4f, 1f); icon(g, row.icon, 12, top + row.tall() / 2f - 9, 18); g.setColor(1f, 1f, 1f, 1f); left = 34; }
            int line = top + 4;
            if (row.name != null) {
                small(font, g, row.name.getVisualOrderText(), left, line, 1f, !row.open ? 0xFF7A8098 : row.chosen ? 0xFFFFE08A : 0xFFFFFFFF);
                if (row.chosen) icon(g, STAR, w - 22, top + 1, 11);
                line += 10;
            } else line += 1;
            for (FormattedCharSequence l : row.text) { small(font, g, l, left, line, SMALL, !row.open ? 0xFF7A8098 : row.chosen ? 0xFFFFF3D0 : 0xFFD3DAF0); line += 8; }
            top += row.tall() + 2;
        }

        int third = (w - 20) / 3, seconds = OrderRules.ticks(r, s.themis, s.mastery, false) / 20;
        if (always) wide(font, g, FOREVER, top, w, Component.translatableWithFallback("anime_multiverse.neworder.always", "Always active. No seal, no price."), 0xFF7FE8E4);
        else if (!open) wide(font, g, STAR, top, w, Component.translatableWithFallback("anime_multiverse.neworder.opens", "opens at %s%% mastery", r.opens), 0xFFFFC74A);
        else {
            value(font, g, MAGICULE, 8, top, third, t("magicule", "%s+ magicule", OrderRules.flat(r)));
            if (r == Rule.SHOVE) value(font, g, CLOCK, 10 + third, top, third, t("once", "at once"));
            else if (seconds > 0) value(font, g, CLOCK, 10 + third, top, third, t("lasts", "lasts %s s", r == Rule.BIND ? 5 : seconds));
            else value(font, g, FOREVER, 10 + third, top, third, t("until", "until dropped"));
            value(font, g, MOON, 12 + 2 * third, top, third, t("rests", "rests %s s", r.wait));
        }
        top += 20;
        if (keys) {
            key(font, g, 8, top, third, t("hold", "HOLD 1 s"), t("set", "set"));
            if (shapes > 0) key(font, g, 10 + third, top, third, t("tap", "TAP"), t("shape", "shape"));
            key(font, g, 12 + 2 * third, top, third, t("sneak", "SNEAK"), t("drop", "drop"));
        }
        g.pose().popPose();
    }

    private static void wide(Font font, GuiGraphics g, int icon, int y, int w, Component text, int colour) {
        plate(g, VALUE, 8, y, w - 16, 17);
        icon(g, icon, 11, y + 3, 11);
        OrderWheelScreen.text(font, g, text, w / 2f + 6, y + 5, w - 44, SMALL, colour);
    }

    private static void value(Font font, GuiGraphics g, int icon, int x, int y, int w, Component text) {
        plate(g, VALUE, x, y, w, 17);
        icon(g, icon, x + 3, y + 3, 11);
        OrderWheelScreen.text(font, g, text, x + 15 + (w - 18) / 2f, y + 6, w - 20, SMALL, 0xFFFFFFFF);
    }

    /** A key cap and what it does. */
    private static void key(Font font, GuiGraphics g, int x, int y, int w, Component cap, Component does) {
        int room = Math.min(w - 24, (int) (font.width(cap) * SMALL) + 8);
        plate(g, KEY, x, y, room, 14);
        float k = Math.min(SMALL, (room - 6f) / font.width(cap));
        g.pose().pushPose();
        g.pose().translate(x + room / 2f - font.width(cap) * k / 2f, y + 4, 0);
        g.pose().scale(k, k, 1f);
        g.drawString(font, cap, 0, 0, 0xFF1B2147, false);
        g.pose().popPose();
        small(font, g, does.getVisualOrderText(), x + room + 3, y + 4, SMALL, 0xFF7FE8E4);
    }

    // ------------------------------------------------------------------ one plate of the drop question
    static final int WIDE = 140, TALL = 158;

    static void drop(Font font, GuiGraphics g, int x, int y, int number, int seal, Rule r, Component gives, boolean over, float time) {
        frame(g, x, y, WIDE, TALL, time);
        float cx = x + WIDE / 2f;
        OrderClient.slot(g, seal, cx, y + 38, over ? 50 : 46, time);
        plate(g, KEY, x + 11, y + 12, 15, 15);
        g.drawString(font, String.valueOf(number), x + 16, y + 15, 0xFF1B2147, false);
        OrderWheelScreen.text(font, g, OrderClient.label(seal), cx, y + 73, WIDE - 24, 1.2f, OrderClient.colour(r));
        plate(g, ROW, x + 8, y + 86, WIDE - 16, 44);
        int line = 0;
        for (FormattedCharSequence l : font.split(gives, (int) ((WIDE - 26) / SMALL))) { if (line > 3) break; small(font, g, l, x + 13, y + 91 + line++ * 9, SMALL, 0xFFD3DAF0); }
        plate(g, over ? DROP : IDLE, x + 8, y + 133, WIDE - 16, 17);
        OrderWheelScreen.text(font, g, t("drop_this", "DROP THIS RULE"), cx, y + 138, WIDE - 30, over ? 0xFFFFFFFF : 0xFFB8BED0);
    }

    /** The banner over the plates: the rule that waits, and the question. */
    static void question(Font font, GuiGraphics g, float cx, int y, int w, Rule wanted, Component title, Component why, float time) {
        int x = (int) (cx - w / 2f);
        frame(g, x, y, w, HEAD + 11, time);
        band(g, x, y, w);
        OrderClient.chosen(g, wanted, x + 27, y + 19, 38, time, 1f);
        OrderWheelScreen.text(font, g, title, x + 48 + (w - 62) / 2f, y + 8, w - 66, 1.15f, 0xFFFFC74A);
        OrderWheelScreen.text(font, g, why, x + 48 + (w - 62) / 2f, y + 21, w - 66, 0.85f, 0xFFFFFFFF);
    }
}
