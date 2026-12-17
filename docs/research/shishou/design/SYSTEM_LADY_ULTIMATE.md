# 「The System Lady」: God Class Ultimate Skill, full design

For the build session of `anime_multiverse` (NeoForge 1.21.1). **Design only: nothing here is coded or tested.** Replaces the short sketch in `SHISHOU_RESEARCH.md` sections E.1, E.2 (trigger and reward) and E.4. The cutscene beats in E.2 stay valid.

**Labels.** [anime] = S2 ep 5 clip or official synopsis. [novel] = web novel ch 80–83. [wiki] = tensuranightmares.wiki.gg or tensura.wiki.gg, read 2026-12-16. [mod] = this repo's own docs. **[design]** = invented here, change freely. All costs, cooldowns and damage numbers of her kit are [design] unless marked.

---

## 1. At a glance

| | |
|---|---|
| Class | **GOD** (`UltimateClass.GOD` [mod]) |
| Comes from | **Shinso System** (Unique, new) + **Shishou** (existing LORD ultimate) |
| Who can hold it | only Shishou's wielder, so one per world by nature |
| Own resource | **Authority** (権限), 0 to 100,000, white-gold bar |
| Currency | **Evolution Points** (自己進化ポイント), earned by feeding and ranking up |
| Max mastery | 50,000 (the mod's GOD value) with unlocks at 25 / 50 / 75 / 100% |
| Passives | 10 |
| Active modes | 9 |
| Finisher | **A Smiling Farewell**: she spends herself to save you, then goes silent |
| Screens | 7, opened from one System menu |

**Fantasy in one line:** Great Sage answers questions; the System Lady *takes the controls*, rewrites your skills in the middle of a fight, and loves you enough to be erased for it.

---

## 2. What "god tier" means (the bar she has to clear)

### 2.1 The six God skills of TR Nightmares (wiki text; costs corrected from the 1.0.6.6 jar)

| God skill | Obtain cost | Main gates | What makes it a god |
|---|---|---|---|
| **Akashic Records** | 20M MP | Astral Light mastered, 60M EP | creates Unique/Ultimate skills (3 at a time); learns every skill of a recorded target; 75% dodge; +35 mastery and learning; cannot be copied; MP reactor up to 525% |
| **Azathoth** | 20M MP, minus 5M per True Dragon [jar] (wiki: 4.15M) | Raphael (Wisdom) + Beelzebuth mastered, 100 subordinates, 100 mastered skills, 40M EP (60M without a True Dragon) | Nihility bar (100,000); ignores resistances, degrades nullifications; kills anything under 60% of your EP; 450 + 150 damage hold; own dimension; barrier of x4 to x6 HP |
| **Nodens** | 3.4M MP plus the analysed ultimates | Lucifer, 150 mastered skills, 8 analysed ultimate modes, 40M EP | copies an ability's mode after being hit by it; drains EP/MP/AP to 0 under 40% EP; immunity to seals it has stored |
| **Tenebrosum** | 35M EP | 4 skills mastered, True Demon Lord, 5 Uniques | Souls currency; revive for 5,000 Souls; borrows subordinates' ultimates |
| **Yog-Sotohort** | 2.501M MP | Yog-Sothoth mastered, 10M EP, 3 stolen "data" | 250 to 300 bonus damage; blocks hits for MP; 650-damage cutter; 300 to 600 s prison; steals a skill for 30 min, 60 mastered [jar] (wiki: 20) |
| **Zehirete** | 30M MP | Astraea mastered, 30M EP, 3 slaying tasks | Spiritron bar; creates up to 5 blessings; gives blessings to allies |

Most of those wiki pages are marked work in progress. **Where they differ, trust the jar**: it is what players actually run.

**Default values read from `trnightmare-1.0.6.6`** (config class and language file; game logic not decompiled):

| Skill | Values |
|---|---|
| Akashic Records (now titled "God of Origin") | 20M MP, 60M EP; +35 mastery, +35 learning; 75% dodge; 3 created skills (+2 with the Star King); 5 s creation cooldown; reactor 5% / 10% of max MP every 115 ticks, cap 525%; Godly Body 1.5M MP |
| Azathoth | Soul Gluttony range 12, 50 damage, 500 MP per tick; Imaginary Blade 250 damage, 25% to pierce; 50% chance to cancel a dodge; Soul Nucleation 50,000 Nihility |
| Nodens | 3.4M MP, 40M EP, 150 mastered skills, 8 analysed modes; Nihility cap 100,000 |
| Yog-Sotohort | 2.501M MP, 10M EP; theft 50,000 MP; takeover 100,000 MP, never on bosses; prison 75,000 MP; never copies Ultimates |
| Tenebrosum | soul bonus damage capped at 500 |
| Zehirete | at most 5 blessings |
| God class | 50,000 mastery; needs the `god_skills` gamerule; optional one-owner rule |

### 2.2 The pattern

A god skill is **not** simply a bigger number; some Lord skills hit harder [mod study]. Five things make it a god:

1. its **own resource bar**;
2. it **breaks rules** (resistance, nullification, dodge, seals, time);
3. it **takes or creates skills**;
4. it uses **EP gates** (you erase what is far below you);
5. it opens a **new system with its own menu**.

### 2.3 Does she clear it?

| God trait | Best existing example [wiki] | The System Lady |
|---|---|---|
| Own resource | Nihility, 100,000 | Authority, 100,000 |
| Ignore resistances | Azathoth's Null | Root Access (P8) |
| Cannot be copied or read | Akashic's Deep Storage | Deleted Name (P7) |
| Dodge | Akashic 75% | Forecast 60%, 75% mastered (P4) |
| Mastery gain | Akashic +35 | Parallel Thought +40 (P3) |
| Seal immunity | Nodens, only for stored seals | Sealing Nullification, all of them (P6) |
| EP-gated erase | Azathoth under 60% | Core Pierce under 60% (A6) |
| Skill theft | Yog: 1 skill, 30 to 60 min, no ultimates [jar] | Skill Taker SP: permanent up to Unique, plus one ultimate *mode* for 20 min (A4) |
| Skill creation | Akashic, 3 slots | Sanctuary Library, 3 slots (A8) |
| Revive | Tenebrosum, 5,000 Souls | Top Priority (P9) and Farewell (A9) |
| Fights for you | Auto Battle Mode: you must rejoin the world to leave it | Authority Transfer: leave at any time (A2) |
| Cutscene and story state | Nodens has an awakening text; Ascension has altar cutscenes | two cutscenes, plus the silence state |

Where she is **deliberately weaker**: no personal dimension, no subordinate economy, no MP over the cap, and she can go silent.

---

## 3. How you get her (four stages, built on the episode)

| Stage | Name | How | What you have |
|---|---|---|---|
| 1 | **Shinso System** (Unique) | granted when you claim Shishou | voice notices, Status and Skills screens, +10 mastery and learning (equal to Great Sage's 10 [wiki]), analysis 20 blocks |
| 2 | **The takeover** (S2 ep 5) | first time you use Unleash Potential while under 25% health, or against a boss | the cutscene, then 30 s of the real god kit for free, then the farewell |
| 3 | **Silence** | right after the farewell | only **Information Notice** and **Language Translation** [novel]. Her screens are greyed out; the menu shows "Recoverability: 2%" [anime] |
| 4 | **The System Lady** (God) | raise recoverability from 2% to 100%, then meet the gates | the whole kit below |

Stage 2 gives a taste of the power, stage 3 takes it away, stage 4 is the climb to get her back. Canon ends at stage 3; **bringing her back is [design]**.

**Recoverability tasks [design]** (each adds the shown share, shown in the menu with progress):

| Task | Adds |
|---|---|
| Sword rank-ups after the farewell (5) | 5 x 6% |
| Feed Shishou 20 high-grade magic stones | 18% |
| Win 10 boss fights while holding him | 20% |
| Absorb 5 different Unique-holder skills | 15% |
| Speak to her every in-game day for 7 days (one press, she does not answer) | 15% |

Total 98%, plus her own 2%.

**Final gates** (all server config): Shinso System mastered; Shishou mastered; sword level 100; 100 mastered skills; **40M EP**; max MP of **5M**. The EP and skill counts match Azathoth's with a True Dragon [jar]; 5M MP sits between Yog-Sotohort (2.5M) and Akashic (20M). Add a config switch `godSkillEnabled`, since Nightmares also hides its gods behind a gamerule.

**On awakening:** a short second cutscene. The 《 》 box opens on its own and reads *"Recoverability: 100%. ... Good morning, Master."*

---

## 4. Authority, the resource

| | Value |
|---|---|
| Range | 0 to 100,000 |
| Passive gain | 100/s, 250/s mastered |
| On kill | +2,000; +20,000 for a boss |
| Feeding a magic stone | +500 to +5,000 by grade |
| While Unleash Potential runs | no passive gain |
| At 0 | her modes lock until 10,000; passives P4, P6 and P8 switch off |

Compute it lazily from a timestamp, as the sword's mana already is. No per-tick work.

**MP costs** use the mod's GOD rule: `max(flat, maxMP x 5% x flat / 4,000)` [mod]. "Flat 4,000" below therefore means 5% of your max MP late game.

---

## 5. Passives

| # | Name | Japanese | Effect | Basis |
|---|---|---|---|---|
| P1 | **Information Notice** | 情報通知 | Announces level-ups, new skills, low health, enemies charging a skill, and anyone within 48 blocks who appraises you. Works even while she is silent | [novel] keeps it after the farewell; warnings [design] |
| P2 | **Language Translation** | 言語翻訳 | Shows the name of the skill an enemy is casting, above its head. Works while silent | name [novel], effect [design] |
| P3 | **Parallel Thought** | 並列思考 | +40 mastery and learning. Two extra skills always count as in-slot | skill [anime/novel], numbers [design] |
| P4 | **High-Speed Thought: Forecast** | 高速思考 | 60% dodge (75% mastered) on melee and projectiles; casting is instant. Attackers above 140% of your EP ignore the dodge | skill [novel], dodge [design] from her "91%" forecast |
| P5 | **Heavensight** | 天眼 | Your hits ignore dodge and always find the weak point (guaranteed crit). See hidden and invisible targets, and their real status, within 48 blocks | [anime]/[novel] |
| P6 | **Sealing Nullification** | 封印無効 | Immune to skill seals, Anti-Skill's lock, prisons, magic jamming and time stop | skill [novel]; list [design] |
| P7 | **Deleted Name** | (個体名削除) | You cannot be appraised, copied or plundered. Readers see `《ERROR: name deleted》` | her deleted name [novel]; effect [design] |
| P8 | **Root Access** | — | Your damage ignores resistances and lowers nullification by one step. Costs 50 Authority per hit | [design] |
| P9 | **Top Priority: Protect the Wielder** | — | A lethal hit leaves you at 1 health instead: guardian armour on, 50% heal, 3 s immunity, short jump to safety. Costs 40,000 Authority; 10 min cooldown | "top priority" line [anime]; numbers [design] |
| P10 | **Blessing of the God of Wisdom** | 知恵の神の加護 | All skill costs -30%; +25% Evolution Points. Stays while she is silent | blessing [novel]; effect [design] |

---

## 6. Active modes

Wheel order. "Raw" damage goes through the mod's normal pipeline (section 9).

### A1. Unleash Potential (潜在能力解放)
- **Press:** 60 s (80 s mastered) of: damage x2, all ranges +50%, all cooldowns run at double speed, +50% speed, every other mode gains the "Unleashed" effect below.
- **Cost:** 20,000 Authority + 1,000/s. **Cooldown** 10 min.
- **Strain:** a visible countdown; the sword cracks with light. If Authority hits 0 the release snaps: Shishou cannot cast for 60 s. He never breaks.
- Canon: costs 1,000 stone value + 15/s; attack +800, mana +3,000 [novel].

### A2. Authority Transfer (能力使用権限 移譲)
- **Press, Copilot:** she casts defensive and support skills for you while you keep control. 100 Authority/s.
- **Hold 1 s, Control:** she fights in your body for up to 30 s (45 s mastered). She picks one action every 10 ticks from your unlocked skills, aims with Heavensight, and keeps you out of danger. 500 Authority/s.
- **Press again at any time to take control back.** Any movement key during Control also returns it after 0.5 s.
- She never attacks players unless they hit you in the last 10 s, and never your allies or tamed animals.
- **Unleashed:** one action every 5 ticks.
- She drives your **own body**, not a copy, and the state is never saved, so you can never be stuck in it. Full build spec: `TAKEOVER_AND_SKILL_REWORKS.md`, section 3.

### A3. Complex Doppelganger SP: Convergence (複数分体創造：SP)
- **Press:** five white-blue copies appear around the target and fire five spells at **one point** [anime].
- Damage: 5 x raw 22 (26 mastered), golden fire. Range 32, blast radius 5, at most 16 targets.
- **Cost:** 10,000 Authority + flat 4,000 MP. **Cooldown** 12 s.
- **Sneak + press:** copies stay 10 s and repeat your next three casts at 35%.
- **Unleashed:** the fifth spell is **Inferno Burst**: radius 9, burning ground look (no blocks changed).

### A4. Skill Taker SP (スキルテイカー：SP)
- **Press:** a purple-magenta beam takes **one skill you choose** from the target. Range 10. Once per target.
- Takes up to Unique permanently. Never an Ultimate itself; Unleashed, it borrows **one mode** of an Ultimate for 20 min.
- The target cannot use the taken skill for 60 s. Against **players it is always a copy**, so nobody loses a skill.
- **Cost:** 15,000 Authority. **Cooldown** 10 min, reset once by Unleash Potential (canon: upgrading it to SP reset its reuse [novel]).

### A5. Space-Time Magic (時空魔術)
Sneak + press changes the spell.

| Spell | Effect | Authority | Cooldown |
|---|---|---:|---:|
| **Dimension Jump** | gold cross-shaped rift; jump up to 64 blocks to a visible spot and take allies within 4 blocks (max 5) | 5,000 | 5 s |
| **Quick Zone** | 8 s; everything hostile within 12 blocks (max 24) moves, attacks and casts at 20% speed | 15,000 | 45 s |
| **Dimension Sword** | raw 40 (50 mastered) cut in a 24-block line, max 12 targets, ignores barriers | 6,000 | 6 s |
| **Dimension Shift** | untouchable for 1.5 s; attacks pass through | 4,000 | 8 s |
| **Slow Shield** | 10 s; projectiles within 5 blocks nearly stop, then drop (max 32) | 5,000 | 20 s |

Names [novel]; numbers [design]. The gold cross rift is [anime].

### A6. Heavensight: Core Pierce (天眼)
- **Hold 1 s, release:** the world turns into a grey sketch, weak points glow white, and spikes of light pierce one target (the Lich's end in the clip [anime]). Range 48.
- By the target's EP compared with yours:

| Target EP | Effect |
|---|---|
| under 60% | erased |
| 60 to 80% | loses 40% of health and MP |
| 80 to 100% | loses 15% |
| 100 to 140% | loses 5% |
| above 140% | fails; she says so |

- **Bosses are never erased:** at most 10% of max health per cast. **Players:** at most 40% of max health.
- **Cost:** 25,000 Authority. **Cooldown** 60 s.
- 60% and 80% are the thresholds already written into the mod's GOD class [mod].

### A7. Form Transformation (形態変形)
Sneak + press changes the form; press applies it.

| Form | Effect | Basis |
|---|---|---|
| **Guardian Armour** | 60 s; barrier of 4x max health (6x mastered), silver plate with cat ears and blue cracks; Shishou fights as a light blade in your hand | look [anime], barrier size matches Azathoth's [wiki] |
| **Katana** | +60% attack speed, every third hit is a Dimension Sword at 30% | form [anime ep 6], effect [design] |
| **Spear** | +3 reach, hits pierce 3 targets | form [novel], effect [design] |

Armour costs 20,000 Authority, 120 s cooldown. Katana and Spear are free stances.

### A8. Sanctuary Library (神域ライブラリー)
- **Press:** opens the System menu on the Library page (section 8).
- **Analyse:** record a target (hold on it for 3 s, 20 blocks) and see every skill it has.
- **Create:** spend Evolution Points to build **one skill** from your records. Three creation slots; a fourth replaces the oldest, after a warning. Records of Ultimates need 100% mastery.
- **Consolidate:** scrap or merge your own skills (section 7).
- Named "Library" because the mod already has an "Akashic Sanctuary" skill [mod].

### A9. A Smiling Farewell (別れの時は笑顔でした), the finisher
- **Hold 3 s**, only under 25% health or while P9 is on cooldown. Needs 50,000 Authority and takes **all** of it.
- For 15 s: you cannot die; Unleash Potential is on for free; she casts Convergence, Dimension Sword and Core Pierce herself, once each, with no EP limit on the first 80% tier (bosses: still 10% per hit).
- It ends with a Dimension Jump for you and allies within 16 blocks (max 8), everyone healed to full.
- **Then she is gone:** back to stage 3 for **3 in-game days**. Each dawn she has a 2% chance to return early. Only P1, P2 and P10 work.
- No permanent loss: the skill, mastery and points all stay.

This is what separates her from the other gods: her strongest button costs you *her*.

---

## 7. Evolution Points and Consolidation

**Earning:** sword rank-up +55 (canon value [novel]); boss kill +5; scrapping skills.

**Scrapping** (in the clip she scraps spare skills for 10 points [anime]):

| Skill scrapped | Points |
|---|---:|
| Common | 1 |
| Extra | 5 |
| Unique | 25 |
| Ultimate | cannot be scrapped |

**Spending** (canon costs [novel]):

| Upgrade | Points |
|---|---:|
| Shape Change → Form Transformation | 5 |
| Split Thought → Parallel Thought | 5 |
| Appraisal to max → Heavensight | 6 |
| Fire Magic Lv 1 → 5 (Inferno Burst) | 8 |
| Doppelganger to max → High-Speed Thought | 18 |
| Doppelganger → SP | 10 |
| Skill Taker → SP | 10 |
| Create a skill in the Library | 20 Extra / 80 Unique / 400 Ultimate [design] |

Total for the seven canon upgrades: 62. SP upgrades can fail once and the retry always works, as in the novel.

**Safety:** scrapping cannot be undone, so it needs a confirm screen listing every skill by name. Skills in a slot, locked skills and skills needed by a race are never offered. She can *suggest* scraps, never do them alone.

---

## 8. Screens

One key opens the System menu. The server owns all data; the client only sends requests, limited to one per 4 ticks.

| # | Screen | Contents |
|---|---|---|
| 1 | **Status** | canon status card: name, wielder, race, attack, mana, durability, conduction, rank, stone value, points; the Authority bar; her portrait |
| 2 | **Skills** | all skills by rarity, lock toggle, in-slot markers |
| 3 | **Evolution** | upgrade tree with costs, SP retry |
| 4 | **Consolidation** | cards fly together and merge; confirm list |
| 5 | **Library** | recorded targets, their skills, three creation slots |
| 6 | **Orders** | what she may do in Copilot and Control: allowed skills, health limit, target rules |
| 7 | **Record** | every 《 》 notice; replay the cutscene |

**HUD:** 《 》 box at the top centre (one line, 3 s, queue of 5); white-gold Authority bar; countdown ring during Unleash Potential; "Recoverability" line while silent. All movable with the mod's GUI-move screen.

**Look:** the mod's Akashic theme, with white-gold instead of cyan for anything that is *her*: white feather corners, thin halo circles, three blue wolf heads above the sword emblem [anime].

### Forge GUI
"Forge UI" is most likely your connected **Forge GUI** tool; I had missed that before. Checked today:
- a GUI panel image costs **10 credits**, 1536 x 1024; you have **3,090**;
- it makes **pictures, not working menus**, and lists Roblox as its platform. The build session has to cut the pictures into a texture atlas and code the screens;
- it also makes icons and sound effects (10 each).

**Made (180 credits):** 18 pictures in `ui/`: `screen_1_status` to `screen_7_record`, `hud_sheet`, and ten `icon_*`. File numbers follow the pictures: 4 is Library, 5 Orders, 6 Consolidation. Library and Record came with a painted-in checkerboard; I removed it. At 16 px, Skill Taker SP, Unleash Potential and Authority Transfer are hard to read (`ui/preview_icons_small.png`); use 32 px or simplify them. **For the mod, use `ui/minecraft_size/`:** screens and HUD sheet 768 x 512, icons 32 x 32, all with transparency kept. Draw a screen at 384 x 256 GUI pixels, or smaller if the window is. The full-size originals are for editing only and stay in the folder `claude-knowledge/reincarnated_as_a_sword/ui/` (zips 2 and 3); do not put them in the jar. Base prompt used:

> "Game UI panel, dark midnight blue glass over a faint star field, thin glowing white-gold frame with small white feather ornaments in the corners, fine halo circles behind the header, cyan accents, empty slots and empty text areas, no text, no characters, flat front view, crisp edges, high contrast, fantasy system window."

Add per screen: *status card with one tall portrait slot and six stat rows*; *skill grid 9 x 5*; *branching upgrade tree*; *two card columns flowing into one centre card*; *bookshelf of light with three large empty slots*; *list with toggle switches*; *scrolling log*.

---

## 9. Damage check

Mod formula [mod]: `raw x EP scale (GOD max x12) x mastery (0.85 to 1.15) x mana stage x ...`. Calculated, **not measured**.

| Attack | New god (40M EP, mastery 0, stage x1.26) | Mastered (Saint stage x1.35) | Mastered + Unleash |
|---|---:|---:|---:|
| Convergence, all 5 hits | 1,414 | 2,422 | 4,844 |
| Dimension Sword | 514 | 932 | 1,863 |

For scale [wiki]: Azathoth's hold 600, Yog-Sotohort's cutter 650. The two mods compute damage differently, so this only shows the same order of size, not balance.

**Caps that must hold**
- Player targets: 40% of max health per hit is the mod's rule. Convergence is five hits, so cap the **whole volley** at 40%, or it kills outright.
- Multipliers do not stack past x2 from this skill: copies repeating casts do not repeat each other.
- Erase effects always check for bosses first.

---

## 10. Mastery unlocks (50,000)

| Mastery | Unlock |
|---|---|
| 0% | A1 to A7, P1 to P10 |
| 25% (12,500) | Library creation of Extra and Unique skills; Copilot cost halved |
| 50% (25,000) | Convergence sneak mode; second Dimension Jump charge |
| 75% (37,500) | A Smiling Farewell; Control may use stolen skills |
| 100% (50,000) | all "mastered" values; Ultimate creation; ending line and golden wings on the sword |

Points: 1 per cast that does something, +1 per extra target hit (max 5), 100 per boss.

---

## 11. Weaknesses and counters

- **Empty Authority** switches off dodge, seal immunity and Root Access.
- **Stronger enemies:** above 140% of your EP, dodge and Core Pierce fail.
- **After Farewell** you spend 3 in-game days without her.
- **Unleash crash:** running it to 0 silences Shishou for 60 s.
- **No sword, no god:** modes need Shishou held or thrown within 32 blocks.
- **Valuza's answer** (S2 ep 11): a mana-draining weapon should drain Authority too, 500 per hit.

---

## 12. Her voice

> The full speech AI (mixing, memory, talking back, ElevenLabs cost) is in `SHINSO_SPEECH_AI.md`; its line bank replaces this short table.

Calm, precise, warmer as mastery grows. Original lines [design]; use the mod's ElevenLabs pipeline with a new voice, **never the anime actor's**.

| Moment | Line |
|---|---|
| Claim | "Wielder registered. I will be watching." |
| New skill | "Skill acquired. Shall I file it?" |
| Low health | "Vitals critical. I dislike this number." |
| Enemy charging | "Incoming. Left. Now." |
| Unleash | "Limits removed. The countdown has begun." |
| Copilot on | "Support enabled. You lead." |
| Control | "Requesting authority. ... Received. Please rest." |
| Convergence | "Five solutions. One coordinate." |
| Core Pierce | "Core located." |
| Core Pierce fails | "Target exceeds my authority. Forgive me." |
| Dodge | "Predicted." |
| Top Priority | "Not today, Master." |
| SP upgrade fails | "Failed. ... Again." |
| Scrap suggestion | "You have not used this in forty days. I checked." |
| Farewell | "I was only a voice. Thank you for answering it." |
| Silence, daily press | "《 ... 》" |
| Return | "Recoverability: 100%. Good morning, Master." |
| Mastered | "I no longer need a name. You gave me one." |

---

## 13. Cost and multiplayer

| Part | Limit |
|---|---|
| Authority | calculated on use, no tick work |
| P5 sight | one box query per 20 ticks while active, max 32 targets |
| P8, P4 | constant work per hit |
| Control | one decision per 10 ticks (5 Unleashed), one query each, max 16 candidates |
| Quick Zone | one query on cast; effect expires by itself; nobody's client is slowed |
| Convergence | 5 short-lived visuals, one query, 16 targets |
| Slow Shield | one query per 2 ticks for 10 s, max 32 projectiles |
| Analysis records | at most 64 per player |
| Cutscenes | wielder's client only; the server never pauses; the wielder is immune for the cutscene, max 25 s, skippable |

- One holder per world, so every figure above is also the world total.
- Everything is decided on the server and keyed by player UUID; clear on logout, death, dimension change.
- If Shishou changes owner, the old owner keeps the record but the skill is locked until they hold him again.

---

## 14. Build order

1. Authority + Shinso System (Unique) + Status and Skills screens + notices
2. Unleash Potential, Space-Time Magic, Convergence
3. Stage 2 cutscene, stage 3 silence, recoverability tasks
4. God skill registration, passives, Core Pierce, Form Transformation
5. Evolution, Consolidation, Library, Skill Taker SP
6. Authority Transfer (hardest; needs the most testing)
7. A Smiling Farewell, voice, polish

**Check first:** the reference clone is **5.49.1**, but a **6.16.1** jar is in Downloads. Compare against the current source before building; some of this may already exist or have moved.

## 15. Tensura Ascension: clash and comparison

Read from `ascension-3.1.0.jar` (its own metadata still says 1.0.0), language file only.

- **Name clash:** Ascension has a skill called **"The System"** (a Solo Leveling style kit: levels, daily quests, penalty zone) with a screen called "The Menu". Keep the names **Shinso System** and **The System Lady**, never plain "The System", and do not add quests or a level bar to her menu.
- **Rules worth matching:** its Ultimates need 5M Max EP, True Demon Lord or True Hero status and a tribute; `checkult` tells the player what is missing. The Recoverability page does that job here.
- **Nearest rival:** *Truth Seeker* (appraisal, dodge, brief invulnerability, copies even Uniques). She goes beyond it with Authority Transfer, skill creation and the farewell.
- *Domain of Death* takes 10% of max health per second through any resistance or nullification. Root Access and Core Pierce are in line with that.

## 16. Open points

- Whether the mod's current GOD skills (The Almighty, The Visionary, All Fiction) still feel equal next to this. Not compared in play.
- Whether Tensura's skills run correctly when the server presses them for a **player** in Control mode. The mod already casts Tensura skills through the sword's body [mod], but that is itself unverified in game.
- "Shinso System" is your own name, not canon.
- Not fetched: the wiki's "Auto Battle Mode Compatability" page, and Chant Annulment / Thought Acceleration.

## 17. Sources

Jars supplied by the owner: `trnightmare-1.0.6.6-neoforge-1.21.1.jar`, `ascension-3.1.0.jar` (read only, nothing copied into the mod).

Wiki pages read: [God Ultimates](https://tensuranightmares.wiki.gg/wiki/Category:God_Ultimates), [Akashic Records](https://tensuranightmares.wiki.gg/wiki/Akashic_Records), [Azathoth](https://tensuranightmares.wiki.gg/wiki/Azathoth), [Nodens](https://tensuranightmares.wiki.gg/wiki/Nodens), [Tenebrosum](https://tensuranightmares.wiki.gg/wiki/Tenebrosum), [Yog-Sotohort](https://tensuranightmares.wiki.gg/wiki/Yog-Sotohort), [Zehirete](https://tensuranightmares.wiki.gg/wiki/Zehirete), [Raphael](https://tensuranightmares.wiki.gg/wiki/Raphael), [Astral Light](https://tensuranightmares.wiki.gg/wiki/Astral_Light), [Egos](https://tensuranightmares.wiki.gg/wiki/Egos), [Wise Manas](https://tensuranightmares.wiki.gg/wiki/Wise_Manas), [Auto Battle Mode](https://tensuranightmares.wiki.gg/wiki/Auto_Battle_Mode), [Gamerules](https://tensuranightmares.wiki.gg/wiki/Gamerules), [Great Sage](https://tensura.wiki.gg/wiki/Great_Sage), [Anti-Skill](https://tensura.wiki.gg/wiki/Anti-Skill).
Mod docs: `ULTIMATE_SKILL_SCALING_GUIDE.md`, `docs/ultimate_ranking_nightmares.md`, `docs/items/shishou.md`, `docs/items/shishou_rework.md`.
Canon: `SHISHOU_RESEARCH.md` (C.3b for the clip, A.2 for the novel).
