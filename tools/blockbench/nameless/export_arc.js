// Opens a .bbmodel (with animations) in the real web Blockbench and writes the Bedrock/GeckoLib files:  node export_arc.js in.bbmodel geo_out.json anim_out.json geometry_name
const { chromium } = require('playwright'); const fs = require('fs');
(async () => {
  const [inp, geoOut, animOut, gname] = process.argv.slice(2);
  const model = JSON.parse(fs.readFileSync(inp));
  const b = await chromium.launch({ args: ['--no-sandbox', '--use-gl=swiftshader', '--enable-unsafe-swiftshader'] });
  const pg = await b.newPage({ viewport: { width: 1200, height: 900 } });
  await pg.goto('https://web.blockbench.net/', { waitUntil: 'load', timeout: 120000 });
  await pg.waitForFunction('window.Codecs && window.Codecs.project && window.Preview', null, { timeout: 120000 });
  await pg.evaluate(m => { Codecs.project.load(m, { name: m.name + '.bbmodel', path: '' }); }, model);
  await pg.waitForTimeout(3000);
  const r = await pg.evaluate((gname) => {
    try { Project.geometry_name = gname; } catch (e) {}
    const geo = Codecs.bedrock.compile({ raw: true });
    const anims = {};
    for (const a of Animation.all) anims[a.name] = a.compileBedrockAnimation();
    return { geo, anims, n: Animation.all.length };
  }, gname);
  fs.writeFileSync(geoOut, JSON.stringify(r.geo, null, 1));
  fs.writeFileSync(animOut, JSON.stringify({ format_version: '1.8.0', animations: r.anims }, null, 1));
  console.log('animations', r.n); await b.close();
})();
