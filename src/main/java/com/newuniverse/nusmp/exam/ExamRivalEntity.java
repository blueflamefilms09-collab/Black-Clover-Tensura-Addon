package com.newuniverse.nusmp.exam;

import com.newuniverse.nusmp.avatar.AvatarEntity;
import com.newuniverse.nusmp.avatar.AvatarPersonality;
import com.newuniverse.nusmp.avatar.ai.CombatStyle;
import com.newuniverse.nusmp.avatar.TensuraBridge;
import com.newuniverse.nusmp.avatar.ai.AvatarMageGoal;
import com.newuniverse.nusmp.avatar.cast.HasGrimoire;
import com.newuniverse.nusmp.avatar.cast.LoadoutPlanner;
import com.newuniverse.nusmp.avatar.cast.PageTier;
import com.newuniverse.nusmp.avatar.cast.SimulatedPlayerCaster;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.book.GrimoireBook;
import com.newuniverse.nusmp.book.PageBits;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

/**
 * A person of the exam. As a rival it fights one player with the real pages of a real grimoire: it is an Avatar without a creator, because an Avatar already casts pages through its body double
 * ({@link SimulatedPlayerCaster}). Nothing of the pet side comes along: no goals but its own, no name to give, nothing dropped, never saved, and it never falls under one point of health.
 * As a captain, or as the thing behind the wall, it only stands there.
 */
public class ExamRivalEntity extends AvatarEntity implements HasGrimoire {
    public enum Job { RIVAL, CAPTAIN, WALL }

    private static final EntityDataAccessor<String> LOOK = SynchedEntityData.defineId(ExamRivalEntity.class, EntityDataSerializers.STRING);
    /** The look of the thing behind the wall: nothing is drawn. */
    public static final String NOTHING = "nothing";

    private Job job;
    private UUID foe;
    private ManasSkillInstance grimoire;
    /** Pages cast in this duel (the self-test asks). */
    int casts;

    public ExamRivalEntity(EntityType<? extends ExamRivalEntity> type, Level level) { super(type, level); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(LOOK, "");
    }

    public String look() { return entityData.get(LOOK); }

    Job job() { return job; }

    UUID foe() { return foe; }

    // ---------------------------------------------------------------- making one
    private static ExamRivalEntity make(ServerLevel level, Job job, String name, String look) {
        ExamRivalEntity e = ExamEntities.PERSON.get().create(level);
        if (e == null) throw new IllegalStateException("the exam's person could not be made");
        e.job = job;
        e.entityData.set(LOOK, look);
        e.setAvatarName(name);
        TensuraBridge.setNaming(e, null, null, false);
        return e;
    }

    /** One of the nine on the balcony (or whoever else only stands and looks). */
    static ExamRivalEntity captain(ServerLevel level, ExamRules.Captain c) {
        ExamRivalEntity e = make(level, Job.CAPTAIN, c.name(), c.look());
        e.setNoAi(true);
        return e;
    }

    static ExamRivalEntity wall(ServerLevel level, UUID foe) {
        ExamRivalEntity e = make(level, Job.WALL, "", NOTHING);
        e.foe = foe;
        e.setNoAi(true);
        e.setNoGravity(true);
        return e;
    }

    /** As strong as {@code p}, times {@code power}. */
    static ExamRivalEntity rival(ServerLevel level, ExamRules.Rival r, ServerPlayer p, double power) {
        ExamRivalEntity e = make(level, Job.RIVAL, r.name(), r.look());
        e.foe = p.getUUID();
        e.setPersonalities(switch (r.stand()) {
            case FAR -> AvatarPersonality.COWARDLY;
            case MIDDLE -> AvatarPersonality.LOYAL;
            case CLOSE -> AvatarPersonality.AGGRESSIVE;
        }, null);
        e.setCombatStyle(CombatStyle.MAGE);
        set(e, Attributes.MAX_HEALTH, p.getMaxHealth());
        set(e, Attributes.ARMOR, p.getAttributeValue(Attributes.ARMOR));
        set(e, Attributes.ATTACK_DAMAGE, Math.max(4.0, p.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5 * power));
        double ep = Math.max(1000.0, TensuraBridge.ep(p)) * power, mana = Math.max(ep * 0.5, TensuraBridge.maxMagicule(p) * power);
        TensuraBridge.setEnergy(e, ep, mana, Math.max(100.0, ep - mana));
        e.setHealth(e.getMaxHealth());
        GrimoireBook book = NUSkills.bookFor(MagicType.lookup(r.magic()));
        if (book != null) {
            ManasSkillInstance inst = book.createDefaultInstance();
            PageBits.write(inst.getOrCreateTag(), PageBits.UNLOCKED, PageTier.mask64(PageTier.unlockedPages(book.familyCount(), ep, 12)));
            e.grimoire = inst;
        }
        return e;
    }

    private static void set(ExamRivalEntity e, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double v) {
        var inst = e.getAttribute(a);
        if (inst != null) inst.setBaseValue(v);
    }

    @Override public ManasSkillInstance avatarGrimoire() { return grimoire; }

    // ---------------------------------------------------------------- its mind
    /** The one it fights. Asked in place of a target that is set: nothing else can ever be its target. */
    @Override
    public LivingEntity getTarget() {
        if (job != Job.RIVAL || foe == null || !(level() instanceof ServerLevel sl)) return null;
        return sl.getPlayerByUUID(foe) instanceof ServerPlayer p && p.isAlive() ? p : null;
    }

    @Override public void setTarget(LivingEntity target) { }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new AvatarMageGoal(this));
        goalSelector.addGoal(2, new Cast(this));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16f));
    }

    @Override public void rebuildGoals() { }

    /** A page of the own grimoire every one and a half to three seconds: whatever is open, paid for and rested. */
    private static final class Cast extends Goal {
        private final ExamRivalEntity me;
        private int wait = 20;

        Cast(ExamRivalEntity me) {
            this.me = me;
            setFlags(EnumSet.noneOf(Flag.class));
        }

        @Override public boolean canUse() { return !me.level().isClientSide && me.getTarget() != null; }

        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            LivingEntity foe = me.getTarget();
            if (foe == null || --wait > 0) return;
            wait = me.castAt(foe) ? 30 + me.random.nextInt(30) : 15;
        }
    }

    boolean castAt(LivingEntity foe) {
        SimulatedPlayerCaster caster = SimulatedPlayerCaster.of(this);
        if (caster == null || !hasLineOfSight(foe)) return false;
        List<LoadoutPlanner.Entry> open = caster.pageEntries(this);
        double far = distanceTo(foe);
        open = open.stream().filter(e -> !e.melee() || far < 6).toList();
        if (open.isEmpty()) return false;
        LoadoutPlanner.Entry e = open.get(random.nextInt(open.size()));
        if (caster.castPage(this, e.source(), e.mode(), foe) != SimulatedPlayerCaster.Result.OK) return false;
        swing(InteractionHand.MAIN_HAND);
        casts++;
        return true;
    }

    // ---------------------------------------------------------------- it is not a pet, and it does not die
    @Override public void setHealth(float health) { super.setHealth(job != null ? Math.max(1f, health) : health); }

    @Override public boolean isInvulnerableTo(DamageSource source) { return job == Job.CAPTAIN && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(source); }

    @Override public void die(DamageSource source) { discard(); }

    @Override public void kill() { discard(); }

    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) { return InteractionResult.PASS; }

    @Override public boolean canBeLeashed() { return false; }

    @Override public boolean isPushable() { return job == Job.RIVAL; }

    @Override public boolean shouldBeSaved() { return false; }

    @Override public void readAdditionalSaveData(CompoundTag t) { }
}
