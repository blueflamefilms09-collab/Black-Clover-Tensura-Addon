package com.newuniverse.nusmp.skill.avatarpath;

import com.newuniverse.nusmp.skill.SkillMsg;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * What an avatar can be shaped around: the heart, or enough flesh, scales or bones, of a dragon of Ice and Fire (any version whose items keep these ids), or parts of Tensura's beasts for a chimera.
 * It decides skills only; race and looks stay a free choice. The items are tags with optional entries (data/anime_multiverse/tags/item/avatar_essence/), so a pack or another mod can add its own.
 * Cost: one inventory look when the workshop is opened or an avatar is born.
 */
enum AvatarEssence {
    FIRE("Fire Dragonborn", 1, 8, "tensura:fire_breath", "tensura:flame_breath", "tensura:fire_ball", "tensura:fire_lance", "tensura:fire_storm", "tensura:hellfire", "tensura:flame_manipulation"),
    ICE("Ice Dragonborn", 1, 8, "tensura:ice_breath", "tensura:icicle_lance", "tensura:icicle_rain", "tensura:icicle_spear", "tensura:ice_blizzard", "tensura:blizzard", "tensura:ice_breaker"),
    LIGHTNING("Lightning Dragonborn", 1, 8, "tensura:thunder_breath", "tensura:thunder_lance", "tensura:lightning_lance", "tensura:thunder_orb", "tensura:thunder_rain", "tensura:black_lightning", "tensura:lightning_manipulation"),
    CHIMERA("Chimera", 1, 6, "tensura:paralysing_breath", "tensura:poisonous_breath", "tensura:voice_cannon", "tensura:flame_breath", "tensura:thunder_breath", "tensura:wind_blade", "tensura:roaring_lion_punch");

    /** Attacks a heart gives, and what the lesser parts give. */
    static final int FROM_HEART = 4, FROM_PARTS = 2;

    final String title;
    final int hearts, parts;
    final List<String> attacks;

    AvatarEssence(String title, int hearts, int parts, String... attacks) {
        this.title = title;
        this.hearts = hearts;
        this.parts = parts;
        this.attacks = List.of(attacks);
    }

    /** What every body of this kind has besides its attacks. */
    List<String> body() {
        return switch (this) {
            case FIRE -> List.of("tensura:dragon_skin", "tensura:heat_resistance", "tensura:flame_attack_resistance");
            case ICE -> List.of("tensura:dragon_skin", "tensura:cold_resistance");
            case LIGHTNING -> List.of("tensura:dragon_skin", "tensura:electricity_resistance");
            case CHIMERA -> List.of("tensura:body_armor", "tensura:self_regeneration", "tensura:sense_heat_source");
        };
    }

    static AvatarEssence of(String id) {
        for (AvatarEssence e : values()) if (e.name().equalsIgnoreCase(id)) return e;
        return null;
    }

    private TagKey<Item> tag(String kind) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("anime_multiverse", "avatar_essence/" + name().toLowerCase(Locale.ROOT) + "_" + kind));
    }

    private static int count(ServerPlayer p, TagKey<Item> tag) {
        int n = 0;
        for (int k = 0; k < p.getInventory().getContainerSize(); k++) if (p.getInventory().getItem(k).is(tag)) n += p.getInventory().getItem(k).getCount();
        return n;
    }

    /** Can this essence exist here at all (its mod is installed)? */
    boolean exists() {
        var items = net.minecraft.core.registries.BuiltInRegistries.ITEM;
        return items.getTag(tag("heart")).filter(t -> t.size() > 0).isPresent() || items.getTag(tag("parts")).filter(t -> t.size() > 0).isPresent();
    }

    /** 2 = from a heart, 1 = from parts, 0 = the player has neither. */
    int strength(ServerPlayer p) {
        return p.hasInfiniteMaterials() || count(p, tag("heart")) >= hearts ? 2 : count(p, tag("parts")) >= parts ? 1 : 0;
    }

    /** Uses up the heart, or the parts. */
    void take(ServerPlayer p, int strength) {
        if (p.hasInfiniteMaterials()) return;
        TagKey<Item> tag = tag(strength == 2 ? "heart" : "parts");
        int left = strength == 2 ? hearts : parts;
        for (int k = 0; k < p.getInventory().getContainerSize() && left > 0; k++) {
            ItemStack s = p.getInventory().getItem(k);
            if (!s.is(tag)) continue;
            int some = Math.min(left, s.getCount());
            s.shrink(some);
            left -= some;
        }
    }

    Component needs() {
        return SkillMsg.t("avatarpath.need_essence", "%s needs %s heart or %s parts of that beast in your inventory.", title, hearts, parts);
    }

    /** The newborn learns its element; what it learned is its own for good. */
    static void awaken(ServerPlayer p, CloneEntity c, AvatarRoster.Individual i) {
        AvatarEssence e = of(i.essence);
        if (e == null) return;
        List<String> pool = new ArrayList<>(e.attacks);
        Collections.shuffle(pool, new Random(p.getRandom().nextLong()));
        int left = i.essenceStrength == 2 ? FROM_HEART : FROM_PARTS;
        for (String id : pool) if (left > 0 && AvatarGrowth.learn(c, id)) { i.traits.add(id); left--; }
        for (String id : e.body()) if (AvatarGrowth.learn(c, id)) i.traits.add(id);
    }
}
