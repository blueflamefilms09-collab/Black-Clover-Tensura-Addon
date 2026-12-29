package com.newuniverse.nusmp.book;

import com.newuniverse.nusmp.antimagic.AntiMagic;
import com.newuniverse.nusmp.antimagic.AntiMagicAura;
import com.newuniverse.nusmp.antimagic.AntiMagicCosts;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.blackclover.ModeArmor;
import com.newuniverse.nusmp.item.MagicWeaponItem;
import com.newuniverse.nusmp.item.NUItems;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.network.api.util.Changeable;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.damage.TensuraDamageTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Anti-Magic (Liebe / Asta), 0.48: one skill. The Anti-Magic Spirit Lord used to be a second Unique skill that showed up as its own
 * ability; it is now a progression state of this grimoire (the owner's fix), and old Spirit Lords are folded in on their next login
 * (their Anti-Magic Power and awakening carry over, the separate skill is removed).
 * <ul>
 *   <li><b>From the start:</b> the Demon-Slayer Sword (Genesis-grade, see item.DemonSlayerSwordItem); Anti-Magic Power (AMP), now only a
 *       stat, gathers from magic that hits you, demon-sword hits and slowly over time (stored on this grimoire).</li>
 *   <li><b>Mastered - the Anti-Magic Lord awakens</b> (or an admin's {@code /multiverse grimoire awaken_anti}): physique (+15% attack,
 *       knockback resistance, 30% less magic damage, absorbed as AMP, half fall damage), Demon-Dweller, Demon-Destroyer and
 *       Demon-Slasher, and the Black Asta page becomes the sustained Black Form toggle (no magic reaches you, +25% damage, speed;
 *       drains 1.5% of your max Aura a second).</li>
 * </ul>
 * Page ids and order are those of the old Anti-Magic book, so unlocks and mastery carry over. No magicule costs.
 * <p><b>1.94.0: Anti-Magic runs on Tensura Aura, not on the AMP bar.</b> Every page costs a fraction of the max Aura
 * ({@link AntiMagicCosts}, paid through {@link EnergyBridge#aura}: magicules when the Aura is short, free in creative), the
 * Black Form toggle costs Aura to start and Aura every second, and it ends cleanly (with a message) when the Aura runs out.
 * AMP is only an accumulated stat now: it still gathers and is still stored, but it pays and gates nothing.</p>
 */
public class AntiMagicBook extends ElementBook {
    static final String K_LORD = "Lord", K_FORM = "BlackForm", K_VERSION = "AuraVer";
    private static final ResourceLocation PHYS_DMG = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "anti_magic_physique");
    private static final ResourceLocation PHYS_KB = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "anti_magic_knockback");
    private static final ResourceLocation FORM_DMG = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "black_form");

    public AntiMagicBook() {
        super(MagicType.ANTI_MAGIC, 0xFF2A0A30, TensuraDamageTypes.MAGIC_GENERIC, List.of(
                new BookPage("demon_slayer_slash", "Black Slash", "Demon-Dweller Sword: Black Slash", 0, 0, 80,
                        paid("demon_slayer_slash", "loose the Black Slash", CanonSpells::blackSlash))
                        .withWeapon(com.newuniverse.nusmp.item.WeaponMagicHelper.GREATSWORDS),
                new BookPage("black_divider", "Black Divider", "Demon-Slayer Sword: Black Divider", 0, 0, 160,
                        paid("black_divider", "swing the Black Divider", CanonSpells::blackDivider))
                        .withWeapon(com.newuniverse.nusmp.item.WeaponMagicHelper.GREATSWORDS),
                new BookPage("black_meteorite", "Black Meteorite", "Black Meteorite", 0, 0, 300,
                        paid("black_meteorite", "charge with Black Meteorite", CanonSpells::blackMeteorite)),
                new BookPage("black_hurricane", "Black Hurricane", "Black Hurricane", 0, 0, 300,
                        paid("black_hurricane", "spin the Black Hurricane", CanonSpells::blackHurricane)),
                new BookPage("black_form", "Black Asta", "Black Asta", 0, 0, 0, AntiMagicBook::blackForm),
                new BookPage("bull_thrust", "Bull Thrust", "Bull Thrust", 0, 0, 160,
                        paid("bull_thrust", "charge with Bull Thrust", CanonSpells::bullThrust))
                        .withWeapon(com.newuniverse.nusmp.item.WeaponMagicHelper.GREATSWORDS),
                new BookPage("infinite_slash", "Infinite Slash", "Demon-Slasher Katana: Infinite Slash", 0, 0, 240,
                        paid("infinite_slash", "cut the Infinite Slash", CanonSpells::infiniteSlash))
                        .withWeapon(com.newuniverse.nusmp.item.WeaponMagicHelper.KATANAS),
                new BookPage("infinite_slash_equinox", "Infinite Slash Equinox", "Demon-Slasher Katana: Infinite Slash Equinox", 0, 0, 900,
                        paid("infinite_slash_equinox", "cut the Infinite Slash Equinox", CanonSpells::infiniteSlashEquinox))
                        .withWeapon(com.newuniverse.nusmp.item.WeaponMagicHelper.KATANAS)));
    }

    /**
     * 1.94.0: a page that pays Aura. The price comes from {@link AntiMagicCosts#page}; it is taken before the spell and given back if
     * the spell then reports that nothing happened (so a page that fizzles, for example "No room to strike", costs nothing).
     */
    public static BookPage.Cast paid(String pageId, String what, BookPage.Cast inner) {
        return (book, inst, p, mode) -> {
            double[] before = AntiMagicAura.snapshot(p);
            if (!AntiMagicAura.pay(p, AntiMagicCosts.page(pageId), what)) return false;
            if (inner.cast(book, inst, p, mode)) return true;
            AntiMagicAura.refund(p, before);
            return false;
        };
    }

    public static boolean isLord(ManasSkillInstance i) { return i.getOrCreateTag().getBoolean(K_LORD); }
    public static boolean inBlackForm(ManasSkillInstance i) { return i.getOrCreateTag().getBoolean(K_FORM); }

    /** Awakens the Anti-Magic Lord on this grimoire (mastery, an admin, or an old Spirit Lord folded in). */
    public static void awaken(ServerPlayer p, ManasSkillInstance i, boolean announce) {
        if (isLord(i)) return;
        i.getOrCreateTag().putBoolean(K_LORD, true);
        i.markDirty();
        List<ItemStack> drawn = new java.util.ArrayList<>();
        if (!announce || BladeNeeds.byMastery()) for (Item sword : List.of(NUItems.DEMON_DWELLER.get(), NUItems.DEMON_DESTROYER.get(), NUItems.DEMON_SLASHER_KATANA.get()))
            if (!owns(p, sword) && !BladeNeeds.stored(i, sword)) drawn.add(MagicWeaponItem.bound(sword, p));
        if (!drawn.isEmpty()) com.newuniverse.nusmp.anim.SwordDraw.draw(p, com.newuniverse.nusmp.anim.SwordDraw.ANTI_MAGIC, drawn.toArray(new ItemStack[0]));   // 0.52
        if (announce) {
            p.sendSystemMessage(Component.literal("Your grimoire's devil stirs: you have become the Anti-Magic Lord.").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.BOLD));
            p.sendSystemMessage(Component.literal((BladeNeeds.byMastery() ? "Demon-Dweller, Demon-Destroyer and Demon-Slasher answer you. " : "") + "Black Asta is now your Black Form.").withStyle(ChatFormatting.GRAY));
        }
    }

    static boolean owns(ServerPlayer p, Item item) {
        for (ItemStack s : p.getInventory().items) if (s.is(item) && MagicWeaponItem.usableBy(s, p)) return true;
        for (ItemStack s : p.getInventory().offhand) if (s.is(item) && MagicWeaponItem.usableBy(s, p)) return true;
        return false;
    }

    @Override
    public void onLearnSkill(ManasSkillInstance i, LivingEntity e) {
        super.onLearnSkill(i, e);
        BladeNeeds.openFirst(this, i);
        if (e instanceof ServerPlayer p && !owns(p, NUItems.DEMON_SLAYER.get())) {
            com.newuniverse.nusmp.anim.SwordDraw.draw(p, com.newuniverse.nusmp.anim.SwordDraw.ANTI_MAGIC, MagicWeaponItem.bound(NUItems.DEMON_SLAYER.get(), p));   // 0.52
            p.sendSystemMessage(Component.literal("Your grimoire opens - a demon's sword falls into your hand.").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.BOLD));
        }
    }

    @Override
    public void onSkillMastered(ManasSkillInstance i, LivingEntity e) {
        super.onSkillMastered(i, e);
        if (e instanceof ServerPlayer p) awaken(p, i, true);
    }

    @Override
    public void onForgetSkill(ManasSkillInstance i, LivingEntity e) {
        super.onForgetSkill(i, e);
        physique(e, false);
        modifier(e, Attributes.ATTACK_DAMAGE, FORM_DMG, 0, false);
        if (e instanceof ServerPlayer p && inBlackForm(i)) AstaUnion.stopLook(p);
        if (e instanceof ServerPlayer p) AstaUnion.onForget(p);
    }

    // ---------------------------------------------------------------- Black Asta / Black Form
    /**
     * Black Asta. Before the Lord awakens: the timed form (30 s, three times a day), paid in Aura. Once awakened: Black Form, a toggle
     * paid in Aura (a start price, then a price every second); recast to end it. No Anti-Magic Power is needed any more.
     */
    static boolean blackForm(GrimoireBook b, ManasSkillInstance i, ServerPlayer p, int mode) {
        if (!inBlackForm(i) && AstaUnion.refuse(p, i)) return false;
        if (!isLord(i)) {
            double[] before = AntiMagicAura.snapshot(p);
            if (!AntiMagicAura.pay(p, AntiMagicCosts.page("black_form"), "take Black Asta")) return false;
            if (!CanonSpells.blackAsta(b, i, p, mode)) { AntiMagicAura.refund(p, before); return false; }
            i.setCoolDown(com.newuniverse.nusmp.NUSMP.ticksToSeconds((int) (1200 * com.newuniverse.nusmp.NUGameRules.spellCooldown(p.level()))), mode);
            return true;
        }
        if (inBlackForm(i)) { setForm(p, i, false); return true; }
        if (DevilFormLimit.refuse(p)) return false;                                     // 1.99.0: the aftermath of a union that broke at the time limit
        if (com.newuniverse.nusmp.devil.DevilContracts.refuseOldUnion(p)) return false;   // 3.48.0: not inside the Devil Union of the Devil Contract system
        if (!AntiMagicAura.pay(p, AntiMagicCosts.FORM_START, "hold Black Form")) return false;
        setForm(p, i, true);
        return true;
    }

    public static void setForm(ServerPlayer p, ManasSkillInstance i, boolean on) {
        i.getOrCreateTag().putBoolean(K_FORM, on);
        i.markDirty();
        if (on) {
            DevilFormLimit.begin(p);                                                    // 1.99.0: the union has a strict time limit (book.DevilFormLimit)
            p.displayClientMessage(Component.literal("Black Form.").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.BOLD), true);
            ModeArmor.start(p, AstaUnion.look(p, i), 45);
            VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.SPIRIT_AURA, p, p.position().add(0, 1, 0), 0xFF1A1018, 60, 1.4f);
            VfxSpawn.send(p.serverLevel(), VfxShape.ANTI_MAGIC_SLASH, p.getEyePosition(), p.getEyePosition().add(p.getViewVector(1f).scale(3)), 0xFF2A0A30, 18, 2.0f);
        } else {
            DevilFormLimit.clear(p);
            modifier(p, Attributes.ATTACK_DAMAGE, FORM_DMG, 0, false);
            AstaUnion.stopLook(p);
        }
    }

    // ---------------------------------------------------------------- the Lord's body
    private static void modifier(LivingEntity e, Holder<Attribute> a, ResourceLocation id, double v, boolean on) {
        var inst = e.getAttribute(a);
        if (inst == null) return;
        if (on && !inst.hasModifier(id)) inst.addTransientModifier(new AttributeModifier(id, v, a == Attributes.KNOCKBACK_RESISTANCE
                ? AttributeModifier.Operation.ADD_VALUE : AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        if (!on && inst.hasModifier(id)) inst.removeModifier(id);
    }

    static void physique(LivingEntity e, boolean on) {
        modifier(e, Attributes.ATTACK_DAMAGE, PHYS_DMG, 0.15, on);
        modifier(e, Attributes.KNOCKBACK_RESISTANCE, PHYS_KB, 0.3, on);
    }

    @Override
    protected void tickBook(ManasSkillInstance i, ServerPlayer p) {
        super.tickBook(i, p);
        migrate(i, false);
        BladeNeeds.openFirst(this, i);
        boolean lord = isLord(i);
        physique(p, lord);
        AstaUnion.tick(p, i);
        upkeepForm(i, p, lord);
    }

    /**
     * 1.94.0: stored Anti-Magic data from before the Aura change (a Lord with AMP, perhaps in Black Form) keeps everything it had; only
     * the data version is stamped. See {@link AntiMagicCosts#migrate}. {@code legacySkill} is true when an old Lord skill is folded in.
     */
    public static void migrate(ManasSkillInstance i, boolean legacySkill) {
        var tag = i.getOrCreateTag();
        if (tag.getInt(K_VERSION) >= AntiMagicCosts.DATA_VERSION && !legacySkill) return;
        var out = AntiMagicCosts.migrate(new AntiMagicCosts.Stored(tag.getBoolean(K_LORD), tag.getBoolean(K_FORM), tag.getInt("AMP"), tag.getInt(K_VERSION)), legacySkill);
        tag.putBoolean(K_LORD, out.lord());
        tag.putBoolean(K_FORM, out.form());
        tag.putInt("AMP", out.amp());
        tag.putInt(K_VERSION, out.version());
        i.markDirty();
    }

    /**
     * The once-a-second upkeep of Black Form, paid in Aura. Resting (no form, or a form without the Lord): AMP gathers slowly as a stat.
     * In the form: one second of Aura is drained; when it cannot be paid the form ends cleanly with a message (and the old brief
     * Weakness of an emptied form). Returns true while the form is held after this second.
     */
    static boolean upkeepForm(ManasSkillInstance i, ServerPlayer p, boolean lord) {
        if (!inBlackForm(i) || !lord) {
            if (inBlackForm(i)) setForm(p, i, false);
            AntiMagic.setAmp(i, AntiMagic.amp(i) + 5);                       // the AMP stat gathers slowly while the form rests
            return false;
        }
        if (!AntiMagicAura.drain(p, AntiMagicCosts.FORM_DRAIN)) {
            setForm(p, i, false);
            p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
            p.displayClientMessage(Component.literal("Your aura gives out. Black Form ends.").withStyle(ChatFormatting.GRAY), true);
            return false;
        }
        if (DevilFormLimit.expired(p)) {                                                // 1.99.0: the strict time limit: the union shatters and the user pays with muscle pain
            setForm(p, i, false);
            DevilFormLimit.shatter(p);
            return false;
        }
        if (AstaUnion.isLook(ModeArmor.active(p)) || ModeArmor.active(p) == ModeArmor.Mode.NONE) ModeArmor.start(p, AstaUnion.look(p, i), 45);
        modifier(p, Attributes.ATTACK_DAMAGE, FORM_DMG, 0.25 * AstaUnion.damage(p, i), true);
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 1, false, false));
        if (p.tickCount % 60 < 20) VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.SPIRIT_AURA, p, p.position().add(0, 1, 0), 0xFF1A1018, 62, 1.4f);
        p.displayClientMessage(Component.literal("Black Form - Aura " + Math.round(AntiMagicAura.share(p) * 100) + "%").withStyle(ChatFormatting.DARK_GRAY), true);
        return true;
    }

    /** Black Form: magic does not reach you at all (it feeds your AMP). */
    @Override
    public boolean onBeingDamaged(ManasSkillInstance i, LivingEntity e, DamageSource s, float amount) {
        if (isLord(i) && inBlackForm(i) && AntiMagic.isMagic(s)) {
            AntiMagic.setAmp(i, AntiMagic.amp(i) + (int) (amount * 5));
            return false;
        }
        return super.onBeingDamaged(i, e, s, amount);
    }

    /** The Lord's physique: 30% less magic damage (absorbed as AMP), half fall damage. AMP gathers from magic hits either way. */
    @Override
    public boolean onTakenDamage(ManasSkillInstance i, LivingEntity owner, DamageSource s, Changeable<Float> amount) {
        boolean r = super.onTakenDamage(i, owner, s, amount);
        if (AntiMagic.isMagic(s)) {
            AntiMagic.setAmp(i, AntiMagic.amp(i) + (int) (amount.get() * 5));
            if (isLord(i)) amount.set(amount.get() * 0.7f);
        }
        if (isLord(i) && s.is(DamageTypeTags.IS_FALL)) amount.set(amount.get() * 0.5f);
        return r;
    }
}
