package com.newuniverse.nusmp.vfx;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Effects a page sends only for its new look ({@link SpellArts}). A client that keeps the old look shows nothing of them; a page without a line in spell_arts.txt sends nothing. */
public final class SpellExtras {
    private SpellExtras() {}

    /** {@code part} of {@link SpellLooks}. Goes through the budget of {@link VfxSpawn#send(ServerLevel, VfxPayload)} and to nearby players only. {@code by} cast it: a drawing that shows the caster ({@code MagicArt.caster}) finds them by it. */
    public static void send(ServerLevel level, int part, Vec3 from, Vec3 to, int color, int ticks, float power, Entity follow) { send(level, part, from, to, color, ticks, power, follow, follow); }
    public static void send(ServerLevel level, int part, Vec3 from, Vec3 to, int color, int ticks, float power, Entity follow, Entity by) {
        SpellArts.Cast cast = SpellArts.now();
        if (cast == null) return;
        VfxSpawn.send(level, new VfxPayload(VfxShape.PAINT_TRAIL.ordinal(), from, to, color, ticks, power, follow == null ? -1 : follow.getId(), SpellArts.tag(cast, part | SpellLooks.EXTRA, by == null ? level.random.nextLong() : SpellLooks.by(by.getId(), level.random.nextLong()))));
    }
}
