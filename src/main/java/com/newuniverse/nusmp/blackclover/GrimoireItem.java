package com.newuniverse.nusmp.blackclover;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.grimoire.BookLook;
import com.newuniverse.nusmp.grimoire.BookMake;
import com.newuniverse.nusmp.grimoire.CanonBook;
import com.newuniverse.nusmp.grimoire.GrimoireComponents;
import com.newuniverse.nusmp.multiverse.MultiverseProfile;
import com.newuniverse.nusmp.wizard.MagicFlavors;

import java.util.List;
import java.util.UUID;

/** A grimoire bound to one mage. Only its owner can cast from it. */
public class GrimoireItem extends Item {
    public GrimoireItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    }

    /** Old signature (leaf count -> Clover cover). */
    public static ItemStack create(Player owner, int leaves, MagicType magic, Devil devil) {
        return create(owner, Kingdom.CLOVER.coverFor(leaves), magic, devil);
    }

    public static ItemStack create(Player owner, GrimoireCover cover, MagicType magic, Devil devil) {
        ItemStack stack = createUnbound(cover, magic, devil);
        CompoundTag tag = data(stack);
        UUID id = owner.getUUID();
        tag.putInt("LookSeed", uniqueLooks() ? (int) (id.getMostSignificantBits() ^ id.getLeastSignificantBits()) | 1 : 0);   // each mage's book is a shade of its own
        tag.putInt("Social", MultiverseProfile.socialClass(owner).ordinal());                       // the owner's class shows in the shape and the condition of the book (grimoire.BookMake)
        tag.putUUID("Owner", owner.getUUID());
        tag.putString("OwnerName", owner.getName().getString());
        tag.putUUID("GrimoireId", UUID.randomUUID());     // every granted grimoire is its own book, made before anything is consumed
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    /** A grimoire with no owner (creative tab). Binding it requires creative mode or operator. */
    public static ItemStack createUnbound(int leaves, MagicType magic, Devil devil) {
        return createUnbound(Kingdom.CLOVER.coverFor(leaves), magic, devil);
    }

    public static ItemStack createUnbound(GrimoireCover cover, MagicType magic, Devil devil) {
        ItemStack stack = new ItemStack(BlackCloverRegistry.GRIMOIRE.get());
        CompoundTag tag = new CompoundTag();
        tag.putInt("Leaves", cover.tier);
        tag.putString("Cover", cover.name());
        tag.putString("Magic", magic.name());
        if (devil != null) tag.putString("Devil", devil.name());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(cover.displayName())
                .withStyle(cover.isForbidden() ? ChatFormatting.DARK_RED : cover.isRare() ? ChatFormatting.GOLD
                        : cover.isCracked() ? ChatFormatting.GRAY : ChatFormatting.GREEN));
        if (cover.isRare() || cover.isForbidden()) stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        return stack;
    }

    /**
     * A named canon grimoire from the Black Clover grimoire tables (creative tab, /multiverse grimoire canon): its cover, magic and
     * look follow the original owner's book. Binding it makes it yours and keeps the look.
     */
    public static ItemStack createCanon(CanonBook book) {
        GrimoireCover cover = GrimoireCover.byName(book.cover, 3);
        MagicType magic = MagicType.byName(book.magic);
        ItemStack stack = createUnbound(cover, magic, cover.isForbidden() ? (magic == MagicType.ANTI_MAGIC ? Devil.LIEBE : Devil.MEGICULA) : null);
        setCanon(stack, book.id());
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(book.owner + "'s Grimoire")
                .withStyle(cover.isForbidden() ? ChatFormatting.DARK_RED : cover.isRare() ? ChatFormatting.GOLD : ChatFormatting.GREEN));
        return stack;
    }

    /** Copy-on-write: marks the stack as a canon book's look. */
    public static void setCanon(ItemStack stack, String canonId) {
        CompoundTag tag = data(stack);
        if (canonId == null || canonId.isEmpty()) tag.remove("Canon"); else tag.putString("Canon", canonId);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    /** 1.16.0: marks a grimoire as the fused one of a two-attribute mage ("FLAME:WATER", empty for none) and names a magic born of the pair. */
    public static void setFusion(ItemStack stack, String fusion, String bornName) {
        CompoundTag tag = data(stack);
        if (fusion == null || fusion.isEmpty()) tag.remove("Fusion"); else tag.putString("Fusion", fusion);
        if (bornName == null || bornName.isEmpty()) tag.remove("BornName"); else tag.putString("BornName", bornName);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    private static final ThreadLocal<Object[]> LAST_LOOK = ThreadLocal.withInitial(() -> new Object[5]);

    /**
     * Client render copies only: which opening step of the summoned book to draw (0 closed, 1..3 opening into the V). Set by the
     * summoned-book renderer on its own copy of the stack; real items never carry it.
     */
    public static final String OPEN_VIEW = "OpenView";

    public static int openView(ItemStack stack) {
        CustomData d = stack.get(DataComponents.CUSTOM_DATA);
        if (d == null) return 0;
        look(stack);                                                    // fills the memo for this data object
        Object[] memo = LAST_LOOK.get();
        return memo[0] == d ? (Integer) memo[2] : 0;
    }

    /** Client render copies only: draw this copy with the classic (cheap) book model. The floating-book renderer uses it for distant owners (level of detail). */
    public static final String CLASSIC_VIEW = "ClassicView";

    public static boolean classicView(ItemStack stack) {
        CustomData d = stack.get(DataComponents.CUSTOM_DATA);
        return d != null && d.contains(CLASSIC_VIEW);
    }

    /** A render-only copy of a grimoire drawn with the classic model. */
    public static ItemStack withClassicView(ItemStack stack) {
        ItemStack copy = stack.copy();
        CompoundTag t = data(copy);
        t.putBoolean(CLASSIC_VIEW, true);
        copy.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
        return copy;
    }

    /** A render-only copy of a grimoire showing opening step {@code step}. */
    public static ItemStack withOpenView(ItemStack stack, int step) {
        ItemStack copy = stack.copy();
        CompoundTag t = data(copy);
        t.putInt(OPEN_VIEW, step);
        copy.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
        return copy;
    }

    /** How this grimoire looks (cover, magic, canon book, owner shade). Remembered per thread for the same data object. */
    public static BookLook look(ItemStack stack) {
        CustomData d = stack.get(DataComponents.CUSTOM_DATA);
        if (d == null) return BookLook.DEFAULT;
        Object[] memo = LAST_LOOK.get();
        Boolean fitted = com.newuniverse.nusmp.grimoire.BookPalette.fitted;
        if (memo[0] == d && fitted.equals(memo[4])) return (BookLook) memo[1];
        CompoundTag t = data(stack);                                                                     // not the raw tag: a removed magic has no pictures any more
        int seed = t.contains("LookSeed") ? t.getInt("LookSeed")
                : t.hasUUID("Owner") ? (int) (t.getUUID("Owner").getMostSignificantBits() ^ t.getUUID("Owner").getLeastSignificantBits()) | 1 : 0;
        BookLook look = BookLook.resolve(cover(stack).name(), t.getString("Magic"), t.getString("Canon"), seed, t.getString("Fusion"));
        memo[0] = d;
        memo[4] = fitted;
        memo[1] = look;
        memo[2] = t.getInt(OPEN_VIEW);
        GrimoireCover cover = cover(stack);
        int forced = t.contains(CONDITION) ? t.getInt(CONDITION) : -1;
        memo[3] = !t.getString("Canon").isEmpty() && forced < 0 ? BookMake.NONE : BookMake.of(t.contains("Social") ? t.getInt("Social") : -1, forced, seed, t.getString("Magic"), cover.tier, cover.isForbidden(),
                cover.isLegendary(), MagicFlavors.rarity(MagicType.byName(t.getString("Magic"))) < 1);
        return look;
    }

    /** A condition set by an admin (0 pristine .. 3 ruined); without it the book keeps the one its owner drew. */
    public static final String CONDITION = "Condition";

    /** How this owner's grimoire was made and treated: its shape, finish and damage. Looks only; remembered with {@link #look}. */
    public static BookMake make(ItemStack stack) {
        CustomData d = stack.get(DataComponents.CUSTOM_DATA);
        if (d == null) return BookMake.NONE;
        look(stack);
        return (BookMake) LAST_LOOK.get()[3];
    }

    /** Writes a number (or, below 0, nothing) under {@code key} on every grimoire the player owns and carries. Returns how many. */
    public static int mark(ServerPlayer p, String key, int value) {
        java.util.function.UnaryOperator<ItemStack> write = old -> {
            ItemStack s = old.copy();
            CompoundTag t = data(s);
            if (value < 0) t.remove(key); else t.putInt(key, value);
            s.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
            return s;
        };
        int n = GrimoireSlot.replaceOwned(p, write) ? 1 : 0;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++)
            if (isOwnedBy(p.getInventory().getItem(i), p.getUUID())) { p.getInventory().setItem(i, write.apply(p.getInventory().getItem(i))); n++; }
        return n;
    }

    /** Server config switch: each owner's grimoire gets its own cosmetic variation (default on). */
    private static boolean uniqueLooks() {
        try { return NUConfig.GRIMOIRE_UNIQUE_LOOKS.get(); } catch (IllegalStateException notLoaded) { return true; }
    }

    /** Grimoires from before 0.21 still carry the removed look component; drop it the first time the server sees the stack. */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && stack.has(GrimoireComponents.LEGACY_APPEARANCE.get())) stack.remove(GrimoireComponents.LEGACY_APPEARANCE.get());
    }

    public static GrimoireCover cover(ItemStack stack) {
        CompoundTag t = data(stack);
        return GrimoireCover.byName(t.getString("Cover"), t.getInt("Leaves"));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CompoundTag tag = data(stack);
        if (level.isClientSide || tag.hasUUID("Owner") || !tag.contains("Magic")) return InteractionResultHolder.pass(stack);
        if (!(player instanceof ServerPlayer sp)) return InteractionResultHolder.pass(stack);
        if (!sp.isCreative() && !sp.hasPermissions(2)) {
            sp.displayClientMessage(Component.literal("This grimoire has not chosen you.").withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(stack);
        }
        // 0.47: Kotodama (Zagred's Word Soul) binds only in creative, or for someone who has beaten Zagred
        if (MagicType.byName(tag.getString("Magic")) == MagicType.KOTODAMA && !sp.isCreative() && !com.newuniverse.nusmp.book.KotodamaWords.earned(sp)) {
            sp.displayClientMessage(Component.literal("The Word Soul answers only in creative, or to one who has defeated Zagred.").withStyle(ChatFormatting.DARK_PURPLE), true);
            return InteractionResultHolder.fail(stack);
        }
        if (com.newuniverse.nusmp.charter.CanonLock.refuses(sp, CanonBook.byId(tag.getString("Canon")))) return InteractionResultHolder.fail(stack);      // one of one: it already has a master
        // A grimoire chooses one mage. Someone who already has one keeps it (pages, mastery and all) and keeps this
        // unbound copy too: binding would otherwise wipe their own grimoire. Admins reset first: /multiverse ceremony reset <player>.
        var existing = GrimoirePages.grimoireOf(sp);
        if (existing.isPresent()) {
            MagicType own = GrimoirePages.magicOf(existing.get());
            sp.displayClientMessage(Component.literal("You already have a grimoire (" + own.displayName + "). An admin can free you with /multiverse ceremony reset.")
                    .withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(stack);
        }
        GrimoireCover chosenCover = cover(stack);
        MagicType chosenMagic = MagicType.byName(tag.getString("Magic"));
        Devil chosenDevil = Devil.byName(tag.getString("Devil"));
        // transactional: the new grimoire is made and handed over first; the unbound copy is used up only once that worked
        String canon = tag.getString("Canon");
        GrimoireAcceptance.grantExact(sp, chosenCover, chosenMagic, chosenDevil);
        if (GrimoirePages.grimoireOf(sp).isPresent()) {
            if (!canon.isEmpty()) applyCanon(sp, chosenMagic, canon);
            stack.shrink(1);
            com.newuniverse.nusmp.multiverse.MultiverseProfile.setAccepted(sp, true, "a bound creative grimoire");
        }
        return InteractionResultHolder.success(stack);
    }

    /** Gives the player's own grimoire of this magic a canon book's look (after binding a canon copy). */
    public static void applyCanon(ServerPlayer p, MagicType magic, String canon) {
        if (applyCanonLook(p, magic, canon)) com.newuniverse.nusmp.charter.CanonLock.bound(p, CanonBook.byId(canon));
        if ("magna".equals(canon)) com.newuniverse.nusmp.firecast.FireCastBoot.grantBat(p);                      // fire casting: Magna's grimoire comes with Magna's Soul Bat (once per player; the creative tab has it too)
        if ("yami".equals(canon)) {                                                      // 0.54: Yami's grimoire comes with Yami's weapon, drawn out of the book
            com.newuniverse.nusmp.anim.SwordDraw.draw(p, com.newuniverse.nusmp.anim.SwordDraw.YAMI,
                    com.newuniverse.nusmp.item.MagicWeaponItem.bound(com.newuniverse.nusmp.item.NUItems.MIASMA_KATANA.get(), p));
        }
    }

    /** False when the player carries no own grimoire of this magic. */
    private static boolean applyCanonLook(ServerPlayer p, MagicType magic, String canon) {
        if (GrimoireSlot.holdsOwn(p, magic)) {
            ItemStack copy = GrimoireSlot.get(p).copy();
            setCanon(copy, canon);
            CanonBook b = CanonBook.byId(canon);
            if (b != null) copy.set(DataComponents.CUSTOM_NAME, Component.literal(b.owner + "'s Grimoire").withStyle(ChatFormatting.GOLD));
            GrimoireSlot.set(p, copy);
            return true;
        }
        var inv = p.getInventory();
        for (int slot = 0; slot < inv.getContainerSize(); slot++) {
            ItemStack s = inv.getItem(slot);
            if (isOwnedBy(s, p.getUUID()) && magic.name().equals(data(s).getString("Magic"))) {
                ItemStack copy = s.copy();
                setCanon(copy, canon);
                CanonBook b = CanonBook.byId(canon);
                if (b != null) copy.set(DataComponents.CUSTOM_NAME, Component.literal(b.owner + "'s Grimoire").withStyle(ChatFormatting.GOLD));
                inv.setItem(slot, copy);
                return true;
            }
        }
        return false;
    }

    public static String leafName(int leaves) {
        return switch (leaves) { case 5 -> "Five-Leaf"; case 4 -> "Four-Leaf"; default -> "Three-Leaf"; };
    }

    public static CompoundTag data(ItemStack stack) {
        CustomData d = stack.get(DataComponents.CUSTOM_DATA);
        if (d == null) return new CompoundTag();
        CompoundTag t = d.copyTag();
        if (t.contains("Magic")) t.putString("Magic", com.newuniverse.nusmp.core.magic.profile.MagicKeys.successor(t.getString("Magic")));               // a book of a removed magic reads as the one that took over
        if (t.contains("Fusion")) t.putString("Fusion", com.newuniverse.nusmp.core.magic.profile.MagicKeys.successorPair(t.getString("Fusion")));
        return t;
    }

    public static boolean isOwnedBy(ItemStack stack, UUID id) {
        if (!(stack.getItem() instanceof GrimoireItem)) return false;
        CompoundTag tag = data(stack);
        return tag.hasUUID("Owner") && tag.getUUID("Owner").equals(id);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = data(stack);
        if (!tag.contains("Magic")) return;
        if (!tag.hasUUID("Owner")) tooltip.add(Component.literal("Unbound - right-click to bind (creative/admin)").withStyle(ChatFormatting.DARK_GRAY));
        GrimoireCover cover = cover(stack);
        String[] fused = tag.getString("Fusion").split(":");
        boolean fusion = fused.length == 2;
        if (tag.contains("BornName") && fusion) {
            tooltip.add(Component.literal(tag.getString("BornName") + " Magic").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
            tooltip.add(Component.literal("Born of " + MagicType.byName(fused[0]).displayName + " and " + MagicType.byName(fused[1]).displayName).withStyle(ChatFormatting.LIGHT_PURPLE));
        } else {
            tooltip.add(Component.literal(com.newuniverse.nusmp.grimoire.CanonNaming.named(tag.getString("Canon"), MagicType.byName(tag.getString("Magic")).displayName)).withStyle(ChatFormatting.AQUA));   // the character's name in front of the magic
            if (fusion) tooltip.add(Component.literal("Fused: " + MagicType.byName(fused[0]).displayName + " + " + MagicType.byName(fused[1]).displayName).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        tooltip.add(Component.literal(cover.kingdom.displayName).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal(cover.lore).withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
        if (com.newuniverse.nusmp.grimoire.CanonLeaves.on()) com.newuniverse.nusmp.grimoire.CanonTooltip.add(tooltip, cover);      // canon leaves: what the cover means, its luck or its devil's price
        tooltip.add(Component.literal(String.format("Spell power x%.2f, cost x%.2f", cover.damage * com.newuniverse.nusmp.grimoire.GrimoireLeafPower.factor(cover), cover.cost * com.newuniverse.nusmp.grimoire.GrimoireLeafPower.costFactor(cover))).withStyle(ChatFormatting.DARK_GRAY));
        BookLook look = look(stack);
        if (look.canon() != null) tooltip.add(Component.literal("The grimoire of " + look.canon().owner).withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
        tooltip.add(Component.literal("Cover ornament: " + look.motif().displayName()).withStyle(ChatFormatting.DARK_GRAY));
        if (tag.hasUUID("Owner")) tooltip.add(Component.literal("Owner: " + tag.getString("OwnerName")).withStyle(ChatFormatting.GRAY));
        Devil devil = Devil.byName(tag.getString("Devil"));
        if (devil != null) {
            tooltip.add(Component.literal("Devil: " + devil.displayName).withStyle(ChatFormatting.DARK_RED));
        }
    }
}
