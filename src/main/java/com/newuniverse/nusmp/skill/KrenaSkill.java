package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.skill.PartyTable.Def;
import com.newuniverse.nusmp.skill.PartyTable.Kind;
import com.newuniverse.nusmp.skill.PartyTable.Move;
import com.newuniverse.nusmp.skill.rules.SummonSpecies;
import com.newuniverse.nusmp.skill.summon.SummonBeast;
import com.newuniverse.nusmp.vfx.VfxShape;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Krena's three skills (limit_break, sword_saint, heavenly_rider_emperor) with her own kit from {@link KrenaKit}: same ids as before, so saves load.
 * Server setting krenaKit = false gives the shared party moves back. All hits still go through the shared {@link PartyHeroSkill#run} (SkillDamage, BalanceLaw, 16 foes, 6 hits).
 * Cost: one cast = one foe query (or one 12-block mob query for Mount Dragon) and one effect packet to nearby players; nothing ticks between casts.
 */
public class KrenaSkill extends PartyHeroSkill {
    static final double MOUNT_RANGE = 12.0;

    public KrenaSkill(Def def) { super(def); }

    @Override protected Move[] ms() { return NUConfig.krenaKit() ? KrenaKit.forTier(def.tier()) : super.ms(); }

    @Override
    protected Component locked(ManasSkillInstance instance, ServerPlayer p, Move mv) {
        if (!NUConfig.krenaKit()) return null;
        double need = KrenaKit.unlockAt(mv);
        if (need > 0 && masteryFrac(instance) < need) return SkillMsg.t("party.krena.locked", "Unlocks at %s%% mastery.", Math.round(need * 100));
        if (mv.has("ride") && !p.isPassenger()) return SkillMsg.t("party.krena.ride", "Only while riding a dragon (use Mount Dragon).");
        return null;
    }

    @Override
    protected boolean payFor(ManasSkillInstance instance, ServerPlayer p, int mode) {
        if (!NUConfig.krenaKit()) return super.payFor(instance, p, mode);
        return charge(instance, p, mode, BalanceLaw.cost(p, KrenaKit.costPercent(def.tier()), KrenaKit.costFloor(def.tier())));
    }

    @Override
    protected Boolean custom(ManasSkillInstance instance, ServerPlayer p, Move mv) {
        if (!NUConfig.krenaKit()) return null;
        if (mv.has("mount")) return mount(p);
        if (mv.has("mounted") && p.getVehicle() != null) {          // Super Charge from a dragon's back: the dragon carries her further
            Entity v = p.getVehicle();
            double len = mv.num("mounted", mv.range());
            Vec3 end = DMUtil.lookPoint(p, len);
            run(this, instance, p, new Move(mv.id(), mv.name(), Kind.LINE, mv.power(), len, mv.hits(), mv.cooldown(), ""));
            v.teleportTo(end.x, end.y, end.z);
            return true;                                              // a charge with no one in the way still moves
        }
        return null;
    }

    /** Mount Dragon: rides the nearest dragon follower of hers or an ally's (12 blocks); pressed while riding, she gets off. */
    static boolean mount(ServerPlayer p) {
        if (p.isPassenger()) { p.stopRiding(); return true; }
        SummonBeast best = null; double bd = MOUNT_RANGE * MOUNT_RANGE;
        for (SummonBeast b : p.serverLevel().getEntitiesOfClass(SummonBeast.class, p.getBoundingBox().inflate(MOUNT_RANGE),
                b -> b.isAlive() && isDragon(b.species()) && b.getPassengers().isEmpty() && b.isAlliedTo(p))) {
            double d = b.distanceToSqr(p);
            if (d < bd) { bd = d; best = b; }
        }
        if (best == null) {
            SkillUtil.fail(p, SkillMsg.t("party.krena.no_dragon", "No friendly dragon follower within 12 blocks."));
            return false;
        }
        return p.startRiding(best, true);
    }

    static boolean isDragon(SummonSpecies s) { return s != null && (s == SummonSpecies.DRADRA || s.id.startsWith("dragon")); }

    /** Each move has its own look (shared effect shapes, sent through the VFX budget to nearby players). */
    @Override
    protected void fx(ServerPlayer p, Move mv) {
        if (!NUConfig.krenaKit()) { super.fx(p, mv); return; }
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "party.krena.move", mv.id());   // fx runs only after a move landed: the advancements read this
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1f), at = p.position().add(0, 1, 0);
        var lvl = p.serverLevel();
        if (NUConfig.partyMagic()) {
            boolean placed = mv.id().equals("rider_dive") || mv.id().equals("wyrm_call");
            Vec3 flat = new Vec3(look.x, 0, look.z).normalize();
            double reach = mv.id().equals("super_charge") && p.isPassenger() ? 30 : mv.range();
            PartyFx.send(p, KrenaKit.magic(mv.id(), def.tier()), placed ? PartyFx.strikePoint(p, mv.num("target", 30)) : p.position().add(flat.scale(reach)));
            return;
        }
        switch (mv.id()) {
            case "limit" -> SkillFx.follow(lvl, VfxShape.MANA_CHARGE, p, at, def.tier() == 2 ? 0xFFFFD060 : 0xFFE03030, 30, 0.8f);
            case "slash" -> SkillFx.shape(lvl, VfxShape.SLASH_BLADES, eye, eye.add(look.scale(4)), 0xFFF4F4FF, 10, 0.6f);
            case "riposte" -> SkillFx.follow(lvl, VfxShape.MIRROR_PANE, p, at.add(look), 0xFFDDE8FF, 30, 0.5f);
            case "wind_step" -> SkillFx.shape(lvl, VfxShape.WIND_SLASH, p.position(), p.position().add(look.scale(-4)), 0xFFB8F0D0, 12, 0.6f);
            case "true_slash" -> SkillFx.shape(lvl, VfxShape.SLASH_WAVE, eye, eye.add(look.scale(3)), 0xFFFFE9A0, 12, 0.8f);
            case "flying_sword" -> SkillFx.shape(lvl, VfxShape.LIGHT_BLADE, eye, eye.add(look.scale(mv.range())), 0xFFFFF2C0, 16, 0.8f);
            case "phoenix_break" -> SkillFx.shape(lvl, VfxShape.FLAME_TRAIL, p.position().add(look.scale(-mv.range())), p.position(), 0xFFFF7A2A, 20, 1.0f);
            case "healing_sword" -> SkillFx.follow(lvl, VfxShape.DIVINE_HALO, p, at, 0xFF7CFF9A, 20, 0.6f);
            case "overlord_sword" -> SkillFx.shape(lvl, VfxShape.JUDGMENT_CLEAVE, eye.add(0, 3, 0), eye.add(look.scale(3.5)), 0xFFFFC840, 20, 1.2f);
            case "guard_break" -> SkillFx.shape(lvl, VfxShape.MIRROR_SHATTER, eye.add(look.scale(2)), eye.add(look.scale(4)), 0xFFCFE6FF, 14, 0.7f);
            case "dragon_aura" -> SkillFx.follow(lvl, VfxShape.KI_DRAGON, p, at, 0xFFE04030, 40, 1.0f);
            case "mount_dragon" -> SkillFx.shape(lvl, VfxShape.WIND_RING, p.position(), p.position().add(0, 1, 0), 0xFFE8E0C8, 16, 0.9f);
            case "super_charge" -> SkillFx.shape(lvl, VfxShape.KI_RUSH, eye, eye.add(look.scale(p.isPassenger() ? 30 : mv.range())), 0xFFFFE0A0, 14, 1.0f);
            case "rider_dive" -> { Vec3 t = DMUtil.lookPoint(p, 30); SkillFx.shape(lvl, VfxShape.FLAME_EXPLOSION, t.add(0, 8, 0), t, 0xFFFF5020, 24, 1.3f); }
            case "dimension_cut" -> SkillFx.shape(lvl, VfxShape.DARK_SLASH_DIMENSION, eye, eye.add(look.scale(6)), 0xFF301040, 18, 1.0f);
            case "karma_flight" -> SkillFx.follow(lvl, VfxShape.BUTOH_AFTERIMAGE, p, at, 0xFFFF4060, 20, 0.8f);
            case "wyrm_call" -> { Vec3 t = DMUtil.lookPoint(p, 30); SkillFx.shape(lvl, VfxShape.FIRE_PILLAR, t, t.add(0, 6, 0), 0xFFFF6030, 30, 1.2f); }
            default -> super.fx(p, mv);
        }
    }
}
