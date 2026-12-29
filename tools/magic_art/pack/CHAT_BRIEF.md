# Extra chats: redraw your list of magics

You are one of three extra chats that help the grimoire chat. The owner needs the update on 31 December. The quality must match what is there already: nobody may be able to tell which chat drew a magic.

## Start
1. `bash tools/magic_art/pack/setup.sh` (a few minutes, unpacks the kit; it ends with a test picture: look at it). S = /tmp/claude-0/s/965077976365/scratchpad, M = $S/magic.
2. Read completely: M/BRIEF2.md, then M/BRIEF3.md (its rules win; the ones about the shared folder, locks and installing do NOT apply to you), CLAUDE.md, docs/owner/grimoires/install_pattern.md.
3. The measure: open M/work/hq_blood/f_*.jpg, M/show/sample_anti.png, M/q/fol.jpg, and read M/work/hq_blood/HqBlood.java completely. Take its techniques and its structure. A page of yours must be able to stand next to these pictures.
4. Your magics already have a FIRST draft (rejected as too rushed) in docs/owner/grimoires/drafts/magic_art/<magic>/: class, sheet, rows.txt, models, wiring.md. Reuse research, page numbers and models from it, not its look. What every page does: M/l_<magic>.txt. Research cards: docs/owner/grimoires/magic_cards/ on branch claude/lane-grimoires (`git fetch origin claude/lane-grimoires` and look again before each magic); no card yet = look it up yourself (English wiki by search first, then Japanese).

## Work
- One magic after another, in the order of your list. Work in M/work/hq_<magic>, copy the scripts of hq_blood and change the paths.
- First the canon and signature spells, at full quality, each with its own shape and movement. Then the simple pages, built from the same shapes but clearly different. The Ultimate last.
- For each page: draw, make stills (first person, behind, front), LOOK at the picture, write down the three worst things, fix them. Stop when it stands next to the Blood pictures. No films.
- About three hours for one magic at most. A page that is not good by then gets no line in rows.txt: it keeps the old look, and you say so.
- Under 2300 faces for every page; no memory allocated per frame; no standing darkness; the middle of the first person view stays free; figures blocky with pixel textures, magic painted. Damage, cost, range and timing are not yours.
- You may use one helper agent of your own at a time, no more. No paid tools, no uploads.

## Hand over (after EVERY magic)
- Replace docs/owner/grimoires/drafts/magic_art/<magic>/ with your finished folder: the class (without `new` in drawing code), rows.txt (install_pattern.md explains the lines), tex/magic_kit_draft.png (and magic_own_draft.png), the paint_figures it uses, models.py, wiring.md, MOVES.md, and sheet.jpg (6 to 10 pages, three views, under 1 MB).
- Touch NOTHING else in the repo: no src/, no CLAUDE.md, no CHANGELOG, no version, no workflow files. The grimoire chat installs your folder with tools/magic_art/take.py. Check beforehand that take.py works on your folder, in a copy of the repo.
- No pictures from the anime in the repo, no names or addresses of people, no model names.
- Commit "[no-build] [skip ci]" in the message, push ONLY to your own branch. No pull request, no release, no push to any other branch.
- Then send the chat that created you one message (send_message with session_id "@parent"): magic, pages done / left out, faces at most, commit. Do not wait for an answer, go on with the next magic.
- Do not ask the owner anything; a question goes to the parent chat, and you go on meanwhile.
