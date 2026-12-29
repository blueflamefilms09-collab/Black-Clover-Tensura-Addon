package com.newuniverse.nusmp.labyrinth.mega.system;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Why: the pop-up line of the dungeon ({@link Toast}: a lang key, its arguments and a kind). It carries a KEY, not translated text, so each player reads it in their own language. An optional
 * channel; the handler runs on the client thread and is reached by name only inside the lambda, so a dedicated server never loads a client class. Strings are bounded.
 */
public final class SystemNet {
    private SystemNet() {}

    /**
     * A string cut to the length the wire format allows. Why: {@code writeUtf} THROWS on a string over its limit, and a packet is encoded later on the network
     * thread, where an exception disconnects the player. Every text must therefore be cut before it is written.
     */
    static String clip(String s, int max) { return s == null ? "" : s.length() <= max ? s : s.substring(0, max); }

    /**
     * One pop-up line.
     *
     * @param kind the colour and marker, as a {@link ToastKind#code()}
     * @param key  lang key of the message
     * @param args its arguments; an argument that starts with {@code @} is itself a lang key that the client translates (an entity name), anything else is shown as it is
     */
    public record Toast(int kind, String key, List<String> args) implements CustomPacketPayload {
        public static final Type<Toast> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "system_toast"));
        public static final StreamCodec<FriendlyByteBuf, Toast> CODEC = StreamCodec.of(Toast::write, Toast::read);
        /** The most arguments a toast carries. */
        public static final int MAX_ARGS = 4;

        public static Toast of(ToastKind kind, String key, String... args) {
            List<String> list = new ArrayList<>();
            for (String a : args) if (list.size() < MAX_ARGS) list.add(a == null ? "" : a);
            return new Toast(kind.code(), key, list);
        }

        @Override
        public Type<? extends CustomPacketPayload> type() { return TYPE; }

        static void write(FriendlyByteBuf b, Toast p) {
            b.writeByte(p.kind());
            b.writeUtf(clip(p.key(), 160), 160);
            int n = Math.min(p.args().size(), MAX_ARGS);
            b.writeByte(n);
            for (int i = 0; i < n; i++) b.writeUtf(clip(p.args().get(i), 96), 96);
        }

        static Toast read(FriendlyByteBuf b) {
            int kind = b.readByte();
            String key = b.readUtf(160);
            int n = Math.max(0, Math.min(b.readByte(), MAX_ARGS));
            List<String> args = new ArrayList<>(n);
            for (int i = 0; i < n; i++) args.add(b.readUtf(96));
            return new Toast(kind, key, args);
        }
    }

    /** Mod bus: registers the payload (an optional channel). The handler is client-only code, reached by name inside the lambda. */
    public static void register(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1").optional();
        r.playToClient(Toast.TYPE, Toast.CODEC, (p, ctx) -> ctx.enqueueWork(() -> com.newuniverse.nusmp.client.mega.system.SystemClient.receiveToast(p)));
    }
}
