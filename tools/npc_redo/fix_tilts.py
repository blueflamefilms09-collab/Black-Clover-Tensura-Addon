"""7.35.3, ran ONCE (a second run would undo it): 17 older guide-kit models were copied into the game without to_game.py, so their tilted parts leant the wrong way.
Only the parts that looked wrong are turned: cloaks, hoods and hats (x only), the ogre's horn, the archmage's horns, Winterfang's spikes and the War Doll's back plates were right already."""
import glob, json, os
A = "src/main/resources/assets/anime_multiverse/"

def keep(m, bone, r):
    if m in ("jean_du_vix", "legendary_skeleton", "elder_zombie_spearer", "ogre_zombie"):
        return bone in ("x_head", "x_body") and not r[2] or m == "ogre_zombie" and bone == "x_head"
    return (not r[2] or m == "aurora_maid" and "Arm" not in bone or m == "war_doll" and bone == "armorBody"
            or m == "winterfang" and bone == "armorLeftArm" and r[2] != -10 or m == "ember_archmage" and "Arm" in bone and abs(r[2]) >= 30)

files = [A + f"geo/entity/pmx_{m}.geo.json" for m in ("jean_du_vix", "legendary_skeleton", "elder_zombie_spearer", "ogre_zombie")]
files += [f for f in sorted(glob.glob(A + "gacha_armour/*.geo.json")) if not os.path.basename(f).startswith(("class_", "fenrir", "void_fletcher"))]
if __name__ == "__main__":
    for f in files:
        m = os.path.basename(f)[:-9].removeprefix("pmx_"); j = json.load(open(f, encoding="utf8")); n = 0
        for b in j["minecraft:geometry"][0]["bones"]:
            for c in b.get("cubes", []):
                r = c.get("rotation")
                if r and (r[0] or r[2]) and not keep(m, b["name"], r): c["rotation"] = [-r[0] or 0, r[1], -r[2] or 0]; n += 1
        json.dump(j, open(f, "w", encoding="utf8"), indent=1); print(m, n)
