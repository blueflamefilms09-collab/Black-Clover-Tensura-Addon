package com.newuniverse.nusmp.shishou.system;

import com.newuniverse.nusmp.shishou.ShishouModes;
import com.newuniverse.nusmp.shishou.ShishouSkill;

import java.util.ArrayList;
import java.util.List;

/**
 * Why (owner, lane shinso-ui, items 2 and 4): the one list behind the merged "Sword skills" window. Every skill the Shinso System and the sword have is ONE entry (a System skill you buy, a cast you use, a sword ability, the
 * node that opens a sword mode), grouped in sections: System, Telekinesis, Sensory, Defence (the owner's "difference"), Offence, Storage, Magic, Counsel, Akashic, Borrowed. The window shows 45 slots (9 x 5) and scrolls by a
 * row when there are more, so no slot is ever empty. Pure (no game classes), so a test pins that nothing is missing or listed twice. The client only reads it; the server decides everything.
 */
public final class SystemSkillCatalogue {
    private SystemSkillCatalogue() {}

    public enum Kind { NODE, CAST, MODE_NODE, SWORD }

    /** {@code ref}: the node ordinal (NODE, MODE_NODE), the cast ordinal (CAST) or the skill bit (SWORD); {@code section}: index into {@link #SECTIONS}. */
    public record Entry(Kind kind, int ref, int section, String name, String tag) {}

    public static final String[] SECTIONS = {"System", "Telekinesis", "Sensory", "Defence", "Offence", "Storage", "Magic", "Counsel", "Akashic", "Borrowed"};
    /** One colour per section (RGB), used for the slot borders. */
    public static final int[] COLOURS = {0xEFE589, 0x78DCF5, 0x7FE9C8, 0x7FA8FF, 0xFF8A7A, 0xC9A6FF, 0xFFB35C, 0xA8F0D0, 0xB8D4FF, 0xFFD98A};
    public static final int COLS = 9, ROWS = 5, SLOTS = COLS * ROWS;

    private static List<Entry> cache;

    public static synchronized List<Entry> all() {
        if (cache != null) return cache;
        List<Entry> out = new ArrayList<>();
        for (SystemRules.Node n : SystemRules.Node.values()) {
            if (n.ordinal() >= SystemRules.Node.SWORD_SENSORY.ordinal()) break;
            out.add(new Entry(Kind.NODE, n.ordinal(), 0, n.english, tag(n.english)));
        }
        for (SystemCastRules.Cast c : SystemCastRules.Cast.values()) if (!c.passive()) out.add(new Entry(Kind.CAST, c.ordinal(), 0, c.english, tag(c.english)));
        for (ShishouModes.Mode m : ShishouModes.Mode.values()) {
            int sec = sectionOf(m);
            SystemRules.Node node = SystemRules.nodeForMode(m.id());
            if (node != null) out.add(new Entry(Kind.MODE_NODE, node.ordinal(), sec, "Open " + m.english(), tag(m.english())));
            for (ShishouSkill s : m.skills()) out.add(new Entry(Kind.SWORD, s.bit(), sec, s.english(), tag(s.english())));
        }
        cache = List.copyOf(out);
        return cache;
    }

    /** The section of a sword mode (by its english name). */
    public static int sectionOf(ShishouModes.Mode m) {
        for (int i = 0; i < SECTIONS.length; i++) if (SECTIONS[i].equalsIgnoreCase(m.english())) return i;
        return 0;
    }

    /** Three capital letters for the slot: a one-word name gives its first three letters, a longer one its first word's first two and the last word's first. */
    public static String tag(String name) {
        List<String> words = new ArrayList<>();
        for (String w : name.replace("(", " ").replace(")", " ").replace("-", " ").split(" ")) {
            String t = w.replaceAll("[^A-Za-z]", "");
            if (!t.isEmpty() && !t.equalsIgnoreCase("and") && !t.equalsIgnoreCase("of") && !t.equalsIgnoreCase("the") && !t.equalsIgnoreCase("Open") && !t.equalsIgnoreCase("short")) words.add(t);
        }
        if (words.isEmpty()) return "???";
        String first = words.get(0).toUpperCase(java.util.Locale.ROOT);
        String out = words.size() == 1 ? first : first.substring(0, Math.min(2, first.length())) + words.get(words.size() - 1).substring(0, 1).toUpperCase(java.util.Locale.ROOT);
        while (out.length() < 3) out += 'X';
        return out.substring(0, 3);
    }

    /** Is the entry open: a node when owned; a cast when its node is owned; a sword ability when its mode is open (Telekinesis always) and the sword has the ability at this level / absorbed set. */
    public static boolean open(Entry e, long owned, int level, long learned) {
        return switch (e.kind) {
            case NODE, MODE_NODE -> (owned >>> e.ref & 1L) != 0L;
            case CAST -> (owned & SystemCastRules.Cast.byIndex(e.ref).node.bit()) != 0L;
            case SWORD -> {
                ShishouSkill s = ShishouSkill.byBit(e.ref);
                ShishouModes.Mode m = s == null ? null : ShishouModes.modeOf(s);
                SystemRules.Node node = m == null ? null : SystemRules.nodeForMode(m.id());
                yield s != null && (node == null || (owned & node.bit()) != 0L) && s.available(level, learned);
            }
        };
    }

    /** Rows needed for the list (at least the {@link #ROWS} shown). */
    public static int rows(int size) { return Math.max(ROWS, (size + COLS - 1) / COLS); }

    /** The largest scroll (in rows) for a list of {@code size} entries. */
    public static int maxScroll(int size) { return Math.max(0, rows(size) - ROWS); }
}
