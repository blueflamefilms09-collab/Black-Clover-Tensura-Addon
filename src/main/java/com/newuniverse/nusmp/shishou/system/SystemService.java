package com.newuniverse.nusmp.shishou.system;

import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.shishou.ShishouData;
import com.newuniverse.nusmp.shishou.ShishouRecord;
import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why: the server side of Shishou's Self-Evolution System and of the System Lady. Magic-stone value from the sword's meals raises the rank and gives Evolution points; the wielder spends them in the System screen (buy a
 * node, scrap one); Potential Release is the sword's big temporary surge; and the story event (the first Potential Release at low health) runs the System Lady's scene, buys her nodes, plays out the Authority window and
 * ends with her farewell and the Ultimate skill. Every decision is here; the client only draws and asks. One record per world (one Shishou), per-player maps keyed by UUID and cleared at logout. Worst case per tick:
 * one scene entry (one wielder), and during Authority one box query a second (at most {@link SystemRules#AUTHORITY_TARGET_CAP} targets, at most 4 effects).
 */
public final class SystemService {
    private SystemService() {}

    private static final Map<UUID, Long> LAST_ACT = new HashMap<>();
    private static final Map<UUID, Scene> SCENES = new HashMap<>();
    private static boolean wasInControl;
    private static final Map<UUID, java.util.Set<net.minecraft.resources.ResourceLocation>> KNOWN = new HashMap<>();

    /** The story scene of one wielder: when it started and whether the escape was used. */
    private static final class Scene {
        final long start;
        boolean escaped;
        int beat;
        Scene(long start) { this.start = start; }
    }

    // beats (the client draws them): 1 glow, 2 her voice, 3 forecast, 4 request, 5 consolidation, 6 angel, 7 back to the fight, 8 farewell, 9 dissolve, 10 end
    /** The line said at each story beat (index beat - 1); beats 8 to 10 are said where they are sent. */
    private static final String[] BEAT_VOICE = {"potential_release", "priority_access", "forecast", "transfer_authority", "authority_accepted", "sanctuary", "authority_active"};
    public static final int B_GLOW = 1, B_VOICE = 2, B_FORECAST = 3, B_REQUEST = 4, B_CONSOLIDATE = 5, B_ANGEL = 6, B_FIGHT = 7, B_FAREWELL = 8, B_DISSOLVE = 9, B_END = 10;
    private static final int[] BEAT_AT = {0, 50, 110, 170, 230, 330, 400};

    private static SystemState st(MinecraftServer s) { return SystemData.get(s).state(); }

    private static void dirty(MinecraftServer s) { SystemData.get(s).touch(); }

    public static boolean wielder(ServerPlayer p) { return ShishouData.bound() && ShishouData.get().cap().isOwner(p.getUUID()); }

    private static boolean act(ServerPlayer p) {
        long now = p.level().getGameTime();
        Long last = LAST_ACT.get(p.getUUID());
        if (last != null && now - last < SystemRules.ACTION_GAP_TICKS) return false;
        LAST_ACT.put(p.getUUID(), now);
        return true;
    }

    // ---------------------------------------------------------------- the stone hook
    /** Called with the experience value of a meal (a magic stone or crystal worth more, a plain drop less): it is also the stone value of the System. */
    public static void onValue(MinecraftServer server, long value) {
        if (server == null || value <= 0L) return;
        SystemState s = st(server);
        s.gainAuthority(server.overworld().getGameTime(), SystemLibraryRules.boostedGain(AuthorityRules.stoneGain(value), s.libLearned(), s.libXp()));                    // 6.25.0: a meal also feeds her Authority
        int gained = s.addStone(value);
        ServerPlayer mw = onlineWielder(server);
        if (mw != null) growMastery(mw, SystemGate.mealShare(value) + gained * SystemGate.PER_RANK);          // 7.x: ranks fill the Shinso System's mastery (Potential Release needs it full)
        if (gained > 0) {
            s.announce("《Rank " + s.rank() + " reached. Evolution points: " + s.points() + ".》");
            dirty(server);
            ServerPlayer w = onlineWielder(server);
            if (w != null) {
                LadyTalk.say(w, LadyTalk.Cat.RANK_UP, w.level().getGameTime());
                w.displayClientMessage(Component.literal("《Rank up: " + s.rank() + ". +" + SystemRules.pointsFor(s.rank() - gained, s.rank()) + " Evolution points.》").withStyle(ChatFormatting.AQUA), true);
                sendView(w, false, 0);
            }
        } else {
            dirty(server);
        }
    }

    /** A kill by the wielder or his sword: Authority +2,000, +20,000 for a boss (design section 4). One lookup, no scan. */
    public static void onKill(MinecraftServer server, net.minecraft.world.entity.LivingEntity victim) {
        if (server == null || victim == null || !ShishouData.bound()) return;
        boolean boss = com.newuniverse.nusmp.balance.BalanceLaw.isBoss(victim);
        st(server).gainAuthority(server.overworld().getGameTime(), boss ? AuthorityRules.BOSS_GAIN : AuthorityRules.KILL_GAIN);
        ServerPlayer kw = onlineWielder(server);
        if (kw != null) growMastery(kw, boss ? SystemGate.PER_BOSS : SystemGate.PER_KILL);
        if (kw != null && boss) LadyTalk.say(kw, LadyTalk.Cat.BOSS_KILL, server.overworld().getGameTime());
        if (kw != null) {                                                                                           // 7.x: Evolution points from the kill (EP compared with the wielder's, fewer for repeats)
            long now = server.overworld().getGameTime();
            double vEp = 0.0, wEp = 0.0;
            try {
                var me = io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(kw);
                var vi = io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(victim);
                if (me != null) wEp = me.getEP();
                if (vi != null) vEp = vi.getEP();
            } catch (RuntimeException | LinkageError e) { vEp = 0.0; wEp = 0.0; }
            int baseH = EvolutionRules.baseHundredths(EvolutionRules.ratio(vEp, wEp, victim.getMaxHealth(), kw.getMaxHealth()));
            String kind = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType()).toString();
            int got = baseH > 0 && !(victim instanceof net.minecraft.world.entity.player.Player) ? st(server).killPoints(kind, now, baseH) : 0;
            if (got > 0) {
                say(kw, "《+" + got + " Evolution point" + (got == 1 ? "" : "s") + " (" + victim.getType().getDescription().getString() + " x" + st(server).kindCount(kind, now) + ").》", ChatFormatting.AQUA);
                st(server).announce("《+" + got + " Evolution points from a kill.》");
            }
        }
        dirty(server);
    }

    private static ServerPlayer onlineWielder(MinecraftServer server) {
        if (!ShishouData.bound()) return null;
        UUID o = ShishouData.get().cap().owner();
        return o == null ? null : server.getPlayerList().getPlayer(o);
    }

    // ---------------------------------------------------------------- the view
    public static void sendView(ServerPlayer p, boolean open, int page) {
        MinecraftServer server = p.getServer();
        if (server == null || !ShishouData.bound()) return;
        SystemState s = st(server);
        long now = p.level().getGameTime();
        ShishouRecord rec = ShishouData.get().record();
        int next = (int) Math.min(Integer.MAX_VALUE, SystemRules.stoneFor(Math.min(SystemRules.MAX_RANK, s.rank() + 1)));
        SystemNet.send(p, new SystemNet.View(open, page, s.stage(), s.rank(), s.stone(), next, s.points(), s.owned(), s.spFailed(), (int) s.durability(now), SystemRules.DURABILITY_MAX,
                (int) rec.mana(now), (int) rec.maxMana(), rec.level(), SystemRules.seconds(Math.max(0L, s.releaseUntil() - now)), SystemRules.seconds(Math.max(0L, s.authUntil() - now)), (int) s.authorityValue(now), s.authorityLocked(now), s.recent(SystemRules.VIEW_LOG),
                shinsoPercent(p), SystemComments.pick(s.stage(), shinsoPercent(p), s.released(now), p.getHealth() / Math.max(1.0f, p.getMaxHealth()), s.rank(), now / 1200L + p.getId()),
                page == 6 ? SystemStats.lines(p, shinsoPercent(p)) : List.of(), s.castOff(), rec.learned(), s.libLearned(), SystemRules.seconds(Math.max(0L, s.libReadyAt() - now)), s.libFails(), s.libXp().clone()));
    }

    // ---------------------------------------------------------------- the asks from the screen
    public static void onReq(ServerPlayer p, int kind, int arg) {
        if (kind < 0 || kind > SystemNet.KIND_MAX || !wielder(p) || !act(p)) return;
        MinecraftServer server = p.getServer();
        if (server == null) return;
        SystemState s = st(server);
        switch (kind) {
            case SystemNet.KIND_OPEN, SystemNet.KIND_REFRESH -> sendView(p, kind == SystemNet.KIND_OPEN, Math.max(0, Math.min(7, arg)));
            case SystemNet.KIND_BUY -> {
                SystemRules.Node n = SystemRules.Node.byOrdinal(arg);
                SystemState.Buy r = s.buy(n);
                switch (r) {
                    case OK -> { s.announce("《" + n.english + " acquired.》"); say(p, "《" + n.english + " acquired.》", ChatFormatting.AQUA); com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "shinso.evolve"); }
                    case FAILED_RETRY -> { s.announce("《Evolution failed. Try again.》"); say(p, "《Evolution failed. Try again.》", ChatFormatting.RED); }
                    case NO_POINTS -> say(p, "《Not enough Evolution points.》", ChatFormatting.GRAY);
                    case NEEDS_FIRST -> say(p, "《The earlier skill is needed first.》", ChatFormatting.GRAY);
                    default -> { }
                }
                dirty(server);
                sendView(p, false, n != null && n.ordinal() >= SystemRules.Node.SWORD_SENSORY.ordinal() ? 7 : 2);
            }
            case SystemNet.KIND_STUDY -> SystemLibrary.study(p, arg);
            case SystemNet.KIND_TRAIN -> SystemLibrary.train(p, arg);                                                 // Library XP: a point of Evolution into a learned skill                                                   // lane shinso-ui: study a Library book (the server rolls, charges and rests)
            case SystemNet.KIND_FORM -> SystemCast.chooseForm(p, arg);                                              // the form picker: the same cast, to the form asked for
            case SystemNet.KIND_CAST -> {                                                                              // lane shinso-ui: the Use button of a skill entry (the server checks node, lock, rest and Authority as for the key)
                if (SystemCastRules.Cast.byIndex(arg) == null) return;
                SystemCast.run(p, arg);
            }
            case SystemNet.KIND_TOGGLE -> {                                                                            // 7.x: the Casts page switch "she may use this on her own"
                if (arg >= 100) {                                                                                      // 100 + n: the behaviour switches (chatter, Top Priority, Forecast)
                    if (arg - 100 >= SystemCastRules.SW_COUNT) return;
                    s.setCastOff(SystemCastRules.toggleSwitch(s.castOff(), arg - 100));
                } else {
                    if (SystemCastRules.Cast.byIndex(arg) == null) return;
                    s.setCastOff(SystemCastRules.toggleAuto(s.castOff(), arg));
                }
                dirty(server);
                sendView(p, false, 0);
            }
            case SystemNet.KIND_CONSOLIDATE -> SystemConsolidate.propose(p);                                          // 7.x: the Consolidation page asks her to look through the wielder's skills
            case SystemNet.KIND_SCRAP -> {
                SystemRules.Node n = SystemRules.Node.byOrdinal(arg);
                if (s.stage() < SystemState.STAGE_LADY) { say(p, "《Consolidation needs the System Lady.》", ChatFormatting.GRAY); return; }
                if (s.scrap(n)) { SystemLadyVoice.say(p, "consolidation_complete", 100L); s.announce("《" + n.english + " scrapped: +" + SystemRules.scrapValue(n) + " points.》"); dirty(server); }
                sendView(p, false, 3);
            }
            default -> { }
        }
    }

    private static void say(ServerPlayer p, String text, ChatFormatting c) { p.displayClientMessage(Component.literal(text).withStyle(c), true); }

    // ---------------------------------------------------------------- the skill's modes
    /** One press of the skill: mode 0 System screen, 1 Potential Release, 2 Authority Transfer (the Lady), 3 Consolidation page. */
    public static void press(ServerPlayer p, int mode) {
        if (!wielder(p) || !act(p)) return;
        switch (mode) {
            case 0 -> { sendView(p, true, 0); SystemLadyVoice.say(p, "shinso_online", 12000L); growMastery(p, SystemGate.PER_PRESS); }
            case 1 -> potentialRelease(p);
            case 2 -> authority(p);
            default -> SystemConsolidate.propose(p);                                                  // 7.x: she names the skills you hardly use and asks first (the old page stays under the tab Consol.)
        }
    }

    /** May this player use the sword mode: always for Telekinesis, otherwise only with its node (server setting {@code lockModesBehindNodes}). */
    public static boolean modeUnlocked(ServerPlayer p, String modeId) {
        SystemRules.Node n = SystemRules.nodeForMode(modeId);
        if (n == null || !com.newuniverse.nusmp.shishou.ShishouConfig.lockModes()) return true;
        MinecraftServer server = p.getServer();
        return server != null && st(server).has(n);
    }

    /** Lane shinso-ui: is this wheel entry (0..OWN-1 System/Release, then the sword modes, then the node casts) open for the wielder? Telekinesis, System and Potential Release always; a sword mode when {@link #modeUnlocked}; a cast when its node is owned. */
    public static boolean wheelOpen(ServerPlayer p, int ownCount, int swordEnd, int index) {
        if (index < ownCount) return true;
        if (index >= swordEnd) {
            SystemCastRules.Cast c = SystemCastRules.Cast.byIndex(index - swordEnd);
            MinecraftServer server = p.getServer();
            return c != null && server != null && st(server).has(c.node);
        }
        com.newuniverse.nusmp.shishou.ShishouModes.Mode m = com.newuniverse.nusmp.shishou.ShishouModes.byIndex(index - ownCount);
        if (m == com.newuniverse.nusmp.shishou.ShishouModes.Mode.TELEKINESIS && com.newuniverse.nusmp.shishou.ShishouConfig.loyaltyThrow()
                && !(com.newuniverse.nusmp.shishou.ShishouConfig.throwHunts() && com.newuniverse.nusmp.shishou.ShishouData.bound() && com.newuniverse.nusmp.shishou.ShishouData.get().cap().form() == com.newuniverse.nusmp.shishou.ShishouCap.Form.MINION)) return false;       // owner: the throw is the sword's own right click, not a slot; while he is out the slot calls him back
        return m == null || modeUnlocked(p, m.id());
    }

    /** Lane shinso-ui: is the sword AI switched on in his menu (default on)? The server setting {@code swordAi} is checked by the caller. */
    public static boolean swordAiOn(MinecraftServer server) { return server != null && !SystemCastRules.switchOff(st(server).castOff(), SystemCastRules.SW_SWORD_AI); }

    /** One press of a node cast (Inferno Burst ... Guardian Armour); index into {@link SystemCastRules.Cast}. */
    public static void cast(ServerPlayer p, int index) {
        if (!wielder(p) || !act(p)) return;
        SystemCast.run(p, index);
    }

    public static void potentialRelease(ServerPlayer p) {
        MinecraftServer server = p.getServer();
        if (server == null || !(p.level() instanceof ServerLevel sl)) return;
        SystemState s = st(server);
        long now = sl.getGameTime();
        boolean gateOn = com.newuniverse.nusmp.shishou.ShishouConfig.requireMastery();
        boolean mastered = shinsoMastered(p);
        if (!SystemGate.releaseAllowed(gateOn, mastered)) { say(p, SystemGate.lockedLine(shinsoPercent(p)), ChatFormatting.GRAY); return; }
        if (s.released(now)) { say(p, "《Potential Release is already running.》", ChatFormatting.GRAY); return; }
        if (!s.canRelease(now)) { say(p, now < s.releaseReadyAt() ? "《Potential Release is resting (" + SystemRules.seconds(s.releaseReadyAt() - now) + " s).》" : "《Durability is too low.》", ChatFormatting.GRAY); return; }
        long authCost = SystemCastRules.releaseAuthorityCost(s.stage());
        if (authCost > 0L && (s.authorityLocked(now) || s.authorityValue(now) < authCost)) { say(p, "《Potential Release needs " + authCost + " Authority (" + s.authorityValue(now) + ").》", ChatFormatting.GRAY); return; }
        ShishouRecord rec = ShishouData.get().record();
        if (!rec.spend(now, rec.maxMana() * SystemRules.RELEASE_MANA_SHARE)) { say(p, "《Not enough mana for Potential Release.》", ChatFormatting.GRAY); return; }
        if (authCost > 0L) s.spendAuthority(now, authCost);
        s.startRelease(now);
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, SystemRules.RELEASE_TICKS, 2, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, SystemRules.RELEASE_TICKS, 1, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, SystemRules.RELEASE_TICKS, 1, false, false));
        s.announce("《Unleash Potential.》");
        LadyTalk.say(p, LadyTalk.Cat.RELEASE, now);
        VfxSpawn.sendFollowing(sl, VfxShape.SPIRIT_AURA, p, p.position().add(0, 1.0, 0), 0xFFFFF4C2, 80, 1.4f);
        VfxSpawn.sendFollowing(sl, VfxShape.SPIRIT_AURA, p, p.position().add(0, 0.5, 0), 0xFF3A1A5A, 80, 1.8f);          // white-gold glow with "shadowy fire" at the edges (research C.2)       // Potential Release: a rising aura round the wielder, not a blast
        sl.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0f, 1.6f);
        boolean story = SystemGate.startsStory(gateOn, mastered, s.stage(), SCENES.containsKey(p.getUUID()), p.getHealth() / Math.max(1.0f, p.getMaxHealth()));
        if (story) {
            SCENES.put(p.getUUID(), new Scene(now));
        } else if (s.stage() < SystemState.STAGE_LADY) {
            SystemLadyVoice.say(p, "potential_release", 200L);
        } else if (s.stage() >= SystemState.STAGE_LADY && p.getRandom().nextInt(100) < SystemRules.ECHO_PERCENT) {
            s.countEcho();
            s.announce("《...Master. I am proud to have served.》");
            say(p, "《...Master. I am proud to have served.》", ChatFormatting.WHITE);
            SystemLadyVoice.say(p, "proud", 200L);
        }
        dirty(server);
        sendView(p, false, 0);
    }

    public static void authority(ServerPlayer p) {
        MinecraftServer server = p.getServer();
        if (server == null) return;
        SystemState s = st(server);
        long now = p.level().getGameTime();
        if (s.stage() < SystemState.STAGE_LADY) { say(p, "《Only the System Lady can take authority.》", ChatFormatting.GRAY); return; }
        if (!s.canAuthority(now)) { say(p, "《Authority is resting.》", ChatFormatting.GRAY); return; }
        if (s.authorityLocked(now) || !s.spendAuthority(now, SystemCastRules.TRANSFER_COST)) { say(p, "《Authority Transfer needs " + SystemCastRules.TRANSFER_COST + " Authority (" + s.authorityValue(now) + ").》", ChatFormatting.GRAY); return; }
        s.startAuthority(now);
        s.announce("《Authority transferred.》");
        dirty(server);
        say(p, "《Authority transferred. I will act for you.》", ChatFormatting.WHITE);
        LadyTalk.say(p, LadyTalk.Cat.TAKEOVER_START, now);
        SystemLadyVoice.say(p, "authority_active", 100L);
        sendHud(p);                                                                                                // the takeover banner starts at once
        sendView(p, false, 0);
    }

    // ---------------------------------------------------------------- the world tick (one cheap pass)
    public static void tick(MinecraftServer server) {
        if (server == null || !ShishouData.bound()) return;
        ServerPlayer w = onlineWielder(server);
        if (w == null) return;
        long now = w.level().getGameTime();
        SystemState s = st(server);
        if (now % 1200L == 0L) { s.seeWielder(now); dirty(server); }                                              // 7.x world event: the wielder was here this minute
        Scene sc = SCENES.get(w.getUUID());
        if (sc != null) runScene(server, w, s, sc, now);
        boolean inControl = s.authority(now);
        if (inControl && now % SystemRules.AUTHORITY_PULSE_TICKS == 0L) pulse(w, s, sc);
        if (wasInControl && !inControl) LadyTalk.say(w, LadyTalk.Cat.TAKEOVER_END, now);
        wasInControl = inControl;
        SystemLadyService.tick(w);
    }

    /** Should her body stand beside the wielder now: from the angel beat to the farewell of the story, or while her Authority acts (6.7.2). */
    public static boolean ladyVisible(ServerPlayer w) {
        if (w.getServer() == null || !wielder(w)) return false;
        Scene sc = SCENES.get(w.getUUID());
        if (sc != null && sc.beat >= B_ANGEL && sc.beat < B_DISSOLVE) return true;
        return st(w.getServer()).authority(w.level().getGameTime());
    }

    /** Her wings spread wide while Authority acts. */
    public static boolean ladyActing(ServerPlayer w) { return w.getServer() != null && st(w.getServer()).authority(w.level().getGameTime()); }

    private static void runScene(MinecraftServer server, ServerPlayer w, SystemState s, Scene sc, long now) {
        long t = now - sc.start;
        while (sc.beat < BEAT_AT.length && t >= BEAT_AT[sc.beat]) {
            int beat = sc.beat + 1;
            sc.beat++;
            int a = 0, b = 0;
            if (beat == B_FORECAST) { a = 279; b = 91; }
            if (beat == B_CONSOLIDATE) {
                for (SystemRules.Node n : SystemRules.STORY_ORDER) s.storyBuy(n);
                s.givePoints(SystemRules.POINTS_PER_RANK);
                a = s.points();
                s.announce("《Consolidation complete. Evolution points left: " + s.points() + ".》");
            }
            if (beat == B_FIGHT) { s.startStoryAuthority(now); s.announce("《Authority active for 30 seconds.》"); }
            SystemNet.send(w, new SystemNet.Cutscene(beat, a, b));
            SystemLadyVoice.say(w, BEAT_VOICE[beat - 1], 0L);
            dirty(server);
        }
        long end = sc.start + BEAT_AT[BEAT_AT.length - 1] + SystemRules.AUTHORITY_TICKS;
        if (sc.beat == BEAT_AT.length && now >= end) { sc.beat++; SystemNet.send(w, new SystemNet.Cutscene(B_FAREWELL, 2, 0)); SystemLadyVoice.say(w, "recoverability", 0L); s.announce("《Recoverability: 2%.》"); dirty(server); }
        if (sc.beat == BEAT_AT.length + 1 && now >= end + 120) { sc.beat++; SystemNet.send(w, new SystemNet.Cutscene(B_DISSOLVE, 0, 0)); SystemLadyVoice.say(w, "proud", 0L); }
        if (sc.beat == BEAT_AT.length + 2 && now >= end + 240) {
            SCENES.remove(w.getUUID());
            s.setStage(SystemState.STAGE_LADY);
            s.announce("《Remaining: Information Notice, Language Translation.》");
            SystemNet.send(w, new SystemNet.Cutscene(B_END, 0, 0));
            SystemLadyVoice.say(w, "god_of_wisdom", 0L);
            syncSkills(w);
            dirty(server);
            sendView(w, false, 0);
        }
    }

    /** One pulse of her Authority: the strongest foes in range take a hit, a few flames; below a tenth of health she pulls the wielder back once. */
    private static void pulse(ServerPlayer w, SystemState s, Scene sc) {
        if (!(w.level() instanceof ServerLevel sl)) return;
        boolean acted = SystemCast.autoAct(w);                                                                  // 7.x: she fights with what you have learned (free casts)
        if (acted) LadyTalk.say(w, LadyTalk.Cat.TAKEOVER_ACT, sl.getGameTime());
        List<Monster> near = sl.getEntitiesOfClass(Monster.class, w.getBoundingBox().inflate(SystemRules.AUTHORITY_RANGE), m -> m.isAlive());
        int n = Math.min(SystemRules.AUTHORITY_TARGET_CAP, near.size());
        for (int i = 0; i < n; i++) {
            Monster m = near.get(i);
            float dmg = BalanceLaw.damage(w, m, (float) SystemRules.AUTHORITY_RAW, 0.5);
            if (dmg > 0f) m.hurt(sl.damageSources().playerAttack(w), dmg);
            if (i < 4) VfxSpawn.send(sl, VfxShape.LIGHTNING_SPEAR, w.getEyePosition(), m.position().add(0, 1, 0), 0xFFFFFFFF, 16, 1.0f);
        }
        if (s.has(SystemRules.Node.SKILL_TAKER_SP)) {                                                       // Skill Taker: Nameless's Untouchable lock is taken (the Dungeon Master it first broke is retired)
            double reach = SystemRules.AUTHORITY_RANGE * 1.5;
            for (com.newuniverse.nusmp.arc.nameless.NamelessBoss nm : com.newuniverse.nusmp.arc.nameless.NamelessBoss.live()) {
                if (nm.level() == sl && nm.distanceToSqr(w) <= reach * reach) nm.breakLock(com.newuniverse.nusmp.arc.nameless.NamelessMath.Cause.STEAL);
            }
        }
        if (sc != null && !sc.escaped && w.getHealth() < w.getMaxHealth() * 0.1f) {
            sc.escaped = true;
            Vec3 back = w.getLookAngle().multiply(-1, 0, -1);
            back = back.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : back.normalize();
            Vec3 to = w.position().add(back.scale(10));
            if (sl.noCollision(w.getBoundingBox().move(to.subtract(w.position())))) {
                VfxSpawn.send(sl, VfxShape.SPACE_PORTAL, w.position().add(0, 1, 0), w.position().add(0, 2, 0), 0xFFFFD700, 20, 1.2f);
                w.teleportTo(to.x, to.y, to.z);
            }
            w.setHealth(Math.max(w.getHealth(), w.getMaxHealth() * 0.5f));
            say(w, "《Dimension Jump.》", ChatFormatting.GOLD);
            SystemLadyVoice.say(w, "dimension_jump", 100L);
        }
    }

    // ---------------------------------------------------------------- mastery of the Shinso System (7.x): the key to Potential Release and to the System Lady
    private static ManasSkillInstance shinsoInstance(ServerPlayer p) {
        Skills sk = skillsOf(p);
        return sk == null ? null : sk.getSkill(NUSkills.SHINSO_SYSTEM.getId()).orElse(null);
    }

    /** Is the wielder's Shinso System skill fully mastered. */
    public static boolean shinsoMastered(ServerPlayer p) {
        ManasSkillInstance i = shinsoInstance(p);
        return i != null && i.isMastered(p);
    }

    /** Whole percent of the Shinso System's mastery (0 when the skill is not there). */
    public static int shinsoPercent(ServerPlayer p) {
        ManasSkillInstance i = shinsoInstance(p);
        return i == null ? 0 : SystemGate.percent(i.getMastery(), i.getMaxMastery());
    }

    /** Adds a share of the skill's max mastery (one skill lookup, no scan). Nothing once it is full. */
    static void growMastery(ServerPlayer p, double share) {
        ManasSkillInstance i = shinsoInstance(p);
        if (i == null || i.isMastered(p)) return;
        if (st(p.getServer()).has(SystemRules.Node.PARALLEL_THOUGHT)) share *= 1.5;                             // Parallel Thought: mastery comes quicker
        double pts = SystemGate.points(share, i.getMaxMastery());
        if (pts <= 0.0) return;
        i.addMasteryPoint(p, pts * com.newuniverse.nusmp.skill.MasteryBoost.classMult(p));
        i.markDirty();
    }

    /** For the admin command: the online wielder or null. */
    static ServerPlayer adminWielder(MinecraftServer server) { return onlineWielder(server); }

    /** For the admin command: sets the Shinso System's mastery to a percent of its max. False when the player has no such skill. */
    static boolean adminSetMastery(ServerPlayer p, int percent) {
        ManasSkillInstance i = shinsoInstance(p);
        if (i == null) return false;
        i.setMastery(i.getMaxMastery() * Math.max(0, Math.min(100, percent)) / 100.0);
        i.markDirty();
        return true;
    }

    // ---------------------------------------------------------------- skills: the wielder has the Shinso System (and the System Lady after her farewell)
    private static Skills skillsOf(ServerPlayer p) {
        try { return SkillAPI.getSkillsFrom(p); } catch (RuntimeException e) { return null; }
    }

    /** The how-it-works message in chat after a skill is given (owner, 7.x): a few short lines, once per grant. */
    public static void guide(ServerPlayer p, boolean lady) {
        List<String> lines = SystemGuide.lines(lady);
        for (int i = 0; i < lines.size(); i++) p.sendSystemMessage(Component.literal(lines.get(i)).withStyle(i == 0 ? ChatFormatting.AQUA : ChatFormatting.GRAY));
    }

    /** Makes the player's skill list right: the wielder has the Shinso System, and the System Lady once the story reached her; everybody else has neither. */
    public static void syncSkills(ServerPlayer p) {
        MinecraftServer server = p.getServer();
        if (server == null || !ShishouData.bound()) return;
        Skills skills = skillsOf(p);
        if (skills == null) return;
        boolean w = wielder(p);
        int stage = st(server).stage();
        var shinso = NUSkills.SHINSO_SYSTEM.getId();
        var lady = NUSkills.SYSTEM_LADY.getId();
        boolean hasS = skills.getSkill(shinso).isPresent(), hasL = skills.getSkill(lady).isPresent();
        if (w && stage >= SystemState.STAGE_SHINSO && !hasS) skills.learnSkill(com.newuniverse.nusmp.skill.FreeLearn.of(NUSkills.SHINSO_SYSTEM.get()), Component.literal("《Shinso System online.》").withStyle(ChatFormatting.AQUA));
        if (w && stage >= SystemState.STAGE_SHINSO && !hasS) guide(p, false);
        if (w && stage >= SystemState.STAGE_LADY && !hasL) skills.learnSkill(com.newuniverse.nusmp.skill.FreeLearn.of(NUSkills.SYSTEM_LADY.get()), Component.literal("《The System Lady is yours.》").withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD));
        if (w && stage >= SystemState.STAGE_LADY && !hasL) guide(p, true);
        if (!w && hasS) skills.forgetSkill(shinso, Component.literal("《The System leaves with the sword.》").withStyle(ChatFormatting.GRAY));
        if (!w && hasL) skills.forgetSkill(lady, Component.literal("《The System Lady leaves with the sword.》").withStyle(ChatFormatting.GRAY));
    }

    /** Called from the player tick: one cheap compare every 100 ticks per player. */
    public static void playerTick(ServerPlayer p) {
        if (!ShishouData.bound() || (p.tickCount + p.getId()) % 100 != 0) return;
        syncSkills(p);
        if (wielder(p)) { chatter(p); sendHud(p); }
    }

    /** The on-screen bar's numbers: one small packet to the wielder every 100 ticks. */
    public static void sendHud(ServerPlayer p) {
        MinecraftServer server = p.getServer();
        if (server == null || !ShishouData.bound()) return;
        SystemState s = st(server);
        long now = p.level().getGameTime();
        SystemNet.send(p, new SystemNet.Hud(s.stage(), s.rank(), (int) s.authorityValue(now), s.authorityLocked(now), Math.min(100, shinsoPercent(p)),
                SystemRules.seconds(Math.max(0L, s.releaseUntil() - now)), SystemRules.seconds(Math.max(0L, s.authUntil() - now))));
    }

    /** Every 100 ticks for the wielder: she notices a new skill, low health, and greets on the first check after login. One pass over the skill list (the player's own, small). */
    private static void chatter(ServerPlayer p) {
        long now = p.level().getGameTime();
        Skills sk = skillsOf(p);
        if (sk == null) return;
        java.util.Set<net.minecraft.resources.ResourceLocation> have = new java.util.HashSet<>();
        for (ManasSkillInstance i : sk.getLearnedSkills()) if (i.getSkill() != null && i.getSkill().getRegistryName() != null) have.add(i.getSkill().getRegistryName());
        java.util.Set<net.minecraft.resources.ResourceLocation> before = KNOWN.put(p.getUUID(), have);
        if (before == null) { LadyTalk.say(p, LadyTalk.Cat.GREETING, now); return; }
        for (net.minecraft.resources.ResourceLocation id : have) {
            if (!before.contains(id) && !id.getPath().equals("shinso_system") && !id.getPath().equals("system_lady")) {
                String path = id.getPath();
                if (path.equals("wizard_king")) LadyTalk.special(p, "wizard_king", null);                                               // 6.65.0 (owner): big moments get big lines
                else if (com.newuniverse.nusmp.skill.OpSkills.isOp(path)) LadyTalk.special(p, "awakening", path.replace('_', ' '));
                else LadyTalk.say(p, LadyTalk.Cat.SKILL_NEW, now, path.replace('_', ' '));
                break;
            }
        }
        try {                                                                                                                     // True Hero / True Demon Lord: one line when it happens
            var ex = io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(p);
            if (ex != null) {
                int bits = (ex.isTrueHero() ? 1 : 0) | (ex.isTrueDemonLord() ? 2 : 0);
                Integer prev = AWAKE.put(p.getUUID(), bits);
                if (prev != null) { if ((bits & 1) != 0 && (prev & 1) == 0) LadyTalk.special(p, "hero", null); if ((bits & 2) != 0 && (prev & 2) == 0) LadyTalk.special(p, "demon_lord", null); }
            }
        } catch (RuntimeException | LinkageError ignored) { /* no Tensura storage yet */ }
        if (p.getHealth() < p.getMaxHealth() * 0.25f) LadyTalk.say(p, LadyTalk.Cat.LOW_HEALTH, now);
    }

    private static final Map<UUID, Integer> AWAKE = new HashMap<>();

    public static void onLogout(UUID id) {
        AWAKE.remove(id);
        LAST_ACT.remove(id);
        SCENES.remove(id);
        SystemLadyService.forget(id);
        SystemCast.forget(id);
        SystemConsolidate.forget(id);
        LadyTalk.forget(id);
        LadyPassives.forget(id);
        KNOWN.remove(id);
        com.newuniverse.nusmp.shishou.SwordModes.forget(id);
        com.newuniverse.nusmp.shishou.ShishouCrystals.forget(id);
    }

    /** For the self-test: the number of live scenes. */
    public static int sceneCount() { return SCENES.size(); }

    /** Drops finished or orphaned scenes (the wielder logged out): called when the world stops. */
    public static void clear() {
        for (Iterator<UUID> it = SCENES.keySet().iterator(); it.hasNext(); ) { it.next(); it.remove(); }
        LAST_ACT.clear();
        SystemLadyService.clear();
        SystemCast.clear();
    }
}
