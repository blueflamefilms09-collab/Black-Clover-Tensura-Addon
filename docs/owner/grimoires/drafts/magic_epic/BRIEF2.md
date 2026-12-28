# Redo of the spells at the new level (replaces the quality part of BRIEF.md; its kit description, "own folder only" and "no git, no other agents, no paid or upload tools" still hold)
R = /home/user/Black-Clover-Tensura-Addon (READ ONLY). M = /tmp/claude-0/s/965077976365/scratchpad/magic. You write ONLY in M/work/hq_<magic>.

## Why
The owner rejected the first round: "not as high quality as the gacha follower skills", "you just rushed through them", "some look like you just threw them together", "epic looking, triple A Souls like quality, like high end Skyrim magic mods, but still with the same idea that they have from Black Clover", "use inspiration from the manga and anime", "look and designs should be unique to my own mod". He likes that figures are blocky. So: WHAT happens and HOW the character does it = Black Clover (read R/docs/owner/grimoires/MOVES_RESEARCH.md for your magic first). The drawing = ours.
You make only the 3 spells you are given. Depth, not number. A spell that is only "fine" is a failure.

## Look at these first (Read the pictures and the code, this is the measure)
- M/work/epic/EpicSlash.java and M/work/epic/EpicAnti.java: the three samples at the right level. Read them completely and take their techniques.
- M/show/sample_anti.png and M/../q/fol.jpg: a sample and the follower skills.
- R/src/main/java/com/newuniverse/nusmp/vfx/client/follower/magic/PyreOfTheLastLibrary.java, SwordRain.java, WhiteHunt.java; R/docs/owner/art/follower_rework/STANDARD.md section 5.

## What makes the level
1. One huge clear shape that you recognise in a black silhouette, and that belongs to this spell alone.
2. At least 4 layers: a solid heart, a burning or torn edge (thin bright rim, then colour, then dark), something dragged behind or around it that frays (FLAME, LICK, SMOKE textures moving on their own), and loose pieces with weight (sparks as streaks, splinters, drops, dust from the ground).
3. Three moments: gather (things are pulled in, the world waits), the act (fast, one direction, force), the collapse (it breaks into its own pieces, falls, burns out). Nothing simply fades. Ease in and out, never linear.
4. 3 to 5 steps of colour from near-white to near-black. White only as a thin thread. No big flat areas, no plain see-through balls or tubes, no even rows of the same thing, no stars or snowflakes where there should be bolts.
5. It touches the world: dust or spray thrown aside, a scar or glow on the ground, light on the hit.
6. Known traps: the FLAME sprite as a single billboard looks like a square, use ribbons and nets; additive layers over black turn it grey, keep the glow outside the black; ribbons that wiggle too much look like wire or spiders; anything cut straight at the ground, fade it above y=0 of the ground; tongues with even spacing look like feathers.
7. The caster must stay visible, and in first person the middle of the view must stay free after the first moment.
8. At most 2300 faces. Use m.some(many, few) for loose pieces.
9. Creatures, weapons and armour pieces are Minecraft-like box models with pixel textures (PaintFigure, models made with models.py as in M/work/antimagic/models.py and its tex folder; older draft models you may take over: M/work/<magic>). Magic on and round them is painted light as above. No boxes for the magic itself.
10. Take the ticks, length and size from what the server sends today (M/work/<magic>/wiring.md, BRIEF.md). A longer gather or tail in the drawing is fine, the hit stays where it is.

## Tools
Class: `final class Hq<Magic> extends MagicArt` with `pages()`, `cast`, `zone`, `burst` (see EpicSlash). cast: from the hand 0,0,0 along +x to len, ground at y about -1.5; zone: on the ground, middle 0,0,0; worn spells: zone with -Dat=0, the body in the film is a Minecraft body looking along +x: legs y 0 to .75, chest .75 to 1.5 (half width .25), head 1.5 to 2, shoulders at z +-.37 y 1.42, arms .72 long.
`bash M/spell.sh hq_<magic> Hq<Magic> <page> "<options>" "0:1:1:a;0:3:1:a" still 1,4,8,12,16,24 M/work/hq_<magic>/<page>.png` gives first person (upper row) and third person (lower row); options are explained in the script. Then the film: `... "0:1:1:<Spell name>  -  first person;0:3:1:<Spell name>  -  third person;0:3:0.4:Slow motion" M/work/hq_<magic>/<page>.mp4`.
Work spell by spell. For each: draw, film stills, READ the picture, write down the three worst things about it honestly, fix them, again; at least 5 rounds. Compare with the samples each time: would the owner put it next to the Black Slash? Then the film.
Report at the end in plain words: per spell what one sees, faces at most, what is still weak, and the paths of the films.
