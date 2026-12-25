package com.newuniverse.nusmp.skill.pact;

import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * The two packets of the deal skills: UP {@link Ask} (open a page, write the book, sign, refuse, take back, end, copy, settings) and DOWN {@link Tell} (the desk, the contract list, a book, a result, a voice line). Both carry one
 * small compound (at most 64 KiB, read with an accounter); the server checks the sender (alive, has the skill where one is needed), rate-limits every sender to one ask per 5 ticks, validates every field and sends the answer
 * to that player only. Worst case: one small packet each way per press; the desk lists at most 200 skills, 36 items and 60 players, the list 60 deals.
 */
public final class PactNet {
    private PactNet() {}

    public static volatile Consumer<CompoundTag> clientTell;
    private static final String LAST = "nusmp_pact_ask_at";

    public record Ask(CompoundTag tag) implements CustomPacketPayload {
        public static final Type<Ask> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "pact_ask"));
        public static final StreamCodec<FriendlyByteBuf, Ask> STREAM_CODEC = StreamCodec.of((b, p) -> b.writeNbt(p.tag()), b -> new Ask(read(b)));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record Tell(CompoundTag tag) implements CustomPacketPayload {
        public static final Type<Tell> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "pact_tell"));
        public static final StreamCodec<FriendlyByteBuf, Tell> STREAM_CODEC = StreamCodec.of((b, p) -> b.writeNbt(p.tag()), b -> new Tell(read(b)));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    private static CompoundTag read(FriendlyByteBuf b) {
        Tag t = b.readNbt(NbtAccounter.create(65536L));
        return t instanceof CompoundTag c ? c : new CompoundTag();
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1").optional();
        r.playToServer(Ask.TYPE, Ask.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer sp) onAsk(sp, payload.tag()); }));
        r.playToClient(Tell.TYPE, Tell.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { Consumer<CompoundTag> c = clientTell; if (c != null) c.accept(payload.tag()); }));
    }

    public static void toClient(ServerPlayer p, CompoundTag t) {
        if (p != null && p.connection != null) PacketDistributor.sendToPlayer(p, new Tell(t));
    }

    /** A skill key pressed: tell the client to open the scroll at this page (0 Make a Deal, 1 Contract Book, 2 End a Deal, 3 Storage). The screen asks for its own data. */
    public static void open(ServerPlayer p, int page, boolean ult) {
        CompoundTag t = new CompoundTag();
        t.putString("op", "open"); t.putInt("page", page); t.putBoolean("ult", ult); t.putBoolean("maker", PactService.isMaker(p));
        PactStore.Player d = PactStore.get(p.getServer()).player(p.getUUID());
        t.putInt("voice", d.voice); t.putInt("lang", d.lang); t.putInt("vol", d.volume); t.putBoolean("off", d.offersOff);
        toClient(p, t);
        if (!d.tutorialDone) {                                              // first use: the voice explains the skill in three lines (the "?" page repeats them)
            d.tutorialDone = true;
            PactStore.get(p.getServer()).setDirty();
            PactVoice.say(p, "how_1");
        }
    }

    public static String reason(String key) {
        return switch (key) {
            case "off" -> "Silver Tongue is switched off on this server.";
            case "not_maker" -> "Only a deal maker can write a book.";
            case "too_many" -> "You have too many running deals.";
            case "bad_goods" -> "Something in this deal is not allowed.";
            case "goods_missing" -> "Somebody does not have what he promises.";
            case "no_such_player" -> "There is nobody by that name online.";
            case "own_book" -> "You cannot sign your own book.";
            case "protected" -> "That skill cannot be traded.";
            case "reserved" -> "That skill is already promised in another deal.";
            case "too_much" -> "That is more than the limit for deals allows.";
            case "used" -> "This book is used up or taken back.";
            case "not_in_hand" -> "Hold the book in your hand to sign it.";
            case "other_name" -> "This book is written for somebody else.";
            case "maker_away" -> "The maker is not online.";
            case "too_far" -> "The maker is too far away.";
            case "no_room" -> "Somebody has no room in his inventory.";
            case "second_yes" -> "This is a very bad deal for you. Press Sign again to confirm.";
            case "no_way_out" -> "This deal has no way out for you.";
            case "fight" -> "Not during a fight.";
            case "offers_off" -> "He does not take books from others.";
            case "no_free_hand" -> "He has no free hand.";
            default -> key;
        };
    }

    private static void result(ServerPlayer p, String op, String why) {
        CompoundTag t = new CompoundTag();
        t.putString("op", "result"); t.putString("for", op); t.putBoolean("ok", why.isEmpty()); t.putString("why", why); t.putString("text", why.isEmpty() ? "" : reason(why));
        toClient(p, t);
    }

    // ------------------------------------------------------------------ server side

    static void onAsk(ServerPlayer p, CompoundTag t) {
        MinecraftServer server = p.getServer();
        if (server == null || !p.isAlive() || !PactConfig.enabled()) return;
        long now = server.getTickCount();
        if (now - p.getPersistentData().getLong(LAST) < 5) return;
        p.getPersistentData().putLong(LAST, now);
        String op = t.getString("op");
        if (op.length() > 16) return;
        PactStore st = PactStore.get(server);
        UUID deal = t.hasUUID("deal") ? t.getUUID("deal") : null;
        switch (op) {
            case "desk" -> { if (PactService.isMaker(p)) toClient(p, desk(p, st)); else result(p, op, "not_maker"); }
            case "list" -> toClient(p, list(p, st));
            case "write" -> {
                String why = PactService.isMaker(p) ? writeFrom(p, t) : "not_maker";
                result(p, op, why);
            }
            case "sign" -> { if (deal != null) result(p, op, PactService.sign(p, deal, t.getBoolean("twice"))); }
            case "refuse" -> { if (deal != null) result(p, op, PactService.refuse(p, deal)); }
            case "takeback" -> { if (deal != null) { result(p, op, PactService.takeBack(p, deal)); toClient(p, list(p, st)); } }
            case "end" -> { if (deal != null) { result(p, op, PactService.requestEnd(p, deal)); toClient(p, list(p, st)); } }
            case "copy" -> { if (deal != null) { result(p, op, PactService.copy(p, deal)); toClient(p, list(p, st)); } }
            case "book" -> { if (deal != null) sendBook(p, deal); }
            case "peek" -> toClient(p, peek(p, t.getString("name")));
            case "storage" -> { if (PactService.isMaker(p) || PactService.hasClientSkill(p)) PactStorage.open(p); }
            case "set" -> {
                PactStore.Player d = st.player(p.getUUID());
                d.voice = Math.max(0, Math.min(3, t.getInt("voice"))); d.lang = Math.max(0, Math.min(1, t.getInt("lang")));
                d.volume = Math.max(0, Math.min(100, t.getInt("vol"))); d.offersOff = t.getBoolean("off");
                st.setDirty();
                PactVoice.say(p, "chosen");
            }
            default -> { }
        }
    }

    private static String writeFrom(ServerPlayer p, CompoundTag t) {
        List<PactGood> gives = goods(t.getList("gives", Tag.TAG_COMPOUND)), gets = goods(t.getList("gets", Tag.TAG_COMPOUND));
        if (gives == null || gets == null) return "bad_goods";
        List<int[]> items = new ArrayList<>();
        ListTag il = t.getList("items", Tag.TAG_COMPOUND);
        for (int i = 0; i < il.size() && i < PactDeal.MAX_GOODS; i++) items.add(new int[]{il.getCompound(i).getInt("slot"), il.getCompound(i).getInt("n")});
        int way = Math.max(0, Math.min(3, t.getInt("way")));
        PactService.Draft d = new PactService.Draft(t.getString("title"), t.getString("print"), t.getString("target"), Math.max(0, t.getLong("hours")), t.getBoolean("one"), t.getBoolean("nv"),
                PactDeal.WayOut.values()[way], gives, gets, items, t.getString("cmob"), t.getInt("cn"));
        return PactService.write(p, d);
    }

    /** Reads goods the client wrote. Null when the list is too long or a kind is unknown. Items of the maker's own side never come this way (they come as slots). */
    private static List<PactGood> goods(ListTag l) {
        if (l.size() > PactDeal.MAX_GOODS) return null;
        List<PactGood> out = new ArrayList<>();
        for (int i = 0; i < l.size(); i++) {
            CompoundTag c = l.getCompound(i);
            try {
                PactGood.Kind k = PactGood.Kind.valueOf(c.getString("k"));
                PactRules.How how = PactRules.How.values()[Math.max(0, Math.min(2, c.getInt("how")))];
                out.add(new PactGood(k, c.getString("id"), c.getDouble("n"), how, Math.max(0L, c.getLong("h")), ""));
            } catch (IllegalArgumentException bad) {
                return null;
            }
        }
        return out;
    }

    static CompoundTag desk(ServerPlayer p, PactStore st) {
        CompoundTag t = new CompoundTag();
        t.putString("op", "desk");
        t.putBoolean("ult", PactService.isUltimate(p));
        t.putInt("running", st.runningAsMaker(p.getUUID()));
        t.putInt("limit", PactConfig.activeDeals(PactService.isUltimate(p)));
        t.putDouble("power", PactService.dealPower(st, p.getUUID()));
        t.putString("name", PactService.nameOf(p));
        ListTag skills = new ListTag();
        try {
            for (ManasSkillInstance i : SkillAPI.getSkillsFrom(p).getLearnedSkills()) {
                ManasSkill sk = i.getSkill();
                if (!PactGoods.tradeable(sk) || skills.size() >= 200) continue;
                CompoundTag c = new CompoundTag();
                c.putString("id", sk.getRegistryName().toString()); c.putString("name", sk.getName().getString()); c.putInt("rank", PactGoods.rank(sk).ordinal());
                skills.add(c);
            }
        } catch (RuntimeException ignored) { /* no skills to list */ }
        t.put("skills", skills);
        ListTag items = new ListTag();
        for (int s = 0; s < p.getInventory().items.size(); s++) {
            ItemStack stack = p.getInventory().items.get(s);
            if (stack.isEmpty()) continue;
            CompoundTag c = new CompoundTag();
            c.putInt("slot", s); c.putString("name", stack.getHoverName().getString()); c.putInt("count", stack.getCount());
            items.add(c);
        }
        t.put("items", items);
        ListTag players = new ListTag();
        MinecraftServer server = p.getServer();
        if (server != null) for (ServerPlayer o : server.getPlayerList().getPlayers()) {
            if (o == p || players.size() >= 60) continue;
            CompoundTag c = new CompoundTag();
            c.putString("name", o.getGameProfile().getName()); c.putString("tname", PactService.nameOf(o)); c.putDouble("debt", PactDebts.owed(st, o.getUUID()));
            players.add(c);
        }
        t.put("players", players);
        return t;
    }

    /** The tradeable skills of a named player who is online (what an Appraisal would show anyway), so the desk can offer them in the "They give" list. At most 200. */
    static CompoundTag peek(ServerPlayer p, String name) {
        CompoundTag t = new CompoundTag();
        t.putString("op", "peek"); t.putString("name", name == null ? "" : name);
        ListTag skills = new ListTag();
        MinecraftServer server = p.getServer();
        ServerPlayer o = server == null || name == null || name.length() > 32 ? null : server.getPlayerList().getPlayerByName(name);
        if (o != null && o != p && PactService.isMaker(p)) {
            try {
                for (ManasSkillInstance i : SkillAPI.getSkillsFrom(o).getLearnedSkills()) {
                    ManasSkill sk = i.getSkill();
                    if (!PactGoods.tradeable(sk) || skills.size() >= 200) continue;
                    CompoundTag c = new CompoundTag();
                    c.putString("id", sk.getRegistryName().toString()); c.putString("name", sk.getName().getString()); c.putInt("rank", PactGoods.rank(sk).ordinal());
                    skills.add(c);
                }
            } catch (RuntimeException ignored) { /* nothing to show */ }
        }
        t.put("skills", skills);
        return t;
    }

    static CompoundTag list(ServerPlayer p, PactStore st) {
        CompoundTag t = new CompoundTag();
        t.putString("op", "list");
        t.putBoolean("maker", PactService.isMaker(p));
        PactStore.Player data = st.player(p.getUUID());
        t.putInt("kept", data.kept); t.putInt("broken", data.broken); t.putDouble("debt", PactDebts.owed(st, p.getUUID()));
        List<PactDeal> mine = new ArrayList<>();
        for (PactDeal d : st.deals.values()) if (d.party(p.getUUID())) mine.add(d);
        mine.sort((a, b) -> Long.compare(b.createdAt, a.createdAt));
        ListTag l = new ListTag();
        for (PactDeal d : mine) {
            if (l.size() >= 60) break;
            CompoundTag c = new CompoundTag();
            boolean isMaker = d.maker.equals(p.getUUID());
            c.putUUID("id", d.id); c.putString("no", d.number()); c.putString("title", d.title); c.putString("status", d.status.name()); c.putBoolean("maker", isMaker);
            c.putString("other", isMaker ? (d.targetName.isEmpty() ? "anybody" : d.targetName) : d.makerName);
            c.putString("text", PactWords.sentence(d, PactService::nameOfId));
            c.putBoolean("one", d.oneTime); c.putBoolean("mayEnd", d.mayEnd(p.getUUID())); c.putInt("faults", d.faults); c.putDouble("debt", d.debt);
            c.putString("task", d.condN > 0 ? d.condDone + "/" + d.condN + " " + PactService.nameOfId(d.condMob) : ""); c.putLong("left", d.durationMillis <= 0 || !d.running() ? -1L : Math.max(0L, d.signedAt + d.durationMillis - System.currentTimeMillis()));
            l.add(c);
        }
        t.put("deals", l);
        return t;
    }

    public static void sendBook(ServerPlayer p, UUID id) {
        MinecraftServer server = p.getServer();
        if (server == null) return;
        PactStore st = PactStore.get(server);
        PactDeal d = st.deals.get(id);
        if (d == null) { result(p, "book", "used"); return; }
        if (!d.party(p.getUUID()) && d.status != PactDeal.Status.OPEN) { result(p, "book", "used"); return; }
        CompoundTag t = new CompoundTag();
        t.putString("op", "book");
        t.putUUID("id", id); t.putString("no", d.number()); t.putString("title", d.title); t.putString("status", d.status.name());
        t.putString("maker", d.makerName); t.putString("target", d.targetName); t.putString("print", d.print); t.putBoolean("ult", d.ultimate);
        t.putString("text", PactWords.sentence(d, PactService::nameOfId));
        t.put("gives", lines(d.targetGives)); t.put("gets", lines(d.targetGets));
        double a = PactWorth.side(d.targetGives, PactGoods::rank, PactService.ep(p)), b = PactWorth.side(d.targetGets, PactGoods::rank, 1e6);
        t.putDouble("balance", PactRules.balance(a, b));
        t.putBoolean("red", PactRules.needsSecondYes(a, b));
        boolean mine = d.maker.equals(p.getUUID());
        t.putBoolean("canSign", d.status == PactDeal.Status.OPEN && !mine && (d.target == null || d.target.equals(p.getUUID())));
        t.putBoolean("mine", mine);
        t.putDouble("makerDebt", PactDebts.owed(st, d.maker));
        t.putString("you", PactService.nameOf(p));
        PactGood worst = PactWorth.worst(d.targetGives, PactGoods::rank, PactService.ep(p));
        t.putString("worst", worst == null ? "" : PactWords.good(worst, PactService::nameOfId));
        ListTag rules = new ListTag();
        rules.add(StringTag.valueOf(d.durationMillis <= 0 ? "For ever" : "Runs " + PactWords.duration(d.durationMillis / 3600_000L).substring(4)));
        rules.add(StringTag.valueOf("Way out: " + switch (d.wayOut) { case AGREED -> "when both agree"; case MAKER -> "the maker may end it"; case TARGET -> "you may end it"; case BOTH -> "either may end it"; }));
        if (d.noViolence) rules.add(StringTag.valueOf("No violence between the two of you"));
        rules.add(StringTag.valueOf(d.oneTime ? "One time: this book is used up" : "The maker may write it again for others"));
        if (d.condN > 0) rules.add(StringTag.valueOf("Task: defeat " + d.condN + " x " + PactService.nameOfId(d.condMob) + " (" + d.condDone + " done)"));
        t.put("rules", rules);
        toClient(p, t);
    }

    private static ListTag lines(List<PactGood> gs) {
        ListTag l = new ListTag();
        for (PactGood g : gs) l.add(StringTag.valueOf(PactWords.good(g, PactService::nameOfId)));
        return l;
    }
}
