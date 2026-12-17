# Contributing

The short version of the ground rules (the full list is in [`CLAUDE.md`](CLAUDE.md)):

- **Add the new, keep the old.** Do not delete or replace content unless asked; new enum entries go at the end, old data ids stay registered.
- **Version every change** as MAJOR.MINOR.PATCH in `gradle.properties`, `src/main/resources/META-INF/neoforge.mods.toml`, `README.md` and `LIBRARIES.md`, and write a `CHANGELOG.md` entry (NEW / REPLACED / KEPT, cost, tests, caveats).
- **Server-friendly and lag-free.** The server decides, the client only draws; per-player state by UUID; bounded work per tick and bounded packets.
- **Admin way to test everything new:** a command or a `nusmp...` game rule, plus advancements under the right series tab.
- **Weapons** get Tensura engravings and a Better Combat file; models are made in Blender or Blockbench in a blocky Minecraft style.
- **Before pushing:** run the tests (`./gradlew test`); CI also runs a dedicated-server smoke test. The mod jar must stay under 450 MB.
