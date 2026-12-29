package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.seal.SealTint;
import com.newuniverse.nusmp.vfx.MixParts;
import com.newuniverse.nusmp.vfx.SolidSpells;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.VfxBlend;
import com.newuniverse.nusmp.vfx.client.VfxInstance;
import com.newuniverse.nusmp.vfx.client.VfxManager;
import com.newuniverse.nusmp.vfx.client.VfxRenderContext;
import com.newuniverse.nusmp.vfx.client.VfxVertexBuffer;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import com.newuniverse.nusmp.vfx.client.layer.FollowerFxLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Puts the {@link FlowSpells} and {@link FlowTrios} into the world for the layers that drew these effects before (Time, Sealing, the mixed spells; Chain, Dark, Lightning, Mercury, Crystal); {@code visual.flowingMagic} off = the layers draw their older look.
 * Cost: at most 2,600 faces for the first of a kind in a frame, half the detail for the next two, a fifth for the rest, and less with the distance. No allocation per frame. Render thread only.
 */
public final class FlowDraw {
    private FlowDraw() {}

    public static final int CAP = MagicMesh.MAX_QUADS * 4;
    /** The yellow of the Time grimoire: its spells; Sealing Magic comes in the colours of SealTint. The chains and clocks of other skills, in other colours, keep their look. */
    private static final int TIME_BOOK = 0xF5D76E, SLASH_BOOK = 0x48FF7A;

    static final MagicMesh MESH = new MagicMesh();
    private static final Matrix4f AT = new Matrix4f(), BACK = new Matrix4f();
    private static final Vector3f EYE = new Vector3f(), RIGHT = new Vector3f(), UP = new Vector3f(), V = new Vector3f();
    private static final float[] QUAD = new float[12];
    private static final int[] SEEN = new int[FlowSpells.values().length + FlowTrios.COUNT + (com.newuniverse.nusmp.vfx.SpellLooks.COUNT + com.newuniverse.nusmp.vfx.SpellArts.ROWS.size()) * 3];
    private static final int TRIOS = FlowSpells.values().length, ARTS = TRIOS + (FlowTrios.SPELLS + com.newuniverse.nusmp.vfx.SpellLooks.COUNT) * 3;
    private static int frame;

    /** The shapes that have a flowing look. */
    public static boolean has(VfxShape s) {
        return switch (s) { case TIME_STASIS, TIME_CLOCK, TIME_REWIND, TIME_ACCEL, SEAL_CHAINS, SEAL_TRINITY, MIX_NOVA, SLASH_BLADES, THUNDER_GLOVES, THUNDER_BOOTS, SEAL_STAR, SEAL_WARD, SEAL_ORB, SEAL_BOX -> SolidSpells.flowing(); default -> FlowTrios.of(s) >= 0 && SolidSpells.flowing(); };
    }

    /** Is this effect drawn here? */
    public static boolean takes(VfxInstance inst) {
        if (com.newuniverse.nusmp.vfx.SpellLooks.look(inst.payload.seed()) >= 0) return SolidSpells.flowing() || (com.newuniverse.nusmp.vfx.SpellLooks.part(inst.payload.seed()) & com.newuniverse.nusmp.vfx.SpellLooks.EXTRA) != 0;
        if (!has(inst.shape)) return false;
        if (inst.shape == VfxShape.MIX_NOVA) return mixed(inst.payload) != null;
        if (inst.shape == VfxShape.THUNDER_GLOVES || inst.shape == VfxShape.THUNDER_BOOTS) return inst.payload.followEntity() >= 0;
        if (inst.shape == VfxShape.SLASH_BLADES) return inst.payload.followEntity() >= 0 && (inst.color & 0xFFFFFF) == SLASH_BOOK;     // relics and bosses borrow the shape in other colours
        if (inst.shape == VfxShape.TIME_STASIS && inst.duration < 10) return false;     // the quick trail of small balls behind Lucius: over before the glass could close
        if (inst.shape.ordinal() >= VfxShape.SEAL_STAR.ordinal() && inst.shape.ordinal() <= VfxShape.SEAL_BOX.ordinal()) return true;      // cast from a merged book, in a colour of its own: gold
        int trio = id(inst);
        if (trio < 0 && FlowTrios.of(inst.shape) >= 0) return false;
        if (trio >= 0 && trio % 3 == FlowTrios.CAST && inst.duration > 60 && !FlowTrios.stays(trio, inst.duration)) return false;      // Herd of Red Beasts: a bolt that stands for five seconds is no bolt
        if (trio >= 0) return FlowTrios.takes(trio, inst.payload.color(), inst.payload.followEntity() >= 0);
        int c = inst.color & 0xFFFFFF;
        return inst.payload.color() == 0 || (inst.shape.name().startsWith("SEAL") ? SealTint.of(c) >= 0 : c == TIME_BOOK);
    }

    /** Which drawing of a whole magic this effect is, or -1. */
    private static int id(VfxInstance inst) { Vec3 a = inst.payload.from(), b = inst.payload.to(); return FlowTrios.of(inst.shape) < 0 ? -1 : FlowTrios.sent(inst.shape, inst.payload.followEntity() >= 0, Math.sqrt((b.x - a.x) * (b.x - a.x) + (b.z - a.z) * (b.z - a.z)), inst.payload.power(), inst.duration); }

    /** The mixed spell an area effect stands for, or null. */
    public static FlowSpells mixed(VfxPayload p) {
        if ((p.seed() & MixParts.NAMED) == 0 || (p.seed() & 3) != 2) return null;
        MixParts.Magic a = MixParts.of(p.seed(), 0), b = MixParts.of(p.seed(), 1);
        return a == null || b == null ? null : FlowSpells.mixed(a.id(), b.id());
    }

    /** What the plan of a frame sets aside: one flowing effect always fits, on the lowest quality too. */
    public static int planCost(double distance) { return distance > 48 ? 1600 : 5000; }
    /** The same for the trios, of which a volley sends five at once: only the first is drawn in full. */
    public static int planCostTrio(double distance) { return distance > 48 ? 1000 : 2600; }

    /** A magic with a drawing of its own in {@link FlowTrios}: {@code VfxManager} draws it, so its older layer needs no line for it. */
    public static boolean redrawn(VfxInstance inst) { return (FlowTrios.of(inst.shape) >= 0 || com.newuniverse.nusmp.vfx.SpellLooks.look(inst.payload.seed()) >= 0) && takes(inst); }

    /** Draws the effect and says so, or false = the layer draws its older look. */
    public static boolean render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        if (!takes(inst)) return false;
        int spell0 = com.newuniverse.nusmp.vfx.SpellLooks.look(inst.payload.seed());
        if (spell0 >= 0) {
            int part = com.newuniverse.nusmp.vfx.SpellLooks.part(inst.payload.seed()) & 3;
            if (part < 3 && SolidSpells.flowing()) trio((FlowTrios.SPELLS + spell0) * 3 + part, 0, inst, ctx, buf);
            return true;
        }
        int trio = id(inst);
        if (trio >= 0) {
            int look = FlowTrios.look(inst.shape, trio, inst.payload.from().distanceTo(inst.payload.to()));
            if (inst.shape == VfxShape.EARTH_RAMPAGE) trio(FlowTrios.EARTH * 3 + FlowTrios.ZONE, FlowTrios.OTHER + EarthFlow.WAVE, inst, ctx, buf);      // the wave she drives before her
            trio(trio, look, inst, ctx, buf);
            return true;
        }
        float t = inst.ageTicks(ctx.partialTick), size = inst.power, high = 0;
        Vec3 a = inst.from(ctx), b = inst.to(ctx), at = b.y < a.y ? b : a;             // the senders give the ground first or last
        FlowSpells spell;
        switch (inst.shape) {
            case TIME_STASIS -> {                                                       // the ball stands on the ground its victim stands on
                spell = FlowSpells.STASIS;
                size *= 0.6f;
                Entity e = ctx.level.getEntity(inst.payload.followEntity());
                high = e != null && e.onGround() ? Math.min(size, Math.max(0.5f * size, e.getBbHeight() / 2)) : size;
                at = a.subtract(0, high, 0);
            }
            case TIME_CLOCK -> { spell = FlowSpells.CLOCK; high = (float) Math.abs(a.y - b.y); if (high < 2) high = 4; }     // one that is worn hangs over its wearer
            case TIME_REWIND -> { spell = FlowSpells.REWIND; at = a; }
            case TIME_ACCEL -> {
                if (inst.payload.followEntity() >= 0) { TimeArms.render(inst, ctx, buf, t); return true; }
                spell = FlowSpells.ACCEL; at = a.y == b.y ? a.subtract(0, 1, 0) : at;
            }
            case SLASH_BLADES, THUNDER_GLOVES, THUNDER_BOOTS -> { TimeArms.render(inst, ctx, buf, t); return true; }
            case SEAL_CHAINS -> { spell = FlowSpells.CHAINS; high = inst.payload.followEntity() >= 0 ? 1 : 0; }      // the one that follows is the barrier
            case SEAL_TRINITY -> spell = FlowSpells.TRINITY;
            case SEAL_STAR -> spell = FlowSpells.SEAL_STAR;
            case SEAL_WARD -> spell = FlowSpells.SEAL_WARD;
            case SEAL_ORB -> spell = FlowSpells.SEAL_ORB;
            case SEAL_BOX -> spell = FlowSpells.SEAL_BOX;
            default -> { spell = mixed(inst.payload); at = a; }
        }
        AT.translation((float) (at.x - ctx.camPos.x), (float) (at.y - ctx.camPos.y), (float) (at.z - ctx.camPos.z)).scale(spell.scale(inst.power));
        draw(spell, AT, ctx, buf, t, inst.duration, size, high, FollowerFxLayer.ownEyes(inst) && spell != FlowSpells.SEAL_WARD ? 0.35f : 1f, Math.max(0, SealTint.of(inst.payload.color())));      // the barrier opens up by itself for the one inside
        return true;
    }

    /** One spell in the frame {@code at} (from its own space to the camera's place in the world). */
    static void draw(FlowSpells spell, Matrix4f at, VfxRenderContext ctx, VfxVertexBuffer buf, float t, float dur, float size, float high, float fade) { draw(spell, at, ctx, buf, t, dur, size, high, fade, 0); }
    private static void draw(FlowSpells spell, Matrix4f at, VfxRenderContext ctx, VfxVertexBuffer buf, float t, float dur, float size, float high, float fade, int tint) {
        int nth = nth(spell.ordinal());
        double far = Math.sqrt(at.m30() * at.m30() + at.m31() * at.m31() + at.m32() * at.m32()) - 4 * size;
        begin(at, ctx, fade, ctx.detail * (nth == 0 ? 1f : nth < 3 ? 0.5f : 0.2f) * (far < 32 ? 1f : far < 64 ? 0.5f : 0.25f));
        spell.draw(MESH, t, dur, size, high, tint);
        put(at, buf);
    }

    private static int nth(int what) {
        if (frame != VfxManager.frame()) { frame = VfxManager.frame(); java.util.Arrays.fill(SEEN, 0); }
        return SEEN[what]++;
    }

    /** An attack, an area or an impact of a whole magic. */
    private static void trio(int id, int look, VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        Vec3 a = inst.from(ctx), b = inst.to(ctx), cam = ctx.camPos;
        float t = inst.ageTicks(ctx.partialTick), len = 0, dur = inst.duration, turn = 0;
        boolean worn = inst.payload.followEntity() >= 0;
        if (id == FlowTrios.MAGMA * 3 + FlowTrios.BURST && Math.abs(b.x - a.x) + Math.abs(b.z - a.z) > 2.5) a = b = a.add(b).scale(0.5);      // Eruption, Lava Flow: the volcano stands on the middle of the line
        boolean other = look >= FlowTrios.OTHER, art = id / 3 >= FlowTrios.SPELLS + com.newuniverse.nusmp.vfx.SpellLooks.COUNT, mother = !art && inst.shape == VfxShape.EARTH_RAMPAGE && !other;
        if (!art && inst.shape == VfxShape.EARTH_CLAWS) { Vec3 hand = b; b = a.add(0, 1, 0); a = hand; dur = Math.min(dur, 22); }      // sent from the target (the older claws rise there) with the caster's eye as its end; closed at tick 9, when it hurts
        if (other || mother) { turn = (float) Math.atan2(a.z - b.z, b.x - a.x); len = (float) Math.sqrt((b.x - a.x) * (b.x - a.x) + (b.z - a.z) * (b.z - a.z)); }
        if (mother) { a = b = a.lerp(b, 0.8); dur = Math.min(dur, 32); }                          // her fists come down when the wave gets there
        if (!art && !mother && id / 3 > FlowTrios.STEEL && id % 3 == FlowTrios.BURST && !worn && Math.abs(b.x - a.x) + Math.abs(b.z - a.z) > 2.5) id += FlowTrios.CAST - FlowTrios.BURST;      // an impact sent along a line starts in the caster's eye: their attack instead
        if (id % 3 == FlowTrios.CAST) {
            double near = a.distanceTo(cam);
            if (!art && near < 1.6 && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {      // many pages start in the caster's eye: their own view shows it leaving the hand
                double k = Math.min(1, (1.6 - near) / 0.8);
                a = a.add((ctx.camRight.x * 0.34 - ctx.camUp.x * 0.32) * k, (ctx.camRight.y * 0.34 - ctx.camUp.y * 0.32) * k, (ctx.camRight.z * 0.34 - ctx.camUp.z * 0.32) * k);
            }
            float x = (float) (b.x - a.x), y = (float) (b.y - a.y), z = (float) (b.z - a.z), flat = (float) Math.sqrt(x * x + z * z);
            len = (float) Math.sqrt(x * x + y * y + z * z);
            if (len < 0.3f) { x = 0; y = 1; z = flat = 0; len = 1.5f; } else { x /= len; y /= len; z /= len; flat /= len; }
            float sx = flat < 0.02f ? 1 : -z / flat, sz = flat < 0.02f ? 0 : x / flat;               // sideways, level; up = sideways x forward
            float ux = -sz * y, uy = sz * x - sx * z, uz = sx * y;
            if (art && (com.newuniverse.nusmp.vfx.SpellLooks.part(inst.payload.seed()) & com.newuniverse.nusmp.vfx.SpellLooks.FRONT) != 0) {      // slope: what stands in it stays upright, up to 60 degrees
                float k = Math.min(1, flat * 2), l;
                ux *= 1 - k; uy = uy * (1 - k) + k; uz *= 1 - k;
                l = (float) Math.sqrt(ux * ux + uy * uy + uz * uz); ux /= l; uy /= l; uz /= l;
            }
            AT.set(x, y, z, 0, ux, uy, uz, 0, sx, 0, sz, 0, (float) (a.x - cam.x), (float) (a.y - cam.y), (float) (a.z - cam.z), 1);
        } else {
            double y = other && id / 3 == FlowTrios.KEY ? Math.max(a.y, floor(ctx, a, 99) + 0.5 * KeyFlow.high(inst.payload.power())) : id % 3 != FlowTrios.ZONE ? worn ? a.y + 1 : a.y : worn ? Math.min(a.y, b.y) : floor(ctx, b.y < a.y ? b : a, 0);      // a bolt may open an area at the height of a chest: it stands on the ground under it
            Entity on = art && worn && id % 3 == FlowTrios.BURST ? ctx.level.getEntity(inst.payload.followEntity()) : null;
            if (on != null) y = on.getPosition(ctx.partialTick).y + 1;                            // a drawing on a body: always one block over the feet, from wherever it was sent
            AT.translation((float) (a.x - cam.x), (float) (y - cam.y), (float) (a.z - cam.z));
        }
        int row = id / 3 - FlowTrios.SPELLS - com.newuniverse.nusmp.vfx.SpellLooks.COUNT;
        if (art && worn && id % 3 != FlowTrios.CAST && MagicArts.turns(row)) {
            if (!(ctx.level.getEntity(inst.payload.followEntity()) instanceof net.minecraft.world.entity.LivingEntity wearer) || wearer.isDeadOrDying()) return;      // nobody wears it any more
            turn = CastSites.turn(net.minecraft.util.Mth.rotLerp(ctx.partialTick, wearer.yBodyRotO, wearer.yBodyRot));
        } else if (art && id % 3 != FlowTrios.CAST && (com.newuniverse.nusmp.vfx.SpellLooks.part(inst.payload.seed()) & com.newuniverse.nusmp.vfx.SpellLooks.FRONT) != 0) turn = com.newuniverse.nusmp.vfx.SpellLooks.turn(inst.payload.seed());
        if (turn != 0) AT.rotateY(turn);
        int kind = look != 0 ? look : FlowTrios.kind(id, inst.payload.color(), inst.seed, worn);
        float power = (inst.payload.power() <= 0 ? 1 : inst.payload.power()) * (art ? 1 : FlowTrios.factor(inst.shape, id));
        boolean puff = worn && FlowTrios.puff(id);
        boolean ring = puff && FlowTrios.ringed(id);
        if (puff) { id += ring ? FlowTrios.ZONE : FlowTrios.BURST; len = 0; AT.translation((float) (a.x - cam.x), (float) (a.y + (ring ? 0 : 1) - cam.y), (float) (a.z - cam.z)); }
        float size = ring ? FlowTrios.RING : FlowTrios.size(id, power, dur, len);
        if (ring) AT.scale(FlowTrios.RING_SCALE);
        else if (puff) size *= 0.35f;
        else if (worn && id >= FlowTrios.LATER && id % 3 == FlowTrios.BURST) size = id / 3 > FlowTrios.STEEL ? Math.max(0.9f, size * 0.5f) : size * (inst.duration <= 16 ? 0.3f : 0.5f);             // on a body: its own size, not three times larger
        if (id % 3 == FlowTrios.BURST) {
            if (kind != FlowTrios.WORN && FlowTrios.stood(id)) AT.setTranslation(AT.m30(), (float) ((worn ? a.y : floor(ctx, a, 1)) - cam.y) + 0.95f * size, AT.m32());
            else if (worn && id / 3 < FlowTrios.SPELLS) AT.rotateY(t * 0.03f);
            else if (id / 3 == FlowTrios.SPELLS + com.newuniverse.nusmp.vfx.SpellLooks.GODS_GAME && ctx.level.getEntity(inst.payload.followEntity()) instanceof net.minecraft.world.entity.LivingEntity god)
                AT.rotateY(-god.yBodyRot * ((float) Math.PI / 180));                       // the painted god floats ahead of him, to the side
            else if (!(art && worn) && !ctx.level.getBlockState(BlockPos.containing(a.x, a.y - 0.3, a.z)).isAir()) AT.translate(0, art ? MagicArts.lift(id / 3 - FlowTrios.SPELLS - com.newuniverse.nusmp.vfx.SpellLooks.COUNT) : 0.45f * Math.min(size, 2.5f), 0);      // sent from the ground: not half under it
        }
        int nth = puff ? 9 : nth(art ? ARTS : TRIOS + id);                                         // the drawings of single spells share one count (SpellArts.MAX_AT_ONCE)
        double far = Math.min(a.distanceTo(cam), b.distanceTo(cam)) - 3 * size;
        Entity me = Minecraft.getInstance().getCameraEntity();
        boolean inside = id / 3 >= FlowTrios.ELEMENTS && (id / 3 < FlowTrios.SPELLS || id / 3 == FlowTrios.SPELLS + com.newuniverse.nusmp.vfx.SpellLooks.CAMO) && id % 3 == FlowTrios.BURST && (a.distanceToSqr(cam) < 2.25 * size * size || me != null && me.distanceToSqr(a) < Math.max(2.25, size * size));      // the eye stands in the blast (the caster's own, or the camera behind them): they see through it
        begin(AT, ctx, inside ? Minecraft.getInstance().options.getCameraType().isFirstPerson() ? 0.22f : 0.4f : !art && worn && id / 3 != FlowTrios.SPELLS + com.newuniverse.nusmp.vfx.SpellLooks.GODS_GAME && FollowerFxLayer.ownEyes(inst) ? 0.35f : 1f, ctx.detail * (nth == 0 ? 1f : nth < (id % 3 == FlowTrios.CAST ? 5 : 3) ? 0.5f : 0.2f) * (far < 32 ? 1f : far < 64 ? 0.4f : 0.2f));
        if (id / 3 >= FlowTrios.SPELLS) {
            kind = inst.payload.color() & 0xFFFFFF;
            if (id / 3 == FlowTrios.SPELLS + com.newuniverse.nusmp.vfx.SpellLooks.CAMO) {      // the colours of the world round him
                BlockPos under = BlockPos.containing(a.x, a.y - 0.3, a.z);
                int c = ctx.level.getBlockState(under).getMapColor(ctx.level, under).col;
                kind = c == 0 ? 0x5C8A46 : c;
            }
        }
        float pace = ring ? 1.6f : 1;                                                           // a whole field, opened and closed within a cast
        if (art) CastSites.fill(inst, ctx, row, id % 3, size, id % 3 == FlowTrios.CAST ? b : a, AT, BACK);
        if (t < dur) FlowTrios.draw(MESH, id, t * pace, dur * pace, len, size, kind);
        put(AT, buf, !inside, 1);
        if (art) MagicArt.SITE.clear();
    }

    /** The ground under a point, at most two blocks down; without any, {@code none} blocks under it. */
    static double floor(VfxRenderContext ctx, Vec3 a, double none) {
        for (int i = 0; i < 3; i++) {
            BlockPos p = BlockPos.containing(a.x, a.y + 0.1 - i, a.z);
            var solid = ctx.level.getBlockState(p).getCollisionShape(ctx.level, p);
            if (!solid.isEmpty() && p.getY() + solid.max(net.minecraft.core.Direction.Axis.Y) <= a.y + 0.6) return p.getY() + solid.max(net.minecraft.core.Direction.Axis.Y);
        }
        return a.y - none;
    }

    static void begin(Matrix4f at, VfxRenderContext ctx, float fade, float detail) {
        at.invertAffine(BACK);
        BACK.getTranslation(EYE);
        BACK.transformDirection(ctx.camRight, RIGHT).normalize();
        BACK.transformDirection(ctx.camUp, UP).normalize();
        MESH.begin(EYE.x, EYE.y, EYE.z, RIGHT.x, RIGHT.y, RIGHT.z, UP.x, UP.y, UP.z, fade, detail);
    }

    static void put(Matrix4f at, VfxVertexBuffer buf) { put(at, buf, true, 1); }

    /** {@code steep}: what is made small enough for a close look is whole again sooner: 1 = from 1.7 blocks on, 6 = from 0.87. */
    static void put(Matrix4f at, VfxVertexBuffer buf, float steep) { put(at, buf, true, steep); }

    /** {@code hides}: firm faces hide what is behind them; if not, they can be seen through (a solid face has no transparency). */
    private static void put(Matrix4f at, VfxVertexBuffer buf, boolean hides, float steep) {
        for (int i = 0; i < MESH.quads(); i++) {
            for (int k = 0; k < 12; k += 3) {
                at.transformPosition(V.set(MESH.pos[i * 12 + k], MESH.pos[i * 12 + k + 1], MESH.pos[i * 12 + k + 2]));
                QUAD[k] = V.x; QUAD[k + 1] = V.y; QUAD[k + 2] = V.z;
            }
            float near = steep * FlowTrios.near(QUAD);
            if (near < 0.02f) continue;
            if (near < 1) for (int k = i * 4; k < i * 4 + 4; k++) MESH.col[k] = MESH.col[k] & 0xFFFFFF | (int) ((MESH.col[k] >>> 24) * near) << 24;
            int p = MESH.tex[i];
            buf.quad(p == CasterDouble.SKIN && CastSites.skin != null ? CastSites.skin : FollowerFxLayer.picture(p), MESH.add[i] ? VfxBlend.ADD : hides && MagicMesh.firm(p) ? VfxBlend.SOLID : VfxBlend.ALPHA, p != MagicMesh.SOFT, QUAD, MESH.uv, i * 8, MESH.col, i * 4);
        }
    }
}
