package com.newuniverse.nusmp.arc.seabed;

import com.newuniverse.nusmp.arc.ArcCharacter;
import com.newuniverse.nusmp.arc.ArcSaga;
import com.newuniverse.nusmp.arc.early.MoveRow;
import com.newuniverse.nusmp.labyrinth.mega.Polarity;

import java.util.List;

/**
 * Why (5.49.0): Zarick (Chain Magic) and Zuta (Vine and Trap Magic) are the two Eye of the Midnight Sun members who invade the Seabed Temple with Vetto on the Despair Night
 * (design pack, Seabed Temple section on the invasion). Their numbers and move tables in one pure place, read by the boss classes and checked by {@code SeabedTableTest}.
 * Source: the owner's design pack (English fandom wiki was unreadable, HTTP 402); the kits follow it.
 */
public final class SeabedTable {
    private SeabedTable() {}

    public static final String ZARICK_ID = "zarick", ZUTA_ID = "zuta";

    public static final ArcCharacter ZARICK = ArcCharacter.boss(ZARICK_ID, "Zarick").title("of the Chains").source("Black Clover")
            .saga(ArcSaga.ELF_REINCARNATION).tier(2).colors(0x3A3A44, 0xB0B0C0).magic("chain").stats(2200, 18, 0.31, 9)
            .floors(Polarity.ABYSSAL, 40, 70).themes("abyss", "infernal_foundry", "drowned_crypt", "shadow", "spider_warrens")
            .after("vetto")
            .charter(0.25, "strengthen_body", "agility", "pain_resistance", "danger_sense", "magic_aura", "physical_attack_resistance")
            .lines("Chains do not need to hit twice. They only need to hold.",
                    "Heavy Chain! Feel the weight of it!",
                    "The chains... let go...")
            .build();

    public static final ArcCharacter ZUTA = ArcCharacter.boss(ZUTA_ID, "Zuta").title("of the Vines").source("Black Clover")
            .saga(ArcSaga.ELF_REINCARNATION).tier(2).colors(0x2A4A2A, 0x8AAA50).magic("plant").stats(2000, 16, 0.32, 8)
            .floors(Polarity.ABYSSAL, 40, 80).themes("verdant", "fungal_underdark", "spider_warrens", "haunted_manor", "abyss")
            .after("vetto")
            .charter(0.25, "strengthen_body", "agility", "pain_resistance", "danger_sense", "magic_aura", "self_regeneration")
            .lines("Mind where you step. The ground here listens to me.",
                    "Bind Vine! Rooted, aren't you?",
                    "My traps... all sprung...")
            .build();

    // ---- Zarick (Chain)
    public static final String Z_HEAVY = "heavy_chain", Z_SCORPIO = "scorpio_chain", Z_LASH = "chain_lash", Z_SNARE = "chain_snare", Z_SPIN = "chain_spin",
            Z_CAGE = "chain_cage", Z_RUSH = "shackle_rush", Z_STORM = "chain_storm";
    public static final float Z_HEAVY_HIT = 12f, Z_SCORPIO_HIT = 9f, Z_LASH_HIT = 7f, Z_SNARE_HIT = 8f, Z_SPIN_HIT = 9f, Z_CAGE_HIT = 10f, Z_RUSH_HIT = 10f, Z_STORM_HIT = 20f;
    public static final double Z_HEAVY_REACH = 5.0, Z_HEAVY_HALF = 0.9, Z_SCORPIO_LEN = 24, Z_SCORPIO_HALF = 1.0, Z_LASH_LEN = 18, Z_LASH_HALF = 1.0, Z_SNARE_RADIUS = 3.5,
            Z_SPIN_RADIUS = 6.5, Z_CAGE_RADIUS = 5.0, Z_RUSH_LEN = 14, Z_RUSH_HALF = 1.2, Z_STORM_RADIUS = 10.0;
    /** Sting Pull: a foe caught by the Scorpio Chain is dragged this many blocks toward him and poisoned this long. */
    public static final double PULL_BLOCKS = 8.0;
    public static final int POISON_TICKS = 80, SNARE_TICKS = 50;

    private static final List<MoveRow> ZARICK_ROWS = List.of(
            MoveRow.of(Z_HEAVY, "Heavy Chain", 20, 16, 70, 0, 5.5, 6),
            MoveRow.of(Z_SCORPIO, "Scorpio Chain", 20, 20, 130, 5, 26, 5),
            MoveRow.of(Z_LASH, "Chain Lash", 20, 16, 100, 4, 20, 5),
            MoveRow.of(Z_SNARE, "Chain Snare", 20, 20, 150, 3, 26, 4),
            MoveRow.crowd(Z_SPIN, "Chain Spin", 20, 18, 160, 0, 8, 4),
            MoveRow.crowd(Z_CAGE, "Chain Cage", 30, 24, 200, 3, 26, 4),
            MoveRow.of(Z_RUSH, "Shackle Rush", 30, 18, 150, 6, 22, 3),
            MoveRow.ultimate(Z_STORM, "Chain Storm", 60, 56, 1500, 0, 30, 5));

    public static List<MoveRow> zarickRows() { return ZARICK_ROWS; }

    // ---- Zuta (Vine and Trap)
    public static final String V_BIND = "bind_vine", V_TRAP = "trap_circle", V_WHIP = "thorn_whip", V_SEEDS = "seed_volley", V_WALL = "vine_wall", V_DECOY = "sleeping_decoy",
            V_DRAIN = "mana_drain", V_GARDEN = "overgrown_garden";
    public static final float V_BIND_HIT = 7f, V_TRAP_HIT = 8f, V_WHIP_HIT = 11f, V_SEED_HIT = 5f, V_WALL_HIT = 9f, V_DECOY_HIT = 9f, V_DRAIN_HIT = 6f, V_GARDEN_HIT = 18f;
    public static final double V_BIND_RADIUS = 3.0, V_TRAP_RADIUS = 4.0, V_WHIP_REACH = 5.0, V_WHIP_HALF = 0.9, V_WALL_LEN = 18, V_WALL_HALF = 1.2, V_DECOY_RADIUS = 7.0,
            V_DRAIN_RADIUS = 7.5, V_GARDEN_RADIUS = 11.0;
    /** Bind Vine roots for this long (4 s in the design pack); a foe in the Mana Drain loses this much of their health bar a second (kept small). */
    public static final int ROOT_TICKS = 80;

    private static final List<MoveRow> ZUTA_ROWS = List.of(
            MoveRow.of(V_BIND, "Bind Vine", 20, 20, 130, 3, 26, 5),
            MoveRow.of(V_TRAP, "Trap Circle", 20, 22, 150, 3, 26, 4),
            MoveRow.of(V_WHIP, "Thorn Whip", 20, 16, 70, 0, 5.5, 6),
            MoveRow.of(V_SEEDS, "Seed Volley", 20, 18, 100, 4, 26, 5),
            MoveRow.of(V_WALL, "Vine Wall", 20, 20, 140, 5, 24, 4),
            MoveRow.crowd(V_DECOY, "Sleeping Decoy", 30, 22, 190, 0, 26, 4),
            MoveRow.crowd(V_DRAIN, "Mana Drain", 20, 18, 160, 0, 9, 4),
            MoveRow.ultimate(V_GARDEN, "Overgrown Garden", 60, 56, 1500, 0, 30, 5));

    public static List<MoveRow> zutaRows() { return ZUTA_ROWS; }
}
