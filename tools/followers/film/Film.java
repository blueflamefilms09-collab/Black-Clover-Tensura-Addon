import com.newuniverse.nusmp.vfx.client.follower.*;
import com.newuniverse.nusmp.vfx.client.follower.magic.MagicMoves;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;

/**
 * A moving clip of a follower's move, drawn by the game's own classes (FollowerLookPose, FollowerFxMesh, MagicMesh) in a small software renderer. NOT the game: no world, no Minecraft shader pack, but the same shapes, textures, order and sums.
 * film.py starts it. Arguments: card  solids(.fx.gz or -)  move  out.rgb  width height  yaw pitch across  cx cy cz  orbit(deg over the clip)  from to step(ticks)  dummies "x,z;x,z"  quads(on = print)   -Dtree=<folder with oak_log.png, oak_log_top.png, oak_leaves.png> = with a tree of blocks (BlockTree)   -Dtree=<folder with oak_log.png, oak_log_top.png, oak_leaves.png> = with a tree of blocks (BlockTree)
 */
public class Film {
    static final String R = "src/main/resources/assets/anime_multiverse/";
    static final String L = System.getProperty("looks", R);
    static final int SS = 2; static final float WALK = Float.parseFloat(System.getProperty("walk", "0")); static float bodyTurn, pulled; static boolean arrow;
    static int W, H; static float[] rgb, depth;
    static float[] eye = new float[3], rt = new float[3], up = new float[3], fw = new float[3]; static float focal;
    record Tex(int w, int h, int[] p) {}
    static Tex load(String f) throws IOException { BufferedImage i = ImageIO.read(new File(f)); int w = i.getWidth(), h = i.getHeight(); return new Tex(w, h, i.getRGB(0, 0, w, h, null, 0, w)); }
    enum Mode { SOLID, SOFT, MAGIC, FIRM }
    /** one textured face: 4 corners x,y,z,u,v and colours; tex null = plain */
    record Q(float[] p, int[] c, Tex t, Mode mode, boolean add, boolean smooth, float shade) {}

    public static void main(String[] a) throws Exception {
        STANDS = a[2].equals("stand"); MOVE = a[2];
        W = Integer.parseInt(a[4]) * SS; H = Integer.parseInt(a[5]) * SS; rgb = new float[W * H * 3]; depth = new float[W * H];
        float yaw = f(a[6]), pitch = f(a[7]), across = f(a[8]), cx = f(a[9]), cy = f(a[10]), cz = f(a[11]), orbit = f(a[12]), from = f(a[13]), to = f(a[14]), step = f(a[15]);
        FollowerLookData look; try (var in = new FileInputStream(L + "follower_look/" + a[0] + ".look.gz")) { look = FollowerLookData.read(in); }
        FollowerFxData fx = null; if (!a[1].equals("-")) try (var in = new FileInputStream(a[1])) { fx = FollowerFxData.read(in); }
        Tex skin = load(L + "textures/entity/gacha/look/" + a[0] + ".png"), sheet = load(L + "textures/entity/gacha/look/" + a[0] + "_look.png"); Tex[] magic = new Tex[MagicMesh.NAMES.length]; for (int i = 0; i < magic.length; i++) magic[i] = load(System.getProperty("paint", R + "textures/particle/") + MagicMesh.NAMES[i] + ".png");
        boolean tree = System.getProperty("tree") != null, home = a[2].equals(BlockTree.FADE); if (tree) BlockTree.load(System.getProperty("tree"));
        List<float[]> body = new ArrayList<>(); for (String s : Files.readAllLines(Path.of(System.getProperty("skin")))) { String[] n = s.split(" "); float[] v = new float[n.length]; for (int i = 0; i < v.length; i++) v[i] = f(n[i]); body.add(v); }
        FollowerLookPose pose = new FollowerLookPose(); FollowerFxMesh solid = new FollowerFxMesh(); MagicMesh flow = new MagicMesh(); int most = 0;
        try (var out = new BufferedOutputStream(new FileOutputStream(a[3]), 1 << 20)) {
            for (float t = from; t <= to + 1e-3; t += step) {
                double y = Math.toRadians(yaw + orbit * ((t - from) / Math.max(1, to - from) - .5f)), p = Math.toRadians(pitch); set(fw, (float) (Math.sin(y) * Math.cos(p)), (float) -Math.sin(p), (float) (-Math.cos(y) * Math.cos(p))); cross(rt, fw, new float[]{0, 1, 0}); unit(rt); cross(up, rt, fw);
                float d = across * 1.25f; focal = W / across * d; set(eye, cx - fw[0] * d, cy - fw[1] * d, cz - fw[2] * d); if (MOTION != null) motion(look, t); sky();
                List<Q> q = new ArrayList<>(); dummies(q, a.length > 16 ? a[16] : "", skin); if (tree) BlockTree.draw(q, t, home); look(q, look, pose, fx, t, body, skin, sheet); draw(q);
                q.clear(); List<Q> late = new ArrayList<>();
                float hx = home ? BlockTree.X : 0, hz = home ? BlockTree.Z : 0; flow.begin(eye[0] - hx, eye[1], eye[2] - hz, rt[0], rt[1], rt[2], up[0], up[1], up[2], 1f, 1f); if (fx != null) flow.reach(fx.target, fx.rigid, Math.max(1f, fx.target), 0f); if (System.getProperty("foe") != null) { flow.places = fx != null && (fx.flags & FollowerFxData.SHARE) != 0 ? 4 : 1; for (int i = 0; i < flow.places; i++) { flow.place[i * 3] = 0; flow.place[i * 3 + 1] = 0; flow.place[i * 3 + 2] = f(System.getProperty("foe")); } } MagicMoves.draw(a[2], flow, t);      // before the solids: it may say where they hang
                if (fx != null && t < fx.ticks + 1) {
                    for (int i = 0; i < 4; i++) { solid.has[i] = i < fx.places.length / 2; if (solid.has[i]) { String lone = System.getProperty("foe"); solid.foe[i * 3] = lone != null ? 0 : fx.places[i * 2]; solid.foe[i * 3 + 1] = 0; solid.foe[i * 3 + 2] = lone != null ? f(lone) : fx.places[i * 2 + 1]; } }
                    solid.begin(eye[0], eye[1], eye[2], 1f); MagicMoves.hang(a[2], solid); solid.play(fx, t, Math.max(1f, fx.target), 0f); solid.sort();
                    for (int pass = 0; pass < 2; pass++) for (int n = 0; n < solid.quads(); n++) { int i = solid.nth(n); boolean full = true; int[] c = new int[4]; float[] v = new float[20]; for (int k = 0; k < 4; k++) { c[k] = solid.col[i * 4 + k]; full &= c[k] >>> 24 >= 250; for (int j = 0; j < 3; j++) v[k * 5 + j] = solid.pos[i * 12 + k * 3 + j]; }
                        if (full == (pass == 0)) q.add(new Q(v, c, null, full ? Mode.SOLID : Mode.SOFT, false, false, 1)); }
                    Tex soft = magic[MagicMesh.SOFT];
                    for (int i = 0; i < solid.halos(); i++) { int k = i * 8; float s = solid.halo[k + 6], g = solid.halo[k + 7]; float[] h = solid.halo; int c = solid.haloCol[i];
                        if (!solid.haloLine[i]) { late.add(spot(soft, h[k], h[k + 1], h[k + 2], s * .8f, MagicMesh.alpha(MagicMesh.blend(c, 0xFFFFFFFF, .35f), .55f * g))); late.add(spot(soft, h[k], h[k + 1], h[k + 2], s * 1.6f, MagicMesh.alpha(c, .25f * g))); }
                        else { float[] A = {h[k], h[k + 1], h[k + 2]}, B = {h[k + 3], h[k + 4], h[k + 5]}, D = {B[0] - A[0], B[1] - A[1], B[2] - A[2]}, V = {eye[0] - (A[0] + B[0]) / 2, eye[1] - (A[1] + B[1]) / 2, eye[2] - (A[2] + B[2]) / 2}, w = new float[3]; unit(D); cross(w, D, V); unit(w); float e = s / 2; int col = MagicMesh.alpha(c, .6f * g);
                            late.add(new Q(new float[]{A[0] - D[0] * e - w[0] * e, A[1] - D[1] * e - w[1] * e, A[2] - D[2] * e - w[2] * e, 0, 1, A[0] - D[0] * e + w[0] * e, A[1] - D[1] * e + w[1] * e, A[2] - D[2] * e + w[2] * e, 1, 1, B[0] + D[0] * e + w[0] * e, B[1] + D[1] * e + w[1] * e, B[2] + D[2] * e + w[2] * e, 1, 0, B[0] + D[0] * e - w[0] * e, B[1] + D[1] * e - w[1] * e, B[2] + D[2] * e - w[2] * e, 0, 0}, new int[]{col, col, col, col}, soft, Mode.SOFT, true, true, 1)); } }
                }
                most = Math.max(most, flow.quads() + solid.quads());
                // the game draws one batch per texture, see-through before light, in the order of their first face
                LinkedHashMap<Integer, List<Q>> batch = new LinkedHashMap<>();
                for (int i = 0; i < flow.quads(); i++) { int x = flow.tex[i]; boolean add = flow.add[i]; float[] v = new float[20]; int[] c = new int[4]; for (int k = 0; k < 4; k++) { c[k] = flow.col[i * 4 + k]; v[k * 5 + 3] = flow.uv[i * 8 + k * 2]; v[k * 5 + 4] = flow.uv[i * 8 + k * 2 + 1]; for (int j = 0; j < 3; j++) v[k * 5 + j] = flow.pos[i * 12 + k * 3 + j] + (j == 0 ? hx : j == 2 ? hz : 0); }
                    batch.computeIfAbsent(x * 2 + (add ? 1 : 0), z -> new ArrayList<>()).add(new Q(v, c, magic[x], x == MagicMesh.SOFT || x == MagicMesh.HCHH_FIRE ? Mode.SOFT : Mode.MAGIC, add, true, 1)); }
                for (int f = 0; f < magic.length; f++) if (MagicMesh.firm(f)) { List<Q> firm = batch.remove(f * 2); if (firm != null) for (Q z : firm) q.add(new Q(z.p, z.c, z.t, Mode.FIRM, false, true, 1)); }
                for (var e : batch.entrySet()) if (e.getKey() % 2 == 0) q.addAll(e.getValue()); q.addAll(late); for (var e : batch.entrySet()) if (e.getKey() % 2 == 1) q.addAll(e.getValue());
                draw(q); write(out);
            }
        }
        System.out.println("most faces at once: " + most + (System.getProperty("foe") != null && flow.places > 1 ? " | one foe: the game fills all " + flow.places + " places with it (not places == 1); m.foes() says 1, spread the pieces round it with that" : ""));
    }
    static float f(String s) { return Float.parseFloat(s); }
    static Q spot(Tex t, float x, float y, float z, float h, int c) { float[] v = new float[20]; float[][] s = {{-1, -1, 0, 1}, {1, -1, 1, 1}, {1, 1, 1, 0}, {-1, 1, 0, 0}}; for (int k = 0; k < 4; k++) { for (int j = 0; j < 3; j++) v[k * 5 + j] = (j == 0 ? x : j == 1 ? y : z) + (rt[j] * s[k][0] + up[j] * s[k][1]) * h; v[k * 5 + 3] = s[k][2]; v[k * 5 + 4] = s[k][3]; } return new Q(v, new int[]{c, c, c, c}, t, Mode.SOFT, true, true, 1); }

    static final float[][] SUNS = {{.196f, .98f, -.686f}, {-.162f, .811f, .568f}};
    static Q lit(float[] v, Tex t, boolean bright, boolean add) { float[] n = new float[3]; cross(n, new float[]{v[5] - v[0], v[6] - v[1], v[7] - v[2]}, new float[]{v[15] - v[0], v[16] - v[1], v[17] - v[2]}); unit(n); if (n[0] * (eye[0] - v[0]) + n[1] * (eye[1] - v[1]) + n[2] * (eye[2] - v[2]) < 0) for (int i = 0; i < 3; i++) n[i] = -n[i];
        float s = bright || add ? 1 : Math.min(1, .4f + .6f * (Math.max(0, dot(n, SUNS[0])) + Math.max(0, dot(n, SUNS[1])))) * .74f; if (bright || add) for (int i = 0; i < 20; i++) if (i % 5 < 3) v[i] += n[i % 5] * .002f; return new Q(v, null, t, add ? Mode.SOFT : Mode.SOLID, add, false, s); }

    /** A <card>_idle file (move "stand"): its angles come on top of the way the follower rests. */
    static boolean STANDS; static String MOVE;
    /** -Dmotion=walk:60,run:60,stand:40,look,bite ...: an animal moves by BeastMotion over ground that passes under it. */
    static final String MOTION = System.getProperty("motion"); static BeastMotion beast; static int beastAt; static float GROUND, step0, step1, lift0, lift1;
    static void motion(FollowerLookData d, float t) {
        if (beast == null) beast = new BeastMotion(d, 7);
        for (; beastAt <= (int) t; beastAt++) {
            int at = beastAt, from = 0; String what = "stand"; boolean first = false; for (String s : MOTION.split(",")) { String[] n = s.split(":"); int len = Integer.parseInt(n[1]); if (at < from + len) { what = n[0]; first = at == from; break; } from += len; }
            float x = (at - from) / 14f, v = switch (what) { case "walk" -> .1f; case "stroll" -> .06f; case "run", "leap", "runbite" -> .27f; case "trot" -> .2f; case "swim" -> .08f; default -> 0; }; lift0 = lift1; if (what.equals("leap")) lift1 = Math.max(0, 1.3f * 4 * x * (1 - x)); else if (what.equals("fly")) lift1 = Math.min(2.5f, lift1 + .15f); else lift1 = Math.max(0, lift1 - .3f);
            if (first) switch (what) { case "look" -> beast.play(1); case "sniff" -> beast.play(2); case "shake" -> beast.play(3); case "stretch" -> beast.play(4); case "paw" -> beast.play(5); case "howl" -> beast.play(6); case "wings" -> beast.play(7); case "sweep" -> beast.play(8); case "sit" -> beast.rested(331); case "lie" -> beast.rested(901); case "hurt" -> beast.flinch(); default -> {} }
            if (what.equals("bite") && (at - from) % 20 == 0) beast.strike(); beast.tick(v, lift1 - lift0, what.equals("turn") ? .1f : 0, lift1 <= 0, what.equals("swim"), !what.equals("bite") && !what.equals("hurt")); step0 = step1; step1 += v;
        }
        GROUND = step0 + (step1 - step0) * (t - (int) t);
    }
    /** Poses the skin and the worn pieces as the follower renderer does. */
    static void look(List<Q> q, FollowerLookData d, FollowerLookPose p, FollowerFxData fx, float t, List<float[]> body, Tex skin, Tex sheet) {
        float[] l = d.rest.clone(); Arrays.fill(p.cast, 0);
        if (fx != null && t < fx.ticks + 1) { for (int i = 0; i < 6; i++) if (fx.limb[i] != null) for (int k = 0; k < 3; k++) l[i * 3 + k] = (STANDS ? l[i * 3 + k] : 0) + fx.angle(i, k, t); for (int g = 0; g < d.groups(); g++) { float[] r = fx.turns.get(d.name(g)); if (r != null) for (int k = 0; k < 3; k++) p.cast[g * 3 + k] = fx.slide(r, k, t); } }
        { float[] b = fx == null || t >= fx.ticks + 1 ? null : fx.turns.get("root"), w = fx == null || t >= fx.ticks + 1 ? null : fx.turns.get("draw"); bodyTurn = b == null ? 0 : fx.slide(b, 1, t); pulled = w == null ? 0 : fx.slide(w, 0, t); arrow = w != null && fx.slide(w, 1, t) > .5f; }
        if (WALK > 0) { float s = (float) Math.sin(t * .6662f * .9f) * WALK; l[6] = s; l[9] = -s; l[0] += s * d.swing[0] * .7f * -1; l[3] += s * d.swing[1] * .7f; } float free = 1; if (MOTION != null) { Arrays.fill(p.shift, 0); free = fx == null || t >= fx.ticks + 1 ? 1 : 1 - Math.max(0, Math.min(1, Math.min(t, fx.ticks - t) / 3)); boolean on = fx != null && t < fx.ticks + 1; beast.cast(on ? MOVE : null, t, on ? fx.lift(t) : 0); if (beast.acts()) for (int g = 0; g < d.groups(); g++) if (BeastMotion.owns(d.name(g))) for (int k = 0; k < 3; k++) p.cast[g * 3 + k] = 0; beast.apply(p, t - (int) t, free); l[6] = l[7] = l[8] = l[9] = l[10] = l[11] = 0; } p.set(d, l, t, WALK, true); float lift = (fx != null && t < fx.ticks + 1 ? fx.lift(t) : 0) + (MOTION == null ? 0 : lift0 + (lift1 - lift0) * (t - (int) t));
        float arm = d.slim ? 2.5f : 2; float[][] piv = {{-5, arm, 0}, {5, arm, 0}, {-1.9f, 12, 0}, {1.9f, 12, 0}, {0, 0, 0}, {0, 0, 0}}; float[] r = new float[9];
        for (float[] s : body) { int b = (int) s[0]; FollowerLookPose.euler(r, l[b * 3], l[b * 3 + 1], l[b * 3 + 2]); float[] v = new float[20];
            for (int k = 0; k < 4; k++) { float x = s[1 + k * 5] - piv[b][0] / 16, y = (1.5f - s[2 + k * 5]) - piv[b][1] / 16, z = -s[3 + k * 5]; place(v, k, r, x, y, z, piv[b], lift); v[k * 5 + 3] = s[4 + k * 5]; v[k * 5 + 4] = s[5 + k * 5]; } q.add(lit(v, skin, false, false)); }
        List<Q> late = new ArrayList<>();
        for (FollowerLookData.Run u : d.runs) for (int n = 0; n < u.count; n++) { int g = u.group[n], b = d.limb(g), o = g * 12; if (d.bow && !arrow && d.name(g).equals("arrow")) continue; if (away(fx, d.name(g), t) || beast != null && beast.mouth() > .3f && d.name(g).equals("jaw_blade")) continue; FollowerLookPose.euler(r, l[b * 3], l[b * 3 + 1], l[b * 3 + 2]); float[] v = new float[20];
            for (int k = 0; k < 4; k++) { int i = n * 20 + k * 5; float x = u.vertex[i], y = u.vertex[i + 1], z = u.vertex[i + 2]; if (u.pulled != null && u.pulled[n] != null) { float[] to = u.pulled[n]; x += pulled * to[k * 3]; y += pulled * to[k * 3 + 1]; z += pulled * to[k * 3 + 2]; } place(v, k, r, p.m[o] * x + p.m[o + 1] * y + p.m[o + 2] * z + p.m[o + 3], p.m[o + 4] * x + p.m[o + 5] * y + p.m[o + 6] * z + p.m[o + 7], p.m[o + 8] * x + p.m[o + 9] * y + p.m[o + 10] * z + p.m[o + 11], piv[b], lift); v[k * 5 + 3] = u.vertex[i + 3]; v[k * 5 + 4] = u.vertex[i + 4]; }
            (u.add ? late : q).add(lit(v, sheet, u.bright[n], u.add)); }
        q.addAll(late);
    }
    static void place(float[] v, int k, float[] r, float x, float y, float z, float[] piv, float lift) { v[k * 5] = r[0] * x + r[1] * y + r[2] * z + piv[0] / 16; v[k * 5 + 1] = 1.5f - (r[3] * x + r[4] * y + r[5] * z + piv[1] / 16) + lift; float X = v[k * 5], Z = -(r[6] * x + r[7] * y + r[8] * z), c = (float) Math.cos(bodyTurn), n = (float) Math.sin(bodyTurn); v[k * 5] = X * c + Z * n; v[k * 5 + 2] = -X * n + Z * c; }

    /** Does the move take this piece away now, as FollowerLook does? */
    static boolean away(FollowerFxData fx, String piece, float t) { if (fx != null) for (FollowerFxData.Away a : fx.away) if (t >= a.from() && t <= a.to() && a.group().equals(piece)) return true; return false; }

    /** Plain practice dummies, so the size is clear. */
    static void dummies(List<Q> q, String at, Tex any) {
        if (at.isBlank()) return;
        for (String s : at.split(";")) { String[] n = s.split(","); float x = f(n[0]), z = f(n[1]); float[][] b = {{-.25f, 1.5f, -.25f, .25f, 2f, .25f}, {-.25f, .75f, -.125f, .25f, 1.5f, .125f}, {-.5f, .8f, -.12f, -.25f, 1.5f, .12f}, {.25f, .8f, -.12f, .5f, 1.5f, .12f}, {-.24f, 0, -.12f, -.01f, .75f, .12f}, {.01f, 0, -.12f, .24f, .75f, .12f}}; int i = 0;
            for (float[] c : b) box(q, x + c[0], c[1], z + c[2], x + c[3], c[4], z + c[5], i++ == 0 ? 0xFFC9A66B : 0xFF9A7B4C); }
    }
    static void box(List<Q> q, float a, float b, float c, float d, float e, float g, int col) { float[][] f = {{a, b, c, d, b, c, d, e, c, a, e, c}, {a, b, g, d, b, g, d, e, g, a, e, g}, {a, b, c, a, b, g, a, e, g, a, e, c}, {d, b, c, d, b, g, d, e, g, d, e, c}, {a, e, c, d, e, c, d, e, g, a, e, g}}; float[] s = {.62f, .55f, .48f, .48f, .74f}; for (int i = 0; i < 5; i++) { float[] v = new float[20]; for (int k = 0; k < 4; k++) System.arraycopy(f[i], k * 3, v, k * 5, 3); q.add(new Q(v, new int[]{col, col, col, col}, null, Mode.SOLID, false, false, s[i])); } }

    // ------------------------------------------------------------------ the renderer
    /** FILM_DAY=1 in the environment: the plain blue sky and grass of the game's test pictures, where weak light gets lost. */
    static final boolean DAY = "1".equals(System.getenv("FILM_DAY"));
    static void sky() {
        IntStream.range(0, H).parallel().forEach(y -> { for (int x = 0; x < W; x++) { float a = (x + .5f - W / 2f) / focal, b = (y + .5f - H / 2f) / focal, dx = fw[0] + rt[0] * a - up[0] * b, dy = fw[1] + rt[1] * a - up[1] * b, dz = fw[2] + rt[2] * a - up[2] * b; int i = y * W + x; float k = Math.max(0, Math.min(1, dy * 2.2f + .12f)), r = DAY ? 176 - 40 * k : 60 - 42 * k, g = DAY ? 206 - 28 * k : 56 - 36 * k, c = DAY ? 255 : 86 - 46 * k; depth[i] = Float.MAX_VALUE;
            if (dy < -1e-3f) { float s = -eye[1] / dy, X = eye[0] + dx * s, Z = eye[2] + dz * s + GROUND, fog = Math.min(1, s / 70); int px = (int) Math.floor(X * 16), pz = (int) Math.floor(Z * 16), h = px * 374761393 + pz * 668265263; h = (h ^ h >>> 13) * 1274126177; float n = .82f + ((h >>> 16 & 255) / 255f) * .3f, e = ((int) Math.floor(X) + (int) Math.floor(Z) & 1) == 0 ? 1 : .955f; r += ((DAY ? 76 : 44) * n * e - r) * (1 - fog); g += ((DAY ? 100 : 62) * n * e - g) * (1 - fog); c += (48 * n * e - c) * (1 - fog); depth[i] = s; }
            rgb[i * 3] = r; rgb[i * 3 + 1] = g; rgb[i * 3 + 2] = c; } });
    }
    /** Faces in order; every thread draws its own stripes of the picture. */
    static void draw(List<Q> q) { int n = q.size(); float[][] s = new float[n][]; IntStream.range(0, n).parallel().forEach(i -> s[i] = project(q.get(i).p)); int T = 32; IntStream.range(0, T).parallel().forEach(b -> { int y0 = H * b / T, y1 = H * (b + 1) / T; for (int i = 0; i < n; i++) if (s[i] != null) { tri(q.get(i), s[i], 0, 1, 2, y0, y1); tri(q.get(i), s[i], 0, 2, 3, y0, y1); } }); }
    static float[] project(float[] v) { float[] o = new float[12]; for (int k = 0; k < 4; k++) { float x = v[k * 5] - eye[0], y = v[k * 5 + 1] - eye[1], z = v[k * 5 + 2] - eye[2], d = x * fw[0] + y * fw[1] + z * fw[2]; if (d < .05f) return null; o[k * 3] = W / 2f + (x * rt[0] + y * rt[1] + z * rt[2]) / d * focal; o[k * 3 + 1] = H / 2f - (x * up[0] + y * up[1] + z * up[2]) / d * focal; o[k * 3 + 2] = d; } return o; }
    static void tri(Q q, float[] s, int A, int B, int C, int lo, int hi) {
        float ax = s[A * 3], ay = s[A * 3 + 1], bx = s[B * 3], by = s[B * 3 + 1], cx = s[C * 3], cy = s[C * 3 + 1], den = (by - cy) * (ax - cx) + (cx - bx) * (ay - cy); if (Math.abs(den) < 1e-6f) return;
        int x0 = Math.max(0, (int) Math.min(ax, Math.min(bx, cx))), x1 = Math.min(W - 1, (int) Math.max(ax, Math.max(bx, cx)) + 1), y0 = Math.max(lo, (int) Math.min(ay, Math.min(by, cy))), y1 = Math.min(hi - 1, (int) Math.max(ay, Math.max(by, cy)) + 1); float[] p = q.p; float ia = 1 / s[A * 3 + 2], ib = 1 / s[B * 3 + 2], ic = 1 / s[C * 3 + 2]; boolean second = B == 2; float[] o = new float[4];
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) {
            float X = x + .5f - cx, Y = y + .5f - cy, w0 = ((by - cy) * X + (cx - bx) * Y) / den, w1 = ((cy - ay) * X + (ax - cx) * Y) / den, w2 = 1 - w0 - w1; if (w0 < 0 || w1 < 0 || w2 < 0 || second && w2 == 0) continue;
            float z = 1 / (w0 * ia + w1 * ib + w2 * ic); int i = y * W + x; if (z >= depth[i] - 1e-4f) continue; w0 *= ia * z; w1 *= ib * z; w2 *= ic * z; float r = 1, g = 1, b = 1, a = 1;
            if (q.c != null) { int c0 = q.c[A], c1 = q.c[B], c2 = q.c[C]; a = ((c0 >>> 24) * w0 + (c1 >>> 24) * w1 + (c2 >>> 24) * w2) / 255; r = ((c0 >> 16 & 255) * w0 + (c1 >> 16 & 255) * w1 + (c2 >> 16 & 255) * w2) / 255; g = ((c0 >> 8 & 255) * w0 + (c1 >> 8 & 255) * w1 + (c2 >> 8 & 255) * w2) / 255; b = ((c0 & 255) * w0 + (c1 & 255) * w1 + (c2 & 255) * w2) / 255; }
            if (q.t != null) { sample(q.t, p[A * 5 + 3] * w0 + p[B * 5 + 3] * w1 + p[C * 5 + 3] * w2, p[A * 5 + 4] * w0 + p[B * 5 + 4] * w1 + p[C * 5 + 4] * w2, q.smooth, o);
                if (q.mode == Mode.FIRM) { if (o[3] <= 1 - a) continue; depth[i] = z; float k = .35f + .65f * o[3]; r *= k * o[0]; g *= k * o[1]; b *= k * o[2]; a = 1; }
                else if (q.mode == Mode.MAGIC) { float d = o[3] - (1 - a); if (d <= 0) continue; float e = 1.7f - 1.35f * Math.min(d * 1.3f, 1), h = step(.62f, 1, d) * .7f * Math.max(r, Math.max(g, b)); r = pow(r, e); g = pow(g, e); b = pow(b, e); r += (1 - r) * h; g += (1 - g) * h; b += (1 - b) * h; a = step(0, .3f, d) * Math.min(1, .35f + a); }
                else { r *= o[0]; g *= o[1]; b *= o[2]; a *= o[3]; } }
            if (q.mode == Mode.SOLID) { if (a < .1f) continue; rgb[i * 3] = r * 255 * q.shade; rgb[i * 3 + 1] = g * 255 * q.shade; rgb[i * 3 + 2] = b * 255 * q.shade; depth[i] = z; }
            else { float k = q.add ? 1 : 1 - a; rgb[i * 3] = Math.min(255, rgb[i * 3] * k + r * a * 255); rgb[i * 3 + 1] = Math.min(255, rgb[i * 3 + 1] * k + g * a * 255); rgb[i * 3 + 2] = Math.min(255, rgb[i * 3 + 2] * k + b * a * 255); }
        }
    }
    static float pow(float x, float e) { return (float) Math.pow(Math.max(.02f, x), e); }
    static float step(float a, float b, float x) { x = Math.max(0, Math.min(1, (x - a) / (b - a))); return x * x * (3 - 2 * x); }
    static void sample(Tex t, float u, float v, boolean smooth, float[] o) {
        float x = u * t.w, y = v * t.h; if (!smooth) { px(t, (int) Math.floor(x), (int) Math.floor(y), 1, o, true); return; }
        x -= .5f; y -= .5f; int a = (int) Math.floor(x), b = (int) Math.floor(y); float p = x - a, q = y - b; px(t, a, b, (1 - p) * (1 - q), o, true); px(t, a + 1, b, p * (1 - q), o, false); px(t, a, b + 1, (1 - p) * q, o, false); px(t, a + 1, b + 1, p * q, o, false);
    }
    static void px(Tex t, int x, int y, float k, float[] o, boolean first) { int c = t.p[Math.floorMod(y, t.h) * t.w + Math.floorMod(x, t.w)]; if (first) Arrays.fill(o, 0); k /= 255; o[0] += (c >> 16 & 255) * k; o[1] += (c >> 8 & 255) * k; o[2] += (c & 255) * k; o[3] += (c >>> 24) * k; }
    static void write(OutputStream out) throws IOException { byte[] b = new byte[W / SS * (H / SS) * 3]; IntStream.range(0, H / SS).parallel().forEach(y -> { for (int x = 0; x < W / SS; x++) for (int c = 0; c < 3; c++) { float s = 0; for (int j = 0; j < SS; j++) for (int i = 0; i < SS; i++) s += rgb[((y * SS + j) * W + x * SS + i) * 3 + c]; b[(y * (W / SS) + x) * 3 + c] = (byte) Math.min(255, (int) (s / SS / SS + .5f)); } }); out.write(b); }
    static void set(float[] v, float x, float y, float z) { v[0] = x; v[1] = y; v[2] = z; }
    static float dot(float[] a, float[] b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]; }
    static void cross(float[] o, float[] a, float[] b) { set(o, a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]); }
    static void unit(float[] v) { float l = (float) Math.sqrt(dot(v, v)); if (l > 1e-9f) for (int i = 0; i < 3; i++) v[i] /= l; }
}
