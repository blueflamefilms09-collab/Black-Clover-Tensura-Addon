package com.newuniverse.nusmp.blackclover;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Transformation armour overlays (0.38): temporary, state-driven armour that appears on a mage while a high-tier mode is active.
 * It never uses an armour slot: the server keeps the mode and its end time in the player's persistent data, and
 * {@link ModePayload} tells the player and everyone tracking them, so the client layer ({@code client.mode.ModeArmorLayer})
 * swaps it on the instant the spell is cast and drops it when the mode ends.
 *
 * <p>Triggers: Spirit Dive on the Wind book or Spirit of Zephyr ({@link Mode#WIND_SPIRIT_DIVE}), Spirit Dive on the Fire book
 * ({@link Mode#FIRE_SPIRIT_DIVE}), Black Asta or the Anti-Magic Spirit Lord's Black Form ({@link Mode#DEMON}), Thunder Fiend
 * and Black Lightning Battle Fiend ({@link Mode#LIGHTNING_GOD}), Valkyrie Dress ({@link Mode#VALKYRIE}), and (1.43.0) the four Devil Unite modes
 * of the Shadow book ({@link Mode#DEVIL_EQUUS}, {@link Mode#DEVIL_CANIS}, {@link Mode#DEVIL_FELIS}, {@link Mode#DEVIL_GALLUS}).
 */
public final class ModeArmor {
    /** Append only: the ordinal goes over the network. */
    public enum Mode { NONE, WIND_SPIRIT_DIVE, FIRE_SPIRIT_DIVE, DEMON, LIGHTNING_GOD, VALKYRIE,
        /** 1.43.0: Nacht Faust's Devil Unite modes (shadow.UniteState): Slotos, Gimodelo, Plumede, Walgner. */
        DEVIL_EQUUS, DEVIL_CANIS, DEVIL_FELIS, DEVIL_GALLUS,
        /**
         * Wind Spirit Dive overlay v2: the overlay of the mage whose bound grimoire is Yuno's. WIRE ONLY: the server keeps (and {@link #active} returns) {@link #WIND_SPIRIT_DIVE}; {@link #start} sends this
         * ordinal to the clients instead when the wearer is Yuno-tier, so the client draws the new coat, crown and wings ({@code client.mode.ModeArmorWindV2}) and every other Wind user keeps the old overlay.
         */
        WIND_SPIRIT_DIVE_YUNO,
        /** Unite Mode: Canis x Equus: Gimodelo's head and claws on Slotos' plate. A look only (book.DressedPages); the stats of the two modes are not on. */
        DEVIL_CANIS_EQUUS,
        /** Spirit of Zephyr, the first form (owner: "half of his body", half a crown): the left half of WIND_SPIRIT_DIVE and of its Yuno variant. WIRE ONLY, like the Yuno variant: the server keeps WIND_SPIRIT_DIVE. */
        WIND_ZEPHYR, WIND_ZEPHYR_YUNO,
        /** Black Asta in two steps (book.AstaUnion): the half and the full Devil Union. {@link #DEMON} stays the look of the old rule. */
        DEMON_HALF, DEMON_FULL }

    public static final String KEY = "nusmp_mode_armor", UNTIL = "nusmp_mode_armor_until", YUNO = "nusmp_mode_armor_yuno", FORM = "nusmp_mode_armor_form";

    private ModeArmor() {}

    /** Put {@code mode} on for {@code ticks} (replaces any other mode). */
    public static void start(ServerPlayer p, Mode mode, int ticks) { start(p, mode, ticks, 0); }

    /** {@code form}: which of Yuno's five worn forms this is (1 Zephyr, 2 Boreas, 3 Euros, 4 Notos, 5 Saint; 0 = none of them, a dive). Zephyr covers the left half. It means something for the wind overlay alone. */
    public static void start(ServerPlayer p, Mode mode, int ticks, int form) {
        long until = p.level().getGameTime() + ticks;
        p.getPersistentData().putInt(KEY, mode.ordinal());
        p.getPersistentData().putLong(UNTIL, until);
        boolean yuno = mode == Mode.WIND_SPIRIT_DIVE && yunoTier(p);                         // one grimoire read; start() runs once a second while a dive holds
        p.getPersistentData().putBoolean(YUNO, yuno);
        p.getPersistentData().putInt(FORM, form);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new ModePayload(p.getId(), wire(p, mode), ticks));
    }

    /** The mode the clients are told about: the Wind Spirit Dive of a Yuno-tier wearer is the Yuno variant, everything else is the mode itself. Pure. */
    public static Mode wire(Mode mode, boolean yuno) { return wire(mode, yuno, false); }

    public static Mode wire(Mode mode, boolean yuno, boolean half) { return Mode.valueOf(com.newuniverse.nusmp.book.ModeArmorWindV2Rules.wireName(mode.name(), yuno, half)); }

    /** What a client is told about the mode a player wears: its number, and over it which of the five forms. */
    private static int wire(ServerPlayer p, Mode m) {
        int form = m == Mode.WIND_SPIRIT_DIVE ? p.getPersistentData().getInt(FORM) : 0;
        return wire(m, p.getPersistentData().getBoolean(YUNO), form == 1).ordinal() | form << FORM_BITS;
    }

    /** Where the number of the form begins in {@link ModePayload#mode}. */
    public static final int FORM_BITS = 8;

    /** True when the wearer's Spirit Dive tier is Yuno's (the bound grimoire is Yuno's and the server allows the character tier); false on any failure. */
    private static boolean yunoTier(ServerPlayer p) {
        try {
            return com.newuniverse.nusmp.book.SpiritDiveForm.gradeOf(p, com.newuniverse.nusmp.book.SpiritDivePieces.Element.WIND) == com.newuniverse.nusmp.book.SpiritDiveTier.Grade.YUNO;
        } catch (RuntimeException | LinkageError e) {
            return false;
        }
    }

    /** End {@code mode} now, if it is the one showing (null = whatever is showing). */
    public static void stop(ServerPlayer p, Mode mode) {
        Mode now = active(p);
        if (now == Mode.NONE || (mode != null && now != mode)) return;
        p.getPersistentData().putLong(UNTIL, 0);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new ModePayload(p.getId(), Mode.NONE.ordinal(), 0));
    }

    public static Mode active(ServerPlayer p) {
        if (p.level().getGameTime() >= p.getPersistentData().getLong(UNTIL)) return Mode.NONE;
        int o = p.getPersistentData().getInt(KEY);
        return o > 0 && o < Mode.values().length ? Mode.values()[o] : Mode.NONE;
    }

    // ---------------------------------------------------------------- events
    public static void onStartTracking(PlayerEvent.StartTracking e) {
        if (!(e.getEntity() instanceof ServerPlayer watcher) || !(e.getTarget() instanceof ServerPlayer target)) return;
        Mode m = active(target);
        com.newuniverse.nusmp.book.AstaUnion.onStartTracking(watcher, target);
        if (m == Mode.NONE) return;
        int left = (int) (target.getPersistentData().getLong(UNTIL) - target.level().getGameTime());
        PacketDistributor.sendToPlayer(watcher, new ModePayload(target.getId(), wire(target, m), left));
    }

    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        com.newuniverse.nusmp.book.AstaUnion.onLogin(p);
        Mode m = active(p);
        if (m != Mode.NONE) PacketDistributor.sendToPlayer(p, new ModePayload(p.getId(), wire(p, m),
                (int) (p.getPersistentData().getLong(UNTIL) - p.level().getGameTime())));
    }

    public static void onDeath(LivingDeathEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) stop(p, null);
    }

    // ---------------------------------------------------------------- network
    /** Player {@code entityId} wears {@code mode} (ordinal, 0 = none; from bit {@link #FORM_BITS} on which of the five spirit forms) for {@code ticks} more ticks. */
    public record ModePayload(int entityId, int mode, int ticks) implements CustomPacketPayload {
        public static final Type<ModePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "mode_armor"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ModePayload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, ModePayload::entityId,
                ByteBufCodecs.VAR_INT, ModePayload::mode,
                ByteBufCodecs.VAR_INT, ModePayload::ticks,
                ModePayload::new);

        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** Mod-bus listener. The handler only runs on clients, so the client class is never loaded on a server. */
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(ModePayload.TYPE, ModePayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> com.newuniverse.nusmp.client.mode.ModeArmorClient.receive(payload.entityId(), payload.mode(), payload.ticks())));
        com.newuniverse.nusmp.book.AstaUnion.registerPayload(event.registrar("1").optional());
    }
}
