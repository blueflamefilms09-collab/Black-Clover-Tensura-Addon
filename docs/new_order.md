# New Order and Themis

New Order (`new_order`, Unique) and what it grows into, **Themis, Lord of Divine Law** (`themis`, Ultimate, Lord class). Touch a thing, say its name, give it a rule.

**It starts OFF.** Set `newOrder = true` in `serverconfig/anime_multiverse/neworder-server.toml`. The live game rule `animeMultiverseNewOrder` must be on too (it is by default).

The idea of naming a thing and giving it a rule comes from the series. The numbers, the four Themis rules and the name "Themis, Lord of Divine Law" are **ours, not canon**. All writing, icons and effects are our own.

## How to use it

| You want to | Do |
|---|---|
| see every rule | press the **Rule Wheel** key (`;`, can be changed in Controls) |
| pick a rule | click it on the wheel, or turn the skill's modes as with other skills |
| set the rule | hold the skill key for 1 second |
| change Body, Hazard or World | tap the skill key: it turns to the next open one |
| end a rule | sneak and press, or right click it on the wheel |

New Order has two great seals. Themis has two great seals and one small one (two from 50% mastery). A seal rests 8 / 6 / 5 / 4 seconds after its rule ends. The small display at the lower left shows each seal, its time as twelve beads, and grey while it rests.

## The rules

Times are "new skill to full mastery / Themis". A rule without a time stands until you drop it.

| Rule | Opens | Stands | What it does |
|---|---|---|---|
| Body | 0% | until dropped | **Strong** (melee +5 to +76 and +20 to 40%, Themis 50%), **Tough** (+15 to +56 armor, up to +40 toughness, 15 to 30% less damage), **Swift** (+15 to 30% speed, no fall damage) or **Mend** (6 to 10% health every 20 s) |
| Vacuum | 0% | 15 to 45 s / 60 s | a dome of 8 to 16 blocks (Themis 24), never against you or your friends. Four airs: **Airless** (damage, Wither, Nausea), **Poison** (Poison and Tensura magicule poison), **No Healing** (nobody in it heals), **Stolen Healing** (nobody in it heals, half goes to you) |
| Bind | 0% | 5 s | chains to the ground: no walking, jumping, flying or casting. A player is held at most 3 s, a boss 1 s, less when chained again soon (`BalanceLaw`) |
| Hazard | 0% | until dropped | fire, freezing or drowning cannot hurt you |
| Footing | 0% | until dropped | walk off an edge and the air carries you, jump again in the air to climb, sneak to come down. Real flight at full mastery and in Themis |
| Slick | 0% | 15 to 30 s / 40 s | wet ground: foes are slow, slide and fall over |
| Giant | 25% | until dropped | swing at a spot up to 12 blocks away: 1 s later the fist strikes there with your own full blow (weapon, enchantments and the effects you have switched on), at most 8 foes. Looks like a see-through copy of you, three times as tall, with your held item (client setting `giantCopy=false`: the figure of air) |
| Shove | 25% | at once | throws up to 6 foes back |
| Heal Cut | 25% | 15 to 30 s / 40 s | cuts 15 to 30% of the target's full health away (a boss 5%) and it heals 40% less |
| Weapon | 50% | 45 s (50%), 60 s mastered, 90 s Themis | flag swords: 1, 2 from 75%, 3 mastered, 5 in Themis; each strikes a foe within 4 blocks in sight about once a second for 20 / 25 / 30% of the named weapon's damage. `flagSwords=false`: the old second hit, until dropped |
| Volley | 50% | 15 to 30 s / 40 s | up to 8 of the shots you fire chase the foe you look at |
| Wall | 50% | 12 to 30 s / 40 s | hard air in front of you, 20% of your health |
| Catch | 75% | waits 10 s | stops the next enemy shot and sends it back |
| Rebel | 0% | always | needs no seal. Nobody can steal or copy this skill: the thief is hurt and loses every skill (Tensura `anti_skill`) until they press the chat button or type `/neworder giveback`. Mobs lose their skills for 60 s, bosses for 10 s |
| World of Order (Themis) | 0% | 45 to 120 s | a glass dome of 24 to 48 blocks with one ban for foes, shown 2 s before it starts: No Warping, No Casting (25%), No Striking (50%) |
| Gravity (Themis) | 50% | 10 to 20 s | foes are slow and cannot fly; they can still jump |
| Sanctuary (Themis) | 0% | until dropped | you and your allies (8 at most) get Regeneration I, Resistance I and take 10% less damage |
| Refuse (Themis) | 0% | until dropped | turns away one bad effect every 20 s |

A third rule asks which standing rule to drop. The great rules of Themis are announced to every player on the server, other rules to players within 24 blocks (`chatLine`).

All damage goes through `BalanceLaw`. A Themis hit is worked out by both laws and the larger one counts, so evolving never makes a hit weaker. This skill never cuts more than 40% of a hit.

## Getting it

- The player who kills a boss has a 1% chance to learn it (`bossDropPercent`). The skill shop does not sell it.
- It can be stolen or traded. The new owner starts with fresh shapes.
- It evolves into Themis at full mastery with 1,000,000 EP (`evolveMinEp`), under the mod's normal evolution switch.

## Admin

- `/skilltest grant <player> new_order` or `themis`
- `/neworder info <player>`, `/neworder clear <player>`, `/neworder rebel <owner> <thief>` (plays the punishment for theft; level 2), `/neworder giveback` (every player)
- Settings: `newOrder`, `power`, `bodyPower`, `themis`, `evolveMinEp`, `worldRadius`, `worldInPvp`, `rebel`, `bossDropPercent`, `maxFields`, and since 7.24.0 `bodyGear` (flat melee and armor of Strong and Tough), `bindChains`, `chatLine`, `wornRunes`: off = as before Since 7.25.0 `gravityJump` (false = foes cannot jump in Gravity) and `sanctuaryBuffs` (false = only less damage).

## Worst-case cost

- A player with no rule: one map lookup a tick.
- A standing field: one search a second for at most 24 creatures. The Wall: a small search every second tick while it stands (at most 40 s). At most 40 fields on the whole server (`maxFields`).
- Giant: one search a swing, at most 8 full blows. Footing: one step effect every 3 ticks at most. Worn runes and domes are sent again every 5 s.
- Packets: one per effect to players near it, one small one to the owner when a seal changes. A wheel pick is accepted at most once in 4 ticks.
- Drawing: at most 400 quads for one effect, at most 12 full effects a frame.

## Code

`skill/neworder/` (pure rules, settings, packets, start-up), `skill/NewOrderSkill`, `NewOrderRuntime` (seals, time, price), `NewOrderEffects` (what each rule does), `vfx/client/OrderMesh` and `layer/NewOrderLayer` (3D effects), `client/neworder` (wheel and display). Picture makers: `tools/neworder/`.
