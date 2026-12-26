package com.newuniverse.nusmp.vfx.client.flow;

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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Puts the {@link FlowSpells} into the world for the layers that drew these effects before (Time, Sealing, the mixed spells); {@code visual.flowingMagic} off = the layers draw their older look.
 * Cost: at most 2,600 faces for the first of a kind in a frame, half the detail for the next two, a fifth for the rest, and less with the distance. No allocation per frame. Render thread only.
 */
public final class FlowDraw {
    private FlowDraw() {}

    public static final int CAP = MagicMesh.MAX_QUADS * 4;
    /** The yellow of the Time grimoire and the gold of the Sealing one: their spells. The chains and clocks of other skills, in other colours, keep their look. */
    private static final int TIME_BOOK = 0xF5D76E, SEAL_BOOK = 0xE8C26A;

    private static final MagicMesh MESH = new MagicMesh();
    private static final Matrix4f AT = new Matrix4f(), BACK = new Matrix4f();
    private static final Vector3f EYE = new Vector3f(), RIGHT = new Vector3f(), UP = new Vector3f(), V = new Vector3f();
    private static final float[] QUAD = new float[12];
    private static final int[] SEEN = new int[FlowSpells.values().length];
    private static int frame;

    /** The shapes that have a flowing look. */
    public static boolean has(VfxShape s) {
        return switch (s) { case TIME_STASIS, TIME_CLOCK, TIME_REWIND, TIME_ACCEL, SEAL_CHAINS, SEAL_TRINITY, MIX_NOVA -> SolidSpells.flowing(); default -> false; };
    }

    /** Is this effect drawn here? */
    public static boolean takes(VfxInstance inst) {
        if (!has(inst.shape)) return false;
        if (inst.shape == VfxShape.MIX_NOVA) return mixed(inst.payload) != null;
        if (inst.shape == VfxShape.TIME_STASIS && inst.duration < 10) return false;     // the quick trail of small balls behind Lucius: over before the glass could close
        int c = inst.color & 0xFFFFFF;
        return inst.payload.color() == 0 || c == (inst.shape.name().startsWith("SEAL") ? SEAL_BOOK : TIME_BOOK);
    }

    /** The mixed spell an area effect stands for, or null. */
    public static FlowSpells mixed(VfxPayload p) {
        if ((p.seed() & MixParts.NAMED) == 0 || (p.seed() & 3) != 2) return null;
        MixParts.Magic a = MixParts.of(p.seed(), 0), b = MixParts.of(p.seed(), 1);
        return a == null || b == null ? null : FlowSpells.mixed(a.id(), b.id());
    }

    /** What the plan of a frame sets aside: one flowing effect always fits, on the lowest quality too. */
    public static int planCost(double distance) { return distance > 48 ? 1600 : 5000; }

    /** Draws the effect and says so, or false = the layer draws its older look. */
    public static boolean render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        if (!takes(inst)) return false;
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
            case SEAL_CHAINS -> { spell = FlowSpells.CHAINS; high = inst.payload.followEntity() >= 0 ? 1 : 0; }      // the one that follows is the barrier
            case SEAL_TRINITY -> spell = FlowSpells.TRINITY;
            default -> { spell = mixed(inst.payload); at = a; }
        }
        AT.translation((float) (at.x - ctx.camPos.x), (float) (at.y - ctx.camPos.y), (float) (at.z - ctx.camPos.z)).scale(spell.scale(inst.power));
        draw(spell, AT, ctx, buf, t, inst.duration, size, high, FollowerFxLayer.ownEyes(inst) ? 0.35f : 1f);
        return true;
    }

    /** One spell in the frame {@code at} (from its own space to the camera's place in the world). */
    static void draw(FlowSpells spell, Matrix4f at, VfxRenderContext ctx, VfxVertexBuffer buf, float t, float dur, float size, float high, float fade) {
        if (frame != VfxManager.frame()) { frame = VfxManager.frame(); java.util.Arrays.fill(SEEN, 0); }
        int nth = SEEN[spell.ordinal()]++;
        double far = Math.sqrt(at.m30() * at.m30() + at.m31() * at.m31() + at.m32() * at.m32()) - 4 * size;
        float detail = ctx.detail * (nth == 0 ? 1f : nth < 3 ? 0.5f : 0.2f) * (far < 32 ? 1f : far < 64 ? 0.5f : 0.25f);
        at.invertAffine(BACK);
        BACK.getTranslation(EYE);
        BACK.transformDirection(ctx.camRight, RIGHT).normalize();
        BACK.transformDirection(ctx.camUp, UP).normalize();
        MESH.begin(EYE.x, EYE.y, EYE.z, RIGHT.x, RIGHT.y, RIGHT.z, UP.x, UP.y, UP.z, fade, detail);
        spell.draw(MESH, t, dur, size, high);
        for (int i = 0; i < MESH.quads(); i++) {
            for (int k = 0; k < 12; k += 3) {
                at.transformPosition(V.set(MESH.pos[i * 12 + k], MESH.pos[i * 12 + k + 1], MESH.pos[i * 12 + k + 2]));
                QUAD[k] = V.x; QUAD[k + 1] = V.y; QUAD[k + 2] = V.z;
            }
            int p = MESH.tex[i];
            buf.quad(FollowerFxLayer.picture(p), MESH.add[i] ? VfxBlend.ADD : MagicMesh.firm(p) ? VfxBlend.SOLID : VfxBlend.ALPHA, p != MagicMesh.SOFT, QUAD, MESH.uv, i * 8, MESH.col, i * 4);
        }
    }
}
