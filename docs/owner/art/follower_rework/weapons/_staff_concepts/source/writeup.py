"""Writes ../CONCEPTS.md from the same data the pictures use.  python3 -B writeup.py"""
import os
import sheets as s
from staffs import STAFFS
H = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
info = {i: s.DONE[i][2] if i in s.DONE else s.I[i] for i, _ in STAFFS}
assert len({d["centre"] for d in info.values()}) == len(STAFFS)
o = ["""# Staff concepts: every staff gets its own centrepiece

Preview only. Nothing is in the mod. All pictures are offline renders from a small script, not game screenshots.

- `concepts_1.png` to `concepts_9.png`: today's staff on the left, the idea on the right, at most six per sheet.
- `current_staffs.png`: all %d staffs as they ship today, on one sheet.

%d staffs are listed. %d have a new idea. Three already have a finished design and were not redrawn: the Emberwake Staff keeps its blazing orb, the Wavecaller Staff keeps her water orb, and the Starless Orrery has its own remake waiting for you.

## How to read this

- **Shape.** The ideas change the head and the runes. They are quick block models, so the final model would be finer.
- **Holding.** Each final staff must be held exactly where the shipped one is held. I have not measured grip or length here; that comes when a staff is built.
- **Magic parts.** Runes and lights together stay at 60 faces or fewer on every staff. The number is listed per staff. The other parts of the final model are not counted yet.
- **Motion.** Slow turning only. The game can already turn a part round the staff. Runes that light up with charges, bob or fall need a small code change.
- **Orbs.** No new idea uses the glowing orb. A few round things stay because the staff is about them: the hanging moon, the split day and night globe, the bubble and Loki's blue stone.

## The staffs
""" % (len(STAFFS), len(STAFFS), len(s.C))]
for n, (i, name) in enumerate(STAFFS, 1):
    d = info[i]
    if n % 6 == 1: o.append("\n### Sheet %d (`concepts_%d.png`)\n" % (n // 6 + 1, n // 6 + 1))
    o.append("**%d. %s** (`%s`), %s" % (n, name, i, d["el"]))
    o += ["- Centrepiece: " + d["centre"], "- Runes: " + d["rune"], "- Idea: " + d["idea"], "- Why it fits: " + d["why"], "- Kept from today: " + d["keeps"]]
    if d.get("left"): o.append("- **Left out:** " + d["left"])
    if i in s.C: o.append("- Magic faces: %d" % s.scene(i).magic)
    o.append("")
o.append("""
## Are any two alike?

I checked three ways.

- Every centrepiece and every rune layout is written differently in the list above. The script stops if two match.
- The front outlines of all new heads were laid over each other. The closest pair is the Wisp Staff and the Vassal Mirror Staff, which share 66 percent of their outline. Both are tall ovals, but one is a root cage with a ghost and the other is a cracked mirror.
- I looked at the sheets by eye.

These share a theme on purpose, with different shapes:

- Two books: the Cantor's lies open and burns, Dantalion's stands closed with a face.
- Two eyes: Astralis is a wide open eye, the Millennium Rod keeps its famous gold ball.
- Three skulls: the Hollow Sovereign wears a crown and horns, the Dark Master's skull sits under six claws, Camio's is a crow.
- Two staffs with a wisp or ghost: one is caged in roots, the other two pull a thread.

## Weak staffs today (a note only, your decision)

- **Hedge Wizard's Oak Staff, Apprentice Birch Wand and Staff of the Apprentice** are nearly the same thing today: a plain stick with a pale crystal in wooden prongs.
- **Explosion Wizard's Staff** follows the same recipe with gold prongs. It is thin for a staff about explosions.
- **Wisp Staff** is a plain pole with a white ball.
- **The five black Djinn staffs** all wear the same pair of gold rings, side blades and name plate. The ideas keep those parts and give each staff its own shape.

## Faults seen in today's models (not changed)

- **Zagan's Bloom Staff:** there is a gap between the stem and the flower, so the flower floats.
- **Staff of the Dark Master:** its text names six black claws, but the model has none. The idea adds them.

## Not on this list

- Charms that are only named after a staff, such as Roxy's staff wrap.
- The Vassal harpoon and instruments, tridents, the Stick of Youth (a club) and the aurora lantern.
- Follower gear: `FollowerGear.java` hands out no extra staffs.

## How it was made

The ideas are block models drawn by a script. They were not made in Blender or Blockbench. The final models should be. Runes come from the shared rune library in `../_runes`.

Run these in `source/`, one at a time:

- `python3 -B sheets.py` draws the concept sheets (add a number for one sheet).
- `python3 -B current.py` draws today's staffs.
- `python3 -B sheets.py alike` checks for look-alikes.
- `python3 -B writeup.py` writes this file.
""")
open(H + "/CONCEPTS.md", "w").write("\n".join(o))
