package com.newuniverse.nusmp.staffs;

import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.relics.ActBody;
import com.newuniverse.nusmp.relics.ActCtx;
import com.newuniverse.nusmp.relics.Act;
import com.newuniverse.nusmp.relics.Fx;
import com.newuniverse.nusmp.relics.GradeDamage;
import com.newuniverse.nusmp.relics.RelicDef;
import com.newuniverse.nusmp.relics.wave.Wave71Acts;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Why: the relic staffs whose whole move is replaced (the engine asks here which body to run, so no generated wave file is edited): the two small sparks keep their numbers and get their own look, and
 * the Staff of the Magi casts Aladdin's magic with the same damage, cooldown, cost and uses as before (docs/owner/handoff/staff_abilities_table.md). With the switch off the old body runs.
 */
public final class StaffActs {
    private StaffActs() {}

    public static ActBody body(RelicDef def, Act act) {
        if (!StaffConfig.newMoves()) return act.body();
        return switch (def.id() + "/" + act.key()) {
            case "apprentice_birch_wand/petal_spark" -> c -> spark(c, 5f, StaffFx.Kind.PETAL, "A pale green spark flutters out like a petal.");
            case "hedge_wizards_oak_staff/hedge_spark" -> c -> spark(c, 6f, StaffFx.Kind.HEDGE_CRACK, "A crack of green light runs out from the staff.");
            case "staff_of_the_magi/retributive_strike" -> Wave71Acts.ownBlows("rasas", cast(StaffActs::rasas));
            case "staff_of_the_magi/spell_turning" -> Wave71Acts.ownBlows("borg", cast(StaffActs::borg));
            case "staff_of_the_magi/arcane_tempest" -> Wave71Acts.ownBlows("infigar", cast(StaffActs::infigar));
            default -> act.body();
        };
    }

    private static ActBody cast(ActBody spell) {
        return c -> {
            spell.run(c);
            NusmpEvents.fire(c.player(), "staff.magi");
        };
    }

    private static float magi(double share) { return (float) (GradeDamage.damage("god", "staff") * share); }

    private static void spark(ActCtx c, float damage, StaffFx.Kind kind, String said) {
        ServerPlayer p = c.player();
        LivingEntity t = StaffMoves.aimed(p, 10);
        if (t == null) {
            Fx.say(p, "Nothing in front of you to strike.");
            return;
        }
        Vec3 from = kind == StaffFx.Kind.HEDGE_CRACK ? p.position().add(0, 0.05, 0) : StaffFx.hand(p);
        Vec3 to = kind == StaffFx.Kind.HEDGE_CRACK ? t.position().add(0, 0.05, 0) : StaffFx.chest(t);
        StaffFx.send(p.serverLevel(), kind, from, to, 1f);
        Fx.damage(p, t, damage, "minecraft:magic");
        Fx.say(p, said);
    }

    /** Har-Har Rasas: heat bullets into every foe within 10 blocks. */
    private static void rasas(ActCtx c) {
        ServerPlayer p = c.player();
        float dmg = magi(0.7);
        int shown = 0;
        for (LivingEntity t : Fx.foesAround(p, StaffRules.RASAS_RADIUS)) {
            if (shown++ < 8) StaffFx.send(p.serverLevel(), StaffFx.Kind.RASAS, StaffFx.hand(p).add(0, 0.6, 0), StaffFx.chest(t), 1f);
            Fx.damage(p, t, dmg, "minecraft:magic");
            t.setRemainingFireTicks(StaffRules.RASAS_FIRE);
            push(p, t, 1.4);
        }
        if (shown == 0) StaffFx.send(p.serverLevel(), StaffFx.Kind.RASAS, StaffFx.hand(p), p.getEyePosition().add(p.getLookAngle().scale(8)), 1f);
    }

    /** Borg: the sphere shield, throwing back what stands within 6 blocks. */
    private static void borg(ActCtx c) {
        ServerPlayer p = c.player();
        Fx.shield(p, magi(0.7), 12 * 20);
        Fx.addEffect(p, "minecraft:resistance", 12 * 20, 2);
        StaffFx.follow(p.serverLevel(), StaffFx.Kind.BORG, p, 1f);
        for (LivingEntity t : Fx.foesAround(p, 6.0)) push(p, t, 1.0);
    }

    /** Har-Har Infigar: the two giant fire palms, one pair over each of up to 8 foes. */
    private static void infigar(ActCtx c) {
        ServerPlayer p = c.player();
        float dmg = magi(0.8);
        int n = 0;
        for (LivingEntity t : Fx.foesAround(p, 16.0)) {
            if (n++ >= 8) break;
            StaffFx.send(p.serverLevel(), StaffFx.Kind.INFIGAR, t.position(), StaffFx.chest(t), t.getBbHeight());
            Fx.damage(p, t, dmg, "minecraft:magic");
        }
        if (n == 0) Fx.say(p, "No foe near.");
    }

    private static void push(ServerPlayer p, LivingEntity t, double strength) {
        Vec3 d = t.position().subtract(p.position());
        double len = Math.max(0.5, Math.hypot(d.x, d.z));
        t.setDeltaMovement(t.getDeltaMovement().add(d.x / len * strength, 0.25 + strength * 0.1, d.z / len * strength));
        t.hurtMarked = true;
    }
}
