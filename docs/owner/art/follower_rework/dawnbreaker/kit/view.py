# quick pictures of the models for make_kit.py's third argument: every model from three sides, its parts where PLACED puts them (else round their own joints)
def view(name, faces, cols, yaw, pitch, S=420, place=None):
    y, p = math.radians(yaw), math.radians(pitch); fw = V(math.sin(y) * math.cos(p), -math.sin(p), -math.cos(y) * math.cos(p)); rt = unit(np.cross(fw, V(0, 1, 0))); up = np.cross(rt, fw); pts = []; Z = np.full((S, S), 1e9); I = np.zeros((S, S, 3)); I[:] = (128, 170, 240)
    F = [([ (place[a][1] + place[a][0] @ x) if place and a in place else V(0, 0, 0) + x for x in p_], m, c, k, a) for (p_, m, _, a, k), c in zip(faces, cols)]; A = np.array([x for f in F for x in f[0]]); mid = (A.min(0) + A.max(0)) / 2; sc = S * .92 / max(np.ptp(A @ rt), np.ptp(A @ up), 1e-6)
    for P_, m, c, k, a in F:
        n = np.cross(P_[2] - P_[0], P_[3] - P_[1]); n = unit(n)
        if n @ fw > 0:
            if k & 7 != LEAF: continue
            n = -n
        lit = .84 + .16 * n[1] + .17 * (n[0] * .55 - n[2] * .83); q = np.array([[(x - mid) @ rt * sc + S / 2, S / 2 - (x - mid) @ up * sc, (x - mid) @ fw] for x in P_]); u = np.array(uv(m))
        for t in ((0, 1, 2), (0, 2, 3)):
            a_, b_, c_ = q[list(t)]; d = (b_[0] - a_[0]) * (c_[1] - a_[1]) - (c_[0] - a_[0]) * (b_[1] - a_[1])
            if abs(d) < 1e-6: continue
            x0, x1 = int(max(0, min(a_[0], b_[0], c_[0]))), int(min(S - 1, max(a_[0], b_[0], c_[0]) + 1)); y0, y1 = int(max(0, min(a_[1], b_[1], c_[1]))), int(min(S - 1, max(a_[1], b_[1], c_[1]) + 1))
            if x1 < x0 or y1 < y0: continue
            Y, X = np.mgrid[y0:y1 + 1, x0:x1 + 1] + .5; w1 = ((X - a_[0]) * (c_[1] - a_[1]) - (c_[0] - a_[0]) * (Y - a_[1])) / d; w2 = ((b_[0] - a_[0]) * (Y - a_[1]) - (X - a_[0]) * (b_[1] - a_[1])) / d; w0 = 1 - w1 - w2; z = w0 * a_[2] + w1 * b_[2] + w2 * c_[2]; k_ = (w0 >= 0) & (w1 >= 0) & (w2 >= 0) & (z < Z[y0:y1 + 1, x0:x1 + 1])
            U = w0 * u[t[0]][0] + w1 * u[t[1]][0] + w2 * u[t[2]][0]; W_ = w0 * u[t[0]][1] + w1 * u[t[1]][1] + w2 * u[t[2]][1]; tx = sheet[W_.astype(int).clip(0, 255), U.astype(int).clip(0, 255)]; C_ = np.array([c[i] for i in t]); col = tx[..., :3] * (w0[..., None] * C_[0] + w1[..., None] * C_[1] + w2[..., None] * C_[2]) * lit * .9; k_ &= tx[..., 3] > 100
            Z[y0:y1 + 1, x0:x1 + 1][k_] = z[k_]; I[y0:y1 + 1, x0:x1 + 1][k_] = col[k_]
    return I.clip(0, 255).astype("uint8")
want = [x for x in sys.argv[4].split(",")] if len(sys.argv) > 4 else list(MODELS)
for name in want: f, r, l = MODELS[name]; cs = shade(f, r, l); Image.fromarray(np.concatenate([view(name, f, cs, y, p, place=PLACED.get(name)) for y, p in ((-90, 4), (-35, 14), (0, 8), (-150, 25))], 1)).save(os.path.join(sys.argv[3], name + ".png"))
