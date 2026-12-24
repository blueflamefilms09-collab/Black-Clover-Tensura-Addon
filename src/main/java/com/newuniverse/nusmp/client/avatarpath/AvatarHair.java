package com.newuniverse.nusmp.client.avatarpath;

import com.newuniverse.nusmp.client.geo.GeoModelData;
import net.minecraft.Util;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Lets long hair swing: seven hairstyles have joints in their file (bones {@code sway_<root>_<back|side|front>_<strand>_<place>_<length>}, made by docs/previews/avatar_looks/styles/bake_sway.py), and this turns
 * them just before the hair is drawn. At most 16 joints a head; nothing is allocated per frame. Render thread only: every wearer of a style shares its bones, so each sets all of them before its own draw.
 */
final class AvatarHair {
    private AvatarHair() {}

    /** One joint: how its strand hangs, which strand it is, its place in it (0 = the top) and how many pieces the strand has. */
    record Joint(GeoModelData.Bone bone, char how, int strand, int place, int length) {}

    private static final class Now {
        float turn, fall;
        long last;
    }

    private static final Map<LivingEntity, Now> NOW = new WeakHashMap<>();

    static List<Joint> joints(GeoModelData hair) {
        List<Joint> out = new ArrayList<>();
        if (hair != null) for (GeoModelData.Bone b : hair.roots) collect(b, out);
        return List.copyOf(out);
    }

    private static void collect(GeoModelData.Bone b, List<Joint> out) {
        if (b.name.startsWith("sway_")) {
            String[] n = b.name.split("_");
            out.add(new Joint(b, n[2].charAt(0), Integer.parseInt(n[3]), Integer.parseInt(n[4]), Integer.parseInt(n[5])));
        }
        for (GeoModelData.Bone c : b.children) collect(c, out);
    }

    static void move(List<Joint> joints, LivingEntity e, ModelPart head, float swing, float amount) {
        if (joints.isEmpty()) return;
        if (!AvatarLookConfig.hairSway()) {
            for (Joint j : joints) j.bone.rx = j.bone.rz = 0;
            return;
        }
        Now n = NOW.computeIfAbsent(e, k -> new Now());
        long now = Util.getMillis();
        float ease = 1 - (float) Math.exp(-8 * Math.min(.1f, (now - n.last) / 1000f));
        n.last = now;
        n.turn += (Mth.clamp(Mth.wrapDegrees(e.yHeadRot - e.yHeadRotO) / 12, -1, 1) - n.turn) * ease;
        n.fall += ((e.onGround() ? 0 : Mth.clamp((float) (e.yo - e.getY()) * 60, 0, 50)) - n.fall) * ease;
        pose(joints, swing * .6662f, Math.min(1, amount), n.turn, head.xRot * Mth.RAD_TO_DEG, n.fall, now % 6000 / 6000f * Mth.TWO_PI);
    }

    /** {@code step}, {@code clock}: radians. {@code go}: 0 standing to 1 running. {@code turn}: -1 to 1, head turning left or right. {@code pitch}: degrees, below 0 looks up. {@code fall}: degrees the wind lifts it. */
    static void pose(List<Joint> joints, float step, float go, float turn, float pitch, float fall, float clock) {
        for (Joint j : joints) {
            float late = step - (50f * j.place / Math.max(1, j.length - 1) + 25 * j.strand) * Mth.DEG_TO_RAD, share = j.place == 0 ? 1 : .55f / (j.length - 1);      // lower pieces follow later
            float idle = 1.6f * Mth.sin(clock + (70 * j.strand - 40 * j.place) * Mth.DEG_TO_RAD), bounce = Mth.sin(2 * late);
            float lift = switch (j.how) {
                case 'b' -> go * (26 + 6 * bounce) + Math.abs(idle) + fall;
                case 's' -> go * (18 + 6 * bounce) + fall;
                default -> -go * (5 + 4 * bounce);
            } * share;
            // hair hangs down whichever way the head tips, and never into the body
            if (j.place == 0) lift -= j.how == 'f' ? Math.max(0, pitch) : pitch < 0 ? pitch : pitch * .3f;
            j.bone.rx = -lift;
            j.bone.rz = (go * 7 * Mth.sin(late) - turn * 24 + idle) * share;
        }
    }
}
