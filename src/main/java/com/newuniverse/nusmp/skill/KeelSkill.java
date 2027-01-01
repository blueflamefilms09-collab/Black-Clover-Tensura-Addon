package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.skill.PartyTable.Def;
import com.newuniverse.nusmp.skill.PartyTable.Kind;
import com.newuniverse.nusmp.skill.PartyTable.Move;
import com.newuniverse.nusmp.skill.summon.SummonBeast;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

/**
 * Keel's three skills (drops_of_god, saint, holy_emperor) with his own kit from {@link KeelKit}: same ids as before, so saves load. Server setting keelKit = false gives the shared party moves back.
 * A heal also reaches the caster's followers within 12 blocks. Cost: one cast = one player scan, at most one follower scan and one effect packet to nearby players; nothing ticks.
 */
public class KeelSkill extends PartyHeroSkill {
    private static final String K_PRAYER_AREA = "nusmp_party_keel_prayer_area";

    public KeelSkill(Def def) { super(def); }

    @Override protected Move[] ms() { return NUConfig.keelKit() ? KeelKit.forTier(def.tier()) : super.ms(); }

    @Override
    protected Component locked(ManasSkillInstance instance, ServerPlayer p, Move mv) {
        if (!NUConfig.keelKit()) return null;
        double need = KeelKit.unlockAt(mv);
        return need > 0 && masteryFrac(instance) < need ? SkillMsg.t("party.krena.locked", "Unlocks at %s%% mastery.", Math.round(need * 100)) : null;
    }

    @Override
    protected boolean payFor(ManasSkillInstance instance, ServerPlayer p, int mode) {
        if (!NUConfig.keelKit()) return super.payFor(instance, p, mode);
        Move mv = ms()[Math.floorMod(mode, ms().length)];
        return charge(instance, p, mode, BalanceLaw.cost(p, KeelKit.costPercent(def.tier(), mv), KeelKit.costFloor(def.tier())));
    }

    @Override
    protected Boolean custom(ManasSkillInstance instance, ServerPlayer p, Move mv) {
        if (!NUConfig.keelKit()) return null;
        long now = p.level().getGameTime();
        if (mv.has("prayer")) {                                   // he kneels for 2 s; the next heal within 15 s reaches everyone near
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 6, false, false));
            p.getPersistentData().putLong(K_PRAYER_AREA, now + 300);
            return true;
        }
        if (mv.kind() != Kind.HEAL) return null;
        if (mv.has("one") && now < p.getPersistentData().getLong(K_PRAYER_AREA)) {
            p.getPersistentData().remove(K_PRAYER_AREA);
            mv = new Move(mv.id(), mv.name(), Kind.HEAL, mv.power(), 12, 1, mv.cooldown(), "team");
        }
        if (!run(this, instance, p, mv)) return false;
        float share = mv.has("regen") ? (float) Math.min(1.0, mv.power() * mv.num("dur", 10)) : (float) mv.power();
        for (SummonBeast b : p.serverLevel().getEntitiesOfClass(SummonBeast.class, p.getBoundingBox().inflate(12), b -> b.isAlive() && b.isAlliedTo(p)))
            b.heal(b.getMaxHealth() * share);                     // shortcut: a regen heal reaches followers as one lump, make it tick if that ever matters
        return true;
    }

    /** Each move's baked effect carries its name; this only tells the advancements. */
    @Override
    protected void fx(ServerPlayer p, Move mv, Vec3 spot) {
        if (NUConfig.keelKit()) com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "party.keel.move", mv.id());
        super.fx(p, mv, spot);
    }
}
