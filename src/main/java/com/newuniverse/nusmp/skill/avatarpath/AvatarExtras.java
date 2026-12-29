package com.newuniverse.nusmp.skill.avatarpath;

import com.newuniverse.nusmp.quests.NusmpEvents;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Locale;

/** Avatar Cloud (one shared store, one server transaction per move) and Projection (an avatar's strength and skills on your own body for a while). */
public final class AvatarExtras {
    private AvatarExtras() {}

    static final TagKey<Item> NO_CLOUD = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("anime_multiverse", "no_avatar_cloud"));

    // ------------------------------------------------------------------ cloud
    /** Why an item may not go into the Cloud, or null. No containers inside containers, no live mobs, nothing bound. */
    public static String reject(ItemStack s) {
        if (s.getItem() instanceof BlockItem b && b.getBlock() instanceof ShulkerBoxBlock) return "shulker boxes";
        if (s.getItem() instanceof BundleItem || s.has(DataComponents.CONTAINER) || s.has(DataComponents.BUNDLE_CONTENTS)) return "items holding items";
        if (s.getItem() instanceof MobBucketItem || s.getItem() instanceof SpawnEggItem || s.has(DataComponents.BUCKET_ENTITY_DATA)) return "live creatures";
        if (s.is(NO_CLOUD)) return "bound items";
        return null;
    }

    private static boolean unlocked(ServerPlayer p, AvatarRoster.Owner o) {
        if (o.bought.contains(AvatarRules.Unlock.CLOUD)) return true;
        AvatarPathService.say(p, "need_step", "That needs a ladder step you have not bought.");
        return false;
    }

    static void openCloud(ServerPlayer p) {
        AvatarRoster roster = AvatarRoster.get(p.server);
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        if (!unlocked(p, o)) return;
        int slots = AvatarPathConfig.cloudSlots(o.god), rows = Math.max(1, (slots + 8) / 9);
        p.openMenu(new SimpleMenuProvider((id, inv, who) -> new CloudMenu(id, inv, o.cloud, rows, slots, roster::setDirty), Component.translatableWithFallback("container.anime_multiverse.avatar_cloud", "Avatar Cloud")));
        NusmpEvents.fire(p, "avatarpath.unlock", "cloud_opened");
    }

    /** The vanilla chest screen, with the server refusing what the Cloud does not carry. */
    private static final class CloudMenu extends ChestMenu {
        private final int cloudSize;

        CloudMenu(int id, Inventory inv, Container store, int rows, int open, Runnable changed) {
            super(rows == 1 ? MenuType.GENERIC_9x1 : rows == 2 ? MenuType.GENERIC_9x2 : MenuType.GENERIC_9x3, id, inv, new View(store, rows * 9, changed), rows);
            cloudSize = rows * 9;
            for (int n = 0; n < cloudSize; n++) {
                Slot old = slots.get(n);
                int at = n;
                Slot guarded = new Slot(old.container, n, old.x, old.y) {
                    @Override public boolean mayPlace(ItemStack s) { return at < open && reject(s) == null; }
                };
                guarded.index = n;
                slots.set(n, guarded);
            }
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            if (index >= cloudSize && index < slots.size() && reject(slots.get(index).getItem()) != null) {
                if (player instanceof ServerPlayer p) AvatarPathService.say(p, "cloud_reject", "The Cloud does not carry %s.", reject(slots.get(index).getItem()));
                return ItemStack.EMPTY;
            }
            return super.quickMoveStack(player, index);      // vanilla asks mayPlace, so closed slots are skipped
        }
    }

    /** The first {@code size} slots of the store, so every viewer works on the same items. */
    private record View(Container store, int size, Runnable changed) implements Container {
        @Override public int getContainerSize() { return size; }
        @Override public boolean isEmpty() { return store.isEmpty(); }
        @Override public ItemStack getItem(int i) { return store.getItem(i); }
        @Override public ItemStack removeItem(int i, int n) { return store.removeItem(i, n); }
        @Override public ItemStack removeItemNoUpdate(int i) { return store.removeItemNoUpdate(i); }
        @Override public void setItem(int i, ItemStack s) { store.setItem(i, s); }
        @Override public void setChanged() { changed.run(); }
        @Override public boolean stillValid(Player p) { return p.isAlive(); }
        @Override public void clearContent() { store.clearContent(); }
    }

    /** From an avatar's hand into the Cloud. Moving the same item twice can only succeed once: the hand is emptied in the same step. */
    static void send(ServerPlayer p, AvatarRoster.Individual i) {
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        CloneEntity c = AvatarPathService.body(p.server, p.getUUID(), i);
        if (!unlocked(p, o)) return;
        if (c == null) { AvatarPathService.say(p, "need_out", "%s must be out beside you.", i.name); return; }
        ItemStack held = c.getItemInHand(InteractionHand.MAIN_HAND);
        if (held.isEmpty()) { AvatarPathService.say(p, "hand_empty", "%s holds nothing.", i.name); return; }
        String why = reject(held);
        if (why != null) { AvatarPathService.say(p, "cloud_reject", "The Cloud does not carry %s.", why); return; }
        for (int n = 0; n < AvatarPathConfig.cloudSlots(o.god); n++) {
            if (!o.cloud.getItem(n).isEmpty()) continue;
            o.cloud.setItem(n, held.copy());
            c.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            AvatarPathService.snapshot(c, i);
            AvatarRoster.get(p.server).setDirty();
            return;
        }
        AvatarPathService.say(p, "cloud_full", "The Cloud is full.");
    }

    /** From the Cloud (slot 1 up) into an avatar's empty hand. */
    static void take(ServerPlayer p, AvatarRoster.Individual i, int slot) {
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        CloneEntity c = AvatarPathService.body(p.server, p.getUUID(), i);
        if (!unlocked(p, o) || slot < 1 || slot > AvatarPathConfig.cloudSlots(o.god)) return;
        if (c == null) { AvatarPathService.say(p, "need_out", "%s must be out beside you.", i.name); return; }
        if (!c.getMainHandItem().isEmpty()) { AvatarPathService.say(p, "hand_full", "%s's hand is not empty.", i.name); return; }
        ItemStack s = o.cloud.getItem(slot - 1);
        if (s.isEmpty()) return;
        c.setItemInHand(InteractionHand.MAIN_HAND, s.copy());
        o.cloud.setItem(slot - 1, ItemStack.EMPTY);
        AvatarPathService.snapshot(c, i);
        AvatarRoster.get(p.server).setDirty();
    }

    // ------------------------------------------------------------------ projection
    private static final ResourceLocation MOD = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "avatar_projection");
    private static final List<Holder<Attribute>> LENT = List.of(Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE, Attributes.ARMOR, Attributes.MOVEMENT_SPEED);

    /** How much of this number the player only wears through Projection. */
    static double lent(ServerPlayer p, Holder<Attribute> a) {
        AttributeInstance mine = p.getAttribute(a);
        AttributeModifier had = mine == null ? null : mine.getModifier(MOD);
        return had == null ? 0 : had.amount();
    }

    static void project(ServerPlayer p, AvatarRoster.Individual i, double mastery) {
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        long now = System.currentTimeMillis();
        if (!o.bought.contains(AvatarRules.Unlock.PROJECTION)) { AvatarPathService.say(p, "need_step", "That needs a ladder step you have not bought."); return; }
        boolean second = o.projectUntil > 0 && o.god && o.projectedFrom.size() < AvatarRules.projectAtOnce(true) && !o.projectedFrom.contains(i.id.toString());
        if (o.projectUntil > 0 && !second) { end(p, o); return; }
        if (!second && now < o.projectReadyAt) { AvatarPathService.say(p, "project_wait", "Projection is ready in %s minutes.", (o.projectReadyAt - now) / 60_000 + 1); return; }
        CloneEntity c = AvatarPathService.body(p.server, p.getUUID(), i);
        if (c == null) { AvatarPathService.say(p, "need_out", "%s must be out beside you.", i.name); return; }
        boolean fast = AvatarPathConfig.fastTest();
        long seconds = fast ? 30 : (long) AvatarPathConfig.projectSeconds() * (o.god ? 2 : 1) + (long) (Math.max(0, Math.min(1, mastery)) * 600);
        if (!second) {                                                  // the second form joins the first one's time
            o.projectHealth = p.getHealth() / Math.max(1, p.getMaxHealth());
            o.projectUntil = now + seconds * 1000;
            o.projectReadyAt = now + (fast ? 60 : AvatarRules.projectReuseSeconds(o.god)) * 1000;
        }
        for (Holder<Attribute> a : LENT) {                              // the stronger of the two forms in each number
            AttributeInstance mine = p.getAttribute(a);
            if (mine == null) continue;
            AttributeModifier had = mine.getModifier(MOD);
            double old = had == null ? 0 : had.amount(), extra = c.getAttributeValue(a) - (p.getAttributeValue(a) - old);
            if (extra > old) mine.addOrUpdateTransientModifier(new AttributeModifier(MOD, extra, AttributeModifier.Operation.ADD_VALUE));
        }
        o.projected.addAll(AvatarGrowth.lend(p, i, c));
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, AvatarPathService.look(p.getId(), i));
        AvatarShow.project(p);
        o.projectedFrom.add(i.id.toString());
        AvatarRoster.get(p.server).setDirty();
        NusmpEvents.fire(p, "avatarpath.unlock", "projected");
        AvatarPathService.say(p, "projected", "You wear %s's strength for %s seconds.", i.name, (o.projectUntil - now) / 1000);
    }

    /** The avatar whose form this player wears through Projection (the latest of two), or null. */
    static AvatarRoster.Individual worn(ServerPlayer p) {
        AvatarRoster roster = AvatarRoster.get(p.server);
        if (!roster.knows(p.getUUID())) return null;
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        return o.projectUntil > 0 && !o.projectedFrom.isEmpty() ? o.avatars.get(java.util.UUID.fromString(o.projectedFrom.getLast())) : null;
    }

    /** Dying or leaving drops the lent numbers, so the skills and the form go with them. */
    static void drop(net.minecraft.world.entity.player.Player who) {
        if (!(who instanceof ServerPlayer p) || !AvatarRoster.get(p.server).knows(p.getUUID())) return;
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        if (o.projectUntil > 0) end(p, o);
    }

    /** Takes back everything lent. Damage taken stays: health is never above the share you had before. */
    static void end(ServerPlayer p, AvatarRoster.Owner o) {
        double before = p.getHealth() / Math.max(1, p.getMaxHealth());
        for (Holder<Attribute> a : LENT) {
            AttributeInstance mine = p.getAttribute(a);
            if (mine != null) mine.removeModifier(MOD);
        }
        o.projected.forEach(id -> AvatarGrowth.forgetSkill(p, id));
        o.projected.clear();
        o.projectedFrom.clear();
        o.projectUntil = 0;
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new AvatarPathNet.Look(p.getId(), "", 0, 0, "", AvatarLooks.Style.NONE));
        p.setHealth((float) Math.max(1, Math.min(before, o.projectHealth) * p.getMaxHealth()));
        AvatarRoster.get(p.server).setDirty();
        AvatarPathService.say(p, "project_end", "The projection fades.");
    }

    // ------------------------------------------------------------------ once a second
    /** For each player online: ends a run-out Projection and finishes avatars whose 30 s of waiting are over. At most 9 records a player. */
    static void second(MinecraftServer server) {
        long now = System.currentTimeMillis();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (!AvatarRoster.get(server).knows(p.getUUID())) continue;
            AvatarRoster.Owner o = AvatarPathService.owner(p);
            if (server.getTickCount() % 100 == 0) AvatarGod.tryEvolve(p, o);
            if (o.projectUntil > 0 && now >= o.projectUntil && p.isAlive()) end(p, o);
            for (AvatarRoster.Individual i : AvatarRoster.list(o))
                if (i.pendingUntil > 0 && now >= i.pendingUntil) AvatarPathService.destroy(p, i);
        }
    }
}
