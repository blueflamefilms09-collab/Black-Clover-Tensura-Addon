package com.newuniverse.nusmp.book.pages15;

import com.newuniverse.nusmp.book.BookPage;
import com.newuniverse.nusmp.vfx.SpellArts;
import com.newuniverse.nusmp.vfx.SpellExtras;
import com.newuniverse.nusmp.vfx.SpellLooks;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import com.newuniverse.nusmp.vfx.WardCores;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Blast Ward, looks only: whoever is hurt by the ward sets off the core nearest to them. At most two small packets for each of the seven cores. */
public final class BlastWard {
    private BlastWard() {}

    static BookPage.Cast ward(BookPage.Cast page) {
        return (b, i, p, mode) -> {
            if (!page.cast(b, i, p, mode)) return false;
            i.getOrCreateTag().putLong("WardUntil", p.level().getGameTime() + WardCores.TICKS);
            i.getOrCreateTag().putInt("WardGone", 0);
            return true;
        };
    }

    public static void struck(ManasSkillInstance i, ServerPlayer p, LivingEntity by, int color) {
        var tag = i.getOrCreateTag();
        int left = (int) Math.min(WardCores.TICKS, tag.getLong("WardUntil") - p.level().getGameTime()), gone = tag.getInt("WardGone");
        if (left <= 16 || left >= WardCores.TICKS) return;                                      // over, or the cores burn out by themselves
        int core = WardCores.nearest(gone, Math.atan2(by.getZ() - p.getZ(), by.getX() - p.getX()), WardCores.TICKS - left);
        SpellArts.Cast cast = SpellArts.of("book_explosion", "blast_ward", p.getYRot());
        if (core < 0 || cast == null) return;
        gone |= 1 << core;
        tag.putInt("WardGone", gone);
        int packed = WardCores.pack(gone, core);
        SpellArts.during(cast, () -> {
            VfxSpawn.stop(p.serverLevel(), cast, p.position(), p, color);
            SpellExtras.send(p.serverLevel(), SpellLooks.ZONE, p.position(), p.position().add(0, 1, 0), packed, left, 1, p);
            return true;
        });
    }
}
