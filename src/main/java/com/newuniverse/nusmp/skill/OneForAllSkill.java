package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.ofa.OfaBoot;
import com.newuniverse.nusmp.skill.ofa.OfaRules;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * One For All (Unique, docs/owner/mha/one_for_all), first piece: the power percentage, Full Cowl and the Smash. Blackwhip is in {@link OfaWhip}, Float in {@link OfaFloat}, Danger Sense in {@link OfaSense}, Smokescreen in {@link OfaSmoke}, Fa Jin in {@link OfaFaJin}, Gearshift in {@link OfaGear}; the rest, the evolved form, the screen and passing it on are not built yet.
 * All decided on the server; a press is at most one search and {@value #MOST} hits.
 */
public class OneForAllSkill extends NUSkill {
    static final SkillText TEXT = SkillText.of("one_for_all", "One For All",
            "Unique. Stockpiled strength. Tap: the next Smash (punch, kick, uppercut, headbutt; in the air an axe kick). Hold: Air Force. Sneak and press: spinning kick. Toggle: Full Cowl. At 10% mastery switch to Blackwhip: tap pulls, grapples or saves, hold strikes, sneak and press holds a foe. At 25% switch to Float: tap to hover, hold to dash. At 40%: Danger Sense warns and dodges while the skill is toggled on (or sneak and press its part). At 55%: Smokescreen; tap for a cloud, hold for Full Blast, sneak and press to send it ahead. At 70%: every crouch charges Fa Jin; tap to burst, hold to load your next Smash. At 90%: Gearshift; tap a gear up, sneak and tap down, hold to catch, slow, lend or feint. Hold the One For All power key and scroll to set your percentage. Over your safe limit a Smash costs health.");

    private static final String POWER = "OfaPower", STEP = "OfaStep", LAST = "OfaLast", SPOKEN = "OfaSpoken", PART = "OfaPart";
    private static final ResourceLocation COWL = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "ofa_cowl");
    private static final int MOST = 8;

    public OneForAllSkill() { super(SkillType.UNIQUE, TEXT, false); }

    protected OneForAllSkill(SkillType type, SkillText text, boolean ultimate) { super(type, text, ultimate); }

    static boolean evolved(ManasSkillInstance inst) { return inst.getSkill() instanceof OneForAllPlusSkill; }

    /** What opens the parts: mastery, and everything once evolved. */
    static double grown(ManasSkillInstance inst) { return evolved(inst) ? 1.0 : masteryFrac(inst); }

    public static int safe(ManasSkillInstance inst) { return evolved(inst) ? OfaRules.safeEvolved(masteryFrac(inst)) : OfaRules.safe(masteryFrac(inst)); }

    public static int power(ManasSkillInstance inst) {
        var tag = inst.getTag();
        return tag == null || !tag.contains(POWER) ? OfaRules.MIN : OfaRules.clamp(tag.getInt(POWER));
    }

    public static void setPower(ManasSkillInstance inst, ServerPlayer p, int power) {
        int v = OfaRules.clamp(power), safe = safe(inst);
        inst.getOrCreateTag().putInt(POWER, v);
        inst.markDirty();
        SkillUtil.actionbar(p, (v > safe ? SkillMsg.t("ofa.power_over", "Power %s%%. Over your safe %s%%: a Smash will cost health.", v, safe).withStyle(ChatFormatting.RED)
                : SkillMsg.t("ofa.power", "Power %s%% (safe up to %s%%).", v, safe).withStyle(ChatFormatting.GREEN)));
    }

    /** The One For All of this player, or null. */
    public static ManasSkillInstance of(ServerPlayer p) {
        var skills = SkillAPI.getSkillsFrom(p);
        return skills.getSkill(NUSkills.ONE_FOR_ALL_PLUS_ULTRA.getId()).or(() -> skills.getSkill(NUSkills.ONE_FOR_ALL.getId())).orElse(null);
    }

    private boolean on(LivingEntity e) { return NUGameRules.skillOn(e.level(), NUSkills.ONE_FOR_ALL.getId()); }

    /** A number the small display shows, written into the synced skill tag only when it changes. */
    static void note(ServerPlayer p, String key, int value) {
        var i = of(p);
        if (i == null || i.getOrCreateTag().getInt(key) == value) return;
        i.getOrCreateTag().putInt(key, value);
        i.markDirty();
    }

    // ------------------------------------------------------------------ the parts
    public static final int SMASH = 0, WHIP = 1, FLOAT = 2, DANGER = 3, SMOKE = 4, FAJIN = 5, GEAR = 6;

    @Override public int getModes(ManasSkillInstance instance) { return OfaRules.parts(grown(instance)); }
    @Override public String getModeId(ManasSkillInstance i, int mode) { return mode == GEAR ? "ofa.gearshift" : mode == FAJIN ? "ofa.fajin" : mode == SMOKE ? "ofa.smokescreen" : mode == DANGER ? "ofa.danger" : mode == FLOAT ? "ofa.float" : mode == WHIP ? "ofa.blackwhip" : "ofa.smash"; }

    /** The part switched to is remembered, so the whips can float round a holder who has Blackwhip selected. */
    @Override public int nextMode(LivingEntity e, ManasSkillInstance i, int mode, boolean reverse) {
        int next = super.nextMode(e, i, mode, reverse);
        remember(i, next);
        return next;
    }

    private static void remember(ManasSkillInstance inst, int part) {
        if (inst.getOrCreateTag().getInt(PART) == part) return;
        inst.getOrCreateTag().putInt(PART, part);
        inst.markDirty();
    }

    private static boolean whipMode(ManasSkillInstance inst, int mode) { return mode == WHIP && OfaRules.parts(grown(inst)) > WHIP; }

    private static boolean floatMode(ManasSkillInstance inst, int mode) { return mode == FLOAT && OfaRules.parts(grown(inst)) > FLOAT; }

    private static boolean senseMode(ManasSkillInstance inst, int mode) { return mode == DANGER && OfaRules.parts(grown(inst)) > DANGER; }

    private static boolean smokeMode(ManasSkillInstance inst, int mode) { return mode == SMOKE && OfaRules.parts(grown(inst)) > SMOKE; }

    private static boolean faJinMode(ManasSkillInstance inst, int mode) { return mode == FAJIN && OfaRules.parts(grown(inst)) > FAJIN; }
    private static boolean gearMode(ManasSkillInstance inst, int mode) { return mode == GEAR && OfaRules.parts(grown(inst)) > GEAR; }

    // ------------------------------------------------------------------ Smash
    @Override
    public void onPressed(ManasSkillInstance inst, LivingEntity e, int key, int mode) {
        if (!(e instanceof ServerPlayer p) || !p.isAlive() || !on(p)) return;
        inst.getOrCreateTag().putBoolean(SPOKEN, false);
        remember(inst, mode);
        if (floatMode(inst, mode) || faJinMode(inst, mode)) return;
        if (gearMode(inst, mode)) { if (p.isShiftKeyDown() && !evolved(inst)) { inst.getOrCreateTag().putBoolean(SPOKEN, true); OfaGear.shift(inst, p, true); } return; }
        if (smokeMode(inst, mode)) { if (p.isShiftKeyDown()) { inst.getOrCreateTag().putBoolean(SPOKEN, true); OfaSmoke.cast(inst, p, false, true); } return; }
        if (senseMode(inst, mode)) { if (p.isShiftKeyDown()) OfaSense.flip(inst, p); return; }
        if (whipMode(inst, mode)) {
            if (p.isShiftKeyDown() && !evolved(inst)) { inst.getOrCreateTag().putBoolean(SPOKEN, true); OfaWhip.hold(inst, p); }
            return;
        }
        if (p.isShiftKeyDown()) {                                             // Shoot Style: spin round, a leg, so a Sore Arm does not matter
            inst.getOrCreateTag().putBoolean(SPOKEN, true);
            int used = ready(inst, p);
            if (used == 0) return;
            strike(inst, p, SkillTargets.foes(p, p.position(), 3), 6, used, 0.8, null);
            fx(p, OfaRules.FX_SPIN, p.position(), p.position(), 12, 3f);
            pose(p, "ofa_spin");
            after(inst, p, used, false);
        }
    }

    /** Held 0.6 s: Air Force. */
    @Override
    public boolean onHeld(ManasSkillInstance inst, LivingEntity e, int heldTicks, int mode) {
        if (!(e instanceof ServerPlayer p) || !p.isAlive() || !on(p)) return false;
        if (heldTicks < OfaRules.AIR_FORCE_HOLD || inst.getOrCreateTag().getBoolean(SPOKEN)) return true;
        inst.getOrCreateTag().putBoolean(SPOKEN, true);
        if (senseMode(inst, mode)) return true;
        if (faJinMode(inst, mode)) { OfaFaJin.load(p); return true; }
        if (gearMode(inst, mode)) { if (evolved(inst) && p.isShiftKeyDown()) OfaOverdrive.drive(inst, p); else OfaGear.hold(inst, p); return true; }
        if (smokeMode(inst, mode)) { OfaSmoke.cast(inst, p, true, false); return true; }
        if (floatMode(inst, mode)) { OfaFloat.dash(inst, p); return true; }
        if (whipMode(inst, mode)) { if (evolved(inst) && p.isShiftKeyDown()) OfaOverdrive.overlay(inst, p, false); else OfaWhip.strike(inst, p); return true; }
        if (sore(p)) { SkillUtil.fail(p, SkillMsg.t("ofa.sore", "Your arm is too sore. Kick or headbutt.")); return true; }
        int used = ready(inst, p);
        if (used == 0) return true;
        OfaSmoke.blow(p.level(), p.position());
        List<LivingEntity> seen = SkillTargets.foesInCone(p, 16, 0.96);
        int n = OfaRules.bullets(grown(inst));
        for (int b = 0; b < n; b++) {
            LivingEntity t = seen.isEmpty() ? null : seen.get(b % seen.size());
            if (t != null && !p.hasLineOfSight(t)) t = null;
            float yaw = (b - (n - 1) / 2f) * 4f * (float) (Math.PI / 180);
            Vec3 end = t != null ? t.getBoundingBox().getCenter() : p.getEyePosition().add(p.getViewVector(1f).yRot(yaw).scale(16));
            if (t != null) SkillDamage.hit(p, t, OfaRules.smash(used) * 0.4, masteryFrac(inst), SkillDamage.Kind.ATTACK, inst);
            fx(p, OfaRules.FX_AIR, p.getEyePosition().add(0, -0.3, 0), end, 14, 0.45f);
        }
        pose(p, "ofa_flick");
        after(inst, p, used, true);
        return true;
    }

    /** A tap: the next move of the chain, or the axe kick while falling. */
    @Override
    public void onRelease(ManasSkillInstance inst, LivingEntity e, int heldTicks, int keyNumber, int mode) {
        if (!(e instanceof ServerPlayer p) || !p.isAlive() || !on(p) || inst.getOrCreateTag().getBoolean(SPOKEN) || heldTicks >= OfaRules.AIR_FORCE_HOLD) return;
        if (senseMode(inst, mode)) return;
        if (faJinMode(inst, mode)) { OfaFaJin.burst(inst, p); return; }
        if (gearMode(inst, mode)) { OfaGear.shift(inst, p, evolved(inst) && p.isShiftKeyDown()); return; }
        if (smokeMode(inst, mode)) { OfaSmoke.cast(inst, p, false, false); return; }
        if (floatMode(inst, mode)) { OfaFloat.toggle(inst, p); return; }
        if (whipMode(inst, mode)) { if (evolved(inst) && p.isShiftKeyDown()) OfaWhip.hold(inst, p); else OfaWhip.tap(inst, p); return; }
        CompoundTag tag = inst.getOrCreateTag();
        boolean falling = !p.onGround() && !p.isInWater() && p.fallDistance > 0.5f;
        long now = p.level().getGameTime();
        int step = now - tag.getLong(LAST) > OfaRules.CHAIN_TICKS || now < tag.getLong(LAST) ? 0 : tag.getInt(STEP);
        OfaRules.Move move = OfaRules.move(step);
        boolean arm = !falling && OfaRules.usesArm(move);
        if (arm && sore(p) && !OfaOverdrive.driving(p)) { SkillUtil.fail(p, SkillMsg.t("ofa.sore", "Your arm is too sore. Kick or headbutt.")); tag.putInt(STEP, step + 1); tag.putLong(LAST, now); return; }
        int used = ready(inst, p);
        if (used == 0) return;
        OfaSmoke.blow(p.level(), p.position());
        if (falling) {                                                        // Manchester
            p.setDeltaMovement(p.getDeltaMovement().x, -1.2, p.getDeltaMovement().z);
            p.hurtMarked = true;
            strike(inst, p, SkillTargets.foes(p, p.position(), 4), MOST, used, 1.0, null);
            fx(p, OfaRules.FX_DROP, p.position(), p.position(), 12, 4f);
            pose(p, "ofa_axe");
        } else {
            tag.putInt(STEP, step + 1);
            tag.putLong(LAST, now);
            double range = move == OfaRules.Move.PUNCH ? 5 : move == OfaRules.Move.HEADBUTT ? 3.5 : 4;
            strike(inst, p, SkillTargets.foesInCone(p, range, move == OfaRules.Move.KICK ? 0.0 : 0.75), 6, used, 1.0, move);
            fx(p, OfaRules.FX_BLAST, p.getEyePosition().add(0, -0.4, 0), p.getEyePosition().add(p.getViewVector(1f).scale(range)), 18, move == OfaRules.Move.KICK ? 1.6f : 1f);
            p.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
            pose(p, "ofa_" + move.name().toLowerCase(java.util.Locale.ROOT));
            SkillUtil.actionbar(p, SkillMsg.t("ofa." + move.name().toLowerCase(java.util.Locale.ROOT), move.name().charAt(0) + move.name().substring(1).toLowerCase(java.util.Locale.ROOT) + " Smash, %s%%", used).withStyle(ChatFormatting.GREEN));
        }
        after(inst, p, used, arm);
    }

    /** The body move for this action, seen by everyone nearby (clips: tools/gen_cast_animations.py --append-ofa). */
    static void pose(ServerPlayer p, String clip) {
        if (p.level().getGameRules().getBoolean(com.newuniverse.nusmp.NUGameRules.OFA_POSES)) com.newuniverse.nusmp.anim.CastAnim.play(p, clip);
    }

    /** The power this Smash runs at, paid for; 0 = it does not happen. Too little health for the price drops it to the safe power. */
    private int ready(ManasSkillInstance inst, ServerPlayer p) {
        if (inst.onCoolDown(0)) return 0;
        int safe = safe(inst), used = power(inst);
        if (OfaOverdrive.driving(p)) return pay(inst, p, 0, OfaRules.cost(100)) ? 120 : 0;
        if (p.getHealth() - OfaRules.healthCost(used, safe, p.getMaxHealth()) < 2f) used = Math.min(used, safe);
        return pay(inst, p, 0, OfaRules.cost(used)) ? used : 0;
    }

    private void after(ManasSkillInstance inst, ServerPlayer p, int used, boolean arm) {
        if (OfaOverdrive.driving(p)) { OfaFaJin.feed(p); grow(inst, p, 1); return; }   // no rest, no Sore Arm: the loop
        cooldown(inst, 0, OfaRules.REST_TICKS);
        int safe = safe(inst);
        if (used > safe && !p.isCreative()) {
            p.setHealth(Math.max(2f, p.getHealth() - OfaRules.healthCost(used, safe, p.getMaxHealth()) * (grown(inst) >= 0.40 ? 0.5f : 1f)));   // Blackwhip braces the arm
            if (arm) { p.addEffect(new MobEffectInstance(OfaBoot.SORE_ARM, OfaRules.soreTicks(used - safe))); NusmpEvents.fire(p, "ofa.deed", "sore"); }
        }
        grow(inst, p, 1);
    }

    private static boolean sore(ServerPlayer p) { return p.hasEffect(OfaBoot.SORE_ARM); }

    private void strike(ManasSkillInstance inst, ServerPlayer p, List<LivingEntity> foes, int most, int used, double share, OfaRules.Move move) {
        int hits = 0;
        if (!foes.isEmpty()) share *= (1 + OfaFaJin.take(p)) * OfaPass.legacy(p);
        for (LivingEntity foe : foes) {
            if (hits >= most) break;
            if (!p.hasLineOfSight(foe)) continue;
            hits++;
            Vec3 away = foe.position().subtract(p.position()).multiply(1, 0, 1);
            away = away.lengthSqr() < 1e-4 ? p.getViewVector(1f).multiply(1, 0, 1).normalize() : away.normalize();
            boolean boss = BalanceLaw.isBoss(foe);
            boolean wall = move == OfaRules.Move.PUNCH && !boss && wall(p, foe, away);       // the Shatter: looks only, no block is broken
            if (SkillDamage.hit(p, foe, OfaRules.smash(used) * share * (wall ? 1.2 : 1), masteryFrac(inst), SkillDamage.Kind.ATTACK, inst) <= 0) continue;
            if (move == OfaRules.Move.HEADBUTT) {
                int ticks = boss ? 6 : 20;
                foe.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 6), p);
                foe.addEffect(new MobEffectInstance(MobEffects.CONFUSION, ticks * 3, 0), p);
                if (!foe.isAlive()) NusmpEvents.fire(p, "ofa.deed", "head");
            }
            if (boss) continue;
            double force = (move == OfaRules.Move.PUNCH ? 0.6 : 0.3) + used / 100.0;
            foe.setDeltaMovement(away.x * force, move == OfaRules.Move.UPPERCUT ? 0.95 : 0.3, away.z * force);
            foe.hurtMarked = true;
        }
    }

    private static boolean wall(ServerPlayer p, LivingEntity foe, Vec3 away) {
        Vec3 from = foe.getBoundingBox().getCenter();
        var hit = p.level().clip(new ClipContext(from, from.add(away.scale(4)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, foe));
        if (hit.getType() != HitResult.Type.BLOCK) return false;
        Vec3 at = hit.getLocation();
        fx(p, OfaRules.FX_BREAK, at, at.add(away), 10, 1.2f);
        NusmpEvents.fire(p, "ofa.deed", "wall");
        return true;
    }

    private static void fx(ServerPlayer p, int phase, Vec3 from, Vec3 to, int ticks, float size) {
        VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.ONE_FOR_ALL.ordinal(), from, to, 0xFF5CF08A, ticks, size, -1, phase));
    }

    // ------------------------------------------------------------------ Full Cowl
    @Override public boolean canBeToggled(ManasSkillInstance inst, LivingEntity e) { return true; }
   

    @Override
    public void onToggleOn(ManasSkillInstance inst, LivingEntity e) {
        if (!(e instanceof ServerPlayer p)) return;
        if (!on(p)) { inst.setToggled(false); inst.markDirty(); return; }
        cowl(inst, p);
        OfaSense.set(inst, p, true);
        NusmpEvents.fire(p, "ofa.deed", "cowl");
    }

    @Override
    public void onToggleOff(ManasSkillInstance inst, LivingEntity e) {
        uncowl(e);
        if (e instanceof ServerPlayer p) OfaSense.set(inst, p, false);
    }

    /** Every half second, from the player's own tick (ManasCore's skill tick is too slow to keep the lightning lit). One map look-up for a player without the skill. */
    public static void cowlTick(ServerPlayer p) {
        var inst = of(p);
        if (inst == null) return;
        if (inst.isToggled() && p.isAlive() && NUGameRules.skillOn(p.level(), NUSkills.ONE_FOR_ALL.getId())) cowl(inst, p);
        else uncowl(p);
        if (p.isAlive() && !p.isSpectator() && !p.isInvisible() && inst.getOrCreateTag().getInt(PART) == WHIP && OfaRules.parts(grown(inst)) > WHIP && NUGameRules.skillOn(p.level(), NUSkills.ONE_FOR_ALL.getId()))
            VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.ONE_FOR_ALL.ordinal(), p.position(), p.position(), 0xFF4FE0C8, 11, 1f, p.getId(), OfaRules.FX_FLOAT));
    }

    /** Full Cowl never runs over the safe power, so walking round never hurts. The attributes are transient; the lightning is one packet every half second. */
    private static void cowl(ManasSkillInstance inst, ServerPlayer p) {
        int used = Math.min(power(inst), safe(inst));
        set(p, Attributes.ATTACK_DAMAGE, OfaRules.cowlMelee(used));
        set(p, Attributes.MOVEMENT_SPEED, OfaRules.cowlSpeed(used));
        set(p, Attributes.JUMP_STRENGTH, OfaRules.cowlSpeed(used));
        VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.ONE_FOR_ALL.ordinal(), p.position(), p.position().add(0, inst.getOrCreateTag().getInt(PART) == SMASH ? 0 : 1, 0), 0xFF5CF08A, 12, used / 100f, p.getId(), OfaRules.FX_COWL));
    }

    private static void set(LivingEntity e, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double v) {
        var at = e.getAttribute(a);
        if (at != null) at.addOrUpdateTransientModifier(new AttributeModifier(COWL, v, Operation.ADD_MULTIPLIED_TOTAL));
    }

    private static void uncowl(LivingEntity e) {
        for (var a : List.of(Attributes.ATTACK_DAMAGE, Attributes.MOVEMENT_SPEED, Attributes.JUMP_STRENGTH)) {
            var at = e.getAttribute(a);
            if (at != null) at.removeModifier(COWL);
        }
    }

    @Override
    public void onForgetSkill(ManasSkillInstance inst, LivingEntity e) {
        super.onForgetSkill(inst, e);
        if (e instanceof ServerPlayer p) { OfaFloat.stop(p); OfaGear.clear(p); }
        uncowl(e);
    }
}
