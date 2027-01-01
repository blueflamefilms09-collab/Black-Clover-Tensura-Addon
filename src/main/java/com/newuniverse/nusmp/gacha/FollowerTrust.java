package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.NUConfig;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Why (6.16.0): the server side of follower trust: gifts, the daily high five, fighting beside the owner, the level-up message and handing the owner a copy of a follower skill at each level
 * ({@link FollowerTrustRules}). All state is the owner's {@link GachaState} (keyed by UUID, saved); nothing is kept here. Cost: a few map reads per interaction or finished foe; no tick work.
 */
public final class FollowerTrust {
    private FollowerTrust() {}

    private static GachaState st(ServerPlayer p) { return GachaData.get(p.getServer()).of(p.getUUID()); }

    private static void say(ServerPlayer p, Component c) { p.displayClientMessage(c, true); }

    /** Right-click with an item: a gift. Returns true when the item was used up. Server thread. */
    public static boolean gift(ServerPlayer p, GachaFollowerEntity f, ItemStack stack) {
        if (!NUConfig.FOLLOWER_TRUST.get() || stack.isEmpty()) return false;
        String card = f.cardInfo().id();
        String item = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        boolean loved = FollowerTrustRules.loved(card, item), hated = FollowerTrustRules.hated(card, item), food = stack.has(DataComponents.FOOD);
        GachaState s = st(p);
        long today = FollowerTrustRules.dayOf(p.level().getGameTime());
        int lovedToday = s.meta("ld." + card) == today + 1 ? (int) s.meta("lc." + card) : 0;
        int delta = FollowerTrustRules.giftTrust(loved, hated, food, lovedToday);
        if (!loved && !hated && !food) { say(p, Component.literal(f.cardInfo().name() + " cannot take that.").withStyle(ChatFormatting.GRAY)); return false; }
        if (loved) { s.setMeta("ld." + card, today + 1); s.setMeta("lc." + card, lovedToday + 1); }
        stack.shrink(1);
        change(p, f, delta, delta < 0 ? "dislikes that" : loved ? "loves that" : "is glad of that");
        return true;
    }

    /** Shift + empty hand: the daily high five. */
    public static void highFive(ServerPlayer p, GachaFollowerEntity f) {
        if (!NUConfig.FOLLOWER_TRUST.get()) return;
        String card = f.cardInfo().id();
        GachaState s = st(p);
        long today = FollowerTrustRules.dayOf(p.level().getGameTime());
        if (s.meta("hf." + card) == today + 1) { say(p, Component.literal(f.cardInfo().name() + ": \"Again tomorrow!\"").withStyle(ChatFormatting.GRAY)); return; }
        s.setMeta("hf." + card, today + 1);
        change(p, f, FollowerTrustRules.FIVE, "high-fives you");
    }

    /** The follower finished a foe the owner was fighting: up to 5 times a day. */
    public static void assisted(GachaFollowerEntity f) {
        if (!NUConfig.FOLLOWER_TRUST.get() || f.owner() == null || f.getServer() == null) return;
        if (!(f.getServer().getPlayerList().getPlayer(f.owner()) instanceof ServerPlayer p)) return;
        String card = f.cardInfo().id();
        GachaState s = st(p);
        long today = FollowerTrustRules.dayOf(p.level().getGameTime());
        int gained = s.meta("fd." + card) == today + 1 ? (int) s.meta("fc." + card) : 0;
        int d = FollowerTrustRules.fightGain(gained);
        if (d == 0) return;
        s.setMeta("fd." + card, today + 1); s.setMeta("fc." + card, gained + 1);
        change(p, f, d, null);
    }

    private static void change(ServerPlayer p, GachaFollowerEntity f, int delta, String why) {
        GachaState s = st(p);
        String card = f.cardInfo().id();
        int before = s.trust(card), after = FollowerTrustRules.clamp((long) before + delta);
        if (delta < 0) after = Math.max(after, FollowerTrustRules.level(before) >= 4 ? FollowerTrustRules.AT[4] : 0);   // once Bonded it never falls below Bonded
        s.setTrust(card, after);
        int lb = FollowerTrustRules.level(before), la = FollowerTrustRules.level(after);
        if (why != null) say(p, Component.literal(f.cardInfo().name() + " " + why + " (trust " + after + ", " + FollowerTrustRules.NAMES[la] + ")").withStyle(delta < 0 ? ChatFormatting.RED : ChatFormatting.AQUA));
        if (la > lb) p.sendSystemMessage(Component.literal(f.cardInfo().name() + " now trusts you as " + FollowerTrustRules.NAMES[la] + ".").withStyle(ChatFormatting.GOLD));
        for (int lv = lb + 1; lv <= la; lv++) com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "gacha.trust", card + ":" + lv);       // 6.50.0: advancements
        settle(p, card);
    }

    /** 7.82.0: the follower's own armour, a piece a level from Acquaintance to Bonded, each once. */
    private static void armour(ServerPlayer p, GachaState s, String card) {
        var worn = com.newuniverse.nusmp.gachaarmour.FollowerArmourRules.of(card);
        if (worn == null) return;
        int level = FollowerTrustRules.level(s.trust(card));
        for (int k = 3; k >= 0; k--) {
            if (level < com.newuniverse.nusmp.gachaarmour.FollowerArmourRules.TRUST[k] || s.gifted(card, "armour." + k)) continue;
            s.markGifted(card, "armour." + k);
            ItemStack piece = com.newuniverse.nusmp.gachaarmour.GachaArmourItems.stack(worn.set(), k);
            p.sendSystemMessage(Component.translatable("message.anime_multiverse.follower_armour", GachaCards.ALL.get(GachaCards.index(card)).name(), piece.getHoverName()).withStyle(ChatFormatting.GOLD));
            p.getInventory().placeItemBackInInventory(piece);
        }
    }

    /** Hands over every skill copy the trust has reached and the owner has not been given yet (safe to call any time). */
    public static void settle(ServerPlayer p, String card) {
        GachaState s = st(p);
        armour(p, s, card);
        for (FollowerTrustRules.Gift g : FollowerTrustRules.due(card, s.trust(card))) {
            if (s.gifted(card, g.skillId())) continue;
            ManasSkill sk = SkillAPI.getSkillRegistry().get(ResourceLocation.parse(g.skillId()));
            Skills skills = SkillAPI.getSkillsFrom(p);
            if (sk == null || skills == null) continue;
            if (skills.getSkill(sk.getRegistryName()).isPresent() || skills.learnSkill(sk.createDefaultInstance(), Component.literal("A gift from " + GachaCards.ALL.get(GachaCards.index(card)).name()).withStyle(ChatFormatting.GOLD))) {
                s.markGifted(card, g.skillId());
                com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "follower.gift", card);                 // advancements: followers/first_gift, followers/gift_<card>
                if (g.level() >= 5) com.newuniverse.nusmp.quests.NusmpEvents.fireOnce(p, "follower.sworn", card);   // followers/sworn_<card>
            }
        }
    }
}
