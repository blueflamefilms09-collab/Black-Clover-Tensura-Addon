# Needs code / to check in the game
- rows.txt is written after the brief's form, not tried out.
- bubble_refresher: the shell is drawn for 160 ticks at the server's radius 4, hinge behind on the caster's right (front). The caster stands in it up to the knees.
- great_bubble: the server sends BUBBLE_FX2 also for every caught foe (small, radius 1.2 and up). They would each get a small great bubble inside the big one; that costs up to 6 times 900 faces, so hide the small ones or draw one single bubble there. The same with the small bursts (power .8).
- great_bubble: the bubble lifts off the ground from tick 9 to 21; the foes float by the server's own levitation, check that they stay inside. The film's foe does not float.
- ultimate_bubble: drawn for the server's own numbers: wind-up 160 ticks at radius 15, burst 60 ticks at power 4.5 (drawn radius = power x 10/3), echoes BUBBLE_FX2 for 40 ticks at power 7 (told from the wind-up by their length, 45 ticks or less). The wind-up is sent again every 40 ticks for at most 80; the drawing wants ONE run of 160.
- ultimate_bubble: the burst is sent at ground height, the drawing takes a burst's ground as 1 below its middle: check the height, else it lies a block too deep.
- The blows come at 0, 10 and 20 ticks after the release; the vault tears at 22.
- All closed spaces are the finished dome (Dome.glass), recoloured, with the soap film drawn just inside it.
- The scallop is drawn in code (its shape is a formula), painted sheet tex/magic_kit_draft.png. It is not a Blender model.
