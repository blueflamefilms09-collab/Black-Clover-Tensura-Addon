# Skill audit (2026-12-22): what to remove, redo or finish

Method: read the skill registry (`NUSkills`, `SkillEvolution`, `DbSkills`, `BeastSkills`, the party table, `LegacySkills`), the skill classes, the lang file and the icon folders. Nothing was run in a game, so "does it work" is NOT judged here; this list is about design, duplication and unfinished work. **Nothing is removed. Every item below needs the owner's yes** (rule 17). Black Clover, Beast Will, Djinn and relic content is never proposed for removal, only for "redo / finish" and only if the owner says so.

105 skills are registered directly. Plus: one grimoire skill per magic type, the Grimoire Books, the Time pages, Dragon Ball and Beast Will pairs (own tables) and about 300 inert legacy ids that exist only so old saves load (keep forever).

## A. Already folded or doing nothing on their own (proposal: hide from obtaining, keep the id)
| Skill id | Why |
|---|---|
| `shishou` | Folded into the Shinso System on 6.24.1; already not handed out. |
| `spirit_card`, `hawk_eye` | Carried into the Summoner; they do nothing while the Summoner rework setting is on. |
| `devils_footprints` | Folded into Hell Walker by the Shinra rework. |
| `hell_conqueror` | While `shinraRework` is on, Hell Walker evolves to Adolla Burst instead, so this ultimate is not reachable by evolution. |
| `forge_anvil` | Only half of the Sage-Forge Hammer; "does nothing alone". Fine as a part, not a skill to list. |
| `grimoire_magic` | Legacy generic grimoire skill; the per-magic grimoire skills replace it. |

## B. Needs a decision: redo or finish
1. **The 31 "party" skills** (Limit Break → Sword Saint → Heavenly Rider Emperor, Full Might → Berserk Axe → Annihilation Emperor, Small Meteor → Great Mage → Magic Emperor, Drops of God → Saint → Holy Emperor, and so on, 11 chains). They are all generated from one shared class and one table (`PartyHeroSkill`, `PartyTable`); each is the same 351-line template with different numbers. They have no learn advancement. They look like the unfinished kind: ask whether each chain should get its own hand-made moves (like Shinso) or stay as a template.
2. **`lord_of_the_twin_rings`**: the name is a placeholder (the chakram sin is unnamed in canon). Needs a real name or a different weapon.
3. **Follower skills**: only the Wavecaller Adept has skills (`wave_lash`, `pearl_ward`, `tidecallers_dominion`). The other 15 gacha followers have none, and Sworn-trust ultimates are not built (already on your "to finish" list).
4. **`the_almighty`, `the_visionary`**: "admin/event rewards" only, with no normal way to get them. Keep as event rewards, or give them a path?
5. **No visible way to obtain** (found only in their own class, docs and tool lists, not in a shop, drop or evolution in the code I searched): `hati`, `airiel`, `beast_god_fist`, `liaris_freese`. They may be granted by a table I did not read (scroll pools are data-driven). Needs a check in game or by the owner, not a removal.
6. **Uniques with no Ultimate**: the four DanMachi gods (`hestia`, `freya`, `hephaestus`, `loki`) and the chanted magics (`wynn_fimbulvetr`, `rea_laevateinn`, `arcs_ray`, `futsunomitama`, `uchide_no_kozuchi`). Is that intended, or should they evolve?
7. **Never finished at the time of writing** (from your own lists): Sworn trust ultimates; boss mechanics per character; System Lady stages 2 to 5; the "one magic for two players" grimoire lock.

## C. Looks fine from the code (not judged in a game)
Summoner → Lord of Summons, Argonaut → Hero's Argonaut, Unbreakable Will → Immortal Will, Book Maker → All Fiction, Unlimited Gacha → Ultimate, Shinso System → System Lady, Devil skills, Forge Lord, Silver Tongue, Creator of Avatars (slices 1 and 2), the Dragon Ball and Beast Will tables, Veldanava (Sandalphon, Israfil, Jibril, Solomon, Hercules; their icons are in `textures/skill/veldanava/`).

## Not checked
- Whether any skill's effect actually works in a game.
- Scroll, shop and loot pools in data files (obtainability in item B5 is a guess from code).
- The Grimoire Books and per-magic grimoire skills one by one (only the registry shape).
