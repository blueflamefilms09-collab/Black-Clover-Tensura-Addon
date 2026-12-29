# 13 The tower's NPCs: remake them with the avatar character builder

**Status (2026-12-25): done in 7.41.0.** The owner said yes to all nine ("Add all nine"). Below is the order as it was written.

**Status: not started. The owner rejected the mages that are in 7.26.0** ("terrible looking and look hideous"). They are placeholders. Do not polish them, replace them.

## What the owner asked for (2026-12-24)
1. The NPCs carry and use **the mod's own grimoires**, "not whatever basic nonsense you have for them".
2. They have **the quality of the new characters**.
3. They are made with **the character builder of the avatar creator skill** (Creator of Avatars). Not with the old look generator, not by hand from boxes, not picked from older looks.

**Who:** the eight mages (Mage A to H) **and the Tower Wizard**. The owner confirmed the wizard too ("the same thing for the actual mage, the grimoire mage himself"), so do not ask again. He keeps his design (big pointed hat, long white beard, red-brown robe, green orb: `docs/attributes/art_reference/tower_wizard_design.png`), only the quality changes. His hat floats 2 to 3 pixels above his hair today; that must be gone.

## The builder
| What | Where |
|---|---|
| The painter: one call `body(...)` per person, head pieces with `B(...)` | `docs/previews/avatar_looks/bodies/make_bodies.py`, `make_bodies2.py`, `make_bodies3.py` |
| **The quality bar, look at these first** (owner said yes to all 15) | `group1.png`, `group2.png`, `group3.png` in the same folder |
| What it stands on: fixed heads, colour ramps, checks, turnaround pictures | `npc_skin_guide/tools/` (`skin_kit.py`, `heads.py`, `skin_check.py`, `skin_render.py`) |
| The rules (CLAUDE.md rule 25) | `npc_skin_guide/00_START_HERE.md`, `01_SKINS.md` |
| The skill itself, to see how the bodies look and get recoloured in the game | `skill/CreatorOfAvatarsSkill`, `skill/avatarpath/AvatarLooks`, `client/avatarpath/AvatarCreatorScreen`, `AvatarCloneRenderer` |

Checked on 2026-12-24: the three scripts run (Python with Pillow) and give exactly the pictures in the repo, and `skin_check.py` passes on them.

## Step 1: paint, show, wait
1. New script next to the others: `make_tower_npcs.py`. Take the three scripts as the pattern. Only new outfits and head pieces, no new heads.
2. Nine different people: robes, cloaks, hats, hoods. Vary race, age, hair and build, so nobody looks like a recolour of the next. A hat or hood sits **on** the hair, with no gap from the front, side or back.
3. No book painted on or built into a body. The book is the real item (step 2).
4. Run `skin_check.py`, fix every FAIL, render front, side and back, and look at it next to `group1.png`. Worse than that means not done.
5. **Show the owner two sheets, before and after: first the wizard and Mage A to E, then F to H. Wait for a yes. Nothing goes into the mod before that.**

## Step 2: put them in (after the yes)
**Looks**
- Skins to `textures/entity/playermodel/<id>.png`, head pieces to `geo/entity/pmx_<id>.geo.json` and `textures/entity/pmx_<id>.png`, entries in `playermodel/looks_guide.json` (without `hair`).
- Mages: new ids, for example `tower_mage_a` to `tower_mage_h`. Do **not** remap the old `foundry_...` ids, dungeon people use them too. The place is `PlayerBodies.TowerVisitor.look`.
- Wizard: add `tower_wizard` to `GuideLooks` (gives `gd_tower_wizard`) and let `PlayerBodies.Wizard.look` ask `PlayerAssets.bcId("tower_wizard")`. `GuideLooksTest` counts three looks, so it has to follow.
- The old looks stay, behind the client option that exists: `bossLooks.guideNpcLooks`. Off = today's looks. Delete nothing (rules 2 and 17).

**The real grimoires**
- The item is `blackclover/GrimoireItem`: `createUnbound(GrimoireCover cover, MagicType magic, Devil devil)` with `null` for the devil. Never a vanilla book, never a book model from a look.
- Every mage has their own magic, so eight different books. Three-leaf covers; one four-leaf at most. No five-leaf, no `CanonBook`: those belong to named people.
- The drawing is there and good: `client/grimoire/GrimoireFloatClient` (book at the hip, flight to the hand, opening, bobbing, page turning, simple model from 24 blocks, nothing from 64). **It only draws for players:** `onRender` and `flip` ask `instanceof Player`. Let them take any `LivingEntity`, and check `belt` and `lightAt` too. `renderZagredBook` in the same file shows an NPC with a real book.
- Walking: the closed book hangs at the hip (`receiveHip`). Reading: it flies up, opens and turns its pages (`receive`, `flip`). `TowerMage` already sends its look and "reading" to the client, so the client can work the book out itself. **No new packet.** Build the eight stacks once, not every frame, and drop a mage's entry when the mage is gone.
- `TowerMage.WITH_BOOK` lets only three mages read. With the new looks all eight do.
- The wizard keeps the green orb and wears his own grimoire at the hip.
- Players must see no change on their own books.

**Leave as it is:** names, lines, walking, reading places, limits (`tower.mages`, never saved, gone when nobody is near), the ceremony.

## Done means
- The owner said yes to both sheets.
- Every tower NPC has a painted body of that quality and a real grimoire at the hip; reading mages hold it open in the air.
- `bossLooks.guideNpcLooks = false` brings the old looks back.
- Cost is written down (rule 11): faces per book times at most nine, simple model from 24 blocks, no packets.
- A test checks that all nine looks have their files and that the eight books differ. `gradlew test -x jar` is run. No jar (rule 27).
- `docs/wizard_tower.md` and `CHANGELOG.md` follow. The hand-over says how the looks were made (painted by script, rule 15) and what nobody saw in a game.

Until then `tower.mages = 0` in the server settings hides the mages.

**The same way for all later people of this pack** (`07_NPCS.md`: the Mystic, Tower Keeper, Moss, Pell, the thief, Sekke, Salim, Rill, Kaiser): same builder, same bar, pictures first. Whoever has a grimoire carries the real one. Rivals who fight cast its real pages (`avatar/cast/SimulatedPlayerCaster`).
