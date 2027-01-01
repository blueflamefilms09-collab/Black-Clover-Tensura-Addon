# Lane: Relics Redesigns and Upgrades (claude/lane-relics)

- 2026-12-24: brought in the hand-over (handoff/relics_redesigns, katanas, veilbow_brokenbond, OWNER_NOTES) from claude/lane-gacha-skills. Docs/art only. Nothing in the mod changed.
- Waiting for the owner: which katana is "the Shinso one" (leave `vassal_katana` and `shishou_form_katana` alone until answered), and what to do first.
- 2026-12-24: owner asked for one generator at the Void Origin katana's quality. `tools/weaponkit/` + `.claude/skills/weapon-look/`; 8 previews in `docs/owner/art/relics_samples/`. Not in the mod. Waiting for the owner's yes.
- Owner also wants armours at the avatar creator outfits' quality (recent weak ones upgraded). Not started.
- Owner's "why is the jar almost 500 MB?" passed to the main chat.
- 2026-12-24: owner likes katana, greatsword, spear, scythe samples. Axe blade fixed; bow redone without spikes (A clean, B one wing), waiting. Staff and dagger not judged yet.
- 2026-12-24: dagger approved. Staff: original head kept (sideways crescent, round moon, ring) on the new pole. Bow string side fixed (checked in the offline render, not in game). Bow A/B still open. Bows need pull1-3 meshes at port time.
- 2026-12-24: owner picked bow B. Draw stages pull1-3 built (preview). Better Combat files for the 7 melee samples already exist (ids unchanged). The mod has NO Epic Fight data; owner wants Epic Fight compatible: add data/anime_multiverse/capabilities/weapons/*.json at port time, after checking Epic Fight's format.
- 2026-12-24: owner corrected Epic Fight -> Better Combat (no Epic Fight work). 17 katana previews in docs/owner/art/relics_katanas (tools/weaponkit/katanas.py), waiting for owner's yes. Better Combat files already exist for all. Not redrawn: white tiger, siderite, void origin (own remakes), shishou_form + vassal_katana (Shinso question open).

## Changelog text: katanas (2026-12-24, owner: "Put the katanas in")
- REPLACED: models and skins of 15 katanas (Demon Slasher, Bloodbound, Miasma, Hakurou practice, Bokken, Carnage, Crimson Shogun, Shadowsteel, Corpse Eater, Ilmare, Dragon Tooth, Wavebreaker, Soul Eater, Sakura Stone, Wind King).
- KEPT: old meshes and skins in `classic_katana`, client setting `vassalForms.classicKatanas`. Ids, icons, Better Combat, engravings, balance unchanged.
- CHANGED: orientation rule, a katana now bends toward its spine. It only flags; vassal, kusanagi, hellblaze katanas still bend the old way.
- HELD: Kusanagi and Hellblaze (the game draws weapon_meshes/up, ask owner). Shishou and vassal katana (Shinso question).
- TESTS changed: ThinKatanas body-quad floor 500 -> 120; HeroKatanas no longer holds the three remade forms to the old design.
- COST: none new server side; same draw path, 260-680 quads per katana. No admin command (looks only).
- CAVEATS: not seen in a game; no [clientshot] scene yet.
- 2026-12-24: owner: katanas all looked the same; wants each unique, Demon Slayer style (bendy, chips). New sheet docs/owner/art/relics_katanas2, waiting for yes; then port 16 incl. Kusanagi + Hellblaze (owner: replace both; needs WeaponUpgrade skip unless classicKatanas, saya curve check) and fix katana tests.
- 2026-12-24 (later): owner: keep miasma (= "Yami's Katana" in lang) wavy, crimson shogun, bokken; rest went too far, stay near the originals. Demon Slasher must match Yami's katana one for one, nothing added (the approved weaponkit sample is superseded). Sheets: docs/owner/art/relics_katanas3 (ORIGINAL vs calmer; Demon Slasher A exact copy, B curve flipped). Waiting. The mod on this branch still has the first weaponkit versions: replace or revert before release.
- 2026-12-24 16:38: sheets docs/owner/art/relics_katanas4 (16, one visible difference each). Yami's katana and Demon Slasher: WAIT, owner will send a picture of Yami's katana. Miasma (lang 'Yami's Katana') shown unchanged.
- 2026-12-24 16:41: owner sent a picture of Yami's katana; Demon Slasher built from it (docs/owner/art/relics_katanas5). Owner asked to change sheet-4 #3 and #5: redone (relics_katanas6). All waiting for yes.
- 2026-12-24 16:44: owner: #11/#13/#14 (sheet 7) fine; every katana needs its own guard; particles must match each sword's element; sakura needs real blossoms. Done in docs/owner/art/relics_katanas9 (+ sheath preview in relics_katanas8: Demon Slasher sheathed on the hip when not held; not wired yet). Waiting for yes before the mod.

## 2026-12-24 16:50: owner said "put them all in"
- 17 katanas are now the weaponkit looks (own guard + element particles). NEW: every one has a hip sheath (client/KatanaSheathLayer, item/SheathSync; hotbar or main hand). REPLACED: 17 katana looks, Hellblaze's off-hand sheath. KEPT: all old looks via vassalForms.classicKatanas (no hip sheath then).
- Cost: server 9 slots per player twice a second, one small packet on change; client 2 draws per visible player within 32 blocks, under 1500 quads.
- Not seen in a game. No admin command needed beyond /give. Changelog line: "Katanas remade, each with its own guard and particles, and worn in a sheath on the hip."
- Owner: the carry look should apply to ALL weapons: preview in docs/owner/art/relics_carry first.
- Not done: void origin, vassal_katana, white tiger, siderite, shishou form have no sheath yet (their meshes were not remade here).
- 2026-12-24 16:55: carry/sheaths are KATANAS ONLY (owner); other weapons' carry waits until all redesigns are done. All 22 katanas have hip sheaths (tools/weaponkit/sheath_others.py for the five old looks). Owner: repetitive/useless relics may be merged, but propose a list first. Redesign batch 1 (five daggers, preview only): docs/owner/art/relics_daggers.
- 2026-12-24 17:00: daggers: disintegration and goblin fang approved; rimefang (no side spikes), unicorn (round blended horn) and many daggers (redone) waiting.
- 2026-12-24 17:20: owner approved all five daggers; they are in the mod with the approved Dagger of Betrayal. REPLACED: those six looks (tools/weaponkit/port_daggers.py). KEPT: the old ones in weapon_meshes/classic_relic (setting vassalForms.classicKatanas). The six are excluded from the dagger thickness rule (weapon_sizes.json), and the "at least N daggers" counts in the tests and self-test went down to match. Not seen in game. Changelog: "Six daggers have new looks."
- Katana server smoke test passed (88891d0c).
- Merge ideas sent to the owner (nothing merged until they name it): 1) direwolf_fang_spear + lizardman_scouts_spear (identical stats); 2) cairnbreaker_maul + golem_maul (two plain stone mauls; check roster/recipe drops); 3) emberwake_staff + cantors_cinderstaff (two fire staves, weaker case: different users). Saves well under 1 MB.
- 2026-12-24: owner: "merge spears and mauls". REPLACED: lizardman_scouts_spear -> direwolf_fang_spear, cairnbreaker_maul -> golem_maul (the old two stay registered for saves; not rolled, paid out or listed). Not merged: the two fire staves. Changelog: "Two duplicate weapons were merged into their twins."
- 2026-12-24: hammers preview (batch 2, not in the mod): docs/owner/art/relics_hammers. Waiting for the owner.
- 2026-12-24: owner approved all five hammer previews. In the mod: doom_hammer, vanguard_hammer, ignareths_forge_hammer (old looks in classic_relic). HELD: hammer_of_thunderbolts and starsplitter_hammer have animated upgrade meshes (weapon_meshes/up, weapon_meshes_vu) that the preview did not show; asked the owner.
- Note from the Gacha skills chat (hold audit on claude/lane-gacha-skills 154f649ea, offline measurements): upgraded-look weapons misplaced, some katanas bend toward the edge. My own check: the 17 remade katanas curve the right way; vassal_katana and void_origin_katana (looks unchanged) do not. Nothing changed for this.
- 2026-12-24: owner: 'add motion to new looks'. Thunderbolts and Starsplitter are in the mod: new hammer + the old moving pieces (tools/weaponkit/motion.py), with new small far-away meshes. Dropped: Thunderbolts' studs/rods/end plates, both old head shapes. classicKatanas shows their old PLAIN models. VuAssetsTest body floor for starsplitter 2500 -> 1300. Not seen in game (motion, veins, star map). Changelog: 'Five hammers have new looks.'

## All 359 remaining weapons, relics and hand items: previews (2026-12-25)

- The owner asked for all of them in one go. Every one has its own hand-written recipe in `tools/weaponkit/all_swords.py`, `all_poles.py`, `all_magic.py`, `all_items.py` (parts in `arms.py`). An automatic repaint was tried and dropped: it only roughened the old paint.
- Pictures: `docs/owner/art/relics_all/all_new.jpg` (all 359, numbered) and `before_after_1..6.jpg` (what the game shows now next to the new look, same numbers).
- Run: `python -B tools/weaponkit/all_run.py <model dir> <out dir> --final` (about 20 s); `--ids=a,b` for a quick look. 359 of 359 drawn, at most 1500 quads each (cap in `kit.py`).
- PREVIEW ONLY: nothing in the mod changed. Not seen in a game; motion, hold and bow draw states are not made yet.
- Old parts left out on purpose, waiting for the owner's yes: the 23 trophies' crystal (now a block figure of each boss), the face on the Aegis of the Abyss, the Diamond emblem on the Bastion Aegis and the Monolith Shield, the smooth surface of the cores (now pixelled).
- To port after the yes: keep the old looks behind the classic setting, bow and crossbow pull states, moving parts, the hold tables, tests, smoke.

## 2026-12-25: all 359 redesigns are in the mod (owner: 'Put all 359 in')
- Port: `python -B tools/weaponkit/port_all.py` (14 s, safe to run again; `--ids=a,b`). New meshes and skins replace the plain files; the look the game had goes to `weapon_meshes/classic_relic` and `textures/entity/weapon/classic_relic`. The list `assets/anime_multiverse/remade_weapons.txt` makes the items that also have an `up` or `vu` upgrade (29) draw the new mesh (`client/RemadeLooks`). `vassalForms.classicKatanas = true` shows every old look again.
- Moving: 250 have turning pieces, 5 whips keep their swing rig, the drill lance its drill. Bows and crossbows: 60 draw states (string, limbs, arrow or bolt).
- NEW: `RemadeLooks`, `RemadeWeaponsTest`, the client scene `[shot-relics]`. REPLACED: the 359 looks. KEPT: ids, stats, grips by the hand, Better Combat files, particles, icons, old looks.
- Fixed on the way: Thunderbolts' moving pieces (24 December) were never drawn, the switch in `WeaponUpgrade` was the wrong way round. Twelve small blades are built thicker and wider than their preview, as a thin blade is a line in the hand. The Vassal Carriage you RIDE keeps its old model (its seats and wheels were made for it); only the hand item is new.
- Cost: at most 1500 quads per item, no new packets, no server work, one hash lookup per draw. Jar: 5 MB more (485.8 to 490.8 MB on this branch, so about 475 MB on top of 7.41.0).
- Left out of the old looks, owner said yes: the trophies' crystal, the face on the Aegis of the Abyss, the diamond on the Bastion Aegis and the Monolith Shield, the smooth cores.
- Tests changed because they measured the old meshes: quad format and count floors (cores, trophies, greed, bat, storm staff, zephyr, shishou, wave 71 and 78, Belial), bow length limit 1.40 -> 1.45, the 12 small blades are checked on their one mesh, Thunderbolts left out of the 1024 skin checks.
- Changelog text: 'All 359 remaining weapons, relics and hand items have new hand-built looks with moving parts; the old looks are one setting away.'
- Fixed, older than this lane: Dark Master Staff, Death Gaze, Elder's Spear, Nameless Sceptre and Loki's Scepter were never on the renderer's list, so they were invisible in the hand (seen in the first client run). The scene `[shot-relics]` now also logs every item of the mod that has a 3D model and nobody to draw it.
- `tools/relics/display_presets.py --apply` was NOT used for the 359: it would also rewrite hand-tuned shields; the new meshes keep the old lengths, so the old first-person presets stay.
- Checked in the real client (`docs/previews/ingame/relics/`): every one of the 355 items draws, 3 bows drawn (arrow forward), 35 held by armour stands, 1 shield raised. The 4 other ids are form meshes, not items. Not seen: crossbow reload, movement, multiplayer, the old looks behind the setting.
- Open, older than this lane: loaded crossbows stand upright in first person (limbs vertical; the old meshes had the same axis). The 40 pieces of the ten magic knight robes have a builtin/entity item model and no item renderer (the scene logs INVISIBLE), so in the hand, dropped or framed they probably do not show; armour, not touched here.
- The server self-test `hero.weapon.bow` ("the line of a shot does not find the husk") fails now and then, here and on other branches; it passed on b52fed91 with the same bow code.
- `[unit]` in a commit message runs the whole `gradlew build` without a release (clientshot.yml).

## 2026-12-25: crossbows lie flat (owner: 'Lay crossbows flat')
- Bianca, Bolt Thrower, Crossbow of Swift Death, Dawnpiercer, Hyperborean, Needler and Warlute are held like vanilla's crossbow: limbs level, bolt on top, tip forward. Only the four hand rotations of their item models changed (marked `nusmp_display_preset: manual`), so it counts for the old looks too. Bows unchanged. No cost.
- `BowDisplayGuardTest`: the old rule "no crossbow is tipped" became "every crossbow lies flat"; other ranged weapons keep the old rule. Client scene: `[shot-crossbows]`.
- Fixed: Bianca and the Hyperborean Crossbow drew their OLD pull / loaded skins on the new mesh (half an arm missing, wrong colours). Those 16 skins now sit in `classic_relic/` and are used by the old look; `RemadeWeaponsTest` guards it.
- Changelog text: 'Crossbows are now held flat, bolt on top, like a real crossbow.'
- `gacha/FollowerFlavour.java` (owner asked, outside this lane): `Map.<String, Lines>ofEntries` / `Map.<String, Perk>ofEntries` instead of guessed types, because javac failed on it at random in one CI run ("inference variable K#1 has incompatible bounds"). Text and behaviour unchanged.
- `hero.weapon.bow` self-test (failed on and off on this lane only): a new body's head is turned 0 to 6 degrees at random and the aim follows the head. Fix taken line for line from the main version (`SelfTests.player` / `standIn` look straight ahead, `BowSelfTest` says what it sees), so the merge is clean. The bow itself was fine.

## 2026-12-26: crossbows look weird (owner), previews of a rebuild
- PREVIEW ONLY, waiting for the owner's yes: `tools/weaponkit/crossbows.py`, picture `docs/owner/art/relics_crossbows/before_after.jpg`. All seven are cube-built like Minecraft's own (stock, trigger, bolt rail, arms, string to the lock), 262 to 364 quads. Same length and hand hold. Left out: the floating sparks, most spikes, the Warlute's two side hooks.
- To port after the yes: put its `R` into `all_run.RS`, run `port_all.py --ids=...` for the seven, look at the draw states in `[shot-crossbows]`.
- NEW client scene `[shot-stands]`: every remade weapon (big batch + katanas, daggers, hammers) held by four armour stands; pictures only in the run's `client-shots` artifact.
- 2026-12-26 (later): owner: fronts are good, the back halves were all alike except the Warlute; fix that, then put them in. Every crossbow now has its own grip and back end, and all seven are IN THE MOD with their draw states (at most 492 quads). REPLACED: the 25 December crossbow look. KEPT: the old looks (classic_relic), ids, stats, hand rotations, Better Combat files.
- Changelog text: 'The seven crossbows are rebuilt as real crossbows, each with its own body.'
- Seen in the real client and fixed: the string of Bianca, Needler and the Warlute floated over the arm tips; it is tied to them now. clientshot.yml: scenes without hero pictures no longer rewrite hero_log.txt.

## 2026-12-26: Black Clover weapons back to their originals, six swords redrawn (preview)
- Owner: every Black Clover weapon goes back to its original look; artwork for the demon swords follows from the owner. IN THE MOD: both demon swords, Licht's two, Elsdocia (the owner's "Escarosa"; also its legacy form), Wizard King's Vow, Apprentice's Training Sword, Magic Emperor's Black Halberd, Crimson Lion's Flame Lance, Silver Eagle's Galewing Bow, Magna's Soul Bat, Valkyrie Drill Lance, Spirit of Zephyr, Spirit of Boreas. Files taken from the commit before the redesign; ids off `remade_weapons.txt` (344 left); `port_all.ORIGINAL` keeps a full port from replacing them.
- KEPT new: the Demon-Slasher and Yami's katana (both approved).
- PREVIEW ONLY: `tools/weaponkit/swords_ref.py`, `docs/owner/art/relics_swords_ref/before_after.jpg`. Greed and Envy after Berserk of Gluttony (berserkofgluttony.fandom.com, English), Ea after Fate (typemoon.fandom.com, English). Deliverance, Flamecutter and the Delver's Longsword have no anime source: they follow their item text.
- NEXT (owner): redo 157 (a real mace), 155, 161 to 176, sizes after the lore and the owner's relic pictures (zip not in this session or the repo), chains and balls that hang and swing.
- Changelog text: 'Black Clover weapons have their original looks back.'

### Black Clover weapons after the anime (2026-12-26, PREVIEW ONLY, waits for the owner's yes)
- Sheets: `docs/owner/art/relics_black_clover/black_clover_1.jpg`, `_2.jpg` (made by `tools/weaponkit/clover_sheet.py`; recipes `clover.py`, clover repair `clover_fix.py`). Python-built meshes, not Blender.
- Valkyrie Drill Lance: untouched. Elsdocia (both looks): only the clover is replaced, blade and hilt stay.
- Source, English Black Clover wiki (anime screenshots, study only, not committed): Demon-Destroyer, Demon-Dweller, Licht's pair, Elsdocia, Spirit of Zephyr, Spirit of Euros. Text only: Magna's bat.
- No wiki picture found, drawn from the squad themes: Wizard King's Vow, Crimson Lion's Flame Lance, Silver Eagle's Galewing Bow, Magic Emperor's Black Halberd, Apprentice's Training Sword.
- Canon question for the owner: in the anime Spirit of Boreas is a HALBERD and the wind bow is Spirit of Euros. The mod's Boreas stays a bow for now, drawn after Euros.
- Black Sword Greed: the approved-in-shape new model, now purple again; also waits for a yes.

### Seven relics remade in Blender (2026-12-26, PREVIEW ONLY, waits for the owner's yes)
- `docs/owner/art/relics_seven/seven_relics.jpg`, `hourglass.gif`. Models: `tools/blender/relic_redo.py` (Blender, bpy). Pictures: `tools/weaponkit/relic_sheet.py`.
- Left out of the old looks: the fan's rim spikes; the book's plain worn leather; the viola's silver hook and long light swirls (now two small spirits); the lantern's plain orb (now a wisp with a face).
- Port still needs: the hand poses in `SIZE` as the item models' display entries, and for the hourglass a small client animation (sand slices, stream, 180 degree flip about the hand; parts are named in the mesh file). `pane` quads are light only, so the glass is see-through.

### PORTED on the owner's "Put them all in" (2026-12-26)
- In the mod now: 12 Black Clover weapons (`port_all.py`, recipes `clover.py`), purple Black Sword Greed, the seven Blender relics and both Elsdocias with the right clover (`port_blender.py`). Old looks in `classic_relic`, shown by `vassalForms.classicKatanas`. Remade list: 358 ids.
- Elsdocia: the game drew the older upgraded mesh (`weapon_meshes_vu`), not the one shown to the owner; it is on the remade list now, so the approved one is drawn. The upgraded files stay.
- New mesh lines: `fpgrip x y z` (the point held in first person, `GripState.firstPerson`; lantern, viola, hourglass) and `sand <slices> <first height> <slice height> <run> <flip>` (`client/HourglassSand`, `visual/SandClock`).
- Hourglass cost: about 370 quads in two draw passes, client only, no allocation per frame, no packets.
- Vassal Book: its forms share its hand pose, so it leans 60 degrees and keeps the old scale; `hold_audit.py` is clean.
- Tests changed: RemadeWeaponsTest also reads Blender (`qn`) meshes with their own budget of 2800 quads; the quad counts asked of the soul bat and the two wind spirits are those of the new look.
- No commands added: `/give` and the existing setting are enough to test a look.

### Passed on by the gacha follower skills chat (2026-12-26; second hand, confirm with the owner before starting)
- The effects of relics, weapon attacks and their abilities should reach the quality of the new follower attacks, close to each effect's original design, old looks behind a setting. Time Magic stays off limits in this lane.
- Look: branch `claude/lane-gacha-skills`, `docs/owner/art/follower_rework/v3/magic/`. Disliked: blocky, copy-paste pictures. Liked: slow build-ups piece by piece, a real outcome, things in the right place. Do not copy its classes here; they come with that lane's release.
- Seen in the real client (run 51978425368, unit + smoke green): `docs/owner/art/relics_seven/in_game.jpg`. The fan is .52 in first person. Elsdocia has its own quad limit in RemadeWeaponsTest (4277 now, 9235 drawn before).
- Size: this port adds about 3.4 MB compressed; last measured jar 490.8 MB, so about 494 of 500. Free space losslessly before the maces and chain weapons.

### PREVIEW: Spirit of Boreas as the anime's halberd (owner: "it has to match the anime", 2026-12-26)
- Source: English Black Clover wiki, Spirit of Boreas (chapter 276, episode 172: "shapes a halberd out of condensed wind") and its anime picture. Recipe `clover.boreas`, sheet `boreas_sheet.py`, picture `docs/owner/art/relics_black_clover/spirit_of_boreas_halberd.jpg`; built in Python, not Blender.
- PORTED on the owner's "Halberd in, bow as Euros" and "make it bigger": details in `docs/magic/spirit_blades.md` (top). About 3.5 blocks long in the hand.
- NEW: item `spirit_of_euros` (the bow, unchanged), class `BoreasHalberdItem`, Better Combat file, icon. REPLACED: what `spirit_of_boreas` is (bow -> halberd; bows of that name in old worlds become halberds, the owner knows). KEPT: the spell pages of the same name, Zephyr.
- `port_all.py`: `LIKE` = a new kind of weapon is placed like another one. The remade list still has 356 ids (euros instead of boreas).
- Test it: `/give @s anime_multiverse:spirit_of_boreas`, `/give @s anime_multiverse:spirit_of_euros`. No advancement: the three wind weapons are creative-only (SpiritBladesAssetsTest forbids data files that name them).
- Changelog text: 'Spirit of Boreas is a giant wind halberd like in the anime (10 damage, slow, long reach, two hands). The old bow is now its own weapon, Spirit of Euros.'

### NEW: pull the open grimoire closer or push it away (owner: "add a way for players to pull and push back how close or how far the grimoire is from their camera")
- Hold `=` (closer) or `-` (further) while your grimoire is open in first person; rebind under Controls > Multiverse of Anime. 60 % to 300 %, shown over the hotbar, remembered in `anime_multiverse/grimoire-client.toml` (`visual.grimoireDistance`, 1.0 = the old place).
- The book stays at the same spot of the screen. Client only, no packet; two key checks per tick, one file write when the key is let go. Other players see no difference. Files: `client/grimoire/GrimoireDistance.java`, `GrimoireFloatClient`, `GrimoireCarry.nudge`. Pushed far away the book can go into a wall in front of you.
- Changelog text: 'Hold = or - to pull your open grimoire closer or push it further away.'

### FIX: opened grimoires were half size (owner, 2026-12-26: "they are tiny, fix them back to the normal size")
- Merged the main branch (7.56.0) into this lane for it. Cause: `visual.openGrimoireSize`, default 0.5 since the clover grimoires (slice 3 of the grimoire lane).
- REPLACED: by `visual.grimoireOpenSize` (0.25 to 1.5, default 1.0 = the size of the original grimoires). A new name on purpose: the old one is saved as 0.5 in every player's file. Third person: as tall as the original open book, its pages somewhat wider.
- KEPT: the book at the hip (0.84, never changed), Julius's drum, the new books' look. Same quads as before, client only.
- Changelog text: 'Opened grimoires are back at their normal size (they were drawn at half size).'

### PORTED: Buster Sword (owner: "needs a little fine tuning and redoing")
- `tools/weaponkit/swords_ref.py`, `buster` (python-built mesh, not Blender), 686 quads, in the mod since the owner's "Put Buster Sword in". REPLACED: only the first remake's mesh and skin; the original stays in the Classic Looks add-on. Changelog text: 'The Buster Sword looks like the real one.' After Final Fantasy VII: slanted chisel point, bevelled bright edge, bolted guard, two materia in real holes, long red grip. Same size and grip as now. Picture: `docs/previews/relics/buster_sword_new.jpg`.
- Spirit of Boreas: in first person the whole head is on the screen now (an `fpgrip` line in its mesh, `FP` in port_all.py; a display translation does nothing here, the game pins the grip to the hand).

### PORTED: ten hammers and maces (owner: "start on the maces without the zip", "internet search like Skyrim mods")
- `tools/weaponkit/maces.py` (python-built meshes, not Blender), numbers 155, 157, 161 to 168. In the mod since the owner's yes (2026-12-27), 155 turned so the flat face strikes. REPLACED: only the earlier remakes' meshes and skins; the originals stay in the Classic Looks add-on. Changelog text: 'Ten hammers and maces have new models at the size of their stories.' Pictures: `docs/owner/art/relics_hammers/maces_new.jpg`, `maces_in_hand.jpg`. At most 1150 quads each.
- Shapes studied from the Elder Scrolls wiki's pictures of the Skyrim maces and warhammers and the God of War wiki's Mjolnir (study only, not committed). No picture of the Vassal Hammer was found, so 168 follows its original here.
- Sizes, approved: `LORE` in the file (157 1.6 -> 1.1 blocks, 161 1.9 -> 1.0, 163 1.6 -> 2.4, 164 1.5 -> 1.9, the rest about as now). Looks only: reach and damage do not change.
- The clock hands of 166 turn. First person: `tools/weaponkit/first_person_fit.py` finds the hold point (`FP` in port_all.py) that keeps a wide head on the screen; Mjolnir is .56 there (was .675). Tested by GripTableTest. Better Combat files unchanged.
- Game pictures: the Starsplitter still showed its older look, because the game draws its animated Genesis mesh (weapon_meshes_vu) first. `tools/weaponkit/motion_star.py` puts the new hammer on that mesh and keeps the meteors, star map, gravity ring, sparks and chain (grown 1.72 times with the head). VuMesh and WeaponGrip.forVu now read `fpgrip` too. Run motion_star.py after every port of 163. Worst case: 554 quads where the old body had 516; no new entities or packets.
- Still open: 169 to 174 and 176 (chains and a ball that hang and swing).

### PORTED 2026-12-28 (owner: "Put all seven in"): 169 to 174 and 176 (owner: "One 169 all the way through literally 176", "the ball actually like hanging")
- `tools/weaponkit/maces2.py` (python-built meshes, not Blender); pictures `docs/owner/art/relics_hammers/chain_new.jpg`, `chain_in_hand.jpg`, `rems_ball_swing.jpg`. REPLACED: only the looks; the old ones stay behind vassalForms.classicKatanas (classic_relic). Reach, damage and ids do not change. 175 Magna's Soul Bat is Black Clover and stays out.
- Rem's ball follows the anime clip on the Re:Zero wiki (study only, not committed). No picture was found for the Lightworker's Scepter, Demon Shovel and Club of Rot: they follow the mod's own old looks.
- `client/motion/HangMath.java`: gravity, links that keep their length, a heavy ball. SwingRuntime uses it for a mesh whose rig has a `hang <ball x y z> <weight>` line (SwingRig.addHang); so far only rems_morning_star has it (`HANG` in port_all.py, no longer in motion_specs.json). The old `SwingMath` springs have no gravity. Worst case per weapon and frame: 4 substeps x 11 passes x 6 links, no allocation; it is meant to run under SwingRuntime's caps (48 holders, 24 blocks). The ball passes through the ground, the arm and the haft (no collision).
- First person: `FP` in port_all.py and new first-person scales / rotations in models/item (the tray level, the flail's haft pointing in from the right so that the ball hangs clear). The chain is modelled the way it hangs in the vanilla hand (`DOWN`), for menus and frames. ClientShot takes eight pictures of one swing (relics_used_rems_morning_star_swing0-7).
- Film: `maces.py <dir> x.png rems_morning_star --next --hand`, then `hang_strip.py` (its class path needs HangMath, SwingMath and `Strip.java`).

### PORTED 2026-12-28 (owner: "Put all twelve in"): 177, 182, 184 to 190, 192, 193, 195 (owner: "start on the next weapons while we wait")
- `tools/weaponkit/poles2.py` (python-built meshes, not Blender); pictures `docs/owner/art/relics_hammers/spears_new.jpg`, `spears_in_hand.jpg`. At most 731 quads, no new entities, packets or draw states. REPLACED: only the looks; the old ones stay behind vassalForms.classicKatanas (classic_relic). Reach, damage and ids do not change. Gae Bolg is in remade_weapons.txt, so its old animated Genesis mesh is skipped as before. Sizes: 2.0 to 2.6 blocks (most are 3.2 now), the stick 1.0.
- Left alone: Black Clover 178 to 181 and 183, the Magic Tool Spear 191 (owner: "looks good"), the Valkyrie Drill Lance 194.
- Sources: Gae Bolg is made of a sea monster's bones and barbed (Irish myth, Wikipedia and luminarium.org; the Fate design was not looked up), Gungnir has runes on its point (norse-mythology.org, Wikipedia). The others follow the mod's own item texts and old looks.
- First person: `FP` in port_all.py and new first-person scales in models/item, chosen so that every head is on a 16:9 screen (GripTableTest). ClientShot holds the twelve first; the ten hammers left its list (already seen).

### PORTED 2026-12-28 (owner: "Put the fifteen in"): 196 to 198, 200 to 207, 211 to 214
- Looks only (damage, reach, ids unchanged). Old looks behind `vassalForms.classicKatanas` / Classic Looks. Efreeti's Kusarigama's chain and coal hang and swing (HangMath): NEW.
- Scythes have their own first-person angle (the left hand JSON is y 180 minus the right, so the blade points inward).
- Cost: at most 1381 quads a mesh, no server work; one hang rig per visible kusarigama (same as Rem's).
- Tested on eacc91bbd: server smoke and client screenshot runs passed; all fifteen seen in first person, the chain hangs and swings in third. Not tested: left hand in game, multiplayer, attack swings.
- History of the preview below.
- `tools/weaponkit/poles3.py` (python-built, not Blender); pictures `relics_hammers/poles3_new.jpg`, `poles3_in_hand.jpg`. At most 1381 quads. Not in the game. Left alone: 199, 208 (Black Clover), 209, 210 (Calamity and Belial scythes: 210 is Djinn; 209 the owner liked as the scythe sample).
- REDRAWN 2026-12-28 (owner: "the halberd ones need to actually have a halberd design", same for glaives; scythes "bent ... and twisted way too much"; hilts good): 196, 200, 201 on one real halberd head; 197, 202, 204 real glaive blades; 211 to 214 one smooth scythe arc. 198, 203, 205, 206, 207 unchanged (owner liked them).
- Efreeti's Kusarigama has a separate-link chain with a hang rig (w.rig), add it to HANG when porting.

### PREVIEW 2026-12-28 (owner: "start on the next weapons"), waiting for the owner's yes: 215 to 222, whips and chains
- `tools/weaponkit/poles4.py` (python-built, not Blender); pictures `relics_hammers/whips_new.jpg`, `whips_in_hand.jpg`. At most 1500 quads. Not in the game.
- To port: the chain / lash rigs (port_all RIG: vassal_chain, vassal_whip, starlight_whip, anheteps_sunscourge; its sunscourge now has three strands).

### PORTED 2026-12-28 (owner: "Put the eight in"): whips and chains 215 to 222
- Replaced looks (old ones stay under Classic Looks): junglethorn_whip, vassal_whip, viper_whip, anheteps_sunscourge, brokenbond, starlight_whip, vassal_chain, white_whip_of_welting.
- Swing rigs rebuilt for vassal_chain (15 links), vassal_whip, starlight_whip, anheteps_sunscourge. build_swing.py: a rigid part named with a number ("bob3") stays in one piece.
- The floating sparks / leaves / drops the old looks had are not on the new ones (they were not in the preview). Abilities unchanged. Forms of the Vassal chain and whip unchanged.
- Tested on 5bd714b59: 649 local tests, server smoke green, client pictures (`relics_hammers/whips_ingame.jpg`): all eight in first person, the four rigged ones bend through a swing. Not seen: left hand, multiplayer.

### ASKED 2026-12-28: abilities (owner)
- "the abilities do need to be of high quality for the weapons on the par with ... the newer skill designs" and "remake their abilities to actually match either the anime ... manga ... webtoon ... or D&D weapon or whatever they're from."
- State: relic abilities are mostly shared templates (Wave71Acts.execute / volley / brand ...) drawn with FxRelic rings and bursts. The bar is the baked follower effects (tools/followers/bake_fx.py, FollowerFx).
- Order: a table (weapon, source, moves, numbers) first; the owner's yes; then build behind a setting that keeps the old effects. Time Magic off limits.

### PAUSED 2026-12-27 (owner's word, passed on by the main chat)
- Done: everything above marked as ported, up to the ten hammers and maces (server smoke green on 5c9737363).
- Half done: 169 to 174 and 176 are previews waiting for the owner's yes; HangMath is written and tested but nothing calls it.
- Next: send the owner the game pictures of 162 to 167 (run 52146587976, artifact client-shots, relics_used_<id>_1/2/3.png; look at each first), then port the seven after the yes.
- Resumed the same day on the owner's word ("keep going"). Run 52146587976 had hung in GitHub's checkout for an hour; started again.

### PREVIEW 2026-12-28 (owner: "Preview the shields"), waiting for the owner's yes: 243 to 256, shields
- Recipes: `tools/weaponkit/shields.py` (look: `maces.py <dir> <png> --shields [--hand]`). Pictures: `docs/owner/art/relics_hammers/shields_new.jpg`, `shields_in_hand.jpg`.
- Each is a curved face with a raised rim, straps and a grip behind, the old original's picture built on the front. 256 stays a hand mirror (glass both sides); only its base model, the other mirror forms keep their look.
- Sizes now 1.1 to 1.7 blocks (before 0.8 to 2.2). 249 is still Zelda's shield design, as the old one was.
- Nothing is in the mod. Not checked: first person, blocking pose, in game. Built by the Python weaponkit, not Blender or Blockbench.

## PORTED 2026-12-28: shields 243-255 (owner: "Put the shields in")
- **REPLACED:** 14 shield looks. Flat faces on the round and odd shapes (244, 245, 250, 252, 254, 255, 256 mirror); kites and heaters keep their curve.
- **REPLACED:** the shield hold now uses Minecraft 1.21.1's real shield.json / shield_blocking.json numbers (the old ones were labelled vanilla but were not; the first-person shield sat on the camera).
- **NEW:** Black Sword Greed (shield form) is held and raised as a shield (`ShieldSet.BOUND`, owner only, as before).
- **KEPT:** old looks behind Classic Looks; the vassal mirror stays a hand mirror.
- **NOT DONE:** the Legendary Shield's ten other forms (`legendary_shield__*`, `legendary_shield_curse`) still have their old looks.
- Test it: commit token `[shot-shields]`. No new admin command.

## PORTED 2026-12-28: shield backs (owner: "the backs of the shields can have different designs ... don't all need to have the straps", then "Put the backs in")
- **REPLACED:** each of the 13 shields has its own back and a grip that fits it.
- **CHANGED:** arm straps only on Bastion Aegis, Hero's Shield, Hylian Hero's Shield and Magebane (`ShieldStraps.wornBy`). The Legendary Shield's other forms keep theirs; Classic Looks draws straps as before.
- **Seen in the game** (first push, before the backs): `docs/owner/art/relics_hammers/shields_game.jpg`, all 13 sit right.
- **Not ours:** the server smoke test fails `selftest-puzzle.ice_path` (also on `claude/lane-grimoires`, runs 52221012688 and 52221849137).
- **Backs seen in the game:** `docs/owner/art/relics_hammers/shields_game_backs.jpg` (run 52223562927). Server test 52223562972: every shield self-test passes, only `puzzle.ice_path` fails.
- **Looks weak:** Celestial Support barely shows in first person (its wide wings make the fit small). FIXED (owner: "Narrow the wings"): `docs/owner/art/relics_hammers/celestial_wings.jpg`.

## 2026-12-28: main line merged in (owner: "Continue with relics"), wings seen in the game (`docs/owner/art/relics_hammers/celestial_wings_game.jpg`)

## 2026-12-28: bow shapes PREVIEW (waiting for the owner's yes, nothing in the mod)
- `tools/weaponkit/bows.py`, picture `docs/owner/art/relics_hammers/bows_new.jpg` (NOW next to NEW). 12 bows, each its own shape; particles kept by element; the Reaver's scissors kept.
- Not touched (Black Clover): Silver Eagle's Galewing Bow, Spirit of Euros. Legendary Bow and its curse form share one frame on purpose.
- To port after a yes: add `bows` to `port_all.py`, check the three draw stages (`_pull1..3`).

## PORTED 2026-12-28: the 12 bows (owner: "Put the bows in")
- `port_all.py` takes `bows.R`; draw poses in `docs/owner/art/relics_hammers/bows_drawn.jpg`. Greed bow and Nightfall's Reach have no pull poses, as before.
- Classic Looks still shows the ORIGINAL bows; the first redesign is only in git history.
- In-game pictures: ClientShot scene `bows` (token [shot-bows]), `docs/previews/ingame/relics/relics_bow_*`.
- Seen in the game: `docs/owner/art/relics_hammers/bows_game.jpg` (server test 52247111559 passed, 1202 ok). Fixed: the Veilbow (GachaBowItem) never showed its draw meshes. Third person front shows a drawn bow edge-on, as vanilla does.
- PREVIEW (not in the mod): 13 staffs with a shape each, `tools/weaponkit/staffs.py`, picture `docs/owner/art/relics_hammers/staffs_new.jpg`. Waiting for the owner's yes. The other 24 staffs and wands keep their current look (Staff of Moonlight untouched).
- Staff preview round 2 (owner's notes, 2026-12-28): `docs/owner/art/relics_hammers/staffs_round2.jpg`. Cinder and Emberwake are a middle of old and new; Dark Master new cane + old crystal/shards + skulls; Apprentice tidied; Magi from the anime (A Aladdin's, B headmaster Mogamett's; magi.fandom.com pictures, study only, not committed); Paradox more staff-like; Greed another take, no spear; Catstaff old minus tail; Sovereign old bottom + 3D skull; Stormcaller after D&D's staff of thunder and lightning (forgottenrealms.fandom.com). Birch, Oak, Wisp unchanged from round 1. NOT in the mod. If Magi changes, its item text (violet shaft, floating crystal) needs rewriting.
- Owner picked Magi A (Aladdin's staff) and sent two pictures: A1 forked knot over a rope twist (magi_a), A2 winged head over a twist (magi_a2). Waiting for A1/A2. Reference art is not committed.
- PORTED 2026-12-28 (owner: "Use A2, put all in"): 13 staffs from `tools/weaponkit/staffs.py`. Staff of the Magi = magi_a2 (winged head, A1's wood colour, item text rewritten; a few gold lights and a faint gold mark for the set's glow rule). magi_a (forked knot) and magi_b stay in the file, not used. Classic Looks shows the ORIGINAL looks; the replaced shapes are only in git history. Screenshot scene `staffs` / [shot-staffs].
- Game pictures 2026-12-28 (docs/previews/ingame/relics/relics_staff_*): all 13 draw. Open: first person cuts most heads off at the right edge (sceptre skull not visible); Staff of the Magi icon is still the old purple sprite. Asked the owner.
- 2026-12-28 (owner: "Fix view and icon"): 12 staffs got an fpgrip (first_person_fit.py; 4 of them drawn at 0.56), Staff of the Magi got a winged 16x16 icon (tools/weaponkit/magi_icon.py); the old icon is kept as docs/owner/art/relics_hammers/magi_icon_old.png (Classic Looks cannot swap icons). Known tool problem, not fixed: a second port_all run on a ported item resizes it (all_run.mesh_of does not see src/classic).
- 2026-12-28: checked in game (run for d75368a2b): all staff tops on screen in first person, sizes as ported, new Magi icon.

## Staff abilities (built from staff_abilities_table.md, owner chose "Build it with Aladdin")

- **New:** package `staffs/` (moves, rules, config, effects, admin command, self-test `staffs.moves`), effect shape `STAFF_MOVE` + `vfx/client/layer/StaffLayer`, 16 synthesised sounds (`tools/gen_staff_sounds.py`), blocky 3D skulls, ghost cat and fire palms (`SolidParts`), advancements `bosses/soul_thrown`, `bosses/grave_call`, `relics/magi_staff`, `StaffRulesTest`, screenshot scene `[shot-staffmoves]`.
- **Replaced (while the switch is on):** Staff of the Magi's Retributive Strike / Spell Turning / Arcane Tempest by Har-Har Rasas / Borg / Har-Har Infigar (same keys, damage, cooldown, cost, uses; the strike's weakness is now 4 s of fire). The sparks of the birch wand and oak staff are drawn anew.
- **Kept:** every other move and number. Paradox, Catstaff, Apprentice and the Greed staff keep their old effects and get the new shape on top. Stormcaller untouched.
- **Setting:** `anime_multiverse/staffs-server.toml`, `newMoves` (true). false = old behaviour; the Magi card and move names stay Aladdin's.
- **Admin:** `/multiverse staffs reset <player>`, `souls <player> <0-5>`, `cast <player> <move>` (free), `show <effect>`.
- **Worst case:** 16 spectre calls (one 8-block scan each per 2 s, 3 hits), 32 embers in flight, one packet per effect (Rasas and Infigar at most 8), under 100 quads an effect (the Borg shield, 85, is the worst).
- **Edges:** shared files only appended or one-line hooks (RelicEngine runs `StaffActs.body`); `Fx.foesNear` added; `Wave71Acts` made public.
- **Not done:** the advancement generator is out of step with the saved files on this branch (running it would delete 13), so only the three new files were written. Its vanilla icon list also lacks nine icons.

### Seen in the real client (scene `[shot-staffmoves]`, side camera)

- All 26 effects and the 6 new moves cast on husks were photographed; husk health dropped on every cast.
- Fixed after looking: Infigar's box hands (read as boards) are now flame; `soul_skull` is on the flat-props list, so skulls are blocky 3D.
- Still weak: Greed staff (only an aura of teeth; the staff model does not change, although the table said it would), the ghost cat is plain, soul / cat-speak / school motes are small.
- Not checked: the caster's own eyes, bright daylight, 7 of the 8 school looks, sound, movement, two players.

### Merged with the main line (owner said yes to the hand-in)

- `claude/new-session-hn036o` merged in. `STAFF_MOVE` is appended after `CAT_SWORD_BOND`; the staff screenshot scene now uses stages 2500-2506 (the picker scene has 2100).
- All tests passed on the merged tree before this commit.

### Greed staff, monster shape (preview; the owner picked C)

- Sheet: `docs/owner/art/relics_greed_monster/three_shapes.jpg` (today, A open mouth, B many eyes, C demon hand). Recipe: `tools/weaponkit/greed_monster.py`.
- Owner: likes C and A; the blue flame shapes looked wrong, so they are gone (the white fire is to be a game effect).
- Second sheet `three_shapes_2.jpg`: today, A, C, D (the hand inside the jaws). Quads: A 1044, C 1438, D 1390 (limit 1500).
- Nothing is in the mod. Built by the weaponkit script, not modelled in Blender.
- If picked: a second mesh shown while Twilight Healing is cast, then back to today's staff.
- Owner then asked for the whole staff to be remade (eyes one included): `whole_staffs.jpg` = today, A serpent mouth, B many eyes, C demon arm, new butt to tip. Quads 1279 / 1421 / 1392.

### Demon arm built in (owner picked C)

- NEW: mesh and skins `black_sword_greed_staff_monster` (made by `tools/weaponkit/greed_monster.py --install`, not modelled in Blender), drawn for 3 s after Twilight Healing. Scaled near today's length; from the side it shows the picked drawing. KEPT: today's staff, healing numbers, cost, icon.
- How: server puts the network-only component `greed_monster_until` on the held staff; off with `staffs.newMoves`. Test: hold the staff, `/multiverse staffs show twilight`; self-test `staffs.moves`; screenshot scene `staffmoves` (stages 2507-2512).
- Cost: one mesh of 1392 quads instead of the staff's, one extra component sync per cast. No new packets or entities. No new advancement or sounds.
- Seen in the real client (`docs/owner/art/relics_greed_monster/in_game.jpg`): from the side the picked hand reads well and turns back after. Weak spots: from straight ahead it is end-on (a clawed lump), and in first person it is mostly off screen, as today's staff is. Not seen: movement, sound, multiplayer. Waiting for the owner's yes to hand in.
