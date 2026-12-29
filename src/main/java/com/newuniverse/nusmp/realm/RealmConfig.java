package com.newuniverse.nusmp.realm;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Why (5.33.0): the switches of the realm gates, server side because they change what happens in the world ({@code anime_multiverse/realms-server.toml}, section {@code [realms]}). Plain
 * {@code define} / {@code defineInRange} only, every reader goes through {@link #get}, which answers the default while the spec is not loaded yet.
 */
public final class RealmConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED, TEARS, BUILD_ON_ENTRY, EP_GATE;
    public static final ModConfigSpec.DoubleValue WITCHES_EP, SEA_EP;
    public static final ModConfigSpec.DoubleValue TEAR_CHANCE;
    public static final ModConfigSpec.BooleanValue WITCH_BIOMES_ONLY, SEA_DEEP_ONLY;
    public static final ModConfigSpec.IntValue BOSS_RESPAWN_MINUTES, MAX_TEARS_NOW, TEAR_SPACING, TEAR_ROLL_MINUTES;
    public static final ModConfigSpec.BooleanValue WITCH_FIGHT, TEMPLE_GAME, ELF_EVENT, ELF_PVP, ELF_PALACE, QUEEN_YIELD, SEA_FULL_MOON, TEMPLE_WISH, WITCH_COUNTERS, VETTO_PHASES;
    public static final ModConfigSpec.DoubleValue SOUL_CHANCE;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("realms");
        ENABLED = b.comment("The Witches' Forest and the Hidden Sea Temple: the gates, the tears and the dimensions. Off: nobody can go in (those already inside can still walk out).")
                .define("enabled", true);
        TEARS = b.comment("Little tears open near players in forests and oceans of the Overworld and lead to the realms. Off: only a Gate Sigil (or an admin) opens a way.")
                .define("tears", true);
        TEAR_CHANCE = b.comment("The chance that a tear opens at one roll (one roll per player every three minutes, in a matching biome, when no tear is already near).")
                .defineInRange("tearChance", 0.35, 0.0, 1.0);
        WITCH_BIOMES_ONLY = b.comment("6.2.2: natural Witches' Forest tears open only in dark forest, swamp and mangrove swamp biomes (false: any forest, the old rule).").define("witchBiomesOnly", true);
        SEA_DEEP_ONLY = b.comment("6.2.3: natural Sea Temple tears open only in deep ocean biomes (false: any ocean, the old rule).").define("seaDeepOnly", true);
        MAX_TEARS_NOW = b.comment("6.1.0: the most natural tears and gates open on the whole server at once (the old fixed number was 24, which made them seem to be everywhere).").defineInRange("maxTears", 4, 0, 24);
        TEAR_SPACING = b.comment("6.1.0: the least distance (blocks) between a new tear and any other tear (the old fixed gap was 48).").defineInRange("tearSpacing", 300, 16, 3000);
        TEAR_ROLL_MINUTES = b.comment("6.1.0: minutes between two tear rolls of one player (the old fixed gap was 3).").defineInRange("tearRollMinutes", 30, 1, 600);
        BUILD_ON_ENTRY = b.comment("The first player to enter a realm builds its village or temple (once, about 20 chunks, a few seconds). Off: nothing is built and the realm is bare terrain.")
                .define("buildOnEntry", true);
        BOSS_RESPAWN_MINUTES = b.comment("Minutes before the boss of a realm stands again after it fell.")
                .defineInRange("bossRespawnMinutes", 60, 5, 1440);
        EP_GATE = b.comment("5.35.0: a realm asks for Tensura Existence Points (EP) to be entered. Below the number the tear or gate refuses you. Creative players and operators' /multiverse realm enter ignore it. Off: anyone may enter.")
                .define("epGate", true);
        WITCHES_EP = b.comment("EP needed to enter the Witches' Forest.").defineInRange("witchesEp", 250_000.0, 0.0, 1.0e15);
        SEA_EP = b.comment("EP needed to enter the Hidden Sea Temple.").defineInRange("seaEp", 1_000_000.0, 0.0, 1.0e15);
        WITCH_FIGHT = b.comment("5.44.0: the Witch Queen fights with blood magic (scythe, scaffold, puppet, cocoon, crows). Off: she keeps only her older pocket-boss moves.").define("witchFight", true);
        TEMPLE_GAME = b.comment("5.44.0: Gifso's Temple Battle Royale in the Hidden Sea Temple (/multiverse realm game). Off: the command refuses.").define("templeGame", true);
        ELF_EVENT = b.comment("5.47.0: the Elf Reincarnation event (/multiverse elves start). Off: the command refuses.").define("elfEvent", true);
        ELF_PVP = b.comment("5.47.0: an elf that has taken over a player may also strike other players. false (default): it hits only monsters.").define("elfPvp", false);
        ELF_PALACE = b.comment("5.48.0: the elf event's palace and finale are fought in the Shadow Palace dimension. false: the old stage fight.").define("elfPalace", true);
        QUEEN_YIELD = b.comment("5.49.0: the Witch Queen concedes at 12% health (like in the story) instead of fighting to the death; she is then finished off with her rewards. false: she fights on.").define("queenYield", true);
        SEA_FULL_MOON = b.comment("5.49.0: the Seabed Temple can only be entered on a full-moon night (the currents weaken). Operators, creative players and Anti-Magic holders are exempt. false (default): enter any time.").define("seaFullMoon", false);
        TEMPLE_WISH = b.comment("5.49.0: the winners of Gifso's game also choose one wish (/multiverse realm wish). false: only the fixed prize.").define("templeWish", true);
        VETTO_PHASES = b.comment("5.51.0: Vetto fights in two phases: Beast Magic, then below 50% health a Despair form with a weakening roar (stronger and faster). false: the single 5.44.0 phase.").define("vettoPhases", true);
        WITCH_COUNTERS = b.comment("5.50.0: counters to the Witch Queen: Anti-Magic frees you from her Puppet and Scaffold, a puppet who hurts themselves is freed, a hit from a wet attacker (water magic) strips one Crow shield and weakens her next Blood Cocoon. false: the 5.44.0 rules.").define("witchCounters", true);
        SOUL_CHANCE = b.comment("5.47.0: the chance that a player carries a hidden elf soul (rolled once, the first time they log in). 0 = nobody.").defineInRange("elfSoulChance", 0.08, 0.0, 1.0);
        b.pop();
        SPEC = b.build();
    }

    private RealmConfig() {}

    public static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }
}
