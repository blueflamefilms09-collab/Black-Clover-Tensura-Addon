package com.newuniverse.nusmp.skill;

import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.rules.SharinganRules;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import io.github.manasmods.manascore.network.api.util.Changeable;

/**
 * Sharingan (Unique, 5.8.0): the eye ripped out of Kakashi in the eye-rip mini-game ({@code arc/kakashi/KakashiEyeRip}). Modes: Sharingan Eyes (30 seconds of sharpened sight: night vision, a little speed,
 * and a one-in-five chance to read a melee or arrow blow and dodge it; 90 second rest) and Read. It is the first stage: the owner will add its evolution, the Rinnegan, later (docs/bosses/kakashi.md).
 * Everything is server side; no tick work (a timestamp in the player's persistent data and one check when a blow lands).
 */
public class SharinganSkill extends NUSkill {
    @Override protected int[] nameColors() { return new int[]{0xFF3B3B, 0xB01020, 0xFF9A4A}; }

    static final SkillText TEXT = SkillText.of("sharingan", "Sharingan",
            "Unique. Torn from Kakashi's eye. USE THE TOGGLE BUTTON: it opens your eyes (red eyes on your face, night vision, a little speed and a chance to read and dodge a blow) and closes them again; it drains a little Aura and Magicules every second and shuts by itself when they run out. Modes: Sharingan Eyes (the same sight for 30 seconds without the toggle, 90 s rest), Read (shows your tomoe), 3-Tomoe Passive (at 3 tomoe, keeps a free 2-tomoe passive running), Take Their Eyes (then kill Kakashi or another Sharingan user to take an eye). It grows from 1 to 3 tomoe with mastery. Kill a named creature while mastered and it evolves into the Mangekyo Sharingan, which replaces this skill and keeps all of its modes.");
    private static final String[] IDS = {"eyes", "read", "passive", "take", "chidori", "shadow_clone", "genjutsu", "copy", "tsukuyomi"};
    private static final String[] NAMES = {"Sharingan Eyes", "Read", "3-Tomoe Passive", "Take Their Eyes", "Chidori", "Shadow Clone", "Genjutsu", "Sharingan Copy", "Tsukuyomi"};
    static final String TAKE = "anime_multiverse_sharingan_take", EYES = "anime_multiverse_sharingan_eyes", EYES_P2 = "anime_multiverse_sharingan_eyes_p2";
    static final String PASSIVE = "anime_multiverse_sharingan_passive";
    static final String UNTIL = "anime_multiverse_sharingan_until";
    public static final int EYES_TICKS = 600, REST_TICKS = 1800;
    public static final double DODGE = 0.2;

    public SharinganSkill() { super(SkillType.UNIQUE, TEXT, false); }

    @Override public int getModes(ManasSkillInstance instance) { return IDS.length; }

    @Override public int nextMode(LivingEntity entity, ManasSkillInstance instance, int mode, boolean reverse) { return Math.floorMod(mode + (reverse ? -1 : 1), IDS.length); }

    @Override public String getModeId(ManasSkillInstance instance, int mode) { return "sharingan." + IDS[Math.floorMod(mode, IDS.length)]; }

    @Override public Component getModeName(ManasSkillInstance instance, int mode) { return SkillMsg.mode("sharingan." + IDS[Math.floorMod(mode, IDS.length)], NAMES[Math.floorMod(mode, IDS.length)]); }

    @Override public boolean canTick(ManasSkillInstance i, LivingEntity e) { return NUConfig.SHARINGAN_TOMOE.get(); }

    /** 5.78.0: the toggle button of the Tensura skill menu opens and closes the eyes (open until you switch them off or run out of energy; the timed Sharingan Eyes mode still works). */
    @Override public boolean canBeToggled(ManasSkillInstance i, LivingEntity e) { return true; }

    @Override
    public void onToggleOn(ManasSkillInstance i, LivingEntity e) {
        super.onToggleOn(i, e);
        if (e instanceof ServerPlayer p) eyesOn(p);
    }

    @Override
    public void onToggleOff(ManasSkillInstance i, LivingEntity e) {
        super.onToggleOff(i, e);
        if (e instanceof ServerPlayer p) eyesOff(p);
    }

    /** 5.82.0: the toggle of the whole Sharingan line (Sharingan, Mangekyo, Kamui) opens the eyes: the face, the sharpened sight and the chance to read a blow all run while it is ON. */
    static void eyesOn(ServerPlayer p) {
        p.getPersistentData().putLong(UNTIL, Long.MAX_VALUE / 2);
        syncNow(p);
        p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false));
        SkillAcquire.once(p, "sharingan.eyes", null);
        p.displayClientMessage(Component.literal("Sharingan!").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), true);
    }

    static void eyesOff(ServerPlayer p) {
        p.getPersistentData().putLong(UNTIL, 0L);
        syncNow(p);
        p.removeEffect(MobEffects.NIGHT_VISION);
        p.displayClientMessage(Component.literal("Your eyes close.").withStyle(ChatFormatting.GRAY), true);
    }

    /** 5.61.0: once a second while the eyes are open, 0.244 % of Aura and Magicules; off by itself when either runs dry. Skipped for the free passive. */
    @Override
    public void onTick(ManasSkillInstance i, LivingEntity e) { tickEyes(i, e); }

    /** Shared by the whole line: the face sync, the sight while the eyes are open and the drain. */
    static void tickEyes(ManasSkillInstance i, LivingEntity e) {
        if (NUConfig.SHARINGAN_TOMOE.get() && e instanceof ServerPlayer sp && sp.tickCount % 20 == 0) { syncEyes(sp, i); int st = stage(i, sp); if (st >= 2) SkillAcquire.once(sp, "sharingan.tomoe", "2"); if (st >= 3) SkillAcquire.once(sp, "sharingan.tomoe", "3"); }
        if (e instanceof ServerPlayer tp && tp.tickCount % 20 == 0 && i.isToggled() && active(tp)) {   // 5.78.0: the toggled eyes keep their sight up
            tp.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false));
            tp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, false, false));
        }
        if (e instanceof ServerPlayer xp && xp.tickCount % 20 == 10) NarutoArts.expire(xp, false);
        if (e instanceof ServerPlayer sp && sp.tickCount % 20 == 10 && active(sp)) NarutoArts.sight(sp, stage(i, sp));       // 6.5.0: Dynamic Vision and Chakra Sight
        if (!NUConfig.SHARINGAN_TOMOE.get() || !(e instanceof ServerPlayer p) || p.tickCount % 20 != 0 || !active(p) || p.isCreative()) return;
        var ex = TensuraStorages.getExistenceFrom(p);
        if (ex == null) return;
        double a = ex.getAura() - SharinganRules.drain(EnergyHelper.getMaxAura(p)), m = ex.getMagicule() - SharinganRules.drain(EnergyHelper.getMaxMagicule(p));
        if (a < 0 || m < 0) { p.getPersistentData().putLong(UNTIL, 0L); if (i.isToggled()) { i.setToggled(false); i.markDirty(); } p.displayClientMessage(Component.literal("Your eyes close: out of energy.").withStyle(ChatFormatting.RED), true); return; }
        ex.setAura(a);
        ex.setMagicule(m);
        ex.markDirty();
    }

    private static final String EYES_SENT = "anime_multiverse_sharingan_eyes_sent";

    /** 5.69.0: the face state for the viewers (see {@link SharinganNet}); once a second per owner, a packet only on a change or every 10 s while the eyes show. */
    static void syncEyes(ServerPlayer p, ManasSkillInstance i) {
        boolean open = active(p);
        int eff = SharinganRules.effectiveStage(stage(i, p), open, p.getPersistentData().getBoolean(PASSIVE));
        int state = eff;
        int mk = open ? MangekyoSkill.bits(p) : 0;
        if (mk != 0) state = mk == 1 ? 4 : mk == 2 ? 5 : 6;
        if (KamuiSkill.sus(p)) state |= 16;
        if (!p.isAlive()) state = 0;
        int last = p.getPersistentData().contains(EYES_SENT) ? p.getPersistentData().getInt(EYES_SENT) : -1;
        if (state != last || state != 0 && p.tickCount % 200 == 0) {
            p.getPersistentData().putInt(EYES_SENT, state);
            SharinganNet.send(p, state);
        }
    }

    /** 6.2.4: the face state without waiting for the skill's own tick: finds the line's skill and syncs (called when the eyes open or close and once a second from a player tick). */
    static void syncNow(ServerPlayer p) {
        if (!NUConfig.SHARINGAN_TOMOE.get()) return;
        Skills s = skillsOf(p);
        if (s == null) return;
        var inst = s.getSkill(NUSkills.KAMUI.getId());
        if (inst.isEmpty()) inst = s.getSkill(NUSkills.MANGEKYO_SHARINGAN.getId());
        if (inst.isEmpty()) inst = s.getSkill(NUSkills.SHARINGAN.getId());
        if (inst.isPresent()) syncEyes(p, inst.get());
        else if (p.getPersistentData().getInt(EYES_SENT) != 0) { p.getPersistentData().putInt(EYES_SENT, 0); SharinganNet.send(p, 0); }
    }

    /** 5.78.0: tells the viewers at once that the Susano'o stands or has gone (the once-a-second sync would show it up to a second late, or never if this skill is not ticking). */
    static void pushSusanoo(ServerPlayer p, boolean up) {
        int base = p.getPersistentData().contains(EYES_SENT) ? p.getPersistentData().getInt(EYES_SENT) & 15 : 0;
        int state = base | (up ? 16 : 0);
        p.getPersistentData().putInt(EYES_SENT, state);
        SharinganNet.send(p, state);
    }

    static int stage(ManasSkillInstance i, ServerPlayer p) { return i.getSkill() instanceof SharinganSkill ? SharinganRules.stage(masteryFrac(i), i.isMastered(p)) : 3; }   // 5.82.0: an evolved eye is a full 3-tomoe

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int key, int mode) { press(instance, entity, Math.floorMod(mode, IDS.length), 0); }

    /** One Sharingan mode (0 eyes, 1 read, 2 passive, 3 take), also used by the evolved skills; {@code cd} is the cooldown slot of the eyes mode. */
    static void press(ManasSkillInstance instance, LivingEntity entity, int sm, int cd) {
        if (!(entity instanceof ServerPlayer p) || !p.isAlive()) return;
        int mode = sm;
        if (Math.floorMod(mode, IDS.length) >= 4) { NarutoArts.press(instance, p, Math.floorMod(mode, IDS.length) - 4, 17 + Math.floorMod(mode, IDS.length) - 4); return; }       // 6.5.0: the Naruto arts
        if (Math.floorMod(mode, IDS.length) == 3) {
            if (!NUConfig.SHARINGAN_TOMOE.get() || stage(instance, p) < 3) { p.displayClientMessage(Component.literal("Master the Sharingan first.").withStyle(ChatFormatting.RED), true); return; }
            boolean on = !p.getPersistentData().getBoolean(TAKE);
            p.getPersistentData().putBoolean(TAKE, on);
            p.displayClientMessage(Component.literal("Take Their Eyes: " + (on ? "ready (kill a Kakashi or a Sharingan user)" : "off")).withStyle(ChatFormatting.DARK_RED), true);
            return;
        }
        if (Math.floorMod(mode, IDS.length) == 2) {
            if (!NUConfig.SHARINGAN_TOMOE.get() || stage(instance, p) < 3) { p.displayClientMessage(Component.literal("Master the Sharingan to 3-Tomoe first.").withStyle(ChatFormatting.RED), true); return; }
            boolean on = !p.getPersistentData().getBoolean(PASSIVE);
            p.getPersistentData().putBoolean(PASSIVE, on);
            syncNow(p);
            p.displayClientMessage(Component.literal("3-Tomoe passive: " + (on ? "ON (2-Tomoe, free)" : "OFF")).withStyle(ChatFormatting.DARK_RED), true);
            return;
        }
        if (Math.floorMod(mode, IDS.length) == 1) {
            p.displayClientMessage(Component.literal("Sharingan: " + (active(p) ? "your eyes are open." : "your eyes are closed.") + " " + stage(instance, p) + "-Tomoe.").withStyle(ChatFormatting.RED), true);
            return;
        }
        if (instance.onCoolDown(cd)) { p.displayClientMessage(Component.literal("Your eyes are tired (" + instance.getCoolDown(cd) + "s).").withStyle(ChatFormatting.RED), true); return; }
        p.getPersistentData().putLong(UNTIL, p.serverLevel().getGameTime() + EYES_TICKS);
        p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, EYES_TICKS, 0, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, EYES_TICKS, 0, false, false));
        instance.setCoolDown(com.newuniverse.nusmp.NUSMP.ticksToSeconds(REST_TICKS), cd);
        instance.markDirty();
        syncNow(p);
        p.displayClientMessage(Component.literal("Sharingan!").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), true);
    }

    @Override public boolean onHeld(ManasSkillInstance i, LivingEntity e, int heldTicks, int mode) { return true; }

    @Override public void onRelease(ManasSkillInstance i, LivingEntity e, int heldTicks, int keyNumber, int mode) { }

    static boolean active(ServerPlayer p) { return p.serverLevel().getGameTime() < p.getPersistentData().getLong(UNTIL); }

    /** While the eyes are open one blow in five (a melee hit or an arrow) is read and dodged. */
    @Override
    public boolean onTakenDamage(ManasSkillInstance i, LivingEntity owner, DamageSource source, Changeable<Float> amount) { return reads(i, owner, source, amount); }

    static boolean reads(ManasSkillInstance i, LivingEntity owner, DamageSource source, Changeable<Float> amount) {
        if (!(owner instanceof ServerPlayer p) || !(active(p) || (NUConfig.SHARINGAN_TOMOE.get() && p.getPersistentData().getBoolean(PASSIVE) && stage(i, p) >= 3)) || source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
        if (!(source.getDirectEntity() instanceof LivingEntity || source.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE))) return true;
        double chance = DODGE;
        if (NUConfig.SHARINGAN_TOMOE.get()) {
            int st = SharinganRules.effectiveStage(stage(i, p), active(p), true);
            chance = SharinganRules.dodge(st);
            if (p.getRandom().nextDouble() < chance) { amount.set(0f); grow(i, p, SharinganRules.masteryGain(st) * 4.0); }
            return true;
        }
        if (p.getRandom().nextDouble() < chance) amount.set(0f);
        return true;
    }

    // ---------------------------------------------------------------- the grant
    private static Skills skillsOf(ServerPlayer p) {
        try { return SkillAPI.getSkillsFrom(p); } catch (RuntimeException noSkills) { return null; }
    }

    public static boolean has(ServerPlayer p) {
        Skills s = skillsOf(p);
        return s != null && (s.getSkill(NUSkills.SHARINGAN.getId()).isPresent() || s.getSkill(NUSkills.MANGEKYO_SHARINGAN.getId()).isPresent() || s.getSkill(NUSkills.KAMUI.getId()).isPresent());   // 5.82.0: the whole line counts
    }

    /** Learns the skill once; false when it is already held or the player has no skill data. */
    public static boolean grant(ServerPlayer p) {
        Skills s = skillsOf(p);
        if (s == null || has(p)) return false;
        s.learnSkill(NUSkills.SHARINGAN.get().createDefaultInstance(), Component.literal("You tore out Kakashi's eye: the unique skill Sharingan is yours.").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
        return true;
    }

    /** Server only: an armed, mastered owner who kills a Kakashi or another Sharingan owner harvests one eye (a Phase 2 Kakashi counts as a Phase 2 eye, kept for the Mangekyo). */
    public static void register(net.neoforged.bus.api.IEventBus bus) {
        // 6.2.4: the face state no longer depends on the skill ticking: once a second per player, on login, and to every player who starts to see the owner.
        bus.addListener((net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e) -> {
            if (e.getEntity() instanceof ServerPlayer p && p.tickCount % 20 == 3) syncNow(p);
        });
        bus.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) p.getPersistentData().remove(EYES_SENT);
        });
        bus.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e) -> {
            if (e.getTarget() instanceof ServerPlayer owner && e.getEntity() instanceof ServerPlayer viewer && owner.getPersistentData().getInt(EYES_SENT) != 0)
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(viewer, new SharinganNet.Eyes(owner.getId(), owner.getPersistentData().getInt(EYES_SENT)));
        });
        bus.addListener((net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) -> {
            if (!NUConfig.SHARINGAN_TOMOE.get() || !(e.getSource().getEntity() instanceof ServerPlayer k) || k == e.getEntity() || !k.getPersistentData().getBoolean(TAKE) || !has(k)) return;
            boolean kakashi = e.getEntity() instanceof com.newuniverse.nusmp.arc.kakashi.KakashiBoss;
            if (!kakashi && !(e.getEntity() instanceof ServerPlayer v && has(v))) return;
            var d = k.getPersistentData();
            d.putInt(EYES, d.getInt(EYES) + 1);
            if (e.getEntity() instanceof com.newuniverse.nusmp.arc.kakashi.KakashiBoss b && b.phaseIdx() >= 1 || e.getEntity() instanceof ServerPlayer) d.putInt(EYES_P2, d.getInt(EYES_P2) + 1);
            com.newuniverse.nusmp.quests.NusmpEvents.fire(k, "sharingan.eye_taken");
            k.displayClientMessage(Component.literal("You take their eye (" + d.getInt(EYES) + " held).").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), true);
        });
    }
}
