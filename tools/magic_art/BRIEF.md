# One drawing for every spell of a magic (Minecraft mod, Black Clover magics)
Repo R = /home/user/Black-Clover-Tensura-Addon (READ ONLY for you). Your folder: M/work/<folder>, M = /tmp/claude-0/s/965077976365/scratchpad/magic. You write ONLY in your folder. No git, no push, no edits in R, no other agents, no paid or upload tools.

## What the owner wants (his words, shortened)
- "All the spells should have their own look... the new upgraded VFX style, but it also needs to make sense for that spell", from its name and its full description online. Not "just colours".
- Objects, creatures and figures look like they are FROM MINECRAFT (blocky, pixel textures). The magic itself (fire, water, light, wind...) looks like Black Clover with the weight of a triple-A / Souls-like game: a wind-up, a strong readable silhouette, a hit with force, a fade. Bigger and clearer beats fussy and thin.
- Stay close to how the spell looks in the anime, but as our OWN design: never trace or copy a picture, never save reference pictures into R.
- He disliked: flat PNG-looking sprites, basic particles, things that hide the caster, thin faint lines, blobs you cannot recognise, two spells that look the same.

## Steps
1. Read your spell list (M/l_<magic>.txt: id | name | what it does | code file:line under src/main/java/com/newuniverse/nusmp/book/). Open that code for each spell and note what it REALLY sends: which effect, from where to where, how long (ticks), what size, and when it hurts. Your drawing must fit those numbers (damage and timing never change). ElementBook.java has the shared casts (bolt, volley, cone, nova, field, line, dash, bind, empower, healAllies).
2. Look up each canon spell: WebSearch (load it with ToolSearch "select:WebSearch"), English Black Clover wiki first, Japanese wiki if that is blocked or thin. Search only with public spell and character names; never mention this mod, its owner or any email. Spells marked original in R/docs/magic/pages15_batch*.md need no search: design from name and description.
3. Decide per spell, one line each: the thing you see, the movement, the hit. No two alike.
4. Write <Magic>Spells.java (one class extending MagicArt, package com.newuniverse.nusmp.vfx.client.flow). Copy the shape of M/work/sample/SampleSpells.java. A spell may draw cast, zone and burst, or only the parts it sends; return false for a part it does not draw.
5. Write <magic>.sheet: one line for each part you draw: `page part dur size len [tint hex]` (cast: len = blocks to the target; zone and burst: len = how far the caster stands from the middle, 0 = round himself).
6. `bash M/draw.sh <folder>` (seconds) -> sheet.jpg; `bash M/draw.sh <folder> page1,page2` -> some.jpg for a closer look. READ THE PICTURE and be hard on it: can you tell which spell it is without the label? Does it read from behind the caster (first three pictures) and from the side? Is it large enough? Then fix it. At least three rounds of looking and fixing.
7. Write wiring.md: a row for each spell: id | every effect the server sends today (shape name, from -> to, ticks, power, colour, delay) | which part of your drawing takes its place (cast/zone/burst) and which old effects should be hidden | what the server would have to send in addition, if anything | source (wiki page name, or "original").

## The drawing kit (package vfx/client/flow and vfx/client/follower/MagicMesh; read them, reuse them)
- MagicMesh m: ribbon/blade (points with m.point), turned (lathe body), net (m.node), shell/orb/globe, light, halo, wave, shard, billow, sprite, streak, sigil, sign. Helpers clamp, smooth, ease, span, rnd, frac, mix, blend, alpha.
- FlowSolids (chain links, crystal, metal, arc = lightning, rock, box, hoop, lathe, sparks, ripple, swirl), FlowParts (stem, thorn, star, bolt, tongue = flame, stone), FlowWet (glob, rope, crown = liquid), FlowSoft (puff, tube, ghost, lump, heap = smoke, fire balls). The approved look of your magic, if it has one: R/src/main/java/com/newuniverse/nusmp/vfx/client/flow/<Magic>Flow.java: keep its materials and colours. PaintGrand.java and PaintLegends.java show the approved quality for big spells; read one of them first.
- Figures and objects (lion, dragon, sword, hand, animal, building, weapon) are modelled in Blender: write models.py in your folder:
  `import sys; sys.path.insert(0,'/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *; model('name'); b=bone('body',-1,0,0,0); box(b,x,y,z,w,h,d,'gold',art='plate'); ... finish(sys.argv[1],'magic_kit_draft',512)`
  Add your own colour ramps with R['myramp']=np.array([...],float) (dark to light, 5 or 6 rgb rows). Run: `/tmp/claude-0/s/965077976365/scratchpad/bv/bin/python -W ignore models.py out`, then copy out/*.txt to assets/anime_multiverse/paint_figures/ and out/magic_kit_draft.png to tex/ in your folder. Names of your models start with your magic (fire_lion). At most 16 joints. Keep a figure under 700 faces, 350 if several are shown.
  In Java: `new PaintFigure("fire_lion", KIT)` with KIT = NAMES.length - 1; PaintFigure.rest(); bend(joint, x, y, z); figure.draw(m, x, y, z, blocksPerUnit, yaw, tip, -99, 99, .1f, 0xFFFFFFFF). Its front is +z; yaw PI/2 looks along +x.
- One picture of your own, see-through or glowing (NAMES.length - 2): tex/magic_own_draft.png, painted by a script you keep in the folder. Only if you really need it.

## Hard limits
- At most 2300 faces at once for one drawing (the tool prints it), 1200 for something sent several times at once (volleys, repeated hits). Use m.some(n, least) for counts so far-away copies get cheaper.
- No `new`, no arrays, lists, strings or lambdas made while drawing; only static final buffers. No Minecraft classes.
- First person matters: nothing large within 1.5 blocks of 0,0,0 in a cast; zones and bursts round the caster keep the eyes free (low, or a ring).
- Large additive lights wash out by day: give shapes a dark or saturated body and only a small bright core.
- A drawing must begin at t = 0 (something visible by tick 2) and be gone at t = dur.
- Code style: compact, a short plain comment for each spell method, no AI or model names anywhere.

## Report back (short)
Files; how many spells done and which are left; for each spell one line (what you see); the weak ones, honestly; sources (page names); anything in the server code that looked wrong.

## What the first eight magics taught us (check these before you call a spell done)
- From straight behind the caster, a thing that flies along the look line hides behind his body. Give every cast something that shows AROUND him: a start flash or ring wider than 2 blocks, a broad trail, a projectile at least 1.2 blocks wide, wings or arms that reach out sideways, or a path that begins at one side of the shoulder. The second picture of a row must already tell which spell it is.
- Hits looked small at 10 blocks: a hit fills at least the size the server hurts, and rises above the target's head.
- Round smooth balls look cheap: facet them or give them an inner structure. Flat single-colour bars look unfinished.
- Two spells of one book with the same crown, ring or star at the hit count as the same look: change one.
- Read docs/magic and the code for the real size; do not draw far wider than what is hurt.

## The rows (write `work/<folder>/rows.txt`, tested; it replaces the table in wiring.md)
One line for each page: which of the effects the page sends today is drawn as your spell. Read the page's code and list EVERY VfxShape it sends (not `castCircle`), also those of its helpers.

    exploding_fireball +cast@16:10
    calderos FLAMEFX_ZONE=hide FLAMEFX_BURST=hide +zone@18*2.5:40
    leo_rugiens FLAMEFX_CAST=cast:34 FLAMEFX_BURST=burst

* `SHAPE=cast|zone|burst|front|frontburst|hide`, then `*number` = times the power the server sends, `:ticks` = another length, `!` = only the first of the cast is drawn, the rest is hidden (several bolts, five pillars, a
  field that repeats). `front` = a zone turned so that +x is where the caster looks, `frontburst` the same for a burst.
* `+cast@blocks*power:ticks` = one effect more, sent when the page is cast: a cast flies that far from the eye (it stops at a wall), `+zone@..`, `+front@..`, `+burst@..` stand where the caster looks, at most that far
  away; without `@` it follows the caster. Use it only if the page sends nothing that could carry the drawing; at most two for a page.
* Everything else (a figure that has to follow a target, an effect on the hit of an entity) goes in wiring.md under "needs code", one line each.
* wiring.md is short now: figures and pictures used, "needs code", sources, what you are not happy with.
