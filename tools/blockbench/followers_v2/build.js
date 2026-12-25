// Builds the six vanilla-style followers inside Blockbench through its editor API, saves .bbmodel and exports the geo (no cube rotations are used here).
const { chromium } = require('playwright');
const fs = require('fs'), path = require('path');
const HERE = __dirname;
const ids = ['mousey', 'denka', 'hopper', 'amaebi', 'chappy', 'jack'];

(async () => {
  const b = await chromium.launch({ proxy: process.env.HTTPS_PROXY ? { server: process.env.HTTPS_PROXY } : undefined, args: ['--use-gl=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist'] });
  const p = await b.newPage({ viewport: { width: 1280, height: 760 } });
  await p.goto('https://web.blockbench.net/', { timeout: 90000 });
  await p.waitForFunction(() => window.Blockbench && window.Codecs && window.Formats && window.newProject, null, { timeout: 90000 });
  let bad = 0;
  for (const id of ids) {
    const gp = `${HERE}/summon_${id}.geo.json`;
    const geo = JSON.parse(fs.readFileSync(gp)), anim = fs.readFileSync(`${HERE}/summon_${id}.animation.json`, 'utf8');
    const png = 'data:image/png;base64,' + fs.readFileSync(`${HERE}/summon_${id}.png`).toString('base64');
    const out = await p.evaluate(async ({ id, geo, anim, png }) => {
      const g = geo['minecraft:geometry'][0], d = g.description;
      newProject(Formats.bedrock);
      Project.name = 'summon_' + id; Project.model_identifier = 'summon_' + id; Project.geometry_name = 'summon_' + id;
      Project.texture_width = d.texture_width; Project.texture_height = d.texture_height;
      Project.visible_box = [d.visible_bounds_width, d.visible_bounds_height, d.visible_bounds_offset[1]];
      const tex = new Texture({ name: `summon_${id}.png` }).fromDataURL(png).add(false);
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
      try { Animator.loadFile({ path: `summon_${id}.animation.json`, content: anim }); animations = Animation.all.length; } catch (e) { animations = 'error ' + e; }
      Canvas.updateAll();
      const toObj = x => typeof x === 'string' ? JSON.parse(x) : x;
      return { geo: toObj(Codecs.bedrock.compile()), bbmodel: Codecs.project.compile(), animations };
    }, { id, geo, anim, png });
    // the export must describe the same model that went in
    const flat = j => j['minecraft:geometry'][0].bones.flatMap(bn => (bn.cubes || []).map(c => [bn.name, ...c.origin.map(v => v.toFixed(2)), ...c.size.map(v => v.toFixed(2)),
      ...Object.keys(c.uv).sort().map(k => k + c.uv[k].uv.concat(c.uv[k].uv_size).join(','))].join(' '))).sort().join('\n');
    const same = flat(geo) === flat(out.geo) && out.animations === 4;
    if (!same) { bad++; console.log('DIFF', id, out.animations, '\n' + flat(geo).split('\n')[0], '\n' + flat(out.geo).split('\n')[0]); continue; }
    fs.writeFileSync(`${HERE}/summon_${id}.bbmodel`, typeof out.bbmodel === 'string' ? out.bbmodel : JSON.stringify(out.bbmodel));
    out.geo['minecraft:geometry'][0].description.identifier = 'geometry.summon_' + id;
    fs.writeFileSync(gp, JSON.stringify(out.geo));
    console.log('ok', id);
  }
  await b.close();
  console.log('built', ids.length - bad, 'differing', bad);
  process.exit(bad ? 1 : 0);
})().catch(e => { console.log(String(e).slice(0, 800)); process.exit(1); });
