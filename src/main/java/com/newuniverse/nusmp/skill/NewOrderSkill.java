package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.neworder.OrderConfig;
import com.newuniverse.nusmp.skill.neworder.OrderNet;
import com.newuniverse.nusmp.skill.neworder.OrderRules;
import com.newuniverse.nusmp.skill.neworder.OrderText;
import com.newuniverse.nusmp.skill.neworder.OrderRules.Rule;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * New Order (Unique, docs/new_order.md): touch a thing, name it, and set one rule on it. Two rules may stand; a third needs one of them dropped. Each rule is one mode of the wheel: hold the key for one
 * second to speak it, sneak and press to drop it, tap to change its shape (the four Bodies). Everything is decided on the server in {@link NewOrderRuntime}; this class only hands the key over.
 */
public class NewOrderSkill extends NUSkill {
    static final SkillText TEXT = SkillText.of("new_order", "New Order",
            "Unique. Touch a thing, say its name and give it a rule. HOLD the skill key for one full second to set a rule; a short tap only changes its shape. Sneak and press to drop it. Two rules can stand at once. The first ability opens the Rule Wheel. Always: half fall damage and knockback. Toggle: names over foes.");

    private static final String SHAPE = "OrderShape_", SPOKEN = "OrderSpoken";
    private static final int TAP_TICKS = 6;

    public NewOrderSkill() { super(SkillType.UNIQUE, TEXT, false); }

    protected NewOrderSkill(SkillType type, SkillText text, boolean ultimate) { super(type, text, ultimate); }

    boolean themis() { return false; }

    /** Mode 0, the first ability, opens the Rule Wheel; mode m speaks rule m - 1. */
    @Override public int getModes(ManasSkillInstance i) { return (themis() ? Rule.values().length : OrderRules.NEW_ORDER_MODES) + 1; }

    @Override
    public int nextMode(LivingEntity e, ManasSkillInstance i, int mode, boolean reverse) { return OrderRules.nextKey(mode, reverse, themis(), masteryFrac(i)); }

    @Override public String getModeId(ManasSkillInstance i, int mode) { return "neworder." + (mode == 0 ? "wheel" : OrderRules.rule(mode - 1).id()); }

    @Override
    public Component getModeName(ManasSkillInstance i, int mode) {
        if (mode == 0) return Component.translatableWithFallback("anime_multiverse.skill.mode.neworder.wheel", "Rule Wheel");
        Rule r = OrderRules.rule(mode - 1);
        Component name = Component.translatableWithFallback("anime_multiverse.skill.mode.neworder." + r.id(), r.title);
        String[] shapes = OrderRules.shapes(r);
        return shapes.length == 0 ? name : name.copy().append(": ").append(shapeName(r, shape(i, r)));
    }

    public final boolean isThemis() { return themis(); }

    public static int shape(ManasSkillInstance i, Rule r) {
        var tag = i.getTag();
        int n = OrderRules.shapes(r).length;
        return tag == null || n == 0 ? 0 : Math.floorMod(tag.getInt(SHAPE + r.id()), n);
    }

    static void turn(ManasSkillInstance i, Rule r, int shape) {
        i.getOrCreateTag().putInt(SHAPE + r.id(), shape);
        i.markDirty();
    }

    public static Component shapeName(Rule r, int shape) {
        return SkillMsg.mode("neworder." + r.id() + OrderRules.tail(r, shape), OrderRules.shapes(r)[shape]);
    }

    @Override
    public void onPressed(ManasSkillInstance i, LivingEntity e, int key, int mode) {
        if (!(e instanceof ServerPlayer p) || !p.isAlive()) return;
        i.getOrCreateTag().putBoolean(SPOKEN, false);
        if (!OrderConfig.enabled(p.level())) { SkillUtil.fail(p, SkillMsg.t("neworder.off", "New Order is switched off on this server.")); return; }
        if (mode == 0) {                                                        // the client opens its own screen; rule -1 = the wheel
            i.getOrCreateTag().putBoolean(SPOKEN, true);
            OrderNet.toClient(p, new OrderNet.Full(-1));
            return;
        }
        Rule r = OrderRules.rule(mode - 1);
        if (OrderRules.passive(r)) {
            i.getOrCreateTag().putBoolean(SPOKEN, true);
            SkillUtil.actionbar(p, SkillMsg.t("neworder.always", "%s is always active: nobody can take %s from you.", r.title, getName()).withStyle(ChatFormatting.GOLD));
            return;
        }
        if (p.isShiftKeyDown()) {
            i.getOrCreateTag().putBoolean(SPOKEN, true);                       // this press is used up: holding on must not speak the rule again
            NewOrderRuntime.dropSaid(p, r);
            return;
        }
        if (NewOrderRuntime.standing(p, r)) { SkillUtil.actionbar(p, SkillMsg.t("neworder.stands", "%s already stands. Sneak and press to drop it.", r.title).withStyle(ChatFormatting.GRAY)); return; }
        NewOrderRuntime.speaking(p, r);
    }

    /** Held for one second = spoken. Returning false ends the hold. */
    @Override
    public boolean onHeld(ManasSkillInstance i, LivingEntity e, int heldTicks, int mode) {
        if (mode == 0 || !(e instanceof ServerPlayer p) || !p.isAlive() || !OrderConfig.enabled(p.level())) return false;
        if (heldTicks < OrderRules.SPEAK_TICKS || i.getOrCreateTag().getBoolean(SPOKEN)) return true;
        i.getOrCreateTag().putBoolean(SPOKEN, true);
        if (NewOrderRuntime.set(i, p, OrderRules.rule(mode - 1), mode, themis())) grow(i, p, 1);
        return true;
    }

    /** A tap (not a hold) turns Body, Hazard and World to their next shape; it counts the next time the rule is set. */
    @Override
    public void onRelease(ManasSkillInstance i, LivingEntity e, int heldTicks, int keyNumber, int mode) {
        if (mode == 0 || !(e instanceof ServerPlayer p) || i.getOrCreateTag().getBoolean(SPOKEN) || !OrderConfig.enabled(p.level())) return;
        Rule r = OrderRules.rule(mode - 1);
        if (heldTicks > TAP_TICKS || OrderRules.shapes(r).length == 0) {
            if (heldTicks < OrderRules.SPEAK_TICKS && !NewOrderRuntime.standing(p, r)) SkillUtil.actionbar(p, SkillMsg.t("neworder.hold", "Hold the key for one full second to set %s.", r.title).withStyle(ChatFormatting.YELLOW));
            return;
        }
        i.getOrCreateTag().putInt(SHAPE + r.id(), OrderRules.nextShape(r, shape(i, r), masteryFrac(i)));
        i.markDirty();
        SkillUtil.actionbar(p, SkillMsg.t("neworder.turned", "%s: %s. Hold 1 s to set it.", getModeName(i, mode), OrderText.gives(r, shape(i, r), themis(), masteryFrac(i))).withStyle(ChatFormatting.GOLD));
    }

    /** The toggle passive (names over foes) is drawn by the owner's client from the toggled flag; the true passive (half fall and knockback) is in NewOrderEffects. */
    @Override public boolean canBeToggled(ManasSkillInstance i, LivingEntity e) { return true; }

    @Override
    public void onToggleOn(ManasSkillInstance i, LivingEntity e) {
        if (!(e instanceof ServerPlayer p)) return;
        if (!OrderConfig.enabled(p.level())) { i.setToggled(false); i.markDirty(); return; }
        SkillUtil.actionbar(p, SkillMsg.t("neworder.names_on", "You can read the names of your foes.").withStyle(ChatFormatting.GOLD));
    }

    @Override
    public void onForgetSkill(ManasSkillInstance i, LivingEntity e) {
        super.onForgetSkill(i, e);
        if (e instanceof ServerPlayer p) NewOrderRuntime.end(p);
    }

    /** A New Order that changes hands starts empty: the shapes of its last owner stay behind. */
    @Override
    public void onLearnSkill(ManasSkillInstance i, LivingEntity e) {
        super.onLearnSkill(i, e);
        for (Rule r : Rule.values()) i.getOrCreateTag().remove(SHAPE + r.id());
    }
}
