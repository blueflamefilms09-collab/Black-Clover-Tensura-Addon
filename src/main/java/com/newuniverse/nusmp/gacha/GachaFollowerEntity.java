package com.newuniverse.nusmp.gacha;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.EnumSet;
import java.util.UUID;

/**
 * 6.26.0: the follower is now a real Tensura subordinate (it extends Tensura's humanoid base, so it has Tensura's right-click order cycle and its equipment screen on sneak + right-click; the same class and entity id, and it is still never saved).
 * Why (6.11.0): a follower won from the Unlimited Gacha. Loyal to one owner, never saved, never targets or hurts players. One small goal does all the thinking, every 10 ticks: assist the owner's target, hold or follow by the
 * order (0 follow, 1 guard, 2 assist, 3 stay), melee at 2 blocks or (archers, mages) a ranged hit up to 12 blocks every 30 ticks. No world scan, no projectile entities. Stats come from the card's level, clamped to the owner's EP.
 */
public class GachaFollowerEntity extends io.github.manasmods.tensura.entity.template.TensuraHumanoidEntity {
    private static final EntityDataAccessor<Integer> CARD = SynchedEntityData.defineId(GachaFollowerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STARS = SynchedEntityData.defineId(GachaFollowerEntity.class, EntityDataSerializers.INT);
    private UUID owner;
    private int order;
    private double dmg = 4;
    private double homeX, homeY, homeZ;
    private int swing;
    private final int[] castCd = new int[Math.max(com.newuniverse.nusmp.skill.rules.TidecallerRules.MODES, com.newuniverse.nusmp.skill.kit.KitRules.MAX_ACTIVES)];
    private int castGap;
    private long perkReadyAt;

    public GachaFollowerEntity(EntityType<? extends GachaFollowerEntity> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder attributes() {
        return io.github.manasmods.tensura.entity.template.TensuraTamableEntity.setAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 4.0).add(Attributes.FOLLOW_RANGE, 24.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.6).add(Attributes.ARMOR, 0.0).add(Attributes.ARMOR_TOUGHNESS, 0.0);
    }

    /** Entity event: a mage's or archer's plain shot has just left (one small packet to those who see it, at most every 30 ticks). The client plays it from there. */
    private static final byte SHOT = 77;
    /** Entity event: an archer raises the bow for its first shot; the arrow leaves {@link #RAISE} ticks later. */
    private static final byte AIM = 78;
    private static final int RAISE = 22, AT_REST = 45;
    /** Server: when it last shot and when it last raised the bow. */
    private int lastShot = -1000, raisedAt = -1000;
    /** Client: the tick of the last shot, or a time long gone. */
    private int shotAt = -1000;
    private boolean firstShot, raised;
    public float sinceShot(float partial) { return tickCount - shotAt + partial; }
    /** How much of the shot's pose counts: the bow is raised within six ticks (from tick 8 of the cycle), the next shots follow without a seam, the last ends at rest by itself. */
    public float shotShare(float t) { return raised ? Math.max(0f, Math.min(1f, (t - (30 - RAISE)) / 6f)) : firstShot ? Math.min(1f, t / 2f) : 1f; }
    @Override public void handleEntityEvent(byte id) { if (id == AIM) { raised = true; shotAt = tickCount - (30 - RAISE); } else if (id == SHOT) { firstShot = tickCount - shotAt > AT_REST; raised = false; shotAt = tickCount; if (cardInfo().role() == 1) swing(net.minecraft.world.InteractionHand.MAIN_HAND); } else super.handleEntityEvent(id); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(CARD, 0); b.define(STARS, 0); }

    /** The bow of the archers who have their own; the others draw and loose like any of them. */
    private void bowSound(String card, String what) {
        String bow = switch (card) { case "heavenpiercer" -> "bow_feather"; case "void_fletcher" -> "bow_void"; case "veil_empress" -> "bow_veil"; case "thornbow" -> "bow_briar"; case "mistwalker" -> "bow_rain"; case "ravenshot" -> "bow_raven"; case "abyss_harpooner" -> "harpoon"; default -> "bow"; };
        if (level() instanceof net.minecraft.server.level.ServerLevel l) FollowerSounds.play(l, position(), bow + what, 0.6f);
    }

    public int card() { return entityData.get(CARD); }
    public int stars() { return entityData.get(STARS); }
    public GachaCards.Card cardInfo() { return GachaCards.ALL.get(Math.max(0, Math.min(GachaCards.ALL.size() - 1, card()))); }
    public UUID owner() { return owner; }
    double hitDamage() { return dmg; }
    public void setOrder(int o) {
        order = o; homeX = getX(); homeY = getY(); homeZ = getZ();
        int st = GachaOrderMap.stateOf(o);                                                    // keep Tensura's flags in step with the order
        setOrderedToSit(st == 2); setInSittingPose(st == 2); setWandering(st == 1);
    }

    public int order() { return order; }
    long perkReadyAt() { return perkReadyAt; }
    void setPerkReadyAt(long t) { perkReadyAt = t; }

    /** Sets the card, the owner and the stats; call once after creating. */
    public void setup(UUID ownerId, int cardIdx, int stars, double ownerEp) {
        owner = ownerId; entityData.set(CARD, cardIdx); entityData.set(STARS, stars);
        GachaCards.Card c = GachaCards.ALL.get(cardIdx);
        boolean v2 = com.newuniverse.nusmp.NUConfig.FOLLOWER_STATS_V2.get();                    // 6.49.0: Tensura-sized stats by rank (FollowerStatRules); off = the old numbers
        int tier = FollowerStatRules.tier(c.rarity());
        double power = v2 ? FollowerStatRules.power(c.level()) : GachaRules.power(c.level(), ownerEp);
        double hp = v2 ? FollowerStatRules.hp(power, stars) : GachaRules.hp(power, stars);
        dmg = v2 ? FollowerStatRules.damage(power, stars) : GachaRules.damage(power, stars);
        if (v2) {
            var ar = getAttribute(Attributes.ARMOR); if (ar != null) ar.setBaseValue(FollowerStatRules.armor(tier));
            var to = getAttribute(Attributes.ARMOR_TOUGHNESS); if (to != null) to.setBaseValue(FollowerStatRules.toughness(tier));
            var kb = getAttribute(Attributes.KNOCKBACK_RESISTANCE); if (kb != null) kb.setBaseValue(FollowerStatRules.knockback(tier));
        }
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(hp);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(dmg);
        setHealth((float) hp);
        setCustomName(net.minecraft.network.chat.Component.literal(c.name()));
        setPersistenceRequired();
        energyEp = v2 ? power * FollowerStatRules.epMult(tier) : power;
        syncEnergy();    // 6.27.0: Tensura's appraisal reads EP, magicule and aura from the card's power
        if (c.id().equals("moonblade")) {          // 6.21.0: the Dancer holds his two blades (server side; synced to clients as normal equipment)
            addFakeItem(net.minecraft.world.entity.EquipmentSlot.MAINHAND, FollowerGear.engraved(new net.minecraft.world.item.ItemStack(com.newuniverse.nusmp.item.NUItems.WAXING_MOONBLADE.get()), level().registryAccess()));      // a "fake" item of Tensura's screen: shown, never takeable (no duplicating the pair)
            addFakeItem(net.minecraft.world.entity.EquipmentSlot.OFFHAND, FollowerGear.engraved(new net.minecraft.world.item.ItemStack(com.newuniverse.nusmp.item.NUItems.WANING_MOONBLADE.get()), level().registryAccess()));
            setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 0f);
            setDropChance(net.minecraft.world.entity.EquipmentSlot.OFFHAND, 0f);
        }
        boolean own = c.id().equals("moonblade") || holdsOwnWeapon(c.id());
        if (com.newuniverse.nusmp.NUConfig.FOLLOWER_GEAR.get()) FollowerGear.equip(this, c, !own);     // 6.77.0: armour and a weapon for every card
        holdGachaWeapon(c.id());                  // ART-2 phase 4: the UR / SUR followers hold their own Blender weapon
        if (v2) KitFollower.learnRank(this, tier);
        KitFollower.learn(this);                                                                  // follower kits: it holds its own skills, passives toggled on (docs/gacha/follower_kits.md)
    }

    private double energyEp;

    private static boolean holdsOwnWeapon(String id) { return java.util.Set.of("tidecaller", "ember_archmage", "winterfang", "hollow_star", "last_bulwark", "crimson_sovereign", "veil_empress", "fenrir").contains(id); }

    /** 6.77.0 (owner: magicule 6,670 of 21,215 max, aura not matching): max magicule = max aura = EP / 2 (Tensura's split) and both are full. Run at setup and again once Tensura has settled the entity. */
    private void syncEnergy() {
        if (energyEp <= 0) return;
        double each = FollowerStatRules.maxEach(energyEp);
        com.newuniverse.nusmp.avatar.TensuraBridge.setEnergy(this, energyEp, each, each);
    }

    /** Tensura resets the maximum when a creature joins the world: until the next sync the full aura was above it, and Tensura then hurts the creature with Insanity (the red flash after a call). So sync at once. */
    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (!level().isClientSide) syncEnergy();
    }

    /** ART-2 phase 4: the weapon each UR / SUR follower holds (server side, a "fake" item: shown, never takeable). The Winterfang holds its dagger in both hands. */
    private void holdGachaWeapon(String id) {
        net.minecraft.world.item.Item main = gachaWeapon(id);
        if (main == null) return;
        addFakeItem(net.minecraft.world.entity.EquipmentSlot.MAINHAND, FollowerGear.engraved(new net.minecraft.world.item.ItemStack(main), level().registryAccess()));
        setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 0f);
        if (id.equals("winterfang")) {
            addFakeItem(net.minecraft.world.entity.EquipmentSlot.OFFHAND, FollowerGear.engraved(new net.minecraft.world.item.ItemStack(main), level().registryAccess()));
            setDropChance(net.minecraft.world.entity.EquipmentSlot.OFFHAND, 0f);
        }
    }

    /** The weapon of a card that has one of its own, or null. */
    static net.minecraft.world.item.Item gachaWeapon(String id) {
        return switch (id) {
            case "ember_archmage" -> com.newuniverse.nusmp.item.NUItems.EMBERWAKE_STAFF.get();
            case "winterfang" -> com.newuniverse.nusmp.item.NUItems.RIMEFANG_DAGGER.get();
            case "hollow_star" -> com.newuniverse.nusmp.item.NUItems.STARLESS_ORRERY.get();
            case "last_bulwark" -> com.newuniverse.nusmp.item.NUItems.BASTION_AEGIS.get();
            case "crimson_sovereign" -> com.newuniverse.nusmp.item.NUItems.SANGUINE_REGALIA.get();
            case "veil_empress" -> com.newuniverse.nusmp.item.NUItems.VEILBOW.get();
            case "fenrir" -> com.newuniverse.nusmp.item.NUItems.BROKENBOND.get();
            case "tidecaller" -> com.newuniverse.nusmp.item.NUItems.WAVECALLER_STAFF.get();      // 6.77.2 (owner: the Wavecaller Adept had no weapon)
            default -> null;
        };
    }

    private FollowerWits wits;
    FollowerWits wits() { return wits == null ? wits = new FollowerWits(this) : wits; }
    /** For the admin command: every move is ready again. */
    void readyAll() { java.util.Arrays.fill(castCd, 0); castGap = 0; }

    @Override protected void registerGoals() { goalSelector.addGoal(0, new net.minecraft.world.entity.ai.goal.FloatGoal(this)); goalSelector.addGoal(1, new Brain()); }
    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override protected boolean shouldDespawnInPeaceful() { return false; }                     // a summoned follower stays on Peaceful too
    @Override public boolean canBeLeashed() { return false; }
    @Override public void addAdditionalSaveData(CompoundTag t) { }
    @Override public void readAdditionalSaveData(CompoundTag t) { }
    @Override public boolean isFood(net.minecraft.world.item.ItemStack s) { return false; }                // a follower is never fed or tamed with food: it comes from a card
    @Override public boolean isTamingFood(net.minecraft.world.item.ItemStack s) { return false; }

    /** A held item is a gift (the trust system); an empty hand goes to Tensura: right-click cycles follow / wander / stay, sneak + right-click opens the equipment screen. Only the owner. */
    @Override
    public net.minecraft.world.InteractionResult mobInteract(Player p, net.minecraft.world.InteractionHand hand) {
        if (owner == null || !owner.equals(p.getUUID())) return net.minecraft.world.InteractionResult.PASS;
        if (hand != net.minecraft.world.InteractionHand.MAIN_HAND) return net.minecraft.world.InteractionResult.PASS;
        net.minecraft.world.item.ItemStack held = p.getMainHandItem();
        if (held.isEmpty() && p.isSprinting()) {                                                  // 6.27.0: the follower's own interaction
            if (!level().isClientSide && p instanceof ServerPlayer sp) FollowerPerks.use(sp, this);
            return net.minecraft.world.InteractionResult.SUCCESS;
        }
        if (!held.isEmpty()) {
            if (level().isClientSide || !(p instanceof ServerPlayer sp)) return net.minecraft.world.InteractionResult.SUCCESS;
            FollowerTrust.gift(sp, this, held);
            return net.minecraft.world.InteractionResult.SUCCESS;
        }
        net.minecraft.world.InteractionResult r = super.mobInteract(p, hand);
        if (!level().isClientSide) order = GachaOrderMap.orderAfter(order, isOrderedToSit(), isWandering());
        return r;
    }

    /** 6.59.0 (owner: followers took random "magical poison" tick damage): Tensura's energy upkeep (ExistenceStorage.handleEnergyRegen) gives Magicule Poisoning to a being whose magicule runs low, and a card's energy is set from its level, not grown like a player's. A follower is a summoned spirit of the Gacha, so it cannot be poisoned that way. */
    @Override
    public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance e) {
        if (e.getEffect().unwrapKey().map(k -> k.location().getPath()).orElse("").equals("magicule_poison")) return false;
        return super.canBeAffected(e);
    }

    @Override
    public boolean hurt(DamageSource s, float a) {
        var src = s.getEntity();
        if (src != null && (src.getUUID().equals(owner) || (src instanceof GachaFollowerEntity f && owner != null && owner.equals(f.owner)))) return false;
        return super.hurt(s, a);
    }

    @Override
    public void die(DamageSource s) {
        super.die(s);
        if (!level().isClientSide) GachaService.onDown(this);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (tickCount == 5 || tickCount == 60) syncEnergy();
        if (owner != null && tickCount % 40 == 0 && !(level().getPlayerByUUID(owner) instanceof ServerPlayer)) discard();
        if (owner != null && tickCount % com.newuniverse.nusmp.skill.kit.KitRules.PASSIVE_PERIOD == 0 && KitFollower.enabled(this) && level().getPlayerByUUID(owner) instanceof ServerPlayer op) KitFollower.passives(this, op);
    }

    private final class Brain extends Goal {
        private LivingEntity target;
        /** Since when it has been fighting, and when it last had a foe. */
        private int fightFrom, foughtAt = -1000;
        Brain() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { return owner != null; }
        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            Player o = level().getPlayerByUUID(owner);
            if (o == null) return;
            if (swing > 0) swing--;
            if (target != null && !target.isAlive()) { if (distanceToSqr(o) <= 576) FollowerTrust.assisted(GachaFollowerEntity.this); target = null; }
            boolean wise = FollowerWits.on();
            if (wise) wits().tick(o);
            if (tickCount % 10 == 0) pick(o, wise);
            if (target != null) { if (tickCount - foughtAt > 100) fightFrom = tickCount; foughtAt = tickCount; }
            if (castGap > 0) castGap--;
            if (tickCount % 10 == 0) for (int k = 0; k < castCd.length; k++) castCd[k] = Math.max(0, castCd[k] - 10);
            if (target != null && order != 3 && tickCount % 10 == 0 && AdeptCasting.enabled(GachaFollowerEntity.this)) tryCast(o);
            else if (target != null && order != 3 && tickCount % 10 == 0 && KitFollower.enabled(GachaFollowerEntity.this)) tryKit(o);
            if (wise) {
                if (target == null && tickCount % 20 == 0 && KitFollower.enabled(GachaFollowerEntity.this)) tend(o);
                if (wits().eat(target, order != 3)) return;
                if (target != null && order != 3 && wits().fallBack(o, target)) return;
            }
            if (target != null && order != 3) {
                double d = distanceToSqr(target);
                getLookControl().setLookAt(target);
                GachaCards.Card c = cardInfo();
                int role = c.role();
                double dOwner = distanceToSqr(o);
                boolean ranged = role == 1 || role == 2;
                // 6.79.0 (owner: every follower fights by its class): tank = guards the owner, mage / archer = keeps its distance and shoots, healer = stays back by the owner, warrior = charges.
                if (role == 3 && dOwner > 100) {                                                              // a tank never wanders more than 10 blocks from the owner
                    if (tickCount % 10 == 0) getNavigation().moveTo(o, 1.3);
                } else if (ranged) {
                    double shootMax = role == 1 ? 225 : 169;                                                  // mage 15 blocks, archer 13
                    if (d < 36) { if (tickCount % 10 == 0) retreat(target); }                                  // too close: back away, then shoot
                    else if (d <= shootMax) {
                        getNavigation().stop();
                        if (swing == 0 && role == 2 && tickCount - lastShot > AT_REST && tickCount - raisedAt > AT_REST) { swing = RAISE; raisedAt = tickCount; level().broadcastEntityEvent(GachaFollowerEntity.this, AIM); }
                        else if (role == 2 && swing == 14) bowSound(c.id(), "_draw");
                        if (swing == 0) { swing = 30; lastShot = tickCount; level().broadcastEntityEvent(GachaFollowerEntity.this, SHOT); if (role == 2) bowSound(c.id(), "_loose"); target.hurt(com.newuniverse.nusmp.skill.KitEngine.shot(GachaFollowerEntity.this, c.id()), (float) (dmg * 0.8)); }
                    } else if (tickCount % 10 == 0 && !(order == 1 && distanceToSqr(homeX, homeY, homeZ) > 64)) getNavigation().moveTo(target, 1.2);
                } else if (role == 4) {                                                                        // a healer stays within 8 blocks of the owner and only strikes what reaches it
                    if (dOwner > 64) { if (tickCount % 10 == 0) getNavigation().moveTo(o, 1.2); }
                    else if (d < 25 && tickCount % 10 == 0) retreat(target);
                    else if (d <= 5.0 && swing == 0) { swing = 20; swing(net.minecraft.world.InteractionHand.MAIN_HAND); doHurtTarget(target); }
                } else if (d <= 5.0) {
                    if (swing == 0) { swing = 20; swing(net.minecraft.world.InteractionHand.MAIN_HAND); doHurtTarget(target); }
                } else if (tickCount % 10 == 0 && !(order == 1 && distanceToSqr(homeX, homeY, homeZ) > 64)
                        && !(role == 3 && target.distanceToSqr(o) > 144)) getNavigation().moveTo(target, 1.2);          // a tank only takes the fights near the owner
                return;
            }
            if (c4() && tickCount % 20 == 0) o.heal(1.5f);
            if (wise && order == 0 && distanceToSqr(o) < 100 && wits().stroll(o)) return;
            if (wise && order == 1 && tickCount % 20 == 0 && distanceToSqr(homeX, homeY, homeZ) > 16) getNavigation().moveTo(homeX, homeY, homeZ, 1.0);      // a guard goes back to its post
            if (order == 0 && tickCount % 10 == 0) {
                double d = distanceToSqr(o);
                if (d > 576) { moveTo(o.getX(), o.getY(), o.getZ()); getNavigation().stop(); }
                else if (d > 16) getNavigation().moveTo(o, 1.15); else if (d < 6) getNavigation().stop();
            }
        }

        private void tryCast(Player o) {
            double dist = Math.sqrt(distanceToSqr(target));
            if (dist > FollowerCastRules.SEARCH) return;
            int near = AdeptCasting.foes(GachaFollowerEntity.this, target.position(), 5.0).size();
            int m = FollowerCastRules.pick(castCd, dist, near, o.getHealth() / Math.max(1f, o.getMaxHealth()), castGap);
            if (m < 0) return;
            castGap = FollowerCastRules.GAP; castCd[m] = FollowerCastRules.cooldown(m);
            AdeptCasting.cast(GachaFollowerEntity.this, o, target, m);
        }

        /** A follower with a kit (docs/gacha/follower_kits.md) picks one of its own actives by the moment and casts it. */
        private void tryKit(Player o) {
            double dist = Math.sqrt(distanceToSqr(target));
            if (dist > com.newuniverse.nusmp.skill.kit.KitRules.SEARCH) return;
            int near = KitFollower.foesNear(GachaFollowerEntity.this, target.position(), 5.0);
            float hp = o.getHealth() / Math.max(1f, o.getMaxHealth());
            int m = FollowerWits.on() ? KitFollower.pickWisely(GachaFollowerEntity.this, castCd, dist, near, Math.min(hp, wits().hp()), castGap, tickCount - fightFrom < 60)
                    : KitFollower.pick(GachaFollowerEntity.this, castCd, dist, near, hp, castGap);
            if (m < 0) return;
            castGap = com.newuniverse.nusmp.skill.kit.KitRules.GAP; castCd[m] = KitFollower.cooldown(GachaFollowerEntity.this, m);
            KitFollower.cast(GachaFollowerEntity.this, o, target, m);
        }

        /** Out of a fight: the healing move when it or its owner is hurt. */
        private void tend(Player o) {
            if (castGap > 0 || distanceToSqr(o) > 24 * 24 || Math.min(o.getHealth() / Math.max(1f, o.getMaxHealth()), wits().hp()) >= FollowerWitsRules.HURT) return;
            int m = KitFollower.healing(GachaFollowerEntity.this, castCd);
            if (m < 0) return;
            castGap = com.newuniverse.nusmp.skill.kit.KitRules.GAP; castCd[m] = KitFollower.cooldown(GachaFollowerEntity.this, m);
            KitFollower.cast(GachaFollowerEntity.this, o, null, m);
        }

        /** Steps about 6 blocks directly away from a threat (one path request per call, every 10 ticks at most). */
        private void retreat(LivingEntity from) {
            net.minecraft.world.phys.Vec3 away = position().subtract(from.position());
            if (away.lengthSqr() < 1.0e-4) away = new net.minecraft.world.phys.Vec3(1, 0, 0);
            away = away.normalize().scale(6.0).add(position());
            getNavigation().moveTo(away.x, away.y, away.z, 1.3);
        }

        private boolean c4() { return cardInfo().role() == 4 && order != 3; }

        private void pick(Player o, boolean wise) {
            LivingEntity t = cardInfo().role() == 3 && o.getLastHurtByMob() != null && o.getLastHurtByMob().isAlive() && o.tickCount - o.getLastHurtByMobTimestamp() < 200 ? o.getLastHurtByMob() : o.getLastHurtMob();      // a tank answers whoever hit the owner
            if (t == null || !t.isAlive() || o.tickCount - o.getLastHurtMobTimestamp() > 200) t = o.getLastHurtByMob();
            if (t == null || !t.isAlive() || t instanceof Player || t instanceof GachaFollowerEntity || distanceToSqr(t) > 576) t = wise ? wits().danger(o) : null;
            if (t == null) { target = null; return; }
            if (order == 1 && t.distanceToSqr(homeX, homeY, homeZ) > 64) { target = null; return; }
            target = t;
        }

    }

    /** Wings, tails and the animals' bodies reach past the hitbox: the follower stays in the picture while any of it can be seen. */
    @Override public net.minecraft.world.phys.AABB getBoundingBoxForCulling() { return super.getBoundingBoxForCulling().inflate(2.0); }
}
