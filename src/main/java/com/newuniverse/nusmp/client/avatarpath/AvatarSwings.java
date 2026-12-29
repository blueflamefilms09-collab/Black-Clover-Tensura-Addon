package com.newuniverse.nusmp.client.avatarpath;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;

/**
 * Better Combat's own attack animations on an avatar: it is drawn as a player, so the mod's player animations fit it. Reached by name, because Better Combat is optional;
 * without it, with a weapon it does not know, or if anything about it changed, the avatar swings the regular way. Looks only.
 */
final class AvatarSwings {
    private AvatarSwings() {}

    private static boolean ready, off;
    private static Method attributes, attacks, twoHanded, animation, upswing, hand, play, stack, tick, layer;

    private static boolean on() {
        if (off || !AvatarLookConfig.betterCombat()) return false;
        if (ready) return true;
        if (!ModList.get().isLoaded("bettercombat")) { off = true; return false; }
        try {
            Class<?> weapon = Class.forName("net.bettercombat.api.WeaponAttributes"), attack = Class.forName("net.bettercombat.api.WeaponAttributes$Attack"), hands = Class.forName("net.bettercombat.logic.AnimatedHand");
            attributes = Class.forName("net.bettercombat.logic.WeaponRegistry").getMethod("getAttributes", ItemStack.class);
            attacks = weapon.getMethod("attacks");
            twoHanded = weapon.getMethod("isTwoHanded");
            animation = attack.getMethod("animation");
            upswing = attack.getMethod("upswing");
            hand = hands.getMethod("from", boolean.class, boolean.class);
            play = Class.forName("net.bettercombat.client.animation.PlayerAttackAnimatable").getMethod("playAttackAnimation", String.class, hands, float.class, float.class);
            stack = Class.forName("dev.kosmx.playerAnim.impl.IAnimatedPlayer").getMethod("getAnimationStack");
            Class<?> layers = Class.forName("dev.kosmx.playerAnim.api.layered.AnimationStack");
            tick = layers.getMethod("tick");
            layer = layers.getMethod("addAnimLayer", int.class, Class.forName("dev.kosmx.playerAnim.api.layered.IAnimation"));
            ready = true;
        } catch (ReflectiveOperationException | LinkageError e) {
            fail(e);
        }
        return ready;
    }

    private static void fail(Throwable e) {
        off = true;
        LoggerFactory.getLogger(AvatarSwings.class).warn("Better Combat could not be asked for its animations; avatars swing the regular way", e);
    }

    /** A player inside an avatar's body: whatever animation the player plays, the body plays. */
    static void share(AvatarPuppet puppet, LivingEntity source) {
        if (!(source instanceof AbstractClientPlayer) || !on()) return;
        try { layer.invoke(stack.invoke(puppet), 3000, stack.invoke(source)); } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { fail(e); }
    }

    /** Once per tick of the body. {@code starts}: it began a blow in this tick, its {@code count}th. True while the blow is Better Combat's. */
    static boolean step(AvatarPuppet puppet, LivingEntity source, boolean starts, int count) {
        if (source instanceof AbstractClientPlayer || !on()) return false;
        try {
            tick.invoke(stack.invoke(puppet));
            if (!starts) return true;
            Object weapon = attributes.invoke(null, source.getMainHandItem());
            Object[] list = weapon == null ? null : (Object[]) attacks.invoke(weapon);
            if (list == null || list.length == 0) return false;
            Object attack = list[Math.floorMod(count, list.length)];
            boolean both = (boolean) twoHanded.invoke(weapon);
            play.invoke(puppet, animation.invoke(attack), hand.invoke(null, false, both), both ? 18f : 13f, (float) Math.clamp((double) upswing.invoke(attack) * 0.5, 0.1, 0.9));
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            fail(e);
            return false;
        }
    }
}
