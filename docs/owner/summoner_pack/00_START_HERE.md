# Summoner and Summoner of Beginnings: start here

For the Claude session that builds the mod **Multiverse of Anime** (NeoForge 1.21.1, needs Tensura). No Minecraft and no paid tools are needed to use this pack.

Goal: the Summoner starts at the grade of a unique skill and **Summoner of Beginnings ends at God grade**. Every follower really fights, and every follower gets a better model.

| File | What is in it |
|---|---|
| `1_HOW_ALLENS_SKILL_WORKS.md` | The skill in the story, how strong it is, what the mod is missing |
| `2_ALL_SUMMONS.md`, `data/summons.json` | 103 entries (80 from the story, 15 own, 8 fusions): look, special move, awakened move, blessing |
| `3_POWER_NUMBERS.md`, `code/` | Unique to God grade: numbers, God steps, God arts, where to connect it |
| `4_CUSTOM_PASSIVES_AND_NPCS.md` | 14 new passives, 9 new followers, the Blank Card, the rival Miren |
| `5_MODEL_REWORK.md` | Redesign of the models that are in the mod |
| `creature_designer/` | The model designer, 56 designs, 56 finished models |
| `6_PARTY_SKILLS.md` | Skills of Krena, Dogora, Cecile and the others, with extra skills |
| `7_ANIME_AND_WEBTOONS.md` | What to add next |
| `8_GRIMOIRE_SCREEN.md`, `grimoire_ui/` | The skill's own screen: an open grimoire with 6 pages. Code, pictures, texts |
| `9_HELL_MODE_AND_MAGIC.md`, `hell_mode/` | Hell Mode levels, real Tensura magic for followers, own names, fusions, the book that only the team sees |
| `10_SKILLS_IN_THE_SHOP.md` | How the existing shop sells the mod's skills, and the list of what can be gotten so far |
| `skill_icons/` | New icons for both skills |
| `images/` | `grimoire_pages.png`, `before_after.png`, `creatures_new.png`, `models_now_in_mod.png`, `dragon_new.png`, `people_new.png`, `customs_new.png`, `fusions_new.png`, `skill_icons.png`, `book_in_hand.png`. The dragon in the two older pictures is the old one |

## Prompt to copy

```
Unzip summoner_hell_mode.zip (and npc_skin_guide.zip, if it is not there yet) next to my mod's source.
Read 00_START_HERE.md completely, then files 1, 2 and 3. Look at the pictures in images/.

Work on the Summoner and Summoner of Beginnings, in this order. Build and test after each step.
1. Check my source first: what did versions 6.69 to 6.71 already change? Tell me in a few lines. The source always wins over the pack.
2. Power: add SummonerPowerRules and its test. Summoner of Beginnings becomes God grade, as in file 3. Nobody may lose mastery.
3. Every follower that has a model fights for real, with its special and awakened move from file 2. Nobody only appears for a few seconds any more.
4. Blessings per card, God steps, Spirit Power bar, God arts. Then the skill's own screen, the open grimoire from file 8. It replaces the look of the card menu I already have and uses its data.
5. Models: all 56 in creature_designer/ready_models, people too. Use creature_designer also for creatures I invent later. Show me pictures and wait for my yes.
6. The new passives and followers from file 4.
7. File 9: Hell Mode, real Tensura magic, names, secret fusions that players find by trying, the book in the hand, the icons. Never cut my EP, only make it grow slower.
8. File 10: my existing shop sells the skills. Ask me first how, because the witch's old Skill Books were removed on purpose. No ceremony and no second shop. Every skill I add later must be in it by itself.
9. File 6: the party skills. Krena (Sword Lord) and Dogora (axe) first, one at a time.

Rules: no new dependencies. Never delete old things: old models and old numbers stay behind a setting. Keep all ids. The server decides. Multiplayer first, no lag. Simple words when you talk to me.
If you have the older summoner_allen.zip: this pack replaces it. Do not start file 7 before I say so.
```

## Prompt for one new creature

```
Read creature_designer/CREATURE_GUIDE.md. Make a model of: <what it is, colours, what makes it special>.
Write the design file, run the designer, look at the preview, improve it at least twice, then show me the picture.
Put it into the mod only after my yes.
```

## Build order for the followers

1. The 12 with a model today. 2. Rank S. 3. Ranks A to C. 4. The small ones. This is the column "Wave" in file 2.

## Settings to add

| Setting | Start value | Meaning |
|---|---|---|
| `summoner.godClass` | true | false = King class as today |
| `summoner.armyPower` | 1.0 | 0 to 5, strength of all followers |
| `summoner.realFighters` | true | false = old short appearances |
| `summoner.cardBlessings` | true | cards make the player stronger |
| `summoner.models` | new | new or old |
| `summoner.screen` | grimoire | grimoire, or old = the card menu of 6.71 |
| `summoner.maxActive` | 16 | per player; the server may lower it |

More settings: file 9.

## What was checked and what was not

- Hell Mode, magic, book and shop list code compile (with stand-ins for four Architectury classes) and the number rules pass `HellTest`. They still have to be connected to the mod.

- The number rules compile against 6.68.0 and pass 647 checks. Run them with: `javac -d out -cp <mod jar> code/com/newuniverse/nusmp/skill/rules/SummonerPowerRules.java code/SummonerPowerRulesTest.java`, then `java -cp "out;<mod jar>" SummonerPowerRulesTest` (on Linux `:` instead of `;`).
- The grimoire screen compiles against NeoForge 21.1.185. All pages were drawn and all buttons pressed by a test. The server side is **not** written, file 8 says what it must do.
- All 56 models were built and looked at in pictures from a drawing tool. **Nothing was run in Minecraft.**
- Versions 6.69 to 6.71 were not available to me.
- Dragon Ball, Ki and Nen are **not** in this pack. They are the next job.
- Reference pictures from the anime are not in this pack and never belong in the jar.
