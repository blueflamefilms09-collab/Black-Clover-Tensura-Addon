"""Writes follower_magic.json. Row: follower | special | awakened. A move: skill[,second choice] x power [@ticks to hold]. '-' = the mod's own code."""
import json, os, sys
T = """
sucker|drain x1@20|-
ageha|paralysing_breath x0.2@20|sleep_mist x0@20
spidey|sticky_steel_thread x0.5|-
pion|paralysing_breath x1.5@10|-
alipon|acid_shell x1|-
teddy|-|earth_lock x1
hayate|wind_cutter x2|-
tsubame|-|-
quatro|all_seeing_eye x0|-
appo|-|-
mametaro|healing x0|healing_rain x0,trnightmare:healing_waters
mapo|antidote x0|-
peachy|healing_rain x0|-
solarin|barrier x0|multilayer_barrier x0
marusu|-|earth_wall x0
sando|earth_lock x0.5|earth_jail x1
steely|reinforced_barrier x0|-
rocanel|magic_barrier x0|solar_beam x15@40
kabayaki|mud_hand x0.5|-
genbu|ranged_barrier x0|multilayer_barrier x0,trnightmare:multidimensional_barrier
macris|freeze x5|blizzard x3@60
obahiko|fire_bolt x1|-
jack|light x0|-
dogu|curse_bind x0.5|-
matsuhime|-|shadow_bind x0.5
maria|stone_shot x2|-
ellie|gravity_field x2|spatial_domination x4@80,trnightmare:black_hole
okiyosan|curse x3|curse_bind x1
gurahan|hellfire x3|-
dragon_h|fire_bolt x1|-
upa|poisonous_breath x0.5@20|-
uwabami|water_jail x0.8|-
kodon|mud_spears x2|-
dradra|flame_breath x2.5@30|fire_storm x1.5
orochi|poisonous_breath x3@20|water_cutter x4
magra|flame_breath x4@30|hellfire x5
merus|solar_rain x3|megiddo x12
merus_s|electro_blast x5|-
haori|magic_barrier x0|-
kiriha|sticky_steel_thread x0.5|-
cinderjaw|magma_surge x3|-
tidebell|healing_rain x0|-
veyra|solar_beam x4@20|-
astrel|thunder_rain x2,trnightmare:meteor_drop|-
solenne|light x1|solar_rain x3,trnightmare:holy_cannon
ashkar|hellfire x5|-
skarn|earth_wall x0|-
vaelith|ice_breath x4@30|ice_blizzard x2
zephyrine|wind_blade x0.5|tornado_blade x2
gildmantle|reinforced_barrier x0|-
ignivael|flame_breath x3@30|flare_circle x10,trnightmare:meteor_swarm
lilien|burden x4|spatial_domination x3@80,trnightmare:black_hole
fenrath|wind_cutter x2|-
genrochi|barrier x0|water_cutter x4
cinder_seraph|hellfire x5|-
miracanel|-|solar_beam x15@40
solwing|fire_storm x3|-
"""
known = json.load(open(sys.argv[2], encoding="utf8")); foll = {r["id"] for r in json.load(open(sys.argv[3], encoding="utf8"))}; out = {}
def move(s):
    if s == "-": return None
    first, *more = s.split(","); name, rest = first.split(" x"); power, _, hold = rest.partition("@"); full = "tensura:" + name
    assert full in known and not known[full]["player"], full
    return dict(skills=more + [full], hold=int(hold or 0), power=float(power))
for line in T.strip().splitlines():
    f, a, b = line.split("|"); assert f in foll, f; row = {k: m for k, m in (("special", move(a)), ("awakened", move(b))) if m}
    if row: out[f] = row
json.dump(out, open(sys.argv[1], "w", encoding="utf8", newline="\n"), indent=1); n = sum(len(v) for v in out.values()); print(len(out), "followers,", n, "moves with real Tensura skills;", sum(len(m["skills"]) > 1 for v in out.values() for m in v.values()), "with a TR Nightmare choice")
