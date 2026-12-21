package com.newuniverse.nusmp.client.pact;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * What the partner sees when he opens the contract book (pack, "The contract book"): the left page (title, who made it, You give, You get, the scale and one honest sentence), the right page (rules, small print, the
 * maker's name, the buttons Sign and Refuse). Sign works only half a second after the page has opened, and on a very bad deal a page comes first that names the worst loss and Sign has to be pressed again. Every
 * press is an ask; the server checks everything once more ({@code PactRules.whyNot}). Also used to read a signed or used book (no buttons). Not seen in a running game by its author.
 */
public class PactBookScreen extends Screen {
    private final CompoundTag d;
    private final PactArt.Skin skin;
    private final long opened = System.currentTimeMillis();
    private boolean think;
    private float sc = 1f, ox, oy;
    private double mxL, myL;
    private final List<Object[]> hits = new ArrayList<>();

    public PactBookScreen(CompoundTag d) {
        super(Component.literal("Contract"));
        this.d = d;
        this.skin = PactArt.skin(d.getBoolean("ult"));
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) { }

    private boolean button(GuiGraphics g, int x, int y, int x2, int y2, String label, int fill, boolean enabled, Runnable r) {
        boolean hot = enabled && mxL >= x && mxL < x2 && myL >= y && myL < y2;
        PactArt.raised(g, x, y, x2, y2, enabled ? (hot ? PactArt.lighten(fill, 24) : fill) : 0xFF6A6258, false);
        PactArt.centered(g, font, label, (x + x2) / 2, y + (y2 - y - 8) / 2, enabled ? skin.buttonText() : 0xFFB8B0A4, false);
        if (enabled && r != null) hits.add(new Object[]{x, y, x2 - x, y2 - y, r});
        return hot;
    }

    private void lines(GuiGraphics g, String s, int x, int y, int w, int max, int col, int step) {
        List<FormattedCharSequence> ls = font.split(Component.literal(s), w);
        for (int i = 0; i < Math.min(max, ls.size()); i++) g.drawString(font, ls.get(i), x, y + i * step, col, false);
    }

    private static List<String> list(CompoundTag t, String key) {
        List<String> out = new ArrayList<>();
        for (Tag x : t.getList(key, Tag.TAG_STRING)) out.add(((StringTag) x).getAsString());
        return out;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        g.fill(0, 0, width, height, skin.ultimate() ? 0xE0060208 : 0xC00C0F18);
        sc = Math.min(2.5f, Math.min((width - 4) / (float) PactArt.W, (height - 4) / (float) PactArt.H));   // the scroll fills the window (up to 2.5x), so the small text stays readable
        ox = (width - PactArt.W * sc) / 2f; oy = (height - PactArt.H * sc) / 2f;
        mxL = (mx - ox) / sc; myL = (my - oy) / sc;
        hits.clear();
        long ticks = Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime();
        float fade = Math.min(1f, (System.currentTimeMillis() - opened) / 150f);
        int ink = skin.ink(), red = skin.accent();
        g.pose().pushPose();
        g.pose().translate(ox, oy, 0);
        g.pose().scale(sc, sc, 1f);
        g.setColor(1f, 1f, 1f, fade);
        PactArt.whole(g, PactArt.tex("book_" + skin.suffix()), 0, 0, PactArt.W, PactArt.H, 1152, 696);
        g.setColor(1f, 1f, 1f, 1f);
        g.enableScissor((int) Math.floor(ox + 40 * sc), (int) Math.floor(oy + 22 * sc), (int) Math.ceil(ox + 344 * sc), (int) Math.ceil(oy + 212 * sc));   // nothing outside the open book
        boolean signed = !d.getString("status").equals("OPEN");
        PactArt.centered(g, font, font.plainSubstrByWidth(d.getString("title"), 120), 110, 29, red, skin.ultimate());
        PactArt.centered(g, font, "a deal of " + d.getString("maker"), 110, 42, ink, skin.ultimate());
        g.fill(46, 52, 174, 53, skin.trim());
        PactArt.text(g, font, "You give", 48, 59, ink, skin.ultimate());
        lines(g, String.join(", ", list(d, "gives")).isEmpty() ? "nothing" : String.join(", ", list(d, "gives")), 48, 71, 126, 2, ink, 9);
        PactArt.text(g, font, "You get", 48, 90, ink, skin.ultimate());
        lines(g, String.join(", ", list(d, "gets")).isEmpty() ? "nothing" : String.join(", ", list(d, "gets")), 48, 102, 126, 2, ink, 9);
        g.fill(46, 114, 174, 115, skin.trim());
        boolean badDeal = d.getBoolean("red");
        PactArt.centered(g, font, badDeal ? "You are being robbed!" : "A fair deal.", 110, 121, badDeal ? red : ink, skin.ultimate());
        PactArt.scale(g, skin, 79, 133, 62, badDeal ? -1 : -0.2, ticks);
        PactArt.centered(g, font, "1 of 2", 110, 200, skin.soft(), false);
        // right page
        PactArt.text(g, font, "Rules", 212, 29, ink, skin.ultimate());
        List<String> rules = list(d, "rules");
        for (int i = 0; i < Math.min(3, rules.size()); i++) PactArt.text(g, font, font.plainSubstrByWidth(rules.get(i), 126), 212, 41 + i * 11, ink, skin.ultimate());
        g.fill(210, 77, 338, 78, skin.trim());
        PactArt.text(g, font, "Small print", 212, 82, ink, skin.ultimate());
        String print = d.getString("print");
        String small = (print.isEmpty() ? "" : print + " ") + "If you break this deal, the maker keeps what you gave" + (d.getDouble("makerDebt") > 0 ? "" : "") + " and you owe a debt. First: one warning and 5 minutes.";
        lines(g, small, 212, 93, 126, 3, ink, 9);
        g.fill(210, 124, 338, 125, skin.trim());
        PactArt.text(g, font, "Signed by", 212, 128, skin.soft(), false);
        String name = signed ? d.getString("target") : d.getString("you");
        g.pose().pushPose();
        g.pose().translate(213, 137, 0);
        float sz = name.length() > 18 ? 1.0f : name.length() > 12 ? 1.3f : 1.7f;
        g.pose().scale(sz, sz, 1f);
        g.drawString(font, name, 0, 0, ink, false);
        g.pose().popPose();
        g.fill(210, 153, 290, 154, skin.soft());
        boolean canSign = d.getBoolean("canSign");
        if (signed) {
            PactArt.stamp(g, skin, 322, 176, ticks);
            PactArt.text(g, font, d.getString("status").equals("RUNNING") ? "Signed. The goods have changed hands." : "This deal is " + d.getString("status").toLowerCase() + ".", 212, 190, ink, skin.ultimate());
        } else if (canSign) {
            boolean ready = System.currentTimeMillis() - opened > 500;
            UUID id = d.getUUID("id");
            button(g, 210, 164, 282, 184, "Sign", skin.ultimate() ? 0xFFC4182C : 0xFFB01A22, ready, () -> { if (badDeal && !think) think = true; else send("sign", id, badDeal); });
            button(g, 288, 166, 338, 182, "Refuse", skin.button(), true, () -> send("refuse", id, false));
            PactArt.text(g, font, "Your name is written in for you.", 212, 190, skin.soft(), false);
        } else PactArt.text(g, font, d.getBoolean("mine") ? "Your own book. Hand it to somebody." : "This book is not for you to sign.", 212, 170, skin.soft(), false);
        PactArt.centered(g, font, "2 of 2", 274, 200, skin.soft(), false);
        g.disableScissor();
        if (skin.ultimate()) {
            long t = ticks;
            for (int x : new int[]{22, PactArt.W - 22}) for (int y : new int[]{16, PactArt.H - 15}) PactArt.strip(g, PactArt.tex("demon"), x - 20, y - 20, 40, 120, PactArt.frame(t));
            double dx = mxL - 192, dy = myL - 20, l = Math.max(1.0, Math.hypot(dx, dy)), k = Math.min(1.0, l / 60.0);
            PactArt.eye(g, 192, 20, dx / l * k, dy / l * k, System.currentTimeMillis() / 100 % 60 == 0);
        }
        if (think) thinkPage(g);
        long since = System.currentTimeMillis() - PactClient.toastAt;
        if (since < 4000 && !PactClient.toast.isEmpty()) {
            int w = font.width(PactClient.toast) + 12;
            PactArt.raised(g, PactArt.W / 2 - w / 2, 206, PactArt.W / 2 + w / 2, 220, 0xFF7A3A22, false);
            PactArt.centered(g, font, PactClient.toast, PactArt.W / 2, 210, 0xFFFFF0D8, false);
        }
        g.pose().popPose();
    }

    /** The page that comes first on a very bad deal: it names the worst loss, and Sign has to be pressed again. */
    private void thinkPage(GuiGraphics g) {
        hits.clear();
        g.fill(0, 0, PactArt.W, PactArt.H, 0xCC000000);
        PactArt.raised(g, 70, 60, 314, 170, skin.ultimate() ? 0xFF3A0A14 : 0xFF6A4524, false);
        PactArt.centered(g, font, "Think again.", PactArt.W / 2, 70, 0xFFFF8A80, false);
        String worst = d.getString("worst");
        lines(g, "This is a very bad deal for you. The worst of it: you lose " + (worst.isEmpty() ? "much more than you get" : worst) + ".", 82, 88, 220, 4, 0xFFFFF0D8, 10);
        UUID id = d.getUUID("id");
        button(g, 90, 140, 190, 158, "Sign anyway", 0xFFB01A22, true, () -> send("sign", id, true));
        button(g, 200, 140, 294, 158, "Back", skin.button(), true, () -> think = false);
    }

    private void send(String op, UUID id, boolean twice) {
        CompoundTag t = new CompoundTag();
        t.putString("op", op); t.putUUID("deal", id); t.putBoolean("twice", twice);
        PactClient.send(t);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        double lx = (mx - ox) / sc, ly = (my - oy) / sc;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Object[] h = hits.get(i);
            if (lx >= (int) h[0] && lx < (int) h[0] + (int) h[2] && ly >= (int) h[1] && ly < (int) h[1] + (int) h[3]) { ((Runnable) h[4]).run(); return true; }
        }
        return true;
    }
}
