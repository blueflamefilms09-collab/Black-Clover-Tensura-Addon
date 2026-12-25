"""Writes a character as one .glb file (the 3D format Blender, Unity, Unreal and the web read). Needs numpy + pillow, no other library.
Nodes are given in blocks: y up, the character looks along +z, its right hand is at -x, 1 block = 1 metre."""
import io, json, struct
import numpy as np
from PIL import Image

FPS = 20                                                              # one game tick
def quat(deg):
    """turn about x, then y, then z (degrees) as x, y, z, w"""
    q = np.array([0, 0, 0, 1.])
    for i, a in enumerate(np.radians(deg)):
        s, c = np.sin(a / 2), np.cos(a / 2); v = np.zeros(3); v[i] = s; x, w = q[:3].copy(), q[3]; q = np.append(c * x + w * v + np.cross(v, x), c * w - v @ x)
    return q

class Model:
    def __init__(self, name): self.name, self.nodes, self.images, self.clips, self.morphs = name, {}, {}, {}, {}
    def node(self, name, pivot=(0, 0, 0), parent=None):
        """pivot: the joint, in the world. Returns the name; a second call with the same name changes nothing."""
        self.nodes.setdefault(name, dict(pivot=np.array(pivot, float), parent=parent, quads=[])); return name
    def quad(self, node, pts, uv, img, mode="solid"):
        """pts: 4 x 3 in the world, uv in pixels, img a PIL image or an array. mode: solid (cut out), glow (always bright), add (bright, black is see-through)"""
        a = np.asarray(img.convert("RGBA") if isinstance(img, Image.Image) else img).astype("uint8"); key = (a.shape, a.tobytes(), mode); pts, uv = np.asarray(pts, float), np.asarray(uv, float)
        u0, v0 = np.floor(uv.min(0) + 1e-3).astype(int); u1, v1 = np.ceil(uv.max(0) - 1e-3).astype(int); r = a[max(0, v0):max(v1, v0 + 1), max(0, u0):max(u1, u0 + 1)]
        if np.linalg.norm(np.cross(pts[1] - pts[0], pts[3] - pts[0])) < 1e-9 or not (r[..., 3] > 25).any(): return
        self.nodes[node]["quads"].append((pts, uv / (a.shape[1], a.shape[0]), self.images.setdefault(key, len(self.images))))
    def clip(self, name, node, times, turns): self.clips.setdefault(name, []).append((node, "rotation", times, [quat(t) for t in turns]))
    def save(self, path):
        blob, views, acc = bytearray(), [], []
        def put(data, target=None):
            while len(blob) % 4: blob.append(0)
            views.append({"buffer": 0, "byteOffset": len(blob), "byteLength": len(data), **({"target": target} if target else {})}); blob.extend(data); return len(views) - 1
        def array(a, kind, target=None):
            a = np.asarray(a); index = a.dtype.kind in "iu"; a = a.astype("<u4" if index else "<f4"); flat = a.reshape(len(a), -1)
            acc.append({"bufferView": put(a.tobytes(), target), "componentType": 5125 if index else 5126, "count": len(a), "type": kind, "min": [float(x) if not index else int(x) for x in flat.min(0)], "max": [float(x) if not index else int(x) for x in flat.max(0)]}); return len(acc) - 1
        textures, materials = [], []
        for (shape, raw, mode), i in self.images.items():
            a = np.frombuffer(raw, "uint8").reshape(shape).copy()
            if mode == "add": f = a.astype(float); f[..., :3] *= f[..., 3:] / 255; top = f[..., :3].max(-1, keepdims=True); a = np.concatenate([f[..., :3] * 255 / np.maximum(top, 1), top], -1).astype("uint8")
            o = io.BytesIO(); Image.fromarray(a).save(o, "PNG"); textures.append(put(o.getvalue())); m = {"name": f"{self.name}_{i}_{mode}", "doubleSided": True, "pbrMetallicRoughness": {"baseColorTexture": {"index": i}, "metallicFactor": 0, "roughnessFactor": 1}}
            if mode == "add": m["alphaMode"] = "BLEND"
            else: m |= {"alphaMode": "MASK", "alphaCutoff": .1}
            if mode != "solid": m |= {"emissiveTexture": {"index": i}, "emissiveFactor": [1, 1, 1]}
            materials.append(m)
        names = list(self.nodes); nodes, meshes = [], []
        for n in names:
            d = self.nodes[n]; up = self.nodes[d["parent"]]["pivot"] if d["parent"] else 0; node = {"name": n, "translation": [float(x) for x in d["pivot"] - up]}; prims = []; shapes = self.morphs.get(n, [])
            for img in sorted({q[2] for q in d["quads"]}):
                P, T, N, I, M = [], [], [], [], [[] for _ in shapes]
                for k, (pts, uv, im) in enumerate(d["quads"]):
                    if im != img: continue
                    b = len(P); P += list(pts - d["pivot"]); T += list(uv); v = np.cross(pts[1] - pts[0], pts[3] - pts[0]); v = -v / np.linalg.norm(v); N += [v] * 4; I += [b, b + 2, b + 1, b, b + 3, b + 2]
                    for s, (_, frame) in zip(M, shapes): s += list(frame[k] - pts)
                p = {"attributes": {"POSITION": array(P, "VEC3", 34962), "NORMAL": array(N, "VEC3", 34962), "TEXCOORD_0": array(T, "VEC2", 34962)}, "indices": array(np.array(I), "SCALAR", 34963), "material": img}
                if shapes: p["targets"] = [{"POSITION": array(s, "VEC3", 34962)} for s in M]
                prims.append(p)
            if prims: node["mesh"] = len(meshes); meshes.append({"name": n, "primitives": prims, **({"weights": [0] * len(shapes), "extras": {"targetNames": [s for s, _ in shapes]}} if shapes else {})})
            kids = [names.index(c) for c in names if self.nodes[c]["parent"] == n]
            if kids: node["children"] = kids
            nodes.append(node)
        anims = []
        for name, tracks in self.clips.items():
            sam, ch = [], []
            for n, what, t, v in tracks: ch.append({"sampler": len(sam), "target": {"node": names.index(n), "path": what}}); sam.append({"input": array(np.array(t, float), "SCALAR"), "output": array(np.array(v, float), "VEC4" if what == "rotation" else "SCALAR"), "interpolation": "LINEAR"})
            anims.append({"name": name, "samplers": sam, "channels": ch})
        while len(blob) % 4: blob.append(0)
        g = {"asset": {"version": "2.0", "generator": "character kit"}, "scene": 0, "scenes": [{"name": self.name, "nodes": [i for i, n in enumerate(names) if not self.nodes[n]["parent"]]}], "nodes": nodes, "meshes": meshes, "materials": materials,
             "samplers": [{"magFilter": 9728, "minFilter": 9728, "wrapS": 33071, "wrapT": 33071}], "textures": [{"source": i, "sampler": 0} for i in range(len(textures))], "images": [{"bufferView": v, "mimeType": "image/png"} for v in textures],
             "accessors": acc, "bufferViews": views, "buffers": [{"byteLength": len(blob)}], **({"animations": anims} if anims else {})}
        head = json.dumps(g, separators=(",", ":")).encode(); head += b" " * (-len(head) % 4)
        open(path, "wb").write(struct.pack("<III", 0x46546C67, 2, 28 + len(head) + len(blob)) + struct.pack("<II", len(head), 0x4E4F534A) + head + struct.pack("<II", len(blob), 0x004E4942) + bytes(blob))
