# Magic effects and sounds: the owner's rules (by voice, 2026-12-26)

These hold for **every** effect and sound in the mod with any tie to magic: every skill, race, relic, Djinn, boss, grimoire and mix. Put them into every new prompt.

## Look
- Real magical VFX like a big-budget fantasy game: a triple-A Souls-like, Skyrim, Baldur's Gate, D&D. Real 3D, no flat pictures. See `3D_MAGIC_RULE.md`.
- You see the element first. Lightning shows lightning, water shows water. No bubbles, birds or grey potion swirls on a magic they do not belong to.
- Choose a small particle by the element, never by colour: `UpgradeParticleOptions.dust(rgb)` turns every blue into bubbles and every pale blue into snowflakes. For a plain glow use `UpgradeParticleOptions.of("mote", rgb, size)`.
- Not everyone flies with wings. Some are carried or pushed by their element, and you can see it.

## Sound
- Every magic gets its own **custom** sound that matches its element and what the picture does. Same quality bar as the look.
- Lightning: like Thor calling lightning down on himself, or Shazam being struck: the tear, the crack, the blow, the thunder rolling away.
- Water: splooshing and splashing round the player.
- Sounds must be easy on the ears: no piercing whistle, no hiss, no sudden full volume. Compare the loudness with a normal game sound. Bubbles in water die away within 5 to 30 milliseconds; if they ring longer they turn into a shrill whistle.
- Lightning needs sharp cracks and zaps on top. Mostly deep bass sounds like far thunder, not like lightning.
- **Do not use ElevenLabs** (the owner needs it for something else). Make the sounds in code; working example: `tools/audio/djinn_act_sounds.py` in the mod.
- No stock Minecraft sound as the main sound of a magic.

## Light on the game
- No big FPS drop and no lag spike when a power is used.
- Pictures: about 600 quads for one spell, never over 1,400. Nothing new is made in memory while drawing. Far away: less detail, then nothing.
- Every effect obeys the quality players can turn down: `VfxQuality` LOW / MEDIUM / HIGH, read with `PerfSettings.vfxQuality()`.
- Sounds: mono .ogg, under 64 KB, one sound for a whole move instead of ten small ones. Long loops are streamed.
- No loading or heavy work in the tick a power starts.
- Measure it before calling it done, and say what was not measured.
