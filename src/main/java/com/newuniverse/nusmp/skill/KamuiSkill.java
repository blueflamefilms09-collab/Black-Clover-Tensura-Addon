package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.rules.UltimateClass;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.network.api.util.Changeable;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 5.67.0 Mastered Mangekyo Sharingan: Kamui (Ultimate), given when both eyes are awake. Modes: Kamui Vortex (pull yourself and the foes within 4 blocks into the Kamui dimension, back after 60 s), Kamui Portal (a gateway
 * for you and the players near you to where you look, or with a mastered skill and sneaking to your respawn in any dimension), Spatial Severance (cancels a target's spatial effects and Kamui, sneaking: one Kamui Shuriken),
 * Kamui Step (phase through walls, up to 8 blocks), Susano'o (60 s awakening: a shockwave with brief invulnerability, 75 % damage reduction, flight, a 4-hit twin-blade string) and, while it stands, Chakra Dash, Kamui Shuriken
 * Barrage, Kamui Lightning Cutter and Space-Time Tear. Both eyes together halve every rest. Server only. Worst case per cast: one entity query (at most {@code SkillTargets.MAX_FOES}), at most 8 pulled, 10 hit.
 */
public class KamuiSkill extends NUSkill {
    @Override protected int[] nameColors() { return new int[]{0x9A6BFF, 0x4FD8FF, 0xF2EAFF}; }

    static final SkillText TEXT = SkillText.of("kamui", "Mastered Mangekyo Sharingan: Kamui",
            "Ultimate. The Mastered Mangekyo Sharingan; it replaced the Mangekyo and keeps all its modes. USE THE TOGGLE BUTTON to open your eyes (Mangekyo on your face, sight, chance to read blows). Modes: Kamui Vortex (pull yourself and foes within 4 blocks into the Kamui dimension for a minute; use it inside to come back), Kamui Portal (a gateway for you and nearby players to where you look; mastered and sneaking, to your respawn), Spatial Severance (cancels a target's spatial effects; sneak for a Kamui Shuriken), Kamui Step (walk through walls up to 8 blocks), Susano'o (press once to raise the giant spirit - flight, three-quarters less damage, a twin-blade string - and press again to lower it; it costs energy every second), then, while it stands: Chakra Dash, Kamui Shuriken Barrage, Kamui Lightning Cutter, Space-Time Tear and Wing Cyclone. Also Kamui Phase, Kamui Snipe, Sharingan Eyes, Read, 3-Tomoe Passive and Take Their Eyes. Both eyes halve every rest.");
    private static final String[] IDS = {"vortex", "portal", "sever", "step", "susanoo", "dash", "barrage", "cutter", "tear", "cyclone", "phase", "snipe", "eyes", "read", "passive", "take", "amaterasu", "chidori", "shadow_clone", "genjutsu", "copy", "tsukuyomi"};
    private static final String[] NAMES = {"Kamui: Vortex", "Kamui: Portal", "Kamui: Spatial Severance", "Kamui: Step", "Susano'o", "Susano'o: Chakra Dash", "Susano'o: Kamui Shuriken Barrage", "Susano'o: Kamui Lightning Cutter", "Susano'o: Space-Time Tear", "Susano'o: Wing Cyclone", "Kamui Phase (Right eye)", "Kamui Snipe (Left eye)", "Sharingan Eyes", "Read", "3-Tomoe Passive", "Take Their Eyes", "Amaterasu", "Chidori", "Shadow Clone", "Genjutsu", "Sharingan Copy", "Tsukuyomi"};
    private static final int[] REST = {1200, 600, 400, 100, 0, 60, 300, 400, 1800, 600, 0, 0, 0, 0, 0, 0};          // ticks, before the halving
    private static final double[] COST = {600, 400, 300, 100, 1500, 100, 500, 600, 2500, 700, 0, 0, 0, 0, 0, 0};
    static final String SUS_UNTIL = "anime_multiverse_susanoo_until", SEVERED = "anime_multiverse_kamui_severed", COMBO = "anime_multiverse_susanoo_combo", COMBO_AT = "anime_multiverse_susanoo_combo_at", FLY = "anime_multiverse_susanoo_fly";
    public static final int SUS_TICKS = 1200, PULL_TICKS = 1200, MAX_PULLED = 8, MAX_TRACKED = 64;
    public static final ResourceKey<net.minecraft.world.level.Level> KAMUI = ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("anime_multiverse", "kamui"));

    public KamuiSkill() { super(SkillType.ULTIMATE, TEXT, true); }
    @Override public UltimateClass ultimateClass() { return UltimateClass.LORD; }
    @Override public int getModes(ManasSkillInstance i) { return IDS.length; }
    @Override public int nextMode(LivingEntity e, ManasSkillInstance i, int mode, boolean reverse) { return Math.floorMod(mode + (reverse ? -1 : 1), IDS.length); }
    @Override public String getModeId(ManasSkillInstance i, int mode) { return "kamui." + IDS[Math.floorMod(mode, IDS.length)]; }
    @Override public Component getModeName(ManasSkillInstance i, int mode) { int m = Math.floorMod(mode, IDS.length); return SkillMsg.mode("kamui." + IDS[m], NAMES[m]); }
    @Override public boolean onHeld(ManasSkillInstance i, LivingEntity e, int heldTicks, int mode) { return true; }
    @Override public void onRelease(ManasSkillInstance i, LivingEntity e, int heldTicks, int keyNumber, int mode) { }
    @Override public boolean canTick(ManasSkillInstance i, LivingEntity e) { return true; }

    /** 5.82.0: the toggle button of the Tensura skill menu is the eyes of the whole line: the Mangekyo on your face and the Sharingan's passives (sight, reading a blow). The Susano'o has its own on/off mode. */
    @Override public boolean canBeToggled(ManasSkillInstance i, LivingEntity e) { return true; }

    @Override
    public void onToggleOn(ManasSkillInstance i, LivingEntity e) {
        super.onToggleOn(i, e);
        if (e instanceof ServerPlayer p) SharinganSkill.eyesOn(p);
    }

    @Override
    public void onToggleOff(ManasSkillInstance i, LivingEntity e) {
        super.onToggleOff(i, e);
        if (e instanceof ServerPlayer p) SharinganSkill.eyesOff(p);
    }

    // ------------------------------------------------------------------ state
    static long now(ServerPlayer p) { return p.serverLevel().getGameTime(); }
    static boolean sus(ServerPlayer p) { return now(p) < p.getPersistentData().getLong(SUS_UNTIL); }
    static boolean severed(Entity e) { return e.level().getGameTime() < e.getPersistentData().getLong(SEVERED); }
    static void say(ServerPlayer p, String m) { p.displayClientMessage(Component.literal(m).withStyle(ChatFormatting.AQUA), true); }
    static final Map<UUID, Pulled> PULLED = new HashMap<>();
    record Pulled(ResourceKey<net.minecraft.world.level.Level> dim, Vec3 pos, long back) {}

    static final String SUS_SENT = "anime_multiverse_susanoo_sent";
    public static final double SUS_DRAIN = 60;

    /** Once a second: the eyes' tick, the Susano'o's aura, its upkeep and its flag for the viewers (sent whenever it differs from what was last sent, so it can never stay stuck on). */
    @Override
    public void onTick(ManasSkillInstance i, LivingEntity e) {
        SharinganSkill.tickEyes(i, e);
        if (!(e instanceof ServerPlayer p) || p.tickCount % 20 != 0) return;
        boolean on = sus(p);
        if (on && !p.isCreative() && !charge(i, p, 4, price(i, p, SUS_DRAIN))) { p.getPersistentData().putLong(SUS_UNTIL, 0L); on = false; say(p, "Out of energy: the Susano'o fades."); }
        var d = p.getPersistentData();
        if (d.getBoolean(SUS_SENT) != on) { d.putBoolean(SUS_SENT, on); SharinganSkill.pushSusanoo(p, on); }
        if (on) {
            VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.SHADOW_UNITE, p, p.position().add(0, 1, 0), 0xFF40E0D0, 24, 3.5f);
            if (!p.isCreative() && !p.getAbilities().mayfly) { p.getAbilities().mayfly = true; p.onUpdateAbilities(); p.getPersistentData().putBoolean(FLY, true); }
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, false, false));
        } else if (p.getPersistentData().getBoolean(FLY)) {
            p.getPersistentData().putBoolean(FLY, false);
            if (!p.isCreative() && !p.isSpectator()) { p.getAbilities().mayfly = false; p.getAbilities().flying = false; p.onUpdateAbilities(); }
            say(p, "The Susano'o fades.");
        }
    }

    /** Super armour while the Susano'o stands: three blows in four are absorbed. */
    @Override
    public boolean onTakenDamage(ManasSkillInstance i, LivingEntity owner, DamageSource source, Changeable<Float> amount) {
        if (owner instanceof ServerPlayer p && sus(p) && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) { amount.set(amount.get() * 0.25f); return true; }
        return SharinganSkill.reads(i, owner, source, amount);
    }

    // ------------------------------------------------------------------ the press
    @Override
    public void onPressed(ManasSkillInstance i, LivingEntity entity, int key, int mode) {
        if (!(entity instanceof ServerPlayer p) || !p.isAlive() || !NUConfig.SHARINGAN_TOMOE.get()) return;
        int m = Math.floorMod(mode, IDS.length);
        if (severed(p)) { say(p, "Your space is severed: Kamui will not answer."); return; }
        if (m == 0 && p.level().dimension().equals(KAMUI)) { leave(p); return; }                  // 5.78.0: the vortex inside the Kamui dimension is the way out, free of cost
        if (m == 16) { Amaterasu.cast(i, p, 16); return; }
        if (m >= 17) { SharinganSkill.press(i, p, m - 13, 0); return; }                          // 6.5.0: the Naruto arts                                     // 6.3.0: Amaterasu
        if (m >= 10) {                                                                      // 5.82.0: the Mangekyo's and the Sharingan's own modes live on here
            if (m <= 11) MangekyoSkill.eye(i, p, m - 10, m);
            else SharinganSkill.press(i, p, m - 12, m);
            return;
        }
        if (m == 4 && sus(p)) { p.getPersistentData().putLong(SUS_UNTIL, 0L); p.getPersistentData().putBoolean(SUS_SENT, false); SharinganSkill.pushSusanoo(p, false); say(p, "The Susano'o fades."); return; }   // 5.82.0: press again to lower it
        if (m >= 5 && !sus(p)) { say(p, "Raise the Susano'o first."); return; }
        if (i.onCoolDown(m)) { say(p, "Your eyes are tired (" + i.getCoolDown(m) + "s)."); return; }
        if (!pay(i, p, m, COST[m])) return;
        boolean ok = switch (m) {
            case 0 -> vortex(p);
            case 1 -> portal(p, i.isMastered(p));
            case 2 -> sever(p);
            case 3 -> step(p, 8);
            case 4 -> susanoo(p);
            case 5 -> dash(p);
            case 6 -> barrage(p);
            case 7 -> cutter(p);
            case 8 -> tear(p);
            default -> cyclone(p);
        };
        if (!ok) { SkillUtil.refund(p, COST[m]); return; }
        cooldown(i, m, REST[m] / 2);                                         // both eyes: every rest halved
        grow(i, p, 1.0);
    }

    // ------------------------------------------------------------------ Kamui dimension
    static ServerLevel kamui(ServerPlayer p) {
        ServerLevel l = p.getServer().getLevel(KAMUI);
        if (l == null) return null;
        KamuiRealm.ensure(l);                                                // 5.82.0: the white towers under a starry sky (was a black box)
        return l;
    }

    static boolean pullable(Entity e) { return e instanceof LivingEntity && !(e instanceof com.newuniverse.nusmp.arc.ArcBoss) && !(e instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon) && !(e instanceof net.minecraft.world.entity.boss.wither.WitherBoss) && !severed(e); }

    static void send(Entity e, ServerLevel to, Vec3 at) { e.teleportTo(to, at.x, at.y, at.z, java.util.Set.of(), e.getYRot(), e.getXRot()); }

    static final String RETURN = "anime_multiverse_kamui_return";

    /** 5.78.0: back from the Kamui dimension to where you were taken from (saved in the player's data, so it survives a restart), else to the respawn point. */
    static void leave(ServerPlayer p) {
        var d = p.getPersistentData();
        var pl = PULLED.remove(p.getUUID());
        ServerLevel to = null; Vec3 at = null;
        if (pl != null) { to = p.getServer().getLevel(pl.dim()); at = pl.pos(); }
        else if (d.contains(RETURN)) {
            var t = d.getCompound(RETURN);
            to = p.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(t.getString("dim"))));
            at = new Vec3(t.getDouble("x"), t.getDouble("y"), t.getDouble("z"));
        }
        if (to == null || at == null) { to = p.getServer().overworld(); var sp = p.getRespawnPosition(); at = sp != null ? Vec3.atBottomCenterOf(sp) : Vec3.atBottomCenterOf(to.getSharedSpawnPos()); }
        d.remove(RETURN);
        VfxSpawn.send(p.serverLevel(), VfxShape.NARUTO_RIPPLE, p.position().add(0, 1.2, 0), p.position().add(0, 1.2, 0), 0xFF8A3CFF, 36, 2.5f);
        send(p, to, at);
        say(p, "You step out of the Kamui dimension.");
    }

    private boolean vortex(ServerPlayer p) {
        ServerLevel k = kamui(p);
        if (k == null) { say(p, "The Kamui dimension is not loaded."); return false; }
        List<Entity> take = new ArrayList<>();
        take.add(p);
        for (LivingEntity t : p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(4), t -> t != p && t.isAlive() && pullable(t))) if (take.size() <= MAX_PULLED) take.add(t);
        VfxSpawn.send(p.serverLevel(), VfxShape.SHADOW_UNITE, p.position(), p.position().add(0, 1, 0), 0xFF000000, 30, 3f);
        VfxSpawn.send(p.serverLevel(), VfxShape.NARUTO_RIPPLE, p.position().add(0, 1.2, 0), p.position().add(0, 1.2, 0), 0xFF8A3CFF, 36, 2.5f);      // 6.5.0: space ripples shut round you
        int n = 0;
        for (Entity e : take) {
            if (PULLED.size() >= MAX_TRACKED && !PULLED.containsKey(e.getUUID())) continue;
            PULLED.put(e.getUUID(), new Pulled(e.level().dimension(), e.position(), now(p) + PULL_TICKS));
            if (e instanceof ServerPlayer sp) {
                var t = new net.minecraft.nbt.CompoundTag();
                t.putString("dim", e.level().dimension().location().toString()); t.putDouble("x", e.getX()); t.putDouble("y", e.getY()); t.putDouble("z", e.getZ());
                sp.getPersistentData().put(RETURN, t);
            }
            send(e, k, new Vec3(e == p ? 0.5 : (n % 5 - 2) * 2 + 0.5, 64, e == p ? 0.5 : 3 + n / 5 * 2 + 0.5));
            n++;
        }
        say(p, "Kamui: the vortex takes " + n + " into the black pillars. It lets go in a minute.");
        return true;
    }

    static void tickPulled(net.minecraft.server.MinecraftServer s) {
        if (PULLED.isEmpty()) return;
        long t = s.overworld().getGameTime();
        var it = PULLED.entrySet().iterator();
        while (it.hasNext()) {
            var en = it.next();
            if (t < en.getValue().back()) continue;
            Entity e = null;
            for (ServerLevel l : s.getAllLevels()) { e = l.getEntity(en.getKey()); if (e != null) break; }
            if (e == null && s.getPlayerList().getPlayer(en.getKey()) != null) e = s.getPlayerList().getPlayer(en.getKey());
            if (e != null) { ServerLevel to = s.getLevel(en.getValue().dim()); if (to != null) send(e, to, en.getValue().pos()); }
            it.remove();
        }
    }

    /** 5.78.0: a player left in the Kamui dimension with no pull on record (a restart lost the map, or the pull ended while they were offline) is sent home within a second. */
    static void rescue(net.minecraft.server.MinecraftServer s) {
        ServerLevel k = s.getLevel(KAMUI);
        if (k == null) return;
        for (ServerPlayer p : k.players()) if (!PULLED.containsKey(p.getUUID()) && !p.isCreative() && !p.isSpectator()) leave(p);
    }

    // ------------------------------------------------------------------ portal, severance, step
    private boolean portal(ServerPlayer p, boolean mastered) {
        List<Entity> group = new ArrayList<>(List.of(p));
        for (ServerPlayer o : p.serverLevel().getEntitiesOfClass(ServerPlayer.class, p.getBoundingBox().inflate(4), o -> o != p && o.isAlive() && !severed(o))) if (group.size() <= MAX_PULLED) group.add(o);
        if (mastered && p.isShiftKeyDown()) {                                // bridges to any known dimension: where you last slept or spawned
            var key = p.getRespawnDimension();
            ServerLevel to = p.getServer().getLevel(key);
            BlockPos at = p.getRespawnPosition() != null ? p.getRespawnPosition() : to == null ? null : to.getSharedSpawnPos();
            if (to == null || at == null) { say(p, "No known place to open a gateway to."); return false; }
            for (Entity e : group) send(e, to, Vec3.atBottomCenterOf(at).add(0, 1, 0));
            say(p, "Kamui: the gateway bridges to your known land (" + (group.size() - 1) + " follow).");
            return true;
        }
        Vec3 a = p.getEyePosition(), b = a.add(p.getLookAngle().scale(64));
        var hit = p.level().clip(new net.minecraft.world.level.ClipContext(a, b, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p));
        Vec3 at = hit.getLocation().subtract(p.getLookAngle().scale(1.0));
        for (Entity e : group) send(e, p.serverLevel(), at.add(0, 0.1, 0));
        say(p, "Kamui: a gateway opens (" + (group.size() - 1) + " follow).");
        return true;
    }

    private boolean sever(ServerPlayer p) {
        Vec3 a = p.getEyePosition(), b = a.add(p.getLookAngle().scale(p.isShiftKeyDown() ? 32 : 48));
        List<LivingEntity> t = SkillTargets.foesAlong(p, a, b, 1.2);
        if (t.isEmpty()) { say(p, "Nothing in your sight."); return false; }
        LivingEntity x = t.get(0);
        if (p.isShiftKeyDown()) { x.hurt(p.damageSources().indirectMagic(p, p), 40f); say(p, "Kamui Shuriken."); }
        else {
            x.removeEffect(MobEffects.LEVITATION); x.removeEffect(MobEffects.INVISIBILITY); x.removeEffect(MobEffects.SLOW_FALLING);
            x.getPersistentData().putLong(SEVERED, x.level().getGameTime() + 200);
            x.getPersistentData().putLong(MangekyoSkill.PHASE_UNTIL, 0L);
            x.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
            say(p, "Kamui: their space is severed for ten seconds.");
        }
        VfxSpawn.send(p.serverLevel(), VfxShape.WIND_SLASH, a, x.position().add(0, 1, 0), 0xFF40E0D0, 12, 1f);
        return true;
    }

    /** Phase through walls: the furthest free spot along the look up to {@code max} blocks (shared with the Mangekyo's sneaking phase). */
    public static boolean step(ServerPlayer p, int max) {
        Vec3 d = p.getLookAngle().multiply(1, 0, 1).normalize();
        ServerLevel l = p.serverLevel();
        Vec3 best = null;
        for (int k = 1; k <= max; k++) {
            Vec3 c = p.position().add(d.scale(k));
            if (l.noCollision(p, p.getBoundingBox().move(c.subtract(p.position())))) best = c;
        }
        if (best == null) { say(p, "No room on the far side."); return false; }
        p.teleportTo(best.x, best.y, best.z);
        p.invulnerableTime = Math.max(p.invulnerableTime, 10);
        return true;
    }

    // ------------------------------------------------------------------ Susano'o
    private boolean susanoo(ServerPlayer p) {
        SkillAcquire.once(p, "kamui.susanoo", null);
        p.getPersistentData().putLong(SUS_UNTIL, Long.MAX_VALUE / 2);      // 5.82.0: no timer: it stands until you lower it (press again) or run out of energy
        p.getPersistentData().putBoolean(SUS_SENT, true);
        p.invulnerableTime = Math.max(p.invulnerableTime, 30);              // the awakening's startup frames
        for (LivingEntity t : SkillTargets.foes(p, p.position(), 7)) {
            Vec3 away = t.position().subtract(p.position()).multiply(1, 0, 1).normalize();
            t.setDeltaMovement(away.x * 1.4, 0.5, away.z * 1.4);
            t.hurtMarked = true;
        }
        VfxSpawn.send(p.serverLevel(), VfxShape.WIND_RING, p.position().add(0, 0.5, 0), p.position().add(0, 1, 0), 0xFF40E0D0, 20, 3f);
        FeelNet.impact(p.serverLevel(), p.position(), 2.0f, 14, 6f);
        SharinganSkill.pushSusanoo(p, true);
        say(p, "Susano'o!");
        return true;
    }

    private boolean dash(ServerPlayer p) {
        Vec3 d = p.getLookAngle();
        p.setDeltaMovement(d.scale(2.2)); p.hurtMarked = true;              // about 0.3 s over 6 blocks
        p.invulnerableTime = Math.max(p.invulnerableTime, 8);
        return true;
    }

    private boolean barrage(ServerPlayer p) {
        Vec3 a = p.getEyePosition();
        List<LivingEntity> t = SkillTargets.foesInCone(p, 24, 0.5);
        if (t.isEmpty()) { say(p, "Nothing to throw at."); return false; }
        int n = 0;
        for (LivingEntity x : t) {
            if (n++ >= 5) break;
            x.hurt(p.damageSources().indirectMagic(p, p), 30f);
            x.setDeltaMovement(x.getDeltaMovement().add(p.position().subtract(x.position()).normalize().scale(0.4)));   // the implosion pulls inward
            x.hurtMarked = true;
            VfxSpawn.send(p.serverLevel(), VfxShape.WIND_SLASH, a, x.position().add(0, 1, 0), 0xFF000000, 10, 0.8f);
        }
        return true;
    }

    private boolean cutter(ServerPlayer p) {
        Vec3 from = p.position(), d = p.getLookAngle().normalize();
        List<LivingEntity> hit = SkillTargets.foesAlong(p, from.add(0, 1, 0), from.add(d.scale(9)).add(0, 1, 0), 1.5);
        step(p, 8);
        p.invulnerableTime = Math.max(p.invulnerableTime, 12);              // intangible while it passes
        for (LivingEntity x : hit) {
            if (hit.indexOf(x) >= 10) break;
            x.hurt(p.damageSources().indirectMagic(p, p), 80f);
            x.setDeltaMovement(d.x * 1.6, 0.4, d.z * 1.6); x.hurtMarked = true;
        }
        VfxSpawn.send(p.serverLevel(), VfxShape.WIND_SLASH, from.add(0, 1, 0), p.position().add(0, 1, 0), 0xFF3AA0FF, 10, 1.5f);
        return true;
    }

    private boolean tear(ServerPlayer p) {
        Vec3 a = p.getEyePosition(), b = a.add(p.getLookAngle().scale(40));
        List<LivingEntity> t = SkillTargets.foesAlong(p, a, b, 3);
        Vec3 at = t.isEmpty() ? b : t.get(0).position();
        int n = 0;
        for (LivingEntity x : SkillTargets.foes(p, at, 6)) {
            if (n++ >= 10) break;
            for (int h = 0; h < 3; h++) x.hurt(p.damageSources().indirectMagic(p, p), 60f);       // three hits of the spatial tear (the damage clamp still holds)
            x.invulnerableTime = 0;
        }
        VfxSpawn.send(p.serverLevel(), VfxShape.WIND_RING, at, at.add(0, 1, 0), 0xFF000000, 30, 6f);
        FeelNet.impact(p.serverLevel(), at, 3.0f, 24, 10f);
        return true;
    }

    /** 5.74.0 Wing Cyclone: the wings draw foes within 8 blocks in (a pull toward you), then a spinning cut hurts them. At most the foe cap, one query. */
    static boolean cyclone(ServerPlayer p) {
        List<LivingEntity> foes = SkillTargets.foes(p, p.position(), 8);
        if (foes.isEmpty()) { say(p, "No one in reach of the wings."); return false; }
        for (LivingEntity x : foes) {
            Vec3 in = p.position().subtract(x.position()).multiply(1, 0, 1).normalize().scale(1.1);
            x.setDeltaMovement(in.x, 0.35, in.z);
            x.hurtMarked = true;
            x.hurt(p.damageSources().indirectMagic(p, p), 25f);
            x.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 4, 10, false, false));          // a brief freeze: the hit-stop on the victim
        }
        VfxSpawn.send(p.serverLevel(), VfxShape.WIND_RING, p.position().add(0, 0.5, 0), p.position().add(0, 1, 0), 0xFF40E0D0, 30, 8f);
        FeelNet.impact(p.serverLevel(), p.position(), 2.2f, 16, 7f);
        return true;
    }

    // ------------------------------------------------------------------ the twin-blade string and housekeeping
    public static void register(IEventBus bus) {
        bus.addListener((ServerTickEvent.Post e) -> { if (e.getServer().getTickCount() % 20 == 0) { tickPulled(e.getServer()); rescue(e.getServer()); } });
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) { var pl = PULLED.remove(p.getUUID()); if (pl != null && p.getServer() != null) { ServerLevel to = p.getServer().getLevel(pl.dim()); if (to != null) send(p, to, pl.pos()); } } });
        bus.addListener((LivingDamageEvent.Post e) -> {
            if (!(e.getSource().getEntity() instanceof ServerPlayer p) || !e.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK) || !sus(p)) return;
            var d = p.getPersistentData();
            long t = now(p);
            int n = t - d.getLong(COMBO_AT) > 30 ? 0 : d.getInt(COMBO);
            n++;
            LivingEntity v = e.getEntity();
            if (n == 3) { v.setDeltaMovement(v.getDeltaMovement().add(0, 0.9, 0)); v.hurtMarked = true; }                         // the spinning launch
            else if (n >= 4) {                                                                                                  // the slam and a chakra wave along the ground
                for (LivingEntity x : SkillTargets.foes(p, v.position(), 4)) x.hurt(p.damageSources().indirectMagic(p, p), 60f);
                VfxSpawn.send(p.serverLevel(), VfxShape.WIND_SLASH, p.position().add(0, 0.2, 0), v.position().add(0, 0.2, 0), 0xFF40E0D0, 12, 2f);
                FeelNet.impact(p.serverLevel(), v.position(), 1.6f, 10, 5f);
                for (LivingEntity x : SkillTargets.foes(p, v.position(), 4)) x.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 4, 10, false, false));          // hit-stop on the victims
                n = 0;
            } else v.hurt(p.damageSources().indirectMagic(p, p), 12f);                                                           // the cross-slash
            d.putInt(COMBO, n); d.putLong(COMBO_AT, t);
        });
    }

    public static boolean has(ServerPlayer p) {
        try { var s = io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(p); return s != null && s.getSkill(NUSkills.KAMUI.getId()).isPresent(); } catch (RuntimeException e) { return false; }
    }
}
