package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Unique -> Ultimate evolution. Every 5 seconds each player is checked: if they have a
 * MASTERED base skill (and enough EP), it evolves into its Ultimate. The saved data of the
 * old skill carries over to the new skill.
 */
public final class SkillEvolution {
    private SkillEvolution() {}

    private static Map<Supplier<? extends ManasSkill>, Supplier<? extends ManasSkill>> paths() {
        Map<Supplier<? extends ManasSkill>, Supplier<? extends ManasSkill>> m = new LinkedHashMap<>();
        m.put(NUSkills.SUMMONER, NUSkills.LORD_OF_SUMMONS);
        m.put(NUSkills.ARGONAUT, NUSkills.HEROS_ARGONAUT);
        m.put(NUSkills.HELL_WALKER, NUSkills.HELL_CONQUEROR);
        m.put(NUSkills.UNBREAKABLE_WILL, NUSkills.IMMORTAL_WILL);
        m.put(NUSkills.DEVILS_FOOTPRINTS, NUSkills.ADOLLA_BURST);
        m.put(NUSkills.BOOK_MAKER, NUSkills.ALL_FICTION);
        m.put(NUSkills.UNLIMITED_GACHA, NUSkills.UNLIMITED_GACHA_ULTIMATE);   // the weak Gift grows into the unbound one (gacha/GachaStageRules)
        if (NUConfig.shinraRework()) m.put(NUSkills.HELL_WALKER, NUSkills.ADOLLA_BURST);   // Shinra rework, appended: replaces the Hell Conqueror target above while the setting is on
        // Faith -> Goddess of Faith and the eight Faith gods were removed on the owner's word (docs/faith_removed.md)
        // 3.44.0: Six Eyes -> Limitless, Gold Experience -> Requiem and Vector Manipulation -> Black Wings were removed (Black Wings itself was removed later)
        return m;
    }

    /** True when the table evolves the skill with this registry path into the other (used by the CI self-tests). */
    public static boolean hasPath(String baseId, String ultimateId) {
        for (var e : paths().entrySet()) if (e.getKey().get().getRegistryName().getPath().equals(baseId) && e.getValue().get().getRegistryName().getPath().equals(ultimateId)) return true;
        return false;
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        SkillEvents.onPlayerTick(event);   // zones, summon upkeep (rebuilt skills): runs on every player tick
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 100 != 0) return;
        if (!com.newuniverse.nusmp.NUGameRules.skillEvolution(player.level())) return;
        Skills skills = SkillAPI.getSkillsFrom(player);
        ShinraMigration.run(player, skills);   // Shinra rework: Devil's Footprints is folded into Hell Walker (docs/shinra_rework.md)

        for (var path : paths().entrySet()) {
            ManasSkill base = path.getKey().get();
            ManasSkill ult = path.getValue().get();
            Optional<ManasSkillInstance> owned = skills.getSkill(base.getRegistryName());
            if (owned.isEmpty() || !owned.get().isMastered(player)) continue;
            if (skills.getSkill(ult.getRegistryName()).isPresent()) continue;

            double needEP = NUConfig.EVOLUTION_MIN_EP.get();
            IExistence existence = TensuraStorages.getExistenceFrom(player);
            if (needEP > 0 && (existence == null || existence.getEP() < needEP)) {
                if (player.tickCount % 6000 == 0) {
                    player.displayClientMessage(SkillMsg.t("evolution.needs_ep", "Your mastered %s wants to evolve, but your soul needs %s EP.",
                            base.getName(), (long) needEP).withStyle(ChatFormatting.GRAY), false);
                }
                continue;
            }
            evolve(player, skills, owned.get(), ult);
            return; // one evolution per check
        }
        DbSkills.evolve(player, skills);   // 3.56.0: the Dragon Ball pairs, kept in their own table
        BeastSkills.evolve(player, skills);   // 3.58.0: the Beast Will pairs, kept in their own table
    }

    static void evolve(ServerPlayer player, Skills skills, ManasSkillInstance old, ManasSkill ult) {
        ManasSkillInstance evolved = ult.createDefaultInstance();
        evolved.getOrCreateTag().merge(old.getOrCreateTag().copy()); // keep the saved data of the old skill

        boolean learned = skills.learnSkill(evolved, SkillMsg.t("evolution.learned", "Your skill has evolved!").withStyle(ChatFormatting.GOLD));
        if (!learned) return;
        if (NUConfig.EVOLUTION_REPLACES_BASE.get()) skills.forgetSkill(old.getSkillId());

        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 0.8F);
        var server = player.getServer();
        if (server == null) return;
        server.getPlayerList().broadcastSystemMessage(
                SkillMsg.t("voice", "[Voice of the World] ").withStyle(ChatFormatting.GOLD)
                        .append(SkillMsg.t("evolution.confirmed", "Confirmed. %s's Unique Skill %s has evolved into the Ultimate Skill %s.",
                                player.getName().copy().withStyle(ChatFormatting.WHITE),
                                old.getDisplayName().copy().withStyle(ChatFormatting.AQUA),
                                ult.getName().copy().withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD)).withStyle(ChatFormatting.WHITE)), false);
    }
}
