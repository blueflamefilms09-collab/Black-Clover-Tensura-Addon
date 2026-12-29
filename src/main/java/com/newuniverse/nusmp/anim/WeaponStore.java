package com.newuniverse.nusmp.anim;

import com.newuniverse.nusmp.book.GrimoireBook;
import com.newuniverse.nusmp.item.MagicWeaponItem;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.CustomData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 0.54: "Store Weapon" and "Draw Weapon", the last two pages of every grimoire (docs/grimoire_weapon_store.md). As in the show, the
 * weapon in your hand goes back into the book (the draw motion played backwards, 24 ticks, the weapon sinking into the pages at tick
 * 12) and comes out again when you draw. Any weapon will do: swords, axes, spears, tridents, maces, bows and crossbows, this mod's
 * magic weapons and the Tensura weapons (by name). The grimoire keeps up to {@link #MAX} stacks in its own data (the skill's tag, so
 * it follows the player); a weapon that was only SUMMONED (a Sword Magic sword with a timer) is simply dismissed, the page that
 * summoned it brings it back. A weapon bound to someone else cannot be stored.
 */
public final class WeaponStore {
    private WeaponStore() {}

    public static final int MAX = 8;
    static final String KEY = "StoredWeapons";
    private static final String[] WORDS = {"sword", "katana", "blade", "spear", "lance", "scythe", "dagger", "kodachi", "rapier", "saber", "sabre", "claymore",
            "scimitar", "halberd", "trident", "mace", "axe", "bow", "staff", "club", "hammer", "glaive"};
    /** player -> game time until which a store / draw is already playing (a second press is ignored). */
    private static final Map<UUID, Long> BUSY = new HashMap<>();

    public static boolean isWeapon(ItemStack s) {
        if (s.isEmpty()) return false;
        Item it = s.getItem();
        if (it instanceof MagicWeaponItem || it instanceof SwordItem || it instanceof AxeItem || it instanceof TridentItem || it instanceof MaceItem
                || it instanceof BowItem || it instanceof CrossbowItem || s.is(ItemTags.SWORDS) || s.is(ItemTags.AXES)) return true;
        String id = BuiltInRegistries.ITEM.getKey(it).getPath();
        for (String w : WORDS) if (id.contains(w)) return true;
        return false;
    }

    /** 5.86.0 (owner): only the Sword Magic and Anti-Magic grimoires store weapons, and only the weapons of their own magic. */
    public static boolean allowed(GrimoireBook book) {
        return book != null && (book.magic == com.newuniverse.nusmp.blackclover.MagicType.SWORD || book.magic == com.newuniverse.nusmp.blackclover.MagicType.ANTI_MAGIC);
    }

    /** True when the grimoire still holds weapons stored before 5.86.0 (it can always draw them back out). */
    public static boolean hasStored(ManasSkillInstance inst) {
        return inst != null && !inst.getOrCreateTag().getList(KEY, Tag.TAG_COMPOUND).isEmpty();
    }

    private static boolean antiMagicWeapon(ItemStack s) {
        String id = BuiltInRegistries.ITEM.getKey(s.getItem()).getPath();
        return s.getItem() instanceof com.newuniverse.nusmp.item.DemonSlayerSwordItem || id.contains("demon_slayer") || id.contains("anti_magic") || id.contains("antimagic");
    }

    /** Does this weapon belong to the book's magic: Anti-Magic = the anti-magic blades; Sword Magic = bladed swords (not the anti-magic ones). */
    public static boolean fits(GrimoireBook book, ItemStack s) {
        if (!allowed(book) || !isWeapon(s)) return false;
        if (book.magic == com.newuniverse.nusmp.blackclover.MagicType.ANTI_MAGIC) return antiMagicWeapon(s) || com.newuniverse.nusmp.book.BladeNeeds.storable(s);     // Sword Magic keeps its own Dweller and Destroyer below
        if (antiMagicWeapon(s)) return false;
        String id = BuiltInRegistries.ITEM.getKey(s.getItem()).getPath();
        if (s.getItem() instanceof SwordItem || s.is(ItemTags.SWORDS)) return true;
        for (String w : new String[]{"sword", "katana", "blade", "rapier", "saber", "sabre", "claymore", "scimitar", "dagger", "kodachi"}) if (id.contains(w)) return true;
        return false;
    }

    /** A sword drawn for a limited time (Sword Magic): it is dismissed, not kept. */
    static boolean isSummoned(ItemStack s) {
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        return d != null && d.copyTag().contains("ExpiresAt");
    }

    private static boolean busy(ServerPlayer p) {
        long now = p.level().getGameTime();
        BUSY.values().removeIf(t -> t < now);
        return BUSY.getOrDefault(p.getUUID(), 0L) > now;
    }

    private static void say(ServerPlayer p, String text, ChatFormatting colour) {
        p.displayClientMessage(Component.literal(text).withStyle(colour), true);
    }

    /** The page Store Weapon: the weapon in the main hand (else the off hand) goes into the grimoire. */
    public static void store(ServerPlayer p, GrimoireBook book, ManasSkillInstance inst) {
        if (busy(p)) return;
        if (!allowed(book)) { say(p, "Only the Sword Magic and Anti-Magic grimoires store weapons.", ChatFormatting.GRAY); return; }
        InteractionHand hand = fits(book, p.getMainHandItem()) ? InteractionHand.MAIN_HAND : fits(book, p.getOffhandItem()) ? InteractionHand.OFF_HAND : null;
        if (hand == null) { say(p, "Hold a weapon of this magic to store it (" + (book.magic == com.newuniverse.nusmp.blackclover.MagicType.ANTI_MAGIC ? "an anti-magic blade" : "a sword") + ").", ChatFormatting.GRAY); return; }
        ItemStack held = p.getItemInHand(hand);
        if (held.getItem() instanceof MagicWeaponItem && !MagicWeaponItem.usableBy(held, p)) { say(p, "That weapon is bound to someone else.", ChatFormatting.GRAY); return; }
        boolean temporary = isSummoned(held);
        if (!temporary && inst.getOrCreateTag().getList(KEY, Tag.TAG_COMPOUND).size() >= MAX) {
            say(p, "Your grimoire holds no more weapons (" + MAX + "). Draw one first.", ChatFormatting.GRAY);
            return;
        }
        Item kind = held.getItem();
        String name = held.getHoverName().getString();
        BUSY.put(p.getUUID(), p.level().getGameTime() + SwordDraw.DURATION);
        SwordDraw.store(p, SwordDraw.styleFor(book.magic), () -> {
            if (gone(p)) return;                                                          // died or left during the motion: the weapon stays with the player
            ItemStack now = p.getItemInHand(hand);
            if (now.isEmpty() || now.getItem() != kind) return;                           // moved away during the motion: nothing is stored
            ManasSkillInstance owned = SkillAPI.getSkillsFrom(p).getSkill(inst.getSkillId()).orElse(null);
            if (!temporary && (owned == null || !put(p, owned, now))) return;             // the grimoire was lost during the motion: the weapon stays in the hand
            p.setItemInHand(hand, ItemStack.EMPTY);
            say(p, temporary ? name + " returns to your grimoire." : name + " is stored in your grimoire.", ChatFormatting.AQUA);
        });
    }

    private static boolean gone(ServerPlayer p) { return !p.isAlive() || p.isRemoved(); }

    /** Takes the first weapon out of the book that can still be read; one that cannot (its mod is gone) stays in the book. */
    static ItemStack takeFirst(ServerPlayer p, ManasSkillInstance inst) {
        CompoundTag tag = inst.getOrCreateTag();
        ListTag list = tag.getList(KEY, Tag.TAG_COMPOUND);
        for (int k = 0; k < list.size(); k++) {
            Tag raw = list.getCompound(k).get("Item");
            ItemStack s = raw == null ? ItemStack.EMPTY : ItemStack.parse(p.registryAccess(), raw).orElse(ItemStack.EMPTY);
            if (s.isEmpty()) continue;
            list.remove(k);
            tag.put(KEY, list);
            inst.markDirty();
            return s;
        }
        return ItemStack.EMPTY;
    }

    /** Puts a weapon into the book; false when it is full. */
    public static boolean put(ServerPlayer p, ManasSkillInstance inst, ItemStack s) {
        CompoundTag tag = inst.getOrCreateTag();
        ListTag list = tag.getList(KEY, Tag.TAG_COMPOUND);
        if (list.size() >= MAX) return false;
        CompoundTag entry = new CompoundTag();
        entry.put("Item", s.save(p.registryAccess()));
        list.add(entry);
        tag.put(KEY, list);
        inst.markDirty();
        return true;
    }

    /**
     * The player loses this grimoire (every way of losing one runs through {@code GrimoireBook.onForgetSkill}): the weapons in it go back into the inventory, or to the feet, for this player only.
     * They leave the book's data, so a grimoire that is learned again does not hold them a second time.
     */
    public static void giveBack(ServerPlayer p, ManasSkillInstance inst) {
        if (!hasStored(inst)) return;
        int bag = 0, feet = 0;
        for (ItemStack s = takeFirst(p, inst); !s.isEmpty(); s = takeFirst(p, inst)) {
            if (p.isAlive() && p.getInventory().getFreeSlot() >= 0 && p.getInventory().add(s)) bag++;      // the free slot is asked first: a creative inventory swallows what does not fit
            else { dropFor(p, s); feet++; }
        }
        if (bag + feet > 0) p.sendSystemMessage(Component.literal("The weapons in your grimoire return to you: " + bag + " in your inventory" + (feet > 0 ? ", " + feet + " at your feet." : ".")).withStyle(ChatFormatting.AQUA));
        if (hasStored(inst)) com.mojang.logging.LogUtils.getLogger().warn("[anime_multiverse] weapons of {} could not be read and are lost with {}: {}", p.getGameProfile().getName(), inst.getSkillId(), inst.getOrCreateTag().get(KEY));
    }

    /** On the ground at the player's feet; nobody else can pick it up, and it does not fade. */
    public static ItemEntity dropFor(ServerPlayer p, ItemStack s) {
        ItemEntity e = new ItemEntity(p.level(), p.getX(), p.getY() + 0.3, p.getZ(), s);
        e.setDeltaMovement(0, 0, 0);
        e.setTarget(p.getUUID());
        e.setUnlimitedLifetime();
        p.level().addFreshEntity(e);
        return e;
    }

    /** For the self-test: store and draw without the motion. */
    public static ItemStack roundTrip(ServerPlayer p, ManasSkillInstance inst, ItemStack s, Runnable whileStored) {
        if (!put(p, inst, s)) return ItemStack.EMPTY;
        whileStored.run();
        return takeFirst(p, inst);
    }

    /** The page Draw Weapon: the weapon that was stored first comes out into the main hand (or the inventory). */
    public static void draw(ServerPlayer p, GrimoireBook book, ManasSkillInstance inst) {
        if (busy(p)) return;
        if (inst.getOrCreateTag().getList(KEY, Tag.TAG_COMPOUND).isEmpty()) {
            say(p, "Your grimoire holds no stored weapons. Hold one and use Store Weapon.", ChatFormatting.GRAY);
            return;
        }
        BUSY.put(p.getUUID(), p.level().getGameTime() + SwordDraw.DURATION);
        SwordDraw.drawThen(p, SwordDraw.styleFor(book.magic), () -> {
            if (gone(p)) return;                                                          // died or left during the motion: the weapon stays in the book
            ItemStack s = takeFirst(p, inst);
            if (s.isEmpty()) { say(p, "The weapons in your grimoire belong to a mod that is not installed.", ChatFormatting.GRAY); return; }
            SwordDraw.give(p, s, true);
            say(p, s.getHoverName().getString() + " is drawn from your grimoire.", ChatFormatting.AQUA);
        });
    }
}
