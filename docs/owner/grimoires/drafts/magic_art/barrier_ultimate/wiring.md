# Ultimate Barrier: wiring (nothing here is done; no damage, timing or text was changed)

Class `HqBarrierUltimate`, one page `ultimate_barrier`; art name `barrier_ultimate` next to the installed book art, so the installed pages are not touched: `take.py <repo> <this folder> barrier_ultimate=book_barrier`.

Row: `ultimate_barrier BARRIER_FX2=hide BARRIER_FX3=hide MAGIC_CIRCLE=hide MAGIC_CIRCLE_EXPLOSION=hide +zone~s:280`

## Read before wiring
* The drawing places the blow at tick 190, the page's wind-up in `UltimateDefs`. A server with a changed wind-up scale will see the picture out of step with the hit.
* `r` is the reach the row sends (radius in blocks).

## Cost at most
Under 2300 faces (film tool). One zone picture per cast; nothing allocated per frame; no entities or extra packets beyond the row.

## Not happy with
* From inside, the walls ring the whole view by nature; frames are thin, check in game that foes stay readable.

## Not seen
Only stills in the film tool. Nothing seen in the real game; repo tests not run.
