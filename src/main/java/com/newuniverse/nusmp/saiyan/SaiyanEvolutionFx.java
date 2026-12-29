package com.newuniverse.nusmp.saiyan;

import com.newuniverse.nusmp.particle.fx.Fx;
import com.newuniverse.nusmp.particle.fx.FxSlot;
import com.newuniverse.nusmp.particle.fx.FxThemes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.List;

/**
 * Why (5.11.0, owner: "do the forms as actual evolutions you have to go up to"): the moment a Saiyan evolves. A form is already earned by stats, training and the mastery of the form before it
 * ({@link SaiyanForms#missing}) and the race stage by {@link SaiyanRaceRules}; until now the only sign was one chat line. Now each evolution is an event: a title on the screen with the new form's or
 * stage's name, a thunder and level-up sound, a burst of motes in the form's colour, and, for a form, a line naming the forms that evolve out of it and what each still needs ({@link SaiyanForms#childrenOf}).
 *
 * <p>Server only, vanilla packets only (title, subtitle, sound, the Fx motes through their budgets). Cost: it runs once per evolution of one player (a handful in a whole career), one title packet
 * triple, one sound, one mote burst capped by the Fx budgets; nothing per tick, nothing stored.
 */
final class SaiyanEvolutionFx {
    private SaiyanEvolutionFx() {}

    /** A form was just unlocked: the title, the sound, the burst and the next steps. */
    static void form(ServerPlayer p, SaiyanForms.Form f, SaiyanForms.Progress pr, double minBpOf) {
        burst(p, Component.translatable("anime_multiverse.saiyan.evolve.form"), Component.translatable(f.key()), f.rgb());
        List<SaiyanForms.Form> next = SaiyanForms.childrenOf(f.id());
        if (next.isEmpty()) return;
        MutableComponent line = Component.translatable("anime_multiverse.saiyan.evolve.next");
        for (SaiyanForms.Form n : next) {
            List<String> miss = SaiyanForms.missing(n, SaiyanConfig.formMinBp(n), pr);
            line.append(Component.literal(" ")).append(Component.translatable(n.key()));
            if (!miss.isEmpty()) line.append(Component.literal(" (" + String.join(", ", miss.subList(0, Math.min(2, miss.size()))) + ")"));
            line.append(Component.literal(";"));
        }
        p.displayClientMessage(line, false);
    }

    /** The race rose to {@code stage}. */
    static void stage(ServerPlayer p, int stage) {
        burst(p, Component.translatable("anime_multiverse.saiyan.evolve.race"), Component.translatable(SaiyanRaceRules.nameKey(stage)), 0xFFFFD020);
    }

    private static void burst(ServerPlayer p, Component title, Component sub, int rgb) {
        p.connection.send(new ClientboundSetTitlesAnimationPacket(8, 50, 20));
        p.connection.send(new ClientboundSetTitleTextPacket(title));
        p.connection.send(new ClientboundSetSubtitleTextPacket(sub));
        p.serverLevel().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.5f, 1.5f);
        p.serverLevel().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8f, 0.8f);
        Fx.sprayTinted(p.serverLevel(), FxThemes.SKILL_KI, FxSlot.MOTE, rgb & 0xFFFFFF, 1.2f, p.getX(), p.getY() + 1.0, p.getZ(), 24, 0.6, 1.0, 0.6, 0.12);
    }
}
