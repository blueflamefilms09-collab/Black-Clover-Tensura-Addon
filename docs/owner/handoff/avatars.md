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

## Slice 2: Focus and Return, Orders, the awake limit

### NEW
- **Focus** (mode 4, or `/avatarpath focus <n>`): your camera moves to the avatar and your keys and mouse steer it (walk, sprint, jump, hit). Your real body stays put, can be hurt, and you are warned. Your own interactions (attack, use, break) are blocked while focused.
- **Return**: the same mode again, the key **comma** (rebindable, "Return from avatar"), or `/avatarpath return`. Ends by itself if the avatar dies, is dismissed, gets too far, you die, log out, change dimension, or the server stops.
- **Orders** (mode 5, or `/avatarpath order <n> follow|hold|guard|retreat`), saved with the avatar.
- **Awake limit**: at most 3 avatars out at once; an avatar made above the limit is born stored.

### REPLACED
Nothing.

### Admin and settings
`avatarAwake` (3), `avatarFocusRange` (48, 16 to 64). No new game rule; `/skilltest` covers the skill.

### COST (worst case)
Per focused player: one input packet up to the server each tick (about 10 bytes), one look up per tick, at most one short hit ray a second. 100 players focused = 2,000 small packets a second in, none out per tick. No quads.

### TESTS
`AvatarRecordsTest.ordersCycleAndReadBack`; smoke `avatarpath.order`.

### CAVEATS
- **Focus, steering and the camera were never tried in a game.** They need a real client; the server smoke test cannot check them.
- Focus only reaches avatars within 48 blocks (64 at most). Seeing further would mean moving the real body, which the spec forbids. Owner decision if this is not enough.
- While focused you can attack with the avatar but not break, place or use anything with it, and it uses no skills.
- Orders "train" and "work" come with growth (slice 4).
- While focused the real body does not fall or get knocked back on the server (the client only reports movement for a body it is looking through). Damage is full.
