"""Two Skies Collide, second version: the halves of the dome are twisted round each other like the two halves of a yin and yang, so from every side both skies and the seam between them are seen; a bigger sun and moon stand on them. Modelled in Blender.
  <python with bpy> eclipseb_fix2.py <EclipseBModels2.java to write> <magic_kit_eclipseb.png, read only>
Helpers and bake are read from eclipseb_kit.py, which is not changed; saves eclipseb_fix2.blend beside this file. Radius 1; x runs away from the seam. The other half is the same turned half round. EclipseBMoves.dome holds the same shape for the light on the seam."""
import os
HERE = os.path.dirname(os.path.abspath(__file__)); K = open(os.path.join(HERE, "eclipseb_kit.py"), encoding="utf8").read(); exec(K[:K.index("# ------------------------------------------------------------------ the obelisk")])
TWIST = 2.5; tw = lambda e: TWIST * (sin(e) - .5)
def shell(tex):
    E, A = 7, 9; r0, r1 = 1., .90
    def P(i, k, r): e, a = math.pi / 2 * i / E, -math.pi / 2 + math.pi * k / A; a += tw(e); return V(cos(a) * cos(e) * r, sin(e) * r * 1.04, sin(a) * cos(e) * r)
    def uv(i, k): e = i / E; w = cos(math.pi / 2 * min(e, .93)) ** .55; X, Y, W, H_ = AT[tex]; return X + .5 + (W - 1) * (.5 + (k / A - .5) * w), Y + .5 + (H_ - 1) * (1 - e * .98)
    for i in range(E):
        for k in range(A): c = [(i, k), (i, k + 1), (i + 1, k + 1), (i + 1, k)]; m_ = sum(P(*q, 1) for q in c); quad([P(*q, r0) for q in c], [uv(*q) for q in c], WHITE, MATTE, m_); quad([P(*q, r1) for q in c], [uv(*q) for q in c], V(.90, .90, .95), MATTE, -m_)
        for k in (0, A): d = P(i, 1 if k == 0 else A - 1, 1) - P(i, k, 1); quad([P(i, k, r1), P(i, k, r0), P(i + 1, k, r0), P(i + 1, k, r1)], cell("gold", 0, .4, .5, 1), WHITE, METAL, -d)
    for k in range(A): quad([P(0, k, r1), P(0, k + 1, r1), P(0, k + 1, r0), P(0, k, r0)], cell("gold", 0, 0, .5, .5), WHITE, METAL, V(0, -1, 0))
e0 = .98; a0 = tw(e0); C0 = V(cos(a0) * cos(e0), sin(e0) * 1.04, sin(a0) * cos(e0)); N0 = unit(C0); S0 = unit(np.cross(V(0, 1, 0), N0)); U0 = np.cross(N0, S0); on = lambda p: C0 + N0 * (.12 + p[2]) + S0 * p[0] + U0 * p[1]      # a place on the back of the half, high up
shell("day"); part = 1; at0 = len(Q); ball("sunball", .22, 9, 5)
for k in range(11): a = tau * k / 11; l = .44 if k % 2 == 0 else .36; thorn((cos(a) * .19, sin(a) * .19, 0), (cos(a) * l, sin(a) * l, 0), .062, .05, "fire", MATTE)
moved(at0, on); done("SKYDAY")
shell("night"); part = 1; at0 = len(Q); slab(arc(11, .40, .62, tau - .62), arc(11, .31, .85, tau - .85, .16, 0), .055, "smoon", "smoon", planar("smoon", -.42, -.42, .42, .42), MATTE, MATTE, ends=False); moved(at0, on); done("SKYNIGHT")
T_ = K[K.index("# ------------------------------------------------------------------ into Blender"):]; i0 = T_.index('for n_, c in (("LEAF"'); T_ = T_[:i0] + T_[T_.index("\n", i0) + 1:]
exec(T_.replace("eclipseb_kit.blend", "eclipseb_fix2.blend").replace("EclipseBModels", "EclipseBModels2").replace("The solid things of the Eclipse Queen's magic, second half,", "The two twisted halves of sky of Two Skies Collide, second version,").replace("kit/eclipseb_kit.py", "kit/eclipseb_fix2.py"))
