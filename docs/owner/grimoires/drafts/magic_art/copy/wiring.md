# Copy Magic (CopySpells): wiring notes. The table is rows.txt.

Figures (Blender, models.py, sheet magic_kit_draft.png 512): copy_double (6 joints, 127 faces, up to 7 shown), copy_sword, copy_arrow, copy_fist, copy_hand (2 joints).
No own see-through picture. The open book and the flying writing are the approved ImitationFlow code, copied (its methods are private).
The server's damage, timing, effects and counts are unchanged; only what is drawn for them.

## Needs code
- echo_bolt: Tensura's SPATIAL_ARROW projectile still shows its own model; the drawing flies beside it and ignores a hit on an entity (it flies to the block looked at, 24 at most). A hit event would let the three arrows stick in the foe.
- mimic_volley: the drawing closes on the first bolt's target only; bolts homing on other foes show only their own shatter.
- imitated_fetters, delayed_echo: the binding and the echo fist stand where the foe was at cast time; a moving foe needs an effect that follows it.
- reflection_double: the double stands still and is only a picture; drawing it in the caster's own skin needs a render hook.
- copy: the copied page draws its own effects as before.

## Sources
English wiki "Imitation Magic" (.github/wiki/imitation_magic.txt): attribute description only, no spell pages. All pages here are original: designed from the page description and the code.

## Not happy with
- From straight behind, hits 10+ blocks away are partly covered by the caster (echo_bolt, delayed_echo, mimic_volley, imitated_fetters).
- hall_of_echoes: from behind the arches hide much of the cuts inside.
- chorus_of_copies uses 2058 faces at once (limit 2300), sent once.
- imitated_fetters thread-thin in the last part of its flight at long range.
