package com.newuniverse.nusmp.skillshop;

import com.google.gson.JsonParser;
import com.newuniverse.nusmp.skilltree.item.SkillItems;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.ability.skill.Skill;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Why: pack file 10 ("Skills in the shop"): the witch's Black Market sells the mod's skills, and every skill the mod gets later is in by itself ({@link SkillPool}, rules in data/anime_multiverse/skill_shop/rules.json).
 * Three scrolls exist, one per kind of skill: a plain one (Extra and all other skills), a Unique one and an Ultimate one. The shop line sells the scroll; when it is bought the SERVER rolls which skill it holds
 * from what this player may still buy ({@link SkillPool#mayBuy}) and writes it into the scroll (the legacy data component skill_book_id); if nothing is left the purchase is refused and nothing is charged.
 * Using the scroll asks again, learns the skill with the same helper the mod's other grants use, and is used up only when that worked. Cost: nothing per tick; one registry pass per purchase and per use.
 */
public final class SkillScrollItem extends Item {
    public enum Kind { COMMON, UNIQUE, ULTIMATE }

    private final Kind kind;
    private static volatile SkillPool pool;

    public SkillScrollItem(Properties p, Kind kind) { super(p); this.kind = kind; }

    public Kind kind() { return kind; }

    /** The shop rules, read from the jar the first time they are needed. */
    public static SkillPool pool() {
        SkillPool p = pool;
        if (p == null) {
            try (var in = SkillScrollItem.class.getResourceAsStream("/data/anime_multiverse/skill_shop/rules.json")) {
                p = SkillPool.read(JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject());
            } catch (Exception e) {
                p = new SkillPool(Set.of(), List.of(), Set.of(), java.util.Map.of());
            }
            pool = p;
        }
        return p;
    }

    private static final String MOD = "anime_multiverse";

    /** The ids (paths) of every registered skill of the mod. */
    static List<String> all() {
        List<String> ids = new ArrayList<>();
        for (ResourceLocation id : SkillAPI.getSkillRegistry().getIds()) if (id.getNamespace().equals(MOD)) ids.add(id.getPath());
        return ids;
    }

    static Set<String> owned(ServerPlayer p) {
        Set<String> has = new HashSet<>();
        for (ManasSkillInstance i : SkillAPI.getSkillsFrom(p).getLearnedSkills()) if (i.getSkillId().getNamespace().equals(MOD)) has.add(i.getSkillId().getPath());
        return has;
    }

    private static Kind kindOf(ManasSkill s) {
        if (s instanceof Skill k) return k.getType() == Skill.SkillType.ULTIMATE ? Kind.ULTIMATE : k.getType() == Skill.SkillType.UNIQUE ? Kind.UNIQUE : Kind.COMMON;
        return Kind.COMMON;
    }

    /** The skills this player may still buy as a scroll of this kind, sorted. */
    public static List<String> candidates(ServerPlayer p, Kind kind) {
        List<String> all = all(), out = new ArrayList<>();
        Set<String> has = owned(p);
        for (String id : pool().forSale(all)) {
            if (!pool().mayBuy(id, all, has) || !meets(p, id)) continue;
            ManasSkill s = SkillAPI.getSkillRegistry().get(ResourceLocation.fromNamespaceAndPath(MOD, id));
            if (s != null && kindOf(s) == kind) out.add(id);
        }
        return out;
    }

    /** A skill with its own requirement is only rolled for, and learned by, a player who meets it. */
    private static boolean meets(ServerPlayer p, String id) {
        return !id.equals("creator_of_avatars") || com.newuniverse.nusmp.skill.avatarpath.AvatarPathConfig.enabled() && com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.eligible(p);
    }

    /** Fills a bought scroll with a skill (random among the candidates). False = nothing to sell this player: the purchase is refused and nothing is charged. */
    public static boolean fill(ItemStack stack, ServerPlayer p) {
        if (!(stack.getItem() instanceof SkillScrollItem s)) return true;
        List<String> c = candidates(p, s.kind);
        if (c.isEmpty()) return false;
        stack.set(SkillItems.BOOK_ID.get(), c.get(p.getRandom().nextInt(c.size())));
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer sp)) return InteractionResultHolder.pass(stack);
        String id = stack.get(SkillItems.BOOK_ID.get());
        if (id == null) { sp.displayClientMessage(Component.literal("This scroll is blank.").withStyle(ChatFormatting.GRAY), true); return InteractionResultHolder.fail(stack); }
        ManasSkill skill = SkillAPI.getSkillRegistry().get(ResourceLocation.fromNamespaceAndPath(MOD, id));
        if (skill == null || !pool().mayBuy(id, all(), owned(sp)) || !meets(sp, id)) { sp.displayClientMessage(Component.literal("You cannot learn this skill (you have it or its last form, or you do not meet its requirement).").withStyle(ChatFormatting.RED), true); return InteractionResultHolder.fail(stack); }
        if (!SkillAPI.getSkillsFrom(sp).learnSkill(skill.createDefaultInstance(), Component.translatable("anime_multiverse.skill_scroll.learned").withStyle(ChatFormatting.GOLD))) {
            sp.displayClientMessage(Component.literal("The scroll crumbles in your hand, but nothing was learned: it is kept.").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        com.newuniverse.nusmp.quests.NusmpEvents.fire(sp, "shop.skill_scroll");   // advancements
        stack.shrink(1);                                                           // used up only because it worked
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        String id = stack.get(SkillItems.BOOK_ID.get());
        if (id == null) tip.add(Component.translatable("anime_multiverse.skill_scroll.blank").withStyle(ChatFormatting.GRAY));
        else tip.add(Component.translatable("anime_multiverse.skill_scroll.holds", Component.translatable("anime_multiverse.skill." + id)).withStyle(ChatFormatting.GOLD));
        tip.add(Component.translatable("anime_multiverse.skill_scroll.use").withStyle(ChatFormatting.DARK_GRAY));
    }
}
