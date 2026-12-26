# Realm portals (6.1.0)

Preview (schematic, not a game screenshot): `docs/previews/realm_portals/now_vs_new.png`, made by `python tools/realm_preview/preview.py`.

## What was wrong
- Natural tears were rolled for every player every 3 minutes at 35 % with a 48 block gap and a 24 tear cap, so on a server with many players they appeared everywhere.
- The look was a jagged slit drawn as two crossed planes plus a glow quad: the planes interpenetrate and blend over each other, and neighbouring tears blended into one another.

## What changed
- Server (new keys, so old config files get the new defaults): `realms.maxTears` 4 (was a fixed 24), `realms.tearSpacing` 300 blocks (was 48), `realms.tearRollMinutes` 30 (was 3). `tearChance`, `tears` and the Gate Sigil are unchanged; the hard cap of 24 stays.
- Client (looks only, `anime_multiverse/realm-portal-client.toml`): `realm.frameStyle` true (default) draws End-portal-frame style: a ring of 12 End-portal-frame models with their Eyes, a 3x3 End-portal surface, a light column in the realm's colour. A Gate Sigil gate already stands on a real ring of 8 blocks, so only the surface and column are drawn on it. false = the old rift slit. The frames are drawn, not blocks: nothing to collide with, nothing to break.
- Entering is unchanged: stand on the surface (1.6 blocks of the centre).

## Cost
Server: nothing per tick (the roll is once a player per 30 minutes). Client: 12 block models and 5 quads per tear, only within 64 blocks, at most 8 tears a frame.
