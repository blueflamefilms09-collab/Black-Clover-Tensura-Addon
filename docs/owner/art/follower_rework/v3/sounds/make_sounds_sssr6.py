"""Builds the sounds of the followers' moves:  python3 -B make_sounds.py [move ...]   (numpy, pillow and ffmpeg with libvorbis; nothing else, no network)
src/*.ogg = short CC0 recordings (LICENCES.md) -> ogg/<move>.ogg (mono, 44.1 kHz), report.txt, sheets/*.png, sounds_fragment.json, lang_fragment.json.   python3 -B make_sounds.py demo -> demo.mp4
Every move is a recipe below. All times are TICKS of the move (20 = 1 s), so a recipe reads like the move's own table: charge up to the release, boom on the hit. The recordings are the body; made here by calculation are only
the low push, the long pads (a recording stretched until only its colour is left), the moving filters and the rooms (own impulse answers)."""
import json, os, re, subprocess, sys, zlib
import numpy as np
SR, HERE = 44100, os.path.dirname(os.path.abspath(__file__))
SET = "_sssr6"                                # python3 -B make_sounds_sssr6.py [move ...]: the 60 attacks of the six SSSR kits of kits_sssr6.md and the harpoon throw (recipes_sssr6.py -> ogg_sssr6/, sheets_sssr6/, *_sssr6 files; "demo out.mp3" -> the six big moves); Vorbis at 32 kHz and 40 kbit/s, to stay under 24 KB on average
TARGET, CEIL = -16.0, 10 ** (-2.3 / 20)                       # loudness; the limiter stays a little under -1.5 dB because Vorbis adds a little
ROOT = os.path.abspath(os.path.join(HERE, "../../../../../.."))
S = lambda ticks: int(round(ticks * SR / 20))
rng = np.random.default_rng(0)

# ---------------------------------------------------------------- tools
def decode(p): return np.frombuffer(subprocess.run(["ffmpeg", "-v", "error", "-i", p, "-ac", "1", "-ar", str(SR), "-f", "f32le", "-"], capture_output=True, check=True).stdout, np.float32).astype(float)
CACHE = {}
def src(n):
    if n not in CACHE: CACHE[n] = decode(f"{HERE}/src/{n}.ogg")
    return CACHE[n]
def gainfft(x, g):
    """filters x with the gain curve g(hz)"""
    n = 1 << int(np.ceil(np.log2(len(x) + 2048))); return np.fft.irfft(np.fft.rfft(x, n) * g(np.fft.rfftfreq(n, 1 / SR)), n)[:len(x)]
lp = lambda x, f, k=2: gainfft(x, lambda h: 1 / np.sqrt(1 + (h / f) ** (2 * k)))
hp = lambda x, f, k=2: gainfft(x, lambda h: 1 / np.sqrt(1 + (f / np.maximum(h, 1)) ** (2 * k)))
def ends(x, a=.004, b=.03):
    x = x.copy(); a, b = min(int(a * SR), len(x) // 2), min(int(b * SR), len(x) // 2); x[:a] *= np.sin(np.linspace(0, np.pi / 2, a)) ** 2; x[len(x) - b:] *= np.cos(np.linspace(0, np.pi / 2, b)) ** 2; return x
def rate(x, r): n = max(8, int(len(x) / r)); return np.interp(np.arange(n) * r, np.arange(len(x)), lp(x, 20000 / r, 6) if r > 1.05 else x)
def curve(n, *pts): return np.interp(np.linspace(0, 1, n), [p[0] for p in pts], [p[1] for p in pts])
def c(n, s=0, d=None, r=1., rev=False, low=None, high=None, a=.003, b=None):
    """a piece of a recording: start and length in seconds, rate (< 1 = deeper and longer), backwards, low-pass, high-pass"""
    x = src(n); x = x[int(s * SR):int((s + d) * SR) if d else None]; x = ends(x, a, b or min(.25, len(x) / SR * .3)); x = rate(x, r) if r != 1 else x
    if low: x = lp(x, low)
    if high: x = hp(x, high)
    return x[::-1] if rev else x
def loop(n, d, r=1., s=0):
    """a steady recording made as long as wanted, joined with soft overlaps"""
    x = rate(src(n)[int(s * SR):], r); x = x[int(.05 * SR):-int(.08 * SR)]; f = min(int(.35 * SR), len(x) // 4); N = int(d * SR); out = np.zeros(N + len(x)); w = np.ones(len(x)); w[:f] = np.sin(np.linspace(0, np.pi / 2, f)); w[-f:] = np.cos(np.linspace(0, np.pi / 2, f)); i = 0
    while i < N: out[i:i + len(x)] += x * w; i += len(x) - f
    return out[:N]
def sweep(x, pts, width=1.2, floor=.02):
    """a moving band: pts = (share of the length, hz)"""
    n, h = 2048, 512; w = np.hanning(n + 1)[:n]; f = np.maximum(np.fft.rfftfreq(n, 1 / SR), 20); y = np.pad(x, (n, n)); out = np.zeros(len(y)); t = np.arange(0, len(y) - n, h)
    ctr = np.exp(np.interp(t / max(1, len(x)), [p[0] for p in pts], np.log([p[1] for p in pts])))
    for i, k in zip(t, ctr): g = np.exp(-.5 * (np.log2(f / k) / (width / 2)) ** 2) + floor * (f < k * 6); out[i:i + n] += np.fft.irfft(np.fft.rfft(y[i:i + n] * w) * g) * w
    return out[n:n + len(x)] / 1.5
def pad(n, d, r=1., win=.28, s=0):
    """a recording stretched so far that only its colour stays (random phases): choirs, singing metal, breathing wind"""
    x = src(n)[int(s * SR):]; x = rate(x, r) if r != 1 else x; W = int(win * SR) // 2 * 2; h = W // 4; N = int(d * SR); out = np.zeros(N + 2 * W); w = np.hanning(W + 1)[:W]; k = max(1, N // h + 2); top = max(1, len(x) - W); x = np.pad(x, (0, W))
    for i in range(k):
        a = int(top * (.08 + .84 * i / k)); F = np.abs(np.fft.rfft(x[a:a + W] * w)); y = np.fft.irfft(F * np.exp(2j * np.pi * rng.random(len(F)))) * w
        if i * h + W <= len(out): out[i * h:i * h + W] += y
    return ends(out[W // 2:W // 2 + N], .02, .05)
PEAK = {}
def pitch(n):
    if n not in PEAK: x = src(n)[int(.05 * SR):int(1.5 * SR)]; F = np.abs(np.fft.rfft(x * np.hanning(len(x)))); f = np.fft.rfftfreq(len(x), 1 / SR); F[f < 90] = 0; PEAK[n] = f[F.argmax()]
    return PEAK[n]
def tone(n, hz, **k): return c(n, r=hz / pitch(n), **k)
def sub(d, f0, f1, bend=3.):
    """the low push of a blow: a falling, slightly rough low tone"""
    t = np.arange(int(d * SR)) / SR; f = f1 + (f0 - f1) * np.exp(-t * bend / d * 2); y = np.sin(2 * np.pi * np.cumsum(f) / SR); y = np.tanh(1.8 * y) * np.exp(-t * 3.6 / d); return ends(y, .002, .08)
def kweight(x):
    """BS.1770 K-weighting as a gain curve"""
    def g(h):
        z = np.exp(-2j * np.pi * h / SR)
        def bq(b, a): return (b[0] + b[1] * z + b[2] * z * z) / (1 + a[0] * z + a[1] * z * z)
        K = np.tan(np.pi * 1681.974450955533 / SR); V = 10 ** (3.999843853973347 / 20); Vb = V ** .4996667741545416; Q = .7071752369554196; a0 = 1 + K / Q + K * K
        s = bq([(V + Vb * K / Q + K * K) / a0, 2 * (K * K - V) / a0, (V - Vb * K / Q + K * K) / a0], [2 * (K * K - 1) / a0, (1 - K / Q + K * K) / a0])
        K = np.tan(np.pi * 38.13547087602444 / SR); Q = .5003270373238773; a0 = 1 + K / Q + K * K
        return np.abs(s * bq([1, -2, 1], [2 * (K * K - 1) / a0, (1 - K / Q + K * K) / a0]))
    return gainfft(x, g)
def blocks(p, n, h): q = np.concatenate([[0], np.cumsum(p)]); i = np.arange(0, max(1, len(p) - n + 1), h); return (q[np.minimum(i + n, len(p))] - q[i]) / n
def lufs(x):
    p = blocks(kweight(x) ** 2, min(len(x), int(.4 * SR)), int(.1 * SR)) + 1e-12; L = lambda q: -.691 + 10 * np.log10(q); g = p[L(p) > -70]
    if not len(g): return -99.
    g = g[L(g) > L(g.mean()) - 10]; return float(L(g.mean()))
def level(x): return max(np.sqrt(blocks(kweight(x) ** 2, min(len(x), int(.06 * SR)), 200).max()), .7 * np.sqrt(blocks(x ** 2, min(len(x), int(.06 * SR)), 200).max())) + 1e-9
def onset(x):
    """where a recording strikes: the steepest rise of its power"""
    h = 110; e = np.sqrt(blocks(x ** 2, 330, h)); e = np.pad(e, (4, 0)); d = e[4:] - e[:-4]; return int(d.argmax()) * h
ROOMS = {}
def room(kind):
    """own impulse answers: early knocks off the walls, then a tail that loses its highs first"""
    if kind not in ROOMS:
        d, early, dark, pre = dict(hall=(2.2, 9, 3200, .022), cave=(2.6, 14, 1900, .012), open=(1.3, 4, 4200, .035), vault=(3.2, 11, 2600, .028), small=(.9, 10, 3800, .006))[kind]
        g = np.random.default_rng(zlib.crc32(kind.encode())); n = int(d * SR); t = np.arange(n) / SR; y = np.zeros(n)
        for lo, hi, k in ((60, 400, 1.), (400, 1600, 1.15), (1600, dark * 1.6, 1.7), (dark * 1.6, 11000, 3.)): y += hp(lp(g.standard_normal(n), hi), lo) * np.exp(-6.9 * t * k / d) * (1 if hi < 9000 else .5)
        y *= 1 - np.exp(-t / .03); y = np.concatenate([np.zeros(int(pre * SR)), y]); y /= np.sqrt((y ** 2).sum())
        for i in range(early): y[int((pre * .5 + .07 * g.random() ** 1.3) * SR)] += .16 * g.choice((-1, 1)) * (1 - i / early * .5)
        ROOMS[kind] = y
    return ROOMS[kind]
def conv(x, h): n = 1 << int(np.ceil(np.log2(len(x) + len(h)))); return np.fft.irfft(np.fft.rfft(x, n) * np.fft.rfft(h, n), n)[:len(x)]

class Mix:
    def __init__(m, ticks, where, tail):
        m.ticks, m.where, m.n = ticks, where, S(ticks) + int(tail * SR); m.tail = tail; k = m.n + SR; m.bed, m.hit, m.wb, m.wh = (np.zeros(k) for _ in range(4)); m.gain = np.ones(k); m.gap = np.ones(k)
    def put(m, x, t, db=0., wet=.25, at="start", hit=False):
        """lays x at tick t: its start, its end or its strike there"""
        i = S(t) - (len(x) if at == "end" else onset(x) if at == "hit" else 0); x = x / level(x) * .22 * 10 ** (db / 20)
        if i < 0: x = ends(x[-i:], .004, .01); i = 0
        x = x[:max(0, len(m.bed) - i)]; (m.hit if hit else m.bed)[i:i + len(x)] += x; (m.wh if hit else m.wb)[i:i + len(x)] += x * wet
    def strike(m, x, t, db=0., wet=.3):
        """a struck thing: it rings out, the longer the recording the slower, and never drones"""
        o = onset(x); k = o - int(.03 * SR)
        if k > 0 and (x[:k] ** 2).mean() > .06 * (x[o:o + 4000] ** 2).mean(): x = ends(x[k:], .025); o -= k          # a recording that is loud before its strike (thunder) would be heard early
        i = np.arange(len(x)) - o; m.put(x * np.exp(-np.maximum(i, 0) / SR / max(.16, .24 * len(x) / SR)), t, db, wet, "hit", True)
    def duck(m, t, depth=.25, back=5):
        """the short held breath before a blow, then the rest comes back under it"""
        i = np.arange(len(m.gain)) * 20 / SR; m.gain *= np.interp(i, [t - 2.2, t - .7, t + .4, t + back], [1, depth, depth, 1]); m.gap *= np.interp(i, [t - 1.6, t - .5, t - .1, t], [1, max(depth, .3), max(depth, .3), 1])      # what still rings of the blow before makes room too
    def out(m):
        x = .5 * m.bed * m.gain + (m.hit + .5 * conv(m.wh, room(m.where))) * m.gap + .3 * conv(m.wb, room(m.where)) * m.gain ** .7; x = x[:m.n]      # the blows stand well above the rest
        x = gainfft(x, lambda h: 1 / np.sqrt(1 + (32 / np.maximum(h, 1)) ** 6) / np.sqrt(1 + (h / 14500) ** 8) * (1 - .22 * np.clip((h - 4500) / 6000, 0, 1)))      # no rumble below hearing, no sharp hiss
        P = np.abs(np.fft.rfft(x)) ** 2; q = P[np.fft.rfftfreq(len(x), 1 / SR) < 130].sum() / P.sum(); k = np.sqrt(max(.08, min(1, .5 * (1 - q) / (q * .5)))); x = gainfft(x, lambda h: k + (1 - k) / (1 + (130 / np.maximum(h, 1)) ** 4))      # at most half of the power below 130 Hz: small speakers do not play the rest, and the move would seem mute
        P = np.abs(np.fft.rfft(x)) ** 2; f = np.fft.rfftfreq(len(x), 1 / SR); k = np.clip(np.sqrt(.07 * P.sum() / P[(f > 1500) & (f < 6000)].sum()), 1, 2.2) - 1; x = gainfft(x, lambda h: 1 + k / (1 + (1300 / np.maximum(h, 1)) ** 4))      # a dull move gets a little more air above 1.3 kHz, at most 7 dB
        f = min(int((m.tail + .25) * SR), m.n // 2); x[-f:] *= np.cos(np.linspace(0, np.pi / 2, f)) ** 1.5; return x
def master(x, ceil, want=TARGET):
    """a slow, soft levelling, then a limiter with look-ahead, turned until the loudness is right"""
    h = 64; n = len(x) // h + 1; e = np.sqrt(np.array([(x[i * h:(i + 1) * h + 512] ** 2).mean() if i * h < len(x) else 0 for i in range(n)])); s = np.zeros(n); v = 0.
    for i in range(n): v = max(e[i], v + (e[i] - v) * (.10 if e[i] > v else .012)); s[i] = v
    ref = np.sqrt((x ** 2).mean()); g = np.maximum(s / ref, .3) ** -.15; x = x * np.interp(np.arange(len(x)), np.arange(n) * h, g)
    gain = 10 ** ((want - lufs(x)) / 20)
    for _ in range(7):
        y = limit(x * gain, ceil); L = lufs(y); gain *= 10 ** (np.clip(want - L, -4, 4) / 20)
        if abs(L - want) < .05: break
    return ends(y, .006, .02)
def limit(x, CEIL):
    x = CEIL * 1.25 * np.tanh(x / (CEIL * 1.25)) if abs(x).max() > CEIL else x; h = 32; n = len(x) // h + 1; p = np.abs(np.pad(x, (0, h * n - len(x)))).reshape(n, h).max(1); need = np.minimum(1, CEIL / np.maximum(p, 1e-9)); L = 5; q = np.pad(need, L, constant_values=1); need = np.min([q[i:i + n] for i in range(2 * L + 1)], 0); g = np.ones(n); v = 1.
    for i in range(n): v = need[i] if need[i] < v else v + (need[i] - v) * .02; g[i] = v
    k = np.hanning(9)[1:-1]; g = np.minimum(np.convolve(np.pad(g, 3, mode="edge"), k / k.sum(), "valid"), need); return x * np.interp(np.arange(len(x)), np.arange(n) * h + h / 2, g)

# ---------------------------------------------------------------- building blocks, all in ticks
m = None
def grains(names, t0, t1, n, db, r=(.8, 1.25), dense=1., wet=.4, low=None, d=.35, swell=0., hit=False):
    """many small pieces of recordings strewn between two ticks; dense > 1: they crowd towards the end, < 1 towards the start; swell = db louder at the end"""
    names = names.split()
    for u in np.sort(rng.random(n)) ** (1 / dense):
        k = names[rng.integers(len(names))]; L = len(src(k)) / SR; s = rng.random() * max(0, L - d); x = c(k, s, min(d, L), rng.uniform(*r), low=low, b=min(d, L) * .5); m.put(x, t0 + (t1 - t0) * u, db + swell * (u - 1) - 5 * rng.random(), wet, hit=hit)
SCALE = dict(minor=(1, 1.2, 1.5, 1.8, 2, 2.4, 3), light=(1, 1.125, 1.25, 1.5, 1.875, 2, 2.5, 3), dark=(1, 1.0667, 1.5, 1.6, 2, 2.1333, 3), open=(1, 1.5, 2, 2.25, 3))
def shimmer(hz, t0, t1, n, db, mood="light", dense=1.6, swell=6., what="glass_b glass_a", back=.4, wet=.75):
    """the sparkle: struck glass on the notes of the move's own chord, some of it backwards, soft and far away"""
    what = what.split()
    for u in np.sort(rng.random(n)) ** (1 / dense):
        x = tone(what[rng.integers(len(what))], hz * rng.choice(SCALE[mood]) * rng.choice((1, 1, 2)), a=.012, d=.9, low=7500); x = x[::-1] if rng.random() < back else x; m.put(x, t0 + (t1 - t0) * u, db + swell * (u - 1) - 4 * rng.random(), wet)
def breath(t0, t1, db, lo=140, hi=1500, what="wind", power=1.8, width=1.5, fall=0., wet=.3, r=1.):
    """the deep drawn breath: moving air whose colour climbs, louder and louder until t1; fall = ticks it needs to go out again"""
    d = (t1 - t0 + fall) / 20; p = (t1 - t0) / (t1 - t0 + fall); x = sweep(loop(what, d, r, rng.random() * .5), ((0, lo), (p, hi), (1, lo * 1.6)), width); u = np.linspace(0, 1, len(x)); e = np.where(u < p, (np.minimum(u / p, 1)) ** power * .96 + .04, np.maximum(0, (1 - u) / max(1e-6, 1 - p)) ** 1.6); m.put(ends(x * e, .02, .02 if not fall else .1), t0, db, wet)
def choir(t0, t1, db, r=1., peak=.8, what="hum", low=None, wet=.5, fade=.0, notes=(1,)):
    """a held chord that swells up to `peak` and goes"""
    for k, q in enumerate(notes):
        x = pad(what, (t1 - t0) / 20, r * q); x = lp(x, low) if low else x; m.put(x * curve(len(x), (0, fade), (peak, 1), (1, 0)) ** 1.4, t0, db - 2 * k, wet)
def hum(hz, t0, t1, db, what="bowl_sing", peak=.8, notes=(1,), wet=.5, low=None): choir(t0, t1, db, hz / pitch(what), peak, what, low, wet, 0, notes)
def back(n, t, db, wet=.3, **k): m.put(c(n, rev=n != "cymbal_rev", b=.012, **k), t, db, wet, "end")      # a recording backwards (the cymbal is one already) that runs into tick t
def air(t, db, lo, hi, d=9, pk=.45, what="wind", wet=.3, width=1.3, r=1., f3=None):
    """one whoosh whose loudest moment is at tick t; d = its length in ticks"""
    x = sweep(loop(what, d / 20, r, rng.random()), ((0, lo), (pk, hi), (1, f3 or lo)), width); u = np.linspace(0, 1, len(x)); e = np.where(u < pk, (u / pk) ** 2.2, np.maximum(0, (1 - u) / (1 - pk)) ** 1.7); m.put(x * e, t - d * pk, db, wet)
def boom(t, db=0., f=(95, 38), d=.8, body=(), duck=.25, wet=.35, thud=-2, low=170):
    """a blow at tick t: the low push, a real knock, and the recordings that say what was struck: (name, db, options)"""
    if duck < 1: m.duck(t, duck)
    m.put(sub(d, *f), t, db - 1, .12, hit=True)
    if thud is not None: m.strike(lp(c(rng.choice(["thump_a", "thump_b"]), r=.62), low * 6), t, db + thud, wet)
    for b in body: n, g, *k = b; k = dict(k[0]) if k else {}; w = k.pop("wet", wet); m.strike(c(n, **k), t, db + g, w)
def rumble(t0, t1, db, peak=.5, r=.8, what="rumble", low=260, wet=.15): x = lp(loop(what, (t1 - t0) / 20, r), low); m.put(x * curve(len(x), (0, 0), (peak, 1), (1, 0)), t0, db, wet)
def bed(what, t0, t1, db, peak=.4, r=1., low=None, high=None, wet=.25, power=1., s=0):
    x = loop(what, (t1 - t0) / 20, r, s); x = lp(x, low) if low else x; x = hp(x, high) if high else x; m.put(x * curve(len(x), (0, 0), (peak, 1), (1, 0)) ** power, t0, db, wet)

MOVES = {}                                                     # id: (recipe, room, tail in s, the moments that must be on the tick, subtitle)
def move(where, tail, marks, text):
    def f(fn): MOVES[fn.__name__] = (fn, where, tail, marks, text); return fn
    return f
exec(open(f"{HERE}/recipes{SET}.py").read())

# ---------------------------------------------------------------- build, check, deliver
def table():
    t = open(ROOT + "/src/main/java/com/newuniverse/nusmp/skill/kit/FollowerFx.java").read(); t = t[t.index("TABLE ="):t.index("MARKS =")]; return {a: int(b) for a, b in re.findall(r"(\w+):(\d+)", t)}
EXTRA = dict(bow_feather_draw=16, bow_feather_loose=12, bow_void_draw=16, bow_void_loose=12, bow_veil_draw=16, bow_veil_loose=12, tree_grow=36, tree_vanish=28, page_flutter=24)
def build(name, ticks):
    global m, rng
    fn, where, tail, marks, _ = MOVES[name]; rng = np.random.default_rng(zlib.crc32(name.encode())); m = Mix(ticks, where, tail); fn(); mix = m.out(); ceil = CEIL; os.makedirs(f"{HERE}/ogg{SET}", exist_ok=True)
    for _ in range(10):                                        # Vorbis moves the peaks a little: measured on the finished file, and pressed again when one is over
        x = master(mix, ceil); raw = (x * 32767 + np.random.default_rng(1).uniform(-.5, .5, len(x))).round().astype("<i2").tobytes()
        subprocess.run(["ffmpeg", "-y", "-v", "error", "-f", "s16le", "-ar", str(SR), "-ac", "1", "-i", "-", "-map_metadata", "-1", "-fflags", "+bitexact", "-flags:a", "+bitexact", "-c:a", "libvorbis", "-ar", "32000", "-b:a", "40k", f"{HERE}/ogg{SET}/{name}.ogg"], input=raw, check=True); top = abs(decode(f"{HERE}/ogg{SET}/{name}.ogg")).max()
        if top <= 10 ** (-1.5 / 20): break
        ceil *= 10 ** (-1.6 / 20) / top
def rise(x, t, near):
    """where the blow of tick t is heard: (ms off, how steep it is beside the steepest rise within 150 ms or half way to the next moment, 1 = nothing steeper). A move may answer a blow with rubble right after it, so an attack within 40 ms that is at least .7 as steep counts as the blow"""
    h = 220; y = hp(x, 45); e = np.sqrt(blocks(y ** 2, 441, h) + 1e-9); d = np.log(e[3:] / e[:-3]) * np.sqrt(e[3:]); at = ((np.arange(len(d)) + 3) * h - S(t)) / SR * 1000; far = min(150, near * 25); w, c = np.abs(at) < far, np.abs(at) <= 40
    top = d[w].max(); own = d[c].max() / top; k = c if own >= .7 else w; return float(at[k][d[k].argmax()]), float(own)
def loudest(x): return float(np.argmax(blocks(kweight(x) ** 2, int(.15 * SR), 441)) * .01 * 20 + 1.5)      # the tick in the middle of the loudest 150 ms
def check(name, ticks):
    x = decode(f"{HERE}/ogg{SET}/{name}.ogg"); marks = MOVES[name][3]; e = np.sqrt(blocks(x ** 2, 882, 441)); quiet = e < 10 ** (-48 / 20); inner = quiet[:int((ticks / 20) * 100)]; run = best = 0
    for q in inner: run = run + 1 if q else 0; best = max(best, run)
    return dict(name=name, loud=loudest(x), marks=marks, lead=int((~quiet).argmax()) * 10, sec=len(x) / SR, move=ticks / 20, lufs=lufs(x), peak=20 * np.log10(abs(x).max()), clip=int((abs(x) >= .999).sum()), dead=best * 10, a=20 * np.log10(abs(x[:44]).max() + 1e-6), b=20 * np.log10(abs(x[-44:]).max() + 1e-6), hits=[(t, rise(x, t, min([abs(t - o) for o in marks if o != t] + [9]))) for t in marks], kb=os.path.getsize(f"{HERE}/ogg{SET}/{name}.ogg") / 1024)
def problems(r): return [w for w, bad in (("loudness", abs(r["lufs"] - TARGET) > .7), ("peak", r["peak"] > -1.45), ("clipping", r["clip"]), ("dead air", r["dead"] > 120), ("click", max(r["a"], r["b"]) > -36), ("hit", any(abs(e[0]) > 40 for _, e in r["hits"])), ("late start", SET and r["lead"] > 60), ("loudest elsewhere", SET and r["marks"] and min(abs(r["loud"] - 1.5 - t) for t in r["marks"]) > 2.5)) if bad]
def picture(names, out, big=False):
    from PIL import Image, ImageDraw
    w, h, cols = (620, 250, 2) if big else (400, 150, 4); H = h + 52; im = Image.new("RGB", (cols * (w + 10), -(-len(names) // cols) * H), (18, 18, 22)); D = ImageDraw.Draw(im); n = 2048; win = np.hanning(n)
    for k, name in enumerate(names):
        x = decode(f"{HERE}/ogg{SET}/{name}.ogg"); T = len(x) / SR; X, Y = k % cols * (w + 10), k // cols * H; p = np.pad(x, (n // 2, n)); hop = len(x) / w; A = np.array([np.abs(np.fft.rfft(p[int(i * hop):int(i * hop) + n] * win)) / n * 4 for i in range(w)]); f = np.geomspace(35, 17000, h + 1) * n / SR
        O = np.array([A[:, int(a):max(int(a) + 1, int(np.ceil(b)))].max(1) for a, b in zip(f, f[1:])])[::-1]; d = np.clip((20 * np.log10(O + 1e-7) + 95) / 80, 0, 1); im.paste(Image.fromarray((np.stack([np.clip(d * 2.4 - .5, 0, 1), np.clip(d * 2.6 - 1.3, 0, 1), np.clip(np.where(d < .45, d * 1.7, 1.53 - d * 1.7) + np.clip(d * 5 - 4, 0, 1), 0, 1)], -1) * 255).astype(np.uint8)), (X, Y + 14))
        D.text((X + 2, Y + 1), f"{name}  {T:.2f} s", fill=(255, 255, 255))
        for i in range(w): a = min(1, abs(x[int(i * hop):int((i + 1) * hop) + 1]).max()) * 17; D.line((X + i, Y + h + 32 - a, X + i, Y + h + 32 + a), fill=(120, 220, 160))
        for t in MOVES[name][3]: D.line((X + t / 20 / T * w, Y + 14, X + t / 20 / T * w, Y + H - 2), fill=(0, 255, 255))
    im.save(out)
def deliver(names, T):
    R = [check(n, T[n]) for n in names]; L = [f"{'sound':36}{'move s':>7}{'file s':>7}{'LUFS':>7}{'peak dB':>8}{'quiet ms':>9}{'KB':>6}  hits: tick (ms off)"]
    for r in R: bad = problems(r); L.append(f"{r['name']:36}{r['move']:7.2f}{r['sec']:7.2f}{r['lufs']:7.1f}{r['peak']:8.2f}{r['dead']:9d}{r['kb']:6.0f}  " + " ".join(f"{t:g}({e[0]:+.0f}" + (f" {e[1]:.1f}" if e[1] < .99 else "") + ")" for t, e in r["hits"]) + (f"   loudest at {r['loud']:.1f}, starts {r['lead']} ms" if SET else "") + ("   PROBLEM: " + ", ".join(bad) if bad else ""))
    L.append(f"{len(R)} files, {sum(r['kb'] for r in R):.0f} KB, problems: {sum(bool(problems(r)) for r in R)}"); print("\n".join(L)); return "\n".join(L) + "\n"
CLIPS = (("v3/magic/path_of_totality_v2", 1.4, "totality_path_of_totality", 90), ("magic/first_fire", 1.4, "primordial_first_fire_breath", 84), ("v3/magic/breach_of_heaven", 1, "heavenpiercer_breach_of_heaven", 46), ("magic/tree_still_stands", 1.4, "wtree_the_tree_still_stands", 80), ("magic/lotus_of_first_light", 1.4, "firstdawn_lotus_of_first_light", 70))
def demo_mp3(out, gap=.7): x = np.concatenate([y for n in BIG for y in (decode(f"{HERE}/ogg{SET}/{n}.ogg"), np.zeros(int(gap * SR)))]); subprocess.run(["ffmpeg", "-y", "-v", "error", "-f", "f32le", "-ar", str(SR), "-ac", "1", "-i", "-", "-map_metadata", "-1", "-b:a", "160k", out], input=x.astype("<f4").tobytes(), check=True)
def demo():
    """the five clips at the game's speed (2 pictures a tick at 40 a second; those filmed with slow=1.4 are played 1.4 times faster), the first view of each, and the sounds under them untouched"""
    a, f = [], []; gap = 1.0
    for i, (clip, slow, snd, ticks) in enumerate(CLIPS):
        d = ticks / 20 + gap; a += ["-i", f"{ROOT}/docs/owner/art/follower_rework/{clip}.mp4", "-i", f"{HERE}/ogg{SET}/{snd}.ogg"]
        f.append(f"[{2 * i}:v]scale=1280:720,setsar=1,setpts=(PTS-STARTPTS)/{slow},fps=60,trim=duration={ticks / 20},setpts=PTS-STARTPTS,tpad=stop_mode=clone:stop_duration={gap}[v{i}];[{2 * i + 1}:a]aresample=48000,apad,atrim=duration={d},asetpts=PTS-STARTPTS[a{i}]")
    f.append("".join(f"[v{i}][a{i}]" for i in range(len(CLIPS))) + f"concat=n={len(CLIPS)}:v=1:a=1[v][a]"); subprocess.run(["ffmpeg", "-y", "-v", "error", *a, "-filter_complex", ";".join(f), "-map", "[v]", "-map", "[a]", "-c:v", "libx264", "-pix_fmt", "yuv420p", "-crf", "20", "-c:a", "aac", "-b:a", "192k", "-movflags", "+faststart", HERE + "/demo.mp4"], check=True)
if __name__ == "__main__":
    if SET: CLIPS = [(0, 0, n, 0) for n in BIG]
    if SET and sys.argv[1:2] == ["demo"]: demo_mp3(sys.argv[2]); sys.exit()
    T = TICKS if SET else {**table(), **EXTRA}; assert set(T) == set(MOVES), set(T) ^ set(MOVES)
    names = [a for a in sys.argv[1:] if a != "report"] or list(T)
    if "report" not in sys.argv: [build(n, T[n]) for n in names]
    text = deliver(names, T)
    if len(names) == len(T):
        open(f"{HERE}/report{SET}.txt", "w").write(text); os.makedirs(f"{HERE}/sheets{SET}", exist_ok=True); big = [s for *_, s, _ in CLIPS]; rest = [n for n in names if n not in big]; picture(big, f"{HERE}/sheets{SET}/big_{len(big)}.png" if SET else HERE + "/sheets/big_five.png", True); [picture(rest[i:i + 16], f"{HERE}/sheets{SET}/sheet_{i // 16 + 1}.png") for i in range(0, len(rest), 16)]
        json.dump({f"follower.{n}": {"subtitle": f"subtitles.anime_multiverse.follower.{n}", "sounds": [{"name": f"anime_multiverse:follower/{n}"}]} for n in names} | {f"follower.bow_{k}": {"subtitle": f"subtitles.anime_multiverse.follower.bow_{k}", "sounds": [{"name": f"anime_multiverse:follower/bow_{b}_{k}"} for b in ("feather", "void", "veil")]} for k in ("draw", "loose") if not SET}, open(f"{HERE}/sounds_fragment{SET}.json", "w"), indent=2); json.dump({f"subtitles.anime_multiverse.follower.{n}": MOVES[n][4] for n in names} | ({} if SET else {"subtitles.anime_multiverse.follower.bow_draw": "Bow draws", "subtitles.anime_multiverse.follower.bow_loose": "Arrow flies"}), open(f"{HERE}/lang_fragment{SET}.json", "w"), indent=2)
