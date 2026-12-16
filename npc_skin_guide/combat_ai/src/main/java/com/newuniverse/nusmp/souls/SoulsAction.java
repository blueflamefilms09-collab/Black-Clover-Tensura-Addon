package com.newuniverse.nusmp.souls;

import com.newuniverse.nusmp.anim.CastAnimPayload;
import com.newuniverse.nusmp.entity.TensuraCaster;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** What a {@link SoulsMove} does in the world. The brain decides, this carries out. */
public interface SoulsAction {
    /** The tell starts: animation, circle, sound. Return false when the move is impossible (the brain then takes another one). */
    boolean begin(Mob mob, LivingEntity target, int windUp);
    /** The tell is over: the blow or spell happens now. */
    void strike(Mob mob, LivingEntity target);

    /** Plays one of the mod's body clips (cast_chant, cast_release_thrust, cast_weapon_katana, fire_punch_a ...) on an NPC. */
    static void clip(Mob mob, String clip) { if (clip != null) PacketDistributor.sendToPlayersTrackingEntity(mob, new CastAnimPayload(mob.getId(), clip)); }

    /**
     * A weapon blow in a cone in front of the body.
     * @param tell  clip for the wind-up. A melee blow without one is unfair: the player sees nothing to dodge
     * @param blow  clip for the hit, or null for the vanilla arm swing
     * @param arc   whole angle in degrees
     * @param sweep hits every player in the cone, not only the target
     * Damage is the mob's attack attribute through vanilla, so armour, engravings and events count.
     */
    static SoulsAction melee(String tell, String blow, double reach, double arc, boolean sweep) {
        return new SoulsAction() {
            @Override public boolean begin(Mob mob, LivingEntity target, int windUp) { clip(mob, tell); return true; }
            @Override public void strike(Mob mob, LivingEntity target) {
                if (blow == null) mob.swing(InteractionHand.MAIN_HAND); else clip(mob, blow);
                List<? extends LivingEntity> in = !sweep ? List.of(target) : mob.level().getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(reach),
                        e -> e == target || e instanceof Player p && !p.isCreative() && !p.isSpectator() && !mob.isAlliedTo(p));
                Vec3 look = Vec3.directionFromRotation(0, mob.getYRot());
                double cos = Math.cos(Math.toRadians(Math.min(360, arc) / 2));
                for (LivingEntity e : in) {
                    Vec3 d = e.position().subtract(mob.position()).multiply(1, 0, 1);
                    double gap = d.length() - (mob.getBbWidth() + e.getBbWidth()) / 2;
                    if (!e.isAlive() || gap > reach || Math.abs(e.getY() - mob.getY()) > 3 || !mob.hasLineOfSight(e)) continue;
                    if (d.lengthSqr() > .04 && d.normalize().dot(look) < cos) continue;         // it stepped past the blade: a clean dodge
                    mob.doHurtTarget(e);
                }
            }
        };
    }

    /** One Tensura skill or magic, driven the way a player's key does it (press, hold during the tell, release). Teach it first with TensuraCaster.learn and give mana with ensureMana. */
    static SoulsAction tensura(ResourceLocation skill, String chant, String release) {
        return new SoulsAction() {
            @Override public boolean begin(Mob mob, LivingEntity target, int windUp) {
                if (TensuraCaster.cast(mob, target, List.of(skill), windUp) == null) return false;   // not ready, or not castable by a mob
                clip(mob, chant);
                return true;
            }
            @Override public void strike(Mob mob, LivingEntity target) { clip(mob, release); }
        };
    }

    /** One of the mod's own spells or a self-written effect. {@code tell} (circle, sound; may be null) and {@code spell} run on the server. */
    static SoulsAction spell(String chant, String release, BiConsumer<Mob, LivingEntity> tell, BiConsumer<Mob, LivingEntity> spell) {
        return new SoulsAction() {
            @Override public boolean begin(Mob mob, LivingEntity target, int windUp) { clip(mob, chant); if (tell != null) tell.accept(mob, target); return true; }
            @Override public void strike(Mob mob, LivingEntity target) { clip(mob, release); spell.accept(mob, target); }
        };
    }
}
