package com.newuniverse.nusmp.skill.rules;

import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Which party moves need their hero's weapon in hand (owner: "certain ones should function without the weapons, but certain ones won't because of common sense"). A move that IS a weapon blow or shot needs it;
 * roars, buffs, heals, shields, steps, kicks and small cantrips do not. Merle, Luke, Rosalina and Shia need none. Pure data, tested by PartyWeaponsTest; server setting partyWeapons turns the rule off.
 */
public final class PartyWeapons {
    private PartyWeapons() {}

    public enum Weapon { SWORD("a sword"), AXE("an axe"), STAFF("a staff or wand"), BOW("a bow or crossbow"), SPEAR("a spear or trident");
        public final String say; Weapon(String say) { this.say = say; } }

    private record Rule(Weapon weapon, Set<String> moves) {}

    private static final Map<String, Rule> RULES = Map.of(
        "krena", new Rule(Weapon.SWORD, Set.of("slash", "guard_break", "flying_sword", "crescent_wave", "healing_sword", "mending_edge", "phoenix_dive", "phoenix_break", "riposte", "true_slash", "overlord_sword", "dimension_cut", "karma_flight", "rider_dive")),
        "dogora", new Rule(Weapon.AXE, Set.of("heavy_blow", "ground_cleave", "reavers_frenzy", "bleeding_edge", "slaughter", "blast_break", "quake_break", "exploding_flame", "asura_double_hit", "formation_breaker", "peerless_slash")),
        "cecile", new Rule(Weapon.STAFF, Set.of("star_drop", "meteor", "great_meteor", "twin_meteor", "abyss", "gravity_well", "arcane_chain", "prism_bolt")),
        "keel", new Rule(Weapon.STAFF, Set.of("radiant_smite", "undead_break")),
        "sophie", new Rule(Weapon.STAFF, Set.of("four_spirits")),
        "formar", new Rule(Weapon.BOW, Set.of("piercing_light", "arrow", "fire_dragon_shot", "hard_shot", "gale_barrage", "barrage", "falling_star")),
        "igunomas", new Rule(Weapon.SPEAR, Set.of("fierce_slash", "slash", "thrust")));

    /** The weapon this move of this hero needs, or null. */
    public static Weapon needed(String hero, String move) { Rule r = RULES.get(hero); return r != null && r.moves().contains(move) ? r.weapon() : null; }

    /** Every move id the rules name for a hero (for the test). */
    public static Set<String> listed(String hero) { Rule r = RULES.get(hero); return r == null ? Set.of() : r.moves(); }

    private static final Pattern P_SWORD = Pattern.compile("(sword|katana|blade|rapier)$"), P_AXE = Pattern.compile("(^|_|great|battle)axe$"), P_BOW = Pattern.compile("bow$"),
        P_STAFF = Pattern.compile("(staff|wand|scepter|sceptre)$|^(staff|wand|scepter|sceptre)_of?_"), P_SPEAR = Pattern.compile("(spear|lance|trident)$");

    /** True when an item's id reads as that weapon, so this mod's and other mods' weapons count without a list (a staff charm or a bowl does not). */
    public static boolean named(Weapon w, String path) {
        Pattern x = switch (w) { case SWORD -> P_SWORD; case AXE -> P_AXE; case STAFF -> P_STAFF; case BOW -> P_BOW; case SPEAR -> P_SPEAR; };
        return x.matcher(path).find();
    }
}
