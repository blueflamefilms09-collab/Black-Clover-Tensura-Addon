"""The sounds of the acted Djinn equips, computed from scratch (no samples, no service): python tools/audio/djinn_act_sounds.py <out dir>
One mono file per step, on the clock of the picture (20 ticks a second, DjinnActBaal / DjinnActVinea), so a whole summoning costs the game one playing sound."""
import os
import subprocess
import sys

import numpy as np
from scipy.signal import butter, fftconvolve, sosfilt

SR = 44100
R = np.random.default_rng(7)
T = 1 / 20


def n(sec): return int(sec * SR)
def t(sec): return np.arange(n(sec)) / SR
def noise(sec): return R.standard_normal(n(sec))
def band(x, lo, hi, o=2): return sosfilt(butter(o, [lo, hi], "band", fs=SR, output="sos"), x)
def low(x, f, o=2): return sosfilt(butter(o, f, "low", fs=SR, output="sos"), x)
def high(x, f, o=2): return sosfilt(butter(o, f, "high", fs=SR, output="sos"), x)
def unit(x): return x / (np.max(np.abs(x)) + 1e-9)


def env(sec, attack, decay):
    s = t(sec)
    return np.minimum(1, s / max(attack, 1e-4)) * np.exp(-np.maximum(0, s - attack) / decay)


def slow(sec, rate, lo=0.0):
    """A wandering level between lo and 1, about `rate` turns a second."""
    k = int(sec * rate) + 3
    return np.interp(t(sec) * rate, np.arange(k), lo + (1 - lo) * R.random(k))


def sweep(sec, points, width=0.6):
    """Noise through a band whose middle moves along `points` (second, Hz)."""
    x, out, size = noise(sec), np.zeros(n(sec)), 2048
    win = np.hanning(size)
    for i in range(0, len(x) - size, size // 4):
        f = np.interp((i + size / 2) / SR, *zip(*points))
        fr = np.fft.rfftfreq(size, 1 / SR)
        out[i:i + size] += np.fft.irfft(np.fft.rfft(x[i:i + size] * win) * np.exp(-(np.log((fr + 1) / f) / width) ** 2), size) * win
    return unit(out)


class Mix:
    def __init__(self, sec): self.x, self.sec = np.zeros(n(sec)), sec

    def add(self, at, sig, gain=1.0):
        i = n(max(0, at))
        k = min(len(sig), len(self.x) - i)
        if k > 0: self.x[i:i + k] += sig[:k] * gain

    def save(self, path, room, dark, wet, loud, top, drive=1.4):
        """loud: level of the loudest 0.4 s in dB (what an ear calls volume); top: nothing above this many Hz."""
        ir = low(noise(room) * np.exp(-t(room) / (room / 5)), dark)
        ir[: n(.012)] = 0
        y = self.x + wet * fftconvolve(self.x, ir / np.sqrt(np.sum(ir ** 2)))[:len(self.x)]
        y = low(np.tanh(unit(high(y, 28)) * drive), top)
        fade = n(.25)
        y[-fade:] *= np.linspace(1, 0, fade) ** 2
        y *= 10 ** (loud / 20) / np.sqrt(np.max(fftconvolve(y ** 2, np.ones(n(.4)) / n(.4))))
        y = .8 * np.tanh(y / .8)
        subprocess.run(["ffmpeg", "-y", "-v", "error", "-f", "f32le", "-ar", str(SR), "-ac", "1", "-i", "-", "-c:a", "libvorbis", "-q:a", "4", path], input=y.astype("<f4").tobytes(), check=True)
        return y


# ---------------------------------------------------------------- lightning
def crackle(sec, dens0, dens1, bright=2500):
    """Separate little discharges, dense to sparse: the tearing of a close strike and the spitting afterwards."""
    x, s = np.zeros(n(sec)), t(sec)
    hit = R.random(len(x)) < (dens0 * (dens1 / dens0) ** (s / sec)) / SR
    x[hit] = R.standard_normal(hit.sum()) * (0.3 + R.random(hit.sum()) ** 3 * 2)
    body = band(noise(.012), 900, 9000) * np.exp(-t(.012) / .0022)
    return unit(high(fftconvolve(x, body)[:len(x)], bright, 1))


def arc(sec, r0, r1, holes=.35):
    """An electric arc: sharp little sparks at the beat of the current (r0 to r1 a second), never quite even, some of them missing."""
    x, at = np.zeros(n(sec) + n(.02)), 0.0
    while at < sec:
        k = R.integers(n(.004), n(.009))
        w = R.standard_normal(k) * np.exp(-np.arange(k) / n(.0007 + .0008 * R.random()))
        w[0] += 2.5 * R.choice((-1, 1))
        if R.random() > holes: x[n(at):n(at) + k] += w * (.35 + R.random() ** 2)
        at += (1 + .35 * R.standard_normal() * .6) / (r0 + (r1 - r0) * at / sec)
    return unit(band(x[:n(sec)], 700, 7500, 1))


def zap(sec, r0, r1):
    """One bolt jumping over: bzzt."""
    s = t(sec)
    tone = np.sign(np.sin(2 * np.pi * np.cumsum(np.interp(s, (0, sec), (r0, r1)) * (1 + .25 * slow(sec, 90))) / SR))
    return (arc(sec, r0, r1, .1) + .35 * unit(band(tone * slow(sec, 70, .2), 500, 5000, 1))) * np.minimum(1, s / .002) * np.minimum(1, (sec - s) / (sec * .5))


def strike(size):
    """One close bolt: the sharp crack of every stroke, the air tearing after it, and only a short blow underneath."""
    m = Mix(3.2)
    for at, g in ((0, 1), (.045, .5), (.085, .75), (.15, .4), (.21, .55), (.3, .3)):
        m.add(at, high(noise(.2), 1100) * env(.2, .0003, .006), 2.6 * g)
        m.add(at, band(noise(.4), 500, 5000) * env(.4, .0008, .032), 2.1 * g)
        m.add(at + .004, zap(.05 + .06 * R.random(), 420, 150), .9 * g)
    m.add(0, crackle(.9, 4200, 120, 1400) * env(.9, .001, .26), 2.0)
    s = t(.8)
    m.add(.003, np.sin(2 * np.pi * (52 * s + 80 * .05 * (1 - np.exp(-s / .05)))) * np.exp(-s / .1), .8 * size)
    return m.x


def roll(sec):
    """The thunder walking away: lumps of low noise, darker and darker."""
    x = unit(low(noise(sec), 140)) * slow(sec, 7, .15) + .55 * unit(band(noise(sec), 130, 520)) * slow(sec, 10, 0) ** 2 * np.exp(-t(sec) / (sec * .3))
    return x * env(sec, .12, sec * .42)


def drum(f):
    s = t(.7)
    return np.sin(2 * np.pi * (f * s + f * .9 * .03 * (1 - np.exp(-s / .03)))) * np.exp(-s / .15) + .5 * band(noise(.7), 300, 2200) * np.exp(-s / .014)


def clank(f):
    s = t(.5)
    return unit(sum(np.sin(2 * np.pi * f * r * s + R.random() * 6) * np.exp(-s / (.16 / r ** .7)) / r ** .4 for r in (1, 1.51, 2.32, 2.77, 3.9, 5.1, 6.7)) + .6 * high(noise(.5), 3000) * np.exp(-s / .004))


def baal_full():
    m = Mix(4.2)
    at = 7 * T                                                              # the bolt meets the lifted lance
    m.add(0, arc(at, 40, 420) * (t(at) / at) ** 1.5, .8)
    m.add(at, strike(1.0), 1)
    m.add(at + .15, roll(2.2), .3)
    m.add(at + .25, arc(2.6, 130, 60) * slow(2.6, 9) ** 2 * env(2.6, .05, 1.0), 1.0)                            # it runs over the body
    for k in (.62, .8, 1.13, 1.3, 1.72, 2.05): m.add(at + k, zap(.05 + .1 * R.random(), 260 + 200 * R.random(), 90), .75 - .15 * k)
    for i, k in enumerate((9, 11, 12, 13, 15, 17, 18, 20, 22)): m.add(k * T, clank(620 + 90 * (i % 4)), .1)
    for i in range(8):                                                      # each drum is lit by its own spark
        m.add((23 + i * 1.6) * T, zap(.07, 380 + 25 * i, 120), .55 + .03 * i)
        m.add((23 + i * 1.6) * T, drum(80 + 6 * i), .2)
    return m, dict(room=1.0, dark=3500, wet=.16, drive=2.0, loud=-16, top=7500)


def baal_half():
    m = Mix(1.7)
    m.add(0, arc(.14, 60, 420), .7)
    m.add(.14, strike(.5)[:n(1.2)], .6)
    m.add(.14, clank(780), .2)
    m.add(.25, arc(1.3, 140, 50) * slow(1.3, 10) ** 2 * env(1.3, .02, .5), .9)
    for k in (.5, .72, .98): m.add(k, zap(.08, 340, 100), .5)
    return m, dict(room=.7, dark=3500, wet=.14, loud=-19, top=6500)


def baal_off():
    m = Mix(2.7)
    s = t(1.5)
    m.add(0, arc(1.5, 45, 330) * (.25 + .75 * (s / 1.5) ** 2), 1.0)         # everything is pulled into the fist
    m.add(0, crackle(1.5, 40, 1200, 1400) * (.2 + .8 * (s / 1.5) ** 2), .7)
    for k in (.3, .62, .85, 1.05, 1.2, 1.32): m.add(k, zap(.06, 150 + 200 * k, 200 + 250 * k), .5)
    for i, k in enumerate((7, 8, 10, 12, 14, 17)): m.add(k * T, clank(900 - 60 * i), .07)
    m.add(1.5, strike(.5)[:n(1.1)], .75)
    m.add(1.75, arc(.7, 90, 35) * env(.7, .01, .25), .4)
    return m, dict(room=.8, dark=3500, wet=.14, loud=-19, top=6500)


# ---------------------------------------------------------------- water
def bubbles(sec, rate, f0, f1, level=None):
    """Water sounds by its bubbles: each one rings at the note of its size, rises a little and is gone within milliseconds (a big one within thirty)."""
    x = np.zeros(n(sec + .3))
    for _ in range(int(sec * rate)):
        at, f = R.random() * sec, f0 * (f1 / f0) ** R.random()
        d = .13 * f / 3 + .0072 * (f / 3) ** 1.5                             # damping of an air bubble in water, radius 3 / f metres
        s = t(min(.25, 6 / d))
        g = R.random() ** 3 * (1 if level is None else np.interp(at, np.linspace(0, sec, len(level)), level)) * (f0 / f) ** .45
        w = g * np.sin(2 * np.pi * f * s * (1 + .5 * R.random() * .1 * d * s)) * np.exp(-d * s) * np.minimum(1, s / .001)
        x[n(at):n(at) + len(w)] += w
    return x[:n(sec)]


def wash(sec, points, grain=1.0):
    """A body of moving water. Bands of soft noise that swell and break each for itself (that is what tells water from hiss), under a brightness that moves along `points` (second, Hz)."""
    s, out = t(sec), np.zeros(n(sec))
    cut_at = np.interp(s, *zip(*points))
    for f in 140 * 2 ** np.arange(0, 6, .4):
        e = slow(sec, grain * (5 + f / 70), 0) ** 2.5
        out += unit(band(noise(sec), f * .84, f * 1.19)) * e * (min(f, 900) / 900) ** .5 / (1 + (f / cut_at) ** 2)
    return unit(out)


def splash(size):
    """Something falls into water: a soft slap, the hollow gulps of air pulled under, and drops falling back."""
    sec = .6 + .9 * size
    m = Mix(sec)
    m.add(0, wash(sec, ((0, 7000), (.1 + .1 * size, 3800), (sec, 1100)), 1.6) * env(sec, .008 + .03 * size, .09 + .2 * size), 1)
    for _ in range(int(3 + 6 * size)):
        s, f = t(.16), 170 + 330 * R.random()
        m.add(.03 + .22 * R.random() * (.6 + size), np.sin(2 * np.pi * f * s * (1 + 2.4 * s)) * np.exp(-s / .028) * np.minimum(1, s / .004), .17 * (.4 + .6 * R.random()))
    m.add(.03, unit(bubbles(sec - .05, 330, 480, 3200, np.linspace(1, .05, 20) ** 1.4)), .6)
    return m.x


def swirl(sec, turns):
    """Water going round the player: nearer and farther with every turn, bubbling."""
    s, k = t(sec), 40
    pts = [(i * sec / k, 1150 * 2 ** (.8 * np.sin(2 * np.pi * turns * i / k))) for i in range(k + 1)]
    x = wash(sec, pts) + .6 * unit(bubbles(sec, 230, 420, 2700))
    return x * (.62 + .38 * np.sin(2 * np.pi * turns * s / sec)) * np.sin(np.pi * s / sec) ** .5


def vinea_full():
    m = Mix(4.3)
    m.add(.05, splash(.35), .6)                                             # it leaves the ground
    m.add(.2, swirl(2.0, 4), .42)
    for i, k in enumerate((10, 16, 23, 27, 32)): m.add(k * T, splash(.12 + .1 * (i % 3)), .42)                  # the hoops close on the limbs
    m.add(1.35, wash(.75, ((0, 450), (.75, 1700))) * (t(.75) / .75) ** 2, .45)                                  # the tide draws breath
    m.add(40 * T, splash(1.0), 1.15)                                        # and falls outward
    m.add(40 * T + .1, wash(2.1, ((0, 2400), (.8, 1500), (2.1, 700)), 1.2) * env(2.1, .25, .6), .55)
    m.add(2.5, bubbles(1.6, 22, 500, 2000, np.linspace(1, .15, 10)), .5)
    return m, dict(room=.9, dark=1800, wet=.14, drive=1.1, loud=-22, top=8500)


def vinea_half():
    m = Mix(2.3)
    m.add(.05, splash(.4), .9)
    m.add(.2, swirl(1.6, 3), .4)
    for k in (13, 21): m.add(k * T, splash(.18), .45)
    m.add(1.3, bubbles(.9, 18, 500, 2000, np.linspace(1, .15, 10)), .45)
    return m, dict(room=.8, dark=1800, wet=.12, drive=1.1, loud=-24, top=8500)


def vinea_off():
    m = Mix(3.0)
    m.add(0, swirl(1.9, 4), .7)
    for k in (5, 9, 14): m.add(k * T, splash(.25), .5)
    for i in range(7):                                                      # the last of it is drunk by the trident: glug, glug
        s, f = t(.13), 230 + 28 * i
        m.add(1.45 + .085 * i, np.sin(2 * np.pi * f * s * (1 + 3 * s)) * np.sin(np.pi * s / .13) ** 2, .3)
    m.add(2.05, splash(.3), .7)
    m.add(2.2, bubbles(.7, 14, 500, 1800, np.linspace(1, .15, 10)), .5)
    return m, dict(room=.8, dark=1800, wet=.12, drive=1.1, loud=-24, top=8500)


if __name__ == "__main__":
    os.makedirs(sys.argv[1], exist_ok=True)
    for f in (baal_half, baal_full, baal_off, vinea_half, vinea_full, vinea_off):
        mix, how = f()
        y = mix.save(os.path.join(sys.argv[1], f.__name__ + ".ogg"), **how)
        assert np.isfinite(y).all()
        print(f.__name__, f"{len(y) / SR:.1f} s, rms {20 * np.log10(np.sqrt(np.mean(y ** 2))):.1f} dB, {os.path.getsize(os.path.join(sys.argv[1], f.__name__ + '.ogg')) // 1024} KB")
