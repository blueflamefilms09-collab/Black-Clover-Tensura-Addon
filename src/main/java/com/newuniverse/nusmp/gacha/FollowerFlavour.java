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

    public static final Map<String, Lines> LINES = Map.<String, Lines>ofEntries(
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
            Map.entry("fenrir", new Lines("*growl* Unchain me.", "The chain... breaks. At last.")),
            Map.entry("hearthguard", new Lines("Keep close; the hearth's warm behind me.", "The fire... stays lit. Go on.")),
            Map.entry("thornbow", new Lines("Eyes up. I'll mark the first one.", "Missed... the last shot.")),
            Map.entry("dusk_acolyte", new Lines("Rest easy. The dusk mends what the day broke.", "Night... comes early.")),
            Map.entry("ironvine", new Lines("Vines or steel, I cut either.", "Cut... down. Fair duel.")),
            Map.entry("sparkwright", new Lines("Hold still, I'm calibrating a spark!", "Fuse... blown.")),
            Map.entry("mistwalker", new Lines("The mist knows the way. Follow.", "Lost in the mist...")),
            Map.entry("emberwing_knight", new Lines("My wings are lit. Where do we burn?", "Embers... fade.")),
            Map.entry("frostweaver", new Lines("A thread of winter, stitched to your will.", "The thread... snaps.")),
            Map.entry("sunpetal_cleric", new Lines("Sun on your shoulders, petals at your feet.", "Petals... falling.")),
            Map.entry("ravenshot", new Lines("One raven, one arrow. Pick a target.", "Wings... clipped.")),
            Map.entry("granite_warden", new Lines("Mountains don't move. Neither do I.", "Even mountains... crumble.")),
            Map.entry("tempest_dancer", new Lines("A storm in step! Keep up!", "The storm... passes.")),
            Map.entry("runebound_scholar", new Lines("Sit, observe, and let the runes work.", "A rune... unfinished.")),
            Map.entry("abyss_harpooner", new Lines("From the deep, a harpoon. For you.", "Back to the deep...")),
            Map.entry("stormcaller_regent", new Lines("The sky owes me thunder. I collect.", "Thunder... silence.")),
            Map.entry("phoenix_vestal", new Lines("Rise again. I'll light the way.", "Ash... then dawn.")),
            Map.entry("obsidian_juggernaut", new Lines("Aim at me. Everything else lives.", "Cracked... obsidian...")),
            Map.entry("shadow_ronin", new Lines("A masterless blade serves you. Choose well.", "The blade... returns to dust.")),
            Map.entry("starforge_artificer", new Lines("I forged this star. Let me show you.", "The forge... goes cold.")),
            Map.entry("dragonbane_templar", new Lines("I have felled dragons. Name the next.", "Dragon... slayer... falls.")),
            Map.entry("tempest_archon", new Lines("Hear the sky? It speaks through me.", "The sky... quiets.")),
            Map.entry("verdant_oracle", new Lines("The forest foretold you. Be well.", "The roots... remember.")),
            Map.entry("nightfall_huntress", new Lines("The night is my quiver. Aim.", "Dawn... takes me.")),
            Map.entry("titan_of_ash", new Lines("I carry the mountain's last fire. Stand behind.", "Ash... settles.")),
            Map.entry("celestial_lancer", new Lines("A spear of stars. Choose the one to fall.", "The star... goes out.")),
            Map.entry("world_tree_guardian", new Lines("Roots run deep. So does my oath.", "The tree... still stands.")),
            Map.entry("eclipse_queen", new Lines("When the sun hides, I reign.", "Light... returns.")),
            Map.entry("heavenpiercer", new Lines("My arrow has pierced heaven. Choose a foe.", "The string... is cut.")),
            Map.entry("primordial_dragon", new Lines("*roar* Before kings, before gods, I was.", "The first fire... dies last.")),
            Map.entry("grace_of_the_first_dawn", new Lines("All wounds close before the first light.", "The dawn... waits for you.")));

    public static final Map<String, Perk> PERKS = Map.<String, Perk>ofEntries(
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
            Map.entry("fenrir", new Perk(List.of(e("speed", 8, 1)), "snow", "", 0f, "lets you pat its frost mane")),
            Map.entry("hearthguard", new Perk(List.of(e("absorption", 8, 1)), "crit", "", 0f, "knocks on his shield for luck")),
            Map.entry("thornbow", new Perk(List.of(e("speed", 8, 0)), "cherry", "", 0f, "shows you a thorn-barbed arrow")),
            Map.entry("dusk_acolyte", new Perk(List.of(e("regeneration", 6, 0)), "heart", "", 0f, "lays a calm palm on you")),
            Map.entry("ironvine", new Perk(List.of(e("strength", 8, 0)), "crit", "", 0f, "twirls a vine-wrapped blade")),
            Map.entry("sparkwright", new Perk(List.of(e("haste", 8, 0)), "end_rod", "", 0f, "pops a tiny spark in your palm")),
            Map.entry("mistwalker", new Perk(List.of(e("speed", 8, 0)), "cloud", "", 0f, "drifts a thin mist round you")),
            Map.entry("emberwing_knight", new Perk(List.of(e("fire_resistance", 10, 0)), "flame", "", 0f, "spreads his ember wings")),
            Map.entry("frostweaver", new Perk(List.of(e("resistance", 6, 0)), "snow", "", 0f, "weaves a frost thread round you")),
            Map.entry("sunpetal_cleric", new Perk(List.of(e("regeneration", 6, 1)), "cherry", "", 0f, "scatters sun petals over you")),
            Map.entry("ravenshot", new Perk(List.of(e("night_vision", 10, 0)), "smoke", "", 0f, "lets a raven perch on your arm")),
            Map.entry("granite_warden", new Perk(List.of(e("resistance", 6, 0)), "crit", "", 0f, "stamps the ground firm")),
            Map.entry("tempest_dancer", new Perk(List.of(e("speed", 8, 1)), "cloud", "", 0f, "spins a small storm")),
            Map.entry("runebound_scholar", new Perk(List.of(e("haste", 8, 1)), "enchant", "", 0f, "chalks a quick glowing rune")),
            Map.entry("abyss_harpooner", new Perk(List.of(e("water_breathing", 10, 0)), "bubble", "", 0f, "offers a breath of the deep")),
            Map.entry("stormcaller_regent", new Perk(List.of(e("speed", 8, 1)), "cloud", "", 0f, "calls a thread of lightning to heel")),
            Map.entry("phoenix_vestal", new Perk(List.of(e("regeneration", 8, 1)), "flame", "", 0f, "lets a feather of flame heal you")),
            Map.entry("obsidian_juggernaut", new Perk(List.of(e("resistance", 8, 1)), "smoke", "", 0f, "slams his glassy fists together")),
            Map.entry("shadow_ronin", new Perk(List.of(e("speed", 8, 1)), "smoke", "", 0f, "draws and sheathes in a blink")),
            Map.entry("starforge_artificer", new Perk(List.of(e("haste", 8, 1)), "end_rod", "", 0f, "hammers a spark of star metal")),
            Map.entry("dragonbane_templar", new Perk(List.of(e("strength", 8, 0)), "crit", "", 0f, "raises a dragon-scale sword")),
            Map.entry("tempest_archon", new Perk(List.of(e("speed", 8, 1)), "cloud", "", 0f, "opens a small gale ring")),
            Map.entry("verdant_oracle", new Perk(List.of(e("regeneration", 8, 1)), "cherry", "", 0f, "grows a healing sprig at your feet")),
            Map.entry("nightfall_huntress", new Perk(List.of(e("night_vision", 10, 0)), "portal", "", 0f, "paints the dark clear for you")),
            Map.entry("titan_of_ash", new Perk(List.of(e("resistance", 8, 1)), "flame", "", 0f, "exhales a warm ember haze")),
            Map.entry("celestial_lancer", new Perk(List.of(e("strength", 8, 0)), "end_rod", "", 0f, "lifts a star-tipped lance")),
            Map.entry("world_tree_guardian", new Perk(List.of(e("resistance", 8, 1)), "cherry", "", 0f, "wraps you in a root-and-leaf ward")),
            Map.entry("eclipse_queen", new Perk(List.of(e("night_vision", 10, 0)), "crimson", "", 0f, "dims the light around you")),
            Map.entry("heavenpiercer", new Perk(List.of(e("speed", 8, 1)), "end_rod", "", 0f, "nocks an arrow of white light")),
            Map.entry("primordial_dragon", new Perk(List.of(e("strength", 8, 1)), "flame", "", 0f, "lets a spark of the first flame float over you")),
            Map.entry("grace_of_the_first_dawn", new Perk(List.of(e("regeneration", 8, 1)), "heart", "", 0f, "bathes you in first-dawn light")));

    /** True when every perk effect is short and every card has its lines and perk. */
    public static boolean valid() {
        for (var c : GachaCards.ALL) if (!LINES.containsKey(c.id()) || !PERKS.containsKey(c.id())) return false;
        for (var p : PERKS.values()) for (Eff f : p.effects()) if (f.seconds() <= 0 || f.seconds() > MAX_SECONDS || f.amp() < 0 || f.amp() > 1) return false;
        return true;
    }

    public static boolean ready(long now, long readyAt) { return now >= readyAt; }
}
