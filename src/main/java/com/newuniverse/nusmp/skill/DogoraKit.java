package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.PartyTable.Kind;
import com.newuniverse.nusmp.skill.PartyTable.Move;

/**
 * Dogora's own kit (docs/owner/summoner_pack/party/dogora.md, numbers approved by the owner 22 Dec 2026). Pure data, tested by DogoraKitTest.
 * Extra flags read by {@link DogoraSkill}: mastery=x (unlocks at that mastery fraction), shield (needs a shield), stun=s, spirit (no knockback), kagutsuchi (hits burn, fire heals), dual (hits strike again at half).
 */
public final class DogoraKit {
    private DogoraKit() {}

    public static final Move[] EXTRA = {
        new Move("might", "Full Might", Kind.MIGHT, 3.0, 0, 1, 30, "cost=0.2"),
        new Move("heavy_blow", "Heavy Blow", Kind.STRIKE, 12, 4, 1, 6, ""),
        new Move("ground_cleave", "Ground Cleave", Kind.LINE, 10, 10, 1, 8, ""),
        new Move("war_roar", "War Roar", Kind.AREA, 0, 6, 1, 20, "slow,dur=4"),
    };

    public static final Move[] UNIQUE = {
        new Move("heavy_blow", "Heavy Blow", Kind.STRIKE, 16, 4, 1, 5, ""),
        new Move("blast_break", "Blast Break", Kind.AREA, 14, 5, 1, 9, "lift"),
        new Move("slaughter", "Slaughter", Kind.STRIKE, 6, 4, 5, 10, ""),
        new Move("peerless_slash", "Peerless Slash", Kind.AREA, 12, 4, 1, 10, "mastery=0.25"),
        new Move("fighting_spirit", "Fighting Spirit", Kind.BUFF, 1.2, 0, 1, 45, "dur=15,spirit,mastery=0.5"),
        new Move("shield_bash", "Shield Bash", Kind.STRIKE, 8, 4, 1, 12, "shield,stun=1,mastery=0.75"),
    };

    public static final Move[] ULTIMATE = {
        new Move("might", "Full Might", Kind.MIGHT, 3.0, 0, 1, 25, "cost=0.1"),
        new Move("exploding_flame", "Exploding Flame Strike", Kind.AREA, 50, 6, 1, 25, "ignite=8"),
        new Move("formation_breaker", "Formation Breaker", Kind.AREA, 10, 8, 1, 20, "breakshield"),
        new Move("asura_double_hit", "Asura Double Hit", Kind.STRIKE, 22, 5, 2, 12, ""),
        new Move("molten_hide", "Molten Hide", Kind.SHIELD, 40, 0, 1, 30, "dur=12"),
        new Move("kagutsuchi", "Kagutsuchi Awakening", Kind.BUFF, 1.0, 0, 1, 60, "dur=20,kagutsuchi"),
        new Move("dual_axes", "Dual Axes", Kind.BUFF, 1.0, 0, 1, 40, "dur=10,dual"),
        new Move("peerless_slash", "Peerless Slash", Kind.AREA, 16, 4, 1, 8, "ignite=4"),
    };

    /** The move list of a tier (0 Extra, 1 Unique, 2 Ultimate). */
    public static Move[] forTier(int tier) { return tier <= 0 ? EXTRA : tier == 1 ? UNIQUE : ULTIMATE; }

    /** Magicule cost of one cast: percent of max magicules and the floor (owner-approved 2 / 4 / 6 %, as Krena). */
    public static double costPercent(int tier) { return KrenaKit.costPercent(tier); }
    public static double costFloor(int tier) { return KrenaKit.costFloor(tier); }

    /** The mastery fraction a move needs (0 = from the start). */
    public static double unlockAt(Move m) { return m.num("mastery", 0.0); }

    /** The baked effect of a move (assets .../party_fx, tools/party/gen_fx.py); the Ultimate's Peerless Slash burns. */
    public static String magic(String move, int tier) { return "party_dogora_" + (tier == 2 && move.equals("peerless_slash") ? "peerless_fire" : move); }
}
