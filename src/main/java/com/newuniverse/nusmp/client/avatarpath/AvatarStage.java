package com.newuniverse.nusmp.client.avatarpath;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.newuniverse.nusmp.client.SafeAdditive;
import com.newuniverse.nusmp.skill.avatarpath.AvatarPathNet;
import com.newuniverse.nusmp.skill.avatarpath.AvatarShow;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.VfxManager;
import com.newuniverse.nusmp.vfx.client.avatar.Actor;
import com.newuniverse.nusmp.vfx.client.avatar.AvatarCast;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import com.newuniverse.nusmp.vfx.client.layer.FollowerFxLayer;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.registry.entity.HumanEntityTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One running effect of the avatar skill on this client ({@link AvatarShow}): it finds the bodies that take part, poses and cuts the real ones while the game draws them, and draws the bodies of light with the same renderers,
 * so a soul or a giant wears the skin, race, hair and outfit of the one it belongs to. The magic is AvatarFxLayer.
 * Worst case for one effect: 14 extra draws of a body (about 330 faces each, only the sides that face you), none beyond 48 blocks; at most {@link #MOST} effects have bodies at once.
 */
public final class AvatarStage {
    private static final int MOST = 3;
    private static final double BODIES_WITHIN_SQR = 48 * 48;
    private static final ResourceLocation WEAVE = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/particle/" + MagicMesh.NAMES[MagicMesh.WEAVE] + ".png");
    private static final List<AvatarStage> ALL = new ArrayList<>();
    /** The body of light that is being drawn right now: its pose goes before any other. */
    private static Actor forced;
    /** The main body is being drawn in the skin it had before the effect. */
    static boolean before;
    private static boolean drawing, broken;

    public final AvatarCast cast;
    private final AvatarPathNet.Show show;
    private final long seed, start;
    private final LivingEntity[] dolls;
    private final float sin, cos;
    private float posed = Float.NaN;

    private AvatarStage(AvatarPathNet.Show s, long now) {
        show = s; seed = s.seed(); start = now;
        Vec3 way = s.to().subtract(s.from());
        float d = (float) Math.sqrt(way.x * way.x + way.z * way.z);
        sin = d < 1e-3f ? 0 : (float) way.x / d; cos = d < 1e-3f ? 1 : (float) way.z / d;
        cast = new AvatarCast(s.kind(), Math.max(1.5f, d), (float) way.y);
        cast.others = Math.min(cast.other.length, s.kind() == AvatarCast.GOD ? s.looks().size() : s.others().length);
        dolls = new LivingEntity[s.looks().size()];
        for (int i = 0; i < dolls.length; i++) {                                    // selves that are not in the world: bodies only this client has, gone with the effect
            CloneEntity c = new CloneEntity(HumanEntityTypes.CLONE.get(), Minecraft.getInstance().level);
            c.setId(-1000 - i);
            c.yBodyRot = c.yBodyRotO = c.yHeadRot = c.yHeadRotO = 0;
            AvatarPathNet.Look l = s.looks().get(i);
            AvatarCloneRenderer.LOOKS.put(c.getId(), new AvatarPathNet.Look(c.getId(), l.family(), l.hair(), l.eyes(), l.race(), l.style()));
            dolls[i] = c;
        }
    }

    static void init() {
        AvatarPathNet.clientShow = AvatarStage::begin;
        var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        bus.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, AvatarStage::player);
        bus.addListener(AvatarStage::lights);
    }

    static void clear() { ALL.clear(); }

    /** Finished effects let go of their bodies, and with them of the world they were in. */
    static void trim(long now) { ALL.removeIf(a -> a.over(now)); }

    private static void begin(AvatarPathNet.Show s) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !AvatarLookConfig.effects() || s.kind() < 0 || s.kind() >= AvatarShow.TICKS.length) return;
        long now = mc.level.getGameTime();
        trim(now);
        if (mc.options.particles().get() != ParticleStatus.MINIMAL) {
            while (ALL.size() >= MOST) ALL.removeFirst();
            ALL.add(new AvatarStage(s, now));
        }
        VfxManager.get().spawn(new VfxPayload(VfxShape.AVATAR_FX.ordinal(), s.from(), s.to(), MagicMesh.alpha(0xFF39E6D2, 1), AvatarShow.TICKS[s.kind()], 1, s.main(), s.seed()));
    }

    /** The stage an effect of the VFX manager belongs to; null when it had to make room. */
    public static AvatarStage of(long seed) {
        for (int i = 0; i < ALL.size(); i++) if (ALL.get(i).seed == seed) return ALL.get(i);
        return null;
    }

    private boolean over(long now) { return now - start > AvatarShow.TICKS[show.kind()] || now < start - 40; }

    /** Film time. */
    public float time(float partial) {
        var level = Minecraft.getInstance().level;
        return level == null ? 999 : Math.max(0, level.getGameTime() - start + partial) * AvatarShow.FILMED[show.kind()] / AvatarShow.TICKS[show.kind()];
    }

    private LivingEntity entity(int who) {
        var level = Minecraft.getInstance().level;
        if (who >= 0 && show.kind() == AvatarCast.GOD) return who < dolls.length ? dolls[who] : null;
        int id = who < 0 ? show.main() : who < show.others().length ? show.others()[who] : -1;
        return level != null && id >= 0 && level.getEntity(id) instanceof LivingEntity e ? e : null;
    }

    /** Puts every body where it is now and gives it the pose of the moment; once for each moment. */
    public void pose(float partial) {
        float t = time(partial);
        if (t == posed) return;
        posed = t;
        for (int i = -1; i < cast.others; i++) {
            LivingEntity e = entity(i);
            Actor a = i < 0 ? cast.main : cast.other[i];
            boolean first = i < 0 != (cast.kind == AvatarCast.SWAP);                 // a body that is not here is thought of at the end where it would stand
            a.at(0, first ? 0 : cast.rise, first ? 0 : cast.z, first ? 0 : Mth.PI, 0.94f);
            a.there = e != null && !e.isRemoved();
            if (a.there && cast.kind != AvatarCast.GOD || i < 0 && a.there) {
                double x = Mth.lerp(partial, e.xOld, e.getX()) - show.from().x, y = Mth.lerp(partial, e.yOld, e.getY()) - show.from().y, z = Mth.lerp(partial, e.zOld, e.getZ()) - show.from().z;
                float yaw = Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot) * Mth.DEG_TO_RAD, fx = -Mth.sin(yaw), fz = Mth.cos(yaw);
                a.at((float) (x * cos - z * sin), (float) y, (float) (x * sin + z * cos), (float) Math.atan2(fx * cos - fz * sin, fx * sin + fz * cos), size(e));
            } else if (a.there) a.scale = size(e);
            cast.act(i, t);
        }
    }

    /** Its height in the units of an {@link Actor}: 1 is a body of two blocks. */
    private static float size(LivingEntity e) {
        return 0.9375f * e.getScale() * (e instanceof CloneEntity c ? c.getHeight() : 1);
    }

    private static float partial() { return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true); }

    /** The pose of a body that takes part in a running effect and is held differently, or null. */
    private static Actor acting(int id) {
        if (ALL.isEmpty()) return null;
        var level = Minecraft.getInstance().level;
        if (level == null) return null;
        for (int n = ALL.size() - 1; n >= 0; n--) {
            AvatarStage s = ALL.get(n);
            if (s.over(level.getGameTime()) || s.cast.kind == AvatarCast.GOD && id != s.show.main()) continue;
            for (int i = -1; i < s.cast.others; i++) {
                if (id != (i < 0 ? s.show.main() : s.show.others()[i])) continue;
                s.pose(partial());
                Actor a = i < 0 ? s.cast.main : s.cast.other[i];
                return a.plain() || !a.there ? null : a;
            }
        }
        return null;
    }

    /** After the game has posed a player's model (PlayerModelMixin): the limbs as the effect wants them. */
    public static void pose(PlayerModel<?> m, LivingEntity e) {
        if (ALL.isEmpty() && forced == null) return;
        Actor a = forced != null ? forced : acting(e instanceof AvatarPuppet p ? p.sourceId() : e.getId());
        if (a == null || a.hold <= 0.001f) return;
        limb(m.head, a, Actor.HEAD); limb(m.rightArm, a, Actor.ARM_R); limb(m.leftArm, a, Actor.ARM_L); limb(m.rightLeg, a, Actor.LEG_R); limb(m.leftLeg, a, Actor.LEG_L);
        m.hat.copyFrom(m.head);
        m.rightSleeve.copyFrom(m.rightArm); m.leftSleeve.copyFrom(m.leftArm);
        m.rightPants.copyFrom(m.rightLeg); m.leftPants.copyFrom(m.leftLeg);
    }

    private static void limb(ModelPart p, Actor a, int l) {
        boolean leg = l >= Actor.LEG_R;
        if (leg && a.limb[l][0] == 0 && a.limb[l][2] == 0) return;                   // a body that may walk
        float side = l == Actor.ARM_R || l == Actor.LEG_R ? 1 : -1;
        p.xRot = Mth.lerp(a.hold, p.xRot, -a.limb[l][0]);
        if (l == Actor.HEAD) return;
        p.yRot = Mth.lerp(a.hold, p.yRot, 0);
        p.zRot = Mth.lerp(a.hold, p.zRot, side * a.limb[l][2]);
    }

    // ------------------------------------------------------------------ the real bodies

    /** An avatar is about to be drawn: true when this did it, cut and moved as the effect wants. */
    static boolean draw(LivingEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (drawing || broken || ALL.isEmpty() || e.getId() < 0) return false;
        Actor a = acting(e.getId());
        if (a == null) return false;
        if (a.hi <= 0) return true;                                                   // nothing of it is there yet
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        float feet = (float) (Mth.lerp(partial, e.yOld, e.getY()) - cam.y) + a.lift;
        return body(e, a, yaw, partial, pose, buffers, light, feet + a.lo * a.scale, feet + a.hi * a.scale);
    }

    /** Is so little of it there that it throws no shadow yet? */
    static boolean unborn(LivingEntity e) {
        Actor a = broken || ALL.isEmpty() ? null : acting(e.getId());
        return a != null && a.hi < 0.5f;
    }

    private static boolean body(LivingEntity e, Actor a, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light, float lo, float hi) {
        drawing = true;
        pose.pushPose();
        try {
            float body = Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot);
            Vec3 fwd = Vec3.directionFromRotation(0, body);
            pose.translate(-fwd.x * a.back, a.lift, -fwd.z * a.back);
            if (a.lean != 0) pose.mulPose(new org.joml.Quaternionf().rotationAxis(a.lean, (float) fwd.z, 0, (float) -fwd.x));
            Cutter.INSTANCE.begin(buffers, AvatarCast.REAL, -1, lo, hi, 0, a.dark);
            renderer(e).render(e, yaw, partial, pose, Cutter.INSTANCE, light);
            return true;
        } catch (RuntimeException | LinkageError x) {
            fail(x);
            return true;
        } finally {
            pose.popPose();
            drawing = false;
        }
    }

    private static void fail(Throwable x) {
        broken = true;                                                                // another mod's layer could not cope: the magic goes on without the bodies of light
        LoggerFactory.getLogger(AvatarStage.class).error("A body of an avatar effect could not be drawn; the effects play without them until the next start", x);
    }

    @SuppressWarnings("unchecked")
    private static net.minecraft.client.renderer.entity.EntityRenderer<LivingEntity> renderer(LivingEntity e) {
        return (net.minecraft.client.renderer.entity.EntityRenderer<LivingEntity>) (Object) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e);
    }

    private static void player(RenderPlayerEvent.Pre e) {
        if (drawing || ALL.isEmpty() || e.getEntity() instanceof AvatarPuppet) return;
        Player p = e.getEntity();
        if (Minecraft.getInstance().screen != null && e.getPoseStack().last().pose().m22() > 4) return;      // the little figure of an inventory
        if (draw(p, Mth.rotLerp(e.getPartialTick(), p.yRotO, p.getYRot()), e.getPartialTick(), e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight())) e.setCanceled(true);
    }

    // ------------------------------------------------------------------ the bodies of light
    private static final PoseStack STACK = new PoseStack();

    private static void lights(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || ALL.isEmpty() || broken) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        long now = mc.level.getGameTime();
        Vec3 cam = e.getCamera().getPosition();
        float partial = e.getPartialTick().getGameTimeDeltaPartialTick(true);
        var buffers = mc.renderBuffers().bufferSource();
        boolean any = false;
        for (int n = 0; n < ALL.size(); n++) {
            AvatarStage s = ALL.get(n);
            if (s.over(now) || s.show.from().distanceToSqr(cam) > BODIES_WITHIN_SQR && s.show.to().distanceToSqr(cam) > BODIES_WITHIN_SQR) continue;
            s.pose(partial);
            s.cast.lights(s.time(partial));
            for (int i = 0; i < s.cast.count; i++) any |= s.light(s.cast.light[i], cam, partial, buffers, mc);
        }
        if (any) buffers.endBatch();
    }

    private boolean light(AvatarCast.Light l, Vec3 cam, float partial, MultiBufferSource buffers, Minecraft mc) {
        int who = l.who == AvatarCast.MAIN_BEFORE ? AvatarCast.MAIN : l.who;
        LivingEntity e = entity(who);
        if (e == null || broken) return false;
        Actor a = l.as;
        float x = (float) (show.from().x + a.x * cos + a.z * sin - cam.x), y = (float) (show.from().y + a.y - cam.y), z = (float) (show.from().z - a.x * sin + a.z * cos - cam.z);
        if (a.scale < 2 && mc.options.getCameraType().isFirstPerson() && x * x + z * z < 1 && Math.abs(y) < 3) return false;         // it would stand in your own eyes
        float yaw = (float) Math.toDegrees(Mth.atan2(-(Mth.sin(a.yaw) * cos + Mth.cos(a.yaw) * sin), -Mth.sin(a.yaw) * sin + Mth.cos(a.yaw) * cos)), body = Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot), natural = size(e), k = a.scale / natural;
        drawing = true;
        forced = a;
        before = l.who == AvatarCast.MAIN_BEFORE;
        STACK.pushPose();
        try {
            STACK.translate(x, y + a.lift, z);
            STACK.mulPose(com.mojang.math.Axis.YP.rotationDegrees(body - yaw));           // the renderer turns it the way its entity looks
            Vec3 fwd = Vec3.directionFromRotation(0, body);
            STACK.translate(-fwd.x * a.back, 0, -fwd.z * a.back);
            if (a.lean != 0) STACK.mulPose(new org.joml.Quaternionf().rotationAxis(a.lean, (float) fwd.z, 0, (float) -fwd.x));
            STACK.scale(k, k, k);
            float feet = y + a.lift;
            Cutter c = Cutter.INSTANCE;
            c.begin(buffers, l.kind, l.argb, feet + l.lo * a.scale, feet + l.hi * a.scale, l.slide, 1);
            c.x = x; c.y = feet; c.z = z; c.scale = a.scale;
            renderer(e).render(e, body, partial, STACK, c, l.kind == AvatarCast.REAL ? mc.getEntityRenderDispatcher().getPackedLightCoords(e, partial) : LightTexture.FULL_BRIGHT);
            return true;
        } catch (RuntimeException | LinkageError t) {
            fail(t);
            return false;
        } finally {
            STACK.popPose();
            before = false;
            forced = null;
            drawing = false;
        }
    }

    /**
     * Stands between a renderer and the game's buffers and passes on what the effect lets through: whole faces, faces cut off at a height, or the same faces as light (their own picture tinted, or the weave laid over them).
     * One reader for each render type, kept; nothing is allocated for a face.
     */
    private static final class Cutter implements MultiBufferSource {
        static final Cutter INSTANCE = new Cutter();
        private static final Pattern PICTURE = Pattern.compile("Optional\\[([a-z0-9_.-]+:[a-z0-9_./-]+)]");
        private final Map<RenderType, Reader> readers = new IdentityHashMap<>();
        private MultiBufferSource to;
        private int kind, argb, face;
        private float lo, hi, slide, dark, x, y, z, scale = 1;

        void begin(MultiBufferSource to, int kind, int argb, float lo, float hi, float slide, float dark) {
            this.to = to; this.kind = kind; this.argb = argb; this.lo = lo; this.hi = hi; this.slide = slide; this.dark = dark; face = 0;
            if (readers.size() > 512) readers.clear();
        }

        @Override
        public VertexConsumer getBuffer(RenderType type) {
            Reader r = readers.get(type);
            if (r == null) readers.put(type, r = new Reader(type));
            r.n = 0;
            if (kind == AvatarCast.REAL) {
                VertexConsumer out = to.getBuffer(type);
                if (!r.body) return out;                                              // lines, glints: as they are
                r.out = out;
            } else r.out = r.picture == null ? null : to.getBuffer(kind == AvatarCast.WOVEN ? SafeAdditive.additive(WEAVE) : SafeAdditive.emissive(r.picture));
            return r;
        }

        private final class Reader implements VertexConsumer {
            final boolean body;
            final ResourceLocation picture;
            VertexConsumer out;
            int n;
            /** Four corners as they come: x y z u v; two times room, for a face cut at a height has up to six. */
            final float[] in = new float[5 * 8], cut = new float[5 * 8];
            final int[] color = new int[4];
            int overlay, light;
            float nx, ny, nz;

            Reader(RenderType type) {
                body = type.mode() == VertexFormat.Mode.QUADS && type.format() == DefaultVertexFormat.NEW_ENTITY;
                String s = type.toString();
                Matcher m = body && !s.contains("glint") && !s.contains("eyes") ? PICTURE.matcher(s) : null;
                picture = m != null && m.find() ? ResourceLocation.tryParse(m.group(1)) : null;
            }

            @Override public VertexConsumer addVertex(float vx, float vy, float vz) {
                if (n == 4) n = 0;
                in[n * 5] = vx; in[n * 5 + 1] = vy; in[n * 5 + 2] = vz; color[n] = -1; n++;
                return this;
            }
            @Override public VertexConsumer setColor(int r, int g, int b, int a) { if (n > 0) color[n - 1] = a << 24 | r << 16 | g << 8 | b; return this; }
            @Override public VertexConsumer setUv(float u, float v) { if (n > 0) { in[n * 5 - 2] = u; in[n * 5 - 1] = v; } return this; }
            @Override public VertexConsumer setUv1(int u, int v) { overlay = u & 0xFFFF | v << 16; return this; }
            @Override public VertexConsumer setUv2(int u, int v) { light = u & 0xFFFF | v << 16; return this; }
            @Override public VertexConsumer setNormal(float x, float y, float z) {
                nx = x; ny = y; nz = z;
                if (n == 4) { if (out != null) face(); n = 0; }
                return this;
            }

            private void face() {
                face++;
                float low = Math.min(Math.min(in[1], in[6]), Math.min(in[11], in[16])), high = Math.max(Math.max(in[1], in[6]), Math.max(in[11], in[16]));
                if (high <= lo || low >= hi) return;
                int c = color[0];
                if (kind == AvatarCast.REAL) {
                    if (dark < 1) c = c & 0xFF000000 | (int) ((c >> 16 & 255) * dark) << 16 | (int) ((c >> 8 & 255) * dark) << 8 | (int) ((c & 255) * dark);
                } else {
                    if (kind != AvatarCast.PLATES && nx * in[0] + ny * in[1] + nz * in[2] > 0) return;       // only the sides that face you (the eye is at 0)
                    c = argb;
                    if (kind == AvatarCast.PLATES) {
                        float h = Mth.clamp(((low + high) / 2 - y) / scale, 0, 2.2f), far = AvatarCast.plateAway(face, h, slide), on = AvatarCast.plateLight(face, h, slide);
                        if (on <= 0.01f) return;
                        c = MagicMesh.alpha(argb, on);
                        float dx = (nx * 1.5f + Mth.sin(face * 2.4f) * 0.8f) * far, dy = (ny + 0.35f * Mth.sin(face * 1.7f)) * far, dz = (nz * 1.5f + Mth.cos(face * 2.4f) * 0.8f) * far;
                        for (int i = 0; i < 20; i += 5) { in[i] += dx; in[i + 1] += dy; in[i + 2] += dz; }
                    } else for (int i = 0; i < 20; i += 5) { in[i] += nx * 0.012f * scale; in[i + 1] += ny * 0.012f * scale; in[i + 2] += nz * 0.012f * scale; }
                    if (kind == AvatarCast.WOVEN) {
                        boolean flat = Math.abs(ny) > 0.7f, side = Math.abs(nx) > Math.abs(nz);
                        float fine = (scale > 2 ? 1.7f : 0.8f) / scale;
                        for (int i = 0; i < 20; i += 5) {
                            float dx = in[i] - x, dy = in[i + 1] - y, dz = in[i + 2] - z;
                            in[i + 3] = (side && !flat ? dz : dx) * fine; in[i + 4] = (flat ? dz : dy) * fine + slide;
                        }
                    }
                }
                if (kind == AvatarCast.PLATES || low >= lo && high <= hi) { for (int i = 0; i < 4; i++) put(in, i, c); return; }
                int count = side(cut, side(in, 4, cut, lo, 1), in, hi, -1);
                for (int i = 1; i + 1 < count; i += 2) { put(in, 0, c); put(in, i, c); put(in, i + 1, c); put(in, Math.min(i + 2, count - 1), c); }
            }

            /** The part of a face above (s 1) or below (s -1) a height. */
            private int side(float[] a, int corners, float[] b, float at, int s) {
                int m = 0;
                for (int i = 0; i < corners; i++) {
                    int p = i * 5, q = (i + 1) % corners * 5;
                    float dp = (a[p + 1] - at) * s, dq = (a[q + 1] - at) * s;
                    if (dp >= 0) System.arraycopy(a, p, b, m++ * 5, 5);
                    if (dp >= 0 != dq >= 0) { float k = dp / (dp - dq); for (int v = 0; v < 5; v++) b[m * 5 + v] = a[p + v] + (a[q + v] - a[p + v]) * k; m++; }
                }
                return m;
            }

            private void put(float[] f, int i, int c) {
                boolean real = kind == AvatarCast.REAL;
                out.addVertex(f[i * 5], f[i * 5 + 1], f[i * 5 + 2], c, f[i * 5 + 3], f[i * 5 + 4], real ? overlay : OverlayTexture.NO_OVERLAY, real ? light : LightTexture.FULL_BRIGHT, nx, ny, nz);
            }
        }
    }
}
