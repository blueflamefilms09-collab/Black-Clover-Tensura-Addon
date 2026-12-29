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
            "Unique. The evolved Sharingan: it replaced the Sharingan and keeps its modes. USE THE TOGGLE BUTTON to open your Mangekyo (the Mangekyo on your face, sight, a chance to read blows). Modes: Kamui Phase (right eye: 10 s where blows pass through you, 60 s rest; sneak to step through a wall), Kamui Snipe (left eye: a spatial strike on whoever you look at, up to 64 blocks, 20 s rest), Awaken Other Eye (spend a Phase 2 eye from Take Their Eyes to awaken the second eye), plus Sharingan Eyes, Read, 3-Tomoe Passive and Take Their Eyes. Awaken both eyes and it becomes the Mastered Mangekyo: Kamui.");
    static final String BITS = "anime_multiverse_mangekyo_eyes"; public static final String PHASE_UNTIL = "anime_multiverse_mangekyo_phase";
    public static final int PHASE_TICKS = 200, PHASE_REST = 1200, SNIPE_REST = 400;
    public static final double SNIPE_RANGE = 64, SNIPE_DAMAGE = 40;

    public MangekyoSkill() { super(SkillType.UNIQUE, TEXT, false); }

    @Override public boolean canTick(ManasSkillInstance i, LivingEntity e) { return true; }

    @Override public void onTick(ManasSkillInstance i, LivingEntity e) { SharinganSkill.tickEyes(i, e); }

    /** 5.78.0: the toggle shows the Mangekyo on your face (and keeps the Sharingan open while it is on). The eye abilities stay on their modes. */
    @Override public boolean canBeToggled(ManasSkillInstance i, LivingEntity e) { return true; }

    @Override
    public void onToggleOn(ManasSkillInstance i, LivingEntity e) {
        super.onToggleOn(i, e);
        if (e instanceof ServerPlayer p) { SharinganSkill.eyesOn(p); say(p, "The Mangekyo opens."); }
    }

    @Override
    public void onToggleOff(ManasSkillInstance i, LivingEntity e) {
        super.onToggleOff(i, e);
        if (e instanceof ServerPlayer p) { SharinganSkill.eyesOff(p); say(p, "The Mangekyo closes."); }
    }
    @Override public boolean onHeld(ManasSkillInstance i, LivingEntity e, int heldTicks, int mode) { return true; }
    @Override public void onRelease(ManasSkillInstance i, LivingEntity e, int heldTicks, int keyNumber, int mode) { }
    @Override public int getModes(ManasSkillInstance instance) { return 13; }
    @Override public int nextMode(LivingEntity entity, ManasSkillInstance instance, int mode, boolean reverse) { return Math.floorMod(mode + (reverse ? -1 : 1), 13); }
    @Override public String getModeId(ManasSkillInstance instance, int mode) { int m = Math.floorMod(mode, 13); if (m == 7) return "mangekyo.amaterasu"; if (m >= 8) return "sharingan." + new String[]{"chidori", "shadow_clone", "genjutsu", "copy", "tsukuyomi"}[m - 8]; return m < 3 ? "mangekyo." + new String[]{"phase", "snipe", "awaken"}[m] : "sharingan." + new String[]{"eyes", "read", "passive", "take"}[m - 3]; }
    @Override public Component getModeName(ManasSkillInstance instance, int mode) { return SkillMsg.mode(getModeId(instance, mode), new String[]{"Kamui Phase (Right)", "Kamui Snipe (Left)", "Awaken Other Eye", "Sharingan Eyes", "Read", "3-Tomoe Passive", "Take Their Eyes", "Amaterasu", "Chidori", "Shadow Clone", "Genjutsu", "Sharingan Copy", "Tsukuyomi"}[Math.floorMod(mode, 13)]); }

    static int bits(ServerPlayer p) { return p.getPersistentData().getInt(BITS); }
    static void say(ServerPlayer p, String m) { p.displayClientMessage(Component.literal(m).withStyle(ChatFormatting.DARK_PURPLE), true); }
    static boolean phased(ServerPlayer p) { return p.serverLevel().getGameTime() < p.getPersistentData().getLong(PHASE_UNTIL); }

    @Override
    public void onPressed(ManasSkillInstance i, LivingEntity entity, int key, int mode) {
        if (!(entity instanceof ServerPlayer p) || !p.isAlive()) return;
        int m = Math.floorMod(mode, 13);
        if (m == 7) { Amaterasu.cast(i, p, 7); return; }
        if (m >= 8) { SharinganSkill.press(i, p, m - 4, 3); return; }            // 6.5.0: the Naruto arts
        if (m >= 3) { SharinganSkill.press(i, p, m - 3, 3); return; }      // 5.82.0: the Sharingan's modes live on in the Mangekyo
        if (m == 2) {
            var d = p.getPersistentData();
            if (bits(p) == 3 || d.getInt(SharinganSkill.EYES_P2) < 1) { say(p, bits(p) == 3 ? "Both eyes are awake." : "Take a Phase 2 eye first (Take Their Eyes)."); return; }
            d.putInt(SharinganSkill.EYES_P2, d.getInt(SharinganSkill.EYES_P2) - 1);
            d.putInt(BITS, 3);
            try { SkillAPI.getSkillsFrom(p).learnSkill(NUSkills.KAMUI.get().createDefaultInstance(), Component.literal("Both eyes awake: the Mastered Mangekyo, Kamui, is yours.").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD)); } catch (RuntimeException ignored) { }
            SkillAcquire.once(p, "mangekyo.awaken", null);
            say(p, "Your other eye awakens.");
            return;
        }
        eye(i, p, m, m);
    }

    /** Kamui Phase (m 0) or Kamui Snipe (m 1); {@code cd} is the cooldown slot (the evolved Kamui skill keeps them at slots 10 and 11). */
    static void eye(ManasSkillInstance i, ServerPlayer p, int m, int cd) {
        int need = m == 0 ? 1 : 2;
        if ((bits(p) & need) == 0) { say(p, m == 0 ? "Your right eye is not awake." : "Your left eye is not awake."); return; }
        if (i.onCoolDown(cd)) { say(p, "Your eyes are tired (" + i.getCoolDown(cd) + "s)."); return; }
        if (m == 0 && p.isShiftKeyDown()) { if (KamuiSkill.step(p, 6)) { i.setCoolDown(com.newuniverse.nusmp.NUSMP.ticksToSeconds(100), cd); } return; }       // wall phasing
        if (m == 0) {
            p.getPersistentData().putLong(PHASE_UNTIL, p.serverLevel().getGameTime() + PHASE_TICKS);
            i.setCoolDown(com.newuniverse.nusmp.NUSMP.ticksToSeconds(PHASE_REST), cd);
            SkillAcquire.once(p, "mangekyo.phase", null);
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
            SkillAcquire.once(p, "mangekyo.snipe", null);
            i.setCoolDown(com.newuniverse.nusmp.NUSMP.ticksToSeconds(SNIPE_REST), cd);
            say(p, "Kamui: the space around them tears.");
        }
        grow(i, p, 1.0);
    }

    @Override
    public boolean onTakenDamage(ManasSkillInstance i, LivingEntity owner, DamageSource source, Changeable<Float> amount) {
        if (owner instanceof ServerPlayer p && phased(p) && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) { amount.set(0f); return true; }
        return SharinganSkill.reads(i, owner, source, amount);
    }

    public static boolean has(ServerPlayer p) {
        try { Skills s = SkillAPI.getSkillsFrom(p); return s != null && s.getSkill(NUSkills.MANGEKYO_SHARINGAN.getId()).isPresent(); } catch (RuntimeException e) { return false; }
    }

    /** A mastered Sharingan owner who kills a custom-named, non-player mob awakens one eye (Right first, Left if the right is taken) and the skill. Armed or not. */
    public static void register(net.neoforged.bus.api.IEventBus bus) {
        // 5.82.0: one skill per stage of the line: once a second, the Sharingan is merged into the Mangekyo, and both into Kamui (their modes live on in the higher one).
        bus.addListener((net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 7) return;
            try {
                Skills s = SkillAPI.getSkillsFrom(p);
                if (s == null) return;
                boolean kamui = s.getSkill(NUSkills.KAMUI.getId()).isPresent(), mk = s.getSkill(NUSkills.MANGEKYO_SHARINGAN.getId()).isPresent();
                if (kamui && mk) s.forgetSkill(NUSkills.MANGEKYO_SHARINGAN.getId());
                if ((kamui || mk) && s.getSkill(NUSkills.SHARINGAN.getId()).isPresent()) s.forgetSkill(NUSkills.SHARINGAN.getId());
            } catch (RuntimeException ignored) { }
        });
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
