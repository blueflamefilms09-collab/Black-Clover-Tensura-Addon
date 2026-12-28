package com.newuniverse.nusmp.vfx.client.follower;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

/**
 * One approved follower look as tools/followers/bake_looks.py wrote it: the quads of everything worn and held, limb by limb, and the groups that move by themselves. Blocks, in the space of the vanilla limb
 * (y down, front -z). Pure Java, so the tests can read the real files.
 */
public final class FollowerLookData {
    /** The order of the limbs, as in {@link FollowerFxData}. */
    public static final int LIMBS = 6;
    /** Which hand a group belongs to: it is left out when that hand holds something of the owner's. */
    public static final int WORN = 0, MAIN_HAND = 1, OFF_HAND = 2;

    /** A light that breathes: colour, speed and range of a weapon's glow. */
    public record Pulse(int rgb, float speed, float min, float max) {
        /** as VariantRules.pulse draws a weapon's glow */
        public float at(float age) { return min + (max - min) * (0.5f + 0.5f * (float) Math.sin(age * speed)); }
    }
    /** Quads of one kind, largest first. {@code mid} and {@code far}: how many are drawn from further away. */
    public static final class Run {
        public boolean add;
        public Pulse pulse;
        public int count, mid, far;
        public byte[] group;
        public boolean[] bright;
        public float[] normal;       // 3 a quad
        public float[] vertex;       // x y z u v, four times a quad
        /** How far each corner goes when the bow is fully drawn (12 a quad), null for a quad that stays; the whole array is null for a look without a bow. */
        public float[][] pulled;
    }
    static final class Group {
        String name;
        int limb, parent, hang, held, step, source;
        float late, period, bobPeriod, bobLate, speed, cap;
        boolean out, up;
        float[] pivot, sway, bob, axis, walk;
    }

    public boolean slim;
    /** xRot, yRot, zRot of every limb as it stands. */
    public final float[] rest = new float[LIMBS * 3];
    /** Share of the walk swing of the right and left arm, and how far that arm goes out per radian it swings back. */
    public final float[] swing = new float[2], out = new float[2];
    Group[] groups;
    public Run[] runs;
    /** It holds a bow whose string can be drawn. */
    public boolean bow;

    public static FollowerLookData read(InputStream raw) throws IOException {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(raw), 1 << 15))) {
            int version = in.readByte();
            if (version != 1 && version != 2) throw new IOException("unknown follower look version");
            FollowerLookData d = new FollowerLookData();
            d.slim = in.readBoolean();
            fill(in, d.rest);
            fill(in, d.swing);
            fill(in, d.out);
            Pulse[] pulses = new Pulse[in.readByte()];
            for (int i = 0; i < pulses.length; i++) pulses[i] = new Pulse(in.readInt(), in.readFloat(), in.readFloat(), in.readFloat());
            d.groups = new Group[in.readByte()];
            for (int i = 0; i < d.groups.length; i++) {
                Group g = d.groups[i] = new Group();
                g.name = new String(in.readNBytes(in.readByte()), StandardCharsets.UTF_8);
                g.limb = in.readByte();
                g.parent = in.readByte();
                g.hang = in.readByte();
                g.held = in.readByte();
                g.pivot = fill(in, new float[3]);
                g.sway = fill(in, new float[3]);
                g.period = in.readFloat();
                g.late = in.readFloat();
                g.out = in.readBoolean();
                g.bob = fill(in, new float[3]);
                g.bobPeriod = in.readFloat();
                g.bobLate = in.readFloat();
                g.up = in.readBoolean();
                g.axis = fill(in, new float[3]);
                g.speed = in.readFloat();
                g.step = in.readByte();
                g.source = in.readByte();
                g.walk = fill(in, new float[3]);
                g.cap = in.readFloat();
                if (g.parent >= i || g.limb < 0 || g.limb >= LIMBS) throw new IOException("bad follower look group " + g.name);
            }
            d.runs = new Run[in.readByte()];
            for (int i = 0; i < d.runs.length; i++) {
                Run r = d.runs[i] = new Run();
                r.add = in.readByte() == 2;
                r.pulse = pulses[in.readByte()];
                r.count = in.readUnsignedShort();
                r.mid = in.readUnsignedShort();
                r.far = in.readUnsignedShort();
                r.group = new byte[r.count];
                r.bright = new boolean[r.count];
                r.normal = new float[r.count * 3];
                r.vertex = new float[r.count * 20];
                for (int q = 0; q < r.count; q++) {
                    r.group[q] = in.readByte();
                    r.bright[q] = in.readBoolean();
                    for (int k = 0; k < 3; k++) r.normal[q * 3 + k] = in.readByte() / 127f;
                    for (int k = 0; k < 20; k++) r.vertex[q * 20 + k] = in.readFloat();
                    if (version == 2 && in.readBoolean()) { if (r.pulled == null) r.pulled = new float[r.count][]; r.pulled[q] = fill(in, new float[12]); d.bow = true; }
                }
            }
            return d;
        }
    }

    private static float[] fill(DataInputStream in, float[] out) throws IOException {
        for (int i = 0; i < out.length; i++) out[i] = in.readFloat();
        return out;
    }

    /** The number of a group, or -1. */
    public int find(String name) { for (int i = 0; i < groups.length; i++) if (groups[i].name.equals(name)) return i; return -1; }
    public int groups() { return groups.length; }
    public int limb(int group) { return groups[group].limb; }
    public String name(int group) { return groups[group].name; }
    public int held(int group) { return groups[group].held; }
}
