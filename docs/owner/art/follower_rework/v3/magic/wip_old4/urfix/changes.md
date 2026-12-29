# Changed files (workspace urfix, against ../base)

- follower/magic/ArchonMoves.java : `lyre` rewritten, `bow` added. Lyre 8 blocks high instead of 5 and further back, three pairs of tall bowed chords out of its strings instead of the low walls.
- follower/magic/LancerMoves.java : `prize` rewritten, `risen` added, `rosette` got one more argument (length and place of its ribbons; only `prize` calls it). Cushion rises over the group with one great rosette.
- follower/magic/HuntressMoves.java : `blind` rewritten for the new hut; six twigs instead of the tangle.
- follower/magic/HuntressModels.java : HIDE and FOLIAGE new, THATCH added (made in Blender: kit/blind_kit.py, kit/blind.blend); the other models byte for byte the same.
- follower/magic/TemplarMoves.java : `scales` rewritten (three tails of large scales), `flat`, `raised`, `tail` added; `barrel` rewritten (barrel splits in two halves, crown of flames with an empty middle), `duck` added.

Not changed: paint/ (no picture), poses, fx/ (the five baked solids are copies of the ones in the game), all other attacks.
Own tools, not for the mod: ids.txt, times.json, src/ + edit.py (put the new methods into the Java files), kit.sh, s.sh, row.sh, Same.java + same.sh (compares all other attacks), clips.sh, st/ (stills), clips/<move>_before.mp4 and <move>.mp4.
same.sh needs ../base compiled into urfix/jcb first (javac as in ../check.sh).
Found, not changed: `string` (templar_the_string_breaks) never sets `gone`/`bright` before its first cords, so in the old code it takes them over from the templar attack drawn just before it. The two repaired templar attacks now leave them clean.
