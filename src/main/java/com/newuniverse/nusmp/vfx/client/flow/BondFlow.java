package com.newuniverse.nusmp.vfx.client.flow;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.blackcat.BlackCatBond;
import com.newuniverse.nusmp.client.ShishouMeshDraw;
import com.newuniverse.nusmp.client.aura.AuraRender;
import com.newuniverse.nusmp.client.geo.GeoDraw;
import com.newuniverse.nusmp.client.geo.GeoModelData;
import com.newuniverse.nusmp.client.playermodel.ExtraModels;
import com.newuniverse.nusmp.client.playermodel.PlayerAssets;
import com.newuniverse.nusmp.client.playermodel.PlayerLook;
import com.newuniverse.nusmp.client.prop.PropDraw;
import com.newuniverse.nusmp.shishou.ShishouComponents;
import com.newuniverse.nusmp.shishou.ShishouForms;
import com.newuniverse.nusmp.shishou.ShishouItem;
import com.newuniverse.nusmp.vfx.SolidSpells;
import com.newuniverse.nusmp.vfx.client.VfxBlend;
import com.newuniverse.nusmp.vfx.client.VfxInstance;
import com.newuniverse.nusmp.vfx.client.VfxManager;
import com.newuniverse.nusmp.vfx.client.VfxRenderContext;
import com.newuniverse.nusmp.vfx.client.VfxVertexBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.smooth;

/**
 * Puts {@link SwordBond} into the world for {@link ThunderFlow}: where the sword really is (the item renderer tells, every frame it draws it, so the light goes with every swing, in both hands and all forms), the double of light, the plates of
 * the sword's own armour on the parts of the body, and where the foe is. Shape CAT_SWORD_BOND, its power says which picture ({@link BlackCatBond}).
 * Cost: at most 400 faces of light for one picture (about 840 for the second in which the plates fly); the double is the mesh of the sword (about 720 faces) for the first three of a frame within 48 blocks, the plates are 21 boxes drawn twice within 48 blocks. There is one such sword in a
 * world, so normally one bearer. Nothing is built per frame. Render thread only.
 * Each picture brings its own sound (black_cat.bond_*), played here once, where it is seen: no packet more.
 */
public final class BondFlow {
    private BondFlow() {}

    /** The sword as it was drawn: grip, tip and a point beside the grip. From outside as seen from the camera's place in the world, in her own hand as seen by the eye (left, up, ahead), for that hand is drawn after the world. */
    private static final class Hand { final Vector3f grip = new Vector3f(), tip = new Vector3f(), edge = new Vector3f(); boolean own; float seen = -100; }
    /** The double: its packet, when it is called back, and where it was seen last (x, y, z in the world, its way). */
    private static final class Twin { VfxInstance inst; float last; double x, y, z; final Vector3f way = new Vector3f(); boolean seen, home; }
    /** The armour: when the plates leave again, when the last blow fell, where the plates sit (measured while the body is drawn). */
    private static final class Suit { final VfxInstance inst; float until, hurt = -100; boolean posed, off; final float[] places = new float[63]; Suit(VfxInstance inst) { this.inst = inst; until = inst.duration - SwordBond.LOOSE - 2; } }
    /** The black thunder on the blade: its newest packet and since when. */
    private static final class Edge { VfxInstance inst; float since, seen = -100; boolean heard; }
    /** One blow: where the foe's middle was last, its half width and size. */
    private static final class Hit {
        final float wide, foe; final Twin twin; Vec3 at;
        Hit(Entity e, Vec3 at, Twin twin) { this.at = at; this.twin = twin; wide = Math.clamp(e == null ? 0.3f : e.getBbWidth() / 2, 0.15f, 1.5f); foe = Math.clamp(e == null ? 1 : e.getBbHeight() / 1.8f, 0.5f, 2.5f); }
    }
    private record Plate(PlayerLook.Anchor on, GeoModelData.Bone bone, GeoModelData.Cube cube, Vector3f mid) {}

    private static final Map<Integer, Hand> HANDS = new HashMap<>();
    private static final Map<Integer, Twin> TWINS = new HashMap<>();
    private static final Map<Integer, Suit> SUITS = new HashMap<>();
    private static final Map<Integer, Edge> EDGES = new HashMap<>();
    private static final Map<VfxInstance, Hit> HITS = new HashMap<>();
    private static final PlayerLook.Anchor[] ORDER = {PlayerLook.Anchor.BODY, PlayerLook.Anchor.ARM_R, PlayerLook.Anchor.ARM_L, PlayerLook.Anchor.LEG_R, PlayerLook.Anchor.LEG_L};      // no helmet: her ears stay free
    private static final String ARMOUR = "pmx_shishou_armour";
    private static List<Plate> plates = List.of();
    private static GeoModelData platesOf;
    private static ResourceLocation steel, gleam;

    private static final Matrix4f AT = new Matrix4f(), BACK = new Matrix4f(), MOVE = new Matrix4f();
    private static final Quaternionf TURN = new Quaternionf();
    private static final Vector3f A = new Vector3f(), B = new Vector3f(), C = new Vector3f(), LOOK = new Vector3f();
    private static final float[] QUAD = new float[12], UV = new float[8];
    private static final int[] COL = new int[4];
    /** The hand is drawn with a field of view of its own, 70 degrees: half its height at one block. */
    private static final float HAND_VIEW = 0.7002f;
    private static int frame, drawn;

    static void clear() { HANDS.clear(); TWINS.clear(); SUITS.clear(); EDGES.clear(); HITS.clear(); }
    static int kind(VfxInstance inst) { return Math.abs(Math.round(inst.payload.power())); }
    static int planCost(VfxInstance inst, double distance) {
        return switch (kind(inst)) { case BlackCatBond.TWIN, BlackCatBond.CROSS -> distance > 48 ? 1200 : 4500; case BlackCatBond.MOON -> 500; case BlackCatBond.ARMOUR, BlackCatBond.BLOW -> {
                Suit s = SUITS.get(inst.payload.followEntity());
                yield s == null || s.inst != inst ? 0 : distance > 48 ? 1200 : inst.age() < 30 || inst.age() > s.until ? 3400 : 1600;
            }
            default -> 1000; };
    }

    static void spawn(VfxInstance inst) {
        Minecraft mc = Minecraft.getInstance();
        int id = inst.payload.followEntity();
        switch (kind(inst)) {
            case BlackCatBond.MEET -> sound(inst, "bond_take", 0.8f);
            case BlackCatBond.TWIN -> { TWINS.values().removeIf(w -> w.inst.done()); Twin w = new Twin(); w.inst = inst; w.last = inst.duration; TWINS.put(id, w); sound(inst, "bond_twin", 0.7f); }
            case BlackCatBond.CROSS, BlackCatBond.MOON -> {
                HITS.keySet().removeIf(VfxInstance::done);
                HITS.put(inst, new Hit(mc.level.getEntity((int) inst.seed), inst.payload.to(), kind(inst) == BlackCatBond.CROSS ? TWINS.remove(id) : null));
                if (kind(inst) == BlackCatBond.CROSS) sound(inst, "bond_cross", 1); else sound(inst, "bond_moon", 0.8f);
            }
            case BlackCatBond.ARMOUR, BlackCatBond.BLOW -> {
                SUITS.values().removeIf(s -> s.inst.done());
                Suit s = SUITS.get(id);
                if (s == null || kind(inst) == BlackCatBond.ARMOUR || s.inst.age() > s.until) SUITS.put(id, s = new Suit(inst));      // a blow on armour this client has not seen closing: it closes now
                if (kind(inst) == BlackCatBond.BLOW) s.hurt = s.inst.age();
                if (kind(inst) == BlackCatBond.BLOW) sound(inst, "bond_guard", 0.8f); else sound(inst, "bond_armour", 0.9f);
            }
            case BlackCatBond.BLADE -> { EDGES.values().removeIf(w -> w.inst.done()); EDGES.computeIfAbsent(id, k -> new Edge()).inst = inst; }
            default -> { }
        }
    }

    private static void sound(VfxInstance inst, String name, float volume) {
        var level = Minecraft.getInstance().level;
        Entity cat = level.getEntity(inst.payload.followEntity());
        ThunderFlow.sound(level, cat == null ? inst.payload.from() : cat.position(), name, volume, 1);
    }

    // ------------------------------------------------------------------ where the sword is
    /** From the item renderer, each time it draws this sword in a hand; {@code grip}: the point the hand holds, {@code top}: the height of the tip, both in the mesh. */
    public static void held(Entity e, boolean own, Matrix4f m, float[] grip, float top) {
        if (e == null || grip == null || !SolidSpells.flowing() || !own && RenderSystem.getProjectionMatrix().m23() == 0) return;      // the figure in the inventory is not the one in the world
        if (HANDS.size() > 16) HANDS.clear();
        Hand h = HANDS.computeIfAbsent(e.getId(), k -> new Hand());
        m.transformPosition(grip[0], grip[1], grip[2], h.grip); m.transformPosition(grip[0], top, grip[2], h.tip); m.transformPosition(grip[0] + 1, grip[1], grip[2], h.edge);
        h.own = own; h.seen = now(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        if (own) { seen(h.grip); seen(h.tip); seen(h.edge); }
    }
    private static void seen(Vector3f p) {
        var cam = Minecraft.getInstance().gameRenderer.getMainCamera();
        p.set(p.dot(cam.getLeftVector()), p.dot(cam.getUpVector()), p.dot(cam.getLookVector()));
    }
    private static float now(float partial) { var level = Minecraft.getInstance().level; return level == null ? 0 : level.getGameTime() % 24000 + partial; }
    private static boolean holds(Entity e) { return e instanceof LivingEntity l && (l.getMainHandItem().getItem() instanceof ShishouItem || l.getOffhandItem().getItem() instanceof ShishouItem); }

    /** The sword, told to {@link SwordBond} in the measure of the stage {@code at}. A sword that was not drawn just now (behind you, a shield, no hand on the screen) is where such a sword usually is. */
    private static void sword(Matrix4f at, int id, boolean own, float now) {
        Hand h = HANDS.get(id);
        at.invertAffine(BACK);
        if (h == null || h.own != own || Math.abs(now - h.seen) > 1.5f) {
            SwordBond.gx = own ? -0.58f : -0.38f; SwordBond.gy = own ? 1.02f : 0.80f; SwordBond.gz = own ? 0.74f : 0.42f;
            way(own ? 0.16f : -0.05f, own ? 0.80f : 0.55f, own ? 0.55f : 0.83f); SwordBond.sx = 0; SwordBond.sy = -SwordBond.dz; SwordBond.sz = SwordBond.dy; SwordBond.len = SwordBond.LONG;
            return;
        }
        put(h.grip, own, A); put(h.tip, own, B); put(h.edge, own, C);
        SwordBond.gx = A.x; SwordBond.gy = A.y; SwordBond.gz = A.z;
        B.sub(A); SwordBond.len = Math.clamp(B.length(), 0.3f, 3f); way(B.x, B.y, B.z);
        C.sub(A).normalize(); SwordBond.sx = C.x; SwordBond.sy = C.y; SwordBond.sz = C.z;
    }
    private static void put(Vector3f from, boolean own, Vector3f to) {
        if (own) {
            float r = view(false);
            var cam = Minecraft.getInstance().gameRenderer.getMainCamera();
            Vector3f l = cam.getLeftVector(), u = cam.getUpVector(), f = cam.getLookVector();
            float x = from.x * r, y = from.y * r, z = from.z;
            to.set(l.x * x + u.x * y + f.x * z, l.y * x + u.y * y + f.y * z, l.z * x + u.z * y + f.z * z);
        } else to.set(from);
        BACK.transformPosition(to);
    }
    private static void way(float x, float y, float z) { float l = Math.max(1e-4f, (float) Math.sqrt(x * x + y * y + z * z)); SwordBond.dx = x / l; SwordBond.dy = y / l; SwordBond.dz = z / l; }
    /** How much wider the world is seen than the hand; {@code flat}: from side to side, against a screen of 16 to 9. */
    private static float view(boolean flat) { Matrix4f v = RenderSystem.getProjectionMatrix(); return flat ? 1 / Math.max(0.2f, Math.abs(v.m00())) / (HAND_VIEW * 16 / 9) : 1 / Math.max(0.2f, Math.abs(v.m11())) / HAND_VIEW; }

    // ------------------------------------------------------------------ where it all stands
    /** Upright on her feet, looking where her body looks; one who swims or glides has it lower. */
    private static void stand(Matrix4f at, Entity cat, Vec3 cam, float partial) {
        Vec3 p = cat.getPosition(partial);
        float yaw = cat.getYRot(), size = 1, low = 0;
        if (cat instanceof LivingEntity e) { yaw = Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot); size = e.getScale(); low = e.isVisuallySwimming() || e.isFallFlying() ? 0.85f : 0; }
        at.translation((float) (p.x - cam.x), (float) (p.y - cam.y), (float) (p.z - cam.z)).rotateY(-(float) Math.toRadians(yaw)).scale(size).translate(0, -low, 0);
    }
    /** Before her own eyes, which stand at 0, 1.62, 0. {@code flat}: it keeps to the edges of any screen. */
    private static void eyes(VfxRenderContext ctx, boolean flat) {
        LOOK.set(ctx.camRight).negate().cross(ctx.camUp);
        AT.set(-ctx.camRight.x, -ctx.camRight.y, -ctx.camRight.z, 0, ctx.camUp.x, ctx.camUp.y, ctx.camUp.z, 0, LOOK.x, LOOK.y, LOOK.z, 0, 0, 0, 0, 1).scale(view(flat), view(false), 1).translate(0, -1.62f, 0);
    }

    static void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        if (frame != VfxManager.frame()) { frame = VfxManager.frame(); drawn = 0; }
        int id = inst.payload.followEntity(), kind = kind(inst);
        Entity cat = ctx.level.getEntity(id);
        if (cat == null || cat.isInvisible() || kind == BlackCatBond.BLOW && (SUITS.get(id) == null || SUITS.get(id).inst != inst)) return;
        if (kind != BlackCatBond.MOON && kind != BlackCatBond.CROSS && ThunderFlow.gone(cat, ctx.partialTick)) return;
        boolean own = ThunderFlow.eyes(id);
        float t = inst.ageTicks(ctx.partialTick), now = now(ctx.partialTick);
        int nth = drawn++;
        float detail = ctx.detail * (nth < 3 ? 1f : nth < 8 ? 0.5f : 0.2f) * ThunderFlow.far(cat.position().distanceTo(ctx.camPos));
        boolean near = nth < 3 && cat.position().distanceToSqr(ctx.camPos) < 48 * 48;
        SwordBond.foe = 1;
        switch (kind) {
            case BlackCatBond.MEET -> {
                if (!holds(cat)) { inst.expire(); return; }
                begin(ctx, cat, id, own, false, now, detail);
                SwordBond.meet(FlowDraw.MESH, t, own);
            }
            case BlackCatBond.TWIN -> {
                Twin w = TWINS.get(id);
                if (w == null || w.inst != inst) return;
                if (!holds(cat)) w.last = Math.min(w.last, t + 5);                                   // the sword is put away: it calls its double back
                if (!w.home && w.last - t <= 5) { w.home = true; sound(inst, "bond_home", 0.6f); }
                begin(ctx, cat, id, own, false, now, detail);
                SwordBond.twin(FlowDraw.MESH, t, w.last - t, now, own);
                if (SwordBond.DOUBLE[6] <= 0) { w.seen = false; return; }
                AT.transformPosition(SwordBond.DOUBLE[0], SwordBond.DOUBLE[1], SwordBond.DOUBLE[2], A); AT.transformDirection(SwordBond.DOUBLE[3], SwordBond.DOUBLE[4], SwordBond.DOUBLE[5], w.way);
                w.x = A.x + ctx.camPos.x; w.y = A.y + ctx.camPos.y; w.z = A.z + ctx.camPos.z; w.seen = true;
                if (near) twin(buf);
            }
            case BlackCatBond.CROSS, BlackCatBond.MOON -> {
                Hit h = HITS.get(inst);
                if (h == null) return;
                blow(inst, ctx, cat, h, own, id, now, detail);
                if (kind == BlackCatBond.MOON) SwordBond.cut(FlowDraw.MESH, t, inst.payload.power() < 0 ? -1 : 1, 1.2f, own, 0xFF05030B, 0xFF8A3DFF, 0xFFF0E2FF);
                else {
                    SwordBond.rested = h.twin != null && h.twin.seen;
                    if (SwordBond.rested) {
                        BACK.transformPosition(A.set((float) (h.twin.x - ctx.camPos.x), (float) (h.twin.y - ctx.camPos.y), (float) (h.twin.z - ctx.camPos.z))); BACK.transformDirection(h.twin.way, B).normalize();
                        SwordBond.REST[0] = A.x; SwordBond.REST[1] = A.y; SwordBond.REST[2] = A.z; SwordBond.REST[3] = B.x; SwordBond.REST[4] = B.y; SwordBond.REST[5] = B.z;
                    }
                    SwordBond.cross(FlowDraw.MESH, t, now, own);
                    if (near && SwordBond.DOUBLE[6] > 0.02f) twin(buf);
                }
            }
            case BlackCatBond.ARMOUR, BlackCatBond.BLOW -> {
                Suit s = SUITS.get(id);
                if (s == null || s.inst != inst) return;
                boolean posed = s.posed;
                s.posed = false;
                if (!holds(cat)) s.until = Math.min(s.until, t);
                if (!s.off && t >= s.until) { s.off = true; sound(inst, "bond_off", 0.7f); }
                if (!own && !posed) return;
                begin(ctx, cat, id, own, true, now, detail);
                SwordBond.armour(FlowDraw.MESH, t, s.until, Math.clamp(1 - (t - s.hurt) / 8, 0f, 1f), s.places, 21, now, own);
            }
            case BlackCatBond.BLADE -> {
                Edge w = EDGES.get(id);
                if (w == null || w.inst != inst || !holds(cat) || ThunderFlow.storming(id, ctx.partialTick)) return;
                if (Math.abs(now - w.seen) > 10) w.since = now;
                w.seen = now;
                if (!w.heard) { w.heard = true; sound(inst, "bond_blade", 0.85f); }              // once for each awakening
                begin(ctx, cat, id, own, false, now, detail);
                SwordBond.blade(FlowDraw.MESH, Math.min(smooth((now - w.since) / 8), Math.clamp((inst.duration - t) / 4, 0f, 1f)), now, own);
            }
            default -> { return; }
        }
        FlowDraw.put(AT, buf, own ? 6 : 2);
    }
    private static void begin(VfxRenderContext ctx, Entity cat, int id, boolean own, boolean flat, float now, float detail) {
        if (own) eyes(ctx, flat); else stand(AT, cat, ctx.camPos, ctx.partialTick);
        sword(AT, id, own, now);
        FlowDraw.begin(AT, ctx, 1f, detail);
    }
    /** Between the two of them, wherever both go: she stands at 0 and the foe is ahead. */
    private static void blow(VfxInstance inst, VfxRenderContext ctx, Entity cat, Hit h, boolean own, int id, float now, float detail) {
        Entity foe = ctx.level.getEntity((int) inst.seed);
        if (foe != null && !foe.isRemoved()) h.at = foe.getPosition(ctx.partialTick).add(0, foe.getBbHeight() / 2, 0);
        float size = cat instanceof LivingEntity e ? Math.clamp(e.getScale(), 0.4f, 3f) : 1;
        Vec3 at = own ? ctx.camPos.subtract(0, 1.62 * size, 0) : cat.getPosition(ctx.partialTick), way = h.at.subtract(at);
        SwordBond.foeZ = Math.max(0.8f, (float) way.horizontalDistance() / size); SwordBond.foeY = (float) way.y / size; SwordBond.foe = h.foe / size; SwordBond.front = Math.min(h.wide / size, SwordBond.foeZ - 0.5f);
        AT.translation((float) (at.x - ctx.camPos.x), (float) (at.y - ctx.camPos.y), (float) (at.z - ctx.camPos.z)).rotateY((float) Math.atan2(way.x, way.z)).scale(size);
        sword(AT, id, own, now);
        FlowDraw.begin(AT, ctx, 1f, detail);
    }

    /** The sword once more, made of its own light, where {@link SwordBond#DOUBLE} says. */
    private static void twin(VfxVertexBuffer buf) {
        float[] d = SwordBond.DOUBLE;
        float ex = 0, ey = -d[5], ez = d[4], l = (float) Math.sqrt(ey * ey + ez * ez);
        if (l < 1e-3f) { ey = 1; l = 1; }
        ey /= l; ez /= l;
        float nx = d[4] * ez - d[5] * ey, ny = d[5] * ex - d[3] * ez, nz = d[3] * ey - d[4] * ex, k = 0.01222f * 0.9375f;
        for (int pass = 0; pass < 2; pass++) {
            List<float[]> quads = ShishouMeshDraw.quads(pass == 1);
            ResourceLocation picture = ShishouMeshDraw.picture(pass == 1);
            if (picture == null) continue;
            int a = Math.round(255 * d[6] * (pass == 0 ? 0.5f : 0.9f)), r = pass == 0 ? 0x6C : 0x66, g = pass == 0 ? 0x9C : 0xE0;
            for (int q = 0; q + 3 < quads.size(); q += 4) {
                float[] first = quads.get(q);
                float light = 0.78f + 0.22f * (ey * first[5] + d[4] * first[6] + ny * first[7]);
                for (int i = 0; i < 4; i++) {
                    float[] v = quads.get(q + i);
                    float x = v[0] * k, y = (v[1] - 16.48f) * k, z = v[2] * k;
                    AT.transformPosition(d[0] + d[3] * y + ex * x + nx * z, d[1] + d[4] * y + ey * x + ny * z, d[2] + d[5] * y + ez * x + nz * z, A);
                    QUAD[i * 3] = A.x; QUAD[i * 3 + 1] = A.y; QUAD[i * 3 + 2] = A.z; UV[i * 2] = v[3] / 128; UV[i * 2 + 1] = v[4] / 128;
                }
                float close = Math.min(1, 6 * FlowTrios.near(QUAD));
                if (close < 0.02f) continue;
                int c = Math.round(a * close) << 24 | Math.round(r * light) << 16 | Math.round(g * light) << 8 | Math.round(255 * light);
                COL[0] = COL[1] = COL[2] = COL[3] = c;
                buf.quad(picture, pass == 0 ? VfxBlend.ALPHA : VfxBlend.ADD, false, QUAD, UV, 0, COL, 0);
            }
        }
    }

    // ------------------------------------------------------------------ the plates on her body
    /** From the layer that draws her ears and tail: measures where the plates sit on the body as it is drawn right now, and draws them there or on their way. */
    public static void plates(PoseStack pose, MultiBufferSource buffers, int light, LivingEntity cat, PlayerModel<?> model, float partial) {
        Suit s = SUITS.isEmpty() ? null : SUITS.get(cat.getId());
        if (s == null || s.inst.done() || cat.isInvisible() || !SolidSpells.flowing() || RenderSystem.getProjectionMatrix().m23() == 0) return;
        ExtraModels.Ready r = ExtraModels.of(ARMOUR);
        if (r.empty()) return;
        if (platesOf != r.model) read(r);
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        stand(AT, cat, cam, partial);
        sword(AT, cat.getId(), false, now(partial));
        float t = s.inst.ageTicks(partial);
        int n = Math.min(21, plates.size());
        boolean worn = formed(cat.getMainHandItem()) || formed(cat.getOffhandItem()), draws = !worn && cat.position().distanceToSqr(cam) < 48 * 48;      // the sword's own Armour form is on: it has these plates already
        for (int pass = 0; pass < (draws ? 2 : 1); pass++) {
            if (pass == 1 && gleam == null) break;
            var into = draws ? buffers.getBuffer(pass == 0 ? AuraRender.cutout(steel) : AuraRender.additive(gleam)) : null;
            for (int i = 0; i < n; i++) {
                Plate p = plates.get(i);
                ModelPart part = part(model, p.on);
                pose.pushPose();
                part.translateAndRotate(pose);
                pose.translate(-part.x / 16f, -part.y / 16f, -part.z / 16f);
                Matrix4f m = pose.last().pose();
                m.transformPosition(p.mid, A);
                BACK.transformPosition(A, B);
                s.places[i * 3] = B.x; s.places[i * 3 + 1] = B.y; s.places[i * 3 + 2] = B.z;
                float out = SwordBond.away(i, n, t, s.until);
                if (draws && out < 0.97f) {
                    if (out > 0) {                                                                  // on its way: smaller, turning, where the path says
                        SwordBond.path(i, n, out, B.x, B.y, B.z);
                        AT.transformPosition(SwordBond.at(0), SwordBond.at(1), SwordBond.at(2), C);
                        TURN.rotationY((out * 9 + i) * smooth(out * 3));
                        MOVE.translation(C).rotate(TURN).scale(1 - 0.45f * smooth(out * 2)).translate(-A.x, -A.y, -A.z).mul(m);
                        m.set(MOVE);
                        pose.last().normal().rotateLocal(TURN);
                    }
                    GeoDraw.plate(pose, into, r.model, p.bone, p.cube, pass == 0 ? light : PropDraw.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
                }
                pose.popPose();
            }
        }
        s.posed = true;
    }
    private static boolean formed(net.minecraft.world.item.ItemStack s) { return s.getItem() instanceof ShishouItem && ShishouComponents.form(s) == ShishouForms.ARMOUR; }
    private static ModelPart part(PlayerModel<?> m, PlayerLook.Anchor a) { return switch (a) { case HEAD -> m.head; case BODY -> m.body; case ARM_R -> m.rightArm; case ARM_L -> m.leftArm; case LEG_R -> m.rightLeg; case LEG_L -> m.leftLeg; }; }
    private static void read(ExtraModels.Ready r) {
        List<Plate> all = new ArrayList<>();
        for (PlayerLook.Anchor a : ORDER) if (r.views.get(a) != null) for (GeoModelData.Bone b : r.views.get(a).roots) for (GeoModelData.Cube c : b.cubes) all.add(new Plate(a, b, c, middle(c)));
        plates = all; platesOf = r.model;
        steel = PlayerAssets.extraTexture(ARMOUR, false); gleam = PlayerAssets.extraTexture(ARMOUR, true);
        if (!PlayerAssets.exists(gleam)) gleam = null;
    }
    /** The middle of a box of the file, turned as {@link GeoDraw} turns it, in blocks on the part it hangs on. */
    static Vector3f middle(GeoModelData.Cube c) {
        Vector3f v = new Vector3f(c.ox + c.sx / 2, -(c.oy + c.sy / 2), c.oz + c.sz / 2);
        if (c.hasRot) v.sub(c.px, -c.py, c.pz).rotate(new Quaternionf().rotationZYX(-(float) Math.toRadians(c.rz), (float) Math.toRadians(c.ry), -(float) Math.toRadians(c.rx))).add(c.px, -c.py, c.pz);
        return v.add(0, 24, 0).div(16);
    }
}
