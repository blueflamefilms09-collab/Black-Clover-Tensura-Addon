package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.neworder.OrderConfig;
import com.newuniverse.nusmp.skill.neworder.OrderRules;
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
            "Unique. Touch a thing, say its name and set a rule on it. Two rules can stand at once; to set another, drop one. Hold the key to speak a rule, sneak and press to drop it, tap to change its shape.");

    private static final String SHAPE = "OrderShape_", SPOKEN = "OrderSpoken";
    private static final int TAP_TICKS = 6;

    public NewOrderSkill() { super(SkillType.UNIQUE, TEXT, false); }

    protected NewOrderSkill(SkillType type, SkillText text, boolean ultimate) { super(type, text, ultimate); }

    boolean themis() { return false; }

    @Override public int getModes(ManasSkillInstance i) { return themis() ? Rule.values().length : OrderRules.NEW_ORDER_MODES; }

    @Override
    public int nextMode(LivingEntity e, ManasSkillInstance i, int mode, boolean reverse) { return OrderRules.next(mode, reverse, themis(), masteryFrac(i)); }

    @Override public String getModeId(ManasSkillInstance i, int mode) { return "neworder." + OrderRules.rule(mode).id(); }

    @Override
    public Component getModeName(ManasSkillInstance i, int mode) {
        Rule r = OrderRules.rule(mode);
        Component name = Component.translatableWithFallback("anime_multiverse.skill.mode.neworder." + r.id(), r.title);
        String[] shapes = OrderRules.shapes(r);
        return shapes.length == 0 ? name : name.copy().append(": ").append(shapeName(r, shape(i, r)));
    }

    public final boolean isThemis() { return themis(); }

    static int shape(ManasSkillInstance i, Rule r) {
        var tag = i.getTag();
        int n = OrderRules.shapes(r).length;
        return tag == null || n == 0 ? 0 : Math.floorMod(tag.getInt(SHAPE + r.id()), n);
    }

    static Component shapeName(Rule r, int shape) {
        String name = OrderRules.shapes(r)[shape];
        return SkillMsg.mode("neworder." + r.id() + "." + name.toLowerCase(java.util.Locale.ROOT).replace(' ', '_'), name);
    }

    @Override
    public void onPressed(ManasSkillInstance i, LivingEntity e, int key, int mode) {
        if (!(e instanceof ServerPlayer p) || !p.isAlive()) return;
        i.getOrCreateTag().putBoolean(SPOKEN, false);
        if (!OrderConfig.enabled(p.level())) { SkillUtil.fail(p, SkillMsg.t("neworder.off", "New Order is switched off on this server.")); return; }
        Rule r = OrderRules.rule(mode);
        if (p.isShiftKeyDown()) {
            i.getOrCreateTag().putBoolean(SPOKEN, true);                       // this press is used up: holding on must not speak the rule again
            if (NewOrderRuntime.drop(p, r)) SkillUtil.actionbar(p, SkillMsg.t("neworder.dropped", "%s no longer stands.", r.title).withStyle(ChatFormatting.GRAY));
            return;
        }
        if (NewOrderRuntime.standing(p, r)) return;
        NewOrderRuntime.speaking(p, r);
    }

    /** Held for one second = spoken. Returning false ends the hold. */
    @Override
    public boolean onHeld(ManasSkillInstance i, LivingEntity e, int heldTicks, int mode) {
        if (!(e instanceof ServerPlayer p) || !p.isAlive() || !OrderConfig.enabled(p.level())) return false;
        if (heldTicks < OrderRules.SPEAK_TICKS || i.getOrCreateTag().getBoolean(SPOKEN)) return true;
        i.getOrCreateTag().putBoolean(SPOKEN, true);
        if (NewOrderRuntime.set(i, p, OrderRules.rule(mode), mode, themis())) grow(i, p, 1);
        return true;
    }

    /** A tap (not a hold) turns Body, Hazard and World to their next shape; it counts the next time the rule is set. */
    @Override
    public void onRelease(ManasSkillInstance i, LivingEntity e, int heldTicks, int keyNumber, int mode) {
        if (!(e instanceof ServerPlayer p) || heldTicks > TAP_TICKS || i.getOrCreateTag().getBoolean(SPOKEN)) return;
        Rule r = OrderRules.rule(mode);
        if (OrderRules.shapes(r).length == 0 || !OrderConfig.enabled(p.level())) return;
        i.getOrCreateTag().putInt(SHAPE + r.id(), OrderRules.nextShape(r, shape(i, r), masteryFrac(i)));
        i.markDirty();
        SkillUtil.actionbar(p, getModeName(i, mode).copy().withStyle(ChatFormatting.GOLD));
    }

    @Override
    public void onForgetSkill(ManasSkillInstance i, LivingEntity e) {
        super.onForgetSkill(i, e);
        if (e instanceof ServerPlayer p) NewOrderRuntime.end(p);
    }

    /** A stolen, traded or copied New Order starts empty: the shapes and the quiet time of its last owner stay behind. */
    @Override
    public void onLearnSkill(ManasSkillInstance i, LivingEntity e) {
        super.onLearnSkill(i, e);
        for (Rule r : Rule.values()) i.getOrCreateTag().remove(SHAPE + r.id());
        i.getOrCreateTag().remove(NewOrderRuntime.QUIET);
    }
}
