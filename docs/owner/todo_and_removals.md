# Owner lists (read this at the start of every new session or chat about skills)

## Removed / being reworked / to finish

- **Removed in 7.90.0 (owner, 2026-12-29: "remove the solo leveling aspect ... the point system"):** the dungeon System (window, floor quests, stat points, screens, keys). Last version with it: 7.89.0. Shadow Cores have no source any more; the owner may want one.
- **Removed (grimoire chat, owner 2026-12-28: "Scrap it completely"): the Mana Strike spell.** It is gone from every grimoire. Its page number stays as an empty hidden page so no saved slot or unlocked page moves.
- **Removed (grimoire chat, owner 2026-12-27: "But do fully remove them"): Tongue, Hair and Skin Magic.** Books, spells, ultimates, effects, icons, models, quests and advancements are gone. Only the empty names and book ids stay, so old worlds load: at login a Tongue or Skin book becomes Body, a Hair book Thread (cover, opened pages and mastery kept), and its owner gets a Sigil of Affinity to pick another magic for free.
- **Removed as a grimoire, back as crafted spells (same day): Reinforcement Magic.** Four pages crafted at a table (Iron, Magisteel, Adamantite, Hihi'irokane), each writes one buff spell into the player's own grimoire. A former Reinforcement book becomes Beast and its owner gets all four.
- **Removed (grimoire chat, owner 2026-12-28: "yes, remove magic, memory magic", "just remove illusion magic"): Memory and Illusion Magic.** No new books, tower or hall choices, quests or advancements, gone from the creative tab and the codex. At login a Memory book becomes Dream, an Illusion book Mirror (cover, opened pages and mastery kept) with a free Sigil of Affinity. Their code, models and textures are still in the jar, unused (can be deleted later if the owner wants the space).
- Folded in (6.24.1, owner asked): the Ultimate skill "Shishou, the Teacher" (`shishou`) is no longer handed out; its modes live in the Shinso System (Unique). The id stays registered so old saves load.
- Reworking (6.25.0, owner): The System Lady becomes the GOD-class Ultimate of the design (Authority bar, 9 modes, 10 passives, 7 screens); stage 1 (Authority, GOD class) is in, stages 2-5 follow.
- Reworking: quest-line and sigil bosses (too much EP, some too weak, magic does not match the boss, models below the new NPC quality); same model upgrade for every NPC.
- Being reworked: **New Order / Themis** (first slice in 7.24.0; the rest is in `new_order_rework_plan.md`). When every current Ultimate is fine-tuned: remind the owner of the My Hero Academia list in that file.
- To finish: skills of the other 15 gacha followers (only the Wavecaller Adept has skills); Sworn trust level and ultimates; boss bars and boss mechanics per character; clearer trident head on the Wavecaller Staff; grimoire "one magic for two players" lock (needs the tensura_awv_addon jar to confirm the blocker).

## Owner's request of 2026-12-16 (answers: removals yes for flat_parts_old, old sprites and 512px; artwork = owner gives references; order = quick fixes first)
1. Beast Will slot: accept any Beast core that gives passive skills; NOT the elemental, spirit, demon or Origin Beast Wills.
2. Shinso item: still gives the original ultimate skill; fold it into the sword's AI or the Shinso system. Fix the plaid Shinso icons. Explain the Japanese text on the Shinso sword. Long item text must scroll without an external mod (all weapons).
3. Moonblade Fencer: real Tensura subordinate system (right-click, inventory, skill menu), compatibility with the subordinates add-on (add-on = Tensura: Better Subordinates by TR-BeyondDev, notes in docs/research/better_subordinates.md; attach by extending Tensura's TensuraHumanoidEntity), passive resistances + unique extra skills for his class, hair layering fix, dual wield Waning Moonblade + Waxing Moonblade (own designs, icons), Better Combat attributes, look at Epic Fight code for optional integration without a dependency. Same for every NPC's weapon: special icons.
4. Unlimited Gacha: better UI, no clipping off screen, Genshin-style reveal animation, rarity stars, more than 16 NPCs with anime / Yu-Gi-Oh style cards, site-based passive toggle that reports mana density.
5. Shinso system: boot-up animation (like the Ascension loading pop-up), hover pop-out buttons, scroll wheel, System Lady comments + log + stats screen (Tensura stats, health, aura, spiritual energy, Minecraft stats), many more skills and evolutions, skills locked behind Potential Release; Potential Release only after full mastery of the Shinso system skill and it evolves the unique into an ultimate (System Lady) with everything stronger. Skills without a Tensura equivalent are made using Tensura / TR Nightmares as coding references.
6. Relic grades: use the EX Singularity look as the style, add the missing grades (e.g. triple-S between), animated styles, Singularity as top tier = same grade as the Shinso weapon.
7. Quest-line and sigil bosses rework + model upgrade for all NPCs; Tensura armour study; Blender rebuild of all armours with before/after.

## May remove, ask first (nothing is removed until the owner answers yes)
- **14 engravings that no item has** (asked 2026-12-28, open): Bankai, Soul Burial, Nen Vow, Gyo, Heavy Plate Discipline, Game the System, Zenkai, Ki Control, Stand Rush, Life Giver, Chakra Control, Substitution Jutsu, Armament Haki, Observation Haki. Their series (Bleach, Hunter x Hunter, Exiled Heavy Knight, Dragon Ball, JoJo, Naruto, One Piece) have no item in `relics/franchise_map.json`. They work, but only creative players can get them. Yes = 78 becomes 64.
- Skill audit 2026-12-22: see `docs/owner/skill_audit.md` (sections A and B). Proposals only; the owner decides item by item.
- `weapon_meshes/flat_parts_old/` (~42 MB raw): old weapon part files kept by the keep-the-old rule. Needs a yes.
- Old/legacy sprite folders (`textures/skill_old`, any `*_old`): needs a check that nothing still references them, then a yes.
- Lossy options (not done): 8-bit palette for weapon_vu textures, downscale 1024px weapon textures to 512px, lower ogg bitrate.

- **Add-on ideas (owner asked 2026-12-26; nothing moved before a yes).** The jar is about 497 MB of 500. (1) "Classic Looks" resource pack: the old looks of remade weapons and relics (`weapon_meshes/classic*`, `textures/entity/weapon/classic*`, `skill_old`), about 85 MB in the jar, drawn only when somebody turns on an old-look setting; the ridden Vassal Carriage uses `classic_relic/vassal_carriage` and stays. (2) My Hero Academia as its own add-on (owner's idea): New Order, One For All, Half-Cold Half-Hot; frees only about 1 MB, but lets it release on its own.

## Queued (owner, 2026-12-16)
- FULL UI REDESIGN: all screens and tabs of the mod get a higher-quality look (use Forge GUI art after the owner approves credits; a local research session will supply references). Not started.
- Admin tools for everything new (CLAUDE.md rule 23). Game rules: all `nusmp...` in `NUGameRules`, listed by `/multiverse rules`.
- 14 allies are drawn with the plain default skin since they became player-shaped (found 2026-12-24): village_elder, village_herbalist, village_broomwright, village_apprentice, village_akimo, village_elvira, village_samantha, village_domina, seabed_gifso, seabed_kahono, seabed_kianto, seabed_zio, seabed_citizen, genos. The eight village people have their own finished models in the jar (`arc_village_*`), Kahono and Kiato have approved looks (`bc_kahono`, `bc_kiato`). Needs the owner's yes on each look; the ids are listed in `PlayerModelSelfTests.WAITING_FOR_A_LOOK`.
- Some arc bosses (Royal Knights Examiner, Megicula, Zarick, ...; the self-test `bossdrops2.tables` lists them all) have no signature drop of their own and pay the default boss table. Needs item designs (found 2026-12-24).
- Anti-Magic: the eight older pages cost Aura, the seven added later (Dispelling Thrust, Black Sweep, Black Guard, Causality Break, Black Slash Barrage, Dweller Flight, Magic-Negating Barrier) cost magicules. Owner decides whether they move to Aura (found 2026-12-24).

## Owner's requests of 2026-12-26 (open)

- **Three difficulties instead of five:** Normal, Extra, then Hell or Heaven, each with upsides and downsides. Numbers proposed to the owner; not built before a yes.
- **One-dungeon redesign:** one road of 200 floors (no separate Holy and Abyssal roads), easy and hard paths, better loot on hard paths but penalties to go on. The single shared copy is done (7.50.0); the road itself is not.
- **Relic rooms replaced by the hall menu:** a chat line "Open Veldanava's menu" after the boss, every party member picks for themselves, picks are saved. The hall may also hold grimoires and relics, with other characters in the background and idle movement.
- **Witch bosses and Sea Temple people remade** (armour, magic, attacks, combat), and both dimensions raised to a top quality look.
- **Portals redone** (Witches' Forest, Sea Temple, dungeon): round, End portal mixed with Nether portal, no crafting. Picture first.
- **Own biomes** in the Overworld that hold those portals, like Tensura's; the forest around the labyrinth tree is the model for the witch forest.
- **Mana areas merged into one:** found 2026-12-26: `density/MagicDensity` (1 to 6, Gacha rarity cap) and `mana/ManaLaw.density` (1.0 to 3.0, spells and Djinn, with the regions of `grand_magic_zones/*.json`) do not know each other: the Mega-Dungeon is 6 for the Gacha and 1.0 for spells, the Witches' Forest dimension is 2 and 1.0. Proposed: one place value, tier = 1 + (density - 1) / 0.4, each side reads the higher of the two. Changes balance, so it waits for the owner's yes.
- **Every future dragon** (mob, boss, follower) uses Veldanava's dragon from `tools/veldanava_ui/hall/dragon.py` as its base; the hall is the quality standard for skill menus.

## Moved out of the main jar (owner, 2026-12-26: "Move old looks out")
The old weapon, relic and follower looks (every `classic*` folder of `weapon_meshes*` and `textures/entity/weapon`, and the followers' `first` folders) live in `src/classic` and are built as the optional add-on
`anime-classic-looks-<version>.jar` (7.54.0, `client/ClassicLooks.java`). Nothing is deleted. New old-look copies go there too, never into `src/main` (`ClassicLooksTest` fails the build otherwise); scripts in
`tools/blender` that still name the old folders wrote their copies long ago. 7.67.0: the old skill icons (`skill_old`, `skill/classic`, `skill/avatars_path/classic`), the old book covers (`grimoire_clover/old`), the old devil bodies (`classic_devil_canon`) and the first voice takes of Sinbad and Goku followed (8 MB).
7.82.0 (owner: "Do both"): the upgraded looks of 29 remade weapons (18 ids in `up`, 11 in `weapon_meshes_vu` / `weapon_vu`, 219 files) followed too: nothing drew them unless `vassalForms.classicKatanas` was on. The list is in `ClassicLooksTest`; tests open them with `ClassicFiles.at`.
The dark Djinn weapons, both Hellblaze looks, Kusanagi, Hammer of Thunderbolts, Demon Slayer, Starsplitter and Void Origin in the same folders are drawn today and stay.

## Player ideas (2026-12-27, not approved, nothing built)
- **Weak links first:** list the most famous Black Clover moves that still feel weak (damage, look, sound) and propose new numbers for the owner's yes. The 7.53 to 7.61 reworks changed the look only.
- **MHA quirks:** quirk sigils with a Veldanava-type menu; at 20,000 EP a choice "grimoire or quirk" (not a dice roll) with a game rule. Needs about six to eight quirks first; fits the separate MHA add-on.
