package com.newuniverse.nusmp.vfx.client;

import com.newuniverse.nusmp.vfx.FlatProps;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Why (docs/visual/flat_props.md): {@code visual.flatProps} in {@code config/anime_multiverse/flatprops-client.toml} (a CLIENT config: it only changes how things look). Off (the default): the flat, pale, single-colour
 * cut-outs of swords, axes, shields and paper figures are never drawn; the spells that owned them draw solid models. On: the old cut-outs are drawn again, exactly as before. The value is mirrored into the
 * pure {@link FlatProps} switch when the file loads or reloads; the dedicated server never registers this config.
 *
 * <p>{@code visual.bigBows} (default true) and {@code visual.bowScale} (default 1.0, 0.5 to 2.0) are two more keys of the same file: the bigger bows in the hand ({@link com.newuniverse.nusmp.visual.sizes.BowSize}).
 *
 * <p>{@code visual.heroSolidParts} (default true, docs/heroweapon/flat_parts.md) is a second key of the same file: the solid arrows and spear tips of the hero weapons; false restores the old flat look ({@link com.newuniverse.nusmp.vfx.HeroSolid}).
 */
public final class FlatPropsConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue FLAT_PROPS;
    private static final ModConfigSpec.BooleanValue HERO_SOLID_PARTS;
    private static final ModConfigSpec.BooleanValue BIG_BOWS;
    private static final ModConfigSpec.DoubleValue BOW_SCALE;
    private static final ModConfigSpec.BooleanValue OWN_CLOAKS, SHIELD_STRAPS, CODEX_CONTENTS, WIKI_SEARCH, SYSTEM_FORGE, SYSTEM_MERGED, SYSTEM_EVOLVE, SYSTEM_BOOKS, LADY_SKIN_V2, SYSTEM_BOOT, SYSTEM_TILT, SYSTEM_POPOUT, GACHA_NPC_SKINS, GACHA_NPC_ARMOUR, FOLLOWER_LOOKS, FOLLOWER_ANIMALS, FOLLOWER_ARMOUR, FOLLOWER_REMADE, FOLLOWER_EFFECTS, SQUAD_ROBES;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("visual");
        FLAT_PROPS = b.comment("Draw the old flat, pale, translucent cut-outs of swords, axes, shields and the paper figure of the Mirror doubles. Off = solid shaded models instead (recommended).")
                .define("flatProps", false);
        HERO_SOLID_PARTS = b.comment("Draw the arrows of the Legendary Bow and the tips of the spears and the harpoon as solid 3D parts (a shaft, a diamond head, three vanes; a leaf blade with a ridge), in the hand and in flight. "
                        + "Off = the old flat look: the hairline arrow, the paper-thin spear head and the plain glow streak (docs/heroweapon/flat_parts.md).")
                .define("heroSolidParts", true);
        BIG_BOWS = b.comment("Draw every bow of the mod bigger in the hand, in third and first person (the Legendary Bow about 1.5 blocks, its forms 1.4, the relic bows 1.35; vanilla's bow is 1.08), "
                        + "held at the same grip point. Off = the sizes of before exactly (docs/heroweapon/bow_size.md).")
                .define("bigBows", true);
        BOW_SCALE = b.comment("A multiplier on top of visual.bigBows (0.5 to 2.0, default 1.0) to tune the bow size without a rebuild. In first person a bow never grows past what the camera allows. Ignored while bigBows is off.")
                .defineInRange("bowScale", 1.0, 0.5, 2.0);
        SHIELD_STRAPS = b.comment("Draw leather straps on the arm of whoever holds a shield: two bands round the forearm, a grip bar and two tabs to the plate (docs/visual_upgrade/shield_fix.md). Off = the shields are drawn without them, as before 4.72.0.")
                .define("shieldStraps", true);
        CODEX_CONTENTS = b.comment("Put a clickable table of contents at the top of the long Codex pages (the Wiki, the Rules, any page with 8 or more entries): click a title to jump to it, and \"^ Contents\" on each entry jumps back. Off = the pages are drawn as before 4.80.0.")
                .define("codexContents", true);
        WIKI_SEARCH = b.comment("The Multiverse Wiki book opens a searchable book reader (a search box, a result list and flip-through pages). Off = it opens the Codex on its Wiki tab as before 6.37.0.")
                .define("wikiSearch", true);
        SYSTEM_FORGE = b.comment("The Shinso System windows are built on the Forge GUI art (frame, slots, tree). Off = the plain drawn windows.").define("systemForgeArt", true);
        SYSTEM_MERGED = b.comment("The Shinso System window has ONE \"Sword skills\" tab (System skills, casts and the sword abilities in sections, 45 slots). Off = the old separate Skills and Sword tabs.").define("systemMergedSkills", true);
        SYSTEM_EVOLVE = b.comment("The Shinso System Evolve window shows evolution LINES (a skill, its next form, what it needs, what it gives). Off = the old tree of circles.").define("systemEvolveLines", true);
        LADY_SKIN_V2 = b.comment("The System Lady wears her new slim skin (owner, 2026-12-19). Off = the old skin.").define("systemLadyNewSkin", true);
        SYSTEM_BOOKS = b.comment("The Shinso System Library is a bookshelf: click a book to open it and study it for skills. Off = the old three cards.").define("systemLibraryBooks", true);
        SYSTEM_BOOT = b.comment("The Shinso System screen's boot-up animation the first time it opens in a session (click or any key skips it). Off = straight to the window.").define("systemBoot", true);
        SYSTEM_TILT = b.comment("The Shinso System window tilts and floats toward the mouse. Off = a still window.").define("systemTilt", true);
        SYSTEM_POPOUT = b.comment("Tabs and cards of the Shinso System window pop out when the mouse is over them. Off = flat buttons.").define("systemPopOut", true);
        GACHA_NPC_SKINS = b.comment("The seven UR / SUR Gacha followers (Archmage of Embers, Winterfang, Sovereign of Hollow Stars, The Last Bulwark, Crimson Sovereign, Veil-Dancer Empress, Fenrir) wear their own approved player skins. Off = the old rarity-and-role skins exactly as before.").define("gachaNpcSkins", true);
        GACHA_NPC_ARMOUR = b.comment("The approved armour sets of the seven UR / SUR Gacha followers (drawn on top of their skins). Off = skins without armour.").define("gachaNpcArmour", true);
        b.pop();
        b.push("followers");
        FOLLOWER_LOOKS = b.comment("The sixteen gacha followers with a kit wear their new looks (hair, armour, weapon, moving parts). Off = the looks they had before.").define("newLooks", true);
        FOLLOWER_ARMOUR = b.comment("The seven follower armour sets of before 7.82.0 (Cinder Regalia, Frost Hunter, Starweaver, Bastion Plate, Crimson King, Imperial Veil, Fenrir Bindings) look like what their followers wear now. Off = the armour they were before.").define("newArmour", true);
        FOLLOWER_EFFECTS = b.comment("The 52 kit moves with an effect of their own play it. Off = the stock effects they had before.").define("newEffects", true);
        FOLLOWER_REMADE = b.comment("(The old look needs the add-on Classic Looks.) The followers' remade weapons, heads, holds, shooting and flowing magic (December 2026). Off = the weapons, poses and effects of their first new looks.").define("remade", true);
        FOLLOWER_ANIMALS = b.comment("The followers that are animals (Primordial Dragon, Fenrir) have an animal's body on four legs. Off = the same two on two legs.").define("animalForms", true);
        b.pop();
        b.push("robes");
        SQUAD_ROBES = b.comment("The robes of Black Bull, Golden Dawn, Silver Eagle, Crimson Lion and Coral Peacock, the Junior and Senior robes and the Heart, Diamond, Spade and Devil-bound outfits, and Lucifero's armour, look as in the series, on players and on armour stands. Off = the look they had before.").define("squadLook", true);
        OWN_CLOAKS = b.comment("Show the cloaks that players sewed at the Cloak Table. Off = you do not see them (they still work).").define("ownCloaks", true);
        b.pop();
        SPEC = b.build();
    }

    private FlatPropsConfig() {}

    /** Client side only: registers the file and keeps the pure switch in step with it. */
    public static void init(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SPEC, "anime_multiverse/flatprops-client.toml");
        modBus.addListener((ModConfigEvent.Loading e) -> apply());
        modBus.addListener((ModConfigEvent.Reloading e) -> apply());
    }

    /** Are the players' own cloaks drawn? */
    public static boolean ownCloaks() { return ownCloaks; }
    private static boolean ownCloaks = true;

    static void apply() {
        try { ownCloaks = OWN_CLOAKS.get(); } catch (IllegalStateException notLoaded) { ownCloaks = true; }
        try { com.newuniverse.nusmp.item.RobeItem.newLooks = SQUAD_ROBES.get(); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.item.RobeItem.newLooks = true; }
        try { com.newuniverse.nusmp.client.gacha.FollowerLook.setAnimals(FOLLOWER_ANIMALS.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.client.gacha.FollowerLook.setAnimals(true); }
        try { com.newuniverse.nusmp.vfx.client.layer.FollowerFxLayer.setRemade(FOLLOWER_REMADE.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.vfx.client.layer.FollowerFxLayer.setRemade(true); }
        try { com.newuniverse.nusmp.client.gacha.FollowerLook.setOn(FOLLOWER_LOOKS.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.client.gacha.FollowerLook.setOn(true); }
        try { com.newuniverse.nusmp.gachaarmour.GachaArmourItems.newLooks = FOLLOWER_ARMOUR.get(); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.gachaarmour.GachaArmourItems.newLooks = true; }
        try { com.newuniverse.nusmp.vfx.client.layer.FollowerFxLayer.setOn(FOLLOWER_EFFECTS.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.vfx.client.layer.FollowerFxLayer.setOn(true); }
        try { com.newuniverse.nusmp.client.shishou.system.SystemLook.setForge(SYSTEM_FORGE.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.client.shishou.system.SystemLook.setForge(true); }
        try { com.newuniverse.nusmp.client.shishou.system.SystemLook.setMerged(SYSTEM_MERGED.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.client.shishou.system.SystemLook.setMerged(true); }
        try { com.newuniverse.nusmp.client.shishou.system.SystemLook.setEvolveLines(SYSTEM_EVOLVE.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.client.shishou.system.SystemLook.setEvolveLines(true); }
        try { com.newuniverse.nusmp.client.shishou.system.SystemLook.setLadySkinV2(LADY_SKIN_V2.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.client.shishou.system.SystemLook.setLadySkinV2(true); }
        try { com.newuniverse.nusmp.client.shishou.system.SystemLook.setBooks(SYSTEM_BOOKS.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.client.shishou.system.SystemLook.setBooks(true); }
        try { com.newuniverse.nusmp.client.shishou.system.SystemLook.set(SYSTEM_BOOT.get(), SYSTEM_TILT.get(), SYSTEM_POPOUT.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.client.shishou.system.SystemLook.set(true, true, true); }
        try { com.newuniverse.nusmp.client.gacha.GachaNpcLook.setArmourOn(GACHA_NPC_ARMOUR.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.client.gacha.GachaNpcLook.setArmourOn(true); }
        try { com.newuniverse.nusmp.client.gacha.GachaNpcLook.setOn(GACHA_NPC_SKINS.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.client.gacha.GachaNpcLook.setOn(true); }
        try { FlatProps.setDrawFlat(FLAT_PROPS.get()); } catch (IllegalStateException notLoaded) { FlatProps.setDrawFlat(false); }
        try { com.newuniverse.nusmp.vfx.HeroSolid.setSolid(HERO_SOLID_PARTS.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.vfx.HeroSolid.setSolid(true); }
        try { com.newuniverse.nusmp.visual.sizes.BowSize.setBig(BIG_BOWS.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.visual.sizes.BowSize.setBig(true); }
        try { com.newuniverse.nusmp.visual.sizes.BowSize.setScale(BOW_SCALE.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.visual.sizes.BowSize.setScale(1.0); }
        try { com.newuniverse.nusmp.client.ui.codex.EntryListPage.setContentsOn(CODEX_CONTENTS.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.client.ui.codex.EntryListPage.setContentsOn(true); }
        try { com.newuniverse.nusmp.client.ui.codex.CodexClient.setWikiSearch(WIKI_SEARCH.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.client.ui.codex.CodexClient.setWikiSearch(true); }
        try { com.newuniverse.nusmp.visual.shields.ShieldStraps.setEnabled(SHIELD_STRAPS.get()); } catch (IllegalStateException notLoaded) { com.newuniverse.nusmp.visual.shields.ShieldStraps.setEnabled(true); }
    }
}
