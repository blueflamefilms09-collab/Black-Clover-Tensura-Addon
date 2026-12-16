package com.newuniverse.nusmp.souls;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.entity.zogratis.Move;
import com.newuniverse.nusmp.entity.zogratis.MoveScheduler;
import com.newuniverse.nusmp.entity.zogratis.ZogratisBoss;
import com.newuniverse.nusmp.souls.SoulsBrain.View;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.IntPredicate;
import net.minecraft.world.entity.LivingEntity;

/**
 * The same brain for the humanoid bosses that run on ZogratisBoss (Dante, Vanica, Zenon, Lucius, Kakashi, every ArcBoss). The boss keeps its phases, tells, cooldowns, mana, poise and
 * moves; only the question "which move now?" is answered by the brain. In the boss class:
 * <pre>
 *   private SoulsBossMind mind;                                             // made on first use
 *   private SoulsBossMind mind() { return mind == null ? mind = new SoulsBossMind("dante_zogratis", SoulsProfile.BOSS) : mind; }
 *   customServerAiStep():  super.customServerAiStep(); mind().observe(this);
 *   &#64;Override protected int chooseMove(List&lt;Move&gt; moves, MoveScheduler.Situation s, long now) {
 *       int smart = mind().choose(this, moves, s, now, i -&gt; moveEligible(moves.get(i), s));
 *       return smart == SoulsBossMind.OLD_WAY ? super.chooseMove(moves, s, now) : smart;
 *   }
 * </pre>
 * A boss with rules of its own in chooseMove (Kakashi's charges, observation time and Six Paths) keeps them: put them into the predicate.
 */
public final class SoulsBossMind {
    /** Switched off, or the data file has no row for this boss: use the old chooser. */
    public static final int OLD_WAY = -2;
    /** Connect this to a server setting; off brings the old behaviour back. */
    public static BooleanSupplier enabled = () -> true;
    private static JsonObject table;

    private final String id;
    private SoulsProfile profile;
    private SoulsBrain brain;
    private List<SoulsMove> list = List.of();
    private double lastDist;
    private LivingEntity last;

    public SoulsBossMind(String id, SoulsProfile profile) { this.id = id; this.profile = profile; }
    /** Once for each new form. */
    public void enrage() { profile = profile.enraged(); if (brain != null) brain.profile(profile); }

    /** Every server tick, in every state: it has to see how the target answers a blow, or it cannot learn. */
    public void observe(ZogratisBoss boss) {
        LivingEntity t = boss.getTarget();
        if (brain == null || t == null || !enabled.getAsBoolean()) return;
        brain.observe(view(boss, t, boss.distanceTo(t), boss.level().getGameTime(), 0, 0, 1));
    }

    /** Index into {@code moves}, -1 for "not now" (an opening for the player) or {@link #OLD_WAY}. */
    public int choose(ZogratisBoss boss, List<Move> moves, MoveScheduler.Situation s, long now, IntPredicate eligible) {
        JsonObject tags = enabled.getAsBoolean() ? table().getAsJsonObject(id) : null;
        LivingEntity t = boss.getTarget();
        if (tags == null || t == null) return OLD_WAY;
        if (brain == null || list.size() != moves.size()) { list = moves.stream().map(m -> convert(m, tags)).toList(); brain = new SoulsBrain(list, profile, boss.getRandom().nextLong()); }
        SoulsMove m = brain.pick(view(boss, t, s.distance(), now, s.mana(), s.power(), s.foes()), x -> eligible.test(list.indexOf(x)));
        return m == null ? -1 : list.indexOf(m);
    }

    /** {@code now} is the game time for observe() and for choose() alike: pass level().getGameTime() if your boss hands chooseMove another clock. */
    private View view(ZogratisBoss boss, LivingEntity t, double dist, long now, double mana, int power, int foes) {
        if (t != last) { last = t; lastDist = dist; brain.newTarget(); }
        double closing = lastDist - dist;
        lastDist = dist;
        return new View(now, true, dist, closing, boss.getSensing().hasLineOfSight(t), SoulsSenses.faces(t, boss), SoulsSenses.act(t), t.getHealth() / Math.max(1, t.getMaxHealth()),
                boss.getHealth() / Math.max(1, boss.getMaxHealth()), mana, false, true, power, SoulsSenses.room(boss, boss.position().subtract(t.position())), foes, true);
    }

    private static SoulsMove convert(Move m, JsonObject tags) {
        Set<SoulsMove.Tag> set = EnumSet.noneOf(SoulsMove.Tag.class);
        if (m.ultimate()) set.add(SoulsMove.Tag.ULTIMATE);
        if (m.crowd()) set.add(SoulsMove.Tag.AOE);
        List<String> next = new ArrayList<>();
        JsonArray a = tags.getAsJsonArray(m.id());
        if (a != null) a.forEach(e -> { String w = e.getAsString(); if (w.startsWith(">")) next.add(w.substring(1)); else set.add(SoulsMove.Tag.valueOf(w.toUpperCase(Locale.ROOT))); });
        return new SoulsMove(m.id(), m.minRange(), m.maxRange(), m.windUpTicks(), 2, m.recoveryTicks(), 0, m.manaCost(), m.weight(), m.minPower(), false, false, set, next);
    }

    private static synchronized JsonObject table() {
        if (table == null) {
            try (var in = SoulsBossMind.class.getResourceAsStream("/data/anime_multiverse/souls/boss_tags.json")) { table = in == null ? new JsonObject() : JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject(); }
            catch (Exception e) { LogUtils.getLogger().warn("[anime_multiverse] boss_tags.json could not be read, bosses use the old move chooser", e); table = new JsonObject(); }
        }
        return table;
    }
}
