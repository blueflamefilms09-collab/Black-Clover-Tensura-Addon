# Song Magic (class SongSpells, book book_song)

## To wire in
* `SongSpells.java` -> `vfx/client/flow/`.
* `assets/anime_multiverse/paint_figures/song_*.txt` -> the same path in resources.
* `tex/magic_kit_draft.png` -> `textures/particle/magic_kit_song.png`; append `"magic_kit_song"` to `MagicMesh.NAMES` and set `SongSpells.KIT` to its index (now `NAMES.length - 1`).
* `MagicArts.ALL`: `"song"` -> `SongSpells::new`.
* `spell_arts.txt`: append `@ song book_song`, then the rows of `rows.txt`.

The cast circle (`SONG_FX1`, 12 ticks) is not listed. Where a page's own effect is also `SONG_FX1` (glissando, forte, spiral), the class draws a small flourish round the caster when the length is under 2.5 blocks.

## Figures
Built by `models.py` with Blender (`tools/blender/spell_lib.py`): song_note_brass/rosy/silver, song_beam_brass/rosy/silver, song_clef, song_harp, song_moon, song_horn, song_book, song_key, song_ebony. No Blockbench.
No own painted picture.

## Cost
Faces at once: concerto 2030, forte pop 1990, finale 1870 and 1850, harmony wave 1770, all others under 1700; things that come several at once (staccato hit 270, harmony chord on up to 4 players 700) are under 1200. No allocation while drawing; no new packets except one `+cast` for Staccato Bolt.

## Needs code
* Staccato Bolt: the drawn notes fly from the eye on their own, so after an early hit they keep going; an effect tied to each of the three projectiles would fix it.
* Forte Bubbles: the same, the drawn bubble flies its full length even when the bolt hit sooner.
* Glissando, Grand Concerto, Grand Finale: no effect is sent on the foes that are hit; a small mark on each would show who was struck.
* Choir of Spirits: the three spirits themselves are the props; their verses have no drawing of their own.
* Not drawn (not on the list): the `SongExt` pages (song_mode_heal, song_mode_lullaby, song_mode_barrier, song_mode_requiem, song_crescendo) and ultimate_song.

## Sources
* Repo: `.github/wiki/spell_sea_god_slash.txt` (Kahono, the user), `docs/magic/character_spells_rest.md` (Kahono's table, from the English wiki), `docs/magic/pages15_batch3.md` (Forte Bubbles, Silver Spiral, from Sportskeeda).
* Web search summaries: Sportskeeda and ItemLevel pages on Kahono in Black Clover Mobile, gamerch bclover-mobile (治癒の子守歌), DotGG.
* The English wiki page "Song Magic" was blocked (HTTP 402) and was not read. No description of how the anime draws these spells was found, so the shapes are our own, after the approved `SongFlow` look.

## Not happy with
* The anime look could not be checked.
* Staccato Bolt and Forte Bubbles now swell down range (notes ringed by diamonds; a bubble that arcs up mid-flight) but at 25+ blocks they are still small from behind.
* Harmony's chord on the ground and the Metronome's arm are still thin lines from behind.
* Glissando's staff is seen nearly end on by the caster; the clef and the climbing notes carry it.
* Mother Lullaby's cradle is close to the target's body and may cover much of a small creature.
* Nothing was seen in the game: movement, first person and several players are untested.
