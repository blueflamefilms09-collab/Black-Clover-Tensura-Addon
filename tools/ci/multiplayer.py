#!/usr/bin/env python3
"""Several real players on one dedicated server: the Dragon Ball branch wish, the blood vial and evolving (docs/owner/handoff/dragonball.md).

Starts runClient and runServer once through Gradle only to copy their launch commands (one Gradle per game would not fit in memory), then starts one server and three clients, each in its own
folder under run/mp. The server is driven over RCON; a client acts on "MP|word|argument" messages and logs what its player sees (client/debug/MultiShots.java). Needs a display and about 12 GB of memory:
  xvfb-run -a -s "-screen 0 1280x720x24" python3 tools/ci/multiplayer.py          (wishes, evolving, tails)
  the same with the word "fight" at the end                                              (Saiyan against Saiyan)
  the same with the word "mobs" at the end                                               (every move on calm, neutral and hostile creatures and a pet)
TerraBlender (LIBRARIES.md, "Dev client note") must lie in run/client/mods and run/server/mods.
Exit code 1 when a check fails. Pictures: run/mp/<name>/clientshot/.
"""
import json, os, re, shutil, signal, subprocess, sys, time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from server_smoke import Rcon  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
MP = os.path.join(ROOT, "run", "mp")
NAMES = ["Ana", "Ben", "Cara"]
AT = {"Ana": (150.5, 150.5), "Ben": (154.5, 150.5), "Cara": (152.5, 145.5)}      # Cara stands behind the two and sees their backs
RCON_PORT, PASSWORD = 25575, "mp-test"
passed, failed = 0, []


def check(ok, what, seen=""):
    global passed
    if ok:
        passed += 1
        print("MP PASS %s" % what, flush=True)
    else:
        failed.append(what)
        print("MP FAIL %s | seen: %s" % (what, seen), flush=True)


def capture(task, extra, folder):
    """The command line and environment Gradle starts the game with; that game is ended again at once."""
    env = dict(os.environ, CLIENTSHOT_SCENE="multi")
    log = open(os.path.join(MP, task + ".log"), "w")
    gradle = subprocess.Popen(["./gradlew", task, "--no-daemon", "--console=plain"] + extra, cwd=ROOT, env=env, stdout=log, stderr=log, start_new_session=True)
    end = time.time() + 1500
    try:
        while time.time() < end and gradle.poll() is None:
            for pid in filter(str.isdigit, os.listdir("/proc")):
                try:
                    if os.readlink("/proc/%s/cwd" % pid) != folder:
                        continue
                    cmd = open("/proc/%s/cmdline" % pid).read().split("\0")[:-1]
                    if not any("BootstrapLauncher" in c for c in cmd):
                        continue
                    game_env = dict(kv.split("=", 1) for kv in open("/proc/%s/environ" % pid).read().split("\0") if "=" in kv)
                    os.kill(int(pid), signal.SIGKILL)
                    return cmd, game_env
                except (OSError, ValueError):
                    continue
            time.sleep(1)
        raise SystemExit("could not start %s, see %s" % (task, log.name))
    finally:
        try:
            os.killpg(gradle.pid, signal.SIGKILL)
        except OSError:
            pass


class Client:
    def __init__(self, name, cmd, env):
        self.name, self.dir = name, os.path.join(MP, name)
        os.makedirs(self.dir, exist_ok=True)
        shutil.copytree(os.path.join(ROOT, "run", "client", "mods"), os.path.join(self.dir, "mods"), dirs_exist_ok=True)
        with open(os.path.join(self.dir, "options.txt"), "w") as f:
            f.write("onboardAccessibility:false\nguiScale:2\ntutorialStep:none\nskipMultiplayerWarning:true\nrenderDistance:3\nsimulationDistance:5\nmaxFps:15\nenableVsync:false\npauseOnLostFocus:false\n")
        self.log = os.path.join(self.dir, "out.log")
        self.proc = subprocess.Popen([cmd[0], "-Xmx2g"] + cmd[1:] + ["--username", name], cwd=self.dir, env=dict(env, CLIENTSHOT_SCENE="multi"), stdout=open(self.log, "w"), stderr=subprocess.STDOUT)

    def text(self):
        return open(self.log, encoding="utf-8", errors="replace").read()


class Game:
    def __init__(self, rcon, clients):
        self.rcon, self.clients, self.n = rcon, clients, 0

    def cmd(self, *commands):
        out = ""
        for c in commands:
            out = self.rcon.command(c)
            if "<--[HERE]" in out:
                raise SystemExit("bad command: %s -> %s" % (c, out))
        return out

    def tell(self, name, word, arg=""):
        self.cmd("tellraw %s %s" % (name, json.dumps({"text": "MP|%s|%s" % (word, arg)})))

    def online(self, names, timeout=600):
        end = time.time() + timeout
        while time.time() < end:
            seen = self.cmd("list")
            if all(n in seen for n in names):
                return True
            time.sleep(2)
        return False

    def reports(self):
        self.n += 1
        tag = "r%d" % self.n
        for n in NAMES:
            self.tell(n, "report", tag)
        out, end = {}, time.time() + 30
        while len(out) < len(NAMES) and time.time() < end:
            time.sleep(0.5)
            for n in NAMES:
                m = re.search(r"mp report %s (\{.*\})" % tag, self.clients[n].text())
                if m:
                    out[n] = json.loads(m.group(1))
        return out

    def settled(self, label, races):
        """Everybody has the race named, exactly its skills, the health the server knows, and everybody in sight sees the right tail."""
        tail_steps = ("saiyan", "elite_saiyan", "super_saiyan_blood", "primal_saiyan", "primal_king", "half_saiyan")
        time.sleep(2.5)                                  # tails go out once a second
        r = self.reports()
        for n, race in races.items():
            me = r.get(n)
            if me is None:
                check(False, "%s: %s answers" % (label, n), "nothing")
                continue
            check(me["race"] == race, "%s: %s is %s" % (label, n, race), me["race"])
            if race != "human":
                check(me["have"] == me["want"], "%s: %s has exactly the skills of %s" % (label, n, race), sorted(set(me["have"]) ^ set(me["want"])))
            m = re.search(r"([\d.]+)f", self.cmd("data get entity %s Health" % n))
            real = float(m.group(1)) if m else -1
            check(abs(real - me["health"]) <= 1 + me["max"] * 0.02, "%s: %s's screen shows the real health" % (label, n), "screen %s, server %s" % (me["health"], real))
        for n, me in r.items():
            for other, tail in me["tails"].items():
                race = races.get(other)
                if race:
                    want = race if race in tail_steps else ""
                    check(tail == want, "%s: %s sees %s with %s" % (label, n, other, "the tail of " + want if want else "no tail"), tail or "no tail")
        return r

    def balls(self, name, kind):
        for i in range(1, 8):
            self.cmd("give %s anime_multiverse:%s" % (name, BALL[kind] % i))

    def count(self, name, kind):
        """How many balls of the set the player holds (clear with 0 only counts)."""
        n = 0
        for i in range(1, 8):
            m = re.search(r"Found (\d+)", self.cmd("clear %s anime_multiverse:%s 0" % (name, BALL[kind] % i)))
            n += int(m.group(1)) if m else 0
        return n

    def place(self):
        for n, (x, z) in AT.items():
            self.cmd("tp %s %s -60 %s 0 0" % (n, x, z))

    def heard(self, name, words, since=0):
        return words in self.clients[name].text()[since:]

    def mark(self):
        return {n: len(c.text()) for n, c in self.clients.items()}


BALL = {"earth": "dragon_ball_earth_%d", "super": "dragon_ball_super_%d"}


def play(g):
    g.cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "time set noon", "difficulty peaceful", "gamerule sendCommandFeedback true")
    for n in NAMES:
        g.cmd("gamemode survival " + n, "clear " + n)
    g.place()
    g.cmd("multiverse dragonballs unlock earth", "multiverse dragonballs unlock super")
    g.cmd("saiyan tree set Ana primal_king", "saiyan tree set Ben legendary_saiyan", "tensura edit race Cara set tensura:human")
    g.settled("start", {"Ana": "primal_king", "Ben": "legendary_saiyan", "Cara": "human"})
    g.tell("Cara", "shot", "1_start")

    # one dragon, two players who want him
    g.balls("Ana", "earth"); g.balls("Ben", "earth")
    check(g.count("Ben", "earth") == 7, "Ben holds seven balls", g.count("Ben", "earth"))
    t = g.mark()
    g.tell("Ana", "say", "come forth shenron")
    time.sleep(4)
    check(g.heard("Cara", "Who has summoned me? I am here, Ana", t["Cara"]), "Ana's dragon is heard by a player nearby")
    t = g.mark()
    g.tell("Ben", "say", "come forth shenron")
    time.sleep(3)
    check(g.heard("Ben", "Shenron is already out", t["Ben"]), "Ben is told that the dragon is out")
    check(g.count("Ben", "earth") == 7, "Ben keeps his balls", g.count("Ben", "earth"))
    g.tell("Cara", "shot", "2_dragon")

    # words of others do nothing
    t = g.mark()
    g.tell("Ben", "say", "make me a primal saiyan"); g.tell("Cara", "say", "I wish to become a beast saiyan")
    time.sleep(2)
    check(not g.heard("Ana", "It is granted", t["Ana"]) and not g.heard("Ben", "takes another path", t["Ben"]), "a wish by somebody who did not summon is not granted")
    g.settled("others spoke", {"Ana": "primal_king", "Ben": "legendary_saiyan", "Cara": "human"})

    # the summoner's wish changes the summoner alone
    t = g.mark()
    g.tell("Ana", "say", "make me an ultra ego")
    r = g.settled("Ana's wish", {"Ana": "ultra_ego_saiyan", "Ben": "legendary_saiyan", "Cara": "human"})
    check(g.heard("Ana", "I can grant 2 more", t["Ana"]), "Ana has two wishes left: the others used none")
    g.tell("Cara", "shot", "3_ana_wished")

    # both dragons at once, two wishes in the same moment
    g.cmd("saiyan tree set Ben true_legendary")
    g.balls("Ben", "super")
    t = g.mark()
    g.tell("Ben", "say", "come forth dragon of the gods")
    time.sleep(4)
    check(g.heard("Ben", "Super Shenron: Who has summoned me? I am here, Ben", t["Ben"]), "Ben calls Super Shenron while Ana's Shenron is out")
    g.tell("Cara", "shot", "4_two_dragons")
    g.tell("Ana", "say", "turn me into a beast saiyan"); g.tell("Ben", "say", "make me a primal king")
    g.settled("two wishes at once", {"Ana": "beast_saiyan", "Ben": "primal_king", "Cara": "human"})
    g.tell("Cara", "shot", "5_both_wished")

    # Cara drinks and evolves while Ana wishes
    g.cmd("item replace entity Cara weapon.mainhand with anime_multiverse:saiyan_blood_vial")
    g.tell("Cara", "use"); g.tell("Ana", "say", "make me an ultra instinct")
    g.settled("vial and wish at once", {"Ana": "ultra_instinct_saiyan", "Ben": "primal_king", "Cara": "saiyan"})
    g.cmd("saiyan tree fill Cara", "tensura edit stat Cara ep max set 5000000")
    g.tell("Cara", "evolve", "elite_saiyan"); g.tell("Ben", "say", "make me an ultra ego")
    g.settled("evolution and wish at once", {"Ana": "ultra_instinct_saiyan", "Ben": "ultra_ego_saiyan", "Cara": "elite_saiyan"})
    g.tell("Ben", "say", "make me a primal king")
    g.settled("Ben goes back", {"Ana": "ultra_instinct_saiyan", "Ben": "primal_king", "Cara": "elite_saiyan"})

    # the summoner leaves in the middle and comes back
    g.tell("Ben", "rejoin")
    time.sleep(3)
    check(g.online(["Ben"], 120), "Ben comes back")
    time.sleep(6)
    g.settled("Ben rejoined", {"Ana": "ultra_instinct_saiyan", "Ben": "primal_king", "Cara": "elite_saiyan"})
    t = g.mark()
    g.tell("Ben", "say", "make me an ultra ego")
    time.sleep(2)
    check(not g.heard("Ben", "takes another path", t["Ben"]), "his ritual ended when he left: no more wishes")

    # a change out of sight, seen on the way back
    g.cmd("tp Cara 900 -60 900")
    time.sleep(4)
    g.cmd("saiyan tree set Ben ultra_ego_saiyan", "saiyan tree set Ana primal_king")
    time.sleep(3)
    g.place()
    time.sleep(3)
    g.settled("Cara returns", {"Ana": "primal_king", "Ben": "ultra_ego_saiyan", "Cara": "elite_saiyan"})

    # a player leaves with a tail and comes back without one, while the other is far away
    g.cmd("saiyan tree set Ben primal_king")
    g.settled("Ben has a tail", {"Ana": "primal_king", "Ben": "primal_king", "Cara": "elite_saiyan"})
    g.cmd("tp Cara 900 -60 900", "saiyan tree set Ben true_legendary")
    g.tell("Ben", "rejoin")
    time.sleep(3)
    check(g.online(["Ben"], 120), "Ben comes back again")
    time.sleep(4)
    g.place()
    time.sleep(3)
    g.settled("both return", {"Ana": "primal_king", "Ben": "true_legendary", "Cara": "elite_saiyan"})

    # everybody changes in the same tick, again and again
    for i in range(6):
        a, b, c = [("primal_king", "ultra_ego_saiyan", "saiyan"), ("ultra_ego_saiyan", "primal_king", "elite_saiyan")][i % 2]
        g.cmd("saiyan tree set Ana " + a, "saiyan tree set Ben " + b, "saiyan tree set Cara " + c)
        g.settled("all change %d" % (i + 1), {"Ana": a, "Ben": b, "Cara": c})
    g.tell("Cara", "shot", "6_end")
    time.sleep(3)
    print("MP server ticks: " + g.cmd("tick query").replace("\n", " "), flush=True)


FORMS = {"saiyan": "false_super_saiyan", "elite_saiyan": "super_saiyan", "super_saiyan_blood": "super_saiyan_3", "primal_saiyan": "super_saiyan_4", "legendary_saiyan": "legendary_super_saiyan",
         "divine_saiyan": "perfected_super_saiyan_blue", "primal_king": "super_saiyan_4_limit_breaker", "true_legendary": "legendary_super_saiyan_full_power", "ultra_instinct_saiyan": "true_ultra_instinct",
         "ultra_ego_saiyan": "ultra_ego", "half_saiyan": "super_saiyan_2", "hidden_potential_saiyan": "ultimate_saiyan", "beast_saiyan": "beast"}
MOVES = {"saiyan": ["saiyan_ki_blast"], "elite_saiyan": ["saiyan_ki_barrage", "sig_galick_gun"], "super_saiyan_blood": ["saiyan_kamehameha"], "primal_saiyan": ["saiyan_meteor_rush", "sig_big_bang"],
         "legendary_saiyan": ["saiyan_breaker", "sig_eraser_cannon"], "divine_saiyan": ["sig_god_kamehameha"], "primal_king": ["saiyan_dragon_fist", "sig_final_flash"],
         "true_legendary": ["saiyan_ki_sphere", "sig_gigantic_meteor"], "ultra_instinct_saiyan": ["sig_silver_kamehameha"], "ultra_ego_saiyan": ["sig_hakai"], "half_saiyan": ["sig_masenko"],
         "hidden_potential_saiyan": ["saiyan_rush", "sig_father_son"], "beast_saiyan": ["saiyan_ki_wave", "sig_beast_cannon"]}
HOLD = ("saiyan_kamehameha", "saiyan_ki_wave")
CAP = 0.40                                               # animeMultiversePvpHitCapPercent: the most one hit may take from a player


TIER = [("true_legendary primal_king ultra_instinct_saiyan ultra_ego_saiyan beast_saiyan", 2_000_000, 5_000_000), ("primal_saiyan legendary_saiyan divine_saiyan hidden_potential_saiyan", 450_000, 1_000_000),
        ("super_saiyan_blood", 200_000, 400_000), ("elite_saiyan", 60_000, 10_000), ("saiyan half_saiyan", 20_000, 1_000)]


def become(g, name, step):
    """The step, with the energy (half aura, half magicule) and the Battle Power a real player has there."""
    ep, bp = next((e, b) for steps, e, b in TIER if step in steps.split())
    g.cmd("tensura edit stat %s magicule current set 1000" % name, "tensura edit stat %s aura current set 1000" % name)          # more than the maximum is Magicule Poison
    g.cmd("saiyan tree set %s %s" % (name, step), "saiyan tree fill " + name, "saiyan awaken " + name, "saiyan bp %s set %d" % (name, bp),
          "tensura edit stat %s aura max set %d" % (name, ep // 2), "tensura edit stat %s magicule max set %d" % (name, ep // 2))


def ready(g):
    """Ana and Ben face to face, healthy, with full energy and no waits."""
    g.cmd("tp Ana 150.5 -60 150.5 0 5", "tp Ben 150.5 -60 153.5 180 5")
    for n in ("Ana", "Ben"):
        g.cmd("effect clear " + n, "effect give %s minecraft:instant_health 1 10 true" % n, "skilltest cooldowns " + n, "skilltest refill " + n, "tensura edit stat %s aura current set max" % n)
    time.sleep(0.6)


def hurts(g, name, since):
    """The health this player's screen lost, tick by tick, as shares of the full health."""
    return [float(a) / float(b) for a, b in re.findall(r"mp hurt ([\d.E-]+) of ([\d.]+)", g.clients[name].text()[since:])]


def strike(g, move, wait=1.8):
    """Ana uses the move on Ben once; what Ben loses. "hit" is a bare fist."""
    ready(g)
    t = g.mark()["Ben"]
    if move == "hit":
        g.tell("Ana", "hit", "Ben")
    else:
        g.tell("Ana", "press", move)
        if move in HOLD:
            time.sleep(2.2)
            g.tell("Ana", "release", move)
    time.sleep(wait)
    return hurts(g, "Ben", t)


def fight(g):
    g.cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "time set noon", "difficulty easy", "gamerule naturalRegeneration false", "gamerule keepInventory true")
    for n in ("Ana", "Ben"):
        g.cmd("gamemode survival " + n, "clear " + n)
    g.cmd("gamemode spectator Cara", "tp Cara 157.5 -58.5 152 90 10")

    for n in ("Ana", "Ben"):
        check("0b" in g.cmd("data get entity %s Invulnerable" % n), n + " chose a race and can be hurt")

    # every damaging move of every step, base form and best form, against a Saiyan of the same step
    for step, moves in MOVES.items():
        base = {}
        for form in ("", FORMS[step]):
            for n in ("Ana", "Ben"):
                become(g, n, step)
            if form:
                check("is now " + form in g.cmd("saiyan transform Ana " + form), "%s: Ana is in %s" % (step, form))
                time.sleep(1)
            for move in moves + ["hit"]:
                lost = []
                for _ in range(6):                       # a dodge is luck: try again
                    lost = strike(g, move)
                    if lost:
                        break
                    time.sleep(3)
                what = "%s, %s, %s" % (step, form or "base", move)
                print("MP DATA %s: hits %s, together %.0f%%" % (what, ["%.0f%%" % (100 * x) for x in lost], 100 * sum(lost)), flush=True)
                check(bool(lost), what + " hurts the other Saiyan", "no damage in 6 tries")
                check(not lost or max(lost) <= CAP + 0.01, what + " takes at most 40% in one hit", "%.0f%%" % (100 * max(lost or [0])))
                check(sum(lost) <= CAP * 1.25, what + " is no kill with one press", "%.0f%%" % (100 * sum(lost)))
                if form and lost and base.get(move):
                    a, b = max(base[move]), max(lost)
                    check(b >= min(1.25 * a, 0.36), what + " hits harder than in base", "%.1f%% in base, %.1f%% in the form" % (100 * a, 100 * b))
                elif not form:
                    base[move] = lost
            if form:
                g.cmd("saiyan transform Ana base")

    # team mates
    become(g, "Ana", "primal_king")
    become(g, "Ben", "primal_king")
    g.cmd("team add kin", "team modify kin friendlyFire false", "team join kin Ana", "team join kin Ben")
    for move in ("saiyan_ki_blast", "saiyan_ki_barrage", "saiyan_kamehameha", "saiyan_meteor_rush", "saiyan_dragon_fist", "sig_galick_gun", "sig_big_bang", "sig_final_flash", "hit"):
        lost = strike(g, move, 1.2)
        check(not lost, "a team mate is not hurt by " + move, lost)
    g.cmd("team remove kin")

    # the defensive moves
    become(g, "Ana", "ultra_ego_saiyan")
    become(g, "Ben", "ultra_ego_saiyan")
    for _ in range(5):                                  # either may dodge the other's blow: try again
        ready(g)
        t = g.mark()
        g.tell("Ben", "press", "saiyan_counter")
        time.sleep(0.3)
        g.tell("Ana", "hit", "Ben")
        time.sleep(1.5)
        if hurts(g, "Ana", t["Ana"]):
            break
    check(bool(hurts(g, "Ana", t["Ana"])), "Counter answers a player's blow", hurts(g, "Ben", t["Ben"]))
    become(g, "Ana", "elite_saiyan")
    become(g, "Ben", "half_saiyan")
    bare = strike(g, "saiyan_ki_blast")
    time.sleep(3)
    ready(g)
    t = g.mark()
    g.tell("Ben", "press", "saiyan_ki_barrier")
    time.sleep(0.4)
    g.tell("Ana", "press", "saiyan_ki_blast")
    time.sleep(1.5)
    check(sum(hurts(g, "Ben", t["Ben"])) < sum(bare), "Ki Barrier soaks a Ki Blast", (bare, hurts(g, "Ben", t["Ben"])))

    def walked():
        ready(g)
        z = lambda: float(re.search(r"([-\d.]+)d", g.cmd("data get entity Ben Pos[2]")).group(1))
        g.cmd("tp Ben 150.5 -60 156.5 0 5")
        return z

    become(g, "Ana", "divine_saiyan")
    become(g, "Ben", "divine_saiyan")
    z = walked()
    g.tell("Ana", "press", "saiyan_god_bind")
    time.sleep(0.3)
    a = z()
    g.tell("Ben", "walk", "on")
    time.sleep(0.8)
    held = z() - a
    g.tell("Ben", "walk", "off")
    time.sleep(6)
    z = walked()
    a = z()
    g.tell("Ben", "walk", "on")
    time.sleep(0.8)
    free = z() - a
    g.tell("Ben", "walk", "off")
    check(held < free * 0.5, "God Bind holds a player", "bound %.1f blocks, free %.1f blocks" % (held, free))
    time.sleep(5)

    # a real fight, both sides with everything, until one falls
    become(g, "Ana", "primal_king")
    become(g, "Ben", "ultra_ego_saiyan")
    ready(g)
    t, start, n = g.mark(), time.time(), 0
    own = {"Ana": ["saiyan_ki_blast", "sig_galick_gun", "saiyan_ki_barrage", "sig_big_bang", "sig_final_flash", "saiyan_meteor_rush", "saiyan_dragon_fist"],
           "Ben": ["saiyan_ki_blast", "sig_galick_gun", "saiyan_ki_barrage", "sig_god_kamehameha", "saiyan_counter", "sig_hakai"]}
    fell = []
    while not fell and time.time() - start < 90:
        g.cmd("tp Ana 150.5 -60 150.5 0 5", "tp Ben 150.5 -60 153.5 180 5")          # the blows throw them apart
        time.sleep(0.2)
        for a, b in (("Ana", "Ben"), ("Ben", "Ana")):
            g.tell(a, "press", own[a][n % len(own[a])])
            g.tell(a, "hit", b)
        n += 1
        if n <= 4:
            time.sleep(0.15)
            g.tell("Cara", "shot", "fight_%d" % n)
        time.sleep(0.6)
        fell = [x for x in ("Ana", "Ben") if g.heard(x, "mp died", t[x])]
    print("MP DATA duel: %s fell after %.0f s" % (" and ".join(fell) or "nobody", time.time() - start), flush=True)
    for x in ("Ana", "Ben"):
        print("MP DATA duel: %s lost %s" % (x, ["%.0f%%" % (100 * h) for h in hurts(g, x, t[x])]), flush=True)
    check(bool(fell), "the duel ends")
    time.sleep(3)
    g.tell("Cara", "shot", "fight_end")
    ready(g)
    time.sleep(3)
    g.settled("after the duel", {"Ana": "primal_king", "Ben": "ultra_ego_saiyan"})
    print("MP server ticks: " + g.cmd("tick query").replace("\n", " "), flush=True)


def mobs(g):
    """Every damaging move of a fresh Saiyan (Ki never woken, the step's own aura) on a calm, a neutral and a hostile creature, and a pet."""
    g.cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "difficulty easy", "gamemode survival Ana", "clear Ana")
    big = "{NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"foe\"],Health:1000000f,attributes:[{id:\"minecraft:generic.max_health\",base:1000000d}]%s}"
    owned = ",Tame:1b,Owner:[I;%s]" % re.search(r"\[I; ?([-\d, ]+)\]", g.cmd("data get entity Ana UUID"))[1].replace(" ", "")
    g.cmd("tp Ana 150.5 -60 150.5 0 5")
    time.sleep(6)                                           # the ground there loads

    def left():
        m = re.search(r"data: ([\d.E+]+)f", g.cmd("data get entity @e[tag=foe,limit=1] Health"))
        return float(m[1]) if m else 0.0                    # gone = killed

    for step, moves in MOVES.items():
        g.cmd("saiyan race Ana off", "saiyan tree set Ana " + step)
        time.sleep(1.5)
        for move in moves:
            for mob in ("cow", "villager", "iron_golem", "zombie", "wolf"):
                g.cmd("tp @e[tag=foe] 150.5 -300 150.5", "kill @e[tag=foe]", "tp Ana 150.5 -60 150.5 0 5", "summon minecraft:%s 150.5 -60 153.5 %s" % (mob, big % (owned if mob == "wolf" else "")), "skilltest cooldowns Ana", "skilltest refill Ana", "tensura edit stat Ana aura current set max")
                time.sleep(0.5)
                before = left()
                check(before > 0, "a %s stands there" % mob) if before <= 0 else None
                g.tell("Ana", "press", move)
                if move in HOLD:
                    time.sleep(2.2)
                    g.tell("Ana", "release", move)
                time.sleep(1.3)
                lost = before - left()
                print("MP DATA %s, %s on %s: %.1f" % (step, move, mob, lost), flush=True)
                check(lost == 0 if mob == "wolf" else lost > 0, "%s, %s %s a %s" % (step, move, "leaves alone" if mob == "wolf" else "hurts", "pet wolf" if mob == "wolf" else mob), "%.1f" % lost)


def main():
    global NAMES
    if "mobs" in sys.argv:
        NAMES = ("Ana",)
    shutil.rmtree(MP, ignore_errors=True)
    os.makedirs(MP)
    client_cmd, client_env = capture("runClient", ["-Pclientshot"], os.path.join(ROOT, "run", "client"))
    server_cmd, server_env = capture("runServer", [], os.path.join(ROOT, "run", "server"))
    sdir = os.path.join(MP, "server")
    os.makedirs(sdir)
    shutil.copytree(os.path.join(ROOT, "run", "client", "mods"), os.path.join(sdir, "mods"))
    open(os.path.join(sdir, "eula.txt"), "w").write("eula=true\n")
    open(os.path.join(sdir, "server.properties"), "w").write(
        "online-mode=false\nenforce-secure-profile=false\nserver-ip=127.0.0.1\nenable-rcon=true\nrcon.port=%d\nrcon.password=%s\nbroadcast-rcon-to-ops=false\nspawn-protection=0\nview-distance=4\nsimulation-distance=4\n"
        "max-tick-time=-1\nspawn-monsters=false\nspawn-animals=true\nlevel-type=minecraft\\:flat\ngenerate-structures=false\nallow-flight=true\n" % (RCON_PORT, PASSWORD))
    log = open(os.path.join(sdir, "out.log"), "w")
    server = subprocess.Popen([server_cmd[0], "-Xmx3g"] + server_cmd[1:], cwd=sdir, env=server_env, stdin=subprocess.PIPE, stdout=log, stderr=log)
    clients = {}
    try:
        rcon, end = Rcon("127.0.0.1", RCON_PORT, PASSWORD), time.time() + 600
        while True:
            try:
                rcon.connect()
                break
            except OSError:
                if time.time() > end or server.poll() is not None:
                    raise SystemExit("the server did not start, see " + log.name)
                time.sleep(3)
        for n in NAMES:                                  # one after the other: loading is the heavy part
            clients[n] = Client(n, client_cmd, client_env)
            g = Game(rcon, clients)
            if not g.online([n]):
                raise SystemExit("%s did not join, see %s" % (n, clients[n].log))
            print("MP %s joined" % n, flush=True)
        time.sleep(8)
        (fight if "fight" in sys.argv else mobs if "mobs" in sys.argv else play)(g)
    finally:
        for c in clients.values():
            c.proc.kill()
        server.kill()
    print("MP %d passed, %d failed" % (passed, len(failed)))
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
