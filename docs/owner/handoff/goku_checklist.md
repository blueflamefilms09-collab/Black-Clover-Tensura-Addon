# CC Goku: what to watch in the game (step 7, for main to run or hand to the owner)

Nothing here has been seen in a game. Setup: a server with `ccGoku` true (default), admin rights. Use `/multiverse goku_boss ...` (permission 2).

## A. EP and strength (a weak and a strong player, then two together)
1. Weak player (about 1 million EP): `/multiverse goku_boss spawn` near them, then `/multiverse goku_boss cc`.
   Expect: Base EP 100 million, last form 1 billion (or Tensura cap x 1.1 if that is more), health x about 8, damage x about 4.7 before preset/Omega.
2. Strong player (1 billion EP): expect Base EP 2 billion (or the Tensura cap clamp shown as "written to Tensura"; the line also shows the true EP above it), health x about 10, damage x about 5.4.
3. `/multiverse goku_boss ep 1e11` then `cc`: Base EP follows (2e11), numbers rise and never stop; `ep clear` returns to the real players.
4. Two players together: only the stronger one sets EP; health goes up 35 % for the second.
5. Leave the fight (everyone far away): he forgets the held EP when the fight is over.

## B. Forms and looks (after the owner's yes on the preview)
6. `form 0` ... `form 13`: each place changes skin, aura and the numbers; places 1, 8, 9 are the new forms.
7. Let a fight run: forms follow the 14 form bars, one at a time, never down.
8. Old world: load a world that had a Goku: he keeps his form (same indices), `cc` shows "CC".
9. `ccGoku` false: the old eleven forms and the old moves only; the old EP ladder.

## C. Attacks (use `moves`, then `cast <id>`)
10. Each of the 16 new ones: the warning appears first (ring, line, light, chat line), the move can be dodged the way the table says, one hit never takes more than the table's share (watch a player's bar), and `cast` ignores cooldowns.
11. Waits: in a real fight he never starts two long moves (30 s wait or more) within 12 s.
12. God Bind: a friend's hit frees you; alone it lasts 1 s; the same target is not held again for 60 s.
13. Landmines: a step or an arrow sets one off; they vanish after 15 s and when he dies.
14. Universe 7's Spirit Bomb: only in Mastered Ultra Instinct, once, below 10 % health; 4 % of his health in damage (3 % if alone) breaks it.
15. Hakai: needs a summoned creature of a player; a hit on him during the purple ball stops it.
16. Ultra Instinct Counter: a dodge is followed by a hit back; explosions always hit him.

## D. The other bosses
17. `/multiverse goku_boss bosses` with several bosses alive: none "[OVER]" after 5 s; their EP is at most 90 % of his Base EP.
18. Test with players of 0, 1 million, 1 billion and 100 billion EP (`ep` sets Goku's reading; spawn Lucius, Goliath, Dante... and look at `bosses`).
19. Smoke test lines to read in the CI log: `goku.boss.cc`, `goku.boss.ccmoves`, `goku.boss.ccbosses` (the last one prints which boss entity types it covered).

## E. Safety
20. A dedicated server with 5 players near him: server tick time stays normal; no more than a few dozen particle packets per second from his moves; nothing is left behind after he dies (mines, bind).
