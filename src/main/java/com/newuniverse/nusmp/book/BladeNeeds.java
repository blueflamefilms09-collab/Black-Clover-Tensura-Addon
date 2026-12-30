package com.newuniverse.nusmp.book;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.anim.WeaponStore;
import com.newuniverse.nusmp.anim.SwordDraw;
import com.newuniverse.nusmp.antimagic.AntiMagic;
import com.newuniverse.nusmp.book.BladeRules.Need;
import com.newuniverse.nusmp.heroweapon.rules.HeroRules;
import com.newuniverse.nusmp.heroweapon.rules.WeaponClass;
import com.newuniverse.nusmp.item.CuriosLink;
import com.newuniverse.nusmp.item.MagicWeaponItem;
import com.newuniverse.nusmp.item.NUItems;
import com.newuniverse.nusmp.item.WeaponMagicHelper;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.relics.Look;
import com.newuniverse.nusmp.relics.RelicBearer;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.EnumSet;
import java.util.Set;

/**
 * Why (owner): Asta starts with the Demon-Slayer and wins the other swords; a page of a sword the player does not have says so and costs nothing. Which pages: {@link BladeRules}.
 * Asked only when a page is cast or its text is shown; the inventory, the Curios slots and the swords stored in the grimoire count. Nothing per tick, no packet.
 */
public final class BladeNeeds {
    private BladeNeeds() {}

    private static final double PROPOSED = 0.15;                // docs/owner/grimoires/LANE_NOTES.md, waits for the owner
    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue ASTA, SWORD, STORE;
    private static final ModConfigSpec.DoubleValue CHANCE;
    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("blades");
        ASTA = b.comment("Anti-Magic pages named after the Demon-Dweller, the Demon-Destroyer or the Demon-Slasher work only for a player who has that sword.",
                "false = the old way: the pages work without the swords, and full mastery brings all three.").define("antiMagicPagesNeedTheirSword", true);
        CHANCE = b.comment("The chance, per cleared dungeon and per Anti-Magic holder near the altar, to win the next missing sword (Demon-Dweller, Demon-Destroyer, Demon-Slasher). 0 = off (shipped; "
                + PROPOSED + " is proposed). While it is 0 full mastery still brings the three swords; above 0 it no longer does.").defineInRange("antiMagicSwordChance", 0.0, 0.0, 1.0);
        SWORD = b.comment("Sword Magic is cast with a real sword in either hand (any item in the minecraft:swords tag, and this mod's own blades). Without one the page says so and costs nothing.",
                "false = the old way: no sword needed.").define("swordMagicNeedsASword", true);
        STORE = b.comment("The Anti-Magic grimoire stores the Demon-Dweller, the Demon-Destroyer and the Demon-Slasher like the Demon-Slayer. false = the old way: only the Demon-Slayer.",
                "Swords already in the book can always be drawn.").define("antiMagicStoresEverySword", true);
        b.pop();
        SPEC = b.build();
    }

    private static <T> T read(ModConfigSpec.ConfigValue<T> v) { try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); } }

    public static boolean asta() { return read(ASTA); }
    public static boolean byMastery() { return BladeRules.byMastery(asta(), read(CHANCE)); }

    public static void init(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, SPEC, "anime_multiverse/blades-server.toml");
        SelfTests.register("blades.asta", BladeNeeds::selfTest);
        SelfTests.register("blades.sword", BladeNeeds::swordTest);
        SelfTests.register("blades.returned", BladeNeeds::returnTest);
    }

    static Item item(Need n) {
        return switch (n) {
            case DWELLER -> NUItems.DEMON_DWELLER.get();
            case DESTROYER -> NUItems.DEMON_DESTROYER.get();
            case SLASHER -> NUItems.DEMON_SLASHER_KATANA.get();
        };
    }

    /** One of Asta's later swords, which the Anti-Magic grimoire may store. By item, not by name. */
    public static boolean storable(ItemStack s) {
        if (read(STORE)) for (Need n : Need.values()) if (s.is(item(n))) return true;
        return false;
    }

    /** Carried, worn in a Curios slot, or stored in the grimoire. Both sides. */
    static boolean has(Player p, ManasSkillInstance i, Need n) {
        Item it = item(n);
        for (ItemStack s : p.getInventory().items) if (s.is(it) && MagicWeaponItem.usableBy(s, p)) return true;
        for (ItemStack s : p.getInventory().offhand) if (s.is(it) && MagicWeaponItem.usableBy(s, p)) return true;
        for (ItemStack s : CuriosLink.equippedCached(p, 20)) if (s.is(it) && MagicWeaponItem.usableBy(s, p)) return true;
        return i != null && stored(i, it);
    }

    /** Is this weapon stored in the grimoire? */
    static boolean stored(ManasSkillInstance i, Item it) {
        String id = BuiltInRegistries.ITEM.getKey(it).toString();
        for (Tag t : i.getOrCreateTag().getList("StoredWeapons", Tag.TAG_COMPOUND))
            if (t instanceof net.minecraft.nbt.CompoundTag c && c.getCompound("Item").getString("id").equals(id)) return true;
        return false;
    }

    /** A sword for Sword Magic: the game's sword tag, this mod's sword tags, and this mod's own blades. */
    public static boolean isSword(ItemStack s) {
        if (s.isEmpty()) return false;
        if (s.is(net.minecraft.tags.ItemTags.SWORDS) || s.is(WeaponMagicHelper.SWORDS) || s.is(WeaponMagicHelper.GREATSWORDS)) return true;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(s.getItem());
        if (!NUSMP.MODID.equals(id.getNamespace()) || HeroRules.classOf(s) != WeaponClass.SWORD) return false;
        if (s.getItem() instanceof RelicBearer r) return r.relic().look() == Look.SWORD || r.relic().look() == Look.RAPIER;      // a relic says itself what it looks like
        return BladeRules.ownBlade(id.getPath());
    }

    private static boolean holdsSword(Player p) {
        for (ItemStack s : new ItemStack[]{p.getMainHandItem(), p.getOffhandItem()}) if (isSword(s) && MagicWeaponItem.usableBy(s, p)) return true;
        return false;
    }

    /** Why this page cannot be cast now, or null. Asked before anything is paid. */
    static String refuse(GrimoireBook book, ManasSkillInstance i, Player p, BookPage page) {
        if (book.getRegistryName() == null) return null;
        if (BladeRules.swordInHand(book.getRegistryName().getPath(), page.id())) return !read(SWORD) || holdsSword(p) ? null : "Sword Magic needs a real sword in your hand. Hold one to cast " + page.name() + ".";
        Need n = asta() ? BladeRules.of(book.getRegistryName().getPath(), page.id()) : null;
        return n == null || has(p, i, n) ? null : "You do not have the " + n.title + ". " + page.name() + " waits for it.";
    }

    /** The extra line of a page's text ({@code anime_multiverse.page.<book>.<page>}), or null. */
    public static Component line(Player p, String key) {
        String[] part = key.split("\\.");
        if (p == null || part.length != 4) return null;
        if (BladeRules.swordInHand(part[2], part[3])) return read(SWORD) ? Component.translatableWithFallback("anime_multiverse.blades.sword", "Needs a real sword in your hand.").withStyle(ChatFormatting.GOLD) : null;
        Need n = asta() ? BladeRules.of(part[2], part[3]) : null;
        if (n == null) return null;
        ManasSkillInstance i = SkillAPI.getSkillsFrom(p).getSkill(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, part[2])).orElse(null);
        return i == null || has(p, i, n) ? null
                : Component.translatableWithFallback("anime_multiverse.blades.missing", "You do not have the %s; this page waits for it.", n.title).withStyle(ChatFormatting.RED);
    }

    /** Opens Black Divider for an Anti-Magic holder: the one page that needs no sword but the first. */
    static void openFirst(GrimoireBook b, ManasSkillInstance i) {
        if (!asta()) return;
        for (int m = 1; m < b.familyCount(); m++) if (b.page(m).id().equals(BladeRules.FIRST_PAGE)) { if (!PageBits.has(i.getOrCreateTag(), PageBits.UNLOCKED, m)) GrimoireBook.unlock(i, m); return; }
    }

    // ---------------------------------------------------------------- the drop (switched off until the owner has chosen the chance)
    /** A dungeon was cleared here: one roll for each Anti-Magic holder near the altar. */
    public static void onCleared(ServerLevel sl, BlockPos altar) {
        double chance = read(CHANCE);
        if (chance <= 0 || !asta()) return;
        for (ServerPlayer p : sl.players()) if (p.blockPosition().closerThan(altar, 48)) roll(p, sl.random.nextDouble(), chance);
    }

    /** What the player won, or null. */
    private static Need roll(ServerPlayer p, double roll, double chance) {
        ManasSkillInstance i = AntiMagic.book(p).orElse(null);
        if (i == null) return null;
        Set<Need> missing = EnumSet.noneOf(Need.class);
        for (Need n : Need.values()) if (!has(p, i, n)) missing.add(n);
        Need won = BladeRules.drop(roll, chance, missing);
        if (won != null) give(p, won);
        return won;
    }

    private static void give(ServerPlayer p, Need n) {
        SwordDraw.draw(p, SwordDraw.ANTI_MAGIC, MagicWeaponItem.bound(item(n), p));
        p.sendSystemMessage(Component.translatableWithFallback("anime_multiverse.blades.won", "The %s answers your grimoire.", n.title).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.BOLD));
    }

    // ---------------------------------------------------------------- admin
    /** /multiverse blades check <player> | give <player> <sword> | roll <player> (a sure roll of the dungeon drop) */
    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("blades").requires(s -> s.hasPermission(2))
                .then(Commands.literal("check").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> {
                    ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                    ManasSkillInstance i = AntiMagic.book(p).orElse(null);
                    StringBuilder s = new StringBuilder("Anti-Magic grimoire: ").append(i != null);
                    for (Need n : Need.values()) s.append("; ").append(n.title).append(": ").append(has(p, i, n) ? "yes" : "no");
                    s.append("; sword in hand for Sword Magic: ").append(holdsSword(p));
                    s.append("; dungeon chance ").append(Math.round(read(CHANCE) * 100)).append("%; swords by mastery: ").append(byMastery());
                    ctx.getSource().sendSuccess(() -> Component.literal(s.toString()), false);
                    return 1;
                })))
                .then(Commands.literal("give").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("sword", StringArgumentType.word())
                        .suggests((c, b) -> { for (Need n : Need.values()) b.suggest(n.name().toLowerCase(java.util.Locale.ROOT)); return b.buildFuture(); }).executes(ctx -> {
                            String want = StringArgumentType.getString(ctx, "sword");
                            for (Need n : Need.values()) if (n.name().equalsIgnoreCase(want)) {
                                give(EntityArgument.getPlayer(ctx, "player"), n);
                                ctx.getSource().sendSuccess(() -> Component.literal("Gave the " + n.title + "."), true);
                                return 1;
                            }
                            ctx.getSource().sendFailure(Component.literal("Unknown sword (dweller, destroyer or slasher)."));
                            return 0;
                        }))))
                .then(Commands.literal("roll").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> {
                    Need n = roll(EntityArgument.getPlayer(ctx, "player"), 0, 1);
                    ctx.getSource().sendSuccess(() -> Component.literal(n == null ? "Nothing: no Anti-Magic grimoire, or no sword is missing." : "Won the " + n.title + "."), true);
                    return 1;
                })));
    }

    // ---------------------------------------------------------------- self-test
    private static Result swordTest(MinecraftServer server) {
        if (!read(SWORD)) return Result.fail("swordMagicNeedsASword does not default to true");
        for (Item yes : new Item[]{net.minecraft.world.item.Items.WOODEN_SWORD, net.minecraft.world.item.Items.NETHERITE_SWORD, NUItems.LICHT_DWELLER.get(), NUItems.LICHT_DESTROYER.get(),
                NUItems.DEMON_SLAYER.get(), NUItems.MIASMA_KATANA.get(), NUItems.SPELL_FORGED_RAPIER.get(), NUItems.ELSDOCIA.get()})
            if (!isSword(new ItemStack(yes))) return Result.fail(yes + " does not count as a sword");
        for (Item no : new Item[]{net.minecraft.world.item.Items.DIAMOND_AXE, net.minecraft.world.item.Items.TRIDENT, net.minecraft.world.item.Items.STICK, NUItems.CLUB_OF_ROT.get(), NUItems.DOOM_HAMMER.get()})
            if (isSword(new ItemStack(no))) return Result.fail(no + " counts as a sword");
        GrimoireBook b = NUSkills.BOOK_SWORD.get();
        ServerPlayer p = SelfTests.player(server.overworld(), "blades_sword", 0.5, 100, 0.5);
        ManasSkillInstance i = b.createDefaultInstance();
        try {
            p.getInventory().clearContent();
            int ruled = 0;
            for (int m = 0; m < b.familyCount(); m++) if (refuse(b, i, p, b.page(m)) != null) ruled++;
            if (ruled != BladeRules.SWORD_IN_HAND.size()) return Result.fail(ruled + " pages ask for a sword, not " + BladeRules.SWORD_IN_HAND.size());
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
            for (int m = 0; m < b.familyCount(); m++) if (refuse(b, i, p, b.page(m)) != null) return Result.fail(b.page(m).id() + " is shut with a sword in the hand");
            return Result.ok(ruled + " pages need a sword in the hand");
        } finally {
            p.getInventory().clearContent();
        }
    }

    /** A grimoire that is lost gives its weapons back once, and a grimoire that comes back does not hold them again. */
    private static Result returnTest(MinecraftServer server) {
        ServerPlayer p = SelfTests.player(server.overworld(), "blades_returned", 0.5, 100, 0.5);
        var skills = SkillAPI.getSkillsFrom(p);
        ResourceLocation id = NUSkills.BOOK_SWORD.getId();
        net.minecraft.world.entity.item.ItemEntity drop = null;
        try {
            skills.forgetSkill(id);
            if (!com.newuniverse.nusmp.blackclover.GrimoireGuard.teach(skills, com.newuniverse.nusmp.skill.FreeLearn.of(NUSkills.BOOK_SWORD.get()), net.minecraft.network.chat.Component.empty())) return Result.fail("the stand-in could not learn Sword Magic");
            ManasSkillInstance i = skills.getSkill(id).orElseThrow();
            p.getInventory().clearContent();
            ItemStack mine = new ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD), other = new ItemStack(net.minecraft.world.item.Items.IRON_SWORD);
            mine.setDamageValue(7);
            if (!WeaponStore.put(p, i, mine.copy()) || !WeaponStore.put(p, i, other.copy())) return Result.fail("the weapons could not be stored");
            skills.forgetSkill(id);
            int same = 0;
            for (ItemStack s : p.getInventory().items) if (ItemStack.matches(s, mine) || ItemStack.matches(s, other)) same++;
            if (same != 2) return Result.fail(same + " of 2 weapons came back when the grimoire was lost");
            if (WeaponStore.hasStored(i)) return Result.fail("the lost grimoire still holds the weapons: they would exist twice when it is learned again");
            drop = WeaponStore.dropFor(p, mine.copy());
            var saved = drop.saveWithoutId(new net.minecraft.nbt.CompoundTag());
            if (!saved.hasUUID("Owner") || !saved.getUUID("Owner").equals(p.getUUID())) return Result.fail("a weapon that does not fit lies on the ground for everybody");
            return Result.ok("two weapons came back once; one that does not fit lies there for its owner only");
        } finally {
            if (drop != null) drop.discard();
            skills.forgetSkill(id);
            p.getInventory().clearContent();
        }
    }

    private static Result selfTest(MinecraftServer server) {
        if (!asta() || read(CHANCE) != 0) return Result.fail("the shipped settings are not: rule on, dungeon chance off");
        GrimoireBook b = NUSkills.BOOK_ANTI_MAGIC.get();
        ServerPlayer p = SelfTests.player(server.overworld(), "blades_asta", 0.5, 100, 0.5);
        ManasSkillInstance i = b.createDefaultInstance();
        try {
            p.getInventory().clearContent();
            int waiting = 0;
            for (var e : BladeRules.ANTI_MAGIC.entrySet()) {
                BookPage page = null;
                for (int m = 0; m < b.familyCount(); m++) if (b.page(m).id().equals(e.getKey())) page = b.page(m);
                if (page == null) return Result.fail("no page " + e.getKey());
                if (refuse(b, i, p, page) == null) return Result.fail(e.getKey() + " is open without its sword");
                p.getInventory().setItem(3, new ItemStack(item(e.getValue())));
                if (refuse(b, i, p, page) != null) return Result.fail(e.getKey() + " is shut with its sword");
                p.getInventory().clearContent();
                waiting++;
            }
            for (Need n : Need.values()) {
                ItemStack sword = new ItemStack(item(n));
                sword.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("mine"));
                if (!WeaponStore.fits(b, sword)) return Result.fail("the grimoire does not store the " + n.title);
                boolean[] counts = {false};
                ItemStack back = WeaponStore.roundTrip(p, i, sword.copy(), () -> counts[0] = has(p, i, n));
                if (!counts[0]) return Result.fail("the stored " + n.title + " does not count for its pages");
                if (!ItemStack.matches(back, sword)) return Result.fail("the " + n.title + " comes out of the grimoire changed");
                if (has(p, i, n)) return Result.fail("the " + n.title + " is still in the grimoire after it was drawn");
            }
            if (WeaponStore.fits(b, new ItemStack(net.minecraft.world.item.Items.IRON_SWORD))) return Result.fail("the Anti-Magic grimoire stores any sword");
            if (!WeaponStore.fits(NUSkills.BOOK_SWORD.get(), new ItemStack(NUItems.DEMON_DWELLER.get()))) return Result.fail("Sword Magic no longer stores the Demon-Dweller");
            openFirst(b, i);
            for (int m = 1; m < b.familyCount(); m++) if (b.page(m).id().equals(BladeRules.FIRST_PAGE))
                return GrimoireBook.isUnlocked(i, m) && refuse(b, i, p, b.page(m)) == null ? Result.ok(waiting + " pages wait for their sword, Black Divider is open") : Result.fail("Black Divider is not open at the start");
            return Result.fail("no page " + BladeRules.FIRST_PAGE);
        } finally {
            p.getInventory().clearContent();
        }
    }
}
