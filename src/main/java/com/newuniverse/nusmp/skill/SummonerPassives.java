package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.rules.SummonSpecies;
import com.newuniverse.nusmp.skill.rules.SummonerPassiveRules;
import com.newuniverse.nusmp.skill.rules.SummonerPassiveRules.P;
import com.newuniverse.nusmp.skill.rules.SummonerRules;
import com.newuniverse.nusmp.skill.summon.SummonBeast;
import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireCatalog;
import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireView;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Why: the 14 passives of the Summoner (pack file 4, {@link SummonerPassiveRules}). Open Book (the cards' blessings are a passive with a switch), Quiet Hands (followers bring items and experience within 8 blocks),
 * Spare Page (a fallen card comes back after 30 s; without it a fallen card is lost, setting summonerCardLoss), Many Eyes (foes a follower sees are outlined for 48 blocks), Shared Burden (25 % of a blow goes to
 * the Stone followers), Marching Order (+4 % damage per type in the field), Type Harmony (two types that make a third and stand within 10 blocks strike together, 8x, every 20 s), Veteran Cards (a star per 100 kills,
 * +5 % each, shown as stars in the follower's name), Last Word (a falling follower uses its special once more), Chain of Command (a General becomes King for 60 s when the King falls), Echo of the Master
 * (the 3 nearest followers repeat your other skill as a 1.5x hit, once a second; the mod has no element of damage, so the hit is plain), Borrowed Wings (flight with a Bird or Dragon in the field, safe landing),
 * Unbroken Line (8 followers: no knock-back, no freezing; the mod has no sleep effect to clear) and First Summoner (once a minute under 30 % health: blessings twice for 10 s). The switches are bits in the player's data;
 * what is open and on is worked out once a second and kept in the player's data, so a hit reads one int.
 * Cost (rule 11): once a second per Summoner player one follower list and a few reads; Quiet Hands at most 4 queries a second; Harmony one pair search of at most 16 followers every 20 s; events read one int.
 */
public final class SummonerPassives {
    private SummonerPassives() {}

    static final String K_MASTER_OFF = "nusmp_passives_master_off", K_SETTLED = "nusmp_passives_settled", K_OFF = "nusmp_passives_off", K_MASK = "nusmp_passives_open", K_MARCH = "nusmp_march", K_BACK = "nusmp_cardback", K_KILLS = "nusmp_cardkills", K_WINGS = "nusmp_wings", K_WINGS_UNTIL = "nusmp_wings_until",
            K_FIRST_UNTIL = "nusmp_first_until", K_FIRST_READY = "nusmp_first_ready", K_ECHO_AT = "nusmp_echo_at", K_HARMONY_AT = "nusmp_harmony_at", K_KING_UNTIL = "nusmp_king_until", K_EYES = "nusmp_eyes_i";
    private static final ResourceLocation UNBROKEN = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "summoner_unbroken_line");

    // ---------------------------------------------------------------- state
    /** True when the passive is open for this player and switched on (read from the once-a-second cache). */
    static boolean has(ServerPlayer p, P pass) { return (p.getPersistentData().getInt(K_MASK) & (1 << pass.ordinal())) != 0; }

    static int offMask(ServerPlayer p) { return p.getPersistentData().getInt(K_OFF); }

    /** Works out which passives are open and on. */
    private static int compute(ServerPlayer p) {
        ManasSkillInstance inst = SummonerSkill.holder(p);
        if (inst == null || !(inst.getSkill() instanceof NUSkill n)) return 0;
        if (p.getPersistentData().getBoolean(K_MASTER_OFF)) return 0;      // the skill's own toggle in the Tensura menu is OFF: every passive is off
        boolean ult = n.tier(inst, p).ultimate();
        double mf = NUSkill.masteryFrac(inst);
        boolean mastered = inst.isMastered(p);
        int off = offMask(p), m = 0;
        for (P pass : P.values()) if (SummonerPassiveRules.open(pass, ult, mf, mastered) && SummonerPassiveRules.on(off, pass)) m |= 1 << pass.ordinal();
        if (MirenTrials.chainEarly(p) && SummonerPassiveRules.on(off, P.CHAIN)) m |= 1 << P.CHAIN.ordinal();   // Miren's trial 2: passive 10 opens early
        return m;
    }

    /** Works the open passives out again now (after a trial of Miren's opened one early). */
    static void refresh(ServerPlayer p) { p.getPersistentData().putInt(K_MASK, compute(p)); }

    /** Open (whatever the switch): for the Power page. */
    static boolean isOpen(ServerPlayer p, ManasSkillInstance inst, NUSkill n, P pass) {
        return SummonerPassiveRules.open(pass, n.tier(inst, p).ultimate(), NUSkill.masteryFrac(inst), inst.isMastered(p)) || (pass == P.CHAIN && MirenTrials.chainEarly(p));
    }

    /** The skill's toggle button in the Tensura menu: ON = every passive that is open (and not switched off on the Passive page) runs; OFF = none. */
    static void setMaster(ServerPlayer p, boolean on) {
        p.getPersistentData().putBoolean(K_MASTER_OFF, !on);
        p.getPersistentData().putBoolean(K_SETTLED, true);
        p.getPersistentData().putInt(K_MASK, compute(p));
        SummonerBlessings.refresh(p);
        p.displayClientMessage(net.minecraft.network.chat.Component.literal("Summoner passives " + (on ? "on" : "off")).withStyle(on ? net.minecraft.ChatFormatting.GOLD : net.minecraft.ChatFormatting.GRAY), true);
    }

    static void setSwitch(ServerPlayer p, P pass, boolean on) {
        p.getPersistentData().putInt(K_OFF, SummonerPassiveRules.toggled(offMask(p), pass, on));
        p.getPersistentData().putInt(K_MASK, compute(p));
        SummonerBlessings.refresh(p);
    }

    private static int type(Mob m) {
        if (!(m instanceof SummonBeast b)) return -1;
        int i = GrimoireCatalog.index(b.species().id);
        return i < 0 ? -1 : GrimoireCatalog.TYPE[i];
    }

    // ---------------------------------------------------------------- once a second
    static void tick(ServerPlayer p) {
        var d = p.getPersistentData();
        if (!d.getBoolean(K_SETTLED)) {        // a player from before the toggle existed: the skill shows ON (the passives were on), once
            ManasSkillInstance h = SummonerSkill.holder(p);
            if (h != null) { h.setToggled(!d.getBoolean(K_MASTER_OFF)); d.putBoolean(K_SETTLED, true); }
        }
        int mask = compute(p);
        d.putInt(K_MASK, mask);
        if (mask == 0 && d.getInt(K_OFF) == 0 && !d.getBoolean(K_WINGS) && d.getLong(K_FIRST_UNTIL) == 0) { releaseAll(p); return; }
        long now = p.level().getGameTime();
        List<Mob> field = Summons.owned(p);
        // Marching Order: distinct types in the field
        java.util.BitSet types = new java.util.BitSet();
        for (Mob m : field) { int t = type(m); if (t >= 0) types.set(t); }
        d.putDouble(K_MARCH, has(p, P.MARCHING_ORDER) ? SummonerPassiveRules.marching(types.cardinality()) : 1.0);
        if (has(p, P.QUIET_HANDS)) quietHands(p, field);
        if (has(p, P.MANY_EYES)) manyEyes(p, field);
        if (has(p, P.HARMONY) && now >= d.getLong(K_HARMONY_AT)) { d.putLong(K_HARMONY_AT, now + SummonerPassiveRules.HARMONY_TICKS); harmony(p, field); }
        wings(p, field, types, now);
        unbroken(p, field.size());
        chainExpire(field, now);
        spareReturns(p, now);
        long fu = d.getLong(K_FIRST_UNTIL);
        if (fu > 0 && now >= fu) { d.putLong(K_FIRST_UNTIL, 0L); SummonerBlessings.refresh(p); }   // the doubled blessings end
    }

    private static void releaseAll(ServerPlayer p) {
        AttributeInstance kb = p.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kb != null && kb.getModifier(UNBROKEN) != null) kb.removeModifier(UNBROKEN);
    }

    private static void quietHands(ServerPlayer p, List<Mob> field) {
        int slice = p.getPersistentData().getInt(K_EYES);
        p.getPersistentData().putInt(K_EYES, slice + 1);
        int done = 0;
        for (int i = 0; i < field.size() && done < 4; i++) {            // at most four followers look each second, taking turns
            Mob m = field.get((slice + i) % field.size());
            done++;
            AABB box = m.getBoundingBox().inflate(SummonerPassiveRules.QUIET_RADIUS);
            int n = 0;
            for (ItemEntity it : m.level().getEntitiesOfClass(ItemEntity.class, box, e -> e.isAlive() && e.getAge() > 10)) { if (n++ >= 16) break; it.setPos(p.getX(), p.getY() + 0.3, p.getZ()); }
            n = 0;
            for (ExperienceOrb o : m.level().getEntitiesOfClass(ExperienceOrb.class, box, ExperienceOrb::isAlive)) { if (n++ >= 16) break; o.setPos(p.getX(), p.getY() + 0.3, p.getZ()); }
        }
    }

    private static void manyEyes(ServerPlayer p, List<Mob> field) {
        int n = 0;
        for (Mob m : field) {
            LivingEntity t = m.getTarget();
            if (t == null || !t.isAlive() || t.distanceToSqr(p) > (double) SummonerPassiveRules.EYES_RADIUS * SummonerPassiveRules.EYES_RADIUS || !SkillTargets.isFoe(p, t)) continue;
            t.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, true, false));
            if (++n >= 24) break;
        }
    }

    private static void harmony(ServerPlayer p, List<Mob> field) {
        int sent = 0;
        for (int i = 0; i < field.size() && sent < 1; i++) {
            Mob a = field.get(i);
            int ta = type(a);
            LivingEntity t = a.getTarget();
            if (ta < 0 || t == null || !t.isAlive() || !SkillTargets.isFoe(p, t)) continue;
            for (int j = i + 1; j < field.size(); j++) {
                Mob b = field.get(j);
                int tb = type(b);
                if (tb < 0 || tb == ta || GrimoireView.fuse(ta, tb) < 0 || a.distanceToSqr(b) > SummonerPassiveRules.HARMONY_RANGE * SummonerPassiveRules.HARMONY_RANGE) continue;
                SummonerPower.special(a, p, t, SummonerPassiveRules.HARMONY_HIT);   // one joint attack of 8x, drawn as a line between the two
                SkillFx.beam(p.serverLevel(), a.getEyePosition(), b.getEyePosition(), false);
                SkillFx.beam(p.serverLevel(), b.getEyePosition(), t.getBoundingBox().getCenter(), true);
                sent++;
                break;
            }
        }
    }

    private static void wings(ServerPlayer p, List<Mob> field, java.util.BitSet types, long now) {
        var d = p.getPersistentData();
        boolean want = has(p, P.WINGS) && (types.get(2) || types.get(7)) && !p.isCreative() && !p.isSpectator();
        boolean have = d.getBoolean(K_WINGS);
        if (want && !have) {
            if (!p.getAbilities().mayfly) { p.getAbilities().mayfly = true; p.onUpdateAbilities(); d.putBoolean(K_WINGS, true); }
        } else if (!want && have) {
            d.putBoolean(K_WINGS, false);
            d.putLong(K_WINGS_UNTIL, now + 200L);   // landing stays safe for ten seconds after the wings go
            if (!p.isCreative() && !p.isSpectator()) { p.getAbilities().mayfly = false; p.getAbilities().flying = false; p.onUpdateAbilities(); }
        }
    }

    private static void unbroken(ServerPlayer p, int followers) {
        AttributeInstance kb = p.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kb == null) return;
        boolean on = has(p, P.UNBROKEN) && followers >= SummonerPassiveRules.UNBROKEN_FOLLOWERS;
        AttributeModifier cur = kb.getModifier(UNBROKEN);
        if (on) {
            if (cur == null) kb.addTransientModifier(new AttributeModifier(UNBROKEN, 1.0, AttributeModifier.Operation.ADD_VALUE));
            if (p.getTicksFrozen() > 0) p.setTicksFrozen(0);
        } else if (cur != null) kb.removeModifier(UNBROKEN);
    }

    private static void chainExpire(List<Mob> field, long now) {
        for (Mob m : field) {
            long until = m.getPersistentData().getLong(K_KING_UNTIL);
            if (until > 0 && now >= until) { m.getPersistentData().putLong(K_KING_UNTIL, 0L); Summons.setCommand(m, SummonerRules.CMD_GENERAL); }
        }
    }

    // ---------------------------------------------------------------- the card book side: fallen cards, kills and stars
    private static void spareReturns(ServerPlayer p, long now) {
        var d = p.getPersistentData();
        if (!d.contains(K_BACK, Tag.TAG_LIST)) return;
        ListTag l = d.getList(K_BACK, Tag.TAG_COMPOUND);
        for (int i = l.size() - 1; i >= 0; i--) {
            CompoundTag c = l.getCompound(i);
            if (now >= c.getLong("at") || c.getLong("at") - now > 40_000L) { GrimoireServer.addCard(p, c.getString("id"), 1); l.remove(i); }
        }
    }

    static int kills(ServerPlayer p, String id) { return p.getPersistentData().getCompound(K_KILLS).getInt(id); }

    static int stars(ServerPlayer p, String id) { return has(p, P.VETERANS) ? SummonerPassiveRules.stars(kills(p, id)) : 0; }

    /** Marching Order and the stars of the follower's card, as one damage factor for a hit (read from the cache, no list work). */
    static double damageFactor(ServerPlayer owner, Mob follower) {
        double f = has(owner, P.MARCHING_ORDER) ? owner.getPersistentData().getDouble(K_MARCH) : 1.0;
        if (f <= 0.0) f = 1.0;
        if (has(owner, P.VETERANS) && follower instanceof SummonBeast b) f *= SummonerPassiveRules.starFactor(stars(owner, b.species().id));
        return f;
    }

    /** A kill by a follower: its card gets one more kill (Veteran Cards). */
    static void onKill(ServerPlayer owner, Mob follower) {
        if (!has(owner, P.VETERANS) || !(follower instanceof SummonBeast b) || SummonerPower.isGuest(follower)) return;
        var d = owner.getPersistentData();
        if (!d.contains(K_KILLS, Tag.TAG_COMPOUND)) d.put(K_KILLS, new CompoundTag());
        CompoundTag k = d.getCompound(K_KILLS);
        if (GrimoireCatalog.index(b.species().id) >= 0) k.putInt(b.species().id, Math.min(100_000, k.getInt(b.species().id) + 1));
    }

    /** A follower of a player dies: Last Word, the fallen card (lost, or back after 30 s with Spare Page) and the Chain of Command. */
    public static void onFollowerDeath(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof SummonBeast f) || f.level().isClientSide || f.isPerformer() || !NUConfig.summonerRealFighters()) return;
        ServerPlayer owner = SummonerPower.ownerOf(f);
        if (owner == null || !owner.isAlive()) return;
        long now = f.level().getGameTime();
        if (!SummonerPower.isGuest(f)) SummonerMoveRunner.fallen(owner, f.species());   // Reprint, Angel's Tears and Rebirth bring the last ten back
        if (has(owner, P.LAST_WORD)) SummonerSpecialRunner.lastWord(f);
        if (has(owner, P.CHAIN) && Summons.commandOf(f) == SummonerRules.CMD_KING) {
            for (Mob m : Summons.owned(owner)) {
                if (m != f && m.getPersistentData().getInt(Summons.CARD) == f.getPersistentData().getInt(Summons.CARD) && Summons.commandOf(m) == SummonerRules.CMD_GENERAL) {
                    Summons.setCommand(m, SummonerRules.CMD_KING);
                    m.getPersistentData().putLong(K_KING_UNTIL, now + SummonerPassiveRules.KING_TICKS);
                    SkillFx.ring(owner.serverLevel(), m.position(), 3.0, 0xFFE860);
                    break;
                }
            }
        }
        if (!SummonerPower.isGuest(f) && NUConfig.summonerCardLoss() && GrimoireServer.count(owner, f.species().id) > 0) {
            GrimoireServer.addCard(owner, f.species().id, -1);
            if (has(owner, P.SPARE_PAGE)) {
                var d = owner.getPersistentData();
                if (!d.contains(K_BACK, Tag.TAG_LIST)) d.put(K_BACK, new ListTag());
                ListTag l = d.getList(K_BACK, Tag.TAG_COMPOUND);
                if (l.size() < 64) { CompoundTag c = new CompoundTag(); c.putString("id", f.species().id); c.putLong("at", now + SummonerPassiveRules.SPARE_PAGE_TICKS); l.add(c); }
            }
        }
    }

    // ---------------------------------------------------------------- blows on the player
    public static void onIncomingDamage(LivingIncomingDamageEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.level().isClientSide || !NUConfig.summonerRealFighters()) return;
        int mask = p.getPersistentData().getInt(K_MASK);
        if (mask == 0) return;                                           // the cheap exit for everybody who has none of them
        long now = p.level().getGameTime();
        if (e.getSource().is(DamageTypes.FALL) && (p.getPersistentData().getBoolean(K_WINGS) || now < p.getPersistentData().getLong(K_WINGS_UNTIL))) { e.setCanceled(true); return; }   // Borrowed Wings: landing is safe
        if (has(p, P.SHARED_BURDEN)) {
            List<Mob> stone = new ArrayList<>();
            for (Mob m : Summons.owned(p)) if (type(m) == 4 && m.isAlive()) stone.add(m);
            float part = SummonerPassiveRules.sharedPart(e.getAmount(), !stone.isEmpty());
            if (part > 0f) {
                e.setAmount(e.getAmount() - part);
                float each = part / stone.size();
                for (Mob m : stone) m.hurt(p.damageSources().generic(), each);
            }
        }
        if (has(p, P.FIRST) && SummonerPassiveRules.firstTriggers(p.getHealth() - e.getAmount(), p.getMaxHealth(), now, p.getPersistentData().getLong(K_FIRST_READY))) {
            p.getPersistentData().putLong(K_FIRST_UNTIL, now + SummonerPassiveRules.FIRST_TICKS);
            p.getPersistentData().putLong(K_FIRST_READY, now + SummonerPassiveRules.FIRST_WAIT_TICKS);
            SummonerBlessings.refresh(p);
            p.displayClientMessage(net.minecraft.network.chat.Component.literal("First Summoner: your blessings are doubled for 10 seconds."), true);
        }
    }

    static boolean firstActive(ServerPlayer p) { return p.level().getGameTime() < p.getPersistentData().getLong(K_FIRST_UNTIL); }

    // ---------------------------------------------------------------- Echo of the Master
    /** The player used a skill: the three nearest followers repeat it as a small hit (once a second, never an echo of an echo: a follower's blow is not a skill). */
    public static void onActivate(ManasSkillInstance used, LivingEntity user) {
        if (!(user instanceof ServerPlayer p) || p.level().isClientSide || !NUConfig.summonerRealFighters() || used == null || used.getSkill() instanceof SummonerSkill) return;
        if (p.getPersistentData().getInt(K_MASK) == 0 || !has(p, P.ECHO)) return;
        long now = p.level().getGameTime();
        if (now - p.getPersistentData().getLong(K_ECHO_AT) < 20L) return;
        p.getPersistentData().putLong(K_ECHO_AT, now);
        LivingEntity t = SkillTargets.lookFoe(p, 32.0);
        if (t == null) { List<LivingEntity> near = SkillTargets.foes(p, p.position(), 24.0); if (!near.isEmpty()) t = near.get(0); }
        if (t == null) return;
        List<Mob> field = new ArrayList<>(Summons.owned(p));
        field.sort(Comparator.comparingDouble(m -> m.distanceToSqr(p)));
        for (int i = 0; i < Math.min(3, field.size()); i++) {
            if (!field.get(i).getPersistentData().contains(SummonerPower.K_RANK)) continue;
            SummonerPower.special(field.get(i), p, t, SummonerPassiveRules.ECHO_HIT);
            SkillFx.beam(p.serverLevel(), field.get(i).getEyePosition(), t.getBoundingBox().getCenter(), false);
        }
    }
}
