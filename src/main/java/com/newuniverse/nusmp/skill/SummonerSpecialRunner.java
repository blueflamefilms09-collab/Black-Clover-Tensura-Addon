package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.rules.SummonerRules;
import com.newuniverse.nusmp.skill.rules.SummonerSpecials;
import com.newuniverse.nusmp.skill.rules.Tier;
import com.newuniverse.nusmp.skill.rules.SummonerSpecials.Move;
import com.newuniverse.nusmp.skill.summon.SummonBeast;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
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

    public static final String K_CD = "nusmp_sp_cd", K_BURST = "nusmp_sp_burst", K_REFLECT = "nusmp_sp_reflect", K_REFLECT_UNTIL = "nusmp_sp_reflect_until", K_FORCE = "nusmp_sp_force", K_AWAKE_AT = "nusmp_sp_awake_at", K_BITES = "nusmp_sp_bites", K_REFLECT_FULL = "nusmp_sp_reflect_full", K_DOME_UNTIL = "nusmp_sp_dome", K_HOLE_UNTIL = "nusmp_sp_hole", K_FIRE_UNTIL = "nusmp_sp_fire", K_CLONE = "nusmp_sp_clone", K_STORE = "nusmp_sp_store", K_THRONE = "nusmp_sp_throne", K_KING_EGG = "nusmp_sp_king_egg", K_HALO = "nusmp_sp_halo", K_YOUNG = "nusmp_sp_young", K_EGG_CD = "nusmp_sp_egg_cd", K_STING_ID = "nusmp_sp_sting_id", K_STING_UNTIL = "nusmp_sp_sting_until", K_RION = "nusmp_sp_rion", K_RION_DONE = "nusmp_sp_rion_done", K_HX = "nusmp_sp_hx", K_HY = "nusmp_sp_hy", K_HZ = "nusmp_sp_hz";

    /** Called by the follower itself, on the server, every 10 ticks. */
    public static void tick(SummonBeast f) {
        if (!NUConfig.summonerSpecials() || !NUConfig.summonerRealFighters() || !(f.level() instanceof ServerLevel level) || f.isPerformer()) return;
        var data = f.getPersistentData();
        if (!data.contains(SummonerPower.K_RANK)) return;
        Move m = SummonerSpecials.of(f.species());
        boolean generic = m == null && com.newuniverse.nusmp.skill.rules.SummonerMoves.of(f.species()) != null;   // the 43 followers of the new set run from the move table
        if (m == null && !generic) return;
        ServerPlayer owner = SummonerPower.ownerOf(f);
        if (owner == null || !owner.isAlive() || owner.level() != level) return;
        long now = level.getGameTime();
        LivingEntity t = f.getTarget();
        boolean target = t != null && t.isAlive() && t.level() == level && SkillTargets.isFoe(owner, t);

        ongoing(f, owner, level, data, now, t, target);                     // awakened moves that last: bites, dome, black hole, fire
        SummonerMoveRunner.ongoing(f, owner, level, data, now, t, target);
        long aw = data.getLong(K_AWAKE_AT);                                 // an awakened move waits for its turn (All Awaken staggers them)
        if (aw > 0) {
            if (now < aw) return;
            data.putLong(K_AWAKE_AT, 0L);
            if (generic) SummonerMoveRunner.awakened(f, owner, level, data, now, t, target); else awakened(f, owner, level, data, now, t, target);
            return;
        }
        if (generic) { SummonerMoveRunner.special(f, owner, level, data, now, t, target); return; }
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
        boolean needsFoe = m.kind() != SummonerSpecials.Kind.NEST && m.kind() != SummonerSpecials.Kind.WARD && m.kind() != SummonerSpecials.Kind.SOAK;
        if (needsFoe && (!target || f.distanceToSqr(t) > m.range() * m.range())) return;   // a move starts only against a foe in its reach

        if (SummonerMagic.tryMagic(f, owner, target ? t : null, false)) { data.putLong(K_CD, now + m.cooldown()); return; }   // a real Tensura skill when the table has one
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
                if (t instanceof net.minecraft.world.entity.Mob stung && !com.newuniverse.nusmp.balance.BalanceLaw.isBoss(t) && data.getLong(K_STING_UNTIL) <= now) {   // a stung normal mob fights for the owner for a minute (one at a time)
                    stung.getPersistentData().putUUID(SummonerSkill.OWNER_KEY, owner.getUUID());
                    stung.setTarget(null);
                    data.putUUID(K_STING_ID, stung.getUUID());
                    data.putLong(K_STING_UNTIL, now + SummonerSpecials.STING_TICKS);
                }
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
            case SOAK -> false;   // always on: see SummonerPower#soak, nothing to start
            case NEST -> { SummonerNests.place(owner); yield true; }
            case WARD -> { SummonerWards.plant(owner, f.position(), false, SummonerSpecials.WARD_TICKS); yield true; }
            case GRANT -> {
                int n = 0;
                for (LivingEntity a : SkillTargets.alliesAround(owner, f.position(), m.range())) { a.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, SummonerSpecials.GRANT_TICKS, 0, true, true)); n++; }
                SkillFx.ring(level, f.position(), 4.0, 0xFFE860);
                yield n > 0;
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

    // ---------------------------------------------------------------- awakened moves
    /** Last Word: a falling follower uses its special move one last time (the wait is ignored). */
    static void lastWord(SummonBeast f) {
        var d = f.getPersistentData();
        d.putLong(K_CD, 0L);
        d.putLong(K_FORCE, f.level().getGameTime());
        tick(f);
    }

    /** Marks the follower so it uses its awakened move at game time {@code at}. False when its creature has none. */
    static boolean queueAwakened(Mob f, long at) {
        if (!(f instanceof SummonBeast b) || (SummonerSpecials.awakenedOf(b.species()) == null && com.newuniverse.nusmp.skill.rules.SummonerMoves.of(b.species()) == null) || !f.getPersistentData().contains(SummonerPower.K_RANK)) return false;
        f.getPersistentData().putLong(K_AWAKE_AT, Math.max(1L, at));
        return true;
    }

    /** The awakened moves of the owner's fighting followers, {@code gap} ticks apart, at most {@code max}. Returns how many were queued. */
    static int awakenAll(ServerPlayer owner, int gap, int max) {
        long now = owner.level().getGameTime();
        int i = 0;
        for (Mob m : Summons.owned(owner)) {
            if (i >= max) break;
            if (queueAwakened(m, now + (long) i * gap)) i++;
        }
        return i;
    }

    private static void awakened(SummonBeast f, ServerPlayer owner, ServerLevel level, net.minecraft.nbt.CompoundTag data, long now, LivingEntity t, boolean target) {
        SummonerSpecials.Awakened a = SummonerSpecials.awakenedOf(f.species());
        if (a == null) return;
        if (SummonerMagic.tryMagic(f, owner, target ? t : null, true)) return;
        switch (a.kind()) {
            case INSTANT_KILL -> {
                if (!target || f.distanceToSqr(t) > a.range() * a.range()) return;
                boolean weak = !com.newuniverse.nusmp.balance.BalanceLaw.isBoss(t) && !(t instanceof net.minecraft.world.entity.player.Player) && t.getHealth() <= t.getMaxHealth() * SummonerSpecials.INSTANT_KILL_BELOW;
                if (weak) SummonerPower.finish(f, owner, t);
                else SummonerPower.special(f, owner, t, a.mult());
                SkillFx.beam(level, f.getEyePosition(), t.getBoundingBox().getCenter(), false);
            }
            case NINE_BITES -> { if (target && f.distanceToSqr(t) <= a.range() * a.range()) data.putInt(K_BITES, SummonerSpecials.NINE); }
            case TOTAL_REFLECT -> { data.putLong(K_REFLECT_FULL, now + a.ticks()); SkillFx.burst(level, f.position().add(0, f.getBbHeight() * 0.5, 0), true, 10, 0.5); }
            case THRONE -> {
                if (data.getBoolean(K_CLONE)) return;   // a throne's twin never makes another
                int clones = 0;
                for (Mob m : Summons.owned(owner)) if (m.getPersistentData().getBoolean(K_CLONE)) clones++;
                if (clones >= SummonerSpecials.MAX_CLONES || Summons.owned(owner).size() >= NUConfig.summonerMaxActive()) return;
                data.putLong(K_THRONE, now + a.ticks());   // as a King, Hatch lays one young every 10 s while the throne stands
                Mob twin = Summons.throne(owner, f, a.ticks());
                if (twin != null) SkillFx.ring(level, f.position(), 3.0, 0xFFE860);
            }
            case DOME -> { data.putLong(K_DOME_UNTIL, now + a.ticks()); SkillFx.ring(level, f.position(), a.range(), 0x58B8E8); }
            case BLACK_HOLE -> {
                if (!target) return;
                data.putLong(K_HOLE_UNTIL, now + a.ticks());
                data.putDouble(SummonerMoveRunner.K_HOLE_R, 12.0);
                data.putDouble(K_HX, t.getX()); data.putDouble(K_HY, t.getY()); data.putDouble(K_HZ, t.getZ());
                SkillFx.ring(level, t.position(), a.range(), 0x7040B0);
            }
            case CURSE -> {
                int n = 0;
                for (LivingEntity e : SkillTargets.foes(owner, f.position(), a.range())) {
                    if (n++ >= SkillTargets.MAX_FOES) break;
                    int ticks = com.newuniverse.nusmp.balance.BalanceLaw.isBoss(e) ? SummonerSpecials.PIN_BOSS_TICKS : SummonerSpecials.PIN_TICKS;
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 9));
                    e.setDeltaMovement(0, Math.min(0, e.getDeltaMovement().y), 0);
                }
                SkillFx.ring(level, f.position(), a.range(), 0x601020);
            }
            case FIRE_OF_RAGE -> { data.putLong(K_FIRE_UNTIL, now + a.ticks()); SkillFx.ring(level, f.position(), 6.0, 0xFF7038); }
            case STORE_BEAM -> {                                            // Rocanel: the whole store goes out as a 24-block beam
                double hit = Math.max(1.0e-3, f.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE));
                double limit = hit * SummonerSpecials.STORE_LIMIT_MULT;
                double mult = SummonerSpecials.beam(data.getDouble(K_STORE), limit) / hit;
                if (mult <= 0.0) return;
                data.putDouble(K_STORE, 0.0);
                Vec3 from = f.getEyePosition(), to = from.add(f.getLookAngle().scale(a.range()));
                int n = 0;
                for (LivingEntity e : SkillTargets.foesAlong(owner, from, to, 1.5)) { if (n++ >= SummonerSpecials.MAX_TARGETS) break; SummonerPower.special(f, owner, e, mult); }
                SkillFx.beam(level, from, to, true);
            }
            case HOMING -> { int n = SummonerNests.homing(owner); if (n > 0) SkillFx.ring(level, owner.position(), 4.0, 0xC8E0FF); }
            case GOLD_WARD -> SummonerWards.plant(owner, f.position(), true, a.ticks());
            case JUDGEMENT -> {
                int n = 0;
                for (LivingEntity e : SkillTargets.foes(owner, f.position(), a.range())) {
                    if (n++ >= SummonerSpecials.MAX_TARGETS) break;
                    SummonerPower.special(f, owner, e, a.mult());
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, a.ticks(), 9));
                }
                SkillFx.ring(level, f.position(), a.range(), 0xFFE860);
            }
        }
    }

    /** The parts of an awakened move that last, run once per ten ticks. */
    private static void ongoing(SummonBeast f, ServerPlayer owner, ServerLevel level, net.minecraft.nbt.CompoundTag data, long now, LivingEntity t, boolean target) {
        if (data.getLong(K_STING_UNTIL) > 0) {                                // Hatch's needle: the stung mob fights the foe Hatch fights, for a minute
            net.minecraft.world.entity.Entity e = level.getEntity(data.getUUID(K_STING_ID));
            if (e instanceof net.minecraft.world.entity.Mob stung && stung.isAlive() && data.getLong(K_STING_UNTIL) > now) { if (target) stung.setTarget(t); else if (stung.getTarget() == owner) stung.setTarget(null); }
            else {
                if (e != null) e.getPersistentData().remove(SummonerSkill.OWNER_KEY);
                data.putLong(K_STING_UNTIL, 0L);
            }
        }
        if (f.species() == com.newuniverse.nusmp.skill.rules.SummonSpecies.HATCH && target && !data.getBoolean(K_YOUNG) && now >= data.getLong(K_EGG_CD) && data.contains(SummonerPower.K_RANK)) {
            data.putLong(K_EGG_CD, now + SummonerSpecials.EGG_WAIT_TICKS);   // Egg Laying: up to 6 small young, never more than the server's limit
            Summons.eggs(owner, f);
        }
        if (f.species() == com.newuniverse.nusmp.skill.rules.SummonSpecies.HATCH && Summons.commandOf(f) == SummonerRules.CMD_KING && data.getLong(K_THRONE) > now && now >= data.getLong(K_KING_EGG) && !data.getBoolean(K_YOUNG)) {
            data.putLong(K_KING_EGG, now + 200L);
            Summons.eggs(owner, f, 1, SummonerSpecials.EGGS * 2);
        }
        if (f.species() == com.newuniverse.nusmp.skill.rules.SummonSpecies.MERUS && now >= data.getLong(K_HALO) && (target || owner.tickCount - owner.getLastHurtByMobTimestamp() < 100) && data.contains(SummonerPower.K_TIER)) {
            data.putLong(K_HALO, now + 400L);   // Angel's Halo: while the owner is busy, Merus casts the Insect or Fish card by himself (free)
            Tier tier = Tier.values()[Math.max(0, Math.min(Tier.values().length - 1, data.getInt(SummonerPower.K_TIER)))];
            if (!SkillTargets.foes(owner, owner.position(), 16.0).isEmpty()) SummonerCanon.insect(owner, tier); else SummonerCanon.fish(owner, tier);
        }
        long rion = data.getLong(K_RION);
        if (rion > 0) rion(f, owner, level, data, now, rion, t, target);
        int bites = data.getInt(K_BITES);
        if (bites > 0) {
            if (target && f.distanceToSqr(t) <= 36.0) {
                int n = Math.min(SummonerSpecials.BITES_PER_RUN, bites);
                for (int i = 0; i < n; i++) { t.invulnerableTime = 0; SummonerPower.special(f, owner, t, 1.2); }   // each bite lands, the foe's own hit frames are skipped for this move only
                data.putInt(K_BITES, bites - n);
            } else data.putInt(K_BITES, 0);
        }
        if (data.getLong(K_DOME_UNTIL) > now) {                              // Genbu's dome: projectiles from outside the owner's side are removed
            for (net.minecraft.world.entity.projectile.Projectile p : level.getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class, f.getBoundingBox().inflate(8.0),
                    pr -> pr.distanceToSqr(f) <= 64.0 && !(pr.getOwner() != null && (pr.getOwner() == owner || SkillTargets.isOwnedBy(pr.getOwner(), owner.getUUID()))))) p.discard();
        }
        if (data.getLong(K_HOLE_UNTIL) > now) {                              // Ellie's black hole: foes are pulled in, hit once a second
            net.minecraft.world.phys.Vec3 c = new net.minecraft.world.phys.Vec3(data.getDouble(K_HX), data.getDouble(K_HY), data.getDouble(K_HZ));
            int n = 0;
            for (LivingEntity e : SkillTargets.foes(owner, c, data.getDouble(SummonerMoveRunner.K_HOLE_R) > 0 ? data.getDouble(SummonerMoveRunner.K_HOLE_R) : 12.0)) {
                if (n++ >= SummonerSpecials.MAX_TARGETS) break;
                net.minecraft.world.phys.Vec3 pull = c.subtract(e.position()).scale(0.12);
                e.push(pull.x, 0.0, pull.z);
                e.hurtMarked = true;
                if ((now / 10) % 2 == 0) SummonerPower.special(f, owner, e, 1.0);
            }
        }
        if (data.getLong(K_FIRE_UNTIL) > now) {                              // Dradra's Fire of Rage: 0.75x every half second in front of it, nothing burns but creatures
            net.minecraft.world.phys.Vec3 look = f.getLookAngle().multiply(1, 0, 1);
            int n = 0;
            for (LivingEntity e : SkillTargets.foes(owner, f.position(), 16.0)) {
                if (n >= SummonerSpecials.MAX_TARGETS) break;
                net.minecraft.world.phys.Vec3 to = e.position().subtract(f.position()).multiply(1, 0, 1);
                if (look.lengthSqr() > 1.0e-4 && to.lengthSqr() > 1.0e-4 && to.normalize().dot(look.normalize()) < 0.5) continue;
                n++;
                if (SummonerPower.special(f, owner, e, 0.75)) e.igniteForSeconds(6);
            }
        }
    }

    /** Descent of Rion: five parts open one after the other, 8 seconds apart, over the 45 seconds the God stays. */
    private static void rion(SummonBeast f, ServerPlayer owner, ServerLevel level, net.minecraft.nbt.CompoundTag data, long now, long start, LivingEntity t, boolean target) {
        int phase = (int) ((now - start) / 160L);
        if (phase < 0 || phase > 4 || phase < data.getInt(K_RION_DONE)) return;
        data.putInt(K_RION_DONE, phase + 1);
        switch (phase) {
            case 0 -> { if (target) { SummonerPower.special(f, owner, t, 12.0); SkillFx.beam(level, f.getEyePosition(), t.getBoundingBox().getCenter(), false); } }   // right arm: a strike of 12x
            case 1 -> { for (LivingEntity a : SkillTargets.alliesAround(owner, f.position(), 24.0)) a.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160, 2, true, true)); }   // left arm: a shield for the allies
            case 2 -> {                                                     // legs: a shock wave
                int n = 0;
                for (LivingEntity e : SkillTargets.foes(owner, f.position(), 12.0)) {
                    if (n++ >= SummonerSpecials.MAX_TARGETS) break;
                    SummonerPower.special(f, owner, e, 4.0);
                    Vec3 away = e.position().subtract(f.position()).multiply(1, 0, 1);
                    if (away.lengthSqr() > 1.0e-4) { away = away.normalize().scale(1.0); e.push(away.x, 0.4, away.z); e.hurtMarked = true; }
                }
                SkillFx.ring(level, f.position(), 12.0, 0xFFE860);
            }
            case 3 -> { for (LivingEntity a : SkillTargets.alliesAround(owner, f.position(), 24.0)) a.heal(a.getMaxHealth() * 0.3f); }   // torso: heals
            default -> {                                                    // head: a light beam of 20x
                Vec3 from = f.getEyePosition(), to = from.add(f.getLookAngle().scale(32.0));
                int n = 0;
                for (LivingEntity e : SkillTargets.foesAlong(owner, from, to, 1.5)) { if (n++ >= SummonerSpecials.MAX_TARGETS) break; SummonerPower.special(f, owner, e, 20.0); }
                SkillFx.beam(level, from, to, false);
            }
        }
    }

    /** Admin: every follower of this owner is ready again at once. Returns how many. */
    static int resetCooldowns(ServerPlayer owner) {
        int n = 0;
        for (var m : Summons.owned(owner)) { m.getPersistentData().putLong(K_CD, 0L); n++; }
        return n;
    }
}
