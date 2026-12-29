// Opens a follower .bbmodel in the real Blockbench (web.blockbench.net, headless Chromium) and screenshots it. Run: node tools/blockbench/gacha_shot.js sr_0 out.png
const { chromium } = require('playwright');
const fs = require('fs'), path = require('path');
(async () => {
  const [name, out, ty = '16', dist = '70'] = process.argv.slice(2);
  const model = JSON.parse(fs.readFileSync(path.join(__dirname, '..', 'gacha', name + '.bbmodel')));
  const b = await chromium.launch({ args: ['--no-sandbox', '--use-gl=swiftshader', '--enable-unsafe-swiftshader'] });
  const pg = await b.newPage({ viewport: { width: 1200, height: 900 } });
  const logs = []; pg.on('console', m => logs.push(m.text().slice(0, 160)));
  await pg.goto('https://web.blockbench.net/', { waitUntil: 'load', timeout: 90000 });
  await pg.waitForFunction('window.Codecs && window.Codecs.project && window.Preview', null, { timeout: 90000 });
  await pg.evaluate(m => { Codecs.project.load(m, { name: m.name + '.bbmodel', path: '' }); }, model);
  await pg.waitForTimeout(4000);
  const clip = { x: 368, y: 105, width: 516, height: 765 };
  await pg.evaluate(() => { document.querySelectorAll('.preview_gizmo, #preview .quad_view_button').forEach(e => e.style.display = 'none'); });
  const views = { front: [0, 0], three: [-35, 18], back: [180, 0] };
  for (const [k, [az, el]] of Object.entries(views)) {
    await pg.evaluate(([az, el, dist, ty0]) => {
      const pr = Preview.selected; pr.setProjectionMode(false); pr.renderer.setClearColor(0xe4e8ee, 1); if (Canvas.scene) Canvas.scene.background = null; pr.scene && (pr.scene.background = null);
      const d = +dist, ty = +ty0, rad = Math.PI / 180;
      pr.camPers.position.set(Math.sin(az * rad) * Math.cos(el * rad) * -d, ty + Math.sin(el * rad) * d, -Math.cos(az * rad) * Math.cos(el * rad) * d);
      pr.controls.target.set(0, ty, 0); pr.camPers.lookAt(0, ty, 0); pr.controls.update(); pr.render();
    }, [az, el, dist, ty]);
    await pg.waitForTimeout(600);
    await pg.screenshot({ path: out.replace('.png', '_' + k + '.png'), clip });
  }
  console.log('errors', logs.filter(l => /rror/.test(l)).slice(0, 5));
  await b.close();
})();
