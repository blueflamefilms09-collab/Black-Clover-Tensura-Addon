package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.rules.SummonRules;
import com.newuniverse.nusmp.skill.rules.SummonerRules;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Summoner card menu (6.71.0, owner): the Gacha's card screen, remade for Summoner and Summoner of Beginnings. UP: {@link Req} (open, or cast the card of one mode): an ask only; the server finds the skill the sender holds,
 * checks the mode is listed, rate-limits (10 ticks) and lets the skill's own onPressed do the unlock, cooldown, cap and cost checks. DOWN, to that player only: {@link View}. All numbers (costs, caps, unlock levels) stay in
 * SummonRules / SummonerRules; this class only reads them. Worst case: one small packet per ask, at most 17 entries.
 */
public final class SummonerNet {
    private SummonerNet() {}

    public static final int OPEN = 0, CAST = 1;
    public static volatile Consumer<View> clientView;
    private static final String LAST = "nusmp_summoner_menu_at";

    public record Req(int kind, int mode) implements CustomPacketPayload {
        public static final Type<Req> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "summoner_req"));
        public static final StreamCodec<FriendlyByteBuf, Req> STREAM_CODEC = StreamCodec.of((b, p) -> { b.writeByte(p.kind()); b.writeByte(p.mode()); }, b -> new Req(b.readUnsignedByte(), b.readUnsignedByte()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** state: 0 ready, 1 locked (opensAt = percent), 2 cooling down. */
    public record Entry(int mode, String name, int state, int opensAt) { }

    public record View(boolean ultimate, int level, int masteryPct, int summons, int cap, List<Entry> cards) implements CustomPacketPayload {
        public static final Type<View> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "summoner_view"));
        public static final StreamCodec<FriendlyByteBuf, View> STREAM_CODEC = StreamCodec.of((b, p) -> {
            b.writeBoolean(p.ultimate()); b.writeByte(p.level()); b.writeVarInt(p.masteryPct()); b.writeVarInt(p.summons()); b.writeVarInt(p.cap());
            int n = Math.min(p.cards().size(), SummonerRules.MODES_CANON);
            b.writeByte(n);
            for (int i = 0; i < n; i++) { Entry e = p.cards().get(i); b.writeByte(e.mode()); b.writeUtf(e.name(), 40); b.writeByte(e.state()); b.writeByte(e.opensAt()); }
        }, b -> {
            boolean u = b.readBoolean(); int lv = b.readUnsignedByte(), mp = b.readVarInt(), sm = b.readVarInt(), cap = b.readVarInt();
            int n = Math.min(b.readUnsignedByte(), SummonerRules.MODES_CANON);
            List<Entry> l = new ArrayList<>(n);
            for (int i = 0; i < n; i++) l.add(new Entry(b.readUnsignedByte(), b.readUtf(40), b.readUnsignedByte(), b.readUnsignedByte()));
            return new View(u, lv, mp, sm, cap, l);
        });
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** The Summoner the player holds, the Ultimate first. */
    private static Optional<ManasSkillInstance> held(ServerPlayer p) {
        var sk = SkillAPI.getSkillsFrom(p);
        Optional<ManasSkillInstance> u = sk.getSkill(NUSkills.LORD_OF_SUMMONS.get().getRegistryName());
        return u.isPresent() ? u : sk.getSkill(NUSkills.SUMMONER.get().getRegistryName());
    }

    public static void onReq(ServerPlayer p, int kind, int mode) {
        if (p.getServer() == null || !p.isAlive() || kind > CAST) return;
        long now = p.level().getGameTime();
        if (now - p.getPersistentData().getLong(LAST) < 10) return;
        p.getPersistentData().putLong(LAST, now);
        Optional<ManasSkillInstance> opt;
        try { opt = held(p); } catch (RuntimeException e) { return; }
        if (opt.isEmpty() || !(opt.get().getSkill() instanceof SummonerSkill s)) return;
        ManasSkillInstance inst = opt.get();
        if (kind == OPEN && NUConfig.summonerGrimoire()) { GrimoireServer.open(p); return; }   // 6.76.0: the open grimoire replaces how the menu looks (setting summonerScreen)
        if (kind == CAST) {
            if (mode < 0 || mode >= s.getModes(inst) || !listed(s, mode)) return;
            s.onPressed(inst, p, 0, mode);
        }
        PacketDistributor.sendToPlayer(p, view(p, inst, s));
    }

    private static boolean listed(SummonerSkill s, int mode) {
        if (NUConfig.summonerCanon()) return SummonerRules.listedCanon(mode, s.ultimate);
        return NUConfig.summonerRework() ? SummonerRules.listed(mode, s.ultimate) : mode < (s.ultimate ? 5 : 3);
    }

    static View view(ServerPlayer p, ManasSkillInstance inst, SummonerSkill s) {
        boolean canon = NUConfig.summonerCanon();
        double frac = NUSkill.masteryFrac(inst);
        List<Entry> l = new ArrayList<>();
        for (int m = 0; m < s.getModes(inst); m++) {
            if (!listed(s, m)) continue;
            boolean open = s.modeUnlocked(inst, p, m);
            int state = !open ? 1 : inst.onCoolDown(m) ? 2 : 0;
            int at = canon ? SummonerRules.canonUnlockPercent(m) : SummonerRules.unlockPercent(m);
            l.add(new Entry(m, s.getModeName(inst, m).getString(), state, Math.min(100, at)));
        }
        int cap = SummonRules.maxSummons(NUConfig.SUMMON_MAX.get(), NUConfig.SUMMON_MAX_MASTERED.get(), s.tier(inst, p));
        return new View(s.ultimate, SummonerRules.summoningLevel(frac), (int) Math.round(frac * 100), Summons.owned(p).size(), cap, l);
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1").optional();
        r.playToServer(Req.TYPE, Req.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer sp) onReq(sp, payload.kind(), payload.mode()); }));
        r.playToClient(View.TYPE, View.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { Consumer<View> c = clientView; if (c != null) c.accept(payload); }));
    }
}
