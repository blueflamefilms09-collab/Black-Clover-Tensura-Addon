# Ice Magic: wiring (rows.txt says which effect becomes which drawing; sheet ice.sheet)

Files: `IceSpells.java`, `rows.txt`. No figures, no pictures of its own.

## Needs code
- Frost Lance, Frost Ball: the Tensura projectiles send nothing where they hit; the `burst` drawings (wound flower, standing frost crystals) wait for an effect at the projectile's impact.
- Frost Ball: the drawn ball flies to the aim and stops at walls, not at a foe.
- Crystal Ice Shield: `ElementBook.empower` sends its worn zone from feet+1, so today's armour starts at chest height (bug); the row draws it from the feet with `+zone` instead.

## Sources
Black Clover wiki, Ice Magic pages (Heavenly Ice Fang, Icicle Bridge, Dissolve, Crystal Ice Shield, Ice Funeral, Ice Slicer, Ice Needle, Jotunn's Ice Floe, hail cage, ice fangs); Frost Lance, Frost Ball: the mod's own.

## Notes
- Ice Prison: the two ICE_FX3 of the page are told apart by their length (20 ticks = it snaps shut, 28 = it breaks). A changed tick count in `IceBook.prison` changes the picture.
- Ice Needle: the first ICE_FX1 draws both needles, the second bolt's is hidden.

## Not happy with
- Frost Ball and the needles far down range (20 blocks) are small from straight behind.
- Pale ice against a pale sky is soft by day.
- Ice Funeral still fills the lower view of its caster for two seconds.
