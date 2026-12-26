# 07 The people

**Owner, 2026-12-24: make them with the character builder of the avatar creator skill, and give them the mod's real grimoires. How: `13_TOWER_NPCS.md`.**

Rules 18 and 25: every skin goes through `npc_skin_guide/` (64x64, five-shade ramps, one of the six fixed heads, `skin_check.py`, picture from front, side and back). **Show the owner groups of six and wait for a yes before wiring.** Nothing was painted for this pack. First dialogue lines are in `data/dialogue/`, in the mod's own format.

## New people

| Who | From | Look | Head to start from | Weapon | Skills |
|---|---|---|---|---|---|
| **The Mystic of the Multiversal Realms** | the owner's idea | see below | shizu | Astrolabe Crook | see below |
| **Tower Keeper** | invented; stands where Drouot stands in the anime (old, white beard, wizard hat, calm: Drouot page). Not Drouot himself, he keeps the tower in Hage | grey robe, ring of keys, long eyebrows | folgen | broom he sweeps with | none |
| **Moss** | invented | green apron, dust in the hair | asta | feather duster | none |
| **Pell** | invented | plain brown shirt, an empty book strap on the belt | hinata | none | none |
| **Grimoire Thief** | invented, after the canon theft | dark coat, half mask, chains on the sleeve | asta | short chain | Chain Pull, Chain Snare (1 s), Smoke Step |
| **Sekke Bronzazza** | canon | blond hair combed back under a black hairband, magenta coat with black stripes on the forearms, grey vest, white trousers, high black boots, grimoire pouch on the left | folgen | his grimoire | real pages of the bronze book, one cheap trick when low |
| **Salim Hapshass** | canon | long blond ponytail, fringe to the left, thin brows, green eyes, white shawl, small earrings | folgen | his grimoire | real pages of the lightning book |
| **Rill Boismortier** | canon captain | messy spiky aqua hair, long white open coat with big turquoise diamonds, dark blue vest and short trousers, bronze belt | hinata | none | sits on the stand |
| **Kaiser Granvorka** | canon captain | tall older man, pale green hair in curls that stand out like wings at the temples, pale green handlebar moustache | folgen | none | sits on the stand |

The looks of the four canon people are from their English Fandom pages.
In the anime the Purple Orca captain on exam day was Gueldre Poizot. The mod uses Kaiser, who came after him (`SquadStyle`).

That is 9 skins: two groups (Mystic, Keeper, Moss, Pell, Thief / Sekke, Salim, Rill, Kaiser). About 4 to 6 KB each.
The two invented rivals of version 1 (Bram, Ilse) are gone. The owner wants people from the anime.
The rivals Klaus, Leopold, Magna, Luck and Yuno and seven captains reuse the looks the mod has. The Tower Wizard keeps his design but is remade (`13_TOWER_NPCS.md`).

## Where they stand now
Great hall: Tower Wizard, Moss, Pell, and the Tower Keeper at the gate. Star room: the Mystic. Balcony of the coliseum: the nine captains.
The Mystic talks a bit differently to somebody with a devil: "I wondered when you would bring your friend." New lines are in `data/dialogue/mystic.json` under `devil`. **They are never shown to a player without a contract.**

## The Mystic, in detail (proposal)
- **Who:** nobody knows how old, from which realm, man or woman. "They". Calm, a bit funny, never cruel. Talks as if they saw you yesterday in another world.
- **Skin:** midnight blue robe, inside of the sleeves full of tiny stars, brass seams that form a clover on the back. Hood down, silver hair. One eye green, one gold.
- **Armour (Blockbench, 128x128, 30 to 50 cubes):** a brass half-ring behind the shoulders like a broken astrolabe. Five small lamps hang on it. Four are lit, one is dark. The dark one is never explained.
- **Weapon:** *Astrolabe Crook*, a staff with a turning ring, Blockbench, about 24 cubes. Not a drop. If it ever becomes an item it needs engravings (rule 6) and a Better Combat file (rule 13).
- **Skills (only shown, the Mystic does not fight):** *Realm Step* (is suddenly on the other side of the room), *Leaf Rain* (your leaves fly around you when a mark grows), *Five Mirrors* (shows you five versions of yourself during a task talk).
- Cannot be hurt. Hit them: they are already standing behind you.

## How they fight
Thief: existing AI (`SoulsMove`), GRUNT, 80 health scaled by the mod's usual rule.
Exam rivals: they cast real grimoire pages with the Avatar caster, see 04. A strong page has a warning of at least 0.6 s (the grimoire opens, the page glows). A duel should take 1 to 3 minutes.

## The old names in the talk
Asta, Noelle, Finral and Yami stand in the Hub from the start. Add one line each: "Did you get your letter yet?" Append to their files, change no old line.
