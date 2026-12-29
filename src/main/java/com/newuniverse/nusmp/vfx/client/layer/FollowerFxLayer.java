package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.skill.kit.FollowerFx;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.AbstractVfxLayer;
import com.newuniverse.nusmp.vfx.client.OrderMesh;
import com.newuniverse.nusmp.vfx.client.VfxBlend;
import com.newuniverse.nusmp.vfx.client.VfxBloom;
import com.newuniverse.nusmp.vfx.client.VfxInstance;
import com.newuniverse.nusmp.vfx.client.VfxManager;
import com.newuniverse.nusmp.vfx.client.VfxRenderContext;
import com.newuniverse.nusmp.vfx.client.VfxTextures;
import com.newuniverse.nusmp.vfx.client.VfxVertexBuffer;
import com.newuniverse.nusmp.vfx.client.follower.FollowerFxData;
import com.newuniverse.nusmp.vfx.client.follower.FollowerFxMesh;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import com.newuniverse.nusmp.vfx.client.follower.magic.MagicMoves;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.slf4j.Logger;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * The 52 approved effects of the followers' kits (docs/owner/handoff/gacha-skills.md), played from the files tools/followers/bake_fx.py wrote. A file is read off the render thread the first time its move is seen and kept.
 * The big moves have flowing magic over it ({@link MagicMesh}, at most 2,600 textured faces near the camera; thinned for every one after the first of a frame and by the VFX quality).
 * At most {@link #FULL} effects a frame are drawn whole (512 faces each at the very most, 400 in the approved pictures); the rest, and those beyond 48 blocks, draw one ring.
 */
public final class FollowerFxLayer extends AbstractVfxLayer {
    private static final Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static final int FULL = 12, CAP = (FollowerFxMesh.MAX_QUADS + FollowerFxMesh.MAX_HALOS * 2 + MagicMesh.MAX_QUADS) * 4;
    private static final double SIMPLE_BEYOND_SQR = 48 * 48;
    private static volatile boolean on = true, remade = true;
    /** The pictures of the flowing magic, by their number in {@link MagicMesh}. */
    private static final ResourceLocation[] PICTURES = new ResourceLocation[MagicMesh.NAMES.length];
    static { for (int i = 0; i < PICTURES.length; i++) PICTURES[i] = i == MagicMesh.SOFT ? VfxTextures.GLOW_SOFT : ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/particle/" + MagicMesh.NAMES[i] + ".png"); }

    /** One cast: its move, its file (when read) and the entities its marks sit on. */
    public static final class Cast {
        final FollowerFx.Move move;
        final CompletableFuture<FollowerFxData> file;
        final int[] marks = new int[FollowerFx.MARKS];
        final VfxInstance inst;
        /** Where each marked entity was last seen: what is tied to it ends there when it dies. */
        final Vec3[] last = new Vec3[FollowerFx.MARKS];
        /** The vertices of its last drawn frame. */
        int used = 1000;
        private final long start;
        /** It has flowing magic (the setting is on and the move has one). */
        final boolean magic;
        private Cast(FollowerFx.Move move, VfxInstance inst, long start) { this.start = start; this.move = move; this.inst = inst; this.magic = (remade || move.id().startsWith("party_")) && MagicMoves.has(move.id()); this.file = file(move.id()); }
        /** The file, or null while it is being read (or when it is missing: logged once). */
        public FollowerFxData data() { return file.getNow(null); }
        /** Over, or left behind by a change of world (then its effect is no longer ticked). The clock may step back a little: the server corrects a client that ran ahead. */
        boolean over(long now) { return inst.done() || Math.abs(now - start) > inst.duration + 40; }
        public String id() { return move.id(); }
        public float time(float partial) { return inst.ageTicks(partial); }
    }
    private static final Map<String, CompletableFuture<FollowerFxData>> FILES = new HashMap<>();
    /** entity id -> its newest cast (the follower renderer asks for the pose and the worn pieces that are away). */
    private static final Map<Integer, Cast> CASTS = new HashMap<>();

    private final FollowerFxMesh mesh = new FollowerFxMesh();
    private final MagicMesh flow = new MagicMesh();
    private final Map<VfxInstance, Cast> running = new HashMap<>();
    private final Vector3f a = new Vector3f(), b = new Vector3f();
    private final float[] quad = new float[12];
    /** The mark is the caster itself: by its id, not by how near it stands, so that a foe that steps close never drops out of the turn order. */
    private final boolean[] self = new boolean[FollowerFxMesh.MARKS];
    private int frame, full, flowing;

    public static void setOn(boolean v) { on = v; }
    /** {@code followers.remade}: the flowing magic and the new holds. Off = the files from before, in {@code follower_fx/first}. */
    public static void setRemade(boolean v) { remade = !com.newuniverse.nusmp.client.ClassicLooks.on(!v); }
    public static boolean remade() { return remade; }
    /** An asset, or the one it replaced while {@code followers.remade} is off and there was one. */
    public static ResourceLocation asset(net.minecraft.server.packs.resources.ResourceManager in, String folder, String file) {
        ResourceLocation first = ResourceLocation.fromNamespaceAndPath("anime_multiverse", folder + "/first/" + file);
        return !remade && in.getResource(first).isPresent() ? first : ResourceLocation.fromNamespaceAndPath("anime_multiverse", folder + "/" + file);
    }

    /** The newest cast of this entity that is still running, or null. */
    public static Cast cast(int entity) {
        Cast c = CASTS.isEmpty() ? null : CASTS.get(entity);
        var level = Minecraft.getInstance().level;
        return c == null || level == null || c.over(level.getGameTime()) ? null : c;
    }

    /** A baked move (or the shot of an archer, {@code <card>_shoot}); read off the render thread the first time and kept. */
    public static CompletableFuture<FollowerFxData> file(String id) {
        return FILES.computeIfAbsent(remade ? id : "first " + id, k -> {
            var resources = Minecraft.getInstance().getResourceManager();
            ResourceLocation at = asset(resources, id.startsWith("party_") ? "party_fx" : "follower_fx", id + ".fx.gz");
            return CompletableFuture.supplyAsync(() -> {
                try (var in = resources.open(at)) {
                    return FollowerFxData.read(in);
                } catch (IOException | RuntimeException e) {
                    LOG.warn("The follower effect {} cannot be read", at, e);
                    return null;
                }
            }, net.minecraft.Util.backgroundExecutor());
        });
    }

    @Override public Set<VfxShape> shapes() { return Set.of(VfxShape.FOLLOWER_FX, VfxShape.PARTY_FX); }
    @Override public int hardVertexCap(VfxShape shape) { return CAP; }
    @Override public int vertexBudget(VfxShape shape) { return CAP; }
    /** What it really drew last (most effects use a third of the cap), or its far ring: 20 pieces of 4 faces. */
    @Override public int planCost(VfxInstance inst, double distance) {
        Cast c = running.get(inst);
        return distance * distance > SIMPLE_BEYOND_SQR ? 320 : c == null ? 0 : c.magic ? Math.min(c.used, 5000) : c.used;      // one flowing magic always fits, on the lowest quality too
    }

    // ------------------------------------------------------------------ the looks from before
    public static boolean asClassic(VfxPayload p) { return !on || Minecraft.getInstance().options.particles().get() == net.minecraft.client.ParticleStatus.MINIMAL || FollowerFx.move(p) == null; }

    public static List<VfxPayload> classic(VfxPayload p) {
        List<Vec3> at = new ArrayList<>();
        for (int id : marks(p)) { Entity e = entity(id); if (e != null) at.add(e.getBoundingBox().getCenter()); }
        return FollowerFx.classic(p, at, entity(p.followEntity()) instanceof net.minecraft.world.entity.player.Player who ? who.getLookAngle() : null);
    }

    private static Entity entity(int id) {
        var level = Minecraft.getInstance().level;
        return level == null || id < 0 ? null : level.getEntity(id);
    }

    /** The packet names its marks by the low bits of their ids: the entities near the caster with those bits. One look per cast. */
    private static int[] marks(VfxPayload p) {
        int[] out = {-1, -1, -1, -1};
        var level = Minecraft.getInstance().level;
        if (level == null || FollowerFx.mark(p, 0) == 0) return out;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(p.from(), 72, 72, 72))) {
            for (int i = 0; i < out.length; i++) if (FollowerFx.is(e, FollowerFx.mark(p, i))) out[i] = e.getId();
        }
        return out;
    }

    @Override
    public void onSpawn(VfxInstance inst) {
        FollowerFx.Move m = FollowerFx.move(inst.payload);
        var level = Minecraft.getInstance().level;
        if (m == null || level == null) return;
        long now = level.getGameTime();
        Cast c = new Cast(m, inst, now);
        System.arraycopy(marks(inst.payload), 0, c.marks, 0, c.marks.length);
        for (int i = 0; i < c.last.length; i++) { Entity e = entity(c.marks[i]); if (e != null) c.last[i] = e.position(); }
        running.values().removeIf(x -> x.over(now));
        CASTS.values().removeIf(x -> x.over(now));
        running.put(inst, c);
        CASTS.put(inst.payload.followEntity(), c);
    }

    @Override
    public void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        Cast cast = running.get(inst);
        FollowerFxData d = cast == null ? null : cast.data();
        if (d == null) return;
        if (frame != VfxManager.frame()) { frame = VfxManager.frame(); full = flowing = 0; }
        boolean moves = (d.flags & FollowerFxData.FOLLOW) != 0;
        Vec3 base = moves ? inst.from(ctx) : inst.payload.from(), way = inst.payload.to().subtract(inst.payload.from());
        float dist = (float) Math.sqrt(way.x * way.x + way.z * way.z), sin = dist < 1e-3f ? 0f : (float) way.x / dist, cos = dist < 1e-3f ? 1f : (float) way.z / dist;
        float yaw = (d.flags & FollowerFxData.TURN) != 0 ? inst.followYaw(ctx) : Float.NaN;
        if (!Float.isNaN(yaw)) { sin = -Mth.sin(yaw * Mth.DEG_TO_RAD); cos = Mth.cos(yaw * Mth.DEG_TO_RAD); }
        // the caster's frame: forward (sin, cos) is +z, and +x is to its left (cos, -sin), as in the pictures
        double cx = ctx.camPos.x - base.x, cy = ctx.camPos.y - base.y, cz = ctx.camPos.z - base.z;
        mesh.begin((float) (cx * cos - cz * sin), (float) cy, (float) (cx * sin + cz * cos), moves && ownEyes(inst) ? 0.35f : 1f);
        Vec3 spot = d.target > 0 ? inst.payload.to() : base;
        boolean near = Math.min(spot.distanceToSqr(ctx.camPos), base.distanceToSqr(ctx.camPos)) <= SIMPLE_BEYOND_SQR && ++full <= FULL;
        if (!near) {
            float open = Math.min(1f, inst.ageTicks(ctx.partialTick) / 8f);
            mesh.far(Math.max(1.2f, Math.min(12f, inst.power)) * open, 0.12f, cast.move.rgb());
            if (d.target > 0) base = spot;
        } else {
            marks(cast, d, base, sin, cos, ctx.partialTick);
        }
        boolean magic = cast.magic && near;
        float bx = (float) (base.x - ctx.camPos.x), by = (float) (base.y - ctx.camPos.y), bz = (float) (base.z - ctx.camPos.z);
        if (magic) {
            Vector3f r = ctx.camRight, u = ctx.camUp;
            flow.begin((float) (cx * cos - cz * sin), (float) cy, (float) (cx * sin + cz * cos), r.x * cos - r.z * sin, r.y, r.x * sin + r.z * cos, u.x * cos - u.z * sin, u.y, u.x * sin + u.z * cos,
                    moves && ownEyes(inst) ? 0.35f : 1f, ctx.detail * (flowing++ == 0 ? 1f : 0.4f));
            if (com.newuniverse.nusmp.client.gacha.FollowerLook.beast(entity(inst.payload.followEntity()))) flow.body(com.newuniverse.nusmp.vfx.client.follower.magic.BeastMoves.of(cast.move.id()));
            flow.reach(d.target, d.rigid, d.target > 0 ? dist : Math.max(1f, dist), (float) way.y);
            flow.places = 0;
            for (int i = 0; i < FollowerFxMesh.MARKS; i++) {
                if (!mesh.has[i] || self[i]) continue;                                         // the caster is among its own allies
                int k = flow.places++ * 3;
                flow.place[k] = mesh.foe[i * 3]; flow.place[k + 1] = mesh.foe[i * 3 + 1]; flow.place[k + 2] = mesh.foe[i * 3 + 2];
            }
            MagicMoves.draw(cast.move.id(), flow, inst.ageTicks(ctx.partialTick));
            MagicMoves.hang(cast.move.id(), mesh);
        }
        if (near) mesh.play(d, inst.ageTicks(ctx.partialTick), d.target > 0 ? dist : Math.max(1f, dist), (float) way.y);      // after the magic: it may say where the solid shapes hang
        draw(ctx, buf, bx, by, bz, sin, cos, magic);
        if (magic) flow(buf, bx, by, bz, sin, cos);
        cast.used = Math.max(320, buf.activationUsed());
    }

    /** One of the pictures of {@link MagicMesh#NAMES}. */
    public static ResourceLocation picture(int tex) { return PICTURES[tex]; }

    /** You look out of the eyes of the one this effect follows. */
    public static boolean ownEyes(VfxInstance inst) {
        var mc = Minecraft.getInstance();
        return mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity() != null && inst.payload.followEntity() == mc.getCameraEntity().getId();
    }

    private void marks(Cast cast, FollowerFxData d, Vec3 base, float sin, float cos, float partial) {
        int there = 0;
        while (there < cast.marks.length && cast.marks[there] >= 0) there++;
        for (int i = 0; i < FollowerFxMesh.MARKS; i++) {
            int k = there > 0 && (d.flags & FollowerFxData.SHARE) != 0 ? i % there : i;
            Entity e = entity(cast.marks[k]);
            if (e != null) cast.last[k] = e.getPosition(partial);
            mesh.has[i] = cast.last[k] != null;
            self[i] = cast.marks[k] == cast.inst.payload.followEntity();
            if (!mesh.has[i]) continue;
            Vec3 p = cast.last[k].subtract(base);
            mesh.foe[i * 3] = (float) (p.x * cos - p.z * sin);
            mesh.foe[i * 3 + 1] = (float) p.y;
            mesh.foe[i * 3 + 2] = (float) (p.x * sin + p.z * cos);
        }
    }

    private void draw(VfxRenderContext ctx, VfxVertexBuffer buf, float bx, float by, float bz, float sin, float cos, boolean firm) {
        mesh.sort();
        float v = (OrderMesh.WHITE_ROW + 0.5f) / OrderMesh.ROWS;
        for (int n = 0; n < mesh.quads(); n++) {
            int i = mesh.nth(n), q = i * 4;
            for (int k = 0; k < 12; k += 3) {
                float x = mesh.pos[i * 12 + k], z = mesh.pos[i * 12 + k + 2];
                quad[k] = bx + x * cos + z * sin;
                quad[k + 1] = by + mesh.pos[i * 12 + k + 1];
                quad[k + 2] = bz - x * sin + z * cos;
            }
            boolean full = firm && (mesh.col[q] & mesh.col[q + 1] & mesh.col[q + 2] & mesh.col[q + 3]) >>> 24 >= 0xF8;      // under flowing magic a solid part hides what is behind it
            buf.quad(OrderMesh.SHEET, full ? VfxBlend.SOLID : VfxBlend.ALPHA, quad, 0, 0.375f, v, mesh.col[q], mesh.col[q + 1], mesh.col[q + 2], mesh.col[q + 3]);
        }
        for (int i = 0; i < mesh.halos(); i++) {
            int k = i * 8;
            turn(a, mesh.halo[k], mesh.halo[k + 1], mesh.halo[k + 2], bx, by, bz, sin, cos);
            float size = mesh.halo[k + 6], strength = mesh.halo[k + 7];
            if (!mesh.haloLine[i]) { VfxBloom.glow(ctx, buf, VfxTextures.GLOW_SOFT, a, size, mesh.haloCol[i], strength); continue; }
            turn(b, mesh.halo[k + 3], mesh.halo[k + 4], mesh.halo[k + 5], bx, by, bz, sin, cos);
            float l = a.distance(b), more = l < 1e-3f ? 0f : size / 2 / l;             // the light runs a little past both ends
            float ex = (b.x - a.x) * more, ey = (b.y - a.y) * more, ez = (b.z - a.z) * more;
            int col = VfxVertexBuffer.withAlpha(mesh.haloCol[i], 0.6f * strength);
            buf.beam(ctx, VfxTextures.GLOW_SOFT, VfxBlend.ADD, a.sub(ex, ey, ez), b.add(ex, ey, ez), size, size, 1, 0, col, col);
        }
    }

    /** The flowing magic: one batch a picture, see-through before light; the firm bodies first of all. */
    private void flow(VfxVertexBuffer buf, float bx, float by, float bz, float sin, float cos) {
        for (int i = 0; i < flow.quads(); i++) {
            for (int k = 0; k < 12; k += 3) {
                float x = flow.pos[i * 12 + k], z = flow.pos[i * 12 + k + 2];
                quad[k] = bx + x * cos + z * sin;
                quad[k + 1] = by + flow.pos[i * 12 + k + 1];
                quad[k + 2] = bz - x * sin + z * cos;
            }
            int t = flow.tex[i];
            buf.quad(PICTURES[t], flow.add[i] ? VfxBlend.ADD : MagicMesh.firm(t) ? VfxBlend.SOLID : VfxBlend.ALPHA, t != MagicMesh.SOFT && t != MagicMesh.HCHH_FIRE, quad, flow.uv, i * 8, flow.col, i * 4);
        }
    }

    private static void turn(Vector3f out, float x, float y, float z, float bx, float by, float bz, float sin, float cos) { out.set(bx + x * cos + z * sin, by + y, bz - x * sin + z * cos); }
}
