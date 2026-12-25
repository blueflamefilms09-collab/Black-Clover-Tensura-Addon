export const meta = {
  name: 'follower-rework-previews',
  description: 'Preview-only new looks and 3D ability effects for the 16 kit followers, each reviewed and fixed',
  phases: [{ title: 'Standard' }, { title: 'Design' }, { title: 'Review' }, { title: 'Fix' }],
}
const O = { model: 'opus', effort: 'medium' }
const ROOT = '/home/user/Black-Clover-Tensura-Addon'
const OUT = 'docs/owner/art/follower_rework'
const RULES = `Repo ${ROOT} (Minecraft mod, NeoForge 1.21.1). PREVIEW ONLY: the owner must approve before anything enters the mod. Never edit anything under src/ (the armour files in assets/anime_multiverse/gacha_armour are being edited by someone else; read only), never run git commands that change state, never delete existing files, no paid or uploading tools, no other agents. Write only under ${OUT}/ (temporary files in your own mktemp dir). Be honest about what was made in Blender/Blockbench and what was script-generated (CLAUDE.md rules 14 and 15), and never present an offline render as an in-game picture.`
const IDS = ['stonehide','moonblade','cinder_sage','gale_lancer','aurora_maid','void_fletcher','war_doll','clockwork','dawnbreaker','ember_archmage','winterfang','hollow_star','last_bulwark','crimson_sovereign','veil_empress','fenrir']
const DONE = { type: 'object', properties: { summary: { type: 'string' }, files: { type: 'array', items: { type: 'string' } }, problems: { type: 'string' } }, required: ['summary','files','problems'] }
const VERDICT = { type: 'object', properties: { pass: { type: 'boolean' }, fixes: { type: 'array', items: { type: 'string' } } }, required: ['pass','fixes'] }

phase('Standard')
const std = await agent(`${RULES}
The owner says the gacha followers' looks and ability effects are far below the mod's best work ("copy paste PNG"). The bar for looks: the Creator of Avatars character builder (client/avatarpath/, skill/avatarpath/AvatarLooks, docs/previews/avatar_looks, tools/avatar, docs/previews/ingame/system_avatars_*), Miren the Cardless, and npc_skin_guide/. The bar for effects: the My Hero Academia New Order work (vfx/client/FlagSword.java, NewOrder layers, docs/owner/mha/) and the Time Magic VFX (read only): real layered 3D solid geometry, glow, motion, never flat textured cards.
Write ${OUT}/STANDARD.md: exactly how those are built (files, formats, pipeline), the quality checklist for a follower's look and for an ability effect, mesh/quad budgets (rule 11), and how to port a preview into the mod later. Then build one reusable offline preview renderer under ${OUT}/_tool/ that draws (a) a player-shaped follower with skin, 3D armour/geo pieces and weapon from front/side/back and (b) a 3D effect made of solid/emissive quads with bloom, at 3 moments of its animation. Check if Blender is usable (try installing the bpy package into a temp venv); say plainly if not. Prove the tool with one test image and look at it.`, { ...O, label: 'standard', schema: DONE })

const results = await pipeline(IDS,
  id => agent(`${RULES}
Read ${OUT}/STANDARD.md and use the tool in ${OUT}/_tool/ (do not modify the shared tool; copy what you need). Follower id: ${id}. Study its current look (textures/entity/gacha, gacha_armour geo, docs/owner/art/npc_designs/${id}/), its card art and its skill kit (skill/kit/KitRows*.java, find the ${id} kit).
Make, in ${OUT}/${id}/: (1) look: judge the current look against the standard, then a new or refined skin + 3D pieces + weapon where it falls short (keep what is already good), rendered before and after; (2) effects: a distinct, character-specific 3D effect design for the kit's signature moves (at least the unique's strongest active, one defensive or movement move, and the ultimate if it has one), rendered at 3 moments each, with its quad budget; (3) DESIGN.md listing every other move and what effect family it uses, and the steps to port into the mod. Look at your renders and improve them until they pass the checklist.`, { ...O, phase: 'Design', label: 'design:' + id, schema: DONE }),
  (d, id) => d && agent(`${RULES}
You are a harsh art director. Open the images in ${OUT}/${id}/ and compare them with ${OUT}/STANDARD.md and the reference images it names. Do not edit anything. Fail anything that reads as a flat card, a recolour, a generic shape shared with other followers, or clipping/tilted/floating parts. List concrete fixes, most important first.`, { ...O, phase: 'Review', label: 'review:' + id, schema: VERDICT }),
  (v, id) => v && !v.pass ? agent(`${RULES}
Fix these review findings for follower ${id} in ${OUT}/${id}/, re-render, and look at the result:\n- ${v.fixes.join('\n- ')}`, { ...O, phase: 'Fix', label: 'fix:' + id, schema: DONE }).then(f => ({ id, fixed: f, fixes: v.fixes })) : { id, fixed: null, passed: !!v })

return { std, results }