# 08 - Rewards, Djinn, EP and the relic nerf list

## 1. What drops where

| Source | Gives | Changes from today |
|---|---|---|
| Floor bosses (every 10th floor) | The Crucible of Choice (relics, as today) + the boss's own cosmetic / part (see `04`) + a first-clear title | **Basic relics stay with the bosses** (the owner's rule). New: one named drop per boss |
| Mini bosses (behind puzzle doors) | A chest of the room's family, or a family drop | New |
| The hidden mini boss | **35 % Djinn Seal** | New. One mini boss per 10 floors is secretly "hidden": its room has a Djinn star over the door that only shows after the puzzle is solved |
| Hidden-world bosses | A Unique item + 35 % Djinn Seal + Shadow Cores + a title | New |
| Overstay Bosses | A crafting part + the overstay timer stops for the party | New |
| Escape rooms | One item of their family (24 rooms, 19 families; see `06`) | New. Replaces the "normal loot" puzzles pay today |
| Puzzle door after an escape room | 25 % skip gate / 25 % mini boss / 50 % chest **(owner to confirm)** | New. **Skip gates then appear only here**; the random rift skip gates stop (setting `randomRifts = true` brings them back). The pocket-tomb mega-rare rifts are **kept** (they are their own system) |
| Elites | A guaranteed graded item | They exist from floor 1 now |
| Floor goals | The first-clear prize (as today, only if done before the 10-minute timeout) | Tied to earned stairs |

**My change to the 25/25/50:** no skip gate on the floor just before a boss floor (the gate would skip the boss, and today's rule already forbids skipping past a boss floor), and at most one skip gate per party per 10 floors. Every other puzzle door is a chest or a mini boss.

## 2. Djinn
- **Djinn stop dropping from relic loot.** The 3 % vault/Treasury chest source (`DjinnSources.vaultSeal`) is turned off. Setting: `djinnFromVaults = true` brings it back.
- **New sources:**
  - The Djinn escape rooms (3 variants: Djinn's Question, Flooded Throne, Mirror of Kings): one Seal each.
  - The hidden mini boss: 35 %.
  - Hidden-world bosses: 35 %.
- **Kept:** the 4 old floor bosses' once-per-world Seals, the pocket tombs' 6 %, players trading Seals, the Seal returning on death, and admin grants. (Rule 17: nothing Djinn-related is removed.)
- **"Djinn core" = the existing Djinn Seal.** No new item.
- The ledger still allows one of each Djinn. If all 36 are taken, a Djinn source gives a God-grade relic chest instead.
- **How many Seals per hour, roughly:** at most 1 Djinn room per party per 10 floors, plus about 1 hidden mini boss per 10 floors at 35 %. That is about 1.35 Seal chances per 10 floors per party, from floor 31. That is more than today's 3 % chests for a party that clears floors, but each Seal now costs a real puzzle or fight. **To watch:** with 36 Djinn and many parties, all Djinn could be taken in the first weeks. Setting `djinnSourceRate` (1.0 = as written) lets the owner slow it.

## 3. EP
- **Relics no longer raise EP** (see the list below and `relic_changes.json`). The grade EP lift (0.5 % to 12 %, capped at 25 % in total) goes to 0.
- **Dungeon EP rewards:** today's floor quests give stat points (dungeon-only) and Shadow Cores. Unchanged. The bosses give no EP; their prize is the item, the title and the depth.
- The 50,000 EP gate (`02`) uses Tensura's EP. With the relic lift gone, players cannot "buy" the gate with relics. That is the point.

## 4. The relic nerf list (proposals, old vs new)

| Relic | Grade | Old | New | Why |
|---|---|---|---|---|
| *All relics (grade lift)* | Rare-Genesis | +0.5 / 1 / 2.5 / 6 / 12 % EP, cap 25 % | 0 | EP out, as asked |
| Brooch of Po'eur | Legend | +8 % max magicules | +15 % magicule regeneration | EP out |
| Old Master's Spellbook | Unique | +8 % max magicules | -6 % magic cost | EP out |
| Scepter of the Double Moon | Legend | +8 % max magicules | +8 % chant speed | EP out |
| The Bifrost | Legend | +10 % max magicules | +10 % chant speed | EP out |
| Neket's Practical Mage Robe | Rare | +5 % max magicules | +8 % magicule regeneration | EP out |
| The Power Stone | God | +50 % magicules and aura, regen x2 | +0 %, regen x1.5 | The biggest EP boost in the mod |
| The Infinity Gauntlet: the Snap | Genesis | 48 blocks, half the current health of every foe, a boss 10 % | 24 blocks, a quarter, a boss 5 %; never in escape rooms or hidden worlds | Clears a floor in one press |
| Hand of Vecna | God | +7 attack | +4 attack | The highest flat bonus found |

- **No relic is removed.** Every change sits behind `relicRebalance2` (false = old numbers).
- **Not changed:** the Djinn Maso +25 % EP spike, which is a Djinn power. Rule 17 protects it. **Owner to decide.**
- **Not done:** a full audit of every relic. This list covers every relic the code search found with a direct max-magicule or max-aura modifier, plus the two strongest God/Genesis effects I saw. A full pass is its own task.
