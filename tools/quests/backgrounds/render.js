// node render.js <outdir> <sizes.json> [key ...]: draws the chapter pictures (sizes.json = {key: [w, h]}, made by ../backgrounds.py)
const fs = require('fs'), path = require('path'), { chromium } = require('playwright'), { Pic } = require('./kit.js'), scenes = require('./scenes.js');
(async () => {
  const [out, sizes, ...only] = process.argv.slice(2), S = JSON.parse(fs.readFileSync(sizes)), b = await chromium.launch(), pg = await b.newPage();
  for (const k of Object.keys(scenes)) {
    if (only.length && !only.includes(k)) continue;
    const [w, h] = S[k], p = new Pic(w, h, [...k].reduce((a, c) => a * 31 + c.charCodeAt(0) & 0xffff, 7));
    scenes[k](p, w, h, Math.min(w, h) / 100);
    await pg.setViewportSize({ width: w, height: h });
    await pg.setContent(`<style>*{margin:0}body{background:transparent}svg{display:block}</style>${p.svg()}`);
    await pg.screenshot({ path: path.join(out, k + '.png'), omitBackground: true });
  }
  await b.close();
})();
