package com.newuniverse.nusmp.skill.avatarpath;

import com.newuniverse.nusmp.avatar.cast.SkillRoles;
import com.newuniverse.nusmp.book.SpellRuntime;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.storage.TensuraStorages;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ProjectileWeaponItem;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/**
 * The battlewills and the summon of an avatar. Which ones depends on its class, its race, its weapon and itself (always the same for the same avatar), and it learns more as it evolves.
 * A summon is Tensura's own magic circle: one creature at a time, at most one call every two minutes, and it goes again when Tensura's time for it runs out.
 */
final class AvatarArts {
    private AvatarArts() {}

    static final int SUMMON_EVERY = 2400, SUMMON_HOLD = 140;
    static final List<String> BLADE = List.of("aura_slash", "heavy_slash", "ogre_sword_guillotine", "ogre_sword_cannon", "earthshatter_kick"),
            FIST = List.of("roaring_lion_punch", "earthshatter_kick", "magic_bullet", "ogre_flame"),
            FAR = List.of("magic_bullet", "ogre_flame", "maximum_magic_bullet", "aura_slash"),
            RAISE = List.of("battlewill", "aura_shield", "diamond_path", "aura_sword");
    private static final Set<ResourceLocation> BROKEN = new HashSet<>();

    static SkillRoles.Role role(String id) {
        return id.startsWith("tensura:") && RAISE.contains(id.substring(8)) ? SkillRoles.Role.BUFF : SkillRoles.role(id);
    }

    /** What it knows at this stage: two arts of its fighting style and one to raise before a fight, one more of each kind every second stage. */
    static List<String> pick(UUID who, String outfit, String weapon, int stage) {
        String w = weapon.toLowerCase(Locale.ROOT), o = outfit.toLowerCase(Locale.ROOT);
        boolean far = w.contains("bow") || w.contains("staff") || w.contains("wand");
        List<String> style = new ArrayList<>(o.equals("monk") ? FIST : far ? FAR : BLADE), raise = new ArrayList<>(RAISE);
        Random r = new Random(who.getLeastSignificantBits());
        java.util.Collections.shuffle(style, r);
        java.util.Collections.shuffle(raise, r);
        int more = Math.max(0, stage - 1) / 2;
        List<String> out = new ArrayList<>(style.subList(0, Math.min(style.size(), 2 + more)));
        out.addAll(raise.subList(0, Math.min(raise.size(), 1 + more)));
        return out;
    }

    /** The creature it can call, or "" for the many who cannot. */
    static String summon(UUID who, String family, String outfit, int stage) {
        String o = outfit.toLowerCase(Locale.ROOT);
        Random r = new Random(who.getMostSignificantBits());
        boolean mage = o.contains("sorcerer") || o.contains("wizard") || o.contains("mage"), dark = o.equals("warlock") || o.equals("necromancer") || family.equals("DAEMON") || family.equals("VAMPIRE");
        if (!(mage || dark || o.equals("druid") || r.nextInt(100) < 25)) return "";
        if (dark) return stage >= 3 ? "summon_daemon" : "summon_hound_dog";
        if (mage || family.equals("ELF")) return stage >= 4 ? "summon_greater_elemental" : "summon_medium_elemental";
        if (family.equals("LIZARDMAN") && stage >= 3) return "summon_basilisk";
        return "summon_hound_dog";
    }

    static void learn(CloneEntity c, AvatarRoster.Individual i) {
        if (!AvatarPathConfig.arts()) return;
        String outfit = AvatarLooks.OUTFITS[Math.floorMod(i.style.outfit(), AvatarLooks.OUTFITS.length)], weapon = AvatarLooks.WEAPONS[AvatarLooks.weaponType(i.weapon)];
        if (c.getMainHandItem().getItem() instanceof ProjectileWeaponItem) weapon = "Bow";
        int stage = AvatarRules.stage(i.evolutions);
        for (String id : pick(i.id, outfit, weapon, stage)) AvatarGrowth.learn(c, "tensura:" + id);
        String call = summon(i.id, AvatarRaces.family(i.family).name(), outfit, stage);
        if (!call.isEmpty()) AvatarGrowth.learn(c, "tensura:" + call);
    }

    /** The avatar whose summoned creature this is, or null. */
    static CloneEntity caller(Entity e) {
        if (!(e instanceof Mob mob) || !(mob.level() instanceof ServerLevel level) || AvatarPathService.isAvatar(e)) return null;
        UUID by = TensuraStorages.getExistenceFrom(mob).getSummoner();
        return by != null && level.getEntity(by) instanceof CloneEntity c && AvatarPathService.isAvatar(c) ? c : null;
    }

    /** Begins the call. False when it knows none, it is not ready, or one of its creatures still fights: that one is sent at the target instead. */
    static boolean call(CloneEntity c, LivingEntity target) {
        if (!AvatarPathConfig.arts() || !(c.level() instanceof ServerLevel level) || !c.onGround()) return false;
        var skills = SkillAPI.getSkillsFrom(c);
        var known = skills.getLearnedSkills().stream().filter(s -> s.getSkillId().getPath().startsWith("summon_") && !BROKEN.contains(s.getSkillId())).findFirst().orElse(null);
        if (known == null || known.onCoolDown(0)) return false;
        for (Mob m : level.getEntitiesOfClass(Mob.class, c.getBoundingBox().inflate(32), m -> caller(m) == c)) { m.setTarget(target); return false; }
        ResourceLocation id = known.getSkillId();
        c.setXRot(50);                                                              // the circle is drawn where it looks: on the ground before it
        if (!run(id, () -> known.onPressed(c, 0, 0))) return false;
        int[] held = {0};
        boolean[] over = {false};
        SpellRuntime.zone(level, SUMMON_HOLD, 1, age -> {
            if (over[0] || !c.isAlive() || BROKEN.contains(id)) return;
            c.getNavigation().stop();
            int at = held[0]++;
            run(id, () -> over[0] = !known.onHeld(c, at, 0));
        });
        SpellRuntime.later(level, SUMMON_HOLD + 1, () -> {
            run(id, () -> known.onRelease(c, held[0], 0, 0));
            if (c.isAlive()) skills.markDirty();
        });
        return true;
    }

    private static boolean run(ResourceLocation id, Runnable what) {
        try { what.run(); return true; } catch (RuntimeException | LinkageError e) {
            if (BROKEN.add(id)) org.slf4j.LoggerFactory.getLogger(AvatarArts.class).warn("Avatars cannot cast {}", id, e);
            return false;
        }
    }
}
