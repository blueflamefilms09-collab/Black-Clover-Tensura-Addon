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
            new Entry("tensura:death_tornado", "Death Tornado", "A whirl of withering that tears at the living."),
            new Entry("tensura:paralysis", "Paralysis", "Your blows lock the bodies of those they hit."),
            new Entry("tensura:shadow_bind", "Shadow Bind", "Binds a foe that stands in shadow."),
            new Entry("tensura:darkness_cannon", "Darkness Cannon", "A long beam of darkness that breaks armour."),
            new Entry("tensura:corrosion", "Corrosion", "Your blows eat away armour and flesh."),
            new Entry("tensura:black_flame", "Black Flame", "Breathe black flames, fireballs and hell flares at your enemies."),
            new Entry("tensura:hellfire", "Hellfire", "A sphere of hellfire that burns everything in a small place."),
            new Entry("tensura:gravity_domination", "Gravity Domination", "Your gravity crushes far harder, and you fly freely."),
            new Entry("tensura:ultraspeed_regeneration", "Ultraspeed Regeneration", "Your body heals at a speed that seems impossible."),
            new Entry("tensura:infinite_regeneration", "Infinite Regeneration", "Spend magicules and come back from almost any wound."),
            new Entry("tensura:reaper", "Reaper", "Turn small and swift, see every foe, and end one with a single strike."),
            new Entry("tensura:magic_darkness_transform", "Magic Darkness Transform", "Opens darkness magic and makes every dark attack stronger."));

    /** The old list screen shows only the first entries, the ones it always had. */
    public static final int OLD_POOL = 18;

    // ---------------------------------------------------------------- the skills by difficulty (step of the mode ladder: 0 Normal, 1 Trial, 2 Purgatory, 3 Abyss, 4 Hell)
    /** What each difficulty can offer. The last list is only for a great fight on Hell. */
    static final List<List<String>> BY_STEP = List.of(
            List.of("poison", "paralysis", "self_regeneration", "curse", "create_lesser_undead"),
            List.of("shadow_motion", "magic_resistance", "curse_bind", "gravity_field", "shadow_bind"),
            List.of("create_greater_undead", "dark_cube", "blood_mist", "darkness_cannon", "corrosion"),
            List.of("true_darkness", "mortal_fear", "black_flame", "hellfire"),
            List.of("gravity_domination", "ultraspeed_regeneration", "infinite_regeneration", "reaper"),
            List.of("magic_darkness_transform"));
    private static final int[] COUNT = {2, 3, 3, 4, 4};

    static int index(String name) { for (int i = 0; i < POOL.size(); i++) if (POOL.get(i).id().equals("tensura:" + name)) return i; return -1; }
    public static int count(int step) { return COUNT[Math.max(0, Math.min(COUNT.length - 1, step))]; }

    /**
     * The skills one player may choose from: {@link #count} of them from the list of their difficulty, drawn at random. Skills they own or this game does not have are left out; the lists below fill the gaps, and
     * only when even those are empty the lists above (a pick is never worthless). {@code great}: one more from the next harder list, always last. Never the same skill twice.
     */
    public static int[] draw(int step, boolean great, long owned, long available, java.util.function.IntUnaryOperator below) {
        step = Math.max(0, Math.min(COUNT.length - 1, step)); long free = available & ~owned; java.util.ArrayList<Integer> out = new java.util.ArrayList<>(); int want = count(step);
        for (int l = step; l >= 0 && out.size() < want; l--) take(out, l, want, free, below);
        for (int l = step + 1; l < BY_STEP.size() - 1 && out.isEmpty(); l++) take(out, l, want, free, below);
        int n = out.size(); if (great) take(out, step + 1, n + 1, free, below);
        return out.stream().mapToInt(Integer::intValue).toArray();
    }
    private static void take(List<Integer> out, int list, int upTo, long free, java.util.function.IntUnaryOperator below) {
        java.util.ArrayList<Integer> l = new java.util.ArrayList<>();
        for (String s : BY_STEP.get(list)) { int i = index(s); if (i >= 0 && (free >> i & 1L) != 0 && !out.contains(i)) l.add(i); }
        while (out.size() < upTo && !l.isEmpty()) out.add(l.remove(below.applyAsInt(l.size())));
    }
    /** A great fight: the player did not fall in it and dealt at least an equal share of his health (alone: not falling is enough). */
    public static boolean great(double dealt, double maxHealth, int fighters, boolean fell) { return !fell && (fighters <= 1 || dealt >= maxHealth / fighters); }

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
