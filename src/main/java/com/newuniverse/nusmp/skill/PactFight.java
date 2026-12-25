package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.pact.PactConfig;
import com.newuniverse.nusmp.skill.pact.PactPower;
import com.newuniverse.nusmp.skill.pact.PactRules;
import com.newuniverse.nusmp.skill.pact.PactService;
import com.newuniverse.nusmp.skill.pact.PactStore;
import com.newuniverse.nusmp.balance.BalanceLaw;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The ten tricks of Silver Tongue (pack, "Silver Tongue: 10 powers"), on the SERVER. State is per player UUID in small maps, dropped at logout, death and dimension change ({@link #forget}); the seals on foes are one bounded
 * map (at most {@link #MAX_SEALS_TRACKED} entries, each lives 20 s). The one tick function runs every 10 ticks and returns at once when nothing is active. Damage goes through {@link SkillDamage#hit} (the mod's own
 * BalanceLaw, with the raw numbers of {@code PactRules}) times the setting pactPower. Each power pays magicule by its share of the maximum ({@link PactPower#price}) and sets its wait. Worst case: one entity query of at
 * most 24 blocks per cast, at most {@code SkillTargets.MAX_FOES} (24) foes touched; no packets of its own, no entities spawned.
 */
public final class PactFight {
    private PactFight() {}

    public static final int MAX_SEALS_TRACKED = 512;

    /** A stamp of wax on a foe: how many, until when, who put them. */
    static final class Seals { int count; long until; UUID owner; int blows; }

    static final class State {
        long handshakeUntil; UUID handshakeFoe; boolean handshakeSelf;
        long instalmentsUntil; final List<double[]> parts = new ArrayList<>();       // {part amount, parts left}
        long honeyUntil; int witnessHits; long witnessUntil;
        int used;                                                                     // powers used, for Fifth One Free
        long forgeUntil; PactPower lastPower; long lastPowerAt;
        long courtUntil; double cx, cy, cz; long bargainReady;
        UUID blackmailFoe; long blackmailUntil; long counterUntil;
        double wall; long wallUntil; long houseUntil, trueUntil, afterUntil;           // Ironclad, House Always Wins, True Form (and the double price after it)
        final java.util.ArrayDeque<double[]> history = new java.util.ArrayDeque<>();   // Rewrite: {tick, x, y, z, health}
    }

    private static final Map<UUID, Seals> SEALS = new HashMap<>();
    private static final Map<UUID, State> STATES = new HashMap<>();
    /** Insurance: victim -> {until tick, shield until tick}. */
    static final Map<UUID, long[]> INSURED = new HashMap<>();
    /** The Court: owner -> {until tick, x, y, z}. One per owner, at most the number of online Mephisto users. */
    static final Map<UUID, double[]> COURTS = new HashMap<>();
    /** Marionette: foe -> {caster least bits unused, until tick}; value holds the caster's UUID and the end tick. */
    static final Map<UUID, Object[]> STRINGS = new HashMap<>();
    /** Debt Collector: foe -> {owner uuid, until tick, next blow tick}. Hostile Takeover: mob -> {original owner uuid or null, until tick, taker uuid}. Both capped. */
    static final Map<UUID, Object[]> HUNTS = new HashMap<>(), TAKEN = new HashMap<>();
    private static final ThreadLocal<Boolean> PAYING = new ThreadLocal<>();

    static State STATES_GET(ServerPlayer p) { return STATES.get(p.getUUID()); }

    static void clearSeals(LivingEntity foe) { SEALS.remove(foe.getUUID()); }

    static State state(UUID id) { return STATES.computeIfAbsent(id, k -> new State()); }

    /** Executor: a foe that dies with your seals gives you 5 % of your magicule back (Mephisto). */
    public static void onKill(ServerPlayer killer, LivingEntity dead) {
        if (!PactConfig.tricks() || !PactService.isUltimate(killer)) return;
        long now = killer.level().getGameTime();
        if (!sealedBy(dead, killer.getUUID(), now)) return;
        SEALS.remove(dead.getUUID());
        IExistence ex = existence(killer);
        double max = maxMagicule(killer);
        if (ex != null && max > 0) ex.setMagicule(Math.min(max, ex.getMagicule() + max * 0.05));
    }

    /** Logout, death, dimension change: forget everything of this player. */
    public static void forget(UUID id) { HUNTS.values().removeIf(o -> id.equals(o[0])); STATES.remove(id); COURTS.remove(id); STRINGS.values().removeIf(o -> id.equals(o[0])); }

    public static void forget(ServerPlayer p) { STATES.remove(p.getUUID()); PactMephisto.forget(p); }

    // ------------------------------------------------------------------ seals

    public static int sealsOn(LivingEntity foe, long now) {
        Seals s = SEALS.get(foe.getUUID());
        return s != null && PactPower.sealsHold(now, s.until) ? s.count : 0;
    }

    static boolean sealedBy(LivingEntity foe, UUID owner, long now) {
        Seals s = SEALS.get(foe.getUUID());
        return s != null && PactPower.sealsHold(now, s.until) && owner.equals(s.owner);
    }

    /** Puts one seal on a foe (each new one starts the 20 seconds again). Never grows the map past its cap. */
    static void addSeal(ServerPlayer owner, LivingEntity foe, long now) {
        Seals s = SEALS.get(foe.getUUID());
        if (s == null || !PactPower.sealsHold(now, s.until)) {
            if (SEALS.size() >= MAX_SEALS_TRACKED) prune(now);
            if (SEALS.size() >= MAX_SEALS_TRACKED) return;
            s = new Seals();
            SEALS.put(foe.getUUID(), s);
        }
        s.count = PactPower.addSeal(s.count); s.until = now + PactPower.SEAL_TICKS; s.owner = owner.getUUID();
    }

    private static void prune(long now) { SEALS.values().removeIf(s -> !PactPower.sealsHold(now, s.until)); }

    // ------------------------------------------------------------------ casting

    /** One press of a power. The skill has already checked that the mode is a power of this stage. */
    static void cast(ServerPlayer p, ManasSkillInstance inst, PactPower power, int mode, boolean ultimate) {
        if (!PactConfig.tricks()) { p.displayClientMessage(SkillMsg.t("pact.tricks_off", "The extra powers are switched off on this server."), true); return; }
        double frac = NUSkill.masteryFrac(inst);
        if (!power.open(frac)) { p.displayClientMessage(SkillMsg.t("pact.locked", "%s opens at %s %% mastery.", SkillMsg.mode("silver_tongue." + power.id, power.id), power.step * 25).withStyle(ChatFormatting.RED), true); return; }
        if (inst.onCoolDown(mode)) { p.displayClientMessage(SkillMsg.t("pact.cooling", "Not ready yet."), true); return; }
        State st = state(p.getUUID());
        boolean tf = false;
        double max = maxMagicule(p);
        double price = PactPower.price(power, max, ultimate, PactMephisto.fifthFree(p, ultimate), st.used, tf || PactMephisto.trueForm(p)) * (p.level().getGameTime() >= st.trueUntil && p.level().getGameTime() < st.afterUntil ? 2.0 : 1.0);
        IExistence have = existence(p);
        if (price > 0 && !p.isCreative() && have != null && have.getMagicule() < price) { p.displayClientMessage(SkillMsg.t("pact.no_magicule", "Not enough magicule (%s).", (long) price).withStyle(ChatFormatting.RED), true); return; }
        long now = p.level().getGameTime();
        boolean done = run(p, inst, power, ultimate, frac, now, st);
        if (!done) return;                                                         // nothing happened: nothing is paid and no wait starts
        if (price > 0) NUSkill.charge(inst, p, mode, price);
        st.used++; st.lastPower = power; st.lastPowerAt = now;
        int wait = PactPower.waitTicks(power, ultimate, ultimate);
        if (wait > 0) NUSkill.cooldown(inst, mode, wait);
        NUSkill.grow(inst, p, 1.0 + power.costPercent);
        com.newuniverse.nusmp.skill.pact.PactVoice.say(p, "power_" + power.id);
    }

    /** A cost and a wait for a mode that is not a PactPower (Enter Mind). */
    static void stamp(ManasSkillInstance inst, int mode, int waitTicks, double flat, ServerPlayer p) {
        NUSkill.charge(inst, p, mode, Math.max(flat, 0));
        NUSkill.cooldown(inst, mode, waitTicks);
    }

    static double maxMagicule(ServerPlayer p) {
        try { return Math.max(0.0, EnergyHelper.getMaxMagicule(p)); } catch (RuntimeException | LinkageError e) { return 0.0; }
    }

    static double scale() { return PactConfig.power(); }

    private static double longer(boolean ultimate) { return ultimate ? 1.5 : 1.0; }

    /** The foe the player looks at, within range: the one closest to the line of sight. Null if none. */
    static LivingEntity aimed(ServerPlayer p, double range) {
        Vec3 eye = p.getEyePosition(), view = p.getViewVector(1.0F);
        AABB box = new AABB(eye, eye.add(view.scale(range))).inflate(2.0);
        LivingEntity best = null;
        double bestDot = 0.96;
        for (LivingEntity e : p.serverLevel().getEntitiesOfClass(LivingEntity.class, box, e -> e != p && SkillTargets.isAimable(p, e))) {
            Vec3 to = e.getBoundingBox().getCenter().subtract(eye);
            double d = to.length();
            if (d > range || d < 0.5) continue;
            double dot = to.scale(1.0 / d).dot(view);
            if (dot > bestDot) { bestDot = dot; best = e; }
        }
        return best;
    }

    private static boolean boss(LivingEntity e) { return BalanceLaw.isBoss(e); }

    private static void tell(ServerPlayer p, String key, String fallback, Object... args) { p.displayClientMessage(SkillMsg.t(key, fallback, args).withStyle(ChatFormatting.GOLD), true); }

    private static boolean run(ServerPlayer p, ManasSkillInstance inst, PactPower power, boolean ultimate, double frac, long now, State st) {
        double k = longer(ultimate), pow = scale();
        switch (power) {
            case HANDSHAKE -> {
                LivingEntity foe = aimed(p, 4.5);
                if (foe == null) { tell(p, "pact.no_target", "Nobody to touch."); return false; }
                st.handshakeFoe = foe.getUUID(); st.handshakeUntil = now + (long) (200 * k);
                tell(p, "pact.handshake", "A handshake with %s: the first to strike takes the blow three times over.", foe.getDisplayName());
                return true;
            }
            case GAG_CLAUSE -> {
                LivingEntity foe = aimed(p, 24);
                if (foe == null) { tell(p, "pact.no_target", "Nobody to aim at."); return false; }
                int secs = (int) Math.max(1, Math.round(6 * k * PactRules.holdTicks(120, ep(p), ep(foe), boss(foe)) / 120.0));
                int hit = gag(foe, secs);
                if (hit == 0) foe.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, secs * 20, 0));
                tell(p, "pact.gag", "%s may not use %s for %s seconds.", foe.getDisplayName(), hit > 0 ? "its last skill" : "its strength", secs);
                return true;
            }
            case SMALL_PRINT -> {
                LivingEntity foe = aimed(p, 24);
                if (foe == null) { tell(p, "pact.no_target", "Nobody to aim at."); return false; }
                addSeal(p, foe, now);
                for (MobEffectInstance e : new ArrayList<>(foe.getActiveEffects())) {              // his bad effects last twice as long
                    if (e.getEffect().value().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL)
                        foe.addEffect(new MobEffectInstance(e.getEffect(), e.getDuration() * 2, e.getAmplifier()));
                }
                tell(p, "pact.seal", "A seal on %s (%s).", foe.getDisplayName(), sealsOn(foe, now));
                return true;
            }
            case COLLECTION -> {
                int n = 0;
                for (LivingEntity f : SkillTargets.foes(p, p.position(), 24)) {
                    if (!sealedBy(f, p.getUUID(), now)) continue;
                    Vec3 pull = p.position().subtract(f.position()).normalize().scale(1.4);
                    f.setDeltaMovement(pull.x, 0.4, pull.z); f.hurtMarked = true;
                    SkillDamage.hit(p, f, PactRules.RAW_COLLECTION * pow * k, frac, SkillDamage.Kind.MAGIC, inst);
                    n++;
                }
                if (n == 0) { tell(p, "pact.no_seals", "Nobody within 24 blocks has your seal."); return false; }
                tell(p, "pact.collection", "Golden chains pull %s foe(s) to you.", n);
                return true;
            }
            case INSTALMENTS -> { st.instalmentsUntil = now + (long) (160 * k); tell(p, "pact.instalments", "For %s seconds blows are paid in ten parts.", (int) (8 * k)); return true; }
            case LOAN -> {
                IExistence ex = existence(p);
                if (ex == null) return false;
                double max = maxMagicule(p), take = 0.3 * max;
                ex.setMagicule(Math.min(max, ex.getMagicule() + take));
                p.getPersistentData().putLong("nusmp_pact_loan_due", System.currentTimeMillis() + 60_000L);
                p.getPersistentData().putDouble("nusmp_pact_loan_amt", take);
                tell(p, "pact.loan", "A loan of %s magicule. In 60 seconds you pay back 120 %%.", (long) take);
                return true;
            }
            case HONEYED_WORDS -> { st.honeyUntil = now + (long) (160 * k); tell(p, "pact.honey", "Creatures around you stop fighting."); return true; }
            case READ_THE_ROOM -> { return readTheRoom(p, ultimate); }
            case WITNESS -> { st.witnessHits = 3; st.witnessUntil = now + 1200; tell(p, "pact.witness", "A ghostly clerk stands beside you and takes the next three blows."); return true; }
            case POKER_FACE -> {
                boolean on = !p.getPersistentData().getBoolean("nusmp_pact_poker");
                p.getPersistentData().putBoolean("nusmp_pact_poker", on);
                tell(p, on ? "pact.poker_on" : "pact.poker_off", on ? "Poker face: others read nothing of you." : "Poker face off.");
                return true;
            }
            default -> { return PactMephisto.run(p, inst, power, ultimate, frac, now, st); }
        }
    }

    static IExistence existence(LivingEntity e) {
        try { return TensuraStorages.getExistenceFrom(e); } catch (RuntimeException | LinkageError none) { return null; }
    }

    static double ep(LivingEntity e) {
        try { return Math.max(0.0, EnergyHelper.getMaxEP(e)); } catch (RuntimeException | LinkageError none) { return 0.0; }
    }

    /** Forbids the skill the foe used last: of the foe's skills the one with a running wait gets every mode that is ready locked for these seconds. Returns how many modes were locked. */
    private static int gag(LivingEntity foe, int secs) {
        if (!(foe instanceof ServerPlayer fp)) return 0;
        int locked = 0;
        try {
            ManasSkillInstance last = null;
            int bestLeft = 0;
            for (ManasSkillInstance i : SkillAPI.getSkillsFrom(fp).getLearnedSkills()) {
                for (int m = 0; m < i.getSkill().getModes(i); m++) { int left = i.getCoolDown(m); if (left > bestLeft) { bestLeft = left; last = i; } }
            }
            if (last == null) return 0;
            for (int m = 0; m < last.getSkill().getModes(last); m++) if (!last.onCoolDown(m)) { last.setCoolDown(secs, m); locked++; }
            last.markDirty();
        } catch (RuntimeException ignored) { /* a skill that cannot be read is not forbidden */ }
        return locked;
    }

    private static boolean readTheRoom(ServerPlayer p, boolean ultimate) {
        LivingEntity foe = aimed(p, 32);
        if (foe == null) { tell(p, "pact.no_target", "Nobody to read."); return false; }
        boolean poker = foe.getPersistentData().getBoolean("nusmp_pact_poker");
        p.sendSystemMessage(Component.literal("-- " + foe.getDisplayName().getString() + " --").withStyle(ChatFormatting.GOLD));
        if (poker) { p.sendSystemMessage(Component.literal("A perfect poker face. You read nothing.").withStyle(ChatFormatting.GRAY)); return true; }
        p.sendSystemMessage(Component.literal("Health " + Math.round(foe.getHealth()) + " / " + Math.round(foe.getMaxHealth()) + "   EP " + Math.round(ep(foe))).withStyle(ChatFormatting.WHITE));
        String strongest = "none", weakest = "unknown";
        if (foe instanceof ServerPlayer fp) {
            int rank = -1;
            try {
                for (ManasSkillInstance i : SkillAPI.getSkillsFrom(fp).getLearnedSkills()) {
                    int r = com.newuniverse.nusmp.skill.pact.PactGoods.rank(i.getSkill()).ordinal();
                    if (r > rank) { rank = r; strongest = i.getSkill().getName().getString(); }
                }
            } catch (RuntimeException ignored) { /* none */ }
        }
        double low = Double.MAX_VALUE;
        for (var e : new Object[][]{{"fire", TensuraAttributes.FLAME_RESISTANCE}, {"water", TensuraAttributes.WATER_RESISTANCE}, {"earth", TensuraAttributes.EARTH_RESISTANCE}, {"wind", TensuraAttributes.WIND_RESISTANCE},
                {"light", TensuraAttributes.LIGHT_RESISTANCE}, {"darkness", TensuraAttributes.DARKNESS_RESISTANCE}}) {
            try {
                @SuppressWarnings("unchecked") AttributeInstance a = foe.getAttribute((net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>) e[1]);
                if (a != null && a.getValue() < low) { low = a.getValue(); weakest = (String) e[0]; }
            } catch (RuntimeException | LinkageError ignored) { /* not there */ }
        }
        p.sendSystemMessage(Component.literal("Strongest skill: " + strongest + "   Weakest resistance: " + weakest).withStyle(ChatFormatting.WHITE));
        return true;
    }

    // ------------------------------------------------------------------ damage hooks

    /** Every blow: Your Word, Small Print, the handshake, Pay in Parts, the Witness, Honeyed Words ending. Returns at once for blows that touch no one of this system. */
    public static void onIncoming(LivingIncomingDamageEvent e) {
        if (Boolean.TRUE.equals(PAYING.get()) || !PactConfig.enabled()) return;
        LivingEntity victim = e.getEntity();
        var src = e.getSource().getEntity();
        ServerPlayer attacker = src instanceof ServerPlayer sp ? sp : null;
        ServerPlayer vp = victim instanceof ServerPlayer v ? v : null;
        if (attacker == null && vp == null) return;
        MinecraftServer server = victim.getServer();
        if (server == null) return;
        long now = victim.level().getGameTime();
        float amount = e.getAmount();
        long[] ins = vp == null ? null : INSURED.get(vp.getUUID());
        if (ins != null) {
            if (now >= ins[0]) INSURED.remove(vp.getUUID());
            else if (now < ins[1]) { e.setCanceled(true); return; }
            else if (vp.getHealth() - amount < vp.getMaxHealth() * 0.3f) { vp.setHealth(Math.min(vp.getMaxHealth(), vp.getHealth() + vp.getMaxHealth() * 0.4f)); ins[1] = now + 20; e.setCanceled(true); return; }
        }
        if (!COURTS.isEmpty() && src instanceof LivingEntity striker && amount > 0) {
            for (var c : COURTS.values()) if (now < c[0] && striker.distanceToSqr(c[1], c[2], c[3]) < 576 && victim.distanceToSqr(c[1], c[2], c[3]) < 576) { PAYING.set(Boolean.TRUE); try { striker.hurt(striker.damageSources().magic(), amount * 0.1f); } finally { PAYING.remove(); } break; }
        }
        if (vp != null && PactService.isUltimate(vp) && PactConfig.tricks() && vp.getHealth() - amount <= 0 && amount > 0) {
            State bs = state(vp.getUUID());
            if (now >= bs.bargainReady) {
                bs.bargainReady = now + 24000;
                vp.setHealth(vp.getMaxHealth() * 0.3f);
                IExistence bx = existence(vp);
                if (bx != null) bx.setMagicule(0.0);
                vp.displayClientMessage(Component.literal("Last Bargain: you stay at 30 % and pay all your magicule."), true);
                e.setCanceled(true);
                return;
            }
        }
        if (attacker != null && PactService.isMaker(attacker)) {
            PactStore st = PactStore.get(server);
            PactStore.Player d = st.player(attacker.getUUID());
            double word = PactRules.word(d.kept, d.broken, PactService.isUltimate(attacker));
            State hs = STATES.get(attacker.getUUID());
            amount *= (float) PactRules.bonus(word, false, false, hs != null && now < hs.houseUntil);
            if (sealedBy(victim, attacker.getUUID(), now)) amount *= (float) PactPower.smallPrint(sealsOn(victim, now));
            State as = STATES.get(attacker.getUUID());
            if (as != null) as.honeyUntil = 0;                                         // Honeyed Words end when you hit
            handshake(attacker, victim, amount, now);
        }
        if (vp != null && PactService.isMaker(vp)) {
            PactStore.Player d = PactStore.get(server).player(vp.getUUID());
            double word = PactRules.word(d.kept, d.broken, PactService.isUltimate(vp));
            boolean ult = PactService.isUltimate(vp);
            if (ult && PactConfig.tricks() && vp.getRandom().nextInt(10) == 0) { e.setCanceled(true); return; }                       // Devil's Luck: one blow in ten misses you
            amount *= (float) PactRules.taken(word, ult && e.getSource().is(net.minecraft.tags.DamageTypeTags.IS_FIRE));            // Infernal Body: 30 % less fire
            State vs = STATES.get(vp.getUUID());
            if (vs != null) {
                if (now < vs.wallUntil && vs.wall > 0 && amount > 0) { double[] r = PactRules.ironclad(amount, vs.wall); vs.wall = r[1]; if (r[0] <= 0) { e.setCanceled(true); return; } amount = (float) r[0]; }
                if (now < vs.forgeUntil && amount > 0 && src instanceof LivingEntity fo) { vs.forgeUntil = 0; e.setCanceled(true); for (LivingEntity other : SkillTargets.foes(vp, vp.position(), 16)) if (other != fo) { other.hurt(vp.damageSources().indirectMagic(vp, vp), amount); break; } return; }
                if (now < vs.counterUntil && src instanceof LivingEntity al && amount > 0) { vs.counterUntil = 0; e.setCanceled(true); al.hurt(vp.damageSources().indirectMagic(vp, vp), (float) Math.min(amount * 1.5, PactRules.RAW_COUNTER_MAX * scale())); al.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 6)); return; }
                if (vs.blackmailFoe != null && now < vs.blackmailUntil && src instanceof LivingEntity bm && bm.getUUID().equals(vs.blackmailFoe)) bm.hurt(vp.damageSources().indirectMagic(vp, vp), bm.getMaxHealth() * (boss(bm) ? 0.005f : 0.03f));
                if (vs.witnessHits > 0 && now < vs.witnessUntil) { vs.witnessHits--; e.setCanceled(true); vp.displayClientMessage(Component.literal("The clerk takes the blow."), true); return; }
                if (now < vs.instalmentsUntil && amount > 0) { vs.parts.add(new double[]{PactRules.instalment(amount, 10, 0), 10}); e.setCanceled(true); return; }
                if (vs.handshakeFoe != null && attacker != null && vs.handshakeFoe.equals(attacker.getUUID())) handshake(vp, attacker, amount, now);
            }
        }
        e.setAmount(amount);
    }

    /** The handshake: the first who hits the other takes 3 times that damage himself (raw 25 at most). */
    private static void handshake(ServerPlayer striker, LivingEntity other, float amount, long now) {
        State s = STATES.get(striker.getUUID());
        if (s != null && s.handshakeFoe != null && now < s.handshakeUntil && s.handshakeFoe.equals(other.getUUID())) {
            s.handshakeFoe = null;
            payBack(striker, Math.min(PactRules.RAW_HANDSHAKE_MAX * 5, amount * 3));
            return;
        }
        if (other instanceof ServerPlayer op) {
            State o = STATES.get(op.getUUID());
            if (o != null && o.handshakeFoe != null && now < o.handshakeUntil && o.handshakeFoe.equals(striker.getUUID())) {
                o.handshakeFoe = null;
                payBack(striker, Math.min(PactRules.RAW_HANDSHAKE_MAX * 5, amount * 3));
            }
        }
    }

    private static void payBack(ServerPlayer p, double amount) {
        PAYING.set(Boolean.TRUE);
        try { p.hurt(p.damageSources().magic(), (float) amount); } finally { PAYING.remove(); }
    }

    // ------------------------------------------------------------------ the tick (every 10 ticks, returns at once when idle)

    private static void upkeep(MinecraftServer server) {
        for (var it = HUNTS.entrySet().iterator(); it.hasNext(); ) {
            var en = it.next();
            ServerPlayer c = server.getPlayerList().getPlayer((UUID) en.getValue()[0]);
            if (c == null || !c.isAlive() || c.level().getGameTime() >= (long) en.getValue()[1]) { it.remove(); continue; }
            var foe = c.serverLevel().getEntity(en.getKey());
            if (!(foe instanceof LivingEntity f) || !f.isAlive()) { it.remove(); continue; }
            long now = c.level().getGameTime();
            if (now >= (long) en.getValue()[2]) {
                en.getValue()[2] = now + 60;
                double raw = PactRules.RAW_COLLECTOR + PactRules.RAW_COLLECTOR_SEAL * sealsOn(f, now);
                for (int i = 0; i < 2; i++) f.hurt(c.damageSources().indirectMagic(c, c), BalanceLaw.damage(c, f, (float) (raw * scale()), 1.0, null));
            }
        }
        for (var it = TAKEN.entrySet().iterator(); it.hasNext(); ) {
            var en = it.next();
            ServerPlayer c = server.getPlayerList().getPlayer((UUID) en.getValue()[2]);
            if (c != null && c.level().getGameTime() < (long) en.getValue()[1]) continue;
            if (c != null && c.serverLevel().getEntity(en.getKey()) instanceof net.minecraft.world.entity.TamableAnimal t) { t.setOwnerUUID((UUID) en.getValue()[0]); t.setTarget(null); }
            it.remove();
        }
    }

    /** Every tick, but only while a Marionette runs: the foe moves as the caster moves. Returns at once otherwise. */
    public static void fast(MinecraftServer server) {
        if (STRINGS.isEmpty()) return;
        for (var it = STRINGS.entrySet().iterator(); it.hasNext(); ) {
            var en = it.next();
            ServerPlayer c = server.getPlayerList().getPlayer((UUID) en.getValue()[0]);
            if (c == null || !c.isAlive() || c.level().getGameTime() >= (long) en.getValue()[1]) { it.remove(); continue; }
            var foe = c.serverLevel().getEntity(en.getKey());
            if (!(foe instanceof LivingEntity f) || !f.isAlive()) { it.remove(); continue; }
            Vec3 v = c.getDeltaMovement();
            f.setDeltaMovement(v.x * 1.5, Math.max(f.getDeltaMovement().y, v.y), v.z * 1.5);
            f.hurtMarked = true;
        }
    }

    public static void tick(MinecraftServer server) {
        long ticks = server.getTickCount();
        if (ticks % 10 != 3) return;
        PactMephisto.tick(server, ticks);
        long wall = System.currentTimeMillis();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            var data = p.getPersistentData();
            if (data.contains("nusmp_pact_loan_due") && wall >= data.getLong("nusmp_pact_loan_due")) settleLoan(p, data.getDouble("nusmp_pact_loan_amt"));
            if (PactService.isUltimate(p) && PactConfig.tricks()) { State h = state(p.getUUID()); h.history.addLast(new double[]{p.level().getGameTime(), p.getX(), p.getY(), p.getZ(), p.getHealth()}); while (h.history.size() > 6) h.history.removeFirst(); }
            if (ticks % 20 == 3 && PactConfig.tricks() && PactService.isUltimate(p)) passives(server, p);
            State s = STATES.get(p.getUUID());
            if (s == null) continue;
            long now = p.level().getGameTime();
            if (ticks % 20 == 3 && !s.parts.isEmpty()) {
                for (var it = s.parts.iterator(); it.hasNext(); ) {
                    double[] part = it.next();
                    payBack(p, part[0]);
                    if (--part[1] <= 0) it.remove();
                }
            }
            if (now < s.honeyUntil) for (Mob m : p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(16), m -> m.isAlive() && m.getTarget() != null)) {
                if (!boss(m) || ticks % 20 == 3) m.setTarget(null);
            }
        }
        if (!HUNTS.isEmpty() || !TAKEN.isEmpty()) upkeep(server);
        if (!COURTS.isEmpty()) { long g = server.overworld().getGameTime(); COURTS.values().removeIf(c -> c[0] < g - 40); }
        if (ticks % 200 == 3 && !SEALS.isEmpty()) prune(server.overworld().getGameTime());
    }

    /** Mephisto's always-on part, once a second: Clause of Health (2 % health), Compound Interest (1 % magicule), Collateral (more max magicule for each running deal, 25 % at most). */
    private static void passives(MinecraftServer server, ServerPlayer p) {
        if (p.isAlive() && p.getHealth() < p.getMaxHealth()) p.heal(p.getMaxHealth() * (float) PactRules.healthClause(false, false));
        IExistence ex = existence(p);
        double max = maxMagicule(p);
        if (ex != null && max > 0 && ex.getMagicule() < max) ex.setMagicule(Math.min(max, ex.getMagicule() + max * 0.01));
        var st = PactStore.get(server);
        int running = 0;
        for (UUID id : st.active) { var d = st.deals.get(id); if (d != null && d.running() && d.maker.equals(p.getUUID())) running++; }
        var inst = p.getAttribute(TensuraAttributes.MAX_MAGICULE);
        if (inst != null) {
            var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "pact_collateral");
            double base = inst.getBaseValue(), want = base * (PactRules.collateral(running) - 1.0);
            var cur = inst.getModifier(id);
            if (cur == null ? want > 1e-6 : Math.abs(cur.amount() - want) > 1e-6) {
                if (cur != null) inst.removeModifier(id);
                if (want > 1e-6) inst.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, want, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
            }
        }
    }

    private static void settleLoan(ServerPlayer p, double borrowed) {
        var data = p.getPersistentData();
        data.remove("nusmp_pact_loan_due"); data.remove("nusmp_pact_loan_amt");
        IExistence ex = existence(p);
        if (ex == null) return;
        double due = PactRules.loanBack(borrowed, maxMagicule(p));
        double have = ex.getMagicule();
        if (have >= due) { ex.setMagicule(have - due); p.displayClientMessage(Component.literal("You paid back the loan."), true); return; }
        ex.setMagicule(0.0);
        double rest = (due - have) / Math.max(1.0, maxMagicule(p));
        float floor = p.getMaxHealth() * 0.1f, take = (float) Math.min(Math.max(0f, p.getHealth() - floor), rest * p.getMaxHealth());
        if (take > 0) p.setHealth(p.getHealth() - take);
        p.displayClientMessage(Component.literal("You could not pay the loan in full: it came out of your health."), true);
    }
}
