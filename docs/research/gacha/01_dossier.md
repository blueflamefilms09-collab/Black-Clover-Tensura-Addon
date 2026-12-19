# Rebuilding Unlimited Gacha as a god-class Tensura skill

Two corrections first. Your series title is wrong: the anime's official English title is **"My Gift Lvl 9999 Unlimited Gacha: Backstabbed in a Backwater Dungeon, I'm Out for Revenge!"**, not "...I Got the Ultimate Gift". The Japanese title begins **信じていた** ("whom I believed in"), not 信頼していた. In canon the Gift 無限ガチャ (Mugen Gacha) is simpler than most gacha games. A pull costs nothing and has no use limit, and the only thing that sets the odds is **how dense the ambient mana is where you pull**. It gave Light junk for two years on the surface, then an SUR Lv 9999 companion the moment he pulled at the bottom of the Abyss. The rarity ladder runs **E < N < R < SR < SSR < SSSR < UR < SUR < EX**, stated by Mei in the author's own text. No source gives drop rates or pity. The author's own text does describe one big pull: Mei's SUR pull raises **a huge divine magic circle around Light, and its light fills the whole lowest floor of the Abyss**. No source gives rarity colours, so every colour in this dossier is original (see the update below section 4). On the Tensura side, the base mod documents no playable Ultimates. Ultimates come from add-ons: FoxAblaze Ultimate, and TR Nightmares, whose grades run Unique → Lord → King → God Class Ultimate. **No mod has any random chance of a skill proccing into an Ultimate**, so your proc idea is a new mechanic. The design here gives you an evolving Unique, an optional 1-in-5,000 "Fate Spark" proc, and a God tier tuned to **3x TR Nightmares' Azathoth in cost, scope and PvE ceiling**. Against players it stays at Azathoth's level, because a literal 3x of an EP-ratio execute would let one player one-shot nearly everyone else on the server.

Companion files with the full detail: `02_summons_and_items_table.md`, `04_vfx_references_and_image_prompts.md` and `05_tensura_skill_design.md`.

## Your title mixes two English releases, and "Ultimate Gift" exists in neither

The anime, by J.C.STAFF, aired 12 episodes from 3 October to 19 December 2025. Its English title is **"My Gift Lvl 9999 Unlimited Gacha: Backstabbed in a Backwater Dungeon, I'm Out for Revenge!"** ([MyAnimeList](https://myanimelist.net/anime/60303); [ANN](https://www.animenewsnetwork.com/encyclopedia/anime.php?id=34029)). Sentai Filmworks licenses it and it streams on **HIDIVE, not Crunchyroll** ([English Wikipedia](https://en.wikipedia.org/wiki/Backstabbed_in_a_Backwater_Dungeon)). The full Japanese title is **信じていた仲間達にダンジョン奥地で殺されかけたがギフト『無限ガチャ』でレベル9999の仲間達を手に入れて元パーティーメンバーと世界に復讐＆『ざまぁ！』します！**, and the short form used by the official site is 『無限ガチャ』 ([official site](https://mugengacha.com/); [gamebiz](https://gamebiz.jp/news/404331); [web novel short version](https://ncode.syosetu.com/n7378gc/)). The 信頼していた in your prompt is wrong; the verb is 信じていた.

The other English releases use different titles. The J-Novel Club light novel begins "Backstabbed in a Backwater Dungeon: My Trusted Companions Tried to Kill Me, but Thanks to the Gift of an Unlimited Gacha...", and the Seven Seas manga says "Infinite Gacha" rather than "Unlimited Gacha" ([English Wikipedia](https://en.wikipedia.org/wiki/Backstabbed_in_a_Backwater_Dungeon)). The author is **明鏡シスイ (Meikyō Shisui)**. The web novel started on Shōsetsuka ni Narō on 17 April 2020 and was still updating in November 2026 ([web novel index](https://ncode.syosetu.com/n9584gd/)). The light novel comes from Hobby Japan's HJ Novels with art by tef, the manga is drawn by 大前貴史 in Kodansha's Magazine Pocket, and the series had **4.6 million copies** in circulation when the anime was announced ([gamebiz](https://gamebiz.jp/news/404331)). As of 17 November 2026 no second season had been announced ([アニメ!アニメ!](https://animeanime.jp/article/2026/11/17/104844.html)).

One detail matters for your design. In the Japanese title, "Level 9999" describes the **companions** (レベル9999の仲間達), not the Gift. The Gift itself has no level, so "My Gift Lvl 9999" is the English localiser's compression.

**Confidence:** high. MAL, ANN, Wikipedia, gamebiz and the author's own pages agree. Volume counts conflict between sources: Wikipedia gives 14 light novel volumes as of February 2026, while BOOK☆WALKER lists volume 16 for 18 December ([BOOK☆WALKER](https://bookwalker.jp/series/297079/)).

## 1. The Gift is free, unlimited and ruled by mana density

**Gifts in general (CANON).** Gifts (恩恵, ギフト) are rare powers that the goddess grants to some humans at age 10, and only humans receive them. Humans rank lowest of the races, and their level cap is thought to be about 100 ([Aniwota Wiki](https://w.atwiki.jp/aniwotawiki/pages/59701.html); [TV Tropes](https://tvtropes.org/pmwiki/pmwiki.php/Literature/BackstabbedInABackwaterDungeon); [English Wikipedia](https://en.wikipedia.org/wiki/Backstabbed_in_a_Backwater_Dungeon)).

**How a pull works (CANON).** In the web novel's opening chapter, using the Gift means opening the gacha button and pressing it. Each press gives a card, and Mei's appraisal calls it a gacha with unlimited uses (使用回数無限). A card's contents can be made real in the world, whether that is a weapon, a spell, an item, a monster or a person ([web novel ch. 0](https://ncode.syosetu.com/n9584gd/1/)).

**Cost, currency, cooldown and limits (CANON).** None is stated. The real limit is location. The Gift absorbs ambient mana, so on the thin-mana surface it yields junk, and at the bottom of the Abyss (奈落) high rarities become likely ([English Wikipedia](https://en.wikipedia.org/wiki/Backstabbed_in_a_Backwater_Dungeon); [web novel ch. 0](https://ncode.syosetu.com/n9584gd/1/)). Light's two years of surface pulls gave moldy bread, a single sock and a broken spoon, so his party judged the Gift useless. They tried to kill him anyway, in case he was the "Master" they were secretly hunting ([web novel index](https://ncode.syosetu.com/n9584gd/)).

**Round-the-clock rolling (CANON, fan sources).** Later Light rolls 24 hours a day with a "trick". Fan sources identify it as the UR card **Double Shadow (2つ目の影)**, which makes a shadow of Light that keeps pulling in the Abyss's dungeon-core room ([ピクシブ百科事典](https://dic.pixiv.net/a/%E3%83%A9%E3%82%A4%E3%83%88%28%E7%84%A1%E9%99%90%E3%82%AC%E3%83%81%E3%83%A3%29)).

**Level 9999 (CANON).** It is a character level printed on a card, as in 『ＵＲ、レベル５０００ 黄金の騎士 ゴールド』 ([web novel ch. 1](https://ncode.syosetu.com/n9584gd/2/)). Summons appear at that level and never grow past it ([Aniwota Wiki](https://w.atwiki.jp/aniwotawiki/pages/59701.html)).

| Rarity, lowest to highest | Japanese | Canon example | Source |
|---|---|---|---|
| E | エラー (Error) | defective junk | [web novel ch. 0](https://ncode.syosetu.com/n9584gd/1/) |
| N | ノーマル (Normal) | 『N、食パン』 plain bread; the Mohicans, Lv 20-25 | [web novel 85](https://ncode.syosetu.com/n9584gd/85/); [ピクシブ](https://dic.pixiv.net/a/%E3%83%A9%E3%82%A4%E3%83%88%28%E7%84%A1%E9%99%90%E3%82%AC%E3%83%81%E3%83%A3%29) |
| R | R | none named in any source | n/a |
| SR | SR | none named in any source | n/a |
| SSR | SSR | Clown Mask, Teleport; Fairy Maids Lv 500 | [web novel ch. 1](https://ncode.syosetu.com/n9584gd/2/); [ピクシブ](https://dic.pixiv.net/a/%E3%83%A9%E3%82%A4%E3%83%88%28%E7%84%A1%E9%99%90%E3%82%AC%E3%83%81%E3%83%A3%29) |
| SSSR | スリーエスレア | golems and war dolls, Lv 1,051-4,000 | [ピクシブ](https://dic.pixiv.net/a/%E3%83%A9%E3%82%A4%E3%83%88%28%E7%84%A1%E9%99%90%E3%82%AC%E3%83%81%E3%83%A3%29) |
| UR | UR | Gold and Nemumu Lv 5000; Jack, Iceheat, Mera, Suzu Lv 7777; Primordial Fenrir Lv 9000 | [web novel ch. 1](https://ncode.syosetu.com/n9584gd/2/); [English Wikipedia](https://en.wikipedia.org/wiki/Backstabbed_in_a_Backwater_Dungeon) |
| SUR | スーパーウルトラレア | Mei, Nazuna, Aoyuki, Ellie, all Lv 9999 | [official Mei page](https://mugengacha.com/character/mei/) |
| EX | EX | only Divine Burial Gungnir, according to one fan blog | [うさちゃんねる](https://neo.usachannel.info/?p=25641) |

Drop rates and pity do not exist in any source. Duplicates do: the pixiv encyclopedia says Light has pulled more than one copy of cards up to SUR, and only one EX card appears in the whole story ([pixiv 無限ガチャ](https://dic.pixiv.net/a/%E7%84%A1%E9%99%90%E3%82%AC%E3%83%81%E3%83%A3)). The only rate rule is "higher rarity, lower rate, better odds in denser mana".

**Confidence:** high for cost, density and the ladder, which come from the author's own text and agree with the wikis. Medium for Double Shadow, which rests on fan sources only.

## 2. Thirty-odd named cards, from moldy bread to a genesis-grade spear

The full table, with about 30 summons and 13 items, every source and how strong each source is, is in `02_summons_and_items_table.md`. The rows that matter most for scaling are below. All are CANON.

| Item or character (EN / JP) | Rank | Level | What it does | Episode or chapter | Source |
|---|---|---|---|---|---|
| Mei / メイ (epithet unconfirmed: "Seeker Maid" or "Ever-Seeking Maid") | SUR | 9999 | First SUR pull; kills the Lv 1000 Snake Hellhound threatening Light (the Lv 8000 UR Cerberus is a different creature); appraisal; magic thread that binds, cuts and heals; power-levels Light | Ep 1; WN ch. 0 | [official](https://mugengacha.com/character/mei/), [web novel](https://ncode.syosetu.com/n9584gd/1/) |
| Nazuna / ナズナ, True Ancestor Vampire Knight | SUR | 9999 | Strongest fighter of the Abyss, greatsword bigger than she is; beats Hardy | Ep 2, ep 11 | [official](https://mugengacha.com/character/nazuna/), [animenian](https://animenian.com/35724.html) |
| Aoyuki / アオユキ, Genius Monster Tamer | SUR | 9999 | Tames beasts and divine beasts for war and scouting | Ep 2 | [official](https://mugengacha.com/character/aoyuki/) |
| Ellie / エリー, Forbidden Witch | SUR | 9999 | Has mastered all magic; runs the dungeon core; subjugates the Elf Queendom | Ep 2, ep 12 | [official](https://mugengacha.com/character/ellie/), [animenian](https://animenian.com/35724.html) |
| Chaos / カオス and Orca (幻楽師) | UR | 8888 | Commander; bard whose violin buffs allies and weakens foes | Not in season 1 | [English Wikipedia](https://en.wikipedia.org/wiki/Backstabbed_in_a_Backwater_Dungeon) |
| Primordial Fenrir (神獣・始祖フェンリル) | UR | 9000 | Crushes the Fenrir that Garou summons | Ep 3 | [animenian](https://animenian.com/35724.html) |
| Jack, Iceheat, Mera, Suzu | UR | 7777 | Iron-wall brawler; fire-and-ice grappler; chimera; shy gunner with a talking rifle | Eps 2, 9, 10 | [official](https://mugengacha.com/character/), [English Wikipedia](https://en.wikipedia.org/wiki/Backstabbed_in_a_Backwater_Dungeon) |
| Gold / ゴールド and Nemumu / ネムム | UR | 5000 | Golden tank and twin-dagger assassin in Light's surface party | Ep 4; WN ch. 1 | [web novel ch. 1](https://ncode.syosetu.com/n9584gd/2/) |
| Double Shadow (2つ目の影) | UR | n/a | Shadow of Light that pulls nonstop | not found | [ピクシブ](https://dic.pixiv.net/a/%E3%83%A9%E3%82%A4%E3%83%88%28%E7%84%A1%E9%99%90%E3%82%AC%E3%83%81%E3%83%A3%29) |
| Agelessness Bracelet (不老の腕輪) | UR | n/a | Stops Light's ageing | Ep 3 (mentioned) | [animenian](https://animenian.com/35724.html) |
| Sky Castle (宙城) | SUR | n/a | Fortress card that shoots down the Ark | LN/WN, volume not found | [ピクシブ](https://dic.pixiv.net/a/%E3%83%A9%E3%82%A4%E3%83%88%28%E7%84%A1%E9%99%90%E3%82%AC%E3%83%81%E3%83%A3%29) |
| Divine Burial Gungnir (神葬グングニール; ep 11 title "God Requiem Gungnir") | EX per a fan blog; genesis-grade | n/a | Staff under four soul-seals; half release breaks a mythic-grade weapon in one hit but ruins Light's arm | Eps 11-12 | [ピクシブ](https://dic.pixiv.net/a/%E3%83%A9%E3%82%A4%E3%83%88%28%E7%84%A1%E9%99%90%E3%82%AC%E3%83%81%E3%83%A3%29), [English Wikipedia](https://en.wikipedia.org/wiki/Backstabbed_in_a_Backwater_Dungeon) |

**Confidence:** high for the four SURs, the Lv 7777 group, Gold and Nemumu. Medium for the Lv 8888 commanders and UR monsters. Low for the lower-tier staff, Sky Castle and Gungnir's EX rank, each of which rests on one fan source. Gungnir's gacha origin is never stated outright.

## 3. Light climbed from Lv 15 to 9999 while the Gift itself never changed

Light was **Lv 15** at the betrayal. Mei power-levelled him by having him throw stones at monsters she had cocooned in thread, which shared the experience. That got him to 1,000, then **3,000 a month after the fall**, and **9,999 three years later**, far past the human cap of about 100 ([web novel 85](https://ncode.syosetu.com/n9584gd/85/); [web novel 86](https://ncode.syosetu.com/n9584gd/86/); [ピクシブ](https://dic.pixiv.net/a/%E3%83%A9%E3%82%A4%E3%83%88%28%E7%84%A1%E9%99%90%E3%82%AC%E3%83%81%E3%83%A3%29)).

For scale, the betrayers top out at Drago, Lv 512, and Garou is only Lv 151 ([English Wikipedia](https://en.wikipedia.org/wiki/Backstabbed_in_a_Backwater_Dungeon)). On that basis a Lv 5000 UR is about 10x the strongest betrayer and an SUR about 20x, though nothing in the sources says levels scale linearly.

**Notable fights:**

- Fenrir crushes Garou's summoned Fenrir in episode 3.
- In the episode 10 tower war, Jack beats Mast, Suzu beats Sharp Hat, and Iceheat and Mera take the twins.
- Nazuna beats White Knights commander Hardy in episode 11.
- Gungnir is partly released in episodes 11-12 ([animenian](https://animenian.com/35724.html)).
- In the novels, the Sky Castle card shoots down the Ark ([ピクシブ](https://dic.pixiv.net/a/%E3%83%A9%E3%82%A4%E3%83%88%28%E7%84%A1%E9%99%90%E3%82%AC%E3%83%81%E3%83%A3%29)).
- Light's Abyss kingdom is described as able to destroy every surface force, and fantasy-grade weapons cannot hurt him ([ピクシブ](https://dic.pixiv.net/a/%E3%83%A9%E3%82%A4%E3%83%88%28%E7%84%A1%E9%99%90%E3%82%AC%E3%83%81%E3%83%A3%29)).

**How the Gift grew:** it didn't, and that is the key canon point for your evolution design. No source shows the Gift gaining tiers or functions. Its "growth" was learning that mana density sets the odds, then automating pulls with Double Shadow. The official copy calls this discovering the Gift's "true power" ([アニメイトタイムズ](https://www.animatetimes.com/tag/details.php?id=25835)). Your Unique-to-God evolution is therefore an addition to canon. It isn't a retelling.

**Confidence:** high for the level progression, which comes from the author's text. Medium for the fight list, which comes from a fan episode summary. No numeric feats exist beyond these.

## 4. Canon shows one magic circle and a flood of light; the rest of the look is yours

**The research found no source describing the on-screen pull.** No review, recap, interview or wiki mentions card shapes, glow, a summon circle, rarity text or a pull sound. The ANN season review says the gacha's magic items don't look visibly different from ordinary magic, and grades the animation C and the music C- ([ANN review](https://www.animenewsnetwork.com/cms/.233202)). One fan blog says the gacha appears as a device in Light's palm ([うさちゃんねる](https://neo.usachannel.info/?p=25641)). **Every colour and hex code in this dossier is therefore an original suggestion, not canon.** That suits an "inspired by" mod, because there is no strong signature look to copy by accident.

**What to watch:** the one confirmed on-screen high-rarity pull is Mei's in **episode 1, "Betrayal and Salvation"**, on HIDIVE. The surface junk pulls in the same episode give the low-rarity contrast. Official videos found:

- [Teaser PV](https://www.youtube.com/watch?v=aL3vxY0kU5s)
- [Main PV](https://www.youtube.com/watch?v=tQGnDh4YuH4)
- [PV Part 2](https://www.youtube.com/watch?v=vAyP2z4FqQY)
- [Light character PV](https://www.youtube.com/watch?v=8PFh-xq1Tb0)
- [creditless opening](https://www.youtube.com/watch?v=_2Wreo9BrsU)
- the key visual on the [official site](https://mugengacha.com)

**Every YouTube page was blocked during research, so all timestamps are unverified** and none are given.

**Staff:**

- J.C.STAFF animation, directed by Katsushi Sakurabi (桜美かつし)
- character design by Yukie Suzuki from tef's originals
- music by Ryo Takahashi (高橋諒) for Lantis
- sound direction by 岩浪美和 and sound effects by 小山恭正, who made whatever the pull sound is
- OP 「閃より雷や、更りや高き」 by Tei, ED 「シロガラス」 by Nowlu ([official site](https://mugengacha.com); [ANN](https://www.animenewsnetwork.com/encyclopedia/anime.php?id=34029))

**Original palette (SUGGESTION):**

| Rarity | Colour |
|---|---|
| E | cracked ash grey #5E5A55 |
| N | grey-brown #8A8478 |
| R | steel blue #4A7FC1 |
| SR | violet #9B59D0 |
| SSR | gold #E8B923 |
| SSSR | ember orange #FF7A2F |
| UR | crimson #D7263D with a gold edge #F5C542 |
| SUR | white-gold #FFF4D6 with a prismatic rim |
| EX | void black #0B0B12 with violet #6B2FFF crackle |

Each tier also gets its own particle count, capped at 60, and its own sound idea. The full table is in `04_vfx_references_and_image_prompts.md`.

**Eight ready-to-paste image prompts** are in that file in copyable code blocks. They are written as original designs that don't name or recreate the show's characters or art:

1. A Minecraft-style gacha GUI with a fan of ten face-down cards, a mana-density gauge and a pity counter.
2. A summoning circle on a deepslate and sculk cave floor.
3. A nine-card rarity lineup in the palette above.
4. An SUR-style arrival: an original faceless pale-gold knight stepping out of a white-gold light pillar.
5. A Collection book screen with stars and Summon, Rank Up and Recall buttons.
6. **Your red-haired preview skin**, palm raised, ten rarity-edged cards fanning out in a deep cave. Attach the skin PNG to this prompt.
7. The Fate Spark evolution moment: a void-black card cracking open behind your character.
8. A mana-density cross-section infographic from surface to End.

**Confidence:** high for the links and staff, which come from the official site and ANN. The absence of any visual description is a firm finding. Everything visual is original.

### Update from the second pass (video and wiki research, 15 Dec 2026)

- **What canon shows (CANON).** In web novel ch. 0, Mei's SUR pull makes a huge divine magic circle appear centred on Light. Its light is bright enough that the Lv 1000 beast stops, then it fills the whole lowest floor of the Abyss ([web novel ch. 0](https://ncode.syosetu.com/n9584gd/1/)). When Light later releases a held card by calling 「解放（リリース）」, the card glows in time with his voice, the light fades fast, and the creature stands in its place (same chapter). The pixiv encyclopedia says the Gift appears as a strange structure above Light's palm with a button at its centre ([pixiv](https://dic.pixiv.net/a/%E7%84%A1%E9%99%90%E3%82%AC%E3%83%81%E3%83%A3)).
- **What that means for the mod (SUGGESTION).** Keep the original palette, but make the SUR and EX reveal a big ground magic circle centred on the player plus a light flash that floods the area, and make a card release a short glow on the card that snaps into the summon. Low pulls stay a plain card pop, which matches canon's contrast.
- **Videos.** The cloud browser could not play any official video: the Japanese PVs, the Muse Asia PV and a fan clip of Light summoning Mei all showed "Video unavailable" because of region locks, and earlier tries were sent to a Google check page. So no timestamp in the watch list is verified. Full-episode uploads that showed up in searches are unofficial, so they are not linked. Episode 1 on HIDIVE is still the best place to see the Mei pull yourself.

## 5. Designing a god-class gacha skill that stays PvP-safe

Tags used below: **CANON** means from the series. **MOD FACT** means documented behaviour of Tensura or its add-ons. **SUGGESTION** means this design's proposal. The full design, with every table and config key, is in `05_tensura_skill_design.md`.

### How Tensura handles Uniques, mastery, awakening and ultimates

**Skills and mastery (MOD FACT).** Tensura: Reincarnated's Unique skills cost **50,000 to 100,000 Max Magicule** and master at **1,000 points**. The seven Sin skills cost 100,000 and master at 1,500. Mastery comes from use, and hits and kills count double. Multi-mode skills switch with Left Alt, each mode needs its own 100 learn points, and skills sit in Z/X/C slots across 9 presets ([Skills System](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/skills-system/); [Unique Skills](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/unique-skills/)).

**How players get a Unique (MOD FACT).** You get one free random Unique at reincarnation from a pool of 54. The "Truly Unique" rule stops two players in a world sharing one ([Reincarnation](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/reincarnation-race-selection/)).

**Awakening (MOD FACT).** A Majin becomes a Demon Lord Seed at **200,000 EP**. With **10,000 souls** it can awaken as a True Demon Lord, which **triples Max Aura and Magicule** but grants no ultimate ([Demon Lord & Hero Paths](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/demon-lord-hero-paths/)).

**Ultimates come from add-ons (MOD FACT).** FoxAblaze Ultimate (1.21.1 NeoForge) fuses Raphael, Beelzebub, Ciel and others from mastered Uniques plus fixed gates, often limited to one holder per server ([FoxAblaze Ultimate](https://www.curseforge.com/projects/1540951)). TR Nightmares (`trnightmare`, by NightmareModdingNetwork) grades skills **Unique → Lord Class → King Class → God Class Ultimate**. Its wiki lists six God Class skills: Akashic Records, Azathoth, Nodens, Tenebrosum, Yog-Sotohort and Zehirete ([TR Nightmares skills](https://tensuranightmares.wiki.gg/wiki/Abilities/1.21.1/Skills); [CurseForge](https://www.curseforge.com/minecraft/mc-mods/tensura-reincarnated-nightmares)).

**No proc exists (MOD FACT).** In the base mod, FoxAblaze and TR Nightmares, **no route into an Ultimate involves a random chance**. Every route is a fixed grind of mastery, EP, kills, subordinates and quests. A proc chance would be new.

### The skill and its evolution route

**Names (SUGGESTION):**

| Tier | Name | Grade |
|---|---|---|
| 1 | **Unlimited Gacha**, or the original name **Boundless Draw (無尽の籤)** | Unique |
| 2 | **Moirai, Lord of Endless Draws** | Lord |
| 3 | **Norn, Weaver of Destiny** | King |
| 4 | **Ananke, God of Inevitable Fortune** | God |

Check these against TR Nightmares' full Lord list before shipping. FoxAblaze already uses "Fortuna", so that name is avoided.

**Modes (SUGGESTION, using MOD FACT mode switching):**

| Mode | What it does |
|---|---|
| Roll | Tap for one roll, sneak-tap for ten |
| Summon | Press to summon a card, press again to recall it |
| Collection | Opens the Collection tab of the System Lady screen |
| Rank-up | Merges duplicates or spends shards |
| Gift Level | Status page with a 1-9,999 progress number that reaches 9,999 at full God mastery |

Gift Level is a nod to the English title, since the canon Gift has no level. Card Seal (capturing weakened mobs into cards) unlocks at Lord, barriers at King, and Fated Draw and Fated Strike at God.

| Value (all SUGGESTION) | Unique | Lord: Moirai | King: Norn | God: Ananke |
|---|---|---|---|---|
| Acquire cost (Max Magicule) | 100,000 | 1,750,000 | 5,000,000 | 12,450,000 |
| EP gate | none | 2M | 15M + True Demon Lord or True Hero | 60M |
| Other gates | kept out of the random reincarnation pool | mastered Unique, 60 cards, 1 UR | mastered Lord, 150 cards, 1 SUR, 30 mastered skills | mastered King, 300 cards incl. 3 SUR, 100 mastered skills |
| Mastery to master | 1,500 | 5,000 | 5,000 | 15,000 |
| Top-rate multiplier / daily rolls | x1 / 100 | x1.5 / 150 | x2 / 200 | x3 / 300 |
| Active summons (UR+ / total) | 1 / 4 | 2 / 6 | 3 / 9 | 4 / 12 |
| Card Seal on non-boss mobs | none | under 15% of your EP | under 70% | under 180% |

The Lord and King tiers sit on documented anchors. 1.75M is Beelzebuth's obtain cost, and 15% is its Soul Steal threshold ([Beelzebuth](https://tensuranightmares.wiki.gg/wiki/Beelzebuth)). 70% and a 5x HP barrier match Cthulhu ([Cthulhu](https://tensuranightmares.wiki.gg/wiki/Cthulhu)).

**The proc, "Fate Spark" (SUGGESTION).**

- Any roll at mana density 5 or 6 has a **0.02% (1 in 5,000)** chance to become an EX-coloured Awakening Card, if the player has mastered the Unique and has **at least 1M EP**.
- Using the card jumps them to Lord. It waives the Collection gates, but the 1.75M Magicule cost is still charged.
- It is limited to **once per player, ever**, and can never skip more than one tier.
- The card is soulbound and has no pity.
- An optional King-to-God spark, at 0.002%, is off by default.
- The EP floor exists so a brand-new player on a public server can't win the lottery on day one.

### Rolls, density, rarity, pity and duplicates

**Roll cost (CANON vs SUGGESTION).** Canon rolls cost nothing. A server needs a sink anyway (SUGGESTION): **2% of Max MP per roll** (1% once the tier is mastered), with per-tier cooldowns from 10 s down to 5 s and a daily cap.

**Server-side rolling (SUGGESTION).** All rolling happens on the server, which also holds the pity counters. The client only asks to roll and plays back a result the server already decided. NeoForge has no automatic client sync, so one custom packet carries the results ([NeoForge attachments](https://docs.neoforged.net/docs/1.21.1/datastorage/attachments)).

**Mana density (SUGGESTION, built on the CANON density rule):**

| Density | Where | Highest rarity |
|---|---|---|
| 1 | Overworld surface | R |
| 2 | Caves | SR |
| 3 | Deepslate | SSR |
| 4 | Deep Dark biome or the Nether | SSSR |
| 5 | The End | UR |
| 6 | Configured "Abyss" places (your dungeons, Tensura dungeons, the post-dragon End island, or an optional player-built Mana Wellspring) | EX |

Anything that rolls above the local cap becomes E (Error) junk, which recreates canon's junk-on-the-surface experience.

**Rates at density 6 (SUGGESTION):**

| E | N | R | SR | SSR | SSSR | UR | SUR | EX |
|---|---|---|---|---|---|---|---|---|
| 20% | 30% | 25% | 14% | 7% | 2.69% | 1.0% | 0.3% | 0.01% |

**Pity (SUGGESTION).** Every 10-roll guarantees SR or better. UR has a hard pity of 60 rolls, and SUR a soft pity from roll 150 with a hard pity at 200. These are patterned on Genshin's 0.6% base rate with hard pity at 90 ([Genshin Wish](https://genshin-impact.fandom.com/wiki/Wish)).

**Rarity sets summon strength (SUGGESTION, using CANON level bands).** A summon's EP is its card level x 1,000. So UR Lv 5,000-9,000 becomes 5-9M EP and SUR Lv 9,999 about 10M, clamped to 50%, 75%, 100% or 150% of the owner's EP by tier.

**Duplicates (SUGGESTION; canon is silent).** A duplicate UR or SUR adds a star, up to 5 stars at +10% each. Every other duplicate becomes Fate Shards, which buy a chosen UR (1,000 shards) or SUR (3,000), in the style of Genshin's Epitomized Path.

**Summon behaviour (SUGGESTION).**

- Orders come from the GUI: Follow, Guard, Assist or Stay.
- Summons can't hurt their owner or each other.
- They target players only when server PvP is on and that player struck first.
- A dead summon recovers on a timer and is never lost.
- Summons are stored on logout and re-summoned on login, Iron's Spells-style ([Iron's docs](https://iron.wiki/developers/)).
- They never force-load chunks.

### What "3x" means, side by side

| Skill | Grade | Obtain cost | EP gate | Kill threshold | Signature numbers | Cooldown | Tag |
|---|---|---|---|---|---|---|---|
| [Azathoth](https://tensuranightmares.wiki.gg/wiki/Azathoth) | God | 4.15M MP | over 40M | under 60% of your EP, or any Ultimate holder | 450 Spiritual + 150 Void; 4x HP barrier (6x mastered); Nihility 100k at 500/s | not listed | MOD FACT |
| [Nodens](https://tensuranightmares.wiki.gg/wiki/Nodens) | God | 3.4M + 8 analysed Ultimates (alt 12.3M) | over 40M | EP/MP/AP zeroed under 40% | copies any ability used on it at 0 MP | not listed | MOD FACT |
| [Akashic Records](https://tensuranightmares.wiki.gg/wiki/Akashic_Records) | God | 20M MP | 60M | none | MP up to 525% of cap; 50,000 mastery | not listed | MOD FACT |
| [Zehirete](https://tensuranightmares.wiki.gg/wiki/Zehirete) / [Tenebrosum](https://tensuranightmares.wiki.gg/wiki/Tenebrosum) | God | 30M MP / 35M EP | 30M / 35M | none | faith and soul utility | not listed | MOD FACT |
| Unlimited Gacha | Unique | 100k | none | none | 4 summons | roll 10 s / 60 s | SUGGESTION |
| Moirai | Lord | 1.75M | 2M | mobs under 15% | 6 summons | roll 8 s / 45 s; Seal 20 s | SUGGESTION |
| Norn | King | 5M | 15M + awakened | mobs under 70% | 9 summons; 5x HP shell | roll 6 s / 30 s; shell 60 s | SUGGESTION |
| **Ananke** | God | **12.45M (3x)** | **60M (1.5x)** | **non-boss mobs under 180% (3x)**; players off, or 60% if enabled | **1,350 + 450 vs mobs (3x)**, clamped to 450 + 150 and at most 35% of max HP vs players; **12x/18x barrier (3x)**; **Fate bar 300k at 1,500/s (3x)**; 12 summons; x3 top rates | roll 5 s / 20 s; Strike 3 s; Fated Draw (guaranteed SUR) 30 min | SUGGESTION |

The notes flagged the core risk. These mods balance on EP ratios, so **a literal 3x Azathoth execute (180% of your EP) would kill any player weaker than about twice you**, including other God holders. Ananke is therefore 3x in budget, scope and PvE ceiling, and exactly at Azathoth's level against players.

### Server safety (all SUGGESTION, all config)

| Safeguard | Default |
|---|---|
| PvP execute | off |
| PvP damage clamp | 35% of max HP per hit |
| Active summons per player, by tier | 4 / 6 / 9 / 12 |
| Active summons per server | 60 |
| EP and souls from summon kills | 50% |
| Server-side RNG | always on |
| Roll cooldowns and daily caps | as in the tables above |
| Summons on logout | stored |
| Chunk loading | never |
| AI scans | every 10-20 ticks |
| Particles | at most 60 per reveal |
| Vault | slot-limited, with high per-slot counts so save files stay small |
| God holders per server | 1 (FoxAblaze precedent) |
| Skill in the random reincarnation pool | no |
| Proc rate | configurable |

**Feedback (SUGGESTION).** Feedback goes only through the GUI, particles and sounds that only the roller hears, with **no chat or actionbar messages**.

**Reuse (SUGGESTION).**

- Register the skill through the same Tensura skill classes your add-on already uses. The public API is undocumented, but ManasCore's skill module is public on [GitHub](https://github.com/ManasMods/ManasCore).
- Reuse Tensura's MP, EP, mastery, learn points and mode switching.
- Host Collection, Rank-up and Gift Level in your add-on's Shishou "System Lady" UI. That UI was taken from your brief and not checked here.
- Store gacha data in a NeoForge data attachment that survives death.

A data outline in table form, with no code, is in the companion file.

### Stress test: the weakest point is the summon army

Everything strong in this design flows through summons, and summons sit on three fault lines.

**1. A feedback loop.** Tensura's Hardcore Race rule counts subordinates' kills toward souls (MOD FACT, [Demon Lord & Hero Paths](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/demon-lord-hero-paths/)). An army of high-EP summons can farm faster than any player, which speeds evolution, which raises the summon cap.

**2. An exploit.** Predator's first devour of a mob type gives 30% of its EP and Gluttony's gives 50% (MOD FACT, [Gluttony](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/gluttony/)). A player could summon a 10M-EP card and eat it unless gacha summons are flagged as summons and made immune to predation.

**3. Load on a busy public server.** Hundreds of ticking AI companions and bloated vault saves add up.

**Fixes:**

- the 50% kill-reward factor
- the owner EP clamp
- evolution gates that summons can't farm (Collection size and mastery)
- predation immunity
- a server entity budget
- store-on-logout

**Build order:** summons and caps first, with a 20-player load test and a Predator and Gluttony exploit test. Rolls and density come second, and evolution and Fate Spark last. The second-weakest point is the God-tier PvP math, handled above. The third is luck inequality from Fate Spark, handled by the EP floor and the once-per-lifetime limit.

**Confidence:** high for the MOD FACT rows. Two caveats apply: the minecraft-guides wiki doesn't name its mod version, and every TR Nightmares god page is marked work in progress, with no version and no cooldowns. Every SUGGESTION number is anchored to documented skills but untested in play.

## 6. Open questions for you, and what could not be verified

| Decide | Options | Recommendation |
|---|---|---|
| Name | "Unlimited Gacha" or the original "Boundless Draw" | Boundless Draw, if you want distance from the source |
| How players get the Unique | quest or ritual, admin grant, or a reincarnation pick | quest or ritual; keep it out of the random pool |
| Ultimate grade labels | depend on TR Nightmares' class system, or define your own labels | your own labels, so the skill works without TR Nightmares |
| Fate Spark | on at 0.02%, off, or also King-to-God | on, King-to-God off |
| Stars from duplicates | stat bonuses (breaks canon's "summons never grow") or quality-of-life only | quality-of-life only, for canon purity |
| God holders per server | 1 or unlimited | 1 |
| PvP execute | off, or on at Azathoth's 60% | off |
| Fortress (SUR base) card | include it with a size cap, or skip it | skip it for performance |
| Which add-on jar hosts this | your crossover add-on, or a separate module | a separate module, easier to toggle |

**Could not be verified:**

- **Series details:** what the pull looks like in the anime (the novel's look is now known), any video timestamp, drop rates, pity, duplicate rules, whether dead summons can be revived, R- and SR-tier examples, LN volume numbers for first appearances, Gungnir's gacha origin and EX rank, the official J-Novel Club and HIDIVE epithet spellings ("Seeker Maid" vs "Ever-Seeking Maid"; only Ellie's "Wicked Witch of the Tower" is confirmed by J-Novel Club), and "Ena", who appears in no source.
- **Mod details:** whether base Tensura 1.21.1 has native Ultimates, Tensura's add-on skill registration API, the Yog-Sotohort page, cooldowns for any god skill, the mastery values for Azathoth and Nodens, and whether the minecraft-guides numbers match 1.21.1.

**Confidence:** this section lists gaps, so it carries no claims of its own.

## Conclusion

The canon Gift's real lesson for a mod is that **place, not payment, is the cost**. That maps more cleanly onto Minecraft than any currency system: digging deeper, or reaching configured "Abyss" sites, is already how Minecraft rewards risk, and turning over-cap rolls into junk recreates Light's two wasted years without a separate table. The bigger design finding is that "triple OP" and a populated server can coexist only if "3x" is measured in **budget, scope and PvE ceiling rather than in PvP ratios**. The exploit surface sits in the summons, not the god-tier numbers. Build and break the summon layer first; the god tier is the easy part.

## Sources

**Series:**

- [English Wikipedia: Backstabbed in a Backwater Dungeon](https://en.wikipedia.org/wiki/Backstabbed_in_a_Backwater_Dungeon)
- [MyAnimeList](https://myanimelist.net/anime/60303)
- [ANN encyclopedia](https://www.animenewsnetwork.com/encyclopedia/anime.php?id=34029)
- [ANN season review](https://www.animenewsnetwork.com/cms/.233202)
- [Official anime site](https://mugengacha.com/)
- [Web novel index](https://ncode.syosetu.com/n9584gd/), [ch. 0](https://ncode.syosetu.com/n9584gd/1/), [ch. 1](https://ncode.syosetu.com/n9584gd/2/), [85](https://ncode.syosetu.com/n9584gd/85/), [86](https://ncode.syosetu.com/n9584gd/86/)
- [Short story](https://ncode.syosetu.com/n7378gc/)
- [gamebiz](https://gamebiz.jp/news/404331)
- [アニメ!アニメ!](https://animeanime.jp/article/2026/11/17/104844.html)
- [アニメイトタイムズ](https://www.animatetimes.com/tag/details.php?id=25835)
- [BOOK☆WALKER](https://bookwalker.jp/series/297079/)
- [ピクシブ百科事典](https://dic.pixiv.net/a/%E3%83%A9%E3%82%A4%E3%83%88%28%E7%84%A1%E9%99%90%E3%82%AC%E3%83%81%E3%83%A3%29)
- [Aniwota Wiki](https://w.atwiki.jp/aniwotawiki/pages/59701.html)
- [うさちゃんねる](https://neo.usachannel.info/?p=25641)
- [animenian](https://animenian.com/35724.html)
- [TV Tropes](https://tvtropes.org/pmwiki/pmwiki.php/Literature/BackstabbedInABackwaterDungeon)
- [Comic Natalie](https://natalie.mu/comic/news/637547)

**Mods:**

- [Tensura: Reincarnated on CurseForge](https://www.curseforge.com/minecraft/mc-mods/tensura-reincarnated)
- minecraft-guides wiki: [Skills System](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/skills-system/), [Unique Skills](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/unique-skills/), [Reincarnation](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/reincarnation-race-selection/), [Demon Lord & Hero Paths](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/demon-lord-hero-paths/), [EP & Souls](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/existence-points-ep/), [Gluttony](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/gluttony/)
- [FoxAblaze Ultimate](https://www.curseforge.com/projects/1540951)
- [TR Nightmares on CurseForge](https://www.curseforge.com/minecraft/mc-mods/tensura-reincarnated-nightmares)
- TR Nightmares wiki: [skill list](https://tensuranightmares.wiki.gg/wiki/Abilities/1.21.1/Skills), [Azathoth](https://tensuranightmares.wiki.gg/wiki/Azathoth), [Nodens](https://tensuranightmares.wiki.gg/wiki/Nodens), [Akashic Records](https://tensuranightmares.wiki.gg/wiki/Akashic_Records), [Tenebrosum](https://tensuranightmares.wiki.gg/wiki/Tenebrosum), [Zehirete](https://tensuranightmares.wiki.gg/wiki/Zehirete), [Beelzebuth](https://tensuranightmares.wiki.gg/wiki/Beelzebuth), [Cthulhu](https://tensuranightmares.wiki.gg/wiki/Cthulhu)
- [ManasCore](https://github.com/ManasMods/ManasCore)

**Engineering and outside references:**

- [NeoForge 1.21.1 data attachments](https://docs.neoforged.net/docs/1.21.1/datastorage/attachments)
- [Iron's Spells developer docs](https://iron.wiki/developers/)
- [Genshin Impact Wiki: Wish](https://genshin-impact.fandom.com/wiki/Wish)
- [Game Developer: A Study on Gacha Progression](https://gamedeveloper.com/business/a-study-on-gacha-progression)
