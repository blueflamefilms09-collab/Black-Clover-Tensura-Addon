package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.rules.DbRules;
import com.newuniverse.nusmp.skill.rules.DbRules.Mode;
import com.newuniverse.nusmp.skill.rules.DbRules.Move;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Why: the anime look of the 15 Dragon Ball character skills (owner request, lane GOKU). Every move gets the matching {@code KI_*} effect of the Ki library ({@code KiLayer}, docs/vfx_remake/ki_dragonball.md,
 * drawn like the anime: Kamehameha charge ball + white-hot beam, the Spirit Bomb sphere, the Solar Flare white flash, the Instant Transmission afterimage, the Dragon Fist dragon, God Bind rings, the barrier dome ...),
 * coloured by the move's own colour (Galick Gun purple, Final Flash yellow, Special Beam Cannon orange, Dodon Ray yellow, Kamehameha blue ...). It is sent NEXT to the old effects (they stay).
 * Cost: at most TWO packets per cast through {@link VfxSpawn} (the per-tick effect budget, players within 96 blocks only), never per tick, never per target. Client worst case = the quad numbers of KiLayer
 * (BEAM 75, SPHERE 46, SHOCKWAVE 72, AFTERIMAGE 32, BARRIER 26, BIND 68, DRAGON 64, BLAST 42 per effect; the layer caps every effect at 100 quads and skips far players).
 */
public final class DbAnimeFx {
    private DbAnimeFx() {}

    /** What a move looks like. */
    public enum Look { KAMEHAMEHA, BEAM, SPIRIT_BOMB, FLASH, AFTERIMAGE, DRAGON, BIND, VOLLEY, SHOCK, DOME, DISC, EXPLOSION, STRIKE, NONE }

    /** The look of a mode: by id first (the signature moves), else by primitive. Pure. */
    public static Look look(String modeId, DbRules.Prim prim) {
        String id = modeId == null ? "" : modeId;
        if (id.contains("kamehameha")) return Look.KAMEHAMEHA;
        if (id.equals("spirit_bomb")) return Look.SPIRIT_BOMB;
        if (id.contains("solar_flare")) return Look.FLASH;
        if (id.equals("instant_transmission") || id.contains("afterimage") || id.equals("multi_form") || id.equals("four_witches_technique")) return Look.AFTERIMAGE;
        if (id.equals("masenko")) return Look.BEAM;
        if (id.equals("dragon_fist")) return Look.DRAGON;
        if (id.equals("god_bind") || id.contains("containment") || id.equals("hoi_poi_trap") || id.equals("paralysis_gaze") || id.equals("telekinesis")) return Look.BIND;
        if (id.equals("final_explosion") || id.contains("farewell")) return Look.EXPLOSION;
        if (id.equals("destructo_disc") || id.contains("destructo") || id.equals("spirit_ball") || id.equals("chou_soukidan")) return Look.DISC;
        if (id.contains("stretching_punch") || id.equals("wolf_fang_fist") || id.equals("dragon_fist")) return Look.STRIKE;
        if (prim == null) return Look.NONE;
        return switch (prim) {
            case BEAM -> Look.BEAM;
            case BLAST -> Look.SHOCK;
            case STOP -> Look.SHOCK;
            case RUSH -> Look.AFTERIMAGE;
            case BARRAGE -> Look.VOLLEY;
            case GUARD -> Look.DOME;
            case DISC -> Look.DISC;
            case SEAL, PSYCHIC -> Look.BIND;
            case VEIL -> Look.AFTERIMAGE;
            case DETONATE -> Look.EXPLOSION;
            case CAPSULE, SCAN -> Look.DOME;
            default -> Look.NONE;
        };
    }

    /** The flying orb's radius: Big Bang 0.6 (one small orb), Eraser Cannon 0.9, Gigantic Meteor 2.4. Pure. */
    static float orbSize(double blastRadius) { return (float) Math.max(0.5, Math.min(2.8, (blastRadius - 6.0) * 0.3)); }

    /** Sends the effect of one finished cast. Never throws; at most two packets. */
    static void play(ServerLevel level, ServerPlayer p, Mode mode, Move mv, Vec3 at) {
        try {
            Look look = look(mode.id(), mv.prim());
            int rgb = 0xFF000000 | (mv.rgb() & 0xFFFFFF);
            Vec3 hand = p.getEyePosition().add(p.getLookAngle().scale(0.6)).add(0.0, -0.35, 0.0);
            double range = mv.range() > 0 ? mv.range() : 12.0;
            Vec3 to = at != null ? at : DMUtil.lookPoint(p, Math.min(range, 64.0));      // at = where a thrown blast landed
            switch (look) {
                case KAMEHAMEHA -> {
                    VfxSpawn.send(level, VfxShape.KI_CHARGE, hand, hand, rgb, 14, 0.8f);
                    VfxSpawn.send(level, VfxShape.KI_BEAM, hand, to, rgb, 26, (float) Math.max(0.6, Math.min(2.0, mv.radius() * 0.6)));
                }
                case BEAM -> {
                    float w = mode.id().equals("masenko") ? 0.9f : (float) Math.max(0.6, Math.min(2.0, mv.radius() * 0.6 + 0.2));      // Masenko is a child's move: a slim beam
                    String id = mode.id();
                    float style = id.contains("special_beam") ? 10f : (id.contains("tri_beam") ? 20f : 0f);       // KiLayer: +10 spiral, +20 triple
                    VfxSpawn.send(level, VfxShape.KI_BEAM, hand, to, rgb, 22, w + style);
                }
                case SPIRIT_BOMB -> {
                    Vec3 up = p.position().add(0.0, p.getBbHeight() + 2.5, 0.0);
                    VfxSpawn.send(level, VfxShape.KI_SPHERE, up, to, 0xFF8CD8FF, 24, (float) Math.max(1.5, Math.min(4.0, mv.radius() * 0.3)));
                    VfxSpawn.send(level, VfxShape.KI_SHOCKWAVE, to, to, 0xFF8CD8FF, 26, (float) Math.min(8.0, mv.radius()));
                }
                case FLASH -> VfxSpawn.send(level, VfxShape.KI_SHOCKWAVE, p.getEyePosition(), p.getEyePosition(), 0xFFFFFFFF, 12, (float) Math.max(2.0, Math.min(6.0, mv.radius())));
                case AFTERIMAGE -> {
                    Vec3 feet = p.position();
                    Vec3 dest = p.position().add(p.getLookAngle().scale(Math.min(range, 24.0)));
                    VfxSpawn.send(level, VfxShape.KI_AFTERIMAGE, feet, dest, rgb, 12, 1f);
                }
                case DRAGON -> VfxSpawn.send(level, VfxShape.KI_DRAGON, to, to, 0xFFFFC832, 34, 2.0f);
                case BIND -> VfxSpawn.send(level, VfxShape.KI_BIND, to, to, rgb, 40, 2.0f);
                case VOLLEY -> VfxSpawn.send(level, VfxShape.KI_BLAST, hand, to, rgb, 18, (float) Math.max(2, Math.min(8, mv.n() / 2)));
                case SHOCK -> {
                    Vec3 c = mv.range() > 0 ? to : p.position();
                    if (at != null) VfxSpawn.send(level, VfxShape.KI_SPHERE, hand, at.add(0.0, 0.8, 0.0), rgb, (int) Math.max(3, Math.min(8, hand.distanceTo(at) / 4.0)), orbSize(mv.radius()));      // the orb that flies there
                    VfxSpawn.send(level, VfxShape.KI_SHOCKWAVE, c, c, rgb, 20, (float) Math.max(2.0, Math.min(10.0, mv.radius())));
                }
                case DOME -> VfxSpawn.send(level, VfxShape.KI_BARRIER, p.position().add(0.0, p.getBbHeight() * 0.6, 0.0), p.position().add(0.0, p.getBbHeight() * 0.6, 0.0), rgb, 24, (float) Math.max(2.0, Math.min(8.0, mv.radius() > 0 ? mv.radius() : 3.0)));
                case DISC -> VfxSpawn.send(level, VfxShape.KI_BLAST, hand, to, rgb, 18, 10f);         // power 10 = the spinning disc
                case EXPLOSION -> {
                    Vec3 c = p.position();
                    VfxSpawn.send(level, VfxShape.KI_SPHERE, c.add(0.0, 1.0, 0.0), c.add(0.0, 1.0, 0.0), rgb, 20, 2.0f);
                    VfxSpawn.send(level, VfxShape.KI_SHOCKWAVE, c, c, rgb, 26, (float) Math.max(4.0, Math.min(12.0, mv.radius())));
                }
                case STRIKE -> VfxSpawn.send(level, VfxShape.KI_STRIKE, p.position().add(0.0, 1.0, 0.0), to, rgb, 12, 1f);
                default -> { }
            }
        } catch (RuntimeException ignored) { /* an effect never breaks a cast */ }
    }
}
