# Gacha follower skills chat (branch claude/lane-gacha-skills)

## Fix: followers on Peaceful
NEW: nothing. REPLACED: nothing. KEPT: everything.
FIXED: `GachaFollowerEntity` now stays on Peaceful (`shouldDespawnInPeaceful` = false, like the mod's other summons).
COST: none. ADMIN: nothing new.
NOT DONE / CAVEATS: not seen in a game; the old empty test-cast log is not proven to have been caused by this.

## Moonblades remade (owner: "Moonblades approved", gold spikes included)
NEW: client option `models.classicFollowerWeapons` (anime_multiverse/heroweapon-client.toml, default off) draws the old look; test `ClassicFollowerWeaponsTest`.
REPLACED: meshes and skins of `waxing_moonblade` and `waning_moonblade` (same ids, stats, engravings, hand placement, Better Combat files).
KEPT: the old meshes and skins in `weapon_meshes/classic_follower/` and `textures/entity/weapon/classic_follower/`; the inventory icons are unchanged.
COST: at most 854 quads per sword with glow (before: 1196), no particles, no packets, no server work. Jar about +0.3 MB before packing.
ADMIN: nothing new; `/give @s anime_multiverse:waxing_moonblade`.
MADE WITH: Blender 5.3.1 driven by a script (`docs/owner/art/follower_rework/weapons/moonblades_v2/moonblades.py`), not modelled by hand.
CAVEATS: seen only in offline renders, not in a game or in first person.
Changelog line for the release: "The Waxing and Waning Moonblades have new models: matching crescent hilts, true curved blades and a softer glow. `models.classicFollowerWeapons` brings the old look back."

## The 16 follower looks and their 52 move effects (owner: "Put them in")
NEW:
- `FollowerLook` + `vfx/client/follower/FollowerLookData`, `FollowerLookPose`: skin, hair, armour, own weapon, stance and moving parts of aurora_maid, cinder_sage, clockwork, crimson_sovereign, dawnbreaker, ember_archmage, fenrir, gale_lancer, hollow_star, last_bulwark, moonblade, stonehide, veil_empress, void_fletcher, war_doll, winterfang. Files: `follower_look/<card>.look.gz`, `textures/entity/gacha/look/<card>.png` and `<card>_look.png`, written by `tools/followers/bake_looks.py` from `docs/owner/art/follower_rework/`.
- `FollowerFxLayer`, `FollowerFxData`, `FollowerFxMesh`, `skill/kit/FollowerFx`: the 52 moves with an effect of their own. Files: `follower_fx/<move>.fx.gz`, written by `tools/followers/bake_fx.py`. The caster also takes the pose of the move, and pieces the effect shows big (wings, halo, throne swords, lantern, crown flames) leave the body meanwhile.
- Self-test `skill.kit.fx` (covered by the `skill.kit` smoke prefix); tests `FollowerFxTest`, `FollowerLookTest`.
REPLACED (what is drawn by default; nothing deleted): the look of those 16 followers and the stock effect of those 52 moves.
KEPT: all old skins, body parts, armour and stock effects. Client options `followers.newLooks` and `followers.newEffects` (the config of `FlatPropsConfig`) bring them back. Damage, cost, cooldown and hit moments are unchanged.
ADMIN: `/multiverse gacha card <player> <card>` gives a card and calls its follower; `/multiverse gacha effect <move>` plays an effect on your nearest follower (or on you) without damage or cost. No new game rule.
WORST CASE COST: server: one packet per cast (a volley sent one per target before). Client looks: 8 followers a frame drawn whole (at most 2,700 quads each), 16 more reduced (at most 1,200), all others and those beyond 48 blocks at most 430; 3 draw calls per follower. Client effects: 12 a frame drawn whole (at most 512 faces and 64 lights each), the rest and those beyond 48 blocks one ring. Files about 6.5 MB.
MERGE: `VfxShape.FOLLOWER_FX` stands after `NEW_ORDER` here; the main line appended five `BLACK_THUNDER_*` shapes at the same place, so FOLLOWER_FX must go after them (nothing stores the number; server and client only need the same jar).
MADE WITH: the look pieces and effects are script-made (Python and Blender scripts), not modelled by hand in Blockbench.
CAVEATS: not seen in a running game. A follower holding an item the owner gave shows that item instead of the new weapon; a gifted copy of its very default item stays hidden. Dash effects follow the drawn path, not the server's push. A player casting one of these moves gets the effect but not the body pose. Mastered line moves still draw the unmastered length.
NOT IN: new icons, new weapon models for the players' items, the hand position fix of the 45 upgraded weapons, the damage moments of the moves.
Changelog line for the release: "Sixteen gacha followers have new looks with moving hair, capes, wings and weapons, and 52 of their moves have effects of their own. `followers.newLooks` and `followers.newEffects` bring the old ones back."

### After the first run in the real game and a code review (fixes)
- Seen in a real game client (`[clientshot] [shot-looks]`): all 16 looks front and back and all 52 effects at two moments.
- Fixed: detail no longer drops while the game is paused or the ticks are frozen; the nearest followers get the full detail (was: the first ones drawn); an effect pushed out by the cap ends its caster's pose at once; a small step back of the
  server clock no longer ends an effect; the frame plan counts what an effect really draws, so low quality keeps more of them; shapes tied to a foe finish where it died; a player's line, cone and dash follow the look; with
  `newEffects` off a player's old effects sit where they did before; a plain sword or bow given to a card with a weapon of its own is shown; `/multiverse gacha card` says so when the player has no Gacha skill.
- `VfxManager.frame()` counts rendered frames, `AbstractVfxLayer.planCost` is the vertex cost the frame plan uses (same numbers as before for every other layer; `ManaMethodSourceScanTest` follows).
- `EncSelfTests` is the main line's version (its `enc.roll` budget check failed by chance with squads on).

## The green rings and the red flash after calling a follower

Seen in the real game run and followed up with a log (`LookShot.watch`). Neither comes from the new looks or effects.

- **Red flash = a bug, fixed.** `setup()` fills the aura before the follower joins the world; Tensura resets the maximum when it joins, and the mod repaired that only at tick 5. When Tensura's
  once-a-second check fell into that gap the aura was above the maximum, and Tensura gave the follower Insanity (four seconds, 32 to 66 spiritual damage per hit, two hits). `GachaFollowerEntity.onAddedToLevel` now syncs at
  once. Cost: one sync per call, no tick work. Self-test: `gacha.sub`. No numbers are changed.
- **Green rings = Tensura, left as it is.** Instant Regeneration refills the spiritual health of a high-rank follower and draws the rings.
- Same pattern, not touched (not this lane): `Summons.java` sets the energy of the Summoner's creatures the same way before they join the world.
- Changelog line: "Called followers no longer hurt themselves with Insanity right after they appear."

**Owner decision (2026-12-25): "Keep the extra health".** Followers keep the health Tensura adds on top for their EP (SUR 10,000, Winterfang 8,213, Archmage of Embers 5,813, Dawnbreaker 5,013, ...). `FollowerStatRules.HP_CAP` (1,024) is only the start value; do not "fix" the higher number.

## The 104 new follower skill icons (owner, 2026-12-25: "Put the icons in")

REPLACED (what is drawn by default; nothing deleted): the icons of 104 follower skills (17 cards). 66 are still; the 38 Unique and Ultimate skills move (16 frames).
KEPT: every old icon, in `textures/skill/classic/follower/`. Client option `skillIcons.newFollowerIcons = false` (anime_multiverse/skillicons-client.toml) shows them; `skillIcons.animate = false` keeps the new ones still. The 64 px copies in
`textures/skill/hd/` are read by nothing in the code and are the old art, left as they are.
FILES: list `skill_icons_followers.json`, strips `textures/skill/anim/<id>_anim.png`, put in by `docs/owner/art/follower_rework/icons/_kit/port_icons.py`. Do not run `tools/kit_icons/forge.py` for these ids: it paints the old pictures again.
WORST CASE COST: client only. 104 map lookups a second; a moving icon that is on the screen uploads 4 KiB every 3 ticks; an icon nobody looks at uploads nothing (this now holds for the older moving icons too). No packets, no server work.
TEST: `FollowerIconsTest`; the game pictures are the first ones of `[shot-looks]` (icons_new_1, icons_new_2, icons_old, icons_new_again).
REDRAWN (owner, 2026-12-25: "Put the redraws in"): 12 icons match the finished looks (Stonehide 2, Last Bulwark 4, Veil Empress 4, Moonblade 2). Source `docs/owner/art/follower_rework/icons/_redraw/`; the first versions stay in each card's folder next to it.
MADE WITH: script-painted pixel art (Python), no image model.
MERGE: `SkillIconSwap`, `SkillIconOptions`, `SkillIconIndex`, `AnimatedIconTexture` changed.
Changelog line: "104 follower skills have new icons; the Unique and Ultimate ones move. `skillIcons.newFollowerIcons` brings the old ones back."

SEEN IN THE GAME (2026-12-25, client run 51721028933): all 104 new icons, the moving ones at three moments, the old ones through the setting and back. Pictures: `docs/owner/art/follower_rework/in_mod/icons_*`. Release v7.35.2-b1967. Later the same day (client run 51724887264): 83 of them in Tensura's skill window and on the ability keys (`icons_places`, `icons_menu`, `icons_keys`).
**21 of the 104 are drawn by no screen** (nor were the old ones): the wheel attacks `dawn_*` 7, `ember_*` 7, `winter_*` 7. Tensura draws `getSkillIcon()` of the skill, never of its mode.
**Attack icons on the ability keys (owner, 2026-12-25: "Show the attack icons", "Put them in", then "No. I want the animated one, not the basic ones"): the code is in but OFF by default, the key keeps the moving icon.** MERGE: `anime_multiverse.mixins.json` has one more client line. Changelog line: "Optional, off by default: the ability keys show the icon of the attack you scrolled to for three follower skills (`skillIcons.attackIcons`)." `AttackIconMixin` (client, optional) swaps the icon Tensura draws on a key for the chosen attack's; `SkillIconSwap.attackIcon`; client option
`skillIcons.attackIcons` (default false = the moving icon, as before). Cost: two lookups per key a frame. Seen in the game (client run 51727063633): all 21 beside the right name (`in_mod/attack_icons.*`). Side effect when it is switched on: every attack of Oath of the First Light, Phoenix Covenant and
Pack Alpha has an icon, so their own moving icon shows only in the skill menu, no longer on the key.

**Downloads (2026-12-25):** use `v7.35.2-b1991` (moving icons on the keys, build + smoke + client run green). `v7.35.2-b1989` has the still attack icons ON: it was built by accident from a merge commit without `[skip ci]`, before the owner had decided. After a picture commit, put
`[skip ci]` in the merge message too (`git merge -m "Merge the screenshot commit [skip ci]" FETCH_HEAD`).
**Jar size:** b1991 is 492,515,723 bytes (469.7 MiB): over the 450 line of rule 16, so the causes have to be looked at before more assets go in.

**Moving attack icons (owner, 2026-12-25: "Animate the attack icons", then "Put them in"): IN, on by default.** This replaces the "off by default" above. 21 strips (16 frames, frametime 3) from `docs/owner/art/follower_rework/icons/_moving_attacks/`, installed by `port_icons.py`; 59 follower icons move now.
The approved stills stay at `textures/skill/<id>.png` and show when `skillIcons` animations are off. The client option is `skillIcons.movingAttackIcons` (default true). It has a new name because b1991 may have saved `attackIcons = false`. Cost: at most the icons on the screen upload one 32x32 frame every 3 ticks.
Changelog line: "The ability keys show the moving icon of the attack you scrolled to for three follower skills (`skillIcons.movingAttackIcons`)."
Seen in the game (client run 51739751893, `in_mod/attack_icons_moving.*`): all 21 move on the keys beside the right name. **Use `v7.35.2-b2001`** (build and smoke green; jar 492,656,785 bytes); it replaces b1991 as the recommended download.

## The 30 newer cards, group 1: looks, weapons and big moves are in the mod (owner: "All five, two legs")
NEW: the looks and own weapons of `world_tree_guardian`, `eclipse_queen`, `heavenpiercer`, `primordial_dragon` (version A, two legs, Firstfang) and `grace_of_the_first_dawn` in `FollowerLook`, and their five big moves in `FollowerFx` (table 52 -> 57, appended): `wtree_the_tree_still_stands`, `totality_path_of_totality`, `heavenpiercer_breach_of_heaven`, `primordial_first_fire_breath`, `firstdawn_lotus_of_first_light`. An effect file can now also turn named groups of its caster's look (flag 16: the dragon's jaw, wings and tail; the turn of the Heavenpiercer's bow).
REPLACED (what is drawn by default): the old look of those five followers; `followers.newLooks` = false brings it back.
KEPT: everything else. Dragon version B (four legs) stays a preview in `docs/owner/art/follower_rework/primordial_dragon/`.
NOT IN: the kits. The five cards have no damage, cost, icons or advancements yet, so these followers do not cast the moves on their own; the owner sees a table of numbers first. They are still work-in-progress cards: with `gachaWipCards` = true (default) nobody can summon them. When a kit goes in, take its move out of `NO_KIT` in `FollowerFxTest` and `LookShot` and out of the exception in `KitSelfTests.effects()`.
ADMIN: `gachaWipCards` = false in the server config, then `/multiverse gacha card <player> <card>`; `/multiverse gacha effect <move>` plays a big move on the nearest follower, without damage or cost.
WORST CASE COST: the same caps as the first 16 (at most 2,700 quads whole, 430 far, 8 whole looks and 12 whole effects a frame; 420 glow quads per look); no new packet, nothing on the server per tick. Files 0.9 MB.
MADE WITH: script-made pieces, meshes and effects (Python and Blender scripts), not modelled by hand in Blockbench.
FIXED after the first run in the real game and a review (all 21 looks): faces in one plane no longer flicker (the baker separates them, `Look.part`); the soft lights of the follower effects fade out instead of ending in a hard edge (`VfxTextures.GLOW_SOFT`, drawn with the mod's fx shader; every other effect still uses `GLOW`); the white wings of Grace no longer go dark grey in shade; group turns ease in.
Changelog line: "World-Tree Guardian, Eclipse Queen, Heavenpiercer, Primordial Dragon and Grace of the First Dawn have new looks, weapons of their own and one big move each. `followers.newLooks` brings the old looks back."

## Found in the real game, fixed (after the idle stances)
- Idle stances tipped the body over more and more: vanilla never sets `head.zRot`, `body.xRot` and `body.zRot` back. `FollowerLook.Model.setupAnim` does now.
- Flowing magic turned white before the bright sky. It is blended (one, 1 - alpha) now; `FxRenderer.cover()` lets it hide more of the sky the brighter the day is. Night is as before.
- Judgement Beam: the solid guard became a rune circle with two horns of sunfire. Borealis Blessing: the threads to the allies are braided light. Old files stay in `follower_fx/first/`.
- `skill.kit.tree` stands 20 blocks beside the spawn column now (other self-tests ask for the highest block there).

## The last eight weak moves are flowing magic now (12 agents: builder, harsh checker, fixer)
- Hollow Firmament, Lunar Eclipse, Ragnarok Hunt, White Hunt, Pyre of the Last Library, Meteor Constellation, Sword Rain, Palace Garden (`vfx/client/follower/magic/`). REPLACED looks only: length, hits, limb movement, damage and range are the same. Old files in `follower_fx/first/` (`followers.remade = off`).
- Worst case in faces, magic and solids together (limit 2600 + 512): 1523, 883, 1289, 1170, 1393, 1390, 1354, 1498. Far away about 40 percent less. No allocation per frame, no new packets, no server work.
- Six new small pictures (94 KB): `magic_milky, _sigil_moon, _chain, _rime, _crown, _silk`, painted by `tools/followers/magic_textures.py`.
- Test one: `/multiverse gacha effect <move>`.
- Ragnarok Hunt (owner's correction): the wolf's head model is unchanged; he now hangs above the centre, turns to the real foe of each blow and breathes out of his mouth. The baked head is hung as one stiff piece (`FollowerFxMesh.hang`, asked by `MagicMoves.hang`). Needs about 17 blocks of open height. Worst case 1308 faces.
- White Hunt: wolves and fangs modelled in Blender (`v3/magic/models/winter_pack.py/.blend`), drawn by `WhiteHuntPack`, picture `magic_ice` (5 KB). Worst case 1688 faces.
- A foe that steps close to the caster no longer drops out of the list of marks; only the caster itself does (by entity id).
- Hollow Firmament (owner's correction): a closed glass ball in the manner of the Time Magic orb, with a ribbon of star runes. `GlassDome` is the shared helper for dome magic; picture `magic_star_runes` (10 KB); worst case 1984 faces. No Time Magic file was changed.

### PAUSED by the owner on 2026-12-26. To do on return
1. Read the server check of the pause commit, and the pictures of client run 51978963332 (moved wolf, ice wolves: the owner chose "Keep new ice wolves"). Then a client run with the glass ball; show the pictures.
2. The props in `docs/owner/art/follower_rework/v3/magic/wip_props/` are finished but not in the mod: show `before_after.png` and the clips, then put them in by the README (all steps together; it also changes one shader line, so look at the moon and ice moves in the client; add a way back to the old props).
3. Measure the jar (cap 500 MB, about 499 expected), release with `[smoke] [strict]`.
4. Still waiting for the owner's ears on the follower sounds. Then the five skill kits with the approved numbers.

## The five newer SUR followers can be used (after the pause)
NEW: five skill kits, 40 skills with their icons (20 of them move) and 110 moves (`KitRowsSur2`); five "gift" advancements. A card opens by itself as soon as it has a kit (`GachaCards.isWip`), so `gachaWipCards` now only holds back the 25 cards without a model.
FIXED for every kit: guards and "plating" passives gave no absorption hearts at all, because Minecraft caps them at an attribute that starts at 0. `KitEngine.ward` makes room first (also Pearl Ward, the Tidecaller barrier and the Adept). Older texts that said "Damage Resistance" for plating now say what it gives.
KEPT: every other card, skill and number.
ADMIN: `/multiverse gacha card <player> <card>`, `/skilltest`, `/multiverse gacha effect <move>`. Self-test `skill.kit.ready`.
WORST CASE COST: as every kit (one cast in 40 ticks per follower, 8 hits, 5 packets, no entity); no new code runs per tick.
HONEST LIMITS: only the big move of each follower has an effect of its own; the other moves use effects the mod already has. Heals read higher than the table: the engine multiplies them by the rank (x1.5 for SUR, at most 60 percent), as for all SUR kits.
Changelog line: "World-Tree Guardian, Eclipse Queen, Heavenpiercer, Primordial Dragon and Grace of the First Dawn can be summoned, each with 8 skills, 22 moves and new icons. Guards and plating now really give absorption hearts."

### PAUSED by the owner on 2026-12-26, evening (said in the relics chat: only the grimoire work goes on). To do on return
1. Commit `90c422dfa`: read server check 52005921161 and client pictures 52005921158 (glass ball, the five followers), show the pictures. The jar build and its tests were skipped by `[no-build]`, so 15 test classes have not run on it.
2. The props in `docs/owner/art/follower_rework/v3/magic/wip_props/` are finished but not in the mod: show `before_after.png` and the clips, then put them in by the README (all steps together; it also changes one shader line, so look at the moon and ice moves in the client; add a way back to the old props).
3. Hand over to the main chat for release.
4. Open with the owner: the follower sounds; True Shape (Strength IV, 15 s).
5. Later: own effects for the other moves of the five new kits; the 25 cards without models.

## Swords, columns and bookcases are in (owner: "Put them in", 2026-12-27)
REPLACED looks only: the grey swords of Sword Rain (Crimson Sovereign), the columns of Palace Garden (Veil Empress) and the bookcases of the Pyre of the Last Library (Cinder Sage). Damage, range and length are the same. `followers.remade` = off brings back the original version of these moves (needs the classic looks add-on).
Drawn by `vfx/client/follower/magic/Props.java` with one picture, `magic_props` (50 KB, number 42 in `MagicMesh`, not 36 as some preview files say). The shader line for firm bodies now also takes the picture's colours; the other firm pictures are pure white.
WORST CASE COST (sampled): 1800, 1873 and 1743 faces, no allocation per frame, no packet, no server work.
MADE WITH: Blender by script (`v3/magic/models/props.py`, `props.blend`).
Game rule names for the 40 new skills added (server check 52007962644 green).
Changelog line: "Sword Rain, Palace Garden and the Pyre of the Last Library have real throne swords, rose columns and bookcases."

## All 25 locked followers have their looks (owner: "Put all 18 in", then yes to the seven SSR, 2026-12-27)
NEW: skin, hair, armour, own weapon and idle stance for Hearthguard, Thornbow, Dusk Acolyte, Ironvine, Sparkwright, Mistwalker (SR), Abyss Harpooner, Stormcaller Regent, Phoenix Vestal, Obsidian Juggernaut, Shadow Ronin, Starforge Artificer (SSSR), Dragonbane Templar, Tempest Archon, Verdant Oracle, Nightfall Huntress, Titan of Ash, Celestial Lancer (UR), Emberwing Knight, Frostweaver, Sunpetal Cleric, Ravenshot, Granite Warden, Tempest Dancer, Runebound Scholar (SSR). Thornbow, Nightfall Huntress, Ravenshot, Mistwalker (crossbow) and Abyss Harpooner have a shot of their own.
CHANGED after the preview: Mistwalker's crossbow lies flat, Sparkwright's coil towers are slim, the phoenix of the Phoenix Vestal beats its wings.
REPLACED (what is drawn by default): the plain look of those 25; `followers.newLooks` = false brings it back.
KEPT: every other look, card and number.
NOT IN: the kits. The cards stay locked (`gachaWipCards` = true, default) until they have one; there are no new icons, effects or advancements yet.
ADMIN: `gachaWipCards` = false, then `/multiverse gacha card <player> <card>`.
WORST CASE COST: the caps of the first 21 (at most 2,700 quads whole, 430 far, 8 whole looks a frame); nothing on the server, no new packet.
KNOWN: Titan of Ash's keep, the Regent's rod and the Cleric's staff hang a little above the ground at rest; the hood of the Nightfall Huntress touches the string when they look that way; the Ronin's blade is hidden from the front for four seconds on purpose; Mistwalker's string does not bend. If a look with a shot or a planted weapon is baked again, bake its `_idle` and `_shoot` again too.
MADE WITH: weapons by script in Blender's Python module; skins, hair and armour by script (skin_kit); nothing in Blockbench.
Changelog line: "Twenty-five more followers have their real looks, weapons and idle stances. They can be summoned once their skills are finished."

## 2026-12-27: six SR kits (hearthguard, thornbow, dusk_acolyte, ironvine, sparkwright, mistwalker), WIP, paused
- Done: kits in `KitRowsSr2` (not in `KitCatalog.ALL`, cards stay locked), room for more than 64 follower effects, wide guards cover friends, 46 sounds (nobody has listened).
- Half done, outside the mod: 42 attack effects and the icons, see `docs/owner/art/follower_rework/v3/magic/wip_sr6/README.md`.
- Next: finish hearthguard and sparkwright effects, harsh check, show the owner clips and icons, then wire in. The code of this stretch has passed local tests only, no CI run yet.

## 2026-12-28: the six SR followers can be used (owner: "Put all six in")
NEW: Hearthguard Squire, Thornbow Scout, Dusk Acolyte, Ironvine Duelist, Sparkwright Apprentice and Mistwalker Ranger get their kits (`KitRowsSr2`, now in `KitCatalog.ALL`, so their cards open by themselves): 12 skills, 42 moves, every move with an effect, a sound and an icon of its own (42 of the 48 icons move: the Uniques and their attacks), own bow sounds for Thornbow and Mistwalker, six gift advancements in the "New Arrivals" tab. Water is now an element of the followers (`FollowerElement.WATER`, Tensura's water damage).
REUSED (owner's wish): the fire of Half-Cold Half-Hot (`MagicMesh.HCHH_FIRE`, `billow`), canes, water, stones and lightning of the grimoires (`FlowParts`, `FlowSolids`, `FlowWet`: some methods are public now), in each follower's own colours. Only the big move of each still opens with a drawn sigil (Dusk Acolyte as it was).
REPLACED: Thornbow's bow (even limbs, 2.1 blocks), the resting stance and idle of Thornbow, Mistwalker (crossbow in both hands) and Hearthguard (shield off the ground, hammer upright), small weapon touches on Ironvine and Sparkwright. The earlier sources lie beside the new ones as `*_before.*`. The cards were locked until now, so nobody has seen the old ones in play.
KEPT: every other card, move, number, icon and sound. SERVER `followerElements`, `followerSounds` and `gachaWipCards`, and the CLIENT settings for the effects and icons work for the six as for all; a move falls back to a stock shape when the new effects are off.
ADMIN: `/multiverse gacha card <player> <card>`, `/multiverse gacha effect <move>`, `/skilltest`. Self-tests `skill.kit`, `skill.kit.ready`, `gacha.*`.
WORST CASE COST: no new code per tick, no new packet type, no entity. One packet per cast (one cast in 40 ticks per follower) plus one sound. Client: at most 800 faces for a small move and 1200 for a big one, for as long as it lasts (at most 76 ticks), far ones thinner or not at all. About 2.5 MB in the jar.
MADE WITH: bow, shield, gauntlets and solid props by script in Blender's Python module; effects drawn by code; the broken earth clods of Hearthguard are code, not Blender; icons are scripted pixel art; sounds from free recordings, `v3/sounds/LICENCES.md`.
KNOWN: Fog Bank hides the foes for a second and a half; Mind the Door fills the caster's own view; Snare Root is more spotted than the other briars; Basket Guard is dense across the face; a dash effect is drawn for its full length even when a wall stops the step. Nobody has listened to the sounds.
Changelog line: "Six more followers can be summoned: Hearthguard Squire, Thornbow Scout, Dusk Acolyte, Ironvine Duelist, Sparkwright Apprentice and Mistwalker Ranger, with 42 new attacks that have their own effects, icons and sounds."
FIXED 2026-12-28: a follower only dashed at foes more than 8 blocks away, so a dash of 6 blocks (Mind the Door) was never used and the ones of 7 and 8 hardly ever; a short dash closes a short gap now (`KitRules.score`), dashes of 10 blocks and more are unchanged. Seen in the real game: `docs/previews/ingame/followers_sr6/`.

PREVIEWS 2026-12-28, waiting for the owner's yes, nothing of this is in the mod yet:
1. Eight repairs on the first six (Snare Root, Moth Light, Iron Bloom, Fog Bank, Basket Guard, Magnet Trick, Three Drops, Mind the Door): `docs/owner/art/follower_rework/v3/magic/wip_sr6fix/*Moves.java`, to be copied over `vfx/client/follower/magic/`. FollowerFxTest passes with them; numbers, poses, icons and sounds unchanged.
2. The seven SSR followers: effects `v3/magic/wip_ssr7/` (reports.md has every mark and weak spot), poses `<card>/effects/`, shapes `<card>/kit/`, icons `icons/<card>/` + `icons/gallery_8.*`, sounds `v3/sounds/*ssr7*`. KitRowsSsr2 is not in KitCatalog. Put in the same way as the SR six (commit 7a9f9e7b5), with names for the 21 on/off game rules.

## 2026-12-28: the seven SSR followers and eight repairs are in (owner: "Put it all in")
NEW: Emberwing Knight, Frostweaver, Sunpetal Cleric, Ravenshot, Granite Warden, Tempest Dancer, Runebound Scholar can be used (`KitRowsSsr2` is in `KitCatalog.ALL` now, their cards open by themselves): 21 skills (a passive Extra each), 49 moves, each with its own effect, sound and icon (49 of the 63 icons move: the Uniques and their attacks), own bow sounds for Ravenshot, seven gift advancements in the "New Arrivals" tab, names for the 21 on/off game rules.
REPLACED: the drawing of eight moves of the first six: Snare Root, Moth Light, Iron Bloom, Fog Bank, Basket Guard, Magnet Trick, Three Drops, Mind the Door. Earlier versions: commit 7a9f9e7b5.
REUSED (owner's wish): the fire of Half-Cold Half-Hot, stems and water of the grimoires (`FlowParts`, `FlowWet`), in each follower's colours. Only the big move opens with a drawn sigil.
KEPT: every other card, move, number, icon and sound; server and client settings work for the seven as for all.
ADMIN: `/multiverse gacha card <player> <card>`, `/multiverse gacha effect <move>`, `/skilltest`. Self-tests `skill.kit`, `skill.kit.ready`, `gacha.*`.
WORST CASE COST: no new code per tick, no new packet type, no entity. One packet per cast (one cast in 40 ticks per follower) plus one sound. Client: at most 800 faces for a small move and 1200 for a big one, for at most 82 ticks; far ones thinner or not at all.
MADE WITH: solid props by script in Blender's Python module; effects drawn by code; icons scripted pixel art; sounds from free recordings, `v3/sounds/LICENCES.md`.
KNOWN: Cross-Stitch looks a little like a bow tie from afar; Ink Blot's arms look like thorns; Thermal hides those in it for under a second; in Falling Embers the burning feathers dive, not the knight; Nine-Fan Waltz's icon looks like a flower. Nobody has listened to the sounds. Sunflower Field, Unwritten Page and Underline are at the very edge of their face budget: add nothing to them.
Changelog line: "Seven more followers can be summoned: Emberwing Knight, Frostweaver, Sunpetal Cleric, Ravenshot, Granite Warden, Tempest Dancer and Runebound Scholar, with 49 new attacks that have their own effects, icons and sounds; eight attacks of the six before them look better."
CHECKED (commit 91536449e): server smoke test (strict), full gradle build with all unit tests, and pictures of all 49 moves in the real client (`docs/previews/ingame/followers_ssr7/`) are green; no fault of ours in the client log. Seen there: Winter's Weave reads as a tent from the side, Quarry Blow's slabs look like loose boards, Purple Vein's front crystals hide the Warden from some sides.

## 2026-12-28: 57 attacks of four older followers have effects of their own (owner: "Put all 57 in")
WHY: the owner tried Phoenix Covenant, Wolf of the Final Winter, Chain-Breaker's Rage, Garden Before Sunrise and Gearwork Fortress in the game: 267 attacks of the older followers still played effects borrowed from other skills. Owner: "Just use new models", for every single one. The earlier wish to reuse existing effects is cancelled.
REPLACED (what is drawn and heard): 10 attacks of the Ember Archmage, 19 of Fenrir, 21 of Grace of the First Dawn, 7 of Clockwork. Each has its own models, pose, effect and sound (`FollowerFx.TABLE` 149 -> 206; `EmberA`, `FenrirA`, `FenrirB`, `GraceA`, `GraceB`, `ClockA` in `vfx/client/follower/magic/`). The design of each: `docs/owner/art/follower_rework/new_effects_1.md`.
KEPT: every number, name, icon and gift; the borrowed effects themselves (other skills use them, and CLIENT `followers.newEffects` = false brings them back here; SERVER `followerSounds` = false brings back the stock sounds).
STILL BORROWED: 210 attacks of 17 other followers, next in about four rounds.
ADMIN: `/multiverse gacha card <player> <card>`, `/multiverse gacha effect <move>`, `/skilltest`.
WORST CASE COST: no new code per tick, no new packet type, no entity: one packet and one sound per cast (one cast in 40 ticks per follower). Client: at most about 1200 faces for an effect, for at most 100 ticks; far ones thinner or not at all; nothing allocated per frame. 2.6 MB in the jar.
MADE WITH: solid models by script in Blender's Python module (not by hand in the app); fire, water, light, steam by code; sounds from free recordings and calculation, `v3/sounds/LICENCES.md`, no ElevenLabs.
KNOWN: the dark wolf of Storm and Blizzard is lumpy from some sides; Fang Storm's wolves are thin; the fingers of Arms of the Morning break apart as they fade; Lightning Maw and Gear Barrage read less well from behind; damage of every follower attack falls at the cast, the picture lands later (Rending Pounce about 15 ticks). Nobody has listened to the sounds.
Changelog line: "57 attacks of the Ember Archmage, Fenrir, Grace of the First Dawn and Clockwork have new models, effects and sounds of their own instead of borrowed ones."
CHECKED (commit 010e2ac6d): server smoke test (strict), full gradle build with all unit tests and pictures of all 57 in the real client (`docs/previews/ingame/followers_new_effects_1/`) are green, no fault of ours in the client log. Seen there: Undertow of Roots looks like a crab from the side; the night wall of The Hour Before Sunrise has a hard cut edge from outside by day; Fang Storm is hard to read as wolves from the side. To repair, preview first.

## 2026-12-28: 60 more attacks of older followers have effects of their own, four repairs (owner: "Put all 60 in")
REPLACED (what is drawn and heard): 18 attacks of the Sovereign of Hollow Stars, 21 of the World-Tree Guardian, 21 of the Eclipse Queen (`FollowerFx.TABLE` 206 -> 266; `HollowA`, `HollowB`, `TreeA`, `TreeB`, `EclipseA`, `EclipseB` in `vfx/client/follower/magic/`). The design of each: `docs/owner/art/follower_rework/new_effects_2.md`.
REPAIRED (drawing only, seen before/after by the owner): Undertow of Roots, The Hour Before Sunrise, Fang Storm, Storm and Blizzard. Before: commit 010e2ac6d, pictures in `v3/magic/wip_old2/fix/clips/`.
KEPT: every number, name, icon and gift; the borrowed effects themselves (CLIENT `followers.newEffects` = false brings them back here; SERVER `followerSounds` = false brings back the stock sounds).
STILL BORROWED: 150 attacks of 14 other followers.
ADMIN: `/multiverse gacha card <player> <card>`, `/multiverse gacha effect <move>`, `/skilltest`.
WORST CASE COST: no new code per tick, no new packet type, no entity: one packet and one sound per cast (one cast in 40 ticks per follower). Client: at most about 1240 faces for an effect, for at most 90 ticks; far ones thinner or not at all; nothing allocated per frame. 1.7 MB in the jar.
MADE WITH: solid models by script in Blender's Python module (not by hand in the app); water, fire, light, dust by code; sounds from CC0 recordings already in the repository and calculation, `v3/sounds/LICENCES.md`, no ElevenLabs.
TO REPAIR NEXT (told the owner, previews first): Constellation Snare (busy straight lines), Falling Bough (crown without a trunk), Gravity Well Mine (net looks like a grid), Root Drag (roots a little like limbs), Crownfall (crown smaller than the hit area), Two Skies Collide (one half hidden from the side). Nobody has listened to the sounds; damage falls at the cast, the picture lands later.
Changelog line: "60 attacks of the Sovereign of Hollow Stars, the World-Tree Guardian and the Eclipse Queen have new models, effects and sounds of their own instead of borrowed ones; four attacks of Fenrir and Grace of the First Dawn look better."
CHECKED (commit c36efb3e3): pictures of all 60 and the four repairs in the real client (`docs/previews/ingame/followers_new_effects_2/`), server smoke test (strict) and full gradle build with all unit tests are green. Seen there, to repair next with the six above: Crack of Stars is only a row of green slabs from the side (the star river is hidden); the darkness of Black Noon is thin and olive by day; Grudge Seed reads as a hood from behind.

## Damage that lands, and every card open (owner, 2026-12-28)
Owner in this chat: "Make sure that all these abilities do actual damage and like decent damage. And also make sure that they're unlockable like the locked ones are all just unlocked."
FIXED: a follower's kit moves (and the Wavecaller Adept's area moves) took health only from creatures the game counts as monsters, though a follower fights whatever its owner fights (golems, animals, Tensura beings that are no monster): the effect played, nothing was hurt. The creature it fights now always counts. A move also lands in full right after another hit (the game's half second of protection swallowed it) and does not swallow the owner's next hit.
CHANGED: the 12 locked cards can be summoned (`GachaCards.FIRST_WIP` 47): Abyss Harpooner, Stormcaller Regent, Phoenix Vestal, Obsidian Juggernaut, Shadow Ronin, Starforge Artificer, Dragonbane Templar, Tempest Archon, Verdant Oracle, Nightfall Huntress, Titan of Ash, Celestial Lancer. They have look, armour, weapon, stats, rank skills and perk; their own skills are NOT made yet (the card says so) and no borrowed effects were put in.
CHANGED: ten holding moves that did no damage now hurt a little (times the follower's normal hit, before the rarity bonus): Stonewall Bellow, Chimney Smoke, Snare Root, Lamplighter's Lullaby, Fog Bank 0.5; Turning Heads, Lion's Greeting 0.6; Void Net 0.8; Eclipse, Bannerstorm 1.0. The owner: "just do what you think is best. Don't even ask me."
KEPT: every other damage number, all costs and waits; the setting `gachaWipCards`. Shields, heals and boosts do no damage. The Extra skills of the 35 finished followers stay as they are; the 12 others get passives as Extras (`docs/owner/art/follower_rework/passives_proposal.md`).
Cost: nothing new per tick, no packets, no entities. Admin: `/multiverse gacha card <player> <card>`, `/skilltest`. Self-test: `skill.kit.damage` (every card can be called; every damaging move is cast at an iron golem, one straight after the other, and must take health).
Changelog line: Follower abilities now hurt whatever the follower fights, also right after another hit; all 47 cards can be summoned.

## Older followers' own effects, round 3 (2026-12-28)
Shown in the chat as clips; the owner's answer to my question whether they go in: "just do what you think is best. Don't even ask me."
REPLACED (look and sound only): 60 attacks of Heavenpiercer 21, Primordial Dragon 21, The Last Bulwark 18: their own models, effects and sounds in place of borrowed ones. REPAIRED: Constellation Snare, Gravity Well Mine, Falling Bough, Root Drag, Crownfall, Two Skies Collide. NEW skills: none. KEPT: names, icons, gifts, costs; CLIENT `followers.newEffects`=false and SERVER `followerSounds`=false bring the earlier ones back.
Cost: no tick code, no new packet type, no entity; one packet and one sound per cast; at most 1200 faces, up to 90 ticks; +1.9 MB in the jar. Admin: `/multiverse gacha effect <move>`, `/multiverse gacha card <player> <card>`.
Weak, to repair next: Plucked Note, Moulting Gale, Preening Calm, Pinned Shadow, Siege Horn, Threaded Needle, Kneel and Hold, Crownfall; from round 2 Crack of Stars, Black Noon, Grudge Seed. Left with borrowed effects: 90 attacks of 11 followers.
Changelog line: Heavenpiercer, Primordial Dragon and The Last Bulwark have 60 attacks with models, effects and sounds of their own.
CHECKED (commit 823cf4bcc): pictures of all 66 in the real client (`docs/previews/ingame/followers_new_effects_3/`); server smoke test (strict): `skill.kit.damage` says 47 cards can be called and 327 moves take health. Weak in the game: Highest Perch (cloud hides it), Stooping Talon (reads as a mushroom), Plucked Note, Moulting Gale, Pinned Shadow, Threaded Needle, Crownfall, Two Skies Collide (plain bands).

## Boosts that last, followers with sense (owner, 2026-12-28)
Owner: "Do they actually give buffs, and how long do those buffs last? Because they should last for a while, depending on their NPC [...] and then also give these NPCs the same sort of smart AI [...] Just like knowing if they need to heal, eat and stuff like the basic things."
CHANGED: boosts, wards, heals and holding moves that give an effect to the caster and its friends (`KitRules.buffTicks`): SR 30 s, SSR about 40, SSSR 55 to 75, UR 75 to 100, SUR 95 to 130 (before: 2 to 15 s). Level III and IV half as long, effects that come along with an attack a third. The player's copies of the skills too. Waits, costs and strengths are as they were. The owner's other followers now count as friends for boosts and heals.
NEW: `gacha/FollowerWits` + `FollowerWitsRules`. A follower defends itself and answers whoever goes for it or its owner (16 blocks); heals itself or its owner by its own skill, also outside a fight; eats when under 70% and in peace (common food lying within 8 blocks, else bread from its pack, 20%, every 30 s); falls back behind the owner under 25% (tanks never); opens a fight with a boost and does not cast one it still has; swims; leaves lava; a guard returns to its post; strolls and looks at the owner when they stand still. It does not build, mine or loot.
KEPT: roles, orders, damage. SERVER `followerWits`=false and `followerLongBuffs`=false bring the earlier behaviour back.
Admin: `/multiverse gacha health <player> <percent>` hurts their followers and makes every move ready. Self-test `gacha.wits` (add the prefix `gacha.` to the smoke list if it is not there); test `FollowerWitsRulesTest`.
Cost per follower at worst: one entity query a second for danger, one a second for food while hungry, one path request per ten ticks, four small particle packets a meal; nothing stored, no new packet type.
Changelog line: Follower boosts last half a minute to two minutes depending on rarity, and followers defend themselves, heal, eat, fall back and swim on their own.

## The dragon and the wolf are animals (owner, 2026-12-28)
Owner: "for the animalistic ones, you should actually just make them actual animals instead of humanoids, like the dragon one. Use the Veldanava model as a reference [...] he should still have his same abilities". NEW: Primordial Dragon is a four-legged dragon built from the parts of `tools/veldanava_ui/hall/dragon.py` in its own black, violet and gold (its blade is the sting of the tail); Fenrir is a giant four-legged wolf (its blade in its jaws). Made with Blender's Python (`tools/followers/beasts/`, `.blend` files and previews in `docs/owner/art/follower_rework/beasts/`).
REPLACED on screen: their two-legged bodies. KEPT: those files, their moves, damage, names, hitbox. CLIENT `followers.animalForms`=false brings the two-legged ones back.
Files: `follower_look/beast/`, `textures/entity/gacha/look/beast/`; the 45 files of their moves in `follower_fx/` only gained turns for the animals' limbs. `BeastMoves` fits the magic of 15 moves to the longer body.
Limits: the hitbox stays the size of a person (they follow you through doors; wings and tail go through walls); a weapon given to them is used but not drawn. Winterfang stays a person. A humanoid form is a later idea.
Cost: 2,689 and 2,179 faces near, 430 at the most far away: the limit every follower has. No entity, packet or server work more. Jar +0.3 MB.
Changelog line: Primordial Dragon and Fenrir are a real dragon and a real wolf.
CHECKED in the real game (run 52287401432): both animals and their 44 moves draw; pictures `docs/previews/ingame/followers_wolf_in_game.jpg` and `followers_dragon_in_game.jpg`. They held nearly one pose in every move, which the next section fixes.

### They move like animals (owner, 2026-12-28)
Owner: "actually like legs moving animated [...] different types of animations", "have it animated when it's doing like different skills and stuff still. Just with a wolf's body. And the same for the dragon", "actual like idle animation and body animations too".
NEW `BeastMotion`: walk and gallop whose paws stay where they stand on the ground, leap, swim, flight, turning; idles (looks about, sniffs, shakes, stretches, paws the ground, howls, spreads its wings, sweeps its tail), the wolf sits after 16 s and howls sitting, both lie down after 45 s and sleep; four different strikes (two claws, blade or bite, tail sting) and a flinch when hurt. NEW `BeastActs`: 23 acts of the whole body (howl, roar, rear, slam, claws, bite, breath, tail stab, wing clap, leap, ...) written out for each of their 44 moves, timed to its magic.
REPLACED: the few turns their moves had before, for body, head, wings, legs and tail (still in the files, no longer read for these parts). KEPT: moves, damage, sounds, names. FIXED: their heads turned away from what they looked at (walk source 6); the claws of Rending Pounce sit on the forelegs.
Setting: they belong to the animals: CLIENT `followers.animalForms`=false brings back the two-legged bodies with their old moves. Admin: every move with `/skilltest`, as before; nothing new to switch on the server.
Cost: sums on the client for followers that are drawn, no packet, no entity, no server work, nothing allocated per frame; faces unchanged. Tests: `BeastMotionTest` (planted feet do not slide, no part jumps, looks to the side it goes to, at least six idles, every move is acted from start to end).
CHECKED in the real game (run 52292919763): both change pose with every move, nothing in the log; the two in-game pictures are the new ones. Walking, falling back and long fights are only seen in films.
Changelog line: Primordial Dragon and Fenrir walk, run, fly, rest and fight like real animals, and act out every skill with the whole body.

### Eleven weak attacks redone (2026-12-28)
REPLACED looks: Spectral Fenrir Lunge and the head in Ragnarok Hunt (`GreatWolf`, models `FenrirBModels3`: the plain grey block wolf is gone), Stooping Talon, Pinned Shadow, Moulting Gale (`PiercerAMoves`, `PiercerAModels2`), The Highest Perch, Plucked Note, Threaded Needle (`PiercerBMoves`, `PiercerBModels2`), Two Skies Collide (`EclipseBMoves`), Crownfall (`TreeBMoves`), Hunt Leap (`HuntLeap`, models `FenrirBModels4`: a moon fills, he leaps through it, it breaks and falls on the prey; before: loose gold pieces). KEPT: damage, timing, sounds, names, the follower's own poses. Models made with Blender's Python (`*_fix2.py`, `fenrirb_fix3.py`, `fenrirb_fix4.py` and `.blend` beside them).
Setting: CLIENT `followers.remade`=false brings back the old wolf of both moves and the old Hunt Leap (Classic Looks add-on). Admin: `/skilltest`, as before.
Cost: within the budgets `FollowerFxTest.theFlowingMagicFits` checks (looks only: no packet, no entity, no server work). Jar smaller by about 250 KB (the old files of the lunge and the leap).
Pictures: `docs/previews/followers_redo_1.jpg`, `followers_redo_2.jpg`, `followers_redo_3.jpg` (before is on the left).
CHECKED in the game (run 52298548976, commit d0263da6a: unit, smoke and pictures green), stills only: `docs/previews/ingame/followers_redo_in_game_1.jpg` to `_5.jpg`. Movement, sound and multiplayer were not seen.
Changelog line: Eleven follower attacks look better, among them Fenrir's giant ghost wolf.

### The last six weak attacks redone (2026-12-28)
REPLACED looks: Siege Horn (`BulwarkBMoves`: round golden shells of sound with hoops, instead of grey lumps), Kneel and Hold (`BulwarkBMoves`: a golden dome round the wall, shadow arrows burst on it, a wave throws back who is close; the purple flood is gone), Crack of Stars (`HollowBMoves`: white-gold light shoots out of the crack, its lips burn; the slabs and clods in the Blender kit `make_kit_hollowb.py` are night glass with gold cracks, no longer grass; the clods are shared with the gravity attack), Black Noon (`EclipseAMoves`: a rounder bank with fire and violet rolling in it, soft shade instead of ink blots), Grudge Seed (`TreeBMoves`: five green spirits come out of the seed and circle the spot), Preening Calm (`PiercerAMoves`: two breaths of golden light run out over the seven blocks).
KEPT: horn, wall, sun, seed and bird, all timings, damage and sounds. No setting for the older drawing of these six: only their Java drawing changed; `followers.newEffects`=false still gives the first effects. Admin: `/skilltest`.
Cost: within the budgets of `FollowerFxTest`; looks only (no packet, entity or server work).
Pictures: `docs/previews/followers_redo_4.jpg`, `followers_redo_5.jpg`.
CHECKED in the game (run 52298548976, commit d0263da6a: unit, smoke and pictures green), stills only: `docs/previews/ingame/followers_redo_in_game_1.jpg` to `_5.jpg`. Movement, sound and multiplayer were not seen.
Fixed after those pictures: a big cloud or smoke puff right at your eye now thins out (`MagicMesh.sprite`, all follower attacks; it filled the screen in The Highest Perch); Black Noon's ring stays dark until it sinks into the ground; the light in the Crack of Stars is a tall gold curtain over its slabs. The first two were seen fixed in the game (run 52301497793). The third too (run 52303916985, `followers_redo_in_game_6.jpg`). `FILM_DAY=1` gives the preview film the daylight of the game's test pictures.
Changelog line: Six more follower attacks look better, among them the Crack of Stars and the Last Bulwark's golden dome.

## 2026-12-28: the six SSSR followers are in (owner: "Put it all in")
NEW
- Skills for Abyss Harpooner, Stormcaller Regent, Phoenix Vestal, Obsidian Juggernaut, Shadow Ronin and Starforge Artificer: 24 skills, 60 attacks, each with its own new model, effect and sound. Both Extras are passives; the attacks are in the Unique (7) and the Ultimate (3). Kits: `KitRowsSssr2`, texts `docs/owner/art/follower_rework/kits_sssr6.md`.
- 84 icons (only the Unique, the Ultimate and their attacks move), 62 sounds (own, no ElevenLabs), six "...'s Gift" advancements in the Unlimited Gacha tab, a skill rule `animeMultiverseUse...` per skill (made by the registry), the shop knows their skills.
- Damage elements: Harpooner water, Stormcaller lightning (weathercock wind), Vestal and Juggernaut fire (black pillars earth), Ronin darkness, Artificer fire (bull and poured night space, observatory light).
REPLACED
- The effects of Quarry Blow, Purple Vein (Granite Warden), Winter's Weave and Cross-Stitch (Frostweaver). Damage unchanged. No switch back to the earlier drawing of these four (only `followers.newEffects` = false).
FIXED
- `MagicMesh.tex` was a `byte[]` and could not go past texture 127: now a `short[]`. `SkillIconIndex.MAX_STYLED` 256 -> 512 (339 follower icons now; one too many switches them all off).
COST: at most 1200 quads for an Ultimate attack, 800 for the others, no memory per frame, one effect packet per cast as before.
TEST: `/skilltest`, `/gacha` tools as for the other followers; `[clientshot] [shot-looks]` shows these six.
Models: scripts run in Blender (`<card>/kit/make_kit.py` and `kit.blend`), not modelled by hand in its window.

## 2026-12-28: four SSSR attacks redrawn after the first in-game pictures
REPLACED (looks only, same damage and length): Five Cuts One Sound (a lone foe now stands in a ring of five strokes, five cuts cross it at once; with several foes as before), Bamboo Waits (the cut bamboo stays green until it dissolves, no flat black shapes), Curtain of Fire Fountains (one boiling wall with round heads instead of cones), Struck While Hot (bigger blow, stars and bursts).
COST: most faces at once 683 / 799 / 1175 / 646 (limits 800, 800, 1200 for the Ultimate, 800), no allocation per frame. TOOL: `film.py ... foe=8` shows a move against one foe, as the game test does.

## One foe is four marks (found in the real game) and the six UR in work
- A volley at one foe gets that foe four times from the game (`FollowerFxData.SHARE`). New `MagicMesh.foes()` = how many different foes the places stand for; `RoninMoves.fiveCuts` spreads its five strokes with it. `film.py foe=5` now does what the game does. All 35 older volleys were filmed that way: only Five Cuts, One Sound had piled up.
- In the game seen: Bamboo Waits and Curtain of Fire Fountains are fixed; Five Cuts was still piled up there and is fixed after that picture (not yet seen in the game).
- `KitRowsUr2` (six UR kits, not in `KitCatalog` yet), `kits_ur6.md`, rows in `bake_fx.py`; the makers' tools in `v3/magic/wip_ur6/`. Previews only until the owner says yes.
- The six UR are finished as previews: 60 attacks (`v3/magic/wip_ur6/<key>/` magic, fx, paint, times, sheet), 90 icons (`icons/<card>/`, `gallery_10`), 60 sounds (`v3/sounds/ogg_ur6/`, nobody has listened yet). All pass the maker's check; most faces at once: 1252 (carousel) and 1207 (walls), aim 1200, hard stop 2600. Not in the mod until the owner says yes.

## The six UR followers have their skills (owner: "Put all six in")
- NEW: `KitRowsUr2` in `KitCatalog` (Dragonbane Templar, Tempest Archon, Verdant Oracle, Nightfall Huntress, Titan of Ash, Celestial Lancer: 3 passive Extras, 1 Unique with 7 attacks, 1 Ultimate with 3 each), 60 moves with own models (Blender by script), pictures (`magic_kit_*`, `magic_sign_*`), poses and sounds, 90 icons (72 moving), 6 gift advancements, damage types in `FollowerElement`.
- CHANGED: Struck While Hot throws a fan of flames through the foe (was a weak hit); Five Cuts, One Sound stands apart round a lone foe. REPLACED: nothing else. KEPT: all older attacks, settings (`followers.newEffects`, `followerSounds`, `skillIcons.newFollowerIcons` bring back the stock effects, sounds and icons), `/skilltest` works from the catalog and covers all twelve new skills and their attacks.
- Worst case for each cast: up to 1200 faces for an Ultimate, 800 for a Unique attack, one effect packet and one sound packet to those near; no entities, no allocation per frame.
- Generated strings over about 5000 characters break `CanonGrimoireAssetsTest` (regex stack): `TemplarModels` is cut into pieces of 600.
- NOT CHECKED: the sounds by ear, movement and multiplayer in the game.
- SEEN IN THE GAME (commit `9ca03158b`, server test, unit tests and game pictures green): `docs/previews/ingame/followers_ur6_*.jpg`. Five Cuts, One Sound and Struck While Hot now show properly round one foe. Weak: The Lyre Plays Itself (low walls), First Prize for Everyone and Hunter's Blind (small), Every Scale They Ever Took and One Barrel of Dragon Oil (hide the follower).

## Merged into the main line (7.89.0)
`MagicMesh`: the numbers 107 to 142 are the followers' as written here; Painting Magic's `KIT_PAINTING_TWO` moved from 107 to 143. Next free: 144 (solid sheets need an odd number). Seen in the real client after the merge.

## The last 90 older attacks have their own effects (owner: "Start the 90", then "Yes" to putting all of it in)
- NEW: own models, pictures, follower moves and sounds for the 90 attacks that still played a stock effect: Stonehide 4, Moonblade 4, Gale Lancer 4, Cinder Sage 4, Aurora Maid 4, Void Fletcher 7, War-Doll 7, Dawnbreaker 10, Winterfang 10, Crimson Sovereign 18, Veil Empress 18. What each shows: `docs/owner/art/follower_rework/new_effects_4.md`. Code `StoneMoves` ... `VeilBMoves` with their `*Models`, sheets `magic_kit_*` / `magic_sign_*` (texture numbers 144 to 169; next free: 170), `FollowerFx.TABLE` 446 -> 536 (append only).
- REPLACED: the stock shapes these 90 played, and the drawing of five UR attacks: The Lyre Plays Itself, First Prize for Everyone, Hunter's Blind, Every Scale They Ever Took, One Barrel of Dragon Oil.
- FIXED: the Crimson Sovereign's sword floated beside the hand (pivot at the feet; now in `STAFFS` of `bake_looks.py`, look baked again). The String Breaks took its brightness from whichever Templar attack was drawn before it.
- KEPT: names, damage, damage types, icons, cooldowns, gifts, every older effect. Settings: CLIENT `followers.newEffects`=false brings the stock effects back, SERVER `followerSounds`=false the silence. No setting for the first drawing of the five UR attacks.
- ADMIN: `/skilltest` and `/multiverse gacha effect <move>` cover all of them, nothing new needed. No new content, so no new advancements.
- COST: at most 1200 faces for an Ultimate attack, about 800 for the others (highest: glaive sweep 756, cleansing tea 897, halo blade orbit 832), hard stop 2600; no memory per frame, one effect packet and one sound packet per cast to those near, no entities. Sounds +1.8 MB (`FollowerSoundsTest` limit 11.5 -> 14 MB).
- MADE WITH: models by scripts run in Blender (`<card>/kit/`, `.blend` beside them), not modelled by hand in its window; silk, water, light, smoke and flames are drawn in code. Sounds made with our own script (`v3/sounds/make_sounds_old4.py`), no ElevenLabs.
- NOT CHECKED: the sounds by ear, movement, damage feel and multiplayer in the game.
- Changelog line: 90 older follower attacks get their own models, effects and sounds: no follower attack plays a borrowed effect any more.

CHECKED IN GAME (commit 446cf3001): server smoke test, unit tests and client pictures green; all 95 new/redrawn attacks and 15 cards pictured.
Weak in the pictures, not fixed yet: Star Shot barely visible; Dark Star Arrow reads as a flat purple strip; Daybreak Cleave cloth looks like a blue hill;
Full Moon Draw like a purple mound; Rekindle and Rose Thorn Snare very small; Thousand Cut chunky red shards; Petal Shot blossom hides the foe;
Silver Gale curtain can fill the view of someone standing close on that side.
