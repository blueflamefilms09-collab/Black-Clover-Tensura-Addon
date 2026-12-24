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

## The new book model: PREVIEW, waiting for the owner's yes (nothing in the mod reads it)

Asked for by the owner on 2026-12-24: "rebuild my grimoires, in better quality, the way a grimoire would look, from Black Clover", and an animated version.

- **Made in Blender** (`bpy` 5.3): `tools/blender/grimoire_clover.py` (model, painted covers, stills), `tools/blender/grimoire_clover_anim.py` (the film). Pictures: `docs/owner/grimoires/previews/`.
- **What it is:** a slimmer book, a large raised clover / spade in a ring instead of the octagon plate, engraved corner mounts, a round spine with five bands, one clean stamped pattern per magic,
  full pages (the old runes stop half-way across the page), a torn Asta book with cracks and a broken ring.
- **Six looks drawn:** Fire, Wind four-leaf, Anti-Magic five-leaf, Water, Dark, Bone spade. The other magics each still need a pattern; heart, diamond and the special emblems still need a raised shape.
- **If yes, it is a REPLACEMENT of the look** of `GrimoireRevampPlan`; the present book stays behind a client setting, as `visual.classicGrimoires` does for the first one. Item ids and icons stay.
- **Cost:** 410 to 468 quads closed, 431 to 488 open. The mod's limit is 420 closed: trim it (inner faces of the page block and rings) before it goes in. Far owners keep the cheap classic book.
- **Not known:** how it looks in the game's own light. The film's opening, page turning, circle and sparks are a target; today's game has three opening steps and its own ring and motes. Time Magic effects stay untouched.
