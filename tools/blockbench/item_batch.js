// Study tool: renders vanilla item-model json (cube lists) in real Blockbench. node item_batch.js out_dir assets_root name...
const { chromium } = require('playwright'); const fs = require('fs'), path = require('path');
(async () => {
  const [outDir, root, ...names] = process.argv.slice(2);
  const b = await chromium.launch({ args: ['--no-sandbox', '--use-gl=swiftshader', '--enable-unsafe-swiftshader'] });
  const pg = await b.newPage({ viewport: { width: 1200, height: 900 } });
  await pg.goto('https://web.blockbench.net/', { waitUntil: 'load', timeout: 90000 });
  await pg.waitForFunction('window.Codecs && window.Codecs.java_block && window.Preview', null, { timeout: 90000 });
  await pg.evaluate(() => { document.querySelectorAll('.preview_gizmo, #preview .quad_view_button').forEach(e => e.style.display = 'none'); });
  const clip = { x: 368, y: 105, width: 516, height: 765 };
  for (const n of names) {
    try {
      const m = JSON.parse(fs.readFileSync(`${root}/models/item/${n}.json`)); const t = Object.values(m.textures || {})[0];
      const tp = `${root}/textures/${t.replace(/^[a-z_]+:/, '')}.png`; const td = 'data:image/png;base64,' + fs.readFileSync(tp).toString('base64');
      const info = await pg.evaluate(async ([m, td]) => { Codecs.java_block.load(m, { name: 'x.json', path: '' }); new Texture({ name: 'x.png' }).fromDataURL(td).add(false); await new Promise(r => setTimeout(r, 1000));
        Cube.all.forEach(c => c.applyTexture && c.applyTexture(Texture.all[Texture.all.length - 1], true)); return Cube.all.length; }, [m, td]);
      await pg.waitForTimeout(1200);
      for (const [k, [az, el]] of Object.entries({ three: [-35, 18], front: [0, 0] })) {
        await pg.evaluate(([az, el, DIST]) => { const p = Preview.selected; p.setProjectionMode(false); const d = DIST, ty = 8, r = Math.PI / 180;
          p.camPers.position.set(Math.sin(az * r) * Math.cos(el * r) * -d, ty + Math.sin(el * r) * d, -Math.cos(az * r) * Math.cos(el * r) * d);
          p.controls.target.set(0, ty, 0); p.camPers.lookAt(0, ty, 0); p.controls.update(); p.render(); }, [az, el, +(process.env.DIST || 34)]);
        await pg.waitForTimeout(400); await pg.screenshot({ path: `${outDir}/item_${n}_${k}.png`, clip });
      }
      console.log(n, info, 'cubes'); await pg.evaluate(() => { Project.close ? Project.close(true) : 0; });
    } catch (e) { console.log(n, 'FAIL', String(e).slice(0, 120)); }
  }
  await b.close();
})();
