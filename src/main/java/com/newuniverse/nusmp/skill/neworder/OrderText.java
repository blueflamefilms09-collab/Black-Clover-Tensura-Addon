package com.newuniverse.nusmp.skill.neworder;

import com.newuniverse.nusmp.skill.neworder.OrderRules.Rule;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;

/** The words of New Order that both sides need: what a rule gives, with the real numbers of this player and this server. */
public final class OrderText {
    private OrderText() {}

    /** How long a rule stands for this owner, in seconds; 0 = until dropped. */
    public static int seconds(Rule r, boolean themis, double mastery) {
        return (r == Rule.WEAPON && OrderConfig.flagSwords() ? OrderRules.swordTicks(themis, mastery) : OrderRules.ticks(r, themis, mastery, false)) / 20;
    }

    public static MutableComponent gives(Rule r, int shape, boolean themis, double mastery) {
        if (r == Rule.BIND && !OrderConfig.bindChains()) return Component.translatableWithFallback("anime_multiverse.neworder.gives.bind.waits", "if it moves, it is held for %s s", OrderRules.BIND_HOLD_TICKS / 20);
        if (r == Rule.FOOTING && OrderRules.flies(themis, mastery)) return Component.translatableWithFallback("anime_multiverse.neworder.gives.footing.flies", "walk on air, or press jump twice to fly; sneak to come down. No fall damage");
        if (r == Rule.WEAPON && !OrderConfig.flagSwords()) return Component.translatableWithFallback("anime_multiverse.neworder.gives.weapon.echo", "each hit with the weapon you hold now strikes a second time");
        return Component.translatableWithFallback("anime_multiverse.neworder.gives." + r.id() + OrderRules.tail(r, shape), OrderRules.gives(r, shape),
                OrderRules.numbers(r, shape, themis, mastery, OrderConfig.bodyPower(), OrderConfig.bodyGear()));
    }
}
