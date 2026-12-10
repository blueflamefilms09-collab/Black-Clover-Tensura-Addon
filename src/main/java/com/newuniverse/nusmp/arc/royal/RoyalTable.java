package com.newuniverse.nusmp.arc.royal;

import com.newuniverse.nusmp.arc.ArcCharacter;
import com.newuniverse.nusmp.arc.ArcSaga;
import com.newuniverse.nusmp.arc.early.MoveRow;
import com.newuniverse.nusmp.labyrinth.mega.Polarity;

import java.util.List;

/**
 * Why: the numbers and move tables of the Royal Knights Examiner and of Megicula in one pure place (read by the boss classes, checked by {@code RoyalTableTest}).
 * Wiki note: the English fandom wiki answered HTTP 402 to the session's fetcher and ja.wikipedia has no page for either, so both fights are built on what the mod
 * already knew (the Megicula kit in devil_kits.json: a curse devil whose curses slide off its host; Asta's anti-magic nullifying it) and on the series as remembered;
 * see docs/bosses/royal_examiner_megicula.md.
 */
public final class RoyalTable {
    private RoyalTable() {}

    public static final String EXAMINER_ID = "royal_examiner", MEGICULA_ID = "megicula";

    /** The examiner of the Royal Knights Selection Test: a test of patience and timing. Tier 3, Holy road, floors 40 to 80. */
    public static final ArcCharacter EXAMINER = ArcCharacter.boss(EXAMINER_ID, "Royal Knights Examiner").title("of the Selection Test").source("Black Clover")
            .saga(ArcSaga.ELF_REINCARNATION).tier(3).colors(0xB8860B, 0xFFF3C4).magic("sword").stats(2600, 20, 0.33, 10)
            .floors(Polarity.HOLY, 40, 80).themes("radiant", "astral", "spatial", "storm", "verdant")
            .after("vetto")
            .charter(0.25, "strengthen_body", "agility", "danger_sense", "pain_resistance", "physical_attack_resistance", "magic_aura")
            .lines("This is the Selection Test. Show me you deserve the Royal Knights' crest.",
                    "Patience, timing, nerve. A knight needs all three. Show me.",
                    "Enough. You pass... go and wear the crest well.")
            .build();

    /** The curse devil: Curse Magic that spreads from foe to foe, a ward that curses cannot pierce. Tier 4, Abyssal road, floors 60 to 100. */
    public static final ArcCharacter MEGICULA = ArcCharacter.boss(MEGICULA_ID, "Megicula").title("the Curse Devil").source("Black Clover")
            .saga(ArcSaga.ELF_REINCARNATION).tier(4).colors(0x5B2A86, 0xD9B3FF).magic("curse").stats(4800, 30, 0.31, 12)
            .floors(Polarity.ABYSSAL, 60, 100).themes("abyss", "shadow", "haunted_manor", "infernal_foundry", "drowned_crypt")
            .after(EXAMINER_ID)
            .charter(0.20, "curse_bind", "magic_jamming", "shadow_bind", "darkness", "pain_resistance", "strengthen_body")
            .lines("Humans. Such fragile, wonderful things to curse.",
                    "A curse does not need to hit twice. It only needs to spread.",
                    "That sword... it unmakes me... how...")
            .build();

    // ---- the Examiner
    public static final String E_WIND = "wind_blades", E_SLASH = "examiners_slash", E_THRUST = "thrust_lane", E_RUSH = "test_of_speed", E_CIRCLE = "trial_circle",
            E_STANCE = "parry_stance", E_VERDICT = "final_verdict", E_SWEEP = "crescent_sweep";
    public static final float E_SWEEP_HIT = 9f;
    public static final double E_SWEEP_RADIUS = 6.5;
    public static final float E_WIND_HIT = 6f, E_SLASH_HIT = 12f, E_THRUST_HIT = 11f, E_RUSH_HIT = 10f, E_CIRCLE_HIT = 12f, E_VERDICT_HIT = 18f, E_VERDICT_AFTER = 8f;
    public static final double E_SLASH_REACH = 4.8, E_SLASH_HALF = 0.9, E_THRUST_LEN = 20, E_THRUST_HALF = 1.1, E_CIRCLE_RADIUS = 4.5, E_RUSH_LEN = 15, E_RUSH_HALF = 1.3,
            E_VERDICT_RADIUS = 9.0, E_VERDICT_RINGS = 12.0;
    /** The parry stance: how long it stands, and how many parried blows tire him (a stagger of {@link #E_PARRY_STAGGER} ticks). */
    public static final int E_STANCE_TICKS = 100, E_PARRIES = 3, E_PARRY_STAGGER = 60, E_VERDICT_GAP = 14;
    public static final float E_PARRY_BONUS = 1.4f;

    private static final List<MoveRow> EXAMINER_ROWS = List.of(
            MoveRow.of(E_WIND, "Wind Blades", 20, 18, 100, 4, 26, 6),
            MoveRow.of(E_SLASH, "Examiner's Slash", 20, 16, 70, 0, 5.5, 6),
            MoveRow.of(E_THRUST, "Thrust Lane", 20, 20, 130, 5, 24, 5),
            MoveRow.of(E_RUSH, "Test of Speed", 20, 18, 150, 7, 22, 3),
            MoveRow.crowd(E_CIRCLE, "Trial Circle", 40, 24, 220, 3, 26, 4),
            MoveRow.crowd(E_SWEEP, "Crescent Sweep", 20, 18, 160, 0, 8, 4),
            MoveRow.of(E_STANCE, "Parry Stance", 30, 18, 420, 0, 48, 2),
            MoveRow.ultimate(E_VERDICT, "Final Verdict", 60, 56, 1500, 0, 30, 5));

    public static List<MoveRow> examinerRows() { return EXAMINER_ROWS; }

    /** Blades of the Wind Blades at a power's cast slots (1 to 4): three to six. */
    public static int blades(int castSlots) { return 2 + Math.max(1, Math.min(4, castSlots)); }

    // ---- Megicula
    public static final String M_BOLT = "curse_bolts", M_CLAW = "hex_claw", M_LANE = "dark_lance", M_FIELD = "hex_field", M_WARD = "curse_ward", M_NOVA = "curse_nova",
            M_DEATH = "withering_death", M_AURA = "rotting_aura";
    public static final float M_AURA_HIT = 9f;
    public static final double M_AURA_RADIUS = 6.0;
    public static final float M_BOLT_HIT = 5.5f, M_CLAW_HIT = 14f, M_LANE_HIT = 12f, M_FIELD_HIT = 12f, M_NOVA_HIT = 11f, M_DEATH_HIT = 22f;
    public static final double M_CLAW_REACH = 5.0, M_CLAW_HALF = 0.9, M_LANE_LEN = 22, M_LANE_HALF = 1.1, M_FIELD_RADIUS = 4.5, M_NOVA_RADIUS = 8.0, M_DEATH_RADIUS = 11.0;
    /** A curse lasts this long, ticks for a second of it, and hurts this much a second; it spreads to anyone within {@link #CURSE_SPREAD} blocks of a cursed foe. */
    public static final int CURSE_TICKS = 200, CURSE_CAP = 16, WARD_TICKS = 140, WARD_STAGGER = 60;
    public static final double CURSE_SPREAD = 3.0;
    public static final float CURSE_DPS = 1.5f, WARD_FACTOR = 0.35f, WARD_BREAK_BONUS = 1.4f;

    private static final List<MoveRow> MEGICULA_ROWS = List.of(
            MoveRow.of(M_BOLT, "Curse Bolts", 20, 18, 100, 4, 26, 6),
            MoveRow.of(M_CLAW, "Hex Claw", 20, 16, 70, 0, 5.5, 6),
            MoveRow.of(M_LANE, "Dark Lance", 20, 20, 130, 5, 26, 5),
            MoveRow.crowd(M_FIELD, "Hex Field", 30, 22, 170, 3, 26, 4),
            MoveRow.crowd(M_AURA, "Rotting Aura", 20, 18, 160, 0, 8, 4),
            MoveRow.of(M_WARD, "Curse Ward", 30, 18, 420, 0, 48, 2),
            MoveRow.crowd(M_NOVA, "Curse Nova", 40, 24, 240, 0, 9, 4),
            MoveRow.ultimate(M_DEATH, "Withering Death", 60, 56, 1500, 0, 30, 5));

    public static List<MoveRow> megiculaRows() { return MEGICULA_ROWS; }

    /** Damage a curse deals each second to a foe with this much stage of power (1 to 4): a little more at each step. */
    public static float curseDps(int stage) { return CURSE_DPS * (1 + 0.25f * Math.max(0, Math.min(3, stage - 1))); }
}
