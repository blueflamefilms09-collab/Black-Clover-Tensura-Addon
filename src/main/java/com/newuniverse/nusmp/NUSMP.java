package com.newuniverse.nusmp;

import com.newuniverse.nusmp.blackclover.BlackCloverRegistry;
import com.newuniverse.nusmp.blackclover.GrimoireAcceptance;
import com.newuniverse.nusmp.blackclover.GrimoireCommand;
import com.newuniverse.nusmp.skill.LiarisFreeseSkill;
import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.skill.SkillEvolution;
import com.newuniverse.nusmp.vfx.VfxCommand;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

@Mod(NUSMP.MODID)
public class NUSMP {
    public static final String MODID = "anime_multiverse";

    /** ManasCore cooldowns tick down once per SECOND (every 20 ticks). Convert our tick numbers. */
    public static int ticksToSeconds(int ticks) { return ticks <= 0 ? 0 : Math.max(1, (ticks + 19) / 20); }


    public NUSMP(IEventBus modEventBus, ModContainer modContainer) {
        for (String left : com.newuniverse.nusmp.migrate.OldNames.run(net.neoforged.fml.loading.FMLPaths.GAMEDIR.get(), net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get()))
            org.slf4j.LoggerFactory.getLogger(MODID).warn("[anime_multiverse] An old settings file could not be moved to its new name: {}", left);   // before the settings are registered
        NUSkills.SKILLS.register(modEventBus);
        modEventBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(NUGameRules::init));   // 0.48: config switches as gamerules
        BlackCloverRegistry.ITEMS.register(modEventBus);
        com.newuniverse.nusmp.grimoire.GrimoireComponents.COMPONENTS.register(modEventBus);
        com.newuniverse.nusmp.blackclover.GrimoireSlot.ATTACHMENTS.register(modEventBus);
        com.newuniverse.nusmp.blackclover.GrimoireSlot.MENUS.register(modEventBus);
        modEventBus.addListener(com.newuniverse.nusmp.blackclover.GrimoireSlot::registerPayloads);
        com.newuniverse.nusmp.block.NUBlocks.init();
        com.newuniverse.nusmp.block.NUBlocks.BLOCKS.register(modEventBus);
        com.newuniverse.nusmp.dungeon.DungeonFood.init();                                                  // 1.19.0: its food
        com.newuniverse.nusmp.dungeon.DungeonEntities.ENTITIES.register(modEventBus);
        modEventBus.addListener(com.newuniverse.nusmp.dungeon.DungeonEntities::attributes);
        com.newuniverse.nusmp.dungeon.DungeonEffects.EFFECTS.register(modEventBus);
        com.newuniverse.nusmp.entity.zogratis.ZogratisEntities.init();                                    // 1.20.0: the Zogratis bosses
        com.newuniverse.nusmp.entity.zogratis.ZogratisEffects.init();
        com.newuniverse.nusmp.entity.zogratis.ZogratisEntities.ENTITIES.register(modEventBus);
        modEventBus.addListener(com.newuniverse.nusmp.entity.zogratis.ZogratisEntities::attributes);
        com.newuniverse.nusmp.entity.zogratis.ZogratisEffects.EFFECTS.register(modEventBus);
        com.newuniverse.nusmp.entity.veldanava.skills.JudgmentSelfTests.register();                          // self-tests sandalphon.rules / skill / conditions
        com.newuniverse.nusmp.entity.veldanava.skills.IsrafilSelfTests.register();                           // self-tests israfil.rules / skill / conditions
        com.newuniverse.nusmp.entity.veldanava.skills.JibrilSelfTests.register();                            // 3.15.0: self-tests jibril.rules / skill / conditions
        com.newuniverse.nusmp.entity.veldanava.skills.SolomonSelfTests.register();                            // 3.18.0: self-tests solomon.rules / skill / conditions
        com.newuniverse.nusmp.entity.veldanava.skills.HerculesSelfTests.register();                            // 3.19.0: self-tests hercules.rules / skill / conditions
        com.newuniverse.nusmp.entity.veldanava.skills.JudgmentEffects.init();                                 // 3.13.0: Sandalphon's six conditions (Temporal Stutter, Temporal Debt, Event Silence, Future Rejection, Movement Interference, Action Lock)
        com.newuniverse.nusmp.entity.veldanava.skills.JudgmentEffects.EFFECTS.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.entity.veldanava.skills.JudgmentConfig.SPEC, "anime_multiverse/veldanava-skills-server.toml");   // the Veldanava ultimate skills: enabled, rewardScreen, costScale, caps
        com.newuniverse.nusmp.skill.admin.SkillAdmin.register(modEventBus, NeoForge.EVENT_BUS);                 // 6.28.0: /skilltest + game rule animeMultiverseAdminSkillTest (admin tools for every skill, past, present and future)
        com.newuniverse.nusmp.skill.SkillAcquire.register(NeoForge.EVENT_BUS);                                  // 6.58.0: skill.acquired quest event + server-wide announcement of OP skills
        com.newuniverse.nusmp.admin.GameRuleList.register(NeoForge.EVENT_BUS);                                  // 6.36.0 (rule 23): /multiverse rules lists every nusmp game rule
        com.newuniverse.nusmp.devil.dual.LawGuard.register(NeoForge.EVENT_BUS);                                  // 6.93.0: Tensura Law Manipulation cannot strip this mod's effects
        com.newuniverse.nusmp.skill.admin.SkillAdminSelfTests.register();
        com.newuniverse.nusmp.spirithold.SpiritScrolls.init(modEventBus, modContainer);                       // spirit pages and summons need the spirit; the four Spirit Scrolls (self-tests spirithold.*)
        com.newuniverse.nusmp.item.WeaponClicks.init(modContainer);                                            // right click and sneak + right click of the magic weapons always reach them (self-test weaponclick.rules)
        com.newuniverse.nusmp.book.BladeNeeds.init(modContainer);                                              // pages that wait for a sword (self-tests blades.*)
        com.newuniverse.nusmp.book.AstaUnion.init(modContainer);                                               // Black Asta, half and full, and Nacht's quest (self-tests astaunion.*)
        com.newuniverse.nusmp.book.SpellFixes.init(modContainer);                                              // repaired spells: magic.spellFixes (self-tests spellfix.*)
        com.newuniverse.nusmp.book.AshTraps.init(modContainer);                                                // ash traps wait by themselves for five minutes (self-test ashtrap.waiting)
        com.newuniverse.nusmp.flight.Flight.init(modEventBus, modContainer);                                  // spirit wings and the Flying Broom (self-tests windflight.*, broom.*)
        com.newuniverse.nusmp.book.TimeGifts.init(modContainer);                                              // Time Magic: gifts that stay, the ward of Chrono Anastasis, stolen seconds (self-tests timemagic.*)
        com.newuniverse.nusmp.book.ArmourTimes.init(modContainer);                                             // spell armours last 3 minutes, 15 with a mastered grimoire (self-test armourtime.forms)
        com.newuniverse.nusmp.book.guard.AutoGuards.init(modContainer);                                      // mastered guard spells go up by themselves (self-test autoguard.list)
        com.newuniverse.nusmp.grimoireone.OneGrimoire.init(modEventBus, modContainer);                          // the one Grimoire skill (server setting grimoire.oneSkill, self-test grimoire.one)
        com.newuniverse.nusmp.multiverse.sections.SectionService.register(NeoForge.EVENT_BUS);                  // 6.30.0: the anime sections of the Sanctuary (Black Clover first)
        com.newuniverse.nusmp.multiverse.sections.SectionSelfTests.register();
        com.newuniverse.nusmp.entity.veldanava.skills.JudgmentEvents.register(NeoForge.EVENT_BUS);           // Sandalphon's passives, the conditions, the sigil's execution
        com.newuniverse.nusmp.entity.veldanava.skills.IsrafilEvents.register(NeoForge.EVENT_BUS);             // 3.14.0: Israfil's passives (fall, blink, store, mind), Rift Walk housekeeping
        com.newuniverse.nusmp.entity.veldanava.skills.JibrilEvents.register(NeoForge.EVENT_BUS);              // 3.15.0: Jibril's passives (rigor, wings, parry, the Kingdom's floor), the hotbar lock
        com.newuniverse.nusmp.entity.veldanava.skills.SolomonEvents.register(NeoForge.EVENT_BUS);             // 3.18.0: Solomon's passives (mana skin, hazards, elemental absorption, magic bypass, foresight)
        com.newuniverse.nusmp.skill.DbPassives.register(NeoForge.EVENT_BUS);                                   // 3.56.0: the Dragon Ball passives (damage events)
        com.newuniverse.nusmp.skill.KamuiSkill.register(NeoForge.EVENT_BUS);                                  // 5.67.0
        com.newuniverse.nusmp.skill.Amaterasu.register(NeoForge.EVENT_BUS);                                    // 6.3.0
        com.newuniverse.nusmp.skill.MangekyoSkill.register(NeoForge.EVENT_BUS);                               // 5.63.0
        modEventBus.addListener(com.newuniverse.nusmp.skill.SummonerNet::registerPayloads);                          // 6.71.0: the Summoner card menu
        modEventBus.addListener(com.newuniverse.nusmp.skill.GrimoireServer::register);                                 // 6.76.0: the Summoner's open grimoire
        com.newuniverse.nusmp.skill.summon.hell.HellBoot.init(modEventBus);                                          // 6.76.0: Hell Mode, follower magic, the grimoire in the hand
        com.newuniverse.nusmp.modeladder.ModeLadder.init(modContainer);                                       // 7.10.0: the mode ladder Normal -> Hell (docs/mode_ladder.md)
        modEventBus.addListener(com.newuniverse.nusmp.skill.FeelNet::registerPayloads);                           // 5.72.0: impact shake
        modEventBus.addListener(com.newuniverse.nusmp.realm.RealmTearNet::registerPayloads);                         // 5.76.0: realm tears drawn as rifts
        modEventBus.addListener(com.newuniverse.nusmp.skill.SharinganNet::registerPayloads);                      // 5.69.0: the eye state for viewers
        com.newuniverse.nusmp.skill.SharinganSkill.register(NeoForge.EVENT_BUS);                               // 5.62.0: Take Their Eyes
        com.newuniverse.nusmp.skill.BeastPassives.register(NeoForge.EVENT_BUS);                                // 3.58.0: the Beast Will skill passives (illusion dodge)
        com.newuniverse.nusmp.entity.veldanava.skills.HerculesEvents.register(NeoForge.EVENT_BUS);            // 3.19.0: Hercules' passives (adamantine body, strength, momentum, vigor)
        com.newuniverse.nusmp.entity.veldanava.pocket.PocketLabyrinth.register(NeoForge.EVENT_BUS);             // 3.14.0: Dimensional Labyrinth's pocket maze (anime_multiverse:trial)
        com.newuniverse.nusmp.entity.zogratis.LuciusGodEffects.init();
        com.newuniverse.nusmp.entity.zogratis.LuciusGodEffects.EFFECTS.register(modEventBus);
        com.newuniverse.nusmp.entity.zogratis.LuciusEffects.init();
        com.newuniverse.nusmp.entity.zogratis.LuciusEffects.EFFECTS.register(modEventBus);
        com.newuniverse.nusmp.entity.zogratis.VanicaCurse.EFFECTS.register(modEventBus);
        com.newuniverse.nusmp.relics.order.OrderEntities.init();                                                                  // 1.24.0: Relics of Many Worlds, the God of Order, the Djinn
        com.newuniverse.nusmp.relics.order.OrderEntities.ENTITIES.register(modEventBus);
        modEventBus.addListener(com.newuniverse.nusmp.relics.order.OrderEntities::attributes);
        com.newuniverse.nusmp.relics.djinn.DjinnItems.init();
        com.newuniverse.nusmp.relics.djinn.DjinnComponents.COMPONENTS.register(modEventBus);
        com.newuniverse.nusmp.relics.djinn.DjinnAttachments.ATTACHMENTS.register(modEventBus);
        modEventBus.addListener(com.newuniverse.nusmp.relics.djinn.DjinnNet::registerPayloads);
        com.newuniverse.nusmp.core.discovery.Discovery.init(modEventBus, modContainer);                                    // 1.27.0: what a player has not found stays hidden
        com.newuniverse.nusmp.relics.tier.TierSystem.registerContent(modEventBus);                                         // 1.30.0: tier component, catalysts (before NUItems.ITEMS.register)
        com.newuniverse.nusmp.relics.socket.SocketItems.init();                                                            // 1.30.0: Spirit and Devil Cores
        com.newuniverse.nusmp.relics.socket.SocketComponents.COMPONENTS.register(modEventBus);
        modEventBus.addListener(com.newuniverse.nusmp.compat.CompatPacks::onPacks);                       // 1.33.0: the Tensura No Index bridge pack, only when that mod is loaded
        com.newuniverse.nusmp.quests.QuestsSetup.init(modEventBus, modContainer);                                       // 1.49.0: advancements trigger, quest pack installer
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.avatar.AvatarAiConfig.SPEC, "anime_multiverse/avatar-ai-server.toml");
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.avatar.net.AvatarNetConfig.SPEC, "anime_multiverse/avatar-net-server.toml");
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.doublesui.DoublesUiConfig.SPEC, "anime_multiverse/doubles-ui-server.toml");   // Real Double stack: doublesUi.* (docs/doubles_ui.md)
        modEventBus.addListener(com.newuniverse.nusmp.doublesui.DoublesUiNet::registerPayloads);                                      // Real Double stack: roster + select packets
        com.newuniverse.nusmp.doublesui.DoublesRoster.registerEvents(NeoForge.EVENT_BUS);                                            // Real Double stack: roster sync, forgets on logout / death / dimension change
        com.newuniverse.nusmp.doublesui.DoublesUiSelfTests.register();                                                                // self-tests doublesui.* (docs/doubles_ui.md)
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.avatar.AvatarSoulForgeConfig.SPEC, "anime_multiverse/avatar-soulforge-server.toml");   // 1.58.0: the Soul Forge ritual, aptitudes, chosen skills
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.relics.MobRelicsConfig.SPEC, "anime_multiverse/mobrelics-server.toml");   // 1.50.0: named mobs carry relics
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.relics.RelicPowerConfig.SPEC, "anime_multiverse/relicpower-server.toml");   // 1.104.0: relics.attuneLock, relics.unattunedPower
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.balance.DamageScaleConfig.SPEC, "anime_multiverse/damage-server.toml");   // damage scale-down: damage.* (docs/damage_scale_down.md)
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.relics.djinn.DjinnBindConfig.SPEC, "anime_multiverse/djinn-bind-server.toml");   // 1.101.0: bind a Djinn by command / key / inventory click (default on)
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.relics.djinn.HouseholdConfig.SPEC, "anime_multiverse/household-server.toml");   // 5.36.0: household Half Equip, link, steadying
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.relics.djinn.BelialConfig.SPEC, "anime_multiverse/belial-server.toml");   // Belial rework: belial.belialCanon (default on), belial.exile
        com.newuniverse.nusmp.avatar.AvatarSystem.init(modEventBus, modContainer);                                       // 1.51.0: Avatar creation system, Genesis Core (before NUItems.ITEMS.register; registers its own config)
        com.newuniverse.nusmp.arena.ArenaSystem.init(modEventBus);                                                         // 1.46.0: Lucius's arena, the Hourglass (before NUItems.ITEMS.register)
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.arena.ArenaConfig.SPEC, "anime_multiverse/lucius-arena-server.toml");
        com.newuniverse.nusmp.compat.CompatItems.init();                                                                   // 1.34.0: the Compatibility Codex item (before NUItems.ITEMS.register)
        com.newuniverse.nusmp.engraving.codex.EngravingCodexItems.init();                                                  // 1.99.0: the Engravement Codex item (before NUItems.ITEMS.register)
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.item.ArmorEngravings::onPlayerTick);   // 1.34.0: armour engravings
        com.newuniverse.nusmp.charter.CharterItems.init();                                                                 // 1.25.0: Charter Grimoires (before NUItems.ITEMS.register)
        com.newuniverse.nusmp.arc.ArcSystem.init(modEventBus, modContainer);                                              // 1.58.0: the characters of the arcs: roster, NPC entity, story, arc Charter Grimoires, spawn egg (before NUItems.ITEMS.register; registers its own config)
        com.newuniverse.nusmp.arc.spade.SpadeEffects.init();                                                              // 1.61.0: the three effects of the Spade Kingdom Raid bosses (Flattened Air, Kneeling, Specimen)
        com.newuniverse.nusmp.arc.spade.SpadeEffects.EFFECTS.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.arc.spade.SpadeConfig.SPEC, "anime_multiverse/spade-server.toml");
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.arc.midnight.MidnightConfig.SPEC, "anime_multiverse/midnight-server.toml");   // 1.61.0: the Eye of the Midnight Sun bosses
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.arc.sds.SdsaConfig.SPEC, "anime_multiverse/arc-sdsa-server.toml");   // 1.61.0: the Seven Deadly Sins, part 1 (Meliodas, Escanor, Ban)
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.scalecast.ScaleCastConfig.SPEC, "anime_multiverse/scale-casting-server.toml");   // Scale casting: magic.scaleCasting (the floating balance scale and the suppression aura; false = the old execution)
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.arc.danmachi.DanMachiConfig.SPEC, "anime_multiverse/danmachi-server.toml");   // 1.61.0: DanMachi: the Dungeon Level of the monsters
        com.newuniverse.nusmp.skilltree.SkillBookSystem.init(modEventBus, modContainer);                                    // 1.96.0: the Skill Books: one unique skill per book (the Skill Tree, SP and the Fairy Tail magics were removed), the loot, the Black Market (registers its own attachment, items, skills and configs)
        com.newuniverse.nusmp.fairytail.storm.StormBoot.init(modEventBus, modContainer);                                  // Storm Magic (Fairy Tail): the Stormcaller Staff, the storm cells, anime_multiverse/storm-server.toml (staffOnly), self-test magic.storm_staff
        com.newuniverse.nusmp.staffs.StaffBoot.init(modEventBus, modContainer);                                           // the staff moves: anime_multiverse/staffs-server.toml, /multiverse staffs, self-test staffs.moves
        com.newuniverse.nusmp.undine.UndineBoot.init(modEventBus, modContainer);                                           // Undine: anime_multiverse/undine-server.toml (magic.undine), the sound events, the key packet, the events, self-test magic.undine
        com.newuniverse.nusmp.shishou.ShishouBoot.init(modEventBus, modContainer);      // Shishou, the talking sword (Akashic Relic): item, entity, components, Black Flame, anime_multiverse/shishou-server.toml (relic.shishouEnabled), the packets, the events, self-tests relic.shishou*
        com.newuniverse.nusmp.labyrinth.mega.cores.BossCoreBoot.init(modEventBus, modContainer);      // the Boss Cores: seven cores dropped by the deep Decennial bosses and four armour families (anime_multiverse/boss-cores-server.toml, self-tests cores.*; docs/boss_cores.md)
        com.newuniverse.nusmp.greed.GreedBoot.init(modEventBus, modContainer);      // 3.85.0: the Black Sword Greed (Berserk of Gluttony): eight forms, the Ultimate skill Lord of Gluttonous Greed, anime_multiverse/greed-server.toml, the packets, the events, self-tests greed.*
        com.newuniverse.nusmp.stones.StoneBoot.init(modContainer);                  // Infinity Stone slot: the six Wave 30 stones worn in the infinity_stone slot (1B base EP), anime_multiverse/stones-server.toml, self-tests stones.*
        com.newuniverse.nusmp.unique.UniqueBoot.init(modContainer);                  // Unique Guardian: a destroyed 1-of-1 goes back into its loot pool, anime_multiverse/unique-server.toml, self-tests unique.*
        com.newuniverse.nusmp.attune.AttuneBoot.init(modEventBus, modContainer);    // meditation attunement: Beast Wills, Djinns, Devils and Spirits held together, clashing elements reject, anime_multiverse/attune-server.toml, /meditate, self-tests attune.*
        com.newuniverse.nusmp.item.SheathSync.init(modEventBus);                     // which katana each player wears on the hip
        com.newuniverse.nusmp.spiritblades.SpiritBladesBoot.init(modEventBus);      // the Wind Spirit blades (creative display): Spirit of Zephyr sword and Spirit of Boreas bow, self-test magic.spirit_blades
        com.newuniverse.nusmp.sinweapons.SinWeaponBoot.init(modEventBus, modContainer);    // the five other Berserk of Gluttony weapons (Sloth axe, Envy gunblade, Vanity spear, chakrams, Seifort): self-test berserk.weapons
        com.newuniverse.nusmp.weaponpage.WeaponPageBoot.init(modEventBus);         // the Weapon page of the Codex: the two packets, the bookkeeping cleanup, self-tests weaponpage.* (client setting weaponpage.show)
        com.newuniverse.nusmp.lords.LordBoot.init(modEventBus, modContainer);       // the Lords of the Mortal Sins: forms, 1-of-1, the Burden, the mastery, anime_multiverse/lords-server.toml, self-tests lords.*
        com.newuniverse.nusmp.valkyrielance.ValkyrieLanceBoot.init(modEventBus);    // the Valkyrie Drill Lance (creative display, spear class) and the Valkyrie armour v2 (player-fitted layer, three looks): self-test magic.valkyrie_armor
        com.newuniverse.nusmp.dragonballs.DbBoot.init(modEventBus, modContainer);   // the Dragon Balls: two sets of seven (Earth, Super), scatter, Dragon Radar, the spoken ritual, Shenron, the wishes, anime_multiverse/dragonballs-server.toml, self-tests dragonballs.* (docs/dragon_balls.md)
        com.newuniverse.nusmp.gnome.GnomeBoot.init(modEventBus, modContainer);      // the Gnome (Earth Spirit): its sound events, anime_multiverse/gnome-server.toml (magic.gnome), the key packet, the events, self-test magic.gnome

        com.newuniverse.nusmp.firecast.FireCastBoot.init(modEventBus, modContainer);                                      // fire casting: Magna's Soul Bat, anime_multiverse/firecast-server.toml (magic.fireCasting), the key packet, the events, self-test magic.fire_casting
        com.newuniverse.nusmp.skill.avatarpath.AvatarPathBoot.init(modContainer);                                        // Creator of Avatars: anime_multiverse/avatars-server.toml (avatarsPath)
        com.newuniverse.nusmp.skill.pact.PactBoot.init(modEventBus, modContainer);                                       // Silver Tongue / Mephisto: anime_multiverse/pact-server.toml (silverTongue)
        com.newuniverse.nusmp.skill.neworder.OrderBoot.init(modEventBus, modContainer);                                               // New Order / Themis: anime_multiverse/neworder-server.toml (newOrder, off by default), /neworder
        com.newuniverse.nusmp.skill.ofa.OfaBoot.init(modEventBus);
        com.newuniverse.nusmp.skill.hchh.HchhBoot.init(modEventBus);
        com.newuniverse.nusmp.companion.CompanionBoot.init(modEventBus, modContainer);                                  // companions: the talk screen, gifts / high five / stances / pouch, followers through dimensions, speech bubbles, the sample companion (Charmy), anime_multiverse/companions-server.toml (companions.enabled), the packets, the events, self-tests magic.companions.*
        com.newuniverse.nusmp.sylph.SylphBoot.init(modEventBus, modContainer);                                            // the Sylph: Yuno's wind Spirit Lord, her sounds, anime_multiverse/sylph-server.toml (magic.sylph), the key packet, the events, self-test magic.sylph
        com.newuniverse.nusmp.spiritspace.SpiritSpaceBoot.init(modEventBus, modContainer);                                // Spirit of Space: anime_multiverse/spiritspace-server.toml (magic.spiritSpace), the key packet, the sounds, the events, self-test magic.spirit_space
        com.newuniverse.nusmp.spiritlight.SpiritLightBoot.init(modEventBus, modContainer);                                  // Spirit of Light: anime_multiverse/spiritlight-server.toml (magic.spiritLight), the key packet, its own sounds, the events, self-test magic.spirit_light

        com.newuniverse.nusmp.charset.CharacterSetBoot.init(modContainer);      // character spell sets: anime_multiverse/character-spells-server.toml (magic.characterSpellSets), self-test magic.character_spells (docs/magic/character_spells.md)
        com.newuniverse.nusmp.spiritdark.SpiritDarkBoot.init(modEventBus, modContainer);                                  // Spirit of Darkness: anime_multiverse/spiritdark-server.toml (magic.spiritDark), the sounds, the key packet, the events, self-test magic.spirit_dark
        com.newuniverse.nusmp.spiritcontrol.SpiritControlBoot.init(modEventBus, modContainer);                           // 3.0.0: the spirit control plane (grimoire spirit pages, /multiverse spirit, combat mode), anime_multiverse/spirit-control-server.toml (magic.spiritControl), self-tests magic.spirit_control and magic.spirit_combat
        com.newuniverse.nusmp.skill.summon.MirenEntities.init(modEventBus);                                            // Miren, the Cardless (anime_multiverse:miren, summoner pack file 4)
        com.newuniverse.nusmp.skill.summon.SummonEntities.init(modEventBus);                                           // 4.106.0: the Summoner's Hell Mode creatures (anime_multiverse:summon_beast, docs/summoner_creatures.md)
        com.newuniverse.nusmp.devil.DevilBoot.init(modEventBus, modContainer);                                          // 3.48.0: Devil Contract system: tiers, assimilation key, Devil Union + 24 h cooldown, sacrifices, anime_multiverse/devil-server.toml, the packets, /devil, self-tests devil.*
        com.newuniverse.nusmp.manacore.ManaCoreBoot.init(modEventBus, modContainer);                                    // 3.51.0: the 24 rank Mana Cores (E to SS, standard / beast / ancient), anime_multiverse/manacore-server.toml, /manacore, self-tests manacore.*
        com.newuniverse.nusmp.beastwill.BeastWillBoot.init(modEventBus, modContainer);                                  // 3.45.0: Beast Will (TBATE-inspired): data-driven wills, cores, assimilation, Acquire / Integrate forms, anime_multiverse/beastwill-server.toml, the packets, the events, /beastwill, self-tests beastwill.*
        com.newuniverse.nusmp.bossdrops2.BossSigBoot.init(modEventBus, modContainer);                                   // worthwhile boss drops: a signature per boss, personal rolls, one-of-ones, anime_multiverse/bossdrops2-server.toml, self-tests bossdrops2.* (docs/boss_drops_worthwhile.md)
        com.newuniverse.nusmp.bossdrops.BossDropBoot.init(modEventBus, modContainer);                                   // 3.x: data-driven boss drops, 23 trophies, Trophy Plate and Lucifero armour, anime_multiverse/bossdrops-server.toml, self-tests bossdrops.* (docs/bosses/boss_drops.md)
        com.newuniverse.nusmp.gachaarmour.GachaArmourItems.init(modEventBus);                                         // ART-2 phase 5: the seven follower armour sets as wearable items
        com.newuniverse.nusmp.classarmour.ClassArmourBoot.init(modEventBus, modContainer);                              // the twelve class armours with set bonuses, anime_multiverse/class-armour-server.toml
        com.newuniverse.nusmp.npcquest.NpcContractService.init(modEventBus);                                              // 7.91.0: shift + right-click a story character for their contract
        com.newuniverse.nusmp.wings.WingFlight.init(modEventBus, modContainer);                                          // 7.90.0: armour with wings flies (slowly, better at an anvil), anime_multiverse/wing-flight-server.toml
        com.newuniverse.nusmp.cloak.CloakBoot.init(modEventBus, modContainer);                                           // 7.87.0: the Cloak Table and the players' own cloaks, anime_multiverse/cloak-server.toml
        com.newuniverse.nusmp.saiyan.SaiyanBoot.init(modEventBus, modContainer);                                        // 3.63.0: Saiyan race (Stage 1): Ki = magicule, stamina, Battle Power, Ki Blast / Barrage, anime_multiverse/saiyan-server.toml, the packets, the events, /saiyan, self-tests saiyan.*
        com.newuniverse.nusmp.blackcat.BlackCat.init(modEventBus, modContainer);                                                  // Black Cat beastkin race line (docs/owner/fran_race): config anime_multiverse/black_cat_race, /blackcat, self-tests blackcat.*
        com.newuniverse.nusmp.adaptability.AdaptabilityBoot.init(modEventBus, modContainer);                           // 3.70.0: Adaptability (Unique toggle skill): anime_multiverse/adaptability-server.toml, the damage and resistance-learning hooks, self-test adaptability.rules
        com.newuniverse.nusmp.power.PowerBoot.init(modEventBus, modContainer);                                         // 3.74.0: Djinns, Beast Wills and Vassal Weapons x25 (anime_multiverse/power-server.toml), on the damage event only
        com.newuniverse.nusmp.mobfix.SpellcasterGuard.register(net.neoforged.neoforge.common.NeoForge.EVENT_BUS);        // 3.65.1: an Illusioner / Evoker spell goal that loses its target while casting stops instead of crashing the server, self-test mobfix.spellcaster

        com.newuniverse.nusmp.core.magic.profile.RetiredAttachments.ATTACHMENTS.register(modEventBus);                      // the saved attachments of the removed Celestial Spirit Magic and Requip stay registered (save compatibility)
        com.newuniverse.nusmp.heroweapon.HeroWeaponSystem.init(modEventBus, modContainer);                                  // 1.62.0: the weapons of The Rising of the Shield Hero: Holy, Seven Star and Vassal Weapons (registers its own items, components, attachment and configs)
        com.newuniverse.nusmp.arc.world.ArcWorldSystem.init(modEventBus, modContainer);                                    // 1.61.0: where the characters appear: floor bosses, story arenas, the Hub (registers its own config anime_multiverse/arc-world-server.toml; before NUItems.ITEMS.register)
        com.newuniverse.nusmp.realm.RealmSystem.init(modEventBus, modContainer);                                           // 5.33.0: the Witches' Forest and the Hidden Sea Temple, their gates and tears (own config anime_multiverse/realms-server.toml; before NUItems.ITEMS.register)
        com.newuniverse.nusmp.elite.EliteSystem.init(modEventBus, modContainer);                                           // 1.83.0: the EliteTensuraAddon systems and the Hub economy (docs/elite/plan.md)
        com.newuniverse.nusmp.item.ShieldBoot.init();                                                                      // 1.110.0: shields are used like vanilla's: axes disable any shield, visual.shields self-tests
        modEventBus.addListener(com.newuniverse.nusmp.charter.CharterNet::registerPayloads);
        modEventBus.addListener(com.newuniverse.nusmp.boss.bar.BossBarNet::registerPayloads);
        modEventBus.addListener(com.newuniverse.nusmp.relics.wave.WaveBossNet::register);
        modEventBus.addListener(com.newuniverse.nusmp.relics.RelicHolderSync::registerPayload);
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.charter.CharterConfig.SPEC, "anime_multiverse/charter-server.toml");
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.boss.budget.BossBudgetConfig.SPEC, "anime_multiverse/boss-budget-server.toml");      // 1.30.0: boss damage per second cap
        com.newuniverse.nusmp.relics.RelicSystem.registerContent(modEventBus);                                                     // runs RelicCatalog.init: every relic into NUItems.ITEMS
        com.newuniverse.nusmp.item.ElsdociaEvents.registerContent(modEventBus);                                                   // 1.97.0: Elsdocia's lineage component
        com.newuniverse.nusmp.dungeon.sentient.SentientItems.init();                                                     // 1.22.0: the twelve synthesis materials
        com.newuniverse.nusmp.dungeon.floor.goliath.GoliathEntities.init();                                                                  // 1.23.0: the floor arenas and their bosses
        com.newuniverse.nusmp.dungeon.floor.goliath.GoliathEntities.ENTITIES.register(modEventBus);
        modEventBus.addListener(com.newuniverse.nusmp.dungeon.floor.goliath.GoliathEntities::attributes);
        com.newuniverse.nusmp.dungeon.floor.charybdis.CharybdisEntities.init();
        com.newuniverse.nusmp.dungeon.floor.charybdis.CharybdisEntities.ENTITIES.register(modEventBus);
        modEventBus.addListener(com.newuniverse.nusmp.dungeon.floor.charybdis.CharybdisEntities::attributes);
        com.newuniverse.nusmp.entity.avatar.AvatarEntities.init();                                                       // 1.22.0: the Devil Avatar
        com.newuniverse.nusmp.entity.avatar.AvatarEntities.ENTITIES.register(modEventBus);
        modEventBus.addListener(com.newuniverse.nusmp.entity.avatar.AvatarEntities::attributes);
        com.newuniverse.nusmp.dungeon.nexus.relic.RelicItems.init();                                                     // the Treasury's five Relics
        com.newuniverse.nusmp.dungeon.nexus.relic.RelicComponents.COMPONENTS.register(modEventBus);
        com.newuniverse.nusmp.world.NUWorldgen.FEATURES.register(modEventBus);
        com.newuniverse.nusmp.world.NUWorldgen.STRUCTURE_TYPES.register(modEventBus);                                      // 7.26.0: the great Grimoire Tower
        com.newuniverse.nusmp.world.NUWorldgen.STRUCTURE_PIECES.register(modEventBus);
        com.newuniverse.nusmp.particle.rukh.RukhParticles.init(modEventBus);                                               // 1.36.0: Dark and Light Rukh particle types
        com.newuniverse.nusmp.franchise.FranchiseBoot.init(modEventBus, modContainer);                                     // 1.111.0: the franchise engravings (anime_multiverse/franchise-server.toml, handlers, self-test item.franchise_engravings)
        com.newuniverse.nusmp.particle.fx.FxBoot.init(modEventBus, modContainer);                                         // 1.103.0: the custom particle library (70 types), anime_multiverse/particles-server.toml, /multiverse particles, self-test particles.custom
        com.newuniverse.nusmp.relics.forge.ForgeRegistry.init(modEventBus);                                                // 1.40.0: the Relic Forge (block item on NUItems.ITEMS: before its register)
        com.newuniverse.nusmp.labyrinth.LabyrinthSystem.init(modEventBus);                                                  // 1.35.0: the Labyrinth (blocks, gate, trials, seals, vault, processors; block items go on NUItems.ITEMS so this runs before its register)
        com.newuniverse.nusmp.item.NUItems.ITEMS.register(modEventBus);
        com.newuniverse.nusmp.item.NUItems.MATERIALS.register(modEventBus);
        com.newuniverse.nusmp.entity.NUEntities.ENTITIES.register(modEventBus);
        com.newuniverse.nusmp.gacha.FollowerSounds.init();
        com.newuniverse.nusmp.skill.PartySounds.init();
        com.newuniverse.nusmp.sound.NUSounds.SOUNDS.register(modEventBus);
        com.newuniverse.nusmp.audio.ModSounds.SOUNDS.register(modEventBus);                                                // 1.99.0: the bespoke mob voices, 25 families x 8 cues
        com.newuniverse.nusmp.dungeon.rework2.DungeonBossSounds.SOUNDS.register(modEventBus);                              // dungeon-boss rework 2: 16 boss cues (dboss.*)
        com.newuniverse.nusmp.audio.music.ThemedMusic.init(modEventBus);                                                   // 1.107.0: the themed dungeon music (25 sound events, the state payload)
        com.newuniverse.nusmp.audio.voice.VoiceBoot.init(modEventBus, modContainer);                                       // 1.110.0: the 120 spoken voice lines (sound events, payload, anime_multiverse/voice-server.toml)
        modEventBus.addListener(com.newuniverse.nusmp.entity.NUEntities::attributes);
        NUCreativeTab.TABS.register(modEventBus);
        modEventBus.addListener(VfxSpawn::registerPayloads);
        modEventBus.addListener(com.newuniverse.nusmp.book.GrimoireSummon::registerPayloads);
        modEventBus.addListener(com.newuniverse.nusmp.blackclover.ModeArmor::registerPayloads);
        modEventBus.addListener(com.newuniverse.nusmp.multiverse.MultiverseSync::registerPayloads);
        modEventBus.addListener(com.newuniverse.nusmp.dungeon.nexus.relic.RelicNet::registerPayloads);                  // 1.22.0: the Use Relic key
        modEventBus.addListener(com.newuniverse.nusmp.book.RougeCat::register);                             // 0.49: Rouge on her summoner's head
        modEventBus.addListener(com.newuniverse.nusmp.aura.PlayerAuraPayload::register);                     // 0.53: player render layers
        com.newuniverse.nusmp.prop.MagicProps.init();                                                      // 0.53: props of the attribute expansion
        com.newuniverse.nusmp.client.playermodel.PlayerModelSelfTests.register();                            // 1.94.0: self-test render.playermodel (data only, runs on the dedicated server)
        com.newuniverse.nusmp.tooltip.UnifiedTooltipSelfTests.register();                                    // 1.110.0: self-test ui.unified_tooltips (every anime_multiverse item resolves to a tooltip style)
        com.newuniverse.nusmp.engraving.codex.EngravingCodexSelfTests.register();                            // 1.99.0: self-test item.engraving_codex (the book of every engraving: data, entries, filter, item)
        com.newuniverse.nusmp.client.elite.hub.DungeonMapSelfTests.register();                               // 1.105.0: self-test ui.dungeon_map (the map's pan / zoom / backdrop maths, no client class)
        com.newuniverse.nusmp.balance.ScalingSelfTests.register();                                          // 3.90: self-tests scaling.* (late-game damage scaling, grimoire damage buff)
        com.newuniverse.nusmp.blackclover.GrimoireSlotSelfTests.register();                                // self-tests slot.* (the Grimoire Slot rules, round trip and inventory scan)
        com.newuniverse.nusmp.grimoire.CanonLeavesSelfTests.register(NeoForge.EVENT_BUS);                    // canon leaves: self-tests canon.* (meaning, luck, price, mastery; docs/grimoire_canon_leaves.md) and the devil price cleanup on logout
        com.newuniverse.nusmp.balance.DamageScaleSelfTests.register();                                      // damage scale-down: self-tests dmgscale.* (Djinn band, hit ceilings, rank table; docs/damage_scale_down.md)
        com.newuniverse.nusmp.balance.DamageScaleEvents.register(NeoForge.EVENT_BUS);                        // damage scale-down: the last word on one hit (10,000; 15,000 for the apex weapon; Djinn band)
        com.newuniverse.nusmp.tooltip.RankTooltip.register(NeoForge.EVENT_BUS);                              // rankings: the "Rank: X" line under the name of every item of the mod (docs/rankings.md)
        com.newuniverse.nusmp.skill.UltimateClassSelfTests.register();                                      // Ultimate classes: self-tests ultclass.* (docs/ultimate_classes.md)
        com.newuniverse.nusmp.skill.ArgonautSelfTests.register();                                           // Argonaut rework: self-tests argonaut.* (docs/argonaut_rework.md)
        com.newuniverse.nusmp.skill.WaveLashSelfTests.register();                                          // Wave Lash prototype: self-test skill.wavelash (docs/gacha/follower_skills_spec.md)
        com.newuniverse.nusmp.skill.TidecallerSelfTests.register();                                        // Wavecaller Adept set: self-test skill.tidecaller
        com.newuniverse.nusmp.skill.KitSelfTests.register();                                               // follower kits: self-test skill.kit (docs/gacha/follower_kits.md)
        com.newuniverse.nusmp.skill.ArgonautMerge.register();                                                // Argonaut rework: a Firebolt holder is moved to Argonaut at login
        com.newuniverse.nusmp.skill.SummonerSelfTests.register();                                           // Summoner rework: self-tests summoner.* (docs/summoner_rework.md)
        com.newuniverse.nusmp.core.xform.TransformGuard.register(NeoForge.EVENT_BUS);                        // forms end on death and nothing resumes (setting transformations.resetOnDeath; docs/transformation_fixes.md)
        com.newuniverse.nusmp.core.xform.XformGuardSelfTests.register();                                    // self-tests xformguard.* (docs/transformation_fixes.md)
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.NUSkill::onLogin);                       // Ultimate classes: earned mastery moves to the class's max at the same fraction
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.compat.StarterWiki::onLogin);                 // 4.78.0: a new player gets the Wiki book once (starter.starterWiki)
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.compat.StarterWiki::onClone);                 // 7.9.0: the stamp survives death
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppingEvent e) -> com.newuniverse.nusmp.labyrinth.mega.StandIn.clear());      // 4.80.1: the self-test stand-ins hold a level; forget them when the server stops
        modEventBus.addListener(com.newuniverse.nusmp.anim.SwordDrawPayload::register);
        modEventBus.addListener(com.newuniverse.nusmp.anim.CastAnimPayload::register);                      // 0.54: casting body animations                      // 0.52: the grimoire sword draw
        modEventBus.addListener(com.newuniverse.nusmp.entity.ZagredStatePayload::register);                 // 0.48: Zagred's state, word and reticle
        if (FMLEnvironment.dist == Dist.CLIENT) {
            com.newuniverse.nusmp.client.skilltree.SkillBookClient.init(modEventBus);                                       // 1.96.0: the Skill Book cover, tooltip and banner, the Black Market screen
            com.newuniverse.nusmp.client.dragonballs.DbClient.init(modEventBus, modContainer);                              // the Dragon Balls: the Shenron renderer, the dark sky of a summoning, anime_multiverse/dragonballs-client.toml
            com.newuniverse.nusmp.client.heroweapon.HeroClient.init(modEventBus);                                         // 1.62.0: hero weapon keys, HUD, forms book, curse screen
            com.newuniverse.nusmp.client.doublesui.DoublesClient.init(modEventBus, modContainer);                           // Real Double stack: keys, HUD stack, anime_multiverse/doubles-ui-client.toml (docs/doubles_ui.md)
            com.newuniverse.nusmp.client.arc.ArcClient.init(modEventBus);                                                   // 1.58.0: renderers of the arc characters, spawn egg colours
            com.newuniverse.nusmp.vfx.client.VfxClientEvents.init(modEventBus);
            com.newuniverse.nusmp.client.grimoire.GrimoireClient.init(modEventBus);
            com.newuniverse.nusmp.client.summon.grimoire.GrimoireKey.init(modEventBus);                                   // the Summoner grimoire key (B)
            com.newuniverse.nusmp.client.grimoire.SpellPickerClient.init(modEventBus);                                 // the spell book and spell wheel keys
            com.newuniverse.nusmp.client.grimoire.GrimoireShelfClient.init(modEventBus);
            com.newuniverse.nusmp.client.grimoire.GrimoireFloatClient.init();
            com.newuniverse.nusmp.client.grimoire.GrimoireDistance.init(modEventBus);
            com.newuniverse.nusmp.client.mode.ModeArmorClient.init(modEventBus);
            com.newuniverse.nusmp.client.mode.ModeArmorWindV2Config.init(modEventBus, modContainer);                           // Wind Spirit Dive overlay v2 (Yuno): anime_multiverse/modearmor-client.toml (modeArmor.windLook = V2 | CLASSIC)
            com.newuniverse.nusmp.vfx.client.WindMcConfig.init(modEventBus, modContainer);                                      // Wind pixel look (Slash, Emperor, Gale / Gust Lane, Ring): anime_multiverse/wind-mc-client.toml (vfx.element.wind = MC_C | V1)
            com.newuniverse.nusmp.vfx.client.WaterBcConfig.init(modEventBus, modContainer);                                     // Water hybrid look (Roar, Javelin, Cradle, Nest, Burst, Splash, Ring): anime_multiverse/water-bc-client.toml (vfx.element.water = BC | V1)
            com.newuniverse.nusmp.vfx.client.FireV2Config.init(modEventBus, modContainer);                                      // Fire V2 look (11 fire shapes): anime_multiverse/fire-v2-client.toml (vfx.element.fire = V2 | V1, vfx.element.fireReducedFlashes)
            com.newuniverse.nusmp.vfx.client.StarV2Config.init(modEventBus, modContainer);                                      // Star V2 look (the star nodes, lines, Conjunction, pane, lance, whip): anime_multiverse/star-v2-client.toml (vfx.element.star = V2 | V1, vfx.element.starReducedFlashes)
            com.newuniverse.nusmp.vfx.client.RobloxStyleConfig.init(modEventBus, modContainer);                                // Roblox-style effects (10 shapes): anime_multiverse/roblox-vfx-client.toml (vfx.robloxStyle = true | false = the old drawing)
            com.newuniverse.nusmp.client.DreamSkyClient.init(modEventBus);
            com.newuniverse.nusmp.client.grimoire.GrimoireSlotClient.init(modEventBus);
            com.newuniverse.nusmp.client.multiverse.MultiverseStatusClient.init(modEventBus);
            com.newuniverse.nusmp.client.multiverse.FourKingdomsSlot.init();                                   // 0.46: the slot in Tensura's magic screen
            com.newuniverse.nusmp.client.compat.CompatCodexClient.init(modEventBus);                                           // 1.34.0
            com.newuniverse.nusmp.client.engraving.EngravingCodexClient.init(modEventBus);                                     // 1.99.0: the Engravement Codex's tint handler and screen
            com.newuniverse.nusmp.client.particle.rukh.RukhClient.init(modEventBus);                                          // 1.36.0
            com.newuniverse.nusmp.client.particle.fx.FxClient.init(modEventBus, modContainer);                                 // 1.103.0: providers of the custom particles, anime_multiverse/particles-client.toml
            com.newuniverse.nusmp.client.relics.forge.ForgeClient.init(modEventBus);                                         // 1.40.0
            modEventBus.addListener(com.newuniverse.nusmp.client.thread.ThreadClient::register);                          // 1.44.0: Rouge, thread traps
            modEventBus.addListener(com.newuniverse.nusmp.client.heroweapon.bow.BowArrowClient::register);                 // the Legendary Bow's real arrow
            com.newuniverse.nusmp.client.soul.PaladinClient.register(modEventBus);
            modEventBus.addListener(com.newuniverse.nusmp.client.corpse.CorpseClient::register);
            modEventBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, com.newuniverse.nusmp.client.corpse.CorpseClient::registerLooks);     // after the dungeon player-model kit: the new looks of Jimmy, Alfredo and Carl win
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.client.mega.ThemeMistClient.SPEC, "anime_multiverse/dungeon-mist-client.toml");   // dungeonThemeMist
            com.newuniverse.nusmp.client.mega.ThemeMistClient.init(net.neoforged.neoforge.common.NeoForge.EVENT_BUS);
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.vfx.client.OrderLookConfig.SPEC, "anime_multiverse/neworder-client.toml");   // newOrder.swordSize
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.client.saiyan.SaiyanHudConfig.SPEC, "anime_multiverse/saiyan-hud-client.toml");   // saiyanHud.alwaysShow
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.client.corpse.CorpseClientConfig.SPEC, "anime_multiverse/corpse-client.toml");   // corpse.classicLooks
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.client.relics.djinn.DjinnLookConfig.SPEC, "anime_multiverse/djinn-look-client.toml");   // djinnLook.djinnLookClassic: the Djinn designs the design audit reworked (busts, tiny Vepar / Barbatos) as they were
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.tooltip.RankDisplayConfig.SPEC, "anime_multiverse/rank-display-client.toml");   // rankDisplay.rankDisplayClassic: the old text lines for ranks instead of the relic grade card
            modEventBus.addListener(com.newuniverse.nusmp.client.corpse.CorpseClient::addLayers);
            com.newuniverse.nusmp.client.aura.NoelleFormsClientConfig.init(modEventBus, modContainer);                       // 1.99.0: noelleForms.classicLook (anime_multiverse/noelle-forms-client.toml): the first Valkyrie Dress look
            com.newuniverse.nusmp.client.aura.SaiyanLookClientConfig.init(modEventBus, modContainer);                         // 3.69.0: saiyan.looks / armour / chargeUp / fullDetail (anime_multiverse/saiyan-look-client.toml)
            com.newuniverse.nusmp.client.aura.BeastWillSpiritClientConfig.init(modEventBus, modContainer);                   // 3.60.0: beastwill.classicSpirits (anime_multiverse/beastwill-spirit-client.toml): the old Beast Will animal spirits
            com.newuniverse.nusmp.client.song.SongClient.init(modEventBus);
            com.newuniverse.nusmp.client.shishou.ShishouClient.init(modEventBus);      // Shishou: the throw / cast / next-skill keys, the movable HUD, the body renderer, the concealed tooltip
            com.newuniverse.nusmp.client.summoner.SummonerClient.init();      // 6.71.0: the Summoner card menu
            com.newuniverse.nusmp.client.pact.PactClient.init();                                                  // Silver Tongue / Mephisto: the scroll and the contract book screens
            com.newuniverse.nusmp.client.summon.grimoire.GrimoireClient.init();                                 // 6.76.0: the open grimoire
            com.newuniverse.nusmp.client.soulforge.ForgeMenuScreen.register();      // the Soul Forge screen
            com.newuniverse.nusmp.client.gacha.GachaClient.init(modEventBus);      // 6.11.0: the Unlimited Gacha screen and follower renderer
            com.newuniverse.nusmp.client.shishou.system.SystemClient.init(modEventBus);      // 6.7.0: the System screen and the System Lady scene
            com.newuniverse.nusmp.client.greed.GreedClient.init(modEventBus);      // 3.85.0 Black Sword Greed: the form key, the starvation vignette and the HUD
            com.newuniverse.nusmp.client.avatarpath.AvatarPathClient.init(modEventBus);   // Creator of Avatars: focus input and the Return key
            com.newuniverse.nusmp.client.neworder.OrderClient.init(modEventBus);      // New Order / Themis: the rule wheel, its key and the seals on the screen
            com.newuniverse.nusmp.client.exam.ExamClient.init(modEventBus);                                        // the exam's line, cards, rings, wall, marks and pot
            com.newuniverse.nusmp.client.ofa.OfaClient.init(modEventBus);
            com.newuniverse.nusmp.client.hchh.HchhClient.init(modEventBus);
            com.newuniverse.nusmp.client.weaponpage.WeaponPageClient.init();      // the Weapon page of the Codex: keeps the one page the server sends, sends the clicks
            com.newuniverse.nusmp.client.lords.LordClient.init(modEventBus);      // the Lord weapons: the mastery and Burden bars (the form key is Greed's R, forwarded)
            com.newuniverse.nusmp.vfx.client.LordVfxConfig.init(modEventBus, modContainer);      // lords.classicVfx (anime_multiverse/lords-vfx-client.toml): hides the drawn effects of the Lord weapons and Greed's hunger
            com.newuniverse.nusmp.vfx.client.GreedVfxConfig.init(modEventBus, modContainer);      // VFX wave 2: greed.classicVfx / devil.classicVfx (anime_multiverse/greed-devil-vfx-client.toml): the old particles only
            com.newuniverse.nusmp.vfx.client.SinWeaponVfxConfig.init(modEventBus, modContainer);    // Berserk weapons: sinweapons.classicVfx (anime_multiverse/sinweapons-vfx-client.toml): hides the drawn effects of the five weapons
            com.newuniverse.nusmp.vfx.client.SkillAnimeVfxConfig.init(modEventBus, modContainer);  // VFX wave 3: skills.classicVfx (anime_multiverse/skill-anime-vfx-client.toml): the old skill effects only
            com.newuniverse.nusmp.client.attune.AttuneClient.init(modEventBus);    // meditation attunement: the meditation screen (opened by /meditate)
            com.newuniverse.nusmp.client.companion.CompanionClient.init(modEventBus, modContainer);                           // companions: the talk screen, the speech bubbles, the sample companion's renderer, anime_multiverse/companions-client.toml
            com.newuniverse.nusmp.client.summon.SummonClient.init(modEventBus);                                              // 4.106.0 Summoner creatures: the renderer
            com.newuniverse.nusmp.client.devil.DevilClient.init(modEventBus, modContainer);                                  // 3.48.0 Devil Contract: the key, the HUD, the Weg layer (markings, horns, wings), the eye shade, anime_multiverse/devil-client.toml
            com.newuniverse.nusmp.client.nameless.NamelessClient.init();                                                    // Nameless: the Veldanava menu screen
            com.newuniverse.nusmp.client.beastwill.BeastWillClient.init(modEventBus);                                       // 3.45.0 Beast Will: the keys, the HUD panel, the absorption screen
            com.newuniverse.nusmp.client.saiyan.SaiyanClient.init(modEventBus);                                             // 3.63.0 Saiyan: the two Ki keys, the HUD panel, Ki replacing Tensura's magicule bar

            com.newuniverse.nusmp.client.spiritlight.SpiritLightClient.init(modEventBus);        // Spirit of Light: the seraph's spoken-line player (no keys since 3.0.0)

            com.newuniverse.nusmp.client.aura.DiveClient.init(modEventBus, modContainer);                                      // Spirit Dive remake: client config anime_multiverse/spiritdive-client.toml, the first person flaming arm, the particle trail
            com.newuniverse.nusmp.client.aura.FuegoleonArmSparks.init();                                                       // Fuegoleon's flame arm (Djinn look): the spark particles off the arm

            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.client.avatarpath.AvatarLookConfig.SPEC, "anime_multiverse/avatar-look-client.toml");
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.song.SongClientConfig.SPEC, "anime_multiverse/song-client.toml");
            com.newuniverse.nusmp.client.butoh.DanceClient.register(NeoForge.EVENT_BUS);
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.vfx.client.portal.SpatialPortalConfig.SPEC, "anime_multiverse/spatial-portal.toml");
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.client.wizard.TowerMagic.SPEC, "anime_multiverse/tower-client.toml");              // 7.26.0: tower.books, tower.candles
            com.newuniverse.nusmp.client.wizard.TowerMagic.register(NeoForge.EVENT_BUS);
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.client.realm.RealmPortalConfig.SPEC, "anime_multiverse/realm-portal-client.toml");   // 6.1.0: realm.frameStyle (the End-portal-frame look of the realm tears)
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.vfx.client.VfxSafeBlendConfig.SPEC, "anime_multiverse/vfx-client.toml");      // 1.105.0: vfx.safeBlend (the square bug fix)
            com.newuniverse.nusmp.vfx.client.FlatPropsConfig.init(modEventBus, modContainer);                                  // visual.flatProps (CLIENT, default off): the flat sword / axe / shield / paper-figure cut-outs stay hidden
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.client.gacha.GachaStarConfig.SPEC, "anime_multiverse/gachastar-client.toml");   // 6.22.0: gacha.gachaStarAnimation (default on), gachaStarReduced
            com.newuniverse.nusmp.client.geo.WingsOnBackConfig.init(modEventBus, modContainer);                              // visual.wingsOnBack (CLIENT, default on): wings worn on a player sweep backward on the back, not forward (docs/wings_on_back.md); off = the old drawing
            com.newuniverse.nusmp.vfx.client.HerculesModelsConfig.init(modEventBus, modContainer);                           // 3.20.0: visual.herculesModels (CLIENT, default on): the 3D models of the Hercules ultimate; off = the flat sprites
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.franchise.FranchiseTabsConfig.SPEC, "anime_multiverse/franchise-tabs-client.toml");   // 3.88.0: visual.franchiseTabs (CLIENT, default on): one creative tab per franchise; off = the older tabs only
            com.newuniverse.nusmp.vfx.client.JudgmentModelsConfig.init(modEventBus, modContainer);                          // 3.21.0: visual.judgmentModels (CLIENT, default on): the 3D models of Sandalphon (Judgment); off = the flat sprites
            com.newuniverse.nusmp.vfx.client.IsrafilModelsConfig.init(modEventBus, modContainer);                            // 3.22.0: visual.israfilModels (CLIENT, default on): the 3D models of the Israfil ultimate; off = the flat sprites
            com.newuniverse.nusmp.vfx.client.JibrilModelsConfig.init(modEventBus, modContainer);                             // 3.23.0: visual.jibrilModels (CLIENT, default on): the 3D models of the Jibril ultimate; off = the flat sprites
            com.newuniverse.nusmp.vfx.client.SolomonModelsConfig.init(modEventBus, modContainer);                            // 3.24.0: visual.solomonModels (CLIENT, default on): the 3D models of the Solomon ultimate; off = the flat sprites
            com.newuniverse.nusmp.vfx.client.UniqueUltimatesConfig.init(modEventBus, modContainer);                           // 3.29.0: visual.uniqueUltimates (CLIENT, default on): the ten Evolution Ultimates' own effects; off = their old generic ones
            com.newuniverse.nusmp.client.labyrinth.LabyrinthClient.init(modEventBus);                                        // 1.35.0: Labyrinth renderers, sky
            com.newuniverse.nusmp.client.GrimoireHandClient.init(modEventBus);
            com.newuniverse.nusmp.client.loot.LootClient.init(modEventBus);                                                  // 1.99.0: the dungeon armour hides its vanilla box under the worn 3D model
            com.newuniverse.nusmp.client.saiyan.SaiyanArmorClient.init(modEventBus);                                         // the craftable Saiyan alloy set hides its vanilla box under the worn Blender models
            com.newuniverse.nusmp.client.gachaarmour.GachaArmourClient.init(modEventBus);                                    // ART-2 phase 5: the follower armour is worn as the same 3D armour
            com.newuniverse.nusmp.client.cloak.CloakClient.init(modEventBus);                                                // 7.87.0: the players' own cloaks and the Cloak Table screen
            com.newuniverse.nusmp.client.mega.system.SystemClient.init(modEventBus, modContainer);                           // 1.55.0: the System overlay layer, its key and client config
            com.newuniverse.nusmp.client.music.ThemedMusicEngine.init(modEventBus, modContainer);                            // 1.107.0: the themed dungeon music engine, anime_multiverse/music-client.toml (music.themed)
            com.newuniverse.nusmp.client.voice.VoiceClient.init(modContainer);                                               // 1.110.0: the spoken voices, anime_multiverse/voice-client.toml (voice.enabled, voice.volume)
            com.newuniverse.nusmp.client.veldanava.AnimatedIcons.init(modEventBus, modContainer);                           // 3.17.0: the animated Ultimate skill icons, anime_multiverse/icons-client.toml (icons.ultimateStyle)
            com.newuniverse.nusmp.client.skillicons.SkillIconSwap.init(modEventBus, modContainer);                           // skill icon rework: skillIcons.newStyle / skillIcons.animate, anime_multiverse/skillicons-client.toml
            com.newuniverse.nusmp.labyrinth.mega.floors.FloorsClient.init();                                                 // 1.55.0: the client side of the alignment sync
            com.newuniverse.nusmp.client.discovery.DiscoveryClient.init();                                                    // 1.27.0
            com.newuniverse.nusmp.client.ui.theme.UiThemeClient.init(modEventBus);                                           // 1.27.0: the anime GUI theme
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.client.ui.theme.UiThemeOptions.SPEC, "anime_multiverse/ui-client.toml");
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.client.summon.SummonModelOptions.SPEC, "anime_multiverse/summoner-client.toml");   // 6.76.0: summoner.newModels (looks only)
            com.newuniverse.nusmp.client.ui.GuiScale.init(modEventBus, modContainer);                                         // GUI Size: anime_multiverse/gui-client.toml, key, config screen, screen and HUD hooks
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.client.relics.fx.RelicFxOptions.SPEC, "anime_multiverse/relicfx-client.toml");     // 1.30.0: relic effects quality
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.client.ex.ExSingularityOptions.SPEC, "anime_multiverse/ex-singularity-client.toml");     // EX-Singularity look: exSingularity.prismatic / slotFrame / particles
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.client.relics.deck.DeckSummonOptions.SPEC, "anime_multiverse/deck-summon-client.toml");     // 1.110.0: deck.summonEffect (the Deck of Many Things card summon)
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.client.relics.vu.VuCharmsOptions.SPEC, "anime_multiverse/visual-charms-client.toml");     // visual upgrade of the charms / Genesis worn relics: visual.upgrade
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.client.relics.item.vu.VuOptions.SPEC, "anime_multiverse/visual-upgrade-client.toml");     // 1.102.0: visual.upgrade and the other switches of the upgraded Genesis weapons
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.client.prop.RecombAnimeOptions.SPEC, "anime_multiverse/recomb-anime-client.toml");     // Recombination Magic anime look: visual.recombAnime (default on), visual.recombAnimeParticles
            com.newuniverse.nusmp.client.ElsdociaGlitterClient.init();
            com.newuniverse.nusmp.client.WeaponClickKeeper.init();                                                                 // a right click dropped by Better Combat during a swing is offered again
            com.newuniverse.nusmp.client.gui.bossbar.ModBossBarOverlay.init();                                                      // 1.25.0: animated boss bar
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.client.gui.bossbar.BossBarOptions.SPEC, "anime_multiverse/bossbar-client.toml");
            com.newuniverse.nusmp.client.gui.bossbar.CustomBarClient.init(modEventBus);                                          // 1.106.0: the custom boss bars (styles from assets/anime_multiverse/boss_bars, overlay, /anime_multiverse bossbar)
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.client.multiverse.MultiverseClientConfig.SPEC, "anime_multiverse/multiverse-client.toml");
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.compat.maps.MapsClientConfig.SPEC, "anime_multiverse/compat-maps-client.toml");      // compat-maps: minimap size / avoidance
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.compass3d.CompassVisualConfig.SPEC, "anime_multiverse/compass3d-client.toml");      // 3D Compass Magic: visual.compass3d (the old flat effects when off)
            modContainer.registerConfig(ModConfig.Type.CLIENT, com.newuniverse.nusmp.grimoire.GrimoireRevampConfig.SPEC, "anime_multiverse/grimoire-client.toml");      // grimoire revamp: visual.classicGrimoires (the old book model and look when on)
            modEventBus.addListener((net.neoforged.fml.event.config.ModConfigEvent.Loading e) -> { if (e.getConfig().getSpec() == com.newuniverse.nusmp.grimoire.GrimoireRevampConfig.SPEC) com.newuniverse.nusmp.grimoire.GrimoireRevampConfig.apply(); });
            modEventBus.addListener((net.neoforged.fml.event.config.ModConfigEvent.Reloading e) -> { if (e.getConfig().getSpec() == com.newuniverse.nusmp.grimoire.GrimoireRevampConfig.SPEC) com.newuniverse.nusmp.grimoire.GrimoireRevampConfig.apply(); });      // visual.solidSpells
            com.newuniverse.nusmp.vfx.client.NewLooks.init(modEventBus, modContainer);                                              // the redrawn magics: newLooks.<magic> (off until the owner says yes), newLooks.screenEffects
            com.newuniverse.nusmp.client.scalecast.ScaleHud.init(modEventBus, modContainer);                                  // Scale casting: the weight readout (anime_multiverse/scale-casting-client.toml: visual.scale3d, visual.scaleReadout)
            // 0.102: the Tensura-style Spirit Lords are small floating orbs (SpiritLordEntity); the exclusive Black Clover ones have bodies (below)
            modEventBus.addListener(com.newuniverse.nusmp.client.SpiritOrbRenderer::register);
            modEventBus.addListener(com.newuniverse.nusmp.client.ElementalSpiritRenderer::register);        // 0.102: the Black Clover Spirit Lords' true bodies
            modEventBus.addListener(com.newuniverse.nusmp.client.MirrorDoubleRenderer::register);
            modEventBus.addListener(com.newuniverse.nusmp.client.PaintedConstructRenderer::register);      // 0.44
            modEventBus.addListener(com.newuniverse.nusmp.client.PaintedConstructRenderer::layers);
            modEventBus.addListener(com.newuniverse.nusmp.client.ZagredRenderer::register);              // 0.47
            modEventBus.addListener(com.newuniverse.nusmp.client.ZagredRenderer::layers);
            modEventBus.addListener(com.newuniverse.nusmp.client.GrimoireDaemonRenderer::register);      // 0.52: Zagred's daemons
            modEventBus.addListener(com.newuniverse.nusmp.client.GrimoireDaemonRenderer::layers);
            modEventBus.addListener(com.newuniverse.nusmp.client.wizard.TowerWizardClient::register);        // 1.6.0
            modEventBus.addListener(com.newuniverse.nusmp.client.dungeon.DungeonMobsClient::register);          // 1.18.0: the Living Dungeon's creatures
            modEventBus.addListener(com.newuniverse.nusmp.client.dungeon.DungeonSky::registerEffects);         // 1.19.0: the Dungeon's own sky and fog
            modEventBus.addListener(com.newuniverse.nusmp.client.zogratis.ZogratisClient::register);            // 1.20.0: the Zogratis renderers
            com.newuniverse.nusmp.client.relics.RelicClient.init(modEventBus);                                                   // 1.24.0
            com.newuniverse.nusmp.client.debug.ClientShot.init();                                                                // 3.9.2: CI only, does nothing without -Danime_multiverse.clientshot
            modEventBus.addListener(com.newuniverse.nusmp.client.relics.order.OrderClient::register);
            com.newuniverse.nusmp.client.relics.djinn.DjinnClient.init(modEventBus);
            modEventBus.addListener(com.newuniverse.nusmp.client.floor.goliath.GoliathClient::register);                            // 1.23.0
            modEventBus.addListener(com.newuniverse.nusmp.client.floor.charybdis.CharybdisClient::register);
            modEventBus.addListener(com.newuniverse.nusmp.client.avatar.AvatarClient::register);                                    // 1.22.0: the Devil Avatar
            com.newuniverse.nusmp.client.avatar.PlayerAvatarClient.register(modEventBus);                                           // 1.51.0: the player-made Avatars
            modEventBus.addListener(com.newuniverse.nusmp.client.nexus.RelicKeys::register);                                         // 1.22.0: Use Relic (R)
            NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.client.nexus.RelicKeys::onClientTick);
            modEventBus.addListener(com.newuniverse.nusmp.client.CottonSheepRenderer::register);        // 0.52: Cotton Magic's sheep and cloud
            modEventBus.addListener(com.newuniverse.nusmp.client.CottonSheepRenderer::layers);
            modEventBus.addListener(com.newuniverse.nusmp.client.BroomRenderer::register);              // the Flying Broom
            modEventBus.addListener(com.newuniverse.nusmp.client.WindSpiritLordRenderer::register);          // 0.53: Sylph, the Wind Spirit Lord boss
            com.newuniverse.nusmp.client.DemonSlayerRenderer.init(modEventBus);
            com.newuniverse.nusmp.client.aura.PlayerAuraClient.init(modEventBus);                             // 0.53: player render layers
            modEventBus.addListener(com.newuniverse.nusmp.client.prop.MagicPropRenderer::register);           // 0.53: props
            com.newuniverse.nusmp.client.geo.GeoModels.init(modEventBus);                                      // 0.53: geo.json models re-read on a resource reload
            com.newuniverse.nusmp.client.SwordDrawClient.init();                                              // 0.52: the draw animation
            com.newuniverse.nusmp.client.WeaponRenderer.init(modEventBus);                                  // 0.50: every weapon in 3D
            com.newuniverse.nusmp.client.greed.GreedHandsClient.init(modEventBus, modContainer);              // the Black Sword Greed's gauntlets / dual blades in both hands (anime_multiverse/greed-client.toml)
            com.newuniverse.nusmp.client.relics.item.vu.VuClient.init(modEventBus);                          // 1.102.0: the upgraded Genesis weapons (meshes, effects)
            modEventBus.addListener(com.newuniverse.nusmp.client.RougeCatLayer::layers);                    // 0.49: Rouge's cat model
            modEventBus.addListener(com.newuniverse.nusmp.client.RougeCatLayer::addLayers);                            // 0.48: the Genesis Demon-Slayer's 3D model and shaders
            com.newuniverse.nusmp.client.remodel.RemodelRenderers.init(modEventBus);                       // the art-kit renderers of every remodelled mob (lowest priority: they replace the old renderers above, which stay as legacy)
            com.newuniverse.nusmp.client.playermodel.PlayerModelRegistry.init(modEventBus);                  // 1.94.0: the player-model kit: every person of the arcs, the Zogratis family, the Avatars and the Hub on the vanilla player model (registered after the remodel's, so it is the last renderer of those types)
            com.newuniverse.nusmp.client.playermodel.PlayerModelRegistry.extend(com.newuniverse.nusmp.client.exam.ExamPersonBody::register);      // the people of the exam
            com.newuniverse.nusmp.client.playermodel.PlayerModelRegistry.extend(com.newuniverse.nusmp.client.corpse.CorpseClient::registerLooks);      // 3.7.1: the new looks of Jimmy, Alfredo and Carl are registered INSIDE the kit's own listener, after its dungeon puppets (the two LOWEST listeners ran in constructor order and the kit's won: docs/magic/rades_cast_fix.md)
            com.newuniverse.nusmp.client.perf.PerfClient.init(modEventBus, modContainer);                       // 1.99.0: performance pass: anime_multiverse/performance-client.toml, /anime_multiverse perf, the client probe
            com.newuniverse.nusmp.client.vupgrade.godb.GodBUpgrade.init(modEventBus, modContainer);              // 1.102.0: visual upgrade of the God melee weapons (slice god_melee_b): anime_multiverse/visualupgrade-god_melee_b-client.toml, ambient particles
            com.newuniverse.nusmp.client.upgrade.UpgradeClient.init(modEventBus, modContainer);                // 1.102.0: visual upgrade: anime_multiverse/visual-upgrade-client.toml, ambient layers and swing trails of the upgraded weapons
        }
        modContainer.registerConfig(ModConfig.Type.SERVER, NUConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.multiverse.MultiverseConfig.SPEC, "anime_multiverse/multiverse-server.toml");
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.LabyrinthConfig.SPEC, "anime_multiverse/labyrinth-server.toml");   // 1.35.0
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.dnd.DndConfig.SPEC, "anime_multiverse/labyrinth-dnd-server.toml");   // 1.36.0
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.MegaConfig.SPEC, "anime_multiverse/labyrinth-mega-server.toml");   // 1.54.0
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.eco.EcoConfig.SPEC, "anime_multiverse/labyrinth-mega-eco-server.toml");   // 1.54.0: factions and the stone-and-meat economy
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.enc.EncConfig.SPEC, "anime_multiverse/labyrinth-mega-enc-server.toml");   // 1.54.0: the Dungeon Master's encounters
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.enc.DepthConfig.SPEC, "anime_multiverse/labyrinth-mega-depth-server.toml");   // 1.89.0: stronger and smarter mobs by depth
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.safe.SafeConfig.SPEC, "anime_multiverse/labyrinth-mega-safe-server.toml");   // 1.54.0: rests and safe zones
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.declutter.DeclutterConfig.SPEC, "anime_multiverse/labyrinth-mega-declutter-server.toml");   // 5.14.0: simpler Mega-Dungeon rooms
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.gear.GearConfig.SPEC, "anime_multiverse/labyrinth-mega-gear-server.toml");   // 1.55.0: standard Normal / Special / Rare gear
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.flow.FlowConfig.SPEC, "anime_multiverse/labyrinth-mega-flow-server.toml");   // 1.55.0: the Rukh flow of the Holy floors
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.system.SystemConfig.SPEC, "anime_multiverse/labyrinth-mega-system-server.toml");   // 1.55.0: the System overlay, floor quests, the Shadow Core
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.floors.FloorsConfig.SPEC, "anime_multiverse/labyrinth-mega-floors-server.toml");   // 1.55.0: floors and the Directional Lock
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.party.PartyConfig.SPEC, "anime_multiverse/labyrinth-mega-party-server.toml");   // 1.58.0: parties and FTB Teams
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.guard.GuardConfig.SPEC, "anime_multiverse/labyrinth-mega-guard-server.toml");   // 1.54.0: the Labyrinth Guardian, the Mana Core, the sector Gatekeeper
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.decennial.DecennialConfig.SPEC, "anime_multiverse/labyrinth-mega-decennial-server.toml");   // 1.99.0: the 200 Decennial bosses and their halls
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.hub.HubConfig.SPEC, "anime_multiverse/labyrinth-mega-hub-server.toml");   // 1.55.0: Floor 0, the Sanctuary Hub
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.rift.RiftConfig.SPEC, "anime_multiverse/labyrinth-mega-rift-server.toml");   // 1.72.0: dimensional rifts, pocket realms, the waypoint
        com.newuniverse.nusmp.compat.maps.MapsCompat.init(modContainer);                                                              // compat-maps: Xaero's / FTB Chunks / JourneyMap compatibility (docs/compat/maps.md), soft
        com.newuniverse.nusmp.compat.create.CreateCompat.init(modContainer);                                                          // compat-create: Create machinery in the Mega-Dungeon's traps (docs/compat/create.md), soft, inert without Create
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.mechanics.MechanicsConfig.SPEC, "anime_multiverse/labyrinth-mega-mechanics-server.toml");   // the dungeon mechanics library
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.foundry.FoundryConfig.SPEC, "anime_multiverse/labyrinth-mega-foundry-server.toml");   // the Mob Foundry: 400 custom dungeon mobs
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.squad.SquadConfig.SPEC, "anime_multiverse/labyrinth-squad-server.toml");   // 1.99.0: coordinated 5 to 8 member squads (squads.enabled)
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.loot.LootConfig.SPEC, "anime_multiverse/labyrinth-loot-server.toml");   // 1.99.0: functional anime loot (drop rates)
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.props.PropsConfig.SPEC, "anime_multiverse/labyrinth-props-server.toml");   // 1.107.0: props.rackInsteadOfArmourStand (weapon racks in place of armour stands)
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.macro.MacroConfig.SPEC, "anime_multiverse/labyrinth-mega-macro-server.toml");   // 1.55.0: the Hub terrain generator
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.labyrinth.mega.theme.ThemeConfig.SPEC, "anime_multiverse/labyrinth-mega-theme-server.toml");   // 1.54.0: region themes and the Crucible of Choice
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.boss.rules.BossRulesConfig.SPEC, "anime_multiverse/boss-rules-server.toml");   // 1.37.0

        // Multiverse: /multiverse commands, ceremony, mastery pages, ranks & stars, squads, status sync, world sites
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.multiverse.MultiverseCommands::register);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.multiverse.Ceremony::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.multiverse.MasteryPages::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.multiverse.Squads::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.multiverse.MissionStars::onAdvancement);
        com.newuniverse.nusmp.multiverse.MissionStarsSelfTests.register();
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.multiverse.MissionBoard::onDeath);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.multiverse.KnightConduct::onDeath);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.multiverse.StarAwards::onTick);
        com.newuniverse.nusmp.multiverse.KnightSystemSelfTests.register();
        com.newuniverse.nusmp.multiverse.ClassRulesBoot.register();                                              // 7.24.0: the social class numbers
        com.newuniverse.nusmp.wizard.tower.TowerLife.register(NeoForge.EVENT_BUS);                               // 7.26.0: the great Grimoire Tower
        com.newuniverse.nusmp.book.MagicWork.init(modContainer);                                                 // what Cotton, Food and Blood Magic do, each behind its switch
        com.newuniverse.nusmp.exam.ExamBoot.init(modEventBus, modContainer);                                     // the Magic Knights Entrance Exam
        com.newuniverse.nusmp.wizard.TowerBoot.register();                                                       // 7.25.0: the shelves of the Chosen Path
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.wizard.WizardLibrary::onServerTick);             // 1.11.0: the flying books
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.wizard.WizardLibrary::onBreak);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.wizard.WizardLibrary::onJoin);                   // 3.59.1: no duplicate Tower Wizard, no stale library books from a save
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.wizard.WizardLibrary::onStopping);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.wizard.WizardSystem::onPlayerTick);              // 1.6.0: the summons
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.wizard.WizardSystem::onLogout);                   // 4.89.1: no answer time limit, so the open sheet is dropped on logout
        io.github.manasmods.tensura.event.TensuraEntityEvents.AWAKENING_EVENT.register((entity, flag) ->      // 1.8.0: the Wizard King cannot awaken as a hero or a demon lord
                entity instanceof net.minecraft.world.entity.player.Player pl && com.newuniverse.nusmp.multiverse.WizardKing.isKing(pl)
                        ? dev.architectury.event.EventResult.interruptFalse() : dev.architectury.event.EventResult.pass());
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.multiverse.WizardKing::onPlayerTick);            // 1.6.0: one Wizard King
        com.newuniverse.nusmp.dungeon.nexus.relic.RelicEvents.register(NeoForge.EVENT_BUS);                                  // the five Relics
        com.newuniverse.nusmp.audio.MobSoundRemap.register(NeoForge.EVENT_BUS);                                              // 1.99.0: vanilla mob voices in the dungeon become the family's cues
        com.newuniverse.nusmp.audio.AudioSelfTests.register();                                                               // 1.99.0: self-test audio.mob_sounds
        com.newuniverse.nusmp.audio.music.ThemedMusic.register(NeoForge.EVENT_BUS);                                          // 1.107.0: the themed music's once-a-second server evaluation
        com.newuniverse.nusmp.audio.music.MusicSelfTests.register();                                                         // 1.107.0: self-test dungeon.music
        com.newuniverse.nusmp.audio.voice.VoiceBoot.register(NeoForge.EVENT_BUS);                                            // 1.110.0: voice clean-up, low-health line, self-test audio.voices
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.dungeon.MealSkills::onPlayerTick);                // 1.19.0: skills lent by cooked meals
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.dungeon.MealSkills::onLogin);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.dungeon.MealSkills::onClone);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.DbSkills::onLogin);                          // Dragon Ball rework phase 1: the 30 old Dragon Ball skills are taken at login unless dragonBallLegacySkills = true
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.dungeon.MealAttunement::onDamage);                // 1.19.0: a second magic's rider from a meal
        // 1.24.0: Relics of Many Worlds (engine + every wave's hooks), the Order, the Djinn
        com.newuniverse.nusmp.relics.RelicSystem.registerGame(NeoForge.EVENT_BUS);
        com.newuniverse.nusmp.relics.order.OrderEvents.register(NeoForge.EVENT_BUS);
        com.newuniverse.nusmp.relics.djinn.DjinnEvents.register(NeoForge.EVENT_BUS);
        // 1.25.0: Mod Boss Global Buff Engine, Charter Grimoires + first-kill lock, boss bar sync, holder flags
        com.newuniverse.nusmp.core.magic.profile.MagicAuditEvents.register(NeoForge.EVENT_BUS);                             // the magic framework's startup audit; forgets the retired merged-magic skills at login (1.93.0: the merge generator was removed)
        com.newuniverse.nusmp.relics.tier.TierSystem.registerGame(NeoForge.EVENT_BUS);                                      // 1.30.0
        com.newuniverse.nusmp.item.ElsdociaEvents.registerGame(NeoForge.EVENT_BUS);                                       // 1.97.0: Elsdocia's damage, owners, no way back
        com.newuniverse.nusmp.relics.scaling.ScalingSystem.registerGame(NeoForge.EVENT_BUS);
        com.newuniverse.nusmp.relics.socket.SocketEngine.register(NeoForge.EVENT_BUS);
        com.newuniverse.nusmp.relics.socket.SocketLoot.register(NeoForge.EVENT_BUS);
        com.newuniverse.nusmp.boss.BossHooks.register();
        com.newuniverse.nusmp.boss.rules.BossRulesHooks.register();                                        // 1.37.0: bosses never regenerate or use Unique/Ultimate skills
        com.newuniverse.nusmp.avatar.ritual.BoundSkills.register();                                        // 5.26.0: skills forged into an Avatar are bound to the creator (no copying)
        com.newuniverse.nusmp.entity.zogratis.LuciusArcHooks.register();                                   // 1.42.0: Lucius final-arc hooks
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.boss.god.LuciusGodConfig.SPEC, "anime_multiverse/lucius-god-server.toml");
        com.newuniverse.nusmp.entity.zogratis.LuciusBossEventHandler.register();                           // 1.45.0: Lucius god tier
        // 1.44.0: the exclusive casters
        com.newuniverse.nusmp.thread.ThreadEntities.init();
        com.newuniverse.nusmp.thread.ThreadEntities.ENTITIES.register(modEventBus);
        modEventBus.addListener(com.newuniverse.nusmp.thread.ThreadEntities::attributes);
        com.newuniverse.nusmp.heroweapon.weapon.bow.HeroArrowEntities.init();                                          // the Legendary Bow's real arrow (docs/heroweapon/bow_arrows.md)
        com.newuniverse.nusmp.heroweapon.weapon.bow.HeroArrowEntities.ENTITIES.register(modEventBus);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> com.newuniverse.nusmp.heroweapon.weapon.bow.ArrowBudget.clear());
        com.newuniverse.nusmp.thread.ThreadEffects.init();
        com.newuniverse.nusmp.thread.ThreadEffects.EFFECTS.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.thread.ThreadConfig.SPEC, "anime_multiverse/thread-server.toml");
        com.newuniverse.nusmp.charter.CanonLockSelfTests.register();                                          // self-tests canonlock.* (one-of-one character grimoires, Rouge from the Witch Queen)
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, com.newuniverse.nusmp.thread.RougeFateEvents::onIncoming);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, com.newuniverse.nusmp.thread.RougeFateEvents::onProjectile);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, com.newuniverse.nusmp.thread.RougeFateEvents::onDeath);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.thread.ThreadSpells::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.SummonerArts::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.SummonerPassives::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.PartyHeroSkill::onOutgoingDamage);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.PartyHeroSkill::onPartyDeath);   // Last Prayer: a real revive
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.PartyHeroSkill::onPartyRespawn);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.PartyHeroSkill::onHurt);   // Riposte, Last Prayer
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.DogoraSkill::onKnockBack);  // Fighting Spirit
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.DogoraSkill::onFire);       // Kagutsuchi
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.SummonerEcho::onFollowerHurt);   // followers shrug off the "crazed" damage seen in a test log
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, com.newuniverse.nusmp.skill.SummonerEcho::onFollowerDeath);
        io.github.manasmods.tensura.event.TensuraEntityEvents.SPIRITUAL_HURT_EVENT.register((victim, attacker, amount, soul, body, source) ->   // the "tick, tick" on followers
                com.newuniverse.nusmp.skill.SummonerEcho.ignoresSoulHurt(victim, attacker) ? dev.architectury.event.EventResult.interruptFalse() : dev.architectury.event.EventResult.pass());
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.SummonerEcho::onLoot);         // Summoning Crystals in dungeon loot
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.SummonerEcho::onDeath);        // the Blank Card
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.SummonerEcho::onWake);         // Astrel: sleep under the open sky   // party skills (pack file 6)
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.SummonerMoveRunner::onIncomingDamage);   // 6.76.0: tether and anchor   // 6.76.0: Shared Burden, Borrowed Wings, First Summoner
        io.github.manasmods.manascore.skill.api.SkillEvents.ACTIVATE_SKILL.register((echoSkill, echoUser, echoKey, echoMode) -> { com.newuniverse.nusmp.skill.SummonerPassives.onActivate(echoSkill.get(), echoUser); return dev.architectury.event.EventResult.pass(); });   // 6.76.0: Echo of the Master
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.SummonerWards::onSpawn);                 // 6.76.0: Solarin's ward
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.SummonerArts::onEnderTeleport);          // 6.76.0: King's Territory
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.SummonerArts::onPearlTeleport);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.skill.SummonerArts::onChorusTeleport);   // 6.76.0: Phoenix Pact of Summoner of Beginnings
        com.newuniverse.nusmp.soul.PaladinEffects.init();
        com.newuniverse.nusmp.soul.PaladinEffects.EFFECTS.register(modEventBus);
        modEventBus.addListener(com.newuniverse.nusmp.soul.PaladinNet::register);
        com.newuniverse.nusmp.soul.PaladinEvents.register(NeoForge.EVENT_BUS);
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.soul.SoulConfig.SPEC, "anime_multiverse/soul-server.toml");
        com.newuniverse.nusmp.corpse.CorpseEffects.init();
        com.newuniverse.nusmp.corpse.CorpseEffects.EFFECTS.register(modEventBus);
        com.newuniverse.nusmp.corpse.CorpseEntities.init();
        com.newuniverse.nusmp.corpse.CorpseEntities.ENTITIES.register(modEventBus);
        modEventBus.addListener(com.newuniverse.nusmp.corpse.CorpseEntities::attributes);
        com.newuniverse.nusmp.corpse.CorpseHooks.register();
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.thread.RougeNameEvents::onUseNameTag);
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.corpse.CorpseConfig.SPEC, "anime_multiverse/corpse-server.toml");
        modEventBus.addListener(com.newuniverse.nusmp.song.SongNet::registerPayloads);
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.song.SongConfig.SPEC, "anime_multiverse/song-server.toml");
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.song.SongTicker::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.song.SongTicker::onLogout);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.song.SongTicker::onChangeTarget);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.song.SongTicker::onDamaged);
        com.newuniverse.nusmp.butoh.ButohEvents.register(NeoForge.EVENT_BUS);
        modEventBus.addListener(com.newuniverse.nusmp.butoh.DanceStatePayload::register);
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.butoh.ButohConfig.SPEC, "anime_multiverse/butoh-server.toml");
        modContainer.registerConfig(ModConfig.Type.SERVER, com.newuniverse.nusmp.shadow.ShadowConfig.SPEC, "anime_multiverse/shadow-server.toml");
        com.newuniverse.nusmp.shadow.UniteEvents.register(NeoForge.EVENT_BUS);
        com.newuniverse.nusmp.charter.CharterEvents.register(NeoForge.EVENT_BUS);
        com.newuniverse.nusmp.boss.bar.BossBarSync.init();
        com.newuniverse.nusmp.relics.RelicHolderSync.register(NeoForge.EVENT_BUS);
        // 1.23.0: the floor arenas (Goliath's Pit, the Charybdis Basin)
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, com.newuniverse.nusmp.dungeon.floor.charybdis.CharybdisMinions::onDrops);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.dungeon.floor.charybdis.CharybdisMinions::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.dungeon.floor.charybdis.CharybdisMinions::onServerStopping);     // the statics of the megalodons (it was one of the basin's stopping hooks)
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.entity.zogratis.VanicaCurse::onHeal);              // 1.20.0: Megicula's Decay cuts healing
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.entity.zogratis.SpellSeal::onIncomingDamage);       // Spatial Mana Domination
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, com.newuniverse.nusmp.entity.zogratis.SoulPaladins::onDeath);   // Lucius's immortal Paladins
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, com.newuniverse.nusmp.entity.zogratis.SoulPaladins::onIncomingDamage);
        io.github.manasmods.manascore.skill.api.SkillEvents.ACTIVATE_SKILL.register((sealSkill, sealUser, sealKey, sealMode) -> com.newuniverse.nusmp.entity.zogratis.SpellSeal.vetoesSkill(sealSkill.get(), sealUser) ? dev.architectury.event.EventResult.interruptFalse() : dev.architectury.event.EventResult.pass());
        io.github.manasmods.manascore.skill.api.SkillEvents.RELEASE_SKILL.register((sealSkill, sealUser, sealKey, sealMode, sealHeld) -> com.newuniverse.nusmp.entity.zogratis.SpellSeal.vetoesSkill(sealSkill.get(), sealUser) ? dev.architectury.event.EventResult.interruptFalse() : dev.architectury.event.EventResult.pass());
        io.github.manasmods.manascore.skill.api.SkillEvents.TOGGLE_SKILL.register((sealSkill, sealUser) -> com.newuniverse.nusmp.entity.zogratis.SpellSeal.vetoesSkill(sealSkill.get(), sealUser) ? dev.architectury.event.EventResult.interruptFalse() : dev.architectury.event.EventResult.pass());
        com.newuniverse.nusmp.skill.SkillSwitches.register();                                    // one game rule a skill
        io.github.manasmods.manascore.skill.api.SkillEvents.ACTIVATE_SKILL.register((jSkill, jUser, jKey, jMode) -> com.newuniverse.nusmp.entity.veldanava.skills.JudgmentEvents.vetoesSkill(jSkill.get(), jUser) ? dev.architectury.event.EventResult.interruptFalse() : dev.architectury.event.EventResult.pass());      // 3.13.0: Event Silence and Action Lock
        io.github.manasmods.manascore.skill.api.SkillEvents.TOGGLE_SKILL.register((jSkill, jUser) -> com.newuniverse.nusmp.entity.veldanava.skills.JudgmentEvents.vetoesSkill(jSkill.get(), jUser) ? dev.architectury.event.EventResult.interruptFalse() : dev.architectury.event.EventResult.pass());
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, com.newuniverse.nusmp.dungeon.DungeonGuard::onBreak);                // 1.19.0: the unbreakable Dungeon
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, com.newuniverse.nusmp.dungeon.DungeonGuard::onBreakSpeed);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, com.newuniverse.nusmp.dungeon.DungeonGuard::onLeftClick);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, com.newuniverse.nusmp.dungeon.DungeonGuard::onExplosion);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, com.newuniverse.nusmp.dungeon.DungeonGuard::onLivingDestroy);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, com.newuniverse.nusmp.dungeon.DungeonGuard::onMobGriefing);     // LOWEST on purpose: setCanGrief is not a cancel, the last listener wins
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, com.newuniverse.nusmp.dungeon.DungeonGuard::onPiston);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, com.newuniverse.nusmp.dungeon.DungeonGuard::onToolUse);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, com.newuniverse.nusmp.dungeon.DungeonGuard::onFarmlandTrample);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, com.newuniverse.nusmp.dungeon.DungeonGuard::onEntityJoin);
        com.newuniverse.nusmp.dungeon.placed.PlacedBoot.init(modEventBus, modContainer);                                                 // 1.107.0: blocks a player placed in the Labyrinth can be broken and picked up again (config, packet, events, self-tests)
        com.newuniverse.nusmp.labyrinth.mega.spawnfilter.SpawnFilterBoot.init(modContainer);                                               // 1.107.0: the Gorgon ban, the spawn.blacklist and the themed palette filter of the dungeon (config, events, self-tests)
        com.newuniverse.nusmp.labyrinth.mega.weekly.WeeklyBoot.init(modContainer);                                                         // 5.5.0: the weekly dungeon twists (server config, join handler, self-test)
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.item.CuriosLink::onPlayerTick);                  // 1.15.0: weapons worn in Curios slots
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.mana.Heritage::onPlayerTick);                   // 1.6.0: kingdom, blood, stage buffs
        modEventBus.addListener(com.newuniverse.nusmp.skill.SoulForgeMenu::registerPayloads);
        modEventBus.addListener(com.newuniverse.nusmp.wizard.WizardNet::registerPayloads);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.mana.ManaLaw::onPlayerTick);                    // 1.5.0: mana zone, corruption
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.multiverse.MultiverseSync::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.multiverse.MultiverseSync::onLogin);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.multiverse.MultiverseSync::onLogout);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.multiverse.WorldSites::onServerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.blackclover.GrimoireGuard::onPlayerTick);
        com.newuniverse.nusmp.blackclover.GrimoireGuard.registerTensuraHooks();
        com.newuniverse.nusmp.skill.ResetGuard.register();                                                                                  // 3.42.0: Tensura's Reset Scrolls cannot remove a skill of this mod
        com.newuniverse.nusmp.skill.ResetGuardSelfTests.register();
        com.newuniverse.nusmp.skill.RemovedSkillsSelfTests.register();
        com.newuniverse.nusmp.skill.DbSkillSelfTests.register();                                  // 3.56.0
        com.newuniverse.nusmp.skill.BeastSkillSelfTests.register();                               // 3.58.0
        com.newuniverse.nusmp.skill.CecileSelfTests.register();
        com.newuniverse.nusmp.skill.KeelSelfTests.register();
        com.newuniverse.nusmp.skill.DogoraSelfTests.register();
        com.newuniverse.nusmp.skill.KrenaSelfTests.register();                                    // Krena's own kit
        com.newuniverse.nusmp.skill.WeaponSkills.init();                                          // weapon skills (docs/weapon_skills.md): the grant hooks and the self-test weapon.skills
        com.newuniverse.nusmp.skill.ShinraSelfTests.register();                                   // Shinra rework: self-tests shinra.rules, shinra.skills (docs/shinra_rework.md)
        com.newuniverse.nusmp.skill.icons.SkillIconSelfTests.register();                          // skill icon rework: skillicons.index, skillicons.bounds (docs/skill_icons_rework.md)
        com.newuniverse.nusmp.skill.UltimatePairSelfTests.register();                                                                      // 3.46.0: Nen and the All Fiction rebuild
        com.newuniverse.nusmp.skill.FictionGodSelfTests.register();                                                                        // All Fiction god-class rework
        com.newuniverse.nusmp.skill.GuideP1SelfTests.register();                                  // guide P1 #2, #3, #5
        com.newuniverse.nusmp.skill.GuideP2SelfTests.register();                                  // guide P2: legacy grimoire pay, cast event, class damage, Quenched bridge
        com.newuniverse.nusmp.skill.SkillAnimeFx.registerSelfTests();                                  // VFX wave 3: the anime skill effects (SkillAnimeLayer): skill.vfx
        com.newuniverse.nusmp.skill.SkillAnimeFx2.registerSelfTests();                                 // VFX wave 4: the Beast Will / hero weapon / grimoire / leftover skill effects (SkillAnime2Layer): skill.vfx2
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartingEvent e) -> { if (com.newuniverse.nusmp.skill.ResetGuard.enabled()) com.newuniverse.nusmp.skill.ResetGuard.protectScrollLists(); });
        // 0.41: Dream Magic's pocket dimension, Painting Magic's camouflage
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.DreamWorld::onServerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.DreamWorld::onDamage);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.DreamWorld::onTeleport);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.DreamWorld::onDeath);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.DreamWorld::onLogout);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.DreamWorld::onLogin);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.DreamWorld::onChat);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.DreamWorld::onServerStopping);
        // 0.42: Mirror Magic (array interception, lethal-hit shatter, Full Reflection)
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.MirrorWorks::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.MirrorWorks::onIncomingDamage);
        // 0.44: Painting Magic remake - palette & brush, mood, element counter
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.PaintStudio::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.PaintStudio::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.PaintStudio::onDeath);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.PaintStudio::onUseItemFinish);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.SlashBook::onIncomingDamage);              // 0.45: forearm blades
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.KotodamaWords::onChat);                    // 0.47: Kotodama command words
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.KotodamaWords::onIncomingDamage);          // 0.48: "Reverse"
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.antimagic.AntiMagic::migrate);                  // 0.48: old Spirit Lords fold into the grimoire
        com.newuniverse.nusmp.mana.zone.ManaZoneBoot.init(modEventBus, modContainer);                           // 1.99.0: the Mana Zone (late-game) and the Grand Magic Zones: config, packets, data, events, self-tests mana.zone_gate and mana.zone_core
        com.newuniverse.nusmp.meteor.MeteorBoot.init(modEventBus, modContainer);                                  // the shared Meteor (docs/meteor_fall.md): entity, anime_multiverse/meteor-server.toml (meteor.realMeteors), self-test meteor.fall
        com.newuniverse.nusmp.ultimate.UltimateBoot.init(modEventBus, modContainer);                              // Ultimate Magic (docs/magic/ultimate_magic.md): anime_multiverse/ultimate-server.toml (ultimate.enabled), self-tests magic.ultimate.rules and magic.ultimate.cast
        com.newuniverse.nusmp.perf.PerfBoot.init(modEventBus, modContainer);                                      // 1.99.0: performance pass: anime_multiverse/performance-common.toml, /multiverse perf, the server probe, self-test perf.core
        com.newuniverse.nusmp.mana.method.ManaMethodBoot.init(modEventBus, modContainer);                       // Mana Method: the Mana Method (rune constructs, Homing and Growth, True Magic blocks): config, packet, events, self-tests magic.mana_method*
        com.newuniverse.nusmp.vupgrade.GodBSelfTests.register();                                                  // 1.102.0: self-test visual.god_melee_b (the upgraded God melee weapons: tables, meshes, skins, fallback, level of detail)
        com.newuniverse.nusmp.vupgrade.DjinnDarkSelfTests.register();                                             // 1.108.0: self-test visual.djinn_dark_weapons (the 36 upgraded dark Djinn weapons: tables, meshes, skins, fallback)
        com.newuniverse.nusmp.relics.upgrade.UpgradeSelfTest.register();                                          // 1.102.0: visual upgrade: self-test visual.god_melee_a
        com.newuniverse.nusmp.visual.genesis.VuSelfTests.register();                                                // 1.102.0: self-test visual.genesis_weapons (assets of the upgraded Genesis weapons, the flag fallback)
        com.newuniverse.nusmp.visual.sizes.WeaponSizesSelfTests.register();                                        // 1.110.0: self-test visual.weapon_sizes (thickened dagger and katana meshes inside their size ranges, the old meshes kept)
        com.newuniverse.nusmp.visual.sizes.BowSizeSelfTests.register();                                            // self-test visual.bow_size (every bow of the mod has a size tier, the bands and the classic path hold; pure)
        com.newuniverse.nusmp.visual.demonslayer.DsSelfTests.register();                                        // 1.108.0: self-test visual.demon_slayer (assets of the upgraded Genesis Demon-Slayer, the old model kept, the fracture / resonance maths)
        com.newuniverse.nusmp.visual.demonslayer.DsSelfTests.register();                                            // 1.108.0: self-test visual.demon_slayer (assets of the upgraded Genesis Demon-Slayer, the old model kept, the fracture / resonance maths)
        com.newuniverse.nusmp.vfx.HeroSolidSelfTests.register();                                                  // self-test visual.hero_solid (solid arrow / spear tip: aim, frame budget, shapes, meshes; pure)
        com.newuniverse.nusmp.vfx.FlatPropsSelfTests.register();                                              // self-test visual.flat_props (the flat list, the gate decision, the solid sheet; pure)
        com.newuniverse.nusmp.grimoire.GrimoireRevampSelfTests.register();                                        // self-test visual.grimoire_revamp (the Blender mesh and atlases are in the jar, every look under the quad budget, the LOD tiers; pure)
        com.newuniverse.nusmp.wizard.WizardLongSelfTests.register();                                              // self-test wizard.longq (the long questionnaire: sheet size and sections, the old sheet kept, leaves 3..5, the summary; pure)
        com.newuniverse.nusmp.vfx.SafeAdditiveSelfTests.register();                                               // 1.110.0: self-test visual.safe_additive (the blend maths, the halo card sheet, Elsdocia's card caps)
        com.newuniverse.nusmp.mesh.MeshPackSelfTests.register();                                                  // 3.32.0: self-test mesh.pack (real meshes packed in memory read back identically through MeshText)
        com.newuniverse.nusmp.visual.grip.WeaponGripSelfTests.register();                                          // 1.111.0: self-test item.weapon_grip (the hand holds the grip of every weapon: grip table, finder, hand maths; docs/weapon_grip.md)
        com.newuniverse.nusmp.book.AntiMagicSelfTests.register();                                                 // 1.94.0: self-test antimagic.aura (Anti-Magic pays Aura, not AMP)
        com.newuniverse.nusmp.book.ArmourState.register();                                                        // 1.99.0: the worn armour (book.ArmourPolicy): stats, upkeep, lease, death / login / respawn / dimension
        com.newuniverse.nusmp.book.ArmourPolicySelfTests.register();                                              // 1.99.0: self-test magic.armour_policy
        com.newuniverse.nusmp.book.NoelleFormState.register();                                                    // 1.99.0: Noelle's forms (book.NoelleFormRules): buffs, limits, the Black Dragon exhaustion
        com.newuniverse.nusmp.book.NoelleFormsSelfTests.register();                                               // 1.99.0: self-test magic.noelle_forms
        com.newuniverse.nusmp.book.SpiritLooksSelfTests.register();                                               // 1.99.0 Great Spirits: self-test magic.spirit_looks
        com.newuniverse.nusmp.book.SpiritDiveBoot.init(modContainer);                                              // Spirit Dive remake: server config anime_multiverse/spiritdive-server.toml, Fuegoleon's arm events, self-tests magic.spirit_dive_looks / magic.fuegoleon_arm
        com.newuniverse.nusmp.star.StarBoot.init(modContainer);                                                   // Star nodes: server config anime_multiverse/star-server.toml, cleanup events, self-test magic.star_nodes
        com.newuniverse.nusmp.rebirth.RebirthBoot.init(modEventBus, modContainer);                                // Sigil of Rebirth + Sigil of the Second Book: items, server config anime_multiverse/rebirth-server.toml, cleanup events, self-test rebirth.rules (docs/rebirth.md)
        com.newuniverse.nusmp.vfx.StarV2SelfTests.register();                                                     // Star V2 look: self-test magic.star_nodes_look (shapes, quad caps, textures, options; pure, runs on the server)
        com.newuniverse.nusmp.vfx.SquareBugSelfTests.register();                                                  // 1.105.0: self-test vfx.square_bug
        com.newuniverse.nusmp.vfx.WindMcSelfTests.register();                                                     // Wind pixel look: self-test magic.wind_mc (shapes, quad caps, 32 textures, option, tint choice; pure, runs on the server)
        com.newuniverse.nusmp.vfx.WaterBcSelfTests.register();                                                    // Water hybrid look: self-test magic.water_bc (tiers, caps, assets, option, tint choice; pure, runs on the server)
        com.newuniverse.nusmp.vupgrade.UpgradeParticlesSelfTests.register();                                      // 1.110.0: self-test visual.upgrade_particles (the upgraded items spawn only the mod's own particles, the budget and the first-person size cap)
        com.newuniverse.nusmp.vfx.FireV2SelfTests.register();                                                     // Fire V2 look: self-test magic.fire_v2 (shapes, quad caps, textures, options, tint choice, reduced-flash rules; pure, runs on the server)
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.GrimoireBook::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.TimeBook::passiveTick);                    // 0.49: Time Magic's passive every tick               // 0.48: book upkeep without relying on skill ticks
        // 0.53: the hook point of the 37 attributes (passives, buffs that last, damage rewrites; see book.ext.AttributeEvents)
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.ext.AttributeEvents::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.ext.AttributeEvents::onDamaged);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.ext.AttributeEvents::onDeath);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.ext.AttributeEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.ext.AttributeEvents::onServerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.ext.AttributeEvents::onLogout);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.item.WeaponEngravings::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.item.EngravingLock::onAnvil);                    // engravings stay on their weapon: the anvil will not move them
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.item.EngravingLock::onGrindstone);               // ... and the grindstone will not strip them (setting engravingLock)
        com.newuniverse.nusmp.item.EngravingLockSelfTests.register();                                         // self-test engraving.lock
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.item.BossRelics::onIncomingDamage);              // 0.52: Shroud of Margins
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.item.MagebaneShieldArts::onIncomingDamage);     // the Magebane Shield: magic damage cut, Spellbreak Parry
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.item.BroochPinArts::onIncomingDamage);          // the Brooch Pin: Ruby Ward absorbs damage
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.aura.PlayerAuras::onLogout);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.aura.PlayerAuras::onStartTracking);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.entity.ZagredAttacks::onHeal);                 // 0.52: Overwrite's "No healing"              // 0.50: Tensura engravings on the weapons
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.TreeRestore::onServerTick);                // 0.48: World Tree trees taken back (saved)
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.antimagic.NihilityZone::onServerTick);          // 0.48: Black Meteorite's Nihility zones
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppingEvent e) -> com.newuniverse.nusmp.antimagic.NihilityZone.clear());
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.UnderworldMatter::onServerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.UnderworldMatter::onServerStopping);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) -> {
            if (e.getSource().getEntity() instanceof net.minecraft.server.level.ServerPlayer sp) com.newuniverse.nusmp.book.PaintingBook.breakCamouflage(sp);
        });
        // races: Tensura's race + this mod's buff (Devil is command only)
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.multiverse.RaceBuffs::onPlayerTick);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent e) -> com.newuniverse.nusmp.multiverse.RaceBuffs.reset(e.getEntity()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent e) -> com.newuniverse.nusmp.multiverse.RaceBuffs.reset(e.getEntity()));
        NeoForge.EVENT_BUS.addListener(LiarisFreeseSkill::onKill);
        NeoForge.EVENT_BUS.addListener(SkillEvolution::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(GrimoireAcceptance::onPlayerTick);
        // Summon Grimoire (base ability): floating book state
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.GrimoireSummon::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.GrimoireSummon::onDeath);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.GrimoireSummon::onLogout);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.GrimoireSummon::onDimension);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.GrimoireSummon::onStartTracking);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.blackclover.ModeArmor::onStartTracking);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.blackclover.ModeArmor::onLogin);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.blackclover.ModeArmor::onDeath);
        // Grimoire Slot (0.22): the bound book lives here, dormant at the hip
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.blackclover.GrimoireSlot::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.blackclover.GrimoireSlot::onLogout);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.blackclover.GrimoireSlot::onLogin);            // tells the client which slot mode the server runs
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.blackclover.GrimoireSlot::onRespawn);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.blackclover.GrimoireSlot::onDimension);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.blackclover.GrimoireSlot::onStartTracking);
        NeoForge.EVENT_BUS.addListener(GrimoireCommand::register);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.seal.SealColor::register);
        NeoForge.EVENT_BUS.addListener(VfxCommand::register);
        // Grimoire pages & Time magic engine
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.blackclover.TimeStop::onEntityTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.blackclover.TimeStop::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.blackclover.TimeStop::onAttack);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.blackclover.TimeStop::onUseItem);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.blackclover.TimeStop::onServerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.blackclover.TimedModifiers::onServerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.SpellRuntime::onServerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.GrimoireCastListeners::onPost);      // guide P2 #6: what follows a grimoire cast
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.SpellRuntime::onServerStopping);      // guide P1 #5: temp blocks restored, lists cleared
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.ForbiddenMagic::onServerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.ForbiddenMagic::onKill);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.item.MagicGear::onPlayerTick);
        // Spirit bond: what the spirit notices
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.SpiritBond::onDeath);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.SpiritBond::onHurt);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.SpiritBond::onBreak);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.SpiritBond::onPlace);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.SpiritBond::onUseFinish);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.SpiritBond::onDimension);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.SpiritBond::onWake);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.SpiritBond::onFish);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.SpiritBond::onTrade);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.SpiritBond::onTame);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.SpiritBond::onBreed);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.book.SpiritBond::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.item.MagicGear::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.item.MagicGear::onDeath);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.item.MagicGear::onChat);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.item.MagicGear::onPickup);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.blackclover.BlockHistory::onBreak);
        NeoForge.EVENT_BUS.addListener(com.newuniverse.nusmp.blackclover.BlockHistory::onExplode);
    }
}
