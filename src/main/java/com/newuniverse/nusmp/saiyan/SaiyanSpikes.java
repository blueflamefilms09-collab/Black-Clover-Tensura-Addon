package com.newuniverse.nusmp.saiyan;

import com.newuniverse.nusmp.saiyan.StrandHair.Strand;
import java.util.ArrayList;
import java.util.List;

/**
 * The Saiyan hair of every form as a FEW WIDE WEDGES that overlap round the whole skull and end in a point, like the anime. OWNER-APPROVED LOOK: do not change these shapes, only the motion in HairFlow moves them. It only replaces the LAYOUT: StrandHairModel, the colours, the
 * glow and the growing animation stay. Use: first line of {@code StrandHair.layout(shape, far)}: {@code if (spikes()) return SaiyanSpikes.layout(shape, far);}
 * <p>Why it looks like hair: every piece of a spike is the same fraction shorter AND narrower than the one before, so the outline is a straight wedge. Many thin spikes look like a sea urchin.
 * <p>Model space of the head part: pixels, y DOWN, head = x -4..4, y -8..0, z -4..4 (front is -z).
 */
public final class SaiyanSpikes {
    private SaiyanSpikes() {}
    private static final float SHRINK = .68F, HANG = .84F;

    /** One spike: yaw 0 = front, 90 = the player's right, 180 = back. lean 0 = straight up, 90 = flat outwards, 170 = hanging down. len = root to tip in pixels. curl below 0 bends it upwards. */
    private record S(float yaw, float lean, float len, float width, int segs, float curl) {}
    private static S s(double yaw, double lean, double len, double width, int segs, double curl) { return new S((float) yaw, (float) lean, (float) len, (float) width, segs, (float) curl); }

    // Biggest first in every list: the far model keeps the first ones. Left and right differ on purpose; a perfect mirror looks like a helmet.
    /** Super Saiyan: a flame. Everything sweeps up, the tallest spike is off centre, short ones close the sides and the nape. */
    private static final List<S> SUPER = List.of(
            s(150, 10, 15, 7.4, 5, -2), s(48, 24, 13.5, 6.8, 5, -4), s(-42, 27, 12.5, 6.8, 5, -4), s(94, 42, 13, 6.6, 5, -6), s(-92, 46, 12.5, 6.6, 5, -6), s(178, 40, 13, 7, 5, -4),
            s(132, 58, 11.5, 6, 5, -6), s(-134, 56, 11.5, 6, 5, -6), s(4, 34, 10, 6.4, 5, -7), s(84, 80, 8.5, 5.2, 4, -9), s(-84, 83, 8.5, 5.2, 4, -9), s(168, 82, 8, 6, 4, -7), s(-152, 90, 7, 5, 4, -7), s(140, 94, 7, 5, 4, -7),
            s(30, 154, 3.2, 2, 2, 4), s(-16, 154, 3.6, 2.2, 2, 4));
    /** Goku's everyday cut: big locks thrown out to both sides, two on one side and three on the other, a fringe in front. */
    private static final List<S> BASE = List.of(
            s(-66, 44, 13, 7, 5, 4), s(62, 34, 13.5, 7, 5, 5), s(96, 66, 13, 6.4, 5, 2), s(-100, 74, 12.5, 6.4, 5, 2), s(172, 26, 11.5, 7, 5, 6), s(138, 60, 11, 6.2, 5, 3), s(-140, 54, 11.5, 6.2, 5, 3),
            s(-18, 32, 9.5, 6.4, 5, 9), s(-82, 102, 8, 5, 4, 0), s(84, 98, 8, 5, 4, 0), s(176, 84, 8.5, 6.2, 4, 2), s(140, 104, 6.5, 4.8, 4, -3), s(-142, 106, 6.5, 4.8, 4, -3),
            s(36, 140, 4.6, 3.2, 3, 5), s(5, 144, 3.6, 3.2, 3, 5), s(-28, 138, 4.6, 3.2, 3, 5));
    /** The long mane of Super Saiyan 3: a crest in front, everything else falls down the back to the waist in heavy locks. */
    private static final List<S> MANE = List.of(
            s(180, 152, 27, 7, 5, 4), s(156, 148, 25.5, 6.4, 5, 4), s(-155, 149, 26, 6.4, 5, 4), s(130, 144, 21, 5.8, 5, 5), s(-131, 143, 21.5, 5.8, 5, 5), s(170, 108, 22, 7, 5, 13), s(-160, 110, 21, 6.6, 5, 13),
            s(12, 18, 10, 6.4, 5, 5), s(58, 38, 10, 6, 5, 4), s(-52, 40, 10.5, 6, 5, 4), s(176, 48, 13, 7, 5, 13), s(104, 62, 11, 6, 5, 8), s(-104, 64, 11, 6, 5, 8), s(100, 100, 10, 5.2, 4, 8), s(-100, 101, 10, 5.2, 4, 8));
    /** Super Saiyan 4: wild and black, shoulder length, one long lock over each collar bone. */
    private static final List<S> WILD = List.of(
            s(160, 12, 13.5, 7.2, 5, 4), s(54, 32, 13, 6.8, 5, 3), s(-50, 36, 13, 6.8, 5, 3), s(94, 56, 14, 6.6, 5, 5), s(-92, 59, 14, 6.6, 5, 5), s(178, 50, 14, 7, 5, 8), s(180, 128, 17, 7, 5, 4), s(146, 122, 16, 6.2, 5, 6),
            s(-144, 123, 16, 6.2, 5, 6), s(132, 72, 13.5, 6, 5, 8), s(-134, 70, 13.5, 6, 5, 8), s(-6, 30, 10, 6.2, 5, 7), s(106, 98, 11, 5.4, 4, 7), s(-106, 99, 11, 5.4, 4, 7), s(60, 154, 12.5, 3.8, 4, 3), s(-60, 155, 12.5, 3.8, 4, 3),
            s(24, 148, 3.8, 2.6, 3, 5), s(-24, 150, 4, 2.6, 3, 5));

    public static List<Strand> layout(String shape, boolean far) {
        return switch (shape) {
            case "base" -> build(BASE, 1, 1, far);
            case "god" -> build(BASE, .94F, .95F, far);                                          // the same cut, slimmer
            case "ui" -> build(BASE, 1.08F, .8F, far);                                           // the same cut, lifted by the rising ki
            case "ss2" -> build(SUPER, 1.22F, .84F, far);                                        // longer, sharper, more upright
            case "ss3" -> build(MANE, 1, 1, far);
            case "ss4" -> build(WILD, 1, 1, far);
            default -> build(SUPER, 1, 1, far);
        };
    }

    private static List<Strand> build(List<S> spikes, float len, float lean, boolean far) {
        List<Strand> out = new ArrayList<>();
        // the scalp: two flat blocks, so no skin shows between the roots. Low at the back, above the brows in front
        out.add(new Strand("crown", 0, -5.9F, -1.3F, 0, 0, 1, 2.6F, 8.7F, 1, 1, 0));
        out.add(new Strand("crown", 0, -1.6F, 1.3F, 0, 0, 1, 6.9F, 8.7F, 1, 1, 0));
        int n = far ? Math.min(12, spikes.size()) : spikes.size();
        for (int i = 0; i < n; i++) {
            S s = spikes.get(i);
            boolean hangs = s.lean > 106, fringe = s.width < 3.5F && s.len < 7, lock = hangs && !fringe;
            float tilt = hangs ? s.lean : s.lean * lean;
            int segs = far ? Math.min(3, s.segs) : s.segs;
            // the root: in the middle of the head for an upright spike, at the rim for a flat one, just outside the scalp for a hanging one
            double yaw = Math.toRadians(s.yaw), box = Math.max(Math.abs(Math.sin(yaw)), Math.abs(Math.cos(yaw)));
            double r = hangs ? (fringe ? 4.2 : 3.7) / box : Math.min(2.7 / box, 3.2) * Math.min(1, tilt / 48);
            float y = fringe ? -6.4F : hangs ? -5.4F + (s.lean - 100) * .03F : -6.9F + Math.max(0, tilt - 35) * .05F;
            // a wedge: length and width shrink alike. A long hanging lock keeps its width for longer and only then runs out
            float shrink = (float) Math.pow(lock ? HANG : SHRINK, (s.segs - 1F) / Math.max(1, segs - 1)), taper = lock ? (float) Math.pow(.3, 1.0 / Math.max(1, segs - 1)) : shrink, sum = 0;
            for (int k = 0; k < segs; k++) sum += (float) Math.pow(shrink, k);
            String region = s.lean < 25 ? "crown" : Math.abs(s.yaw) < 50 ? "front" : Math.abs(s.yaw) < 125 ? "side" : "back";
            out.add(new Strand(region, (float) (-Math.sin(yaw) * r), y, (float) (-Math.cos(yaw) * r), s.yaw, tilt, segs, s.len * (hangs ? 1 : len) / sum, s.width, taper, shrink, s.curl * s.segs / segs));
        }
        return List.copyOf(out);
    }
}
