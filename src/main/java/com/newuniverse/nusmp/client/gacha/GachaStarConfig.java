package com.newuniverse.nusmp.client.gacha;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Why (6.22.0): CLIENT config {@code nusmp/nusmp-gachastar-client.toml}: only changes how the Unlimited Gacha roll is shown, never what it gives. */
public final class GachaStarConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ANIMATION;
    public static final ModConfigSpec.BooleanValue REDUCED, THIRD_PERSON, RESULT_MENU;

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
        b.pop();
        SPEC = b.build();
    }

    private GachaStarConfig() {}

    public static boolean animation() { try { return ANIMATION.get(); } catch (IllegalStateException notLoaded) { return true; } }
    public static boolean thirdPerson() { try { return THIRD_PERSON.get(); } catch (IllegalStateException notLoaded) { return false; } }
    public static boolean resultMenu() { try { return RESULT_MENU.get(); } catch (IllegalStateException notLoaded) { return false; } }
    public static boolean reduced() { try { return REDUCED.get(); } catch (IllegalStateException notLoaded) { return false; } }
}
