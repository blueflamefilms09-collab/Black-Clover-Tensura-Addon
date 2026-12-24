# Grimoire lane notes (branch claude/lane-grimoires)

## Plan (owner said yes to the safe way)
One "Grimoire" skill as a face over the old books. The books stay learned and keep pages, unlock bits, mastery and cooldowns: no save is converted.
Rejected: a true merge into one skill (every save converted, a second conversion to switch back).

## Slice 1: the one skill
- **NEW:** skill `anime_multiverse:grimoire` (`grimoireone/`), EXTRA type (a Unique one could be refused to a second player), free to learn. Modes = the open book's pages, plus "Next Book" with two or more books. Taking a grimoire in hand opens it.
- **NEW:** server setting `grimoire.oneSkill` (`nusmp/nusmp-grimoire-server.toml`, default true). false = the skill is taken away and every book is listed again.
- **REPLACED:** nothing removed. The books and `page_*` skills are left out of Tensura's skill list (client mixin) and the hub's Skills tab while the player has the Grimoire skill. Key slots already bound to a book still work and still show.
- **KEPT:** every old skill id, character spell sets, Ultimates, commands, quests, advancements.
- **Admin:** the setting above; `/skilltest` covers the new skill; self-test `grimoire.one`.
- **Cost:** per player one lookup every 5 ticks and a walk over the grimoire ids once a second; no new packets (normal skill sync), no rendering.

## Not done / not checked
- Nothing seen in a game: the list hiding (mixin) is the main risk. If Tensura changes that method the mixin silently does nothing and the books show again.
- The floating grimoire's page flip with the new skill is not checked.
- Icon is a placeholder (the Forbidden grimoire icon). No advancement.
- A key set to Grimoire page N casts a different spell after Next Book.
- The Codex still lists each book's pages (that is wanted for now).

## Slice 2: the clover grimoires (the generator upgraded)

Asked for by the owner on 2026-12-24: keep the page turning and the smooth opening and closing of the film, give every style its own book, and "upgrade the current grimoire generator" of the mod with it.

- **NEW:** every one of the 105 magics has its own book: one of nine shapes (bound, tall, torn, silk, cord, bone, plate, crystal, bark), its own leather, engraved cover, spine, handwriting, page picture and
  spell circle. Named owners who share a magic have their own sheets (Mereoleona, Leopold, Magna, Langris, Karna, Floga, Gadjah, Lolopechka). Fusion books carry both parents' covers, cut diagonally.
  All 14 covers have a raised emblem.
- **NEW:** smooth opening and closing, six pages turning when the book opens, three on a change of spell, a circle and the magic's signs round the book, a flash on a cast.
- **NEW:** client setting `visual.cloverGrimoires` in `nusmp/nusmp-grimoire-client.toml` (default true). false = the book of before, exactly. `visual.classicGrimoires` still wins over both.
- **REPLACED (look only, behind that setting):** the one-shape revamp book, its three opening steps, rune ring and halo, for grimoires.
- **KEPT:** the revamp and classic books and their code, item ids, inventory of magics and colours, cast bursts and flutter motes, Julius's drum, the two codexes, the cheap classic copy for owners 24 to 64 blocks away,
  all Time Magic effects. While a picture is still being painted the book of before is shown for a moment.
- **Removed:** only this lane's own film tool `tools/blender/grimoire_clover_anim.py` (never part of the mod); `tools/grimoire_revamp/preview_clover.py` replaces it.
- **Made in Blender** (`bpy` 5.3): shapes `tools/blender/grimoire_clover.py`. The cover sheets are drawn by a script, `tools/blender/grimoire_designs.py`. Pictures come from the mod's own Java
  (`tools/grimoire_revamp/DumpClover.java` + `preview_clover.py`), in `docs/owner/grimoires/previews/`.
- **Cost, worst case:** at most 700 quads per open book within 24 blocks; nothing over the network, no server work, no entities. Painting a look takes about 10 ms, one at a time, on a background thread.
  At most 128 looks are kept (0.44 MB of video memory each, 56 MB if all are in use). Jar: about 1.2 MB before compression.
- **Admin:** `/multiverse grimoire canon <player> <book>` for the named books; any other look with
  `/give @s anime_multiverse:grimoire[custom_data={Cover:"SPADE",Magic:"ICE"}]` (add `Fusion:"ICE:FLAME"` for a fused one).
- **Tests:** `CloverGrimoireTest`.
- **Seen in the real game client** (software drawing, on GitHub): hip, opening, page turning, open from both sides, own view, closing, in the hand and in the inventory, day and night; pictures
  `docs/previews/ingame/system_grim_*.jpg`. To repeat it: a commit with `[clientshot] [shot-grimoires]` (`client/debug/GrimoireShots.java`, CI only).
- **The shimmer of rare books** (four-leaf, forbidden) stays in the inventory and in the hand; the book at the hip and the summoned one are drawn without it, because it tinted black and green covers purple.
- **Not checked:** shader packs, a frame-rate measurement with many players, sitting / swimming / flying poses.
