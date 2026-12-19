# Djinn weapon detail pass and ability animations (5.25.0)

Owner: "upgrade all the weapon designs for all the Djinn equips by like 10 times", the references (two weapon sheets: Barbados, Amon, Vinea, Leraje, Zagan, Paimon, Balalark, Astaroth, and a general collection), and "give the weapons actual ability animations".

## NEW / REPLACED / KEPT
- NEW: `tools/relics/djinn_weapon_detail.py`, a pass run after each weapon's own builder (all 36 Djinn, light and dark): studded grip wraps and a hand-guard with petals, a faceted pommel with spikes, a glow butt gem and two weighted tassels, rune bands (glow ring between trim rings, glow gems) down the haft, a crown of spikes and glow beads at the foot of the head with two ribbons, a halo ring with spokes behind the head, a glow gem on the tip. Signature pieces from the owner's reference for Amon (jewel and down-swept horn guard), Vinea (twin sea-dragon heads), Zagan (second gold diamond head at the butt), Paimon (fan of white feathers), Barbatos (crossbar with a knot).
- NEW: eight body clips in `cast.animation.json` (`djinn_thrust`, `djinn_slash`, `djinn_spin`, `djinn_slam`, `djinn_raise`, `djinn_dash`, `djinn_extreme_charge`, `djinn_extreme_release`; `tools/gen_cast_animations.py --append-djinn`), `relics/djinn/weapon/DjinnAnim` (pure: act key or act shape to clip), played by `DjinnWeaponActs.run` (every weapon act), `DjinnEngine` (the call of the Djinn: a raised hand; the Extreme Magic: arms rise while it gathers, come down as it strikes; stop when cancelled). Test `DjinnAnimTest`.
- REPLACED: the 72 weapon meshes, skins, glow skins and 16 px icons, and the armour sets' atlases of all 36 Djinn (the weapon piece lives in the armour atlas, so every set is rewritten; the armour shapes themselves are unchanged).
- KEPT: every old weapon part (the pass only adds); the engravings, acts, numbers and Better Combat files; the old CastAnim clips. `DJINN_WEAPON_DETAIL=0` in front of the tools writes the old weapons.
- Test budget: the armour set's quad budget (5200) now leaves the weapon piece out, and the weapon piece has its own cap (2000 quads); see `DjinnUniqueAssetsTest`, `djinn36_check.py`. The held weapon is drawn by `WeaponRenderer` and the armour layer skips its own copy while it is in the hand.

## Cost (rule 11)
- Weapon mesh: 660 to 1400 quads (before 300 to 470), one item per bearer in the hand; other players see it only up close like any held item. Armour layer: unchanged (the weapon piece is skipped while the real weapon is held).
- Animations: no ticks. One small `CastAnimPayload` to the players tracking the bearer per act (at most one per 8 ticks and in practice one per cooldown), one per Extreme Magic charge, one per release, one per Equip call.

## Honest notes
- Not seen in a game; previews are the mod's own software renderer (`docs/djinn_weapon_previews/`).
- Made by a script kit (`mesh_lib`), not in Blender: Blender is not installed in the session.
- The pass is generic: every weapon gets the same family of ornaments, so the 36 are richer but also more alike; per-Djinn signatures exist only for the five on the reference sheet. Leraje, Balalark and Astaroth are not among the mod's 36 Djinn.
- `djinn36_check.py` also reports `DjinnRoster36.java is out of date` and `djinn_weapons.py --check` differences; both were already there before this change.
