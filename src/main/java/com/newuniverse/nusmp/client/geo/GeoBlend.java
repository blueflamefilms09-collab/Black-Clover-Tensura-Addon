package com.newuniverse.nusmp.client.geo;

import java.util.Map;
import java.util.TreeSet;

/**
 * Three clips of one animation file mixed by weight (Black Asta's wings: folded, spread, beating), so a wing opens instead of jumping from one clip to the next. The clip that comes out is one object that is
 * written anew for every wearer: draw it before the next {@link #mix}. Render thread only; nothing is allocated per frame.
 */
public final class GeoBlend {
    private final String a, b, c;
    private final GeoAnim.Clip out = new GeoAnim.Clip("blend");
    private final float[] one = new float[3];
    private GeoAnim from;
    private GeoAnim.Clip ca, cb, cc;
    private GeoAnim.BoneAnim[][] in = {};
    private float[][] rotation = {}, position = {};

    public GeoBlend(String a, String b, String c) { this.a = a; this.b = b; this.c = c; }

    /** a towards b by {@code toB}, and that towards c by {@code toC} (0..1); null when the file lacks one of the clips. */
    public GeoAnim.Clip mix(GeoAnim anim, float seconds, float toB, float toC) {
        if (anim == null) return null;
        if (anim != from) read(anim);
        if (ca == null || cb == null || cc == null) return null;
        float wc = toC, wb = toB * (1 - toC), wa = 1 - wb - wc;
        float ta = ca.time(seconds), tb = cb.time(seconds), tc = cc.time(seconds);
        for (int i = 0; i < in.length; i++) {
            float[] r = rotation[i], p = position[i];
            r[0] = r[1] = r[2] = p[0] = p[1] = p[2] = 0;
            add(in[i][0], ta, wa, r, p);
            add(in[i][1], tb, wb, r, p);
            add(in[i][2], tc, wc, r, p);
        }
        return out;
    }

    private void add(GeoAnim.BoneAnim bone, float t, float w, float[] r, float[] p) {
        if (bone == null || w <= 0) return;
        if (bone.rotation != null && bone.rotation.sampleInto(t, one)) for (int k = 0; k < 3; k++) r[k] += one[k] * w;
        if (bone.position != null && bone.position.sampleInto(t, one)) for (int k = 0; k < 3; k++) p[k] += one[k] * w;
    }

    /** Once per loaded file. */
    private void read(GeoAnim anim) {
        from = anim;
        ca = anim.clip(a);
        cb = anim.clip(b);
        cc = anim.clip(c);
        out.bones.clear();
        if (ca == null || cb == null || cc == null) return;
        TreeSet<String> names = new TreeSet<>(ca.bones.keySet());
        names.addAll(cb.bones.keySet());
        names.addAll(cc.bones.keySet());
        in = new GeoAnim.BoneAnim[names.size()][];
        rotation = new float[in.length][3];
        position = new float[in.length][3];
        int i = 0;
        for (String n : names) {
            in[i] = new GeoAnim.BoneAnim[]{ca.bones.get(n), cb.bones.get(n), cc.bones.get(n)};
            GeoAnim.BoneAnim o = new GeoAnim.BoneAnim();
            o.rotation = new GeoAnim.Track(new float[]{0}, new float[][]{rotation[i]});
            o.position = new GeoAnim.Track(new float[]{0}, new float[][]{position[i]});
            out.bones.put(n, o);
            i++;
        }
    }

    /** For the unit test: the mixed turn of one bone. */
    float[] turn(String bone) {
        for (Map.Entry<String, GeoAnim.BoneAnim> e : out.bones.entrySet()) if (e.getKey().equals(bone)) return e.getValue().rotation.value[0];
        return null;
    }
}
