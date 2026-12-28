"""Models the solid things of the Emberwing Knight's attacks in Blender: a flame feather, a short covert feather, the sword with its flame pinched down (hilt and thin blade), the cap and the foot of the lantern. Unwraps them onto magic_kit_emberwing.png,
bakes the soft shade of joints and corners into the corners' colours, saves kit.blend beside this file and writes EmberwingModels.java (drawn by Props.thing).
  <python with bpy> make_kit.py <EmberwingModels.java to write> <magic_kit_emberwing.png>
Blocks, y up. The small helpers (quad, tex, box, hoop, lid, tube, lower, done) are the ones of ../../hearthguard/kit/make_kit.py, read, not changed."""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
import bpy
SRC = os.path.join(HERE, "..", "..", "hearthguard", "kit", "make_kit.py"); code = open(SRC, encoding="utf8").read(); a = code.index("import base64"); b = code.index("# ----", a); exec(compile(code[a:b].replace("HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True\n", ""), SRC, "exec"))

# ------------------------------------------------------------------ a feather one block long, quill at the origin, tip up, its good side to +z: a bent roof of two vanes with an under side, and a quill that stands out
def feather(cell, half, segs, bow, roof, thick):
    x, y, a, b = AT[cell]; rows = np.linspace(0, 1, segs + 1); z = lambda v: bow * math.sin(v * math.pi * .9) - .4 * bow * v ** 2; X = lambda u: x + .15 + (a - .3) * u; Y = lambda v: y + b - .15 - (b - .3) * v
    P = lambda s, v, o: V(s * half, v, z(v) - roof * (.35 + .65 * min(1, 2.2 * v)) * abs(s) + o)
    for v0, v1 in zip(rows, rows[1:]):
        for s in (1, -1):
            for o, dark in ((thick, 1.), (-thick, .72)):
                f = [P(0, v0, o), P(s, v0, o * .2), P(s, v1, o * .2), P(0, v1, o)]; uv = [(X(.5), Y(v0)), (X(.5 + s * .5), Y(v0)), (X(.5 + s * .5), Y(v1)), (X(.5), Y(v1))]
                if (s > 0) != (o > 0): f = [f[i] for i in (1, 0, 3, 2)]; uv = [uv[i] for i in (1, 0, 3, 2)]
                quad(f, uv, W * dark, LEAF + FRONT)
    sx, sy, sa, sb = AT["shaft"]; q = np.linspace(-.05, .86, 4)
    for v0, v1 in zip(q, q[1:]):
        r = lambda v: .020 * (1 - .75 * max(0, v)); R4 = lambda v: [V(r(v) * 1.1, v, z(max(0, v)) + thick * .5), V(0, v, z(max(0, v)) + thick + r(v) * 1.3), V(-r(v) * 1.1, v, z(max(0, v)) + thick * .5), V(0, v, z(max(0, v)) - thick - r(v) * 1.3)]; A, B = R4(v0), R4(v1)
        for k in range(4): j = (k + 1) % 4; yy = lambda v: sy + sb - .2 - (sb - .4) * max(0, v); quad([A[k], A[j], B[j], B[k]], [(sx + .5, yy(v0)), (sx + 5, yy(v0)), (sx + 5, yy(v1)), (sx + .5, yy(v1))], W * (1.05 if k < 2 else .8), MATTE + FINE)
feather("feather", .125, 4, .10, .035, .012); done("feather", .1, .85)
feather("covert", .20, 3, .07, .05, .015); done("covert", .1, .85)

# ------------------------------------------------------------------ the sword without its fire: two horns, block, ember stone, grip and pommel, and a thin dark blade with a blue edge. y along the blade, x = the edges, the fist in the origin; same sizes as Cinderflow
s = .0277; part = 0
for k in (1, -1):
    tube([(k * .4 * s, 7.6 * s, 0), (k * 4 * s, 7.4 * s, 0), (k * 7.6 * s, 9.2 * s, 0), (k * 9.0 * s, 13 * s, 0), (k * 8.0 * s, 17 * s, 0)], [1.5 * s, 1.5 * s, 1.25 * s, .85 * s, .08 * s], "iron", [W * 1.1, W * 1.1, W * 1.3, W * 1.5, V(2.6, 1.7, .7)], METAL, 4, k=48, ends=False)
    tube([(k * 1.5 * s, 6.0 * s, 0), (k * 4.4 * s, 4.6 * s, 0), (k * 6.0 * s, 1.6 * s, 0)], [.9 * s, .7 * s, .06 * s], "gold", W, METAL, 4, k=48, ends=False)
box(-2.6 * s, 2.6 * s, 5.8 * s, 9.6 * s, -1.9 * s, 1.9 * s, "zZxXYy", "iron", W * 1.15, METAL, 48); box(-3.0 * s, 3.0 * s, 9.4 * s, 10.6 * s, -2.2 * s, 2.2 * s, "zZxXYy", "gold", W, METAL, 48)
for z in (1, -1): f = [V(0, 5.6 * s, z * 1.9 * s), V(z * 1.9 * s, 7.7 * s, z * 2.9 * s), V(0, 9.8 * s, z * 1.9 * s), V(-z * 1.9 * s, 7.7 * s, z * 2.9 * s)]; quad(f, tex("gem", .2, .2, 4, 4, 100), W * 1.2, GEM)
hoop(6, ((1.35 * s, -6 * s), (1.5 * s, 0), (1.35 * s, 5.9 * s)), "wrap", kind=MATTE, k=48); hoop(6, ((.2 * s, -9.4 * s), (2.1 * s, -7.9 * s), (1.5 * s, -6 * s)), "gold", kind=METAL, k=48)
part = 1; mid = lambda y: 1.5 * max(0, (y - 14) / 50) ** .8 * math.sin((y - 14) / 6.6); Y = [10.4, 20, 29, 38, 47, 56, 64]; hw = [1.5, 1.45, 1.35, 1.2, 1.0, .75, .04]; cx, cy, ca, cb = AT["steel"]; ex_, ey_, ea, eb = AT["edge"]
for i in range(6):
    A, B, h0, h1 = Y[i], Y[i + 1], hw[i], hw[i + 1]; v0, v1 = (A - 10.4) / 53.6, (B - 10.4) / 53.6; yy = lambda y0, H, v: y0 + H - .3 - (H - .6) * v
    for z in (1, -1):
        rows_ = ((-1, -.55, "edge"), (-.55, 0, "steel"), (0, .55, "steel"), (.55, 1, "edge")); zz = lambda u, h: z * .75 * s * (1 - abs(u)) * min(1, h)
        for u0, u1, n in rows_:
            if n == "steel" and u0 < 0: u1 = 0
            f = [V((mid(A) + u0 * h0) * s, A * s, zz(u0, h0)), V((mid(A) + u1 * h0) * s, A * s, zz(u1, h0)), V((mid(B) + u1 * h1) * s, B * s, zz(u1, h1)), V((mid(B) + u0 * h1) * s, B * s, zz(u0, h1))]; x0, y0, w0, H0 = AT[n]; X0, X1 = (x0 + .5 + (w0 - 1) * (u0 + .55) / 1.1, x0 + .5 + (w0 - 1) * (u1 + .55) / 1.1) if n == "steel" else (x0 + .5, x0 + w0 - .5)
            uv = [(X0, yy(y0, H0, v0)), (X1, yy(y0, H0, v0)), (X1, yy(y0, H0, v1)), (X0, yy(y0, H0, v1))]
            if z < 0: f = [f[i_] for i_ in (1, 0, 3, 2)]; uv = [uv[i_] for i_ in (1, 0, 3, 2)]
            quad(f, uv, W * (1 if n == "steel" else 1.2), GEM if n == "edge" else METAL)
done("hilt", .08, .6)

# ------------------------------------------------------------------ the lantern's cap (its middle under it in the origin) and foot: eight-sided, gold on dark iron, a ring to hang it from
hoop(8, ((.98, -.06), (1.04, .04)), "gold", kind=METAL, k=32); hoop(8, ((1.04, .04), (.62, .30), (.42, .38)), "iron", [W * 1.5, W * 1.8], METAL, k=32); hoop(8, ((.42, .38), (.46, .46), (.40, .50)), "gold", kind=METAL, k=32); hoop(8, ((.30, .50), (.30, .66)), "glass", W * 1.1, GEM, k=32); hoop(8, ((.36, .66), (.40, .72), (.10, .92), (.05, .98)), "iron", [W * 1.4, W * 1.6, W * 1.8], METAL, k=32)
hoop(8, ((1.0, .02), (.36, .33)), "gold", W * .5, MATTE, k=24, out=-1)
for i in range(4): g = T * i / 4 + T / 8 * 0; c_, s_ = math.cos(g), math.sin(g); tube([(c_ * 1.02, .06, s_ * 1.02), (c_ * .63, .33, s_ * .63), (c_ * .45, .44, s_ * .45)], [.035, .03, .02], "gold", W * 1.1, METAL, 4, ref=(0, 1, .1), ends=False)
ring_ = [(math.cos(T * i / 8) * .16, 1.12 + math.sin(T * i / 8) * .16, 0) for i in range(9)]; tube(ring_, .028, "gold", W, METAL, 4, k=32, ends=False)
done("cap", .4, .55)
hoop(8, ((1.12, .0), (1.12, .10), (1.00, .20), (.90, .20)), "gold", [W * .9, W * 1.1, W], METAL, k=32); hoop(8, ((.90, .20), (.90, .0)), "iron", W * 1.2, METAL, k=32, out=-1)
done("foot", .3, .6)

# ------------------------------------------------------------------ into Blender: one object each, the shade of joints baked, the scene saved, the Java file written (the end of the Hearthguard's script with this follower's names and sheet size)
tail = code[code.index("# ------------------------------------------------------------------ into Blender"):].replace("SW, SH = 256, 128", "SW, SH = 256, 256").replace("The Hearthguard's", "The Emberwing Knight's").replace("hearthguard", "emberwing_knight").replace("HearthguardModels", "EmberwingModels"); exec(compile(tail, SRC, "exec"))
