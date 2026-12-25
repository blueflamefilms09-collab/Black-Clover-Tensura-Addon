// Opens .bbmodel files in the real web Blockbench (headless Chromium) and screenshots views of each.
// node tools/blockbench/nameless/shot.js jobs.json
// jobs.json = [{file, out, views:{name:[azimuthDeg, elevationDeg]}, ty, dist, white, w, h}]  (white = plain white background, for the black outline test)
const { chromium } = require('playwright');
const fs = require('fs');
(async () => {
  const jobs = JSON.parse(fs.readFileSync(process.argv[2]));
  const b = await chromium.launch({ args: ['--no-sandbox', '--use-gl=swiftshader', '--enable-unsafe-swiftshader'] });
  const ctx = await b.newContext({ viewport: { width: 1500, height: 1100 }, deviceScaleFactor: 2 });
  const pg = await ctx.newPage();
  const logs = []; pg.on('console', m => logs.push(m.text().slice(0, 160)));
  await pg.goto('https://web.blockbench.net/', { waitUntil: 'load', timeout: 120000 });
  await pg.waitForFunction('window.Codecs && window.Codecs.project && window.Preview', null, { timeout: 120000 });
  for (const job of jobs) {
    const model = JSON.parse(fs.readFileSync(job.file));
    await pg.evaluate(m => { Codecs.project.load(m, { name: m.name + '.bbmodel', path: '' }); }, model);
    await pg.waitForTimeout(2500);
    await pg.evaluate((white) => {
      document.querySelectorAll('.preview_gizmo, #preview .quad_view_button').forEach(e => e.style.display = 'none');
      try { Canvas.gizmos.forEach(g => g.visible = false); } catch (e) {}
      try { Canvas.scene.children.forEach(c => { if (c.name === 'grid_helper' || c.isGridHelper) c.visible = false; }); Canvas.ground_plane && (Canvas.ground_plane.visible = false); } catch (e) {}
      try { if (white) Canvas.scene.background = new THREE.Color(0xffffff); } catch (e) {}
      try { Blockbench.Settings && 0; } catch (e) {}
    }, !!job.white);
    const rect = await pg.evaluate(() => { const r = Preview.selected.canvas.getBoundingClientRect(); return { x: r.x, y: r.y, width: r.width, height: r.height }; });
    const W = job.w || 640, H = job.h || 900; const clip = { x: rect.x + (rect.width - W) / 2, y: rect.y + (rect.height - H) / 2, width: W, height: H };
    for (const [k, [az, el]] of Object.entries(job.views)) {
      await pg.evaluate(([az, el, dist, ty0, tx0]) => {
        const pr = Preview.selected; pr.setProjectionMode(false);
        const d = +dist, ty = +ty0, tx = +tx0, rad = Math.PI / 180;
        pr.camPers.position.set(tx + Math.sin(az * rad) * Math.cos(el * rad) * -d, ty + Math.sin(el * rad) * d, -Math.cos(az * rad) * Math.cos(el * rad) * d);
        pr.controls.target.set(tx, ty, 0); pr.camPers.lookAt(tx, ty, 0); pr.controls.update(); pr.render();
      }, [az, el, job.dist || 120, job.ty || 26, job.tx || 0]);
      await pg.waitForTimeout(500);
      await pg.screenshot({ path: job.out + '_' + k + '.png', clip });
    }
    await pg.evaluate(() => { try { Project.close(true); } catch (e) {} });
  }
  const errs = logs.filter(l => /rror/.test(l)).slice(0, 6); if (errs.length) console.log('console errors', errs);
  await b.close();
})();
