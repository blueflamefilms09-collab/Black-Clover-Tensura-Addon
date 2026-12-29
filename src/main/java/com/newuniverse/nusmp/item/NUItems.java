package com.newuniverse.nusmp.item;

import com.newuniverse.nusmp.NUSMP;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;

/** Magic Knight robes, relics and magic tools. */
public final class NUItems {
    private NUItems() {}

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NUSMP.MODID);
    public static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, NUSMP.MODID);

    // ---------------------------------------------------------------- robes (one chest piece = the whole set)
    private static Holder<ArmorMaterial> material(String id, int chestDefense, float toughness) {
        return MATERIALS.register(id, () -> new ArmorMaterial(
                Util.make(new EnumMap<>(ArmorItem.Type.class), m -> {
                    m.put(ArmorItem.Type.BOOTS, 1); m.put(ArmorItem.Type.LEGGINGS, 2);
                    m.put(ArmorItem.Type.CHESTPLATE, chestDefense); m.put(ArmorItem.Type.HELMET, 1); m.put(ArmorItem.Type.BODY, chestDefense);
                }),
                15, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(Items.WHITE_WOOL),
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, id))), toughness, 0f));
    }

    /** One robe set = hood, robe (chest, carries the bonus), leggings, boots. */
    public record RobeSet(DeferredItem<RobeItem> hood, DeferredItem<RobeItem> chest, DeferredItem<RobeItem> legs, DeferredItem<RobeItem> boots) {}
    public static final java.util.List<RobeSet> SETS = new java.util.ArrayList<>();

    private static DeferredItem<RobeItem> robe(String id, RobeItem.Kind kind, int defense, float toughness) {
        Holder<ArmorMaterial> mat = material(id, defense, toughness);
        RobeSet set = new RobeSet(
                ITEMS.register(id + "_hood", () -> new RobeItem(mat, kind, ArmorItem.Type.HELMET, id)),
                ITEMS.register(id, () -> new RobeItem(mat, kind, ArmorItem.Type.CHESTPLATE, id)),
                ITEMS.register(id + "_leggings", () -> new RobeItem(mat, kind, ArmorItem.Type.LEGGINGS, id)),
                ITEMS.register(id + "_boots", () -> new RobeItem(mat, kind, ArmorItem.Type.BOOTS, id)));
        SETS.add(set);
        return set.chest();
    }

    public static final DeferredItem<RobeItem> ROBE_JUNIOR = robe("magic_knight_robe_junior", RobeItem.Kind.JUNIOR, 3, 0f);
    public static final DeferredItem<RobeItem> ROBE_SENIOR = robe("magic_knight_robe_senior", RobeItem.Kind.SENIOR, 4, 0f);
    public static final DeferredItem<RobeItem> GOLDEN_DAWN = robe("golden_dawn_mantle", RobeItem.Kind.GOLDEN_DAWN, 5, 1f);
    public static final DeferredItem<RobeItem> BLACK_BULL = robe("black_bull_robe", RobeItem.Kind.BLACK_BULL, 5, 1f);
    public static final DeferredItem<RobeItem> SILVER_EAGLE = robe("silver_eagle_cloak", RobeItem.Kind.SILVER_EAGLE, 6, 1f);
    public static final DeferredItem<RobeItem> CRIMSON_LION = robe("crimson_lion_mantle", RobeItem.Kind.CRIMSON_LION, 5, 1f);
    public static final DeferredItem<RobeItem> CORAL_PEACOCK = robe("coral_peacock_robe", RobeItem.Kind.CORAL_PEACOCK, 5, 1f);
    public static final DeferredItem<RobeItem> HEART_UNIFORM = robe("heart_kingdom_uniform", RobeItem.Kind.HEART, 5, 1f);
    public static final DeferredItem<RobeItem> DIAMOND_COAT = robe("diamond_mage_coat", RobeItem.Kind.DIAMOND, 5, 1f);
    public static final DeferredItem<RobeItem> SPADE_COAT = robe("spade_war_coat", RobeItem.Kind.SPADE, 6, 2f);
    public static final DeferredItem<RobeItem> DEVIL_COAT = robe("devil_bound_coat", RobeItem.Kind.DEVIL, 7, 2f);

    /** 7.86.0: the robes that only have the look of the series (no model in the worn library): the other four squads, then the main characters' own. */
    static {
        Object[][] sets = {{"blue_rose_robe", RobeItem.Kind.BLUE_ROSE}, {"green_mantis_robe", RobeItem.Kind.GREEN_MANTIS}, {"purple_orca_robe", RobeItem.Kind.PURPLE_ORCA}, {"aqua_deer_robe", RobeItem.Kind.AQUA_DEER},
                {"asta_robe", RobeItem.Kind.ASTA}, {"noelle_robe", RobeItem.Kind.NOELLE}, {"vangeance_robe", RobeItem.Kind.VANGEANCE}, {"nozel_robe", RobeItem.Kind.NOZEL}, {"fuegoleon_robe", RobeItem.Kind.FUEGOLEON}, {"charlotte_robe", RobeItem.Kind.CHARLOTTE}, {"jack_robe", RobeItem.Kind.JACK}, {"julius_robe", RobeItem.Kind.JULIUS}};
        for (int i = 0; i < sets.length; i++) robe((String) sets[i][0], (RobeItem.Kind) sets[i][1], i < 4 ? 5 : 6, i < 4 ? 1f : 2f);
    }

    // ---------------------------------------------------------------- relics
    private static DeferredItem<RelicItem> relic(String id, RelicItem.Kind kind, Rarity r) {
        return ITEMS.register(id, () -> new RelicItem(kind, new Item.Properties().stacksTo(kind.stack).rarity(r)));
    }

    public static final DeferredItem<RelicItem> COMMUNICATION_DEVICE = relic("communication_magic_device", RelicItem.Kind.COMMUNICATION, Rarity.UNCOMMON);
    public static final DeferredItem<RelicItem> RUNE_STONE = relic("mana_method_rune_stone", RelicItem.Kind.RUNE_STONE, Rarity.UNCOMMON);
    public static final DeferredItem<RelicItem> SPIRIT_CHARM = relic("spirit_charm", RelicItem.Kind.SPIRIT_CHARM, Rarity.RARE);
    public static final DeferredItem<RelicItem> BOND_THREAD = relic("bond_thread", RelicItem.Kind.BOND_THREAD, Rarity.RARE);
    public static final DeferredItem<RelicItem> FORTUNE_DIE = relic("fortune_die", RelicItem.Kind.FORTUNE_DIE, Rarity.EPIC);
    public static final DeferredItem<RelicItem> GRIMOIRE_CHAIN = relic("grimoire_chain", RelicItem.Kind.GRIMOIRE_CHAIN, Rarity.UNCOMMON);
    public static final DeferredItem<RelicItem> ANTI_BIRD_CHARM = relic("anti_bird_charm", RelicItem.Kind.ANTI_BIRD, Rarity.COMMON);
    public static final DeferredItem<RelicItem> RECOVERY_SALVE = relic("recovery_salve", RelicItem.Kind.RECOVERY_SALVE, Rarity.UNCOMMON);
    public static final DeferredItem<RelicItem> WRITTEN_CONSENT = relic("written_consent", RelicItem.Kind.CONSENT, Rarity.COMMON);
    public static final DeferredItem<Item> DEVIL_CONTRACT = ITEMS.register("devil_contract", () -> new DevilContractItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));      // 4.65.0: a plain craftable item, no longer a relic
    public static final DeferredItem<RelicItem> GAUCHE_MIRROR = relic("gauches_hand_mirror", RelicItem.Kind.GAUCHE_MIRROR, Rarity.RARE);   // 0.34
    // 0.52: Zagred's drops (see BossRelics)
    public static final DeferredItem<RelicItem> SHROUD_OF_MARGINS = relic("shroud_of_margins", RelicItem.Kind.MARGINS, Rarity.EPIC);
    public static final DeferredItem<RelicItem> CIRCLET_OF_THOUGHT = relic("circlet_of_quickened_thought", RelicItem.Kind.QUICKENED, Rarity.EPIC);
    public static final DeferredItem<Item> GRIMOIRE_SUMMONS = ITEMS.register("grimoire_summons", () -> new com.newuniverse.nusmp.wizard.GrimoireSummonsItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));   // 1.6.0
    // the Summoning Crystals (owner): one per card rank H G F E D C B A S, spent by the grimoire to create a card of that rank (Rank E and above); craft 4 amethyst shards -> H, 3 of a rank -> 1 of the next
    public static final DeferredItem<Item>[] SUMMON_CRYSTALS = crystals();
    @SuppressWarnings("unchecked")
    private static DeferredItem<Item>[] crystals() {
        DeferredItem<Item>[] out = new DeferredItem[9];
        String letters = "hgfedcbas";
        for (int i = 0; i < 9; i++) out[i] = ITEMS.register("summon_crystal_" + letters.charAt(i), () -> new Item(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON)));
        return out;
    }
    // the magic items the plant creatures make (herb heals, fruit restores magicules, leaf cleanses, seed gives strength and speed)
    public static final DeferredItem<Item> VERDANT_HERB = ITEMS.register("verdant_herb", () -> new com.newuniverse.nusmp.skillshop.GrassItem(new Item.Properties().stacksTo(16), com.newuniverse.nusmp.skillshop.GrassItem.Kind.HERB));
    public static final DeferredItem<Item> MANA_FRUIT = ITEMS.register("mana_fruit", () -> new com.newuniverse.nusmp.skillshop.GrassItem(new Item.Properties().stacksTo(16), com.newuniverse.nusmp.skillshop.GrassItem.Kind.FRUIT));
    public static final DeferredItem<Item> CLEANSING_LEAF = ITEMS.register("cleansing_leaf", () -> new com.newuniverse.nusmp.skillshop.GrassItem(new Item.Properties().stacksTo(16), com.newuniverse.nusmp.skillshop.GrassItem.Kind.LEAF));
    public static final DeferredItem<Item> VIGOR_SEED = ITEMS.register("vigor_seed", () -> new com.newuniverse.nusmp.skillshop.GrassItem(new Item.Properties().stacksTo(16), com.newuniverse.nusmp.skillshop.GrassItem.Kind.SEED));
    // the Blank Card (pack file 4): catches the echo of a boss; right-click is handled by SummonerEcho
    public static final DeferredItem<Item> BLANK_CARD = ITEMS.register("blank_card", () -> new com.newuniverse.nusmp.skillshop.BlankCardItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    // 6.76.0: the witch's skill scrolls (pack file 10): one per kind of skill; the shop rolls the skill when one is bought
    public static final DeferredItem<Item> SKILL_SCROLL = ITEMS.register("skill_scroll", () -> new com.newuniverse.nusmp.skillshop.SkillScrollItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON), com.newuniverse.nusmp.skillshop.SkillScrollItem.Kind.COMMON));
    public static final DeferredItem<Item> SKILL_SCROLL_UNIQUE = ITEMS.register("skill_scroll_unique", () -> new com.newuniverse.nusmp.skillshop.SkillScrollItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), com.newuniverse.nusmp.skillshop.SkillScrollItem.Kind.UNIQUE));
    public static final DeferredItem<Item> SKILL_SCROLL_ULTIMATE = ITEMS.register("skill_scroll_ultimate", () -> new com.newuniverse.nusmp.skillshop.SkillScrollItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant(), com.newuniverse.nusmp.skillshop.SkillScrollItem.Kind.ULTIMATE));
    // the four crafted Reinforcement spells: a page per metal, written into the player's grimoire (book.CraftedSpells)
    public static final java.util.List<DeferredItem<Item>> REINFORCEMENT_PAGES = java.util.Arrays.stream(com.newuniverse.nusmp.book.CraftedSpells.Metal.values())
            .map(m -> ITEMS.<Item>register(m.itemId(), () -> new com.newuniverse.nusmp.book.CraftedSpells.PageItem(new Item.Properties().stacksTo(16).rarity(Rarity.values()[m.ordinal()]), m))).toList();
    public static final DeferredItem<Item> MAGIC_STONE = ITEMS.register("magic_stone", () -> new com.newuniverse.nusmp.mana.MagicStoneItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC).fireResistant()));   // 1.5.0: negative mana
    public static final DeferredItem<Item> HEART_OF_WORDS = ITEMS.register("heart_of_words", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredItem<RelicItem> GALE_FEATHER = relic("gale_feather", RelicItem.Kind.GALE_FEATHER, Rarity.EPIC);          // 0.100: Sylph's drop

    // ---------------------------------------------------------------- magic tools (attribute conduction)
    public static final DeferredItem<SwordItem> MAGIC_TOOL_SWORD = ITEMS.register("magic_tool_sword",
            () -> new MagicToolSword(Tiers.IRON, new Item.Properties().attributes(SwordItem.createAttributes(Tiers.IRON, (float) (com.newuniverse.nusmp.relics.WeaponGrades.damageOr("magic_tool_sword", 6.0) - 3.0), -2.4f))));
    public static final DeferredItem<SwordItem> MAGIC_TOOL_SPEAR = ITEMS.register("magic_tool_spear",
            () -> new MagicToolSword(Tiers.IRON, new Item.Properties().attributes(SwordItem.createAttributes(Tiers.IRON, (float) (com.newuniverse.nusmp.relics.WeaponGrades.damageOr("magic_tool_spear", 7.0) - 3.0), -2.9f))));
    public static final DeferredItem<WavecallerStaffItem> WAVECALLER_STAFF = ITEMS.register("wavecaller_staff", WavecallerStaffItem::new);   // 6.13.0: the Wavecaller Adept's staff
    public static final DeferredItem<MoonbladeItem> WANING_MOONBLADE = ITEMS.register("waning_moonblade", () -> new MoonbladeItem("waning_moonblade", 8.0, -2.0f));   // 6.21.0: Moonblade Dancer's off-hand blade
    public static final DeferredItem<MoonbladeItem> WAXING_MOONBLADE = ITEMS.register("waxing_moonblade", () -> new MoonbladeItem("waxing_moonblade", 9.0, -2.2f));   // 6.21.0: Moonblade Dancer's main blade
    public static final DeferredItem<DarkMasterStaffItem> DARK_MASTER_STAFF = ITEMS.register("dark_master_staff", DarkMasterStaffItem::new);   // Jean du Vix's staff (Blender mesh)
    public static final DeferredItem<DeathGazeItem> DEATH_GAZE = ITEMS.register("death_gaze", DeathGazeItem::new);   // the Legendary Skeleton's greatsword (Blender mesh)
    public static final DeferredItem<EldersSpearItem> ELDERS_SPEAR = ITEMS.register("elders_spear", EldersSpearItem::new);   // the Elder Zombie Greater Spearer's spear (Blender mesh)
    public static final DeferredItem<NamelessSceptreItem> NAMELESS_SCEPTRE = ITEMS.register("nameless_sceptre", NamelessSceptreItem::new);   // Nameless: the Hollow Sovereign's Sceptre (3% drop)
    // ART-2 (wiring phase 4): the seven Blender weapons of the UR / SUR Gacha followers (docs/owner/art/weapons, tools/blender/gacha_weapons_export.py)
    public static final DeferredItem<GachaWeaponItem> EMBERWAKE_STAFF = ITEMS.register("emberwake_staff", () -> new GachaWeaponItem("emberwake_staff", 9.0, -2.7f, net.minecraft.ChatFormatting.GOLD));
    public static final DeferredItem<GachaWeaponItem> RIMEFANG_DAGGER = ITEMS.register("rimefang_dagger", () -> new GachaWeaponItem("rimefang_dagger", 6.0, -1.6f, net.minecraft.ChatFormatting.AQUA));
    public static final DeferredItem<GachaWeaponItem> STARLESS_ORRERY = ITEMS.register("starless_orrery", () -> new GachaWeaponItem("starless_orrery", 10.0, -2.7f, net.minecraft.ChatFormatting.LIGHT_PURPLE));
    public static final DeferredItem<GachaWeaponItem> SANGUINE_REGALIA = ITEMS.register("sanguine_regalia", () -> new GachaWeaponItem("sanguine_regalia", 11.0, -2.4f, net.minecraft.ChatFormatting.RED));
    public static final DeferredItem<GachaWeaponItem> BROKENBOND = ITEMS.register("brokenbond", () -> new GachaWeaponItem("brokenbond", 10.0, -2.6f, net.minecraft.ChatFormatting.AQUA));
    public static final DeferredItem<GachaBowItem> VEILBOW = ITEMS.register("veilbow", () -> new GachaBowItem(new Item.Properties().durability(900).rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredItem<GachaShieldItem> BASTION_AEGIS = ITEMS.register("bastion_aegis", () -> new GachaShieldItem(new Item.Properties().durability(800).rarity(net.minecraft.world.item.Rarity.EPIC)));
    // 6.55.0 (ART-1): the ten Blender weapons of the eight NPC designs (docs/owner/art/npc_designs/item_models)
    public static final DeferredItem<GachaWeaponItem> CAIRNBREAKER_MAUL = ITEMS.register("cairnbreaker_maul", () -> new GachaWeaponItem("cairnbreaker_maul", 11.0, -3.1f, net.minecraft.ChatFormatting.GRAY));
    public static final DeferredItem<GachaShieldItem> MONOLITH_SHIELD = ITEMS.register("monolith_shield", () -> new GachaShieldItem(new Item.Properties().durability(1400).rarity(net.minecraft.world.item.Rarity.EPIC), "monolith_shield"));
    public static final DeferredItem<GachaWeaponItem> CANTORS_CINDERSTAFF = ITEMS.register("cantors_cinderstaff", () -> new GachaWeaponItem("cantors_cinderstaff", 9.0, -2.7f, net.minecraft.ChatFormatting.GOLD));
    public static final DeferredItem<GachaWeaponItem> ZEPHYRS_SIGH = ITEMS.register("zephyrs_sigh", () -> new GachaWeaponItem("zephyrs_sigh", 8.0, -2.4f, net.minecraft.ChatFormatting.GREEN));
    public static final DeferredItem<GachaWeaponItem> AURORA_TONIC_TRAY = ITEMS.register("aurora_tonic_tray", () -> new GachaWeaponItem("aurora_tonic_tray", 6.0, -2.4f, net.minecraft.ChatFormatting.LIGHT_PURPLE));
    public static final DeferredItem<GachaWeaponItem> AURORA_LANTERN = ITEMS.register("aurora_lantern", () -> new GachaWeaponItem("aurora_lantern", 5.0, -2.0f, net.minecraft.ChatFormatting.AQUA));
    public static final DeferredItem<GachaBowItem> NIGHTFALLS_REACH = ITEMS.register("nightfalls_reach", () -> new GachaBowItem(new Item.Properties().durability(900).rarity(net.minecraft.world.item.Rarity.EPIC), "nightfalls_reach"));
    public static final DeferredItem<GachaWeaponItem> SERAPH_WING_HALBERD = ITEMS.register("seraph_wing_halberd", () -> new GachaWeaponItem("seraph_wing_halberd", 10.0, -2.8f, net.minecraft.ChatFormatting.WHITE));
    public static final DeferredItem<GachaShieldItem> TIMEKEEPERS_BULWARK = ITEMS.register("timekeepers_bulwark", () -> new GachaShieldItem(new Item.Properties().durability(1400).rarity(net.minecraft.world.item.Rarity.EPIC), "timekeepers_bulwark"));
    public static final DeferredItem<GachaWeaponItem> SUNBRAND = ITEMS.register("sunbrand", () -> new GachaWeaponItem("sunbrand", 10.0, -2.4f, net.minecraft.ChatFormatting.YELLOW));
    public static final DeferredItem<MagicToolBow> MAGIC_TOOL_BOW = ITEMS.register("magic_tool_bow",
            () -> new MagicToolBow(new Item.Properties().durability(500)));

    // ---------------------------------------------------------------- swords
    private static DeferredItem<MagicWeaponItem> weapon(String id, MagicWeaponItem.Kind kind) {
        return ITEMS.register(id, () -> new MagicWeaponItem(kind));
    }
    public static final DeferredItem<MagicWeaponItem> DEMON_SLASHER_KATANA = weapon("demon_slasher_katana", MagicWeaponItem.Kind.DEMON_SLASHER_KATANA);
    public static final DeferredItem<MagicWeaponItem> MIASMA_KATANA = weapon("miasma_infused_katana", MagicWeaponItem.Kind.MIASMA_KATANA);
    public static final DeferredItem<MagicWeaponItem> SPELL_FORGED_RAPIER = weapon("spell_forged_rapier", MagicWeaponItem.Kind.SPELL_FORGED_RAPIER);
    public static final DeferredItem<MagicWeaponItem> SEVERING_GREATSWORD = weapon("severing_greatsword", MagicWeaponItem.Kind.SEVERING_GREATSWORD);
    // 0.48: the Genesis Demon-Slayer replaces the 0.28 sword at the same id (Black Divider kept; see DemonSlayerSwordItem)
    public static final DeferredItem<MagicWeaponItem> DEMON_SLAYER = ITEMS.register("demon_slayer_sword", () -> new DemonSlayerSwordItem());
    public static final DeferredItem<MagicWeaponItem> DEMON_DWELLER = weapon("demon_dweller_sword", MagicWeaponItem.Kind.DEMON_DWELLER);
    public static final DeferredItem<MagicWeaponItem> DEMON_DESTROYER = weapon("demon_destroyer_sword", MagicWeaponItem.Kind.DEMON_DESTROYER);
    // 0.28: Licht's white swords (Sword Magic), drawn from the grimoire
    public static final DeferredItem<MagicWeaponItem> LICHT_DWELLER = weapon("licht_dweller_sword", MagicWeaponItem.Kind.LICHT_DWELLER);
    public static final DeferredItem<MagicWeaponItem> LICHT_DESTROYER = weapon("licht_destroyer_sword", MagicWeaponItem.Kind.LICHT_DESTROYER);
    // 0.32: the Rimeheart Runeblade
    public static final DeferredItem<MagicWeaponItem> RIMEHEART_RUNEBLADE = weapon("rimeheart_runeblade", MagicWeaponItem.Kind.RIMEHEART);
    // 0.52: Zagred's quill-blade
    public static final DeferredItem<MagicWeaponItem> LAST_WORD = weapon("last_word", MagicWeaponItem.Kind.LAST_WORD);
    // 0.91: the first Wizard King's legacy sword
    public static final DeferredItem<MagicWeaponItem> ELSDOCIA = weapon("elsdocia", MagicWeaponItem.Kind.ELSDOCIA);

    // 0.100: the weapons of the "Custom weapon i want added" reference sheets (see ReferenceWeapons)
    public static final DeferredItem<MagicWeaponItem> QUICKLINGS_IVY = weapon("quicklings_ivy", MagicWeaponItem.Kind.QUICKLINGS_IVY);
    public static final DeferredItem<MagicWeaponItem> MAGEBANE_LONGSWORD = weapon("magebane_longsword", MagicWeaponItem.Kind.MAGEBANE_LONGSWORD);
    public static final DeferredItem<MagicWeaponItem> PRISM_BLADE = weapon("prism_blade", MagicWeaponItem.Kind.PRISM_BLADE);
    public static final DeferredItem<MagicWeaponItem> THUNDERCLEAVE = weapon("thundercleave", MagicWeaponItem.Kind.THUNDERCLEAVE);
    public static final DeferredItem<MagicWeaponItem> BLOODBOUND_KATANA = weapon("bloodbound_katana", MagicWeaponItem.Kind.BLOODBOUND_KATANA);
    public static final DeferredItem<MagicWeaponItem> PERMAFROST_SABRE = weapon("permafrost_sabre", MagicWeaponItem.Kind.PERMAFROST_SABRE);
    public static final DeferredItem<MagicWeaponItem> CYCLONE_RAPIER = weapon("cyclone_rapier", MagicWeaponItem.Kind.CYCLONE_RAPIER);
    // the two crossbows of the "Magic Item Compendium I" sheet (see BoltArts)
    public static final DeferredItem<MagicWeaponItem> BOLT_THROWER = weapon("bolt_thrower", MagicWeaponItem.Kind.BOLT_THROWER);
    public static final DeferredItem<MagicWeaponItem> CROSSBOW_OF_SWIFT_DEATH = weapon("crossbow_of_swift_death", MagicWeaponItem.Kind.CROSSBOW_OF_SWIFT_DEATH);
    // the Club of Rot and the Doom Hammer of the same sheet (see RotDoomArts)
    public static final DeferredItem<MagicWeaponItem> CLUB_OF_ROT = weapon("club_of_rot", MagicWeaponItem.Kind.CLUB_OF_ROT);
    public static final DeferredItem<MagicWeaponItem> DOOM_HAMMER = weapon("doom_hammer", MagicWeaponItem.Kind.DOOM_HAMMER);
    // the Magebane Shield (off-hand shield) and the Weapon of Resurgence of the paladin sheet (see MagebaneShieldArts, ResurgenceArts)
    public static final DeferredItem<MagicWeaponItem> MAGEBANE_SHIELD = weapon("magebane_shield", MagicWeaponItem.Kind.MAGEBANE_SHIELD);
    public static final DeferredItem<MagicWeaponItem> WEAPON_OF_RESURGENCE = weapon("weapon_of_resurgence", MagicWeaponItem.Kind.WEAPON_OF_RESURGENCE);
    // the Brooch Pin and the Hand of Providence (see PinProvidenceArts)
    public static final DeferredItem<MagicWeaponItem> BROOCH_PIN = weapon("brooch_pin", MagicWeaponItem.Kind.BROOCH_PIN);
    // the cook's tool of the dungeon (1.19.0; see ButcherArts)
    public static final DeferredItem<MagicWeaponItem> BUTCHER_CLEAVER = weapon("butcher_cleaver", MagicWeaponItem.Kind.BUTCHER_CLEAVER);
    public static final DeferredItem<MagicWeaponItem> HAND_OF_PROVIDENCE = weapon("hand_of_providence", MagicWeaponItem.Kind.HAND_OF_PROVIDENCE);

    // 0.44: Painting Magic's palette & brush (manifested by a Painting grimoire; see book.PaintStudio)
    public static final DeferredItem<PaintToolItem> PAINT_BRUSH = ITEMS.register("paint_brush", () -> new PaintToolItem(PaintToolItem.Kind.BRUSH));
    public static final DeferredItem<PaintToolItem> PAINT_PALETTE = ITEMS.register("paint_palette", () -> new PaintToolItem(PaintToolItem.Kind.PALETTE));

    // 0.47: Kotodama's otherworldly trident (spoken into being, bound; see book.KotodamaWords). Not in the creative tab.
    public static final DeferredItem<OtherworldTridentItem> OTHERWORLD_TRIDENT = ITEMS.register("otherworld_trident", OtherworldTridentItem::new);

    /** Spirit Lord Skill: grants the non-grimoire Spirit Lord path. */
    public static final DeferredItem<SpiritLordSkillItem> SPIRIT_LORD_SKILL = ITEMS.register("spirit_lord_skill", SpiritLordSkillItem::new);
    /** Physical key charge collected through Key Magic and consumed by Janus Abigail. */
    public static final DeferredItem<Item> MAGIC_KEY = ITEMS.register("magic_key",
            () -> new MagicKeyItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    public static List<DeferredItem<? extends Item>> all() {
        List<DeferredItem<? extends Item>> l = new java.util.ArrayList<>();
        for (RobeSet s : SETS) { l.add(s.hood()); l.add(s.chest()); l.add(s.legs()); l.add(s.boots()); }
        l.addAll(List.of(DEMON_SLASHER_KATANA, MIASMA_KATANA, SPELL_FORGED_RAPIER, SEVERING_GREATSWORD, DEMON_SLAYER, DEMON_DWELLER, DEMON_DESTROYER, LICHT_DWELLER, LICHT_DESTROYER, RIMEHEART_RUNEBLADE, ELSDOCIA));
        l.addAll(List.of(COMMUNICATION_DEVICE, RUNE_STONE, SPIRIT_CHARM, BOND_THREAD, FORTUNE_DIE,
                GRIMOIRE_CHAIN, ANTI_BIRD_CHARM, RECOVERY_SALVE, WRITTEN_CONSENT, DEVIL_CONTRACT, GAUCHE_MIRROR, MAGIC_TOOL_SWORD, MAGIC_TOOL_SPEAR, MAGIC_TOOL_BOW, SPIRIT_LORD_SKILL, WAVECALLER_STAFF, WANING_MOONBLADE, WAXING_MOONBLADE, NAMELESS_SCEPTRE, DARK_MASTER_STAFF, DEATH_GAZE, ELDERS_SPEAR,
                EMBERWAKE_STAFF, RIMEFANG_DAGGER, STARLESS_ORRERY, SANGUINE_REGALIA, BROKENBOND, VEILBOW, BASTION_AEGIS,
                CAIRNBREAKER_MAUL, MONOLITH_SHIELD, CANTORS_CINDERSTAFF, ZEPHYRS_SIGH, AURORA_TONIC_TRAY, AURORA_LANTERN, NIGHTFALLS_REACH, SERAPH_WING_HALBERD, TIMEKEEPERS_BULWARK, SUNBRAND));
        l.addAll(List.of(PAINT_BRUSH, PAINT_PALETTE));                                          // 0.44
        l.addAll(List.of(LAST_WORD, SHROUD_OF_MARGINS, CIRCLET_OF_THOUGHT, HEART_OF_WORDS));    // 0.52
        l.addAll(List.of(QUICKLINGS_IVY, MAGEBANE_LONGSWORD, PRISM_BLADE, THUNDERCLEAVE, BLOODBOUND_KATANA, PERMAFROST_SABRE, CYCLONE_RAPIER, GALE_FEATHER));   // 0.100
        l.addAll(List.of(BOLT_THROWER, CROSSBOW_OF_SWIFT_DEATH));                                // the two crossbows
        l.addAll(List.of(CLUB_OF_ROT, DOOM_HAMMER));                                             // the Club of Rot and the Doom Hammer
        l.addAll(List.of(BROOCH_PIN, HAND_OF_PROVIDENCE));                                       // the Brooch Pin and the Hand of Providence
        l.addAll(List.of(MAGEBANE_SHIELD, WEAPON_OF_RESURGENCE));                                // the Magebane Shield and the Weapon of Resurgence
        l.add(BUTCHER_CLEAVER);                                                                   // 1.19.0
        l.add(GRIMOIRE_SUMMONS);                                                                  // 1.6.0
        l.add(MAGIC_STONE);                                                                       // 1.5.0
        l.addAll(REINFORCEMENT_PAGES);
        l.add(MAGIC_KEY);
        return l;
    }
}
