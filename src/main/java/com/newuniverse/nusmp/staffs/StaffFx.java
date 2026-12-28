package com.newuniverse.nusmp.staffs;

import com.newuniverse.nusmp.sound.NUSounds;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Why: the one place the staff moves are shown. Each call is ONE packet of the shape {@code STAFF_MOVE} (the seed says which {@link Kind}), through {@link VfxSpawn} (per-tick budget, players within
 * 96 blocks), with its own synthesised sound (tools/gen_staff_sounds.py). Drawn by {@code vfx.client.layer.StaffLayer}.
 */
public final class StaffFx {
    private StaffFx() {}

    /** Only ever append: the ordinal travels in the packet. */
    public enum Kind {
        PETAL(0x9AFFC0, 14, "petal"), HEDGE_CRACK(0x6AE070, 24, "crack"), WISP(0x8FE8FF, 24, "wisp"), ASH(0xFF9A50, 22, "ash"), EMBER_THROW(0xFFA030, 14, "orb"),
        EMBER_BURST(0xFFA030, 18, "burst"), SPECTRE_RISE(0xB070FF, 240, "spectre"), SPECTRE_HIT(0xB070FF, 14, null), CHILL(0x8AD8C8, 30, "chill"), SOUL_KILL(0xC8A0FF, 20, "soul"),
        SOUL_THROW(0xC8A0FF, 14, "throw"), RASAS(0xFF7020, 20, "heat"), BORG(0xB8E8FF, 240, "borg"), INFIGAR(0xFF6010, 26, "palm"), SCHOOL(0xA08CFF, 22, "school"),
        PARADOX_SLOW(0xB070FF, 40, "time"), PARADOX_LOCK(0xD8C8FF, 40, "time"), PARADOX_SPEED(0xFFE080, 30, "time"), PARADOX_STOP(0xD8C8FF, 50, "time"), PARADOX_FORK(0xC090FF, 36, "time"),
        PARADOX_CLOCK(0xFFE8A0, 30, "time"), PARADOX_MISSING(0xFFC8FF, 44, "time"), CAT_LEAP(0xFFD36A, 16, null), CAT_SPEAK(0xFFD36A, 24, null), CAT_FORM(0xFFD36A, 40, null),
        TWILIGHT(0xB0407A, 50, "dread");

        public final int color, ticks;
        public final String sound;

        Kind(int color, int ticks, String sound) {
            this.color = 0xFF000000 | color;
            this.ticks = ticks;
            this.sound = sound;
        }

        public static Kind byId(long id) { return id >= 0 && id < values().length ? values()[(int) id] : PETAL; }
    }

    public static final String[] SOUNDS = {"petal", "crack", "wisp", "ash", "orb", "burst", "spectre", "chill", "soul", "throw", "heat", "borg", "palm", "school", "time", "dread"};

    public static void send(ServerLevel level, Kind k, Vec3 from, Vec3 to, float power) { send(level, k, from, to, power, -1); }

    /** An effect that stays on {@code e}. */
    public static void follow(ServerLevel level, Kind k, Entity e, float power) {
        send(level, k, e.position(), e.position().add(0, e.getBbHeight(), 0), power, e.getId());
    }

    private static void send(ServerLevel level, Kind k, Vec3 from, Vec3 to, float power, int followId) {
        VfxSpawn.send(level, new VfxPayload(VfxShape.STAFF_MOVE.ordinal(), from, to, k.color, k.ticks, power, followId, k.ordinal()));
        if (k.sound != null) level.playSound(null, from.x, from.y, from.z, NUSounds.STAFF.get(k.sound).value(), SoundSource.PLAYERS, 0.9f, 0.94f + level.random.nextFloat() * 0.12f);
    }

    public static Vec3 chest(Entity e) { return e.position().add(0, e.getBbHeight() * 0.6, 0); }

    /** Where a cast leaves the staff: below the eyes, a little forward. */
    public static Vec3 hand(ServerPlayer p) { return p.getEyePosition().add(0, -0.35, 0).add(p.getLookAngle().scale(0.8)); }

    // ------------------------------------------------------------------ hooks of the staffs that keep their moves: each does nothing while the switch is off
    public static void school(ServerPlayer p, int school) {
        if (StaffConfig.newMoves()) send(p.serverLevel(), Kind.SCHOOL, hand(p), p.getEyePosition().add(p.getLookAngle().scale(4)), school);
    }

    public static void aura(ServerPlayer p, Kind k, float radius) {
        if (StaffConfig.newMoves()) follow(p.serverLevel(), k, p, radius);
    }

    public static void on(Entity target, Kind k) {
        if (StaffConfig.newMoves() && target.level() instanceof ServerLevel l) follow(l, k, target, 1f);
    }

    public static void leap(ServerPlayer p, Vec3 look) {
        if (StaffConfig.newMoves()) send(p.serverLevel(), Kind.CAT_LEAP, p.position(), p.position().add(look.scale(5)), 1f);
    }
}
