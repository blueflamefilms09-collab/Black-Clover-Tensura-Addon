package com.newuniverse.nusmp.skill.pact;

import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.skill.SkillMsg;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Every rule of a deal, decided on the SERVER (docs/owner/silver_tongue_pack/SILVER_TONGUE.md, "The contract book" and "Signing"). The screens only ask. What the maker promises is taken out of his hands when
 * the book is written (items; skills and attribute shares are reserved), the book carries only the deal's number, and signing runs {@link PactRules#whyNot} once more on live facts: one thing wrong and the
 * reason comes back with NOTHING changed; all right and every good changes hands in one step (skills first, because a veto can still undo them; then items; then the status). Per tick cost: none.
 * {@link #sweep} runs once every 5 seconds for the whole server and reads only the OPEN and RUNNING deals; reconcile touches only players who are part of one.
 */
public final class PactService {
    private PactService() {}

    /** What the desk sends: everything the maker chose. Items of the maker's side come as inventory slots, the server turns them into goods. */
    public record Draft(String title, String print, String targetName, long hours, boolean oneTime, boolean noViolence, PactDeal.WayOut way,
                        List<PactGood> targetGives, List<PactGood> targetGets, List<int[]> makerItems, String condMob, int condN) {
    }

    // ------------------------------------------------------------------ who is a deal maker

    public static Optional<ManasSkillInstance> makerInstance(ServerPlayer p) {
        try {
            Skills sk = SkillAPI.getSkillsFrom(p);
            Optional<ManasSkillInstance> u = sk.getSkill(NUSkills.MEPHISTO.get().getRegistryName());
            return u.isPresent() ? u : sk.getSkill(NUSkills.SILVER_TONGUE.get().getRegistryName());
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    public static boolean isMaker(ServerPlayer p) { return PactConfig.enabled() && makerInstance(p).isPresent(); }

    public static boolean isUltimate(ServerPlayer p) {
        try { return SkillAPI.getSkillsFrom(p).getSkill(NUSkills.MEPHISTO.get().getRegistryName()).isPresent(); } catch (RuntimeException e) { return false; }
    }

    public static boolean hasClientSkill(ServerPlayer p) {
        try { return SkillAPI.getSkillsFrom(p).getSkill(NUSkills.CLIENT_UNDER_CONTRACT.get().getRegistryName()).isPresent(); } catch (RuntimeException e) { return false; }
    }

    static double ep(ServerPlayer p) {
        if (p == null) return 0.0;
        try { return Math.max(0.0, EnergyHelper.getMaxEP(p)); } catch (RuntimeException | LinkageError ignored) { return 0.0; }
    }

    public static String nameOf(ServerPlayer p) {
        try {
            IExistence ex = TensuraStorages.getExistenceFrom(p);
            String n = ex == null ? null : ex.getName();
            if (n != null && !n.isBlank()) return n.length() > 32 ? n.substring(0, 32) : n;
        } catch (RuntimeException | LinkageError ignored) { /* no Tensura name: the Minecraft name */ }
        return p.getGameProfile().getName();
    }

    private static ServerPlayer online(MinecraftServer s, UUID id) { return id == null ? null : s.getPlayerList().getPlayer(id); }

    private static void say(ServerPlayer p, String key, String fallback, Object... args) {
        if (p != null) p.displayClientMessage(SkillMsg.t(key, fallback, args).withStyle(ChatFormatting.GOLD), false);
    }

    private static String clean(String s, int max) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length() && b.length() < max; i++) { char c = s.charAt(i); if (c >= 32 && c != 127 && c != '§') b.append(c); }
        return b.toString().trim();
    }

    // ------------------------------------------------------------------ write the book

    /** Returns "" when the book was written and is in the maker's hands; else the reason key (nothing changed). */
    public static String write(ServerPlayer maker, Draft d) {
        if (!PactConfig.enabled()) return "off";
        if (!isMaker(maker)) return "not_maker";
        MinecraftServer server = maker.getServer();
        if (server == null) return "off";
        PactStore st = PactStore.get(server);
        boolean ult = isUltimate(maker);
        if (st.runningAsMaker(maker.getUUID()) >= PactConfig.activeDeals(ult)) return "too_many";

        List<PactGood> gives = new ArrayList<>(d.targetGives()), gets = new ArrayList<>();
        for (int[] it : d.makerItems()) {                                                          // the maker's items come as slots
            if (gets.size() >= PactDeal.MAX_GOODS) return "bad_goods";
            PactGood g = PactGoods.itemFromSlot(maker, it[0], it[1]);
            if (g == null) return "goods_missing";
            gets.add(g);
        }
        gets.addAll(d.targetGets());
        if (gives.size() > PactDeal.MAX_GOODS || gets.size() > PactDeal.MAX_GOODS || gives.isEmpty() && gets.isEmpty()) return "bad_goods";
        for (PactGood g : gives) if (!g.valid() || g.kind() == PactGood.Kind.DEAL_POWER) return "bad_goods";
        for (PactGood g : gets) if (!g.valid()) return "bad_goods";

        ServerPlayer tp = null;
        String tn = clean(d.targetName(), 32);
        if (!tn.isEmpty()) {
            tp = server.getPlayerList().getPlayerByName(tn);
            if (tp == null) return "no_such_player";
            if (tp.getUUID().equals(maker.getUUID())) return "own_book";
        }
        String bad = checkMakerSide(maker, st, gets);
        if (!bad.isEmpty()) return bad;
        for (PactGood g : gives) if (g.kind() == PactGood.Kind.SKILL) { var sk = PactGoods.skill(g); if (sk == null || !PactGoods.tradeable(sk)) return "protected"; }

        PactDeal deal = new PactDeal(UUID.randomUUID());
        deal.maker = maker.getUUID(); deal.makerName = nameOf(maker);
        deal.target = tp == null ? null : tp.getUUID(); deal.targetName = tp == null ? "" : nameOf(tp);
        deal.title = clean(d.title(), PactDeal.MAX_TITLE);
        if (deal.title.isEmpty()) deal.title = deal.makerName + "'s deal";
        deal.print = clean(d.print(), PactDeal.MAX_PRINT);
        deal.oneTime = d.oneTime(); deal.noViolence = d.noViolence(); deal.wayOut = d.way() == null ? PactDeal.WayOut.AGREED : d.way();
        long hours = Math.max(0L, Math.min(24L * 365, d.hours()));
        deal.durationMillis = hours * 3600_000L;
        String cm = clean(d.condMob(), 60);
        if (!cm.isEmpty()) {
            var rl = ResourceLocation.tryParse(cm);
            if (rl == null || !net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.containsKey(rl) || d.condN() < 1 || d.condN() > 500) return "bad_goods";
            deal.condMob = cm; deal.condN = d.condN();
        }
        deal.ultimate = ult; deal.createdAt = System.currentTimeMillis();
        for (PactGood g : gives) deal.targetGives.add(timed(g, hours));
        for (PactGood g : gets) deal.targetGets.add(timed(g, hours));
        deal.red = PactRules.needsSecondYes(PactWorth.side(deal.targetGives, PactGoods::rank, ep(tp != null ? tp : maker)), PactWorth.side(deal.targetGets, PactGoods::rank, ep(maker)));

        if (PactConfig.lockEarly()) {                                                              // the promise is put away now
            for (PactGood g : deal.targetGets) if (g.kind() == PactGood.Kind.ITEM && !PactGoods.hasItem(maker, g)) return "goods_missing";
            for (PactGood g : deal.targetGets) if (g.kind() == PactGood.Kind.ITEM) PactGoods.takeItem(maker, g);
            deal.makerLocked = true;
        }
        st.deals.put(deal.id, deal);
        st.touch(deal);
        st.log(deal.id, "written by " + deal.makerName + (deal.target == null ? " for anybody" : " for " + deal.targetName));
        ItemStack book = PactBookItem.make(deal, false);
        if (maker.getMainHandItem().isEmpty()) maker.setItemInHand(InteractionHand.MAIN_HAND, book); else maker.getInventory().placeItemBackInInventory(book);
        say(maker, "pact.written", "Your name is in the book. Hand it over: it is deal %s.", deal.number());
        PactVoice.say(maker, deal.red ? "unfair_target" : "written");
        return "";
    }

    private static PactGood timed(PactGood g, long hours) {
        return switch (g.kind()) {
            case ATTRIBUTE, DEAL_POWER -> new PactGood(g.kind(), g.id(), g.amount(), g.how(), hours, g.extra());
            case SKILL -> new PactGood(g.kind(), g.id(), g.amount(), g.how(), g.how() == PactRules.How.GIVE ? 0L : hours, g.extra());
            default -> g;
        };
    }

    /** The maker's side: does he own it, is it allowed, is the share inside the limits. */
    private static String checkMakerSide(ServerPlayer maker, PactStore st, List<PactGood> gets) {
        Map<PactGood.Attr, Double> asked = new HashMap<>();
        double power = 0;
        Set<String> seenSkills = new HashSet<>();
        for (PactGood g : gets) {
            switch (g.kind()) {
                case ITEM -> { if (!PactGoods.hasItem(maker, g)) return "goods_missing"; }
                case SKILL -> {
                    var sk = PactGoods.skill(g);
                    if (sk == null || !PactGoods.tradeable(sk)) return "protected";
                    if (!PactGoods.owns(maker, g)) return "goods_missing";
                    if (!seenSkills.add(g.id()) || reserved(st, maker.getUUID(), g.id())) return "reserved";
                }
                case ATTRIBUTE -> {
                    PactGood.Attr a = PactGood.Attr.of(g.id());
                    if (a == null || PactGoods.baseValue(maker, a) <= 0) return "goods_missing";
                    asked.merge(a, g.amount(), Double::sum);
                }
                case DEAL_POWER -> power += g.amount();
            }
        }
        for (var e : asked.entrySet()) {
            double used = 0;
            for (UUID id : st.active) {
                PactDeal o = st.deals.get(id);
                if (o == null || !o.maker.equals(maker.getUUID())) continue;
                for (PactGood g : o.targetGets) if (g.kind() == PactGood.Kind.ATTRIBUTE && g.id().equals(e.getKey().id())) used += g.amount();
            }
            if (PactRules.allowedShare(used / 100.0, e.getValue() / 100.0, PactConfig.maxShare()) < e.getValue() / 100.0 - 1e-9) return "too_much";
        }
        if (power > 0) {
            double mine = dealPower(st, maker.getUUID());
            if (power > mine * 0.5) return "too_much";
        }
        return "";
    }

    /** Is the skill already promised in another open or running deal of this maker? */
    private static boolean reserved(PactStore st, UUID maker, String skillId) {
        for (UUID id : st.active) {
            PactDeal o = st.deals.get(id);
            if (o == null || !o.maker.equals(maker)) continue;
            for (PactGood g : o.targetGets) if (g.kind() == PactGood.Kind.SKILL && g.id().equals(skillId)) return true;
        }
        return false;
    }

    /** Power from deals of this player, in percent (the number {@link PactRules#dealPower} gives, with what he gave away taken off). */
    public static double dealPower(PactStore st, UUID who) {
        PactStore.Player p = st.player(who);
        int[] counts = new int[p.partners.size()];
        int i = 0;
        for (int v : p.partners.values()) counts[i++] = v;
        return Math.min(PactConfig.growthMax(), PactRules.dealPower(PactRules.countedDeals(counts), p.givenAway));
    }

    // ------------------------------------------------------------------ sign

    /** The signer presses Sign. Returns "" when the deal is signed; else the reason (nothing changed). */
    public static String sign(ServerPlayer signer, UUID dealId, boolean yesTwice) {
        if (!PactConfig.enabled()) return "off";
        MinecraftServer server = signer.getServer();
        if (server == null) return "off";
        PactStore st = PactStore.get(server);
        PactDeal d = st.deals.get(dealId);
        if (d == null) return "used";
        ServerPlayer maker = online(server, d.maker);
        boolean inHand = PactBookItem.holds(signer, d.id);
        boolean isMaker = d.maker.equals(signer.getUUID());
        boolean right = d.target == null || d.target.equals(signer.getUUID());
        double dist = maker != null && maker.level() == signer.level() ? maker.distanceTo(signer) : Double.POSITIVE_INFINITY;
        boolean own = true, room = true;
        if (maker != null && !isMaker) {
            own = ownsAll(maker, d, d.targetGets, d.makerLocked) && ownsAll(signer, d, d.targetGives, false);
            room = roomFor(signer, d.targetGets) && roomFor(maker, d.targetGives);
        }
        double worthGives = PactWorth.side(d.targetGives, PactGoods::rank, ep(signer)), worthGets = PactWorth.side(d.targetGets, PactGoods::rank, maker == null ? 0 : ep(maker));
        boolean red = PactRules.needsSecondYes(worthGives, worthGets);
        int limit = PactConfig.activeDeals(d.ultimate);
        int running = 0;
        for (UUID id : st.active) { PactDeal o = st.deals.get(id); if (o != null && o.maker.equals(d.maker) && o.running()) running++; }
        PactRules.Attempt a = new PactRules.Attempt(d.book(), inHand, isMaker, right, maker != null, dist, own, room, running, limit, red, yesTwice);
        String why = PactRules.whyNot(a);
        if (!why.isEmpty()) return why;
        if (st.player(d.maker).blocked.contains(signer.getUUID())) return "other_name";

        // all right: every good changes hands, skills first
        List<Runnable> undo = new ArrayList<>();
        for (int i = 0; i < d.targetGets.size(); i++) {
            PactGood g = d.targetGets.get(i);
            if (g.kind() != PactGood.Kind.SKILL) continue;
            String snap = PactGoods.deliverSkill(maker, signer, g);
            if (snap == null) { rollback(undo); return "goods_missing"; }
            d.targetGets.set(i, withExtra(g, snap));
            final PactGood gg = g; final String keep = snap;
            undo.add(() -> PactGoods.returnSkill(signer, maker, gg, keep, null, null));
        }
        for (int i = 0; i < d.targetGives.size(); i++) {
            PactGood g = d.targetGives.get(i);
            if (g.kind() != PactGood.Kind.SKILL) continue;
            String snap = PactGoods.deliverSkill(signer, maker, g);
            if (snap == null) { rollback(undo); return "goods_missing"; }
            d.targetGives.set(i, withExtra(g, snap));
            final PactGood gg = g; final String keep = snap;
            undo.add(() -> PactGoods.returnSkill(maker, signer, gg, keep, null, null));
        }
        for (int i = 0; i < d.targetGets.size(); i++) {
            PactGood g = d.targetGets.get(i);
            if (g.kind() == PactGood.Kind.ITEM) { if (!d.makerLocked) PactGoods.takeItem(maker, g); PactGoods.giveItem(signer, g); }
            else if (g.kind() == PactGood.Kind.ATTRIBUTE) d.targetGets.set(i, fix(g, maker));
            else if (g.kind() == PactGood.Kind.DEAL_POWER) st.player(d.maker).givenAway += g.amount();
        }
        for (int i = 0; i < d.targetGives.size(); i++) {
            PactGood g = d.targetGives.get(i);
            if (g.kind() == PactGood.Kind.ITEM) { PactGoods.takeItem(signer, g); PactGoods.giveItem(maker, g); }
            else if (g.kind() == PactGood.Kind.ATTRIBUTE) d.targetGives.set(i, fix(g, signer));
        }
        d.makerLocked = false;
        d.target = signer.getUUID(); d.targetName = nameOf(signer);
        d.status = PactDeal.Status.RUNNING; d.signedAt = System.currentTimeMillis(); d.red = red;
        st.touch(d);
        st.player(d.maker).partners.merge(signer.getUUID(), 1, Integer::sum);
        st.log(d.id, "signed by " + d.targetName);
        if (!hasClientSkill(signer) && !isMaker(signer)) {
            SkillAPI.getSkillsFrom(signer).learnSkill(com.newuniverse.nusmp.skill.FreeLearn.of(NUSkills.CLIENT_UNDER_CONTRACT.get()), SkillMsg.t("pact.client_got", "You are now a Client Under Contract.").withStyle(ChatFormatting.GOLD));
        }
        PactBookItem.sign(signer, d);
        makerInstance(maker).ifPresent(i -> { if (!isUltimate(maker)) { i.addMasteryPoint(maker, 100); i.markDirty(); } });   // every signed deal teaches the maker: ten counted deals master Silver Tongue (1,000)
        reconcile(signer, st);
        reconcile(maker, st);
        say(signer, "pact.signed", "Signed. %s", PactWords.sentence(d, PactService::nameOfId));
        say(maker, "pact.signed_maker", "%s signed deal %s.", d.targetName, d.number());
        PactVoice.say(signer, "signed");
        PactVoice.say(maker, "signed");
        return "";
    }

    private static void rollback(List<Runnable> undo) { for (int i = undo.size() - 1; i >= 0; i--) { try { undo.get(i).run(); } catch (RuntimeException ignored) { /* best effort */ } } }

    private static PactGood withExtra(PactGood g, String extra) { return new PactGood(g.kind(), g.id(), g.amount(), g.how(), g.hours(), extra); }

    /** An attribute good becomes an absolute number now: percent of the giver's base value, so both sides move the same amount. */
    private static PactGood fix(PactGood g, ServerPlayer giver) {
        PactGood.Attr a = PactGood.Attr.of(g.id());
        double abs = a == null ? 0.0 : PactGoods.baseValue(giver, a) * g.amount() / 100.0;
        return withExtra(g, "abs=" + abs);
    }

    static double absOf(PactGood g) {
        String x = g.extra();
        if (!x.startsWith("abs=")) return 0.0;
        try { double v = Double.parseDouble(x.substring(4)); return Double.isFinite(v) ? v : 0.0; } catch (NumberFormatException e) { return 0.0; }
    }

    private static boolean ownsAll(ServerPlayer giver, PactDeal d, List<PactGood> goods, boolean itemsAlreadyInside) {
        for (PactGood g : goods) {
            switch (g.kind()) {
                case ITEM -> { if (!itemsAlreadyInside && !PactGoods.hasItem(giver, g)) return false; }
                case SKILL -> { var sk = PactGoods.skill(g); if (sk == null || !PactGoods.tradeable(sk) || !PactGoods.owns(giver, g)) return false; }
                case ATTRIBUTE -> { PactGood.Attr a = PactGood.Attr.of(g.id()); if (a == null || PactGoods.baseValue(giver, a) <= 0) return false; }
                case DEAL_POWER -> { }
            }
        }
        return true;
    }

    private static boolean roomFor(ServerPlayer receiver, List<PactGood> goods) {
        int need = 0;
        for (PactGood g : goods) if (g.kind() == PactGood.Kind.ITEM) need += PactGoods.slotsNeeded(receiver, g);
        return need <= PactGoods.freeSlots(receiver);
    }

    /** A readable name for an item or skill id. */
    public static String nameOfId(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        if (rl == null) return id;
        var sk = SkillAPI.getSkillRegistry().get(rl);
        if (sk != null) return sk.getName().getString();
        var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(rl);
        return item.map(i -> i.getDescription().getString()).orElse(id);
    }

    // ------------------------------------------------------------------ refuse, take back, end

    public static String refuse(ServerPlayer p, UUID dealId) {
        MinecraftServer server = p.getServer();
        if (server == null) return "off";
        PactStore st = PactStore.get(server);
        PactDeal d = st.deals.get(dealId);
        if (d == null || d.status != PactDeal.Status.OPEN) return "used";
        if (d.maker.equals(p.getUUID())) return "own_book";
        if (d.target != null && !d.target.equals(p.getUUID())) return "other_name";
        d.status = PactDeal.Status.REFUSED; d.endedAt = System.currentTimeMillis();
        release(server, st, d);
        st.touch(d);
        st.log(d.id, "refused by " + nameOf(p));
        say(online(server, d.maker), "pact.refused", "%s refused deal %s.", nameOf(p), d.number());
        return "";
    }

    public static String takeBack(ServerPlayer maker, UUID dealId) {
        MinecraftServer server = maker.getServer();
        if (server == null) return "off";
        PactStore st = PactStore.get(server);
        PactDeal d = st.deals.get(dealId);
        if (d == null || d.status != PactDeal.Status.OPEN || !d.maker.equals(maker.getUUID())) return "used";
        d.status = PactDeal.Status.TAKEN_BACK; d.endedAt = System.currentTimeMillis();
        release(server, st, d);
        st.touch(d);
        st.log(d.id, "taken back by " + d.makerName);
        say(maker, "pact.taken_back", "Deal %s is taken back. What was locked comes back to you.", d.number());
        return "";
    }

    /** The locked goods of a deal that never ran go back to the maker. */
    private static void release(MinecraftServer server, PactStore st, PactDeal d) {
        if (!d.makerLocked) return;
        d.makerLocked = false;
        ServerPlayer m = online(server, d.maker);
        for (PactGood g : d.targetGets) {
            if (g.kind() != PactGood.Kind.ITEM) continue;
            ItemStack s = m != null ? PactGoods.stackOf(m, g) : parse(server, g);
            PactMail.giveOrKeep(server, st, d.maker, s);
        }
    }

    private static ItemStack parse(MinecraftServer server, PactGood g) {
        try { return ItemStack.parseOptional(server.registryAccess(), net.minecraft.nbt.TagParser.parseTag(g.extra())); }
        catch (com.mojang.brigadier.exceptions.CommandSyntaxException | RuntimeException e) { return ItemStack.EMPTY; }
    }

    /** A party presses End. Returns "" when it ended or when the partner's yes was noted; else the reason. */
    public static String requestEnd(ServerPlayer p, UUID dealId) {
        MinecraftServer server = p.getServer();
        if (server == null) return "off";
        PactStore st = PactStore.get(server);
        PactDeal d = st.deals.get(dealId);
        if (d == null || !d.running()) return "used";
        if (!d.mayEnd(p.getUUID())) return "no_way_out";
        boolean ends = d.sayEnd(p.getUUID());
        st.setDirty();
        if (ends) end(server, st, d, PactRules.End.AGREED);
        else say(online(server, d.maker.equals(p.getUUID()) ? d.target : d.maker), "pact.end_asked", "%s wants to end deal %s. Press End a Deal to agree.", nameOf(p), d.number());
        return "";
    }

    /** Ends a running deal. temporary goods go back; the outcome of PactRules.end decides who keeps what. */
    public static void end(MinecraftServer server, PactStore st, PactDeal d, PactRules.End how) {
        if (!d.running()) return;
        ServerPlayer mp = online(server, d.maker), tp = online(server, d.target);
        PactStore.Player mdata = st.player(d.maker), tdata = d.target == null ? null : st.player(d.target);
        for (PactGood g : d.targetGets) if (g.kind() == PactGood.Kind.SKILL && !g.permanent()) PactGoods.returnSkill(tp, mp, g, g.extra(), tdata, mdata);
        for (PactGood g : d.targetGives) if (g.kind() == PactGood.Kind.SKILL && !g.permanent()) PactGoods.returnSkill(mp, tp, g, g.extra(), mdata, tdata);
        for (PactGood g : d.targetGets) if (g.kind() == PactGood.Kind.DEAL_POWER) mdata.givenAway = Math.max(0.0, mdata.givenAway - g.amount());
        d.status = switch (how) { case DONE -> PactDeal.Status.KEPT; case BROKEN_BY_TARGET -> PactDeal.Status.BROKEN; default -> PactDeal.Status.ENDED; };
        d.endedAt = System.currentTimeMillis();
        if (how == PactRules.End.DONE) { mdata.kept++; if (tdata != null) tdata.kept++; }
        if (how == PactRules.End.BROKEN_BY_TARGET) {
            if (tdata != null) tdata.broken++;
            if (PactConfig.debt() && tdata != null) {
                double owed = PactWorth.side(d.targetGets, PactGoods::rank, ep(mp != null ? mp : tp));
                if (owed > 0) { PactStore.Debt debt = new PactStore.Debt(); debt.maker = d.maker; debt.deal = d.id; debt.left = owed; debt.since = d.endedAt; tdata.debts.add(debt); d.debt = owed; }
            }
        }
        st.touch(d);
        st.log(d.id, "ended: " + how);
        reconcile(mp, st);
        reconcile(tp, st);
        if (d.target != null && tp != null && !stillClient(st, d.target)) forgetClient(tp);
        say(mp, "pact.ended", "Deal %s ended (%s).", d.number(), how.name().toLowerCase(java.util.Locale.ROOT));
        say(tp, "pact.ended", "Deal %s ended (%s).", d.number(), how.name().toLowerCase(java.util.Locale.ROOT));
        PactVoice.say(mp, how == PactRules.End.BROKEN_BY_TARGET ? "broken" : "ended");
        PactVoice.say(tp, how == PactRules.End.BROKEN_BY_TARGET ? "broken" : "ended");
    }

    private static boolean stillClient(PactStore st, UUID who) {
        for (UUID id : st.active) { PactDeal o = st.deals.get(id); if (o != null && o.running() && who.equals(o.target)) return true; }
        return false;
    }

    private static void forgetClient(ServerPlayer p) {
        try { SkillAPI.getSkillsFrom(p).forgetSkill(NUSkills.CLIENT_UNDER_CONTRACT.get().getRegistryName()); } catch (RuntimeException ignored) { /* already gone */ }
    }

    /** A fault of the partner (a missed payment, a missed hit): the first one is a warning, the second one or the end of the grace time breaks the deal. */
    public static void fault(MinecraftServer server, PactStore st, PactDeal d) {
        boolean broke = d.fault(System.currentTimeMillis(), PactConfig.graceTicks());
        st.setDirty();
        ServerPlayer tp = online(server, d.target);
        if (broke) end(server, st, d, PactRules.End.BROKEN_BY_TARGET);
        else say(tp, "pact.warning", "You broke a promise of deal %s. Repair it within %s minutes.", d.number(), Math.max(1, PactConfig.graceTicks() / 1200));
    }

    // ------------------------------------------------------------------ the 5 second sweep

    private static long lastPrune;

    /** Called by the server tick once every 100 ticks. Reads only OPEN and RUNNING deals. */
    public static void sweep(MinecraftServer server) {
        if (!PactConfig.enabled()) return;
        PactStore st = PactStore.get(server);
        long now = System.currentTimeMillis();
        Set<UUID> parties = new HashSet<>();
        for (UUID id : new ArrayList<>(st.active)) {
            PactDeal d = st.deals.get(id);
            if (d == null) { st.active.remove(id); continue; }
            if (!d.running()) continue;
            parties.add(d.maker);
            if (d.target != null) parties.add(d.target);
            if (d.timeIsUp(now)) end(server, st, d, d.condN > 0 && d.condDone < d.condN ? PactRules.End.BROKEN_BY_TARGET : PactRules.End.DONE);
            else if (d.graceOver(now, PactConfig.graceTicks())) fault(server, st, d);
        }
        for (UUID u : parties) reconcile(online(server, u), st);
        PactDebts.sweep(server, st);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            evolve(p);
            if (isMaker(p)) PactGuide.give(p, st, true); else if (hasClientSkill(p)) PactGuide.give(p, st, false);
            if (isMaker(p) && p.getRandom().nextInt(90) == 0) PactVoice.say(p, p.getHealth() < p.getMaxHealth() * 0.3f ? "low_health" : "idle");   // now and then the voice speaks up in chat (about once in 7 minutes; the voice limiter keeps it rarer)
        }
        if (now - lastPrune > 3600_000L) { lastPrune = now; prune(st, now); }
    }

    /** Silver Tongue mastered and 1,000,000 max magicule: Mephisto (deals, storage, debts and the rest are keyed by UUID and come along). */
    static void evolve(ServerPlayer p) {
        try {
            Skills sk = SkillAPI.getSkillsFrom(p);
            Optional<ManasSkillInstance> st = sk.getSkill(NUSkills.SILVER_TONGUE.get().getRegistryName());
            if (st.isEmpty() || sk.getSkill(NUSkills.MEPHISTO.get().getRegistryName()).isPresent() || !st.get().isMastered(p)) return;
            double max;
            try { max = EnergyHelper.getMaxMagicule(p); } catch (RuntimeException | LinkageError e) { return; }
            if (max < 1_000_000.0) return;
            PactStore store = PactStore.get(p.getServer());
            int[] counts = store.player(p.getUUID()).partners.values().stream().mapToInt(Integer::intValue).toArray();
            if (PactRules.countedDeals(counts) < PactConfig.evolveDeals()) return;                       // the contracts are what make a master
            ManasSkillInstance m = NUSkills.MEPHISTO.get().createDefaultInstance();
            m.getOrCreateTag().merge(st.get().getOrCreateTag().copy());
            if (!sk.learnSkill(m, SkillMsg.t("pact.evolved", "Silver Tongue has become Mephisto, Maestro of Bargains.").withStyle(ChatFormatting.GOLD))) return;
            sk.forgetSkill(NUSkills.SILVER_TONGUE.get().getRegistryName());
            PactVoice.say(p, "evolve");
        } catch (RuntimeException ignored) { /* checked again in 5 seconds */ }
    }

    /** Finished deals older than 30 days are forgotten (the counters stay). */
    public static void prune(PactStore st, long now) {
        st.deals.values().removeIf(d -> d.finished() && d.endedAt > 0 && now - d.endedAt > PactStore.LOG_MILLIS);
        st.setDirty();
    }

    /** Puts the attribute modifiers of every running deal on the player and takes off the ones of deals that are gone. */
    public static void reconcile(ServerPlayer p, PactStore st) {
        if (p == null) return;
        Set<ResourceLocation> wanted = new HashSet<>();
        long now = System.currentTimeMillis();
        for (UUID id : st.active) {
            PactDeal d = st.deals.get(id);
            if (d == null || !d.running() || !d.party(p.getUUID()) || d.timeIsUp(now)) continue;
            boolean isMaker = d.maker.equals(p.getUUID());
            applyAttributes(p, d, 0, d.targetGets, isMaker, wanted);
            applyAttributes(p, d, 1, d.targetGives, !isMaker, wanted);
        }
        PactGoods.removeOthers(p, wanted);
    }

    private static void applyAttributes(ServerPlayer p, PactDeal d, int side, List<PactGood> goods, boolean giver, Set<ResourceLocation> wanted) {
        for (int i = 0; i < goods.size(); i++) {
            PactGood g = goods.get(i);
            if (g.kind() != PactGood.Kind.ATTRIBUTE) continue;
            PactGood.Attr a = PactGood.Attr.of(g.id());
            double abs = absOf(g);
            if (a == null || abs <= 0) continue;
            ResourceLocation mid = PactGoods.modifierId(d, side, i);
            PactGoods.setModifier(p, PactGoods.attribute(a), mid, giver ? -abs : abs);
            wanted.add(mid);
        }
    }

    /** The partner killed something: counts toward the task of every running deal he is in. When the task is done the deal is kept and ends. */
    public static void onKill(ServerPlayer killer, net.minecraft.world.entity.LivingEntity dead) {
        MinecraftServer server = killer.getServer();
        if (server == null || !PactConfig.enabled()) return;
        com.newuniverse.nusmp.skill.PactFight.onKill(killer, dead);
        PactStore st = PactStore.get(server);
        String type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(dead.getType()).toString();
        for (UUID id : new ArrayList<>(st.active)) {
            PactDeal d = st.deals.get(id);
            if (d == null || !d.running() || d.condN <= 0 || !killer.getUUID().equals(d.target) || !d.condMob.equals(type)) continue;
            d.condDone++;
            st.setDirty();
            say(killer, "pact.task", "Deal %s: %s of %s.", d.number(), d.condDone, d.condN);
            PactVoice.say(killer, "task_done");
            if (d.condDone >= d.condN) end(server, st, d, PactRules.End.DONE);
        }
    }

    // ------------------------------------------------------------------ login

    public static void onLogin(ServerPlayer p) {
        MinecraftServer server = p.getServer();
        if (server == null || !PactConfig.enabled()) return;
        PactStore st = PactStore.get(server);
        PactStore.Player data = st.players.get(p.getUUID());
        if (data != null && PactMail.deliver(p, data) > 0) st.setDirty();
        reconcile(p, st);
    }

    // ------------------------------------------------------------------ admin

    public static PactDeal find(PactStore st, String number) {
        String n = number == null ? "" : number.trim().toUpperCase(java.util.Locale.ROOT);
        for (PactDeal d : st.deals.values()) if (d.number().equals(n) || d.id.toString().equalsIgnoreCase(number)) return d;
        return null;
    }

    /** Admin: ends a deal at once, and (undo) tries to put the permanent goods back as well: skills that were given go back, items cannot be found again and stay (reported). */
    public static String adminEnd(MinecraftServer server, PactDeal d, boolean undo) {
        PactStore st = PactStore.get(server);
        if (d.status == PactDeal.Status.OPEN) { d.status = PactDeal.Status.TAKEN_BACK; d.endedAt = System.currentTimeMillis(); release(server, st, d); st.touch(d); return "open book taken back"; }
        if (!d.running()) return "already finished";
        end(server, st, d, PactRules.End.ADMIN);
        if (!undo) return "ended";
        ServerPlayer mp = online(server, d.maker), tp = online(server, d.target);
        int back = 0;
        if (mp != null && tp != null) {
            for (PactGood g : d.targetGets) if (g.kind() == PactGood.Kind.SKILL && g.how() == PactRules.How.GIVE && PactGoods.owns(tp, g)) { if (PactGoods.deliverSkill(tp, mp, new PactGood(g.kind(), g.id(), 1, PactRules.How.GIVE, 0, "")) != null) back++; }
            for (PactGood g : d.targetGives) if (g.kind() == PactGood.Kind.SKILL && g.how() == PactRules.How.GIVE && PactGoods.owns(mp, g)) { if (PactGoods.deliverSkill(mp, tp, new PactGood(g.kind(), g.id(), 1, PactRules.How.GIVE, 0, "")) != null) back++; }
        }
        return "undone: " + back + " given skill(s) went back; items cannot be found again and stay where they are";
    }

    /** The maker writes an old deal again (a Contract Book "copy"): a fresh open book with the same terms. Not for one-time deals. */
    public static String copy(ServerPlayer maker, UUID oldId) {
        MinecraftServer server = maker.getServer();
        if (server == null) return "off";
        PactStore st = PactStore.get(server);
        PactDeal old = st.deals.get(oldId);
        if (old == null || !old.maker.equals(maker.getUUID()) || old.status == PactDeal.Status.OPEN) return "used";
        if (old.oneTime) return "used";
        List<PactGood> gives = new ArrayList<>(), gets = new ArrayList<>();
        List<int[]> slots = new ArrayList<>();
        for (PactGood g : old.targetGives) gives.add(clean(g));
        for (PactGood g : old.targetGets) {
            if (g.kind() == PactGood.Kind.ITEM) {                                                  // an item has to be found in the maker's inventory again
                int slot = -1;
                var tmpl = PactGoods.stackOf(maker, g);
                for (int i = 0; i < maker.getInventory().items.size() && slot < 0; i++) if (PactGoods.same(maker.getInventory().items.get(i), tmpl) && maker.getInventory().items.get(i).getCount() >= tmpl.getCount()) slot = i;
                if (slot < 0) return "goods_missing";
                slots.add(new int[]{slot, tmpl.getCount()});
            } else gets.add(clean(g));
        }
        return write(maker, new Draft(old.title, old.print, "", old.durationMillis / 3600_000L, false, old.noViolence, old.wayOut, gives, gets, slots, old.condMob, old.condN));
    }

    private static PactGood clean(PactGood g) { return new PactGood(g.kind(), g.id(), g.amount(), g.how(), g.hours(), ""); }

    // ------------------------------------------------------------------ pressing a book on somebody

    /** The maker presses his open book on somebody: it goes into his free hand when he has one, he is not in a fight and has not shut offers out. Returns "" when it went. */
    public static String press(ServerPlayer giver, ServerPlayer taker, ItemStack stack, InteractionHand hand, UUID dealId) {
        MinecraftServer server = giver.getServer();
        if (server == null) return "off";
        PactStore st = PactStore.get(server);
        PactDeal d = st.deals.get(dealId);
        if (d == null || d.status != PactDeal.Status.OPEN) return "used";
        if (giver.distanceTo(taker) > 6.0f) return "too_far";
        if (inFight(giver) || inFight(taker)) return "fight";
        PactStore.Player tdata = st.player(taker.getUUID());
        if (tdata.offersOff || tdata.blocked.contains(giver.getUUID())) return "offers_off";
        if (d.target != null && !d.target.equals(taker.getUUID())) return "other_name";
        InteractionHand free = taker.getMainHandItem().isEmpty() ? InteractionHand.MAIN_HAND : taker.getOffhandItem().isEmpty() ? InteractionHand.OFF_HAND : null;
        if (free == null) return "no_free_hand";
        taker.setItemInHand(free, stack.copy());
        giver.setItemInHand(hand, ItemStack.EMPTY);
        say(taker, "pact.offered", "%s hands you a contract book. Read it: right click.", d.makerName);
        PactNet.sendBook(taker, d.id);
        return "";
    }

    /** A deal with a villager: a book that only gives items (the maker's side) is taken at once, the book is used up, and the villager thanks him with Hero of the Village for 30 minutes (better prices). Never anybody with a task or something to give back. */
    public static String villager(ServerPlayer maker, net.minecraft.world.entity.npc.Villager v, UUID dealId, ItemStack book, InteractionHand hand) {
        MinecraftServer server = maker.getServer();
        if (server == null) return "off";
        PactStore st = PactStore.get(server);
        PactDeal d = st.deals.get(dealId);
        if (d == null || d.status != PactDeal.Status.OPEN || !d.maker.equals(maker.getUUID())) return "used";
        if (!d.targetGives.isEmpty() || d.condN > 0) return "bad_goods";
        for (PactGood g : d.targetGets) if (g.kind() != PactGood.Kind.ITEM) return "bad_goods";
        if (!d.makerLocked) for (PactGood g : d.targetGets) if (!PactGoods.hasItem(maker, g)) return "goods_missing";
        if (!d.makerLocked) for (PactGood g : d.targetGets) PactGoods.takeItem(maker, g);
        d.makerLocked = false;
        d.status = PactDeal.Status.KEPT; d.endedAt = System.currentTimeMillis(); d.targetName = "a villager";
        st.touch(d);
        st.player(maker.getUUID()).kept++;
        st.log(d.id, "kept with a villager");
        maker.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.HERO_OF_THE_VILLAGE, 36000, 0));
        maker.setItemInHand(hand, ItemStack.EMPTY);
        say(maker, "pact.villager", "The villager takes the gift. Better prices for 30 minutes.");
        return "";
    }

    private static boolean inFight(ServerPlayer p) { return p.tickCount - p.getLastHurtByMobTimestamp() < 200 && p.getLastHurtByMobTimestamp() > 0 || p.tickCount - p.getLastHurtMobTimestamp() < 200 && p.getLastHurtMobTimestamp() > 0; }
}
