#!/usr/bin/env python3
"""
The sound of the Blackbolt Step, timed to vfx/client/flow/ThunderStep.java (20 ticks a second): 0 the body bursts into lightning, five paws in three ticks, 3 it lands and slides while the claws cut the air, 5 to 14 the bolt burns off.
Made from nothing like the awakening's (gen_awakening_sound.py); seeded. The crack at the start is the game's own, played by the server.
  python3 -B tools/fran_race/gen_step_sound.py [DIR]      writes sounds/black_cat/step.ogg (and a .wav and a spectrogram into DIR)
"""
import os
import sys
import tempfile

import numpy as np

sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_awakening_sound as A  # noqa: E402

M, SR, at, strike = A.M, A.SR, A.at, A.strike
OUT = os.path.join(os.path.dirname(A.OUT), 'step.ogg')
c = A.c = M.Ctx(SR, np.random.default_rng(0x57E9))


def main():
    out = np.zeros(c.n(1.15))
    out = at(out, strike(0.12), 0, 0.55)
    out = at(out, M.norm(M.whoosh(c, 0.20, 700.0, 5200.0)), 0, 0.50)
    for i in range(5):
        out = at(out, M.thud(c, 0.10, 92.0 - 6 * i, 0.03, 0.3), 0.45 + 0.58 * i, 0.50)
    out = at(out, M.thud(c, 0.32, 58.0, 0.09, 0.5), 3, 0.85)
    for i in range(3):                                                                        # three claws, one after the other
        out = at(out, M.norm(M.whoosh(c, 0.13, 5200.0 - 700 * i, 1100.0)), 3.1 + 0.45 * i, 0.42)
    out = at(out, strike(0.10), 3.2, 0.45)
    k = c.n(0.5)
    out = at(out, M.norm(M.crackles(c, 0.5, 80, (2200.0, 7500.0), 0.006)[:k] * M.curve([(0, 1), (1, 0.1)], k)), 4.5, 0.42)
    x = M.reverb(out, SR, 0.5, 0.10)[:c.n(1.15)]
    x = M.finalize_env(M.norm(M.sat(M.norm(x), 1.3), 0.86), c, 0.003, 0.35)
    with tempfile.TemporaryDirectory() as tmp:
        wav = os.path.join(sys.argv[1] if len(sys.argv) > 1 else tmp, 'step.wav')
        for _ in range(6):
            M.write_wav(wav, x, SR)
            M.encode(wav, OUT, SR, 4)
            if M.decoded_peak(OUT) <= M.DECODED_PEAK_LIMIT:
                break
            x = x * 0.93
        if len(sys.argv) > 1:
            M.spectrogram_png(x, SR, os.path.join(sys.argv[1], 'step.png'))
    env = [float(np.sqrt(np.mean(x[int(a * SR / 20):int((a + 2) * SR / 20)] ** 2))) for a in range(0, 22, 2)]
    print('%.2f s %d bytes; loudness every 2 ticks:' % (len(x) / SR, os.path.getsize(OUT)), ' '.join('%.0f' % (20 * np.log10(e + 1e-6)) for e in env))


if __name__ == '__main__':
    main()
