package com.newuniverse.nusmp.saiyan;

import java.util.List;

/** Plain java, no Minecraft: java -cp <mod classes> com.newuniverse.nusmp.saiyan.SaiyanHairCheck . Checks the limits of the mod's own self-test on the new layout, then pushes the flow hard. */
public final class SaiyanHairCheck {
    public static void main(String[] a) {
        for (String shape : SaiyanHair.SHAPES) for (boolean far : new boolean[]{false, true}) {
            List<StrandHair.Strand> l = SaiyanSpikes.layout(shape, far);
            ok(l.size() <= StrandHair.MAX_STRANDS, shape + " strands " + l.size());
            ok(StrandHair.cubeCount(l) <= (far ? StrandHair.MAX_FAR_CUBES : StrandHair.MAX_CUBES), shape + " cubes " + StrandHair.cubeCount(l));
            for (StrandHair.Strand s : l) {
                ok(s.segs() <= StrandHair.MAX_SEGS, shape + " segments");
                for (float[] c : StrandHair.cubes(s)) for (float v : c) ok(Float.isFinite(v) && Math.abs(v) <= 60, shape + " corner " + v);
            }
        }
        HairFlow.State st = new HairFlow.State();
        java.util.Random r = new java.util.Random(7);
        for (int t = 0; t < 20000; t++) {
            boolean bad = t % 50 == 0;
            st.tick(r.nextFloat() * 3, bad ? Float.NaN : r.nextFloat() * 20 - 10, r.nextFloat() * 720 - 360, bad ? Float.POSITIVE_INFINITY : r.nextFloat() * 20 - 10, t % 40 == 0);
            HairFlow.Flow f = st.at(r.nextFloat());
            StrandHair.Strand s = SaiyanSpikes.layout("ss3", false).get(t % 17);
            for (int k = 0; k < s.segs(); k++) {
                float x = HairFlow.x(s, t % 17, k, t, 1, 1, f), z = HairFlow.z(s, t % 17, k, t, 1, f);
                ok(Float.isFinite(x) && Float.isFinite(z) && Math.abs(x) < 4 && Math.abs(z) < 1.2, "flow " + x + " " + z);
            }
        }
        for (int t = 0; t < 200; t++) st.tick(0, 0, 0, 0, false);
        HairFlow.Flow f = st.at(1);
        ok(Math.abs(f.wind()) + Math.abs(f.speed()) + Math.abs(f.turn()) + Math.abs(f.fall()) + f.flash() < .01F, "comes to rest " + f);
        StrandHair.Strand s = SaiyanSpikes.layout("ss", false).get(3);
        ok(HairFlow.x(s, 3, 0, 9, 0, 1, null) == s.bendAt(0) + StrandHair.swayX(3, 0, 9, 0, 1), "null flow = the old motion");
        System.out.println("ALL OK");
    }
    private static void ok(boolean b, String what) { if (!b) throw new AssertionError(what); }
}
