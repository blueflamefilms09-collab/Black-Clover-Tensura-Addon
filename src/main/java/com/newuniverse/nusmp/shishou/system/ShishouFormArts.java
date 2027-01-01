package com.newuniverse.nusmp.shishou.system;

import com.newuniverse.nusmp.shishou.ShishouData;
import com.newuniverse.nusmp.shishou.ShishouForms;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Why (owner, 2026-12-22): the forms no longer all throw the sword. Right click per form: katana = dash cut, spear = lunge, daggers = step behind the target, greatsword = ground slam, armour = bulwark push (shield = block, in the item).
 * Server only. Worst case per use: one box query, 10 hits, one effect packet; nothing ticks. The item cooldown is the rest; the sword's mana pays.
 */
public final class ShishouFormArts {
    private ShishouFormArts() {}

    public static void use(ServerPlayer p, ShishouForms form, Item item) {
        if (p.isSpectator() || !SystemCast.wielder(p) || p.getCooldowns().isOnCooldown(item)) return;
        ServerLevel sl = p.serverLevel();
        if (!ShishouData.get().record().spend(sl.getGameTime(), 20.0)) { p.displayClientMessage(Component.literal("《Not enough sword mana.》").withStyle(ChatFormatting.GRAY), true); return; }
        double base = p.getAttributeValue(Attributes.ATTACK_DAMAGE);
        Vec3 look = p.getLookAngle(), flat = new Vec3(look.x, 0, look.z).normalize(), from = p.position().add(0, 1.0, 0);
        switch (form) {
            case KATANA -> { push(p, flat.scale(1.4)); line(p, sl, from, flat, 6.0, base * 1.2, 6); VfxSpawn.send(sl, VfxShape.SPATIAL_RIFT, from.add(flat.scale(3)), from.add(flat.scale(4)), 0xFFB6F2FF, 14, 1.0f); }
            case SPEAR -> { push(p, flat.scale(0.9)); line(p, sl, from, look, 8.0, base * 1.3, 6); VfxSpawn.send(sl, VfxShape.LIGHTNING_SPEAR, from, from.add(look.scale(8)), 0xFF7FEBFF, 14, 1.0f); }
            case DAGGERS -> behind(p, sl, base * 1.6);
            case GREATSWORD -> {
                int n = 0;
                for (LivingEntity t : sl.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(4.0, 1.5, 4.0), x -> SystemCast.foe(p, x))) {
                    if (n++ >= 10) break;
                    SystemCast.hit(p, sl, t, base * 1.1);
                    t.push(0, 0.5, 0);
                    t.hurtMarked = true;
                }
                VfxSpawn.send(sl, VfxShape.MAGIC_CIRCLE, p.position().add(0, 0.1, 0), p.position().add(0, 1.1, 0), 0xFFFFD76A, 16, 2.0f);
            }
            case ARMOUR -> {                                                                                      // Bulwark: throw back everything close and harden
                int n = 0;
                for (LivingEntity t : sl.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(4.0, 1.5, 4.0), x -> SystemCast.foe(p, x))) {
                    if (n++ >= 10) break;
                    t.knockback(1.4, p.getX() - t.getX(), p.getZ() - t.getZ());
                    t.hurtMarked = true;
                }
                p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 160, 1));
                VfxSpawn.send(sl, VfxShape.MAGIC_CIRCLE, p.position().add(0, 1.0, 0), p.position().add(0, 2.0, 0), 0xFFC0D1DB, 20, 2.0f);
            }
            default -> { return; }
        }
        sl.playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, form == ShishouForms.GREATSWORD ? 0.6f : 1.3f);
        SystemData data = SystemData.get(p.getServer());                                                          // mastery (owner): the full rest at first, a fifth of it once mastered
        int m = data.state().formMastery(form.ordinal());
        p.getCooldowns().addCooldown(item, (int) Math.round((switch (form) { case KATANA -> 60; case SPEAR -> 80; case DAGGERS -> 100; default -> 120; }) * SystemCastRules.masteryRest(m)));
        data.state().setFormMastery(form.ordinal(), m + 1);
        data.touch();
    }

    /** The shield's ability (owner): it blocks like any shield, and a blocked blow from close by is thrown back. Its own rest, shortened by mastery; an item cooldown would stop the blocking. */
    public static void onBlock(net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !e.getBlocked() || !SystemCast.wielder(p)) return;
        if (!(p.getUseItem().getItem() instanceof com.newuniverse.nusmp.shishou.ShishouFormItem i) || i.form != ShishouForms.SHIELD) return;
        if (!(e.getDamageSource().getDirectEntity() instanceof LivingEntity foe) || !SystemCast.foe(p, foe)) return;                  // melee only: arrows are just blocked
        ServerLevel sl = p.serverLevel();
        long now = sl.getGameTime();
        if (now < p.getPersistentData().getLong("nusmp_guard_ready") || !ShishouData.get().record().spend(now, 10.0)) return;
        SystemData data = SystemData.get(p.getServer());
        int m = data.state().formMastery(ShishouForms.SHIELD.ordinal());
        p.getPersistentData().putLong("nusmp_guard_ready", now + Math.round(100 * SystemCastRules.masteryRest(m)));
        data.state().setFormMastery(ShishouForms.SHIELD.ordinal(), m + 1);
        data.touch();
        SystemCast.hit(p, sl, foe, p.getAttributeValue(Attributes.ATTACK_DAMAGE) + 4.0);
        foe.knockback(1.2, p.getX() - foe.getX(), p.getZ() - foe.getZ());
        foe.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
        VfxSpawn.send(sl, VfxShape.MAGIC_CIRCLE, p.position().add(0, 1.0, 0), p.position().add(0, 2.0, 0), 0xFF7FEBFF, 12, 1.2f);
    }

    /** A blow of the thrown base form, credited to the wielder like the other forms' moves. */
    public static void thrownHit(ServerPlayer p, ServerLevel sl, LivingEntity t, float damage) {
        SystemCast.hit(p, sl, t, damage);
        sl.playSound(null, t.blockPosition(), SoundEvents.TRIDENT_HIT, SoundSource.PLAYERS, 0.8f, 1.3f);
    }

    private static void push(ServerPlayer p, Vec3 v) { p.setDeltaMovement(v.x, 0.15, v.z); p.hurtMarked = true; }

    private static void line(ServerPlayer p, ServerLevel sl, Vec3 from, Vec3 dir, double range, double raw, int cap) {
        int n = 0;
        for (LivingEntity t : sl.getEntitiesOfClass(LivingEntity.class, new AABB(from, from.add(dir.scale(range))).inflate(1.5), x -> SystemCast.foe(p, x))) {
            if (n >= cap) break;
            Vec3 c = t.getBoundingBox().getCenter().subtract(from);
            double along = c.dot(dir);
            if (along < 0 || along > range || c.subtract(dir.scale(along)).lengthSqr() > 2.25) continue;
            SystemCast.hit(p, sl, t, raw);
            n++;
        }
    }

    /** Behind the nearest foe along the look within 8 blocks, when there is room to stand there. */
    private static void behind(ServerPlayer p, ServerLevel sl, double raw) {
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        LivingEntity best = null;
        for (LivingEntity t : sl.getEntitiesOfClass(LivingEntity.class, new AABB(eye, eye.add(look.scale(8))).inflate(1.5), x -> SystemCast.foe(p, x)))
            if (p.hasLineOfSight(t) && t.getBoundingBox().getCenter().subtract(eye).normalize().dot(look) > 0.9 && (best == null || t.distanceToSqr(p) < best.distanceToSqr(p))) best = t;
        if (best == null) return;
        Vec3 back = Vec3.directionFromRotation(0, best.getYRot()).scale(-(best.getBbWidth() / 2 + 0.8));
        Vec3 to = best.position().add(back);
        if (sl.noCollision(p, p.getBoundingBox().move(to.subtract(p.position())))) p.teleportTo(sl, to.x, to.y, to.z, best.getYRot(), 0f);
        SystemCast.hit(p, sl, best, raw);
    }
}
