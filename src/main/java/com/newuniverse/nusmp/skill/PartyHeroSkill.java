package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Allen's party (pack file 6), first two heroes' extra skills. The party system works only with Hell Mode on for now (owner): every press asks the server setting summonerHellMode first.
 * Krena, Limit Break: +25 % damage and speed for 10 s, then 5 s of weakness. Dogora, Full Might: the next hit x3, costs 20 % of the player's health (never kills).
 * One class, one hero per skill id; state lives in the player's data (by UUID through the player object), nothing ticks. Cost: one cooldown and a few NBT numbers per player.
 */
public class PartyHeroSkill extends NUSkill {
    public enum Hero { KRENA, DOGORA }

    static final String K_LIMIT_UNTIL = "nusmp_limit_until", K_LIMIT_WEAK = "nusmp_limit_weak", K_MIGHT = "nusmp_full_might";
    static final SkillText KRENA = SkillText.of("limit_break", "Limit Break",
            "Krena's extra skill. For ten seconds you hit 25 % harder and move faster, then five seconds of weakness. Party skills work with Hell Mode on.");
    static final SkillText DOGORA = SkillText.of("full_might", "Full Might",
            "Dogora's extra skill. Your next hit lands three times as hard; it costs a fifth of your health (it can never kill you). Party skills work with Hell Mode on.");

    private final Hero hero;

    public PartyHeroSkill(Hero hero) { super(SkillType.EXTRA, hero == Hero.KRENA ? KRENA : DOGORA, false); this.hero = hero; }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int slot, int mode) {
        if (!(entity instanceof ServerPlayer p) || !p.isAlive()) return;
        if (!NUConfig.summonerHellMode()) { SkillUtil.fail(p, SkillMsg.t("party.off", "Party skills work only while Hell Mode is on.")); return; }
        if (instance.onCoolDown(mode)) { SkillUtil.fail(p, SkillMsg.t("party.cooldown", "Still recovering.")); return; }
        if (!pay(instance, p, mode, 60.0)) return;
        long now = p.level().getGameTime();
        if (hero == Hero.KRENA) {
            p.getPersistentData().putLong(K_LIMIT_UNTIL, now + 200);
            p.getPersistentData().putLong(K_LIMIT_WEAK, now + 300);
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1, false, false));
            cooldown(instance, mode, 20 * 60);
        } else {
            float cost = Math.min(p.getMaxHealth() * 0.2f, p.getHealth() - 1.0f);
            if (cost > 0) p.setHealth(p.getHealth() - cost);
            p.getPersistentData().putBoolean(K_MIGHT, true);
            cooldown(instance, mode, 20 * 30);
        }
        SkillUtil.castVfx(p, hero == Hero.KRENA ? 0xFF66CCFF : 0xFFFF6A2A);
        grow(instance, p, 0.5);
    }

    /** Hits by a party hero go through here: Limit Break adds 25 % (and 5 s of weakness after), Full Might triples one hit. */
    public static void onOutgoingDamage(LivingIncomingDamageEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || p.level().isClientSide) return;
        var d = p.getPersistentData();
        if (d.isEmpty() || !(d.contains(K_LIMIT_UNTIL) || d.contains(K_MIGHT))) return;       // the cheap exit
        long now = p.level().getGameTime();
        if (d.getBoolean(K_MIGHT)) { d.remove(K_MIGHT); e.setAmount(e.getAmount() * 3.0f); }
        if (now < d.getLong(K_LIMIT_UNTIL)) e.setAmount(e.getAmount() * 1.25f);
        else if (now < d.getLong(K_LIMIT_WEAK)) e.setAmount(e.getAmount() * 0.75f);
    }

    /** Admin: forget every buff (used by /multiverse summoner ready). */
    public static void clear(ServerPlayer p) { p.getPersistentData().remove(K_LIMIT_UNTIL); p.getPersistentData().remove(K_LIMIT_WEAK); p.getPersistentData().remove(K_MIGHT); }
}
