#!/usr/bin/env python3
"""
The sound of the Black Thunder Fang, timed to vfx/client/flow/ThunderFang.java (20 ticks a second): 2 the jaw gathers with a growl, 7.5 it snaps shut, 10.5 / 13.9 / 17.3 lightning is pumped down the fangs, 21 they tear loose, 24 to 31 they splinter.
Made from nothing like the awakening's (gen_awakening_sound.py); seeded. The crack of the first bolt is the game's own, played by the server.
  python3 -B tools/fran_race/gen_fang_sound.py [DIR]      writes sounds/black_cat/fang.ogg (and a .wav and a spectrogram into DIR)
"""
import os
import sys
import tempfile

import numpy as np

sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_awakening_sound as A  # noqa: E402

M, SR, at, strike = A.M, A.SR, A.at, A.strike
OUT = os.path.join(os.path.dirname(A.OUT), 'fang.ogg')
c = A.c = M.Ctx(SR, np.random.default_rng(0xFA26))


def main():
    out = np.zeros(c.n(1.9))
    g = M.growl(c, dict(f0=74.0, tract=0.7, rough=0.7), 0.42, f0=70.0, depth=0.8, snarl=0.4)
    out = at(out, M.norm(g) * M.curve([(0, 0.1), (0.8, 1), (1, 0.5)], len(g)), 0.5, 0.45)
    out = at(out, M.norm(M.whoosh(c, 0.16, 500.0, 2600.0)), 5, 0.40)
    out = at(out, M.thud(c, 0.5, 52.0, 0.14, 0.6), 7.5, 1.0)                                   # shut: a blow, teeth on teeth, a bolt
    for i in range(3):
        out = at(out, M.norm(M.bone_click(c, 0.07, 620.0 + 260 * i)), 7.5 + 0.12 * i, 0.55)
    out = at(out, strike(0.8), 7.5, 0.75)
    for i in range(3):
        out = at(out, strike(0.15), 10.5 + 3.4 * i, 0.40 - 0.05 * i)
        out = at(out, M.thud(c, 0.22, 62.0, 0.06, 0.2), 10.5 + 3.4 * i, 0.38)
    out = at(out, M.norm(M.whoosh(c, 0.28, 2400.0, 420.0)), 21, 0.34)
    k = c.n(0.5)
    out = at(out, M.norm(M.crackles(c, 0.5, 70, (2200.0, 7500.0), 0.006)[:k] * M.curve([(0, 1), (1, 0.2)], k)), 24, 0.60)
    x = M.reverb(out, SR, 0.8, 0.14)[:c.n(1.9)]
    x = M.finalize_env(M.norm(M.sat(M.norm(x), 1.3), 0.86), c, 0.004, 0.45)
    with tempfile.TemporaryDirectory() as tmp:
        wav = os.path.join(sys.argv[1] if len(sys.argv) > 1 else tmp, 'fang.wav')
        for _ in range(6):
            M.write_wav(wav, x, SR)
            M.encode(wav, OUT, SR, 4)
            if M.decoded_peak(OUT) <= M.DECODED_PEAK_LIMIT:
                break
            x = x * 0.93
        if len(sys.argv) > 1:
            M.spectrogram_png(x, SR, os.path.join(sys.argv[1], 'fang.png'))
    env = [float(np.sqrt(np.mean(x[int(a * SR / 20):int((a + 2) * SR / 20)] ** 2))) for a in range(0, 38, 2)]
    print('%.2f s %d bytes; loudness every 2 ticks:' % (len(x) / SR, os.path.getsize(OUT)), ' '.join('%.0f' % (20 * np.log10(e + 1e-6)) for e in env))


if __name__ == '__main__':
    main()
