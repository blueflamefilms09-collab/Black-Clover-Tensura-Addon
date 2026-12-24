package com.newuniverse.nusmp.labyrinth.mega.overstay;

import com.newuniverse.nusmp.arc.ArcBoss;
import com.newuniverse.nusmp.arc.ArcCharacter;
import com.newuniverse.nusmp.arc.ArcEntities;
import com.newuniverse.nusmp.arc.ArcLook;
import com.newuniverse.nusmp.arc.ArcRoster;
import com.newuniverse.nusmp.arc.ArcSaga;
import com.newuniverse.nusmp.boss.rules.BossHealGuard;
import com.newuniverse.nusmp.dungeon.sentient.SentientItems;
import com.newuniverse.nusmp.entity.zogratis.Move;
import com.newuniverse.nusmp.entity.zogratis.MoveScheduler;
import com.newuniverse.nusmp.entity.zogratis.PowerCurve;
import com.newuniverse.nusmp.entity.zogratis.Tells;
import com.newuniverse.nusmp.entity.zogratis.ZogratisBoss;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Why: the Juggernaut of DanMachi, the Dungeon's answer to a party that stays too long on one floor (7.36.0, docs/labyrinth/overstay.md): fast, claws and bone, eight telegraphed moves
 * ({@link JuggernautMoves}), a shell at half health from which it comes back faster. Sent by {@link OverstayDirector} it is a hunter without an arena ({@link #roams}): it follows only the prey it is
 * given, never heals, is never saved with the world (the director remembers the hunt) and ends with it. From its spawn egg or a command it is an ordinary boss with the numbers of floor 10.
 */
public class JuggernautBoss extends ArcBoss {
    public static final String ID = "juggernaut", TAG = "nusmp_juggernaut";
    static final int BONE = 0xE9E2D2, RED = 0xFF3B30, SHELL_START = 20, SHELL_TICKS = 60, FREEZE = 6;

    public static final ArcCharacter CHARACTER = ArcCharacter.boss(ID, "Juggernaut").title("the Dungeon's Wrath").source("DanMachi").saga(ArcSaga.ALLIES).tier(4)
            .colors(BONE, RED).stats(4980, 38, 0.322, 18)
            .lines("KRRRAAAAAH!", "KRAAAH!", "Krrr...")
            .build();

    private static final ResourceLocation FASTER = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "juggernaut_reborn");
    /** 0 = no shell, else the ticks since it began to curl up. */
    private static final EntityDataAccessor<Integer> SHELL = SynchedEntityData.defineId(JuggernautBoss.class, EntityDataSerializers.INT);

    private static net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<JuggernautBoss>> type;

    /** One new Juggernaut, not yet in the world. */
    static JuggernautBoss create(ServerLevel level) { return type.get().create(level); }

    /** Called once by {@code ArcCharacters.bootstrap()}. */
    public static void register() {
        ArcRoster.register(CHARACTER);
        type = ArcEntities.<JuggernautBoss>boss(ID, JuggernautBoss::new, 1.5f, 3.3f, new ArcLook(ID, 3.3f, 2.4f, 4.4f, 1.0f, 3.0f, 1.0f, true), JuggernautBoss::attributes);
    }

    private List<Move> book;
    private int sector = -1, markedId = -1;
    private long markedUntil, nextActAt;
    private UUID prey;
    private boolean reborn;
    private double divisor = 1.0;
    private Vec3 aimLock;
    /** The director's: seconds it has been far from its prey or stuck, and where it stood a second ago. */
    int lost;
    Vec3 stood = Vec3.ZERO;

    public JuggernautBoss(EntityType<? extends JuggernautBoss> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        addTag(TAG);
    }

    public static AttributeSupplier.Builder attributes() {
        return ZogratisBoss.bossAttributes(CHARACTER.health(), CHARACTER.attack(), CHARACTER.speed(), CHARACTER.armor(), 4.0);
    }

    @Override public ArcCharacter character() { return CHARACTER; }

    @Override
    protected List<Move> moves() {
        if (book == null) book = JuggernautMoves.build();
        return book;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(SHELL, 0);
    }

    // ================================================================ the hunt
    /** Makes it the hunter of a floor, with the floor's numbers and what an interrupted hunt left of its health. Call before it joins the world. */
    void bind(int sectorId, double health, double hit, double armor, float share) {
        sector = sectorId;
        base(Attributes.MAX_HEALTH, health);
        base(Attributes.ATTACK_DAMAGE, hit);
        base(Attributes.ARMOR, armor);
        divisor = Math.max(1.0, health / getMaxHealth());                                  // what the attribute's ceiling cuts off is taken from every hit instead (as the Guardian does)
        dpsBudget().bypass(() -> BossHealGuard.allow(() -> setHealth(Math.max(1f, getMaxHealth() * share))));
        if (share <= 0.5f) speedUp();
    }

    private void base(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double v) {
        AttributeInstance i = getAttribute(a);
        if (i != null) i.setBaseValue(v);
    }

    int sector() { return sector; }

    /** The director's order: hunt this one (null: wait). */
    void hunt(LivingEntity who) {
        prey = who == null ? null : who.getUUID();
        if (getTarget() != who) super.setTarget(who);
    }

    @Override protected boolean roams() { return sector >= 0; }

    @Override protected boolean mayPickTarget() { return !roams(); }

    /** On a hunt nothing but the director chooses its target: not the last one to hit it, not the nearest. */
    @Override
    public void setTarget(LivingEntity target) {
        if (roams() && (target == null || !target.getUUID().equals(prey))) return;
        super.setTarget(target);
    }

    @Override public void heal(float amount) { if (!roams()) super.heal(amount); }

    @Override public boolean shouldBeSaved() { return !roams() && super.shouldBeSaved(); }

    // ================================================================ the frame of the fight
    @Override protected int openingPower() { return PowerCurve.FULL; }

    @Override protected int gatesForm() { return FORM_BASE; }

    @Override protected boolean refillOnGates() { return false; }

    @Override protected boolean partyScaled() { return false; }

    @Override public String barTitle() { return bossName() + ", " + CHARACTER.title(); }

    @Override protected double preferredRange(double suggested) { return Math.min(suggested, 3.0); }

    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.SKELETON_HORSE_HURT; }

    @Override protected SoundEvent getDeathSound() { return SoundEvents.RAVAGER_DEATH; }

    float hit() { return (float) getAttributeValue(Attributes.ATTACK_DAMAGE); }

    /** A share of its hit as it is written: the floor's number is the whole scaling (armour counts; the dungeon's hit ceiling has the last word). A marked victim takes more. */
    @Override
    public boolean strike(LivingEntity victim, float damage, boolean magic) {
        if (victim == null || !victim.isAlive() || isFamily(victim) || shell() > 0) return false;
        if (victim.getId() == markedId && tickCount < markedUntil) damage *= 1.3f;
        return victim.hurt(damageSources().mobAttack(this), damage);
    }

    void mark(LivingEntity victim) {
        markedId = victim.getId();
        markedUntil = tickCount + 200;
    }

    @Override
    protected float filterDamage(DamageSource source, float amount) {
        float a = super.filterDamage(source, amount / (float) divisor);                    // first the divisor: the framework's caps count in the health the attribute shows
        return shell() > SHELL_START ? a * 0.1f : a;
    }

    // ================================================================ the shell
    int shell() { return entityData.get(SHELL); }

    @Override public boolean transforming() { return super.transforming() || shell() > 0; }

    @Override public float phaseProgress() { return shell() > 0 ? shell() / (float) SHELL_TICKS : super.phaseProgress(); }

    @Override
    protected void bossTick() {
        super.bossTick();
        if (!(level() instanceof ServerLevel sl) || isDeadOrDying()) return;
        int n = shell();
        if (n == 0) {
            if (reborn || !fightActive() || getHealth() > getMaxHealth() * 0.5f) return;
            reborn = true;
            interruptCast();
            entityData.set(SHELL, 1);
            sl.playSound(null, blockPosition(), SoundEvents.SHULKER_CLOSE, SoundSource.HOSTILE, 2f, 0.5f);
            return;
        }
        getNavigation().stop();
        setDeltaMovement(0, getDeltaMovement().y, 0);
        if (n < SHELL_TICKS) {
            entityData.set(SHELL, n + 1);
            if (n % 10 == 0) Tells.ring(sl, position(), 2.5, n < SHELL_START ? BONE : RED);
            return;
        }
        entityData.set(SHELL, 0);
        speedUp();
        ash(sl, position(), 6f);
        sl.playSound(null, blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2f, 0.6f);
    }

    private void speedUp() {
        reborn = true;
        AttributeInstance speed = getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.addOrReplacePermanentModifier(new AttributeModifier(FASTER, 0.2, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    static void ash(ServerLevel sl, Vec3 at, float radius) { VfxSpawn.send(sl, VfxShape.JUG_ASH_PULSE, at.add(0, 0.05, 0), at.add(0, 1, 0), 0xFF000000 | 0xB9B2A6, 26, radius); }

    // ================================================================ choosing and aiming
    @Override
    protected int chooseMove(List<Move> bk, MoveScheduler.Situation s, long t) {
        if (shell() > 0 || tickCount < nextActAt) return -1;
        List<Move> sub = new ArrayList<>(bk.size());
        for (Move m : bk) if (!m.ultimate() || getHealth() < getMaxHealth() * 0.2f) sub.add(m);
        int i = super.chooseMove(sub, s, t);
        if (i < 0) return -1;
        nextActAt = tickCount + 20 + getRandom().nextInt(12);
        aimLock = null;
        return bk.indexOf(sub.get(i));
    }

    /** Where the blow will land: follows the target, then stands still for the last {@link #FREEZE} ticks of the wind-up. */
    Vec3 aim(LivingEntity target, int left) {
        if (aimLock == null || left > FREEZE) aimLock = target.position();
        return aimLock;
    }

    List<Move> movesForTest() { return moves(); }

    // ================================================================ death and save
    @Override
    public void die(DamageSource source) {
        boolean was = dead;
        super.die(source);
        if (was || !dead || level().isClientSide) return;
        spawnAtLocation(new ItemStack(SentientItems.JUGGERNAUT_HEART.get()));
        if (roams()) OverstayDirector.onKilled(this, source);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("jug_reborn", reborn);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        reborn = tag.getBoolean("jug_reborn");
    }
}
