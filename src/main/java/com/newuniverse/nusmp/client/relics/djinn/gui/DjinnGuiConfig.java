package com.newuniverse.nusmp.client.relics.djinn.gui;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Client options of the active Djinn panel (file anime_multiverse/djinn-gui-client.toml, registered as a CLIENT config by {@code DjinnClient.init}): which
 * renderer to use (the new themed panel or the classic bar of earlier versions) and where the panel sits.
 */
public final class DjinnGuiConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.EnumValue<GuiStyle> STYLE;
    public static final ModConfigSpec.EnumValue<GuiLayout.Anchor> ANCHOR;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        STYLE = b.comment("NEW: the themed, animated Djinn panel (frame, emblem and bars follow the Djinn you hold). CLASSIC: the small bar of earlier versions. UNNAMED_BARS: the themed panel with its older bars, without names, numbers and the next-step line.")
                .defineEnum("style", GuiStyle.NEW);
        ANCHOR = b.comment("Where the NEW panel sits: BOTTOM_CENTER (default: small, right above the hotbar), TOP_LEFT (in the gap below the health and magicule bars), TOP_RIGHT, BOTTOM_LEFT or BOTTOM_RIGHT. You can also drag it anywhere in the edit mode (F9).")
                .defineEnum("anchor", GuiLayout.Anchor.BOTTOM_CENTER);
        SPEC = b.build();
    }

    private DjinnGuiConfig() {}

    public static GuiStyle style() {
        try { return STYLE.get(); } catch (IllegalStateException notLoaded) { return GuiStyle.NEW; }
    }

    public static GuiLayout.Anchor anchor() {
        try { return ANCHOR.get(); } catch (IllegalStateException notLoaded) { return GuiLayout.Anchor.BOTTOM_CENTER; }
    }
}
