# Hell Mode, real Tensura magic, names, team book

Code: `hell_mode/src/`. It compiles against 6.68.0, Tensura 2.0.1.4 and ManasCore 4.0.0.2. `HellTest` (the plain number rules) passes. **Nothing here was run in Minecraft.** Four small Architectury classes were replaced by stand-ins for the compile, because that jar was not available. Compile again in the real project first.

## 1. Hell Mode levels (`HellRules`, `HellMode`)

Getting the Summoner skill puts the player in Hell Mode: slow start, no last level, strongest in the end. **EP is never cut.** Only the growth is slower.

| Level | EP and skill mastery grow at | Strength of followers | Points to the next level |
|---|---|---|---|
| 1 | 20 % | 70 % | 30 |
| 10 | 24 % | 75 % | 378 |
| 25 | 36 % | 83 % | 1,035 |
| 50 | 65 % | 97 % | 2,218 |
| 73 | 101 % | 110 % | 3,363 |
| 100 | 150 % | 125 % | 4,755 |
| 200 | 150 % | 139 % | 10,192 |
| 1000 | 150 % | 171 % | 59,858 |

- Growth uses Tensura's own attributes `MAGICULE_GAIN` and `AURA_GAIN`. Mastery uses the event `SKILL_MASTERY`, and only for this skill.
- Points: every kill by the player or a follower, by how strong the foe is. Weak foes give almost nothing. Bosses count 20 times.
- The level is saved on the player. It stays after death and when Summoner becomes Summoner of Beginnings.
- Players who already have the skill start higher (Unique 10 to 55, Ultimate 60 to 100), so the update makes nobody much weaker.
- The PvP and boss limits of the mod stay. `BalanceLaw.cap` is always the last step.

**Connect:** `HellMode.register(setting)` at mod start. `refresh(player, skill or null)` once a second and at login. `killed(...)` in the death event, but not for the player's own creatures or mobs from spawners. `power(...)` goes into the hit and health of every follower.

## 2. Followers use real Tensura magic (`FollowerMagic`)

A follower presses, holds and releases a real Tensura skill like a player's key. So it has Tensura's own effects, aim and cost. The table is `follower_magic.json`: 74 moves of 55 followers. Seven awakened or special moves try a TR Nightmare skill first and use the Tensura one if that mod is missing. TR Nightmare is **not** needed.

| Example | Special | Awakened |
|---|---|---|
| **Ellie**, the doll in the maid-like dress | `gravity_field` | `spatial_domination`, with TR Nightmare `black_hole` |
| Dradra | `flame_breath` | `fire_storm` |
| Vaelith | `ice_breath` | `ice_blizzard` |
| Merus | `solar_rain` | `megiddo` |
| Okiyosan | `curse` | `curse_bind` |

The owner asked for "the maid girl with spatial magic". No follower has that name, so Ellie was chosen. **Ask the owner** if the companion Aurora Maid was meant. Then give her `dimension_cutter` and `spatial_domination` in the same way.

Moves that are not in the table (copies, decoys, food, rings, revive ...) have no fitting Tensura skill. They keep the mod's own code.

**Connect:**
1. `load(json)` from a server data loader.
2. `energy(follower, owner, share)` when it appears. Good shares: H 1 %, D 5 %, A 15 %, S 25 %. Its magic is paid from its own magicules. It gives no EP when it dies.
3. From its AI: `begin(...)`. If that says false, use the mod's own move. `tick(...)` every tick, `stop(...)` on recall.
4. **Damage:** Tensura gives the look, the mod gives the number. In the damage event: if the attacker is a follower with a running or just finished move, set the damage to its normal hit x `power`, then `BalanceLaw.cap`. With power 0 the move does no damage.
5. **Friends:** `SummonBeast` has no `isAlliedTo` today. Add it: owner, the owner's team (`FtbTeamHelper.sameTeam`) and all their followers are friends. Without this, area magic hits your own people. Test it with every move.
6. **Blocks:** check that no move breaks blocks in a protected area or with `mobGriefing` off.

The skills were picked by reading Tensura's code, so each one still needs a test in the game. If a skill throws an error for a follower, it is switched off until the next `/reload`, with one line in the log.

## 3. Animations

Every ready model has `idle`, `walk`, `attack` and `ability`. The three winged dragons (Dradra, Vaelith and Ignivael) also have `fly`. Play `ability` while `FollowerMagic.tick` says true. `fly` has to be started by code while the follower is in the air. The new dragon is as big as the Ender Dragon: give it a hit box that fits, and let it appear at 40 % size where there is no room.

## 4. Your own names

Click the name of a card in the grimoire, type, press Enter. The model stays the same. The name belongs to the card, so all copies of it share it. Click `RENAME`: the server calls `GrimoireView.cleanName` again, saves the name and shows it over the head, in chat and in the book. Empty = the old name. At most 20 letters, no colour codes, no hidden signs. If the server has a word filter, use it here too.

## 5. Custom followers and fusions

15 own followers and 8 named fusions are in `data/summons.json`, all with models. Pictures: `images/customs_new.png`, `images/fusions_new.png`.

| Fusion | From |
|---|---|
| Ignivael | Dradra + Vaelith |
| Lilien | Ellie + Okiyosan |
| Fenrath | Hayate + Cerorin |
| Genrochi | Genbu + Orochi |
| Cinder Seraph | Merus + Gurahan |
| Miracanel | Rocanel + Mira |
| Solwing | Quatro + Zephyrine |
| Vespergriff | Hatch + Griff |

**They are secrets. The owner wants players to find them.** Pictures: `images/grimoire_secret.png` (not found yet), `images/grimoire_fusion.png` (found).

- The table above is for you, not for players. Never show it in chat, in advancements or in the Create page.
- The fusion page shows every card as a partner. Cards that do not fit and cards with a secret say the same: "choose it and see". When a pair is right, a dark shape appears with "? ? ?".
- A card that still has a secret partner gives a small hint, but does not say who.
- The first time it is made: save its id for this player for ever, send it in `GrimoireView.found`, and play a special moment (light, sound, name in large letters). From then on the book shows name and picture. The page counts "secrets found 1 / 8".
- The server decides what comes out. It also checks fusions that the player has not found.
- They need exactly these two cards. The rank may differ. The fusion has the higher rank.
- Strength: 1.6 times the stronger of the two. It takes 2 places in the field. At most 1 of each kind and 2 in total.
- Nothing is lost: both cards sleep inside, with name, stars and strength. `SPLIT` gives them back. Do both steps in one go on the server, so no card can be doubled.

## 6. Only your team sees the book (`BookViewers`, `BookNet`, `BookInHand`)

The open grimoire floats next to the left hand, in first and third person. Pages turn by themselves. Picture: `images/book_in_hand.png`.

- It is sent only to the owner and the team. `FtbTeamHelper` already knows FTB Teams and the mod's own squads. FTB Teams is not needed.
- Call `BookNet.sync` once a second and when the book opens or closes. Call `BookNet.left` on logout.
- Client: `BookInHand.receive`, `clear` on logout, `firstPerson` on `RenderHandEvent`, and `Layer` for the wide and the slim player model.
- It uses the book model that Minecraft already has, with own skins. The place in the hand was worked out on paper: look at it in the game and move it if needed.

## 7. Icons

`skill_icons/` has a new still and a moving icon for both skills. Picture: `images/skill_icons.png`. Keep the old ones in `textures/skill/classic/`.

## Settings

| Setting | Start | Meaning |
|---|---|---|
| `summoner.hellMode` | true | false = normal growth |
| `summoner.tensuraMagic` | true | false = only the mod's own moves |
| `summoner.bookVisible` | team | team, everyone or owner |
| `summoner.names` | true | own names allowed |
| `summoner.fusions` | true | named fusions allowed |
