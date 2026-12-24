# New Order and Themis

New Order (`new_order`, Unique) and what it grows into, **Themis, Lord of Divine Law** (`themis`, Ultimate, Lord class). Touch a thing, say its name, give it a rule.

**It starts OFF.** Set `newOrder = true` in `serverconfig/nusmp/nusmp-neworder-server.toml`. The live game rule `nusmpNewOrder` must be on too (it is by default).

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

| Rule | Opens | What it does |
|---|---|---|
| Body | 0% | Strong (melee +20 to 40%, Themis 50%), Tough (15 to 30% less damage), Swift (+15 to 30% speed, no fall damage) or Mend (6 to 10% health every 20 s) |
| Vacuum | 0% | a ball without air: 2 s of grace, then damage every second, fires go out. It hurts you too |
| Bind | 0% | the touched foe is held once if it moves |
| Hazard | 0% | fire, freezing or drowning cannot hurt you |
| Footing | 0% | stand on air and water, 6 s at a time |
| Slick | 0% | a patch of ground slows foes |
| Giant | 25% | an air giant copies your swing after a 1 s warning |
| Shove | 25% | throws up to 6 foes back |
| Heal Cut | 25% | the touched creature heals 40% less |
| Weapon | 50% | a second hit, at most twice a second |
| Volley | 50% | up to 8 of your shots turn to your target |
| Wall | 50% | hard air in front of you, 20% of your health |
| Catch | 75% | stops one shot and sends it back |
| Rebel | 75% | the next theft of this skill fails and hurts the thief; New Order is then quiet for 5 minutes |
| World of Order (Themis) | 0% | one ban for everybody in 24 blocks, shown 2 s before it starts: No Warping, No Casting (25%), No Striking (50%) |
| Gravity (Themis) | 50% | foes are heavy and flyers fall |
| Sanctuary (Themis) | 0% | up to 8 allies take 10% less damage |
| Refuse (Themis) | 0% | turns away one bad effect every 20 s |

All damage goes through `BalanceLaw`. A Themis hit is worked out by both laws and the larger one counts, so evolving never makes a hit weaker. This skill never cuts more than 40% of a hit.

## Getting it

- The player who kills a boss has a 1% chance to learn it (`bossDropPercent`). The skill shop does not sell it.
- It can be stolen or traded. The new owner starts with fresh shapes.
- It evolves into Themis at full mastery with 1,000,000 EP (`evolveMinEp`), under the mod's normal evolution switch.

## Admin

- `/skilltest grant <player> new_order` or `themis`
- `/neworder info <player>`, `/neworder clear <player>` (level 2)
- Settings: `newOrder`, `power`, `bodyPower`, `themis`, `evolveMinEp`, `worldRadius`, `worldInPvp`, `rebel`, `bossDropPercent`, `maxFields`

## Worst-case cost

- A player with no rule: one map lookup a tick.
- A standing field: one search a second for at most 24 creatures. The Wall: a small search every second tick for 6 s. At most 40 fields on the whole server (`maxFields`).
- Packets: one per effect to players near it, one small one to the owner when a seal changes. A wheel pick is accepted at most once in 4 ticks.
- Drawing: at most 400 quads for one effect, at most 12 full effects a frame.

## Code

`skill/neworder/` (pure rules, settings, packets, start-up), `skill/NewOrderSkill`, `NewOrderRuntime` (seals, time, price), `NewOrderEffects` (what each rule does), `vfx/client/OrderMesh` and `layer/NewOrderLayer` (3D effects), `client/neworder` (wheel and display). Picture makers: `tools/neworder/`.
