// Study tool: opens a GeckoLib/Bedrock geo.json + texture in real Blockbench and screenshots 3 views. node geo_shot.js geo.json tex.png out.png [ty] [dist]
const { chromium } = require('playwright'); const fs = require('fs');
(async () => {
  const [geo, tex, out, ty = '16', dist = '80'] = process.argv.slice(2);
  const g = JSON.parse(fs.readFileSync(geo)); const t = 'data:image/png;base64,' + fs.readFileSync(tex).toString('base64');
  const b = await chromium.launch({ args: ['--no-sandbox', '--use-gl=swiftshader', '--enable-unsafe-swiftshader'] });
  const pg = await b.newPage({ viewport: { width: 1200, height: 900 } });
  const logs = []; pg.on('console', m => logs.push(m.text().slice(0, 200)));
  await pg.goto('https://web.blockbench.net/', { waitUntil: 'load', timeout: 90000 });
  await pg.waitForFunction('window.Codecs && window.Codecs.bedrock && window.Preview', null, { timeout: 90000 });
  const info = await pg.evaluate(async ([g, t]) => {
    Codecs.bedrock.load(g, { name: 'x.geo.json', path: '' }); 
    const tx = new Texture({ name: 'x.png' }).fromDataURL(t).add(false); 
    await new Promise(r => setTimeout(r, 1500));
    Texture.all.forEach(x => x.apply && x.apply(true));
    Cube.all.forEach(c => { c.applyTexture ? c.applyTexture(Texture.all[0], true) : 0; });
    return Cube.all.length + ' cubes';
  }, [g, t]);
  console.log(info);
  await pg.waitForTimeout(3000);
  const clip = { x: 368, y: 105, width: 516, height: 765 };
  await pg.evaluate(() => { document.querySelectorAll('.preview_gizmo, #preview .quad_view_button').forEach(e => e.style.display = 'none'); });
  for (const [k, [az, el]] of Object.entries({ front: [0, 0], three: [-35, 18], back: [180, 0] })) {
    await pg.evaluate(([az, el, dist, ty0]) => { const pr = Preview.selected; pr.setProjectionMode(false); const d = +dist, ty = +ty0, r = Math.PI / 180;
      pr.camPers.position.set(Math.sin(az * r) * Math.cos(el * r) * -d, ty + Math.sin(el * r) * d, -Math.cos(az * r) * Math.cos(el * r) * d);
      pr.controls.target.set(0, ty, 0); pr.camPers.lookAt(0, ty, 0); pr.controls.update(); pr.render(); }, [az, el, dist, ty]);
    await pg.waitForTimeout(600); await pg.screenshot({ path: out.replace('.png', '_' + k + '.png'), clip });
  }
  console.log(logs.filter(l => /rror/.test(l)).slice(0, 4)); await b.close();
})();
