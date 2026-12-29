# Ultimate Air: wiring (nothing here is done; no damage, timing or text was changed)

Class `HqAirUltimate`, one page `ultimate_air`; art name `air_ultimate` next to the installed book art, so the installed pages are not touched: `take.py <repo> <this folder> air_ultimate=book_air`.

Row: `ultimate_air AIR_FX2=hide AIR_FX3=hide MAGIC_CIRCLE=hide MAGIC_CIRCLE_EXPLOSION=hide +zone~s:220`

## Read before wiring
* The drawing places the blow at tick 130, the page's wind-up in `UltimateDefs`. A server with a changed wind-up scale will see the picture out of step with the hit.
* `r` is the reach the row sends (radius in blocks).

## Cost at most
Under 2300 faces (film tool). One zone picture per cast; nothing allocated per frame; no entities or extra packets beyond the row.

## Not happy with
* The first-person view inside is mostly wide rings; strong at the blow, calm before it.

## Not seen
Only stills in the film tool. Nothing seen in the real game; repo tests not run.
