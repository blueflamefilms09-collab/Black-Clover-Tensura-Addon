package com.newuniverse.nusmp.realm;

import com.newuniverse.nusmp.realm.RealmRules.Realm;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Why (5.34.0): the Magic Room. A witch's key that opens a small private room of your own in the Witches' Forest dimension: a sealed, lit study with a bed, a chest, a brewing corner, an
 * enchanting table and shelves. Use it anywhere to step in, use it inside to step out (to where you came from, through the realm's own return). The room is built once per player on first use
 * (about 700 blocks), at a slot far from the village (slot = a number kept per player UUID, 32 blocks apart), and never rebuilt. The key is not used up.
 * Server only. Cost: one build per player, ever; nothing per tick.
 */
public final class MagicRoomKeyItem extends Item {
    private static final int BASE = 20000, SPACING = 32, PER_ROW = 64, Y = 120;

    public MagicRoomKeyItem(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer p)) return InteractionResultHolder.sidedSuccess(held, level.isClientSide);
        if (RealmService.realmOf(level) == Realm.WITCHES) {
            RealmService.leave(p);
            return InteractionResultHolder.consume(held);
        }
        if (RealmService.realmOf(level) != null) {
            p.displayClientMessage(Component.literal("The key only turns in the Witches' Forest or the world outside.").withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(held);
        }
        ServerLevel to = p.server.getLevel(RealmService.key(Realm.WITCHES));
        if (to == null) {
            p.displayClientMessage(Component.literal("The way is closed: the Witches' Forest is not loaded.").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(held);
        }
        MagicRoomData d = MagicRoomData.get(p.server);
        int slot = d.slotOf(p.getUUID());
        int ox = BASE + (slot % PER_ROW) * SPACING, oz = BASE + (slot / PER_ROW) * SPACING;
        if (d.built.add(slot)) { build(to, ox, oz); d.setDirty(); }
        CompoundTag back = new CompoundTag();
        back.putString("dim", level.dimension().location().toString());
        back.putDouble("x", p.getX());
        back.putDouble("y", p.getY());
        back.putDouble("z", p.getZ());
        p.getPersistentData().put(RealmService.BACK, back);
        p.teleportTo(to, ox + 0.5, Y + 1, oz + 0.5, p.getYRot(), 0f);
        p.displayClientMessage(Component.literal("Your Magic Room").withStyle(ChatFormatting.LIGHT_PURPLE), true);
        return InteractionResultHolder.consume(held);
    }

    /** An 11 x 11 room, 5 high inside, a little furniture. Flag 2 (no neighbour updates), 730 blocks. */
    static void build(ServerLevel lvl, int ox, int oz) {
        BlockState wall = Blocks.SPRUCE_PLANKS.defaultBlockState(), floor = Blocks.DARK_OAK_PLANKS.defaultBlockState(), air = Blocks.AIR.defaultBlockState();
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) for (int y = -1; y <= 5; y++) {
            boolean edge = Math.abs(x) == 5 || Math.abs(z) == 5;
            BlockState s = y == -1 ? floor : y == 5 ? wall : edge ? wall : air;
            lvl.setBlock(new BlockPos(ox + x, Y + y, oz + z), s, 2);
        }
        put(lvl, ox, oz, -4, 0, -4, Blocks.RED_BED.defaultBlockState());
        put(lvl, ox, oz, 4, 0, -4, Blocks.CHEST.defaultBlockState());
        put(lvl, ox, oz, 3, 0, -4, Blocks.CHEST.defaultBlockState());
        put(lvl, ox, oz, 4, 0, 4, Blocks.ENCHANTING_TABLE.defaultBlockState());
        put(lvl, ox, oz, -4, 0, 4, Blocks.BREWING_STAND.defaultBlockState());
        put(lvl, ox, oz, -3, 0, 4, Blocks.CAULDRON.defaultBlockState());
        for (int i = -2; i <= 2; i++) { put(lvl, ox, oz, i, 0, 4, Blocks.BOOKSHELF.defaultBlockState()); put(lvl, ox, oz, i, 1, 4, Blocks.BOOKSHELF.defaultBlockState()); }
        put(lvl, ox, oz, 0, 4, 0, Blocks.LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
        put(lvl, ox, oz, -4, 3, 0, Blocks.SEA_LANTERN.defaultBlockState());
        put(lvl, ox, oz, 4, 3, 0, Blocks.SEA_LANTERN.defaultBlockState());
    }

    private static void put(ServerLevel l, int ox, int oz, int x, int y, int z, BlockState s) { l.setBlock(new BlockPos(ox + x, Y + y, oz + z), s, 2); }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatableWithFallback("item.anime_multiverse.magic_room_key.tip", "Use: step into your own Magic Room. Use again inside: step back out.").withStyle(ChatFormatting.GRAY));
    }
}
