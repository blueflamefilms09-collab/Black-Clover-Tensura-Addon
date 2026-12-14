package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import io.github.manasmods.manascore.network.api.util.Changeable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 5.63.0 Mangekyo Sharingan (Unique), evolved from a mastered Sharingan by killing a named mob (see {@link #register}). Eye bits in the player's persistent data: 1 = Right (Kamui Phase, short range),
 * 2 = Left (Kamui Snipe, long range). A mastered owner who has taken a Phase 2 eye (Take Their Eyes) can awaken the other one. Server side only; a timestamp and one check per blow, one ray per snipe.
 */
public class MangekyoSkill extends NUSkill {
    @Override protected int[] nameColors() { return new int[]{0xFF2A50, 0xE0307A, 0xFFE3EC}; }

    static final SkillText TEXT = SkillText.of("mangekyo_sharingan", "Mangekyo Sharingan",
            "Unique. Evolved from a mastered Sharingan by taking the life of a named subordinate. Right eye: Kamui Phase (10 s untouchable, 60 s rest). Left eye: Kamui Snipe (a spatial strike up to 64 blocks away, 20 s rest). Take a Phase 2 eye to awaken the other.");
    static final String BITS = "anime_multiverse_mangekyo_eyes"; public static final String PHASE_UNTIL = "anime_multiverse_mangekyo_phase";
    public static final int PHASE_TICKS = 200, PHASE_REST = 1200, SNIPE_REST = 400;
    public static final double SNIPE_RANGE = 64, SNIPE_DAMAGE = 40;

    public MangekyoSkill() { super(SkillType.UNIQUE, TEXT, false); }

    @Override public boolean canTick(ManasSkillInstance i, LivingEntity e) { return false; }

    /** 5.78.0: the toggle shows the Mangekyo on your face (and keeps the Sharingan open while it is on). The eye abilities stay on their modes. */
    @Override public boolean canBeToggled(ManasSkillInstance i, LivingEntity e) { return true; }

    @Override
    public void onToggleOn(ManasSkillInstance i, LivingEntity e) {
        super.onToggleOn(i, e);
        if (e instanceof ServerPlayer p) { p.getPersistentData().putLong(SharinganSkill.UNTIL, Long.MAX_VALUE / 2); say(p, "The Mangekyo opens."); }
    }

    @Override
    public void onToggleOff(ManasSkillInstance i, LivingEntity e) {
        super.onToggleOff(i, e);
        if (e instanceof ServerPlayer p) { p.getPersistentData().putLong(SharinganSkill.UNTIL, 0L); say(p, "The Mangekyo closes."); }
    }
    @Override public boolean onHeld(ManasSkillInstance i, LivingEntity e, int heldTicks, int mode) { return true; }
    @Override public void onRelease(ManasSkillInstance i, LivingEntity e, int heldTicks, int keyNumber, int mode) { }
    @Override public int getModes(ManasSkillInstance instance) { return 3; }
    @Override public int nextMode(LivingEntity entity, ManasSkillInstance instance, int mode, boolean reverse) { return Math.floorMod(mode + (reverse ? -1 : 1), 3); }
    @Override public String getModeId(ManasSkillInstance instance, int mode) { return "mangekyo." + new String[]{"phase", "snipe", "awaken"}[Math.floorMod(mode, 3)]; }
    @Override public Component getModeName(ManasSkillInstance instance, int mode) { return SkillMsg.mode(getModeId(instance, mode), new String[]{"Kamui Phase (Right)", "Kamui Snipe (Left)", "Awaken Other Eye"}[Math.floorMod(mode, 3)]); }

    static int bits(ServerPlayer p) { return p.getPersistentData().getInt(BITS); }
    static void say(ServerPlayer p, String m) { p.displayClientMessage(Component.literal(m).withStyle(ChatFormatting.DARK_PURPLE), true); }
    static boolean phased(ServerPlayer p) { return p.serverLevel().getGameTime() < p.getPersistentData().getLong(PHASE_UNTIL); }

    @Override
    public void onPressed(ManasSkillInstance i, LivingEntity entity, int key, int mode) {
        if (!(entity instanceof ServerPlayer p) || !p.isAlive()) return;
        int m = Math.floorMod(mode, 3);
        if (m == 2) {
            var d = p.getPersistentData();
            if (bits(p) == 3 || d.getInt(SharinganSkill.EYES_P2) < 1) { say(p, bits(p) == 3 ? "Both eyes are awake." : "Take a Phase 2 eye first (Take Their Eyes)."); return; }
            d.putInt(SharinganSkill.EYES_P2, d.getInt(SharinganSkill.EYES_P2) - 1);
            d.putInt(BITS, 3);
            try { SkillAPI.getSkillsFrom(p).learnSkill(NUSkills.KAMUI.get().createDefaultInstance(), Component.literal("Both eyes awake: the Mastered Mangekyo, Kamui, is yours.").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD)); } catch (RuntimeException ignored) { }
            say(p, "Your other eye awakens.");
            return;
        }
        int need = m == 0 ? 1 : 2;
        if ((bits(p) & need) == 0) { say(p, m == 0 ? "Your right eye is not awake." : "Your left eye is not awake."); return; }
        if (i.onCoolDown(m)) { say(p, "Your eyes are tired (" + i.getCoolDown(m) + "s)."); return; }
        if (m == 0 && p.isShiftKeyDown()) { if (KamuiSkill.step(p, 6)) { i.setCoolDown(com.newuniverse.nusmp.NUSMP.ticksToSeconds(100), m); } return; }       // wall phasing
        if (m == 0) {
            p.getPersistentData().putLong(PHASE_UNTIL, p.serverLevel().getGameTime() + PHASE_TICKS);
            i.setCoolDown(com.newuniverse.nusmp.NUSMP.ticksToSeconds(PHASE_REST), m);
            say(p, "Kamui: you phase out.");
        } else {
            Vec3 a = p.getEyePosition(), dir = p.getLookAngle(), b = a.add(dir.scale(SNIPE_RANGE));
            LivingEntity best = null; double bd = Double.MAX_VALUE;
            for (LivingEntity t : p.level().getEntitiesOfClass(LivingEntity.class, new AABB(a, b).inflate(2), t -> t != p && t.isAlive())) {
                var hit = t.getBoundingBox().inflate(0.5).clip(a, b);
                if (hit.isPresent() && a.distanceToSqr(hit.get()) < bd) { bd = a.distanceToSqr(hit.get()); best = t; }
            }
            if (best == null) { say(p, "Nothing in your sight."); return; }
            best.hurt(p.damageSources().playerAttack(p), (float) SNIPE_DAMAGE);
            i.setCoolDown(com.newuniverse.nusmp.NUSMP.ticksToSeconds(SNIPE_REST), m);
            say(p, "Kamui: the space around them tears.");
        }
        grow(i, p, 1.0);
    }

    @Override
    public boolean onTakenDamage(ManasSkillInstance i, LivingEntity owner, DamageSource source, Changeable<Float> amount) {
        if (owner instanceof ServerPlayer p && phased(p) && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) amount.set(0f);
        return true;
    }

    public static boolean has(ServerPlayer p) {
        try { Skills s = SkillAPI.getSkillsFrom(p); return s != null && s.getSkill(NUSkills.MANGEKYO_SHARINGAN.getId()).isPresent(); } catch (RuntimeException e) { return false; }
    }

    /** A mastered Sharingan owner who kills a custom-named, non-player mob awakens one eye (Right first, Left if the right is taken) and the skill. Armed or not. */
    public static void register(net.neoforged.bus.api.IEventBus bus) {
        bus.addListener((net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) -> {
            if (!NUConfig.SHARINGAN_TOMOE.get() || !(e.getSource().getEntity() instanceof ServerPlayer k) || has(k) || !SharinganSkill.has(k) || !(e.getEntity() instanceof com.newuniverse.nusmp.arc.kakashi.KakashiBoss || e.getEntity().hasCustomName() || (e.getEntity() instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwnerUUID() != null) || (e.getEntity() instanceof ServerPlayer v && SharinganSkill.has(v)))) return;
            try {
                Skills s = SkillAPI.getSkillsFrom(k);
                var inst = s.getSkill(NUSkills.SHARINGAN.getId());
                if (inst.isEmpty() || !inst.get().isMastered(k)) return;
                k.getPersistentData().putInt(BITS, k.getRandom().nextBoolean() ? 1 : 2);
                s.learnSkill(NUSkills.MANGEKYO_SHARINGAN.get().createDefaultInstance(), Component.literal("A named life taken: your Sharingan becomes the Mangekyo.").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD));
            } catch (RuntimeException ignored) { }
        });
    }
}
