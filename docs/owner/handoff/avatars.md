# Lane AVATARS: Creator of Avatars (hand-over text for main)

Branch `claude/lane-avatars`. Brief: `avatars_path/` (OWNER_SPEC.md wins over AVATARS_PATH.md). God of Avatars is NOT built (waits for main's word).

## Slice 1: records and bodies

### NEW
- Unique skill **Creator of Avatars** (`creator_of_avatars`): Make Avatar (press twice within 10 s), Deploy, Dismiss. Sneak + Deploy or Dismiss chooses the avatar. Dismiss takes the avatar you look at (8 blocks) first.
- Avatar records in world data (`AvatarRoster`), bodies are Tensura `CloneEntity`: own name, plain leather clothes, half the maker's health and attack, Human.
- Stored whole (wounds, gear, growth) and restored, also from an unloaded chunk; a stale body left behind is refused when it loads.
- A killed avatar is gone; its place opens after 7 real days (60 s with `avatarFastTest`).
- Sold as a Unique skill scroll by the Old Witch; rolled only for a buyer with Body Double mastered and 300,000 max EP. Skill-name colour, animated icon, advancement "More Than One Life".

### REPLACED
Nothing.

### KEPT
The old Avatar companion system (`avatar/*`, Genesis Core) is untouched. No id removed or changed.

### Admin and settings
- `/skilltest grant <player> creator_of_avatars` (and the rest of /skilltest).
- `/avatarpath list`, `/avatarpath name <number> <name>` (own avatars); `/avatarpath admin grant|list|age <seconds>|clear <player>` (level 2).
- SERVER `nusmp/nusmp-avatars-server.toml`: `avatarsPath` (true), `avatarMaxSlots` (0 = rules), `avatarFastTest` (false).

### COST (worst case)
Slice 1 places: 1, up to 3 at full mastery (the ladder adds the rest in slice 4). Per avatar out: one vanilla-tracked entity and one body save every 5 s (100 players x 3 = 300 bodies = 3 saves a tick). No mod packets, no quads of our own. Key presses: one index look up per loaded level.

### TESTS
`AvatarRulesTest` (the pack's), `AvatarRecordsTest`; smoke `avatarpath.skill/store/body`.

### CAVEATS
- The first CI run showed gear lost on store (Tensura loads equipment from its inventory container); fixed in the next push.
- Nothing was played in a game.
- Avatars use Tensura's own clone AI (follow/stay by right-click) until Orders (slice 2). Claims, PvP, teams and friendly fire are slice 8.
- Before the Carry step exists (slice 4), Dismiss keeps everything the avatar holds.
- The preview shows race and cost only: no medium or trait exists before slices 4.
- A dragon-ball wish for "any skill" can still grant it (a chosen wish, not the random pool).
