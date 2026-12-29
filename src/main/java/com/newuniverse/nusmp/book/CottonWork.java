package com.newuniverse.nusmp.book;

import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.blackclover.GrimoirePages;
import com.newuniverse.nusmp.entity.CottonCloudEntity;
import com.newuniverse.nusmp.entity.CottonSheepEntity;
import com.newuniverse.nusmp.song.SongEffects;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;

/** What Cotton Magic does with {@link MagicWorkConfig#COTTON} on: plates carried to friends, sleep in the wool, wool that sticks. */
public final class CottonWork {
    private CottonWork() {}

    /** When this one may be put to sleep, or held by thrown wool, again; until when it is a sleeper of ours; when its sleep is due. */
    private static final String SLEEP_REST = "nusmp_wool_sleep_rest", HOLD_REST = "nusmp_wool_hold_rest", SLEEPER = "nusmp_wool_sleep", DROWSY = "nusmp_wool_drowsy";

    static boolean on() { return MagicWorkConfig.on(MagicWorkConfig.COTTON); }

    // ---------------------------------------------------------------- sleep
    /** Falls asleep in the wool: it cannot walk, strike or cast until it is over or something hurts it (SongTicker wakes it). Returns the ticks, 0 = it does not sleep. */
    static int sleep(LivingEntity t, int base, boolean wrapped) {
        CompoundTag d = t.getPersistentData();
        long now = t.level().getGameTime();
        if (!t.isAlive() || !MagicWorkRules.rested(now, d.getLong(SLEEP_REST))) return 0;
        int ticks = BalanceLaw.controlTicks(t, base);
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 6));                  // 6: the one that goes when it wakes
        d.putLong(SongEffects.SLEEP_UNTIL, now + ticks);
        d.putLong(SLEEPER, now + ticks);
        d.putLong(SLEEP_REST, now + ticks + MagicWorkRules.SLEEP_REST);
        if (t instanceof Mob m) { m.setTarget(null); m.getNavigation().stop(); }
        if (wrapped && t.level() instanceof ServerLevel sl) CottonCloudEntity.asleep(sl, t, ticks);
        return ticks;
    }

    public static boolean asleep(LivingEntity t) {
        CompoundTag d = t.getPersistentData();
        long now = t.level().getGameTime();
        return now < d.getLong(SLEEPER) && now < d.getLong(SongEffects.SLEEP_UNTIL);
    }

    /** Sleeps once the page is done with it: every hit puts the moment off, and only the last one counts. */
    private static void drowsy(LivingEntity t, String page) {
        if (!(t.level() instanceof ServerLevel sl) || !MagicWorkRules.rested(sl.getGameTime(), t.getPersistentData().getLong(SLEEP_REST))) return;
        long at = sl.getGameTime() + MagicWorkRules.drowsy(page);
        t.getPersistentData().putLong(DROWSY, at);
        SpellRuntime.later(sl, MagicWorkRules.drowsy(page), () -> {
            if (t.level() == sl && t.getPersistentData().getLong(DROWSY) == at) sleep(t, MagicWorkRules.sleep(page), !page.startsWith("ultimate_"));
        });
    }

    // ---------------------------------------------------------------- wool that sticks
    static boolean stick(LivingEntity t) {
        CompoundTag d = t.getPersistentData();
        long now = t.level().getGameTime();
        if (!t.isAlive() || !MagicWorkRules.rested(now, d.getLong(HOLD_REST))) return false;
        d.putLong(HOLD_REST, now + MagicWorkRules.WOOL_HOLD + MagicWorkRules.WOOL_REST);
        WikiSpells.root(t, MagicWorkRules.WOOL_HOLD);
        if (t.level() instanceof ServerLevel sl) CottonCloudEntity.wrap(sl, t, MagicWorkRules.WOOL_HOLD);
        return true;
    }

    // ---------------------------------------------------------------- plates
    /** A cook carries a plate from the kitchen to every friend (at most {@link MagicWorkRules#CARRIERS}); {@code eat} happens when it is there. */
    static void serve(ServerLevel sl, Vec3 kitchen, List<? extends LivingEntity> friends, Consumer<LivingEntity> eat) {
        int n = 0;
        for (LivingEntity f : friends) {
            if (n++ >= MagicWorkRules.CARRIERS) break;
            Runnable there = () -> {
                if (!f.isAlive() || f.isRemoved() || f.level() != sl || f.distanceToSqr(kitchen) > MagicWorkRules.CARRY_REACH * MagicWorkRules.CARRY_REACH) return;
                eat.accept(f);
                sl.playSound(null, f.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.8f, 1.1f);
            };
            Vec3 way = f.position().subtract(kitchen).multiply(1, 0, 1);
            Vec3 beside = f.position().subtract(way.lengthSqr() < 0.01 ? new Vec3(0, 0, 1) : way.normalize());
            if (CottonSheepEntity.serve(sl, kitchen, beside, there) == null) there.run();
        }
    }

    /** Mana from a plate, and the friend blazes for a moment in the colour of their OWN magic. */
    static void refresh(LivingEntity f, double mana) {
        WikiSpells.giveManaFrac(f, mana);
        if (!(f instanceof ServerPlayer p)) return;
        int color = GrimoirePages.grimoireOf(p).map(i -> i.getSkill() instanceof GrimoireBook b ? b.colorNow() : 0xFFFFF4E6).orElse(0xFFFFF4E6);
        VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.SPIRIT_AURA, p, p.position().add(0, 1, 0), color, 60, 1f);
    }

    /** Admin and tests: it may be put to sleep and held again at once. */
    static void rest(LivingEntity t) { t.getPersistentData().remove(SLEEP_REST); t.getPersistentData().remove(HOLD_REST); }

    // ---------------------------------------------------------------- called by MagicWork
    static void hit(LivingEntity t, String page) {
        if (MagicWorkRules.sleep(page) > 0 && !page.equals("sleeping_sheep_strike")) drowsy(t, page);      // the strike puts to sleep itself, where its sheep lands
        else if (MagicWorkRules.sticks(page)) stick(t);
    }

    static void cast(ServerPlayer p, String page) {
        if (page.equals("cotton_candy_snack")) serve(p.serverLevel(), p.position(), FoodArts.friends(p, p.position(), 4), f -> refresh(f, MagicWorkRules.SNACK_MANA));
    }
}
