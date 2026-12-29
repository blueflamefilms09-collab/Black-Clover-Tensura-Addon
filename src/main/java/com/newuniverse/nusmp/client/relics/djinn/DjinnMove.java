package com.newuniverse.nusmp.client.relics.djinn;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.client.SafeAdditive;
import com.newuniverse.nusmp.client.relics.djinn.DjinnClientState.Snap;
import com.newuniverse.nusmp.client.relics.djinn.DjinnMeshes.Piece;
import com.newuniverse.nusmp.mesh.MeshText;
import com.newuniverse.nusmp.perf.PerfSettings;
import com.newuniverse.nusmp.relics.djinn.Djinn;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Why: each of the 17 custom Djinns is called up with a move of its own (the owner's rule: where the hands go, whether they crouch), not with one shared fly-in, and so is every Dark Djinn. All stand in one table,
 * {@code assets/anime_multiverse/djinn/summon_moves.txt}, which {@code tools/blender/djinn/summon_film.py} films offline; its maths is this class's, line by line. Six Djinns of Magi have an act instead
 * ({@link DjinnAct}), dark too; the light armour of the other 13, a boss and the older looks keep {@link DjinnArmorLayer}'s shared assembling, and so does taking the armour off.
 *
 * <p>Numbers are ticks, degrees and model pixels (y down, -z the front). Bounded: at most {@link #COUNT} little pictures of two quads each round one wearer, for {@link #OVER} ticks. Render thread only.
 */
final class DjinnMove {
    static final int HALF = 0, FULL = 1;
    /** The numbers of one line: lean turn roll rise, weapon arm up in out, other arm up in out, weapon leg, other leg, spread, look up. */
    static final int NUMBERS = 14;
    /** Ticks in which the body goes back to the player's own pose; ticks a plate or the weapon needs to arrive; ticks after which nothing of a move is left. */
    static final float FADE = 9f, ARRIVE = 6f, OVER = 60f;
    private static final int[] COUNT = {18, 34};

    enum From { GROUND, SKY, HAND, BACK, SPIN }

    enum Way { RISE, FALL, GATHER, BURST, WAVE, SPIRAL, FAN }

    /** The Djinn's cell in the picture, and how big one of its pixels is. */
    int cell;
    float grain;
    From from;
    final float[] start = new float[2];
    final Way[] way = new Way[2];
    /** Per step the ticks of its keys, and {@link #NUMBERS} numbers for each. */
    final float[][] ticks = new float[2][], keys = new float[2][];

    // ================================================================ the table
    private static Map<String, DjinnMove> table;

    static Map<String, DjinnMove> parse(BufferedReader in) throws IOException {
        Map<String, DjinnMove> out = new LinkedHashMap<>();
        List<float[]> lines = new ArrayList<>();
        DjinnMove cur = null;
        for (String l; (l = in.readLine()) != null; ) {
            int c = l.indexOf('#');
            String[] v = (c < 0 ? l : l.substring(0, c)).replace(":", " ").trim().split("\\s+");
            if (v[0].isEmpty()) continue;
            int step = v[0].equals("half") ? HALF : v[0].equals("full") ? FULL : -1;
            if (step < 0) {
                out.put(v[0], cur = new DjinnMove());
                cur.cell = out.size() - 1;
                cur.grain = v[1].equals("sand") ? 0.5f : 0.34f;
                cur.from = From.valueOf(v[2].toUpperCase(java.util.Locale.ROOT));
                for (int i = 0; i < 2; i++) {
                    cur.start[i] = Float.parseFloat(v[3 + i * 2]);
                    cur.way[i] = Way.valueOf(v[4 + i * 2].toUpperCase(java.util.Locale.ROOT));
                }
                continue;
            }
            if (v.length != NUMBERS + 2) throw new IOException("a key has a tick and " + NUMBERS + " numbers: " + l);
            float[] t = cur.ticks[step], k = cur.keys[step];
            int n = t == null ? 0 : t.length;
            cur.ticks[step] = t = t == null ? new float[1] : java.util.Arrays.copyOf(t, n + 1);
            cur.keys[step] = k = k == null ? new float[NUMBERS] : java.util.Arrays.copyOf(k, (n + 1) * NUMBERS);
            t[n] = Float.parseFloat(v[1]);
            for (int i = 0; i < NUMBERS; i++) k[n * NUMBERS + i] = Float.parseFloat(v[2 + i]);
        }
        return out;
    }

    static void clear() { table = null; }

    static DjinnMove of(Djinn d) {
        if (table == null) {
            Map<String, DjinnMove> read = Map.of();
            var res = Minecraft.getInstance().getResourceManager().getResource(DjinnMeshes.rl("djinn/summon_moves.txt"));
            if (res.isPresent()) {
                try (BufferedReader in = MeshText.reader(res.get())) {
                    read = parse(in);
                } catch (IOException | RuntimeException e) {
                    LogUtils.getLogger().error("[anime_multiverse] The Djinns' summoning moves failed to load; they put their armour on the shared way", e);
                }
            }
            table = read;
        }
        return table.get(d.id());
    }

    /** The move this state is put on with, or null: only the second look has one, and the light armour of 13 Djinns of Magi has none. */
    static DjinnMove of(Snap s) {
        Djinn d = s.djinn();
        return d == null || !com.newuniverse.nusmp.relics.djinn.DjinnLook.movesItself(d, s.dark()) || !DjinnLook.blender(DjinnMeshes.setOf(d, s.dark())) ? null : of(d);
    }

    /** The step a state is in: -1 when it is not putting anything on. */
    static int step(int phase, int prev) { return phase >= 3 && prev < 3 ? FULL : phase == 2 && prev < 2 ? HALF : -1; }

    private static float time(Snap s, float partial) { return Minecraft.getInstance().level.getGameTime() - s.since() + partial; }

    // ================================================================ one moment of one body
    private static int now;                                                          // the step, and the ticks since it began
    /** The colour of a Dark Djinn's light, or -1. */
    private static int dark;
    private static float t;
    /** How strongly the move holds the arms, and the legs and the leaning body (less when the player walks). */
    private static float w, k;
    private static final float[] V = new float[NUMBERS];
    /** The whole body's turn round the hips and back; the weapon arm in the body's own space; its fist there and in the player's. */
    private static final Matrix4f ROOT = new Matrix4f(), BACK = new Matrix4f(), ARM = new Matrix4f(), M = new Matrix4f();
    private static final Vector3f FIST = new Vector3f(), FIST_OUT = new Vector3f(), P = new Vector3f(), RIGHT = new Vector3f(), UP = new Vector3f();

    /** The move's 14 numbers at tick {@code t} of its step, and how strongly they replace the player's own pose. */
    float at(int step, float t, float[] out) {
        float[] ts = ticks[step], ks = keys[step];
        int last = ts.length - 1, b = 0;
        while (b < last && t > ts[b]) b++;
        int a = Math.max(0, b - 1);
        float x = b == 0 ? 0f : DjinnAct.smooth((t - ts[a]) / (ts[b] - ts[a]));
        for (int i = 0; i < NUMBERS; i++) out[i] = DjinnAct.lerp(ks[a * NUMBERS + i], ks[b * NUMBERS + i], x);
        return DjinnAct.smooth(t / ts[0]) * (1f - DjinnAct.smooth((t - ts[last]) / FADE));
    }

    /** Sets everything above for this body; null when it is not in the middle of a move. */
    static DjinnMove playing(LivingEntity e, Snap s, float partial) {
        int st = step(s.phase(), s.prev());
        if (st < 0 || Minecraft.getInstance().level == null) return null;
        float at = time(s, partial);
        if (at >= OVER || at < 0f) return null;
        DjinnMove m = of(s);
        if (m == null) return null;
        now = st;
        dark = s.dark() ? DjinnLook.darkGlow(s.djinn().color(), s.djinn().glow()) : -1;
        t = at;
        w = m.at(st, at, V);
        if (e.isCrouching() || e.isPassenger() || e.isFallFlying() || e.isVisuallySwimming() || e.isSleeping()) w = 0f;      // these poses hold the body themselves
        k = w * (1f - Mth.clamp(e.walkAnimation.speed(partial) * 1.6f, 0f, 1f));
        if (w < 1f) V[1] = Mth.wrapDegrees(V[1]);
        V[1] *= w;
        V[0] *= k;
        V[2] *= k;
        V[3] *= k;
        for (int i = 10; i < 13; i++) V[i] *= k;
        body(V, w, e.getMainArm() == HumanoidArm.RIGHT ? 1f : -1f);
        return m;
    }

    /** ROOT, ARM and the fist. The body sinks until the lower foot stands. {@code side}: 1 for a right-handed player, else -1 and everything is mirrored. */
    private static void body(float[] v, float w, float side) {
        float foot = Math.max(foot(v[10], v[12]), foot(v[11], v[12]));
        ROOT.translation(0f, 24f - foot - v[3], 0f).rotateY(-v[1] * side * DjinnAct.RAD).rotateZ(v[2] * side * DjinnAct.RAD).rotateX(v[0] * DjinnAct.RAD).translate(0f, -12f, 0f);
        ROOT.invert(BACK);
        ARM.translation(-5f * side, 2f, 0f).rotateZYX((3f + (v[6] - 3f) * w) * side * DjinnAct.RAD, -v[5] * w * side * DjinnAct.RAD, (-v[4] * w - v[0]) * DjinnAct.RAD);
        ARM.transformPosition(-side, 9.5f, 0f, FIST);
        ROOT.transformPosition(FIST, FIST_OUT);
    }

    /** How far below the hips the sole of a leg turned by {@code a} degrees is. */
    static float foot(float a, float spread) { return 12f * DjinnAct.cos(a * DjinnAct.RAD) * DjinnAct.cos(spread * DjinnAct.RAD) + 2f * Math.abs(DjinnAct.sin(a * DjinnAct.RAD)); }

    // ================================================================ the body in the game
    /** From the model's pixels to the space in which PlayerRenderer turns the body (LivingEntityRenderer's own steps). */
    private static final Matrix4f MODEL = new Matrix4f().scale(-0.9375f, -0.9375f, 0.9375f).translate(0f, -1.501f, 0f).scale(1f / 16f), MODEL_BACK = new Matrix4f(MODEL).invert();

    /** PlayerRenderer, after its own turns: the whole body leans, turns and sinks. */
    static void lean(LivingEntity e, PoseStack pose, float partial) {
        if (playing(e, DjinnClientState.of(e.getId()), partial) == null || w <= 0f) return;
        pose.mulPose(M.set(MODEL).mul(ROOT).mul(MODEL_BACK));
    }

    /** After every other animation: the limbs. A blow in progress keeps its own swing. */
    static void pose(PlayerModel<?> m, LivingEntity e, float partial) {
        if (playing(e, DjinnClientState.of(e.getId()), partial) == null || w <= 0f) return;
        boolean right = e.getMainArm() == HumanoidArm.RIGHT;
        float side = right ? 1f : -1f;
        if (m.attackTime <= 0f) {
            limb(right ? m.rightArm : m.leftArm, -V[4], -V[5] * side, V[6] * side, w, V[0]);
            limb(right ? m.leftArm : m.rightArm, -V[7], V[8] * side, -V[9] * side, w, V[0]);
        }
        // the legs' numbers are weighed already
        leg(right ? m.rightLeg : m.leftLeg, V[10], (V[12] - V[2]) * side);
        leg(right ? m.leftLeg : m.rightLeg, V[11], (-V[12] - V[2]) * side);
        limb(m.head, -V[13], 0f, 0f, w, V[0]);
        m.head.zRot -= V[2] * side * DjinnAct.RAD;
        m.rightSleeve.copyFrom(m.rightArm);
        m.leftSleeve.copyFrom(m.leftArm);
        m.rightPants.copyFrom(m.rightLeg);
        m.leftPants.copyFrom(m.leftLeg);
        m.hat.copyFrom(m.head);
    }

    private static void limb(ModelPart p, float x, float y, float z, float w, float lean) {
        p.xRot += (x * DjinnAct.RAD - p.xRot) * w - lean * DjinnAct.RAD;
        p.yRot += (y * DjinnAct.RAD - p.yRot) * w;
        p.zRot += (z * DjinnAct.RAD - p.zRot) * w;
    }

    private static void leg(ModelPart p, float ahead, float z) {
        p.xRot += -p.xRot * k - (ahead + V[0]) * DjinnAct.RAD;
        p.yRot -= p.yRot * k;
        p.zRot += -p.zRot * k + z * DjinnAct.RAD;
    }

    /** The weapon grows out of the hand at the second key of the Half Equip. */
    static float weapon(Snap s, float partial) {
        if (s.phase() < 2 || s.prev() >= 2 || Minecraft.getInstance().level == null) return 1f;
        DjinnMove m = of(s);
        return m == null ? 1f : m.grown(time(s, partial));
    }

    float grown(float t) { return DjinnAct.ease(DjinnAct.clamp((t - ticks[HALF][Math.min(1, ticks[HALF].length - 1)]) / 7f)); }

    // ================================================================ the plates
    /** The tick a plate begins to arrive: the Half Equip's run up the arm, the others close by height or away from the chest. */
    float when(Piece p, int step) {
        if (step == HALF) return switch (p) { case CREST -> 12f; case PAULDRON_L, PAULDRON_R -> 9f; case VAMBRACE_L, VAMBRACE_R -> 7f; default -> 5f; };
        int high = switch (p) {
            case HELM -> 0;
            case HORN_L, HORN_R, EARS -> 1;
            case PAULDRON_L, PAULDRON_R -> 3;
            case VAMBRACE_L, VAMBRACE_R -> 6;
            case BELT -> 7;
            case GAUNTLET_L, GAUNTLET_R -> 8;
            case GREAVE_L, GREAVE_R -> 11;
            default -> 4;
        };
        return 7f + (from == From.GROUND ? 11 - high : from == From.SKY ? high : Math.abs(high - 4));
    }

    /** How far a plate of the own arm has arrived in first person, 0 to 1. */
    static float worn(Snap s, Piece p, int step, float partial) {
        if (s.phase() < step + 2 || s.prev() >= step + 2 || Minecraft.getInstance().level == null) return 1f;
        DjinnMove m = of(s);
        return m == null ? 1f : DjinnAct.clamp((time(s, partial) - m.when(p, step)) / ARRIVE);
    }

    /** One plate on its way to its limb, white-hot until it has settled. After {@link #playing}. */
    void plate(PoseStack pose, MultiBufferSource buffers, ModelPart limb, Djinn d, Piece p, int step, int light, float glow) {
        float x = (t - when(p, step)) / ARRIVE;
        if (x <= 0f || DjinnMeshes.get(d, p, dark >= 0).isEmpty()) return;
        pose.pushPose();
        pose.scale(1f / 16f, 1f / 16f, 1f / 16f);
        if (x < 1f) {
            float q = (1f - x) * (1f - x);
            switch (from) {
                case HAND -> pose.translate((FIST.x - limb.x) * q, (FIST.y - limb.y) * q, (FIST.z - limb.z) * q);
                case BACK -> pose.translate(0f, -4f * q, 20f * q);
                case GROUND -> pose.mulPose(M.set(BACK).translate(0f, 20f * q, 0f).mul(ROOT));
                case SKY -> pose.mulPose(M.set(BACK).translate(0f, -26f * q, 0f).mul(ROOT));
                case SPIN -> pose.mulPose(M.set(BACK).rotateY(260f * q * DjinnAct.RAD).translate(0f, -6f * q, 0f).mul(ROOT));
            }
        }
        pose.scale(16f, 16f, 16f);
        limb.translateAndRotate(pose);
        float size = (x < 1f ? 0.35f + 0.65f * DjinnAct.ease(x) : 1f) / 16f, alpha = Math.min(1f, x * 2f), hot = DjinnAct.clamp(1.3f - x * 0.8f);
        pose.scale(size, size, size);
        DjinnDraw.piece(pose, buffers, d, p, dark >= 0, light, alpha, glow * alpha);
        if (hot > 0.15f) DjinnDraw.heat(pose, buffers, d, p, hot * hot * 0.8f * alpha, dark >= 0 ? dark : d.glow());
        pose.popPose();
    }

    /** The size of a link of the tail: it grows out last, link by link. After {@link #playing}. */
    static float tail(int link) { return now == FULL ? DjinnAct.ease(DjinnAct.clamp((t - 16f - link) / ARRIVE)) : 1f; }

    /** How far the runes and the aura are lit. After {@link #playing}. */
    static float lit() { return now == FULL ? DjinnAct.clamp((t - 14f) / 10f) : 0f; }

    // ================================================================ the element
    private static final ResourceLocation PICTURE = DjinnMeshes.rl("textures/entity/djinn/summon.png");

    /** Where little picture i of n is at age {@code a}, into {@code out}; returns its size, 0 when it is not there. */
    static float place(Way way, int i, int n, float a, Vector3f fist, Vector3f out) {
        float x = a / switch (way) { case GATHER -> 11f; case WAVE, BURST -> 15f; case SPIRAL, FAN -> 24f; default -> 18f; };
        if (x < 0f || x >= 1f) return 0f;
        float g = i * 2.39996f, r = 7f + 9f * (i * 0.618f % 1f), fade = Math.min(1f, Math.min(5f * x, 3.2f * (1f - x))), late = Math.min(1f, 3f * (1f - x)), q = DjinnAct.ease(x);
        switch (way) {
            case RISE, FALL -> out.set(r * DjinnAct.cos(g + a * 0.05f) + DjinnAct.sin(a * 0.4f + i), way == Way.RISE ? 24f - 36f * x : -20f + 44f * x, r * DjinnAct.sin(g + a * 0.05f));
            case GATHER -> {
                q = 1f - x * x;
                out.set(DjinnAct.cos(g) * 24f * q, (4f + 20f * DjinnAct.sin(i * 1.7f)) * q, DjinnAct.sin(g) * 24f * q).add(fist);
                return Math.min(1f, 4f * x) * (0.4f + 0.6f * q);
            }
            case WAVE -> {
                float b = (float) i / n * Mth.TWO_PI;
                out.set(DjinnAct.cos(b) * (5f + 26f * q), 23f - 9f * DjinnAct.sin(Mth.PI * x) * (i % 2 == 1 ? 1f : 0.5f), DjinnAct.sin(b) * (5f + 26f * q));
                return late;
            }
            case BURST -> {
                float high = 2f * ((i + 0.5f) / n) - 1f, flat = Mth.sqrt(1f - high * high) * (4f + 26f * q);
                out.set(DjinnAct.cos(g) * flat, 6f + high * (4f + 24f * q) + 9f * x * x, DjinnAct.sin(g) * flat);
                return late;
            }
            case SPIRAL -> {
                float b = i % 2 * Mth.PI + a * 0.42f + i * 0.1f;
                out.set(DjinnAct.cos(b) * (13f - 5f * x), 24f - 38f * x, DjinnAct.sin(b) * (13f - 5f * x));
            }
            case FAN -> {
                float b = (-100f + 200f * i / (n - 1)) * DjinnAct.RAD, far = (i % 2 == 0 ? 17f : 24f) * DjinnAct.ease(DjinnAct.clamp(x * 2.4f));
                out.set(DjinnAct.sin(b) * far, 6f - DjinnAct.cos(b) * far, 7f);
                return late;
            }
        }
        return fade;
    }

    private static float born(Way way, int i, int n) { return (float) i / n * switch (way) { case WAVE, BURST, FAN -> 0f; case GATHER -> 9f; default -> 14f; }; }

    /** Leaves the leaning body, so that the element stands upright round the player. After {@link #playing}. */
    static void upright(PoseStack pose) { pose.mulPose(BACK); }

    /** The Djinn's element, one small pixel picture many times; the pose is in model pixels and upright. {@code own}: seen from the player's own eyes, which it keeps clear of. After {@link #playing}. */
    void element(PoseStack pose, MultiBufferSource buffers, boolean own) {
        int n = Math.max(6, (int) (COUNT[now] * PerfSettings.vfxQuality().detail));
        if (own) FIST_OUT.set(0f, 8f, -13f);                                             // before the chest, where the weapon is seen
        Matrix4f pm = pose.last().pose();
        Quaternionf eye = Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation();
        RIGHT.set(1f, 0f, 0f).rotate(eye);
        UP.set(0f, 1f, 0f).rotate(eye);
        float unit = pm.transformDirection(1f, 0f, 0f, P).length();
        for (int pass = 0; pass < 2; pass++) {                                           // the pictures, then their light
            VertexConsumer vc = buffers.getBuffer(pass == 0 ? RenderType.entityCutoutNoCull(PICTURE) : SafeAdditive.additive(PICTURE));
            for (int i = 0; i < n; i++) {
                float size = place(way[now], i, n, t - start[now] - born(way[now], i, n), FIST_OUT, P);
                if (size <= 0.02f) continue;
                pm.transformPosition(P);
                if (own) size *= 0.6f * DjinnAct.clamp(P.length() - 0.7f);
                if (size <= 0.02f) continue;
                float r = 4f * unit * grain * (1f + 0.5f * (i * 0.37f % 1f)) * size * (pass == 0 ? 1f : 1.5f), turn = 0.35f * DjinnAct.sin(i + t * 0.15f), c = r * DjinnAct.cos(turn), s = r * DjinnAct.sin(turn);
                int v = dark < 0 ? pass == 0 ? 0xFFFFFF : 0x808080 : pass == 0 ? 0x282828 : dark >> 1 & 0x7F7F7F;       // a Dark Djinn's is black, with its colour round it
                corner(vc, -c + s, -s - c, 0, 1, v);
                corner(vc, c + s, s - c, 1, 1, v);
                corner(vc, c - s, s + c, 1, 0, v);
                corner(vc, -c - s, -s + c, 0, 0, v);
            }
        }
    }

    private void corner(VertexConsumer vc, float x, float y, int u, int v, int shade) {
        vc.addVertex(P.x + RIGHT.x * x + UP.x * y, P.y + RIGHT.y * x + UP.y * y, P.z + RIGHT.z * x + UP.z * y).setColor(shade | 0xFF000000)
                .setUv((cell % 8 + u) / 8f, (cell / 8 + v) / 4f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(DjinnDraw.FULL).setNormal(0f, 1f, 0f);
    }
}
