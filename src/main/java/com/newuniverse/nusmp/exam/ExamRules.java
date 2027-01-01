package com.newuniverse.nusmp.exam;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

/**
 * The Magic Knights Entrance Exam as numbers (docs/owner/wizard_tower_pack/04_EXAM.md and data/exam_rules.json; {@code ExamRulesTest} holds the two together). Pure: no Minecraft types, used by the server for every
 * decision and by the client only to draw the same curves.
 */
public final class ExamRules {
    private ExamRules() {}

    /** The five tests in their order: most points, seconds. */
    public enum Test {
        FLIGHT("Broom flight", 15, 90), POWER("Strength of magic", 15, 60), AIM("Aim", 15, 45), SEED("Growing the seed", 15, 60), DUEL("The duel", 40, 360);

        public final String title;
        public final int max, seconds;

        Test(String title, int max, int seconds) { this.title = title; this.max = max; this.seconds = seconds; }

        public String id() { return name().toLowerCase(java.util.Locale.ROOT); }

        public static Test byId(String s) { for (Test t : values()) if (t.id().equalsIgnoreCase(s)) return t; return null; }
    }

    /** A captain: what they like (percent per test, in the order of {@link Test}), and from how many percent they raise a hand. The order is that of {@code SquadStyle}. */
    public record Captain(String squad, String name, String look, int[] taste, int raisesAt, String line) {}

    public static final List<Captain> CAPTAINS = List.of(
            new Captain("golden_dawn", "William Vangeance", "william_vangeance", new int[]{20, 20, 20, 20, 20}, 80, "The Golden Dawn would be glad to have you."),
            new Captain("silver_eagle", "Nozel Silva", "nozel_silva", new int[]{15, 30, 30, 10, 15}, 78, "You did not embarrass yourself. That is rare."),
            new Captain("crimson_lion_kings", "Fuegoleon Vermillion", "fuegoleon_vermillion", new int[]{10, 20, 15, 15, 40}, 70, "I saw a fighting spirit. Come and sharpen it with us."),
            new Captain("blue_rose_maidens", "Charlotte Roselei", "charlotte_roselei", new int[]{10, 10, 25, 35, 20}, 70, "Careful hands. We have a place for you."),
            new Captain("black_bull", "Yami Sukehiro", "yami_sukehiro", new int[]{5, 10, 5, 5, 75}, 50, "Hey, kid. Join us, or I kill you. Joking. Mostly."),
            new Captain("aqua_deer", "Rill Boismortier", "kiato", new int[]{20, 10, 15, 40, 15}, 65, "Oh! That gave me an idea for a picture! Come with us!"),
            new Captain("green_praying_mantis", "Jack the Ripper", "jack_the_ripper", new int[]{10, 25, 15, 5, 45}, 62, "You look like you are fun to cut with."),
            new Captain("purple_orca", "Kaiser Granvorka", "marx_francois", new int[]{15, 35, 15, 15, 20}, 70, "Solid. The Purple Orca could use you."),
            new Captain("coral_peacock", "Dorothy Unsworth", "dorothy_unsworth", new int[]{35, 10, 15, 25, 15}, 65, "Zzz... that one... zzz..."));

    public static final int BLACK_BULL = 4;

    /** How a rival stands: the personality of the Avatar brain that moves it. */
    public enum Stand { FAR, MIDDLE, CLOSE }

    /** {@code look}: whose looks it wears; Sekke and Salim wear another's until they have their own. */
    public record Rival(String id, String name, String magic, int weight, String look, Stand stand, String line) {}

    public static final List<Rival> RIVALS = List.of(
            new Rival("sekke_bronzazza", "Sekke Bronzazza", "bronze", 20, "finral_roulacase", Stand.FAR, "Bah-ha! Lucky you, your rival is me!"),
            new Rival("salim_hapshass", "Salim Hapshass", "lightning", 16, "gauche_adlai", Stand.FAR, "I am of a noble house. You will lose in one blow."),
            new Rival("klaus_lunettes", "Klaus Lunettes", "steel", 16, "klaus_lunettes", Stand.MIDDLE, "I am here to help the examiners. Show me what you have learned."),
            new Rival("leopold_vermillion", "Leopold Vermillion", "flame", 16, "leopold_vermillion", Stand.CLOSE, "Good! Be my rival for today!"),
            new Rival("magna_swing", "Magna Swing", "flame", 14, "magna_swing", Stand.MIDDLE, "Do not hold back, you hear me?"),
            new Rival("luck_voltia", "Luck Voltia", "lightning", 12, "luck_voltia", Stand.CLOSE, "Yay! Let us fight, let us fight!"),
            new Rival("yuno", "Yuno", "wind", 6, "yuno", Stand.MIDDLE, "I will not lose."));

    /** Yami in the last question. */
    public static final Rival YAMI = new Rival("yami_sukehiro", "Yami Sukehiro", "dark", 0, "yami_sukehiro", Stand.CLOSE, "Tell me. You have nothing they want. What will you do now? ... Good. Then stay on your feet.");

    public static final int MAX_PLAYERS = 8, JOIN_TICKS = 1200, CARD_TICKS = 900, AWAY_TICKS = 2400, RESULT_TICKS = 2400, LAST_SECONDS = 60, MAX_ENTITIES = 40;
    public static final double LAST_POWER = 0.5, RING_RADIUS = 12.0;

    /** The coliseum's plan; where feet stand on its sand and on the captains' balcony, over its anchor. */
    public static final String PLACE = "/data/anime_multiverse/wizard_tower/coliseum.bin";
    public static final int FLOOR = 2, BALCONY = 18;

    /** The middle block of copy {@code c} (0 to 3), in the dimension of the arenas. */
    public static double[] anchor(int c) { return new double[]{-1024, 100, -1024 + 512 * c}; }

    public static Rival rival(String id) { for (Rival r : RIVALS) if (r.id().equals(id)) return r; return null; }

    /** The rival of the next duel: by chance, never {@code last} again. {@code die}: a number from 0 up to (not with) its argument. */
    public static Rival draw(String last, IntUnaryOperator die) {
        int all = 0;
        for (Rival r : RIVALS) if (!r.id().equals(last)) all += r.weight();
        int n = die.applyAsInt(all);
        for (Rival r : RIVALS) if (!r.id().equals(last) && (n -= r.weight()) < 0) return r;
        throw new IllegalStateException("the die showed too much");
    }

    /** The duel in percent: won = 100, lost = 70 % of the share of the rival's health that was taken. */
    public static double duelPercent(boolean won, double rivalHealthLeft) { return won ? 100 : 70 * Math.max(0, Math.min(1, 1 - rivalHealthLeft)); }

    /** Time is up: whoever has more of their health left. A tie is the player's. */
    public static boolean winsOnTime(double playerShare, double rivalShare) { return playerShare >= rivalShare; }

    /** {@code percent}: 0 to 100 for each test. */
    public static int points(double[] percent) {
        double sum = 0;
        for (Test t : Test.values()) sum += t.max * percent[t.ordinal()] / 100;
        return (int) Math.round(sum);
    }

    /** Which captains raise a hand, as bits. */
    public static int hands(double[] percent) {
        int bits = 0;
        for (int c = 0; c < CAPTAINS.size(); c++) {
            double sum = 0;
            for (int t = 0; t < percent.length; t++) sum += CAPTAINS.get(c).taste()[t] * percent[t] / 100;
            if (sum >= CAPTAINS.get(c).raisesAt() - 1e-6) bits |= 1 << c;
        }
        return bits;
    }

    /** The empty road: Yami takes who won the duel without a sprout, in any case. */
    public static int hands(double[] percent, boolean dry) { return hands(percent) | (dry && percent[Test.DUEL.ordinal()] >= 100 ? 1 << BLACK_BULL : 0); }

    public static int stars(int hands) { return hands <= 0 ? 0 : hands <= 2 ? 1 : hands <= 5 ? 2 : hands <= 8 ? 3 : 5; }

    /** The middle of a duel ring, from the middle of the arena: ring 0 is the middle one, the other seven stand round it. */
    public static double[] ring(int i) { return i == 0 ? new double[]{0, 0} : new double[]{28 * Math.sin((i - 1) * Math.PI * 2 / 7), 28 * Math.cos((i - 1) * Math.PI * 2 / 7)}; }

    /** Where a captain stands on the balcony in the north: on the own step, before the seat. */
    public static double[] captain(int i) { double a = Math.toRadians((i - 4) * 11.2), r = 48.6; return new double[]{r * Math.sin(a), -r * Math.cos(a)}; }

    /** Who may hurt whom in a pair's ring: only the two of the pair (or nobody, like fire on the skin). {@code attacker}, {@code owner}: null when there is none. */
    public static boolean mayHurt(java.util.UUID victim, java.util.UUID other, java.util.UUID attacker, boolean fighting) {
        return fighting && (attacker == null || attacker.equals(other) || attacker.equals(victim));
    }

    /** How much of a blow may land: nobody goes under one point of health. */
    public static float clamp(float blow, float health, float absorption) { return Math.min(blow, Math.max(0, health - 1f) + Math.max(0, absorption)); }

    /** The names of the squads whose captains raised a hand. */
    public static List<Captain> raised(int bits) {
        List<Captain> out = new ArrayList<>();
        for (int c = 0; c < CAPTAINS.size(); c++) if ((bits >> c & 1) != 0) out.add(CAPTAINS.get(c));
        return out;
    }

    // ---------------------------------------------------------------- the coliseum in the world
    /** How far round its anchor the ground belongs to the coliseum. */
    public static final int HELD = 74;

    public static boolean held(int x, int z) { return x * x + z * z <= HELD * HELD; }

    /** In the dark of the south gate, from the anchor's middle. */
    public static boolean inGate(double x, double y, double z) { return Math.abs(x) <= 5.5 && y >= FLOOR - 1 && y <= FLOOR + 14 && z >= 48 && z <= 61; }

    // ---------------------------------------------------------------- the squads' gifts
    /** What the {@code nth} kill of a mission counts. {@code strong}: a beast of rank A or better; {@code strength}: 1 = as written, 0 = no gift. */
    public static int giftKills(String squad, int nth, boolean strong, double health, double strength) {
        int n = switch (squad) {
            case "silver_eagle" -> strong ? 3 : 1;
            case "black_bull" -> health < 0.5 ? 2 : 1;
            case "green_praying_mantis" -> nth % 4 == 0 ? 2 : 1;
            default -> 1;
        };
        return 1 + (int) Math.round((n - 1) * strength);
    }

    // ---------------------------------------------------------------- test 1: the flight
    public static final int RINGS = 8;
    public static final double RING_OPEN = 2.4, COURSE = 30;
    private static final int[] HEIGHTS = {6, 12, 20, 26, 18, 10, 16, 8};

    /** The middle of flight ring {@code i} (x, height over the sand, z) and the way through it (x, z). The first one is in the south, then round against the clock. */
    public static double[] flightRing(int i) {
        double a = i * Math.PI * 2 / RINGS;
        return new double[]{COURSE * Math.sin(a), HEIGHTS[i], COURSE * Math.cos(a), Math.cos(a), -Math.sin(a)};
    }

    /** Did the way from {@code a} to {@code b} go through ring {@code i}? Either side counts; a jump of more than {@code most} blocks does not. */
    public static boolean through(int i, double[] a, double[] b, double most) {
        double[] r = flightRing(i);
        double dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
        if (dx * dx + dy * dy + dz * dz > most * most) return false;
        double da = (a[0] - r[0]) * r[3] + (a[2] - r[2]) * r[4], db = (b[0] - r[0]) * r[3] + (b[2] - r[2]) * r[4];
        if (da * db > 0 || da == db) return false;
        double t = da / (da - db), x = a[0] + dx * t - r[0], y = a[1] + dy * t - r[1], z = a[2] + dz * t - r[2];
        return x * x + y * y + z * z <= RING_OPEN * RING_OPEN;
    }

    // ---------------------------------------------------------------- test 2: the wall
    /** The rings break at these shares of the practice hit: the same spell again breaks three, a better one all five. */
    private static final double[] BREAKS = {0.6, 0.8, 1.0, 1.15, 1.3};
    public static final int TRIES = 3, HIT_TICKS = 40;

    /** What a practice hit counts for at least, so that a slap does not make the wall soft. */
    public static double leastPar(double ep) { return 2 * Math.sqrt(Math.max(0, ep) / 1000); }

    public static int wallRings(double hit, double par) {
        int n = 0;
        while (n < BREAKS.length && hit > 0 && hit >= par * BREAKS[n] - 1e-4) n++;
        return n;
    }

    // ---------------------------------------------------------------- test 3: the marks
    public static final int MARKS = 10, SHOT_TICKS = 5;
    public static final double MARK_SIZE = 0.9;

    /** Where mark {@code i} is after {@code t} ticks, from the middle of the player's ring (x, height, z). Every ring has its own marks ({@code seed}). */
    public static double[] mark(int i, double t, int seed) {
        double p = i * 2.399 + seed * 0.7, s = 0.02 + 0.004 * (i % 5);                 // up to 0.036 rounds of the clock a tick
        return new double[]{7.5 * Math.sin(t * s + p), 3.5 + (i % 5) * 1.3 + 1.1 * Math.sin(t * s * 1.7 + p * 2), -2.5 - (i % 3) * 1.8 + 1.5 * Math.cos(t * s * 1.3 + p)};
    }

    /** The first standing mark on the line from {@code eye} along {@code look} (length 1), at one of the last {@code late} ticks (the way of the picture to the player and back), or -1. */
    public static int shot(double[] eye, double[] look, int t, int late, int seed, int gone) {
        int best = -1;
        double near = Double.MAX_VALUE;
        for (int i = 0; i < MARKS; i++) if ((gone >> i & 1) == 0) for (int back = 0; back <= late; back++) {
            double[] m = mark(i, t - back, seed);
            double x = m[0] - eye[0], y = m[1] - eye[1], z = m[2] - eye[2], along = x * look[0] + y * look[1] + z * look[2];
            if (along > 0 && along < near && x * x + y * y + z * z - along * along <= MARK_SIZE * MARK_SIZE) { near = along; best = i; }
        }
        return best;
    }

    // ---------------------------------------------------------------- test 4: the seed
    public static final int STEPS = 5;

    /** The seed drinks and rests in turns. Pour while it drinks: it grows a step when the drink is over. Pour more than half a second while it rests: a step back, once in each rest. */
    public static final class Seed {
        private final IntUnaryOperator die;
        public int step, most;
        public boolean thirsty;
        private int left, poured, whole;
        private boolean punished;

        public Seed(IntUnaryOperator die) { this.die = die; turn(); }

        private void turn() {
            thirsty = !thirsty;
            whole = left = thirsty ? 40 + die.applyAsInt(41) : 20 + die.applyAsInt(41);
            poured = 0;
            punished = false;
        }

        /** One tick. Returns true when something can be seen to change. */
        public boolean tick(boolean pour) {
            if (step >= STEPS) return false;
            if (pour) poured++;
            if (!thirsty && poured > 10 && !punished) { punished = true; if (step > 0) step--; return true; }
            if (--left > 0) return false;
            if (thirsty && poured * 2 >= whole) step++;
            most = Math.max(most, step);
            turn();
            return true;
        }

        /** A spell of the grimoire cast at it: a good drink. */
        public void spell() { if (thirsty) poured += 30; }
    }
}
