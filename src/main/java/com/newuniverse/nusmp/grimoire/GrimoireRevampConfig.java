package com.newuniverse.nusmp.grimoire;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Why: the owner asked for the grimoire books to be rebuilt (a Blender-made 3D model and a richer summon / cast effect) and for the old look to stay available:
 * {@code visual.classicGrimoires} (a CLIENT config, config/anime_multiverse/grimoire-client.toml, this machine only, default false) draws the old model (GrimoireBookPlan) and none of the new
 * effects (rune ring, glow halo, page flutter, cast flare). The server sends nothing different either way; only this client chooses what to draw, so it is a looks-only setting.
 * Registered from NUSMP (client side only).
 */
public final class GrimoireRevampConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue CLASSIC;
    private static final ModConfigSpec.BooleanValue SMOOTH_SNEAK;
    private static final ModConfigSpec.BooleanValue SKILL_COLOURS;
    private static final ModConfigSpec.BooleanValue CLOVER;
    private static final ModConfigSpec.DoubleValue SIZE;
    private static final ModConfigSpec.DoubleValue DISTANCE;
    private static final ModConfigSpec.BooleanValue GREAT;
    private static final ModConfigSpec.BooleanValue SPELL_PAGES;
    private static final ModConfigSpec.BooleanValue SOLID;
    private static final ModConfigSpec.BooleanValue MIXES;
    private static final ModConfigSpec.BooleanValue FLOWING;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("visual");
        CLASSIC = b.comment("Draw the classic grimoires: the old box-built book model and the old summon / cast look, without the revamp's rune ring, glow halo, page flutter and cast flare. "
                + "Off (the default) = the revamped grimoire. Takes effect at once, no restart.")
                .define("classicGrimoires", false);
        SMOOTH_SNEAK = b.comment("A floating or hip grimoire glides between its standing and crouching place over about 4 ticks instead of jumping the moment you crouch (5.8.1). "
                + "Off = the old instant jump. Takes effect at once, no restart.")
                .define("smoothSneak", true);
        SKILL_COLOURS = b.comment("Skill names are drawn in the colour of their class like the Skill Books mod (Extra amber, Unique aqua, Ultimate gold and crimson), as a slow colour wave. Off = plain names. Takes effect at once (5.89.0).")
                .define("skillNameColours", true);
        CLOVER = b.comment("The clover grimoires: every magic has its own book (shape, leather, cover, spine, handwriting, page picture and spell circle), it opens and closes smoothly and its pages really turn. "
                + "Off = the grimoires as they were before (one book shape with a sigil, opening in three steps). classicGrimoires wins over this. Takes effect at once, no restart.")
                .define("cloverGrimoires", true);
        // a new name on purpose: files saved with openGrimoireSize = 0.5 (7.47.0 to 7.56.0) would keep the books tiny
        SIZE = b.comment("How big an open clover grimoire floats in front of its owner, in your own view and in everybody else's: 1.0 (the default) = the size of the original grimoires, 0.5 = half that. "
                + "The book at the hip keeps its size. Takes effect at once, no restart.")
                .defineInRange("grimoireOpenSize", 1.0, 0.25, 1.5);
        DISTANCE = b.comment("How far from your camera your open grimoire floats in first person: 1.0 (the default) = the usual place, smaller = closer, bigger = further away. "
                + "In the game: hold = or - while the grimoire is open (rebind under Controls). Only your own view changes.")
                .defineInRange("grimoireDistance", 1.0, 0.6, 3.0);
        GREAT = b.comment("The redrawn grimoires: 72 covers with one great picture round the emblem, fitting colours for the 30 magics whose book colour was made up, brighter stars, and no sparkles drifting out of the pages. "
                + "Off = the clover grimoires as they were before. Takes effect at once, no restart.")
                .define("greatCovers", true);
        SPELL_PAGES = b.comment("An open clover grimoire shows the pages of the spell you have chosen: its picture on the left, its name over the notes on the right (in a devil's book nobody can read it). "
                + "Off = the same two pages for every spell of a magic, as before. Takes effect at once, no restart.")
                .define("spellPages", true);
        SOLID = b.comment("The Briar spells are real 3D models: canes, thorns, leaves and roses with sides and depth. Off = the flat pictures they were made of before. Takes effect with the next spell, no restart.")
                .define("solidSpells", true);
        MIXES = b.comment("A wizard's own spells and the spells of a grimoire with two magics are built from 3D shapes of both magics (eyes that grow on briars, flames round ice). "
                + "Off (the default until the owner has approved the look) = the two-coloured sparks and rings of before. Takes effect with the next spell, no restart.")
                .define("solidMixes", false);
        FLOWING = b.comment("Time Magic (Chrono Stasis, Chrono Anastasis, Time Reversal, Time Acceleration), Sealing Magic (its chains and the Trinity Seal), Chain, Dark, Lightning, Mercury, Crystal, Memory, Soul, Soul Corpse, Song, Sound, Transmutation, Modification, Mud, Nail, Shakudo, Scale, Spike, Gravity, Slash, Spatial, Blood, Air, Black Oil, Briar, Bubble, Copper, Painting, Sand, Mist, Magma, Explosion, Storm, Ice, Plant, Steel, Smoke, Snow, Glass, Fungus, Key, Gel, Iron, Sword, Mirror, Earth, Poison and Shadow Magic and the mixed spells Burning Starfall, Watching Garden and Heavy Front "
                + "are drawn as flowing magic. Off = their looks from before. Damage, cost and range are the same. Takes effect at once, no restart.")
                .define("flowingMagic", true);
        b.pop();
        SPEC = b.build();
    }

    private GrimoireRevampConfig() {}

    /** {@code visual.smoothSneak}; true while the file is not loaded. */
    public static boolean smoothSneak() {
        try { return SMOOTH_SNEAK.get(); } catch (IllegalStateException notLoaded) { return true; }
    }

    /** {@code visual.skillNameColours}; true while the file is not loaded. */
    public static boolean skillColours() {
        try { return SKILL_COLOURS.get(); } catch (IllegalStateException notLoaded) { return true; }
    }

    /** {@code visual.cloverGrimoires}, unless {@code visual.classicGrimoires} asks for the oldest look; true while the file is not loaded. */
    public static boolean clover() {
        try { return CLOVER.get() && !CLASSIC.get(); } catch (IllegalStateException notLoaded) { return true; }
    }

    /** {@code visual.greatCovers}, only together with the clover grimoires (the older looks keep their older colours); true while the file is not loaded. */
    public static boolean greatCovers() {
        try { return clover() && GREAT.get(); } catch (IllegalStateException notLoaded) { return true; }
    }

    /** {@code visual.spellPages}, only together with the clover grimoires; true while the file is not loaded. */
    public static boolean spellPages() {
        try { return clover() && SPELL_PAGES.get(); } catch (IllegalStateException notLoaded) { return true; }
    }

    /** {@code visual.solidSpells}, {@code visual.solidMixes} and {@code visual.flowingMagic} to where the effects read them; called when the file is loaded or changed. */
    public static void apply() {
        try { com.newuniverse.nusmp.vfx.SolidSpells.set(SOLID.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.vfx.SolidSpells.set(true); }
        try { com.newuniverse.nusmp.vfx.SolidSpells.setMixes(MIXES.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.vfx.SolidSpells.setMixes(false); }
        try { com.newuniverse.nusmp.vfx.SolidSpells.setFlowing(FLOWING.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.vfx.SolidSpells.setFlowing(true); }
    }

    /** The CI screenshots show both looks; not saved to the file. */
    public static void showGreatCovers(boolean on) { GREAT.set(on); }

    /** For the CI pictures too: the books from before the clover ones, to compare. */
    public static void showClover(boolean on) { CLOVER.set(on); }

    /** {@code visual.grimoireOpenSize} for a clover grimoire, 1 for the looks of before. */
    public static float openSize() {
        try { return clover() ? SIZE.get().floatValue() : 1f; } catch (IllegalStateException notLoaded) { return 1f; }
    }

    /** {@code visual.grimoireDistance}; 1 while the file is not loaded. */
    public static float distance() {
        try { return DISTANCE.get().floatValue(); } catch (IllegalStateException notLoaded) { return 1f; }
    }

    /** Keeps the place the player chose with the keys. */
    public static void distance(float to) {
        try { DISTANCE.set((double) Math.round(to * 100) / 100); SPEC.save(); } catch (RuntimeException notSaved) { /* still applies for this session */ }
    }

    /** {@code visual.classicGrimoires}; false while the file is not loaded (the safe default is the new look). */
    public static boolean classic() {
        try { return CLASSIC.get(); } catch (IllegalStateException notLoaded) { return false; }
    }
}
