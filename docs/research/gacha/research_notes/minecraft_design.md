# Turning "Unlimited Gacha" into a Tensura-style skill (Minecraft 1.21.1 NeoForge, multiplayer)

## How does Tensura: Reincarnated structure skills, and how do add-ons register them?

### Takeaway
The player-facing skill rules of Tensura: Reincarnated are well documented on a community wiki: skill categories, learn points, Magicule costs, mastery caps, 3 slots, and Left Alt to switch modes. The developer API for registering skills from an add-on is not publicly documented anywhere I could reach. A 1.21.1 NeoForge version and an add-on ecosystem do exist, but the registration classes have to be read from the Tensura jar or an open-source add-on's code.

### Cited Findings
- Skill categories listed: Common, Extra, Intrinsic, Resistance, Unique, plus a "Unique (Sin)" bracket in the mastery table. Nullification skills are priced like Extra. Magic is learned separately, from tomes. — [Minecraft Guides: Skills System](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/skills-system/)
- How skills are obtained:
  - Common and Extra skills unlock automatically at EP thresholds, for example 8,000 EP for Thought Acceleration and 20,000 EP for Analytical Appraisal.
  - Intrinsic skills come from your race. Your Unique skill comes from reincarnation.
  - Some skills take skills from others: Predator and Gluttony steal them, Great Sage copies them, and Pride copies skill modes used on you.
  - [Minecraft Guides: Skills System](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/skills-system/)
- Learning:
  - A new skill starts in a learning state. Each press gives 1 to 5 learn points and costs 5 times the skill's normal Aura or Magicule cost, followed by a 10-second cooldown. The skill is learned at 100 points.
  - A press can backfire, giving a 10-second negative effect and removing 1 to 3 points.
  - Each skill mode needs its own 100 learn points.
  - [Minecraft Guides: Skills System](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/skills-system/)
- Magicule cost to acquire, taken from Maximum Magicule:
  - Extra or Nullification: 1,000. Common, Intrinsic or Resistance: 100.
  - Unique: 50,000 (Predator) up to 100,000 (Pride). Unique (Sin): 100,000.
  - A Unique skill from reincarnation is free. Learning fails if Maximum Magicule is too low.
  - [Minecraft Guides: Skills System](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/skills-system/)
- Mastery:
  - Gained by use. Hits and kills count double, held skills gain it every 3 seconds, and passive skills every 10 triggers.
  - Caps: Common, Intrinsic and Resistance 100; Extra 500; Unique 1,000; Unique (Sin) 1,500.
  - Benefits vary by skill: range, cooldown, or new effects. Some evolutions require a mastered skill.
  - [Minecraft Guides: Skills System](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/skills-system/)
- Controls:
  - 3 ability slots on Z, X and C, and 9 presets with 3 slots each. Only slotted skills can be used.
  - Left Alt switches modes on multi-mode skills. B opens the status menu. All keys can be rebound.
  - [Minecraft Guides: Skills System](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/skills-system/)
- The wiki page does not state which Minecraft version or loader it describes. It was last updated 14 October 2026. — [Minecraft Guides: Skills System](https://www.minecraft-guides.com/mod/tensura-reincarnated/wiki/skills-system/)
- The Modrinth listing for Tensura: Reincarnated 1.0.1.0 is Minecraft 1.19.2 on Forge, licensed ARR.
  - Its Patreon link is patreon.com/manasmods, and it links an official wiki at tensurareincarnated.wiki.gg and a Discord.
  - It names no source repository and no API, and its dependency list shows no mod names.
  - [Modrinth: Tensura Reincarnated 1.0.1.0](https://modrinth.com/mod/tensura-reincarnated/version/1.0.1.0?dep=1)
- A 1.21.1 NeoForge add-on ecosystem exists:
  - "Tensura: Starlight" is a Tensura: Reincarnated add-on for NeoForge 1.21.1 only. It requires Apothic Attributes and Sauce Lib, and adds Unique and Evolved-Unique skills plus a race.
  - Its source is at github.com/RisingEclipse/Tensura-Starlight-1.21.1, but its page documents no API.
  - [Modrinth: Tensura Starlight](https://modrinth.com/project/4VtAZzuq)
- "Tensura Wiki" is an in-game guidebook for Unique and Ultimate skills of Tensura: Reincarnated, Tensura Mysticism and Tensura Reincarnated Nightmare. Its main file is for 1.21.1 NeoForge. This confirms that Unique and Ultimate tiers exist in the 1.21.1 ecosystem. — [CurseForge: Tensura Wiki](https://www.curseforge.com/minecraft/mc-mods/tensura-wiki)
- Many other Tensura add-ons exist on CurseForge, for example Tensura: Mysticism, Elite Tensura Addon and Tensura Additions. This shows add-on skill registration is common practice, but none of the pages I read describe how it is done. — [CurseForge: Tensura Mysticism](https://www.curseforge.com/minecraft/mc-mods/tensura-mysticism); [CurseForge: Elite Tensura Addon](https://www.curseforge.com/minecraft/mc-mods/elite-tensura-mod)

### Inferences
- Suggestion: make "Unlimited Gacha" a Unique skill. Unique is the tier with the largest Magicule costs (50k–100k) and the 1,000 mastery cap. Gacha tuning (rates, roll cost, pity) can then scale with mastery the way other Unique skills gain range or lower cooldowns.
- Suggestion: use Tensura's existing mode switching (Left Alt) for the skill's sub-actions instead of inventing new keybinds:
  - Mode 1: Single Roll.
  - Mode 2: 10-Roll.
  - Mode 3: Open System Lady collection / recall summon.
  - Each mode needs its own 100 learn points, which can gate the 10-Roll behind learning.
- Suggestion: charge each roll in Magicules (MP), the native currency, and optionally require an EP threshold for higher banners. This mirrors how Extra skills unlock at EP thresholds.
- The user's own add-on already registers Tensura skills. The fastest verified path to the registration API is the user's existing skill classes, or the jar's skill registry class. Public sources do not document it.

### Gaps
- No official API docs, Javadoc, or maven coordinates for Tensura: Reincarnated 1.21.1 NeoForge were found. Its skill base class, registry key and mode API are unverified.
- I could not read the Starlight GitHub repo. The fetch service's rate limit blocked two attempts (the site itself did not refuse). It is the most likely open-source reference for 1.21.1 skill registration.
- I did not open the official wiki at tensurareincarnated.wiki.gg.
- The Minecraft Guides wiki does not confirm that its numbers match 1.21.1 rather than 1.19.2.
- Whether the Ultimate tier's rules (cost, mastery cap) differ in 1.21.1 was not found.
- How EP is calculated was not documented on the pages read.

## Gacha economy design: costs, pity, duplicates, real drop rates, multiplayer anti-abuse

### Takeaway
Real gacha games pair a very low top-tier base rate (Genshin 0.6%, Arknights about 2%) with a hard guarantee: Genshin at 90 pulls, the FGO pickup at 330. They also guarantee a minimum rarity per 10-pull and turn duplicates into progression (rank-ups or currency). For a Minecraft server, all randomness and counters must live on the server and be saved per player. That part is my own engineering suggestion; I found no source for it.

### Cited Findings
- Genshin Impact, Character Event Wish:
  - Base rates: 5★ 0.6%, 4★ 5.1%, 3★ 94.3%. Consolidated rates including pity: 5★ 1.6%, 4★ 13%.
  - Hard pity: a 5★ at pull 90. Soft pity from about pull 74 (determined by players, not official).
  - Guaranteed 4★ or higher every 10 pulls.
  - 50/50 for the featured 5★, with a guarantee after a loss. "Capturing Radiance" raises the consolidated featured chance to 55%.
  - The wiki says "pity" and "soft pity" are unofficial terms.
  - [Genshin Impact Wiki: Wish](https://genshin-impact.fandom.com/wiki/Wish)
- Genshin Impact, Weapon Event Wish: 5★ 0.7% base and 1.85% consolidated. Hard pity at 80, soft pity from about 63. The featured split is 75/25, plus "Epitomized Path", which lets the player choose which weapon to target. — [Genshin Impact Wiki: Wish](https://genshin-impact.fandom.com/wiki/Wish)
- Genshin duplicates convert to Masterless Starglitter or Stardust; maxed-constellation 5★ characters give extra. Exact amounts could not be read reliably because the wiki table was garbled. — [Genshin Impact Wiki: Wish](https://genshin-impact.fandom.com/wiki/Wish)
- Fate/Grand Order (official NA page):
  - Each 11x summon guarantees at least one ★4 (SR) card and one ★3 Servant.
  - On a pickup banner, after 329 summons without the pickup ★5, the 330th summon is guaranteed to be that pickup ★5.
  - The full rate table is only in the in-game "Summon Info" screen, not on the web page.
  - [FGO NA official banner page](https://webview.fate-go.us/2026/0901_25mdl_daily_pu/)
- FGO tutorial summon: guarantees one ★4 Servant and one ★4 Craft Essence. — [FGO NA tips](https://webview.fate-go.us/2023/0_tips/)
- Josh Bycer, Game Developer, 20 July 2020:
  - Rank-ups: where rarity isn't the main power driver, duplicate copies "rank up" a unit, so duplicates are progression rather than waste.
  - Rarity tiers: usually 1 to 6 stars. More than about 6 tiers adds little, because players focus on the top tiers.
  - Rarity-driven power has a downside: it leaves many low units useless.
  - Arknights: the 6★ rate is about 2% per pull, and its first gacha guaranteed a 6★ within 10 pulls.
  - [Game Developer: A Study on Gacha Progression](https://gamedeveloper.com/business/a-study-on-gacha-progression)
- Ars Nouveau puts a short "Familiar Sickness" cooldown on summoning another familiar. This is a cooldown pattern from an actual mod, rather than a cap. — [Ars Nouveau guide: Summoning Familiars](https://ars.guide/book/familiars/summoning_familiars/)

### Inferences
All of the following are my suggestions, not sourced facts.

- Rarity ladder of 5 tiers, mapped to Tensura flavour: Common (C), Rare (R), Epic (SR), Legendary (SSR), Mythic (UR).
- Example base rates near the Genshin model:
  - UR 0.6%, SSR 5%, SR 15%, R 30%, C the rest.
  - Hard pity for UR at 90 rolls, soft pity rising after about 74.
  - SR or better guaranteed on each 10-roll.
  - Keep the numbers in a server config or datapack JSON so server owners can tune them.
- Cost:
  - Each roll costs Magicules, for example a share of max MP.
  - Optionally a craftable "Gacha Ticket" item made from magic crystals. Crystals are already a Tensura currency; the Tensura Wiki book recipe uses a low-quality magic crystal.
  - Skill mastery could lower the MP cost per roll.
- Duplicates:
  - A duplicate summon converts into "Star Shards" of its rarity, or adds a rank-up level to the existing companion (stat boost, up to 5 ranks).
  - A duplicate item becomes shards. Shards can buy a chosen item in a shop tab of the System Lady GUI, an Epitomized-Path-style "spark".
- Multiplayer anti-abuse:
  - Roll only on the server, triggered by a C2S packet that carries no result data. The client only sends "roll, mode N" and never chooses or reports outcomes.
  - Use a server-side RNG. Store the pity counters, shard balance and daily count in a player data attachment with a codec, and set copyOnDeath(true).
  - Charge the MP cost before rolling, and reject the roll if MP is too low.
  - Per-player cooldown between rolls, like Tensura's 10-second learn cooldown, plus a configurable daily cap that resets on the server's day or real-time date.
  - Rate-limit the packet so spammed packets are ignored server-side.
  - Write a server-side log line per roll (player UUID, banner, result, pity), and optionally a /gacha history admin command.
  - Use no client-side randomness. The reveal animation should only display a result the server already decided and sent.
  - Rolls should not drop items in public. Insert results into the inventory, or into a "System Lady storage" if the inventory is full, so no items are lost and they cannot be farmed by dupe glitches.

### Gaps
- I could not read FGO's official percentage table (commonly cited as 1% ★5 Servant). It lives only on the in-game Summon Info screen, so the 1% figure is unverified here.
- I found no sourced article on anti-abuse or server-authoritative RNG for Minecraft gacha systems. That section is my own engineering suggestion.
- Exact Genshin duplicate conversion amounts could not be read reliably.
- The Mobile Free To Play duplicates article was not reachable: the fetch returned the homepage.

## Summoned companions on NeoForge 1.21.1: caps, despawn, saving, AI, friendly fire, chunks

### Takeaway
The best reference pattern is Iron's Spells' `SummonManager`. It is a central manager that tracks owner, expiry and the active batch, makes summons log out and back in with their owner, and allows one active batch per spell. On NeoForge 1.21.1, per-player summon state belongs in a serializable data attachment. Per-entity state belongs in the entity's own saved data, with `SynchedEntityData` for client-visible fields.

### Cited Findings
- Iron's Spells 'n Spellbooks (3.14.0+), `SummonManager`:
  - `SummonManager.initSummon(entity, summon, summonTime, summonedEntitiesCastData)` sets the owner, expiration and cast data.
  - Summon spells are recast spells: `getRecastCount()` returns 2, so the second cast unsummons.
  - Only one batch per spell can be active at once.
  - `SummonManager` alone handles the despawn countdown, shown on a recast bar. The old timer mob effects were removed.
  - Summons "log out and log in with their summoner", like player mounts.
  - Summon spells cannot be cast from scrolls.
  - Add-ons compile against the stable `io.redspace.ironsspellbooks.api` artifact. Spells register through a `DeferredRegister<AbstractSpell>` with `SpellRegistry.SPELL_REGISTRY_KEY`.
  - [Iron's Spells developer docs](https://iron.wiki/developers/)
- NeoForge 1.21.1 data attachments:
  - Register through a `DeferredRegister` on `NeoForgeRegistries.ATTACHMENT_TYPES`, using `AttachmentType.builder(...).serialize(codec).build()` or `AttachmentType.serializable(...)`. With no serializer, the data is not saved.
  - `copyOnDeath` only applies when a serializer is set. Entity attachments are not copied on death by default.
  - `PlayerEvent.Clone` with `isWasDeath` handles respawn versus returning from the End.
  - Access with `getData`, `hasData` and `setData`; `setData` marks the holder dirty.
  - No built-in client sync: you send your own packet.
  - [NeoForge 1.21.1 docs: Data Attachments](https://docs.neoforged.net/docs/1.21.1/datastorage/attachments)
- Entity data on NeoForge (page is for 1.21.10):
  - `SynchedEntityData` with `EntityDataAccessor` (`defineId`, `defineSynchedData`) syncs fields to clients automatically.
  - `IEntityWithComplexSpawn` (`writeSpawnData`/`readSpawnData`) sends data that is fixed at spawn.
  - `IEntityExtension#sendPairingData` sends extra packets when a player starts tracking the entity.
  - Attachments can store data on entities you don't own.
  - Caution: this page uses 1.21.10 `ValueOutput`/`ValueInput` save methods. On 1.21.1, `addAdditionalSaveData`/`readAdditionalSaveData` take a `CompoundTag`.
  - [NeoForge docs: Entity Data and Networking (1.21.10)](https://docs.neoforged.net/docs/1.21.10/entities/data)
- Ars Nouveau familiars are unlocked by a Ritual of Binding, belong to the player, and are summoned from the spellbook menu. A short "Familiar Sickness" blocks summoning another familiar right away. — [Ars Nouveau guide: Summoning Familiars](https://ars.guide/book/familiars/summoning_familiars/)

### Inferences
All of the following are my suggestions.

- Per-player cap:
  - Keep a `List<UUID>` of active summon UUIDs in the player's attachment.
  - Cap active gacha companions by rarity, for example 1 UR or SSR plus 2 lower, and make the cap config-driven.
  - Summoning past the cap unsummons the oldest companion (Iron's pattern of one batch per spell).
- Ownership: store the owner UUID on the summon entity. Prefer `TamableAnimal`/`OwnableEntity`, or Iron's approach of a manager-held owner, so vanilla follow and target goals work.
- Logout: on `PlayerEvent.PlayerLoggedOutEvent`, save each companion's data (type, rank, health) into the owner's attachment and `discard()` the entity. On login, respawn them next to the owner. This copies Iron's mount-like behaviour and avoids orphan mobs in unloaded chunks.
- Owner far away or in an unloaded chunk:
  - Do not force-load chunks.
  - If a companion's chunk unloads while the owner is online, recall it to storage when it next ticks or loads and its owner is in another dimension or too far away.
  - Each server tick, the manager drops UUIDs whose entity cannot be found.
- AI goals:
  - Use vanilla `FollowOwnerGoal`, `OwnerHurtByTargetGoal` and `OwnerHurtTargetGoal`, or Iron's-style custom equivalents.
  - Add a "guard" mode (stay near a position) toggled from the System Lady GUI, not by chat.
- Friendly fire and PvP:
  - Cancel damage between a summon and its owner, and between summons of the same owner, with `LivingIncomingDamageEvent` in 1.21.1.
  - Respect the server's PvP setting and team allies.
  - Summons should never target other players unless PvP is on and that player attacked the owner.
- Performance:
  - Keep goals cheap: no pathfinding every tick, and run target scans every 10–20 ticks.
  - Set a modest `clientTrackingRange` and `updateInterval` on the `EntityType`.
- Persistence: also save the "collection" (every companion ever won, with rank) in the attachment with a codec and copyOnDeath(true). The GUI can then show it without any entity existing.

### Gaps
- I could not confirm Iron's Spells' exact summon cap per player, or its friendly-fire and ally checks; the developer page does not cover them.
- I did not verify the summon implementations of Mowzie's Mobs, Alex's Mobs pets or the Familiars mod, and found no sources in this pass.
- Ars Nouveau's rules for active familiar counts and for what happens on logout were not documented on the page read.
- I did not find a NeoForge doc page that names the 1.21.1 damage event (`LivingIncomingDamageEvent`) or explicitly covers `FollowOwnerGoal`. Both are from my own knowledge and are unverified here.

## GUI: card-reveal screen with rarity effects, without server lag

### Takeaway
I found no sources in this pass specifically about Minecraft gacha reveal screens. The key principle is that all reveal visuals are client-only, while the server sends just the already-decided results in one packet. This is supported by NeoForge's note that there is no automatic sync, so you send your own packet.

### Cited Findings
- NeoForge has no built-in client sync for attachments, so results must be sent in a custom packet. — [NeoForge 1.21.1 docs: Data Attachments](https://docs.neoforged.net/docs/1.21.1/datastorage/attachments)
- For anything beyond automatic entity sync, NeoForge says you can always send a custom packet. — [NeoForge docs: Entity Data and Networking](https://docs.neoforged.net/docs/1.21.10/entities/data)

### Inferences
All of the following are my suggestions.

- Flow:
  1. The client presses the skill (mode "10-Roll").
  2. A C2S packet is sent.
  3. The server validates, rolls, applies the results, and sends one S2C payload with the list of `(rarity, resultId)`.
  4. The client opens a System Lady style `Screen`.
- Reveal: cards are face-down, and click to flip or "skip" reveals all. Colour the card border and glow by rarity, and give UR a rainbow or gold shimmer drawn with `GuiGraphics` blits plus a time-based alpha or scale tween. No shaders are needed.
- Sounds: play client-side sounds per rarity, for example rising notes or `SoundEvents.PLAYER_LEVELUP` for SSR and `UI_TOAST_CHALLENGE_COMPLETE` for UR. Use `Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(...))` so only the roller hears them.
- World particles:
  - After the screen closes, a server-sent particle burst at the player's position (`ServerLevel.sendParticles`) can mark UR or SSR results for nearby players.
  - Keep it to one call with about 30–60 particles, and only for SSR and above, to limit network traffic.
  - Summoned companions appear with a one-time particle ring.
- Avoid:
  - Post-processing shaders, which can break on Iris or Oculus or low-end GPUs.
  - Per-frame packets.
  - Rendering 3D entity previews for all 10 cards at once. Render the entity model only on the focused card, with `InventoryScreen.renderEntityInInventory`.
- As the user requested, no chat or actionbar feedback: all feedback goes through the screen, sounds and particles.
- Accessibility: show the rarity as a text label (C/R/SR/SSR/UR) on each card as well as its colour.

### Gaps
- I did not find or verify any mod source or article on gacha or card-reveal screens in Minecraft, client particle budgets, or shader pitfalls. That section is entirely my own engineering suggestions.
- I did not verify the exact 1.21.1 names of `SimpleSoundInstance.forUI`, `InventoryScreen.renderEntityInInventory` or `ServerLevel.sendParticles`, and did not check how the `GuiGraphics` API changed in 1.21.1 compared with later versions.
