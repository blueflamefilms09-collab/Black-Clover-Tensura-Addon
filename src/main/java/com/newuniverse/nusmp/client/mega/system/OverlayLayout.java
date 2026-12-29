package com.newuniverse.nusmp.client.mega.system;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

import static com.newuniverse.nusmp.client.mega.system.OverlayStyle.*;

/**
 * Why: the dungeon's pop-up lines as one pure function: what to say goes in, the list of marks to draw ({@link Op}) comes out, so the layout is unit tested. Each line slides in from the left,
 * types itself out and fades. The width of text comes in as a function (the font in the game). The window this class drew as well was removed in 7.90.0.
 */
public final class OverlayLayout {
    private final ToIntFunction<String> width;

    public OverlayLayout(ToIntFunction<String> width) { this.width = width; }

    /** A pop-up line: its tag ("[DUNGEON]"), its message, its kind code (see {@code ToastKind}) and its age in ticks. */
    public record ToastView(String prefix, String message, int kind, float age) {}

    // ================================================================ the toasts
    /**
     * The pop-up lines: each slides in from the left edge, types itself out, holds and fades. {@code x} and {@code y} are where the first one rests; the next
     * ones stack below it. At most {@link OverlayStyle#TOAST_MAX} are drawn.
     */
    public List<Op> toasts(List<ToastView> toasts, int x, int y) { return toasts(toasts, x, y, Integer.MAX_VALUE); }

    /** The line made to fit {@code room}: first without its tag, then cut with three dots. */
    private ToastView fit(ToastView t, int room) {
        int free = room - 2 * TOAST_PAD - 4;
        if (width.applyAsInt(t.prefix() + " " + t.message()) <= free) return t;
        String m = t.message();
        if (width.applyAsInt(" " + m) > free) {
            while (!m.isEmpty() && width.applyAsInt(" " + m + "...") > free) m = m.substring(0, m.length() - 1);
            m += "...";
        }
        return new ToastView("", m, t.kind(), t.age());
    }

    /** As above, but no line reaches past {@code maxX} (where the window begins). */
    public List<Op> toasts(List<ToastView> toasts, int x, int y, int maxX) {
        List<Op> out = new ArrayList<>(24);
        int row = 0;
        for (ToastView whole : toasts) {
            if (row >= TOAST_MAX) break;
            ToastView t = fit(whole, maxX - x);
            float alpha = ToastTimeline.alpha(t.age());
            if (alpha <= 0f) continue;
            String full = t.prefix() + " " + t.message();
            int bw = Math.max(TOAST_MIN_W, width.applyAsInt(full) + 2 * TOAST_PAD + 4);
            int bx = x - Math.round((1f - ToastTimeline.slide(t.age())) * (bw + x));
            int by = y + row * (TOAST_H + TOAST_GAP);
            int accent = toastAccent(t.kind());
            fill(out, bx, by, bx + bw, by + TOAST_H, TOAST_BG, 0.82f * alpha);
            fill(out, bx, by, bx + 2, by + TOAST_H, accent, alpha);
            fill(out, bx + 2, by, bx + bw, by + 1, accent, 0.35f * alpha);
            fill(out, bx + 2, by + TOAST_H - 1, bx + bw, by + TOAST_H, accent, 0.35f * alpha);
            int n = ToastTimeline.visibleChars(t.age(), full.length());
            int prefixLen = t.prefix().length() + 1;
            int tx = bx + TOAST_PAD, ty = by + (TOAST_H - TEXT_H) / 2;
            if (n > 0) text(out, tx, ty, t.prefix().substring(0, Math.min(n, t.prefix().length())), CYAN_BRIGHT, alpha, true);
            if (n > prefixLen) text(out, tx + width.applyAsInt(t.prefix() + " "), ty, t.message().substring(0, Math.min(n - prefixLen, t.message().length())), toastText(t.kind()), alpha, true);
            if (ToastTimeline.cursor(t.age(), full.length())) {
                int typed = n <= prefixLen ? width.applyAsInt(full.substring(0, Math.min(n, t.prefix().length()))) : width.applyAsInt(t.prefix() + " ") + width.applyAsInt(t.message().substring(0, Math.min(n - prefixLen, t.message().length())));
                fill(out, tx + typed + 2, ty, tx + typed + 6, ty + TEXT_H - 1, accent, alpha);
            }
            row++;
        }
        return out;
    }

    // ================================================================ helpers
    /** A rectangle at the given opacity; nothing at all when it would be invisible or empty. */
    private static void fill(List<Op> out, int x1, int y1, int x2, int y2, int rgb, float alpha) {
        int argb = OverlayMath.withAlpha(rgb, alpha);
        if (x2 > x1 && y2 > y1 && (argb >>> 24) > 0) out.add(new Op.Fill(x1, y1, x2, y2, argb));
    }

    /** A line of text at the given opacity; nothing when the game would draw it fully opaque by mistake (alpha under 8) or when it is empty. */
    private static void text(List<Op> out, int x, int y, String s, int rgb, float alpha, boolean shadow) {
        int argb = OverlayMath.withAlpha(rgb, alpha);
        if (s != null && !s.isEmpty() && OverlayMath.drawable(argb)) out.add(new Op.Text(x, y, s, argb, shadow));
    }
}
