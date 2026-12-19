// Study tool: renders many geo.json+texture pairs with one Blockbench session. node geo_batch.js out_dir ty dist geo:tex ...
const { chromium } = require('playwright'); const fs = require('fs');
(async () => {
  const [outDir, ty = '20', dist = '90', ...pairs] = process.argv.slice(2);
  const b = await chromium.launch({ args: ['--no-sandbox', '--use-gl=swiftshader', '--enable-unsafe-swiftshader'] });
  const pg = await b.newPage({ viewport: { width: 1200, height: 900 } });
  await pg.goto('https://web.blockbench.net/', { waitUntil: 'load', timeout: 90000 });
  await pg.waitForFunction('window.Codecs && window.Codecs.bedrock && window.Preview', null, { timeout: 90000 });
  await pg.evaluate(() => { document.querySelectorAll('.preview_gizmo, #preview .quad_view_button').forEach(e => e.style.display = 'none'); });
  const clip = { x: 368, y: 105, width: 516, height: 765 };
  for (const pr of pairs) {
    const [geo, tex] = pr.split(':'); const name = require('path').basename(geo).replace('.geo.json', '');
    try {
      const g = JSON.parse(fs.readFileSync(geo)); const t = 'data:image/png;base64,' + fs.readFileSync(tex).toString('base64');
      const info = await pg.evaluate(async ([g, t]) => { Project && Project.close && 0; Codecs.bedrock.load(g, { name: 'x.geo.json', path: '' });
        new Texture({ name: 'x.png' }).fromDataURL(t).add(false); await new Promise(r => setTimeout(r, 1200));
        Cube.all.forEach(c => c.applyTexture && c.applyTexture(Texture.all[Texture.all.length - 1], true)); return Cube.all.length; }, [g, t]);
      await pg.waitForTimeout(1500);
      for (const [k, [az, el]] of Object.entries({ front: [0, 0], three: [-35, 18], back: [180, 0] })) {
        await pg.evaluate(([az, el, dist, ty0]) => { const p = Preview.selected; p.setProjectionMode(false); const d = +dist, ty = +ty0, r = Math.PI / 180;
          p.camPers.position.set(Math.sin(az * r) * Math.cos(el * r) * -d, ty + Math.sin(el * r) * d, -Math.cos(az * r) * Math.cos(el * r) * d);
          p.controls.target.set(0, ty, 0); p.camPers.lookAt(0, ty, 0); p.controls.update(); p.render(); }, [az, el, dist, ty]);
        await pg.waitForTimeout(400); await pg.screenshot({ path: `${outDir}/${name}_${k}.png`, clip });
      }
      console.log(name, info, 'cubes');
      await pg.evaluate(() => { Project.close ? Project.close(true) : 0; });
    } catch (e) { console.log(name, 'FAIL', String(e).slice(0, 100)); }
  }
  await b.close();
})();
