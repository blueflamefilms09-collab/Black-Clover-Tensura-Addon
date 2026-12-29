# Hub NPCs and every future character: rebuilt with the NPC skin guide (plan, 2026-12-23)

**Owner's rule (23 Dec 2026):** the hub / lobby has too many NPCs that do not match. They are redesigned with `npc_skin_guide/`, and **that guide is the requirement for every new NPC, character, boss skin or player-shaped skin, no exceptions.** (Written into `CLAUDE.md`, rule 25.)

## What exists (counts from the repo)
- Hub NPC machinery: `elite/hub/*` (quest givers, merchants), `arc/hub/*` (the friendly arc characters stand in the Hub when the story brought them), `arc/npc/*` (Genos, Black Bulls ...). Arc characters are data records (`ArcRoster`); many use the default NPC model tinted by colours.
- `docs/owner/skin_check_report.md`: 442 skins checked with `npc_skin_guide/tools/skin_check.py`; almost all show FAILs (too many colours, hat layer empty, no readable eyes). Approved looks: the guide's own Asta, Noelle and Charlotte.
- Exact number of Hub NPCs standing today: **unknown** (not played); `arc/hub/ArcHubNpcs` decides from the roster and the story state.

## How it will be done (nothing is wired before the owner says yes)
1. List every NPC that can stand in the Hub or the Chronicle (script over the roster; I report the number).
2. Order: the ones a new player meets first (Genos, the quest giver, the merchant, the Tower Wizard, the first Black Clover characters).
3. Per group of **6**: paint with `tools/skin_kit.py` (the six fixed heads), run `skin_check.py` and fix every FAIL, render front, side and back, look at it, show **before and after**.
4. Owner says yes -> wire it, the old skin stays behind a setting (rule 25).
5. Each NPC keeps its own armour, weapon and skills (rule 18), no two alike.

## Cost
Mostly my usage (about one group of 6 per hour of work). No server or network cost: skins are textures. I will not start without the owner's yes on starting the first group (rule 22).

## Decisions
1. Start with the first six: Genos, the quest giver, the merchant, the Tower Wizard, plus two of your choice?
2. Keep the old looks behind a setting (default new), as rule 25 says?
