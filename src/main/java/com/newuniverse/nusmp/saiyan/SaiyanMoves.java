package com.newuniverse.nusmp.saiyan;

import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/**
 * Why: the moves you press on the Saiyan tree. No new moves: each step points at one the Saiyan system already has, so there is one piece of code per move; its cost, wait and checks stay.
 * A step also opens a move the old way locks behind training or the Son Goku Ultimate ({@code lock}).
 */
public final class SaiyanMoves {
    private SaiyanMoves() {}

    /** The skill {@code id} of the tree step, the op a press asks for, the op a release asks for (0 = none) and the old lock it opens (null = none). */
    public record Move(String step, String id, String name, String description, int op, int release, String lock) {}

    public static final List<Move> ALL = List.of(
            new Move("saiyan", "saiyan_ki_blast", "Ki Blast", "Fires a ball of Ki.", SaiyanNet.OP_BLAST, 0, null),
            new Move("elite_saiyan", "saiyan_ki_barrage", "Ki Barrage", "A volley of Ki shots.", SaiyanNet.OP_BARRAGE, 0, null),
            new Move("super_saiyan_blood", "saiyan_kamehameha", "Kamehameha", "Hold to charge, let go to fire.", SaiyanNet.OP_KAME_START, SaiyanNet.OP_KAME_RELEASE, "kame"),
            new Move("primal_saiyan", "saiyan_meteor_rush", "Meteor Rush", "A rush of blows that drives your foe back.", SaiyanNet.OP_METEOR, 0, "meteor"),
            new Move("primal_king", "saiyan_dragon_fist", "Dragon Fist", "A golden dragon rises round the foe in front of you.", SaiyanNet.OP_DRAGON, 0, "dragon"),
            new Move("legendary_saiyan", "saiyan_breaker", "Saiyan Breaker", "A crushing blow that breaks the ground.", SaiyanNet2.OP_BREAKER, 0, null),
            new Move("true_legendary", "saiyan_ki_sphere", "Ki Sphere", "A heavy orb of Ki that bursts.", SaiyanNet2.OP_SPHERE, 0, null),
            new Move("divine_saiyan", "saiyan_god_bind", "God Bind", "Holds your foe in rings of god Ki.", SaiyanNet.OP_BIND, 0, "bind"),
            new Move("ultra_instinct_saiyan", "saiyan_vanish", "Vanish", "Gone, and already somewhere else.", SaiyanNet2.OP_VANISH, 0, null),
            new Move("ultra_ego_saiyan", "saiyan_counter", "Counter", "Brace, then answer the next blow.", SaiyanNet2.OP_COUNTER, 0, null),
            new Move("half_saiyan", "saiyan_ki_barrier", "Ki Barrier", "A shield of Ki that soaks damage.", SaiyanNet.OP_BARRIER, 0, null),
            new Move("hidden_potential_saiyan", "saiyan_rush", "Saiyan Rush", "Close the gap in one burst.", SaiyanNet2.OP_RUSH, 0, null),
            new Move("beast_saiyan", "saiyan_ki_wave", "Ki Wave", "Hold to pour out a beam, let go to stop.", SaiyanNet2.OP_WAVE_START, SaiyanNet2.OP_WAVE_RELEASE, null));

    /** True when the step or one before it on its branch carries the move with this lock. */
    public static boolean opens(String step, String lock) {
        for (SaiyanTree.Node n = SaiyanTree.of(step); n != null; n = SaiyanTree.of(n.parent()))
            for (Move m : ALL) if (m.step().equals(n.id()) && lock.equals(m.lock())) return true;
        return false;
    }

    static boolean grants(ServerPlayer p, String lock) { return SaiyanRaceLink.moveStep(p) instanceof String step && opens(step, lock); }

    /** A skill press or release: the same server entry the Ki keys use. */
    public static void ask(ServerPlayer p, int op) {
        SaiyanState s = SaiyanStore.peek(p);
        if (s != null && s.saiyan && !s.awakened && SaiyanTreeConfig.get().moveAwakens) SaiyanManager.awaken(p, s, SaiyanManager.runOf(p));
        SaiyanNet.onAction(p, op);
    }
}
