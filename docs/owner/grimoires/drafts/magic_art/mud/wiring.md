# Mud Magic wiring (class MudSpells; page rows are in rows.txt)

## Figures and pictures
* Models (Blender, models.py): mud_ball, mud_bits (clod, stone, turf, brick, log, cattails), mud_hand, mud_man, mud_plate, mud_wall, mud_cuff, mud_spike. Files in assets/anime_multiverse/paint_figures/.
* Picture: tex/magic_kit_draft.png (model bake in the top rows, four 64x64 mud tiles in the bottom row: wet, pale skin, cracked crust, froth).
* Most faces at once: domain zone about 1930, quagmire 2240, bolt burst 1460; repeated strike (barrage) about 630.

## Rows that need a note
* The book's cast circle is MUD_FX2 (22 ticks, on the caster). On pages whose row maps MUD_FX2 it arrives in MudSpells.zone, which draws a small ring of mud for any zone of exactly 22 ticks. If castCircle changes its length, change that 22.
* mud_wall: MUD_FX2 is hidden (ring and cast circle). The wall itself is drawn from MUD_FX3 (front, 160 ticks, over the real blocks); the shove is one effect more (+front, 24 ticks).
* mud_armor: `!` draws only the first MUD_FX2 (the cast circle, on the caster) as the armour for 240 ticks and hides the second.

## Needs code
* mud_spout: with a foe near the aim only the props erupt and send MUD_FX3 without the page's tag, so those keep the old look. Tag the prop's eruption burst with mud_spout (burst*2, 32 ticks).
* mud_golem: the golem prop's slam and end bursts are untagged (old look).
* mud_shackle and grasping_mud: the drawing stays where the foe was; following it needs the target's entity id.

## Sources
* .github/wiki has no mud page. blackclover.fandom.com "Mud Magic" answered 402, so only search summaries of it were used (Mud Man figure, Flash Bog restraint). The Japanese search found nothing on mud spells.
* All 15 pages are the mod's own spells: drawn from their descriptions and code.

## Not happy with
* attribute_cut: from straight behind it reads as a dark heap; the curl shows from the side.
* attribute_field cast: two thin hoses, the weakest of the casts.
* mud_shackle: small at 10 blocks and mostly behind the foe.
* mud_golem and the domain's mud man read well from the front, less from the side.
* The liquid ropes and globs are smooth tubes with a pixel skin, smoother than the block pieces.

## This round
The earlier drawings are kept unchanged; class renamed to HqMud. New: ultimate_mud: the field turns to bog, great hands and two mud giants rise, and at about 180 a ring of mud columns drags everything down. One 8-tick darkening at the strike. Earlier counts in the notes above (pages, 'all but the ultimate') are from before.
