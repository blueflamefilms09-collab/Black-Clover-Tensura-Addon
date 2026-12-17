# The Lich, once called Nameless: the boss

Status: design only. Nothing here is coded, modelled or tested.

Labels:
- **[N 79]** = the author's web novel, chapter 79 (`ncode.syosetu.com/n6006cw/81/`; the URL number is the chapter + 2)
- **[A]** = official season 2 art or still, with its file name in `refs/`
- **[clip]** = our earlier notes from the official trailers, the opening and the ep 5 scene
- **[R]** = English Wikipedia or an episode review
- **[ORIGINAL]** = made up for this mod, because the source does not say

The owner chose this version: the Lich of season 2. The owner's link, `ten-ken.fandom.com/wiki/Nameless`, refuses automated reading (HTTP 402) and was **not read**.

## 1. Who he is

- A nameless enslaved boy was turned into the Lich by cruel experiments on the floating island [R]. He became the dungeon's master: the King of the Dead (死霊の王) [A, official site].
- He commands undead and has almost endless mana. Physical and elemental attacks do nothing to him at first [official site].
- Titles: Great Sinner, Avenger [N 79].
- He calls himself "吾輩" (a grand, old-fashioned "I"), laughs "kukakaka", toys with intruders and wants to make them his servants [N 77, 78].
- Season 2 episodes 4 and 5 are his fight.

Boss bar name: **Nameless, King of the Dead**.

Novel stats, true form [N 79]: level 71, HP 4863, MP 7467, strength 934, vitality 737, agility 666, intelligence 2369, magic 4312, dexterity 1207. Use them as **proportions**: overwhelming magic, strong fists, medium speed. He first shows a fake, much weaker status (level 23) because he blocks Appraisal [N 78, 79].

## 2. Look

Copy his design from `char_5c`, `char_5f`, `ep4_1`, `ep4_3`. Model it yourself; never trace or ship the art.

| Part | What the art shows |
|---|---|
| Skull | Grey-white, angry brow ridges, long clenched teeth, black gaps in the cheeks |
| Eyes | Red, with a swirl or slit inside black sockets |
| Crown | Dull green-gold band worn **over** the hood, about 8 thin tall spikes, a point down the forehead |
| Hood | Dark, round, gold-brown edge |
| Hair | Two thick bunches of cream-white hair, one from each side, ending in sharp points. They float |
| Cape | Short, open in front, gold-brown edge, two points at the front, each with a four-pointed diamond mark |
| Robe | Very wide. Huge sleeves and lower edge torn into long jagged strips. No feet visible |
| Hands | Very large bone hands, long claws. In `ep4_1` one hand is pale and the other looks black |
| Wrists | A blue-grey pointed spike stands out of each wrist (`ep4_1`) |
| Chains | Thin grey chains hang from the wrists and cross in front of the body |
| Aura | Magenta-violet fire, white where it touches him |

| Use | Hex (robe, hair and bone sampled from `char_5c`; the rest by eye) |
|---|---|
| Robe / shadow | `#4E4E48` / `#3C3C36` |
| Hair / bone | `#EAEAE4` / `#C6C6C0` |
| Trim / crown | `#8F8062` / `#8C8A5E` |
| Eyes | `#F03A4A` with `#FF8A90` lines |
| Chain / wrist spike | `#7C7F84` / `#4A5F80` |
| Grudge fire: core / middle / edge | `#FFF0FF` / `#D61CFF` / `#3A0A6A` |

Height 3.2 blocks including the crown, hitbox 1.0 x 3.0, floating 0.3 above the floor **[ORIGINAL]**.

**Berserk look** (phase 3): a black aura swells out of him until it looks solid [N 79]. The chains glow red [clip, opening], the hair stands up, and the red glare leaves trails. He grows to 1.2 times his size **[ORIGINAL]**.

## 3. The fight

Rank **S** on the mod's ladder (suggested; the owner decides). Take health and damage from the rank table. Keep the 6%-per-second damage cap, group scaling, enrage timer and intro/defeat scenes (`docs/bosses/RULES.md`).

### Signature mechanic: Untouchable
In the novel he uses space-time magic (Dimension Shift) to step out of the world whenever something would hit him. Shishou ends that by **stealing the magic** [N 79]. The grudge furnace feeds his endless mana, and destroying it weakens him [N 78, 80].

In the mod **[ORIGINAL rules on that base]**:
- At the start every attack passes through him. He flickers into a violet outline and the bar shows a chain lock.
- There are **two ways** to break it. One is enough:
  1. **Steal Space-Time Magic.** Quick, but it uses your one steal of the fight.
  2. **Break the Grudge Furnace** (3 cores, side room). Slower and guarded, but you keep your steal for another skill. Players without Shishou use this way.
- When it breaks, he is stunned for 5 seconds and the lock shatters.

### The Grudge Pool (from phase 2)
- Every undead that dies in the hall leaves a **grudge wisp** for 8 seconds, at most 12.
- Every 10 seconds he inhales (1.5 s warning). Each wisp adds 1 **Grudge**, up to 10. Each Grudge is +4% damage.
- Counters: hit a wisp; use light, healing or purification magic within 5 blocks; or kill his undead far from him.
- If the furnace was broken, he gains only half. If it was not, he gains the full amount.
- **He never heals.** The mod bans boss healing, so Regeneration does nothing in the fight but can still be stolen.

### Phases

| Phase | Health | What changes |
|---|---|---|
| 1. The Untouchable | Locked at 100% | He toys with you: slow spells, undead waves, fake weak status |
| 2. King of the Dead | 100 to 50% | True status shown. Fast spells, scythe, Grudge Pool |
| 3. The Great Grudge | 50 to 0% | Berserk: black aura, red chains, mixed combos |
| 4. Last Grudge | at 0 | One final blast to survive, then the ending |

### Moves

20 ticks = 1 second. The place of every hit is shown first and locked for the last 10 ticks.

| # | Move | Skill behind it | Phase | Warning | What happens | Effect |
|---|---|---|---|---|---|---|
| 1 | Bone Fist | Martial Arts 体術 | 1 | 16 | Drifts in and punches. In the novel one plain punch takes half of Fran's health [N 78]; here 35% at most | Huge hand, white-violet ring |
| 2 | Chain Lash | his chains [A] | 1 | 14 | Both chains whip across a wide arc. Duck or step inside | Chains glow magenta, sparks on the floor |
| 3 | Hell Blast | Fire Magic 火魔術 | 1 | 20 | Three dark-red explosions in a line [name N 79; shape ORIGINAL] | Black fire with red core |
| 4 | Venom Bullet | Poison Magic 毒魔術 | 1 | 12 | 7 bolts in a fan, each leaves a small pool for 4 s [name N 79] | Dark violet-green drops |
| 5 | Gravity Pressure | Great Earth Magic 大地魔術 | 1 | 24 | Circle of heavy gravity for 3 s: slow, no jumping [name N 79] | Floor slabs sink, dust falls fast |
| 6 | Overlord Undead Summoning | Undead Magic 死霊魔術 | 1 | 40 | 4 + 1 per extra player, at most 10 alive [N 78] | Rows of white rune circles, undead rise kneeling (`ep4_5`) |
| 7 | High Undead Summoning | the same | 2 | 30 | An insect swarm chases one player and slows them. Fire or any area hit clears it [N 79] | One moving cloud, not many mobs |
| 8 | Terror | Fear 恐怖, Panic 恐慌 | 1 | 24 | Cone. Looking at his eyes gives 4 s of illusions: friends seem to vanish [R, ep 3]. **Look away** | Violet flood, two red eyes fill the dark |
| 9 | Mind Reading | 読心 | 2 | none | Every 20 s he dodges the attack you used most. A red eye sign shows which one. Change your attack | Small red eye over his hand |
| 10 | Curse Word | Curse Speech 呪言 | 2 | 20 | One glowing word: "Kneel" (crouch or be rooted), "Silence" (stand still or lose skills for 3 s) **[ORIGINAL]** | Red broken letters in the air |
| 11 | Four Elements | Water, Great Sea, Earth, Wind | 2 | 18 each | Wave, stone spikes, wind cutters, then whirlpool. Each stolen element leaves a gap **[ORIGINAL]** | Normal elements with violet edges |
| 12 | Dark Spears | Dark Magic 闇魔術 | 2 | 16 | 8 spears rise around him and fire one by one | Black spears, violet trails |
| 13 | Grudge Scythe | chained scythe [clip, PV2] | 2 | 22 | Three sweeps and a long pull on the chain | Magenta flame blade |
| 14 | Soul Drain | Life Drain 生命吸収, Mana Absorption 魔力吸収 | 2 | 20 | Beam on one player: takes health and mana. Break it by getting behind a pillar. He gains Grudge, not health | Thin red and blue threads |
| 15 | Netherworld Gate | Netherworld Magic 冥府魔術 | 2 | 30 | Pit of black hands pulls for 3 s | Flat black disc, violet rim |
| 16 | Space Step | Space-Time Magic 時空魔術 | 1 | 10 | Vanishes and appears behind someone; slows time in a small circle | Violet outline, thin cracks in the air |
| 17 | Great Grudge Sphere | Great Vengeful Spirit 大怨霊 | 3 | 50 | A red sphere of rings, held up by many hands [clip, opening]. Hit its rings 6 times before it lands | Red rings, purple lightning |
| 18 | Law of Defilement | 不浄の理 | 3 | 30 | Rips the grudge out of his own undead [N 79]. They crumble and he gains 1 Grudge each. Kill them first | Violet streams into his chest |
| 19 | Last Grudge | Grudge Conversion 怨念変換 | 4 | 12 s | See below | Everything goes dark, then white-violet |

The novel names moves 3, 4 and 5 but does not say which skill each belongs to. Those links are our choice.

### Last Grudge and the ending
In the story, killing him risks a giant grudge explosion [N 80], and his head survives to release his resentment [R, ep 16 in overall numbering].

1. At 0 health the body falls apart. The crowned skull stays in the air and screams.
2. Twelve seconds. Three orbs of the boy's blue light appear. Standing in a light protects you. Each light holds up to 3 players; more lights appear for bigger groups.
3. The blast. Outside the light it takes 80% of max health, never a one-hit kill at full health.
4. Silence. The skull cracks, the red eyes turn soft blue, and for a moment a small light in the shape of the boy stands there (`ep5_6`). It bows and fades.
5. The Memory Cell opens.

Steps 2 to 5 are **[ORIGINAL]**. The boy is a small child: calm, clothed, only made of light, never a target. Show no torture.

## 4. Stealing his skills

### In the story
Skill Taker always succeeds, takes **one** chosen skill, works **once per target**, and has a long cooldown. Extra-class skills cannot be taken by the normal version [glossary; N 76]. It is used twice in the Lich fight: first on his Space-Time Magic [N 79], then again after the System Lady upgrades it to SP [N 80].

### In the mod [ORIGINAL, based on that]
The owner wants **any** of his skills to be stealable.

1. **Pick.** Appraise him and choose from the list. At first the list shows only his fake status (9 skills, Space-Time Magic marked "???" but selectable). After the lock breaks, all 36 show.
2. **Steal.** Within 10 blocks, hold the steal key for 1 second. A black shadow hand pulls a glowing word out of his chest into the blade.
3. **It always works** if the hold finishes. Being hit cancels it and does not use it up.
4. **Once per fight.** He loses that skill for the rest of the fight, for everyone.
5. **Second steal.** If the wielder has the System Lady's power active, they get one more, as in the story.
6. **Magic stone.** When he dies, the sword eats his stone and the wielder picks 1 more skill, guaranteed. The 2 Extra skills can **only** be taken this way.
7. Skills you own are greyed out. With 2 per win the full set takes 18 wins, fewer with the second steal. Settings: `stealsPerFight` (1), `systemLadyBonus` (1), `stoneSkills` (1).

**Grudge Absorption** is his signature skill: the mod allows one holder per server, so it can be taken only while nobody holds it. No Shishou? Normal loot and the usual signature roll still apply.

### All 36 skills [N 79]

| # | Skill | He loses | The wielder gets |
|---|---|---|---|
| 1 | Chant Shortening 詠唱短縮 Max | Warnings of 3, 4, 5 are 50% longer | Sword spells: 20% shorter cooldown |
| 2 | Wind Magic 風魔術 Lv7 | Wind part of 11 | Wind Magic; if owned, +15% to it |
| 3 | Appraisal Interference 鑑定妨害 Lv5 | His true status shows at once | Others cannot appraise you |
| 4 | Panic 恐慌 Lv9 | The illusions in 8 | Hits can make mobs run for 2 s |
| 5 | Fear 恐怖 Lv7 | 8 becomes a narrow cone | Active cone: weakness 4 s |
| 6 | Regeneration 再生 Max | Nothing (bosses do not heal) | Slow healing out of combat |
| 7 | **Space-Time Magic 時空魔術 Lv7** | **Untouchable** and move 16 | Active: short teleport, and a 3 s slow field |
| 8 | Curse Speech 呪言 Lv6 | Move 10 | Active: one word that roots an enemy 2 s |
| 9 | Instant Regeneration 瞬間再生 Lv4 | Stuns last 1 s longer | Once per 5 minutes: heal 30% when below 20% |
| 10 | Undead Control 死霊支配 Max | 2 fewer undead per summon | Weak undead ignore you |
| 11 | Undead Magic 死霊魔術 Max | Moves 6 and 7 | Active: summon 2 skeletons, 30 s |
| 12 | Mental Resistance 精神異常耐性 Lv9 | Taunts and confusion work on him | Fear, blindness, nausea last half as long |
| 13 | Life Detection 生命感知 Lv6 | He loses sight of invisible players | Outlines living things within 16 blocks |
| 14 | Life Drain 生命吸収 Lv7 | Health part of 14 | 3% of your damage heals you |
| 15 | Great Sea Magic 大海魔術 Lv3 | Whirlpool in 11 | Active: whirlpool |
| 16 | Martial Arts 体術 Lv7 | Move 1 | +15% damage with empty hand or gauntlets |
| 17 | Great Earth Magic 大地魔術 Lv3 | Move 5 | Active: gravity circle 2 s |
| 18 | Earth Magic 土魔術 Max | Spikes in 11 | Earth Magic; if owned, +15% |
| 19 | Mind Reading 読心 Lv4 | Move 9 | A short red flash before a boss's big hit |
| 20 | Poison Magic 毒魔術 Lv8 | Move 4 | Active: poison bolt fan |
| 21 | Fire Magic 火魔術 Lv6 | Move 3 | Fire Magic; if owned, +15% |
| 22 | Magic Sense 魔力感知 Lv7 | Homing on 4 and 12 | Magic Sense; if owned, +8 blocks |
| 23 | Mana Absorption 魔力吸収 Lv7 | Mana part of 14 | Hits give back a little sword mana |
| 24 | Water Magic 水魔術 Max | Wave in 11 | Water and Ice Magic; if owned, +15% |
| 25 | Netherworld Magic 冥府魔術 Lv8 | Move 15 | Active: small pit of hands |
| 26 | Dark Magic 闇魔術 Lv5 | Move 12 | Darkness Magic; if owned, +15% |
| 27 | Chant Cancel 詠唱破棄 | He can be interrupted during 3, 4, 5 | First spell of a fight has no cast time |
| 28 | Status Immunity 状態異常無効 | Poison, slow and burn work on him | Immune to poison and wither |
| 29 | Undead Strengthening 死霊強化 | His undead lose 25% damage | Your summons: +25% damage |
| 30 | Sealing Nullification 封印無効 | Sealing skills work on him | Your skills cannot be sealed for more than 2 s |
| 31 | Magic Control 魔力操作 | Spells are 20% slower | Sword skills cost 10% less mana |
| 32 | Grudge Absorption 怨念吸収 (unique, one per server) | The whole Grudge Pool | Nearby undead deaths give Grudge, +2% damage each, max 10, 15 s |
| 33 | Grudge Conversion 怨念変換 (unique) | Last Grudge hits 50% softer | Turn 10% of damage taken into sword mana |
| 34 | Appraisal Disguise 鑑定偽装 (unique) | His fake status | Show others a fake status |
| 35 | Great Vengeful Spirit 大怨霊 (**Extra**, stone only) | Cannot be stolen in the fight | Active: small red sphere, long cooldown |
| 36 | Law of Defilement 不浄の理 Lv8 (**Extra**, stone only) | Cannot be stolen in the fight | Active: destroy your own summons, +5% damage each for 10 s |

Every number is a first suggestion and goes in the server config. English skill names are our own translations.

## 5. Other loot

- **Robe of Resentment** (恨みのローブ), named in the novel [N 79].
- Suggested signature drop: the **chained grudge scythe** [clip, PV2]. Weapons need Tensura engravings and Better Combat files (repo rules 6 and 13).
- The crown as a head relic **[ORIGINAL]**.

## 6. Where it plugs into the mod

Seen in the 5.49.1 source. The current version may differ, so check first.

| Need | Existing thing |
|---|---|
| Boss class, roster, spawn gate | `arc/kakashi/*` is the closest example (`KakashiBoss`, `KakashiBosses`, `KakashiMoves`) |
| Body | `client/bossmesh/*`, `mesh/EntityMeshData`, `tools/blender/bl_entity.py` |
| Skill list on the sword | `shishou/ShishouSkill`. Add new entries **at the end** with new numbers; never renumber |
| Chance-based steals | `shishou/ShishouStealTable`. Leave it alone; the boss needs its own guaranteed table |
| Boss bans | `boss/rules/BossSkillPolicy` refuses Unique and Ultimate skills on bosses. So his skills are **moves in code plus a table of rewards**, not real Tensura skills on the entity |
| Damage cap | `boss/budget/*`. Untouchable must cancel damage **before** it, and `/kill` must still work |
| System Lady link | `../reincarnated_as_a_sword/SYSTEM_LADY_ULTIMATE.md`, if it has been built |

## 7. Sources

- Novel [ch 76](https://ncode.syosetu.com/n6006cw/78/), [77](https://ncode.syosetu.com/n6006cw/79/), [78](https://ncode.syosetu.com/n6006cw/80/), [79](https://ncode.syosetu.com/n6006cw/81/), [80](https://ncode.syosetu.com/n6006cw/82/), [81](https://ncode.syosetu.com/n6006cw/83/), [glossary](https://ncode.syosetu.com/n6006cw/1/)
- [Official site](https://tenken-anime.com/story.html), [Wikipedia](https://en.wikipedia.org/wiki/Reincarnated_as_a_Sword)
- Clips: [PV2](https://www.youtube.com/watch?v=kbtRqqa2GyA), [season 2 opening](https://www.youtube.com/watch?v=4FCUWOqNwCc)

The 36 skills were read twice, separately, and both lists match. Chapters were read through a page reader that summarises. Episodes 4 and 5 were not watched in full.
