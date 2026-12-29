package com.newuniverse.nusmp.cloak;

import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.item.NUItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** The Cloak Table: its block and items, the one packet it sends, and the server's word on what sewing costs. The screen only asks. */
public final class CloakTable {
    private CloakTable() {}

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(NUSMP.MODID);
    public static final DeferredBlock<CloakTableBlock> BLOCK = BLOCKS.register("cloak_table", () -> new CloakTableBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5f).sound(SoundType.WOOD).noOcclusion().ignitedByLava()));
    public static final DeferredItem<BlockItem> TABLE_ITEM = NUItems.ITEMS.register("cloak_table", () -> new BlockItem(BLOCK.get(), new Item.Properties()));
    public static final DeferredItem<CloakItem> CLOAK = NUItems.ITEMS.register("cloak", () -> new CloakItem(new Item.Properties().stacksTo(1)));

    /** Set by the client at start-up; null on a dedicated server. */
    public static volatile Consumer<BlockPos> clientOpen;

    /** {@code change}: the cloak in the main hand is changed, else a new one is made. */
    public record Sew(BlockPos at, CloakDesign design, boolean change) implements CustomPacketPayload {
        public static final Type<Sew> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "cloak_sew"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Sew> STREAM_CODEC = StreamCodec.of((b, s) -> { b.writeBlockPos(s.at); CloakDesign.STREAM.encode(b, s.design); b.writeBoolean(s.change); },
                b -> new Sew(b.readBlockPos(), CloakDesign.STREAM.decode(b), b.readBoolean()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** One piece of a squad's armour: {@link SquadGear}. */
    public record Gear(BlockPos at, int squad, int piece) implements CustomPacketPayload {
        public static final Type<Gear> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "cloak_gear"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Gear> STREAM_CODEC = StreamCodec.of((b, g) -> { b.writeBlockPos(g.at); b.writeByte(g.squad); b.writeByte(g.piece); }, b -> new Gear(b.readBlockPos(), b.readByte(), b.readByte()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    static void payloads(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("1"); r.playToServer(Sew.TYPE, Sew.STREAM_CODEC, CloakTable::handle); r.playToServer(Gear.TYPE, Gear.STREAM_CODEC, CloakTable::handleGear);
    }

    private static boolean mayUse(ServerPlayer p, BlockPos at) {
        if (p.isSpectator() || !p.isAlive() || p.getCooldowns().isOnCooldown(CLOAK.get())) return false;
        boolean near = p.canInteractWithBlock(at, 4) && p.level().isLoaded(at) && p.level().getBlockState(at).getBlock() instanceof CloakTableBlock;
        return near || p.hasPermissions(2);                                          // admins may open the screen anywhere (/multiverse menu cloak_table)
    }

    private static void handleGear(Gear g, IPayloadContext c) {
        if (!(c.player() instanceof ServerPlayer p) || !mayUse(p, g.at)) return;
        p.getCooldowns().addCooldown(CLOAK.get(), 5);
        String wrong = gear(p, g.squad, g.piece);
        if (wrong != null) p.displayClientMessage(Component.translatable("cloak.anime_multiverse." + wrong), true);
    }

    /** One of {@code what} out of {@code stacks}; false if there is none. */
    public static boolean takeOne(List<ItemStack> stacks, Ingredient what) {
        for (ItemStack s : stacks) if (!s.isEmpty() && what.test(s)) { s.shrink(1); return true; }
        return false;
    }

    /** A squad piece for the ingredients of its crafting recipe; nothing is taken unless everything is there. The answer: null, or what is wrong. */
    static String gear(ServerPlayer p, int squad, int piece) {
        if (!CloakConfig.squadGear() || !SquadGear.exists(squad, piece)) return "off";
        var recipe = p.server.getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, SquadGear.item(squad, piece))).orElse(null);
        if (recipe == null) return "off";                                            // a datapack took the recipe away: the table does not sew it either
        List<Ingredient> need = recipe.value().getIngredients().stream().filter(i -> !i.isEmpty()).toList();
        if (!p.isCreative()) {
            List<ItemStack> trial = p.getInventory().items.stream().map(ItemStack::copy).toList();
            for (Ingredient i : need) if (!takeOne(trial, i)) return "missing";
            for (Ingredient i : need) takeOne(p.getInventory().items, i);
        }
        p.getInventory().placeItemBackInInventory(recipe.value().getResultItem(p.registryAccess()).copy());
        p.level().playSound(null, p.blockPosition(), SoundEvents.UI_LOOM_TAKE_RESULT, SoundSource.PLAYERS, 1, 1);
        return null;
    }

    private static void handle(Sew s, IPayloadContext c) {
        if (!(c.player() instanceof ServerPlayer p) || !mayUse(p, s.at)) return;
        p.getCooldowns().addCooldown(CLOAK.get(), 5);
        String wrong = sew(p, s.design, s.change);
        if (wrong != null) p.displayClientMessage(Component.translatable("cloak.anime_multiverse." + wrong), true);
    }

    public static CloakRules.Need need(CloakDesign d, CloakDesign old) {
        List<String> cores = CloakCores.clean(d.cores(), CloakConfig.cores());
        return old == null ? CloakRules.need(d.cut(), d.badge(), cores, false, 0, 0, List.of(), CloakConfig.wool(), CloakConfig.string())
                : CloakRules.need(d.cut(), d.badge(), cores, true, old.cut(), old.badge(), old.cores(), CloakConfig.wool(), CloakConfig.string());
    }

    static int count(Player p, Predicate<ItemStack> what) { int n = 0; for (ItemStack s : p.getInventory().items) if (!s.isEmpty() && what.test(s)) n += s.getCount(); return n; }
    public static int wool(Player p) { return count(p, s -> s.is(ItemTags.WOOL)); }
    public static int string(Player p) { return count(p, s -> s.is(Items.STRING)); }
    public static int dye(Player p, int dye) { return count(p, s -> s.is(DyeItem.byColor(DyeColor.byId(dye)))); }
    public static int core(Player p, String id) { return count(p, s -> is(s, id)); }
    private static boolean is(ItemStack s, String id) { return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals(id); }

    /** Nothing is taken unless everything is there. The answer: null, or what is wrong. */
    static String sew(ServerPlayer p, CloakDesign want, boolean change) {
        if (!CloakConfig.on()) return "off";
        ItemStack held = p.getMainHandItem();
        if (change && !(held.getItem() instanceof CloakItem)) return "hold_it";
        CloakDesign old = change ? CloakDesign.of(held) : null, d = new CloakDesign(want.cut(), want.badge(), CloakCores.clean(want.cores(), CloakConfig.cores()));
        if (d.equals(old)) return "same";
        CloakRules.Need n = need(d, old);
        if (!p.isCreative()) {
            if (wool(p) < n.wool() || string(p) < n.string()) return "missing";
            for (int dye : n.dyes()) if (dye(p, dye) < 1) return "missing";
            for (String c : n.cores()) if (core(p, c) < 1) return "missing";
            take(p, s -> s.is(ItemTags.WOOL), n.wool()); take(p, s -> s.is(Items.STRING), n.string());
            for (int dye : n.dyes()) take(p, s -> s.is(DyeItem.byColor(DyeColor.byId(dye))), 1);
            for (String c : n.cores()) take(p, s -> is(s, c), 1);
        }
        if (change) d.on(held); else p.getInventory().placeItemBackInInventory(d.on(new ItemStack(CLOAK.get())));
        if (!p.isCreative()) for (String c : n.back()) { ItemStack s = new ItemStack(CloakItem.core(c)); if (!s.isEmpty()) p.getInventory().placeItemBackInInventory(s); }
        CloakBoot.award(p, "cloak_sewn"); if (!d.cores().isEmpty()) CloakBoot.award(p, "cloak_core");
        p.level().playSound(null, p.blockPosition(), SoundEvents.UI_LOOM_TAKE_RESULT, SoundSource.PLAYERS, 1, 1);
        return null;
    }

    private static void take(Player p, Predicate<ItemStack> what, int n) {
        for (ItemStack s : p.getInventory().items) if (n > 0 && !s.isEmpty() && what.test(s)) { int k = Math.min(n, s.getCount()); s.shrink(k); n -= k; }
    }
}
