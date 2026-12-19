package com.newuniverse.nusmp.arc.goku;

import com.newuniverse.nusmp.saiyan.SaiyanForms;

import java.util.List;

/**
 * Why: the form schedule of the Goku boss as pure data and pure functions, so the entity, the tests, the self-test and the doc all read one table (docs/goku_boss.md).
 * Goku walks the canon order Base, Super Saiyan, Super Saiyan 2, Super Saiyan 3, Super Saiyan God, Super Saiyan Blue, Blue Kaio-ken, Ultra Instinct Sign, Perfected Ultra Instinct and
 * True Ultra Instinct. He enters a form when his health falls under the step's line OR the fight has lasted long enough (the soft enrage timer), one step at a time and never faster
 * than {@link #MIN_DWELL} ticks per step, and never goes back. The numbers of a form (damage, defence, speed, colour) are NOT repeated here: they are the rows of {@link SaiyanForms}
 * (the owner's chart "All Saiyan Forms of Goku"), read by id, so a retuned chart retunes the boss. The Kaio-ken is not a step: it is a burst of his moves ({@code GokuMoves}).
 * No Minecraft type.
 */
public final class GokuLadder {
    private GokuLadder() {}

    /**
     * One step. {@code hpBelow}: enter when health is under this share of the maximum. {@code timeFrac}: enter when the fight has lasted this share of the enrage time.
     * {@code canonRatio}: how many times stronger the series says this form is than the one before it (0 = no number remembered; informational, see the doc: the game uses the chart).
     * {@code skin}: which of the {@link #SKINS} he wears. {@code line}: what he shouts.
     */
    public record Step(String id, double hpBelow, double timeFrac, double canonRatio, int skin, String line) {
        /** The chart row of the form, or null for Base. */
        public SaiyanForms.Form form() { return SaiyanForms.byId(id); }
    }

    /** Ticks a form lasts at least before the next one (a burst of damage never skips two steps at once). */
    public static final int MIN_DWELL = 120;
    /** Ticks of the visible power-up before a form takes hold (he can be hit all the time). */
    public static final int WINDUP = 40;
    /** The cap on how much of the chart's resistance counts as damage taken less (a share, 0..1). */
    public static final double MAX_REDUCTION = 0.6;

    /** The skin textures (textures/entity/arc_goku*.png), in {@link Step#skin()} order. */
    public static final List<String> SKINS = List.of("arc_goku", "arc_goku_ssj", "arc_goku_god", "arc_goku_blue", "arc_goku_ui", "arc_goku_mui");

    /** The id of the step after True Ultra Instinct (Omega mode only). */
    public static final String MASTERED = "mastered_ultra_instinct";

    /** Index 0 is Base; index 9 is True Ultra Instinct and the last index (10, Goku Omega) is Mastered Ultra Instinct. Append-only. */
    public static final List<Step> STEPS = List.of(
            new Step("base", 2.0, 0.00, 1.0, 0, "Alright. Let's see what you've got!"),
            new Step("super_saiyan", 0.85, 0.10, 50.0, 1, "HAAAAAA! Super Saiyan!"),
            new Step("super_saiyan_2", 0.72, 0.20, 2.0, 1, "Super Saiyan 2! Feel this!"),
            new Step("super_saiyan_3", 0.60, 0.30, 4.0, 1, "AAAAAAARGH! Super Saiyan 3!"),
            new Step("super_saiyan_god", 0.50, 0.40, 0.0, 2, "A calm, divine power... Super Saiyan God."),
            new Step("super_saiyan_blue", 0.40, 0.50, 50.0, 3, "Super Saiyan Blue! Don't blink."),
            new Step("super_saiyan_blue_kaioken", 0.30, 0.60, 10.0, 3, "Kaio-ken times ten, on top of Blue!"),
            new Step("ultra_instinct_sign", 0.20, 0.70, 0.0, 4, "My body... is moving by itself."),
            new Step("perfected_ultra_instinct", 0.10, 0.82, 0.0, 4, "This is it. Perfected Ultra Instinct."),
            new Step("true_ultra_instinct", 0.04, 0.95, 0.0, 4, "True Ultra Instinct. Come on, give me everything!"),
            // Goku Omega (docs/goku_omega.md): appended. Reached only when the Omega mode is on ({@link #CLASSIC_LAST} is the old top); it has no row in the Saiyan chart, its numbers are {@link #EXTRAS}.
            new Step(MASTERED, 0.02, 0.98, 0.0, 5, "Mastered Ultra Instinct. My body knows. Now, let's finish this."));

    /** The top of the ladder before Goku Omega: True Ultra Instinct. With Omega off he never goes above it. */
    public static final int CLASSIC_LAST = 9;

    /** The numbers of a step that is not a row of the Saiyan chart: damage bonus, defence, speed bonus and the aura colour (0xRRGGBB). */
    public record Extra(double damage, double defense, double speed, int rgb) {}

    /**
     * CC Goku (docs/owner/goku_pack): three forms that exist only for the boss, appended after the old eleven so every old index, save and look keeps its meaning. They are NOT in {@link #STEPS}
     * (that list stays the old eleven for the old Goku and the tests); {@link #stepAny} reads both. Their skins are the existing ones (Base for the Kaio-ken, Blue for the other two), no new model.
     */
    public static final List<Step> CC_NEW_STEPS = List.of(
            new Step("kaioken", 0.92, 0.06, 0.0, 0, "Kaio-ken! Let's go!"),
            new Step("super_saiyan_blue_kaioken_20", 0.38, 0.60, 0.0, 3, "Kaio-ken times twenty, on top of Blue!"),
            new Step("super_saiyan_blue_universe_tree", 0.30, 0.68, 0.0, 3, "The power of the Universe Tree... it flows into me!"));

    /** Number of forms CC Goku has (the eleven old ones and {@link #CC_NEW_STEPS}). */
    public static final int CC_TOTAL = 14;

    /** CC Goku's order of play, as indices: Base, Kaio-ken, SS, SS2, SS3, God, Blue, Blue Kaio-ken x10, x20, Universe Tree Power, UI Sign, Perfected UI, True UI, Mastered UI. */
    private static final int[] CC_ORDER = {0, 11, 1, 2, 3, 4, 5, 6, 12, 13, 7, 8, 9, 10};

    /** The step of an index 0..13, the old eleven first, then the new three. A bad index reads as the nearest end. */
    public static Step stepAny(int idx) {
        int i = Math.max(0, Math.min(CC_TOTAL - 1, idx));
        return i < STEPS.size() ? STEPS.get(i) : CC_NEW_STEPS.get(i - STEPS.size());
    }

    /** The index (0..13) of a form id, or -1. */
    public static int indexOfAny(String id) {
        for (int i = 0; i < CC_TOTAL; i++) if (stepAny(i).id().equals(id)) return i;
        return -1;
    }

    /** Is this index one of the forms only CC Goku has? */
    public static boolean ccOnly(int idx) { return idx >= STEPS.size() && idx < CC_TOTAL; }

    /** The place of an index in CC Goku's order of play (0 = Base .. 13 = Mastered). */
    public static int rankOf(int idx) {
        for (int r = 0; r < CC_ORDER.length; r++) if (CC_ORDER[r] == idx) return r;
        return 0;
    }

    /** The index of the form at a place of CC Goku's order of play; a bad place reads as the nearest end. */
    public static int idxAtRank(int rank) { return CC_ORDER[Math.max(0, Math.min(CC_ORDER.length - 1, rank))]; }

    /** The place of CC Goku's True Ultra Instinct (his top with Omega off) and of Mastered (his top with Omega on). */
    public static int ccClassicTop() { return rankOf(CLASSIC_LAST); }

    public static int ccLastRank() { return CC_ORDER.length - 1; }

    /** An old form (a ladder with eleven steps) a CC form falls back to when {@code ccGoku} is switched off for a Goku that already has it: the nearest older form that exists in the old ladder. */
    public static int toOldIndex(int idx) {
        if (idx < STEPS.size()) return Math.max(0, idx);
        for (int r = rankOf(idx) - 1; r >= 0; r--) if (CC_ORDER[r] < STEPS.size()) return CC_ORDER[r];
        return 0;
    }

    // ------------------------------------------------------------------ CC Goku: the same functions by place of play
    private static CcGokuRules.Form ccForm(int rank) { return CcGokuRules.FORMS.get(Math.max(0, Math.min(CcGokuRules.FORMS.size() - 1, rank))); }

    /** The highest place the situation asks for in CC's order: health under the form's line or the fight old enough. Pure and monotonic. */
    public static int ccWanted(double hpFraction, long fightTicks, long enrageTicks) {
        double hp = Double.isNaN(hpFraction) ? 1.0 : hpFraction;
        int w = 0;
        for (int r = 1; r < CcGokuRules.FORMS.size(); r++) {
            CcGokuRules.Form f = ccForm(r);
            if (hp < f.hpBelow() || fightTicks >= Math.round(f.timeFrac() * Math.max(1L, enrageTicks))) w = r;
        }
        return w;
    }

    /** The place he is in after this tick (CC order): at most one up, only after {@link #MIN_DWELL} ticks in the form, never down, never above {@code topRank}. */
    public static int ccNext(int currentRank, double hpFraction, long fightTicks, long enrageTicks, long ticksInForm, int topRank) {
        int cur = Math.max(0, Math.min(ccLastRank(), currentRank));
        if (cur >= Math.max(0, Math.min(ccLastRank(), topRank)) || ticksInForm < MIN_DWELL) return cur;
        return ccWanted(hpFraction, fightTicks, enrageTicks) > cur ? cur + 1 : cur;
    }

    /** The place he changes into from {@code currentRank}: the next one plus the smart skip, never above {@code topRank}. */
    public static int ccTarget(int currentRank, int topRank, double playerEp, double gokuEp, int maxSkip) {
        return Math.min(Math.max(0, Math.min(ccLastRank(), topRank)), Math.max(0, currentRank) + 1 + skip(playerEp, gokuEp, maxSkip));
    }

    /** CC damage multiplier of a form (by index): the pack's table, 1 + (x - 1) times the preset's form strength. */
    public static double ccDamageMul(int idx, double strength) { return CcGokuRules.formDamage(rankOf(idx), strength); }

    /** Steps without a chart row. Mastered Ultra Instinct: a little above True Ultra Instinct in damage and defence, silver-white. The two CC forms that are not in the chart: Blue Kaio-ken x20 is a little tougher and faster than x10, Universe Tree Power gold-white. */
    private static final java.util.Map<String, Extra> EXTRAS = java.util.Map.of(
            MASTERED, new Extra(2.9, 1.10, 0.32, 0xEAF0FF),
            "super_saiyan_blue_kaioken_20", new Extra(3.3, 0.95, 0.31, 0xFF4060),
            "super_saiyan_blue_universe_tree", new Extra(3.6, 0.98, 0.33, 0xFFD860));

    private static double dmgOf(Step s) {
        SaiyanForms.Form f = s.form();
        if (f != null) return f.damage();
        Extra e = EXTRAS.get(s.id());
        return e == null ? 0.0 : e.damage();
    }

    private static double defOf(Step s) {
        SaiyanForms.Form f = s.form();
        if (f != null) return f.defense();
        Extra e = EXTRAS.get(s.id());
        return e == null ? 0.0 : e.defense();
    }

    public static int size() { return STEPS.size(); }

    public static int last() { return STEPS.size() - 1; }

    public static Step step(int idx) { return STEPS.get(clamp(idx)); }

    public static int clamp(int idx) { return Math.max(0, Math.min(last(), idx)); }

    /** Clamp for CC Goku's indices: 0..13 ({@link #CC_TOTAL}). */
    public static int clampAny(int idx) { return Math.max(0, Math.min(CC_TOTAL - 1, idx)); }

    /** The step index of a form id, or -1. */
    public static int indexOf(String id) {
        for (int i = 0; i < STEPS.size(); i++) if (STEPS.get(i).id().equals(id)) return i;
        return -1;
    }

    /** The highest step the situation asks for: health under its line, or the fight old enough. Pure and monotonic in both inputs. */
    public static int wanted(double hpFraction, long fightTicks, long enrageTicks) {
        double hp = Double.isNaN(hpFraction) ? 1.0 : hpFraction;
        int w = 0;
        for (int i = 1; i < STEPS.size(); i++) {
            Step s = STEPS.get(i);
            if (hp < s.hpBelow() || fightTicks >= Math.round(s.timeFrac() * Math.max(1L, enrageTicks))) w = i;
        }
        return w;
    }

    /** The step he is in after this tick: at most one step up, only after {@link #MIN_DWELL} ticks in the current one, never down. */
    public static int next(int current, double hpFraction, long fightTicks, long enrageTicks, long ticksInForm) {
        return next(current, hpFraction, fightTicks, enrageTicks, ticksInForm, last());
    }

    /** The same with a top: he never steps above {@code top} (Omega off: {@link #CLASSIC_LAST}). */
    public static int next(int current, double hpFraction, long fightTicks, long enrageTicks, long ticksInForm, int top) {
        int cur = clamp(current);
        if (cur >= clamp(top) || ticksInForm < MIN_DWELL) return cur;
        return wanted(hpFraction, fightTicks, enrageTicks) > cur ? cur + 1 : cur;
    }

    // ------------------------------------------------------------------ what a form does (read from the chart)
    /**
     * The damage multiplier of a step: 1 for Base, else 1 + the chart's damage bonus x strength (the difficulty's form strength). It never falls below an earlier step's (the chart's
     * Ultra Instinct Sign is a dodging form with a lower damage cell than Blue Kaio-ken; the boss keeps the higher number so every step is at least as dangerous as the last).
     */
    public static double damageMul(int idx, double strength) {
        double best = 0.0;
        for (int i = 1; i <= clamp(idx); i++) best = Math.max(best, dmgOf(STEPS.get(i)));
        return 1.0 + best * Math.max(0.0, strength);
    }

    /** The speed multiplier of a step (chart's speed bonus x strength; Super Saiyan 3 is slower in the chart and stays so). */
    public static double speedMul(int idx, double strength) {
        Step st = stepAny(idx);
        SaiyanForms.Form f = st.form();
        Extra e = EXTRAS.get(st.id());
        double speed = f != null ? f.speed() : e != null ? e.speed() : 0.0;
        return Math.max(0.5, 1.0 + speed * Math.max(0.0, strength));
    }

    /** The chart's defence of a step (0 for Base), never below an earlier step's. */
    public static double defense(int idx) {
        double best = 0.0;
        for (int i = 1; i <= clamp(idx); i++) best = Math.max(best, defOf(STEPS.get(i)));
        return best;
    }

    /** The share of every hit he takes less in this step: defence / (1 + defence), at most {@link #MAX_REDUCTION}. */
    public static double reduction(int idx) { return Math.min(MAX_REDUCTION, defense(idx) / (1.0 + defense(idx))); }

    /** 0xRRGGBB of the step's aura (a pale blue for Base). */
    public static int rgb(int idx) {
        Step st = stepAny(idx);
        SaiyanForms.Form f = st.form();
        Extra e = EXTRAS.get(st.id());
        return f != null ? f.rgb() & 0xFFFFFF : e != null ? e.rgb() : 0x9FD8FF;
    }

    /** Does the step have crackling lightning (Super Saiyan 2 and 3, Blue Kaio-ken and the Ultra Instinct forms)? */
    public static boolean electric(int idx) {
        int i = clampAny(idx);
        return i == 2 || i == 3 || i == 6 || i == 8 || i == 9 || i == 10 || i == 12 || i == 13;
    }

    /** The cumulative canon power of a step over Base (a ratio of 0 counts as x1). Informational: the doc prints it. */
    public static double canonPower(int idx) {
        double p = 1.0;
        for (int i = 1; i <= clamp(idx); i++) p *= STEPS.get(i).canonRatio() > 0 ? STEPS.get(i).canonRatio() : 1.0;
        return p;
    }

    /** The skin texture name of a step. */
    public static String skin(int idx) { return SKINS.get(Math.max(0, Math.min(SKINS.size() - 1, stepAny(idx).skin()))); }

    /** CC order: the chart's defence of a form (by index), never below an earlier place's. */
    public static double ccDefense(int idx) {
        double best = 0.0;
        for (int r = 1; r <= rankOf(idx); r++) best = Math.max(best, defOf(stepAny(idxAtRank(r))));
        return best;
    }

    /** CC order: the share of every hit he takes less in a form, at most {@link #MAX_REDUCTION}. */
    public static double ccReduction(int idx) { return Math.min(MAX_REDUCTION, ccDefense(idx) / (1.0 + ccDefense(idx))); }

    // ------------------------------------------------------------------ 4.102.0: the 1% floor and the smart jump
    /** The share of his health he is held at when a form's bar runs out (the owner: 1%). */
    public static final double DEFAULT_FLOOR = 0.01;

    /** The health he is held at: {@code share} of the maximum, never below 1 and never above the maximum. A bad share reads as 1%; 0 = the old 1 health. */
    public static float floorHp(float max, double share) {
        double s = Double.isNaN(share) ? DEFAULT_FLOOR : Math.max(0.0, Math.min(0.5, share));
        return (float) Math.max(1.0, Math.min(Math.max(1.0, max), max * s));
    }

    /**
     * How many forms he skips over when he changes: one per doubling of the strongest player's EP over his own EP (his EP climbs about 2x per form), at most {@code maxSkip}. 0 when the player
     * is not above him, when a number is bad, or when the smart choice is off ({@code maxSkip} 0). Pure.
     */
    public static int skip(double playerEp, double gokuEp, int maxSkip) {
        if (maxSkip <= 0 || !(playerEp > 0.0) || !(gokuEp > 0.0) || Double.isInfinite(playerEp) || Double.isInfinite(gokuEp) || playerEp <= gokuEp) return 0;
        return (int) Math.max(0, Math.min(Math.min(maxSkip, 9), Math.floor(Math.log(playerEp / gokuEp) / Math.log(2.0))));
    }

    /** The form he changes into from {@code current}: the next one plus the smart skip, never above {@code top}. */
    public static int target(int current, int top, double playerEp, double gokuEp, int maxSkip) {
        return Math.min(clamp(top), clamp(current) + 1 + skip(playerEp, gokuEp, maxSkip));
    }
}
