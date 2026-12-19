package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.rules.TidecallerRules;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/**
 * Pearl Ward (Wavecaller Adept, Extra, docs/gacha/follower_skills_spec.md): press and a ring of pearls rises round you and hardens into a ward: absorption hearts and a short Resistance, for ten seconds of
 * pearls orbiting you. Server: one mana payment, three effects on the caster, ONE effect packet (budgeted, nearby players only). Behind the server setting {@code wavelash.adeptEnabled}.
 */
public class PearlWardSkill extends NUSkill {
    static final SkillText TEXT = SkillText.of("pearl_ward", "Pearl Ward",
            "Pearls of seawater rise round you and harden into a ward: a cushion of absorption hearts and a short burst of resistance. Mastery doubles down on the ward.");

    public PearlWardSkill() { super(SkillType.EXTRA, TEXT, false); }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int slot, int mode) {
        if (!(entity instanceof ServerPlayer p) || !p.isAlive()) return;
        if (!NUConfig.ADEPT_ENABLED.get()) { SkillUtil.fail(p, SkillMsg.t("adept.off", "The Wavecaller Adept's skills are switched off on this server.")); return; }
        if (instance.onCoolDown(mode)) { SkillUtil.fail(p, SkillMsg.t("pearl_ward.cooldown", "Pearl Ward is on cooldown.")); return; }
        if (!pay(instance, p, mode, 180.0 * NUConfig.ADEPT_COST_SCALE.get())) return;
        boolean mastered = instance.isMastered(p);
        p.setAbsorptionAmount(Math.max(p.getAbsorptionAmount(), TidecallerRules.wardAbsorb(mastered)));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, mastered ? 1 : 0, false, true));
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, false, true));
        try {
            VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.WAVE_WARD, p, p.position(), 0xFF4FC3E8, 200, 1.0f);
        } catch (RuntimeException | LinkageError ignored) {
            // cosmetic only
        }
        SkillFx.sound(p.serverLevel(), p.position(), SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 0.9F, 1.4F);
        cooldown(instance, mode, mastered ? 480 : 600);
        grow(instance, p, 1);
    }
}
