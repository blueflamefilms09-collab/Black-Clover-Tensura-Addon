package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.skill.PartyTable.Def;
import com.newuniverse.nusmp.skill.PartyTable.Move;
import com.newuniverse.nusmp.vfx.VfxShape;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Cecile's three skills (small_meteor, great_mage, magic_emperor) with her own kit from {@link CecileKit}: same ids as before, so saves load.
 * Server setting cecileKit = false gives the shared party moves back. All hits still go through the shared {@link PartyHeroSkill#run}.
 * Cost: one cast = one foe query and one or two effect packets to nearby players; nothing ticks.
 */
public class CecileSkill extends PartyHeroSkill {
    private static final String K_WHEEL = "nusmp_party_cecile_wheel";

    public CecileSkill(Def def) { super(def); }

    @Override protected Move[] ms() { return NUConfig.cecileKit() ? CecileKit.forTier(def.tier()) : super.ms(); }

    @Override
    protected Component locked(ManasSkillInstance instance, ServerPlayer p, Move mv) {
        if (!NUConfig.cecileKit()) return null;
        double need = CecileKit.unlockAt(mv);
        return need > 0 && masteryFrac(instance) < need ? SkillMsg.t("party.krena.locked", "Unlocks at %s%% mastery.", Math.round(need * 100)) : null;
    }

    @Override
    protected boolean payFor(ManasSkillInstance instance, ServerPlayer p, int mode) {
        if (!NUConfig.cecileKit()) return super.payFor(instance, p, mode);
        Move mv = ms()[Math.floorMod(mode, ms().length)];
        return charge(instance, p, mode, BalanceLaw.cost(p, CecileKit.costPercent(def.tier(), mv), CecileKit.costFloor(def.tier(), mv)));
    }

    @Override
    protected Boolean custom(ManasSkillInstance instance, ServerPlayer p, Move mv) {
        if (!NUConfig.cecileKit() || !mv.has("wheel")) return null;
        int n = p.getPersistentData().getInt(K_WHEEL);
        Move bolt = CecileKit.WHEEL[Math.floorMod(n, CecileKit.WHEEL.length)];
        if (!run(this, instance, p, bolt)) return false;
        look(p, bolt);
        p.getPersistentData().putInt(K_WHEEL, (n + 1) % CecileKit.WHEEL.length);
        return true;
    }

    /** Each move has its own look (shared effect shapes, sent through the VFX budget to nearby players). */
    @Override
    protected void fx(ServerPlayer p, Move mv) {
        if (!NUConfig.cecileKit()) { super.fx(p, mv); return; }
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "party.cecile.move", mv.id());   // fx runs only after a move landed: the advancements read this
        if (!mv.has("wheel")) look(p, mv);                                                 // the wheel has already drawn the bolt it cast
    }

    /** Where a meteor lands: the same place its hit is measured from (the foe in the crosshair, else the ground looked at). */
    private static Vec3 strikePoint(ServerPlayer p, Move mv) {
        var foe = SkillTargets.lookFoe(p, mv.num("target", 30));
        return foe != null ? foe.position() : DMUtil.lookPoint(p, mv.num("target", 30));
    }

    private void look(ServerPlayer p, Move mv) {
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1f), at = p.position().add(0, 1, 0), feet = p.position();
        Vec3 end = eye.add(look.scale(14));
        var lvl = p.serverLevel();
        String own = CecileKit.magic(mv.id());
        if (own != null && NUConfig.partyMagic()) {
            boolean placed = own.endsWith("meteor");                                        // thrown at a place; the bolts fly their full length
            PartyFx.send(p, own, placed ? strikePoint(p, mv) : p.position().add(look.scale(14)));
            return;
        }
        switch (mv.id()) {
            case "meteor", "twin_meteor", "great_meteor" -> {
                Vec3 t = strikePoint(p, mv), sky = t.add(-6, 16, -6);
                float size = mv.id().equals("great_meteor") ? 2.6f : 1.3f;
                SkillFx.shape(lvl, VfxShape.DEMON_METEOR, sky, t, 0xFFFF6A28, 24, size);
                if (mv.id().equals("twin_meteor")) SkillFx.shape(lvl, VfxShape.DEMON_METEOR, t.add(6, 16, -6), t, 0xFFFFA040, 24, size);
                SkillFx.shape(lvl, VfxShape.FLAME_EXPLOSION, t, t.add(0, 1, 0), 0xFFFF8030, 34, size);
            }
            case "fire_bolt", "bolt_fire" -> SkillFx.shape(lvl, VfxShape.SKILL_FIREBOLT, eye, end, 0xFFFF7A20, 14, 0.8f);
            case "bolt_ice" -> SkillFx.shape(lvl, VfxShape.SKILL_FROST, eye, end, 0xFFA8E4FF, 14, 0.8f);
            case "bolt_lightning" -> SkillFx.shape(lvl, VfxShape.STORM_BOLT, eye, end, 0xFFFFE860, 12, 0.8f);
            case "bolt_light" -> SkillFx.shape(lvl, VfxShape.BORN_BEAM, eye, end, 0xFFFFF8E0, 12, 0.6f);
            case "bolt_wind" -> SkillFx.shape(lvl, VfxShape.WIND_GALE, eye, end, 0xFF9CF0B0, 16, 0.8f);
            case "star_spark" -> SkillFx.shape(lvl, VfxShape.STAR_LANCE, eye, end, 0xFF80B0FF, 12, 0.6f);
            case "star_veil" -> SkillFx.follow(lvl, VfxShape.STAR_MAGIC, p, at, 0xFFB090FF, 40, 0.8f);
            case "arcane_chain" -> SkillFx.shape(lvl, VfxShape.CHAIN_FX1, eye, end, 0xFFC080FF, 14, 0.8f);
            case "mana_ring" -> SkillFx.follow(lvl, VfxShape.MAGIC_CIRCLE, p, feet, 0xFF80C0FF, 50, 0.9f);
            case "store_magic" -> SkillFx.follow(lvl, VfxShape.MANA_CHARGE, p, at, 0xFFB070FF, 50, 1.0f);
            case "sharpened_mind" -> SkillFx.follow(lvl, VfxShape.GRAVITY_AURA, p, at, 0xFF9040E0, 40, 0.8f);
            case "abyss" -> SkillFx.shape(lvl, VfxShape.DARK_BLACK_HOLE, at.add(look.scale(3)), at.add(look.scale(3)), 0xFF5010A0, 40, 1.4f);
            default -> super.fx(p, mv);
        }
    }
}
