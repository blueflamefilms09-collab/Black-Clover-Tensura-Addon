# Drop spec: Floating Castle arc (shared rules for every boss table)

The owner's rule: **every boss has at least 10 drops, up to 30 or more, and every item is thought out.** Each item needs:
- a reason it comes from **this** boss (canon tie);
- a clear use;
- numbers;
- a grade that fits.

## 1. Where the drops live in the mod

- **The system:** the mod's signature boss-drop system (`bossdrops2/SignatureTable`, data file `data/anime_multiverse/boss_signature/<boss>.json`):
  ```json
  { "boss": "<id>", "tier": "<tier>",
    "signature": { "chance": 1.0, "min": 1, "max": 1, "boon": [ { "effect": "minecraft:strength", "seconds": 900, "amplifier": 1 } ] },
    "extras": [ { "item": "anime_multiverse:<id>", "chance": 0.25, "min": 1, "max": 1 } ],
    "one_of_one": { "relic": "<relic id>", "echo_chance": 0.2, "echo_boon": [ ... ] } }
  ```
- **Required code change (one constant):** `SignatureTable.MAX_EXTRAS` is 6 today. Raise it to **32**, keeping every other bound.
- **Per fighter:** rolls are made for each fighter. The `signature` row is the boss's guaranteed trophy.
- **`one_of_one`:** issued through the God of Order's ledger, so the item **exists once per world**. Every other fighter may get an "echo" boon instead.

## 2. Grades (the mod's `relics/Grade`, lowest to highest)

| Grade | Colour | Rough drop chance per fighter | Used for |
|---|---|---|---|
| NORMAL | grey | 60-100% | materials, food, ammo |
| SPECIAL | green | 30-60% | consumables, crafting parts, minor trinkets |
| RARE | aqua | 10-30% | useful gear, tomes, minor relics |
| UNIQUE | pink | 4-10% | signature gear that changes a build |
| LEGEND | gold | 1-3% | the boss's iconic weapon or relic |
| GOD | red | 0.2-1% | near-canon power |
| GENESIS | white | `one_of_one` only, or < 0.1% | once per world |

## 3. Shape of every table (10 to 30+ rows)

Each boss table has these blocks, in this order. Counts are minimums.

1. **Signature trophy** (1, guaranteed): a named trophy of this boss, such as a host's tattoo-mark, a grimoire page or a mask. Usable: a small permanent buff, a craft key, or both.
2. **Materials** (3-6): drop every kill. Tie them to the boss's magic, for example *Painted Canvas Scrap* for Lira or *Mirror Shard* for Drowa. Use `anime_multiverse:magic_stone` where it fits.
3. **Consumables** (2-5): potions, scrolls and one-use spells that copy a sliver of the boss's magic for a short time.
4. **Gear** (3-8): weapons, armour pieces, rings or relics built on the boss's magic, each with **numbers**.
5. **Grimoire content** (1-3): a **grimoire page** (one spell of the boss's magic for a player's grimoire) and/or the boss's **grimoire** itself (basic), rare.
6. **Cosmetics and lore** (1-3): the elf-host face tattoo as a cosmetic, a memory fragment (lore book), a trophy block.
7. **Chase drop** (1): LEGEND or GOD.
8. *(final bosses only)* **one_of_one**: a GENESIS item.

## 4. Item rules

- **Ids:** `anime_multiverse:<snake_case>`. Reuse an existing item when it fits; never invent a second id for something the mod has.
  - Existing ids worth reusing: `magic_stone`, `heart_of_words`, `otherworld_trident`, `licht_dweller_sword`, `licht_destroyer_sword`, `demon_slayer_sword`, `demon_dweller_sword`, `demon_destroyer_sword`, `gauches_hand_mirror`, `paint_brush`, `paint_palette`, `last_word`, `shroud_of_margins`, `circlet_of_quickened_thought`, `grimoire_summons`, `recovery_salve`, `fortune_die`, `magic_key`, `spirit_charm`.
- **Numbers:** every gear row states its effect in numbers, for example "+8% spell damage", "3 s cooldown", "reflects 1 projectile every 20 s".
- **Server-safe:**
  - no item ever drains hunger;
  - no infinite loops, and no area effect over radius 16;
  - an effect that touches other players respects PvP settings;
  - no item duplicates other items or breaks claims.
- **No overlap:** two bosses do not drop the same gear (materials may repeat).
- **Write-ups:** each item gets 1-3 lines: what it is (canon tie), what it does (numbers), grade and chance.

## 5. Deliverables per boss

- `drops/<boss_id>.md`: the readable table with every row and its write-up.
- `drops/<boss_id>.json`: the signature-system data file (all rows, `extras` can be up to 32).

## 6. Loader notes (checked against `SignatureTable`)

- **`tier`** must be `lesser`, `mid`, `high` or `apex`. The tables use `mid` for elites, `high` for bosses and `apex` for Zagred, Patolli and Licht.
- **`signature.item`** (the named trophy item) and **`first_kill`** (Zagred only) are new optional fields. Teach the reader to accept them; without that, the signature falls back to the generated `BossSigItems.signature(<boss>)`.
- **`MAX_EXTRAS`** goes from 6 to 32. The largest table has 28 extras.
- **Grades** live in the `.md` files only. The JSON carries chances.
- **Grimoire pages:** if the mod already has one shared page item carrying NBT, use that instead of the separate `grimoire_page_*` / `*_page` ids in the indexes.
