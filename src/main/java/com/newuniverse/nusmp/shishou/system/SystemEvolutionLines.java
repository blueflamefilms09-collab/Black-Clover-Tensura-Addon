package com.newuniverse.nusmp.shishou.system;

import java.util.ArrayList;
import java.util.List;

/**
 * Why (owner, lane shinso-ui, item 6): the Evolve window is no shop. A skill of the System is a LINE of forms: a base skill that evolves into its next form (Parallel Thought into High-Speed Thought, Doppelganger Creation into
 * Complex Doppelganger SP, Space-Time Magic into Finishing Flash); a skill with no further form is a line of one (it is awakened once). This file is the table of the lines, built from the nodes' own prerequisites (so it cannot drift:
 * a test pins that every System skill is in exactly one line and every prerequisite is the previous form), and the texts the window shows: the requirement and the result of the next step. Pure, no game classes.
 */
public final class SystemEvolutionLines {
    private SystemEvolutionLines() {}

    /** One line: its name and its forms in order (one or two). */
    public record Line(String name, List<SystemRules.Node> forms) {
        public SystemRules.Node form(int i) { return forms.get(i); }
        public int size() { return forms.size(); }
    }

    private static List<Line> cache;

    /** The lines in the order the window lists them: every System skill (the nodes before the sword's own) exactly once. */
    public static synchronized List<Line> lines() {
        if (cache != null) return cache;
        List<Line> out = new ArrayList<>();
        boolean[] used = new boolean[SystemRules.Node.SWORD_SENSORY.ordinal()];
        for (SystemRules.Node n : SystemRules.Node.values()) {
            if (n.ordinal() >= used.length || used[n.ordinal()] || n.requires >= 0) continue;           // a line starts at a skill that needs nothing first
            List<SystemRules.Node> forms = new ArrayList<>();
            forms.add(n);
            used[n.ordinal()] = true;
            for (SystemRules.Node m : SystemRules.Node.values()) if (m.ordinal() < used.length && m.requires == n.ordinal() && !used[m.ordinal()]) { forms.add(m); used[m.ordinal()] = true; }
            out.add(new Line(n.english, List.copyOf(forms)));
        }
        cache = List.copyOf(out);
        return cache;
    }

    /** The index of the form the next step reaches (the first form not owned), or -1 when the whole line is owned. */
    public static int nextForm(Line l, long owned) {
        for (int i = 0; i < l.size(); i++) if ((owned & l.form(i).bit()) == 0L) return i;
        return -1;
    }

    /** Why the next step cannot be taken now, or null when it can: the earlier form is missing, or the points are not enough. */
    public static String blocked(Line l, long owned, int points) {
        int i = nextForm(l, owned);
        if (i < 0) return "Fully evolved.";
        SystemRules.Node n = l.form(i);
        if (n.requires >= 0 && (owned & (1L << n.requires)) == 0L) return "Needs " + SystemRules.Node.byOrdinal(n.requires).english + " first.";
        if (points < n.cost) return "Needs " + n.cost + " Evolution points (you have " + points + ").";
        return null;
    }

    /** The step as the window words it: "Evolve" from the first form to the second, "Awaken" for a first form. */
    public static String verb(Line l, int formIndex) { return formIndex == 0 ? "Awaken" : "Evolve"; }

    /** What a form gives: the casts that need it, then its own blurb (one short line each; the window cuts to its width). */
    public static String result(SystemRules.Node n) {
        StringBuilder b = new StringBuilder();
        for (SystemCastRules.Cast c : SystemCastRules.Cast.values()) if (c.node == n) b.append(b.length() == 0 ? "Unlocks " : ", ").append(c.english);
        if (b.length() == 0) b.append("Passive");
        return b + ". " + n.blurb;
    }
}
