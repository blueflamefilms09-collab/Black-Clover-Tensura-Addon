package com.newuniverse.nusmp.book;

import com.newuniverse.nusmp.blackclover.GrimoirePages;
import com.newuniverse.nusmp.book.pages15.Pages15Kit;
import com.newuniverse.nusmp.book.pages15.Pages15Rules.Tier;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.vfx.VfxShape;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Locale;

/**
 * Reinforcement as spells you craft (owner: no longer a grimoire magic). Four metals, iron up to Hihi'irokane; each is a page crafted at a table, and using it writes that buff spell into the player's own
 * grimoire. The four pages sit last in every grimoire, so no mode number moves, and show only for a player who wrote them. What a player knows is a bit mask in their own saved data, so it stays through
 * death and a change of magic; the client reads a copy from the grimoire's skill instance. The buffs and their numbers are four pages of the old Reinforcement grimoire, unchanged.
 */
public final class CraftedSpells {
    private CraftedSpells() {}

    public enum Metal {
        IRON, MAGISTEEL, ADAMANTITE, HIHIIROKANE;

        public String key() { return name().toLowerCase(Locale.ROOT); }
        public String pageId() { return "reinforce_" + key(); }
        public String itemId() { return "reinforcement_page_" + key(); }
        int bit() { return 1 << ordinal(); }
    }

    private static final String KEY = "nusmp_crafted_spells", UI = "CraftedSpells";

    /** The pages as every grimoire appends them (always present; {@link #usable} hides them). */
    public static List<BookPage> pages() {
        return List.of(
                Pages15Kit.starter(Metal.IRON.pageId(), "Iron Reinforcement", Pages15Kit.empower(Tier.STARTER, 160, false, VfxShape.SPIRIT_AURA,
                        () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160, 1), () -> new MobEffectInstance(MobEffects.JUMP, 160, 1))).withCooldown(200),
                Pages15Kit.mid(Metal.MAGISTEEL.pageId(), "Magisteel Reinforcement", Pages15Kit.empower(Tier.MID, 200, false, VfxShape.SPIRIT_AURA,
                        () -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 1))).withCooldown(360),
                Pages15Kit.mid(Metal.ADAMANTITE.pageId(), "Adamantite Reinforcement", Pages15Kit.empower(Tier.MID, 220, true, VfxShape.SPIRIT_AURA,
                        () -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 220, 0), () -> new MobEffectInstance(MobEffects.ABSORPTION, 220, 0))).withCooldown(400),
                Pages15Kit.signature(Metal.HIHIIROKANE.pageId(), "Hihi'irokane Reinforcement", Pages15Kit.empower(Tier.SIGNATURE, 280, false, VfxShape.SPIRIT_AURA,
                        () -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 280, 1), () -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 280, 1),
                        () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 280, 0))).withCooldown(1200).withAnim("up"));
    }

    private static Metal of(String pageId) {
        for (Metal m : Metal.values()) if (m.pageId().equals(pageId)) return m;
        return null;
    }

    public static boolean isPage(String pageId) { return of(pageId) != null; }

    /** How many of a book's last pages are these (the checks of the pages before them look past them). */
    public static int tailCount(List<BookPage> pages) { return !pages.isEmpty() && isPage(pages.getLast().id()) ? Metal.values().length : 0; }

    /** Server: what the player wrote. Client (and a menu): the copy in the grimoire's instance. */
    public static boolean usable(ManasSkillInstance i, LivingEntity e, String pageId) {
        Metal m = of(pageId);
        int mask = e instanceof ServerPlayer p ? mask(p) : i == null ? 0 : i.getOrCreateTag().getInt(UI);
        return m != null && (mask & m.bit()) != 0;
    }

    private static int mask(ServerPlayer p) { return p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getInt(KEY); }

    /** 0 to 4: how many of the spells the player has written. */
    public static int count(ServerPlayer p) { return Integer.bitCount(mask(p)); }

    /** Adds or takes away one spell (null = all four). False when nothing changed. */
    public static boolean set(ServerPlayer p, Metal metal, boolean known) {
        int bits = metal == null ? (1 << Metal.values().length) - 1 : metal.bit(), old = mask(p), now = known ? old | bits : old & ~bits;
        if (now == old) return false;
        CompoundTag root = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        root.putInt(KEY, now);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, root);
        for (ManasSkillInstance i : List.copyOf(SkillAPI.getSkillsFrom(p).getLearnedSkills())) if (i.getSkill() instanceof GrimoireBook) sync(i, p);
        return true;
    }

    /** Copies what the player knows into the instance the client has; only a change is sent. */
    static void sync(ManasSkillInstance i, ServerPlayer p) {
        CompoundTag t = i.getOrCreateTag();
        if (t.getInt(UI) == mask(p)) return;
        t.putInt(UI, mask(p));
        i.markDirty();
    }

    /** The crafted page: using it writes the spell into the grimoire. */
    public static final class PageItem extends Item {
        private final Metal metal;

        public PageItem(Properties props, Metal metal) { super(props); this.metal = metal; }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (level.isClientSide || !(player instanceof ServerPlayer p)) return InteractionResultHolder.pass(stack);
            if (GrimoirePages.grimoireOf(p).isEmpty()) return refuse(p, stack, "no_grimoire");
            if (!set(p, metal, true)) return refuse(p, stack, "known");
            stack.shrink(1);
            level.playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1f, 0.9f);
            level.playSound(null, p.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.7f, 1.1f);
            p.sendSystemMessage(Component.translatable("anime_multiverse.crafted_spell.written", Component.translatable("anime_multiverse.crafted_spell." + metal.key())).withStyle(ChatFormatting.GOLD));
            NusmpEvents.fire(p, "spell.crafted", metal.key());
            return InteractionResultHolder.sidedSuccess(stack, false);
        }

        private static InteractionResultHolder<ItemStack> refuse(ServerPlayer p, ItemStack stack, String why) {
            p.displayClientMessage(Component.translatable("anime_multiverse.crafted_spell." + why).withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(stack);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.translatable("anime_multiverse.crafted_spell." + metal.key() + ".desc").withStyle(ChatFormatting.GOLD));
            tip.add(Component.translatable("anime_multiverse.crafted_spell.use").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
