package com.newuniverse.nusmp.book;

import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** What Food Magic does with {@link MagicWorkConfig#FOOD} on: the wolf also swallows the flying spells of grimoires (they are no projectiles), eaten magic becomes mana, and it can be served back. */
public final class FoodWork {
    private FoodWork() {}

    /** Well fed until; spells eaten and not served back yet; spells that gave mana in this meal; the last orange aura. */
    private static final String FED = "nusmp_food_fed", STOCK = "nusmp_food_stock", PAID = "nusmp_food_paid", AURA = "nusmp_food_aura";
    private static final int ORANGE = 0xFFFF9A3C;

    static boolean on() { return MagicWorkConfig.on(MagicWorkConfig.FOOD); }

    static boolean fed(ServerPlayer p) { return p.level().getGameTime() < p.getPersistentData().getLong(FED); }

    static int stock(ServerPlayer p) { return fed(p) ? p.getPersistentData().getInt(STOCK) : 0; }

    /** {@code n} spells went down: the meal is remembered and seen. Returns how many of them still give mana in this meal. */
    static int ate(ServerPlayer p, int n) {
        if (n <= 0) return 0;
        CompoundTag d = p.getPersistentData();
        long now = p.level().getGameTime();
        boolean fed = fed(p);
        int paid = fed ? d.getInt(PAID) : 0, pay = MagicWorkRules.pays(paid, n);
        d.putInt(PAID, paid + pay);
        d.putInt(STOCK, Math.min(MagicWorkRules.STOCK, (fed ? d.getInt(STOCK) : 0) + n));
        d.putLong(FED, now + MagicWorkRules.FED);
        if (now - d.getLong(AURA) >= 40) {                                     // the gain is seen: the orange blaze
            d.putLong(AURA, now);
            VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.SPIRIT_AURA, p, p.position().add(0, 1, 0), ORANGE, 60, 1f);
        }
        return pay;
    }

    /** The flying grimoire spells of others within {@code r}, at most {@code max}, become mana and health. {@code thrown}: how many projectiles this bite has eaten (and paid) already. */
    static int swallow(ServerPlayer p, Vec3 c, double r, int max, double mana, int thrown) {
        int n = max <= 0 ? 0 : SpellRuntime.dissolveBolts(p.serverLevel(), c, r, p, max);
        ate(p, thrown);
        feed(p, ate(p, n), mana);
        return n;
    }

    /** The same with everything that is thrown. */
    static int eat(ServerPlayer p, Vec3 c, double r, int max, double mana) {
        int n = 0;
        for (Projectile pr : WikiSpells.enemyShots(p, new AABB(c, c).inflate(r))) {
            if (n >= max) break;
            pr.discard();
            n++;
        }
        n += n >= max ? 0 : SpellRuntime.dissolveBolts(p.serverLevel(), c, r, p, max - n);
        feed(p, ate(p, n), mana);
        return n;
    }

    /** Each blow of the Ultimate also eats the spells that fly in its area. */
    public static void feast(ServerPlayer p, Vec3 c, double r) { if (on()) eat(p, c, r, MagicWorkRules.FEAST_SPELLS, MagicWorkRules.FEAST_MANA); }

    private static void feed(ServerPlayer p, int spells, double mana) {
        if (spells <= 0) return;
        WikiSpells.giveManaFrac(p, mana * spells);
        BalanceLaw.heal(p, MagicWorkRules.BITE_HEAL * spells);
    }

    /** Tests: the meal is over. */
    static void hungry(ServerPlayer p) { p.getPersistentData().remove(FED); }

    // ---------------------------------------------------------------- called by MagicWork
    /** The strength of a hit: Feast Strike serves a piece of eaten magic back, pies are heavier while well fed. */
    static float raw(ServerPlayer p, String page, float raw) {
        if (page.equals("food_strike") && stock(p) > 0) {
            p.getPersistentData().putInt(STOCK, stock(p) - 1);
            return raw + MagicWorkRules.SERVED_BACK;
        }
        return page.equals("pie_barrage") && fed(p) ? raw * MagicWorkRules.FED_PIES : raw;
    }

    static void hit(ServerPlayer p, LivingEntity t, String page) {
        double bite = MagicWorkRules.bite(page);
        if (bite > 0) WikiSpells.giveMana(p, WikiSpells.drainMana(t, bite));
    }

    static void cast(ServerPlayer p, String page) {
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1f);
        switch (page) {
            case "restoring_plate" -> { for (LivingEntity f : FoodArts.friends(p, p.position(), 6)) CottonWork.refresh(f, MagicWorkRules.WARM_PLATE_MANA); }
            case "carving_cleave" -> eat(p, eye.add(look.scale(2.5)), 2.5, MagicWorkRules.CUTLERY, MagicWorkRules.SPEARED_MANA);
            case "fork_skewer" -> {                                           // what the fork meets on its way
                int[] left = {MagicWorkRules.CUTLERY};
                SpellRuntime.zone(p.serverLevel(), 16, 2, age -> {
                    if (left[0] > 0 && !SpellRuntime.gone(p, p.serverLevel())) left[0] -= eat(p, eye.add(look.scale(1.8 * age)), 2, left[0], MagicWorkRules.SPEARED_MANA);
                });
            }
            default -> { }
        }
    }
}
