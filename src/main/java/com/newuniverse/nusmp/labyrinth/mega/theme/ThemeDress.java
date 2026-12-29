package com.newuniverse.nusmp.labyrinth.mega.theme;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 7.80.0: the {@code "dress"} object of a theme file, what makes the theme known at first sight on top of its stone: its own colours for cloth, glass and lamps, growth in the walls and on the
 * floor, heaps at the foot of the walls, what hangs from the roof, a big sign on the walls and the colour of the mist. {@link ThemeDresser} places it. The same files are drawn without the game by
 * {@code tools/labyrinth/theme_dress.py}.
 */
public record ThemeDress(Map<String, String> families, String cloth, String glass, String lamp, String vein, double veinShare, String ground, double groundShare,
                         String heapLow, String heapTop, double heapShare, String rope, String tip, int hangMax, double hangShare,
                         int mist, String crestBody, String crestGlow, List<String> crest) {
    static final List<String> COLOURS = List.of("white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black");
    private static final Pattern BLOCK = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");

    /** Every block the dress may place. */
    public List<String> blocks() { return List.of(lamp, vein, ground, heapLow, heapTop, rope, tip, crestBody, crestGlow); }

    /** The theme's own block map with this dress on: stone from {@link #families}, and every cloth, candle, glass and lamp in the theme's colour. */
    ThemeDef over(ThemeDef d) {
        Map<String, String> f = new LinkedHashMap<>(d.families()), x = new LinkedHashMap<>(d.explicit());
        f.putAll(families);
        for (String c : COLOURS) {
            for (String kind : List.of("carpet", "candle", "wall_banner", "banner")) if (!c.equals(cloth)) x.put("minecraft:" + c + "_" + kind, "minecraft:" + cloth + "_" + kind);
            for (String kind : List.of("stained_glass", "stained_glass_pane")) if (!c.equals(glass)) x.put("minecraft:" + c + "_" + kind, "minecraft:" + glass + "_" + kind);
        }
        for (String l : List.of("minecraft:shroomlight", "minecraft:sea_lantern")) if (!l.equals(lamp)) x.put(l, lamp);
        return new ThemeDef(d.id(), d.name(), d.color(), f, x, d.keywords(), d.catastrophes(), d.ambient(), d.lightShift(), d.mood(), d.danger(), this);
    }

    /** Reads the object; null (with a warning) when anything in it is missing or wrong: the theme then looks as it did before. */
    static ThemeDress parse(Object tree, List<String> warn) {
        if (tree == null) return null;
        try {
            Map<?, ?> r = (Map<?, ?>) tree, c = (Map<?, ?>) r.get("crest");
            Map<String, String> families = new LinkedHashMap<>();
            for (Map.Entry<?, ?> e : ((Map<?, ?>) r.get("families")).entrySet()) {
                if (ThemeSwap.Slot.byKey((String) e.getKey()) == null) throw new IllegalArgumentException("families." + e.getKey() + " is not a slot");
                families.put((String) e.getKey(), block(e.getValue()));
            }
            List<?> vein = (List<?>) r.get("vein"), ground = (List<?>) r.get("ground"), heap = (List<?>) r.get("heap"), hang = (List<?>) r.get("hang");
            List<String> rows = new ArrayList<>();
            for (Object o : (List<?>) c.get("rows")) {
                String row = (String) o;
                if (!row.matches("[.#o]{1,15}") || !rows.isEmpty() && rows.get(0).length() != row.length()) throw new IllegalArgumentException("crest row '" + row + "'");
                rows.add(row);
            }
            if (rows.isEmpty() || rows.size() > 12) throw new IllegalArgumentException("a crest has 1 to 12 rows");
            return new ThemeDress(Map.copyOf(families), colour(r.get("cloth")), colour(r.get("glass")), block(r.get("lamp")), block(vein.get(0)), share(vein.get(1)), block(ground.get(0)), share(ground.get(1)),
                    block(heap.get(0)), block(heap.get(1)), share(heap.get(2)), block(hang.get(0)), block(hang.get(1)), Math.max(1, Math.min(12, ((Number) hang.get(2)).intValue())), share(hang.get(3)),
                    Integer.parseInt(((String) r.get("mist")).substring(1), 16) & 0xFFFFFF, block(c.get("body")), block(c.get("glow")), List.copyOf(rows));
        } catch (RuntimeException e) {
            warn.add("dress is not usable (" + e.getMessage() + "): the theme keeps its plain look");
            return null;
        }
    }

    private static String block(Object o) {
        if (o instanceof String s && BLOCK.matcher(s).matches()) return s;
        throw new IllegalArgumentException(o + " is not a block id");
    }

    private static String colour(Object o) {
        if (o instanceof String s && COLOURS.contains(s)) return s;
        throw new IllegalArgumentException(o + " is not a dye colour");
    }

    private static double share(Object o) { return Math.max(0, Math.min(.7, ((Number) o).doubleValue())); }
}
