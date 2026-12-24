"""Builds 04_BOSSES_part2.md + bosses.json and 06_ESCAPE_ROOMS_part2.md + escape_rooms.json from the data files,
and checks the pack's own rules (6+ moves, tell >= 8 ticks, no shared move set, the counts the owner asked for).

Run: python -I _tools/gen_pack.py   (from the pack folder or anywhere)
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
PACK = os.path.dirname(HERE)
sys.path.insert(0, HERE)
import bosses_data as bd  # noqa: E402
import rooms_data as rd  # noqa: E402

KIND_NAME = {"floor": "Floor boss", "mini": "Mini boss", "hidden": "Hidden boss", "overstay": "Overstay Boss"}
WANT = {"floor": 20, "mini": 12, "hidden": 6, "overstay": 5}


def check_bosses():
    problems = []
    sets = {}
    for b in bd.B:
        if len(b["moves"]) < 6:
            problems.append(f"{b['id']}: only {len(b['moves'])} moves")
        for m in b["moves"]:
            if m[2] < 8:
                problems.append(f"{b['id']}/{m[0]}: tell {m[2]} < 8 ticks")
        key = frozenset(m[0] for m in b["moves"])
        if key in sets:
            problems.append(f"{b['id']} shares its move set with {sets[key]}")
        sets[key] = b["id"]
        tags = " ".join(m[7] for m in b["moves"])
        for need in ("ANTI_RUN", "ANTI_FLY"):
            if need not in tags:
                problems.append(f"{b['id']}: no {need} move (runners/flyers must be answered)")
    count = {k: 0 for k in WANT}
    for b in bd.PART1 + bd.B:
        count[b["kind"]] += 1
    for k, n in WANT.items():
        if count[k] != n:
            problems.append(f"{k}: {count[k]} bosses, want {n}")
    return problems, count


def boss_md(b, n):
    out = [f"## {n}. {b['name']} - {KIND_NAME[b['kind']]}, {b['where']}", ""]
    out.append(f"**Series.** {b['series']}. **Why here.** {b['why']}. *\"{b['line']}\"*")
    if b["src"]:
        out.append("**Sources (links, not opened in this session).** " + ", ".join(f"[{s.rsplit('/', 1)[-1].replace('_', ' ')}]({s})" for s in b["src"]))
    else:
        out.append("**Sources.** Original design: no source.")
    out.append(f"**Look.** {b['look']}")
    out.append(f"**Arena.** {b['arena']}")
    if b.get("rules"):
        out.append(f"**Rules of the world.** {b['rules']}")
    out.append(f"**Numbers.** Health {b['hp']} G, hit {b['hit']} H.")
    out.append("")
    out.append("| Phase | Health | What changes |")
    out.append("|---|---|---|")
    for i, (hp, what) in enumerate(b["phases"], 1):
        out.append(f"| {i} | {hp} | {what} |")
    out.append("")
    out.append("| Move | Phase | Tell | You see | It does | Counter | CD | Tags |")
    out.append("|---|---|---|---|---|---|---|---|")
    for m in b["moves"]:
        out.append(f"| {m[0]} | {m[1]} | {m[2]} t | {m[3]} | {m[4]} | {m[5]} | {m[6]} s | {m[7]} |")
    out.append("")
    out.append(f"**AI.** {b['ai']}")
    out.append(f"**Drops.** {b['drops']}")
    out.append(f"**Worst case.** {b['worst']}")
    out.append("")
    return out


def boss_json(b):
    j = {k: v for k, v in b.items() if k != "moves"}
    j["sheet"] = "04_BOSSES_part2.md"
    j["moves"] = [dict(name=m[0], phases=m[1], tell_ticks=m[2], you_see=m[3], it_does=m[4], counter=m[5], cooldown_s=m[6],
                       tags=[t for t in m[7].replace(",", " ").split() if t != "-"]) for m in b["moves"]]
    return j


def write_bosses(count):
    md = ["# 04 - Bosses, part 2: the other 37 sheets", "",
          "Made by `_tools/gen_pack.py` from `_tools/bosses_data.py`; edit the data, not this file. How to read a sheet: see `04_BOSSES_part1.md` "
          "(G = Guardian health on that floor, H = Guardian hit, tell in ticks, the hit cap always applies). All numbers are proposals.", "",
          f"Counts with part 1: {count['floor']} floor bosses, {count['mini']} mini bosses, {count['hidden']} hidden bosses, {count['overstay']} Overstay Bosses. "
          "Checked by the generator: every boss has 6+ moves, every tell is 8+ ticks, no two share a move set, every boss has an answer to runners and flyers.", "",
          "## Index", "", "| # | Boss | Series | Kind | Where |", "|---|---|---|---|---|"]
    for i, b in enumerate(bd.B, 7):
        md.append(f"| {i} | {b['name']} | {b['series']} | {KIND_NAME[b['kind']]} | {b['where']} |")
    md.append("")
    for i, b in enumerate(bd.B, 7):
        md += boss_md(b, i)
    md += ["## The other floor bosses (floors 110-1000)", "",
           "The first set covers floors 10-100 on both roads. The other 180 boss floors keep today's Decennial bosses until replaced, "
           "in groups of 10 per release (one band at a time, deepest last), each group led by one series:", "",
           "| Group | Floors | Holy | Abyssal |", "|---|---|---|---|",
           "| 2 | 110-200 | SAO (the Twin-headed giant, Kirito's echo as a trial), DanMachi heroes (Ais Wallenstein, Ottar) | DanMachi monsters (reuse the arc's Udaeus, Amphisbaena, Asterius entities with NEW dungeon move sets; check `arc/danmachi`) |",
           "| 3 | 210-400 | Magi kings (Djinn-equip echoes: Baal, Agares... their Djinn rooms tie in) | D&D fiends of today's roster, re-sheeted |",
           "| 4 | 410-700 | Tensura heroes as trials (Hinata Sakaguchi, the Saints) | Tensura labyrinth deep floors (Kumara on 90 as in canon, the Eight Legions) |",
           "| 5 | 710-1000 | Original 'gods of the floor' | Today's Qliphoth / D&D genesis bosses (the six Black Clover devils stay: rule 17) |", "",
           "Every group follows the same sheet format, the same checks and gets its own `boss_tags.json` rows.", ""]
    open(os.path.join(PACK, "04_BOSSES_part2.md"), "w", encoding="utf-8").write("\n".join(md))
    allj = {"_note": "All 43 bosses of the first set. Part-1 bosses: full sheet in 04_BOSSES_part1.md. Numbers are proposals.",
            "bosses": [dict(p, moves="see sheet") for p in bd.PART1] + [boss_json(b) for b in bd.B]}
    json.dump(allj, open(os.path.join(PACK, "bosses.json"), "w", encoding="utf-8"), indent=1, ensure_ascii=False)


def check_rooms():
    problems = []
    rewards = {}
    for r in rd.ROOMS:
        for f in ("id", "name", "reward", "story", "layout", "steps", "hints", "fail", "minutes", "solo", "party", "broken", "worst"):
            if not r.get(f):
                problems.append(f"{r.get('id')}: missing {f}")
        if len(r["steps"]) < 3:
            problems.append(f"{r['id']}: fewer than 3 steps")
        rewards.setdefault(r["reward_type"], []).append(r["id"])
    total = len(rd.ROOMS) + len(rd.PART1)
    if total < 24:
        problems.append(f"only {total} escape rooms, want 24")
    return problems, total, rewards


def write_rooms(total):
    md = ["# 06 - Escape rooms, part 2: the other 20", "",
          "Made by `_tools/gen_pack.py` from `_tools/rooms_data.py`. Every room follows the shared rules in `06_ESCAPE_ROOMS_part1.md` "
          "(lock-in, the safety table, the watchdog and Release Rune, fail prices never take brought gear) and `09_RULES_AND_SAFETY.md`. "
          "Hints appear after 90 s, 180 s and 300 s without progress; hint 3 always gives the answer.", "",
          f"Rooms in total: {total}.", "", "## Index", "", "| # | Room | Reward | Floors |", "|---|---|---|---|"]
    for i, r in enumerate(rd.ROOMS, 5):
        md.append(f"| {i} | {r['name']} | {r['reward']} | {r['floors']} |")
    md.append("")
    for i, r in enumerate(rd.ROOMS, 5):
        md += [f"## {i}. {r['name']} - {r['reward']}", "",
               f"**Story.** {r['story']}", f"**Floors.** {r['floors']}. **How often.** {r['often']}", "",
               "**Layout.**", "```", r["layout"].strip("\n"), "```", "", "**Steps.**"]
        md += [f"{j}. {s}" for j, s in enumerate(r["steps"], 1)]
        md += ["", f"**Hints.** {r['hints']}", f"**Time.** {r['minutes']} minutes.", f"**Solo.** {r['solo']}", f"**Party.** {r['party']}",
               f"**Fail price.** {r['fail']}", f"**Way out if it breaks.** {r['broken']}", f"**Worst case.** {r['worst']}", ""]
    open(os.path.join(PACK, "06_ESCAPE_ROOMS_part2.md"), "w", encoding="utf-8").write("\n".join(md))
    json.dump({"_note": "All 24 escape rooms. Part-1 rooms: full sheet in 06_ESCAPE_ROOMS_part1.md. Shared safety rules in 09.",
               "rooms": rd.PART1 + [dict(r, sheet="06_ESCAPE_ROOMS_part2.md") for r in rd.ROOMS]},
              open(os.path.join(PACK, "escape_rooms.json"), "w", encoding="utf-8"), indent=1, ensure_ascii=False)


if __name__ == "__main__":
    bp, count = check_bosses()
    rp, total, rewards = check_rooms()
    for p in bp + rp:
        print("PROBLEM:", p)
    write_bosses(count)
    write_rooms(total)
    print("bosses", count, "rooms", total, "reward types", len(rewards))
    sys.exit(1 if bp or rp else 0)
