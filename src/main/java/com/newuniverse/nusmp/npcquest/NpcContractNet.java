package com.newuniverse.nusmp.npcquest;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.ArrayList;
import java.util.List;

/** Why: two small packets for the contract window: what the server says (bounded strings and lists) and the one button the client pressed (only the id; the server checks everything again). */
public final class NpcContractNet {
    private NpcContractNet() {}

    public record Row(String icon, String name, String note, boolean ok) {}
    public record Reward(String item, int count) {}

    public record View(int entity, String id, String name, String title, String quote, String task, List<Row> needs, List<Reward> rewards, int xp, int state, int progress, int target)
            implements CustomPacketPayload {
        public static final Type<View> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "npc_contract"));
        public static final StreamCodec<FriendlyByteBuf, View> CODEC = StreamCodec.of(View::write, View::read);

        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

        static String clip(String s, int max) { return s.length() <= max ? s : s.substring(0, max); }

        static void write(FriendlyByteBuf b, View v) {
            b.writeInt(v.entity);
            b.writeUtf(clip(v.id, 48), 48);
            b.writeUtf(clip(v.name, 48), 48);
            b.writeUtf(clip(v.title, 60), 60);
            b.writeUtf(clip(v.quote, 160), 160);
            b.writeUtf(clip(v.task, 100), 100);
            b.writeVarInt(Math.min(4, v.needs.size()));
            for (Row r : v.needs.subList(0, Math.min(4, v.needs.size()))) {
                b.writeUtf(clip(r.icon, 80), 80);
                b.writeUtf(clip(r.name, 60), 60);
                b.writeUtf(clip(r.note, 60), 60);
                b.writeBoolean(r.ok);
            }
            b.writeVarInt(Math.min(4, v.rewards.size()));
            for (Reward r : v.rewards.subList(0, Math.min(4, v.rewards.size()))) {
                b.writeUtf(clip(r.item, 80), 80);
                b.writeVarInt(r.count);
            }
            b.writeVarInt(v.xp);
            b.writeVarInt(v.state);
            b.writeVarInt(v.progress);
            b.writeVarInt(v.target);
        }

        static View read(FriendlyByteBuf b) {
            int entity = b.readInt();
            String id = b.readUtf(48), name = b.readUtf(48), title = b.readUtf(60), quote = b.readUtf(160), task = b.readUtf(100);
            List<Row> needs = new ArrayList<>();
            for (int i = 0, n = Math.max(0, Math.min(4, b.readVarInt())); i < n; i++) needs.add(new Row(b.readUtf(80), b.readUtf(60), b.readUtf(60), b.readBoolean()));
            List<Reward> rewards = new ArrayList<>();
            for (int i = 0, n = Math.max(0, Math.min(4, b.readVarInt())); i < n; i++) rewards.add(new Reward(b.readUtf(80), b.readVarInt()));
            return new View(entity, id, name, title, quote, task, needs, rewards, b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt());
        }
    }

    /** The seal was pressed: accept or hand in, whichever the server finds it to be. */
    public record Press(int entity, String id) implements CustomPacketPayload {
        public static final Type<Press> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "npc_contract_press"));
        public static final StreamCodec<FriendlyByteBuf, Press> CODEC = StreamCodec.of((b, p) -> {
            b.writeInt(p.entity);
            b.writeUtf(View.clip(p.id, 48), 48);
        }, b -> new Press(b.readInt(), b.readUtf(48)));

        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar("1").optional();
        r.playToClient(View.TYPE, View.CODEC, (p, ctx) -> ctx.enqueueWork(() -> com.newuniverse.nusmp.client.npcquest.NpcContractScreen.show(p)));
        r.playToServer(Press.TYPE, Press.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof net.minecraft.server.level.ServerPlayer sp) NpcContractService.press(sp, p);
        }));
    }
}
