package com.newuniverse.nusmp.cloak;

import com.newuniverse.nusmp.classarmour.ClassArmourRules.Bonus;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What can be sewn into a cloak (owner, 2026-12-28: "those cores can be used in the crafting process ... to give them passive effects", three at most) and what it does: one of the set bonuses of the class armours,
 * at a share (percent) of a full set: 50 for devil, boss and SS cores, 35 for spirit cores and rare monster parts, 20 and less for common ones. An effect counts once in a cloak. Pure.
 */
public final class CloakCores {
    private CloakCores() {}

    public static final int MOST = 3;
    public record Core(Bonus bonus, int percent) {}
    private static final Map<String, Core> ALL = new LinkedHashMap<>();

    private static void mod(String id, Bonus b, int percent) { ALL.put("anime_multiverse:" + id, new Core(b, percent)); }
    private static void tensura(String id, Bonus b, int percent) { ALL.put("tensura:" + id, new Core(b, percent)); }

    static {
        mod("spirit_core_fire", Bonus.EMBER, 35); mod("spirit_core_water", Bonus.CLERIC, 35); mod("spirit_core_wind", Bonus.RANGER, 35); mod("spirit_core_earth", Bonus.WARRIOR, 35); mod("spirit_core_light", Bonus.PALADIN, 35); mod("spirit_core_dark", Bonus.ASSASSIN, 35);
        mod("devil_core_liebe", Bonus.RUNE, 50); mod("devil_core_zagred", Bonus.SORCERER, 50); mod("devil_core_megicula", Bonus.HEX, 50); mod("devil_core_lucifero", Bonus.WARRIOR, 50); mod("devil_core_beelzebub", Bonus.NINJA, 50);
        mod("devil_core_astaroth", Bonus.SAMURAI, 50); mod("devil_core_lilith", Bonus.KNIGHT, 50); mod("devil_core_nahamah", Bonus.EMBER, 50); mod("devil_core_walgner", Bonus.BERSERKER, 50);
        mod("core_aegis", Bonus.PALADIN, 50); mod("core_striker", Bonus.FIGHTER, 50); mod("core_wellspring_magicule", Bonus.MAGE, 50); mod("core_wellspring_aura", Bonus.ROGUE, 50); mod("core_wellspring_ki", Bonus.MONK, 50); mod("core_wellspring_nihility", Bonus.NECROMANCER, 50); mod("core_ascendant", Bonus.NOBLE, 50);
        mod("shadow_core", Bonus.WARLOCK, 35); mod("golem_core", Bonus.KNIGHT, 20); mod("slime_core", Bonus.DRUID, 20); mod("gel_core", Bonus.ARCHER, 20); mod("wraith_essence", Bonus.STAR, 20);
        String[] ranks = {"e", "d", "c", "b", "a", "aa", "s", "ss"}; int[] part = {8, 12, 16, 20, 26, 32, 40, 50};
        for (int i = 0; i < 8; i++) { mod("core_" + ranks[i] + "_standard", Bonus.MAGE, part[i]); mod("core_" + ranks[i] + "_beast", Bonus.BERSERKER, part[i]); mod("core_" + ranks[i] + "_ancient", Bonus.MAGE_ROBE, part[i]); }
        tensura("daemon_core", Bonus.HEX, 50); tensura("daemon_essence", Bonus.WARLOCK, 35); tensura("charybdis_scale", Bonus.PALADIN, 35); tensura("unicorn_horn", Bonus.CLERIC, 35); tensura("blade_tiger_tail", Bonus.SAMURAI, 35); tensura("beast_horn", Bonus.MONK, 20);
        tensura("armorsaurus_scale", Bonus.WARRIOR, 20); tensura("knight_spider_carapace", Bonus.KNIGHT, 35); tensura("spider_fang", Bonus.SWARM, 35); tensura("centipede_stinger", Bonus.STORM, 20); tensura("serpent_scale", Bonus.NINJA, 20); tensura("sissie_tooth", Bonus.ROGUE, 20); tensura("giant_bat_wing", Bonus.THIEF, 35);
        tensura("low_quality_magic_crystal", Bonus.MAGE, 8); tensura("medium_quality_magic_crystal", Bonus.MAGE, 16); tensura("high_quality_magic_crystal", Bonus.MAGE, 26);
    }

    public static Map<String, Core> all() { return Collections.unmodifiableMap(ALL); }
    public static Core of(String id) { return ALL.get(id); }

    /** Whatever was sent: only things that can be sewn in, each effect once, {@code most} at most, in the order they came. */
    public static List<String> clean(Collection<String> ids, int most) {
        List<String> out = new ArrayList<>(); EnumSet<Bonus> seen = EnumSet.noneOf(Bonus.class);
        for (String id : ids) { Core c = ALL.get(id); if (c != null && out.size() < Math.min(MOST, most) && seen.add(c.bonus())) out.add(id); }
        return List.copyOf(out);
    }

    /** What the cores of one cloak give: the share of a full set per effect. */
    static Map<Bonus, Double> shares(List<String> cores, int most, double strength) {
        Map<Bonus, Double> m = new EnumMap<>(Bonus.class);
        if (strength > 0) for (String id : clean(cores, most)) { Core c = of(id); m.put(c.bonus(), c.percent() / 100.0 * strength); }
        return m;
    }
}
