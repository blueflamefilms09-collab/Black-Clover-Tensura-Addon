package com.newuniverse.nusmp.client.skillicons;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Client options of the repainted skill icons: config/anime_multiverse/skillicons-client.toml. {@code skillIcons.newStyle} (default true): the icons painted in the Tensura house style; false restores the icons of
 * 4.4.0 (textures/skill/classic/v440). {@code skillIcons.animate} (default true): the Ultimates play their short loop; false shows the still frame and nothing ticks. Both only change looks, so
 * they are CLIENT configs; the server never reads them.
 */
public final class SkillIconOptions {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue NEW_STYLE;
    public static final ModConfigSpec.BooleanValue ANIMATE;
    public static final ModConfigSpec.BooleanValue CLASSIC;
    public static final ModConfigSpec.BooleanValue NEW_FOLLOWER_ICONS;
    public static final ModConfigSpec.BooleanValue ATTACK_ICONS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("skillIcons");
        NEW_STYLE = b.comment("true = the skill icons painted in the Tensura house style (class frame, shaded symbol); false = the icons of 4.4.0 (needs the add-on Classic Looks).")
                .define("newStyle", true);
        ANIMATE = b.comment("true = Ultimate skill icons play a short 12-frame loop (glow, glint, sparkles); false = they stay still. Ignored when newStyle is false.")
                .define("animate", true);
        CLASSIC = b.comment("true = show every skill icon as it looked before the pixel-art redesign of docs/skill_icons_v3.md (textures/skill_old); false (default) = the redesigned icons. Ignored when newStyle is false (that shows the 4.4.0 icons). Needs the add-on Classic Looks.")
                .define("classic", false);
        NEW_FOLLOWER_ICONS = b.comment("true = the redrawn icons of the gacha followers' skills (Unique and Ultimate move unless animate is false); false = the icons they had before (needs the add-on Classic Looks).")
                .define("newFollowerIcons", true);
        ATTACK_ICONS = b.comment("true = an ability key shows the moving icon of the attack you scrolled to, for the follower skills whose attacks have icons; false = always the skill's own icon.")
                .define("movingAttackIcons", true);
        b.pop();
        SPEC = b.build();
    }

    private SkillIconOptions() {}

    public static boolean newStyle() {
        try {
            return !com.newuniverse.nusmp.client.ClassicLooks.on(!NEW_STYLE.get());
        } catch (IllegalStateException notLoaded) {
            return true;
        }
    }

    public static boolean classic() {
        try {
            return com.newuniverse.nusmp.client.ClassicLooks.on(CLASSIC.get());
        } catch (IllegalStateException notLoaded) {
            return false;
        }
    }

    public static boolean newFollowerIcons() {
        try {
            return !com.newuniverse.nusmp.client.ClassicLooks.on(!NEW_FOLLOWER_ICONS.get());
        } catch (IllegalStateException notLoaded) {
            return true;
        }
    }

    public static boolean attackIcons() {
        try {
            return ATTACK_ICONS.get();
        } catch (IllegalStateException notLoaded) {
            return true;
        }
    }

    public static boolean animate() {
        try {
            return ANIMATE.get();
        } catch (IllegalStateException notLoaded) {
            return true;
        }
    }
}
