package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.rules.SummonerSpecials;
import com.newuniverse.nusmp.skill.rules.SummonerSpecials.Move;
import com.newuniverse.nusmp.skill.summon.SummonBeast;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Why: file 2 of the Summoner pack gives each follower a special move it uses by itself in a fight ({@link SummonerSpecials}). This is the server-side runner: a follower calls {@link #tick} once every
 * ten ticks (each at its own phase), it checks its wait, its target and its owner, and runs its move. Every hit goes through {@link SummonerPower#special}, so the numbers are the pack's (rank, command,
 * BalanceLaw, swarm share). Nothing is spawned and no block is changed; effects on blocks are never made (a fire cone only sets creatures alight).
 * Cost (rule 11): a follower with no special, or one still waiting, does a few field reads per ten ticks. A move that fires runs at most one entity query and touches at most
 * {@link SummonerSpecials#MAX_TARGETS} foes (the Genbu guard at most 24 allies), and waits 100 ticks or more, so 16 followers cost about 2 moves a second at the very worst.
 * SERVER setting summonerSpecials (true); false = followers only use their normal blow.
 */
public final class SummonerSpecialRunner {
    private SummonerSpecialRunner() {}

    public static final String K_CD = "nusmp_sp_cd", K_BURST = "nusmp_sp_burst", K_REFLECT = "nusmp_sp_reflect", K_REFLECT_UNTIL = "nusmp_sp_reflect_until", K_FORCE = "nusmp_sp_force";

    /** Called by the follower itself, on the server, every 10 ticks. */
    public static void tick(SummonBeast f) {
        if (!NUConfig.summonerSpecials() || !NUConfig.summonerRealFighters() || !(f.level() instanceof ServerLevel level) || f.isPerformer()) return;
        var data = f.getPersistentData();
        if (!data.contains(SummonerPower.K_RANK)) return;
        Move m = SummonerSpecials.of(f.species());
        if (m == null) return;
        ServerPlayer owner = SummonerPower.ownerOf(f);
        if (owner == null || !owner.isAlive() || owner.level() != level) return;
        long now = level.getGameTime();
        LivingEntity t = f.getTarget();
        boolean target = t != null && t.isAlive() && t.level() == level && SkillTargets.isFoe(owner, t);

        int burst = data.getInt(K_BURST);                                   // a bite series that is running
        if (burst > 0) {
            if (target && f.distanceToSqr(t) <= 36.0) { SummonerPower.special(f, owner, t, m.mult()); data.putInt(K_BURST, burst - 1); }
            else data.putInt(K_BURST, 0);
            return;
        }
        long force = data.getLong(K_FORCE);                                 // All Awaken: use the move now, ignoring the wait
        boolean forced = force > 0 && now >= force;
        if (force > 0 && !forced) return;
        if (forced) data.putLong(K_FORCE, 0L);
        if (!forced && !SummonerSpecials.ready(now, data.getLong(K_CD))) return;
        if (!target || f.distanceToSqr(t) > m.range() * m.range()) return;  // a move starts only against a foe in its reach

        boolean used = switch (m.kind()) {
            case TRIPLE_BITE -> {
                if (f.distanceToSqr(t) > 25.0) yield false;
                SummonerPower.special(f, owner, t, m.mult());
                data.putInt(K_BURST, SummonerSpecials.BITES - 1);
                yield true;
            }
            case NEEDLE -> {
                if (!SummonerPower.special(f, owner, t, m.mult())) yield false;
                t.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
                SkillFx.beam(level, f.getEyePosition(), t.getBoundingBox().getCenter(), false);
                yield true;
            }
            case NAIL -> {
                if (!SummonerPower.special(f, owner, t, m.mult())) yield false;
                SkillFx.beam(level, f.getEyePosition(), t.getBoundingBox().getCenter(), true);   // walls do not stop it: the line is drawn, no ray is cast
                yield true;
            }
            case GRAVITY -> {
                List<LivingEntity> foes = SkillTargets.foes(owner, t.position(), m.range());
                int n = 0;
                for (LivingEntity e : foes) {
                    if (n++ >= SummonerSpecials.MAX_TARGETS) break;
                    SummonerPower.special(f, owner, e, m.mult());
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
                    e.setDeltaMovement(e.getDeltaMovement().x, Math.min(e.getDeltaMovement().y, -0.8), e.getDeltaMovement().z);   // grounds a flyer
                }
                SkillFx.ring(level, t.position(), m.range(), 0xC8A0FF);
                yield n > 0;
            }
            case FIRE_CONE -> {
                Vec3 dir = t.position().subtract(f.position()).multiply(1, 0, 1);
                if (dir.lengthSqr() < 1.0e-4) yield false;
                dir = dir.normalize();
                int n = 0;
                for (LivingEntity e : SkillTargets.foes(owner, f.position(), m.range())) {
                    if (n >= SummonerSpecials.MAX_TARGETS) break;
                    Vec3 to = e.position().subtract(f.position()).multiply(1, 0, 1);
                    if (to.lengthSqr() > 1.0e-4 && to.normalize().dot(dir) < 0.5) continue;
                    n++;
                    if (SummonerPower.special(f, owner, e, m.mult())) e.igniteForSeconds(6);
                }
                SkillFx.ring(level, f.position(), m.range() * 0.5, 0xFF7038);
                yield n > 0;
            }
            case GROUND_SHRINK_GALE -> {
                Vec3 from = f.position(), to = t.position();
                double dist = from.distanceTo(to);
                if (dist > 3.0) {                                           // Ground Shrink: a dash up to 16 blocks to just in front of the foe
                    Vec3 dest = to.subtract(to.subtract(from).normalize().scale(1.6));
                    if (level.noCollision(f, f.getBoundingBox().move(dest.subtract(from)))) { f.teleportTo(dest.x, to.y, dest.z); f.getNavigation().stop(); }
                }
                int n = 0;
                for (LivingEntity e : SkillTargets.foesAlong(owner, from, to, 1.5)) {   // Gale: 2x to up to 5 foes in the line
                    if (n++ >= SummonerSpecials.GALE_FOES) break;
                    SummonerPower.special(f, owner, e, m.mult());
                }
                SkillFx.beam(level, from.add(0, 0.8, 0), to.add(0, 0.8, 0), false);
                yield true;
            }
            case REFLECT -> {
                data.putInt(K_REFLECT, SummonerSpecials.REFLECT_HITS);
                data.putLong(K_REFLECT_UNTIL, now + SummonerSpecials.REFLECT_TICKS);
                SkillFx.burst(level, f.position().add(0, f.getBbHeight() * 0.5, 0), false, 6, 0.4);
                yield true;
            }
            case TEAM_GUARD -> {
                int n = 0;
                for (LivingEntity a : SkillTargets.alliesAround(owner, f.position(), m.range())) {
                    a.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, SummonerSpecials.GUARD_TICKS, 0, true, true));   // level 0 = 20 % less damage
                    n++;
                }
                SkillFx.ring(level, f.position(), 4.0, 0x58B8E8);
                yield n > 0;
            }
        };
        if (used) data.putLong(K_CD, now + (SummonerArts.inTerritory(owner, f) ? (long) (m.cooldown() * com.newuniverse.nusmp.skill.rules.SummonerArtRules.TERRITORY_COOLDOWN) : m.cooldown()));   // King's Territory: specials twice as fast
    }

    /** Admin: every follower of this owner is ready again at once. Returns how many. */
    static int resetCooldowns(ServerPlayer owner) {
        int n = 0;
        for (var m : Summons.owned(owner)) { m.getPersistentData().putLong(K_CD, 0L); n++; }
        return n;
    }
}
