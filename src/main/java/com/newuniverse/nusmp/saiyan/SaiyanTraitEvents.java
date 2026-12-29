package com.newuniverse.nusmp.saiyan;

import com.newuniverse.nusmp.skill.SaiyanTraitSkills;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Why: applies the race skills on the server. Cost: per hit by or on a Saiyan, 13 skill lookups and one map entry; no tick work. */
final class SaiyanTraitEvents {
    private SaiyanTraitEvents() {}

    private static final class Fight { long start, last, dodgedAt = -1000; }

    private static final Map<UUID, Fight> FIGHTS = new HashMap<>();

    static void register(IEventBus bus) {
        bus.addListener(SaiyanTraitEvents::onDamage);
        bus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, SaiyanCombat::onFinal);
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> FIGHTS.remove(e.getEntity().getUUID()));
    }

    /** The trait skills this Saiyan owns (none for anyone else or with {@code traits = false}). */
    static Set<String> owned(ServerPlayer p) {
        Set<String> out = new HashSet<>();
        if (!SaiyanTreeConfig.get().traits || !SaiyanStore.isSaiyan(p)) return out;
        Skills skills = SkillAPI.getSkillsFrom(p);
        SaiyanTraitSkills.ALL.forEach((id, skill) -> { if (skills.getSkill(skill.get()).isPresent()) out.add(id); });
        return out;
    }

    private static Fight fight(ServerPlayer p) {
        long now = p.level().getGameTime();
        Fight f = FIGHTS.computeIfAbsent(p.getUUID(), k -> new Fight());
        if (now - f.last > SaiyanTraits.FIGHT_GAP || now < f.last) f.start = now;
        f.last = now;
        return f;
    }

    private static void onDamage(LivingIncomingDamageEvent e) {
        if (e.getSource().getEntity() instanceof ServerPlayer p && p != e.getEntity()) {
            Set<String> has = owned(p);
            if (!has.isEmpty()) {
                Fight f = fight(p);
                e.setAmount(SaiyanCombat.raised(e, SaiyanTraits.dealt(has, p.getHealth() / p.getMaxHealth(), e.getEntity().getMaxHealth() > p.getMaxHealth(),
                        e.getSource().getDirectEntity() == p, f.last - f.start)));
            }
        }
        if (e.getEntity() instanceof ServerPlayer p && !e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            Set<String> has = owned(p);
            if (has.isEmpty()) return;
            Fight f = fight(p);
            if (has.contains("body_moves_alone") && e.getSource().getEntity() != null && f.last - f.dodgedAt >= 20 && p.getRandom().nextFloat() < 0.25F) {
                f.dodgedAt = f.last;
                e.setCanceled(true);
                return;
            }
            e.setAmount((float) (e.getAmount() * SaiyanTraits.taken(has, p.getHealth() / p.getMaxHealth())));
        }
    }
}
