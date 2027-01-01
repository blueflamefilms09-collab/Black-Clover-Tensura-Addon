package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.skill.kit.KitCatalog;
import com.newuniverse.nusmp.skill.kit.KitSpec;

import java.util.ArrayList;
import java.util.List;

/**
 * Why (6.51.0, owner): a click on a card in the Collection opens its abilities, even for a card not won yet (so players can look through everything). Pure text, built from the same tables the follower uses (stats from
 * {@link FollowerStatRules}, skills from the kit catalog, the perk and lines from {@link FollowerFlavour}): what the screen shows is what the game does. No game class, so it is unit-tested.
 */
public final class GachaCardInfo {
    private GachaCardInfo() {}

    /** {@code kind}: 0 heading, 1 plain text, 2 skill name, 3 dim detail. */
    public record Line(int kind, String text) { }

    private static final String[] ROLE = {"Warrior", "Mage", "Archer", "Tank", "Healer"};
    private static final String[] RANK_WORD = {"SR", "SSR", "SSSR", "UR", "SUR"};

    public static String pretty(String id) {
        StringBuilder b = new StringBuilder();
        for (String w : id.split("_")) if (!w.isEmpty()) b.append(b.length() > 0 ? " " : "").append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        return b.toString();
    }

    /** The lines of a card's ability sheet, in reading order. {@code stars} is the stars the viewer owns (0 when not won). */
    public static List<Line> lines(GachaCards.Card c, int stars) {
        List<Line> l = new ArrayList<>();
        int tier = FollowerStatRules.tier(c.rarity());
        double power = FollowerStatRules.power(c.level());
        l.add(new Line(0, c.name() + "  (" + c.rarity() + ", " + ROLE[Math.max(0, Math.min(4, c.role()))] + ")"));
        l.add(new Line(1, "Health " + Math.round(FollowerStatRules.hp(power, stars)) + "   Damage " + String.format("%.1f", FollowerStatRules.damage(power, stars)) + "   Armor " + Math.round(FollowerStatRules.armor(tier))
                + "   Toughness " + Math.round(FollowerStatRules.toughness(tier))));
        FollowerFlavour.Lines ln = FollowerFlavour.LINES.get(c.id());
        if (ln != null) l.add(new Line(3, "“" + ln.summon() + "”"));
        FollowerFlavour.Perk pk = FollowerFlavour.PERKS.get(c.id());
        if (pk != null) l.add(new Line(1, "Right-click: " + pk.text() + "."));
        KitSpec.Kit kit = KitCatalog.of(c.id());
        if (kit != null) {
            l.add(new Line(0, "Own skills (" + kit.weapon() + "; " + kit.element() + ")"));
            for (KitSpec.Row r : kit.rows()) {
                l.add(new Line(2, r.name() + "  [" + r.kind().name().toLowerCase(java.util.Locale.ROOT) + "]"));
                l.add(new Line(3, r.text()));
            }
        } else if (FollowerStatRules.ownSkills(c.id()).isEmpty()) l.add(new Line(1, "Its own skills are still being made; until then it fights with its weapon."));
        else for (String s : FollowerStatRules.ownSkills(c.id())) l.add(new Line(2, pretty(s)));
        l.add(new Line(0, RANK_WORD[Math.max(0, Math.min(4, tier))] + " rank skills (always on)"));
        StringBuilder row = new StringBuilder();
        for (String s : FollowerStatRules.skills(tier)) { if (row.length() > 0) row.append(", "); row.append(pretty(s)); }
        l.add(new Line(3, row.toString()));
        return l;
    }
}
