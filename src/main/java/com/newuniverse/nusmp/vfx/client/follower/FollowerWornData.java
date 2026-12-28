package com.newuniverse.nusmp.vfx.client.follower;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.GZIPInputStream;

/**
 * A follower's look as armour for anybody (7.82.0), as tools/armour/followers/bake.py wrote it: which quads of the {@link FollowerLookData} belong to which piece (hair, beard and weapons to none), and the painted clothes as
 * shells around the body. Pure Java, so the tests can read the real files.
 */
public final class FollowerWornData {
    /** The pieces; 0 is not worn. */
    public static final int HEAD = 1, BODY = 2, LEGS = 3, FEET = 4;

    public final FollowerLookData look;
    /** How much lower the headgear sits than on the follower, in blocks. */
    public float down;
    /** [run][piece] the quads of a piece, largest first, and how many of them are drawn whole, simpler and from far away. */
    public final int[][][] quads, upto;
    public byte[] slot, limb;
    /** 3 and 20 (x y z u v, four times) a shell quad; the blocks of its limb. */
    public float[] normal, vertex;

    private FollowerWornData(FollowerLookData look) {
        this.look = look;
        quads = new int[look.runs.length][5][];
        upto = new int[look.runs.length][5][3];
    }

    public static FollowerWornData read(InputStream raw, FollowerLookData look) throws IOException {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(raw)))) {
            if (in.readByte() != 1) throw new IOException("unknown follower armour version");
            FollowerWornData d = new FollowerWornData(look);
            d.down = in.readFloat();
            byte[] slots = in.readNBytes(in.readUnsignedShort());
            int at = 0;
            for (int r = 0; r < look.runs.length; r++) {
                FollowerLookData.Run run = look.runs[r];
                if (at + run.count > slots.length) throw new IOException("made for another look: " + slots.length + " quads");
                int[] n = new int[5];
                for (int q = 0; q < run.count; q++) n[slots[at + q]]++;
                for (int s = 0; s < 5; s++) d.quads[r][s] = new int[n[s]];
                n = new int[5];
                for (int q = 0; q < run.count; q++) {
                    int s = slots[at + q];
                    d.quads[r][s][n[s]++] = q;
                    d.upto[r][s][0]++;
                    if (q < run.mid) d.upto[r][s][1]++;
                    if (q < run.far) d.upto[r][s][2]++;
                }
                at += run.count;
            }
            if (at != slots.length) throw new IOException("made for another look: " + slots.length + " quads, not " + at);
            int shells = in.readUnsignedShort();
            d.slot = new byte[shells];
            d.limb = new byte[shells];
            d.normal = new float[shells * 3];
            d.vertex = new float[shells * 20];
            for (int q = 0; q < shells; q++) {
                d.slot[q] = in.readByte();
                d.limb[q] = in.readByte();
                for (int k = 0; k < 3; k++) d.normal[q * 3 + k] = in.readByte() / 127f;
                for (int k = 0; k < 20; k++) d.vertex[q * 20 + k] = in.readFloat();
            }
            return d;
        }
    }

    /** Where a corner of the look sits on the wearer's limb: slim arms are widened to the four pixels every armour has. */
    public float x(int limb, float x) {
        if (!look.slim || limb > FollowerFxData.ARM_L) return x;
        float s = limb == FollowerFxData.ARM_R ? 1f : -1f, in = 1f / 16;
        return s * (in + (s * x - in) * 4f / 3f);
    }
}
