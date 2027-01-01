package com.newuniverse.nusmp.client.multiverse;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Client config: config/anime_multiverse/multiverse-client.toml */
public final class MultiverseClientConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.ConfigValue<String> SCREEN_PREFIX;
    public static final ModConfigSpec.ConfigValue<String> PANEL_TEXT;
    public static final ModConfigSpec.ConfigValue<String> PANEL_RECT;
    public static final ModConfigSpec.BooleanValue BUTTON_FALLBACK;
    public static final ModConfigSpec.BooleanValue HIDE_HEAD_TEXT;
    public static final ModConfigSpec.BooleanValue COMPACT_SHINSO;
    public static final ModConfigSpec.BooleanValue BEASTWILL_HUD;
    public static final ModConfigSpec.BooleanValue BEASTWILL_CONFIRM_IN_MENU;
    public static final ModConfigSpec.BooleanValue WEAPON_PAGE;
    public static final ModConfigSpec.BooleanValue WEAPON_MORE_MASTERY;
    public static final ModConfigSpec.BooleanValue WEAPON_STATUS_PAGE;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("status_panel");
        SCREEN_PREFIX = b.comment("Screens whose class name starts with this get the Multiverse status panel (the Tensura status / magic menu).")
                .define("screenClassPrefix", "io.github.manasmods.tensura");
        PANEL_TEXT = b.comment("Text of the placeholder widget the panel replaces (case-insensitive).").define("placeholderText", "coming soon");
        PANEL_RECT = b.comment("Force the panel to this rectangle instead: x,y,width,height in GUI pixels from the screen's top-left (empty = auto).")
                .define("panelRect", "");
        BUTTON_FALLBACK = b.comment("When no placeholder is found, add a small 'Multiverse' button that opens the full status screen.")
                .define("buttonFallback", true);
        b.pop();
        b.push("hud");
        HIDE_HEAD_TEXT = b.comment("Hide every name, title or other text floating above players' heads.").define("hideHeadText", true);
        COMPACT_SHINSO = b.comment("Small Shinso display in the corner: a ring with the sword's level and three thin bars (authority, experience, mana). Off: the old large panel.").define("compactShinso", true);
        b.pop();
        b.push("beastwill");
        BEASTWILL_HUD = b.comment("Draw the always-on Beast Will panel on the screen (the old look). Off: the Beast Will lives in the main menu (Multiverse status screen, Beast Will tab).")
                .define("hud", false);
        BEASTWILL_CONFIRM_IN_MENU = b.comment("Show the 'absorb this will?' ask as a page of the main menu. Off: the old pop-up window.").define("confirmInMenu", true);
        b.pop();
        b.push("weaponpage");
        WEAPON_PAGE = b.comment("Show the Weapon page (your hero / Lord / Greed weapon, its upgrade options and every mastery bar) as the last tab of the Codex. Off: the tab is not drawn. Looks only: the weapons and their other screens do not change.")
                .define("show", true);
        WEAPON_MORE_MASTERY = b.comment("Weapon page: list every mastery the server really tracks (the other weapons, the hero weapon's other forms, Saiyan form mastery, the mod's skills in training) under 'Other masteries', each with its level and progress to the next. Off: the page is exactly as before (only the weapon's own bars, the Grimoire and the Beast Wills). Looks only.")
                .define("moreMastery", true);
        WEAPON_STATUS_PAGE = b.comment("Show the same Weapon page as a tab of the old Multiverse Status screen (after the Beast Will tab). Off: the Status screen has no Weapon tab. Looks only.")
                .define("statusPage", true);
        b.pop();
        SPEC = b.build();
    }

    private MultiverseClientConfig() {}

    public static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }
}
