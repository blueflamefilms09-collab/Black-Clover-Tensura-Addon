package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.skill.PartyTable.Def;
import com.newuniverse.nusmp.skill.PartyTable.Move;
import com.newuniverse.nusmp.vfx.VfxShape;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;

/**
 * Dogora's three skills (full_might, berserk_axe, annihilation_emperor) with his own kit from {@link DogoraKit}: same ids as before, so saves load.
 * Server setting dogoraKit = false gives the shared party moves back. All hits still go through the shared {@link PartyHeroSkill#run}.
 * Cost: one cast = one foe query and one effect packet to nearby players; the timed buffs are one saved number each, read only when a hit or a blow happens.
 */
public class DogoraSkill extends PartyHeroSkill {
    static final String K_SPIRIT = "nusmp_party_spirit_until", K_KAGU = "nusmp_party_kagu_until", K_DUAL = "nusmp_party_dual_until";

    public DogoraSkill(Def def) { super(def); }

    @Override protected Move[] ms() { return NUConfig.dogoraKit() ? DogoraKit.forTier(def.tier()) : super.ms(); }

    @Override
    protected Component locked(ManasSkillInstance instance, ServerPlayer p, Move mv) {
        if (!NUConfig.dogoraKit()) return null;
        double need = DogoraKit.unlockAt(mv);
        if (need > 0 && masteryFrac(instance) < need) return SkillMsg.t("party.krena.locked", "Unlocks at %s%% mastery.", Math.round(need * 100));
        if (mv.has("shield") && !(p.getOffhandItem().getItem() instanceof ShieldItem || p.getMainHandItem().getItem() instanceof ShieldItem)) return SkillMsg.t("party.dogora.shield", "Shield Bash needs a shield in your hand.");
        return null;
    }

    @Override
    protected boolean payFor(ManasSkillInstance instance, ServerPlayer p, int mode) {
        if (!NUConfig.dogoraKit()) return super.payFor(instance, p, mode);
        return charge(instance, p, mode, BalanceLaw.cost(p, DogoraKit.costPercent(def.tier()), DogoraKit.costFloor(def.tier())));
    }

    @Override
    protected Boolean custom(ManasSkillInstance instance, ServerPlayer p, Move mv) {
        if (!NUConfig.dogoraKit()) return null;
        long until = p.level().getGameTime() + (long) (mv.num("dur", 0) * 20);
        CompoundTag d = p.getPersistentData();
        if (mv.has("kagutsuchi")) { d.putLong(K_KAGU, until); return true; }
        if (mv.has("dual")) { d.putLong(K_DUAL, until); return true; }
        if (mv.has("spirit")) d.putLong(K_SPIRIT, until);                // then the shared BUFF gives the damage
        if (mv.has("stun")) {
            LivingEntity t = SkillTargets.lookFoe(p, mv.range());
            if (t == null || !run(this, instance, p, mv)) return false;
            if (BalanceLaw.beginControl(p)) t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, BalanceLaw.controlTicks(t, (int) (mv.num("stun", 1) * 20)), 6));
            return true;
        }
        return null;
    }

    /** Fighting Spirit: no knockback while it lasts. */
    public static void onKnockBack(LivingKnockBackEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && p.level().getGameTime() < p.getPersistentData().getLong(K_SPIRIT)) e.setCanceled(true);
    }

    /** Kagutsuchi: fire that would hurt him heals him instead. */
    public static void onFire(LivingIncomingDamageEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.level().isClientSide || !e.getSource().is(DamageTypeTags.IS_FIRE)) return;
        if (p.level().getGameTime() >= p.getPersistentData().getLong(K_KAGU)) return;
        e.setCanceled(true);
        p.heal(e.getAmount());
    }

    /** Each move has its own look (shared effect shapes, sent through the VFX budget to nearby players). */
    @Override
    protected void fx(ServerPlayer p, Move mv, Vec3 spot) {
        if (!NUConfig.dogoraKit()) { super.fx(p, mv, spot); return; }
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "party.dogora.move", mv.id());   // fx runs only after a move landed: the advancements read this
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1f), at = p.position().add(0, 1, 0), feet = p.position();
        var lvl = p.serverLevel();
        if (NUConfig.partyMagic()) {                                                        // the baked effects; thrown ones end at the move's reach
            PartyFx.send(p, DogoraKit.magic(mv.id(), def.tier()), p.position().add(new Vec3(look.x, 0, look.z).normalize().scale(mv.id().equals("ground_cleave") ? mv.range() : 4)));   // flat: axe blows run along the ground
            return;
        }
        switch (mv.id()) {
            case "might" -> SkillFx.follow(lvl, VfxShape.KI_CHARGE, p, at, 0xFFFF8020, 30, 0.8f);
            case "heavy_blow" -> SkillFx.shape(lvl, VfxShape.GRAVITY_IMPACT, eye, eye.add(look.scale(3)), 0xFFFFB060, 12, 0.8f);
            case "ground_cleave" -> SkillFx.shape(lvl, VfxShape.EARTH_SPIKES, feet, feet.add(look.scale(mv.range())), 0xFFB08050, 16, 0.9f);
            case "war_roar" -> SkillFx.follow(lvl, VfxShape.HERCULES_ROAR, p, at, 0xFFE03030, 20, 1.0f);
            case "blast_break" -> SkillFx.shape(lvl, VfxShape.HERCULES_SHOCKWAVE, feet, feet.add(0, 1, 0), 0xFFC8A878, 16, 1.0f);
            case "slaughter" -> SkillFx.shape(lvl, VfxShape.BLOOD_ARCS, eye, eye.add(look.scale(4)), 0xFFD01820, 14, 0.8f);
            case "peerless_slash" -> SkillFx.follow(lvl, VfxShape.SLASH_SCYTHE, p, at, def.tier() == 2 ? 0xFFFF6020 : 0xFFF0F0F0, 14, 1.2f);
            case "fighting_spirit" -> SkillFx.follow(lvl, VfxShape.NEN_AURA, p, at, 0xFFE04040, 40, 0.9f);
            case "shield_bash" -> SkillFx.shape(lvl, VfxShape.NEN_IMPACT, eye, eye.add(look.scale(2)), 0xFFDDE8FF, 10, 0.8f);
            case "exploding_flame" -> SkillFx.shape(lvl, VfxShape.FLAME_EXPLOSION, feet.add(0, 4, 0), feet, 0xFFFF5020, 24, 1.3f);
            case "formation_breaker" -> SkillFx.shape(lvl, VfxShape.KI_SHOCKWAVE, feet, feet.add(0, 1, 0), 0xFFFF9030, 18, 1.2f);
            case "asura_double_hit" -> SkillFx.shape(lvl, VfxShape.SLASH_BLADES, eye, eye.add(look.scale(5)), 0xFFFF4020, 12, 1.0f);
            case "molten_hide" -> SkillFx.follow(lvl, VfxShape.FIRE_SPIRAL, p, at, 0xFFFF6010, 30, 0.8f);
            case "kagutsuchi" -> SkillFx.follow(lvl, VfxShape.FIRE_PILLAR, p, at, 0xFFFFF0D0, 40, 1.0f);
            case "dual_axes" -> SkillFx.follow(lvl, VfxShape.SPIRIT_AURA, p, at, 0xFFFFA040, 30, 0.8f);
            default -> super.fx(p, mv, spot);
        }
    }
}
