# Water Magic, high quality pages (HqWater)
Figures made in Blender (models.py): water_dragon 467 faces, water_fin 22, water_valkyrie 625, water_lance 131. Torn pieces and the running water are painted by cards.py. Pictures: tex/magic_kit_draft.png (figures and pieces), tex/magic_own_draft.png (running water). Rows: rows.txt (not tested by a tool here). WaterFilm.java and WaterStage.java are only for the films: do not copy them into the mod.

## Needs code
- roar: `cast` ends with the flight, the crash comes from the server's own burst at the hit. The dragon's drawing goes straight to the first aim point; the real shot homes, so on a moving target head and hit can lie apart.
- roar: the cast needs about 5 ticks after the hit for the dragon to break up; if the game stops drawing at the flight's end, send the flight time + 5.
- sea_dragons_nest: the server sends nothing when it swallows a shot. HqWater.prey (angle, height angle, tick) shows it in the film; a small packet with the place would do it in the game.
- valkyrie_dress: HqWater.armR / armL / hand are static and only fed by the film. In the game the arm pieces must take the limb's angles of the player who is drawn, best as a worn layer of the player model; the zone must follow the player and turn with the body. Until then only one fixed stance is right.
- valkyrie_dress: the present Valkyrie form layer must be off while this one is drawn, or both show.
- roar: the server still spawns the `WaterProps.dragon` entity; do not spawn it while this drawing is on.
- camera shake and colour change are done by the film, not by these drawings.

## Second round (dome, new dragon)
- `HqWater` now calls `Dome.glass` (work/epic_ref/Dome.java): that class must go into the mod with it.
- The kit sheet has a new card: the whirlpool, 150x150 at 352,344. `water_fin` is no longer drawn (kept in models.py).
- Nest: ball middle at 0.42 r, so it stands on the ground at 0.91 r while the server counts to r. The dragon swims at 1.27 r, outside the zone.
- The thing that flies into a whirlpool in the film is film only; the server just makes it vanish.
- Film only, not for the mod: WaterFilm, WaterStage, WaterTurn, turn.sh.

## Third round (repairs, Waterball, Cradle, Wrath)
- New figure water_gauntlet (62 faces, Blender): only for her own view in valkyrie_dress. Needs both hand places (HqWater.hand and HqWater.handL): static, fed by the film only.
- waterball: the thing that flies is the server's own projectile. The drawing flies a fixed 16 ticks to the aim point; if it hits earlier the two lie apart, and the old projectile picture must be hidden.
- sea_dragons_wrath: one `cast` per dragon; the server sends three (0, +18, -18 degrees, the outer two 3 ticks later). About 720 faces each, all three together 2169. The hits are the server's bursts.
- waterball longer than 25 ticks / wrath longer than flight + 9 bring their own splash: for the film only, the server's times never reach it.
- cradle: must follow the player (the server zone already does). The ball is Dome.glass at 0.46 r.
- waterball: today nothing is sent when its projectile hits; the splash (burst, 1.7 blocks) is drawn and ready, but needs that one packet.

## Fourth round (small repairs, ten pages)
- The kit sheet is now 1024x512 (was 512 wide): copy sheet, figures and HqWater together, never one alone. Three feather cards at 528,344.
- New figures, all from Blender: water_scales 449 faces, water_scale 28, water_undine 261, water_saint 635, water_mermaid 380, water_trident 87, water_god 722, water_black 752, water_fluke 157. water_god and water_black are over the 700 of the brief; the pages stay under 2300.
- scale_mail, spirit_dive, mermaid_form, sea_dragon_god_form, black_dragon_form: like valkyrie_dress they must follow the player, turn with the body and take the limbs' angles (armR / armL / hand / handL are static and fed by the film only). Hide the form layers and the WaterProps weapons that show today. End them when the form ends: the last 15 ticks of the zone are the breaking up.
- mermaid_form: the player's legs must be hidden, the tail stands in their place.
- spirit_dive: the page sends no effect today; `+zone` starts at the cast, not when the form really begins. Better started by SpiritDiveForm.
- sea_dragon_god_form: the giant is about 10 blocks high for 10 ticks, picture only; it needs room above, under a roof it goes through it.
- sea_dragon_god_tail: one stroke from right to left across the server's cone; the server hurts everything at once, the picture takes 7 ticks.
- torrent: the three waves run with the server's three hits at ticks 3, 6 and 9.
- tide_lance: the server's bolt goes through what it meets; splashes at the hits are the server's bursts.
