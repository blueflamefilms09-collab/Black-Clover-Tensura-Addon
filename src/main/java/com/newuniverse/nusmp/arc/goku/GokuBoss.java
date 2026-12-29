package com.newuniverse.nusmp.arc.goku;

import com.newuniverse.nusmp.arc.ArcBoss;
import com.newuniverse.nusmp.arc.ArcCharacter;
import com.newuniverse.nusmp.arc.ArcSaga;
import com.newuniverse.nusmp.arc.lines.BossLines;
import com.newuniverse.nusmp.arc.lines.BossSpeech;
import com.newuniverse.nusmp.avatar.TensuraBridge;
import com.newuniverse.nusmp.boss.rules.BossHealGuard;
import com.newuniverse.nusmp.entity.zogratis.Move;
import com.newuniverse.nusmp.entity.zogratis.MoveScheduler;
import com.newuniverse.nusmp.entity.zogratis.PowerCurve;
import com.newuniverse.nusmp.entity.zogratis.ZogratisBoss;
import com.newuniverse.nusmp.saiyan.SaiyanForms;
import com.newuniverse.nusmp.saiyan.SaiyanState;
import com.newuniverse.nusmp.saiyan.SaiyanStore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Why: the Goku boss (docs/goku_boss.md): Son Goku as an arc boss that fights in the canon order of his forms, very overpowered, and grows with the Tensura EP of the players who face him.
 * He stands on the arcs' boss framework ({@link ArcBoss}: telegraphed moves, the per-second damage budget, the boss bar, the arena and its leash, the story credit, the buff row), and adds:
 * <ul>
 * <li><b>The form ladder</b> ({@link GokuLadder}): Base to True Ultra Instinct, chosen by health and fight time, one step at a time. Every change is a 40-tick visible power-up (a gathering,
 *     a ring, a burst; he can be hit all the time, nothing is invulnerable) and then the form's damage, speed and armour are applied as TRANSIENT attribute modifiers (replaced on the next
 *     change, removed on death, removal and a lost fight, never saved).</li>
 * <li><b>Scaling</b> ({@link GokuBossMath}): once at spawn and then at most every {@link GokuBossMath#RESCAN_TICKS} ticks he reads the players near him with ONE box query, their EP with the
 *     repo's reader ({@code TensuraBridge.maxEp}), else their Saiyan Battle Power, else the difficulty preset's fixed value; health and damage follow it as a capped smooth function and never
 *     fall during a fight.</li>
 * <li><b>Moves</b> ({@link GokuMoves}): a melee combo, the Kamehameha (one server raycast, one foe query), Instant Transmission behind the target, the Spirit Bomb (a long telegraph, he is exposed
 *     afterwards, a hard hit interrupts it), a Kaio-ken burst in the early forms and, from Ultra Instinct Sign, a capped automatic dodge with a cooldown and a limit per window.</li>
 * <li><b>Safety</b>: one hit on a player takes at most {@code maxHitPercent} of their health; the Kamehameha and Spirit Bomb break no blocks unless {@code blockDamage} and the griefBlocks rule are
 *     both on; at most {@code globalCap} bosses live in the server; every particle goes through the shared budget.</li>
 * </ul>
 * He starts at 100% of the framework's power curve (no Gates, no refill, no invulnerable cutscene: the forms replace them), so the framework's damage tuning (x1.6) is divided out of
 * {@link #damageScale()} and the damage he deals is exactly the table's.
 * <p>Cost per tick: one comparison per module; once a second the framework's upkeep; every 100 ticks one box query of the players near him (at most 10 counted) with one EP read each; a form
 * change every 120 ticks at most; a particle packet every 4 ticks (at most 8 particles) while a form is on. Every move is bounded (see {@link GokuMoves}).
 */
public class GokuBoss extends ArcBoss {
    public static final String ID = "goku_boss";

    /** Who he is (the roster record every system of the arcs reads). Tier 5 (the god tier of the buff ladder). */
    public static final ArcCharacter CHARACTER = ArcCharacter.boss(ID, "Son Goku")
            .title("the Saiyan Raised on Earth").source("Dragon Ball").saga(ArcSaga.ALLIES).tier(5).colors(0xFFD020, 0xFFFFFF)
            .stats(30000, 40, 0.34, 20)
            .lines("Wow, you're strong! This is going to be fun!", "I haven't felt this alive in years!", "Heh... that was a great fight. Thanks.")
            .build();

    /** The most players read in one scan, and the radius of the box (blocks). */
    public static final int SCAN_MAX = GokuBossMath.MAX_PLAYERS;
    public static final double SCAN_RADIUS = 64.0;
    /** The form index from which his Ultra Instinct dodge exists, the last form of the early Kaio-ken bursts, and the first form that may throw a Spirit Bomb. */
    public static final int DODGE_FROM = 7, KAIO_UP_TO = 3, BOMB_FROM = 2;
    /** A hard hit of this share of his maximum health, taken while a Spirit Bomb gathers, breaks it. */
    public static final float BOMB_INTERRUPT = 0.02f;
    /** The last ticks of the Spirit Bomb telegraph in which its landing spot no longer follows the target. */
    public static final int BOMB_FREEZE = 36;

    private static final EntityDataAccessor<Integer> FORM_IDX = SynchedEntityData.defineId(GokuBoss.class, EntityDataSerializers.INT);

    /** The bosses of this class made on the server and not yet removed (the cap and the logout cleanup read it). A boss joins at construction, so a burst of summonings in one tick cannot pass the cap. */
    private static final java.util.Set<GokuBoss> LIVE = ConcurrentHashMap.newKeySet();

    private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "goku_boss/" + path); }

    private static final ResourceLocation HEALTH_ID = id("health"), DMG_ID = id("form_damage"), SPD_ID = id("form_speed"), DEF_ID = id("form_armor"),
            KAIO_DMG_ID = id("kaio_damage"), KAIO_SPD_ID = id("kaio_speed");

    private List<Move> book;
    /** 4.102.0: the strongest player's EP at the last scan, for the EP floor (server only, not saved: the next scan reads it again). */
    private double playerEp = 0.0;
    /** 4.102.0 smart spawn: the strongest player's EP and the player count of his whole dimension, read once at his first scan (server only). */
    private double dimEp = 0.0;
    private int dimPlayers = 0;
    private boolean dimRead = false;
    private double lastEpWritten = -1.0;
    /** CC Goku: the Base EP held for the fight (it only goes up, then is forgotten) and his TRUE EP in the form he is in (no ceiling; Tensura only holds {@link CcGokuRules#written} of it). */
    private double ccHeld = 0.0, trueEp = 0.0;
    /** CC Goku: what his new attacks keep between ticks (landmines, a held player, a frozen aim). Cleared when he is gone. */
    final CcGokuState ccs = new CcGokuState();
    /** Admin test: the strongest player's EP he reads instead of the real one (-1 = none). Set by {@code /multiverse goku_boss ep}. */
    private double adminEp = -1.0;
    /** The tick the last long move (a wait of 30 s or more) was started: at most one every 12 s. */
    private long lastLongAt = -100000L;
    /** CC Goku: the Hakai's purple ball was hit during its warning (it fails), and Universe 7's Spirit Bomb has been used in this fight (once a fight). */
    private boolean hakaiBroken, finalBombUsed;
    /** CC Goku, the 100 times: every hit on him is divided by these (normal and true damage, and spiritual damage), before the damage budget. 1 = off (old Goku, or the target is already inside his real bar). */
    private double ccToughness = 1.0, ccSpiritToughness = 1.0;
    private List<Move> ccPool;
    private int ccPoolKey = -2;
    private GokuBossMath.Reading reading = new GokuBossMath.Reading(GokuBossMath.Preset.OVERPOWERED.floorEp(), GokuBossMath.Source.PRESET);
    private int players = 1;
    private boolean scanned, modsApplied;
    private long nextScan;
    private double healthFactor = 1.0, damageFactor = 1.0, pace = 1.0;
    private long fightTicks, inForm, kaioUntil, staggerUntil, dodgeReadyAt, windowStart;
    private int pending = -1, windLeft, windowCount;
    private float bombDamage;
    /** 4.90.0 the farewell: the tick he leaves at (0 = not leaving), the blow that beat him (for the credit) and whether the chat line is held back while the framework finishes the fight. */
    private long farewellAt;
    /** 4.98.0: the tick of his next free punch. */
    private long nextPunchAt;
    private boolean farewellDone, hushSay;
    /** 4.96.0: his bar just ran out and he is powering up into the next form; he cannot be hurt and the bar is refilled when the form takes hold (saved, so a reload cannot leave him at 1 health). */
    private boolean barBreak;
    private DamageSource farewellSource;
    /** The move he was casting at the last tick (his call-out is said when a new one starts) and the line state of the voice (docs/boss_redesign_goku_sinbad.md). */
    private String seenCast = "";
    private boolean lowSaid;
    private Vec3 bombSpot;
    /** Goku Omega (docs/goku_omega.md): the level, the hacks and the experience of the fight. Every call into it is guarded by {@code GokuBossConfig.omega()}. */
    private final GokuOmega omega = new GokuOmega(this);

    public GokuBoss(EntityType<? extends GokuBoss> type, Level level) {
        super(type, level);
        this.xpReward = 5000;
        if (!level.isClientSide) LIVE.add(this);
    }

    /** His base attributes (the settings and the players scale them afterwards): 30,000 health, 40 melee, 20 armour. */
    public static AttributeSupplier.Builder attributes() {
        return ZogratisBoss.bossAttributes(CHARACTER.health(), CHARACTER.attack(), CHARACTER.speed(), CHARACTER.armor(), 12.0);
    }

    /** How many of him stand in loaded chunks (server side). */
    public static int liveCount() {
        prune();
        return LIVE.size();
    }

    /** Drops the removed ones and the ones that were made but never put into the world (a failed summoning); at most a handful of entries, one level lookup for each that has not ticked yet. */
    private static void prune() {
        LIVE.removeIf(b -> b.isRemoved() || (b.tickCount == 0 && b.level() instanceof ServerLevel s && s.getEntity(b.getId()) != b));
    }

    /** The live bosses (a copy; for the command and the cleanup events). */
    public static List<GokuBoss> live() {
        prune();
        return List.copyOf(LIVE);
    }

    /** Forgets everything (the server is stopping). */
    public static void clearLive() { LIVE.clear(); }

    @Override public ArcCharacter character() { return CHARACTER; }

    @Override
    protected List<Move> moves() {
        if (book == null) book = GokuMoves.build();
        return book;
    }

    // ================================================================ synced state
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(FORM_IDX, 0);
    }

    /** The step of the {@link GokuLadder} he wears (0 = Base). Synced, so the client picks his skin from it. */
    public int formIdx() { return GokuLadder.clampAny(entityData.get(FORM_IDX)); }

    // ---------------------------------------------------------------- CC Goku: the order of play
    /** -1 = not decided yet, 0 = the old eleven forms, 1 = CC Goku's fourteen (decided from {@code ccGoku} when he first needs it and again when he is loaded). */
    private int ccState = -1;

    /** Is he CC Goku (the setting {@code ccGoku} when he was made or loaded)? */
    public boolean cc() {
        if (ccState < 0) ccState = GokuBossConfig.ccGoku() ? 1 : 0;
        return ccState == 1;
    }

    /** His place in the order of play: the index itself in the old ladder, the place in CC Goku's order of fourteen. */
    int rank() { return cc() ? GokuLadder.rankOf(formIdx()) : formIdx(); }

    /** The place of his top form: Mastered with Omega on, True Ultra Instinct with it off. */
    int topRank() { return cc() ? (omega.on() ? GokuLadder.ccLastRank() : GokuLadder.ccClassicTop()) : omega.ladderTop(); }

    /** The index of the form after {@code idx} in his order of play (the next index in the old ladder). */
    int nextIdx(int idx) { return cc() ? GokuLadder.idxAtRank(GokuLadder.rankOf(idx) + 1) : idx + 1; }

    /** The places of the first move gates: the Kaio-ken attack up to, the Spirit Bomb from, the Ultra Instinct dodge from (CC: the pack's table; old: the old indices). */
    private int kaioUpTo() { return cc() ? GokuLadder.rankOf(3) : KAIO_UP_TO; }

    private int bombFrom() { return cc() ? GokuLadder.rankOf(3) : BOMB_FROM; }

    private int dodgeFrom() { return cc() ? GokuLadder.rankOf(7) : DODGE_FROM; }

    /** The form's plain name ("Super Saiyan Blue Kaioken"). */
    public static String formName(int idx) {
        String id = GokuLadder.stepAny(idx).id();
        StringBuilder sb = new StringBuilder();
        for (String w : id.split("_")) {
            if (w.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        }
        return sb.toString();
    }

    public boolean kaioActive() { return kaioUntil > tickCount; }

    public boolean windingUp() { return windLeft > 0; }

    public GokuBossMath.Reading reading() { return reading; }

    public int countedPlayers() { return players; }

    public double healthFactor() { return healthFactor; }

    public double damageFactorValue() { return damageFactor; }

    public long fightTicks() { return fightTicks; }

    // ================================================================ framework settings: no Gates, no refill, the forms replace them
    @Override protected int openingPower() { return PowerCurve.FULL; }

    @Override protected int gatesForm() { return FORM_BASE; }

    @Override protected boolean refillOnGates() { return false; }

    @Override public String barTitle() { return bossName() + (omega.on() ? " Lv." + omega.level() : "") + " - " + formName(formIdx()); }

    /** He brawls up close. */
    @Override protected double preferredRange(double suggested) { return Math.min(suggested, 6.0); }

    /** The framework multiplies by its power tuning (x1.6 at 100%): divide it out so the damage is exactly base x form x scaling. */
    @Override
    protected float damageScale() { return (float) (damageFactor / Math.max(0.1, tuning().damageMultiplier())); }

    /** The base of his blows: his melee attribute (form and Kaio-ken modifiers included). */
    public float base() { return (float) getAttributeValue(Attributes.ATTACK_DAMAGE); }

    // ================================================================ the tick
    @Override
    protected void bossTick() {
        super.bossTick();
        if (level().isClientSide) return;
        LIVE.add(this);
        if (!(level() instanceof ServerLevel sl) || isDeadOrDying()) return;
        if (tickCount >= nextScan) scan(sl);
        if (!modsApplied) applyForm(formIdx());
        unstick();
        if (fightActive()) {
            fightTicks++;
            inForm++;
            if (windLeft > 0) tickWindup(sl);
            else stepForm(sl);
        }
        if (kaioUntil != 0 && tickCount >= kaioUntil) endKaio();
        if (farewellAt != 0L && tickCount >= farewellAt) finishFarewell(sl);
        punchTick(sl);
        if (cc()) CcGokuMoves.tick(this, sl);
        omega.tick(sl);
        if (tickCount % 4 == 0) fx(sl);
        if (tickCount % 10 == 0) purgeForeign(sl);
        if (bombDamage > 0f && !isBombCast(castId())) bombDamage = 0f;
        voiceTick();
    }

    /**
     * 4.98.0: he fights with his fists too. Between two moves (nothing cast, no power-up, not leaving) he runs at the target and, within reach, punches once every {@code punchGapTicks}: alternate hands, a
     * shove, a spark. Bounded: one blow per gap per Goku (at most the Goku cap stand at once), one path request per 10 ticks, no entity made.
     */
    private void punchTick(ServerLevel sl) {
        if (!GokuBossConfig.punches() || !fightActive() || windLeft > 0 || barBreak || farewellAt != 0L || castingMoveOrNull() != null) return;
        LivingEntity t = getTarget();
        if (t == null || !t.isAlive() || isFamily(t)) return;
        double d = distanceTo(t);
        if (d > 3.0) {
            if (d < 40.0 && tickCount % 10 == 0) getNavigation().moveTo(t, 1.5);
            return;
        }
        if (tickCount < nextPunchAt) return;
        nextPunchAt = tickCount + GokuBossConfig.punchGap();
        getLookControl().setLookAt(t, 60f, 60f);
        swing((tickCount / GokuBossConfig.punchGap()) % 2 == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
        Vec3 fist = position().add(0, getBbHeight() * 0.7, 0);
        if (strike(t, base() * 0.7f, false)) {
            GokuFx.trail(sl, fist, t.position().add(0, t.getBbHeight() * 0.6, 0), GokuLadder.rgb(formIdx()));
            GokuFx.kiStrike(sl, fist, t.position().add(0, t.getBbHeight() * 0.6, 0), GokuLadder.rgb(formIdx()));
            Vec3 away = t.position().subtract(position()).multiply(1, 0, 1);
            if (away.lengthSqr() > 1e-4) t.knockback(0.7, -away.x, -away.z);
            GokuFx.burst(sl, t.position().add(0, t.getBbHeight() * 0.6, 0), GokuLadder.rgb(formIdx()), 5);
            sl.playSound(null, t.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1.4f, 0.7f);
        }
    }

    /** His own voice (BossSpeech): the call-out of a move when it starts, the low-health line once per fight, and the death of a player once a second. */
    private void voiceTick() {
        if (!fightActive()) { seenCast = ""; return; }
        String c = castId();
        if (!c.equals(seenCast)) {
            seenCast = c;
            if (!c.isEmpty()) BossSpeech.callout(this, BossLines.GOKU, c);
        }
        if (tickCount % 20 == 0) {
            BossSpeech.watchDeaths(this, BossLines.GOKU);
            if (tickCount % 400 == 0 && c.isEmpty()) BossSpeech.say(this, BossLines.GOKU, "taunt");
            if (!lowSaid && getHealth() < getMaxHealth() * 0.15f) {
                lowSaid = true;
                BossSpeech.say(this, BossLines.GOKU, "low_hp");
            }
        }
    }

    @Override
    protected String openingLine() { return BossSpeech.text(this, BossLines.GOKU, "intro", super.openingLine()); }

    @Override
    protected String deathLine() { return BossSpeech.text(this, BossLines.GOKU, "defeat", super.deathLine()); }

    private static String formGroup(int idx) {
        return switch (GokuLadder.stepAny(idx).id()) {
            case "super_saiyan" -> "form_ssj";
            case "super_saiyan_2" -> "form_ssj2";
            case "super_saiyan_3" -> "form_ssj3";
            case "super_saiyan_god" -> "form_god";
            case "super_saiyan_blue" -> "form_blue";
            case "super_saiyan_blue_kaioken" -> "form_kaioken";
            case "ultra_instinct_sign" -> "form_ui_sign";
            case "perfected_ultra_instinct" -> "form_mui";
            case "true_ultra_instinct" -> "form_tui";
            default -> "";
        };
    }

    private String castId() {
        Move m = castingMoveOrNull();
        return m == null ? "" : m.id();
    }

    /** Asks for a new reading at the next tick (a player left, died or changed dimension). */
    public void rescanSoon() { nextScan = 0L; }

    @Override
    protected int chooseMove(List<Move> bk, MoveScheduler.Situation s, long t) {
        if (windLeft > 0 || staggerUntil > tickCount) return -1;
        List<Move> pool = movePool(bk);
        int j = super.chooseMove(pool, s, t);
        if (j < 0) return -1;
        Move chosen = pool.get(j);
        int i = pool == bk ? j : bk.indexOf(chosen);
        if (i < 0) return -1;
        String id = chosen.id();
        if (cc() && !CcGokuMoveTable.longAllowed(id, tickCount, lastLongAt)) return -1;     // at most one long move (30 s wait or more) every 12 s; tried again at the next decision
        if (CcGokuMoves.HAKAI.equals(id) && (CcGokuMoves.hakaiTarget(this) == null)) return -1;                                  // nothing summoned to send home
        if (CcGokuMoves.FINAL_BOMB.equals(id) && (finalBombUsed || getHealth() >= getMaxHealth() * 0.10f)) return -1;             // once a fight, below 10 % health
        int f = rank();
        if (GokuMoves.KAIO.equals(id) && (f > kaioUpTo() || kaioActive())) return -1;      // tried again at the next decision
        if (GokuMoves.BOMB.equals(id) && f < bombFrom()) return -1;
        if (cc()) {
            CcGokuMoveTable.Row row = CcGokuMoveTable.row(id);
            if (row != null && row.isLong()) lastLongAt = tickCount;
            if (CcGokuMoves.FINAL_BOMB.equals(id)) finalBombUsed = true;
            if (CcGokuMoves.HAKAI.equals(id)) hakaiBroken = false;
        }
        return i;
    }

    /** The moves he may choose from now: the old book without CC's new moves in the old mode; in CC mode the moves the table allows in his form (the new ones only with {@code ccNewMoves}). Rebuilt only when the place or the setting changes. */
    private List<Move> movePool(List<Move> bk) {
        boolean cc = cc(), nw = GokuBossConfig.ccNewMoves();
        int key = cc ? rank() * 2 + (nw ? 1 : 0) : -1;
        if (key != ccPoolKey || ccPool == null) {
            ccPoolKey = key;
            List<Move> out = new java.util.ArrayList<>(bk.size());
            for (Move m : bk) {
                CcGokuMoveTable.Row r = CcGokuMoveTable.row(m.id());
                boolean isNew = r != null && r.isNew();
                if (!cc) { if (!isNew) out.add(m); }
                else if (CcGokuMoveTable.allowedAt(m.id(), rank()) && (!isNew || nw)) out.add(m);
            }
            ccPool = out;
        }
        return ccPool;
    }

    @Override
    protected void onFightStart() {
        super.onFightStart();
        fightTicks = 0;
        inForm = 0;
        scanned = false;
        nextScan = 0L;
        lowSaid = false;
        seenCast = "";
        omega.fightStart();
        finalBombUsed = false;
        hakaiBroken = false;
        lastLongAt = -100000L;
    }

    @Override
    protected void onFightEnd(boolean won) {
        super.onFightEnd(won);
        omega.fightEnd(won);
        if (!won && BossSpeech.anyFighterDown(this)) BossSpeech.say(this, BossLines.GOKU, "victory");
        BossSpeech.forget(getUUID());
        windLeft = 0;
        pending = -1;
        endKaio();
        if (won) {
            clearMods();
        } else {
            entityData.set(FORM_IDX, 0);                         // an abandoned fight: back to Base at full health, the next fight is read fresh
            fightTicks = 0;
            inForm = 0;
            scanned = false;
            applyForm(0);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        LIVE.remove(this);
        BossSpeech.forget(getUUID());
        omega.clear();
        if (!level().isClientSide) clearMods();
        super.remove(reason);
    }

    // ================================================================ the scaling read
    /** One box query of the players near him, one EP read each (at most {@link #SCAN_MAX} counted). */
    private void scan(ServerLevel sl) {
        nextScan = tickCount + GokuBossMath.RESCAN_TICKS;
        boolean useEp = GokuBossConfig.epScaling();
        double topEp = 0.0, topBp = 0.0, share = GokuBossConfig.epPlayerShare();
        double topPlayerEp = 0.0;
        boolean smart = GokuBossConfig.maxFormSkip() > 0;
        int n = 0;
        for (Player p : sl.getEntitiesOfClass(Player.class, getBoundingBox().inflate(SCAN_RADIUS), pl -> pl.isAlive() && !pl.isCreative() && !pl.isSpectator())) {
            if (n >= SCAN_MAX) break;
            n++;
            double pe = useEp || share > 0.0 || smart ? TensuraBridge.maxEp(p) : 0.0;
            if (useEp) topEp = Math.max(topEp, pe);
            topPlayerEp = Math.max(topPlayerEp, pe);
            SaiyanState s = SaiyanStore.peek(p);
            if (s != null && s.saiyan) topBp = Math.max(topBp, s.battlePower);
        }
        GokuBossMath.Params params = GokuBossConfig.params();
        GokuBossMath.Reading r = omega.boost(GokuBossMath.resolve(useEp, topEp, topBp, params.preset()));
        boolean first = !scanned;
        if (!dimRead) {                                          // 4.102.0: smart spawn, the players of his dimension are read once
            dimRead = true;
            double[] d = com.newuniverse.nusmp.boss.rules.BossEpScale.readPlayers(sl);
            dimEp = d[0];
            dimPlayers = (int) d[1];
        }
        if (first || !fightActive()) {                          // before a fight he may follow the party both ways; in a fight he only ever grows
            reading = r;
            players = Math.max(1, n);
        } else {
            if (r.ep() > reading.ep()) reading = r;
            players = Math.max(players, Math.max(1, n));
        }
        scanned = true;
        if (GokuBossConfig.ccGoku()) {                           // CC Goku: his Base EP follows the strongest player near him; before a fight both ways, in a fight only up
            if (adminEp >= 0.0) { playerEp = adminEp; ccHeld = 0.0; }
            else if (first || !fightActive() || topPlayerEp > playerEp) playerEp = topPlayerEp;
            applyScaling(params);
            if (modsApplied) applyEp(formIdx());                  // one cheap compare per scan; the Tensura write only happens when the number changed
            return;
        }
        applyScaling(params);
        if (first || ((share > 0.0 || smart) && (!fightActive() || topPlayerEp > playerEp))) {   // before a fight he follows the party; in a fight he only grows
            playerEp = topPlayerEp;
            if (modsApplied && (share > 0.0 || first)) applyEp(formIdx());                                  // one write per scan (every few seconds), never per tick
        }
    }

    private void applyScaling(GokuBossMath.Params params) {
        boolean up = GokuBossConfig.powerUp();           // 4.107.0: the power-up multipliers, after the preset / EP / player scaling and still under the factor caps
        boolean cc = GokuBossConfig.ccGoku();               // CC Goku: the curve of his BASE EP, which never stops growing (the form is already in his damage per form)
        double curve = cc ? CcGokuRules.curve(ccBase()) : GokuBossMath.epCurve(reading.ep(), params.epCap());
        double hf = omega.health(GokuBossMath.healthFactorAt(curve, players, params)), df = omega.damage(GokuBossMath.damageFactorAt(curve, players, params));
        double ccDamage = -1.0;
        if (cc) {                                                // the 100 times (docs/owner/goku_pack): a target health he is worth, a toughness that divides every hit, a target attack
            var rivals = GokuOmega.rivals();
            double ep = ccBase(), str = GokuBossConfig.ccStrength();
            double pf = GokuBossMath.playerFactor(GokuBossMath.countedPlayers(players, params.playerCap()), params.perPlayerBonus());
            double pfd = 1.0 + GokuBossMath.DAMAGE_PLAYER_SHARE * (pf - 1.0);
            int bars = GokuBossConfig.formBars() ? topRank() + 1 : 1;
            double th = CcGokuRules.targetHealth(ep, CcGokuRules.RIVAL_HEALTH, GokuOmegaMath.rivalEhpCeiling(rivals), str) * params.preset().health() * params.healthMultiplier() * pf;
            double ts = CcGokuRules.targetHealth(ep, CcGokuRules.RIVAL_SPIRIT, 0.0, str) * params.preset().health() * params.healthMultiplier() * pf;
            ccToughness = CcGokuRules.toughness(th, getMaxHealth(), bars);
            ccSpiritToughness = CcGokuRules.toughness(ts, spiritMax(), bars);
            ccDamage = CcGokuRules.targetAttack(ep, 0, 1.0, GokuOmegaMath.rivalDpsCeiling(rivals), str) * params.preset().damage() * params.damageMultiplier() * pfd / Math.max(1.0, CHARACTER.attack());
        }
        if (cc && !omega.on()) { hf = Math.max(hf, omega.floorHealth()); df = Math.max(df, omega.floorDamage()); }   // the strongest boss of the mod: the floors already hold the 1.25 margin over every other boss at its largest multiplier (with Omega on, Omega's own floors do this)
        healthFactor = GokuBossMath.powered(hf, GokuBossConfig.powerHealth(), up, GokuBossMath.MAX_HEALTH_FACTOR * 2.0)
                * GokuBossMath.barFactor(GokuBossConfig.formBars(), GokuBossConfig.formBarShare() * (cc ? CcGokuRules.BAR_SHARE : 1.0));          // CC: 14 bars instead of 11, so each is 11/14 of the old share
        damageFactor = ccDamage >= 0.0 ? ccDamage : GokuBossMath.powered(df, GokuBossConfig.powerDamage(), up, GokuBossMath.MAX_DAMAGE_FACTOR * 2.0);     // CC: the target attack, no limit; the form's damage stays in the attribute modifier
        pace = GokuBossMath.paceFactor(reading, params);
        AttributeInstance max = getAttribute(Attributes.MAX_HEALTH);
        if (max == null) return;
        double want = healthFactor - 1.0;
        AttributeModifier have = max.getModifier(HEALTH_ID);
        if (have != null && Math.abs(have.amount() - want) < 1.0e-6) return;
        float before = getMaxHealth(), hp = getHealth();
        max.addOrReplacePermanentModifier(new AttributeModifier(HEALTH_ID, want, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        float to = GokuBossMath.keepShare(hp, before, getMaxHealth());
        dpsBudget().bypass(() -> BossHealGuard.allow(() -> setHealth(to)));      // a change of the maximum is not damage and not a second wind
    }

    // ================================================================ the forms
    private void unstick() {
        if (barBreak && windLeft <= 0 && pending < 0) refillBar();
    }

    private void stepForm(ServerLevel sl) {
        if (barBreak && windLeft <= 0 && pending < 0) refillBar();                 // loaded in the middle of a change: finish it
        double hp = GokuBossConfig.formBars() ? 1.0 : getHealth() / Math.max(1f, getMaxHealth());       // with form bars only the form's own bar ends a form (and the enrage clock)
        long enrage = GokuBossMath.enrageTicks(GokuBossConfig.enrageMinutes(), pace);
        int next = cc() ? GokuLadder.idxAtRank(GokuLadder.ccNext(rank(), hp, fightTicks, enrage, inForm, topRank()))
                : GokuLadder.next(formIdx(), hp, fightTicks, enrage, inForm, omega.ladderTop());
        if (next != formIdx()) beginChange(sl, smartTarget(next));
    }

    private void beginChange(ServerLevel sl, int to) {
        pending = to;
        windLeft = GokuLadder.WINDUP;
        interruptCast();
        getNavigation().stop();
        if (formGroup(to).isEmpty()) say(GokuLadder.stepAny(to).line());
        else BossSpeech.say(this, BossLines.GOKU, formGroup(to));
        sl.playSound(null, blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 3f, 1.4f);
    }

    private void tickWindup(ServerLevel sl) {
        windLeft--;
        getNavigation().stop();
        int rgb = GokuLadder.rgb(pending);
        if (windLeft % 20 == 0 || windLeft == GokuLadder.WINDUP - 1 || windLeft == GokuLadder.WINDUP / 2) GokuFx.auraSolid(sl, this, pending, kaioActive());
        Vec3 mid = position().add(0, getBbHeight() * 0.5, 0);
        if (windLeft % 4 == 0) GokuFx.gather(sl, mid, 1.6, rgb, 8);
        if (windLeft % 2 == 0) GokuFx.helix(sl, position(), getBbHeight() + 0.6, 1.1, rgb, windLeft);
        if (windLeft % 10 == 0) GokuFx.ring(sl, position(), 2.0 + (GokuLadder.WINDUP - windLeft) * 0.1, rgb, 14);
        if (windLeft == GokuLadder.WINDUP / 2) {
            entityData.set(FORM_IDX, pending);                  // the skin changes in the middle of the power-up
            GokuFx.burst(sl, mid, rgb, 16);
            GokuFx.shockwave(sl, position(), rgb, 3.0);
            GokuFx.kiShock(sl, position(), rgb, 3f);
            sl.playSound(null, blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 2.5f, 1.3f);
        }
        if (windLeft <= 0) {
            applyForm(pending);
            if (cc()) CcGokuMoves.fire(this, "goku.cc.form", GokuLadder.stepAny(pending).id());          // the advancements of the Dragon Ball tab
            inForm = 0;
            pending = -1;
            GokuFx.burst(sl, mid, rgb, 20);
            GokuFx.ring(sl, position(), 6.0, rgb, 20);
            GokuFx.shockwave(sl, position(), rgb, 6.0);
            GokuFx.kiShock(sl, position(), rgb, 6f);
            sl.playSound(null, blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3f, 0.7f);
            for (LivingEntity f : foes(6.0)) {                  // the shock of the power-up shoves, never hurts
                Vec3 away = f.position().subtract(position()).multiply(1, 0, 1);
                if (away.lengthSqr() > 1e-4) f.knockback(0.7, -away.x, -away.z);
            }
            omega.onFormChanged();
            if (barBreak) refillBar();
        }
    }

    /** 4.96.0: the next form comes back with a full bar. Not a heal in the boss rules' sense: the one scripted refill, like the gates. */
    private void refillBar() {
        barBreak = false;
        dpsBudget().bypass(() -> BossHealGuard.allow(() -> setHealth(getMaxHealth())));
        if (level() instanceof ServerLevel sl) {
            GokuFx.ring(sl, position(), 3.0, GokuLadder.rgb(formIdx()), 16);
            sl.playSound(null, blockPosition(), SoundEvents.TOTEM_USE, SoundSource.HOSTILE, 1.6f, 1.5f);
        }
    }

    /** 4.96.0: the bar of this form is empty: he stays at 1 health, powers up into the next form and comes back full. False when this was his last form (the farewell or death runs). */
    private boolean breakBar() {
        if (!GokuBossConfig.formBars() || farewellDone || farewellAt != 0L || barBreak || windLeft > 0 || pending >= 0) return false;
        if (rank() >= topRank() || !(level() instanceof ServerLevel sl)) return false;
        barBreak = true;
        float floor = GokuLadder.floorHp(getMaxHealth(), GokuBossConfig.formFloor());
        dpsBudget().bypass(() -> BossHealGuard.allow(() -> setHealth(floor)));
        beginChange(sl, smartTarget(nextIdx(formIdx())));
        return true;
    }

    /** 4.102.0: the form he really changes into: {@code plain} (the next one), or further up when the strongest player is far above his own EP. Never above the top, never down. */
    private int smartTarget(int plain) {
        int cur = formIdx();
        if (plain != nextIdx(cur) || playerEp <= 0.0) return plain;               // only a one-step change is made smarter
        if (cc()) return GokuLadder.idxAtRank(Math.max(GokuLadder.rankOf(plain), GokuLadder.ccTarget(rank(), topRank(), playerEp, ccTrueEp(cur), GokuBossConfig.maxFormSkip())));
        int top = omega.ladderTop();
        int lastIdx = GokuBossConfig.omega() ? GokuLadder.last() : GokuLadder.CLASSIC_LAST;
        double mine = GokuBossConfig.epTame()
                ? GokuEp.tamed(cur, lastIdx, GokuBossConfig.epStart(), GokuBossConfig.epEnd(), spawnBase(), GokuBossConfig.epCeiling(), GokuBossConfig.epMaxClimb())
                : GokuEp.ep(cur, lastIdx, GokuBossConfig.epStart(), GokuBossConfig.epEnd());
        return Math.max(plain, GokuLadder.target(cur, top, playerEp, mine, GokuBossConfig.maxFormSkip()));
    }

    /** CC Goku: his Base EP: the larger of ccBaseEp and ccPlayerMultiplier x the strongest player within {@link #SCAN_RADIUS} (read at the start and at every scan); in a fight it only goes up, out of a fight it is forgotten. */
    private double ccBase() {
        double strongest = GokuBossConfig.epScaling() ? playerEp : 0.0;
        double b = CcGokuRules.baseEp(strongest, GokuBossConfig.ccBaseEp(), GokuBossConfig.ccPlayerMultiplier());
        if (!fightActive()) { ccHeld = 0.0; return b; }
        ccHeld = CcGokuRules.held(ccHeld, b);
        return ccHeld;
    }

    /** CC Goku: his true EP in ladder step {@code idx} (the ladder step is turned into the CC form of the same id). */
    private double ccTrueEp(int idx) {
        return CcGokuRules.trueEp(ccBase(), CcGokuRules.indexOfId(GokuLadder.stepAny(idx).id()), GokuEpCap.tensuraCap(), GokuBossConfig.ccCapMargin());
    }

    /** CC Goku: his true EP in his current form (0 before his first scan or with ccGoku off). For the admin command, the tests and the other bosses' rule. */
    public double trueEp() { return trueEp; }

    /** 4.102.0 smart spawn: his Base EP from the players (heaviest share of all bosses), never below his own start. */
    private double spawnBase() {
        double top = Math.max(dimEp, playerEp);
        if (!com.newuniverse.nusmp.boss.rules.BossRulesConfig.epFromPlayers()) return GokuBossConfig.epStart();
        return com.newuniverse.nusmp.boss.rules.BossEpScale.base(GokuBossConfig.epStart(), top, Math.max(Math.max(1, dimPlayers), players),
                com.newuniverse.nusmp.boss.rules.BossEpScale.GOKU, com.newuniverse.nusmp.boss.rules.BossRulesConfig.epStrictness(), com.newuniverse.nusmp.boss.rules.BossRulesConfig.epPerPlayer());
    }

    /** 4.102.0: a hit that would take the bar of this form below the floor stops AT the floor (he cannot go lower) and starts the change. Server thread only, only with form bars. */
    private void holdAtFloor() {
        if (!GokuBossConfig.formBars() || barBreak || windLeft > 0 || pending >= 0 || farewellAt != 0L || farewellDone) return;
        if (rank() >= topRank() || getHealth() > GokuLadder.floorHp(getMaxHealth(), GokuBossConfig.formFloor())) return;
        breakBar();
    }

    /** Puts the form's damage, speed and armour on him as transient modifiers (replacing the last form's). */
    private void applyForm(int idx) {
        double strength = GokuBossConfig.preset().formStrength();
        setModifier(Attributes.ATTACK_DAMAGE, DMG_ID, (cc() ? GokuLadder.ccDamageMul(idx, strength) : GokuLadder.damageMul(idx, strength)) - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        setModifier(Attributes.MOVEMENT_SPEED, SPD_ID, GokuLadder.speedMul(idx, strength) - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        setModifier(Attributes.ARMOR, DEF_ID, (cc() ? GokuLadder.ccDefense(idx) : GokuLadder.defense(idx)) * 10.0, AttributeModifier.Operation.ADD_VALUE);
        applyEp(idx);
        modsApplied = true;
    }

    /** 4.102.0: his own Tensura Existence Points follow the form (once per form change, never per tick; see {@link GokuEp}). A creature without Tensura data is left alone. */
    private void applyEp(int idx) {
        if (!GokuBossConfig.epLadder() || level().isClientSide) return;
        if (GokuBossConfig.ccGoku()) {
            double t = ccTrueEp(idx);
            trueEp = t;
            double v = CcGokuRules.written(t, GokuEpCap.tensuraCap());          // Tensura clamps to its own cap: it gets the cap, the mod keeps the true number
            if (v == lastEpWritten) return;
            lastEpWritten = v;
            try {
                io.github.manasmods.tensura.util.EnergyHelper.setBaseMaxEP(this, v);
            } catch (RuntimeException | LinkageError noTensuraData) { /* no Tensura data on this creature */ }
            return;
        }
        int top = GokuBossConfig.omega() ? GokuLadder.last() : GokuLadder.CLASSIC_LAST;
        double v = GokuBossConfig.epTame()
                ? GokuEp.withPlayersCapped(GokuEp.tamed(idx, top, GokuBossConfig.epStart(), GokuBossConfig.epEnd(), spawnBase(), GokuBossConfig.epCeiling(), GokuBossConfig.epMaxClimb()),
                        playerEp, GokuBossConfig.epPlayerShare(), GokuBossConfig.epCeiling())
                : GokuEp.withPlayers(GokuEp.lifted(idx, top, GokuBossConfig.epStart(), GokuBossConfig.epEnd(), spawnBase()), playerEp, GokuBossConfig.epPlayerShare());
        if (v == lastEpWritten) return;                                           // the scan runs every 5 s: write only when the number changed
        lastEpWritten = v;
        try {
            io.github.manasmods.tensura.util.EnergyHelper.setBaseMaxEP(this, v);
        } catch (RuntimeException | LinkageError noTensuraData) { /* no Tensura data on this creature: the ladder is simply not shown */ }
    }

    private void setModifier(Holder<Attribute> attr, ResourceLocation modId, double amount, AttributeModifier.Operation op) {
        AttributeInstance a = getAttribute(attr);
        if (a == null) return;
        if (Math.abs(amount) < 1.0e-9) a.removeModifier(modId);
        else a.addOrUpdateTransientModifier(new AttributeModifier(modId, amount, op));
    }

    private void removeModifiers(Holder<Attribute> attr) {
        AttributeInstance a = getAttribute(attr);
        if (a == null) return;
        a.removeModifier(DMG_ID);
        a.removeModifier(SPD_ID);
        a.removeModifier(DEF_ID);
        a.removeModifier(KAIO_DMG_ID);
        a.removeModifier(KAIO_SPD_ID);
    }

    /** Takes every transient modifier off (death, removal, a lost fight). */
    private void clearMods() {
        CcGokuMoves.clear(this);
        removeModifiers(Attributes.ATTACK_DAMAGE);
        removeModifiers(Attributes.MOVEMENT_SPEED);
        removeModifiers(Attributes.ARMOR);
        kaioUntil = 0L;
        modsApplied = false;
    }

    // ================================================================ Kaio-ken burst
    /** A few seconds of Kaio-ken: x2 stage damage and the chart's speed, and he takes 10% more while it lasts (the strain). */
    void startKaio(int ticks) {
        kaioUntil = tickCount + Math.max(20, Math.min(200, ticks));
        setModifier(Attributes.ATTACK_DAMAGE, KAIO_DMG_ID, SaiyanForms.kaioDamageMul(2) - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        setModifier(Attributes.MOVEMENT_SPEED, KAIO_SPD_ID, SaiyanForms.KAIOKEN.speed(), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        BossSpeech.say(this, BossLines.GOKU, "kaioken_burst");           // said at the start of the cast; this one only speaks when he was not casting it
        if (level() instanceof ServerLevel sl) {
            GokuFx.burst(sl, position().add(0, getBbHeight() * 0.5, 0), 0xE03020, 14);
            if (GokuFx.solid()) GokuFx.kiShock(sl, position(), 0xFF4060, 3f);
            GokuFx.auraSolid(sl, this, formIdx(), true);
            sl.playSound(null, blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 2f, 1.6f);
        }
    }

    private void endKaio() {
        kaioUntil = 0L;
        AttributeInstance d = getAttribute(Attributes.ATTACK_DAMAGE), s = getAttribute(Attributes.MOVEMENT_SPEED);
        if (d != null) d.removeModifier(KAIO_DMG_ID);
        if (s != null) s.removeModifier(KAIO_SPD_ID);
    }

    // ================================================================ the aura
    private void fx(ServerLevel sl) {
        int idx = formIdx(), rk = rank();
        boolean kaio = kaioActive();
        if (idx == 0 && !kaio) return;
        if (tickCount % 20 == 0 && pending < 0) GokuFx.auraSolid(sl, this, idx, kaio);
        GokuFx.aura(sl, this, kaio && rk <= kaioUpTo() ? 0xE03020 : GokuLadder.rgb(idx), GokuLadder.electric(idx) || kaio);
        if (rk >= dodgeFrom() && tickCount % 20 == 0 && tickCount >= dodgeReadyAt) GokuFx.shimmer(sl, this, 4);   // the dodge is ready: the players can see it
        if (GokuLadder.MASTERED.equals(GokuLadder.stepAny(idx).id()) && tickCount % 20 == 0) GokuFx.ring(sl, position(), 1.6, GokuLadder.rgb(idx), 10);   // Mastered Ultra Instinct: a silver halo on the ground
    }

    // ================================================================ his attacks
    /** Hits one target with a blow of {@code mul} x his base, with the pvp hit cap of the setting. Returns whether it landed. */
    @Override
    public boolean strike(LivingEntity victim, float baseDamage, boolean magic) { return strike(victim, baseDamage, magic, 0.0); }

    /** The same blow with the move's own limit: it takes at most {@code moveShare} of a player's maximum health, never more than the share in force (0 = the share in force only). The balance law's cap still comes first. */
    public boolean strike(LivingEntity victim, float baseDamage, boolean magic, double moveShare) {
        if (victim == null || !victim.isAlive() || isFamily(victim)) return false;
        DamageSource src = magic ? damageSources().indirectMagic(this, this) : damageSources().mobAttack(this);
        boolean pn = GokuBossConfig.punches();
        baseDamage = GokuBossMath.punchDamage(baseDamage, pn, magic, GokuBossConfig.punchMul());          // 4.98.0: fists hit far harder
        boolean om = omega.on() && victim instanceof Player;
        float dealt = om ? omega.hit(victim, baseDamage) : bossDamage(victim, baseDamage);       // Omega: no 40% law cap in between, only the Omega cap below
        if (victim instanceof Player || (cc() && victim instanceof net.minecraft.world.entity.OwnableEntity oe && oe.getOwnerUUID() != null)) {     // CC: followers, tamed and summoned creatures of players get the same limit
            double share = GokuBossMath.hitShare(GokuBossConfig.hitShare(), pn, magic, GokuBossConfig.punchShare());
            if (moveShare > 0.0) share = Math.min(share, moveShare);
            if (src.scalesWithDifficulty() && level().getDifficulty() == Difficulty.HARD) share /= 1.5;     // the game multiplies a mob's damage on Hard after the cap: also over a move's own limit
            dealt = GokuBossMath.capHit(dealt, victim.getMaxHealth(), share);
        }
        boolean landed = deliver(victim, src, dealt);
        if (landed) omega.onStrike(victim);
        return landed;
    }

    // ================================================================ 4.103.0: answers to the DxD mod and its like
    private List<String> counterMods = List.of();
    private String counterModsRaw = null;
    private long lastFlare = -1000L;

    private List<String> counterList() {
        String raw = GokuBossConfig.counterMods();
        if (!raw.equals(counterModsRaw)) {
            counterModsRaw = raw;
            counterMods = GokuCounters.parse(raw);
        }
        return counterMods;
    }

    /** Harmful effects of the listed mods (Divine Dividing's Divided, Reduced, Compressed ...) never take hold on him; each one he shrugs off flares his ki. */
    @Override
    public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance effect) {
        if (!level().isClientSide && GokuBossConfig.counterEffects() && effect.getEffect().value().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL) {
            var key = effect.getEffect().unwrapKey();
            if (key.isPresent() && GokuCounters.listed(counterList(), key.get().location().toString())) {
                if (level() instanceof ServerLevel sl) flare(sl);
                return false;
            }
        }
        return super.canBeAffected(effect);
    }

    private static final List<Holder<Attribute>> PURGED = List.of(Attributes.ATTACK_DAMAGE, Attributes.MOVEMENT_SPEED, Attributes.MAX_HEALTH, Attributes.ARMOR, Attributes.ATTACK_SPEED, Attributes.KNOCKBACK_RESISTANCE);

    /** Attribute changes a listed mod put on him directly (a skill that halves attack or speed without an effect) are removed twice a second. Reads six attributes, allocates nothing unless one is found. */
    private void purgeForeign(ServerLevel sl) {
        if (!GokuBossConfig.counterEffects() || counterList().isEmpty()) return;
        boolean found = false;
        for (Holder<Attribute> a : PURGED) {
            AttributeInstance inst = getAttribute(a);
            if (inst == null) continue;
            java.util.ArrayList<ResourceLocation> drop = null;
            for (AttributeModifier m : inst.getModifiers()) {
                if (GokuCounters.listed(counterList(), m.id().toString())) {
                    if (drop == null) drop = new java.util.ArrayList<>(2);
                    drop.add(m.id());
                }
            }
            if (drop != null) {
                for (ResourceLocation id : drop) inst.removeModifier(id);
                found = true;
            }
        }
        if (found) flare(sl);
    }

    /** The answer: a ring of his form's colour and a shove of the players close to him (never a hurt), at most every {@link GokuCounters#FLARE_GAP} ticks. */
    private void flare(ServerLevel sl) {
        if (!GokuBossConfig.counterFlare() || !GokuCounters.mayFlare(tickCount, lastFlare)) return;
        lastFlare = tickCount;
        int rgb = GokuLadder.rgb(formIdx());
        GokuFx.ring(sl, position(), 4.0, rgb, 16);
        sl.playSound(null, blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 1.6f, 1.6f);
        for (LivingEntity f : foes(5.0)) {
            Vec3 away = f.position().subtract(position()).multiply(1, 0, 1);
            if (away.lengthSqr() > 1e-4) f.knockback(0.5, -away.x, -away.z);
        }
    }

    /**
     * 4.103.0: one blow lands as up to three hits in the same tick: the normal one, a TRUE one (his own damage type {@code goku_true}: armour, enchantments, resistance and barriers do not count) and a
     * SPIRITUAL one ({@code goku_spirit}, in Tensura's spiritual tag: passes barriers and dodges). The extra hits reset the target's hit-immunity so they all count; the shares grow with his form and the
     * hit cap already limited the whole blow. Off ({@code splitDamage} false): one plain hit.
     */
    private boolean deliver(LivingEntity victim, DamageSource normal, float dealt) {
        if (!GokuBossConfig.splitDamage() || dealt <= 0f) return victim.hurt(normal, dealt);
        double k = GokuBossMath.splitScale(rank(), topRank());
        boolean guarantee = GokuBossConfig.trueGuarantee();
        float[] p = GokuBossMath.split(dealt, GokuBossConfig.trueShare() * k, GokuBossConfig.spiritShare() * k);
        if (guarantee) p[1] = Math.max(p[1], GokuBossMath.trueAmount(dealt, 0.0, k, victim.getMaxHealth(), GokuBossConfig.trueFloor()));   // 4.107.0: never less than the floor, whatever the EP cut the blow to
        boolean landed = victim.hurt(normal, p[0]);
        if (!landed && !guarantee) return false;                                  // 4.103.0: dodged or blocked, the rest goes with it
        boolean truth = p[1] > 0f && trueHit(victim, p[1], guarantee);
        if (p[2] > 0f && (landed || guarantee)) {
            victim.invulnerableTime = 0;
            victim.hurt(own("goku_spirit"), p[2]);
        }
        return landed || truth;
    }

    /** 4.107.0: delivers the true part. With the guarantee it also measures the health really lost and takes what another mod's rules ate directly (a lethal rest goes through the game's own death route). */
    private boolean trueHit(LivingEntity victim, float amount, boolean guarantee) {
        if (victim instanceof Player pl && (pl.isCreative() || pl.isSpectator())) return false;     // bypassing invulnerability must never reach a creative player
        float before = victim.getHealth() + victim.getAbsorptionAmount();
        victim.invulnerableTime = 0;
        DamageSource src = own("goku_true");
        victim.hurt(src, amount);
        float lost = before - (victim.getHealth() + victim.getAbsorptionAmount());
        if (guarantee && victim.isAlive()) {
            float miss = GokuBossMath.missing(amount, lost);
            if (miss > 0f) {
                if (victim.getHealth() - miss > 0.5f) victim.setHealth(victim.getHealth() - miss);
                else { victim.invulnerableTime = 0; victim.hurt(src, Float.MAX_VALUE); }
                lost = before - (victim.getHealth() + victim.getAbsorptionAmount());
            }
        }
        if (lost > 0f && GokuBossConfig.trueFeedback() && level() instanceof ServerLevel sl) trueFeedback(sl, victim, lost);
        return lost > 0f || !victim.isAlive();
    }

    /** One flash and one action-bar line per victim per second (the map holds at most 16 victims and is cleared of the old ones). */
    private final java.util.Map<java.util.UUID, Long> trueSeen = new java.util.HashMap<>();

    private void trueFeedback(ServerLevel sl, LivingEntity victim, float lost) {
        long now = sl.getGameTime();
        Long last = trueSeen.get(victim.getUUID());
        if (last != null && now - last < 20L) return;
        if (trueSeen.size() >= 16) trueSeen.values().removeIf(t -> now - t > 40L);
        if (trueSeen.size() >= 16) trueSeen.clear();
        trueSeen.put(victim.getUUID(), now);
        GokuFx.trueHit(sl, victim);
        if (victim instanceof net.minecraft.server.level.ServerPlayer sp)
            sp.displayClientMessage(Component.literal("True damage  -" + Math.round(lost * 10f) / 10f).withStyle(net.minecraft.ChatFormatting.AQUA, net.minecraft.ChatFormatting.BOLD), true);
    }

    private DamageSource own(String type) {
        var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("anime_multiverse", type));
        return level().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE).getHolder(key)
                .map(h -> new DamageSource(h, this, this)).orElseGet(() -> damageSources().indirectMagic(this, this));
    }

    /**
     * The Kamehameha: one raycast against the blocks and one foe query; every foe within {@code radius} of the line is hit once (magic, so armour does not stop it). Breaks nothing unless
     * {@code blockDamage} and the griefBlocks rule allow, and then at most nine blocks where it ends. Returns how many foes it hit.
     */
    int fireBeam(LivingEntity target, double reach, double radius, float mul, int rgb) {
        if (!(level() instanceof ServerLevel sl)) return 0;
        Vec3 from = getEyePosition();
        Vec3 aim = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(from);
        if (aim.lengthSqr() < 1e-6) return 0;
        Vec3 to = from.add(aim.normalize().scale(reach));
        BlockHitResult hit = sl.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 end = hit.getType() == HitResult.Type.MISS ? to : hit.getLocation();
        GokuFx.shoot(sl, this, from, end, rgb, (float) radius * 0.5f);
        swing(InteractionHand.MAIN_HAND);
        int hits = 0;
        float dmg = base() * mul;
        for (LivingEntity f : foes(reach + 3.0)) {
            Vec3 c = f.position().add(0, f.getBbHeight() * 0.5, 0);
            if (GokuBossMath.distToSegment(c.x, c.y, c.z, from.x, from.y, from.z, end.x, end.y, end.z) > radius + f.getBbWidth() * 0.5) continue;
            if (strike(f, dmg, true, GokuMoves.limit(this, GokuMoves.BEAM))) {
                hits++;
                Vec3 away = f.position().subtract(position()).multiply(1, 0, 1);
                if (away.lengthSqr() > 1e-4) f.knockback(0.8, -away.x, -away.z);
            }
        }
        if (hit.getType() == HitResult.Type.BLOCK) crater(hit.getBlockPos(), 1);
        GokuFx.burst(sl, end, rgb, 10);
        return hits;
    }

    /** A beam along {@code dir} from his eyes (CC Goku's beams): the same ray and tube as {@link #fireBeam}, a limit of {@code moveShare} per hit and, with {@code seen}, each foe at most once per beam. Returns how many it hit. */
    int beamAlong(Vec3 dir, double reach, double radius, float mul, double moveShare, int rgb, java.util.Set<Integer> seen) {
        if (!(level() instanceof ServerLevel sl) || dir.lengthSqr() < 1e-6) return 0;
        Vec3 from = getEyePosition();
        Vec3 to = from.add(dir.normalize().scale(reach));
        BlockHitResult hit = sl.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 end = hit.getType() == HitResult.Type.MISS ? to : hit.getLocation();
        GokuFx.shoot(sl, this, from, end, rgb, (float) radius * 0.5f);
        swing(InteractionHand.MAIN_HAND);
        int hits = 0;
        float dmg = base() * mul;
        for (LivingEntity f : foes(reach + 3.0)) {
            Vec3 c = f.position().add(0, f.getBbHeight() * 0.5, 0);
            if (GokuBossMath.distToSegment(c.x, c.y, c.z, from.x, from.y, from.z, end.x, end.y, end.z) > radius + f.getBbWidth() * 0.5) continue;
            if (seen != null && !seen.add(f.getId())) continue;
            if (strike(f, dmg, true, moveShare)) {
                hits++;
                Vec3 away = f.position().subtract(position()).multiply(1, 0, 1);
                if (away.lengthSqr() > 1e-4) f.knockback(0.8, -away.x, -away.z);
            }
        }
        GokuFx.burst(sl, end, rgb, 10);
        return hits;
    }

    /** Where the Spirit Bomb will land: the target's spot while more than {@link #BOMB_FREEZE} ticks of the telegraph are left, then that spot is frozen (a call with 0 ticks left just reads it). */
    Vec3 aimBomb(LivingEntity target, int ticksLeft) {
        if (bombSpot == null || ticksLeft > BOMB_FREEZE) bombSpot = target.position();
        return bombSpot;
    }

    /** The Spirit Bomb falls: every foe within {@code radius} of the spot is hit once (magic). Returns how many. */
    int dropBomb(Vec3 at, double radius, float mul, int rgb) {
        if (!(level() instanceof ServerLevel sl)) return 0;
        int hits = 0;
        float dmg = base() * mul;
        for (LivingEntity f : foesAround(at, radius)) {
            if (strike(f, dmg, true, GokuMoves.limit(this, GokuMoves.BOMB))) {
                hits++;
                Vec3 away = f.position().subtract(at).multiply(1, 0, 1);
                if (away.lengthSqr() > 1e-4) f.knockback(1.2, -away.x, -away.z);
            }
        }
        bombSpot = null;
        GokuFx.ring(sl, at, radius, rgb, 24);
        if (GokuFx.solid()) {
            GokuFx.fall(sl, this, position().add(0, getBbHeight() + 2.5, 0), at.add(0, 1, 0), rgb, 3f);
            later(GokuFx.FALL_TICKS - 1, () -> GokuFx.kiShock(sl, at, rgb, (float) radius));
        } else {
            GokuFx.burst(sl, at.add(0, 1, 0), rgb, 24);
            GokuFx.kiShock(sl, at, rgb, (float) radius);
        }
        sl.playSound(null, BlockPos.containing(at), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 4f, 0.5f);
        crater(BlockPos.containing(at), 2);
        return hits;
    }

    /** Breaks the blocks round a point, at most 9 (radius 1) or 25 (radius 2) of them in a flat disc, only when the setting AND the griefBlocks rule allow it (through the boss framework's ledger, put back later). */
    private void crater(BlockPos centre, int r) {
        if (!GokuBossConfig.blockDamage() || !blocksMayChange()) return;
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) tryDestroy(centre.offset(dx, 0, dz));
    }

    /** Teleports behind the target (a blink inside the arena, at most the move's range away) and strikes. False when there is no safe spot. */
    boolean transmit(LivingEntity target) {
        if (!(level() instanceof ServerLevel sl) || distanceTo(target) > 48.0) return false;
        Vec3 look = target.getLookAngle().multiply(1, 0, 1);
        if (look.lengthSqr() < 1e-4) look = new Vec3(1, 0, 0);
        Vec3 dest = groundOrNull(sl, target.position().subtract(look.normalize().scale(2.2)));
        double leash = ARENA_RADIUS - 6.0;
        if (dest == null || dest.distanceToSqr(arenaCenter()) > leash * leash) return false;
        if (!blinkTo(dest)) return false;
        getLookControl().setLookAt(target, 60f, 60f);
        later(6, () -> {
            if (target.isAlive() && distanceTo(target) < 6.0) {
                swing(InteractionHand.MAIN_HAND);
                CcGokuMoveTable.Row row = cc() ? CcGokuMoveTable.row(GokuMoves.TRANSMIT) : null;       // the owner's table; the old mode keeps its old blow
                strike(target, base() * (row == null ? 1.3f : (float) row.hit()), false, row == null ? 0.0 : row.share());
            }
        });
        return true;
    }

    // ================================================================ taking damage: the dodge, the interrupt, the defence
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide) return super.hurt(source, amount);
        if (farewellAt != 0L && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;       // 4.90.0: he is already on his way out
        if (barBreak && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;               // 4.96.0: powering up into the next form
        if (GokuBossConfig.counterEffects()) {                                                           // 4.103.0: the listed mods' damage types hit him at the set factor
            var dk = source.typeHolder().unwrapKey();
            if (dk.isPresent()) amount *= GokuCounters.damageFactor(GokuCounters.listed(counterList(), dk.get().location().toString()), GokuBossConfig.counterDamage());
        }
        if (tryDodge(source, amount)) {
            omega.onDodged(source);
            return false;
        }
        final float before0 = amount;                                          // the blow as it was thrown: the Spirit Bomb break counts this, against his real health
        if (cc()) amount /= (float) (source.is(SPIRITUAL) ? ccSpiritToughness : ccToughness);       // the one place every kind of damage is divided, before the damage budget
        if (omega.on() && omega.onIncoming(source, amount)) return false;
        float before = getHealth();
        boolean landed = super.hurt(source, amount);
        if (landed && isAlive()) holdAtFloor();                                  // 4.102.0: held at 1% (the floor), then the change
        float dealt = before - getHealth();
        if (landed && cc()) CcGokuMoves.onHurt(this, source);
        if (landed && omega.on()) omega.onHurt(source, dealt);
        if (landed && dealt >= getMaxHealth() * 0.06f) BossSpeech.say(this, BossLines.GOKU, "hurt_big");
        if (landed && dealt > 0f && isBombCast(castId())) {
            bombDamage += cc() ? before0 : dealt;
            if (bombDamage >= getMaxHealth() * bombLimit(castId())) interruptBomb();
        }
        if (landed && cc() && CcGokuMoves.HAKAI.equals(castId())) hakaiBroken = true;
        return landed;
    }

    /** A hard enough hit breaks the Spirit Bomb: the cast is dropped, he is dazed for 3 s and the players see it. */
    private static final net.minecraft.tags.TagKey<net.minecraft.world.damagesource.DamageType> SPIRITUAL = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("tensura", "is_spiritual"));

    /** His real spiritual health (Tensura's attribute), at least 1. */
    private double spiritMax() {
        try {
            return Math.max(1.0, getAttributeValue(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_SPIRITUAL_HEALTH));
        } catch (RuntimeException | LinkageError none) {
            return Math.max(1.0, getMaxHealth());
        }
    }

    /** CC admin report: the two divisors. */
    public double toughness() { return ccToughness; }

    public double spiritToughness() { return ccSpiritToughness; }

    private static boolean isBombCast(String id) { return "spirit_bomb".equals(id) || CcGokuMoves.FINAL_BOMB.equals(id); }

    /** The share of his maximum health that breaks a Spirit Bomb charge: the old 2 %; CC Goku: 5 % (the old bomb) and 4 % (Universe 7's), 3 % when nobody is near to help. */
    private float bombLimit(String id) {
        if (!cc()) return BOMB_INTERRUPT;
        int players = 0;
        for (LivingEntity f : foes(48.0)) if (f instanceof Player) players++;
        return players <= 1 ? 0.03f : CcGokuMoves.FINAL_BOMB.equals(id) ? 0.04f : 0.05f;
    }

    /** CC Goku: was he hit while the Hakai's purple ball formed? */
    boolean hitDuringWindup() { return hakaiBroken; }

    /** Sets his health without it counting as damage or healing (the strain of a Kaio-ken move). */
    void setHealthQuiet(float to) { dpsBudget().bypass(() -> BossHealGuard.allow(() -> setHealth(to))); }

    private void interruptBomb() {
        if (cc() && CcGokuMoves.FINAL_BOMB.equals(castId())) CcGokuMoves.fire(this, "goku.cc.bomb_broken", "final");
        bombDamage = 0f;
        interruptCast();
        staggerUntil = tickCount + 60;
        BossSpeech.say(this, BossLines.GOKU, "spirit_bomb_broken");
        if (level() instanceof ServerLevel sl) {
            GokuFx.burst(sl, position().add(0, getBbHeight() * 0.9, 0), 0x8CD8FF, 12);
            sl.playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 2f, 0.4f);
        }
    }

    /**
     * Ultra Instinct: from Sign on, a hit can be avoided by itself. The chance is the chart's, never above {@code uiDodgeCap}; there is a cooldown (at least 2 s) and a limit per window; he
     * cannot dodge while he casts, is exposed after a big move or powers up; /kill and the void are never dodged. A silver flicker shows when the dodge is ready.
     */
    private boolean tryDodge(DamageSource source, float amount) {
        int idx = formIdx();
        if (rank() < dodgeFrom() || windLeft > 0 || !(amount > 0f) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        if (state() == STATE_CASTING || exposed() || staggerUntil > tickCount) return false;
        String stepId = GokuLadder.stepAny(idx).id();
        boolean om = omega.on();
        double formChance, cap = GokuBossConfig.dodgeCap();
        int cool, per, win;
        if (om && GokuLadder.MASTERED.equals(stepId)) {            // Mastered Ultra Instinct: no chart row, near-perfect
            formChance = GokuOmegaMath.MASTERED_CHANCE;
            cool = GokuOmegaMath.MASTERED_COOLDOWN;
            per = Math.min(GokuOmegaMath.MASTERED_PER_WINDOW, GokuBossConfig.masteredDodges());
            win = GokuOmegaMath.MASTERED_WINDOW;
        } else {
            SaiyanForms.Dodge d = SaiyanForms.dodge(stepId, 1.0);
            if (d == null) return false;
            formChance = d.chance();
            cool = om ? Math.max(20, d.cooldown()) : Math.max(40, d.cooldown());
            per = d.perWindow();
            win = d.window();
        }
        if (cc() && (source.is(DamageTypeTags.IS_EXPLOSION) || source.getDirectEntity() == null)) return false;     // CC: area attacks always hit him
        if (tickCount < dodgeReadyAt) return false;
        if (tickCount - windowStart > win) {
            windowStart = tickCount;
            windowCount = 0;
        }
        if (windowCount >= per) return false;
        double chance = om ? GokuOmegaMath.dodgeChance(formChance, cap) : GokuBossMath.dodgeChance(formChance, cap);
        if (getRandom().nextDouble() >= chance) return false;
        windowCount++;
        dodgeReadyAt = tickCount + cool;
        if (level() instanceof ServerLevel sl) {
            GokuFx.shimmer(sl, this, 12);
            GokuFx.kiAfterimage(sl, position(), position().add(getLookAngle().scale(-2.0)), 0xDDEEFF);
            sl.playSound(null, blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.2f, 1.8f);
        }
        if (source.getEntity() instanceof ServerPlayer p) p.displayClientMessage(net.minecraft.network.chat.Component.literal("Goku's body moved on its own."), true);
        BossSpeech.say(this, BossLines.GOKU, "dodge");
        if (cc() && GokuBossConfig.ccNewMoves()) CcGokuMoves.counter(this, source);        // the Ultra Instinct Counter: he dodges and hits back
        return true;
    }

    /** The form's defence: half of its chart share less per hit (the other half is the armour modifier); the Kaio-ken strain makes him take 10% more. */
    @Override
    protected float mitigate(DamageSource source, float amount) {
        float a = super.mitigate(source, amount);
        a *= (float) (1.0 - (cc() ? GokuLadder.ccReduction(formIdx()) : GokuLadder.reduction(formIdx())) * 0.5);
        if (kaioActive()) a *= 1.10f;
        if (omega.on()) a *= omega.resistMul(source);
        float floor = (float) GokuBossConfig.minHitShare();
        return floor > 0f ? Math.max(a, amount * floor) : a;
    }

    // ================================================================ save data
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("GokuForm", formIdx());
        tag.putLong("GokuFight", fightTicks);
        tag.putBoolean("GokuBarBreak", barBreak);
        tag.putBoolean("GokuCc", cc());                         // the mark: his form index is CC Goku's (the old eleven keep their indices, so an old save needs no conversion; see GokuLadder.CC_ORDER)
        if (trueEp > 0.0) tag.putDouble("GokuTrueEp", trueEp);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        ccState = GokuBossConfig.ccGoku() ? 1 : 0;              // an old save (no mark) and a new one both follow the setting
        int saved = GokuLadder.clampAny(tag.getInt("GokuForm"));
        entityData.set(FORM_IDX, ccState == 1 ? saved : GokuLadder.toOldIndex(saved));        // ccGoku switched off: a form only CC Goku has falls back to the older one before it
        fightTicks = Math.max(0L, tag.getLong("GokuFight"));
        barBreak = tag.getBoolean("GokuBarBreak");
        trueEp = Math.max(0.0, tag.getDouble("GokuTrueEp"));
        modsApplied = false;                                    // the transient modifiers are not saved: applied again on the first tick
        scanned = false;
    }

    // ================================================================ the farewell (4.90.0)
    /** Beaten, he is not killed: health stays at 1, he cannot be hurt any more, he is knocked up and says goodbye; {@link #finishFarewell} then lets the framework end the fight (loot, story credit) while he flashes away. */
    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide && breakBar()) return;                        // 4.96.0: only the bar of this form ran out
        if (level().isClientSide || farewellDone || !GokuBossConfig.farewell()) { super.die(source); return; }
        if (farewellAt != 0L) return;                                           // already leaving
        farewellSource = source;
        farewellAt = tickCount + 70L;
        staggerUntil = farewellAt + 5L;
        interruptCast();
        windLeft = 0;
        pending = -1;
        endKaio();
        dpsBudget().bypass(() -> BossHealGuard.allow(() -> setHealth(1f)));
        setDeltaMovement(getDeltaMovement().add(0.0, 0.45, 0.0));
        hurtMarked = true;
        say("Haha... you got me! Adios! I'll see you next time, when I'm stronger!");
        if (level() instanceof ServerLevel sl) {
            GokuFx.burst(sl, position().add(0, getBbHeight() * 0.5, 0), 0xFFD84A, 14);
            sl.playSound(null, blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 2f, 0.6f);
        }
    }

    /** He flashes away (light, a sound, invisible) and the framework's own death runs now: the loot, the credit and the end of the fight, without a second line. */
    private void finishFarewell(ServerLevel sl) {
        farewellDone = true;
        farewellAt = 0L;
        GokuFx.burst(sl, position().add(0, getBbHeight() * 0.5, 0), 0xFFFFFF, 24);
        sl.playSound(null, blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 2f, 1.4f);
        setInvisible(true);
        setSilent(true);
        DamageSource src = farewellSource != null ? farewellSource : damageSources().generic();
        farewellSource = null;
        dpsBudget().bypass(() -> BossHealGuard.allow(() -> setHealth(0f)));
        hushSay = true;
        try {
            super.die(src);
        } finally {
            hushSay = false;
        }
    }

    @Override
    public void say(String line) {
        if (!hushSay) super.say(line);
    }

    // ================================================================ the drop
    /** A Goku-themed reward: Magic Stones, a gold coin, and the Half Senzu Bean Charm (an item of the mod; skipped if it is not registered). */
    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        give("anime_multiverse", "magic_stone", 12 + getRandom().nextInt(13));
        give("tensura", "gold_coin", 2 + getRandom().nextInt(3));
        give("anime_multiverse", "half_senzu_bean_charm", 1);
        if (cc()) com.newuniverse.nusmp.skill.DbSkills.onGokuBeaten(level, position());      // one roll per nearby player for a Dragon Ball character skill (gamerule animeMultiverseGokuSkillDropPercent)
    }

    private void give(String ns, String path, int n) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(ns, path));
        if (item != null && item != Items.AIR) spawnAtLocation(new ItemStack(item, n));
    }

    // ================================================================ Goku Omega glue (package-private)
    GokuOmega omega() { return omega; }

    /** The damage scale of the framework chain (his damage factor, divided by the framework's tuning), for the Omega hit. */
    float damageScalePublic() { return damageScale(); }

    /** For the self-test: delivers {@code amount} of guaranteed true damage and returns the health the victim really lost. */
    float trueForTest(LivingEntity victim, float amount) {
        float before = victim.getHealth() + victim.getAbsorptionAmount();
        trueHit(victim, amount, true);
        return before - (victim.getHealth() + victim.getAbsorptionAmount());
    }

    /** A small scripted heal (the Second Wind): a deliberate, capped exception to the boss rule 'no heal in combat', like the Gates refill. */
    void healQuiet(float amount) {
        if (!(amount > 0f)) return;
        dpsBudget().bypass(() -> BossHealGuard.allow(() -> setHealth(Math.min(getMaxHealth(), getHealth() + amount))));
    }

    // ================================================================ admin (rule 23): /multiverse goku_boss ...
    /** Reads this EP as the strongest player's from now on (negative = the real players again); his Base EP, health and damage follow at once. */
    public void adminPlayerEp(double ep) {
        adminEp = ep < 0.0 || Double.isNaN(ep) ? -1.0 : ep;
        ccHeld = 0.0;
        if (adminEp >= 0.0) playerEp = adminEp;
        lastEpWritten = -1.0;
        rescanSoon();
        if (level() instanceof ServerLevel sl) scan(sl);
    }

    /** Puts him in the form at this place of play (0 = Base .. 13 = Mastered; the old order of ten or eleven with ccGoku off) as if the windup had finished. */
    public void adminSetRank(int rank) {
        int idx = cc() ? GokuLadder.idxAtRank(rank) : Math.max(0, Math.min(GokuLadder.last(), rank));
        entityData.set(FORM_IDX, idx);
        inForm = 0;
        lastEpWritten = -1.0;
        applyForm(idx);
        applyScaling(GokuBossConfig.params());
    }

    /** The admin cast: he turns to the target, as in a fight. */
    private void faceFor(LivingEntity t) {
        lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, t.getEyePosition());
        setYBodyRot(getYRot());
    }

    @Override protected boolean styleDust() { return !GokuFx.solid(); }

    @Override protected void blinkFx(net.minecraft.server.level.ServerLevel sl, Vec3 at) {
        if (GokuFx.solid()) GokuFx.burst(sl, at.add(0, 1, 0), GokuLadder.rgb(formIdx()), 6); else super.blinkFx(sl, at);
    }

    /** Starts the move at once on {@code target}: its warning every third tick for its wind-up, then the move. No cooldown, no form check, no long-move gap (for testing). False when he has no such move. */
    public boolean adminCast(String id, LivingEntity target) {
        for (Move m : moves()) {
            if (!m.id().equals(id)) continue;
            int wind = Math.max(1, m.windUpTicks());
            for (int t = 0; t < wind; t += 3) {
                final int left = wind - t;
                later(t, () -> { showCast(moveIndex(id), left, wind); faceFor(target); if (m.tell() != null) m.tell().tell(this, target, left, wind); });
            }
            later(wind, () -> { showCast(-1, 0, 1); faceFor(target); m.run().run(this, target); });
            return true;
        }
        return false;
    }

    /** One line about his EP for the admin command: Base, true EP in this form, what Tensura holds, and Tensura's cap. */
    public String epReport() {
        double cap = GokuEpCap.tensuraCap(), t = trueEp > 0.0 ? trueEp : (cc() ? ccTrueEp(formIdx()) : 0.0);
        return String.format(java.util.Locale.ROOT, "Base %.4g, true EP %.4g, written to Tensura %.4g, Tensura cap %.4g, strongest player read %.4g%s",
                cc() ? ccBase() : 0.0, t, CcGokuRules.written(t, cap), cap, playerEp, adminEp >= 0.0 ? " (set by an admin)" : "");
    }

    // ================================================================ test seams (package-private, never used by the game)
    /** The self-test sets his form directly (as if the windup had finished). */
    void forceFormForTest(int idx) {
        entityData.set(FORM_IDX, GokuLadder.clampAny(idx));
        applyForm(formIdx());
    }

    /** The modifier of the form's damage, or 0 when there is none. */
    double formDamageModifier() {
        AttributeInstance a = getAttribute(Attributes.ATTACK_DAMAGE);
        AttributeModifier m = a == null ? null : a.getModifier(DMG_ID);
        return m == null ? 0.0 : m.amount();
    }

    /** Are any of his transient modifiers still on him? */
    boolean hasFormModifiers() {
        AttributeInstance a = getAttribute(Attributes.ATTACK_DAMAGE);
        return a != null && (a.getModifier(DMG_ID) != null || a.getModifier(KAIO_DMG_ID) != null);
    }

    /** Runs the scan now (the self-test cannot wait a hundred ticks). */
    void scanNow() {
        if (level() instanceof ServerLevel sl) scan(sl);
    }

    /** Takes the form modifiers off, as a death or a removal does. */
    void clearModsForTest() { clearMods(); }

    /** 4.96.0 tests: runs the whole windup after the bar broke. */
    void finishChangeForTest() {
        if (level() instanceof ServerLevel sl) while (windLeft > 0) tickWindup(sl);
    }

    boolean barBreakForTest() { return barBreak; }

    void stuckForTest() {
        barBreak = true;
        windLeft = 0;
        pending = -1;
    }

    void unstickForTest() { unstick(); }

    void refillForTest() { dpsBudget().bypass(() -> BossHealGuard.allow(() -> setHealth(getMaxHealth()))); }

    void setFormForTest(int idx) { entityData.set(FORM_IDX, GokuLadder.clampAny(idx)); applyForm(formIdx()); }
    int omegaTopForTest() { return omega.ladderTop(); }

    /** Starts a change to {@code idx} and runs the whole windup at once. */
    void changeNowForTest(int idx) {
        if (!(level() instanceof ServerLevel sl)) return;
        beginChange(sl, GokuLadder.clampAny(idx));
        while (windLeft > 0) tickWindup(sl);
    }
}
