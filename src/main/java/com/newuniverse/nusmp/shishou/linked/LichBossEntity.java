package com.newuniverse.nusmp.shishou.linked;

import com.newuniverse.nusmp.shishou.system.SystemService;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Why (6.8.0): the Dungeon Master of the floating island, the Lich Shishou and Fran fight in the anime (S2 eps 4 to 5). Canon: it has an invulnerability skill that makes it immune, a nearly endless supply of mana and
 * an army of the dead; it falls once Skill Taker takes the invulnerability, and the island crashes as it dies. Here: a WARD of {@link #WARD_MAX} absorbs every hit (the Lich takes nothing) and breaks for
 * {@link #STAGGER_TICKS} when worn down, then rises again at half strength; the System Lady's Authority with the Skill Taker node ({@link SystemService}) breaks it for good. Waves of the dead (zombies, skeletons, ghouls,
 * Tensura demons, see {@link LinkedMobs}) rise every {@link #WAVE_TICKS} ticks up to {@link #MINION_CAP} alive at once; a golden-black Inferno burst hits everyone near every {@link #INFERNO_TICKS} ticks. Below half health the
 * island starts to fall: {@link #COLLAPSE_TICKS} ticks to finish it, or everyone is thrown out. Worst case: one boss, 14 minions, at most 12 targets hurt and 5 effects per burst, one VFX packet per burst. Never saved
 * (it is made again on the next visit); the minions go when it goes.
 */
public class LichBossEntity extends Monster {
    public static final int WARD_MAX = 3000, STAGGER_TICKS = 300, REGEN_IDLE = 160, MINION_CAP = 14, WAVE_TICKS = 80, INFERNO_TICKS = 100, COLLAPSE_TICKS = 2400, TARGET_CAP = 12;

    private final ServerBossEvent bar = new ServerBossEvent(Component.literal("The Dungeon Master"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
    private final List<UUID> minions = new ArrayList<>();
    private int ward = WARD_MAX, idle, stagger;
    private boolean wardGone;
    /** The old Dungeon Master is retired (owner, replaced by Nameless): any one that is ever created removes itself on its first server tick. */
    public static final boolean INERT = true;
    private int collapse = -1;

    public LichBossEntity(EntityType<? extends LichBossEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        xpReward = 800;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 900.0).add(Attributes.ARMOR, 8.0).add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.MOVEMENT_SPEED, 0.26).add(Attributes.FOLLOW_RANGE, 40.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16f));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public boolean wardUp() { return !wardGone && ward > 0; }
    public int ward() { return ward; }
    public boolean collapsing() { return collapse >= 0; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public boolean canBeLeashed() { return false; }
    @Override public boolean fireImmune() { return true; }

    /** Skill Taker: the invulnerability is taken for good. */
    public void breakWard() {
        if (wardGone) return;
        wardGone = true;
        ward = 0;
        tell("§d《Skill Taker: the Dungeon Master's invulnerability is taken.》");
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        if (level().isClientSide || s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) || !wardUp()) return super.hurt(s, amount);
        ward = Math.max(0, ward - (int) Math.ceil(amount));
        idle = 0;
        if (ward == 0) { stagger = STAGGER_TICKS; tell("§6The Lich's invulnerability falters! Strike now!"); }
        return false;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (INERT) { discard(); return; }                       // 6.88: the Dungeon Master is replaced by Nameless, King of the Dead (arc/nameless); the type stays registered so ids never break, but it never acts
        if (!(level() instanceof ServerLevel sl)) return;
        bar.setProgress(Math.max(0f, getHealth() / getMaxHealth()));
        if (!wardGone) {
            if (ward == 0 && --stagger <= 0) { ward = WARD_MAX / 2; tell("§5The Lich's ward rises again."); }
            else if (ward > 0 && ward < WARD_MAX && ++idle > REGEN_IDLE) ward = WARD_MAX;
        }
        if (tickCount % WAVE_TICKS == 0 && getTarget() != null) wave(sl);
        if (tickCount % INFERNO_TICKS == 0) inferno(sl);
        if (collapse < 0 && getHealth() < getMaxHealth() * 0.5f) { collapse = COLLAPSE_TICKS; tell("§cThe island is falling! Finish the Lich in two minutes!"); }
        if (collapse >= 0) {
            collapse--;
            if (collapse > 0 && collapse % 400 == 0) tell("§cThe island falls in " + (collapse / 20) + " seconds.");
            if (collapse == 0) { clearMinions(); LinkedWorlds.collapse(sl); discard(); }
        }
    }

    private void wave(ServerLevel sl) {
        minions.removeIf(id -> { Entity e = sl.getEntity(id); return e == null || !e.isAlive(); });
        for (int i = 0; i < 3 && minions.size() < MINION_CAP; i++) {
            Mob m = LinkedMobs.spawn(sl, random, position());
            if (m != null) minions.add(m.getUUID());
        }
    }

    private void inferno(ServerLevel sl) {
        List<Player> hit = sl.getEntitiesOfClass(Player.class, getBoundingBox().inflate(12), p -> p.isAlive() && !p.isSpectator() && !p.isCreative());
        int n = Math.min(TARGET_CAP, hit.size());
        float dmg = collapse >= 0 ? 10f : 7f;
        for (int i = 0; i < n; i++) { hit.get(i).hurt(damageSources().magic(), dmg); hit.get(i).igniteForSeconds(3); }
        if (n > 0 || getTarget() != null) VfxSpawn.send(sl, VfxShape.FLAME_EXPLOSION, position().add(0, 1, 0), position().add(0, 1, 0), 0xFFFFC93C, 24, 1.6f);
    }

    private void clearMinions() {
        if (!(level() instanceof ServerLevel sl)) return;
        for (UUID id : minions) { Entity e = sl.getEntity(id); if (e != null) e.discard(); }
        minions.clear();
    }

    private void tell(String text) {
        if (!(level() instanceof ServerLevel sl)) return;
        for (ServerPlayer p : sl.players()) if (p.distanceToSqr(this) < 64 * 64) p.displayClientMessage(Component.literal(text), true);
    }

    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); bar.addPlayer(p); }
    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bar.removePlayer(p); }

    @Override
    public void die(DamageSource s) {
        super.die(s);
        if (level() instanceof ServerLevel sl) {
            clearMinions();
            LinkedWorlds.onLichDown(sl);
            if (sl.getServer() != null) SystemService.onValue(sl.getServer(), 3000L);
            spawnAtLocation(Items.NETHER_STAR);
            tell("§6The Dungeon Master falls. The island is saved.");
        }
        bar.removeAllPlayers();
    }

    @Override public void remove(Entity.RemovalReason reason) { if (reason != Entity.RemovalReason.UNLOADED_TO_CHUNK) { clearMinions(); bar.removeAllPlayers(); } super.remove(reason); }
}
