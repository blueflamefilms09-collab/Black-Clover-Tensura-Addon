# Lane AVATARS: Creator of Avatars (hand-over text for main)

**Status, 2026-12-27.** Done and merged by main for 7.66.0 at 0b91428df (build, smoke and shot green, menu pictures looked at). Not proven: play by a person, sound, feel, real multiplayer; 12 of the 15 race portraits were seen on the icon sheet only, not in the menu.

Branch `claude/lane-avatars`. Brief: `avatars_path/` (OWNER_SPEC.md wins over AVATARS_PATH.md). God of Avatars is NOT built (waits for main's word).

## Slice 1: records and bodies

### NEW
- Unique skill **Creator of Avatars** (`creator_of_avatars`): Make Avatar (press twice within 10 s), Deploy, Dismiss. Sneak + Deploy or Dismiss chooses the avatar. Dismiss takes the avatar you look at (8 blocks) first.
- Avatar records in world data (`AvatarRoster`), bodies are Tensura `CloneEntity`: own name, plain leather clothes, half the maker's health and attack, Human.
- Stored whole (wounds, gear, growth) and restored, also from an unloaded chunk; a stale body left behind is refused when it loads.
- A killed avatar is gone; its place opens after 7 real days (60 s with `avatarFastTest`).
- Sold as a Unique skill scroll by the Old Witch; rolled only for a buyer with Body Double mastered and 300,000 max EP. Skill-name colour, animated icon, advancement "More Than One Life".

### REPLACED
Nothing.

### KEPT
The old Avatar companion system (`avatar/*`, Genesis Core) is untouched. No id removed or changed.

### Admin and settings
- `/skilltest grant <player> creator_of_avatars` (and the rest of /skilltest).
- `/avatarpath list`, `/avatarpath name <number> <name>` (own avatars); `/avatarpath admin grant|list|age <seconds>|clear <player>` (level 2).
- SERVER `anime_multiverse/avatars-server.toml`: `avatarsPath` (true), `avatarMaxSlots` (0 = rules), `avatarFastTest` (false).

### COST (worst case)
Slice 1 places: 1, up to 3 at full mastery (the ladder adds the rest in slice 4). Per avatar out: one vanilla-tracked entity and one body save every 5 s (100 players x 3 = 300 bodies = 3 saves a tick). No mod packets, no quads of our own. Key presses: one index look up per loaded level.

### TESTS
`AvatarRulesTest` (the pack's), `AvatarRecordsTest`; smoke `avatarpath.skill/store/body`.

### CAVEATS
- The first CI run showed gear lost on store (Tensura loads equipment from its inventory container); fixed in the next push.
- Nothing was played in a game.
- Avatars use Tensura's own clone AI (follow/stay by right-click) until Orders (slice 2). Claims, PvP, teams and friendly fire are slice 8.
- Before the Carry step exists (slice 4), Dismiss keeps everything the avatar holds.
- The preview shows race and cost only: no medium or trait exists before slices 4.
- A dragon-ball wish for "any skill" can still grant it (a chosen wish, not the random pool).

## Slice 2: Focus and Return, Orders, the awake limit

### NEW
- **Focus** (mode 4, or `/avatarpath focus <n>`): your camera moves to the avatar and your keys and mouse steer it (walk, sprint, jump, hit). Your real body stays put, can be hurt, and you are warned. Your own interactions (attack, use, break) are blocked while focused.
- **Return**: the same mode again, the key **comma** (rebindable, "Return from avatar"), or `/avatarpath return`. Ends by itself if the avatar dies, is dismissed, gets too far, you die, log out, change dimension, or the server stops.
- **Orders** (mode 5, or `/avatarpath order <n> follow|hold|guard|retreat`), saved with the avatar.
- **Awake limit**: at most 3 avatars out at once; an avatar made above the limit is born stored.

### REPLACED
Nothing.

### Admin and settings
`avatarAwake` (3), `avatarFocusRange` (48, 16 to 64). No new game rule; `/skilltest` covers the skill.

### COST (worst case)
Per focused player: one input packet up to the server each tick (about 10 bytes), one look up per tick, at most one short hit ray a second. 100 players focused = 2,000 small packets a second in, none out per tick. No quads.

### TESTS
`AvatarRecordsTest.ordersCycleAndReadBack`; smoke `avatarpath.order`.

### CAVEATS
- **Focus, steering and the camera were never tried in a game.** They need a real client; the server smoke test cannot check them.
- Focus only reaches avatars within 48 blocks (64 at most). Seeing further would mean moving the real body, which the spec forbids. Owner decision if this is not enough.
- While focused you can attack with the avatar but not break, place or use anything with it, and it uses no skills.
- Orders "train" and "work" come with growth (slice 4).
- While focused the real body does not fall or get knocked back on the server (the client only reports movement for a body it is looking through). Damage is full.

## Slices 3 to 8 (the rest of the skill, one build)

**NEW:** shared skills (allowed list); Mind Hub (without it a hurt avatar makes you sick while you steer it); Personas (calm retreats, fierce attacks) with a short chat line; Karma and the nine-step ladder; random trait from the second place, one of three at 1,100,000; 15 race families with medium item tags and Tensura's evolution requirements (1.5x, 2x last step); 30 s of pending death with a vessel change (totem, off hand, returns as a Wight); Avatar Cloud; Projection; friendly-fire, team and PvP rules, BalanceLaw damage, legion limit, race signature strike; the Mind Web screen (skill mode 6 or `/avatarpath web`) with the icons; three advancements.
**REPLACED:** nothing in the mod. Inside this skill: instant destruction on death is now the 30 s pending death; places now follow the ladder.
**KEPT:** the old Avatar companion system, every existing id.

**Admin:** `/avatarpath admin grant|list|age|clear|karma <player> <points>|unlock <player> <0-9>|evolve <player> <n>|ready <player>`; players: `/avatarpath web|list|name|focus|order|return|do <action> [n] [word]`.
**Settings** (`anime_multiverse/avatars-server.toml`): avatarLadder, avatarLossDays, avatarProjectSeconds, avatarCloudSlots, avatarPower, avatarPersonaChat, avatarSharedSkills, avatarTraits (plus the earlier ones). Data tags: `avatar_medium/<family>`, `avatar_vessel`, `no_avatar_cloud`.

**COST (worst case):** at most 3 bodies awake a maker (setting); per body a save every 5 s and one strike every 8 s; once a second a look at each online player's records (9 at most); screen: one packet to one player per click, clicks limited to one in 4 ticks; no chunk loading, no new entity types; 12 particles a strike.

**TESTS:** AvatarRulesTest, AvatarRecordsTest; self-tests `avatarpath.skill|store|body|order|growth|cloud`.

**CAVEATS / not included:**
- Nothing was played by a person. The screen was never seen in a game (only the mock-up was approved).
- Projection lends health, attack, armour, speed and the avatar's traits. It does not copy the avatar's look or gear items (left out so nothing can be duplicated), its race skills, or use a separate capped magicule pool.
- (Done later: the God of Avatars and Convergence, see the last sections.) The start-race list tag is not built.
- Evolution: only EP requirements are scaled 1.5x/2x; requirements only a player can meet keep an avatar from evolving without the admin command. Only the default evolution branch is taken.
- "Customize" chooses the race family; no face or body editing and no stat budget.


## Possession, naming and skill picking (user feedback)

**NEW:** Possess / Return (mode 4 of the wheel, Possess button on the Mind Web, comma key to come back): your body waits as a still clone, you stand in the avatar's place with its gear, health, strength and traits; your inventory is kept in your player data and given back. A blow to your waiting body pulls you back; death inside an avatar costs the avatar (30 s pending), not you. Items picked up inside are left on the ground where the avatar stands. Name button on the Mind Web (type, Enter). Skills tab: give or take each shareable skill per avatar (your Common, Extra and Resistance skills plus `avatarSharedSkills`; `avatarPickCommonExtra=false` limits to the list). Race: the arrows under "New avatar" (other races need the Customize step; admin: `/avatarpath admin unlock <player> 9`).
**REPLACED:** skill mode "Focus" is now "Possess"; steering from afar stays as the screen's Watch button.
**CAVEATS:** based on Tensura's own Possession and Body Double (TR Nightmares' code is not in this repo's build, not read). Your race and skin do not change while possessing; Curios/accessory slots and food stay yours. Server test `avatarpath.possess` covers the inventory round trip with a stand-in player; not played by a person.

## God of Avatars (Ultimate, id god_of_avatars)

**NEW:** reached by itself when Creator is mastered, the whole ladder is bought, max magicule is 2,000,000 and one avatar has evolved twice (checked every 5 s); replaces Creator, avatars come along. 12 places, awake x2, damage x1.75 and class GOD, boss limit 4 %, lost place 2 days, Projection double length, twice a day, two forms at once, Cloud 27, cheaper/faster Deploy, God's own EP/medium/evolution numbers. Modes Legion, Barrage, Body Swap, Two Faces, Convergence (setting `avatarNovel`, off); Power Lending and the live Map from the Mind Web (black violet and gold); Mind Fortress passive. Advancement `skills/avatar_god`.
**ADMIN:** `/avatarpath admin god <player>` (ladder + skill at once).
**COST:** no per-tick work; once a second one box query per running Two Faces; Legion/Convergence move at most 12 bodies per press; the open Map sends one packet every 2 s to that player.
**CAVEATS:** server test `avatarpath.god` covers only the evolution and place count; Legion, Barrage, Body Swap, Two Faces, Lending, Fortress and the screen have no test and were not played. Mode icons use the generic skill icon. Power Lending lends the other body's intrinsic skills and signature strike.

## Follow-up: power tests, branch choice, icons

**NEW:** server test `avatarpath.powers` (Legion and back, Two Faces numbers, Power Lending, Mind Fortress, Barrage, Body Swap's avatar side); Evolve offers the choice when a race leads to more than one; God power icons on the Powers buttons (from the pack's painter).
**CAVEATS:** the test player cannot be teleported, so your own side of Body Swap is not tested; branch choice and the screen are not played.

## Painted bodies and looks (owner approved the first six on the preview, 2026-12-23)

**NEW:** elf, orc, ogre, beastfolk, daemon and lizardman avatars wear their own painted body and head pieces; Mind Web > Look sets hair (8), eyes (6) and height (85-115 %) after Customize. The birth leather clothes are not drawn on them; other armour is. Server test `avatarpath.look`, unit test `AvatarLooksTest`.
**KEPT:** `avatarPaintedBodies=false` gives every avatar your own skin as before. The nine other races keep your skin until their bodies are approved.
**COST:** one small packet per avatar when a player starts seeing it; textures built once per race and colour choice.
**CAVEATS:** head pieces were built by script, not Blockbench. Sitting and crouching poses of a painted avatar were not looked at.

### Group 2 (owner approved the preview, 2026-12-23)
**NEW:** painted human, goblin, merfolk, harpy, slime and dwarf bodies. New goblins start at 85 % height, new dwarves at 92 %.
**CHANGED:** human avatars (the default) now wear the painted human instead of your skin; `avatarPaintedBodies=false` restores your skin for all.
**CAVEATS:** harpies have feathers but no wings. Giant, wight and vampire still wear your skin.

### Group 3 (owner approved the preview, 2026-12-23)
**NEW:** painted giant, wight and vampire bodies, so all 15 races are painted. New giants start at 115 % height.
**KEPT:** `avatarPaintedBodies=false` restores your own skin.

### Creation screen (owner asked for a real menu, 2026-12-24)
**NEW:** a workshop screen with a turning preview, race list, name, hair, eyes, height, build, skills to give, and the list of abilities the avatar will have; the same screen edits an existing avatar (Customize). The make key and the free places on the Mind Web open it.
**REPLACED:** the one-press / two-press creation and the "New avatar" arrows and "Look" arrows of the Mind Web.
**COST:** nothing per tick; one packet per click. **Looks still need the Customize step** (admin: `/avatarpath admin unlock <player> 9`).

### Fine-tuning pass over the whole skill (2026-12-24)
**FIXED (it did not work before)**
- Create with the name left blank broke the creation after the magicule was paid.
- Giving a skill with a long id (such as Abnormal Condition Resistance) did not fit the button packet.
- Kills only refilled an avatar's current energy, never its maximum, so it could not reach the EP an evolution asks for.
- Tensura answers some evolution requirements for players only (bosses, carried and used items, awakening, name). An avatar now answers with its own boss kills and its name, and with its maker's items and awakening. These stand-ins are our choice, not Tensura's rule.
- Possessing an avatar while wearing armour or holding a weapon subtracted your own gear from the avatar's numbers.
- A calm avatar that came home hurt never took its order up again: it now does at 80 % health.
- A fierce avatar lost its temper on every deploy, Legion and return from Watch.
- Quick clicks were dropped: now 12 clicks a second a player (was one in 4 ticks).
- Typing a name and then choosing another avatar renamed the wrong one.
- Evolving during a Projection copied the borrowed strength into the avatar.

**NEW:** the server's answer to a button shows on the screen itself; the workshop stays open with your choices when a creation is refused; it names and shows the medium item; the ladder explains each step on hover; the Cloud tab shows its items; "not ready to evolve" says what is missing; kills made while you possess an avatar earn it Karma; Legion bodies stand apart; the God's workshop wears the God's colours.
**REPLACED:** the button layout of the Avatar tab (all actions stay visible while a trait waits to be chosen).
**KEPT:** every id, setting, command, price and saved avatar.
**COST:** nothing new per tick; a hurt check inside the existing 5 s look at each body; the state packet grows by at most 27 small item entries.
**TESTS:** new `selftest-avatarpath.tune`; `possess` and `powers` extended.

### Play-test fixes: real possession, brains, quests, essences, Soul Forge (2026-12-24)
**FIXED**
- Possess left the avatar standing beside you: its body was saved but never taken out of the world. Now you take its place, look like it (first and third person), carry its bag, and any skill mode except the menu brings you back.
- An avatar kept a target for ever. It now lets go of what it may not hurt, and of what it could neither hurt nor was hurt by for 10 s.
- "Consume 5 X" counted only the maker. Now what the avatar eats or drinks counts, feed it with a right click or put the items into its bag: it consumes them itself, or Evolve uses them up.

**NEW**
- Two keys: `-` Make an avatar, `=` Avatar Menu (rebindable). The workshop closes to the game, not to the menu.
- Any starting race of the server's reincarnation list, other mods' included. Race and looks are free from the first avatar.
- Avatars are drawn through the game's own player renderer with their race set, so layers other mods draw for that race can show.
- Birth: a weapon (choice of 9), 16 bread, a random trait, 25 % for a random Unique Skill (from Tensura's reincarnation list), 50 % at each evolution. You may lend Unique Skills (2 per avatar).
- Essences: Fire / Ice / Lightning Dragonborn (Ice and Fire: 1 dragon heart, or 8 flesh, blood, scales or bones) and Chimera (1 daemon core or 6 Tensura beast parts). A heart gives 4 skills of the element, parts 2, plus resistances and a likelier Unique Skill. Tags `avatar_essence/<name>_heart|_parts`.
- They fight with their race's, trait and lent skills, heal, buff, leap; passives stay on.
- A new avatar wakes up about 1,000 blocks away (Overworld-like worlds), guards there and keeps its surroundings awake while you are online.
- Map page for everybody: the ground round the avatar, you, distance, direction, what it does.
- Quests page: each avatar wishes to see a place (ocean, mountain, snow, desert, jungle, village, labyrinth, Nether, End, Hell). It completes by itself when the avatar, or you inside it, is there or near; it is also looked at when you dismiss it. Reward 25,000 Karma and EP; a new wish after 10 minutes. Avatars on Follow go through portals with you.

**REPLACED (owner asked)**
- The Soul Forge and the Genesis Core no longer make the old companion Avatars. A mastered Unique Skill of this mod becomes its Ultimate only at a Soul Forge, with a Genesis Core holding a part of your own soul (use the core: 5 hearts) and an offering per skill. This covers New Order, Creator of Avatars, the Dragon Ball and Beast Will pairs and all others of the evolution table.

**KEPT:** old companions already made, their code and ids; `forgeMakesAvatars=true` brings their creation back, `evolveAtForge=false` the evolution by itself (anime_multiverse/avatar-soulforge-server.toml, also `evolutionOfferings`, `soulHealth`).
**SETTINGS:** avatarFreeCustomize, avatarSpawnDistance, avatarFarAwake, avatarStarterGear, avatarUseSkills, avatarPickUnique, avatarUniqueLimit, avatarBirthTraits, avatarBirthUniqueChance, avatarEvolveUniqueChance, avatarQuests, avatarFollowPortals; client: avatarPlayerLook.
**ADMIN:** `/avatarpath admin quest <player> <number> <quest>|complete`, `/avatarpath admin unique <player> <number>`, `/skilltest forge <player>` (soul core and offerings).
**ADVANCEMENTS (skills tab):** avatar_quest, soul_core, soul_forge_evolved. Written by hand in the generated format.
**COST:** each loaded avatar: one look per 10 ticks, at most one skill per 2 s; per 5 s one quest look (5 biomes or the structure lists of 49 loaded chunks). Far avatars: 16 areas of 3 x 3 chunks on the whole server at most. A landing loads one chunk at a time, 4 tries. Map: 2,304 height reads and about 9 KB per 2 s, only for a player with that page open. Drawing: one player model per avatar in view.
**TESTS:** new `selftest-avatarpath.life` and `selftest-avatarpath.forge`; `possess` extended by them.
**CAVEATS:** nobody played this yet. No other mod (Ice and Fire, TR Nightmares, Mysticism) was installed: their item ids and race looks are untested; a race mod that draws features on top may double our own ears or horns (`avatarPaintedBodies=false` leaves only theirs). The whole far landing is not tested end to end. Few monsters spawn round a far avatar while no player is near.

### After the first in-game pictures (2026-12-24)
**FIXED:** dungeon bosses dropped no Genesis Cores while `soulCoresEnabled` was off (its default), so a core could only be crafted; they drop now whenever `evolveAtForge` is on. The core was so large in first person that it hid the view. A possessed body showed the plain birth leather. Help texts of Quests and Essence left their frames.
**WAITING FOR THE OWNER'S YES (preview only, not in the mod):** 10 hairstyles, 6 more outfits with free colours, flapping daemon wings (the owner wants changes to these first): `docs/previews/avatar_looks/styles`. Built by script (rule 15 fallback), not in Blockbench.

### Undead wight (owner approved the preview, 2026-12-24)
**REPLACED:** the look of wight avatars: half skull, bare ribs with a soul light, a skeleton arm, torn hood. **KEPT:** the old look with `avatarUndeadWight=false` (client).
**FIXED:** ears, horns and hoods of avatars stayed up in the air when the avatar crouched.
**COST:** at most 11 small boxes on a wight in view. **CAVEAT:** built by script, not in Blockbench.

### Looks, second round (previews, 2026-12-24; the wings and both groups 1 were approved with "Add all of these" and are wired below)
Owner's notes: many more outfit types in the D&D manner, hairstyles players really wear, the daemon wings look and move badly. All in `docs/previews/avatar_looks/styles/`, drawn by script (not in Blockbench).
- **Daemon wings:** `make_wings.py`, `sheet_wings2.png`, `daemon_wings2.gif`. Arm, forearm, thumb claw, four fingers; the skin is stretched by scaling bones (`GeoAnim` has scale tracks). Folded, flap, glide.
- **Outfits group 1:** `make_classes.py`: paladin, assassin, berserker, mage, samurai, druid (19 to 32 boxes each). Group 2: archer, ranger, warrior, sorcerer, ninja, rogue with more shape. Group 3: cleric, monk, bard, warlock, necromancer, artificer. The earlier six stay.
- **Hair group 1:** `make_hair2.py`: fluffy, middle part, undercut, wolf cut, twin braids, hime cut. Group 2: curly, locs, mohawk, side braid, high ponytail, messy bun. The earlier ten stay.
- **To settle when wiring:** capes and long hair must sway with the walk; which hairstyles show under a hat or hood; slim arms.

### Hairstyles, outfits, cloth colours and daemon wings (in the mod, 2026-12-24)
**APPROVAL:** the owner answered "Add all of these" to: add the new wings, these 6 outfits and these 6 hairstyles. The first 10 hairstyles and 6 outfits are in too: the owner was told they stay, but gave no separate yes to each of them.
**NEW:** hairstyle (16), outfit (12: Kimono, Knight, Noble coat, Mage robe, Rogue, Fighter, Paladin, Assassin, Berserker, Wizard, Samurai, Druid), main cloth and trim colour (12 each, also on the race's own coat) and headgear on / off, in the creation screen and under Customize (new tab Outfit). Daemon avatars have wings: folded on the ground, one stretch about every 9 s, beating in the air and in a fight, spread when falling. Backs of outfits (capes, scarf, pelt) lift with the walk. "Own" is choice 0 everywhere, so avatars made before look as they did, apart from the wings.
**REPLACED:** nothing. **KEPT:** every race body; ears, horns, snouts and beards stay on under a new hairstyle. The undead wight keeps its skull face.
**RULES:** the hairs above a hood, hat or helmet (Assassin, Berserker, Wizard, Samurai) are hidden while the headgear is on. Real armour hides the outfit pieces it covers, a helmet hides the headgear.
**Admin and settings:** `/avatarpath admin style <player> <number> cut|outfit|main|trim|hat|hair|eyes|height|build <choice>` (no ladder step needed); client setting `avatarDaemonWings` (false = no wings). Advancement: the existing `avatar_customize` stands for this; no new one.
**COST (worst case, per avatar in view):** outfit at most 32 boxes, hairstyle at most 68 (Spiky; the others at most 17), wings 202 quads, and no server work per tick. Style: 5 small numbers more in the look packet, sent when it changes or comes into view. Textures: made once per look, all dropped past 256 (about 5 MB).
**BUILT BY:** script (`bake_styles.py`), rule 15 fallback, not in Blockbench.
**TESTS:** `AvatarLooksTest` (files, key colours, range, old saves), self-test `avatarpath.look` (style through the packet).
**CAVEATS:** long hair does not sway. Next, preview first: outfits groups 2 and 3, hair group 2 (lists above).

### Looks, third round: hats for everyone, outfits and hair group 2 (in the mod, 2026-12-24)
**APPROVAL (owner):** the six outfits of group 2 ("the rest of them are actually good", with the archer hat to fix) and the high ponytail ("one of the best ones"). The owner asked for curly, locs, messy bun, mohawk and side braid to be reworked: the reworked ones are in, their pictures were sent, no yes yet.
**NEW:** outfits Archer, Ranger, Warrior, Sorcerer, Ninja, Thief (18 in all); hairstyles Curly, Locs, Mohawk, Side braid, High ponytail, Messy bun (22 in all); **any hat with any outfit**: the row "Hat" has the outfit's own, none, and 12 hats (`AvatarLooks.HAT_NAMES`). A hat takes the cloth and trim colour.
**REPLACED (asked for):** the big shoulders of the paladin, assassin, berserker, samurai and druid (now one low slim plate or layer), the archer's hat. Headgear on / off became the hat choice: 0 is still the outfit's own and 1 still none, so saved avatars look the same.
**HAIR UNDER HATS:** `bake_styles.py` gives every hairstyle two more versions: `head_hat` (nothing above y 29.4, for a hat with a brim) and `head_band` (room for a circlet). Hoods and full helmets hide the 3D hair. Horns, ears and crests of a race that would stand through a hat are left out under one. `check_hats.py` measures that no closed hat lets the head through and draws `sheet_hats.png` and `sheet_mix.png`.
**Admin:** `/avatarpath admin style <player> <number> hat <0-13>`, `outfit <0-18>`, `cut <0-22>`. **COST:** outfit and hat together at most 32 boxes, hair at most 68 as before; no server work per tick.
**BUILT BY:** script, rule 15 fallback, not in Blockbench. **TESTS:** `AvatarLooksTest` (every hat has its files, own / none / named hat, hair versions). **CAVEAT:** long hair does not sway; the crystals of the sorcerer stand still.

### Outfits group 3: cleric, monk, bard, necromancer (in the mod, 2026-12-24)
**APPROVAL:** the owner saw the preview sheet and answered "Add all four" to: put these four outfits into the mod. After that the cleric's sun ring became solid blocks and the bard's cap got a taller band.
**NEW:** outfits Cleric, Monk, Bard, Necromancer (choices 25 to 28) and their headgear Sun ring cap, Straw hat, Plumed cap, Bone crown hood (hat choices 14 to 17), all appended last, so saved avatars keep their looks. Any hat goes with any outfit. **REPLACED:** nothing. **KEPT:** everything.
**TEST IT:** `/avatarpath admin style <player> <number> outfit 25` (to 28), `... hat 14` (to 17). **BUILT BY:** script (`make_classes3.py`), rule 15 fallback, not in Blockbench. **COST:** no server work; at most 50 boxes per avatar, like the outfits before. **NOT DONE:** no wearable armour of these four.

### Sorcerer types and the twelve class armours (in the mod, 2026-12-24)
**APPROVAL:** the owner saw both previews and the list of buffs, and answered "Add both" to: put the six sorcerer types and the 12 armours with these buffs into the mod.
**NEW, outfits:** Rune, Swarm, Ember, Storm, Star and Hex sorcerer (choices 19 to 24; the crystal Sorcerer stays). Their tablets, beetles, flames, bolts, moon and skulls circle the avatar once in 40 s, bob and glow.
**NEW, armour:** 12 sets, 48 pieces, for players, avatars and anything else that wears armour. Put it on an avatar by sneaking and right-clicking it (its inventory). Worn model, own icon, shaped recipe, engravings, enchantable, in the armour tab.

| Set | Class | Full set | Points | Made from |
|---|---|---|---|---|
| Dawnward | Paladin | 15% less damage taken, 1% health every 3 s | 20 | diamond, gold block |
| Nightfang | Assassin | 30% more damage from behind | 15 | leather, ender pearl |
| Bloodtusk | Berserker | up to 40% more damage the lower your health | 17 | iron, bone block |
| Tidewarden | Mage | 1% of max magicule a second | 15 | leather, nautilus shell |
| Oni Guard | Samurai | 20% faster attacks | 20 | diamond, redstone block |
| Heartwood | Druid | 3% health every 3 s on grass, moss, podzol or leaves | 15 | leather, honey block |
| Skyfletch | Archer | 25% more projectile damage, 60% less fall damage | 15 | leather, spectral arrow |
| Wildstalker | Ranger | 15% faster, night vision | 15 | leather, emerald |
| Ironbreaker | Warrior | 6 more armour, 30% less knockback | 20 | diamond, iron block |
| Voidrune | Sorcerer | 20% more magic damage | 15 | leather, ender eye |
| Lotus Shade | Ninja | 40% stronger jump, 12% chance to dodge a hit | 15 | leather, phantom membrane |
| Coinveil | Thief | 25% chance of one more of each plain drop, mobs notice you sneaking at half the distance | 15 | leather, gold block |

Two or three pieces give half; two pieces each of two sets give both halves (night vision comes with two pieces). The tooltip shows the server's numbers. Every number is mine, none was tested in play: judge the balance.
**REPLACED:** nothing. **CHANGED:** a helmet alone is drawn on an avatar now (it was not). The left arm and leg of the follower armour items are drawn mirrored, as in their approved previews (the mirror flag in their files was ignored).
**FIXED after the first in-game pictures:** the worn-model library drew a random stand-in (apron, shoes, side locks) over armour that has its own model; it skips the class armours and the follower armour items now (`ArmorItems.isLibraryArmor`).
**Admin and settings:** `/classarmour give <player> <set|all>`, `/classarmour avatar <player> <number> <set>` (level 2; what the avatar wore is gone). SERVER `anime_multiverse/class-armour-server.toml`: `setBonus`, `bonusPercent` (0 to 300), `twoPiecePercent`. Attribute bonuses follow a changed setting when the armour is put on again.
**Advancements:** `skills/class_armour` and one per set under it, beside the avatars.
**SAFETY:** Coinveil never doubles gear, trophies, anything with a rarity or its own data, nor drops of players and avatars.
**COST (worst case):** server: a look at four armour slots per hit, per kill, per mob that looks for a sneaker and per change of armour, plus once a second per player and per avatar; no entities, no packets of its own. Client: at most 50 boxes for a full set (Bloodtusk) and 26 for a sorcerer outfit, only in view; one baked model per set and slot.
**BUILT BY:** script (`bake_armours.py`, `bake_styles.py`), rule 15 fallback, not in Blockbench or Blender.
**TESTS:** `ClassArmourFilesTest`, `AvatarLooksTest`, self-tests `classarmour.player`, `.avatar`, `.drops` (in the smoke list).
**CAVEATS:** a daemon's horns or an elf's ears stand through a closed helmet. Next, preview first: outfits group 3 (cleric, monk, bard, warlock, necromancer, artificer).

## Tilted parts lean the right way in the game

The game's model drawer turns boxes the other way about x and z than Blockbench and the preview renderer do (`GuideGeoRotationTest`, `tools/npc_redo/to_game.py`). Every avatar part was baked with the
preview's signs, so feathers, collars, skirts, hair strands, horns and crests leant the opposite way in the game from the approved pictures. The 12 class armours (own models, drawn by `GachaBodyParts` with the same signs) had the fault too; `bake_armours.py` converts them now. `bake_styles.py` now
converts each file as it is written; the 75 `pmx_avatar_*` files differ only in those signs (and the race files in their inner name). No cost: the same boxes are drawn. New check: `avatarPartsLeanTheWayThePreviewShowed`.

### Outfits warlock and artificer (in the mod, 2026-12-24)

**APPROVAL:** the owner saw the preview sheet and answered "Add both" to: put the warlock and artificer outfits into the mod.
**NEW:** outfits Warlock and Artificer (choices 29, 30) and their headgear Ram horn band and Goggles (hat choices 18, 19), appended last; hair shows above and below both bands. **REPLACED:** nothing. **KEPT:** everything.
**TEST IT:** `/avatarpath admin style <player> <number> outfit 29` (or 30), `... hat 18` (or 19). **BUILT BY:** script (`make_classes4.py`), rule 15 fallback, not in Blockbench. **COST:** no server work; at most 40 boxes for clothes and hat.
**NOT DONE:** wearable armour for the last six classes (cleric, monk, bard, necromancer, warlock, artificer).

### Six more class armours: cleric, monk, bard, necromancer, warlock, artificer (2026-12-24)

**ASKED:** "make armours with buffs for the six new classes", then "push what you have so far to the main". The owner was sent the preview sheet and has not commented on the looks.
**NEW:** 6 sets, 24 pieces, with their own designs (not the outfits), worn models, icons, shaped recipes, engravings, enchantable, in the armour tab. Players, avatars and mobs can wear them.

| Set | Class | Full set | Points | Made from |
|---|---|---|---|---|
| Sunvow | Cleric | 30% more from every healing, 25% less damage from the undead | 17 | iron, glowstone |
| Stillpeak | Monk | bare hands: 6 more damage, then 30% on top | 17 | iron, mossy cobblestone |
| Larksong | Bard | Speed I and Strength I for the wearer, their team and their avatars within 8 blocks | 15 | leather, jukebox |
| Gravebloom | Necromancer | each kill gives back 15% health and 5% magicule | 15 | leather, soul lantern |
| Hexbound | Warlock | 20% of the damage taken goes back, the attacker is weakened for 4 s | 17 | iron, crying obsidian |
| Cogwright | Artificer | digs 25% faster, worn and held gear mends 2 points every 3 s | 17 | iron, piston |

Two or three pieces give half. **REPLACED:** nothing. **KEPT:** the first 12 sets, unchanged. **Admin and settings:** as before (`/classarmour give <player> <set|all>`, `/classarmour avatar ...`, `anime_multiverse/class-armour-server.toml`). **Advancements:** one per set, and `skills/class_armour` counts them.
**COST (worst case):** server: a look at four armour slots per hit, heal and kill; a bard searches a box of at most 16 blocks around them every 3 s and cheers eight friends at most; no entities, only vanilla effect packets. Client: at most 67 boxes for a full set (Gravebloom).
**BUILT BY:** script (`make_armours2.py`, `bake_armours.py`), rule 15 fallback, not in Blockbench or Blender. **TESTS:** `ClassArmourFilesTest`, self-tests `classarmour.player`, `.avatar`, `.six`. **CAVEATS:** seen in game pictures on avatars, front and back (system_avatars_44 to 49), and on a player for Gravebloom and Cogwright only; the numbers are untested in play. No version bump or changelog entry.

## Lag: what was found and what is new
The owner's log of 2026-12-24 (7.38.0) shows about 3 ticks a second for 91 s (09:20:32 to 09:22:03), but not what caused it. **NEW:** when the server falls under about 13 ticks a second, the log gets a "lag note": time per tick, the slowest worlds and the slowest kinds of entity, of every mod (`perf/LagNotes.java`). Admin: `/multiverse perf lag` takes a sample now (chat and log). Setting: `lagNotes` in `anime_multiverse/performance-common.toml`. **NEW:** self-test `avatarpath.load` measures what one fighting avatar costs per tick and fails above 3 ms. **FIXED:** the log warning about a missing human avatar model.
**COST (worst case):** not sampling, one flag read per entity tick; sampling, two clock reads and one map look-up per entity tick for 100 ticks, at most once a minute; no packets, no entities.

## Finishing the skill: borrowed powers, Train and Work, Convergence (2026-12-24)

**ASKED:** "fully finish everything in this. So that the skill is fully functional."
**NEW:**
- Order **Train**: stays around its spot, attacks monsters it sees within 16 blocks, practises when there are none (about 14 % existence an hour, up to the usual cap), rests under half health.
- Order **Work**: harvests ripe crops and nether wart within 8 blocks of its spot into its own bag and replants them; stops and tells you once when the bag is full. Claims see an ordinary block break by you; `mobGriefing` off stops it.
- **Projection shows the avatar's form** on you, for everyone who sees you, and back when it ends.

**REPLACED (what was wrong):**
- Possession and Projection lent only the avatar's traits. Now every skill of its body you lack (race, essence, traits, lent ones), taken back at the end. Lent skills no longer count as unlocked: no quest, no announcement.
- Projection after a death or a relog kept the skills but lost the strength. It now ends as a whole.
- Convergence was on the God's wheel but switched off. It is on now, also in worlds that already exist (new setting name).
- After Legion, avatars that came from far away stayed stored. Their places now stay loaded for those 20 s and they go home.
- Body Swap into another dimension pulled the swapped avatar back through with you.
- The bag now stacks equal items.
- A new avatar on its way to its far landing place waits up to 30 s for that land to load (before: 10 s, then another place, so on a slow server it could end up beside you).

**KEPT:** everything else. **SETTINGS** (`anime_multiverse/avatars-server.toml`): `avatarLendAll` (false = traits only, as before), `avatarJobs` (false = the two orders only guard), `avatarConvergence` (takes the place of `avatarNovel`).
**ADMIN:** `/avatarpath order <number> train|work`; the rest as before.
**COST (worst case):** Train or Work: once per 5 s per avatar that is out, one monster search in a 32 block box, or 1,445 block reads and at most 8 crops cut. Legion: at most 12 small chunk tickets for 20 s. Projection: one look packet at the start and end to nearby players. No new entities, nothing per tick.
**TESTS:** new self-test `avatarpath.wear` (borrowed skills and their return, form, field, training, a real landing far away), `avatarpath.powers` (a far avatar goes home after Legion, Convergence), `avatarpath.order`.
**SEEN IN GAME PICTURES:** the projected form, the Orders page, all 18 class armours on a player (system_avatars_50, 3, 51). **ALSO FIXED:** the self-tests' stand-in players looked 0 to 6 degrees aside at random, so the hero bow test failed now and then.
**CAVEATS:** walking to a field and fights on Train were not watched in play. Harpies have no wings and long hair does not sway: new looks, they wait for a preview and the owner's yes.

### Harpy wings and swaying hair, previews (2026-12-24; the owner answered "Add both")
All in `docs/previews/avatar_looks/styles/`, drawn by script (rule 15 fallback, not in Blockbench).
- **Harpy wings:** `make_harpy_wings.py`, `sheet_harpy_wings.png`, `harpy_wings.gif`. Three rows of feathers and covering feathers on the daemon wing's joints and beat. 326 quads a harpy (a daemon's wings: 202).
- **Swaying hair:** `make_hair_sway.py`, `sheet_hair_sway.png`, `sheet_hair_look_up.png`, `hair_sway.gif`. Seven styles, same boxes and colours, only the hanging parts move: Long, Ponytail, High ponytail, Twin tails, Hime cut, Twin braids, Side braid. Hair no longer goes through the back when the head looks up.
- **When wiring:** one client setting each to switch them off; wings start behind a cape and are hidden under an elytra; the versions of the hair for hats and circlets need the same strands; arms still pass through braids and twin tails while running.

### Harpy wings and swaying hair (in the mod, 2026-12-24)
**NEW:** harpy avatars have feathered wings: folded on the ground, beating in the air and in a fight, spread when falling; behind a cape, hidden under an elytra. Seven long hairstyles swing when the avatar walks, turns, falls or tips its head, also under hats and circlets. **REPLACED:** the stiff hang of those seven styles (same boxes and colours). **KEPT:** daemon wings, every other style.
**HOW:** `bake_sway.py` gives the hair files their joints and writes `avatar_harpy_feathers.geo.json`; `AvatarHair` and `AvatarWings` turn them. `bake_styles.py` calls it, so a new bake keeps the joints.
**SETTINGS (client):** `avatarHarpyWings`, `avatarHairSway` (false = as before). **Admin:** the existing `/avatarpath admin style`. No new advancement: `avatar_customize` stands for looks.
**COST (worst case, per avatar in view):** 326 quads of wings on a harpy, at most 16 joints and 8 boxes more on a head; no server work, no packets, nothing allocated per frame.
**TESTS:** `AvatarHairTest`. **BUILT BY:** script (rule 15 fallback, not in Blockbench). **CAVEATS:** arms can pass through braids and twin tails while running; the wings keep their own pink, they do not take the chosen hair colour.

## Avatars that live, grudges, arts, weapons, and the seven effects (in the mod, 2026-12-27)

### NEW
- **The seven effects** (Create, Possession, Projection, Body Swap, Legion, Convergence, God of Avatars) play in the game when the power is used. Players within 72 blocks see them, with the real bodies, skins and colours. Possession lasts 3 s and Body Swap 3 s (the films are longer), the rest 3.6 to 8.5 s. The films and the effects are silent. God plays when the skill evolves.
- **A life of its own** (order Free, or by itself after 5 minutes away from its maker): needs (food, rest, fun, company) checked every 5 s; it fells trees, mines, crafts, builds one of five houses, stores, farms, forages, fishes, cooks, brews, enchants, explores, visits you, and builds and uses a Nether portal. When you come back it returns to its earlier order.
- **A mind per avatar**: two personalities and six drives rolled at birth and shaped by race, class, skills and weapon. They decide what it likes to do, when it flees, how it builds.
- **Grudges**: about one in five is born with a grudge. Left alone for 2 hours (time you are online), it warns you, then hunts you. Win, make peace (gifts, time) or outlast it. Only this skill; gacha followers never do.
- **Tensura battlewills and summons**, chosen by class, weapon and stage.
- **Twelve weapon kinds** (staff, wand, scythe, hammer, bow, spear ...) in four qualities. Prices: free, 5,000, 50,000, 500,000 EP.
- **Better Combat swings** where Better Combat is installed, the usual swing where it is not.
- **Automatic name** by race when you leave the name empty.
- **Skills cannot be copied or stolen**: Tensura's plunder event and this mod's Greed are refused for avatars and for a player inside one.
- Other mods: food, crops, recipes and ores are found through tags and recipes. Farmer's Delight cooking pot and Tide fishing have their own handling; Apotheosis gear is judged by its real attributes.
- Advancements (Skills tab): "I built it with my own hands." / "It was only a door." / "Say my name again."

### REPLACED
- A new avatar is born 2 to 4 blocks in front of its maker (was: up to 1,000 blocks away). `avatarBirthBlocksAway` 1000 restores the old way. The setting has a new name (was `avatarBirthDistance`), so worlds whose settings file still says 1000 get the fix too.

- The icons of Creator of Avatars and God of Avatars: moving pixel icons in the frame style of the follower icons (`tools/avatar/skill_icons.py`, scripted pixel art; before and after in `docs/previews/avatar_icons/`). Creator: the maker's hands weave an avatar out of light and it wakes. God: a crowned maker with burning eyes, five souls circling on the halo. The old pictures stay: icon style CLASSIC in `icons-client.toml`. The 23 small icons of the avatar menus (15 races, the hub, 6 powers, the cloud) are redrawn the same way (`tools/avatar/menu_icons.py`, `docs/previews/avatar_icons/menu_icons.gif`), the slots in the web are square to fit them, and CLASSIC brings back the hexagons (`avatars_path/classic/`). Ten more pictures in that folder (make_avatar, deploy, ...) are used nowhere and stay as they were.

### KEPT
Damage, costs, cooldowns, every id and every saved avatar. Old saved weapons read as plain quality.

### Admin and settings
- `/avatarpath admin effect <player> <create|possess|project|swap|legion|converge|god>` plays one and changes nothing.
- `/avatarpath admin stock|free|hurry|mind|hunt|peace|summon <player> <n>` (hurry = two minutes of house building at once), `bond|neglect|needs <player> <n> <value>`, `grudge <player> <n> <grudge>`, `weapon <player> <n> <weapon> <1-4>`.
- SERVER `avatars-server.toml`: avatarBirthBlocksAway (0), avatarLife, avatarFreeAfterMinutes (5), avatarNeeds, avatarWorldWork, avatarNether, avatarExplorers (3), avatarRoam (500), avatarGrudge, avatarGrudgeChance (0.2), avatarGrudgeMinutes (120), avatarArts, avatarSkillGuard, avatarWeaponPrices.
- CLIENT: avatarEffects (off = as before), avatarBetterCombat.

### COST (worst case)
- Server: a free avatar thinks every 10 ticks. All avatars together change at most 8 blocks and search 4 chunk sections per tick, at most 3 explore at once, one Nether crossing a minute; nothing at all when a tick takes over 45 ms or the maker is offline. No redstone, no hoppers, no breeding.
- Network: one packet per use of a power (two when its ends are far apart), within 72 blocks, through the effect budget.
- Client: at most 2,340 faces for one effect near, 1,130 far away, 14 bodies of light, 3 effects at once, bodies of light none beyond 48 blocks.

### TESTS
`AvatarMindTest`, `AvatarScenesTest`; smoke `avatarpath.free/grudge/arms/show` (`free` builds a house and proves that every job, from eating to hunting, leaves something in the world or the bag); pictures `[shot-avatarfx]`.

### CAVEATS
- Other mods (Farmer's Delight, Tide, Apotheosis, Better Combat) were read, not run together with this build.
- Avatars rest while their maker is offline.
- Not tried with two real players, nor for hours in one world.

## Homesteads, "Build me a base", any materials (2026-12-28)

### NEW
- **"Build me a base"** (menu: Mind Web, Orders; or `/avatarpath do base <number> [0-4]`): an avatar beside you plans a base where you look, five designs (cabin, longhouse, tower, stone keep, pavilion) or its own taste, and places it block by block. It levels the ground, tells you what it needs, and goes back to its former order when it is done. Asked again, it goes on with an unfinished one.
- **Homesteads**: one compact plan of 21 x 18 blocks: house on a stone footing with porch and chimney, two watered fields with a crop per row, animal pen, store shed with barrels, paths, a fence with gates, lamps.
- **Any materials**: wood, walls, stone and roof are chosen from what it carries, blocks of other mods too; when one runs out the nearest in colour takes over; a sixth of the stonework is mixed.
- **Fetching**: when it runs out of wood or stone it fells trees or mines, comes back and goes on. After ten searches without result it asks you and waits a minute.
- **The pen**: it leads wild cows, sheep, pigs and chickens home on a leash. It breeds none.
- Advancement (Skills tab): "You said a base. I heard a home."

### REPLACED
- An avatar that settles by itself builds a homestead where there is room (`avatarHomesteads` false = the small houses). Small houses that stand or are being built stay as they are.
- The garden is hoed, sown and reaped cell by cell in several crops (was: one crop).

### FIXED
- A fishing line that fell on the bank was never cast again; a home could be founded where its garden did not fit; a builder on top of its own wall went round in circles. These, and two faults of the test itself, made `avatarpath.free` fail at random.

### ADMIN AND SETTINGS
- `/avatarpath admin base <player> <n> <0-5>` (0 = its taste), `stock`, `hurry` (when the house stands: the finishing touches and the fields).
- SERVER `avatars-server.toml`: avatarHomesteads (true), avatarBases (true), avatarBuildSpeed (3 blocks per half second), avatarPenAnimals (4, 0 = none).

### COST (worst case)
- "Build me a base" can be asked once in 3 seconds per avatar.
- Fixed on the way: an avatar no longer jumps back behind its own wall when it stands in the cell it has to fill (the keep and the longhouse stopped at 71 to 95 %); its own log posts no longer hide the trees behind the house; without trees near it walks on in one direction, out through its gate; it builds on with what it found when there is no more; one last trip for the gate, the barrels and the torches; `/avatarpath admin hurry` no longer breaks off when the avatar's own head is on.
- Looks: one material for the whole roof, walls that stand out against the stone, slim lamp posts with two pillars at the gate.
- One avatar places at most 8 blocks per half second (3 by default) and reads about 200; all avatars together stay under the old cap of 8 changes per server tick, and stop when a tick takes over 45 ms. A request looks at no more than 600 spots, once. At most 1,250 parts a plan, 4 animals a pen. No new entities, packets or redstone.

### TESTS
`AvatarMindTest.homesteadsAreOneCompactPlot`; smoke `avatarpath.base` (all five designs on uneven ground in two sets of materials, fields sown, a sheep in the pen, saved and read back; the first one starts short of wood and stone and is built to the end with no help; 16 of 16 local runs, 80 bases; in the real client one avatar built all five in a row, twice) and `avatarpath.free`; pictures `[shot-avatarbase]`.

### CAVEATS
- The designs were drawn by code (block plans), not in Blockbench.
- A furnace needs cobblestone; bricks do not do. Glass, wool, a bucket and torches it makes only from what it has or finds.

## After 7.69.0: Barrage counts every avatar

**FIXED:** Barrage (God of Avatars) let only the first avatar's strike count, however many stood beside you: Minecraft ignores further hits for half a second. Every avatar's strike counts now, so with several avatars it hits that much harder. A finished avatar effect keeps the world it was in no longer in memory after a change of dimension.
**NEW / REPLACED:** nothing. **KEPT:** price, wait and strength of one strike. **COST:** no more than before (at most 12 strikes for one press).
**TEST:** `avatarpath.powers` compares Barrage with one strike.

## Six more bases (2026-12-28)

### NEW
- Six designs beside the first five, each in the same homestead (fields, pen, store, fence): **pagoda** (two curled roofs), **windmill** (four sails that stand still), **A-frame lodge** (steep roof, glass front), **stilt house** (deck, stairs, open space below), **burrow** (wood-lined, under a hill), **town house** (timbered upper floor that leans out). Menu: Mind Web, Orders, "Build me a base"; or `/avatarpath do base <number> <0-10>`.
- Ladders to the upper floor of the pagoda, the windmill and the town house, with a light up there.
- An avatar that lives free or is told "You pick" now chooses among two to four designs that suit its race, class and nature.
- The burrow takes about 140 earth: what the avatar lacks it digs from under the floor, in single layers no monster fits into. Where the earth is thin the hill is finished in stone.
- Advancement (Skills tab): "Four walls? How dull."

### REPLACED
- Nothing. The first five designs and every base that stands or is being built stay as they are; the new ones are saved as styles 10 to 15.

### ADMIN AND SETTINGS
- `/avatarpath admin base <player> <n> <0-11>` (0 = its taste, 6 to 11 the new ones). Same settings as before.

### COST (worst case)
- At most 1,500 parts a plan (largest: 1,380), same block budget per tick as before. While a burrow's hill is laid without earth in the bag, up to 270 blocks below the house are read per step. No new entities, packets or per-frame work.

### TESTS
`AvatarMindTest.homesteadsAreOneCompactPlot` (all eleven); smoke `avatarpath.base` builds all eleven; `avatarpath.free` lives in whichever the avatar likes (40 of 40 local runs). Pictures: `[shot-avatarbase]`.

### CAVEATS
- The designs were drawn by code (block plans), not in Blockbench.
- Where there is no room for a homestead the avatar builds the nearest of the five small houses instead.
- The first tower still has no ladder to its upper floor.
