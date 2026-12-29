# One-of-one character grimoires, and Rouge from the Witch Queen

## Character grimoires are one of one (`charter.CanonLock`)
- A character grimoire (`grimoire.CanonBook`) belongs to the first player who binds it in the world. Anybody else is refused, keeps the item and is told who the master is and that the basic grimoire of the magic is open to them (Anti-Magic has no basic one).
- The owner of record lives in `ModWorldDropData` (the same saved data as the boss drop lock). The two agree: whoever binds the grimoire also gets the drop claim of its boss, so a boss never leaves a second one, and `/multiverse canon reset <boss>` clears both.
- Older worlds: nobody loses a grimoire. At login a player who carries a bound one (Grimoire Slot or inventory) becomes the owner of record if there is none yet.
- Setting `charter.oneOfOne` in `charter-server.toml` (default true; false = the old behaviour).
- Admin (permission 2): `/multiverse canon master show [book]`, `release <book>`, `hand <book> <player>`.

## Rouge (`thread.RougeUnlock`)
- When the Witch Queen falls, everybody who fought her (hit her, or stood in the fight; at most 8) and has a Thread grimoire rolls once: 15%, or 30% with Vanessa's grimoire. A win is kept with the player and also opens the page in a basic Thread grimoire. Who had the page keeps it.
- Settings in `thread-server.toml`: `rougeFromWitchQueen` (false = the old way), `rougeChance`, `rougeChanceVanessa`.
- Admin (permission 2): `/multiverse rouge open|close|roll <player>`.

## Cost (worst case)
No entities, no particles, no quads. Binding: one map read, one world-data save. Login: one pass over the player's inventory. Rouge: at most 8 rolls and 8 chat lines per victory, one tag read per second for a player with the Thread book. Network: the existing charter sync packet once when a claim changes.

Self-tests: `canonlock.world`, `canonlock.rouge`.
- **Fixed:** Rades (boss id `rades_spirito`, book id `rades`) dropped a basic Soul Corpse grimoire. A boss now finds his book by id, or by the character's name when the ids differ, so he drops his own one of one grimoire. A book already bound the old way stays basic; `/multiverse canon hand rades <player>` gives the real one.
