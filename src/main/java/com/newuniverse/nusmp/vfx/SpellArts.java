package com.newuniverse.nusmp.vfx;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

/**
 * Which effects of a page are drawn as that spell's own art ({@code assets/anime_multiverse/spell_arts.txt}, read once on both sides, so no page needs code for it).
 * <pre>@ fire book_fire            the drawings (client: MagicArts) and the book they belong to
 * calderos FLAMEFX_ZONE=hide FLAMEFX_BURST=hide +zone@18*2.5:40</pre>
 * {@code SHAPE=part[*scale][:ticks][!]}: this effect is drawn as cast, zone, front (a zone or burst turned to where the caster looks: front, frontburst), burst, or hidden; {@code *} times the power it is sent with,
 * {@code :} other ticks, {@code !} only the first of the cast, the rest is hidden. {@code +part[@blocks][*power][:ticks]}: one effect more, sent when the page is cast; a cast flies that far from the eye,
 * a zone or burst stands where the caster looks, at most that far away; without {@code @} it follows the caster.
 * An effect that is not named keeps its look; {@code visual.flowingMagic} off = every old look is back. Looks only: damage and timing stay.
 */
public final class SpellArts {
    private SpellArts() {}

    /** How one effect is drawn: {@code part} of {@link SpellLooks}, with {@link SpellLooks#FRONT} if it is turned. {@code blocks} < 0 = it follows the caster. */
    public record Use(int part, float scale, int ticks, boolean once, float blocks) {}
    /** One page: {@code uses} by the ordinal of the shape (null = left alone), {@code more} = sent in addition. */
    public record Row(String art, String book, String page, Use[] uses, List<Use> more) {}
    /** One cast of a page, for as long as anything of it still runs. */
    public static final class Cast {
        final int row; final float yaw; final java.util.BitSet sent = new java.util.BitSet();
        Cast(int row, float yaw) { this.row = row; this.yaw = yaw; }
    }

    public static final List<Row> ROWS = read();
    private static final Map<String, Integer> BY_PAGE = new HashMap<>();
    static { for (int i = 0; i < ROWS.size(); i++) BY_PAGE.put(ROWS.get(i).book + "/" + ROWS.get(i).page, i); }

    /** The cast whose page (or whose bolt, field or delayed blow) runs right now, or null. Server thread only. */
    private static Cast now;

    public static Cast now() { return now; }

    /** A cast of this page by somebody who looks along {@code yaw}, or null if it has no drawing of its own. */
    public static Cast of(String book, String page, float yaw) { Integer row = BY_PAGE.get(book + "/" + page); return row == null ? null : new Cast(row, yaw); }

    public static boolean during(Cast cast, BooleanSupplier spell) {
        Cast was = now;
        now = cast;
        try { return spell.getAsBoolean(); } finally { now = was; }
    }

    /** What runs later belongs to the page that is cast now. */
    public static Runnable kept(Runnable run) {
        Cast cast = now;
        return cast == null ? run : () -> during(cast, () -> { run.run(); return true; });
    }

    /** The seed of an effect sent now: tagged with the spell that sends it, or as it was. */
    static long seed(int shape, long seed) {
        if (now == null || SpellLooks.look(seed) >= 0) return seed;
        Use u = ROWS.get(now.row).uses[shape];
        if (u == null) return seed;
        boolean again = u.once && now.sent.get(shape);
        now.sent.set(shape);
        return tag(now, again ? SpellLooks.HIDE : u.part, seed);
    }

    static long tag(Cast c, int part, long random) { return SpellLooks.tag(SpellLooks.COUNT + c.row, part, SpellLooks.turned(c.yaw, random)); }

    private static Use use(String s) {
        boolean once = s.endsWith("!");
        String[] w = (once ? s.substring(0, s.length() - 1) : s).split("(?=[@*:])");
        float scale = 1, blocks = -1; int ticks = 0;
        for (int i = 1; i < w.length; i++) {
            float v = Float.parseFloat(w[i].substring(1));
            switch (w[i].charAt(0)) { case '*' -> scale = v; case '@' -> blocks = v; default -> ticks = (int) v; }
        }
        int part = switch (w[0]) {
            case "cast" -> SpellLooks.CAST; case "zone" -> SpellLooks.ZONE; case "burst" -> SpellLooks.BURST; case "hide" -> SpellLooks.HIDE;
            case "front" -> SpellLooks.ZONE | SpellLooks.FRONT; case "frontburst" -> SpellLooks.BURST | SpellLooks.FRONT; default -> throw new IllegalArgumentException(s);
        };
        return new Use(part, scale, ticks, once, blocks);
    }

    private static List<Row> read() {
        List<Row> rows = new ArrayList<>();
        try (var in = new BufferedReader(new InputStreamReader(SpellArts.class.getResourceAsStream("/assets/anime_multiverse/spell_arts.txt"), StandardCharsets.UTF_8))) {
            String art = "", book = "";
            for (String line : in.lines().toList()) {
                String[] w = line.strip().split("\\s+");
                if (w[0].isEmpty() || w[0].startsWith("#")) continue;
                if (w[0].equals("@")) { art = w[1]; book = w[2]; continue; }
                Use[] uses = new Use[VfxShape.values().length];
                List<Use> more = new ArrayList<>();
                for (int i = 1; i < w.length; i++) {
                    if (w[i].startsWith("+")) { more.add(use(w[i].substring(1))); continue; }
                    int eq = w[i].indexOf('=');
                    uses[VfxShape.valueOf(w[i].substring(0, eq)).ordinal()] = use(w[i].substring(eq + 1));
                }
                rows.add(new Row(art, book, w[0], uses, List.copyOf(more)));
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(SpellArts.class).error("spell_arts.txt could not be read, the spells keep their shared looks", e);
            return List.of();
        }
        return List.copyOf(rows);
    }
}
