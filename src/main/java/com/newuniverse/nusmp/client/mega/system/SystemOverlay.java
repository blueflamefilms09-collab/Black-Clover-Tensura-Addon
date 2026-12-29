package com.newuniverse.nusmp.client.mega.system;

import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.labyrinth.Labyrinth;
import com.newuniverse.nusmp.labyrinth.mega.system.SystemText;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Why: the game side of the dungeon's pop-up lines (a wave, a lock, a rift, a shadow): a GUI layer that hands the waiting lines to the pure {@link OverlayLayout} and replays its marks (fills and
 * the default font). A draw that fails switches the lines off until the server sends the next one, with one log line instead of one per frame.
 */
public final class SystemOverlay {
    private SystemOverlay() {}

    private static final Logger LOG = LogUtils.getLogger();
    private static OverlayLayout layout;
    private static Font layoutFont;

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (ClientSystem.broken || ClientSystem.TOASTS.isEmpty() || !SystemClientConfig.toasts()) return;
        if (mc.screen != null || mc.player == null || mc.level == null || mc.options.hideGui || !Labyrinth.inMega(mc.level) && !Labyrinth.inSanctuary(mc.level)) return;
        float scale = com.newuniverse.nusmp.client.ui.GuiScale.hud("system_hud");
        g.pose().pushPose();
        try {
            g.pose().scale(scale, scale, 1.0f);
            if (layout == null || layoutFont != mc.font) {
                layout = new OverlayLayout(mc.font::width);
                layoutFont = mc.font;
            }
            int top = Math.max(OverlayStyle.MARGIN + 2, Math.round(72 / scale));       // never over Tensura's bars, which are 67 pixels high at the top left
            replay(g, mc.font, layout.toasts(toastViews(mc.level.getGameTime() + delta.getGameTimeDeltaPartialTick(false)), OverlayStyle.MARGIN, top));
        } catch (RuntimeException | LinkageError e) {
            ClientSystem.broken = true;
            LOG.warn("[anime_multiverse] The dungeon's pop-up lines failed to draw and are switched off until the server sends the next one", e);
        } finally {
            g.pose().popPose();
        }
    }

    /** The marks, in order, on the graphics. */
    private static void replay(GuiGraphics g, Font font, List<Op> ops) {
        for (Op op : ops) {
            switch (op) {
                case Op.Fill f -> g.fill(f.x1(), f.y1(), f.x2(), f.y2(), f.argb());
                case Op.Gradient gr -> g.fillGradient(gr.x1(), gr.y1(), gr.x2(), gr.y2(), gr.top(), gr.bottom());
                case Op.Text t -> g.drawString(font, t.text(), t.x(), t.y(), t.argb(), t.shadow());
            }
        }
    }

    private static String tr(String key, Object... args) { return Component.translatableWithFallback(key, SystemText.english(key), args).getString(); }

    /** The first few pop-up lines with their ages; a line starts its life the first time it is drawn, and a line that has lived out its time is dropped. */
    private static List<OverlayLayout.ToastView> toastViews(float time) {
        List<OverlayLayout.ToastView> out = new ArrayList<>(OverlayStyle.TOAST_MAX);
        String tag = tr(SystemText.TAG);
        Iterator<ClientSystem.Toast> it = ClientSystem.TOASTS.iterator();
        int shown = 0;
        while (it.hasNext() && shown < OverlayStyle.TOAST_MAX) {
            ClientSystem.Toast t = it.next();
            if (Float.isNaN(t.start)) t.start = time;
            float age = time - t.start;
            if (ToastTimeline.done(age)) {
                it.remove();
                continue;
            }
            if (t.message == null) t.message = message(t);
            out.add(new OverlayLayout.ToastView(tag, t.message, t.kind.code(), age));
            shown++;
        }
        return out;
    }

    /** A toast's message: its key with the arguments in; an argument that starts with "@" is a lang key (an entity name), and names are shown in capitals like the rest. */
    private static String message(ClientSystem.Toast t) {
        Object[] args = new Object[t.args.size()];
        for (int i = 0; i < args.length; i++) {
            String a = t.args.get(i);
            args[i] = a.startsWith("@") ? Component.translatable(a.substring(1)).getString().toUpperCase(Locale.ROOT) : a;
        }
        return tr(t.key, args);
    }
}
