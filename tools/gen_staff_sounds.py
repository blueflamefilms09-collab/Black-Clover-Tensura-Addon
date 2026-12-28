#!/usr/bin/env python3
"""The sounds of the staff moves (staffs.StaffFx): synthesised from nothing with numpy (the mod's own helpers in gen_spirit_light_sounds.py), encoded mono Ogg by ffmpeg. No sample of anyone's is used.

    python3 -B tools/gen_staff_sounds.py      writes sounds/staff/<name>.ogg, the "staff.*" entries of sounds.json and their subtitles in en_us.json
"""
import json
import os
import sys

import numpy as np

sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_spirit_light_sounds as L  # noqa: E402

ASSETS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "anime_multiverse")
SR = L.SR


def sweep(f0, f1, dur, shape=1.0):
    """A sine that glides from f0 to f1."""
    t = L.t_of(dur)
    f = f0 + (f1 - f0) * (t / dur) ** shape
    return np.sin(np.cumsum(f) / SR * np.pi * 2)


def decay(x, rate, attack=0.004):
    t = np.arange(len(x)) / SR
    return x * np.exp(-t * rate) * np.minimum(1.0, t / attack)


def hiss(dur, rng, low, high):
    return L.hp(L.lp(L.noise(int(dur * SR), rng), high), low)


def crackle(dur, rng, rate, low=900):
    n = int(dur * SR)
    x = np.zeros(n)
    at = rng.integers(0, n - 200, int(rate * dur))
    for a in at:
        x[a:a + 200] += L.noise(200, rng) * np.exp(-np.arange(200) / 40.0) * rng.uniform(0.3, 1.0)
    return L.hp(x, low)


def swell(x, up=0.5):
    n = len(x)
    u = int(n * up)
    e = np.concatenate([np.linspace(0, 1, u) ** 1.6, np.linspace(1, 0, n - u) ** 1.4])
    return x * e


def petal(r):
    return L.mix(*[(L.bell(f, 0.6, r, 0.7, 6.0) * 0.6, int(k * 0.045 * SR)) for k, f in enumerate((1568, 1976, 2349))], (swell(hiss(0.4, r, 3000, 9000)) * 0.25, 0))


def crack(r):
    return L.mix((decay(crackle(0.7, r, 90, 500), 4) * 1.2, 0), (decay(sweep(220, 55, 0.5, 0.5), 7), 0), (L.bell(784, 0.5, r, 1.2, 8) * 0.25, int(0.05 * SR)))


def wisp(r):
    return L.mix((swell(sweep(520, 1180, 0.8, 0.6), 0.4) * 0.4, 0), (swell(sweep(527, 1195, 0.8, 0.6), 0.4) * 0.4, 0), (L.bell(1760, 0.8, r, 0.8, 4) * 0.35, int(0.3 * SR)))


def ash(r):
    voices = L.choir([146.8, 220.0], 1.0, r, "ah", 0.25) * 0.5
    return L.mix((voices, 0), (swell(hiss(0.9, r, 300, 3200), 0.3) * 0.7, 0), (decay(crackle(0.9, r, 120), 2.5) * 0.7, 0))


def orb(r):
    return L.mix((swell(hiss(0.55, r, 200, 1800), 0.35), 0), (swell(sweep(160, 420, 0.55), 0.5) * 0.45, 0), (crackle(0.55, r, 70) * 0.4, 0))


def burst(r):
    return L.mix((decay(L.lp(L.noise(int(0.9 * SR), r), 1400), 5) * 1.3, 0), (decay(sweep(150, 38, 0.8, 0.4), 4) * 1.1, 0), (decay(crackle(0.9, r, 160), 3.5) * 0.8, int(0.03 * SR)))


def spectre(r):
    a = L.choir([110.0, 116.5, 164.8], 1.8, r, "oo", 0.5, 4.0, -0.06)
    return L.mix((a, 0), (swell(hiss(1.6, r, 500, 2200), 0.6) * 0.3, 0), (decay(sweep(70, 45, 1.2), 1.5) * 0.5, 0))


def chill(r):
    shards = [(L.bell(f, 0.5, r, 1.6, 9) * 0.3, int(k * 0.06 * SR)) for k, f in enumerate((2637, 3136, 2217, 3520, 2794, 2489))]
    return L.mix((swell(hiss(1.1, r, 1500, 7000), 0.25) * 0.55, 0), (decay(sweep(190, 80, 0.9), 3) * 0.5, 0), *shards)


def soul(r):
    return L.mix((swell(sweep(300, 900, 0.7, 2.0), 0.8) * 0.45, 0), (swell(L.choir([329.6, 493.9], 0.7, r, "ee", 0.6), 0.7) * 0.4, 0), (L.bell(1318, 0.7, r, 0.6, 5) * 0.45, int(0.5 * SR)))


def throw(r):
    return L.mix((decay(sweep(900, 140, 0.45, 0.5), 5) * 0.7, 0), (swell(hiss(0.45, r, 600, 4000), 0.2) * 0.5, 0), (swell(L.choir([246.9], 0.5, r, "ah", 0.2), 0.2) * 0.3, 0))


def heat(r):
    shots = [(L.mix((decay(sweep(700, 160, 0.3, 0.5), 9), 0), (decay(hiss(0.3, r, 400, 3500), 10), 0)) * 0.8, int(k * 0.09 * SR)) for k in range(3)]
    return L.mix(*shots, (decay(crackle(0.8, r, 110), 4) * 0.6, int(0.2 * SR)), (decay(sweep(120, 45, 0.6, 0.4), 5) * 0.8, int(0.28 * SR)))


def borg(r):
    chord = [(L.bell(f, 1.8, r, 0.5, 2.0) * 0.45, int(k * 0.03 * SR)) for k, f in enumerate((392, 587.3, 784, 1174.7))]
    return L.mix(*chord, (swell(sweep(98, 196, 1.4), 0.4) * 0.3, 0), (swell(hiss(1.2, r, 4000, 11000), 0.3) * 0.18, 0))


def palm(r):
    boom = decay(L.lp(L.noise(int(1.2 * SR), r), 900), 4) * 1.4
    return L.mix((swell(hiss(0.5, r, 200, 2500), 0.95) * 0.7, 0), (boom, int(0.45 * SR)), (decay(sweep(110, 30, 1.0, 0.4), 3) * 1.2, int(0.45 * SR)), (decay(crackle(1.0, r, 180), 3) * 0.7, int(0.48 * SR)))


def school(r):
    return L.mix(*[(L.bell(f, 0.8, r, 0.9, 4.5) * 0.5, int(k * 0.07 * SR)) for k, f in enumerate((659.3, 830.6, 987.8, 1318.5))], (swell(sweep(330, 660, 0.6), 0.7) * 0.2, 0))


def time_(r):
    ticks = []
    at = 0.0
    for k in range(9):                                                            # a clock that winds down
        ticks.append((L.bell(1900 if k % 2 == 0 else 1500, 0.12, r, 1.8, 40) * 0.6, int(at * SR)))
        at += 0.07 + k * 0.012
    return L.mix(*ticks, (L.bell(196, 1.8, r, 1.0, 1.8) * 0.7, int(0.25 * SR)), (swell(sweep(880, 220, 1.4, 0.7), 0.3) * 0.2, 0))


def dread(r):
    growl = decay(L.lp(np.sign(sweep(62, 48, 1.8)) * 0.6 + L.noise(int(1.8 * SR), r) * 0.3, 500), 1.2, 0.1)
    return L.mix((growl, 0), (L.choir([98.0, 146.8], 2.0, r, "oo", 0.5) * 0.6, 0), (decay(crackle(1.8, r, 60, 400), 1.5) * 0.5, 0), (L.bell(523.3, 1.4, r, 0.5, 2.5) * 0.35, int(0.7 * SR)))


SOUNDS = {
    "petal": (petal, "A petal spark flutters"), "crack": (crack, "The ground cracks green"), "wisp": (wisp, "A wisp flies"), "ash": (ash, "Burning pages sing"),
    "orb": (orb, "An ember is thrown"), "burst": (burst, "An ember bursts"), "spectre": (spectre, "Spectres rise"), "chill": (chill, "A grave chill spreads"),
    "soul": (soul, "A soul is taken"), "throw": (throw, "A soul is thrown"), "heat": (heat, "Heat bullets fly"), "borg": (borg, "A Borg rings"),
    "palm": (palm, "Fire palms clap"), "school": (school, "A spell school chimes"), "time": (time_, "Time winds down"), "dread": (dread, "The black staff growls"),
}


def main():
    path = os.path.join(ASSETS, "sounds.json")
    lang_path = os.path.join(ASSETS, "lang", "en_us.json")
    with open(path, encoding="utf-8") as f:
        text = f.read()
    with open(lang_path, encoding="utf-8") as f:
        lang = f.read()
    have = json.loads(text)
    entries, subs, total = [], [], 0
    for name, (make, subtitle) in SOUNDS.items():
        out = os.path.join(ASSETS, "sounds", "staff", name + ".ogg")
        L.encode(L.finish(make(L.rng_for("staff." + name))), out)
        total += os.path.getsize(out)
        key = "staff." + name
        if key not in have:
            entries.append('  "%s": { "subtitle": "subtitles.anime_multiverse.%s", "sounds": [ { "name": "anime_multiverse:staff/%s" } ] }' % (key, key, name))
            subs.append('  "subtitles.anime_multiverse.%s": %s' % (key, json.dumps(subtitle)))
    # appended at the end of both files, so nothing that is there moves
    for p, body, add in ((path, text, entries), (lang_path, lang, subs)):
        if add:
            with open(p, "w", encoding="utf-8", newline="\n") as f:
                f.write(body.rstrip()[:-1].rstrip() + ",\n" + ",\n".join(add) + "\n}\n")
            with open(p, encoding="utf-8") as f:
                json.load(f)
    print("%d sounds, %d bytes, %d new entries" % (len(SOUNDS), total, len(entries)))


if __name__ == "__main__":
    main()
