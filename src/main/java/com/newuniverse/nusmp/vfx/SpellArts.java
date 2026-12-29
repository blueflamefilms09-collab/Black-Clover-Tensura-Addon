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
 * {@code run} = a cast that goes level over the ground, whatever the look's height. {@code >} (after the blocks): it ends at the first body on its way. {@code :+n}: n ticks longer than it is sent.
 * {@code slope} = a {@code run} that climbs or falls to the foe it meets (or to the block) if the caster aims up or down; trees and walls in it stay upright. {@code feet} (turned: {@code frontfeet}) = a zone at the feet of the one it
 * is sent to: the end of the effect it stands for, or with {@code @n>} the first body the caster looks at.
 * The word {@code !shot}: the page fires a Tensura projectile, which is not shown beside the drawing. {@code !prop}: the same for the props it puts into the world ({@code prop.MagicPropEntity}); {@code !prop:30} only for the prop's first 30 ticks, {@code !prop:-40} until 40 before its end.
 * {@code ~} is for the Ultimates ({@code ultimate.UltimateManager} sends these, the page's cast does not): {@code +zone~s} from the start of the wind-up, as long as it lasts; {@code +zone~-34:80} 34 ticks before the
 * release, {@code ~0} with it. They stand at the middle of the cast (on the foe it follows), and the power they are sent with is its radius in blocks.
 * {@code ~b}: sent by the page's own code for every body it names ({@link VfxSpawn#body}), round the middle of that body; the part {@code mark} = cracks of light on the body itself. {@code :/n}: a cast that flies
 * n blocks a tick, so it lasts as long as its way.
 * A page written {@code page/character} is the look only that character's grimoire gives it ({@link #of(String, String, String, float)}).
 * An effect that is not named keeps its look. Each client picks the look for each art ({@link #show}, new-looks-2-client.toml); not picked, or {@code visual.flowingMagic} off = the old look, nothing hidden and nothing added.
 * Looks only: damage and timing stay.
 */
public final class SpellArts {
    private SpellArts() {}

    /** How one effect is drawn: {@code part} of {@link SpellLooks}, with {@link SpellLooks#FRONT} if it is turned. {@code ticks} 0 = as sent, below 0 = that many more than sent. {@code blocks} < 0 = it follows the caster. */
    public record Use(int part, float scale, int ticks, boolean once, float blocks, boolean body, boolean level, int at, float pace) {
        public Use(int part, float scale, int ticks, boolean once, float blocks, boolean body, boolean level, int at) { this(part, scale, ticks, once, blocks, body, level, at, 0); }
        /** {@code at}: with the cast of the page; when an Ultimate begins; anything else = ticks from its release. */
        public static final int CAST = Integer.MIN_VALUE, START = CAST + 1, BODY = CAST + 2;
        /** Is it time, {@code age} ticks into a wind-up of {@code windup}? A wind-up shorter than its lead starts it at once. */
        public boolean due(int age, int windup) { return at == START || at != CAST && at != BODY && age >= windup + at; }
        /** A zone at the feet of the target. */
        public boolean feet() { return level && (part & 3) == SpellLooks.ZONE; }
        /** A cast that climbs or falls to its foe. */
        public boolean slope() { return (part & ~SpellLooks.EXTRA) == (SpellLooks.CAST | SpellLooks.FRONT); }
        public int lasts(int sent) { return ticks > 0 ? ticks : sent - ticks; }
    }
    /** One page: {@code uses} by the ordinal of the shape (null = left alone), {@code more} = sent in addition. */
    public record Row(String art, String book, String page, Use[] uses, List<Use> more, boolean shot, boolean prop, int propTicks) {}
    /** One cast of a page, for as long as anything of it still runs. */
    public static final class Cast {
        final int row; final float yaw; final java.util.BitSet sent = new java.util.BitSet();
        /** The entity number of whoever a drawing round the caster is drawn round instead, and where they stand; -1 = the caster. */
        public int on = -1; public double x, y, z;
        public void round(int entity, double x, double y, double z) { on = entity; this.x = x; this.y = y; this.z = z; }
        Cast(int row, float yaw) { this.row = row; this.yaw = yaw; }
        /** The page as the table writes it. */
        public String page() { return ROWS.get(row).page; }
    }

    public static final List<Row> ROWS = read();
    private static final Map<String, Integer> BY_PAGE = new HashMap<>();
    static { for (int i = 0; i < ROWS.size(); i++) BY_PAGE.put(ROWS.get(i).book + "/" + ROWS.get(i).page, i); }

    /** How many of these drawings may run at once on a client: five of the heaviest are 9700 faces, and a frame may have 10000 (VfxQuality.HIGH). */
    public static final int MAX_AT_ONCE = 5;

    private static volatile java.util.Set<String> shown = java.util.Set.of();

    /** The arts this client draws; the others keep their old look. Written by the client config (and the CI pictures) only. */
    public static void show(java.util.Set<String> arts) { shown = java.util.Set.copyOf(arts); }

    /** The names of all arts in the table, in its order. */
    public static java.util.Set<String> arts() { var all = new java.util.LinkedHashSet<String>(); for (Row r : ROWS) all.add(r.art); return all; }

    /** The row a seed is tagged with, or null. */
    public static Row row(long seed) { int look = SpellLooks.look(seed); return look < SpellLooks.COUNT ? null : ROWS.get(look - SpellLooks.COUNT); }

    /** Does this client show that art in its new look ({@code newLooks.<art>})? For things a magic draws outside the table; false as long as the art has no line in it. */
    public static boolean shown(String art) { return SolidSpells.flowing() && shown.contains(art); }

    public static boolean shown(Row r) { return SolidSpells.flowing() && shown.contains(r.art); }

    /**
     * The seed as an untagged effect would have it, for a client that keeps the old look. Its low 16 bits are the ones it was sent with, because many effects say something in them (how many roots, the face of a
     * die, {@link SolidSpells#CHAIN_VIPER}); an effect of {@link ElementFlow} gets back which older shape it stands for and how often that is played again. Larger marks (MixParts, an entity's number over 65535) are
     * lost with the tag: such an effect is not named in the table.
     */
    public static long plain(int shape, long seed) {
        long low = seed & 0xFFFF;
        if (ElementFlow.owns(VfxShape.byId(shape))) return ElementFlow.seed(VfxShape.byId((int) low & 1023), (int) low >> 10);
        return low < 16 ? low : low * 0x9E3779B97F4A7C15L & ~0xFFFFL | low;
    }

    /** The 16 bits of a seed that travel in its tag; {@link #plain} reads them. The older shape takes ten, how often it is played six. */
    public static long bits(int shape, long seed) {
        VfxShape s = VfxShape.byId(shape);
        return ElementFlow.owns(s) ? ElementFlow.before(s, seed).ordinal() | (long) Math.min(63, ElementFlow.every(seed)) << 10 : seed & 0xFFFF;
    }

    /** The cast whose page (or whose bolt, field or delayed blow) runs right now, or null. Server thread only. */
    private static Cast now;

    public static Cast now() { return now; }

    /** The same for somebody who holds the grimoire of that character (null = of nobody): a line {@code <page>/<character>} is that character's own look of the page, everybody else gets the plain line. */
    public static Cast of(String book, String page, String who, float yaw) {
        Cast own = who == null ? null : of(book, page + "/" + who, yaw);
        return own != null ? own : of(book, page, yaw);
    }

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

    /** For a prop that is spawned now: the row whose drawing takes its place, or -1. */
    public static int propRow() { return now != null && ROWS.get(now.row).prop ? now.row : -1; }

    /** Does this client draw that row, so that its props are not shown? */
    public static boolean hidesProp(int row) { return row >= 0 && row < ROWS.size() && shown(ROWS.get(row)); }

    /** The same for a prop that has lived {@code life} of its {@code most} ticks: {@code !prop:30} hides it for its first 30 ticks, {@code !prop:-40} until 40 before its end, so that it stands there again when the drawing is over. */
    public static boolean hidesProp(int row, int life, int most) {
        if (!hidesProp(row)) return false;
        int n = ROWS.get(row).propTicks;
        return n == 0 || life < (n > 0 ? n : most + n);
    }

    /** The seed of an effect sent now: tagged with the spell that sends it, or as it was. */
    static long seed(int shape, long seed) {
        if (now == null || SpellLooks.look(seed) >= 0) return seed;
        Use u = ROWS.get(now.row).uses[shape];
        if (u == null) return seed;
        boolean again = u.once && now.sent.get(shape);
        now.sent.set(shape);
        return tag(now, again ? SpellLooks.HIDE : u.part, bits(shape, seed));
    }

    /** Ends what is drawn of a cast that broke off: sent like an effect, never drawn. */
    static final int STOP = SpellLooks.HIDE | SpellLooks.EXTRA;
    public static boolean stops(long seed) { return SpellLooks.part(seed) == STOP; }

    static long tag(Cast c, int part, long random) { return SpellLooks.tag(SpellLooks.COUNT + c.row, part, SpellLooks.turned(c.yaw, random)); }

    private static Use use(String s) {
        boolean once = s.contains("!"), body = s.contains(">");
        String[] w = s.replace("!", "").replace(">", "").split("(?=[@*:~])");
        float scale = 1, blocks = -1, pace = 0; int ticks = 0, at = Use.CAST;
        for (int i = 1; i < w.length; i++) {
            if (w[i].charAt(0) == '~') { at = w[i].equals("~s") ? Use.START : w[i].equals("~b") ? Use.BODY : Integer.parseInt(w[i].substring(1)); continue; }
            if (w[i].startsWith(":/")) { pace = Float.parseFloat(w[i].substring(2)); continue; }
            float v = Float.parseFloat(w[i].substring(1));
            switch (w[i].charAt(0)) { case '*' -> scale = v; case '@' -> blocks = v; default -> ticks = w[i].charAt(1) == '+' ? (int) -v : (int) v; }
        }
        int part = switch (w[0]) {
            case "cast", "run" -> SpellLooks.CAST; case "slope" -> SpellLooks.CAST | SpellLooks.FRONT; case "zone", "feet" -> SpellLooks.ZONE; case "burst" -> SpellLooks.BURST; case "hide" -> SpellLooks.HIDE;
            case "mark" -> SpellLooks.MARK_BODY; case "front", "frontfeet" -> SpellLooks.ZONE | SpellLooks.FRONT; case "frontburst" -> SpellLooks.BURST | SpellLooks.FRONT; default -> throw new IllegalArgumentException(s);
        };
        return new Use(part, scale, ticks, once, blocks, body, w[0].equals("run") || w[0].endsWith("feet"), at, pace);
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
                boolean shot = false, prop = false; int propTicks = 0;
                for (int i = 1; i < w.length; i++) {
                    if (w[i].equals("!shot")) { shot = true; continue; }
                    if (w[i].startsWith("!prop")) { prop = true; if (w[i].length() > 6) propTicks = Integer.parseInt(w[i].substring(6)); continue; }
                    if (w[i].startsWith("+")) { more.add(use(w[i].substring(1))); continue; }
                    int eq = w[i].indexOf('=');
                    uses[VfxShape.valueOf(w[i].substring(0, eq)).ordinal()] = use(w[i].substring(eq + 1));
                }
                rows.add(new Row(art, book, w[0], uses, List.copyOf(more), shot, prop, propTicks));
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(SpellArts.class).error("spell_arts.txt could not be read, the spells keep their shared looks", e);
            return List.of();
        }
        return List.copyOf(rows);
    }
}
