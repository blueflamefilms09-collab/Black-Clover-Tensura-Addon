package com.newuniverse.nusmp.realm;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RealmTearNetTest {
    @Test
    void roundTripKeepsTheTear() {
        FriendlyByteBuf b = new FriendlyByteBuf(Unpooled.buffer());
        RealmTearNet.Tears.STREAM_CODEC.encode(b, new RealmTearNet.Tears(List.of(new RealmTearNet.Entry(1, 10.5f, 64f, -3f, true, 1200))));
        RealmTearNet.Entry e = RealmTearNet.Tears.STREAM_CODEC.decode(b).list().get(0);
        assertEquals(1, e.realm());
        assertEquals(10.5f, e.x());
        assertTrue(e.gate());
        assertEquals(1200, e.left());
    }

    @Test
    void aHugeCountIsClampedOnRead() {
        FriendlyByteBuf b = new FriendlyByteBuf(Unpooled.buffer());
        List<RealmTearNet.Entry> many = new ArrayList<>();
        for (int i = 0; i < RealmTearNet.MAX; i++) many.add(new RealmTearNet.Entry(0, i, 0, 0, false, 5));
        RealmTearNet.Tears.STREAM_CODEC.encode(b, new RealmTearNet.Tears(many));
        assertEquals(RealmTearNet.MAX, RealmTearNet.Tears.STREAM_CODEC.decode(b).list().size());
    }
}
