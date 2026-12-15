# Unlimited Gacha as a Tensura skill: full game design

Companion file to `01_dossier.md` (section 5). Target: Minecraft 1.21.1 NeoForge, your anime-crossover add-on under the Tensura mods, multiplayer server.

## Tag legend

Every point carries one tag. **CANON** means it comes from the light novel, web novel or anime. **MOD FACT** means it is documented behaviour of Tensura: Reincarnated or one of its add-ons (FoxAblaze Ultimate, TR Nightmares); it is neither canon nor a suggestion. **SUGGESTION** means it is this design's proposal, with no source behind it. All numbers tagged SUGGESTION are starting values to tune, and all of them should live in a server config.

## 1. What the Tensura mods already do (the ground the design stands on)

**Unique skills and mastery (MOD FACT).** Tensura: Reincarnated has Common, Extra, Intrinsic, Resistance and Unique skills, with a separate "Unique (Sin)" mastery bracket. Unique skills cost 50,000 to 100,000 Max Magicule to acquire and master at 1,000 points; Sin skills cost 100,000 and master at 1,500. Mastery comes from use, and hits and kills count double. Skills sit in 3 slots (Z, X, C) across 9 presets, and Left Alt switches modes on multi-mode skills. Each mode needs its own 100 learn points; a learn press gives 1 to 5 points, costs 5x the skill's normal cost and has a 10-second cooldown ([Skills System](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/skills-system/); [Unique Skills](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/unique-skills/)).

**How players get a Unique (MOD FACT).** One free Unique is rolled at reincarnation from a pool of 54, with no published odds. The "Truly Unique" game rule stops two players in one world holding the same Unique ([Reincarnation & Race Selection](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/reincarnation-race-selection/)).

**Awakening (MOD FACT).** A Majin becomes a Demon Lord Seed at 200,000 EP; 10,000 souls lets it awaken as a True Demon Lord during a 3-minute Harvest Festival, which triples Max Aura and Max Magicule and evolves the race. True Hero comes from a Hero Egg and also triples both pools. The base mod's awakening grants no ultimate skill ([Demon Lord & Hero Paths](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/demon-lord-hero-paths/)). Under the Hardcore Race rule, subordinates' kills count toward souls; summons give 0 EP when killed ([EP & Souls](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/existence-points-ep/)).

**Ultimates come from add-ons (MOD FACT).** No source shows a playable Ultimate in the base mod. FoxAblaze Ultimate (1.21.1 NeoForge) fuses ultimates such as Raphael, Beelzebub, Uriel, Satanael, Ciel, Fortuna and Shub-Niggurath from mastered Uniques plus fixed gates (True Demon Lord or True Hero status, 25,000 Soul Points, 400,000 to 1,000,000 Magicules, 2,000,000 max EP), often one holder per server ([FoxAblaze Ultimate](https://www.curseforge.com/projects/1540951)). TR Nightmares (`trnightmare`, by NightmareModdingNetwork, wiki at tensuranightmares.wiki.gg) grades skills **Unique → Lord Class Ultimate → King Class Ultimate → God Class Ultimate**, with True Dragon skills as a side branch. Its 1.21.1 wiki lists six God Class skills: Akashic Records, Azathoth, Nodens, Tenebrosum, Yog-Sotohort and Zehirete ([TR Nightmares skill list](https://tensuranightmares.wiki.gg/wiki/Abilities/1.21.1/Skills); [CurseForge](https://www.curseforge.com/minecraft/mc-mods/tensura-reincarnated-nightmares)).

**No random proc exists anywhere (MOD FACT).** No source shows any skill evolving into an Ultimate by chance, in the base mod, FoxAblaze or TR Nightmares. Every route is a fixed grind of mastery, EP, kills, subordinates and quests. The only randomness found is the reincarnation roll, Great Sage's 25%/50% Analysis and the 30% skill steal of Predation and Beelzebuth. **A proc chance is therefore a new mechanic you would be inventing**, and section 4 treats it that way.

## 2. Identity and names

| Tier | Name (keeps the inspiration) | Original-name option | Grade | Tag |
|---|---|---|---|---|
| 1 | Unlimited Gacha | Boundless Draw (無尽の籤, Mujin no Kuji) | Unique | SUGGESTION |
| 2 | Moirai, Lord of Endless Draws | same | Lord Class Ultimate | SUGGESTION |
| 3 | Norn, Weaver of Destiny | same | King Class Ultimate | SUGGESTION |
| 4 | Ananke, God of Inevitable Fortune | same | God Class Ultimate | SUGGESTION |

The canon Gift is called 無限ガチャ (Mugen Gacha) and nothing more (CANON, [official site](https://mugengacha.com)). The Ultimate names borrow Greek and Norse fate figures, following TR Nightmares' habit of borrowing mythic names (MOD FACT). Check them against TR Nightmares' full list of about 60 Lord Class skills before shipping; only part of that list was read, and FoxAblaze already uses "Fortuna", so that name is avoided.

## 3. Tier ladder and evolution route

| Value | Unique: Unlimited Gacha | Lord: Moirai | King: Norn | God: Ananke | Tag |
|---|---|---|---|---|---|
| Acquire cost (taken from Max Magicule) | 100,000 | 1,750,000 | 5,000,000 | 12,450,000 | SUGGESTION |
| EP gate | none | 2,000,000 | 15,000,000 plus True Demon Lord or True Hero | 60,000,000 | SUGGESTION |
| Other gates | not in the random reincarnation pool (see 15.3) | Unique mastered; 60 distinct cards in Collection; at least 1 UR pulled | Lord mastered; 150 distinct cards; at least 1 SUR pulled; 30 mastered skills | King mastered; 300 distinct cards incl. 3 SUR; 100 mastered skills | SUGGESTION |
| Mastery to master | 1,500 (Sin bracket) | 5,000 | 5,000 | 15,000 | SUGGESTION |
| Rate multiplier on UR, SUR, EX | x1 | x1.5 | x2 | x3 | SUGGESTION |
| Daily roll cap | 100 | 150 | 200 | 300 | SUGGESTION |
| Cooldown, single / 10-roll | 10 s / 60 s | 8 s / 45 s | 6 s / 30 s | 5 s / 20 s | SUGGESTION |
| Active summons: UR+ / lower / total | 1 / 3 / 4 | 2 / 4 / 6 | 3 / 6 / 9 | 4 / 8 / 12 | SUGGESTION |
| Summon EP clamp (share of owner's EP) | 50% | 75% | 100% | 150% | SUGGESTION |
| Card Seal (capture) on non-boss mobs | none | under 15% of your EP | under 70% of your EP | under 180% of your EP | SUGGESTION |
| Card Seal on players | never | never | never | never | SUGGESTION |
| Barrier | none | none | Fate Shell, 5x max HP, 60 s cooldown | Fate Barrier, 12x max HP (18x mastered), 60 s cooldown | SUGGESTION |
| Card Vault storage | Collection only | 22 pages | 44 pages | 66 pages, up to 2,997 per slot | SUGGESTION |
| Shadow Draw (auto-roll) | none | none | 1 roll per 10 min at density 4+ | 1 roll per 5 min at density 4+ | SUGGESTION |
| Holders per server | Truly Unique rule applies (MOD FACT) | no limit | config | 1 by default | SUGGESTION |

Evolution is automatic once every gate in a column is met, in the style of FoxAblaze's auto-fusion (MOD FACT pattern, SUGGESTION applied here). The acquire cost is taken from Max Magicule at that moment, exactly like the base mod's acquire costs (MOD FACT pattern). If the player is short, the evolution waits and the Gift Level tab shows what is missing.

The Lord and King numbers sit on TR Nightmares anchors on purpose: 1,750,000 is Beelzebuth's obtain cost, Card Seal at 15% matches Beelzebuth's Soul Steal threshold, and Card Seal at 70% plus a 5x HP barrier match Cthulhu ([Beelzebuth](https://tensuranightmares.wiki.gg/wiki/Beelzebuth); [Cthulhu](https://tensuranightmares.wiki.gg/wiki/Cthulhu)). Only the God tier is tuned to "3x".

## 4. The proc chance: Fate Spark (a new mechanic)

**Rule (SUGGESTION).** On any roll made at mana density 5 or 6, an eligible player has a **0.02% chance** (1 in 5,000) that the result is replaced by an **Awakening Card**, shown in the EX palette. Eligible means: Unique tier, Unique mastered (1,500), and **at least 1,000,000 EP** (half the Lord gate). Using the card evolves the skill straight to Lord, waiving the Collection and UR gates. The 1,750,000 Max Magicule cost is still charged; if the player can't pay, the card waits in the Vault.

**Limits (SUGGESTION).** One Fate Spark per player, ever, tracked server-side. It never skips more than one tier. The card is soulbound: it cannot be dropped, traded, stored in chests or stolen by Predator or Gluttony. It has no pity. Expected wait at the full daily cap of 100 rolls is about 50 days of rolling at high density, so it is a lucky shortcut, not the main road.

**Optional second spark (SUGGESTION, config default off).** King → God at 0.002% per roll at density 6, eligible from 45,000,000 EP (75% of the God gate).

**Why it is gated (SUGGESTION).** Without the EP floor, a brand-new player on a public server could jump a tier on day one. The floor makes the spark feel like fate rewarding someone already close, which also fits canon: Light's luck changed only once he was in the right place (CANON, [web novel ch. 0](https://ncode.syosetu.com/n9584gd/1/)).

## 5. Modes

Tensura cycles modes with Left Alt, and each mode needs 100 learn points (MOD FACT). Fewer modes means less learn-point grind, so the three menu modes can be merged into one tabbed screen if you prefer (SUGGESTION).

| Mode | Unlocks at | What it does | Tag |
|---|---|---|---|
| Roll | Unique | Tap: one roll. Sneak + tap: 10-roll. Charges MP before rolling, then opens the reveal screen | SUGGESTION |
| Summon | Unique | Summons the card selected in Collection in front of you after a 1 to 3 second circle animation; pressing again recalls it (Iron's Spells recast pattern, [Iron's docs](https://iron.wiki/developers/)) | SUGGESTION |
| Collection | Unique | Opens the System Lady screen on the Collection tab: every card ever won, stars, Recovering timers, Follow/Guard/Assist/Stay orders | SUGGESTION |
| Rank-up | Unique | Opens the Rank-up tab: merge duplicates into stars, spend Fate Shards on a chosen card | SUGGESTION |
| Gift Level | Unique | Opens the status tab: Gift Level, density at your feet, pity counters, rolls left today, evolution checklist | SUGGESTION |
| Card Seal | Lord | Seals a weakened non-boss mob into a card (threshold by tier, table above); 500 MP, 20 s cooldown | SUGGESTION |
| Fate Shell / Fate Barrier | King / God | Barrier from the table above | SUGGESTION |
| Fated Draw | God | One guaranteed SUR roll; 3,000,000 MP; 30-minute cooldown; counts toward the daily cap | SUGGESTION |
| Fated Strike | God | Uses the Fate bar; see section 11 | SUGGESTION |

**Gift Level (SUGGESTION).** A display number from 1 to 9,999 that tracks progress: Unique fills 1 to 999 by mastery, Lord 1,000 to 3,333, King 3,334 to 6,666, God 6,667 to 9,999, reaching 9,999 at full God mastery. In canon the Gift itself has no level; "Level 9999" in the Japanese title describes the companions (CANON, [gamebiz](https://gamebiz.jp/news/404331)). Gift Level is a deliberate nod to the English title, not a canon rule.

## 6. Roll economy (multiplayer)

**Canon has no cost.** A pull is free and unlimited; you open the gacha button and press it, and only the place decides the odds (CANON, [web novel ch. 0](https://ncode.syosetu.com/n9584gd/1/)). Light later rolls nonstop through a UR shadow card (CANON via fan sources, [ピクシブ百科事典](https://dic.pixiv.net/a/%E3%83%A9%E3%82%A4%E3%83%88%28%E7%84%A1%E9%99%90%E3%82%AC%E3%83%81%E3%83%A3%29)).

**A server needs a cost anyway (SUGGESTION).** One roll costs 2% of Max MP (1% once the current tier is mastered); a 10-roll costs 9 single rolls. Rolls also obey the per-tier cooldowns and daily caps above. The daily count resets at the server's midnight. MP is the native Tensura currency, so no new item is needed. An optional craftable ticket from magic crystals can stand in for MP on servers that want an item sink.

**Server authority (SUGGESTION).** The client only sends "roll, mode N". The server checks cooldown, daily cap and MP, charges MP first, rolls with a server-side RNG, writes the result, then sends one packet listing the results for the reveal screen. The client never decides or reports outcomes. Spam packets are dropped server-side. Each roll writes one server log line (player UUID, tier, density, result, pity), with an optional admin history command. Results go to inventory, or to the Vault if inventory is full, so nothing drops on the ground ([NeoForge data attachments](https://docs.neoforged.net/docs/1.21.1/datastorage/attachments) note there is no automatic client sync, so a custom packet is needed).

## 7. Mana density mapped to Minecraft

**Canon (CANON).** The Gift draws on ambient mana. On the thin-mana surface it gives junk; on the Abyss's lowest floor it gives top rarities ([English Wikipedia](https://en.wikipedia.org/wiki/Backstabbed_in_a_Backwater_Dungeon); [web novel ch. 0](https://ncode.syosetu.com/n9584gd/1/)).

**Mapping (SUGGESTION).** Results above the local cap turn into E (Error), which recreates canon's "junk on the surface" without inventing a separate table.

| Density | Where | Highest rarity possible | Tag |
|---|---|---|---|
| 1 | Overworld at or above Y 50 | R | SUGGESTION |
| 2 | Overworld caves, Y 0 to 49 | SR | SUGGESTION |
| 3 | Deepslate layer, below Y 0 | SSR | SUGGESTION |
| 4 | Deep Dark biome or ancient city; the Nether | SSSR | SUGGESTION |
| 5 | The End | UR | SUGGESTION |
| 6 | Configured "Abyss" places: dimensions or structures you list (Tensura dungeons, your add-on's dungeons), the End main island after the dragon dies, or inside a player-built Mana Wellspring | EX | SUGGESTION |

The **Mana Wellspring** is an optional multiblock that costs magic crystals, raises density by one step within 16 blocks, and is limited to one per player (SUGGESTION). It gives builders a home base for rolling, the way Light's dungeon-core room is his (CANON parallel). Dimension and biome lists should be config, so you can add Tensura or crossover dimensions without code changes.

## 8. Rarity ladder, rates and pity

**Ladder (CANON).** E < N < R < SR < SSR < SSSR < UR < SUR < EX ([web novel ch. 0](https://ncode.syosetu.com/n9584gd/1/)). No source gives drop rates, pity or duplicate rules (CANON gap).

**Base rates at density 6, Unique tier (SUGGESTION):** E 20%, N 30%, R 25%, SR 14%, SSR 7%, SSSR 2.69%, UR 1.0%, SUR 0.3%, EX 0.01% (sums to 100%). The tier multiplier raises UR, SUR and EX and takes the difference out of E; at God (x3) that is UR 3%, SUR 0.9%, EX 0.03%, E 17.38%. The SUR base rate is half of Genshin's 0.6% top-tier rate because density 6 is a late-game place, and the hard pity of 200 is longer than Genshin's 90 for the same reason. The nine-tier ladder is longer than the roughly six tiers Game Developer calls useful, a known risk accepted to keep canon's ladder (outside references: [Genshin Wish](https://genshin-impact.fandom.com/wiki/Wish); [Game Developer](https://gamedeveloper.com/business/a-study-on-gacha-progression)).

**Pity (SUGGESTION).** A 10-roll at density 2+ guarantees SR or better. UR hard pity at 60 rolls counted only at density 5+. SUR soft pity from roll 150 (+2 percentage points per roll) and hard pity at 200, counted only at density 6. EX has no pity. Counters are per player, stored server-side, kept through death.

**Rarity to reward and summon strength (SUGGESTION, with canon level bands where they exist).**

| Rarity | Items it can give | Summon it can give | Card level band | Summon EP (level x 1,000, then clamped) | Tag |
|---|---|---|---|---|---|
| E | junk: rotten food, a stick, a one-durability tool (canon gave moldy bread, one sock, a broken spoon) | none | n/a | n/a | junk examples CANON; rest SUGGESTION |
| N | food, basic blocks | weak helper | 20-25 (canon: Mohicans) | 20,000-25,000 | band CANON (fan); rest SUGGESTION |
| R | potions, iron gear | scout helper | 30-60 | 30,000-60,000 | SUGGESTION |
| SR | enchanted gear, low-quality magic crystals | fighter helper | 60-100 | 60,000-100,000 | SUGGESTION |
| SSR | one-use spell cards (teleport, water-breathing), support summons | support summon | 100-500 (canon: Fairy Maids 500) | 100,000-500,000 | band CANON (fan) |
| SSSR | rare crystals, golem and war-doll summons | heavy summon | 1,000-4,000 (canon: golem 4000) | 1,000,000-4,000,000 | band CANON (fan) |
| UR | mythic-grade gear, utility cards (an auto-roll shadow card) | elite companion | 5,000-9,000 (canon: Gold, Nemumu 5000; Fenrir 9000) | 5,000,000-9,000,000 | band CANON |
| SUR | a fortress or base card (optional, size-capped) | champion companion | 9,999 (canon: the four SURs) | about 10,000,000 | band CANON |
| EX | a genesis-grade sealed weapon card, or the Awakening Card | none | n/a | n/a | EX tier CANON; contents SUGGESTION |

Card levels are fixed for life: summons appear at the level on their card and never grow (CANON, [Aniwota Wiki](https://w.atwiki.jp/aniwotawiki/pages/59701.html)). Summons must be original creatures, not the show's characters (SUGGESTION, IP safety).

## 9. Duplicates and rank-up

Canon says nothing about duplicates (CANON gap). Proposal (SUGGESTION): a duplicate UR or SUR adds one star to that companion, up to 5 stars, each star giving +10% max HP and damage; the EP clamp still applies. Further duplicates, and all lower duplicates, become Fate Shards: N 1, R 2, SR 5, SSR 10, SSSR 25, UR 100, SUR 400 (E gives none). EX never duplicates. 1,000 shards buy a chosen UR card and 3,000 a chosen SUR, the "spark" pattern from Genshin's Epitomized Path. Shards are soulbound. Stars break the canon rule that summons never grow; if you want canon purity, make stars give only quality-of-life bonuses (faster recovery, shorter summon animation) instead of stats.

## 10. Summon behaviour, caps and persistence

| Topic | Rule | Tag |
|---|---|---|
| Caps | Per-tier caps from section 3, plus a server-wide cap on active gacha entities (default 60). Summoning past a cap recalls your oldest summon | SUGGESTION |
| Loyalty | Summons are fully loyal to their owner | CANON ([web novel ch. 0](https://ncode.syosetu.com/n9584gd/1/)) |
| Orders | Follow, Guard (hold a spot), Assist (attack your target), Stay, set in the Collection tab, never by chat | SUGGESTION |
| Friendly fire | No damage between owner and summon, or between summons of the same owner; respect teams and allies | SUGGESTION |
| PvP | Summons attack a player only if server PvP is on and that player hit the owner or a summon in the last 10 seconds; their damage to players uses the PvP clamp in section 11 | SUGGESTION |
| Death | The card goes to Recovering (UR 10 min, SUR 30 min) instead of being lost; canon says nothing about revival | SUGGESTION |
| Logout / login | Summons are stored into the Collection and removed on logout, and re-summoned beside the owner on login (Iron's Spells pattern: summons log out and in with their summoner, [Iron's docs](https://iron.wiki/developers/)) | SUGGESTION |
| Dimensions and chunks | Recall on dimension change and re-summon on arrival. Never force-load chunks; a summon left more than 64 blocks behind is recalled | SUGGESTION |
| Kill rewards | Kills by summons give the owner 50% of the normal EP and souls (config). Gacha summons are flagged as summons so the base mod's "summons give 0 EP" rule applies when they die (MOD FACT rule, [EP & Souls](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/existence-points-ep/)) | SUGGESTION |
| Anti-steal | Gacha summons and cards cannot be predated, devoured or skill-stolen by Predator, Gluttony, Beelzebuth or similar | SUGGESTION |
| AI cost | Target scans every 10 to 20 ticks, no pathfinding every tick, modest tracking range | SUGGESTION |

## 11. God tier kit: what "3x" means

TR Nightmares' strongest combat god, Azathoth, instantly kills anything under 60% of your EP or holding any Ultimate, deals 450 Spiritual + 150 Void with Soul Gluttony, has a 4x HP barrier (6x mastered), a Nihility bar of 0 to 100,000 regenerating 500 per second, and 66 pages of storage at 999 per stack. It costs 4.15M MP and needs more than 40M EP ([Azathoth](https://tensuranightmares.wiki.gg/wiki/Azathoth), MOD FACT). Nodens zeroes the EP, MP and AP of anything under 40% of your EP ([Nodens](https://tensuranightmares.wiki.gg/wiki/Nodens), MOD FACT).

**Where Ananke is 3x (SUGGESTION):** acquire cost 12,450,000 (3x Azathoth); Card Seal on non-boss mobs under 180% of your EP (3x Azathoth's 60%); Fated Strike 1,350 Spiritual + 450 Void against mobs and bosses (3x Soul Gluttony), costs 15,000 Fate, 3 s cooldown; Fate bar 0 to 300,000 regenerating 1,500 per second (3x Nihility); Fate Barrier 12x max HP, 18x mastered (3x Azathoth's barrier) against non-player damage; Vault capacity 3x (66 pages at 2,997 per slot, so the save file holds the same number of slots as Azathoth's); roll rates for UR, SUR and EX x3; summon count 3x the Unique tier; daily rolls 3x.

**Where Ananke is deliberately not 3x (SUGGESTION):** the EP gate is 60M (1.5x Azathoth, the same as Akashic Records, the highest god gate on the wiki); bosses are never captured or executed, only damaged; and **against players Ananke has Azathoth parity, never more.** By default no execute or capture works on players at all. If a server turns PvP execute on, it uses Azathoth's 60% threshold only, without the "any Ultimate holder" clause. Fated Strike against a player is clamped to 450 Spiritual + 150 Void and never more than 35% of the target's max HP per hit. The barrier counts as 4x HP against player damage.

**Why not literal 3x everywhere.** These mods balance on EP ratios. A literal 3x Azathoth execute would kill any player with less than 1.8 times your EP, so a God holder would one-shot almost every other player on the server, including other God-tier players. Tripling budget, scope and ceiling in PvE while holding PvP at parity keeps the skill the strongest on the server without deleting PvP.

## 12. Side-by-side numbers

Sources for the TR Nightmares rows: [Azathoth](https://tensuranightmares.wiki.gg/wiki/Azathoth), [Nodens](https://tensuranightmares.wiki.gg/wiki/Nodens), [Akashic Records](https://tensuranightmares.wiki.gg/wiki/Akashic_Records), [Tenebrosum](https://tensuranightmares.wiki.gg/wiki/Tenebrosum), [Zehirete](https://tensuranightmares.wiki.gg/wiki/Zehirete), [Beelzebuth](https://tensuranightmares.wiki.gg/wiki/Beelzebuth), [Cthulhu](https://tensuranightmares.wiki.gg/wiki/Cthulhu). All wiki pages are marked work in progress, give no mod version and list no cooldowns for god skills.

| Skill | Grade | Obtain cost | EP gate | Kill or execute threshold | Signature numbers | Cooldown | Mastery to master | Tag |
|---|---|---|---|---|---|---|---|---|
| Beelzebuth | Lord | 1.75M MP | (1.75M magicules) | under 5% of your EP; Soul Steal under 15% HP or 15% EP | Predation 150 dmg, 30% steal of 1-3 skills | not listed | 5,000 | MOD FACT |
| Cthulhu | King | 3M MP | 15,000 kills, Insanity 4 | under 70% of your EP (Heat Death) | 15 s time stop; 5x HP barrier | not listed | not stated | MOD FACT |
| Azathoth | God | 4.15M MP | over 40M EP | under 60% of your EP, or any Ultimate holder | 450 Spiritual + 150 Void; barrier 4x HP (6x); Nihility 100k cap, 500/s | not listed | not stated | MOD FACT |
| Nodens | God | 3.4M MP + 8 analysed Ultimates (alt route 12.3M) | over 40M EP (alt over 30M) | EP/MP/AP set to 0 under 40%; -40% under 60% | copies any ability used on it at 0 MP | not listed | not stated | MOD FACT |
| Akashic Records | God | 20M MP | 60M EP | none listed | MP up to 525% of cap; +5% max MP per 115 ticks | not listed | 50,000 | MOD FACT |
| Tenebrosum | God | 35M EP | 35M EP | none listed | +5% of Souls as Spiritual dmg; revive at 5,000 Souls | not listed | 5,000 | MOD FACT |
| Zehirete | God | 30M MP | 30M EP | none listed | +50 Light dmg (100 mastered); 1,500 Spiritrons | not listed | 5,000 | MOD FACT |
| Unlimited Gacha | Unique | 100k Max Magicule | none | none | rolls; 1 UR+ and 3 other summons | roll 10 s / 60 s | 1,500 | SUGGESTION |
| Moirai | Lord | 1.75M | 2M EP | capture mobs under 15% | 6 summons; x1.5 top rates | roll 8 s / 45 s; Seal 20 s | 5,000 | SUGGESTION |
| Norn | King | 5M | 15M EP + awakened | capture mobs under 70% | 9 summons; 5x HP shell; x2 rates | roll 6 s / 30 s; shell 60 s | 5,000 | SUGGESTION |
| Ananke | God | 12.45M | 60M EP | capture mobs under 180%; players: off, or 60% if enabled | 1,350 + 450 vs mobs (450 + 150, max 35% HP vs players); 12x/18x barrier; Fate 300k at 1,500/s; 12 summons; x3 rates | roll 5 s / 20 s; Strike 3 s; Fated Draw 30 min; barrier 60 s | 15,000 | SUGGESTION |

## 13. Server safety and config toggles (all SUGGESTION)

| Config key (name is a suggestion) | Default | Purpose |
|---|---|---|
| gacha.pvp.executeEnabled | false | Execute and capture never touch players unless turned on |
| gacha.pvp.executeThreshold | 0.60 | Azathoth parity if enabled |
| gacha.pvp.maxDamageFractionPerHit | 0.35 | Clamp on any gacha damage to a player |
| gacha.summon.activeCaps | 4 / 6 / 9 / 12 by tier | Per-player summon caps |
| gacha.summon.serverMaxActive | 60 | Server-wide entity budget |
| gacha.summon.ownerEpClamp | 0.5 / 0.75 / 1.0 / 1.5 | Summons never far outclass their owner |
| gacha.summon.killRewardFactor | 0.5 | Stops summon armies farming EP and souls |
| gacha.roll.dailyCap | 100 / 150 / 200 / 300 | Daily roll limit |
| gacha.roll.cooldownTicks | 200 / 160 / 120 / 100 (single) | Per-player cooldowns |
| gacha.roll.mpCostFraction | 0.02 (0.01 mastered) | Roll cost |
| gacha.rates and gacha.pity | tables in section 8 | Tunable without a rebuild |
| gacha.density.overrides | list of dimensions, biomes, structures | Add Tensura or crossover places |
| gacha.proc.enabled / gacha.proc.rate | true / 0.0002 | Fate Spark |
| gacha.proc.kingToGod | false | Optional second spark |
| gacha.holders.godMaxPerServer | 1 | One God holder by default (FoxAblaze-style precedent) |
| gacha.unique.inReincarnationPool | false | Keeps the skill out of the random starting roll |
| gacha.vault.maxPages | 22 / 44 / 66 | Caps save-file size |
| gacha.vfx.particleBudget | 60 per reveal | Network and FPS budget |
| gacha.log.rolls | true | Audit trail |

## 14. Feedback without chat or actionbar (all SUGGESTION)

Every result is shown in the GUI, with particles and sounds; nothing goes to chat or the actionbar. The reveal screen plays client-only sounds that only the roller hears. After the screen closes, one server particle burst of at most 60 particles marks SSR and above for nearby players. Summons appear with a one-time particle ring. No post-processing shaders, no per-frame packets, and only the focused card renders a 3D entity preview. Palette and sound ideas are in `04_vfx_references_and_image_prompts.md`.

## 15. Reusing what you already have

**15.1 Systems to reuse (SUGGESTION).** Register the skill through the same Tensura skill classes your add-on already uses; the public API is undocumented, but ManasCore, the library behind Tensura 1.21.1, is public on GitHub with a skill module ([ManasCore](https://github.com/ManasMods/ManasCore)), and Tensura: Starlight is an open-source 1.21.1 NeoForge add-on to compare against ([Tensura: Starlight](https://modrinth.com/project/4VtAZzuq)). Use Tensura's MP, EP, mastery, learn points, Left Alt modes and Z/X/C slots as they are (MOD FACT systems). Host the Collection, Rank-up and Gift Level tabs inside your add-on's Shishou "System Lady" UI (your existing UI, per your brief; not checked here). Store per-player gacha data in a NeoForge data attachment with a codec and copy-on-death ([NeoForge attachments](https://docs.neoforged.net/docs/1.21.1/datastorage/attachments)).

**15.2 Data outline (SUGGESTION, pseudo-structure only, no code).**

| Record | Fields |
|---|---|
| Per-player gacha record (saved, kept through death) | current tier; mastery; UR and SUR pity counters; rolls today and the day they count for; last roll time; Fate Shard balance; Collection (card id, stars, times owned); active summons (entity id, card id); Recovering cards (card id, ready time); Vault (card id, count); Fate Spark used; King-to-God spark used |
| Per-summon entity (saved on the entity) | owner id; card id; stars; current order |
| Server record | current God holder; active gacha entity count |

**15.3 Getting the Unique (SUGGESTION).** Keep it out of the random 54-skill reincarnation pool so nobody rolls it on day one. Options to decide: a rare quest or ritual, an admin grant, or a reincarnation-screen pick on servers that want it.

## 16. Stress test: the weakest point

**Weakest point: the summon army is both the skill's power and its exploit.** Everything strong in this design flows through summons, and summons sit on three fault lines at once.

First, a feedback loop. Under Tensura's Hardcore Race rule, subordinates' kills count toward souls (MOD FACT). Twelve high-EP summons on Assist can farm EP and souls far faster than a player, which speeds evolution, which raises the summon cap, which farms faster. Fix: the 50% kill-reward factor, the owner EP clamp, and making evolution gates depend on Collection and mastery, which summons can't farm for you.

Second, a known exploit path. Predator's first devour of a mob type gives 30% of its EP and Gluttony's 50% (MOD FACT, [Gluttony](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/gluttony/)). If a gacha summon with 10,000,000 EP counts as a normal mob, a player could summon it and devour it for millions of EP. Fix: flag gacha summons as summons, block predation and skill-steal on them, and test this before anything else.

Third, server load and storage on a public server with many new players. Twelve AI companions per God holder, plus lower tiers across dozens of players, is hundreds of ticking entities; and Vaults full of stacks bloat player save files. Fix: the server-wide entity budget, store-on-logout, no chunk loading, slot-limited Vault with high per-slot counts, and 10-to-20-tick AI scans.

The second-weakest point is the God-tier PvP math covered in section 11, and the third is luck inequality (Fate Spark), handled by the EP floor and the one-per-lifetime rule. **Build and test order that follows from this:** summons and their caps first, with a 20-player load test and a Predator/Gluttony exploit test; rolls and density second; evolution and Fate Spark last.

## Confidence

High for the MOD FACT rows that come from the minecraft-guides wiki and TR Nightmares wiki, with two caveats: the minecraft-guides wiki doesn't say which mod version its numbers describe, and every TR Nightmares god page is marked work in progress with no version and no cooldowns. High for the canon points on cost, density and the rarity ladder (the author's own text). Everything tagged SUGGESTION is untested design and needs playtesting; the numbers are anchored to documented skills but are not balanced by play. The Tensura skill registration API, the 1.21.1 base mod's handling of an "Ultimate" type, and your add-on's System Lady UI were not verified.
