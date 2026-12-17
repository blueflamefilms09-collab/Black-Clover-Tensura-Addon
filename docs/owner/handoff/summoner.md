# Lane SUMMONER: changelog text for main (branch `claude/lane-summoner`)

Source of truth for the numbers: `docs/owner/summoner_pack/` (the owner's other session). Nothing here has been seen in a running game; CI compiles and runs the smoke test only.

## Step 2a: power connected to the followers (6.76.0 text for main)

NEW
- `skill/SummonerPower.java`: the one place where the pack's power meets a creature. A follower made while `summonerRealFighters` is on gets its card rank (from file 2), the owner's tier, fight mastery and class written into its own data, and its health from the owner's EP (attribute capped at 1024, the rest is damage reduction up to 80 %). Its blow = `SummonerPowerRules.rawHit` -> `BalanceLaw.damage` (God class for the Ultimate) -> swarm share -> never below the old hit -> for a player target the whole army takes at most 40 % of max health a second and `BalanceLaw.cap` runs last. Damage source: follower direct, owner the cause (kills and drops count for the owner).
- `skill/rules/SummonerFightRules.java` (pure) + `SummonerFightRulesTest`: card rank per creature, rank limit by tier and mastery (Growth lifts all to S), swarm share, 40 % player budget, health plan. The swarm table is bounded (512 targets).
- Settings (SERVER config, group `summoner`): `summonerRealFighters` (true), `summonerArmyPower` (1.0, 0 to 5), `summonerCardBlessings` (true, used in a later step), `summonerMaxActive` (16, 1 to 64). `summonerGodClass` already existed (6.75.0).
- Casts' creatures (Hatch for Insect, Genbu for Fish, Ellie for Spirit, Dradra for Dragon, Merus for the Angel, Tsubame and Solarin for the Bird and Grass pulses) are now fighting followers for 45 s (60 s mastered Unique, 90 s Ultimate) instead of 3 to 4 second shows. One per owner, a new cast replaces the old, they take no card slot.
- `SummonBeast.isAlliedTo`: a follower is on the side of its owner, the owner's other followers and the owner's allies.
- Admin: `/multiverse summoner guest <species>` and `/multiverse summoner power` (permission 2). Self-test `summoner.power` (covered by the `summoner` prefix already in SMOKE_EXPECT).

REPLACED
- `Summons.perform` (the harmless show) when `summonerRealFighters` is on. Old behaviour: set it to false.

KEPT
- Every id, the performer code path, the old plain hit for followers made before the setting was on, the card cap (`maxSummons`), `NUSkill.restamp` (mastery kept, checked: `UltimateClassSelfTests` already proves an old mastered skill stays mastered).

COST (worst case)
- Per hit: one BalanceLaw call, one map lookup, one hurt. No scan, no packet of its own. Per owner at most `summonerMaxActive` (16) followers plus 1 guest; swarm table 512 entries; steer is still once a second per owner.

CAVEATS
- Not seen in a game. Moves from file 2 (specials and awakened) are the next push (2b); God steps, Spirit Power and God arts 2c; card blessings 2d. Until then `summonerCardBlessings` does nothing.
- `BalanceLaw.damage` still adds its small spell sliver per hit for raws up to 20 (at most 2 % of max health, none against bosses). With 16 followers on a small mob that adds up; it is bounded by the 40 % player budget and the 6-attacker swarm share.

## Step 2a-2: the owner's newer pack (God grade on par with Azathoth), adopted
- Replaced `skill/rules/SummonerPowerRules.java` with the owner's new one: `rawHit(tier, ...)` (Ultimate x1.25 = 251 at 10 M EP), `swarmShare(tier, n)` (followers 7 and up: 35 % Unique, 12 % Ultimate), `pierce` 20/40/60/80/100 %, `verdictHealth` (0, 0, 25, 50, 100 %). The Unique's numbers are exactly the same as before. The test got the new calls plus a God-grade test. `SummonerFightRules.Swarm.share` and `SummonerPower.hitValue` pass the tier.
- Pack folder `docs/owner/summoner_pack/` now holds the new zip on top of the old (old files kept; the new file 10 is `10_SKILLS_IN_THE_SHOP.md`, the old `10_APPRAISAL_CEREMONY.md` stays). Not yet used: pierce, Divine Verdict, Spirit Power (step 2c).

## Step 2b: special moves of the creatures (file 2, "Mod: special")
NEW
- `skill/rules/SummonerSpecials.java` (pure) + `SummonerSpecialsTest`; `skill/SummonerSpecialRunner.java` (server). A follower checks once per 10 ticks (own phase), and when its wait is over and a foe is in reach it uses its move. Every hit goes through the same power path as its normal blow (`SummonerPower.special`).
- Built (8 of 12): Hayate (dash up to 16 blocks, then 2x gale on up to 5 foes in a line), Cerorin (3 bites of 1x), Mira (reflect 50 % of the next 5 hits, 10 s), Hatch (needle: 1.5x + poison), Genbu (team takes 20 % less, 24 blocks, 10 s), Ellie (gravity: 2x on up to 8 foes in 5 blocks, slowness, grounds flyers), Okiyosan (nail: 3x at 32 blocks, no ray, walls do not stop it), Dradra (12-block cone, 2.5x, burns 6 s, no blocks burn).
- Setting `summonerSpecials` (true). Admin: `/multiverse summoner ready` (op) makes all your followers ready again. Self-test `summoner.power` checks the table (8 moves, bounds).
NOT BUILT YET (honest list): Rocanel (magic store), Tsubame (nests and teleport), Solarin (spawn ward), Merus (attribute granting and halo); Hatch's "stung mob fights for you" and egg laying; all awakened moves (next push).
COST: a follower without a ready move does a few field reads per 10 ticks. A move that fires does one entity query, at most 8 foes (Genbu: 24 allies), waits 100 ticks or more: 16 followers = about 2 moves a second at the very worst. No packets of its own, nothing spawned, no block changed.
CAVEATS: not seen in a game; Hayate's dash uses a plain teleport after a collision check; Okiyosan's nail ignores line of sight on purpose (as the pack says).

## Step 2c: God steps and Spirit Power (God arts are the next push, 2c-2)
NEW
- God steps (Ultimate only, read from the owner's mastery when the follower is made; setting `summonerGodSteps` true): the follower's hit ignores 20/40/60/80/100 % of the target's armour and Resistance (`SummonerFightRules.pierceScale`, never against players); Crushing Presence (step 1+): a foe under 80 % of your EP loses 3 % max health (0.3 % boss), once a second for the whole army; Divine Verdict (step 2+): ends a foe under 60 % of your EP below 25 % / 50 % / any health (never a boss, never a player); Army of One: followers never hurt each other.
- Spirit Power: per player, saved in the player's own data (`nusmp_spirit`), grows by `SummonerPowerRules.spiritGain` when a follower of an Ultimate owner lands the killing blow (60 for an equal foe, tiny for weak ones, 500 for a boss), capped at 1,000 to 5,000 by God step. Shown on the action bar at most once a second. Admin: `/multiverse summoner spirit` and `spirit set <n>` (op).
- Tests: pierce, armour, resistance, once-a-second shred claim in `SummonerFightRulesTest`; `summoner.power` self-test.
NOT YET: God arts that spend the bar (Grand Muster, King's Territory, All Awaken, Phoenix Pact, Descent of Rion), magic crystal gain, the bar on screen (grimoire step), "walk through allies" of Army of One, step refresh for a follower already out when mastery grows (the step is read at creation).
COST: per hit two EP reads and a few multiplications; per kill one skill lookup; no packets except one action-bar line a second at most. No new entities.
CAVEATS: not seen in a game. Pierce scales the hit by the armour and Resistance a target has (one strike, no second damage source), capped at x20.

## Step 2c-2: the God arts (pay with Spirit Power)
NEW (setting `summonerGodSteps`, server decides; cast with `/multiverse summoner art <name>`, buttons come with the grimoire screen; admin `/multiverse summoner art reset`)
- `skill/rules/SummonerArtRules.java` (pure, `SummonerArtRulesTest`): price, wait, God step needed (the step whose bar holds the price; King's Territory fixed at step 3), the checks in order, Phoenix rule.
- `skill/SummonerArts.java`: Grand Muster (800, 60 s: one follower of each of the 12 creatures around the target you look at, at most 12 and never above `summonerMaxActive`, 60 s, outside the card cap), King's Territory (2,000, 180 s, step 3: 30 blocks around where you cast it, 30 s, followers inside hit 30 % harder and use specials twice as fast), All Awaken (2,500, 240 s: every follower with fight numbers uses its special move now, 4 ticks apart, at most 24), Phoenix Pact (passive, 3,000, 30 min: a deadly blow on you is refused, you stand at 50 % health with 3 s of Resistance V, every follower is sent home). State is in the player's own data (wait end per art, the territory); nothing global.
- Hooked in: `LivingIncomingDamageEvent` listener in NUSMP.java (one int read for every player blow; the rest only when the bar holds 3,000 and the blow is deadly).
NOT BUILT: Descent of Rion (needs a new boss-size creature with five parts: asks for its own model step), "foes cannot teleport out" of King's Territory, the awakened moves (All Awaken uses the special moves as stand-in), the half-blessings penalty of Phoenix (blessings come in 2d), crystal gain, buttons and the bar on screen.
COST: one cast = at most 12 entity creations (Muster) or 24 field writes (All Awaken) or one write (Territory), then 60 s to 30 min wait. Territory check = one field read plus a squared distance per follower hit. No packets beyond chat/action-bar lines.
CAVEATS: not seen in a game. Muster followers are real creatures with the pack's numbers, so 12 at once is a big army: lower `summonerMaxActive` or `summonerArmyPower` if the server cannot take it.

## Step 2d: card blessings
NEW (setting `summonerCardBlessings`, true)
- `skill/rules/SummonerBlessingRules.java` (pure, `SummonerBlessingRulesTest`): which stats each card type gives (file 2), top values (health +150 %, attack +100 %, armour +20, speed +50 %, max magicules +60 %, magicule regeneration +100 %), points per rank (H 1 .. S 9, double with Growth), the saturating bonus (30 Rank A cards = 80 % of the top, as in the pack).
- `skill/SummonerBlessings.java`: gives the player the bonus as transient attribute modifiers (max health, attack, armour, speed, Tensura MAX_MAGICULE and MAGICULE_REGENERATION_MULTIPLIER), refreshed every 100 ticks from the player tick, removed at once when the setting is off or the skill is gone. Admin/look: `/multiverse summoner blessings`.
STAND-IN: there is no card book in the mod yet. For now a player "holds" one card per card type they have opened (the type's first rank; the Angel only for the Ultimate), so the blessing is small until the grimoire step adds the real book (`SummonerBlessings.cardsHeld` is the one method to change).
NOT BUILT: Luck (Grass type's second stat, the pack gives no top value), Phoenix Pact's "half the blessings gone for 5 minutes", the 10..90 slot limit (comes with the book).
COST: 6 attribute reads and at most 6 writes per Summoner player per 100 ticks; no packets; nothing saved.
CAVEATS: not seen in a game; Tensura attribute modifier behaviour of MAX_MAGICULE and the regeneration multiplier is used the way the Saiyan code uses them, not tested here.

## Step 2e: awakened moves of the creatures (file 2, "Mod: awakened")
NEW (setting `summonerSpecials`, same runner)
- Pure table `SummonerSpecials.awakenedOf` (+ test): Hayate Instant Kill (10x; ends a non-boss, non-player foe under 35 % health), Cerorin Nine Bites (9 x 1.2x in 3 runs, about 1.5 s, each bite skips the foe's hit frames for this move only), Mira Total Reflect (100 % back for 6 s; a player takes back at most 20 % of their own health), Hatch Throne (a second Hatch for 5 min, one twin at a time, never makes another, outside the card cap), Genbu Dome (8 blocks, 10 s, hostile projectiles removed, checked every 10 ticks), Ellie Black Hole (12 blocks, 4 s, foes pulled in, 1x per second, 8 foes), Okiyosan Curse (every foe in 16 blocks pinned 4 s, bosses 1 s), Dradra Fire of Rage (5 s, 0.75x every half second in front, burns creatures only).
- Started by: the Awakening mode (queued on every fighting follower, 4 ticks apart, at most 16, still bound by the skill's own wait), the God art All Awaken (awakened moves first, special moves for followers without one), admin `/multiverse summoner awaken` (op, free).
COST: queued moves cost one field write each; ongoing parts run once per 10 ticks per follower for at most 10 s, one entity query each, at most 8 foes (24 for the Curse, once). No packets, nothing spawned except the Hatch twin (max 1 per owner, 5 min).
NOT BUILT: Rocanel, Tsubame, Solarin, Merus (special and awakened), Hatch's king young every 10 s.
CAVEATS: not seen in a game. The dome checks every 10 ticks, so a fast arrow may pass before the next check. Black hole and Fire use the follower's position and look direction at each run.

## Step 2f: the rest of the creatures and the small gaps (all 12 creatures now have a special and an awakened move)
NEW
- Rocanel: Absorption (half of every magic, projectile or explosion blow goes into a store, at most 15 of its hits; `SummonerPower.soak`) and the awakened store beam (24 blocks, whole store, at most 15x, 8 foes). The pack's "10 % chance to reset its limit" is NOT built (meaning unclear: owner to say).
- Tsubame: builds a nest where the owner stands (up to 10, saved in the player's data); `/multiverse summoner nest` and `nest go <n>` (2 s cast, not in combat, 20 s wait, same dimension); awakened Homing flies the owner and allied players within 32 blocks to the nearest nest, even in combat (allied = vanilla team).
- Solarin: Silver ward (24 blocks, 10 min: natural spawns cancelled, normal hostile mobs pushed out, elites with 100+ health and bosses ignore it); awakened Gold ward (40 blocks, elites pushed too). One ward per owner, memory only, nothing in the world changed.
- Merus: Attribute Granting STAND-IN (allies hit harder, Strength I, 10 s; there is no element system in the mod); awakened Judgement (12x to up to 8 foes in 16 blocks, paralysed 2 s). Merus' Halo (uses card modes alone) is NOT built.
- Hatch: the stung mob now fights for the owner for 60 s (one at a time), Egg Laying: up to 6 half-size young (30 s, weaker, outside the card cap, within `summonerMaxActive`).
- God arts: Descent of Rion is built with the MERUS model scaled x2 as a stand-in (45 s, God S numbers, five parts one after the other 8 s apart: right arm strike 12x, left arm shield for allies, legs shock wave 4x with knock-back, torso heals allies 30 %, head light beam 20x). Rion's own model waits for the owner's yes (file 5). King's Territory now blocks foes' teleports (ender mobs, pearls, chorus fruit; a hostile player only in the first 5 s). Phoenix Pact now takes half the blessings away for 5 minutes.
NOT BUILT: Luck blessing (no top value in the pack), Hatch's king-young every 10 s, Merus' halo, the pack's Rocanel reset chance.
COST: soak one data read per hit taken by a Rocanel; ward spawn check = one empty-map test, ward push one query (<= 24 mobs) every 20 ticks per owner; nests one list entry, a flight one int check per 10 ticks; eggs <= 6 entities per 30 s per Hatch, Throne twin 1, Rion 1 per 20 min; teleport events one empty-map test.
CAVEATS: not seen in a game. Wards and territories are memory only and end with a server restart.

## Step 3: the grimoire screen (file 8): server side, packets, client book
NEW (setting `summonerScreen` = `grimoire` (default) or `old`; the card menu of 6.71.0 is kept and used when `old`; `/multiverse summoner menu` and `/multiverse summoner grimoire` open the book)
- Client: the pack's `GrimoireBook` (pure drawing) and `GrimoireScreen` copied as delivered, plus `GrimoireClient` (first view opens the book, later ones refresh it, a late answer after closing never reopens it) and a once-a-second refresh request. 72 pictures in `textures/gui/summoner/` (book, type signs, 56 portraits) and 595 texts merged into `en_us.json` (only keys that did not exist).
- Server: `skill/GrimoireServer.java` (card book in the player's own data: a count per card of the 80-card story catalogue, plus the cards ever made; the view; every click checked again: Summoner held, one click per 5 ticks, ids must be in the catalogue, numbers cut into range, entity ids must be the sender's own followers), `skill/summon/grimoire/GrimoireCatalog` (80 ids, types, ranks, generated from `data/summons.json`) and `GrimoireRules` (pure, `GrimoireRulesTest`). Both packets registered next to the Summoner menu packets.
- Clicks built: Summon (only the 12 cards that have a creature), Recall (one, a kind, or all), Awaken (the skill's own Awakening mode), Strengthen (the skill's mode: everyone in the field), Command (Deputize), Create (1, 5 or 10, paid in magicules: base card price x (1 + 0.5 per rank), never above the free slots; slots 10 + 10 per open rank up to 90), Fuse (two different types of the same rank, recipes of chapter 876, both cards free, both removed and the result added in one step), Order (Follow 16, Attack 28, Guard 8, Scout 16 blocks of looking for foes), Art (the God arts, with the pack's ids muster, territory, awaken, pact, rion), the Power tab (6 blessings with their real numbers).
- The card book now feeds the blessings (`SummonerBlessings`): with at least one card in the book its cards count, an empty book keeps the stand-in of 2d. Followers may fill the field up to `summonerMaxActive` (16) instead of the old card cap while `summonerRealFighters` is on.
- Admin: `/multiverse summoner book give <card> <n>` and `book clear` (op), `/multiverse summoner grimoire`.
NOT POSSIBLE YET (the button says so, nothing silent): Rename and Split and the secret fusions (file 9, locked until the owner says yes), the 14 passives (file 4), magic stones (no stone item chosen: Create costs magicules only), per-card Strengthen and Awaken, Hell Mode level (shown as off), strengthening levels, stars and the awaken timer on the card page, luck.
COST: one packet per click (at most 128 entries per list), one per second while the book is open; no tick work on the server; the book is a small compound in the player's data (at most 80 ints).
CAVEATS: the screen code was drawn by the pack's own preview, never run in Minecraft; CI only compiles it. The owner asked to be shown pictures from the real game before approving this screen (CLAUDE.md rule 26): none exist yet, so the screen is not approved.

## Chunk 1 after the owner's correction ("fully finish it"): the leftovers of steps 2 and 3, built end to end
- Luck blessing: `Stat.LUCK`, top +10 (the pack names none: this mod's choice, one constant), vanilla Luck attribute, given by the Grass type.
- Magic stones: Create takes Tensura's own `tensura:magic_stone` from the inventory: none up to Rank F, then 1 (E), 2 (D), 3 (C), 4 (B), 5 (A), 6 (S) per card. The pack names no stone item or count: this is the choice, in `GrimoireRules.stones`.
- Per-card Strengthen (level 0 to 6, paid in magicules, bonus kept on the card's followers, also on new ones) and per-card Awaken (that card's followers only, own wait, price of the Awakening mode); the card page shows the level and the timer.
- Hatch as King lays one young every 10 s while its Throne stands (young may reach 12); Merus' Halo casts the Insect or Fish card by himself every 20 s while the owner is busy; Rocanel: one soak in ten does not use up the store's room (my reading of "10 % chance to reset its limit").

## Chunk 2: the 14 passives (file 4)
NEW (switches on the Power page of the grimoire; all open by mastery as in the pack; stored as bits in the player's data, a new player has them on)
- `skill/rules/SummonerPassiveRules.java` (pure, `SummonerPassiveRulesTest`) and `skill/SummonerPassives.java`. 1 Open Book (the card blessings are this passive), 2 Quiet Hands (at most 4 followers look per second, 16 items and 16 experience orbs each, brought to you), 3 Spare Page, 4 Many Eyes (foes a follower fights are outlined, 48 blocks, 24 a second), 5 Shared Burden (25 % of a blow on you goes to your Stone followers), 6 Marching Order (+4 % damage per type, up to +40 %), 7 Type Harmony (two types that make a third within 10 blocks: one 8x joint hit every 20 s), 8 Veteran Cards (a star per 100 kills of that card, +5 % each, stars in the follower's name and on the card page), 9 Last Word, 10 Chain of Command (a General is King for 60 s), 11 Echo of the Master (the 3 nearest followers repeat your other skill as a 1.5x hit, once a second), 12 Borrowed Wings (flight with a Bird or Dragon out, safe landing), 13 Unbroken Line (8 followers: no knock-back, no freezing), 14 First Summoner (once a minute under 30 % health: blessings x2 for 10 s).
- New setting `summonerCardLoss` (true): a card follower that falls loses its card from the book; Spare Page brings it back after 30 s (the pack implies that a fallen card is lost). `false` = a fallen follower never costs its card. THIS IS A DECISION FOR THE OWNER.
- Honest limits: Echo has no element (the mod has no damage element), Unbroken Line does not clear "sleep" (no sleep effect exists in the mod), Many Eyes uses the vanilla glow (everyone sees the outline, not only you).
COST: once a second per Summoner player: one follower list, a few reads, at most 4 + 1 entity queries; Harmony one pair search over <= 16 followers every 20 s; blows on a player read one int when no passive is open.
