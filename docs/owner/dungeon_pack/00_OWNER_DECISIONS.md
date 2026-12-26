# 00 - Read this first: what overrides the pack

The pack was written in another chat and partly before the owner's decisions of 2026-12-24 (`docs/owner/prompts/dungeon_rework_prompt.md`, the DECIDED lines). Where the pack disagrees, this file wins.

| Topic | The pack says | Decided by the owner |
|---|---|---|
| Roads (`01`, `02` section 5) | keep two roads | **One dungeon.** Holy and Abyssal floors, themes and bosses are all kept in one road; nobody already inside loses progress. |
| Entry (`02` section 6, `09` section 3) | 50,000 EP only from floor 11 | **50,000 maximum EP to enter the dungeon**, not current EP. |
| Weak players (`02` section 1) | floors 1-10 keep the protection for players up to 20,000 EP | **That protection goes away** (the "training cap" is not built). |
| Puzzle doors (`08` section 1) | 25 % skip gate / 25 % mini boss / 50 % chest | **Mini boss is the most common, a skip gate is rarer than 25 %, the rest is a chest.** Exact numbers still open; proposal: 55 / 10 / 35 (mini boss / skip gate / chest). The pack's limits on skip gates stay a good idea. |
| Logout or crash in an escape room (`06`, `09` section 5) | put back inside if the room is still open | **Back outside the room, and the room resets.** Proposal: with party members still inside, it goes on for them and resets when the last one is out; whoever left cannot go back in until then. |
| Djinn core | the Djinn Seal | Same. |

## Wrong facts in the pack
- **Threat Match is built** (7.27.0, `labyrinth/mega/enc/ThreatMatch.java`, game rule `animeMultiverseThreatMatch`), and so is the balance log. Slices 0 and 1 of `11_BUILD_ORDER.md` are done.
- Checked in the code and true: elites start at tier 3 (floor 401), the stairs have no goal today, `FlightGuard` exists and only Lucifero's arena uses it.

## Still the owner's call
Everything the pack marks "owner to confirm" that is not in the table above, every damage / health / drop number, and every relic change (`relic_changes.json`). Nothing in this folder has been built.

## Built

- 7.34.0: no skipping (file 02): no flying, earned stairs with four of the six goals, squads that are always there, elites from floor 1 (2.5x / 1.3x). Not built from it: three seals, floor puzzle, monster rex, elite traits, elite loot, the Dungeon Master's live monsters 8 to 4, the floor curve. See `docs/labyrinth/no_skipping.md`.
- 7.36.0: the Overstay Boss (file 04, section 4): the Juggernaut on floors 1 to 100, with the look and the numbers the owner approved ("Build it like this"). Not built from it: hunters for floors above 100, the pause in escape rooms and hidden rooms (they do not exist yet). See `docs/labyrinth/overstay.md`.
