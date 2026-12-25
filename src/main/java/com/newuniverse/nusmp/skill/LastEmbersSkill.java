package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.ofa.OfaRules;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/** What a former One For All holder keeps: 75% of the safe power they had, and every use makes it weaker until it is gone. Strength only, no quirks. */
public class LastEmbersSkill extends NUSkill {
    static final SkillText TEXT = SkillText.of("last_embers", "Last Embers",
            "What is left of One For All after you pass it on. Tap: a Smash. Hold: Air Force. Toggle: Full Cowl. Every use takes from the fire, and it never comes back.");

    private static final String START = "EmbersStart", FIRE = "EmbersFire", SPOKEN = "EmbersSpoken";
    private static final ResourceLocation COWL = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "last_embers_cowl");

    public LastEmbersSkill() { super(SkillType.UNIQUE, TEXT, false); }

    static void start(ManasSkillInstance inst, int power) {
        inst.getOrCreateTag().putInt(START, power);
        inst.getOrCreateTag().putFloat(FIRE, 100f);
        inst.markDirty();
    }

    static int power(ManasSkillInstance inst) {
        CompoundTag t = inst.getOrCreateTag();
        int start = t.contains(START) ? t.getInt(START) : 34;
        float fire = t.contains(FIRE) ? t.getFloat(FIRE) : 100f;
        return Math.max(1, Math.round(start * fire / 100f));
    }

    /** Takes {@code much} from the fire; at 0 the skill is gone. */
    private void burn(ManasSkillInstance inst, ServerPlayer p, float much) {
        CompoundTag t = inst.getOrCreateTag();
        float fire = (t.contains(FIRE) ? t.getFloat(FIRE) : 100f) - much;
        t.putFloat(FIRE, fire);
        inst.markDirty();
    }

    /** Once a second from the player, outside the skill's own tick: the skill goes when the fire is spent. */
    static void expire(ServerPlayer p) {
        var i = SkillAPI.getSkillsFrom(p).getSkill(NUSkills.LAST_EMBERS.getId()).orElse(null);
        if (i == null || !i.getOrCreateTag().contains(FIRE) || i.getOrCreateTag().getFloat(FIRE) > 0) return;
        uncowl(p);
        SkillAPI.getSkillsFrom(p).forgetSkill(i.getSkillId());
        SkillUtil.actionbar(p, SkillMsg.t("ofa.embers_out", "The last ember goes out."));
        NusmpEvents.fire(p, "ofa.deed", "embers");
    }

    private static boolean on(LivingEntity e) { return NUGameRules.skillOn(e.level(), NUSkills.LAST_EMBERS.getId()); }

    @Override
    public void onPressed(ManasSkillInstance inst, LivingEntity e, int key, int mode) { inst.getOrCreateTag().putBoolean(SPOKEN, false); }

    @Override
    public boolean onHeld(ManasSkillInstance inst, LivingEntity e, int heldTicks, int mode) {
        if (!(e instanceof ServerPlayer p) || !p.isAlive() || !on(p)) return false;
        if (heldTicks < OfaRules.AIR_FORCE_HOLD || inst.getOrCreateTag().getBoolean(SPOKEN)) return true;
        inst.getOrCreateTag().putBoolean(SPOKEN, true);
        smash(inst, p, SkillTargets.foesInCone(p, 16, 0.96), 1, 0.4, 16);
        return true;
    }

    @Override
    public void onRelease(ManasSkillInstance inst, LivingEntity e, int heldTicks, int keyNumber, int mode) {
        if (!(e instanceof ServerPlayer p) || !p.isAlive() || !on(p) || inst.getOrCreateTag().getBoolean(SPOKEN) || heldTicks >= OfaRules.AIR_FORCE_HOLD) return;
        smash(inst, p, SkillTargets.foesInCone(p, 5, 0.75), 6, 1.0, 5);
    }

    private void smash(ManasSkillInstance inst, ServerPlayer p, List<LivingEntity> foes, int most, double share, double reach) {
        int used = power(inst);
        if (inst.onCoolDown(0) || !pay(inst, p, 0, OfaRules.cost(used))) return;
        cooldown(inst, 0, OfaRules.REST_TICKS);
        int hits = 0;
        for (LivingEntity foe : foes) {
            if (hits >= most) break;
            if (p.hasLineOfSight(foe) && SkillDamage.hit(p, foe, OfaRules.smash(used) * share, masteryFrac(inst), SkillDamage.Kind.ATTACK, inst) > 0) hits++;
        }
        Vec3 from = p.getEyePosition().add(0, -0.4, 0);
        VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.ONE_FOR_ALL.ordinal(), from, from.add(p.getViewVector(1f).scale(reach)), 0xFFFF9A3C, 10, 1f, p.getId(), OfaRules.FX_BLAST));
        p.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
        burn(inst, p, 0.5f);
    }

    @Override public boolean canBeToggled(ManasSkillInstance instance, LivingEntity entity) { return true; }

    @Override public boolean canTick(ManasSkillInstance instance, LivingEntity entity) { return instance.isToggled(); }

    @Override
    public void onTick(ManasSkillInstance inst, LivingEntity e) {
        if (!(e instanceof ServerPlayer p) || !p.isAlive() || !inst.isToggled()) return;
        if (!on(p)) { uncowl(p); return; }
        int used = power(inst);
        modifier(p, Attributes.ATTACK_DAMAGE, OfaRules.cowlMelee(used));
        modifier(p, Attributes.MOVEMENT_SPEED, OfaRules.cowlSpeed(used));
        CompoundTag t = inst.getOrCreateTag();
        long now = p.level().getGameTime();
        if (now - t.getLong("EmbersMinute") >= 1200) { t.putLong("EmbersMinute", now); burn(inst, p, 0.5f); }
    }

    @Override public void onToggleOff(ManasSkillInstance instance, LivingEntity entity) { if (entity instanceof ServerPlayer p) uncowl(p); }

    @Override public void onForgetSkill(ManasSkillInstance instance, LivingEntity entity) { if (entity instanceof ServerPlayer p) uncowl(p); }

    private static void modifier(ServerPlayer p, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double v) {
        var at = p.getAttribute(a);
        if (at != null) at.addOrUpdateTransientModifier(new AttributeModifier(COWL, v, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    private static void uncowl(ServerPlayer p) {
        for (var a : List.of(Attributes.ATTACK_DAMAGE, Attributes.MOVEMENT_SPEED)) {
            var at = p.getAttribute(a);
            if (at != null) at.removeModifier(COWL);
        }
    }
}
