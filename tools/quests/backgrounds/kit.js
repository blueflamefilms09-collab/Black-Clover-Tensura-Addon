// Painting kit of the quest book's chapter pictures: night skies, hills, glowing line art, all as SVG drawn by the browser (own drawings, nothing taken from the anime).
let n = 0;
const id = p => p + (++n);
const rnd = s => () => { s |= 0; s = s + 0x6D2B79F5 | 0; let t = Math.imul(s ^ s >>> 15, 1 | s); t = t + Math.imul(t ^ t >>> 7, 61 | t) ^ t; return ((t ^ t >>> 14) >>> 0) / 4294967296; };
const f = v => (+v).toFixed(1);
class Pic {
  constructor(w, h, seed) { this.W = w; this.H = h; this.r = rnd(seed); this.seed = seed; this.defs = ''; this.o = ''; }
  add(s) { this.o += s; return this; }
  lin(stops, x2 = 0, y2 = 1) { const i = id('g'); this.defs += `<linearGradient id="${i}" x1="0" y1="0" x2="${x2}" y2="${y2}">${stops.map(([o, c, a = 1]) => `<stop offset="${o}" stop-color="${c}" stop-opacity="${a}"/>`).join('')}</linearGradient>`; return `url(#${i})`; }
  rad(stops) { const i = id('r'); this.defs += `<radialGradient id="${i}">${stops.map(([o, c, a = 1]) => `<stop offset="${o}" stop-color="${c}" stop-opacity="${a}"/>`).join('')}</radialGradient>`; return `url(#${i})`; }
  blur(d) { const i = id('b'); this.defs += `<filter id="${i}" x="-50%" y="-50%" width="200%" height="200%"><feGaussianBlur stdDeviation="${d}"/></filter>`; return `url(#${i})`; }
  sky(...c) { return this.add(`<rect width="${this.W}" height="${this.H}" fill="${this.lin(c.map((x, k) => [k / (c.length - 1), x]))}"/>`); }
  clouds(col, a = .8, fx = .004, fy = .009, cut = .45, y0 = 0, y1 = 1) {
    const i = id('c'), m = id('m'), v = parseInt(col.slice(1), 16), k = [(v >> 16) / 255, (v >> 8 & 255) / 255, (v & 255) / 255];
    const fade = this.lin([[0, y0 > 0 ? '#000' : '#fff'], [Math.max(.01, y0), '#fff'], [Math.min(.99, y1), y1 < 1 ? '#000' : '#fff'], [1, y1 < 1 ? '#000' : '#fff']]);              // first: it adds to defs itself
    this.defs += `<filter id="${i}" x="0" y="0" width="1" height="1"><feTurbulence type="fractalNoise" baseFrequency="${fx} ${fy}" numOctaves="5" seed="${this.seed + n}"/><feColorMatrix values="0 0 0 0 ${k[0]} 0 0 0 0 ${k[1]} 0 0 0 0 ${k[2]} 2.6 1.2 0 0 ${-1.75 - (cut - .5) * 3}"/></filter>`
      + `<mask id="${m}"><rect width="${this.W}" height="${this.H}" fill="${fade}"/></mask>`;
    return this.add(`<g mask="url(#${m})"><rect width="${this.W}" height="${this.H}" filter="url(#${i})" opacity="${a}"/></g>`);
  }
  stars(k, col = '#fff', y1 = .7) { let s = ''; for (let i = 0; i < k; i++) { const q = this.r(); s += `<circle cx="${f(this.r() * this.W)}" cy="${f(this.r() * this.H * y1)}" r="${f(.6 + q * q * 1.7)}" fill="${col}" opacity="${f(.35 + this.r() * .65)}"/>`; } return this.add(s); }
  spark(x, y, r, col = '#fff') { return this.add(`<g transform="translate(${f(x)} ${f(y)})"><circle r="${f(r * 1.5)}" fill="${this.rad([[0, col, .5], [1, col, 0]])}"/><path d="M0 ${-r}Q0 0 ${r} 0Q0 0 0 ${r}Q0 0 ${-r} 0Q0 0 0 ${-r}Z" fill="#fff"/></g>`); }
  sparks(k, col, x0 = 0, y0 = 0, x1 = 1, y1 = 1, r = 9) { for (let i = 0; i < k; i++) this.spark((x0 + this.r() * (x1 - x0)) * this.W, (y0 + this.r() * (y1 - y0)) * this.H, 2 + this.r() * this.r() * r, col); return this; }
  light(x, y, r, col, a = .8) { return this.add(`<circle cx="${f(x)}" cy="${f(y)}" r="${f(r)}" fill="${this.rad([[0, col, a], [.35, col, a * .45], [1, col, 0]])}"/>`); }
  moon(x, y, r, col = '#f3f0ff', halo = '#9db4ff') {
    const c = id('k'), t = id('t');
    this.light(x, y, r * 2.6, halo, .75);
    this.defs += `<clipPath id="${c}"><circle cx="${x}" cy="${y}" r="${r}"/></clipPath><filter id="${t}" x="0" y="0" width="1" height="1"><feTurbulence type="fractalNoise" baseFrequency="${f(1) * 2.2 / r}" numOctaves="4" seed="${this.seed}"/><feColorMatrix values="0 0 0 0 .3 0 0 0 0 .3 0 0 0 0 .5 1.7 0 0 0 -.75"/></filter>`;
    return this.add(`<circle cx="${x}" cy="${y}" r="${r}" fill="${col}"/><g clip-path="url(#${c})"><rect x="${x - r}" y="${y - r}" width="${2 * r}" height="${2 * r}" filter="url(#${t})" opacity=".5"/><circle cx="${x + r * .5}" cy="${y + r * .45}" r="${r * 1.25}" fill="none" stroke="#fff" stroke-width="${r * .16}" opacity=".35" filter="${this.blur(r * .1)}"/></g>`);
  }
  ridge(y, amp, seed, step = 14, rough = 0) { const q = rnd(seed), a = [0, 1, 2, 3].map(() => q() * 7), P = []; for (let x = -20; x <= this.W + 20; x += step) P.push([x, y * this.H + amp * this.H * (.55 * Math.sin(x / this.W * 3.1 + a[0]) + .28 * Math.sin(x / this.W * 7.3 + a[1]) + .14 * Math.sin(x / this.W * 17 + a[2])) + (q() - .5) * rough]); return P; }
  hills(y, amp, col, seed, { rim, tuft = 0, rough = 0, step = 14, low = '#04040c' } = {}) {
    const P = this.ridge(y, amp, seed, step, rough), d = 'M' + P.map(p => f(p[0]) + ' ' + f(p[1])).join('L');
    this.add(`<path d="${d}L${this.W + 20} ${this.H + 20}L-20 ${this.H + 20}Z" fill="${this.lin([[0, col], [.35, col], [1, low]])}"/>`);
    if (rim) this.add(`<path d="${d}" fill="none" stroke="${rim}" stroke-width="5" opacity=".45" filter="${this.blur(4)}"/><path d="${d}" fill="none" stroke="${rim}" stroke-width="1.3" opacity=".8"/>`);
    if (tuft) { let s = ''; for (let i = 0; i < P.length - 1; i++) for (let k = 0; k < 3; k++) { const t = this.r(), x = P[i][0] + t * step, yy = P[i][1] + t * (P[i + 1][1] - P[i][1]), h = tuft * (.4 + this.r()); s += `M${f(x - 1.6)} ${f(yy + 3)}L${f(x + (this.r() - .5) * h * .7)} ${f(yy - h)}L${f(x + 1.6)} ${f(yy + 3)}`; } this.add(`<path d="${s}Z" fill="${col}"/>`); }
    this.last = P; return this;
  }
  at(x) { const P = this.last; let i = 0; while (i < P.length - 2 && P[i + 1][0] < x) i++; const t = (x - P[i][0]) / (P[i + 1][0] - P[i][0]); return P[i][1] + t * (P[i + 1][1] - P[i][1]); }
  fill(d, col, extra = '') { return this.add(`<path d="${d}" fill="${col}" ${extra}/>`); }
  line(d, col, w = 1.5, a = 1) { return this.add(`<path d="${d}" fill="none" stroke="${col}" stroke-width="${w}" opacity="${a}" stroke-linejoin="round" stroke-linecap="round"/>`); }
  neon(d, col, w = 3, core = '#ffffff', extra = '') { return this.add(`<g ${extra} fill="none" stroke-linejoin="round" stroke-linecap="round"><path d="${d}" stroke="${col}" stroke-width="${w * 6}" opacity=".35" filter="${this.blur(w * 5)}"/><path d="${d}" stroke="${col}" stroke-width="${w * 2.6}" opacity=".85" filter="${this.blur(w * 1.3)}"/><path d="${d}" stroke="${core}" stroke-width="${w}"/></g>`); }
  haze(y, h, col, a = .5) { return this.add(`<rect y="${y * this.H}" width="${this.W}" height="${h * this.H}" fill="${this.lin([[0, col, 0], [.5, col, a], [1, col, 0]])}"/>`); }
  rays(x, y, r, col, k = 14, a = .22) { let s = ''; for (let i = 0; i < k; i++) { const t = i / k * 6.283 + this.r() * .3, d = .03 + this.r() * .07; s += `M${f(x)} ${f(y)}L${f(x + r * Math.cos(t - d))} ${f(y + r * Math.sin(t - d))}L${f(x + r * Math.cos(t + d))} ${f(y + r * Math.sin(t + d))}Z`; } return this.add(`<path d="${s}" fill="${this.rad([[0, col, 1], [1, col, 0]])}" opacity="${a}" filter="${this.blur(5)}"/>`); }
  shade(y = .72, a = .55) { return this.add(`<rect y="${y * this.H}" width="${this.W}" height="${this.H * (1 - y) + 1}" fill="${this.lin([[0, '#02020a', 0], [1, '#02020a', a]])}"/>`); }
  svg() { // torn dark edge, as on the Black Cat's page
    const e = id('e'), m = id('m'), v = this.rad([[0, '#000', 0], [.7, '#000', 0], [1, '#000', .4]]);
    return `<svg xmlns="http://www.w3.org/2000/svg" width="${this.W}" height="${this.H}" viewBox="0 0 ${this.W} ${this.H}"><defs>${this.defs}<filter id="${e}" x="-5%" y="-5%" width="110%" height="110%"><feTurbulence type="fractalNoise" baseFrequency=".02 .03" numOctaves="4" seed="${this.seed}"/><feDisplacementMap in="SourceGraphic" scale="26" xChannelSelector="R" yChannelSelector="G"/><feGaussianBlur stdDeviation=".7"/></filter><mask id="${m}"><rect x="13" y="13" width="${this.W - 26}" height="${this.H - 26}" rx="16" fill="#fff" filter="url(#${e})"/></mask></defs><g mask="url(#${m})">${this.o}<rect width="${this.W}" height="${this.H}" fill="${v}"/></g></svg>`;
  }
}
const poly = (cx, cy, r, k, rot = -90, r2) => { let d = ''; const m = r2 ? k * 2 : k; for (let i = 0; i < m; i++) { const t = (rot + i * 360 / m) * Math.PI / 180, q = r2 && i % 2 ? r2 : r; d += (i ? 'L' : 'M') + f(cx + q * Math.cos(t)) + ' ' + f(cy + q * Math.sin(t)); } return d + 'Z'; };
const circ = (cx, cy, r) => `M${f(cx - r)} ${f(cy)}a${f(r)} ${f(r)} 0 1 0 ${f(2 * r)} 0a${f(r)} ${f(r)} 0 1 0 ${f(-2 * r)} 0Z`;
/** A path drawn in a unit box, moved and scaled to a place (sx: width, negative = mirrored). */
const put = (d, x, y, s, sx = s) => d.replace(/([A-Za-z])([^A-Za-z]*)/g, (_, c, a) => {
  const abs = c === c.toUpperCase(), X = v => f((abs ? x : 0) + v * sx), Y = v => f((abs ? y : 0) + v * s);
  return c + (a.match(/-?\d*\.?\d+/g) || []).map((v, i) => c === 'H' || c === 'h' ? X(v) : c === 'V' || c === 'v' ? Y(v) : i % 2 ? Y(v) : X(v)).join(' ');
});
module.exports = { Pic, poly, circ, put, rnd, f };
