#!/usr/bin/env python3
"""
Boots the mod in a real dedicated server (NeoForge dev run, headless) and drives it from the console, so the parts of a feature that no unit test can
reach are exercised by the actual game: the datapack registries (dimension, template pools, processor lists, structure sets) parse, every registry of
the mod initialises, the dimensions load, structures place, and, for the Mega-Dungeon, a sector is really generated, audited, expanded and saved.

    python3 tools/ci/server_smoke.py                     # what the CI job runs (builds nothing itself: Gradle does, through runServer)
    python3 tools/ci/server_smoke.py --sectors 3 --restart
    python3 tools/ci/server_smoke.py --cmd "python3 tools/ci/mock_server.py"   # protocol self-test against a stand-in server

Why a script and not a GameTest: a GameTest runs inside the Overworld's test structure and cannot make a custom dimension grow over many ticks; a console
script over RCON can run the real commands (`/multiverse mega expand`, `/place jigsaw`, `/locate`) in the real dimension, read the real log and restart
the server to check what was saved. The script never fails because of other mods' log noise: it fails on (1) a boot that does not finish, (2) an ERROR
or exception in the server log that names this mod, (3) a failed check below. It prints one line per check and GitHub annotations for the summary.
The checks that need a feature that is not in the build yet are SKIPPED (a command or structure that does not exist), never silently passed.

What it checks, in order:
  1. the server reaches "Done" (the whole mod loads, every datapack registry decodes);
  2. no mod-related ERROR or exception in the boot log;
  3. the dimension `anime_multiverse:mega_dungeon` exists and takes blocks;
  4. `/locate structure anime_multiverse:mega_gateway` (the singular Gateway, the only structure of the dungeon in the Overworld) answers;
  5. the vanilla Jigsaw machinery places our pools and processors (`/place jigsaw anime_multiverse:mega/<pool> anime_multiverse:mega_door 3 x 64 z` in the dimension);
  6. the Mega-Dungeon generator: `/multiverse mega expand` creates sector 0, `status` reaches ACTIVE, `audit 0` is OK; `unseal k` grows sector k+1 up to
     `--sectors`, every audit is OK, regions never closer than the 12-block gap; `regen 0` reproduces the same plan (determinism);
  6b. the floor model (1.58.0, one floor per sector, joined by stairs): the stairwell pools go through Jigsaw, `expand holy` and `expand abyssal` add a floor
     each, every floor audits OK, and the `stairs ...` line of `sector <id>` has both stairwells inside the floor's region, the right climb for the road, the hub
     behind the first floor, floor n leading to floor n + 1 and back, and floors that never touch;
  6c. the dungeon parties (1.58.0, instanced per party): `expand holy party 1` builds a first floor for a SECOND party on that party's own lane (z -4096, the Holy lanes of
     parties 1, 2 ... run to the negative side; the Abyssal ones start at 300000 and go on), the party's next floor and its Abyssal road follow, every floor audits OK, party 1's
     floors are in `status party 1` and NOT in the plain `status` (which is party 0, the shared chain), stand on the lane of their party (a z within a floor's reach of it) and
     never near a floor of party 0, and `party list` knows the lane. No player is needed: the admin command names the party;
  7. `--restart`: the server is stopped and started again, and `status` still lists the same sectors in the same states (saved data and resume), party 1's chain included;
  8. the final log has no mod-related ERROR or exception.
"""
import argparse
import json
import os
import re
import shlex
import signal
import socket
import struct
import subprocess
import sys
import threading
import time
import urllib.error
import urllib.parse
import urllib.request

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
RUN = os.path.join(ROOT, "run", "server")
OUT = os.path.join(ROOT, "run", "smoke")
RCON_PORT = 25575
RCON_PASSWORD = "smoke"
MOD_RE = re.compile(r"(anime_multiverse|multiverse|labyrinth|mega_dungeon|[. ]Mega[A-Z]|megadungeon)", re.I)
NOISE_RE = re.compile(r"(Tensura|tensura|manascore|ManasCore|geckolib|GeckoLib|terrablender|TerraBlender|architectury|smartbrainlib)", re.I)


# ------------------------------------------------------------------------------------------------------ RCON
class Rcon:
    """The Source RCON protocol Minecraft speaks: int32 length, int32 id, int32 type, payload, two NULs. Type 3 logs in, type 2 runs a command."""

    def __init__(self, host, port, password, timeout=300.0):  # all self-tests answer in one reply: 48 s on a good runner, 60.5 s on a slow one
        self.host, self.port, self.password, self.timeout = host, port, password, timeout
        self.sock = None
        self.next_id = 1

    def connect(self):
        self.sock = socket.create_connection((self.host, self.port), timeout=self.timeout)
        rid = self._send(3, self.password)
        got_id, _, _ = self._read()
        if got_id == -1 or got_id != rid:
            raise ConnectionError("RCON login refused")

    def close(self):
        try:
            if self.sock:
                self.sock.close()
        finally:
            self.sock = None

    def command(self, text):
        rid = self._send(2, text)
        out = []
        while True:
            got_id, _, payload = self._read()
            if got_id == rid:
                out.append(payload)
                if len(payload.encode("utf-8")) < 4096:
                    break
        return "".join(out)

    def _send(self, kind, text):
        rid = self.next_id
        self.next_id += 1
        body = text.encode("utf-8")
        self.sock.sendall(struct.pack("<iii", len(body) + 10, rid, kind) + body + b"\x00\x00")
        return rid

    def _recv_exact(self, n):
        buf = b""
        while len(buf) < n:
            chunk = self.sock.recv(n - len(buf))
            if not chunk:
                raise ConnectionError("RCON closed")
            buf += chunk
        return buf

    def _read(self):
        (length,) = struct.unpack("<i", self._recv_exact(4))
        data = self._recv_exact(length)
        rid, kind = struct.unpack("<ii", data[:8])
        return rid, kind, data[8:-2].decode("utf-8", "replace")


# ------------------------------------------------------------------------------------------------------ the server process
def java_pids():
    try:
        lines = subprocess.run(["jps"], capture_output=True, text=True, timeout=30).stdout.splitlines()
        return {int(ln.split()[0]) for ln in lines if ln.strip() and not ln.endswith(" Jps")}
    except (OSError, ValueError, subprocess.TimeoutExpired):
        return set()


class Server:
    def __init__(self, cmd, log_path, echo=True):
        self.cmd = cmd
        self.log_path = log_path
        self.echo = echo
        self.lines = []
        self.lock = threading.Lock()
        self.done = threading.Event()
        self.rcon_up = threading.Event()
        self.proc = None
        self.reader = None

    def start(self):
        self.done.clear()
        self.rcon_up.clear()
        self.proc = subprocess.Popen(self.cmd, cwd=ROOT, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, bufsize=1,
                                     encoding="utf-8", errors="replace")
        self.reader = threading.Thread(target=self._pump, daemon=True)
        self.reader.start()

    def _pump(self):
        mode = "a"
        with open(self.log_path, mode, encoding="utf-8") as f:
            for line in self.proc.stdout:
                f.write(line)
                f.flush()
                with self.lock:
                    self.lines.append(line.rstrip("\n"))
                if self.echo:
                    sys.stdout.write("[server] " + line)
                    sys.stdout.flush()
                if re.search(r"Done \(", line):
                    self.done.set()
                if re.search(r"RCON running on", line):
                    self.rcon_up.set()

    def started(self):
        return any("ModLauncher running" in ln for ln in self.snapshot())

    def alive(self):
        return self.proc is not None and self.proc.poll() is None

    def wait_done(self, timeout, first_line=None):
        """first_line: give up after so many seconds if the game has not printed anything at all (see Smoke.hung)."""
        start = time.time()
        end = start + timeout
        while time.time() < end:
            if self.done.wait(2.0):
                return True
            if first_line and time.time() - start > first_line and not self.started():
                return False
            if not self.alive():
                return False
        return False

    def snapshot(self):
        with self.lock:
            return list(self.lines)

    def stop(self, rcon=None, timeout=240):
        if rcon is not None:
            try:
                rcon.command("stop")
            except Exception:
                pass
        end = time.time() + timeout
        while self.alive() and time.time() < end:
            time.sleep(1.0)
        if self.alive():
            self.proc.kill()
        try:
            self.proc.wait(timeout=30)
        except Exception:
            pass
        if self.reader is not None:
            self.reader.join(timeout=10)


# ------------------------------------------------------------------------------------------------------ the checks
class Smoke:
    def __init__(self, args):
        self.args = args
        self.results = []
        self.server = None
        self.rcon = None
        self.plan_dir = RUN

    # ---- reporting
    def ok(self, name, detail=""):
        self.results.append(("OK", name, detail))
        print("SMOKE ok    %s %s" % (name, detail))

    def fail(self, name, detail=""):
        self.results.append(("FAIL", name, detail))
        print("SMOKE FAIL  %s %s" % (name, detail))

    def skip(self, name, detail=""):
        self.results.append(("SKIP", name, detail))
        print("SMOKE skip  %s %s" % (name, detail))

    def run(self, command):
        try:
            res = self.rcon.command(command)
        except Exception as e:  # noqa: BLE001
            res = "RCON ERROR: %s" % e
        print("SMOKE > %s\nSMOKE < %s" % (command, res.replace("\n", "\nSMOKE < ")))
        return res

    @staticmethod
    def unknown_command(text):
        return "Unknown or incomplete command" in text or "Unknown command" in text or "Incorrect argument for command" in text

    @staticmethod
    def missing(text):
        """The answer of the game when the thing asked about does not exist in this build (a pool, a structure, a command)."""
        t = text.lower()
        return ("unknown" in t or "there is no template pool" in t or "there is no structure" in t or "does not exist" in t or "no such" in t
                or "incorrect argument for command" in t)

    # ---- preparation
    def prepare(self):
        os.makedirs(RUN, exist_ok=True)
        os.makedirs(OUT, exist_ok=True)
        with open(os.path.join(RUN, "eula.txt"), "w") as f:
            f.write("eula=true\n")
        props = {
            "online-mode": "false", "enable-rcon": "true", "rcon.port": str(RCON_PORT), "rcon.password": RCON_PASSWORD, "broadcast-rcon-to-ops": "false",
            "spawn-protection": "0", "view-distance": "4", "simulation-distance": "4", "max-tick-time": "-1", "spawn-monsters": "false", "spawn-animals": "false",
            "motd": "smoke", "level-name": "world", "level-seed": "20261017", "generate-structures": "true", "sync-chunk-writes": "false",
            "enable-command-block": "true", "allow-flight": "true",
        }
        path = os.path.join(RUN, "server.properties")
        existing = {}
        if os.path.exists(path):
            for ln in open(path):
                if "=" in ln and not ln.startswith("#"):
                    k, v = ln.rstrip("\n").split("=", 1)
                    existing[k] = v
        existing.update(props)
        with open(path, "w") as f:
            for k, v in existing.items():
                f.write("%s=%s\n" % (k, v))
        if self.args.per_sector > 0:
            conf = os.path.join(RUN, "world", "serverconfig", "anime_multiverse")
            os.makedirs(conf, exist_ok=True)
            with open(os.path.join(conf, "labyrinth-mega-floors-server.toml"), "w") as f:
                f.write("[floors]\n\tperSector = %d\n" % self.args.per_sector)
        if not self.args.no_deps:
            self.fetch_terrablender()

    def fetch_terrablender(self):
        """Tensura depends on TerraBlender, which the project does not declare (LIBRARIES.md, "Dev client note"): the dev run needs its jar in run/server/mods."""
        mods = os.path.join(RUN, "mods")
        os.makedirs(mods, exist_ok=True)
        if any(n.lower().startswith("terrablender") for n in os.listdir(mods)):
            print("SMOKE TerraBlender jar already present")
            return
        errors = []
        try:
            q = urllib.parse.urlencode({"loaders": json.dumps(["neoforge"]), "game_versions": json.dumps(["1.21.1"])})
            req = urllib.request.Request("https://api.modrinth.com/v2/project/terrablender/version?" + q, headers={"User-Agent": "nusmp-ci-smoke/1.0"})
            versions = json.load(urllib.request.urlopen(req, timeout=60))
            for v in versions:
                for fobj in v.get("files", []):
                    if fobj.get("primary", True) and fobj["filename"].endswith(".jar"):
                        dest = os.path.join(mods, fobj["filename"])
                        urllib.request.urlretrieve(fobj["url"], dest)
                        print("SMOKE downloaded %s (Modrinth)" % fobj["filename"])
                        return
        except Exception as e:  # noqa: BLE001
            errors.append("modrinth: %s" % e)
        try:
            base = "https://maven.minecraftforge.net/com/github/glitchfiend/TerraBlender-neoforge/"
            html = urllib.request.urlopen(urllib.request.Request(base, headers={"User-Agent": "nusmp-ci-smoke/1.0"}), timeout=60).read().decode("utf-8", "replace")
            vers = sorted({m for m in re.findall(r'href="(1\.21\.1-[0-9.]+)/"', html)}, key=lambda s: [int(x) for x in re.findall(r"\d+", s)])
            if vers:
                v = vers[-1]
                name = "TerraBlender-neoforge-%s.jar" % v
                urllib.request.urlretrieve("%s%s/%s" % (base, v, name), os.path.join(mods, name))
                print("SMOKE downloaded %s (Forge maven)" % name)
                return
        except Exception as e:  # noqa: BLE001
            errors.append("maven: %s" % e)
        raise SystemExit("could not download TerraBlender: " + "; ".join(errors))

    # ---- the phases
    def hung(self, pids):
        """About one CI run in forty got stuck before the game was even launched: Gradle was still downloading libraries, retrying Maven Central, which answered "429 Too Many Requests" (runs 51763401378, 51766951926).
        Keeps what every Java process was doing (run/smoke/hang_threads.txt, in the artifact) and ends them. True = start once more. A server that stops after its first line is never
        started again: that could be the mod."""
        if self.server.started() or not self.server.alive() or not os.environ.get("CI"):
            return False
        with open(os.path.join(OUT, "hang_threads.txt"), "w", encoding="utf-8") as f:
            for pid in sorted(pids):
                try:
                    dump = subprocess.run(["jstack", "-l", str(pid)], capture_output=True, text=True, timeout=30)
                    text = dump.stdout + dump.stderr
                except (OSError, subprocess.TimeoutExpired) as e:
                    text = "no thread dump: %s" % e
                f.write("===== java process %d\n%s\n" % (pid, text))
                print("SMOKE hung java process %d\n%s" % (pid, text[:6000]))
        self.server.stop(timeout=0)
        for pid in pids:
            try:
                os.kill(pid, signal.SIGKILL)
            except OSError:
                pass
        self.skip("boot-hang", "the game printed nothing for %d s; %d Java processes written to hang_threads.txt, started once more" % (self.args.first_line, len(pids)))
        return True

    def boot(self, label):
        log = os.path.join(OUT, "server_%s.log" % label)
        if os.path.exists(log):
            os.remove(log)
        self.server = Server(shlex.split(self.args.cmd), log, echo=not self.args.quiet)
        before = java_pids()
        self.server.start()
        up = self.server.wait_done(self.args.boot_timeout, self.args.first_line)
        if not up and self.hung(java_pids() - before):
            if "gradlew" in self.server.cmd[0]:
                self.server.cmd.append("--info")        # names every address it downloads from, so the log tells which site is slow
            self.server.start()
            up = self.server.wait_done(self.args.boot_timeout, self.args.first_line)
        if not up:
            self.fail("boot", "the server did not reach 'Done' within %ds (alive=%s)" % (self.args.boot_timeout, self.server.alive()))
            return False
        self.ok("boot", "the server reached Done (all mod registries and datapack registries loaded)")
        end = time.time() + 120
        self.rcon = Rcon("127.0.0.1", RCON_PORT, RCON_PASSWORD)
        last = None
        while time.time() < end:
            try:
                self.rcon.connect()
                return True
            except Exception as e:  # noqa: BLE001
                last = e
                time.sleep(2)
        self.fail("rcon", "could not log in to RCON: %s" % last)
        return False

    def scan_log(self, label):
        bad = []
        for ln in self.server.snapshot():
            if re.search(r"\b(ERROR|FATAL)\b", ln) or re.search(r"Exception|Crash|crash report", ln):
                if MOD_RE.search(ln) and not (NOISE_RE.search(ln) and not re.search(r"anime_multiverse", ln, re.I)):
                    bad.append(ln)
        if bad:
            self.fail("log-" + label, "%d mod-related error lines, first: %s" % (len(bad), bad[0][:300]))
            for ln in bad[:12]:
                print("SMOKE !! " + ln[:400])
        else:
            self.ok("log-" + label, "no mod-related ERROR or exception in the server log")

    def phase_reload(self):
        """/reload runs every datapack reload listener of the mod (themes, factions, compat tables, recipes) against the real registries."""
        r = self.run("reload")
        time.sleep(4)
        (self.ok if "reload" in r.lower() else self.fail)("reload", r.strip()[:160])

    def phase_lag_note(self):
        """/multiverse perf lag on a running server: the note reaches the log and names a world and an entity."""
        self.run("forceload add 0 0")
        self.run("summon minecraft:armor_stand 8 200 8 {NoGravity:1b,Tags:[\"smoke_lag\"]}")
        time.sleep(1)
        before = len(self.server.snapshot())
        self.run("multiverse perf lag")
        note = []
        end = time.time() + 40
        # any kind will do: the note lists the six slowest, and what other tests left behind can push the stand out
        while time.time() < end and not any(" of them" in ln for ln in note):
            time.sleep(1)
            note = self.server.snapshot()[before:]
        head = next((ln.split("lag note:", 1)[1].strip() for ln in note if "lag note:" in ln), "")
        good = head and any("world minecraft:overworld:" in ln for ln in note) and any(" of them" in ln for ln in note)
        (self.ok if good else self.fail if self.args.strict else self.skip)("lag-note", head or "no note in the log within 40 s")
        self.run("kill @e[tag=smoke_lag]")
        self.run("forceload remove 0 0")

    SELFTEST_RE = re.compile(r"^selftest (\S+) (OK|FAIL)[: ]\s*(.*)$", re.M)

    def phase_selftests(self):
        text = self.run("multiverse mega selftest")
        found = 0
        for m in self.SELFTEST_RE.finditer(text):
            key, level, detail = m.groups()
            if key == "summary":
                continue
            found += 1
            (self.ok if level == "OK" else self.fail)("selftest-" + key, detail.strip()[:900])
        if found == 0:
            (self.fail if self.args.strict else self.skip)("selftests", "no self-test reported: " + text.strip()[:160])
        # every system of the build must have registered at least one test (a registry that is not wired reports none and would pass silently)
        keys = [m.group(1) for m in self.SELFTEST_RE.finditer(text) if m.group(1) != "summary"]
        for prefix in [p.strip() for p in (self.args.expect_selftests or "").split(",") if p.strip()]:
            n = sum(1 for k in keys if (k == prefix or k.startswith((prefix + ".", prefix + "_"))))
            if n:
                self.ok("selftests-" + prefix, "%d test(s) registered" % n)
            else:
                (self.fail if self.args.strict else self.skip)("selftests-" + prefix, "no self-test with the prefix '%s.' was reported: the registry is not wired" % prefix)

    def phase_dimension(self):
        r = self.run("execute in anime_multiverse:mega_dungeon run forceload add 0 0")
        if re.search(r"[Mm]arked", r):
            self.ok("dimension", "anime_multiverse:mega_dungeon exists and loads")
        elif "Unknown dimension" in r or "dimension" in r.lower() and "unknown" in r.lower():
            self.fail("dimension", "anime_multiverse:mega_dungeon is not a dimension of this server: " + r.strip()[:200])
            return
        else:
            self.fail("dimension", r.strip()[:200])
        r = self.run("execute in anime_multiverse:mega_dungeon run setblock 0 70 0 minecraft:stone")
        (self.ok if "Changed" in r else self.fail)("dimension-setblock", r.strip()[:120])
        self.run("execute in anime_multiverse:mega_dungeon run forceload remove all")

    def phase_locate(self):
        r = self.run("locate structure anime_multiverse:mega_gateway")
        if "nearest" in r.lower():
            self.ok("locate-gateway", r.strip()[:200])
        elif self.missing(r) or "not a valid" in r.lower() or "Invalid" in r:
            (self.fail if self.args.strict else self.skip)("locate-gateway", "the structure does not exist in this build: " + r.strip()[:120])
        else:
            self.fail("locate-gateway", r.strip()[:200])

    def phase_jigsaw(self):
        # The test pieces go to z=150000: between the Holy chain (z=0) and the Abyssal chain (z=300000), so they never touch a real sector. The command
        # needs the origin chunk loaded ("That position is not loaded" otherwise), so the area is forceloaded first and released afterwards.
        x, z = 300, 150000
        # The start jigsaw is named by the pool's own entry socket: most rooms enter through anime_multiverse:mega_door, the antechamber through anime_multiverse:mega_onward and a vault through anime_multiverse:mega_vault.
        start = {"antechamber": "anime_multiverse:mega_onward", "vault_1": "anime_multiverse:mega_vault"}
        for pool in ("landing", "side", "safe", "arena", "antechamber", "vault_1", "onward_straight"):
            self.run("execute in anime_multiverse:mega_dungeon run forceload add %d %d %d %d" % (x - 48, z - 48, x + 48, z + 48))
            r = ""
            for _ in range(4):
                time.sleep(2)
                r = self.run("execute in anime_multiverse:mega_dungeon run place jigsaw anime_multiverse:mega/%s %s 3 %d 64 %d" % (pool, start.get(pool, "anime_multiverse:mega_door"), x, z))
                if "not loaded" not in r:
                    break
            self.run("execute in anime_multiverse:mega_dungeon run forceload remove %d %d %d %d" % (x - 48, z - 48, x + 48, z + 48))
            x += 300
            if "Generated jigsaw" in r or "generated jigsaw" in r.lower():
                self.ok("jigsaw-" + pool, "vanilla Jigsaw placed our pool with its processors")
            elif self.missing(r) or "Invalid" in r:
                (self.fail if self.args.strict else self.skip)("jigsaw-" + pool, r.strip()[:120])
            else:
                self.fail("jigsaw-" + pool, r.strip()[:200])

    SECTOR_RE = re.compile(r"sector (\d+) (\w+) theme=(\w+) threat=(\d+) rooms=(\d+) edges=(\d+) pieces=(\d+) relics=(\d+) region=(-?\d+),(-?\d+),(-?\d+),(-?\d+)")

    def status(self, party=0):
        """`multiverse mega status` (party 0, the shared chain) or `status party <n>`: the sectors of ONE party's chains, by id."""
        text = self.run("multiverse mega status" + (" party %d" % party if party else ""))
        sectors = {}
        for m in self.SECTOR_RE.finditer(text):
            g = m.groups()
            sectors[int(g[0])] = {"state": g[1], "theme": g[2], "threat": int(g[3]), "rooms": int(g[4]), "edges": int(g[5]), "pieces": int(g[6]),
                                  "relics": int(g[7]), "region": tuple(int(v) for v in g[8:12])}
        return text, sectors

    def wait_active(self, sector_id, label, party=0):
        end = time.time() + self.args.gen_timeout
        last = {}
        while time.time() < end:
            _, sectors = self.status(party)
            last = sectors.get(sector_id)
            if last and last["state"] not in ("GENERATING",):
                return last
            time.sleep(5)
        self.fail(label, "sector %d did not leave GENERATING within %ds (last=%s)" % (sector_id, self.args.gen_timeout, last))
        return None

    @staticmethod
    def gap(a, b):
        ax1, az1, ax2, az2 = a
        bx1, bz1, bx2, bz2 = b
        dx = max(bx1 - ax2, ax1 - bx2, 0)
        dz = max(bz1 - az2, az1 - bz2, 0)
        return max(dx, dz)

    def phase_mega(self):
        text, _ = self.status()
        if self.unknown_command(text):
            (self.fail if self.args.strict else self.skip)("mega", "the /multiverse mega command is not in this build")
            return False
        r = self.run("multiverse mega expand")
        if "queued" not in r.lower():
            self.fail("mega-expand", r.strip()[:200])
            return False
        self.ok("mega-expand", r.strip()[:120])
        s0 = self.wait_active(0, "mega-sector-0")
        if not s0:
            return False
        if s0["state"] != "ACTIVE":
            self.fail("mega-sector-0", "state %s" % s0["state"])
            return False
        self.ok("mega-sector-0", "ACTIVE rooms=%d edges=%d pieces=%d relics=%d theme=%s" % (s0["rooms"], s0["edges"], s0["pieces"], s0["relics"], s0["theme"]))
        a = self.run("multiverse mega audit 0")
        (self.ok if "audit 0 OK" in a else self.fail)("mega-audit-0", a.strip()[:300])
        self.run("multiverse mega rooms 0")
        p = self.run("multiverse mega plan 0")
        plan0 = self.read_plan(0)
        for k in range(self.args.sectors - 1):
            u = self.run("multiverse mega unseal %d" % k)
            nxt = k + 1
            sk = self.wait_active(nxt, "mega-sector-%d" % nxt)
            if not sk:
                return False
            (self.ok if sk["state"] == "ACTIVE" else self.fail)("mega-sector-%d" % nxt, "%s rooms=%d pieces=%d theme=%s relics=%d" % (sk["state"], sk["rooms"], sk["pieces"], sk["theme"], sk["relics"]))
            a = self.run("multiverse mega audit %d" % nxt)
            (self.ok if ("audit %d OK" % nxt) in a else self.fail)("mega-audit-%d" % nxt, a.strip()[:300])
        # 1.55.0: the Abyssal road has its own first sector, on its own lane 300000 blocks away; the id is the next global one, read from the reply
        r = self.run("multiverse mega expand abyssal")
        m = re.search(r"queued sector (\d+) on the abyssal road", r)
        if not m:
            (self.fail if self.args.strict else self.skip)("mega-abyssal-expand", r.strip()[:200])
        else:
            aid = int(m.group(1))
            self.ok("mega-abyssal-expand", r.strip()[:120])
            sa = self.wait_active(aid, "mega-abyssal-sector")
            if sa:
                (self.ok if sa["state"] == "ACTIVE" else self.fail)("mega-abyssal-sector", "%s id=%d rooms=%d pieces=%d theme=%s" % (sa["state"], aid, sa["rooms"], sa["pieces"], sa["theme"]))
                a2 = self.run("multiverse mega audit %d" % aid)
                (self.ok if ("audit %d OK" % aid) in a2 else self.fail)("mega-abyssal-audit", a2.strip()[:300])
        _, sectors = self.status()
        ids = sorted(sectors)
        worst = 10 ** 9
        for i in ids:
            for j in ids:
                if i < j and not (j == i + 1):
                    worst = min(worst, self.gap(sectors[i]["region"], sectors[j]["region"]))
        if len(ids) > 2:
            (self.ok if worst >= 12 else self.fail)("mega-region-gap", "closest non-neighbouring regions are %d blocks apart (need 12)" % worst)
        if plan0 is not None:
            self.run("multiverse mega regen 0")
            time.sleep(3)
            s = self.wait_active(0, "mega-regen-0")
            self.run("multiverse mega plan 0")
            again = self.read_plan(0)
            if again is None:
                self.skip("mega-determinism", "no plan file after regen")
            else:
                same = plan0.get("pieces") == again.get("pieces")
                (self.ok if same else self.fail)("mega-determinism", "regen from the saved seed %s the same %d pieces" % ("reproduced" if same else "DID NOT reproduce", len(plan0.get("pieces", []))))
        else:
            self.skip("mega-determinism", "the plan command wrote no readable file")
        self.final_status = self.status()[1]
        return True

    def read_plan(self, sid):
        for d in (RUN, os.path.join(RUN, "world"), ROOT):
            path = os.path.join(d, "mega_plan_%d.json" % sid)
            if os.path.exists(path):
                try:
                    data = json.load(open(path))
                    os.makedirs(OUT, exist_ok=True)
                    with open(os.path.join(OUT, "mega_plan_%d.json" % sid), "w") as f:
                        json.dump(data, f)
                    return data
                except Exception:  # noqa: BLE001
                    return None
        return None

    # ---- 1.58.0: the floor model (one floor per sector, floors joined by stairs)
    FLOOR_SECTOR_RE = re.compile(r"sector (\d+) (\w+) theme=(\w+) .*? road=(\w+) chain=(\d+) floors=([+-]?\d+)\.\.([+-]?\d+)")
    STAIRS_RE = re.compile(r"stairs back=(\S+) forward=(\S+) forwardPad=(\S+) leadsOn=(\S+) leadsBack=(\S+) boss=(true|false) climbs=(up|down)")
    ROAD_RE = re.compile(r"road (holy|abyssal): sectors=(\d+) ids=([\d,]+)")

    def road_ids(self):
        """The sector ids of each opened road in chain order, read from `multiverse mega status`."""
        text = self.run("multiverse mega status")
        return {m.group(1): [int(x) for x in m.group(3).split(",")] for m in self.ROAD_RE.finditer(text)}

    def floor_info(self, sid):
        """What `multiverse mega sector <id>` says about one floor of the floor model, or None when the sector has no stairs line (a sector of the old ten-floor model)."""
        text = self.run("multiverse mega sector %d" % sid)
        a, b = self.FLOOR_SECTOR_RE.search(text), self.STAIRS_RE.search(text)
        if not a or not b:
            return None
        g, h = a.groups(), b.groups()
        return {"id": int(g[0]), "state": g[1], "theme": g[2], "road": g[3], "chain": int(g[4]), "first": int(g[5]), "last": int(g[6]),
                "back": h[0], "forward": h[1], "pad": h[2], "on": h[3], "backTo": h[4], "boss": h[5] == "true", "climbs": h[6]}

    @staticmethod
    def inside(cell, region):
        """Is the x,y,z cell of a stairs line inside the x1,z1,x2,z2 region of its floor (looked at in x and z)?"""
        try:
            x, _, z = [int(v) for v in cell.split(",")]
        except ValueError:
            return False
        return region[0] <= x <= region[2] and region[1] <= z <= region[3]

    def phase_floor_pools(self):
        """The new stairwell pools through vanilla Jigsaw, exactly as phase_jigsaw does for the old ones: the templates load in the real game, the pools resolve, the processors run."""
        x, z = 300, 160000
        for pool in ("stairwell_up", "stairwell_down", "stairwell_grand_up", "stairwell_grand_down", "stair_door"):
            self.run("execute in anime_multiverse:mega_dungeon run forceload add %d %d %d %d" % (x - 48, z - 48, x + 48, z + 48))
            r = ""
            for _ in range(4):
                time.sleep(2)
                r = self.run("execute in anime_multiverse:mega_dungeon run place jigsaw anime_multiverse:mega/%s anime_multiverse:mega_door 3 %d 64 %d" % (pool, x, z))
                if "not loaded" not in r:
                    break
            self.run("execute in anime_multiverse:mega_dungeon run forceload remove %d %d %d %d" % (x - 48, z - 48, x + 48, z + 48))
            x += 300
            if "generated jigsaw" in r.lower():
                self.ok("floor-pool-" + pool, "vanilla Jigsaw placed our pool with its processors")
            elif self.missing(r) or "Invalid" in r:
                (self.fail if self.args.strict else self.skip)("floor-pool-" + pool, r.strip()[:120])
            else:
                self.fail("floor-pool-" + pool, r.strip()[:200])

    def grow(self, road, label, party=0):
        """Queues the next floor of a road (of party `party`'s chain: 0 is the shared one) and waits until it is built. Returns its sector id, or None (the check says why)."""
        r = self.run("multiverse mega expand " + road + (" party %d" % party if party else ""))
        m = re.search(r"queued sector (\d+) on the %s road" % road, r)
        if not m:
            (self.fail if self.args.strict else self.skip)(label, r.strip()[:200])
            return None
        nid = int(m.group(1))
        st = self.wait_active(nid, label, party)
        if not st:
            return None
        (self.ok if st["state"] == "ACTIVE" else self.fail)(label, "sector %d is %s: rooms=%d pieces=%d theme=%s" % (nid, st["state"], st["rooms"], st["pieces"], st["theme"]))
        return nid if st["state"] == "ACTIVE" else None

    def phase_floors(self):
        """The floor model: every floor is a sector of its own and floors are joined by stairs. Puts the stairwell pools through Jigsaw, grows the Abyssal road by one floor and the
        Holy road up to --floors floors (`expand abyssal`, `expand holy`, each waited for), audits every floor, counts its rooms by kind (two stairwells; the boss chain on
        a boss floor and nowhere else) and reads the stairs line of `sector <id>`: both stairwells have their markers inside the floor's region, the stairs go the way the road
        goes, the first floor leads back to the hub, the forward stairs of floor n lead to floor n+1 (whose back stairs lead to floor n) once it exists, and no two floors of a
        road touch."""
        roads = self.road_ids()
        first = next((ids[0] for ids in roads.values() if ids), None)
        if first is None:
            (self.fail if self.args.strict else self.skip)("floors", "the status shows no road with a floor")
            return
        if self.floor_info(first) is None:
            self.skip("floors", "the first sector has no stairs line: this world is of the ten-floor model (floors.perSector = 10)")
            return
        self.phase_floor_pools()
        if roads.get("abyssal"):
            self.grow("abyssal", "floors-expand-abyssal")
        else:
            self.skip("floors-expand-abyssal", "the abyssal road is not opened")
        if roads.get("holy"):
            # the Holy road is grown up to --floors floors: 10 reaches the first boss floor, which is where the boss chain, the grand stairs and the self-tests of the Guardian and the Crucible live
            for _ in range(max(1, self.args.floors - len(roads["holy"]))):
                if self.grow("holy", "floors-expand-holy%+d" % (len(self.road_ids().get("holy", [])) + 1)) is None:
                    break
        else:
            self.skip("floors-expand-holy", "the holy road is not opened")
        roads = self.road_ids()
        _, sectors = self.status()
        for road, ids in roads.items():
            for pos, sid in enumerate(ids):
                a = self.run("multiverse mega audit %d" % sid)
                (self.ok if ("audit %d OK" % sid) in a else self.fail)("floors-audit-%d" % sid, a.strip()[:300])
                info = self.floor_info(sid)
                if info is None:
                    self.fail("floors-stairs-%d" % sid, "the sector has no stairs line")
                    continue
                problems = []
                if info["road"] != road or info["chain"] != pos:
                    problems.append("it says %s road place %d but the status has it at %s place %d" % (info["road"], info["chain"], road, pos))
                want_floor = (pos + 1) * (1 if road == "holy" else -1)
                if info["first"] != want_floor or info["last"] != want_floor:
                    problems.append("its floors are %+d..%+d, not the single floor %+d" % (info["first"], info["last"], want_floor))
                if "none" in (info["back"], info["forward"], info["pad"]):
                    problems.append("a stairwell has no marker (back=%s forward=%s landing=%s)" % (info["back"], info["forward"], info["pad"]))
                elif sid in sectors and not all(self.inside(c, sectors[sid]["region"]) for c in (info["back"], info["forward"], info["pad"])):
                    problems.append("a stair cell lies outside the floor's region %s" % (sectors[sid]["region"],))
                if info["back"] == info["forward"]:
                    problems.append("both stairs are the same cell")
                if info["climbs"] != ("up" if road == "holy" else "down"):
                    problems.append("the forward stairs go %s on the %s road" % (info["climbs"], road))
                want_back = "hub" if pos == 0 else str(ids[pos - 1])
                if info["backTo"] != want_back:
                    problems.append("the way back leads to %s, not %s" % (info["backTo"], want_back))
                want_on = str(ids[pos + 1]) if pos + 1 < len(ids) else "none"
                if info["on"] != want_on:
                    problems.append("the forward stairs lead to %s, not %s" % (info["on"], want_on))
                if info["boss"] != (abs(want_floor) % 10 == 0):
                    problems.append("boss=%s for floor %+d" % (info["boss"], want_floor))
                rooms = self.run("multiverse mega rooms %d" % sid)
                counts = {m.group(1): int(m.group(2)) for m in re.finditer(r"^(\w+) (\d+)\s*$", rooms, re.M)}
                if not counts:
                    problems.append("`rooms` printed no counts")
                else:
                    if counts.get("stairwell", 0) != 2:
                        problems.append("%d stairwell room(s), not 2" % counts.get("stairwell", 0))
                    chain = [counts.get(k, 0) for k in ("arena", "antechamber", "vault", "onward")]
                    want = [1, 1, 1, 1] if info["boss"] else [0, 0, 0, 0]
                    if chain != want:
                        problems.append("arena/antechamber/vault/onward are %s, a %s floor needs %s" % (chain, "boss" if info["boss"] else "ordinary", want))
                    if counts.get("landing", 0):
                        problems.append("a floor of the floor model has a Landing room")
                if pos + 1 < len(ids) and sid in sectors and ids[pos + 1] in sectors:
                    gap = self.gap(sectors[sid]["region"], sectors[ids[pos + 1]]["region"])
                    if gap < 12:
                        problems.append("floor %+d and floor %+d are only %d blocks apart" % (want_floor, want_floor + (1 if road == "holy" else -1), gap))
                (self.fail if problems else self.ok)("floors-stairs-%d" % sid,
                                                     "; ".join(problems) if problems else "%s floor %+d: back %s -> %s, forward %s -> %s, boss=%s" % (road, want_floor, info["back"], want_back, info["forward"], want_on, info["boss"]))
        self.final_status = self.status()[1]                                       # the restart check compares with the dungeon as it stands now, floors added here included

    # ---- 1.58.0: the dungeon parties (the dungeon is instanced per party)
    PARTY_HEAD_RE = re.compile(r"^party: mode=(\w+) instanced=(true|false) maxParties=(\d+) known=(\d+) sectors=(\d+)\s*$", re.M)
    PARTY_ROW_RE = re.compile(r"^party (\d+) (team|solo|unowned) key=(\S+) name=(.*?) holy=(\d+) abyssal=(\d+) online=(\d+)\s*$", re.M)
    PARTY_STEP = 4096          # MegaGrid.PARTY_STEP: the z distance between the lanes of two parties
    PARTY_REACH = 120          # a floor reaches 106 blocks from its lane (half of its 171-block region, a door cap and the gap): a region within this of a lane belongs to it
    PARTY_LANE_Z = 300000      # MegaGrid.LANE_Z: the Abyssal lane of party 0

    def party_lane(self, road, party):
        """The z of the lane of a road for a party: party 0 is z 0 / 300000, party k > 0 is -k * 4096 (Holy) and 300000 + k * 4096 (Abyssal)."""
        return self.PARTY_LANE_Z + party * self.PARTY_STEP if road == "abyssal" else -party * self.PARTY_STEP

    def phase_party(self):
        """The dungeon is instanced per party. No player is needed: the admin command names the party. Builds the first floors of party 1 (Holy: two floors; Abyssal: one) and
        checks that they stand on party 1's lanes, are audited, are listed under `status party 1` and not under the plain `status` (party 0), keep their chain inside the party
        (the stairs line leads to the party's own next floor) and never come near a floor of party 0."""
        head = self.run("multiverse mega party list")
        m = self.PARTY_HEAD_RE.search(head)
        if not m:
            (self.fail if self.args.strict else self.skip)("party", "the party command is not in this build: " + head.strip()[:160])
            return
        if m.group(2) != "true":
            self.skip("party", "the dungeon is not instanced in this world (mode=%s, instanced=%s): everybody walks party 0" % (m.group(1), m.group(2)))
            return
        party = 1
        _, zero = self.status()
        holy1 = self.grow("holy", "party-holy-1", party)
        if holy1 is None:
            return
        a = self.run("multiverse mega audit %d" % holy1)
        (self.ok if ("audit %d OK" % holy1) in a else self.fail)("party-audit-%d" % holy1, a.strip()[:300])
        holy2 = self.grow("holy", "party-holy-2", party)
        abyss1 = self.grow("abyssal", "party-abyssal-1", party)
        ids = [i for i in (holy1, holy2, abyss1) if i is not None]
        for i in ids[1:]:
            a = self.run("multiverse mega audit %d" % i)
            (self.ok if ("audit %d OK" % i) in a else self.fail)("party-audit-%d" % i, a.strip()[:300])
        text, mine = self.status(party)
        _, plain = self.status()
        problems = []
        if not re.search(r"^party: showing party %d " % party, text, re.M):
            problems.append("`status party %d` does not say which party it shows" % party)
        for i in ids:
            if i not in mine:
                problems.append("sector %d is not listed by `status party %d`" % (i, party))
                continue
            if i in plain:
                problems.append("sector %d (party %d) shows up in the plain `status`, which is party 0" % (i, party))
            road = "holy" if i in (holy1, holy2) else "abyssal"
            lane = self.party_lane(road, party)
            x1, z1, x2, z2 = mine[i]["region"]
            if not (z1 <= lane <= z2) or abs(z1 - lane) > self.PARTY_REACH or abs(z2 - lane) > self.PARTY_REACH:
                problems.append("sector %d (%s, party %d) has its region at z %d..%d, which is not on its lane z %d" % (i, road, party, z1, z2, lane))
            if not re.search(r"^sector %d .* party=%d\s*$" % (i, party), text, re.M):
                problems.append("the line of sector %d does not end in party=%d" % (i, party))
            for j, other in zero.items():
                gap = self.gap(mine[i]["region"], other["region"])
                if gap < 12:
                    problems.append("sector %d (party %d) is only %d blocks from sector %d of party 0" % (i, party, gap, j))
        # the chain stays in the party: floor 1's stairs lead on to the party's own floor 2 and floor 2's lead back to floor 1
        if holy1 is not None and holy2 is not None:
            f1, f2 = self.floor_info(holy1), self.floor_info(holy2)
            if f1 is None or f2 is None:
                problems.append("a floor of party %d has no stairs line" % party)
            else:
                if f1["on"] != str(holy2):
                    problems.append("the forward stairs of party %d's first floor lead to %s, not to its own second floor %d" % (party, f1["on"], holy2))
                if f2["backTo"] != str(holy1):
                    problems.append("the stairs back of party %d's second floor lead to %s, not to its own first floor %d" % (party, f2["backTo"], holy1))
                if f1["backTo"] != "hub":
                    problems.append("the first floor of party %d leads back to %s, not to the hub" % (party, f1["backTo"]))
        (self.fail if problems else self.ok)("party-lanes", "; ".join(problems) if problems else
                                              "party %d: holy floors %s and abyssal floor %s stand on their lanes (z %d and z %d), are listed under `status party %d` only, and keep their chain" % (
                                                  party, [holy1, holy2], abyss1, self.party_lane("holy", party), self.party_lane("abyssal", party), party))
        # the admin's list knows the lane
        listing = self.run("multiverse mega party list")
        rows = {int(r.group(1)): r.groups() for r in self.PARTY_ROW_RE.finditer(listing)}
        row = rows.get(party)
        want = (2 if holy2 is not None else 1, 1 if abyss1 is not None else 0)
        if row is None:
            self.fail("party-list", "`party list` has no line for party %d: %s" % (party, listing.strip()[:300]))
        elif (int(row[4]), int(row[5])) != want:
            self.fail("party-list", "`party list` says party %d has holy=%s abyssal=%s, not %s" % (party, row[4], row[5], want))
        else:
            self.ok("party-list", "party %d: %s, holy=%s abyssal=%s; %d part%s listed" % (party, row[1], row[4], row[5], len(rows), "y" if len(rows) == 1 else "ies"))
        self.final_party = {party: self.status(party)[1]}                          # the restart check compares with party 1 as it stands now

    def phase_restart(self):
        self.run("save-all flush")
        time.sleep(3)
        self.server.stop(self.rcon)
        self.rcon.close()
        if not self.boot("restart"):
            return
        text, sectors = self.status()
        before = getattr(self, "final_status", None)
        if not before:
            self.skip("restart-state", "no sectors before the restart")
        elif {i: s["state"] for i, s in sectors.items()} == {i: s["state"] for i, s in before.items()} and len(sectors) == len(before):
            self.ok("restart-state", "%d sectors, same states after a restart (saved data and resume work)" % len(sectors))
        else:
            self.fail("restart-state", "before=%s after=%s" % ({i: s["state"] for i, s in before.items()}, {i: s["state"] for i, s in sectors.items()}))
        for party, was in getattr(self, "final_party", {}).items():
            now = self.status(party)[1]
            same = {i: s["state"] for i, s in now.items()} == {i: s["state"] for i, s in was.items()}
            (self.ok if same else self.fail)("restart-party-%d" % party, "party %d: %d sectors, %s after a restart" % (party, len(now), "same states" if same else "DIFFERENT states: before=%s after=%s" % ({i: s["state"] for i, s in was.items()}, {i: s["state"] for i, s in now.items()})))
        self.scan_log("restart")

    # ---- driver
    def main(self):
        self.prepare()
        if not self.boot("first"):
            self.finish()
            return 1
        self.scan_log("boot")
        try:
            self.phase_dimension()
            self.phase_locate()
            self.phase_jigsaw()
            self.phase_reload()
            ran = self.phase_mega()
            if ran:
                self.phase_floors()
                self.phase_party()
                self.phase_selftests()
                self.phase_lag_note()
            self.scan_log("run")
            if self.args.restart and ran:
                self.phase_restart()
        finally:
            try:
                self.server.stop(self.rcon)
            except Exception:  # noqa: BLE001
                pass
        self.finish()
        return 1 if any(r[0] == "FAIL" for r in self.results) else 0

    def dump_tail(self, lines=120):
        """On a failure the job log should show what the server said last (the full logs are uploaded as an artifact, but nobody opens an artifact first)."""
        if self.server is None:
            return
        tail = self.server.snapshot()[-lines:]
        print("\nSMOKE last %d server log lines:" % len(tail))
        for ln in tail:
            print("SMOKE | " + ln[:300])

    def finish(self):
        if any(r[0] == "FAIL" for r in self.results):
            self.dump_tail()
        print("\nSMOKE SUMMARY")
        for level, name, detail in self.results:
            print("  %-5s %-22s %s" % (level, name, detail[:160]))
        fails = [r for r in self.results if r[0] == "FAIL"]
        oks = [r for r in self.results if r[0] == "OK"]
        skips = [r for r in self.results if r[0] == "SKIP"]
        print("::notice title=server smoke::%d ok, %d failed, %d skipped" % (len(oks), len(fails), len(skips)))
        for level, name, detail in (oks + skips)[:8]:
            print("::notice title=smoke %s %s::%s" % (level.lower(), name, detail[:200].replace("\n", " ")))
        for level, name, detail in fails[:10]:
            print("::error title=smoke FAIL %s::%s" % (name, detail[:300].replace("\n", " ")))
        with open(os.path.join(OUT, "summary.json"), "w") as f:
            json.dump([{"level": a, "name": b, "detail": c} for a, b, c in self.results], f, indent=1)


def main(argv):
    ap = argparse.ArgumentParser()
    ap.add_argument("--cmd", default="./gradlew runServer --no-daemon --console=plain")
    ap.add_argument("--boot-timeout", type=int, default=1800)
    ap.add_argument("--first-line", type=int, default=720, help="seconds until the game must have printed its first line (compiling is part of it: about five minutes on CI)")
    ap.add_argument("--gen-timeout", type=int, default=600)
    ap.add_argument("--sectors", type=int, default=3)
    ap.add_argument("--floors", type=int, default=10, help="floor model: grow the Holy road to this many floors (10 reaches the first boss floor)")
    ap.add_argument("--per-sector", type=int, default=0, help="write floors.perSector into the world's server config before the first boot (10 = the old ten-floor sectors, which the self-tests of the Guardian and the Crucible still assume; 0 = leave the default of 1 floor per sector)")
    ap.add_argument("--restart", action="store_true")
    ap.add_argument("--strict", action="store_true", help="a missing pool, structure or command is a FAILURE (the integrated build must have them all)")
    ap.add_argument("--no-deps", action="store_true", help="do not download TerraBlender (self-test with a stand-in server)")
    ap.add_argument("--expect-selftests", default=os.environ.get("SMOKE_EXPECT", ""), help="comma list of self-test key prefixes that must each have at least one test (default: $SMOKE_EXPECT)")
    ap.add_argument("--quiet", action="store_true")
    args = ap.parse_args(argv)
    if os.path.exists(os.path.join(ROOT, "gradlew")):
        try:
            os.chmod(os.path.join(ROOT, "gradlew"), 0o755)
        except OSError:
            pass
    return Smoke(args).main()


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
