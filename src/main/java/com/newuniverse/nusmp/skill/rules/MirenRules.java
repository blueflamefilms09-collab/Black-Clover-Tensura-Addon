package com.newuniverse.nusmp.skill.rules;

/**
 * Miren, the Cardless (pack file 4): a rival summoner who lost her book and fights with cards she paints in the air. This is the pure part (no Minecraft classes, unit-tested): which trial a player may take,
 * who she fields in each trial, her numbers, her card moves (with the fairness limits of npc_skin_guide/03_COMBAT_AI.md: a tell of at least 8 ticks, a rest of at least 12, never an instant reaction), the
 * reward rules, the daily duel and the card skins she sells.
 *
 * <p>Worst case (rule 11): one Miren per challenger fight, at most {@link #MAX_FOES} of her creatures alive, one move decision per 5 ticks, nothing scanned beyond a 48 block radius.
 * Everything here is append-only: trial numbers, move ids and skin ids are saved in the player's data.
 */
public final class MirenRules {
    private MirenRules() {}

    // ---------------------------------------------------------------- trials
    public static final int TRIAL_1 = 1, TRIAL_2 = 2, TRIAL_3 = 3, TRIALS = 3;
    /** Most of her creatures alive at once (the other cards wait in her hand), and the wall of the arena a challenger may not leave. */
    public static final int MAX_FOES = 5, ARENA_RADIUS = 48;
    /** Trial 1 asks the challenger to fight with at most this many followers. */
    public static final int TRIAL_1_PLAYER_LIMIT = 5;
    /** Seconds a fight may last before she gives up (so a stuck fight never lives for ever). */
    public static final int MAX_FIGHT_TICKS = 15 * 60 * 20;
    /** A wandering Miren leaves after this long when nobody talked to her, and a new one is looked for at most this often. */
    public static final int WANDER_LIFE_TICKS = 10 * 60 * 20, WANDER_EVERY_TICKS = 5 * 60 * 20;
    public static final double WANDER_CHANCE = 0.25;

    public static boolean done(int doneMask, int trial) { return trial >= 1 && trial <= TRIALS && (doneMask & (1 << (trial - 1))) != 0; }

    public static int markDone(int doneMask, int trial) { return trial >= 1 && trial <= TRIALS ? doneMask | (1 << (trial - 1)) : doneMask; }

    /**
     * Whether a trial may be taken. Trial 1: a Summoner who does not hold the Ultimate yet. Trial 2: a Summoner at half the mastery of their form or more, or an Ultimate holder (the pack's "50 %"; the reward,
     * passive 10 opening early, is meant for someone who has not reached it yet). Trial 3: a mastered Summoner. A trial that is done is not offered again (the duel is for repeating).
     */
    public static boolean available(int trial, boolean holds, boolean ultimate, double masteryFrac, boolean mastered, int doneMask) {
        if (!holds || done(doneMask, trial)) return false;
        return switch (trial) {
            case TRIAL_1 -> !ultimate;
            case TRIAL_2 -> ultimate || masteryFrac >= 0.5 - 1.0e-9;
            case TRIAL_3 -> mastered;
            default -> false;
        };
    }

    /** The plain reason a trial is closed, for the chat line ("" when it is open). */
    public static String why(int trial, boolean holds, boolean ultimate, double masteryFrac, boolean mastered, int doneMask) {
        if (!holds) return "You do not carry the Summoner's book.";
        if (done(doneMask, trial)) return "You already won this trial.";
        if (available(trial, holds, ultimate, masteryFrac, mastered, doneMask)) return "";
        return switch (trial) {
            case TRIAL_1 -> "This trial is for Summoners who have not reached the Ultimate.";
            case TRIAL_2 -> "Come back when your book is half grown (50 % mastery).";
            case TRIAL_3 -> "Come back when your book is mastered.";
            default -> "There is no such trial.";
        };
    }

    // ---------------------------------------------------------------- her creatures
    /** One card she fields: the species id (a SummonSpecies id), its rank (0 H .. 8 S) and its command (0 none, 1 Soldier, 2 General, 3 King). */
    public record Card(String species, int rank, int command) {}

    /**
     * Trial 1: five Rank C creatures (only two Rank C cards have a creature, so the other three are other types at Rank C strength). Trial 2: Generals (Rank A at command General). Trial 3: her book back, one
     * card of each of the nine types (Insect, Beast, Bird, Grass, Stone, Fish, Spirit, Dragon, Angel) at Rank A, the first two of them Generals.
     */
    public static Card[] roster(int trial) {
        return switch (trial) {
            case TRIAL_1 -> new Card[] {new Card("mapo", 5, 0), new Card("finny", 5, 0), new Card("hayate", 5, 0), new Card("hatch", 5, 0), new Card("rocanel", 5, 0)};
            case TRIAL_2 -> new Card[] {new Card("tacos", 7, 2), new Card("orochi", 7, 2), new Card("fenrath", 7, 2), new Card("twinfang", 7, 2), new Card("rook", 7, 2)};
            case TRIAL_3 -> new Card[] {new Card("hatch", 7, 2), new Card("hayate", 7, 2), new Card("tsubame", 7, 1), new Card("solarin", 7, 1), new Card("rocanel", 7, 1),
                    new Card("tacos", 7, 1), new Card("okiyosan", 7, 1), new Card("orochi", 7, 1), new Card("merus", 7, 1)};
            default -> new Card[0];
        };
    }

    /** The cards of the daily duel: three of the strongest trial the player has won (Rank C for none yet), at Soldier command. */
    public static Card[] duelRoster(int doneMask) {
        int best = done(doneMask, TRIAL_3) ? TRIAL_3 : done(doneMask, TRIAL_2) ? TRIAL_2 : TRIAL_1;
        Card[] from = roster(best);
        Card[] out = new Card[3];
        for (int i = 0; i < out.length; i++) out[i] = new Card(from[i].species(), Math.min(from[i].rank(), 6), Math.min(from[i].command(), 1));
        return out;
    }

    /** Health of a creature of this rank (H 40 up to S 900, the pack's table) times its command (none 1, Soldier 1.5, General 2, King 3). */
    public static double creatureHealth(int rank, int command) { return RANK_HEALTH[Math.max(0, Math.min(8, rank))] * commandFactor(command); }

    /** Damage of a creature's blow: grows with rank, times the command. */
    public static double creatureDamage(int rank, int command) { return (3.0 + 1.6 * Math.max(0, Math.min(8, rank))) * commandFactor(command); }

    private static final double[] RANK_HEALTH = {40, 60, 90, 130, 190, 280, 400, 600, 900};

    public static double commandFactor(int command) { return switch (command) { case 1 -> 1.5; case 2 -> 2.0; case 3 -> 3.0; default -> 1.0; }; }

    // ---------------------------------------------------------------- Miren herself
    /** Her health in a trial (the duel uses the trial 1 number). */
    public static double mirenHealth(int trial) { return switch (trial) { case TRIAL_2 -> 900.0; case TRIAL_3 -> 2200.0; default -> 400.0; }; }

    /** Her base card damage in a trial: what one needle does; the other moves are multiples of it. */
    public static double mirenDamage(int trial) { return switch (trial) { case TRIAL_2 -> 9.0; case TRIAL_3 -> 15.0; default -> 6.0; }; }

    /** How many of her creatures stand at once in a trial (the rest wait in her hand and come as the others fall). */
    public static int field(int trial) { return trial == TRIAL_3 ? 4 : MAX_FOES; }

    // ---------------------------------------------------------------- her moves
    public static final int NEEDLE = 0, FAN = 1, DASH = 2, GUARD = 3, SPREAD = 4, MUSTER = 5, MOVES = 6;

    /**
     * One painted card: the range it is used at, the tell (ticks of painting before it lands: at least 8), the rest afterwards (at least 12), the wait before it can be used again, its weight in the choice and
     * its damage multiple of {@link #mirenDamage}. Tags say what it is good against.
     */
    public record Move(int id, String name, double min, double max, int tell, int rest, int cooldown, int weight, double mult, boolean catchesRoll, boolean breaksGuard) {}

    private static final Move[] TABLE = {
            new Move(NEEDLE, "needle", 3.0, 16.0, 10, 14, 30, 10, 1.0, false, false),
            new Move(FAN, "fan", 2.0, 12.0, 14, 18, 100, 7, 0.7, true, false),
            new Move(DASH, "dash", 6.0, 20.0, 12, 16, 140, 5, 1.2, false, false),
            new Move(GUARD, "guard", 0.0, 30.0, 8, 12, 300, 3, 0.0, false, false),
            new Move(SPREAD, "spread", 0.0, 4.5, 22, 24, 180, 6, 1.8, false, true),
            new Move(MUSTER, "muster", 0.0, 48.0, 20, 20, 200, 4, 0.0, false, false)};

    public static Move move(int id) { return id >= 0 && id < TABLE.length ? TABLE[id] : null; }

    /** The tell, rest and tell-before-turn limits of the guide hold for every move. */
    public static boolean fair(Move m) { return m.tell() >= 8 && m.rest() >= 12 && m.cooldown() >= 20 && m.mult() <= 3.0; }

    /** Ticks at the end of a tell during which she no longer turns, so a side step works (the guide's "last 4 ticks"). */
    public static final int NO_TURN_TICKS = 4;

    /** She only decides a move every this many ticks, and learns the habits of the challenger slowly (the guide's reaction time). */
    public static final int THINK_TICKS = 5;

    /**
     * Picks the next move, or -1 for none. {@code readyAt[i]} is the tick the move may be used again; {@code r} is a number in [0, 1). A move out of range or on cooldown is not eligible; Muster is only
     * eligible when a card is waiting and fewer than the field are standing; Guard only when she is hurt; a challenger who blocks a lot meets the guard breaker, one who rolls early meets the fan.
     */
    public static int choose(double distance, double healthFrac, long now, long[] readyAt, boolean canMuster, boolean challengerBlocks, boolean challengerRollsEarly, double r) {
        double[] w = new double[MOVES];
        double sum = 0;
        for (int i = 0; i < MOVES; i++) {
            Move m = TABLE[i];
            if (distance < m.min() || distance > m.max() || now < readyAt[i]) continue;
            if (i == MUSTER && !canMuster) continue;
            if (i == GUARD && healthFrac > 0.7) continue;
            double weight = m.weight();
            if (i == MUSTER) weight *= 3;                                  // a card waiting in her hand is played first
            if (m.breaksGuard() && challengerBlocks) weight *= 2.5;
            if (m.catchesRoll() && challengerRollsEarly) weight *= 2.0;
            w[i] = weight;
            sum += weight;
        }
        if (sum <= 0) return -1;
        double pick = Math.max(0.0, Math.min(0.999999, r)) * sum;
        for (int i = 0; i < MOVES; i++) { pick -= w[i]; if (pick < 0 && w[i] > 0) return i; }
        for (int i = MOVES - 1; i >= 0; i--) if (w[i] > 0) return i;
        return -1;
    }

    // ---------------------------------------------------------------- the daily duel
    /** The day number a duel is counted in: the real calendar day (UTC), so "once a day" means once a real day. */
    public static long epochDay(long millis) { return Math.floorDiv(millis, 86_400_000L); }

    public static boolean mayDuel(long today, long lastDuelDay) { return lastDuelDay != today; }

    /** Marks a player earns (the coin of her shop): a duel win 2, trial 1 / 2 / 3 win 3 / 5 / 8. */
    public static int marksForDuel() { return 2; }

    public static int marksForTrial(int trial) { return switch (trial) { case TRIAL_1 -> 3; case TRIAL_2 -> 5; case TRIAL_3 -> 8; default -> 0; }; }

    // ---------------------------------------------------------------- card skins she sells
    /** The skins: id and the colour (RGB) the creature is tinted with, and the marks one costs. The first is free to look at; skin 0 is "no skin" (the normal look). Append-only. */
    public record Skin(String id, int rgb, int price) {}

    private static final Skin[] SKINS = {
            new Skin("gilt", 0xFFD76A, 3), new Skin("ink", 0x4A3F6B, 3), new Skin("rose", 0xFF8FC0, 4), new Skin("frost", 0x9FDDFF, 4), new Skin("ember", 0xFF6A3D, 5), new Skin("jade", 0x6FD8A0, 5)};

    public static int skinCount() { return SKINS.length; }

    /** Skin 1..n (0 is none). */
    public static Skin skin(int index) { return index >= 1 && index <= SKINS.length ? SKINS[index - 1] : null; }

    public static boolean ownsSkin(int mask, int index) { return index >= 1 && index <= SKINS.length && (mask & (1 << (index - 1))) != 0; }

    public static int withSkin(int mask, int index) { return index >= 1 && index <= SKINS.length ? mask | (1 << (index - 1)) : mask; }

    /** Buying: the skin must exist, not be owned yet, and the marks must cover the price. */
    public static boolean mayBuy(int marks, int mask, int index) { Skin s = skin(index); return s != null && !ownsSkin(mask, index) && marks >= s.price(); }

    /** Wearing a skin: 0 (take it off) or an owned one. */
    public static boolean mayWear(int mask, int index) { return index == 0 || ownsSkin(mask, index); }

    /** The Rank B reward of trial 1: the story's and own cards of rank 6 (B). Pure over the catalogue arrays so it can be tested. */
    public static int[] rankBChoices(int[] ranks, int creatableLimit, int excludeFrom) {
        int n = 0;
        for (int i = 0; i < Math.min(ranks.length, creatableLimit); i++) if (ranks[i] == 6 && i < excludeFrom) n++;
        int[] out = new int[n];
        int k = 0;
        for (int i = 0; i < Math.min(ranks.length, creatableLimit); i++) if (ranks[i] == 6 && i < excludeFrom) out[k++] = i;
        return out;
    }
}
