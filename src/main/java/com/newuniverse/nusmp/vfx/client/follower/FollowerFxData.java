package com.newuniverse.nusmp.vfx.client.follower;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/**
 * One approved follower effect as tools/followers/bake_fx.py wrote it: a list of shapes (tracks), each with the ticks it lives and its numbers and colours at the key ticks, plus the pose of the caster per tick.
 * Blocks, the caster at 0,0,0 looking along +z. Pure Java, so the tests can read the real files.
 */
public final class FollowerFxData {
    static final int FACE = 0, FACE2 = 1, PLATE = 2, BOX = 3, GEM = 4, RING = 5, EYE_RING = 6, BALL = 7, RIM = 8, GLOW = 9, LINE = 10;
    /** moves with the caster; its marks are allies, not foes; its marks share the foes there are (a volley); turns with the body of the caster; also turns named groups of its look. */
    public static final int FOLLOW = 1, NEAR = 2, SHARE = 4, TURN = 8, GROUPS = 16;
    /** The order of the limbs in {@link #limb}. */
    public static final int ARM_R = 0, ARM_L = 1, LEG_R = 2, LEG_L = 3, HEAD = 4, BODY = 5;

    static final class Track {
        int kind, a, b, mark, nums, cols, start, end;
        int[] key;
        short[] num;                 // per number: its value at every key
        byte[] col;                  // per channel (a, r, g, b of every colour): its value at every key
        float scale;
    }
    /** A worn piece that is away while the effect shows it big. */
    public record Away(String group, int from, int to) {}

    public int ticks, flags;
    public float target, rigid;
    public float[] places = {};                      // x, z of every mark
    public final float[][] limb = new float[6][];    // per limb xRot, yRot, zRot of every tick, or null
    public float[] lift = {};
    public List<Away> away = List.of();
    /** Named groups of the look that the move turns (a jaw, wings): xRot, yRot, zRot of every tick. */
    public Map<String, float[]> turns = Map.of();
    /** The tracks that live in each tick. */
    Track[][] at;

    public static FollowerFxData read(InputStream raw) throws IOException {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(raw), 1 << 15))) {
            if (in.readByte() != 1) throw new IOException("unknown follower effect version");
            FollowerFxData d = new FollowerFxData();
            d.ticks = in.readUnsignedShort();
            d.target = in.readFloat();
            d.rigid = in.readFloat();
            d.flags = in.readByte();
            d.places = new float[in.readByte() * 2];
            for (int i = 0; i < d.places.length; i++) d.places[i] = in.readFloat();
            for (int n = in.readByte(); n > 0; n--) d.limb[in.readByte()] = shorts(in, (d.ticks + 1) * 3);
            if (in.readByte() != 0) d.lift = shorts(in, d.ticks + 1);
            List<Away> away = new ArrayList<>();
            for (int n = in.readByte(); n > 0; n--) away.add(new Away(new String(in.readNBytes(in.readByte()), StandardCharsets.UTF_8), in.readShort(), in.readShort()));
            d.away = List.copyOf(away);
            if ((d.flags & GROUPS) != 0) {
                Map<String, float[]> turns = new HashMap<>();
                for (int n = in.readByte(); n > 0; n--) turns.put(new String(in.readNBytes(in.readByte()), StandardCharsets.UTF_8), shorts(in, (d.ticks + 1) * 3));
                d.turns = Map.copyOf(turns);
            }
            List<List<Track>> at = new ArrayList<>();
            for (int t = 0; t <= d.ticks; t++) at.add(new ArrayList<>());
            for (int n = in.readUnsignedShort(); n > 0; n--) {
                Track t = track(in);
                for (int k = t.start; k <= Math.min(d.ticks, t.end); k++) at.get(k).add(t);
            }
            d.at = new Track[at.size()][];
            for (int t = 0; t < d.at.length; t++) d.at[t] = at.get(t).toArray(new Track[0]);
            return d;
        }
    }

    private static float[] shorts(DataInputStream in, int n) throws IOException {
        float[] out = new float[n];
        for (int i = 0; i < n; i++) out[i] = in.readShort() / 1000f;
        return out;
    }

    private static Track track(DataInputStream in) throws IOException {
        Track t = new Track();
        t.kind = in.readByte();
        t.a = in.readByte();
        t.b = in.readByte();
        t.mark = in.readByte();
        t.nums = in.readByte();
        t.cols = in.readByte();
        t.start = in.readUnsignedByte();
        in.readShort();
        int keys = in.readUnsignedByte();
        t.scale = in.readFloat();
        t.key = new int[keys];
        for (int i = 0; i < keys; i++) t.key[i] = in.readUnsignedByte();
        t.end = t.start + t.key[keys - 1];
        t.num = new short[t.nums * keys];
        for (int i = 0; i < t.num.length; i++) t.num[i] = (short) (in.readShort() + (i % keys == 0 ? 0 : t.num[i - 1]));
        t.col = new byte[t.cols * 4 * keys];
        for (int i = 0; i < t.col.length; i++) t.col[i] = (byte) (in.readByte() + (i % keys == 0 ? 0 : t.col[i - 1]));
        return t;
    }

    /** The angle {@code axis} (0 x, 1 y, 2 z) of a limb at a time, slid between the ticks. */
    public float angle(int part, int axis, float time) { return slide(limb[part], axis, time); }

    /** The same for the angles of a group in {@link #turns}. */
    public float slide(float[] r, int axis, float time) {
        int i = Math.min(ticks, (int) time), j = Math.min(ticks, i + 1);
        return r[i * 3 + axis] + (r[j * 3 + axis] - r[i * 3 + axis]) * (time - i);
    }

    public float lift(float time) {
        if (lift.length == 0) return 0f;
        int i = Math.min(ticks, (int) time), j = Math.min(ticks, i + 1);
        return lift[i] + (lift[j] - lift[i]) * (time - i);
    }
}
