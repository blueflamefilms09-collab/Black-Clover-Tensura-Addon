package com.newuniverse.nusmp.client.pact;

import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/**
 * The Storage button of Silver Tongue, Mephisto and Client Under Contract (owner): there is no item storage any more. A vault wheel is shown; the player turns it once round (drag it with the mouse, or press A / D or
 * the arrow keys) with a ticking sound, and the door opens with a clunk. Behind it every contract the player is a party to is a small vault of its own, four to a screen, with the deal's name, the other player's name and
 * the state; a click reads that contract. With no contracts there are no vaults; each deal brings one. Pure drawing and asking: the data is the contract list the server already sends ({@code op list}), nothing is
 * decided here and no packet is new. Cost: a few hundred fills per frame (discs by scan line), no allocation per frame beyond the text splits of at most four cards. Not seen in a running game by its author.
 */
public class PactVaultScreen extends Screen {
    private static final int W = PactArt.W, H = PactArt.H, CX = 192, CY = 116, R = 50, PER = 4;
    private final boolean ultimate;
    private final PactArt.Skin skin;
    private float sc = 1f, ox, oy;
    private double mxL, myL;
    private double angle, progress, lastAng;
    private boolean dragging;
    private int ticked;
    private long openedAt = -1L;
    private int page;
    private final List<Object[]> hits = new ArrayList<>();

    public PactVaultScreen(boolean ultimate) {
        super(Component.literal("Vault of Contracts"));
        this.ultimate = ultimate;
        this.skin = PactArt.skin(ultimate);
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) { }

    @Override
    protected void init() { PactClient.ask("list"); }

    private ListTag deals() { return PactClient.list.getList("deals", Tag.TAG_COMPOUND); }

    // ------------------------------------------------------------------ drawing helpers

    private static void disc(GuiGraphics g, int cx, int cy, int r, int col) {
        for (int dy = -r; dy <= r; dy++) {
            int half = (int) Math.round(Math.sqrt((double) r * r - (double) dy * dy));
            g.fill(cx - half, cy + dy, cx + half, cy + dy + 1, col);
        }
    }

    /** The wheel: steel rim, dark face, six spokes with knobs that turn with {@code deg}, a gold hub. */
    private void wheel(GuiGraphics g, int cx, int cy, int r, double deg, boolean small) {
        int steel = ultimate ? 0xFF7A2430 : 0xFF8B95A3, face = ultimate ? 0xFF2A0A12 : 0xFF2B323A, gold = ultimate ? 0xFFC4182C : 0xFFD6A83E;
        disc(g, cx, cy, r + 2, 0xFF14171B);
        disc(g, cx, cy, r, steel);
        disc(g, cx, cy, r - 3, 0xFF4A535F);
        disc(g, cx, cy, r - 5, face);
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().mulPose(Axis.ZP.rotationDegrees((float) deg));
        int sw = small ? 1 : 2, kn = small ? 2 : 4;
        for (int k = 0; k < 6; k++) {
            g.pose().pushPose();
            g.pose().mulPose(Axis.ZP.rotationDegrees(k * 60f));
            g.fill(-sw, -(r - 4), sw + 1, 0, steel);
            g.fill(-kn, -(r - 2), kn + 1, -(r - 2) + kn * 2 - 1, gold);
            g.pose().popPose();
        }
        g.pose().popPose();
        disc(g, cx, cy, small ? 4 : 9, 0xFF14171B);
        disc(g, cx, cy, small ? 3 : 7, gold);
        disc(g, cx, cy, small ? 1 : 3, PactArt.lighten(gold, 50));
    }

    private boolean button(GuiGraphics g, int x, int y, int x2, int y2, String label, boolean enabled, Runnable r) {
        boolean hot = enabled && mxL >= x && mxL < x2 && myL >= y && myL < y2;
        int fill = ultimate ? 0xFF6A1A26 : 0xFF4A5662;
        PactArt.raised(g, x, y, x2, y2, enabled ? (hot ? PactArt.lighten(fill, 24) : fill) : 0xFF3A3F46, false);
        PactArt.centered(g, font, label, (x + x2) / 2, y + (y2 - y - 8) / 2, enabled ? 0xFFF2F4F8 : 0xFF8A9098, false);
        if (enabled && r != null) hits.add(new Object[]{x, y, x2 - x, y2 - y, r});
        return hot;
    }

    private static void play(SoundEvent s, float pitch, float vol) {
        try { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s, pitch, vol)); } catch (RuntimeException ignored) { /* a sound that cannot play must never close the screen */ }
    }

    // ------------------------------------------------------------------ render

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        g.fill(0, 0, width, height, ultimate ? 0xE0060208 : 0xD00A0D12);
        sc = Math.min(2.5f, Math.min((width - 4) / (float) W, (height - 4) / (float) H));
        ox = (width - W * sc) / 2f; oy = (height - H * sc) / 2f;
        mxL = (mx - ox) / sc; myL = (my - oy) / sc;
        hits.clear();
        long now = System.currentTimeMillis();
        long ticks = Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime();
        g.pose().pushPose();
        g.pose().translate(ox, oy, 0);
        g.pose().scale(sc, sc, 1f);
        PactArt.raised(g, 14, 8, W - 14, H - 8, ultimate ? 0xFF2A1218 : 0xFF3A424C, false);
        for (int x : new int[]{22, W - 24}) for (int y : new int[]{16, H - 18}) { disc(g, x + 1, y + 1, 3, 0xFF14171B); disc(g, x, y, 3, 0xFFB8C0CC); }
        PactArt.centered(g, font, "Vault of Contracts", W / 2, 14, 0xFFF2F4F8, false);
        if (openedAt < 0) lockedView(g, now);
        else {
            double t = Math.min(1.0, (now - openedAt) / 450.0);
            if (t < 1.0) {                                                   // the door swings away: the wheel shrinks and fades while the vaults come in
                int r = Math.max(2, (int) (R * (1.0 - t)));
                wheel(g, CX, CY, r, angle + t * 90.0, false);
            }
            if (t > 0.35) vaults(g, ticks, (float) Math.min(1.0, (t - 0.35) / 0.65));
        }
        long since = now - PactClient.toastAt;
        if (since < 4000 && !PactClient.toast.isEmpty()) {
            int w = font.width(PactClient.toast) + 12;
            PactArt.raised(g, W / 2 - w / 2, 206, W / 2 + w / 2, 220, 0xFF7A3A22, false);
            PactArt.centered(g, font, PactClient.toast, W / 2, 210, 0xFFFFF0D8, false);
        }
        g.pose().popPose();
    }

    private void lockedView(GuiGraphics g, long now) {
        wheel(g, CX, CY, R, angle, false);
        int n = deals().size();
        PactArt.centered(g, font, "Turn the wheel to open it", W / 2, 34, 0xFFC8D0DC, false);
        PactArt.centered(g, font, "Drag it with the mouse, or press A and D", W / 2, 46, 0xFF8C96A4, false);
        int bx = CX - 60, by = 182;
        g.fill(bx - 1, by - 1, bx + 121, by + 7, 0xFF14171B);
        g.fill(bx, by, bx + (int) (120 * Math.min(1.0, progress / 360.0)), by + 6, ultimate ? 0xFFC4182C : 0xFFD6A83E);
        PactArt.centered(g, font, n == 0 ? "No contracts yet: each deal you sign adds a vault." : n + (n == 1 ? " contract is" : " contracts are") + " locked inside.", W / 2, 194, 0xFFC8D0DC, false);
        button(g, W - 78, 200, W - 24, 216, "Close", true, this::onClose);
    }

    private void vaults(GuiGraphics g, long ticks, float fade) {
        ListTag all = deals();
        int n = all.size(), pages = Math.max(1, (n + PER - 1) / PER);
        page = Math.max(0, Math.min(page, pages - 1));
        PactArt.centered(g, font, n == 0 ? "The vaults are empty" : n + (n == 1 ? " contract" : " contracts"), W / 2, 28, 0xFF8C96A4, false);
        for (int i = 0; i < PER; i++) {
            int x = i % 2 == 0 ? 30 : 198, y = i < 2 ? 42 : 122, w = 156, h = 76;
            int idx = page * PER + i;
            if (idx >= n) {                                                  // a vault that is not there yet
                g.fill(x, y, x + w, y + h, 0x330A0D12);
                g.renderOutline(x, y, w, h, 0x55606A78);
                PactArt.centered(g, font, "Empty", x + w / 2, y + h / 2 - 4, 0x66808A98, false);
                continue;
            }
            CompoundTag c = all.getCompound(idx);
            boolean hot = mxL >= x && mxL < x + w && myL >= y && myL < y + h;
            int fill = ultimate ? 0xFF3A1620 : 0xFF48515C;
            PactArt.raised(g, x, y, x + w, y + h, hot ? PactArt.lighten(fill, 14) : fill, false);
            String st = c.getString("status");
            boolean live = st.equals("RUNNING");
            wheel(g, x + 25, y + h / 2, 18, live ? ticks * 3.0 : 20.0 + idx * 40.0, true);
            String title = c.getString("title").isBlank() ? c.getString("text") : c.getString("title");
            PactArt.text(g, font, "Contract for", x + 50, y + 8, 0xFF9AA4B2, false);
            List<FormattedCharSequence> ls = font.split(Component.literal(title), w - 58);
            for (int k = 0; k < Math.min(2, ls.size()); k++) g.drawString(font, ls.get(k), x + 50, y + 20 + k * 10, 0xFFF2F4F8, false);
            String other = c.getString("other");
            PactArt.text(g, font, font.plainSubstrByWidth("with " + other, w - 58), x + 50, y + 44, 0xFFC8D0DC, false);
            int col = switch (st) { case "RUNNING" -> 0xFFE6C050; case "OPEN" -> 0xFF9AB4D8; case "KEPT", "DONE" -> 0xFF7CD08A; case "BROKEN", "FAULT" -> 0xFFF07A7A; default -> 0xFF9AA4B2; };
            PactArt.text(g, font, label(st), x + 50, y + 60, col, false);
            PactArt.text(g, font, "#" + c.getString("no"), x + w - 6 - font.width("#" + c.getString("no")), y + 60, 0xFF8C96A4, false);
            java.util.UUID id = c.hasUUID("id") ? c.getUUID("id") : null;
            if (id != null) hits.add(new Object[]{x, y, w, h, (Runnable) () -> { play(SoundEvents.UI_BUTTON_CLICK.value(), 1f, 0.5f); CompoundTag t = new CompoundTag(); t.putString("op", "book"); t.putUUID("deal", id); PactClient.send(t); }});
        }
        button(g, 130, 200, 154, 216, "<", page > 0, () -> { page--; play(SoundEvents.BOOK_PAGE_TURN, 1f, 0.6f); });
        PactArt.centered(g, font, "Page " + (page + 1) + " / " + pages, W / 2, 204, 0xFFC8D0DC, false);
        button(g, 230, 200, 254, 216, ">", page < pages - 1, () -> { page++; play(SoundEvents.BOOK_PAGE_TURN, 1f, 0.6f); });
        button(g, W - 78, 200, W - 24, 216, "Close", true, this::onClose);
    }

    private static String label(String st) {
        return switch (st) { case "RUNNING" -> "In force"; case "OPEN" -> "Waiting to be signed"; case "KEPT", "DONE" -> "Kept"; case "BROKEN", "FAULT" -> "Broken"; case "ENDED" -> "Ended"; default -> st.isEmpty() ? "" : st.charAt(0) + st.substring(1).toLowerCase(); };
    }

    // ------------------------------------------------------------------ turning

    private void turned(double deg) {
        if (openedAt >= 0) return;
        angle += deg;
        progress += Math.abs(deg);
        int step = (int) (progress / 30.0);
        while (ticked < Math.min(12, step)) { play(SoundEvents.LEVER_CLICK, 0.55f + 0.04f * ticked, 0.7f); ticked++; }
        if (progress >= 360.0) {
            openedAt = System.currentTimeMillis();
            play(SoundEvents.IRON_DOOR_OPEN, 0.7f, 0.8f);
            play(SoundEvents.CHAIN_BREAK, 0.8f, 0.7f);
            PactClient.ask("list");
        }
    }

    private double angleTo(double lx, double ly) { return Math.toDegrees(Math.atan2(ly - CY, lx - CX)); }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        double lx = (mx - ox) / sc, ly = (my - oy) / sc;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Object[] h = hits.get(i);
            if (lx >= (int) h[0] && lx < (int) h[0] + (int) h[2] && ly >= (int) h[1] && ly < (int) h[1] + (int) h[3]) { ((Runnable) h[4]).run(); return true; }
        }
        if (openedAt < 0 && Math.hypot(lx - CX, ly - CY) <= R + 12) { dragging = true; lastAng = angleTo(lx, ly); }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (!dragging || openedAt >= 0) return super.mouseDragged(mx, my, button, dx, dy);
        double a = angleTo((mx - ox) / sc, (my - oy) / sc), d = a - lastAng;
        while (d > 180.0) d -= 360.0;
        while (d < -180.0) d += 360.0;
        lastAng = a;
        turned(d);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) { dragging = false; return super.mouseReleased(mx, my, button); }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (openedAt < 0) {
            if (key == 65 || key == 263) { turned(-15.0); return true; }      // A, left arrow
            if (key == 68 || key == 262) { turned(15.0); return true; }       // D, right arrow
        } else {
            if (key == 262 && page < Integer.MAX_VALUE) { page++; return true; }
            if (key == 263 && page > 0) { page--; return true; }
        }
        return super.keyPressed(key, scan, mods);
    }
}
