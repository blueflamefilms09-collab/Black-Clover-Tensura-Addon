package com.newuniverse.nusmp.wizard.tower;

import com.newuniverse.nusmp.book.SpellRuntime;
import com.newuniverse.nusmp.entity.NUEntities;
import com.newuniverse.nusmp.particle.fx.Fx;
import com.newuniverse.nusmp.particle.fx.FxThemes;
import com.newuniverse.nusmp.particle.fx.FxTone;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 7.26.0: the mages who come and go in the great tower: up the road, through the gate, a while over the books at two or three places, out again and gone. They only live while a player is near, are never
 * saved, cannot be hurt and block nobody. Their looks are {@link TowerFolk#LOOKS}, or with the client option {@code bossLooks.guideNpcLooks} off the earlier {@link #LOOKS}; their names are plain on purpose: Mage A, Mage B, ...
 */
public class TowerMage extends PathfinderMob {
    public static final List<String> LOOKS = List.of("foundry_arcane_academy_honor_student", "foundry_crimson_mage_of_the_burning_tome", "foundry_lantern_hall_warlock", "foundry_lunar_archive_scribe",
            "foundry_quill_archivist", "foundry_starfall_oracle", "foundry_ember_choir_pyromancer", "dg_druid");
    /** Of these earlier looks, the ones with a book in their hands (B, D, E). With the approved looks ({@link TowerFolk}) every mage reads in a real grimoire. */
    public static final Set<Integer> WITH_BOOK = Set.of(1, 3, 4);
    private static final String[] LINES = {"Here for your grimoire? Walk up the stairs. The old man does not bite.", "Shh. The books are listening.", "They say there is something at the very top. Nobody I know has looked.",
            "My grimoire came to me on a rainy day. I still have it, of course.", "Mind the candles. They were here first.", "If you miss a step up there, let yourself fall. The tower catches you."};
    private static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.defineId(TowerMage.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> READING = SynchedEntityData.defineId(TowerMage.class, EntityDataSerializers.BOOLEAN);
    private static final int LIFE = 6000, STUCK = 12, ALONE = 128;

    private BlockPos anchor;
    private final List<int[]> way = new ArrayList<>();
    private int leg, rest, stuck;

    public TowerMage(EntityType<? extends TowerMage> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder attributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.23).add(Attributes.FOLLOW_RANGE, 40.0).add(Attributes.STEP_HEIGHT, 1.0);
    }

    public int look() { return Math.floorMod(entityData.get(LOOK), LOOKS.size()); }

    public boolean reading() { return entityData.get(READING); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(LOOK, 0);
        b.define(READING, false);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 5f, 0.05f));
        goalSelector.addGoal(2, new RandomLookAroundGoal(this));
    }

    /** Every few seconds while a player is near: one more mage while there are fewer than wanted. The first two are already inside. */
    static void tend(ServerLevel level, BlockPos anchor, int wanted) {
        if (wanted <= 0) return;
        List<TowerMage> here = level.getEntitiesOfClass(TowerMage.class, new AABB(anchor).inflate(120));
        if (here.size() >= wanted) return;
        int look = 0;
        while (used(here, look)) look++;
        boolean inside = here.size() < Math.min(2, wanted);
        if (look < LOOKS.size()) spawn(level, anchor, look, inside);
    }

    private static boolean used(List<TowerMage> here, int look) { for (TowerMage m : here) if (m.look() == look) return true; return false; }

    private static void spawn(ServerLevel level, BlockPos anchor, int look, boolean inside) {
        TowerMage m = NUEntities.TOWER_MAGE.get().create(level);
        if (m == null) return;
        m.anchor = anchor;
        var r = level.random;
        List<int[]> spots = new ArrayList<>(List.of(TowerPlan.READING_SPOTS));
        for (int n = 2 + r.nextInt(2); n > 0; n--) m.way.add(spots.remove(r.nextInt(spots.size())));
        int[] from = m.way.get(0);
        if (!inside) {
            for (int i = TowerPlan.ROAD.length - 1; i >= 0; i--) m.way.add(0, TowerPlan.ROAD[i]);
            while (m.way.size() > 1 && !level.isPositionEntityTicking(m.at(m.way.get(0)))) m.way.remove(0);             // the road's end can lie beyond the simulated land
            from = m.way.get(0);
        }
        for (int i = TowerPlan.ROAD.length - 1; i >= 0; i--) m.way.add(TowerPlan.ROAD[i]);
        BlockPos at = m.at(from);
        if (!level.isPositionEntityTicking(at)) return;
        m.dress(look);
        m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180f, 0f);
        if (level.addFreshEntity(m) && !inside) m.puff();
    }

    /** Admin: all eight in a row in front of the player, standing or reading, for one minute. A new row replaces the last one. */
    static int line(ServerPlayer p, boolean reading) {
        ServerLevel level = p.serverLevel();
        for (TowerMage old : level.getEntitiesOfClass(TowerMage.class, p.getBoundingBox().inflate(48), TowerMage::isNoAi)) old.discard();
        Vec3 ahead = Vec3.directionFromRotation(0, p.getYRot()), side = new Vec3(ahead.z, 0, -ahead.x);
        int n = 0;
        for (int look = 0; look < LOOKS.size(); look++) {
            TowerMage m = NUEntities.TOWER_MAGE.get().create(level);
            if (m == null) return n;
            Vec3 at = p.position().add(ahead.scale(5)).add(side.scale((3.5 - look) * 1.6));
            float yaw = p.getYRot() + 180f;
            m.moveTo(at.x, at.y, at.z, yaw, 0f);
            m.setYBodyRot(yaw);
            m.setYHeadRot(yaw);
            m.setNoAi(true);
            m.dress(look);
            m.entityData.set(READING, reading);
            if (level.addFreshEntity(m)) n++;
            SpellRuntime.later(level, 1200, m::discard);
        }
        return n;
    }

    private void dress(int look) {
        entityData.set(LOOK, look);
        setCustomName(Component.literal("Mage " + (char) ('A' + look)));
    }

    private BlockPos at(int[] c) { return anchor.offset(c[0], c[1], c[2]); }

    private void puff() { if (level() instanceof ServerLevel l) Fx.spray(l, FxThemes.WIZARD, FxTone.LIGHT, getX(), getY() + 1, getZ(), 12, 0.3, 0.6, 0.3, 0.1); }

    private void vanish() { puff(); discard(); }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (anchor == null || tickCount > LIFE || leg >= way.size() || tickCount % 100 == 0 && level().getNearestPlayer(this, ALONE) == null) { vanish(); return; }
        if (rest > 0) {
            if (--rest == 0) entityData.set(READING, false);
            return;
        }
        int[] c = way.get(leg);
        BlockPos to = at(c);
        if (to.closerToCenterThan(position(), 1.9)) {
            stuck = 0;
            leg++;
            if (List.of(TowerPlan.READING_SPOTS).contains(c)) {
                rest = 160 + random.nextInt(300);
                navigation.stop();
                entityData.set(READING, true);
            }
            return;
        }
        if (tickCount % 20 != 0 || navigation.isInProgress()) return;
        if (++stuck > STUCK || !((ServerLevel) level()).isPositionEntityTicking(to)) { vanish(); return; }
        navigation.moveTo(to.getX() + 0.5, to.getY(), to.getZ() + 0.5, 1.0);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && !level().isClientSide)
            player.sendSystemMessage(Component.literal("[").append(getName()).append("] ").withStyle(ChatFormatting.AQUA).append(Component.literal(LINES[random.nextInt(LINES.length)]).withStyle(ChatFormatting.WHITE)));
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override public void checkDespawn() { }
    @Override public boolean isPushable() { return false; }
    @Override public boolean canBeLeashed() { return false; }
    @Override public boolean isInvulnerableTo(DamageSource s) { return !s.is(DamageTypeTags.BYPASSES_INVULNERABILITY); }
}
