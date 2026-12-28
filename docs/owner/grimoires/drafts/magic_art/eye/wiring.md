# Eye Magic (EyeSpells, 16 spells, rows.txt)

## Figures and pictures
- `eye_mirror` paint figure (Blender script `models.py`, rebuilt by `build.sh`), texture `magic_kit_draft.png`. Used by reflect_iris.
- Everything else is drawn in EyeSpells.java with the shared magic textures.

## Needs code
- mark_of_sight: the hanging brand should follow the marked one for the mark's 240 ticks (now it stands where the hit was, 48 ticks).
- evil_eye, piercing_glance: the eye and marks on the target should follow it.
- seeker_eyes: only the first bolt's flight is drawn (all four eyes go along its line); the other targets get only the hit.
- hypnotic_gaze: the rings should follow a moving target; reflect_iris pane: should follow the caught one (boss hold times already shorten it).

## Sources
- `.github/wiki/eye_magic.txt`, `.github/wiki/spell_reflect_iris.txt`, `docs/magic/pages15_batch2.md`, search summaries of anibase.net (Marie Adlai). The English fandom page was not fetched; Japanese wiki not used.
- hypnotic_gaze, dazzle_sweep, silencing_gaze, watchful_circle are the mod's own; other spells without a wiki entry were drawn from the mod's description and code.

## Not happy with
- From behind the caster: mark_of_sight's flying brand and eye_strike's flying head are mostly behind him; only the frame shows round him.
- keen_sight: after the opening flourish the 30 second part is only two small glints (on purpose, so the view stays clear).
- all_seeing_eye zone: close to the caster the ground rings read as flat stripes.
- Seen only in the offline film tool, not in the game.
