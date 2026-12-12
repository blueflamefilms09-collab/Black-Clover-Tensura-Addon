package com.newuniverse.nusmp.labyrinth.loot;

/**
 * Why: 5.13.0, the owner found too many drop-only items ("extra drop items") and asked for them either to get crafting recipes or to be replaced by regular Tensura drops such as coins.
 * Both are done: every finished item of the anime loot roster (meals, elixirs) now has a crafting recipe from the monster parts, and with {@code loot.extrasAsCoins} on (default) a roll that
 * would have left a finished food or a piece of pre-rolled gear pays Tensura coins instead, worth about what the item sells for. Monster parts keep dropping (they are the crafting
 * material). The items stay registered, so old worlds load; {@code extrasAsCoins=false} restores the old drops. This class is the pure half: the coin value of one replaced roll, in
 * bronze coins (the unit of {@code elite.hub.CoinKind}); the game side ({@link LootDrops}) pays it with {@code CoinWallet.stacksFor}.
 *
 * <p>Worst case (rule 11): one kill still rolls at most {@code maxDropsPerKill} (+3 for a boss) rows; each replaced row only changes the stack it adds into coin stacks, and all replaced rows of a
 * kill are paid as ONE amount in the best mix, so a kill adds at most 4 coin stacks (bronze, silver, gold, stellar) and never more entities than before. No tick work, no packet.
 */
public final class ExtraDropRules {
    private ExtraDropRules() {}

    /** Bronze coins per band for a food or elixir that would have dropped, and the base of a piece of gear. */
    public static final long FOOD_BASE = 12L, FOOD_PER_BAND = 8L, GEAR_BASE = 60L, GEAR_PER_BAND = 20L;

    /** true: this kind of drop is a finished item that is replaced by coins (the monster parts are not). */
    public static boolean replaced(LootTables.Kind kind) { return kind == LootTables.Kind.FOOD || kind == LootTables.Kind.GEAR; }

    /** The coin value, in bronze coins, that replaces one roll of {@code kind} on a floor band {@code band} (0 for a monster part); gear scales with its rarity's sell factor. */
    public static long coins(LootTables.Kind kind, int band, LootRarity rarity) {
        int b = Math.max(0, Math.min(band, 20));
        if (kind == LootTables.Kind.FOOD) return FOOD_BASE + FOOD_PER_BAND * b;
        if (kind == LootTables.Kind.GEAR) {
            double f = rarity == null ? 1.0 : rarity.sellFactor();
            return Math.round((GEAR_BASE + GEAR_PER_BAND * b) * f);
        }
        return 0L;
    }
}
