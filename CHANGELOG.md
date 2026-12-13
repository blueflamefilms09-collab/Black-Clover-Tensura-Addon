# Changelog

## 5.77.0: boss bars no longer stack a second old bar under the custom one

**FIXED**: a boss that owns two boss events (an arc's own bar and its family's bar) showed the custom bar and a plain/old bar of the same name drawn over each other. The custom stack now skips a plain bar whose name matches a bar that has a custom style (`CustomBarOverlay.shadowed`). Other bars are untouched.

**NEW**: `tools/boss_bar_compare.py` writes `docs/previews/boss_bars/compare.png`: vanilla, the OLD animated bar and the NEW custom bar side by side for the same boss. To go back to the old bar set `bossbar.custom=false` in `config/nusmp/nusmp-bossbar-client.toml`.

**KEPT**: both bars, every setting. Cost: one scan of at most a few bars per frame.

**Caveats**: I could not see the overlap in a game; the fix covers the duplicate-event cause. If the overlap you saw was something else (another HUD piece over the bar), tell me where on screen.

## 5.76.1: fixes for 5.76.0 (its build failed three look tests)

**Fixed**: the look tests now know the Witch Queen's `witch_queen` look (23 looks; pocket and realm boss profiles count as wearers); her phase 2 and 3 glow textures now differ from phase 1 (brighter, more violet). No game behaviour changed from 5.76.0, which was never released: everything in its entry ships here.

## 5.76.0: the Witch Queen wears her new model, realm tears are real rifts

**NEW**
- Realm tears and gates (Witches' Forest, Hidden Sea Temple) are drawn as real rifts, like the dungeon rifts: jagged slit, nebula core with parallax, rim, forking strands and drifting shards. Violet over forest green for the Witches' Forest, aqua over deep blue for the Sea Temple. Server sends the tears within 80 blocks once a second (`RealmTearNet`), the client draws them (`client/realm/RealmTearClient`).
- Look `witch_queen` in `abyssal/looks.json` (the `arc_witch_queen` model: geo, animations and glow texture copied to `abyssal_witch_queen_p1..p3`); test `RealmTearNetTest`.

**REPLACED**
- The Witch Queen boss profile names look `witch_queen` instead of `lich`.

**KEPT**
- The `lich` look, the spark bursts of the tears, every tear rule and setting; the dungeon rift drawing is the same code now shared (`MegaRiftRenderer.draw`).

**Cost**: at most 24 tears per server, one packet per player per second only while a tear is within 80 blocks (about 25 bytes per tear); client draw is the rift renderer's budget (1536 vertices a tear at full detail, nothing past 84 blocks).

**Caveats**: the portals use the dungeon rift textures tinted by realm, not bespoke anime art; the Queen's three phases share one model (captions differ). Nothing here has been seen in a game.

## 5.75.0 - Designs for the witches and the Witch Queen

NEW: real character models (art kit, tools/arc/char_*.py) for the Witches' Forest folk, who had only the plain villager body: Elder Witch, Herb Witch, Broom Witch, Young Witch, Akimo, Elvira Aguirre, Samantha Kravitz, Dominante Code. The village NPC renderer picks `arc_<id>` models by character id, so they appear without code. Each has its own face, hair, outfit, hat or veil and prop (staff, wand, hammer, orb, grimoire), glow colour and clips.
NEW: the Witch Queen model `arc_witch_queen` (blood-red and black gown, crow-feather mantle, crown of thorns, white hair with a red streak, red eyes, a thorn halo, the Lifeblood Scythe).
NOT WIRED: the Witch Queen fights as a Labyrinth Guardian body, which draws abyssal looks, not arc models: her new model exists and is previewed but she still wears the old body in game until a look entry is made for her (next).
REPORT: made with the code-driven art kit (Pillow painter + cube rig), not hand-modelled in Blender or Blockbench, which cannot run here: a fallback. The designs are mine (the source gives the village folk no art); previews in docs/witch_designs_previews/ and docs/previews/grimoire_5_73/.
TOOLS: the render preview tool now lists WingFrame (its compile was broken).
COST: NPC models are 40 to 60 cubes each, one NPC at a time per spot; nothing per tick.

## 5.74.0 - Wing Cyclone, victim hit-stop, devils' own flavour

NEW: Kamui mode "Susano'o: Wing Cyclone" (while Susano'o stands): foes within 8 blocks are pulled in and cut for 25 each, with a shake and FOV pinch. Cost 700, rest 600 ticks (halved by both eyes).
NEW: hit-stop on the victims: the slam and the cyclone freeze the foes they hit for 4 ticks (the game itself is never paused).
REPLACED (trial.hard): the High/Supreme trial devil's curse now follows its attribute: Gravity crushes you down and slows, Time slows you and your hands, Spatial throws you to another spot, Flame sets you on fire, others keep the weakness / darkness / wither curse.
NOT DONE: ribbon trails and the lock-on camera (client-side camera and ribbon work I will not add blind); Escadosa-style balance beyond the blow cap.
COST: one foe query and at most the foe cap of hits per cast; nothing per tick.
CAVEATS: not seen in a game.

## 5.73.1 - fix: particle scan

FIXED: the devil trial casts used vanilla particles the particle scan forbids; they now go through the mod's Fx system (codemod). Builds 5.71.0 to 5.73.0 failed on this or the missing setting; this build carries all of 5.71 to 5.73.

## 5.73.0 - Grimoire pages: new page design

REPLACED (in the open revamp book; the old texture `page_runes` stays for the classic book): the page art is redesigned: the same sigil header centred at the top of BOTH pages, above ruled spell-text lines, a thin ornamental border with corner marks, tinted with the book's trim metal (tools/gen_page_runes2.py, hand-coded with Pillow).
NOT DONE: spell names on the flipping pages. The open book is a baked, cached model: putting a live spell name on it needs a per-spell dynamic page texture and a model variant per spell, which I will not add blind (it would multiply the baked models). The big turning ring behind the book is a separate effect (GrimoireRevampFx) and was not changed: if that ring is the "rune" you meant, say so and I will move it or remove it.
CAVEATS: not seen in a game. "Shotgun": the only match in the repo is the Iron Shrapnel page text ("like a shotgun blast"); there is no shotgun item or skill, so nothing was built: tell me what it should be.
COST: none (one more 64x64 texture in the atlas).

## 5.72.1 - fix: 5.71.0 did not compile

FIXED: the new `trial.hard` setting was not declared (Phase2Config). 5.71.0 (harder devil trials) and 5.72.0 (Susano'o body) ship in this build; their notes below stand.

## 5.72.0 - Susano'o body, impact shake

NEW: Susano'o is now a body, from your art: a tall translucent turquoise armoured giant around the user (ribcage with the player inside, big shoulder plates, long arms that sway, a crowned and horned head, a forehead plate, glowing red eyes), a tiled scale-armour texture, a faint glow pass, a slow bob. Everyone nearby sees it (it follows the server's Susano'o timer, up to 1 s late).
NEW: impact weight: Susano'o's awakening, the fourth-hit slam and the Space-Time Tear shake the camera (existing VfxShake, fading with distance) and pinch the field of view for a few ticks (one small packet to players within 48 blocks, only on those events).
REPORT: the body is a CODE-BUILT cube model and a Pillow-drawn texture, a fallback: Blender and Blockbench cannot run here, so it is not a real modelled mesh. The art's spiky flames, the Kamui shuriken on the shoulders, wing cyclone and hand details are NOT in it.
NOT DONE: true hit-stop (the game is not paused; the FOV pinch stands in for it), ribbon trails, lock-on camera, the wing cyclone move.
COST: 15 boxes (about 90 quads) twice a frame per visible Susano'o, skipped beyond 48 blocks; no per-frame allocation. Not seen in a game: the scale and placement may need a nudge.

## 5.71.0 - Devil trials: harder, and the devils cast

REPLACED (behind `devil.phase2.trial.hard`, false = the old trial): in a trial fight no single blow can take more than a share of the devil's health by rank (Mid 20 %, High 8 %, Supreme 4 %), so one overpowered sword like Escadosa no longer ends a high devil in a few hits; a Supreme devil now takes at least 25 blows. Mid, High and Supreme devils also cast at you: a bolt (Mid), plus a quake with knock-up and slow and a curse of weakness, darkness and wither (High), plus Doom (Supreme): a ring is marked on the ground and lands a second later, step out of it. Casts every 6 s / 4 s / 2.5 s.
KEPT: Low devils, health and attack numbers, the impress and win rules, the boss bar.
COST: one target (the caller), no scan; a cast is a few particles and one hit every 2.5 to 6 s per trial; at most 4 trials on the server.
CAVEATS: not seen in a game; the numbers are my first pass and need a play test. The devils cast their own set, not each devil's own arts (Gravity, Time, ...) yet.

## 5.70.1 - fix for 5.70.0

FIXED: the eye layer used an emissive render type that the SafeAdditive source scan forbids outside its helper; it now uses the normal translucent type drawn at full brightness (same look, black pattern stays visible).

## 5.70.0 - Sharingan eye visuals

NEW: the Sharingan shows on the face of the owner, for everyone nearby. Two glowing eye quads on the head: 1, 2 or 3 tomoe by stage (the free 3-Tomoe passive shows 2), the Kamui pinwheel on a Mangekyo right eye, its mirror pattern on the left, and one combined star when both eyes are awake. Six 16x16 textures (tools/gen_sharingan_eyes.py), a client layer (client/sharingan), and one small packet (SharinganNet).
COST: server: one check per owner per second, a packet only on a change and every 10 s while the eyes show, to nearby players only. Client: 2 quads per eyed player, skipped beyond 32 blocks, invisible or spectating; table capped at 256.
REPORT: the textures are drawn by a Pillow script, not in an art app (coded fallback). Not seen in a game: the quad position on the face and the pattern look may need a nudge.
NOT YET: a client toggle for the overlay, the Susano'o body, hit-stop, camera shake, trails.

## 5.69.0 - Canon Grimoires are real grimoires

REPLACED: a Canon Grimoire (the boss-drop book of Dante, Vanica, Zenon, Lucius, the Devil Avatar, Goliath, the Charybdis Spawn and the arc bosses) no longer lends Tensura unique skills. Right-click binds it as your grimoire with the magic of the character it is named after (Dante Gravity, Vanica Blood, Zenon Bone, Lucius Soul, Goliath Earth, Devil Avatar Demon Fire, Charybdis Spawn Water; arc bosses use their roster magic), in that character's canon book look, like the creative canon grimoires.
KEPT: the old skill lending, behind the new setting `charter.asGrimoire` (false = the old behaviour); it also still applies to any character that has no magic. Drops, locks and the one-per-world rule are unchanged.
RULES: you keep the grimoire you already have (message, book kept); Kotodama needs Zagred's defeat as before; the book is used up only after the grimoire is given.
COST: nothing new per tick; the lending pass now skips these books.
CAVEATS: not seen in a game; Floor-boss magics (Earth, Water, Demon Fire) are my pick; the eye visuals are still coming next.

## 5.68.1 - fixes for 5.65.0 to 5.68.0 (their builds failed on source-scan tests)

FIXED: DevilSwitch no longer holds a static collection type (the devil source scan); the Grimoire's devil mode names use three literal lang keys that are in the lang fragment (GuideP2 scan); the Kamui dimension has its own dimension type file and is listed in DimensionAudit and docs/compat/maps.md. No behaviour change. Because 5.65.0 to 5.68.0 did not build, THIS release is the first one that contains the devil switching, the Grimoire devil modes, the closed book gap, Kamui and Susano'o, and the Genesis Seed recipe.

## 5.68.0 - Genesis Seed recipe

NEW: a crafting recipe for the Genesis Seed (the catalyst that lifts a relic to Genesis grade). There never was one in the git history, so this is new, not a return: 4 hihiirokane ingots at the corners, 4 echo shards on the edges... exactly: hihiirokane / echo shard / hihiirokane over high magisteel / nether star / high magisteel over hihiirokane / echo shard / hihiirokane (4 hihiirokane, 2 high magisteel, 2 echo shards, 1 nether star). KEPT: the item, the tier ritual, its cost. Not gated by a setting (a catalyst is not a relic). The Devil's Core still has no recipe; say if you want one too.
CAVEATS: not seen in a game; the ingredients are my pick (Tensura's own ingot ids, as the Hammer uses).

## 5.67.0 - Mastered Mangekyo Sharingan: Kamui (stage 4)

NEW
- Ultimate skill "Mastered Mangekyo Sharingan: Kamui", given when both eyes are awake. Both eyes halve every rest. Modes: Kamui Vortex (you and up to 8 foes within 4 blocks are pulled into the new Kamui dimension, a black floor with eight black pillars; back after 60 s, or at logout), Kamui Portal (a gateway for you and nearby players to where you look, up to 64 blocks; mastered and sneaking: to your respawn point in any dimension), Spatial Severance (cancels a target's levitation, invisibility and Kamui and blocks its Kamui for 10 s; sneaking: one Kamui Shuriken), Kamui Step (phase through walls, up to 8 blocks; the Mangekyo's Right Eye does it too when sneaking).
- Susano'o (from the Storm 4 notes): a 60 s awakening with a shockwave that pushes foes back, invulnerability frames at the start, 75 % damage reduction (super armour), flight, a turquoise aura, and a 4-hit twin-blade string (cross-slash, cross-slash, launch, slam). While it stands: Chakra Dash, Kamui Shuriken Barrage (up to 5 targets, pulling inward), Kamui Lightning Cutter (a dash through walls and projectiles hitting up to 10), Space-Time Tear (3 hits on everything within 6 blocks of the target).
- The Mangekyo now comes from killing a Kakashi, another Sharingan owner, any name-tagged mob or a mob that has an owner (follower), as you asked.
- New dimension `anime_multiverse:kamui`, icon, lang. Setting: the existing `sharinganTomoe`.
COST: one entity query per cast (at most the foe cap), at most 8 pulled and 10 hit; a once-a-second tick per Kamui owner; a table of at most 64 pulled entities checked once a second. The platform and pillars (about 1300 blocks) are built once, the first time the dimension is used.
NOT YET: the eye visuals, the Susano'o as a body (it is an aura and effects for now: a giant model needs Blender), hit-stop, camera shake, ribbon trails, the Kamui black-and-blue lightning look, the Kamui shuriken as a flying object, the lock-on camera.
CAVEATS: not seen in a game; the dimension reuses the arena's type (no sky, void) and its first creation may lag a moment; Kamui Portal in the mastered mode goes to your respawn point, which is my reading of "any known dimension".

## 5.66.0 - Grimoire open book: the gap closed

REPLACED: the open revamp grimoire's page blocks now start next to the spine (they began 1.75 model units away at every opening, a 3.5-unit gap); the gap now closes as the book opens further (0.45 / 0.9 / 1.75 units from the spine at the three steps, the smallest the turned halves allow without crossing). The glowing rune quad follows the pages. The old mesh is kept as `grimoire_revamp/revamp_mesh_v1.txt`.
NOT DONE: the sigil/rune placement above the spell text, a better page design, and spell names on the flipping pages (they need a new page texture and per-spell text on the model, which I cannot paint or bake here; I need your pick below). The remaining dark strip is the book's spine seen between the two halves.
CAVEATS: not seen in a game (the mesh edit was done by script, Blender cannot run here); the big ring behind the book is a separate effect and may still show faintly.

## 5.65.0 - Devil contracts: switching, capacity for creative, arts inside the Grimoire

NEW
- Switch the active devil among the contracts you hold: `/devil switch [devil]` (no name = the next one) or the new Grimoire mode "Switch Devil". Refused while a devil is let in or the union runs; 60 s rest. The active devil sets the contract's tier, attribute and stats; the others stay held.
- The Devil Magic arts are now modes of the Grimoire skill: "Devil Art" and "Double Art" (same price, cooldown and damage as before) appear after the old modes once you hold a contract. Setting `devil.capacity.artsInGrimoire` (default true).
- The capacity (10 points: two High at most, or a Supreme plus a Mid) now holds for creative players too; the setting `devil.capacity.creativeBypass` (default false) brings the old bypass back.
REPLACED: Devil Magic is no longer newly granted as a separate skill (artsInGrimoire on); anyone who already has it keeps it. KEPT: the old four/five Grimoire modes, the rituals, every contract, Devil Bond.
COST: a ledger read and three field writes per switch; the arts are the old arts. NOT YET: harder devil boss fights (next release).
CAVEATS: not seen in a game. I could not reproduce three High devils in code (the capacity check runs when a ritual is signed), the likeliest cause was the creative bypass; if you stacked three in survival, tell me how (which devils, which way).

## 5.64.0 - Sage-Forge Hammer skills: Lord of the Forge and Forge Anvil

NEW: the first player to hold the hammer binds it (their UUID is stored on the stack) and learns two Ultimate skills. Lord of the Forge (class LORD, 6 modes: Forge Vault, Reforge, Refine, Synthesis and Separation, Engrave, Separate) works only while Forge Anvil is learned and the bound hammer is in the main hand. It uses Tensura's own menus (spatial storage, uncrafting, refining, enchant synthesis, enchant library), so their rules and blacklists are Tensura's. Forge Anvil is an empty Ultimate that holds the hammer's second Ultimate slot. Cooldowns: Vault 0, Reforge 1 min, Refine 2 min, Synthesis 15 min, Engrave 45 min, Separate 20 s, down to 70 % at full mastery. Ore Separate gives x2 drops (x3 mastered). Code from the hammer pack, wired in. Icon: the hammer. Settings `forgeSkills` (default true) and `forgeCooldownScale`. New access transformer `META-INF/accesstransformer.cfg` (ServerPlayer container counter, for Reforge).
KEPT: the hammer weapon, its recipe and its 1-of-1 rule. COST: one main-hand check per player every 40 ticks; a press is one skill lookup plus Tensura's own menu open.
CAVEATS: not seen in a game; this is the first compile against Tensura's menu interfaces (taken from the pack's bytecode notes), so CI may need a fix; the cooldown starts when a menu opens; the AT is new to this repo.

## 5.63.0 - Mangekyo Sharingan (stage 3)

NEW: unique skill Mangekyo Sharingan. A mastered Sharingan owner who kills a custom-named (name-tagged) mob awakens one eye, Right or Left at random, and the skill. Right eye: Kamui Phase (10 s untouchable, 60 s rest). Left eye: Kamui Snipe (a ray up to 64 blocks, 40 damage through the normal damage clamp, 20 s rest). Mode 3 spends a Phase 2 eye taken with Take Their Eyes to awaken the other eye. Icon: the Sharingan recoloured violet. Behind `sharinganTomoe`.
KEPT: the Sharingan and everything before. COST: one death-event check; a snipe is one entity box scan along a 64-block line, cooldown 20 s; phase is a timestamp. 
NOT YET: walls/Kamui dimension, pulling others in, portals, Spatial Severance, Shuriken, Susano'o, the combined Mastered Mangekyo, the eye visuals. CAVEATS: not seen in a game; "named subordinate" is my reading (a name-tagged mob), change it if you mean something else; skill name and modes use fallback text, no lang file entries.

## 5.62.0 - Sharingan: Take Their Eyes (stage 2)

NEW: fourth Sharingan mode "Take Their Eyes" (needs the mastered Sharingan, toggle). While armed, killing a Kakashi boss or another Sharingan owner harvests one eye; eyes from a Phase 2 Kakashi or a player are counted separately for the Mangekyo stage. Stored per player (persistent data), server side, behind `sharinganTomoe`.
KEPT: everything else. COST: one death-event check, early return unless the killer is armed. NOT YET: the Mangekyo that spends the eyes, Kamui, Susano'o, the eye visuals. CAVEATS: not seen in a game; the victim keeps their skill (no theft); the counters have no use yet.

## 5.61.0 - Sharingan tomoe stages (stage 1 of the Sharingan spec)

NEW
- The Sharingan now grows with its mastery: 1-Tomoe (20 % dodge, +15 % mastery gain), 2-Tomoe from 40 % mastery (25 %, +20 %), mastered 3-Tomoe (50 %, +25 %). Each dodged blow trains it.
- Open eyes drain 0.244 % of your Aura and Magicules per second and close by themselves when either runs dry.
- A third mode, "3-Tomoe Passive" (needs the mastered Sharingan): a toggle that keeps the 2-Tomoe dodge and mastery gain on for free, eyes closed, no drain.
- Setting `sharinganTomoe` (server, default true); false = the old flat 20 % dodge without drain. Pure test `SharinganRulesTest`.
REPLACED: the old flat 20 % dodge number (kept behind the setting). KEPT: the eyes mode (30 s, 90 s rest), Read, the Kakashi eye-rip grant.
NOT YET BUILT (next stages): Take Their Eyes, Mangekyo Sharingan (left/right eye, Kamui), Mastered Mangekyo (Kamui vortex/portal/severance, Susano'o), the eye textures and emissive overlay (need art tools that cannot run here).
COST: one tick check per Sharingan owner (a cheap return unless a second has passed and the eyes are open), one existence read and write per second per open-eyed player; no packets, no entities.
CAVEATS: not seen in a game; 40 % for 2-Tomoe is my choice (the spec gave no threshold); the 0.244 % drain also applies in the boss fights.

## 5.60.0 - Beast Will slot (a relics slot for passive Beast Wills)

NEW
- A Curios slot "Beast Will" (one slot, with the other relic slots on the player): put a Beast Will Core in it and you get only that will's small passive bonuses (the will's own passive list, cut to the system's hard caps). The core is not absorbed or used up, there is no form, strain, cost or mastery; taking it out removes the bonus. Own modifier ids (`bwslot/...`), so it never stacks with or replaces an absorbed will; if that same will is your active form the slot adds nothing. Setting `beastwill.rules.beastWillSlot` (default on).
KEPT: absorbing cores, the forms and every old rule. COST: one Curios read per player every 2 s (shared cache), at most ~20 modifier writes when it changes; no packets.
CAVEATS: not seen in a game; the slot uses the generic Curios icon and the core's tooltip is unchanged; a will's passive may be zero for some wills.

## 5.59.0 - Floating Castle arc: the pack and its pure rules (stage 1)

NEW
- The owner's floating_castle_arc pack is in `docs/design/floating_castle_arc/` (master layout, Zagred's two grimoires, canon notes, image prompts, 19 boss drop tables as md + json, the layout picture; the reference images are not copied).
- `ZagredArcRules` (Kotodama vs spell power, the heart pincer, Conquering Eon, the flood height, the act order) and `ZagredGrimoires` (Basic 6 Words x1, Genesis 18 Words x5 to x10) with `ZagredArcRulesTest`: pure code from the pack, nothing calls it yet.
NOT built (the pack's build order, one release each): the drop tables (317 new item ids; also `SignatureTable.MAX_EXTRAS` 6 to 32 and a `SignaturePlan.MAX_PIECES` cap of 12 per kill that conflicts with 33-row tables, a decision for you), the grimoires, Zagred arc mode, Licht and Dark Elf Patolli, the floating dungeon, the new bosses.
KEPT: everything. COST: none (no game code reads it). CAVEATS: the two classes were compiled and tested by the pack's author only here and in CI.

## 5.58.1 - Fix: the Sage-Forge Hammer recipe

- The 5.58.0 build failed RelicExclusivityTest (no recipe may name a relic). The hammer's recipe is now an explicit exception behind the server setting `sageHammerCraftable` (default on; off = no recipe), like the Devil Contract. Nothing else changed (5.58.0 never got a release).

## 5.58.0 - Sage-Forge Hammer (the owner's gift weapon, one of one, craftable)

NEW (from the owner's god_forge_hammer pack)
- The Sage-Forge Hammer: a God-grade two-handed hammer relic (227.5 damage), the pack's 3D mesh and skins (made in Blender by script, not by hand in the app), 32 px icon, Better Combat hammer attributes, Tensura engravings (crushing, sturdy, magic weapon, barrier piercing), one active ability Forge Strike. It is a relic, so the God of Order's ledger makes it a 1-of-1 (a second copy is a duplicate and is taken).
- Craftable: hihiirokane ingot x2, high magisteel ingot x4, netherite block, nether star (`recipe/sage_forge_hammer.json`). The ledger still allows only one valid copy per world: a second craft is judged a duplicate.
NOT built yet (stage 2): the pack's two Ultimate skills (Lord of the Forge with its six modes, and Forge Anvil), which need Tensura's menu classes and an access transformer; they are written but uncompiled in the pack.
KEPT: everything else. COST: one more relic definition; no tick work. CAVEATS: not seen in a game; the damage, the recipe and the ability are my picks (the pack left them open): tell me what to change.

## 5.57.0 - Zagred's written aura (first pass of "make the boss better")

NEW
- While Zagred fights he wears a living aura of written words: a following word halo plus a glyph ring under him that grow with his act (pale at the Reader/Speaker, indigo at the Author, red at the Gates), and from the Judge on text rises from the floor around him. Reuses the boss's own effect shapes; setting `zagredAura` (default on) turns it off. Looks only: no damage, moves or stats changed.
KEPT: all 14 moves, the AI, the numbers and every old effect. COST: one to three effect packets per three seconds to nearby players only, no tick scan. CAVEATS: not seen in a game; this is a first pass. NOT built: new moves/Words, a new model or texture (needs Blender/Blockbench, which cannot run here), new magic. Those need your pick; see the proposal in the hand-over message.

## 5.56.0 - /devil pack (read-only listing)

NEW
- `/devil pack` lists the 65 pack devils by rank; `/devil pack <id>` shows one devil's magic, own-magic buff, arts and ultimate. Anyone may use it; it changes nothing.
KEPT: everything else, including the 26-devil roster and all ids. COST: one command call prints at most ~80 lines; no tick work, no packets. CAVEATS: not seen in a game; roster rank alignment (Liebe, Megicula ...) is still NOT done and is the next release.

## 5.55.0 - Devil pack loader (data only)

NEW
- `devil/pack/DevilPack`: reads the owner's 65-devil pack (25 Supreme, 25 High, 13 Mid, 2 Low; 408 arts) from `data/anime_multiverse/devil_pack/` (index plus one magic file per devil) into an immutable read-only registry: rank, capacity points, own-magic buff, arts, ultimate. Bad rows are skipped and reported, never thrown.
KEPT: the 26-devil roster, all ids, contracts and saves untouched. COST: one lazy read of ~330 KB on first use, no tick work, no packets. CAVEATS: nothing calls it in the game yet; NOT built: the arts' effects, roster rank alignment (e.g. Liebe/Megicula), the separate Devil page set, the darkened cover looks, `/devil` listing.

## 5.54.0 - Djinn damage now follows the grade

REPLACED (old behaviour kept behind `damage.djinnGradeScaling = false`)
- A Djinn's hit used to depend only on its rank (4,000-8,000). Now the grade sets the base of a full swing and the rank adds up to +3,000: light (Legend) 2,000-5,000, dark (God) 4,000-7,000, Genesis 6,000-9,000 (Genesis is in the maths and tests; no Djinn is Genesis yet, the temporary Djinn weapon has no tier). The floor of a full swing is the grade's base. Applies to the Djinn weapon swing, the bearer's blows and Extreme Magic. The 10,000 global cap, the PvP rule and charge scaling are unchanged.
KEPT: everything else. COST: one extra compare per Djinn hit; no packets, nothing per tick. CAVEATS: not seen in a game; numbers are starting values (constants in `DamageScale`), tell me if they feel off.

## 5.53.0 - Devil contracts: capacity and the darkened five-leaf

NEW
- Any devil contract (not only High and Supreme) darkens the signer's grimoire into a five-leaf (Spade: triple spade); the magic, pages and mastery stay (setting `devil.capacity.darkenOnContract`).
- Capacity: every devil has a point value (Low 1, Mid 2, High 5, Supreme 7); contracts may not add up to more than the capacity (10, `devil.capacity.points`), at most 6 Low and 3 Mid. A signing that would go past it is refused with the reason and the offer stays open (`devil.capacity.enabled`). A full set of 6 Low devils blocks any High or Supreme.
- The Sigil of Ascension no longer takes a four-leaf to a five-leaf without a devil contract (creative and admin routes unchanged).

KEPT: everything else; the old grimoire pact; the phase 2 stacking rules still apply on top. COST: one ledger read and a few compares per signing; no tick work. CAVEATS: not seen in a game; NOT built yet: the per-devil magics (waiting for the design pack), the separate Devil page set, the merge-list text, the Djinn/spirit exclusivity, the four missing devils, reverting the cover when a contract is severed. The point values are my proposal.

## 5.52.0 - Fix: Sigil of Affinity and Sigil of the Second Book

FIXED
- Sigil of Affinity: right-click now shows a clickable list of every magic in chat (setting `rebirth.affinityMenu`, false = old click-to-cycle); the choice is kept on the sigil (`/multiverse affinity <magic>`), sneak + right-click binds it. Before, you only cycled blindly through the list on the action bar, and a sneak-click on a fresh sigil just moved to the next entry.
- Truly-unique / unique-skill rules: when the server refuses a magic another player already holds, the old code had already deleted your grimoire and gave you nothing. Now the grant is checked: your grimoire and skill come back unchanged, you are told why, and the sigil is kept (Affinity deletes the old book only after the new one is in). Applies to every grant of a grimoire (`GrimoireAcceptance.grantExactChecked` / `grantExtraChecked`).
- Sigil of the Second Book: no longer depends on the Tower Wizard setting, the Grimoire Summons or the questionnaire (setting `rebirth.secondBookDirect`, default on; false = the old summons route). It checks the same rules (grimoire of 4+ leaves, resolve, cooldown) and gives the second grimoire at once, with your first cover, in a random magic different from your first that the server lets you hold. If none is allowed the sigil is kept.

KEPT: the Rebirth sigil, the old routes behind the two settings. COST: one-off per use, no tick work, no packets. CAVEATS: not seen in a game; the second magic is random (not chosen); I could not reproduce the exact failure the player had, so this is based on reading the code and on the unique-skill rule.

## 5.51.0 - Vetto in two phases

NEW
- Vetto (Gifso's Despair Night) fights in two phases (setting `realms.vettoPhases`, default on): Beast Magic first; at 50% health he roars once (Weakness for 10 s on players within 40 blocks) and enters his Despair form: Strength II and Speed II for the rest of the fight. The win rule is unchanged.

KEPT: the 5.44.0 single-phase fight with the setting off; Zarick and Zuta. COST: one health read per second while Vetto is alive, one roar per game. CAVEATS: stat boost only (no new model or moves); not seen in a game.

## 5.50.1 - Fix: hold-right-click items (Tensura spell tomes) with hero and vassal weapons

FIXED
- Hold-to-use items from other mods (Tensura spell tomes and similar) were read as bows/weapons: the class rule shocked and cancelled them in a hero-weapon wielder's hand, and a weapon in the main hand took the click before an off-hand tome. They now count as utilities (use animation bow/spear/custom, no attack damage, not a bow/shield/trident/sword/axe/mace/tool by class or common tag), so the click is handed to them and they are never shocked. Rule is under the existing `heroweapon.utilityItemsAlwaysWork` setting (off restores the old behaviour).

KEPT: everything else. COST: a few tag reads per right-click, no packets. CAVEATS: could not compile or test in a game; I did not have the exact Tensura item ids, so it is detected by behaviour; if one tome still fails, add its id to `data/anime_multiverse/tags/item/hold_use_items.json`.

## 5.50.0 - Witch Queen counters and village "met" advancements

NEW
- Counters to the Witch Queen (setting `realms.witchCounters`, default on): holding Anti-Magic cuts her Puppet link and Blood Scaffold bind; a puppet who hurts themselves is freed; a hit from a wet attacker (water magic) strips one Crow shield (at most every 6 s) and weakens her next Blood Cocoon.
- 8 "Met:" advancements, one per named village witch (Elder, Herb, Broom, Young, Akimo, Elvira, Samantha, Dominante), granted by the existing talk system (`arc.met`).
- Red Thread of Fate: NOT rebuilt; Rouge (Thread page, real cat entity) already negates attacks through the normal damage events, which the Queen's blows use.

KEPT: the 5.44.0 fight with the setting off. COST: one event check per hit on the Queen and a flag per Queen. CAVEATS: "water magic" is approximated as an attacker standing in water or rain (no spell-element tag exists to read); not seen in a game.

## 5.49.1 - Fix: 5.49.0 build (hunger ban)

- FIXED: Zuta's Mana Drain applied Hunger, which `NoHungerDrainTest` bans; it applies Weakness now. 5.49.0 never released; everything in it ships here.

## 5.49.0 - Seabed and Witch extras: Zarick, Zuta, wishes, the Queen yields

NEW
- Zarick (Chain) and Zuta (Vine/Trap) bosses (`arc/seabed`, 8 moves each, tests `SeabedTableTest`); they invade with Vetto on the Despair Night of Gifso's game. Advancements, names, roster entries.
- Wish choice for the game's winners: `/multiverse realm wish stones|gear|vitality|sigil` (clickable); setting `realms.templeWish`.
- The Witch Queen concedes below 12% health instead of fighting on; setting `realms.queenYield`.
- Full-moon entry rule for the Seabed Temple; setting `realms.seaFullMoon` (default off).

REPLACED: nothing. KEPT: the fixed prize, the Queen's moves, every old entry rule.
NOT BUILT: Salamander, Double Invasion, Red Thread of Fate, models, the Mana Whirlpool (docs/seabed_witch_extras.md).
COST: bounded, see the doc. CAVEATS: not seen in a game; Zarick/Zuta wear the shared person body; balance is a first guess.

## 5.48.1 - Shadow Palace fix

- **FIXED:** CI `DimensionAuditTest` failed because `shadow_palace` was missing from `DimensionAudit.NAMES`; added it, its lang name and a note in docs/compat/maps.md. Nothing else changed (5.48.0 content is in this release).

## 5.48.0 - The Shadow Palace

- **NEW:** dimension `shadow_palace` (Tree of Life: 10 rooms + hidden Da'at, 22 lift tubes), `PalacePlan` (pure geometry), `PalaceService` (budgeted build 3000 blocks/6 ms per tick, lifts, fall rescue, room guards, Da'at on 5 cleared rooms), `/multiverse elves palace`, setting `realms.elfPalace`, `PalacePlanTest`.
- **CHANGED (setting restores old):** the elf event's PALACE/FINALE phases are fought inside the palace; `realms.elfPalace=false` keeps the stage fight.
- **KEPT:** everything else; Royal Capital, new elf bosses, Licht etc. still not built (docs/elf_event.md).
- **Cost:** one-time ~100k blocks; per tick at most 16 players x 24 tube checks; per second one room scan; at most 24 guards and 3 bosses.
- **Caveats:** not compiled or seen in a game before CI; no model/Blender work; lift feel and tube clearances need an in-game look.

## [5.47.0] — Elf Reincarnation event (first part)

NEW
- `/multiverse elves start|stop|status|join|decline|bond|release`: an opt-in server event with invitation buttons, a boss bar, waves of Possessed Knights, Fana + Vetto + Rhya (three estates), Patolli, Zagred, and the Spirit Light Tree choice. 45-minute limit, max 16 defenders, max 24 knights.
- Elf Soul: a hidden 8% roll per player (`realms.elfSoulChance`), wakes at the Glow, pressure meter -> 15 s takeover (hits only monsters unless `realms.elfPvp`), end choice Bond (permanent small traits) or Release (keepsake).
- Settings `realms.elfEvent`, `realms.elfPvp`, `realms.elfSoulChance`; docs/elf_event.md.

KEPT: everything. NOT BUILT: the two dimensions, gate, monument trigger, Licht, the new elf bosses and the Tensura-elf layer (full list in docs/elf_event.md). Not seen in a game. Cost: bounded, see the doc.

## [5.46.0] — Royal Knights Examiner and Megicula bosses

NEW
- Royal Knights Examiner (`royal_examiner`, Tier 3, Holy road floors 40-80): Parry Stance (blows from the front are turned; three parries wind him), wind blades, slash, thrust, speed test, trial circle, sweep, Final Verdict. Grants the questline's "The Examiner" placeholder.
- Megicula, the Curse Devil (`megicula`, Tier 4, Abyssal road floors 60-100): curses that spread between fighters standing close, a Curse Ward that anti-magic breaks, Withering Death. Grants the Devil Arc "Megicula" placeholder.
- `quests/FutureBossMap` knows both; defeated advancements and lang added; docs/bosses/royal_examiner_megicula.md; the owner's all-packs design file saved in docs/design/all_packs (not built).

KEPT: everything else.

CAVEATS: not seen in a game; no wiki was readable (HTTP 402, see the doc), so the kits follow the series from memory and the mod's Megicula kit; they wear the shared person body (no model/skin of their own), have no trophy/drop table yet, and use a plain drop (framework default). Cost: no spawns, no block changes; Megicula's curse tick is once a second over at most 16 fighters.

## [5.45.2] — Fix: remaining vanilla particles in the Witch Queen fight

FIX: sweep and smoke particles also go through Fx. Everything from 5.44.0 on ships here.

## [5.45.1] — Fix: 5.44.1 build (particle scan)

FIX: the Witch Queen's blood rings use the Fx particle system (Fx.options) instead of the banned vanilla CRIMSON_SPORE. 5.44.x and 5.45.0 never released; their content ships here.

## [5.45.0] — Lobby NPCs unkillable, mod-pack shop and quests

NEW
- Setting `hub.npcs.unkillable` (default true): the Quest Giver, the Merchant and the characters of the Sanctuary lobby cannot be killed by anything, `/kill` and creative players included; only falling out of the world removes them. false restores the old rule.
- 17 shop offers: Magic Stones, Tensura low/medium/high crystals, low magisteel, mithril, netherite ingot, diamonds, enchanted golden apple, totem, XP bottles, more diamond gear, and the Witch and Tide Gate Sigils (floor-gated).
- `quests/modpack.json`: 9 delivery quests for mod/Tensura items (stones, crystals, magisteel, mithril, sigils), reach floor 601/801 on both roads, and Tier 2-5 Guardian hunts on both roads (rewards x3 per tier).

REPLACED
- Ender pearl price 700 -> 900 per 2 (the delivery quest paid more than the shop charged).

KEPT: every old offer and quest. Rewards are about 0.6x the shop price of the same item, so there is no buy-and-hand-in loop.

CAVEAT: not seen in a game; prices are my judgement, tune with `hub.shop.priceScale` / `hub.quests.rewardScale`. Cost: no new per-tick work.

## [5.44.1] — Fix: 5.44.0 build (dialogue numbering, banned particle)

FIX: Gifso's dialogue keys renumbered in file order (the numbering test); the Witch Queen's Mana Release ring no longer uses the codemod-banned END_ROD particle. 5.44.0 itself never released; everything in it ships here.

## [5.44.0] — Temple Battle Royale and the Witch Queen's blood fight

NEW
- Temple Battle Royale (Hidden Sea Temple): `/multiverse realm game` joins Gifso's lobby; after 30 s up to 8 players are sealed into four maze arenas (Sand Garden, Solution Cave, Mangrove Forest, Tide Pool), each with a priest (a boosted trident Drowned, health 120 to 300 by players). Beat yours and the seal lifts. A player who would die is saved at 1 health and sleeps in the Rest Hall, out of the game. 30% chance of the Despair Night between minute 3 and 6: Vetto invades, no time limit. Win: Magic Stones (8, or 24 after Despair), a feast, Regeneration and Luck; a quest event `temple.game`. Loss: 10 minutes or nobody left. Priests drop nothing.
- Witch Queen fight: Lifeblood Scythe, Scaffold of Fresh Blood, Puppet Bloodflow (the bound player lashes at the nearest friend), Crow Flock (renewed absorption shield), Mana Release at 50%, Blood Cocoon at 30% (heals 25%, only 8% if someone fighting her is wet); water halves every blood hit; every move is shown on the floor for 2 s first.
- Server settings `realms.witchFight` and `realms.templeGame` (both true). Gifso tells players about the game.
REPLACED: nothing (her older pocket moves still run beside the new ones). KEPT: everything else.
NOT BUILT: new priest models and spells (priests are Drowned), the wish menu (a fixed prize), invader helpers Zarick and Zuta, the Queen yielding instead of dying, Water-Magic and Anti-Magic counters beyond being wet, Red Thread of Fate, Salamander and the Double Invasion.
COST: both run once a second only while somebody is in the realm; at most 8 players checked, 4 priests plus Vetto alive, one boss, no block changes, nothing new on the network beyond chat and particles.
CAVEATS: not seen in a game; balance (priest health, Queen damage) is a first guess; the puppet is an effect plus a lash, not real control.

## [5.43.0] — Witches' Forest and Hidden Sea Temple rebuilt from the design packs

NEW
- Witches' Forest: Great Stone Wall (radius 100, eight watch towers, gate on the south road), Domina's secret passage, Witch Market, golem yard, and the two invasion camps outside the wall. NPCs Akimo, Elvira Aguirre, Samantha Kravitz, Dominante Code (own words, not quotes).
- Hidden Sea Temple: Barrier Gate arch with a Mana Whirlpool on the west road, Priests' Quarters with a dance floor and song stage, a Seabed Citizen at the gate.
- Already-built realms get the new layer once (grand version: sea 3, witches 2). Block cap raised 120k to 200k; per-tick slice unchanged.
REPLACED: nothing. KEPT: every older build, boss, NPC and chest.
NOT BUILT (needs entities/dimensions/models, see docs/realm_design_pack.md): the pack's own dimensions and dome, ziggurat, Temple Battle Royale engine, Witch Queen blood fight, Double Invasion event, Salamander.
COST: about 60,000 blocks once per realm per world in the existing slices (3000 blocks / 6 ms a tick); the terrain out to 140 blocks is generated once during that build. Nine NPCs at most per 200 ticks.
CAVEATS: not seen in a game; the wall follows natural terrain with a foundation to -4, so on steep ground it may float or sink a little. Models are the default NPC look.

## [5.42.1] — One switch for ALL Dragon Balls

NEW
- Game rule `nusmpDragonBalls` (default true) and command `/multiverse dragonballs disable` / `enable` (ops): off = the entire Dragon Ball system is disabled (no summoning, no wishes, no scatter sweeps, no chat or voice wishes). It is checked in `DbConfig.enabled()`, so every existing entry point obeys it. Combines with the old `enabled` config (either one off = off).
KEPT: the rank-wish rule from 5.42.0 and everything else.
FIX: the 5.42.0 `rank_off` message key is now in tools/lang/dbwish.json (DbFilesTest failed the 5.42.0 build without it; 5.42.0 never released).
COST: one game-rule read per check, no new ticks. CAVEAT: not seen in a game; balls already in the world stay as items.

## [5.42.0] — Dragon Ball rank-wish game rule, quest bosses tick, clearer road, wiki refresh

NEW
- Game rule `nusmpDragonBallRankWish` (default true): false = no Dragon Ball wish changes a Magic Knight rank (so the balls can never help toward the Wizard King). The Wizard King can never wish their own rank away, rule or not. (No wish ever granted the crown itself; this closes the rank path.)
- `quests/FutureBossMap` + hook in `QuestWorldEvents.onDeath`: the questline's "Awaiting the boss" advancements are now granted when the built bosses die: Vetto, Heath Grice / Lotus Whomalt / Revchi Salik, Rades / Fana / Patolli / Rhya, Mars, Lucifero, Lucius. Still awaiting (not built): Royal Knights examiner, Elf host, Megicula.
- `/multiverse path` now also prints the long goals (questline, ranks and Wizard King, Dragon Balls, where to ask).
- Wiki: new page "Realms, bosses and the questline"; Wizard King and Multiverse menu pages rewritten to match the 5.41 rework and the real hub tabs.

REPLACED
- The text of six "future boss" advancement descriptions (said "coming soon" although the boss exists). Wizard King and menu wiki text.

KEPT
- Everything else; all old ids, game rules and wishes.

COST: one table lookup per boss death, only for players near the boss. No new entities, packets or ticks.
CAVEATS: not seen in a game. Which entity path each boss registers under was read from the code, not run. The "Custom Menu" request was not specific; only the hub's wiki text was fixed. The new Seabed Temple / Witches' Forest design packs are stored in docs/design/ and not yet built into the realms.

## [5.41.0] — Wizard King rework: no more hundreds of millions of EP, a bit stronger

Owner: the Wizard King should not give 200,000,000 EP, but should be buffed a bit.

- FIXED: the crown's EP. It multiplied the holder's Max Aura and Max Magicule base by the larger of Tensura's hero / demon lord multipliers, which is huge. It is now capped at `wizardKingEpMultiplier` (default 1.5, so +50%; Tensura's own multiplier is used if smaller). A holder crowned before this release is brought down to the cap once (checked every 10 seconds, one stored number). The awakening evolution of the race (done once) is unchanged.
- BUFFED (a little): +30 max health (was 20), +6 armor (4), +3 toughness (2), +25% attack (15%), +12% speed (10%), 0.4 knockback resistance (0.3), +3 luck (2); Saint Stage spells 30% cheaper (20%) and 40% stronger (25%); the passive damage cut is 15% (10%); every skill cooldown is 25% shorter.
- NEW: server setting `wizardKingRework` (default on; off = the old crown exactly, old EP multiplier included) in the multiverse config, and `wizardKingEpMultiplier`.
- KEPT: how the crown is won (Grand Magic Knight, net stars, one holder), the five abilities, the self-refilling mana, losing the crown.
- COST: one NBT read every 10 seconds on the holder; nothing for anyone else.
- HONEST: not run in a game; no unit test (the multiplier reads Tensura's race config); EP that the crown already gave stays in the world only until the next check lowers it, but the race evolution's own EP gain cannot be undone and is not touched.

## [5.40.1] — Fix: the START HERE wiki entry clashed with the Quick Start entry

- FIXED: the 5.38.0 wiki entry "START HERE: your road through the mod" had the same order (-1) as the existing Quick Start entry, which failed the build test (so 5.38.0 to 5.40.0 never produced a release). It is now order -2 (first). Nothing else changed; 5.39.0 (Seabed Temple) and 5.40.0 (Goku EP and drops) ship in this release.
- KEPT: the Quick Start entry.

## [5.40.0] — Goku: a sane EP reward and real drops

Owner: beating Goku gave about 600 million EP, and his drops were poor.

- FIXED: the EP. Goku carries 1 to 100 billion EP and Tensura pays a killer out of the victim's EP. The mod now remembers the base EP of each player who was fighting him when he dies, and for the next 10 seconds sets back anyone whose base EP rose by more than 500,000 (to what they had plus 500,000). New server setting `goku_boss.epRewardCap` (default 500000; 0 = Tensura's own payout, as before). Goku's own EP and his fight are not changed.
- REPLACED (drops, boss_signature/goku_boss.json): Magic Stones 24 to 48 (was 12 to 24), gold coins 6 to 12, netherite ingots 1 to 3 (90%), a Nether Star (50%), enchanted golden apples 1 to 2 (50%), a Totem of Undying (30%); the boon is Strength II, Speed II, Regeneration II, Resistance II for 20 minutes; the Ruyi Power Pole echo chance for the other fighters 35% (was 20%). The old diamonds, scrap and golden carrots are no longer in the table. KEPT: the Ruyi Power Pole one-of-one, his Magic Stones, gold coins and Half Senzu Bean Charm from his own death code.
- COST: nothing unless he dies; then at most 16 players, one EP read each every 10 ticks for 10 seconds.
- HONEST: I did not run Tensura, so the exact way it pays (at once or later) is covered by the 10 second watch, not observed; EP gained from other sources in those 10 seconds is also held to the cap; only base EP is limited, not magicule or other rewards.

## [5.39.0] — The Hidden Sea Temple becomes the Seabed Temple

Owner: the sealed sea temple should be based on the Seabed Temple of Black Clover (Grand Magic Zone under the sea, Gifso, Leviathan, the maze).

- SOURCES: the English and Japanese fandom wikis answered HTTP 402 and could not be read. Built from your own summary of the page and the Japanese Wikipedia character list (Gifso, Kahono, Kianto, Zio). The real layout, architecture and colours of the page were NOT read. Details in `docs/seabed_temple.md`.
- NEW (appended to the sea realm, about 40,000 vanilla blocks, nothing of the old temple touched): tiered undersea city (three terraces east and west, scale-roofed houses, lanterns); the temple maze to the south with a sand garden, Gifso's game arena (two-colour board, lantern ring, dais), a mangrove forest, a solution cave (calcite, dripstone), a coral tide pool, and Leviathan's shrine (coils, lantern eyes); seven chests.
- NEW: Gifso, Kahono, Kianto and Zio stand in the maze and talk (new ids `seabed_*`; the existing `kahono` dialogue is untouched). Default NPC look, invulnerable because the realm is under water.
- COST: built once per world in the existing slices (3000 blocks, 6 ms a tick); NPC check one box query per 200 ticks while a player is in the realm.
- KEPT: the old temple, courtyard, towers, hall, boss, EP gate and gate sigils.
- NOT DONE (honest): no tournament or full-moon current mechanics, no custom skins, never seen in a game; a world whose sea realm was already grand-built builds the new layer once more on the next entry (grand version 2; the fills are idempotent).

## [5.38.0] — A road through the mod (progression guide) and Genos

Owner (CurseForge, AmeneTejiKara): "played 24 hours and have NO idea how to progress", and please add Genos (One Punch Man).

- NEW: `/multiverse path` (anyone): your road in order (grow EP, find the Gateway and enter the Mega-Dungeon, get a grimoire at 20,000 EP, delve the floors, then the Witches' Forest and the Hidden Sea Temple at their EP gates), each step ticked or not, and one "Next:" line. It follows the realm EP settings (gate off hides those steps).
- NEW: a Wiki entry "START HERE: your road through the mod", first in the in-game Wiki (order -1; the starter Wiki book already opens there).
- NEW: a new player is told once in chat about `/multiverse path` (server setting `pathHint`, on by default).
- NEW: Genos (One Punch Man), a Hub guide NPC (saga Allies). His lines walk a new player through the road. Default NPC body, tinted gold and steel.
- COST: no ticking; one command reads the caller's own state and sends at most 8 chat lines; the login hint is one message once.
- KEPT: the Wiki book and entries, every Hub NPC, the realm gates.
- NOT DONE (honest): no custom Genos model or skin (Blender cannot run here); if the Hub's posts are all taken he is reported unplaced, not crammed in; the guide text is plain, the first step is only ticked at 1,000 EP; nothing seen in a game; Grimoire altar location is described vaguely because I did not verify where altars generate.

## [5.37.0] — Grimoire spells no longer cost a huge slice of a big mana pool

Owner (CurseForge, Moonslasher): "why am i spending 100 thousand mana for 20 damage".

- CHANGED: a grimoire page's price was a percent of max magicule, so a huge pool paid enormous mana. The percent part is now capped at 2,000 magicule per page (the page's own floor, cover/leaf/canon multipliers, Mana Method and gear multipliers still apply on top).
- NEW: server config `grimoireCostCap` (default 2000). 0 restores the old percentage price exactly.
- COST: no new work per tick; one extra min() per cost query.
- NOT DONE: the CurseForge asks for clearer progression and Genos (One Punch Man) are not in this release; they need a design pass.
- HONEST: nothing seen in a game; no unit test (the cost reads Tensura's energy API, which cannot run in a plain test).

## [5.36.0] — Djinn Households: a Half Equip for members, the link, and steadier assimilation

Owner: the Djinn households should have far more benefits and not be locked to the first form; a custom half equip like the anime. (I read "Gen households" as Djinn Households.)

- NEW: a household member (the ally a Djinn owner lends it to) may rise from the Lesser Summon to a HALF Equip of the lent Djinn: 45 seconds, the Djinn's Half skills, the element in their blows; it costs the Half Equip's Magoi and assimilates a little faster (0.30 per second, against 0.25 for the Lesser Summon). The Full Equip and Extreme Magic stay the owner's. No weapon is placed in a member's hands (the owner's weapon is the owner's).
- NEW: the household link: while the owner is in a Half, Full or Extreme Equip, each member within 48 blocks (same dimension) is lifted: Speed in the Half; plus Resistance and Regeneration in the Full; plus Strength in the Extreme Magic.
- NEW: steadying: a member's assimilation recedes four times faster while the owner is within 48 blocks.
- NEW: server config `nusmp/nusmp-household-server.toml` (`halfEquip`, `link`, `steady`); each off restores the old behaviour exactly. The invitation text tells the ally what they get.
- COST: once a second per owner in an Equip: at most 2 members, at most 4 effect applications each, no entities, no packets.
- KEPT: the Lesser Summon, the owner's whole system, the household cap of two, the 50% withdrawal, the dark-Djinn refusal, the Belial/Zagan dual link.
- NOT DONE (honest): no visible half-body armour for a member (a custom partial mesh needs Blender, which cannot run here; a member's Half shows the existing Half effects); nothing seen in a game.

## [5.35.0] — Grander realms (vanilla blocks only), an EP gate, and a richer Devil Awakening climb

Owner: make the dimensions much bigger and better after the anime, vanilla blocks (glowstone, sea lanterns, trees), EP requirements to enter, and upgrade the double contract (forms and how mastery is earned). The "Gen 1st form" request was cut off mid-sentence and is NOT done.

- NEW: the Witches' Forest grows (about 75,000 more blocks): a ring of 24 giant dark oak trees with glowing crowns (shroomlight and glowstone), four treehouses with ramps and chests, three lit roads out of the village, a witch pond, eight giant mushrooms and the Witch Queen's ritual circle (amethyst, crying obsidian, glowstone, deepslate stones) behind her hall.
- NEW: the Hidden Sea Temple grows (about 44,000 more blocks): a courtyard out to 50 blocks lit by sea lanterns, four corner towers, a lit causeway with a great arch, twelve coral gardens, and the Sacred Hall north of the lair (pillars, glowstone altar, four chests). All vanilla blocks; the sea never writes air.
- NEW: the grown parts are written in slices (at most 3000 blocks and 6 ms a tick, only while somebody is in the realm) and also reach worlds where the realm was already built; leaves are set persistent so they never decay.
- NEW: EP gate: the Witches' Forest asks 250,000 EP and the Hidden Sea Temple 1,000,000 EP (server config `witchesEp`, `seaEp`, `epGate`). Below it a tear or gate refuses you with the number. Creative players and the operator command ignore it.
- NEW (double contract): three more ways to earn Devil Awakening mastery (setting `devil.deeds`): a boss kill is worth 60 effective seconds; arts cast in quick succession and different each time chain up to +100%; the first 10 minutes earned each day count 1.5 times. The form's glow now climbs smoothly with the level instead of three steps (the old steps are points on the curve).
- KEPT: every older rule of mastery, the forms, the base realm plans, the Time VFX (untouched).
- COST: no tick work beyond the build slices; the art chain is one tiny record per player in a map capped at 256; the grand build is once per realm per world.
- NOT DONE (honest): the "Gen 1st form" upgrade (message cut off); no change to the devil body meshes themselves (Blender cannot run here); nothing seen in a game, the layouts are checked by tests and a pure-geometry harness only.

## [5.34.0] — The Witch Village is lived in, the Magic Room, and every floor type pays its own guardian

Owner: Rouge and the village talking characters, the magic room item, boss drops that are unique per floor type.

- NEW: four talking witches in the Witches' Forest huts (Elder Witch, Herb Witch, Broom Witch, Young Witch; plain titles because the source names none): the existing arc-NPC entity with dialogue files (`arc/dialogue/village_*.json`), put back by the realm if missing (every 10 s while a player is inside, one box query, at most 5 spawns). They are skipped by the Sanctuary Hub.
- NEW: Rouge the village cat by the plaza (a named, unhurtable cat). The Thread Magic Rouge is a caster's summon and was left untouched, so this is a vanilla cat, not that model.
- NEW: Magic Room Key (Witch Queen drop, or ender pearl + bookshelf + amethyst shard + glow ink sac): use it to step into a private 11x11 study of your own in the Witches' Forest dimension (bed, chests, enchanting table, brewing corner, shelves), use it inside to step out. Built once per player (about 730 blocks), slot kept per UUID. The Spawn of Charybdis now drops a Tide Gate Sigil.
- NEW: floor-type drops: all 26 floor types (RegionTheme) have their own named keepsake and 2 to 3 themed drops, paid by the floor's Labyrinth Guardian (and the Witch Queen) once per death. Pure table in `floordrops/FloorDropRules`.
- COST: no tick work; per guardian death at most 4 item stacks; the realm adds one box query per 10 s per occupied village; one 730-block build per player.
- KEPT: everything older; Hub, Thread Magic, the existing signature tables.
- NOT DONE (honest): no new 3D boss bodies (Blender and Blockbench cannot run here; the Queen still wears `lich`), no Met-advancements for the village witches, their look is the default NPC skin, nothing seen in a game.

## [5.33.0] — Realm Gates: the Witches' Forest and the Hidden Sea Temple, reached by tears and by gates you build

Owner: "finish the things the quests need, like the witches' village and the Hidden Sea Temple, by making new dimensions players make portals to or find little rifts to in said biomes".

- NEW (all of it; nothing like it existed, the quest book had only placeholder quests for Arc 6 and Arc 7): two permanent dimensions, `anime_multiverse:witches_forest` (an endless dark-forest dusk) and `anime_multiverse:sea_temple` (a deep ocean). The first player to enter builds the place once: a witch village (plaza and cauldron, five huts, the Queen's hall, loot chests that are filled once and never refilled) and a sunken temple (platform, walls with four gates, pillars, sea lanterns, a lair with three chests). Origin found by sampling the generator's height (no chunk loaded for the search), build is one-off and bounded (60,000 blocks at most, about 20 chunks).
- NEW: little TEARS: every player in a forest or ocean of the Overworld gets one roll per 3 minutes (35%, setting `tearChance`) to open a shimmering tear 10 to 22 blocks away that leads to the matching realm and closes after 5 minutes; at most 24 tears on a server, none within 48 blocks of another. Stepping into one carries you through; every realm has a pad that carries you home.
- NEW: GATES you make: Witch Gate Sigil (ender pearl, moss block, fermented spider eye, amethyst shard) and Tide Gate Sigil (ender pearl, prismarine crystals, nautilus shell, amethyst shard). Touch the middle block of a ring of eight dark oak logs (Witches) or prismarine bricks (Sea) and a gate opens above it for 10 minutes for anyone.
- NEW: the Witch Queen (a boss file on the Labyrinth Guardian's existing fight: phases, legendary and lair actions, the 5.31.0 moves; wears the existing `lich` look until a body of her own is modelled) and the Spawn of Charybdis (the existing boss, home again after the old dungeon went away) stand in their realms, one at a time, standing again an hour after they fell (`bossRespawnMinutes`). Their deaths grant the quest book's `future/witches_forest_boss` and `future/underwater_temple_boss` advancements for the players inside.
- NEW: `/multiverse realm status|enter|home|tear|boss` (the last four for operators); the sea gives Water Breathing while you are inside; server config `nusmp/nusmp-realms-server.toml` (`enabled`, `tears`, `tearChance`, `buildOnEntry`, `bossRespawnMinutes`).
- KEPT: every old dimension, rift, pocket, boss and quest; the Mega-Dungeon and the pocket tombs are untouched. The only edits to old files are additions (two getters in `PocketDefs`, one command node, two names in `DimensionAudit`, one creative-tab line).
- COST (worst case): per second at most 24 tears with one particle burst each and one distance check per tear and player; one roll per player per 3 minutes; one boss check per realm per 5 seconds, only while somebody is inside; one build per realm per world; no packet of its own, no per-tick work.
- TESTS: `RealmRulesTest` (caps, ring, spiral, plan bounds, files, server-only scan), smoke keys `realm.dims`, `realm.plans`, `realm.origin`; `DimensionAuditTest` list extended.
- NOT SEEN IN A GAME. Honest caveats: the dimensions use vanilla terrain (overworld noise, one fixed biome), so vanilla structures (woodland mansions in the forest, monuments in the sea) can appear there too; the village and temple geometry is checked by tests, not by eye; no new 3D body models were made (Blender and Blockbench are not installed in the build session); the Witch Queen shares a look with the Lich; Rouge the cat and the arcs' talking NPCs are not placed yet.

## [5.32.0] — `/unattune`: players can let go of their attuned relics and powers

Owner: "add a way for players to unattune to weapons and relics and stuff".

- NEW: `/unattune` for every player (also `/multiverse relic unattune`): no argument lets go of the relic in the main hand, or the off hand if that is the one; `/unattune all` lets go of every relic attuned to you that you carry (inventory and Curios; a pair goes together); `/unattune powers` clears the meditation attunement of your Djinn, Beast Will and devil powers (the same as `/meditate clear`).
- KEPT: the Unbinding Seal, `/meditate clear`, the five-second attune ritual (re-attuning is always possible and still takes the ritual), the 3-relic cap. It only works on yourself, on the server.
- COST: none (a command; a scan of the player's own inventory when typed).
- NOT DONE: a button in the meditation screen or the item tooltip; no gesture (sneak-hold) to release, because it would clash with the relics' own sneak techniques.
- NOT SEEN IN A GAME.

## [5.31.1] — test fixes for the Ice and Fire removal (5.30.2 build was red)

- FIXED: `FactionDataTest` still counted the removed Ice and Fire ids (the `banned` and `excluded` lists keep creatures OUT and stay in the data, so the test now skips them) and wanted 100 listed creatures; with 50 fewer it now wants 60. No game code changed.

## [5.31.0] — new moves and a coloured aura for the bosses of the hidden dungeons

Owner: "give the bosses newer designs and different abilities".

- NEW: the secret boss of every hidden realm and the master of every exclusive tomb now fights with its own moves: two of five (SHOCKWAVE ring you must jump, METEORS impact rings on the players, CHAINS that root and weaken, GRAVITY that pulls everyone in, SLASH a line through a foe), picked from the boss's own seed so two realms do not fight alike; a third move joins in its second phase and the pause shortens (11 s to 7 s). Every move is drawn on the floor for 2 seconds before it lands once.
- NEW: a look for each boss: an aura ring at the feet and a crown of light, in a colour taken from its seed (`PocketBossMoves`, `PocketBossMovesRules`).
- SETTING: `rift.bossMoves` (server config, default on); false = the old fights.
- KEPT: every old boss ability, the D&D layer, loot and the leash. The boss bodies are the same 3D models.
- NOT DONE: new 3D BODY models for the bosses. They need Blender/Blockbench, which cannot run in this session, so only the aura (particles) is new; say if you want the models as the next release. The floor bosses (Decennial) are untouched.
- COST: per boss per second 24 particles; per cast (once in 7-11 s) at most 8 players hurt, 4 impact rings of 24 particles and one line or ring of 36; nothing is spawned, no block changes, state of at most 64 bosses.
- TESTS: `PocketBossMovesRulesTest` (distinct stable sets, damage caps, slash geometry).
- NOT SEEN IN A GAME.

## [5.30.2] — no Ice and Fire creature in the dungeon, at all

Owner: "removing the chance for ice and fire mobs and spawning in there completely".

- CHANGED: every `iceandfire:` entry is removed from the dungeon rosters (`tags/entity_type/dungeon/tier1-3, grazers, legendary`) and the Mega-Dungeon's creature groups (`tags/entity_type/mega/*`): 50 entries.
- NEW: the spawn filter now always bans the whole `iceandfire` namespace (`SpawnBlacklist.ALWAYS`), on top of the config list, so a creature of that mod that still arrives by another way (a spawner, another mod) is refused as it joins a dungeon level. An operator's command or egg still follows the existing admin-bypass setting.
- KEPT: the `banned` and `excluded` tags (they only keep creatures out), the Beast Will dragon files (not dungeon spawns), the compat entry for the mod.
- TESTS: `BannedMobsTest` now also fails if a dungeon or mega roster names an Ice and Fire mob; `FactionDataTest` now asserts there are none.
- Worst-case cost: none (one extra string-set lookup per join).
- NOT SEEN IN A GAME.

## [5.30.1] — hidden dungeons: chests no longer refill, the portal brings you back to your floor, death keeps your floor

Owner: hidden-dungeon chests reloaded forever because of looters; the exit portal sent players to the lobby; after a death the dungeon portal started at floor 1.

- FIXED: the repair pass of the hidden dungeons (old realms and the exclusive tombs) put a chest, a pedestal or the Sigil chest back whenever it was gone, so a looter who broke or took one got a fresh full one. Chests, pedestals and the Sigil chest are now set once, on the first build only; the watchdog no longer counts a missing chest as damage.
- FIXED: the exit portal: the way home is now saved twice (`nusmp_pocket_return` and a back-up `nusmp_pocket_origin`), and a second exit call by a player who is already on the floor does nothing, instead of falling through to the lobby.
- FIXED: death: the dungeon's memory of the player (deepest floor per road, the rest-anchor landing, the waypoint, the hub origins) is now copied to the new player on death, so the dungeon portal takes them to where they last were, not floor 1.
- KEPT: everything else; the first build still places every chest and pedestal. Worst-case cost: none (a few NBT copies on death, no new ticking).
- NOT SEEN IN A GAME: I could not reproduce the lobby bug here; the two causes above are the ones I found in the code. If it still happens, send the server log line around the portal use.
- NOT DONE YET: the new boss designs and abilities (next).

## [5.30.0] — every light Djinn weapon gets its own style; the Ice and Fire sirens are banned for good

Owner: "go bolder ... upgrade the blocky designs ... make sure the weapons make sense"; "Why did you add back the sirens from Ice and Fire? ... never put back".

- NEW: `tools/relics/djinn_weapon_style.py`: a per-Djinn motif table (scales, waves, feathers, flames, frost, gear, eyes, bolts, bells, horns, quillons, claws, thorns, chain, gild) applied to the LIGHT weapon of all 36 Djinn, with rounder orbs and spikes. Size, grip and shape of each weapon stay as before. Switch back with `DJINN_WEAPON_STYLE=0` and rebuild.
- NEW: `BannedMobsTest` fails the build if `iceandfire:siren` appears anywhere in the data. The sirens were in two mob tags (dungeon tier 2 and mega aquatic) since the 3.84.0 id rename, not added in this session; both entries are removed.
- REPLACED: the light meshes, skins, icons and the grip golden of the 36 Djinn weapons and their `u_*` sets; the blocky Haagenti blade and Zepar bits are rebuilt round.
- KEPT: every dark weapon and dark set (untouched), the weapon shapes, sizes and engravings.
- COST: light Djinn set quads grew; the Spirit Dive caps follow the measured numbers (max 4351 -> 4568 quads, min 2856 -> 2930), so the worst Dive frame is 4568 x 4 vertices per piece set, still bounded by the same budgets.
- NOT SEEN IN A GAME: only software mesh previews were checked.

## [5.29.0] — relics work with Sophisticated Backpacks

Owner: make the relics compatible with the Sophisticated Backpacks mod.

- NEW: the Order's ledger now looks one level into Sophisticated Backpacks and Sophisticated Storage bags (through their item-handler capability, only for items of those two mods, at most 256 slots per bag). Before, a unique relic put in a backpack was invisible to the scanner: the ledger could count it lost, hand out a second copy, or miss a duplicate. Now a relic in a backpack counts as carried by its holder, a duplicate in a backpack is found, and taking a stamped/duplicate relic out of a bag works the same as for a shulker box or a bundle (a bag that refuses gets the relic put back).
- KEPT: shulker boxes, bundles, every other container; a bag that cannot be read is skipped (never a crash).
- NOT SEEN IN A GAME: this was written against NeoForge's item-handler API without the backpack mod in the build, so only CI compiled it. Worst-case cost: one capability lookup per backpack stack, up to 256 slots read per bag, inside the existing per-player scan budget (a bag counts as 1 + its stacks).

## [5.28.4] — a failing vault pick can no longer take the server down (hardening; the real cause still needs the server log)

Owner: picking the God relic (Shadow's Slime Cloak) in the Crucible vault crashed the server.

- CHANGED: the Crucible pick and the vault catastrophe tick now also survive a missing class of another mod (`LinkageError`), refuse the pick and log the FULL stack trace (it used to log one line without the trace).
- NOT FIXED FOR SURE: the log sent was the client log; it shows the connection ending 0.1 s after the "Toxic magicules pour out of the floor" line and has no stack trace. If the server still dies, the server's `crash-reports/*.txt` or `logs/latest.log` names the real cause.
- KEPT: everything else. Worst-case cost: none (two catch clauses).

## [5.28.3] — a Gemini / ChatGPT prompt for the icons of MY mod's skills

- NEW: `docs/image_prompts_my_skills.md`: one style prompt plus the mod's own skills (id, name, what it does, read from the mod's lang file) to paste into Gemini or ChatGPT in batches of 8. It covers only this mod's skills, not Tensura's.
- REPLACED: nothing in the game. The generic skill-icon prompt in `docs/image_prompts_grimoires.md` is kept, but this file is the one to use for skills.
- KEPT: everything else. Docs only; no code, assets or tests changed. Worst-case cost: none.

## [5.28.2] — the original Djinn weapons are back (the 5.25.0 detail pass is withdrawn)

Owner: the new designs are not wanted; keep the originals, only upgrade the style, and make them different per Djinn.

- REPLACED (owner request): the 5.25.0 detail pass is taken out of the game: every Djinn weapon mesh, skin, icon, item model and armour piece is back to what it was in 5.24.x. The generic halo, ribbons and spikes are gone.
- KEPT: the weapon animations, the gauntlet fix, the dark upgraded meshes. The detail tool stays in `tools/relics/djinn_weapon_detail.py` but is OFF by default (`DJINN_WEAPON_DETAIL=1` turns it on); it is not used by the game.
- NEXT: a per-Djinn style upgrade that keeps each original shape (shown to you as images before it ships).

## [5.28.1] — merged grimoire covers get a gilt seam

- FIXED: on a merged grimoire the cut between the two parents' sigils could slice a glyph in half; a thin gilt seam now sits on the join (one extra quad per cover face). Nothing else changed.

## [5.28.0] — dungeon is survivable: easier mob scaling and a per-hit ceiling

Owner: a player with 20,000 EP cannot live through the dungeons.

- NEW setting `dungeonEase` (depth server config, default 0.5): multiplies every strength bonus of a dungeon mob, both the depth rule (health up to +400%, damage up to +250%) and the Dungeon Master's per-threat-level scaling (up to +300%). Default is half; 1.0 is exactly the old numbers. Applies to mobs born from now on.
- NEW: a ceiling on one hit. In the Mega-Dungeon a monster's single hit on a player takes at most 30% of that player's maximum health (a boss 50%). It runs last, after every other damage rule, only lowers a hit, and ignores void/kill damage. Settings `hitCapEnabled`, `hitCapShare`, `bossHitCapShare`; `hitCapEnabled = false` restores the old behaviour.
- KEPT: every curve, threshold, mind level, drop rule and boss stat. Cost: one comparison per monster hit on a player, nothing per tick, no packets.
- Honest notes: not played; I could not measure a 20,000 EP player, so the numbers (0.5, 30%, 50%) are my reading and are settings. Monsters already alive keep their old bonuses until they respawn. Only the Mega-Dungeon is covered (the classic Labyrinth floors and mobs outside it are not touched).

## [5.27.1] — fix: CI for 5.27.0

- FIXED: the Sigil of Affinity recipe used a relic-class ingredient (now an amethyst shard); the hand-made-book test now expects the new sigil quads. Nothing else changed.

## [5.27.0] — grimoires: no more flicker, a sigil for every magic, merged covers, Sigil of Affinity

Owner: the grimoire model flickers (page and book), books should all look different, a merged book should show both parents, and an item to choose your magic.

- FIXED: the flicker. The open book drew each face twice in the same plane (a reversed copy), the floating book's turning pages did the same, and the cover layers sat 0.015 to 0.045 model units apart, too close for the depth buffer. Now one quad per face, layers 0.12 apart, runes ride 0.12 above their page.
- NEW: a cover sigil for every one of the 105 magics (75 new textures; the 30 wiki sigils are kept byte for byte), in three layouts and each magic's own colour and glyph, so books of different magics no longer look alike.
- NEW: a merged grimoire (two attributes, or a born magic such as Ash) shows BOTH parents' sigils, one on each half of the cover, on the blended leather, next to the old filigree.
- NEW: Sigil of Affinity (crafted: nether star, heart of the sea, two echo shards, enchanted golden apple, an amethyst shard). Click cycles through the magics the tower can give, sneak-click binds the chosen one: the grimoire is re-forged into it, same cover, levels and pages start again. Used up only when the grimoire changed.
- KEPT: every old texture and model, the filigree, the fusion tint. Cost: one extra quad layer per cover (a few quads), no per-frame work added; fewer quads on open books (the duplicate faces are gone). Not seen in a game: the flicker fix is from reading the geometry, so tell me if any remains.

## [5.26.0] — Genesis Core rework: skills forged into an Avatar are bound to the creator

Owner: Genesis Cores are broken, you can make an NPC and copy its skills.

- REPLACED (balance): the Unique / Ultimate skill a creator gives an Avatar in the Soul Forge is now BOUND to that creator for good (kept on the player, survives death). The creator can never unlock that same skill themselves, however it comes (copying, eating, a card, a book), so an Avatar is no longer a way to get skills. The Avatar keeps and uses its skill as before.
- NEW setting `boundSkills` (Soul Forge server config, default true); `false` restores the old behaviour. KEPT: core recipe, drops, costs, taxes, every old Avatar.
- Cost: one list read when a player unlocks a skill, nothing per tick, no packets. Not seen in a game; skills copied before this update stay with their owners (admins can remove them). Only the creator's own copy is blocked; another player copying a skill off someone's Avatar is not covered.

## [5.25.3] — fix: the Tower Wizard could give unlimited grimoires

- FIXED: a player who stored their grimoire (ender chest, chest) and then spoke to the Tower Wizard again was given a new grimoire every time. The wizard, and the answer packet, now also refuse anyone who was accepted before; the rebirth Second Book rite and the admin reset still work. The check runs on the server only and costs one saved flag read per talk.
- Players who already duplicated books keep them (nothing is deleted); an admin can remove extras by hand.

## [5.25.2] — fix: dark Djinn weapons keep their upgraded meshes

- FIXED: the base meshes and skins of the 36 dark Djinn weapons are back to their older form, so the upgraded dark meshes (`up/`) again contain every old quad and keep the old hand placement (`DjinnDarkBudgetTest`). The light weapons keep the new detail pass; the dark weapons keep their richer upgraded meshes.
- KEPT: everything from 5.25.0 and 5.25.1. No new cost.

## [5.25.1] — fix: CI for the Djinn weapon detail pass

- FIXED: the generators had overwritten the older upgraded dark weapon meshes and glow textures (`weapon_meshes/up`, `textures/entity/weapon/up`); they are restored byte for byte, so the recorded dark ratios and the additive-texture scan pass again.
- FIXED: grip golden regenerated for the new weapons; the Spirit Dive Djinn quad caps follow the new armour atlases (max 5050, min 3360), same worst-case rule as before.
- KEPT: everything from 5.25.0. Cost unchanged: bounded caps, no new packets.

## [5.25.0] — Djinn weapons redesigned (detail pass, five reference signatures) and ability animations

Owner: upgrade the Djinn weapon designs, add ability animations (weapon acts, Djinn magic, Extreme Magic).

- NEW: a detail pass on all 36 Djinn weapons (light and dark): wrapped grips with a hand-guard, faceted pommels with a glow gem and tassels, rune bands, a crown of spikes and beads, a halo ring, ribbons, a tip gem; signature pieces for Amon, Vinea, Zagan, Paimon and Barbatos from the owner's reference sheet.
- NEW: eight body animations (thrust, slash, spin, slam, raise, dash, Extreme Magic charge and release); each weapon act plays the one that fits it, the Djinn call plays a raised hand, the Extreme Magic gathers with both arms up and releases with a slam.
- REPLACED: the weapon meshes, skins, icons and the armour atlases (shapes of the armour unchanged). KEPT: every old part, every number, engravings and Better Combat files; `DJINN_WEAPON_DETAIL=0` rebuilds the old weapons.
- Cost: weapon 660 to 1400 quads per held weapon; one small packet per act. Details and honest notes in `docs/djinn_weapon_detail.md`. Not seen in a game; not made in Blender.

## [5.24.1] — fix: the Djinn gauntlet no longer overlaps the Djinn weapon in the hand

Owner screenshot: the spiked gauntlet's fist was drawn through the grip of the held Djinn weapon (first and third person).

- FIXED: while a real Djinn weapon is in the main hand, the gauntlet of that hand is not drawn (the vambrace, pauldron and the rest of the set stay); the other hand's gauntlet in a Full Equip is unchanged. `DjinnFirstPerson.GAUNTLET_YIELDS_TO_WEAPON = false` brings the old look back. Client draw only: fewer quads, no ticks, no packets.
- Not included (queued by the owner after the fixes): the weapon redesigns, ability animations, form fine-tuning, the Djinn / Devil skill merge, new icons.
- Not seen in a game.

## [5.24.0] — Djinn panel out of the middle of the screen, trust and mastery shown as percentages

Owner: move the Djinn GUI so it is not in the middle of the screen and show the mastery percentage.

- CHANGED (client, default only): the Djinn panel's default anchor is now TOP_LEFT (`anchor` in `nusmp-djinn-gui-client.toml`); TOP_LEFT and TOP_RIGHT are new (appended) choices, BOTTOM_CENTER is still there and an existing config keeps its choice. The panel can still be dragged anywhere with F9 (GUI Move); the GUI Size pivot follows the corner.
- NEW: the panel footer reads "Trust 40%  Mastery +8%": trust as a percent and the ability-mastery gain it gives (0.2% per point, as DjinnBody already applied). The cooldown text is dropped from the footer only when the line would not fit (the bars above still show it).
- WIKI: new entry Trust (Djinn and Spirit) explaining both trust systems.
- Not included: a separate "skill mastery %" for the Djinn weapon itself; the panel shows the gain trust gives, not a per-skill mastery bar (the Weapon page keeps the mastery bars). Cost: client draw only, no new quads beyond one text line. Not seen in a game.

## [5.23.0] — Veldanava skill cards (very hard), rune spells paused, a clearer wiki

Owner: a way for players to get the Veldanava skills, and make it really, really hard; remove (turn off) the rune spells until they are remade; fix the wiki so it is easier to understand.

- NEW: five craftable cards, `card_of_sandalphon / israfil / jibril / solomon / hercules` (`UltimateCardItem`). Recipe: dragon egg, four nether stars, a netherite block, two enchanted golden apples, plus one special item. Using a card needs the Mana Zone late-game gate (1,000,000 EP, Senior 5th Class, 5 boss kills; setting `veldanavaCardGate`), 100 experience levels (`veldanavaCardXpLevels`, 0 to 300) and a confirming sneak-click inside 20 s; one of the five per life (the old `VeldanavaSkills.grant` rule). KEPT: `/multiverse ultimate give|take`.
- CHANGED (default on, toggle): `manaMethod.pausedForRework` (default true) switches the rune spells off: the five Mana Method pages (through `manaMethod.enabled()`), the True Magic page and the Rune Field. Nothing deleted; set it to false and they work as before. Existing worlds get the new key with its default (paused).
- WIKI: new entries Quick start (first in the list), What is new 5.0 to 5.23, Veldanava skills: how to get one, Rune spells (paused); the Ultimates entry no longer sends players to a command that does not exist; the older entries are kept.
- Cost: clicks only, no ticks, no packets. Not seen in a game; the card art is a recolour of the sigil sprite.

## [5.22.0] — Faster mastery for everything

Owner: "buff all of them" (devils were already 3x faster since 5.7.0).

- REPLACED (default only): `masteryGain` in the main server config (`nusmp-server.toml`, default 3.0, range 1 to 10; 1.0 = exactly the old speed). It scales: every skill mastery the mod grants (`NUSkill.grow`, grimoire pages and magic, toggle auras, Hati, Summoner, Liaris Freese, the Veldanava skills, Spirit Lord, Anti-Magic Lord, Adaptability, Book of Grimoire, Mastery Pages, Stone carriers), Saiyan form mastery, Lord of the sins mastery (burden ticks and kills) and hero weapon form mastery. Devils keep their own `devil.mastery.gainBoost`.
- How: the old gain is applied first and unchanged; the boost adds (gain - 1) times the same amount (`skill/MasteryBoost`), so 1.0 changes nothing.
- NOT included: Beast Will mastery (separate system, not changed), the daily anti-grind caps (kept as they were), Tensura's own skills (not ours to change).
- Cost: one extra addition at the moments mastery already grows; no ticks, packets or entities. Caveat: the base gain of the one-argument ManasCore call is assumed to be 1 point; the exact number was not read from the library.
- Test: `MasteryBoostTest`. Not seen in a game.

## [5.21.0] — One config folder

Owner: "way too many config files for my mod, merge them into one folder, and merge some together".

- CHANGED (location only): all 203 config registrations (136 server, 66 client, 1 common) now use the folder `nusmp/`: `config/nusmp/nusmp-*-client.toml` and `<world>/serverconfig/nusmp/nusmp-*-server.toml`. File names, keys and defaults are unchanged. An old `config/nusmp-*.toml` is moved into the folder once at start-up (client and common files; nothing is overwritten).
- HEADS-UP: the server files of an existing world (`<world>/serverconfig/nusmp-*.toml`) are not moved automatically (the world is not known at that point): copy any value you edited into the new file, or leave the defaults. New worlds are unaffected.
- NOT DONE: merging files together. Each file is its own settings class (186 of them), so a real merge means rewriting those classes one family at a time; planned next, in batches, smallest families first.
- Test: `ConfigFolderTest` (no `nusmp-*.toml` name outside the folder); `ConfigFileNamesTest` still checks the names are unique. Cost: one directory listing at start-up.

## [5.20.0] — The family overlay reaches wind, ice, light and the rest of fire and lightning

- NEW (wired, `LayeredFamilies`): FIRE_PILLAR, FX_FIRE_ERUPTION (fire sheet); FX_LIGHTNING_ARC (lightning sheet); LIGHT_FLARE (light); WIND_RING, FX_WIND_GUST (wind); ICE_WEDGE_FX1, SNOW_FX1 (ice). The wind, ice and light sheets of 5.18.0 are now drawn.
- KEPT: every old drawing; `vfx.layeredFlipbooks` off = 5.19.0. REPLACED: nothing. Time and Ki shapes still never listed.
- Cost: same as 5.18.0: at most 8 extra quads per effect, no packets, no entities. Not seen in a game.

## [5.19.0] — Sigil of Release and Sigil of Ascension

Owner: a craftable item that removes the Greed sword and the other weapons of its category, and a way to upgrade grimoires.

- NEW: Sigil of Release (`rebirth/ReleaseSigilItem`): frees the user, and only the user, of the Sword of Greed and every sin weapon (skills removed, carried weapons deleted, Greed set free for the next wielder). Right-click warns, sneak + right-click within 15 s does it. Recipe: nether star, totem, diamond, 2 amethyst shards.
- NEW: Sigil of Ascension (`rebirth/AscensionSigilItem`, pure ladder `GrimoireUpgrade.next`): raises the user's grimoire one cover rung (3 leaves -> 4 -> 5, spade -> double -> triple, heart -> two hearts, diamond -> five-sided); pages stay; used up only when the grimoire really rises. Recipe: nether star, diamond block, enchanted golden apple, 2 amethyst shards.
- KEPT: Sigil of Rebirth (removes a grimoire completely) and the admin commands, unchanged.
- Cost: one-off server work on a click, bounded by inventory size; no packets, no per-tick work. Not seen in a game; item textures are recolours of the Rebirth sigil. Self-test `rebirth.rules` extended (items, recipes, confirm window, ladder).

## [5.18.0] — Layered flipbooks for the element families (water, wind, earth, ice, dark, light, nature, space, seal)

Owner: "do this rework for all magics". Nine new 1024 px sheet sets drawn in code (`tools/vfx_flipbook/gen_families.py`), one overlay that puts the right family on impact shapes.

- NEW: `textures/particle/lfb_<family>_{glow,rim,mid,core}.png` for water, wind, earth, ice, dark, light, nature, space, seal (4x4 cells, 16 frames, 4 px empty margin, checked by `LayeredFamiliesTest`). `vfx/LayeredFamilies` (pure: which shape gets which family, never TIME_/KI_), `client/LayeredOverlay` (drawn after the old layer in `VfxManager`), `RobloxStyle.layeredFamily`.
- Wired impact shapes: WATER_BURST, WATERFX_BURST, MUCUS_FX3 (water); EARTHFAM_BURST, MUD_FX3 (earth); DARKFX_BURST (dark); TREE/VINE/PLANT/POISON_PLANT_FX3 (nature); GRAVITY_IMPACT (space); MANA_ZONE_BURST (seal); FLAME_EXPLOSION, FLAMEFX_BURST (fire sheet from 5.17.0); LIGHTNINGFX_BURST (lightning sheet).
- KEPT: every old drawing; the overlay only adds on top, and `vfx.layeredFlipbooks` off = exactly 5.17.0. REPLACED: nothing.
- Sheets for wind, ice and light are in the game but no shape uses them yet (no impact shape of those families exists; they are ready for the next skills).
- Cost: +8 quads per overlay at most (4 layers x 2 for the cross-fade), inside the engine's 100-quad cap; no packets, no entities, no allocation per frame; camera shake only at age 0 (client). Memory: 36 sheets x 4 MB... about 16 MB per family once loaded, only loaded when first drawn.
- Not included: hitstop (server decision), Time Magic untouched. Not seen in a game; previews are the game's own drawing code (`tools/vfx_preview/scenes.d/lfb_families.json`).

## [5.17.0] — Layered flipbook fire (batch 2, first effect): the fire burst, hero-tier quality

Owner: "go ahead with fire next, show me before and after for each rework", then "you could do more since this was based on Roblox, upgrade it, make it higher quality". Before/after images were sent from the preview tool (real game drawing code) before this release.

- NEW: `textures/particle/lfb_fire_{glow,rim,mid,core}.png`: 2048 px sheets (4x4 cells of 512 px, 16 frames, 8 px empty margin per cell, checked on the pixels) with flame tips that point upward, a rounder base, flame streaks inside the body and embers thrown off; `tools/vfx_flipbook/gen_fire.py`; `RobloxStyle.layeredFire` (cross-fades between frames, so the motion is smooth).
- REPLACED (only while `vfx.layeredFlipbooks` is on): nothing is removed; the fire burst (FIRE_BURST: Wild Fire bursts, Fire Magic hits) now also has the layered fireball in its middle. KEPT: the flash, shock ring, hoop, crown of tongues, sparks and smoke; setting off = exactly the 5.16.0 drawing.
- Cost: +8 quads (4 layers x 2 for the cross-fade): at most 276 of 400 vertices in the preview, 69 of the engine's 100 quads; no allocation; no packets; no entities. Memory: the four 2048 px sheets are about 64 MB of texture data once loaded (about 85 MB with mipmaps): that is why the big sheets are for hero impacts only; small effects stay at 1024 px.
- FIXED (tooling): the VFX preview harness (`tools/vfx_preview/Preview.java`) no longer fails for scenes that do not include the Ki layer.
- Not included: the fire pillar, flame explosion, spiral, lion and spear (next, with before/after images each), hitstop (server decision, not built). Time Magic VFX untouched. Not seen in a game; the preview is the game's own drawing code on a flat floor.

## [5.16.0] — Layered flipbook lightning, batch 1b: the lightning pillar

Owner pasted the PhotoCraft prompt again with the effect name left blank, after "all of my VFX": continued the lightning family. Raikiri and the Lightning Cutter (Kakashi) already spawn the lightning spear, so they got the 5.15.0 strike; this release adds the pillar (Rising Salim, Kakashi's Purple Lightning and every cast of LIGHTNING_GOD).

- REPLACED (only while `vfx.layeredFlipbooks` is on, the same client setting as 5.15.0): nothing is removed. NEW: the pillar now also stands inside the 4-layer strike (glow, rim, mid, core flipbooks tinted from the spell colour, core white) on the impact point. KEPT: the segmented bolt pillar, ground branches, shock ring, bloom, the white flash billboard, and the camera shake it already had (1.3 for 14 ticks, client-only, falls off with distance). Setting off = exactly the 5.15.1 drawing.
- Cost: +4 quads per pillar (about 53 of the engine's 100); no allocation; no new packets; no entities.
- Test: `LayeredFlipbookAssetTest` now also pins the pillar's strike behind the setting and its shake.
- Not included: hitstop (it has to be decided on the server and would change fight timing; not built the night before the server start), the other lightning shapes (chain arc, Thunder Fiend, Greed lightning), and the other families. The Time Magic VFX are untouched.
- Not seen in a game.

## [5.15.1] — Pre-launch check: loot self-test fixed

Owner: "fine-tune everything, the server starts later tonight". Read the full server smoke log of 5.15.0 and compared the failing self-tests with the builds before it (5.12.2, 5.13.0, 5.14.0).

- FIXED (test only, no game change): `loot.functional` failed since 5.13.0 because the coins that extra drops now pay were reported as "dropped but in no table". Coins are skipped in that check.
- CHECKED, no change: the dungeon declutter (5.14.0) added no failing self-test; `core.seal`, `core.geometry`, `dungeon.clearance7` and 60-odd others were already failing before it (the smoke job only requires the test names to appear, so CI stays green). 56 "Unreachable entry" loot-table warnings are the pocket relic fallback (relic entry then crystal), harmless. The Meliodas/Ban boss move-list warning and the one-block pocket doorway repair are old and harmless.
- The Time Magic VFX are untouched. Not seen in a game.

## [5.15.0] — Layered flipbook lightning in the game (batch 1 of the VFX redo)

Owner: "All of my VFX", using the PhotoCraft method. PhotoCraft is now cloned and built in the session (`photocraft-cli`), but the sheets still come from `tools/vfx_flipbook/gen_lightning.py`. About 100 shapes / 200 layers / 1,941 textures exist, so the redo goes family by family (plan: `docs/vfx_flipbook/rollout_plan.md`).

- NEW: `textures/particle/lfb_lightning_{glow,rim,mid,core}.png` (4x4 cells, 1024 px, 16 frames, 4 px empty margin per cell), `RobloxStyle.layeredStrike`, client setting `vfx.layeredFlipbooks` (default on) in `nusmp/nusmp-roblox-vfx-client.toml`, test `LayeredFlipbookAssetTest`.
- REPLACED (only while the setting is on): the lightning spear hit (core + one flip-burst) is now the 4-layer strike, each layer tinted from the spell colour (core white), plus a 6-tick camera shake on the first tick. KEPT: the old drawing behind the setting, the bolt ribbons and the fork.
- Cost: 4 quads for the strike, one spark instead of two: still 18 quads for the lightning spear; no allocation; shake is client-only; no new packets.
- Not included: hitstop (needs a server-side decision, not built), the other effects (planned in batches), Time Magic VFX (untouched).
- Not seen in a game (checked by tests and CI only).

## [5.14.1] — Lightning flipbook pilot (tooling and docs only, no game change)

Owner showed a method for making VFX in code as four white layers (glow, rim, mid, core) in a 4x4 flipbook, tinted in game, and asked to use it to fix the mod's VFX.

- NEW (tooling, not wired into the game): `tools/vfx_flipbook/gen_lightning.py` draws an anime lightning strike in code (no image generator) as four white layer sheets, 4x4 frames of 256 px = 1024 px, nothing within 4 px of a cell edge (checked on the written pixels), plus a tinted preview. Output in `docs/vfx_flipbook/` (`lightning_glow|rim|mid|core.png`, `lightning_preview_sheet.png`, `lightning_preview_strip.png`).
- NEW vs REPLACED: new. The mod's single-frame bolts (`arc_bolt`, `curse_bolt`, `bwspirit_bolt`) are untouched; nothing uses the flipbook yet, so the jar differs from 5.14.0 only by its version.
- PhotoCraft (the tool in the video) could not be fetched in this session (access to its repository was not allowed), so the pilot uses Pillow and numpy, the same tools the mod's other texture generators use.
- The Time Magic VFX are untouched.
- Not seen in a game.

## [5.14.0] — Mega-Dungeon declutter: simpler rooms, far fewer saved block entities

Owner: "declutter my dungeon dimension, don't make it as detailed, it takes a lot of storage on our server; don't use so many doors, light sources and entity blocks that aren't used, there are so many chests and barrels with nothing in them."

- NEW: processor `anime_multiverse:declutter` (first in the `mega_interior` list, so every room of the Mega-Dungeon goes through it while it is built; `labyrinth/mega/declutter/`). Pure rules `DeclutterRules`, config `nusmp/nusmp-labyrinth-mega-declutter-server.toml`.
  - Empty chests, barrels and shulker boxes (no items, no loot table, no rest marker) are not placed; chiseled bookshelves become plain bookshelves; unused furnaces, blast furnaces, smokers, dispensers become plain wall; lecterns, decorated pots and flower pots are not placed.
  - Lights, doors, trapdoors, chains and decoration are thinned by a fixed position hash (shares in the config: lights 40%, doors 34%, trapdoors 25%, chains 50%, cobwebs / vines / carpets / banners / skulls 30%); a removed full light block becomes wall, a door is kept or lost as a whole, a kept lantern always keeps its chain.
  - Cracked deepslate / stone bricks and tiles become the plain block (fewer block kinds per chunk section, a smaller save).
- REPLACED (new floors only, with the setting on): the detailed rooms. The 706 template files are unchanged on disk. `enabled=false` gives the old rooms back. Floors already generated are saved blocks and do not change.
- KEPT: the Gatekeeper doors and every block of this mod, chests with a loot table (284 of 284), furniture a rest marker names (hearths, seats, beds), puzzle and mechanic props (placed by code), the rift pockets, the hub.
- Measured on the real templates (`DeclutterTemplatesTest`): block entities 5,755 -> 332, empty containers 2,056 -> 0, sea lanterns 25,251 -> 10,502, lanterns 14,246 -> 6,040, chains 115,648 -> 63,356, iron doors 120 -> 40, trapdoors 3,096 -> 885, cobwebs 8,305 -> 2,438.
- Tests: `DeclutterRulesTest` (rules, shares, door halves, lantern/chain), `DeclutterTemplatesTest` (real templates), self-test `safe.declutter`. See `docs/labyrinth/mega_declutter.md`.
- Worst case: one set lookup per block while a room is built, no tick work, no packets; never adds a block or a block entity.
- Not seen in a game.

## [5.13.0] — Extra drops: every meal and elixir is craftable, finished drops pay Tensura coins

Owner: "a lot of extra drop items ... either add them to crafting recipes, or get rid of the drops and use regular Tensura drops, like coins."

- NEW: 19 crafting recipes (`recipe/loot_<id>.json`) for every meal, tonic and elixir of the dungeon loot roster that had no recipe (dungeon ration stew, goblin-ear jerky, hardtack, mandrake stew, mushroom skewer, wyvern steak, honey cake, sorbet, cave soup, cutlet, hearth bread, trail mix, stone biscuit, greater mana elixir, aura tonic, wisp draught, starlit nectar, sage's elixir, bulwark tonic), made from the monster parts that still drop.
- NEW: server setting `[loot] extrasAsCoins` (default true, `nusmp/nusmp-labyrinth-loot-server.toml`): a roll that would leave a finished meal, elixir or piece of pre-rolled gear pays Tensura coins instead (`labyrinth/loot/ExtraDropRules`, paid as one amount in the best coin mix). The monster parts keep dropping.
- REPLACED (drops only, with the setting on): the finished food / gear / trinket drops of the anime loot modifier, including a boss's guaranteed gear and tonic. The items stay registered, craftable and sellable; worlds and saves are unchanged. `extrasAsCoins=false` restores the old drops.
- KEPT: monster parts, the boss trophies (Trophy Plate recipes), Lucifero's armour, relics, Beast Will / Mana Cores, Socket Cores, the Luck armour roll, every chest table, the Tensura coin drops.
- Tests: `ExtraDropRulesTest` (pure values, every roster food has a recipe), self-test `loot.functional` extended (recipes for every food, a rolled food pays coins).
- Worst case: no new entity, packet or tick work; a kill pays at most 4 coin stacks, in place of the stacks it would have dropped. See `docs/drops_extras_to_recipes_and_coins.md`.
- Not seen in a game.

## [5.12.2] — Saiyan forms line-up preview (tooling and docs only)

Owner asked to see what the new hair and the forms look like.

- NEW (tooling, no game change): `tools/saiyan_strand/lineup.py` draws all 17 forms in one sheet from the real strand-hair layout (`StrandHair.cubes`), the real `saiyan_aura_shell.png` tinted per form, the eye colours and the SS4 fur and tail; the sheet is `docs/saiyan_hair/previews/forms_lineup.png` (a MOCK-UP: flat shading, a block body, no glow bloom, no armour, not an in-game screenshot).
- KEPT: the whole mod, unchanged; the jar differs from 5.12.1 only by its version.
- Not seen in a game.

## [5.12.1] — Ki Blast / Barrage / Flight Trail: smoother rings, a thicker trail (from the first preview renders)

Owner asked to see the new looks. The headless renders of the real layer code (`python tools/vfx_preview/preview.py ki_blast ki_barrage ki_trail ki_trail_burst`, before/after scenes `ki_blast_old`, `ki_barrage_old`) showed two flaws in 5.12.0, fixed here (a patch: looks only, no new content).

- FIXED: the shock rings and the burst ring were visibly 8-sided; the big rings now have 16 segments, the muzzle ring 10.
- FIXED: the Flight Trail read as a thin beaded line: the ribbon is wider (0.7 blocks, burst 0.9), the speed lines longer and brighter, the beads along the ribbon are gone (one soft glow at the head), the burst ring is smaller.
- NEW (tooling): the preview harness knows the redone look (`KiBlastMath` is copied, `--blast2 0` draws the older look for before pictures), scenes `ki_blast_old`, `ki_barrage_old`, `ki_trail`, `ki_trail_burst`; the sheet is `docs/previews/ki_blast_trail_5_12_1.png`.
- Worst case (rule 11), re-counted: a Ki Blast is at most 35 quads (one orb) and 76 (eight orbs), a trail piece 8 quads (burst 25), at most 57 quads of trail for one flyer; packets unchanged (5 a second per moving flyer). `KiBlastMathTest` pins the new numbers.
- KEPT: everything else of 5.12.0, its settings and the old looks.
- Not seen in a game; the preview is a headless rasteriser (no world lighting, no depth against blocks).

## [5.12.0] — Ki Blast, Rapid Barrage and the Flight Trail redone

Owner request: redo Key Blast (Ki Blast), Barrage and Flight Trails. Read first: Ki Blast and Rapid Barrage are the same effect (one shape, KI_BLAST: power 1 = one orb, 2 to 8 = a volley), drawn before by the Roblox-style toolkit or the 3.x cel shapes; the Saiyan flight had NO continuous trail at all (only a few motes at the burst dash). Compared with what exists: Blast and Barrage are REPLACEMENTS (the old looks stay behind a setting), the Flight Trail is NEW.

- REPLACED (client setting `saiyan.kiBlast2`, default on; false restores the older Ki Blast look): `KiBlastFx` draws Ki Blast as a muzzle flash with an opening ring, a pulsing hot orb in a saturated halo with a slow swirl and a star flare, a tapered streak and three ghosts of the orb along the line, and a pop of star flash, shock ring facing back along the shot, four sparks flung back off the surface and a puff of dust. Rapid Barrage is the same orb smaller (0.75) and lighter, fired 1.2 ticks apart with a little spread, each landing with a flash and sparks and the last one with the ring.
- NEW (server setting `saiyan flight.trail`, default on, plus the client setting above): the Flight Trail. New shape `KI_TRAIL` (appended last, after MAGI_PHASE). While a Saiyan flies and has moved at least 0.8 blocks, the server sends one piece every 4 ticks from the last place to the present one (a hover or a teleport sends nothing); a piece is a tapered saturated ribbon with a hot core, three speed lines sliding back round it and two glows, fading over 14 ticks; a burst dash piece is wider and adds a flash and an opening ring, in the ki colour of the form.
- KEPT: every damage number, cost, cooldown and range of Ki Blast, Barrage, flight and the burst dash; the Roblox-style toolkit and the 3.x Ki Blast (selectable with `saiyan.kiBlast2 = false`); `saiyan.classicVfx` (old particles only) still wins over everything; the other twelve Ki shapes; the textures (no new files).
- Worst case (rule 11): one Ki Blast is at most 25 quads (one orb) and 66 quads (eight orbs), under the engine's cap of 100, `ctx.seg` thins rings by distance and particle setting; one trail piece is 9 quads (burst 18), at most 5 pieces alive for one flyer (at most 54 quads); the server sends at most 5 small packets a second per moving flyer, to players within 96 blocks only, through the per-tick effect budget; per player state is three doubles, reset when the flight ends; nothing is stored, nothing allocates per tick on the server.
- NEW tests: `KiBlastMathTest` (budgets, trail rules, shape appended last, wiring); the self-test `saiyan.kivfx` now expects 14 Ki shapes and checks the budgets.
- Not done: other techniques (Kamehameha, Spirit Bomb, ...) keep their current look. Not seen in a game (no game in the session); no new textures, so nothing was painted: the effect uses the existing Ki textures.

## [5.11.0] — Saiyan evolutions are real: the race stages are on, and every evolution is an event

Owner request: do the forms as actual evolutions you have to go up to. Read first: the forms were already earned (Battle Power, Zenkai, training, mastery of the form before) and the race already had four stages, but the stages were switched **off** by default and an evolution was one chat line. Details in `docs/saiyan_evolutions.md`.

- REPLACED (default only): `phase.race.realRace` is now on by default; false restores the old behaviour. A server that already has the config file keeps its old value: set `realRace = true` in `nusmp/nusmp-saiyan-phase2-server.toml`. The test that pinned the old default was changed on purpose.
- NEW (setting `phase.race.evolutionFx`, default on): a title, thunder, a burst of motes in the form's colour and a "Next evolutions: ..." line (the forms that evolve out of the new one and what they still need) at every new form and every new race stage. `SaiyanForms.childrenOf`, `SaiyanEvolutionFx`; lang keys appended. false = the old chat line and sound.
- KEPT: every requirement number, the form table, mastery, stage rules and buffs, commands.
- Worst case: once per evolution of one player: 3 title packets, 2 sounds, one mote burst through the Fx budgets; nothing per tick; nothing stored.
- NEW tests: `SaiyanFormsTest.theEvolutionChainListsWhatComesNext`, `SaiyanEvolutionSourceScanTest`, and the self-test `db.phase2.race` now checks the chain.
- Not done: a story trial per form; the Great Ape forms (earlier decision). Not seen in a game. Not a copy of the Xenos addon: its files are All Rights Reserved, so only ideas (growth as earned stages, an awakening moment) were taken.

## [5.10.0] — The Goku boss wears the new strand hair; the Saiyan aura becomes the wrap-around flame

Owner request: the hair redesign must apply to the Goku boss as well.

- NEW: `client/playermodel/GsHairLayer` draws the strand hair of 5.9.0 on the Goku boss's player-model body, one hair per step of his ladder (Base black, Super Saiyan and 2 gold, the long Super Saiyan 3 mane, God red, Blue, Blue Kaio-ken, the silver Ultra Instinct forms, Mastered Ultra Instinct). `SaiyanHair.bossHair` maps a ladder step to a hair: the players' table plus Base (his own black spiky hair, no glow) and Mastered (the True Ultra Instinct hair).
- Same settings as the players: `saiyan.hair` and `saiyan.strandHair` (client). Off = the painted skin hair he had before. KEPT: his skins, his aura layer, the ladder, every number of the fight; nothing was removed.
- Worst case (rule 11): no server work, no packet. One boss draws one hair: at most 150 cubes (900 quads) + the same for the glow inside 24 blocks, the light copy (at most 64 cubes, no glow) to 48 blocks, nothing beyond, nothing while he is invisible. Nothing allocated per frame in the layer.
- NEW tests: `SaiyanHairTest.everyGokuBossStepHasAHairAndTheTableOfPlayersIsUntouched`, a source-scan test of the layer, and the CI self-test `saiyan.hair.strands` now checks every step of the ladder.
- NEW (owner: "fully redo the VFX, it is just basic particles"): the **aura shell**, the wrap-around flame silhouette of the anime behind every transformed Saiyan. `saiyan_aura_shell.png` (8 animated frames of a tall flame outline with a bright rim, jagged tongues that move frame to frame and sparks, made by `tools/gen_saiyan_aura_shell.py`, our own generator) is drawn as two upright camera-facing layers (one in the far copy) tinted with the form's glow colour, growing with the power-up and trembling at the burst (`saiyan/AuraShell`, pure and tested). **REPLACED** (only while the new client setting `saiyan.auraShell` is on, default on): the soft one-quad column of light. **KEPT:** the flame tongues, bolts, ground ring, eyes, the charge-up and every particle the server sends; `saiyan.auraShell=false` restores the soft column.
- Worst case for the shell: 2 quads per transformed player (1 beyond 32 blocks), inside the existing `SaiyanLook.MAX_QUADS` budget (the quad count now books the 2 shell quads), nothing allocated per frame. `docs/saiyan_hair/previews/aura_shell_sheet.png` is a **mock-up** of the eight frames tinted gold and blue, not a game screenshot.
- Still basic: the techniques' server particles (Ki Blast, barrage, flight trails) keep the Ki layer of 5.1.0; I did not redo them in this release. Say which effects you mean and I will go through them in order.
- Not seen in a game: how the strands sit on his painted head (the skin keeps its own hair texture under them) and whether the hair should be scaled with his size.

## [5.9.0] — Saiyan hair remade as strands (method learned from the Tensura: Xenos addon)

Owner request: "use this [Tensura: Xenos] link to remake the Dragon Ball Saiyan race I have ... download that mod itself and look how the hair is made." I downloaded the addon and read how its hair is built (docs/saiyan_hair.md, section "Strand hair", and `docs/saiyan_hair/xenos_study.md`). Its licence is All Rights Reserved, so only the method was taken: **no model, texture, number or line of code of it is in this mod.**

- NEW: the Saiyan hair as **strand chains**. A hair is a scalp plus strands grouped by region (crown, front, sides, back, mane, nape); every strand is 3 to 5 tapered cubes nested in one another, each joint bending along an arc, so the tips curl and lag. The layout of every shape is made by small formulas of our own (`saiyan/StrandHair`, pure and unit tested); the painter (`client/aura/StrandHairModel`) bakes one cube tree per shape and detail level and draws it on the head part, so it turns, nods and crouches with the head. Each joint sways on its own through `StrandHair.swayX` / `swayZ` (tips move most, the strands stream back when the player runs, Ultra Instinct hair is looser). Form colour is multiplied into one neutral grey skin (`saiyan_strand_hair.png`, made by `tools/gen_saiyan_strand_hair.py`), lit forms add the glow pass as before, growth at the flash scales the hair from the crown.
- NEW setting `saiyan.strandHair` (client, default on). **REPLACED** by it, only while it is on: the fixed Blender mesh hair. **KEPT:** the mesh hair files, the 16-form table (colour, glow, lit), the tail, the growth and the distance levels; `saiyan.strandHair=false` draws the old mesh hair exactly as before.
- NEW tests: `StrandHairTest` (budgets, anchors on the scalp, crowns lean outward and rise, the SS3 mane hangs low, cube / tip agreement, sway bounds), `StrandHairTextureTest`, a source-scan test of the painter, and the CI self-test `saiyan.hair.strands` (under the `saiyan.hair` smoke prefix).
- Worst case (rule 11): no server work and no packet. Per player at most 150 cubes (900 quads) at full detail, plus the same again for the glow pass within 24 blocks, at most 64 cubes in the far copy and no glow; the existing crowd budget (4 full + 6 far players per frame, nothing beyond 48 blocks, nothing in first person) still applies. Per frame two float writes per cube; the vanilla part renderer makes one short-lived rotation per bent part like every vanilla model.
- Preview: `docs/saiyan_hair/previews/strand_hair_sheet.png` is a **mock-up** drawn from the same cube layout by `tools/saiyan_strand/preview.py`, not a game screenshot.
- Not made in Blender or Blockbench (neither can run in this session): the strands are Minecraft cube parts built in code from the layout formulas. Not seen in a game; the look, the strand count and how much they sway still need your eyes, and each shape can be tuned in `StrandHair.layout`.

## [5.8.1] — Fixes: the floating grimoire no longer jumps when you crouch; the Second Book sigil says why it refuses

Reported with a third-person screenshot: the open grimoire floating low in front of the waist and "glitching". Found by reading the draw code (`client/grimoire/GrimoireFloatClient`): the book (summoned or at the hip) picked its standing or crouching place from a plain yes / no every frame, so the moment shift was pressed or released it jumped 0.2 blocks (the hip belt 0.16), and the pose hung at the low crouch place for as long as shift was held. Shift is also the key that cycles skills and stows the book, so it was pressed all the time.

- REPLACED (looks only, client setting `visual.smoothSneak` in `config/nusmp/nusmp-grimoire-client.toml`, default on; false = exactly the old instant jump): the book, its belt and its strap glide between the standing and the crouching place over 4 ticks (`GrimoireCarry.hand(sneak)`, `hip(sneak)`, `trip(..., float sneak)`, `sneakStep`). The trip from hip to hand and back uses the same smooth amount.
- NEW pure test `GrimoireCarryTest.crouchGlidesInsteadOfJumping` (the ends equal the old poses, the boolean trip equals the 0 / 1 case, a crouch moves in steps of at most a quarter, never overshoots, a bad or huge time gap snaps to the target).
- Worst case: one two-float array per player that has a book (cleaned up every 40 ticks and on logout), a few float operations per owner per frame, no new packet, no server work.
- KEPT: every pose number (HIP, HIP_SNEAK, HAND, HAND_SNEAK), the models, the glow halo, the rune ring, the page flip and all server code.
- Not seen in a game, and I could not confirm this is the only cause: the screenshot shows the book at the low crouch place, which fits, but other things (the body turning after the head, swimming or crawling poses where the book keeps its standing height) are untouched. If it still looks wrong, send a second screenshot or say what the book does (flickers, jumps, clips into the body, double image).
- REPLACED (text only, no setting needed): the Sigil of the Second Book (and every rite refusal) now also writes the reason in chat; before it was only a two-second action-bar line, and a three-leaf mage who clicked it was left thinking the sigil did nothing. A too-low book gets a second line with its leaf count, what is needed, and the ways to get more (`RebirthRules.tierHint`, pure test `tierHintExplainsTheRefusal`).
- NEW doc section in `docs/rebirth.md`: how leaves work. Leaves are rolled once when the grimoire is given (resolve 15 = four, 18 = five) and never grow; today only the Sigil of Rebirth (re-roll), the devil pact (five-leaf) and the admin command change them. The second-book rule `secondBookMinLeaves` (default 4, 3 to 5) is unchanged: set it to 3 to let three-leaf mages use the sigil.
- Worst case of the sigil text: two chat lines per refused click, no tick work. Not seen in a game; I found no code fault in the sigil flow itself (checks, window, mark, wizard hook), so if the sigil still misbehaves for you, tell me exactly what it says or does.
- Build and install: JDK 21, `./gradlew build`, put `build/libs/multiverse-of-anime-5.8.1.jar` in `mods`, replacing the old jar.

## [5.8.0] — Kakashi: rip out his eye (mini-game, three chances) and gain the Sharingan unique skill

Checked first: the mod had no Sharingan skill (only Kakashi's own copy and Mangekyo moves as boss behaviour) and no stun window that a player can use, so everything below is NEW. His existing stagger (`staggerUntil`) is reused.

- NEW eye-rip mini-game (`kakashi_boss.eyeRip`, server setting, default on; false = exactly 5.7.0): each time Kakashi enters a new phase (75 / 50 / 25 percent: three times a fight) he is stunned for `eyeWindowTicks` (default 160 = 8 s, 40 to 600). A player within 4 blocks right-clicks him to grip the eye; the action bar then shows a bar `[----|=====---]` where a marker sweeps back and forth over a zone; a right click with the marker in the zone is a clean pull, `eyePulls` (default 3, 1 to 6) clean pulls in a row rip the eye out; a click outside the zone is a bad pull: `eyeBacklash` damage (default 4, 0 = none) and the pulls start again. Clicks closer than 6 ticks are ignored. `eyeSessions` (default 4) players can play at once. The server decides everything; the client only sends the normal right click.
- NEW unique skill Sharingan (`skill/SharinganSkill`, id `anime_multiverse:sharingan`, UNIQUE type), learned once by the player who rips the eye out (never given twice; a player who has it cannot start the game). Modes: Sharingan Eyes (30 s of night vision, Speed I and a one-in-five chance to read and dodge a melee or arrow blow; 90 s rest) and Read. It is the first stage: its evolution, the Rinnegan, is NOT built yet (decided by the owner, to be added later).
- NEW icon `textures/skill/sharingan.png` (drawn by `tools/gen_sharingan_icon.py` with PIL: a placeholder, not hand-painted art).
- NEW pure test `EyeRipRulesTest` (three windows, the marker stays on the bar, the zone is on the bar and moves, bad pull resets, who may begin, click gap, the bar text), self-test `kakashi.boss.eyerip` (covered by the existing `kakashi.boss` smoke prefix), `KakashiSourceScanTest` lists it.
- Worst case: only while a window is open (8 s, three times a fight): at most 4 players, one action-bar packet each every second tick (about 40 small packets a second at the very most), one sound or burst per click; nothing per tick outside a window; no entity, no world scan; all state lives in the boss and is cleared when the fight ends.
- NOT built: the Rinnegan (the evolution), copying techniques with the Sharingan, an animated rip scene or custom 3D eye, Kakashi's voice lines for the rip (the messages are plain chat text), a lang file entry (English text in code).
- KEPT: everything else; `eyeRip = false` restores 5.7.0.
- Not seen in a game: the feel of the marker speed (period 48 ticks, zone 6 of 21 cells) and the 8 s window are guesses to tune after a play test; use `eyeWindowTicks` and `eyePulls` to adjust.
- Build and install: JDK 21, `./gradlew build`, put `build/libs/multiverse-of-anime-5.8.0.jar` in `mods`, replacing the old jar.

## [5.7.0] — Devils: faster mastery with a requirements list, a Scroll of the Devil, and devils that ask for a contract

Checked against what the mod already has first: the mastery curve, the 10/25/50/75/100 tiers, the kits, the ritual offer ([Sign]/[Refuse], 30 seconds) and `/devil status` all exist and are KEPT. There was no way to read the requirements in one place, no scroll, and no devil that speaks first. So:

- REPLACED (default only, `devil.mastery.gainBoost`, server setting, default 3.0, range 1 to 10; 1.0 = exactly the old speed): mastery grows three times as fast (about 10 hours of active play to 100 percent instead of about 30). It multiplies `gainRate`; the curve's own 0.1 to 10 limit still holds. The daily cap (`dailyCapMinutes`, 360) is unchanged, so the anti-grind limit stays. Existing config files pick the new key up with its default.
- NEW `/devil requirements` and the same list inside the scroll: what each mastery step opens (10, 20, 25, 50, 75, 100 percent: the arts and passives of that devil's kit by name, horns, wings and flight, the Devil Union), how mastery is earned (seconds awakened, arts that hit or miss, kills, blows), the daily cap and this server's hours to 100 percent.
- NEW Scroll of the Devil (`devil.scroll.enabled`, default on): when a contract is signed (and when a grimoire pact devil is bound) the player is handed a written book "Scroll of <Devil>" that explains who the devil is, its price, how the Devil Awakening skill works, the requirements list and the devil's arts with their canon lines. One per devil per player (kept in the player's persistent data); `/devil scroll` gives it again if it is not in the inventory. The grimoire devils have no kit, so their scroll says so.
- NEW devils ask for a contract (`devil.calling.enabled` default on, `chancePercent` default 2, `intervalMinutes` default 20): every 20 minutes a player with no contract, no ritual and no open offer gets one 2 percent roll; a win makes a free devil of the roster speak ("... Make a contract with me.") and opens the usual 30 second offer with [Sign] / [Refuse] (or the terms panel). Supreme devils never come this way (they need a proper ritual); a devil held by someone under One of One is skipped. The ritual's cost items are not taken (the devil asked), the contract's price is, and every gate of signing (bonds, ownership, phase 2) still applies. `enabled = false` restores devils that only come when called.
- NEW crafting recipe for the Chronicle Sigil (`data/anime_multiverse/recipe/chronicle_sigil.json`): shaped, 2 gold ingots, a nether star, 2 amethyst shards, a book, 2 diamonds and an eye of ender (it was only found, never crafted). It is skipped while `arc.arenas` is off (the sigil does nothing then), through the existing `anime_multiverse:config` data condition, which now also knows the key `arc.arenas`.
- NEW tests: `DevilScrollRulesTest` (every step listed, every kit makes a scroll inside the book limits, the boost is a third of the time), `DevilCallingRulesTest` (the roll is 2.00 percent, due time, eligibility, bounds), scan-test lists extended, self-tests `devil.scroll` and `devil.calling` (added to the smoke list).
- Worst case: mastery = no extra work (one multiplication); scroll = one book of at most 12 pages once per signed contract or command, no tick work; calling = one pass over the online players once a minute (a few comparisons each), one roll per player per 20 minutes, two passes over 26 devils and one chat block only on a win; no entity, no world scan, no packet of its own (only the usual ritual sigil to the winner).
- NOT built: a clickable scroll item you craft, per-devil lore beyond the kit's canon lines, a 2 percent chance for players who already hold a contract.
- KEPT: everything else; each part has a setting that restores the old behaviour.
- Not seen in a game (the scroll text is checked by tests and the server smoke test, not read in a book GUI). Build and install: JDK 21, `./gradlew build`, put `build/libs/multiverse-of-anime-5.7.0.jar` in `mods`, replacing the old jar.

## [5.6.1] — Weapon preview tool frames tall weapons whole (tools only, no game change)

- FIXED (`tools/item_preview/preview_weapons.py`): the preview camera was set for sword-sized weapons and cut the heads off the Black Axe of Sloth and the Black Spear of Vanity; it now fits the camera to the weapon's size (short weapons keep the old camera). The game models, textures and Better Combat files are unchanged.
- Worst case: none in game; the change is a developer tool only.
- KEPT: everything else.
- Build and install: JDK 21, `./gradlew build`, put `build/libs/multiverse-of-anime-5.6.1.jar` in `mods`, replacing the old jar (the game is the same as 5.6.0).

## [5.6.0] — Dungeon par time

- NEW (`weekly.parMinutes`, server setting, default 15, 0 = off): a first clear of a Guardian made within 15 minutes of stepping onto its floor pays half as many experience levels again (rounded up, never past 30) and the action-bar line says "Par time!". The floor entry time is one long in the player's own saved data, written only when the floor changes (the existing floor-entered event, no tick scan).
- NEW pure test `parTimeBonus` in `WeeklyRulesTest` (unknown entry time, par 0, a backwards clock never earn it).
- Worst case: one long write per player per floor change, one comparison per first clear; no entity, packet or particle.
- KEPT: everything else; `parMinutes = 0` restores 5.5.0.
- Not seen in a game. Build and install: JDK 21, `./gradlew build`, put `build/libs/multiverse-of-anime-5.6.0.jar` in `mods`, replacing the old jar.

## [5.5.0] — Dungeon replay value: weekly twists and first-clear prizes

Checked against the Mega-Dungeon first: room pools and room variants (`RoomVariants`), rare props (`RareStands`) and the leader-set landing already exist, so they are KEPT as they are. What did not exist, and is NEW:

- NEW (`weekly.enabled`, server setting in `nusmp/nusmp-labyrinth-mega-weekly-server.toml`, default on, false = as before): every real-world week (changes Thursday 00:00 UTC, the same for the whole server) the hostile creatures of the deeper floors get 1 to 3 twists: thick hide (+25% health), swift foes (+15% speed), savage blows (+20% damage), armoured (+6 armour), keen senses (+40% sight range). Floors 30 / 70 / 100 give one / two / three twists (`weekly.floorOne`, `floorTwo`, `floorThree`); `weekly.strengthPercent` scales all of them (100 = as listed, 0 = none). A week's list is a fixed shuffle by the week number, so every player and restart agree and the same twist is never listed twice in a week.
- NEW: `/multiverse mega weekly` shows this week's twists per depth band (any player).
- NEW (`weekly.firstClear`, default on; `weekly.firstClearItem`, default `minecraft:diamond`): the first time a player is standing in a sector when its Guardian falls they get experience levels (1 + floor/10, at most 30) and a few of the item (1 + floor/20, at most 16), once per player and sector, remembered in the player's own saved data (cap 512 sectors per player). Every later kill of that sector pays nothing extra.
- NEW pure tests `WeeklyRulesTest` (thresholds, week shuffle, strength scale, first-clear record and prize) and self-test `dungeon.weekly.apply` (added to the smoke list): a zombie gets 3 twists on a deep floor once, none stack, none on floor 0.
- NOT built (kept for later): par-time bonus, rare rooms of 5-10%, level-10 boss variants, a pity counter. Rare props and room variants already exist.
- Worst case: one floor lookup and at most three attribute writes per hostile creature joining the dungeon, once; one pass over the players of the dungeon per Guardian death; no entity, no packet, no particle, nothing per tick; the week is read from the clock once a minute.
- KEPT: everything else; both parts have a setting that restores the old behaviour.
- Not seen in a game. Build and install: JDK 21, `./gradlew build`, put `build/libs/multiverse-of-anime-5.5.0.jar` in `mods`, replacing the old jar.

## [5.4.0] — Goku's adaptation cue (ring + chime) and Kakashi's Raikiri miss stagger

The Kakashi brief list was checked against his 29 existing moves first: kunai, Kawarimi (log swap on a 6% hit, once per 13 s), earth wall, ninken root (2.2 s), Sharingan copy of the strongest hit, Water Dragon, Kamui vortex and the per-phase charge limits already exist, so only the missing mechanic was added.

- NEW (`goku_boss.adaptCue`, server setting, default on, false = the old chat line): when Goku adapts to a kind of damage (melee, projectile, magic, fire, explosion, lightning, other) a coloured ring grows from his feet (colour per kind, bigger per stage) and an amethyst chime rises in pitch with the stage, instead of a chat line. The ring uses the existing `GokuFx.ring` and the shared particle budget.
- NEW (`kakashi_boss.missStagger`, server setting, default on; `missStaggerTicks`, default 36 = 1.8 s, 0-100): a Raikiri, Kamui Raikiri or Lightning Cutter dash that hits nobody leaves him staggered and broken (open to every blow, no Kamui), the way the brief and the anime show a missed Chidori. A hit still costs him nothing. False = a miss costs nothing, as before.
- NEW self-test `kakashi.boss.miss` (covered by the existing `kakashi.boss` smoke prefix); `KakashiSourceScanTest` lists it.
- CHECKED, NOT CHANGED: the Kamui pocket arena of the brief is the existing Kamui Vortex (pulls the foe in, bounded, 3 per phase).
- Worst case: Goku cue = 1 ring (at most 16 particles through the budget) + 1 sound per adaptation, at most one per adaptation stage; Kakashi = 2 field writes per missed dash, no packet, no entity.
- KEPT: everything else; both changes have a setting that restores the old behaviour.
- Not seen in a game. Build and install: JDK 21, `./gradlew build`, put `build/libs/multiverse-of-anime-5.4.0.jar` in `mods`, replacing the old jar.

## [5.3.2] — Brief check: Half-Starvation unlocks at half mastery, Sinbad's scream and ultimate, Goku's dodge limit

Brief items 4-8 were checked against the code first. Most of what the brief asked to build already exists, so this release only tunes (nothing new is built).

- CHECKED, NOT CHANGED: the Black Axe of Sloth and Black Spear of Vanity are separate Lord weapons, not forms of Greed, and were already rebuilt in Blender (3.9x, `tools/blender/lord_weapons.py`, three forms each); the axe has a crescent head with a beard spike, the spear a leaf head and a fan. Greed's own forms are the sword, bow, scythe, shield, staff, gauntlets, dual blades and spear. Previews drawn the way the game draws them: `docs/berserk_weapons_previews/`. The grimoire already has the hip, travel and open states with attribute emblems and glowing runes (`docs/floating_grimoire_spec.md`, `docs/grimoire_revamp.md`). Sinbad already has three phases, telegraphs, safe spots for his Extreme Magic and a punish recovery, and Leraje is not used. The dungeon bosses were reworked in waves 1-3 (`docs/dungeon_bosses_audit.md`). Weekly modifiers, room pools, first-clear rewards and Kakashi are new features and were not built.
- NEW (`lords.halfStarvedUnlockPercent`, server setting in `nusmp/nusmp-lords-server.toml`, default 50, 0 = always available as before): Half-Starvation (the second mode of Lord of Gluttonous Greed) can be switched ON once that skill's own mastery reaches 50% (canon: Fate had unlocked half of his Gluttony skill, chapter 169). A refused switch makes a low heartbeat sound, no chat line. Switching it off is always allowed. The Half-Starved Mastery bar was not used for the gate: it only grows while the state is on, so it could never be reached.
- NEW (`sinbad_boss.screamSlowAmp`, default 4, range 0-9, 9 = the old root): Zepar's Command Scream gave anyone looking at him Slowness 10 (a full root) for 2 s; it is now Slowness 5 (slowed by three quarters), still with the 2 s blindness.
- CHANGED: Sinbad's Bararaq Inqerad-Saiqa (the giant lightning blade) winds up for 4 s instead of 3.5 s (table value; his safe spots and 3 s recovery stay). Pure test `SinbadTableTest` pins both.
- NEW (`goku_boss.omega.masteredDodgesPerWindow`, default 3, range 1-8, 8 = the old limit): Mastered Ultra Instinct dodged up to 8 hits per 6 s with a 92% chance, so a melee player lost about four hits in five; it is now 3 per 6 s.
- CHECKED, NOT CHANGED: the Ki Barrier already has a 30 s cooldown and 6 uses per fight, and the 4.107.0 true damage lands even when the normal part is turned away. The per-second damage budget is a ceiling (6% of maximum health), not a reduction, so a group is not slowed by it and a solo player is not under it; scaling it with player count would only let a group kill faster, so it stays.
- Worst case: no new tick work, no packet, no entity, no particle; one extra comparison per Goku dodge check and one comparison per Half-Starvation press.
- KEPT: everything else; every change has a setting that restores the old value.
- Not seen in a game. Build and install: JDK 21, `./gradlew build`, put `build/libs/multiverse-of-anime-5.3.2.jar` in `mods`, replacing the old jar.

## [5.3.1] — Invisible-entity checks: boss culling box and portal render state

- CHECKED (brief item 3, from the code, not in a game): no mixin of the mod touches entity tracking or sync (`LevelGuardMixin`, `LevelChunkGuardMixin`, `OverlordUndeadHandlerMixin` only guard dungeon block sets and a handler); the render-state code in `FxRenderer`, `VfxVertexBuffer`, `VfxBlend` and `ManaZoneClient` sets and restores depth, cull, blend and the shader colour; every `RenderLevelStageEvent` user draws its own meshes and ends its own buffer batch; none advances an animation inside `render()`.
- FIXED (`vfx.bossCullGrowth`, client setting in `nusmp/nusmp-performance-client.toml`, default on, 0 = the plain hitbox as before): the Zogratis-family bosses are drawn far larger than their hitbox, and Sodium / Entity Culling decide with `getBoundingBoxForCulling()`, so a boss could vanish when its small box left the view while its body still showed. `ZogratisBoss.getBoundingBoxForCulling` now returns the hitbox grown by that many blocks. Pure maths test `BossCullGrowthTest`.
- FIXED: the portal warp pass left face culling off for the rest of the frame, and a failed portal shader draw left blend, cull and depth-mask state behind; both now restore it (`PortalClient`).
- Worst case: one box per boss per frame, nothing per tick, no packet, no entity, no particle.
- KEPT: everything else; the only behaviour change is the larger culling box (setting restores the old one).
- The owner's 15-minute test for a still-invisible entity: (1) F3+B: if the hitbox shows but the model does not, it is a render problem; no hitbox = the entity is not sent. (2) Press K (Iris shaders off), then on again; if the entity shows only with shaders off, set `allowUnknownShaders=true` in `config/iris.properties`. (3) Video Settings: turn entity culling off, and toggle the Entity Culling mod. (4) Swap the jar back to 4.107.1 for one session to see if it is this mod. (5) Remove ImmediatelyFast, EMF, ETF and Veil-based mods one at a time. (6) Halve the other non-library mods and bisect.
- Not seen in a game. Build and install: JDK 21, `./gradlew build`, put `build/libs/multiverse-of-anime-5.3.1.jar` in `mods`, replacing the old jar.

## [5.3.0] — Idle dungeon lanes can be reclaimed (setting, off by default)

- NEW (`party.laneCleanup`, server setting, `OFF` default = 5.2.0 behaviour, or `ARCHIVE` or `DELETE`; `party.laneIdleHours`, default 168): a dungeon lane (the floors of one solo player or FTB team) that nobody of its party has entered for that many hours of server running time is freed at server start: its party leaves the book, its floors are forgotten and its number stays reserved. At the NEXT start, before the dungeon dimension loads, its region, entities and poi files are moved to `world/dungeon_archive/lane-<n>/` (ARCHIVE, saves no disk, nothing lost) or deleted (DELETE, frees the disk); only then is the number given out again. Lane 0 (the shared lane) is never freed, and a lane with no recorded use (an older world) is stamped at the first start so nothing is taken at once.
- NEW: `/multiverse mega party lanes` (every lane with last use, size on disk, players inside) and `/multiverse mega party free <n>` (free one by hand; refused while the setting is OFF).
- FIXED/CHECKED: lanes were already given out only at the gate and by admin teleports, never on joining or in the Hub. Sector ids are no longer reused after a lane is freed (`MegaData.nextSectorId`), so old references cannot land on another party's floor. A player who logged out inside a freed lane is sent out at login.
- A returning player keeps their deepest-Landing record but starts at the first Landing; the floors are built again as they walk. The brief assumed the deepest Landing would be rebuilt at once: it is not.
- Worst case: start: one pass over the book and a listing of three folders; running: a loop over the players inside the dungeon once per 60 s, at most one save per lane per 10 minutes, one check per login; no packet, no entity, no chunk load.
- NEW: `LaneReclaim`, `LanePurge`, `PartyReclaim`, `LaneReclaimTest`, self-test `party.reclaim` (prefix `party` is in the smoke list). KEPT: every other dungeon rule, lane maths, settings and saves (the book gains two optional tags).
- NOT built: mob caps per lane, arena-only chunk loading, spread floor building, the shared boss-realm cells. Not run on a real server.
- Build and install: JDK 21, `./gradlew build`, put `build/libs/multiverse-of-anime-5.3.0.jar` in `mods`, replacing the old jar. To use it: in `world/serverconfig/nusmp/nusmp-labyrinth-mega-party-server.toml` set `laneCleanup = "ARCHIVE"` (or `"DELETE"`), restart once to free idle lanes, restart again to move or delete their files. Back the world up first.

## [5.2.0] — Goku can always be hurt: stuck form-bar fixed, a hit never deals less than a share

- FIXED: after an abandoned fight or a reload Goku could be left inside the form-bar change (`barBreak`) with no wind-up running, which kept him locked (the bar was never refilled and hits stayed at 0). Every tick now clears that state when no wind-up and no pending form are running (`unstick`). It is the first thing checked in the brief's Goku item.
- NEW (`goku_boss.minHitShare`, server setting, default 0.35, range 0-1, 0 = the 5.1.1 behaviour): every hit that reaches Goku deals at least this share of its damage after all of his reductions (form defence, armour, Kaio, the Omega adaptation and the Ultra Instinct damage mix), so stacked reductions can no longer bring a melee hit to nothing. The Ki Barrier, the dodge and the framework's per-second damage budget are as before.
- NEW: self-test `goku.boss.melee40`. It clears a stuck form bar, then for every one of the form ladder's steps sets the form and lands 40 melee hits; it fails if no hit lands or his health never drops. Pure maths in `GokuAdaptMath` stays covered by `GokuAdaptMathTest`.
- Worst case: no new tick work (one boolean test per tick per boss, at most 4 bosses), no packet, no entity, no particle.
- KEPT: everything else of 5.1.1 (Mahoraga-style adaptation and its settings, the Ki layer routing, forms, moves).
- NOT changed and not proven: the Ultra Instinct dodge rate in the Mastered form, the Ki Barrier against true damage and the per-second budget with several players; they are untouched and nothing was seen in a game.
- Build and install: JDK 21, `./gradlew build` (Windows `gradlew.bat build`), take `build/libs/multiverse-of-anime-5.2.0.jar` into the `mods` folder of a NeoForge 1.21.1 instance, replacing the old jar; the new setting appears in the server config on first start.

## [5.1.1] — Goku no longer becomes undamageable: Mahoraga-style adaptation

- FIXED: Goku Omega's adaptation could take up to 75% off one kind of damage (melee after about 16 hits), on top of his form's defence and armour, so a player who kept hitting him did next to nothing. It now works like Adaptability / Divine General Mahoraga of Tensura More Skills (read from the mod's jar): he learns each damage kind (melee, projectile, magic, fire, explosion, lightning, other) in stages 1-5 (1 to 5 hits), takes 1% less of it from the first hit, +1% per 3 further hits, at most 25% less (50% in Mastered Ultra Instinct). He never becomes immune: no setting lifts it above 90%. He does not forget inside a fight; every fight starts from nothing.
- New server settings in `goku_boss`: `mahoragaAdapt` (default true; false = the old Great Sage curve, 6% per hit from the 4th, 75% cap, with the decay), `adaptBasePercent` 1, `adaptHitsPerPercent` 3, `adaptMaxPercent` 25, `adaptMaxMasteredPercent` 50.
- NEW: `GokuAdaptMath`, `GokuAdaptMathTest`. Cost: one int array of 7 per fight, no tick work.
- NOT changed and not proven: his other defences (form defence up to 30% off, the armour part of it, the Ki Barrier, the Ultra Instinct dodge, the framework's per-second damage budget) are as before; if he still takes almost nothing from your hits after this, tell me which form and which weapon and I will read those next. Nothing was seen in a game.

## [5.1.0] — Goku boss drawn with the Dragon Ball Ki layer

- NEW (`goku_boss.kiVfx`, server setting, default true; false = the particle-only look of 5.0): Goku's Kamehameha (`KI_BEAM`), the Kamehameha charge in his hands (`KI_CHARGE`, every 10 ticks of the telegraph), the Spirit Bomb gathering over his head (`KI_SPHERE`, every 20 ticks) and its landing, the form power-up shocks (`KI_SHOCKWAVE`), his fast punches (`KI_STRIKE`) and the Ultra Instinct dodge (`KI_AFTERIMAGE`) now also send the same Ki effects the Saiyan race uses, in the colour of his form. The particles stay and the client switch `saiyan.classicVfx` still turns the Ki layer off.
- Worst case: one effect packet per technique (Kamehameha once per shot; charge 1 per 10 ticks; Spirit Bomb 1 per 20 ticks; punch 1 per punch gap; dodge once per dodge), at most 4 Goku bosses (global cap), each packet to players within 96 blocks and through the per-tick effect budget; quads per effect are the layer's own (<= 75, engine cap 100).
- NEW: self-test `goku.boss.kifx`.
- NOT built: a new Ki aura shape (flame spikes and lightning round the body); the aura stays particles for now. Nothing was seen in a real game.

## [5.0.0] — Version line reset, compact creative menu, one HUD column, the Carriage follows its form, dungeon parties follow their leader and share loot
- FIXED (versions): the number had run to 4.107.x. It rolls over now: 5.0.0 is the next major, and no part passes 99 again (CLAUDE.md rule 4). Older changelog entries keep their numbers.
- FIXED: the creative menu had about 43 mod tabs (7 type tabs, 7 franchise tabs, 28 verse tabs, Dungeon Loot). The default is now the compact menu: the 7 franchise tabs, "Misc" (every item no franchise owns, so nothing is lost) and Dungeon Loot. Dragon Ball and the other verse-only items sit in Anime Worlds.
- NEW (client setting): `visual.compactTabs` in `config/nusmp/nusmp-franchise-tabs-client.toml`, default true. false brings back every older tab (the type tabs, the franchise tabs and the verse tabs); `franchiseTabs` off also gives the old layout.
- KEPT: every item, tab id and registration (the hidden tabs are only empty); items, recipes, saves, the Time Magic VFX.
- Cost: client menu fill only (one shared fill per menu rebuild as before). No server work, packet or entity. Not seen in a real game.
- FIXED (Vassal Carriage): the carriage in the world always looked like the plain one while the item changed with the form. The carriage now carries the form of the wielder's weapon (a synced string, refreshed every 10 ticks from the bond) and is drawn with that form's own mesh, skin and glow (War Carriage, Queen's Chariot, Filolial, Hourglass Sand); a form with no mesh gets the plain carriage; `vassalForms.classic` uses the pre-remodel meshes.
- FIXED (Vassal Carriage): the carriage item is no longer drawn in the hand while the carriage stands in the world (first and third person, any viewer). The owner's sneak + right click on the carriage picks it up (it leaves, riders are put on the ground, the item shows again); a plain right click still boards. Client setting `vassalForms.carriageInWorld` (default true; false keeps the item drawn). The item itself never leaves the slot, so the techniques keep working.
- FIXED (HUD): the hero weapon panel, the Lord / Berserk weapon bars, the Greed line, Beast Will, Saiyan, Shishou, the Devil contract panel and the relic key line each had their own screen place and overlapped. They now share ONE column on the left (hero weapon, Lord bars, Greed line, Beast Will) and ONE on the right (Saiyan, Shishou, Devil, relic keys), stacked upward from the bottom with a gap; a panel that is not shown takes no room. New `HudDock`. GUI Move still works (a moved panel keeps its place). Client setting `models.unifiedHud` in `nusmp/nusmp-heroweapon-client.toml`, default true; false = every panel at its old place.
- NEW (dungeon + FTB Teams, `[party]` in `nusmp/nusmp-labyrinth-mega-party-server.toml`): `leaderLevel` (default true): a team member who goes through a gate (not sneaking) arrives at the Landing the team LEADER (the FTB team owner) would arrive at, so the whole party starts on the leader's floor, deeper or shallower than the member's own record; read while the leader is online, otherwise the member's own record as before. `shareLoot` (default true) with `shareRadius` (48): what a dungeon monster drops when a team member kills it is divided EVENLY between the living team members in that dimension near the kill (each stack cut into equal parts, remainders rotate per team, one-item stacks go round in turn), straight into their inventories (what does not fit drops at their feet), one chat line each with the split. Without a team, with FTB Teams absent, or alone near the kill nothing changes. false on either = the behaviour before 5.0.0.
- NEW: `PartyLeader`, `PartyLoot`, self-test `party.loot` (the `party` prefix is already in the CI smoke list), `PartyLootTest`.
- NOT built: the popup to pick loot by hand (the even split is the rule); chests, vault pedestals and boss trophies still follow their own rules; the leader's depth is not read while the leader is offline.
- NEW: `HudDockTest`, `CarriageFollowsFormTest`; settings `unifiedHud`, `carriageInWorld`, `compactTabs` (all client, looks only).
- NOT in this release (asked, still to do): Goku's Ki-layer anime VFX (reference pack received), real 3D models for abilities that should have one (shields etc.), merging the HUDs into ONE panel with sections (this release stacks them in one column; the transient centre / top panels, the quest tracker, the Curse bar and the Doubles list were left where they are).
- Cost: client only. Carriage: one synced string on the entity (sent when it changes), one 3-field map read per drawn weapon, at most 64 cached looks. HUD: two ints per panel per frame. No server tick work, no new packet beyond the entity data. Not seen in a real game.

## [4.107.1] — Goku VFX preview mock-up (tools and docs only, no game change)
- NEW (tools): `tools/goku_vfx_preview/preview.py` replays Goku's emitters (`GokuFx`, 4.107.0 richFx) tick by tick and draws a software mock-up; the sheets and GIFs are in `docs/previews/goku_vfx/`. Script-made, not the game.
- Finding: the particle-only visuals do not yet match the anime (flame auras, thick Kamehameha, solid Spirit Bomb need client-drawn meshes); waiting for the owner's reference images before the Ki-layer build.
- KEPT: everything in the game is unchanged from 4.107.0.

## [4.107.0] — Goku: true damage that always lands, a stronger Goku, richer ki visuals
- NEW (true damage, `trueGuarantee`): the true part of every blow now ALWAYS lands. It is delivered even when the normal part is blocked or dodged, `anime_multiverse:goku_true` joined the vanilla "ignores hit-immunity / shield / cooldown / invulnerability" tags and Tensura's `bypass_dodge`, and the health really lost is measured: if another mod's rules ate part of it, the missing health is taken directly (a lethal rest goes through the game's own death route, so totems still count). Never touches creative or spectator players.
- NEW (`trueFloor`, 0.03): the true part is at least 3% of the victim's MAX health in his top form (1.2% in Base), so a victim with a huge EP, whose normal blow is cut to almost nothing, still feels it.
- NEW (`trueFeedback`): a white-blue flash on the victim and an action-bar line "True damage -N" (at most one per victim per second) so the true part can be seen.
- NEW (`powerUp`, `powerUpHealth` 1.5, `powerUpDamage` 1.35): Goku is stronger: more health and damage on top of the preset / EP scaling / your own multipliers, still under the factor caps, and his free punches come 20% faster (14 -> 11 ticks).
- NEW (`richFx`): richer ki visuals through the shared particle budget: aura layers (bright core, rising ki flames, a flame of ki above the head, a pulsing ground ring), a helix of ki while he powers up, a pillar-and-shockwave when a form takes hold, rings with an inner ring, a beam with a white core and sparks, a streak on every punch.
- KEPT: every old setting, the 4.103.0 split (`splitDamage`, `trueShare`, `spiritShare`), the forms, moves, EP ladder and all models; `trueGuarantee`, `powerUp` and `richFx` false give the 4.106 Goku exactly.
- Cost: no new entities. At most one extra `hurt` per landed blow plus a measurement; the visuals add at most about 14 packets per aura call (every 4 ticks) and 12 per helix call (every 2 ticks during a 40-tick power-up), all through `PerfBudgets.particles`; the feedback line is rate-limited to 1 per victim per second (map of at most 16).
- Tests: `GokuTrueDamageTest`, self-test `goku.boss.truehit`.
- Not seen in a real game: how Tensura's own damage rules treat the extra true hit beyond what the direct top-up already covers; the new visuals were not looked at in the game.

## [4.106.1] — Summoner creatures: the models remade from the reference pack
- REPLACED (fully remade): Hayate (white lion-maned wolf with the forehead gem, black socks and claws), Cerorin (three snarling heads, spiked mane), Rocanel (horned stone knight with the studded ring shield), Mira (the big cracked stone knight and slab sword), Hatch (upright queen hornet: huge black manga eyes, white thorax, striped abdomen curled forward under her, hooked sting, big wings), Ellie (slim porcelain girl: long wavy olive-gold hair parted in the middle and swept round her face, big teal eyes, black bows with white ear ribbons, black choker bow on the frilled V bib, navy dress with puff sleeves), Okiyosan (white kimono with crossed lapels and grey obi knot, candle headband with burning flames, long black hair, half-lidded fanged smile, the nail), Dradra (bulky four-legged horned dragon: fanged wedge head with brow and cheek horns, black spine blades, black claws, pale belly plates, wings, spiked tail), Merus (curly golden hair, halo, brow gem, abs, collar gem, gold-and-black bracers, white wrap, big feathered wings with barbs).
- FINE-TUNED (kept, improved): Tsubame (white wing bars, fanned primaries, barred forked tail, eyed head), Solarin (rounder potato body, lashed face, dark headband, thin pale limbs), Genbu (domed shell with lime hexagon scutes and rim, drooping eyes, beard, lime-edged flippers).
- NEW (tools only): the preview script has a zoom view (`ZOOM=1`), the painter has a decal system, a 512 sheet and more materials (stone, feather, hair, chitin, membrane).
- KEPT: species ids, clip names (idle / walk / attack / ability), hit boxes, health, damage, speed, every setting (`summonerCreatures`) and all game logic; only the models and their textures changed.
- Cost: no new entities, packets or ticks. Each model is 24-102 cubes (at most 612 quads) on one sheet; same draw path as 4.106.0.
- Not included: Blockbench or Blender were not available in the session, so the models are still script-written (Blockbench sources included); the previews are software mock-ups and the models were not seen in a real game.

## [4.106.0] — Summoner: the real Hell Mode creatures
- NEW: the Summoner's cards call custom GeckoLib creatures of the anime: Hayate and Cerorin (Beast / Legion), Rocanel and Mira (Stone), Ellie and Okiyosan (Wraith). One entity type `anime_multiverse:summon_beast`, twelve species, a glow mask each.
- NEW: every cast shows its creature for 3-4 s: Hatch (Insect), Genbu (Fish), Ellie (Spirit), Dradra (Dragon), Merus (the Angel), Tsubame (Bird pulse), Solarin (Grass pulse). Harmless, one per owner, outside the summon cap.
- NEW: very strong: creature health and damage are the card's numbers times a species factor times the tier power (Unique 1, mastered 1.25, Ultimate 2, mastered Ultimate 2.5).
- NEW: setting `summonerCreatures` (default on; off = the vanilla wolf, golem and vex of 4.105.0). Self-test `summoner.creatures`.
- KEPT: the ledger, cap, expiry, steering, Strengthening, Deputize, Synthesis, every mode and its unlock; the vanilla creatures behind the setting.
- Not included: the Allen boss, the other 31 summons, Summon Cards / Grimoire drops, the Hell Mode race. Models are script-written (Blockbench sources included), not made in an app; not seen in a real game; numbers are guesses. See `docs/summoner_creatures.md`.

## [4.105.0] — Sinbad: three phases, more health, the Magi look, anime drops
- NEW: Sinbad fights in three phases: King of Sindria, Djinn Master (from power 60: a break with Rukh feathers, a second health bar, equips 16 s, switches faster) and the Seven Seas (the Gates, as before). Settings `sinbad_boss.phases` (false: the old fight), `sinbad_boss.healthFactor` (2.5: his 3200 health times this; 1.0 keeps it).
- NEW: Sinbad and the player's Djinn use the Magi VFX layer: golden vessel sigil on Djinn Equip, Magoi aura, Rukh flocks along his beams, the Extreme Magic's sky sigil and shockwave, the phase break. Settings `sinbad_boss.magiVfx` and `djinnLook.magiVfx` (false: the old circle and effects only).
- REPLACED: Sinbad's drop table (boon: water breathing, conduit power, luck, strength; gold and emerald blocks, amethyst shards, heart of the sea, magic stones, netherite scrap). The one-of-one stays; the old table is kept in `docs/classic_drops/`.
- FIXED: the steps a boss move queued with `later` (Seven Seas chain, saber flurry, cage chain) no longer fire into the next fight after a reset (an epoch counter in the boss framework).
- KEPT: every move and its order, the one-djinn rule, Magoi Manipulation, foresight, the old magic circle, the Time Magic VFX.
- Cost: no new entity; an aura packet every 25 ticks per Sinbad while a djinn is worn, one packet per ranged move, at most 4 Sinbads. Not seen in a real game; the numbers are first guesses. The shared Index-style boss frame is not part of this release.

## [4.104.1] — Deku and Luffy design pack filed (docs only)
- NEW: `docs/deku_luffy/` with the owner's master design (7-form Deku and 7-form Luffy bosses, drops, hidden races) and the two lore files. No game change; the reference images are not shipped.

## [4.104.0] — Rarities that make sense, a stronger Shishou, telekinesis that attacks
- NEW: character spawn eggs take their rarity from the character: friendly characters COMMON, bosses by tier (1 UNCOMMON, 2-3 RARE, 4-5 EPIC). The fixed eggs are set too: Zogratis x4, God of Order, Devil Avatar EPIC; Goliath, Charybdis, Floor Warden RARE; Charmy UNCOMMON; the quest giver and merchant stay COMMON. Setting `arc.eggRarityByTier` (applies to eggs given or taken from the creative tab; the fixed eggs have no switch).
- NEW: Djinn Seals and Djinn weapons take their rarity from the Djinn: the main cast of Magi (Baal, Amon, Vinea, Focalor, Zagan, Zepar, Furfur, Paimon, Agares, Belial) EPIC; the others RARE if their Extreme Magic hits as hard as the roster median or harder, UNCOMMON if softer. Fixed when the item is registered, so no setting; the old single EPIC grade is in this changelog's KEPT note only as history.
- REPLACED: Shishou (the sword of Reincarnated as a Sword) hits harder: the growth of his attack with level, its cap and the cap of a strike are multiplied by `shishou.powerBoost` (default 1.75; level 100 about 131 instead of 78.5; 1.0 gives the old numbers; the start stays 8.5). The attack-growth cap now also rises with `damageScalePercent` above 100 (it stayed at 70 before).
- NEW: Telekinetic Grasp no longer only lifts: after 1.5 s each lifted creature is hurled where you look (hard hit) and the creatures near where it lands take half of it. A sword thrown with Telekinesis flies at once at the creature you are looking at. Setting `shishou.telekinesisAttacks` (false: the old lift and idle hover).
- NEW: the Mind Stone's Telekinesis throws the lifted mob as a missile: every mob along 14 blocks of its flight (up to six, never a player, boss or ally) takes 60% of the throw and is knocked on, and it bursts at the end. Setting `stones.telekinesisSweep` (false: only the thrown mob is hurt).
- KEPT: every old rarity table, tooltip grades, items, abilities, cooldowns; the Time Magic VFX.
- Cost: no new entity or tick work. One scheduled call and at most four creatures per Grasp, one box query per sword throw and per Mind Stone throw (at most six hits). Not seen in a real game; the hurl direction and which of the two telekinesis acts you meant are untested.

## [4.103.3] — One grade on an item's tooltip, not two
- FIXED: an item that has a rank of its own showed two grades that could disagree. Black Sword Greed read "★★★★☆☆☆☆ Unique Grade" in the banner (the guess from its category and vanilla rarity) and "★★★★★★★ Genesis Grade" in a second line (its rank in `rankings.json`). The banner now shows the item's own rank (stars, grade and place) and the second rank line is gone; the banner colour, name colour and frame follow the same grade. A Djinn weapon keeps its per-hit number on a short "Weapon hit N" line.
- KEPT: `rankDisplay.rankDisplayClassic` true keeps the plain "Rank: ..." text line (and the banner shows the plain grade); relic tooltips, categories, the Type row, the footer, every rank in the table.
- Cost: client tooltip text only; one table lookup per item when its style is first built (then cached). No packet, no server work. Not seen in a game; the unit test covers the style swap.

## [4.103.2] — Unique Guardian: only a destroyed floor drop goes back into the pool
- FIXED: a 1-of-1 that was not seen in its holder's inventory, ender chest, Curios or open menu started a grace clock and, after five minutes, went back into the loot pool (a duplicate could then appear). An item in a Sophisticated Backpack, a storage or drawer mod, a vault or any other modded container was counted as lost. Now (`nusmp/nusmp-unique-server.toml`, `unique.floorOnly`, on): the only way a unique returns is when its dropped item is destroyed on the floor (removed from the world, lost in the void). Not seeing it never counts, a holder who stays away never frees it, and a removed container never frees it.
- KEPT: `floorOnly` false restores the 4.23.0 clocks (`graceSeconds`, `absenceDays`, container check) exactly; dropped uniques are still indestructible and lifted out of the void; old copies after a return still dissolve; the Holy Weapons' bond rule (holder away for good) is unchanged; the `/multiverse unique release` operator door.
- Cost: removes work (no per-player missing check, no minute-pass absence or container check). Not seen in a real game with a backpack mod; the self-test runs both the old clocks and the floor-only rule.

## [4.103.1] — Goku's EP is gentle: 1 to 10 billion, never above 100 billion
- REPLACED: Goku's default EP ladder, 1 trillion in Base to 500 trillion in his last form, was far too high for servers that keep Tensura's EP scaling on. It is now 1 billion to 10 billion (`goku_boss.epStart`, `epEnd`).
- NEW: `goku_boss.epTame` (on): the climb from Base to his last form is held to `epMaxClimb` (10x) and his last form never goes above `epCeiling` (100 billion), whatever the numbers or the players say. The ladder is slid down, never squashed, and it also pulls down an old config that still says 1 trillion / 500 trillion. The players still raise his Base (smart spawn) and the one-hundredth floor stays, both only up to the ceiling.
- KEPT: `epTame` false restores the 4.102.0 ladder exactly as `epStart`/`epEnd` say; the 1% form floor, smart forms, smart spawn of the other bosses, moves, health, forms, Time Magic VFX.
- Cost: pure arithmetic once per form change; no new entity or packet. Not seen in a real game.

## [4.103.0] — Goku hits with true and spiritual damage and answers the DxD mod's Divine Dividing
- NEW: every blow Goku lands is split into a normal part, a TRUE part (ignores armour, enchantments, resistance and barriers) and a SPIRITUAL part (Tensura's spiritual type: passes barriers and dodges). 30% true and 20% spiritual in his top form, 40% of that in Base, rising with each form. Settings `goku_boss.splitDamage`, `trueShare`, `spiritShare`.
- NEW: the damage types `anime_multiverse:goku_true` and `goku_spirit` with their tags (Minecraft `bypasses_*`, Tensura `is_spiritual`, `bypass_barrier`, `bypass_dodge`, `bypass_protection_enchantment`) and death messages.
- NEW: Goku answers the Devil x Slime (DxD) mod and any mod in `goku_boss.counterMods`: its harmful effects (Divided, Reduced, Compressed...) do not take hold on him, attribute changes it puts on him are purged twice a second, its damage is halved against him (`counterDamage`), and each shrugged-off debuff makes him flare his ki (a ring and a shove, no damage). Settings `counterMods`, `counterEffects`, `counterDamage`, `counterFlare`.
- REPLACED: nothing; `splitDamage` false gives the single plain hit back. The hit cap still limits the whole blow.
- KEPT: his moves, form table, EP ladder, hit cap, Omega mode; the Time Magic VFX.
- Cost: at most two extra hits per landed blow. Not seen in a real game; how Tensura's resistances treat the spiritual type is untested.

## [4.102.0] — Goku: 1 to 500 trillion EP from the players, held at 1% between forms, smart form skipping, smart spawn for all bosses
- NEW: Goku's own EP climbs with his forms, 1 trillion in Base to 500 trillion in his last form (settings `goku_boss.epLadder`, `epStart`, `epEnd`).
- NEW: he scales to one hundredth of the player he fights (`goku_boss.epPlayerShare`, 0.01): his EP is never below 1/100 of the strongest player's EP near him.
- NEW: every form change now happens with Goku held at 1% of his health (`goku_boss.formFloor`); he cannot be hurt below it, so the change is forced. Before: held at 1 health when the bar ran out.
- NEW: smart forms (`goku_boss.smartForms`, `maxFormSkip` 3): against a player far above his EP he skips forms instead of going in order, one per doubling of the player's EP, never above his top form.
- NEW: smart spawn for all bosses of the mod: when one spawns, its base EP is raised to a share of the strongest player's EP in its dimension (more for a group): Goku 1.0 (heaviest), Sinbad 0.6, other bosses 0.4, Kakashi 0.3 (lightest). Goku's whole EP ladder is lifted by it. Settings `bossRules.epFromPlayers`, `epStrictness`, `epPerPlayer`. Only raises, never lowers. The seven older bosses (ExistingBossSpawner) are not covered yet.
- NEW (groundwork, not used yet): the Magi/Magoi VFX layer shapes `MAGI_EQUIP/AURA/RUKH/EXTREME/PHASE` and `tools/vfx_preview/scenes.d/magi.json`.
- REPLACED: the form-bar hold of 1 health became the 1% floor (`formFloor` 0 restores it).
- KEPT: his moves, health scaling, form table, trigger lines, Omega mode, farewell, every other setting; the Time Magic VFX.
- Cost: no new entity or packet; one EP write per form change and per 5 s scan. Not seen in a real game; effects of 500 trillion EP on Tensura damage and on Saiyan Battle Power are untested.

## [4.101.0] — The advancement screen is split into 15 organised tabs
- FIXED: every advancement hung under one root, so the screen was one column about 333 rows tall that players could not move around in. The same tree is now cut into 15 tabs (Multiverse of Anime, Magic Awakening, the Soul tabs, Spells, Character Pages, Bosses and Challenges, Relics and Weapons, Dungeon, Story, More Sagas, Faces 1 and 2), 14 to 30 rows each. The tab background is unchanged.
- NEW: 15 tab-head advancements under `advancement/tab/` (they complete on the first tick, no toast, no reward), `tools/quests/adv_layout.py`, `AdvancementLayoutTest`, `docs/advancements.md` section "The tabs".
- NEW: `ADV_LAYOUT=classic` on the generator restores the old single tree.
- REPLACED: only the `parent` of 55 branch heads (to their tab head); `devil/contract_crafted` got a parent (it was a stray root without a background).
- KEPT: every advancement id, criterion, reward, quest-book link and saved progress; the background texture; the Time Magic VFX.
- Cost: data only, no tick work, packet or entity. Not seen in a real game; the Earth Soul (25 rows) and Battle/Darkness (30 rows) tabs are still tall because the game gives no other way to place their flat lists.

## [4.100.0] — Hero and vassal weapons can be enchanted (table, anvil, Tensura skills)
- FIXED: the enchanting table, the anvil and Tensura's Researcher screen (the Researcher, Great Sage and the other enchanting skills) took the weapon away within a moment, the table refused it because it already carried engravings, and a weapon that was put away and summoned again forgot what it was enchanted with. All three are fixed.
- NEW: the four Legendary Weapons can be enchanted too (Sword and Spear like the vassals, Shield with the weapon enchantments, Bow with the bow enchantments).
- NEW: server settings `heroweapon.enchantMenus` and `heroweapon.enchantHoly` (both on; off restores the old behaviour). Docs: `docs/heroweapon/enchanting_menus.md`.
- KEPT: every form, skill and engraving; the engraving lock; the loan rules for all other menus and containers.
- Not seen at a real table or Tensura screen by a person; the server self-test drives a real enchanting menu.

## [4.99.2] — One big CurseForge changelog, 3.85.0 to 4.99.2
Docs only, no game change.
- NEW: `docs/curseforge_changelog_3.85.0_to_4.99.2.md`, a player-facing changelog of everything since 3.85.0 with a short version for the CurseForge box. Unfinished content is left out on purpose, as are spoiler-type details.
- REPLACED: the 4.96.0 to 4.99.1 changelog draft of 4.99.1; the new file covers its non-boss parts. The 4.0.0 to 4.95.1 file is kept as it was.
- KEPT: all game code, content and settings.

## [4.99.1] — CurseForge changelog for 4.96.0 to 4.99.1
Docs only, no game change.
- NEW: `docs/curseforge_changelog_4.96.0_to_4.99.1.md`, a player-facing changelog of everything since 4.95.1 with a short version for the CurseForge box. Spoiler-type details are left out on purpose.
- KEPT: all game code, content and settings.

## [4.99.0] — Spirit Dive no longer needs a Tensura Lord level
- CHANGED: the Spirit Dive page of the Wind, Fire, Water and Earth grimoires opened only for a Lord of that spirit in Tensura's own spirit data, so most mages never saw it. By default it now opens for any wielder of the book (`spiritDive.requireLordLevel`, default false). Still required: the spirit answers you, it is not bonded to another mage, the first dive costs a Spirit Charm, and the magicule upkeep. `true` restores the old gate exactly.
- KEPT: every dive look, tier and form; Light, Dark and Space still have no dive.
- Cost: none (one boolean read where the gate was already checked).
- Tests: `SpiritDiveGateTest`.

## [4.98.0] — Goku punches, nobody throws you out mid-fight, bosses take nothing from you
- FIXED: the realm no longer carries people home during or after a fight that was not won. The 30-minute fight timeout now only applies with `bossRealm.timeoutEvicts` (default off; a long fight with Goku's form bars must not end it), and a fight that was merely abandoned (the boss vanished) no longer starts the automatic trip home (`bossRealm.returnOnlyAfterWin`, default on). Winning, the lodestone and the Chronicle Sigil still take you home. Setting both back restores the old behaviour.
- NEW: Goku fights with his fists (`goku_boss.punches`, default on). Between his moves he runs at the target and punches every `punchGapTicks` (14); every physical blow of his (the plain hit, the Meteor Combination, the punches) hits `punchMultiplier` (4.0) times harder, up to `punchHitShare` (75 percent) of a player's health per blow. Beams and the Spirit Bomb keep their own caps. Off = the old blows.
- NEW: `bossRules.noPoolTheft` (default on): no boss absorbs, drains or steals a player's magicule, aura or skills. Goku Omega's Energy Drain and Skill Seal stop, the shared energy-drain helper gives a boss nothing, and a boss cannot use a skill whose id says drain, steal, siphon, absorb, leech or plunder. Off = the old behaviour.
- KEPT: the form bars, the pool top-up, the verse tabs, the lodestone and the Sigil as ways home.
- Cost: one punch per 14 ticks and one path request per 10 ticks per Goku; no entities, no packets beyond the swing and a spark.
- Tests: `GokuPunchTest`.

## [4.97.0] — Goku has a health bar for every form
Like Lucifero's phases: each Goku form now has its own bar. The bar runs down to 0, he cannot be hurt for the length of the power-up, and the next, stronger form comes back with a FULL bar (a burst and a sound mark it). Only the end of his last form is his farewell/death, as before.
- NEW: `goku_boss.formBars` (default on): the bar of a form empties -> `GokuBoss.breakBar()` keeps him at 1 health, starts the next form's windup, blocks damage during it, and refills the bar when the form takes hold. Saved in the entity (`GokuBarBreak`), so a reload in the middle of a change cannot leave him at 1 health.
- NEW: `goku_boss.formBarShare` (default 0.4, 0.05 to 1.0): the size of ONE bar as a share of the old single bar, so ten bars do not make the fight ten times longer. Each form is still stronger (the old per-form scaling is untouched).
- CHANGED (with formBars on): the form no longer follows the health; it advances when the bar of the form is empty, or by the enrage clock as before.
- KEPT: set `formBars` to false for the old single bar and health-driven forms; the farewell, the enrage clock, the energy/damage rules of 4.96.0.
- Cost: no new tick work; one extra boolean per Goku, one burst packet set per form change (at most the ladder length per fight).
- Tests: `GokuFormBarTest` (pure + wiring), self-test `goku.boss.formbar` (empty bar, 1 health, untouchable, next form full).

## [4.96.0] — The bosses stop killing themselves, and a creative tab for every verse
The log of the owner's next run named it: Goku took `tensura.energy_drain` (900.0) with no attacker, exactly when the fight began. That is Tensura's own "energy lost" rule: a creature with 0 magicule that sits in sleep mode is hurt for its full max health with no attacker. Goku and Kakashi spend Ki (magicule), run dry, and Tensura starves them. Lucifero is fine because `LuciusProfile` keeps his pools full. The 4.90.0 anonymous-damage rule never saw it because that damage type is flagged "bypasses invulnerability".
- FIXED: every boss of the mod now has its magicule and aura topped up about once a second (`boss/rules/BossPools`, the same idea as Lucifero's pool fill), and Tensura's attackerless `tensura:energy_drain` damage is cancelled on a boss. A real Energy Drain skill (it has an attacker) still hurts. Setting `bossRules.keepPoolsFull` (default on; off = the old behaviour).
- NEW: the verse tabs. One creative tab per verse (28 more: Dragon Ball, Shield Hero, DanMachi, Seven Deadly Sins, Naruto, Bleach, One Piece, Hunter x Hunter, JoJo, Solo Leveling, D&D, Re:Zero, Fate, Overlord, KonoSuba, Mushoku Tensei, Eminence in Shadow, Tower of God, Fullmetal Alchemist, SAO and Log Horizon, Jujutsu Kaisen, Frieren, Delicious in Dungeon, Made in Abyss, Tomb Raider King, Yu-Gi-Oh, Exiled Heavy Knight, Reincarnated as a Sword). A verse with nothing yet still shows its tab with one note item, so the gaps are visible. Client option `visual.verseTabs` (default on).
- NEW: `/multiverse verses` (operators) counts the items of every franchise and verse tab and says EMPTY / thin / ok / heavy, plus how many items are in no tab. The CI self-test `item.franchise_tabs` prints the same table to the log.
- IMPROVED: all franchise tabs now share one fill of the creative menu (one pass instead of one per tab).
- KEPT: the seven older tabs and their items (Shield Hero items are in Hero Weapons and in Shield Hero; the Saiyan alloy set is in Other Anime Worlds and Dragon Ball), all boss rules, the damage-probe log.

## [4.95.2] — CurseForge changelog for 4.0.0 to 4.95.1
Docs only, no game change.
- NEW: `docs/curseforge_changelog_4.0.0_to_4.95.1.md`, a player-facing changelog of everything since 3.105.0 with a short version for the CurseForge box. Spoiler-type details (exact wish words, one-of-one item names and sources, unlock steps, debug tools) are left out on purpose.
- NEW (compat note): Tensura No Index 0.133.0 was seen loading with the built-in compat pack without errors; the pack's ids were only checked against 0.71.0, and the deeper skill/damage bridge still needs the 0.133.0 jar.
- KEPT: all game code, content and settings.

## [4.95.1] — A damage log for the bosses that lose health by themselves
Owner report: Goku and Kakashi lose health on their own when you enter their arena (the Black Clover end-game boss and the Word Soul boss do not). The 4.94.0 log shows Goku "adapting to other damage" and saying "that one hurt" about 2-3 seconds after the fight starts, but it contains no "anonymous damage" line, so the hits carry an attacker the rule cannot tell from a real blow. Nothing in the log names it.
- NEW: setting `bossRules.logDamageBosses` (default Goku and Kakashi; empty = off). The first time a listed boss takes a new kind of hit, one line `damage-probe:` names the damage type, the attacker, the striking entity, the amount, the effects count and the place. At most 24 lines per run, the same kind is never written twice. It only reads; no hit is changed.
- KEPT: every damage rule (environment, effect, anonymous), the boss fights and all settings.
- NOT FIXED YET: the cause is still unknown, so no gameplay guess was added. Send the next `latest.log` and the `damage-probe:` lines will name the source.
- COST: one string compare per hit on a boss; nothing for other entities; at most 24 log lines per run.

## [4.95.0] — The words of the Dragon Balls are taught ball by ball
Owner request: players should be taught the words as they get each Dragon Ball and be given a prompt to copy and paste into chat; and "give me the summoning phrases".
- NEW: the first time a player holds a ball, the dragon whispers the next piece of that set's call in chat, then a line with everything known so far and two buttons: Copy (clipboard) and Put in chat (fills the chat box). The last ball completes the phrase. `/dragonwords [earth|super]` shows it again for any player. Setting `dragonBalls.teachWords` (default true; false = nothing is taught or sent).
- NEW: two canon calls are accepted for the Earth set on new servers: the Namekian chant `Takkaraputo Popporunga Pupiritto Paro` and the DBZ dub line `Eternal Dragon, by your name I summon you forth, Shenron`. Existing config files keep their lists (delete the two phrase lines to get the new defaults).
- KEPT: summoning, every old phrase, wishes, the radar, the lock; nothing is required of the player (the words only help).
- COST: a bit test per ball per five seconds; one saved row per player (at most 4096); two chat lines per new ball; no packets, entities or scans. Details and the phrase table with sources in `docs/dragon_ball_words.md`.
- CAVEATS: not seen in a game. The Dragon Ball wiki could not be reached from the build session; the phrases were checked by web search only (Namekian and the Earth dub lines confirmed, the exact Super Shenron line and the Japanese lines not). The lesson teaches the first phrase of each list: the owner's Earth words, and the long Super line.

## [4.94.0] — Worthwhile boss drops, weapons no longer block hold-and-use items, Real Doubles UI
Three owner requests in one release.

### Every boss drops something worth having
Owner: "all the bosses in my mod should actually have worthwhile boss drops, like custom drops, one-of-one drops".
- Audit (`docs/boss_drops_audit.md`): of 54 bosses, 28 dropped nothing worthwhile, 24 were thin, 2 were fine.
- NEW: all 54 bosses (and a fallback table) pay a Signature item named after the boss, with its own icon, a rarity by tier and a right-click boon of 4 to 15 minutes. Every fighter also rolls personal extras (Magic Stones, diamonds, experience bottles, golden apples, netherite scrap, one themed material, sometimes a Tensura gold coin).
- NEW: 19 one-of-ones (Meliodas: Hellblaze; Escanor: Noon Cleaver; Ban: Mammon's Vault Ring; Diane: Hammer of Thunderbolts; King: Fairy Glitter Gauntlets; Gowther: Pandora's Actor Mask; Merlin: Astralis; Minotaur: Labrys; Lucifero: Godking Crown; Dante: Starsplitter Hammer; Vanica: Staff of Blood Magic; Zenon: Gate of Babylon Crest; Lucius: Time hammer; Devil Avatar: Incinerator Arm; Zagred: Serie's Ancient Grimoire; Goku: Ruyi Power Pole; Kakashi: Perfect Susanoo Plate; Sinbad: Leviathan's Crown Trident; God of Order: Administrator's Authority Key), issued through the existing relic ledger: the first kill gives it to the top-damage fighter, later kills an Echo of it. Fighters are everyone who dealt 2% of the boss's health, capped at 5; at most 12 pieces a kill. `/multiverse bossdrops list` (everyone), `where` and `give` (operators). Setting `bossDrops.worthwhile` (default true; false = the old drops).
- KEPT: every old drop (Charter grimoire, trophies, Lucifero's armour, Goku's loot, Floor Warden, dungeon relics and cores); the new rows are paid on top.
- COST: nothing per tick; two cheap checks per hit on a non-player; one plan of at most 12 pieces per kill; no packets.
- CAVEATS: signature icons are Pillow sprites, not Blender / Blockbench models; item names invented from canon (no wiki fetched); boons and balance are first guesses; a relic already rolled from a chest pays an Echo instead (consider removing the 19 from chest pools); offline players are not paid.

### Weapons no longer block hold-and-right-click items
Owner: weapons like the vassal and hero ones "shouldn't be counteracting items that require you to hold and right click, like the Hourglass".
- FIXED (causes): the Hourglass of the Final Hour, Chronicle Sigil and Calling Gem use the bow animation, so a Holy-Weapon-bound player's weapon rule classed them as a bow, cancelled the channel and shocked the player. Also a main-hand weapon answered the use key before an off-hand utility got its turn.
- NEW: tag `anime_multiverse:hold_use_items` (hourglass, sigil, gem, radar, dragon balls, maps, grimoire items, codices, keys, cores...) is never treated as a weapon; with a weapon in the main hand and a ready utility in the off hand (not sneaking) the weapon's click passes to the off hand. Sneak + use stays the weapon's own gesture. Setting `heroweapon.utilityItemsAlwaysWork` (default true; false = old behaviour).
- KEPT: a Holy Sword wielder is still shocked by a real bow, shield or axe.
- CAVEATS: Better Combat answers an empty off hand behind a two-handed weapon; an off-hand hourglass there still fails (put it in the main hand). Not tried in a game.

### Real Doubles: a list and a way to choose
Owner: "fix the UI for when players have more than one double, being able to either switch or stack them".
- Read as Gauche's Mirror Real Double (1 to 3 per cast), which had no UI at all. Say if you meant Avatars; they have a per-Avatar menu and were not touched.
- NEW: a HUD stack under the System window: one card per double (name, distance, time left, health bar and time bar), the selected one on top with a gold edge, extra ones folded into "+N more" (moveable and scalable with GUI Move / GUI Size).
- NEW: keys (numpad 9 next, numpad 8 previous, numpad 0 pick the double you aim at; rebind them on a laptop). The selected double is the one a sneak-cast of Real Double trades places with; "none" gives the old nearest rule back. Settings: client `doublesUi.doublesStackedUi`, `maxRows` (4); server `doublesUi.enabled`, `selectedDoubleTrades`.
- COST: one counter per tick; every 10 ticks a check of at most 16 entities for owners only; a packet of about 30 bytes per double to the owner only, on change.
- CAVEATS: not seen in a game (the preview image is a mock-up); the default position is unverified.

## [4.93.0] — Dragon Balls: overpowered wishes, and speaking the wish into the voice chat
Owner requests: wishes that are really overpowered (change race / rate, pick any race or skill, the balls fly across the world the moment a wish is made, as in the anime; Super Dragon Balls can grant unique and ultimate skills from every Tensura mod); and voice chat support so players can say the ritual words and wishes into the microphone.
- NEW (one server setting `dragonBalls.overpowered`, default true; false = the old wishes, caps and scatter exactly as before): race wish (any race registered in the game right now, other mods included, Saiyan and Devil too), rank wish (Magic Knight rank: Earth up to Senior 1st class, Super up to Grand, never the Wizard King), skill wish (any typed Tensura skill from the live registry, so every Tensura addon is covered; Earth up to the tier set by `overpoweredEarthSkillTier`, default Extra; Super up to Unique AND Ultimate, up to 3 skills a wish), item wish (any item, one stack, never admin-only items), weapon wish (any relic up to God grade, once a week; Genesis only with `overpoweredGenesisRelics`), bigger power (+2 Earth, +4 Super, up to level 20), 100 / 1000 gold coins, revive with no time window. Earth 3 wishes, Super 5. Names are matched loosely (case, spaces, partial words); `/dragonwish race|skill|rank|item <name>` and tab completion.
- NEW: the anime scatter. At the first granted wish the set flashes where the summoner stands and flies apart across the world (stone lock for 60 minutes, setting `overpoweredLockMinutes`); once per ritual, the other wishes still work.
- NEW: voice. Simple Voice Chat plugin: the microphone of a player at a complete ball set (or a summoner) is decoded, cut into utterances and recognised offline (Vosk, optional, not bundled) on one bounded worker; the words go through the same handler as typed chat, with fuzzy matching, and the speaker sees `Heard: ...` on the action bar. Other voice mods (Plasmo and others) use the relay command `/multiverse dragonballs say <player> <words>` (permission 2). The recogniser knows the wish words, races and skills from the live game. Server setting file `nusmp/nusmp-dbvoice-server.toml` (`enabled`, `maxListeners` 4, `modelPath`, `libraryPath`, `matchTolerance`, `useGrammar`, `whisperCounts`).
- KEPT: the old wish tables and settings (used when `overpowered` is off), every forbidden-word refusal (a name containing "world", "control", "destroy"... cannot be wished by name), the typed-chat path, the radar and the ritual, the song voice plugin.
- COST: wishes: nothing per tick; per wish one pass over a cached list and at most 5 skill grants; the scatter is once per ritual with at most 128 particles to nearby players. Voice: at most 4 listened-to players (hard max 16), 50 decodes a second each, at most 256 KB of audio each, one worker thread for the whole server, no new packets, no audio stored or sent anywhere.
- CAVEATS: not tried in a game, with a real microphone, Simple Voice Chat or Vosk. Vosk's calls were written from its documented API and may need a fix on first contact; its jars (vosk, jna) go in `config/nusmp/vosk-lib/` with a model (not bundled). The Namekian chant and "Shenron" are not in Vosk's small English model; the English calls work best. Player names cannot be spoken ("revive Steve" must be typed). "Rate" was read as Magic Knight rank; the grimoire cover tier is not implemented. Decisions for you: Earth 3 / Super 5 wishes, 60-minute lock, Earth skill tier Extra.

## [4.92.0] — Goku Omega: the strongest boss, with a level, training, EP skills and Mastered Ultra Instinct
Owner request: Goku should always be the strongest boss, atrociously overpowered: EP skills against players, trains himself, levels up, many hacks, every anime form up to Mastered Ultra Instinct.
- NEW (one server switch, `goku_boss.omega.enabled`, default true; false = exactly the old Goku): everything below.
- NEW: the strongest-boss guarantee. At the start of a fight he reads every other boss's stats and keeps his health and damage factors at least 1.25 times the strongest thing any rival can become (any boss buff, arena or floor scaling). A newer, stronger boss raises his floor by itself; a test fails the build if a rival ever passes him.
- NEW: a last form, Mastered Ultra Instinct (silver hair, silver aura, a halo ring): 92% dodge (still capped by the dodge setting) and a counter after every dodge. The nine old forms and their order are kept.
- NEW: EP skills on players. Energy Drain takes 10% (+0.4% per level, at most 35%) of a player's magicules and aura, never hunger and never max EP. Skill Seal puts one active skill on Tensura's own skill cooldown (12 s + 0.5 s per level, at most 30 s).
- NEW: seven hacks, each with a cooldown and a per-fight cap: Ki Sense, Counter, Mirror (reflects the first projectile of each form), Great Sage adaptation (resists a damage kind he keeps being hit with), Time Skip, Second Wind (small capped heal at form changes; setting `secondWind`), Ki Barrier. All cleared on logout, death, dimension change, fight end and boss removal.
- NEW: one saved level for the whole world (starts at 5, default cap 50, setting up to 200): +4% health, +3% damage, +10% EP reading per level, hacks unlock with the level. Experience from fights he wins (killing players), fights he bows out of, and autonomous training (60 per in-game hour, 1,500 per day, one timer per hour, pure arithmetic: no entities, no chunks). The boss bar shows `Son Goku Lv.N - form`. Operator command `/multiverse goku level [set N]`.
- NEW: in Omega mode one of his hits may take up to 50% of a player's maximum health (setting `maxHitPercent`, at most 95%) instead of 30%; the fewest hits that kill a full-health player is 2.
- FIXED (owner report, with the game log): the meditation (attunement) screen showed only your ACTIVE devil. You can hold many lesser devils but only one is active (`/devil pact use`), so after signing with the Future Devil it was held but not shown. The screen now lists every devil you hold a contract with, and attuning a held devil makes it the active one (not while the active devil is let in or in the union; you are told). Only the server's ledger is read; no packets added. KEPT: `/devil pact use`, the one-minute swap wait for the command, the two-power limit and the Devil/Spirit rule.
- KEPT: the old forms, skins, five attacks, the farewell, the anonymous-damage rule, the arena leash, the global cap of 2, the old settings (used again when Omega is off). Goku adds no drops and no hunger effects.
- COST: 0 new entities, 0 world scans, 0 new packet types; one saved record; at most 32 per-player rows per boss; one action-bar line per EP skill used. Table in `docs/goku_omega.md`.
- CAVEATS: not seen in a game. Balance at 5 to 50 players, the silver skin's look and Tensura's skill cooldown unit are unchecked. The vanilla health attribute ceiling (1,024) may clamp very high factors. No wiki was fetched (well-known canon only). No Blender / Blockbench model: the new form is a skin, aura and particles. Decision for you: keep Second Wind (it breaks the "no heal in combat" boss rule on purpose)?

## [4.91.0] — Bosses fight back the minute a player is near
Owner report: "fix all my bosses' AI so they actually fight back the minute a player is there, and they don't just stand there and watch or look at the player."
- FIXED (cause): a boss only starts fighting when it has a target, and it got one only from vanilla's "nearest player" goal (needs line of sight, shrinks for sneaking or invisible players, rolls one in ten, drops the target after 60 unseen ticks) or after being hit. With no target it only turned its head to the nearest player. Casters that keep their distance also stood still when their move list gave nothing or the path was too long.
- NEW: every framework boss (and the legacy Zagred, the Floor Warden / Labyrinth Guardian and Charybdis) takes a player as its target as soon as one is within range (default 32 blocks): no hit and no line of sight needed within 12 blocks. Spectators, creative and invulnerable players and Peaceful difficulty are respected; nothing is engaged in the Sanctuary Hub.
- NEW: a boss whose move list gives nothing for 4 seconds walks up and melees; when the path fails it walks straight at its target. The head-turning goals stand down while it has a target.
- NEW (server settings, `bossRules`): `aggroOnSight` (default true; false = the old behaviour exactly) and `aggroRange` (32, 8 to 96).
- KEPT: every old goal, priority and move list; the God of Order stays a judge and does not hunt (say if it should); Lucius's levitating act, dungeon creatures and the Devil Trial duel are unchanged.
- COST: per boss one box query every 10 ticks, and only while it has no target; at most 10 players read, 10 line-of-sight rays and one path search per 40 ticks. No packets, no spawns.
- CAVEATS: found by reading the code, nothing was seen in a game; bosses now also notice sneaking and invisible players on purpose; huge hitboxes and void arenas rely on the straight-walk fallback. Details in `docs/boss_ai_engage.md`.

## [4.90.1] — Fix: hero and vassal weapons no longer hit for thousands
Owner report: the hero weapons still deal about 10,000 at their base; nerf them a lot.
- FIXED: a blow with a hero or vassal weapon was the weapon's base damage (about 60 to 175 by grade) times three raises stacked on top of each other: the hero buff (x4, x1.5 more for the four Legendary Weapons), the anime factor (x2, up to x4 with level) and the vassal / legendary factor (x25, x37.5 for Legendary). That came to thousands per blow at level 0 and over a hundred thousand at level 100.
- NEW (server setting): `raiseShare` in the hero weapon settings (default 0.02, range 0 to 1). Each of the two raise hooks keeps only that share of its raise (`1 + (factor - 1) x share`). A Legendary blow of about 142 base now ends near 180 at level 0 and about 350 at level 100 instead of about 4,800 and 128,000; a vassal weapon ends near 125 and 210. The Legendary Weapons still stay ahead of the Vassal Weapons. It is a new setting name, so it also applies to worlds that already have a settings file. 1.0 gives the old numbers back.
- KEPT: every other setting (`damageFactor`, `holyExtraFactor`, `animeDamageFactor`, `vassalFactor`, `legendaryMargin`, the level ramp), the boss damage cap, the PvP hit cap, the Djinn and Beast Will factors, the weapons' base damage and tooltips.
- COST: none (two multiplications per blow of a hero wielder; nothing per tick, no packets).
- CAVEATS: not tried in a game. If you want them stronger or weaker, change `raiseShare` (0.05 = about two and a half times the damage now).

## [4.90.0] — Goku bows out instead of dying; no more random damage on him
Owner reports: Goku is "taking random tick damage" in the dimensions; and "instead of actually killing him, he gets knocked, says adios, I'll see you next time when I'm stronger, disappears and drops a few items".
- NEW: Goku's farewell. Beaten, he is not killed: knocked up, cannot be hurt for 3.5 s, says his goodbye in chat, flashes away and drops his loot; the fight counts as won (credit, loot, story). Setting `goku_boss.farewell` (default true); false = he dies as before.
- NEW (server setting): `bossRules.anonymousDamageBosses` (default Goku): a listed boss takes no damage when nothing attacked it, whatever the damage type; the void, `/kill` and blows with an attacker stay real. The first such damage type is logged once, so the real source can be found.
- KEPT: his moves, forms, scaling, loot table, voice lines, the other bosses' rules (4.62.2 effect rule, 1.68.0 world rule).
- COST: one list check per damage event on a boss; nothing per tick.
- CAVEATS: the cause of the random damage was not found by reading the code, so this stops every kind for him instead; check the server log for the "anonymous damage of type" line to learn the source. The farewell line is text only (no voice clip). Not seen in a game.

## [4.89.3] — The Dragon Radar costs more to craft
Owner report: the Dragon Radar was too easy to craft.
- REPLACED: the recipe. Before: 4 glass panes, 4 redstone and a compass. Now: 4 gold ingots, an ender eye, 2 diamonds, a compass and a redstone block (same shape and result).
- KEPT: the radar's range, behaviour, model and id; radars already crafted keep working.
- COST: none (data file only).
- CAVEATS: not tried in a game; say if you want it dearer still (for example a nether star in the middle).

## [4.89.2] — Fix: the grimoire book is solid, not see-through
Owner report (with two screenshots): "fix the grimoire as it is see-through right now". Held and floating, only the corner caps and the glow ring showed; the world was visible through the pages and boards.
- FIXED: the book model is now drawn with a solid (cut-out, both sides) render type instead of the default translucent, back-face-culled item type, so the big faces (pages, boards) can no longer vanish or show the world through them. Applies to every grimoire look (revamp and classic) and to the two Codex books that share the model.
- KEPT: the book's shape, textures, tints, the glow halo and rune ring, the setting `visual.classicGrimoires`.
- COST: none; the same quads, one render type.
- CAVEATS: found by reading the code, not by seeing it in a game; if the book still looks thin in front of the green ring, the ring/halo transparency is the next thing to tune (tell me).

## [4.89.1] — Fix: no time limit on the Tower Wizard's questions
Owner report: the questions for the Grimoire Tower take way too long; fix the time limit, without adding a real one.
- FIXED: the wizard threw your sheet away after a fixed 5 minutes ("You took too long"), which is too short for 30 questions. There is now no time limit: think as long as you like.
- NEW (server setting): `answerLimitMinutes` (default 0 = no limit); a value above 0 brings a limit back (5 = the old one).
- KEPT: the 30 questions, the leaf rule, and the rule that you stay within 20 blocks of the wizard.
- NEW: an open sheet is forgotten when the player logs out (nothing else would clear it now). Cost: one small entry per player, no per-tick work, no packets.
- CAVEATS: not tried in a game. The question count is unchanged; say if you also want it cut.

## [4.89.0] — Grimoire slot rework: a slot in your own inventory, and no more lag
Owner report: "fix the grimoire slot to be something different and rework its UI because it's really laggy and buggy."
- NEW: the grimoire slot is drawn in your own inventory screen (a gold-framed box above the off-hand: click to take, place, swap; shift-click moves the book to or from your inventory). Tooltip and hover highlight included.
- NEW (server setting): `black_clover.grimoireSlotInventory` (default true); false = the old separate window, with the lag fixes below. Clients learn the mode at login; a click against the wrong mode is refused and answered with the right one.
- NEW: every click is checked on the server (mode, sender alive, own inventory menu, button, at most 8 clicks per second per player). The key, the status-screen button and `/multiverse slot` open the inventory in the new mode.
- FIXED (lag): the slot no longer compares and copies stacks every tick. It uses a change counter, a scan every 20 ticks staggered per player, and one deep compare per second as a net. The old window's Great-Sage text is rebuilt only when the content changes, not every frame.
- FIXED (bugs): `setChanged` now signals the hip book; `removeItem` no longer copies twice or leaves an empty stack; `setItem` no longer copies; `canTakeItemForPickAll` cannot pull from the slot; the open packet is rate limited; a new book is no longer stuck in the inventory when the slot held a book of a vanished magic (inventory mode).
- NEW: after you take the book out on purpose, the slot scan pauses 10 seconds so it does not pull the book straight back (inventory mode only).
- KEPT: the `grimoire_slot` attachment (same id, copy on death), the old menu, container and screen, the key, the button, the command, the hip-book sync and every public method.
- COST: per player per tick one attachment lookup and one integer compare; per second one scan of 37 slots; no per-tick allocation; click packets at most 8 per second per player; client draws one 20x20 box and one item per frame.
- CAVEATS: not seen in a game (box placement at other GUI scales, with the recipe book open, or next to other mods' buttons is unchecked); the creative inventory does not show the box. Details in `docs/grimoire_slot_rework.md`.

## [4.88.2] — Audit follow-up: narrower and logged catches
Follows the 4.80.1 audit ("the other broad catches and the empty catches were not touched").
- CHANGED: 60 catch sites in 37 files. 16 empty catches now catch only runtime and linkage errors (the event hooks also log once); 31 silent reads of Tensura data keep their exact fall-back value but no longer swallow out-of-memory or other fatal errors; 10 data-file loaders that fell back silently now log the first failure once (`core/CatchLog`, at most 64 keys).
- NEW: `BroadCatchScanTest` fails the build if a file gets more `catch (Throwable` than `docs/broad_catch_allow.txt` allows (each count can only go down), or anything catches OutOfMemoryError or StackOverflowError; report in `docs/audit_catches.md`.
- KEPT: every success path and every fall-back value; 196 broad catches that are self-tests, logged firewalls or reflection into optional mods stay (listed with a reason); 49 silent reads are marked for a next pass.
- RISK: an unusual Error from another mod's code in a narrowed spot (for example `ShishouBorrow`, `TensuraCaster`, `UltimateManager`) now reaches the server's own error handling instead of being swallowed.
- CAVEATS: not run in a game.

## [4.88.1] — Fix: a hero weapon no longer locks out the primordial relics
Owner report: "with a hero weapon u cant use the primordial relics either".
- FIXED: a Holy or Vassal Weapon rejected (shocked) every weapon of another class, and the Genesis-grade relics (Primordial Hearth Blade, Starforged Aeon Bow, Void Origin Katana, Sword of the First Dawn, Starsplitter Hammer, Blackrazor and the other Genesis weapons) counted as ordinary swords, bows and hammers. Relics of the Genesis and EX-Singularity grades are now never rejected.
- NEW (server setting): `heroweapon.genesisRelicsAllowed` (default true); false = the old rejection of them.
- KEPT: every other rejection rule, the shock, `castingRelicsAllowed`, the tag `hero_allowed`, all grades below Genesis.
- COST: one grade comparison per attack or use check of a hero wielder; nothing per tick, no packets.
- CAVEATS: "primordial relics" was read as the Genesis grade (the primordial set is all of them); not tested in a game. Tell me if you meant a different set.

## [4.88.0] — Style wave 3: ten more weapons rebuilt in their own look
- REPLACED (same ids, same grip, engravings and Better Combat files): Legendary Spear (and its Curse form), Portal Spear, Dragon Minute Hand, Siderite Katana, White Tiger Katana, War Carriage, Queen's Chariot, Yata Mirror and Phoenix Sword. Each has three base materials plus one named accent, unequal spacing and one hero feature, and gold only where the lore says gold. The white tiger's paw guard stays within the katana outline rule of 4.61.0 (1/16 across).
- NEW (client option): `vassalForms.classicStyleWave3` (default off) brings back the previous look of these ten; the old meshes and skins are kept in `classic_style3/`.
- CHANGED: the hold audit now flags nothing (the Queen's Chariot grip is fixed).
- Modelling: scripted Blender builds and bakes (no Blender GUI, no Blockbench); the previews in `docs/previews/style_wave3/` are software-rasteriser stills, not game screenshots. Details in `docs/heroweapon/style/wave3.md`.
- COST: unchanged; every weapon stays within the mesh budget (at most 2909 quad lines, 340 KB skin plus glow).
- CAVEATS: not seen in a game; the sameness scores of the siderite, white tiger and queen's chariot are still above the target.

## [4.87.0] — Rebirth: reset your grimoire, or take a second book
- NEW: the Sigil of Rebirth. Use it (sneak and click a second time to confirm) to erase your grimoire skills, your own grimoire items and your Signature and go back to the Tower Wizard to be asked again, so you can get a new magic type. Cooldown 7 days by default.
- NEW: the Sigil of the Second Book. After a rite and the Wizard you keep your first grimoire and get a second one of another magic type, like Yuno's two books. It needs at least four leaves and a resolve score of 3 (settings `secondBookMinLeaves`, `secondBookMinResolve`).
- NEW: own server file `nusmp/nusmp-rebirth-server.toml` with `rebirth` (master), `cooldownDays`, `confirmSeconds`, `xpLevelCost`, `twoBooksOnFusion` (default off); self-test `rebirth`; docs/rebirth.md; two crafting recipes; both sigils in the grimoire creative tab.
- KEPT: every grimoire rule; the admin `grimoire reset` has the same effect as before; ender chests are not touched; devil-bound five-leaf books stay single books.

## [4.86.0] — Canon leaves: what each grimoire cover means
- NEW: every cover has a short meaning line (tooltip, Tower Wizard result, `/anime_multiverse grimoire cover <player>`): three leaves are Faith, Hope and Love; the fourth leaf is Luck; the fifth leaf is the Devil's. Black Magic and God-Tier say they are mod-only.
- NEW: the four-leaf and the Five-Sided Diamond are luck covers: a spell hit sometimes lands lucky (default 6% chance, x1.5).
- CHANGED (by default): the five-leaf is devil-bound. The altar, the ceremony and the Tower Wizard no longer hand it out (a five from the Wizard becomes a four-leaf); it comes from despair or a devil contract. While wielded it costs a share of your mana (about x1.11 per spell) and, when you are nearly out of mana, a little health (never lethal, at most once a second).
- NEW: mana and level matter. A cover far above your level costs up to x1.5 more mana per spell, and a veteran with a lower cover gets up to +12% spell damage.
- NEW: server settings `canonLeaves` (master; off restores 4.85 exactly), `luckChance`, `luckMult`, `devilMaxManaShare`, `overreachMaxCost`, `masteryMaxBonus`; self-test `canon`; docs `docs/grimoire_canon_leaves.md` (canon facts from memory, the wiki could not be reached).
- KEPT: every cover, the leaf power and leaf cost of 4.84, `give`, `roll`, `setcover`, the old rolls with the setting off.

## [4.85.0] — The long Tower Wizard questionnaire: 30 questions in five parts, answers that matter
- NEW: the Tower Wizard asks 30 questions in five parts (Nature 12, Hearth 4, Blood 4, Origin 4, Resolve 6) from a pool of 99 (66 new questions appended); the screen shows "Part 2 of 5: Hearth (3/4)".
- NEW: the answers matter. The leaf count now comes from six resolve questions plus a 0 or 1 luck roll (random answers: about 78% three leaves, 19% four, 3% five; the best answers: four or five). Ties in nature, kingdom, blood and class are broken by the later answers. The result shows a summary ("Nature: Wind (clear), with a pull towards Fire") without numbers of unchosen options.
- NEW: the resolve score is stored per player. Setting `wizard.longQuestionnaire` (server, default on); off restores the old 12-question sheet and the old leaf rule exactly.
- NEW: self-test `wizard.longq`, tests `LeafRollTest`, `QuestionnaireLongTest`, doc `docs/wizard_long_questionnaire.md`.
- KEPT: every old question and rule, the old pools, the heritage (social class) effects.

## [4.84.2] — Fix: the relic scan test knows the Infinity Stones carrier kit
- FIXED: `RelicWearDataTest` failed the build since 4.82.0 because the Nano Gauntlet is defined in `stones/CarrierKit` (outside the relic wave sources); the test now lists that file as a known place (the gauntlet is tagged in `curios/tags/item/hands.json` and checked by the carrier self-tests).
- KEPT: every item, rule and number; tests only.

## [4.84.1] — Fix: the power-per-mana figures of 4.84.0
- FIXED: the figures in the 4.84.0 notes and in docs/grimoire_leaf_power.md said power per mana would be about x1.7, x2.9, x3.7 and x4.2; with the covers' own cost numbers it is x1.7, x2.8, x3.6 and x4.7 (as the chart shows). Text only, no game change.
- KEPT: every rule and number.

## [4.84.0] — Leaf power with a price: stronger covers ask more mana
Owner request: "make the power scaling make sense".
- NEW: a higher cover also costs more mana per spell: four-leaf x1.6, five-leaf x2.5, Black Magic x3.2, God-Tier x3.8 (three-leaf and the other tier-3 covers x1). It stays below the power step, so power per mana still rises with the cover (about x1.7, x2.8, x3.6, x4.7): stronger and hungrier, never free.
- NEW (server settings): `leafCostFour` 1.6, `leafCostFive` 2.5, `leafCostBlack` 3.2, `leafCostGod` 3.8; they follow `leafPower` (false = the old covers, no extra cost). The item tooltip shows the cost.
- KEPT: the 4.83 power ladder, every cover's own numbers, the late-game scaling, the pvp hit cap, Time Magic.
- COST: one multiplication per spell cost; no packets, nothing per tick.
- CAVEATS: not tuned in a game. The chart docs/previews/grimoire_leaf_power_chart.png shows power, cost and power per mana.

## [4.83.0] — Grimoire leaf power: a four-leaf is far stronger than a three-leaf
Owner request: "the power difference from a 3 leaf to a 4 leaf and so on should have a massive difference just like the anime" (the longer Wizard questionnaire follows in the next release).
- NEW: the cover of a grimoire multiplies every spell: three-leaf (and every tier-3 cover) x1, four-leaf / Double Spade / Two-Heart / Five-Sided Diamond x2.5, five-leaf / Triple Spade x6, Black Magic x10, God-Tier x14. With the cover's own number that is about x1.0, x2.6, x6.6, x11.5 and x16.1. A mid page hit at 10,000 EP goes from about 74 / 77 / 81 / 85 / 85 to 74 / 193 / 485 / 845 / 1,183. Chart: docs/previews/grimoire_leaf_power_chart.png.
- NEW (server settings): `leafPower` (true; false = the old covers, only 1.00 to 1.15), `leafPowerFour` 2.5, `leafPowerFive` 6.0, `leafPowerBlack` 10.0, `leafPowerGod` 14.0.
- REPLACED (by default): the step between covers, which was 5% per leaf. The item tooltip shows the new total.
- KEPT: every cover, the cover's own damage and cost numbers, spell costs, the late-game scaling, the player-versus-player hit cap (a player still takes at most the pvp cap of their health per hit), the mob and boss rules, Time Magic. The legacy `GrimoireMagicSkill` hits are not changed.
- COST: one multiplication per hit; no packets, nothing per tick.
- CAVEATS: not tuned in a game; the numbers are a first proposal. The Tensura-style bolts had a 28 hit cap that is now lifted by the same factor so the difference shows.

## [4.82.1] — Fix: the new smoke entry sits before the pinned tail
- FIXED: 4.81.0 appended its self-test prefix `visual.grimoire_revamp` after `tier` in the smoke list, which 15 older tests forbid (they pin `scaling ... tier` as the end of the list). The prefix now sits just before `scaling`. This is the release that carries the Grimoire revamp (4.81.0) and Infinity Stones Phase B (4.82.0); 4.81.0 to 4.82.0 never got a release of their own because their builds were red.
- KEPT: every rule, number and asset.

## [4.82.0] — Infinity Stones Phase B: socketed gauntlets, a new Snap, Loki's Scepter
Owner request: the open Phase B work of the Infinity Stones (see docs/infinity_stones_phase_b.md).
- NEW: the Infinity Gauntlet and a new Nano Gauntlet hold up to 6 socketed stones. A stone leaves the pack only after the gauntlet read it back, and the Order ledger still sees it. Socket and Unsocket acts, one act per stone, a synergy circuit (+25% effect, -15% cooldown), a non-lethal socket surge (double on the Nano Gauntlet) and the Mend and Rift combos.
- REPLACED (the Snap): hold 5 s, 8% EP, four modes: Restore, Purge, Grant, Erase. It never touches players, hits at most 40 targets within 48 blocks, a boss loses a tenth, named and owned mobs are spared, it has a toll, a 7-game-day cooldown and a "burned arm" for 1 h on the Nano Gauntlet. Erase (the lethal mode) is OFF by default.
- NEW: Loki's Scepter (GOD staff) holding the Mind Stone, with Blast and Barrier, Tensura engravings, a Better Combat file and a 832-quad 3D model.
- NEW: Mind Stone leftovers: Telekinesis (lift, auto-throw after 3 s) and Mind Link (up to 4 allies, no chaining), plus a mastery bonus. There is no mind control anywhere.
- NEW: the Vormir Altar block (with loot, textures and clickable offer lines into the existing trial); `altarRequired` is off by default.
- NEW (server settings, `nusmp/nusmp-stones-server.toml`, section `infinityStonesB`): carriers, socketSurge, synergyCircuit, combos, snap, snapErase (false), snapToll, snapCooldownDays (7), scepter, telekinesis, maxLifts (24), mindLink, maxLinks (24), masteryBonus, altar, altarRequired (false). All others on; turning a setting off restores the old behaviour of that part.
- KEPT: the stones, the Order ledger, the existing trial, every older act. Not built: Iron Man Mark LXXXV / Ultron, Vision / Death / Ego, astral scouting, world sources of stones, altar world generation, a global real-day Snap limit, interrupting the Snap hold.
- COST: server only for the acts. A Snap affects at most 40 targets once per 7 game days per player; Telekinesis at most 24 lifts and Mind Link at most 24 links server-wide; no per-tick world scan; per-player tables are dropped on logout. Packets: only the existing act and effect packets, to nearby players.
- CAVEATS: nothing ran in a game, the CI smoke test (`stones.carrier.*`) is the first real run. The Scepter model is a script-built mesh (Blender was not available), not made in Blender. The Nano Gauntlet is a sprite plus the existing hand look. Telekinesis auto-throws and the mastery bonus is time based.

## [4.81.1] — Fix: a test pinned the end of the smoke list
- FIXED: a Stones test required the smoke list to end exactly with `tier`, so the new `visual.grimoire_revamp` entry of 4.81.0 failed the build and no 4.81.0 release was made. The test now only requires that the old tail is still there. No game change; 4.81.1 carries the grimoire revamp of 4.81.0 (see below).
- KEPT: every rule, number and asset.

## [4.81.0] — Grimoire revamp: a thicker book and a living cast effect
Owner request: new grimoires so the owner can review and give tips.
- NEW: the held and floating grimoire is a thicker 3D book made in Blender (layered cover, metal corner caps, rounded spine with five bands, ribbon, page block, a raised emblem plate per magic). Asta's tattered five-leaf has a worn variant on the same layout.
- NEW: effects while a grimoire floats open: a glow halo, two counter-turning rune rings in the magic's colour, a page mote every 8 ticks, 14 motes when it opens and a flare on every cast (4 / 8 / 12 motes for chant / release / signature).
- NEW (client option): `visual.classicGrimoires` in `nusmp/nusmp-grimoire-client.toml` (default false). true restores the old book and the old look.
- REPLACED (by default): the look of the held and floating grimoire. Item ids, hold and hover anchors and inventory icons are the same.
- KEPT: the old book plan and its textures (used for the classic option and for far owners), every per-magic bespoke effect, Time Magic, all item ids and data components. Codices and charter books are not changed.
- COST: client only, zero packets, zero server work. Closed book at most 420 quads (about 310 real, the old one was 94); open book at most 760 drawn quads; 6 effect quads per frame per floating book; at most 12 particles per cast, 14 on summon. Full detail within 24 blocks (your own book always), the old model from 24 to 64 blocks, nothing beyond 64.
- CAVEATS: not seen in a game; previews come from a software rasteriser without bloom or particles. The open book shows small dark notches at the hinge in the preview. The far-distance old copy relies on a flag on the stack. The model was made in Blender; the previews were not.

## [4.80.1] — Audit follow-ups: no leftover state, narrower catches
Owner request: "finish up everything else" (the open audit follow-ups).
- FIXED: the four-second position history of Forbidden Magic is no longer kept for players who left the server (it was cleaned only on a restart). It is pruned once a second together with the sampling, at most one entry per online player.
- FIXED: the self-test stand-in players (`StandIn`) are forgotten when the server stops; on a single-player world they held on to the old level.
- CHANGED: the 29 places that read a player's maximum EP from Tensura caught every `Throwable` (also out-of-memory and stack errors). They now catch only runtime errors and linkage errors, which is what a missing Tensura value can really throw; the fall-back value is the same as before.
- KEPT: every rule and number; nothing else changes.
- COST: no extra cost; one removal check per online player per second.
- CAVEATS: not run in a game. The other broad catches of the mod and the empty catches were not touched (they are not tied to Tensura's EP call and each needs its own look).

## [4.80.0] — A table of contents for the Wiki (jump to any page)
Owner request: "Players should be able to skip around the pages and not have to go page by page. So make a table of contents or something for it".
- NEW: the Wiki page (and every other Codex page made from data files with 8 or more entries, such as Rules) starts with a **Contents** list: every entry title in two columns, numbered. Click a title and the page scrolls straight to that entry. Every entry has a small **^ Contents** link at its top right that jumps back to the list. Works in the Multiverse Hub and in the old Codex book; the Home key also still returns to the top.
- NEW (client option): `visual.codexContents` (default true). false = the pages are drawn as before 4.80.0.
- KEPT: the Codex pages, tabs, the scroll wheel and arrow keys, the hub rail, the discovery rule (an entry you have not found stays `???` in the list too).
- COST: client only, no packets; the list is one extra line per entry (at most a few dozen) drawn only while the page is open; no per-frame allocation beyond the existing page drawing.
- CAVEATS: not seen in a game; the click geometry is covered by a test (`CodexLayoutTest`), the drawing is not.

## [4.79.0] — The Wiki book brought up to date (power, rarity, everything since 4.60)
Owner request: "update the wiki power to match everything so far and how strong, the rarity, etc" (the Wiki book).
- NEW: eleven Wiki pages: Power scale, Rarity and grades, Hero weapons (Legendary, Seven Star, Vassal), Hero bows / arrow rain / meteors, Saiyans (Battle Power and the 17 forms), Devils (contracts, mastery, rank), Djinns and Beast Wills strength, Berserk weapons and the Black Sword Greed, Bosses (tiers, damage cap, Black Clover), Grimoires / spells / Ultimate classes, and What is new (4.60 to 4.78).
- CHANGED (text only, order unchanged): fourteen older pages got a short up-to-date paragraph (start, menu, grimoire, Djinn, devil, Beast Will, cores, Ultimates, Shishou, relics, weapons, bosses, commands, settings). Three stale sentences were fixed: Shishou has 38 skills (was 31), the Devil Union needs mastery, and the Ultimates page no longer says "newest pair".
- KEPT: every older page and sentence otherwise; the book item, recipe and Codex page code are unchanged.
- COST: data only, no code, no packets; the wiki is read once when the book is opened.
- CAVEATS: the numbers come from the code and docs (config defaults, `SinRules`, `SaiyanForms`, ...), not from a game. Left out because they could not be confirmed: Genesis weapon base damage, per-form hero weapon unlock levels, the lowest boss tiers, the Metal Vessel drop (off by default), Saiyan Zenkai thresholds. Berserk technique numbers are the `SinRules` base values and may differ after the 4.53 remake.

## [4.78.0] — New players start with the Wiki book
Owner request: "Make my wiki a book the player spawn in with".
- NEW: a player who logs in and has not been stamped yet gets one Multiverse Wiki book (`anime_multiverse:multiverse_wiki`, right-click opens the Codex on its Wiki tab) once. It goes into the inventory, or is dropped at the feet if the inventory is full. The stamp is kept in the player's data, so it is never given twice, also not after death. Players who already played get it once too, the next time they log in.
- NEW (server setting): `starter.starterWiki` in the main server config (default true). false = nobody is given the book (it can still be crafted).
- KEPT: the Wiki book item, its crafting recipe and its Codex page are unchanged.
- COST: server only, one data-flag check per login, no ticking, no packets.
- CAVEATS: not run in a game; the pure rule is covered by `StarterWikiTest`.

## [4.77.0] — `/multiverse sin purge`
Owner request (offered earlier): one command that takes the Berserk weapon skill and the weapon itself.
- NEW: `/multiverse sin purge <sloth|envy|vanity|chakrams|holy|all> [player]` does what `remove` does (skill forgotten, side bar gone, kept from coming back) and also deletes every stack of that weapon from the player's inventory, armour and off hand. An operator may name a player. `restore` still lets the skill come back, but a deleted weapon has to be made again.
- KEPT: `remove` and `restore` work as before and delete nothing.
- COST: server only, one pass over at most one inventory per kind when the command is typed, nothing per tick, no packets.
- CAVEATS: not run in a game; the Black Sword of Greed is not one of the five kinds and is not touched.

## [4.76.0] — The 26 canon devils polished, and the 4.73.0 build fix
Owner request: "just fix them a bit" (the devil models).
- REPLACED (same names): the 26 canon devil models, animations and sheets are polished: leaf-shaped ears pointing up and out, reshaped horns that are no longer cut off, wider overlapping wing panels, bigger layered eyes, edge shading, cloth folds, scales and panel lines baked into the textures, new insect wings and four new extras (back spikes, mandibles, cloak, tongue). Liebe is white with dark markings, Lucifero has three horns, Megicula is tall, Astaroth and Sebastian wear gloves and have red eyes (as the owner's brief said). Made by script (`tools/blockbench/gen_devil_canon.py`), not opened in Blockbench.
- NEW (client): option `bossLooks.devilCanonClassic` (default false) draws the 4.71.0 versions, kept in the `classic_devil_canon` folders.
- FIX: the meteor particles now go through the mod's particle facade (the particle source-scan tests of the 4.73.0 build failed on vanilla particle calls).
- KEPT: file names, the five clip names, the glow-mask contract, all server rules and the generic brute. COST: client only, at most 882 quads per devil (Ghost 1086), no packets, no per-frame allocation.
- CAVEATS: software previews (`docs/previews/devil_canon_looks/`), not seen in a game or in GeckoLib.
- Includes 4.73.0 (real arrows with magic, real falling meteors, longer technique durations), 4.74.0 (true katanas) and 4.75.0 (shield arm straps) as published below, whose builds did not finish.

## [4.75.0] — Straps on the arm for every shield
Owner request: add straps that wrap around the player's arm.
- NEW (client): every shield mesh is drawn with two leather rings round the forearm, a grip bar over the hand and two strap tabs to the plate, with metal buckles in each shield's accent colour (`visual/shields/ShieldStraps`, `shield_straps.json`, `shield_straps.png`). Client option `visual.shieldStraps` (true; false draws exactly what 4.71.2 drew). First person shows only the grip bar and two mounts. Self-test `visual.shields.straps`.
- KEPT: every shield mesh, skin, fit, the 0.14 arm gap, blocking and all display values. REPLACED: nothing.
- COST: client drawing only, 114 quads per shield (budget 150), cached lists, nothing beyond 24 blocks, no packet, no server work.
- CAVEATS: the arm placement is read from the game's hand layer and checked against a Python model, not seen in a game; slim (Alex) arms leave the rings looser; the model was made by a script fallback (`tools/blockbench/gen_shield_straps.py`) and the `.bbmodel` has not been opened in Blockbench.

## [4.74.0] — The six hero katanas are rebuilt as true katanas
Owner request (earlier): the katanas should read as real katanas.
- REPLACED (same ids): the Vassal White Tiger, Soul Eater, Siderite and Sakura Stone katanas, the Wind King katana and Hellblaze the Demon Sin (katana, lod and a new saya): single-edged curved blade, hamon, shinogi, kissaki, a thin tsuba with cut-outs, habaki, wrapped grip, kashira and menuki; the lore sits on that silhouette (tiger stripes, rib arcs and skull menuki, star tsuba, petals, feathers, sin eyes). Blade width is about 1/30 of the length. Built with scripted Blender (`tools/blender/hero_katanas.py`, `hero_hellblaze.py`), not hand-modelled.
- KEPT: ids, hand placement, glow headers, Better Combat files, engravings, and the `classicVassalForms` setting (the old look); the 4.61.0 files are archived in `classic_thin` folders (not selectable).
- COST: client drawing only, 3.3k to 3.7k quad lines per katana (was 4.0k to 4.6k); Hellblaze 1.3k.
- CAVEATS: software-rendered previews (`docs/previews/hero_katanas_v2/`), not seen in a game; Soul Eater is about 8 % shorter in hand.

## [4.73.0] — Real arrows with magic, real falling meteors, longer technique durations
Owner requests: bows shoot real arrows with physical and magic damage and arrow rain summons actual arrows; meteors are real falling meteor models everywhere; short ability durations are longer.
- NEW (bow): `HeroArrow`, a real arrow entity (vanilla arrow physics, not saved, not pickable) for the hero bow: physical hit plus a magic hit sized per bow form (25 to 40 %), with a per-form effect (poison and mark, glow, root, extra pierce, three child arrows, fire burst, ice slow, star burst, curse). Arrow Rain, Frozen Rain, Starfall Volley, Autocracy Justice and Arrow Squall now spawn real arrows. Server settings `heroweapon.bow.realArrows` (true; false = the old hitscan release and instant waves), `maxArrowsPerPlayer` 24, `maxArrowsGlobal` 256, `magicShareScale` 1.0. Self-test `hero.bow.arrows`. Doc `docs/heroweapon/bow_arrows.md`.
- NEW (meteor): one shared falling meteor entity (`meteor/MeteorFall`, client model and trail) used by the Meteor Sword, Gambler Meteor of Bones, Meteor Swarm, Black Comet, the Visionary's Meteor, Merlin's Starfall and the Meteor Bow technique. Server settings `meteor.realMeteors` (true; false = old behaviour), `maxPerCaster` 4, `maxGlobal` 24; client `meteor.trailQuality`. Self-test `meteor.fall`. Doc `docs/meteor_fall.md`. The model is generated by `tools/blockbench/gen_meteor.py` (script fallback, not made in an app).
- NEW (durations): server setting `heroweapon.durationScale` (default 2.0, 0.25 to 6.0; 1.0 = the old numbers) lengthens the zones, marks, statuses and effects of the hero and vassal techniques; binds stay inside the balance law cap. Weapon Book tooltips show the scaled seconds. Self-test `hero.durations`. Doc `docs/heroweapon/durations.md`.
- REPLACED (behaviour, each behind its setting): the old instant sky-streak meteors, the instant arrow-rain waves and the hitscan bow release. The old code stays and runs when the setting is off.
- KEPT: every old effect, number at scale 1.0, model and setting.
- COST: arrows at most 24 per player and 256 global, 6 s flight, no scans per tick, vanilla entity packets only; meteors at most 24 in flight, 0 movement packets, one bounded query per landing (24 targets); durations add no packets and no per-tick work (tasks are held to 400 ticks).
- CAVEATS: nothing was seen in a game; the magic hit is on top of the old damage (`magicShareScale` 0 restores the old totals); rain arrows can miss moving foes; damage-over-time fields and other systems (grimoire books, Saiyan, relic djinn) were not lengthened.

## [4.72.0] — Bigger bows in the hand, and the 4.71.x build fixes
Owner request: the hero bow and all bows are bigger in the hand, in third and first person.
- NEW (client): every bow is drawn larger in hand (`visual/sizes/BowSize`): hero bows 1.50 blocks (third person) / 1.13 (first person), hero bow forms 1.40 / 1.06, relic bows 1.35 / 1.02; first person is capped at 1.2. Client options `visual.bigBows` (true; false restores the old size) and `visual.bowScale` (1.0, 0.5 to 2.0) in `nusmp/nusmp-flatprops-client.toml`. Self-test `visual.bow_size`.
- FIX: the first-person shield box is no taller than the normal one (`ShieldFrame.FP_MAX_H` 1.0, was 1.2), which the shield-size test of 4.71.0 required.
- FIX: the Vassal Whip got its swing rig back (the 4.70.0 restyle wrote the mesh without it; `tools/weaponmotion/build_swing.py`).
- KEPT: every old model, option and setting. REPLACED: nothing.
- COST: client drawing only, one scale factor per bow draw, no packets, no server work.
- CAVEATS: previews are software renders (`docs/previews/bows_bigger/`), not seen in a game.
- Includes everything of 4.65.0 to 4.71.2: no release was published for those versions because of outdated tests, now fixed.

## [4.71.2] — The hero Shield sits a little off the arm
Owner request: move the shield off the arm a bit.
- REPLACED (client; `-Danime_multiverse.shieldSize=old` restores it together with the 4.71.0 size change): every shield mesh is drawn 0.14 blocks further along its front axis (`ShieldFrame.ARM_GAP`), away from the forearm when raised and from the hip when lowered. Facing and scale are unchanged.
- KEPT: the vanilla display values, the fit box and depth limit of 4.71.0, every old model and setting.
- COST: none (one added constant in the existing pose translate).
- CAVEATS: software preview only (`docs/previews/shields/`), first-person tiles are drawn at the old size; not seen in a game.
- Includes everything of 4.65.0 to 4.71.1 (see below): no release was published for those versions because of three outdated relic tests, fixed in 4.71.1.

## [4.71.1] — Build fix for 4.65.0 to 4.71.0 (the Devil Contract is a plain item)
- Fix: three relic tests (`RelicHandCoverageTest`, `RelicThemesDataTest`, `Wave102DefsTest`) still expected `devil_contract` to be a relic def, which 4.65.0 turned into a plain craftable item; every build since 4.65.0 failed on them, so no release was published for 4.65.0 to 4.71.0. The tests now know that item. The Devil Contract itself is unchanged.
- This release carries everything of 4.65.0 to 4.71.0 (see the sections below): infernal contract item, Sinbad armour fit and voices, reset scrolls, curse bow stave, Hub v2, style wave 2, the hero Shield (vanilla guard, reflect, size), any-target techniques, wings on the back, devil mastery and canon devil looks.

## [4.71.0] — Hero Shield like a real shield, targets on anything, wings on the back, devil mastery, canon devil looks
Owner requests: the hero Shield should protect and reflect like a normal shield and sit right; hero and vassal abilities should work on any mob or player; wings on the back; devil awakening and mastery; each devil drawn as itself.
- NEW (server `heroweapon.shieldVanillaGuard`, default on): the hero Shield blocks every frontal blow in full and the guard no longer breaks from damage (axes still disable it); the Counter still charges from what it soaks. Off: the Resolve meter as before.
- NEW (server `heroweapon.shieldReflects`, default on): a raised hero Shield turns arrows and other dangerous shots from the front back at their shooter (`ShieldReflect`, one check per projectile impact on a player).
- REPLACED (client, `-Danime_multiverse.shieldSize=old` restores): shields are fitted into 1.1 x 1.0 blocks and at most 0.7 deep (was 1.3 x 1.2 and 0.85), so round and spiked shields no longer stand out past the arm.
- NEW (server `heroweapon.anyTarget`, default on): hero and vassal techniques hit any living target (animals, villagers, neutral mobs, harmable players); allies, own pets and summons, other people's tamed pets, armour stands and creative or spectator players are still spared. The Whip's Command may take any armed mob. Off: hostile monsters and hunters only, as before.
- NEW (client `visual.wingsOnBack`, default on): 48 wing models that swept forward are mirrored to the back at draw time (Black Clover and devil looks, armour wings, Spirit Dive wings, Valkyrie wings). Off: the old drawing.
- NEW: Devil Awakening skill and mastery per devil (timed awakening, five tiers, arts and passives from `devil_kits.json`; server `devil.legacyAssimilation=true` restores the instant 0 to 100 climb) and canon looks: 26 devils each with their own model, a full-size summoning figure that fixes the child body under floating wings (client `bossLooks.devilCanonLooks`, `bossLooks.devilRitualFigure`).
- KEPT: every old model, id, setting and the old behaviour behind each switch above; the Time Magic VFX untouched.
- COST: no new tick work; one extra check per projectile impact on a shield wielder; target scans keep their caps (12 / 24 targets); wings: one cached copy per model; devil canon figure at most 882 quads per model, 8 figures in range.
- CAVEATS: nothing seen in a game. The shield position follows vanilla's numbers in the preview but the owner's screenshot cause could not be reproduced, so a new screenshot is welcome. Models of the canon devils are script-made (no Blockbench or Blender window). The target change was compiled but not run in a world.

## [4.70.0] — Style wave 2: fourteen weapons lose the gold-and-navy look
Owner request (weapons that look alike get their own style): this wave restyles the Seven Star base weapons and a few forms.
- REPLACED (same ids, place lines and length classes; old looks kept): `vassal_hammer`, `vassal_axe`, `vassal_staff`, `vassal_claw`, `vassal_gauntlet`, `vassal_whip`, `vassal_projectile`, `vassal_staff__rune_staff`, `vassal_staff__archmage_staff`, `vassal_book` (base), `vassal_book__pipe_book`, `vassal_book__revised_edition`, `vassal_book__library_tome`, `legendary_shield__light_metal_shield`. Each has three base materials plus one named accent, one hero feature and uneven spacing instead of the shared gold, navy and glowing-gem recipe. Profile sameness before to after: hammer 46.5 to 24.2, axe 42.6 to 28.8, claw 35.2 to 17.0, rune staff 59.1 to 23.9, revised edition 70.1 to 40.0, vassal book 75.0 to 48.1; the gauntlet, books, library tome and light-metal shield stay above the 45 target because their hand and size class keep one outline.
- NEW (client option `vassalForms.classicStyleWave2`, default off): draws the previous look of those fourteen (`weapon_meshes/classic_style`, `textures/entity/weapon/classic_style`). `classicHeroWeaponModels` still wins first.
- KEPT: ids, lore, engravings, Better Combat files, all older looks and builders. Grips were re-pinned for ten meshes; `vassal_book__library_tome` hold fraction 0.14 to 0.04.
- COST: client drawing only; every mesh is under 5000 quad lines (largest 2646, the shield); total over the fourteen fell from about 41.8k to 17.3k quad lines. Classic copies add about 11 MB to the jar and load only when the option is on.
- CAVEATS: scripted Blender builds (no Blender window, no Blockbench); software-rasteriser previews only; nothing seen in a game; the new toggle in `WeaponRenderer` was not compiled before CI.

## [4.69.0] — Hub v2: the Codex lives inside the hub, custom icons, a smaller framed window, a posing player
Owner request: fully rework the Codex into the new hub (with the player doing animations), give status / weapons / skills and the rest custom icons, and make the menu smaller instead of filling the screen.
- REPLACED (behind `ui.hub`, which still switches the whole hub off): the hub's Codex node is a native hub page. Every Codex page (status, weapons, relics, bestiary, spirit lords, guides, spellbooks, blocks, entities, magic, effects, beast wills, rules, wiki, and any page registered later) is hosted behind a left rail grouped You / Collection / Magic / World / Reference; the Multiverse rows, the wiki entry and the Multiverse Status key open the hub on the right page. Esc closes the hub, Backspace returns to the ring.
- NEW: a player panel on the Status page and the Codex "You" overview: idle sway, slow turn, mouse follow up to 28 degrees, a floor circle and a pose cycle (ready, wind-up and strike with the main-hand item, cast, aura, victory; three poses appended to `UiPoses`).
- REPLACED (behind `ui.hubIcons`): the node glyphs are 30 custom painted icons with glow variants (8 nodes, 17 Codex pages, 5 categories) drawn by `tools/ui_icons/gen_hub_icons.py`.
- REPLACED (behind `ui.hubSize`, 40 to 100, default 62; 100 is the old full fit): the hub is a framed window of about 62 percent x 70 percent of the screen, with an icon strip and a round back button in page view. The build-up intro, sounds and background are kept. Settings page gets "Window size" and "Custom icons" rows.
- KEPT: `CodexScreen` and every `CodexPage` (`ui.hub=false` opens the old book), every packet and server rule, the old ring code and its tests.
- COST: client drawing only, no server work, no packet, no tick handler. Page view: 16 icon quads, up to 3 magic circles, one entity render on Status/overview, about 250 fills; nothing allocated per frame (scan test).
- CAVEATS: nothing seen in a game; previews are mock-ups; icons are script-painted; hosted Codex pages are 252 units wide, so long titles may cut earlier; the aura pose is a stand-in not tied to the real aura state. Decisions for you: window size default 62, the "You" overview now using the new player panel, background art for the ring, wiring the aura pose.

## [4.68.0] — The curse bow gets its own stave
Owner decision on the open point of 4.60.0: the Bow of Pride (`legendary_bow_curse`) should no longer share the base bow's stave.
- REPLACED: `legendary_bow_curse` (rest and three pull stages) is a new horned M-shaped bow: riser in a notch, limbs that swell forward into razor-edged horn blades, three collars and five barbs per limb, a violet sin-vein of light, a steel nock and hooked horn at each tip, a black-iron riser with an almond eye in a steel bezel and a crown of three blades. Its outline overlap with every other bow is at most 0.17 (the old look overlapped the base bow at 0.88). Built in Blender as a Python module (scripted, no Blender window).
- KEPT: the previous shared-stave look as `weapon_meshes/shared_stave/` and `textures/entity/weapon/shared_stave/`; `visual.heroSolidParts=false` now draws it, and `classicHeroWeaponModels` still shows the pre-3.83 hand-made look. Id, lore, engravings, place line (so the size is unchanged, 1.13 blocks) and every other bow are untouched. The old grip pin of the pull stages was dropped because it belonged to the old riser; the grip is now found from the new mesh.
- COST: client drawing only, worst case 3683 quad lines per bow in hand (limit 5000); no server work, packets or ticks.
- CAVEATS: stills are software-rasteriser previews; nothing seen in a game; the new branch in `WeaponRenderer` was only parse-checked before CI. Decision for you: the curse bow is smaller than the 1.22 to 1.34 block bows; say so if it should be enlarged (that changes its place line).

## [4.67.0] — Reset scrolls take your skills like normal; only soul-bound skills stay (and fall silent)
Owner request: a character reset scroll or any reset scroll of the base Tensura mod should remove the skills of this mod like normal; only the grimoires, which are tied to the soul, and other soul-tied abilities should stay, and they should be switched off automatically when a reset happens.
- REPLACED (behind `guard.resetSoulOnly`, default on; `false` restores the 3.42.0 rule that every skill of this mod survives a scroll): a Tensura Reset Scroll (skill reset, skill reset all, full reset) now removes every skill of this mod like any Tensura skill. The soul-tied ones stay: all grimoire books and their pages, the per-magic grimoire skills, the retired merged books, Forbidden Magic, the devil contract's Devil Bond and Devil Magic, and the Spirit Lord skills that grow out of a grimoire. Each kept skill is switched off at the reset (its off-hook runs, so a floating grimoire, an aura or a form ends) and the player sees "What is bound to your soul stays, but it falls silent."
- KEPT: `guard.resetScrollGuard` (master switch, default on), the remove-skill hook, this mod's own removals (grimoire swap, `/multiverse ... take`) and the admin command `/tensura reset`, which are never blocked; Tensura's `NO_RESET` list now carries only the soul-tied ids while the new rule is on.
- COST: no per-tick work, no packets. A removal of an ordinary skill of ours now returns before the stack walk; only a soul-tied removal walks the stack (rare, once per removal).
- CAVEATS: nothing tried in a game; the new Java was not compiled before CI. "Soul-tied" is read as the grimoire family plus the devil contract and Spirit Lord skills; if you want another skill kept (for example a race skill), tell me which.

## [4.66.0] — Sinbad's armour fits his look; Goku and Sinbad voices polished
Owner: "do what you think is best" on the Goku/Sinbad armour overlap and the Kokoro voice quality.
- FIXED (client, behind `bossLooks.bossArmorFit`, default on): the bodies of Goku and Sinbad do not clip (checked cube by cube); the overlap came from the player's Djinn Equip pieces drawn over Sinbad's own crown, collar, belt, cuffs, shoulders and sandals. Those pieces now forge in and dissolve into the look; wings, tail, halo, gauntlets, mantle and weapon stay. A player's own Djinn Equip is untouched. `false` restores the old drawing.
- REPLACED (voices): all 52 Goku and 65 Sinbad lines were regenerated offline with a new tool (`tools/audio/boss_voice_polish.py`, profiles `goku2`, `sinbad2`): fixed pronunciation (Kamehameha, Saiyan, Kaio-ken and 20 more), new voice blends, reverb after the pitch shift, de-esser, loudness to -16 LUFS. Same sound ids.
- KEPT: the first-pass voice files as `sounds/voice/goku/classic/` and `sounds/voice/sinbad/classic/` (copy one back over a line if it is worse), the old voice profiles, every geo and texture file.
- COST: no server work, no packets; fewer quads while the fit is on. About +2 MB in the jar for the classic copies.
- CAVEATS: nothing seen or heard in a game; the new Java was not compiled before CI; judging how the voices sound is up to you (ten lines to compare are listed in `docs/boss_redesign_goku_sinbad.md` section 10).

## [4.65.0] — The Infernal Contract is a plain craftable item, held by its rod
Owner request: the double / Infernal Contract still showed as a relic; it should be an item you craft, and sit in the player's hand.
- REPLACED (owner asked): the Infernal Contract is no longer a relic: no relic grade, no relic acts, no relic card, not in the Relics catalogue (`item/DevilContractItem`, a plain item). The relic definition in `Wave0` was removed. Same id `anime_multiverse:devil_contract`, so worlds, recipes and advancements keep working.
- KEPT: the recipe and its setting `devil.contractCraftable`; using it still offers the three prices of the old bargain and (through the use hook) the four contracts and the devil worlds; signing still works through `/infernalpact`.
- FIXED: the held contract was held by the middle of the scroll (empty air, the rod 26 units away). The mesh now states its grip (`gripxyz`, the rod) and a new tilt: the hold audit shows no body clip and no camera clip for the right hand, first and third person (the left hand still clips the body as before).
- CAVEATS: not seen in a game; the contract mesh generator (`tools/relics/wave0_models.py`) would overwrite the new grip line if it is re-run.

## [4.64.1] — Removing a Sin weapon skill also removes its side bar
Owner report: removing the Berserk skill should remove the level bar on the side.
- FIXED: `/multiverse sin remove <weapon>` now also hides that weapon's Lord mastery bar (the bar at the bottom left) at once, and it stays hidden while the skill is removed. `/multiverse sin restore` brings it back.
- COST: one existing HUD packet per remove or restore; no new packet, no tick work.
- CAVEATS: not seen in a game. The Black Sword Greed bar is cleared by `/multiverse greed reset`, as before. A Lord's weapon ownership itself is not changed by `sin remove`.

## [4.64.0] — The Trial Devil gets a real model; devil open points closed
Owner: "do what you think is best" on the devil phase 2 open points and the trial devil model.
- NEW: the Trial Devil is a horned brute with wings, a spade tail, hair locks, pauldrons and bracers (33 bones, 110 cubes, 660 quads) with idle, walk and attack clips and one painted sheet plus eye/brand glow mask per devil (26 devils and a default). Scaled by rank (Supreme 1.08 to Low 0.9). The entity syncs one string (the devil id) so the client picks the sheet.
- NEW: client option `bossLooks.devilTrialModel` (default true); `false` brings back the old zombie-skinned look exactly, live.
- NEW: server setting `summon.betrayalLeaves` (default 2 = one heart, as before; 0 lets the betrayal strike kill).
- DOCS: every open point is decided and written up in `docs/devil_contract_phase2.md` section 4a (5x to 10x kept, Devil Bond kept, Tinsel kept, sabotage kept, "impressed" kept, same-day triple left as an off hook). Nothing in the owner's decisions was changed.
- KEPT: every server rule of the trial, the boss bar, the glowing flag, the ritual figure, the worn forms, every earlier model (the old look lives on as `DevilTrialRenderer.Old`).
- COST: at most 4 trial devils at once, each at most 660 quads plus one glow pass; no per-frame allocation; no new packet. The jar grows by about 1.8 MB of PNG.
- CAVEATS: made by a script that writes the Blockbench source format and the game files, not opened in Blockbench or Blender; the Java was checked against the GeckoLib jar but not compiled before CI; nothing seen in a game (pose signs, glow-mask naming and the attack clip start are unverified).

## [4.63.1] — Fix: the build test that blocked the 4.61.0 to 4.63.0 releases
- FIXED: `UpgradeGodMeleeATest` compared the placement of the upgraded Kusanagi mesh with the base mesh, which the thin-katana rebuild (4.61.0) had changed on purpose; it now compares with the classic copy of the mesh the upgrade was authored against. No game change. This is the build that carries 4.61.0 (thin katanas), 4.62.0 (hub in the Coming Soon spot), 4.62.1 (old flat-part skins dropped), 4.62.2 (bosses ignore effect damage nobody cast) and 4.63.0 (weapon page v2).

## [4.63.0] — The weapon page shows more masteries, and the old Status screen has a Weapon tab
Owner answer: "a mix": more mastery tracks and the page in the old status screen too.
- NEW: more mastery bars on the Weapon page (Codex page, hub tab and the new Status tab read the same data): the hero weapon's other started forms, every other weapon's own bars ("Other masteries"), Saiyan form mastery, and the 4 skills of the mod closest to full. Each bar reads `level/max (percent)`.
- NEW: a Weapon tab on the old Status screen, appended after the Beast Will tab (nothing reordered). It reuses the hub's body and the same packet.
- NEW: client settings `[weaponpage] moreMastery` and `statusPage` (both true). `moreMastery = false` restores the old page exactly; `statusPage = false` hides the new tab.
- CHANGED (bound only): `WeaponPageRules.MAX_BARS` 4 -> 8 for the extra form bars; sender checks, rate limit and packet count unchanged.
- KEPT: the Codex page, the hub tab, the Beast Will page, every packet and rule.
- COST: no new server work (one page build per accepted request, at most 1 per 10 ticks per player, at most 4 more bars, about 240 bytes). Client: one cook per sync, at most 24 tracks, about 130 draw calls worst case, no per-frame allocation.
- CAVEATS: not seen in a game (previews are mock-ups); the tab placement on small windows is by eye; an older client rejects a hero page with more than 4 bars.

## [4.62.2] — Bosses no longer lose health to effects nobody cast
Owner report: Goku was "taking random damage from some kind of effect"; check the other bosses too.
- FIXED: every boss of the mod (Goku and the whole Zogratis family, the Black Clover, Midnight and dungeon bosses, anything `BossIdentity` counts as a boss) now takes none of the damage a harmful effect on it deals when nothing attacked: poison, wither, lingering clouds and the damage-over-time effects of other mods. A blow with an attacker (a spell, a weapon, a thrown potion with a named thrower) is untouched, and the void and `/kill` stay real.
- NEW: server setting `bossRules.effectImmune` (default true, `nusmp/nusmp-boss-rules-server.toml`); `false` restores the old behaviour. It sits next to `bossRules.environmentImmune` (1.68.0), which already covered the world's own damage.
- COST: one tick-free check inside the existing damage event; it walks the boss's active effects only when the hit has no attacker. No packet, no entity, no allocation.
- CAVEATS: not seen in a game; the cause was found by reading the code (no self-damage in Goku's own code), so if some other source is still hurting him, send the damage type shown on the death or damage log.

## [4.62.1] — The old flat-part skins are dropped (owner's decision)
Owner answer: the 6 MB of old flat-part skins are not kept.
- REMOVED (on the owner's request): `textures/entity/weapon/flat_parts_old/` (44 skin and glow files of the old bows, spears and the harpoon). The jar gets about 6 MB smaller.
- CHANGED: with `heroSolidParts = false` these 22 weapons now keep the new solid mesh instead of the old flat one (an old mesh drawn with the new skin would look garbled); `WeaponRenderer.readFlatOld` skips the retired ids. The old flat meshes themselves stay in `weapon_meshes/flat_parts_old/`. `HeroSolidTest` now checks the skins are retired instead of kept.
- CAVEATS: not compiled or seen in a game; the flat-parts preview script `tools/heroweapon/flat_parts_v2_previews.py` skips ids whose old skin is gone.

## [4.62.0] — The Multiverse Hub sits in the "Coming Soon" spot
Owner request: the new hub should go in the Coming Soon spot, placed the same way the existing menu is.
- REPLACED (looks only, behind `ui.hub`): on Tensura's magic categories screen the slot that showed the Four Kingdoms logo now shows the hub's own emblem (a slowly turning ring with the eight tab nodes in their colours around a core); hovering gives the gold ring, the magic circle and the tooltip "Multiverse Hub: every menu is in here". On the status screen the placeholder area now shows a hub card (emblem, "Multiverse Hub", "Click, or press F7") instead of the compact status panel, and the small label that replaces the placeholder text reads "Multiverse Hub" instead of "Four Kingdoms". Same positions, same click (opens the hub), found the same way as before.
- KEPT: `ui.hub = false` restores the Four Kingdoms logo, label, tooltip and the compact status panel exactly. The compact drawing code, the Four Kingdoms screen and the Codex are untouched.
- NEW: `client/hub/HubEmblem.java`, 2 lang keys (`anime_multiverse.hub.slot.hint`, `.slot.tip`), mock-up script `tools/ui_preview/preview_slot.py`, preview `docs/previews/ui_hub_slot/hub_slot.png`.
- COST: client only, drawn only while one of those two screens is open: one dotted ring (at most 48 fills), 8 small octagons and one magic circle (at most 8 textured quads) per frame; no packet, no tick work, no allocation per frame.
- CAVEATS: not seen in a game; the preview is a PIL mock-up, not a screenshot; the old compact status rows are no longer visible in that spot while `ui.hub` is on (they are in the hub's Status tab).

## [4.61.0] — Katanas rebuilt thin, so they look like real katanas
Owner request: katanas must be shaped like katanas and not look so thick, for every katana in the mod.
- ROOT CAUSE: the old script meshes were already thin, but the 1.110.0 size rule swapped in thickened copies (blade about 1/7 to 1/11 of its length wide) and the renderer preferred those. The fix is new thin meshes plus taking the katanas out of the size rule.
- REPLACED (same ids, grips, glow tints, Better Combat files and engravings): 14 script katanas (bloodbound, demon slasher, miasma, hakurou, bokken, carnage, crimson shogun, shadowsteel, void origin, corpse eater, ilmare gin, kusanagi, dragon tooth, wavebreaker), each with its own guard, wrap, temper line and one lore feature; vassal_katana; Hellblaze katana, its low-detail mesh and sheath. Drawn blade width went from about 1/8 to about 1/30 of the length.
- THINNED ONLY (blade width 0.42 to 0.8 of before, ornaments unchanged): the hero katana forms tiger, soul eater, siderite, sakura and wind king.
- KEPT: the old mesh, skin and thickened copy of every replaced katana are moved to the classic_vassal folders. The `classicVassalForms` setting brings the old katanas back. Nothing deleted.
- NEW: tools `katanas.py`, `katanas_specs.py`, `katanas_classic.py`, `katana_measure.py`, `katana_sheet.py`; test `ThinKatanasTest`; doc `docs/heroweapon/katanas.md`; before/after sheet `docs/previews/katanas_v2/`. Tests updated for the new counts (WeaponSizesTest, SizedMeshNormaliserTest).
- COST: client drawing only; 1187 to 4614 quad lines per katana in hand; no server, packet or tick work.
- CAVEATS: scripted Blender builds, no Blender window and no Blockbench; stills are rasteriser previews; nothing seen in a game. The blades are now thinner than the old 0.115 block minimum, so lower `div` in `katanas_specs.py` if they look too fine in hand. The hero forms and Hellblaze still carry fantasy ornaments, and making them true katanas is your call. Check the Kusanagi and Void Origin bodies in game.

## [4.60.0] — Bows: Sagittarius symbol on the bow, six bows no longer look alike
Owner request: the Sagittarius symbol must sit on the bow, not float in front of it; bows that look too similar get reworked.
- REPLACED (new look; old look kept as the classic copy): Sagittarius is a slim S-curve bow with the zodiac wheel as two medallions sunk into the riser and the nine-star constellation as plates lifted on the limb faces, joined by thin gold wire. Every build now runs a connectivity check (no floating parts; the old build had 19). Also reworked: hunters_bow (two horns and a beast skull), scouts_bow (slim reflex bow with a brass spyglass), bird_hunting (compound bow with cams and cables), frozen_rain (short heavy prod, faceted ice limbs), eagle_piercer (asymmetric: scaled upper limb ending in an eagle head, talon lower limb).
- Mean outline overlap across all 55 bow pairs went from 0.387 to 0.258; the highest pair now outside the base/curse pair is 0.46.
- KEPT: legendary_bow, legendary_bow_curse, bind_arrow, arrow_shower, meteor_bow unchanged (the four curse looks are by design the same model corrupted by its sin). Ids, lore, engravings, Better Combat files, pull stages untouched. The six previous looks (36 files) are copied to the classic folders; `heroSolidParts=false` shows the old design for all stages.
- COST: client drawing only; worst case one bow in hand is 4681 quad lines. No server, packet or tick work.
- CAVEATS: scripted bpy builds (no Blender window, no Blockbench); stills are software-rasteriser previews; nothing seen in a game; the new `THIRD_LOOK_BOWS` guard in WeaponRenderer was not compiled locally. Decision for the owner: legendary_bow_curse still shares the base bow's stave; a separate build is needed if you want a different one.

## [4.59.0] — Multiverse Hub: the new menu takes over from the Codex book
Owner request: the new UI should take over from the old Codex look (Ascension-style menu with a boot-up).
- NEW: the Multiverse Hub screen: a radial ring of 8 nodes (Status, Weapons, Skills, Quests, Attunement, Multiverse, Codex, Settings) with a one-time intro (about 128 ticks, skippable, off with motion off), motes, hover and click effects, a padlock and hint on locked tabs. Key F7 (rebindable; H is taken by the Rukh key).
- NEW: a native Weapons tab (weapon chips, head card, upgrade rows, mastery bars; scrolls; cut text shows a tooltip), using the same Weapon page data and the one `weaponpage_act` packet. A native Status tab (EP, magicule, aura, summary, effects). Other tabs open the existing screens (Tensura skills, quests and last dungeon map, meditation, Four Kingdoms / Beast Will / Compat, the old Codex book, GUI size and move) and return to the hub.
- NEW: client options `ui.hub` (default on), `ui.hubFx`, intro-seen flag; 62 lang keys; tests; previews in `docs/previews/ui_hub/`; doc `docs/ui_hub.md`.
- REPLACED (entry points only): the Multiverse Status key, the Four Kingdoms slot and the status panel open the hub instead of the Codex book. `ui.hub = false` gives exactly the old behaviour.
- KEPT: the Codex screen and its Weapon page, Multiverse Status, Four Kingdoms, every other screen, every packet and server rule. Nothing deleted.
- COST: client only; no new packets, no tick handler, nothing when closed; ring view at most 24 textured quads and about 500 fills, page view 16 quads.
- CAVEATS: nothing seen in a game; previews are mock-ups with real layout numbers; the quest board (a server NPC menu) cannot be opened from the client, so that tab shows the tracker; Esc in Meditation does not return to the hub; English only.

## [4.58.1] — Weapon style audit and sameness report (docs and tools only)
- NEW: `docs/heroweapon/style/` (style audit, style guide with a ranked rework list in three waves, contact sheets) and `tools/heroweapon/style/sameness_report.py`, which scores how alike the Blender-made weapons look. No game change, no asset change.
- KEPT: every weapon, mesh and skin as they were.
- CAVEATS: the ranking mixes the script score with a by-eye correction; about 460 older non-Blender weapons were not rated.

## [4.58.0] — Belial's second pair of arms is drawn
- NEW: the bone-dragon set (Belial) now shows its `arm2_l` / `arm2_r` pieces: two thin bone arms with clawed gauntlets hang from the lower ribs, flared out and a little forward, and forge in with the Full Equip (phase 3) like the rest of the set. Two new `DjinnMeshes.Piece` entries appended last (`ARM2_L`, `ARM2_R`); the meshes were already shipped in 4.25.x.
- KEPT: every other piece and every other Djinn (sets without the piece draw nothing extra); no setting needed, the arms follow the set.
- COST: client only, at most 2 extra meshes (about 235 quad lines) per Belial wearer in range, same culling as the rest of the set; no packets, no server work.
- CAVEATS: the shoulder position and flare (4.2 / 6.5 / -0.8 model pixels, 22 degrees out, 14 degrees forward) are a first guess from the piece's authored frame; not seen in a game, so a tweak may be needed. The boss layer and first-person view do not draw them.

## [4.57.0] — Spear heads, harpoon head and bow arrows rebuilt solid in Blender
- REPLACED: the 44 script-patched meshes that had flat or hairline parts: 33 bow pull stages and 11 bow rest meshes (new solid arrow: octagonal shaft, nock collar, hexagonal broadhead, three crossed vanes), 10 spears (head thickened in the builder or stretched solid) and the vassal harpoon (head and barbs). Skins and glow skins of 21 weapons were re-baked. Bows, spears and the harpoon keep ids, place lines, grips and Better Combat files.
- NEW: `tools/heroweapon/flat_parts_audit.py --md` (audit of all parts, doc `docs/heroweapon/flat_parts_audit.md`), `install_solid_meshes.py`, preview stills `docs/previews/flat_parts_v2/` (before and after for all 44), doc `docs/heroweapon/flat_parts_blender.md`. 44 of 44 must-be-solid parts are solid now; 24 sheet-like parts (bow limb panels, fins, streamers) are listed but not redone.
- KEPT: the earlier flat meshes in `weapon_meshes/flat_parts_old/` with their old skins, drawn when `visual.heroSolidParts = false`; the `classic/` models; every id and grip.
- COST: client only; largest mesh 4995 quad lines (cap 5000), 99 to 338 KB skins per weapon; no server change.
- CAVEATS: built with scripted Blender (bpy), no Blender window; stills are software-rasteriser previews, not Cycles; nothing seen in a game; spear heads are fat diamonds that just clear the 2 % audit rule.
- OWNER DECISION: keep the 6 MB of old skins for the `heroSolidParts = false` setting?

## [4.56.1] — Fix: two sounds tests counted the new Goku and Sinbad voice lines
- FIXED: `SalamanderSoundsTest` and `SylphSoundsTest` count the older spoken lines; they now also leave out the new `voice.goku_*` and `voice.sinbad_*` lines (4.55.0), so the two older tests pass again. This is the build that carries 4.55.0 (Goku, Sinbad and Kakashi voices) and 4.56.0 (Weapon page). No game change.

## [4.56.0] — Weapon page in the Codex: upgrade options and mastery bars for the weapon you hold
Owner request: an updating (upgrade) system and mastery bars in the Tensura-style menu.
- NEW: a "Weapon" page appended last of the stock Codex pages. It shows the held weapon, or one picked from chips when you own several: name, grade, level and form. Left: the upgrade options the weapons already have (change form, learn form, feed the gem an item you carry for hero and vassal weapons; switch form for the Lord weapons and the Black Sword; Half-Starvation on or off for the Black Sword). Right: mastery bars (weapon level, active-form mastery, Black Sword tier, Half-Starved mastery, plus Grimoire mastery and each Beast Will's mastery under "Other masteries").
- NEW: one validated client packet `weaponpage_act` (open, form, learn, feed, half): the server rebuilds the page and runs the action only if that page offers exactly that option as ready; a per-player gap (10 ticks per click, 20 per open); ownership, cost and form rules stay in the existing services. One small page packet back to the requester only, skipped when the checksum matches. No tick handler.
- NEW: client setting `[weaponpage] show` (default on) hides the page; read when the Codex opens. New self-test prefixes `weaponpage.rules` and `weaponpage.world`; docs `docs/ui_weapon_page.md`.
- KEPT: the Weapon Book, the Lord and Greed HUD packets, the status screen with its bars, and every older Codex page. No new currency, gear or gameplay numbers.
- COST: at most one page build per accepted request per player (at most 6 weapon entries, 4 bars and 24 options each); about 100 bytes per request, under 2 KB back; about 30 to 60 draw calls per frame.
- CAVEATS: nothing compiled against Minecraft until CI, nothing seen in a game; the page sits before the data tabs (Rules); the Weapon Book may lag until it refreshes; feed options cover item requirements only; grade text is blank for weapons not in `rankings.json`.
- OWNER DECISIONS: is the existing set enough for "updating", or should real upgrade gear or a currency be designed? Should other mastery tracks be added (Saiyan, mana, Djinn, per-form)? Should the page also appear in the old status screen?

## [4.55.0] — Goku, Sinbad and Kakashi speak: 218 generated voice clips
- NEW: real audio for the boss lines that were only text: Goku 52 clips, Sinbad 65, Kakashi 101 (Ogg Vorbis, mono, 32 kHz, 4.6 MB in all), made offline with the free Kokoro voice model through `tools/audio/offline_voice.py` and the existing `goku`, `sinbad` and `kakashi` profiles, with the profile's reverb, pitch and EQ chain.
- NEW: 218 sound ids registered (`voice.goku_*`, `voice.sinbad_*`, `kakashi.voice.*`), appended to `sounds.json`; conversion reports in `tools/audio/*_voice_report.json`.
- KEPT: every old sound; playback code is unchanged (server-driven, nearby players only, a gap and cooldown per boss, about one sound packet per 2 seconds per boss per nearby player).
- HONEST QUALITY: nobody has listened to these. They are text-to-speech with a character tint, not the anime voice actors and not acted; shouted cries such as the Super Saiyan shout will sound weak and invented spell names may be mispronounced. Play `goku_form_*` and `sinbad_equip_*` first. If weak, re-run with a tweaked profile or use a paid voice route.
- CAVEAT: the subtitle and the chat text of a voiced Goku or Sinbad line may show the same words twice (not changed).

## [4.54.0] — Better vassal axes, books and carriages (12 forms remade in Blender), whips and flails swing
Owner request: improve the axe, book and carriage forms, and animate the mace, flail and whip on attack.
- REPLACED (old kept behind `vassalForms.classic`, default off): the mesh, skin and glow of 12 forms, same ids. Axes: timber, shine, pipe, curse. Books: pipe, animal needle, revised edition, library tome. Carriages: filolial, war, hourglass sand, queen's chariot. Shine and curse axes are strong changes; timber and pipe axes are modest ones. Old meshes and skins are kept in `weapon_meshes/classic_vassal` and `textures/entity/weapon/classic_vassal`.
- NEW: whips, flails and morning stars swing: 15 rigged meshes (chains and whips, at most 8 bones each) bend and lag behind the swing and sway while held, with Better Combat profiles and 7 regenerated attribute files. Client setting `models.weaponMotion` (default on; off draws them rigid). The swing rigs were made by script (`tools/weaponmotion/build_swing.py`), not in a modelling app.
- FIXED: the grip fractions of the animal needle book and the hourglass sand carriage were re-picked for the new meshes; the hold audit passes for every form.
- COST: client only, no packets and no server work; each form at most 5000 quad lines and 350 KB skin; rigs at most 8 bones, only for weapons near you. Docs: `docs/vassal_forms_v2.md`.
- MODELS: the 12 forms were made in Blender (bpy 5.3, headless); Blockbench was not used.
- CAVEATS: nothing seen in a game; previews are low-sample Cycles stills; the animal needle book's apparent length is 0.964 against a printed range of 0.5 to 0.9, worth a look in game; the Python hold audit still lists 2 `NONE` notes (library tome, queen's chariot).

## [4.53.0] — The four Berserk sin weapons remade to Greed's standard, Greed and the Lords get new effects, drawbacks explained, mastery bars in the status menu
Owner request: remake the Black Axe of Sloth, Black Gunblade of Envy, Black Spear and Send Forth Holy Sword to Greed's level, rework the Berserk weapon abilities with Time-Magic-quality effects, explain every drawback on equip, and add a Half-Starved mastery bar.
- NEW: 8 weapon forms made in Blender (Sloth: titan, chains; Envy: rifle, coil; Vanity: mirror, peacock; Seifort: radiant, sent), each with skin, glow skin, icon, item model, weapon class, Better Combat file and engravings. Three forms per weapon, opened at mastery levels 3 and 6 (R key or skill mode 6).
- NEW: one-of-one rule per Lord weapon, a named and explained drawback (the Burden: Weight, Hollow, Cracked Mirror, Penance) with a chat warning on first binding, tooltip and skill text; a mastery track per weapon with a Lord's decree at level 8 (skill mode 5); server config `nusmp/nusmp-lords-server.toml`.
- NEW: effects of their own (`LordLayer`, `VfxShape.LORD_*`, preview scenes), 5 custom engravings (weight of sloth, hollow of envy, cracked mirror, penance of Seifort, hunger of the blade), mastery bars in the Tensura status menu (Half-Starved Mastery for Greed shows in the same bar), display grade GOD for the four Lords and GENESIS for Greed (damage is not regraded).
- REPLACED (old kept behind settings): form 0 mesh, skin and glow of the 4 old ids now come from Blender (`lords.classicModels` restores the old ones, `lords.classicVfx` the old effects); Greed's half-starvation is now "Hunger of the Blade" and never touches the food bar (`hungerOfTheBlade=false` restores the old one); `lordsEnabled=false` restores the old soul-bound items.
- KEPT: old meshes, skins and sprites, the old techniques and the four old skill modes in their order (decree and form are modes 5 and 6), the Chakrams unchanged.
- COST: one per-player tick once a second, staggered; at most the existing target cap per art; no world scans; one shared effect packet to nearby players per art; one validated C2S packet for the form switch; each mesh at most 2800 quads. Docs: `docs/berserk_weapons_remake.md`.
- CAVEATS: nothing seen in a game; the wikis could not be reached, so the designs come from memory of the anime and need your check; icons are procedural 16x16 sprites; the engravings carry no effect of their own.
- DECISION: the mod's weapon is `black_spear_of_vanity` (Lord of Empty Vanity), not "Vitality"; kept as is.

## [4.52.1] — Build fix: hold audit passes for the book and carriage forms, hold golden covers the new vassal forms, bar emblem test knows the Goku and Sinbad emblems
- FIXED: the grip fraction of 5 vassal forms (animal needle book, library tome, revised edition, queen's chariot, war carriage) is set to the middle of the span of grips the hold audit passes, so none floats, passes through the arm or sinks into the body (`HOLD_FIXES`, only used while `models.holdFit` is on).
- FIXED: `hold_golden.json` and the grip golden now list the 18 axe, book, carriage and chain forms of 4.47.0.
- FIXED: `NarutoLeafBarTest` expected the Naruto emblems right after the Naruto ones; the Goku and Sinbad emblems (`dragon_ball`, `vessel_star`) sit before them.
- CAVEAT: the Python audit still lists 2 `NONE` notes (library tome and queen's chariot: a closed thick mesh whose surface is more than 0.15 blocks from the display centre); the Java test does not check that rule, and the shape is the Blender worker's.
- KEPT: everything else; no gameplay change.

## [4.52.0] — Devil contract phase 2: stacked pacts, shared devils, price by Existence Points, betrayal, trial devil
- NEW: a holder can stack several devil pacts (ledger of at most 16 pacts per player); the second Supreme devil costs 5x rising to 10x, at most 2 Supreme.
- NEW: lesser devils can be shared by several holders; a join or sever refreshes the other holders (at most 4 by default, hard 16).
- NEW: signing is gated by Existence Points (setting `ep.enabled`), with a chat panel of clickable words and a trial devil (at most 4 on the server by default, one per player, 150 s, never saved).
- NEW: betrayal and sabotage rules between holders of the same devil (severing a holder is cursed); same-day trigger reserved as an event only.
- NEW: self-test prefix `devil.phase2`, docs `docs/devil_contract_phase2.md`, 68 lang lines.
- REPLACED (old behaviour kept behind settings): phase 1 lesser devils are now shared by default (`shared.enabled=false` or `enabled=false` restores it). Legacy contracts are adopted as dominance at login.
- KEPT: every phase 1 contract, ritual and relic.
- CAVEATS: nothing compiled by Gradle here and nothing seen in a game; the trial devil is a placeholder with no real model (rule 14 not met for it); the signing screen is a chat panel, not a client Screen.
- OPEN DECISIONS: second-Supreme factor reading (`strongFirstFactor`), sabotage on a kill, the unfinished same-day rule, pact devils one-of-one (setting exists, default off), lesser devils shared by default.

## [4.51.1] — Build fix: Goku and Sinbad bars resolve for their boss entities, geo test knows the hair and fx layers
- FIXED: the bar styles `dragon_ball` and `magi_djinn` are now also named for the entities `goku_boss` and `sinbad_boss` (the entity table; `BarStyleResolverTest` found nothing resolving to them).
- FIXED: `GeoAssetsTest` expected a texture per hair, fine and fx layer of the Goku and Sinbad looks; those layers draw on the look's one atlas, as the Black Clover and devil layers do.
- KEPT: everything else; no gameplay change.

## [4.51.0] — Kakashi remade on the player-model kit, 14 canon moves, ninja-scroll boss bar
- NEW: Kakashi Hatake on the Black Clover player-model kit with 4 looks (covered eye, Sharingan open, Mangekyo, Susanoo); client setting `bossLooks.kakashiPlayerModel` (default on).
- NEW: canon audit from the Naruto wiki rundown: 14 moves appended (Lightning Cutter, Lightning Clone, Purple Electricity strike, burst and chain, Kamui warp, Earth Fang, Eight Gates, Kubikiribocho, Chakra Sabre, Kunai wire, Thunder God, Great Fireball, Six Paths); canon limits as balance rules (4 Cutters, 3 Kamui, a strain meter, Elements reading with counter, Six Paths once below 20% for 400 ticks); server setting `canonKit` (default on). 5 new particle themes, 39 more voice lines (101 in all, audio not generated yet).
- NEW: boss bar style `naruto_leaf` (ninja-scroll frame, Sharingan emblem and Mangekyo from phase III, three tomoe under the phase notches, Chidori fill); client setting `bossbar.narutoLeafBar` (default on). Emblems appended after the Goku and Sinbad ones.
- REPLACED (old kept behind one setting each): Kakashi's Blender body (`bossLooks.kakashiPlayerModel = false`) and his first bar (`bossbar.narutoLeafBar = false`).
- KEPT: his first 15 moves exactly (`canonKit = false` gives only these), the Blender mesh, the first bar, every old emblem cell and fill row (pixel-identical).
- Cost: about 321 main plus 10 fine quads per Kakashi look (Susanoo adds 82), one draw per boss; at most 2 clones, a chain of 5 hits, 6 effect packets per move, no entity spawns, no block changes; the bar adds three 6 px blits and one emblem blit.
- Not seen in a game; the Kakashi reference image was missing, so the likeness follows the written rundown. The Susanoo look is boxy, the Chidori and Purple VFX are particle themes (not a new client VFX layer).

## [4.50.1] — Build fix: devil magic no longer drains food, the craftable Devil Contract is a named exception
- FIXED: the `devil_magic` damage type had exhaustion 0.1, which drains food on every hit (the global no-hunger rule); it is 0.0 now.
- FIXED: `RelicExclusivityTest` rejected the craftable Devil Contract recipe of 4.48.0; that one recipe (behind `devil.contractCraftable`) is now an explicit exception in the test.
- KEPT: everything else; no other gameplay change.

## [4.50.0] — Weapons are held in the hand: hero forms find their hold, no floating, no clipping through arm or body
- FIXED: hero form meshes (`<item>__<form>`) had no model display block, so the grip point was the cube centre (about 0.22 blocks off the hand in third person, no display at all in first person). Forms now use the display of their item. Audit of 127 hero meshes: 34 badly held before (float 25, arm 14, body 6, low in first person 8), 0 now (numbers only, not seen in a game).
- NEW: `HoldFit` (moves a weapon out of the torso and out of the forearm by at most 0.20, never so far that the grip floats), `tools/weapon_grip/hold_audit.py` with `hold_golden.json`, `HoldAuditTest`, `docs/weapon_hold.md`, client setting `models.holdFit` (default on; `-Danime_multiverse.weaponHold=off` too).
- REPLACED (old kept behind the setting): the hero-weapon hold placement of 4.44.x; the seven mirror grip fractions are now per form.
- KEPT: every model, mesh and skin, all non-hero weapons (placement unchanged), ShieldFrame, hand-wrapped gauntlet and claw.
- Cost: at most 60,000 surface samples per hero mesh, once per mesh load; no packets, no per-frame work, no server code.
- Known: five vassal book and carriage forms made after the audit baseline are still flagged (animal_needle_book, library_tome, revised_edition, queens_chariot, war_carriage); the form rework in progress replaces them.

## [4.49.1] — Build fix, classic skill icons for the 20 new animated icons
- FIXED: `SkillIconsForgeTest` failed because 20 animated skill icons (adaptability, airiel, arcs_ray, argonaut, book_maker, devils_footprints, faith, freya, futsunomitama, hati, hell_walker, hephaestus, hestia, liaris_freese, loki, rea_laevateinn, summoner, uchide_no_kozuchi, unbreakable_will, wynn_fimbulvetr) had no classic picture under `textures/skill_old/anim`; they were new animations, so the classic picture is the old still of the same skill.
- KEPT: everything else; no gameplay change.

## [4.49.0] — Goku and Sinbad redesigned from the owner's references, own voice lines, own boss bars
- NEW: 16 boss looks built on the player-model kit (Goku 8 forms: base, Super Saiyan 1/2/3, God, Blue, Ultra Instinct sign, Mastered; Sinbad 8: base king plus the seven Djinn bodies Baal, Valefor, Zepar, Focalor, Vepar, Crocell, Furfur); Goku's form aura layer; Sinbad's Djinn Equip drawn on the boss through a synced equip index.
- NEW: Goku arts Zanzoken Cage, Solar Flare, Kienzan Boomerang; Sinbad arts Rukh Orrery and Kingdom Sigil (self-tests `goku.boss.arts`, `sinbad.boss.arts`).
- NEW: boss bars `dragon_ball` and `magi_djinn` with the emblems dragon_ball and vessel_star (appended after the Naruto bar and its emblems).
- NEW: 117 own voice lines (Goku 52, Sinbad 65) with a per-boss line gate and speech hook; the audio files themselves are not generated yet, the subtitles and the line tables are in.
- NEW: showcase images and comparison sheets (reference beside render) in `docs/boss_showcase/`, notes in `docs/boss_redesign_goku_sinbad.md`.
- REPLACED (old look restorable with the client switch `bossLooks.bossLookClassic`): the earlier Goku and Sinbad boss looks; Sinbad's form switch, which used to exist on the server only; the hard-coded boss lines (the old text stays as fallback).
- KEPT: all moves and numbers, every old bar and emblem, the old models and textures, all shared boss voice lines.
- Cost: one look per boss through the existing renderer, Sinbad bodies about 240 to 320 main quads plus 70 to 100 hair quads, no new packets and no new server work; art cost is the existing per-boss move budget.
- Not seen in a game: software renders only. Open choices for the owner: the player's Djinn armour is still drawn over Sinbad's new bodies and may clip; which reference image belongs to which Djinn was assumed (Valefor, Focalor, Vepar and Crocell had none).

## [4.48.0] — Devil Double Magic: devil plus grimoire, one-of-one devils, ranks, craftable contract
- NEW: Double Magic arts (a devil art per attribute plus a double art that mixes the devil with the grimoire magic); One of One devils (a holder store keyed by player UUID; the lapse overrides are death, long absence and a bound duel; setting `devilDual.oneOfOne.enabled`); devil ranks from the relic grades (Low = Rare, Mid = Unique, High = Legend, Supreme = God; all 30 devils ranked in `rankings.json`); the Time devil version (Time counts from the grimoire, the devil, or both; no Time VFX file touched); ultimate skill Devil Magic and intrinsic skill Devil Bond; animated icons composed from emblems; devil magic cannot be adapted to and Law Domination has no effect on it (a tag plus an API); creeping screen corruption for body-part and sacrifice prices; a new Weg look (markings, swept horns, new horn and wing textures); a craftable Devil Contract (dark-magic ritual rule); the ritual layout image and how-to (`docs/devil_ritual_layout.png`, `_discord.png`, `docs/devil_ritual_howto.md`).
- FIXED: the devil NPC faced away and could hang in the air; it now faces the player and stands on the ground.
- REPLACED (old behaviour kept behind a setting): the default Weg, horn and wing look (client `devil.classicLook`); rituals need a dark magic or a dark place (`devil.ritual.darkRule = false` restores the old rituals); the contract is craftable (`devil.contractCraftable = false` restores loot only); one holder per devil.
- KEPT: the relic form of the contract and old contracts, `/devilpact`, the four Infernal Contracts, Anti-Magic union and Devil Union, the 8 worlds and 26 devils, every old Weg, horn and wing texture.
- Cost: at most 6 targets per art (range 10, cooldowns 160 and 240 ticks), 8 open duels, 256 holder rows, 8 NPCs (60 s life), one light read per second during a ritual, client icons 2 textures and at most 8 cached strips.
- Not in this release: the contract stacking, EP requirements, trial fights, shared weaker devils and sever-by-kill rules (phase 2), and the sabotage rule (waiting for the rest of the owner's message). Not seen in a game; the recipe's blood item is a tag (`devil_contract_blood`: Royal Blood, Zane Blood, Gneiss Crystal as fallback) because "Tinsel" does not exist in the repo.

## [4.47.1] — Build fix
- FIXED: `WeaponSizesTest` judged the Blender form meshes (`base__form`) like the old thickened daggers and katanas and failed on the first one; forms are now left to the form and grip audits. The grip golden file matches the restored Slime Shield again. No game change.

## [4.47.0] — 18 new vassal forms: axe, book, carriage, chain (Blender)
- NEW: Blender-made 3D models with own skin and glow skin, registered in the class, grip and Better Combat tables: Timber, Pipe, Shine and Curse Axe; Pipe, Animal Needle, Revised Edition and Library Tome books; Filolial, War, Hourglass Sand carriages and the Queen's Chariot; Tempered, Hydra, Orochi, Idle, Drowsy chains and the Long Afternoon chain. Each within 5000 quad lines and 350 KB of skins.
- REPLACED: nothing. KEPT: every other model, skin and icon.
- Cost: no packets; per-weapon quad budget as before.
- Weakest: Orochi Chain (small serpent heads at the quad budget), Hydra Chain heads (simple wedge skulls), Shine Axe crescents (plain), Animal Needle Book (thin sheet, tall leaves, apparent size 1.32 against 0.84 for the base book), Curse Axe jaw and eye. Seen only in software previews, not in a game; designs follow the form names, no wiki was fetched.

## [4.46.1] — Working rule: Blockbench allowed for Minecraft models
- Docs only: CLAUDE.md rule 15 (Blockbench may be used instead of Blender for Minecraft-native models; sources in `tools/blockbench/`; honest reporting). No game change.

## [4.46.0] — Skill icons redrawn in the Tensura-mod pixel style
- REPLACED (old pictures kept in `textures/skill_old/` and shown by the client setting `skillIcons.classic`, default off): 121 root icons (root, Beast Will, Dragon Ball), 105 grimoire icons, 75 buff and 75 ultimate icons, 6 symbol icons (5 sin lords, Saiyan Prodigy), 5 Veldanava 32 px pictures. They are painted directly on the 32 px grid: flat tones lit from the top left, 1 px outline, banded backgrounds, rank pips in the grade colours. Colour counts dropped from about 600 to 800 to 60 to 80, like the reference Tensura mods.
- NEW: 76 animated icons (all Ultimates plus the root Uniques; 20 root Uniques had no animation) as 12-frame strips; the Veldanava medallions keep their 32 frames.
- KEPT: every id, path and size, the 4.4.0 classic set, the Veldanava HD strips, the `ws_*` and legacy icons, the `mod_*` badges, and Time Magic untouched.
- Cost: no server work, no packets; client ceiling is 76 animated icons x 5 uploads/s of 4 KiB if every one is on screen at once (not profiled in a game); the jar grows by about 3.7 MB.
- Weak spots: the Dragon Ball busts share one template, Beast Will Unique/Ultimate pairs differ mostly in frame and animation, the magic stone glyph is plain, contrast is still below No Index. Not seen in a game.

## [4.45.1] — Build fix
- FIXED: the smoke list had `boss.realm` after `scaling`, and `docs/rank_audit.md` had lost the names `SaiyanRules.Rank` and `Aptitude.Rarity` that nine source-scan tests pin; both are back as the tests expect. No game change.

## [4.45.0] — Shishou rework: a real pet AI, canon skills, borrowed skills
- NEW: Shishou pet mode (setting `pet.mode`, default on): the thrown sword follows the owner, hunts hostile mobs, and attacks what the owner punched or what attacked the owner. It never attacks tamed animals, allies, players or peaceful creatures, retreats at low mana and avoids walls. Orders: `/multiverse shishou order follow|stay|attack`, or Telekinesis mode plus sneak while he is thrown.
- NEW: seven skills appended: Self-Repair, High-Speed Self-Repair, Self-Evolution, Telekinetic Grasp (canon) and Akashic Index, Blades of the Record, Akashic Sanctuary (original). Setting `canon.skills` (default on).
- NEW: two Ultimate modes (Akashic, Borrowed) and a borrowed-skill table of 35 entries: base Tensura, TR Nightmares, Tensura Mysticism (soft compat, never class-linked, a wrong id only disables that entry) and 12 echoes of this mod's grimoires. Settings `compat.*`.
- FIXED: a Wind Magic cast from the thrown body flung the wielder.
- KEPT: the old AI when `pet.mode` is off, all 31 old skills, every config key and save field (old saves load, new keys are clamped).
- Cost: wall probe 10 rays/s per sword (12 blocks, loaded chunks only); no new scans, spawns, packets or chunk loads; blades 30 hurts per cast; sanctuary 120 touches per cast; particles at most 60 per step through the perf budget, nearby players only.
- Not seen in a game; canon from memory (wikis unreachable); the optional boss encounter is not built.

## [4.44.1] — Shield placement fix (forms no longer float or sink into the arm)
- FIXED: the nine form meshes of the Legendary Shield (Slime, Egg, Leaf, Light Metal, Needle, Orange Balloon, Soul Eater, Zombie, Chimera Viper) were placed like swords, so the shield hung in front of the player or went through the arm and hand. They now sit on vanilla's shield frame like every other shield, held by the strap.
- FIXED: a deep shield (spikes, eggs, balloons) keeps its straps in the hand and grows forward; no shield is deeper than 0.85 blocks, so a spiked form is shrunk a little at most (only the Chimera Viper Shield is affected).
- KEPT: every shield model, skin and glow is untouched, and all eight base shields land exactly where they did (a flat shield is placed by the same numbers as before). The Slime Shield mesh redone in 4.44.0 is put back to the original; the redo is in git history if you want it as a separate shield later.
- Cost: no packets, no per-frame allocation (the fit is computed once per mesh load).
- Not seen in a game: checked by numbers (face, back and strap depth of every shield mesh against vanilla's plate and handle), not by eye.

## [4.44.0] — 14 new vassal forms and 3 redone weapons, made in Blender
- NEW: Blender-made 3D models with own skin and glow skin for Small Scythe, Demon Elephant Scythe, Scythe Zero; Silk Thread Set, Spider Wire Set, Ariadne's Thread; Focus Staff, Rune Staff, Mirror Staff, Archmage Staff; Vine Whip, Storm Whip, Morning Star Whip, Hourglass Whip. Each within 5000 quad lines and 350 KB of skins; registered in the class, grip and Better Combat tables.
- REPLACED (the same mesh ids, as the owner asked for a redo; the old files are in git history): Demon Dragon Scythe (dragon-skull head, bone-wing blade, lava membrane), Slime Shield (gel dome in a claw cage with a bronze rim), Phoenix Sword (flame blade, plume wings, heart guard).
- KEPT: every other model, skin and icon.
- Cost: no packets; per-weapon quad budget as before.
- Honest caveats: only seen in software preview, not in a game (the game renderer is opaque, so the Slime Shield gel will look darker than the preview); weakest: Demon Elephant Scythe (no visible trunk), Scythe Zero (abstract ring), Hourglass Whip (thin lash), Spider Wire Set (web floats beside the needle), Vine Whip is 0.01 under the lower length bound; no wiki was fetched, designs follow the form names and notes.

## [4.43.0] — Kakashi Hatake boss
Owner request: a Kakashi boss, the most powerful version, with all his abilities and his style, custom boss bar, own voice lines, original abilities.
- NEW (server settings `nusmp/nusmp-kakashi-boss-server.toml`; `enabled = false` turns him off): boss `kakashi_hatake` (28,000 health, 4 phases at 75/50/25, 15 moves each with a telegraph) with Kamui, Raikiri and Kamui Raikiri, Lightning Beast Fang, Susanoo, ninken, shadow-clone and Sharingan-copy moves, Purple Lightning (original, not canon). Blender-made body (2137 quad lines, 913 far), 5 new mesh poses, boss bar style `naruto`, 13 particle themes, a 62-line voice set with subtitles (no audio yet), `/multiverse kakashi_boss spawn|status|clear`. Smoke prefix `kakashi.boss`.
- Not a dungeon boss (no floors); not yet connected to the boss realm; drops a Magic Stone, a gold coin and half the time a shinobi pouch or exam-scroll charm.
- KEPT: everything existing; shared files only got appended lines.
- Cost: no entities or block changes; at most 6 effect packets per move, 24 particles per call, 12 foes per move; the Beast Fang does one box query per tick for 44 ticks; client one mesh draw per boss.
- Honest caveats: not compiled before CI and not seen in a game; canon from memory (wikis unreachable); the head looks a little cluttered in the three-quarter render; balance untried; no trophy item.

## [4.42.0] — 18 vassal weapon forms made in Blender (katana, mirror, instrument, projectile)
- NEW: Blender-made 3D models with their own skin and glow skin for the forms of four vassal weapon families: the Katana (White Tiger, Soul Eater, Siderite, Sakura Stone), the Mirror shield (White Tiger Clone, Hetsu Kagami, Yata, Envious Glass, Green-Eyed, Mirror of Envy), the Instrument (Guitar, Humming Fairy Lyre, Grilled Fish Horn, Instrument Zero) and the Projectile dagger (Kunai, Chakram, Hatchet, Over Custom Arsenal). Each is at most 5000 quad lines and its skins at most 350 KB. Registered in the weapon class table, grip table and Better Combat inventory.
- KEPT: the old models, skins and icons of every form; the forms fall back to them wherever no new mesh exists.
- Cost: no packets; each model is within the existing per-weapon quad budget and the far LOD rules.
- Honest caveats: seen only in software preview and contact sheets, never in a game; several skins were squeezed to 16-24 colours to fit the size cap; weakest forms: White Tiger Katana (faint stripes), White Tiger Clone Mirror (plain face), Over Custom Arsenal (detached charm), Hatchet (flat head); no wiki was fetched, so designs follow the form names and notes, not canon pages.

## [4.41.0] — Djinn designs no longer duplicated, ranks now use the relic grades
Owner request: find Djinn with copied designs and rework them, make each match its concept, and make rankings use the existing relic ranks and stars.
- FOUND: 9 light-bust pairs were the same picture, all 36 dark busts were one black figure with a different gem, tiny Vepar was a near copy of tiny Vinea and tiny Barbatos of tiny Zagan. Focalor (Wind) had a water Extreme damage concept.
- NEW (client setting `djinnLook.djinnLookClassic` in `nusmp/nusmp-djinn-look-client.toml`, default off; on brings the old look back): 43 new busts (own headgear, element mantle and glyph), new tiny Vepar and Barbatos, a repeatable audit `tools/djinn/design_audit.py` (0 duplicates, 0 concept findings; 8 findings accepted with reasons in docs/djinn_design_audit.md).
- REPLACED: the bust the Lesser Summon draws, tiny Vepar and Barbatos, and Focalor's Extreme concept (now wind).
- NEW (client setting `rankDisplay.rankDisplayClassic` in `nusmp/nusmp-rank-display-client.toml`; on restores the old text): the rank line of items, the Beast Will Core and panel, the Devil and Saiyan panels, the Magic Knight block, loot gear and Soul Forge aptitudes, and Mana Core tooltips now show the relic card line (stars, grade name and place in the grade colour) through a `legacy` mapping in `rankings.json`. Left on their own scales on purpose, with reasons in docs/rank_audit.md.
- KEPT: every old bust, tiny model, texture, mesh, animation, enum, save, packet and lang key; the Djinn rank order.
- Cost: no tick work, packet or server state; a card is built when a tooltip opens or a panel rebuilds.
- Caveats: not seen in a game (software renders only); the Devil, Saiyan and Beast Will panels grow one line, layout unseen; Blender not used (Python generators); the Java was not compiled before CI. Decisions for you: should the two chat lines also show the card; should Mana Core letters get eight separate grades (SS is kept at God).

## [4.40.2] — Build fix: the Berserk shape test no longer requires its shape to be the last
- FIXED (test only): after the solid 3D weapon parts were added behind the Berserk effect shape, one Berserk test still demanded `SIN_WEAPON;` be the final entry. It now accepts later shapes. No game behaviour changes. Builds 4.39.0 and 4.40.x failed on this test; the 4.38.0 jar built and only its release step failed.

## [4.40.1] — Free offline voice tool for boss lines
- NEW (tooling only, nothing in the jar changes): `tools/audio/offline_voice.py` and `offline_voice_profiles.json` make boss voice lines with the free Kokoro model (Piper as fallback) instead of ElevenLabs, with a profile per boss (goku, sinbad, kakashi, dark_lord). It converts to the same Ogg and sounds.json conventions as the Shishou voice. KEPT: the Shishou recordings and its converter.
- Caveat: sample clips were made but not yet listened to; no real boss line has been generated yet.

## [4.40.0] — A boss realm for Goku and Sinbad (and the "they keep dying" hardening)
Owner request: a cool custom place to fight Sinbad, Goku and the other non-dungeon bosses, and fix them dying as if they were dungeon bosses.
- NEW (server setting file `nusmp/nusmp-boss-realm-server.toml`, section `bossRealm`; `enabled = false` restores the old behaviour): two realm arenas in the existing arena dimension, a palm island in a prismarine sea for Sinbad and a quartz tournament ring in a terracotta wasteland for Goku. The spawn egg and the summon commands carry the party (you plus nearby players, cap and radius in the config) into the boss's own arena; a fight waits 20 s (not 2 s) when the party is away, a boss that falls out of the world is put back, a fight that nobody ends stops after 30 minutes, and people still inside are carried home 45 s after the arena rests. Self-test prefix `boss.realm`.
- FOUND: Goku and Sinbad are not dungeon bosses in the code (no floor, no spawner, no scaler, no despawn path). No single kill path was found; the likely causes were the story-arena referee giving up after 2 s with nobody inside, falling out of the void arena, and the open-world reset. The realm closes all of them. This is hardening, not a proven single fix (docs/boss_realm.md).
- REPLACED (only while the realm is on): the egg, `/multiverse arc summon`, and the Goku and Sinbad spawn commands without a position now open the realm instead of spawning in place; an explicit position still spawns in place.
- KEPT: every story arena, the dimension, builder, referee and Return Book, the Final Hour, all dungeon bosses, both bosses' configs and gates.
- Cost: one pass per second that exits at once when idle; a door does one box look and at most 16 teleports; no new packets. Honest caveats: the arenas were never looked at in a game; the NeoForge-facing code was not compiled before CI.

## [4.39.0] — Spear tips and bow arrows are solid 3D, not flat
Owner request: make the parts that should be 3D (the tip of the spear, the arrows of the bow) really 3D.
- FIXED (client setting `heroSolidParts` in `nusmp/nusmp-flatprops-client.toml`, default on; `false` restores the old look exactly): an audit found 85 flat or paper-thin parts (`tools/heroweapon/flat_parts_audit.py`), now 0. The in-hand spear heads, the harpoon barbs and the 33 Legendary Bow pull meshes were rebuilt with real thickness, and the flying arrow of light and flying spear tip (11 plus 6 server call sites, plus the hero thrust) are solid models on a glow trail instead of a glow streak.
- NEW: shapes `HERO_ARROW` and `HERO_SPEAR` with `HeroProjectileLayer`, the pure `HeroSolid`, self-test `visual.hero_solid`, docs/heroweapon/flat_parts.md with before/after previews.
- REPLACED: 44 weapon meshes (the originals are kept in `weapon_meshes/flat_parts_old/` and used when the setting is off); the effect shape of the bow and spear call sites (same single packet).
- KEPT: scythe blades (thin by design), the harpoon lightning throw, all textures and gameplay. Hand positions are unchanged (30 bow meshes pinned to their old grip point).
- Cost: no new packet or entity. Client at most 48 quads per solid model, at most 16 models per frame, none beyond 40 blocks.
- Honest caveats: NOT made in Blender (no Blender here; a script thickened the meshes), so rule 14 is still open for these 44 meshes; nothing seen in a game; the Java was not compiled before CI.

## [4.38.0] — The other five Berserk weapons get more abilities and their own effects
Owner request: fix the weapon effects and give the Berserk weapons more abilities, like the first one.
- NEW: each of the five other sin weapons has 2 extra techniques and 1 passive, added as Lord-skill modes 3 and 4 (the old modes keep their order). Sloth Axe: Stillness, Crushing Gravity, Sinking Weight. Envy Gunblade: Green Eyes, Stolen Life, Glaring Eyes. Vanity Spear: Reflected Thrust, Narcissus, Vain Shine. Chakrams: Thrown Rings, Binding Embrace, Hungry Rings. Seifort Holy Sword: Purge, Holy Ground, Smiting Light.
- NEW: a themed effect per weapon and per technique (new shape `SIN_WEAPON`, one client layer), a small matching flash on a plain hit, and a thread from the victim to you when Envy's Covet steals.
- REPLACED (settings: server `abilities` and `themedVfx` in `nusmp/nusmp-sinweapons-server.toml`, client `sinweapons.classicVfx`; turning them off restores the old behaviour): the old puff effect, which could send up to 30 packets per use, is now at most 6.
- KEPT: every old technique, cooldown, plain-hit rule, Covet, the twin off-hand blow, Manifest/Store and every old lang key.
- Cost: per use one box query (at most 24 seen, 8 hit), no spawned entities, at most 6 effect packets through the perf budget; client at most 400 vertices per effect. Docs: docs/sin_weapons_abilities.md.
- Honest caveats: not played or seen in a game (look checked in the headless preview only); technique names and numbers are first guesses, not canon; the Java was not compiled before CI.

## [4.37.2] — The Holy Calling Gem is a dungeon drop only
- REPLACED: crafting the Calling Gem is switched off (the recipe file stays with a `neoforge:false` condition; a data pack copy without that line brings it back). KEPT: the Gem Fragment and every Vassal Seal recipe, and how the gem works.
- NEW: 10% chance of one Calling Gem in each Dungeon Relic Vault chest.
- Cost: data only. Caveat: not played; the vault's spawn rate was not measured, raise the chance in `loot_table/chests/dungeon_relic_vault.json` if the gem is too rare. Docs: docs/heroweapon/gem.md.

## [4.37.1] — Hero and vassal weapons no longer start at about 10 000 damage
- FIXED (server setting `levelRamp` in `nusmp/nusmp-power-server.toml`, default on; `false` restores the old numbers exactly): the x25 (x37.5 Legendary) power raise was full from the first blow, stacked on the x4 hero buff and the x2 anime factor. It now starts at 5% of its extra (`levelStartShare`) and grows in a straight line to full at weapon level 100. A level-0 Vassal Scythe blow is about 140 (was about 1 600); a maxed weapon is unchanged. See docs/power_level_ramp.md.
- KEPT: every other factor, the PvP hit cap and the boss caps.
- Cost: one level lookup in the existing damage hook. Honest caveat: not played; the new unit test was not run locally, CI runs it.

## [4.37.0] — Hellblaze, The Demon Sin is now a katana
Owner request: rework the sword into a katana with a sheath in the other hand, black and dark red, with a purplish tone on every hit.
- REPLACED (client setting `visual.hellblazeKatana` in `nusmp/nusmp-visual-upgrade-god-client.toml`, default on; `false` restores the old broadsword exactly): the in-hand model is now a black and dark-red katana made in Blender (1190 quad lines, 223 for the far LOD), same hand spot and length as the old sword.
- NEW: a sheath (saya, 496 quad lines) drawn in the off hand in first and third person while that hand is empty; a purple tone that washes over the blade for 10 ticks on every hit you land; a Better Combat profile `hellblaze_katana` (katana swings, +0.25 reach).
- REPLACED: the item description now says katana (lang line only).
- KEPT: the old broadsword meshes, skins, LOD and inventory icon, the damage row, the class, the engravings (elemental boost 3, severance, ruination, energy steal).
- Cost: no packets. Katana at most 1190 quad lines (LOD past 12 blocks, glow off past 24); sheath capped at 600 quad lines, only within 32 blocks; the hit watcher does one box query (reach 5) per wielder within 48 blocks, only during a 12-tick swing window, at most 8 slots, cleared on leaving the world.
- Honest caveats: only seen in Blender renders, not in a game; sheath angles are computed, not tuned by eye; a hit on a target with hurt immunity may not flash purple.

## [4.36.2] — Shields no longer cover the screen in first person
- FIXED (looks only): the mod's shield models were fitted into a 1.3-block-wide box and vanilla's first-person display scales them by 1.25, so they filled the screen. In first person they are now fitted into vanilla's plate width (0.75 blocks), so they sit and raise like a vanilla shield. Third person, the ground, item frames and the inventory icon are unchanged; the display numbers were already vanilla's. Client kill switch `-Danime_multiverse.shieldFirstPerson=old` restores the old size. See docs/visual_upgrade/shield_fix.md.
- Cost: one extra 4-number fit per shield mesh at load, nothing per frame.
- Honest caveats: not seen in a game; the winged shield is smaller in first person than before; if a shield still feels wrong the cause may be its own model json, tell me which one.

## [4.36.1] — Build fix: the guard spark is on the particle allow-list
- FIXED (no gameplay change): `FxSourceScanTest` failed the 4.36.0 build because the guard-block spark used a vanilla particle without the repo's `fx-allow` reason. The line now carries it (4 sparks, at most once per 8 ticks per boss, nearby players only). Everything from 4.36.0 ships in the first green build.

## [4.36.0] — Boss reference study: reactive guard and attack timing
From the Leon boss study (docs/boss_reference_leon.md), fixes #4 and #2. Both have a server setting (`[bossCombat]` in `nusmp/nusmp-boss-rules-server.toml`) that restores today's behaviour exactly.
- NEW (setting `reactiveGuard`, default on; `guardBlockChance` 0.70, `guardDodgeChance` 0.30): Meliodas, Ban, Heath Grice, Vetto, Mars and Udaeus block (12-tick window, 40-tick cooldown, 25% of the hit gets through, one counter swing) or dodge (8 invulnerable ticks, 60-tick cooldown). Off while the boss is exposed, casting, recovering, transforming or refilling, and for armour-bypassing damage. A foe hitting every tick still lands at least 64% of its damage.
- NEW (setting `attackTimeline`, default on): nine bosses (Meliodas, Ban, Escanor, Heath, Vetto, Mars, Udaeus, Minotaur, Black Goliath) swing on a timeline: damage lands on the hit tick (a second tick for cross combos) and the client arm raise is stretched to end on it. Damage per second is unchanged.
- REPLACED (behind the setting, those nine bosses only): the instant melee and the fixed 0.2 s arm lead. KEPT: the old paths, power curve, DPS budget, no-regen rules, every move, clip and model.
- Cost: two integer compares per boss per tick, O(1) per hit, at most one sound and one particle packet per 8 ticks plus one synced-data packet per swing, nearby players only. Details in docs/boss_leon_combat.md.
- Honest caveats: nothing played; not compiled locally against Minecraft (CI is the first compile); the block/dodge feel, the stretched arm raise on each model and the stacking with Meliodas's Full Counter, Mars's armour and Ban's immortality were only read, not exercised; the second hit of a cross combo has no pose of its own (needs the clips of study fix #3).

## [4.35.0] — Boss reference study: Black Clover x3 counts, party scaling, data-pack boss numbers
From the Leon boss study (docs/boss_reference_leon.md), fixes #1, #5 and #9. All three have a server setting that restores today's behaviour.
- CHANGED (setting `bosses.dpsCapUsesBaseHealth`, default on): the per-second damage cap of a Black Clover x3 boss is now a share of its base health, so the x3 lengthens the shortest possible kill from about 17 s to about 50 s.
- NEW (setting `bossRules.partyScaling`, default on): every boss of the Zogratis framework scales at fight start by party size: health x0.70 / 1.00 / 1.15 / 1.30 and damage x0.80 / 1.00 / 1.06 / 1.12 for 1 / 2 / 3 / 4+ fighters within 100 blocks, with one combined cap (at most x8 health, x5 damage with the x3 and the floor scale). Lucius and the Tier List bosses are not double-scaled. Not covered: Labyrinth Guardians, Decennial bosses, Floor Warden, Zagred.
- NEW (setting `bossRules.bossData`, default on): boss health, attack, speed, armor and move-cooldown scale can be overridden by data-pack files at `data/anime_multiverse/arc_bosses/<id>.json` (format in docs/boss_data_files.md). No file ships, so nothing changes until one is added.
- REPLACED: nothing removed. KEPT: Lucius's scaling, the 50% one-hit cap, floor scaling, every Java boss number.
- Cost: no per-tick work, no packets; one pass over the fighters at fight start.
- Honest caveats: nothing played; the 50 s minimum kill and the solo x0.70 are not tuned in a game; some boss moves that call `hurt` directly are not damage-scaled by party size; `/reload` does not change bosses already in the world.

## [4.34.1] — Build fix: the skill-icon test knows the weapon-skill icons
- FIXED (no gameplay change): `SkillIconsV3Test` failed the 4.33.0 and 4.34.0 builds because the 12 new weapon-skill icons (`ws_*`) are not part of the 121 repainted icons. The test now skips the `ws_` icons, which are drawn by their own tool. Everything from 4.33.0 and 4.34.0 ships in the first green build; neither got a build of its own.

## [4.34.0] — Belial scythe and bone set remade in Blender
- REPLACED (models only): the Belial scythe mesh (4778 quads, apparent length 2.52, scutes, cracks, teal fuller, eight-pointed gold-teal star on the blade, deeper emblem ring with a teal dragon eye, cloth tassels) and its skin and glow textures; the 23 bone-set pieces re-baked (set total 6358 of the 6400-quad budget, atlas about 341 KB).
- NEW: two extra bone-set pieces `arm2_l` and `arm2_r` (the second pair of arms, 118 and 117 quads), appended after the old pieces. They have no client anchor yet, so nothing draws them in game yet.
- KEPT: every old piece name, the scythe's id, sprite icon, grip and Better Combat file.
- Made in Blender: yes (`tools/blender/belial_bone.py`, `belial_scythe.py`). Docs and previews: docs/belial/models.md.
- Cost: no new entity, packet or tick work; the bone set stays inside the existing quad budget.
- Honest caveats: not seen in a game; the skull is still faceted close up and the 96-colour atlas is blocky; the Gradle bone-budget test was not run locally.

## [4.33.0] — Sinbad boss, Weapon Tracker, engravings locked to their weapon
- NEW: Sinbad boss (Magi saga, ally tier): 17 moves, one Djinn at a time, a seven-step finale; `/multiverse sinbad_boss spawn|status|clear`; server config `nusmp/nusmp-sinbad-boss-server.toml` (`enabled`, `globalCap` 2). Uses the default body (no model or texture yet); Furfur, the Crocell moves and the finale are invented, not canon. See docs/sinbad_boss.md.
- NEW: Weapon Tracker: a screen (`/multiverse weapons`, or the unbound key "Open the Weapon Tracker") that lists the 21 hero weapons as Free, Taken, Yours or Shared with a holder name (setting `trackerShowNames`), filters, and a refresh every 10 s while open. Answers at most once per 2 s per player (a reply is at most 613 bytes, to that player only). See docs/weapon_tracker.md.
- NEW: engravings are locked to their weapon (server setting `engravingLock`, default on): the grindstone and the anvil refuse an engraved weapon (nothing is stripped, nothing is moved onto another item or a book), and a stripped engraving of the mod's weapon or franchise engravings is put back within a second. Off restores the old behaviour. See docs/engraving_lock.md.
- FIXED: crash "Not building!" in `WeaponUpgrade.emitQuads` (owner's crash report, 4.25.0): a held upgraded weapon with orbiting glow parts wrote into a draw buffer that the glow buffer request had already ended; the buffer is now fetched per use (test `WeaponUpgradeBufferScanTest`). Other drawers were read for the same pattern and use their buffer before asking for the next.
- NEW: weapon skills (setting `weaponSkills`, default on): the Vassal weapons, Djinn equips and Beast Wills each get one wheel skill (`ws_*`) whose modes replace many keybinds (Technique 1/2/3, Summon / Put Away, Change Form; Lesser Summon, Half / Full Equip, Extreme Magic, Step Down, Dismiss, Draw Rukh; Acquire, Integrate, Ability 1/2, Swap Will). Admin `/multiverse weaponskill give|take|sync|list`. Existing owners get a one-time chat line at login. Seven Star and Holy weapons are not covered. See docs/weapon_skills.md.
- NEW: Vassal weapons can be enchanted (table, anvil, books; Sharpness, Smite, Bane, Knockback, Fire Aspect, Looting, Sweeping). See docs/vassal_enchanting.md.
- REPLACED: nothing. KEPT: every table, marker and engraving; `/multiverse hero list` and the register.
- Honest caveats: nothing seen in a game or at a real anvil; Java first compiled by CI; the repair use of the grindstone is also blocked for engraved weapons.

## [4.32.0] — Fenrir Will reworked as the SS-class Hel-Hound (canon layer)
- REPLACED (canon layer only, the default `canonRework` setting): the Fenrir Will is now an SS-class will with the affinity "Spatium / Soul / Ice", from the owner's design document (a Hel-Hound Fenrir). Acquire: Soul-Tether Perception (glow on nearby foes) and Jotunn-Hound Lunge (a lunge from behind), plus tougher stats. Integrate: Realm Tear (a short teleport along the ground) and Fang of the Void (a heavy bite that heals, the closest existing mechanic; it does not skip armour). The first form opens at 20% assimilation and the second at 70% mastery, like the Dragon will.
- KEPT: the remade and classic Fenrir (`canonRework` false or `classicWills` true brings them back), the id, name, keywords, drop chance, EP need, spirit look and tint, and every other will.
- Gameplay changes to know: only SS-rank beasts drop this will now (S-rank wolves no longer do), and the day caps are the Dragon's 15 percent because a legendary will must keep them low. The Fenrir creative core is rank SS.
- NOT built: Phase 3 (Unbound Assimilation), Helheim's Frost, the Pack Guardian's Roar, rift projectile redirect and ally evacuation, the Garm-echo berserker state (only a higher strain rate), the hearing and scent senses (text only).
- Cost: no entity is spawned; at most 6 foes glow per 20 s; Integrate about 0.21 uses per second and 0.28 pictures per second to nearby players; nothing new runs per tick.
- Honest caveats: not seen in a game; no wiki was fetched for the design (the owner's document only); the EP need (26000) and the assimilation times are far below the other SS wills, the owner may want to raise them.

## [4.31.1] — Build fix: the smoke-list test no longer pins `goku.boss` right before `scaling`
- FIXED (no gameplay change): the Goku boss smoke-list test required `goku.boss,scaling` side by side, which broke when the Berserk skill self-test `berserk.skills` was added between them. It now checks the order and the tail only. Everything from 4.30.0 (Berserk weapons built with a skill), 4.30.1 (remove/restore command) and 4.31.0 (Belial canon gameplay) ships in the first green build; none of those got a build of its own.

## [4.31.0] — Belial follows the canon: Zakera, Goldoreza dead weight, Zauto's five senses, bone-dragon grip, Zagan link
- NEW (settings in `BelialConfig`, all default on: `zakera`, `senses`, `dualDjinn`, `boneGrip`, `deadWeight`): third act Belior Zakera (memory manipulation), sprint + right-click from Half Equip. 10 blocks in Half Equip, 24 in Full, at most 6 targets. Mobs lose their target for 3-6 s, players get Nausea and Darkness (under the balance law's control cap), bosses only a short Darkness plus a little strain. A raised shield or barrier effect blocks it and the defender takes a small strain, as in canon.
- NEW: Belior Goldoreza leaves the struck foe with dead weight (Slowness I, Weakness I, no normal healing) for 18 s on a mob, 8 s on a player, +2 s in Full Equip, 20 s at most. Never on a boss.
- NEW: Belior Zauto now shows the owner's chant and devours five senses (Blindness, Nausea, Slowness II, Weakness, Mining Fatigue) for 5 s on a mob, 3 s on a player; bosses lose none.
- NEW: skeletal dragon grip in Full Equip: a melee hit grips the foe for 2 s (one victim per caster, 12 s cooldown, 16 holds server-wide, 5 s immunity after; never a boss, ally, creative/spectator player or exiled target). Particles and sound only.
- NEW (partial): Zagan link. A canon-Belial owner can be lent Zagan through `/multiverse djinn share|accept|leave`; while linked, looking straight down and right-clicking with the scythe casts Zagan's first act (Bloom Heal) at 85% power. Zagan's second act, Extreme Magic and a second vessel at once are not built (one Djinn state per player).
- REPLACED (text only, ids kept): act `spirit_sever` is shown as "Belior Goldoreza"; "Goldorezza" spelling fixed on the scythe items; the Extreme blurb mentions the roar and five senses.
- KEPT: both old acts, the exile, every other weapon.
- Cost: no new entities or packets; grips capped at 16, one tick check per held victim; effects use vanilla potion effects with fixed durations.
- Honest caveats: not seen in a game; CI is the first compile. Numbers other than the owner's (10/24 blocks, 2 s grip, 10 s floor) are design values. Heal block depends on `LivingHealEvent`. Model, wings, extra arms and dungeon are not part of this release.

## [4.30.1] — A way to remove the Berserk weapon skills
- NEW: `/multiverse sin remove <sloth|envy|vanity|chakrams|holy|all> [player]` takes that Berserk weapon skill away (the skill is forgotten and the bound weapons you carry are unbound, so it is not granted again), and `/multiverse sin restore <...> [player]` allows it again (the next weapon you carry binds it as before). Without a player it acts on yourself; naming another player needs permission level 2.
- KEPT: nothing is deleted. The weapons stay in the inventory as plain melee weapons; only the skill and the binding go. Removal is per player, saved on the player, and works on a dedicated server.
- Cost: one command, no packets, no scan beyond the existing one-per-second check (which now skips removed skills). Test: `SinSkillSourceScanTest` updated.
- Honest caveats: not seen in a game; the Java is compiled first by CI.

## [4.30.0] — Berserk of Gluttony weapons are built with a skill, like the Black Sword Greed
- NEW (server setting `soulBound` in `nusmp/nusmp-sinweapons-server.toml`, default on): each Weapon of Mortal Sin now has its own Ultimate skill (Lord class): Black Axe of Sloth = Lord of Slothful Weight, Black Gunblade of Envy = Lord of Green-Eyed Envy, Black Spear of Vanity = Lord of Empty Vanity, Black Chakrams = Lord of the Twin Rings (placeholder name), Seifort Holy Sword = Seifort's Holy Judgement. The skill names are the mod's design, not canon.
- NEW: the first player who carries an unbound weapon binds it (owner stored in the item) and learns its skill for good. Skill modes (cycled with the mode key): Technique (the weapon's right-click technique, same cooldown and caps) and Manifest / Store (store the held bound weapon back into the skill, or forge a fresh bound one into the hand or inventory, at least 100 ticks apart).
- KEPT: the five items, models, engravings, Better Combat files and the right-click techniques. A weapon bound to someone else still works as a plain melee weapon, but its technique needs the owner (`soulBound` false = anyone, as before). Nothing is deleted from anyone's inventory.
- Cost: one scan per player per second over at most 41 inventory slots, no world scan; no new packets beyond the skill system's own sync; self-test `berserk.skills`.
- Honest caveats: not seen in a game, and the Java was only compiled by CI. A stored bound weapon in a chest does not block a second forge; a forged weapon starts without wear or hand-added enchantments; the five skill icons are simple script art.

## [4.29.2] — Fixes: hero-form geo names (startup errors), Grimoire page scroll no longer casts
- FIXED: the Beast Will / Noelle-style form pieces asked for model files with capital letters (`..._arm_legR.geo.json`, `armL`, `legL`, ...), which Minecraft refuses as invalid resource paths. That logged "Invalid path" and GeckoLib "Couldn't load ..." plus `.geo.json_condition.json` errors for every piece, and could stall startup in big modpacks. The model path is now always lowercase (the files already were), in `GeoSpec`, so every piece of every form loads.
- FIXED: scrolling to another Grimoire page while the skill key is held no longer casts that page when the key is let go. The page the key went down on is remembered; a release on a different page only ends the hold.
- KEPT: everything else; a tap or hold on the same page casts exactly as before.
- Cost: none beyond one int in the skill's tag; no new packets.
- Not seen in a game: both fixes are from reading the code and the reports; the scroll fix assumes the cast comes from the key release after the wheel changed the page.

## [4.29.1] — Build fixes for the Goku boss (particles, doc)
- FIXED (no gameplay change): the Goku boss' vanilla particles now go through the mod's particle themes (the particle source scan refused the raw ones) and its doc names its worst case as its own test requires. Everything from 4.26.0 (sword forms), 4.27.0 (bow and spear forms), 4.28.x (Goku boss) and 4.29.0 (shield forms) ships in this release; none of those versions got a build of its own.

## [4.29.0] — Legendary shield forms: eight real 3D models (Blender)
- NEW (made in Blender, `tools/blender/forms_legendary_shield.py`): a 3D model for each Legendary Shield form: Leaf, Orange Balloon, Egg, Zombie, Chimera Viper, Needle, Light Metal and Soul Eater (`legendary_shield__<form>` skins, 3588 to 4958 quads, 1024 px skin + glow under 345 KB each, class shield). They are skins of the shield (not items); the shield's existing behaviour and engravings apply.
- KEPT: the Slime Shield form model and every older shield mesh, texture and item. The Rage and Wrath curse forms are not done in this release.
- Cost: static geometry only; no new items, packets or server work; the jar's 3000-quad mesh detail limit trims the smallest quads of the biggest forms.
- Honest caveats: previews only, nothing seen in a game; designs come from the form names (wikis blocked); the Chimera Viper head is small seen head-on, the Soul Eater's wisps look like thin sticks, the Zombie's eyeball is mostly hidden.

## [4.28.1] — Build fixes for the sword, bow, spear and Goku boss releases
- FIXED (no gameplay change): the Better Combat inventory list now knows the new Legendary weapon form models (the 4.26.0 and 4.27.0 builds stopped at that check), and the Goku boss' attribute call uses the right method name for this game version (the 4.28.0 build did not compile). Everything from 4.26.0 to 4.28.0 ships in this release.

## [4.28.0] — Goku boss: an overpowered Goku who changes form like the anime
- NEW: the **Goku boss** (`goku_boss`, an arc boss: operator `/multiverse goku_boss spawn|status|clear`, the arc summon command and spawn egg). He fights through ten forms in canon order (Base, Super Saiyan, SSJ2, SSJ3, SSJ God, Blue, Blue Kaio-ken, Ultra Instinct Sign, Perfected UI, True UI), entering each at an HP line or on the enrage clock, with a 40-tick windup, aura, skin change and a chat line. Damage, speed and armour of each form come from the owner's SaiyanForms chart. Moves: combo, Kamehameha (telegraphed), Instant Transmission, Kaio-ken burst, Spirit Bomb (interruptible), and a capped auto-dodge from UI Sign on.
- NEW: **scales with the players' Tensura EP** (fallback Saiyan Battle Power, then a fixed preset): one scan at spawn and every 100 ticks, at most 10 players. Server settings in `nusmp/nusmp-goku-boss-server.toml` (`enabled`, `difficulty`, `healthMultiplier`, `damageMultiplier`, `epScaling`, `epWeight`, `epCap`, `perPlayerBonus`, `playerCap`, `maxHitPercent`, `uiDodgeCap`, `enrageMinutes`, `blockDamage`, `globalCap`). `enabled=false` keeps him from spawning.
- Cost: at most 2 bosses at once (hard max 4), no move spawns entities, no custom packets (the form is one synced integer), particles through the perf budget.
- KEPT: every earlier boss, the Saiyan form table and the arc system unchanged (additions only).
- Honest caveats: not compiled locally and not seen in a game; the body is the shared NPC model in five recoloured skins (no new Blender model, no per-form hair mesh yet); chat lines and vanilla sounds only; the canon power ratios in the doc are from memory (wiki was blocked); drops are magic stones, gold coins and an existing relic.

## [4.27.0] — Legendary bow and spear forms: 18 real 3D models (Blender)
- NEW (made in Blender, `tools/blender/forms_legendary_bow.py`, `forms_legendary_spear.py`): a 3D model for each Legendary **Bow** form (Hunter's, Scout's, Bind Arrow, Bird Hunting, Arrow Shower, Meteor, Frozen Rain, Eagle Piercer, Sagittarius, each with its three pull stages, 1.35 to 1.39 blocks long so the bow-size guard holds) and each Legendary **Spear** form (Hunter's, Filolial, Chaos, Meteor, Portal, Triaina, Bruenack, Clockwork, Dragon Minute Hand; class spear, about 3.4 to 3.5 blocks). Skins are 1024 px (Chaos 768 px), skin + glow under 350 KB per form. They are skins of the weapon, not items: the base weapon's Better Combat files and engravings apply.
- KEPT: every older bow and spear mesh, texture and item.
- Cost: static geometry only, no new items, packets or server work; the idle bow meshes are under 5000 quads, three bow pull meshes reach 5146, and the jar's 3000-quad mesh detail limit trims the smallest quads of the biggest ones.
- Honest caveats: previews only, nothing seen in a game; the wikis were blocked, designs come from the form names; the size audit still lists the bows as "small" for class bow because the bow-size guard caps them at 1.4 blocks; Meteor spear's point reads reddish-brown and Bruenack's flames pale; several spear skins are 40 to 56 colours (flatter than the raw bakes); Sagittarius' constellation is thin lines and its horse head small.

## [4.26.0] — Legendary sword forms: eight real 3D models (Blender)
- NEW (made in Blender, `tools/blender/forms_legendary_sword.py`): a 3D model for each Legendary Sword form: Flash Sword, Wind King Katana, Meteor Sword, Assassin Sword, Spirit Tortoise Sword, Tortoise Carapace Sword, Hundred Sword, Thunder God Sword (`legendary_sword__<form>` skins, 3551 to 4997 quads, 1024 px skin + glow under 350 KB each, class longsword). They are skins of the sword (not items): the sword's existing Better Combat file and engravings apply.
- KEPT: the Phoenix Sword form model and every older sword mesh, texture and item.
- Cost: no new items, packets or server work; one sword model draws at most 4997 quads, and the jar's fixed mesh detail limit (3000 quads, `meshQuadCap`) trims the smallest quads of the biggest forms.
- Honest caveats: previews only, nothing seen in a game; the Meteor Sword blade is still a rough column, five forms are readable but below the Genesis Demon-Slayer standard; designs come from the form names (the wikis were blocked); the grip fraction was not re-checked after the quad cuts (the grip golden was refreshed).

## [4.25.0] — Belial's white bone scythe and bone-dragon armour (3D models)
- NEW (made in Blender, `tools/blender/belial_scythe.py`, `belial_bone.py`): the real 3D **Belial scythe** (`djinn_weapon_belial_scythe`, white bone blade, teal glow, 4798 quads, 1024 px skin) replaces the flat sprite in hand; the sprite stays as the inventory icon. Grip class scythe (Better Combat files from 4.24.0 apply).
- NEW (Blender): the **bone-dragon set** `djinn/belial_bone/` (23 pieces: skull helm, horns, crest, ribcage chest, pauldrons, bat wings, bone tail, backdrop, mantle, weapon; 6012 quads, 64-colour 1024 px skin). New set kind BONE in the Djinn loader: it is tried first for Belial only while the canon Belial is on (`belialCanon`); with it off, or if the files are missing, the old unique/dark/base looks draw exactly as before.
- REPLACED (look only, roster row `BELIAL_BONE`): 3 bone-tail segments, backdrop stands still. KEPT: the old `belial`, `u_belial` and `d_belial` sets and skins untouched.
- Cost: one player in Full Equip draws at most 6282 quads at close range (test `DjinnBoneSetTest`, budget 6400); beyond the detail distance the crest, ears and tail are skipped; no new packets, no server work.
- Honest caveats: not seen in a game; the skull and spine are lower-poly than the Genesis Demon-Slayer standard and the skin palette is coarse; the reference images were not fetchable, the look follows the owner's two pictures by description.

## [4.24.0] — Belial reworked: the white spirit-cutting scythe Djinn (game rules; 3D model still to come)
- REPLACED (server setting `belialCanon` in `nusmp/nusmp-belial-server.toml`, default on; off restores the old fire greatsword Belial exactly): the Djinn **Belial** is no longer a fire greatsword. His weapon is a **scythe** (new items `djinn_weapon_belial_scythe` and `_dark`; the old `djinn_weapon_belial` ones stay registered). Source of the design: the owner's notes (the wikis could not be fetched).
- NEW: act **Spirit Sever**: a wide scythe arc whose hit (damage type `anime_multiverse:spirit_sever`) ignores armour and durability, enchantment protection, shields, resistance, invulnerability frames and the nullifications/negations the mod knows; bounded: 8% of max health plus a base value, capped per hit and per second; bosses take at most 3% per hit and 6% per second.
- NEW: act **Exile** (setting `exile`, default on): up to 3 victims are cut loose from the fight for a few seconds (no AI, no collision, not targetable, frozen in place), then return where they were. No real dimension travel. Bosses cannot be exiled (they take the sever instead); players are not exiled near a boss fight.
- NEW: Extreme Magic **Belior Zauto** (name from the owner's notes) for the canon Belial; the old Extreme stays in the data. Better Combat files (scythe profile, two-handed) and engravings for the new weapon; lore strings; roster row `BELIAL_BONE` (white bone and teal glow, bat wings).
- KEPT: every old Belial item, mesh, act id, enum entry and save id. Cost: one sever or exile per swing; exile state is per victim with a hard cap and is cleaned up on logout, death, dimension change and server stop; no new packets.
- Not done: the **3D scythe and the bone-dragon body parts** (Blender, in progress): until they land the scythe shows as a flat 16x16 item sprite, which does not meet the Blender-model rule; the white body look is not hooked in yet (the Djinn model loader keys by Djinn id, so it needs a small loader change). The code was written without being compiled or played; a sever bypasses the Totem of Undying.

## [4.23.1] — Build fix: form models are not items
- FIXED (no gameplay change): the shield list test and the two Better Combat tests counted the new hero weapon form models (ids with `__`, e.g. `legendary_shield__slime_shield`) as items; they are skins of the base item, so the tests and the Better Combat inventory now skip them (the base item's Better Combat file applies). 4.23.0 (Unique Guardian) was not released because of this; its content is in 4.23.1.
- Cost: unchanged.

## [4.23.0] — Unique Guardian: a destroyed 1-of-1 goes back into the loot pool; hero weapon form models (engine + first three)
- NEW (server settings in `nusmp/nusmp-unique-server.toml`: `enabled`, `graceSeconds` 300, `absenceDays` 21): the **Unique Guardian**. It watches the one copy of each 1-of-1 (Black Sword Greed, Shishou, the Charter grimoires, the Dragon Balls, the unique relics and the six Infinity Stones; the four Holy Weapons only in the "holder never returns" case). When the copy is confirmed lost (void, lava, fire, explosion, despawn, deleted, container destroyed, or not seen anywhere for the grace time) the owning system's "already exists / already dropped" flag is reset, so the item comes back through its normal source (boss drop, daily roll, command, Order) and the old copy is retired (it dissolves if it turns up). Nothing is put into an inventory. Theft or another holder is not loss. Dropped 1-of-1s are invulnerable, never despawn and are rescued from the void. Operators: `/multiverse unique list | status <id> | release <id>`. At most 3 returns per unique per hour.
- NEW (client setting `formModels`, on by default): every hero weapon form can have its own 3D model (`<weapon>__<form>`; bows also `_pull1..3`); the game side (component, renderer, setting, tests) is in. Models made in Blender with a new quality kit: Phoenix Sword, Slime Shield, Demon Dragon Scythe. The other forms keep their old look until their models land.
- CHANGED: the Black Sword Greed's bow is 1.39 blocks long (it was too small).
- KEPT: every old model, form, setting and save format. REPLACED: nothing.
- Cost: guardian = one inventory scan per player per second (staggered, at most about 200 stacks), a void/despawn rescue pass every 4th tick for at most 64 dropped uniques, a clock pass every second and a registry pass every minute; no packets; one log line plus one op message per return. Form models: one cached mesh per form id, drawn only for the held weapon.
- Not played: the guardian has been written and unit-tested but never seen in a game; the form models were only previewed outside the game. Copies of Charter grimoires and Dragon Balls that the guardian never saw can survive a return.

## [4.22.2] — Build fix: chakram size class
- FIXED (no gameplay change): 4.22.1 put the Black Chakrams in the dagger class, which the dagger size tests refuse; they now use the hand-held item class (0.5 to 0.9 blocks, which fits their 0.62-block mesh), with the grip golden refreshed. Their Better Combat file is unchanged.
- Cost: unchanged.

## [4.22.1] — Build fix: three more scan tests
- FIXED (no gameplay change): the Black Chakrams are a 0.62-block weapon, so they now use the dagger size class instead of the hand-axe class (which would have scaled them 1.77x at runtime; their grip golden is refreshed); the four glow textures of the new Berserk weapons had colour under fully transparent pixels and are cleaned by the safe-additive tool; the devil figure renderer's once-made `alphas` field is allowed in the draw-path scan like the layer's.
- Cost: unchanged.

## [4.22.0] — Saiyan Prodigy, Saiyan-blooded evolution, damage scale-down and rankings
- NEW (server settings in `nusmp/nusmp-saiyan-prodigy-server.toml`; master switch `prodigy.prodigyHub`): the **Saiyan Prodigy**, one intrinsic skill with 18 modes that holds every Saiyan ability (Ki Blast, Barrage, Flight, Senses, Barrier, Deflection, Energy Transfer, Ki Wave, Form, Art, Dragon Fist, Kamehameha, Rock-Scissors-Paper, Instant Transmission, Spirit Bomb, Meteor Combination, God Bind, Style). Art mode performs the Dragon Ball rework techniques and the active moves of the 15 Dragon Ball characters, so the old Dragon Ball skills now have a use. Reusable multi-mode helper (`skill/modes`) for other skills; the keybind plan is in `docs/keybind_consolidation.md`. Docs: `docs/saiyan_prodigy.md`.
- NEW (setting `blood.bloodEvolution`): the **Saiyan (Saiyan-blooded)** race evolution of Human, offered in Tensura's evolution screen through an optional mixin: existence points, worthy kills and surviving near death (all settings). Gives the Prodigy, and slight transient buffs (+4 max health, +3 % attack, +0.5 % Ki regen per second; no hunger effect). Commands `/saiyan prodigy`, `/saiyan blood`.
- NEW (server file `nusmp/nusmp-damage-server.toml`; `scaleDownEnabled`): **damage scale-down**. Nothing from the mod hits harder than 10,000 per hit (`globalHitCap`), except the apex weapon (Elsdocia by default, `apexWeaponId`) at 15,000. Djinn weapons and Djinn Extreme Magic land between 4,000 (rank 36) and 8,000 (rank 1). The last word on a hit is a ceiling after every old multiplier; hard maximum 15,000 in code.
- NEW: **rankings** for everything (`rankings.json`, a "Rank" tooltip line): the 36 Djinn ranked like the relics (1-3 Genesis, 4-12 God, 13-24 Legend, 25-36 Unique), 17 Genesis weapons placed, the rest by rules. Djinn Extreme Magic now hits with its Djinn's own element and damage type (new `djinn_*` damage types, no hunger drain; `extremeElementTypes`).
- REPLACED (all behind their switches; off restores the old behaviour): the Saiyan having no intrinsic skill or evolution; separate keys as the intended way to play (the keys still work); the old per-hit numbers above the new ceilings.
- KEPT: every Dragon Ball skill id and Ki skill, every Saiyan key and packet, the old damage formulas (only a ceiling is added), the old Djinn affinities.
- Cost: a Prodigy press does one old op plus at most a 128-entry art list; once a second per Saiyan, three flag compares; damage ceiling is a few `instanceof` checks and at most three registry lookups per damage event; no packets, entities or world scans added.
- Not seen in a game; Java compiled only by CI for the damage part. Djinn order for ranks 9-36 is a judgement (the wiki was blocked); "Escadosa" is read as Elsdocia. Buff and deed numbers are guesses.

## [4.21.1] — Build fix: scan tests
- FIXED (no gameplay change): the build had been red since 4.19.0 on four source-scan tests, so none of 4.19.0 to 4.21.0 passed CI as a whole. The npc-table order test now accepts the devil table after it (the npc table stays appended near the end, add-only); the devil layer's per-rig `alpha` array (made once with the rig, never per frame) is allowed in the draw-path scan like `asm`; the three Dragon Ball ritual particle calls (a 3-mote halo every 6 ticks on the one dragon, one 40-mote and one 30-mote burst per ritual) carry an `fx-allow` reason.
- Cost: unchanged.

## [4.21.0] — Berserk of Gluttony weapons, real gauntlets, dual blades
- NEW (server settings in `nusmp/nusmp-sinweapons-server.toml`: `techniques`, `covet`, `damagePercent`): five more Weapons of Mortal Sin of Berserk of Gluttony, names from the English fandom wiki (the abilities and numbers are the mod's design: the wiki gives names only): Black Axe of Sloth (Dead Weight slows foes within 6 blocks), Black Gunblade of Envy (Green-Eyed Shot, hitscan; Covet lends you one stolen beneficial effect for up to 10 s), Black Spear of Vanity (Vain Thrust, an 8-block line), Black Chakrams (a twin weapon, one ring per hand; the name is a placeholder, the wiki's text did not give its sin) and the Seifort Holy Sword (Grand Cross, extra against the undead). 3D meshes with glow, Tensura engravings, Better Combat files, old-style sprites as inventory icons. Creative tab / `/give` only, like the Black Sword. All damage goes through the Balance Law.
- REPLACED (client setting `classicHands`, default off; server setting `dualStance`, default on): the Black Sword Greed's gauntlet form is now a real pair of gauntlets, one glove per hand (a mirrored left glove, drawn in first and third person), with Better Combat fist punches; the dual-blade form is now one sword in each hand with Better Combat twin blades, and an empty off hand adds a second blow (60 % of the attack value, at most once per 12 ticks, one target). `dualStance` false restores the single blow; `classicHands` true draws the old one-mesh look.
- KEPT: the old meshes and skins (`classic/` folders), item ids, the Greed forms enum and data components, the other Greed forms.
- Docs: `docs/berserk_weapons.md`; previews in `docs/berserk_weapons_previews/`. Self-tests `greed.hands` and `berserk.weapons`.
- Cost: a right click is one box query (at most 24 entities), at most 8 hits and about 20 particle packets to nearby players, plus the item's cooldown (at least 60 ticks); twin forms add one hit and one swing packet per 12 ticks per wielder; no new packet types; meshes of 376 to 1162 quads.
- Not seen in a game; the Java is compiled only by CI. Not Blender (none available): the new meshes come from the kit, the gloves and single sword are derived by script from the existing Blender meshes. The glove and off-hand placement constants are derived by maths and need tuning by eye.

## [4.20.1] — Build fix: Beast Will action guard
- FIXED: the dead-body check added to the Beast Will action handler in 4.14.2 shared a line with the packet validation and broke the source-scan test that pins that line (`BeastWillSourceScanTest`). The check now sits on its own line; behaviour is the same.
- Cost: none.

## [4.20.0] — Dragon Balls, Super Dragon Balls, Shenron and the wish system
- NEW (server settings in `nusmp/nusmp-dragonballs-server.toml`, section `dragonBalls`; `enabled` turns it all off): two ball sets, the Earth Dragon Balls (Shenron) and the stronger Super Dragon Balls (Super Shenron), 1 to 8 stars each, 16 items in all. Canon is seven balls per set: `dragonBalls.count` is 7 by default and can be set to 8 (restart, then `/multiverse dragonballs scatter earth` and `... super`). The balls are scattered far apart by a bounded server process (indestructible glowing item entities; one that falls into the void or lava returns elsewhere); a Dragon Radar item points to the nearest ball within a range. After a wish the balls turn to stone for a real-time lock (60 minutes by default; survives restarts).
- NEW: the summoning ritual: gather the whole set and say the phrase in chat (config lists `earthPhrases` and `superPhrases`; one summoning per set at a time; 5-minute timeout with a farewell; cancelled on the summoner's death, logout or dimension change). A Shenron entity appears (serpentine model, glowing red eyes, thunder, a client-side darkened sky for nearby players) and grants wishes by chat, a menu or `/dragonwish`: revive, a small capped permanent power gain, coins from the Tensura wallet, a skill (random on Earth, chosen on Super), a curated rare item, becoming a Saiyan, and for the Super dragon the Ruyi Power Pole once per player. Earth grants 1 wish, Super 2 (set `superWishes` to 1 for canon). Never granted: immortality, mass kills, world edits, destroying others' items, mind control. Every wish is logged. Admin: `/multiverse dragonballs status|scatter|unlock|lock|end`.
- KEPT: the Wave 101 relic 'Seven Dragon Balls of Shenron' and the older Dragon Ball skills; nothing replaced.
- Docs and details: `docs/dragon_balls.md`. Self-test prefix `dragonballs`.
- Cost: at most 2 Shenron entities and 16 ball items; a 5-second sweep over at most 16 rows with at most 4 item spawns into already loaded chunks; one entity query per accepted phrase (3-second per-player cooldown); one 6-byte optional packet per nearby player at session start and every 10 seconds; client: about 420 quads per dragon and one sky quad.
- Not seen in a game; the Java is compiled only by CI. The ritual phrases were entered from memory of the English and Japanese wiki pages and not fetched: the Earth Namekian phrase, `detekoi shenron` and the Super variant are unverified (they are config lists; the doc says what could not be looked up). Shenron is built with the geo generator, not Blender. Balls only exist physically where a chunk is loaded; far scatter points stay pending until someone is near. Overworld only, no hidden-structure placement. The sky darkening is a screen tint, not a real sky change.

## [4.19.0] — Contract devils on the detailed player model, Roblox-style effects
- REPLACED (client setting `bossLooks.devilPlayerModel`, default on; off = the previous figures): all 26 devils of the Devil Contract (the figure in the ritual and the form a contract gives its signer) get their own look on the same builder and quality as the Black Clover looks: painted face, layered cube hair, horns, wings, tails, bracers, mantles and glowing gems in each devil's colours. The worn form is forged in by the existing stage timing, without hair (the signer keeps their own). One look per devil; the stages decide which parts show.
- REPLACED (client setting `vfx.robloxStyle` in `nusmp/nusmp-roblox-vfx-client.toml`, default on; off = exactly the old layers): ten effects redrawn with a new toolkit (scrolling-UV swoosh ribbons, layered shockwave rings, cone and vortex meshes with scrolling textures, flip-book sprites, core-and-shell glow, tapered trails): Ki beam, Ki shockwave, Ki blast, Lightning spear, Earth spikes (now real 3D stone spikes), Anti-Magic slash, Wind tornado, Ice, Water burst and the Magic circle burst. Ten new `rbx_*` textures with exact-zero alpha edges (no square halos). Time Magic untouched.
- KEPT: every old devil mesh, horns, wings, Weg markings and ring; every old effect drawing and texture; all old textures. Not upgraded yet: Greed, Nen, devil-form effects and the other Element shapes.
- Previews: `docs/devil_looks_previews/` and `docs/vfx_roblox_previews/` (software renders and stills; motion and blending are unverified). Docs: `docs/devil_looks.md`, `docs/vfx_roblox_pass.md`.
- Cost: devils: at most 337 quads per look (limit 400) and 60 glow quads; at most 8 ritual figures (about 3,850 quads worst case) and the existing worn-form crowd budget (about 3,400 quads worst case). Effects: 585 -> 449 quads over the ten effects (23 % fewer), each under the engine's 100-quad cap; Earth spikes cost about twice the old quads. No packets, no server work.
- Not seen in a game; the Java is compiled only by CI. Not Blender (generator cubes and code-built meshes). The research for the effects was search-snippet level: YouTube could not be watched and several Roblox pages were blocked. The Dororo wiki and all Japanese wikis could not be fetched (the Hall demon is from memory).

## [4.18.0] — The Faith system is removed (owner request)
- REMOVED (on the owner's explicit request): the Faith skill, the Goddess of Faith ultimate, the 16 Faith gods (Femto, Lucifero, Luminus, Mavis, Ill Ilah, Super Saiyan God, Ra, Aqua with their Faith-of and god skills), the worship and offering system, `/faith` commands, the `faith.*` and `faithGods.*` server settings, their 16 god icons, 257 language lines, tests and docs (`docs/faith_gods.md`, `docs/faith_fix.md`). What was removed and what stayed: `docs/faith_removed.md`.
- KEPT for saves: the 18 skill ids (`faith`, `goddess_of_faith` and the 16 god ids) stay registered as inert placeholders at the end of the removed-skill list, so old worlds and players that own them still load; they are forgotten at login, have no effects, key or list entry. The `faith` and `goddess_of_faith` icons and the shared Faith/Goddess effect sigils stay (the sigils are shared effect code), as with Black Wings. Unrelated names stay: Bracelets of Faithful Friendship, the `holy` decennial bosses.
- NOTE: the `allFictionCanon` setting sat inside the removed `faithGods` settings block; it now lives at `ultimates_fiction_god.allFictionCanon` (default true). Only a server that had set it to false must set it again.
- Cost: none; less code and fewer event listeners (six removed).
- Not run in a game; the Java is compiled only by CI.

## [4.17.0] — 38 Black Clover and Midnight Sun characters on the detailed player model
- REPLACED (client setting `bossLooks.bcPlayerModel`, default on; off = the previous rendering): the looks of the Midnight Sun elves Rhya, Fana, Patolli and Rades Spirito (each with a second form) and 30 Black Clover NPCs: the Black Bulls (Asta, Yami, Noelle, Finral, Magna, Luck, Charmy, Vanessa, Gordon, Zora, Gauche, Grey, Secre, Nacht), the Magic Knight captains and members (Julius, Marx, Yuno, Mimosa, Klaus, Leopold, Fuegoleon, Mereoleona, Charlotte, Nozel, Solid, Jack the Ripper, Dorothy, William, Kahono, Kiato). Painted anime face on a 256x256 skin, layered cube hair, clothes and ornaments, glowing eyes and marks where canon has them, near-vanilla head proportion, idle sway; palettes from the English Black Clover Fandom wiki.
- KEPT: every old look, skin, atlas and model, and the old extras (glows, weapons). The Midnight Sun thralls are vanilla zombies (no look). Not covered: non-Black-Clover NPCs.
- Previews: `docs/npcs_bc_previews/` (software renders, not the game). Table, sources and cost: `docs/npcs_bc.md`.
- Cost: client only; at most 278 quads per character (budget 700) and 18 glowing quads; no packets, no server work, no shimmer.
- Not seen in a game; the Java is compiled only by CI. Not Blender: generator-built cubes. Skins are face-painter output over the old skins (six 64x64 skins upscaled 4x). Mimosa's hair follows the wiki text (vermilion-orange); the anime looks closer to pink-orange.

## [4.16.0] — Saiyan monkey tail, Hydra heads that fan out, smaller heads
- REPLACED (client settings, looks only): the Saiyan tail is now a furry brown monkey tail (gentle curve, taper, fur strands, tip tuft, idle sway; 388 quads, 157 at distance; setting `saiyan.monkeyTail`, default on; `saiyan.tailWrap` for a wrap-round-the-waist pose, `saiyan.tailAllForms`). The Hydra, Typhon and Yamata no Orochi Beast Will forms get one long neck per head on its own angle (at least 36 degrees apart, staggered roots, own jaw and bite timing); the Beast Will aura heads and the Demon Water crown got the same fan. Fenrir's head went from 2.37 x 1.98 to 1.69 x 1.66 times the player's head, and 11 other Beast Will heads (Ridge Wolf, Lion, Thunder Fang Chimera, Cu Sith, Cerberus, Minotaur, Pegasus, Sphinx, Ammit, Elderwood Guardian, Scylla and Charybdis) were fitted to at most 2.0x.
- NEW: `tools/audit/head_scale_audit.py` (896 head bones measured; no unexplained outlier above 1.6x; 25 exempt on purpose, listed with reasons) and `BeastWillHeadFitTest`, `SaiyanMonkeyTailTest`.
- KEPT: the old tail meshes and the old head models (copied as `_v2` files); `beastwill.classicHeads` (default off) restores them. Left as is: Kraken, Nidhoggr, Dragon and Kitsune (their skulls are normal; the height is horns, ears and tentacles); the Blender devil and boss meshes are only listed.
- Previews: `docs/body_parts_previews/`; numbers and the exempt list: `docs/body_parts_pass.md`.
- Cost: tail at most 472 quads per Super Saiyan 4 player under the existing 700 cap; the hydra fan is bone animation only; no packets, no server work.
- Not seen in a game; the Java is compiled only by CI. Needs an eye in game: tail clipping in sprint, the wrap pose, the Orochi neck fan (36 degrees, closest to the limit).

## [4.15.0] — Black Clover bosses, wave 2: 21 more detailed player-model looks
- REPLACED (client setting `bossLooks.bcPlayerModel`, default on; off = the previous rendering): the looks of the five Dark Disciples (base, Lucifero, Megicula, Beelzebub, Astaroth), the Devil Avatar (four forms) and the Spade arc bosses Heath Grice, Lotus Whomalt, Mars, Revchi Salik, Vetto and Morris Libardirt (with their second forms). Same quality and builder as the 4.14.0 looks: painted anime face, layered hair, horns, wings, mantles, glow gems, palettes from the English Black Clover Fandom wiki (the Dark Disciples, Devil Avatar and God of Order have no wiki page of their own: the mod's own designs).
- NEW: God of Order player-model look behind the new client setting `bossLooks.godOfOrderPlayerModel` (default off: his Blender body stays the default).
- KEPT: every old look and model, held props, capes and orbs. Not covered: the Seven Deadly Sins, Tier List and Abyssal bosses, Goliath, Charybdis, Minotaur, Udaeus (other franchises or not Black Clover).
- Previews: `docs/bosses_bc_wave2_previews/` (software renders, not the game). Details: `docs/bosses_bc_wave2.md`.
- Cost: client only; the largest look is 469 quads (limit 700), glow layer at most 34 quads; no packets, no server work.
- Not seen in a game; the Java is compiled only by CI. Not Blender: generator-built cubes; skins are generator-painted faces, not hand-painted.

## [4.14.2] — Transformations no longer bug on death
- FIXED (server setting `transformations.resetOnDeath`, default on; off = the old behaviour): a shared `TransformGuard` ends every form on death and respawn and nothing resumes. Seven bugs: the Black Form survived death and came back after respawn with its armour, +25 % attack and speed; the Devil Union, Devil Dive and Noelle aftermath flags were never cleared on death; the mode-armour and Unite flags are now also swept; render layers (auras) outlived the body so the corpse was still drawn and new viewers saw the stale effect; the Saiyan look stayed on other players' screens up to 3 s after a silent form drop; a dead body kept ticking Saiyan and Beast Will upkeep and a form key sent from the death screen was accepted. Details and per-system table: `docs/transformation_fixes.md`.
- NEW: `docs/keybind_consolidation.md` and `tools/audit/keybind_inventory.py`: an audit of the mod's 56 keybinds (21 collide with another key) and a plan to fold them into hub skills (no code changed by it).
- KEPT: every form, modifier and skill; permanent racial bonuses are never swept; the End return, dimension change, logout and login are left to each system.
- Cost: no per-tick work and no per-player map; at most one clear packet per running aura layer on death, to tracking players only.
- Not seen in a game; the Java is compiled only by CI. Unconfirmed: whether NeoForge copies the player's persistent data into the respawned body, and how ManasCore copies the skill tag (the guard ends the flag on both bodies either way).

## [4.14.1] — Build fix: Black Clover looks' fine/fx layers
- FIXED: `GeoAssetsTest` demanded a texture named after each geo file, but the Black Clover looks' `_fine` and `_fx` layers draw on the look's single atlas (named in the look's extras). The test now maps those layers to their atlas. No game files changed: the 4.14.0 looks are unchanged.
- Cost: none (test only).

## [4.14.0] — Black Clover bosses on the player model, with detailed anime looks
- REPLACED (client setting `bossLooks.bcPlayerModel` in `nusmp/nusmp-playermodel-client.toml`, default on; off = the previous rendering exactly): 14 new looks (`bc_<old id>`) for Lucius Zogratis (and his divine form and clones), Dante, Vanica and Zenon (normal and devil form each), Zagred and Zagred legacy (two forms each) and Lucifero (two forms; his Blender body returns when the setting is off). Each has a painted anime face on a 256x256 skin, layered cube hair tiers and fringe, crowns, horns, bat wings, bracers, mantles, tails and gem glow, in that boss's palette from the English Black Clover Fandom wiki. A faint shimmer (one particle every 4 ticks per boss, full detail only).
- KEPT: entity ids, hitboxes, saves and drops; the previous looks stay registered. Skipped (current look kept): the Dark Disciples, Devil Avatar, God of Order, the Midnight Sun elves, the early-arc bosses and Black Clover NPCs.
- Previews: `docs/bc_playermodels_previews/` (software renders with the old look beside the new; not the game). Sources, part counts and limits: `docs/bc_playermodels.md`.
- Cost: client only; at most 408 quads per boss (Zenon devil form) and 32 glowing quads; the fine layer is dropped beyond 24 blocks; at most 5 shimmer particles a second per boss before the particle budgets; no packets, no server work.
- Not seen in a game; the renderer Java was only compiled by CI. Not Blender: the parts are generator-built cubes and flat cards (wings are flat). The skins are the earlier HD skins with a new face and a cleared hat layer, not full repaints, so this is a clear step toward the No Index reference but not yet its hand-painted level. No reference image of the characters was fetched. Devil forms drop the old crude extras, including the floating grimoire props.

## [4.13.0] — Dungeon bosses, wave 2: Labyrinth Guardians, Decennials, 41 new sounds, particle themes
- REPLACED (settings `dungeonBosses.guardians`, `.sounds`, `.themes`, each under the master `dungeonBosses.rework`; off = the old behaviour): the Labyrinth Guardians (the nine sector bosses and the 200 Decennials) get a five-move book: Ground Slam, Lance (tracks, then locks), Rain (three marks that follow for 1 s, then lock), Wave (phase 2) and the phase-3 ultimate Verdict with a 4 s warning; phases at 50 % and 25 %. Nine kits, one per sector trait, each with its own rider (pull, knock, weaken, wither, launch, burn, slow, poison), telegraph theme, cues and chat lines. Verdict is a safe-zone sigil for blood, spatial, frost, verdant, storm and astral, and a keep-out ring for gravity, flame and shadow. All damage goes through the boss damage law and the 40 % player cap; slows through the control law.
- NEW: 41 synthesised sounds (rise, slam, chain, roar, howl, hiss, gong, charge, blast, toll, clang, spit, shimmer, crackle, step, growl), registered as `dboss.*` with subtitles, played near the boss only (at most 4 a second per boss). The wave-1 Warden and creature moves use them too; the Foundry telegraph got a wind-up whoosh and an armoured-strike slam.
- NEW: 13 particle themes (Warden, Direwolf, Basilisk, Living Armor and nine Guardian themes) and nine recoloured Warden suits, one per sector trait.
- KEPT: the old Guardian Ground Slam and Shadow Step, vanilla sounds and the seal theme behind the settings; the earlier boss waves, Slime, Goliath, Charybdis and the hub NPCs untouched.
- Previews: `docs/dungeon_bosses_previews2/` (the colourways are a real software render; the move sheet is a schematic; the spectrograms are synthesis data, not a game recording). Details: `docs/dungeon_bosses_rework2.md`.
- Cost: no entity spawned; at most one 8-player query per tick while a move runs; Guardian damage per second at most 0.34 / 0.56 / 0.76 of its attack damage (phases 1-3, tier 5); about 350 particles a second per Guardian before the budgets cut it (an estimate, not a measurement).
- Not seen or heard in a game. The Java was only compiled by CI; sounds were judged by spectrogram only (the roar and growl are the weakest). No Blender models (none available): the Guardians are recolours of the existing Warden meshes. The 200 Decennials share nine kits, not unique move sets.

## [4.12.0] — Dungeon bosses, wave 1: Floor Warden and the dungeon creatures
- REPLACED (setting `dungeonBosses.rework`, default on; off = the old fights): the Floor Warden has a new look and five moves with telegraphs: Hammer Slam, Chain Lash, Shadow Step, Seal Pulse (phase 2) and the phase-3 ultimate Key Toll; phases at 50 % and 25 %; an enrage after 150 s. Damage goes through the Balance Law and the boss DPS budget (at most about 7.5 damage a second to one player in phase 3, 11.3 enraged, and the 40 % hit cap still applies); slows go through the shared control cap. The old Ground Slam and Shadow Step stay behind the setting. Wandering Wardens use the same moves.
- NEW: Direwolf (Pounce, Pack Howl), Basilisk (Petrifying Gaze that only hurts if you look at it, Venom Spit, Tail Sweep) and Living Armor (Shield Bash, Rally Rattle below half health). Toggles `dungeonBosses.warden` and `dungeonBosses.creatures`.
- KEPT: Labyrinth Guardians and Decennial bosses (their fights are untouched), the waves 1-3 bosses (Goliath, Minotaur, Lucifero, God of Order, Charybdis Spawn), the Dungeon Slime, the Foundry mobs and the hub NPCs. The old Warden art spec is saved in `tools/arc/legacy/`.
- Previews: `docs/dungeon_bosses_previews/` (software renders of the mod's own models, not the game). Audit and ratings of every dungeon boss, creature and NPC: `docs/dungeon_bosses_audit.md`; details and costs: `docs/dungeon_bosses_rework.md`.
- Cost: no new entities; at most one 8-player query per tick during a move; Key Toll's telegraph is under about 250 particles a second per Warden before the particle budgets cut it.
- Not seen in a game; the Java was only compiled by CI. No new sounds (moves recombine vanilla and the creatures' own voice cues), and the Warden is built by the art-kit generator, not in Blender (none available here). Particles still use the old dungeon seal theme.

## [4.11.0] — Beast Wills follow their source
- The 27 Beast Wills were reworked against their sources: the wills from The Beginning After the End (dragon, shadow panther, elderwood guardian, lion) against the TBATE Fandom wiki, the TBATE-kin beasts (flame serpent, ridge wolf, wind skimmer) as relatives of a wiki beast, and the mythical beasts (Ammit, Apophis, Cerberus, Fenrir, Hydra, Jormungandr, Kitsune, Kraken, Minotaur, Nidhogg, Nue, Pegasus, Scylla and Charybdis, Sphinx, Typhon, Yamata no Orochi, Hafgufa, Cu Sith, crested boar, thunder fang chimera) against English Wikipedia. Sources and what changed per will: `docs/beastwill_canon_rework.md`.
- NEW: three ability kinds (tail sweep: up to 6 foes; thunder chain: up to 5 foes, each hop keeps 80 %; devour: one foe, heals 40 % of the damage, at most 6 health), none of which spawns anything. Every will has a distinct pair of abilities in each form. Examples: the dragon's invented breath becomes Down Force (gravity); the shadow panther gets a Hushed Wind veil and a night step; the lion's roar becomes Mane Guard; Cerberus breathes venom; Nidhogg and Scylla devour; Pegasus chains thunder.
- NEW: progression: Acquire opens at 10 / 15 / 20 % assimilation for A / S / SS beasts and Integrate asks 50 / 60 / 70 % mastery; mastery milestones at 25 / 50 / 75 / 100 % (a chat line each; cooldowns 5 / 8 / 10 % shorter from half mastery). Pulse ignition is limited to fire affinities.
- REPLACED (setting `beastWills.canonRework`, default on; off = the old `beast_will` data exactly; `classicWills` still wins): the data now comes from `data/anime_multiverse/beast_will_canon/`. Ids and save data are unchanged.
- Cost: no new entities or packets; the new kinds hit at most 6 / 5 / 1 foes per cast through the existing helpers.
- Not seen in a game; the Java was only compiled by CI and the new data folder's loader path is untested. No new models or textures (looks unchanged). Not built: the dragon's third phase, the Elderwood Guardian's mist illusions, the black-fanged wolf's fire-resistant fur. Several moves are design values where the source is silent (Kraken ink, Minotaur axe quake, Gleipnir snare, Sphinx stilled time).

## [4.10.0] — Infinity Stone slot (phase A): one stone, two new abilities, passives
- NEW: a Curios slot `infinity_stone` (one per player). It works only for a player whose BASE max EP is 1,000,000,000 or more (grade bonuses never count); under that the stone sleeps (no abilities, nothing destroyed). Any of the six existing Wave 30 stones can sit in it.
- NEW: every stone gets two slot abilities and passives, scaled by `stoneScale = 1 + log10(EP / 1e9)`, capped at 2. Space: Portal Step (blink up to 32 blocks), Spatial Fold (pull or push up to 12 mobs, never players or bosses). Mind: Psionic Lance (damage plus capped nausea), Psionic Reach (nearest minds glow with their health and EP); a mental shield against confusion, fear and nausea. Reality: Rewrite (a mob's attacks do nothing for 8 s, 3 s on a player, never a boss), False World (invisible 20 s, hunters lose you). Power: Power Surge (area damage, recoil 5 % never lethal), Infinite Might (Strength III, Resistance II, 30 s); all relic acts cost 15 % less. Time: Rewind (back about 5 s), Time Lock (boss 1 s, player 3 s, mob 5 s); cooldowns 25 % shorter, Foresight. Soul: Soul Grasp (3 s soul hold, never a kill), Soulworld (15 s healing zone, 45 % at most); a Soul anchor once per game day.
- NEW: `/multiverse stones give|status` (ops) and `/multiverse stones offer skill|pet` for the Soul Stone trial (a skill or a named pet, never EP, never a player). Equip surge and rare sentient whispers.
- NO mind control anywhere (owner decision): the Mind Stone's Dominion was dropped and Loki's Scepter will not control minds either.
- REPLACED/KEPT: the six stones, the Gauntlet, the Snap and the God of Order's one-copy ledger are the existing Wave 30 content, extended not duplicated; with `infinityStones.enabled` off they behave exactly as before. Stones return after `awayDays` (7) away and cannot rest in chests (`noContainers`).
- Settings (SERVER, `nusmp/nusmp-stones-server.toml`): `enabled`, `epGate`, `passives`, `scaleWithEp`, `awayDays`, `onDeath`, `noContainers`, `whispers`. Details and the per-ability worst-case cost: `docs/infinity_stones_phase_a.md`; canon audit: `docs/infinity_stones_proposal.md`.
- Cost: no spawns; at most 24 targets per cast, 12 moved, 64 Soulworld zones server-wide; one cached Curios read per player per second.
- Not seen in a game; the Java was only compiled by CI. No new models (existing stone models and worn glow reused; Blender models are Phase B). Portal Step fires no teleport event, so protection mods will not see it and wards are not checked; Spatial Fold never moves players or bosses; a stone in a shulker inside a chest or in a hopper is not caught by the container rule; the Soul anchor stacks with the old once-a-day resurrection.
- Phase B (not built): Infinity and Nano Gauntlet carriers, Iron Man Mark LXXXV, Ultron armour, Loki's Scepter, the reworked Snap (with the lethal Mark LXXXV option off), the synergy circuit, physical Vormir altar and stone sources, Vision, Death and Ego stones.

## [4.9.0] — The eight Faith gods follow their series
- The eight Faith god lines of 4.6.0 were realigned with the English Fandom wikis (Berserk, Black Clover, Tensura, Fairy Tail, Magi, Dragon Ball, Yu-Gi-Oh!, Konosuba). Details, sources per move, and what the wikis did not give: `docs/faith_gods.md`, section 11.
- REPLACED (setting `faithGods.canon`, default on; off = the 4.6.0 behaviour; names and descriptions stay the new text): Femto: Band of the Falcon, Eclipse, Gravity Well, Spatial Distortion, Falconia (god form "Falcon of Light"). Lucifero: Gravity Prostration, Space Warp, Half Manifestation, Crushing Fist, Heart Seizure (now "King of Devils"). Luminus: Holy Field, High Heal, Energy Drain, Sanctuary Disintegration, Memory End Requiem ("Lord of Radiance"). Mavis: Tenrou Illusion, Fairy Sphere, Fairy Law, Fairy Glitter, Fairy Heart ("Fairy Tactician"). Ill Ilah: Rukh's Guidance, Gift of Magic, Magoi Drain, Black Spot, Black Rukh. Super Saiyan God: Ritual of Six, Invisible Palm Blast, Aura of a God, Absorb and Nullify, Limitbreaker Kamehameha (red Unique, blue god form; until mastered the form tires you with Weakness, never hunger). Ra: Sphere Mode, God Blaze Cannon, Point-to-Point Transfer, Egyptian God Phoenix, Wrath of Ra. Aqua: Heal, Purification, Turn Undead, Resurrection (a heal stand-in), Sacred Exorcism.
- NEW rules: the Unique's three moves open at 0, 25 and 50 % mastery; some moves need a minimum number of worshippers; Fairy Law and Point-to-Point cost the caster life (never below one heart, never in creative); Aqua's holy moves hit undead 1.6x and everything else 0.6x; the Super Saiyan God ritual needs 5 worshippers.
- KEPT: registry ids, classes, `faith`, `goddess_of_faith`, commands and saves.
- Cost: no new packet, entity or stored state; a cast hits at most 24 foes with at most 24 velocity packets; cooldowns are 300 ticks or more.
- Not seen in a game; the Java was only compiled by CI. All numbers are design values (the wikis give none). Resurrection does not revive the dead. Lucifero's third active and second passive are unreachable until his class changes (Dragon class has 3 and 2). Mavis stays a decision for you: keep, swap for Acnologia, or drop. The Japanese wiki was not used; Tensura's "Ruler of the Dark" has no English page.

## [4.8.2] — Build fix: hunger ban and stale checks
- FIXED: Argonaut's wiki-accurate charge no longer drains the food bar and the Shinra Ignition Limit no longer applies Hunger (the mod bans both everywhere; the Ignition Limit is Weakness and Slowness only). The Shinra Grace cooldown is now 150 s so it stays "rare" next to its 12 s length.
- FIXED: two source-scan tests followed the canon passes (All Fiction's erase rule is now `canErase`; the eight 4.6.0 Faith god icons are listed as not-yet-repainted).
- Nothing else changes: the 4.7.0 content (wiki-accurate Argonaut, Shinra, All Fiction, Summoner) and the 4.8.0 content (new and animated skill icons) ship in this build.

## [4.8.1] — Build fix: the Summoner canon pass did not compile
- FIXED: the canon-name table of the Summoner (`SummonerRules.canonName`) had no case for the Fish type, so the 4.7.0 and 4.8.0 builds stopped at compile time. The Fish type now answers "no canon name" (the wiki names no fish summon) and gets its "Fish <rank>" label.
- Nothing else changes. The 4.7.0 content (wiki-accurate Argonaut, Shinra, All Fiction, Summoner) and the 4.8.0 content (new and animated skill icons) ship in this build; their details are in the entries below.

## [4.8.0] — New skill icons, animated Ultimates
- REPLACED: 121 skill icons at their same paths (37 root skills, 54 Beast Wills, 30 Dragon Ball), repainted in the house style of Tensura and Tensura No Index: class-coloured frame (Unique cyan, Extra gold, Ultimate royal gold), bevel shading, outline, glow, and one symbol per skill taken from its anime. The previous icons are kept in `textures/skill/classic/v440/`. Method and motifs: `docs/skill_icons_study.md`, `docs/skill_icons_rework.md`; before/after sheets in `docs/skill_icons/`.
- NEW: the 56 Ultimates have an 8-frame animated icon (pulse, glint, orbiting sparkles). Uniques and Extras stay still.
- Settings (client): `skillIcons.newStyle` (off = the 4.4.0 icons) and `skillIcons.animate`.
- Cost: none on the server. Client: at most 56 animated icons, about 187 small texture uploads a second in the worst case, no per-frame allocation.
- KEPT: every icon path and skill id. Not touched: grimoire icons, the five Veldanava icons, seven legacy icons.
- Not seen in a game; whether the skill lists draw the animated texture is inferred from the Veldanava Ultimates. Weakest at 32 px: Hafgufa, Jormungandr, Goku/Vegeta/Trunks hair, Yamata no Orochi, Nue, Arcs Ray. Motifs are from memory, no wiki was read for them.

## [4.7.0] — Wiki-accurate rework of Argonaut, Shinra, All Fiction and the Summoner
- The Fandom wikis (Hell Mode, Fire Force, Medaka Box, DanMachi) were read through their public API and the four skills reworked to follow them. Where a wiki is silent the number is a design value and says so in its doc. Every change sits behind its own server setting; off restores 4.6.1. Sources, tables and the "what the guess had wrong" lists: `docs/argonaut_rework.md`, `docs/shinra_rework.md`, `docs/all_fiction_rework.md`, `docs/summoner_rework.md`.
- REPLACED (Argonaut, setting `danmachi.argonautWikiCanon`): Firebolt is a quick no-chant fire magic with short to medium range; the hero's strike is a plain charge that costs stamina and mind, full charge 3 / 4 / 5 minutes by level, recoil on what is charged, dissipates when hit; Grand Bell in a Limit Off; Argo Vesta; dual charge; Liaris Freese charm immunity. Aliases and names from the wiki.
- REPLACED (Shinra, setting `shinraCanon`): the devil's grin is a look, not a stat; Hysterical Strength (blue flames, under a third of health, permanent at the Ultimate); Adolla Link senses hostile minds; new moves Rapid, Hellfire and Adolla Grace with the Ignition Limit drawback; Rapid-Man Kick cheaper and stronger while Rapid burns.
- REPLACED (All Fiction, setting `allFictionCanon`): modes, limits and names follow Kumagawa's abilities on the Medaka Box wiki (Book Maker, Lip Service, Unskilled, Life Zero, Real Eater lines). Old modes stay.
- REPLACED (Summoner, setting `summonerCanon`): Hawk Eye is a named Bird summon and Spirit is a summon type, not Allen's skills; unlocks follow Summoning level (1 Beast, Insect, Recall; 2 Synthesis, Bird; 3 Strengthening, Grass; 4 Stone, Storage; 5 Fish; 6 Awakening, Spirit; 7 Dragon, Deputize); Strengthening is permanent (+10 to +500 ratios); summons are named by type and rank (Wally, Steely, Mira for Stone). New modes 9-16 (Insect, Fish, Spirit, Dragon, Awakening, Deputize, Storage, and an Ultimate-only Angel); mode 6 is now labelled Grass Card, id unchanged.
- KEPT: every old id, mode index and save; Hawk Eye / Spirit Card migration unchanged.
- Cost: no new per-tick work or packets; Summoner casts spawn at most 24 entities and the Angel 8 visual-only bolts; the other three keep their old caps.
- Not seen in a game; the Java was only compiled by CI. Effect colours and animation are design (wikis have only images). Not built: Quick Summoning, Cerby, Mirror, Expansion, Sharing, magic stones, the 30-day summon life; the Shinra end-form Shinrabanshoman. The Summoner mode list is now 17 long and ManasCore's limit for that was not tested.

## [4.6.1] — Test fix: the smoke-list checks no longer depend on the order of the entries
- FIXED: three source-scan tests (Faith, Summoner, Faith gods) expected their self-test prefix to sit in one exact spot of the smoke list, so adding another prefix next to it failed the build of 4.4.0 and 4.5.0 even though the game code compiled and the server smoke test passed. They now check that each prefix is present and that the list keeps its fixed tail.
- Nothing in the game changes. The 4.4.0 (Argonaut + Firebolt, Shinra), 4.5.0 (Summoner of Beginnings, All Fiction god class) and 4.6.0 (eight Faith gods) content ships in this build; their details are in the entries below.

## [4.6.0] — Eight god-domain Faith lines: Femto, Lucifero, Luminus, Mavis, Ill Ilah, Super Saiyan God, Ra and Aqua
- NEW: eight named Faith skills, one per franchise, each a Unique with 3 actives and 1 passive that grows into a god-form ultimate: Faith of Femto (Berserk) -> Femto, God of Incarnation (GOD); Faith of Lucifero (Black Clover) -> Lucifero, God of Devils (DRAGON); Faith of Luminus (Tensura) -> Luminus, Goddess of Holy Light (KING); Faith of Mavis (Fairy Tail) -> Mavis, Goddess of Fairy Law (LORD); Faith of Ill Ilah (Magi) -> Ill Ilah, God of the Rukh (KING); Faith of Super Saiyan God (Dragon Ball) -> Super Saiyan Blue, God of Divine Ki (GOD); Faith of Ra (Yu-Gi-Oh!) -> Ra, God of the Sun (KING); Faith of Aqua (Konosuba) -> Aqua, Goddess of Water (LORD). God forms take their class's counts from the Tensura Nightmares ladder (LORD 4 actives / 2 passives, KING 4/3, GOD 5/3, DRAGON 3/2) and EP gates (2M / 15M / 30M / 5M).
- NEW: Faith is the fuel for every active; each worshipper adds 4 % strength (capped at x2), and the first passive is shared with up to 16 online worshippers. Becoming a god: `/faith ascend <id>` needs Faith, a gold block underfoot, the god's offering item and 3 of 4 proofs; `/faith gods` lists them; `/anime_multiverse faithgod give` is the admin route. 16 new skill icons.
- KEPT: `faith` and `goddess_of_faith` exactly as in 4.3.0. Server setting `faithGods.enabled` (off = 4.3.0) plus 8 more settings. Details: `docs/faith_gods.md`.
- Cost: no new entities or packets, no scans; a cast hits at most 24 foes and 24 allies; passives cost at most 3 effects per second per holder plus 16 UUID lookups; one UUID-keyed map, at most 256 entries, cleared on logout and server stop.
- Decisions for you: Mavis is a guild guardian, not a god (swap for Acnologia or drop Fairy Tail's god); Netero's Guanyin Bodhisattva, Truth (Fullmetal Alchemist), Fate, Overlord and Mushoku Tensei are one table row each if you want them; the Nightmares MP obtain cost is not charged at evolution.
- Not seen in a game; the Java was only compiled by CI. Fandom was blocked for that worker, so the Luminus, Mavis, Ra and Aqua canon is from memory and the damage, heal and duration numbers are first values, untested.

## [4.5.0] — One Summoner for all of Allen's skills, "Summoner of Beginnings", and All Fiction as a god-class ultimate
- NEW: Summoner (Allen, Hell Mode) is the one skill for his whole kit. Old modes 0-4 are kept (Beast Card, Stone Card, Recall, Legion, Wraith Card); new modes unlock by mastery: Bird Card (the old Hawk Eye) at 15 %, Strengthening at 30 %, Synthesis (two same-rank summons become one of the next rank) at 45 %, Spirit Card (the old Spirit Card) at 60 %, and the Stat Reflection passive at 75 %. A cast earns 0.5 % of max mastery so the gates are reachable. Server settings `summonerRework.summonerRework` (off = the old three-mode Summoner with working Hawk Eye and Spirit Card) and `summonerMasteryPercent`. Details: `docs/summoner_rework.md`.
- REPLACED: Hawk Eye and Spirit Card become modes of Summoner; both stay registered as inert skills and holders are carried over every 5 seconds with their toggle and the higher mastery.
- REPLACED: the display name of Lord of Summons is now "Summoner of Beginnings" (registry id, class and evolution unchanged).
- NEW: All Fiction (Medaka Box) is a 16-mode God-class Ultimate. Old modes 0-9 are kept; new: Deny Skill, Overwrite Rule (a 12-second zone), Reversal (3 hits "never happened" and are written back at the striker), Mass Fiction (mastered only), Nothing Sticks, Rewrite Time, plus the Retcon passive. Book Maker gets Equalize and Glimpse of the Fiction. All hits go through the Balance Law (boss control stays 1 s); at most 24 creatures and 16 projectiles per pulse. Server setting `ultimates_fiction_god.allFictionGod` (off = the old 10-mode All Fiction and 2-mode Book Maker). Details: `docs/all_fiction_rework.md`, with the Nightmares class ladder (Unique to Dragon).
- Cost: Strengthening touches at most the summon cap (64) per press, Synthesis removes two summons and adds one, Stat Reflection adds at most 3 short effects a second, migration is two lookups every 5 seconds; All Fiction state is in the owner's skill tag.
- Decision for you: whether Mass Fiction's no-drop erase of ordinary mobs is acceptable on a public server.
- Not seen in a game; the Java was only compiled by CI. The wikis could not be opened by the workers, so Allen's list and All Fiction's limits are partly from general knowledge (marked unverified in the docs); Hawk Eye = Allen's Bird card and Spirit Card = his Spirit card are assumptions. Not included: cards as items, Storage/Sharing, Quick Summon, and the season-two summons.

## [4.4.0] — Firebolt joins Argonaut, Bell's ultimate renamed, Hell Walker becomes Shinra
- NEW: Argonaut has a Firebolt mode (rapid cast with its own cost, cooldown and damage, set in the DanMachi settings) and Hero's Argonaut has a third mode that fires Firebolt too. A charged release of two or more bells sets everything hit alight. A Firebolt that hits gives Argonaut half a mastery point, so rapid casting cannot master it early. Server setting `danmachi.argonautFireboltMerge` (off = the old separate skills; holders who were moved get Firebolt back at their next login). Details: `docs/argonaut_rework.md`.
- REPLACED: Firebolt as a separate skill. It stays registered and castable, and a holder gets Argonaut at login and respawn (the old Firebolt mastery is not carried over).
- REPLACED: the ultimate Hero's Argonaut is shown as "Bell Cranel, Hero Argonaut" (registry id and evolution unchanged).
- NEW: Hell Walker is the Shinra Kusakabe skill (Fire Force): a wheel of Ignition Dash, Devil's Kick and the new Rapid-Man Kick, plus a Hell Mode toggle that keeps the old "harder the closer to death" damage, adds the Devil's Grin under 35 % health, and Adolla Link when mastered under 25 %. Your own flames cannot burn you. Server setting `shinraRework` (off = the old Hell Walker). Details: `docs/shinra_rework.md`.
- REPLACED: Devil's Footprints is folded into it (still registered; holders are moved at the evolution check with the same mastery), Adolla Burst is now its ultimate and takes over Hell Conqueror's hellfire and berserk. KEPT: Hell Conqueror stays registered and works for current holders; nothing evolves into it any more.
- Cost: a Firebolt cast is one ray, at most 24 splash targets, one visual lightning and three effect packets; a Shinra move is one line-shaped query with at most 12 hits and a 2.5 s minimum cooldown; Hell Mode adds one small pulse per second. No per-player static state.
- Not seen in a game; the Java was only compiled by CI. Neither worker could open a wiki, so details from Fire Force and DanMachi are from general knowledge (the Rapid-Man Kick effect and the Devil's Grin are guesses) and are marked unverified in the docs.

## [4.3.0] — Faith with worshippers, offerings and a chosen gift; Black Wings removed
- NEW: Faith and Goddess of Faith get worshippers, built on how Mitama Faith (Tensura More Skills) does it: Recruit Worshipper mode invites the player you look at (they answer with `/faith accept` or `/faith reject`), worshippers turn magicules into Faith with `/faith offering` and `/faith offer 1|5|10`, and Choose a Gift mode lets the god pick which skill to bestow from a clickable list (worshippers pay 25 % less). Worshippers boost Pray and slowly refill Faith. Everything is server-checked and behind the server setting `faith.worshipEnabled` (off = the old Faith); the old random Bestow stays.
- FIXED: Faith's Pray paid with the wrong mode, and `faith add` could overflow.
- REMOVED (owner request): the Black Wings skill. Its id stays registered as an inert stub so old worlds load; a player who still holds it loses it at the next login. Albedo's Black Wings Brooch item stays. Details: `docs/black_wings_removed.md`.
- Cost: no per-tick work and no new packets; two UUID-keyed maps capped and cleared on logout and server stop.
- Not done: Faith has no GUI screen yet (the menu is clickable chat); aura, EP and soul offerings, Beams, Edict and skill creation from the reference are not ported. Nothing was seen in a game and the new Java was only compiled by CI.

## [4.2.0] — Saiyan race, hair, tail and armour, Beast Will fixes and 3D tails, a much stronger Lucifero, boss drops, and EP that needs mastery
- NEW: the EP part of an addon skill's damage now grows in with the skill's mastery: x1 with no mastery, the full EP scale (up to x12) once the skill is mastered, a straight line between (`balance.EpMastery`). Applies to the plain law and to Ultimate-class hits.
- NEW: Saiyan is a real Tensura race (`anime_multiverse:saiyan`): it is listed in Tensura's race menu, and the Saiyan flag and the Tensura race follow each other (`/saiyan race` sets the race, picking it in Tensura's menu sets the flag; leaving it restores the old race). Settings `phase.race.tensuraRace` (off = the old flag only) and `phase.race.listInRaceMenu`. Details: `docs/dragon_ball/phase_report.md`.
- NEW: a craftable Saiyan armour set (Saiyan alloy: scouter, battle armour, waist guard, greaves; alloy ingot from iron, gold and copper or netherite scrap), real 3D when worn, with a small Ki-regen set bonus (server setting `setKiRegenPercent`). Transforming no longer hands out the cosmetic armour by itself: the old look stays behind the client setting `saiyan.autoArmour` (default off).
- NEW: Lucifero is an OP boss (SERVER `spade.opMode`, default on: +3500 health on top of the SS-tier 3500, +6 armour, +6 toughness, two new gravity moves, phases 12 % sooner; with the Black Clover multiplier x3 that is 21,000 health). Three new Blender bodies (king, wings spread, Gates form) with separate armour parts; he drops four wearable "Lucifero's" armour pieces (about one per kill). Client setting `lucifero.newBody` (off = the old bodies).
- NEW: boss drops besides the grimoire for 23 bosses (SERVER `nusmp/nusmp-bossdrops-server.toml`): one trophy relic per boss (a real 3D relic shape recoloured per boss), coins and materials, and a craftable Trophy Plate armour made from trophies. Only the player who lands the last blow is paid; first-kill rows are tracked per player.
- KEPT: the old Lucifero bodies and 13 moves (opMode off), the Charter Grimoire drop and every other old drop (`enabled` = false gives the old drops).
- NEW: Saiyan hair is back as real 3D Blender hair, a different shape and gold for each of the 16 forms (SS gold spikes, SS2 brighter and more jagged, SS3 very long, SS4 black mane with fur, God red, Blue blue, Ultra Instinct silver), and the Saiyan tail is a real tapered, furred 3D tail. Client settings `saiyan.hair` and `saiyan.tail3d` (default on).
- REPLACED: the flat camera-facing ribbon tail is no longer the default look. KEPT: the ribbon code, drawn when `saiyan.tail3d` is off; vanilla hair stays for the base form.
- FIXED: Beast Will cores. A bare core (a plain give) now picks a will and opens the acquire screen instead of doing nothing, all 27 cores are in the creative tab at their own rank (before, only 4 were listed and 2 of those were refused for rank), and a refusal now says why in chat.
- NEW: Beast Will tails and tentacles as real 3D Blender meshes that sway: dragon, nidhoggr, jormungandr, serpent, apophis, typhon, kitsune (nine tails), kraken (twelve tentacles) and Scylla and Charybdis (six waist tentacles). Client setting `beastwill.meshTails` (default on; off = the old cube tails). Forms without a mesh tail keep their cube tail. A broken model file is now logged once and skipped instead of throwing on the render thread.
- KEPT: the old damage (full EP scale at any mastery) with the SERVER setting `epNeedsMastery` = false. Mastery still adds its small -15% to +15% on top.
- Not covered: about 29 skills that apply their own EP factor outside the balance law keep the old damage; late-game (magicule) scaling is untouched.
- Cost: one multiply per hit; the new models are drawn on the client only (at most 4 players with full detail per frame, nothing beyond 48 blocks); the boss-drop hook is one table lookup per kill; the race link does work only when the flag, the race or a login changes.
- Not done / owner decisions: Lucifero's health (21,000 with the x3 Black Clover multiplier) and whether "Lucius" meant Lucius Zogratis; the same strong-boss treatment for Dante, Zenon and Vanica; per-boss themed gear (only Lucifero has his own armour, the others have the generic Trophy Plate); Beast Will tails for the other 15 forms keep their cube tails; the transform crash needs a new crash report if it still happens on 4.0.1 or later.
- Honest caveat: none of this was seen in a game and the new Java was only compiled by CI. Previews are Blender and software renders. The Saiyan race is registered from the Tensura 2.0.1 class files; it must never be renamed or removed once it exists in a world.

## [4.1.0] — Devils get their own bodies, and a devil stands in front of you at the ritual
- NEW: a figure of the devil rises out of the ritual circle in front of the caller, speaks four lines (26 devils, a few lines each, in chat), roars at the offer, merges into you if you sign and dissolves if you refuse, time out or break the circle. It is not a mob: no AI, no health, not saved, one per player.
- NEW: each devil has its own form worn on your body (head from 20 %, arms, wings and tail from 50 %, the whole form at 100 % and in the Devil Union), forged in piece by piece like the Djinn's Full Equip, with a glow in the devil's colour and the attribute's ring on the ground. Other players see it too.
- NEW: the Astralis upgrade table no longer logs an error at start (the file is in another format that another loader reads).
- NEW: all 26 devils have their own Blender body (mesh, far copy, skin, glow map; 1,200 to 2,800 quads): Black Clover (Liebe, Lucifero, Beelzebub, Astaroth, Megicula, Lucifugus), Fairy Tail (God Hand's look, Etherious), Blue Exorcist (the five kin of Iblis, Egyn, Amaimon, Astaroth, Lucifer), Tensura (the seven Primordial daemons Noir, Blanc, Jaune, Violet, Rouge, Vert, Bleu, modelled as the Primordials the wiki describes, with no invented horns or wings), Chainsaw Man (fox, curse, future, ghost devil), Black Butler (Sebastian), Dororo (hall demon). Docs and confidence per devil: `docs/devil_forms/group1.md` to `group4.md`.
- REPLACED: nothing. The generic look is only drawn now for a devil whose body is missing.
- KEPT: the old generic horns and wings (client setting `devil.customForms` off, and for the four grimoire-pact devils that have no devil of another world).
- Owner decisions: Lucifugus is Kotodama (Word) in the mod but Dark Magic in the source (left as is); the daemons could be subordinates instead of the Primordials; reference pictures would raise the accuracy of the low-confidence looks (Iblis, Egyn, Astaroth kin, Lucifugus, Beelzebub, Astaroth, Megicula, the Chainsaw Man devils, hall demon).
- Settings: server `devil.npc.enabled` (off = the old pictures-only ritual), `devil.npc.max` (default 8 figures on the whole server), `devil.npc.lifetimeSeconds`; client `devil.customForms` (off = the old generic look).
- Cost: at most 8 figures server-wide (one per player), checked every 10 ticks, one small extra field in the existing visual packet; on the client at most 4 players with a full form and 6 with a far copy per frame, nothing beyond 48 blocks, a body mesh of at most 3000 quads.
- Honest caveat: none of this was seen in a game. The fandom wikis could not be read, so the looks of the bodies come from memory and a few Wikipedia pages (see `docs/devil_forms/` for the confidence of each). The vanilla body is not hidden under a form, wing pivots and glow strength need an in-game check, and there is no voice or sound.

## [4.0.1] — Fix: Beast Will forms had no arms or legs on the player's body
- FIXED: the arm and leg pieces of all 27 Beast Will forms (and the idle animation of the Fenrir arms) were stored under names with capital letters (`armL`, `armR`, `legL`, `legR`). The game only accepts lowercase resource names, so it ignored all 220 files ("Invalid path in pack" in the log) and the 3D forms were drawn with head, body and tail but without arms and legs. The files are now lowercase (`arml`, `armr`, `legl`, `legr`) and the form code looks them up in lowercase. Nothing else changed; the models are the same.
- Cost: unchanged (same pieces, same budgets); the game now loads 220 more small model files once at start.
- Not fixed here: the Astralis weapon upgrade table is missing its `item` field, so the old model is drawn for it (logged once, harmless).

## [4.0.0] — The big update: Ultimate classes, a Magic Knight guide, anime-style effects, boss models and Dragon Ball techniques
This milestone collects 3.95.1 to 3.105.0 and adds boss rework wave 3. Every old thing is kept; each new look or number has a setting that brings the old one back.
- NEW (boss rework wave 3): Lucifero (both forms) and the God of Order are Blender models with moving parts (Lucifero has bat wings, horns and a third eye in his second form; the God of Order has robes, halo, ledger and staff, and a Gates form with a second halo and six pages). 16 arc bosses (Heath Grice, Vetto, Lotus Whomalt, Mars, Revchi Salik, Fana, Rhya, Rades Spirito, Patolli, Meliodas, Diane, King, Escanor, Ban, Gowther, Merlin) each get one new signature move at the end of their move list. The 200 Decennial bosses get ten tier families, each with its own visual signature and one extra floor move (circle, donut with a safe middle, or line). Settings: CLIENT `luciferoBlenderModel`, `godOfOrderBlenderModel`; SERVER `bossRework3Moves`, `bossRework3DecennialMoves`.
- NEW: the Ultimate classes Lord, King, God and Dragon scale your existing Ultimate skills (cost, damage, mastery and milestones), with the damage cap now live. See 3.99.0 and 3.102.0.
- NEW: four Magic Knight guide pages in the Multiverse Wiki (3.99.0).
- NEW: anime-style skill effects for Tensura, DanMachi and Dragon Ball skills, all 27 Beast Wills, all hero weapon kinds, devils, the Black Sword Greed and five grimoire attributes (3.95.1 to 3.104.0).
- NEW: Dragon Ball techniques, the Super Saiyan God ritual, Saiyan stages and the Giant Ki Avatar (3.105.0); 146 redrawn skill icons (3.103.0); boss-core armor, the meditation screen, the two-power limit and late-game damage scaling (3.95.1).
- Not done yet: Blender bodies for Asterius, the Charybdis Spawn and the Tier List bosses; the early, midnight and SDS bosses only have their new move, not new effects; the Dragon Ball form rows, radial wheel and sounds; Saiyan as a real Tensura race; armour models for the boss-core sets; the Telesma and Malice link needs commands from the owner. Open owner decisions are in `docs/dragon_ball/phase_report.md` and `docs/guide_fixes_p2.md`.
- Honest caveat: none of 3.99.0 to 4.0.0 was seen in a game; wiki lore was unreachable, so names and looks come from memory.
- Cost: see each version below; the new boss moves are bounded by the existing damage caps (6 percent of max health per second, 45 percent per hit), the boss models are drawn on the client only (about 2,500 quads close up, about 1,100 far away), and every new effect is one packet to nearby players.

## [3.105.0] — Dragon Ball and Saiyan: new techniques, race stages, Super Saiyan God ritual, Giant Ki Avatar
- NEW (Dragon Ball rework, phases 3 and 4): physical techniques Meteor Strike, Vanishing Step, Aerial Rush, Warrior's Counter, Ground Breaker, Combat Instinct; Ki techniques Charged Ki Sphere, Ki Wave (hold, release, channel), Ki Reinforcement, Afterimage, Gravity Training, and the Giant Ki Avatar (a Ki giant drawn as an effect, never an entity). The Super Saiyan God ritual (`/saiyan ritual`, helpers stand in a ring and sneak, at most 3 at a time on the server) and the Divine Saiyan gift to nearby tame animals. God Ki is hidden from the radar of a Saiyan who has none (`senses.godKiMask`, on). Keys: Num 6 cycles the technique, Num 5 uses it, Num 7 is the Ki Wave; G stays Ki Flight.
- NEW: Saiyan stages 1 to 4 (Saiyan, Primal, Divine, Autonomous Martial God) with small buffs, `/saiyan stage` (operator form sets another player). Not a Tensura race yet: the Tensura race API could not be read in the build session, so the real race stays off (`phase.race.realRace`, default off).
- NEW: Kaio-ken x10 and x20 and the mastered-form drain rule exist behind switches; the old form values are unchanged. All switches are in `nusmp/nusmp-saiyan-phase2-server.toml`, off by default except the God Ki mask. Owner decisions are listed in `docs/dragon_ball/phase_report.md`.
- KEPT: every older technique, key, form and number; God Bind and Dragon Fist were already there and are untouched.
- Not built yet: the seven new form rows (Primal, Berserk, ape forms, mastered Super Saiyan, Time Power) and their looks, the Vegeta, Broly, Gohan and Frieza Ultimate rows, the radial wheel, HUD cooldown lines, sounds, Blender hair, fur and tail models. Wikis were blocked; names and numbers come from the repo plans.
- Cost: one small packet per technique use (the existing one-byte action packet), one effect packet for the avatar; the ritual is capped at 3 server-wide; no new entities.

## [3.104.0] — Skill effects wave 4: Beast Wills, hero weapons, more unique skills and grimoire attributes
- NEW (asked for: anime-style effects for skills): Liaris Freese, Hati, Hawk Eye, Spirit Card, Summoner and Lord of Summons, Book Maker, Shishou, the Gate of Babylon Armour, Vimana, King and Elixir modes, the Devil's Footprints kick, and the Almighty and The Visionary now draw real shapes. All 27 Beast Wills draw their move family (line, rush, burst, volley, seal, aura) in the colour of the beast's element. All 21 hero weapon kinds draw their weapon motif (slash, thrust, shock, ward, cast, thread, shard) in the weapon's colour, bigger with a rune halo for an ultimate. The Cotton, Mirror, Plant, Sealing and Thread grimoire attributes have a cast and an impact effect.
- NEW: 4 shapes appended after `SKILL_SIGIL` (ANIME2_SKILL, ANIME2_BEAST, ANIME2_HERO, ANIME2_GRIMOIRE), `SkillAnime2Layer`, 15 textures from `tools/gen_skill_anime2_vfx_textures.py`, 59 preview scenes and four contact sheets in `docs/vfx_remake/previews/`.
- KEPT: every old effect still plays. CLIENT setting `skills.classicVfx2` (default off) = only the old look.
- Not covered: effects per technique (about 150 hero techniques) and per beast mode (the family and colour stand in), grimoire attributes beyond the five, sounds. Beast elements and weapon motifs are from memory (the wikis were blocked).
- Cost: one packet per cast; throttled per player (Hawk Eye and Spirit Card one per 3 seconds, Liaris, Hati and Shishou one per second, beasts one per 6 ticks, heroes one per 4); at most 276 of the 400 vertices per effect; no server work.

## [3.103.0] — Skill icons v2: 146 placeholder icons redrawn
- REPLACED (asked for: better skill icons): 29 magics of the 0.53 expansion (barrier through legion) had one shared diamond placeholder for their grimoire, buff, ultimate and symbol icons (116 icons); now each has its own themed glyph. 30 wiki magics (air through wing) shared six motifs; their grimoire icons are redrawn (30 icons).
- KEPT: every file name and id; the 47 original magics, the Veldanava, root, unique, Beast Will and Dragon Ball icons. The old versions are in `tools/skills/icons_classic/` (not in the jar). Generator `tools/skills/gen_icons_v2.py`, before/after sheets in `docs/skill_icons_v2/`.
- Not seen in a game: judged on contact sheets only. Weakest at 32 px: black_oil, mucus, vine, ice_wedge, barrier. No 128 px copies for the redrawn icons.
- Cost: none at run time (the same number of textures).

## [3.102.0] — Master guide part 2: Ultimate damage cap, grimoire skill costs, cast event, Quenched bridge
- NEW: the class damage cap of the Ultimate classes is now live: a hit from a classified Ultimate scales with its class's EP cap times the late-game factor (setting `[ultimateClasses] classDamage` off = old).
- REPLACED: the grimoire page skills and the grimoire magic skills also pay through Tensura's magicule cost now (flat price stays the minimum; `flatCosts` restores the old flat cost). Creative players pay nothing for them.
- NEW: grimoire casts post a cancellable pre-cast and a post-cast event; the old direct calls stay behind `guide_fixes.grimoireCastEvent`. Dirty marking only on change (`guide_fixes.markDirtyOnlyOnChange`). Page caches are published safely. 12 more texts are translatable.
- NEW: a data-driven bridge for the Quenched mod's Telesma and Malice: off by default; the owner sets the add commands and factors in `nusmp/nusmp-boss-cores-server.toml` (`bossCores.quenched`). No Quenched file was readable here, so nothing was checked against the real mod.
- Not done: Blender armour models (Blender is not installed in the build session), deleting legacy skills (rule 2), attachments migration, package renames, the mods.toml dependencies. Reasons in `docs/guide_fixes_p2.md`.
- Cost: no tick work; one price calculation per cast; a command from the bridge at most at the configured rate.

## [3.101.1] — Fix: Adaptability skill texts
- Fixed the skill text list missing the Adaptability name and description (a build check failed on it in 3.99.0 to 3.101.0). No gameplay change; 3.99.0 to 3.101.0 (Ultimate classes, Magic Knight wiki pages, Blender Goliath and Minotaur, Tensura/DanMachi skill effects) ship in this version.

## [3.101.0] — Skill effects wave 3: Tensura and DanMachi unique skills in their anime style
- NEW (asked for: anime-style effects for skills): 21 skills now draw real shapes: Gate of Babylon (golden portals, falling weapons, Gae, chains, Ea), Firebolt, Adolla Burst and the Devil's Footprints dash, Hero's Argonaut (chimes and beam), Wynn Fimbulvetr, Hestia, Rea Laevateinn, Freya, All Fiction (screws), Black Wings, Faith, Goddess of Faith, Hephaestus, Uchide no Kozuchi, Unbreakable Will, Immortal Will, Hell Walker, Hell Conqueror and Futsunomitama.
- NEW: 9 shapes appended after `DEVIL_HIT` (SKILL_GATE ... SKILL_SIGIL, the sigil has 8 styles), `SkillAnimeLayer`, `SkillAnimeFx`, 20 textures from `tools/gen_skill_anime_vfx_textures.py`, previews `docs/vfx_remake/previews/skill_*.png`.
- KEPT: the old effects still play. CLIENT setting `skills.classicVfx` (`nusmp/nusmp-skill-anime-vfx-client.toml`, default off) = only the old look.
- Not done yet: Liaris Freese, Hati, Hawk Eye, Spirit Card, Lord of Summons, Book Maker, Shishou and the Gate's Armour, Vimana, King and Elixir modes. The anime references are from memory (the wikis were blocked).
- Cost: one effect packet per cast to players within 96 blocks (Black Wings one every 2 seconds while gliding); at most 352 of the 400 vertices per effect; no server work.

## [3.100.0] — Boss rework wave 2: Blender models for Goliath and the Minotaur
- NEW (owner's boss rework): the Goliath (6.65 blocks tall, stone body with a glowing core) and the Minotaur (double-bitted great axe) are real Blender models drawn from a mesh file, in eight moving parts (torso, head, both arms and forearms, both legs). They breathe, walk by the ground they cover, swing, slam, stomp, roar, punch, hurl, rise, flinch and fall. Asterius keeps his old model.
- NEW: far away they use a lighter copy of the model (beyond 40 blocks) and the glow stops beyond 48 blocks. Mesh files for entities are packed small in the jar (about 190 KB instead of 1.8 MB).
- KEPT: the 3.96.0 looks. CLIENT settings `goliathBlenderModel` and `minotaurBlenderModel` (in `nusmp/nusmp-playermodel-client.toml`, on by default); off gives the old look. Moves, stats and sounds are unchanged.
- Not seen in a game: scale, facing, walk pacing and how the baked skins light. Legs are one part each, so knees do not bend. Previews are in `docs/bosses/previews/`; how to add the next boss is in `docs/bosses/rework_wave2_models.md`.
- Cost: client drawing only: up to about 2,750 quads a boss close up, about 1,170 far away, nothing allocated per frame; no server work and no packets.

## [3.99.1] — Fix: Book Maker pin merge
- Fixed a merge leftover in the Book Maker skill that stopped 3.99.0 from compiling. Nothing else changed; 3.99.0 contents (Ultimate classes, Magic Knight wiki pages) ship in this version.

## [3.99.0] — Ultimate classes (Lord / King / God / Dragon) and a Magic Knight guide in the wiki
- NEW (owner's master guide, Part 5): every Ultimate skill has a class. GOD: Almighty, The Visionary, All Fiction. KING: Gate of Babylon, Hell Conqueror, Lord of Summons, Goddess of Faith. LORD: Adolla Burst, Black Wings, Hero's Argonaut, Immortal Will, Ki, Nen, Shishou, Lord of Gluttonous Greed and the Dragon Ball and Beast Will Ultimates. The DRAGON class exists but no skill uses it yet. See `docs/ultimate_classes.md`.
- REPLACED (guide fix P1 #1): the addon skills now pay through Tensura (`getMagiculeCost`, `EnergyHelper.isOutOfEnergy`). The price grows with your maximum magicule (a few percent of it late game, never below the old flat price). Setting `[ultimateClasses] flatCosts` brings the old flat cost back. Grimoire page skills still pay as before.
- NEW: classified Ultimates take more mastery to master (per class), read a "mastered" tier once mastered, and have milestones at 25 / 50 / 75 / 100 percent (longer reach, a second effect, a cheaper and faster cast, the mastered form). Each can be switched off in `[ultimateClasses]`.
- NEW: a classified hit scales with a class-capped version of the EP scaling times the late-game factor (the combined cap is written, wired through one line later; see the doc).
- NEW: the Multiverse Wiki (book and Wiki tab) has four Magic Knight pages: ranks and stars, missions and conduct, squads and the Star Awards, the ceremony and the Wizard King. Data files only (`codex/wiki/22` to `25`).
- KEPT: every old skill, number and setting; the old wiki pages. Missing skill message texts (milestones, Dragon Ball) are now in the language file.
- Not covered: no instakill or shred uses the new gates yet; Veldanava, Nullification and Kotodama are only listed in the doc. Nothing was seen in a game, CI is the first compile check.
- Cost: no tick work; one price calculation per cast; the wiki pages are read when the book opens.

## [3.98.0] — Black Sword Greed and devil effects in their anime style (VFX wave 2)
- REPLACED look (asked for: anime-style VFX instead of particle effects): every form of the Black Sword Greed now draws real shapes: ink-black crescent slashes with a crimson edge (Ptarmigan Cross), a black-red bow bolt and Piercing Meteor, the scythe's Soul Reap arc, the shield's black-scale dome (Reflection Fortress and reflected blows), Black Flames, Twilight Healing, Spatial Threads, Dimension Destruction, the spear thrust and Revolt Brionac, Infinity Divide, a devouring maw with red eyes on a kill, black lightning and an awakening burst on a form switch or new tier.
- NEW: a devil's combat hit now shows its world: Black Clover sigil crack, Chainsaw Man saw rip and blood, Black Butler pentagram and black feathers, Blue Exorcist blue flames, Tensura aura pulse, Dororo ghost fire, Berserk Brand and eclipse ring, Fairy Tail curse runes (at most once a second, as before).
- NEW: 10 shapes appended to `VfxShape` (GREED_SLASH ... DEVIL_HIT), `GreedLayer`, `GreedDevilHits`, `tools/gen_greed_vfx_textures.py` (19 textures), previews in `docs/vfx_remake/previews/greed_*.png`, `devil_*.png` and `greed_devil_sheet.png`, `docs/vfx_remake/greed_devils.md`, `GreedVfxAssetTest`, self-tests `greed.vfx`, `devil.vfx`.
- KEPT: the old sprays still play as an accent. CLIENT settings `greed.classicVfx`, `devil.classicVfx` (`nusmp/nusmp-greed-devil-vfx-client.toml`) = only the old look.
- Not covered: the scythe's Soul Sever on a plain hit, the starvation drip. The anime references are from memory (the wikis were blocked).
- Cost: one effect packet per cast or hit to players within 96 blocks (devil hits at most one a second, the maw at most one every half second); at most 320 vertices per effect (preview count). Not compiled before CI, not seen in a game.

## [3.97.0] — Master guide fixes, part 1 (skill damage counts as Tensura skill damage, grimoire skill names, spell cleanup)
- REPLACED (owner's master guide, Part 0 §0.5 P1 #2): mod skills now hit with Tensura's own skill damage source (magic hits as Tensura magic, attacks as player attacks), so Tensura's resistances, nullifications and kill credit apply to them. 37 call sites in 17 skill files. The damage amount is unchanged (same multipliers, PvP cap intact). SERVER setting `tensuraSkillDamageSource` (`nusmp/nusmp-server.toml`, `[guide_fixes]`, default true); false = the old vanilla sources.
- FIXED (P1 #3): the 43 `grimoire_<magic>` skills that had no name or description now have both (`tools/lang/grimoire_skills.json`, `GrimoireSkillLangTest`).
- FIXED (P1 #5): temporary spell blocks are removed and the spell lists cleared when the server stops (they could become permanent before), and a spell bolt whose caster left or changed dimension now fizzles.
- Still on the old source: the Dragon Ball / Beast Will move table (`DbMoves`) and about 160 files that build their own sources (listed in `docs/guide_fixes_p1.md`). Temp blocks are not saved across a crash.
- Side effects to know: armour may now reduce skill magic (vanilla magic bypassed it); Nen, Hati and Liebe ward checks now also count skill magic.
- NEW: `GuideP1SourceScanTest`, self-tests `guide.p1.*`, `docs/guide_fixes_p1.md`.
- Cost: none per tick; one extra lookup per skill hit. Not compiled before CI, not seen in a game.

## [3.96.0] — Boss rework, wave 1 (abilities and effects)
- NEW (asked for: "rework the bosses in my mod: models, abilities, and VFX"), worst-rated bosses first (audit in `docs/bosses/rework_wave1.md`):
  - Goliath (DanMachi): its own stone model is the default again (the stretched player body was a regression) and +5 moves: Magebane Roar, Boulder Hurl, Stone Skin (halves hits for 6 s; a shield, never a heal), Pound Shockwave, Stomp Chain.
  - Charybdis Spawn (Tensura): +4 moves: Scale-Shard Storm, Tempest Current, Whirlpool Maw, Magic Interference.
  - God of Order: +4 moves (8 in all): Seal of Silence, Scales of Order, Chains of Law, Verdict Rain. Still excluded from boss buffs.
  - Lucifero (Black Clover): its vanilla dust is replaced by shaped gravity effects: violet pillars for Falling Heavens, a crush ring for Kneel Before the King, a black sphere for the Event Horizon collapse, gravity lanes for the Six Limbs wind-up.
  - Black Goliath, Minotaur, Amphisbaena: a signature effect each (brimstone cracks, a reaping arc, a water serpent).
  - Seven Tier List bosses get a signature 6th move with its own effect: Wall Breach Kick (Bertholdt), Yamata Venom Fangs (Kurozumi Orochi), Life Sewing (Shou Tucker), Ikoku Sovereignty (Big Mom), Ira Giant Cero (Yammy), Claw Grime (Code), Swan Arabesque (Mr. 2 Bon Clay).
- Every new move telegraphs (wind-up of at least 24 ticks) and hits through the existing boss damage budgets and caps. Move tables are append-only, so old move indices and saves are unchanged.
- Settings (each restores the old behaviour): SERVER `bossRework1Moves`, `bossRework1Vfx`; CLIENT `goliathStoneModel`.
- NEW: `BossRework1Test`, self-test `boss.rework1`, lang for the new moves.
- Not in this wave: new 3D models (rule 14: there is no renderer path for Blender meshes on entities yet; the doc lists what it needs), the 200 Decennial bosses, the God of Order's 64 px skin. Move names and lore are from memory (the wikis did not resolve).
- Cost: one or two effect packets per cast to nearby players, existing shapes only; no per-tick scans. Not compiled before CI (the pure boss tests passed outside Gradle), not seen in a game.

## [3.95.1] — fix: the meditation screen uses the mod's own particles
- FIXED: the builds of 3.93.0 and 3.94.0 compiled but did not pass `FxSourceScanTest` (the calm motes of the meditation screen used a vanilla particle). They now use the mod's own `mana_mote` (pale violet), through the client particle budget. Everything of 3.91.0-3.95.0 is in this build.
- Cost: unchanged (two motes every 8 ticks while the screen is open). Not seen in a game.

## [3.95.0] — At most two powers at once; never a Devil with a Spirit
- REPLACED (asked for: "players shouldn't be able to equip more than two ... a beast will and a djinn, two beast wills, a devil and a djinn, but not a devil and a spirit at the same time"): a player can have at most TWO of Beast Wills, Djinns, Devils and Spirits working at once (two of the same kind is allowed, e.g. two Beast Wills). A Devil and a Spirit never work together, whatever their elements. The element clash still applies on top.
- Meditation now has 2 slots (setting range 1..2) and refuses a Devil beside a Spirit (shown red on the screen).
- NEW: a server-side gate where each system is used: Beast Will forms and abilities (`BeastWillManager.onAction`), Djinn steps up, the Lesser bolt and the Half Equip rider (`DjinnEngine`, `DjinnMagic`), letting the Devil in and its combat (`DevilContracts.onToggleAsk`, `DevilCombat.onDamage`), Spirit summon, ability and casts (`SpiritControl`, `SpiritCombat`). A third power, or a Devil next to a Spirit, refuses to work with a message to `/meditate` and choose the two. Putting a power away is never blocked.
- Old saves: with three out, the meditated ones (or else the first two found) keep working and the rest is blocked; with a Devil and a Spirit out, the meditated one (or else the stronger) works.
- SERVER setting `equipLimit` (default true) in `nusmp/nusmp-attune-server.toml`; `enabled=false` still restores the behaviour before 3.93.0.
- Not gated: passive effects of a power that is already out (form attributes, Djinn phase buffs and flight, Devil stat bonuses, a Spirit's own free AI), and grimoire spells that bypass spirit control (listed in `docs/attunement.md`).
- Cost: about five attachment reads per use, nothing per tick, no packets. Not compiled before CI (the pure rules were checked with javac), not seen in a game.

## [3.94.0] — Dragon Ball style Ki effects for the Saiyan techniques (VFX wave 1)
- REPLACED look (asked for: "rework the VFX for all my skills to match the style from the animes they're from, not just weird particle effects"): the Saiyan techniques now draw real anime shapes: Ki Blast (glowing orb with a trail), Rapid Barrage (a volley), Kamehameha (charge sphere at the hands, then a thick beam with a white-hot core, halo and rippling edge; red in Kaio-ken / SS4), Rock / Scissors / Paper strikes, Ki Barrier (dome), Instant Transmission (afterimage at both ends), Spirit Bomb (a huge blue-white sphere that gathers, flies and lands with a shockwave), Meteor Combination (rush and final shockwave), Dragon Fist (a golden dragon), God Bind (gold rings), Ki Deflection, Energy Transfer. Generic ki takes the colour of the current form.
- NEW: 13 shapes appended at the end of `VfxShape` (KI_BLAST ... KI_TRANSFER), `KiLayer`, `tools/gen_ki_vfx_textures.py` (15 `ki_*.png`), 18 preview scenes and previews in `docs/vfx_remake/previews/ki_*.png` (contact sheet `ki_sheet.png`), `docs/vfx_remake/ki_dragonball.md`, `KiVfxAssetTest`, `SaiyanKiColorTest`, self-test `saiyan.kivfx`.
- KEPT: the old particle sprays are still sent; CLIENT setting `saiyan.classicVfx` (`nusmp/nusmp-saiyan-look-client.toml`, default false) = only the old look.
- Not in this wave: the Goku awakening burst, the transformations, flight, per-projectile deflection sparks. The anime references are from memory (the Dragon Ball wikis did not resolve).
- Cost: 1-2 effect packets per cast to players within 96 blocks (charging moves: one every 10 ticks while held); at most 280 vertices per effect (preview counts). Not compiled before CI (the layer compiled in the preview against stubs), not seen in a game.

## [3.93.0] — Meditation: hold Beast Wills, Djinns, Devils and Spirits together; clashing elements reject
- NEW (asked for: "a GUI for meditating to use multiple things on top of each other ... Djinns, Beast Wills, devils and spirits ... if a player tries a fire Beast Will and then an ice Djinn they reject each other"): `/meditate` opens the Meditation screen: your bound Beast Wills, your Djinn (own or lent), your Devil contract and every Spirit that answers you, and 3 slots (server setting, at most 4; one power per system). Pairs that clash show red, pairs that resonate gold.
- Element table: fire-water, fire-ice, light-dark, life-death and wind-earth REJECT (the attunement is refused, a short backlash: at most 4 damage, never below 1 health, 3 s of Slowness II). Fire-wind, fire-lightning, fire-earth, water-ice, ice-wind, wind-lightning, earth-life, light-life, dark-death, dark-space and an element with itself RESONATE (+10 % each, at most +30 %). Every other pair is neutral. An old save with a clashing pair already out: the weaker power loses its damage raise until you meditate.
- Power level (asked for: "on par with King class or above Ultimate skills and damage"): the repo has no tier called King class, so the target is the Tensura Ultimate tier and its King-titled Ultimates (Dragon King's Annihilation 150 raw; 60-150 raw band). Attuned Devils and Spirits hit x12 (60-144); Beast Wills and Djinns keep their existing x25 raise (also when that raise is switched off). Against players the PvP hit cap still applies.
- Server checks: an open session (2 min, within 1.5 blocks of where you sat), ownership of every power, slot count, a 30 s cooldown, the element table, one request per 10 ticks. `/meditate status`, `/meditate clear` (operators: `<player>`). SERVER config `nusmp/nusmp-attune-server.toml`; `enabled=false` = the old behaviour.
- NEW: `attune/` (9 files), the client screen, `AttuneRulesTest`, `AttuneSourceScanTest`, self-tests `attune.rules`, `attune.player`, `docs/attunement.md`.
- FIXED: the 3.92.0 smoke list order broke `LateGameScalingSourceScanTest`; the list is now `...,greed,cores,attune,scaling,boss.stats,tier` and that test checks only that `scaling` is listed.
- Not done: slots do not grow with progression yet; no preview picture of the screen; the Spirit Lord counts as neutral.
- Cost: nothing per tick; a few reads per blow; one packet of about 3 KB when the screen opens and one under 300 bytes on confirm, to that player only, rate-limited. Not compiled before CI (the pure rules were checked with javac), not seen in a game.

## [3.92.0] — Boss Cores and four armour families (floor 250 and deeper)
- NEW (asked for: "after floor 250 every boss would drop a material as a core in an armour set type ... make this a system"): every Decennial boss on floor 250 or deeper (either road) pays Boss Cores once per hall: 2 / 3 / 4 / 5 cores at floors 250 / 500 / 750 / 1000. The level picks the family: Aegis, Striker, Wellspring or Ascendant (Wellspring also picks its resource).
- NEW: seven cores and seven armour sets of four pieces (28 pieces), crafted from cores only (helmet 3, chestplate 5, leggings 4, boots 3):
  - Aegis: more max health per piece, and less damage from other mods' damage types (any type outside `minecraft`; add exact ids such as Quenched's Coronzon type in `extraResistedTypes`).
  - Striker: more attack damage per piece for any weapon; 2 pieces: hits deal more; 4 pieces: a second damage type (an extra share of each hit as magic damage, at most 3 a tick).
  - Wellspring (Magicule, Aura, Ki, Nihility): refills that resource each second. Ki is the magicule in this mod, so the Ki set refills magicule, 1.5x for a Saiyan. Nihility has no pool: each second it shortens active skill cooldowns, and 4 pieces wipe one harmful effect.
  - Ascendant (progression): a kill adds a share of the victim's EP to your base EP (capped, nothing for player kills by default). Telesma and Malice (Quenched's mod) are NOT done: no API could be checked, so the bridge only detects the mod and does nothing.
- Set bonuses of different sets share a cap (`maxSetBonusTiers`, 2). SERVER config `nusmp/nusmp-boss-cores-server.toml`, every number configurable; `enabled=false` turns the system off.
- KEPT: the boss relic drop, the loot armour (Drake-Scale, Shadowsteel), relics and every older drop are unchanged.
- NEW: `BossCoreRules` (pure), `BossCoreRulesTest`, `BossCoreSourceScanTest`, `BossCoreAssetsTest`, self-tests `cores.rules`, `cores.items`, `cores.world`, `tools/gen_boss_core_assets.py` (35 icons, 14 layer textures, 28 recipes), `docs/boss_cores.md`.
- Not done: 3D models in Blender for the armour (rule 14): the pieces use vanilla-style layer textures for now. Balance numbers are first guesses.
- Cost: one item drop per boss kill; once a second per player wearing a piece (four slot reads, a few multiplications); no packets, no entities. Not compiled before CI, not seen in a game.

## [3.91.0] — damage grows with the player; grimoires hit harder
- NEW (asked for: "buff the damage ... so they're actually good for late game ... or make them scale with the player"): late-game scaling. Every addon hit a player deals through the balance law grows with that player's max magicule: x1 up to 10,000, +1.25 per tenfold above (x2.25 at 100k, x3.5 at 1M, x4.75 at 10M), at most x6 (reached at 100M). Applied once per hit, before the PvP hit cap (PvP stays capped). Players only: mobs and bosses keep their damage. It reaches grimoire pages, weapon arts, hero weapon skills, Beast Will and Djinn acts, Saiyan, Mana Core, Mana Method, spirit control, Shadow, Storm, Veldanava and more (list in `docs/damage_scaling.md`).
- NEW (asked for: "buff grimoire damage because it seems like it's bad"): grimoire spells x1.75 (a mid page goes from 10-14 to 18-25, level with a weapon art at the same tier).
- SERVER settings (`nusmp/nusmp-server.toml`, `[black_clover]`): `lateGameScaling` (true), `lateGameScalingBaseline` (10000), `lateGameScalingCap` (6), `grimoireDamageMultiplier` (1.75). Off / cap 1 / 1.0 = the old damage.
- Not covered yet: the caster-less book passives, about 29 sites that compute their own EP scale, the legacy `GrimoireMagicSkill`, the god skills, devil and spirit damage that skips the balance law. Grimoire VFX not changed in this release (weakest seen in code: Cotton, Mirror, Plant, Sealing, Thread).
- NEW: `LateGameScaling` (pure), `LateGameScalingTest`, `LateGameScalingSourceScanTest`, self-tests `scaling.rules`, `scaling.live`.
- Cost: a few multiplications and one magicule read per hit; no packets. Not compiled before CI, not seen in a game.

## [3.90.0] — Fenrir reworked to the Norse myth
- REPLACED (owner's pasted Norse-myth text): the Fenrir Beast Will skills are the wolf of the myth instead of God of War's: Fenrir, Devourer of the Gods (Ultimate) and Wolf of Limitless Growth (Unique); passives Limitless Growth (more attack), Hide No Chain Could Hold (armour), Cunning of Loki's Son; actives The Jaws That Took Tyr's Hand (now also bleeds), Leyding and Dromi Snap; finisher Ragnarok: Swallow the Sun (blinds instead of freezing). The will's lore, ability names and incantation follow.
- KEPT: every id, all numbers, the look and the icons, so old saves load unchanged. Table in `docs/beast_skills.md`.
- Cost: none. Not compiled before CI, not seen in a game.

## [3.89.0] — the old Dragon Ball skills are removed from play; Dragon Ball rework plan
- REPLACED (asked for: "remove all the old ones because the new Dragon Ball system is how it's going to be"): the 30 old Dragon Ball skills (15 characters, Unique and Ultimate) are no longer usable. New SERVER setting `dragonBallLegacySkills` (default `false` = removed; `true` restores the 3.56.0 behaviour). A player who still has one forgets it at the next login (one grey message), the `/multiverse dragonball` commands are hidden, and a copy granted by command is inert.
- KEPT (rule 2): the registrations, ids, icons, lang keys, `DbRules`, `DbMoves`, `DbPassives`, the doc and the `skill.db` self-test, so old worlds and Beast Wills (which reuse `DbRules`) load unchanged.
- NEW: `docs/dragon_ball/rework_plan.md`: the five uploaded specs read against the mod (the Saiyan system of 3.56-3.69 already covers most of them), a NEW / REPLACED / KEPT table, six phases, the cost table, and five decisions for the owner. The Saiyan real-race is a written design only (not built).
- NEW: `DbLegacyRemovalTest` (source scan of the switch).
- Cost: 30 lookups per login, nothing per tick, no packets. Not compiled before CI, not seen in a game.

## [3.88.0] — creative tabs by franchise
- NEW (asked for: "creative tabs by franchise"): seven new creative tabs, one per franchise: Black Clover, Tensura, Berserk, Fairy Tail, Magi, Hero Weapons and Other Anime Worlds (every other franchise of the franchise map). Items go into a tab by the franchise map and by id rules (`black_sword_greed*` to Berserk, `beast_will*` and the rank cores to Tensura, `djinn_*` to Magi, grimoires and devil items to Black Clover, the calling gem and crystals to Hero Weapons).
- KEPT: the seven older tabs and their contents are unchanged (an item may show in both). CLIENT setting `visual.franchiseTabs` (`nusmp/nusmp-franchise-tabs-client.toml`, default on); off = the new tabs are empty.
- NEW: `FranchiseTabs` (pure rules) and `FranchiseTabsTest`.
- Not done: a Dragon Ball tab (the saiyan package has no items yet), animated tab icons (the 1.21.1 tab icon is read once; a rotating icon would need a mixin), separate tabs for Beast Wills and devils (they sit under Tensura and Black Clover).
- Cost: none on the server; the tabs are built client-side when the creative menu opens (seven extra builds), no packets, nothing per frame. Not compiled before CI, not seen in a game.

## [3.87.1] — fix: the animated Veldanava icons are back as they were
- FIXED: the builds of 3.86.0 and 3.87.0 did not pass `AnimatedIconsTest`: the polish pass had also filtered the Veldanava still icons, whose stills must stay exact frames of their animation strips with no colour under transparent pixels. Those icons are restored byte for byte from 3.85.2, the copies under `textures/skill/classic/veldanava` are removed, and `tools/icon_polish.py` now skips the whole `veldanava` folder and clears colour under transparent pixels.
- KEPT: everything of 3.87.0 (the redrawn grimoire and Beast Will icons, the 128 px HD copies, the originals under `textures/skill/classic`). Cost: none.

## [3.87.0] — skill icons redrawn with relief, rich backgrounds and gem frames
- REPLACED (asked for: "give the icons a better design, not like a little kid drew them, more detail"): the 195 grimoire and Beast Will icons (every grimoire magic in its active, buff and ultimate icon, and every Beast Will Unique and Ultimate icon) are redrawn by the new `tools/icon_forge.py`: each emblem is a bevelled, lit relief (top-left light, highlights, contour engraving, rim light in the magic colour, soft drop shadow), on a richer background (energy streaks, rune circles with star seals, sparks, rays for the Ultimates) inside an ornate frame with corner gems and edge studs (gold for active and Ultimate Beast Wills, silver for buff and Unique, black iron for ultimate). Same ids, same paths, same 32x32 size.
- NEW: a 128x128 high-detail copy of each of those icons under `textures/skill/hd/<same path>` (not drawn by the game yet: the skill lists of ManasCore take the 32 px path, and drawing the HD copies in the mod's own screens is the next step).
- KEPT: every original icon, whole, under `textures/skill/classic/<same path>`. The 3.86.0 polish pass keeps working for the other icons (it skips the redrawn ones).
- Not redrawn yet: the single unique skills (Gate of Babylon, Six Eyes, Hestia, ...), the Veldanava icons and the Dragon Ball icons (replaced by the Dragon Ball rework). Their shapes are still the old ones with the 3.86.0 polish.
- Cost: none at run time (same 32 px textures); not seen in a game.

## [3.86.0] — skill icon polish pass (first step of the skill-icon upgrade)
- REPLACED (asked for: "upgrade the icons of all my skills, they look ass"): 365 skill icons (grimoire, buff and ultimate icons, Beast Will icons, the unique and ultimate skill icons) get a finishing pass: stronger colour and contrast, light from the top-left with shade to the bottom-right, a soft vignette that holds the eye on the emblem, sharper edges, a dark outer rim. Same ids, same 32x32 size, same paths (the skill lists of ManasCore still draw them).
- KEPT: every original icon, whole, under `textures/skill/classic/<same path>` (the polish always starts from those copies, so running it twice changes nothing more). Not touched: layers (`sym_`, `bg_`, `mod_`), sheets, the animated Veldanava strips, the Dragon Ball icons (replaced with the Dragon Ball rework).
- NEW: `tools/icon_polish.py` (deterministic; `python tools/icon_polish.py`).
- Honest limit: this is a finishing filter, not new drawings. The emblems themselves (for example the beast heads) keep their shapes; redrawing them is the next step of the icon upgrade.
- Cost: none at run time (same file sizes, same textures); not seen in a game.

## [3.85.2] — compile fix for 3.85.1
- FIXED: two dust-particle trails of the Greed forms (Bow lock-on, Dual Blades) called the new theme-based `trail` with a dust option; `trail` has an overload for plain particle options again. No behaviour change.
- KEPT: everything of 3.85.1. Cost: unchanged.

## [3.85.1] — Black Sword Greed passes the repo rules (the 3.85.0 build did not pass its tests)
- FIXED: the sword's effects use the mod's own particle themes (`Fx.spray`, dark tone) instead of vanilla particles; the starvation hit is magic damage, not the starve type (hunger ban); the starvation HUD is listed as a fixed GUI with its reason; the Greed shield is filed as "class table only" in `ShieldSet.CLASS_ONLY` and its model carries no blocking override (it draws as a normal 3D weapon, blocks through the item's own use animation); the smoke list has `greed` before `boss.stats`.
- KEPT: everything of 3.85.0. Cost: unchanged.

## [3.85.0] — the Black Sword Greed and the skill Lord of Gluttonous Greed
- NEW (asked for: "Start building the black sword of greed", from the Berserk of Gluttony blueprint): a one-per-world, soul-bound sword with eight forms (Sword, Bow, Scythe, Shield, Staff, Gauntlets, Spear, Dual Blades, Level Zero), eight tiers opened by devouring, hunger and Half-Starvation, a skill vault, Soul Sever, one Secret Technique per form, and the Ultimate skill **Lord of Gluttonous Greed** (3 modes). Key `R` switches the open forms. `/multiverse greed ...` for operators and the wielder.
- NEW: 8 items with 3D models made in Blender (`tools/blender/black_sword_greed.py`), Tensura engravings per form, Better Combat files for the melee forms, a skill icon, the server config `nusmp/nusmp-greed-server.toml`, tests (`GreedRulesTest`, `GreedSourceScanTest`) and the self-tests `greed.rules`, `greed.world`, `greed.forms`.
- REPLACED: nothing. KEPT: everything else (shared files only got appended lines).
- Cost: bounded, see `docs/items/black_sword_greed.md` (one inventory scan per player per second, at most 16 targets per technique, two small packets, nothing per frame).
- Not seen in a game; CI is the only compile and test check of the Minecraft glue.

## [3.84.1] — fixes for the id rename (the 3.84.0 build did not pass its tests)
- FIXED: the rename of 3.84.0 shortened every `nusmp:` id by a hard-coded 6 letters in a few places (the id is now 17 letters): the relic, hero-kind, marker-kind and faction readers (`Relic`, `HeroKind`, `MarkerKind`, `FactionDef`, `FactionParser`) and the tests that read ids from data files now cut after the colon at the right place.
- FIXED: the rename script had also rewritten the Java package inside test file paths (`"newuniverse", "nusmp"`, `newuniverse\\.nusmp` in patterns); those are back to the package name, so the source-scan tests find their files again (116 files).
- FIXED: the data files under `docs/` that tests read (djinn roster, visual-upgrade lists, Rukh scope, the labyrinth wildcard example) use the new id; the wildcard example folder moved to `data/anime_multiverse`.
- FIXED: the 706 structure templates (`.nbt`, labyrinth rooms, hub plaza, treasure rooms) now name `anime_multiverse:` blocks and loot tables themselves (13,681 names, rewritten with `tools/rename_modid_nbt.py`, so they no longer depend on the old-id alias); the mechanics data was regenerated (its stored hash covers an id); the companion-line check and three case tests learned the longer id.
- KEPT: everything of 3.84.0 (new id `anime_multiverse`, old ids and `/nusmp` still work).
- Cost: none at run time.

## [3.84.0] — the mod id is now `anime_multiverse`
- REPLACED (asked for: "this should be the new id anime_multiverse"): the mod id `nusmp` became `anime_multiverse`: the mod id in `neoforge.mods.toml`, every registry namespace (items, blocks, entities, skills, advancements ... `anime_multiverse:name`), the resource folders (`assets/anime_multiverse`, `data/anime_multiverse`), the language-key segment (`item.anime_multiverse.x`), the mixin config, the command root (`/anime_multiverse ...`) and the debug system properties. Done by `tools/rename_modid.py` (51,000 places in 7,000 files, repeatable).
- NEW (so nothing saved is lost): `migrate/LegacyId` plus a `ResourceLocation` mixin read any id written with the old namespace as the new one, so saved items, skills, components and attributes, data packs and advancement progress still resolve. The old command root `/nusmp ...` still works as an alias of the new one.
- KEPT on purpose (stored data, not the id): the Java package `com.newuniverse.nusmp`, saved-data keys and files that start `nusmp_` (for example `data/nusmp_mega.dat`, `nusmp_wizard`), the config file names `nusmp-*.toml` (your tuned server settings keep loading), game rule names, the jar name `multiverse-of-anime-<version>.jar`.
- Tests: `LegacyIdTest` (old namespace maps, others untouched, folders moved); the client-class source scans still look for the package text `nusmp.client` (the rename script had changed it to the new id, which would have switched those guards off; restored); the grip golden file is regenerated.
- Cost: none at run time (one string comparison per id built).
- Not seen in a game. The migration was not tried on a real old world: CI cannot open one, and the mixin is optional (if a Minecraft update ever changes the constructor it quietly does nothing, and ids written with the old namespace would be missing). Back up worlds before loading them with 3.84.0.

## [3.83.9] — the mod is called Anime Multiverse
- REPLACED (asked for: the pack should be called "Anime Multiverse"): the display name in the mod list is now **Anime Multiverse** (it was "Multiverse"); README title updated.
- KEPT: the internal mod id `nusmp` (changing it would break every save, config file name and asset path), the jar file name `multiverse-of-anime-<version>.jar`, and the in-game texts that say "Multiverse of Anime" (key-binding category, tooltip footer, advancement tab).
- Cost: none (metadata only).

## [3.83.8] — the pipeline doc says what was seen in a game
- CHANGED (docs only): `docs/heroweapon/blender_pipeline.md` now lists what the in-game runs of 3.83.4 to 3.83.7 showed (all 21 base looks in the player's hand in first and third person, on an armour stand and on an item display: textured, lit, none missing) and what is still unseen in a game (the curse looks, the bow's draw stages, the glow in the dark, the classic models, a side view of the hold).
- KEPT: everything in the game.

## [3.83.7] — in-game run: a clean third-person picture
- CHANGED (checking, not gameplay): the run hides the chat for the hero weapon part (the command replies covered the player) and crops the third-person pictures closer.
- Seen in game in 3.83.6, in the player's own hand in first person: all 21 Blender-made hero weapons, textured and lit, none missing, none black.
- KEPT: everything in the game.

## [3.83.6] — in-game run: the client gets its inventory again
- FIXED (checking, not gameplay): the run of 3.83.5 showed the client's inventory empty while the server held the armour relics and the summoned hero weapon. The cause was in the run itself, not in the hero weapons, and the 3.83.6 run confirmed it: the run closes the screens that open on joining with a client-only call, the server still held Tensura's reincarnation menu open for the player, and so it sent inventory changes for that menu only. The run now closes the server's menu for the player and sends the whole inventory again before it dresses the player and before the hero weapons. (This also explains why the worn armour relics were never in this run's pictures before.)
- Seen in game in 3.83.5 (item display and armour stand): all 21 Blender-made hero weapons draw textured and lit, with no black or missing faces.
- KEPT: everything in the game.

## [3.83.5] — in-game run: the client's own inventory is logged, the item display is larger
- CHANGED (checking, not gameplay): the run of 3.83.4 gave the first real in-game pictures of the Blender-made hero weapons (on an armour stand and an item display: textured, lit, no missing faces). It also showed that after a summon the SERVER holds the weapon in the selected slot while the CLIENT's hand is empty. The run now also logs the client's copy of the inventory, to tell a missing sync from a wrong slot, and draws the item display twice as large.
- KEPT: everything in the game.

## [3.83.4] — the in-game run explains itself, and shows each hero weapon on an armour stand
- CHANGED (checking, not gameplay): the run of 3.83.3 bound and summoned every weapon (the game said so), but the hand stayed empty and the log did not say why. The run now writes what the server holds after each summon (game mode, bond, selected slot, every stack) and commits those lines as `docs/previews/ingame/hero_log.txt`. Beside the view it also puts an armour stand and an item display holding the same weapon: the hero rules only act on players, so the model is seen in a hand whatever the bond does.
- KEPT: everything in the game.

## [3.83.3] — the in-game screenshot run bonds the player to each hero weapon
- FIXED (checking, not gameplay): the run of 3.83.2 still showed empty hands. A hero weapon given as a plain item is wiped from a player who is not bound to it, in creative mode too. The run now does what a player does: for each weapon it releases the bond, binds the player to that weapon and summons it (`/multiverse hero release | bind | summon`), in survival mode, then takes the two pictures.
- KEPT: everything in the game.

## [3.83.2] — the in-game screenshot run actually shows the hero weapons
- FIXED (checking, not gameplay): the first in-game run of 3.83.1 showed no weapon. A survival player without a bond may not hold a hero weapon (the hero system took each one away again), and the undead summoned earlier in the run stood in front of the camera. The run now switches to creative mode for this part (there a hero weapon is a plain item), removes the other entities, clears the chat, and crops wider.
- Also noted: the build of 3.83.0 compiled and passed its tests, but its release step was refused by GitHub (403), so 3.83.0 has no release of its own; 3.83.1 and later contain it.
- KEPT: everything in the game.

## [3.83.1] — the hero weapons get looked at in a real game
- NEW (checking, not gameplay): the CI client screenshot run (`.github/workflows/clientshot.yml`, `client/debug/ClientShot.java`, only for a commit marked `[clientshot]`) now puts each of the 21 hero weapons in the player's main hand and photographs it in third and in first person. The run tiles the pictures into two contact sheets and commits them to the pushed branch as `docs/previews/ingame/hero_third_person.jpg` and `hero_first_person.jpg`, so the Blender-made models can be judged as the game draws them instead of on the software preview only. For that one step the workflow's permission is `contents: write`; it writes nothing but those two files.
- KEPT: everything in the game. No model, rule, packet or setting changes; the driver only runs with `-Dnusmp.clientshot=1`.

## [3.83.0] — the curse looks of the Legendary Weapons, made in Blender
- REPLACED (follows from "use blender to make these weapons": a cursed Legendary Weapon no longer drops back to the older style): the four **curse looks** and the cursed bow's three draw stages are now the Blender models of 3.80.0 turned cursed. **Sword of Greed**: black iron with hooked teeth on both edges, a scorched core with gold runes and cracks of gold light, thorned horns for the guard and a gold slit-pupil eye for the stone. **Shield of Wrath**: black plate with rings of fire, red runes, jagged cracks, an eye under six claws and twelve hooked horns round the rim. **Spear of Lust**: a narrower black head with a magenta rune core and edge barbs, a thorned vine of light up the shaft, two hanging chains. **Bow of Pride**: black limbs with a violet line of light, a horn at each tip, dark feathers, a violet eye and a spiked crest; the string and arrow are violet light.
- KEPT: the old curse looks, complete (`weapon_meshes/classic`, `textures/entity/weapon/classic`); the client setting `classicHeroWeaponModels` now restores them together with the old base looks. Ids, lengths, `place`, `grip` and `glow` lines are identical to the old curse files; the base looks are byte-identical to 3.82.0.
- Cost: client drawing only. Quad lines: sword 2265, shield 2745, spear 2256, bow 2197 (2299 drawn); cap 3000.
- Preview: `docs/previews/blender_weapons/legendary_curse.png`. Known: the cursed shield's rim has 32 sides instead of 40 (the quads went to the horns). Not seen in a game.

## [3.82.0] — the last twelve hero weapons made in Blender: the Seven Star Weapons, carriage, book, mirror, instrument, sewing set
- REPLACED (asked for: "use blender to make these weapons"): with this release **all 21 hero weapons are made in Blender**.
  - Seven Star: the **hammer** (eight-sided navy barrel banded in gold, a fire ring and the seven stars of the Dipper on each face), **axe** (bearded crescent with an edge of teal light and a constellation, spiked poll), **staff** (gold crescent with seven stars over a ring holding a blue crystal), **claw** (three long blades with a line of fire each, amber stone ringed by stars), **gauntlet** (articulated fist with gold knuckle spikes and a starred back plate), **whip** (barbed lash, violet crystal in a gold cage, star guard) and **projectile** (faceted teal crystal blade with glowing runes, crescent guard, two floating shards).
  - Vassal: the **carriage** (gold-tyred wheels with lit hubs, a blue belt with a star, a hipped roof with a baked star map, lantern and plumes), **book** (tooled navy leather, gold frame, a sun mount round a blue stone, gilt runes, three lit loose pages), **mirror** (heavy silver rim with a pearl channel, leaf crest over a cyan stone, engraved back, twisted handle), **instrument** (amber violin with lit purfling, f-holes, a spiral scroll, lit strings and a bow) and **sewing set** (silver spool of magenta thread on a dimpled thimble, a clawed purple stone, a long needle with lit silk wound up it).
- KEPT: the models of before 3.79.0 (client setting `classicHeroWeaponModels`), icons, item models, ids, part names (the carriage's mesh contract still passes), the worn layout of the claw and gauntlet, every length and `place` line. The grip moved a hair on two: mirror 0.206 to 0.216, sewing set 0.185 to 0.188 of the length; the Seven Star Weapons keep their grip lines exactly.
- Cost: client drawing only. Quad lines: hammer 2068, claw 1470, axe 1528, whip 1713, staff 1614, gauntlet 1591, projectile 1305 (its thickened copy 1454), carriage 2736, book 1650, mirror 2410, instrument 1664, sewing set 2208 (cap 3000).
- Scripts `tools/blender/seven_star.py`, `vassal_b.py`; previews `docs/previews/blender_weapons/`. Known: the book's page edges bake as a speckle, not clean lines. Not seen in a game.

## [3.81.0] — five Vassal Weapons made in Blender: katana, scythe, fan, harpoon, chain
- REPLACED (asked for: "use blender to make these weapons"): the in-hand models of the Vassal **Katana, Scythe, Fan, Harpoon and Chain** are now made in Blender like the Legendary Weapons of 3.80.0. The katana has a baked wavy hamon, a dark groove with a pink line of light, a cherry-blossom guard and a diamond-wrapped grip with a tassel; the scythe a blued-violet core with runes following the curve, a finned gold spine and a lit halo round its stone; the fan a navy leaf painted with a moon and plum blossoms inside a lit cyan rim; the harpoon a lightning bolt glowing in its head and two pairs of barbs; the chain a banded, spiked drum on stadium links.
- KEPT: the models of before 3.79.0 (client setting `classicHeroWeaponModels`), icons, item models, ids, and the exact length, grip and `place` line of every weapon. The Seven Star Weapons and the other five Vassal Weapons still have their 3.79.0 models; their Blender versions follow.
- Cost: client drawing only. Quad lines: katana 1406 (its thickened copy 1578), scythe 2140, fan 1453, harpoon 1661, chain 2266; all below 3.79.0.
- Script `tools/blender/vassal_a.py`; preview `docs/previews/blender_weapons/vassal_katana_scythe_fan_harpoon_chain.png`. Not seen in a game.

## [3.80.0] — the four Legendary Weapons, made in Blender
- REPLACED (asked for: "use blender to make these weapons"): the in-hand models of the **Legendary Sword, Shield, Spear and Bow** (and the bow's three draw stages) are now modelled, unwrapped and baked in Blender instead of built by code. The sword has a blued blade core with glowing runes between gold lines, a triple feather guard and a clawed blue stone; the shield a blued band of 24 glowing runes, a gold compass star, eight rim stones and a stepped boss round the green stone; the spear a blued rune head, two pairs of swept blades and a clawed red stone; the bow pearl limbs with a baked line of light, a feathered riser and an amber stone.
- NEW: the Blender pipeline, `tools/blender/` (`bl_lib.py`, `legendary.py`): Blender runs as a Python module, models with its own modifiers and text objects, shades with real materials, unwraps, and bakes the lit surface and every bake-only detail (blade cores, inlays, runes) into the 512 px skin and the glow skin with Cycles; the mod's own mesh writer still writes the mesh file. Doc: `docs/heroweapon/blender_pipeline.md`.
- KEPT: the models of before 3.79.0 (client setting `classicHeroWeaponModels`), the curse looks, icons, item models, ids, the length, grip and `place` of every weapon. The Seven Star and Vassal Weapons still have their 3.79.0 models; their Blender versions follow.
- Cost: client drawing only. Quad lines: sword 1524, shield 2294, spear 1177, bow 1744 (1846 drawn), all fewer than or equal to 3.79.0; the detail is in the skin.
- Previews: `docs/previews/blender_weapons/`. Not seen in a game.

## [3.79.0] — the hero weapons look better: all 21 remodelled
- REPLACED (asked for: "I want to make the weapons look better"): the in-hand models of **all 21 hero weapons**: the 4 Legendary Weapons (sword, shield, spear, bow with its three draw stages), the 7 Seven Star Weapons (hammer, claw, axe, whip, staff, gauntlet, projectile) and the 10 other Vassal Weapons (katana, scythe, fan, harpoon, chain, carriage, book, mirror, instrument, sewing set). Bolder silhouettes, heavier heads and guards, layered ornament, larger glowing gems and lit edges: the sword has a broad blade and a swept winged guard, the shield a rune ring and rim gems, the spear a winged head with lugs, the bow feathered limbs; the hammer and staff carry star rings, the katana a tassel, the scythe a spined blade, the fan a dark lit leaf, the chain a banded spiked head.
- KEPT: the old models, complete (`weapon_meshes/classic`, `textures/entity/weapon/classic`). New client setting `classicHeroWeaponModels` in `nusmp/nusmp-heroweapon-client.toml` ([models], default off) draws them again; it only changes the look. Also kept: the 16x16 inventory icons, the curse looks of the Legendary Weapons, every id, size class, grip and engraving.
- This is the code-built pass. The owner has since asked for the weapons to be made in Blender; that pass follows as its own release and replaces these models (the classic set stays).
- Cost: client drawing only, no server or network change. Worst mesh 2784 quad lines (the shield), all under the 3000-quad cap.
- Before/after sheets: `docs/previews/legendary_weapons/`, `docs/previews/seven_star_weapons/`, `docs/previews/vassal_weapons/`. Docs: `docs/heroweapon/art_hart1_v2.md`, `art_hart2_v2.md`, `art_vassal_v2.md`. Not seen in a game.

## [3.78.1] — the four Legendary Weapons always stay on top
- FIXED (the owner's rule): since 3.74.0 the Seven Star and Vassal Weapons out-damaged the Legendary Shield, Sword, Spear and Bow. A Legendary wielder now gets `vassalFactor x legendaryMargin` (default 25 x 1.5 = 37.5) from the same power hook, on top of the hero weapon buff's Holy factor: 450 times a bare blow at level 1 against the Vassal Weapons' 200. New setting `legendaryMargin` in `nusmp/nusmp-power-server.toml`; it can not be set under 1.1, so no setting puts a Vassal Weapon ahead.
- KEPT: every other number; the PvP hit cap. Tests: `PowerRulesTest`, self-test `power.rules`.

## [3.78.0] — Beast Will heads: fierce faces instead of cartoon ones
- REPLACED (asked for: the Beast Wills "look ass"; second pass after 3.76.0): **the heads of all 27 Beast Will forms**. Every head now has a projecting muzzle or snout, a separate open lower jaw with fangs, cheek wedges, slanted brow ridges over narrow glowing eyes and a sloped forehead: long muzzles for the wolves and the fox, sabre fangs for the panther and the lion, a wedge snout with a nose horn and jaw frill for the dragons, forked tongues for the serpents, tusks for the boar, a nose ring for the Minotaur, a hooked beak for the Wind-Skimmer. The cartoon faces are gone: the Kraken has slit eyes and hanging arms, the Hafgufa a tusked maw, the Elderwood a bark mask. The side heads of Cerberus, Hydra, Typhon, Yamata and Scylla are real heads.
- Silhouette: shorter feet and paws, a visible hock on the digitigrade legs, a ridge down the back, slightly thicker tails. The figure is NOT taller or leaner: the form wraps the player's own body.
- KEPT: the old look (`bwf_<stem>_v1`, client setting `beastwill.classicForms`), untouched; all ids, pieces, bones, clips and caps. Worst will now 352 cubes / 1672 quads (was 384 / 1976: hidden faces are no longer written).
- Before/after with head close-ups: `docs/previews/beastwill_look/heads_1.png` to `heads_3.png`. Doc `docs/beastwill_look.md`. Client drawing only; no server change.

## [3.77.0] — the spiral aura remade as a flame aura; the devil shows itself
- REPLACED (asked for: "remove or remake this effect, I don't like it, and any ability that uses it"): the `SPIRIT_AURA` picture. The blue spiral glyphs circling the head are gone; it is now a rising aura in the caster's colour: flame tongues from the feet past the head, a brighter core, climbing sparks, a breathing body glow, a rune band and a pulse on the ground. One shared effect, so about fifty abilities change at once (the grimoire empower pages, Spirit Dive, the Anti-Magic forms, the Forbidden pages, the Salamander link, the Black Bulls and Golden Dawn arts, the Hero Gauntlet / Scythe / Katana buffs, avatar evolution and naming, Ban's focus, the Spirit Lords ...). Before/after: `docs/previews/spirit_aura/before_after.png`. Doc `docs/spirit_aura.md`.
- NEW: at the end of a devil's ritual **the devil itself appears**: a shadow with burning eyes over its sigil, in its colour, three blocks in front of the caller while the offer is open. On signing, the signer wears the devil whole for three seconds (markings, horns, wings, the union glow) with the devil's shadow settling on them.
- FIXED: the devil HUD could miss a change of the assimilation level for the ten new attributes (the change-detection key gave the attribute three bits; it has five now).
- KEPT: the shape's id, colour, size and duration, so nothing that sends it was edited; the other pictures of the aura layer.
- Cost: client drawing only for the aura (252 of its 400 vertex budget, fewer at lower particle settings); two more effect packets per devil ritual.

## [3.76.0] — devils of eight anime worlds, each with its own ritual; Beast Will look pass
- NEW: **devils of many worlds** (`/devil worlds`, or the new line on the Infernal Contract's menu): 26 devils from Black Clover, Chainsaw Man, Black Butler, Blue Exorcist, Tensura, Dororo, Berserk and Fairy Tail. Each world has its own ritual, its own summoning and its own kind of price: the Devil-Binding Ritual's four blows inside the devil circle, a bargain of flesh with a maw rising from a pool of hands, a Faustian seal on the right eye under falling black feathers, a Tamer's circle of paper and blood that turns on a weak will, a Daemon summoning through a gate with an offering and a name, a pact in the Hall of Hell paid in body and repaid in riches, the Behelit's Eclipse under a black sun, a Book of Zeref whose letters lift off the page. The devil then offers a contract in chat (**[Sign]** / **[Refuse]**); a signed one is a normal Devil Contract (key, assimilation, union, markings). Sources and what was dropped (High School DxD) are in `docs/devil_worlds.md`.
- NEW: **the attribute acts in a fight** (the piece 3.48.0 left open): from 20 % assimilation the host's blows deal extra damage and carry the attribute's effect, once a second (17 attributes: Gravity crushes, Anti-Magic strips protections, Soul feeds the host ...). Ten attributes and three sacrifices (Flesh, Soul debt, Branded) are appended.
- NEW: settings `devil.worlds.enabled`, `devil.attribute.combatEffects`, `devil.attribute.effectScale` in `nusmp/nusmp-devil-server.toml`.
- REPLACED (asked for: "visual look ass"): **the look of the 27 Beast Will forms**: palettes with real darks and mid tones, half the texture noise, a fitted V-shaped body with slimmer limbs, nine shoulder kinds / four collars / six chest emblems chosen per beast, bigger signature features (Dragon horns and wings, Lion mane, wolf ruffs, Minotaur horns, Pegasus wings, three Kitsune tails). The old look is KEPT as `bwf_<stem>_v1` behind the client setting `beastwill.classicForms`. Before/after: `docs/previews/beastwill_look/`. Doc `docs/beastwill_look.md`.
- FIXED: 3.75.0 did not compile (`DjinnWeaponService` named a class it had not imported); this build carries 3.74.0 and 3.75.0.
- KEPT: the grimoire pact and its four devils, the Infernal Contracts, every 3.48.0 number; all Beast Will ids, pieces, animations and caps (worst will still 384 cubes / 1976 quads).
- Cost: a ritual is at most 6 effect packets and a distance check a tick for 4 to 10 seconds, one per player; no entity, block change, world scan or static collection (pinned by `DevilSourceScanTest`); the attribute is one multiplication a second on the damage event. Tests `DevilWorldsTest`, self-test `devil.worlds`.

## [3.75.0] — a Djinn's magic is drawn in its own element
- NEW: each of the eight kinds of Djinn magic has its own look (`DjinnLook`): Heat embers and fire pillars, Lightning sparks and bolts from the sky, Water droplets and crashes, Wind gales and tornadoes, Life leaves, blooms and roots, Strength rock, Sound rings, Light rays and pillars. The Extreme Magic gets a field while it charges and an element effect for every strike; equipping and the metal vessel's techniques get an element impact; every ring, line and aura uses the element's particles dyed in the Djinn's colour. Until now all 36 Djinn used the same white-gold Rukh. Preview: `docs/previews/djinn_look/djinn_elements.png`.
- NEW: server setting `[djinnLook] typedVfx` in `nusmp/nusmp-djinn-bind-server.toml` (true; false = the old look).
- KEPT: every number and timing of the spells, the white Rukh flashes, the Dark Djinn's black Rukh.
- Cost: the same particle counts as before; at most about 10 mesh-effect packets per Extreme Magic casting, 1 per equip or technique impact, all through the effect budget. Tests `DjinnLookTest`, self-test `djinn.look`. Doc `docs/djinn_look.md`.
- This build also carries 3.74.0 (below), whose own build failed on the order of the smoke list (`boss.stats` must stay last before `tier`).

## [3.74.0] — Djinns, Beast Wills and Vassal Weapons 25 times stronger
- NEW: one server-side power raise (`power/`, `nusmp/nusmp-power-server.toml`, `[power]`): a player whose **Djinn is out** (Lesser Summon and up), who **holds a Beast Will phase**, or who has a **Seven Star / Vassal Weapon out** deals `djinnFactor` / `beastWillFactor` / `vassalFactor` (default 25 each) times the damage, on blows, spells, techniques and arrows alike. Several at once: the largest factor, never the product. Against players the raised blow is held at the existing PvP hit cap (40 % of the victim's maximum health). A Djinn bearer or Beast Will holder also takes `damageTakenFactor` (0.5) of every blow. `enabled = false` restores 3.73.0.
- NOTE: the Vassal factor sits on top of the hero weapon buff, so Vassal Weapons now out-damage the four Legendary Weapons (which this release does not touch); `holyExtraFactor` in `nusmp/nusmp-heroweapon-server.toml` raises those.
- KEPT: every base number of the three systems, the relic balance law, PvP and boss caps.
- Cost: the damage event only; two attachment lookups and one multiplication per player-dealt blow; no tick, packet or state. Tests: `PowerRulesTest`, self-test `power.rules`. Doc: `docs/power_raise.md`.

## [3.73.0] — Crystal of Release, "do you want to equip it?", anime-strength hero weapons
- NEW: **Gneiss Crystal** (`nusmp:gneiss_crystal`) — shaped recipe: quartz at the corners, polished deepslate on the edges, an amethyst shard in the middle.
- NEW: **Crystal of Release** (`nusmp:release_crystal`) — for regular players, no operator needed: the Gneiss Crystal in the MIDDLE of the grid (the item tag `#nusmp:gneiss_crystals`: our own `nusmp:gneiss_crystal`, plus `tensura:gneiss_crystal` and `tensura_lower:gneiss_crystal` when those mods have one; a data pack can add the exact id of the owner's mod to that tag), Tensura high-quality magic crystals at the corners and medium-quality magic crystals on the edges. Right click once: it asks (names the weapon, what is lost); right click again within 30 seconds: the hero or vassal weapon is released through `HeroBonds.release` (loan ends, a unique Holy Weapon is freed, forms and client told) and ONE crystal is spent. Refused while the curse holds the wielder. Works whatever `abandonAllowed` says (that one switches the command).
- NEW: **"Do you want to equip it?"** — a Calling Gem or Vassal Seal that has finished its ritual no longer binds at once: chat shows what the weapon is and two clickable choices, **[Equip it]** (`/multiverse hero accept`) and **[Not now]** (`/multiverse hero decline`), open 30 seconds; the gem is kept until the player accepts, and the gates are checked again on accept. New server setting `[gem] confirmEquip` (default true; false = the old instant bind).
- NEW: **anime strength** (`nusmp/nusmp-heroweapon-server.toml`, `[heroweapon.buff]`): `animeDamageFactor` (default 2.0) times `1 + animeLevelBonus * level / 100` (default 1.0, so a level-100 weapon doubles it again) on the damage every hero and vassal wielder deals, and `animeDamageTakenFactor` (default 0.75) on the damage they take. On top of the 3.55.0 buff, a level-1 Holy wielder deals 4 x 1.5 x 2 = 12 times, a level-100 one 24 times, and the Shield wielder takes 0.2 x 0.75 = 0.15 of every blow. Bosses still obey the boss damage cap. Set the two factors to 1.0 / 0 for the 3.72.0 numbers.
- KEPT: `/multiverse hero abandon`, operator `release` and `registry clear`, every gem, Seal and fragment recipe, all existing weapon models.
- NOT in this release: new weapon models (the 21 weapons keep their current models; a model pass is a separate release).
- Cost: no per-tick work. The equip question is one map entry per asking player (UUID, pruned on every call, capped at 64, 30 s), one chat line per finished ritual, no packet of its own. The strength change is a multiplication on the existing damage event. Tests: `HeroBuffTest` (anime factor), `HeroAbandonRulesTest` (the 30 s window both questions share); the `hero.gem` self-test checks that a finished ritual with the question on binds nothing and keeps the gem.

## [3.72.0] — a player can give up their own hero weapon
- NEW: **`/multiverse hero abandon`**, then **`/multiverse hero abandon confirm`** within 30 seconds: you give up your own hero weapon. It goes through the same release an operator uses, so the weapon is put away, a unique Holy Weapon is freed in the register for someone else, and the forms and the client are told. Its level, forms and mastery are lost for good, which is why it asks first. Refused while the curse holds you, and when the new server setting `abandonAllowed` (config `nusmp/nusmp-heroweapon-server.toml`, group of the core settings, default true) is off.
- KEPT: the operator's `/multiverse hero release <player>` and `/multiverse hero registry clear <weapon>`, unchanged.
- Cost: a map lookup per command; one game-time tick per asking player in a UUID-keyed map, pruned on every call and capped at 64. No packet of its own. Test `HeroAbandonRulesTest`; the `hero.rules` self-test also checks the window.
- Not seen in a game; Gradle not run locally. If you meant a different way to remove hero weapons (for example taking a weapon away from another player without being an operator, or removing a gem or curse from a weapon), tell me which and it is a small follow-up.

## [3.71.0] — Saiyan power-up, animated: body animation, ray burst, tremor and wind, all eased
- NEW: **the power-up is animated.** When a form starts the Saiyan's body plays a new clip, `saiyan_charge` (2.3 s, through the existing cast-animation system): a crouch with the fists drawn back, the arms pulling in while the whole body trembles harder and harder, a snap open (chest up, arms thrown out, a small rise) on the same tick as the flash, a hold while the tremor dies away, then a settle into a power stance. Every span is eased in 0.05 s steps; it starts and ends near rest, and the engine's fade in (3 ticks) and fade out (6 ticks) join it to the normal pose.
- NEW: **ray burst** behind the Saiyan (new texture `saiyan_burst.png`): a white-hot core and long rays, two layers turning against each other, that swell with the gathering, flare at the burst and fade out softly by tick 64. It sits a little behind the body so the body stays in front. Not drawn from the owner's own camera.
- NEW: **tremor**: the aura flames and the haze shake with the effort while the power gathers and for a moment after the burst. **Rising wind**: eight streaks climb round the body from the ground to above the head.
- CHANGED (smoother): the flash used to jump from 0.25 to 1 at the burst, it now rises over three ticks; the aura starts growing from nearly nothing instead of from a third of its size. Every envelope (flash, burst, tremor, wind, column of light) is continuous and 0 at both ends, pinned by `SaiyanChargeClipTest`.
- New client setting `chargeAnimation` (group `[saiyan]` of `nusmp/nusmp-saiyan-look-client.toml`, default true): false keeps the normal body pose. `chargeUp` still switches the effects. Looks only; the server never reads them.
- Cost: one small packet to the players who can see the Saiyan when a form starts (the clip name); no new entity, no new server work. Client: at most 2 burst quads and 8 wind quads more than before (143 -> 153 of the 190 budget in the worst form; the light version beyond 32 blocks adds 1 + 4), nothing beyond 64 blocks.
- REPLACED: nothing (the flash timing and the aura growth were retuned, see above). KEPT: every other part of the charge-up, the armour, the forms and every number.
- Not seen in a game; Gradle not run locally. The previews are mockups: the stick figures and the front view cannot show the forward swing of the arms or the real camera. Not included: tinting the sky, and posing the head.

## [3.70.0] — Adaptability (new Unique skill) and Saiyan techniques III (Dragon Fist, God Bind, Ki Deflection, Energy Transfer)
- NEW: **Adaptability**, a toggled Unique skill, written fresh in our code using the Tensura More Skills jar as a reference for how it should behave. Each *kind* of damage you take adds a stack (at most 16 kinds tracked); every stack lowers that kind of damage a little (0.714% per stack by default) down to a floor of 75% of the original, and each new stack trains the skill. After 25 Severance hits you become immune to Severance. Tensura resistance skills learn about 3.45 times faster (5.85 times once Adaptability is mastered). Every 100 ticks each learned, unmastered skill gets a little mastery (+0.5, +2.0 once mastered; at most 24 skills per pass). Obtain with `/multiverse adaptability give <player>` (op level 2) or Tensura's own `/tensura edit <p> ability grant nusmp:adaptability`. Server config `nusmp/nusmp-adaptability-server.toml` (every number, plus `enabled`). Doc `docs/adaptability.md`.
- NEW: **Saiyan techniques III** (keys Numpad 1 to 4): **Dragon Fist** (close-range golden finisher, unlocked by martial training), **God Bind** (Son Goku, short ranged immobilise for Ki; bosses and strong foes break free sooner; player targets only where PvP is allowed), **Ki Deflection** (a timed window that turns thrown and shot projectiles back; bounded query, at most 8 handled per pulse), **Energy Transfer** (give a nearby ally limited Ki, capped and on a cooldown). All decided on the server; 25 new settings in the Saiyan config group `[techniques3]`. Doc `docs/saiyan_tech3.md`.
- Cost: no new packets and no spawned entities. Adaptability: one skill-map lookup per hit for non-holders; for holders a copy of at most 16 entries; one mastery pass of at most 24 skills per 100 ticks. Techniques: idle is one comparison per tick; Dragon Fist at most 8 steps of about 10 particles; God Bind 2 velocity writes per tick on one foe; Ki Deflection one projectile query every second tick for at most 20 s; Energy Transfer one player query per use.
- NEW lang lines, a skill icon, self-tests `adaptability.rules`, `saiyan.tech3.rules`, `saiyan.tech3.player`, tests `AdaptabilityRulesTest`, `AdaptabilitySourceScanTest`, `SaiyanTech3RulesTest`, `SaiyanTech3SourceScanTest`.
- REPLACED: nothing. KEPT: every earlier skill, technique, key and number (the new Saiyan ops are appended after Meteor Combination).
- Not seen in a game; Gradle not run locally (CI compiles). Tensura's severance and skill-learning helpers are reached by name and switch themselves off with one log line if the names differ. Not in this release: the Extermination Blade (needs its own 3D model and engravings), the Mahoraga ultimate, a client painter for the Dragon Fist dragon (server particles only), Ki Blasts and Kamehameha cannot be deflected (they are rays), Giant Avatar and Afterimage (next).

## [3.69.1] — fix: the Saiyan look table broke a source-scan test (the 3.69.0 build could not pass)
- FIXED: `SaiyanLook`'s table of 16 rows is now a plain list instead of a static map, so `SaiyanSourceScanTest.noStaticPlayerAndEveryPerPlayerMapIsKeyedByUuid` passes. No behaviour change: same looks, same lookups. This release is the first build that carries the 3.69.0 Saiyan look.

## [3.69.0] — Saiyan look: battle armour, flame aura, glowing eyes, fur and tail, and a big charge-up (no hair)
- NEW: **Saiyan battle armour** forged onto the body when a form starts and shattered when it ends: white breastplate with a navy lower lame and a gold crest, stepped shoulder pads, gloves and boots with gold bands, gold hip guards that sway, a scouter with a glowing lens over the left eye, and cyan energy seams that take the colour of the form. Real 3D pieces (9 models with glow maps, 89 cubes in all), the same engine as the Flame armour.
- NEW: **Aura**: tall flame tongues in two rings round the body, a soft column of the form's colour behind them, a slow ring on the ground, and lightning in the stronger forms (Super Saiyan 2 and 3, Blue and Ultra Instinct upgrades, Limit Breaker). Glowing eyes in the form's colour, drawn only when the face turns to the camera.
- NEW: **Super Saiyan 4 forms** get red (or pink for the Limit Breaker) fur over the body and a swaying tail instead of the armour.
- NEW: **Charge-up** when a form starts (46 ticks, bigger for the stronger forms): rocks lift off the ground, streaks of energy are pulled into the chest, cracks spread over the ground, then a flash, a column of light shoots up and two shockwave rings run out. The aura grows in with it.
- **Hair is not drawn** (on hold at your request); the hair maths stays in `tools/saiyan_look_parked/`.
- Client settings in `nusmp/nusmp-saiyan-look-client.toml`, group `[saiyan]`: `looks` (false restores the old plain particles), `armour`, `chargeUp`, `fullDetail`. Looks only; the server never reads them.
- Cost: the server sends one small packet a second per transformed Saiyan to the players who can see them (none for a Saiyan with no form). On a client a Saiyan in full detail draws under 190 quads at the busiest moment of the charge-up plus the nine armour pieces; beyond 32 blocks the light version (about a fifth), beyond 64 blocks nothing. No allocation per frame. Tests `SaiyanLookTest`, `SaiyanLookSourceScanTest`, smoke key `saiyan.look.rules`. Doc `docs/saiyan.md`.
- REPLACED: nothing (before this a transformed Saiyan only had a few server particles, which are kept). KEPT: every form, rule and number.
- Not seen in a game; Gradle not run locally (CI compiles). The previews are mockups, not the game's renderer. Not in this release: hair, new sounds, God Bind, Dragon Fist, Giant Avatar (next).

## [3.68.0] — Magic Knight system: Mission Board, conduct, Star Awards Festival, the nine squad styles
- NEW: **Mission Board** `/multiverse mission` (`take <1-3>`, `status`, `abandon`): three offers a day scaled to your rank (hostile creatures, undead, arthropods, raiders); your kills count by themselves; finishing pays gold stars. One at a time, 30 minutes, 5 a day, no penalty for abandoning.
- NEW: **Conduct**: a killed villager or trader gives 1 black star, a killed squadmate 2, at most once a minute.
- NEW: **Star Awards Festival**: every 28 in-game days the standings are announced and the online members of the top three squads get 5 / 3 / 1 gold stars (`/multiverse squad awards` holds one at once, admin).
- NEW: **Squad styles**: `/multiverse squad style <style>` gives a squad the name, colour, captain and line of one of the nine squads of the anime (Golden Dawn, Silver Eagle, Crimson Lion Kings, Blue Rose Maidens, Black Bull, Aqua Deer, Green Praying Mantis, Purple Orca, Coral Peacock). Cosmetic.
- Server settings in `nusmp/nusmp-multiverse-server.toml`, groups `[board]`, `[conduct]`, `[awards]` (each has an `enabled` switch).
- Cost: no tick work; one event per creature a player kills; the festival check every 10 seconds. Tests `KnightSystemRulesTest`, `KnightSystemSourceScanTest`, smoke keys `knights.rules` and `knights.player`. Doc `docs/magic_knights.md`.
- REPLACED: nothing. KEPT: ranks, stars, squads, the Wizard King, the ceremony, mission stars from advancements.
- Not seen in a game; Gradle not run locally (CI compiles). The wiki pages could not be fetched (hosts blocked), so the squad facts come from search summaries (see the doc). Not in this release: the Entrance Exam, squad hideouts, captain powers, a graphical board, offline festival payouts.

## [3.67.0] — Gold stars from missions, automatically
- NEW: finishing a **mission** (any `nusmp:` advancement shown in the advancement tree, i.e. the questline) now gives **gold stars** by itself: a task 1, a goal 2, a challenge 5. Each mission pays **once per player** (a revoked and re-earned mission pays nothing). The stars go through the same path as the admin command, so the social-class bonus, grimoire mastery, squad score, automatic promotion (one class per 10 net stars) and the Wizard King count all follow.
- Server settings in `nusmp/nusmp-multiverse-server.toml`, group `[missions]`: `enabled`, `starsTask`, `starsGoal`, `starsChallenge` (each 0..100) and `exclude` (advancement paths, or folders with a trailing `/`; `root` by default).
- A chat line "Mission complete: <title> +N gold stars" and the usual action-bar star message.
- Cost: one event per advancement a player earns, no tick work, no packet of its own; the paid list holds at most 4096 ids in the player's profile. Tests `MissionStarRulesTest`, smoke keys `missions.rules` and `missions.player`. Doc `docs/mission_stars.md`.
- REPLACED: nothing (`/multiverse stars add` still works). KEPT: everything else.
- Not seen in a game; Gradle not run locally (CI compiles). With the shipped advancements (249 tasks, 144 goals, 60 challenges) the stars add up to about 840, so a player reaches Senior 1st Class (140 stars) after a sixth of them; raise `starsPerClass` if that is too fast. Stars are not given for advancements finished before this update.

## [3.66.0] — Saiyan techniques II: Ki Barrier, Instant Transmission, Spirit Bomb, Meteor Combination
- NEW: **Ki Barrier** (any awakened Saiyan, key `]`): a shield that soaks a pool of damage (60, up to three times that with Battle Power) for 8 seconds; what it cannot soak goes through.
- NEW (Son Goku): **Instant Transmission** (key `\`): teleport to the creature you look at (a player only if an ally) or blink where you look; no fall damage on arrival, never into an unloaded chunk.
- NEW (Son Goku): **Spirit Bomb** (hold `[`, release): gather energy, faster and stronger for every living friend nearby (animals, villagers, allied players, at most 24), then throw it where you look; it lands after a travel time and blasts every foe in the radius. No block damage.
- NEW (Son Goku): **Meteor Combination** (key `;`): lock onto a foe and rush it with 8 timed strikes, the last one three times as strong.
- Server settings in `nusmp/nusmp-saiyan-server.toml`, group `[saiyan.techniques]` (one switch `enabled`; every number is a setting). 4 rebindable keys, 15 text lines, ops 13 to 17 of the Saiyan packet (range-checked and rate limited, a Spirit Bomb release is never dropped).
- Cost: no entity spawned, no block touched, no chunk loaded; Spirit Bomb one query a second while gathering plus one for the blast (at most 64 creatures); Instant Transmission one raycast, one query, at most 12 box checks; Meteor Combination at most 16 strikes; Ki Barrier two comparisons per blow. Tests `SaiyanTechRulesTest`, `SaiyanTechSourceScanTest`, smoke keys `saiyan.tech.rules` and `saiyan.tech.player`. Doc `docs/saiyan.md`.
- REPLACED: nothing. KEPT: everything else (the Kamehameha and Rock Scissors 'N' Paper share the HUD charge bar with the Spirit Bomb).
- Not seen in a game; Gradle not run locally (CI compiles). Not in this release: God Bind, Dragon Fist, Giant Avatar; new sounds; a HUD cool-down line for the four. The Dragon Ball wiki and ja Wikipedia could not be reached from the build session. A Saiyan look layer (hair, eyes, aura per form) was started and parked in `tools/saiyan_look_parked/` when you asked for techniques instead.

## [3.65.1] — Fix: an Illusioner casting blindness with no target crashed the server
- FIXED: a mob in a dungeon, the Illusioner, "tried to cast blindness on thin air and the server did not enjoy it" (a NullPointerException). In vanilla the Illusioner's blindness spell, and the Evoker's fang spell, read their target again at the moment they cast, and the game only re-checks that the target is still there on every second tick; the many spells of this mod that make mobs forget you can take the target away in that gap.
- The fix wraps those two spell goals when an Illusioner or Evoker enters the world: they now need a living target to start, to go on and to tick, and a cast whose target was taken away just stops (a NullPointerException from inside the goal is also caught and logged once). Same priority, flags, sounds and spell; nothing else about the mob changes.
- Cost: two comparisons per tick for an Illusioner or Evoker that is casting, nothing for any other mob; the goal list is read once when the spellcaster joins. No scan, no packet, no entity. Tests `SpellcasterGuardRulesTest`, `SpellcasterGuardSourceScanTest`, smoke key `mobfix.spellcaster` (it makes the crash happen on purpose with an Illusioner and an Evoker that are not in the world).
- KEPT / REPLACED: nothing replaced; the vanilla goals still do the casting.
- I did not have the crash log, so this rests on the report ("Illusioner, blindness, no target"); if the log names something else, send it. Not seen in a game; Gradle not run locally (CI compiles).

## [3.65.0] — Saiyan Stage 2: flight, senses, combat passives, Goku and the 16-form roster
- NEW: **Ki Flight** with five tiers (Novice hover, Apprentice, Adept, Expert, Master with a burst dash). `G` to fly, Left Alt to burst. The server checks the speed every second and ends a flight that breaks the tier's limit; fall damage is cancelled while flying and for five seconds after.
- NEW: **Saiyan Senses** (16 / 32 / 64 / 128 blocks by tier): a radar panel in the Saiyan HUD (Insert). **Ki Suppression** (Home) hides you from other Saiyans' senses.
- NEW: **Warrior's Reflex** (automatic dodge, 3% to 15%, capped), **Battle Adaptation** (up to 15% less from a kind of damage hit again and again in one fight), **Zenkai** (a permanent Battle Power gain for surviving a near-death against a dangerous foe, one a day at most), and four daily-capped **training** meters (physical, Ki, martial, divine).
- NEW: the **Ultimate Skill registry** (race-restricted, extensible) with **Son Goku, King of Martial Arts**: awakening needs (Battle Power 100,000, five techniques, Adept flight, Intermediate senses, a hard martial victory, a Zenkai, and the Trial of the Martial King), the **Kamehameha** (hold Delete, release to fire) and **Rock, Scissors 'N' Paper** (End, three timed parts).
- NEW: the **transformation engine** and the **16-form roster** from your chart, without the ape forms: Kaio-ken, False Super Saiyan, Super Saiyan, Super Saiyan Full Power, Super Saiyan 2, Super Saiyan 3, Super Saiyan 4 (needs 70% Super Saiyan 2 mastery instead of the Golden Ape), Super Full Power Super Saiyan 4, Super Saiyan 4 Limit Breaker (operator flag), Super Saiyan God, Super Saiyan Blue, Perfected Super Saiyan Blue, Super Saiyan Blue Kaio-Ken, Ultra Instinct Sign, Perfected Ultra Instinct, True Ultra Instinct. Every form is a row in one table; every number is a server setting. Forms are earned (Battle Power, Zenkai, training, mastery of the parent form), cost Ki and stamina every second, and are mastered by real fighting seconds (daily cap).
- NEW: `/saiyan forms`, `/saiyan form <id>`; operators: `unlock`, `flag`, `ultimate`, `zenkai`. 11 rebindable keys, server settings in `nusmp/nusmp-saiyan-server.toml` (groups flight, senses, passives, goku, forms), self-tests `saiyan.stage2.rules`, `saiyan.stage2.player`, `saiyan.goku.rules`, `saiyan.goku.player`.
- REPLACED: nothing. KEPT: `KiSkill`, `db_goku`, every Stage 1 rule and number, all saves (version 1 Saiyan saves load with the new fields empty).
- Cost: flight / senses / forms upkeep once a second per Saiyan; one radar query per sensing player every 2 s and at most 4 per tick server-wide; Kamehameha = 1 raycast + 1 query per release; the combo = 1 query per part; no entity spawned, no block touched; at most about 4 small packets a second per Saiyan, radar pings only to the sensing player. Doc `docs/saiyan.md`.
- Not seen in a game; Gradle not run locally (CI compiles). Not in this release: the apes, models / hair / animations / sounds, Spirit Bomb, Instant Transmission, God Bind, Dragon Fist, Meteor Combination, Giant Avatar, Ki Barrier. Flight limits and every balance number need play-testing.

## [3.64.0] — Black Clover bosses three times as strong
- NEW (you asked): every boss of the *Black Clover* work has **3x maximum health** and **deals 3x damage**: the Dark Triad (Dante, Vanica, Zenon), Lucius, the Devil Avatar, Zagred, the Midnight Sun elves (Fana, Rades, Rhya, Patolli), the early-arc bosses and the Spade Kingdom bosses. Goliath, the Charybdis Spawn and the other works' bosses are untouched.
- NEW: server setting `bossRules.blackCloverStatMultiplier` in `nusmp/nusmp-boss-rules-server.toml` (default 3, up to 10, 1 = off).
- Health is one saved maximum-health modifier (a new boss is full, a wounded one keeps its share of the bar, other health scaling multiplies with it). Damage covers melee, spells and Lucius's true damage; a boosted hit never takes more than half of a victim's maximum health in one blow.
- KEPT: speed, armour, moves, phases, barriers, drops, the buff engine and its `buffMultiplier`. REPLACED: nothing.
- Cost: nothing per tick, no scan, no packet; one registry lookup per damage event with an attacker. Doc `docs/black_clover_bosses.md`; tests `BossStatMathTest`, `BossStatSourceScanTest`, smoke key `boss.stats`.
- Not seen in a game; Gradle not run locally (CI compiles). The balance of 3x on numbers tuned for 1x needs play-testing.

## [3.63.0] — Saiyan race, Stage 1 (Foundation) and the legendary-weapon consumables fix
- NEW: the Saiyan race (Stage 1 of 8). `/saiyan race <player> on|off` (operators). Racial bonuses: strength +35% (melee damage), durability +30% (damage taken), speed +20%, attack speed +15%, jump +25%, knockback resistance +15%, stamina +40%, combat experience +20%; they grow with Battle Power up to caps. Everything is a server setting (`nusmp/nusmp-saiyan-server.toml`).
- NEW: Ki IS the Tensura magicule for a Saiyan (your decision). The race adds +100 flat and +30% capacity and 2% extra regeneration per second once the Ki has awakened; the Saiyan HUD shows it as a Ki bar and Tensura's own magicule bar is hidden for a Saiyan. Everything that spends magicule already spends Ki.
- NEW: Battle Power with six ranks (Low-Class to Transcendent, 100 to 10,000,000+) from kills, with the anti-farm rules: weak creatures give nothing, repeats are worth less, a daily cap, young creatures give nothing, allies/pets/players give nothing.
- NEW: Ki Awakening (sneak still 10 s), Ki Blast (`,`) and Rapid Ki Barrage (`-`): server raycasts through the balance law, foes only, no entity spawned. Stamina bar, Saiyan HUD (movable in GUI Move / GUI Size), `/saiyan status`.
- FIXED: legendary weapons blocked eating and drinking. With a hero weapon in the main hand, right-click now uses food or a drink in the off hand; sneak + right-click still uses the weapon. Setting `consumablesFirst` in `nusmp/nusmp-heroweapon-server.toml` (default on) restores the old behaviour when off.
- KEPT: everything else, including `KiSkill`, `db_goku`, the `Race` enum and the questionnaire. REPLACED: nothing.
- Cost: one lookup per player per tick, one small upkeep per Saiyan per second, at most 4 packets a second per Saiyan; a Ki Blast is 1 raycast + 1 entity query + at most 21 budgeted particles (a Barrage up to 8 of those); nothing spawned. Doc `docs/saiyan.md`.
- Not seen in a game; Gradle not run locally (CI compiles). The Tensura magicule bar is hidden by layer name (logged in the client log if it does not match). Stages 2 to 8 (flight, sensing, forms, Goku, Ultra Instinct) are not in this release.

## [3.62.0] — Beast Will arms and wings rebuilt
- REPLACED (you asked): the arms of all 27 Beast Will forms. They were about 5 units longer than your own arm and hung to the thigh; they now end at hip level like your arm, with a layered sleeve, shoulder guard, elbow guard, trimmed forearm guard, knuckle plates and short curved claws. Weapons moved up with the hand.
- REPLACED (you asked): the wings of the 8 winged wills. Membrane wings (Dragon, Typhon, Nidhoggr, Apophis, Chimera) are now a thick two-part arm with a wrist knuckle and thumb claw, long curved fingers and skin stretched between them with a scalloped edge, the last skin running back to the waist; the wing tip has its own bone so it flexes. Feather wings (Pegasus, Wind Skimmer, Sphinx) are a curved arm with primaries, secondaries and coverts as flat blades lying in the wing plane, like an angel wing.
- NEW: thin wing skin and feathers only draw their two big faces (a third of the quads), so the wings cost less per cube. The per-will cap is now 400 cubes and 2000 quads (was 320 cubes). Typhon is the biggest at 1976 quads.
- KEPT: everything else of 3.61.0 (heads, bodies, legs, tails, animations, the `flatSpirits` switch).
- Not seen in a game; previews come from a software renderer. Gradle not run locally.

## [3.61.0] — Beast Will forms rebuilt as real 3D cube bodies, with idle animation
- REPLACED (you asked): the in-game look of all 27 Beast Wills. The flat sprites are now detailed 3D models made of many small, angled, layered cubes, worn on your head, body, arms and legs, with a tail and wings where the beast has them. Acquire still shows only the forearm bracer with claws.
- NEW: idle animation on every form: breathing, swaying tails (three bones), flapping wings, twitching ears, swaying manes, extra heads on their own necks (Cerberus, Hydra, Typhon, Yamata no Orochi, Scylla & Charybdis), Kraken tentacles, Hafgufa's bobbing island, Fenrir's swinging chains, the Flame Serpent's flickering tail flame.
- NEW setting: client `beastwill.flatSpirits` (default off) draws the 3.60.0 flat sprites again. KEPT: the classic spirits switch, all server logic, saves and skills.
- Cost: client drawing only; at most 318 cubes (1908 quads) per player, full detail within 24 blocks for 4 players per frame, 6 more without glow, nothing beyond 48 blocks; no new packets or server work. Doc `docs/beastwill_forms.md`.
- Not seen in a game and Gradle not run before this release: previews are from a software renderer, not Minecraft.

## [3.60.0] — Beast Will remake: all 27 wills, borrowed strengths and armoured beast-humanoids
- REPLACED (you asked): all 27 Beast Wills. Acquire keeps you a human who borrows the beast's strengths and wears ONE piece of it; Integrate makes you a full armoured beast-humanoid with a signature weapon. Every will has new names, lore, rank, drop chance, two named abilities per stage, a form (piece, armour, weapon, hair, eyes, aura) and its own core colour (27 distinct). No summoned armies; the Shadow Panther drains mana fast; Kraken is rank S, Shadow Panther rank A.
- REPLACED: the 27 Beast Will skill sets: 3 passives, 2 actives and the mastery finisher per beast (the Unique keeps the first passive and two actives at half strength). The old skill rows are kept as text in `tools/beastwill/remake/`.
- REPLACED: the in-game spirits: 81 new sprites, a running figure with the burning piece in Acquire and the armoured beast-humanoid with a glow layer in Integrate.
- NEW: the mastery finisher speaks its own incantation (one action-bar line to the caster); the core tooltip shows the will's lore line; 450 new lang lines.
- NEW settings: server `beastwill.classicWills` loads the old 27 wills (`data/nusmp/beast_will_classic`); client `beastwill.classicSpirits` (`nusmp/nusmp-beastwill-spirit-client.toml`) draws the old animal spirits.
- KEPT: all 27 ids and saves, assimilation and mastery progress, hosts, caps, unlock levels, the core items, the engine's boss and attribute limits (a hold never takes a boss, hard controls keep boss resistance), the old spirits and will files, the 54 skill ids and icons.
- Cost: nothing new per tick on the server and no new packets; client at most 22 quads per player in full detail (18 for the multi-headed wills), 8 light, nothing beyond 48 blocks; 1.6 MB of new sprites. Doc `docs/beastwill_remake.md`.
- Not seen in a game and Gradle not run before this release: balance numbers are starting values, the spirits are sprite holograms behind the player (not real armour on the model), skills lost two of the old actives per beast, and a few abilities reuse the nearest engine kind (Sphinx petrify = hold, Hydra / Yamata lashes, Nue lightning).

## [3.59.1] — Fix: the Tower Wizard and library books piling up
- FIXED: the Tower Wizard spawned again and again and the Grimoire Library filled with books until joining crashed. After a restart the saved wizard and books load a moment late, and the mod added a new wizard and 26 new books on top of them every time. Now: a library book loaded from the save is dropped (the books are made fresh while someone is inside and removed when the server stops), a second Tower Wizard within 24 blocks of one is refused, no wizard is added into a chunk that is still loading, and at most 26 books ever exist. A world that already has the pile repairs itself as the library loads, no need to delete the entities folder.
- Cost: one entity query only when a wizard joins a level; books are added at most 8 per half second and only after the room has been occupied for 3 seconds; nothing else changes.
- Not seen on a server before this release: the fix comes from reading the code; tell us if a wizard or books still repeat. Use `/multiverse wizard spawn` only where no wizard stands (it now says so when one does).

## [3.59.0] — 18 new Beast Wills and Beast Will skills (Unique -> Ultimate)
- NEW: 18 Beast Wills from your pictures: Fenrir (the God of War Fenrir: pale soul-light wolf, Atreus's loyal pet whose soul is sealed into Garm), Jormungandr, Cerberus, Minotaur, Hydra, Cu Sith, Nidhoggr, Hafgufa, Kraken, Typhon, Scylla & Charybdis, Sphinx, Pegasus, Yamata no Orochi, Kitsune, Nue, Ammit, Apophis (ranks B to S; Typhon, Orochi and Apophis are legendary, rarer and slower than the dragon). Each has its own core colour, its own animal spirit art (36 textures; the multi-head beasts draw extra swaying heads) and ability pictures; 3 new ability kinds (`venom_spit`, `maelstrom`, `dread_gaze`). Thunder-Fang Chimera already was your Chimera, so it was not duplicated.
- NEW: every Beast Will (all 27) is also a pair of Tensura skills: a Unique that evolves into an Ultimate once mastered (54 skills, ids `bw_<beast>` and `bw_<beast>_unique`, 54 icons). The Unique has the first passive and two actives at half strength; the Ultimate has all passives under one ON/OFF switch, four actives and a finisher unique to the beast (Soul of the Wolf, Unleashed; ...). Mastering a will to 100 % also grants its Unique once. Command `/multiverse beastskill give <player> <id> [unique|ultimate]` and `list`; server settings `beastSkillsEnabled` and `beastSkillGrantOnMastery` (both default true; false turns it off).
- REPLACED: nothing. KEPT: the 9 old wills, cores, assimilation and mastery, the Dragon Ball and every other skill (the skills are independent of the will binding and cost MP).
- Cost: a press = one entity query, at most 24 creatures and 24 projectiles, at most 6 effect packets; passives once a second per owner with the skill ON; no spawned entities, no terrain; client at most 22 quads per player in full detail (18 for head wills), nothing beyond 48 blocks.
- Not seen in a game and not compiled before this release; balance numbers are starting values; only Fenrir uses lore from a source (story snippets, move details unverified), the other 17 are general mythology; some 32 px skill emblems are rough (Chimera, Kitsune, Pegasus). Docs: `docs/beast_skills.md`, `docs/beastwill_new.md`.

## [3.58.1] — Fix: Beast Will Core in the generated tables
- FIXED: two build tests (`GripTableTest`, `WeaponAttributesTest`) failed because the new solid Beast Will Core was in the asset class table but not in the tools class table, the grip golden file or the Better Combat manifest. All three now list it. No gameplay change; 3.57.0 (Beast Will spirits, solid cores), 3.57.1 and 3.58.0 (Nen rework) ship in this release.

## [3.58.0] — Nen rework: new effects, six signature Hatsu
- REPLACED (you asked): the Nen effects and abilities. The aura is now layered flame tongues in your Water Divination type colour (8 kinds) with a Ren burst, an En lattice dome, Gyo eyes, a Ko fist, homing aura bullets, conjured chains, a Manipulation needle and a Specialization field (10 new shapes `NEN_FLOW..NEN_DOMAIN`, 19 textures `particle/nen_*`, `NenArtLayer`).
- REPLACED: the basics are stronger. Ten mends over time; Zetsu hides and heals and the blow that ends it is an ambush (x1.75); Ren bursts then boosts strength and speed; Gyo reveals and marks foes; En is a 12 s sense field that halves the first blow every 6 s; Ken reflects a share of each blow; Ko stores up to 3 s and strikes for 22-44; Shu / In / Ryu reworked.
- REPLACED: the six Hatsu are signature moves: Enhancement a rushing fist scaled by Ko (wears armour, never breaks it); Emission a homing volley of 4 bullets (6 with Vow); Transmutation lightning / gum / rubber by stance; Conjuration 3 chains (5 with Vow); Manipulation a needle that redirects mobs and weakens players; Specialization a field that weakens, hurts and steals up to 2 buffs a pulse. Vow boosts every Hatsu.
- KEPT: the 17 mode slots and their order (new modes only appended), the old public rule methods, the old looks: server setting `nenVfx=false` gives the old particles, `nenVfxV2=false` the old shapes (new setting `nenVfxV2`, default true).
- Cost: at most 24 creatures per query, 6 bullets, 5 chains, 1 needle, 1 field of 9 pulses; no spawned entities; at most 3 auras per 40 ticks to nearby players; chains about 10 small packets/s; client peak 256 vertices (cap 400) with LOD.
- Not seen in a game or compiled before this release: combat numbers are untuned (healing uses the plain heal, not the balance law); canon is from memory, no wiki could be read. Doc `docs/nen_rework.md`.

## [3.57.1] — Fix: Dragon Ball vs the no-hunger rule
- FIXED: the build test `NoHungerDrainTest` (the mod never touches the food bar) failed on two Dragon Ball lines. Removed: the Seal move no longer costs 6 food, and the Stamina passive no longer refills food and saturation (it keeps its buff-extend part). 3.56.0 / 3.57.0 content ships in this release.

## [3.57.0] — Beast Will spirits and solid cores
- NEW: every Beast Will shows its own animal spirit in the form (Dragon, Panther, Elderwood Guardian, Lion, Ridge-Wolf, Crested Boar, Wind-Skimmer Raptor, Flame-Serpent, Thunder-Fang Chimera; the original four included): a body spirit in phase 1 and a second accent in phase 2 (wings, smoke, branches, mane, frost moon, dust, wind ribbons, flame wreath, lightning crown). 24 textures `particle/bwspirit_*`, `tools/beastwill/gen_spirit_textures.py`, doc `docs/beastwill_vfx.md`. Each ability also gets a per-will picture (at most 2 effect packets and 12 tinted particles per use). No new packet: the look rides in the existing aura style int.
- FIXED (the see-through items): the 24 rank cores (E-SS x standard/beast/ancient) had every sphere face wound inside-out, so the near half was culled and you saw the far wall. Re-wound, glow moved to its own shell, icons made solid (`tools/solid_cores.py`, `docs/solid_cores.md`).
- REPLACED: the flat Beast Will Core sprite is now a solid 3D orb (rough stone with glowing fissures), tinted per will (`BeastCoreLook`); the old sprite stays as the inventory icon (`beast_will_core_icon`), repainted solid.
- KEPT: the old Beast Will look for unknown (data-pack) wills, all will data, every ability rule and number.
- Cost: client at most 22 quads per player in full detail (within 24 blocks, first 6 players a frame), 8 in light detail, nothing beyond 48 blocks; a core in hand is at most 576 quads; server unchanged.
- Not seen in a game or compiled before this release: spirit placement, sizes and the wolf / raptor art; the orb looks. Nen rework follows in the next release.

## [3.56.1] — Fix: Dragon Ball build
- FIXED: 3.56.0 did not compile (the `skill.db` self-test asked the registry's generic skill type for `getType()`); it now asks the Dragon Ball skill itself. No gameplay change; 3.56.0's content ships in this release.

## [3.56.0] — Fifteen Dragon Ball skills (Unique -> Ultimate)
- NEW: 30 skills, 15 characters x (Unique + Ultimate): Goku (Wukong, Lord of Limitless Combat), Vegeta (Lord of Pride), Gohan (Lord of the Beast), Piccolo (Lord of Namek), Krillin (Lord of Technique), Android 18 (Lazuli, Lord of Infinite Energy), Android 17 (Lapis, Lord of Barriers), Goten (Lord of Inheritance), Trunks (Lord of the Future), Tien (Lord of the Crane), Yamcha (Lord of the Wolf), Chiaotzu (Lord of Telekinesis), Master Roshi (Lord of the Turtle School), Future Trunks (Lord of Hope), Bulma (Lord of Invention). 64 modes: toggle passives, Press / Crouch + Press actives and a mastery finisher each (God Kamehameha, Final Flash, Beast Special Beam Cannon, Special Beam Cannon, Destructo Disc, ...). Scaled by the Super Hero (2022) standing of each form (Gohan Beast on top). A Unique is half an Ultimate and evolves into it when mastered.
- NEW: `/multiverse dragonball give <player> <id> [unique|ultimate]` and `list`; server setting `dragonBallEnabled`; 30 icons (`tools/gen_db_icons.py`); lang entries; doc `docs/dragonball_skills.md`; self-test `skill.db`; tests `DbRulesTest`.
- REPLACED: nothing. KEPT: Ki, every other skill, the older evolution table (the Dragon Ball pairs have their own).
- Cost: a press = one entity query, at most 24 creatures and 24 projectiles; passives once a second per owner with the skill ON; one damage listener that returns at once for everyone else; no packets, no spawned entities, no terrain.
- Not checked: the wiki sites could not be reached from the build session, so the move details are from your list and memory. Several moves are simplified (see the doc). Not seen in a game: balance and the icons in the skill list. Istaroth is not built.

## [3.55.0] — Hero weapons: crazy buffs, Legendary Shield counter-attacker
- NEW: server setting block `[heroweapon.buff]` (file of the hero config), `enabled = true` by default; `false` restores the old numbers exactly.
- NEW: a bound wielder with the weapon out deals x4 damage (`damageFactor`), the four Holy Weapons (Sword, Spear, Bow, Shield) x1.5 on top = x6.
- NEW: technique cooldowns x0.5 (`cooldownFactor`) and magicule cost x0.5 (`costFactor`) for every bound wielder.
- NEW: bound wielders take x0.6 damage (`damageTakenFactor`); the Legendary Shield takes x0.2 (`shieldDamageTakenFactor`) and throws back 75 % of every blow it takes (`shieldReflectShare`) up to 60 per blow (`shieldReflectCap`), as thorns damage, loop-guarded.
- REPLACED: nothing removed; the dispatcher cooldown and the payment of techniques now pass through `HeroBuff` (a no-op with the setting off). The smoke self-test expects the buffed cooldown.
- KEPT: the base stat table, the budget limits, bonds, forms, Curse Series, repel and leveling rules, all weapons.
- Not built: Curse Series changes, leveling-distance penalty, new power-up methods (absorbing, copying, smelting).
- Cost: one multiply per damage event, at most one extra `hurt` per incoming blow against a Shield wielder; no tick, no packet.
- Not seen in a game: balance is untuned; bosses still obey the 6 %/s damage cap, so the x4/x6 does not delete them.

## [3.54.0] — Creative menu split into seven tabs
- CHANGED: the one big creative tab is now seven: Grimoires (id `main` kept), Weapons, Armor, Relics & Cores, Spawn Eggs, Dungeon, Skills & Tools. Every item that was in the old tab is in exactly one of the new ones (grimoires, charter and canon books and the altar; weapons incl. hero weapons, Shishou, staffs and blades; robes; relics, Djinn seals and weapons, catalysts, Spirit/Devil cores, Beast Will cores, rank Mana Cores; every spawn egg; Labyrinth blocks, dungeon food and materials; skill books, codexes, sigils, the Wiki book). Items from the general list sort by type: armor by item type, weapons by their attack damage, the rest in Skills & Tools.
- KEPT: every item, recipe, id and the creative-only rules (Djinn weapons need operator rights).
- Cost: only when the creative menu is built on the client; no tick, no packet.
- Not seen in a game: a few general items may sit in a different tab than you expect; tell me which and I will move them.

## [3.53.0] — In-game wiki: the Multiverse Wiki book and a Wiki tab in the menu
- NEW: the Multiverse Wiki, an in-game wiki with one entry per system (menu, mana, grimoires, spirits, Djinns, Devil Contract, Beast Will, rank cores, ultimates, Shishou, relics and the Forge, weapons, Mega-Dungeon, rifts, bosses, discovery, avatars, economy, quests, commands, settings). It is a new Wiki tab in the existing Codex (the Multiverse menu), built from `assets/nusmp/codex/wiki/*.json`, so a pack or a later release adds an entry by adding a file (no Java).
- NEW: the craftable Multiverse Wiki book (`nusmp:multiverse_wiki`; shapeless: book + amethyst shard + ender pearl). Right-click opens the Codex on the Wiki tab. Opening is client only.
- KEPT: every other Codex tab, the Compatibility Codex and the Engraving Codex.
- Cost (rule 11): no tick, no packet, no server work; the tab is read once when the menu opens (22 short entries).
- Not seen in a game. Text is a first pass written from the mod's docs; per-spell and per-item pages are not included.

## [3.52.0] — Every beast core runs on Beast Will; Beast Will lives in the main menu
- NEW: the E, D, C and B beast cores now carry a Beast Will too (Ridge-Wolf, Crested Boar, Wind-Skimmer Raptor, Flame-Serpent), so all eight beast cores (E to SS) use the Beast Will system (Acquire / Integrate, assimilation, mastery, strain). The four new wills come only from their cores (no natural drops); the A-and-up wills are KEPT.
- REPLACED: the second active of the E to B beast cores (Savage Lunge, Hardened Hide, Gale Burst, Serpent Dash) is now the Beast Will form. Their texts stay in the lang file. The first active of every core is KEPT.
- NEW: the Multiverse status menu has a Beast Will page (tab button) with the will, bars, abilities with cooldowns, and Acquire / Integrate / Swap buttons, plus a Beast Will block in the status grid. The absorb question opens inside this menu (Absorb / Decline buttons; closing it declines).
- CHANGED: the always-on Beast Will side panel is off by default (client setting `[beastwill] hud`, true brings it back); the old pop-up confirm returns with `confirmInMenu = false`. KEPT: the five keys, the Codex page.
- Not seen in a game; Gradle tests ran only in CI.

## [3.51.0] — Rank Mana Cores E to SS (24 cores, 3D orbs)
- NEW: 24 rank cores, ranks E, D, C, B, A, AA, S, SS, each as Standard, Beast and Ancient (item ids `core_<rank>_<variant>`). Press = right-click, Crouch + Press = shift + right-click; passives work while the core is held. Costs, cooldowns and caps are in `docs/mana_cores.md` (active effects cap at 32 targets, 30 blocks, 600 ticks).
- NEW: Beast cores A and up (Shadow Panther, Thunder-Fang Chimera, Elderwood Guardian, Nihil Dragon) plug into the KEPT Beast Will system (Acquire / Integrate); new data-driven Chimera will.
- NEW: SS Ancient "World Line Core / Dragon Fragment": World of Still Seconds (75,000 MP, 10 s freeze, players max 3 s, bosses 1 s) and Last Second of Creation (120,000 MP, 30 s countdown, 600 s cooldown).
- NEW: `/manacore give|list` (op), server config `nusmp/nusmp-manacore-server.toml`, drops from wild kills (one per player per gap), pocket-rift clears and vaults.
- NEW: the 8 uploaded orb models reduced to 288-quad spheres (plus glow), 24 skins and icons (about 3.9 MB of source assets).
- KEPT: the sector-key Mana Core (Labyrinth Guardian drop) and every other item.
- Not seen in a game. Not done: Fragile Resonance (max MP), Cosmic Infusion; some passives are simplified (see the doc). Istaroth is a later release.

## [3.50.0] — Grimoires need 20,000 EP, a new way to find Djinn Seals, a fuller status menu
- NEW: grimoires only call a soul of at least 20,000 EP (server setting `multiverse.minEp`, 0 = off). The Grimoire Summons, the Tower Wizard, the Altar and the ceremony all wait for it, and each says what is missing (EP shown against the need). REPLACES the level / play-time rule of the summons while `minEp` > 0 (the old settings are kept and used again at 0).
- NEW: clearing a pocket rift (secret boss or puzzle) has a 6 % chance (`rift.djinnSealChance`, 0 = off) to give one Djinn Seal of a sleeping Djinn to a random player inside. One roll per cleared rift, and a rift clears once (one random draw; no tick, no packet). KEPT: floor bosses, vault chests, trading, admin grant, Dark Rukh Shards.
- NEW: the Multiverse status menu has a Soul block (EP against the grimoire need) and a Djinn block (name, phase, trust). KEPT: every other block.
- Abyssal floors 15 and deeper: the planner was run over floors 1 to 30 of both roads on the real room catalog (6 seeds each) and built every one without the fallback layout, so the fault is not in the layout planner. Not fixed: needs `latest.log` lines with "MEGA sector" from a broken floor.
- Not seen in a game.

## [3.49.0] — Nen ability rework (seven modes added, Water Divination types)
- NEW (appended after the 10 old modes, which are KEPT unchanged in id, cost and lang): Shu (aura on the held item, +damage), In (hidden aura: no aura VFX, hatsu hit a little harder), Ryu (aura flows to where a blow lands: takes less, deals more), and Hatsu Transmutation (chain of bolts, slows), Conjuration (a conjured strike on the foe you look at that roots it), Manipulation (the foe you look at is weakened and a mob turns on the nearest other creature), Specialization (pulls up to 8 foes in and hits them).
- NEW: Water Divination type per player (stable from the UUID, kept in the skill tag). Each hatsu works at 100 % on your own type, 80 % next to it on the wheel, 60 % and 40 % opposite (Enhancement, Transmutation, Conjuration, Specialization, Manipulation, Emission).
- CHANGED: Zetsu is now defenceless (you take 30 % more while it holds). Ryu cuts hits by 15 %. Clamp of damage taken stays 0.25..1.5.
- NEW VFX: aura kinds 6 (Shu, thin cyan veil with a glow at the hands) and 7 (Ryu, orbiting glows) in `NenLayer`; In hides the aura/Gyo effects.
- Cost (rule 11): each press looks at up to 24 creatures (`SkillTargets`), hits at most 4 (Transmutation), 8 (Specialization) or 1 (Conjuration, Manipulation); no new tick, no new packet type; windows are game-time stamps in the player's skill tag.
- Not included: custom hatsu creation, memory rules, Nen items. Not seen in a game.

## [3.48.6] — Fix: 3.48.5 build (source-scan test)
- The source-scan test that said "Nen has no tick" now allows the one gated tick of the aura refresh (every 40 ticks, only with `nenVfx` on). 3.48.5 contains the Nen VFX rework; this release is the same content with the test corrected.

## [3.48.5] — Nen VFX rework (REPLACED: the particle puffs)

### REPLACED / NEW
- New layer `NenLayer` and shapes `NEN_AURA`, `NEN_EN`, `NEN_GYO`, `NEN_IMPACT`, `NEN_BEAM` (appended to the end of `VfxShape`). Aura is drawn as flowing, rising streams of light, as in the anime:
  Ten a calm white-blue veil hugging the body; Zetsu almost nothing (grey motes sinking inwards, a closing ring); Ren a wide, tall gold-white blaze with a pulsing halo; Ken dense and heavy with two slow rings;
  Ko the aura drawn into one bright core; Vow violet chain links spiralling; En a sphere of twinkling motes with rising rings; Gyo a ring closing on the face and two eye flares; Hatsu Enhancement / Ko a flash, shock ring and radial streaks; Hatsu Emission a bright bolt racing out with a layered beam behind it.
- Window auras follow the player and are resent every 2 s while the window is open (`NenSkill.onTick`); a window ended early fades within about 2.5 s.
- Server setting `nenVfx` (default true); false brings back the old particle puffs. Powers, numbers and costs are untouched. KEPT: every old `SkillFx` call (used when the setting is off).
- Cost: at most one aura packet per open window per 2 s per Nen user (2-3 in practice), sent to nearby players only; each shape is under 120 vertices on the client, all in the existing 400-vertex activation cap; nothing per frame is allocated. Test `NenShapesTest`.
- Textures: existing particle textures only (aura_wisp_*, glow, spark, shock_ring_0, bfx_halo, eye_flare, ...); no new image files.
- Caveat: not previewed and not seen in a game, so colours and sizes are untuned. The other Nen types (Transmutation, Conjuration, Manipulation, Specialization) are still not modes, so they have no effects either.

## [3.48.4] — Floors plan themselves again when they fail

### ADDED
- A floor that cannot be planned, or that would only get the minimal fallback layout (Landing and boss chain only), is planned again with a new saved seed, up to `mega.autoRetries` times (default 3), before anything is placed. Only first-time generation; an admin `regen` of a built floor is unchanged. After the last try the old behaviour applies (FAILED, or the fallback layout is kept). 0 turns it off.
- Test `FloorReplanTest`. Cost: at most 3 extra plans per bad floor, one at a time on the existing queue, nothing per tick, no packets.
- Caveat: I could not find a depth-specific cause for the broken Abyssal floors 15+, so this is a safety net, not a root-cause fix. Not run in a game. Floors that are already FAILED or already built with the fallback layout are not touched; use `/multiverse mega regen <id>` for those.

## [3.48.3] — Fix: a rift's chests can no longer be farmed by re-entering the same rift

Report: players re-entered one pocket rift again and again; each time the realm collapsed a brand-new realm with fresh chests was built for the same rift.

### FIXED
- A pocket rift whose realm was cleared (boss dead / puzzle solved) is marked spent when the realm collapses; stepping into it again says "The tear is spent" and builds nothing. Spent seeds are saved (`Spent` long array, capped at 4096, oldest forgotten first). An uncleared realm that collapses still lets the rift be tried again. Tombs already had this rule.
- Server setting `rift.oneVisit` (default true); false restores the old behaviour. Test `SpentRiftTest`.
- Cost: one set lookup on rift entry, at most 32 KB saved data, no per-tick work. Caveat: not run in a game; I did not confirm that "looter" meant this exact route (other chest sources, such as a dropped vault loot table, are unchanged).

## [3.48.2] — Fix: no Armorsaurus in the Mega-Dungeon (a 60 second server hang in Tensura's dig AI)

Report: the server thread was stuck for 60 s in Tensura 2.0.1.4 `SetRandomDigTarget.getTargetPosition` (the Armorsaurus's "pick a random place to dig" search) in the `nusmp:mega_dungeon` dimension, whose unbreakable floors leave that search no dig spot. The AI is Tensura's, so it is not patched.

### FIXED
- New `DiggerGuard`: an Armorsaurus can no longer join a level of the Mega-Dungeon, whatever spawned it (roster tags, wanderers, eggs). One set lookup per entity join in that one dimension, no state, server side. Server setting `mega.keepDiggersOut` (default true); false restores the old behaviour. The tags and wanderer rows are kept as they were.
- Test `DiggerGuardTest`. Not reproduced in a game: the hang itself was read from the thread dump only. Armorsauruses already in the dimension are not removed by this; run `/kill @e[type=tensura:armorsaurus]` once.

## [3.48.1] — Fix: a Holy Weapon no longer stops its wielder from using tomes, wands, staffs and orbs

Owner report: "Is the Shield Hero shield meant to stop me from using primordial relics and Magic tomes?" (these are not weapons, so holding a hero weapon should not stop you using or learning them).

### FIXED
- Cause: hand-held relics are all `RelicWeaponItem`, which extends `SwordItem`, so `HeroRules` classed a tome, wand, staff or orb as a sword and the Holy-Weapon restriction (`holyRejectsOthers`) shocked a Shield wielder for holding it. Now a relic whose look is TOME, WAND, STAFF or ORB (and is not a bow or crossbow) declares no weapon class and is never rejected.
- New server setting `heroweapon.castingRelicsAllowed` (default true); false restores the old behaviour. Nothing else changed: swords, axes, bows, spears and every other relic weapon are rejected as before.

## [3.48.0] — Devil Contract system: tiers, assimilation key, strict Devil Union with a 24 hour cooldown, Weg markings / horns / wings, lasting sacrifices

Owner: the file `claude_prompt_devil_system.md`, then "go" on the guide. Docs: `docs/devil_contract.md`, `docs/devil_contract_guide.md`, `docs/releases/3.48.0.md`.

### NEW
- **The `devil` package**: `DevilTier` (None, Low, Mid, High, Supreme), `DevilAttribute`, `Sacrifice`, the pure `DevilRules`, the contract as a copy-on-death data attachment (`DevilContract`, `DevilStore`), `DevilContracts` (once-a-second server step, union and cooldown, stat and flight modifiers, login / respawn / death / logout handling), three optional packets (`DevilNet`: `Toggle`, `Sync`, `Visual`), `/devil` (status, grant, level, sacrifice, cooldown, clear), `DevilBoot`, self-tests `devil.contract.registry`, `devil.rules.bounds`, `devil.store.roundtrip`.
- **The key** `N` (`key.nusmp.devil_assimilate`): lets the devil in or pushes it back; the level climbs 1 to 2.5 percent a second by tier, the cost per second is the tier's base times `1 + 9 x^2`, the stat bonuses follow a smooth curve, wings give flight from 50 %.
- **The Devil Union** at 100 %: exactly five minutes, then the level drops to 0 and the union is locked for 24 in-game hours (24 000 ticks); the level stops at 99 % while the lock runs. It excludes the old Anti-Magic union (one devil at a time).
- **The look** (`client/devil`): Weg markings of four tiers (wide and slim skins, 16 generated textures), horns and bat wings (`DevilModels`), a glow pass in the union, the HUD panel (`devil_hud`, movable), a darkened screen edge and a narrower field of view for a lost eye. Textures from `tools/gen_devil_textures.py`, previews in `docs/previews/devil/`.
- **New prices** for `/devilpact accept`: `half` (half the maximum health for good, Supreme), `eye_left`, `eye_right` (a lost eye, High). The price also picks the tier of the contract (`tax` Low, `seal` and `maxhp` Mid); the devil's magic picks the attribute.
- Settings `nusmp/nusmp-devil-server.toml` (enabled, unionSeconds, cooldownHours, deathStartsCooldown, drainScale, statScale, allowFlight, halfHealth, eyeReachPenalty) and `nusmp/nusmp-devil-client.toml` (wegLayer, hud, eyeOverlayStrength); 40 lang keys; tests `DevilRulesTest`, `DevilStoreTagTest`, `DevilSourceScanTest`; `devil` added to the CI smoke list.

### REPLACED
- Nothing.

### KEPT
- The three old prices (`tax`, `seal`, `maxhp`) and their effects, the four original devils and their pages, the Anti-Magic Black Form with its 5 minute / 30 minute rule, the Beast Will assimilation, and every other file; shared files (`NUSMP`, `ForbiddenMagic`, `GrimoireCommand`, `AntiMagicBook`, `smoke.yml`, `en_us.json`) were only appended to (one hook line each).

Not seen in a game: any of it (the wing and horn shapes, how the markings sit on a real skin, the balance of the numbers). The English and Japanese wiki pages could not be fetched in this environment, so no canon text is claimed. The attribute has no combat effect yet, the first-person arm is not marked, a dimension change does not end the union, and `N` shares its default key with the Hero weapon cycle key (rebindable).

## [3.47.0] — Ultimate pair 2: Gate of Babylon (Fate, new) and Ki (Dragon Ball, new)

Owner: "i want custom skill based animes", Ultimates "2 at a time", "let me know as you make them", then "go" for pair 2. Docs: `docs/skills/gate_ki.md`, `docs/releases/3.47.0.md`.

### NEW
- **Gate of Babylon** (`nusmp:gate_of_babylon`, Ultimate, grant with `/tensura edit <player> ability grant nusmp:gate_of_babylon`): ten modes, Gate (one weapon on what you look at), Volley (six creatures in a cone), Rain (a place you look at, radius 6, twelve creatures), Chains of Heaven (holds a creature; a boss two fifths as long, a player half as long), Golden Armour (0.7x damage and Absorption II for 20 s), Vimana (a leap and Slow Falling for 15 s), King's Aura (allies Strength I and Resistance I, foes Weakness I), Gae Bolg (a spear through three), Ea (one 40-block line through everything in it, 120 s cooldown), Elixir (30 % heal, cleanse, Regeneration). Windows are game times in the skill tag (no tick, no cleanup)
- **Ki** (`nusmp:ki`, Ultimate, grant with `/tensura edit <player> ability grant nusmp:ki`): ten modes, Ki Blast, Kamehameha (28 blocks, pierces six), Instant Transmission (a safe blink of up to 32 blocks, refunded if there is no room), Solar Flare (a cone of foes blinded and slowed, shorter on bosses and players), Afterimage (the next blow does a fifth), Super Saiyan (Strength II, Speed I, 0.85x damage taken), Spirit Bomb (24 + 4 per living ally lending energy, at most eight), Kaioken (Strength III, Speed II for 15 % of your maximum health, 1.25x damage taken, never to the last heart), Ultra Instinct (one blow a second dodged, the rest 0.5x), Ki Sense (hostile presences within 32 blocks glow)
- **`ControlRules.controlTicks`**: one shared rule for every hold of these skills, a boss held 0.4x as long, a player 0.5x, never past 15 seconds
- Gate of Babylon and Ki icons (`textures/skill/gate_of_babylon.png`, `ki.png`; painters `S_gate`, `S_ki` in `tools/skills/gen_skill_icons.py`), 45 lang keys, tests `GateRulesTest`, `KiRulesTest`, `ControlRulesTest`, `UltimatePair2SourceScanTest` (and both ids in `SkillAssetsTest`), CI self-tests `skill.gate.registry` and `skill.ki.registry` (added to the smoke list), server settings `ultimates_3_47.gateEnabled` and `ultimates_3_47.kiEnabled`

### REPLACED
- Nothing. Neither skill existed before (the repo's "Gate of Babylon Crest" is a relic item and stays as it is).

### KEPT
- Every other skill, icon, setting and test; Nen and All Fiction (3.46.0) are untouched. Shared files (`NUSkills`, `NUConfig`, `UltimatePairSelfTests`, `smoke.yml`, `SkillAssetsTest`, `en_us.json`) were only appended to.

Not seen in a game: any of it (feel and balance of the numbers, the Vimana leap, the blink on slopes, how the gate and beam effects look). The English and Japanese wiki pages could not be fetched in this build (hosts not allowed), so the modes follow the series as the author knows it, unchecked against a page. Not included: Gilgamesh's other Noble Phantasms as items, Dragon Ball fusion and the other transformations, per-mode animated icons.

## [3.46.0] — Ultimate pair 1: Nen (Hunter x Hunter, new) and All Fiction (rebuilt from two modes to ten)

Owner: "Nen (Hunter x Hunter) as a new Ultimate", "All Fiction is a yes but we are fully rebuilding it", "i want custom skill based animes", Ultimates "2 at a time". Docs: `docs/skills/nen_allfiction.md`, `docs/releases/3.46.0.md`.

### NEW
- **Nen** (`nusmp:nen`, Ultimate, grant with `/tensura edit <player> ability grant nusmp:nen`): ten modes, Ten, Zetsu, Ren, Gyo, En, Ken, Ko, Hatsu: Enhancement, Hatsu: Emission, Vow and Limitation. Windows are game times in the skill tag (no tick, no cleanup); damage goes through the balance law; a press looks at no more than 24 creatures and hits at most 3. Server setting `ultimates_3_46.nenEnabled`.
- **All Fiction modes 2-9**: Annul Damage (a pool of half your max health), Rewind Step (where you stood up to 5 s ago, checked for world, loaded chunk, free space and distance), Erase Effects, Nullify Strike (the next hit never happens), Unmake (hostile projectiles only, at most 32), Share the Fiction (at most 8 allies, healed through the balance law), Stand Up (tells you when the refused death is ready), World Fiction (a 6 s zone pulsing once a second, at most 8 allies and 16 projectiles). A five-second position memory (once a second, reset on a dimension change). Server setting `ultimates_3_46.allFictionRebuilt`.
- Nen icon (`textures/skill/nen.png`, painter `S_nen` in `tools/skills/gen_skill_icons.py`), 47 lang keys, tests `NenRulesTest`, `FictionRebuildRulesTest`, `UltimatePairSourceScanTest` (and `nen` in `SkillAssetsTest`), CI self-tests `skill.nen.registry` and `skill.fiction.rebuild` (added to the smoke list).

### REPLACED
- The All Fiction skill class: two modes -> ten, on the owner's word ("fully rebuilding it").

### KEPT
- The id `nusmp:all_fiction`, its icon, Undo and Fiction (ids, numbers, lang keys), the health memory `H0..H4`, the death passive and `DeathReadyAt`, the Book Maker -> All Fiction evolution, `FictionRules.modes() = 2` for Book Maker, every other skill. Shared files were only appended to.

Not seen in a game: any of it (feel and balance of the numbers, the Rewind collision check on slopes, the zone ring look). The English and Japanese wiki pages could not be fetched in this build (hosts not allowed), so the modes follow the author's knowledge of the series, not a checked page. Not included: the four other Nen types' signature abilities, Shu/In/Ryu as separate modes, block restoration for All Fiction. Worst-case cost: no Nen tick; All Fiction's tick stays once a second per owner (+15 numbers in the tag), the zone adds one ally query and one projectile query a second for 6 s; no new packet type.

## [3.45.0] — Beast Will (The Beginning After the End inspired): four wills, two forms, assimilation and strain

Owner: "Recreate the Beast Will system inspired by The Beginning After the End (TBATE) ... a complete gameplay system that fits my existing mod's combat, progression, abilities, and energy systems." Docs: `docs/beastwill.md`, `docs/releases/3.45.0.md`.

### NEW
- **Beast Will system** (`com.newuniverse.nusmp.beastwill`): the essence of a powerful mana beast. One active will per player (progress of up to 8 kept), distinct from summoning, taming and ordinary transformations.
- **Acquisition**: a rare **Beast Will Core** drops from wild beasts of rank **A or higher** (rank from Existence Points, thresholds configurable), and **direct inheritance** for a beast that wants to hand its will over (`BeastWillApi.offer/grant`, or tag a creature `nusmp_will_offer:<will>`; sneak + empty-hand right-click). Both open a **confirm screen** (will, beast, rank, affinity, fit, EP needed vs held, or the refusal reason) and are **checked before anything is consumed**; the ledger makes a beast give one will to one player once.
- **Progression**: assimilation, mastery and body strain per player, daily gain caps (anti-farming), meditation (sneak still with the will off), compatibility by race (humans, elves, dwarves full hosts; others slower and more strained, never impossible).
- **Two forms**: **Acquire** (10 % assimilation; modest stats, basic abilities, subtle look) and **Integrate** (95 % assimilation + 50 % mastery; stronger stats, advanced abilities, higher drain and strain, stronger look). Integrate cannot be held with a mode armour (`exclusiveIntegrate`).
- **Strain tiers** (Calm / Strained 30 / Exhausted 60 / Overload 85 / Rejection 100): reduced effectiveness, Weakness, the form ends with a small non-lethal hit, a rejection lockout only after a deliberate second press and a tenth of the assimilation lost. Never death, never a lost skill or level. Death caps strain at 59.
- **Four wills** (data: `data/nusmp/beast_will/*.json`): **Dragon Will** (Sylvia-inspired; legendary, rank S, 0.4 %; Dragon Sight, Draconic Pulse, Draconic Breath, bounded **Time Exclusion** that never pauses the game and cannot hold bosses), **Shadow Panther Will** (Shadow Veil with stated reveal rules, a validated Shadow Dash, Ambush), **Elderwood Guardian Will** (Vine Lash, Verdant Mend, Restraining Vines capped at 3 s on players, Bark Ward; effects only, no blocks or entities to clean up), **Lion Will** (Mane Surge, World Howl: push and slow, 25 % on bosses, never a lock-down).
- **UI**: a movable HUD panel (GUI Move / GUI Scale "Beast Will HUD"), the confirm screen, a Codex page "Beast Will" (appended last), five rebindable keys (`[` Acquire, `]` Integrate, `;` and `\` abilities, `=` swap), throttled messages, a temporary aura (`Aura.BEAST_WILL`).
- **Server config** `nusmp/nusmp-beastwill-server.toml` (drops, ranks, hosts, rates, swap lock, strain, penalties, rejection, stat/drain/cooldown scales, target cap, Integrate exclusivity, PvP, stealth) and `/beastwill status|list|give|core|offer|set|strain|clear`.
- Tests: `BeastWillRulesTest`, `BeastWillSchemaTest`, `BeastWillStateTest`, `BeastWillSourceScanTest`; CI self-tests `beastwill.catalog.load`, `beastwill.rules.bounds`, `beastwill.player.roundtrip` (added to the smoke list).
- **TEMPORARY art**: the core icon (`tools/beastwill/gen_core_icon.py`, a flat 16x16 orb) and the form look (existing glow sprites, no per-creature model).

### REPLACED
- Nothing.

### KEPT
- Everything. Shared files were only appended to (`Aura.BEAST_WILL`, `AuraRegistry`, `CodexPages`, `GuiMoveRegistry`, `GuiScaleRegistry`, `NUCreativeTab`, `NUSMP`, the lang file, the smoke list).

Not seen in a game: any of it (HUD layout, aura, ability feel and balance, the Tensura beast ids behind the drop keywords, the head-yaw eye placement). Worst-case cost: at most 10 creatures per ability, 4 sync packets per second per player, aura 19 quads per player within 24 blocks.

## [3.44.0] — Six skills removed, a new background for the advancement tab

Owner: "Six Eyes/Limitless (remove this), Gold Experience (remove this skill), Vector Manipulation (remove this skill), Instant Death (remove this Skill)" and "also rework the Background for My Advancement's menu". Docs: `docs/skills/rebuild.md`, `docs/advancements.md`, `docs/releases/3.44.0.md`.

### REMOVED (on the owner's word)
- **Six Eyes** and its Ultimate **Limitless**, **Gold Experience** and its Ultimate **Gold Experience Requiem**, **Vector Manipulation**, **Instant Death**: the six skills, their rules classes (`GojoRules`, `JoJoRules`), the three evolution paths (Six Eyes -> Limitless, Gold Experience -> Requiem, Vector Manipulation -> Black Wings), the Soul Forge row of Gold Experience Requiem, the `instantDeathBossShare` setting, their lang keys and their test cases.
- The six ids stay registered as inert stubs (`LegacyIds.REMOVED_SKILLS`, registered by `LegacySkills`) and are forgotten at the next login or respawn (`LegacyMigration`), so an old world loads.

### NEW
- **Advancement tab background**: `textures/gui/advancements/multiverse_weave.png`, a seamless dark 32x32 starfield with a woven lattice, made by `tools/quests/gen_tab_background.py` (`--check` to verify). Two other candidates ship next to it (`sigil_tiles.png`, `grimoire_pages.png`); switch by changing the `background` string in `data/nusmp/advancement/root.json` and `ROOT_BG` in `tools/quests/spec_adv.py`.
- CI self-test `skill.removed_ultimates` (the six ids are inert stubs, Black Wings is live).
- Tests: `AdvancementBackgroundTest` (square, a multiple of 16, opaque, dark; root uses it; old tile kept), `SkillAssetsTest` and `LegacyIdsTest` cases for the removals.

### REPLACED
- The tab background: the green altar tile `textures/block/grimoire_altar_top.png` (still used by the altar block, kept) is no longer the advancement background.

### KEPT
- **Black Wings** (now grant only, since its Unique is gone), Book Maker, All Fiction, The Almighty, The Visionary, the Limitless Blindfold relic, the 32x32 icons of the six removed skills, every other skill and every older config key.
- Pure rule numbers shared with kept skills (`AuraRules`, `GodTierRules`, `VectorRules`) are left in place.

## [3.43.0] — Shishou's fast flurry (server setting `flurryFast`)

Owner: "Should Shishou's flurry be faster? ... sure". Doc: `docs/items/shishou.md` (section "3.43.0: the fast flurry"), `docs/skill/reset_guard.md`.

### NEW
- **Fast flurry**, server setting `flurryFast` in `nusmp/nusmp-shishou-server.toml` (default on; `false` = the exact 3.42.0 cadence and damage): strike cooldown 8 ticks at low level down to 3 at level 100 (was 15 down to 6), the bounce after a strike 2 ticks at 0.8 blocks a tick (was 3 at 0.55), each strike for 70% of the old damage, so damage a second rises about 1.2 to 1.4 times. Pure rules in `ShishouHunt` (`strikeCooldownFast`, `strikeShare`, `bounceTicks`, `bounce(..., fast)`, `dpsFactor`, `strikesPerSecond`). Test `ShishouFastFlurry343Test` (7).
- `ResetGuard.hooked()`.

### REPLACED
- Nothing replaced: with `flurryFast = false` every number is the 3.42.0 one.
- The CI self-test `skill.reset_guard` (3.42.0 reported FAIL because the smoke stand-in cannot hold a skill of this mod) now fails only if the remove-skill hook was not taken, and says `NOT EXERCISED` when no scroll reset could run.

### KEPT
- The charge, the hunt, the 31 skills, the strike formula, the clones, the wild mana (still 200 strikes), every other config key.

### Cost (rule 11)
- One sword strikes at most 6.7 times a second (was 3.3): one damage call, one budgeted particle burst, one mana payment and one velocity set per strike. No new query, packet, entity or per-tick scan.

### Not seen in a game
- The look of the faster flurry and its balance against bosses were not seen by me. The Reset Scroll guard is still unproven end to end (the CI stand-in cannot hold our skills).

## [3.42.0] — Shishou audit (flying, hunting, combat) and the Reset Scroll guard

Owner requests: "fix/rework Shishou weapon, Ai, and combat" (answered "audit everything"), and "make it so none of my skill can't be reroll with the basic tensura skill and full reset". Docs: `docs/items/shishou.md` (section "3.42.0: the audit"), `docs/skill/reset_guard.md`.

### NEW
- **Reset Scroll guard** (`skill/ResetGuard`, pure rules in `skill/ResetRules`): Tensura's skill-reset and full-reset scrolls can no longer remove any skill of this mod (namespace `nusmp`: grimoires and pages, Shishou, the five Ultimate skills, Evolution and Unique skills). Two layers: ManasCore's cancellable remove-skill event is refused when the call stack comes out of `ResetScrollItem`, and our ids are added to Tensura's `NO_RESET` list when that list can be changed. This mod's own removals and the admin command `/tensura reset` are not blocked. Server setting `guard.resetScrollGuard` (default on; `false` restores the old behaviour) in `nusmp/nusmp-multiverse-server.toml`. The double negative in the request is read as "none of my skills can be reset by those scrolls".
- **Shishou:** `ShishouIgnore` (a 4-slot give-up memory), `ShishouHunt.Top` (best-three selection), `ShishouHunt.followSpeed` (eased follow speed), `ShishouEntity.giveUp` and `glide`.
- Tests: `ResetRulesTest` (7), `ShishouAudit342Test` (11); CI self-test `skill.reset_guard` (new smoke prefix); the hunt self-test `relic.shishou_hunt` covers the starved scan and the two-creature give-up.

### REPLACED (inside code that stays registered)
- Shishou's single-slot "ignore" (a second unreachable creature wiped the first) by the 4-slot memory.
- The scan cap applied before the "is it huntable" filter (64 cows could hide the zombie) by a filter inside the one box query, so the cap counts only huntable creatures.
- A line-of-sight ray per candidate by at most 3 rays per scan, on the best three.
- The fixed follow speed by an eased one (0.12 to 1.6); the unstick jitter while hovering beside the wielder by a `glide` with no unstick rule.
- Patrol, stay-by-wielder and dormant goals ticked every other tick by every-tick goals; dormant flight now uses the same `fly` as everything else.
- A minion cast with an un-normalised (or null) look vector by a normalised one; clone strikes with fixed damage by damage scaled with the server's `damagePercent`.

### KEPT (unchanged on purpose)
- The flurry cadence and bounce, the 31 skills, the strike formula, every Shishou config key and number, the dormant pedestal, and everything not listed. The balance of the combo is an open decision (see the Shishou doc).

### Cost (rule 11)
- Shishou: still one box query per scan gap (6 to 8 ticks) per sword; line of sight is now at most 3 rays per scan (was one per candidate); the give-up memory is 4 ints and 4 longs; flights are O(1) per tick; no packet added.
- Reset guard: runs only when a skill of this mod is removed (rare): one stack walk, one action-bar line at most every 40 ticks per player, a 64-entry throttle map, no per-tick work, no world scan, server side only.

### Not seen in a game
- Nothing here was run in a game by me. The Shishou fixes rest on reading the code and the pure tests; the reset guard rests on the assumption that the scrolls remove skills through ManasCore's `forgetSkill` (the CI self-test is meant to show it, and says so if the Tensura calls cannot run on a stand-in).

## [3.41.0] — Veldanava, the Creator God, is removed (the five ultimate skills stay)

Owner request: "also remove veldanava". Scope chosen by the owner: the boss only, the five ultimate skills stay. The removed doc `docs/veldanava.md` is in git history (tag `v3.40.0-b509`).

### REMOVED (on the owner's word)
- **The boss:** Veldanava with his three bodies (Star King Dragon, Creator God, Dark Avatar of God), his moves, boss bar, Tensura bridge, health cap, soul/boon housekeeping, `/multiverse boss veldanava`, and the server config `nusmp/nusmp-veldanava-server.toml`.
- **The Will of the Creator** orb, its card screen and its two packets (`veldanava_skills_open`, `veldanava_skills_claim`), the three attribute boons, and `/multiverse veldanava boon|skill`.
- **The spawn egg and the seven relics:** Star King Dragon Core, Genesis Fragment, Creator's Essence, Justice King Michael Fragment, Covenant King Uriel Fragment, Nihility Fragment, Veldanava's Divine Core (items, models, icons, lang). Items of these kinds still in an old world's chests or inventories are dropped by the game on load, like any removed mod item; so is a Veldanava entity still standing in a loaded chunk.
- **The seven boss VFX layers and shapes** (Absolute Severance, Black Lightning, Black Lightning Blast, Death Tornado, Disintegration, Hell Flare, Megiddo; `VfxShape` loses its last seven entries, nothing else shifts), the 3 geo models, 3 animation files, 6 entity textures, the `veldanava_counter` damage-type tag, the generators `tools/gen_veldanava*.py`, the 8 boss preview scenes, the 36 boss lang keys, and the boss tests (`VeldanavaAnimeTest`, `VeldanavaBoonsTest`, `VeldanavaRulesTest`, `VeldanavaSourceScanTest`, `VeldanavaTensuraTest`) and self-tests (`veldanava.rules / assets / boss / orb`, which also leave the CI smoke list).

### NEW
- **`/multiverse ultimate give <player> <id>` and `/multiverse ultimate take <player>`** (permission 2). With the boss gone this is how the five ultimate skills (sandalphon, israfil, jibril, solomon, hercules) are given: one command class (`UltimateCommand`) that ends in the existing `VeldanavaSkills.grant / revoke`, so nothing about the rules changes (one of the five per player, the id is checked against the card table, nothing else can be named). No ticking, no packet, no state of its own.

### REPLACED
- Nothing replaced.

### KEPT (unchanged)
- **Sandalphon, Israfil, Jibril, Solomon, Hercules:** the skills, their ten modes, effects, fields, the Israfil pocket labyrinth, the VFX layers and shapes, the animated icons, models, lang, config (`nusmp/nusmp-veldanava-skills-server.toml`, including the now-unused `rewardScreen` key), tests and self-tests. The player flag `nusmp_veldanava_skill` keeps its name, so a world where a player already holds a skill reads it as before.
- In **Hercules' World-Breaking Strike** the two lines that shattered Michael's Castle Guard and the boss's spatial shield are gone with the things they broke; it still ends pockets and fields, breaks armour and lays Temporal Debt. Its self-test lost the Castle Guard case.

### Cost
- Removal only. Server: no boss, no orb, no event handlers left behind (less per tick, not more); the new command is a one-shot. Network: two packets fewer, none added. Client: seven VFX layers and three renderers fewer, nothing added.

### Not seen in a game
- Built and tested by the pure tests, the compile check and the CI smoke test; not loaded in a game by me.

## [3.40.0] — The Seven Deadly Sins and Black Clover arc characters are repainted by hand in HD (256x256)

Doc and commands: `docs/arc/hd_arc.md` (status, hair table, how to paint one), one note per batch `docs/arc/hd_arc_sds1.md`, `hd_arc_sds2.md`, `hd_arc_bc1.md` to `hd_arc_bc7.md`; previews `docs/previews/arc_hd/` (front and back, close-ups, contact sheets of all 81 looks).

### NEW
- **81 hand-painted HD looks (56 characters with their second forms).** Seven Deadly Sins: Meliodas, King, Diane, Ban, Gowther, Merlin, Escanor. Black Clover: Asta, Yuno, Noelle, Yami, Mimosa, Nozel, Luck, Magna, Finral, Charmy, Gordon, Vanessa, Klaus, Secre, Solid, Zora, Marx, Gauche, Fuegoleon, Leopold, William, Julius, Nacht, the four Zogratis (Dante, Vanica, Zenon, Lucius), Fana, Heath, Morris, Lotus, Rades, Revchi, Patolli, Lucifero, both Zagreds and the Dark Disciple (the full list is the 81 fragments in `tools/arc_hd/looks/`). Every skin is 256x256 (4x the detail, the same UV layout as before) with eyes, brows and teeth, cloth with seams, stitching and trim, metal, boots and belts drawn at texel scale on both layers; 55 of them have a 256x256 glow map.
- **Hair chosen per character from the 3D hair kit (reason for each in `tools/arc_hd/hair_map.py`).** 23 looks moved to a different kit style as they were painted (spike-tall for Meliodas, Asta, Yami, Leopold and Escanor's noon form; open-fringe long and short cuts so a face, a third eye or a forehead stone is not hidden; and so on). The hair styles themselves are unchanged.
- **9 looks gained a glow map** (Finral, Gauche, Lotus, Morris, Nacht (his four relic gems), Rades, Revchi, Secre, Vanessa).
- **HD pipeline** `tools/arc_hd/` (roster, hair map, bridge to the tier-boss HD kit, painter modules, `merge_looks.py` with a `--check`, software-renderer preview, 8 Python tests). `FaceInfo` now reads the face of an HD skin at the centre of each model pixel, so the Gs talk portrait gives the same skin tone and slimness as before. `ArcHdSkinsTest` (square, multiple of 64, glow as big as its skin, fragments equal `looks.json`) and `GsTalkScreenPureTest` guard it.
- Cost: textures only. A 256x256 texture is about 340 KiB of GPU memory with mipmaps and is loaded the first time a character is drawn, so only the looks near the player are resident (all 136 PNGs at once would be about 46 MB, which never happens in play); no tick work, no packets, no new draw calls, no change on the server.

### REPLACED
- The 81 skin PNGs and 55 glow maps of these characters (same file names, repainted at 256x256), their entries in `playermodel/looks.json` (hair style and colour, glow flag) and the portrait reader `FaceInfo`.
- Meliodas's pilot paint (already in the 3.39.0 jar as work in progress) is repainted in the final style, with the kit hair changed to `anime_spike_tall`; `meliodas_form2` is now hand-painted too. Every other look had a smooth-upscaled baseline of the 64x64 sheet before; those are now painted by hand.

### KEPT
- The hair sheets (still 64x64; the owner answered NO to HD hair), every hair style (the 23 `anime_*` styles and the classic ones, nothing removed), the 64x64 painters (`gen_arc_hd.py --size 64` still writes the old skins byte for byte, checked on all 81 names), the UV layout, models, animations, packets and look keys, DanMachi, the generic and hub NPCs, the merchants, the other franchises and the 17 tier boss skins of 3.37.0.

### Not seen in a game
Everything was checked in the software preview renderer (flat light, no 3D hair motion) and by the pure tests only; how the HD detail, the glow and the hair read in the game at distance was not seen. The wikis could not be fetched (English and Japanese both blocked), so every look is from memory plus the repo docs; the painters flag what they could not match. Known weaker spots: the overlay is one pixel thick, so there are no truly bulky pauldrons or collars and the colour blocking is softer than the references; several hair cuts read flat from behind (Meliodas, Asta and Yami's spike-tall crown, Noelle's twin-tail cap, Magna's mohawk, Secre's and Marx's bob, Merlin's bob); Mimosa's hair bow cannot be drawn under the hair cap; very pale hair shows grey in the preview (the colours are tuned for the in-game tint). Decisions for you: King's colours follow the 64x64 sheet (cream, green, gold) while your reference 156 shows navy, teal and gold; Nacht's four chest gems are painted on the coat because his model has none (`GEMS_ON_SKIN = False` in `tools/arc_hd/chars/nacht_faust.py` undoes it).

## [3.39.0] — The 16 light Tier List bosses get their anime powers, balanced by a measured band

Design, constants and tables: `docs/bosses/tier_powers.md` (a test keeps it in step with the code). Light Yagami (his own scene), the Zogratis bosses and the arcs' characters are not touched.

### NEW
- **16 boss traits** (`TierTrait`, run by `TierTraits`, all server side): slow field, steam, Hierro armour, the Balance, soul marks, mirror stance, system lock, pull, spore poison, fusion, sight, Karma mark, echo, untouchable guards, climb, shield break. Each has a price, a counter and a window in which it is off or weak. Six of them hang on one named move of the boss (Balance, Mirror, Pull, Karma, Echo, Untouchable). Every one of the 16 bosses carries one or two (budget F 5 points, D 7, C 9, B 11, A 13; the next letters are already priced).
- **Three new move statuses** (appended to `TierMove.Effect`): POISON (never lethal), SHIELD_BREAK (a raised shield is disabled 5 s) and STRIP (beneficial effects removed: one per hit, all of them from an ultimate or a crowd move).
- **Re-cut moves for all 16** (numbers, statuses and a few shapes) so Foxy, Ao and Code no longer play alike; Zetsu and Orochi poison, Sogou strips, Morgan breaks shields, Bertholdt's steam ignites, Big Mom's Soul Pocus marks every bolt it lands.
- **Balance rules as code and tests.** `TierBalance` (pure) simulates a boss for 180 s and prints its pressure (damage per second); inside a tier every boss must lie within ±25% of the tier mean at 60% power, an ordinary hit is at most 1.6x the boss's attack and an ultimate at most 2.0x, and a row may not spend more than its budget. `tools/tier_bosses/tier_pressure.py` is the deterministic Python twin (retune a row without compiling). Tests: `TierBalanceTest`, `TierStateTest`, `TierPowersDocTest`; server self-tests `tier.power.data`, `tier.power.live` (real bosses, FakePlayers), `tier.power.state`.
- **Two server settings** (`nusmp/nusmp-arc-server.toml`, section `[arc]`): `tierPowers` (default true; false = the plain moves only: no traits, no new statuses) and `tierPowerScale` (0.5 to 2.0, default 1.0, scales every trait's strength: radius, reduction, percentages; never a duration).
- Cost (worst case): once a second per boss one foe query of at most 24 foes (so at most 144 foe checks a second with the default 6 bosses), one 16-point particle ring while a field or stance is up; at most 4 pull impulses and 2 echo tasks per use of the bound move; five small maps per boss held to 24 players each and pruned every second; no entity, block or chunk work; no packets of its own; a hook that throws is caught and logged once.

### REPLACED
- The moves of the 16 bosses were retuned in place (same ids and names): hits and cooldowns of the high bosses came down (Big Mom 5.41 to 4.29, Jugram 4.58 to 3.86, Rachel 4.34 to 3.80, Yammy 3.42 to 3.00, Orochi 3.35 to 3.09), the low ones went up (Sogou 1.96 to 2.40, Bon Clay 2.05 to 2.37, Code 2.87 to 3.40, Ao 2.89 to 3.24, Foxy 3.20 to 3.71, Morgan 3.06 to 3.55). All sixteen now lie inside their band (F 2.03 to 3.38, D 2.83 to 4.71).
- **Charlos and Malty:** their guard call is now an ordinary move (three guards, 4 s of 35% less damage) and the ultimate is a new circle-slow move (Slave Collar Detonation, Slave Crest Curse), because Untouchable may not sit on an ultimate. Spore Cloud (Zetsu), Venom Mist (Orochi) now poison instead of slowing; System Lock (Sogou) now strips instead of slowing.

### KEPT
- Every boss's stats, floors, look, loot and voice; the tier stat table; Light Yagami; the 6% per second damage budget, the power curve, the Gates and the telegraph rules. With `tierPowers` false the bosses fight with their plain moves (the retuned cooldowns and damages stay).
- The arcs' HD work in progress that is already in the tree (SDS and Black Clover NPC skins, `tools/arc_hd`) rides along unchanged; its own release is next.

### Not seen in a game
Nothing was played. The pressure numbers come from the simulator and the tests, the live traits are covered by the server self-test only; whether armour/untouchable at 35% feels fair, and whether a late fight (climb and fusion steps push Big Mom to 4.93 at 100% power) is too hard, needs a real fight. The pressure number does not see the defensive and control traits, so Yammy, Charlos and Malty were deliberately kept in the middle or low half of their band. The wikis could not be fetched: every anime power is from memory (named / theme / filler tags in the roster rows). The 1-of-1 player skill each boss should drop is a separate later release.

## [3.37.0] — The 17 tier bosses are remade by hand in HD (256x256) with new, attached 3D hair

### NEW
- **HD boss skins.** All 17 Tier List bosses (Ao, Axe-Hand Morgan, Bertholdt Hoover, Big Mom, Charlos, Code, Foxy, Jugram Haschwalth, Kurozumi Orochi, Light Yagami, Malty Melromarc, Mr. 2 Bon Clay, Rachel, Shou Tucker, Sogou Nobuyuki, Yammy Llargo, Zetsu) have a hand-painted 256x256 skin (4x the detail, same UV layout) with cloth folds, stitching, metal trim, outlines and proper anime eyes, plus 256x256 glow maps where they glow. The HD tools are in `tools/tier_bosses/hd/` (`hdlib.py`, one module per boss); how to add a character: `docs/bosses/hd_outfits.md`.
- **16 reworked anime hair styles, nothing floats.** Every piece of every `anime_*` style is attached to the head or to another piece (new Python and JUnit check `HairAttachedTest`). New styles: `anime_spike_tall`, `anime_spike_swept`, `anime_curls`, `anime_afro_wide`, `anime_flattop`, `anime_bangs_long`; the earlier `anime_*` styles (spiky, afro, mane, short, swept, long, topknot, hood) are rebuilt with thick, overlapping spikes and attached puffs. At most 180 quads per style.
- **Hand-painted character modules** (`tools/tier_bosses/remake/<id>.py` 64x64 and `tools/tier_bosses/hd/<id>.py` 256x256) and a loader in `gen_tier_looks.py` (`--size 64|128|256`, `--flat`, `--generic`).
- Docs: `docs/bosses/anime_style_v2.md`, `hd_outfits.md`, `hd_outfits_a..d.md`, `remake_a..d.md`; previews in `docs/previews/tier_style_v2..v4/` and `hair_v2/`.
- Cost: textures only, about 0.5 MB of GPU memory per HD boss (about 9 MB for all 17 with glow maps); no tick work, no packets, no new draw calls. Hair is the existing kit hair, at most 180 quads per style.

### REPLACED
- The 17 boss skin PNGs and glow maps (same file names, repainted, now 256x256) and their hair entries in `looks_tier.json`; the `anime_*` hair styles (unreleased since 3.37 work started, rebuilt in place).
- The engine's size rule: a skin or glow map may be 64, 128 or 256 square (`SkinPath.validSkinSize`, `PlayerModelAudit`); a glow map must match its skin.

### KEPT
- The 64x64 hand-painted modules (`remake/`) and the generic painter (`anime_skin.py`, `--flat`), the 23 classic hair styles (pixel-identical), every other character and skin.

### Not seen in a game
Everything was checked with the software preview renderer and the pure tests only; hair motion, in-game light and glow, and HD detail at distance were not seen in a game. The wikis could not be fetched, so every look is from memory. Known weaker spots: Code's spikes read like a crown from behind, Zetsu's hood is a plain mass, Jugram's and Rachel's back hair is flat, Morgan's flat-top looks like a hat block, the hair sheets are still 64x64.

## [3.36.0] — Skill books, the Celestial Gate and Requip are removed; the witch sells new goods; Light Yagami, the first gag boss

### NEW
- **Black Market witch: new goods (data only).** A new stock kind `item` rolls items from tag pools or single ids (`#c:ingots`, `#c:gems`, `#c:foods`, `#minecraft:logs`, ender pearl, Tensura crystals, ...) with a price range and a stack size. All players see the same shelf; it changes at every restock (world seed + restock period). Her `stock.json` now has 20 lines. A buy-low-sell-high guard (`ShopLoopGuard`) drops any offer that could be sold back for a profit. Prices are one number each in `stock.json` and can be retuned with `/reload`. See `docs/black_market_goods.md`.
- **Typed shops for future NPCs.** Per-shop files `data/nusmp/black_market/shops/<id>.json` and `types.json` (`general`, `food`, `ores`, `potions`, `tools`, `armor`, `magic`, `building`, `materials`): a shop only accepts goods of its own type. No second shop ships yet; a future NPC calls `ShopService.shelf(server, "<id>")`.
- **Light Yagami, rank F gag boss** (`docs/bosses/light_yagami.md`). Not a fight: a scripted scene (chip beat, raised pen, writing, 9.5 s) that ends in a real death with one of two spoken quotes, unless the player kills or knocks Light away first. Setting `lightDeathNoteLethal` (server config, default true; false = harmless joke). Original look (dark suit, teal notebook); drop your own skin PNG over the same file names to change it. Three new voice lines (`light_chip_line`, `light_death_just_as_planned`, `light_death_i_am_justice`).
- Boss, roster and teacher-system design documents (`docs/bosses/RULES.md`, `docs/bosses/roster.md`, `docs/dungeon/teacher_system.md`): documents only, nothing built from them yet.
- Cost: no per-tick work for the shop (a shelf build is at most 32 slot rolls, once per shop action, one 2 to 3 KB snapshot to the acting player). Light: one comparison per tick while idle, at most 4 scenes on the server, at most 2 tiny packets per viewer per scene, at most 24 rectangles per frame.

### REPLACED
- The witch's empty shelf is replaced by the 20 item lines. (The test that asserted an empty shelf now asserts that the shelf holds no book.)

### REMOVED (owner request)
- **All skill books** (`skill_book`, `sp_book`, Fairy Tail, Celestial and Requip books), **the unique skills that existed only through them**, the Fairy Tail skills, Celestial Spirit Magic, **the Celestial Gate, keys, Spirit World and King, and the Erza Requip skill** with its armoury, weapons and armour sets. About 2,500 files, mostly textures, geo files and animations. See `docs/skill_books_removed.md`, `docs/fairy_tail_celestial_books_removed.md`, `docs/celestial_requip_removed.md`, `docs/skilltree/REMOVED.md`.

### KEPT
- Save compatibility: the data component ids `skill_book_id`, `sp_amount`, `sp_kind`, `skill_book_rarity` and the attachment ids `nusmp:celestial` and `nusmp:requip_armoury` stay registered as inert holders; retired skill ids stay in `LegacyIds` and `LegacyMigration` clears them from players at login and respawn. Enum entries (auras, stock kinds `route_book` and `sp_book`) stay. The witch still buys goods. Storm Magic, the 16 F/D tier bosses and the Time Magic VFX are untouched.
- Honest: nothing was seen in a game. Old book stacks in chests and the removed skills vanish on load; Celestial blocks and entities from old worlds load as unknown and are dropped. The Gradle build, the full test sweep and the server smoke test (including the new `tier.light.*` and `skillbook.shop.*` self-tests) run only in CI. The `c:` tag names in the witch's file are written from memory of NeoForge 1.21.1: a wrong tag shows up as a failing smoke check or a missing line, not a crash.

## [3.35.0] — The Millennium Items are remade to match the wiki and the anime

### NEW
- **Eight wiki powers**, one act each: Puzzle *Duel Monster* (one spectral ally for 45 s), Eye *Seal in a Card* (a mob is held and marked; a boss or player only falters) and *Sight of the Dead* (undead and dying foes shown, night vision), Ring *Seal a Soul* (a small mob is sealed, feeds mana and health; a great soul is only hurt), Rod *Seal in a Tablet* (up to 3 mobs on a line held in stone), Key *Redecorate the Soul* (one mob becomes a puppet, sneak, 2 a day), Scale *Fuse Monsters* (up to 5 foes pulled together, harder per foe), Necklace *Sight of the Past* (whoever hurt you is shown and marked). Each has its own VFX and a cooldown and daily limit.
- Carriers (old and recent) and wiki powers in every tooltip; the pure rules (`holdTicks`, `fuseFactor`, `sealable`) in `Wave101Rules` with unit tests; a self-test check that the eight acts are registered.
- Cost: no per-tick work; each act runs once per use under `SafeCast`; holds are capped at 5 minutes, fusions at 5 foes, puppets one per wearer. The models are smaller than the old ones (Rod 1902 quads, worn models 630 to 1282 quads).

### REPLACED
- The seven models (worn models, 16x16 sprites, the Rod mesh and skins, the grip golden row of the Rod) are rebuilt as plain gold canon shapes. The old lapis bands, circlets, motes, halos and fate wheels are gone from the registry; the old builders stay in `tools/relics/new_wave101/items_*.py` unused.
- The seven descriptions are rewritten to the wiki powers.
- `Wave101ModelsTest` guards that encoded the old ornamented look are relaxed for the seven Millennium Items only (no nebula pass, no additive halo, at least 2 animation groups, 1 glow layer and 1 particle layer; skins need a tenth of the atlas instead of a fifth). The other eight relics keep the strict rules.

### KEPT
- Every existing act (Other Me, Shadow Game, Mind Read, Truth Gaze, Dowsing Needles, Draw Power, Mind Control, Pharaoh's Command, Judgement Strike, Open the Soul Room, Mind Garden, Weigh the Heart, Ammit's Verdict, Foresight, Prophecy), all passives, the set bonus, ids, slots and damage numbers. Acts are now 2 to 4 per item.
- Honest: nothing was seen in a game. The previews show each model alone, not on a player body, so where the Ring hangs, the Key sits at the belt and the Necklace lies on the chest are not confirmed. The Eye's, Scale's and Necklace's glow colours are still teal or cyan from the old palette; gold would be a one-line change. The sentient skill-sword file needed nothing new: it is the existing Shishou.

## [3.34.0] — The unfinished voice lines are recorded (Spirit of Darkness, Spirit of Light, Gnome, Undine, Sylph, Shishou)

### NEW
- **173 spoken lines**, the ones that earlier runs could not record because the voice account ran out of credits: Spirit of Darkness 23 (idle, low, kill, died, power, power_end; now 47 of 47), Spirit of Light 22 (beam 2-5, pulse, damage, low, win, death, idle; now 35 of 35), Gnome 6 (lowhp_2, victory_1-2, death_1, doze_1, idle_1; now 21 of 21), Undine 27 (cast 6-8, wave, hurt, idle, low health, win, died_2; now 40 of 40), Sylph 54 (every group but link_1-2; now 56 of 56) and **Shishou 41 (all of them; now 41 of 41)**. Each character keeps the voice its earlier lines used (Oliver, the Spirit of Light voice, the Gnome voice, Julie I, Candy); Shishou speaks with the owner-chosen **Jay - British, well-spoken, calm, husky.** Model `eleven_v4`, one take per line, delivery tags from the manifests.
- Each line is converted by its character's existing converter (`tools/audio/*_voice*.py`: mono 32 kHz, silence trimmed, about -16 LUFS, Ogg Vorbis q3) and registered by those tools in `sounds.json`, the subtitle fragments in `tools/lang`, the Java line lists (`SpiritLightVoiceLines`, `UndineLines`, `SylphVoiceLines`, `ShishouVoiceLines`, `VoiceCatalog`) and `spirit_dark_voice.json`; the reports in `tools/audio/*_report.json` are refreshed. Docs updated: `docs/magic/{spirit_dark,spirit_light,gnome,undine,sylph}.md`, `docs/items/shishou.md`.
- Cost: no new code and no new settings. About 6.2 MB of Ogg in the jar (Darkness 1.4 MB, Sylph 1.4 MB, Shishou 1.0 MB, Light 0.9 MB, Undine 0.9 MB, Gnome 0.5 MB). The speech gates and caps are unchanged: one line per listener per few seconds, listeners within 32 blocks only, per-group cooldowns, packets of one id.

### REPLACED
- Nothing. (A first set of Shishou lines made with a voice I had picked, "Blue - Commander with Grit", was replaced by Jay before any release; it was never in a jar.)

### KEPT
- Every older line, the 120 older voice lines, the synthesised cues and the fallback to them when a line has no file.
- Honest: no take was heard in a game, and each was picked as the single take generated, without listening. `hurt_3`, `hurt_4` and `feast_1-4` of the Spirit of Darkness were cut from one six-line take at the pauses (not confirmed by ear). Whether the ElevenLabs voices may be shipped in a public mod is not cleared (library voices carry their own conditions; a paid plan is needed for commercial use): the owner must check it.

## [3.33.1] — The Tier List bosses wear the anime skin style of the owner's reference sheet

### REPLACED
- The skins of the 16 tier F and D bosses (`textures/entity/playermodel/<id>.png`, `_glow.png`) are repainted in the style of the owner's reference sheet of anime skins: larger shaded eyes with a lash line, a vivid iris and a highlight, thin brows, a tiny mouth, blush, soft light-to-shade gradients on every garment with cool shadows and warm lights, clean fabric (no noise), cuff bands, trouser stripes, ruffled hems, knee socks under skirts, bright collar edges, and the hair painted on the skin's hat layer (fringe, side locks, lit crown band, long hair down the back for long styles).
- Their look entries no longer name a kit haircut (the hair is on the skin), so the chunky cap box of the kit's hair no longer covers the painted hair. KEPT: every kit hairstyle and every other character's look; `gen_tier_looks.py --plain` paints the first kit style again.

### NEW
- `tools/tier_bosses/anime_skin.py` (the painter), `preview_tier.py` (renders the 16 as characters, front and back) and `preview_heads.py` (face close-ups).
- Cost: none at run time (same 64x64 skins, same bodies; only pixels changed).
- Honest: the painter is a first pass at the reference's look; seen only in the software preview, not in a game.

## [3.33.0] — The Tier List, first batch: 16 light bosses (tiers F and D) on floors 1-20 of the Mega-Dungeon

### NEW
- **Sixteen bosses from the owner's tier list**, as floor bosses of the early floors (1-20): tier F: Kurozumi Orochi, Mr. 2 Bon Clay, Sogou Nobuyuki, Charlos, Yammy Llargo, Zetsu; tier D: Malty S. Melromarc, Rachel, Jugram Haschwalth, "Big Mom" Charlotte Linlin, Code, Bertholdt Hoover, Morgan, Foxy, Shou Tucker, Ao. Each has five moves (four plus an ultimate), its own name, boss bar, colours, three lines, floors, magic stone loot and a painted skin on **the mod's player-model kit** (the same vanilla-player body, skin and hair layer the other humanoid bosses use: `textures/entity/playermodel/<id>.png`, glow maps where a character has glowing parts, and a look in `playermodel/looks_tier.json`).
- **Light-boss framework** `arc/tier/`: `TierLetter` (the ladder F ... SSS+++ with stats and floor bands), `TierMove` (nine bounded move kinds as data), `TierRow` (a character as a data row), `TierRules` (the house rules, checked by a test and a self-test), `TierMoves` (rows to framework moves), `TierBoss` (one class for all), `TierBosses` (registration), `TierRosterF` / `TierRosterD` (the rows), `TierSelfTests`.
- New saga **The Tier List** (`ArcSaga.TIER_LIST`, appended last) with its reward and arena shape.
- Settings (server, `nusmp/nusmp-arc-server.toml`): `tierBosses` (default on; off restores the dungeon without them) and `tierBossMax` (default 6: how many may be alive at once).
- `ArcLook` gets a `skin` component (default empty, so every existing look is unchanged) and `ArcBossRenderer` applies it: a character can wear its own texture on a shared model.
- Skin and look tools `tools/tier_bosses/tier_specs.py` + `gen_tier_looks.py` (paint the 64x64 player skins with the art-kit painter and write `looks_tier.json`; `PlayerLookTables.FILES` gets the table appended, `PlayerModelTable.ARC_BOSSES` gets the tier ids through the pure list `arc/tier/TierRoster`). Docs: `docs/bosses/tier_f_d.md`.
- Tests: `TierBossesTest` (rules for all rows, unique ids and names, floors, ladder, skins, language names); CI self-tests `tier.roster`, `tier.moves`, `tier.spawn` (the smoke list now expects the prefix `tier`).

### REPLACED
- Nothing. Everything here is new.

### KEPT
- Every existing boss, saga, floor boss, model and setting. The only shared code that changed is appended: one registration line, one saga value, two switch cases, one config pair, a skin component with a defaulted constructor, one file in the player-look table list and the tier ids in the player-model boss set. REPLACED: nothing from before; the first recolours of the shared body (`arc_<id>.png`, `tools/tier_bosses/gen_tier_skins.py`) stay in the jar as the fallback the renderer uses if the kit is off.

### Cost (worst case)
- One light boss decides once a second and runs one move at a time. A move touches at most 24 foes, 5 bolts or volley shots (staggered), 4 wisps or swarm bursts; no per-tick world scans, no chunk loads; at most `tierBossMax` (default 6, hard limit 24) light bosses are alive at once; effects go to nearby players only through the existing perf budgets; the boss leaves the live set when it leaves the world. One extra texture pair per character (small 512x64 PNGs).

### Caveats
- Not seen in a running game: the moves, the numbers and the skins are checked by tests, the rules and the CI server smoke test, not played.
- The English and Japanese wikis could not be reached from the build environment, so **no move was checked against a wiki**. All were written from memory and tagged named / theme / filler in `docs/bosses/tier_f_d.md`; Rachel, Code and Ao are mostly filler.
- The sixteen are player-model characters (skin + hair, no extras models or props yet); the full-boss tiers S and up will get their own models later.

## [3.32.0] — Smaller jar: models packed in a compact binary form + a fixed detail limit (setting-free, build switches)

### SMALLER (owner decision)
- **The big text models are packed into a compact binary form inside the jar.** 3,198 mesh files (`weapon_meshes`, `weapon_meshes_vu`, `weapon_meshes_sz`, `weapon_meshes_vu_sz`, `djinn`: 294 MB of text in the source tree) become 15.3 MB of packed files with the same names (`NMSH` header + deflate; corners shared by neighbouring quads are stored once, numbers as varints). **Same look: the packing is lossless**, every file is unpacked again at build time and compared with its text, and a difference fails the build. In the jar this is about 18 MB less (the text was already deflated to about 33 MB there).
- **A fixed detail limit on the heaviest models**: a mesh with more than 3000 quads (6000 triangles) loses its smallest quads (by surface area) until it fits. 52 meshes are over the limit (103,449 small quads left out; the worst is the Cardinal Halo Chakram, 7566 -> 3000 quads, 27% of its surface). What is never cut: the quads that give each layer its length, grip and scale (extremes of x, y, z), every void and halo-card quad, and the orbit groups. The cut only touches the copy inside the jar; the source files keep every quad.
- The big win of the jar is elsewhere (about 241 MB of PNG textures); this release only does what was asked for the models. See `docs/mesh_packing.md`.

### NEW
- `mesh/MeshPack` (the codec), `MeshText` (the loader shim), `MeshCap` (the detail limit), `MeshPackMain` + Gradle task `packMeshes` (build step), `tools/mesh_cap/preview_cap.py` (old-vs-new pictures).
- Loaders (`WeaponRenderer`, `VuRenderer`, `CarriageMesh`, `DjinnMeshes`) read both forms: they look at the first four bytes and fall back to plain text.
- Build switches: `-PpackMeshes=false` (jar with plain text, as before), `-PmeshQuadCap=<n>` (default 3000, `0` = keep every quad), `-PmeshCapDump=<dir>` (write the cut meshes as text to look at them).
- Tests: `MeshPackTest` (round trip of every shipped mesh, odd lines, damaged files), `MeshCapTest` (extents, protected layers, determinism); CI self-test `mesh.pack`; the build workflow checks that the jar holds `NMSH` files.

### REPLACED
- The plain text copies of the 3,198 meshes inside the jar are replaced by the packed (and, for 52, cut) copies, as the owner asked.

### KEPT
- All plain text meshes in the source tree and in git, plain-text loading (resource packs and older jars still work), every quad of every mesh when built with `-PmeshQuadCap=0`.

### Cost (worst case)
- Build time only, plus one decode of one mesh when the weapon first draws (a few ms, off the render path as before). No new runtime packets, entities, or per-tick work. Cut meshes draw fewer quads, so client draw cost goes down.

### Caveats
- Not seen in a running game: the pictures in `tools/mesh_cap/preview_cap.py` are flat-shaded drawings of the mesh files, not the in-game render. Small pieces of fine detail disappear from the heaviest models (e.g. the ring under the Demon-Slayer Sword's pommel is much thinner); `-PmeshQuadCap=0` brings every quad back.
- The dev server and the CI smoke test read plain text from the classes folder, so the packed form is proven by the `mesh.pack` self-test, the per-file check in the build and the new jar check, not by the booted game.

## [3.31.0] — Veldanava casts the base Tensura moves (setting `tensuraMoves`) + the world-join fix

### FIXED (world could not be joined with Ako's Evil Skill Tree)
- **All 284 skill-tree files moved from `data/nusmp/skill_trees/` to `data/nusmp/unique_skills/`** (the alias folder `RouteLoader` already reads, same route ids, same schema, no change in the game). Ako's Evil Skill Tree syncs every mod's `data/*/skill_trees` folder to the client as one string; ours made it 2.9 million characters against a limit of 1,048,576, so the client was disconnected when the world loaded (and the next load then threw the `jei-server.toml` config error). `skill_trees` is now empty on purpose; `ShippedFolderTest` keeps it that way. A datapack may still add files to either folder.
- The `veldanava.boss` self-test no longer fails when another mod clamps his health attribute below 5,000,000 (CI showed 10,000); the damage divisor already makes up the difference and the test checks the shown health.

### SMALLER (owner decision)
- **The 14 weapon skins of `entity/weapon_vu` that were 2048 px are now 1024 px** (alpha-aware Lanczos, `tools/downscale_weapon_skins.py`; the models use normalised UVs and the glow/veins maps were already 1024 px, so nothing else changes): about 71 MB of skins became 23 MB, and the folder as a whole went from ~99 MB to 30 MB uncompressed. The 2048 px originals are in git history (3.30.0). Detail on the blade is a little softer when held very close.

### NEW
- **Tensura's own versions of his Tensura moves.** Absolute Severance, Black Lightning, Black Lightning Blast, Death Tornado, Disintegration, Hell Flare and Megiddo are now drawn by the base Tensura Reincarnated entities (`severance_cutter`, `black_lightning_bolt`, `black_lightning_blast`, `death_tornado`, `disintegration`, `hell_flare`, `megiddo_bubble`), with Tensura's own models, animations and sounds. They are found by registry id at run time (`VeldanavaTensura`), so a Tensura version without one of them simply keeps the 3.30.0 effect for that move.
- **The Tensura entities are only the look and the sound.** Each is spawned with its own damage, secondary damage, knockback, burn, mob effect, fire and explosion turned off; the damage stays in the boss's capped, budgeted path (DPS budget, damage cap, Anti-Totem), so the fight is exactly as hard as in 3.30.0.
- Server setting `tensuraMoves` (default **true**) in `nusmp/nusmp-veldanava-server.toml`. `false` brings back the 3.30.0 effects exactly (and `classicMode = true` still brings back the 3.11.0 boss).
- Tests: `VeldanavaTensuraTest`; CI self-tests `veldanava.tp_*` / `veldanava.tpo_*` (every Tensura entity driven next to a zombie and a stand-in player, alone and owned by the boss), `veldanava.tensura_aim` (beam directions) and `veldanava.tensura_moves` (the seven moves played tick by tick).

### REPLACED
- The 14 weapon skins (2048 px -> 1024 px, see SMALLER above).
- Nothing else is removed. With `tensuraMoves = true` the seven `VELD_*` effects of 3.30.0 are no longer played, except as the fallback when a Tensura entity cannot be made.

### KEPT
- All 3.30.0 effect layers, shapes and preview scenes (the fallback and the `tensuraMoves = false` look), all damage numbers, the telegraph sigils, every older move.

### Caveats
- `veldanava.orb` (grant the skill to a stand-in player) fails in CI since before 3.30.0 ("The skill could not be given"); not changed here, it needs a look with a real player.
- Not seen in a running game: the CI server only proves the entities spawn, tick, hurt nobody, burn nobody (the bolt is visual-only and the Hell Flare field never hits) and change no block; how they look in motion and from which angle is for a player to judge. The Black Lightning Blast is six beams round him (Tensura's blast is a beam), while its damage is still the disc of 3.30.0.

## [3.30.0] — Veldanava, the anime Creator God (setting `classicMode`)

### NEW
- **God-tier Veldanava** (`VeldanavaStats`): exactly 5,000,000 health, attack 80 (one-shots an unarmoured player), speed 0.55, armor 30 / toughness 20, knockback resistance 1.0, follow range 96. Vanilla's 1024 health cap is lifted for that one attribute (`HealthCap`); if a runtime refuses, a damage divisor keeps the fight the same size.
- **Nullifications:** fall, fire, lava and wither damage are refused; poison, wither, slowness and every other potion or status effect cannot be applied.
- **Ultraspeed Regeneration:** heals 0.1% of his maximum per second while fighting (setting `regenPercentPerSecond`), unless he is hit by the counter-element (damage type tag `nusmp:veldanava_counter`: `conceptual_severance`, `out_of_world`), which breaks it for 6 seconds.
- **Boss bar per form** (`VeldanavaBar`): teal dragon, white-gold Creator God, violet-crimson Dark Avatar; pulsing title and symbols, flash while changing body, yellow while exposed or guarding, red while regeneration is broken, a status line, and "4,999,200 / 5,000,000".
- **Six new moves** with their own effects: Absolute Severance, Black Lightning, Black Lightning Blast, Death Tornado, Disintegration, Hell Flare, and a second ultimate, Megiddo. Seven new `VELD_*` visual shapes with layers and preview scenes.
- Server settings `classicMode` (false), `healthTotal` (5,000,000) and `regenPercentPerSecond` (0.1) in `nusmp/nusmp-veldanava-server.toml`.
- Tests: `VeldanavaAnimeTest`; the rules, source-scan tests and the `veldanava.*` self-tests cover the new numbers.

### REPLACED
- Outside `classicMode`: the 3.11.0 stats (4000 health, attack 18, speed 0.36, armor 12 / toughness 6, follow 64) and the old resistance list.

### KEPT
- All older moves, forms, models, loot and boons; `bossHealth` and the 3.11.0 behaviour come back with `classicMode = true`.

### Caveats
- Not seen in a running game. 5,000,000 health is practically unkillable at ordinary damage (lower `healthTotal` if needed). The health cap is lifted by reflection.

## [3.29.0] — A signature effect for each of the ten Evolution Ultimates (setting `visual.uniqueUltimates`)

### NEW
- **Ten unique Ultimate effects.** Iron Shadow Dragon Mode, Satan Soul: Hell's Core, All Crush, Water Body: Great Flood, Monarch of Shadows, Chairman's Last Stand, Devouring Shadow, Final Dose, Disaster of Floods and Elf Ring: Thousand Elf each play their own effect (shapes `ULT_*`, ten new layers), instead of a generic circle, pool or burst. Gajeel: iron dragon and rust. Mirajane: pentacle, bat wings and a black core. Gildarts: a cracked-glass disc that lets go. Juvia: a water wall, a water woman and a crashing wave. Ashborn: shadow soldiers, a crown and a violet pillar. Go Gun-hee: a gold guild seal, light lances and thunder. Regis: a shadow maw of fangs closing on a wolf head. Lee Seolhwa: needles that close into a venom flower. Shin Yoosung: a storm tide with monsters on the crests. Lefiya: a vast elven circle with ten small circles firing borrowed spells. Details, costs and previews: `docs/vfx_remake/unique_ultimates.md`.
- Client setting `visual.uniqueUltimates` (config/nusmp/nusmp-ultimates-client.toml, **default on**): off plays the generic effect each Ultimate used before 3.29.0.
- Self-test `evolution.ultimatevfx` (CI server smoke test) and `UniqueUltimatesTest`: every unique shape is used by exactly one shipped Ultimate, has its layer and scene, and the switch restores the old shapes.

### REPLACED
- The effect of ten Ultimates (their `vfx` entry in the line rows and generated skill trees). The old shapes (SHADOW_POOL, DEVIL_CIRCLE, ASH_FORMATION, WATER_BURST, SPIRIT_AURA, POISON_BREATH, ELF_CIRCLE) stay in the mod and are used again when the setting is off. Older skill books are unchanged.

### KEPT
- Damage, radius, cooldown and every other number of the ten Ultimates; the dormant shapes of 3.28.1 are now filled in (same names).

### Cost (CLAUDE.md rule 11)
- Server: nothing added (same single effect packet, only the shape id differs). Client: at most 400 vertices per activation, worst measured 384, constant loops, no per-frame collections, deterministic from the seed; one activation per Ultimate cast (cooldowns 15000-18000 ticks).

### Not verified / caveats
- Seen only in the headless preview, not in a game: depth against blocks, real lighting, blending and texture filtering are unchecked. Weak spots: the Iron Shadow Dragon head is a spiky camera-facing shape, the Disaster of Floods monsters read as dark blobs, the Great Flood wave is boxy, the Devouring Shadow head reads as a shadow-cat more than a wolf, and the flashes of Chairman's Last Stand and Thousand Elf are heavy at their peak.

## [3.28.1] — Worn relics drawn the 1.41.0 way again (setting `relicfx.classicWorn`)

### FIXED
- **Worn relics did not all show on the player.** Multiverse 1.41.0 (build 213) drew every relic a player had in a Curios or armour slot; later releases put a per-relic plan (`WornPlan`) in front of that draw and not every relic got through it. New client setting `relicfx.classicWorn` (config/nusmp/nusmp-relicfx-client.toml, **default on**) draws the worn relics exactly the way build 213 did: its own renderer, else the library model (best grade first), else the plain box of its slot (a slot with no box gets the floating charm, never nothing). The Curios eye icon, `relicfx.hideArmourRelics`, `relicfx.showWorn`, the distance cull and invisible/spectator wearers still hide relics as before. Off = the plan-driven layer of 3.28.0, unchanged.

### NEW
- Setting `relicfx.classicWorn` (client, looks only). Dormant groundwork for the unique Ultimate effects: ten new `VfxShape` names (`ULT_IRON_DRAGON` ... `ULT_THOUSAND_ELF`, appended) with empty placeholder layers and the same names in the art catalogue. No skill uses them yet (the ten Ultimates keep their old effects), so nothing changes in play. The Ultimate burst effect now lasts 20 ticks instead of 16.

### REPLACED
- Nothing. The plan-driven draw is kept behind the setting.

### Cost (CLAUDE.md rule 11)
- Client only, no server work, no packets. The classic draw reads the same cached relic list as before (`Relics.locatedList`) and draws through the same budgeted library (`relicfx.quality`: at most about 2400 / 4200 / 6000 vertices per player); wearers beyond 32 blocks are not drawn.

### Not verified / caveats
- Nothing visual could be run here (no game, no Gradle). The classic path is a port of the 1.41.0 loop onto the current relic list; whether every relic now shows needs a look in game. If one still does not, `/multiverse relic debug` says why.
- Jar size (about 417 MB): not a fat jar (no shadow plugin, no `.git`/`run` files); the size is real content: about 300 MB of PNG, of which 14 weapon textures are 2048x2048 (5 to 9 MB each). The PNGs are already optimally compressed; shrinking them means lowering their resolution, which is the owner's decision (see the report).

## [3.28.0] — Third Evolution batch: ten more Unique skills (Fairy Tail, Solo Leveling, Omniscient Reader's Viewpoint, TBATE, DanMachi)

### NEW
- **Ten more Evolution Unique skills** (10 new books, 284 in all), same format and same engine as 3.26.0 and 3.27.0 (no engine change). Fairy Tail gets four: Iron Dragon Slayer (Gajeel; Ultimate "Iron Shadow Dragon Mode"), Take Over: Satan Soul (Mirajane; "Satan Soul: Hell's Core"), Crash Magic (Gildarts; "All Crush") and Water Body (Juvia; "Water Body: Great Flood"). Solo Leveling: Ashborn, the Shadow Monarch ("Monarch of Shadows") and Chairman Go's Fist (Go Gun-hee; "Chairman's Last Stand"; his team buff "Hold the Line" sits on a normal finisher). Omniscient Reader's Viewpoint: Lee Seolhwa, Needle and Blade ("Final Dose") and Shin Yoosung, Monster Gate ("Disaster of Floods"; her team buff on a normal finisher). TBATE: Regis Leywin, the Devouring Shadow ("Devouring Shadow"). DanMachi: Lefiya Viridis, the Thousand Elf ("Elf Ring: Thousand Elf"). Each has 2 stances, 3-4 stats, 8 arts, 7-8 passives (one Debt store, 2-3 evolved), 2 finishers and a locked Ultimate Evolution.
- Evolution requirements: Gajeel 4,000 damage taken, Mirajane 600 arts cast, Gildarts 120,000 damage dealt, Juvia 12 lethal blows survived, Ashborn 12 boss kills, Go Gun-hee 40 elite kills, Regis 900 kills, Lee Seolhwa 700 kills, Shin Yoosung 350 ally buffs, Lefiya 500 arts cast.
- Rarities: 2 mythic (Gildarts, Ashborn), 4 epic (Mirajane, Go Gun-hee, Regis, Lefiya), 4 rare (Gajeel, Juvia, Lee Seolhwa, Shin Yoosung); each book uses the franchise look of 3.26.0. Ten new 32x32 skill icons, lang keys, research notes in `docs/skills/research/*_c.md`, plan in `docs/skills/evolution_ten_c.md`.

### REPLACED
- Nothing. (All ten are new; no line of the mod covered these characters.)

### KEPT
- Everything of 3.27.0 and before: all 274 earlier books and lines, all looks, the engine, all settings and saves. Juvia's art is "Water Body Form" and Laxus's stays "Fairy Law Dome" because the ids `water_body` and `fairy_law` belong to removed old magics (kept banned).

### Cost (CLAUDE.md rule 11)
- Identical to 3.27.0: counters O(1) per event; Debt tracks at most 20 foes per player and one burst touches at most 16 foes, cooldown 12000 to 18000 ticks; no entities, no per-tick scans, no new packet type. Data only: ten route files read once at load.

### Not included / caveats
- Nothing has run in a real game or under Gradle on this machine; CI builds and runs the server smoke test.
- The wikis could not be opened from the build environment (host unreachable). Canon came from search summaries only: English first, the Japanese searches added little. Many art and passive names are invented in the spirit of the character (marked per skill in `docs/skills/research/*_c.md`); all numbers are the mod's own.
- Canon is thin for Go Gun-hee (mostly invented arts), Regis (no confirmed Shadow technique: shadow arts are invented) and Shin Yoosung (the area form of Beast King's Breath is invented).
- Lee Seolhwa turned out to be the Company's doctor and poison specialist, not a swordswoman as first planned; the id `lee_seolhwa_sword` stays (her blade is invented).
- The characters were chosen by me because no names were given; swapping any is a small change in `tools/lines/rows/`.

### Checked
- Line schema, text, asset, rarity, lang and file tests for all 284 lines; source scans, `ServerSafetyTest`, `ConfigFileNamesTest`; CI server smoke test (existing `skillbook` and `evolution` prefixes cover the new lines).

## [3.27.0] — Another Evolution batch: ten more Unique skills (Fairy Tail, DanMachi, Solo Leveling, Tower of God, God of High School)

### NEW
- **Ten more Evolution Unique skills** (10 new books, 274 in all), same format and same engine as 3.26.0 (no engine change): Fire Dragon Slayer (Natsu), Lightning Dragon Slayer (Laxus; Ultimate "Red Lightning Dragon Mode") and Sky Dragon Slayer (Wendy; team buff Ile Armor on a finisher) from Fairy Tail; Ais, the Sword Princess (DanMachi; Ultimate "Tempest Unbound"); Cha Hae-In's Sword and Baran, Monarch of Demons (Solo Leveling); Anak Zahard and Rak Wraithraiser (Tower of God); Ilpyo's Family Blade and Taejin's Renewal Charyeok (The God of High School). Each has 2 stances, 3-4 stats, 6-8 arts, 6-8 passives (one Debt store, 2-3 evolved), 2 finishers and a locked Ultimate Evolution.
- Evolution requirements: Natsu 150 elite kills, Laxus 8 boss kills, Wendy 400 ally buffs, Ais 800 kills, Cha Hae-In 30 elite kills, Baran 80000 damage dealt, Anak 60000 damage dealt, Rak 700 arts cast, Ilpyo 1500 kills, Taejin 10 lethal blows survived.
- Rarities: 1 mythic (Baran), 6 epic, 3 rare (Wendy, Rak, Ilpyo); each book uses the franchise look of 3.26.0. Ten new 32x32 skill icons, lang keys (name and description per skill), research notes in `docs/skills/research/*_b.md`, plan in `docs/skills/evolution_ten_b.md`.

### REPLACED
- Nothing. (All ten are new; no line of the mod covered these characters.)

### KEPT
- Everything of 3.26.0 and before: all 264 earlier books and lines, all looks, the engine, all settings and saves. Laxus's art is called "Fairy Law Dome" because the id `fairy_law` belongs to a removed old magic (kept banned).

### Cost (CLAUDE.md rule 11)
- Identical to 3.26.0: counters O(1) per event; Debt tracks at most 20 foes per player and one burst touches at most 16 foes, cooldown 12000 to 18000 ticks; no entities, no per-tick scans, no new packet type. Data only: ten route files (about the size of the existing ones) are read once at load.

### Not included / caveats
- Nothing has run in a real game or under Gradle on this machine; CI builds and runs the server smoke test.
- The wikis could not be opened from the build environment (host unreachable). Canon came from search summaries only: English wiki digests first; the Japanese wikis could not be fetched either. Many art and passive names are invented in the spirit of the character (listed per skill in `docs/skills/research/*_b.md`), all numbers are the mod's own.
- The characters were chosen by me because no names were given; swapping any of them is a one-line change in `tools/lines/rows/`.
- Wendy's team buff (Ile Armor) sits on a normal finisher because the Ultimate must be a Debt burst.

### Checked
- Line schema, text, asset, rarity, lang and file tests for all 274 lines; source scans, `ServerSafetyTest`, `ConfigFileNamesTest`; CI server smoke test (existing `skillbook` and `evolution` prefixes cover the new lines).

## [3.26.0] — Skill Books: new look per franchise, rarity tiers, franchise blacklist, ten Evolution skills

### NEW
- **New Skill Book look** (client setting `legacyLook`, default false, file `nusmp/nusmp-skillbook-look-client.toml`): painted 3D books in hand, one look per franchise (11 franchises, Fairy Tail added), five rarities each (common, uncommon, rare, epic, mythic) that add trim and glow; epic and mythic glint, the mythic page edge is animated. 55 body models, 110 inventory icons, item properties `nusmp:rarity`, `nusmp:franchise`, `nusmp:look`. Optional drop shimmer (`dropShimmer`). See `docs/skillbooks_3_26_look.md`.
- **Rarity tiers** (server file `nusmp/nusmp-skilltree-loot-server.toml`, section `[rarity]`: `rarityTiers`, `guardianBookChance`, `rarityBaseChance`): tier 1 Luck- and Looting-scaled weighted drops, tier 2 themed Guardian drops (27 region themes), tier 3 rift pockets (mythic only). Rarity is also stored on the stack (`nusmp:skill_book_rarity`). See `docs/skillbooks_3_26_rarity.md`.
- **Franchise blacklist** (`hideBlockedFranchises`, `blockedFranchises`, default Tensura, Black Clover and Magi): books of blocked franchises no longer drop and are not sold; the files are kept and `/give` still works.
- **Evolution engine** (server file `nusmp/nusmp-evolution-server.toml`, `evolutionSkills`): per-player counters (kills, elite kills, boss kills, damage dealt, damage taken by kind, lethal blows survived, arts cast, ally buffs), evolved passive numbers, the Debt mechanic (`debt_store` passive, `debt_burst` Ultimate) and the locked Ultimate Evolution art. See `docs/skills/evolution_engine.md`.
- **Ten Evolution Unique skills** (10 new books, 264 in all): Rose Shower and True Flame (Tower of God), Dragon Monarch's Breath and Tiger's Claws (Solo Leveling), Uchide no Kozuchi and Astraea's Wooden Sword (DanMachi), Ice-Make and Requip: The Knight (Fairy Tail), Haetae to Jade Emperor and Yeo-Po Bong-Seon (The God of High School). 1 mythic, 4 epic, 5 rare. See `docs/skills/evolution_ten.md`.
- Tests: rarity, evolution, look and asset tests; self-tests `skillbook.rarity.drops`, `skillbook.rarity.read`, `skillbook.blocked`, `skillbook.look.files`, `evolution.counters`, `evolution.debt`.

### REPLACED
- Nothing removed. The default look of every Skill Book changes to the new one; the old look returns with `legacyLook`. The old flat rule "every book glints" becomes "epic and mythic glint" (old rule with `legacyLook`).

### KEPT
- Everything of 3.24.0, the old 1.82.0 models and textures (used by `legacyLook`), all existing books and lines, all old saves. Fairy Tail is a franchise again (the removed Fairy Tail line ids stay removed). Time Magic VFX untouched.

### Cost (CLAUDE.md rule 11)
- Server: no entities, no per-tick work. Counters are O(1) per event; Debt tracks at most 20 foes per player (pruned on hold time, death, logout, dimension change), one burst touches at most 16 foes per cast, cooldown 12000 to 18000 ticks. No new packet type; the route/card wire format gained an appended evolution block.
- Client: one model per held or dropped book, no per-frame allocation, shimmer capped by `BookShimmerRules` and distance-culled.

### Not included / caveats
- Nothing has run in a real game or under Gradle on this machine; CI builds and runs the server smoke test. The look was judged only in the Python previewer (hand scale 0.46 first person / 0.55 third person is tunable; the Black Clover silver relief is faint; mythic claws read as a crest; there is no new generic cover for books with no franchise; real lighting, emissive layer, animated edge, item frames and inventory tint are unverified).
- Looting and Luck reads were never exercised with real potions; the copy of evolution counters on death-respawn is unverified in game.
- Client and server must run the same version (the route/card wire format changed).
- Wikis could not be opened (host unreachable, proxy 403); the canon came from search summaries; several canon names are invented in the spirit of the series (see `docs/skills/research/`). All numbers are the mod's own.
- Haruhime's team buff sits on her first finisher, not on her Ultimate (the Ultimate must be a `debt_burst`).

### Checked
- Test sweep: every test class that reads the repo's files, source scans, `ServerSafetyTest`, `ConfigFileNamesTest`, particle, texture and lang tests; new classes pass individually; the remaining failures equal the stub-classpath baseline of this machine. CI build and server smoke test are run by this release.

## [3.24.0] — Solomon: abilities that hurt and 3D models

### NEW
- **Solomon, abilities that should hurt now do** (setting `solomonUpgrades`, default true; every blow goes through the Balance Law and the active-damage cap):
  - **Arcane Convergence** flings what it drew in back: 40 true damage plus 8 for every projectile, cloud or field taken in (at most 240) to the 8 nearest foes within 16 blocks.
  - **Mana Zone Erasure** has a backlash: each caster whose spell was erased and who stutters loses 5% of its maximum health (at most 24 casters).
  - **Realm of Magic** wears its enemies down: each second every enemy inside (at most 24) loses 1% of its maximum health, on top of the silence and the action lock.
  - The 72 Pillars, Grand Spell Copy and Spell Chain already dealt damage (the pillars 70 each) and are unchanged.
- **Solomon 3D models in the effects** (client setting `visual.solomonModels`, default true, file `nusmp/nusmp-solomon-client.toml`): six real fluted marble pillars with element sigils rise in a ring round each target of the 72 Pillars; a floating open Grimoire with turning pages for Grand Spell Copy and the Realm of Magic; rune-engraved chain links and a sigil head for Spell Chain; Solomon's signet ring with a violet gem over the marked target; rune crystals in the Convergence streams; falling shards of glass for the Erasure. See `docs/vfx_remake/solomon_models.md`.
- Tests: `SolomonModelsTest`, extended `JudgmentRulesTest` and `JudgmentSourceScanTest`; self-test `solomon.upgrades`.

### REPLACED
- Nothing removed. Only while the models setting is on, the particle detail is not minimal and the effect is near: the flat page and book sheets of Copy and the Realm, the flat chain strip of Spell Chain, one rune sprite in five of the Convergence and the falling-pillar light of the 72 Pillars (capped to 3 falling, 3 landing and 4 scars while the ring is drawn) are drawn as models instead; the Mark gets a ring and the Erasure gets shards added.

### KEPT
- Everything of 3.23.0: every old texture and draw call (the fallback when `visual.solomonModels` is off, far away or out of budget), the toggle bits and old saves, the master toggle, the Time Magic VFX (untouched). With `solomonUpgrades` off the abilities behave as in 3.23.0.

### Cost (CLAUDE.md rule 11)
- Server: no new packets, entity spawns or chunk loads. The Convergence burst is one more 16-block box query per press, at most 8 true hits; the Erasure backlash is at most 24 hits on the casters the sweep already holds; the Realm's wear is one `share` call per enemy its pulse already loops over each second (at most 24, no new query).
- Client: at most 100 quads / 400 vertices per effect (the engine cap). Measured worst cases with models on: Copy 41, Convergence 81, Realm 42 (two overlapping 84), Chain 75, Erasure 72, Mark 53, Pillars 88 (18 pillars) / 99 (72 pillars, the buffer stops at 100). Every model asks the budget first and is skipped whole; no allocation per frame.

### Not included
- Not played in a real game, previews are headless only. Known weaknesses: the chain links are rectangular loops rather than round rings; the ring bezel reads flat from some angles; the sigil panels of the pillars are soft at 128 px; the erasure shards are thin slivers edge-on; the 72 Pillars at its full 72 sits at 99 of 100 quads, so a busy view simply leaves the last scars undrawn.

### Checked
- The whole test sweep (every test class that reads the repo's files, the source scans, `ServerSafetyTest`, `ConfigFileNamesTest`, the particle and texture tests): nothing new failed against the baseline (1792 passed; the only differences are the stub-classpath artefacts of `AnimatedIconsTest`); `SolomonModelsTest`, `SolomonShapesTest`, `JudgmentRulesTest` and `JudgmentSourceScanTest` pass. CI build and server smoke test are run by this release.

## [3.23.0] — Jibril: abilities that hurt and 3D models

### NEW
- **Jibril, abilities that should hurt now do** (setting `jibrilUpgrades`, default true; every holy blow goes through the Balance Law and the active-damage cap):
  - **Judgment of Heaven** smites the unholy: the undead, demons and creatures carrying Temporal Debt take half as much again (330 instead of 220 base).
  - **Heavenly Purge** burns the unholy within 14 blocks of you: 120 holy damage to the 12 nearest foes that are undead, demonic or in debt. Peaceful creatures and allies are spared.
  - **Holy Shackles** bite: 40 holy damage plus 25 for every good effect they take from the target (at most 8 count).
  - **Kingdom of God** wears its enemies down: each second every enemy inside (at most 24) loses 1% of its maximum health.
- **Jibril 3D models in the effects** (client setting `visual.jibrilModels`, default true, file `nusmp/nusmp-jibril-client.toml`): hinged golden cuffs and chain links for the Holy Shackles; a Spear of Heaven that falls through the light and stays in the pillar for Judgment of Heaven; an open tome of law for Word of Law; a crown with six crystal spikes for Absolute Command; a halo with three orbiting law plates for the Kingdom of God and the Wings. See `docs/vfx_remake/jibril_models.md`.
- Tests: `JibrilModelsTest`, extended `JudgmentRulesTest` and `JudgmentSourceScanTest`; self-test `jibril.upgrades`.

### REPLACED
- Nothing removed. Only while the models setting is on, the particle detail is not minimal and the effect is near (64 blocks; 42 for the Kingdom and Wings halo, plates and cuffs): the upper and lower flat chain rings of the Shackles, the flat scroll panel and two nested halos of Word of Law, the inner peach halo of Command, and the two flat halos, orbiting feathers and prism bloom of the Kingdom are drawn as models instead. Some petals, motes, sparks and feathers are thinned while a model is drawn, to stay under the caps.

### KEPT
- Everything of 3.22.0: every old texture and draw call (the fallback when `visual.jibrilModels` is off, far away or out of budget), the toggle bits and old saves, the master toggle, the Time Magic VFX (untouched). With `jibrilUpgrades` off the abilities behave as in 3.22.0.

### Cost (CLAUDE.md rule 11)
- Server: no new packets, entity spawns or chunk loads. Judgment's smite is a multiplier on the blow it already makes; the Purge burn is one more 14-block box query per press, at most 12 creatures; the Shackles' bite is one blow on one creature; the Kingdom's wear is one `share` call per enemy it already touches each second (at most 24).
- Client: at most 100 quads / 400 vertices per effect (the engine cap). Measured worst cases with models on: Command 66 quads, Judgment 76, Shackles 79, Word 53, Kingdom 44 of 50, Wings 47 of 50. Judgment beyond 64 blocks draws the old flat effect. Every model asks the budget first and is skipped whole; no allocation per frame.

### Not included
- Not played in a real game, previews are headless only. Known weaknesses: the cuffs read as golden hexagonal bands, not round manacles; the chain links read as flat picture frames (the weakest model); the spear reads well only while falling, then the bright pillar swallows most of it; the law plates are small at range and the tome is blown out in the first ticks of the flash; the models use a fixed sun, not world lighting; the decorative extras are visibly fewer while a model is drawn.

### Checked
- The whole test sweep (every test class that reads the repo's files, the source scans, `ServerSafetyTest`, `ConfigFileNamesTest`, the particle and texture tests): nothing new failed against the baseline (1783 passed; the only differences are the stub-classpath artefacts of `AnimatedIconsTest`); `JibrilModelsTest`, `JudgmentRulesTest` and `JudgmentSourceScanTest` pass. CI build and server smoke test are run by this release.

## [3.22.0] — Israfil: abilities that hurt and 3D models

### NEW
- **Israfil, abilities that should hurt now do** (setting `israfilUpgrades`, default true; every blow goes through the Balance Law and the active-damage cap):
  - **The Grand Trumpet** is now a blast as well as a silence: 150 true damage close in, falling in a straight line to a quarter of that at the rim (100 blocks), on the 48 nearest hostile creatures.
  - **Coordinate Shift** shears the hostile creature it trades places with for 70 true damage as it lands.
  - **Spatial Collapse**: when its Nihility field runs out by itself it implodes once more, 8% of maximum health to everyone still inside, and pulls them in.
- **Israfil 3D models in the effects** (client setting `visual.israfilModels`, default true, file `nusmp/nusmp-israfil-client.toml`): a lathe-turned Grand Trumpet (gold band with gems, coiled tube, glowing mouth) that swings up, blares, cracks and breaks into four flying shards; a weight plate that falls wobbling on chains and slams onto the target for Weight of Sins; maze walls and pillars that slide at each re-shuffle of the Labyrinth; faceted reality shards spiralling into an icosahedron core for Spatial Collapse; and a coordinate gate at each end of a Coordinate Shift. See `docs/vfx_remake/israfil_models.md`.
- Tests: `IsrafilModelsTest`, extended `JudgmentRulesTest` and `JudgmentSourceScanTest`; self-test `israfil.upgrades`.

### REPLACED
- Nothing removed. Only while the models setting is on, the particle detail is at least 0.5 and the effect is near (horn 80, plate 52, maze 60, core 64, shards 44, gates 44 blocks): the flat Trumpet sprite and glow, the flat coordinate plate and its ring, the first 8 pull-in billboard shards and 4 orbit shards of the Collapse and the two void billboards are drawn as models instead; the Shift hoop planes shrink to sit inside the gate; at the Trumpet the billboard shards are cut to a third and the motes dropped while the horn is up.

### KEPT
- Everything of 3.21.0: every old texture and draw call (the fallback when `visual.israfilModels` is off, far away or out of budget), the toggle bits and old saves, the master toggle, the Time Magic VFX (untouched). With `israfilUpgrades` off the abilities behave as in 3.21.0.

### Cost (CLAUDE.md rule 11)
- Server: no new packets, entity spawns or chunk loads. The Trumpet's blast reuses the up to 48 creatures it already touches (one blow each); the shear is one blow on one creature; the last implosion is one box query when a Nihility field ends naturally, at most the field's target cap (24 creatures), no packet beyond the existing effect.
- Client: at most 100 quads / 400 vertices per effect (the engine cap). Measured worst cases with models on: Labyrinth 74 quads, Gravity 60, Collapse 50, Shift 54, Trumpet 98 (the tight one), Rift 27 (unchanged). Every model asks the budget first and is skipped whole; no allocation per frame.

### Not included
- Not played in a real game, previews are headless only. Known weaknesses: the Trumpet's bell goes pale and over-exposed in the burst of light and its tube is slender next to it; the weight plate is dark navy and reads somewhat like a thin tray; the coordinate gates are small and plain; the shard textures are small at range; the Trumpet peaks at 98 of 100 quads (a view that needs more than the reserve falls back to the flat horn).

### Checked
- The whole test sweep (every test class that reads the repo's files, the source scans, `ServerSafetyTest`, `ConfigFileNamesTest`, the particle and texture tests): nothing new failed against the baseline; `IsrafilModelsTest` 10/10, `JudgmentRulesTest` and `JudgmentSourceScanTest` 36/36. CI build and server smoke test are run by this release.

## [3.21.0] — Sandalphon: abilities that hurt and 3D models

### NEW
- **Sandalphon, abilities that should hurt now do** (setting `sandalphonUpgrades`, default true; every blow goes through the Balance Law and the active-damage cap):
  - **Judgment Bullet** adds 12 true damage for every good effect it tears off (at most 3 count).
  - **Edict** (the rule that strips boons) now also deals damage: 60 plus 20 per good effect stripped (at most 4), on enemies, players and mobs that target you.
  - **Guillotine Cleave** grows with the Temporal Debt on the target (up to +30%) and **executes** a sigil-marked target below 35% health.
  - **Verdict field** tolls when it runs out naturally: 6% of maximum health to the creatures inside (bounded to the field's target cap), with a bell.
- **Sandalphon 3D models in the effects** (client setting `visual.judgmentModels`, default true, file `nusmp/nusmp-judgment-client.toml`): an angled guillotine blade with a glowing bevel for the Cleave, scales of judgment (a feather against a burning heart, tilting and settling) for the Field, a law tablet that rises, flashes and shatters into shards for the Edict, a spinning lance head with gold barbs for the Bullet, and a sword of judgment that descends, plunges and stands in the ground for the Cross. See `docs/vfx_remake/judgment_models.md`.
- Tests: `JudgmentModelsTest`, extended `JudgmentRulesTest` and `JudgmentSourceScanTest`; self-test `sandalphon.upgrades`.

### REPLACED
- Nothing removed. Only while the models setting is on, the particle detail is at least 0.5 and the effect is within 64 blocks, the Cleave's old four-stroke blade loop is replaced by the model. The Bullet head flare, the Edict glyph band and motes, and the Field and Cross motes are dimmed or thinned (not removed) beside the new models.

### KEPT
- Everything of 3.20.0: every old texture and draw call (the fallback when `visual.judgmentModels` is off, far away or out of budget), the toggle bits and old saves, the master toggle, the Time Magic VFX (untouched). With `sandalphonUpgrades` off the abilities behave as in 3.20.0.

### Cost (CLAUDE.md rule 11)
- Server: no new packets, entity spawns or chunk loads. The Bullet and Edict reuse the creatures they already touch; the Cleave adds one debt lookup per hit; the toll is one 1-box query when a Verdict field ends naturally, at most the field's target cap. Worst case per press unchanged except one extra blow per creature already queried.
- Client: at most 100 quads / 400 vertices per effect (the engine cap). Measured worst cases with models on: Bullet 49 quads, Cleave 73, Field 90, Edict 71, Cross 76 (Sigil unchanged, 17). Every model asks the budget first and is skipped whole; no allocation per frame; models are drawn only within 64 blocks.

### Not included
- Not played in a real game, previews are headless only. Known weaknesses: the guillotine tang is a bit long and the blade is thin from the side; the lance body vanishes into the bright beam core (its gold barbs carry it); the scales, tablet and sword turn by a fixed yaw and can look like billboards when you walk around them; the rising tablet is not clipped by terrain; the sword looks slim and grey before the boom. The optional sigil model was not built.

## [3.20.0] — Master toggle for the five Ultimates, Hercules 3D models and stronger abilities

### NEW
- **One master toggle for the passives of all five Ultimates** (owner: "the passives should be under the tensura toggle button in the Base Tensura Mod"): Sandalphon, Israfil, Jibril, Solomon and Hercules now use Tensura's own ON/OFF toggle of the skill. ON turns the four passives on together, OFF turns them all off. The four passive entries leave the mode wheel (six modes are left: five actives and the mastery active); their bits stay in the skill and the player mask, so old saves keep working, and a save with any passive on comes up with the toggle ON. Setting `masterToggle` (default true) restores the old ten-mode wheel.
- **Hercules, abilities that should hurt now do** (setting `herculesUpgrades`, default true): Earth-Shattering Tremor ends with an **aftershock** 14 ticks later (half a tremor, 9 blocks, up to 24 creatures, no blocks broken); Titan's Grip **crushes** what it pulls; Battle Roar **thunders** on the nearest sixteen foes within 12 blocks; Invictus gives a **second wind** (10% of maximum health, 20% mastered) when it runs out. All blows go through the Balance Law and the active-damage cap.
- **Hercules 3D models in the effects** (client setting `visual.herculesModels`, default true, file `nusmp/nusmp-hercules-client.toml`): a bronze Titan hand for Titan's Grip, a clenched fist for World-Breaking Strike, a spinning boulder for a hurled chunk of ground (Devastating Throw sends power 2 for a chunk), a laurel crown and ring for Invictus, rock chunks and glowing fissures for the Tremor, a lighter variant for the aftershock. See `docs/vfx_remake/hercules_models.md`.
- Tests: `HerculesModelsTest`, extended `HerculesRulesTest`, `JudgmentRulesTest`, `JudgmentSourceScanTest`, `HerculesShapesTest`; self-test `hercules.master`; the five skills' self-tests read the wheel through the master toggle.

### REPLACED
- Nothing removed. The Hercules passives are no longer separate wheel entries when the master toggle is on (setting `masterToggle` brings them back); the skill descriptions mention the switch.

### KEPT
- Everything of 3.19.0: the 2D sprites of the Hercules effects (used when `visual.herculesModels` is off, far away, at minimum particles or out of budget), the toggle bits and old saves, the Time Magic VFX (untouched).

## [3.19.0] — Hercules, Lord of Martial Prowess (the fifth and last Veldanava Ultimate skill)

### NEW
- **Hercules, Lord of Martial Prowess** (owner: "Solomon and Hercules as actual skills come next ... yes make them"), ten modes from the owner's spec, taken from the Will of the Creator screen (the card is open now) or `/veldanava skill hercules`:
  - **Passives (toggles)**: Adamantine Body (90% less physical, 50% less magic damage; immune to knockback, fire, fall damage and Temporal Stutter), God of Strength (melee x3, x4.5 mastered; blocks up to obsidian break in one hit; a blow's shockwave hurts the enemies around the one struck), Unstoppable Momentum (more than 3 s of movement gives three stages of attack speed, move speed and armour pierce), Colossal Vigor (out-of-combat regeneration, melee blows heal in combat).
  - **Actives**: Earth-Shattering Tremor (leap, and the landing shatters the ground and unbalances enemies within 14 blocks), Invictus (crouch + press; 10 s with a health floor of 1 and melee that grows as health falls), Titan's Grip (pulls the enemy in sight, a flying boss too, into melee range and locks it), Devastating Throw (crouch + press; hurls an enemy or a chunk of ground along your look), Battle Roar (cleanses you, Fear and Temporal Stutter on enemies within 30 blocks).
  - **Mastery**: World-Breaking Strike (15K MP, 180 s): one punch that shatters Michael's Castle Guard, Uriel's prison, a Seraphim's guard, other players' pockets and the enemy's fields, breaks armour (new effect **Shattered Armour**), lays a heavy Temporal Debt and hits up to eight enemies.
  - Costs and cooldowns by mastery like the other four skills (see `docs/veldanava_skills.md`).
- **Hercules VFX** (`HerculesLayer`, ten new shapes, 17 textures): golden fists and laurels, cracking ground, shock rings, chains and plates of adamantine.
- **Three server settings** in `nusmp/nusmp-veldanava-skills-server.toml`, each restoring the plain behaviour: `herculesTerrainDamage` (tremor, throw crater and lifted chunk remove blocks), `herculesBlockBreak` (one-hit mining), `herculesShockwave` (a heavy blow hurts the enemies around).
- **Shattered Armour** effect (`nusmp:armor_break`): armour and toughness fall to nothing.
- Tests: `HerculesRulesTest`, `HerculesShapesTest`, the extended `JudgmentRulesTest` and `JudgmentSourceScanTest`, and the smoke prefix `hercules` (`hercules.rules`, `hercules.skill`, `hercules.conditions`).

### REPLACED
- Nothing. (The Hercules card was sealed; it is open now. The old "Hercules is sealed" test lines were changed to match, as all five cards are open.)

### KEPT
- Everything of 3.18.0 and earlier: the other four skills, their numbers, the animated icons (default ANIMATED), and the Time Magic VFX (untouched).

### Cost (CLAUDE.md rule 11)
- Per press at most one box query (landing, roar, strike, throw's blast) and one effect packet; Throw: one field of at most 9 pulses, at most 8 creatures on the way, 12 in the blast, 60 blocks; Tremor at most 24 creatures and 240 blocks; Strike at most 8 creatures. Per second per owner: two attribute checks and one heal, no box query. Memory: three small UUID maps. No entity spawns, no chunk loads. Full list in `docs/veldanava_skills.md`.

### Touched shared files
- `VeldanavaBoss` gains `shatterSpatial()` (drops the Seraphim guard and ends Uriel's prison); `JudgmentEffects` gains Shattered Armour; `JudgmentConfig` gains three keys; `JudgmentRules` lists Hercules; `VfxShape` is appended to.

### Not included
- Not played in a real game. The client does not predict one-hit mining (the server decides). The leap's tremor fires on a landing that raises a fall event (a landing in water wastes it). The Strike shatters only the barriers this mod defines. See the honest limits in `docs/veldanava_skills.md`.

## [3.18.0] — Solomon, Lord of Sorcery (the fourth Veldanava Ultimate skill)

### NEW
- **Solomon, Lord of Sorcery** (owner: "Solomon and Hercules as actual skills come next ... yes make them"), ten modes from the owner's spec, taken from the Will of the Creator screen (the card is open now) or `/veldanava skill solomon`:
  - **Passives (toggles)**: Infinite Grimoire (+100% maximum Magicule, +200% regeneration, half chant, immune to anti-magic and mana drain; mastered: +150% / +300%, 35% chant, every spell half price), Omnipotent Magic (your magic blows ignore resistances, foresight of enemy magic, presence sense), Mana Skin (a lethal blow is paid in Magicule, 1 HP = 10 MP), Elemental Sovereignty (fire, lava, poison and freezing cannot hurt you, elemental projectiles are absorbed into Magicule).
  - **Actives**: Grand Spell Copy (copy the last grimoire spell cast near you, then cast it once, free), Arcane Convergence (draw in projectiles, clouds and fields within 30 blocks and turn them into Magicule), Realm of Magic (held: allies cast for nothing with a one-tick chant, enemies are silenced and locked), Spell Chain (your last three grimoire spells at once, free), Mana Zone Erasure (delete enemy projectiles, clouds, fields and summons within 40 blocks, the casters stutter).
  - **Mastery**: The 72 Pillars (80K MP, 240 s): 72 pillars of the eight elements fall on up to eight marked enemies, true damage that ignores Castle Guard, and break the ground.
  - Costs and cooldowns by mastery like the other four skills (see `docs/veldanava_skills.md`).
- **Solomon VFX** (`SolomonLayer`, nine new shapes, 17 textures): grimoires with turning pages, hexagrams, nested magic circles, linked chains and elemental pillars in violet, gold and emerald.
- **Three server settings** in `nusmp/nusmp-veldanava-skills-server.toml`, each restoring the plain behaviour: `solomonTerrainDamage` (pillars dig craters), `solomonSpellReplay` (copy and chain), `solomonMagicBypass` (Omnipotent Magic ignores resistances).
- Tests: `SolomonRulesTest`, `SolomonShapesTest`, the extended `JudgmentRulesTest` and `JudgmentSourceScanTest`, and the smoke prefix `solomon` (`solomon.rules`, `solomon.skill`, `solomon.conditions`).

### REPLACED
- Nothing. (The Solomon card was sealed; it is open now.)

### KEPT
- Everything of 3.17.0 and earlier: the other four skills, their numbers, the animated icons (default ANIMATED), and the Time Magic VFX (untouched). Hercules stays sealed until 3.19.0.

### Cost (CLAUDE.md rule 11)
- Per press one or two box queries (at most 96 things touched) and one effect packet; the 72 Pillars: one field, 72 impacts over about 6 seconds, at most 12 creatures and 10 blocks per impact and 600 blocks per cast, loaded chunks only, no entity spawns. Per second per owner: one 24-block box query (8 marked); the Realm one 40-block box query (24 touched). Memory: a 64-line cast log. Full list in `docs/veldanava_skills.md`.

### Touched shared files
- The grimoire's chant and price pass through `SolomonHooks` (a first-line return for everyone else), the grimoire cast logs one line, and seven drain points skip a wearer of Infinite Grimoire.

### Not included
- Not played in a real game. Only grimoire pages are copied or chained. See the honest limits in `docs/veldanava_skills.md`.

## [3.17.0] — The five Ultimate skill icons, remade and animated

### NEW
- **Animated, painted icons for all five Ultimate skills** (owner request: "Remake all the Ultimate skills icons to be animated and look 10x better"). Each is a round medallion drawn from scratch in code (`tools/gen_<id>_icon_anim.py`, shared helper `tools/icon_anim_lib.py`): 32 frames, a 3.2 second seamless loop, five to seven layers moving at different speeds, bevelled gold or bronze rims, bloom and light sweeps.
  - **Sandalphon**: midnight navy and white-gold; a blade of light lowers into a balance with shock rings, black cracks open and heal, four clock rings turn the other way round each other.
  - **Israfil**: indigo and cyan; a lit brass trumpet over five broken maze rings that turn at different speeds so the gaps line up and part, sound-wave arcs pulse outward.
  - **Jibril**: the dawn palette of the 3.16.0 VFX; layered wings, a counter-rotating double halo with tiny orbiting feathers, golden scales that tilt and settle, falling petals, an iridescent rim (pink, gold, aqua, violet).
  - **Solomon** (new art, there was no icon and no spec): violet medallion, turning rune ring, an interlaced gold and emerald hexagram, an open grimoire under a glowing orb, seven orbiting spell lights.
  - **Hercules** (new art, same): a bronze and gold fist in a laurel wreath between two pillars, a power pulse with shock rings, rising embers, heat shimmer, twelve rim studs that light in order.
- **Where they animate**: in every ManasCore skill list (the animation is registered at the skill's own icon path, so the skills and ManasCore are untouched) and in the five cards of the Will of the Creator screen, which now show the icon at 48 px (128 px source, smooth) inside the old ring; sealed cards show it dimmed.
- **New client setting** `icons.ultimateStyle` in `nusmp/nusmp-icons-client.toml`: `ANIMATED` (default), `STILL` (the new art as one frame, nothing ticks) or `CLASSIC` (the old 32 px sprites; Solomon and Hercules never had one, so they show the still). It only changes looks, so it is a CLIENT config; the server never reads it.
- New files per icon under `textures/skill/veldanava/`: `<id>_anim.png` (32 x 1024 strip), `<id>_anim_hd.png` (128 x 4096), two `.mcmeta` (frametime 2), and `<id>.png` is now the still hero frame.
- Code (client only): `IconStrip` (pure arithmetic), `AnimatedIconTexture` (a dynamic texture that swaps a frame as the game ticks), `AnimatedIcons` (registration, once-a-second check, card screen), `AnimatedIconOptions`. Test `AnimatedIconsTest` (10 checks: strip geometry, frame loop, mcmeta, five icons with matching frame counts, the still is a frame of the strip, no colour under transparent pixels, clean corners, seamless loop, client-only and allocation-free tick); `PerfSourceScanTest` lists the two classes.

### REPLACED
- The art of `sandalphon.png`, `israfil.png` and `jibril.png` (owner request). The old sprites are kept as `<id>_classic.png` and are what `CLASSIC` shows.
- The small plain ring behind each card of the Will of the Creator screen is now a larger ring around the icon.

### KEPT
- Everything else: all skills, modes, numbers, settings, the Jibril 3.16.0 VFX, and the Time Magic VFX (untouched). The generator scripts of the old icons (`gen_sandalphon_icon.py`, `gen_israfil_icon.py`, `gen_jibril_icon.py`) stay.

### Cost (CLAUDE.md rule 11)
- Server: none, no packet, nothing read by the server.
- Client per tick: five integer divisions; every second tick a 32 x 32 copy and upload per icon (4 KB each, 10 uploads a second at most). Nothing is allocated per tick; locations are built once. While the card screen is open five more 128 x 128 uploads (64 KB) every second tick; those textures are released when it closes. A once-a-second check (five map lookups) puts the animation back after a resource reload.
- Memory: about 5 x (4 KB strip x 32) for the small strips and 10 MB of decoded strips while the card screen is open.

### Checked
- `AnimatedIconsTest`, `PerfSourceScanTest`, typecheck of the new client files, the whole sweep, CI build and server smoke test (nothing here is on the server; the server boots the same).

### Not included
- Nothing was seen in a real game: how the animated texture behaves under ManasCore's own blit, and whether a resource reload leaves the animation in place, are checked by reading the stubs only. The 32 px versions lose fine detail (Israfil's maze turns to blue noise; the Jibril wings read as one soft mass); Solomon's and Hercules' designs are my own, with no wiki spec. Hercules' laurel is olive-bronze.
- Solomon and Hercules the skills (3.18.0, 3.19.0).

### Decisions for the owner
- Keep the animation default on (`ANIMATED`)?
- Solomon and Hercules icons: happy with the designs (hexagram and grimoire; fist and laurel), or something else?

## [3.16.0] — Jibril's new look: the "dawn" VFX, about five times richer

### NEW
- **A new look for all eight Jibril effects** (owner request: "make Jibril VFX look slightly different than Sandalphon VFX, also upgrade the VFX by 5x"). Sandalphon is cold white-gold with black cracks, clock rings, a hexagram and a cross; Jibril is now **dawn**: a pearl-white core, rose-gold and amber warmth, azure-to-lavender shadow and an iridescent rim that cycles pink, gold, aqua and violet. Motifs: layered feather wings, nested halos with orbiting feathers, law banners, ribbons and unrolling scrolls of script, an open book under a crown of rays, a braided pillar with falling petals. Nothing of Sandalphon's cracks, clocks, hexagram, steel grey or cross, no scales-and-sword emblem, and none of Israfil's cyan maze.
- **"5x" is meant as richness, not quads** (the engine's cap of 100 quads per effect is the shared performance budget, rule 11): every effect now plays at least five staged layers (anticipation, strike or lock, resolve, afterglow), the big textures (glyph, seal, wing) are 1024 px and the rest 2-4x larger, and the motion is richer (scrolling shimmer, staggered feather and petal fall, easing, flat and camera-facing layers mixed). Quads about doubled: worst frame Command 73, Judgment 69, Purge 60, Shackles 70, Word 59, Reflect 58, Kingdom 41 and Wings 45 (82 and 90 for the 20 ticks a re-send overlaps), all under the cap of 100.
- Six new textures (`jibril_scroll`, `_emblem`, `_petal`, `_ribbon`, `_spiral`, `_prism`; 22 in all) and three new preview scenes (`jibril_command_close`, `_word_close`, `_reflect_close`).

### REPLACED
- The 3.15.0 white-gold look of the eight Jibril effects: the layer code `JibrilLayer` is rewritten and the 16 `jibril_*.png` textures are redrawn under the same names (owner request). Nothing else changes: the eight `JIBRIL_*` shapes, their packets and every number of the skill are the same, so the server and the network are untouched.

### KEPT
- Everything of 3.15.0 (all ten modes, the numbers, the settings, the icon), Sandalphon's and Israfil's effects, and the Time Magic VFX (untouched).

### Cost
- Client only. No new packet, no server work, nothing kept between frames, no per-frame collection allocation; repeated elements thin through `ctx.seg` and decorative extras are distance-culled. The Kingdom and the wings ask for a vertex budget of 200 (50 quads each) so two overlapping re-sends stay at 100. The texture set is about 20 MB of video memory.

### Checked
- `JibrilShapesTest` (updated to the new budgets, six new textures used, nothing borrowed from Sandalphon or the Trial layer), `TrialShapesTest`, `PerfSourceScanTest` and the particle / texture tests; the full sweep against the clean 3.15.0 tree (see the report). Previews, including a Jibril-next-to-Sandalphon sheet, were sent to the owner.

### Not included
- The skill icon (`jibril.png`) still shows scales of law; redraw it in the dawn palette? Nothing was seen in a real game: the preview has no depth against blocks, no lighting and no post-processing, and it cannot show how the wings sit behind a real player or which way the Word of Law glyph faces. Word's middle frames are the brightest moment, the Kingdom curtains read a little faint, and the Command lock flash saturates for about one tick.
- Solomon and Hercules (3.17.0, 3.18.0).

### Decisions for the owner
- Redraw the skill icon in the dawn palette?
- Purge, Word and Reflect use 58-60 quads of the 100 available; push them closer to 90?

## [3.15.0] — Jibril, Lord of Rigor

### NEW
- **Jibril, Lord of Rigor** (ultimate skill, 10 modes). The card on the Will of the Creator screen is now open (Solomon and Hercules stay sealed). Four toggle passives, five actives and one mastery-only held active; the cooldowns fall with mastery like every Veldanava skill (`cooldownScale` scales them).
  - **Divine Rigor** (toggle): no harmful status effect lands on you and the ones you carry are lifted (8 a second). Mastered: allies within 16 blocks get half of it, so debuffs that land on them last half as long.
  - **Heavenly Presence** (toggle): once a second up to 12 demons, undead and creatures carrying Temporal Debt within 16 blocks take holy damage (14 + 0.5 per stack of debt, debt part capped at 20).
  - **Strict Governance** (toggle): the skill and spell cooldowns of enemy players within 30 blocks (the 16 nearest) run at half speed. New server setting `strictGovernance`.
  - **Wings of Revelation** (toggle): creative-style flight at a faster speed, and a 70% chance (85% mastered) to dodge a blow taken in the air. New server setting `wingsFlight`.
  - **Absolute Command** (5.0K / 3.5K MP, 25 / 15 s): the creature in sight (40 blocks) is halted (Action Lock, Event Silence, and for a player the hotbar is held on its slot), for the time the Balance Law allows.
  - **Judgment of Heaven** (crouch + press, 8.5K / 6.0K MP, 30 / 20 s): a pillar of light on the creature in sight (64 blocks): 220 holy damage, its good effects stripped, half the damage to up to 6 creatures within 3 blocks.
  - **Heavenly Purge** (7.0K / 5.0K MP, 40 / 25 s): within 50 blocks lingering clouds (at most 64), other casters' Veldanava fields and pocket mazes are cleared; you and up to 24 allied players are cleansed of harmful effects. It never touches a block.
  - **Holy Shackles** (crouch + press, 4.5K / 3.0K MP, 20 / 12 s): the creature in sight (40 blocks) is bound (Movement Interference) and up to 8 of its good effects are taken from it and given to you (at most 5 minutes each).
  - **Word of Law** (6.0K / 4.0K MP, 18 / 10 s): a parry window of 0.6 s (1 s mastered): the first blow from a living attacker is negated and comes back at 300%.
  - **Kingdom of God** (mastery only, held, 4.0K / 2.5K MP per second, 90 / 60 s): a sanctuary of 50 blocks round you for up to one minute: you and your allies cannot be reduced below 1 HP, and once a second up to 24 enemies lose 4 good effects and are crushed (Gravity Crush, 1.5 s).
- **Jibril VFX** (our own, drawn from scratch: white and warm gold, pale sky-blue shadow; halos, law glyphs, chains of light, feathers, wings, a pillar from the sky): eight new shapes `JIBRIL_*` appended at the end of `VfxShape`, one new layer `JibrilLayer`, 16 textures made by `tools/gen_jibril_vfx_textures.py`. Previews were sent to the owner. The Time Magic VFX is untouched.
- Tests: new `JibrilRulesTest`; `JudgmentSourceScanTest` extended (Jibril's caps, one tick hook, clean-up on death / logout / login / stop, settings, assets, lang, smoke prefix); `JibrilShapesTest`; smoke prefix `jibril` (`jibril.rules`, `jibril.skill`, `jibril.conditions`).

### REPLACED
- Nothing. The Jibril card was sealed in 3.14.0; it is open now. The tests that used Jibril as the example of a sealed card now use Solomon.

### KEPT
- Sandalphon and Israfil, the pocket labyrinth, the card screen, the boons, the loot, the orb, every setting (the file only gains `strictGovernance` and `wingsFlight`). The Time Magic VFX is untouched.

### Cost
- Per press: Absolute Command 1 line query; Judgment of Heaven 1 line query + 1 box query, 7 hits; Heavenly Purge 2 box queries (at most 64 clouds removed, 24 players cleansed) and a field sweep; Holy Shackles 1 line query, 8 effects moved; Word of Law no query. Every active is on a cooldown of 10 s or more.
- Per second per owner: one 30-block box query for Presence and Governance together (12 creatures burned, 16 players' cooldowns walked: 24 skills x 16 modes at most), 8 effects cleansed at most, one ability refresh for the wings. The Kingdom: one field, one box query a second, 24 enemies touched at most.
- Per tick: the existing field manager and one hotbar hold that returns on its first line when nobody is commanded (64 players at most, one small packet to that player only, and only when they moved the slot).
- Network: one effect packet per press; Kingdom and wings one every 80 ticks (nearby players only, through the effect budget).
- Client draw: at most 44 quads per effect (Command 35, Judgment 44, Purge 29, Shackles 35, Word 17, Reflect 23, Kingdom 24, Wings 19; engine cap 100), through the existing distance cull and LOD.

### Checked
- Full sweep of every test class that reads the repo's files against the clean 3.14.0 tree, and typecheck of the new and edited files against the game stubs (see the report). The sweep ran against type stubs, not the real game classes, so the real run is the CI build and the `jibril` smoke test.

### Not included
- Solomon and Hercules (3.16.0, 3.17.0). Nothing was played in a real game: the flight, the dodge chance, the hotbar hold, the parry window, the sanctuary floor and every visual are checked only by tests and the preview harness. ManasCore's cooldown units are assumed to be seconds counted down once a second (taken from the Israfil code); if a game shows otherwise, Strict Governance stretches the wrong amount.

### Decisions for the owner
- Divine Rigor blocks **every** harmful effect, including the Veldanava ones (Temporal Debt and the Judgment effects too). Too strong against another Veldanava holder?
- The ally share of a mastered Divine Rigor is half-length debuffs, not a chance. Fine?
- Strict Governance only slows **players** (not mobs), and +1 s every other second. Wings dodge only direct, explosion and projectile hits, never true damage.
- The Kingdom's 1 HP floor does not stop `/kill` or the void.

## [3.14.0] — Israfil, Lord of Trials; cooldowns by mastery; the shared skill base

### NEW
- **Israfil, Lord of Trials** (ultimate skill, 10 modes): four toggle passives (Spatial Domination, Trial of Endurance, Labyrinthian Mind, Weight of Consequence), five actives (Dimensional Labyrinth 6.5K/4.8K MP, Weight of Sins 4.0K/2.9K, Spatial Collapse 9.5K/7.2K, Coordinate Shift 3.0K/1.5K, Rift Walk 1.2K/0.8K per second held) and the mastery-only **The Grand Trumpet** (60K MP, 180 s). The card is now open on the Will of the Creator screen. Full numbers in `docs/veldanava_skills.md`.
- **Dimensional Labyrinth is a pocket dimension** (owner request: "make it into an ever-shifting pocket dimension"). The creature in your sight (a boss excepted) is pulled out of the world into the new dimension `nusmp:trial`: a sealed maze of black stone, 9 x 9 cells (11 x 11 mastered), dimly lit from the floor. **The walls never stand still**: every 3 s (1.8 s mastered) one closed wall opens and one wall on the new loop shuts, after a 0.8 s flash between the two, and the maze always stays one connected maze with a single way between two places, so nobody is ever sealed in. A crying-obsidian exit waits in it and moves every third shift; reaching it lets the creature out at once. A player stays 20 s (30 s mastered), a mob 30 s (45 s), takes 1% of its maximum health a second and +5 Temporal Debt; mastered, up to two creatures next to the target are pulled in too. Everyone is put back exactly where they stood when it ends or when the caster dies or leaves; the Grand Trumpet breaks the labyrinth of other casters. New server setting `pocketDimension` (default on).
- **Two conditions** shown as potion icons: **Gravity Crush** (falls fast, cannot fly) and **Nihility Collapse** (slower, no healing). *The "Nihility Collapse item" is built as the damage field and condition of Spatial Collapse; the owner's file names no separate item.*
- **Trial VFX** (our own, drawn from scratch; six new shapes `TRIAL_*` appended at the end of `VfxShape`, one new layer, 18 textures): labyrinth, gravity plate, collapse, coordinate shift, trumpet and rift. Previews were sent to the owner.
- **Cooldowns for every active, falling with mastery** (owner request). Sandalphon (normal / mastered): Bullet 6/3 s, Condemnation 20/12, Edict 30/20, Cleave 8/4, Verdict 40/25; Final Judgment stays 120 s. New server setting `cooldownScale` (default 1.0, 0 = none) scales every Veldanava cooldown.
- **`VeldanavaSkillBase`**: the shared shape of all five skills (mode table, toggles, crouch rule, cost and refund, cooldown, mastery gate). The player mask now carries the skill's code, so one skill's toggles never switch another skill's passives on. `JudgmentFields` takes a pluggable behaviour per field.
- Tests: `JudgmentRulesTest` and `JudgmentSourceScanTest` extended, new `PocketMazeTest` (a maze stays perfect through 2,000 shifts, walls that may not close never close, the blocks match the walls) and `PocketSourceScanTest`, smoke prefix `israfil` (`israfil.rules`, `.skill`, `.conditions`, `.pocket`: a mastered maze is painted in the real dimension, shifted 30 times block by block and taken down).

### REPLACED
- **Dimensional Labyrinth** (first design in this release: a virtual cage of radius 4.5 round the target, nothing built) is replaced by the ever-shifting pocket dimension. The cage was only ever in the unreleased builds of 3.14.0.
- Sandalphon's five actives had no cooldown; they now have one that falls with mastery (owner request).
- `executePlayers` now defaults to **true** (Final Judgment may execute players; `executeBosses` stays false). Only fresh `nusmp/nusmp-veldanava-skills-server.toml` files get the new default; an existing file keeps its value.

### KEPT
- The old cage (`IsrafilSkill.Cage`): it still cages a boss (a boss is never pulled into the pocket), and it is what the skill does with `pocketDimension = false` or when a data pack removes the `nusmp:trial` dimension.
- Everything else of 3.13.0: Sandalphon's numbers, conditions and VFX, the card screen, the boons, the loot, the orb. The Time Magic VFX is untouched.

### Cost
- Per press: at most one box query and 16-48 creatures (collapse 16, trumpet 48), every active on a cooldown of 5 s or more; Rift Walk one session per walker (4 s, 8 s mastered), a Magicule charge per walker per second.
- Pocket maze: at most 8 mazes on a server, one per caster, 3 creatures each. Opening paints at most 45 x 45 x 6 blocks once (about 12,000 block reads, 6,500 writes without neighbour updates) and forces at most 9 chunks; closing does the reverse and unforces them. While it stands: one wall moves every 1.8-3 s (24 block writes, 2 effect packets), members are looked at 5 times a second, hurt once a second, and the caster gets one action-bar line a second. No pocket open = one empty-map check per tick.
- Per tick: the field manager (24 fields at most, now with Israfil's cage and Nihility field) and the Rift Walk manager, both returning on their first line when idle.
- Network: one effect packet per press (nearby players only, through the effect budget); Rift Walk one small packet a second per walker.
- Client draw: at most 62 quads per effect (labyrinth 43, gravity 31, collapse 35, shift 35, trumpet 62, rift 27; engine cap 100), through the existing distance cull and LOD.

### Checked
- Full sweep of every test class that reads the repo's files, against the clean 3.13.0 tree: the same stub-only failures on both sides and nothing new (one extra, `MechanicsDataTest`, is a class-loading artefact of the sweep and passes alone). New and extended: `PocketMazeTest`, `PocketSourceScanTest`, `JudgmentRulesTest`, `JudgmentSourceScanTest`, `TrialShapesTest` (Veldanava + pocket: 44 pass). Typecheck of the skills package against the game stubs. The sweep ran against type stubs, not the real game classes, so the real run is the CI build and the `israfil` smoke test.

### Not included
- Jibril, Solomon, Hercules (3.15.0, 3.16.0, 3.17.0). A separate Nihility Collapse item (none in the owner's file). Breaking real barrier blocks with the Trumpet (it ends other Veldanava fields and other casters' labyrinths). A hard lock on the pocket: a trapped creature with a teleport skill that does not go through the game's teleport event can still leave it by its own means. A real-game walk through the maze, the visuals and Rift Walk with two clients (previews and the CI server test only).

### Decisions for the owner
- The pocket's numbers: a player is held 20 s (30 s mastered), a wall moves every 3 s (1.8 s), the maze is 9 x 9 (11 x 11). Longer, shorter, faster?
- Is the Nihility Collapse "item" the field and condition built here, or did you mean an item you can hold?
- The Grand Trumpet's "reset enemy cooldowns to maximum" is capped at 60 s so nobody is locked for long. Raise or lower?

## [3.13.0] — Sandalphon, Lord of Judgment: the first Veldanava ultimate skill

### NEW
- **Sandalphon, Lord of Judgment** (ultimate skill, 10 modes): four toggle passives (Executioner's Authority, Absolute Severance, Inevitable Demise, Judgment Gaze), five actives (Judgment Bullet, Condemnation, Supreme Edict, Guillotine Cleave, Verdict of Ruin) and the mastery-only held active **Final Judgment** (45K MP, 120 s cooldown, detonates the Temporal Debt x5). Costs are 2.5K/1.8K, 4.2K/3.1K, 5.5K/4.0K, 3.8K/2.5K and 8.0K/5.5K MP (normal/mastered). Full numbers in `docs/veldanava_skills.md`.
- **Six conditions** shown as potion icons: Temporal Stutter, Temporal Debt (stacks, +1% magic damage taken per stack up to +50%), Event Silence, Future Rejection, Movement Interference, Action Lock.
- **The reward card screen:** the Will of the Creator now offers five ultimate skills on a card screen (pick one, once in a player's life, validated on the server). Sandalphon is open; Israfil, Jibril, Solomon and Hercules are shown sealed and open one per release. Chat/command fallback: `/veldanava skill <id>`.
- **Judgment VFX** (our own, drawn from scratch; six new shapes `JUDGMENT_*` appended at the end of `VfxShape`, one new layer, 14 textures): bullet, sigil, edict, cleave, field and the Final Judgment cross. Worst case 17-78 quads per effect (engine cap 100). Previews were sent to the owner.
- **Server settings** in `nusmp/nusmp-veldanava-skills-server.toml`: `enabled`, `rewardScreen`, `costScale`, `debtDamage`, `finalJudgmentCap`, `activeDamageCap`, `executePlayers` (off), `executeBosses` (off), `debtMax`, `fieldsPerPlayer`, `fieldsTotal`.
- Tests: `JudgmentRulesTest`, `JudgmentSourceScanTest`, smoke prefix `sandalphon` (`sandalphon.rules`, `.skill`, `.conditions`), and the `veldanava.orb` test rewritten for skills.

### REPLACED
- What the Will of the Creator offers: the three attribute boons in chat become the five-card skill screen (behind `rewardScreen`; set it to `false` for the 3.11 offer).

### KEPT
- The three attribute boons (code, tags, command, tests) - no longer offered by default, still working. The loot, the orb, the boss. The Time Magic VFX is untouched.

### Cost
- Per press: one box query, at most 8 / 32 / 12 creatures (bullet / edict / cleave), at most 2.5 presses a second per player, one effect packet each (nearby players only, through the effect budget).
- Client draw: at most 78 quads (73 edict, 55 cross, 40 field, 27 bullet, 17 sigil) per effect, through the existing distance cull and LOD.
- Per tick: the field manager only, which does nothing when no field exists; at most 24 fields on a server, 12 box queries and 288 hits a second worst case. Two passive scans per player per second (12 and 16 targets).

### Checked
- Unit and source-scan tests (new: 25; Veldanava: 28; sweep of 137 repo-reading test classes against a clean HEAD: no new failure). The sweep ran against type stubs, not the real game classes, so the real run is the CI build and the `sandalphon` smoke test.

### Also fixed (found by CI)
- `GeoAssetsTest` failed on the unwired Phase E preview assets of 3.12.x work: the Hell Hound's `lod1`, `lod2` and `fx` models had no texture of their own (copies of `anime_hound.png` and its glow were added) and the Goliath glow map was half the size of its texture (scaled up 2x, nearest). Nothing is wired to them yet; the mob remake is still waiting for the owner's style notes.

### Not included
- The other four skills (one per release), the Nihility Collapse item (with Israfil), aim assist for the bullet, Mana Zone cancelling by the Edict, a lock on hotbar swapping, a real-game check of the visuals (previews only).

### Decisions for the owner
- `executePlayers` and `executeBosses` default to off (a player or a boss takes a limited hit instead of dying outright). Say if Condemnation should kill them.
- Players who already took a 3.11 boon can still pick one skill.
- Only Final Judgment has a cooldown; the other actives have an 8-tick gap and cost Magicules.

## [3.12.1] — The head/feet self-test is counted by the CI smoke check

### FIXED
- The smoke self-test of 3.12.0 was registered as the bare prefix `relic.headfeet`; the CI check counts keys that start with `relic.headfeet.`, so it reported "registry is not wired" for it (the test itself ran and passed its data check). It is now `relic.headfeet.slots`. The same pin is in `HeadFeetWiringTest` (the key must have a part after the prefix and the prefix must be in the smoke list).
- Nothing else changes: no gameplay, no setting, no asset.

### KEPT
- Everything in 3.12.0, unchanged.

### Cost
- None.

### Not included
- The other 118 entries of the smoke list with a bare name still report the same wiring FAIL (they were not renamed; this release only touches the head/feet test). The smoke step also pipes through `tee` without `pipefail`, so a FAIL row does not turn the job red; that is left as it is until the owner decides.
- This commit also asks for the CI client run (`[clientshot]`), which casts the five numbered undead on the fixed code of 3.10.2 and logs what the real client sees.

## [3.12.0] — Head and feet relics move to the Curios slots

### NEW
- **Head and feet relics are worn in the Curios slots** (owner request: "move them", because the armour-slot ones never showed on the body). All 115 head and 49 feet relics (the Mask of Mind Melting, the Ruby Boots of Planestriding, ...) now go to **Head Relic** (`relic_head`) and **Feet Relic** (`relic_feet`), which 3.10.0 added, and are drawn by the same worn layer as neck and back relics (Curios eye icon: off = not drawn).
  - **Right-click** puts the relic in the free Curios place (sound and an action-bar line). Sneak + right-click is still the attunement ritual. If the place is taken, nothing is put on (the action bar says so; it is not worn as armour behind your back). Without Curios the old behaviour runs.
  - **A relic found in the HEAD / FEET armour slot** (a click, a shift-click, a dispenser, an old save) is moved to the free Curios place within a second. If the place is taken or Curios is missing it stays and keeps working; the try is repeated every 10 seconds.
  - **Nothing is lost by moving:** a Curios-worn head or feet relic adds the armour points and toughness its armour form had, as ordinary attribute modifiers.
  - The client no longer predicts the vanilla armour swap for these relics (the server decides: Curios slot, or armour as the fallback), so its armour slot cannot show a piece the server never gave.
  - The tooltip's slot line now says "Slot: Head (Curios: Head Relic slot)".
- **Server setting** `relics.headFeetInCurios` in `nusmp/nusmp-relicpower-server.toml` (on by default). Off restores the 3.11 behaviour exactly.
- Tests: `HeadFeetMoveRulesTest`, `HeadFeetWiringTest`, and the smoke self-test `relic.headfeet` (right-click equip, the move out of the armour slot, a taken place, the kept armour points, for a real head relic and a real feet relic; the smoke list now expects the prefix). Doc: `docs/relic_head_feet_slots.md`.

### REPLACED
- The right-click of a head or feet relic: it used to put the relic on as armour; with the setting on it goes to the Curios slot instead (the armour path stays as the fallback and as the setting-off behaviour).

### KEPT
- Every relic item, armour material, painted layer, model and texture; the Curios slots, tags and the worn layer of 3.10.0; chest relics as armour; named mobs wearing relics in their armour slots; the Time Magic VFX; every other item, model, page and setting.

### Cost
- Once a second per player, inside the relic pass that already runs: two armour-slot reads and an instance check; the Curios inventory is read only when a head / feet relic is actually in an armour slot, and a try that found no place backs off for 200 ticks. At most 4 attribute modifiers per player (cap 8). No scan of entities, chunks or blocks, no packet of its own. Full table in `docs/relic_head_feet_slots.md`.

### Not included
- Not seen in a running game. The draw of a Curios-worn head or feet relic is the 3.10.0 worn-layer path; it is covered by tests and the CI server smoke test, not by eye.
- The armour-slot display bug itself (the CI client run found the slot empty on the client a few seconds after the server set it) was not diagnosed; this release moves the relics out of that slot instead.
- Named mobs still wear relics in their armour slots (they have no Curios inventory). Chest relics stay armour.

## [3.11.0] — Veldanava, the Creator God

### NEW
- **Veldanava, the Creator God** (boss, one entity with three bodies; owner request from the three reference images and the loot guide). Spawn with `/multiverse boss veldanava` (operators) or the **Veldanava Spawn Egg**; one per world.
  - **Star King Dragon** (7.5 x 9 hitbox, drawn big): Stardust Sweep (a beam that turns one full circle), Gravity Pull + crush, Starfall (stars on every player), Dragon Roar, Bite. It cannot be killed: a lethal blow starts an 80-tick transformation into the Creator God with a second full health bar.
  - **Creator God** (slim swordsman): God Speed, Genesis Slash, Justice King Michael (guard, projectiles sent back), Covenant King Uriel (prison), Law Manipulation (Weight / Fragility / Decay). At 10% health the Limiter is released.
  - **Dark Avatar of God**: the same five moves, faster and harder, plus **Genesis: Creation of the World** (100-tick charge, one huge wave, leaves him exposed).
  - **Soul Seizing** (server config, on by default): in the two human bodies a blow that would kill a player puts them in spectator mode until the fight ends instead; restored on boss death, removal, reset or login.
  - Three GeoLite models with idle / walk / run / attack / cast / cast_big / hurt / transform / death clips and glow layers (`tools/gen_veldanava.py`).
- **Will of the Creator**: an orb appears when he falls and gives every fighter (up to 8) three clickable boon lines: Magic King Solomon (+24 max health, +3 toughness), Martial King Hercules (+8 attack, +10% speed) or Wisdom King Raphael (+6 armor, +0.5 attack speed, +2 luck). One boon per player ever (`hasReceivedVeldanavaBoon`); `/multiverse veldanava boon <0..3>` is what the lines run (`0` = loot only).
- **Seven drops** with icons and card text: Star King Dragon Core, Genesis Fragment (x3), Creator's Essence (full heal / clear / regeneration), Justice King Michael Fragment, Covenant King Uriel Fragment, Nihility Fragment (15% one of the three), Veldanava's Divine Core (1%).
- Server config `nusmp/nusmp-veldanava-server.toml`: `enabled`, `bossHealth`, `damageScale`, `soulSeizing`, `willOfTheCreatorSeconds`.
- Tests: `VeldanavaRulesTest`, `VeldanavaBoonsTest`, `VeldanavaSourceScanTest`, and the smoke self-tests `veldanava.rules`, `veldanava.assets`, `veldanava.boss`, `veldanava.orb` (the smoke list now expects the `veldanava` prefix).

### REPLACED
- Nothing that was released. (The True Dragon model went through two drafts while building; only the second is in the jar.)

### KEPT
- Everything else is untouched: the Zogratis bosses, the dungeon, the relics, the Time Magic VFX, and every existing item, model, page and setting.

### Cost
- One boss per world, one orb afterwards. Per tick at most 24 targets hurt (the player list only, no entity or chunk scan), 12 effect packets (also under the global effect-packet budget, nearby players only), 24 blocks changed (only with `griefBlocks`, all put back), 12 falling stars per cast. Client: one pass plus a glow pass, culled beyond 220 blocks, nothing allocated per frame. Full table in `docs/veldanava.md`.

### Not included
- Not seen in a running game: the fight's feel, the renderer, Soul Seizing and the orb are covered by tests and the CI server smoke test only.
- The guide's **Aura of the Creator** and **Nodens' sword**, the Dragon Core socketing, the Genesis anvil upgrade and the Divine Core's off-hand negation are not built (their materials drop and their cards describe them). The boon choice is chat lines, not a screen.
- The head / feet armour relics (Mask of Mind Melting, Ruby Boots of Planestriding) are still open (see 3.10.2); the numbered undead fix of 3.10.2 has not been seen in a game either.

## [3.10.2] — The numbered undead can be created again

### FIXED
- **The numbered undead (Jimmy, David, Alfredo, Carl, Michael Caesal) never appeared when their spells were cast.** Found by the CI client run: creating one threw `NullPointerException: Cannot invoke NamedCorpses.ranged() because this.kind is null`. The Mob constructor calls `registerGoals()` before the entity's own `kind` field is set, so the entity could not be built and nothing was spawned. The goals are now added after `kind` is set (`NamedCorpseEntity.addGoals`). Behaviour, stats and goals are unchanged.
- The `/multiverse` worn-relic debug report no longer fails on its "layer reached" line (an enum was passed as a translatable argument).
- Dev: the CI client screenshot step no longer crashes on its crop box.

### Cost
- None: the same goals, added once per entity at construction.

### Not included
- Not seen in a game. The CI client run showed the player's head and feet armour relics arriving on the server but empty on the client a few seconds later; that cause is still open, so the armour relics are not fixed by this release.

## [3.10.1] — Grimoire Tower and Library Ruins no longer generate

### REMOVED (owner request)
- **The Grimoire Tower and the Library Ruins** no longer generate in the overworld: their two biome modifiers (`neoforge/biome_modifier/grimoire_tower.json`, `library_ruins.json`) are deleted. Nothing else is touched: the feature code, the configured/placed features, their loot tables, the tower wizard and every grimoire path stay registered, so old worlds load; only new chunks stop getting these structures. Structures already built in an existing world stay where they are (a world needs a fresh area, or the blocks removed by hand). To get them back, restore the two modifier files.

### Cost
- Less worldgen work per new chunk; nothing added.

### Not included
- Not seen in a game by the build. The Mega-Dungeon gateway and the sanctuary are different structures and are unchanged.

## [3.10.0] — Head and feet relic slots

### NEW
- **Two Curios slots for head and feet relics** (owner request: the armour-slot head and feet relics were not drawn on the body): `relic_head` ("Head Relic") and `relic_feet` ("Feet Relic"), one place each, given to the player. Every HEAD relic (115) and FEET relic (49) is in the item tag of its slot, so it can be put on in the Curios screen. A relic worn there is found by the relic scan like a neck or back relic and drawn by the same worn layer, with its Curios eye icon (off = not drawn). The armour slots work as before (nothing removed); a relic worn in both counts once. The Mask of Mind Melting and the Ruby Boots of Planestriding are among them.
- Dev: `tools/relics/gen_curios_tags.py` writes the two new tags; `-Pclientshot` / `.github/workflows/clientshot.yml` is a CI-only client run that takes screenshots of worn armour relics (inert without the property).

### Cost
- No new per-tick work: the Curios read is the one that already existed; at most one extra stack per slot; no new packets (WornSync already sends the Curios list).

### Not included
- Not seen in a game by the build; the chest relics have no slot of their own; right-click equip still puts head/feet relics on as armour.

## [3.9.1] — Wings on feet relics stay as they were

### FIXED
- **Winged feet relics** (owner request): the wings of the winged sandals (`sandals_winged`) and the Wind Walker greaves (`greaves_windwalker`) are no longer made blocky; their wing quads are copied unchanged from the classic models (`tools/relics/gen_worn_x3.py`, `wing_groups`). Only the boot or greave itself is blocky. Quads of the feet models: 15,370 -> 14,708. Cost bounds unchanged. Preview: `docs/previews/relic_x3/feet_wings_kept.png`.

## [3.9.0] — Blocky feet relics and a contact fit for worn relics

### NEW
- **Blocky feet relics** (owner request, narrowed to the feet): the boots, greaves and sandals relics (49 worn models) get a blocky, more detailed look like the Saint Valkyrie Dress: raised trim frames, panels and glow lines, about 2.3x the quads. Every relic keeps its own colours. Head, chest, capes, belts, amulets, gloves and charms are not changed. New client setting `relicfx.modelDetail` (`x3` default, `classic` = the 3.8 look); drawn only within 12 blocks and for the nearest four wearers of a frame (`UpgradeCaps.X3_*`, `X3Gate`).
- **Contact fit** (owner report: armour relics badly placed): worn models now shrink about their own middle instead of the joint of the body part, so boots stay on the feet and hems on the hips; setting `relicfx.contactFit` (default on, off = the 3.8 placement).
- **Hip charms** (owner report: Curios relics badly placed): flasks, tomes and pouches hung inside the arm; they are lowered beside the thigh (part of the contact fit).
- **Armour relic log line**: the first time an armour relic is drawn, one INFO line says how many pieces and vertices were drawn, so an invisible one can be traced from `latest.log`.
- Self-tests `relic.display39` and `relic.x3`; `tools/relics/gen_worn_x3.py`; `docs/relics/relic_x3.md`; preview `docs/previews/relic_x3/feet_before_after.png`.

### REPLACED
- The body fit of worn relics (pivot at the joint -> pivot at the middle of the model) and the place of the hip charms; both switchable back with `relicfx.contactFit = false`.
- The look of feet relics at close range (x3 models); the classic models are kept as the far / low-quality form.

### KEPT
- Every old worn model (`relic_worn`), the visual-upgrade models, capes and all Curios relics' looks, the plan, the failsafe, ids and save data.

### Cost (rule 11)
- At most 6,400 vertices per x3 model, 14,000 per wearer, four wearers per frame: 56,000 vertices per frame worst case for all x3 relics together. No packets, no server work.

### Not done / caveats
- The real cause of "armour relic invisible" is not found (no failure in the owner's log); the contact fit fixes the floating and hidden-in-arm placements that were found, and the new log line names the rest. Nothing was seen in a game; the blocky look was checked on the offline rasteriser only. The head, chest, and the rest of the Curios relics keep their 3.8 models.
- The 110 visual-upgrade models with their own skin, the armour sets of the mod and the capes were left as they were. Owner decisions: more gold frames or less; whether head and chest relics or the armour sets (robes) should get the style too.

## [3.8.0] — Runes as a passive, own-element runes, Star magic for every Star mage, Rades's undead drawn properly

### NEW
- **Mana Method access modes** (owner request): server setting `manaMethod.access` = `PASSIVE` (new default: the rune pages open on their own once the grimoire's mastery reaches `manaMethod.passiveMastery`, default 0.7, nothing to turn on), `TIMED` (a new last page, **Rune State**, switches the runes on for `manaMethod.timedSeconds` (default 480 = 8 min), then `manaMethod.timedCooldownSeconds` (default 600 = 10 min) must pass; stamps are kept in the player's data so a relog cannot reset the cooldown; it also ends on logout, death, dimension change and server stop) or `MANA_ZONE_GATE` (exactly the 3.7.0 gate). One tiny player-only packet per state change.
- **Own-element runes** (owner request, like the anime): with `manaMethod.ownElementOnly` (default on) a Fire grimoire lists and casts only the Flame Rune, Water only Water, Wind only Wind, Earth only Earth; a fused grimoire counts for both parents; other magics get no elemental rune. Air Step, Dash, Body, Brush, True and the new Rune State are for everyone. The server re-checks the cast.
- **Star Magic for every Star mage** (owner request): the cause was the server-side heir gate on six of the seven new Star pages (Quartile Scutum, Quartile Hasta, the Flagellum whip, the three Quintile pages), not the drawing. New server setting `star.vfxForAll` (default on) opens them to every Star grimoire by the ordinary mastery order. Black Neverland and the heir perks stay heir-only. New self-test `magic.star_nodes_all`.
- **Rades's numbered undead** (owner report: only circles): the dungeon player-model kit registered its old Jimmy/Alfredo/Carl renderer after the new looks and won, so the new looks are now registered inside the kit's listener, after it. If a model or texture fails to load a tinted zombie stand-in is drawn (`corpse.fallbackLook`, client) and the client log names the file; refused numbered casts and bodies that vanish within five seconds now give a reason to the player and the server log (`corpse.diagnose`); a self-test casts all five numbered pages through the real grimoire cast and checks the body exists and lives on; sun burning of the numbered undead and Soul Zombies is asserted off, and old-path raised undead are put out each sweep (`corpse.noSunBurn`).

### REPLACED
- The default access of the nine Mana Method pages: from the late-game Mana Zone gate to PASSIVE at 0.7 mastery (`access = MANA_ZONE_GATE` restores it).
- The gate of the six Star pages: from "heir" to "heir unless `star.vfxForAll`"; the Hasta bonus now asks the real heir mark. The text of five Star pages (no longer "Needs the Grinberryall heir mark").
- The Mana Method page descriptions (late-game sentence replaced, an element sentence added).

### KEPT
- Every old page, id and order (the new page is appended last), the Mana Zone / Omni Volley / Pressure Space gate, Black Neverland and the heir perks, all Rades models, textures and pages (`corpse.classicLooks` still restores the old looks), the 3.7.0 Body Rune reduction, the GUI default theme `anime`, Time Magic and its VFX.

### Cost (rule 11)
- Mana Method: idle = one `isEmpty()` check; TIMED costs one pass per second over the players in the state only; at most one 5-byte packet per state change to that player. Star: per cast unchanged (at most 10 effect packets, nearby players only, through the 160 per tick budget; stars 128, panes 8 on the server). Rades: no new entity, scan or packet; at most one log line per player per second; the zombie stand-in is under 40 quads and only appears when a model failed.

### Not done / caveats
- Nothing was seen in a game. The Rades cause (renderer order) is certain from the code, but another cause for a missing body is possible; the new log lines will name it. The new self-tests `magic.mana_method.access`, `.element`, `magic.star_nodes_all` and the numbered-cast section run for the first time in CI. Whether the client's mastery value is fresh enough when the grimoire list opens was not seen in a game. The old-path sun fire-clearing is best effort and can flicker.
- Owner decisions: `passiveMastery` 0.7 (about stage 3 of 9); should sub-attribute magics (Ice, Magma, Storm) get their parent's rune; TIMED cooldown counted from the end of the state (chosen) or the cast; a minimum mastery for TIMED; Black Neverland's dome and the 8th star for non-heirs; the Quintile pages (unverified canon) open to everyone.

## [3.7.0] — Body Rune turns away a little damage on a full hold

### NEW
- **Body Rune damage reduction** (owner decision): a FULL-hold Body Rune also turns away 15 % of each hit its wearer takes while the runes last (15 s by default; hard cap 20 %). A tap, a half hold and a cast without a measured hold give none. Void and kill damage are never touched. Server setting `manaMethod.bodyDamageReduction` (default on). The Body Rune page text says so.

### REPLACED
- The 3.6.0 Body Rune rule "gifts only, no damage reduction" (`bodyDamageReduction` off restores it).

### KEPT
- Everything else of 3.6.0: the 40 % tap price and the one-shot Brush Rune trap (the owner confirmed both), Anti-Magic cancelling True Magic, the GUI default theme `anime`, Time Magic and its VFX.

### Cost (rule 11)
- One `isEmpty()` check per damage event while no body carries runes; otherwise one map read per hit on a player. No packet, no entity, nothing allocated.

### Not done / caveats
- Not seen in a game; the extended `magic.mana_method.body` self-test is the first real run. Tensura's own damage handling may change the amount again after this event; the order was not checked in a game. The 15 % is the author's number.

## [3.6.0] — Mana Method: cost follows the charge, lightning grows with the charge, Body Rune (Gadjah) and Brush Rune (Rill)

### NEW
- **The price follows the charge**: a tap pays 40 % of the page's cost, a half hold (24 ticks) 76.8 %, a full hold 100 % (settings `manaMethod.costScalesWithCharge`, `minCostFraction` 0.40). The cooldown is not scaled, a cancelled hold costs nothing, Air Step is unscaled.
- **Lightning grows with the charge**: the True Lightning strike is 1 to 3 visual bolts, 8 to 22 blocks tall and 0.9 to 1.8 wide, with a hit and splash radius of x1.0 to x1.35 (inside the existing caps); the held lightning rune draws 1, 2 or 3 arcs. The real vanilla bolt stays off (`trueMagic.lightningRealBolt`); the new bolts reuse the existing lightning spear effect. Setting `trueMagic.lightningChargeScale`.
- **Body Rune** (page `mana_method_body`, Gadjah: the Heart Kingdom's Spirit Guardian writes runes on his own body): 10 % of the pool (at least 200), cooldown 600. Runes written on your body give temporary speed, attack, jump, step height (from the second ring tier), safe fall and knockback resistance (full-hold caps: +25 % speed, +25 % attack, +0.15 jump, +0.4 step, +5 fall, +0.4 knockback) and a full hold adds 60 ticks of slow falling. No flight and no damage shield. One session per player, 64 on the server; it ends by time (`bodySeconds`, 15), logout, death, dimension change or server stop. A chest rune (and a feet rune from the second tier) follows the body.
- **Brush Rune** (page `mana_method_brush`, Rill Boismortier: the Painting Magic user learned the Mana Method in the Heart Kingdom): 9 % (at least 180), cooldown 240. Paints an array on the face you look at within 5 blocks (floor, wall or ceiling); armed after 14 ticks; a foe stepping in fires ONE bolt and the array is spent; it never triggers on or hurts you or an ally. Radius 1.3 to 2.4 blocks and life 0.5x to 1x `brushSeconds` (30) by charge; 3 per caster, 24 on the server. Only on loaded chunks, where you may build, never in the Labyrinth or a Dungeon Guard world. A small record, not an entity and not a block.
- Both pages are appended last (fire, water, wind, earth, true, air step, dash, body, brush). Nine new server settings in `nusmp/nusmp-mana-method-server.toml`, all default on: `costScalesWithCharge`, `minCostFraction`, `lightningChargeScale`, `bodyRunes`, `bodySeconds`, `brushRunes`, `brushSeconds`, `brushPerCaster`, `brushGlobal`.

### REPLACED
- The flat price (`costScalesWithCharge` off restores it) and the one-bolt fixed-radius lightning strike (`lightningChargeScale` off restores it).
- Without a setting: a refused cast no longer costs mana (the grimoire used to take the price before the page ran), and the Air Step and hold sweeps now use the game clock their stamps were written with.

### KEPT
- The seven older Mana Method pages, their ids and order; the 28-byte rune packet and the hold packet; all older config keys; the balance law; Anti-Magic still cancels True Magic by default; the Air Step and Dash fall grace; the GUI; Time Magic and its VFX.

### Cost (rule 11)
- Price: one multiplication and one map read. Lightning: at most 3 strikes a second on the server, 9 small effect packets a second through the effect budget, 72 vertices per bolt (216 for three).
- Body Rune: one session per player (64 at most), six modifiers, a sweep every 5 ticks only while a session exists, 2 packets per cast.
- Brush Rune: 3 arrays per caster (hard cap 5) and 24 on the server (hard cap 64), one small entity query per array every 4 ticks and at most 8 queries per tick, no chunk load, no block access, 2 packets per array; the fired bolt counts inside the existing rune caps. Client: at most 8 painted runes drawn at once, none beyond 56 blocks, 680 vertices for a fully written one, nothing allocated per frame.

### Not done / caveats
- Nothing in this release has been seen in a game; the four new self-tests (`magic.mana_method.cost`, `.lightning_charge`, `.body`, `.brush`) have never run before CI. The previews are software renders with a capsule for the player or foe and no world or lighting.
- A tap now costs 40 %, so four taps cost 1.6 full holds; only the unscaled cooldown limits the rate. A flying foe more than 2 blocks above a floor array does not trigger it. A wall array seen from behind can hit the wall at once. Other mods that read safe fall, step height or jump strength see the Body Rune bonus while it lasts.
- Canon came from search summaries of the English wiki pages (Gadjah, Rill Boismortier, Potrof, Mana Method, Painting Magic, chapter 226, episode 155); the wiki host could not be fetched and the Japanese wiki was not fetched. Every number is the author's. Gadjah hovering without magic is a separate ability and only a short slow fall was built.

## [3.5.0] — Mana Method: hold to charge, command filter, True Magic as physical damage, True Lightning and Plant cage, Air Step and Dash runes

### NEW
- **Hold to charge**: the Mana Method pages now follow how long you hold the cast. A tap fires a BASIC rune (power x0.5, one ring); a hold under 40 ticks is CHARGED (x0.75 to x1.6, two rings); a full hold of 40 ticks or more is FULL (x1.6, every ring, sneaking writes both runes). The rings are drawn while you hold and the early-release rune is drawn smaller. The server measures the hold per player; a small `nusmp:mana_method_hold` packet (HOLD, RELEASE, CANCEL, at most 3 per cast) tells nearby players. Settings `manaMethod.holdToCharge`, `minHoldTicks` (8), `maxHoldTicks` (40).
- **Command filter**: the rune injects its commands into the bolt as it leaves: **Pursue** (homing) and **Grow** (hit radius and damage grow with distance), scaled by the charge, with hard caps (hit radius 3.6, splash 4.8, damage x3.0). Setting `manaMethod.commandFilter`. The rune stays a small server record, not an entity (a vanilla entity would be tracked, ticked, saved and synced for every cast on a public server).
- **True Magic as physical damage**: True Magic now hits with a vanilla physical or environmental damage type credited to the caster (fire, impact, falling block, lightning; player attack for water and plant), so Tensura's magic-blocking skills do not stop it. The balance-law caps still hold. Setting `trueMagic.physicalDamage`. **Anti-Magic still cancels True Magic by default** (`trueMagic.antiMagicStillCancels`, default on); switch it off and True Magic slips past Anti-Magic, the Black Form, Physique and shields that read the damage type.
- **True Plant cage**: a cage of logs and leaves (17 cells) around the target, taken back after `blockSeconds`; the moss carpet stays as the fallback (`trueMagic.plantCage`).
- **True Lightning**: a lightning strike at the impact (`trueMagic.lightningBolt`); the real vanilla lightning bolt entity is off by default (`trueMagic.lightningRealBolt`) because it sets fires and changes mobs.
- **Two mobility pages**, appended after the five Mana Method pages, same gate: **Air Step Rune** (temporary invisible barrier blocks under your feet for `airStepSeconds` = 6, sneak to drop; 8 % cost, 240 tick cooldown) and **Dash Rune** (a velocity push along your look, also in the air, scaled by the charge; 6 % cost, 60 tick cooldown, 3 blocks of fall grace). Settings `manaMethod.mobility`, `airStepSeconds`, `dashStrength` (0.9).
- Canon check in `docs/magic/mana_method.md` (English wiki search summaries and Pixiv Encyclopedia for the Japanese side; the runes are instructions such as pursue and grow, True Magic is the real element at Third Stage or higher, Keraunos puts mana arrays under the feet and Gadjah flies by formula).

### REPLACED
- The fixed 18-tick charge (the hold replaces it; `holdToCharge` off restores it), the bolt numbers read straight from the spec (now the injected bolt state; `commandFilter` off restores them), the magic-damage True Magic hit (`physicalDamage` off restores it), the moss carpet as True Plant's block (`plantCage` off restores it).
- True blocks of a player are now removed at once on logout, death or dimension change, where before they waited for their timer (no setting).

### KEPT
- The five older Mana Method pages, their ids and order, the 28-byte rune packet, the config file and keys, the older True Magic page, the Rune Stone, the Heart kingdom perk, the Time Magic and its VFX.

### Cost (rule 11)
- At most 3 hold packets per cast and none per tick, to players within 64 blocks through the effect budget. No entity is spawned (the lightning entity only if `lightningRealBolt` is on: 0 or 1 per strike, at most 3 a second on the server).
- Blocks: cage 17 per cast, 36 per caster, 240 in the world, at most 30 s; Air Step 4 per caster, 16 sessions, 64 in the world. Idle server: two `isEmpty()` checks; the hold sweep runs every 5 ticks over holders only.
- Client: at most 6 runes, each at most 300 quads (1,200 vertices), at most 7,200 vertices a frame for six; the held rune draws fewer until fully written; nothing allocated in the layer.

### Not done / caveats
- Nothing in this release has been seen in a game; the six new `magic.mana_method` self-tests have never run before CI. The previews are software renders and cannot draw the grimoire or real terrain.
- The charge numbers (x0.5, x0.75 to x1.6, x1.6; 8 and 40 ticks) are first drafts. The damage order tap < half < full is not strictly guaranteed because the balance-law caps run after the charge scaling.
- Not verified whether Tensura's `MAGIC_RESISTANCE` applies only to magic damage types; if it applies to all types, the physical route is reduced by it too.
- The canon gives no numbers and names only Pursue and Grow; no further runes were invented. Full fandom pages could not be fetched. Runes applied to the body (Gadjah) and brush-painted runes (Rill) are not built.
- A 3.4.0 server with a 3.5.0 client sends no hold packet, so the client draws the old fixed rune. Air Step barrier blocks are visible to map or claim mods for a few seconds.

## [3.4.0] — Great Spirit GUI (skins B and C, alert crest), companion screens in the new style, Star Magic phase 2 (stars break to Anti-Magic, Black Neverland as in the manga)

### NEW
- **Great Spirit GUI** (client option `ui.theme = great_spirit`; the default stays `anime` until you switch): two skins, **B Parchment and Ink** for normal users and **C Slime Crest** for devil users (`ui.greatSpirit.skin` AUTO | B | C; AUTO = C for a forbidden or devil-bound grimoire, Devil Union active or used, or a Devil or Daemon race). Filigree corners, clover frames (three leaves = Extra, four = Unique, five = Ultimate / Anti-Magic in the Slime Crest styling), the ink-to-matrix compile animation on new text, the slime ripple on hover, and `ui.greatSpirit.quality` HIGH | LOW. There is no mana ring or gauge, by the owner's decision.
- **Alert crest**: a small crest in a corner that shows notices as `[Notice... Great Sage has...]`; the player picks where it sits on a move screen and can change it later.
- **Companion screens in the Great Spirit style** (client option `companions.screenStyle` AUTO | GREAT_SPIRIT | CLASSIC): Talk, Interact, Bond and Pouch tabs with a portrait from the companion's own skin face (breathing, blink, five moods), typed dialogue with ink-to-matrix compile, rapport meter with leaves at 3 / 10 / 25, a gift slot (click or drag), remembered likes and dislikes, stance icons, a bond-story log, a 9-slot pouch with a heal ring, and restyled speech bubbles; crest notices for rapport, tiers, gifts, joining and leaving.
- **Star Magic: stars break to Anti-Magic.** The mod's one dispel (`Nullification.shatterBarriers`: every Anti-Magic slash, the Nihility zone and about 40 other dispel arts) now rolls each star and Quartile Scutum pane of other mages inside the sphere (`star.dispelChance`, default 0.35; a pane and its end-stars about 1.7 times that; a Grinberryall heir's stars half). A survivor is left alone for 40 ticks. The caster's own and allied stars are never hit. At most 16 stars considered and 8 broken per dispel. (3.3.0's notes listed this by mistake; it was not in that jar.)

### REPLACED
- **Black Neverland** now follows the manga (ch. 381 to 383): it needs the heir mark, the Sylph bond (flag `sylph_bond`) and an anti-magic source (a Demon-Slayer, Dweller, Destroyer or Slasher sword in hand, or being the Anti-Magic Lord), unless the server setting `star.neverlandCanonGate` is false (then the heir mark alone, and the plain dome of 3.3.0). Six rim stars; the dome silences foes, jams their skills and shatters barriers and stars for 80 of its 100 ticks, then the anti-magic fades; it costs 8% of max Aura (at least 30). Duration, size and cost are the mod's own (no source gives them).

### KEPT
- Every older page, theme, screen and VFX (the `anime` and `classic` themes, the classic companion screen and bubble, the 3.3.0 dome behaviour behind the gate setting), the Quintile pages, Time Magic and its VFX. `star.nodes` off still restores the old Star Magic.

### Cost (rule 11)
- GUI: no packets and no server work. The Great Spirit look is drawn only while a menu or the crest is open; about 200 fills and sprites a frame on the companion screen, at most 36 item icons (gift picker) or 9 + 9 (pouch), nothing allocated per frame; `quality = LOW` drops ripples and glow pulses.
- Companion screens: no new packet; inventory scan of 36 slots every 5 ticks only on the Bond and Pouch tabs; gift memory at most 8 companions x 24 items, bond story 8 x 6 events, all cleared on logout; bubbles at most 24 x 6 draws, 2 lines beyond 12 blocks.
- Star dispel: one pass over the in-memory registries (at most 512 stars and 8 panes), zero work when no star exists, at most 8 effect packets per dispel, a grace table capped at 640 entries. Black Neverland: 5 pulses, each one foe query, one ally query and at most 6 bolts; at most 4 `shatterBarriers` calls, 8 shatter packets and 8 foes affected per cast; one dome packet per cast.

### Not done / caveats
- Nothing in this release has been seen in a game; all previews are software renders. The Great Spirit text and companion labels truncate more in the previews than in the game.
- Great Spirit is not the default theme. There is no ink-script font. Clover frames appear in the companion portrait and the Four Kingdoms header, not in Tensura's own skill windows. The heal ring cannot see the server's 30-second timer. Gift memory and the bond story are lost on logout.
- Star dispel and the Black Neverland numbers (chance 0.35, grace 40 ticks, duration, size, cost) are first drafts. Only the mod's own dispel breaks stars; Tensura's dispel skills do not. The canon facts for Black Neverland come from search summaries of the English wiki and fan summaries of the chapters (the wiki host could not be fetched, a Japanese search found nothing); Quintile is still unverified canon.

## [3.3.0] — Valkyrie Armor + drill lance, Star Magic nodes, Ultimate Magic for 104 attributes, Mana Method runes, Mana Zone upgrade, companions

### NEW
- **Ultimate Magic**: one Ultimate for every attribute that has a grimoire (8 flagship + 48 rows 1-48 + 48 rows 49-96 = 104; Time Magic has none), the last page of each family book. Gate: full mastery of the book, Senior 1st Class rank and 1M EP (the Wizard King skips rank and EP). Wind-up of 110-220 ticks, 99% mana to start, all mana taken at the release, three damage pulses (60/25/15%), at most 24 foes per pulse, 2 casts at once on the server, 15 minute cooldown (server settings in `nusmp/nusmp-ultimate-server.toml`). The existing canon ultimates (Excelitius Leonum, Lightning Battle Fiend, Apocalypra Astrauza) are untouched. All 96 new Ultimates are original designs (no wiki page could be fetched), numbers are first drafts.
- **Kingdom charge animations**: 12 new player clips `ult_<clover|diamond|spade|heart>_<start|loop|release>` (Clover roars, Diamond decrees, Spade crosses its arms, Heart embraces); the Dark Triad follow Spade. Setting `ultimate.kingdomAnimations` (server, default on).
- **Character grimoires show their character's own Ultimate** (setting `ultimate.showInCharacterGrimoires`, server, default on; off = the old rule).
- **Mana Method**: five new pages (Flame, Water, Wind, Earth, True Magic Rune) behind the Mana Zone gate with Homing and Growth runes, True Magic placing real blocks, caps of 2 runes per caster and 24 on the server (server setting `nusmp/nusmp-mana-method-server.toml`); the rune is drawn as actual rune symbols written in the air in dense rings with an open mod grimoire.
- **Mana Zone upgrade**: evasion of arrows and projectiles, +15% attack and +0.5 knockback resistance while the zone is open, and omnidirectional zone-casting (the page is cast from behind the target / the zone edge / above). All server settings in the `[upgrade]` section of `nusmp/nusmp-mana-zone-server.toml`, each switchable back to the 1.99.0 zone.
- **Valkyrie Armor v2** (a real armour render layer, client setting `valkyrieLook` V2 | CLASSIC, default V2): wide marbled veil wings with a stepped notch, scarf-blade, fin boots, first-person gauntlets, and the Saint and Mermaid looks (`valkyrieForm`); its own 1200-quad pool (720 medium, 360 low quality), nearest wearers first.
- **Valkyrie Drill Lance (A + B merged)** as a real weapon item `valkyrie_drill_lance` (creative tab, trident numbers, no throw): a rigid grip and a turning drill, 3D in hand, engravings barrier_piercing 3, elemental_boost 2, crushing 1, magic_weapon 1; on the armour it is `valkyrieLance` OFF | ATTACHED | FLOATING (drawn at near and mid distance only).
- **Star Magic nodes** (server `nusmp/nusmp-star-server.toml`, `star.nodes` default on): placed stars (6 per player, 8 for the Grinberryall heir, 128 on the server, 40 s), Conjunction teleports to the star you look at and brings up to 3 allies, Quartile Scutum (pane), Hasta (spear), Flagellum (whip, heir), Black Neverland (dome), and Quintile Atrum Scutum / Hasta / Flagellum (unverified canon); the Quartile family needs the heir mark (Spade Star grimoire at full mastery + the Spade Kingdom Raid cleared); stars sometimes break to Anti-Magic (`star.dispelChance`, default 0.35); `star.dualMode` FUSION | SECOND_GRIMOIRE (default FUSION). Look: cel base with a glow mix, `vfx.element.star` V2 | V1 and a reduced-flashes option. Halation is not built.
- **Companion system (own version)**: a talk screen (Talk / Interact / Bond / Pouch tabs, all state on the server), speech bubbles, gifts with favourites, rapport tiers (3 / 10 / 25), stances (guard / aggressive / passive), a 9-slot healing pouch, friend-or-foe rules, followers that cross dimensions, and a voice-line hook. First companion: Charmy Pappitson (`nusmp:arc_companion`, spawn egg in the creative tab). Settings `nusmp/nusmp-companions-server.toml` / `-client.toml`; `companions.enabled=false` restores the old arc chat talk.
- Docs and previews: `docs/companions/*`, `docs/magic/ultimate_*.md`, `mana_method.md`, `mana_zone_upgrade.md`, audits, `docs/previews/ultimate/*`, `docs/previews/mana_method/*`, GUI redesign directions A/B/C (`docs/gui_redesign/`, not built yet).

### REPLACED
- The Mana Method rune look: the written runes replace the staged dot-ring look (only ever in unreleased builds, nothing shipped is removed).
- Character-grimoire rule "the Ultimate page is hidden unless the set lists it" (setting off restores it); the kingdom clips replace `cast_mana_zone` + `cast_signature` as the Ultimate charge pose (the old clips stay as the fallback for a caster with no kingdom).

### KEPT
- Every older page, VFX layer, texture and shape, the Time Magic and its VFX, `CastAnimClient`, the 28 old clips, the older Mana Zone and all earlier ultimates.

### Cost (rule 11)
- Ultimate: at most 12 effect packets per cast (limit 16), 4 animation packets plus 1 stop per cast, 24 foes per pulse, 2 casts at once, no entities, blocks or chunks created.
- Mana Method: at most 300 quads (1,200 vertices) per rune, 1,800 quads for six; 1 rune packet of 28 bytes per cast; 7 blocks per cast, 160 in the world, taken back after 30 s; no entities.
- Valkyrie: at most 1200 quads / 4800 vertices a frame for all wearers (one near wearer with lance 1004, mid 523, far 174), first person at most 69 quads, no packets. Star: 128 star entities and 8 panes at most, 8 pane queries per tick, at most 10 effect packets per cast; a placed star is 7 quads near, 2 far, 0 beyond 64 blocks, a crowded view (20 mages, 6 stars each, 8 panes) 528 quads a frame.
- Companions: nothing per tick but a gated crossing check; sweeps once a second over at most one record per player; at most 5 inbound packets per second per player, 8 bubble packets per tick server-wide, 24 bubbles drawn within 24 blocks, followers per player 2 (hard cap 6), no forced chunk loads.
- Mana Zone upgrade: no entities, no chunk loads, at most one aim packet per 3 ticks (dropped faster than 2) per zone owner, 4 projectile looks per scan, at most 4 dodges per server tick.

### Not done / caveats
- Nothing in this release has been seen in a game: previews are software renders, the self-tests (`magic.ultimate`, `magic.mana_method`, `magic.zone_up`) only ran offline as pure tests; the CI server smoke test is their first real run.
- Ultimate numbers are not balance-tested; some proposal mechanics are not built (Anti-Magic buff-stripping, Curse Warding cleanse, Dice variance, Copy replay, Blood life-steal, Switching swap, Scale weight, Food ally heal).
- The floating grimoire may clip into the arms in the Diamond and Spade poses; clips only move arms and legs.
- Companions: never run; Charmy's tastes were picked for play, not from a wiki; no recorded voice lines; no high-five pose; followers also follow into arenas and the Mega-Dungeon (no dimension deny-list yet).
- Valkyrie and Star Magic were never seen in a game (software renders; the Star palette is a placeholder, no canon stills; Quintile is unverified canon; the pane stops projectiles and the mod's bolts only). The old Water Spirit Dive plates still draw under the new Valkyrie armour (only wings, helm and halo are skipped).
- Not in this release (still being built): Black Neverland to the manga's rules, the Great Spirit GUI (skins B and C, crest) and the companion screen restyle, Earth.

## [3.2.0] — Element effect remakes: Wind (pixel-anime), Water (3D toon + glass), Fire (cel + glow); Shishou flurry

### NEW
- **Wind pixel-anime effects** for Crescent Kamaitachi (Slash), Slicing Wind Emperor, Gale (the gust lane `FX_WIND_GUST` is now actually drawn) and the Wind Ring: 32 px pixel sprites with a dark green outline, 5 colours, hard 4-step alpha, a 2-frame flip-book on twos with smear ghosts. Client option `vfx.element.wind = MC_C | V1` (file `nusmp/nusmp-wind-mc-client.toml`, default MC_C). Layer `WindMcLayer`, textures `wmc_*`, self-test `magic.wind_mc`.
- **Water hybrid look ("BC")**: real 3D toon-shaded cores (dragon head with jaw, spear, sphere, dome, crown) wrapped in volumetric glass layers, for Roar, Lance (Aqua Javelin look), Cradle, Nest, Burst, Splash and Ring. Client option `vfx.element.water = BC | V1` (file `nusmp/nusmp-water-bc-client.toml`, default BC). New mesh draw path with a per-frame ceiling of 1200 mesh quads + 500 sprite quads for all water in view, nearest first, then lighter meshes, then flat sprites. Layer `WaterBcLayer`, meshes `wbc_meshes`, textures `wbc_*`, self-test `magic.water_bc`. Splash and Ring stay tintable for the blood / paint pages.
- **Fire V2 (anime cel mixed with volumetric glow)** for all 11 fire shapes: cel lion head, Leo Rugiens / spear / pillar / burst / zone / blast in flat cel tones, glow for spiral, cast and trail; Ignis Columna is the pillar plus a defensive vortex; Wild Bursting Flame redone to the anime still (ground circle of flame with fireballs thrown out in waves); the zone keeps its sun-lion sigil. Client options `vfx.element.fire = V2 | V1` (default V2) and `vfx.element.fireReducedFlashes` (default false: no hard flashes, rays or pulsing light, slower flip-book). Layer `FireV2Layer`, textures `fnw_*`, self-test `magic.fire_v2`.
- **Shishou flurry**: after a landed strike Shishou bounces off the target and dashes in again (server setting `flurryBounce`, default true; false = 3.1 behaviour). Entity attributes: flying speed 1.5, movement speed 0.8, follow range 64, attack damage 14 (strike damage is still level based). The 3.0 hunter AI is kept.
- Docs and previews: Wind pixel styles A / B / C, Fire / Water / Earth research, proposals and 3-direction previews, Water BC and Valkyrie Armor previews (`docs/vfx_remake/`, `docs/previews/vfx_remake/`).

### REPLACED (look only, each behind its V1 switch)
- Wind: Slash, Emperor, Gale, Ring. Water: Roar, Lance, Cradle, Nest, Burst, Splash, Ring (the new mesh path). Fire: the 11 shapes of FireSpellLayer / FlameFxLayer / FlameMagicLayer.

### KEPT (not touched)
- **Wind Tornado and Spirit of Zephyr** (owner request), the swallow sprites, all old layers and textures of Wind / Water / Fire, the old Water Valkyrie armour (the new Valkyrie Armor is not built yet), `DemonFireLayer`, the Salamander armour, Time Magic, Earth.

### Cost
- Worst case per activation (quads, old peak in brackets): Wind Slash 8 (72), Emperor 18 (80), Gale 16 (68), Ring 13 (100). Fire V2: lion 22 (66), spear 17 (49), pillar + vortex 33 (55), burst 29 (61), spiral 49 (67), wild 69 (93), cast 26 (45), zone 31 (39), fx burst 26 (54), trail 24 (41), blast 29 (73). Water BC (mesh + sprite quads, LOD0): Roar 335 + 54, Lance 110 + 39, Cradle 176 + 23, Nest 120 + 26, Burst 208 + 30, Splash 144 + 17, Ring 132 + 7 (above the old cap, kept in check by the per-frame ceiling and LOD / sprite fall-back). No new packets, no server work except the Shishou bounce (one velocity set per strike).

### Not done / caveats
- None of the new looks has been seen in a game (software renders without bloom; the nearest-neighbour filter for Wind, the translucent blend order and depth interplay of the Water cores, and the real GPU cost are unverified). The Water glass is not depth-sorted against the translucent hulls. Water shapes still fired by BasicArts / TrueMagic / CharacterArts / the old Water book keep the old look. Very dark tints lose the outline in Wind and Fire. Wind Ring is a flat decal.
- Fire's Salamander Claw / Breath, Shining Flame Cross, Flame Spike and buckshot spells are not built.
- Earth, the Valkyrie Armor, Star Magic, the mana systems (Mana Method, Mana Zone upgrade, Ultimate Magic), the companion system and the GUI redesign are in progress and not in this release.

## [3.1.2] — Spirit Dive no longer ends after one second for a creative diver; relic robe sets show all their pieces again

### FIXED
- **The Spirit Dive ended after about a second ("The spirit slips away.") on every cast** when the dive upkeep (2 per cent of max magicule each second) could not be paid from the pool: a creative player's pool is unused and can be empty, and the cast itself is free there. A creative diver now holds the dive (survival still pays and still ends at an empty pool); every end through the upkeep logs one INFO line `nusmp spirit dive ended: <reason> (<name>, creative=<bool>)` so the cause can be read from latest.log. This is the best reading of the report, not proven in a game.
- **Relic robe sets showed only the chest piece (the cloak).** The 1.48.0 "Clover robes in the anime style" update made the anime leggings and boots entries `none` for all 11 Magic Knight robe sets (and the hoods of four of them), which silenced the older models too, so helmet, leggings and boots vanished. Those pieces draw their older models again; the anime cloaks, Asta's headband and the devil horns stay. New client option `relicfx.robeAnimeBare` (default false; true restores the 1.48.0 look with only the cloak); `relicfx.robeAnime` is unchanged.

### KEPT
- Everything else of 3.1.1.

### Not done / caveats
- Not run in a real game. If the dive still ends, send latest.log (the new line names the reason). If a non-robe armour relic is still missing, name it: that would be another cause.

## [3.1.1] — Yuno's Wind overlay gets the classic's blocky arms

### NEW
- **Yuno's Wind Spirit Dive overlay (V2) now has the classic's blocky arms by default**: the box sleeve, the chunky fur cuff and a square shoulder slab, in the V2 cloth (cel bands, dark corner lines, gold band and buttons). Client option `modeArmor.windArms = BLOCKY | SMOOTH` (SMOOTH = the 3.1.0 arms); `modeArmor.windLook = CLASSIC` still draws the unchanged classic overlay.

### REPLACED
- The default arm and shoulder pieces of the V2 overlay (they stay one option away). The overlay is now 2,792 vertices at close range, down from 3,168.

### KEPT
- Everything else of 3.1.0.

### Not done / caveats
- Not run in a real game (software renders only); slim-arm skins use the wide-arm box, and the shoulder slab over a worn chestplate is unverified.

## [3.1.0] — Every grimoire has 15 spells, the Wind Spirit Dive rebuilt (Yuno's 1.107.0 overlay upgraded), spirit merge, Zephyr sword and Boreas bow, Soul Corpse numbered summons back

### NEW
- **Every grimoire shows 15 spells (basic grimoire of all 106 books, and the grimoire of all 43 characters).** 728 new pages appended after the old ones (no mode number moves), written in 8 batches: 7 per cent to a quarter of them are canon (marked `canon: <source>` in `docs/magic/pages15_batch1..8.md`), the rest are original spells in each magic's style (marked `original`). Page slots now grow to 15 at full mastery (19 with a contract), and a second unlock mask lets a book hold up to 64 family pages (Fire has 33). Server setting `magic.pagesFifteen` (default on) restores the old lists.
- **Wind Spirit Dive rebuilt.** Basic Wind users get the new Wind A look (thin 3D crown of arrow bars, smooth leaf wings, circle of crosses on the wrist, calm steady state); Yuno gets the Spirit of Zephyr overlay from 1.107.0 (green fur coat, star-blade crown, wind wings) rebuilt as real 3D (layered coat and collar, leaf wings with veins, ribbons) plus his sword at the hip, Boreas bow, merge and entry. Client options `spiritDive.windLook` (A_ANIME default, B_CLIP, C_SAINT, PACK, REEL), `spiritDive.calm`, `modeArmor.windLook = V2 | CLASSIC`.
- **Every Spirit Dive: the user merges with the spirit** (Sylph, Salamander, Undine, Gnome): the spirit appears, spirals into the chest with a flash, leaves a faint inner silhouette and separates on exit; slim smooth spirit models, a calmer entry flash while it flows in, and a first-person version. Options `spiritDive.merge`, `mergeModels`, `calmEntry`, `mergeFirstPerson`.
- **Smaller, more distinct Spirit Dive crowns** (Wind arrow bars, Fire flame tongues, Water wave crests, Earth crystals).
- **Spirit of Zephyr (sword) and Spirit of Boreas (bow)**: creative-tab items with real 3D models, wind glow, engravings (Zephyr: severance, barrier piercing, holy weapon; Boreas: magic interference); no loot or recipe.
- Other looks added and kept selectable: `spiritDive.look = REEL (default) | ANIME | DJINN | V2 | CLASSIC`; Fuegoleon's flame-limb arm from 3.0.x.

### FIXED
- **Soul Corpse numbered summons** (No.4 Jimmy, Alfredo, Carl, No.3 David, No.0 Michael Caesal, True Soul Corpse Magic) were hidden in every Soul Corpse grimoire but Rades's; they are listed again and, with the new server setting `corpse.numberedForAll` (default true), open for every holder by mastery (false restores the Rades-only lock).

### REPLACED
- The default Spirit Dive look (DJINN -> REEL), the default Wind dive (REEL Wind -> A_ANIME), the Yuno overlay look (CLASSIC -> V2), the boxy merge spirits and the loud entry during the merge window. Every older look stays one option away.

### KEPT
- All page ids, orders and casts of the existing books, every earlier Spirit Dive look, the Time Magic VFX, Shishou, relics and everything from 3.0.0.

### Not done / caveats
- Not run in a real game: all pictures are software renders (no bloom). The 728 new pages are unplayed (balance and feel untested; mostly original spells because the fandom wiki could not be fetched), the first-person merge direction and the Yuno overlay over worn armour are unverified.
- Wind B and C still draw their own crown and wings (they would double up with Yuno's overlay).
- Euros and Notos forms are not built (the pack had only tiny manga panels).

## [3.0.0] — Magic overhaul: anime-accurate character spell sets, spirits without keybinds + combat mode, remade Spirit Dives and Noelle's forms, Fuegoleon's flaming arm, basic grimoires, Soul Corpse fixed

### NEW
- **Every character's grimoire now holds the spells they actually used in the anime**, unlocked in the order the anime gave them (e.g. Yuno's Spirit of Zephyr, Spirit Storm and Hushed Dance only after Spirit Dive). 43 characters (Yuno, Noelle, Fuegoleon, Asta, Yami, the Black Bulls, Golden Dawn, Crimson Lion, Silver Eagle, the other captains, the Spade, Heart and Diamond casters ...) with about 100 new pages and per-character signature effect layers (`docs/magic/character_spells*.md`; sources and what could not be confirmed are listed there; server switch `magic.characterSpellSets`, off restores the old behaviour).
- **Basic grimoires are anime-based and different from the characters' spells:** 23 characters' signature spells are no longer in the basic books (they stay registered and open in their owners' grimoires), 19 new generic anime-based pages for Fire, Water, Wind, Dark, Ice and Beast (`docs/magic/basic_grimoires.md`; `basicBookHidesSignatures`).
- **Spirits are summoned and released from the grimoire or with `/multiverse spirit ...` (alias `/spirit`), no keybinds:** the seven spirit key sets (Salamander, Sylph, Undine, Gnome, Light, Darkness, Space) are removed. New **Spirit Combat Mode** (grimoire page, command or the Spirit Lord skill's third mode): the spirit casts at your target using BOTH its own mana and a share of yours (`docs/magic/spirit_control.md`).
- **Spirit Dives remade for Wind, Water, Fire and Earth** with a standard look and a more layered character look for Yuno, Fuegoleon and Noelle grimoires (halo, wings, mane, ribbons, entry shockwave, particle trail); **Fuegoleon's flaming right arm** while his Salamander is bonded, in third and first person (`docs/magic/spirit_dives.md`; `nusmp/nusmp-spiritdive-client.toml` `classicLook` restores the old dive).
- **Noelle's forms remade:** Saint Valkyrie Dress, new Mermaid Form (open to every Water mage), Sea Dragon God Form and Black Dragon Form (Noelle only; limits and exhaustion; refused during Devil Union), standard and character tiers (`docs/magic/noelle_forms.md`).
- **Soul Corpse summons work:** the pages could never be unlocked (mastery 67 to 100 percent, rank gates, slot limits) and the zombie summons failed silently; the generic summons now open for any Soul Corpse user (starters at once, others at 30 to 80 percent mastery without rank or slot), only Rades's numbered undead stay Rades-only (`docs/magic/soul_corpse_fix.md`).

### REPLACED
- The seven spirit keybinds (and their key packets), the whole-book grimoire of each character with a set, the old Spirit Dive look and Valkyrie Dress look (client options restore them), the basic books' copies of character signature spells, the page-unlock rules of the Soul Corpse summons, and three CanonBook magic assignments (Charlotte Briar, Lucius Soul, Mars Mineral, Kirsch Cherry Blossom).

### KEPT
- Every page id, order, cast and unlock bit, all old lock lines, the Time Magic VFX, relics, Shishou and everything else from 2.1.0.

### Not done / caveats
- Not run in a real game before this release; all previews are mock-ups. Spell acquisition order is the mod's design where chapter or episode numbers could not be found; some effects are inferred from a name alone. The wiki hosts could not be fetched (search summaries only). Floga, Lolopechka and Zagred have no set (no named spells found). Fire book is at its 24-page limit.

## [2.1.0] — Shishou update: new top grade EX-Singularity (prismatic), faster hunter, Tensura Ultimate Skill instead of keybinds, stronger growth, feeding from the inventory, Akashic GUI

### NEW
- **A new relic grade above Genesis: "EX-Singularity"** (Akashic Relic). Own tooltip (prismatic per-letter rainbow name, grade row and border, 11-glyph star run), animated rainbow ring around the item in inventory and hotbar slots, the sword's glow cycles the whole spectrum in hand and in the world with an iridescent blade veil, orbiting prism shards and motes (lighter than a Genesis weapon's glow). It is never rolled in loot or relic waves; only Shishou carries it. Client options in `nusmp/nusmp-ex-singularity-client.toml`, off restores the old look (`docs/relics/ex_singularity.md`).
- **Shishou hunts fast:** target scan every 6 ticks over a 40-block cube (was 24 horizontally and only 4 up or down), supersonic charge dash, immediate rescan after each kill, patrols toward the nearest player when idle, dormant only after about 80 kills (was 25); the thrown minion hunts aggressively around you.
- **No new keybinds: Shishou is now an Ultimate Skill of the Tensura skill system** ("Shishou, the Teacher", 7 modes: Telekinesis, Sensory, Defence, Offence, Storage, Magic, Counsel). Claiming the sword grants the skill, losing it revokes it; chat fallback `/multiverse shishou cast <ability>` and `throw`. The H, J, K keys are removed.
- **Stronger and growing like the anime:** starts at level 10 with low-magisteel-sword damage (assumed 8.5) and climbs steeply (L30 22, L50 38, L70 57, L100 78 held damage), bigger mana pool and faster regeneration, faster EXP; saves from 2.0.0 are raised safely.
- **Feed him from the inventory:** click a stack from the cursor onto the sword (left = whole stack up to 64, right = one): magic stones and monster drops become EXP and can teach skills (blaze rod -> Fire, ender pearl -> Enderman, ...); owner only, rate limited (`relic.shishouFeed`).
- **Akashic GUI:** new Stomach (storage) screen and Appraisal HUD (star-field, cyan frame, prismatic line-work, gauge bars), movable like the other GUIs.

### REPLACED
- Shishou's Unique-grade banner and cyan glow (now EX-Singularity, old look kept behind the option), the H/J/K keys, the 2.0.0 hunting goals and old level/mana/damage numbers (kept as legacy values for migration), the old Stomach screen and HUD look.

### KEPT
- All old grades and ordinals, every relic's grade, all 31 skills and their cooldown/mana logic, Shift+Right click Stomach, the one-per-world rules, saves, the Time Magic VFX.

### Caveats
- Not run in a real game before this release; previews are mock-ups. The low-magisteel damage (8.5) is an assumption (no repo value, wiki unreachable). The Tensura skill wiring copies the Requip pattern and was only type-checked; the hotbar floating name still shows the old blue.

## [2.0.0] — Shishou, the Akashic Relic sword (new): a talking, flying, levelling sword with 31 skills; new version numbering from 2.0.0

### NEW
- **Shishou (Teacher), "Reincarnated as a Sword", as an Akashic Relic (Grade: EX-Singularity):** one-of-a-kind sentient sword (hard cap of ONE per world, recoverable, never duplicable). A flying entity hunts hostile mobs, eats their drops into EXP, and goes dormant standing in the ground; right-click it to claim it (soulbound to your UUID). Non-owners get Slowness X and Wither and "Let go of me, you aren't my wielder." and lose it after 10 seconds. Throw / recall key H, cast key J, next skill K, a movable Appraisal HUD, `/multiverse shishou ...` admin commands, rare natural appearance (config).
- **31 skills with Tensura names** (all from the sword's own mana, with cooldowns, caps and a server config switch each): Telekinesis, Thought Communication, Ultra-Speed Regeneration, Stat Concealment, Skill Eater, Skill Sharing, Wielder Registration, Appraisal, Multilayer Barrier, Stomach (27-slot storage that survives death), Elemental Synthesis, Sword Arts Mastery, Magic Sense, Black Flame (new effect), Stealth, Vibration Magic, Spatial Motion, Demon Lord's Haki, Divine Sword Release, Black Lightning, Spatial Blade, Doppelganger, and absorbed Fire, Wind, Earth, Water-Ice, Darkness, Healing, Purification, Poison Coat. Tensura engravings, a new franchise "Reincarnated as a Sword" with 2 engravings.
- **3D model built from your reference image** (about 4,965 quads, level of detail, four animation states idle / aggro / attack / dormant), glow skin, inventory icon, trail particle theme (`docs/items/shishou.md`).
- **Voice pipeline for Shishou (no audio yet):** 41 lines manifest, generate and convert scripts, speech gate (owner and players within 32 blocks, one line per listener per 4 s); until the voice is made he speaks through action-bar text.
- **New version numbering:** from 2.0.0 on the mod uses MAJOR.MINOR.PATCH (feature release = minor, fixes = patch); CLAUDE.md rule 4 updated.

### REPLACED
- Nothing.

### KEPT
- Everything from 1.113.0.

### Not done / caveats
- Not run in a real game before this release (CI build and server smoke are the first runs); balance numbers are first guesses (every cap is a config value).
- GeckoLib replaced by the mod's own animation system; no real Tensura API calls; Skill Sharing is a small speed bonus (no mana sync); no wall-placing spells; Rukh particles replaced by a custom theme (repo rules forbid Rukh outside the Djinn and dungeons).
- Wiki: the English and Japanese wiki hosts could not be fetched from the build environment; skill facts come from the owner's documents and Japanese web-search snippets. "Sword Lord's Haki" and "Elemental Synthesis" are owner design, not canon-checked.

## [1.113.0] — Spirit Lords remade (Salamander, Sylph, Undine, Gnome) and new Spirits of Darkness, Light and Space; Vermillion/Magna casting styles and Scale Magic; movable GUIs; dungeon rooms rebuilt; Engravement Codex; smaller jar

### NEW
- **Spirit Lords with poses, faces and voices** (all server-decided, bounded, with LOD and frame budgets, each behind its own `magic.<spirit>` server config, off = old behaviour): **Salamander** (closer to the references, moods, 25 synthesised creature sounds), **Sylph** (small, wings rebuilt like the references with a rainbow sheen, 14 new poses, 14 faces), **Undine** (tall water woman, 10 poses, 7 faces), **Gnome** (stone golem companion and 6 m giant, 9 poses, 6 faces, Feremena's spirit), and new **Spirits of Darkness** (shadow-wisp and aristocratic demon, life steal, mark, Shadow Step), **Light** (golden cub and seraph, piercing beam and Glowing pulse) and **Space** (rift orb and wisp-dragon, portal rings, waypoints). Docs and previews: `docs/magic/*.md`, `docs/previews/*`.
- **Casting styles:** Magna needs his Soul Bat (bat swing launches the spell), Mereoleona casts through fist combos, Fuegoleon through his Salamander, Leopold through a charging spiral; **Scale Magic** weighs the opponent (Scale readout, suppression aura) (`docs/magic/fire_casting.md`, `scale_casting.md`).
- **Engravement Codex** book listing what every engraving does; `docs/items/engraving_codex.md`.
- **Relics are wearable and always visible** on players unless toggled off (`/nusmp relic wear`).
- **Movable GUIs (F9 or `/nusmp gui move`)**: drag, snap, resize, hide and reset the Djinn panel and every other custom HUD element and screen panel; client config `nusmp/nusmp-gui-layout-client.toml` (`docs/ui/gui_move.md`).
- **Dungeon rooms and hallways rebuilt at the same size:** 460 new room and hallway variants (new roofs, floors, pillars, galleries, lighting), server config `gen.roomsRebuilt`; weapon racks are no longer generated; **armour stands are a rare prop** (about 6 percent of eligible rooms, at most 2 per floor; `props.armourStandRarity`) (`docs/labyrinth/rooms_rebuilt.md`).
- **Elsdocia / Demon Dweller no longer drain the target's magicule** (charge still builds; `magic.weaponsDrainTargetMagicule`, default off).
- **Smaller jar:** 739 large textures reduced to 256-colour palettes with a quality gate (PSNR, alpha, size unchanged), about 150 MB less (`tools/shrink_pngs.py`).
- **Mob remake plan and audit** (`docs/mobs/remake_plan.md`, no mob changed yet; decisions pending).
- **CLAUDE.md rule 12** (building and shipping standard).

### REPLACED
- The look and sound of Sylph's wings, the Water, Earth and Fire Spirit Lords (old looks kept behind each spirit's switch); armour stands as set decoration (now rare); the System window position store (old keys still read as the fallback).

### KEPT
- All old pages, ids, models, textures, saves and the Time Magic VFX; weapon rack block, item and loot tables stay registered.

### Not done / caveats
- Spoken lines are only partly recorded (ElevenLabs credits ran out): Undine 13/40, Light 13/35, Darkness 24/47, Gnome 15/21, Sylph 2/56; missing situations use synthesised sounds. Voice licences are unchecked.
- Nothing was run in a real game before this release; CI (build + server smoke) is the first real run.

## [1.112.0] — Soul Corpse zombies and Rades's five undead, 3D Compass, anime Recombination golem, Storm staff (Fairy Tail), Light and Bone remake, flat white shapes gone, lag audit

### NEW
- **Soul Corpse summons real zombies** (they never burn in daylight, obey the caster, capped 6 per player / 60 per server; server config `corpse.zombiesInsteadOfPuppets`, off = old puppets). **Rades Spirito's five numbered undead:** No.4 Jimmy, No.3 David, No.2 Alfredo, No.1 Carl, No.0 Michael Caesal, each a custom-looking undead mob with its own model, skin, animations and signature move (`docs/exclusive/rades_undead.md`).
- **Grimoire Unique Skill shows the character's name** ("Rades Spirito's Soul Corpse Magic") for every canon character.
- **Compass Magic is one floating 3D compass** (bronze rim, green dial, 8-point rose, needle that points at the target) and every Compass spell comes out of it as 3D models; level of detail and frame budget keep it cheap (`docs/magic/compass_3d.md`, client config `visual.compass3d`).
- **Recombination Magic looks like the anime:** the Raging Black Bull is a house-golem (stacked houses, tower-spire horns, glowing eyes, brick fists) that rises, walks, punches and stomps with dust, bricks and an impact flash; rooms, ring and drill are house/brick pieces (`docs/magic/recomb_anime.md`, client config `visual.recombAnime`).
- **Storm Magic is a Fairy Tail magic tied to the new Stormcaller Staff** (3D weapon): eight storm spells (Gathering, Downpour, Hailstorm, Thunderhead, Gale Front, Storm Surge, Twister, Eye of the Storm) with a cloud deck, rain, hail, forked bolts and funnels; the old grimoire stays registered but is not rolled (`storm.staffOnly`) (`docs/magic/storm_staff.md`).
- **Light and Bone Magic remade after the wiki:** Light has the nine listed spells (Light Sword of Judgment ... Absolute Monarch of Divine Brilliance), Bone gets Eternal Fangs, Bone Bullets, Demon Sword Dainsleif and Spatial Rupture, all with 3D props (`docs/magic/light_bone_ja.md`, server config `magic.lightBoneJa`).
- **The ugly flat white shapes are gone** (weapon constructs, Mirror doubles, Soul Corpse hand/grave/shard/skull billboards): solid shaded models instead, old look behind `visual.flatProps`.
- **Lag audit (CLAUDE.md rule 11):** caps, throttles, level of detail and frame budgets for the Compass, franchise engravings, new relics, armour failsafe; per-effect worst-case costs in every doc (`docs/perf/lag_audit_1.md`).
- **CLAUDE.md rules 10 and 11:** English wiki first with the Japanese wiki as fallback; no lag on a public server.

### KEPT
- Every old page id, model, texture and behaviour (all replaced looks stay one setting away).

## [1.111.0] — Relic pyramid rebalanced by ADDING relics (Millennium Items, 287 new Normal), franchise engravings, armour relics never invisible, weapons held by the hilt

### NEW
- **Relic count balance, nothing removed or regraded:** 356 new relics (Normal 9 -> 296, Special 96 -> 141, God 51 -> 60, Genesis 20 -> 35; Rare, Unique and Legend unchanged). Docs: `docs/relics/special_normal_a.md`, `normal_b.md`, `normal_c.md`, `god_special_new.md`, `genesis_new.md`.
- **15 new Genesis relics:** the seven Millennium Items (Puzzle, Eye, Ring, Rod, Key, Scale, Necklace; wearing 3 to 7 together gives a set bonus) plus Ea, the Requiem Arrow, the Orbs of the Sage, the Hogyoku, the Seven Dragon Balls, Joy Boy's Straw Hat, the Law of Cycles Gown and the Greed Island Binder.
- **9 new God and 20 new Special relics** (Zangetsu, Ruyi Bong, Susanoo plate, Stella bow, Hylian shield, Black Bulls robe ...); and 25 more Special relics in the first Normal wave..
- **287 new Normal relics** (everyday gear and trinkets of 35 worlds, 18 simple weapons, each with its own 3D worn model, sprite, passive or act).
- **Franchise engravings:** 69 custom engravings for 32 franchises (Black Clover, Magi, Fairy Tail, Shield Hero, Yu-Gi-Oh, DanMachi, Solo Leveling, Fate, FMA ...), applied once to every item of that world (915 items mapped), with a "Franchise" tooltip line, server config `nusmp/nusmp-franchise-server.toml`, caps on every effect (`docs/items/franchise_engravings.md`).
- **Weapons are held by the hilt:** every 3D weapon is now placed so its grip point sits on the hand (third and first person, both hands, any size); the grip is read from the mesh handle, a per-weapon table or the class (`docs/weapon_grip.md`, self-test `item.weapon_grip`). The old placement stays as a fallback (`-Dnusmp.weaponGrip=off`).
- **Armour relics can no longer be invisible:** failsafe boxes when nothing of a worn head, chest or feet relic was drawn, every armour texture painted on its own and re-checked after reloads, truthful `/multiverse relic debug` per armour relic, self-test `relic.armor_visible` (`docs/relics/armor_visible.md`).

### KEPT
- Every existing relic, grade, model and engraving; nothing was replaced.

### NOTES
- Wave104 and Wave102/105 had clashing ids; the Wave105 and Wave102 versions were kept and 4 duplicate Normal relics were dropped from Wave104 (116 instead of 120).

## [1.110.0] — Voices, white squares fixed for good, custom particles with lag limits, bigger daggers and katanas, vanilla-style shields, duel-disk decks, relic armour, one tooltip for every item

### NEW
- **Spoken voices (ElevenLabs library voices):** 120 lines in 4 voices (David for the System announcer, Final Boss for boss taunts, Justin for the hub NPCs, Obsidian for the 36 Djinn): System floor, lockdown, ambush, rest, boss and rift lines; intro, phase 2 and death lines for 10 boss families; merchant and quest lines; a summon and an attack call for every Djinn. The server decides and sends the line to nearby players only (rate-limited per player); the client plays it in the Voice sound category. Client `voice.enabled` and `voice.volume`, server `voice.maxPerSecond`. The text of every message stays. About 4 MB of Ogg. `docs/audio/spoken_voices.md`. **Check each library voice's licence for commercial use before a public release.**
- **One tooltip for every item:** every item of the mod gets the relic-style tooltip (grade-coloured name, grade banner with stars, type row, existing lines in the relic palette, footer, dark frame); relics keep their own. `docs/ui/unified_tooltips.md`.
- **Duel-disk deck relics:** the Deck of Many Things and the Pact of the Deck are worn as a Yu-Gi-Oh duel disk on the left forearm (arm plate, blade fan with monster zones, spell zone, life-point strip, deck holder with a card stack) and held as a larger disk; the Deck keeps its floating golden cards. **Draw One Card** now plays a 2-second 3D card summon from the disk (card slides out, light streaks, slams onto a zone with a shockwave, flips, a column of light in the card's alignment colour, dissolves into sparks); client option `deck.summonEffect`. `docs/visual_upgrade/duel_disk.md`.
- **Armour-slot relics always show:** the painted armour layer is now drawn whenever the 3D worn model is not, so a crown or boots can no longer be invisible; `/nusmp debug worn` lists every worn relic and how it is drawn. Relic armour layers are repainted (colour ramp, bevels, trim, chest emblem, brow gem, glow). `docs/visual_upgrade/armor_slot_relics.md`.
- **Shields behave like the vanilla shield:** all 7 held shields use vanilla's shield display and blocking pose; right-click raises the Hero's Shield, the Calamity Wave Aegis and unattuned relic shields (their first act moved to sneak + use); the Legendary Shield works from the off hand; an axe hit disables the shield used. `docs/visual_upgrade/shield_fix.md`.
- **Daggers and katanas are no longer slivers:** thickened copies of 24 dagger and katana meshes (blade at least 1/8 block wide in first person, real spine, grip and guard) and daggers about 0.68 blocks in third person and 0.62 in first person (some were 0.27). `docs/visual_upgrade/weapon_sizes.md`.
- **Permanent fix for the white squares:** every glow, halo and flare pass of the weapons, relics and effects goes through one safe alpha-weighted blend (`SafeAdditive`); the shared halo texture and 326 others were cleaned of the hidden colour that made the boxes; tests fail the build if any class draws a glow type itself or any additive texture carries the defect. Elsdocia included. `docs/visual_upgrade/safe_additive.md`.
- **Only the mod's own particles, and far fewer:** every particle of the upgraded weapons and relics is now a custom particle (577 vanilla tokens in 86 tables moved); default rates are halved (`particles.upgradeDensity` 0.5), with caps per item and per player and a live cap, thinned by frame rate and distance, none for others' items beyond 16 blocks; particles shrink near the camera so a flame can no longer fill the view. `docs/visual_upgrade/upgrade_particles.md`.

### REMOVED (the owner asked)
- The custom Backpack (block, items, upgrades, screen, recipes) and its drop roll. The player-placed-block exemption, Luck loot and Luck coins stay. A world that held an old backpack loses it.
- The flat floating card picture of the Deck of Many Things (a test keeps it from coming back).

### REPLACED
- How the deck relics, the 7 shields, the daggers and katanas, and relic armour are drawn (old files stay on disk where possible; `visual.upgrade=false` brings the old look back for the visual changes).

### KEPT
- Every id, stat, act, passive, engraving, Better Combat file, saved data (except the removed backpack), the player-placed-block exemption, Time Magic.

### Honest notes
- Nothing has been run in the game and no voice has been listened to. Many numbers (particle caps, summon timing, shield display values written from memory of 1.21.1, ground-drop position, katana width) are first guesses.
- The duel disk does not retract, and the card summon does not follow an arm swing or a sneak.

## [1.109.0] — The 36 dark Djinn weapons upgraded

### NEW
- **Dark Djinn weapons (visual upgrade), all 36:** each keeps every part of its old model and gains the horns, wings, tail and halo of its Djinn, an affinity pack and a "dark rig" (grip bands, pommel thorns, an eye gem, a name plate with the Djinn's name engraved and lit, rune rings, a chain or thorn collar); a new 1024 px skin with a second lit glow map, six orbiting pieces of its own, a swing trail, seven ambient particle layers, and a reduced-detail model beyond 12 blocks. `docs/visual_upgrade/djinn_dark_weapons.md`.
- The last two effect files that used coloured vanilla dust (`UpgradeFxClient`, `UpgradeActFx`) now use the mod's own particles.

### REPLACED
- How the 36 dark Djinn weapons are drawn in hand, on the ground and in frames (old meshes and skins stay on disk; `visual.upgrade=false` brings them back).

### KEPT
- Every id, stat, act, engraving, Better Combat file, the 36 light weapons, the inventory icons, Time Magic.

### Honest notes
- Nothing has been run in the game. Measured proxies: 5.0x to 10.2x the quads (5.0x for every weapon at least), 9.4x to 29.5x the painted texels; the combined score is 6.7 to 10.7 and is not a measure of how it looks. Orbit sizes and the placement of the added parts (placed from a measured frame, not by hand) are untuned.
- The jar grows by about 75 MB of textures for this slice.

## [1.108.0] — Genesis Demon-Slayer upgraded, smaller textures, a config file clash fixed

### NEW
- **Genesis Demon-Slayer (visual upgrade):** a 4,296-quad blade and hilt with chipped slab, framed panel, fanged split, void holes with charred glowing rims, engraved lore text, a clover pommel, nine orbiting black-glass shards, hanging blade chips and five circling clover leaves; 2048 px skin with glow and vein maps; 16 ambient layers, 15 idle animations, a draw animation, a swing trail and a signature effect on all three acts. Black Meteorite still breaks the blade into four shards, Resonance still swells the clover, and the 1.6x growth of Black Divider is kept. Reduced-detail model beyond 12 blocks. `docs/visual_upgrade/demon_slayer.md`.
- **(this build)** Server-friendly rule and guard: CLAUDE.md rule 9 and `ServerSafetyTest` (no client-only classes in common code, no `Minecraft.getInstance()` outside `client/`); `ConfigFileNamesTest` (no two config files may share a name).

### FIXED
- **Two settings files shared one name:** the Genesis weapons' and the God weapons' visual-upgrade options were both registered as `nusmp/nusmp-visual-upgrade-client.toml` since 1.102.0. NeoForge keeps one config per file name, so this was a config conflict. The God weapons' options now use `nusmp/nusmp-visual-upgrade-god-client.toml` (their old values reset to the defaults once). This may be behind the "Cannot get config value before config is loaded" crash reported against Tensura No Index, but that is not confirmed.

### CHANGED
- **Smaller jar:** every texture was recompressed losslessly (10,587 of 10,738 PNGs, 323.6 MB to 275.5 MB, every pixel checked identical, including the colour under transparent pixels). `tools/optimize_pngs.py` repeats it.

### REPLACED
- How the Demon-Slayer is drawn in hand (the old model, skins, icon and world effect stay on disk; `visual.upgrade=false` brings them back).

### KEPT
- Every id, stat, act, passive, engraving, Better Combat file, saved data; Time Magic.

### Honest notes
- Nothing has been run in the game. The Demon-Slayer's combined proxy score is dominated by the texture term (a 64 px skin against 2048 px); with every ratio capped at 20 it is 16.1, so it does not honestly reach "20x".
- The dark Djinn weapons upgrade is still being built.

## [1.107.0] — Dungeon spec gaps: break what you place, Gorgon ban, poise and desperation, 7x7 clearance, themed music, weapon racks, Luck loot and backpacks, room lockdowns and ambushes

### NEW
- **Player-placed blocks can be broken (dungeon protection exemption):** torches, sleeping bags, crafting stations and backpacks a player sets down in the dungeon can be broken and picked up again; every generated block stays unbreakable. The positions are kept per dimension (capped, oldest dropped first) and synced to clients so the crack animation works. `docs/labyrinth/guard_exemption.md`.
- **Gorgon ban:** `iceandfire:gorgon` can never spawn in any dungeon dimension (natural, spawner, encounter director, saved chunks; operators' summons too unless allowed). Config list `spawn.blacklist` and tag `nusmp:dungeon/banned`. A floor-theme mob palette filter keeps factions to the themes they belong to.
- **Poise and desperation:** elites and squad captains have a poise bar and super armor during telegraphed attacks until it breaks (stagger); under 30% HP they enter a desperation phase (faster, ultimate unlocked, cue effects). Attacks now show their hit area on the ground and freeze their aim late in the wind-up. `docs/labyrinth/poise_desperation.md`.
- **One dungeon faction:** dungeon monsters no longer target or hurt each other (turf wars and faction wars are off by default; `foundry.poise.dungeonPassive=false` brings them back).
- **7x7 clearance:** every doorway, corridor, bend, bridge, seal and stair is cut to a 7x7 free passage for the Tensura giant races, after the piece is placed, behind `gen.clearance7` (default on; `/multiverse mega clearance`). Stairs are 7 high but not 7 wide (they need new stairwell templates). `docs/labyrinth/clearance7.md`.
- **Themed music engine:** the client crossfades between 25 original synthesised loops (10 theme families x explore/battle, plus boss, safe, hub, rift) by the floor's theme and what is happening; vanilla music is silenced while one plays; the music volume slider applies. Replace them with real tracks by shipping the same file names in a resource pack. `docs/audio/themed_music.md`.
- **Weapon racks:** a real block with a block-entity renderer (up to five items, no entity, no tick) replaces the dungeon's armour stands (flag `props.rackInsteadOfArmourStand`), with themed loot variants.
- **Rift shards and parallax:** floating, drifting, disintegrating reality shards around the space-time fractures and a two-layer masked parallax on the ordinary rift (not a true stencil).
- **Luck-scaled loot and backpacks:** loot counts follow a bell curve that rises with Luck and depth, Tensura coins also scale with Luck, chests and lucky kills hand out rolled armour, and there is a placeable, upgradable Backpack (27 to 63 slots, five tiers) that keeps its contents when picked up.
- **Room lockdowns and ambushes:** key challenge rooms seal with unbreakable barriers until their wave is dead (the escape rules still apply); a player who bypasses a room (leaving with live monsters, running through corridors, teleporting, escaping a lockdown) gets an ambush squad ahead. `/multiverse mega lockdown ...`. `docs/labyrinth/lockdown_ambush.md`.

### REPLACED
- The dungeon's armour stands (rack on by default, flag restores them); the old door, corridor and stair sizes (flag `gen.clearance7` restores them); turf wars and faction wars default to off; the Gorgon's entries in two dungeon mob tags (moved to the exclusion tag).

### KEPT
- Every id, stat, saved data, template, floor height, the saturating floor scaling, Time Magic.

### Honest notes
- Nothing has been run in the game; every new system has only pure-logic tests, type checks and CI self-tests. The numbers (poise, Luck curve, ambush heat, lockdown rooms) are first guesses and live in config or data files.
- Not done: exponential floor scaling (the saturating curve is deliberate), the nested skill checkboxes (removed at the owner's request), a true stencil rift, 7-wide stairs, real OST music.

## [1.106.0] — Worn God relics upgraded, the Rukh kept for Djinn and dungeons only, CI fixes for 1.105.0

### NEW
- **Worn God relics (visual upgrade), 24 items:** cloaks, crowns, armour and ornaments each have their own 3D worn model (about 5.5x the quads of the old ones), a painted skin with its own glow map, palette tint, ambient effect layers, idle animation groups, act visuals and a reduced-detail model. They share one library with the 1.104.0 charms and Genesis relics (one flag table, one draw path, one switch `visual.upgrade`, one lookup order). `docs/visual_upgrade/god_worn.md`, `docs/visual_upgrade/worn_merge.md`.
- **The particle conversion now covers the relics too:** the relic waves, the client relic effects and the rift pockets use the custom particles; the Rukh (magoi) stays only in the Djinn and dungeon code (`docs/rukh/exclusive_enforced` makes the test strict).

### FIXED
- 1.105.0 did not build: two source-scan tests found the old `END_ROD` particle left in the relic effect files. Converted.

### REPLACED
- How the 24 God worn relics are drawn (old models stay on disk; `visual.upgrade=false` gives the old look).

### KEPT
- Every id, stat, act, passive, engraving, saved data; Time Magic.

### Honest notes
- Nothing has been run in the game; the "5x" figures are measured proxies (quads, texels, layers, animation groups: ratios between 5.2x and 14.6x), not how it looks. Two helper files still use coloured dust (`UpgradeFxClient`, `UpgradeActFx`): follow-up.

## [1.105.0] — Boss damage fix, custom particles, Genesis weapons upgraded (carries the 1.104.0 content, whose build failed on a test)

### NEW
- **Fix: a hit no longer takes a slice of the boss's maximum health.** The balance law added about 40% of the target's max health on top of every hit (a 400 tooltip emptied a million-HP boss). The extra is now a tiny sliver (at most 2% of max health, none on bosses and none on hits above 20). Elsdocia and every other weapon now deal what the tooltip says plus that sliver. Pure class `DamageSliver` with tests.
- **Custom particles instead of the Rukh/vanilla ones:** 70 particle types in 21 groups (fire, ice, stars, motes, shards, runes ...), a theme table of 284 themes (all magic types, relic grades, elements and waves, skills, bosses, dungeon areas) and the `Fx` facade through the perf budgets. `/multiverse particles list|spawn|theme|status`. Client/server switch `particles.custom`. `docs/custom_particles.md`.
- **The Rukh (magoi) is now exclusive to Djinn users and the dungeons.** Everything else uses the new particles (`docs/rukh/exclusive.md`).
- **Genesis hand weapons upgraded (visual upgrade), 13 items:** Astralis, Blackrazor, Cardinal Halo Chakram, Fairy Glitter Gauntlets, Gae Bolg, Magic Emperor's Black Halberd, Primordial Hearth Blade, Starforged Aeon Bow, Starsplitter Hammer, Sword of the First Dawn, Void Origin Katana, Nekrathul's Pact Scythe and Elsdocia: 2500+ quad meshes with floating parts, 2048 px skins with glow and vein maps, a halo layer, 8 to 10 ambient effect layers, idle and draw animations, swing trails, a signature effect on every act, a reduced-detail mesh from 12 blocks, a looped sound id. `docs/visual_upgrade/genesis_weapons.md`.
- Everything from 1.104.0: the Lesser Summon as a real tiny Djinn, the second slice of God weapons and 27 charms and Genesis relics (see the 1.104.0 entry below).

### REPLACED
- How the 13 Genesis weapons are held (new meshes and skins while client `visual.upgrade` is on; the old files stay on disk). The old Rukh calls outside Djinn/dungeons now use the custom particles (`particles.custom=false` brings back the old ones).

### KEPT
- Every id, stat, act, passive, engraving, Better Combat file, saved data; the Genesis Demon-Slayer; Time Magic.

### Honest notes
- Nothing has been run in the game. For the Genesis weapons the measured proxy score is 4.0x to 18.6x (not 20x: the vertex cap bounds the mesh ratio); the visual impression is unverified. Not done yet: the Genesis Demon-Slayer, worn God relics (cloaks, crowns, armour), the dark Djinn weapons. The jar is larger because of the 2048 px skins.
- The soundboard sounds still wait for the domain `www.101soundboards.com` to be allowed or for the clips to be uploaded.

## [1.104.0] — Tiny Djinn for the Lesser Summon, God weapons (second slice), charms and Genesis relics upgraded

### NEW
- **The Lesser Summon is a real tiny Djinn.** A 0.45 block chibi figure of the bearer's own Djinn (all 36 Djinn, each with a light and a Dark texture, wisp tail instead of legs, its crown, mane or ornaments in miniature) hovers at the right shoulder (low and small in first person), with a poof entrance, idle float with blinks, a cast pose that points at the foe, a dash attack, a hop after a kill, a spiral exit into the owner, a name tag and a timer bar. The Djinn panel's circle shows its head. A small visual-only packet (`DjinnNet.Cue`) tells clients 16 ticks before the Lesser Summon's bolt lands who it strikes. Client option `djinn.tinyModel=false` brings the old bust back. `docs/tiny_djinn.md`.
- **God weapons, second slice (visual upgrade):** Staff of the Magi, Wizard King's Vow, Wand of the Wisdom King, Hammer of Thunderbolts, Gungnir, Kusanagi, Leviathan's Crown Trident, Calamity Wave Aegis, Hellblaze, Minotaur King's Labrys, Dragon Force Twin Fangs and Dawnpiercer Crossbow: new 1024 px skins (5.3x to 11x the painted detail) with engravings, lore parts (rings, shards, ravens, rune stones, magatama, kelp, flame tongues, twelve spectral axe heads...), orbiting parts, flowing energy veins, a halo shell, six ambient particle layers, swing trails, a signature effect on each act and a reduced-detail mesh from 12 blocks. `docs/visual_upgrade/god_melee_a.md`.
- **God charms and Genesis relics (visual upgrade), 27 items:** the Infinity-style stones, Deck, Warren's Key, Rose Petal, Administrator's Key, Archivist's Codex, Behelit Egg, Kamish's Fang, Moon-Tower Sigil, Orrery, Pocket Watch of Return, Serie's Grimoire, Vaultmaker's Pocketwatch (God) and the Holy Grail fragment, Philosopher's Stone, Prison Cube, Seal of the Sealed God, Sukuna's Fingers, the Infinity Gauntlet, Absolute Being's and Zahard's crowns and the Gate of Babylon crest (Genesis): each with its own hand model and worn model (God 512 px skins, Genesis 1024 px), glow map, star/nebula pass, 9 to 17 ambient layers following its lore, act effects, a draw animation and a reduced-detail model. `docs/visual_upgrade/charms_genesis_worn.md`.
- Visual upgrades share one switch: client `visual.upgrade` (default on); off gives the 1.101 look.

### REPLACED
- The translucent Djinn bust above the shoulder (visual only; kept behind `djinn.tinyModel=false`), and how the 12 Wave71 God weapons and 27 charms and Genesis relics are held and worn (old models kept on disk).

### KEPT
- Every id, stat, act, passive, engraving, Better Combat file, saved data; the Lesser Summon's bolt, price, duration and cooldown; Time Magic.

### Honest notes
- Nothing has been run in the game. "5x" and "20x" are measured proxies, not how it looks: for the 12 Wave71 God weapons the combined score rose 1.8x to 4.1x (the meshes were already large, so mesh detail grew 1.1x to 3.3x), and for the 27 charms and relics the score is dominated by the texture term (without it about 3 to 5x). The Genesis weapons, the worn God relics (cloaks, crowns, armour) and the dark Djinn weapons are still to come.

## [1.103.0] — Custom boss bars for the dungeon bosses

### NEW
- **36 custom boss bar styles** for the dungeon bosses, drawn by the mod (a generated frame atlas per style with emissive glow, a scrolling fill effect, a name plate with the boss's name and title, and an emblem): Holy, Evil, Undead, Fire, Ice, Storm, Void, Forest, Water, Blood, Clockwork, Mirror, Underworld, Qliphoth gate, Devil, Supreme Devil, Dragon, Angel, Archon, Lich, Fallen King, Plague, the pocket tomb mega-bosses, the arc bosses (Zogratis, Midnight Sun, Seven Sins, Spade Kingdom, Magic Knights, DanMachi, Lucius) and Goliath, Charybdis, the Warden, the Spirit King, Zagred and the God of Order. The 200 Decennial bosses resolve onto 22 of them by archetype, hall theme and creature.
- **What the bar shows:** a damage-lag ghost chip, phase notches with the phase number and name, a shield band, an invulnerable state (ice veil and chains, the title becomes Invulnerable), an enrage glow, the next lair action flashing with a countdown ring in its last 5 seconds, adds left, a healing wash, how many fighters, the boss's wind-up as a thin bar under the main bar, a low-HP pulse, an optional damage-per-second ticker, an entrance animation per style and a shatter or dissolve when the boss dies, plus a live portrait of the boss. Health is shown as a percentage (`bossbar.showHp` adds the numbers). Three or more bars at once are drawn compact.
- **Config and commands:** client `bossbar.custom` (off = the old animated bar), `scale`, `showPhaseMarkers`, `showHp`, `portrait`, `showDps`; `/multiverse bossbar styles|preview <style> [hp%] [phase]` (OP) and the client twin `/nusmp bossbar ...` to see any style without a boss. `docs/boss_bars.md`.

### REPLACED
- Nothing. The 1.25.0 animated bar stays as the fallback and as the look of other mods' and vanilla bars.

### KEPT
- All boss logic; vanilla and other mods' boss bars keep their look.

### Honest notes
- Nothing has been run in the game: the art was only seen in a software mock-up with a different font, so some ornaments may touch the title line, and the live portrait and the entrance/death animations have never run. Julius's bar and the Lucius channel bar are not tracked yet.

## [1.102.0] — White squares under magic circles fixed, Dungeon Map screen fixed, first God weapon visual upgrade

### NEW
- **The white / yellow SQUARE under magic circles and on spells is fixed.** Cause: the aura and prop effects (the Erza equip ring, the glow sprites on armour, 253 call sites through `AuraRender.additive`) were drawn with vanilla's `eyes` render type, which adds a texture's colour and ignores its alpha; it is made for textures that are black outside the shape. 251 of the 346 sprites the mod draws that way are painted the other way round (colour everywhere, alpha shapes the sprite), so every transparent texel lit up and the quad became a square. They are now drawn with an alpha-weighted additive type (`NURenderTypes.additiveAlpha`, chosen per texture by an audit; textures that are black under alpha keep the old type), every VFX batch sets its whole render state, and a missing or opaque ring/circle/glow texture is replaced by a generated soft disc. Config `vfx.safeBlend` (client) forces the safe path. Time Magic is untouched. `docs/vfx_square_bug.md`. The big pale polygons in the Dimension Slash screenshot look like vanilla clouds seen from below (not proven; try clouds off).
- **The Dungeon Map screen is crisp.** It drew the map first and then let the game blur the whole frame over it. It now draws the background once, then the map under a clip, with a title bar, a Close button, a wrapping legend and keys: C centres on you, F fits the floor, + and - zoom, Esc closes; pan and zoom are limited and keep their state when the window is resized. Every other screen of the mod was scanned for the same mistake: none had it. `docs/dungeon_map_gui_fix.md`.
- **God weapons, first slice (visual upgrade):** the eight pocket boss weapons (Aurliel's Seraph Halberd, Chronarch's Pendulum Sabre, Deepwatch Harpoon, Oriel's Starfall Staff, Reflected King's Mirrorblade, Rimeheart Greatblade, Sanguine Warden's Cleaver, Valkarin's Stormlance) and Paradox get new 1024 px skins with engravings and a separate vein glow, extra parts (filigree, crystals, rings, cogs, chains, ribbons), orbiting pieces, a breathing halo, swing ghosts, seven ambient particle layers, idle animations and a reduced-detail mesh for distance. Client option `visual.upgrade` (default on) brings the old look back. Measured against the baseline taken first (`docs/visual_upgrade/god_melee_b*.json`): painted texels 5.8x to 11.4x, glow passes 2 to 5, ambient layers 1 to 9, animations 1 to 7. The mesh quad count is only 1.3x to 2.9x because the old meshes were already big and the brief's own vertex cap would not allow more. `docs/visual_upgrade/god_melee_b.md`.

### REPLACED
- `AuraRender.additive` (was `RenderType.eyes`), the per-frame render state of `VfxVertexBuffer`, the draw order of the Dungeon Map screen.

### KEPT
- Every texture, effect and Time Magic as it was; the old weapon meshes and skins on disk; the Dungeon Map data and the `dungeon_map` GUI scale id.

### Honest notes
- Nothing has been run in the game. The square fix is a diagnosis from the screenshots, the code and a bit-for-bit comparison of the old and new vertex buffers; the performance pass is ruled out as the cause. The dark Djinn weapons (God grade) are not upgraded yet. The remaining God and Genesis items follow in later releases.

## [1.101.0] — Hidden dungeons fixed (one room, no switch), Djinn binding with Better Combat, relic damage locked behind attunement

### NEW
- **Hidden dungeons (rift pockets) work.** Cause found: the Dungeon Guard refused every block the pocket code turned into air, so doorways were never opened (every realm was ONE room: the arrival room), the bars and the treasury seal never lifted (NO SWITCH), and an expired rift stayed in the world. All pocket block writes now run inside the guard's internal span (a test keeps it so). The old realm has 5 rooms (a new **lever chamber** with a visible lever between two sea lanterns, a glowing sign and a sign over the bars), the 13 exclusive tombs have 14 to 21 rooms each with a seal **lever** in the key room (never behind the seal), a Sigil chest, signs at the seal, and a second exit rift in the treasury. The lever works at once when the master is dead, else after 120 s; the door opens by itself after 420 s so nobody is ever stuck. You are held at the tear with a progress percentage until the whole tomb is built; a watchdog repairs missing doorways. `/multiverse mega rift rooms|switch [open|tp|repair]` for testing. `docs/labyrinth/pocket_fix.md`.
- **Djinn binding works with Better Combat.** Cause found in Better Combat's source: it makes the OFF HAND look empty whenever a two-handed weapon is held (23 of the 46 vessel weapons are two-handed), so the Seal could not see the vessel. The Seal, the Dark Rukh Shard, Holy Water, the Unbinding Seal and the admin grant now read the raw inventory; new ways to bind: click the Seal onto a relic in the inventory (either way round), `/djinn bind [main|off|slot <n>] [djinn]`, and the Djinn key (J). Refusals now say why. 30 missing Better Combat files for 15 Djinn weapons added. `docs/djinn_bc_fix.md`.
- **Relic damage is locked behind attunement**: a relic that needs attunement deals about 20% of its power (melee and shots from relic bows and crossbows) to anyone it is not attuned to (`relics.unattunedPower`, `relics.attuneLock`); relics that need no attunement (Elsdocia), Djinn, Requip, hero weapons and loot gear are not affected; a tooltip line explains it and `/multiverse relic power [player]` shows the factor. `docs/relic_attune_lock.md`.

### REPLACED
- Unattuned relic swords no longer hit for full damage; an unattuned relic bow now draws at 20% instead of refusing.

### KEPT
- All pocket ids, saved pocket data, commands and loot tables; every Djinn rule, price and weapon file; the attunement ritual and the limit of three.

### Honest notes
- Nothing has been run in the game: the pocket, Djinn and relic fixes come from reading the code (and Better Combat 2.4.0's source) plus tests and the server smoke test. The off-hand Seal behind a two-handed main weapon stays impossible by Better Combat's design: use the other ways.

## [1.100.0] — Requip Magic abilities and the performance pass

### NEW
- **Requip Magic itself** (new modes 15 to 27 of Requip: The Knight, appended after Dismiss, so every saved mode keeps its index): a **Requip Armoury** (pocket dimension, 54 cells, its own window and key, capacity grows with mastery and EP), **six Loadouts** swapped in one press (the old set goes into the Armoury, never to the ground), **Requip: Blade**, **Barrage** (8 to 24 spectral swords, damage from the weapon's grade, boss-capped, allies never hit), **Strike** (throw and recall), **Partial Armour** (wear only chosen piece groups of an Erza armour), **seven finishers** (Dimension Cut, Circle Sword, Blumenblatt, Titania's Rampage, Dance of the Swords, Sea of Swords, Moonlight Cross) and the passives Instant-Change, Pocket Capacity, Weapon Affinity and Requip Reflex. `docs/requip_magic.md`.
- **Performance pass**: distance LOD, culling and a frame vertex budget for VFX; per-quad and per-cube allocations removed in the effect, weapon and geo renderers; cached locations and models in the aura, relic, Foundry and Abyssal renderers; effect-packet and particle budgets per tick; scan intervals as config; a probe (`/multiverse perf on|off|report`, client `/nusmp perf`) that shows which handler is slow. Defaults give the same result near the camera. Config: `nusmp/nusmp-performance-common.toml` and `nusmp/nusmp-performance-client.toml`. `docs/performance_1_99.md`.

### REPLACED
- The aura payload style field is now a VarInt (same single byte below 128) so the Partial Armour mask fits. Per-frame allocation chains in the renderers listed above (same output, checked bit for bit by tests).

### KEPT
- The 14 armours, their attacks, Dismiss, the six weapons, every saved mode index, the Time Magic VFX.

### Honest notes
- Nothing has been run in the game or profiled: every performance figure is a static estimate, and the LOD distances are reasoned defaults. The Requip Barrage swords are the mod's blade shape plus particles, not a 3D copy of the held weapon. The Spirit and Demon-Slayer renderers, the squad and rift code were not part of the performance pass (listed in the doc as a second pass).

## [1.99.0] — Dungeon overhaul: bosses and arenas, squads and loot, rift pockets, hunger ban, mob sounds, Mana Zone, armour policy, Erza remake, Great Spirits, player-model humanoids

### NEW
- **200 Decennial bosses** (100 Holy at levels 1..100, 100 Evil at -1..-100; one per 10 floors) with 2-4 phases and lair actions, and **36 thematic boss halls** (graveyard with breakable tombstones that spawn adds, ruined throne room with destructible pillars, cathedral, forge, frozen keep, ...). The Evil side follows the Tree of Qliphoth: seven gate halls, devils stationed across the bands, three Supreme Devils at levels -98 to -100. `docs/labyrinth/decennial_bosses.md`.
- **Squads of 5 to 8** in the Dungeon Master (tank, melee, flanker, ranged, support, leader) with `InterceptAttackGoal`, `FlankTargetGoal`, `SupportRetreatGoal`, formation and morale; `squads.enabled=false` brings the old spawning back. **Functional anime loot** by a global loot modifier: 30 buff foods and elixirs, 24 monster parts with recipes and anvil uses, 8 weapons, 8 armour pieces and 8 trinkets with pre-rolled stats, sold to the Hub merchant for Tensura coins. `docs/labyrinth/squads_and_loot.md`.
- **Mega-rare rifts and 13 exclusive pocket dungeons** (own biome look, 4-5 exclusive mobs, a mega-boss, inverted gravity rooms, mana-sealed treasury, collapse when the relic is taken), 26 relics and 13 boss weapons that drop only there, a new space-tear renderer, rarity tiers with a pity counter. `docs/labyrinth/rift_pockets.md`.
- **Admin `/dungeon` tree** (OP): `tp <floor>`, `skip`, `boss spawn <level>` / `boss kill`, `rift spawn <pocket|shortcut>`, `skill unlock`, `skill give_sp` (skill points were removed in 1.96.0: it adds mastery points and says so), `reset`, `debug wfc` / `debug info`. Merged into the player's existing `/dungeon`.
- **Mob sound engine**: 25 mob families x 8 cues = 200 sound events, 525 generated ogg files, `sounds.json` entries, subtitles; dungeon mobs no longer use vanilla zombie or skeleton voices (`tools/gen_mob_sounds.py`, `docs/audio/mob_audio.md`).
- **Mana Zone is late game** (2,000,000 EP, Senior 1st Class, mastery, 15 boss kills, dungeon floor 40 and an attunement inside a Grand Magic Zone). Mana Zone follows the canon: attacks from any point of the zone, sharper senses, pressurised protective spaces, footholds in mid air. **Grand Magic Zones are places**: five named regions (Seabed Temple, Witches' Forest, Ultime-Volcano, Gravito Rock Zone, Elysia) with chaotic gravity, currents, magma heat, storms. Optional True Magic page. `docs/mana/mana_zone_redesign.md`.
- **Erza Requip armours remade at Djinn quality**: all 14 armours as full sets of 19-22 pieces with glow maps (`docs/erza_armour_remake.md`). **Great Spirits**: Sylph is a tiny winged fairy, Undine a giant mermaid, Salamander gets a flame layer; **Spirit Dive** looks: Wind half and full dive, Saint Valkyrie Dress, Fire draconic arms, Earth (`docs/rebuild/great_spirits.md`).
- **Dungeon humanoids on the player model** (Foundry people, Living Armor, Warden, Guardian incl. D&D and Decennial bosses, Goliath, the named corpses) with 385 HD skins and appendages; `client.playermodel.dungeon=false` restores the old renderers. `docs/playermodel_phase2.md`.
- **Relic rendering diagnostics**: `/multiverse relic debug` names why a relic does not draw; relic packs of NPCs and Avatars now reach clients (`docs/relic_visuals/worn_render_2.md`).

### REPLACED
- **Casting no longer equips armour.** Armour belongs to explicit forms: of 105 magics only 11 have one (Spirit Dive for Flame, Water, Wind, Earth, Devil Union for Anti-Magic, Shadow; toggles for Lightning, Dark, Mercury, Corundum, Beast); the rest are visual effects only. `docs/rebuild/armour_policy.md`.
- **Hunger ban**: every hunger or exhaustion drain of this mod was removed or turned into a magicule cost (rests, gloom, traps, curses, relics, Djinn backlash); a test fails if one comes back. `docs/labyrinth/hunger_ban.md`.
- Mana Zone's early toggle buff, the "Grand Magic Zone = dense biome" reading, the Erza armour pieces (same ids), the Sylph and Undine looks in the renderer (old models stay on disk).

### KEPT
- Every page id, mode, armour id, entity id, save data and the Time Magic VFX; all old renderers behind their config flags.

### Honest notes
- Nothing has been run in the game; models and arenas were checked by software previews, tests and the server smoke test only. The wiki pages could not be reached: Mana Zone, Grand Magic Zone, Spirit Dive and Qliphoth follow the canon text the owner supplied. The Tensura ability-menu injection and skill points from the spec were not rebuilt (skill books teach Unique skills directly since 1.96.0). Rests recover HP and mana but not ability cooldowns yet. Requip Magic abilities and the performance pass follow in 1.100.0.

## [1.98.0] — 35 new Legend, God and Genesis weapons

### NEW
- **13 Legend, 12 God and 10 Genesis grade weapons** (`relics/wave/Wave71`), each a full relic with its own 3D mesh, skin, glow skin, 16x16 sprite, Better Combat file (melee), 2 acts (Legend) or 3 acts (God, Genesis), a passive and Tensura engravings; base damage from the grade table of 1.97.0, by weapon type.
  - Legend: Vorpal Sword, Holy Avenger, Luck Blade, Frostbrand, Dragon Slayer, Sunsword, Crimson Lion's Flame Lance, Silver Eagle's Galewing Bow, Starlight Whip, Fairy Heart Gauntlets, Tidebreaker Chakram, Noon Cleaver, Calamity Scythe.
  - God: Staff of the Magi, Hammer of Thunderbolts, Kusanagi the Grass-Cutter, Gungnir the Unerring, Leviathan's Crown Trident, Wizard King's Vow, Wand of the Wisdom King, Dragon Force Twin Fangs, Calamity Wave Aegis, Hellblaze the Demon Sin, Minotaur King's Labrys, Dawnpiercer Crossbow.
  - Genesis: Blackrazor, Gae Bolg Heartseeker, Starforged Aeon Bow, Primordial Hearth Blade, Void Origin Katana, Fairy Glitter Gauntlets, Cardinal Halo Chakram, Magic Emperor's Black Halberd, Starsplitter Hammer, Sword of the First Dawn.
  They drop by grade from the existing relic pools (vault tables, labyrinth pedestal, Crucible). `docs/new_weapons_197.md`.

### REPLACED / KEPT
- Nothing replaced; every older weapon is untouched.

### Honest notes
- Nothing has been run in the game; the models were previewed only in the software rasteriser and the 16x16 sprites are auto-rendered from the meshes. The dungeon humanoids on the player model are still not in a release.

## [1.97.0] — Elsdocia the Genesis sword, grade damage ranges, Celestial Spirit Magic and the Spirit King

### NEW
- **Elsdocia is a Genesis grade weapon with no attunement**: base damage 400, +25 for every new Grand Magic rank owner it is passed to, and it can never be passed back to its last owner. The engraving "Legacy of the Wizard Kings" now gives it one new magic ability per Black Clover magic type among its owners (shift-use cycles, use casts; the tooltip counts "N of 105 magics"). `/multiverse relic elsdocia reset|owner|lineage`. `docs/elsdocia_legacy.md`.
- **Celestial Spirit Magic** (`celestial`, left out of the 1.96.0 notes though it was in that jar): a Unique skill with 31 modes; 12 Gold Zodiac keys, 4 silver keys and the Spirit King's gate key as real 3D items (inventory, off hand or a new Curios slot); contract ritual; the 16 spirits; Star Dress forms; with all 12 gold keys the Celestial Gate lets you challenge the Spirit King in his own dimension, earn his recognition or summon him. `/multiverse celestial give|bind|reset|king|gate|info`. `docs/celestial_keys.md`.

### REPLACED
- **Weapon damage follows the grade table**, scaled by Tensura weapon type: normal 20-30, special 35-55, rare 60-85, unique 90-115, legend 130-175, god 190-240, Genesis 260-350 (`relics/GradeDamage`). Every relic, hero, Requip, Djinn and Black Clover weapon was moved into its grade's range; tier ascension and the aura bonus stay inside the effective grade's range. Grades assigned by the builder: Holy weapons Legend, Seven Star Unique, Vassal Rare, Requip Unique (Nakagami Legend), Djinn light Legend and dark God. `docs/grade_damage.md`.

### KEPT
- Hero form bonuses and Djinn bonds still stack on top of the new base; skill and boss damage are unchanged.

### Honest notes
- Nothing has been run in the game. The new legend, god and Genesis weapons and the dungeon-humanoid player models are not in this release.

## [1.96.0] — Erza's Requip: The Knight; skill books now teach Unique skills; the Skill Tree is removed

### NEW
- **Requip: The Knight** (Erza Scarlet, `requip`, `skill/ErzaRequipSkill`): a standalone Ultimate skill with 15 modes, 14 armours (Heart Kreuz, Heaven's Wheel, Flame, Lightning and Sea Empress, Black Wing, Clear Heart Clothing, Nakagami, Heaven's Wheel Grand Chariot, Adamantine, Purgatory, Flight Armor, Wind God, Fairy Armor) and Dismiss. Every swap and dismiss uses the Djinn full-equip animation (`EquipAnimation`): the old armour shatters, the new one forges in, with a flash and themed particles. Attribute buffs, resistances, flight on the winged armours, per-second upkeep, six 3D weapons with Tensura engravings. Learned from the book "Titania's Requip" (100,000 max EP, or 25,000 plus a mastered Unique skill); `/requip book|teach|set|dismiss`. `docs/erza_requip.md`.
- `/multiverse skillbook list|learn|forget|give|gold|shop`.

### REPLACED
- **Skill books** now teach a real Tensura UNIQUE skill directly (254 skills, `nusmp:line_<id>`); the book is consumed, refused if you already own the skill. The skill's modes are the line's arts, passives run while it is switched on, and mastery replaces SP. Dungeon loot, rift chests, the Black Market and the creative tab hand out these books. Old saves migrate at login (owned lines become unique skills; SP is dropped; Black Market gold kept).
- **The Skill Tree system is removed**: tree GUI, Arts bar, Passives panel, the nested Tensura panel, SP and its HUD, route nodes, `/multiverse tree`, keybinds, tree docs and tests. The 29 Fairy Tail books of the old system are removed (the new Fairy Tail skills of 1.95.0 and Requip stay). `docs/skillbooks_unique.md`, `docs/skilltree/REMOVED.md`.

### KEPT
- Old item and component ids (SP book etc.) and hidden legacy skill ids stay registered so old worlds load.

### Honest notes
- Nothing has been run in the game. Mastery progression and every balance number are first-pass. The celestial keys and Spirit King, Elsdocia, the grade damage ranges, new legend/god/Genesis weapons and the dungeon-humanoid player models are not in this release.

## [1.95.0] — Fairy Tail skills, GUI size options, worn relics on the player model

### NEW
- **Eight Fairy Tail skills** (`fairytail`): Fire Dragon Slayer (Unique, evolves to the Ultimate Fire Dragon King with Dragon Force, Lightning Flame Dragon Mode and Fire Dragon King's Mode), Ice-Make, Sky Dragon Slayer, Lightning Dragon Slayer, Iron Dragon Slayer, Crash and Water Magic. Spells are modes opened by mastery; ten forms wear a render-layer armour that forges in with the Djinn equip animation. One skill book teaches a skill directly (`/multiverse fairytail give|learn|list`; 12 percent pool in the dungeon relic vault). `docs/fairy_tail_skills.md`.
- **GUI size options** (`client/ui/GuiScale`): global and per-GUI scale for 19 screens and 10 HUD elements, a GUI Size screen (button in the status screen, key F8, Mods > Config), fit-to-window. Config `nusmp/nusmp-gui-client.toml`. `docs/gui_scale.md`.
- **Worn relics on the player model**: the player-model kit now draws relics on its humanoids; relic and slot pairs without a catalog entry fall back to the slot's default look; mod items worn in Curios with no model draw a floating charm. `docs/relic_worn_fix.md`.

### REPLACED
- Nothing.

### KEPT
- Everything else. The skill tree removal, Erza's Requip, celestial keys, Elsdocia, the grade damage ranges and the dungeon-humanoid player models are not in this release.

### Honest notes
- Nothing has been run in the game; balance numbers are first-pass guesses. The Curios slots necklace, back, belt, hands and charm must come from Curios itself.

## [1.94.0] — Dungeon overhaul: 29 new puzzles, encounters fixed, rifts fixed, the System names the floor, no more lock-ins, Create traps, true-to-D&D bosses, player-model humanoids with new hair, Anti-Magic on Aura

Owner brief: "remake all models to use the player model, fix the hair, fix direct encounters, way more types of puzzles, fix the abyssal bosses like the lich to look like a D&D lich, fix the hidden dungeon rifts, Create compatibility for the traps, the System should tell the floor's theme and mechanic, remove the random being locked in a room or add a way out, anti-magic should use aura". Per-part docs: `docs/labyrinth/puzzles_v2.md`, `encounters_fix.md`, `rifts_fix.md`, `system_floor_info.md`, `abyssal_bosses.md`, `docs/compat/create.md`, `docs/playermodel.md`, `docs/antimagic_aura.md`.

### NEW
- **29 new puzzle types** (`labyrinth/mega/puzzle`): plate sequences, mirror beams, Simon levers, memory tiles, lights-out, sliding tiles, riddles with clickable answers, water levels, pipes, a number lock, constellations, mimic chests, pendulums, sentries, escorts and more. Each is solvable by one player, deterministic from a seed, restores its room block for block, never seals anyone in (a lectern gives up, and every puzzle winds down by itself) and pays through the trial loot table. Chosen by theme, depth and road from `data/nusmp/mega/puzzles/weights.json`; two new gallery rooms. Admin: `/multiverse mega puzzle ...`.
- **The System names the floor** (`mega/system/FloorInfo`, `FloorCard`): on arrival it shows the floor number and direction, the theme (name, description, road, danger), the floor mechanics with how to beat them, the depth effect on monsters and the boss floor. Re-show with the period key, `/dungeon floor` or `/multiverse mega system floor`.
- **Ways out of every lock** (`mega/lock`): sealing mechanics and trial chambers show a release rune after a timeout and open on their own; boss arenas always show an exit rune; `/dungeon unstuck` takes a player or party to the last safe room; a flood-fill check in the generator guarantees every room reaches the stairs.
- **Create compatibility** (`compat/create`): with Create installed the dungeon gets six trap families (saw run, press, drill wall, treadmill, pour, sequence) with levers to disarm; no compile dependency, a wrong id falls back to a vanilla stand-in, Create contraptions are refused inside the dungeon. Config `nusmp/nusmp-labyrinth-create-compat-server.toml`.
- **22 true-to-D&D boss looks** for the Labyrinth Guardian (lich, Acererak, Vecna, Strahd, Zariel, Asmodeus, Orcus, Lich King, Solar, Demogorgon, Beholder, Elder Brain, Kraken, Tiamat, Bahamut, Dracolich, Tarrasque, Lolth, quasit, vrock, hezrou, balor), three phases each, humanoids as player-model skins with extras.
- **Player-model kit** (`client/playermodel`): story, arc, Zogratis, avatar and NPC humanoids now use the vanilla player model (slim/wide arms, armour layers, extras for horns, wings, crowns, props). **New hair system**: 23 styles, layered with a front fringe, swaying and bouncing with movement, hidden under helmets.
- Admin tools: `/multiverse mega dm why|force` (why no encounter fired), `/multiverse mega rift ...`.

### REPLACED
- Encounters: single-ring spawn search, one shared placement budget and straight-line hunting are replaced by a place ladder, per-monster budgets and room-by-room hunting; a pity timer makes quiet dark parties meet monsters.
- Hidden-dungeon rifts: 12 bugs fixed (exit loop, unguarded tick, barred vault, shortcut aiming at unbuilt floors and more).
- Anti-Magic abilities now cost Tensura Aura instead of the custom Anti-Magic Power bar; AMP stays as a harmless stat so saves keep working.
- Humanoid models: the old custom humanoid models and avatar hair layers are replaced by the player-model kit (old assets stay in the repo).

### KEPT
- Every existing puzzle, trial, seal and mechanic, the Floor Warden look for ordinary guardians, creature models, all older tests.

### Honest notes
- Nothing has been run in the game. Every Create block id is from memory of Create 6.x. The dungeon humanoids (living armor, floor warden, Goliath, the Foundry mobs) are converted in the next release.

## [1.93.0] — The magic rebuild (41 magics), the custom (merged) magic removed, 24 new Djinn, an animated Djinn panel, the vessel-overlay fix

Owner brief: "remove the custom magic, rebuild the magics (list), based on the Black Clover anime: custom summon models, models, render layer temp armor (the same equip animation the Djinn full equip has), vfx and mechanics; buff Djinn, add 24 custom Djinn, make the active Djinn GUI look different per Djinn and animated; fix the weapon-as-vessel bug". Per-magic detail, with its own NEW / REPLACED / KEPT table: `docs/attributes/<key>_rebuild.md`; shared brief: `docs/rebuild/magic_rebuild_brief.md`.

### NEW
- **Shared equip animation** (`client/aura/EquipAnimation`): the Djinn full-equip assembly (pieces anchored on their model part, staggered 0 to 12 ticks, flying in from their own side, fading and growing 85 to 100 percent over 8 ticks, shattering over the last 18) as one helper. Every rebuilt armour below uses it.
- **41 rebuilt magics**, each with: a real set of temporary-armour pieces (geo models with an emissive glow pass, slim-arm fit, first-person head hiding, level of detail), custom summon / construct models with animation (drawn through the prop system, no new entity types), three new VFX effects (`<NAME>_FX1..3`, or the family's own shapes) with generated sprites, canon-style mechanics through the balance law and the control gate, appended pages and self-tests:
  - Earth family: Sandstone, Rock, Red Ochre, Stone, Earth, Mineral (one armour kit, nine constructs, e.g. the Variable Hardness Prison cage).
  - Metal / body: Shakudo, Scale, Spike, Nail, Hair (golem, serpent, spike pillar, nail bolt, hair cocoon ...).
  - Nature: Tree, Vine, Plant, Poison Plant, Mud, Mucus (13 constructs).
  - Sound / soul: Song, Sound, Soul, Soul Corpse, Memory.
  - Air / weather: Smoke, Snow, Wing, Vortex, Air, Ash.
  - Space / force: Spatial, Gravity, Permeation, Mirror (the Real Doubles wear the glass garb too), Slash.
  - Elements: Water (Valkyrie Dress, Sea Dragon), Dark, Lightning (Raging Lightning, thunderbird), Flame (Crimson Lion, phoenix).
  - Transformation: Transmutation, Recombination (the Black Bull), Modification, Mercury (Silver Eagle).
- **24 new Djinn** (36 in all, appended after Vassago): Bael, Agares, Valefor, Barbatos, Gusion, Vepar, Shax, Buer, Andrealphus, Kimaris, Amdusias, Belial, Decarabia, Seere, Dantalion, Andromalius, Glasya-Labolas, Haagenti, Crocell, Furcas, Balam, Alloces, Camio, Murmur. Each has its own Half Equip special, Extreme Magic (five new shapes: rain, cone, quake, cross, implode), full-equip pieces (light and dark), seal, two weapons (light and dark twin, 48 new acts) with Tensura engravings, particles. `docs/djinn_roster_36.md`, `docs/djinn_roster_36_art.md`.
- **Animated active-Djinn panel** (`client/relics/djinn/gui`): themed per affinity and per Djinn (frame, palette, medallion built from the Djinn's look, phase reveal, full-equip state, summon intro), data-driven so every Djinn gets one. Config `nusmp/nusmp-djinn-gui-client.toml` (`style`, `anchor`). `docs/djinn_gui.md`.

### REPLACED
- The armour, effects and spell code of the 41 listed magics (the owner asked for the remake). Page ids, order and mastery bits are kept; new pages are appended after the family pages, which moves the universal pages (Devil Union, Summon Grimoire ...) up. The generic page texts in `en_us.json` were replaced by the fragments' texts.
- The merge generator ("custom magic": two attributes with no magic of their own used to be fused into one generated grimoire) is removed: two attributes now stay two separate grimoire skills. The 64 skill ids `nusmp:merged_00..63` stay registered as inert placeholders (old worlds load) and are forgotten at login.
- Djinn: the 12 existing Djinn are buffed (Half Equip share and cap up, effects about 1.5 times longer, Extreme Magic +1 to 2 reach and +12 to 15 percent damage, weapon acts stronger); the old bar of the active panel stays as the `CLASSIC` style.

### FIXED
- Djinn weapon over a weapon vessel: the Djinn weapon displaced the vessel to another slot, the Equip lost its vessel and ended. The weapon now overlays the vessel in place; the vessel is kept whole (enchantments, components) and comes back exactly on end, death, logout, dimension change and creative (`VesselOverlay`, `WeaponLoan`).

### KEPT
- Time Magic and its VFX, every other magic, all older Djinn art, the classic Djinn bar.

### Honest notes
- Nothing has been run in the game. The Black Clover wiki was unreachable for every builder, so canon comes from the repo's wiki copies and memory; only some spells are 1:1 canon and each doc says which. All visuals are checked only in the software previews, and the heavy armours (6000 to 12000 vertices with glow passes) may need trimming.

## [1.92.0] — Unique Skill Lines in Tensura's own Ability Selection menu

Owner brief (the two Gemini specs): the Skill Tree must live inside the base Tensura mod's "Ability Selection" menu, not only in a screen of its own. Details and the WHY of every choice: `docs/skilltree/tensura_menu.md`.

### NEW
- **Stand-in skills** (`skilltree/menu`): one inert Tensura UNIQUE skill per line (`nusmp:line_<id>`, 283 = 275 generated lines + 8 classic routes), registered at start-up (the ManasCore skill registry freezes then). A line the player owns is taught silently as its stand-in, and forgotten when the line is not owned (the server half of the fog of war), so the line appears in Tensura's own left-hand Unique list with its name and icon. The stand-in cannot activate, toggle, tick or be slotted, so it can never double-fire an art.
- **Nested panel** (`client/skilltree/Tensura*`): when a line's entry is selected in Tensura's Ability Selection screen a panel shows the line's arts, passives and stat bonuses nested under it, with an **Equip** button (the existing single-active-line rule), a Skill Tree button, and Tensura-style **checkboxes** for passives (ticked = "ON", empty = "OFF" tooltip) that send the existing toggle packet. Operators and creative players get an **ADMIN INSPECT** switch that lists all 283 lines; everybody else only sees lines they own.
- Placement is read at run time (Tensura's own frame and scroll-bar getters), never guessed pixels, with an escape hatch config: `nusmp/nusmp-tensura-menu-common.toml` (`enabled`, `panelPlacement`, `panelWidth`, `checkboxSkin`, `adminButton`). Self-test `tree.tensura_menu`, 41 new unit tests, 283 line icons.

### REPLACED
- Nothing. The own Skill Tree, Passives and Arts screens, the Codex button and inspect mode all stay.

### KEPT
- The route registry, the Hub economy, the cyclic dungeon, 3D skill books, rifts and loot modifiers from the same specs already existed and are untouched.

### Honest notes
- Nothing has been run in the game, and Tensura's bytecode was not available, only its API signatures. Everything visual is unverified: where the panel docks, how the checkbox looks in Tensura's art, that Tensura lists a learned stand-in Unique skill, that its lists are writable (if not, the integration disables itself and logs once), and what Tensura does with a Unique skill it did not register (limits, toasts, evolution lists). 283 extra registry entries mean server and client must run the same jar.

## [1.91.0] — Better drops the deeper (or higher) you go, bows held the way vanilla's are, the depth rule reaches Tensura's monsters

### NEW
- **Depth drops** (`labyrinth/mega/enc/DepthDrops`, `DepthDropRules`, `docs/labyrinth/depth.md`): the deeper or higher the floor (the same for both directions), the more a dungeon mob leaves. Four saturating curves of the floor's distance from the Hub: up to **+3 extra rolls** of the mob's own loot table (raw, with extra luck, so a deep monster leaves its whole drop list again, not only bigger stacks), up to **+100 % on every stack**, up to **+3 Luck** on those rolls and up to **x4 experience** (floor 10: 0.12 extra rolls and x1.09 xp; floor 200: 1.5 rolls, +33 % stacks, x2.2 xp; floor 1000: 2.5 rolls, +71 %, x3.3). Coins and equipment already scale with depth and are not changed. Config keys `drops`, `dropRollsMax`, `dropCountMax`, `dropLuckMax`, `xpMax`, `dropScale`; self-test `enc.depth_drops`; 9 unit tests.

### REPLACED
- **Bow placement** (24 bow meshes: the five relic and hero bows and their draw stages): the owner's screenshots showed the custom bows still turned the wrong way in first person. I measured the vanilla `bow.png` itself: its wood arc runs from the top right tip round the upper LEFT to the bottom left tip, its string lies on the lower right, the arrow flies up and to the left. 1.63.0 (angle 45) had the limbs right but the bow shooting backwards, and 1.84.0 (angle 135) turned the limbs a quarter turn off. The place angle is now **225** (and every bow mesh carries `orient manual`, because a downward place angle would otherwise be "corrected" by the runtime weapon normaliser, which turns a tip-down mesh over), which puts the limbs on the same diagonal as the sprite and the belly and arrow toward the upper left (`tools/relics/bow_vanilla.py`, `BowDisplayGuardTest`). The display transforms are the vanilla bow's, which is what the owner's new spec lists.

### FIXED
- The depth rule of 1.89.0 skipped most of the dungeon: it only touched mobs that are `Enemy`, but Tensura's monsters are tamable animals that the Dungeon Master marks. It now uses the economy's own test (`GearDrops.hostile`, `isBoss`, `isServant`, made public), so Tensura's monsters get the strength and the mind too.

### KEPT
- Everything else. The rest of the two new specs (Hub economy, cyclic dungeon, 3D skill books, passive toggles, rifts, loot modifiers) already exists; the Tensura Ability Selection menu integration is a separate piece (next release).

### Honest notes
- Nothing has been run in the game. The bow angle comes from the vanilla texture's pixels and the geometry of the mesh (limbs along y, belly and arrow along +x, checked on all six bow meshes and their draw stages), not from a screenshot of the result.

## [1.90.0] — FTB Chunks claims are refused in the dungeons

Owner brief: "players should not be able to claim chunks in the dungeons with FTB." Details: `docs/compat/maps.md` section 7.

### NEW
- **Claim block** (`compat/maps/FtbClaimBlock`, `ClaimBlockRules`): when FTB Chunks is installed, claiming and force-loading chunks is refused (in the map screen and in `/ftbchunks claim`, with the message "Claiming is not allowed in the dungeons") in every dimension of this mod: the Mega-Dungeon, the Hub, the Labyrinth, the arenas, the pocket realms. It uses FTB Chunks' own cancellable claim events, hooked by reflection (no compile-time dependency). Config `nusmp/nusmp-compat-maps-server.toml`: `blockFtbClaims` (true), `ftbClaimBlockedDimensions` (`nusmp:*`). `/multiverse compat maps` shows whether it is active.

### REPLACED
- Nothing. The operators' warning from 1.87.1/1.88.0 is kept and now shows only when the block could not be registered or is switched off.

### KEPT
- Unclaiming is never blocked (claims made before this update can still be removed). Everything else.

### Honest notes
- Nothing has been run with FTB Chunks installed. The event and method names were checked against the FTB Chunks and Architectury sources for 1.21.1, but the hook itself is only unit-tested for its decision; if it fails to register, the log says so and the old warning returns.

## [1.89.0] — The deeper (or higher) you go, the stronger and smarter the mobs get

Owner brief: "make it so the higher/lower you go in a dungeon the stronger and smarter the mobs will get." Full description: `docs/labyrinth/depth.md`.

### NEW
- **Depth rule** (`labyrinth/mega/enc/Depth*.java`): every hostile mob born or loaded in the Mega-Dungeon gets bonuses from the depth of its floor (the distance from the Hub, the same for Holy floors above and Abyssal floors below). **Stronger:** health up to +400 %, damage up to +250 %, speed up to +22 %, armour up to +12, knockback resistance up to +0.6, follow range up to +24 blocks, on a saturating curve (floor 10: +12 % health, floor 100: +99 %, floor 1000: +308 %). **Smarter:** a mind level 0 to 6 (depth 6, 16, 40, 100, 250, 500), each level teaching one behaviour: it keeps hunting where it last saw you, calls the monsters near it, flanks with its pack, falls back and recovers when badly hurt, closes down a target that kites it, and goes for the weakest player; a deeper mind also thinks more often.
- Config `nusmp/nusmp-labyrinth-mega-depth-server.toml` (`enabled`, `strength`, `smarts`, `strengthScale`, `shareForScaledMobs`, `mindFloors`), command `/multiverse mega dm depth [floor]`, self-test `enc.depth`, 13 unit tests.

### REPLACED
- Nothing.

### KEPT
- The Dungeon Master's threat scaling, the Mob Foundry's tier scaling and every boss's own scaling are untouched. Bosses, owned pets and summons, non-hostile animals and the Hub are not affected by the depth rule; mobs that already scale with the floor take half of the strength bonus (config) and the full mind.

### Honest notes
- Nothing has been run in the game. The numbers and the thresholds are my design; flanking and the close-down burst share the mob's navigation with its own attack goal and may look jittery on some mobs, and Tensura mobs that think with a brain may ignore a goal's steering for a pass.

## [1.88.0] — EliteTensuraAddon systems removed (at the owner's request)

The owner asked for everything built from the "EliteTensuraAddon" specification to be taken out. 1.85.0 and 1.87.1 never produced a release (their builds failed on tests), and 1.86.0 is the only published build that contained part of it.

### REMOVED
- **Races** (Lesser / Medium / High / Divine Saiyan, Primordial race, transformations), **records, titles and synergies**, **Nations and War**, the **Elite Forge** (stations, minigames, kits), the **21 elite skills and the evolution engine**, the **calamity and magicule world** (Gravebound Colossus, Lich Boss, Gaia Spike, Void Bolt, crystal blocks, ore conversion), and the **elite items** (Astral / Void / Fenrir / Runic weapons, Nightingale armour, potions, Potential Catalyst, Chronicle Book, Walpurgis Orb and Seal, crates and keys, 54 plushies).
- With them: their commands, key bindings, screens, config files (`nusmp-elite-<area>-server.toml`), lang keys, recipes, loot tables, models, textures, sounds, tests, generators and docs; the rows they added to the engraving tables, weapon class tables, sounds, worn-armour catalog, the global loot modifier list and the pickaxe tag; and the self-test prefixes from the CI smoke test. `EliteHooks` keeps only the coin wallet.
- Worlds that already contain the removed blocks, entities or items will lose them (unknown ids are dropped on load); player data written by the removed systems is ignored.

### KEPT
- The **Hub economy** (Tensura coins, Hub NPCs, quests, shop, Dungeon Map) and the **cyclic dungeon generation**: they came from the other specification, not the EliteTensuraAddon list.
- The **Canon Grimoire** remake and the **map-mod compatibility** (Xaero's waypoint sharing, FTB Chunks claim check, map colours and their guard test).
- Everything from 1.84.0 and earlier. The git history of 1.85.0 to 1.87.1 is the way back.

## [1.87.1] — Calamity bosses and the magicule world, elite items, crates and plushies, map-mod compatibility

Everything merged since 1.86.0. As with the rest of the EliteTensuraAddon inventory, the original source was not available: names are the inventory's, every number and rule is designed here and lives in config / data (docs: `docs/elite/world.md`, `docs/elite/items.md`, `docs/compat/maps.md`).

### NEW
- **Calamities, bosses and magicule** (`elite/world`): a per-chunk magicule density, five crystal blocks (small / medium / large bud, crystal cluster, Mother Rock) that grow with it, ore conversion, stronger "touched" mobs, and a calamity director (omen, rise, three phases, Calamity Core drop and ritual). Bosses: **Gravebound Colossus** and **Lich Boss** (with breakable phylacteries), plus Gaia Spike and Void Bolt entities. Public events `CalamityEvents`, `CalamityDamageEvent`, `CalamityKillEvent`. Commands `/multiverse elite magicule` and `/multiverse elite calamity`; config `nusmp/nusmp-elite-world-server.toml`.
- **Elite items** (`elite/items`): six weapons (Astral Edge, Void Edge, Fenrir Sword, Runic Swords Renewed / Ancient / Mythical, with techniques and engravings), the **Nightingale** armour set with its set bonus, Potential Catalyst, small / medium / large Health Potions, Chronicle Book, Walpurgis Orb and Seal, **Common / Rare / Elite crates** with keys (loot-only) and data-driven reward tables, and **54 plushies**. Config `nusmp/nusmp-elite-items-server.toml`.
- **Map-mod compatibility** (`compat/maps`): map colours checked for every block, a guard test for new blocks, waypoint sharing in Xaero's format (`/multiverse waypoint share|here|gate|return`), a check that warns ops when FTB Chunks can still claim the mod's dimensions, a minimap-avoidance helper for HUD layers, and `/multiverse compat maps`. Nothing imports or reflects a map mod.

### REPLACED
- Nothing. Two blocks that had no map colour (`arena_return_sigil`, `relic_forge`) and the two Nations blocks now have one; a vanilla map no longer looks through them.

### KEPT
- Everything in 1.86.0 and earlier. The Foundry lich mobs and the Lich Wand stay untouched; the new Lich Boss is a separate mob.

### Honest notes
- Nothing has been run in the game: boss balance, the crate opening animation, rune drag-and-drop, the waypoint chat line against a real Xaero's, the FTB Chunks config key names (from memory) and the sounds (synthesised, never listened to) are all unverified. The in-game self-tests `elite.world.*`, `elite.items.*` and `compat.maps` run in the CI smoke test.
- The four forge station blocks and the world / plush / crate blocks have computed ids, so the map-colour guard test cannot list them; their colours are set in code.

## [1.86.0] — Nations and wars, the Elite Forge, 21 elite skills with evolution, Canon Grimoire remake (also carries everything in 1.85.0, whose build was never released)

1.85.0 failed its build on one stale test (a records test asserted that `en_us.json` held no records text, which the lead had just merged), so it was never published. This release contains all of 1.85.0 below plus the next three EliteTensuraAddon pieces and the Canon Grimoire remake. As before, the original addon source was not available: names are the inventory's, every number and rule is invented and lives in config / data.

### NEW
- **Nations and War** (`elite/nations`, `docs/elite/nations.md`): found and level a nation, custom roles, treasury ledger (Tensura coins), perks, 58 contracts and bounties, reputation tiers, alliances and wars with phases, score and spoils, `/nation`, key N.
- **Elite Forge** (`elite/forge`, `docs/elite/forge.md`): four stations (Basic, Magisteel, Mythril, Dragonforge), four minigames (Hammer Timing, Magicule Flow, Rune Alignment, Temperature Forge), quality rolls Common to Mythical, engraving, specialisations, skill bonuses and per-player progress. Config `nusmp/nusmp-elite-forge-server.toml`.
- **Elite skills and evolution** (`elite/skills`, `docs/elite/skills.md`): 21 skills (Gravity Well, Kamehameha, Static Chain, Ancient Soul, Iron Resolve, Meditation, Runesmith's Insight, Scavenger, Kaioken, Mechanical Eye/Hands, Crocodile Skin, Hecate, Void Edge, Basilisk Skin, Beelzebuth, Gaia with Pillars and Vein Bloom, Hephaestus, Ouroboros, Rapheal, Void Sovereign) and an evolution engine with 12 triggers (EP gate, kills, ability mastered, forge quality and count, held titles, records, item consume, resets and more); `/nusmp eliteskills` for admins.
- **Canon Grimoire models** (`tools/canon`, `docs/canon/canon_grimoire.md`): all 30 boss and arc-character books are rebuilt as 44-cube 3D books (rounded covers and spine, page block, ribbon, corner caps, glowing medallion with a motif per book), with new first-person, third-person, ground and frame poses. The inventory icon stays the old sprite.

### REPLACED
- The registered `charter_grimoire_<id>` model and texture (30 books) are replaced by the 3D version; the visible name "Charter Grimoire" becomes **Canon Grimoire** (item names, messages, lore, quests, advancements). Command `/multiverse charter` still works, `canon` is added as an alias.

### KEPT
- The old book art stays as `charter_grimoire_<id>_v1.json` / `_v1.png`; all ids, class names, config keys and NBT keys keep the word "charter", so old worlds load. Everything in 1.85.0 below.

### Tests
- Three tests that said the shared lang file must not hold these keys now check that the merged text is present (records, skills, forge).

## [1.85.0] — Tensura-coin economy and Hub NPCs, no more dead-end mazes, Saiyan and Primordial races, records and titles

The first four pieces of the EliteTensuraAddon inventory and the Hub economy brief (plan: `docs/elite/plan.md`). The original addon source was not available: the names are the inventory's, every number and rule is designed here and listed in the docs.

### NEW
- **Hub economy** (`elite/hub`, `docs/elite/hub.md`): Tensura coins (bronze, silver, gold, stellar gold) are the dungeon's currency. Mobs, boss Guardians, chests and rift chests drop coins scaled by tier and floor; the Hub never pays. **Quest Giver and Merchant NPCs** stand in the Sanctuary (villager model, own skins); the **shop** (45 offers: gear, food, utility) charges coins only, stock per player per day; **73 quests** (daily, per road, hunts, deliveries; kill, clear floors, deliver, reach floor) with a HUD tracker ("12/50 Tier 1 Abyssal Kills") and a dialogue screen; the **Dungeon Map** item (3D rolled map, also in the shop) shows the rooms of the floor you stand on with fog of war.
- **Cyclic dungeon generation** (`labyrinth/mega/cyclic`, `docs/labyrinth/cyclic_wfc.md`): new sectors are grown with a loop-closing pass (open doorways of neighbouring rooms are joined, short hallways link near ones, leaves are trimmed) and a placement lookahead that prefers rooms whose doorways line up. Measured on the shipped templates: dead-end rooms **32.6% -> 6.1%**, rooms on a loop **34% -> 80%**, boss chain and stairs untouched. Config `nusmp/nusmp-labyrinth-mega-gen-server.toml` `[generation] cyclic` (on for new sectors only; sectors already generated keep the old generator forever).
- **Races** (`elite/races`): real Tensura races **Lesser, Medium, High and Divine Saiyan** (an evolution line with EP, kill, mastery, item rules) and the **Primordial** race (entered by a rite); transformation states (boosted, ascended, great ape at full moon, divine) as a state machine with a hotkey (`.`); `/multiverse elite race ...`.
- **Records, achievements and titles** (`elite/records`): **210 records** (20 condition types), **81 titles** with attribute/effect bonuses, **26 title synergies**, a mouse-driven Records screen (key `I` inside the Codex menus, button injected), toasts, `/records`. Other systems report to it through `RecordEvents`.

### REPLACED
- What the Mega-Dungeon pays: coins instead of Magic Stones (config `economy.currency = tensura_coins`, default). Magic Stone items, ids, saves and the old drop code are KEPT (`magic_stones` mode, `keepStoneDrops`).

### KEPT
- All old generation for existing sectors, the Black Market, the multiverse race buffs, the Tensura titles.

### Honest notes
- Nothing has been run in game. The shop, quest and map screens, the NPC spawn spots, the Saiyan evolution against Tensura's real race code, the hotkeys and the generated hallways are only type-checked and unit-tested; the in-game self-tests (`elite.hub`, `elite.races`, `elite.records`, `gen.cyclic`) run in the CI smoke test.
- Coin ratios bronze = silver/100 and stellar gold = 100 gold are my assumptions (only gold = 100 silver was in the mod). Tensura coin pouches are not counted.
- The 400 foundry mobs and the Guardian bypass the normal loot modifier, so coins for them come from death listeners; the skill-book loot modifier does not fire for them either (to be looked at).
- Counters for forge, war, Walpurgis and calamities in the records stay at 0 until those systems (not built yet) report to `RecordEvents`.

## [1.84.0] — Relics below Legend need no attunement, the Unbinding Seal, bows held the vanilla way

### NEW
- **Unbinding Seal** (`nusmp:unbinding_seal`, craftable: 2 amethyst shards, an ender pearl, a gold ingot and paper): hold it in one hand and an attuned relic in the other and use it; the relic is freed from its attunement (everything else on it, tier, sockets, engravings, charges, is untouched), the seal is used up (not in creative). 3D tablet model with its own display transforms.

### CHANGED
- **Normal, Special, Rare and Unique relics no longer need attunement** (your request: "normal-unique relics don't require attunements"). Only Legend, God and Genesis relics still do (`AttuneRules.REQUIRED_FROM`). The relic definitions are untouched; tooltips and the "needs attunement" prompts follow automatically, and the three-attuned-relics limit now counts only Legend and above.
- **Bows face the way a vanilla bow faces** (your report: "bows are still facing the wrong way"): the six mesh bows (Divine Mercy, The Dragon's Spirit, The Reaver, Embrasure, Legendary Bow and its curse form, all draw stages) were placed with their limbs along the sprite's main diagonal, so the belly pointed down-right and the bow lay across the hand. A vanilla bow shoots along the main diagonal like a sword points, its limbs lie on the other diagonal and its belly faces up-right; the meshes are now placed at 135 degrees (was 45) about the same middle. `tools/relics/bow_vanilla.py` and `BowDisplayGuardTest` carry the new angle.

### FIXED
- 1.83.0 (the System points and mouse window) never got its own release: its build failed on `ScreenBlurGuardTest` because the two new System screens called `renderBackground` inside `render` (the vanilla blur trap of 1.15.0). They now draw a plain dim themselves. Everything of 1.83.0 is in this release.

### KEPT
- All attunement data on existing relics, the five-second ritual for Legend and above, the sprite bows (they already used vanilla's model), all display blocks and sizes of 1.72.0.

### Honest notes
- The bow fix is derived from vanilla's bow geometry and the renderer's pose maths, not seen in game: if a bow still looks wrong, tell me which view (first or third person) and which way it faces.

## [1.83.0] — The System: you choose where each stat point goes; move and resize the window with the mouse

Your requests: "allow player to pick where each skill point for the dungeons solo leveling system go, allow them to move it around with mouse not key they should also be able to change the size of it as well" and "remove the key moving for the system only keep the toggle to turn on or off to move it".

### NEW
- **Free stat points.** A cleared floor quest now pays into a pool of free points (server config `system.pointMode = choose`, the default) and YOU decide where each point goes. A server-validated allocate request moves points from the pool into STR / AGI / VIT / INT / SENSE (cap per stat as before), the bonuses apply at once. `/multiverse mega system free give|take`.
- **Stat screen** (key `I`, or the MOVE WINDOW button): five rows with points, a bar, and what one more point really does (from the stat table); buttons +1 (shift-click 5), +5, MAX per stat, mouse wheel over a row to add or take back a point, RESET (config `system.allowRespec`, default on), tooltips. A "+N PTS" badge appears on the System window while points are waiting.
- **Mouse move and resize** (edit toggle key `U`): drag the window anywhere with the left mouse button (it snaps to the nearest of nine anchors and keeps its place across resolution and GUI-scale changes), drag a corner handle or use the wheel to resize (0.5x to 2.5x), RESET, DONE.

### REPLACED
- Moving the System window with the keyboard is **removed** (the arrow, Home and End keys, the key-edit mode and the one-time message that explained them). Only the on/off toggle for the mouse edit screen (`U`) and the window toggle (`Y`) remain.

### KEPT
- `pointMode = random` is the old behaviour (a point goes to a random stat). All old saves load (the free pool starts at 0); config keys `anchor`, `offsetX`, `offsetY`, `scale` keep their meaning (scale now goes to 2.5).

### Honest notes
- Nothing has been run in game: the two screens, the drag and wheel handling and the new payloads are only type-checked and unit-tested; the in-game self-test `system.points` runs in CI.
- Clicking the HUD window itself is not possible (the cursor is captured while it is drawn): use the stat screen key.

## [1.82.0] — 275 Unique Skill Lines, 3D skill books, passive toggles, tree backgrounds, fog of war

The owner's brief ("275+ unique skill lines, 3D books, Tensura-style passive toggles, thematic tree backgrounds, visibility lock, one active line") is an extension of the 1.62.0 Skill Tree engine; the dungeon half of the same brief (rifts, waypoint, WFC rooms, tier mobs, the D&D boss, the Mana Core) already existed (see `docs/skilltree/lines.md`).

### NEW
- **275 new skill lines in 11 franchises, 25 each** (The Exiled Heavy Knight, Tensura, Black Clover, Magi, Solo Leveling, DanMachi, Fairy Tail, TBATE, Tower of God, The God of High School, Omniscient Reader's Viewpoint), each of 19 to 24 nodes in a branching tree: 2 stances, 3 to 4 stat nodes, 6 to 8 active arts, 6 to 8 passives and 2 finishers. With the 8 hand-built routes that is **283 lines**. Written from `tools/lines/rows/<franchise>.py` by `tools/lines/gen_lines.py` (validated: kinds, ranges, icons are real 1.21.1 items, art-order variety).
- **Effect runtime** (`skilltree/line/`): one executor for each of 26 active kinds, 25 passive kinds, the stance and attribute nodes (`tools/lines/catalog.py`); a line is data, no per-node Java. Arts are cast from an **Arts bar** (keys `[` `]` `\`), cooldown and magicule cost per node; the single-equipped-line rule applies.
- **Tensura-style Passive Toggle panel** (key `;`, a button next to the Skill Tree button in the Black Clover menu): every bought passive or attribute node adds a switch (default ON), scrollable, stored in the player's skill-tree data; passives run only if the line is equipped AND the switch is on.
- **Visibility lock**: a player sees only the lines they own; operators (`hasPermissions(2)`) and creative players get an **ADMIN INSPECT MODE** toggle that lists every line (read-only for unowned ones, re-checked on the server).
- **283 thematic tree backgrounds** (15 themes: magma, void, stellar, forest, ocean, storm, ruin, blood, holy, frost, tower, city, dream, sand, iron; `tools/lines/gen_backgrounds.py`).
- **3D Skill Book** (`models/item/skill_book_3d.json`: boards, spine, pages, ribbon, corner caps, clasp; full display transforms), one cover per franchise (11), tinted by the line's colour. Lines the client does not know show their name and colour from `assets/nusmp/skill_books.json`.
- **Book loot**: books of any line from Abyssal mobs (existing modifier), Decennial Guardians (existing) and the new secret rift vault chests (`nusmp:rift_books`), cached weight table (no list per drop), pity rule (the next book is a line you do not own yet).
- Schema fields `franchise`, `gui_background`, `book_texture`, `background_theme`, node `type`/`kind`/`params`; routes also load from `data/<ns>/unique_skills/`.

### REPLACED
- The registered `skill_book.json` model is now a `separate_transforms` wrapper (3D in hand and on the ground); the old 2D model is kept as `skill_book_2d.json` and is still the inventory icon.
- Server route limit: 1024 routes / 64 MB (was 64); the client receives only the lines it owns plus name cards.

### KEPT
- Every old route (Fire/Lightning/Sky Dragon Slayer, Ice-Make, the four Heavy Knight routes), the old book item and sprite, the Black Market, SP, and all saved unlocks.

### Honest notes
- Nothing has been run in game. The Arts bar, the toggle panel, the 3D book transforms and the `separate_transforms` loader are only type-checked and unit-tested.
- The 275 lines share about 50 effect kinds; what differs is names, numbers, enums, stances and combinations, not hand-coded mechanics. There is no summon, burn or freeze kind yet.
- The Exiled Heavy Knight lines are game-system archetypes invented in the spirit of the story, not canon skill names; some TBATE, Tower of God and God of High School lines are invented.
- All book and tree art is generated; the display angles of the book are my own reading of the pose maths.

## [1.81.0] — Smoldering Fang of Insanity is its own skill route (not the Fire Dragon Slayer's)

### NEW
- **Route `nusmp:smoldering_fang_of_insanity`**, the fourth route of The Exiled Heavy Knight (next to Oath of the Heavy Armor, Basic Swordsmanship and Lady Luck), with its own book (*Smoldering Fang of Insanity*), class and six nodes: **Ember Bite**, **Rabid Fangs** (passive: harder blows at low health), **Ash Skin** (passive: foes that strike you wither), **Fit of Insanity** (Strength and Speed, but you take more damage), **Howl of Ruin** (weaken, slow and shove back a crowd) and the Secret Art **Fang of Insanity** (leap and a huge withering bite that heals you). Four new skills (`hk_ember_bite`, `hk_insanity`, `hk_howl_of_ruin`, `hk_fang_of_insanity`), two passives, lang, tests (`HkRouteFilesTest` now checks that the Fang is not the Fire Dragon Slayer's), docs `docs/skilltree/hk_smoldering_fang.md`.
- Like the other Heavy Knight routes it works only while it is the equipped route.

### REPLACED
- The Fire Dragon Slayer's book is now called *Heart of the Fire Dragon* (it carried the Fang's name before). The Black Market's flagship line (`fang_of_smoldering_insanity`, the dearest book) now sells the Fang route's book.

### KEPT
- The Fire Dragon Slayer route (all seven techniques), the other routes, and every saved unlock.

### Honest notes
- The names are from my own knowledge of the work and the numbers are a first guess; not run in game.

## [1.80.0] — The Mob Foundry: 400 custom dungeon mobs, 200 per road, all on player-rig models

### NEW (nothing existed before: the 400 custom mobs had not been built)
- **400 mobs: 200 Holy (ascension) and 200 Abyssal (descent), 40 per tier on each road** (`tools/foundry/rows/*.txt`, one line per mob: name, faction, build, palette, source, look, archetype, 2 to 3 abilities). Every one is an art-kit character on the player rig (the Old Witch standard), with creature parts (horns, wings, tails, halos) for non-humans, its own palette and glow texture.
- **One entity type `nusmp:foundry_mob`** whose identity is a synced string; 10 archetypes with six style goals (melee, hit-and-run, ranged, support, charge, air); 53 abilities over 25 kinds as data (only Light/Dark Rukh particles); scaling by tier and floor; summoner minions that drop nothing; faction extras on drops (Magic Stones and gear through the standard listeners); a faction turf-war goal.
- **Dungeon integration:** each monster of an encounter becomes, at the configured weight (default 60 %), a foundry mob of the floor's tier and the sector's road; the room's requested faction is 4x as likely. The old tables still supply the other 40 %.
- **Variety guard** (`tools/foundry/guard.py`, `test_guard.py`): fails on any duplicate name, id, look signature or palette, any two mobs that differ in fewer than 3 of 16 structure groups (closest pair of 79,800 differs in 3), a tier that is not exactly 40 per road, or a source above 8 %.
- **Sources:** 194 different (45 anime and game series, largest Berserk at 4 %, plus 149 D&D monsters and classes counted each as its own source; read as one D&D family it is 178 mobs, 44 %, so say if you want that balance changed).
- Config `nusmp/nusmp-labyrinth-mega-foundry-server.toml`; command `/multiverse mega foundry list|spawn|count|verify`; five self-tests (`foundry.*`, now required by the CI smoke test); lang fragment merged; docs `docs/labyrinth/foundry.md` and `foundry_report.txt`.
- Size: 4.6 MB deflated in the jar (17.4 MB uncompressed); clips are shared by 107 animation classes.

### KEPT
- Every existing mob, table and renderer. The mechanics library (1.79.0) can now use foundry variants in `mechanic_groups.json`.

### Honest notes
- Not run in game: AI and ability feel (cast timing, charge, hover), the real 60 % spawn mix and the live renderer. Tiers use the repo's `DndRules.tierOf` (five tiers of 200 floors), not "20 levels".
- A plain `/summon nusmp:foundry_mob` becomes a random roster mob on its first tick.

## [1.79.0] — 1000 dungeon mechanics from 48 anime and D&D sources

### NEW (everything; nothing replaced)
- **1000 data-defined dungeon mechanics** (`data/nusmp/mega/mechanics/*.json`, generated by `tools/mechanics/gen_mechanics.py` from 159 hand-written base designs, each with 5 to 6 variants changing element, trigger or counter): 125 each of floor, puzzle, hazard, combat, risk, boss, travel and party mechanics.
- **48 sources, none above 8 %:** 40 anime (Black Clover, Fairy Tail, Tensura, Tower of God, Hunter x Hunter, Naruto, Solo Leveling, Made in Abyss, SAO, Frieren, Fate, Overlord, Re:Zero, Berserk, Attack on Titan, Magi, Dungeon Meshi, JJK, KonoSuba, Dragon Ball, DanMachi and more) and 8 D&D books (DMG, Monster Manual, PHB, Tomb of Horrors, Xanathar's, Ravenloft, Planescape, Out of the Abyss).
- **Engine:** 80 effect primitives, 18 triggers, 19 counters, a seeded Director (threat budget `8 + 4*tier`, 4 per floor, 1 per room, conflict table, theme and road weights), never in safe rooms, the Hub or rift pockets. All block changes are journalled and restored (also after a crash). Reward chests only open for the party that beat the counter. Only Light/Dark Rukh particles.
- **Config** `nusmp/nusmp-labyrinth-mega-mechanics-server.toml` (`enabled`, `perFloor`, `perRoom`, `difficulty`, eight category switches, `blacklist`). **Command** `/multiverse mega mechanic list|info|apply|clear|reset|count|verify`. 3055 lang keys. Docs `docs/labyrinth/mechanics.md`.
- Tests: 28 JUnit tests plus 7 in-game self-tests (`mech.*`), which the CI smoke test now requires.

### KEPT
- Traps, riddle rooms, room kinds, Dungeon Master, safe zones, rifts and Guardians untouched. With `[mechanics] enabled=false` the dungeon is as before.

### Honest notes
- The engine has never run in game; primitive timings, platform riders and water numbers are balance guesses. The first real run is the CI smoke test.
- The foundry mob names in `mechanic_groups.json` are placeholders until the 400-mob foundry lands.

## [1.78.0] — The mobs are remodelled on the player rig (27 mob ids, 33 characters, 42 models)

### REPLACED (new look only; entity ids, stats, AI and hitboxes unchanged)
- Zogratis four (Dante, Vanica, Zenon, Lucius, each with a second form; Lucius's divine form has three pairs of wings; the clone wears Lucius), dark disciples (four devil skins), Devil Avatar, God of Order, Goliath, Charybdis Spawn, Floor Warden and Labyrinth Guardian, Living Armor, Tower Wizard, Zagred's legacy (phase 4 with the trident), Grimoire Daemons (4 tiers), Painted constructs (hound, knight, giant), Cotton sheep/cook/cloud, Rouge (sitting pose; the head-cat is the kit Rouge), Blood Beast, Dungeon Direwolf, Basilisk, Dungeon Slime, the Spirit Lords (salamander, undine, sylph, gnome, black devil).
- Creatures became anthropomorphic characters on the Old Witch quality rig (wolf-man, serpent-folk, slime child, dragonfolk, sea titan, cloud-face on a wool heap).
- New renderers in `client/remodel/` (`RemodelTable`, `KitMobRenderer`, `KitBossRenderer`, `KitCloudRenderer`, `KitZagredRenderer` keeps the aura shader); one line in `NUSMP.java` registers them last so they win. Docs: `docs/arc/remodel.md`.

### NEW
- The Spirit Lord companion is now a full body (was an orb), the wind spirit lord has a body (its renderer drew nothing), and a black devil spirit.

### KEPT
- All old models, textures, generators and renderer classes stay on disk (delete a row from `RemodelTable.ENTRIES` to get a mob's old look back). `mirror_double` and `player_avatar` stay as they are (they should look like the player).

### Honest notes
- Not run in game: the scale against each hitbox, light on dark models, and the "last registered renderer wins" assumption. Dropped for now: Goliath's per-move clips, Undine/Sylph overlays, equipment on Living Armor, painted-beast genome heads. The cotton cloud is bigger than its hitbox, so riders sink in a little.
- About 13 MB uncompressed (1.9 MB deflated) of new models and animations.

## [1.77.0] — The skills are rebuilt: 38 skills, real mechanics, distinct Ultimates, unique icons, chanted spells

### REPLACED (old versions of the same skills; ids, saves and config keys kept)
- **Every custom skill class** (25 Uniques/Extras, 10 Ultimate evolutions, 3 standalone Ultimates) rewritten on shared bases (`NUSkill`, `SkillTargets`, `SkillDamage`, `SkillZones`, `Summons`, `SkillEvents`) plus 14 Minecraft-free rule classes in `skill/rules/`.
- **Ultimates are now different skills, not flagged copies:** Lord of Summons (double cap, stronger cards, Legion and Wraith modes), Goddess of Faith (Blessing, Miracle), Hero's Argonaut (ten bells, Hero's Beam), Hell Conqueror (life steal, hellfire aura, berserk), Immortal Will (rises at full health, shockwave, Rally), Adolla Burst (Light Speed plus explosion mode), Gold Experience Requiem (Life Burst), Black Wings (full reflection, no fall damage, glide); All Fiction and Limitless rebuilt with their mode sets.
- **The five DanMachi spells are chanted** (hold the key, a line every 14 ticks, 6 when mastered, release early = broken chant, free). Blizzard, flame pillars and gravity linger through a zone scheduler. This is a play change from the old instant cast.
- **Targeting and balance:** area effects hit only foes (not pets, villagers or other players' summons); heals and buffs reach players and the caster's creatures; damage, hard control and healing go through `BalanceLaw` (EP scaling, PvP hit cap).
- **Summons:** capped, tracked by UUID, timed, steered, never auto-target players, removed when the owner dies or leaves.
- The Visionary's meteor no longer uses `level.explode` (no vanilla particles or fire); damage and sound stay.

### NEW
- **38 unique 32x32 skill icons** (`textures/skill/<id>.png`, `tools/skills/gen_skill_icons.py`), 197 lang keys (98 new, 36 descriptions changed), `docs/skills/rebuild.md`, tests (`skill/rules/*Test`, `SkillAssetsTest`).

### KEPT
- All registry ids, the Unique to Ultimate evolution table, saved data (`Faith`, Infinity switch, `H0..H4`, `Paid`, summon tags), config keys, Time Magic and Grimoire files untouched.

### Honest notes
- Written against API stubs, not run in game: summon steering, Vex summons, Black Wings deflection, zone effects and the chosen VFX shapes need an in-game look. A few icons (Hero's Argonaut, Book Maker's screw) are simple at 32 px.
- The summon ledger is in memory: after a restart it refills from entities near the owner.

## [1.76.0] — 102 more relics: the 300 are done (KonoSuba, The Eminence in Shadow, Tower of God, Fullmetal Alchemist and Berserk, Sword Art Online and Log Horizon)

### NEW
- **102 relics in five more series** (waves 42 to 46): KonoSuba (19), The Eminence in Shadow (19), Tower of God (18), Fullmetal Alchemist and Berserk (19), Sword Art Online and Log Horizon (27). Each has its own sprite, palette and worn ornament.
- **Total of the relic request: 298 new relics** in 16 waves (Re:Zero, Made in Abyss, Tomb Raider King, Jujutsu Kaisen, Fate, the rifts, Overlord, Frieren, Delicious in Dungeon, Solo Leveling, Mushoku Tensei and these), all different in sprite, palette and worn look (`RelicUniqueLooksTest`), all passing through the God of Order's ledger from Unique up, and findable in the hidden treasure rooms up to Rare (1.75.0).
- The names are inspired by the works from my own knowledge of them (I could not look the items up); the rules text is the mod's own. No weapons or consumables yet (they need meshes and hand models).

### KEPT
- Everything older.

## [1.75.0] — Relics can be found in the hidden rooms of ordinary floors

Your request: "relics can also be found in hidden rooms in regular floors, not just dungeons". I read it as: the Mega-Dungeon's ordinary (non-boss) floors, whose hidden rooms are the treasure rooms. If you meant something else (new secret-door rooms), say so.

### NEW
- The 15 treasure rooms of the Mega-Dungeon (three closets and twelve themed nooks and vaults) now roll the new loot table `nusmp:chests/hidden_cache`: the old trial loot plus a **30% chance per chest of one relic of Normal to Rare grade** (any of the 196+ generated relics and the older ones of those grades, through the God of Order's ledger so none is duplicated).
- Rule kept: relics of **Unique and above stay the Crucible's alone** inside the Mega-Dungeon (one per region); a cache never rolls above Rare (`RelicExclusivity.allowsWildRoll(inMega, maxGrade)`), and Mimics still drop no relic there.
- Guards: `RelicCacheTemplatesTest` (every treasure chest rolls the cache; the table's grades stay at Rare or lower), `RelicExclusivityMegaTest` (the grade rule), `tools/labyrinth/retarget_treasure_loot.py --check`. Docs: `docs/labyrinth/hidden_caches.md`.

### KEPT
- The old loot table, all room templates and the Crucible unchanged.

## [1.74.0] — Crash fix, and 98 more relics (Overlord, Frieren, Delicious in Dungeon, Solo Leveling, Mushoku Tensei)

### FIXED
- **Server crash (your crash report: `ConcurrentModificationException` in `ExpansionTrigger.onServerTick`).** Cause: the once-a-second sweep that starts a waiting expansion looped over the live list of sectors while `requestPending` queued the next sector, which adds to that same list. Fix: it loops over a copy. I checked the other loops over the sector list: they only read.

### NEW
- **98 relics in five series**, each with its own sprite, palette and worn ornament (guarded by `RelicUniqueLooksTest`, now covering waves 31 to 80): Overlord (20, wave 37), Frieren (19, wave 38), Delicious in Dungeon (19, wave 39), Solo Leveling (20, wave 40), Mushoku Tensei (20, wave 41). With waves 31 to 36 that is 196 generated relics so far; about 100 more to reach the ~300 you asked for. Names are inspired by the works from my own knowledge of them; the rules text is the mod's own. The relic wave loader now reads waves up to 80.
- No weapons or consumables in this batch (those need their own meshes and hand models).

### KEPT
- Everything older. Not done yet from the relic request: hidden relic rooms in ordinary floors.

## [1.73.0] — Dimensional rifts, hidden pocket realms and the last-location waypoint

Your new brief (Rift Type A and B, the Return Portal and the Last Location Waypoint). **All of it is NEW: nothing like it existed, so nothing was replaced.** I cannot run the game here: the rules are unit-tested and the real-game paths have self-tests that the CI smoke test runs, but the look of the rift in particular has not been seen by me, so tell me what you see.

### NEW
- **The rift** (`nusmp:dimensional_rift`, no item): a vertical tear drawn by a block entity renderer: a window onto another place (End star field / the mod's crimson void / End gateway field), a bright rim and jagged electrical arcs that re-roll every 3 ticks, a soft glow, Light/Dark Rukh aura particles; opens, holds, gutters, closes.
- **Type B, shortcut rifts:** jump 3 to 5 floors on, never past a boss floor's seal; a rift whose destination is not built yet is dim and has the floors built for it.
- **Type A, pocket rifts:** an instanced hidden realm (a cell of a far field of the Mega-Dungeon's dimension; a second dimension per rift cannot be made at run time) with either a secret boss or a puzzle vault, a vault of three chests with the dungeon's loot tables (the rare loot), a collapse timer and a clean-up. Whoever enters the same rift shares it.
- **The waypoint** (your `PlayerDungeonWaypoint`; dimension, level, floor, position, rotation) kept in the player's persistent data (NeoForge 1.21 has no capability for this), sampled every 2 s, honoured only on a floor of the player's own party.
- **Relics (wave 36):** Return Crystal, Gate Key (also opens a Return Portal on Floor 0), Rift Compass, Pocket Key, Waypoint Anchor, each with its own sprite, palette and worn ornament.
- Config `nusmp/nusmp-labyrinth-mega-rift-server.toml`, commands `/multiverse mega rift ...`, self-tests `rift.*`, docs `docs/labyrinth/rifts.md`.

### KEPT
- Everything else. The Labyrinth Guardian gained one method (`configureForFloor`) for the pocket's secret boss; its other behaviour is unchanged.

### Not done
- Rift Type B jumps are held at boss floors on purpose; tell me if you want them to cross cleared boss floors.
- The Tier / "Metal Vessel" / 15-mob / WFC systems of the same brief already exist from 1.54.0 to 1.58.0 and were not rebuilt.

## [1.72.0] — Every bow is the size and pose of Minecraft's bow

From your screenshots: the brown bow (vanilla's) looked right and the golden Legendary Bow did not. I could not look at the game here, so this is found by measuring the files.

### FIXED
- **Cause:** the mesh bows were 1.76 to 2.58 blocks long tip to tip (the Legendary Bow 1.76; the Reaver, Divine Mercy, the Dragon's Spirit and Embrasure 2.58), while vanilla's bow is about 1.15. So in first person they filled the right third of the screen and ran off its edges, and in third person they stood taller than the player. The display transforms were already vanilla's (1.63.0); the size was not.
- **Fix:** all bows (the Legendary Bow and its Curse form, the Reaver, Divine Mercy, the Dragon's Spirit, Embrasure, and every draw stage `_pull1..3` of each) are scaled to 1.2 blocks, centred where vanilla's sprite is held, so the same draw animation, hand position and pose now show a bow of vanilla's apparent size. The class table's bow range is now 0.9 to 1.4 blocks (was 1.3 to 1.6), because the runtime would otherwise have scaled them back up.
- Guard: `BowDisplayGuardTest.everyBowIsTheSizeOfTheVanillaBow` fails if any bow mesh is outside 0.9 to 1.4 blocks; `tools/relics/bow_vanilla.py` does the sizing (idempotent, `--check`).
- The white "X" in the middle of your screenshot is a fired arrow seen from behind (vanilla's arrow is two crossed planes); that is not changed.

### KEPT
- Every bow, its meshes, glow, forms, engravings and abilities; only the scale and the position on the diagonal changed. If a bow now looks too small or too big to you, say which and by how much: the size is one number (`BOW_LENGTH`).

## [1.71.0] — Relics no longer hide under the skin's second layer; the Vassal Claw and Gauntlet are worn on the hand

I cannot run the game here, so both fixes are built from the geometry and unit-tested, not looked at. If either needs a nudge, tell me what you see.

### FIXED
- **Relics showed under the player's skin layers (jacket, sleeves, pants, hat).** Cause: every on-body relic model is drawn at 85% size (or 80% for shoulder and bracer pieces, moved toward the body) about its body part, which sank their surfaces into the skin's outer layer, so the layer covered them. Fix: `WornMesh.clearOf` moves only the vertices that would land inside that layer (0.25 px on the body, arms and legs, 0.5 px on the head) out through its nearest face, accounting for the shrink and the mirrored left arm; a model that already stands clear is not changed. Animated parts (orbiting motes) are left alone. Test: `WornMeshClearanceTest`.
- **Vassal Claw and Vassal Gauntlet were held like swords, floating in front of the fist.** Now, in third person, the bracer sits round the forearm and the hand plate round the fist (`HandWrap`: the mesh is turned so its forearm axis runs along the arm, scaled to the arm's 4 x 4 pixel section, mouth 2-3 pixels below the shoulder; the left hand wears the same glove turned about the arm). Their model json has identity third-person display entries and `nusmp_display_preset: manual`. In first person vanilla draws only the item (no arm), so that view is unchanged. Test: `HandWrapTest`.

### KEPT
- All meshes, forms, skills and models of both weapons; only where they are drawn in third person changed. The other Vassal weapons are still held (a claw and a gauntlet are the ones that are worn).

### NOT DONE YET
- The skills list you sent (Summoner, Faith, Firebolt ... and the Ultimate evolutions): "remove/rebuild these" needs a decision from you before I touch them (see my reply).

## [1.70.0] — 95 new relics from the anime and webtoon worlds, and every relic looks different

First batch of the "about 300 more relics" request: **95 relics in five series**, each with its own sprite, its own palette and its own worn ornament. Names and places come from the works; the rules text is the mod's own, and the item lists come from my own knowledge of the series (the web searches I ran returned no usable item lists), so a few names are "inspired by" rather than exact.

### NEW
- **Re:Zero (20, wave 31)**: Echidna's Tea Set, Gospel of the Mansion, Puck's Crystal Pendant, Gloves of the Unseen Hand, Oni Maid's Horn Circlet, Sword Saint's Mantle, Shard of the Witch Factor, Pocket Watch of Return, Roswaal's Jester Cloak, Forbidden Library Key, ...
- **Made in Abyss (21, wave 32)**: the Red / Blue / Moon / Black / White Whistles, Star Compass, Cradle of Desire, Incinerator Arm, Zoaholic Ring, Curse-Repelling Vessel, Veil of the Princess of the Gate, ...
- **Tomb Raider King (18, wave 33)**: the gods' tomb relics (Odin's All-Seeing Eye, Gungnir's Shadow, Mammon's Vault Ring, Ra's Dawn Crown, Anubis, Thoth, Osiris, Set, Horus) and Hunter gear.
- **Jujutsu Kaisen (17, wave 34)**: Sukuna's Finger and Sukuna's Twenty Fingers, Limitless Blindfold, Prison Realm Cube, Black Flash Gloves, Binding Vow Seal, Ten Shadows Seal, ...
- **Fate (19, wave 35)**: Holy Grail Fragment, Command Seal Tattoo, Rule Breaker, Avalon, Gae Bolg, Gate of Babylon Crest, Unlimited Blade Works Brooch, Servant catalysts, ...
- The unique and higher ones go through the God of Order's one-per-world ledger like the older ones (and the `nusmpGodOfOrder` gamerule and `/relic order unique` list apply to them).
- Generated from tables (`tools/relics/relic_rows_*.py` -> `gen_relic_waves.py`), so the next batches are cheap to add; no weapons or consumables in this batch (those need their own meshes and hand models, they come later).

### NEW: unique looks
- Every one of the 95 wears its slot's look **plus an ornament of its own** (`tools/relics/gen_worn_unique.py`: two or three motifs from spikes, gem clusters, rings, circling motes, feather fans, hanging chains, crescents, rune bars, horns and flame tongues, picked and sized by a seed made from the id), a **different sprite** (the icon generator varies each one by its id and bumps until it is new), and a **different palette**.
- `RelicUniqueLooksTest` fails if two generated relics ever share a sprite, an ornament or a palette.

### KEPT
- Every older relic, look and model is unchanged (nothing replaced). Not done yet from the same request: hidden relic rooms in ordinary floors, and the other ~200 relics.

## [1.69.0] — Bosses no longer take random damage outside the dungeons

The owner reported that bosses take random damage when they are spawned outside the dungeons. **I could not reproduce it (nothing here runs a game), so this fixes the likely cause and says so.**

### FIXED
- **Cause (most likely):** the dungeon halls are built so that no world damage can happen there; outside, a big boss (the Labyrinth Guardian is 5 blocks tall and more) stands half inside a tree or a cliff and suffocates, is crammed, falls from its spawn height, wades into water, touches a cactus, a berry bush, a stalagmite or magma, freezes in powder snow, is struck by a storm's lightning or (the undead) burns in daylight. None of it has an attacker, so it looks random.
- **Fix:** a boss of the mod (`BossIdentity`: the Zogratis family, Zagred, the Floor Warden and Guardian, the dungeon floor bosses, the arc bosses tagged `nusmp:boss`) takes none of that world damage, only when nothing attacked it. Real fights are untouched (weapons, magic, lava, the void, `/kill`, and fire or drowning that a player caused). New file `boss/rules/BossEnvironment`, one switch `bossRules.environmentImmune` (default on; false = the old behaviour).
- If a boss still loses health unexplained outside the dungeons, tell me which boss, how it was spawned and what was around it.

## [1.68.0] — The God of Order's rulebook: a gamerule and a one-world command list

The owner asked for a gamerule that disables the God of Order entity and for a command list on the God of Order that sets what is and is not one world only. **Nothing has been run in a game client.**

### NEW (nothing replaced)
- **Gamerule `nusmpGodOfOrder`** (default true). Off: the God never appears, a visit in progress ends, the waiting list is dropped, `/multiverse relic order summon` refuses, and nothing is taken.
- **`/multiverse relic order unique ...`** (permission 2): `list`, `show <id>`, `set <id> one_world|many`, `reset <id>`, `reset_all`, `grade <grade> one_world|many`, `all one_world|many`. The list is saved with the world (`nusmp_relic_unique_rules`, only what an operator changed) and plugged into `RelicDef.isUnique`, so the ledger, the scanner, the loot roll, the commands and the vaults all obey it. A relic set to `many` can be rolled from loot as often as it comes up; a relic set to `one_world` after copies exist is not purged (the first copy found becomes the valid one).
- By default nothing changes: every relic but a consumable is one world only, as before.

## [1.67.0] — D&D's famous bosses in the dungeons

The owner asked for famous D&D bosses in the dungeons. **Nothing has been run in a game client.**

### NEW (nothing replaced)
- **Seventeen famous bosses** as a second pool of Decennial profiles (`data/nusmp/mega/dnd_bosses/famous/`): Beholder, Elder Brain, Strahd, Lolth, Zariel, Kraken, Demogorgon, Asmodeus, Orcus, Acererak, Tiamat, Vecna, the Tarrasque, Bahamut, the Solar, a Dracolich and a Lich King, each with its signature legendary actions, lair actions, breath weapon, anti-magic aura or Word of Ending, and an anime echo.
- **How they appear:** a sector boss is one of them with the server's chance (`[guard] famousPercent`, default 50; 0 = only the twenty ordinary bosses), chosen from those that fit the floor's tier and road, fixed by the floor and the sector so it never changes after a reload.
- **Five new legendary actions:** dragon breath (fire, frost, lightning, poison or acid, telegraphed), eye rays, mind blast, death touch (a marked circle to step out of) and vampiric bite; and the Tarrasque's Reflective Carapace.
- Tests: `DndRulesTest` (the files, tier coverage of both roads, the stable pick) and the in-game `guard.dnd`. A Guardian with `dnd = false` is unchanged.

## [1.66.0] — More of the D&D boss kit

The owner said "add more" after the D&D Decennial boss system. **Nothing has been run in a game client.**

### NEW (nothing replaced)
- **Four legendary actions:** counterspell, life drain (half becomes a shield, never health), haki pulse (a save against DC 15) and gravity crush.
- **Two lair actions:** falling stars (five telegraphed strikes) and necrotic mist (a damage zone for 7 s).
- The twenty profiles in `data/nusmp/mega/dnd_bosses/` carry them by side and tier (Holy: counterspell and stars; Evil: life drain and mist; dragons: haki pulse; tiers 4 and 5: gravity crush and both zones). The generator, the id lists, the lang and `docs/labyrinth/dnd_boss.md` follow. A Guardian with `[guard] dnd = false` is unchanged.

## [1.65.0] — The D&D Decennial boss system

The owner asked for the multi-phase Decennial boss system of the Mega-Dungeon spec: D&D lethality (legendary actions, lair actions, legendary resistances, mythic phase-shifting, Power Word Kill, anti-magic fields) fused with anime spectacle (Acnologia-style magic absorption, True Dragon pressure, the Anti-Magic Devil). **Nothing has been run in a game client**; the numbers are first guesses. Docs: `docs/labyrinth/dnd_boss.md`.

### NEW — a layer on the Labyrinth Guardian (`labyrinth/mega/guard/Dnd*.java`)
- **Not a second boss:** the Guardian already carries scaling, the theme trait, the leash, the damage budget and the Mana Core / Gatekeeper chain, so the layer is one `DndBoss` object per Guardian that the entity calls from its tick, hurt, death and save.
- **Rules:** Legendary Resistance (2 to 5 charges, effects turned away through `MobEffectEvent.Applicable`), Legendary Actions (3 to 5 points per 6 s round, spent in reaction to a player's blow), Lair Actions (tremor, searing light, anti-magic field, each telegraphed), three phases with a **Mythic Trait** (the first death is cancelled once; `/kill` and the void still end it), an anti-magic aura, magic absorption into a shield, frightful presence (a d20 save against DC 15) and the **Word of Ending** (only in the mythic form of tier 3+ bosses: names a player under 35 % health, marks them for 3 s, kills them unless they heal, break sight or interrupt the boss).
- **Data:** twenty profiles (`data/nusmp/mega/dnd_bosses/`, ten Holy and ten Evil, five tiers of two) that name the anime and the D&D creature each boss fuses, loaded by a reload listener so a datapack can retune or add one. The floor picks the profile; the boss bar shows its name and form.
- **Config:** `[guard] dnd` (false = the 1.64 Guardian) and `execution`.
- **Tests:** `DndRulesTest` (rules, the twenty files) and the in-game self-test `guard.dnd`.
- **Kept:** the Guardian's traits, scaling, leash, budget, altar, Mana Core and Gatekeeper are unchanged; a Guardian made with `dnd = false` behaves as in 1.64.

## [1.64.0] — Seven new functional rooms for the Mega-Dungeon (Dungeon Keeper style)

The owner sent the Mega-Dungeon spec again with two room-idea references (the Dungeon Keeper room list and a dungeon-room-ideas article; the sites could not be opened from the build session, so the rooms follow the Dungeon Keeper catalogue as remembered) and chose "new functional room types". The dungeon already had the barracks, cells, torture chamber, crypts, libraries, alchemy labs, forges, kitchen and shrines; what was missing is added next to them, **nothing replaced or removed**.

### NEW — `structure/mega/hall/*` (generator `tools/labyrinth/gen_mega_rooms3.py`, same 3 x 2 module footprint and doorways as the Soldiers' Quarters)
- **hatchery_a** (fenced livestock pens with hay, eggs and water, feed troughs; beast faction), **training_hall_a** (a sand ring, straw dummies on posts, archery targets, weapon racks; goblin faction), **beast_den_a** (the Lair: iron-bar cages, hay, bones, blood; beast faction), **temple_a** (an idol, a sacrificial slab, pews, braziers; undead faction), **graveyard_hall_a** (the Boneyard: graves with headstones, a dead tree; undead faction), **guard_post_a** (a watch desk, bunks, an armour stand, weapon racks; goblin faction) and **casino_hall_a** (felt tables, a bar counter with a merchant marker).
- They are in the `hall` folder, so the pools pick them up with no Java (the folder's share of the pool is fixed, so they add variety without changing the mix); `gen_mega_pools.py` and `mega_catalog.py` were re-run. Every room passes the template checks (walk graph, routes, light, leaks, markers); the 54 catalog and assembler tests pass.
- **Not run in a game client.** The boss spec of the second message (Decennial bosses with legendary actions, Mana Cores, Metal Vessels) is already covered by the Labyrinth Guardian traits, Mana Core and Decennial rewards of 1.55 to 1.58; it is audited, not rebuilt, here.

## [1.63.0] — Bows held like the vanilla Bow (and guarded), and the Exiled Heavy Knight skill routes

The owner reported (screenshot 81) that the 1.62.0 Legendary Bow stood up in front of the player like a vertical plank with a mis-posed arm, asked for the fix on every bow of the mod and for a guard against it happening again ("now make all bow base items use the same as base minecraft bow"), and asked for the skill trees of *The Exiled Heavy Knight Knows How to Game the System* ("like the Lady Luck"). **Nothing has been run in a game client**: the bow poses and every route number are first guesses that need a player.

### Bows (REPLACEMENT of the old bow display; nothing removed)
- **Cause:** the Legendary Bow's model json carried a hand-solved third-person display (`rotation [75, 90, 0]`) that tipped the upright mesh over, while the relic bows used other values; no check compared them.
- **Fix:** every bow of class `bow` (Legendary Bow and its Curse look, The Reaver, Embrasure, Divine Mercy, The Dragon's Spirit, with all their draw-stage meshes) now takes **vanilla's own Bow display** in all four hand views, and its meshes are placed on the sprite diagonal (place angle 45, the middle of the bow at the sprite's grip), which is what the vanilla bow sprite does, so the pose, the arm and the size follow the vanilla bow. `tools/relics/bow_vanilla.py` writes both (idempotent, `--check`); `tools/heroweapon/art_hart1.py` now emits the same display. The old meshes' limb shapes are untouched; the crossbows keep their displays.
- **Arm:** a drawn bow of the mod is held in vanilla's bow-and-arrow arm pose whatever its use animation is (`WeaponRenderer.getArmPose`).
- **Guard:** `BowDisplayGuardTest` fails the build if a bow of class `bow` has a display that is not vanilla's, a mesh off the sprite diagonal, a draw stage that places differently from its rest mesh, or a grip above 0.5; and if a crossbow is tilted about x by more than 30 degrees.

### Skill routes (NEW) — franchise `exiled_heavy_knight`
- Three standalone routes, each its own book, class and file (`data/nusmp/skill_trees/`), grouped under "The Exiled Heavy Knight" in the Skill Tree screen; the existing Fire Dragon Slayer route already carries the book *Fang of Smoldering Insanity* and is kept as it is. Only the equipped route works (the engine's single-active-class rule and Equip button); a new franchise needs only a JSON file and a lang line.
- **Oath of the Heavy Armor** (tank): Provoke (taunt), Shield Wall, Shield Bash; passives Iron Hide (armor and knockback resistance), Bulwark (cuts blows while a shield is raised), Unyielding (a last stand under a third of health).
- **Basic Swordsmanship**: Power Strike, Swift Step, Crescent Cut; passives Sword Mastery (damage while a sword is held) and Riposte.
- **Lady Luck** (utility): Fortune's Favor (a Luck attribute while equipped), **Cat's Paw** (a chance, tilted by Luck, to take no damage from a blow), Lucky Strike (crits), Treasure Nose (a doubled drop), Gambler's Coin and the Secret Art Jackpot.
- **Fix of the engine:** the Sky Dragon Slayer and Ice-Make passives checked only "owns the route", so they worked while the route was not equipped; they now use the same gate as the casts (`SkillTreeApi.canCast`).
- Tests: `HkRouteFilesTest` (files, ids, fallbacks) and the in-game self-test `tree.hk.heavy_knight` (data wiring, and that the Luck modifier and the Riposte vanish when another route is equipped).
- **Not built (not asked):** the TBATE "Elemental Mana Core" tree of the spec; it needs only a JSON file plus its skills.

## [1.62.0] — The weapons of The Rising of the Shield Hero, and a Skill Book & Skill Tree engine for Fairy Tail magic

The owner asked for two things in one message. First, "the weapons of The Rising of the Shield Hero": the **four Holy (Cardinal) Weapons** (Legendary Shield, Sword, Spear and Bow) and the **seventeen Seven Star / Vassal Weapons** (Scythe, Fan, Carriage, Axe, Hammer, Gauntlet, Claw, Whip, Staff, Projectile, Katana, Mirror, Musical Instrument, Harpoon, Sewing Set, Chain and Book), with the series' mechanics: absorbing materials into a central gem to unlock forms, stats and skills; the Curse Series, unlocked by despair and tied to the seven deadly sins at a heavy cost; and the restrictions (Holy Weapons reject other weapons, are bound to the body, and give no experience to heroes who stand too close to one another). Second, a **Skill Book & Skill Tree system** inspired by *The Exiled Heavy Knight Knows How to Game the System* (rare skill books sold by an old witch in a hidden Black Market for millions of gold), as the foundation for anime magic systems, starting with Fairy Tail (Dragon Slayer and Maker magic): reading a book unlocks a whole route of a data-driven tree, Skill Points are spent on its nodes, and the tree sits in the existing menu. Docs: `docs/heroweapon/design.md` (the contract; then `core.md`, `forms.md`, `curse.md`, `gem.md`, one `weapon_<name>.md` and `art_*.md` per weapon) and `docs/skilltree/design.md` (then `core.md`, `items.md`, `gui.md`, `shop.md`, `ft_*.md`). Every class of both jobs says in its Javadoc why it is built that way (the owner's strict "WHY" rule), and each doc has a WHY section per file group and a list of the alternatives that were rejected.

**State:** written without a whole-project compiler by twenty builders working in parallel from two written contracts; each part was type-checked against the API stubs and the whole tree once more after the merge (only the known stub artefacts remain), the pure logic and every data file are covered by JUnit tests (run here on a small shim, and by the real JUnit in CI), and the CI smoke test boots a real server and runs the self-tests `hero.*` and `tree.*`. The 3D models and the sprites are software renders and the screens are layout mock-ups, not game screenshots. **Nothing has been run in a game client**: every number, effect, feel and the carriage's vehicle physics are first guesses that need a player.

### NEW — the hero weapons (`heroweapon/**`, `client/heroweapon/**`)
- **Twenty-one weapons, 225 techniques, 100 passives, 142 forms** (23 of the forms are curse forms). Each weapon is a real 3D model in the hand (the mesh method of the owner's tools, a painted skin, a glow skin with the weapon's gem, a 16x16 sprite kept as the inventory icon), carries **Tensura engravings** that fit its lore, and has its own page in `docs/heroweapon/` with the canon (from fan-wiki search summaries, each fact marked as summary, memory or design), every technique with its numbers, tell, answer, cost and cooldown, and an honest list of what is unverified.
- **The four Holy Weapons.** **Legendary Shield** (Naofumi; Wrath): a guard with a readable parry window and a Counter meter that soaked damage fills, party cover (Second Shield, Protect), control (Prison, Chain, Hook, Undead Control) and counter offence (Change Shield (Attack), Iron Maiden, Needle Burst), the Soul Eater Shield as a form, 15 + 4 Wrath techniques. **Legendary Sword** (Ren; Greed and Gluttony): a Tempo combo that builds speed and a Flow strike, ghost strikes after dashes, 14 + 5 curse techniques. **Legendary Spear** (Motoyasu; Lust): the longest reach, vaults and hooks, 15 + 4 Lust techniques, and a **bounded Time Reversal** (the ultimate of its top form: it rewinds the wielder alone to the oldest safe moment of the last 3 to 8 seconds and heals at most a quarter of their health; it never touches the world or anyone else; cooldown 2400 ticks). **Legendary Bow** (Itsuki; Pride): arrows made of mana, the vanilla draw curve, six "arming" techniques that change the next shot (sniper, net, mark, burst, seeker, second arrow), rains and a meteor, 13 + 4 Pride techniques. Each Holy Weapon has 10 ordinary forms (tiers 0 to 5, the series' names where it gives them) and 3 or 4 curse forms.
- **The seventeen Seven Star and Vassal Weapons**, each with 4 to 7 forms and 7 to 10 techniques of its own character: **Hammer** (poise and break, Weapon Form Synthesis), **Claw** (wounds that bleed, Skill Mastery), **Axe** (Brawn stacks, bounded execution), **Whip** (tethers, the bounded Command), **Staff** (a casting rhythm that shortens the next spell), **Gauntlet** (a point pool spent on fist techniques), **Projectile** (marks cashed in by Recall Blades), **Carriage** (Fitoaria; a rideable vehicle with a driver and one or two passengers, see below), **Fan** (Glass; magic residue and a glide), **Scythe** (L'Arc Berg; souls gathered by kills and a bounded reap), **Katana** (tempo chain, a parry that returns damage), **Book** (two chapters read page by page), **Mirror** (panes of glass, a stored "gleam", Prism Ray), **Musical Instrument** (a violin, a rhythm that adds harmony), **Harpoon** (a line tied to one creature), **Sewing Set** (stitch marks on foes, beacons on allies) and **Chain** (reach lash, pull and grapple).
- **The Vassal Carriage** is also a vehicle: an entity `nusmp:vassal_carriage_wagon` (one per wielder, never saved, it never touches a block) that the wielder drives and allies ride (driver and one passenger, two with the Roomy Cabin form), drawn by a renderer with the same mesh as the hand-held model.
- **The bond** (`nusmp:hero_bond`, a data attachment): one weapon per player (`maxBonds`), one holder per Holy Weapon, and the weapon is **bound to the body**: the item in the hand is a projection of the bond (the Djinn weapons' loan machinery), summoned and put away with **B**, and it cannot be lost, dropped or stolen. Techniques are on the use key, sneak + use and **Z X C**; **N** cycles the form; a HUD shows the weapon, its level (0 to 100), the cooldowns and what is repelling. Every technique goes through one dispatcher (cooldowns, the 40-tick global lock, the Magoi-style cost, the wind-up) and every blow through the balance law, so no weapon can skip a rule.
- **Forms and absorption** (`data/nusmp/hero/forms/<weapon>.json`, one file per weapon, reload-able): a weapon **absorbs the materials its next forms ask for** (the off-hand, or the Weapon Book) into the gem, learns forms whose parents it knows, trains each form with mastery (hits, techniques, blocks) and earns a permanent bonus when a form is mastered. A strict validator (the same code for JUnit and the in-game test `hero.forms`) rejects a file with a wrong tier, an unknown item or an unreachable skill. **Weapon Book** (key **M**, `/multiverse hero form book`): the tree, the requirements, and what in your inventory feeds the gem.
- **The Curse Series** (`heroweapon/curse/**`): despair gathers from the deaths of pets, allies and avatars, a betrayal, near-death and defeats; past a threshold the weapon **offers** its series and you accept it deliberately (hold Sneak + **O** for three seconds, or the Embrace button of the Weapon Book); a curse form then adds corruption per second and per technique and takes its toll: **Wrath** drains health and cuts healing, **Pride** shuts out help, **Lust** pulls you toward foes, **Envy** takes a technique at random, **Greed** weighs you down, **Sloth** delays you, **Gluttony** starves you; too much corruption becomes an **Overrun** (10 to 20 seconds of forced swings, then weakness). The price is bounded (the maximum health tax never takes you under four hearts) and it is cleared by a rest in a Safe Zone, by time away from the curse form, and by the new **Purification Charm** (`nusmp:purification_charm`, amethyst + gold + lapis + ghast tear). Seven sins are covered: Wrath (Shield, Claw), Greed (Sword, Axe), Gluttony (Sword), Lust (Spear), Pride (Bow), Envy (Mirror), Sloth (Chain).
- **The restrictions** (all server rules, each with a switch in `nusmp/nusmp-heroweapon-server.toml`): **rejection** (a Holy wielder who fights with another weapon is shocked, never lethally, with the line "The Legendary Shield rejects the weapon"; Seven Star and Vassal wielders are never shocked; `#nusmp:hero_allowed` lists what is always welcome), **bound to the body** (above) and **interference** (no experience, from orbs, kills or the weapon itself, while another Holy wielder stands within 48 blocks; Seven Star and Vassal wielders neither block nor are blocked).
- **Acquisition** (`heroweapon/gem/**`; this is my default, see the notes): the **Calling Gem** (nether star + four netherite ingots + emerald, lapis, redstone and gold blocks) makes one free Legendary Weapon answer when you hold right click for five seconds, standing still on firm ground with open sky; a **Vassal Seal** (one of seventeen, each from a Gem Fragment and one signature material) calls its named weapon. 19 recipes, a circle of light, a title when the weapon chooses you; `/multiverse hero gem give <player> holy|seal <weapon>|fragment`.
- **Commands** `/multiverse hero ...`: `status`, `list`, `bind`, `release`, `summon`, `dismiss`, `level`, `set`, `registry list|clear`, `gem give|holders`, `form list|book|report|learn|set|absorb|reset|mastery`, `curse show|embrace|decline|despair|corruption|unlock|offer|clear|purify`. **Config** files: `nusmp/nusmp-heroweapon-server.toml`, `-client.toml`, `-gem-server.toml`, `-forms-server.toml`, `-curse-server.toml`, `-curse-client.toml`. **Quest hooks:** `hero.bound`, `hero.summoned`, `hero.level`, `hero.skill`, `hero.repelled`, `hero.rewind`, `hero.absorb`, `hero.form`, `hero.mastery`, `hero.curse_offer`, `hero.curse`, `hero.overrun`. **Self-tests** (CI smoke): `hero.catalog`, `hero.bond`, `hero.rules`, `hero.use`, `hero.forms`, `hero.absorb`, `hero.curse`, `hero.gem`, `hero.gem.ritual` and one `hero.weapon.<name>` per weapon.

### NEW — the Skill Book & Skill Tree engine (`skilltree/**`, `client/skilltree/**`)
- **A route is data** (`data/nusmp/skill_trees/<name>.json`, loaded by a reload listener and sent to the clients): the route id, the book that unlocks it, its name and colour, the class id, and the nodes (id, parents, Skill Point cost per level, maximum level, the ability a node grants, the per-level numbers the ability reads). A strict schema rejects a bad file with a sentence naming it; adding a magic system later is adding a file.
- **The player's tree** (`nusmp:skill_tree`, a data attachment that survives death): unlocked routes, Skill Points (SP), node levels and the active class, synced to the client; every purchase is checked on the server (route unlocked, parents owned, SP enough, rate limit), the client only asks. One door, `SkillTreeApi`, for every change.
- **Skill Books** (`nusmp:skill_book`, one item whose component names the route): reading one **permanently unlocks the whole route** with an unlock show (two-stage effects, a "ROUTE UNLOCKED" banner in the route's colour, a chime); a second copy is **converted to SP** (or refused, `duplicateBookGivesSp`). **SP Books** (`nusmp:sp_book`): Beginner Archery +2, Elemental Primer +3, Magic Booster +5, Jack-in-the-Box (a gamble from 1 to 9 SP with a rare jackpot of 20) and the loot-only Greater Primer +10.
- **The menu**: a **Skill Tree** button in the existing Codex menu (and in the older Four Kingdoms and Multiverse Status screens), **no separate keybind**. The screen lists the routes by family, locked routes greyed with a padlock and "Requires: <book>", unlocked routes as a node canvas you can pan and zoom, a detail card with the per-level numbers and the price, a Buy button (a double-click or Enter also buys) that sends one packet, and **Set active** for the class.
- **Abilities** are real Tensura skills (so they sit in the skill menu and use the skill keys you already have) wrapped in `TreeSkill`: a technique casts **only if its route is unlocked, its node is bought and its class is active**, otherwise it refuses with a sentence.
- **Four Fairy Tail routes**, 37 nodes, 30 techniques and 7 passives, all numbers read from the route file: **Fire Dragon Slayer** (book *Fang of Smoldering Insanity*; Iron Fist, Roar, Claw, Wing Attack, Sword Horn, Brilliant Flame, secret art Crimson Lotus: Exploding Flame Blade, and the passives that eat fire), **Lightning Dragon Slayer** (*Scale of Crackling Sovereignty*; Roaring Thunder), **Sky Dragon Slayer** (*Wing of Tender Tempests*; support, healing and wind, Sky Drill) and **Ice-Make** (*Chisel of Silent Winters*; constructs: Lance, Floor, Shield, Cannon, Saucer, Eagle, Hammer, Cold Excalibur). Secret arts need two branches.
- **Isolation from the Black Clover Grimoire** by construction: no class of the tree names a grimoire class and no grimoire class names the tree; a source-scanning JUnit test fails the build if that changes. They share no data, currency, packet or screen logic.
- **Where the books come from.** (1) **Loot:** a Global Loot Modifier (`nusmp:skill_books`) rolls route books and SP Books from the monsters of the **Abyssal floors** of the Mega-Dungeon (about 4 route books and 40 SP Books per thousand kills), and the guardian of a **boss floor** (every tenth floor, the "decennial" boss) drops a route book with 30% and one to three SP Books (the guardian rolls no loot table, so a small drop listener serves it; Holy floors drop nothing unless `holyBossDrops` is on). (2) **The Black Market:** the **Old Witch** (a new NPC of the saga Allies; she comes to the Hub after Revchi Salik falls; sneak + right-click her) sells route books for **2.67 to 3 million gold** and SP Books, and buys monster parts, stones, meat and metals. **Gold** is a number on the player (not an item), shown in her shop; the shelf is the same for every player and restocks every three days. `/multiverse tree gold <player> add|set <n>` gives gold; she has her own advancement.
- **Commands** `/multiverse tree show|sp|route|node|class|reset|respec|reload|routes|gold|shop status|stock|restock`. **Config:** `nusmp/nusmp-skilltree-server.toml` (enabled, requireActiveClass, classSwitchSeconds, respec, duplicateBookGivesSp, maxSp, purchaseRateLimit), `-loot-server.toml`, `-shop-server.toml`. **Quest hooks:** `tree.route`, `tree.node`, `tree.node.level`, `tree.sp`, `tree.class`, `tree.shop.buy`. **Self-tests:** `tree.core.routes`, `tree.core.rules`, `tree.core.sync`, `tree.items.use`, `tree.items.loot`, `tree.shop.stock`, `tree.shop.buy`, `tree.ft.fire_dragon_slayer`, `tree.ft.lightning_dragon_slayer`, `tree.ft.sky_dragon_slayer`, `tree.ft.ice_make`. A creative player can take every book from the creative tab; `/give @s nusmp:skill_book[nusmp:skill_book_id="nusmp:fire_dragon_slayer_book"]` gives one.

### Wiring (small additive edits to existing files)
- `NUSMP` (two init lines), `MultiverseCommands` (the `hero` and `tree` nodes), `NUCreativeTab` (the weapons, gems, seals, charm and books), `WeaponRenderer` (the 21 weapons draw as meshes; a hero weapon in its curse look draws `<id>_curse`), `WeaponClasses` and `tools/relics/weapon_classes.py` (`curse` joins the state suffixes, `weapon_classes.json` gets the 21 ids), `ItemStateVariants` (the Legendary Bow draws like a relic bow: pull meshes), `ArcNpcEntity.mobInteract` (three lines: sneak + click opens the Black Market for the Old Witch only), `ArcCharacters.bootstrap` (the witch), `global_loot_modifiers.json` (one entry added, the two old ones kept), `WeaponEngravings` (21 entries), the smoke test workflow (`hero` and `tree` prefixes), the lang file, one advancement (`met_black_market_witch`) and the Better Combat attribute files of the new melee weapons.

### KEPT
- Everything that existed: no class, asset, config, effect or feature was removed or replaced. The Black Clover Grimoire, Tensura's skill system, the Djinn weapons (their loan machinery is reused, not changed), the Charter, the System, the Mega-Dungeon, the Time Magic effects. The only existing data files edited gained entries, nothing lost.

### Notes for the owner
- **Acquisition is my default** (Calling Gem, Vassal Seals, admin commands). If you would rather have the Waves of Calamity, boss drops or an altar, only `gem/**` changes.
- **Choices I made where the text left room:** item ids `legendary_*` and `vassal_*`; one weapon per player, one holder per Holy Weapon (several players may hold the same Vassal Weapon: `vassalUnique`); the anti-party rule is read as "no experience while another Holy wielder is within 48 blocks" because you wrote "stand too close to one another" (the series ties it to fighting together); the curse needs a deliberate acceptance; the Soul Eater Shield is an ordinary tier-4 form of the Shield; **Envy and Sloth** are given to the Vassal Mirror and the Vassal Chain by design (canon ties no Holy Weapon to them), the Claw's curse form is Wrath (design) and the Axe's is Greed (one summary); the Hammer and Whip have no curse form; the Bless Series, the Boat, the Waves of Calamity as an event and weapon NPCs are not built.
- **Balance, as written:** damage goes through the balance law, heals through the healing law, hard control shares one 12-second lock, no technique changes a block or spawns an entity (the Carriage is the one vehicle), and a technique shows a tell above 8 raw damage. The dispatcher shortens cooldowns by the weapon's level (x0.75 at level 100, never below 20 ticks) and keeps a 40-tick lock between techniques, so the cooldown floors of the budget hold for the base rows only. Every number is a desk number. Players have a poise gauge of 12, so one heavy Hammer blow breaks a player's guard (bounded).
- **Keys:** Z X C (techniques), B (summon), N (cycle form), M (Weapon Book), O (Embrace, with Sneak). None is used by this mod before; Tensura's own default keys could not be looked up, so check Controls for a clash.
- **The System's** quest prizes (stat points, shadow cores) are not blocked by the experience rule because that system grants no experience; one line in `SystemRewards.grant` would do it if you read it the other way.
- **Prices:** 200,000 gold per diamond makes a route book about 10 to 15 diamonds. Knobs: `priceScale` and `sellScale` in the shop config, and the two files in `data/nusmp/black_market/`.
- **The Fairy Tail names** of some passives are mine (Eating Flame, Blazing Scales, Lightning Body, Eating Lightning); Dragon Force, Dragon Mode, Iron Hammer (it changes blocks) and Raging Bolt are not built, with the reasons in `docs/skilltree/ft_*.md`.
- **Looks:** the shapes of the Seven Star weapons are design (the series gives them no picture the builders could read), the Holy Weapons' base shapes are from memory of the anime; the colours of the gems (Shield green, Sword blue, Spear red, Bow yellow) are from the series' wiki summaries.
- Canon was read from search summaries only: the fan wikis could not be opened from the build machine.

## [1.61.0] — The characters of the arcs: the bosses of Black Clover, the Seven Deadly Sins and DanMachi, a remade Zagred and the friends in the Hub

The owner asked to resume "the bosses and NPCs of the arcs": the bosses and allies of Black Clover (Saga 1 and 2), the Seven Deadly Sins, DanMachi, a remake of Zagred that keeps his magic, and the Magic Knights as friendly characters. The systems under them came first: in 1.58.0 the roster, the shared NPC entity, the dialogue, the story chain, the Charter Grimoire rows of the bosses, the spawn egg and `/multiverse arc ...` (`docs/arc/core.md`), and in 1.59.0 the art kit that generates every character model and its clips (`docs/arc/art_kit.md`). This release carries the characters themselves. Each character has its own doc in `docs/arc/`.

**State:** written without a whole-project compiler; the pure logic and the data are covered by JUnit tests, the models are generated and were looked at in the kit's software preview (not in the game), and the CI smoke test boots a server with the characters registered. Nothing has been run in a game client.

### NEW
- **Five Saga 1 bosses, in the order of the anime** (`docs/arc/early.md` and one doc per boss with the canon, the move tables and what is unverified): **Revchi Salik** (Magic Binding chains), **Heath Grice** (a timetable of ice cages), **Lotus Whomalt** (a smoke dose you must keep down), **Mars** (three mage stones and Nemean Armor) and **Vetto** (beast auras, and the Mana Release). Each has 9 to 10 telegraphed moves, an ultimate in the second half of the fight and two or three mechanics with a counter a player can learn (cut a bind, break his line of sight, crack a stone, step behind a wall), runs on the Zogratis boss framework (the damage cap, the control law, the arena rules) and has a generated 3D model (Mars and Vetto a second form). Their Charter Grimoires lend real Tensura skills (8, 8, 8, 8 and 9 each) and each boss unlocks the next step of the story. They appear as floor bosses of the dungeon and in the story arenas (below); `/multiverse arc summon <id>` (or the spawn egg) calls any of them at once.
- **The Eye of the Midnight Sun bosses** (`docs/arc/midnight_sun.md` and one doc each): **Rades Spirito** (a ward of zombies, Soul Abductor), **Fana** (a fireball you can turn back, the Phoenix Robe, the Evil Heart countdown), **Rhya** (learns the grimoire magic that hits him, and a magic he knows hurts him less) and **Patolli** (Overreach, the Light Shaft, Heaven's Verdict), plus the **Third Eye bond** with Vetto: when one of the trio falls the others rage (+10 percent power a step). Each has a second form at the Gates and a Charter Grimoire (config `nusmp/nusmp-midnight-server.toml`).
- **Zagred, remade** (`docs/arc/zagred.md`): the same entity id `nusmp:zagred` and all of his Kotodama magic, but a new raid fight in five acts where every Word is shown on screen as a title with its counter underneath (a ward with an unwritten window, a closed and open heart, verdicts that name three players, Overwrite held by rune stones), a new model with a human and a devil form, and a Charter Grimoire. The old Zagred stays as `nusmp:zagred_legacy` (no egg, no floor), so old saves load. `/multiverse boss zagred` summons the remade one (still gated by `zagredBossEnabled`).
- **The Spade Kingdom Raid** (`docs/arc/morris_libardirt.md`, `lucifero.md`): **Morris Libardirt** (Structural Tuning, Spell Rewrite, the Specimen thread, the Dissection Theatre cage) and **Lucifero**, King of Devils (the Bow and Kneel Before the King, the Gravity Shroud, Flattened Air, Event Horizon); tier 4, two forms each, three new mob effects, config `nusmp/nusmp-spade-server.toml`.
- **The Seven Deadly Sins, part 1** (`docs/arc/sdsa.md`): **Meliodas** (Full Counter throws spells back at the caster, Assault Mode, the Demon King's Wrath), **Escanor** (Sunshine: a fight clock sets his power, size and moves; Cruel Sun) and **Ban** (the Fountain of Youth: three lives with a window in which nothing hurts him, Snatch); tier 3, two forms each, Charter Grimoires, config `nusmp/nusmp-arc-sdsa-server.toml`.
- **The Seven Deadly Sins, part 2** (`docs/arc/merlin.md`, `gowther.md`, `king.md`, `diane.md`): **Merlin** (Absolute Cancel erases the next spell, the Perfect Cube, Infinity fields that last until she is burst), **Gowther** (he reads the kind of blow you keep dealing; real rings are gold and steady, illusions violet and flickering; no mind control), **King** (hovers out of reach, a Guardian shell that ice or anti-magic breaks, the Pollen Garden and Disaster field with a safe garden always in reach) and **Diane** (human size to giant with a visible quake, a burst cuts her down to size, Heavy Metal, the Diamond Shield, Drole's Dance); tier 3, two forms each, Charter Grimoires.
- **DanMachi** (`docs/arc/danmachi.md`): four monsters of the Dungeon, **the Minotaur** (the hunt marks the weakest fighter; a charge that hits a wall stuns it), **the Black Goliath** (a black hide that only heavy blows split), **the Amphisbaena** (a red head you must cut to stop the mist) and **Udaeus** (a rib cage that faces your last blow), with the **Dungeon Level** mechanic (a boss's Level comes from the Tensura EP; a strong party at the Gates makes it level up, which unlocks the leveled form and a move), plus six friends of the Guild (**Eina Tulle**, **Bell Cranel**, **Hestia**, **Welf Crozzo**, **Liliruca Arde** and **Ais Wallenstein**) who ask you to hunt them. Config `nusmp/nusmp-danmachi-server.toml`.
- **Advancements for every character**: an `arc/` branch of 73 advancements (one per character, plus the saga ones), regenerated from `tools/quests/arc_roster.txt`, which a new tool (`tools/quests/arc_roster_from_source.py`) can now fill from the Java records without a running game. The boss bar of an arc boss shows the character's name and strength instead of a devil's name.
- **Fourteen Black Bulls and friends** (`docs/arc/npca.md`) for the Hub: Yami Sukehiro, Asta, Noelle Silva, Finral Roulacase, Magna Swing, Luck Voltia, Charmy Pappitson, Vanessa Enoteca, Gordon Agrippa, Zora Ideale, Gauche Adlai, Grey, Secre Swallowtail and Nacht Faust, each with 20 to 30 dialogue lines (443 in all) and a generated model; they arrive in waves as the early bosses fall.
- **Where the characters appear** (`docs/arc/world.md`): **the seven older bosses** (Goliath, Charybdis, the Devil Avatar, Dante, Vanica, Zenon and Lucius) are roster characters now, with the same story credit; **floor bosses**: the Guardian Altar of a boss floor may host an arc boss instead of the plain Guardian (a deterministic choice from the seed, sector and floor, favouring the bosses of the floor's theme, honouring the story gate and the chance `arc.floorBossChance`, with the plain Guardian as the fallback), which keeps the whole Guardian contract (floor scaling, the Mana Core, the altar told of its death), and arc bosses can also wander (`data/nusmp/mega/wanderers_arc.json`); **six story arenas** in a new dimension `nusmp:arc_arena` (Midnight Sun ruins, Spade throne, Wizard court, Sunlit plain, Orario pit, stone ring), entered with the **Chronicle Sigil** (a 3D item) and a lectern with the story pages and the boss choice; **the Hub** gets a Promenade ring and a Chronicle rotunda outside the protected plaza with 47 NPC posts (an NPC with a prerequisite appears once any online player has beaten it); **rewards**: a saga-clear reward (items and a commemorative book) once per player per saga, and an `arc/` advancement branch. Config `nusmp/nusmp-arc-world-server.toml` (`arenas`, `arenaReplay`, `arenaCooldownMinutes`, `sagaRewards`, `chronicle`, `hubNpcs`, `hubNpcsAlwaysThere`, `hubGuide`, `floorBossScalePerFloor`); commands `/multiverse arc dump | chronicle | arena | hub`; quest events `arc.defeated`, `arc.met`, `arc.saga_clear`, `arc.arena`.
- **Sixteen friendly Magic Knights and court members** (`docs/arc/npcb.md`), all NPCs of the shared `nusmp:arc_npc` entity: the court (**Julius Novachrono**, **Marx Francois**), the Golden Dawn (**Yuno**, **William Vangeance**, **Mimosa Vermillion**, **Klaus Lunettes**), the Crimson Lion (**Fuegoleon**, **Mereoleona**, **Leopold Vermillion**), the Silver Eagle (**Nozel Silva**, **Solid Silva**), three more captains (**Charlotte Roselei** of the Blue Rose, **Jack the Ripper** of the Green Mantis, **Dorothy Unsworth** of the Coral Peacock) and the Seabed Temple siblings **Kahono** and **Kiato** (the mod's exclusive Song and Butoh casters).
- Each has a record (saga Allies), a dialogue file with 20 to 30 lines (6 greetings and 3 farewells, the rest hints that point at the next arc and boss and react to the player's story stage; no quest or shop line, because no quest system can finish one yet), and a generated model with its clips (idle, walk, run, attack, cast, hurt, death). 354 dialogue lines in all.
- Ten of them wait in the Hub for one of the five Saga-1 opener champions (Revchi Salik, Heath Grice, Lotus Whomalt, Mars, Vetto) to fall; the court and the juniors stand there from the first day (the Hub posts are below). `/multiverse arc spawn_npc <id>` (or the spawn egg) places any of them anywhere.

### KEPT
- Everything that existed: the grimoires of the same people (`CanonBook`), the Song and Butoh books of Kahono and Kiato, the fallback villager model, the two reference characters of the art kit.

### Notes for the owner
- The squads follow the series, not the first brief: Jack the Ripper is captain of the Green Mantis, Dorothy of the Coral Peacock, Kahono and Kiato are the Seabed Temple siblings, Nozel and Solid are Silver Eagle. The captain of the Purple Orca (Kaiser Granvorka) has a grimoire in the mod but no NPC yet.
- The looks are partly from memory and partly invented (the colours of several characters, the casual clothes); each model's source file says which parts.

## [1.60.0] — Parties: the Mega-Dungeon is instanced per FTB team (or per player)

The owner asked for the new dungeon to be "multiplayer friendly (should also work with FTB Teams)". Until now every player shared one chain of floors per road, so the first player to clear a floor changed it for everyone and a group could not keep its own progress. Doc: `docs/labyrinth/mega_v2_party.md` (the lane table, the FTB Teams notes, the decisions and the honest list of what is unverified).

**State:** written without a whole-project compiler; the pure parts (party keys, the party book, lanes, policy, the console lines) are covered by JUnit tests, the smoke test grows a second party from the console and checks the lanes. Nothing has been run in a game client, FTB Teams was never installed where this was written (its API is called by reflection and was checked against its source only).

### NEW
- **A party is the FTB team of a player, or the player alone** (the personal team FTB gives everyone counts as no team). Each party gets an index from a saved book (`data/nusmp_mega_parties.dat`), and the index is a **lane**: party 0 keeps the old lanes (Holy at z = 0, Abyssal at z = 300 000), so an existing world is unchanged; party k gets Holy at z = -k x 4096 and Abyssal at z = 300 000 + k x 4096. Every sector stores its party; generation, expansion, stairs, the Avatars' delving, the themes and the Crucible all follow the sector's party, with the seed mixed per party.
- The party is decided when a player enters through the gate (`PartyService.enter`); the Hub stays one shared Sanctuary. A guard sends a player off the floors of a party they do not belong to (operators bypass). The party name and head count are told in chat on arrival. A new FTB team inherits the lane of the member who played alone (the owner first); forming a team later is how friends end up in one dungeon.
- **The System for a party:** kills are credited to the killer and the members of their FTB team who are on the floor (`SystemParty.setProvider`, the seam of 1.58.0).
- Admin commands `/multiverse mega party list | of <player> | tp <player> | set <player> <n>` (`set <player> 0` merges a player into the old chain) and an optional `party <n>` on `mega status` and `mega expand`. Quest hook `mega.party` (the number of the party).
- Config `nusmp/nusmp-labyrinth-mega-party-server.toml`, section `[party]`: `mode` ("party", or "shared" for the old shared dungeon), `maxParties` (64, up to 256), `useFtbTeams` (true), `guard` (true), `opsBypass` (true), `teamInheritsLane` (true). Self-tests `party.lanes`, `party.book`, `party.resolve`, `party.guard`, `party.chains`.

### CHANGED
- The System's default kill-credit group (everyone standing in the same sector) is replaced by the party provider; with no FTB Teams every player is a party of one, so the credit goes to the killer alone. `mega.maxSectors` now counts per party, the Dungeon Master's party-size grouping never joins two parties, and a Hub-to-dungeon entry decides the party.

### KEPT
- Every old signature and saved format (a sector without a party reads as party 0), the whole floor model, the stairs, the themes, the Crucible, the Guardian, the Hub and the Directional Lock. `party.mode = "shared"` (or the old ten-floor model, `floors.perSector` above 1) gives the 1.59.0 behaviour exactly, and switching back deletes nothing.

### Notes for the owner
- After the update the **first party that enters adopts the old chain** (party 0). If you would rather have one dungeon for everybody, set `mode = "shared"`; to merge a player into the old chain use `/multiverse mega party set <player> 0`.
- Friends who want one dungeon must be in one FTB party team before they enter (the personal team does not count). Without FTB Teams installed, or with `useFtbTeams = false`, everyone is alone in their own dungeon; use `mode = "shared"` on such a server.
- Far lanes (up to z = -258 048 and 558 048 with 64 parties) rely on chunk loading and the world border behaving; the server logs a warning at start if the border would cut a lane.
- The gate prompt in the Hub was not changed (the party is told after arrival instead).

## [1.59.0] — Sixteen new themes for the two roads: the Cursed Archive, the Holy Church and fourteen more

The owner asked for more themes for the dungeon, among them "a massive book archive called the Cursed Archive (evil route) and a Holy Church (good route)", and "many others" researched from D&D, fantasy and horror. Four builders each made four themes; this release carries all sixteen. Docs: `docs/labyrinth/mega_v2_tha.md`, `mega_v2_thb.md`, `mega_v2_thc.md`, `mega_v2_thd.md` (sources with URLs, every room and why, the palette, the numbers and the honest list of what is unverified).

**State:** written without a whole-project compiler; every room was built by a Python generator, passed the template checks (`mega_check.py`, `mega_arch_check.py`, the safe-zone check) and was rendered and looked at; CI compiles and tests it and a headless server smoke test places pieces of the changed pools with the real Jigsaw. Nothing has been run in a game client.

### NEW
- **The good road (Holy)** gets eight themes. **Holy Church**: a cathedral with a three-storey nave and organ loft, a cloister, a crypt, a bell tower, a confessional puzzle, a reliquary and a baptistery that is a real Safe Zone. **Celestial Court**: marble terraces, a colonnade, a sundial hall, a banquet hall, a throne room, a tribunal trial and a fountain court Safe Zone. **Sky Citadel**: a cloud giant's castle with giant furniture, a wind gallery, a cloud chasm trap, a storm spire, a pantry and a thunder court. **Mountain Monastery**: a dojo, a prayer-wheel hall, a scroll library, a zen garden, cliff stairs, hot springs (a Safe Zone) and a duel ring. **Feywild Grove**: a feast hall, a hollow tree, a moonlit glade, a court of the seasons, a fairy-ring puzzle. **Dwarven Forgehold**: a hall of pillars, a chasm forge, mine works with carts, a vault of kings, an anvil trial. **Crystal Geode**: an echo gallery, a prism atrium, a three-level great geode, a resonance puzzle, a shatter trial, a gem vault. **Sunken Temple**: a coral nave, drowned shrines, a heart of the tides, a tidal-gate puzzle, an offering nook.
- **The evil road (Abyssal)** gets eight themes. **Cursed Archive**: endless stacks, a reading hall, a scriptorium, a rotunda, burning stacks (a trap), a card-catalogue puzzle, a restricted section and the librarian's study (a Safe Zone). **Necropolis**: catacombs, a mausoleum street, bone bridges, grave pits and a burial vault. **Vampire Castle**: a great hall, a coffin crypt, a chapel, a clock tower, a blood court trial and a mirror gallery. **Haunted Manor**: a grand stair, a kitchen, a nursery, a ballroom trial, an attic trap and the master bedroom (a Safe Zone). **Fungal Underdark**: a two-storey drow enclave, a spore forest cavern, a fungus farm, a myconid circle, chasm ledges (a trap), a dark lake and a myconid garden (a Safe Zone). **Infernal Foundry**: a two-storey grand furnace, a penal forge, a contract hall puzzle, a cage arena trial, a soul wheel, a smelter's rest (a Safe Zone) and a counting house. **Drowned Crypt**: a flooded nave of two storeys, a sarcophagus vault, a tide-gate puzzle, a drowned font trial, a drowned chapel, an air bell (a Safe Zone) and a pearl reliquary. **Spider Warrens**: a web great hall of two storeys, a cocoon larder, the queen's lair, a brood hatch trial, a silk nook (a Safe Zone) and an egg cache.
- Each theme is a palette (the dungeon restyles every ordinary room into it), 5 to 8 signature rooms that **only its own sectors draw**, an encounter table (12 to 13 entries), faction weights in all eleven factions, an ambient particle and mood sound, a Guardian trait and a Mana Core colour, and a ruleset name. 103 new room templates in all.
- **Road-bound themes**: a theme belongs to one road (`RegionTheme.Route`) and is never drawn on the other. Every theme is also reachable by relic: a relic taken from a vault can lead to the theme it fits (over eighty relic entries were re-homed or added, so each theme is the road of at least five relics and at least one of them is Unique or higher, which the Crucible requires).
- New tools: `tools/labyrinth/mega_theme_kit.py`, `mega_tha_kit.py`, `mega_thc_kit.py` (shared building kits), one generator per theme, and new data tests (`TemplateThemesDataTest`, `TemplateThemesFilesTest`, `TemplateThemeDataTest`, `GoodRoadThemesDataTest`, and a check that every theme has a Unique-or-higher relic).

### CHANGED
- **How rooms are weighted**: a theme's own rooms now carry an absolute weight (a themed hall folder totals 60, the other kinds 20), so they take nothing from the old rooms in other sectors (`gen_mega_pools.py`, the `claimed` rule). Without this the new rooms would have starved the old ones everywhere.
- The Guardian's trait table and the Mana Core colour table know the new themes, and the shared theme tests list them.

### KEPT
- The eleven themes of 1.54.0 and 1.55.0, all their rooms, tables and pools; the old pool weights are unchanged in every old sector.

### Notes for the owner
- The planner now has 235 room templates to choose from; in a test of 200 random sectors one needed its simple fallback layout. If you see a floor that looks plain or thin in play, tell me its number.
- Lava, water and the many props (copper bulbs, minecarts, sea pickles, budding amethyst) are held in place by the room models only; if one behaves badly in play, tell me which room.

## [1.58.0] — The Mega-Dungeon as floors with stairs, the old dungeon removed, the System for everyone, the Soul Forge

The owner asked for a stack of changes at once: remove the old dungeon "completely, but keep the blocks the new one uses"; make every floor its own level that you leave by a stair, as in D&D; make the System work for every player in the dungeon with a window you can move; and rebuild the Avatar from the brief that was sent. This release is the first part. The party layer (FTB Teams), the new themes and the characters of the arcs follow in 1.59.0 and 1.60.0. Every number, file and decision is explained in `docs/labyrinth/mega_v2.md` (the contract) and one doc per part.

**State:** written without a whole-project compiler by parallel builders and merged by the lead; CI is the first real compile, the tests run in CI, and a headless server smoke test (`[smoke] [strict]`) boots the mod and runs the in-game self-tests. Nothing has been run in a real game client. Each doc ends with the list of what could not be verified.

### NEW
- **Floors are levels** (`docs/labyrinth/mega_v2_gen2.md`). A sector is one floor (`floors.perSector`, default 1). You arrive on the stairwell of the floor, explore about 28 rooms (`mega.floorRooms` 18 to 40; a boss floor eight more), and have to find the forward stairs, which hang from the door of the room farthest from the arrival by walking distance. Standing on a stair pad moves only that player to the neighbouring floor (title "Floor +4"). The back stairs of the first floor lead out to Floor 0, the Hub. The Holy road climbs, the Abyssal road descends. Every tenth floor is a boss floor: the whole boss chain at the far end and the grand stairwell behind the rubble seal. A floor stands in a fixed slot of its road's lane, so it is planned from its own saved data and can be regenerated or audited alone. The next floor is queued when a player enters a floor, so the stairs are normally ready when found. A theme belongs to a decade of floors. New: ten stairwell templates with their pools, the floor recipe `data/nusmp/mega/recipe/floor.json`, `template_themes/*.json` (which rooms a theme may use), the stair commands under `/multiverse mega` and the self-tests `stairs.*`.
- **The System for every player in the dungeon** (`docs/labyrinth/mega_v2_sys2.md`). It covers both roads; the Hub shows a status window (stat points, no quest). Kills are credited to the killer and to the party members within `system.shareRadius`. The stat bonus works **only inside the dungeon dimensions** (transient modifiers, `system.buffOnlyInDungeon`, on by default; off restores the old always-on behaviour) and an old world's permanent modifiers are purged on login. **The window can be moved**: `U` toggles edit mode, the arrow keys nudge it (Shift = 10 pixels), `Home` resets it, `End` cycles the corner, and with chat, the inventory or the pause menu open it can be dragged with the mouse. Eight key mappings under Controls, category "Multiverse: System"; client config `anchor`, `offsetX`, `offsetY`.
- **The Soul Forge, the new way to make an Avatar** (`docs/avatar/av4_ui.md`). A craftable altar block (`nusmp:soul_forge`, needs a Genesis Core to craft). Using it locks you in place (transient modifiers, a crash cannot trap anyone), draws a circle of light, and after four seconds opens a full-screen creator: five round category buttons (Identity with a 3D die over the stat roll, Race and Appearance, Traits with a sample line, Skills with a Unique and an Ultimate slot, Aptitudes) and your Avatar in the middle reacting live. Aptitudes are either hand-picked at a **permanent magicule tax** or rolled for free by the server with a slot-machine reel. Finalize sends only choices; the server re-reads your reserves, validates them and pays only at the birth beat, so every cancel path (closing the screen, taking a hit, dying, logging out, walking away) takes nothing. The birth is a beam, a camera shake and a first line. 30 aptitudes and 42 skills are data files (two reload listeners), plus an **Instant Skill Awakening** (a d100 below 5 plus your luck, or certain when paid). Config `nusmp/nusmp-avatar-soulforge-server.toml`.
- **The Genesis Core is craftable** (it could only be given or dropped before): netherite, a diamond block, a nether star, a totem, a heart of the sea, an echo shard, an enchanted golden apple and a dark rukh shard. Every Avatar eats one, so this is the price of one Avatar. Both recipes ship unconditionally; a datapack can remove them.
- **The Avatar entity rebuilt** (`docs/avatar/av4_ai.md`): a native Tensura subordinate (a tamable base, same entity id and NBT keys, so old Avatars load), a 32-slot inventory (hands, armour, eight trinket slots, pockets; sneak and click with an empty hand), a weapon AI that picks melee, bow, crossbow, mage or shield by what it holds, a looting AI, a skill loadout it presses like a player, evolution, an autonomous naming and NPC party, independent delving, `/avatar follow|stay|delve|recall|share|party|release`.
- **The framework of the arc characters** (`docs/arc/core.md`, no characters yet): the roster, one friendly NPC entity, a dialogue and story chain, Charter Grimoire rows for bosses, a spawn egg and `/multiverse arc ...`. The bosses, the Seven Deadly Sins, the DanMachi characters and the ally NPCs come in 1.60.0.

### REPLACED (the owner asked for these)
- **The old dungeon is gone** (`docs/labyrinth/mega_v2_prune.md`): the Spire layout of 1.35.0, the whole Living Dungeon (its cave dimension content, tiers, ecology, Golden City, Variable Core, sentient rooms, immune system, Maw, food web, the two floor arenas) and the legacy gates and Maws. Config removed: `nusmp/nusmp-dungeon-server.toml`, `labyrinth.engine`, `mega.layout`, `mega.legacyGates`; `/multiverse dungeon ...` is gone except `/multiverse dungeon relic ...`. The blocks, items and creatures the Mega-Dungeon, the Hub, the economy, the relics or a test still use stay registered, as do the dimensions `nusmp:labyrinth` and `nusmp:living_dungeon` (inert; a player found in the Living Dungeon is carried out), so old worlds still decode. Removed blocks become air and removed items vanish when an old chunk or inventory loads. Goliath and Charybdis keep their ids and are summoned by `/multiverse boss goliath|charybdis` until the arcs give them a home in 1.60.0.
- **The System** was Holy-road-only with permanent modifiers; it is now everywhere in the dungeon with transient ones (see above). The old `abyssalToo` key stays in the file and is ignored.
- **The creation of an Avatar** is the Soul Forge. The Genesis Core used alone only shows a hint (`avatar.coreUse = "item"` lets the core start a creation on its own again) and `avatar.creationUi = "classic"` brings back the four-page screen, which is kept.
- **Naming** now adds its tax to the tax the Soul Forge already charged (capped at 90 percent) instead of overwriting it, and a Soul Awakening no longer refunds the forge's tax of a forged Avatar.

### KEPT
- The Hub, both roads, the Directional Lock, the Rukh flow, the standard gear, the Guardian, the Crucible, the economy, the encounters, every room and pool of 1.54.0 and 1.55.0, the old banded floors when `floors.perSector` is more than 1, the classic Avatar screen and every classic payload, the stat roll, races, personalities, appearance, outcomes and the Yandere handling.

### Notes for the owner
- A world that already opened its roads keeps its sectors as they were (no world is renumbered); the floor model applies to a road that is opened now, so a new world or a road not yet opened uses it.
- Chosen Unique and Ultimate skills of the Soul Forge make an Avatar skip the three-day betrayal roll (`avatar.chosenSkillsSecure`, on by default). Tensura 2.0.1.3 registers no Ultimate skill of its own, so the Ultimate slot holds this mod's Ultimates and the sins; the in-game self-test `avatar.forge_skills` names any id that does not resolve.
- Party lanes and FTB Teams, the 16 new themes (Cursed Archive, Holy Church and more) and the arc bosses and NPCs are still being built and arrive in the next releases.

## [1.57.0] — Fix: the Mega-Dungeon is now really the default dungeon

In 1.55.0 and 1.56.0 the config default of `mega.layout` was still `"spire"` (a leftover from the build-up): the Gates, Maws and `/multiverse labyrinth` led to the old Spire, and the new dungeon was reachable only with the `/multiverse mega ...` commands or after setting `layout = "mega"`. The default is now `"mega"`: the Overworld Gateway leads to Floor 0 (the Sanctuary Hub) and its gates to the Holy and Abyssal roads (`hub.enabled`). The Spire is kept: set `mega.layout = "spire"` to route back to it.

**If you already ran 1.55.0 or 1.56.0** the config file `serverconfig/nusmp/nusmp-labyrinth-mega-server.toml` of your world was written with `layout = "spire"` and keeps it: change it to `layout = "mega"` (and restart or `/reload` is not enough for server configs: restart the world), or delete the file so it is rewritten with the new default.

## [1.56.0] — Lucius: the chest gem reveal clip and a clean stage change

The owner sent the Lucius Zogratis god-tier brief again. Compared with the mod (rule 5), nearly all of it already exists since 1.45.0 and is kept as it is (`docs/lucius_god.md`, which maps every item): the three stages with a full health reset and the invulnerable change, the theatrical lines, the hit cap, percent true damage, the anti-regeneration aura, the relic EMP, Djinn severance, magicule starvation, anti-flight gravity, spatial disorientation, ultimate reversal, the Checkmate counter and the Time Stasis Traps. Two things of the brief were missing and are new.

### NEW
- **`chest_gem_reveal`**, a one-shot Lucius animation (1.8 s) on both bodies, the human and the divine form: a crouch, then the chest thrown out and the arms spread wide while the glow swells (the divine form opens its wings too). It plays once, when the chest gem opens in the last stage (the rising edge of the synced gem flag), and settles back to the idle pose. A model without the clip simply skips it. Built in `tools/gen_zogratis_lucius.py` (previews: `lucius_base_chest_gem_reveal`, `lucius_divine_chest_gem_reveal`), played by `ZogratisPose` (new `Frame.gemOut`, tested).
- **A stage change cleanses Lucius**: every harmful effect on him ends when the next stage begins (the brief's "clear debuffs"). Before, only the players were cleansed.

### KEPT (every number the brief names stays a config value the owner already tuned)
- The hit cap is `luciusHitCapPct` (2.0 here; the brief says 2.5) and the aura radius `luciusAuraRadius` (14 here, eased in 1.46.0; the brief says 30). Both are in `nusmp/nusmp-lucius-god-server.toml`; they were not changed because the owner eased them on purpose in 1.46.0.
- The Java 17 / mixin wording of the brief does not apply: the mod runs on Java 21 and every mechanic is an event hook or a gated call in the existing classes.
- The brief file ends in the middle of its section 5 ("The Checkmate ..."): the Checkmate counter exists since 1.45.0; if more was meant after that, it did not arrive.

State: the animation was checked in the headless render preview only; nothing was run in the game.

## [1.55.0] — Floor 0 and the two roads: the Sanctuary Hub, Holy and Abyssal floors, the System, the Rukh flow, standard gear

Ships together with 1.54.0 below (the Mega-Dungeon itself); 1.54.0 was never released on its own. **State:** written without a whole-project compiler; CI is the first real compile. Pure logic is covered by JUnit tests that ran locally in a small shim, the whole tree was type-checked against API stubs, and a CI smoke test boots a headless server with `[smoke] [strict]`. Nothing has been run in the game. Docs: `docs/labyrinth/mega_floors.md` (the brief against what existed, decisions and their WHY) and one `docs/labyrinth/mega_<part>.md` per part.

### NEW
- **Floor 0, the Sanctuary Hub** (dimension `nusmp:sanctuary`, biome `nusmp:sanctuary_plains`): a safe, buildable plains world. Only passive animals spawn, no structure of any other mod generates, a protected plaza (arrival point, notice pavilion, fountain, the Gate of Return home) and two polarity gates. Built by its own `ChunkGenerator` (`nusmp:sanctuary`): 3D simplex noise for the plains, the **Holy Spire** (a tiered tower, trial chambers by a 3D Wave Function Collapse around a guaranteed spiral stair) and the **Abyssal Chasm** (a pit with caverns by a polar 3D WFC around a guaranteed ramp); both roads are proven walkable by a search in the tests.
- **Two roads** from one dungeon dimension: Holy floors +1, +2 ... and Abyssal floors -1, -2 ... (two chains of sectors 300 000 blocks apart). A sector is ten floors; the Landing is its first floor and the Guardian's hall the last (every tenth floor is a boss floor). Floors are numbered by an even split of rooms by distance (`floors.banding = "even"`; `"arena"` is the brief's literal doorway-depth rule, which left about 3.6 of 10 floors empty in measurement).
- **Directional Lock** (`PlayerDungeonAlignment`, a data attachment): clearing floor +1 or -1 locks the player to that road; the other road's stairs, gates and chain travel refuse them, and a hard guard casts out a player who gets across anyway. Operators bypass it. Config `nusmp/nusmp-labyrinth-mega-floors-server.toml`.
- **The System** (Solo Leveling): a holographic client overlay (`nusmp:system_overlay`, key Y), per-floor quests, permanent stat rewards or a **Shadow Core** item that extracts the shadow of a defeated Holy enemy as a minion (new item `nusmp:shadow_core`).
- **The Rukh flow** (Magi): on Holy floors a Light cast does x2.5 damage for 1.5 s, a Dark cast is rejected (8% of max health, never lethal); the 105 magic families are classified in a data file (3 Light, 16 Dark, 86 neutral). The Abyssal road has no flow by default.
- **Standard gear**: Normal, Special and Rare pieces (ordinary vanilla items stamped with `nusmp:gear_grade`, Tensura engravings on Special and Rare weapons, magic resistance on Rare) drop without limit from the dungeon's monsters and appear in its chests (global loot modifier `nusmp:gear_chests`). They are not relics and not in the Order's ledger.
- **Gateway ruin guard**: survival and adventure players cannot mine or blow up the Overworld Gateway (a creative operator can; switch `labyrinth.gatewayUnbreakable`).
- Ten new advancements (Floor 0, the two roads, ten floors, the System, Arise, standard gear); event keys `mega.hub`, `mega.aligned`, `mega.floor`, `mega.gear`, `mega.system_quest`, `mega.shadow`, `mega.vessel`.
- Shared template tools: block states are checked against the game's own table (`tools/labyrinth/vanilla_block_states_1_21_1.json`), a static survival check (`mega_arch_check.py`), cutaway and first-person previews (`mega_shape_preview.py`, `mega_walk_preview.py`), a sector composer.

### REPLACED
- The destination of the Overworld Gateway: it now leads to Floor 0 first (`hub.enabled = false` restores the 1.54.0 way straight into sector 0). Leaving a road of the Mega-Dungeon returns to Floor 0.
- The Crucible of Choice offers **exactly three distinct Unique-or-better relics** (Unique, Legend, Mythical, Genesis) instead of 1 to 3 of mixed grades (`theme.offerCount` can restore the old shape); the relic taken decides the look and ruleset of the next ten floors.
- Threat follows the floor (monsters, loot, rest ambushes; the sector Guardian takes the threat of its last floor) instead of one number per sector.
- Next sectors wait for the Crucible (`mega.expandAfterVault`, default on): the pick releases them.

### KEPT (nothing removed)
- The 1.54.0 Mega-Dungeon, the Spire and the Living Dungeon (`mega.layout`, `labyrinth.engine`), the old Dungeon Gates and Maws, the vanilla-particle purge and `nusmp:light_rukh` (1.36.0), the Magic Stone and meat economy and the Vital Strike (1.36.0), all relics and the Order's ledger (the mod's existing low-grade named relics are still one-per-world).
- The guaranteed decennial **Metal Vessel** is built but OFF by default (`flow.vesselEnabled = false`): the newest brief says one top-tier relic per ten floors (the Crucible's).
- Normal gear carries no engraving ("Normal is plain"); making it light is a data-only change in `data/nusmp/mega/gear/tables.json`.

### Config and commands
- New server config files: `nusmp-labyrinth-mega-{floors,hub,macro,system,flow,gear}-server.toml` (plus `nusmp/nusmp-labyrinth-mega-system-client.toml`); `labyrinth.gatewayUnbreakable`. Commands under `/multiverse mega`: `floors`, `hub`, `macro`, `system`, `flow`, `gear`, `crucible`, `expand [holy|abyssal]`.

## [1.54.0] — The singular, expanding Mega-Dungeon

**State:** as 1.55.0 (never released on its own). Docs: `docs/labyrinth/mega.md` and `mega_core.md`, `mega_arch.md`, `mega_rooms1.md`, `mega_rooms2.md`, `mega_safe.md`, `mega_enc.md`, `mega_eco.md`, `mega_guard.md`, `mega_theme.md`, `mega_ci.md`.

### REPLACED
- **The default dungeon.** Dungeon Gates and Maws now lead into ONE persistent dimension, `nusmp:mega_dungeon`, built from vanilla blocks as a tightly packed tabletop-style layout of sectors (122 room templates on a 9-block grid, corridors, junctions, halls, caverns, safe zones, trap/puzzle/trial rooms, a boss chain and a vault per sector). The Spire (1.35.0) stays registered and is reachable with `mega.layout = "spire"`.

### NEW
- **Live expansion:** the generator assembles a sector from the template pools (deterministic, audited, saved, placed over several ticks) and grows the next one off the previous sector's dead end when its **Labyrinth Guardian** is cleared and the sector's Gatekeeper door (`kind=sector`) is opened with the Guardian's **Mana Core**; `/multiverse mega expand|status|regen|audit|plan|unseal`.
- **Dungeon Master:** D&D encounter tables rolled by threat, party size, noise and light, wandering bosses (`mega.enc`); **factions** and turf wars, faction drops (`mega.eco`).
- **Safe zones and rests:** Landings and safe rooms with seats, hearths and beds; short and long rests only there, no easy passive regeneration; a data-driven mod-compat processor swaps in Farmer's Delight and MrCrayfish furniture when installed (`mega.safe`).
- **Region themes:** the `nusmp:region_theme` processor restyles every room by swapping vanilla block families (11 themes) and the **Crucible of Choice** vault with its catastrophe (`mega.theme`).
- The Overworld **Gateway** structure (`nusmp:mega_gateway`) and an in-game self-test system read by a CI smoke test that boots a headless server (`tools/ci/server_smoke.py`, `.github/workflows/smoke.yml`).

### KEPT
- The Spire, the Living Dungeon, the old gates, the Sealed Archway trials, trap blocks, puzzle doors, relic pedestals and exit gates (reused as rooms), the Magic Stone and meat economy, the Vital Strike, and every relic rule.

## [1.53.0] — Fix: the blurry Avatar menu, and a guard so no screen can do it again

### FIXED
- The Avatar action menu was blurry because it called `renderBackground` by hand and then `Screen.render` called it again over the finished panel (since 1.21 that call blurs everything drawn before it). The panel is now drawn inside a `renderBackground` override, after the background. Same bug class as the questionnaire in 1.15.0.

### NEW (guard)
- `ScreenBlurGuardTest`: the build fails if any screen under `client/` calls `renderBackground` or `renderBlurredBackground` inside its own `render(...)`.

## [1.52.0] — Fix: the Avatar action menu text

### FIXED
- The menu that opens when you right-click your Avatar listed the name, race, personality and luck twice, and the extra lines ran over the buttons. The duplicated lines are gone, the panel is taller, and the list stops above the buttons.

## [1.51.0] — The Avatar creation system

**State:** written without a compiler; CI is the first compile. Nothing run in game. Docs: `docs/avatar/av1.md`, `av2.md`, `av3.md`.

### NEW (nothing replaced; the Devil Avatar boss is untouched)
- **Genesis Core** item (drops only from DanMachi dungeon boss rooms: first kill guaranteed, then a chance) opens the **creation GUI**: roll D&D stats on the server (4d6 drop lowest, or 5d6 drop two lowest when your total luck is above 10), pick a race from `data/nusmp/avatar_races/*.json` (15 shipped, connection conditions checked on the server), one or two of 14 personalities, design the look (hair, horns, wings, outfit, skin, aura, eyes), name optional.
- **The Avatar** (`nusmp:player_avatar`): follows and defends the creator. After 3 in-game days an unnamed Avatar without a unique skill rolls its outcome: Betrayal (30% minus luck), Soul Awakening (25% plus luck), Ordinary Existence. Naming it (Tensura-style: magicule exhaustion tax, permanent tax, +50 to +200% EP surge, evolution, Soul-Bond Lock) cancels betrayal. Betrayed Avatars hunt the creator across dimensions (hits capped, grace after each teleport).
- **Personalities and chatter:** 1386 hand-written lines, hybrid mixing, Yandere frenzy (burns its own health, cooldown x0.1, no magicule cost, jealousy and intercept goals, FTB squadmates exempt), and a fake-player caster so grimoire and Tensura magic can be cast by the Avatar.
- **Look:** layered renderer with 16 hairs, 8 horns, 6 wings, 12 outfits, tinted skin, aura ring, glowing eyes (red in a frenzy).
- Config: `nusmp/nusmp-avatar-server.toml`, `nusmp/nusmp-avatar-ai-server.toml`, `nusmp/nusmp-avatar-net-server.toml`. Command `/nusmp avatar ...`. Quest keys `avatar.created`, `avatar.named`, `avatar.betrayed`, `avatar.awakened`.

## [1.50.0] — Named mobs can carry and attune to relics

**State:** written without a compiler; CI is the first compile. Nothing run in game. Details: `docs/mob_relics.md`.

### NEW
- Sneak + use a relic on a named or owned mob (a goblin you named, a tamed monster): it takes the relic (weapons in hand, armour on its slots, the rest in a small pack), a relic that needs attunement attunes to the mob (3 at most), and the mob wears the relic's attribute passives, effects and resistances. Sneak + empty hand takes it back. The pack drops on death. Config `nusmp/nusmp-mobrelics-server.toml` (`enabled`, `namedOnly`, `maxCarried`).
- Not for mobs: relic acts, grade existence bonus and skill leases (they are written for players).

## [1.49.0] — Advancements and the FTB Quests questline

**State:** written without a compiler; CI is the first compile. Nothing run in game, and FTB Quests has never loaded the pack (written to its source format and checked with a validator). Docs: `docs/quests.md`, `docs/advancements.md`, `docs/quests_java.md`.

### NEW
- **369 advancements** in a "Multiverse of Anime" tab (start, 105 magic families, spells, bosses, relics, weapons, dungeon and Labyrinth, spirits, squads, world, challenges, 13 arcs). The 25 hidden Convergence ones are untouched. Custom trigger `nusmp:event` with about 55 hooks into the game (spell casts, relics, forge, sockets, Djinn, squads, bosses, arena, and more).
- **FTB Quests questline:** 22 chapters, 339 quests in three groups: The Journey, The Anime Arcs (13 main arcs in order) and Bosses and Challenges. Squads chapter on FTB Teams; boss kills credit the killer's whole team. Arcs whose bosses are not made yet are complete chapters with locked "coming soon" boss quests waiting on hidden `nusmp:future/*` advancements; a new boss unlocks its quest with `NusmpEvents.futureBoss(player, arc, boss)`.
- **Installer** `/nusmp quests status|install [force]|update|uninstall` (op): copies the bundled pack into `config/ftbquests/quests`, refuses to overwrite a foreign quest book unless forced (then backs it up), never touches other chapters on update. Config `nusmp/nusmp-quests-server.toml`.

## [1.48.0] — Every relic in hand as a 3D model, and the Clover robes in the anime style

**State:** written without a compiler; CI is the first compile. Nothing run in game. Details: `docs/relic_hand_models.md`, `docs/robe_anime.md`.

### NEW
- **3D relics in hand, on the ground and in item frames** for every relic that is not a weapon (240 relics): 83 signature models (the Infinity Stones and Gauntlet, Hand and Eye of Vecna, the Deck, Warren's Key, the Soup Spoon, the Cooking Pot, the lantern, both lyres, Horn of Leroy, collars, medallions, orbs, ten rings, bags, coins and more), 21 consumable models (jars, vials, flasks, a genie bottle, scrolls), garment bodies under the ornaments of chest relics, and data-driven hold styles (`assets/nusmp/relic_hand/transforms.txt`). The inventory keeps the 16x16 sprite. The 14 weapons you listed as flat already had meshes (they are older items kept as relics).
- **The Magic Knight robes look like the anime:** the chest piece is only the cloak (shoulder drape, long swaying back panel, squad emblem, clasp, collar); the helmet piece is a single accessory (Asta's headband for Black Bull, horns for the devil coat, a hood laid back for some, nothing for others); legs and boots draw nothing so your own legs show. 11 sets. Designs are from memory of the series; `docs/robe_anime.md` says which parts are canon and which invented.

### REPLACEMENT (old behind a switch)
- Client options `relicfx.handModels` (default on; off = the old flat form) and `relicfx.robeAnime` (default on; off = the 1.34.0 lofted robes). Old models and catalog lines are kept.
- The 1.34.0 object form of relic armour is now drawn by the new hand renderer.

## [1.47.0] — docs: the relic format

### NEW
- `docs/relic_format.md`: the card template and the definition format every relic is built from. No code changed.

## [1.46.0] — Fixes: crashes, Curios relics, Better Combat, Butoh, Rouge, Soul Corpse, and Lucius's arena

**State:** written without a compiler; CI is the first compile. Nothing run in game. Details: `docs/better_combat.md` (1.46.0), `docs/relic_fix_1_46.md`, `docs/exclusive/fx3.md`, `docs/lucius_arena.md`.

### FIXED
- **Crash "Not building!" in the player aura layer** (two crash reports): a painter held two vertex buffers and the second ended the first. All aura painting now goes through `LazyBuffers`, which re-acquires its builder at every vertex.
- **Relics did nothing in Curios slots:** `CuriosLink` shared one initialisation between two lookups, left one null, and then marked Curios broken for the whole session. Fixed, and a failure now only pauses Curios reads for 10 s. Also: Ring of the Mimic was missing from the charm slot tag, and 14 charms had no worn model (they are drawn now).
- **30 magics had no rune texture** (Soul, Soul Corpse, Song and 27 more attributes): generated.
- **Better Combat:** every weapon now uses only Better Combat's own presets and animations (no custom animations referenced; the old files stay on disk unreferenced). Root causes in `docs/better_combat.md`.
- **Soul Corpse spawned nothing:** the reanimation page was sealed behind mastery (now opened for every holder), an empty ledger did nothing (new bodies are conjured), puppets could spawn inside blocks and undead burned in daylight.

### REPLACEMENT (old behind a switch)
- Butoh dance is a passive for anyone with the magic, with a mana upkeep (`butoh.passive`); the page now toggles it off and on.
- Rouge rests on your head again (`thread.rougeOnHead`) and can be named with a name tag (or by using one while looking up).
- Lucius god-tier balance: true-damage tiers halved, caps and cooldowns eased, fewer clones, new `luciusDifficulty` (default 0.8) and scaling by player count.
- The Named corpse pages (Jimmy, Alfredo, Carl) are no longer locked to Rades.

### NEW
- **Lucius's arena** (`nusmp:zogratis_arena`) and the **Hourglass of the Final Hour**: hold right click 3 s to be carried there with allies within 8 blocks, and again to go home. Lucius can only exist in the arena (`luciusArenaOnly`, default on); the spawn egg, summon command and portals are refused elsewhere. Return Sigil block, `/zogratis_arena`.

## [1.45.0] — Lucius Zogratis, god-tier counter-mechanics

**State:** written without a compiler; CI is the first compile. Nothing run in game. Full design in `docs/lucius_god.md`.

### NEW (all behind `luciusGodTier`, default on; off = the 1.42.0 fight)
- Three stages, each a full health bar: the fatal blow is intercepted, health refilled (a third owner exception to the no-healing rule, next to Time Reversal and the Gates refill), the stage advances with theatrical voice lines to everyone in the arena. Stage 1 Time and Soul, stage 2 Gravity and Blood, stage 3 Spatial, clone swarm and the chest gem.
- Hit cap of 2% of his max health per blow (evasive teleport or counter when it triggers); his spells hit for a percent of the target's max health as true damage (never more than 40% in one blow, still under the 30%/s pressure cap), and drain the same percent of the target's magicule.
- Time Decay aura (20 blocks): no passive regeneration for players and pets; Relic Nullification EMP (10 s, nothing is unequipped); Spirit and Djinn Severance (12 s, reversible); Magicule Starvation field (never touches health); Anti-Flight gravity in the arena (creative off by default); Spatial swap when you launch a devastating attack; Ultimate Skill Reversal (cancels the activation, mirrors 6% of your max health); Checkmate Counter against channelled spells; Time Stasis Traps for players who spam dodges.
- Effects `nusmp:relic_nullified`, `nusmp:severed`, `nusmp:time_decay`; config `nusmp/nusmp-lucius-god-server.toml` with a switch per mechanic.

### Kept
- Every 1.42.0 chain and the old Swap Strike; the Gates refill stays off for Lucius (the stage change is the only refill).

## [1.44.0] — The exclusive casters: Vanessa, Spatial, Lucius, Rades, Kahono, Kiato, Nacht

**State:** written without a compiler; CI is the first compile. Nothing run in game. Per-caster details, WHY and unverified points: `docs/exclusive/{vn,sp,lz,rs,kh,kt,nf}.md`.

### NEW
- **Vanessa (Thread):** Rouge as a real unkillable thread-cat entity that runs to endangered allies and taps them; a fatal or 35%+ hit on the caster, pets, squad or chosen allies is cancelled and the target nudged aside, at a massive mana cost (Rouge unravels if it cannot be paid). New pages: Arresting Dark Weave, Dancing Doll recall, Thread Trap, Reinforcement / Mana Skin (toggle).
- **Lucius (Soul):** Paladin Conversion (3 s purification channel, buffed, loyal, halo and wings) and Paladin Recall.
- **Rades (Soul Corpse):** Reanimate, the named corpses Jimmy, Alfredo and Carl (roles invented), decaying stitched overlay, True Soul Corpse pact (cancels a death inside a window; a player already on the respawn screen cannot be revived in Minecraft).
- **Kahono (Song):** four song modes plus Crescendo, driven by Simple Voice Chat microphone loudness (optional dependency; hold V as a fallback without it).
- **Kiato (Butoh):** Dance state with unpredictable looping moves, evasion, shrunken hitbox, and the deflect dash.
- **Nacht (Shadow):** Shadow Travel (light below 4), Unite Equus and Felis, a Gallus call, armour overlays and `.geo.json` models for all four Devil modes.

### REPLACEMENT (the old is kept behind a switch)
- Rouge: the head-cat with a 12% dodge and a one-time death undo is replaced by the entity when `thread.rougeEntity` is on (default). Off restores the old behaviour.
- Spatial portal: the flat portal is replaced by a 3D animated one with a refracting shader, momentum through gates, and projectiles and items passing, when `spatial.portal3d` is on (default). Off restores the flat portal.

### Notes
- Magic merge generator (blend VFX, layers and models of parent magics) already exists since 1.27.0; not rebuilt.
- Butoh pages added at the end of its page list shift the universal pages after them by two mode numbers; ids are unchanged.

## [1.43.0] — Fix: part 4 relics could not be put into Curios slots

**State:** data fix, CI is the first load. Nothing run in game.

### FIXED
- 52 worn relics from the 1.41.0 batch (neck 6, hands 13, belt 2, charm 31) were missing from the Curios item tags (`data/curios/tags/item/{necklace,hands,belt,charm}.json`), so Curios refused them in every slot. The tags were last regenerated for 1.25.0; `tools/relics/gen_curios_tags.py` was not rerun after waves 20 to 30. It has now been, and **it must be rerun after every relic wave** (`python3 tools/relics/gen_curios_tags.py --check`). Entries are `required: false`, nothing existing was removed.

## [1.42.0] — Lucius Zogratis, final-arc overhaul

**State:** written without a compiler; CI is the first compile. Nothing run in game. Design and reasons in `docs/lucius_arc.md`.

### NEW
- Three acts (above 65%, 30-65%, below 30%) with the act name on the boss bar; switch `luciusAnimeArc` (default on; off = the 1.37.0 Lucius).
- Combo chains (Checkmate: gravity pin, spatial blink behind, Chrono Stasis bubble; every harmful step telegraphed 12+ ticks), Soul Touch, the Soul Corruption effect (-10/-20/-30% max health, floor 4 hearts, 60 s), reversible turning of pets and summons for 20 s (max 6).
- Precognition bypass rules (multiple attackers, rapid hits, anti-magic weapons via tag , two high-tier relics), act 1 levitation and teleport-away, act 2 Time Reversal channel (interruptible; switch ), act 3 clones (3-5) and the chest gem hitbox (crit or anti-magic hit shatters it).

### REPLACEMENT
- Old charge-based Precognition is replaced in arc mode (kept when the arc is off). Lucius skips the Gates refill in arc mode; Time Reversal is a second, owner-requested exception to the no-healing boss rule.

## [1.41.0] — Relics of the World, part 4: 124 new relics

**State:** written without a compiler; CI is the first compile. Nothing run in game. Every card's translation is in `docs/relics_of_many_worlds_part4.md`.

### NEW
- **124 relics in 11 waves** (Wave20 to Wave30), from the 114 part 4 card images plus your Hand and Eye of Vecna and Deck of Many Things; one more image per card read for art, rules and rarity. 46 of them are 3D hand-held weapons (melee, staves and wands, four bows, a crossbow-lute, four shields) with Tensura engravings, size-class meshes and Better Combat profiles; the rest are rings, charms, masks and helms, gloves and gauntlets, collars and medallions, potions and the Deck.
- **Hand of Vecna and Eye of Vecna** (GOD, bonded pair: they graft and cannot be taken off, `/vecna release <player>` frees them; Eye: truesight, X-ray glow, five spell acts with a 5% "Vecna's Hunger" that never takes control; Hand: strength, cold blows, Touch of Death / Rimed Grasp / Skeleton to Jelly; set bonus when both are worn: poison and disease immunity, regeneration, safe X-ray, a Wish every 30 days).
- **Deck of Many Things** (GOD): a 22-card shuffled draw, at most 3 draws a game day, every card a bounded effect (no relic or ledger item is taken, nothing kills); the deck crumbles after the 22nd card.
- **The Infinity Gauntlet and six Infinity Stones**, Paradox, Warren's Key.
- Duplicates skipped: Quickling's Ivy (already in the mod).

### Also done in this release
- Weapon classes were added for the new weapons (`tools/relics/weapon_classes.json`), the size/orientation/display-preset tools were run over them, and four orientation false positives (Efreeti's Kusarigama, Rift Breaker, The Reaver, the Librarian's Maul) were reviewed and settled.

## [1.40.0] — The Relic Forge: upgrade, socket and engrave at a table

**State:** written without a compiler; CI is the first compile. Nothing run in game. See `docs/relic_forge.md`.

### NEW
- **Relic Forge** (`nusmp:relic_forge`, craftable): right-click it to open a menu that does what the off-hand sneak flows did, which Better Combat's off-hand handling had made unreachable: **Upgrade** a relic's tier with catalysts, **Socket** a Spirit or Devil Core, **Draw out** a core with the Empty Element Core (Cycle chooses the socket), and an **Engrave** tab that adds a Tensura engraving from an enchanted book to a mod weapon (up to 3 engravings added at the forge, never replacing one). It runs the existing rules (attunement, costs, cooldowns, the roll, a failure never destroys a relic) and edits the one relic stack in place, so the ledger sees the same relic. Items left on the table come back on close. A Rules entry for it appears in the Codex.
- The sneak-use flows are kept and still work.

## [1.39.0] — Better Combat: the swing animations now load

**State:** nothing run in game; the format was checked against Better Combat's own repository files. See `docs/better_combat.md`.

### FIXED
- **Weapons showed Better Combat's pose but played no swing animation.** The custom animations of 1.38.0 were written to `assets/nusmp/attack_animations/`, a folder nothing loads; Better Combat resolves every `animation` id through Player Animator's registry, which reads `assets/<namespace>/player_animations/`. They are now generated there (`tools/bettercombat/gen_animations.py`), in the same form Better Combat's own animation files use (one part and one axis per move entry, `isLoop` as the string "false", `returnTick` 2, `description`). The profiles in `data/nusmp/weapon_attributes` are unchanged (every parent and animation id was checked to exist). The old `attack_animations` folder is left in place, unused.

## [1.38.0] — Better Combat support for every melee weapon, with custom swing animations

**State:** written without a compiler or Better Combat to load it; CI is the first compile. Nothing run in game. See `docs/better_combat.md`.

### NEW
- **A Better Combat profile for all 116 melee weapons** (`data/nusmp/weapon_attributes/<id>.json`, generated by `tools/bettercombat/gen_attributes.py`): parent, reach matched to the weapon's size class, two-handed where it is, and our own combos for greatswords (sweep, back sweep, slam), katanas (draw, rise, thrust), rapiers (three lunges), daggers, axes, hammers, dadao, whips and the twin pairs (both halves). Hand-written profiles for the Genesis Demon-Slayer, Elsdocia and the 22 Djinn weapons. Weapons of the other classes keep Better Combat's own combo for their parent.
- **10 custom attack animations** (`assets/nusmp/attack_animations/`): greatsword slam / sweep / back sweep, katana draw / rise / thrust, rapier lunge, axe chop, twin cross, whip lash.
- A build test fails when a melee weapon has no profile, so a new weapon cannot be added without one (run `python tools/bettercombat/gen_attributes.py`).
- Audit: weapon on-hit effects run from the normal damage path, not from click events, so a Better Combat swing still triggers them.

### CHANGED
- The 12 older profiles keep their `parent` and `range_bonus`; some gained attributes. Without Better Combat nothing changes: the files are ignored.

## [1.37.0] — The Codex stays ours, updates itself and learns your spells; bosses lose regeneration and Unique/Ultimate skills

**State:** written without a compiler; CI is the first compile. Nothing run in game. See `docs/codex.md` and `docs/boss_rules.md`.

### REPLACEMENT
- **The Great-Sage "Analysis complete" overlay on Tensura's own Skills windows is off** (new client config `ui.tensuraOverlay`, default false; the old code is kept). Analysis text now appears only in the mod's own menus (Codex, Multiverse Status, Four Kingdoms, Questionnaire, Grimoire Slot, Compatibility Codex, the page-unlock toast).
- **Bosses no longer regenerate and no longer use Unique or Ultimate skills** (`nusmp/nusmp-boss-rules-server.toml`: `stripRegeneration`, `banUniqueUltimate`, `forbiddenWords`): regeneration/healing skills and effects are refused, removed on join and every 100 ticks, healing in combat is cancelled, and a cancellable skill-event veto stops forbidden skills. The old skill-lending code stays behind the filters. Exception on purpose: the Gates refill of the Zogratis bosses (your earlier request) stays, switch `refillAtGates` (default true).
- **Lucius's spell chooser** is replaced by a cooldown-managed combo planner (`luciusComboAi`, default true): four casts of distinct roles (spatial, offensive, defensive or control) and one heavy magic cast; no repeats inside cooldowns. The old chooser is the fallback.

### NEW
- **The Codex builds itself from data**: every folder `assets/<ns>/codex/<section>/` becomes a tab and every JSON in it an entry (title, text, discovery keys, icon, order, remove), other packs can add or override, F3+T reloads; generated tabs for Blocks, Entities, Magic attributes and Effects read the registries each time the book opens; a Rules tab (13 stock rules with live values) and a **Learned Spells tab** (the pages you have opened, grouped by magic, with cost, cooldown and what each does; sealed pages show as ???). The tab column scrolls.

## [1.36.0] — D&D layer of the Labyrinth and the Rukh particles

**State:** written without a compiler; CI is the first compile. Nothing run in game. See `docs/labyrinth.md` (D&D section) and `docs/rukh/r1_core.md`.

### NEW
- **Traps and puzzles** (Spire side rooms, `docs/labyrinth/f1_traps.md`): the Pitfall Tile (a floor tile that gives way to a spiked, dark cell), the Snuffer Glyph (Darkness, snuffs torches and refuses new lights near it), Sigil Plates + Riddle Stone + a third Gatekeeper door kind `puzzle` (open it by pressing the plates in the order the stone shows). Three new rooms: `side/pit_room`, `side/dark_room`, `side/puzzle_room`.
- **Monster economy** (`docs/labyrinth/f2_economy.md`): hostile monsters of the Labyrinth drop physical Magic Stones/crystals and monster meat; no vanilla XP orbs.
- **Dungeon hunger and gloom**: standing in the dark without a light darkens and weakens you; hunger drains 1.5x; low food slows you.
- **HP buffer and Vital Strike** (`docs/labyrinth/f3_vital.md`): Labyrinth monsters have 2.5x health; a heavy hit (18% of their max health) or four hits with a relic of Rare grade or higher is a Vital Strike that removes at least 35% of their health. Bosses excluded.
- Config `nusmp/nusmp-labyrinth-dnd-server.toml` (every switch above).
- **Dark Rukh and Light Rukh particles** (`nusmp:dark_rukh`, `nusmp:light_rukh`): bird-flock sprites (ink-black flock and glowing cream flock), 15-25 tick life, translucent, budgeted (`RukhFx`, at most 96 per tick per level). The Djinn Equip now gathers Rukh toward you.

### REPLACEMENT
- **Vanilla particles removed from relics, equipment and active abilities**: all 731 files of the scope in `docs/rukh/scope.txt` (relics, relic waves, Djinn, weapons and items, spells (`MagicType` and the magics), skills, charter grimoires, Nexus relics) now emit Rukh particles only, through `RukhFx`/`RukhClientFx`; large spell bursts are capped (12 per call). A build test fails on any vanilla particle in that scope. Not touched, on purpose: bosses, the dungeon ecosystems and ambience, animals/entities, world blocks, and the Time Magic VFX (`book/TimeBook.java` and its layer).
- The asset path is `assets/nusmp/...`, not `tensura_black_clover` (the mod id is `nusmp`).

## [1.35.0] — The Labyrinth: Jigsaw dungeon architecture (gate, spire, trials, seals, vault)

**State:** written without a compiler; CI is the first compile. Nothing run in game. Master document `docs/labyrinth.md`; every file's WHY in `docs/labyrinth/*.md`.

### REPLACEMENT (owner's request: the cave dungeon generation is replaced; the old one stays registered, rule 2)
- **Dungeon generation**: the Living Dungeon's noise caves are no longer where the Maws lead. `labyrinth.engine` (`nusmp/nusmp-labyrinth-server.toml`, default `labyrinth`) routes Maws and `/multiverse dungeon enter` to the new Labyrinth; `legacy` restores the old dimension. The old dimension, blocks, creatures, ecosystem, floor arenas and Nexus stay registered and loadable.
- **Relics of Many Worlds are exclusive to the Labyrinth** (`labyrinth.relicsExclusive`, default true): no vanilla chest, no mimic outside a dungeon dimension; vault chests, Relic Pedestals and boss drops only. A build test keeps relics out of every recipe and other loot table.

### NEW
- **Dimension `nusmp:labyrinth`**: a void sky; **Labyrinth Spires** (structure `nusmp:labyrinth_spire`, set `nusmp:labyrinth_spires`) built by Jigsaw from the chained pools base → ascent 1-4 → Warden hall → Boss Peak → Treasure Vault → crown; side chambers (trials, treasuries, corridors, balconies, a wildcard adapter for other mods' rooms), caps so no path dead-ends.
- **Dungeon Gate** (structure `nusmp:dungeon_gate`, set `nusmp:dungeon_gates`): a ruined Black Clover arch or a floating Solo-Leveling ring on the Overworld surface (`WORLD_SURFACE_WG` heightmap, `beard_thin`), in vanilla surface biomes and optional `c:` convention biome tags (Biomes O' Plenty, Terralith). Walk into the gate plane to enter; the Exit Gate on the arrival island brings you back; a fall into the void returns you to the island.
- **Trial chambers**: the Sealed Archway seals every doorway with Magic Barriers when a player enters, spawns the chamber's mobs (data in the template), and lifts the seal when they are dead; abandoned trials reset.
- **Boss seals**: Gatekeeper Doors (Warden kind: a Shadow Key dropped by the Floor Warden mini-boss; Boss kind: opened when the Peak Altar's floor boss dies). The Peak Altar spawns a boss from its roster (Dante, Vanica, Zenon, the Floor Warden) when the room is entered.
- **Treasure Vault**: `nusmp:chests/dungeon_relic_vault`, six Relic Pedestals (`nusmp:chests/labyrinth_pedestal`, one relic each, taken by hand), the `nusmp:relic` loot entry type (grade ranges, ledger-safe, pairs give both halves).
- **Processors**: `nusmp:biome_palette` (masonry adapts to the surrounding biome through the NeoForge data map `nusmp:labyrinth_palette`; inside the Labyrinth it mirrors the Overworld biome above the gate) and `nusmp:magicule_veins` (glowing veins, denser toward the Boss Peak and Vault).
- Blocks: Labyrinth Bricks/Tiles/Pillar/Glyph/Lantern, Magicule Vein, Labyrinth Gate, Labyrinth Exit Gate, Sealed Archway, Magic Barrier, Ward Rune, Spawn Glyph, Gatekeeper Door, Peak Altar, Relic Pedestal. Items: Shadow Key. Entity: Floor Warden.
- Commands: `/multiverse labyrinth locate|enter|leave|here|palette`.
- Tools: `tools/labyrinth/` (NBT writer, template DSL, generators for the gate, the spire and the textures). Opt-in datapacks in `docs/labyrinth/`: `vanilla_dungeons_off` and `labyrinth_wildcard_example`.

## [1.34.0] — Wands, grips, tooltips, Djinn weapons, armour build, boss effects and second health bar

**State:** written without a compiler; CI is the first compile. Nothing run in game.

### NEW
- **Djinn Half/Full Equip weapons**: 24 real temporary weapon items (light + dark) with two acts each, a safe loan/restore of the displaced hotbar item. `docs/djinn_weapons.md`.
- **Armour build**: all 11 Magic Knight robe sets, 16 more armour relics, the 5 transformation modes and the dungeon relics / charter grimoires drawn as relic-style 3D models, a generic fallback for future armour, armour engravings. `docs/armor_build.md`.
- **Boss second health bar** (`PhaseRefill`): every Zogratis boss refills to full at the 100% mode (Gates), shielded while it fills; bar tint glows. Hook for other bosses.
- **Boss effects**: telegraph and strike effects for every move of Dante, Vanica, Zenon, Lucius; new layers for the Devil Avatar, Goliath, Charybdis, God of Order, Zagred, Commander and Juggernaut. Eight new late-phase moves; health buffs on the four. `docs/boss_vfx_buff_b1.md`.
- **Compatibility Codex** is now a grimoire-style item and screen (the written book stays).
- Tooltips shown on relics in Curios slots, worn relics all drawn (toggle respected), `relicfx.hideArmourRelics`.

### FIXED / CHANGED
- **Weapon grips**: Windcutter, Tripolar Sword, Flamecutter, Encircled Blade were held by the blade; flipped.
- **Sizes**: class table made larger; Elsdocia bigger. **Wands** 0.55-0.85 -> 0.8-1.2 blocks; the Wand of Bubbles 0.67 -> 1.0.

### REPLACEMENTS
- Robe sets render with the library model for players (GeckoLib kept for mobs/stands/option off); look-only relic armour models upgraded to signature models. Nothing removed.

## [1.33.0] — Tensura No Index compatibility pack and the Compatibility Codex

**State:** written without a compiler; CI is the first compile. Nothing run in game. See `docs/compat/README.md`.

### NEW
- **Compatibility data pack** `nusmp_tni_compat` for Tensura No Index (0.71.0): built into the jar and switched on only when `tensuranoindex` is loaded, and also as a standalone zip `docs/compat/multiverse_x_tensura_no_index.zip` for a world's `datapacks` folder. It adds low-chance Tensura No Index loot (phase dust, name slips, Canalis relic, Philosopher's Stone) to our Library Ruins and Grimoire Tower chests and to our eight bosses, and puts our eight bosses and their seven into the `tensura:no_max_ep_plunder` tag (all optional ids).
- **Compatibility Codex**: a written book of what has compatibility with a live Loaded / Not installed status per mod (creative tab, `/multiverse compat book`, `/multiverse compat status`).

### Finding about the other mod's own bridge pack
Its bundled pack does not take effect: it has no `global_loot_modifiers.json`, targets loot tables of ours that no longer exist (`riven_remake`, `marquis_remake`), names a removed item in its loot table, and puts its tag in a misspelled folder. Ours repairs the tag and the chest loot; nothing is rolled twice. We do not edit their jar.

### Not covered
Their 15 Toaru codex skills (we have no data hook for a skill codex), their relics other than the Philosopher's Stone (not registered items), grimoires as loot.


## [1.32.0] — Ability Selection window: the magic circle goes behind it

- The anime overlay on Tensura's Ability Selection window drew its magic circle on top of the window, so its lines ran across the skill names, the slots and the panel. The circle is now drawn before Tensura's screen (behind it); Tensura's panel covers it and only the part outside the window shows. The corner brackets and the Great Sage readout are unchanged. Applies to the ability, mode and category windows.
- If the corner brackets do not appear, Tensura's panel bounds could not be read; the circle is then centred on the screen. Tell me and I will read the bounds another way.


## [1.31.0] — Hotfix: second first-launch config crash

- **Fixed the same crash as 1.29.0 in the new `nusmp/nusmp-relicfx-client.toml` (1.30.0).** `relicfx.quality` used `defineInList(List.of(...))`; with no file yet NeoForge checks the missing value (null) against that list, `List.of(..).contains(null)` throws and the whole config load aborts, so other mods crashed reading their unloaded configs (SkyFracture). It is now a string with a validator accepting `low`, `medium` or `high`. Every other config of the mod was checked: none uses a list check any more.


## [1.30.0] — Weapon size and orientation, true pairs, worn relic models, tiers, sockets, boss DPS cap, Elsdocia

**State:** written without a compiler; CI is the first compile. Nothing run in game. Design notes (each with a 'Why' per component): `docs/weapon_scale_orientation.md`, `docs/relic_pairs.md`, `docs/relic_visuals.md`, `docs/relic_tiers_and_scaling.md`, `docs/relic_sockets_and_evolution.md`, `docs/boss_dps_budget.md`, `docs/elsdocia_rebuild.md`.

### REPLACEMENT (old kept or reversible)
- **Weapon orientation and size** (38 weapons): Sorrow's Edge, Astralaria, Axe of the Exile, Leviathan Axe, Random Axe of Charity, Hunger and Doom Hammer faced the wrong way (head toward the wielder) and are mirrored; 14 axe, hammer and cleaver heads are enlarged (hand axes ~0.34 blocks across, battle axes ~0.5); 18 short weapons raised to their class length. Every edit is recorded on the mesh (`# nusmp_fix`) and reversible with `tools/relics/apply_weapon_fixes.py`.
- **Per-game safety net**: `WeaponRenderer` now normalises each mesh as it loads (turns a tip-down mesh over, mirrors a head that points at the wielder, scales up anything under 60% of its class minimum) and logs one line per correction. Add a weapon and it is right even if the mesh is wrong. `orient manual` opts out.
- **Twin Hook Swords, Whirling Blades, Twin Swords of Deflection** are true pairs: a right half (the old id) and a `_left` half, each its own 3D blade, obtained together, one pair per world, with an off-hand second blow (60%, PvP-capped). Old worlds get the missing left half once on login. Per-blade damage lowered so a pair lands near the old single item.
- **Worn relics** get real 3D models (about 85 models, ~65 signature relics such as the Tiny Duck Crown, Circlet of the Phoenix, the dragon circlets, unicorn crowns) with grade effects (rim glow, shimmer, orbiting motes, rune ring, halo, particles) and a quality option `relicfx.quality`. Armour relic art got a wear coat and a glow channel.
- **Elsdocia** rebuilt from the reference (fractured crystal blade, club inlay, bronze guard) with a pulsing glow, held glitter, and a model json that now actually uses the 3D mesh. The old version is kept as `elsdocia_legacy`.
- **First-person, ground and item-frame scales** of long weapons re-run.
- Closed grimoire hip pose (already in 1.27.0) kept.

### NEW
- **Tier ascension**: relics rise through the seven Tensura grades with a sneak-use catalyst ritual (data component `nusmp:tier`, no new item ids): Devil's Core and Genesis Seed are new catalysts, Tensura ingots are used for the lower tiers. Stats, act power, costs and cooldowns scale with caps; failure never destroys the relic.
- **Aura scaling**: relic weapon damage grows with the player's max magicules and with awakening (capped lower against bosses, through the existing damage caps).
- **Sockets**: 15 Cores (`spirit_core_*` for six elements, `devil_core_*` for nine devils) bound by sneak-use give a passive buff and an active ability; socketed relics glow in the element colour with ambient particles; tier LEGEND and above uses the Genesis look. `/multiverse relic socket|unsocket|tier`.
- **Boss damage-per-second cap** for every mod boss (6% of max health per second by default, `nusmp/nusmp-boss-budget-server.toml`): damage and direct health changes are truncated, so true damage and `/kill` cannot one-shot a boss.

### Verify in game
Everything visual (worn models, enlarged heads, mirrored weapons, the Elsdocia mesh, left-hand pair meshes), the pair login grant on an old world, the ritual and socket flows, boss fights with the DPS cap, and the particle budgets.


## [1.29.0] — Hotfix: first launch crash

- **Fixed a crash on the first launch after installing 1.27.0 or 1.28.0.** The new `nusmp/nusmp-ui-client.toml` declared the menu theme with `defineInList(List.of(...))`; when the file does not exist yet NeoForge checks the missing value (null) against that list, `List.of(..).contains(null)` throws, and the exception aborted the loading of every config. Other mods then crashed reading their own unloaded configs (seen as Tensura No Index `TreeSeal` and `SkyFracture.tick`). The theme is now a plain string with a validator that accepts only `anime` or `classic`. If you hit this crash, update to this build; deleting the `config` folder entries is not needed.


## [1.28.0] — Review fixes for 1.27.0

- A wiki magic inside a merged magic keeps its own colour, so it no longer draws as Air.
- The 64 merged skills are registered last in `NUSkills`, so no existing skill's registry order moves.
- A failed profile build can no longer change which magics count as restricted; merged skills are not forgotten if the world data fails to load; the merged lookup is a map; the magic audit test cannot fail the build over a missing resource.
- A merged book reports its dominant parent magic instead of Flame in the grimoire page code.
- Discovery: relics placed straight into a Curios slot count as found; the first sync no longer flashes an empty cache; a bad packet length cannot throw; the skill read cannot throw out of the tick handler.
- GUI: the page-unlock toast no longer flashes opaque at the start and end of its fade; the Codex caches its per-frame strings and honours `ui.motion=false`.


## [1.27.0] — Merged magic, a safe magic framework, the anime GUI, discovery, the cast-hold fix

**State:** written without a compiler; CI is the first compile. Nothing run in game. Design notes: `docs/magic_merge.md`, `docs/magic_framework.md`, `docs/gui_theme.md`, `docs/discovery.md`, `docs/wiki_magic_vfx.md`.

### NEW
- **Magic merge generator**: `/multiverse magic merge <a> <b> [<c> [<d>]] [name]` (plus list, info, remove, grant, revoke, audit). Two to four existing magics become a brand-new magic with a blended spell list, blended VFX (every parent's own effect plus a composite layer), a blended temporary armour layer and a baked 3D emblem. Definitions are saved in the world and synced; the parents are never changed. Up to 64 per world.
- **Magic framework** (`core/magic/profile`): a `MagicProfile` for every magic with safe defaults, a registry that never returns null, an audit (test, server start, `/multiverse magic audit`) and a runtime `SafeCast` guard that contains a failing cast, logs it once and falls back to a generic effect, so a new magic type no longer needs edge-case fixes.
- **Discovery**: items, relics, spells, pages and creatures stay hidden (`???` or a silhouette) until a player finds or unlocks them. Existing owners keep everything (migration on first login). Config `discovery.showAll`.
- **Anime / Tensura GUI** (`ui.theme` = anime or classic): translucent glass panels, animated rune magic circles, Great Sage style analysis text; restyled Codex, Multiverse Status, Four Kingdoms, grimoire slot, questionnaire, relic tooltips, a page-unlock panel and a Great Sage readout on Tensura's ability selection window.
- **Wiki magic armour auras** for the 30 wiki magics (Guard page).

### REPLACEMENT (old kept where stated)
- **Wiki magic VFX** (`WikiMagicLayer`): a documented table maps the 30 magics to seven groups with their own texture, blend and shape (Sandstone sits in the shards group), null-safe with a GLOW fallback.
- **Held cast key**: the spell circle no longer strobes. The cause was a new circle every 4 ticks plus a body-animation restart on every press and fizzle. It is now one continuous circle that refreshes while held and fades out (`CastHold`); a tap behaves as before.
- **Closed grimoire** sits closer to the body (hip pose right 0.27 instead of 0.42, slightly lower).
- `MagicType.restricted()` now uses names instead of hard-coded ordinals (same eight values); `WikiBooks.color()` no longer throws for a wiki magic without a colour.
- The classic GUI drawing is kept behind `ui.theme = classic`.

### Verify in game
Everything visual (circle, armour, GUI mock-ups were rendered with a PIL re-implementation, not the game), the merged cast end to end, the hold-cast key behaviour with ManasCore, the page-unlock overlay, discovery sync on a server.


## [1.26.0] — Djinn review fixes

- A chained Half Equip hit (Baal) on a player is capped at 6 like a direct hit, also for a Dark Djinn.
- Trust and assimilation modifiers are re-applied on respawn and login, so a Djinn owner who died keeps them.
- Docs: a vessel destroyed for good leaves its Djinn bound; the owner frees it with `/multiverse djinn release`. The sheath orientation fix (1.25.0) reverts in `DjinnArmorLayer.sheath()` by scaling `(1/16, 1/16, 1/16)`.

## [1.25.0] — Boss overhaul, Charter Grimoires, relics part 2, unique and Dark Djinn

**State:** written without a compiler; CI is the first compile. Nothing run in game. Built from the owner's MAS prompt (`neoforge_mas_prompt.md`), the 143 card images of "Relics of the world" parts 2 and 3, the Magi picture references and the owner's fixes list. Design notes: `docs/boss_overhaul.md`, `docs/relics_of_many_worlds_part2.md`.

### NEW
- **Mod Boss Global Buff Engine** (`boss/`): permanent Tensura barriers, regeneration and theme skills on this mod's seven bosses only (namespace-checked), `bosses.globalBuffs` / `bosses.buffMultiplier` config. Lucius gets maxed pools, passives and three new telegraphed moves (Megiddo, Dimension Cutter, True Darkness); real nullification skills are replaced by capped damage cuts so he stays killable.
- **Charter Grimoires** (`charter/`): seven books (Dante, Vanica, Zenon, Lucius, Devil Avatar, Goliath, Charybdis Spawn). A boss drops its book once per world (`ModWorldDropData`, `has_dropped_charter_grimoire_<boss>`), first claim wins and is saved at once; holding or wearing a book lends its skill set temporarily (never `usurper`, never removes anything). `/multiverse charter status|give|reset`.
- **Animated boss bar** for the mod bosses (phase colours, flames, shine, shake on heavy damage, shatter on phase change); every other bar is drawn like vanilla and falls back to vanilla if anything fails. Client option `bossbar.animations`.
- **Worn renderers** for Dante's Gravity Crown (head), Zenon's Spatial Ring (arm) and the Artifact Mimic (belt, GeoLite model with bite), with their relics and rare drops from Dante and Zenon.
- **Relic bows and crossbows** (`RelicBowItem`, `RelicCrossbowItem`, `.bow()`/`.crossbow()`): vanilla draw timing, pull/charged/spent mesh states, acts on sneak+use and the worn-relic key. Genesis and five-leaf item layers with a holder-flag sync.
- **Boots slot** (`RelicSlot.FEET`, looks Boots/Sandals/Greaves) with a painted worn layer.
- **158 relics in 12 waves** (8 to 19): 59 weapons (all with 3D hand models and Tensura engravings, three real crossbows), 17 head and boots, 17 back and hand items, 17 neck and charm relics, 17 pouches and charms, 17 bags, 14 scrolls and consumables. Reviewed waves are listed in `docs/relics_of_many_worlds_part2.md`.
- **Dark Djinn**: the Dark Rukh Shard (dropped by the Blood-Red Commander, Devil Avatar and Lucius at 15%, vault chests 2%) darkens a bound Djinn; Holy Water or `/multiverse djinn dark off` purifies it. Stronger Maso and Extreme Magic, a heavier price (upkeep, assimilation, trust cap 60). Black-and-gold look with thorn halo, brow eye crest, rukh feathers, veins, dark bust, first-person arm and HUD tint.

### REPLACEMENT (old kept as fallback where stated)
- **Djinn Half and Full Equip looks**: each of the 12 Djinn now has its own helm, wings, weapon, back piece, tail, halo and particles; the old shared rig stays in the repo as the fallback.
- **First-person display** of 35 long weapons (`tools/relics/display_presets.py`): they no longer fill the view. Third person is untouched. A hand-tuned model can opt out with `"nusmp_display_preset": "manual"`.
- **Boss bars** of the mod bosses (the vanilla bars of every other entity look the same).
- **Lucius**: his profile and move list are extended; his old 20 moves keep their indices.

### FIXES
- **Dying with a Djinn vessel no longer takes the Djinn off.** The owner keeps the bond and the vessel's binding; only the running phase ends.
- Relic summons are discarded when the server stops and when they load back from disk (they were saved untracked and stayed forever).
- Review fixes across the new waves: damage caps against players, mayfly/game-mode restores, duplication loopholes (Satchel, Bianca refund, pouch nesting), unique relics refused inside pouches and bags (so the Order can count them), state-mesh skins fall back to the weapon's skin, stack-state changes no longer replay the equip animation.

### Verify in game
Everything. In particular the boss-bar reflection into `BossHealthOverlay`, worn renderer placement, bow/crossbow draw, the Djinn assets (about 20 MB of new textures), the numbers of the buff engine, Dark Djinn balance, and `gen_curios_tags.py` slot tags.

## [1.24.0] — Relics of Many Worlds and the Djinn

**State:** written without a compiler; CI is the first compile. Nothing run in game. Built from the owner's 78 card images (87 distinct cards), the Magi Djinn guide and the Tensura equipment rarity guide.

### Replacements (owner request: "remake the 16 in my mod to work with this new system")
- **The 16 existing items** (Quickling's Ivy, Magebane Longsword, Magebane Shield, Bolt Thrower, Brooch Pin, Club of Rot, Crossbow of Swift Death, Doom Hammer, Weapon of Resurgence, Hand of Providence, Infernal/Devil Contract, Prism Blade, Permafrost Sabre, Cyclone Rapier, Bloodbound Katana, Thundercleave) now carry a Tensura grade, attunement, the abilities of their cards and the uniqueness rule. Item ids, sprites, engravings and old techniques stay registered. Bloodbound Katana: undead and constructs no longer feed the blade. Devil Contract is named **Infernal Contract**, gains four contracts and the Damned curse, and its hand model is the card's scroll (the old book mesh is kept as `devil_contract_book`). Boreal Blades = the Permafrost Sabre + Cyclone Rapier set ability (Fusion).
- 15 of the 16 are now **unique**: a second copy is retrieved by the God of Order (a 10-minute census runs first in existing worlds).

### New
- **Seven Tensura grades** (Normal, Special, Rare, Unique, Legend, God, Genesis) with grade colours, glow and particles, EP lift, attunement (3 at a time), passives, actives with magicule/aura, EP, cooldown and per-day costs, a Use Worn Relic key (V), and a tooltip that wraps, shrinks and pages so it never leaves the screen.
- **70 new relics** in seven waves (weapons and staves with 3D models; charms and cloaks; headwear, gloves, belt and drinks; amulets and pendants; armors and robes). Card abilities became real mechanics; what base Minecraft cannot do uses lent Tensura skills (checked against the Tensura id list), Tensura stats, or an invented mechanic. See the docs for each card.
- **The Order**: one copy of each relic per world; a second copy summons the **God of Order**, who retrieves it (not farmable, no loot); works with chests, shulkers, ender chests, Lootr per-player chests, mobs and item entities. Commands `/multiverse relic order ...`.
- **Loot and Mimics**: unissued relics appear in dungeon-type chests (Lootr-safe through the ledger) and drop from Mimics (any mimic entity).
- **The Djinn**: 12 Djinn Seals, a one-owner-per-Djinn ledger, a binding ritual into a Legend-grade vessel, household sharing, four phases (Lesser Summon, Half Equip, Full Equip/Maso, Extreme Magic), per-Djinn armor drawn as render layers, HUD and keys (J/K/H). A player holds only one of Black Clover Spirit, Devil Contract or Djinn; Astralis is the multi-bond exception at a price. Magoi = Tensura magicules.
- Commands `/multiverse relic ...`, `/multiverse djinn ...`. Mesh loader accepts smoothed per-vertex normals (`qn`).

### Honest list
Everything is unverified in game: relic abilities, all 3D looks (previews only), the God of Order fight, the Djinn render layers and first-person arms, networking, balance numbers. Heavy meshes (Catstaff about 7,000 quads, each Djinn armor 3,500 to 4,900) may cost frame time. Many Tensura skill, effect and damage ids are looked up at run time and skipped silently if absent. Admin grants bypass the one-bond rule.

## [1.23.0] — The floor arenas: Goliath's Pit (Upper Catacombs) and the Charybdis Basin (Deep Waterways)

**State:** written without a compiler; CI is the first compile. Nothing run in game: no arena built, no boss fought. Charybdis' model is rough. **All new** (nothing replaced).

- **Arena cells.** About 8 percent of the non-core cells of the Upper Catacombs and the Deep Waterways build a 64-block arena instead of nothing (the Variable Core's four zones are unchanged; two zones appended to the Nexus framework: `GOLIATH_PIT`, `CHARYBDIS_BASIN`). Admin: `/multiverse dungeon nexus zone goliath|charybdis`.
- **Goliath's Pit** (Floor A): a pale stone-brick colosseum sealed in bedrock, three gates, a Treasury behind a mana gate. **The Goliath** (1500 health) rises from the seal; Ground Slam, Twin Stomp, Roaring Shockwave, Bedrock Fist, Seismic Line, Rubble Fall, Bedrock Quake at 60 percent power, a cracked Gates form at 25 percent. Its fall starts the Treasury Collapse.
- **The Charybdis Basin** (Floor B): a drowned, flooded circular basin with kelp-wrapped pillars, prismarine and sea lanterns, a dry Treasury behind a mana gate. **Charybdis Spawn** (1100 health) surfaces when a player nears the dais: Magicule Scale Volley (parry with a shield or the Magebane parry window, or strike a scale to send it back for about 4 percent of its health), Tentacle Sweep, Whirlpool, Beak Lunge, Summon Megalodons (real Tensura megalodons, at most 4), Tidal Crush, Maelstrom of Scales at 60 percent. Water conducts lightning as before.
- Both pools hold the four relics of the Sentient design; floor bosses leave Magic Stones through the Sentient death rules.
- Commands: `/multiverse boss goliath [rise]`, `/multiverse boss charybdis`; spawn eggs. 
- **Honest list:** Charybdis collapse leaves its water standing, which pours into the caves; the flooded plan, the deflect rules, the Goliath rise and every fight are unverified in game; the Charybdis art is rough (thin fins, undefined head). With `dungeon.sentient=false` a Goliath kill still leaves one carcass block.

## [1.22.0] — The Sentient Dungeon: wall births, the immune system, ash and Magic Stones, two relic slots, the Blood-Red Commander, the Devil Avatar, Collapse v2

**State:** written without a compiler; CI is the first compile. Nothing run in game: no wall birth seen, no Juggernaut woken, no boss fought, no relic worn; every number and look is a first estimate. Built from the owner's "Technical Design Document: The Sentient Dungeon".

### Replacements (the owner's design replaces these; the old code stays in the repo and runs again with `dungeon.sentient=false`)
- **Ecosystem spawning -> wall births.** With `dungeon.sentient` on (default) nothing in the Dungeon breeds, hunts or sleeps by itself any more: the food web (`population`, `WildDriver`) is switched off. Every room a player enters is rolled once and, if populated, its walls crack and birth a capped group (Catacombs: goblins, slimes, hound dogs [the Kobold stand-in]; Waterways: lizardmen, aqua slimes, water spirits; Underworld: lesser devils and Dark Disciples; never more than 8 a room; refill after 30 minutes).
- **Carcasses -> ash and Magic Stones.** Dead creatures turn to ash and leave Tensura Magic Stones/crystals by tier; 12 new rare materials drop (4 percent, plus Looting).
- **Wild Magic Surge** of the Gambler's Page now aggroes the immune system (the 1.21.0 collapse trigger stays for `sentient=false`); its mana toll now persists through relog and death.
- **Relic slots.** All Relics move from ring/charm/back/belt to two dedicated Curios slots `dungeon_relic` (never more than two work). Relics worn in the old slots return to the inventory at the next login.
- **Treasuries and vaults** hold the four relics of the design (Band, Sheath, Page, Amulet); Chalice and Mantle stay in the game but are no longer placed. Minor pedestals never carry a twin of the central relic.
- **Collapse wording and guards.** "[Server] The Dungeon wails in agony! The floor is collapsing!"; the guard waves become a frenzied horde born from the walls (caps 24 alive, 6 per exit, 56 total), six waves.
- **The Monarch -> the Blood-Red Commander.** Two phases (50 percent and 25 percent), forced summoning of minions, three new telegraphed arts (Lunge, Cross, Executioner's Arc), red look; rule update in place (not gated by `dungeon.sentient`).

### New
- **The immune system.** Threat from hammering unbreakable walls (4), blasting them (1 a block) and casting massive spells (cost c percent adds c*c/10), decaying 1.5 a second; the walls tremble at half the limit, at 100 a **Juggernaut** is born (health x4 up to 1024, damage x2.2, boss bar), cooldown per player, at most 3 alive; boss rooms and Nexus volumes are sealed from passive threat.
- **Amulet of the Juggernaut's Blindness** (masks mana signature; curse Muffled Mana halves natural mana regeneration). Use Relic key R casts the Gambler's Page from the relic slot. Attunement (10 s sneak) now resets if you move more than a quarter block or are hurt.
- **The Devil Avatar** (Avatar of Lucifero / of Megicula): Underworld Gate floor boss with gravity (Ceiling Pull, Floor Crush, Inversion Field) and fast curses (Hex Volley, Dread Brand, Curse Nova, Shadow Step); killing it starts the Treasury Collapse. Halls built before this version get one after `/multiverse dungeon nexus reset`.
- **Collapse v2:** Spatial Surge (a 2 s tear, then a throw of 8-24 blocks toward safe ground, never lethal; off with `dungeon.hazards=false`).
- New commands: `/multiverse dungeon sentient status|birth|threat|juggernaut|rooms forget`, `/multiverse boss avatar [lucifero|megicula]`. New server config: sentient, roomPopulation, roomRebirthMinutes, maxBornPerPlayer, juggernaut, juggernautThreat, juggernautCooldownMinutes, stoneDrops. New tags `nusmp:dungeon/born_*` and `juggernaut_*`.

### Honest list
Unverified in game: wall-crack visuals and births, how Tensura's brain mobs react to the driver, Juggernaut behaviour, every boss fight, the Curios slots with the real mod, the Amulet's effect on Tensura's regeneration attribute, the 3D look of the Avatar and Amulet (previews only). The 12 materials are plain sprites without 3D hand models. The Avatar and the Commander rework are not gated by `dungeon.sentient`. With 4 treasury relics the fifth pedestal is left empty.

## [1.21.0] — The Variable Core: the Procedural Dimensional Nexus, hidden vaults, delving gear, five Relics and the Treasury Collapse

**State:** written without a compiler; CI is the first compile. Nothing run in game: no zone was ever built, no boss woken, no relic attuned; every number and every look is a first estimate (see the end for the honest list). Built from the owner's design document (`living_dungeon_complete_tdd.md`), translated from Forge 1.20.1 to NeoForge 1.21.1. **Replacement (owner request):** the static Golden City is no longer built by itself: the deepest floor's core cells now pull one of four zones from the multiverse. The 1.19.0 city code, its Altar and Aurelian Core stay in the repo and are the heart of the Golden City zone (a city built by an older version is adopted, never built over). Everything else below is **new**.

### The Variable Core (design section 5)
- **A Nexus builder** (`dungeon/nexus`): when a player in the Dungeon comes within 56 blocks of a core cell (the deepest tier, 128 x 128 blocks), the cell builds itself as one of four zones chosen by a stable hash of the cell (the server and the clients agree on it): lazy, resumable after a restart, budgeted per tick, loaded chunks only, written through the Dungeon guard. Admin: `/multiverse dungeon nexus where | build | zone <monarch|underworld|mirage|golden> | reset`. The first player into a core cell breaks its seal: "[Server] An immense Mana presence is felt as a Spatial Nexus seal is breached. <name> walks the <zone>." The deepest tier is now called **The Variable Core**; its fog, particles and ambient sounds follow the zone.
- **The Monarch's Vault** (Solo Leveling): a colossal hollow obsidian hall piled with gold, artifacts and bones (nothing lootable, nothing breeds), a Treasury behind a mana gate, and one towering boss asleep on the dais: the real Tensura **arch daemon**, grown to 4800 health. It wakes when someone comes within 18 blocks, hits it, enters the Treasury or takes the central relic. Five telegraphed moves (Domain Slam, Shadow Rain, Summon Shadow Soldiers (real lesser and greater daemons), Soul Rend, the Monarch's Authority), three phases at 66% and 33%. When it falls the Nexus collapses.
- **The Underworld Gate** (Spade Kingdom): a dark gravity-warped ruin round a vast Gate with the Treasury behind a mana gate; gravity zones that press down, let go and flip on a slow visible cycle (telegraphed four seconds ahead, never lethal); a Gatekeeper daemon, lesser daemons and **Dark Disciples** channelling Lucifero, Megicula and Beelzebub at 10 to 40 percent of a Devil's power. (`DarkDiscipleEntity.spawnFree`: new, for disciples that serve a place, not a boss.)
- **The Tempest Mirage**: a twisted overgrown illusion of a monster village (plaza with a banner, town hall, 18 houses, fake houses that dissolve into ambushes) full of mutated Tensura orcs, lizardmen, slimes, goblins and hound dogs under a **hive-mind tactical AI** (scouts that raise the alarm, tanks, flankers, skirmishers, slimes that ring and slow, wounded members that fall back; it learns where you shoot from and splits a clumped party). Every change of the hive's state is announced; damage per blow and per second is capped.
- **The Golden City** (Delicious in Dungeon): a pristine sealed cavern biosphere (golden and azalea great trees, glow berries, waterfalls, moss meadows, house-size mushrooms) round the 1.19.0 city, with apex and legendary predators over herds of grazers, and a **Biosphere cycle** that shifts and regrows the garden near you (flowers bloom and wilt, vines grow and retract, moss spreads, groves sprout). New block Golden Leaves.
- Every zone has a **Treasury behind a mana gate** with minor relic pedestals and exactly one **central** relic: taking it (or killing the Monarch) collapses the Nexus. Because the Dungeon is unbreakable, every zone opens **ways in** from the caves (an open iron door keeps the flooded caves out) and retries while players are near.

### Hidden vaults, Descent Gates and spatial distortion (design sections 3 and 4)
- **Illusion Stone and Illusion Deepslate**: they look exactly like the rock, have no collision, block light and cannot be washed away or seeped through by water. Tag `nusmp:illusion_stones`.
- **Hidden vaults** are carved lazily next to the caves behind an illusion wall (resumable, bounded, written through the Dungeon guard): the **Puzzle Vault** (nine plates, a hinted order, iron bars over a minor relic or a food cache), the **Nutrient Garden** (moss and Nutrient Blooms) and the **Guardian Vault** (a buffed tier-3 Tensura mob named Vault Guardian over a minor relic). **Descent Shrines** hold the Descent Gates (extra scope: the design gave nothing that places gates, and the lantern needs gates in the world).
- **Descent Gate**: step into it (or use it) and you arrive on the next floor at the same x/z through a matching gate; the way back is a rising gate. Deep to Core only above a core cell whose Nexus is built. A failed attempt costs nothing.
- **Spatial distortion**: Warp Traps lie in distorted pockets (a barely visible rune; throws you 8 to 24 blocks away, dizzy), gravity pulses warn with a spiral and then lift or slam (never damage), and blocks you place in a pocket are refused ("Space here rejects what you build."). The Band of the Spatial Anchor ignores all of it; `dungeon.hazards = false` turns it off.
- **Nutrient Bloom** and **Nutrient Nectar**: a flower that ripens slowly and gives a rich, safe food.
- Admin: `/multiverse dungeon vault where | build [puzzle|nutrient|miniboss|gate]`, `/multiverse dungeon gate where`.

### Delving gear and organ extraction (design section 4)
- **Ki-Resonance Lantern** (3D in hand, four flame states): off-hand lantern fuelled with Magic Stones, shards, crystals and slime (tag `nusmp:lantern_fuel`). Its flame is amber, turns **blue** facing an illusion wall within 14 blocks and **red** facing the nearest descent gate within 96 blocks. Recipe: iron, glass and a slime ball.
- **Anti-Bird Compass** (3D in hand, 32-frame icon): a rare drop (4% + 1.5% per Looting) of avian creatures killed by a player in the Upper Catacombs. In the Dungeon the needle points at the nearest cluster of life (densest chunks by biomass), spins wildly inside a pocket of warped space.
- **Organ extraction**: with the Butcher Cleaver the height of the click on a carcass picks the cut (upper flank: organs, a Venom Gland from basilisks and spiders, a Magic Stone from anything above tier 1; middle: the prime meat as before; lower: bone meal or leather). New item **Venom Gland**; spider carcasses are a new carcass kind.

### The Treasury and its five Relics (design section 5)
- **Relic Pedestal** and **Mana Gate** blocks. The gate opens for 5 seconds near a Mana Zone or Magic Sense and never shuts on someone in the doorway. Taking a **central** relic collapses the Nexus.
- Five relics, each working only worn (a Curios slot, or the off-hand without Curios) and **attuned** (hold in the main hand and sneak for 10 uninterrupted seconds; at most 3 at once; release by sneak-use, dropping it or `/multiverse dungeon relic release`; death breaks every attunement):
  - **The Glutton's Chalice** (charm): raw monster meat becomes a safe full stew and for minutes shuts out suffocation, hot floors and magicule radiation. Curse *Symbiotic Hunger*: drains hunger and magicules after three unfed days.
  - **Mantle of the Scavenger** (back): apex predators ignore you. Curse *Prey's Weakness*: physical blows do nothing to tier 2 and 3, and taking it off brands you with a 30 s Pheromone Mark.
  - **Band of the Spatial Anchor** (ring): immune to the Dungeon's spatial traps. No curse.
  - **Devil-Bound Weapon Sheath** (belt): charges from parried or blocked magic; at 100 the next melee strike releases a cross-dimensional Anti-Magic slash. Curse *Mana Siphon*.
  - **The Gambler's Grimoire Page** (off-hand): a random overpowered spell of five, 60 s rest. Curse *Wild Magic Surge*: a hidden d20, a 1 backfires.
- Curios: tag edits for charm, back and belt and a new ring tag. Commands: `/multiverse dungeon relic give | attune | release | status`.
- **Visuals**: the lantern, compass, chalice, sheath and page are real 3D models in hand (previews only); the mantle and the band are sprites.

### Dungeon Maw portals (design section 2)
- A Dungeon Maw now **manifests** in the Overworld as a plain stone **tower** (5 x 5, 8 to 11 high, a root-plugged doorway, a ladder inside, a battlemented deck), **ruins** (a half-sunken chamber with broken walls, fallen columns and rubble, roots over the breach) or an **isolated gate** (two pillars, a lintel, roots across the frame). A stable hash of the place and the biome picks it; moss and cracks follow the biome. If the picked shape does not fit the ground, the other two are tried, and the 1.17.0 plain mouth is kept as the last fallback.
- The root mechanic is unchanged (the mouth cannot be entered until roots are cut; at least 8 roots always stay). When a Maw closes only its roots and the Maw vanish: the stone stays as ruins.
- Built safely, since the Overworld has no Dungeon guard: loaded flat-enough ground only, nothing but grass, leaves and natural ground in the way, never in water or round a creature, footings under low columns, a hard cap on writes and a rollback of the whole patch if anything fails.
- **New broadcast wordings** (owner's text, still behind the `broadcast` config): "[Server] A spatial distortion has materialized. A new Dungeon Tower (Ruin, Gate) has breached the <Biome> biome near (x, z)..." and "[Server] A localized famine in the <tier> has caused a mass predator die-off." The closing line is unchanged.
- Admin: `/multiverse dungeon maw open [tower|ruin|gate|hole]`.

### The Treasury Collapse (design section 6)
- Taking a Nexus's **central relic**, killing the Monarch, or a Wild Magic Surge backfire inside the Dungeon starts a **three minute collapse** (`DungeonCollapseEvent` answered by `CollapseManager`); one per 96 blocks; saved and resumed after a restart. The cell is marked COLLAPSED at the start: it is never rebuilt, breeds nothing, and Descent Gates refuse it.
- "[Server] The Mana Zone has destabilized! The Nexus is collapsing!" Players inside get a title, the clock and the way to the nearest exit over the hotbar. Biomass and oxygen of the footprint are held at 0 (thin air).
- 3:00 to 2:00 cracks and dust only; then the stone comes down as falling blocks, bottom-up, from the far side towards the exits (bounded per tick, at most 240 in the air, vanishing where they land so rubble never walls a corridor). The 7 blocks round every exit stand until the end and get only single telegraphed blocks (at most 3 damage, none in the last 5 seconds). Anyone under the front is warned 4 seconds ahead.
- A **Root Gate** opens at each way out. **Five waves of mutated guards** (real roster mobs, tier 2 then some tier 3, named and outlined, announced by portal light) come out of the exits: at most 10 alive, 3 per exit, 24 in all; they never go for creative or spectating players.
- At 0:00 the Nexus is wiped in bounded passes and whoever is still inside is **expelled** with 75% of their maximum health in damage (never lethal: half a heart is always left; `LETHAL` switch in `CollapseExpel`) and Magicule Poisoning III for two minutes.
- A collapse outside any standing Nexus (a Wild Magic Surge in the catacombs) is a **pocket**: the same clock, guards and expulsion, rubble rains but no terrain is removed. Admin: `/multiverse dungeon collapse start | stop [all] | status`.
- The Dungeon guard now lets falling blocks spawned by the mod's own code (inside `DungeonGuard.internal`) join the world; every other gravity block and TNT stays frozen.

### Replacements and what is new (CLAUDE.md rules 2 and 5)
- **Replacements (owner request):** the static Golden City is no longer built by itself, the Variable Core zones do it (the old city code, Altar and Aurelian Core stay and are the Golden City zone's centre; an old city is adopted); the Maw's opening and famine broadcast wordings (new text); the deepest tier's label ("Golden City" to "The Variable Core"; the enum name is kept for saves). The 1.17.0 hole stays as the Maw's last fallback.
- **New:** everything else in this release. Nothing was removed.

### Not verified (honest list)
- Nothing was run in game and this is the first compile (CI). No zone has ever been built, no boss woken, no relic attuned, no collapse run; every number is a first estimate.
- The Tensura mobs are brain-driven (SmartBrainLib): the Monarch's shadow soldiers, the Mirage hive, the Underworld servants, the Vault Guardians and the collapse guards are driven from outside (target, navigation, strikes); a brain may undo a formation order between two passes. Damage per blow and per second is capped regardless.
- The ways in to each zone are cut from nearby caves; a cell with no cave near it may stay closed until a player brings one close. The vault and relic density is generous and meant to be tuned.
- `FallingBlockEntity.disableDrop()` and a few API calls were written from the dumps and memory; CI is the check.
- The look of the three Maw manifestations, the zone interiors and the five relics' 3D models were only checked in previews.
- Variable Core volume above y=-40 (roof gardens, skywalks, domes) now counts as the core tier (`DungeonTier.CORE_TOP = -26`).

## [1.20.0] — The Zogratis bosses: Dante, Vanica, Zenon and Lucius

**State:** written without a compiler; CI is the first compile. Nothing run in game: no boss was ever spawned, so every number (health, damage, cooldowns, telegraph timing) is a first estimate. All **new**; nothing replaced. The request was phrased for Bedrock JSON packs; this mod is a NeoForge Java mod, so the bosses are Java classes plus GeoLite models in this repo (see `docs/zogratis_bosses.md` for the file map).

### How to fight them
- Spawn with `/multiverse boss dante | vanica | zenon | lucius | triad` (ops) or the spawn eggs in the creative tab. `triad` brings the three Dark Triad rulers of the Spade Kingdom together; when one falls the others rage (+10% power).
- **The Percentage Power System** (`entity/zogratis/PowerCurve`, `ZogratisBoss`): each boss draws out its devil's power as its health falls: 20% at the start, 40%, 60%, 80%; at 25% health the **Gates of the Tree of Qliphoth** open: 100% power and a transformation (the Triad become partial devil hybrids with new models; Lucius takes his divine form). From 60% power the boss's mana is unbound. The boss bar shows name, devil and percentage.
- **Fair by design:** every move has a telegraph (at least 8 ticks), ultimates are spaced out and leave the boss exposed for 3 seconds, a single hit cannot skip a power step, damage scales with the victim's EP but is capped by the pvp hit cap. World damage (craters, rot, bone, domains) only happens with the `griefBlocks` rule on, is budgeted per tick, and every changed block is put back when the fight ends (also inside the Living Dungeon).
- **Dark Disciples:** elite followers infused with up to 40% of the boss's devil power (Lucifero: gravity slam; Megicula: weakening curse; Beelzebub: blink strike; Astaroth: slow-then-dash), capped, gone when their master dies, nothing dropped but XP.

### The bosses
- **Dante Zogratis (Lucifero, 1200 health):** Body Magic passive (a rate-limited mortal-wound regeneration pulse: cut by anti-magic or a burst of damage), Gravity Magic fields that slow, pin and crush, compressed rock sword volleys, 12 moves, and the Gravity Singularity ultimate (black spheres over telegraphed rings; bites terrain only with griefBlocks, restored afterwards).
- **Vanica Zogratis (Megicula):** Blood Magic lances, scythe and whip with blood drain (healing capped), summoned **Blood Beasts** (new minions), Curse-Warding **Curse of Decay** (new effect *Megicula's Decay*: weakness, cut healing, a growing bite; broken by leaving the sigil, anti-magic or a cleanse) and a spreading Rotting Field, 13 moves, ultimate Crimson Crown.
- **Zenon Zogratis (Beelzebub):** Bone Magic spears, blades and bone gardens, Spatial Magic portals and blinks, 11 moves, and **Spatial Mana Domination** (Absolute Space): a telegraphed cubic domain that severs mana: no grimoire spells (a check at the top of `GrimoireBook.castPage`), no Tensura skills (ManasCore skill events), spell damage cut to a fifth; weapons, items and movement still work; it can be left, and shatters if Zenon takes enough damage.
- **Lucius Zogratis (Astaroth, 3600 health, the endgame boss):** Soul Magic (soul drain, **Soul Purge** that strips Devil Union and attunement and cuts the Triad off from their devils, memory manipulation, resurrection of his clones), **Soul Paladins** (powerful mobs made loyal and immortal until their soul is cut with anti-magic/holy/soul damage or Lucius falls; new effects *Soul Paladin* and *Purified*), **Two Souls** (at 75/55/35/12% Julius Novachrono's will surfaces for 8 s: Lucius stumbles, takes more damage, the party is blessed), Time Magic (precognition dodges, light-speed steps, Chrono Stasis, Time Stop up to 3 s, Time Reversal, acceleration; the existing Time Magic effects are called, not changed), absorbed Gravity and assimilated Body/Blood/Bone through the siblings' own moves, **Grimoire Tower Access** (casts a real page of any magic, 'The towers answer'), realistic clones, 20 moves, four ultimates, divine form at the Gates.

### Look
- New GeoLite models, textures, glow layers and animations (idle, walk, run, attack, cast, cast_big, hurt, transform, death) from your reference images (`tools/gen_zogratis_triad.py`, `tools/gen_zogratis_lucius.py`): base and devil-hybrid forms of the Triad, Lucius human and divine forms (six wings, gear halo, antlers, floating golden grimoire), the Dark Disciple (four devil tints), the Blood Beast and the Soul Paladin. The faces and clothes are original pixel-art interpretations.

### Not done / unverified
- No loot drops, no boss music or custom sounds, no advancement; Lucius's Time Reversal rewinds only himself.
- Unverified in game: all balance numbers, the fight loops, the renderers, the ManasCore skill-event veto of the domain (a refused release of a channelled skill), and the look of every model.

## [1.19.0] — The Living Dungeon, polish: real Tensura mobs, Ice and Fire compatibility, unbreakable blocks, the Golden City, its own sky and sounds, meals that lend skills, a Maw reward

**State:** written without a compiler; CI is the first compile. Nothing run in game. Every part below is **new** except where it says **replacement**.

### Replacements (owner request: "not custom ones")
- **The Dungeon's creatures are now the real mobs of base Tensura** (and of Ice and Fire Community Edition when it is installed), not the custom ones. **Replacement:** the ecosystem no longer spawns the custom Dungeon Slime, Living Armor, Direwolf and Basilisk of 1.18.0; those classes, renderers and assets stay registered (old worlds may hold them, and they count as roster members and are the fallback if no roster mob exists).
- **Roster by entity-type tags** (`data/nusmp/tags/entity_type/dungeon/`: `tier1`, `tier2`, `tier3`, `legendary`, `grazers`, `aquatic`, `excluded`): every entry is optional, so a mod that is not installed is skipped and a modpack can edit the lists. Tier 1 holds slimes and small things, tier 2 the Armorsaurus (it takes the old Living Armor's place), Lizardmen, Orcs, hound dogs, ants and the like, tier 3 the Direwolf, Basilisk, Black and Knight Spiders, Blade Tiger, Giant Bear and more; Ice and Fire's Pixie to Hydra, Cyclops, Gorgon, Sea Serpent etc. sit in the same tiers (their ids are from memory: a wrong one is skipped, the log shows the real counts). Fire, Ice and Lightning dragons are **legendary**: one at a time, only where the chunk is rich in life, the fire dragon in the Vents, the ice dragon in the waterways, the lightning dragon in the Golden City. Bosses and story mobs are excluded.
- **Driven from outside** (`dungeon/wild/WildDriver`): Tensura's mobs think with brains, not goals, so a server sweep gives them the food web: hunger (with starvation), hungry tier 2+ creatures hunting a weaker tier within 16 blocks, tier 1 and grazers eating carcasses and mycelium, a full apex predator resting (and waking on hunger, damage or a player coming near), the same breeding gates as 1.18.0 (slimes where magicules are dense, tier 2 where there are slimes, apex where there is something to hunt). Births now stand on the floor nearest the players, not the highest one in the column. Their own AI keeps deciding about players; nothing new is aggressive to players.
- **Carcasses by kind**: Tensura slimes leave the slime carcass, the Armorsaurus the armor one, the Basilisk and Direwolf theirs, everything else the generic one. The Butcher Cleaver's Anatomical Cut marks any roster creature for an extra portion.
- `/multiverse dungeon spawn slime|armor|direwolf|basilisk` now spawn the Tensura equivalents; new `spawn mob <entity_type>` and `spawn custom slime|armor|direwolf|basilisk` (the old ones); `census` counts by tier.

### Unbreakable (owner request: "unbreakable by any means")
- **Every block of the Dungeon is unbreakable** (`dungeon/DungeonGuard`, config `unbreakable`, default true): mining (creative too; the crack never starts), explosions, mob griefing, pistons, axe/shovel/hoe changes, farmland trampling, and a mixin on `Level.destroyBlock/removeBlock/setBlock` and `LevelChunk.setBlockState` that catches mods, spells and skills that break blocks directly. Fire cannot take a protected block either. Carcasses, Dungeon Mycelium, fluids and fire are exempt on purpose (the ecosystem eats them). The mod's own builders (city, floor cutting, the Root Gate, spell blocks being taken back) run inside `DungeonGuard.internal(...)`.
- Side effects, on purpose: falling blocks and lit TNT do nothing in the Dungeon (they would copy blocks), placed sand hovers, `/setblock`, `/fill` and `/clone` are refused there (turn the switch off to edit), and a player who walls themselves in can use `/multiverse dungeon exit`.
- Not covered, honestly: writes below the chunk API (world generation, WorldEdit-style section editors), a protected block swapped for another solid block (spreading sculk, a spell turning stone to ice), and mods that drop items and then fail to remove the block. Mobs' griefing is off for every entity in the Dungeon, which also stops loot pickup and villager farming there.

### The Golden City
- **A real place** (`dungeon/city/*`): when a player in the Dungeon comes within 56 blocks of a city cell (`DungeonTier.isCityCell`, an addition), the city builds itself over a few seconds of ticks, resumable after a restart (`CitySave`): a sealed vault with a carved cavern, a broken outer wall with two sealed golden gates and up to three open iron-door ways in where a cave comes close (the Dungeon is unbreakable, so a city with no way in could not be entered), four avenues, a plaza with a glowing moat and a dais, 8 to 14 buildings (towers with stairs, halls, shrines, obelisks, arches, some ruined), lamp posts and chandeliers. The layout is deterministic per cell (`CityPlan`, pure and tested).
- **The Aurelian Altar** (new block): each player may claim one **Aurelian Core** from each city; using the Core in the air spends it and grants a 20 minute **Golden Ward** (no magicule radiation). 2 to 4 guards (Armorsaurus-class mobs of base Tensura) stand on the plaza. Nothing in the city is a chest.
- Admin: `/multiverse dungeon city where|build|reset`.

### Magic Sense, meals that lend skills, the Maw reward
- **Magic Sense blunts the city's radiation** (it builds only every other second, with a one-time hint); a Mana Zone or a Golden Ward shuts it out completely and lets it drain (`dungeon/RadiationShield.java`).
- **Cooked meals lend a Tensura skill for a few minutes** (`MealSkills`): Candied Slime Jelly = Magic Sense, Grilled Armor Flank = Physical Attack Resistance, Roast Basilisk Fillet = Poison Resistance, Roast Direwolf Haunch = Danger Sense. Taken back when the time is up; relogging, dying or restarting cannot make it permanent; a skill you already own is never touched. Every skill id is checked against the registry at run time.
- **Meals attune you to a second magic** (`MealAttunement`): Gel, Iron, Poison or Blood. While attuned your spell hits also carry that magic's rider, at most once a second per target. Tooltips and the action bar say what and for how long.
- **Maw reward** (`MawReward`): everyone who chopped a Maw's roots and stands within 32 blocks when it closes gets experience and 1 to 3 **Maw Fruit** (the faster the cut, the more). Maw Fruit feeds, gives a short Regeneration and +15% spell power for 3 minutes.

### The Dungeon's own sky, fog and sounds
- **Sky and fog** (`client/dungeon/DungeonSky`, effects id `nusmp:living_dungeon` in `dimension_type/living_dungeon.json`: **replaces** the Nether look it used): each tier has its own mood, blended smoothly: cold grey-blue dust in the Upper Catacombs, deep teal in the Deep Waterways, red-black smoke and embers in the Volcanic Vents, warm gold haze and gold motes in the Golden City. Lava, water, powder snow, Blindness and Darkness fog are left to the game.
- **Ambient sounds** (`dungeon/DungeonAmbience`): tier-specific vanilla sounds near each player, and a far growl when an awake apex predator is within 40 blocks.
- A custom biome `nusmp:dungeon_depths` (new chunks only; existing chunks keep their stored biomes) joins the two vanilla cave biomes.

### Not done
- Predator den structures and pack behaviour for the real mobs (Tensura's Direwolf spawns as a pack by itself); the custom Living Armor model was dropped on request (the real mobs are used instead).
- Everything above is unverified in game. Honest list: the biome file, the fog hook, the Level/LevelChunk mixins, whether Tensura's brain-driven mobs obey the driver (hunting, resting), Ice and Fire's ids and dragons, and the city's look.

## [1.18.0] — The Living Dungeon, stages 2 and 3: the food web, carcasses, the Butcher Cleaver and cooking

**State:** written without a compiler; CI is the first compile. Nothing run in game. The creatures' AI, the births and the harvesting have never been seen working; the Direwolf and Basilisk models were checked with the repo's headless preview only. All **new** (nothing replaced). The weapon is the Butcher Cleaver (3D model, engravings, Curios belt slot).

### The food web (stage 2)
- **Four creatures** (`dungeon/DungeonCreature.java` and subclasses, spawn rules in `DungeonEcology.population`): **Dungeon Slime** (tier 1, three sizes by growth: grazes the chunk's magicules, the mycelium and carcasses), **Living Armor** (tier 2, a mollusk colony wearing found armour: hunts slimes), **Direwolf** and **Basilisk** (tier 3, apex: the Basilisk's bite poisons). Each has a **hunger** (0-100) that falls with time: hungry predators hunt (`HuntForSustenance`: the nearest prey within 16 blocks, kill = hunger +50 and the chunk's magicules +20), a **full predator sleeps** and ignores everyone (`Sleep`), one that starves takes damage, and players are prey only to a hungry creature or to one defending its den (within 6 blocks of where it lives). Slimes flee when hurt.
- **Closed-loop breeding** (every five seconds, per simulated chunk): slimes are born where magicules are dense (each birth costs 40) up to what the air can feed; Living Armors appear where there are at least 4 slimes and the air is fit to breathe; predators come where there are at least 2 Living Armors. A chunk that held six or more and is now empty has **collapsed**: a server-wide broadcast. Biomass is recounted from the living each pass.
- **Nothing drops loot in the Dungeon** (config `noLoot`, default true; players excepted): what dies leaves a **Carcass** block (`CarcassBlock`, no block entity: kind, meat portions and decay stage are block states). Scavengers eat a portion at a time; left alone a carcass rots through three stages (about 3 minutes) and returns to the soil: its nutrition goes back to the chunk's magicules and a Dungeon Mycelium veil grows there, which slimes graze. Creatures from other mods that die there leave a generic carcass too.
- Config `life` turns breeding off. Commands (admin): `/multiverse dungeon spawn slime|armor|direwolf|basilisk`, `census`.
- **Models:** the slime and the Living Armor use the game's own slime and humanoid models with textures of their own (`tools/gen_dungeon_assets.py`); the Direwolf and the Basilisk are GeoLite models with walk, idle, attack and sleep clips (`tools/gen_dungeon_mobs.py`, `client/dungeon/*Renderer`).

### The table (stage 3, "Delicious in Dungeon")
- **Butcher Cleaver** (`item/ButcherArts.java`, Kind appended at the end): a cook's cleaver in a real 3D model; right-click a living thing in front of you for the **Anatomical Cut** (armour does not stop it, it bleeds, and a Dungeon creature cut this way leaves an extra portion); right-click a **carcass** to cut the meat out: the Cleaver finds the prime cuts (sometimes two); any other blade (sword, axe: the `nusmp:butchering_blades` tag) takes one cut; anything blunt, a pickaxe or a bare hand, **ruins the meat**. Tensura engravings: severance, sturdy, enervation.
- **Raw monster meat** (slime jelly, armor flank, basilisk fillet, direwolf haunch, monster meat) is **toxic** (Magicule Sickness) unless the eater has Predator or Gluttony; holy water or honey purifies it (shapeless recipe, `#nusmp:purifiers`) into plain safe food. **Cooked** in a furnace, smoker or campfire it becomes a meal that feeds well and **bends the wizard's magic for a few minutes** (`dungeon/MealBuffs.java`, read by `ManaLaw` beside the Signature): Candied Slime Jelly (spells cost 15% less, 5 min), Grilled Armor Flank (+5% power, 4 min), Roast Basilisk Fillet (+20% power, 3 min), Roast Direwolf Haunch (+10% power, speed, 3 min), Seared Monster Meat (plain). Temporary skills and secondary attributes from meals are not done.

## [1.17.0] — The Living Dungeon, stage 1: the dimension, its ecosystem, its hazards and the Dungeon Maw

**State:** written without a compiler; CI is the first compile. Nothing run in game. The dimension reuses vanilla's `minecraft:caves` noise settings (a stone cave world with a bedrock roof and floor and water at sea level) and was never loaded: if the game refuses the dimension file the Maw will say "the Dungeon does not answer". The design is `docs/living_dungeon.md` (the original Forge 1.20.1 design translated to NeoForge 1.21.1: data attachments instead of capabilities, a dimension instead of a biome modifier). All of this is **new**; nothing replaces anything. The creatures, carcasses and cooking are stages 2 and 3 (1.18.0, 1.19.0).

### New
- **The dimension `nusmp:living_dungeon`** (`data/nusmp/dimension/living_dungeon.json`, `dimension_type/living_dungeon.json`): an enclosed cave world, y -64 to 128, no sky. Nothing spawns in it by itself: natural, chunk-generation, structure, patrol and reinforcement spawns are cancelled (`DungeonEcology.onFinalizeSpawn`).
- **The ecosystem of every chunk** (`dungeon/EcosystemData.java`, a NeoForge **data attachment** on the `LevelChunk`, `LivingDungeon.ECOSYSTEM`): magicule (0-1000), biomass (0-400), oxygen (0-100). Chunks within `simRadius` (3) of a player tick every five seconds: the air comes back toward its ceiling (60 in the Volcanic Vents), the roots feed magicule and life eats it. Spells cast in the Dungeon spend the chunk's magicules and **flame magic burns its oxygen**.
- **The four tiers** (`DungeonTier`): Upper Catacombs (y >= 24), Deep Waterways (the flooded floors), Volcanic Vents (patches of 112 blocks: burn damage, thin air) and the Golden City (below y -40, in rare 128-block cells). Hazards (config `hazards`): **heat** burns anyone not fire-resistant or wet in the Vents; **thin air** (oxygen at 35 or less) gives *Suffocation*; **magicule radiation** in the Golden City builds *Magicule Poisoning* (maximum health -10% a level, five levels) unless you keep a **Mana Zone** up; **water conducts**: an electric hit on someone in water jumps at half strength to every swimmer within 6 blocks and slows them; fire and explosion damage burn the chunk's oxygen. The first player into the Golden City breaks its seal for the whole server (a broadcast, once).
- **Three mob effects** (`DungeonEffects`, with icons): Suffocation, Magicule Poisoning, Magicule Sickness (raw monster meat, stage 3).
- **Mined terrain grows back** (`DungeonSave`, saved with the world): stone, deepslate, ores and dripstone broken in the Dungeon return after `regrowDays` (default 2 in-game days), never while a player is within 6 blocks; a **Dungeon Mycelium** veil grows in the hole meanwhile.
- **The Dungeon Maw** (`dungeon/DungeonMaw.java`): every grimoire spell adds `cost%^2/100` to the ambient magicule of its region (4x4 chunks; it decays 30 a minute); when a region crosses `mawThreshold` (default 600) the ground near the caster tears open into a **Dungeon Maw** wrapped in **Maw Roots** (cannot be broken itself; cut the roots with an axe to reach it, or to close it). Step in and you land on a safe floor of the Dungeon at the same x and z, beside a **Root Gate** that takes you back where you stood. A Maw closes when its roots are all gone or after `mawMinutes` (20). Server-wide broadcasts for a Maw opening (rounded to 100 blocks) and closing, and for the Golden City's seal (config `broadcast`). A region that opened a Maw falls to a quarter of the threshold; `mawCooldownMinutes` (30) keeps two apart.
- **Blocks:** Dungeon Maw, Root Gate, Maw Root, Dungeon Mycelium (models, textures from `tools/gen_dungeon_assets.py`, lang, axe tag; in the creative tab).
- **Commands:** `/multiverse dungeon status | exit` (everyone), `enter | maw open | maw close | ecosystem magicule|biomass|oxygen <v>` (admins).
- **Config:** `nusmp/nusmp-dungeon-server.toml` (`enabled`, `hazards`, `broadcast`, `mawThreshold`, `mawMinutes`, `mawCooldownMinutes`, `regrowDays`, `simRadius`).
- Tests: `DungeonTierTest`.

## [1.16.0] — Every magic at the tower, fused grimoires, magic that is born, and a signature for every wizard

**State:** written without a compiler; CI is the first compile. Nothing run in game. The effects (`BornMagicLayer`) and the fused cover geometry have never been looked at on a screen; the blend table and the trait numbers are first guesses.

### Replaced
- **The tower no longer gives only Fire, Water, Wind and Earth.** The Tower Wizard's nature questions (six of them, drawn from a pool of twenty) now add points to sixteen *flavors* (Hot, Cold, Flow, Gust, Stone, Metal, Gem, Green, Bright, Shade, Soul, Space, Time, Body, Mind, Maker), never to a magic by name, and every attribute carries one or two flavors (`wizard/MagicFlavors.java`), so **every attribute that can be rolled** (all but Anti-Magic, Kotodama, Curse and the devil-only Demon magics) can be the answer; a two-flavor attribute (Glass: Gem and Hot) needs both. A mild tilt makes the rarest attributes rarer. Switch: `wizard.allMagics` (default true; false = the ceremony's `starterMagics` as before). The questionnaire is now 12 questions (6 nature, 2 hearth, 2 blood, 1 resolve, 1 class).
- **Two attributes no longer mean two grimoires.** When two attributes from different flavors are nearly tied (chance `wizard.dualAttributeChance`), they **fuse into one grimoire**. If the pair has a well-known blend the grimoire is that attribute's book (Fire + Water = **Glass**, Fire + Earth = Magma, Fire + Wind = Explosion, Water + Earth = Mud, Wind + Earth = Sand, Plant + Maker = **Cotton** as for Charmy, Fire + Maker = Food, ... 45 blends, `MagicFlavors.blendOf`), with the pair written on it. If the pair has no blend in the game, **a new magic is born** of them, named from the two ("Pyro" + "tide" = Pyrotide Magic). (`GrimoireAcceptance.grantExtra`, the old second grimoire, stays in the code but the tower no longer calls it.)

### New
- **A custom-looking grimoire for a fused mage.** `BookLook` takes the pair: the leather is the two parents' colours blended, the metal is the second parent's, the glow both; the geometry grows a generated filigree (`grimoire/FusionDesign.java`, built into the plan): a ring of gems round the medallion alternating the two metals, corner brackets, gems down the spine, different for every pair, on the closed book and the open V. The item's tooltip says "Fused: Fire + Water" or "Pyrotide Magic, born of Fire and Water".
- **No two wizards' magic is the same** (`mana/Signature.java`): every grimoire grant also gives a *signature*: a name unique on the server ("Ashen Flame", "Sunless Gale of Blackmere", a registry saved with the world keeps them apart), two *traits* (small trades of spell power, mana cost and recharge: Overcharged, Quickened, Thrifty, Heavy, Focused, Wild, Steady, Radiant) that apply to every spell of the grimoire, and a *shape*. It shows in the Multiverse status panel and on the Signature page.
- **Custom spells** (`book/SignatureSpell.java`), appended after the Mana Zone so no mode number moves: the **Signature Spell** (every grimoire; named after the wizard's signature; its shape, a lance, nova, wave, orb, rain or spiral, is the wizard's own), and, only on a fused grimoire, **two more** (Fusion Spell, Born Spell) in the next shapes, heavier, built from both parents: both parents' on-hit effects land and both palettes are drawn.
- **A procedural effect generator for them** (`vfx/client/layer/BornMagicLayer.java`; shapes `BORN_BEAM`, `BORN_NOVA`, `BORN_WAVE`, `BORN_RAIN`, appended): the server sends only the first parent's colour, the second's (the seed's high half) and a style; the client builds the whole effect (two strands of motes winding round a core, a circle and a counter-turning ring, rings racing out, a falling bolt), so a magic born of any pair has effects in its own two colours without any asset being made for it.
- Tests: `FusionDesignTest`.

## [1.15.0] — The Magebane Shield is a real shield, the weapons fit Curios slots, and the questionnaire is no longer blurred

**State:** written without a compiler; CI is the first compile. Nothing run in game. The Curios integration reads Curios by reflection and has never met the real mod.

### Fixed
- **The Tower Wizard's questionnaire was blurred** (sheet, title and question): the screen drew its parchment and text and then called `Screen.render`, whose background pass blurs everything already on screen, so only the buttons stayed sharp. The sheet is now part of the background layer and the text is drawn after it.

### Replaced (the shield's use)
- **Magebane Shield: hold right-click to block, like a vanilla shield.** It reports `SHIELD_BLOCK`, `UseAnim.BLOCK` and a 72000-tick use, so blocking, the lowered arm pose, durability loss on blocked hits and an axe knocking it down are the game's own. The old one-press, 6 s-cooldown Spellbreak Parry no longer locks the shield: raising the shield opens the Parry whenever it has recharged (its own timer, 18 s by default), lasting 2 s (3 s with the Magebane Longsword in a hand) only while the shield stays up; otherwise the shield is simply a shield. Sneak + raise fires Absorb Surge when it is ready and a caster is near, else you just block. A client item model override (`blocking`) raises the shield in front of the first-person view (`models/item/magebane_shield_blocking.json`; the transform is a guess, not seen in game). Nothing removed: the passive magic cut, Aegis Slam, the bash and the paired Dispel Surge parry are unchanged (the latter no longer needs the shield up).

### New
- **Curios support.** Every weapon is listed in `data/curios/tags/item/` so Curios can socket it: blades on the **belt**, greatswords, hammers, crossbows, the trident, tools and the Magebane Shield on the **back**, the Hand of Providence in the **hands** slot, the Brooch Pin as a **charm**, and all of them in the generic **curio** slot. `neoforge.mods.toml` lists Curios as an optional dependency. With Curios installed, a weapon worn in a slot (and not also in a hand) grants a small sheathed bonus shown in its tooltip (e.g. katanas +4% speed, Elsdocia +4 health, the Magebane Shield keeps its magic cut and +1 armour); `item/CuriosLink.java`. The numbers are first guesses to tune. Curios draws nothing on the body for them (no worn renderers yet).

## [1.14.0] — The Convergence system is removed (on the owner's request)

**State:** written without a compiler; CI is the first compile. Nothing run in game.

### Removed
- **The Convergence** (`multiverse/Convergence.java`): the 5% anomaly roll, the origin and stages (SIGNS to SPADE), the rumours, the anonymous announcements, and the rule that only anomalies could be chosen by a grimoire. **Secret Quests** (`SecretQuests.java`) and the **FTB Quests "Convergence" chapter** (`FtbQuestsChapter.java`) that only served it, the `/multiverse convergence ...` and `/multiverse quests ...` commands, the status panel's Origin and Secret Quests blocks, `docs/convergence.md`, and every `convergence.*` config entry (the grimoire guard moved to its own `[guard]` section: `guard.grimoireGuard`, still on by default).
- Because of this the Grimoire Towers generate from the start (they used to wait for the Clover stage), `/multiverse locate tower` works for everyone, and any player without a grimoire is eligible for the old ceremony as well as the Tower Wizard. A grimoire granted by the old ceremony is announced like any other (3-leaf quietly, 4-leaf and up to the server).
- Old worlds keep a harmless saved-data file for the removed system; nothing reads it.

## [1.13.0] — The Tower Wizard calls every mage, whatever the Convergence says

### Fixed
- **Almost nobody could get a summons.** The Convergence (on by default) made only its 5% "anomaly" players eligible for a grimoire, so with the Tower Wizard on (`wizard.enabled`) the summons, the library and the questionnaire were closed to everyone else. In wizard mode eligibility is now just "no grimoire yet" plus `everyoneEligible` (or an admin's eligible flag); the Convergence's anomaly rule applies only to the older ceremony (`wizard.enabled=false`) and to the Convergence's own staged grant for anomalies. A player who receives a grimoire from the wizard counts as revealed to the Black Clover side (the Convergence already treats every grimoire holder so). Not run in game.

## [1.12.0] — The Tower Wizard has his own model

**State:** the model was checked with the repo's headless preview only (geo check OK, 0 errors); the Java renderer is new and uncompiled until CI; nothing run in game.

### Replaced
- **The Tower Wizard is no longer the vanilla witch.** From the owner's design (`docs/attributes/art_reference/tower_wizard_design.png`): a 60-cube model about 1.9 blocks tall with the hat (`tools/gen_tower_wizard.py` -> `geo/entity/tower_wizard.geo.json`, `animations/entity/tower_wizard.animation.json`, 256x128 `tower_wizard.png` and `_glow.png`): a wide-brimmed, tipped-back brown hat with a floppy cone and a band, a larger head with heavy lids, bushy brows, a nose and moustache, a long grey beard of stacked blocks, a flared layered robe with a belt and mantle, wide sleeves, and a glowing green orb at chest height with orbiting motes and a halo. Idle (breathing, beard and hat sway, orb bob) and talk (a nod and a hand gesture, played while a player stands within four blocks). `client/wizard/TowerWizardRenderer.java` draws it through the GeoLite pipeline with the glow pass. The vanilla-witch renderer is no longer registered for him (the entity class still extends the witch for its behaviour).
- Preview scenes: `python3 -B tools/render_preview/preview.py tower_wizard_idle` (front, three-quarter, full body, side).

## [1.11.0] — The wizard's library dimension, next-step hints, one menu, social class buffs and debuffs

**State:** written without a compiler; CI is the first compile. Nothing run in game. The Tower Wizard's custom model comes in a later version.

### New
- **The Tower Wizard's library** (`wizard/WizardLibrary.java`, dimension `nusmp:grimoire_library`): right-click the Grimoire Summons and it carries you to a round reading room in the void (shelves, lanterns, a rug, a lectern, the wizard at the centre) with 26 books flying around whoever stands in it (they exist only while someone is inside). Nothing there can be broken. Sneak + right-click the wizard, or finish the questionnaire, and you are sent back to where you stood.
- **Next-step hints:** when you reach the age / level the summons arrives with a chat message and a title ("You are summoned: right-click the Grimoire Summons"); a reminder every two minutes until you go; "click an answer" and "sneak to leave" in the library; after the grimoire arrives, what to do next. The summons item is used up.
- **Social class has buffs and debuffs** (it was flavour only): Royalty (spells 5% cheaper, +1 luck / -2 max health, 10% fewer gold stars), Noble (spells hit 4% harder and cost 3% less, +5% skill mastery gain / -1 armor), Commoner (+5% skill learning), Peasant (+4 max health, +3% speed, 10% more gold stars / spells cost 5% more and hit 4% weaker). The questionnaire has a childhood question that sets it; `/multiverse profile class` still works. Shown in the status panel.

### Replaced
- **One menu:** the Four Kingdoms slot in Tensura's magic screen (and its label) now opens the Codex, which holds every page (overview, status, grimoire, weapons, relics, bestiary, spirit lords), and the small "Multiverse" button in the corner of Tensura's screens is gone. The older Four Kingdoms screen is kept in the code but no longer opened from the menu.

## [1.10.0] — Costs through Tensura's consume helpers; resistances as flat modifiers

**State:** written without a compiler, from the owner's reading of the Tensura 2.0.1.3 bytecode; CI is the first compile. Nothing run in game.

### Replaced
- **Mana Zone and Negative Mana now pay through Tensura.** `EnergyHelper.isOutOfMagiculeConsuming(entity, cost, min)` deducts the cost itself and returns the unpaid shortfall (0 = paid): the Mana Zone's per-second upkeep uses it with a 5% floor and the zone collapses (and the mage faints) on a shortfall; opening a Mana Zone costs 5% the same way. Attuning to a Magic Stone now costs 20% of the magicule through `EnergyHelper.isOutOfEnergy` (true = cannot afford, nothing deducted; the stone is then not used up). No more direct writes of the magicule value for these.
- **Kingdom and blood resistances are flat modifiers.** Tensura's resistances have a base of 0, where a percentage does nothing: they are now flat additions (+/-0.05 to 0.1). Attributes with a base of 1 or more (element power, regeneration, gain, dodge strength, learning and mastery gain) stay percentages of the base.

## [1.9.0] — Kingdom and blood buffs and debuffs use Tensura's own attributes

**State:** written without a compiler, against the Tensura 2.0.1.3 signatures the owner supplied; CI is the first compile. Nothing run in game.

### New
- **Each kingdom and each mixed-in blood now also has a buff and a debuff on a Tensura attribute** (`TensuraAttributes`): magicule / aura regeneration and gain, skill learning and mastery gain, dodge strength, magic and elemental resistance, elemental power (e.g. Spade +10% darkness power, -10% magic resistance; Elf +10% wind power, -10% earth resistance; Undead +10% darkness resistance, -10% light resistance). They are percentages of the attribute's base (so they scale with Tensura whatever its units), added next to the earlier health / attack / speed modifiers, and shown in the status panel and the result of the questionnaire. **Unverified:** the real base values of these attributes in Tensura; a percentage of a base of zero does nothing.
- The Wizard King's mana regeneration now goes through Tensura's `EnergyHelper.gainMagicule` instead of writing the magicule value, so it respects Tensura's own gain rules.

### Not changed
- Mana Zone and the Negative-Mana cost still write the magicule value directly: the signature of Tensura's consume helper (`isOutOfMagiculeConsuming`) does not say what its double means, and `drainEnergy` is for taking energy from another entity, not for paying a cost.

## [1.8.0] — The Wizard King's awakening runs through Tensura's own numbers

**State:** written without a compiler in the session, against the Tensura 2.0.1.3 API signatures the owner supplied; CI is the first compile. Nothing run in game.

### Replaced
- **The crown's awakening now uses Tensura's awakening mechanics** (`multiverse/CrownAwakening.java`) instead of only this mod's attribute buffs: it multiplies the base of Max Aura and Max Magicule (`TensuraAttributes`) by the bigger of the hero and demon-lord EP multipliers from Tensura's race config, refills both, and evolves the Tensura race to its awakening evolution (once), exactly as `RaceHelper.awakening` does for a hero or demon lord, **without** setting the true-hero or true-demon-lord flag. Tensura's `AWAKENING_EVENT` is refused for the Wizard King, so the crown holder cannot also awaken as a hero or a demon lord, and a mage who already is one cannot take the crown. Losing the crown divides the multiplier back out (the evolved race stays). Since Tensura's EP follows those attributes, every EP-scaled number of this mod (spell damage, balance law) rises with the crown. The earlier attribute buffs, Saint Stage casting and the Wizard King skill stay.

## [1.7.0] — The Wizard King: one holder, an awakening of its own, its own skill

**State:** written without a compiler in the session; CI is the first compile. Nothing run in game.

### New
- **The Wizard King is a title only one player on the server can hold** (`multiverse/WizardKing.java`, saved with the world). Take the crown with `/multiverse wizardking claim` (a Grand Magic Knight with at least `wizard.wizardKingMinStars` net stars, default 100, and more net stars than the holder), or an admin `appoint` / `dethrone`s. Setting the rank to Wizard King any other way goes through the crown, so there can never be two. Losing it (also while offline) takes everything back.
- **It counts as an awakening, a third path beside a true hero and a demon lord (you cannot choose those: the crown is its own).** The holder gets the same *kind* of power an awakening gives: +20 max health, +4 armor, +2 toughness, +15% attack, +10% speed, +0.3 knockback resistance, +2 luck; Saint Stage casting (spells 20% cheaper and 25% stronger on top); mana that refills itself (1.5% a second) and life that mends; and no black-out from spent mana. Tensura's own EP and its hero / demon lord awakening are not touched (no safe API for it): the crown's power is this mod's own, on top of the Tensura stats.
- **The Wizard King's skill** (Unique; only the holder has it; mode key cycles): *Sovereign Decree* (16 blocks: foes slowed, weakened and lit up, allies resistant and regenerating), *Crown of Mana* (a free Mana Zone for 60 s), *Sovereign Strike* (a 40-block piercing bolt), *Royal Guard* (8 s of immunity to spells, plus absorption), *Return to the Capital* (home at once, 5 minutes). Passive: all damage -10%.
- `/multiverse wizardking info|claim|appoint|dethrone`.

## [1.6.0] — The Tower Wizard: a summons, a questionnaire, a grimoire that floats to you; kingdom and blood buffs and debuffs

**State:** written without a compiler in the session; CI is the first compile. Nothing run in game. Details: `docs/mana_system.md`.

### New
- **Grimoire Summons** (item) given when you are old and grown enough (play time and/or experience levels, configurable), **Tower Wizard** (a witch-model NPC at the tower), a randomly drawn **questionnaire** (a screen) that decides your magic attribute(s) (a second grimoire for a dual mage), your grimoire type, the **kingdom** you hail from (buff and debuff) and the **blood of a Tensura race** mixed into yours (buff and debuff). The grimoire then floats from the wizard to you.
- **Heritage** (`mana/Heritage.java`): the kingdom and blood modifiers and Mage Stage buffs, as transient attribute modifiers on top of the player's Tensura stats. Shown in the status panel.
- `/multiverse wizard summon|spawn`.

### Replaced
- At a Grimoire Tower or Altar an eligible mage is now sent to the Tower Wizard instead of being chosen at once (`wizard.enabled`, default on). The 1.5.0 choose-your-magic list and the old roll remain for `wizard.enabled=false` and for admin grants.

### Not done
- The wizard has no custom model or skin (he is the vanilla witch); the questionnaire screen is plain parchment with buttons; towers that were never visited are not found by the summons.

## [1.5.0] — The mana system of the video, with no bad draws

**State:** written without a compiler in the session; CI is the first compile. Nothing run in game. Full table (video vs. mod): `docs/mana_system.md`.

### New
- **Mana as life force** (shock at 5%, black-out at 0.5%; lethal only with `mana.lethalExhaustion`), **Mage Stages 9-0 / Arcane / Saint** from rank and class (power from training, not from the draw), **Affinity** (loved / ordinary / hated: a balanced trade you can change any time), **Mana Zone** (page in every grimoire; thick mana in the deep sea, the Nether, mountains, the deep dark and the End makes it stronger: Grand Magic Zones), **Magic Stone** and negative mana with corruption, `/multiverse mana ...`, a Mana block in the status panel.
- **Mana Strike**: a universal combat page in every grimoire, so a healing, sealing or trap magic is never a dud.

### Replaced
- **The ceremony no longer rolls your magic: you choose it** (`mana.chooseMagic`, default on; chat buttons or `/multiverse choose <magic>`). The cover (rarity), Black Magic, God-Tier and Convergence paths are unchanged. Set `chooseMagic=false` for the old roll.
- The old fixed exhaustion at 5% mana is now `ManaLaw.exhaust` (same shock, plus the black-out).

### Not done
- Dungeons made of mana; mana inherited from parents; Mana Method runes do not scale with stage yet.

## [1.4.0] — Brooch Pin and Hand of Providence get their own abilities

**State:** not yet compiled when written; CI is the first compile. Nothing run in game.

### Replaced
- The stopgap `PinProvidenceArts` (fold / unfold, Mage Hand) is no longer wired (the file is kept). **Brooch Pin**: Piercing Pin, a lunge of up to 7 blocks that runs through every foe on the line (armour does not stop it) and slows them, striking the first from behind; Ruby Ward absorbs damage (`BroochPinArts`). **The Hand of Providence**: Laying On of Hands, a big mend, Regeneration and every curse and poison cleansed on the ally you look at within 6 blocks or on yourself (`HandOfProvidenceArts`). Engravings updated.

## [1.3.0] — Riven Remake removed, eight reference weapons, high-resolution weapon skins, real-life sizes

**State:** every commit of this line compiled in CI up to the Riven removal and the size/skin pass; the Brooch Pin / Hand of Providence wiring is new in this release. Nothing here was run in game.

### Removed (on the owner's request)
- **Riven Remake / Marquis Remake** completely: the boss and its story constructs, renderer, boss bar, config (`nusmp/nusmp-riven.toml`), `/nusmp riven` commands, combat code, models, textures, animations, loot tables, the Black Bull Bard Relic, Story Page, Crest Cape token, Cracked Crown and spawn egg, the Riven canon grimoire, its boss VFX shape (`RIVEN_VOID_GATE`) and all lang entries. The anime-skill codex (`skill/codex`, `data/nusmp/skills/codex`) existed only for Riven's research tools and went with him. Sylph's Gale Feather stays.

### Fixed
- **Codex weapons page ran over the frame:** a normal (not turning) page was drawn without a clip, so long weapon lists spilled over the book edges and the page title. Pages are now clipped to the paper; the per-weapon line cap is gone; indented tooltip lines stay indented and wrap under themselves.

### New (from the reference sheets)
- **Magebane Shield, Weapon of Resurgence, Bolt Thrower, Crossbow of Swift Death, Club of Rot, Doom Hammer** (3D models, engravings, techniques, full-swing strikes, VFX, icons), plus **Brooch Pin** (folds into a brooch / unfolds into a dagger; Hidden in Plain Sight, Pinprick Lunge) and **The Hand of Providence** (Mage Hand lay on hands / holy strike, Lay on Hands on yourself). The Brooch Pin and Hand meshes are first versions.

### Replaced
- **Weapon skins raised to 512x512, Elsdocia to 1024x1024** (`tools/hires_weapon_textures.py`, called by `gen_weapon_models.py`; the 128 originals are kept in `tools/weapon_tex_128/`). Elsdocia's blade is repainted as faceted blue crystal with white-hot cores and bright fractures, the bronze section keeps its clover cut-out. The other skins are smoothed and sharpened with surface grain, not repainted: they are higher resolution, not new artwork.
- **Real-life sizes:** katanas about 1 m, longsword 1.25 m, greatsword 1.8 m, trident 1.9 m, spear 2.1 m, Elsdocia 2.3 m (`REAL` table in `gen_weapon_models.py`; 1 block = 1 m).

### Not done
- The older weapon meshes are still 40-170 flat quads; they are not sculpted high-poly models like the tensuranoindex jar's. The Brooch Pin does not animate its fold.

## [1.2.0] — Compiled: the 1.1.0 line builds, Elsdocia grand, boss spawn grace, tooltip wrapping

**State:** the merge of the three lines (the owner's 1.0.0 Marquis / Riven line, the 0.99 Elsdocia + Key restoration line, and the 0.58 line with every new grimoire, VFX, sounds and summons) compiles in CI and passes its tests. Nothing here was run in game.

### Fixed
- **Build:** the Codex UI imported `net.minecraft.client.renderer.Lighting`; in 1.21.1 it is `com.mojang.blaze3d.platform.Lighting` (this broke the 1.1.0 build). The Riven loot test now expects the 5-pool table the Story Page drop made.
- **Boss dies on spawn (Marquis / Riven Remake):** on top of the 0.100 damage guard, for the first 100 ticks `setHealth(<= 0)`, `kill()` and every damage source that is not a creative player, `/kill` or the void are ignored (and logged with the real source: look for `Marquis/Riven: ignored` in `latest.log`). Unverified in game.
- **Elsdocia description ran off the screen:** every weapon tooltip is now wrapped at word breaks (44 characters, continuation lines indented); Elsdocia gained its wiki lore line.
- **Release notes:** the CI release body is now the newest section of this file.

### Replaced
- **Elsdocia remade again (owner reference image + the Black Clover Movie scale):** the blade top is worked bronze-gold with the clover cut out of it, the rest is shattered-glass crystal in deep azure with bright cracks and white-hot cells down to a long pointed tip; a thin, wide cross guard with swept tips; a slender dark grip; gold pommel. **Twice the size in hand** (a greatsword). New 16x16 inventory sprite (`tools/gen_elsdocia_icon.py`); the earlier sprites stay as `elsdocia_v099.png`.

### Version gap check (1.0.0 -> 1.1.0 -> 1.2.0): see `docs/version_gap_1.2.md`

## [1.1.0] — Resumed from v1.0.0 (compiled in 1.2.0)

The tree is v1.0.0 (the Marquis / Riven line) with the 0.100-0.102 work ported onto it; the older line's own Riven implementation (`RivenPassives`, `riven_codex/`, story weapons) is superseded by v1.0.0's and is not restored. Details are in README.md under "1.1.0". In short: seven reference-sheet weapons, Elsdocia remade, the usable Bard Relic, Story Page and Gale Feather, the Codex UI, and the four Black Clover Spirit Lords with true bodies (Tensura spirits stay orbs).

## [0.102.0] — The Black Clover Spirit Lords get their bodies (NOT yet compiled)

**New (from "Spirit Lord model Ideas"):** `ElementalSpiritLordEntity` with four hand-built models: **Salamander** (winged fire dragon), **Undine** (woman of water with foam hair, wave dress, fin ears and orbiting drops), **Sylph** (green fairy with dragonfly wings and bubbles) and **Gnome** (hunched stone giant). Each has idle / move / cast / hit animations, a glow layer, a technique and an aura for its master (see `docs/spirit_lords.md`). Exclusive as in Black Clover: one mage per element (`SpiritSlots`), only that mage can call it, one body per element. Models by `tools/gen_spirit_lords.py` (+ `tools/spirit_geo.py`), previews in `tools/render_preview/scenes.d/spirit_lords.json`.
**Tensura-style spirits stay small floating orbs** that follow the player (`SpiritLordEntity`, unchanged); without a Black Clover bond the Spirit Charm now calls one (use: pick the element, sneak-use: call). Admin: `spirit_body <player> <kind>` calls a body.
**Also:** a Spirit Lords page in the Codex.
**Replacement:** the Spirit Charm no longer turns a bonded mage's lord into an orb; it calls the real body (the orb entity is untouched).
**Build note:** still not compiled (maven.neoforged.net blocked in the session); build with `gradlew.bat build` and send me any errors.

## [0.101.0] — Reference weapons, boss drops, the Codex (NOT yet compiled)

**New:**
- 7 weapons from the "Custom weapon i want added" sheets, each with a 3D in-hand model, glow layer, inventory icon, Tensura engravings, a right-click technique, a sneak-click second technique and a full-swing strike (logic in `item/ReferenceWeapons.java`): **Quickling's Ivy** (rapier: rooting poison ivy), **Magebane Longsword** (strips buffs, jams casters), **Prism Blade** (blinding flash, seven-colour beam), **Thundercleave** (thunder arc, thunderstorm, hits arc to a second foe), **Bloodbound Katana** (Blood Charges, Bloodflare), **Permafrost Sabre** and **Cyclone Rapier** (the Boreal Blades; hold both for Boreal Fusion).
- Boss drops: **Story Page** (Riven Remake; Rewrite: cleanse + heal 40%), **Gale Feather** (Sylph; Gale Leap), loot tables `entities/riven_remake.json` and `entities/wind_spirit_lord.json`.
- **The Codex** (`client/ui`): an open book with page-turn animation, mouse-wheel scrolling, tabs, and on the first spread your own figure in a random pose (standing, sitting, bowing, casting, floating, meditating, victory, salute, on guard) next to the magic this mod has given you. Pages are registered in `CodexPages`, so the book grows without touching the screen.

**Replacement:** the Multiverse Status screen is replaced by the Codex everywhere it opened (hotkey, Tensura-menu button, panel click). Its status blocks are the Codex's Status page; the old class stays only for the compact Tensura-menu panel. The **Black Bull Bard Relic** (an inert trophy) is now usable (sneak-use: Bardic Inspiration); same item id.

**Build note:** this session could not reach maven.neoforged.net, so none of 0.100/0.101 was compiled. Build with `gradlew.bat build` and send me any errors.

## [0.100.0] — Elsdocia remake + boss spawn guard (NOT yet compiled)

**Replacement:** Elsdocia's 3D model skin, glow layer and inventory sprite (the wiki/reference look: long straight crystal blade, deep azure with a cyan core and light motes, gold clover emblem above a gold guard, dark grip). The old sprite is kept as `textures/item/elsdocia_v099.png`.
**Fix (unverified in-game):** Riven Remake spawn guard. Damage and deaths in his first 60 ticks are blocked and logged (`[nusmp] Riven: ignored ...` in latest.log, which names the real killer), Tensura passive grants are wrapped in try/catch, and he is given a magicule pool like Zagred so Tensura skills cannot starve and hurt him.
**Build note:** this session could not reach maven.neoforged.net, so 0.100.0 was not compiled. Build it locally with `gradlew.bat build`.

## [0.99.0] — Elsdocia + Key Magic Restoration

**Release Date:** 2026-10-10

### Added

#### Elsdocia: the first Wizard King's legacy sword
- New God-tier weapon: **Elsdocia** (`nusmp:elsdocia`) — broad crystal-like blade with a clover emblem near the golden hilt (per the Black Clover wiki)
- Custom engraving: **Legacy of the Wizard Kings** (Tensura enchantment, level 1) — additive damage in main hand
- Standard Tensura engravings: Magic Interference 2, Magicule Absorption 2, Barrier Piercing 1
- 3D in-hand mesh (broad crystal blade, clover-crest plate on both faces, ornate gold hilt), 16×16 sprite stays the inventory icon
- Mechanics:
  - **Absorbs/stores/releases magic:** hitting a foe drains 2% of their magicule pool into the sword's charge (`ElsdociaCharge`, 0-1000)
  - **Legacy Release** (right-click): releases stored charge as a broad spatial rift; heals the wielder proportional to spent charge; boosted by Key Magic grimoire
  - **Legacy Gate** (sneak+right-click): requires a floating Key Magic grimoire + ≥100 stored charge; opens a 32-block spatial rift that drains 4% of each hit foe's magicules
  - **Key Magic synergy:** with a Key Magic grimoire floating, Legacy Release reaches 28 blocks (vs 22), hits for ×1.35 damage, and Legacy Gate becomes usable
  - Country-destroying lore scale is lore-only (tooltip); no terrain destruction
- Lore tooltips (per wiki): broad crystal-like blade / clover emblem; crafted by Lemiel Silvamillion Clover; used by Asta to defeat Conrad; contains a piece of the past Wizard Kings' souls
- EPIC rarity, Netherite tier, unbreakable legacy blade

#### Key Magic restoration
- Restored the physical **Magic Key** item (`nusmp:magic_key`) — uses the mini-key model's 64x64 texture as its item icon, dropped by Janus Baptism, consumed by Janus Abigail for extra gates
- Restored `KeyArts.janusBaptism` to drop a Magic Key on cast (was a tag-charge-only system)
- Restored `KeyArts.janusAbigail` to consume held Magic Keys (keys fill the door slots after the legacy charges, with four extra doors total) to extend to 10 doors
- Improved `KeyAura` to use the textured `great_key` model at 0.08 scale (was `mini_key` at 0.3) — the later approved improvement, not an exact recreation of `v0.82.0-b126`

### Fixed
- `WeaponEngravings` now parses fully-qualified enchantment ids (e.g. `nusmp:legacy_of_the_wizard_kings`); short ids still resolve to the `tensura` namespace
- Build fix: `BronzeAura.piece` used nonexistent `PartPose.x()/y()/z()` accessors — now uses the public `x/y/z` fields
- Build fix: `BronzeProps` used nonexistent `MagicPropEntity.hasLineOfSight` — now uses a block raycast between the prop and its target (same behavior)
- These Bronze build errors were pre-existing on the default branch (`760f10a`) and prevented any build before 0.99.0

## [0.98.0] — Marquis Remake Raid Boss

**Release Date:** 2026-10-09

### Added

#### Marquis Remake Boss (0.1.0-ALPHA)
- New raid boss: **Marquis Remake** — Minecraft-skin-body Black Bulls bard with god-summon mechanics and New Order reality rewrites
- Player-scale humanoid model (1.8 blocks, Steve hitbox) with Minecraft skin + geo coat layers (4 phases)
- Four-phase fight progression:
  - Phase 1 (Bard): Fa Jin charge + New Order + random grimoire
  - Phase 2 (Hack): 75% HP, coat fade-in, Gearshift + Compress + Evil Eye
  - Phase 3 (Rift): 60s timer, dimension pull to `nusmp:story_rift`, arena-scale mechanics
  - Phase 4 (Final Form): 25% HP, page-wings + cracked crown, The Creator god summon
- **300,000,000 EP** via Tensura API (non-plunderable, shown on appraisal)
- **New Order**: Reality-rewrite gaze mechanic (6-block range, 1.0s tell). Legal orders: +50% cast warmup, weapon speed halved, ground becomes solid, speed boost. Barks the rule. Anti-magic fizzles.
- **Fa Jin**: Melee/dash kinetic charge (white rings on crest). 5 stacks → 4-block cone punch with knockback. 10s timeout. Cannot hold through stagger.
- **Gearshift**: Speed rank (40% Low / 200% Top) on touch. Red-to-blue motion trail. Minimum Low. 4s duration. Ranks shown on boss bar.
- **Compress**: Marble-compresses blocks, constructs, or failed-tell players. Purple sphere in offhand for 3s. Player: removed from fight 3s, no damage, then released. Block: arena-only, restores at phase end.
- **Random Grimoire**: Draws one registered `nusmp.skill.grimoire_*` book each combat roll, cast via SpellRuntime. Named on boss bar. Anti-magic burns page.
- **Evil Eye**: God-scale, arena-scale. Both eyes, violet, 0.8s tell. Marks target with Existence Reduction: regen (ultra/totem/absorption/natural/mod/avatar) does nothing for 6s. Current HP does not auto-drop. Hits taken while marked cannot heal after mark ends. Works on players, high-EP Tensura bodies, and his own avatars. Phase 4 mark lasts 8s. Boss bar shows eye + subtitle "This page ends."
- **God Avatars** (10 total, one at a time, 12s life):
  - Zeus: One punch + Gearshift Top. 4-tick afterimage tell + 4-block hit. Survives one Island Fall.
  - Beerus: Hakai sphere (3-block radius, arena blocks + constructs only, blocks restore). Players take signature damage only.
  - Truth: Equivalent Exchange. Avatar damage mirrored to last player who hit Marquis (capped at phase signature).
  - Ultimate Madoka: One arrow. Removes one negative on him or one positive on marked player.
  - Arceus: Judgment. Next grimoire draw forced to element target is weakest to (via ThreatScan).
  - Grand Zeno: Erase. Deletes one construct or marble-compresses Evil Eye marked player (releases at anchor with mark intact).
  - Anti-Spiral: Three galaxy-shuriken projectiles (wide, slow tell, dimension-slash shader).
  - Lord of Nightmares: Sea of Chaos pool under gold ring (4s, pauses regen even without Evil Eye).
  - Kami Tenchi: Passive. Arena gravity stabilizes, no elytra, his i-frame window blocked. Dim gold outline, no attack.
  - The Creator: Phase 4 only, once. Law: "healing does not exist here" for 8s, whole rift. Stacks with Evil Eye. Then avatar closes.
- **Combat Type Rolls** (every 12s phase 2, every 8s phase 3): Caster, Hexblade, Legion, Rift, Song, Hack. Named on boss bar.
- **Damage Phases** (signature damage, not multiplier):
  - Phase 1: 22 base
  - Phase 2: 42 base
  - Phase 3: 62 base
  - Phase 4: 85 base
- **Null Types** (1.5s i-frame, phase change only):
  - Phase 2: Physical null 4s, then magic null 4s (alternating). Other damage type still hurts. Repeating nulled type = 0 damage.
  - Phase 3: Spatial null 4s on rift entry.
  - Phase 4: Rotating null 4s.
  - Anti-magic cancels i-frame window if not started.
  - The Creator adds 1.5s i-frame on entrance.
- **Health Scaling**: Base 1200 HP, +400 per extra player (cap 4).
- **Model & Animations**:
  - Phase 1: Minecraft skin only, grimoire closed on hip, eyes dim
  - Phase 2: Black coat + bull emblem fade on over sweatshirt, eyes go violet, grimoire opens and orbits
  - Phase 3: Lightning on coat, page shards, gold rift ring
  - Phase 4: Page-wings and cracked bull crown (same rig, no entity swap)
  - Animations: idle, walk, cast, gearshift dash, compress, evil-eye, summon, hit, phase change, death (0.4–1.4s, interrupt into hit)
- **VFX**:
  - New Order: white text rune at target's feet
  - Fa Jin: white rings on crest, cone flash on release
  - Gearshift: red-to-blue motion trail
  - Compress: purple marble with player's face shrunk on it
  - Evil Eye: full violet eyes, cone (anti_magic_slash tinted violet)
  - Avatars: gold page-body, feature as weapon (not second player model)
  - Fallback to arc_portal if shader fails
- **Loot Table** (`data/nusmp/loot_table/entities/marquis_remake.json`):
  - Guaranteed: Black Bull bard relic, story page trophy, skin-cape cosmetic (sweatshirt crest)
  - One of: Page Edge engraving, Bull Brand engraving, single-use rift key
  - 8% drop: Final Form crown (vanity)
  - No Tensura unique, no New Order item, no Evil Eye item
- **Boss Bar**:
  - Name: Marquis Remake
  - Subtitle swaps by phase
  - Combat type roll displays
  - Gearshift rank display
  - Eye indicator on Evil Eye mark
  - Hides outside arena leash

#### Arena & Visuals
- Story rift dimension (`nusmp:story_rift`, phase 3 mechanic)
- Character sheet visual lock (black high-collar coat, silver filigree, Black Bull skull, violet-blue eyes, floating grimoire)
- Minecraft skin body (brown hair, blue sweatshirt with white crest, gray pants, white shoes, player proportions)
- Coat and grimoire as geo layers that grow in, not replacement entity
- Phase progression shows visual escalation

#### Compatibility
- Tensura race/barrier/EP detection via ManasCore
- Black Clover grimoire book registry (`nusmp.skill.grimoire_*`) integration
- Anti-magic and NihilityZone: stagger Marquis, burn drawn page, force redraw
- ThreatScan integration for New Order order selection and Arceus judgment
- No Predator copy, no Usurper take-over, no Tensura unique skills

#### Configuration
- `config/nusmp/nusmp-marquis.toml`
- Base health: 1200
- Per-player health: 400
- Avatar duration: 12s
- Evil Eye mark duration: 6s (phase 4: 8s)
- New Order duration: 8s
- Gearshift duration: 4s
- Compress marble duration: 3s

### Technical

- Package root: `com.newuniverse.nusmp`
- Entity: `MarquisRemakeBossEntity`
- Brain: `MarquisBrain` (threat-scan + god summon picker)
- Attacks: `MarquisAttacks` (New Order, Fa Jin, Gearshift, Compress, grimoire cast, Evil Eye, summon)
- Payload: `MarquisStatePayload` (phase, HP, cast ID, combat type, gearshift rank, evil eye mark)
- Renderer: `MarquisRenderer` (geo layers, coat fade, phase-specific textures)
- Boss bar: `MarquisBossBar` (animated overlay, phase subtitle, combat roll, eye indicator)
- Avatars: `GodsAvatarEntity` (10 variants, AI-driven, 12s life, breaks into pages)
- Asset structure:
  - `assets/nusmp/geo/entity/marquis_remake.geo.json` (4 phase variants on one rig)
  - `assets/nusmp/animations/entity/marquis_remake.animation.json` (idle, walk, cast, gearshift, compress, evil-eye, summon, hit, phase, death)
  - `assets/nusmp/textures/entity/marquis_remake_skin.png` (player skin)
  - `assets/nusmp/textures/entity/marquis_remake_coat.png` (coat layer, phases 2–4)
  - `assets/nusmp/textures/entity/marquis_remake_wings.png` (page-wings, phase 4)
  - `assets/nusmp/textures/entity/marquis_remake_crown.png` (cracked crown, phase 4)
  - `assets/nusmp/models/entity/gods/` (10 avatar models, gold page-body variants)
  - `data/nusmp/boss/marquis_remake.json` (phases, HP, drops, rift anchor)
  - `data/nusmp/loot_table/entities/marquis_remake.json` (drops)
  - `data/nusmp/dimension/story_rift_marquis.json` (arena dimension, phase 3)
- Lang keys in `assets/nusmp/lang/en_us.json`:
  - `entity.nusmp.marquis_remake` = Marquis Remake
  - `entity.nusmp.marquis_remake_spawn_egg` = Marquis Remake Spawn Egg
  - `boss.nusmp.marquis_order.*` = Order barks
  - `avatar.nusmp.gods.*` = Avatar names

### Dependencies

- NeoForge: [21.1,)
- Minecraft: 1.21.1
- Hard:
  - tensura [2.0.1.0,)
  - manascore_skill [4.0.0.2,)
  - manascore_storage [4.0.0.2,)
- Optional: bettercombat

### Testing & Quality Assurance

- New Order only uses legal orders (no delete/erase world/inventory commands)
- Fa Jin charge clears on stagger, cannot exceed 5 stacks
- Gearshift minimum is 40% speed (never 0), no negative speed
- Compress marble is visible, has 3s timer, no permanent locks
- Evil Eye stops only regen types (not direct damage), works on avatars
- Avatar summons one at a time, 12s life hard limit, breaks into pages
- The Creator fires once per phase 4, cannot be resummoned
- 300,000,000 EP shows correctly on appraisal, is not plunderable
- Dimension pull has tell + anchor release
- Anti-magic stagger correctly triggers page burn and redraw
- Zagred and dream dimension unchanged
- Dedicated server + client sync via `MarquisStatePayload`
- Boss bar UUID stable across all phases

### Known Issues & Limitations

- v1: Story rift dimension exists only during phase 3; players outside leash cannot enter
- god avatars do not load chunks outside rift (containment by design)
- The Creator law "healing does not exist" is rift-wide, not global (by design)
- Marquis + Zagred can share arena but do not have coupled AI (v2 feature)

### Future Enhancements

- Coupled Marquis + Zagred dual-boss mode
- Extended god summon pool (more anime franchises)
- Boss dialogue system (phase barks, order taunts, avatar summon callouts)
- Configurable arena themes for story rift (forest / castle / void)
- Kill replay system for New Order / Compress analysis

---

## [0.61.0] — Previous Release (Riven Remake)

See [RIVEN_REMAKE_RELEASE_NOTES.md](RIVEN_REMAKE_RELEASE_NOTES.md) for full details on Riven Remake (0.1.0-ALPHA).

---

## Versioning

This mod uses **semantic versioning**: `MAJOR.MINOR.PATCH`

- `0.98.0`: Marquis Remake raid boss added to nusmp 0.97.0 baseline
- Target `1.0.0` when both Riven and Marquis are production-ready

## Contributors

- **MarcusBlu**: Design, spec, and implementation
- **blueflamefilms09-collab**: Repository maintainer

---

**Last Updated:** 2026-10-09
