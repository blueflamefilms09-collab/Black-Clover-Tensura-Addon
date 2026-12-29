package com.newuniverse.nusmp.visual.grip;

import java.util.List;

/**
 * 1.111.0 (docs/weapon_grip.md): the grip of one loaded mesh and the shifts that put it into the hand, per display context. Pure (no Minecraft imports).
 * <p>
 * {@code ctx} indices: 0 third person right, 1 third person left, 2 first person right, 3 first person left (anything else has no grip shift: the ground, a frame, the slot).
 * {@link #shift} gives {sx, sy, sz, tx, ty, tz}: translate the item's unit cube by s after placing the mesh and the grip point lies at t, where t is the point of the cube
 * the hand holds ({@link GripMath#handPoint}) in third person, and the place a sword's hilt lies ({@link GripMath#firstPersonTarget}) in first person.
 */
public final class GripState {
    public static final int TP_RIGHT = 0, TP_LEFT = 1, FP_RIGHT = 2, FP_LEFT = 3;

    /** The grip point in mesh space (x, y, z). */
    public final float[] grip;
    public final GripFinder.Source source;
    public final float fraction;
    private final GripMath.Display[] display;
    private final float[] box;                                                  // {x0, x1, y0, y1, z0, z1} of the body in mesh space; null = no first-person view limit
    private final float[][] cache = new float[4][];

    public GripState(GripFinder.Grip g, GripMath.Display[] display) {
        this(g, display, null);
    }

    public GripState(GripFinder.Grip g, GripMath.Display[] display, float[] box) {
        this.grip = new float[]{g.x(), g.y(), g.z()};
        this.source = g.source();
        this.fraction = g.fraction();
        this.display = display;
        this.box = box;
    }

    private float[] firstPerson;

    /** A mesh's `fpgrip` line: the point that lies at the hand in first person, for things that hang from the hand or stand round it and would else be below the screen. null = the grip itself. */
    public GripState firstPerson(float[] point) {
        firstPerson = point;
        return this;
    }

    /** The four hand display entries of a model json as a Display array (a missing entry is vanilla's NO_TRANSFORM). */
    public GripMath.Display display(int ctx) { return display == null || display[ctx] == null ? GripMath.Display.NONE : display[ctx]; }

    private float[] samples;                                                    // 4.45.0: the surface samples (mesh space) HoldFit measures; dropped once both third-person shifts are made
    private float[][] hold;                                                     // 4.45.0: HoldFit's extra move per third-person hand (right, left), unit cube

    /** 4.45.0 (docs/weapon_hold.md): this mesh is a hero weapon's, so the third-person shifts also clear the forearm and the torso ({@link HoldFit}); {@code samples} from {@link HoldFit#surfaceSamples}. */
    public GripState withHold(float[] samples) {
        this.samples = samples;
        return this;
    }

    /** HoldFit's two third-person moves, made once (the grip landed on the hand for each hand, then the rule), after which the samples are dropped. */
    private void makeHold(float[] place) {
        int n = samples.length / 3;
        float a = (float) Math.toRadians(place[2]);
        float[][] out = new float[2][];
        for (int ctx = TP_RIGHT; ctx <= TP_LEFT; ctx++) {
            boolean left = ctx == TP_LEFT;
            GripMath.Display d = display(ctx);
            float[] s = GripMath.shift(place, grip, GripMath.handPoint(d, left));
            float[] cube = new float[n * 3];
            for (int i = 0; i < n; i++) {
                float[] p = GripMath.cubePoint(place[0], place[1], place[2], place[3], place[4], samples[i * 3], samples[i * 3 + 1], samples[i * 3 + 2]);
                cube[i * 3] = p[0] + s[0];
                cube[i * 3 + 1] = p[1] + s[1];
                cube[i * 3 + 2] = p[2] + s[2];
            }
            out[ctx] = HoldFit.extra(cube, n, d, left, (float) Math.cos(a), (float) Math.sin(a));
        }
        hold = out;
        samples = null;
    }

    /** {sx, sy, sz, tx, ty, tz} for a context index 0..3 and the mesh's placement {ox, oy, angle, scale, ymin}; cached (the placement of a loaded mesh does not change). */
    public float[] shift(int ctx, float ox, float oy, float angle, float scale, float ymin) {
        float[] c = cache[ctx];
        if (c != null) return c;
        float[] place = {ox, oy, angle, scale, ymin};
        boolean left = ctx == TP_LEFT || ctx == FP_LEFT, fp = ctx >= FP_RIGHT;
        GripMath.Display d = display(ctx);
        float[] t = fp ? GripMath.firstPersonTarget(d, left) : GripMath.handPoint(d, left);
        float[] grip = fp && firstPerson != null ? left ? new float[]{firstPerson[0], firstPerson[1], -firstPerson[2]} : firstPerson : this.grip;      // the left hand holds it mirrored: inward is the other side
        float[] s = GripMath.shift(place, grip, t);
        if (!fp) {
            if (samples != null) makeHold(place);
            if (hold != null) s = new float[]{s[0] + hold[ctx][0], s[1] + hold[ctx][1], s[2] + hold[ctx][2]};      // 4.45.0: clear the forearm and the torso (HoldFit)
        }
        if (fp) {                                                              // first person: as far as the weapon stays in view (display_presets.py's camera bounds)
            float k = GripMath.firstPersonShare(place, box, s, d, left);
            s = new float[]{s[0] * k, s[1] * k, s[2] * k};
            float[] g = GripMath.cubePoint(place[0], place[1], place[2], place[3], place[4], grip[0], grip[1], grip[2]);
            t = new float[]{g[0] + s[0], g[1] + s[1], g[2] + s[2]};            // where the grip actually lies: the pivot of the oversize shrink
        }
        c = new float[]{s[0], s[1], s[2], t[0], t[1], t[2]};
        cache[ctx] = c;
        return c;
    }

    /** Packs the vertices of a layer ({x y z u v nx ny nz} each) into three floats per vertex for {@link GripFinder}. */
    public static float[] pack(List<float[]> verts) {
        float[] out = new float[verts.size() * 3];
        int i = 0;
        for (float[] v : verts) {
            out[i++] = v[0];
            out[i++] = v[1];
            out[i++] = v[2];
        }
        return out;
    }

    /** The body quads of an upgraded mesh as {x y z} vertices: only the static group "-" ({@code staticOnly}), or every group. */
    public static List<float[]> vuBody(com.newuniverse.nusmp.visual.genesis.VuMesh mesh, boolean staticOnly) {
        List<float[]> body = new java.util.ArrayList<>();
        for (com.newuniverse.nusmp.visual.genesis.VuMesh.Group g : mesh.groups) {
            if (staticOnly && !"-".equals(g.name)) continue;
            float[] a = g.verts[com.newuniverse.nusmp.visual.genesis.VuMesh.BODY];
            int n = g.count[com.newuniverse.nusmp.visual.genesis.VuMesh.BODY];
            for (int i = 0; i + 7 < n; i += com.newuniverse.nusmp.visual.genesis.VuMesh.FLOATS) body.add(new float[]{a[i], a[i + 1], a[i + 2]});
        }
        return body;
    }

    /** {x0, x1, y0, y1, z0, z1} of a layer's vertices (null for none): the box the first-person view limit looks at. */
    public static float[] box(List<float[]> verts) {
        if (verts == null || verts.isEmpty()) return null;
        float[] b = {Float.MAX_VALUE, -Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE};
        for (float[] v : verts) {
            for (int a = 0; a < 3; a++) {
                b[a * 2] = Math.min(b[a * 2], v[a]);
                b[a * 2 + 1] = Math.max(b[a * 2 + 1], v[a]);
            }
        }
        return b;
    }

    /**
     * The grip of a mesh from its body vertices and the facts about it; null when it has no body. {@code gripAtFlipped}: the runtime normaliser turned the mesh over along its
     * length (the mesh's {@code grip} line then measures from the other end).
     */
    public static GripFinder.Grip find(List<float[]> body, String gripClass, float classGrip, float override, float gripLine, boolean gripAtFlipped, float[] explicit) {
        if (body == null || body.isEmpty()) return null;
        float directive = Float.isNaN(gripLine) ? Float.NaN : gripAtFlipped ? 1f - gripLine : gripLine;
        float[] xyz = pack(body);
        return GripFinder.find(xyz, body.size(), gripClass, classGrip, override, directive, explicit);
    }
}
