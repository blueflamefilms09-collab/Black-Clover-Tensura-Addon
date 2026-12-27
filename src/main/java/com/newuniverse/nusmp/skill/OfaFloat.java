package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.ofa.OfaRules;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;

/**
 * Float, the second quirk (opens at 25% mastery): tap to hover (jump up, sneak down; 20 s until mastered, then no limit), hold to dash where you look.
 * Not built yet: the Fa Jin jet, the evolved speed. One look-up a tick for a player who is not floating; a floating one costs a packet every half second.
 */
public final class OfaFloat {
    private OfaFloat() {}

    private static final String UNTIL = "nusmp_ofa_float_until";
    private static final net.minecraft.resources.ResourceLocation FLY = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "ofa_float");
    private static final float SLOW = 0.025f, NORMAL = 0.05f;

    private static boolean floating(ServerPlayer p) { return p.getPersistentData().contains(UNTIL); }

    /** A tap: hover on or off. */
    static void toggle(ManasSkillInstance inst, ServerPlayer p) {
        if (floating(p)) { stop(p); NUSkill.cooldown(inst, 2, OfaRules.FLOAT_REST); return; }
        if (inst.onCoolDown(2)) return;
        var ab = p.getAbilities();
        if (ab.mayfly && !p.isCreative() && !p.isSpectator()) { SkillUtil.fail(p, SkillMsg.t("ofa.float_already", "You can already fly: Float does not add to it.")); return; }
        boolean mastered = inst.isMastered(p);
        p.getPersistentData().putLong(UNTIL, mastered ? Long.MAX_VALUE : p.level().getGameTime() + OfaRules.FLOAT_TICKS);
        fly(p);
        if (p.onGround() && p.level().noCollision(p, p.getBoundingBox().move(0, 0.6, 0))) p.teleportTo(p.getX(), p.getY() + 0.6, p.getZ());   // flying ends on the ground, so lift off first
        ab.flying = true;
        if (!mastered && ab.getFlyingSpeed() == NORMAL) ab.setFlyingSpeed(SLOW);
        p.onUpdateAbilities();
        NusmpEvents.fire(p, "ofa.deed", "float");
        NUSkill.grow(inst, p, 1);
    }

    /** Held 0.6 s: a dash the way you look. */
    static void dash(ManasSkillInstance inst, ServerPlayer p) {
        if (inst.onCoolDown(2) || !NUSkill.pay(inst, p, 2, 100)) return;
        Vec3 look = p.getViewVector(1f);
        p.setDeltaMovement(look.scale(1.8));
        p.hurtMarked = true;
        grace(p);
        OneForAllSkill.pose(p, "ofa_dash");
        VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.ONE_FOR_ALL.ordinal(), p.position(), p.position().subtract(look.scale(3)), 0xFFFF9AD0, 10, 1f, p.getId(), OfaRules.FX_DASH));
        NUSkill.cooldown(inst, 2, OfaRules.FLOAT_REST);
        NusmpEvents.fire(p, "ofa.deed", "float");
        NUSkill.grow(inst, p, 1);
    }

    /** Every tick from the player. Ends at the time limit, with no magicules, without the skill or the game rule, or on death. */
    public static void tick(ServerPlayer p) {
        if (p.tickCount % 10 != 0 || !floating(p)) return;
        var inst = OneForAllSkill.of(p);
        if (inst == null || !p.isAlive() || OneForAllSkill.grown(inst) < 0.25 || !NUGameRules.skillOn(p.level(), NUSkills.ONE_FOR_ALL.getId())
                || p.level().getGameTime() > p.getPersistentData().getLong(UNTIL)) { stop(p); return; }
        if (p.tickCount % 20 == 0 && !p.isCreative() && !p.isSpectator() && !NUSkill.charge(inst, p, 2, EnergyHelper.getMaxMagicule(p) * 0.0008)) { stop(p); return; }
        fly(p);                                                        // the modifier is transient: a relog drops it
        if (!p.onGround()) VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.ONE_FOR_ALL.ordinal(), p.position(), p.position(), 0xFFFF9AD0, 11, 1f, p.getId(), OfaRules.FX_HOVER));
    }

    private static void fly(ServerPlayer p) {
        var at = p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (at != null) at.addOrUpdateTransientModifier(new AttributeModifier(FLY, 1.0, AttributeModifier.Operation.ADD_VALUE));
        var ab = p.getAbilities();
        if (!ab.mayfly) { ab.mayfly = true; p.onUpdateAbilities(); }
    }

    static void stop(ServerPlayer p) {
        if (!floating(p)) return;
        p.getPersistentData().remove(UNTIL);
        grace(p);
        var at = p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (at != null) at.removeModifier(FLY);
        var ab = p.getAbilities();
        if (ab.getFlyingSpeed() == SLOW) ab.setFlyingSpeed(NORMAL);
        if (!p.isCreative() && !p.isSpectator() && (at == null || p.getAttributeValue(NeoForgeMod.CREATIVE_FLIGHT) <= 0)) { ab.mayfly = false; ab.flying = false; }
        p.onUpdateAbilities();
    }

    private static void grace(ServerPlayer p) { p.getPersistentData().putLong(OfaWhip.GRACE, p.level().getGameTime() + 200); }
}
