# Design language: "World Seal" (stage 1 proposal, not approved yet)

Mock-ups: `docs/owner/handoff/ui/mockups/` (built by `python3 tools/ui_newlook/make_mockups.py`). One idea: every screen is a **ledger of one world, stamped with its seal**.

## Approaches considered
| | Idea | For | Against |
|---|---|---|---|
| **A. World Seal ledger (picked for the mock-ups)** | notched plate, seal medallion top-left, ribbon bookmarks down the left | asymmetric and recognisable; skins are just material + seal glyph; cheap (9-slices) | ribbons take width |
| B. Forge celestial everywhere | the winged System frames for all screens | art already exists | makes every series look like the System Lady; large textures |
| C. Keep the ring, repaint it | new textures on the current hub | least work | the ring is the "Ascensions-style" part |

## The kit (all 9-slice, one geometry for every skin)
| Piece | Shape | Slice (GUI px) |
|---|---|---|
| Window plate | top-left and bottom-right cut deep, other two nearly square, double line | 24 corners |
| Inner card / tooltip | same silhouette, smaller cut | 12 |
| Button (primary, secondary, disabled) | plate with 6 px cut; primary filled with accent | 8 |
| Tab | ribbon bookmark with a swallow-tail; active one slides 9 px out and takes the second accent | 3-slice |
| Skill slot | 38 px plate, mastery shown as up to 5 small diamonds under it | fixed |
| Bar ("star track") | slanted segments + a diamond "comet" head | tiled |
| Seal | ring with 24 ticks, inner ring, series glyph; 3 sizes | fixed |
| Jewel | the Forge GUI diamond (cut from `gui/system/hud/slot.png`) on the two square corners | fixed |

Stage 2 bakes each piece per skin into one small atlas (target under 64 KB per skin). No rule-14 models are involved.

## Palette and contrast (measured by the script; 4.5:1 is the floor)
| Skin | Plate | Text | Dim text | Line | Accents |
|---|---|---|---|---|---|
| Core "Night Slate" | #141C34 | #ECF0FA (14.8:1) | #9EAAC6 (7.2:1) | #D9B36A | #48D4FF, #9A7CFF |
| Black Clover grimoire | #E8DAB4 parchment | #342012 (11:1) | #5C4830 (5:1+) | #B0863A brass | #247A48, #962828 |

Colour never carries meaning alone: locked = faded icon and no diamonds; active tab = slides out and changes colour; cooldown = shade and seconds.

## Type
The new menu writes in a smooth TTF (Carlito, OFL, `assets/anime_multiverse/font/`), one definition per pixel density; glyphs it lacks fall back to Minecraft's. Owner: text must not look glitchy or pixelated.

## Motion
* Hover: the plate line brightens in 3 ticks. Press: 1 px down.
* Tab change: the content fades and slides 6 px in 120 ms.
* Bars ease to their value; the comet head is the only moving part at rest, plus a slow turn of the seal.
* `ui` motion off (existing setting) = no movement at all.

## Sound (existing vanilla events only)
| Action | Core | Grimoire |
|---|---|---|
| Open | `AMETHYST_BLOCK_CHIME` | `BOOK_PAGE_TURN` |
| Tab / page | `UI_BUTTON_CLICK` high | `BOOK_PAGE_TURN` |
| Confirm | `UI_BUTTON_CLICK` | `BOOK_PUT` low |
| Locked | `VILLAGER_NO`, quiet | same |

## Accessibility and scale
Layout in GUI px on a fitted stage (as the hub does now) so GUI scale 2-4 works; the existing hub-size and GUI Size settings apply; full keyboard use (arrows, Enter, Esc, `/` search); contrast as above; motion off honoured.

## Per-series skins
A skin changes **material, palette, seal glyph, background texture, bar colour and sounds**. It never moves a control, so muscle memory carries over.
| Series | Material | Seal |
|---|---|---|
| Core / Multiverse | night slate and brass | eight-point star |
| Black Clover | leather cover, parchment, stitched spine, red ribbons | clover (3/4/5 leaf by grimoire) |
| Tensura | blue-black glass, cyan lines | slime drop |
| DanMachi | stone and falna-blue script | hestia flame |
| Dragon Ball | orange and navy, rounded accents | star ball |
| Shinso / System | the Forge celestial panels already built | winged jewel |
| Devil / Silver Tongue | black lacquer, crimson wax | wax stamp |
| Summoner | violet card felt | summon circle |
| Avatars | four-element inlay | four-part ring |
Only Core and Black Clover are drawn so far; the other rows are descriptions.

## Boot-up (preview: `mockups/boot_grimoire.gif`, drawn by the real code)
Owner: super magical, like Black Clover. 2.4 s: a magic circle draws itself, the grimoire rises with an aura, opens, pages turn, letters lift off, a four-leaf clover bursts out and its light becomes the window.
* **Skip:** any key or mouse button; the input is used up.
* **How often:** first F7 per game session; "Play the boot-up again" on Settings.
* **Off:** Settings "Grimoire boot-up" (`visual.bootAnimation`), or motion off.
* **Cost:** under 1,500 flat fills in one batch on the worst frame (test budget 3,000), no textures, client only.

## Cost target for the shared kit (stage 2, to be measured)
Window 9 quads, card 9, slot 10, bar up to 30, seal 2. A full Skills page (15 slots) stays under about 350 quads plus text, no per-frame allocation, no network beyond what the hub already asks for.

## Switching back
CLIENT setting `visual.newUi` (default on once approved) restores every old screen. Nothing old is removed.
