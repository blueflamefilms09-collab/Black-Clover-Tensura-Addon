package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.kit.KitRules;
import com.newuniverse.nusmp.skill.kit.KitSpec.Active;
import com.newuniverse.nusmp.skill.kit.KitSpec.Arch;
import com.newuniverse.nusmp.skill.kit.KitSpec.Kit;
import com.newuniverse.nusmp.skill.kit.KitSpec.Row;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * Why: what a PLAYER's copy of a follower-kit skill does when pressed, toggled or ticking, shared by {@link KitUniqueSkill} and {@link KitExtraSkill} so the two skill classes stay thin. The server decides
 * everything: kill switch, cooldown, price (through Tensura), then {@link KitEngine#cast}. State is the skill instance only (keyed to the player by the game), no statics, nothing to clean up. A toggled-on
 * set costs {@link KitRules#DRAIN_PER_PASSIVE} magicules a second per passive and switches itself off when the player runs dry.
 */
final class KitPlay {
    private KitPlay() {}

    /** A press of one active (a mode of the wheel, or the single active of an Extra). */
    static void press(Kit kit, Row row, Active a, ManasSkillInstance i, LivingEntity e, int mode) {
        if (!(e instanceof ServerPlayer p) || !p.isAlive()) return;
        if (!NUConfig.KIT_ENABLED.get()) { SkillUtil.fail(p, SkillMsg.t("kit.off", "The follower skills are switched off on this server.")); return; }
        if (i.onCoolDown(mode)) { SkillUtil.fail(p, SkillMsg.t("kit.cooldown", "%s is on cooldown.", a.name())); return; }
        if (a.arch() == Arch.VOLLEY && !KitEngine.hasTarget(a, p, i.isMastered(p))) { SkillUtil.fail(p, SkillMsg.t("kit.nofoe", "No foe in sight for %s.", a.name())); return; }   // checked before paying: no price for nothing
        if (!NUSkill.pay(i, p, mode, KitRules.cost(a, NUConfig.KIT_COST_SCALE.get()))) return;
        boolean mastered = i.isMastered(p);
        if (!KitEngine.cast(a, p, null, null, NUConfig.KIT_BASE_DAMAGE.get(), KitRules.rankMult(kit, row), NUSkill.masteryFrac(i), i, mastered, kit.rgb())) return;
        NUSkill.cooldown(i, mode, KitRules.cooldownTicks(a, mastered));
        NUSkill.grow(i, p, 1);
    }

    static void toggledOn(Kit kit, Row row, ManasSkillInstance i, LivingEntity e) {
        if (!(e instanceof ServerPlayer p)) return;
        if (!NUConfig.KIT_ENABLED.get()) { i.setToggled(false); return; }
        p.displayClientMessage(Component.translatableWithFallback("anime_multiverse.skill.msg.kit.on", "%s: awake.", row.name()).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
        try {
            VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.SPIRIT_AURA, p, p.position(), kit.rgb() | 0xFF000000, 30, 1.0f);
        } catch (RuntimeException | LinkageError ignored) {
            // cosmetic only
        }
    }

    static void toggledOff(Row row, LivingEntity e) {
        if (e instanceof ServerPlayer p) p.displayClientMessage(Component.translatableWithFallback("anime_multiverse.skill.msg.kit.off_toggle", "%s: at rest.", row.name()).withStyle(ChatFormatting.GRAY), true);
    }

    /** One pass a second of the row's passives for a toggled-on player, with the upkeep. */
    static void tick(Row row, ManasSkillInstance i, LivingEntity e) {
        if (!i.isToggled() || !(e instanceof ServerPlayer p) || !p.isAlive() || p.tickCount % KitRules.PASSIVE_PERIOD != 0) return;
        if (!NUConfig.KIT_ENABLED.get()) return;
        boolean mastered = i.isMastered(p);
        double upkeep = KitRules.drain(row.passives().size(), NUConfig.KIT_DRAIN.get(), NUConfig.KIT_COST_SCALE.get(), mastered);
        if (upkeep > 0 && !p.isCreative() && !NUSkill.charge(i, p, 0, upkeep)) {
            i.setToggled(false);
            i.markDirty();
            toggledOff(row, p);
            return;
        }
        KitEngine.passives(p, null, row, mastered);
    }
}
