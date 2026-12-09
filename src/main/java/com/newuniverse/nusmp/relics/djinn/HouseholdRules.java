package com.newuniverse.nusmp.relics.djinn;

import java.util.List;

/**
 * Household Vessels and where Seals come from (pure). An owner may lend a fraction of the Djinn to two allies at the most; the ally gets only the
 * Lesser Summon and their assimilation rises with use (see {@link DjinnPhaseRules}). The Djinn still belongs to the owner: the one-per-type rule
 * is untouched, and an ally who already holds a Spirit or a Devil (and wears no multi-bond relic) cannot be lent it.
 */
public final class HouseholdRules {
    private HouseholdRules() {}

    public enum Verdict { OK, NOT_OWNER, SELF, FULL, ALREADY, ALLY_BONDED, ALLY_HAS_DJINN }

    public static Verdict invite(boolean isOwner, boolean self, int members, boolean alreadyMember, int allyHeldMask, boolean allyMulti) {
        if (!isOwner) return Verdict.NOT_OWNER;
        if (self) return Verdict.SELF;
        if (alreadyMember) return Verdict.ALREADY;
        if (members >= DjinnPhaseRules.HOUSEHOLD_MAX) return Verdict.FULL;
        if ((allyHeldMask & BondRules.DJINN) != 0) return Verdict.ALLY_HAS_DJINN;
        if (!BondRules.canBind(allyHeldMask, BondRules.DJINN, allyMulti)) return Verdict.ALLY_BONDED;
        return Verdict.OK;
    }

    /**
     * Which sleeping Djinn a boss reward or a vault hands out: the roll (uniform [0,1)) picks among those nobody holds and no Seal exists for.
     * Null if there is none left.
     */
    public static Djinn pickSleeping(List<Djinn> sleeping, double roll) {
        if (sleeping.isEmpty()) return null;
        int i = (int) Math.floor(Math.max(0.0, Math.min(0.999999, roll)) * sleeping.size());
        return sleeping.get(i);
    }

    /** The chance a Treasury / vault chest holds a Seal: 3 in 100 (and only if some Djinn still sleeps). */
    public static final double VAULT_CHANCE = 0.03;

    /** The floor bosses that drop a Seal the first time they fall in a world (the Nexus zone names). */
    public static boolean isSealBoss(String zoneName) {
        return "GOLIATH_PIT".equals(zoneName) || "CHARYBDIS_BASIN".equals(zoneName) || "UNDERWORLD_GATE".equals(zoneName) || "MONARCH_VAULT".equals(zoneName);
    }

    /** Server ticks a Seal may go unseen (not in an inventory, not an item entity) before its Djinn sleeps again: 7 days of running time. */
    public static final long SEAL_LOST_AFTER = 7L * 24L * 3600L * 20L;

    // ---------------------------------------------------------------- Dual Djinn (Belial rework 2): Belial and Zagan, both Life Magic
    /**
     * Is this a dual link: the ally owns the canon Belial and the Djinn lent is Zagan (the setting {@code belial.dualDjinn} on)? Then the ally keeps Belial as their one bond and is only
     * added to Zagan's household in the ledger: no second Djinn record, no second engine state. The owner of Zagan still holds one Djinn and lends it as before.
     */
    public static boolean dualLink(boolean setting, boolean allyOwnsCanonBelial, Djinn lent) { return setting && allyOwnsCanonBelial && lent == Djinn.ZAGAN; }

    /** The ally's held-bonds mask for {@link #invite}: a dual link does not count the ally's own Djinn as "already carries a Djinn" (a Spirit or a Devil still does). */
    public static int allyMaskFor(int allyHeldMask, boolean dualLink) { return dualLink ? allyHeldMask & ~BondRules.DJINN : allyHeldMask; }

    // ---------------------------------------------------------------- 5.36.0: the link
    /** How near a member must be to the owner for the link and the steadying, in blocks. */
    public static final double LINK_RADIUS = 48.0;

    /**
     * The boons the owner's Equip lends each household member within {@link #LINK_RADIUS}, by the owner's phase (1 Lesser, 2 Half, 3 Full, 4 Extreme): none for the Lesser Summon, Speed for the Half, plus
     * Resistance and Regeneration for the Full, plus Strength for the Extreme Magic. Effect ids; the engine applies them for a few seconds at a time, level I.
     */
    public static List<String> linkBoons(int ownerPhase) {
        if (ownerPhase >= DjinnPhaseRules.EXTREME) return List.of("minecraft:speed", "minecraft:resistance", "minecraft:regeneration", "minecraft:strength");
        if (ownerPhase >= DjinnPhaseRules.FULL) return List.of("minecraft:speed", "minecraft:resistance", "minecraft:regeneration");
        if (ownerPhase >= DjinnPhaseRules.HALF) return List.of("minecraft:speed");
        return List.of();
    }
}
