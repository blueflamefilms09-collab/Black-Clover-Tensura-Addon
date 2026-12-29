package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.AbstractVfxLayer;
import com.newuniverse.nusmp.vfx.client.OrderMesh;
import com.newuniverse.nusmp.vfx.client.VfxBlend;
import com.newuniverse.nusmp.vfx.client.VfxInstance;
import com.newuniverse.nusmp.vfx.client.VfxRenderContext;
import com.newuniverse.nusmp.vfx.client.VfxVertexBuffer;
import com.newuniverse.nusmp.vfx.client.flow.FlowDraw;
import com.newuniverse.nusmp.vfx.client.flow.ThunderFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.Set;

/**
 * Why: Fran's black lightning, built like New Order: solid lit blocks (black, with a violet edge and real glow round them) through {@link OrderMesh}, and one beast, {@link BlackThunderTiger}. The awakening calls it up
 * behind her, the Fang is its bite; the CAT_ shapes are the race skills ({@code blackcat.BlackCatArts}). Cost: at most {@link OrderMesh#MAX_QUADS} solid faces and {@link #GLOWS} glow faces for one effect ({@link #CAP} vertices); at most {@link #FULL} effects a frame are drawn whole,
 * the rest and those beyond 48 blocks draw one bolt. The awakening, its aura and the Fang are flowing magic ({@link ThunderFlow}) unless {@code visual.flowingMagic} is off.
 */
public final class BlackThunderLayer extends AbstractVfxLayer {
    public static final int GLOWS = 100, CAP = (OrderMesh.MAX_QUADS + GLOWS) * 4, FULL = 8;
    /** The older awakening and Fang are over sooner than the server times the new ones. */
    private static final int BURST = 36, FANG = 18, STEP = 12, STRIKE = 14, REFLEX = 14, MARK = 18, CHARGE = 24, SHOUT = 30;
    private static final ResourceLocation SOLID = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/particle/black_thunder_solid.png");
    private static final int CORE = 0xFF1B1030, RIM = BlackThunderTiger.RIM, HOT = 0xFFE9D4FF, GOLD = 0xFFFFC02E;
    private static final double SIMPLE_BEYOND_SQR = 48 * 48;
    private static final Vector3f UP = new Vector3f(0, 1, 0);
    /** Points of a standing body: right, up, forward (blocks). The lightning jumps between them. */
    private static final float[][] BODY = {{-0.4f, 1.45f, 0}, {0.4f, 1.45f, 0}, {-0.46f, 0.8f, 0.1f}, {0.46f, 0.8f, 0.1f}, {0, 1.2f, 0.24f}, {0, 1.25f, -0.24f}, {-0.2f, 0.75f, -0.2f}, {0.22f, 0.7f, 0.2f}, {-0.2f, 0.15f, 0.2f}, {0.2f, 0.15f, -0.2f}, {-0.3f, 1.95f, 0}, {0.3f, 1.95f, 0}};

    private final OrderMesh mesh = new OrderMesh();
    private final BlackThunderTiger tiger = new BlackThunderTiger(mesh);
    private final Vector3f[] glowA = new Vector3f[GLOWS / 2], glowB = new Vector3f[GLOWS / 2];
    private final float[] glowW = new float[GLOWS / 2], glowS = new float[GLOWS / 2];
    private int glows, full, frame;

    @Override public Set<VfxShape> shapes() {
        return EnumSet.of(VfxShape.BLACK_THUNDER_AURA, VfxShape.BLACK_THUNDER_BURST, VfxShape.BLACK_THUNDER_STEP, VfxShape.BLACK_THUNDER_FANG, VfxShape.BLACK_THUNDER_ARC,
                VfxShape.CAT_REFLEX, VfxShape.CAT_SHADOW_PROWL, VfxShape.CAT_PREDATOR_MARK, VfxShape.CAT_STORM_CHARGE, VfxShape.CAT_CELESTIAL_ROAR, VfxShape.CAT_SOVEREIGN_DOMAIN, VfxShape.CAT_SOVEREIGN_STRIKE, VfxShape.CAT_SWORD_BOND);
    }

    @Override public int hardVertexCap(VfxShape shape) { return ThunderFlow.takes(shape) ? FlowDraw.CAP : CAP; }
    @Override public int vertexBudget(VfxShape shape) { return hardVertexCap(shape); }
    @Override public int planCost(VfxInstance inst, double distance) { return ThunderFlow.takes(inst.shape) ? ThunderFlow.planCost(inst, distance) : super.planCost(inst, distance); }
    @Override public void onSpawn(VfxInstance inst) { ThunderFlow.spawn(inst); }
    @Override public int defaultColor(VfxShape shape) { return RIM; }
    /** The server lets these follow somebody for the new look; the older one stays where it began. */
    private static boolean still(VfxShape s) { return s == VfxShape.BLACK_THUNDER_BURST || s == VfxShape.BLACK_THUNDER_FANG || s == VfxShape.BLACK_THUNDER_ARC || s == VfxShape.CAT_SOVEREIGN_STRIKE || s == VfxShape.CAT_REFLEX || s == VfxShape.CAT_SHADOW_PROWL; }

    @Override
    public void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        if (ThunderFlow.render(inst, ctx, buf) || inst.shape == VfxShape.CAT_SWORD_BOND) return;      // the sword bond had no look before
        if ((inst.shape == VfxShape.CAT_SHADOW_PROWL || inst.shape == VfxShape.CAT_PREDATOR_MARK) && inst.payload.power() == 0) return;      // the older look has no first blow and no prey set free
        if ((inst.shape == VfxShape.CAT_STORM_CHARGE || inst.shape == VfxShape.CAT_CELESTIAL_ROAR) && inst.payload.power() < 0) return;      // nor charges that lash out, nor chains
        int now = System.identityHashCode(ctx);                             // one context per frame
        if (now != frame) { frame = now; full = 0; }
        float age = inst.ageTicks(ctx.partialTick), p = inst.power;
        Vector3f a = ctx.rel(still(inst.shape) ? inst.payload.from() : inst.from(ctx)), b = ctx.rel(still(inst.shape) ? inst.payload.to() : inst.to(ctx));
        long beat = inst.seed * 31 + (long) (age / 3);                     // a new path every three ticks: long enough to be seen
        glows = 0;
        mesh.begin(1f);
        if (a.lengthSquared() > SIMPLE_BEYOND_SQR && b.lengthSquared() > SIMPLE_BEYOND_SQR || ++full > FULL) {
            boolean still = a.distanceSquared(b) < 0.1f;
            bolt(a, still ? new Vector3f(a).add(0, 2, 0) : b, 0.07f, 0.3f, 3, beat, 1f);
        } else switch (inst.shape) {
            case BLACK_THUNDER_AURA -> aura(a, facing(inst, ctx, a, b), age, inst.duration, p, beat);
            case BLACK_THUNDER_BURST -> { if (age < BURST) burst(a, facing(inst, ctx, a, b), age, BURST, p, beat, inst.seed); }
            case BLACK_THUNDER_STEP -> { if (age < STEP) step(a, b, age, STEP, p, beat, inst.seed); }
            case BLACK_THUNDER_FANG -> { if (age < FANG) fang(a, b, age, FANG, p, beat, inst.seed); }
            case BLACK_THUNDER_ARC -> { float until = p > 1.5f ? 10 : 8; if (age < until) arc(a, b, age, until, p, beat, inst.seed); }
            case CAT_REFLEX -> { if (age < REFLEX) reflex(a, b, age, REFLEX, p, inst.seed); }
            case CAT_SHADOW_PROWL -> prowl(a, facing(inst, ctx, a, b), age, inst.duration, 1, inst.seed);      // its power is the seconds unseen
            case CAT_PREDATOR_MARK -> { if (age < MARK) mark(a, age, MARK, p); else inst.expire(); }        // the new look stays as long as the mark
            case CAT_STORM_CHARGE -> { if (age < CHARGE) charge(a, facing(inst, ctx, a, b), age, CHARGE, p, beat); else inst.expire(); }
            case CAT_CELESTIAL_ROAR -> { if (age < SHOUT) roar(a, facing(inst, ctx, a, b), age, SHOUT, p, inst.seed); }
            case CAT_SOVEREIGN_DOMAIN -> domain(a, age, inst.duration, p, beat);
            case CAT_SOVEREIGN_STRIKE -> { if (age < STRIKE) strike(a, age, STRIKE, p, beat, inst.seed); }
            default -> { }
        }
        mesh.draw(buf);
        for (int i = 0; i < glows; i++) glow(buf, glowA[i], glowB[i], glowW[i], glowS[i]);
    }

    // ------------------------------------------------------------------ the five effects

    /** While awakened: lightning jumps from point to point of the body and two whips of it stream out behind. Seen through your own eyes only what is below the chest is drawn. */
    private void aura(Vector3f feet, Vector3f dir, float age, float duration, float p, long beat) {
        float k = Math.min(ease(age / 4f), ease((duration - age) / 4f)), clock = age * Mth.TWO_PI / 20f;   // sent every 20 ticks: the whips swing on without a jump
        boolean own = inHead(feet);
        for (int i = 0; i < 7; i++) {
            float[] s = BODY[(int) (ElementFx.hash(beat, i, 1) * BODY.length) % BODY.length], e = BODY[(int) (ElementFx.hash(beat, i, 2) * BODY.length) % BODY.length];
            if (s == e || own && Math.max(s[1], e[1]) > 1.1f) continue;
            bolt(on(feet, dir, s, 1.12f), on(feet, dir, e, 1.12f), 0.026f * p * k, 0.4f, 2, beat + i, 0.6f);
        }
        if (own) {                                                            // so you see that you are awakened: thin arcs climb at both edges of the view
            for (int w = -1; w <= 1; w += 2)
                bolt(on(feet, dir, new float[]{w * 1.2f, 0.6f, 0.95f}, 1f), on(feet, dir, new float[]{w * (1.35f + 0.1f * off(beat, w, 9)), 1.2f, 1.05f}, 1f), 0.013f * p * k, 0.5f, 2, beat + 20 + w, 0.35f);
            return;
        }
        for (int w = -1; w <= 1; w += 2) {
            Vector3f last = on(feet, dir, new float[]{w * 0.12f, 0.95f, -0.2f}, 1f);
            for (int i = 1; i <= 6; i++) {
                float t = i / 6f, wave = Mth.sin(clock - i * 1.1f + w) * 0.24f * t;
                Vector3f next = on(feet, dir, new float[]{w * (0.12f + 0.75f * t) + wave, 0.95f + 1.25f * t * t + wave * 0.6f + ((i & 1) == 0 ? 0.1f : -0.06f), -0.2f - 1.15f * t}, 1f);
                rod(last, next, 0.075f * p * k * (1.1f - t), 0.8f);
                last = next;
            }
        }
        for (int i = 0; i < 6; i++) {                                         // sparks climbing off her
            float t = (age / 20f + ElementFx.hash(7, i, 3)) % 1f, ang = i * 2.4f;
            Vector3f c = new Vector3f(feet).add(Mth.cos(ang) * 0.65f, 0.2f + 2f * t, Mth.sin(ang) * 0.65f);
            mesh.cube(c, 0.05f * p * k * (1f - t), (i & 1) == 0 ? HOT : RIM);
        }
    }

    /** The awakening: the strike, the blast, then the tiger forms over her head, roars, turns and leaps away. */
    private void burst(Vector3f feet, Vector3f dir, float age, float duration, float p, long beat, long seed) {
        boolean own = inHead(feet);
        float grow = back(seg(age, 7, 13)), gone = seg(age, duration - 5, duration), leap = ease(seg(age, duration - 9, duration));
        if (grow > 0 && gone < 1) {
            float roar = ease(seg(age, 12, 15)) * (1 - ease(seg(age, duration - 8, duration - 5)));
            // over her head and a little ahead, never behind: your own third-person camera is there. It roars half turned to whoever watches, so everyone sees the face, then turns and leaps
            Vector3f at = new Vector3f(feet).add(0, ((own ? 1.2f : 2.1f) + 1.6f * Math.min(1, grow)) * p, 0).add(new Vector3f(dir).mul(((own ? 4.4f : 0.8f) + 5f * leap) * p));
            float turn = ease(seg(age, duration - 11, duration - 7));
            Vector3f cam = new Vector3f(-at.x, 0, -at.z).div(Math.max(0.1f, (float) Math.hypot(at.x, at.z)));
            Vector3f look = new Vector3f(-dir.z, 0, dir.x).add(cam.mul(0.55f)).normalize().lerp(dir, turn);
            if (look.lengthSquared() < 1e-3f) look.set(dir); else look.normalize();
            grow *= clear(at, 1.2f * p, 2.6f);
            tiger.draw(at, look, 0.145f * p * grow * (1 - gone), 6 + 50 * roar + 3 * roar * Mth.sin(age * 4f), 14 * roar - 10 * leap, age, seed, false);
            Vector3f mouth = new Vector3f(at).add(new Vector3f(look).mul(1.9f * p));
            glowAt(at, 3.2f * p * grow * (1 - gone), 0.35f);
            for (int i = 0; i < 2; i++) {
                float t = seg(age, 14 + i * 4, 21 + i * 4);
                if (t > 0 && t < 1) mesh.ring(new Vector3f(mouth).add(new Vector3f(look).mul(2f * t)), look, (0.4f + 1.7f * t) * p, 0.09f * (1 - t) * clear(mouth, 1.5f, 1.5f), HOT, 14);
            }
        }
        float strike = 1 - ease(seg(age, 6, 10));
        if (strike > 0 && !own) {
            float down = seg(age, 0, 1.5f);
            Vector3f sky = new Vector3f(feet).add(0.8f, 11, -0.6f), end = new Vector3f(sky).lerp(feet, down);
            bolt(sky, end, 0.24f * p * strike, 0.55f, 3, beat, 1f);
            for (int i = 0; i < 2; i++) bolt(new Vector3f(sky).add(i * 2 - 1.8f, 0, i), end, 0.07f * p * strike, 0.9f, 3, beat + 5 + i, 0.5f);
        }
        float out = ease(seg(age, 1.5f, 4)) * (1 - ease(seg(age, 7, 11)));
        if (out > 0) for (int i = 0; i < 7; i++) {                              // it splits on the ground and throws bolts up and out
            float ang = Mth.TWO_PI * (i + 0.6f * ElementFx.hash(seed, i, 4)) / 7f, far = (1.6f + 1.1f * ElementFx.hash(seed, i, 5)) * p * out;
            bolt(new Vector3f(feet).add(Mth.cos(ang) * 0.3f, 0.15f, Mth.sin(ang) * 0.3f), new Vector3f(feet).add(Mth.cos(ang) * far, (0.5f + 1.3f * ElementFx.hash(seed, i, 6)) * out * p, Mth.sin(ang) * far), 0.085f * p * out, 0.45f, 1, beat + 20 + i, 0.6f);
        }
        float ball = seg(age, 1.5f, 7);
        if (ball > 0 && ball < 1 && !own) mesh.ball(new Vector3f(feet).add(0, 0.9f, 0), 2.4f * p * ease(ball), RIM, 0.05f * (1 - ball), 0.75f * (1 - ball), 3, 12);
        for (int i = 0; i < 2; i++) {
            float t = seg(age, 2 + i * 2, 11 + i * 2);
            if (t > 0 && t < 1) mesh.ring(new Vector3f(feet).add(0, 0.35f + 0.8f * i, 0), UP, (0.5f + (4.2f - i) * ease(t)) * p, 0.13f * (1 - t), i == 0 ? RIM : HOT, 18);
        }
        blocks(new Vector3f(feet).add(0, 0.2f, 0), seg(age, 2, 16), 14, 3.2f * p, 0.13f * p, seed);
        glowAt(new Vector3f(feet).add(0, 0.9f, 0), 2.6f * p, 0.8f * strike);
    }

    /** Blackbolt Step: she becomes one hard-cornered bolt; its tail runs after its head, rings of air stay where she broke through. */
    private void step(Vector3f a, Vector3f b, float age, float duration, float p, long beat, long seed) {
        Vector3f way = new Vector3f(b).sub(a);
        float len = way.length();
        if (len < 0.2f) return;
        way.div(len);
        Vector3f side = new Vector3f(way).cross(Math.abs(way.y) > 0.95f ? new Vector3f(1, 0, 0) : UP).normalize(), up = new Vector3f(side).cross(way);
        float head = seg(age, 0, 2.5f), tail = ease(seg(age, 3.5f, duration - 1));
        for (int line = 0; line < 3; line++) {
            int n = line == 0 ? 6 : 7;
            float wide = line == 0 ? 0.42f : 0.62f, half = (line == 0 ? 0.14f : 0.045f) * p;
            Vector3f last = null;
            for (int i = 0; i <= n; i++) {
                float t = i / (float) n, on = i == 0 || i == n ? 0 : 1;
                float sx = ((i & 1) == 0 ? -1 : 1) * wide * on * (0.6f + 0.6f * ElementFx.hash(seed + line, i, 1)), sy = (line == 0 ? 0.1f : line == 1 ? 0.5f : -0.35f) * on + ((i + line & 2) == 0 ? -0.34f : 0.34f) * on * (0.6f + 0.6f * ElementFx.hash(seed + line, i, 2));
                Vector3f q = new Vector3f(a).lerp(b, t).add(new Vector3f(side).mul(sx)).add(new Vector3f(up).mul(sy));
                if (last != null) {
                    float t0 = (i - 1) / (float) n, from = Math.max(t0, tail), to = Math.min(t, head);
                    if (to > from) rod(new Vector3f(last).lerp(q, (from - t0) * n), new Vector3f(last).lerp(q, (to - t0) * n), half * (1 - 0.5f * tail), line == 0 ? 1f : 0.4f);
                }
                last = q;
            }
        }
        for (int i = 0; i < 3; i++) {
            float t = seg(age, 0.6f + i * 0.8f, 6.6f + i * 0.8f);
            Vector3f c = new Vector3f(a).lerp(b, 0.2f + 0.3f * i);
            if (t > 0 && t < 1 && c.lengthSquared() > 4f) mesh.ring(c, way, (0.35f + 0.9f * ease(t)) * p, 0.07f * (1 - t), i == 1 ? HOT : RIM, 12);
        }
        blocks(a, seg(age, 0, 9), 6, 1.2f, 0.09f * p, seed + 3);
        float land = seg(age, 2.5f, duration);
        if (land > 0) {
            float pop = ease(seg(age, 2.5f, 4)) * (1 - ease(seg(age, 6, 9)));
            if (pop > 0 && b.length() > 1.5f) for (int i = 0; i < 5; i++) {
                float ang = Mth.TWO_PI * i / 5f + seed % 7;
                bolt(b, new Vector3f(b).add(new Vector3f(side).mul(Mth.cos(ang) * 1.2f * pop)).add(new Vector3f(up).mul(Mth.sin(ang) * 1.0f * pop)).add(new Vector3f(way).mul(0.5f * pop)), 0.05f * p * pop, 0.4f, 1, beat + i, 0.5f);
            }
            blocks(b, land, 8, 1.7f, 0.1f * p, seed + 9);
            glowAt(b, 1.4f * p, 0.7f * (1 - land));
        }
    }

    /** Thunder Fang: the tiger's head comes in from the side, mouth wide, bites shut on the target, tears once and bursts. */
    private void fang(Vector3f from, Vector3f at, float age, float duration, float p, long beat, long seed) {
        Vector3f view = new Vector3f(at).sub(from);
        view.y = 0;
        if (view.lengthSquared() < 1e-4f) view.set(0, 0, 1);
        view.normalize();
        Vector3f side = new Vector3f(-view.z, 0, view.x);
        float shut = seg(age, 4, 5.4f), gone = ease(seg(age, duration - 6, duration)), come = 1 - (1 - seg(age, 0, 4)) * (1 - seg(age, 0, 4));
        float tear = shut >= 1 ? Mth.sin((age - 5.4f) * 1.5f) * 0.28f * (1 - seg(age, 6, 11)) : 0;
        Vector3f head = new Vector3f(side).mul(-0.88f).add(new Vector3f(view).mul(-0.48f + tear)).normalize();
        Vector3f bite = new Vector3f(at).sub(new Vector3f(head).mul(3.2f * p * (1 - come))).add(0, 0.5f * (1 - come), 0);
        tiger.draw(bite, head, 0.125f * p * back(seg(age, 0, 2.5f)) * (1 - gone), Mth.lerp(shut * shut, 62, 7), Mth.lerp(shut, 20, 2) + 8 * tear, age, seed, true);
        glowAt(new Vector3f(bite).sub(new Vector3f(head).mul(1.2f * p)), 2.1f * p * (1 - gone), 0.4f);
        for (int i = 0; i < 2; i++) if (come < 1) bolt(new Vector3f(bite).sub(new Vector3f(head).mul(1.8f * p)), new Vector3f(at).sub(new Vector3f(head).mul(3.6f * p)).add(0, i - 0.2f, 0), 0.07f * p, 0.4f, 2, beat + i, 0.5f);
        float hit = seg(age, 5.2f, 12);
        if (hit <= 0) return;
        float pop = ease(seg(age, 5.2f, 6.5f)) * (1 - ease(seg(age, 8, 11)));
        if (pop > 0) for (int i = 0; i < 7; i++) {
            float ang = Mth.TWO_PI * (i + 0.5f * ElementFx.hash(seed, i, 7)) / 7f, far = (1.3f + 0.7f * ElementFx.hash(seed, i, 8)) * p * pop;
            Vector3f way = new Vector3f(side).mul(Mth.cos(ang)).add(0, Mth.sin(ang), 0).add(new Vector3f(view).mul(-0.35f));
            bolt(new Vector3f(at).add(new Vector3f(way).mul(0.4f * p)), new Vector3f(at).add(way.mul(far)), 0.06f * p * pop, 0.4f, 1, beat + 9 + i, 0.6f);
        }
        if (hit < 1) mesh.ring(at, view, (0.5f + 1.7f * ease(hit)) * p, 0.12f * (1 - hit), HOT, 16);
        blocks(at, seg(age, 5.2f, duration), 12, 2.1f * p, 0.11f * p, seed);
        glowAt(at, 1.6f * p, 1 - hit);
    }

    /** The lightning of an awakened blow jumps to the next foe. */
    private void arc(Vector3f a, Vector3f b, float age, float duration, float p, long beat, long seed) {
        float k = 1 - ease(seg(age, duration - 4, duration)), head = seg(age, 0, 1.5f), hit = seg(age, 1.5f, duration);
        Vector3f end = new Vector3f(a).lerp(b, head);
        bolt(a, end, 0.085f * p * k, 0.4f, 3, beat, 0.9f);
        bolt(a, end, 0.03f * p * k, 0.7f, 3, beat + 5, 0.3f);
        blocks(b, hit, 7, 1.1f, 0.08f * p, seed);
        if (hit > 0 && hit < 1) mesh.ring(b, new Vector3f(b).sub(a).add(0, 0.01f, 0), 0.3f + 0.8f * ease(hit), 0.07f * (1 - hit), HOT, 12);
    }

    // ------------------------------------------------------------------ the race skills

    /** Cat Reflex: the blow goes through a shadow of her, which is thrown back, cut in two and breaks apart. */
    private void reflex(Vector3f feet, Vector3f foe, float age, float duration, float p, long seed) {
        Vector3f away = new Vector3f(feet).sub(foe);
        away.y = 0;
        if (away.lengthSquared() < 1e-4f) away.set(0, 0, 1);
        away.normalize();
        Vector3f side = new Vector3f(-away.z, 0, away.x).mul((seed & 1) == 0 ? 1 : -1), at = new Vector3f(feet).add(new Vector3f(side).mul(1.05f * ease(age / 4f) * p)).add(new Vector3f(away).mul(inHead(feet) ? -1.5f : -0.35f));   // in your own eyes it stands between you and the foe
        float k = ease(age / 2f) * (1 - ease(seg(age, 6, duration - 2))) * clear(new Vector3f(at).add(0, 1.1f, 0), 0.7f, 0.8f), cut = 0.3f * ease(seg(age, 3, 8));
        if (k > 0.03f) {
            Vector3f top = new Vector3f(side).mul(cut), low = new Vector3f(side).mul(-cut);
            part(new Vector3f(at).add(top).add(0, 1.62f, 0), side, away, 0.23f * k, 0.23f * k, 0.23f * k);
            for (int w = -1; w <= 1; w += 2) {
                part(new Vector3f(at).add(top).add(new Vector3f(side).mul(0.14f * w)).add(0, 1.93f, 0), side, away, 0.07f * k, 0.1f * k, 0.04f * k);
                part(new Vector3f(at).add(top).add(new Vector3f(side).mul(0.36f * w)).add(0, 1.1f, 0), side, away, 0.09f * k, 0.32f * k, 0.1f * k);
                part(new Vector3f(at).add(low).add(new Vector3f(side).mul(0.12f * w)).add(0, 0.35f, 0), side, away, 0.1f * k, 0.33f * k, 0.1f * k);
            }
            part(new Vector3f(at).add(top).add(0, 1.08f, 0), side, away, 0.23f * k, 0.3f * k, 0.12f * k);
        }
        float line = seg(age, 1.5f, 4), fade = 1 - ease(seg(age, 5, 9));
        if (line > 0 && fade > 0) {                                           // the cut that missed
            Vector3f l = new Vector3f(at).add(new Vector3f(side).mul(-1f)).add(0, 0.55f, 0), q = new Vector3f(at).add(side.mul(1f, new Vector3f())).add(0, 1.15f, 0);
            taper(l, new Vector3f(l).lerp(q, line), 0.045f * p * fade, HOT);
        }
        blocks(new Vector3f(at).add(0, 0.9f, 0), seg(age, 5, duration), 9, 1.1f * p, 0.09f * p, seed);
    }

    /** Shadow Prowl: claws of shadow rise round her, close over her head and sink; two gold eyes stay a moment longer and shut. */
    private void prowl(Vector3f feet, Vector3f dir, float age, float duration, float p, long seed) {
        float up = ease(seg(age, 0, 7)), down = ease(seg(age, 10, 17)), h = up * (1 - down);
        if (h > 0.02f) for (int i = 0; i < 9; i++) {
            float ang = Mth.TWO_PI * i / 9f + 0.4f * ElementFx.hash(seed, i, 1), tall = (1.9f + 0.6f * ElementFx.hash(seed, i, 2)) * h * p;
            Vector3f last = null;
            for (int j = 0; j <= 4; j++) {
                float t = j / 4f, r = (0.95f - 0.15f * up) * (1 - 0.85f * t * t * up) * p, turn = ang + 0.5f * t * up;
                Vector3f q = new Vector3f(feet).add(Mth.cos(turn) * r, tall * t + 0.03f, Mth.sin(turn) * r);
                if (last != null) rod(last, q, 0.15f * p * (1.08f - t) * Math.min(1, h * 1.6f), 0.25f);
                last = q;
            }
        }
        float pool = ease(seg(age, 0, 4)) * (1 - ease(seg(age, 15, duration - 1)));
        for (int i = 0; i < 2; i++) if (pool > 0.02f && !inHead(feet)) mesh.ring(new Vector3f(feet).add(0, 0.05f, 0), UP, (1.3f - 0.45f * i) * pool * p, 0.07f * pool, i == 0 ? RIM : CORE, 18);
        float open = ease(seg(age, 8, 11)) * (1 - ease(seg(age, duration - 5, duration - 1)));
        if (open > 0.02f && !inHead(feet)) {
            Vector3f side = new Vector3f(-dir.z, 0, dir.x);
            int back = dir.dot(feet) > 0 ? -1 : 1;                              // on the side you look from, or you would never see your own
            for (int w = -1; w <= 1; w += 2) {
                Vector3f c = new Vector3f(feet).add(new Vector3f(side).mul(0.17f * w)).add(new Vector3f(dir).mul(0.4f * back)).add(0, 1.6f, 0);
                Vector3f x = new Vector3f(side).mul(0.1f).add(0, 0.045f * w, 0), y = new Vector3f(0, 0.065f * open, 0), z = new Vector3f(dir).mul(0.02f);
                mesh.box(c, x, y, z, GOLD);
                mesh.box(new Vector3f(c).add(new Vector3f(dir).mul(0.012f * back)), new Vector3f(side).mul(0.018f), new Vector3f(y).mul(1.02f), z, CORE);
            }
        }
        blocks(new Vector3f(feet).add(0, 0.2f, 0), seg(age, 9, duration), 8, 1.4f * p, 0.09f * p, seed);
    }

    /** Predator Mark: one more claw slash across the foe for every hit in a row; the newest is torn open, the fifth closes a ring round them. */
    private void mark(Vector3f feet, float age, float duration, float p) {
        int n = Mth.clamp((int) p, 1, 5);
        float tall = Math.max(0.6f, (p - (int) p) * 10), size = Mth.clamp(tall / 1.9f, 0.6f, 2.6f), k = 1 - ease(seg(age, duration - 6, duration));
        Vector3f mid = new Vector3f(feet).add(0, tall * 0.58f, 0), to = new Vector3f(mid).negate();
        to.y *= 0.4f;
        if (to.lengthSquared() < 1e-4f) return;
        to.normalize();
        mid.add(new Vector3f(to).mul(0.5f * size));
        Vector3f side = sideways(to, UP), up = new Vector3f(side).cross(to).normalize();
        if (up.y < 0) up.negate();
        for (int i = 0; i < n; i++) {
            float x = (i - (n - 1) / 2f) * 0.24f * size, cut = i == n - 1 ? ease(age / 3f) : 1, pop = i == n - 1 ? 1 + 0.9f * (1 - ease(age / 6f)) : 1, len = (0.62f - 0.06f * Math.abs(i - (n - 1) / 2f)) * size;
            claw(new Vector3f(mid).add(new Vector3f(side).mul(x + 0.26f * size)).add(new Vector3f(up).mul(len)), new Vector3f(mid).add(new Vector3f(side).mul(x - 0.26f * size)).add(new Vector3f(up).mul(-len)),
                    side, to, 0.1f * size * k * pop, cut, i == n - 1 ? HOT : RIM);
        }
        float shut = (0.95f + 0.7f * (1 - ease(age / 5f))) * size;
        if (n == 5) for (int i = 0; i < 4; i++) {                             // full: four gold fangs close on the prey
            float ang = Mth.HALF_PI * i + Mth.PI / 4;
            Vector3f d = new Vector3f(side).mul(Mth.cos(ang)).add(new Vector3f(up).mul(Mth.sin(ang)));
            spike(new Vector3f(mid).add(new Vector3f(d).mul(shut)), new Vector3f(mid).add(new Vector3f(d).mul(shut - 0.42f * size)), 0.09f * size * k, GOLD, HOT);
        }
    }

    /** Storm Charge: each held charge is a turning block of thunder that circles her hips; bolts jump between them. In your own eyes they float at the bottom of the view, so you can count them. */
    private void charge(Vector3f feet, Vector3f dir, float age, float duration, float p, long beat) {
        int n = Mth.clamp(Math.round(p), 1, 9);
        float k = Math.min(ease(age / 4f), ease((duration - age) / 4f)), clock = age * Mth.TWO_PI / 20f;
        boolean own = inHead(feet);
        Vector3f first = null, last = null;
        for (int i = 0; i < n; i++) {
            float ang = Mth.TWO_PI * i / n + 0.55f * Mth.sin(clock), bob = 0.07f * Mth.sin(clock + i * 2);   // it swings and comes back in 20 ticks, so the next packet goes on without a jump
            Vector3f c = own ? on(feet, dir, new float[]{(i - (n - 1) / 2f) * 0.3f, 1.0f + bob * 0.5f, 1.05f}, 1f) : new Vector3f(feet).add(Mth.cos(ang) * 0.85f, 0.95f + bob, Mth.sin(ang) * 0.85f);
            float h = (own ? 0.045f : 0.11f) * k, turn = clock + i;
            Vector3f x = new Vector3f(Mth.cos(turn), 0.5f, Mth.sin(turn)).normalize(), y = new Vector3f(x).cross(0.3f, 0, 1).normalize(), z = new Vector3f(x).cross(y);
            x.mul(h); y.mul(h); z.mul(h);
            if (h > 0.004f) { mesh.rim(c, x, y, z, h * 0.3f, RIM); mesh.box(c, x, y, z, CORE); mesh.box(c, new Vector3f(x).mul(1.12f), new Vector3f(y).mul(0.35f), new Vector3f(z).mul(0.35f), HOT); }
            glowAt(c, h * 4, 0.6f);
            if (!own && last != null) bolt(last, c, 0.02f * k, 0.5f, 2, beat + i, 0.5f);
            if (first == null) first = c;
            last = c;
        }
        if (!own && n > 2) bolt(last, first, 0.02f * k, 0.5f, 2, beat + 9, 0.5f);
    }

    /** Celestial Roar: the tiger stands over her and roars; the sound runs out as broken rings to the edge of its reach and cracks the ground. */
    private void roar(Vector3f feet, Vector3f dir, float age, float duration, float p, long seed) {
        boolean own = inHead(feet);
        float grow = back(seg(age, 0, 5)), gone = ease(seg(age, duration - 6, duration)), open = ease(seg(age, 5, 8)) * (1 - ease(seg(age, duration - 9, duration - 5)));
        Vector3f at = new Vector3f(feet).add(0, own ? 2.7f : 3.3f, 0).add(new Vector3f(dir).mul(own ? 4.2f : 0.6f));
        Vector3f cam = new Vector3f(-at.x, 0, -at.z).div(Math.max(0.1f, (float) Math.hypot(at.x, at.z))), look = new Vector3f(-dir.z, 0, dir.x).mul(own ? 0.35f : 1).add(cam.mul(own ? 1 : 0.7f)).normalize();
        tiger.draw(at, look, 0.13f * grow * (1 - gone) * clear(at, 1.2f, 2.4f), 8 + 52 * open + 4 * open * Mth.sin(age * 5f), 18 * open, age, seed, false);
        glowAt(at, 2.6f * grow * (1 - gone), 0.4f);
        for (int i = 0; i < 3; i++) {
            float t = seg(age, 7 + i * 4, 18 + i * 4);
            if (t <= 0 || t >= 1) continue;
            float r = (0.8f + 7.2f * (1 - (1 - t) * (1 - t))) * p, thick = (0.12f + 0.3f * t) * (1 - t * t);
            for (int j = 0; j < 5; j++) {                                    // the shout: sharp crescents running outward
                float mid = Mth.TWO_PI * (j + 0.37f * i) / 5f, a0 = mid - 0.42f, a1 = mid + 0.42f, y = 0.25f + 0.3f * i + 0.35f * Mth.sin(t * 3.1f);
                claw(new Vector3f(feet).add(Mth.cos(a0) * r, y, Mth.sin(a0) * r), new Vector3f(feet).add(Mth.cos(a1) * r, y, Mth.sin(a1) * r), new Vector3f(Mth.cos(mid), 0, Mth.sin(mid)), UP, thick, 1, i == 1 ? HOT : RIM);
            }
        }
        float crack = ease(seg(age, 7, 13)), heal = 1 - ease(seg(age, duration - 7, duration - 1));
        if (crack > 0 && heal > 0) for (int i = 0; i < 7; i++) {
            float ang = Mth.TWO_PI * (i + 0.5f * ElementFx.hash(seed, i, 3)) / 7f, far = (3.5f + 3f * ElementFx.hash(seed, i, 4)) * p * crack;
            Vector3f last = new Vector3f(feet).add(Mth.cos(ang) * 0.7f, 0.04f, Mth.sin(ang) * 0.7f);
            for (int j = 1; j <= 3; j++) {
                float bend = ang + 0.16f * off(seed + i, j, 6), d = 0.7f + (far - 0.7f) * j / 3f;
                Vector3f next = new Vector3f(feet).add(Mth.cos(bend) * d, 0.04f, Mth.sin(bend) * d);
                piece(last, next, 0.06f * heal * (1.25f - j / 3f), RIM);
                last = next;
            }
        }
        blocks(new Vector3f(feet).add(0, 0.1f, 0), seg(age, 7, 22), 12, 4f * p, 0.13f, seed);
    }

    /** Thunder Domain: a broken ring of black thunder on the ground at the edge of her reach, crowned with eight spikes that breathe. */
    private void domain(Vector3f feet, float age, float duration, float p, long beat) {
        float k = Math.min(ease(age / 4f), ease((duration - age) / 4f)), clock = age * Mth.TWO_PI / 20f, r = 10 * p;
        for (int i = 0; i < 8; i++) {
            float ang = Mth.TWO_PI * i / 8f, tall = (1.7f + 0.3f * Mth.sin(clock + i * Mth.PI / 2)) * k;
            Vector3f foot = new Vector3f(feet).add(Mth.cos(ang) * r, 0.02f, Mth.sin(ang) * r), tip = new Vector3f(feet).add(Mth.cos(ang) * (r - 0.35f), tall, Mth.sin(ang) * (r - 0.35f));
            spike(foot, tip, 0.24f * k, CORE, RIM);
            for (int w = -1; w <= 1; w += 2) {                               // two small ones lean out at its foot
                Vector3f o = new Vector3f(-Mth.sin(ang), 0, Mth.cos(ang)).mul(0.3f * w);
                spike(new Vector3f(foot).add(o), new Vector3f(foot).add(new Vector3f(o).mul(2.1f)).add(0, tall * 0.42f, 0), 0.12f * k, CORE, RIM);
            }
            light(foot, tip, 0.7f * k, 0.35f);
            Vector3f last = null;
            for (int j = 0; j <= 3; j++) {                                   // a jagged line to the next spike, open in the middle
                float a = ang + Mth.TWO_PI / 8f * (0.08f + 0.84f * j / 3f), q = r + 0.22f * ((j & 1) == 0 ? 1 : -1);
                Vector3f next = new Vector3f(feet).add(Mth.cos(a) * q, 0.05f, Mth.sin(a) * q);
                if (last != null && j != 2) piece(last, next, 0.055f * k, RIM);
                last = next;
            }
        }
        int hot = (int) Math.floorMod(beat, 8L);
        float a0 = Mth.TWO_PI * hot / 8f, a1 = a0 + Mth.TWO_PI / 8f;
        bolt(new Vector3f(feet).add(Mth.cos(a0) * r, 0.7f, Mth.sin(a0) * r), new Vector3f(feet).add(Mth.cos(a1) * r, 0.7f, Mth.sin(a1) * r), 0.04f * k, 0.4f, 3, beat, 0.8f);
    }

    /** One strike of the domain: a thick bolt out of the sky, split on the ground. */
    private void strike(Vector3f feet, float age, float duration, float p, long beat, long seed) {
        float down = seg(age, 0, 1.5f), k = 1 - ease(seg(age, 5, 9));
        Vector3f sky = new Vector3f(feet).add(1.2f * off(seed, 1, 1), 9, 1.2f * off(seed, 1, 2)), end = new Vector3f(sky).lerp(feet, down);
        if (k > 0) {
            bolt(sky, end, 0.16f * p * k, 0.5f, 3, beat, 1f);
            bolt(new Vector3f(sky).add(0.6f, 0, 0.3f), end, 0.045f * p * k, 0.8f, 3, beat + 3, 0.4f);
        }
        float out = ease(seg(age, 1.5f, 3.5f)) * k;
        if (out > 0.02f) for (int i = 0; i < 5; i++) {
            float ang = Mth.TWO_PI * (i + 0.6f * ElementFx.hash(seed, i, 4)) / 5f, far = (0.9f + 0.6f * ElementFx.hash(seed, i, 5)) * p * out;
            bolt(new Vector3f(feet).add(0, 0.1f, 0), new Vector3f(feet).add(Mth.cos(ang) * far, 0.3f + 0.5f * out, Mth.sin(ang) * far), 0.05f * p * out, 0.45f, 1, beat + 20 + i, 0.5f);
        }
        float t = seg(age, 1.5f, duration - 2);
        if (t > 0 && t < 1) mesh.ring(new Vector3f(feet).add(0, 0.12f, 0), UP, (0.3f + 1.3f * ease(t)) * p, 0.1f * (1 - t), HOT, 14);
        blocks(new Vector3f(feet).add(0, 0.15f, 0), seg(age, 1.5f, duration), 8, 1.4f * p, 0.09f * p, seed);
        glowAt(new Vector3f(feet).add(0, 0.8f, 0), 1.6f * p, 0.8f * k);
    }

    // ------------------------------------------------------------------ pieces

    /** A body part of the shadow: a dark block with a violet edge, turned along {@code side}. */
    private void part(Vector3f c, Vector3f side, Vector3f away, float x, float y, float z) {
        Vector3f ax = new Vector3f(side).normalize().mul(x), ay = new Vector3f(0, y, 0), az = new Vector3f(away).normalize().mul(z);
        mesh.rim(c, ax, ay, az, 0.022f, RIM);
        mesh.box(c, ax, ay, az, CORE);
    }

    /** A plain bar without the glow, thinner near the camera like {@link #rod}. */
    private void piece(Vector3f a, Vector3f b, float half, int argb) {
        half *= clear(new Vector3f(a).add(b).mul(0.5f), 0.4f, 1.6f);
        if (half <= 0.004f) return;
        if (argb == CORE) mesh.rimmedBar(a, b, half, Math.max(0.012f, half * 0.3f), CORE, RIM); else mesh.bar(a, b, half, argb);
    }

    /** A claw mark: a bent blade of light, wide in the middle and sharp at both ends, black inside; drawn up to {@code cut} of its length. */
    private void claw(Vector3f a, Vector3f b, Vector3f side, Vector3f to, float half, float cut, int edge) {
        if (half <= 0.004f) return;
        Vector3f deep = new Vector3f(to).mul(-1f).add(a);
        int n = 7;
        for (int pass = 0; pass < 2; pass++) {
            Vector3f l0 = null, l1 = null;
            mesh.bright(pass == 0);
            for (int i = 0; i <= n; i++) {
                float t = cut * i / n, w = half * (pass == 0 ? 1.35f : 0.75f) * (float) Math.pow(Math.max(0, Mth.sin(Mth.PI * i / n)), 0.7);
                Vector3f c = new Vector3f(a).lerp(b, t).add(new Vector3f(side).mul(1.6f * half * Mth.sin(Mth.PI * t))).add(new Vector3f(to).mul(pass * 0.04f));
                Vector3f q0 = new Vector3f(c).add(new Vector3f(side).mul(-w)), q1 = new Vector3f(c).add(new Vector3f(side).mul(w));
                if (l0 != null) mesh.face(l0, l1, q1, q0, deep, pass == 0 ? edge : CORE, false);
                l0 = q0;
                l1 = q1;
            }
        }
        mesh.bright(false);
        light(a, new Vector3f(a).lerp(b, cut), half * 2.2f, 0.22f);
    }

    /** A four-sided thorn with a glowing edge. */
    private void spike(Vector3f foot, Vector3f tip, float half, int argb, int edge) {
        half *= clear(foot, 0.4f, 1.6f);
        Vector3f way = new Vector3f(tip).sub(foot);
        if (half <= 0.004f || way.lengthSquared() < 1e-4f) return;
        way.normalize();
        Vector3f x = sideways(way, Math.abs(way.y) > 0.9f ? new Vector3f(1, 0, 0) : UP), y = new Vector3f(way).cross(x), mid = new Vector3f(foot).lerp(tip, 0.3f);
        for (int pass = 0; pass < 2; pass++) {
            float h = half + (pass == 0 ? 0.035f : 0);
            Vector3f t = new Vector3f(tip).add(new Vector3f(way).mul(pass == 0 ? 0.1f : 0));
            Vector3f[] q = new Vector3f[4];
            for (int i = 0; i < 4; i++) q[i] = new Vector3f(foot).add(new Vector3f(x).mul(i == 0 || i == 3 ? h : -h)).add(new Vector3f(y).mul(i < 2 ? h : -h));
            for (int i = 0; i < 4; i++) mesh.face(q[i], q[(i + 1) & 3], t, t, mid, pass == 0 ? edge : argb, pass == 0);
        }
    }

    /** A cut: thick in the middle, a point at both ends. */
    private void taper(Vector3f a, Vector3f b, float half, int edge) {
        for (int i = 0; i < 4; i++) {
            float w = half * (i == 0 || i == 3 ? 0.55f : 1f) * clear(a, 0.4f, 1.2f);
            Vector3f q = new Vector3f(a).lerp(b, i / 4f), e = new Vector3f(a).lerp(b, (i + 1) / 4f);
            if (w <= 0.004f || q.distanceSquared(e) < 1e-5f) continue;
            mesh.rimmedBar(q, e, w, Math.max(0.014f, w * 0.45f), CORE, edge);
            light(q, e, w * 4 + 0.06f, 0.5f);
        }
    }

    /** A hard-cornered bolt: the line is halved {@code splits} times and every corner pushed out, less each time; it gets thinner towards its end. */
    private void bolt(Vector3f from, Vector3f to, float half, float jag, int splits, long seed, float glow) {
        float len = from.distance(to);
        if (len < 0.05f || half <= 0.002f) return;
        int n = 1 << splits;
        Vector3f[] pts = new Vector3f[n + 1];
        pts[0] = from;
        pts[n] = to;
        float push = jag * Math.min(1.8f, len * 0.4f);
        for (int gap = n; gap > 1; gap /= 2, push *= 0.6f) for (int i = 0; i + gap <= n; i += gap) {
            int m = i + gap / 2;
            pts[m] = new Vector3f(pts[i]).add(pts[i + gap]).mul(0.5f).add(off(seed, m, gap) * push, off(seed, m, gap + 1) * push, off(seed, m, gap + 2) * push);
        }
        for (int i = 0; i < n; i++) rod(pts[i], pts[i + 1], half * (1 - 0.55f * i / n), glow);
    }

    /** From -1 to 1, never near 0, so a corner is always a corner. */
    private static float off(long seed, int i, int salt) { float h = ElementFx.hash(seed, i, salt) * 2 - 1; return Math.signum(h) * (0.35f + 0.65f * Math.abs(h)); }

    private void rod(Vector3f a, Vector3f b, float half, float glow) {
        Vector3f near = new Vector3f(b).sub(a);                            // the point of the bar closest to the camera (the origin)
        near.mul(Mth.clamp(-near.dot(a) / Math.max(1e-6f, near.lengthSquared()), 0f, 1f)).add(a);
        half *= clear(near, 0.35f, 1.6f);
        if (half <= 0.002f) return;
        mesh.rimmedBar(a, b, half, Math.max(0.012f, half * 0.38f), CORE, RIM);
        light(a, b, half * 5f + 0.08f, 0.5f * glow);
    }

    /** 0 when the camera is within {@code r} of a piece, 1 from {@code r + over} on: nothing of the effect may cover the screen. */
    private static float clear(Vector3f c, float r, float over) { return Mth.clamp((c.length() - r) / over, 0f, 1f); }

    /** Broken blocks thrown out of a point; they turn, fall and shrink. */
    private void blocks(Vector3f c, float t, int n, float far, float half, long seed) {
        if (t <= 0 || t >= 1) return;
        float k = 1 - (1 - t) * (1 - t);
        for (int i = 0; i < n; i++) {
            float ang = i * 2.4f + ElementFx.hash(seed, i, 11), up = 0.25f + ElementFx.hash(seed, i, 12), d = far * (0.45f + 0.55f * ElementFx.hash(seed, i, 13)) * k, h = half * (0.6f + 0.6f * ElementFx.hash(seed, i, 14)) * (1 - t * t), turn = ang + t * 5;
            Vector3f at = new Vector3f(c).add(Mth.cos(ang) * d, up * far * 0.55f * k - 1.2f * t * t, Mth.sin(ang) * d);
            Vector3f x = new Vector3f(Mth.cos(turn), Mth.sin(turn) * 0.6f, Mth.sin(turn) * 0.8f).normalize(), y = new Vector3f(x).cross(0, 0, 1).normalize(), z = new Vector3f(x).cross(y);
            h *= clear(at, 0.4f, 1.6f);
            if (h <= 0.002f) continue;
            x.mul(h); y.mul(h); z.mul(h);
            if (i % 3 == 0) mesh.box(at, x, y, z, i % 2 == 0 ? HOT : RIM);
            else { mesh.rim(at, x, y, z, 0.022f, RIM); mesh.box(at, x, y, z, CORE); }
        }
    }

    // ------------------------------------------------------------------ light

    private void light(Vector3f a, Vector3f b, float wide, float strength) {
        if (glows >= glowA.length || strength <= 0.02f) return;
        glowA[glows] = a; glowB[glows] = b; glowW[glows] = wide; glowS[glows++] = Math.min(1, strength);
    }

    /** A round glow: two crossed short strips would show their ends, so this is one fan (b = null). */
    private void glowAt(Vector3f c, float r, float strength) { light(c, null, r, strength); }

    private static void glow(VfxVertexBuffer buf, Vector3f a, Vector3f b, float wide, float strength) {
        int in = VfxVertexBuffer.withAlpha(RIM, 0.55f * strength), out = VfxVertexBuffer.withAlpha(RIM, 0f);
        if (b == null) {
            Vector3f n = new Vector3f(a);
            if (n.lengthSquared() < wide * wide) return;                       // you stand in it: it would only wash out the picture
            Vector3f x = sideways(n, UP), y = new Vector3f(n).cross(x).normalize();
            for (int i = 0; i < 10; i++) {
                float p = Mth.TWO_PI * i / 10f, q = Mth.TWO_PI * (i + 1) / 10f;
                buf.quad(SOLID, VfxBlend.ADD, a, a, spot(a, x, y, q, wide), spot(a, x, y, p, wide), 0, 0, 1, 1, in, out);
            }
            return;
        }
        Vector3f s = sideways(new Vector3f(a).add(b), new Vector3f(b).sub(a)).mul(wide);
        buf.quad(SOLID, VfxBlend.ADD, a, b, new Vector3f(b).add(s), new Vector3f(a).add(s), 0, 0, 1, 1, in, out);
        buf.quad(SOLID, VfxBlend.ADD, a, b, new Vector3f(b).sub(s), new Vector3f(a).sub(s), 0, 0, 1, 1, in, out);
    }

    private static Vector3f spot(Vector3f c, Vector3f x, Vector3f y, float a, float r) { float p = Mth.cos(a) * r, q = Mth.sin(a) * r; return new Vector3f(c.x + x.x * p + y.x * q, c.y + x.y * p + y.y * q, c.z + x.z * p + y.z * q); }

    private static Vector3f sideways(Vector3f look, Vector3f along) {
        Vector3f s = new Vector3f(look).cross(along);
        return s.lengthSquared() < 1e-8f ? s.set(1, 0, 0) : s.normalize();
    }

    // ------------------------------------------------------------------ helpers

    /** The camera sits in the head of the one who stands here: your own effect in first person. */
    private static boolean inHead(Vector3f feet) { return feet.x * feet.x + feet.z * feet.z < 0.2f && feet.y < -0.5f && feet.y > -2.6f; }

    /** The level way the body looks, else from the first point to the second. */
    private static Vector3f facing(VfxInstance inst, VfxRenderContext ctx, Vector3f a, Vector3f b) {
        float yaw = inst.shape == VfxShape.BLACK_THUNDER_BURST ? Float.NaN : inst.followYaw(ctx);        // the tiger stays where it was called up
        Vector3f d = Float.isNaN(yaw) ? new Vector3f(b).sub(a) : new Vector3f(-Mth.sin(yaw * Mth.DEG_TO_RAD), 0, Mth.cos(yaw * Mth.DEG_TO_RAD));
        d.y = 0;
        return d.lengthSquared() < 1e-4f ? new Vector3f(0, 0, 1) : d.normalize();
    }

    private static Vector3f on(Vector3f feet, Vector3f dir, float[] q, float wide) {
        return new Vector3f(feet).add((-dir.z * q[0] + dir.x * q[2]) * wide, q[1], (dir.x * q[0] + dir.z * q[2]) * wide);
    }

    private static float seg(float t, float from, float to) { return Mth.clamp((t - from) / (to - from), 0, 1); }
    private static float ease(float t) { t = Mth.clamp(t, 0, 1); return t * t * (3 - 2 * t); }
    /** Shoots a little past its size and settles. */
    private static float back(float t) { float q = t - 1; return t <= 0 ? 0 : 1 + 2.4f * q * q * q + 1.4f * q * q; }
}
