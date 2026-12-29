#!/usr/bin/env python3
"""6.9.0: converts the System Lady's ElevenLabs takes (library voice Raven FjJCN5kvibz9lBQ6xYYQ, model eleven_v4, one take each) into the mod's voice files and registers them as the
separate 'lady' voice set (ids lady_<key>, files sounds/voice/lady/lady_<key>.ogg). The Teacher's 41 lines (shishou_lines.json) are not touched.
usage: python3 -B tools/audio/system_lady_voice_convert.py <raw_dir>   (raw_dir holds <key>.mp3; keys in LINES below)
Same ffmpeg chain as tools/audio/shishou_voice_convert.py (mono 32 kHz, trim, loudnorm about -16 LUFS, Ogg Vorbis q3). Writes sounds.json entries (before the undine block), lang subtitles into en_us.json,
and the REGISTERED block of src/main/java/com/newuniverse/nusmp/shishou/system/SystemLadyVoice.java."""
import json, os, subprocess, sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse")
OUT = os.path.join(ASSETS, "sounds", "voice", "lady")
JAVA = os.path.join(ROOT, "src", "main", "java", "com", "newuniverse", "nusmp", "shishou", "system", "SystemLadyVoice.java")
CHAIN = ("silenceremove=start_periods=1:start_threshold=-45dB:start_silence=0.04,areverse,"
         "silenceremove=start_periods=1:start_threshold=-45dB:start_silence=0.12,areverse,loudnorm=I=-16:TP=-1.5:LRA=7")
LINES = [
    ("shinso_online", "Shinso System online."),
    ("potential_release", "Potential Release detected."),
    ("priority_access", "Situation critical. Requesting priority access."),
    ("forecast", "Forecast. Time until the sword breaks: two hundred seventy-nine seconds. Chance the wielder dies: ninety-one percent."),
    ("transfer_authority", "Transfer ability-use authority?"),
    ("authority_accepted", "Authority accepted. Consolidating skills."),
    ("consolidation_complete", "Consolidation complete."),
    ("sanctuary", "Accessing the Sanctuary. Link established."),
    ("heavensight", "Heavensight activated."),
    ("authority_active", "Authority active. I will protect my master."),
    ("dimension_jump", "Dimension Jump."),
    ("recoverability", "Recoverability: two percent."),
    ("proud", "I am proud to have served."),
    ("god_of_wisdom", "May the God of Wisdom watch over your journey."),
]


def seconds(p):
    return float(subprocess.run(["ffprobe", "-v", "error", "-show_entries", "format=duration", "-of", "csv=p=0", p], capture_output=True, text=True, check=True).stdout.strip())


def main():
    raw = sys.argv[1]
    os.makedirs(OUT, exist_ok=True)
    done = []
    for key, text in LINES:
        i = "lady_" + key
        dst = os.path.join(OUT, i + ".ogg")
        src = os.path.join(raw, key + ".mp3")
        if os.path.exists(src):
            subprocess.run(["ffmpeg", "-y", "-v", "error", "-i", src, "-af", CHAIN, "-ac", "1", "-ar", "32000", "-c:a", "libvorbis", "-q:a", "3", dst], check=True)
        if os.path.exists(dst):
            done.append((key, text, seconds(dst), os.path.getsize(dst)))
    sj = os.path.join(ASSETS, "sounds.json")
    t = open(sj, encoding="utf-8").read()
    new = ['  "voice.lady_%s": {\n    "subtitle": "subtitles.anime_multiverse.voice.lady_%s",\n    "sounds": [\n      { "name": "anime_multiverse:voice/lady/lady_%s", "stream": false }\n    ]\n  }' % (k, k, k) for k, *_ in done if '"voice.lady_%s"' % k not in t]
    if new:
        at = t.find('\n  "undine.')
        t = t[:at] + "\n" + ",\n".join(new) + "," + t[at:]
        json.loads(t)
        open(sj, "w", encoding="utf-8", newline="\n").write(t)
    lp = os.path.join(ASSETS, "lang", "en_us.json")
    L = open(lp, encoding="utf-8").read()
    add = "".join('  "subtitles.anime_multiverse.voice.lady_%s": "The System Lady: \\u201c%s\\u201d",\n' % (k, tx) for k, tx, *_ in done if "voice.lady_%s\"" % k not in L)
    if add:
        a = L.index('  "entity.anime_multiverse.system_lady"')
        L = L[:a] + add + L[a:]
        json.loads(L)
        open(lp, "w", encoding="utf-8", newline="\n").write(L)
    j = open(JAVA, encoding="utf-8").read()
    a, b = j.index("    // BEGIN REGISTERED"), j.index("    // END REGISTERED")
    j = j[:a] + "    // BEGIN REGISTERED (rewritten by tools/audio/system_lady_voice_convert.py)\n    private static final String[] KEYS = {" + ", ".join('"%s"' % k for k, *_ in done) + "};\n    private static final String[] TEXTS = {" + ", ".join(json.dumps(tx) for _, tx, *_ in done) + "};\n" + j[b:]
    open(JAVA, "w", encoding="utf-8", newline="\n").write(j)
    print(len(done), "lines,", sum(d[3] for d in done), "bytes,", [(d[0], round(d[2], 1)) for d in done])


if __name__ == "__main__":
    main()
