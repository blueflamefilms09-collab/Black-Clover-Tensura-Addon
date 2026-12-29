package com.newuniverse.nusmp.exam;

import com.newuniverse.nusmp.devil.DevilConfig;
import com.newuniverse.nusmp.devil.DevilContract;
import com.newuniverse.nusmp.devil.mastery.Mastery;
import com.newuniverse.nusmp.quests.NusmpEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * The empty road: a few people have no feeling for mana, like Asta. Rolled once, at the seed test of the first real exam; after the exam the player says whether they take it. Kept in {@code tower.exam.road}:
 * none (rolled, not one of them), dry (one of them, has not answered), taken, left (a normal player). Takes no magic away and gives no anti-magic.
 */
public final class EmptyRoad {
    private EmptyRoad() {}

    static final String ROAD = "road", NONE = "none", DRY = "dry", TAKEN = "taken", LEFT = "left";
    /** A new contract's mastery in percent; how much faster it grows; how much longer an awakening is; how many times as often devils call; the price of own spells. */
    static final float START = 25f;
    private static final double GAIN = 2, AWAKENING = 1.25, CALLING = 3, COST = 1.1;

    private static boolean on() { return ExamConfig.enabled() && ExamConfig.get(ExamConfig.EMPTY_ROAD) > 0 && DevilConfig.enabled(); }

    public static boolean taken(Player p) { return p instanceof ServerPlayer && on() && ExamBook.read(p).getString(ROAD).equals(TAKEN); }

    /** Does the seed stay still for this player? {@code roll}: a real exam, where who was never asked is rolled now. */
    static boolean dry(ServerPlayer p, boolean roll) {
        if (!on()) return false;
        String road = ExamBook.read(p).getString(ROAD);
        if (road.isEmpty() && roll) set(p, road = p.getRandom().nextInt(100) < ExamConfig.get(ExamConfig.EMPTY_ROAD) ? DRY : NONE);
        return road.equals(DRY) || road.equals(TAKEN);
    }

    static void set(ServerPlayer p, String road) { ExamBook.write(p, t -> { if (road.isEmpty()) t.remove(ROAD); else t.putString(ROAD, road); }); }

    /** The question after the exam, until it is answered. */
    static void ask(ServerPlayer p) {
        if (!on() || !ExamBook.read(p).getString(ROAD).equals(DRY)) return;
        p.sendSystemMessage(Component.literal("The seed did not move for you. Some people have no feeling for mana. You may take the empty road, once and for good: a new devil contract starts at 25 % mastery, your bond with the devil "
                + "grows twice as fast, Devil Awakening lasts a quarter longer and devils come to you three times as often. The price: your own spells cost 10 % more. You keep your grimoire and your magic.").withStyle(ChatFormatting.GRAY)
                .append(ExamSession.button(" [Take the empty road]", "/multiverse exam emptyroad yes")).append(ExamSession.button(" [No, stay as I am]", "/multiverse exam emptyroad no")));
    }

    static boolean answer(ServerPlayer p, boolean yes) {
        if (!on() || !ExamBook.read(p).getString(ROAD).equals(DRY)) return ExamDirector.say(p, "Nobody asked you that.");
        set(p, yes ? TAKEN : LEFT);
        ExamDirector.say(p, yes ? "You take the empty road. Nobody sees you coming." : "You stay as you are. The next seed will grow for you.");
        if (yes) NusmpEvents.fire(p, "exam.empty_road");
        return true;
    }

    // ---------------------------------------------------------------- what it does
    /** A contract with {@code devil} was signed: it starts higher. */
    public static void signed(ServerPlayer p, DevilContract c, String devil) {
        if (!taken(p) || !Mastery.on()) return;
        if (devil.equals(c.devil)) c.mastery = Math.max(Mastery.of(c), START);
        else c.masteryStash.merge(devil, START, Math::max);
    }

    public static double gain(Player p) { return taken(p) ? GAIN : 1; }

    public static double awakening(Player p) { return taken(p) ? AWAKENING : 1; }

    public static double calling(Player p) { return taken(p) ? CALLING : 1; }

    public static double cost(Player p) { return taken(p) ? COST : 1; }
}
