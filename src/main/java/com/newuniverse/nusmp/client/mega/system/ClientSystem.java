package com.newuniverse.nusmp.client.mega.system;

import com.newuniverse.nusmp.labyrinth.mega.system.SystemNet;
import com.newuniverse.nusmp.labyrinth.mega.system.ToastKind;

import java.util.ArrayDeque;
import java.util.List;

/** The queue of pop-up lines waiting to be shown, written and read on the client thread. {@link #broken}: a draw failed, nothing is drawn until the server sends the next line. */
public final class ClientSystem {
    private ClientSystem() {}

    /** The most pop-up lines kept waiting. */
    public static final int MAX_TOASTS = 6;

    static boolean broken;

    /** One pop-up line waiting or showing: when it started (game time plus partial tick; NaN until first drawn), what it says (key and arguments) and what kind it is. */
    static final class Toast {
        final ToastKind kind;
        final String key;
        final List<String> args;
        float start = Float.NaN;
        /** The message in the player's language, resolved the first time the toast is drawn. */
        String message;

        Toast(ToastKind kind, String key, List<String> args) {
            this.kind = kind;
            this.key = key;
            this.args = args;
        }
    }

    static final ArrayDeque<Toast> TOASTS = new ArrayDeque<>();

    /** A pop-up line arrived; the oldest waiting line goes if too many are queued. */
    public static void pushToast(SystemNet.Toast p) {
        broken = false;
        while (TOASTS.size() >= MAX_TOASTS) TOASTS.pollFirst();
        TOASTS.addLast(new Toast(ToastKind.fromCode(p.kind()), p.key(), List.copyOf(p.args())));
    }

    /** Forgets everything (the player left the world). */
    public static void clear() {
        TOASTS.clear();
        broken = false;
    }
}
