package com.newuniverse.nusmp.relics.djinn;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server config {@code serverconfig/anime_multiverse/djinn-bind-server.toml} (1.101.0): the two ways to bind a Djinn that do not depend on an item's use hook.
 * Both default ON so that no other mod (Better Combat's two-handed rule hides the off hand) can ever stop a player binding a Seal.
 */
public final class DjinnBindConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue COMMAND_BIND, GUI_BIND, TYPED_VFX, MAGI_VFX;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("djinnBind");
        COMMAND_BIND = b.comment("Players may bind a Seal with /multiverse djinn bind (also /djinn bind) and with the Djinn key (J) while no Djinn is bound.")
                .define("commandBind", true);
        GUI_BIND = b.comment("Players may bind a Seal in an inventory screen: Seal on the cursor, right-click the vessel (or the other way round).")
                .define("guiBind", true);
        b.pop();
        b.push("djinnLook");
        TYPED_VFX = b.comment("3.75.0: a Djinn's magic is drawn in its own element (embers and fire pillars for Heat, sparks and bolts for Lightning, droplets for Water, gales for Wind, leaves and roots for Life,",
                "rock for Strength, sound rings for Sound, rays for Light). false: every Djinn is drawn with the white-gold Rukh, as before 3.75.0.")
                .define("typedVfx", true);
        MAGI_VFX = b.comment("4.105.0: a Djinn Equip (Full) and an Extreme Magic also draw the Magi layer (the golden vessel sigil with Magoi and Rukh; the Extreme Magic's sky sigil, shafts and shockwave), in the Djinn's colour, next to the effects above.",
                "false: only the effects above, as before 4.105.0.")
                .define("magiVfx", true);
        b.pop();
        SPEC = b.build();
    }

    private DjinnBindConfig() {}

    public static boolean command() {
        try { return COMMAND_BIND.get(); } catch (RuntimeException notLoaded) { return true; }
    }

    public static boolean gui() {
        try { return GUI_BIND.get(); } catch (RuntimeException notLoaded) { return true; }
    }

    public static boolean typedVfx() {
        try { return TYPED_VFX.get(); } catch (RuntimeException notLoaded) { return true; }
    }

    public static boolean magiVfx() {
        try { return MAGI_VFX.get(); } catch (RuntimeException notLoaded) { return true; }
    }
}
