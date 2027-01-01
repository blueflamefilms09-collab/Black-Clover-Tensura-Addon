#!/usr/bin/env python3
"""
The sound of the Black Thunder Awakening, one file timed to vfx/client/flow/ThunderAwakening.java (20 ticks a second): 0 the storm gathers, 9 to 22 six strikes, 24 to 42 the tiger climbs up with a growl that swells,
44 the roar with a blow under it, 57 its lightning pours into the cat. Made from nothing with the DSP kit of tools/gen_mob_sounds.py; nothing is recorded or taken from anywhere. Seeded: a re-run writes the same audio.
  python3 -B tools/fran_race/gen_awakening_sound.py [DIR]      writes sounds/black_cat/awaken.ogg (and a .wav and a spectrogram into DIR)
"""
import os
import sys
import tempfile

import numpy as np

sys.dont_write_bytecode = True
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
import gen_mob_sounds as M  # noqa: E402

SR = 44100
OUT = os.path.join(M.ROOT, 'src', 'main', 'resources', 'assets', 'anime_multiverse', 'sounds', 'black_cat', 'awaken.ogg')
c = M.Ctx(SR, np.random.default_rng(0xB1AC2CA7))


def at(out, x, tick, gain):
    return M.place(out, x, int(tick / 20 * SR), gain)


def strike(size):
    """A bolt: a tearing crack, sparks, and a short thunder under it."""
    n = c.n(0.55 + 0.3 * size)
    t = np.arange(n) / SR
    tear = M.hp(M.white(c, n), 900.0, SR, 1) * np.exp(-t / 0.035) * (0.55 + 0.45 * np.sign(np.sin(2 * np.pi * c.rng.uniform(70, 120) * t)))
    low = M.lp(M.brown(c, n), 170.0, SR, 2)
    low = M.norm(low) * np.exp(-t / (0.16 + 0.12 * size))
    return M.norm(0.8 * M.norm(tear) + 0.45 * low + 0.35 * M.crackles(c, n / SR, 60, (1800.0, 6500.0), 0.003)[:n] * np.exp(-t / 0.18))


def main():
    out = np.zeros(c.n(5.0))
    n = c.n(2.4)                                                                             # the air: a rumble that swells until the roar
    out = at(out, M.norm(M.lp(M.brown(c, n), 120.0, SR, 2)) * M.curve([(0, 0.1), (0.35, 0.5), (0.85, 1), (1, 0)], n), 0, 0.42)
    out = at(out, M.norm(M.whoosh(c, 2.1, 180.0, 900.0)) * M.curve([(0, 0), (0.6, 0.4), (1, 1)], c.n(2.1)), 2, 0.16)
    for i in range(6):                                                                       # the six strikes, each a little louder
        out = at(out, strike(0.2 + 0.1 * i), 9 + 2.6 * i, 0.34 + 0.05 * i)
    V = dict(f0=66.0, tract=0.66, rough=0.7)
    g = M.growl(c, V, 1.05, f0=58.0, depth=0.8, snarl=0.3)
    out = at(out, M.norm(g) * M.curve([(0, 0.2), (1, 1)], len(g)), 23, 0.42)
    blow = M.thud(c, 0.9, 44.0, 0.26, 0.5)
    out = at(out, blow, 44, 0.85)
    out = at(out, strike(1.0), 44, 0.5)
    r = M.roar(c, V, 1.35, f0=84.0, rise=0.42, noise=0.6, sub=0.8, drive=1.3, pts=[(0, 72.0), (0.12, 122.0), (0.45, 112.0), (0.8, 84.0), (1, 58.0)])
    m = len(r)
    air = M.bp(M.white(c, m), 1500.0, 0.8, SR) * M.curve([(0, 0), (0.1, 1), (0.6, 0.7), (1, 0)], m)
    r = M.sat(M.norm(r) + 0.30 * M.norm(air), 1.5)
    out = at(out, M.norm(r), 43, 1.0)
    k = c.n(0.9)                                                                             # it runs down into the cat
    pour = M.crackles(c, 0.9, 150, (1500.0, 7000.0), 0.004) * M.curve([(0, 0.3), (0.5, 1), (1, 0)], k)
    out = at(out, M.norm(pour), 57, 0.30)
    out = at(out, M.norm(M.whoosh(c, 0.7, 1400.0, 260.0)), 57, 0.16)
    x = M.reverb(out, SR, 1.5, 0.22)[:c.n(5.0)]
    x = M.finalize_env(M.norm(M.sat(M.norm(x), 1.3), 0.86), c, 0.01, 0.9)
    with tempfile.TemporaryDirectory() as tmp:
        wav = os.path.join(sys.argv[1] if len(sys.argv) > 1 else tmp, 'awaken.wav')
        for _ in range(6):
            M.write_wav(wav, x, SR)
            M.encode(wav, OUT, SR, 4)
            if M.decoded_peak(OUT) <= M.DECODED_PEAK_LIMIT:
                break
            x = x * 0.93
        if len(sys.argv) > 1:
            M.spectrogram_png(x, SR, os.path.join(sys.argv[1], 'awaken.png'))
    env = [float(np.sqrt(np.mean(x[int(a * SR / 20):int((a + 4) * SR / 20)] ** 2))) for a in range(0, 96, 4)]
    print('%.2f s %d bytes; loudness every 4 ticks:' % (len(x) / SR, os.path.getsize(OUT)), ' '.join('%.0f' % (20 * np.log10(e + 1e-6)) for e in env))


if __name__ == '__main__':
    main()
