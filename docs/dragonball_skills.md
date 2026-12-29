# Dragon Ball skills (3.56.0)

Fifteen characters, each a **Unique** skill that evolves into an **Ultimate** once mastered (the same rule as the other Unique -> Ultimate pairs: mastered Unique plus the server's minimum EP, checked every 5 seconds; the older evolution table is untouched). All of it is data in `skill/rules/DbRules.java`; what a mode does is one of 13 active and 17 passive primitives (`DbMoves`, `DbPassives`).

* **Obtain:** `/multiverse dragonball give <player> <id> [unique|ultimate]` (permission 2), `/multiverse dragonball list`, or `/tensura edit <player> ability grant anime_multiverse:<id>_unique`.
* **Passives** sit under the skill's own ON/OFF toggle (the Unique form has only its first passive, at half strength). **Actives** are on the mode wheel; "Crouch + Press" modes need sneaking; the finisher answers only a mastered skill.
* **Scaling** is by the Super Hero (2022) standing of the form each skill is based on (`scale`): Gohan Beast 1.00 (the top), Goku 0.97, Vegeta 0.95, Piccolo (Orange) 0.92, Future Trunks 0.80, Android 18 0.78, Android 17 0.76, Trunks 0.72, Goten 0.70, Tien 0.62, Krillin 0.60, Roshi 0.58, Yamcha 0.45, Chiaotzu 0.42, Bulma 0.30. A Unique is half an Ultimate. Damage then goes through the Balance Law and the boss cap like every other skill.
* **Setting:** server `dragonBallEnabled` (default true); false = every mode refuses and the passives do nothing.

| Id | Skill | Unique | Scale | Passives | Actives |
|---|---|---|---|---|---|
| `db_goku` | Wukong, Lord of Limitless Combat | Saiyan Prodigy | 0.97 | Autonomous Ultra Instinct, God Bind | Energy Landmine, Evil Containment Wave, God Kamehameha (mastery) |
| `db_vegeta` | Vegeta, Lord of Pride | Saiyan Prince | 0.95 | Royal Authority, Ego's Fuel | Galick Gun, Big Bang Attack, Final Flash (mastery) |
| `db_gohan` | Gohan, Lord of the Beast | Half-Saiyan Scholar | 1.00 | Beast's Awakening, Latent Rage | Masenko, Super Kamehameha, Beast Special Beam Cannon (mastery) |
| `db_piccolo` | Piccolo, Lord of Namek | Namekian Tactician | 0.92 | Pride of Namek, Orange Awakening | Light Grenade, Hellzone Grenade, Special Beam Cannon (mastery) |
| `db_krillin` | Krillin, Lord of Technique | Earth's Strongest | 0.60 | Veteran's Instinct | Expanding Energy Blast, Kamehameha, Destructo Disc (mastery) |
| `db_android18` | Lazuli, Lord of Infinite Energy | Infinite Cyborg | 0.78 | Infinite Reactor | Energy Shield, High Speed Rush, Destructo-Disc (mastery) |
| `db_android17` | Lapis, Lord of Barriers | Park Ranger Defender | 0.76 | Perpetual Stamina | Energy Shield, Android Kick, Super Electric Strike (mastery) |
| `db_goten` | Goten, Lord of Inheritance | Hybrid Prodigy | 0.70 | Prodigy's Pace | Assault!, Full Power Energy Blast Volley, Super Kamehameha (mastery) |
| `db_trunks` | Trunks, Lord of the Future | Capsule Corp Heir | 0.72 | Tactical Retreat | High Speed Rush, Full Power Energy Wave, Finish Buster (mastery) |
| `db_tien` | Tien, Lord of the Crane | Tri-Clops Grandmaster | 0.62 | Third Eye Vision | Ki Blast Cannon, Dodon Ray, Neo Tri-Beam (mastery) |
| `db_yamcha` | Yamcha, Lord of the Wolf | Desert Wolf | 0.45 | Desert Bandit's Agility | Kamehameha, Wolf Fang Fist, Chou Soukidan (mastery) |
| `db_chiaotzu` | Chiaotzu, Lord of Telekinesis | Psychic Emperor | 0.42 | Psychic Float | Telekinesis, Psychic Rock Throw, Farewell, Mr. Tien (mastery) |
| `db_roshi` | Roshi, Lord of the Turtle School | Turtle Hermit | 0.58 | Hermit's Wisdom | Afterimage Strike, Evil Containment Wave, MAX Power Kamehameha (mastery) |
| `db_future_trunks` | Trunks, Lord of Hope | Timeline Savior | 0.80 | Chronology Denial | Burning Attack, Finish Buster, Shining Sword Attack (mastery) |
| `db_bulma` | Bulma, Lord of Invention | Genius Inventor | 0.30 | Genius Intellect | 3D Scan Mode, Capsule Toss, Dragon Radar Ping (mastery) |

## Cost (rule 11)
A press: one entity query, at most 24 creatures hit, at most 24 projectiles removed, one beam or ring of effect, no spawned entities, no terrain touched. Passives: once a second per owner whose skill is ON, at most one query of 24 creatures per passive. The damage listener returns at once unless a player with the form tag is attacker or victim; Latent Rage walks the level's players only when a player is hurt. Per-player state is in the player's own data and attribute modifiers, removed when the skill is toggled off, forgotten or the tag is cleared. No packets of its own.

## Honest notes
* **Not checked against a wiki.** The move names and effects come from the owner's list; the English and Japanese wiki sites could not be reached from the build session, so every move detail is from memory and unverified.
* Simplified: Energy Landmine is an instant blast around you; Hellzone Grenade / Wolf Fang Fist / Volley / Chou Soukidan are bounded multi-hit moves on one target; Psychic Rock Throw does not move terrain; Capsule Toss gives a random buff set, no vehicles; Genius Intellect shortens the owner's own cooldowns by 30% and gives nearby allies Haste; Infinite Reactor refills 6% of the maximum Magicule each second (and the skill's own costs are 0); Evil Containment Wave locks and silences, it does not seal into an item; Goku's Autonomous Ultra Instinct is a dodge chance.
* The header "Modes: N" of the owner's file does not always match the list under it; the skills have the listed modes.
* Not seen in a running game: balance, the icons in the skill list.

## Chunk 1 (lane GOKU): Goku, Vegeta, Gohan, Piccolo, Krillin get their canon moves

The 15 character skills work again through the new SERVER setting `dragonBallCharacterSkills` (default true; `dragonBallLegacySkills` still exists). Everything old stays; the new rows are APPENDED to the end of each character so wheel/cooldown indices do not move. The Unique form keeps its first two actives and first passive (half strength); the Ultimate has the full set.

Sources: English Dragon Ball Wiki through its MediaWiki API (`api.php`, Power_and_Abilities pages; the normal Fandom pages return 403). The Goku, Vegeta, Gohan, Piccolo and Krillin pages parse as item lists, so these five rows come from the wiki's technique names plus general canon knowledge, NOT from a clean per-technique list. Chiaotzu has no Power_and_Abilities page (not fetched). Japanese wiki not needed yet.

| Character | New passives | New actives (dmg, range/radius, cost, cooldown s) |
|---|---|---|
| Goku | Kaio-ken (speed), Zenkai (rage), Ki Sense | Kamehameha (beam 80, 56 m, 2200, 9), Instant Transmission (rush 30, 26 m, 1500, 14), Dragon Fist (rush 100, 4200, 20), Spirit Bomb (blast 115, r12, 9000, 60), Solar Flare (blind+stun, 1200, 18) |
| Vegeta | Scouter (sense), Gravity Trained (speed) | Spirit Breaking Cannon (beam 75, 3200, 14), Continuous Energy Bullet (barrage 12 x12, 2200, 11), Final Explosion (detonate 150, r13, self cost, 14000, 90) |
| Gohan | Sense of Justice (sense), Hidden Potential (dodge) | Continuous Energy Bullet, Explosive Wave (blast 70, r10, 3000, 14), Father-Son Kamehameha (beam 130, 6500, 40) |
| Piccolo | Namekian Senses | Explosive Demon Wave (blast 80, r10, 2600, 12), Stretching Punch (rush 45, 14 m, 1600, 9), Multi-Form (veil 55, 3800, 30) |
| Krillin | Fighting Spirit (sense), Clever Footwork (speed) | Solar Flare, Scattering Bullet (barrage 14 x10, 2400, 12), Senzu Toss (heal allies r12, 1800, 25) |

All numbers are before the character scale (Goku .97 ... Krillin .60). Worst-case cost is unchanged: every move uses the existing dispatcher caps (24 targets, 24 projectiles, 200 ticks of control, one passive scan per 20 ticks).

Not done yet: the other ten characters, the CC Goku drops, the admin force-drop, advancements, per-move icons.

## Chunk 2: the other ten characters, the Goku drop, admin, advancements

Sources as in chunk 1 (English Dragon Ball Wiki through its API; Android 17/18, Goten, Trunks, Tien, Yamcha, Roshi, Bulma had clean technique lists; Chiaotzu had no page, so his rows are from canon memory: Dodon Ray, paralysis, Self-Destruct). Rows are appended, nothing renamed.

| Character | New |
|---|---|
| Android 18 | Cyborg Reflexes (speed), Energy Bullets (barrage 10 x10), Power Blast (blast 65, r8) |
| Android 17 | Infinite Endurance (dodge), Energy Bullets, Power Blitz (rush 55 x5) |
| Goten | Twin Hearts (speed), Kamehameha (beam 55), Ghost Kamikaze Attack (barrage 14 x8, homing) |
| Trunks | Saiyan Pride (rage), Burning Attack (beam 65), Heat Dome Attack (blast 75, r11) |
| Tien | Crane School Discipline (dodge), Solar Flare, Tri-Beam (beam 100, paralyze), Four Witches Technique (veil) |
| Yamcha | Bandit Instinct (speed), Spirit Ball (disc 55, homing), Sokidan (barrage 12 x6) |
| Chiaotzu | Psychic Resolve (death save), Dodon Ray (beam 45), Paralysis Gaze (psychic, paralyze) |
| Roshi | Martial Wisdom (dodge), Kamehameha (beam 70), Solar Flare, Max Power Form (heal + shield) |
| Future Trunks | Hope of the Timeline (rage), Heat Dome Attack, Sword Slash Rush (rush 60 x4) |
| Bulma | Capsule Corp Tech, Rocket Launcher (blast 40, r7), Hoi-Poi Trap (hold, paralyze) |

**CC Goku drop.** When CC Goku is beaten, every living player within 80 blocks (at most 16 per kill) gets ONE roll of `animeMultiverseGokuSkillDropPercent` percent (default 12, 0 = never, 100 = always). A hit teaches the Unique form of one random character skill the player does not own yet (the player is told in chat; the Ultimate comes through the normal evolution). Done on the server only. Worst case per kill: 16 rolls, 16 skill grants, no packets beyond the normal skill sync. Existing signature drops are kept.

**Admin (rules 21, 23).** `/multiverse dragonball drop <player> [id]` forces a drop (random unowned or a named character), `give`/`list` as before; game rule `animeMultiverseGokuSkillDropPercent`; setting `dragonBallCharacterSkills`.

**Advancements.** Dragon Ball tab: `taught` (any skill taught by the fight), `taught_5` (five skills) and `taught_15` (all fifteen), in-character quotes, fed by the event `db.skill`.

Still open: per-move icons, anime-look effects (MAIN's later request), and Goku's hair (waiting for which form and what is wrong).

## Anime-look effects (batch 1)

Every active move of the 15 characters now also sends the matching anime Ki effect of the existing Ki library (`KiLayer`, `KI_*` shapes; previews in `docs/owner/handoff/dragonball_previews/`, rebuilt with `python tools/vfx_preview/preview.py ki_kamehameha ki_spirit_throw ki_dragon ki_afterimage ki_shockwave`). The mapping is `skill/DbAnimeFx.java`: all Kamehamehas = hand charge ball + white-hot beam with halo and rings; Spirit Bomb = big sphere overhead flying to the target and landing with a shockwave; Solar Flare = white flash; Instant Transmission, rushes, Afterimage, Multi-Form, Four Witches = afterimage with speed lines; Dragon Fist = golden dragon; God Bind, Evil Containment Wave, Telekinesis, Hoi-Poi Trap = golden binding rings; Barrages = orb volleys; Destructo Disc / Spirit Ball / Chou Soukidan = orb; barriers/heals = dome; Final Explosion / Farewell Mr. Tien = sphere + big shockwave. Beams keep the move's own colour (Galick Gun purple, Final Flash yellow, Special Beam Cannon orange, Dodon Ray yellow). Old effects stay; the setting `saiyan.classicVfx` (client) turns the new look off.

Cost: at most 2 packets per cast through the effect budget (players within 96 blocks only), never per tick or per target. Client worst case per effect (quads, from the KiLayer doc): beam 75, sphere 46, shockwave 72, afterimage 32, barrier 26, bind 68, dragon 64, volley 42; the layer caps every effect at 100 quads.

Honest caveats: these reuse the shapes built earlier from the owner's Goku reference; they are NOT yet custom-drawn per character. Not drawn as their own effect yet: Kaio-ken aura (a passive), Galick Gun / Final Flash / Special Beam Cannon spiral / Tri-Beam triangle pose, Destructo Disc spinning disc shape, Energy Landmine mines, the Hakai. Not seen in a game.

### Effects batch 2 (Special Beam Cannon, Tri-Beam, Destructo Disc)
`KI_BEAM` power now carries a style: tens digit 1 = corkscrew of sparks round the core (Special Beam Cannon), 2 = three thin beams in a triangle (Tri-Beam); units = half-width (old callers send under 10, unchanged). `KI_BLAST` power 10 = one spinning disc (three turning bars + core) for Destructo Disc, Spirit Ball, Chou Soukidan. Both drawers (`KiLayer` classic and `RobloxFx`, the default style) read it. Extra worst case: +14 sparks (spiral) or +3 beams (triple) on a beam (still under the 100-quad cap), +3 bars on a blast. Previews: `docs/owner/handoff/dragonball_previews/ki_beam_*.png`, `ki_disc.png` (the preview shows the Roblox-style beam, which already has spiral arms; the disc bars read thin from the side). Not done: Energy Landmine mines, Kaio-ken aura (passive, no cast to hang an effect on), per-move icons (the game has no per-move icon slot).
