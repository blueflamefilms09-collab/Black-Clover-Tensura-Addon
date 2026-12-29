# Rock Magic: RockSpells

Look: raw grey rock (stone, cobble, andesite, gravel, deepslate and flint pixel blocks) with pale dust, black ground cracks and a little of the book's amber light in the breaks. No brown soil or clay (that is Earth).
The rows are in `rows.txt`. Build order: `bash build.sh` (models and block tiles), then `draw.sh rock`.

## Figures and pictures
`rock_knap` (flint head seen flat, Flint Shards), `rock_giant` (the Titan, 7 joints), `rock_boulder, rock_half, rock_lump, rock_bit, rock_bita, rock_bitd, rock_crag, rock_flake, rock_spike, rock_slab, rock_plate, rock_peak` (made with `models.py`, one joint each; files in `assets/anime_multiverse/paint_figures/`).
`tex/magic_kit_draft.png`: model skins at the top, eight 64 px block tiles in the bottom row (the class reads them by position).
`rock_slab` is made but not drawn (the thrown-up ground is drawn as textured blocks).

## Needs code
- Boulder Titan: the drawn giant heaves up where the construct stands (2 ahead, 1.2 right) for the 40 ticks of the coming. The real construct should stay unseen for the first 36 ticks, or both show in one spot.
- The `rock_boulder` prop of Rock Bolt and Boulder Barrage should not be drawn while this drawing is on; if it stays it sits inside the drawn boulder.
- The prop's own bursts (leaving the hand: 22 ticks, hit: 26 ticks) are sent after the cast; they need the page tag of the spell that threw it, or the hit keeps the old look.
- The Titan's stomp (24 ticks), roar (zone, 30 ticks) and end (26 ticks) are sent by the construct later; same, tag them `boulder_titan`. The class tells them apart by their length, so no `:ticks` on those two rows.
- `rock_hide` should end when the buff ends early (the drawing runs its full 200 ticks).

## Sources
Black Clover Wiki, "Rock Fortress" (wall of rock with spikes), seen as a search summary only; the page itself would not load (HTTP 402). `docs/magic/pages15_batch4.md` and `docs/attributes/rock_rebuild.md` of the mod: the other pages are its own spells.

## Not happy with
- Flint Shards: far down the line the four heads bunch behind the caster's head.
- Rockslide Skate is mostly low rubble; it only reads well from the side. Its line is sent one block over the feet, so in the preview (eye height) it floats a little.
- Barrage hit: the blocks leap up as one bunch when seen from far behind.
- Rock Bolt and Rolling Boulder: once the boulder is far down the middle line the caster's body hides it; only the grit ring and the thrown rubble show it.

## This round
The earlier drawings are kept unchanged; class renamed to HqRock. New: ultimate_rock: boulders spiral up into a mountain 0..194 that falls and strikes at about 200. One 8-tick darkening at the strike. Earlier counts in the notes above (pages, 'all but the ultimate') are from before.
