export const meta = {
  name: 'weapon-rework-previews',
  description: 'Preview-only remakes of follower weapons, katana/greatsword/shield families and the Wavecaller Adept',
  phases: [{ title: 'Design' }, { title: 'Review' }, { title: 'Fix' }],
}
const O = { model: 'opus', effort: 'medium' }
const ROOT = '/home/user/Black-Clover-Tensura-Addon'
const OUT = 'docs/owner/art/follower_rework/weapons'
const RULES = `Repo ${ROOT} (Minecraft mod, NeoForge 1.21.1). PREVIEW ONLY: the owner approves before anything enters the mod. Never edit anything under src/ or existing tools, never run state-changing git commands, never delete existing files, no paid or uploading tools, no other agents. Write only under ${OUT}/ (temporary files in your own mktemp dir). Say honestly what was made in Blender/Blockbench and what was scripted (CLAUDE.md rules 14, 15); never present an offline render as in-game.
Owner's words on weapons: the Wavecaller Staff is atrocious, far too thick, the orb in its centre barely visible; staffs must look magical with a glowing aura around them; katanas must look like actual katanas; great swords and shields too; they need to be much better. Standard: Minecraft-like (cube-built or low-poly, pixel textures), high quality, the Genesis Demon-Slayer (tools/gen_weapon_models.py, client/WeaponRenderer.java, tools/item_preview/preview_weapons.py) is the bar: slim true silhouette, layered detail, real 3D glow and aura. Render front, side, in-hand on a player figure, BEFORE and AFTER, look at your renders and improve until they pass. Write DESIGN.md with glow/aura design, quad budget and port steps.`
const DONE = { type: 'object', properties: { summary: { type: 'string' }, files: { type: 'array', items: { type: 'string' } }, problems: { type: 'string' } }, required: ['summary','files','problems'] }
const VERDICT = { type: 'object', properties: { pass: { type: 'boolean' }, fixes: { type: 'array', items: { type: 'string' } } }, required: ['pass','fixes'] }
const JOBS = [
  ['wavecaller_staff', 'Remake the Wavecaller Staff (tools/blockbench/gen_wavecaller_staff.py, textures/entity/gacha/wavecaller.png for its colours): slim shaft, a large clearly visible floating water orb inside an open trident head, water aura.'],
  ['emberwake_staff', 'Remake the Emberwake Staff (item emberwake_staff).'],
  ['moonblades', 'Remake the Waxing and Waning Moonblades of the Moonblade Dancer.'],
  ['rimefang_orrery', 'Remake the Rimefang Dagger and the Starless Orrery.'],
  ['aegis_regalia', 'Remake the Bastion Aegis shield and the Sanguine Regalia.'],
  ['veilbow_brokenbond', 'Remake the Veilbow and Brokenbond.'],
  ['gear_lower_ranks', 'Audit the weapons FollowerGear gives the other followers (gacha/FollowerGear.java) and remake the weak ones, staffs first.'],
  ['katanas', 'Audit every katana in the mod; render the current ones on one sheet, then remake the worst three as true katanas (curve, tsuba, wrapped tsuka, kissaki, hamon).'],
  ['greatswords', 'Audit every greatsword in the mod; sheet of current ones, remake the worst three.'],
  ['shields', 'Audit every shield in the mod; sheet of current ones, remake the worst three.'],
  ['wavecaller_adept', 'Not a weapon: the follower Wavecaller Adept (card tidecaller). Judge and remake her look to Creator of Avatars / Miren quality (npc_skin_guide/) and design distinct 3D water effects for wave_lash, pearl_ward and tidecallers_dominion, rendered at 3 moments each. Use her staff from a simple placeholder.'],
]
const results = await pipeline(JOBS,
  ([id, job]) => agent(`${RULES}\nYour job (folder ${OUT}/${id}/): ${job}`, { ...O, phase: 'Design', label: 'design:' + id, schema: DONE }),
  (d, [id]) => d && agent(`${RULES}\nYou are a harsh art director. Edit nothing. Open the images in ${OUT}/${id}/ and fail anything thick, flat, illegible, unmagical, or not true to its weapon type. List concrete fixes, most important first.`, { ...O, phase: 'Review', label: 'review:' + id, schema: VERDICT }),
  (v, [id]) => v && !v.pass ? agent(`${RULES}\nFix these findings in ${OUT}/${id}/, re-render and look:\n- ${v.fixes.join('\n- ')}`, { ...O, phase: 'Fix', label: 'fix:' + id, schema: DONE }) : { id, passed: !!v })
return results