package com.newuniverse.nusmp.item;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Which katana a player wears on the hip (client/KatanaSheathLayer). Other players' hotbars are not synced by the game, so the server says it: the katana in the main hand (its sheath then hangs empty),
 * else the first one in the hotbar, else nothing. Cost: nine slots per player twice a second; one tiny packet to the watchers only when the answer changes, and one when a player starts watching.
 */
public final class SheathSync {
    private SheathSync() {}

    /** The katanas that have a sheath (weapon_meshes/sheath). */
    public static final Set<String> KATANAS = Set.of("demon_slasher_katana", "miasma_infused_katana", "bloodbound_katana", "hakurou_school_practice_katana", "selection_hopefuls_bokken",
            "katana_of_carnage", "katana_of_the_crimson_shogun", "shadowsteel_katana", "corpse_eater", "ilmare_gin_the_starlight_silver", "dragon_tooth_blade_red", "wavebreaker",
            "kusanagi_the_grass_cutter", "hellblaze_the_demon_sin", "void_origin_katana", "shishou_form_katana", "vassal_katana", "vassal_katana__white_tiger_katana", "vassal_katana__siderite_katana",
            "vassal_katana__soul_eater_katana", "vassal_katana__sakura_stone_katana", "legendary_sword__wind_king_katana");

    /** Client side: entity id -> the katana it wears. Filled only by the packet. */
    public static final Map<Integer, String> WORN = new ConcurrentHashMap<>();
    private static final Map<UUID, String> SERVER = new ConcurrentHashMap<>();

    public record Worn(int entity, String katana) implements CustomPacketPayload {
        public static final Type<Worn> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "katana_sheath"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Worn> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Worn::entity, ByteBufCodecs.stringUtf8(64), Worn::katana, Worn::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterPayloadHandlersEvent e) -> e.registrar("1").optional().playToClient(Worn.TYPE, Worn.STREAM_CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            if (p.katana().isEmpty()) WORN.remove(p.entity());
            else WORN.put(p.entity(), p.katana());
        })));
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post e) -> {
            if (!(e.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 10 != 0) return;
            String now = wears(sp);
            if (!now.equals(SERVER.getOrDefault(sp.getUUID(), ""))) {
                SERVER.put(sp.getUUID(), now);
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(sp, new Worn(sp.getId(), now));
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.StartTracking e) -> {
            if (e.getTarget() instanceof ServerPlayer target && e.getEntity() instanceof ServerPlayer watcher)
                PacketDistributor.sendToPlayer(watcher, new Worn(target.getId(), SERVER.getOrDefault(target.getUUID(), "")));
        });
        // after a respawn or a dimension change say it again on the next check, also when it is "nothing" now ("?" is never an answer, and no katana for a client)
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent e) -> SERVER.put(e.getEntity().getUUID(), "?"));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> SERVER.put(e.getEntity().getUUID(), "?"));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> SERVER.remove(e.getEntity().getUUID()));
    }

    /** The sheathed katana this stack is (a hero weapon counts in its katana form, {@code <id>__<form>}), or "". */
    public static String katana(ItemStack stack) {
        if (stack.isEmpty()) return "";
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!id.getNamespace().equals("anime_multiverse")) return "";
        String path = id.getPath();
        if (stack.getItem() instanceof com.newuniverse.nusmp.heroweapon.HeroWeaponItem) {
            String form = com.newuniverse.nusmp.heroweapon.HeroComponents.form(stack);
            if (!"base".equals(form)) path = path + "__" + form;
        }
        return KATANAS.contains(path) ? path : "";
    }

    private static String wears(ServerPlayer p) {
        String held = katana(p.getMainHandItem());
        for (int i = 0; held.isEmpty() && i < 9; i++) held = katana(p.getInventory().getItem(i));
        return held;
    }
}
