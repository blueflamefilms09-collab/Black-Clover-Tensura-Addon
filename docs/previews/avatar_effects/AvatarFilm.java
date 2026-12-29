import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * The stage for the avatar skill's preview films: bodies (skin + hair + outfit parts), a camera, and the magic of {@link AvatarMagic} drawn through the follower lane's MagicMesh and software renderer (tools/followers/film/Film.java).
 * NOT the game and not in the mod. film.py starts it. Arguments: scene out.rgb width height from to step bodies-folder pictures-folder
 */
public class AvatarFilm {
    static final int HEAD = 0, BODY = 1, ARM_R = 2, ARM_L = 3, LEG_R = 4, LEG_L = 5;
    static final float[][] PIVOT = {{0, 24, 0}, {0, 12, 0}, {-5, 22, 0}, {5, 22, 0}, {-1.9f, 12, 0}, {1.9f, 12, 0}};
    record Face(int limb, int tex, float[] p, float[] n) {}
    record Look(List<Face> faces, Film.Tex[] tex) {}
    static final Map<String, Look> LOOKS = new HashMap<>();
    static Film.Tex[] pictures; static Film.Tex weave; static String folder;
    static final List<Film.Q> solid = new ArrayList<>(), light = new ArrayList<>();

    static Look look(String name) {
        return LOOKS.computeIfAbsent(name, k -> { try {
            List<Face> f = new ArrayList<>(); for (String l : Files.readAllLines(Path.of(folder, name + ".body"))) { String[] s = l.split(" "); float[] p = new float[20], n = new float[3]; for (int i = 0; i < 20; i++) p[i] = Film.f(s[2 + i]); for (int i = 0; i < 3; i++) n[i] = Film.f(s[22 + i]); f.add(new Face(Integer.parseInt(s[0]), Integer.parseInt(s[1]), p, n)); }
            Film.Tex[] t = new Film.Tex[2]; for (int i = 0; i < 2; i++) if (new File(folder, name + "_" + i + ".png").exists()) t[i] = Film.load(folder + "/" + name + "_" + i + ".png");
            return new Look(f, t);
        } catch (IOException e) { throw new UncheckedIOException(e); } });
    }

    /** One body on the stage. Angles in radians: rx lifts a hanging limb forward, rz spreads it outward, ry turns it. */
    static final class Body {
        final Look look; float x, y, z, yaw, lean, scale = 1, dark = 1; final float[][] limb = new float[6][3];
        Body(String name) { look = look(name); }
        Body at(float x, float y, float z, float yaw) { this.x = x; this.y = y; this.z = z; this.yaw = yaw; return this; }
        Body set(int l, float rx, float ry, float rz) { limb[l][0] = rx; limb[l][1] = ry; limb[l][2] = rz; return this; }
        /** head: down is positive */
        Body head(float down, float turn) { return set(HEAD, -down, turn, 0); }
        Body idle(float t) { float s = (float) Math.sin(t * .09f) * .035f; return set(ARM_R, .03f, 0, .06f + s).set(ARM_L, .03f, 0, .06f + s); }
        Body walk(float t, float k) { float s = (float) Math.sin(t * .62f) * .62f * k; limb[ARM_R][0] += s; limb[ARM_L][0] -= s; limb[LEG_R][0] = -s; limb[LEG_L][0] = s; return this; }
        /** corner of a face: a in body space (0-2), a in the world (3-5) */
        void place(Face f, int k, float[] o) {
            float[] v = PIVOT[f.limb], l = limb[f.limb]; float X = f.p[k * 5] - v[0] / 16, Y = f.p[k * 5 + 1] - v[1] / 16, Z = f.p[k * 5 + 2] - v[2] / 16; turn(o, X, Y, Z, l, f.limb == ARM_R || f.limb == LEG_R ? -1 : 1); o[0] += v[0] / 16; o[1] += v[1] / 16; o[2] += v[2] / 16; world(o);
        }
        void turn(float[] o, float x, float y, float z, float[] l, int side) {
            float c = cos(l[0]), s = sin(l[0]), b = y * c + z * s; z = -y * s + z * c; y = b; c = cos(l[2]); s = sin(l[2]) * side; b = x * c - y * s; y = y * c + x * s; x = b; c = cos(l[1]); s = sin(l[1]); o[0] = x * c + z * s; o[1] = y; o[2] = -x * s + z * c;
        }
        void world(float[] o) { float c = cos(lean), s = sin(lean), Y = o[1] * c - o[2] * s, Z = o[1] * s + o[2] * c, X = o[0] * scale; Y *= scale; Z *= scale; c = cos(yaw); s = sin(yaw); o[3] = x + X * c + Z * s; o[4] = y + Y; o[5] = z - X * s + Z * c; }
        /** a point of the body in the world: limb and place in skin pixels */
        float[] point(int l, float px, float py, float pz) { float[] o = new float[6], v = PIVOT[l]; turn(o, (px - v[0]) / 16, (py - v[1]) / 16, (pz - v[2]) / 16, limb[l], l == ARM_R || l == LEG_R ? -1 : 1); o[0] += v[0] / 16; o[1] += v[1] / 16; o[2] += v[2] / 16; world(o); return new float[]{o[3], o[4], o[5]}; }
        float[] hand(int l) { return point(l, l == ARM_R ? -6 : 6, 11, 0); }
        float[] heart() { return point(BODY, 0, 19, 1); }
        float[] eye(int s) { return point(HEAD, s * 2, 27.5f, 4.4f); }

        /** the real body between two heights (blocks above its feet) */
        Body solid(float lo, float hi) {
            for (Face f : look.faces) { if (look.tex[f.tex] == null) continue; List<float[]> q = cut(f, lo, hi); for (float[] v : fan(q)) { Film.Q l = Film.lit(v, look.tex[f.tex], false, false); solid.add(new Film.Q(l.p(), null, l.t(), l.mode(), false, false, l.shade() * dark)); } }
            return this;
        }
        Body solid() { return solid(-9, 99); }
        /** a body of light in the colour given: its own picture, tinted, see-through; only the sides that face you */
        Body ghost(int argb, float lo, float hi) { return glow(argb, lo, hi, 0, 0, null); }
        /** the same made of threads that run over it */
        Body woven(int argb, float lo, float hi, float slide) { return glow(argb, lo, hi, slide, 1, null); }
        /** every face for itself: {@code away} says for the height of its middle how far out it still is (0 = in place) and how bright */
        interface Away { float[] of(int face, float height); }
        Body plates(int argb, Away a) { return glow(argb, -9, 99, 0, 2, a); }
        private Body glow(int argb, float lo, float hi, float slide, int kind, Away away) {
            if (argb >>> 24 < 3) return this;
            int index = 0; float[] o = new float[6]; float fine = scale > 2 ? 1.7f : .8f;
            for (Face f : look.faces) {
                index++; if (look.tex[f.tex] == null) continue;
                float[] a = null; if (away != null) { float h = (f.p[1] + f.p[11]) / 2; a = away.of(index, h); if (a[1] <= .01f) continue; }
                List<float[]> q = cut(f, lo, hi); if (q.size() < 3) continue;
                float[] n = {q.get(1)[0] - q.get(0)[0], q.get(1)[1] - q.get(0)[1], q.get(1)[2] - q.get(0)[2]}; // the outward side, turned with the limb
                turn(o, f.n[0], f.n[1], f.n[2], limb[f.limb], f.limb == ARM_R || f.limb == LEG_R ? -1 : 1); float nx = o[0], ny = o[1], nz = o[2], c = cos(yaw), s = sin(yaw), wx = nx * c + nz * s, wz = -nx * s + nz * c; float[] m = q.get(0); boolean seen = wx * (Film.eye[0] - m[0]) + ny * (Film.eye[1] - m[1]) + wz * (Film.eye[2] - m[2]) > 0;
                if (!seen && kind != 2) continue;
                for (float[] v : fan(q)) {
                    int col = argb; if (a != null) { col = MagicMesh.alpha(argb, a[1]); for (int k = 0; k < 4; k++) { v[k * 5] += (wx * 1.5f + sin(index * 2.4f) * .8f) * a[0]; v[k * 5 + 1] += (ny + .35f * sin(index * 1.7f)) * a[0]; v[k * 5 + 2] += (wz * 1.5f + cos(index * 2.4f) * .8f) * a[0]; } }
                    else for (int k = 0; k < 4; k++) { v[k * 5] += wx * .012f * scale; v[k * 5 + 1] += ny * .012f * scale; v[k * 5 + 2] += wz * .012f * scale; }
                    if (kind == 1) for (int k = 0; k < 4; k++) { boolean flat = Math.abs(f.n[1]) > .5f, sideOn = Math.abs(f.n[0]) > .5f; float dx = (v[k * 5] - x) / scale, dy = (v[k * 5 + 1] - y) / scale, dz = (v[k * 5 + 2] - z) / scale; v[k * 5 + 3] = (sideOn ? dz : dx) * fine; v[k * 5 + 4] = (flat ? dz : dy) * fine + slide; }
                    light.add(new Film.Q(v, new int[]{col, col, col, col}, kind == 1 ? weave : look.tex[f.tex], kind == 1 ? Film.Mode.MAGIC : Film.Mode.SOFT, true, kind == 1, 1));
                }
            }
            return this;
        }
        private List<float[]> cut(Face f, float lo, float hi) {
            List<float[]> q = new ArrayList<>(); float[] o = new float[6]; for (int k = 0; k < 4; k++) { place(f, k, o); q.add(new float[]{o[3], o[4], o[5], f.p[k * 5 + 3], f.p[k * 5 + 4]}); }
            return side(side(q, y + lo * scale, 1), -(y + hi * scale), -1);
        }
        private static List<float[]> side(List<float[]> q, float at, int s) {
            List<float[]> r = new ArrayList<>(); for (int i = 0; i < q.size(); i++) { float[] a = q.get(i), b = q.get((i + 1) % q.size()); float da = a[1] * s - at, db = b[1] * s - at; if (da >= 0) r.add(a); if (da >= 0 != db >= 0) { float k = da / (da - db); float[] m = new float[5]; for (int j = 0; j < 5; j++) m[j] = a[j] + (b[j] - a[j]) * k; r.add(m); } }
            return r;
        }
        private static List<float[]> fan(List<float[]> q) {
            List<float[]> r = new ArrayList<>(); for (int i = 1; i + 1 < q.size(); i += 2) { float[] v = new float[20]; float[][] c = {q.get(0), q.get(i), q.get(i + 1), q.get(Math.min(i + 2, q.size() - 1))}; for (int k = 0; k < 4; k++) System.arraycopy(c[k], 0, v, k * 5, 5); r.add(v); }
            return r;
        }
    }
    static float sin(float x) { return (float) Math.sin(x); }
    static float cos(float x) { return (float) Math.cos(x); }

    /** yaw pitch across cx cy cz */
    static void camera(float[] c) {
        double y = Math.toRadians(c[0]), p = Math.toRadians(c[1]); Film.set(Film.fw, (float) (Math.sin(y) * Math.cos(p)), (float) -Math.sin(p), (float) (-Math.cos(y) * Math.cos(p))); Film.cross(Film.rt, Film.fw, new float[]{0, 1, 0}); Film.unit(Film.rt); Film.cross(Film.up, Film.rt, Film.fw);
        float d = c[2] * 1.25f; Film.focal = Film.W / c[2] * d; Film.set(Film.eye, c[3] - Film.fw[0] * d, c[4] - Film.fw[1] * d, c[5] - Film.fw[2] * d);
    }

    public static void main(String[] a) throws Exception {
        Film.W = Integer.parseInt(a[2]) * Film.SS; Film.H = Integer.parseInt(a[3]) * Film.SS; Film.rgb = new float[Film.W * Film.H * 3]; Film.depth = new float[Film.W * Film.H];
        folder = a[7]; String own = a[8] + "/"; int n = MagicMesh.NAMES.length; pictures = new Film.Tex[n + 3]; for (int i = 0; i < n; i++) pictures[i] = Film.load(System.getProperty("paint") + "/" + MagicMesh.NAMES[i] + ".png");
        pictures[AvatarMagic.LOOM] = Film.load(own + "magic_sigil_loom.png"); pictures[AvatarMagic.TWINS] = Film.load(own + "magic_sigil_twins.png"); pictures[AvatarMagic.SELVES] = Film.load(own + "magic_sigil_selves.png"); weave = Film.load(own + "magic_weave.png");
        MagicMesh m = new MagicMesh(); int most = 0; float from = Film.f(a[4]), to = Film.f(a[5]), step = Film.f(a[6]);
        try (var out = new BufferedOutputStream(new FileOutputStream(a[1]), 1 << 20)) {
            for (float t = from; t <= to + 1e-3; t += step) {
                camera(AvatarScenes.camera(a[0], t)); Film.sky(); solid.clear(); light.clear();
                m.begin(Film.eye[0], Film.eye[1], Film.eye[2], Film.rt[0], Film.rt[1], Film.rt[2], Film.up[0], Film.up[1], Film.up[2], 1, 1);
                AvatarScenes.play(a[0], m, t); most = Math.max(most, m.quads()); Film.draw(solid);
                List<Film.Q> q = new ArrayList<>(); LinkedHashMap<Integer, List<Film.Q>> batch = new LinkedHashMap<>();
                for (int i = 0; i < m.quads(); i++) { int x = m.tex[i]; float[] v = new float[20]; int[] c = new int[4]; for (int k = 0; k < 4; k++) { c[k] = m.col[i * 4 + k]; v[k * 5 + 3] = m.uv[i * 8 + k * 2]; v[k * 5 + 4] = m.uv[i * 8 + k * 2 + 1]; for (int j = 0; j < 3; j++) v[k * 5 + j] = m.pos[i * 12 + k * 3 + j]; }
                    boolean firm = MagicMesh.firm(x); batch.computeIfAbsent(firm ? -1 : x * 2 + (m.add[i] ? 1 : 0), z -> new ArrayList<>()).add(new Film.Q(v, c, pictures[x], firm ? Film.Mode.FIRM : x == MagicMesh.SOFT ? Film.Mode.SOFT : Film.Mode.MAGIC, m.add[i], true, 1)); }
                if (batch.containsKey(-1)) q.addAll(batch.remove(-1)); for (var e : batch.entrySet()) if (e.getKey() % 2 == 0) q.addAll(e.getValue()); q.addAll(light); for (var e : batch.entrySet()) if (e.getKey() % 2 == 1) q.addAll(e.getValue());
                Film.draw(q); Film.write(out);
            }
        }
        System.out.println(a[0] + ": most faces of magic at once " + most);
    }
}
