package com.newuniverse.nusmp.client.relics.djinn.gui;

import com.newuniverse.nusmp.client.relics.djinn.DjinnClientState.Snap;
import com.newuniverse.nusmp.relics.djinn.Djinn;
import com.newuniverse.nusmp.relics.djinn.DjinnPhaseRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;

import java.util.EnumMap;
import java.util.Map;

/**
 * The game side of the active Djinn panel: turns the client's Djinn state into a {@link GuiState}, picks the cached {@link GuiTheme} of the Djinn
 * (every Djinn of the table gets one from its own row, so a Djinn added later needs no code here), tracks when the panel was first shown (the summon
 * intro) and hands everything to the pure {@link DjinnGuiPainter}. Called from {@code DjinnScreenFx.render} when the config style is NEW.
 * Nothing big is allocated per frame: the state, the canvas and the painter are reused.
 */
public final class DjinnGui {
    private DjinnGui() {}

    /** The id of the panel in the GUI Move and GUI Size registries. */
    public static final String MOVE_ID = "djinn_panel";

    private static final GuiState STATE = new GuiState();
    private static final DjinnGuiPainter PAINTER = new DjinnGuiPainter();
    private static final GfxCanvas CANVAS = new GfxCanvas();
    private static final Map<Djinn, GuiTheme[]> THEMES = new EnumMap<>(Djinn.class);

    private static boolean visible;
    private static Djinn shownDjinn;
    private static float introStart;
    private static String labelLang;

    private static int taken = GuiLayout.HOTBAR;

    private static float scale() { return GuiLayout.scale(Minecraft.getInstance().getWindow().getGuiScale()); }

    /** Before the item name and the messages above the hotbar are drawn: the panel takes its place on top of the status icons, and the game moves those texts above it. */
    public static void reserve(net.minecraft.client.gui.Gui gui) {
        taken = Math.max(gui.leftHeight, gui.rightHeight);
        if (DjinnGuiConfig.anchor() != GuiLayout.Anchor.BOTTOM_CENTER || com.newuniverse.nusmp.client.ui.move.GuiMove.hidden(MOVE_ID) || com.newuniverse.nusmp.client.ui.move.GuiMove.moved(MOVE_ID)) return;
        gui.leftHeight = gui.rightHeight = taken + GuiLayout.AIR + GuiLayout.height(scale()) + 1;
    }

    /** The panel is not on screen this frame: the next time it shows, the summon intro plays again. */
    public static void hide() { visible = false; }

    /** Logging out: forget everything about the screen. */
    public static void clear() {
        visible = false;
        shownDjinn = null;
        THEMES.clear();
        labelLang = null;
    }

    public static GuiTheme theme(Djinn d, boolean dark) {
        GuiTheme[] pair = THEMES.computeIfAbsent(d, k -> new GuiTheme[2]);
        int i = dark ? 1 : 0;
        if (pair[i] == null) pair[i] = GuiTheme.of(d, dark);
        return pair[i];
    }

    private static void refreshLabels(Minecraft mc) {
        String lang = mc.getLanguageManager().getSelected();
        if (lang.equals(labelLang)) return;
        labelLang = lang;
        PAINTER.setLabels(GuiLabels.from((key, fallback) -> I18n.exists(key) ? I18n.get(key) : fallback));
    }

    /**
     * @param gt      the game time of this frame, {@code partial} the partial tick
     */
    public static void render(GuiGraphics g, Minecraft mc, Snap s, Djinn d, long gt, float partial) {
        if (com.newuniverse.nusmp.client.ui.move.GuiMove.hidden(MOVE_ID)) return;                     // GUI Move: the player switched the panel off
        float now = gt + partial;
        if (!visible || shownDjinn != d) {
            visible = true;
            shownDjinn = d;
            introStart = now;
            STATE.key = com.newuniverse.nusmp.client.relics.djinn.DjinnKeys.UP.getTranslatedKeyMessage().getString();
        }
        refreshLabels(mc);
        GuiState st = STATE;
        st.phase = s.phase();
        st.prev = s.prev();
        st.phaseAge = now - s.since();
        float age = now - s.at();
        st.timeLeft = Math.max(0f, s.left() - age);
        st.timeMax = s.phase() >= 4 ? DjinnPhaseRules.EXTREME_CHARGE : s.phase() == 1 ? DjinnPhaseRules.LESSER_TICKS : DjinnPhaseRules.FULL_MAX_TICKS;
        st.magoi = s.magoi();
        st.assim = s.assim();
        st.trust = s.trust();
        st.lockLeft = Math.max(0f, s.lock() - age);
        st.lockMax = DjinnPhaseRules.LOCKOUT_MAX;
        st.coolLeft = Math.max(0f, s.cooldown() - age);
        st.coolMax = DjinnPhaseRules.EXTREME_COOLDOWN;
        st.dark = s.dark();
        st.lent = s.lent();
        st.unnamedBars = DjinnGuiConfig.style() == GuiStyle.UNNAMED_BARS;
        st.pulse = s.pulse(gt, partial);
        st.introAge = now - introStart;
        st.time = (gt % 1_000_000L) + partial;
        GuiLayout.Anchor anchor = DjinnGuiConfig.anchor();
        CANVAS.set(g, mc.font);
        float fit = scale();
        int ox = GuiLayout.originX(anchor, g.guiWidth(), g.guiHeight(), fit), oy = GuiLayout.originY(anchor, g.guiHeight(), fit, taken);
        // GUI Size: the panel grows from the bottom edge of where the anchor option put it (centre, left or right), so the anchor and its place are kept
        float fx = anchor == GuiLayout.Anchor.BOTTOM_LEFT || anchor == GuiLayout.Anchor.TOP_LEFT ? 0f : anchor == GuiLayout.Anchor.BOTTOM_RIGHT || anchor == GuiLayout.Anchor.TOP_RIGHT ? 1f : 0.5f;
        float fy = GuiLayout.top(anchor) ? 0f : 1f;
        // GUI Move: the panel can be dragged anywhere in edit mode (F9); not moved, it is drawn here as always and GUI Size grows it from this pivot; moved, it is drawn at the saved place
        boolean sized = com.newuniverse.nusmp.client.ui.move.GuiMove.begin(g, MOVE_ID, ox, oy, GuiLayout.width(fit), GuiLayout.height(fit), ox + GuiLayout.width(fit) * fx, oy + GuiLayout.height(fit) * fy);
        g.pose().pushPose();
        g.pose().translate(ox, oy, 0f);
        g.pose().scale(fit, fit, 1f);
        g.pose().translate(-ox, -oy, 0f);
        try {
            g.drawManaged(() -> PAINTER.paint(CANVAS, theme(d, st.dark), st, ox, oy));       // one batch: the hundreds of fills one by one cost a tenth of the frame
            if (st.phase == 1) com.newuniverse.nusmp.client.relics.djinn.tiny.TinyDjinnPortrait.draw(g, d, st.dark, ox + GuiLayout.MED_CX, oy + GuiLayout.MED_CY, st.time);   // 1.105.0: the tiny figure's head in the circle (the silhouette is the fallback)
        } finally {
            g.pose().popPose();
            com.newuniverse.nusmp.client.ui.move.GuiMove.end(g, sized);
        }
    }
}
