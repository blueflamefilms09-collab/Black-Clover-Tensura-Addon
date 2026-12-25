package com.newuniverse.nusmp.arc.nameless;

import java.util.List;
import java.util.function.DoubleSupplier;

/**
 * Why: what winning against Nameless pays, as pure rules (no Minecraft type, unit tested). Every fighter who dealt at least {@link #MIN_SHARE} of his health earns ONE pick from the
 * Veldanava menu (a skill of the lich / undead / curse family, chosen by the player, never random) and rolls once for the Hollow Sovereign's Sceptre ({@link #SCEPTRE_CHANCE}, 3%).
 * The pool is a fixed, append-only list (the menu and the save data use the index); the skill ids are real Tensura skills and are checked against the registry at run time (a missing one is
 * greyed out, never crashes). Bounds: {@link #MAX_FIGHTERS} fighters are paid per kill, a player holds at most {@link #MAX_PENDING} unspent picks.
 */
public final class NamelessLoot {
    private NamelessLoot() {}

    public static final double SCEPTRE_CHANCE = 0.03;
    public static final double MIN_SHARE = 0.01;
    public static final int MAX_FIGHTERS = 16, MAX_PENDING = 9, MIN_GAP_TICKS = 10;

    /** One menu entry: the Tensura skill id, an English name and one line of what it does. */
    public record Entry(String id, String name, String blurb) {}

    /** Append only. */
    public static final List<Entry> POOL = List.of(
            new Entry("tensura:curse", "Curse", "Lay a lingering curse on a foe."),
            new Entry("tensura:fear", "Fear", "A cone of dread that cows the weak."),
            new Entry("tensura:mortal_fear", "Mortal Fear", "The dread of death itself; breaks the will to fight."),
            new Entry("tensura:create_lesser_undead", "Create Lesser Undead", "Raise skeletons and zombies to serve you."),
            new Entry("tensura:create_greater_undead", "Create Greater Undead", "Raise the stronger dead: wraiths and knights."),
            new Entry("tensura:darkness_elemental", "Darkness Elemental", "Command the dark; strengthens your darkness magic."),
            new Entry("tensura:shadow_motion", "Shadow Motion", "Step through shadow."),
            new Entry("tensura:gravity_field", "Gravity Field", "Crush a circle of ground under heavy gravity."),
            new Entry("tensura:poison", "Poison", "Poison that bites through armour."),
            new Entry("tensura:magicule_poison", "Magicule Poison", "Poison that eats a foe's magicules."),
            new Entry("tensura:instant_regeneration", "Instant Regeneration", "Close a deadly wound in an instant."),
            new Entry("tensura:self_regeneration", "Self Regeneration", "The body mends itself, slowly and always."),
            new Entry("tensura:blood_mist", "Blood Mist", "A mist that bleeds everything inside it."),
            new Entry("tensura:magic_resistance", "Magic Resistance", "Shrug off a share of every spell."),
            new Entry("tensura:dark_cube", "Dark Cube", "Lock a foe inside a cube of black."),
            new Entry("tensura:curse_bind", "Curse Bind", "A word that roots the target in place."),
            new Entry("tensura:true_darkness", "True Darkness", "A darkness that swallows light itself."),
            new Entry("tensura:death_tornado", "Death Tornado", "A whirl of withering that tears at the living."));

    /** True when a fighter earned a share: they dealt at least {@link #MIN_SHARE} of his maximum health. */
    public static boolean qualifies(double dealt, double maxHealth) {
        return maxHealth > 0.0 && dealt >= maxHealth * MIN_SHARE;
    }

    /** The sceptre roll of one fighter: {@code chance} of 0 or less never, 1 or more always. */
    public static boolean rollSceptre(double chance, DoubleSupplier rng) {
        if (!(chance > 0.0)) return false;
        return chance >= 1.0 || rng.getAsDouble() < chance;
    }

    /** Adds picks to a pending count, never past {@link #MAX_PENDING}, never below 0. */
    public static int addPending(int have, int add) {
        long v = (long) Math.max(0, have) + Math.max(0, add);
        return (int) Math.min(MAX_PENDING, v);
    }

    /** Whether a pick of this index is legal now: a valid index, a pick pending, the skill exists and the player does not own it yet. */
    public static boolean canPick(int index, int pending, long ownedMask, long availableMask) {
        if (index < 0 || index >= POOL.size() || pending <= 0) return false;
        long bit = 1L << index;
        return (availableMask & bit) != 0 && (ownedMask & bit) == 0;
    }
}
