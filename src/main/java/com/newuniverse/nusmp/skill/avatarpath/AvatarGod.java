package com.newuniverse.nusmp.skill.avatarpath;

import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.GodOfAvatarsSkill;
import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.skill.SkillMsg;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.util.EnergyHelper;
import io.github.manasmods.tensura.util.SubordinateHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.DoublePredicate;
import java.util.function.IntConsumer;

/**
 * What only the God of Avatars has: how it is reached, Legion, Barrage, Body Swap, Power Lending, Two Faces, Convergence and Mind Fortress.
 * Cost: nothing per tick; once a second one look at each running Legion and Two Faces (one box query of 16 blocks); at most 12 bodies moved by one press.
 */
public final class AvatarGod {
    private AvatarGod() {}

    private record Back(UUID id, boolean wasOut, String dimension, long pos) {}
    private record Legion(long until, List<Back> backs) {}
    private record Faces(UUID hero, UUID demon, long until) {}

    private static final Map<UUID, Legion> LEGIONS = new HashMap<>();
    private static final Map<UUID, Faces> FACES = new HashMap<>();
    /** Bodies cut from the link by a mind attack, and when they come back. */
    private static final Map<UUID, Long> CUT = new HashMap<>();
    private static final String LENT = "nusmpLent", LENT_UNTIL = "nusmpLentUntil", LENT_FAMILY = "nusmpLentFamily";
    private static final Set<String> MIND = Set.of("fear", "hypnosis", "insanity", "mind_control", "soul_drain");
    private static final TagKey<DamageType> SPIRITUAL = TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("tensura", "is_spiritual"));
    static final int LEGION_SECONDS = 20, FACES_SECONDS = 60;

    /** Is this maker a God of Avatars? Never creates a record. */
    static boolean god(MinecraftServer server, UUID owner) {
        AvatarRoster roster = AvatarRoster.get(server);
        return roster.knows(owner) && roster.owner(owner, System.currentTimeMillis()).god;
    }

    // ------------------------------------------------------------------ getting it
    /** The Soul Forge asks. */
    public static boolean tryEvolve(ServerPlayer p) {
        return AvatarRoster.get(p.server).knows(p.getUUID()) && tryEvolve(p, AvatarPathService.owner(p));
    }

    /** For the Soul Forge screen: everything but the mastery and the price is there. */
    public static boolean meets(ServerPlayer p) { return AvatarRoster.get(p.server).knows(p.getUUID()) && can(p, AvatarPathService.owner(p), true); }

    private static boolean can(ServerPlayer p, AvatarRoster.Owner o, boolean mastered) {
        if (o.god || AvatarPossession.possessing(p) || o.projectUntil > 0 || AvatarFocus.focused(p.getUUID())) return false;
        int best = o.avatars.values().stream().mapToInt(i -> AvatarRules.stage(i.evolutions)).max().orElse(0);
        return AvatarRules.canEvolve(mastered, AvatarRules.next(o.bought) == null, EnergyHelper.getMaxMagicule(p), best);
    }

    /** Creator mastered, the whole ladder, 2 million max magicule, one avatar evolved twice. Looked at every 5 s. */
    static boolean tryEvolve(ServerPlayer p, AvatarRoster.Owner o) {
        var held = SkillAPI.getSkillsFrom(p).getSkill(NUSkills.CREATOR_OF_AVATARS.get().getRegistryName());
        if (held.isEmpty() || !can(p, o, held.get().isMastered(p))
                || !com.newuniverse.nusmp.skill.SoulForgeEvolution.ready(p, NUSkills.CREATOR_OF_AVATARS.get(), NUSkills.GOD_OF_AVATARS.get()) || !evolve(p)) return false;
        com.newuniverse.nusmp.skill.SoulForgeEvolution.pay(p, NUSkills.CREATOR_OF_AVATARS.get(), NUSkills.GOD_OF_AVATARS.get());
        return true;
    }

    /** Becomes the God: the avatars, the ladder and the Cloud are keyed by UUID and come along. Also the admin's shortcut. */
    public static boolean evolve(ServerPlayer p) {
        var skills = SkillAPI.getSkillsFrom(p);
        ResourceLocation from = NUSkills.CREATOR_OF_AVATARS.get().getRegistryName();
        if (skills.getSkill(NUSkills.GOD_OF_AVATARS.get().getRegistryName()).isPresent()) return false;
        ManasSkillInstance god = NUSkills.GOD_OF_AVATARS.get().createDefaultInstance();
        skills.getSkill(from).ifPresent(old -> god.getOrCreateTag().merge(old.getOrCreateTag().copy()));
        god.getOrCreateTag().putBoolean("NoMagiculeCost", true);
        if (!skills.learnSkill(god, SkillMsg.t("avatarpath.evolved_god", "Creator of Avatars has become God of Avatars.").withStyle(ChatFormatting.GOLD))) return false;
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        for (AvatarRoster.Individual i : o.avatars.values()) {           // the bodies follow the new skill before the old one goes
            CloneEntity c = AvatarPathService.body(p.server, p.getUUID(), i);
            if (c != null) c.setSkill(god);
        }
        skills.forgetSkill(from);
        o.god = true;
        AvatarRoster.get(p.server).setDirty();
        AvatarShow.god(p);
        NusmpEvents.fire(p, "avatarpath.unlock", "god");
        return true;
    }

    // ------------------------------------------------------------------ presses
    public static void press(ServerPlayer p, ManasSkillInstance instance, int mode, DoublePredicate pay, IntConsumer cooldown, Runnable grow) {
        if (AvatarPossession.possessing(p)) { AvatarPathService.say(p, "busy_possessing", "Return to your own body first."); return; }
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        double max = EnergyHelper.getMaxMagicule(p);
        AvatarRules.Price price = switch (mode) {
            case GodOfAvatarsSkill.LEGION -> AvatarRules.LEGION;
            case GodOfAvatarsSkill.BARRAGE -> AvatarRules.BARRAGE;
            case GodOfAvatarsSkill.SWAP -> AvatarRules.BODY_SWAP;
            case GodOfAvatarsSkill.TWO_FACES -> AvatarRules.TWO_FACES;
            default -> AvatarRules.CONVERGE_X;
        };
        boolean done = switch (mode) {
            case GodOfAvatarsSkill.LEGION -> legion(p, instance, o, () -> pay.test(price.of(max)));
            case GodOfAvatarsSkill.BARRAGE -> barrage(p, o, () -> pay.test(price.of(max)));
            case GodOfAvatarsSkill.SWAP -> swap(p, instance, chosen(o), () -> pay.test(price.of(max)));
            case GodOfAvatarsSkill.TWO_FACES -> twoFaces(p, o, chosen(o), () -> pay.test(price.of(max)));
            default -> converge(p, instance, o, chosen(o), () -> pay.test(price.of(max)));
        };
        if (done) {
            cooldown.accept(price.waitSeconds());
            grow.run();
        }
    }

    private static AvatarRoster.Individual chosen(AvatarRoster.Owner o) {
        var i = o.selected == null ? null : o.avatars.get(o.selected);
        return i != null ? i : o.avatars.values().stream().findFirst().orElse(null);
    }

    private static boolean able(AvatarRoster.Individual i) {
        return i != null && !i.lost() && i.pendingUntil <= 0 && !i.possessed && !i.mind.hunting;
    }

    private static ServerLevel level(MinecraftServer server, String dimension) {
        return dimension.isEmpty() ? null : server.getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(dimension)));
    }

    // ------------------------------------------------------------------ Legion
    static boolean legion(ServerPlayer p, ManasSkillInstance instance, AvatarRoster.Owner o, java.util.function.BooleanSupplier pay) {
        if (LEGIONS.containsKey(p.getUUID())) { AvatarPathService.say(p, "legion_here", "Your legion already stands with you."); return false; }
        List<AvatarRoster.Individual> all = o.avatars.values().stream().filter(AvatarGod::able).toList();
        if (all.isEmpty()) { AvatarPathService.say(p, "none", "You have no avatar yet."); return false; }
        Vec3 at = AvatarPathService.spot(p);
        if (at == null) { AvatarPathService.say(p, "no_room", "There is no room beside you."); return false; }
        if (!pay.getAsBoolean()) return false;
        AvatarFocus.end(p.server, p.getUUID(), null);
        List<Back> backs = new ArrayList<>();
        List<CloneEntity> stood = new ArrayList<>();
        Vec3 ahead = Vec3.directionFromRotation(0, p.getYRot());
        for (AvatarRoster.Individual i : all) {
            CloneEntity live = AvatarPathService.body(p.server, p.getUUID(), i);
            if (live != null) AvatarPathService.snapshot(live, i);
            backs.add(new Back(i.id, i.out, i.dimension, i.pos));
            if (i.out) AvatarPathService.dismiss(p.server, p.getUUID(), i);
            int n = backs.size() - 1;                                       // the first five in an arc before you, where you see them come
            Vec3 way = ahead.yRot(new float[]{0, 0.55f, -0.55f, 1, -1}[n % 5]), own = n < 5 ? AvatarPathService.stand(p, p.serverLevel(), p.position(), way, n < 3 ? 5 : 6) : null;
            if (own == null) own = AvatarPathService.spot(p, n);
            AvatarPathService.deploy(p, instance, i, own == null ? at : own);
            CloneEntity here = AvatarPathService.body(p.server, p.getUUID(), i);
            if (here != null) { AvatarPathService.face(here, here.position().subtract(ahead)); stood.add(here); }
        }
        LEGIONS.put(p.getUUID(), new Legion(System.currentTimeMillis() + LEGION_SECONDS * 1000L, backs));
        homes(p.server, backs);
        AvatarShow.legion(p, stood);
        AvatarPathService.say(p, "legion", "Your legion stands with you for %s seconds.", LEGION_SECONDS);
        return true;
    }

    /** The places they came from stay loaded while the legion stands, so they can go back: at most 12 small areas for 20 s. */
    private static void homes(MinecraftServer server, List<Back> backs) {
        for (Back back : backs) {
            ServerLevel home = back.wasOut ? level(server, back.dimension) : null;
            if (home != null) AvatarLanding.hold(home, BlockPos.of(back.pos), back.id);
        }
    }

    /** Everyone goes back where it was; where that place is not loaded any more, it stays stored. */
    static void endLegion(ServerPlayer p) {
        Legion legion = LEGIONS.remove(p.getUUID());
        if (legion == null) return;
        var held = AvatarPathService.held(p);
        AvatarRoster roster = AvatarRoster.get(p.server);
        for (Back back : legion.backs) {
            AvatarRoster.Individual i = roster.find(p.getUUID(), back.id);
            if (i == null || !i.out || i.possessed) continue;
            AvatarPathService.dismiss(p.server, p.getUUID(), i);
            ServerLevel home = level(p.server, back.dimension);
            BlockPos pos = BlockPos.of(back.pos);
            if (back.wasOut && held.isPresent() && home != null && home.isLoaded(pos)) AvatarPathService.deploy(p, held.get(), i, home, Vec3.atBottomCenterOf(pos));
        }
    }

    // ------------------------------------------------------------------ Barrage
    static boolean barrage(ServerPlayer p, AvatarRoster.Owner o, java.util.function.BooleanSupplier pay) {
        Vec3 eye = p.getEyePosition(), to = eye.add(p.getLookAngle().scale(32));
        var hit = ProjectileUtil.getEntityHitResult(p.level(), p, eye, to, new AABB(eye, to).inflate(1), e -> e instanceof LivingEntity l && l.isAlive() && AvatarCombat.mayHurt(p.server, p.getUUID(), l));
        if (hit == null) { AvatarPathService.say(p, "no_target", "Look at your target."); return false; }
        List<Map.Entry<CloneEntity, AvatarRoster.Individual>> near = new ArrayList<>();
        for (AvatarRoster.Individual i : o.avatars.values()) {
            CloneEntity c = able(i) ? AvatarPathService.body(p.server, p.getUUID(), i) : null;
            if (c != null && c.level() == p.level() && c.distanceToSqr(p) <= 1024) near.add(Map.entry(c, i));
        }
        if (near.isEmpty()) { AvatarPathService.say(p, "need_near", "No avatar is near you."); return false; }
        if (!pay.getAsBoolean()) return false;
        LivingEntity t = (LivingEntity) hit.getEntity();
        for (var e : near) {
            AvatarCombat.strike(e.getKey(), e.getValue(), t);
            t.invulnerableTime = 0;                                    // they strike together: without this only the first one counts
        }
        return true;
    }

    // ------------------------------------------------------------------ Body Swap
    static boolean swap(ServerPlayer p, ManasSkillInstance instance, AvatarRoster.Individual i, java.util.function.BooleanSupplier pay) {
        if (!able(i) || !i.out) { AvatarPathService.say(p, "swap_out", "Choose an avatar that is out."); return false; }
        CloneEntity c = AvatarPathService.body(p.server, p.getUUID(), i);
        ServerLevel there = c != null ? (ServerLevel) c.level() : level(p.server, i.dimension);
        if (there == null || !pay.getAsBoolean()) return false;
        Vec3 spot = c != null ? c.position() : Vec3.atBottomCenterOf(BlockPos.of(i.pos));
        ServerLevel here = p.serverLevel();
        Vec3 mine = p.position();
        AvatarFocus.end(p.server, p.getUUID(), null);
        AvatarPathService.dismiss(p.server, p.getUUID(), i);
        if (!AvatarPathService.deploy(p, instance, i, here, mine)) return false;
        p.stopRiding();
        AvatarPossession.moving = true;                                 // nobody follows through this door: they would undo the trade
        try { p.teleportTo(there, spot.x, spot.y, spot.z, p.getYRot(), p.getXRot()); } finally { AvatarPossession.moving = false; }
        CloneEntity traded = AvatarPathService.body(p.server, p.getUUID(), i);
        if (traded != null) AvatarShow.swap(p, traded);
        AvatarPathService.say(p, "swapped", "You and %s have traded places.", i.name);
        return true;
    }

    // ------------------------------------------------------------------ Power Lending
    /** {@code to} borrows {@code from}'s race power for three minutes. Both must be out. */
    static void lend(ServerPlayer p, ManasSkillInstance instance, AvatarRoster.Individual to, AvatarRoster.Individual from) {
        if (!AvatarPathService.owner(p).god || !able(from) || from == to) return;
        CloneEntity a = AvatarPathService.body(p.server, p.getUUID(), to), b = AvatarPathService.body(p.server, p.getUUID(), from);
        if (a == null || b == null) { AvatarPathService.say(p, "lend_out", "Both avatars must be out."); return; }
        CompoundTag data = a.getPersistentData();
        long now = System.currentTimeMillis();
        if (data.getLong(LENT_UNTIL) > now) { AvatarPathService.say(p, "lend_busy", "%s already holds a lent power.", to.name); return; }
        if (!com.newuniverse.nusmp.skill.CreatorOfAvatarsSkill.spend(instance, p, AvatarRules.POWER_LEND.of(EnergyHelper.getMaxMagicule(p)))) return;
        ListTag lent = new ListTag();
        AvatarGrowth.gained(a, () -> {
            for (var s : SkillAPI.getSkillsFrom(b).getLearnedSkills())
                if (s.getSkill() instanceof Skill t && t.getType() == Skill.SkillType.INTRINSIC) AvatarGrowth.learn(a, s.getSkillId().toString());
        }).forEach(id -> lent.add(StringTag.valueOf(id)));
        data.put(LENT, lent);
        data.putString(LENT_FAMILY, from.family);
        data.putLong(LENT_UNTIL, now + AvatarRules.LEND_SECONDS * 1000L);
        AvatarPathService.snapshot(a, to);
        AvatarPathService.say(p, "lent", "%s wields %s's power for %s seconds.", to.name, from.name, AvatarRules.LEND_SECONDS);
    }

    /** The family whose signature strike a body uses now. */
    static AvatarRules.Family family(CloneEntity c, AvatarRoster.Individual i) {
        CompoundTag data = c.getPersistentData();
        return AvatarRaces.family(data.getLong(LENT_UNTIL) > System.currentTimeMillis() ? data.getString(LENT_FAMILY) : i.family);
    }

    /** Takes a run-out lent power back (the body's 5 s look at itself). */
    static void expire(CloneEntity c) {
        CompoundTag data = c.getPersistentData();
        if (!data.contains(LENT_UNTIL) || data.getLong(LENT_UNTIL) > System.currentTimeMillis()) return;
        ListTag lent = data.getList(LENT, Tag.TAG_STRING);
        for (int n = 0; n < lent.size(); n++) AvatarGrowth.forgetSkill(c, lent.getString(n));
        data.remove(LENT);
        data.remove(LENT_UNTIL);
        data.remove(LENT_FAMILY);
    }

    // ------------------------------------------------------------------ Two Faces
    static boolean twoFaces(ServerPlayer p, AvatarRoster.Owner o, AvatarRoster.Individual first, java.util.function.BooleanSupplier pay) {
        CloneEntity hero = able(first) ? AvatarPathService.body(p.server, p.getUUID(), first) : null, demon = null;
        for (AvatarRoster.Individual i : o.avatars.values()) {
            CloneEntity c = i != first && able(i) ? AvatarPathService.body(p.server, p.getUUID(), i) : null;
            if (c != null && c.level() == p.level() && c.distanceToSqr(p) <= 256) { demon = c; break; }
        }
        if (hero == null || demon == null || hero.level() != p.level() || hero.distanceToSqr(p) > 256) { AvatarPathService.say(p, "two_near", "The chosen avatar and one more must be within 16 blocks."); return false; }
        if (!pay.getAsBoolean()) return false;
        FACES.put(p.getUUID(), new Faces(hero.getUUID(), demon.getUUID(), System.currentTimeMillis() + FACES_SECONDS * 1000L));
        AvatarPathService.say(p, "two_faces", "%s is the Hero, %s the Demon King.", hero.getName(), demon.getName());
        return true;
    }

    /** Hero takes 30 % less, Demon King hits 30 % harder. */
    static float facing(LivingEntity attacker, LivingEntity target, float amount) {
        for (Faces f : FACES.values()) {
            if (target.getUUID().equals(f.hero)) amount *= 0.7f;
            if (attacker != null && attacker.getUUID().equals(f.demon)) amount *= 1.3f;
        }
        return amount;
    }

    private static void draw(ServerPlayer p, Faces f) {
        if (!(p.serverLevel().getEntity(f.hero) instanceof CloneEntity hero) || !hero.isAlive()) return;
        for (Mob m : p.serverLevel().getEntitiesOfClass(Mob.class, hero.getBoundingBox().inflate(16), m -> m instanceof Enemy && m.getTarget() != null && m.getTarget() != hero)) {
            LivingEntity t = m.getTarget();
            if (t == p || AvatarPathService.isAvatar(t)) m.setTarget(hero);
        }
    }

    // ------------------------------------------------------------------ Convergence
    static boolean converge(ServerPlayer p, ManasSkillInstance instance, AvatarRoster.Owner o, AvatarRoster.Individual to, java.util.function.BooleanSupplier pay) {
        if (!AvatarPathConfig.novel()) { AvatarPathService.say(p, "novel_off", "Convergence is switched off on this server."); return false; }
        CloneEntity c = able(to) ? AvatarPathService.body(p.server, p.getUUID(), to) : null;
        if (c == null) { AvatarPathService.say(p, "need_out", "%s must be out beside you.", to == null ? "-" : to.name); return false; }
        if (!pay.getAsBoolean()) return false;
        ServerLevel there = (ServerLevel) c.level();
        Vec3 at = c.position();
        List<AvatarRoster.Individual> coming = o.avatars.values().stream().filter(i -> i != to && i.out && able(i)).toList();
        List<CloneEntity> ring = new ArrayList<>();
        for (AvatarRoster.Individual i : coming) {
            AvatarPathService.dismiss(p.server, p.getUUID(), i);
            Vec3 own = AvatarPathService.stand(p, there, at, new Vec3(0, 0, 1).yRot((float) (Math.PI * 2 * ring.size() / coming.size() + 0.63)), 3.5);      // round it, not all in one block
            AvatarPathService.deploy(p, instance, i, there, own == null ? at : own);
            CloneEntity here = AvatarPathService.body(p.server, p.getUUID(), i);
            if (here != null) { AvatarPathService.face(here, at); ring.add(here); }
        }
        AvatarShow.converge(c, ring);
        AvatarPathService.say(p, "converged", "Your avatars gather at %s.", to.name);
        return true;
    }

    // ------------------------------------------------------------------ once a second
    static void second(MinecraftServer server) {
        long now = System.currentTimeMillis();
        for (var e : new ArrayList<>(LEGIONS.entrySet())) {
            ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
            if (p == null) continue;
            if (now >= e.getValue().until) endLegion(p);
            else if (server.getTickCount() % 100 == 0) homes(server, e.getValue().backs);
        }
        for (var e : new ArrayList<>(FACES.entrySet())) {
            ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
            if (p == null || now >= e.getValue().until) FACES.remove(e.getKey());
            else draw(p, e.getValue());
        }
        for (var e : new ArrayList<>(CUT.entrySet())) {
            if (now < e.getValue()) continue;
            CUT.remove(e.getKey());
            for (ServerLevel level : server.getAllLevels())
                if (level.getEntity(e.getKey()) instanceof CloneEntity c && AvatarPathService.isAvatar(c)) {
                    var t = c.getPersistentData().getCompound(AvatarPathService.TAG);
                    var i = AvatarRoster.get(server).find(t.getUUID("owner"), t.getUUID("id"));
                    if (i != null) AvatarPathService.applyOrder(c, i);
                }
        }
    }

    static void forget(MinecraftServer server, UUID owner) {
        LEGIONS.remove(owner);
        FACES.remove(owner);
    }

    // ------------------------------------------------------------------ Mind Fortress
    /** Is this a God, or a God's avatar? */
    private static boolean fortified(LivingEntity e) {
        if (e.getServer() == null) return false;
        if (e instanceof ServerPlayer p) return god(p.server, p.getUUID());
        return AvatarPathService.isAvatar(e) && god(e.getServer(), e.getPersistentData().getCompound(AvatarPathService.TAG).getUUID("owner"));
    }

    /** An avatar under attack is cut from the link for 30 s: it stops, and takes its order up again afterwards. */
    private static void cut(LivingEntity e) {
        if (!(e instanceof CloneEntity c) || CUT.containsKey(c.getUUID())) return;
        CUT.put(c.getUUID(), System.currentTimeMillis() + 30_000);
        AvatarFocus.leaving(c.getServer(), c);
        c.setTarget(null);
        SubordinateHelper.setPassive(c);
    }

    static void register() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener((MobEffectEvent.Applicable e) -> {
            var id = e.getEffectInstance().getEffect().unwrapKey().map(ResourceKey::location).orElse(null);
            if (id == null || !id.getNamespace().equals("tensura") || !MIND.contains(id.getPath()) || !fortified(e.getEntity())) return;
            e.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            cut(e.getEntity());
        });
        bus.addListener((LivingIncomingDamageEvent e) -> {
            if (e.getSource().is(SPIRITUAL) && fortified(e.getEntity())) {
                e.setCanceled(true);
                cut(e.getEntity());
                return;
            }
            if (!FACES.isEmpty() && !e.getEntity().level().isClientSide())
                e.setAmount(facing(e.getSource().getEntity() instanceof LivingEntity l ? l : null, e.getEntity(), e.getAmount()));
        });
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p)) return;
            endLegion(p);
            FACES.remove(p.getUUID());
        });
        bus.addListener((ServerStoppingEvent e) -> {
            LEGIONS.clear();
            FACES.clear();
            CUT.clear();
        });
    }
}
