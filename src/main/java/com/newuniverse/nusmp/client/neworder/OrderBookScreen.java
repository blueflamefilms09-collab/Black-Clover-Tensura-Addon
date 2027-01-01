package com.newuniverse.nusmp.client.neworder;

import com.newuniverse.nusmp.skill.NewOrderSkill;
import com.newuniverse.nusmp.skill.neworder.BookLayout;
import com.newuniverse.nusmp.skill.neworder.BookLayout.Box;
import com.newuniverse.nusmp.skill.neworder.OrderNet;
import com.newuniverse.nusmp.skill.neworder.OrderRules;
import com.newuniverse.nusmp.skill.neworder.OrderRules.Rule;
import com.newuniverse.nusmp.skill.neworder.OrderText;
import com.newuniverse.nusmp.vfx.client.OrderLookConfig;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Arrays;
import java.util.List;

/**
 * The Orders: every rule of New Order and every form it can be spoken in, on stars and stripes (the owner's approved mock-up, tools/neworder/book_preview.py). Where things stand is {@link BookLayout};
 * every text is fitted into its box, so nothing clips. It decides nothing: a click asks the server.
 */
final class OrderBookScreen extends Screen {
    private static final int NAVY = 0xFF0E1438, ROW = 0xFF1D2966, SELECTED = 0xFF543E16, LINE = 0xFF3A4A9C, GOLD = 0xFFFFD058, WHITE = 0xFFF4F4FA, DIM = 0xFF7A8098;
    private static final int STAR = 18, SHORT = 15;

    private final ManasSkillInstance skill = OrderClient.skill();
    private final boolean themis = skill != null && skill.getSkill() instanceof NewOrderSkill n && n.isThemis();
    private final double mastery = skill == null ? 0 : Mth.clamp(skill.getMastery() / (double) Math.max(1, skill.getMaxMastery()), 0, 1);
    private final List<Rule> base = Arrays.stream(Rule.values()).filter(r -> !r.themis).toList(), court = Arrays.stream(Rule.values()).filter(r -> r.themis).toList();
    private Rule rule = Rule.BODY;
    private BookLayout at;
    private float time;

    OrderBookScreen(Rule first) { super(Component.translatableWithFallback("anime_multiverse.neworder.book", "The Orders")); rule = first; }

    private static Component t(String key, String fallback, Object... args) { return Component.translatableWithFallback("anime_multiverse.neworder.book." + key, fallback, args); }
    private Component subtitle() { return t("count", "New Order - %s to choose from", Arrays.stream(Rule.values()).mapToInt(r -> Math.max(1, OrderRules.shapes(r).length)).sum()); }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    protected void init() {
        int title = Math.max((int) (font.width(getTitle()) * 1.2f), (int) (font.width(subtitle()) * 0.65f)) + 18;
        at = new BookLayout(width, height, Math.min(title, width / 2), Math.max(62, (int) (font.width(t("mastery", "Mastery %s%%", 100)) * 0.75f) + 14));
    }

    /** Drawn here, over the dark back: the game blurs whatever was drawn before it. */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.renderBackground(g, mouseX, mouseY, partial);
        if (minecraft == null || minecraft.player == null || skill == null || at == null) return;
        time = minecraft.player.tickCount + minecraft.getTimer().getGameTimeDeltaPartialTick(true);
        g.fill(0, 0, width, height, 0xE0080B20);
        header(g);
        list(g);
        page(g, mouseX, mouseY);
        bar(g);
    }

    // ------------------------------------------------------------------ the four parts
    private void header(GuiGraphics g) {
        Box p = frame(g, at.title);
        fit(g, getTitle(), p.x(), p.y() + 2, p.w(), 11, 1.2f, GOLD, true);
        fit(g, subtitle(), p.x(), p.y() + 15, p.w(), 7, 0.65f, 0xFFD7DEF5, true);
        p = frame(g, at.mastery);
        fit(g, t("mastery", "Mastery %s%%", (int) Math.round(mastery * 100)), p.x(), p.y() + 2, p.w(), 8, 0.75f, 0xFFFFE8A0, true);
        for (int i = 0; i < 5; i++) {
            if (i >= (int) (mastery * 5 + 1e-6)) g.setColor(0.35f, 0.35f, 0.35f, 1f);
            OrderCard.icon(g, STAR, p.x() + (p.w() - 44) / 2f + i * 9, p.y() + 13, 8);
            g.setColor(1f, 1f, 1f, 1f);
        }
        if (at.flag.w() >= 30) flag(g, at.flag);
    }

    /** A whole flag that waves from its pole: columns moved by a sine. About 1000 fills in one batch at the widest. */
    private void flag(GuiGraphics g, Box b) {
        float t = OrderLookConfig.flagWaves() ? time / 24f : 0f, canton = b.w() * 0.4f, stripe = b.h() / 13f;
        g.drawManaged(() -> {
            for (int px = 0; px < b.w(); px += 3) {
                float phase = px / 13f - t * Mth.TWO_PI, loose = Math.min(1f, px / 30f), shade = 1f + 0.16f * Mth.cos(phase) * loose;
                int w = Math.min(3, b.w() - px);
                g.pose().pushPose();
                g.pose().translate(b.x() + px, b.y() + Mth.sin(phase) * 1.8f * loose, 0);
                for (int i = 0; i < 13; i++) {
                    int c = px < canton && i < 7 ? 0x223070 : i % 2 == 0 ? 0xBC1E32 : 0xE8E6E0;
                    g.pose().pushPose();
                    g.pose().translate(0, i * stripe, 0);
                    g.pose().scale(1f, stripe, 1f);
                    g.fill(0, 0, w, 1, shaded(c, shade));
                    g.pose().popPose();
                }
                g.pose().popPose();
            }
            int columns = Math.max(3, (int) (canton / 9));
            for (int r = 0; r < 3; r++) for (int i = 0; i < columns - r % 2; i++) {
                float sx = (i + 0.75f + r % 2 * 0.5f) * canton / (columns + 0.5f), phase = sx / 13f - t * Mth.TWO_PI;
                g.pose().pushPose();
                g.pose().translate(b.x() + sx, b.y() + (r + 0.5f) * stripe * 7 / 3 + Mth.sin(phase) * 1.8f * Math.min(1f, sx / 30f), 0);
                g.fill(-1, 0, 2, 1, WHITE);
                g.fill(0, -1, 1, 2, WHITE);
                g.pose().popPose();
            }
        });
    }

    private static int shaded(int rgb, float k) {
        return 0xFF000000 | Math.min(255, (int) ((rgb >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((rgb >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((rgb & 255) * k));
    }

    private void list(GuiGraphics g) {
        frame(g, at.list);
        for (int i = 0; i < base.size(); i++) seat(g, base.get(i), at.cell(i, false));
        fit(g, t("themis", "- Themis -"), at.themisLabel.x(), at.themisLabel.y() + 1, at.themisLabel.w(), 7, 0.65f, 0xFFCDB0FF, true);
        for (int i = 0; i < court.size(); i++) seat(g, court.get(i), at.cell(i, true));
    }

    private void seat(GuiGraphics g, Rule r, Box c) {
        boolean open = open(r), here = r == rule;
        if (here) box(g, c, SELECTED, GOLD);
        OrderClient.seal(g, r, c.x() + c.w() / 2f, c.y() + 1 + at.seal / 2f, at.seal, time, open ? 1f : 0.4f);
        Component name = OrderWheelScreen.name(r);
        if (!open && !r.themis && r.opens > 0) name = name.copy().append(" " + r.opens + "%");
        fit(g, name, c.x() + 1, c.y() + at.seal + 2, c.w() - 2, c.h() - at.seal - 2, 0.65f, here ? 0xFFFFE08A : open ? 0xFFE1E6FA : DIM, true);
    }

    private boolean open(Rule r) { return OrderRules.passive(r) ? !r.themis || themis : OrderRules.open(r, themis, mastery); }

    private int forms() { return Math.max(1, OrderRules.shapes(rule).length); }

    private boolean formOpen(int k) { return open(rule) && (OrderRules.shapes(rule).length == 0 || OrderRules.shapeOpen(rule, k, mastery)); }

    /** 0 = every card has room for its words; else the height of the name-only cards. */
    private int cardHeight() {
        for (int k = 0; k < forms(); k++) {
            Box c = at.cards(forms(), 0).get(k);
            if (c.h() < 26 || scale(OrderText.gives(rule, k, themis, mastery), c.w() - 8, c.h() - 17) <= 0) return SHORT;
        }
        return 0;
    }

    private void page(GuiGraphics g, int mouseX, int mouseY) {
        frame(g, at.page);
        Box h = at.head;
        int size = Math.min(28, h.w() * 15 / 100 + 2);
        OrderClient.seal(g, rule, h.x() + 1 + size / 2f, h.y() + 1 + size / 2f, size, time, open(rule) ? 1f : 0.4f);
        int left = h.x() + size + 5, room = h.x() + h.w() - left;
        fit(g, OrderWheelScreen.name(rule), left, h.y() + 1, room, 11, 1.2f, OrderClient.colour(rule), false);
        wrapped(g, OrderWheelScreen.about(rule), new Box(left, h.y() + 14, room, h.h() - 14), WHITE);
        g.fill(at.line.x(), at.line.y(), at.line.x() + at.line.w(), at.line.y() + at.line.h(), 0xFFBC1E32);

        int tall = cardHeight(), picked = NewOrderSkill.shape(skill, rule), shown = picked;
        List<Box> cards = at.cards(forms(), tall);
        for (int k = 0; k < cards.size(); k++) {
            Box c = cards.get(k);
            boolean on = k == picked && open(rule), open = formOpen(k), over = c.has(mouseX, mouseY);
            if (over) shown = k;
            box(g, c, on ? SELECTED : ROW, on || over && open ? GOLD : LINE);
            int icon = OrderCard.icon(rule, OrderRules.shapes(rule).length == 0 ? -1 : k), nameLeft = c.x() + 4;
            if (icon >= 0) { OrderCard.icon(g, icon, c.x() + 3, c.y() + 2, 10); nameLeft = c.x() + 16; }
            Component name = OrderRules.shapes(rule).length == 0 ? OrderWheelScreen.name(rule) : NewOrderSkill.shapeName(rule, k);
            fit(g, name, nameLeft, c.y() + 3, c.x() + c.w() - nameLeft - (on ? 13 : 3), 9, 1f, !open ? DIM : on ? 0xFFFFE08A : WHITE, false);
            if (on) OrderCard.icon(g, STAR, c.x() + c.w() - 11, c.y() + 3, 8);
            if (tall == 0) wrapped(g, OrderText.gives(rule, k, themis, mastery), new Box(c.x() + 4, c.y() + 15, c.w() - 8, c.h() - 17), !open ? DIM : on ? 0xFFFFF3D0 : 0xFFD3DAF0);
        }
        if (tall > 0) {
            Box d = at.detail(forms(), tall);
            box(g, d, 0xFF0A0E28, LINE);
            wrapped(g, OrderText.gives(rule, shown, themis, mastery), d.inset(3), WHITE);
        }

        int seconds = OrderText.seconds(rule, themis, mastery), third = (at.chips.w() - 4) / 3;
        chip(g, 0, third, 14, t("price", "%s magicule+", (int) OrderRules.flat(rule)));
        chip(g, 1, third, 15, seconds > 0 ? t("lasts", "lasts %s s", seconds) : t("stays", "until dropped"));
        chip(g, 2, third, 16, t("rests", "rests %s s", rule.wait));
        fit(g, OrderRules.passive(rule) ? t("always", "Always active: nothing to speak.") : !open(rule) ? t("locked", "You cannot speak this rule yet.") : t("hint", "Click an order to put it on your skill key"),
                at.hint.x(), at.hint.y(), at.hint.w(), at.hint.h(), 0.75f, GOLD, true);
    }

    private void chip(GuiGraphics g, int i, int w, int icon, Component text) {
        Box c = new Box(at.chips.x() + i * (w + 2), at.chips.y(), w, at.chips.h());
        box(g, c, 0xFF0A0E28, LINE);
        OrderCard.icon(g, icon, c.x() + 2, c.y() + 1.5f, 8);
        fit(g, text, c.x() + 12, c.y() + 2, c.w() - 14, 8, 0.75f, WHITE, false);
    }

    private void bar(GuiGraphics g) {
        Box in = frame(g, at.bar);
        Component label = t("standing", "Standing");
        int labelWidth = Math.min(in.w() / 6, (int) (font.width(label) * 0.75f) + 6);
        fit(g, label, in.x() + 2, in.y() + 5, labelWidth - 4, 7, 0.75f, GOLD, false);
        int small = OrderRules.smallSlots(themis, mastery);
        for (int i = 0; i < OrderNet.Seals.COUNT; i++) {
            Box c = at.standing(i, labelWidth);
            OrderNet.Seal s = OrderClient.seal(i);
            Rule r = s.rule() < 0 ? null : OrderRules.rule(s.rule());
            boolean has = i < OrderRules.GREAT_SLOTS || i - OrderRules.GREAT_SLOTS < small;
            if (r != null) OrderClient.seal(g, r, c.x() + 8, c.y() + 8.5f, 15, time, 1f);
            else box(g, new Box(c.x() + 1, c.y() + 1, 14, 14), 0xFF0A0E28, LINE);
            Component name = r != null ? OrderWheelScreen.name(r) : has ? t("free", "Free seal") : t("shut", "Shut seal");
            Component under = r != null ? s.total() <= 0 ? t("stays", "until dropped") : t("left", "%s s left", OrderClient.left(i) / 20 + 1)
                    : OrderClient.rest(i) > 0 ? t("rests", "rests %s s", OrderClient.rest(i) / 20 + 1) : has ? t("ready", "ready") : t("later", "Themis only");
            fit(g, name, c.x() + 18, c.y() + 1, c.w() - 20, 8, 0.75f, r != null ? WHITE : DIM, false);
            fit(g, under, c.x() + 18, c.y() + 9, c.w() - 20, 8, 0.65f, 0xFFA0AACD, false);
        }
    }

    // ------------------------------------------------------------------ pieces
    /** A plain gold frame: nothing tiled, so nothing is ever cut in half. Returns the room inside. */
    private Box frame(GuiGraphics g, Box b) {
        int[] rings = {0xFF3A2408, 0xFFFFE28E, 0xFFCE9628, 0xFF5C3C0E, NAVY};
        for (int i = 0; i < rings.length; i++) g.fill(b.x() + i, b.y() + i, b.x() + b.w() - i, b.y() + b.h() - i, rings[i]);
        return b.inset(5);
    }

    private static void box(GuiGraphics g, Box b, int fill, int edge) {
        g.fill(b.x(), b.y(), b.x() + b.w(), b.y() + b.h(), edge);
        g.fill(b.x() + 1, b.y() + 1, b.x() + b.w() - 1, b.y() + b.h() - 1, fill);
    }

    /** One line, shrunk until it fits its room both ways. */
    private void fit(GuiGraphics g, Component text, int x, int y, int w, int h, float most, int colour, boolean centred) {
        float k = Math.min(Math.min(most, w / (float) Math.max(1, font.width(text))), h / 8f);
        if (k <= 0) return;
        g.pose().pushPose();
        g.pose().translate(centred ? x + (w - font.width(text) * k) / 2f : x, y, 0);
        g.pose().scale(k, k, 1f);
        g.drawString(font, text, 0, 0, colour);
        g.pose().popPose();
    }

    /** The largest of three sizes at which the wrapped text fits the room, 0 if none does. */
    private float scale(Component text, int w, int h) {
        for (float k : new float[]{0.75f, 0.65f, 0.55f}) if (w > 0 && font.split(text, (int) (w / k)).size() * 9 * k <= h) return k;
        return 0f;
    }

    private void wrapped(GuiGraphics g, Component text, Box b, int colour) {
        float k = scale(text, b.w(), b.h());
        if (k <= 0) k = 0.55f;
        List<FormattedCharSequence> lines = font.split(text, (int) (b.w() / k));
        int most = Math.max(0, (int) (b.h() / (9 * k)));          // never past the box, even with a very long translation
        g.pose().pushPose();
        g.pose().translate(b.x(), b.y(), 0);
        g.pose().scale(k, k, 1f);
        for (int i = 0; i < Math.min(most, lines.size()); i++) g.drawString(font, lines.get(i), 0, i * 9, colour);
        g.pose().popPose();
    }

    // ------------------------------------------------------------------ keys
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < base.size(); i++) if (at.cell(i, false).has(mx, my)) { rule = base.get(i); return true; }
        for (int i = 0; i < court.size(); i++) if (at.cell(i, true).has(mx, my)) { rule = court.get(i); return true; }
        List<Box> cards = at.cards(forms(), cardHeight());
        for (int k = 0; k < cards.size(); k++) if (cards.get(k).has(mx, my) && formOpen(k) && !OrderRules.passive(rule)) {
            PacketDistributor.sendToServer(new OrderNet.Pick(rule.ordinal(), false, OrderRules.shapes(rule).length == 0 ? -1 : k));
            onClose();
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        rule = Rule.values()[Math.floorMod(rule.ordinal() - (int) Math.signum(sy), Rule.values().length)];
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (OrderClient.WHEEL.matches(key, scan)) { onClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }
}
