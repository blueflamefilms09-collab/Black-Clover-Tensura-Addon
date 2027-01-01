package com.newuniverse.nusmp.wizard.tower;

import com.newuniverse.nusmp.exam.ColiseumSite;
import com.newuniverse.nusmp.labyrinth.mega.entrance.EntranceSite;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.PistonEvent;

/**
 * 7.26.0: the great tower belongs to everyone, so nobody can break it, build in it or burn it, and no monster appears in it. The net is in the world's own block writers ({@code mixin.LevelGuardMixin}
 * asks {@link TowerSite#refuses}): it stops spells, fire, water, endermen and every other mod. The events here stop the ordinary ways first, so no item is lost, nothing drops twice and the player is told.
 */
public final class TowerGuard {
    private TowerGuard() {}

    private static final String TOLD = "nusmp_tower_told";
    private static final int TELL_EVERY = 80, PISTON_REACH = 13;

    static void register(IEventBus bus) {
        bus.addListener(EventPriority.HIGH, (BlockEvent.BreakEvent e) -> { if (e.getLevel() instanceof Level l && TowerSite.refuses(l, e.getPos())) { e.setCanceled(true); tell(e.getPlayer()); } });
        bus.addListener(EventPriority.HIGH, TowerGuard::onPlace);
        bus.addListener((ExplosionEvent.Detonate e) -> e.getAffectedBlocks().removeIf(p -> TowerSite.refuses(e.getLevel(), p)));
        bus.addListener((PlayerInteractEvent.LeftClickBlock e) -> { if (TowerSite.refuses(e.getLevel(), e.getPos())) { e.setCanceled(true); tell(e.getEntity()); } });
        bus.addListener(TowerGuard::onRightClick);
        bus.addListener((BlockEvent.BlockToolModificationEvent e) -> { if (e.getLevel() instanceof Level l && TowerSite.refuses(l, e.getPos())) e.setCanceled(true); });
        bus.addListener(TowerGuard::onPiston);
        bus.addListener((FinalizeSpawnEvent e) -> { if (e.getEntity().getType().getCategory() == MobCategory.MONSTER && natural(e.getSpawnType()) && (TowerSite.holds(e.getLevel().getLevel(), e.getEntity().blockPosition()) || EntranceSite.holds(e.getLevel().getLevel(), e.getEntity().blockPosition()) || ColiseumSite.holds(e.getLevel().getLevel(), e.getEntity().blockPosition()))) e.setSpawnCancelled(true); });
        bus.addListener((LivingIncomingDamageEvent e) -> { if (e.getEntity() instanceof Player p && e.getSource().getEntity() instanceof Player by && by != p && TowerSite.refusesHere(p.level(), p.blockPosition())) e.setCanceled(true); });        // no fights between players in here
        bus.addListener((LivingFallEvent e) -> { if (e.getEntity() instanceof Player p && !p.level().isClientSide() && (TowerSite.holds(p.level(), p.blockPosition()) || EntranceSite.holds(p.level(), p.blockPosition()))) e.setCanceled(true); });        // jump down the middle: the books are kind
    }

    private static boolean natural(MobSpawnType t) { return t != MobSpawnType.COMMAND && t != MobSpawnType.SPAWN_EGG && t != MobSpawnType.MOB_SUMMONED; }

    /** Beds, doors and tall plants too: every block they stand on is asked. */
    private static void onPlace(BlockEvent.EntityPlaceEvent e) {
        if (!(e.getLevel() instanceof Level level)) return;
        boolean refused = TowerSite.refuses(level, e.getPos());
        if (!refused && e instanceof BlockEvent.EntityMultiPlaceEvent m) refused = m.getReplacedBlockSnapshots().stream().anyMatch(s -> TowerSite.refuses(level, s.getPos()));
        if (!refused) return;
        e.setCanceled(true);
        tell(e.getEntity());
    }

    /** Only the hidden chest opens; a frame, a book for the lectern or bone meal would be used up for nothing. Eating, reading and casting are not clicks on a block and stay. */
    private static void onRightClick(PlayerInteractEvent.RightClickBlock e) {
        if (!TowerSite.refuses(e.getLevel(), e.getPos())) return;
        e.setUseItem(TriState.FALSE);
        if (!(e.getLevel().getBlockState(e.getPos()).getBlock() instanceof ChestBlock)) e.setUseBlock(TriState.FALSE);
        if (!(e.getItemStack().getItem() instanceof BlockItem) || !(e.getEntity() instanceof ServerPlayer p)) return;
        p.connection.send(new ClientboundContainerSetSlotPacket(-2, 0, e.getHand() == InteractionHand.MAIN_HAND ? p.getInventory().selected : Inventory.SLOT_OFFHAND, e.getItemStack()));        // their screen already counted one less
        tell(p);
    }

    private static void onPiston(PistonEvent.Pre e) {
        if (!(e.getLevel() instanceof Level level) || TowerSite.near(level, e.getPos(), 130) == null && EntranceSite.near(level, e.getPos(), 80) == null && ColiseumSite.near(level, e.getPos(), 100) == null) return;
        for (int i = 1; i <= PISTON_REACH; i++) if (TowerSite.refuses(level, e.getPos().relative(e.getDirection(), i))) { e.setCanceled(true); return; }
    }

    private static void tell(Entity who) {
        if (!(who instanceof Player p)) return;
        long now = p.level().getGameTime();
        CompoundTag d = p.getPersistentData();
        if (now >= d.getLong(TOLD) && now - d.getLong(TOLD) < TELL_EVERY) return;
        d.putLong(TOLD, now);
        if (EntranceSite.near(p.level(), p.blockPosition(), 60) != null) { p.displayClientMessage(Component.translatable("message.anime_multiverse.mega.gateway.holds").withStyle(ChatFormatting.GRAY), true); return; }
        if (ColiseumSite.near(p.level(), p.blockPosition(), 90) != null) { p.displayClientMessage(Component.literal("The coliseum belongs to everyone. Its stones stay where they are.").withStyle(ChatFormatting.GRAY), true); return; }
        p.displayClientMessage(Component.literal("The Grimoire Tower belongs to everyone. Its stones stay where they are.").withStyle(ChatFormatting.GRAY), true);
    }
}
