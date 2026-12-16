// Like gacha_shot.js but renders the WITH-armour and WITHOUT-armour sets (cubes named A_* hidden) in front/three/back.
// Run: NODE_PATH=$(npm root -g) node tools/blockbench/gacha_shot2.js <name> <outprefix> [ty] [dist] [hideRegex=^A_]
const { chromium } = require('playwright');
const fs = require('fs'), path = require('path');
(async () => {
  const [name, out, ty = '30', dist = '150', hide = '^A_', wide = '', tx = '0'] = process.argv.slice(2);
  const model = JSON.parse(fs.readFileSync(path.join(__dirname, 'gacha', name + '.bbmodel')));
  const b = await chromium.launch({ args: ['--no-sandbox', '--use-gl=swiftshader', '--enable-unsafe-swiftshader'] });
  const pg = await b.newPage({ viewport: { width: 1200, height: 900 } });
  await pg.goto('https://web.blockbench.net/', { waitUntil: 'load', timeout: 90000 });
  await pg.waitForFunction('window.Codecs && window.Codecs.project && window.Preview', null, { timeout: 90000 });
  await pg.evaluate(m => { Codecs.project.load(m, { name: m.name + '.bbmodel', path: '' }); }, model);
  await pg.waitForTimeout(3500);
  const clip = wide ? { x: 250, y: 105, width: 700, height: 765 } : { x: 368, y: 105, width: 516, height: 765 };
  await pg.evaluate(() => { document.querySelectorAll('.preview_gizmo, #preview .quad_view_button').forEach(e => e.style.display = 'none'); });
  const views = { front: [0, 0], three: [-35, 18], back: [180, 0] };
  for (const mode of ['armour', 'nude']) {
    await pg.evaluate(([mode, hide]) => { const re = new RegExp(hide); Cube.all.forEach(c => { c.visibility = mode === 'armour' || !re.test(c.name); }); Canvas.updateVisibility(); Canvas.updateAllPositions(); Preview.selected.render(); }, [mode, hide]);
    for (const [k, [az, el]] of Object.entries(views)) {
      await pg.evaluate(([az, el, dist, ty0, tx]) => {
        const pr = Preview.selected; pr.setProjectionMode(false); const d = +dist, ty = +ty0, rad = Math.PI / 180;
        const X = +tx; pr.camPers.position.set(X + Math.sin(az * rad) * Math.cos(el * rad) * -d, ty + Math.sin(el * rad) * d, -Math.cos(az * rad) * Math.cos(el * rad) * d);
        pr.controls.target.set(X, ty, 0); pr.camPers.lookAt(X, ty, 0); pr.controls.update(); pr.render();
      }, [az, el, dist, ty, tx]);
      await pg.waitForTimeout(500);
      await pg.screenshot({ path: out + '_' + k + '_' + mode + '.png', clip });
    }
  }
  await b.close();
})();
