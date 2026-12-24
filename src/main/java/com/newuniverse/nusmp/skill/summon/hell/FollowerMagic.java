package com.newuniverse.nusmp.skill.summon.hell;

import com.google.gson.JsonObject;
import io.github.manasmods.manascore.skill.api.*;
import io.github.manasmods.tensura.ability.magic.Magic;
import io.github.manasmods.tensura.registry.effect.TensuraMobEffects;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.EnergyHelper;
import java.util.*;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Lets a follower use a REAL Tensura skill: press, hold, release, like a player's key. Table: data/anime_multiverse/summoner/follower_magic.json. SERVER ONLY, main thread. */
public final class FollowerMagic {
    private FollowerMagic() {}
    private static final Logger LOG = LoggerFactory.getLogger("Summoner magic");
    /** One move. skills = tried from left to right: a TR Nightmare skill first, Tensura's own as the safe choice. power = times the normal hit. */
    public record Move(List<ResourceLocation> skills, int mode, int hold, double power) {}
    private record Cast(ManasSkillInstance inst, Move move, int ticks, int[] at, UUID target) {}
    private static final Map<LivingEntity, Cast> CASTS = new WeakHashMap<>();
    private static final Set<ResourceLocation> BROKEN = new HashSet<>();
    private static Map<String, Move> table = Map.of();
    /** The move a follower used last and the game time until which its late hits (shots that fly on) still belong to it. */
    private record Recent(Move move, long until) {}
    private static final Map<LivingEntity, Recent> RECENT = new WeakHashMap<>();

    /** Called by the data loader (and by /reload). Wrong rows are left out, with one line in the log. */
    public static void load(JsonObject all) {
        Map<String, Move> m = new HashMap<>();
        for (String id : all.keySet()) for (String slot : List.of("special", "awakened")) try {
            JsonObject o = all.getAsJsonObject(id).getAsJsonObject(slot); if (o == null) continue; List<ResourceLocation> l = new ArrayList<>(); o.getAsJsonArray("skills").forEach(s -> { ResourceLocation r = ResourceLocation.parse(s.getAsString()); if (com.newuniverse.nusmp.NUConfig.summonerTrnightmareSkills() || !"trnightmare".equals(r.getNamespace())) l.add(r); });
            m.put(id + "/" + slot, new Move(List.copyOf(l), o.has("mode") ? o.get("mode").getAsInt() : 0, Math.clamp(o.has("hold") ? o.get("hold").getAsInt() : 0, 0, 200), Math.clamp(o.get("power").getAsDouble(), 0, 20)));
        } catch (RuntimeException e) { LOG.warn("follower_magic.json: {} {} is wrong: {}", id, slot, e.getMessage()); }
        table = Map.copyOf(m); BROKEN.clear();
    }
    /** True while the follower is casting a Tensura skill. */
    public static boolean casting(LivingEntity who) { return CASTS.containsKey(who); }

    /** The move whose hits count now: the one being cast, or the last one for five seconds after it ended. Null = none. */
    public static Move active(LivingEntity who) {
        Cast c = CASTS.get(who);
        if (c != null) return c.move;
        Recent r = RECENT.get(who);
        return r != null && who.level().getGameTime() <= r.until ? r.move : null;
    }

    public static Move move(String follower, boolean awakened) { return table.get(follower + (awakened ? "/awakened" : "/special")); }

    /** The follower's own EP: a share of its owner's, so Tensura treats it like a real creature. Call when it appears and when the owner's EP changes. It gives no EP when it dies. */
    public static void energy(LivingEntity follower, LivingEntity owner, double share) {
        double f = Math.clamp(share, 0, 1); EnergyHelper.setMaxMagicule(follower, Math.max(100, EnergyHelper.getBaseMaxMagicule(owner) * f)); EnergyHelper.setMaxAura(follower, Math.max(100, EnergyHelper.getBaseMaxAura(owner) * f));
        IExistence e = TensuraStorages.getExistenceFrom(follower); e.setMagicule(EnergyHelper.getMaxMagicule(follower)); e.setAura(EnergyHelper.getMaxAura(follower)); e.setSpawnType(MobSpawnType.MOB_SUMMONED); e.setPermanentOwner(owner.getUUID());
        // never setSkippingEPDrop(true) here: Tensura reads it as "not set up yet", resets the maximum on the next chunk load and leaves the aura far above it = Insanity ("crazed"). The no_max_ep_plunder tag keeps kills worth 0 EP.
    }

    /** Aura or magicule above its maximum makes Tensura hurt the creature for ever (Insanity, magicule poison): bring both back under it. For followers saved by 7.31.0 and older. */
    public static void calm(LivingEntity follower) {
        IExistence e = TensuraStorages.getExistenceFrom(follower); double aura = EnergyHelper.getMaxAura(follower), magicule = EnergyHelper.getMaxMagicule(follower);
        if (e.getAura() <= aura && e.getMagicule() <= magicule) return;
        e.setAura(Math.min(e.getAura(), aura)); e.setMagicule(Math.min(e.getMagicule(), magicule)); e.markDirty();
        follower.removeEffect(TensuraMobEffects.getReference(TensuraMobEffects.INSANITY)); follower.removeEffect(TensuraMobEffects.getReference(TensuraMobEffects.MAGICULE_POISON));
    }

    /** Starts the move. false = no skill of the row exists or works: use the mod's own version of the move. */
    public static boolean begin(LivingEntity who, LivingEntity target, Move move) {
        if (move == null || CASTS.containsKey(who)) return false;
        for (ResourceLocation id : move.skills()) {
            if (BROKEN.contains(id) || !SkillAPI.getSkillRegistry().contains(id)) continue;      // also the check for TR Nightmare: without that mod the id is not there
            ManasSkillInstance i = SkillAPI.getSkillRegistry().get(id).createDefaultInstance(); i.setMastery(i.getMaxMastery());
            int ticks = Math.max(move.hold(), i.getSkill() instanceof Magic m ? m.getCastingTime(i, who) + 1 : 0); Cast c = new Cast(i, move, Math.min(200, ticks), new int[1], target == null ? null : target.getUUID());
            if (!safely(id, () -> { aim(who, target); i.onPressed(who, 0, move.mode()); })) continue;
            CASTS.put(who, c); return true;
        }
        return false;
    }
    /** From the follower's tick. true while it is casting: it stands still and plays its "ability" animation. */
    public static boolean tick(LivingEntity who, LivingEntity target) {
        Cast c = CASTS.get(who); if (c == null) return false; ResourceLocation id = c.inst.getSkillId();
        if (!who.isAlive() || who.isRemoved()) { stop(who); return false; }
        if (target != null && target.getUUID().equals(c.target)) aim(who, target);
        int t = ++c.at[0]; boolean[] more = {false}; if (t <= c.ticks && !safely(id, () -> more[0] = c.inst.onHeld(who, t, c.move.mode()))) { CASTS.remove(who); return false; }
        if (t < c.ticks && (more[0] || c.inst.getSkill() instanceof Magic)) return true;
        stop(who); return false;
    }
    /** Ends the move, also when the follower is called back. The entry stays during the release, so the hit still finds its power. */
    public static void stop(LivingEntity who) { Cast c = CASTS.get(who); if (c == null) return; RECENT.put(who, new Recent(c.move, who.level().getGameTime() + 100L)); safely(c.inst.getSkillId(), () -> c.inst.onRelease(who, c.at[0], 0, c.move.mode())); safely(c.inst.getSkillId(), () -> c.inst.removeAttributeModifiers(who, c.move.mode())); CASTS.remove(who); }
    /** Shots fly on after the cast: keep this number on the follower for 5 s and use it for its Tensura hits. 0 = not casting. */
    public static double power(LivingEntity who) { Cast c = CASTS.get(who); return c == null ? 0 : c.move.power(); }

    private static void aim(LivingEntity who, LivingEntity target) { if (target != null) { who.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition()); who.setYHeadRot(who.getYRot()); } }
    /** A skill of another mod may expect a player. Then it is switched off until the next /reload instead of stopping the server. */
    private static boolean safely(ResourceLocation id, Runnable r) { try { r.run(); return true; } catch (RuntimeException | LinkageError e) { if (BROKEN.add(id)) LOG.warn("{} does not work for a follower, the own move is used", id, e); return false; } }
}
