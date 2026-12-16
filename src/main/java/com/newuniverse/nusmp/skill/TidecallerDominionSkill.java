package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.rules.TidecallerRules;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Tidecaller's Dominion (Wavecaller Adept, Unique, docs/gacha/follower_skills_spec.md). The Veldanava shape: ONE Tensura toggle switches all five passives on and off together, and the mode wheel
 * holds the six actives (Wave Lash, Tidal Barrier, Riptide Dash, Maelstrom, Tsunami Call, Pearl Salvo).
 * <ul>
 * <li>Passives (toggle ON, one pass a second, at most {@link TidecallerRules#SCAN_FOES} foes touched): <b>Tidal Blood</b> Regeneration, <b>Sea's Embrace</b> Water Breathing (+ Dolphin's Grace in water),
 *     <b>Coral Skin</b> Resistance, <b>Wave Reading</b> Night Vision and Glowing on foes within 16 blocks, <b>Undertow Aura</b> Slowness on foes within 6 blocks. Modelled on Tensura's regeneration, water breathing,
 *     resistance and slow skills but built from plain effects that always expire a few seconds after the toggle goes off (nothing to clean up on logout or death).</li>
 * <li>Actives: server decides aim, damage, cost and cooldown; each sends ONE budgeted effect packet (Pearl Salvo up to four). Caps: {@link TidecallerRules#MAX_HITS} damage calls per press.</li>
 * </ul>
 * The toggle drains {@link TidecallerRules#DRAIN_PER_SECOND} magicules a second (server setting {@code adeptDrain}, 0 = free) and switches itself off when you run dry.
 * Behind the server setting {@code wavelash.adeptEnabled}. State is the skill instance only (keyed to the player by the game), no statics.
 */
public class TidecallerDominionSkill extends NUSkill {
    static final SkillText TEXT = SkillText.of("tidecallers_dominion", "Tidecaller's Dominion",
            "The sea answers you. One toggle wakes five passives together: Tidal Blood (regeneration), Sea's Embrace (water breathing, swimming grace), Coral Skin (resistance), Wave Reading (night sight and a glow on foes nearby) and Undertow Aura (foes close to you are slowed). Six actives wait on the wheel: Wave Lash, Tidal Barrier, Riptide Dash, Maelstrom, Tsunami Call and Pearl Salvo.");

    public TidecallerDominionSkill() { super(SkillType.UNIQUE, TEXT, false); }

    // ---------------------------------------------------------------- the wheel
    @Override public int getModes(ManasSkillInstance i) { return TidecallerRules.MODES; }
    @Override public int nextMode(LivingEntity e, ManasSkillInstance i, int mode, boolean reverse) { return TidecallerRules.nextMode(mode, reverse); }
    @Override public String getModeId(ManasSkillInstance i, int mode) { return "tidecaller." + TidecallerRules.IDS[TidecallerRules.mode(mode)]; }

    @Override
    public Component getModeName(ManasSkillInstance i, int mode) {
        int m = TidecallerRules.mode(mode);
        return SkillMsg.mode("tidecaller." + TidecallerRules.IDS[m], TidecallerRules.NAMES[m]);
    }

    // ---------------------------------------------------------------- the one toggle: the five passives
    @Override public boolean canBeToggled(ManasSkillInstance i, LivingEntity e) { return true; }
    @Override public boolean canTick(ManasSkillInstance i, LivingEntity e) { return true; }

    @Override
    public void onToggleOn(ManasSkillInstance i, LivingEntity e) {
        if (!(e instanceof ServerPlayer p)) return;
        if (!NUConfig.ADEPT_ENABLED.get()) { i.setToggled(false); return; }
        p.displayClientMessage(Component.literal("Tidecaller's Dominion: the sea answers.").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), true);
        try {
            VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.WAVE_AURA, p, p.position(), 0xFF4FC3E8, 30, 1.0f);
        } catch (RuntimeException | LinkageError ignored) {
            // cosmetic only
        }
    }

    @Override
    public void onToggleOff(ManasSkillInstance i, LivingEntity e) {
        if (e instanceof ServerPlayer p) p.displayClientMessage(Component.literal("Tidecaller's Dominion: the sea rests.").withStyle(ChatFormatting.GRAY), true);
    }

    @Override
    public void onTick(ManasSkillInstance i, LivingEntity e) {
        if (!i.isToggled() || !(e instanceof ServerPlayer p) || !p.isAlive() || p.tickCount % TidecallerRules.PASSIVE_PERIOD != 0) return;
        if (!NUConfig.ADEPT_ENABLED.get()) return;
        boolean mastered = i.isMastered(p);
        double upkeep = TidecallerRules.drain(NUConfig.ADEPT_DRAIN.get(), NUConfig.ADEPT_COST_SCALE.get(), mastered);
        if (upkeep > 0 && !p.isCreative() && !SkillUtil.spendMagicules(p, upkeep)) {          // the sea asks a price each second; dry = it rests
            i.setToggled(false);
            i.markDirty();
            onToggleOff(i, p);
            return;
        }
        int amp = TidecallerRules.passiveAmp(mastered), t = TidecallerRules.PASSIVE_TICKS;
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, t, amp, true, false));                  // Tidal Blood
        p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, t, 0, true, false));                 // Sea's Embrace
        if (p.isInWater()) p.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, t, 0, true, false));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, t, amp, true, false));             // Coral Skin
        p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, true, false));                  // Wave Reading (longer than 200 so it never flickers)
        Vec3 at = p.position();
        int touched = 0;
        for (LivingEntity foe : SkillTargets.foes(p, at, TidecallerRules.SIGHT_RADIUS)) {
            if (touched++ >= TidecallerRules.SCAN_FOES) break;
            foe.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, true, false));                    // Wave Reading: the foes show through walls
            if (foe.distanceToSqr(at) <= TidecallerRules.AURA_RADIUS * TidecallerRules.AURA_RADIUS)
                foe.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, true, false));      // Undertow Aura
        }
    }

    // ---------------------------------------------------------------- the actives
    @Override
    public void onPressed(ManasSkillInstance i, LivingEntity e, int key, int modeIn) {
        if (!(e instanceof ServerPlayer p) || !p.isAlive()) return;
        int mode = TidecallerRules.mode(modeIn);
        if (!NUConfig.ADEPT_ENABLED.get()) { SkillUtil.fail(p, SkillMsg.t("adept.off", "The Wavecaller Adept's skills are switched off on this server.")); return; }
        if (i.onCoolDown(mode)) { SkillUtil.fail(p, SkillMsg.t("tidecaller.cooldown", "%s is on cooldown.", TidecallerRules.NAMES[mode])); return; }
        if (mode == TidecallerRules.SALVO && SkillTargets.foes(p, p.position(), TidecallerRules.range(mode, i.isMastered(p))).stream().noneMatch(p::hasLineOfSight)) {
            SkillUtil.fail(p, SkillMsg.t("tidecaller.nofoe", "No foe in sight for the pearls."));   // checked before paying: no price for nothing
            return;
        }
        if (!pay(i, p, mode, TidecallerRules.cost(mode, NUConfig.ADEPT_COST_SCALE.get()))) return;
        boolean mastered = i.isMastered(p);
        boolean did = switch (mode) {
            case TidecallerRules.LASH -> { WaveLashSkill.lash(this, i, p); yield true; }
            case TidecallerRules.BARRIER -> barrier(p, mastered);
            case TidecallerRules.DASH -> dash(p, mastered);
            case TidecallerRules.MAELSTROM -> maelstrom(i, p, mastered);
            case TidecallerRules.TSUNAMI -> tsunami(i, p, mastered);
            default -> salvo(i, p, mastered);
        };
        if (!did) return;
        cooldown(i, mode, TidecallerRules.cooldownTicks(mode, mastered));
        grow(i, p, 1);
    }

    private static double dmg(int mode, boolean mastered) {
        return TidecallerRules.damage(mode, NUConfig.WAVE_LASH_DAMAGE.get(), NUConfig.ADEPT_DAMAGE_SCALE.get(), mastered);
    }

    private static void fx(ServerLevel level, VfxShape shape, Vec3 from, Vec3 to, int ticks, float power) {
        try {
            VfxSpawn.send(level, shape, from, to, 0xFF4FC3E8, ticks, power);
        } catch (RuntimeException | LinkageError ignored) {
            // cosmetic only
        }
    }

    private static void soak(LivingEntity e, int ticks) { e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 1, false, true)); }

    private static void shove(LivingEntity e, Vec3 dir, double force, double up) {
        e.setDeltaMovement(e.getDeltaMovement().add(dir.x * force, up, dir.z * force));
        e.hurtMarked = true;
    }

    /** Tidal Barrier: an absorption shell, a burst of Resistance and the foes right next to you pushed off. */
    private static boolean barrier(ServerPlayer p, boolean mastered) {
        p.setAbsorptionAmount(Math.max(p.getAbsorptionAmount(), TidecallerRules.barrierAbsorb(mastered)));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 1, false, true));
        int n = 0;
        for (LivingEntity foe : SkillTargets.foes(p, p.position(), 3.5)) {
            if (n++ >= TidecallerRules.MAX_HITS) break;
            Vec3 away = foe.position().subtract(p.position());
            shove(foe, away.lengthSqr() < 1e-6 ? p.getViewVector(1f) : away.normalize(), 0.7, 0.15);
        }
        try {
            VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.WAVE_BARRIER, p, p.position(), 0xFF4FC3E8, 40, 3.0f);
        } catch (RuntimeException | LinkageError ignored) {
            // cosmetic only
        }
        SkillFx.sound(p.serverLevel(), p.position(), SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, 1.0F, 0.8F);
        return true;
    }

    /** Riptide Dash: a fast surge along your look, stopped by blocks, soaking foes in the way; you take no fall damage from it. */
    private static boolean dash(ServerPlayer p, boolean mastered) {
        double range = TidecallerRules.range(TidecallerRules.DASH, mastered);
        Vec3 from = p.position().add(0, 1.0, 0);
        Vec3 to = DMUtil.lookPoint(p, range);
        Vec3 dir = to.subtract(p.getEyePosition());
        if (dir.lengthSqr() < 1.0) return false;
        dir = dir.normalize();
        p.setDeltaMovement(dir.scale(mastered ? 2.0 : 1.6).add(0, 0.15, 0));
        p.hurtMarked = true;
        p.resetFallDistance();
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, false, false));
        int n = 0;
        for (LivingEntity foe : SkillTargets.foesAlong(p, from, to, 1.5)) {
            if (n++ >= TidecallerRules.MAX_HITS) break;
            soak(foe, 50);
        }
        fx(p.serverLevel(), VfxShape.WAVE_DASH, from, to, 14, 1.0f);
        SkillFx.sound(p.serverLevel(), p.position(), SoundEvents.PLAYER_SWIM, 1.0F, 0.7F);
        return true;
    }

    /** Maelstrom: a whirlpool where you look: foes within 5 blocks are dragged to its centre, hurt and soaked. */
    private static boolean maelstrom(ManasSkillInstance instance, ServerPlayer p, boolean mastered) {
        Vec3 centre = DMUtil.lookPoint(p, TidecallerRules.range(TidecallerRules.MAELSTROM, mastered));
        double d = dmg(TidecallerRules.MAELSTROM, mastered);
        int n = 0;
        for (LivingEntity foe : SkillTargets.foes(p, centre, 5.0)) {
            if (n++ >= TidecallerRules.MAX_HITS) break;
            SkillDamage.hit(p, foe, d, masteryFrac(instance), SkillDamage.Kind.MAGIC, instance);
            Vec3 pull = centre.subtract(foe.position());
            if (pull.lengthSqr() > 0.04) shove(foe, pull.normalize(), 0.6, 0.1);
            soak(foe, 60);
        }
        fx(p.serverLevel(), VfxShape.WAVE_MAELSTROM, centre, centre, 40, 5.0f);
        SkillFx.sound(p.serverLevel(), centre, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, 1.0F, 0.8F);
        return true;
    }

    /** Tsunami Call: a wall of water sweeps forward from you, hitting everything in a lane 5 blocks wide and throwing it ahead. */
    private static boolean tsunami(ManasSkillInstance instance, ServerPlayer p, boolean mastered) {
        Vec3 look = p.getViewVector(1f);
        Vec3 flat = new Vec3(look.x, 0, look.z);
        if (flat.lengthSqr() < 1e-4) flat = new Vec3(0, 0, 1);
        flat = flat.normalize();
        Vec3 start = p.position().add(flat.scale(1.0)), end = p.position().add(flat.scale(TidecallerRules.range(TidecallerRules.TSUNAMI, mastered)));
        double d = dmg(TidecallerRules.TSUNAMI, mastered);
        int n = 0;
        for (LivingEntity foe : SkillTargets.foesAlong(p, start, end, 2.5)) {
            if (n++ >= TidecallerRules.MAX_HITS) break;
            SkillDamage.hit(p, foe, d, masteryFrac(instance), SkillDamage.Kind.MAGIC, instance);
            shove(foe, flat, 1.0, 0.35);
            soak(foe, 60);
        }
        fx(p.serverLevel(), VfxShape.WAVE_TSUNAMI, start, end, 24, 1.0f);
        SkillFx.sound(p.serverLevel(), p.position(), SoundEvents.GENERIC_SPLASH, 1.2F, 0.6F);
        return true;
    }

    /** Pearl Salvo: up to four pearls fly from your hand at the nearest foes you can see. */
    private static boolean salvo(ManasSkillInstance instance, ServerPlayer p, boolean mastered) {
        double d = dmg(TidecallerRules.SALVO, mastered);
        Vec3 hand = p.getEyePosition().add(p.getViewVector(1f).scale(0.6)).add(0, -0.3, 0);
        List<LivingEntity> foes = SkillTargets.foes(p, p.position(), TidecallerRules.range(TidecallerRules.SALVO, mastered));
        int sent = 0;
        for (LivingEntity foe : foes) {
            if (sent >= TidecallerRules.MAX_PACKETS - 1) break;
            if (!p.hasLineOfSight(foe)) continue;
            SkillDamage.hit(p, foe, d, masteryFrac(instance), SkillDamage.Kind.MAGIC, instance);
            fx(p.serverLevel(), VfxShape.WAVE_PEARL, hand, foe.getBoundingBox().getCenter(), 10, 1.0f);
            sent++;
        }
        if (sent == 0) { SkillUtil.fail(p, SkillMsg.t("tidecaller.nofoe", "No foe in sight for the pearls.")); return false; }
        SkillFx.sound(p.serverLevel(), p.position(), SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, 1.0F, 1.6F);
        return true;
    }
}
