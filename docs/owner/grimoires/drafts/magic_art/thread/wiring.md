# Thread Magic (ThreadSpells, 16 pages)

## Figures and pictures
- Figures, built in Blender (models.py): thread_cat, thread_spider, thread_cross, thread_hand, thread_needle, thread_stake, thread_loom, thread_shuttle, thread_spool.
- Picture: tex/magic_kit_draft.png (becomes magic_kit_thread). No own see-through picture.
- Everything else is mesh: braided threads (banded core, winding strand, lit edge).
- The class shares its simple name with com.newuniverse.nusmp.thread.ThreadSpells (other package): import it by the full name where both are needed.
- Worst case: one drawing per effect, at most 1802 faces (arachnes_web); thread_needle / thousand_threads hits stay under 600; thousand_threads cast is 999 and only the first is drawn.

## Needs code
- thousand_threads: the first cast draws all five threads to the first target; to reach five different foes the server must give each line its index.
- thread_needle: the drawing flies to the far end of the sent line (38 blocks) even when the needle hits earlier; ending it at the hit needs the hit effect to cancel the flight.
- puppet_strings, red_thread, dancing_doll: the drawing stands where the foe was; following a walking foe needs sendFollowing on the target.
- rouge with thread.rougeEntity=false sends no page effect (RougeCat draws the old cat), so only the new summon is redrawn. RougeEntity's own tap/unravel sends of ROUGE_FATE_TAP are not page casts and keep their old look.
- arresting_dark_weave, dancing_doll_recall, thread_trap, reinforcement are in ThreadBook but in no spell list: not drawn.
- Not drawn: ultimate_thread (other system).

## Sources
- English Black Clover Fandom, through search summaries only (the pages answered HTTP 402 and could not be fetched): Red Thread of Fate, Dancing Doll, Arachne's Web, Vanessa Enoteca.
- Repo docs/magic/pages15_batch1.md: the 12 pages15 thread spells are original.
- Mod's own description and code: thread_mending (no canon page found).

## Not happy with
- Hits and figures are small from straight behind at 10 blocks (thread_needle and thousand_threads hits most); threads are thin shapes by nature.
- thread_needle cast from behind: after the spindle goes, the thread is hidden along the look line.
- rouge: the knit cat is mostly hidden by the film's stand-in body; in game the small real Rouge stands there and the big cat shrinks into her. Not seen in game.
- razor_weave from the side close by is one broad pale-red sweep.
- arachnes_web spider is blocky and reads best from the front.
- Seen only in the film pictures, not in the game.
