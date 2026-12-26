package com.newuniverse.nusmp.grimoire;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The shapes of the clover grimoires, modelled in Blender (tools/blender/grimoire_clover.py -> grimoire_clover/mesh.txt): nine kinds of book, each as one closed book and as three pieces that turn on
 * their hinge, and fourteen raised emblems. A part is a flat array, {@link #STRIDE} floats a quad: four times x y z u v, then the normal. Pure: no game classes.
 */
public final class CloverMesh {
    static final String RESOURCE = "/assets/anime_multiverse/grimoire_clover/mesh.txt";
    public static final int STRIDE = 23;
    private static final float[] NONE = new float[0];

    /** Half width, half height, half thickness of the page block, thickness of a board (model units; every book stands round (8, 8, 8), front cover +Z, spine -X). */
    public record Body(float hw, float hh, float gap, float board) {}

    private final Map<String, float[]> parts = new HashMap<>();
    private final Map<String, Body> bodies = new HashMap<>();
    private final Map<String, float[]> rims = new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile CloverMesh cached;

    public float[] part(String name) { return parts.getOrDefault(name, NONE); }

    /** The outermost points (x, y, z each) of a part, some dozens: what its outline is made of from any side. */
    float[] rim(String name) {
        return rims.computeIfAbsent(name, key -> {
            float[] q = part(key);
            var found = new java.util.LinkedHashSet<java.util.List<Float>>();
            for (int i = 0; i < 24; i++) for (int tilt = -1; tilt <= 1; tilt++) {
                double a = Math.PI * 2 * i / 24 + .02, c = Math.cos(a), d = Math.sin(a), best = -1e9;
                int at = 0;
                for (int p = 0; p + STRIDE <= q.length; p += STRIDE) for (int k = p; k < p + 20; k += 5) {
                    double far = q[k] * c + q[k + 1] * d + q[k + 2] * tilt * .5;
                    if (far > best) { best = far; at = k; }
                }
                if (q.length > 0) found.add(java.util.List.of(q[at], q[at + 1], q[at + 2]));
            }
            float[] out = new float[found.size() * 3];
            int n = 0;
            for (var p : found) for (float v : p) out[n++] = v;
            return out;
        });
    }

    public Body body(String name) { return bodies.get(name); }

    public Map<String, Body> bodies() { return bodies; }

    /** The shapes, read once; without the file there are no bodies and the books keep the look of before. */
    public static CloverMesh get() {
        CloverMesh m = cached;
        if (m != null) return m;
        m = new CloverMesh();
        try (InputStream in = CloverMesh.class.getResourceAsStream(RESOURCE)) {
            if (in != null) m.read(new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)));
        } catch (IOException | RuntimeException broken) {
            m = new CloverMesh();
        }
        return cached = m;
    }

    private void read(BufferedReader r) throws IOException {
        String name = null;
        List<float[]> cur = new ArrayList<>();
        for (String line; (line = r.readLine()) != null; ) {
            if (line.isEmpty() || line.charAt(0) == '#') continue;
            String[] t = line.split(" ");
            switch (t[0]) {
                case "body" -> bodies.put(t[1], new Body(Float.parseFloat(t[2]), Float.parseFloat(t[3]), Float.parseFloat(t[4]), Float.parseFloat(t[5])));
                case "part" -> { store(name, cur); name = t[1]; cur.clear(); }
                case "q" -> {
                    float[] q = new float[STRIDE];
                    for (int i = 0; i < 20; i++) q[i] = Float.parseFloat(t[i + 1]) * (i % 5 == 4 ? (float) CloverPainter.H / CloverPainter.TALL : 1);      // the file counts v on the sheet
                    normal(q);
                    cur.add(q);
                }
                default -> { }
            }
        }
        store(name, cur);
    }

    private void store(String name, List<float[]> quads) {
        if (name == null) return;
        float[] all = new float[quads.size() * STRIDE];
        for (int i = 0; i < quads.size(); i++) System.arraycopy(quads.get(i), 0, all, i * STRIDE, STRIDE);
        parts.put(name, all);
    }

    /** From the diagonals, so a triangle written as a quad has one too. */
    private static void normal(float[] q) {
        float ax = q[10] - q[0], ay = q[11] - q[1], az = q[12] - q[2], bx = q[15] - q[5], by = q[16] - q[6], bz = q[17] - q[7];
        float x = ay * bz - az * by, y = az * bx - ax * bz, z = ax * by - ay * bx, l = (float) Math.sqrt(x * x + y * y + z * z);
        if (l < 1e-9f) { q[22] = 1; return; }
        q[20] = x / l; q[21] = y / l; q[22] = z / l;
        int[] page = CloverPainter.PAGE_L;                       // paper looks up into the light: the reader's side of the open book would lie in the shade
        if (q[3] < 2f * page[2] / CloverPainter.W && q[4] > (float) page[1] / CloverPainter.TALL && q[4] < (float) (page[1] + page[3]) / CloverPainter.TALL) {
            q[20] *= .6f; q[21] = .8f; q[22] *= .6f;
        }
    }
}
