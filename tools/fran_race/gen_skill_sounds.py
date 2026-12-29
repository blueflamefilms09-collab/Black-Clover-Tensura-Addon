#!/usr/bin/env python3
"""
The sounds of the Black Cat's other skills, each timed to its effect in vfx/client/flow (20 ticks a second). Made from nothing like the awakening's (gen_awakening_sound.py): no recording, nothing taken from anywhere. Seeded: a re-run writes the same audio.
  python3 -B tools/fran_race/gen_skill_sounds.py [-o DIR] [NAME ...]      writes NAME.ogg into sounds/black_cat (or into DIR, with a .wav and a spectrogram); no NAME = all
"""
import os
import sys
import tempfile
import zlib

import numpy as np

sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_awakening_sound as A  # noqa: E402

M, SR, at, strike = A.M, A.SR, A.at, A.strike
c = A.c
TIGER = dict(f0=66.0, tract=0.66, rough=0.7)
CAT = dict(f0=150.0, tract=0.95, rough=0.6)


def whoosh(sec, a, b, q=1.6, shape=None):
    return M.norm(M.whoosh(c, sec, a, b, q=q, shape=shape))


def blow(sec, f, tau, click):
    """A thud that small speakers can play too: the deep part, a knock three times higher, and the overtones of being driven hard."""
    n = c.n(sec)
    t = np.arange(n) / SR
    knock = np.sin(2 * np.pi * f * 3.3 * t * (1 + 0.5 * np.exp(-t / 0.012))) * np.exp(-t / (tau * 0.45)) + 0.5 * M.norm(M.bp(M.white(c, n), f * 7, 1.0, SR)) * np.exp(-t / (tau * 0.35))
    return M.norm(0.62 * M.sat(M.thud(c, sec, f, tau, click)[:n], 2.5) + 0.62 * knock)


def torn(size):
    """The bolt of the awakening with its middle: the air that slams together behind it."""
    x = strike(size)
    n = len(x)
    mid = M.norm(M.bp(M.white(c, n), 900.0, 0.6, SR)) * np.exp(-np.arange(n) / SR / (0.05 + 0.06 * size)) + 0.6 * M.norm(M.bp(M.brown(c, n), 330.0, 0.8, SR)) * np.exp(-np.arange(n) / SR / (0.09 + 0.08 * size))
    return M.norm(x + 0.8 * mid)


def sparks(sec, density, lo=2200.0, hi=7500.0, end=0.1):
    n = c.n(sec)
    return M.norm(M.crackles(c, sec, density, (lo, hi), 0.005)[:n] * M.curve([(0, 1), (1, end)], n))


def sizzle(sec):
    """Something burnt in: a hiss that dies away with sparks in it."""
    n = c.n(sec)
    return M.norm(M.bp(M.white(c, n), 4200.0, 0.9, SR) * np.exp(-np.arange(n) / SR / (sec / 3.2)) + 0.5 * sparks(sec, 90)[:n])


def claws(out, tick, count, gain, step=0.55, top=5200.0):
    for i in range(count):
        out = at(out, whoosh(0.13, top - 650 * i, 900.0, q=1.2), tick + step * i, gain)
        out = at(out, M.norm(M.hp(M.white(c, c.n(0.03)), 2500.0, SR, 1) * M.curve([(0, 1), (1, 0)], c.n(0.03))), tick + step * i + 0.7, gain * 0.55)
    return out


def paws(out, ticks, gain):
    """Soft pads on the ground, not hooves: low, short, nearly no click."""
    for i, k in enumerate(ticks):
        out = at(out, M.lp(M.thud(c, 0.09, 128.0 - 9 * (i % 3), 0.022, 0.15), 700.0, SR, 1), k, gain * (1 - 0.12 * (i % 2)))
    return out


def purr(sec, hz=25.0):
    """Air that is chopped by the throat, a double beat each time."""
    n = c.n(sec)
    t = np.arange(n) / SR
    beat = np.maximum(0, np.sin(2 * np.pi * hz * t + 0.6 * np.sin(2 * np.pi * 0.9 * t))) ** 3
    body = M.norm(M.bp(M.brown(c, n), 110.0, 0.8, SR)) + 0.35 * M.norm(M.bp(M.white(c, n), 420.0, 0.9, SR))
    return M.norm(body * (0.12 + beat))


def spit(sec):
    """A small cat's hiss."""
    n = c.n(sec)
    x = M.bp(M.white(c, n), 3100.0, 1.4, SR) + 0.7 * M.bp(M.white(c, n), 6400.0, 1.6, SR)
    return M.norm(x * M.curve([(0, 0), (0.08, 1), (0.45, 0.75), (1, 0)], n) * (0.85 + 0.15 * M.wander(c, n, 40)))


def glint(hz, sec=0.5):
    """A star that lights up: a few high partials that die at once."""
    n = c.n(sec)
    t = np.arange(n) / SR
    x = sum(a * np.sin(2 * np.pi * hz * p * t + c.rng.uniform(0, 6)) * np.exp(-t / d) for p, a, d in ((1, 1, 0.16), (2.01, 0.5, 0.09), (2.98, 0.35, 0.05), (4.1, 0.2, 0.03)))
    return M.norm(x * np.minimum(1, t / 0.002))


def swell(sec, cut, pts):
    n = c.n(sec)
    return M.norm(M.lp(M.brown(c, n), cut, SR, 2)) * M.curve(pts, n)


# ---- every recipe gives (sound, seconds, reverb seconds, reverb part)

def pounce():
    """ThunderPounce: 0 the panther breaks out and leaps, 4 it lands and tears, then the trail burns off."""
    o = np.zeros(c.n(0.85))
    o = at(o, torn(0.08), 0, 0.42)
    o = at(o, whoosh(0.24, 500.0 * c.rng.uniform(0.9, 1.1), 2600.0), 0, 0.42)
    g = M.growl(c, CAT, 0.26, f0=c.rng.uniform(138, 165), depth=0.8, snarl=0.6)
    o = at(o, M.norm(g) * M.curve([(0, 0.2), (0.7, 1), (1, 0.2)], len(g)), 0.8, 0.52)
    o = at(o, blow(0.28, 66.0, 0.07, 0.4), 4, 0.75)
    o = claws(o, 3.8, 3, 0.48)
    o = at(o, sparks(0.4, 70), 5, 0.34)
    return o, 0.85, 0.5, 0.10


def domain():
    """ThunderDomain.strike: 0 the storm opens, 1.5 the bolt is down and the paw is burnt in, 3 to 12 it glows. Comes once a second, so it is short and leaves the top free."""
    o = np.zeros(c.n(1.05))
    o = at(o, swell(0.7, 150.0, [(0, 0), (0.12, 1), (1, 0)]), 0, 0.40)
    o = at(o, whoosh(0.10, 3800.0, 700.0), 0, 0.32)
    o = at(o, torn(0.45), 1.5, 0.80)
    o = at(o, blow(0.5, c.rng.uniform(44, 52), 0.13, 0.45), 1.5, 0.95)
    o = at(o, sizzle(0.55), 3, 0.24)
    return o, 1.05, 0.9, 0.15


def reflex():
    """CatReflex: 2 the blow cuts the shadow, 4 to 8 it pours down, 9.5 four paws, a hiss at the foe, 13.5 it runs, 21 it slips home."""
    o = np.zeros(c.n(1.45))
    o = at(o, whoosh(0.17, 900.0, 4600.0, q=1.1), 0.2, 0.80)
    o = at(o, whoosh(0.12, 5200.0, 1500.0), 2, 0.34)
    o = at(o, whoosh(0.34, 900.0, 140.0, q=2.0), 2.8, 0.62)
    for i in range(7):
        o = at(o, M.blorp(c, 0.07 + 0.03 * c.rng.random(), 340.0 - 26 * i, 190.0 - 12 * i), 3.2 + 0.75 * i + 0.3 * c.rng.random(), 0.24)
    o = paws(o, (9.4, 9.7, 10.1, 10.4), 0.50)
    o = at(o, spit(0.19), 10.6, 0.36)
    o = paws(o, (13.7, 14.3, 15.9, 16.5, 18.1, 18.7, 20.2), 0.30)
    o = at(o, whoosh(0.22, 1100.0, 170.0, q=2.0, shape=[(0, 0), (0.7, 1), (1, 0)]), 19.5, 0.46)
    o = at(o, M.blorp(c, 0.16, 210.0, 90.0), 21.6, 0.50)
    return o, 1.45, 0.45, 0.10


def prowl():
    """ShadowProwl.vanish: 0 the shadow spreads, 1 to 7 it rises, 7.5 to 13 she sinks, 13 gone; a purr that goes under with her, then two heartbeats in the dark."""
    o = np.zeros(c.n(1.75))
    o = at(o, swell(1.3, 130.0, [(0, 0), (0.25, 0.8), (0.5, 1), (1, 0)]), 0, 0.62)
    o = at(o, whoosh(0.38, 130.0, 620.0, q=1.8), 0.5, 0.60)
    o = at(o, whoosh(0.42, 640.0, 95.0, q=1.8), 7, 0.66)
    p = purr(0.85)
    n = len(p)
    under = M.curve([(0, 0), (0.45, 0), (0.85, 1), (1, 1)], n)
    p = (p * (1 - under) + 1.5 * M.lp(p, 160.0, SR, 2) * under) * M.curve([(0, 0), (0.2, 1), (0.7, 0.8), (1, 0)], n)
    o = at(o, p, 1, 0.70)
    for i in range(6):
        o = at(o, M.blorp(c, 0.10, 170.0 + 25 * c.rng.random(), 95.0), 8 + 0.9 * i, 0.20)
    o = at(o, blow(0.34, 46.0, 0.09, 0.0), 13, 0.80)
    for k, g in ((18.6, 0.62), (21.2, 0.44), (28.2, 0.36), (30.8, 0.24)):
        o = at(o, M.lp(blow(0.22, 54.0, 0.05, 0.0), 220.0, SR, 1) * M.curve([(0, 0), (0.05, 1), (1, 1)], c.n(0.22)), k, g)
    return o, 1.75, 0.9, 0.14


def prowl_hit():
    """ShadowProwl.strike: 0 to 2.6 the great cat gets up out of the foe's shadow, 2.4 to 4 its claws come through, 9 it sinks."""
    o = np.zeros(c.n(1.15))
    o = at(o, whoosh(0.20, 120.0, 900.0, q=1.3), 0, 0.55)
    r = M.roar(c, TIGER, 0.55, f0=96.0, rise=0.3, noise=0.7, sub=0.7, drive=1.2, pts=[(0, 92.0), (0.25, 140.0), (0.6, 112.0), (1, 70.0)])
    o = at(o, M.norm(r), 0.6, 0.72)
    o = at(o, blow(0.5, 50.0, 0.12, 0.6), 3.6, 0.95)
    o = claws(o, 2.6, 4, 0.60, step=0.40, top=4600.0)
    o = at(o, whoosh(0.35, 520.0, 90.0, q=1.8), 9, 0.40)
    return o, 1.15, 0.8, 0.14


def mark():
    """PredatorMark, one piece: 0 the spark jumps, 1.4 it burns in. The game plays it a little higher for every piece."""
    o = np.zeros(c.n(0.6))
    o = at(o, sparks(0.08, 160, end=1), 0, 0.42)
    o = at(o, blow(0.16, 105.0, 0.035, 0.5), 1.4, 0.80)
    o = at(o, torn(0.02), 1.4, 0.36)
    o = at(o, M.ring(c, 0.4, [392.0, 588.0, 1181.0], [0.13, 0.09, 0.04], [1, 0.55, 0.25]), 1.4, 0.36)
    o = at(o, sizzle(0.34), 1.8, 0.34)
    return o, 0.6, 0.35, 0.08


def mark_full():
    """PredatorMark, the fifth piece: 1 the paw closes, 3 to 5 the gold claws come out, 4 to 7 the eye opens."""
    o = np.zeros(c.n(1.3))
    o = at(o, sparks(0.08, 160, end=1), 0, 0.40)
    o = at(o, blow(0.5, 58.0, 0.12, 0.6), 1.2, 1.0)
    o = at(o, torn(0.35), 1.2, 0.52)
    for i in range(5):                                                                       # five claws, one after the other
        o = at(o, M.metal_hit(c, 0.30, base=1500.0 + 170 * i, bright=0.8, damp=0.5, clicks=0.3), 3 + 0.42 * i, 0.27)
    g = M.growl(c, TIGER, 0.70, f0=78.0, depth=0.8, snarl=0.25)
    o = at(o, M.norm(g) * M.curve([(0, 0), (0.25, 1), (0.6, 0.8), (1, 0)], len(g)), 4.6, 0.40)
    o = at(o, M.ring(c, 0.8, [392.0, 588.0, 784.0, 1181.0], [0.30, 0.26, 0.20, 0.08], [1, 0.8, 0.5, 0.2]), 4.4, 0.32)
    o = at(o, sizzle(0.5), 1.8, 0.26)
    return o, 1.3, 0.9, 0.14


def charge():
    """StormCharge.draw: 0 to 3 the spark runs up from her feet, 3 to 9 the tail shoots out. The game plays it higher for every tail."""
    o = np.zeros(c.n(0.85))
    k = c.n(0.17)
    o = at(o, M.norm(M.crackles(c, 0.17, 190, (1800.0, 6000.0), 0.004)[:k] * M.curve([(0, 0.3), (1, 1)], k)), 0, 0.40)
    o = at(o, whoosh(0.16, 350.0, 1500.0), 0, 0.30)
    o = at(o, whoosh(0.22, 700.0, 3600.0, q=1.3, shape=[(0, 0), (0.6, 1), (1, 0)]), 3, 0.62)
    o = at(o, torn(0.10), 5.2, 0.50)
    o = at(o, blow(0.2, 84.0, 0.05, 0.2), 5.2, 0.52)
    n = c.n(0.5)                                                                             # the charge that stays in it: a hum with the beat of the current
    t = np.arange(n) / SR
    hum = (np.sin(2 * np.pi * 110 * t) + 0.6 * np.sin(2 * np.pi * 220.7 * t) + 0.35 * np.sign(np.sin(2 * np.pi * 110 * t))) * (0.7 + 0.3 * np.sin(2 * np.pi * 27 * t))
    o = at(o, M.norm(M.lp(hum, 900.0, SR, 1) * M.curve([(0, 0), (0.15, 1), (1, 0)], n)), 5, 0.30)
    return o, 0.85, 0.4, 0.09


def lash(count):
    """StormCharge.lash: every 1.6 ticks one tail more cracks over her shoulder, 1.8 ticks later it is in the foe."""
    sec = 0.75 + 0.08 * count
    o = np.zeros(c.n(sec))
    for i in range(count):
        k, last = 1.6 * i, i == count - 1
        o = at(o, whoosh(0.13, 500.0 + 80 * i, 4400.0, q=1.2), k, 0.50)
        o = at(o, M.norm(M.hp(M.white(c, c.n(0.022)), 1800.0, SR, 1) * M.curve([(0, 1), (0.2, 0.6), (1, 0)], c.n(0.022))), k + 1.7, 0.62)      # the crack of the whip
        o = at(o, torn(0.45 if last else 0.15), k + 1.8, 0.72 if last else 0.46)
        o = at(o, blow(0.45 if last else 0.2, 52.0 if last else 72.0, 0.12 if last else 0.05, 0.5), k + 1.8, 0.90 if last else 0.50)
    o = at(o, sparks(0.35, 80), 1.6 * count + 1, 0.32)
    return o, sec, 0.6, 0.12


def roar():
    """CelestialRoar: 0 her own call and the bolt, 1 to 9 star after star lights up, 11 the jaws open: the voice of the sky, 13 to 20 it rolls away over the ground and the stars fly out."""
    o = np.zeros(c.n(4.4))
    n = c.n(0.60)
    o = at(o, M.norm(M.roar(c, CAT, 0.32, f0=170.0, rise=0.3, noise=0.35, sub=0.4, drive=0.6)), 0, 0.40)
    o = at(o, whoosh(0.5, 200.0, 1800.0), 0.5, 0.20)
    o = at(o, torn(0.45), 2.8, 0.40)
    for i in range(11):                                                                      # up a scale of five notes
        o = at(o, glint(880.0 * 2 ** ([0, 2, 4, 7, 9][i % 5] / 12 + i // 5 * 0.5) * c.rng.uniform(0.997, 1.003)), 1.2 + 0.78 * i, 0.13 + 0.006 * i)
    o = at(o, M.norm(M.lp(M.brown(c, n), 110.0, SR, 2)) * M.curve([(0, 0), (0.95, 1), (1, 0)], n), 0, 0.50)
    air = c.n(0.22)
    o = at(o, M.norm(M.bp(M.white(c, air), 700.0, 0.7, SR) * M.curve([(0, 0), (1, 1)], air) ** 1), 6.6, 0.22)                                   # it breathes in
    o = at(o, blow(1.1, 38.0, 0.32, 0.4), 11, 0.95)
    r = M.roar(c, TIGER, 1.75, f0=74.0, rise=0.4, noise=0.65, sub=0.9, drive=1.3, pts=[(0, 60.0), (0.10, 108.0), (0.38, 100.0), (0.72, 74.0), (1, 46.0)])
    m = len(r)
    top = M.bp(M.white(c, m), 1300.0, 0.8, SR) * M.curve([(0, 0), (0.08, 1), (0.5, 0.7), (1, 0)], m)
    deep = M.resample(M.norm(r), 0.5)[:m]                                                    # the same voice an octave under it: the sky, not an animal
    deep = np.pad(deep, (0, m - len(deep))) * M.curve([(0, 1), (0.8, 0.8), (1, 0)], m)
    voice = M.norm(M.sat(M.norm(r) + 0.28 * M.norm(top) + 0.50 * M.norm(deep), 1.2)) * M.curve([(0, 0.5), (0.07, 1), (0.22, 0.92), (0.34, 0.62), (0.48, 0.74), (0.72, 0.42), (1, 0)], m)      # it bursts out, draws breath, rolls on and dies away
    o = at(o, voice, 10.4, 1.0)
    o = at(o, swell(1.6, 170.0, [(0, 0), (0.1, 1), (0.5, 0.6), (1, 0)]), 12, 0.34)
    for i in range(5):
        o = at(o, glint(2350.0 - 170 * i, 0.35), 14 + 1.5 * i, 0.12)
        o = at(o, whoosh(0.24, 3600.0, 900.0), 13 + 1.5 * i, 0.10)
    return o, 4.4, 2.2, 0.24


# ---- the sword bond (vfx/client/flow/SwordBond): the sword is a clear note of steel, the cat is what crackles and growls under it

STEEL = 587.33                                                                               # the sword's own note, a D


def fade(x):
    """A ring that is over before it dies away would end in a click: its last third goes out."""
    return x * M.curve([(0, 1), (0.65, 1), (1, 0)], len(x))


def steel(sec, hz=STEEL, long=0.5, bright=1.0):
    """A blade that sings: the overtones of a bar of steel (not of a string or a bell), each in two that beat against each other, the high ones gone first."""
    n = c.n(sec)
    t = np.arange(n) / SR
    x = np.zeros(n)
    for ratio, amp, d in ((1, 0.8, 1.0), (2.0, 0.5, 0.9), (2.76, 0.62, 0.55), (5.40, 0.42 * bright, 0.30), (8.93, 0.26 * bright, 0.15), (13.34, 0.14 * bright, 0.08)):
        for side in (-1, 1):
            x += 0.5 * amp * np.sin(2 * np.pi * (hz * ratio + side * (0.8 + 0.5 * ratio)) * t + c.rng.uniform(0, 6)) * np.exp(-t / (long * d))
    return fade(M.norm(x * np.minimum(1, t / 0.0015)))


def scrape(sec, a, b):
    """An edge drawn along steel: bright air with the blade's note in it, gliding from a to b."""
    n = c.n(sec)
    f = np.geomspace(a, b, n)
    tone = np.sin(2 * np.pi * np.cumsum(f) / SR) + 0.6 * np.sin(2 * np.pi * np.cumsum(f * 2.76) / SR)
    rough = 0.55 + 0.45 * M.norm(M.lp(M.white(c, n), 320.0, SR, 1))
    return M.norm((0.55 * M.norm(M.whoosh(c, sec, a * 2.2, b * 2.2, q=2.2)) + 0.30 * tone) * rough * M.curve([(0, 0), (0.15, 1), (0.8, 0.8), (1, 0)], n))


def plate(i, n):
    """One plate of the armour that snaps to its place: a dull knock with a short ring, every one a little higher."""
    o = np.zeros(c.n(0.22))
    o = at(o, M.lp(fade(M.metal_hit(c, 0.20, base=430.0 + 330 * i / n + c.rng.uniform(-25, 25), bright=0.7, damp=2.2, clicks=0.5)), 6500.0, SR, 1), 0, 0.7)
    return at(o, blow(0.09, 150.0 + 3 * i, 0.018, 0.3), 0, 0.5)


def bond_take():
    """SwordBond.meet: 0 to 6 the light comes down the blade and her lightning down the arm, 6.5 they meet in the hand, 8 to 16 both climb the blade, 15 the tip rings."""
    o = np.zeros(c.n(1.9))
    for i in range(5):
        o = at(o, fade(glint(STEEL * 2 ** ((24, 19, 17, 12, 7)[i] / 12), 0.35)), 0.4 + 1.15 * i, 0.17)
    k = c.n(0.32)
    o = at(o, M.norm(M.crackles(c, 0.32, 130, (1500.0, 5500.0), 0.004)[:k] * M.curve([(0, 0.2), (1, 1)], k)), 0.5, 0.26)
    o = at(o, blow(0.30, 73.4, 0.07, 0.2), 6.5, 0.62)
    o = at(o, torn(0.05), 6.5, 0.30)
    o = at(o, steel(0.9, STEEL / 2, 0.30, 0.5), 6.5, 0.42)
    o = at(o, scrape(0.42, 420.0, 1150.0), 7.6, 0.40)
    n = c.n(0.42)
    o = at(o, M.norm(M.crackles(c, 0.42, 150, (1800.0, 6500.0), 0.004)[:n] * M.curve([(0, 0.2), (0.8, 1), (1, 0)], n)), 7.8, 0.24)
    o = at(o, steel(1.1, STEEL, 0.42), 15, 0.80)
    o = at(o, steel(1.0, STEEL * 1.5, 0.30, 0.6), 15.6, 0.28)
    return o, 1.9, 1.1, 0.16


def bond_twin():
    """SwordBond.twin: 0 to 4 the cast runs up the blade, 3 its double steps out, 8 it stands at her shoulder: the same note twice, the second one thinner."""
    o = np.zeros(c.n(1.5))
    o = at(o, scrape(0.24, 500.0, 1500.0), 0, 0.46)
    o = at(o, steel(0.8, STEEL, 0.28), 3, 0.66)
    o = at(o, whoosh(0.30, 700.0, 2600.0, q=1.4, shape=[(0, 0), (0.5, 1), (1, 0)]), 3, 0.30)
    o = at(o, M.hp(steel(1.0, STEEL * 1.4983, 0.36, 1.1), 700.0, SR, 1), 8, 0.60)
    o = at(o, torn(0.03), 8, 0.20)
    return o, 1.5, 1.2, 0.20


def bond_home():
    """The double is called back unused: five ticks, its note runs backwards into the sword."""
    o = np.zeros(c.n(0.8))
    r = M.hp(steel(0.30, STEEL * 1.4983, 0.10, 0.8), 600.0, SR, 1)[::-1].copy()
    o = at(o, r, 0, 0.55)
    o = at(o, whoosh(0.28, 2600.0, 500.0, q=1.5), 0, 0.30)
    o = at(o, steel(0.45, STEEL, 0.14, 0.4), 5.6, 0.42)
    return o, 0.8, 0.7, 0.14


def bond_cross():
    """SwordBond.cross: 0 her cut, dark; 1.8 the double's, bright; 4 both lights go off where they cross; 6 to 14 the splinters come home into the blade."""
    o = np.zeros(c.n(1.5))
    o = at(o, whoosh(0.16, 2600.0, 420.0, q=1.2), 0, 0.62)
    o = at(o, torn(0.08), 0.2, 0.34)
    o = at(o, whoosh(0.16, 5200.0, 1300.0, q=1.2), 1.8, 0.56)
    o = at(o, scrape(0.13, 2100.0, 900.0), 1.8, 0.34)
    o = at(o, blow(0.5, 55.0, 0.12, 0.6), 4, 0.95)
    o = at(o, torn(0.30), 4, 0.52)
    o = at(o, fade(M.metal_hit(c, 0.35, base=STEEL * 2, bright=1.0, damp=1.0, clicks=0.8)), 4, 0.42)
    o = at(o, steel(0.9, STEEL, 0.30), 4, 0.55)
    for i in range(6):
        o = at(o, fade(glint(STEEL * 2 ** ((31, 28, 26, 24, 21, 19)[i] / 12), 0.25)), 6.4 + 1.15 * i, 0.11)
    return o, 1.5, 1.0, 0.16


def bond_armour():
    """SwordBond.armour: 0 the sword comes apart, plate after plate flies once round her; 7 to 14 they snap to their places, 14 it shuts."""
    o = np.zeros(c.n(1.8))
    o = at(o, scrape(0.30, 380.0, 900.0), 0, 0.46)
    o = at(o, steel(0.6, STEEL, 0.18), 0.4, 0.34)
    for i in range(4):
        o = at(o, whoosh(0.24, 500.0 + 120 * i, 1700.0 + 200 * i, q=1.7, shape=[(0, 0), (0.55, 1), (1, 0)]), 1.2 + 2.1 * i, 0.27)
    for i in range(14):                                                                      # 21 plates land in seven ticks: what the ear can tell apart
        o = at(o, plate(i, 14), 7 + 0.5 * i + c.rng.uniform(-0.1, 0.1), 0.24 + 0.012 * i)
    o = at(o, blow(0.55, 58.0, 0.13, 0.7), 14.2, 1.0)
    o = at(o, fade(M.metal_hit(c, 0.5, base=STEEL / 2, bright=0.7, damp=0.9, clicks=0.7)), 14.2, 0.55)
    o = at(o, steel(0.9, STEEL, 0.34, 0.7), 14.4, 0.46)
    o = at(o, sparks(0.35, 60), 14.6, 0.18)
    return o, 1.8, 0.9, 0.13


def bond_guard():
    """A blow on the armour: 0 it strikes the shield and slides off."""
    o = np.zeros(c.n(0.85))
    o = at(o, blow(0.25, 92.0, 0.05, 0.6), 0, 0.80)
    o = at(o, fade(M.metal_hit(c, 0.30, base=c.rng.uniform(690, 760), bright=0.9, damp=1.4, clicks=0.9)), 0, 0.55)
    o = at(o, scrape(0.20, 1900.0, 900.0), 0.5, 0.36)
    o = at(o, steel(0.7, STEEL * 1.4983, 0.20, 0.7), 0.3, 0.42)
    return o, 0.85, 0.6, 0.12


def bond_off():
    """The armour leaves: 0 to 8 the plates let go and fly back into the blade, 9 the sword is whole."""
    o = np.zeros(c.n(1.2))
    for i in range(8):
        o = at(o, plate(8 - i, 14), 0.2 + 0.5 * i, 0.20)
    for i in range(3):
        o = at(o, whoosh(0.24, 1700.0 - 150 * i, 520.0, q=1.7), 0.8 + 1.9 * i, 0.28)
    o = at(o, scrape(0.16, 700.0, 1500.0), 6.4, 0.38)
    o = at(o, steel(0.7, STEEL, 0.24, 0.8), 9, 0.62)
    o = at(o, blow(0.12, 120.0, 0.025, 0.5), 9, 0.34)
    return o, 1.2, 0.8, 0.13


def bond_moon():
    """SwordBond.cut, awakened: 0 to 2.4 a black moon goes through the foe. Comes with every blow, so it is short, and dark under the thunder of the domain."""
    o = np.zeros(c.n(0.7))
    o = at(o, whoosh(0.20, c.rng.uniform(2300, 2900), 260.0, q=1.1), 0, 0.70)
    o = at(o, scrape(0.11, c.rng.uniform(1300, 1500), 620.0), 0.2, 0.26)
    o = at(o, blow(0.30, c.rng.uniform(60, 68), 0.07, 0.3), 1.6, 0.72)
    o = at(o, torn(0.05), 1.4, 0.34)
    n = c.n(0.32)
    o = at(o, M.norm(M.growl(c, TIGER, 0.32, f0=c.rng.uniform(72, 84), depth=0.8, snarl=0.3))[:n] * M.curve([(0, 0), (0.2, 1), (1, 0)], n), 1.8, 0.26)
    return o, 0.7, 0.5, 0.10


def bond_blade():
    """SwordBond.blade: 0 to 8 the black thunder climbs up the blade, 8 the tip tears, then it burns on without a sound."""
    o = np.zeros(c.n(1.5))
    n = c.n(0.45)
    o = at(o, M.norm(M.crackles(c, 0.45, 210, (1200.0, 6000.0), 0.005)[:n] * M.curve([(0, 0.15), (0.9, 1), (1, 0)], n)), 0, 0.40)
    o = at(o, whoosh(0.44, 140.0, 1300.0, q=1.3, shape=[(0, 0), (0.85, 1), (1, 0)]), 0, 0.52)
    o = at(o, scrape(0.40, 300.0, 820.0), 0.4, 0.26)
    g = M.growl(c, TIGER, 0.85, f0=62.0, depth=0.8, snarl=0.3)
    o = at(o, M.norm(g) * M.curve([(0, 0.2), (0.45, 1), (1, 0)], len(g)), 1, 0.50)
    o = at(o, torn(0.30), 8, 0.58)
    o = at(o, blow(0.45, 50.0, 0.11, 0.3), 8, 0.78)
    o = at(o, steel(0.8, STEEL / 2, 0.26, 0.8), 8, 0.34)
    return o, 1.5, 1.0, 0.15


SOUNDS = {'pounce_1': pounce, 'pounce_2': pounce, 'pounce_3': pounce, 'domain_1': domain, 'domain_2': domain, 'domain_3': domain, 'reflex': reflex, 'prowl': prowl, 'prowl_hit': prowl_hit, 'mark': mark, 'mark_full': mark_full,
          'charge': charge, 'lash_1': lambda: lash(1), 'lash_2': lambda: lash(2), 'lash_3': lambda: lash(3), 'roar': roar,
          'bond_take': bond_take, 'bond_twin': bond_twin, 'bond_home': bond_home, 'bond_cross': bond_cross, 'bond_armour': bond_armour, 'bond_guard': bond_guard, 'bond_off': bond_off,
          'bond_moon_1': bond_moon, 'bond_moon_2': bond_moon, 'bond_moon_3': bond_moon, 'bond_blade': bond_blade}


def make(name, folder, keep):
    global c
    c = A.c = M.Ctx(SR, np.random.default_rng(zlib.crc32(name.encode())))
    o, sec, tail, wet = SOUNDS[name]()
    x = M.reverb(o, SR, tail, wet)[:c.n(sec)]
    x = M.finalize_env(M.norm(M.sat(M.norm(x), 1.3), 0.86), c, 0.002, min(0.9, sec * 0.35))
    ogg = os.path.join(folder, name + '.ogg')
    with tempfile.TemporaryDirectory() as tmp:
        wav = os.path.join(folder if keep else tmp, name + '.wav')
        for _ in range(6):
            M.write_wav(wav, x, SR)
            M.encode(wav, ogg, SR, 4)
            if M.decoded_peak(ogg) <= M.DECODED_PEAK_LIMIT:
                break
            x = x * 0.93
    if keep:
        M.spectrogram_png(x, SR, os.path.join(folder, name + '.png'))
    f = np.fft.rfftfreq(len(x), 1 / SR)
    p = np.abs(np.fft.rfft(x)) ** 2
    part = [100 * p[(f >= a) & (f < b)].sum() / p.sum() for a, b in ((0, 150), (150, 600), (600, 2500), (2500, 20000))]
    env = [20 * np.log10(np.sqrt(np.mean(x[int(a * SR / 20):int((a + 2) * SR / 20)] ** 2)) + 1e-6) for a in range(0, int(sec * 20) - 1, 2)]
    print('%-11s %.2f s %5d bytes  low/mid/high/air %% %s  dB each 2 ticks: %s' % (name, len(x) / SR, os.path.getsize(ogg), '/'.join('%.0f' % q for q in part), ' '.join('%.0f' % e for e in env)))


def main():
    a = sys.argv[1:]
    keep = a[:1] == ['-o']
    folder = a[1] if keep else os.path.dirname(A.OUT)
    for name in (a[2:] if keep else a) or SOUNDS:
        make(name, folder, keep)


if __name__ == '__main__':
    main()
