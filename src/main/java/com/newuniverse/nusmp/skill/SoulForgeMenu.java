package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.avatar.AvatarSoulForgeConfig;
import com.newuniverse.nusmp.avatar.item.SoulForgeBlock;
import com.newuniverse.nusmp.skill.avatarpath.AvatarGod;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.storage.TensuraStorages;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;

/**
 * The server half of the Soul Forge screen (setting {@code soulForgeScreen}). DOWN: {@link View}, what this player can evolve and what is missing. UP: {@link Act}, an ask only: the prices and rules are the ones of
 * {@link SoulForgeEvolution}, looked at again here. Cost: one packet (about 60 bytes per skill) when the block is used and per press, at most four presses a second; nothing per tick, nothing kept but the time of the last press.
 */
public final class SoulForgeMenu {
    private SoulForgeMenu() {}

    public static final int GIVE = 0, FORGE = 1, MAX_ROWS = 64;
    public static volatile Consumer<View> clientView;
    private static final Map<ServerPlayer, Integer> LAST = new WeakHashMap<>();

    /** {@code needEp}: 0 = enough EP; {@code special}: Creator of Avatars still misses one of its own conditions. */
    public record Row(ResourceLocation from, ResourceLocation to, int mastery, ResourceLocation offering, int need, int have, long needEp, boolean special) { }

    /** {@code evolved}: the Unique Skill this answer has just changed, or null. {@code open}: open the screen; otherwise only an open screen takes it. */
    public record View(boolean open, BlockPos forge, List<Row> rows, int cores, int empty, int hearts, boolean free, boolean strong, ResourceLocation evolved) implements CustomPacketPayload {
        public static final Type<View> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "soul_forge_view"));
        public static final StreamCodec<FriendlyByteBuf, View> STREAM_CODEC = StreamCodec.of((b, v) -> {
            b.writeBoolean(v.open); b.writeBlockPos(v.forge); b.writeByte(v.rows.size());
            for (Row r : v.rows) { b.writeResourceLocation(r.from); b.writeResourceLocation(r.to); b.writeByte(r.mastery); b.writeResourceLocation(r.offering); b.writeVarInt(r.need); b.writeVarInt(r.have); b.writeVarLong(r.needEp); b.writeBoolean(r.special); }
            b.writeVarInt(v.cores); b.writeVarInt(v.empty); b.writeVarInt(v.hearts); b.writeBoolean(v.free); b.writeBoolean(v.strong); b.writeNullable(v.evolved, FriendlyByteBuf::writeResourceLocation);
        }, b -> {
            boolean open = b.readBoolean(); BlockPos at = b.readBlockPos(); int n = b.readUnsignedByte(); List<Row> l = new ArrayList<>();
            for (int i = 0; i < n; i++) l.add(new Row(b.readResourceLocation(), b.readResourceLocation(), b.readUnsignedByte(), b.readResourceLocation(), b.readVarInt(), b.readVarInt(), b.readVarLong(), b.readBoolean()));
            return new View(open, at, l, b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readBoolean(), b.readBoolean(), b.readNullable(FriendlyByteBuf::readResourceLocation));
        });
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record Act(int kind, BlockPos forge, ResourceLocation skill) implements CustomPacketPayload {
        public static final Type<Act> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "soul_forge_act"));
        public static final StreamCodec<FriendlyByteBuf, Act> STREAM_CODEC = StreamCodec.of((b, a) -> { b.writeByte(a.kind); b.writeBlockPos(a.forge); b.writeResourceLocation(a.skill); }, b -> new Act(b.readUnsignedByte(), b.readBlockPos(), b.readResourceLocation()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1").optional();
        r.playToServer(Act.TYPE, Act.STREAM_CODEC, (a, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer p) act(p, a); }));
        r.playToClient(View.TYPE, View.STREAM_CODEC, (v, ctx) -> ctx.enqueueWork(() -> { Consumer<View> c = clientView; if (c != null) c.accept(v); }));
    }

    /** The block was used (or an admin asked). False: the screen is off, or skills do not evolve here, and the old way answers. */
    public static boolean open(ServerPlayer p, BlockPos forge) {
        if (!AvatarSoulForgeConfig.evolveAtForge() || !AvatarSoulForgeConfig.screen() || !NUGameRules.skillEvolution(p.level())) return false;
        PacketDistributor.sendToPlayer(p, view(p, forge, true, null));
        return true;
    }

    /** A press on the screen. Only at a Soul Forge within reach; an admin (permission 2) may do it anywhere. */
    public static void act(ServerPlayer p, Act a) {
        Integer last = LAST.get(p);
        if (last != null && Math.abs(p.tickCount - last) < 5) return;
        LAST.put(p, p.tickCount);
        if (!p.isAlive() || p.isSpectator() || !AvatarSoulForgeConfig.evolveAtForge() || !AvatarSoulForgeConfig.screen() || !NUGameRules.skillEvolution(p.level())) return;
        if (!p.hasPermissions(2) && !(p.canInteractWithBlock(a.forge, 4) && p.level().getBlockState(a.forge).getBlock() instanceof SoulForgeBlock)) return;
        ResourceLocation evolved = null;
        if (a.kind == GIVE) SoulForgeEvolution.give(p);
        else if (a.kind == FORGE && SoulForgeEvolution.forge(p, a.forge, a.skill)) evolved = a.skill;
        PacketDistributor.sendToPlayer(p, view(p, a.forge, false, evolved));
    }

    public static View view(ServerPlayer p, BlockPos forge, boolean open, ResourceLocation evolved) {
        var skills = SkillAPI.getSkillsFrom(p);
        var soul = TensuraStorages.getExistenceFrom(p);
        double ep = soul == null ? 0 : soul.getEP();
        List<Row> rows = new ArrayList<>();
        for (SkillEvolution.Pair e : SkillEvolution.ultimates()) {
            var own = skills.getSkill(e.base().getRegistryName());
            if (own.isEmpty() || rows.size() >= MAX_ROWS || skills.getSkill(e.ult().getRegistryName()).isPresent()) continue;
            var o = SoulForgeEvolution.offering(e.base().getRegistryName().getPath());
            boolean full = own.get().isMastered(p);
            int mastery = full ? 100 : (int) Math.max(0, Math.min(99, 100.0 * own.get().getMastery() / Math.max(1, own.get().getMaxMastery())));
            rows.add(new Row(e.base().getRegistryName(), e.ult().getRegistryName(), mastery, BuiltInRegistries.ITEM.getKey(o.item()), o.count(), SoulForgeEvolution.offered(p, o),
                    e.needEp() > ep ? (long) Math.ceil(e.needEp()) : 0, e.base() == NUSkills.CREATOR_OF_AVATARS.get() && !AvatarGod.meets(p)));
        }
        float cost = AvatarSoulForgeConfig.soulHealth();
        return new View(open, forge, rows, SoulForgeEvolution.souls(p), SoulForgeEvolution.empties(p), (int) Math.ceil(cost / 2), p.hasInfiniteMaterials(), p.getHealth() > cost, evolved);
    }
}
