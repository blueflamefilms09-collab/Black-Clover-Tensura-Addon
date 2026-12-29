"""5.34.0: dialogue of the four Witches' Forest village witches, the Magic Room Key (model, 16x16 texture, recipe) and the lang fragment tools/lang/village.json."""
import json, os
from PIL import Image, ImageDraw

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
RES = os.path.join(ROOT, "src", "main", "resources")
DATA = os.path.join(RES, "data", "anime_multiverse")
ASSETS = os.path.join(RES, "assets", "anime_multiverse")
lang = {}

def wj(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    json.dump(obj, open(path, "w", encoding="utf-8"), indent=2, ensure_ascii=False)

BOOKS = {
 "village_elder": {
  "greeting": ["Mind the cauldron, traveller. The forest lets in only those it has not decided about yet.", "A stranger who walked in with eyes open. That is rare. Sit, sit.", "We keep to ourselves here. The Queen prefers it that way, and so, lately, do we."],
  "hint": ["The Queen sits in the hall to the north, past the plaza. She does not like to be woken, and she never sleeps.", "Her hall is older than the huts. If the cauldrons go quiet, she has noticed you.", "A key of hers opens a room that is only yours. Ask the forest nicely, or ask her harder."],
  "farewell": ["Walk lightly. The roots listen.", "Come back when the forest is quiet."]},
 "village_herbalist": {
  "greeting": ["Careful, that is nightshade you are standing on. Not that it would stop you.", "Moss, bark, one spoon of moonlight. That is a whole afternoon's work."],
  "hint": ["The huts hold chests of what we could spare. Take little, the forest counts.", "Poison breath, that is what the Queen leans on. Bring milk, or bring luck.", "Rouge sleeps by the plaza. She knows the thread of everyone who passes."],
  "farewell": ["Wash your hands, those leaves bite.", "Go on, the herbs will not pick themselves."]},
 "village_broomwright": {
  "greeting": ["Sanded the handle three times and it still pulls left. Witches, hm.", "You want a broom? Everyone wants a broom. Nobody wants the splinters."],
  "hint": ["A broom is only as good as the wind under it. The Sky Citadel floors have good wind.", "The Queen does not fly. She does not need to.", "If a gate opens for you, mind the ring of logs. It is the logs that call us."],
  "farewell": ["Mind your head on the rafters.", "Fly safe, or at least fall soft."]},
 "village_apprentice": {
  "greeting": ["Oh! A real adventurer. Are you here to fight the Queen? Please say yes.", "I am not supposed to talk to outsiders. But you look nice."],
  "hint": ["I counted three forms. The Queen is a witch, then the forest, then something under both.", "My teacher says the room key is just a key. I think it is a little door that remembers you.", "If you make it back, tell me what her hall smells like."],
  "farewell": ["Good luck. Really!", "Do not tell the Elder I talked to you."]},
}
for cid, ctx in BOOKS.items():
    lines = {}
    n = 0
    for name, arr in ctx.items():
        out = []
        for t in arr:
            n += 1
            key = "arc.dialogue.%s.%d" % (cid, n)
            lang[key] = t
            e = {"text": t, "key": key}
            if name == "greeting": e["first"] = True
            out.append(e)
        lines[name] = out
    wj(os.path.join(DATA, "arc", "dialogue", cid + ".json"), {"_why": "5.34.0: the village witches of the Witches' Forest; plain voices that point at the Queen, the Magic Room Key and the gate ring.", "character": cid, "lines": lines})

wj(os.path.join(DATA, "recipe", "magic_room_key.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
   "ingredients": [{"item": "minecraft:ender_pearl"}, {"item": "minecraft:bookshelf"}, {"item": "minecraft:amethyst_shard"}, {"item": "minecraft:glow_ink_sac"}],
   "result": {"id": "anime_multiverse:magic_room_key", "count": 1}})
wj(os.path.join(ASSETS, "models", "item", "magic_room_key.json"), {"parent": "minecraft:item/generated", "textures": {"layer0": "anime_multiverse:item/magic_room_key"}})

im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
gold, dark, glow = (232, 200, 120, 255), (90, 60, 20, 255), (190, 130, 230, 255)
for y in range(2, 7):
    for x in range(2, 7):
        if (x - 4.5) ** 2 + (y - 4.5) ** 2 <= 5.5: d.point((x, y), gold)
d.point((4, 4), (30, 10, 50, 255)); d.point((5, 4), (30, 10, 50, 255))
for i in range(7, 14): d.point((i - 1, i - 1), gold); d.point((i, i - 1), dark)
d.point((11, 12), glow); d.point((12, 13), glow); d.point((9, 11), gold); d.point((13, 14), glow)
os.makedirs(os.path.join(ASSETS, "textures", "item"), exist_ok=True)
im.save(os.path.join(ASSETS, "textures", "item", "magic_room_key.png"))

lang["item.anime_multiverse.magic_room_key"] = "Magic Room Key"
lang["item.anime_multiverse.magic_room_key.tip"] = "Use: step into your own Magic Room. Use again inside: step back out."
json.dump(lang, open(os.path.join(ROOT, "tools", "lang", "village.json"), "w", encoding="utf-8"), indent=2, ensure_ascii=False)
print("ok", len(lang))
