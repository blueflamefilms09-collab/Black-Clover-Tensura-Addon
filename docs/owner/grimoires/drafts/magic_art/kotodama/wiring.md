# Kotodama Magic: drawings for book_kotodama (16 pages; ultimate_kotodama left to the ultimate system)

## To wire in
1. `KotodamaSpells.java` -> `vfx/client/flow/`.
2. `assets/anime_multiverse/paint_figures/kotodama_*.txt` (7 files) -> the same path in resources.
3. `tex/magic_kit_draft.png` -> `textures/particle/magic_kit_kotodama.png`; append `"magic_kit_kotodama"` to `MagicMesh.NAMES` and set `KIT` to THAT index
   (`NAMES.length - 1` is only right while it is the last entry).
4. `MagicArts.ALL`: `"kotodama"` -> `KotodamaSpells::new`.
5. `spell_arts.txt`: append the line `@ kotodama book_kotodama`, then the lines of `rows.txt`.
No server code, damage or timing changes. The old `KotodamaLayer` looks stay for everything that is not a page cast.

## How it is read
* Every word: the KOTO_WORDS effect (3.8 long) is the glyph word in the air, our own blocky alphabet, black with a violet edge. The class tells it apart from the other casts by that length.
* What the word does is drawn by the page's own effect: ring of nails (halt), black glass dome and returning motes (shatter), crosses and halo (heal), black flood with hands (underworld),
  rift and trident (trident), sky tear and falling demon swords (demon_swords), locks and chains (seal), great cross and breaking wards (reject), hammering tablets (fall),
  great eye (reveal), crescent and mist (sleep), stone wave (petrify), horned shadows (cower), black wind wall and door (banish), turning mirrors (reverse), maelstrom and ropes (drain).

## Extra effects asked for in rows.txt
`shatter`, `demon_swords`, `drain`: one `+zone` each (one extra packet per cast). `underworld`: the sludge effect is drawn 300 ticks (the server sends 200, the matter lives 300).

## Figures (Blender, baked; own kit sheet)
kotodama_trident 117 faces (follows the mod's Otherworld Trident), kotodama_sword 150, kotodama_hand 120, kotodama_devil 316, kotodama_eye 169, kotodama_lock 67, kotodama_stake 82. Source: `models.py`.

## Cost
Largest drawing 2081 faces (underworld) and 2032 (cower), one per cast. Sent several times: falling sword 250 faces (up to about 24 a cast, about 15 alive at once), per-foe lock 269, door 381, drain rope 314, soul break 90.
No entities, no extra server work per tick.

## Needs code
* Words typed in chat do not go through a book page, so they keep the old look.
* The Trident item's void bolt and Void Rain (KOTO_TRIDENT, KOTO_SHATTER) and Reverse's struck-back hit are sent outside a page cast: old look.
* Halt, Reject, Sleep, Petrify, Cower, Fall and Reveal send nothing per foe: a mark on each foe needs a server send.
* Soul Annihilation struck later by the underworld matter is likely not tagged (old look).

## Sources
`.github/wiki/kotodama_magic.txt` (repo copy of the Black Clover wiki page "Kotodama Magic": speech bends the surroundings, creates, heals, controls; no list of spells); web search summaries about Zagred
(sportskeeda, soapcentral). The fandom page itself was blocked (402); a Japanese search added nothing on single words. What each word does is taken from the mod's `KotodamaWords`, `UnderworldMatter`, `OtherworldTridentItem`.
The glyphs and all per-word pictures are our own design.

## Not happy with
* Nothing was seen in the game. The falling demon sword was only previewed lying level (the film draws every cast level); in game it falls point first from the sky.
* From in front (other players) the word shows its violet backing plate, mirrored.
* Petrify's stone floor is still rather flat near the eye; drain's ropes are hard to see from directly behind the foe.
* Short words look alike from very far off; there the sign around them (chains, lock, eyes, arrows) and the zone picture do the telling.
