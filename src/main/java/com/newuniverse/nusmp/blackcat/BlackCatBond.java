package com.newuniverse.nusmp.blackcat;

import com.newuniverse.nusmp.shishou.ShishouItem;
import com.newuniverse.nusmp.shishou.ShishouService;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Why: the sword bond. It is on only while a player of the line holds the one Shinso sword as its wielder, and it is asked fresh every time, so it ends the moment the sword or the race changes.
 * Every buff has its own switch in {@link BlackCatConfig}. Nothing here ticks; it only keeps a few game times per player, and tells the clients nearby which picture to draw ({@code vfx.client.flow.SwordBond}): one small packet when
 * something begins, for a blow on the armour at most one in 8 ticks, for the awakened blade at most one a tick and one a second while it burns.
 */
public final class BlackCatBond {
    private BlackCatBond() {}

    /** The power of a CAT_SWORD_BOND effect: which picture. A moon below 0 comes from the other side. */
    public static final int MEET = 1, TWIN = 2, CROSS = 3, ARMOUR = 4, BLOW = 5, MOON = 6, BLADE = 7;
    /** How long the pictures take; the armour gets {@link #LOOSE} ticks more for its plates to fly back. She greets the sword at most once in {@link #GREET} ticks. */
    static final int MEET_TICKS = 26, CROSS_TICKS = 17, MOON_TICKS = 12, LOOSE = 11, BLADE_TICKS = 26, GREET = 600;
    private static final int VIOLET = 0xFF9650EB;

    private static final class State { long twinUntil, twinReadyAt, armourUntil, armourReadyAt, greetAt, blowAt, moonAt; boolean other; }

    private static final Map<UUID, State> STATES = new HashMap<>();

    static boolean active(ServerPlayer p) {
        BlackCatConfig c = BlackCatConfig.get();
        if (!c.enabled || !c.swordBond || BlackCat.stepOf(p) == 0) return false;
        try {
            return ShishouService.holding(p);
        } catch (RuntimeException | LinkageError e) {
            return false;
        }
    }

    private static void look(ServerPlayer p, float what, Vec3 to, int ticks, long seed) {
        VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.CAT_SWORD_BOND.ordinal(), p.position(), to, VIOLET, ticks, what, p.getId(), seed));
    }
    private static void look(ServerPlayer p, int what, int ticks) { look(p, what, p.position(), ticks, 0); }

    /** She takes the sword in her hand. */
    static void taken(LivingEquipmentChangeEvent e) {
        if (e.getSlot() != EquipmentSlot.MAINHAND || !(e.getTo().getItem() instanceof ShishouItem) || e.getFrom().getItem() instanceof ShishouItem || !(e.getEntity() instanceof ServerPlayer p) || !active(p)) return;
        State s = STATES.computeIfAbsent(p.getUUID(), k -> new State());
        long now = p.level().getGameTime();
        if (BlackCatRules.waiting(now, s.greetAt)) return;
        s.greetAt = now + GREET;
        look(p, MEET, MEET_TICKS);
    }

    /** Twin Cast: called by the sword after one of its spells lands for its wielder. */
    public static void swordCast(ServerPlayer p) {
        BlackCatConfig c = BlackCatConfig.get();
        if (!c.twinCast || !active(p)) return;
        State s = STATES.computeIfAbsent(p.getUUID(), k -> new State());
        long now = p.level().getGameTime();
        if (BlackCatRules.waiting(now, s.twinReadyAt)) return;
        s.twinReadyAt = now + c.twinCastWaitSeconds * 20L;
        s.twinUntil = now + c.twinCastSeconds * 20L;
        look(p, TWIN, c.twinCastSeconds * 20);
    }

    /** A melee hit of the player: Shared Skills' bonus, and Twin Cast's if it is waiting (spent by this hit). */
    static float melee(ServerPlayer p, LivingEntity foe, float amount) {
        BlackCatConfig c = BlackCatConfig.get();
        if (!active(p)) return amount;
        double bonus = c.sharedSkills ? c.sharedMelee : 0;
        State s = STATES.get(p.getUUID());
        if (s != null && c.twinCast && BlackCatRules.waiting(p.level().getGameTime(), s.twinUntil)) {
            bonus += c.twinCastDamage;
            s.twinUntil = 0;
            s.moonAt = p.level().getGameTime();                             // the cross stands for this blow
            look(p, CROSS, foe.getBoundingBox().getCenter(), CROSS_TICKS, foe.getId());
            com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "blackcat.twin_cast");
        }
        return (float) (amount * (1 + bonus));
    }

    /** Sword Armour: damage the player is about to take. Starts by itself when the blow would leave them low; never during the Awakening. */
    static float armour(ServerPlayer p, float amount) {
        BlackCatConfig c = BlackCatConfig.get();
        if (!c.swordArmour || BlackCatAwakening.active(p) || !active(p)) return amount;
        State s = STATES.computeIfAbsent(p.getUUID(), k -> new State());
        long now = p.level().getGameTime();
        if (!BlackCatRules.waiting(now, s.armourUntil)) {
            if (BlackCatRules.waiting(now, s.armourReadyAt) || p.getHealth() - amount >= p.getMaxHealth() * c.swordArmourBelow) return amount;
            s.armourUntil = now + c.swordArmourSeconds * 20L;
            s.armourReadyAt = now + c.swordArmourWaitSeconds * 20L;
            com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "blackcat.armour");
            p.displayClientMessage(Component.translatableWithFallback("anime_multiverse.black_cat.sword_armour", "The sword wraps around you."), true);
            look(p, ARMOUR, c.swordArmourSeconds * 20 + LOOSE);
        } else if (!BlackCatRules.waiting(now, s.blowAt)) {
            s.blowAt = now + 8;
            look(p, BLOW, (int) (s.armourUntil - now) + LOOSE);
        }
        return (float) (amount * Math.max(0, 1 - c.swordArmourReduction));
    }

    /** Black Thunder Blade: the awakened hit is the sword's own. */
    static boolean blade(ServerPlayer p) {
        return BlackCatConfig.get().thunderBlade && p.getMainHandItem().getItem() instanceof ShishouItem && active(p);
    }

    /** The black thunder on the blade, told once a second while awakened. */
    static void burn(ServerPlayer p) { if (blade(p)) look(p, BLADE, BLADE_TICKS); }

    /** Each awakened blow of the sword leaves a black moon; a sweep through many foes leaves one. */
    static void moon(ServerPlayer p, LivingEntity foe) {
        State s = STATES.computeIfAbsent(p.getUUID(), k -> new State());
        long now = p.level().getGameTime();
        if (s.moonAt == now) return;
        s.moonAt = now;
        s.other = !s.other;
        look(p, s.other ? MOON : -MOON, foe.getBoundingBox().getCenter(), MOON_TICKS, foe.getId());
    }

    /** Admin: only the picture, no rule behind it. */
    static void show(ServerPlayer p, int what) {
        BlackCatConfig c = BlackCatConfig.get();
        var foe = p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(6)).stream().min(java.util.Comparator.comparingDouble(m -> m.distanceToSqr(p)));
        Vec3 at = foe.map(m -> m.getBoundingBox().getCenter()).orElseGet(() -> p.position().add(Vec3.directionFromRotation(0, p.getYRot()).scale(2.2)).add(0, 1, 0));
        int ticks = switch (what) { case MEET -> MEET_TICKS; case TWIN -> c.twinCastSeconds * 20; case CROSS -> CROSS_TICKS; case MOON -> MOON_TICKS; case BLADE -> 60; default -> c.swordArmourSeconds * 20 + LOOSE; };
        look(p, what, at, ticks, foe.map(net.minecraft.world.entity.Entity::getId).orElse(-1));
    }

    /** Faster Bond Growth: how many times a deed counts. */
    static int deeds(ServerPlayer p) {
        BlackCatConfig c = BlackCatConfig.get();
        return c.fasterGrowth && active(p) ? Math.max(1, c.fasterGrowthFactor) : 1;
    }

    /** Admin: Twin Cast and Sword Armour are ready again. */
    static void ready(ServerPlayer p) { STATES.remove(p.getUUID()); }
}
