# Compass Magic: 16 pages drawn (ultimate_compass skipped)

Rows: `rows.txt`. Drawing: `CompassSpells.java` (art name `compass`, `@ compass <compass book id>` in spell_arts.txt, plus its line in `MagicArts.ALL`).

## Figures and pictures
- 12 figures made in Blender from `models.py` (`bash build.sh`): compass_dial, compass_mini, compass_needle, compass_lance, compass_magnet, compass_lodestone, compass_bits, compass_letters,
  compass_map, compass_dividers, compass_star, compass_pin. Ship them to `assets/anime_multiverse/paint_figures/`.
- One baked sheet: `tex/magic_kit_draft.png` (the figures' texture, `NAMES.length - 1` in the class; give it its real kit slot when wiring). No Blockbench model.

## Needs code
- CompassKit's 3D props (compass, seals, route, turn disc) from `compass3d` still draw over these drawings: hide them for tagged casts, or the owner keeps them and sees two compasses.
- needle_flick: the trail is sent at the full 38 blocks, so the drawn needle flies on past a target the bolt stopped at; the server would have to send the hit distance.
- needle_flick, cardinal_volley: the impact drawing should follow the struck entity (it stands where the bolt ended).
- lodestone_snare: the snare does not follow a target that is moved while bound.
- another_atlas and willful_compass guard: nothing ends the drawing early if the target or caster dies (the old effects do not either).

## Sources
- `.github/wiki/compass_magic.txt` (repo copy of the English wiki): compasses redirect spells and make attacks lock on like magnetic north; Useless North, Willful Compass, Another Atlas.
- Search summaries of anibase.net (Willful Compass: turns enemy attacks another way). English and Japanese searches gave nothing more on Useless North or Another Atlas.
- `CompassFlow.java` (approved look), `CompassBook.java` javadoc and code.
- compass_rose and the 12 pages of `pages15/Batch6.java` are the mod's own (docs/magic/pages15_batch6.md); drawn from their code.

## Not happy with
- From straight behind at 8 blocks and more, the flat hit marks (useless_north lock, small compass_rose, cardinal_volley cross) are mostly hidden by the caster's own body in the test view.
- Single needles (another_atlas, compass_rose) are small in the last third of a flight seen from the caster.
- declination_wave reads thinner from behind than from the side.
- What is turned at the cast stays turned: true_heading's arrows, Useless North's compasses and the atlas at the shoulder keep the cast's bearing when the player turns.
- willful_compass tells guard from bent shot by duration (over 60 ticks = guard), both arrive as burst.
- Not seen in the real client: first person view, movement, the near-eye fade.
