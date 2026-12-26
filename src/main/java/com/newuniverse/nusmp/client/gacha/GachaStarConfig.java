package com.newuniverse.nusmp.client.gacha;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Why (6.22.0): CLIENT config {@code anime_multiverse/gachastar-client.toml}: only changes how the Unlimited Gacha roll is shown, never what it gives. */
public final class GachaStarConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ANIMATION;
    public static final ModConfigSpec.BooleanValue REDUCED, THIRD_PERSON, RESULT_MENU, NEW_MENU;
    public static final ModConfigSpec.IntValue MUSIC, SOUNDS, HALL_MUSIC, HALL_SOUNDS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("gacha");
        ANIMATION = b.comment("Gacha Star Animation: the crystal star and the hand press before the result of an Unlimited Gacha roll made from the skill key. Off = the result opens at once.")
                .translation("anime_multiverse.configuration.gachaStarAnimation").define("gachaStarAnimation", true);
        REDUCED = b.comment("Reduced motion for the star animation: a short fade, no orbit, no spinning parts.")
                .translation("anime_multiverse.configuration.gachaStarReduced").define("gachaStarReduced", false);
        THIRD_PERSON = b.comment("Switch to the third-person camera while the star animation runs (your own body swings its arm to press the star), then back to the view you had. Off = stay in your view.")
                .define("gachaThirdPerson", false);
        RESULT_MENU = b.comment("Open the full Gacha menu after a roll made from the skill key. Off (default) = the result appears as a small strip of cards on the HUD and the menu opens only from the Collection mode.")
                .define("gachaResultMenu", false);
        NEW_MENU = b.comment("The new Gacha menu (7.46.0): the star gate, the falling star and the reveal of every win. Off = the old menu.").define("gachaNewMenu", true);
        MUSIC = b.comment("Music in the new Gacha menu: 0 = off, 1 = quiet, 2 = on. The note button in the menu changes it.").defineInRange("gachaMusic", 2, 0, 2);
        SOUNDS = b.comment("Sound effects of the Gacha (gate, falling star, wins): 0 = off, 1 = quiet, 2 = on. The speaker button in the menu changes it.").defineInRange("gachaSounds", 2, 0, 2);
        b.pop();
        b.push("veldanavaHall");
        HALL_MUSIC = b.comment("Music in Veldanava's hall: 0 = off, 1 = quiet, 2 = on. The note button in the hall changes it.").defineInRange("hallMusic", 2, 0, 2);
        HALL_SOUNDS = b.comment("Sound effects in Veldanava's hall (wings, claws, stands): 0 = off, 1 = quiet, 2 = on. The speaker button in the hall changes it.").defineInRange("hallSounds", 2, 0, 2);
        b.pop();
        SPEC = b.build();
    }

    private GachaStarConfig() {}

    public static boolean animation() { try { return ANIMATION.get(); } catch (IllegalStateException notLoaded) { return true; } }
    public static boolean thirdPerson() { try { return THIRD_PERSON.get(); } catch (IllegalStateException notLoaded) { return false; } }
    public static boolean resultMenu() { try { return RESULT_MENU.get(); } catch (IllegalStateException notLoaded) { return false; } }
    public static boolean newMenu() { try { return NEW_MENU.get(); } catch (IllegalStateException notLoaded) { return true; } }
    public static int music() { try { return MUSIC.get(); } catch (IllegalStateException notLoaded) { return 2; } }
    public static int sounds() { try { return SOUNDS.get(); } catch (IllegalStateException notLoaded) { return 2; } }
    public static int hallMusic() { try { return HALL_MUSIC.get(); } catch (IllegalStateException notLoaded) { return 2; } }
    public static int hallSounds() { try { return HALL_SOUNDS.get(); } catch (IllegalStateException notLoaded) { return 2; } }
    /** The two buttons in the menu: on, quiet, off, on. */
    public static void turn(ModConfigSpec.IntValue v) { try { v.set((v.get() + 2) % 3); SPEC.save(); } catch (RuntimeException ignored) { /* the value still holds for this session */ } }
    public static boolean reduced() { try { return REDUCED.get(); } catch (IllegalStateException notLoaded) { return false; } }
}
