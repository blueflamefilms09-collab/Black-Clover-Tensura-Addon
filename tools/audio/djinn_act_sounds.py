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


def baal_charge():
    m = Mix(3.3)
    s = t(3.0)
    m.add(0, unit(low(noise(3.0), 160)) * slow(3.0, 6, .2) * (.25 + .75 * (s / 3) ** 1.5), .6)      # the storm gathers
    m.add(0, arc(3.0, 35, 380) * (.1 + .9 * (s / 3) ** 2), .8)
    for k in (.7, 1.2, 1.6, 1.95, 2.2, 2.42, 2.6, 2.74, 2.86): m.add(k, zap(.05 + .05 * R.random(), 180 + 90 * k, 120 + 60 * k), .2 + .16 * k)
    return m, dict(room=1.2, dark=2600, wet=.2, loud=-19, top=6500)


def baal_strike():
    m = Mix(4.4)
    for i in range(9): m.add(i * 4 * T, strike(.7 + .3 * (i % 3 == 0))[:n(1.2)], (1, .62, .72, .9, .6, .72, .85, .66, 1)[i])      # nine bolts, four ticks apart like the picture
    m.add(.3, roll(3.8), .5)
    m.add(1.7, arc(2.0, 120, 40) * slow(2.0, 9) ** 2 * env(2.0, .03, .7), .6)
    return m, dict(room=1.4, dark=3000, wet=.2, drive=2.0, loud=-14, top=7500)


def vinea_charge():
    m = Mix(3.3)
    s = t(3.0)
    m.add(0, wash(3.0, ((0, 300), (2.2, 1400), (3.0, 3200)), .8) * (.12 + .88 * (s / 3) ** 1.6), 1)
    m.add(0, unit(low(noise(3.0), 90)) * slow(3.0, 5, .4) * (s / 3), .45)
    m.add(.5, swirl(2.4, 4), .4)
    return m, dict(room=1.2, dark=1600, wet=.16, drive=1.1, loud=-21, top=7000)


def vinea_strike():
    m = Mix(4.4)
    m.add(0, splash(1.4), 1.2)
    s = t(1.0)
    m.add(0, np.sin(2 * np.pi * (44 * s + 70 * .06 * (1 - np.exp(-s / .06)))) * np.exp(-s / .22), .8)
    m.add(.05, wash(4.2, ((0, 3400), (1.6, 1500), (4.2, 420)), .9) * env(4.2, .3, 1.15), 1.0)       # the wall of water rolls away
    for k in (.7, 1.15, 1.6): m.add(k, splash(.6), .35)
    return m, dict(room=1.3, dark=1700, wet=.18, drive=1.3, loud=-17, top=8000)


# ---------------------------------------------------------------- fire
def roar(sec, bright=900):
    """A big flame: air torn by the heat. Low noise that flutters fast and never evenly, and a breath of brighter noise over it."""
    return unit(unit(band(noise(sec), 45, 330)) * slow(sec, 17, .25) * slow(sec, 4, .5) + .5 * unit(band(noise(sec), 300, bright * 2.4, 1)) * slow(sec, 23, .1) ** 1.5)


def embers(sec, rate):
    """Wood and resin burst in a fire: single dry snaps, each its own size."""
    x = np.zeros(n(sec) + n(.05))
    for _ in range(int(sec * rate)):
        k, f = n(.004 + .02 * R.random() ** 2), 900 * 5 ** R.random()
        w = R.standard_normal(k) * np.exp(-np.arange(k) / (k * .2))
        i = n(R.random() * sec)
        x[i:i + k] += unit(band(w, f * .6, min(f * 1.7, 15000), 1)) * R.random() ** 3
    return unit(x[:n(sec)])


def ignite(sec, f0=160, f1=1500):
    """Whoomph: the air is sucked in and catches."""
    s = t(sec)
    return sweep(sec, ((0, f0), (.12, f1), (sec, f0 * 1.4)), .9) * env(sec, .05, sec * .3) + .7 * np.sin(2 * np.pi * (48 * s + 1.8 * (1 - np.exp(-s / .06)))) * env(sec, .02, .14)


def blow(size):
    """Heavy steel driven into rock."""
    s = t(1.0)
    m = Mix(1.0)
    m.add(0, np.sin(2 * np.pi * (46 * s + 3.6 * (1 - np.exp(-s / .04)))) * np.exp(-s / (.1 + .1 * size)), 1.0)
    m.add(0, band(noise(1.0), 120, 1500) * env(1.0, .001, .05 + .03 * size), 1.6)
    for k in range(int(5 + 9 * size)): m.add(.05 + .4 * R.random() ** 2, band(noise(.05), 300, 1800) * env(.05, .001, .01), .8 * R.random())      # chips of stone
    return m.x


def amon_half():
    m = Mix(1.9)
    m.add(0, ignite(.9, 200, 1900), .9)
    m.add(.05, roar(1.7) * env(1.7, .15, .5), .7)
    m.add(.1, embers(1.6, 26), .5)
    for i, k in enumerate((8, 11, 14, 18)): m.add(k * T, clank(430 + 70 * i), .13)
    return m, dict(room=.7, dark=2600, wet=.12, loud=-20, top=8000)


def amon_full():
    m = Mix(4.0)
    m.add(0, sweep(.4, ((0, 250), (.4, 1100)), .7) * (t(.4) / .4) ** 2, .6)      # the great sword comes down
    m.add(8 * T, blow(1), 1.3)
    m.add(8 * T, clank(210), .4)
    m.add(8 * T, ignite(1.2), 1.1)
    m.add(9 * T, roar(3.0) * env(3.0, .5, .9), 1.1)
    m.add(10 * T, embers(3.2, 30) * env(3.2, .2, 1.4), .6)
    for i, k in enumerate((11, 13, 17, 21, 24, 27, 30)): m.add(k * T, clank(330 + 60 * (i % 4)), .16)
    m.add(36 * T, ignite(1.5, 130, 1000), .9)                                    # the sun rises behind him
    return m, dict(room=1.0, dark=2600, wet=.14, drive=1.7, loud=-17, top=8000)


def amon_off():
    m = Mix(2.7)
    m.add(9 * T, blow(.5), .8)
    m.add(9 * T, clank(240), .25)
    s = t(1.7)
    m.add(.3, roar(1.7, 1200) * (.2 + .8 * (s / 1.7) ** 1.5), 1)                 # burnt off into the blade
    m.add(.3, embers(1.9, 34), .5)
    m.add(1.95, ignite(.6, 260, 500), .5)
    return m, dict(room=.8, dark=2400, wet=.12, loud=-20, top=8000)


def amon_charge():
    m = Mix(3.3)
    s = t(3.0)
    m.add(0, roar(3.0, 700) * (.1 + .9 * (s / 3) ** 1.4), 1)
    m.add(0, sweep(3.0, ((0, 90), (2.6, 420), (3.0, 1300)), .5) * (s / 3) ** 2, .5)
    m.add(0, embers(3.0, 40) * (s / 3), .5)
    m.add(0, np.sin(2 * np.pi * np.cumsum(38 + 26 * (s / 3) ** 2) / SR) * (s / 3) ** 2, .35)
    return m, dict(room=1.2, dark=2000, wet=.16, loud=-19, top=7000)


def amon_strike():
    m = Mix(4.4)
    s = t(1.6)
    m.add(0, blow(1.5), 1.6)
    m.add(0, np.sin(2 * np.pi * (36 * s + 5 * (1 - np.exp(-s / .07)))) * np.exp(-s / .4), 1.2)
    for k, g in ((0, 1.2), (.2, .9), (.4, .8)): m.add(k, ignite(1.6, 110, 1700), g)      # three walls of fire run out
    m.add(.05, roar(4.2, 1100) * env(4.2, .25, 1.2), 1.4)
    m.add(.2, embers(4.0, 46) * env(4.0, .2, 1.8), .6)
    return m, dict(room=1.5, dark=2200, wet=.2, drive=2.0, loud=-14, top=8000)


# ---------------------------------------------------------------- wind
def howl(sec, points, level=None):
    """Wind singing round an edge: a narrow, wandering whistle inside its own rush."""
    f = np.interp(t(sec), *zip(*points)) * (.93 + .14 * slow(sec, 5))
    x = np.sin(2 * np.pi * np.cumsum(f) / SR + 2.2 * unit(low(noise(sec), 60)) ) * slow(sec, 9, .2)
    return unit(.35 * x + 1.0 * unit(sweep(sec, points, .28)) * slow(sec, 6, .35) + .7 * unit(sweep(sec, [(a, b * .4) for a, b in points], .5)) * slow(sec, 4, .5))


def gusts(sec, r0, r1, f):
    """A blade turned in the air: a gust at every turn, r0 to r1 turns a second."""
    k = np.cumsum(np.linspace(r0, r1, n(sec))) / SR
    return unit(band(noise(sec), f * .45, f * 1.8, 1)) * (.5 + .5 * np.cos(2 * np.pi * k)) ** 5


def focalor_half():
    m = Mix(1.9)
    m.add(0, howl(1.7, ((0, 300), (.5, 900), (1.7, 380))) * env(1.7, .3, .5), 1)
    m.add(0, gusts(.8, 3, 8, 900) * env(.8, .2, .4), .7)
    for i, k in enumerate((3, 6, 9, 12)): m.add(k * T + .4, clank(1150 + 130 * i), .05)
    return m, dict(room=.9, dark=3000, wet=.18, drive=1.1, loud=-22, top=8500)


def focalor_full():
    m = Mix(4.1)
    s = t(2.6)
    m.add(0, howl(3.6, ((0, 240), (1.0, 820), (1.7, 1150), (2.4, 700), (3.6, 260))) * np.interp(t(3.6), (0, .7, 1.8, 3.6), (0, .8, 1, 0)), 1)
    m.add(0, gusts(1.9, 2, 9, 700) * np.sin(np.pi * t(1.9) / 1.9), .9)           # the glaive turns overhead
    m.add(.2, unit(low(noise(2.6), 120)) * slow(2.6, 7, .3) * np.sin(np.pi * s / 2.6), .5)
    for i, k in enumerate((14, 16, 18, 21, 23, 25, 28, 30, 32)): m.add(k * T, clank(980 + 110 * (i % 5)), .07)      # piece after piece locks on
    for i in range(7): m.add((40 + 1.4 * i) * T, sweep(.22, ((0, 2600), (.22, 900)), .5) * env(.22, .02, .06), .35)      # and the feathers fan out
    return m, dict(room=1.1, dark=3000, wet=.18, drive=1.2, loud=-19, top=8500)


def focalor_off():
    m = Mix(2.6)
    m.add(0, howl(2.1, ((0, 420), (1.2, 980), (2.1, 1900))) * np.interp(t(2.1), (0, .5, 1.8, 2.1), (0, .8, 1, 0)), 1)
    m.add(0, gusts(1.5, 7, 3, 700) * np.sin(np.pi * t(1.5) / 1.5), .8)
    m.add(2.0, sweep(.4, ((0, 2200), (.4, 300)), .5) * env(.4, .01, .1), .6)
    return m, dict(room=.9, dark=3000, wet=.16, drive=1.1, loud=-22, top=8500)


def focalor_charge():
    m = Mix(3.3)
    s = t(3.1)
    m.add(0, howl(3.1, ((0, 180), (1.6, 620), (3.1, 1700))) * (.08 + .92 * (s / 3.1) ** 1.5), 1)
    m.add(0, howl(3.1, ((0, 320), (3.1, 900))) * (s / 3.1) ** 2, .6)
    m.add(0, unit(low(noise(3.1), 110)) * slow(3.1, 6, .3) * (s / 3.1), .6)
    return m, dict(room=1.3, dark=2600, wet=.2, drive=1.2, loud=-20, top=8000)


def focalor_strike():
    m = Mix(4.4)
    m.add(0, sweep(.8, ((0, 2400), (.8, 200)), .8) * env(.8, .004, .2), 1.4)
    m.add(0, unit(low(noise(4.2), 150)) * slow(4.2, 9, .35) * env(4.2, .1, 1.3), 1.1)
    m.add(0, howl(4.2, ((0, 1500), (.8, 1000), (2.4, 620), (4.2, 230))) * env(4.2, .15, 1.3), 1.2)
    m.add(.1, gusts(3.2, 5, 2, 500) * env(3.2, .1, 1.1), 1.0)
    return m, dict(room=1.5, dark=2600, wet=.22, drive=1.7, loud=-16, top=8500)


# ---------------------------------------------------------------- growing things
def creak(sec, r0, r1):
    """Green wood bending: it sticks and slips, and every slip rings through the stem."""
    x, at = np.zeros(n(sec)), 0.0
    while at < sec:
        x[n(at)] = .4 + .6 * R.random()
        at += (1 + .3 * R.standard_normal() * .5) / (r0 + (r1 - r0) * at / sec) + 2 / SR
    s = t(.05)
    ring = sum(g * np.sin(2 * np.pi * f * s) * np.exp(-s / d) for f, d, g in ((260, .012, 1), (610, .008, .8), (1180, .005, .5), (2300, .002, .3)))
    return unit(fftconvolve(x, ring)[:n(sec)]) * slow(sec, 9, .1)


def leaves(sec, rate):
    """Leaves brushing past each other: thousands of soft, papery grains."""
    x = np.zeros(n(sec))
    hit = R.random(n(sec)) < rate * slow(sec, 7, .05) ** 2 / SR
    x[hit] = R.standard_normal(hit.sum())
    return unit(band(fftconvolve(x, noise(.006) * np.hanning(n(.006)))[:n(sec)], 1600, 7000, 1))


def bloom(f):
    """A bud opens: a soft puff and a warm, struck-wood note."""
    s = t(.9)
    return .35 * unit(band(noise(.9), 300, 1500)) * env(.9, .02, .04) + sum(g * np.sin(2 * np.pi * f * r * s) * np.exp(-s / d) for r, d, g in ((1, .28, 1), (2.0, .16, .35), (3.93, .05, .4))) * np.minimum(1, s / .006)


SCALE = (294, 330, 392, 440, 494, 587, 659, 784, 880)


def zagan_half():
    m = Mix(1.9)
    m.add(0, creak(1.0, 40, 120), .6)
    m.add(0, leaves(1.7, 900) * env(1.7, .2, .5), .7)
    for i, k in enumerate((6, 9, 12, 16)): m.add(k * T + .2, bloom(SCALE[i * 2]), .3)
    return m, dict(room=1.0, dark=3000, wet=.18, drive=1.1, loud=-22, top=8500)


def zagan_full():
    m = Mix(4.1)
    m.add(7 * T, blow(.35), .8)                                                  # the staff taps the ground
    m.add(7 * T, bloom(147), .7)
    m.add(8 * T, unit(low(noise(1.6), 170)) * slow(1.6, 14, .1) * env(1.6, .3, .5), .5)      # roots break the earth
    m.add(8 * T, creak(1.6, 30, 95), .9)
    m.add(.6, creak(1.3, 70, 160), .4)
    m.add(.5, leaves(3.2, 1300) * env(3.2, .6, 1.0), .7)
    for i, k in enumerate((14, 16, 18, 19.4, 21.5, 23.3, 25, 27, 30)): m.add(k * T + .25, bloom(SCALE[i]), .27)      # each piece opens on the next note
    m.add(2.35, creak(.8, 50, 90), .4)
    for f in (294, 440, 587): m.add(2.6, bloom(f), .25)
    return m, dict(room=1.3, dark=3200, wet=.2, drive=1.2, loud=-19, top=8500)


def zagan_off():
    m = Mix(2.7)
    m.add(6 * T, blow(.25), .6)
    m.add(.3, leaves(2.1, 1700) * np.sin(np.pi * t(2.1) / 2.1), 1)               # petals blow away
    m.add(.4, creak(1.0, 110, 40), .4)
    for i, k in enumerate((8, 11, 14, 17, 20, 24)): m.add(k * T, bloom(SCALE[7 - i]), .18)
    m.add(2.0, bloom(220), .3)
    return m, dict(room=1.0, dark=3000, wet=.18, drive=1.1, loud=-22, top=8500)


def zagan_charge():
    m = Mix(3.4)
    s = t(3.0)
    m.add(0, unit(low(noise(3.0), 130)) * slow(3.0, 10, .2) * (s / 3), .6)
    m.add(0, creak(3.0, 25, 130) * (.2 + .8 * s / 3), .7)
    m.add(0, leaves(3.0, 1500) * (.1 + .9 * (s / 3) ** 1.3), .8)
    for i in range(9): m.add(.4 + .3 * i, bloom(SCALE[i] / 2), .16 + .03 * i)
    return m, dict(room=1.4, dark=2600, wet=.22, drive=1.2, loud=-20, top=8000)


def zagan_strike():
    m = Mix(4.6)
    m.add(0, blow(1.0), 1.0)
    m.add(0, unit(low(noise(2.2), 150)) * slow(2.2, 12, .2) * env(2.2, .1, .6), .7)
    m.add(0, creak(1.6, 35, 110), .7)
    m.add(0, leaves(4.2, 2200) * env(4.2, .25, 1.2), .9)
    for i, f in enumerate((147, 220, 294, 370, 440, 587, 740, 880)): m.add(.05 + .085 * i, bloom(f), .5 - .03 * i)      # the great flower opens on a whole chord
    for i, f in enumerate((294, 440, 587, 740)): m.add(1.1 + .2 * i, bloom(f), .22)
    return m, dict(room=1.7, dark=3200, wet=.26, drive=1.4, loud=-17, top=8500)


# ---------------------------------------------------------------- sound itself
def gong(f, sec, size=1.0):
    """A great gong: crooked partials that wake one after another, the high ones late, and beat against their neighbours."""
    s, x = t(sec), np.zeros(n(sec))
    for r, g, late, d in ((1, 1, 0, 1.0), (1.007, .6, 0, .9), (1.52, .6, .01, .8), (2.03, .6, .02, .7), (2.71, .5, .05, .6), (3.46, .45, .08, .5), (4.1, .4, .11, .45), (5.33, .35, .14, .35), (6.8, .25, .17, .3), (8.4, .2, .2, .22)):
        x += g * np.sin(2 * np.pi * f * r * s + 6 * R.random()) * (1 - np.exp(-s / (late + .002))) * np.exp(-s / (d * size))
    return unit(x) + .5 * band(noise(sec), 200, 1800) * np.exp(-s / .012) + .9 * np.sin(2 * np.pi * (50 * s + 2.4 * (1 - np.exp(-s / .04)))) * np.exp(-s / .15)


def chant(sec, f, vowel=(620, 1050, 2500)):
    """Sound given a throat: a deep hum shaped like an open vowel, several voices not quite together."""
    s, x = t(sec), np.zeros(n(sec))
    for k in range(5): x += (np.cumsum(f * (1 + .006 * R.standard_normal() + .008 * np.sin(2 * np.pi * (4.6 + R.random()) * s + 6 * R.random()))) / SR + R.random()) % 1 - .5
    return unit(sum(g * unit(band(x, v * .88, v * 1.13, 1)) for v, g in zip(vowel, (1, .6, .18))) + .5 * unit(low(x, 300)))


def zepar_half():
    m = Mix(2.0)
    m.add(0, chant(.6, 98) * (t(.6) / .6) ** 2, .35)
    m.add(10 * T, gong(147, 1.5, .5), .9)
    m.add(10 * T, blow(.3), .4)
    for i, k in enumerate((11, 12, 13, 14)): m.add(k * T, clank(520 + 80 * i), .1)
    return m, dict(room=1.1, dark=2400, wet=.2, loud=-20, top=7500)


def zepar_full():
    m = Mix(4.4)
    for i, (k, f) in enumerate(((7, 98), (19, 117), (31, 147))):                 # three strikes, each higher, each leaves a layer
        m.add(k * T, gong(f, min(2.6, 4.3 - k * T), .7 + .25 * i), .8 + .15 * i)
        m.add(k * T, blow(.5), .6)
        for j in range(3): m.add((k + 1.2 + j) * T, clank(470 + 90 * j + 40 * i), .1)
    m.add(1.7, chant(1.9, 73.5) * np.sin(np.pi * t(1.9) / 1.9), .45)
    m.add(37 * T, sweep(.45, ((0, 260), (.2, 700), (.45, 200)), .6) * env(.45, .08, .13), .8)      # the wings beat open
    return m, dict(room=1.5, dark=2400, wet=.2, drive=1.6, loud=-17, top=7500)


def zepar_off():
    m = Mix(2.8)
    m.add(7 * T, gong(147, 2.2, .6), .9)
    m.add(7 * T, blow(.35), .4)
    r = unit(gong(98, 1.3, .6)[::-1])                                            # and the ring runs back in
    m.add(.75, r, .6)
    m.add(1.95, blow(.2), .4)
    return m, dict(room=1.2, dark=2400, wet=.18, loud=-20, top=7500)


def zepar_charge():
    m = Mix(3.3)
    s = t(3.0)
    m.add(0, chant(3.0, np.interp(s, (0, 3), (65, 98))) * (.1 + .9 * (s / 3) ** 1.5), .9)
    m.add(0, chant(3.0, np.interp(s, (0, 3), (98, 147)), (500, 900, 2300)) * (s / 3) ** 2, .6)
    for i in range(6): m.add((6 + 8 * i) * T, gong(73.5 * (1 + .06 * i), .9, .3), .25 + .08 * i)      # the beat of the rings in the picture
    return m, dict(room=1.4, dark=2200, wet=.22, loud=-19, top=7000)


def zepar_strike():
    m = Mix(4.8)
    m.add(0, gong(58, 4.6, 1.7), 1.2)
    m.add(0, gong(87, 3.6, 1.2), .8)
    m.add(0, blow(1.6), 1.4)
    for i in range(1, 6): m.add(i * 3.6 * T, drum(52 + 3 * i), .6 - .08 * i)     # ring after ring
    m.add(.05, chant(2.6, 73.5) * env(2.6, .05, .8), .6)
    for _ in range(26): m.add(.3 + 1.6 * R.random(), band(noise(.12), 150, 1100) * env(.12, .002, .025), .5 * R.random())      # slabs fall back
    return m, dict(room=1.8, dark=2200, wet=.24, drive=2.0, loud=-14, top=7500)


if __name__ == "__main__":                                                       # python tools/audio/djinn_act_sounds.py <out dir> [names ...]
    os.makedirs(sys.argv[1], exist_ok=True)
    for d in ("baal", "vinea", "amon", "focalor", "zagan", "zepar"):
        for step in ("half", "full", "off", "charge", "strike"):
            name = d + "_" + step
            if len(sys.argv) > 2 and name not in sys.argv[2:]: continue
            R = np.random.default_rng(7 + sum(map(ord, name)))
            mix, how = globals()[name]()
            path = os.path.join(sys.argv[1], name + ".ogg")
            y = mix.save(path, **how)
            assert np.isfinite(y).all() and os.path.getsize(path) < 64 * 1024, name
            print(name, f"{len(y) / SR:.1f} s, rms {20 * np.log10(np.sqrt(np.mean(y ** 2))):.1f} dB, {os.path.getsize(path) // 1024} KB")
