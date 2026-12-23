// Builds the 48 card creatures inside Blockbench (web app, driven with Playwright): groups and cubes through the editor's own API from the part
// layout of tools/creature_voxel (build_parts.py), then saves a .bbmodel and exports the geo with Blockbench's Bedrock codec.
//   node tools/blockbench/build_creatures.js [id ...]     (run build_parts.py --install first; needs web.blockbench.net)
if (require.main === module) { console.log("superseded: the card creatures are now made by tools/creature_designs/make_designs.py; this script ignores cube rotation and would break them"); process.exit(1); }
const { chromium } = require('playwright');
const fs = require('fs'), path = require('path');
const ROOT = path.resolve(__dirname, '../..'), RES = path.join(ROOT, 'src/main/resources/assets/anime_multiverse');
const ids = process.argv.length > 2 ? process.argv.slice(2) : fs.readdirSync(path.join(ROOT, 'docs/owner/card_art')).filter(f => f.endsWith('.png')).map(f => f.slice(0, -4)).sort();

(async () => {
  const b = await chromium.launch({ proxy: process.env.HTTPS_PROXY ? { server: process.env.HTTPS_PROXY } : undefined, args: ['--use-gl=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist'] });
  const p = await b.newPage({ viewport: { width: 1280, height: 760 } });
  await p.goto('https://web.blockbench.net/', { timeout: 90000 });
  await p.waitForFunction(() => window.Blockbench && window.Codecs && window.Formats && window.newProject, null, { timeout: 90000 });
  let bad = 0;
  for (const id of ids) {
    const gp = `${RES}/geo/entity/summon_${id}_new.geo.json`;
    const geo = JSON.parse(fs.readFileSync(gp)), anim = fs.readFileSync(`${RES}/animations/entity/summon_${id}_new.animation.json`, 'utf8');
    const png = 'data:image/png;base64,' + fs.readFileSync(`${RES}/textures/entity/summon_${id}_new.png`).toString('base64');
    const out = await p.evaluate(async ({ id, geo, anim, png }) => {
      const g = geo['minecraft:geometry'][0], d = g.description;
      newProject(Formats.bedrock);
      Project.name = 'summon_' + id; Project.model_identifier = 'summon_' + id; Project.geometry_name = 'summon_' + id;
      Project.texture_width = d.texture_width; Project.texture_height = d.texture_height;
      Project.visible_box = [d.visible_bounds_width, d.visible_bounds_height, d.visible_bounds_offset[1]];
      const tex = new Texture({ name: `summon_${id}_new.png` }).fromDataURL(png).add(false);
      await new Promise(r => setTimeout(r, 30));
      tex.uv_width = d.texture_width; tex.uv_height = d.texture_height;
      const groups = {};
      for (const bone of g.bones) {
        const pv = bone.pivot || [0, 0, 0];
        const grp = new Group({ name: bone.name, origin: [-pv[0], pv[1], pv[2]] }).init();
        grp.addTo(bone.parent ? groups[bone.parent] : undefined); groups[bone.name] = grp;
        for (const c of bone.cubes || []) {
          const [ox, oy, oz] = c.origin, [sx, sy, sz] = c.size;
          const cube = new Cube({ name: bone.name, box_uv: false, from: [-(ox + sx), oy, oz], to: [-ox, oy + sy, oz + sz], origin: [-pv[0], pv[1], pv[2]] }).init();
          cube.addTo(grp);
          for (const k in cube.faces) {
            const f = c.uv[k], face = cube.faces[k];
            if (!f) { face.texture = null; continue; }
            const [u, v] = f.uv, [w, h] = f.uv_size;
            face.uv = (k === 'up' || k === 'down') ? [u + w, v + h, u, v] : [u, v, u + w, v + h];
            face.texture = tex.uuid;
          }
        }
      }
      let animations = 0;
      try { Animator.loadFile({ path: `summon_${id}_new.animation.json`, content: anim }); animations = Animation.all.length; } catch (e) { animations = 'error ' + e; }
      Canvas.updateAll();
      const toObj = x => typeof x === 'string' ? JSON.parse(x) : x;
      return { geo: toObj(Codecs.bedrock.compile()), bbmodel: Codecs.project.compile(), animations };
    }, { id, geo, anim, png });
    // the export must describe the same model that went in
    const flat = j => j['minecraft:geometry'][0].bones.flatMap(bn => (bn.cubes || []).map(c => [bn.name, ...c.origin.map(v => v.toFixed(2)), ...c.size.map(v => v.toFixed(2)),
      ...Object.keys(c.uv).sort().map(k => k + c.uv[k].uv.concat(c.uv[k].uv_size).join(','))].join(' '))).sort().join('\n');
    const same = flat(geo) === flat(out.geo) && out.animations === 4;
    if (!same) { bad++; console.log('DIFF', id, out.animations, '\n' + flat(geo).split('\n')[0], '\n' + flat(out.geo).split('\n')[0]); continue; }
    fs.writeFileSync(path.join(ROOT, `tools/blockbench/creatures/summon_${id}.bbmodel`), typeof out.bbmodel === 'string' ? out.bbmodel : JSON.stringify(out.bbmodel));
    out.geo['minecraft:geometry'][0].description.identifier = 'geometry.summon_' + id;
    fs.writeFileSync(gp, JSON.stringify(out.geo));
    if (['teddy', 'mousey', 'gaisei'].includes(id)) {
      await p.waitForTimeout(1500);
      await p.evaluate(() => { const pv = Preview.selected; pv.camera.position.set(-38, 30, -52); pv.controls.target.set(0, 11, 0); pv.controls.update(); });
      await p.waitForTimeout(1500);
      await p.screenshot({ path: path.join(ROOT, `docs/owner/previews/blockbench_${id}.png`) });
    }
    console.log('ok', id);
  }
  await b.close();
  console.log('built', ids.length - bad, 'differing', bad);
  process.exit(bad ? 1 : 0);
})().catch(e => { console.log(String(e).slice(0, 800)); process.exit(1); });
