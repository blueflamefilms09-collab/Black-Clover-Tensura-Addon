package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.PartyTable.Kind;
import com.newuniverse.nusmp.skill.PartyTable.Move;

/**
 * Krena's own kit (docs/owner/summoner_pack/party/krena.md, numbers approved by the owner 22 Dec 2026). Pure data, tested by KrenaKitTest.
 * Extra flags read by {@link KrenaSkill}: mastery=x (unlocks at that mastery fraction), mount (rides a dragon follower), ride (only while mounted), mounted=n (range while mounted).
 */
public final class KrenaKit {
    private KrenaKit() {}

    public static final Move[] EXTRA = {
        new Move("limit", "Limit Break", Kind.BUFF, 1.25, 0, 1, 60, "dur=10,weak=5,speed"),
        new Move("slash", "Slash", Kind.STRIKE, 10, 4, 1, 4, ""),
        new Move("riposte", "Riposte", Kind.PARRY, 2.0, 0, 1, 12, "dur=1.5"),
        new Move("wind_step", "Wind Step", Kind.DASH, 8, 6, 1, 6, ""),
    };

    public static final Move[] UNIQUE = {
        new Move("true_slash", "True Slash", Kind.AREA, 14, 3, 1, 3, "arc"),
        new Move("flying_sword", "Flying Sword", Kind.LINE, 12, 24, 1, 6, ""),
        new Move("phoenix_break", "Phoenix Break", Kind.DASH, 20, 12, 1, 12, "ignite=6"),
        new Move("healing_sword", "Healing Sword", Kind.STRIKE, 8, 4, 1, 8, "selfheal=0.1"),
        new Move("overlord_sword", "Overlord Sword", Kind.AREA, 24, 3.5, 1, 18, "arc,breakshield,mastery=0.25"),
        new Move("guard_break", "Guard Break", Kind.STRIKE, 14, 4, 1, 10, "breakshield,mastery=0.75"),
    };

    public static final Move[] ULTIMATE = {
        new Move("limit", "Limit Break", Kind.BUFF, 1.25, 0, 1, 40, "dur=10,speed,free"),
        new Move("dragon_aura", "Dragon Aura", Kind.BUFF, 1.4, 0, 1, 60, "dur=20,speed"),
        new Move("mount_dragon", "Mount Dragon", Kind.BUFF, 0, 12, 1, 90, "mount"),
        new Move("super_charge", "Super Charge", Kind.DASH, 35, 20, 1, 16, "mounted=30"),
        new Move("rider_dive", "Rider Dive", Kind.AREA, 45, 5, 1, 20, "target=30,ignite=6,ride"),
        new Move("dimension_cut", "Dimension Cut", Kind.STRIKE, 28, 6, 1, 14, "pierce"),
        new Move("karma_flight", "Karma Flight", Kind.STRIKE, 25, 8, 1, 20, "karma"),
        new Move("wyrm_call", "Wyrm Call", Kind.AREA, 30, 8, 1, 30, "target=30,lift"),
    };

    /** The move list of a tier (0 Extra, 1 Unique, 2 Ultimate). */
    public static Move[] forTier(int tier) { return tier <= 0 ? EXTRA : tier == 1 ? UNIQUE : ULTIMATE; }

    /** Magicule cost of one cast: percent of max magicules and the floor (owner-approved 2 / 4 / 6 %). */
    public static double costPercent(int tier) { return tier <= 0 ? 2.0 : tier == 1 ? 4.0 : 6.0; }
    public static double costFloor(int tier) { return tier <= 0 ? 50.0 : tier == 1 ? 200.0 : 1000.0; }

    /** The mastery fraction a move needs (0 = from the start). */
    public static double unlockAt(Move m) { return m.num("mastery", 0.0); }

    /** The baked effect of a move (assets .../party_fx, tools/party/gen_fx.py); the Ultimate's Limit Break is gold. */
    public static String magic(String move, int tier) { return "party_krena_" + (tier == 2 && move.equals("limit") ? "limit_gold" : move); }
}
