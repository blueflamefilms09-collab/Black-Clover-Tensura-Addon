# Skills in the shop

The owner's decision: **no ceremony. Players get skills from the shop that is already in the mod.** Keep the shop as it is and add to it. Do not build a second one.

## What the shop is today (6.68.0)

The witch's Black Market, `skilltree/shop`. Its shelf is `black_market/stock.json` and every line in it is an `ITEM` line. The code still knows `ROUTE_BOOK` and `SP_BOOK`, but **her Skill Books were removed on purpose** (the file names `docs/skill_books_removed.md`). It does not sell the mod's skills. Read that document and the newest source first.

**Before building anything, ask the owner** which shop he means and whether the witch may sell skills. The part below is only a suggestion.

## Suggestion, only after the owner's yes

1. One new item that teaches one skill of the mod. One stock line stands for all skills, like an item tag does today. These are not the old Skill Books for the skill tree.
2. Which skills it may hold comes from `SkillPool` (`hell_mode/.../skillshop/`) and `skill_shop/rules.json`. **Every skill the mod gets later is in by itself.**
3. The book teaches the skill with `SkillHelper.learnSkill`, and is used up only if that worked.
4. Before gold is taken the server asks `SkillPool.mayBuy`. Nobody can buy a skill twice, or the Unique when they already have its Ultimate.
5. Price by rank, as a start: Extra cheap, Unique expensive, Ultimate very expensive and rarely on the shelf. The owner decides the numbers.

## What can be sold so far (6.68.0)

23 skills:

Summoner, Argonaut, Firebolt, Liaris Freese, Airiel, Hestia, Freya, Hephaestus, Loki, Wynn Fimbulvetr, Rea Laevateinn, Arc's Ray, Futsu no Mitama, Uchide no Kozuchi, Hell Walker (shown as Shinra Kusakabe), Hawk Eye, Spirit Card, Unbreakable Will, Hati, Devil's Footprints, Book Maker, The Almighty, The Visionary.

Not sold, but reached by growing: Summoner of Beginnings (Summoner), Hero Argonaut (Argonaut), All Fiction (Book Maker), Hell Conqueror and Adolla Burst (Hell Walker), Immortal Will (Unbreakable Will). These pairs are from the mod's own skill texts.

The Almighty and The Visionary are Ultimates without a first form in their texts, so they are for sale. Ask the owner if that is right.

## What is left out, and why

| Left out | Reason |
|---|---|
| all grimoires, books and pages, Forbidden Magic, spirit and anti-magic lords, Wizard King | grimoire system |
| Ki, Saiyan Prodigy and the `db_` skills, Nen, `bw_` skills, Sharingan, Mangekyo, Kamui | have their own systems |
| Shinso System, System Lady, Unlimited Gacha | have their own systems |
| Shishou, Adaptability, Gate of Babylon, Hercules, Solomon, the angels, devil magic, the sin weapons, Forge | come from bosses, quests or weapons |
| companion skills (Wave Lash ... Clocktower Sovereign) | belong to companions |
| `dawn_`, `ember_`, `winter_`, `hollow_`, `bulwark_`, `sovereign_`, `veil_`, `gleipnir_` | belong to armour and weapons |

To let one in, take it out of `rules.json`. When you add a skill that belongs to a system, add it there.

## The party skills

Krena's Sword Saint, Dogora's Berserk Axe and the others are designed in file 6. They are not in the mod yet, so they cannot be bought yet. As soon as they are registered, the shop can sell them. Add each Ultimate with its Unique to `first_form`.
