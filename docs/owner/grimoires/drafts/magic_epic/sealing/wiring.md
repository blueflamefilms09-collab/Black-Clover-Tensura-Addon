# Sealing Magic: wiring (nothing is wired in; nothing was seen in the game)
Take HqSealing.java, assets/anime_multiverse/paint_figures/sealing_tome.txt, tex/magic_own_draft.png, tex/magic_kit_draft.png (only the grimoire needs it). Everything else in the folder belongs to dropped designs.
- Colour: everything takes its colour from the sent tint (SealTint): gold, and white-blue for the three blues. No second sheet is needed any more. The mod's default is gold, the films show white-blue.
- `front` / `frontburst`: the first person and the crack sigils on a body need the caster's look.
- **CHOSEN BY THE OWNER: Seal WITH crack sigils** (`old/SealMark.java`, right side of seal_choice.mp4). The orb, rings and script stay exactly the approved Seal; only the cracks on the body are new.
- CRACK SIGILS ON A BODY, how they become part of the target (also for seal_stamp and inverse_release):
  - Film: `HqSealing.sigils` / `body` draw on boxes of a standing player that looks along the line. Not for the game as they are.
  - Game, any humanoid: a render layer on the target's own renderer. Players and every other renderer with a humanoid model get it in the same AddLayers step that RelicClient uses today (`addHumanoid`, HumanoidRelicLayer). Per part (head, body, two arms, two legs): `part.translateAndRotate(pose)`, then front, back and the two sides of that part's box, 0.02 blocks outside the skin. So it turns, walks and swings with the body. At most 24 faces a target, no new model, no second picture.
  - Picture: field (0,0,512,512) of tex/magic_own_draft.png, middle = heart, 200 pixels to a block. Each part takes the piece that lies over it in the resting pose, so the lines run on from chest to arm.
  - Growing: only what lies within `reach` of the heart is drawn (0 to 1.35 blocks from tick 7 to 15, back over the last 9 ticks), as in `sigils`. Colour from the sent tint, full light, invisible targets get none.
  - Who has it: the client needs target id, start tick, length and tint. Send them once with the seal, to players nearby; the layer looks the target up in that small list and drops it at the end, on death and on leaving.
  - Mobs of other shapes (spider, slime, dragon, animals): no parts are looked for. The same picture once on the front and once on the back of the hit box, 0.05 outside it, scaled to its height, turned with the body's yaw: 2 faces. It will not follow single legs.
  - Bosses with their own model (geo models) take the fallback until their renderer gets a layer of its own.
  - In first person the sealed player sees none of it on the own body; that is a gap, not solved here.
- PROPOSALS ONLY, nothing changed: Trinity Seal and Forbidden Seal Art with the same cracks (proposal_trinity_seal.mp4, proposal_forbidden_seal_art.mp4; left today, right proposal).
- inverse_release: SEAL_ORBIT is sent at the feet: lift by one block. Only the first three friends get it (cap in the code). The caster's own copy hides itself in first person; hide it for the others too, or the caster stands in a cube.
- seal_gate_closing: the hit is at tick 0, the cube shuts at tick 10.4 at the end of the line. It always runs the whole line, through walls too.
- seal_stamp: end the flight at the hit. 40 ticks = the two seconds of the seal; for a boss one second.
- ultimate_sealing (new; numbers approved by the owner, server part = ultimate/SealCrush.java, not touched by us; the first version is in old3/):
  - Wind-up: `zone` at the target's FEET, following it, 210 ticks. The drawing needs the age 0..210. Today the server renews the picture in pieces of at most 80 ticks: every piece would start again at 0. Either one message of 210 ticks that follows the target, or the age sent along.
  - Release: one `burst`, one block above the feet, 55 ticks, crushes inside it at 0, 20, 40. The two later pictures of the pulses (echoShape at 20 and 40) must not be sent for this page, or it is drawn three times. If the cast breaks off, stop the picture.
  - Size sent = half the first cube in blocks: 4 (SealCrushRules.RADIUS x scale). 10 more (14) = a boss target, who shrinks half as much. ATTENTION: burstPower / chargePower are other numbers today; they must be these.
  - The bodies are scaled by the server (80, 60, 40 percent, standing on their feet); `HqSealing.small(t, boss)` follows the same numbers and the cubes stay down round the foe.
  - A foe more than about 1.6 blocks from the middle stands outside the closed cube after the third crush, because the server changes the size, not the place. A gentle pull to the middle at each crush would cure it: a wish, needs a yes.
  - The small dark cube covers a survivor from tick 46 to 51; at 55 it is back at full size.
  - Cracks on the body: the model layer above, `go` as in AgesFilm.
  - Flash and colour switch (tick 46 to 48.6 after the release): a screen effect of the client for players nearby, off when flashing effects are turned off.
  - Never more than 3 cubes, 3 sign rings, 3 chains; no server particles.
- Flat ground is assumed by rings and cracks on the ground.


### ultimate_sealing, sizes (second round)
The cubes close to 1, .70, .45 and then .24 of the first cube (boss 1, .85, .72, .60, or it would not fit inside); the bodies follow SealCrush (.80, .60, .40). A chain leaves its links out where they would stand between the eye and the foe. The glass stays in all three cubes.
