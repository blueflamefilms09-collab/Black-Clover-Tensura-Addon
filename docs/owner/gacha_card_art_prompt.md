# Prompt for ChatGPT: the Gacha card designs

Cards that still show only a symbol (made by `tools/gacha_card_faces.py`): the 30 cards below. Give ChatGPT the prompt, one card at a time or in batches of 3.

## Prompt (copy everything under this line)

Make a trading-card illustration for a fantasy-anime gacha game.
- Format: portrait card, ratio 5:7, a transparent or plain dark border area is fine, at least 1024 x 1434 px. Export PNG.
- Style: anime / Tensura-like fantasy, painterly cel shading, strong rim light, a full-body or three-quarter character in the middle, a simple magical background in the colour of the rarity, an ornate frame.
- Rarity frames: SR = silver-blue, SSR = purple and gold, SSSR = crimson and gold, UR = white-gold with light rays, SUR = black and rainbow-gold with cosmic sparks.
- No text, no logos, no numbers on the card (the game draws the name and the stars). Keep the lower 15 % of the card calm so the game can put its text there.
- The character is an original design, not from any show. Give the face and body one unmistakable silhouette feature (hair, horns, cape, weapon) so the players know them at a glance.

Characters (id - name, rarity, role). Describe each in the style above, with armour and weapon matching the role:
- Hearthguard Squire (hearthguard) - rarity SR, tank
- Thornbow Scout (thornbow) - rarity SR, archer
- Dusk Acolyte (dusk_acolyte) - rarity SR, healer/support
- Ironvine Duelist (ironvine) - rarity SR, warrior
- Sparkwright Apprentice (sparkwright) - rarity SR, mage
- Mistwalker Ranger (mistwalker) - rarity SR, archer
- Emberwing Knight (emberwing_knight) - rarity SSR, warrior
- Frostweaver (frostweaver) - rarity SSR, mage
- Sunpetal Cleric (sunpetal_cleric) - rarity SSR, healer/support
- Ravenshot (ravenshot) - rarity SSR, archer
- Granite Warden (granite_warden) - rarity SSR, tank
- Tempest Dancer (tempest_dancer) - rarity SSR, warrior
- Runebound Scholar (runebound_scholar) - rarity SSR, mage
- Abyss Harpooner (abyss_harpooner) - rarity SSSR, archer
- Stormcaller Regent (stormcaller_regent) - rarity SSSR, mage
- Phoenix Vestal (phoenix_vestal) - rarity SSSR, healer/support
- Obsidian Juggernaut (obsidian_juggernaut) - rarity SSSR, tank
- Shadow Ronin (shadow_ronin) - rarity SSSR, warrior
- Starforge Artificer (starforge_artificer) - rarity SSSR, mage
- Dragonbane Templar (dragonbane_templar) - rarity UR, warrior
- Tempest Archon (tempest_archon) - rarity UR, mage
- Verdant Oracle (verdant_oracle) - rarity UR, healer/support
- Nightfall Huntress (nightfall_huntress) - rarity UR, archer
- Titan of Ash (titan_of_ash) - rarity UR, tank
- Celestial Lancer (celestial_lancer) - rarity UR, warrior
- World-Tree Guardian (world_tree_guardian) - rarity SUR, tank
- Eclipse Queen (eclipse_queen) - rarity SUR, mage
- Heavenpiercer (heavenpiercer) - rarity SUR, archer
- Primordial Dragon (primordial_dragon) - rarity SUR, warrior
- Grace of the First Dawn (grace_of_the_first_dawn) - rarity SUR, healer/support

After each image, tell me the card id so I can save it as `<id>.png` in `assets/anime_multiverse/textures/gui/gacha/`. The game reads the card face from the top-left 640 x 896 part of a 1024 x 1024 canvas, so place the finished card there, or send me the image and I will place it.
