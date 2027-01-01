package com.newuniverse.nusmp.exam;

import com.newuniverse.nusmp.exam.ExamRules.Test;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** The exam's plain words. */
public final class ExamTexts {
    private ExamTexts() {}

    /** What to do and how the points work. */
    public static String card(Test t) {
        return switch (t) {
            case FLIGHT -> "Fly through the eight rings, one after the other. The next one glows. You have 90 seconds. Every ring counts the same. Forward flies where you look, back brakes. You may use your own flight, a jump through space does not count. Outside the course for five seconds: back to the last ring.";
            case POWER -> "Hit the wall with your strongest spell. You get one practice hit. Then three tries, and only the best one counts. The wall knows your level. It is as hard for you as for everybody else.";
            case AIM -> "Ten marks fly through the arena. Hit as many as you can in 45 seconds. Attack shoots a training bolt. Everybody has the same bolt.";
            case SEED -> "Put the seed into the pot: right click. Then hold right click on it to pour your mana in, or cast any spell of your grimoire. Leaf up = thirsty, pour. Leaf down = full, wait. If you pour while it rests, it goes back one step.";
            case DUEL -> "The game picks your rival. They are as strong as you and have a real grimoire. Whoever is at one point of health first has lost. Nobody dies, and nothing you own is lost. Win: 40 points. Lose: up to 28, by how much you took from them.";
        };
    }

    /** The squad's gift, as the invited player reads it. */
    public static String gift(int squad) {
        return switch (squad) {
            case 0 -> "Finish a mission in half its time: 1 extra star.";
            case 1 -> "Beasts of rank A or better count as 3 kills in missions.";
            case 2 -> "Mastery +10 % for 15 minutes after each finished mission.";
            case 3 -> "Your missions have half as much time again.";
            case 4 -> "Below half health your kills count twice in missions.";
            case 5 -> "Once a week you may swap one of the Mystic's tasks for a new one. It waits until the Mystic has moved into the tower.";
            case 6 -> "Every fourth kill in a mission counts twice.";
            case 7 -> "Hub prices 5 % lower for one game day after a finished mission.";
            default -> "The Mystic's coin never costs you marks. It waits until the Mystic has moved into the tower.";
        };
    }

    static Component says(String who, String line) { return Component.literal(who + ": ").withStyle(ChatFormatting.GOLD).append(Component.literal("\"" + line + "\"").withStyle(ChatFormatting.WHITE)); }
}
