package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.staffs.StaffFx;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.Set;

/**
 * Why: one picture per staff move (docs/owner/handoff/staff_abilities_table.md). One shape, {@code STAFF_MOVE}; the seed is the {@link StaffFx.Kind}. White masks that already exist, tinted here; the
 * skulls and the ghost cat are small blocky {@link SolidParts} models (docs/visual/flat_props.md: no flat cut-outs); the fire palms are built from tongues of flame.
 * <b>Budget (rule 11).</b> Every loop is a constant of at most 24; every picture stays under the buffer's 100 quads (the Borg shield, at 85, is the worst); nothing is kept between frames.
 */
public final class StaffLayer extends AbstractVfxLayer {
    private static ResourceLocation t(String n) { return VfxTextures.byName(n); }

    private static final ResourceLocation GLOW = t("greed_glow"), CORE = t("greed_core"), RING = t("greed_ring"), RUNES = t("greed_runes"), FLAME = t("greed_flame"), TEETH = t("greed_teeth"),
            VOID = t("greed_void"), GLINT = t("greed_glint"), CRACK = t("greed_crack"), FLASH = t("greed_flash"), PETAL = t("petal_0"), PAGE = t("page_0"), EMBER = t("ember_0"),
            PAW = t("beast_paw"), TONGUE = t("fire_tongue"), CLOCK = t("judgment_clock"), DIAL = t("magic_sigil_clock"), WISP = t("soul_wisp_0");

    private static final int[] SCHOOL = {0xFF5A90FF, 0xFFFFE060, 0xFFD8E8FF, 0xFFFF80C0, 0xFFFF5830, 0xFFB070FF, 0xFF60E060, 0xFFFFA840};
    private static final Vector3f UP = new Vector3f(0, 1, 0);

    @Override
    public Set<VfxShape> shapes() { return EnumSet.of(VfxShape.STAFF_MOVE); }

    @Override
    public int defaultDuration(VfxShape shape) { return 22; }

    @Override
    public void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        if (inst.payload.followEntity() >= 0 && Float.isNaN(inst.followYaw(ctx))) return;
        StaffFx.Kind kind = StaffFx.Kind.byId(inst.seed);
        float age = inst.ageTicks(ctx.partialTick), p = inst.progress(ctx.partialTick);
        float fade = Math.min(1f, Math.min(age / 2f, (inst.duration - age) / 5f));
        if (fade <= 0.01f) return;
        Vector3f a = ctx.rel(inst.from(ctx)), b = ctx.rel(inst.to(ctx));
        int col = inst.color;
        float power = inst.power;
        RandomSource r = RandomSource.create(Double.doubleToLongBits(inst.payload.to().x + inst.payload.to().z * 31));
        switch (kind) {
            case PETAL -> {
                float head = Math.min(1f, p * 1.6f);
                for (int i = 0; i < 7; i++) {
                    float x = head - i * 0.09f;
                    if (x < 0) break;
                    Vector3f at = lerp(a, b, x).add(0, Mth.sin(x * 12 + i) * 0.14f, 0);
                    buf.billboard(ctx, PETAL, VfxBlend.ALPHA, at, 0.48f - i * 0.035f, age * 0.3f + i, al(i % 2 == 0 ? 0xFFFFD8E8 : col, fade));
                }
                buf.beam(ctx, FLAME, VfxBlend.ADD, lerp(a, b, Math.max(0, head - 0.4f)), lerp(a, b, head), 0.03f, 0.3f, 3, -age * 0.08f, al(col, 0), al(col, 0.8f * fade));
                glow(ctx, buf, lerp(a, b, head), 0.9f, col, fade);
            }
            case HEDGE_CRACK -> {
                float head = Math.min(1f, p * 2f);
                Vector3f side = side(a, b);
                for (int i = 0; i <= 8; i++) {
                    float x = i / 8f;
                    if (x > head) break;
                    Vector3f at = lerp(a, b, x).add(new Vector3f(side).mul((i % 2 == 0 ? 0.18f : -0.18f)));
                    buf.plane(CRACK, VfxBlend.ADD, VfxPose.ground(at).spin(i * 2.1f), 0.85f, al(col, fade));
                    if (i % 3 == 2) glow(ctx, buf, new Vector3f(at).add(0, 0.25f, 0), 0.35f, col, fade);
                }
                if (head >= 1f) for (int i = 0; i < 6; i++) {
                    Vector3f foot = new Vector3f(b).add(Mth.cos(i) * 0.45f, 0, Mth.sin(i) * 0.45f);
                    buf.beam(ctx, FLAME, VfxBlend.ADD, foot, new Vector3f(foot).add(0, 0.9f + 0.3f * (i % 3), 0), 0.22f, 0.02f, 1, 0, al(col, fade), al(col, 0));
                }
            }
            case WISP -> {
                float head = Math.min(1f, p * 2.2f);
                Vector3f at = lerp(a, b, head).add(Mth.sin(age * 0.8f) * 0.2f * (1 - head), Mth.sin(age * 0.5f) * 0.15f + head * 0.9f, 0);
                buf.billboard(ctx, WISP, VfxBlend.ADD, at, 1.05f, 0, al(0xFFFFFFFF, fade));
                glow(ctx, buf, at, 1.7f, col, fade);
                if (head >= 1f) buf.ring(RING, VfxBlend.ADD, VfxPose.ground(new Vector3f(b).add(0, -0.3f, 0)), 0.55f, 0.75f, ctx.seg(20, 10), 3, age * 0.04f, al(col, fade));
            }
            case ASH -> {
                Vector3f dir = dir(a, b), side = side(a, b);
                float len = a.distance(b) * Math.min(1f, p * 1.4f);
                for (int i = 0; i < 14; i++) {
                    float x = 0.25f + 0.75f * (i % 7) / 6f, spread = (i / 13f - 0.5f) * 1.3f;
                    Vector3f at = new Vector3f(a).add(new Vector3f(dir).mul(len * x)).add(new Vector3f(side).mul(spread * len * x)).add(0, Mth.sin(age * 0.6f + i) * 0.2f, 0);
                    if (i % 2 == 0) buf.billboard(ctx, PAGE, VfxBlend.ALPHA, at, 0.34f, age * 0.25f + i * 1.7f, al(0xFFFFE8C0, fade));
                    else buf.billboard(ctx, EMBER, VfxBlend.ADD, at, 0.45f, age * 0.3f, al(col, fade));
                }
                buf.beam(ctx, FLAME, VfxBlend.ADD, a, new Vector3f(a).add(new Vector3f(dir).mul(len)), 0.2f, 2.2f, 4, -age * 0.08f, al(col, 0.7f * fade), al(0xFFB03010, 0));
            }
            case EMBER_THROW -> {
                float x = Math.min(1f, age / Math.max(1f, power));
                if (x >= 1f) return;
                Vector3f at = lerp(a, b, x).add(0, Mth.sin(x * Mth.PI) * 0.8f, 0);
                Vector3f tail = lerp(a, b, Math.max(0, x - 0.18f)).add(0, Mth.sin(Math.max(0, x - 0.18f) * Mth.PI) * 0.8f, 0);
                buf.beam(ctx, FLAME, VfxBlend.ADD, tail, at, 0.05f, 0.5f, 2, age * 0.1f, al(col, 0), al(col, 0.9f));
                glow(ctx, buf, at, 0.9f, col, 1f);
                buf.billboard(ctx, CORE, VfxBlend.ALPHA, at, 0.3f, 0, 0xFFFFD080);
            }
            case EMBER_BURST -> {
                float grow = Mth.sqrt(p) * power;
                buf.billboard(ctx, FLASH, VfxBlend.ADD, new Vector3f(a), 1.2f + grow * 0.6f, age * 0.1f, al(col, fade * (1 - p)));
                buf.ring(RING, VfxBlend.ADD, VfxPose.ground(new Vector3f(a).add(0, -0.4f, 0)), grow * 0.75f, grow, ctx.seg(32, 14), 4, age * 0.05f, al(col, fade));
                for (int i = 0; i < 12; i++) {
                    Vector3f foot = new Vector3f(a).add(Mth.cos(i * 0.52f) * grow * 0.7f, -0.5f, Mth.sin(i * 0.52f) * grow * 0.7f);
                    buf.beam(ctx, FLAME, VfxBlend.ADD, foot, new Vector3f(foot).add(0, (1.6f - p) * (0.8f + 0.3f * (i % 3)), 0), 0.45f, 0.05f, 1, 0, al(col, fade), al(0xFFB03010, 0));
                }
            }
            case SPECTRE_RISE -> {
                float rise = Math.min(1f, age / 15f);
                for (int i = 0; i < 3; i++) {
                    float ang = age * 0.09f + i * Mth.TWO_PI / 3;
                    Vector3f at = new Vector3f(a).add(Mth.cos(ang) * 1.15f, 0.4f + rise * 1.4f + Mth.sin(age * 0.15f + i) * 0.2f, Mth.sin(ang) * 1.15f);
                    Vector3f behind = new Vector3f(a).add(Mth.cos(ang - 0.8f) * 1.15f, 0.3f + rise * 1.2f, Mth.sin(ang - 0.8f) * 1.15f);
                    buf.beam(ctx, FLAME, VfxBlend.ADD, at, behind, 0.4f, 0.02f, 2, age * 0.05f, al(col, 0.7f * fade), al(col, 0));
                    skull(buf, at, 1.0f, col, fade);
                }
                if (age < 20) buf.plane(VOID, VfxBlend.ALPHA, VfxPose.ground(new Vector3f(a).add(0, 0.05f, 0)).spin(age * 0.2f), 1.4f, al(0xFF3A1860, 1 - age / 20f));
            }
            case SPECTRE_HIT, SOUL_THROW -> {
                float head = Math.min(1f, p * 1.8f);
                Vector3f at = lerp(a, b, head);
                buf.beam(ctx, FLAME, VfxBlend.ADD, lerp(a, b, Math.max(0, head - 0.35f)), at, 0.02f, 0.4f, 3, -age * 0.1f, al(col, 0), al(col, fade));
                skull(buf, at, kind == StaffFx.Kind.SOUL_THROW ? 1.35f : 0.85f, col, fade);
                if (head >= 1f) buf.billboard(ctx, FLASH, VfxBlend.ADD, b, 1.1f, age * 0.2f, al(col, fade));
            }
            case SOUL_KILL -> {
                float x = p * p;
                Vector3f at = lerp(a, b, x).add(0, Mth.sin(x * Mth.PI) * 1.4f, 0);
                buf.billboard(ctx, WISP, VfxBlend.ADD, at, 0.55f, 0, al(0xFFFFFFFF, fade));
                glow(ctx, buf, at, 0.8f, col, fade);
                buf.ring(RING, VfxBlend.ADD, VfxPose.ground(new Vector3f(a)), p, p + 0.2f, ctx.seg(20, 10), 3, 0, al(col, fade * (1 - p)));
            }
            case CHILL -> {
                float grow = Math.min(1f, p * 2.5f) * power;
                buf.ring(RING, VfxBlend.ADD, VfxPose.ground(new Vector3f(a).add(0, 0.08f, 0)), grow * 0.8f, grow, ctx.seg(32, 14), 6, -age * 0.03f, al(col, fade));
                buf.plane(VOID, VfxBlend.ALPHA, VfxPose.ground(new Vector3f(a).add(0, 0.05f, 0)).spin(-age * 0.08f), grow * 0.8f, al(0xFF183838, 0.55f * fade));
                for (int i = 0; i < 16; i++) {
                    float ang = i * 0.393f, d = grow * (0.35f + 0.6f * r.nextFloat());
                    Vector3f foot = new Vector3f(a).add(Mth.cos(ang) * d, 0, Mth.sin(ang) * d);
                    buf.beam(ctx, GLINT, VfxBlend.ADD, foot, new Vector3f(foot).add(0, 0.5f + r.nextFloat() * 0.9f, 0), 0.3f, 0.02f, 1, 0, al(0xFFE0FFF8, fade), al(col, 0.2f * fade));
                }
            }
            case RASAS -> {
                float head = Math.min(1f, p * 1.7f);
                for (int i = -1; i <= 1; i++) {
                    Vector3f side = side(a, b).mul(i * 0.9f);
                    Vector3f at = lerp(a, b, head).add(new Vector3f(side).mul(Mth.sin(head * Mth.PI))).add(0, Mth.sin(head * Mth.PI) * (1.2f + 0.3f * i), 0);
                    float back = Math.max(0, head - 0.2f);
                    Vector3f tail = lerp(a, b, back).add(new Vector3f(side).mul(Mth.sin(back * Mth.PI))).add(0, Mth.sin(back * Mth.PI) * (1.2f + 0.3f * i), 0);
                    buf.beam(ctx, FLAME, VfxBlend.ADD, tail, at, 0.04f, 0.45f, 2, age * 0.1f, al(col, 0), al(col, fade));
                    glow(ctx, buf, at, 0.7f, col, fade);
                }
                if (head >= 1f) {
                    buf.billboard(ctx, FLASH, VfxBlend.ADD, b, 2.2f, age * 0.15f, al(0xFFFFB040, fade));
                    glow(ctx, buf, b, 1.8f, col, fade);
                }
            }
            case BORG -> {
                Vector3f c = new Vector3f(a).add(0, 1.0f, 0);
                float grow = Math.min(1f, age / 6f) * 1.55f;
                int segs = ctx.seg(16, 10);
                buf.billboard(ctx, GLOW, VfxBlend.ADD, c, grow * 2.7f, 0, al(col, 0.45f * fade));
                buf.ring(RUNES, VfxBlend.ADD, VfxPose.ground(c), grow * 0.85f, grow * 1.12f, segs, 2, age * 0.01f, al(col, 0.8f * fade));
                for (int i = 0; i < 3; i++) {
                    float ang = age * 0.02f + i * Mth.PI / 3;
                    buf.ring(RING, VfxBlend.ADD, VfxPose.facing(c, new Vector3f(Mth.cos(ang), 0, Mth.sin(ang))), grow * 0.84f, grow, segs, 2, age * 0.02f, al(col, 0.85f * fade));
                }
                buf.ring(RING, VfxBlend.ADD, VfxPose.facing(c, new Vector3f(c).negate()), grow * 0.9f, grow * 1.1f, segs, 2, 0, al(0xFFFFFFFF, 0.6f * fade));
                for (int i = 0; i < 5; i++) {
                    float ang = age * 0.05f + i * 1.26f;
                    buf.billboard(ctx, WISP, VfxBlend.ADD, new Vector3f(c).add(Mth.cos(ang) * grow, Mth.sin(age * 0.07f + i * 2) * grow * 0.7f, Mth.sin(ang) * grow), 0.22f, 0, al(0xFFFFFFFF, fade));
                }
            }
            case INFIGAR -> {
                float close = Math.min(1f, p * 1.8f), tall = Math.max(1.4f, power);
                Vector3f look = new Vector3f(b).negate();
                Vector3f side = new Vector3f(look).cross(UP);
                if (side.lengthSquared() < 1.0e-5f) side.set(1, 0, 0);
                side.normalize();
                for (int i = -1; i <= 1; i += 2) {
                    Vector3f at = new Vector3f(b).add(new Vector3f(side).mul(i * (1.15f + (1 - close) * 2.2f))).add(0, (1 - close) * 2.2f + 0.4f, 0);
                    palm(ctx, buf, at, i, tall * 0.66f, age, fade);
                    buf.billboard(ctx, GLOW, VfxBlend.ADD, at, tall * 1.3f, 0, al(col, 0.3f * fade));
                }
                if (close >= 1f) {
                    buf.billboard(ctx, FLASH, VfxBlend.ADD, b, tall * 0.9f, age * 0.1f, al(0xFFFFB040, fade));
                    for (int i = 0; i < 8; i++) {
                        Vector3f foot = new Vector3f(a).add(Mth.cos(i * 0.785f) * 0.7f, 0, Mth.sin(i * 0.785f) * 0.7f);
                        buf.beam(ctx, FLAME, VfxBlend.ADD, foot, new Vector3f(foot).add(0, tall * (1.2f + 0.4f * (i % 2)), 0), 0.6f, 0.05f, 2, -age * 0.1f, al(col, fade), al(0xFFB02008, 0));
                    }
                }
            }
            case SCHOOL -> school(ctx, buf, a, b, Mth.clamp((int) power, 0, 7), age, p, fade);
            case PARADOX_SLOW, PARADOX_LOCK, PARADOX_SPEED, PARADOX_STOP, PARADOX_FORK, PARADOX_CLOCK, PARADOX_MISSING -> time(ctx, buf, kind, a, b, col, power, age, p, fade, r);
            case CAT_LEAP -> {
                Vector3f side = side(a, b);
                for (int i = 0; i < 6; i++) {
                    float x = i / 6f;
                    if (x > p * 1.6f) break;
                    Vector3f at = lerp(a, b, x).add(new Vector3f(side).mul(i % 2 == 0 ? 0.28f : -0.28f)).add(0, 0.06f, 0);
                    buf.plane(PAW, VfxBlend.ADD, VfxPose.ground(at), 0.24f, al(col, fade));
                }
                Vector3f at = lerp(a, b, p).add(0, 0.7f + Mth.sin(p * Mth.PI) * 1.3f, 0);
                Vector3f run = dir(a, b);
                cat(buf, at, (float) Mth.atan2(-run.z, run.x), (0.5f - p) * 0.9f, 1.25f, col, fade);
                glow(ctx, buf, at, 1.0f, col, 0.5f * fade);
            }
            case CAT_SPEAK -> {
                for (int i = 0; i < 3; i++) {
                    float x = (p * 1.4f + i * 0.33f) % 1f;
                    buf.billboard(ctx, PAW, VfxBlend.ADD, new Vector3f(b).add(Mth.sin(i * 2.1f) * 0.45f, x * 1.1f, Mth.cos(i * 2.1f) * 0.45f), 0.3f, Mth.sin(age * 0.2f + i) * 0.3f, al(col, fade * (1 - x)));
                }
                buf.ring(RING, VfxBlend.ADD, VfxPose.ground(new Vector3f(a).add(0, 0.06f, 0)), 0.55f, 0.72f, ctx.seg(20, 10), 3, age * 0.03f, al(col, fade));
            }
            case CAT_FORM -> {
                Vector3f over = new Vector3f(a).add(0, 2.5f + p * 0.6f, 0);
                cat(buf, over, facing(over), 0, 1.4f + p * 0.5f, col, fade);
                for (int i = 0; i < 6; i++) {
                    float ang = age * 0.12f + i * 1.047f;
                    buf.billboard(ctx, PAW, VfxBlend.ADD, new Vector3f(a).add(Mth.cos(ang), 0.2f + i * 0.22f, Mth.sin(ang)), 0.32f, ang, al(col, fade));
                }
                buf.ring(RUNES, VfxBlend.ADD, VfxPose.ground(new Vector3f(a).add(0, 0.06f, 0)), 0.9f, 1.25f, ctx.seg(24, 12), 2, age * 0.02f, al(col, fade));
            }
            case TWILIGHT -> {
                float grow = Math.min(1f, p * 2f) * power;
                buf.ring(RING, VfxBlend.ADD, VfxPose.ground(new Vector3f(a).add(0, 0.08f, 0)), grow * 0.85f, grow, ctx.seg(32, 14), 6, age * 0.03f, al(col, fade));
                buf.plane(VOID, VfxBlend.ALPHA, VfxPose.ground(new Vector3f(a).add(0, 0.05f, 0)).spin(age * 0.1f), 2.0f, al(0xFF200818, 0.8f * fade));
                for (int i = 0; i < 2; i++) {                                                     // the maw: two rings of teeth closing round the wielder
                    float y = i == 0 ? 0.35f + Mth.sin(age * 0.3f) * 0.12f : 2.2f - Mth.sin(age * 0.3f) * 0.12f;
                    teeth(buf, new Vector3f(a).add(0, y, 0), 1.35f, i == 0 ? 0.95f : -0.95f, ctx.seg(16, 8), age * (i == 0 ? 0.02f : -0.02f), al(0xFFB01840, fade));
                }
                for (int i = 0; i < 9; i++) {
                    float ang = i * 0.698f + age * 0.05f;
                    Vector3f foot = new Vector3f(a).add(Mth.cos(ang) * 1.1f, 0.1f, Mth.sin(ang) * 1.1f);
                    buf.beam(ctx, FLAME, i % 3 == 0 ? VfxBlend.ALPHA : VfxBlend.ADD, foot, new Vector3f(foot).add(0, 1.7f + 0.5f * Mth.sin(age * 0.4f + i), 0), 0.5f, 0.05f, 2, -age * 0.08f,
                            al(i % 3 == 0 ? 0xFF100008 : col, fade), al(col, 0));
                }
                glow(ctx, buf, new Vector3f(a).add(0, 1.3f, 0), 2.6f, col, 0.45f * fade);
            }
        }
    }

    /** One look per school of the Staff of the Apprentice: a circle of the school's colour in front of the staff, its own sign, and its motes running forward. */
    private void school(VfxRenderContext ctx, VfxVertexBuffer buf, Vector3f a, Vector3f b, int school, float age, float p, float fade) {
        int col = SCHOOL[school];
        Vector3f dir = dir(a, b), front = new Vector3f(a).add(new Vector3f(dir).mul(0.9f));
        VfxPose face = VfxPose.facing(front, new Vector3f(dir).negate());
        buf.ring(RUNES, VfxBlend.ADD, face.spin(age * 0.1f), 0.42f, 0.6f, ctx.seg(24, 12), 2, 0, al(col, fade));
        ResourceLocation sign = switch (school) {
            case 0 -> RING;          // abjuration: a ward
            case 1 -> VOID;          // conjuration
            case 2 -> GLINT;         // divination
            case 3 -> PETAL;         // enchantment
            case 4 -> FLASH;         // evocation
            case 5 -> WISP;          // illusion
            case 6 -> CRACK;         // necromancy
            default -> DIAL;         // transmutation
        };
        if (school == 0) buf.ring(RING, VfxBlend.ADD, face, 0.2f, 0.34f, 6, 6, 0, al(col, fade));
        else buf.plane(sign, VfxBlend.ADD, face.spin(school == 1 || school == 7 ? age * 0.25f : 0f), 0.4f, al(col, fade));
        if (school == 5) for (int i = -1; i <= 1; i += 2) buf.plane(sign, VfxBlend.ADD, VfxPose.facing(new Vector3f(front).add(new Vector3f(side(a, b)).mul(i * 0.7f * p)), new Vector3f(dir).negate()), 0.4f, al(col, 0.45f * fade));
        for (int i = 0; i < 10; i++) {
            float x = (p * 1.3f + i * 0.1f) % 1f, ang = i * 0.63f + age * 0.25f;
            Vector3f at = lerp(a, b, x).add(new Vector3f(side(a, b)).mul(Mth.cos(ang) * 0.35f * x)).add(0, Mth.sin(ang) * 0.35f * x, 0);
            buf.billboard(ctx, i % 2 == 0 ? GLINT : sign, VfxBlend.ADD, at, 0.36f, ang, al(col, fade * (1 - x * 0.6f)));
        }
        glow(ctx, buf, front, 1.0f, col, 0.7f * fade);
    }

    /** Paradox: clock faces, stopped dust and trails that run backwards (its own dials; the Time Magic effects are not used). */
    private void time(VfxRenderContext ctx, VfxVertexBuffer buf, StaffFx.Kind kind, Vector3f a, Vector3f b, int col, float power, float age, float p, float fade, RandomSource r) {
        float radius = Math.max(1f, power);
        float grow = Math.min(1f, age / 8f) * radius;
        Vector3f floor = new Vector3f(a).add(0, 0.08f, 0);
        switch (kind) {
            case PARADOX_LOCK -> {
                Vector3f c = new Vector3f(a).add(b).mul(0.5f);
                buf.plane(DIAL, VfxBlend.ADD, VfxPose.facing(c, new Vector3f(c).negate()), 1.1f, al(col, 0.8f * fade));
                buf.ring(RING, VfxBlend.ADD, VfxPose.ground(floor), 0.7f, 0.95f, ctx.seg(24, 12), 4, 0, al(col, fade));
            }
            case PARADOX_FORK -> {
                for (int i = -1; i <= 1; i += 2) {
                    Vector3f c = new Vector3f(floor).add(i * p * radius * 0.25f, i * 0.04f, 0);
                    buf.plane(CLOCK, VfxBlend.ADD, VfxPose.ground(c).spin(i * age * 0.06f), grow * 0.55f, al(i > 0 ? col : 0xFF60E0FF, fade));
                }
            }
            default -> {
                float speed = kind == StaffFx.Kind.PARADOX_SPEED ? 0.35f : kind == StaffFx.Kind.PARADOX_STOP ? 0f : kind == StaffFx.Kind.PARADOX_CLOCK || kind == StaffFx.Kind.PARADOX_MISSING ? -0.2f : 0.015f;
                buf.plane(kind == StaffFx.Kind.PARADOX_STOP ? DIAL : CLOCK, VfxBlend.ADD, VfxPose.ground(floor).spin(age * speed), grow, al(col, 0.85f * fade));
                if (radius > 3f) buf.plane(DIAL, VfxBlend.ADD, VfxPose.ground(new Vector3f(floor).add(0, 0.02f, 0)).spin(-age * speed), Math.min(2.5f, grow), al(col, fade));
            }
        }
        boolean stopped = kind == StaffFx.Kind.PARADOX_STOP || kind == StaffFx.Kind.PARADOX_LOCK || kind == StaffFx.Kind.PARADOX_SLOW;
        boolean back = kind == StaffFx.Kind.PARADOX_CLOCK || kind == StaffFx.Kind.PARADOX_MISSING;
        float reach = Math.min(radius, 8f);
        for (int i = 0; i < 24; i++) {
            float ang = r.nextFloat() * Mth.TWO_PI, d = reach * Mth.sqrt(r.nextFloat()), y = 0.2f + r.nextFloat() * 2.4f;
            float turn = back ? -age * 0.12f : 0f, in = back ? 1f - 0.6f * p : 1f;
            Vector3f at = new Vector3f(a).add(Mth.cos(ang + turn) * d * in, y + (stopped ? 0f : kind == StaffFx.Kind.PARADOX_SPEED ? (age * 0.12f + i * 0.3f) % 1.6f : 0f), Mth.sin(ang + turn) * d * in);
            if (back) {
                Vector3f was = new Vector3f(a).add(Mth.cos(ang + turn + 0.5f) * d * in, y, Mth.sin(ang + turn + 0.5f) * d * in);
                buf.beam(ctx, GLINT, VfxBlend.ADD, was, at, 0.03f, 0.16f, 1, 0, al(col, 0), al(col, fade));
            } else {
                buf.billboard(ctx, GLINT, VfxBlend.ADD, at, stopped ? 0.24f : 0.3f, stopped ? ang : Mth.HALF_PI, al(col, fade));
            }
        }
    }

    /** The yaw that turns a model's front (+z) to the camera. */
    private static float facing(Vector3f at) { return (float) Mth.atan2(-at.x, -at.z); }

    /** A blocky skull with dark eye sockets, looking at the camera. */
    private static void skull(VfxVertexBuffer buf, Vector3f c, float size, int col, float fade) {
        int bone = 0xFF000000 | VfxVertexBuffer.whiten(col, 0.6f), dark = 0xFF201830;
        SolidParts.begin(c, facing(c), 0, size, fade)
                .box(-0.25f, -0.05f, -0.22f, 0.25f, 0.35f, 0.2f, SolidParts.BONE, bone)
                .box(-0.15f, -0.2f, -0.1f, 0.15f, -0.05f, 0.18f, SolidParts.BONE, bone)
                .box(-0.19f, 0.05f, 0.2f, -0.05f, 0.18f, 0.23f, SolidParts.DARK, dark)
                .box(0.05f, 0.05f, 0.2f, 0.19f, 0.18f, 0.23f, SolidParts.DARK, dark)
                .box(-0.03f, -0.03f, 0.2f, 0.03f, 0.04f, 0.22f, SolidParts.DARK, dark)
                .draw(buf);
    }

    /** A blocky ghost cat stretched out in a leap, nose along local +x (no tail: the owner had it taken off the staff). */
    private static void cat(VfxVertexBuffer buf, Vector3f c, float yaw, float tilt, float size, int col, float fade) {
        int fur = 0xFF000000 | VfxVertexBuffer.whiten(col, 0.85f), eye = 0xFF302010;
        SolidParts.Model m = SolidParts.begin(c, yaw, tilt, size, 0.75f * fade)
                .box(-0.45f, 0f, -0.17f, 0.35f, 0.34f, 0.17f, SolidParts.SILVER, fur)
                .box(0.3f, 0.2f, -0.21f, 0.68f, 0.56f, 0.21f, SolidParts.SILVER, fur)
                .box(0.68f, 0.38f, -0.15f, 0.7f, 0.47f, -0.06f, SolidParts.DARK, eye)
                .box(0.68f, 0.38f, 0.06f, 0.7f, 0.47f, 0.15f, SolidParts.DARK, eye);
        for (int s = -1; s <= 1; s += 2) {
            m.pyramid(0.42f, 0.56f, s * 0.13f, 0.08f, 0.07f, 0.42f, 0.76f, s * 0.14f, SolidParts.SILVER, fur)
                    .box(0.28f, -0.14f, s * 0.11f - 0.06f, 0.68f, 0.02f, s * 0.11f + 0.06f, SolidParts.SILVER, fur)
                    .box(-0.78f, -0.14f, s * 0.11f - 0.06f, -0.34f, 0.04f, s * 0.11f + 0.06f, SolidParts.SILVER, fur);
        }
        m.draw(buf);
    }

    /** A giant hand of living flame with its palm to the camera, its thumb toward the foe ({@code thumb} = -1 or 1): tongues of fire for the palm, the four fingers and the thumb. */
    private static void palm(VfxRenderContext ctx, VfxVertexBuffer buf, Vector3f c, int thumb, float half, float age, float fade) {
        Vector3f toward = new Vector3f(-c.x, 0, -c.z);
        if (toward.lengthSquared() < 1.0e-6f) toward.set(0, 0, 1);
        Vector3f right = new Vector3f(UP).cross(toward.normalize()).mul(half), up = new Vector3f(0, half, 0);
        for (VfxBlend blend : new VfxBlend[]{VfxBlend.ALPHA, VfxBlend.ADD}) {                // a painted body that reads against any sky, then its own light
            int col = al(0xFFFFFFFF, (blend == VfxBlend.ALPHA ? 1f : 0.6f) * fade);
            for (int i = -1; i <= 1; i++) tongue(buf, blend, c, right, up, i * 0.24f, -1.15f, i * 0.2f, 0.5f, 1.15f, col);
            for (int f = 0; f < 4; f++) {
                float x = -0.42f + f * 0.28f, top = (f == 1 ? 1.45f : f == 2 ? 1.38f : f == 3 ? 1.12f : 1.2f) + Mth.sin(age * 0.7f + f * 1.7f) * 0.07f;
                tongue(buf, blend, c, right, up, x * 0.85f, -0.3f, x * 1.45f, top, 0.56f, col);
            }
            tongue(buf, blend, c, right, up, 0.1f * thumb, -0.75f, 1.05f * thumb, 0.25f, 0.6f, col);
        }
        buf.billboard(ctx, CORE, VfxBlend.ADD, new Vector3f(c).sub(0, half * 0.35f, 0), half * 0.6f, 0, al(0xFFFFC860, fade));
    }

    /** One tongue of fire from a base to a tip, both in the hand's own flat plane. */
    private static void tongue(VfxVertexBuffer buf, VfxBlend blend, Vector3f c, Vector3f right, Vector3f up, float bx, float by, float tx, float ty, float width, int col) {
        float dx = tx - bx, dy = ty - by, k = width * 0.5f / Math.max(0.01f, Mth.sqrt(dx * dx + dy * dy)), px = dy * k, py = -dx * k;
        buf.quad(TONGUE, blend, at(c, right, up, tx - px, ty - py), at(c, right, up, tx + px, ty + py), at(c, right, up, bx + px, by + py), at(c, right, up, bx - px, by - py),
                0, 0, 1, 1, col, col, col, col);
    }

    private static Vector3f at(Vector3f c, Vector3f right, Vector3f up, float x, float y) {
        return new Vector3f(c).add(right.x * x + up.x * y, right.y * x + up.y * y, right.z * x + up.z * y);
    }

    /** A crown of teeth round a point; a negative height hangs them down. */
    private static void teeth(VfxVertexBuffer buf, Vector3f c, float radius, float height, int segs, float turn, int col) {
        for (int i = 0; i < segs; i++) {
            if (!buf.hasBudget(4)) return;
            float a0 = turn + Mth.TWO_PI * i / segs, a1 = turn + Mth.TWO_PI * (i + 1) / segs;
            Vector3f p0 = new Vector3f(c).add(Mth.cos(a0) * radius, 0, Mth.sin(a0) * radius), p1 = new Vector3f(c).add(Mth.cos(a1) * radius, 0, Mth.sin(a1) * radius);
            // the mask's teeth point down, so the far edge of a crown that stands up is the mask's lower one
            buf.quad(TEETH, VfxBlend.ALPHA, new Vector3f(p0).add(0, height, 0), new Vector3f(p1).add(0, height, 0), p1, p0, i * 0.5f, 1, i * 0.5f + 0.5f, 0, col, col, col, col);
        }
    }

    // ------------------------------------------------------------------ small pieces
    private static int al(int argb, float a) { return VfxVertexBuffer.withAlpha(argb, Mth.clamp(a, 0, 1)); }

    private static Vector3f lerp(Vector3f a, Vector3f b, float x) { return new Vector3f(a).lerp(b, x); }

    private static Vector3f dir(Vector3f a, Vector3f b) {
        Vector3f d = new Vector3f(b).sub(a);
        return d.lengthSquared() < 1.0e-6f ? new Vector3f(0, 0, 1) : d.normalize();
    }

    private static Vector3f side(Vector3f a, Vector3f b) {
        Vector3f s = dir(a, b).cross(UP);
        return s.lengthSquared() < 1.0e-6f ? s.set(1, 0, 0) : s.normalize();
    }

    private static void glow(VfxRenderContext ctx, VfxVertexBuffer buf, Vector3f c, float size, int col, float alpha) {
        if (alpha <= 0.01f) return;
        buf.billboard(ctx, GLOW, VfxBlend.ADD, c, size, 0, al(col, 0.6f * alpha));
        buf.billboard(ctx, CORE, VfxBlend.ADD, c, size * 0.3f, 0, al(VfxVertexBuffer.whiten(col, 0.7f), alpha));
    }
}
