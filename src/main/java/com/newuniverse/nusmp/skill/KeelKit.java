package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.PartyTable.Kind;
import com.newuniverse.nusmp.skill.PartyTable.Move;

/**
 * Keel's own kit (docs/owner/summoner_pack/party/keel.md). Pure data, tested by KeelKitTest.
 * Extra flags read by {@link KeelSkill}: mastery=x (unlocks at that mastery fraction), prayer (Holy Prayer: the next heal reaches everyone near).
 */
public final class KeelKit {
    private KeelKit() {}

    private static final Move PURIFY = new Move("purify", "Purify", Kind.CLEANSE, 0, 12, 1, 12, "one");

    public static final Move[] EXTRA = {
        new Move("tear", "Drop of God", Kind.HEAL, 1.0, 12, 1, 300, "one"),
        new Move("heal", "Heal", Kind.HEAL, 0.25, 12, 1, 15, "one"),
        PURIFY,
        new Move("prayer_light", "Prayer Light", Kind.AREA, 6, 8, 1, 10, "undead"),
    };

    public static final Move[] UNIQUE = {
        new Move("drops", "Drop of God", Kind.HEAL, 1.0, 12, 1, 300, "one"),
        new Move("heal", "Heal", Kind.HEAL, 0.25, 12, 1, 12, "one"),
        new Move("holy_wall", "Holy Wall", Kind.SHIELD, 60, 0, 1, 25, "dur=10"),
        new Move("undead_break", "Demon Break", Kind.AREA, 18, 6, 1, 10, "undeadx2"),
        new Move("blessing", "Blessing", Kind.HEAL, 0.05, 12, 1, 30, "team,regen,dur=15,mastery=0.5"),
        new Move("holy_prayer", "Holy Prayer", Kind.BUFF, 1.0, 0, 1, 30, "prayer,mastery=0.75"),
    };

    public static final Move[] ULTIMATE = {
        new Move("herb_garden", "Divine Herb Garden", Kind.HEAL, 0.05, 12, 1, 40, "team,regen,dur=20"),
        new Move("cure_all", "Cure-All", Kind.CLEANSE, 1.0, 12, 1, 60, "team,heal"),
        new Move("last_prayer", "Last Prayer", Kind.PRAYER, 0.5, 12, 1, 600, "dur=60"),
        new Move("sanctuary", "Sanctuary", Kind.SHIELD, 60, 0, 1, 20, "dur=10,resist"),
        new Move("undead_break", "Demon Break", Kind.AREA, 18, 6, 1, 8, "undeadx2"),
        new Move("holy_wall", "Holy Wall", Kind.SHIELD, 60, 0, 1, 20, "dur=10,resist"),
        new Move("drops", "Drop of God", Kind.HEAL, 1.0, 12, 1, 120, "one"),
    };

    /** The move list of a tier (0 Extra, 1 Unique, 2 Ultimate). */
    public static Move[] forTier(int tier) { return tier <= 0 ? EXTRA : tier == 1 ? UNIQUE : ULTIMATE; }

    /** Magicule cost: Drop of God 10 %, other heals 3 %, the rest 2 / 4 / 6 % by tier (the plan's numbers). */
    public static double costPercent(int tier, Move m) {
        if (m.id().equals("tear") || m.id().equals("drops")) return 10.0;
        return m.kind() == Kind.HEAL || m.kind() == Kind.CLEANSE ? 3.0 : KrenaKit.costPercent(tier);
    }
    public static double costFloor(int tier) { return KrenaKit.costFloor(tier); }

    /** The mastery fraction a move needs (0 = from the start). */
    public static double unlockAt(Move m) { return m.num("mastery", 0.0); }
}
