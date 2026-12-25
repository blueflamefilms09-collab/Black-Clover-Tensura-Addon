package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.skill.rules.SummonRules;
import com.newuniverse.nusmp.skill.rules.SummonSpecies;
import com.newuniverse.nusmp.skill.rules.SummonerArtRules;
import com.newuniverse.nusmp.skill.rules.SummonerArtRules.Art;
import com.newuniverse.nusmp.skill.rules.SummonerBlessingRules;
import com.newuniverse.nusmp.skill.rules.SummonerBlessingRules.Stat;
import com.newuniverse.nusmp.skill.rules.SummonerFightRules;
import com.newuniverse.nusmp.skill.rules.SummonerPowerRules;
import com.newuniverse.nusmp.skill.rules.SummonerRules;
import com.newuniverse.nusmp.skill.rules.Tier;
import com.newuniverse.nusmp.skill.rules.UltimateClass;
import com.newuniverse.nusmp.skill.summon.SummonBeast;
import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireCatalog;
import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireNet;
import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireRules;
import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireView;
import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireView.Card;
import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireView.Hell;
import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireView.Line;
import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireView.Offer;
import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireView.Unit;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Why: the Summoner's own screen, an open grimoire (pack file 8), draws only what the server tells it and asks for everything with one click packet. This class is that server side. It keeps the card book in the
 * player's own data (a count per card of the 80-card story catalogue and the cards ever made), builds the {@link GrimoireView} from it and from the real followers, and answers every click after checking it again:
 * the sender holds the Summoner, at most one click every 5 ticks ({@link GrimoireRules#clickAllowed}), every id must be in the catalogue, every number is cut into range, every entity id must be one of the
 * sender's own followers. Built: Summon, Recall, Awaken (the skill's Awakening mode), Strengthen (the skill's mode, everyone in the field), Command (Deputize), Create (magicules only, no magic stones yet), Fuse
 * (two different types, same rank, chapter 876), Order (Follow 16, Attack 28, Guard 8, Scout 16 blocks of looking for foes), Art (the God arts). Not possible yet and shown as such: Rename and Split and the secret
 * fusions (file 9, waits for the owner), Passives (file 4), magic stones. A card without a creature in the mod can be made, held (it gives its blessing) and fused, but not summoned.
 * Cost (rule 11): one small packet per click and one per second while the book is open (the client asks), at most 128 list entries; no tick work on the server.
 */
public final class GrimoireServer {
    private GrimoireServer() {}

    static final String K_BOOK = "nusmp_cardbook", K_PLUS = "nusmp_cardplus", K_WAKE = "nusmp_cardwake", K_FOUND = "nusmp_cardfound", K_AT = "nusmp_grim_at", K_NICK = "nusmp_cardnick", K_OPEN_AT = "nusmp_grim_open", K_ORDER = "nusmp_grim_order";
    public static volatile Consumer<GrimoireView> clientView;

    public static void register(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1").optional();
        r.playToServer(GrimoireNet.Req.TYPE, GrimoireNet.Req.STREAM_CODEC, (p, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer sp) onReq(sp, p.what(), p.a(), p.b(), p.n()); }));
        r.playToClient(GrimoireNet.View.TYPE, GrimoireNet.View.STREAM_CODEC, (p, ctx) -> ctx.enqueueWork(() -> { Consumer<GrimoireView> c = clientView; if (c != null) c.accept(p.v()); }));
    }

    // ---------------------------------------------------------------- the card book
    private static CompoundTag tag(ServerPlayer p, String key) {
        var d = p.getPersistentData();
        if (!d.contains(key, 10)) d.put(key, new CompoundTag());
        return d.getCompound(key);
    }

    static int count(ServerPlayer p, String id) { return Math.max(0, tag(p, K_BOOK).getInt(id)); }

    private static void add(ServerPlayer p, String id, int n) {
        CompoundTag b = tag(p, K_BOOK);
        int v = Math.max(0, b.getInt(id) + n);
        if (v == 0) b.remove(id); else b.putInt(id, v);
        if (n > 0) tag(p, K_FOUND).putBoolean(id, true);
    }

    /** For the passives: cards in (or out of) the book, with the same rules as a Create click's result. */
    static void addCard(ServerPlayer p, String id, int n) { if (GrimoireCatalog.index(id) >= 0) add(p, id, n); }

    private static int total(ServerPlayer p) {
        int t = 0;
        for (int i = 0; i < GrimoireCatalog.IDS.length; i++) t += count(p, GrimoireCatalog.IDS[i]) * (i >= GrimoireCatalog.FUSIONS_FROM ? 2 : 1);   // a named fusion keeps both of its cards asleep inside: two places
        return t;
    }

    /** Blessing points of the cards in the book, or null when the book is empty (the stand-in then counts). */
    static double[] bookPoints(ServerPlayer p, boolean growth) {
        double[] pts = new double[Stat.values().length];
        boolean any = false;
        for (int i = 0; i < GrimoireCatalog.IDS.length; i++) {
            int c = count(p, GrimoireCatalog.IDS[i]);
            if (c > 0) { any = true; SummonerBlessingRules.addCards(pts, GrimoireCatalog.TYPE[i], GrimoireCatalog.RANK[i], c, growth); }
        }
        return any ? pts : null;
    }

    /** A starting hand and creative testing: a creative player pays nothing; any player makes the first few Rank H and G cards (fewer than 6 cards in the book) for free, so a new Summoner can always begin. */
    private static boolean freeStart(ServerPlayer p, int rank) { return p.isCreative() || GrimoireRules.stones(rank) == 0; }   // creative pays nothing; a rank that needs no crystal (H, G, F) costs no magicules, only the level and a free slot

    // ---------------------------------------------------------------- Summoning Crystals (one item per rank; Rank E and above need them)
    private static net.minecraft.world.item.Item stoneItem(int rank) {
        return rank >= 0 && rank < com.newuniverse.nusmp.item.NUItems.SUMMON_CRYSTALS.length ? com.newuniverse.nusmp.item.NUItems.SUMMON_CRYSTALS[rank].get() : null;
    }

    private static int stonesHeld(ServerPlayer p, int rank) {
        var item = stoneItem(rank);
        if (item == null) return 0;
        int n = 0;
        for (var st : p.getInventory().items) if (st.is(item)) n += st.getCount();
        return n;
    }

    private static void takeStones(ServerPlayer p, int rank, int n) {
        var item = stoneItem(rank);
        if (item == null || n <= 0) return;
        for (var st : p.getInventory().items) {
            if (n <= 0) break;
            if (!st.is(item)) continue;
            int t = Math.min(n, st.getCount());
            st.shrink(t);
            n -= t;
        }
    }

    /** Admin: give crystals of a rank (0 = H .. 8 = S). */
    public static void giveCrystals(ServerPlayer p, int rank, int n) {
        var item = stoneItem(rank); if (item == null) return;
        var st = new net.minecraft.world.item.ItemStack(item, Math.max(1, Math.min(64, n)));
        if (!p.getInventory().add(st)) p.drop(st, false);
    }

    private static int plus(ServerPlayer p, String id) { return Math.max(0, Math.min(GrimoireRules.MAX_PLUS, tag(p, K_PLUS).getInt(id))); }

    // ---------------------------------------------------------------- names (pack file 9, point 4) and the book in the hand (point 6)
    static String nickOf(ServerPlayer p, String id) { return p.getPersistentData().getCompound(K_NICK).getString(id); }

    private static void rename(ServerPlayer p, String id, String raw) {
        if (!NUConfig.summonerNames()) { say(p, "Own names are switched off on this server."); return; }
        String clean = GrimoireView.cleanName(raw == null ? "" : raw);
        var d = p.getPersistentData();
        if (!d.contains(K_NICK, 10)) d.put(K_NICK, new CompoundTag());
        CompoundTag t = d.getCompound(K_NICK);
        if (clean.isEmpty()) t.remove(id); else t.putString(id, clean);
        for (Mob m : Summons.owned(p)) {
            if (!(m instanceof SummonBeast b) || !b.species().id.equals(id) || SummonerPower.isGuest(m)) continue;
            m.setCustomName(clean.isEmpty() ? Component.translatable("anime_multiverse.summoner.creatures." + id) : Component.literal(clean));
            m.setCustomNameVisible(!clean.isEmpty());
        }
        if (!clean.isEmpty()) p.displayClientMessage(Component.literal(Component.translatable("anime_multiverse.summoner.creatures." + id).getString() + " is now called " + clean + "."), false);
    }

    /** Opens or refreshes the book: also the signal that the book is open (the client asks once a second while it is). */
    private static void markOpen(ServerPlayer p) { p.getPersistentData().putLong(K_OPEN_AT, p.level().getGameTime()); }

    /** Once a second for a Summoner: the owner and the team see the open grimoire next to the left hand while the screen is open (or a skill of the book was used in the last three seconds). */
    static void bookTick(ServerPlayer p) {
        ManasSkillInstance inst = SummonerSkill.holder(p);
        boolean open = inst != null && p.level().getGameTime() - p.getPersistentData().getLong(K_OPEN_AT) < 60L;
        var rule = switch (NUConfig.summonerBookVisible()) { case "everyone" -> com.newuniverse.nusmp.skill.summon.hell.BookViewers.Who.EVERYONE; case "owner" -> com.newuniverse.nusmp.skill.summon.hell.BookViewers.Who.OWNER; default -> com.newuniverse.nusmp.skill.summon.hell.BookViewers.Who.TEAM; };
        com.newuniverse.nusmp.skill.summon.hell.BookNet.sync(p, open, inst != null && inst.getSkill() instanceof NUSkill n && n.tier(inst, p).ultimate(), rule);
    }

    /** Followers of this creature that stand in the world as card followers. */
    private static int out(ServerPlayer p, String id) {
        int n = 0;
        for (Mob m : Summons.owned(p)) if (m instanceof SummonBeast b && b.species().id.equals(id) && !SummonerPower.isGuest(m)) n++;
        return n;
    }

    // ---------------------------------------------------------------- the view
    private static double magicules(ServerPlayer p) {
        IExistence e = TensuraStorages.getExistenceFrom(p);
        return e == null ? 0.0 : e.getMagicule();
    }

    private static final String[] STAT_IDS = {"health", "attack", "armour", "speed", "mana", "regen"};
    private static final String[] ART_IDS = {"muster", "territory", "awaken", "pact", "rion"};

    /** The grimoire's passive ids are the pack's ids, but the book writes "harmony" and "veterans" for the two that the pack file calls Type Harmony and Veteran Cards. */
    private static String passiveId(String a) { return a; }

    static GrimoireView view(ServerPlayer p, ManasSkillInstance inst, NUSkill skill) {
        Tier tier = skill.tier(inst, p);
        double mf = NUSkill.masteryFrac(inst);
        int step = Math.max(0, SummonerPowerRules.godStep(tier, mf));
        boolean growth = SummonerPowerRules.godStep(tier, mf) >= 4;
        int top = SummonerPowerRules.topRank(tier, mf), slots = SummonerPowerRules.slots(tier, mf), used = total(p), free = Math.max(0, slots - used);
        UltimateClass cls = tier.ultimate() ? skill.ultimateClass() : null;
        double scale = BalanceLaw.epScale(p, cls);
        double mp = magicules(p), base = SummonRules.cost(SummonRules.Card.BEAST, NUConfig.SUMMON_MAGICULE_COST.get());
        List<Mob> field = Summons.owned(p);
        long nowTick = p.level().getGameTime();

        List<Card> cards = new ArrayList<>();
        List<Offer> offers = new ArrayList<>();
        List<String> found = new ArrayList<>();
        CompoundTag f = tag(p, K_FOUND);
        for (int i = 0; i < GrimoireCatalog.IDS.length; i++) {
            String id = GrimoireCatalog.IDS[i];
            int rank = GrimoireCatalog.RANK[i], c = count(p, id);
            boolean known = f.getBoolean(id);
            if (known) found.add(id);
            if (c > 0) {
                int fr = SummonerFightRules.fightRank(rank, tier, mf, growth);
                long wake = tag(p, K_WAKE).getLong(id) - nowTick;
                cards.add(new Card(id, nickOf(p, id), GrimoireCatalog.TYPE[i], rank, c, out(p, id), plus(p, id), SummonerPassives.stars(p, id),
                        SummonerFightRules.healthPlan(fr, 0, scale, 30.0).attribute(), SummonerPowerRules.rawHit(tier, fr, 0, 1.0, NUConfig.summonerArmyPower()), wake > 0 && wake < 200_000L ? (int) (wake / 20L) : 0));
            }
            if (rank <= top && GrimoireCatalog.creatable(i) && GrimoireRules.mayCreate(i, mf)) {
                boolean fs = freeStart(p, rank);
                double cost = fs ? 0.0 : GrimoireRules.createCost(base, rank);
                int need = p.isCreative() ? 0 : GrimoireRules.stones(rank); int stones = stonesHeld(p, rank);
                offers.add(new Offer(id, GrimoireCatalog.TYPE[i], rank, cost, need, need == 0 ? 0 : stones, known, GrimoireRules.makeBlock(free, mp, cost, stones, need) == GrimoireRules.MAKE_OK));
            }
        }
        List<Unit> army = new ArrayList<>();
        for (Mob m : field) {
            if (!(m instanceof SummonBeast b) || army.size() >= 100) continue;
            int idx = GrimoireCatalog.index(b.species().id);
            if (idx < 0) continue;
            army.add(new Unit(m.getId(), b.species().id, nickOf(p, b.species().id), GrimoireCatalog.TYPE[idx], GrimoireCatalog.RANK[idx], Summons.commandOf(m), Math.max(0f, Math.min(1f, m.getHealth() / Math.max(1f, m.getMaxHealth()))), 0));
        }
        double[] bless = SummonerBlessings.current(p);
        List<Line> blessings = new ArrayList<>();
        for (Stat s : Stat.values()) {
            if (s.ordinal() >= STAT_IDS.length) continue;   // luck has no bar in the book (the book draws six)
            double v = bless[s.ordinal()];
            blessings.add(new Line(STAT_IDS[s.ordinal()], v > 0 ? 2 : 1, (float) Math.max(0.0, Math.min(1.0, v / s.cap)),
                    String.format(Locale.ROOT, s == Stat.ARMOUR ? "+%.1f" : "+%.0f%%", s == Stat.ARMOUR ? v : v * 100.0), 0));
        }
        List<Line> passives = new ArrayList<>();
        for (var pass : com.newuniverse.nusmp.skill.rules.SummonerPassiveRules.P.values()) {
            boolean open = SummonerPassives.isOpen(p, inst, skill, pass), on = com.newuniverse.nusmp.skill.rules.SummonerPassiveRules.on(SummonerPassives.offMask(p), pass);
            passives.add(new Line(pass.id, !open ? 0 : on ? 2 : 1, 0f, "", 0));
        }
        int spirit = SummonerPower.spirit(p), godStep = SummonerPowerRules.godStep(tier, mf);
        List<Line> arts = new ArrayList<>();
        for (Art a : Art.values()) {
            boolean open = godStep >= a.requiredStep();
            arts.add(new Line(ART_IDS[a.ordinal()], !open ? 0 : 1, (float) Math.max(0.0, Math.min(1.0, spirit / (double) a.cost)), String.valueOf(a.cost), (int) Math.max(0L, SummonerArts.waitLeft(p, a) / 20L)));
        }
        int order = GrimoireRules.cleanOrder(p.getPersistentData().getInt(K_ORDER));
        return new GrimoireView(tier.ultimate(), (float) mf, slots, step, spirit, SummonerPowerRules.spiritMax(godStep), mp, EnergyHelper.getMaxMagicule(p), field.size(), NUConfig.summonerMaxActive(), order,
                SummonerHell.view(p, inst), cards, army, offers, blessings, passives, arts, found);
    }

    static void send(ServerPlayer p) {
        ManasSkillInstance inst = SummonerSkill.holder(p);
        if (inst == null || !(inst.getSkill() instanceof NUSkill s)) return;
        PacketDistributor.sendToPlayer(p, new GrimoireNet.View(view(p, inst, s)));
    }

    /** Opens the book (or refreshes it): the card menu's open request calls this when the setting summonerScreen is grimoire. */
    public static void open(ServerPlayer p) { markOpen(p); send(p); com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "summoner.grimoire"); }

    // ---------------------------------------------------------------- the clicks
    private static void say(ServerPlayer p, String text) { SkillUtil.fail(p, text); }

    /** Every click, checked again. Never throws. */
    public static void onReq(ServerPlayer p, int what, String a, String b, int n) {
        if (p.getServer() == null || !p.isAlive() || what < 0 || what >= GrimoireView.KINDS) return;
        long now = p.level().getGameTime();
        boolean refresh = what == GrimoireView.OPEN;   // the book's own once-a-second refresh is limited on its own key, so it never eats a real click (a Make click right after it was dropped)
        if (!GrimoireRules.clickAllowed(now, p.getPersistentData().getLong(refresh ? K_OPEN_AT : K_AT))) return;
        if (!refresh) p.getPersistentData().putLong(K_AT, now);
        try {
            ManasSkillInstance inst = SummonerSkill.holder(p);
            if (inst == null || !(inst.getSkill() instanceof NUSkill skill)) return;
            markOpen(p);
            if (what != GrimoireView.OPEN) act(p, inst, skill, what, a == null ? "" : a, b == null ? "" : b, n);
            send(p);
        } catch (RuntimeException e) {
            // a broken click never breaks the server
        }
    }

    private static void act(ServerPlayer p, ManasSkillInstance inst, NUSkill skill, int what, String a, String b, int n) {
        Tier tier = skill.tier(inst, p);
        double mf = NUSkill.masteryFrac(inst);
        switch (what) {
            case GrimoireView.SUMMON -> {
                int i = GrimoireCatalog.index(a);
                SummonSpecies sp = SummonSpecies.byId(a);
                if (i < 0) return;
                if (sp == null) { say(p, "This card has no creature in the game yet."); return; }
                boolean fusion = i >= GrimoireCatalog.FUSIONS_FROM;
                int have = count(p, a), outNow = out(p, a), weight = Summons.owned(p).size(), fusionsOut = 0;
                for (int j = GrimoireCatalog.FUSIONS_FROM; j < GrimoireCatalog.IDS.length; j++) fusionsOut += out(p, GrimoireCatalog.IDS[j]);
                weight += fusionsOut;                                   // a named fusion takes two places in the field
                int room = NUConfig.summonerMaxActive() - weight;
                if (fusion && (!NUConfig.summonerFusions() || room < 2 || outNow >= 1 || fusionsOut >= 2)) { say(p, "A fusion needs two free places, and only two fusions may stand in the field (one of each kind)."); return; }
                int k = fusion ? 1 : Math.max(0, Math.min(Math.min(have - outNow, room), Math.max(1, Math.min(16, n))));
                if (k <= 0) { say(p, have - outNow <= 0 ? "All cards of this kind are already in the field." : "There is no room left in the field."); return; }
                Summons.call(p, sp, tier, k);
            }
            case GrimoireView.RECALL -> {
                int gone = 0;
                for (Mob m : Summons.owned(p)) {
                    boolean mine = a.equals("*") || (!a.isEmpty() && m instanceof SummonBeast bb && bb.species().id.equals(a)) || (a.isEmpty() && n == m.getId());
                    if (!mine) continue;
                    SkillFx.burst(p.serverLevel(), m.position().add(0, m.getBbHeight() * 0.5, 0), false, 6, 0.3);
                    m.discard();
                    gone++;
                }
                if (gone == 0) say(p, "Nothing of that kind is in the field.");
            }
            case GrimoireView.AWAKEN -> {
                if (a.isEmpty()) { skill.onPressed(inst, p, 0, SummonerRules.AWAKENING); return; }   // the skill's own Awakening mode: everyone in the field
                SummonSpecies sp = SummonSpecies.byId(a);
                if (GrimoireCatalog.index(a) < 0 || sp == null || count(p, a) <= 0) return;
                if (!(skill instanceof SummonerSkill ss) || !ss.modeUnlocked(inst, p, SummonerRules.AWAKENING)) { say(p, "Awakening is not open yet."); return; }
                long now = p.level().getGameTime();
                if (tag(p, K_WAKE).getLong(a) > now && tag(p, K_WAKE).getLong(a) - now < 200_000L) { say(p, "That card's big move is still waiting."); return; }
                List<Mob> mine = new ArrayList<>();
                for (Mob m : Summons.owned(p)) if (m instanceof SummonBeast bb && bb.species() == sp) mine.add(m);
                if (mine.isEmpty()) { say(p, "None of them is in the field."); return; }
                double price = SummonerRules.awakeningCost(SummonRules.cost(SummonRules.Card.BEAST, NUConfig.SUMMON_MAGICULE_COST.get()));
                if (!SkillUtil.spendMagicules(p, price)) return;
                int queued = 0;
                for (Mob m : mine) if (SummonerSpecialRunner.queueAwakened(m, now + 4L * queued)) queued++;
                if (queued == 0) { SkillUtil.refund(p, price); say(p, "This card has no awakened move yet."); return; }
                tag(p, K_WAKE).putLong(a, now + SummonerRules.awakeningCooldown(Summons.topCommand(p)));
                com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "summoner.awaken", a);   // advancements
            }
            case GrimoireView.STRENGTHEN -> {
                if (a.isEmpty()) { skill.onPressed(inst, p, 0, SummonerRules.STRENGTHEN); return; }   // everyone in the field
                SummonSpecies sp = SummonSpecies.byId(a);
                if (GrimoireCatalog.index(a) < 0 || count(p, a) <= 0) return;
                int level = plus(p, a);
                if (level >= GrimoireRules.MAX_PLUS) { say(p, "This card has its full strength."); return; }
                if (!SkillUtil.spendMagicules(p, SummonerRules.canonStrengthenCost(SummonRules.cost(SummonRules.Card.BEAST, NUConfig.SUMMON_MAGICULE_COST.get())) * (level + 1))) return;
                tag(p, K_PLUS).putInt(a, GrimoireRules.nextPlus(level));
                if (sp != null) Summons.strengthenSpecies(p, sp, GrimoireRules.nextPlus(level));
            }
            case GrimoireView.COMMAND -> {
                for (Mob m : Summons.owned(p)) {
                    if (m.getId() != n) continue;
                    int now = Summons.deputize(p, m, tier.ultimate());
                    if (now < 0) say(p, "That kind of follower already has its Generals.");
                    return;
                }
                say(p, "That is not one of your followers.");
            }
            case GrimoireView.CREATE -> {
                int i = GrimoireCatalog.index(a);
                if (i < 0 || !GrimoireCatalog.creatable(i) || !GrimoireRules.mayCreate(i, mf)) { say(p, "That card cannot be made: in the book only Insect and Beast cards are made, the other kinds come from fusing."); return; }
                int rank = GrimoireCatalog.RANK[i];
                if (rank > SummonerPowerRules.topRank(tier, mf)) { say(p, "Not open yet: raise your mastery."); return; }
                int free = Math.max(0, SummonerPowerRules.slots(tier, mf) - total(p));
                double unit = freeStart(p, rank) ? 0.0 : GrimoireRules.createCost(SummonRules.cost(SummonRules.Card.BEAST, NUConfig.SUMMON_MAGICULE_COST.get()), rank);
                int per = p.isCreative() ? 0 : GrimoireRules.stones(rank);
                int k = GrimoireRules.createCount(n, free, magicules(p), unit, stonesHeld(p, rank), per);
                if (k <= 0) { say(p, free <= 0 ? "Your book is full." : per > 0 && stonesHeld(p, rank) < per ? "You need more Summoning Crystals of this rank." : "Not enough magicules."); return; }
                if (unit > 0 && !SkillUtil.spendMagicules(p, unit * k)) return;
                takeStones(p, rank, per * k);
                add(p, a, k);
            }
            case GrimoireView.FUSE -> {
                if (!GrimoireRules.pageOpen(2, mf, tier.ultimate())) { say(p, "The Fuse page opens as your mastery grows."); return; }
                String named = NUConfig.summonerFusions() ? GrimoireView.named(a, b) : null;
                if (named != null && GrimoireCatalog.index(named) >= 0 && !a.equals(b)) {      // a secret fusion: exactly these two cards, whatever their rank
                    if (count(p, a) - out(p, a) < 1 || count(p, b) - out(p, b) < 1) { say(p, "Both cards must be free (not in the field)."); return; }
                    boolean first = !tag(p, K_FOUND).getBoolean(named);
                    add(p, a, -1); add(p, b, -1); add(p, named, 1);
                    if (first) discovered(p, named);
                    return;
                }
                int r = GrimoireRules.fuseResult(a, b);
                if (r < 0) { say(p, "These two cards do not fuse."); return; }
                boolean same = a.equals(b);
                if (same || count(p, a) - out(p, a) < 1 || count(p, b) - out(p, b) < 1) { say(p, "Both cards must be free (not in the field)."); return; }
                add(p, a, -1);        // both go and the result comes in one step: nothing can be doubled or lost between them
                add(p, b, -1);
                add(p, GrimoireCatalog.IDS[r], 1);
                com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "summoner.fuse", GrimoireCatalog.IDS[r]);   // advancements
            }
            case GrimoireView.ORDER -> { if (!GrimoireRules.pageOpen(3, mf, tier.ultimate())) say(p, "The Army page opens as your mastery grows."); else p.getPersistentData().putInt(K_ORDER, GrimoireRules.cleanOrder(n)); }
            case GrimoireView.ART -> {
                for (int i = 0; i < ART_IDS.length; i++) {
                    if (!ART_IDS[i].equals(a)) continue;
                    Component msg = SummonerArts.cast(p, Art.values()[i].id);
                    p.displayClientMessage(msg, true);
                    return;
                }
            }
            case GrimoireView.PASSIVE -> {
                if (!GrimoireRules.pageOpen(4, mf, tier.ultimate())) { say(p, "The Power page opens as your mastery grows."); return; }
                var pass = com.newuniverse.nusmp.skill.rules.SummonerPassiveRules.byId(passiveId(a));
                if (pass == null) return;
                if (!SummonerPassives.isOpen(p, inst, skill, pass)) { say(p, "That passive is not open yet."); return; }
                SummonerPassives.setSwitch(p, pass, n != 0);
            }
            case GrimoireView.DISCARD -> {        // throw a free copy of a card that has no creature away
                int di = GrimoireCatalog.index(a);
                if (di < 0 || SummonSpecies.byId(a) != null || count(p, a) - out(p, a) < 1) { say(p, "Only a free card without a creature can be discarded."); return; }
                add(p, a, -1);
            }
            case GrimoireView.RENAME -> { if (GrimoireCatalog.index(a) >= 0 && count(p, a) > 0) rename(p, a, b); }
            case GrimoireView.SPLIT -> {
                String[] parts = GrimoireView.parts(a);
                if (parts == null || GrimoireCatalog.index(a) < 0 || count(p, a) < 1) return;
                if (out(p, a) > 0) { say(p, "Recall it first."); return; }
                add(p, a, -1); add(p, parts[0], 1); add(p, parts[1], 1);                       // both steps in one go: no card can be doubled
            }
            default -> { }
        }
    }

    /** The first time a secret fusion is made: light, a sound and its name in large letters (it is saved for good in the found list by {@link #add}). */
    private static void discovered(ServerPlayer p, String id) {
        var name = Component.translatable("anime_multiverse.summoner.creatures." + id);
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket(10, 60, 20));
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(name.copy().withStyle(net.minecraft.ChatFormatting.GOLD)));
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(Component.literal("A secret fusion")));
        SkillFx.ring(p.serverLevel(), p.position(), 3.0, 0xFFE860);
        SkillFx.sound(p.serverLevel(), p.position(), net.minecraft.sounds.SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);
    }

    // ---------------------------------------------------------------- admin (rule 21 / 23)
    /** {@code /multiverse summoner book give <id> <n>}: cards into the book of the caller, whatever the price (op). */
    static int adminGive(ServerPlayer p, String id, int n) {
        if (GrimoireCatalog.index(id) < 0) return 0;
        add(p, id, Math.max(1, Math.min(90, n)));
        return 1;
    }

    static void adminClear(ServerPlayer p) {
        p.getPersistentData().remove(K_BOOK);
        p.getPersistentData().remove(K_FOUND);
    }
}
