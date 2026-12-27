import java.io.IOException;
import java.util.*;

/** A tree of blocks for the film: a large oak put together the way the vanilla generator does (a trunk, one bough per height that ends in a ball of leaves), with its blocks coming and going at the ticks of gacha.FollowerTree. Own 16x16 pictures (block_textures.py). */
final class BlockTree {
    static final String FADE = "wtree_the_tree_goes_home";
    static final int BREAK = 12, FALL = 30, HEIGHT = 11; static final long SEED = 21;
    /** The middle of the foot block: the grid of the world never fits the caster exactly. */
    static final float X = 0.2f, Z = -4.35f;
    record B(int x, int y, int z, int axis, boolean leaf, int up, int down) {}
    static final Map<List<Integer>, B> ALL = new LinkedHashMap<>();
    static Film.Tex side, top, leaf;

    static void load(String dir) throws IOException {
        side = Film.load(dir + "oak_log.png"); top = Film.load(dir + "oak_log_top.png"); leaf = Film.load(dir + "oak_leaves.png");
        Random r = new Random(SEED); Map<List<Integer>, Integer> wood = new LinkedHashMap<>(); Set<List<Integer>> green = new LinkedHashSet<>(); int i = HEIGHT + 2, k = (int) (i * .618);
        for (int y = 0; y <= k; y++) wood.put(List.of(0, y, 0), 1);
        List<int[]> balls = new ArrayList<>(); balls.add(new int[]{0, i - 5, 0});
        for (int h = i - 5; h >= 0; h--) {
            if (h < i * .3f) continue; float f = i / 2f, g = f - h, s = g == 0 ? f * .5f : Math.abs(g) >= f ? 0 : (float) Math.sqrt(f * f - g * g) * .5f;
            double d = s * (r.nextFloat() + .328), a = r.nextFloat() * 2 * Math.PI; int x = (int) Math.floor(d * Math.sin(a) + .5), z = (int) Math.floor(d * Math.cos(a) + .5), y = h - 1, from = (int) Math.min(k, y - Math.sqrt(x * x + z * z) * .381);
            balls.add(new int[]{x, y, z}); if (from < i * .2) continue;
            int n = Math.max(Math.abs(x), Math.max(Math.abs(y - from), Math.abs(z))); for (int q = 0; q <= n; q++) { float p = n == 0 ? 0 : (float) q / n; int X = Math.round(x * p), Y = from + Math.round((y - from) * p), Z = Math.round(z * p), m = Math.max(Math.abs(X), Math.abs(Z)); wood.putIfAbsent(List.of(X, Y, Z), m == 0 ? 1 : Math.abs(X) == m ? 0 : 2); }
        }
        for (int[] b : balls) for (int o = 0; o <= 4; o++) { int w = o == 0 || o == 4 ? 2 : 3; for (int x = -w; x <= w; x++) for (int z = -w; z <= w; z++) if ((Math.abs(x) + .5f) * (Math.abs(x) + .5f) + (Math.abs(z) + .5f) * (Math.abs(z) + .5f) <= w * w) green.add(List.of(b[0] + x, b[1] + o, b[2] + z)); }
        green.removeAll(wood.keySet()); int high = 0, low = 99; for (var p : green) { high = Math.max(high, p.get(1)); low = Math.min(low, p.get(1)); }
        for (var e : wood.entrySet()) put(e.getKey(), e.getValue(), false, BREAK + 16 * e.getKey().get(1) / high, high); for (var p : green) put(p, 1, true, BREAK + 14 + 14 * (p.get(1) - low) / (high - low), high);
        System.err.println("tree: " + wood.size() + " logs, " + green.size() + " leaves, " + (high + 1) + " high");
    }
    static void put(List<Integer> p, int axis, boolean leaf, int up, int high) { ALL.put(p, new B(p.get(0), p.get(1), p.get(2), axis, leaf, up, 1 + (FALL - 3) * (high - p.get(1)) / high)); }

    static boolean there(B b, float t, boolean home) { return b != null && (home ? t < b.down : t >= b.up); }

    static final int[][] SIDE = {{0, 1, 0}, {0, -1, 0}, {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}}; static final float[] LIGHT = {1, .5f, .6f, .6f, .8f, .8f};
    static void draw(List<Film.Q> q, float t, boolean home) {
        for (B b : ALL.values()) { if (!there(b, t, home)) continue;
            int above = 0; for (int h = 1; h < 9; h++) if (there(ALL.get(List.of(b.x, b.y + h, b.z)), t, home)) above++; float sun = 1 - .055f * Math.min(6, above);
            for (int s = 0; s < 6; s++) { int[] n = SIDE[s]; B by = ALL.get(List.of(b.x + n[0], b.y + n[1], b.z + n[2])); if (there(by, t, home) && !by.leaf) continue;
                int ax = n[0] != 0 ? 0 : n[1] != 0 ? 1 : 2; float[] v = new float[20]; float[][] c = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
                for (int k = 0; k < 4; k++) { float e = n[ax] > 0 ? 1 : 0, A = c[k][0], C = c[k][1]; float[] p = ax == 0 ? new float[]{e, C, A} : ax == 1 ? new float[]{A, e, C} : new float[]{A, C, e};
                    v[k * 5] = X - .5f + b.x + p[0]; v[k * 5 + 1] = b.y + p[1]; v[k * 5 + 2] = Z - .5f + b.z + p[2]; float u = A, w = 1 - C; if (!b.leaf && b.axis != 1 && ax != b.axis && (b.axis == 0 ? ax != 0 : ax == 0)) { u = C; w = A; } v[k * 5 + 3] = u * .9999f; v[k * 5 + 4] = w * .9999f; }
                q.add(new Film.Q(v, null, b.leaf ? leaf : ax == b.axis ? top : side, Film.Mode.SOLID, false, false, LIGHT[s] * sun * .86f)); } }
    }
}
