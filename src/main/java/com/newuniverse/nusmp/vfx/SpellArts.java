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
 * calderos FLAMEFX_PILLAR=burst*1.5 FIRE_RING=hide</pre>
 * An effect that is not named keeps its look; {@code visual.flowingMagic} off = every old look is back. Looks only: damage, timing and the number of packets stay.
 */
public final class SpellArts {
    private SpellArts() {}

    /** One page: {@code parts} = for each shape the part + 1 ({@link SpellLooks#CAST} ...), 0 = left alone; {@code scale} = times the power it is sent with. */
    public record Row(String art, String book, String page, byte[] parts, float[] scale) {}

    public static final List<Row> ROWS = read();
    private static final Map<String, Integer> BY_PAGE = new HashMap<>();
    static { for (int i = 0; i < ROWS.size(); i++) BY_PAGE.put(ROWS.get(i).book + "/" + ROWS.get(i).page, i); }

    /** The page whose cast (or whose bolt, field or delayed blow) runs right now, or -1. Server thread only. */
    private static int now = -1;

    public static int now() { return now; }

    public static int of(String book, String page) { return BY_PAGE.getOrDefault(book + "/" + page, -1); }

    public static boolean cast(int page, BooleanSupplier spell) {
        int was = now;
        now = page;
        try { return spell.getAsBoolean(); } finally { now = was; }
    }

    /** What runs later belongs to the page that is cast now. */
    public static Runnable kept(Runnable run) {
        int page = now;
        return page < 0 ? run : () -> cast(page, () -> { run.run(); return true; });
    }

    private static List<Row> read() {
        List<Row> rows = new ArrayList<>();
        try (var in = new BufferedReader(new InputStreamReader(SpellArts.class.getResourceAsStream("/assets/anime_multiverse/spell_arts.txt"), StandardCharsets.UTF_8))) {
            String art = "", book = "";
            for (String line : in.lines().toList()) {
                String[] w = line.strip().split("\\s+");
                if (w[0].isEmpty() || w[0].startsWith("#")) continue;
                if (w[0].equals("@")) { art = w[1]; book = w[2]; continue; }
                byte[] parts = new byte[VfxShape.values().length];
                float[] scale = new float[parts.length];
                for (int i = 1; i < w.length; i++) {
                    String[] s = w[i].split("[=*]");
                    int shape = VfxShape.valueOf(s[0]).ordinal();
                    parts[shape] = (byte) (List.of("cast", "zone", "burst", "hide").indexOf(s[1]) + 1);
                    scale[shape] = s.length > 2 ? Float.parseFloat(s[2]) : 1;
                }
                rows.add(new Row(art, book, w[0], parts, scale));
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(SpellArts.class).error("spell_arts.txt could not be read, the spells keep their shared looks", e);
            return List.of();
        }
        return List.copyOf(rows);
    }
}
