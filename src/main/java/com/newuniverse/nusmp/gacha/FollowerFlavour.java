package com.newuniverse.nusmp.gacha;

import java.util.List;
import java.util.Map;

/**
 * Why (6.27.0, owner): every card follower speaks a line when it is summoned and when it falls, and has its own sprint + right-click interaction (replaces the generic high five). Pure data and rules,
 * no Minecraft types: effects are vanilla effect ids resolved by the server code ({@link FollowerPerks}). Lines are chat text only (owner choice; no audio). Buffs are short (at most 10 s) and capped.
 */
public final class FollowerFlavour {
    private FollowerFlavour() {}

    public record Lines(String summon, String death) { }
    public record Eff(String id, int seconds, int amp) { }
    /** {@code particle}: a short particle name; {@code area}: "", "burn" (light fire on hostiles within 5 blocks) or "glow" (outline hostiles within 16); {@code heal}: hearts of healing. */
    public record Perk(List<Eff> effects, String particle, String area, float heal, String text) { }

    public static final int PERK_COOLDOWN_TICKS = 600, MAX_SECONDS = 10, AREA_CAP = 8, NEAR = 24;

    private static Eff e(String id, int s, int a) { return new Eff("minecraft:" + id, s, a); }

    public static final Map<String, Lines> LINES = Map.ofEntries(
            Map.entry("stonehide", new Lines("Point me at it. I'll be the wall.", "Wall's... cracked. Keep going.")),
            Map.entry("moonblade", new Lines("The moon's out. Shall we dance?", "One more... step...")),
            Map.entry("tidecaller", new Lines("The tide answers me. And you.", "Back to the sea, then.")),
            Map.entry("cinder_sage", new Lines("Ah, a new fire to tend.", "Ash returns to ash. Mind the embers.")),
            Map.entry("gale_lancer", new Lines("Wind's with us. Try to keep up!", "Heh... caught me at last.")),
            Map.entry("aurora_maid", new Lines("Welcome back. Tea, or a healing draught?", "Please... take care of yourself.")),
            Map.entry("void_fletcher", new Lines("Stars are watching. Name the target.", "The sky... goes dark.")),
            Map.entry("war_doll", new Lines("Unit awake. Awaiting orders, Master.", "Core... failing. Goodbye.")),
            Map.entry("clockwork", new Lines("Gears aligned. Ready.", "Mainspring... released.")),
            Map.entry("dawnbreaker", new Lines("A new dawn. Lead on!", "The light... carries on.")),
            Map.entry("ember_archmage", new Lines("Burn bright, and so shall I.", "Even a phoenix... falls once.")),
            Map.entry("winterfang", new Lines("The hunt begins.", "Pack... remember me.")),
            Map.entry("hollow_star", new Lines("You call, and the stars bend.", "Hollow... as ever. Farewell.")),
            Map.entry("last_bulwark", new Lines("I will not fall. Not while you stand behind me.", "I held... as long as I could.")),
            Map.entry("crimson_sovereign", new Lines("Kneel? No. Walk beside me.", "A king... dies standing.")),
            Map.entry("veil_empress", new Lines("A dance for you, my lord.", "The veil... falls.")),
            Map.entry("fenrir", new Lines("*growl* Unchain me.", "The chain... breaks. At last.")));

    public static final Map<String, Perk> PERKS = Map.ofEntries(
            Map.entry("stonehide", new Perk(List.of(e("absorption", 8, 1)), "crit", "", 0f, "knocks his fist on his shield")),
            Map.entry("moonblade", new Perk(List.of(e("speed", 8, 0)), "cherry", "", 0f, "spins in a sword dance")),
            Map.entry("tidecaller", new Perk(List.of(e("water_breathing", 10, 0)), "bubble", "", 0f, "calls a small wave over you")),
            Map.entry("cinder_sage", new Perk(List.of(e("fire_resistance", 10, 0)), "flame", "", 0f, "warms your hands")),
            Map.entry("gale_lancer", new Perk(List.of(e("speed", 8, 1)), "cloud", "", 0f, "flicks a gust round you")),
            Map.entry("aurora_maid", new Perk(List.of(e("regeneration", 6, 1)), "heart", "", 4f, "serves a healing draught")),
            Map.entry("void_fletcher", new Perk(List.of(), "portal", "glow", 0f, "shows you a dark-star arrow")),
            Map.entry("war_doll", new Perk(List.of(e("resistance", 6, 0)), "end_rod", "", 0f, "folds her wings round you")),
            Map.entry("clockwork", new Perk(List.of(e("haste", 8, 1)), "smoke", "", 0f, "winds a gear on you")),
            Map.entry("dawnbreaker", new Perk(List.of(e("strength", 8, 0)), "end_rod", "", 0f, "raises his sword to the sun")),
            Map.entry("ember_archmage", new Perk(List.of(e("fire_resistance", 8, 0)), "flame", "burn", 0f, "lets a small phoenix circle you")),
            Map.entry("winterfang", new Perk(List.of(e("speed", 8, 0), e("resistance", 6, 0)), "snow", "", 0f, "howls into the frost")),
            Map.entry("hollow_star", new Perk(List.of(e("slow_falling", 10, 0), e("night_vision", 10, 0)), "enchant", "", 0f, "opens a tiny star ring")),
            Map.entry("last_bulwark", new Perk(List.of(e("resistance", 6, 1), e("absorption", 6, 0)), "crit", "", 0f, "plants his shield before you")),
            Map.entry("crimson_sovereign", new Perk(List.of(e("strength", 8, 0), e("resistance", 6, 0)), "crimson", "", 0f, "flourishes his cloak")),
            Map.entry("veil_empress", new Perk(List.of(e("regeneration", 6, 0)), "cherry", "", 0f, "dances a petal veil around you")),
            Map.entry("fenrir", new Perk(List.of(e("speed", 8, 1)), "snow", "", 0f, "lets you pat its frost mane")));

    /** True when every perk effect is short and every card has its lines and perk. */
    public static boolean valid() {
        for (var c : GachaCards.ALL) if (!LINES.containsKey(c.id()) || !PERKS.containsKey(c.id())) return false;
        for (var p : PERKS.values()) for (Eff f : p.effects()) if (f.seconds() <= 0 || f.seconds() > MAX_SECONDS || f.amp() < 0 || f.amp() > 1) return false;
        return true;
    }

    public static boolean ready(long now, long readyAt) { return now >= readyAt; }
}
