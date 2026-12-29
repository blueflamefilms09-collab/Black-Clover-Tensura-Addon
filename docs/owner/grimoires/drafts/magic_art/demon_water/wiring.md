# Wiring (nothing here is done; no damage, timing or text was changed)
Class HqDemonWater, all 16 pages. No figures: the serpents are built from the water itself in the drawing code. Pictures: tex/magic_kit_draft.png (models.py). Keep the sheet whole and unfiltered (nearest).

How the water is made: one surface drawn twice. Below, a dark mirror (128 x 128: sky at the edge, nothing in the middle) looked up for every corner from the way it leans to the eye; over it a running net of foam. The big ball of the hydra and the shell of the ward are only the net, so one sees the caster through them.

- **hydra_of_darkneros**: the necks stand between the directions the bolts start from (half a step turned, so none stands in the middle of the caster's view); five are drawn, the server sends 3 to 5. Each sinks when its bolt leaves (tick 6, 10, 14, ...). The ball is not drawn for the caster's own eyes.
- **black_deluge**: water hangs 7 blocks over the ground; under a low roof it stands inside the ceiling (picture only).
- **drowning_grasp / drowned_chains**: stay where the foe stood when hit; both foes are held, so they do not walk out of it.
- **depth_pressure**: rings close for 6 ticks, then it bursts (blow 6). The damage is at 0.
- **abyssal_ward**: follows the caster, does not turn with the body; the caster sees only low water.
- **ultimate_demonwater**: `+front~s:272`: the river runs across the field 9.5 blocks ahead, grows from tick 0 to 150, backs with thorns swim in it; 181 it leaves its bed both ways, three serpents rise and strike at about 194, 206 and 218; drained by 268.
- blow(): hydra 1, pressure 6, ultimate 181.

## Sources
Card demon_water in magic_cards/A.md and the repo wiki copy (.github/wiki/spell_hydra_of_darkneros.txt, demon_water_magic.txt): a great sphere of water round the user, several large eyeless, spiked serpents with sharp teeth from its surface. All other pages are the mod's own and use the same water. The exact shade of the water is the mod's choice.

## Seen in still pictures only
Movement, sound and feel in the game were not seen.
