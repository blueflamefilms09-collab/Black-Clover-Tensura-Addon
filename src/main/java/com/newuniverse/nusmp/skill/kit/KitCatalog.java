package com.newuniverse.nusmp.skill.kit;

import com.newuniverse.nusmp.skill.kit.KitSpec.Active;
import com.newuniverse.nusmp.skill.kit.KitSpec.Arch;
import com.newuniverse.nusmp.skill.kit.KitSpec.Kind;
import com.newuniverse.nusmp.skill.kit.KitSpec.Kit;
import com.newuniverse.nusmp.skill.kit.KitSpec.PKind;
import com.newuniverse.nusmp.skill.kit.KitSpec.Passive;
import com.newuniverse.nusmp.skill.kit.KitSpec.Rank;
import com.newuniverse.nusmp.skill.kit.KitSpec.Row;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Why: the catalog of follower kits (docs/gacha/follower_kits.md): one {@link Kit} per Gacha follower that has custom skills, in table order, append-only (a row id is a save key: never renamed). The rows
 * live in {@code KitRowsSr / KitRowsSsr / KitRowsSssr}; this class holds the list, the lookups and the tiny builders they share. The Wavecaller Adept ("tidecaller") keeps its hand-written set and is not here.
 */
public final class KitCatalog {
    private KitCatalog() {}

    /** Every kit, SR first, then SSR, then SSSR, then UR and SUR (KitRowsUr, KitRowsSur, lane KIT-B). Append only. */
    public static final List<Kit> ALL = List.of(KitRowsSr.stonehide(), KitRowsSr.moonblade(), KitRowsSsr.cinderSage(), KitRowsSsr.galeLancer(), KitRowsSsr.auroraMaid(), KitRowsSssr.voidFletcher(), KitRowsSssr.warDoll(), KitRowsSssr.clockwork(),
            KitRowsUr.dawnbreaker(), KitRowsUr.emberArchmage(), KitRowsUr.winterfang(),
            KitRowsSur.hollowStar(), KitRowsSur.lastBulwark(), KitRowsSur.crimsonSovereign(), KitRowsSur.veilEmpress(), KitRowsSur.fenrir(),
            KitRowsSur2.worldTreeGuardian(), KitRowsSur2.eclipseQueen(), KitRowsSur2.heavenpiercer(), KitRowsSur2.primordialDragon(), KitRowsSur2.graceOfTheFirstDawn(),
            KitRowsSr2.hearthguard(), KitRowsSr2.thornbow(), KitRowsSr2.duskAcolyte(), KitRowsSr2.ironvine(), KitRowsSr2.sparkwright(), KitRowsSr2.mistwalker(),
            KitRowsSsr2.emberwing(), KitRowsSsr2.frostweaver(), KitRowsSsr2.sunpetal(), KitRowsSsr2.ravenshot(), KitRowsSsr2.graniteWarden(), KitRowsSsr2.tempestDancer(), KitRowsSsr2.runebound(),
            KitRowsSssr2.abyssHarpooner(), KitRowsSssr2.stormcallerRegent(), KitRowsSssr2.phoenixVestal(), KitRowsSssr2.obsidianJuggernaut(), KitRowsSssr2.shadowRonin(), KitRowsSssr2.starforgeArtificer(),
            KitRowsUr2.dragonbaneTemplar(), KitRowsUr2.tempestArchon(), KitRowsUr2.verdantOracle(), KitRowsUr2.nightfallHuntress(), KitRowsUr2.titanOfAsh(), KitRowsUr2.celestialLancer());

    private static final Map<String, Kit> BY_CARD = new LinkedHashMap<>();
    static { for (Kit k : ALL) BY_CARD.put(k.card(), k); }

    /** The kit of a card id, or null (the Adept and the cards without a kit yet). */
    public static Kit of(String card) { return card == null ? null : BY_CARD.get(card); }

    /** Every skill row of every kit, in table order: what gets registered. */
    public static List<Row> rows() { List<Row> l = new ArrayList<>(); for (Kit k : ALL) l.addAll(k.rows()); return l; }

    /** The kit a skill row id belongs to, or null. */
    public static Kit kitOfRow(String rowId) { for (Kit k : ALL) for (Row r : k.rows()) if (r.id().equals(rowId)) return k; return null; }

    public static Row row(String rowId) { for (Kit k : ALL) for (Row r : k.rows()) if (r.id().equals(rowId)) return r; return null; }

    /** The gifts of a card (level, skill id), empty for a card with no kit. */
    public static List<KitRules.Gift> gifts(String card) { Kit k = of(card); return k == null ? List.of() : KitRules.gifts(k); }

    /** True when the card loves the item. */
    public static boolean loves(String card, String itemId) { Kit k = of(card); return k != null && k.loved().contains(itemId); }

    // ---------------------------------------------------------------- tiny builders for the row files
    static Active a(String id, String name, String text, Arch arch, double cost, int cooldown) { return Active.of(id, name, text, arch, cost, cooldown); }

    static Passive p(String id, String name, String text, PKind kind, int amp, double radius) { return new Passive(id, name, text, kind, amp, radius); }

    static Row unique(String id, String name, String text, List<Passive> passives, List<Active> actives) { return new Row(id, name, text, Kind.UNIQUE, passives, actives); }

    static Row ultimate(String id, String name, String text, List<Passive> passives, List<Active> actives) { return new Row(id, name, text, Kind.ULTIMATE, passives, actives); }

    static Row extra(String id, String name, String text, Active active) { return new Row(id, name, text, Kind.EXTRA, List.of(), List.of(active)); }

    static Row extra(String id, String name, String text, Passive passive) { return new Row(id, name, text, Kind.EXTRA, List.of(passive), List.of()); }

    static Kit kit(String card, Rank rank, int rgb, String weapon, String element, List<Row> rows, String... loved) { return new Kit(card, rank, rgb, weapon, element, rows, List.of(loved)); }
}
