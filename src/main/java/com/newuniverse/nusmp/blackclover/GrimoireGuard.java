package com.newuniverse.nusmp.blackclover;

import com.newuniverse.nusmp.blackcat.BlackCatAwakening;
import com.newuniverse.nusmp.multiverse.MultiverseConfig;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 0.39: a grimoire skill belongs to the mage the grimoire chose. It cannot be copied (Analyst, clones, mimicry), plundered
 * (Predator, Gluttony, Usurper), bestowed or learned any other way: it is only ever given by the world (an anomaly's awakening,
 * the Acceptance Ceremony, a Grimoire Altar) or by an admin (/multiverse grimoire give | canon, the old /anime_multiverse grimoire commands,
 * binding a creative grimoire). All of those go through {@link GrimoireAcceptance#grantExact}, which marks the player as the
 * rightful owner.
 *
 * <p>Four layers: nobody but this mod or an admin teaches one (7.55.0, {@link #onUnlock}); Tensura's plunder and learning events are cancelled for grimoire skills (see {@link #blocks}); every 5 s a
 * player holding a grimoire skill they were never given loses it again; and grimoire skills taken from a player stay with them.
 * Players who already held a grimoire when 0.39 first saw them are grandfathered in.
 */
public final class GrimoireGuard {
    private static final String LEGIT = "nusmp_grimoire_legit", SEEN = "nusmp_grimoire_guard_seen";

    private GrimoireGuard() {}

    public static boolean enabled() { return MultiverseConfig.get(MultiverseConfig.GRIMOIRE_GUARD); }

    private static CompoundTag persisted(Player p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG)) root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }

    public static void markLegit(Player p, boolean legit) {
        CompoundTag t = persisted(p);
        t.putBoolean(LEGIT, legit);
        t.putBoolean(SEEN, true);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, t);
    }

    public static boolean isLegit(LivingEntity e) { return e instanceof Player p && persisted(p).getBoolean(LEGIT); }

    /** The grimoires, the one Grimoire skill that stands in front of them, their forbidden pages and the old Time pages. */
    public static boolean isGrimoireSkill(ResourceLocation id) {
        return id != null && GrimoireGuardRules.ours(id.getNamespace(), id.getPath()) && (id.getPath().equals("grimoire") || id.getPath().equals("forbidden_magic") || id.getPath().startsWith("page_") || NUSkills.allGrimoireSkillIds().contains(id));
    }

    /**
     * 7.55.0: the one gate every new skill passes (ManasCore's unlock event). Copy skills of other mods (Imitator, Artist and the like) teach a skill directly, without Tensura's plunder event, and the 5 s check
     * leaves anybody alone who has a grimoire of their own. So a grimoire is only learned when this mod or an admin's Tensura command teaches it. A stack walk, only when a player learns a grimoire skill.
     */
    static dev.architectury.event.EventResult onUnlock(io.github.manasmods.manascore.skill.api.ManasSkillInstance inst, LivingEntity owner) {
        if (!(owner instanceof ServerPlayer p) || inst == null || !blocksCopy(inst.getSkillId())) return dev.architectury.event.EventResult.pass();
        if (GrimoireGuardRules.teaching(inst.getSkillId().toString())) return dev.architectury.event.EventResult.pass();
        boolean cat = isCatSkill(inst.getSkillId());
        if (cat && (BlackCatAwakening.brings(p, inst.getSkillId()) || StackWalker.getInstance().walk(s -> GrimoireGuardRules.byRace(s.map(StackWalker.StackFrame::getClassName))))) return dev.architectury.event.EventResult.pass();
        if (StackWalker.getInstance().walk(s -> GrimoireGuardRules.given(s.map(StackWalker.StackFrame::getClassName)))) return dev.architectury.event.EventResult.pass();
        refused(p, inst.getSkillId());
        return dev.architectury.event.EventResult.interruptFalse();
    }

    /** Every grimoire this mod itself hands out goes through here, so the guard never mistakes it for a theft. */
    public static boolean teach(io.github.manasmods.manascore.skill.api.Skills skills, io.github.manasmods.manascore.skill.api.ManasSkillInstance inst, net.minecraft.network.chat.MutableComponent message) {
        return GrimoireGuardRules.teach(inst.getSkillId().toString(), () -> skills.learnSkill(inst, message));
    }

    private static void refused(Player thief, ResourceLocation id) {
        thief.displayClientMessage(Component.literal(isCatSkill(id) ? "The Black Cat's power is in the blood. It cannot be taken." : isQuirk(id) ? "This quirk cannot be taken. It is only ever handed on." : "A grimoire cannot be taken. It chose its mage.").withStyle(ChatFormatting.DARK_PURPLE), true);
    }

    /** 7.57.0: the skills of the Black Cat race: they come and go with the race, nobody else gets one. */
    public static boolean isCatSkill(ResourceLocation id) { return id != null && (com.newuniverse.nusmp.skill.BlackCatSkills.ours(id) || com.newuniverse.nusmp.skill.SaiyanTraitSkills.ours(id) || com.newuniverse.nusmp.skill.SaiyanMoveSkill.ours(id) || com.newuniverse.nusmp.skill.SaiyanSignatureSkill.ours(id)); }          // race skills of both races

    /** 7.59.0: One For All with Plus Ultra and Last Embers, and Half-Cold Half-Hot. */
    public static boolean isQuirk(ResourceLocation id) { return id != null && GrimoireGuardRules.quirk(id.getNamespace(), id.getPath()); }

    /** Skills nobody may copy, steal or trade: the grimoires, the Black Cat's and the quirks above. Asked by this mod's own ways to take one too (Greed, the Silver Tongue's deals, the wishes). */
    public static boolean blocksCopy(ResourceLocation id) { return enabled() && (isGrimoireSkill(id) || isCatSkill(id) || isQuirk(id)); }

    /** Should a grimoire skill arriving at {@code target} be refused? (copies, plunder, bestowal, any non-world grant) */
    public static boolean blocks(LivingEntity target, ResourceLocation skillId) {
        return enabled() && (isGrimoireSkill(skillId) && !isLegit(target) || isCatSkill(skillId) && !(target instanceof ServerPlayer p && BlackCatAwakening.brings(p, skillId)));
    }

    // ---------------------------------------------------------------- Tensura's skill events
    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    /**
     * Hooks Tensura's {@code SkillPlunderEvent} (Predator, Gluttony, Usurper and the like) and {@code SkillLearningEvent}: a grimoire
     * skill is never plundered, and nobody but its rightful owner gains learning progress on one. Bound by reflection (the static
     * Architectury {@code Event} fields of {@code TensuraSkillEvents}, matched by listener type), so a renamed field or a missing
     * Tensura cannot break loading; the 5 s check still covers anything that slips past.
     */
    public static void registerTensuraHooks() {
        io.github.manasmods.manascore.skill.api.SkillEvents.UNLOCK_SKILL.register((inst, owner, message) -> onUnlock(inst, owner));
        try {
            Class<?> events = Class.forName("io.github.manasmods.tensura.event.TensuraSkillEvents");
            Class<?> plunder = Class.forName("io.github.manasmods.tensura.event.TensuraSkillEvents$SkillPlunderEvent");
            Class<?> learn = Class.forName("io.github.manasmods.tensura.event.TensuraSkillEvents$SkillLearningEvent");
            Class<?> result = Class.forName("dev.architectury.event.EventResult");
            Object pass = result.getMethod("pass").invoke(null), refuse = result.getMethod("interruptFalse").invoke(null);
            java.lang.reflect.Method eventRegister = Class.forName("dev.architectury.event.Event").getMethod("register", Object.class);
            int hooked = 0;
            for (java.lang.reflect.Field f : events.getFields()) {
                if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                if (!(f.getGenericType() instanceof java.lang.reflect.ParameterizedType pt) || pt.getActualTypeArguments().length != 1) continue;
                java.lang.reflect.Type arg = pt.getActualTypeArguments()[0];
                Object listener;
                if (arg == plunder) {
                    // plunder(Entity victim, Entity thief, boolean steal, Changeable<ManasSkill> skill)
                    listener = java.lang.reflect.Proxy.newProxyInstance(plunder.getClassLoader(), new Class<?>[]{plunder}, (proxy, m, a) -> {
                        if (m.getDeclaringClass() == Object.class) return objectMethod(proxy, m, a);
                        try {
                            if (!enabled() || a == null || a.length < 4) return pass;
                            Object skill = a[3] instanceof io.github.manasmods.manascore.network.api.util.Changeable<?> c ? c.get() : null;
                            ResourceLocation id = skill instanceof io.github.manasmods.manascore.skill.api.ManasSkill ms ? SkillAPI.getSkillRegistry().getKey(ms).map(net.minecraft.resources.ResourceKey::location).orElse(null) : null;
                            if (blocksCopy(id)) {
                                if (a[1] instanceof Player thief) refused(thief, id);
                                return refuse;
                            }
                        } catch (RuntimeException ignored) {}
                        return pass;
                    });
                } else if (arg == learn) {
                    // learn(ManasSkillInstance instance, LivingEntity entity, int, double, Changeable<Double>)
                    listener = java.lang.reflect.Proxy.newProxyInstance(learn.getClassLoader(), new Class<?>[]{learn}, (proxy, m, a) -> {
                        if (m.getDeclaringClass() == Object.class) return objectMethod(proxy, m, a);
                        try {
                            if (a != null && a.length >= 2 && a[0] instanceof io.github.manasmods.manascore.skill.api.ManasSkillInstance inst
                                    && a[1] instanceof LivingEntity e && blocks(e, inst.getSkillId())) return refuse;
                        } catch (RuntimeException ignored) {}
                        return pass;
                    });
                } else continue;
                // call register through the public Event interface (the implementation class, EventFactory$EventImpl, is not accessible)
                Object event = f.get(null);
                eventRegister.invoke(event, listener);
                hooked++;
            }
            LOGGER.info("Grimoire guard: hooked {} Tensura skill event(s) (plunder / learning).", hooked);
        } catch (Throwable t) {
            LOGGER.warn("Grimoire guard: Tensura skill events not hooked ({}); the 5 s check still applies.", t.toString());
        }
    }

    private static Object objectMethod(Object proxy, java.lang.reflect.Method m, Object[] a) {
        return switch (m.getName()) {
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> a != null && a.length == 1 && proxy == a[0];
            default -> "GrimoireGuard listener";
        };
    }

    /** Every 5 s: a grimoire skill the player was never given is taken back. */
    private static final com.newuniverse.nusmp.perf.PerfProbe.Section PROBE_S_BOOK_GRIMOIRE_GUARD = com.newuniverse.nusmp.perf.PerfProbe.section("s.book.grimoire_guard");   // 1.99.0: performance probe (off by default: one flag read)

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        long t0 = com.newuniverse.nusmp.perf.PerfProbe.begin();
        try {
            onPlayerTick0(event);
        } finally {
            com.newuniverse.nusmp.perf.PerfProbe.end(PROBE_S_BOOK_GRIMOIRE_GUARD, t0);
        }
    }

    private static void onPlayerTick0(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 100 != 37 || !enabled()) return;
        var skills = SkillAPI.getSkillsFrom(p);
        boolean has = false;
        for (var id : NUSkills.allGrimoireSkillIds()) if (skills.getSkill(id).isPresent()) { has = true; break; }
        CompoundTag t = persisted(p);
        if (!t.getBoolean(SEEN)) {                       // first look since 0.39: whoever already holds one keeps it
            markLegit(p, has);
            return;
        }
        if (!has || t.getBoolean(LEGIT)) return;
        for (var id : NUSkills.allGrimoireSkillIds()) skills.forgetSkill(id);
        p.displayClientMessage(Component.literal("The grimoire's magic slips out of you. It was never yours: a grimoire chooses its mage.")
                .withStyle(ChatFormatting.DARK_PURPLE), false);
    }
}
