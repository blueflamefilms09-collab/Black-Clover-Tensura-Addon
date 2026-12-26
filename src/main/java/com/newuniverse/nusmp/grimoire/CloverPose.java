package com.newuniverse.nusmp.grimoire;

/**
 * The motion of a clover grimoire, as in the film the owner approved: the boards swing on their hinge a touch too far and settle, the pages turn one after the other, bending as they go. All maths, no
 * game classes. Positions are model units (0..16) in the book's own X / Z plane; the closed book is the item's (front +Z, spine -X), the open one lies with its spine at +Z and its pages towards -Z,
 * where the owner stands.
 */
public final class CloverPose {
    private CloverPose() {}

    /** Ticks of the swing (0.75 s), of the settling after it, and of the closing. */
    public static final float SWING = 15f, SETTLE = 7f, CLOSE = 12f;
    /** Angle of an open board from the flat, in degrees, and how much of the swing it goes too far. */
    public static final float OPEN = 23f, OVER = .10f;
    /** A page: ticks to turn, ticks to the next one; pages turned when the book has opened and on a change of spell; most in the air at once. */
    public static final float LEAF = 12.4f, NEXT = 2.6f;
    public static final int FIRST_LEAVES = 6, SPELL_LEAVES = 3, MAX_LEAVES = 6, SEGMENTS = 8;
    /** Where the hinge of the open book is, in front of the middle (the V reaches back over it). */
    private static final float HINGE = 2.0f;

    /** A turn about the vertical and a shift: x' = c x + s z + tx, z' = c z - s x + tz. */
    public static final class Turn {
        public float c = 1, s, tx, tz;

        public float x(float x, float z) { return c * x + s * z + tx; }
        public float z(float x, float z) { return c * z - s * x + tz; }

        /** This = turn by {@code a} after a shift by (px, pz), then a shift by (qx, qz). */
        Turn set(double a, double px, double pz, double qx, double qz) {
            c = (float) Math.cos(a); s = (float) Math.sin(a);
            tx = (float) (c * px + s * pz + qx); tz = (float) (c * pz - s * px + qz);
            return this;
        }

        /** This = {@code o} after this. */
        Turn then(Turn o) {
            float nc = o.c * c - o.s * s, ns = o.c * s + o.s * c, x = o.x(tx, tz), z = o.z(tx, tz);
            c = nc; s = ns; tx = x; tz = z;
            return this;
        }
    }

    public static float ease(float t) {
        t = t <= 0 ? 0 : Math.min(t, 1);
        return t * t * (3 - 2 * t);
    }

    /** How open the book is {@code since} ticks after it began to open: 0 .. 1, a little over 1 on the way, then exactly 1. */
    public static float opening(float since) {
        return ease(since / SWING) + OVER * (float) Math.sin(Math.PI * ease((since - SWING * .8f) / (SWING * .2f + SETTLE)));
    }

    /** How open it is {@code back} ticks after it began to close from {@code from}. */
    public static float closing(float from, float back) { return from * (1 - ease(back / CLOSE)); }

    private static double angle(float open) { return Math.toRadians(90 - (90 - OPEN) * open); }

    /** The book as a whole: it turns its spine to the onlookers while it opens. */
    private static Turn body(Turn out, CloverMesh.Body b, float open) {
        float o = Math.max(0, Math.min(1, open));
        return out.set(Math.PI / 2 * (1 + o), -8, -8, 8 - (b.hw() + .1) * (1 - o), 8 + HINGE * o);
    }

    /** One half of the book: {@code front} = the front board with its pages. */
    public static Turn half(Turn out, Turn tmp, CloverMesh.Body b, boolean front, float open) {
        double a = angle(open), side = front ? -1 : 1;
        out.set(front ? Math.PI + a : -a, b.hw() - 8 + .1, -(8 - side * b.gap()), 8 + side * b.gap() * Math.sin(a), 8);
        return out.then(body(tmp, b, open));
    }

    /** The spine; it is pressed flat by {@link #press} first. */
    public static Turn spine(Turn out, Turn tmp, CloverMesh.Body b, float open) {
        out.set(-Math.PI / 2, b.hw() - 8, -8, 8, 8 + .1 - .25 * Math.max(0, Math.min(1, open)));
        return out.then(body(tmp, b, open));
    }

    /** The spine's thickness: the open boards stand closer than the closed ones. */
    public static float press(CloverMesh.Body b, float open) { return (float) ((b.gap() * Math.sin(angle(open)) + b.board()) / (b.gap() + b.board())); }

    /**
     * A turning page: the points of its two faces from the hinge to the free edge, {@code out} = (x, z) of the reader's right face at 0 .., of its other face at 2 (SEGMENTS + 1) .. .
     * {@code t} 0 = lies on the reader's right, 1 = on the left; a book that closes presses it upright between its boards.
     */
    public static void leaf(float[] out, Turn tmp, CloverMesh.Body b, float open, float t) {
        body(tmp, b, open);
        double top = Math.min(Math.PI / 2 - .02, angle(open) + .14), base = top + (Math.PI - 2 * top) * t, x = 8, z = 8 + b.gap() * .5, w = (2 * b.hw() - .5) / SEGMENTS;
        for (int j = 0; j <= SEGMENTS; j++) {
            double a = base - Math.sin(Math.PI * t) * 1.15 * (j / (double) SEGMENTS - .15);
            a = Math.min(Math.PI - top * .85, Math.max(top * .85, a));
            for (int face = 0; face < 2; face++) {
                double off = face == 0 ? .03 : -.03;
                float px = (float) (x - Math.sin(a) * off), pz = (float) (z + Math.cos(a) * off);
                int i = 2 * (j + face * (SEGMENTS + 1));
                out[i] = tmp.x(px, pz); out[i + 1] = tmp.z(px, pz);
            }
            x += Math.cos(a) * w; z += Math.sin(a) * w;
        }
    }

    /** The bent plane between the pages and the boards, where the spell circle stands: the point {@code r} units from the hinge on one side. */
    public static void behind(float[] out, Turn tmp, CloverMesh.Body b, float open, boolean front, float r) {
        body(tmp, b, open);
        double a = angle(open), side = front ? -1 : 1;
        float x = (float) (8 + side * Math.cos(a) * r), z = (float) (8 + .08 + Math.sin(a) * r);
        out[0] = tmp.x(x, z); out[1] = tmp.z(x, z);
    }
}
