package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.summon.SummonBeast;
import com.newuniverse.nusmp.skill.summon.hell.FollowerMagic;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * Why: pack file 9 lets a follower use a REAL Tensura skill for its special or awakened move ({@link FollowerMagic}, table follower_magic.json: 74 moves of 55 followers), with Tensura's own effect, aim and
 * cost. The mod gives the number: a Tensura blow of a casting follower is replaced by its normal hit times the move's power through the same power path ({@code HellBoot#onDamage}); a move of power 0 does no
 * damage. When no skill of the row exists or works, the follower uses the mod's own move as before. The follower gets a share of its owner's EP so Tensura treats it as a creature (H 1 %, D 5 %, A 15 %,
 * S 25 %) and it gives no EP when it dies. SERVER setting summonerTensuraMagic (true). Cost: one cast per follower per move wait (100 ticks or more); a casting follower runs one skill tick per tick for at most 10 s.
 */
public final class SummonerMagic {
    private SummonerMagic() {}

    private static final String K_ENERGY = "nusmp_magic_energy";

    /** The EP share of a follower of this rank (pack file 9: H 1 %, D 5 %, A 15 %, S 25 %). */
    static double share(int rank) { return rank >= 8 ? 0.25 : rank >= 7 ? 0.15 : rank >= 4 ? 0.05 : 0.01; }

    /** Starts the Tensura version of the move; true = it runs (the mod's own move is then skipped), false = use the mod's own move. */
    static boolean tryMagic(SummonBeast f, ServerPlayer owner, LivingEntity target, boolean awakened) {
        if (!NUConfig.summonerTensuraMagic() || FollowerMagic.casting(f)) return false;
        FollowerMagic.Move mv = FollowerMagic.move(f.species().id, awakened);
        if (mv == null || (mv.power() > 0 && target == null)) return false;
        try {
            var d = f.getPersistentData();
            if (!d.getBoolean(K_ENERGY)) {
                FollowerMagic.energy(f, owner, share(d.getInt(SummonerPower.K_RANK)));
                d.putBoolean(K_ENERGY, true);
            }
            return FollowerMagic.begin(f, target, mv);
        } catch (RuntimeException | LinkageError e) {
            return false;   // a skill that cannot run for a follower leaves the mod's own move in charge
        }
    }
}
