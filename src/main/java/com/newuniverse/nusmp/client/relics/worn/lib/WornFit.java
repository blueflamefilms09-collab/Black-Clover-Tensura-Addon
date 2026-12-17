package com.newuniverse.nusmp.client.relics.worn.lib;

/**
 * Pulls a closed worn shell (glove, bracer, hat, crown band, boot) out to the corners of the square body part, so no skin or hair shows through.
 * Plain maths, no Minecraft classes. Runs once when a model is loaded, never per frame.
 * Use it in WornMesh.clearOf instead of the vertex push, only for groups marked "closed". Never for masks, tentacles, chains, ribbons: they would stretch.
 * All numbers are in model pixels in the space of the body part (y points down).
 */
public final class WornFit {
    /** x0, x1, y0, y1, z0, z1, thickness of the second skin layer */
    public static final float[] HEAD = {-4, 4, -8, 0, -4, 4, .5f}, BODY = {-4, 4, 0, 12, -2, 2, .25f}, RIGHT_ARM = {-3, 1, -2, 10, -2, 2, .25f}, LEFT_ARM = {-1, 3, -2, 10, -2, 2, .25f}, LEG = {-2, 2, 0, 12, -2, 2, .25f},
            RIGHT_ARM_SLIM = {-2, 1, -2, 10, -2, 2, .25f}, LEFT_ARM_SLIM = {-1, 2, -2, 10, -2, 2, .25f};
    /** size of the piece on its part. The old code used 0.85 (arms 0.8 and 0.7 px sideways), which put good gloves INSIDE the arm. */
    public static final float LIMB_SCALE = .94f;
    static final float GAP = .12f, FADE = 3, EDGE = .35f;

    private WornFit() {}

    /** The meshes that really are closed shells round a body part (a glove, a bracer band, a hat, greaves, boots). Masks, chains, ribbons and the like are never wrapped: it would stretch them. */
    public static boolean closedShell(String mesh) {
        if (mesh == null) return false;
        String m = mesh.startsWith("x3/") ? mesh.substring(3) : mesh;
        return m.equals("glove_cuffed") || m.equals("bracer_plated") || m.equals("hat_wizard") || m.equals("greaves_plated") || m.equals("boots_cuffed");
    }

    /** The box of the body part a mesh is anchored to (regular arm width; the slim arm only has more room). */
    public static float[] boxFor(WornAnchor a) {
        return switch (a) {
            case HEAD -> HEAD;
            case RIGHT_ARM -> RIGHT_ARM;
            case LEFT_ARM -> LEFT_ARM;
            case RIGHT_LEG, LEFT_LEG -> LEG;
            default -> BODY;
        };
    }

    /** pos = x,y,z per corner. Returns a new array; the input stays as it is. */
    public static float[] fit(float[] pos, float[] box) {
        boolean head = box == HEAD, limb = !head && box != BODY;
        float cx = (box[0] + box[1]) / 2, cz = (box[4] + box[5]) / 2, hx = (box[1] - box[0]) / 2 + box[6], hz = (box[5] - box[4]) / 2 + box[6];
        float top = box[2] - box[6], bottom = box[3] + box[6], out = 1 + GAP / Math.min(hx, hz), s = limb ? LIMB_SCALE : 1;
        float[] r = pos.clone();
        for (int i = 0; i + 2 < r.length; i += 3) {
            float x = (r[i] - cx) * s, y = r[i + 1], z = (r[i + 2] - cz) * s;
            float a = Math.abs(x) / hx, b = Math.abs(z) / hz, big = Math.max(a, b), small = Math.min(a, b);
            float w = clamp(1 - (top - y) / FADE) * clamp(1 - (y - bottom) / FADE);                                      // full strength beside the part, fading above and below it
            if (big > .72f && big < 1.45f) {                                                                              // only the shell itself, not wings or spikes that stick out
                float big2 = Math.max(big, out), small2 = small > EDGE * big ? Math.max(small, out) : small;
                float a2 = a >= b ? big2 : small2, b2 = a >= b ? small2 : big2;
                x = Math.signum(x) * (a + (a2 - a) * w) * hx; z = Math.signum(z) * (b + (b2 - b) * w) * hz;
            }
            boolean inside = Math.abs(x) < hx && Math.abs(z) < hz, rim = Math.abs(x) < hx * 1.15f && Math.abs(z) < hz * 1.15f;      // inside = a lid, rim = the edge the lid hangs on
            if (head && y > top && (inside && y < box[2] + 1.6f || rim && y < box[2] + .5f)) y = top - GAP;
            else if (limb && y < bottom && (inside && y > box[3] - 1.2f || rim && y > box[3] - .5f)) y = bottom + GAP;
            r[i] = x + cx; r[i + 1] = y; r[i + 2] = z + cz;
        }
        return r;
    }
    private static float clamp(float v) { return v < 0 ? 0 : Math.min(v, 1); }

    /** share of the surface that lies inside the body part or its second layer: 0 = fits. Handy as a test for every model in the jar. */
    public static float clipped(float[] pos, float[] box) {
        int in = 0, all = 0;
        for (int q = 0; q + 11 < pos.length; q += 12) for (int i = 0; i <= 8; i++) for (int j = 0; j <= 8; j++) {
            float u = i / 8f, v = j / 8f, x = 0, y = 0, z = 0; float[] k = {(1 - u) * (1 - v), u * (1 - v), u * v, (1 - u) * v};
            for (int c = 0; c < 4; c++) { x += k[c] * pos[q + c * 3]; y += k[c] * pos[q + c * 3 + 1]; z += k[c] * pos[q + c * 3 + 2]; }
            float o = box[6] - .01f; all++; if (x > box[0] - o && x < box[1] + o && y > box[2] - o && y < box[3] + o && z > box[4] - o && z < box[5] + o) in++;
        }
        return all == 0 ? 0 : in / (float) all;
    }
}
