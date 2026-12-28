package com.newuniverse.nusmp.item;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 0.50: Tensura engravings on this mod's weapons. Tensura Reincarnated's engravings are its enchantments (the
 * {@code #tensura:engraving} tag: severance, barrier piercing, holy weapon, magic interference ...); every weapon here comes
 * engraved with the ones that fit its lore. Owner rule (CLAUDE.md): every new or reworked weapon gets its engravings listed here.
 * <p>
 * A weapon is engraved once, the first time it sits in a player's inventory (crafted, given, looted or taken from the creative
 * tab), and the stack is marked "NUEngraved" so a grindstone or a re-engrave is not undone. A level above an engraving's max is
 * capped; an id Tensura doesn't have (an older or newer Tensura) is skipped.
 */
public final class WeaponEngravings {
    private WeaponEngravings() {}

    record Engraving(String id, int level) {}

    static Engraving e(String id, int level) { return new Engraving(id, level); }

    /** Item id (anime_multiverse:) -> its engravings. */
    static final Map<String, List<Engraving>> ENGRAVINGS = Map.ofEntries(
            Map.entry("demon_slasher_katana", List.of(e("anime_multiverse:anti_magic", 1), e("barrier_piercing", 2), e("swift", 1))), // Asta's: cuts through magic
            Map.entry("miasma_infused_katana", List.of(e("severance", 2), e("enervation", 1))),             // Yami: dimension-cutting darkness
            Map.entry("spell_forged_rapier", List.of(e("swift", 2), e("magic_weapon", 1))),                 // spatial edge, spell-forged
            Map.entry("severing_greatsword", List.of(e("severance", 2), e("crushing", 1))),                 // Sword Rain, a heavy cleaver
            Map.entry("demon_slayer_sword", List.of(e("anime_multiverse:anti_magic", 1), e("barrier_piercing", 3), e("magic_interference", 1))), // the Genesis anti-magic blade
            Map.entry("demon_dweller_sword", List.of(e("anime_multiverse:anti_magic", 1), e("barrier_piercing", 2), e("energy_steal", 1))), // drinks the magic it cuts
            Map.entry("demon_destroyer_sword", List.of(e("anime_multiverse:anti_magic", 1), e("magic_interference", 1), e("sturdy", 2))), // undoes spell effects
            Map.entry("licht_dweller_sword", List.of(e("holy_weapon", 2), e("elemental_boost", 1))),        // Licht's white blades
            Map.entry("licht_destroyer_sword", List.of(e("holy_weapon", 2), e("barrier_piercing", 1))),
            Map.entry("rimeheart_runeblade", List.of(e("elemental_boost", 2), e("magicule_absorption", 1))), // a cryo mana lattice
            Map.entry("otherworld_trident", List.of(e("soul_eater", 1), e("elemental_boost", 1))),          // Zagred's otherworld weapon
            Map.entry("wavecaller_staff", List.of(e("elemental_boost", 2), e("magic_weapon", 1), e("magicule_absorption", 1), e("swift", 1))),   // 6.13.0: a tide-bound casting staff
            Map.entry("elders_spear", List.of(e("barrier_piercing", 1), e("soul_eater", 1), e("severance", 1))),   // a spear that pierces wards and drinks souls
            Map.entry("death_gaze", List.of(e("severance", 1), e("soul_eater", 1), e("magic_interference", 1), e("swift", 1))),   // the Legendary Skeleton's greatsword: it cuts through spells and drinks souls
            Map.entry("dark_master_staff", List.of(e("magic_weapon", 1), e("magicule_absorption", 1), e("soul_eater", 1), e("elemental_boost", 1))),   // Jean du Vix: a necromancer's staff
            Map.entry("nameless_sceptre", List.of(e("magic_interference", 1), e("barrier_piercing", 1), e("magicule_absorption", 1), e("soul_eater", 1))),   // Nameless: the Hollow Sovereign's Sceptre (a lich's staff: spell-breaking, soul-drinking)
            Map.entry("waning_moonblade", List.of(e("severance", 1), e("magic_interference", 1), e("swift", 1))),   // 6.21.0: the dimming blade
            Map.entry("waxing_moonblade", List.of(e("holy_weapon", 1), e("barrier_piercing", 1), e("swift", 1))),   // 6.21.0: the brightening blade
            Map.entry("emberwake_staff", List.of(e("magic_interference", 1), e("severance", 1))),   // ART-2 phase 4 (design.md of the weapon)
            Map.entry("rimefang_dagger", List.of(e("severance", 1), e("barrier_piercing", 1))),   // ART-2 phase 4 (design.md of the weapon)
            // ---- ART-1 gacha NPC weapons (STAGED: paste into WeaponEngravings.ENGRAVINGS when main registers the items). Ids are the real
            // Tensura engravings already used in this file (#tensura:engraving); a missing id is skipped at runtime.
            Map.entry("cairnbreaker_maul", List.of(e("crushing", 2), e("sturdy", 2), e("enervation", 1))),          // Stonehide's maul: heavy, breaks guards
            Map.entry("monolith_shield", List.of(e("sturdy", 3), e("magic_protection", 1))),                         // a standing-stone shield
            Map.entry("cantors_cinderstaff", List.of(e("elemental_boost", 2), e("magic_weapon", 1), e("magicule_absorption", 1))), // Cinder Sage: fire-bound casting staff
            Map.entry("zephyrs_sigh", List.of(e("swift", 2), e("severance", 1), e("elemental_boost", 1))),          // Gale Lancer: wind-cutting leaf spear
            Map.entry("aurora_tonic_tray", List.of(e("restoration", 1), e("vitality", 1))),                          // Aurora Maid: tonic that heals
            Map.entry("aurora_lantern", List.of(e("magic_protection", 2), e("restoration", 1))),                     // her ward lantern
            Map.entry("nightfalls_reach", List.of(e("magic_weapon", 1), e("barrier_piercing", 2), e("energy_steal", 1))), // Void Fletcher: eclipse recurve
            Map.entry("seraph_wing_halberd", List.of(e("holy_weapon", 2), e("severance", 1), e("swift", 1))),        // War-Doll: seraph feather-halberd
            Map.entry("timekeepers_bulwark", List.of(e("sturdy", 2), e("magic_interference", 1), e("magic_protection", 1))), // Clockwork: clock shield
            Map.entry("sunbrand", List.of(e("holy_weapon", 2), e("barrier_piercing", 1), e("elemental_boost", 1))),  // Dawnbreaker: Dawn-Edge
            Map.entry("starless_orrery", List.of(e("magic_interference", 1), e("barrier_piercing", 1))),   // ART-2 phase 4 (design.md of the weapon)
            Map.entry("bastion_aegis", List.of(e("magic_interference", 1), e("severance", 1))),   // ART-2 phase 4 (design.md of the weapon)
            Map.entry("sanguine_regalia", List.of(e("severance", 1), e("barrier_piercing", 1))),   // ART-2 phase 4 (design.md of the weapon)
            Map.entry("veilbow", List.of(e("magic_interference", 1), e("barrier_piercing", 1))),   // ART-2 phase 4 (design.md of the weapon)
            Map.entry("brokenbond", List.of(e("severance", 1), e("barrier_piercing", 1))),   // ART-2 phase 4 (design.md of the weapon)
            Map.entry("magic_tool_sword", List.of(e("magic_weapon", 1))),                                   // mana-forged tools
            Map.entry("magic_tool_spear", List.of(e("magic_weapon", 1))),
            Map.entry("magic_tool_bow", List.of(e("magic_weapon", 1))),
            Map.entry("last_word", List.of(e("barrier_piercing", 2), e("severance", 1))),                   // 0.52: Zagred's quill-blade
            Map.entry("elsdocia", List.of(e("anime_multiverse:legacy_of_the_wizard_kings", 1), e("magic_interference", 2), e("magicule_absorption", 2), e("barrier_piercing", 1))),
            // the two crossbows of the "Magic Item Compendium I" sheet
            Map.entry("bolt_thrower", List.of(e("barrier_piercing", 2), e("severance", 1), e("elemental_boost", 1), e("magic_weapon", 1))), // bolts of force that go through wards and cut cleanly
            Map.entry("crossbow_of_swift_death", List.of(e("severance", 2), e("barrier_piercing", 1), e("enervation", 1), e("soul_eater", 1))), // a quick death: cuts, saps, takes the soul
            // the Club of Rot and the Doom Hammer of the same sheet
            Map.entry("club_of_rot", List.of(e("enervation", 2), e("soul_eater", 1), e("crushing", 1), e("energy_steal", 1))),   // rot saps strength and takes the life: a bone club that does not heal clean
            Map.entry("doom_hammer", List.of(e("crushing", 3), e("severance", 2), e("sturdy", 1), e("barrier_piercing", 1))),   // a coffin-wood haft, a black-iron head: it breaks what it strikes
            // the Magebane Shield and the Weapon of Resurgence
            Map.entry("magebane_shield", List.of(e("magic_interference", 1), e("magicule_absorption", 2), e("magic_protection", 1), e("sturdy", 2))),   // made in the Spellplague days to absorb and repel magic
            Map.entry("weapon_of_resurgence", List.of(e("holy_weapon", 2), e("restoration", 1), e("vitality", 1), e("sturdy", 1))),                       // a paladin's blade: holy, mending, bonded
            // the Brooch Pin and the Hand of Providence
            Map.entry("brooch_pin", List.of(e("severance", 2), e("barrier_piercing", 2))),                               // a pin that cuts clean and goes through wards
            Map.entry("hand_of_providence", List.of(e("holy_weapon", 2), e("restoration", 2), e("magic_protection", 1), e("sturdy", 1), e("crushing", 1))), // a god's fist: holy, mending, warding, hard-hitting
            // the Butcher Cleaver of the Living Dungeon
            Map.entry("butcher_cleaver", List.of(e("severance", 2), e("sturdy", 1), e("enervation", 1))),                 // cuts clean along the weak point and saps what it wounds
            // 0.100: the reference-sheet weapons
            Map.entry("quicklings_ivy", List.of(e("swift", 2), e("magic_weapon", 1), e("enervation", 1))),               // living ivy, poisons and slows
            Map.entry("shishou", List.of(e("severance", 2), e("barrier_piercing", 2), e("magicule_absorption", 2), e("energy_steal", 1), e("magic_interference", 1))),   // Shishou, the talking sword (Akashic Relic): cuts clean, goes through wards, drinks the magic of what it eats
            Map.entry("shishou_katana", List.of(e("severance", 2), e("barrier_piercing", 2), e("magicule_absorption", 2), e("energy_steal", 1), e("magic_interference", 1))),
            Map.entry("shishou_spear", List.of(e("severance", 2), e("barrier_piercing", 2), e("magicule_absorption", 2), e("energy_steal", 1), e("magic_interference", 1))),
            Map.entry("shishou_daggers", List.of(e("severance", 2), e("barrier_piercing", 2), e("magicule_absorption", 2), e("energy_steal", 1), e("magic_interference", 1))),
            Map.entry("shishou_greatsword", List.of(e("severance", 2), e("barrier_piercing", 2), e("magicule_absorption", 2), e("energy_steal", 1), e("magic_interference", 1))),
            Map.entry("shishou_shield", List.of(e("severance", 2), e("barrier_piercing", 2), e("magicule_absorption", 2), e("energy_steal", 1), e("magic_interference", 1))),
            Map.entry("magebane_longsword", List.of(e("magic_interference", 2), e("barrier_piercing", 2), e("magicule_absorption", 1))), // bane of mages
            Map.entry("prism_blade", List.of(e("holy_weapon", 2), e("elemental_boost", 2), e("barrier_piercing", 1))),   // a blade of refracted light
            Map.entry("thundercleave", List.of(e("elemental_boost", 2), e("crushing", 2), e("severance", 1))),           // a thunder-struck greatsword
            Map.entry("bloodbound_katana", List.of(e("energy_steal", 2), e("severance", 1), e("soul_eater", 1))),        // drinks the blood it draws
            Map.entry("permafrost_sabre", List.of(e("elemental_boost", 2), e("swift", 1), e("sturdy", 1))),              // frost-grained, one of the Boreal Blades
            Map.entry("cyclone_rapier", List.of(e("swift", 2), e("elemental_boost", 1), e("magic_weapon", 1))),        // gale-etched, one of the Boreal Blades
            // 1.62.0: the weapons of The Rising of the Shield Hero (docs/heroweapon/weapon_<name>.md section 8 gives the reason for each engraving)
            Map.entry("vassal_mirror", List.of(e("magic_interference", 2), e("magic_protection", 1), e("elemental_boost", 1))),   // glass that turns spells aside and stores their light
            Map.entry("vassal_instrument", List.of(e("swift", 1), e("magic_weapon", 1), e("enervation", 1))),   // a violin and bow: quick, magical, its dirges sap strength
            Map.entry("vassal_harpoon", List.of(e("barrier_piercing", 2), e("elemental_boost", 2), e("severance", 1))),   // a lightning harpoon that skewers through wards and fells whales
            Map.entry("vassal_sewing_set", List.of(e("severance", 1), e("restoration", 1), e("magic_interference", 1))),   // a needle that cuts clean, mends, and seals
            Map.entry("vassal_chain", List.of(e("sturdy", 2), e("enervation", 2), e("crushing", 1))),   // a heavy war chain: hard to break, tiring to be caught in, hits like a flail
            Map.entry("legendary_shield", List.of(e("sturdy", 3), e("magic_protection", 2), e("magic_interference", 1), e("holy_weapon", 1))),   // the Legendary Shield: unbreakable, wards magic, a holy weapon of the Waves
            Map.entry("legendary_sword", List.of(e("swift", 2), e("severance", 2), e("barrier_piercing", 1), e("holy_weapon", 1))),   // the Legendary Sword: fast clean strikes through wards, a holy weapon of the Waves
            Map.entry("vassal_fan", List.of(e("swift", 2), e("elemental_boost", 1), e("magicule_absorption", 1))),   // Glass' fan: wind, glide; residue is absorbed magic
            Map.entry("vassal_scythe", List.of(e("soul_eater", 2), e("severance", 1), e("energy_steal", 1))),   // every kill gathers a soul; clean reaping cut; capped heals
            Map.entry("vassal_katana", List.of(e("severance", 2), e("swift", 2), e("barrier_piercing", 1))),   // duelist: lines, iaido speed, thrusts through a guard
            Map.entry("vassal_book", List.of(e("magic_weapon", 1), e("elemental_boost", 2), e("restoration", 1), e("magic_protection", 1))),   // spellbook: fire/lightning pages, Healing Verse, Paper Wall
            Map.entry("vassal_hammer", List.of(e("crushing", 3), e("sturdy", 2), e("enervation", 1))),   // heavy blunt head that breaks armour and poise, forge-hardened, saps what it breaks
            Map.entry("vassal_claw", List.of(e("swift", 2), e("severance", 2), e("energy_steal", 1))),   // lightest, fastest weapon; cuts open wounds; the gem feeds on what bleeds
            Map.entry("vassal_axe", List.of(e("severance", 2), e("crushing", 2), e("sturdy", 1))),   // cleaving arcs, heavy chops that break strength and guard, a body hardened by Brawn
            Map.entry("vassal_whip", List.of(e("swift", 1), e("enervation", 1), e("magic_interference", 1))),   // quick lash that binds and saps; takes hold of the power of monsters
            Map.entry("ruyi_power_pole", List.of(e("crushing", 2), e("swift", 2), e("sturdy", 2))),   // Goku's Power Pole: extends at the wielder's call, a heavy, quick, unbreakable staff (rule 6)
            Map.entry("legendary_spear", List.of(e("holy_weapon", 2), e("barrier_piercing", 3), e("swift", 2), e("restoration", 1))),   // Motoyasu's Cardinal weapon: holy, a lance and beams that go through wards, the fast one of the four, and Time Reversal mends
            Map.entry("legendary_bow", List.of(e("holy_weapon", 2), e("barrier_piercing", 2), e("swift", 2), e("elemental_boost", 1))),   // Itsuki's Cardinal weapon: holy, arrows of light that go through wards, a quick draw, frost and fire in its rains
            Map.entry("vassal_staff", List.of(e("magic_weapon", 1), e("swift", 1), e("magic_interference", 1))),   // a casting focus; accelerated casting is its signature; Magic Prism and Float Mirror bend others' magic
            Map.entry("vassal_gauntlet", List.of(e("crushing", 2), e("barrier_piercing", 1), e("sturdy", 1))),   // fists that break defences (Turtle Crush, Conflagration Fist); the quaking shock and palm go through guards; the gauntlet is armour too (Iron Guard)
            Map.entry("vassal_projectile", List.of(e("swift", 2), e("severance", 1), e("magic_weapon", 1))),   // speed of throw; knives, kunai and chakrams cut clean; the base form is a blade conjured through the gem
            Map.entry("vassal_carriage", List.of(e("sturdy", 2), e("crushing", 1), e("swift", 1), e("vitality", 1))),   // built to protect those aboard; rams and runs foes down; Haikuikku and the Queen's pull; the Soothing Ride tends the riders
            // 1.99.0: the monster-drop weapons of the dungeon loot (labyrinth/loot/roster.json lists the same engravings)
            Map.entry("goblin_fang_dagger", List.of(e("swift", 1), e("severance", 1))),                                  // a quick stab that cuts clean
            Map.entry("delvers_longsword", List.of(e("sturdy", 1), e("severance", 1))),                                  // the plain sword a delver trusts: hard to break, cuts clean
            Map.entry("bone_lance", List.of(e("soul_eater", 1), e("enervation", 1), e("barrier_piercing", 1))),          // bone of the dead: takes a soul, saps, goes through wards
            Map.entry("orc_cleaver", List.of(e("crushing", 2), e("sturdy", 1))),                                         // a slab of orc iron that breaks what it hits
            Map.entry("shadowsteel_katana", List.of(e("severance", 2), e("swift", 1), e("barrier_piercing", 1))),        // dark steel: a fast clean cut that parts wards
            Map.entry("drakefang_greatsword", List.of(e("elemental_boost", 1), e("crushing", 1), e("severance", 1))),    // a drake's fang: fire in a heavy edge
            Map.entry("wisp_staff", List.of(e("magic_weapon", 1), e("magicule_absorption", 1), e("swift", 1))),          // a casting focus that drinks stray mana
            Map.entry("stormcaller_staff", List.of(e("elemental_boost", 2), e("magic_weapon", 1), e("barrier_piercing", 1), e("swift", 1))),   // Storm Magic (Fairy Tail): storm and lightning boosted, a casting staff, bolts that go through wards, a gale-quick rod
            Map.entry("magnas_soul_bat", List.of(e("crushing", 2), e("elemental_boost", 2), e("magic_weapon", 1), e("sturdy", 1))),   // Magna Swing: a club that breaks what it strikes, flame boosted, a casting focus that sends his spells, a hard soul-bound wood
            Map.entry("golem_maul", List.of(e("crushing", 2), e("sturdy", 2), e("magic_interference", 1))),              // a golem's fist on a haft: heavy, hard, jams spells
            // the Wind Spirit blades (spiritblades.SpiritBladesBoot; creative-display items): the sword of Zephyr cuts clean through wards and is holy; the bow of Boreas jams magic
            Map.entry("spirit_of_zephyr", List.of(e("severance", 1), e("barrier_piercing", 1), e("holy_weapon", 1))),    // Spirit of Zephyr: a clean cut that parts wards, light of the wind spirit
            Map.entry("spirit_of_boreas", List.of(e("severance", 1), e("barrier_piercing", 2), e("magic_interference", 1))),    // Spirit of Boreas: a halberd of condensed wind that breaks through wards
            Map.entry("spirit_of_euros", List.of(e("magic_interference", 1))),                                         // Spirit of Euros: its arrow of light jams the magic it strikes
            // the Valkyrie Drill Lance (valkyrielance.ValkyrieLanceBoot; a creative-display item): the spiral lance of water of the Valkyrie Dress bores through wards, boosts water, breaks what it drills, a spell-made weapon
            Map.entry("valkyrie_drill_lance", List.of(e("barrier_piercing", 3), e("elemental_boost", 2), e("crushing", 1), e("magic_weapon", 1))),
            // the Black Sword Greed (greed.GreedBoot; eight forms, one item id each): a hungry blade that devours: severance and a breaker of wards in every form, each form adds what it does
            Map.entry("black_sword_greed", List.of(e("severance", 2), e("barrier_piercing", 2), e("sturdy", 2), e("anime_multiverse:hunger_of_the_blade", 1))),                     // the broadsword: cuts clean, parts wards, never breaks
            Map.entry("black_sword_greed_bow", List.of(e("barrier_piercing", 2), e("magic_weapon", 1), e("swift", 1), e("anime_multiverse:hunger_of_the_blade", 1))),                // the bow: its magicule arrow parts wards
            Map.entry("black_sword_greed_scythe", List.of(e("severance", 3), e("magic_interference", 1), e("sturdy", 1), e("anime_multiverse:hunger_of_the_blade", 1))),            // the scythe: Soul Sever, severs and jams
            Map.entry("black_sword_greed_shield", List.of(e("sturdy", 3), e("magic_interference", 1), e("anime_multiverse:hunger_of_the_blade", 1))),                                // the shield: hard, drinks magic
            Map.entry("black_sword_greed_staff", List.of(e("elemental_boost", 2), e("magic_weapon", 2), e("magic_interference", 1), e("anime_multiverse:hunger_of_the_blade", 1))),  // the staff: Black Flames, a casting focus
            Map.entry("black_sword_greed_gauntlets", List.of(e("crushing", 2), e("barrier_piercing", 1), e("sturdy", 2), e("anime_multiverse:hunger_of_the_blade", 1))),             // the gauntlets: break what they grip
            Map.entry("black_sword_greed_spear", List.of(e("barrier_piercing", 3), e("severance", 1), e("crushing", 1), e("anime_multiverse:hunger_of_the_blade", 1))),              // the spear: breaks guards and barriers
            Map.entry("black_sword_greed_dual_blades", List.of(e("severance", 3), e("barrier_piercing", 3), e("swift", 2), e("sturdy", 2), e("anime_multiverse:hunger_of_the_blade", 1))),   // Level Zero: the most refined edge
            // the other Weapons of Mortal Sin and the holy sword Seifort (sinweapons.SinWeaponBoot; creative-display items)
            Map.entry("black_axe_of_sloth", List.of(e("crushing", 3), e("enervation", 2), e("sturdy", 2), e("anime_multiverse:weight_of_sloth", 1))),                            // Sloth: a dead weight that saps and breaks
            Map.entry("black_gunblade_of_envy", List.of(e("barrier_piercing", 2), e("energy_steal", 2), e("magic_interference", 1), e("anime_multiverse:hollow_of_envy", 1))),  // Envy: a shot that parts wards, covets what its prey has
            Map.entry("black_spear_of_vanity", List.of(e("barrier_piercing", 3), e("severance", 1), e("magic_weapon", 1), e("anime_multiverse:cracked_mirror", 1))),            // Vanity: a mirrored thrust through guards
            Map.entry("black_chakrams", List.of(e("severance", 2), e("swift", 2), e("sturdy", 1))),                                    // the rings: fast, clean, one in each hand
            Map.entry("seifort_holy_sword", List.of(e("holy_weapon", 3), e("severance", 2), e("barrier_piercing", 1), e("anime_multiverse:penance_of_seifort", 1))),
            // the Lords of the Mortal Sins (lords.LordBoot): the eight new forms, each with the custom engraving of its weapon's drawback (data/anime_multiverse/enchantment)
            Map.entry("black_axe_of_sloth_titan", List.of(e("crushing", 4), e("sturdy", 3), e("enervation", 1), e("anime_multiverse:weight_of_sloth", 1))),                    // the Titan's Cleaver: a falling mountain
            Map.entry("black_axe_of_sloth_chains", List.of(e("enervation", 2), e("crushing", 2), e("magic_interference", 1), e("anime_multiverse:weight_of_sloth", 1))),       // the Chained Anchor: chains that drag and bind
            Map.entry("black_gunblade_of_envy_rifle", List.of(e("barrier_piercing", 3), e("magic_weapon", 2), e("swift", 1), e("anime_multiverse:hollow_of_envy", 1))),       // the Coveted Rifle: a volley that parts wards
            Map.entry("black_gunblade_of_envy_coil", List.of(e("energy_steal", 2), e("soul_eater", 1), e("severance", 1), e("anime_multiverse:hollow_of_envy", 1))),          // the Serpent Coil: coils round what it covets and drinks it
            Map.entry("black_spear_of_vanity_mirror", List.of(e("magic_interference", 2), e("barrier_piercing", 2), e("severance", 1), e("anime_multiverse:cracked_mirror", 1))), // the Mirror Glaive: turns a gaze back on the gazer
            Map.entry("black_spear_of_vanity_peacock", List.of(e("severance", 2), e("magic_weapon", 2), e("swift", 1), e("anime_multiverse:cracked_mirror", 1))),             // the Peacock Halberd: a fan of eyes and blades
            Map.entry("seifort_holy_sword_radiant", List.of(e("holy_weapon", 3), e("elemental_boost", 2), e("severance", 1), e("anime_multiverse:penance_of_seifort", 1))),     // Seifort, Radiant: the halo of judgement
            Map.entry("seifort_holy_sword_sent", List.of(e("holy_weapon", 3), e("barrier_piercing", 2), e("swift", 1), e("anime_multiverse:penance_of_seifort", 1))));          // Seifort, Sent Forth: the sword that is thrown as light               // Seifort: light that cuts the dark and the dead

    static final String FLAG = "NUEngraved";

    /** The level this weapon's own list gives an engraving; 0 = not on the list. */
    static int levelOn(String item, String engraving) {
        for (Engraving g : ENGRAVINGS.getOrDefault(item, List.of())) if (g.id().equals(engraving)) return g.level();
        return 0;
    }

    /** Read-only view for the Engravement Codex (engraving/codex/CodexGather): item path -> its engravings as "id@level" ("anime_multiverse:anti_magic@1"). Built on first use. */
    public static Map<String, List<String>> codexTable() {
        Map<String, List<String>> t = CODEX_TABLE;
        if (t == null) {
            java.util.LinkedHashMap<String, List<String>> m = new java.util.LinkedHashMap<>();
            for (Map.Entry<String, List<Engraving>> en : ENGRAVINGS.entrySet()) {
                java.util.ArrayList<String> specs = new java.util.ArrayList<>();
                for (Engraving g : en.getValue()) specs.add(g.id() + "@" + g.level());
                m.put(en.getKey(), List.copyOf(specs));
            }
            CODEX_TABLE = t = java.util.Collections.unmodifiableMap(m);
        }
        return t;
    }

    private static volatile Map<String, List<String>> CODEX_TABLE;

    /** Engraves a stack of one of this mod's weapons if it hasn't been yet; true if it changed. */
    public static boolean engrave(ItemStack stack, HolderLookup.Provider registries) {
        if (stack.isEmpty()) return false;
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!"anime_multiverse".equals(key.getNamespace())) return false;
        List<Engraving> list = ENGRAVINGS.get(key.getPath());
        if (list == null) return false;
        CustomData cd = stack.get(DataComponents.CUSTOM_DATA);
        boolean done = cd != null && cd.contains(FLAG);                          // 1.112.0 (lag audit): the marker is only ever set to true; no copy of the whole tag every second
        boolean sword = stack.getItem() instanceof com.newuniverse.nusmp.shishou.ShishouItem;
        if (done && !EngravingLock.on() && !sword) return false;
        HolderLookup.RegistryLookup<Enchantment> lookup = registries.lookupOrThrow(Registries.ENCHANTMENT);
        boolean changed = false;
        for (Engraving g : list) {
            ResourceLocation id = g.id().contains(":") ? ResourceLocation.parse(g.id())
                    : ResourceLocation.fromNamespaceAndPath("tensura", g.id());
            Optional<? extends Holder<Enchantment>> h = lookup.get(ResourceKey.create(Registries.ENCHANTMENT, id));
            if (h.isEmpty()) continue;
            if (sword && com.newuniverse.nusmp.shishou.ShishouComponents.level(stack) < swordUnlock(g.id())) continue;      // owner: the sword's engravings open as it levels
            int level = Math.max(1, Math.min(g.level(), h.get().value().getMaxLevel()));
            if (stack.getEnchantments().getLevel(h.get()) < level) { stack.enchant(h.get(), level); changed = true; }   // engravingLock: an engraved weapon gets a stripped engraving back
        }
        if (done) return changed;
        CustomData.update(DataComponents.CUSTOM_DATA, stack, (CompoundTag t) -> t.putBoolean(FLAG, true));
        return true;
    }

    /** The sword level an engraving of Shishou opens at; severance is his from the start. */
    static int swordUnlock(String id) {
        return switch (id) { case "magic_interference" -> 10; case "barrier_piercing" -> 20; case "magicule_absorption" -> 30; case "energy_steal" -> 40; default -> 1; };
    }

    /** Server player tick: once a second, engrave any of this mod's weapons in the inventory that aren't yet. */
    private static final com.newuniverse.nusmp.perf.PerfProbe.Section PROBE_S_ENGRAVINGS_WEAPON = com.newuniverse.nusmp.perf.PerfProbe.section("s.engravings.weapon");   // 1.99.0: performance probe (off by default: one flag read)

    public static void onPlayerTick(PlayerTickEvent.Post e) {
        long t0 = com.newuniverse.nusmp.perf.PerfProbe.begin();
        try {
            onPlayerTick0(e);
        } finally {
            com.newuniverse.nusmp.perf.PerfProbe.end(PROBE_S_ENGRAVINGS_WEAPON, t0);
        }
    }

    private static void onPlayerTick0(PlayerTickEvent.Post e) {
        Player p = e.getEntity();
        if (!(p instanceof ServerPlayer sp) || sp.tickCount % 20 != 7) return;
        var inv = sp.getInventory();
        boolean home = EngravingHome.on() && !sp.isCreative(), off = false;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (home) off |= EngravingHome.sweep(inv.getItem(i));
            engrave(inv.getItem(i), sp.registryAccess());
            com.newuniverse.nusmp.franchise.FranchiseEngravings.engrave(inv.getItem(i), sp.registryAccess());      // 1.111.0: the franchise engravings (own marker "NUFranchise")
        }
        if (off) sp.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.anime_multiverse.engraving_home"), true);
    }
}
