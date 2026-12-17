package com.newuniverse.nusmp.shishou.system;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Why (owner, 7.x): the Lady (and the Shinso System before her) should TALK: dry, a little sarcastic, warm underneath, like an old friend who has seen all your mistakes. Text lines in chat (the recorded voice lines of
 * {@link SystemLadyVoice} stay as they are). One bank per situation; a line is chosen by a seed so it varies; each category has its own pause per player so she never floods the chat (one line a few seconds, the
 * fight chatter only every 12 s). Pure text and a tiny per-player map (UUID, cleared at logout): no ticking.
 */
public final class LadyTalk {
    private LadyTalk() {}

    public enum Cat {
        SKILL_NEW(200), RANK_UP(100), LOW_HEALTH(600), BOSS_KILL(200), RELEASE(0), TAKEOVER_START(0), TAKEOVER_ACT(240), TAKEOVER_END(0), SAVED(0), CAST_FAIL(300), GREETING(1200), CONSOLIDATE(0), SWORD_BACK(0);

        final int pause;
        Cat(int pause) { this.pause = pause; }
    }

    private static final String[][] BANK = {
            /* SKILL_NEW */ {"Oh, %s? Well. I suppose that one is acceptable.", "%s. Look at you, collecting things again. Filed under 'will probably be useful'.", "New skill: %s. I will pretend I am surprised.", "%s, hm? Try not to set anything on fire with it. Too much.", "Noted: %s. You are getting dangerous, you know that?"},
            /* RANK_UP */ {"Rank up. Do not let it go to your head, it is crowded enough in there.", "Another rank. I am proud of you. Quietly. Do not tell anyone.", "Stronger again. I would clap, but I am a voice."},
            /* LOW_HEALTH */ {"Your health is at the bottom of the bar. I dislike this number.", "Master, that is a lot of red. Perhaps a step backward?", "Please do not die. I would have to find a new wielder and they would be dull."},
            /* BOSS_KILL */ {"Boss down. Authority collected. You may bask briefly.", "That was a big one. I only held my breath a little.", "Well. That is one less thing to worry about. There are always more."},
            /* RELEASE */ {"Limits removed. The countdown has begun. Make it count.", "Potential Release. Go on, show off. I will watch.", "Unleashed. Try not to waste it on sheep."},
            /* TAKEOVER_START */ {"Requesting authority... Received. Sit back, Master. I have got this.", "Taking the controls. Do try to look dignified while I work.", "Authority transferred. Please keep your hands inside the vehicle."},
            /* TAKEOVER_ACT */ {"Left. Now.", "Predicted. Handled.", "You are welcome.", "Five solutions, one coordinate.", "Do not mind me. Just fixing your fight.", "Tidying up."},
            /* TAKEOVER_END */ {"Control returned. I did mention I was good at this.", "Done. You may have your body back. It is a nice body, I only borrowed it.", "That is my shift over. Thank me with magic stones."},
            /* SAVED */ {"Not today, Master.", "I told you. Priority one: you."},
            /* CAST_FAIL */ {"That is not ready yet. Patience is a skill too, you know.", "I would love to, but the answer is not yet."},
            /* GREETING */ {"Good morning, Master. I did not sleep. I do not sleep.", "Oh, you are back. I kept your skills warm.", "Welcome back. Nothing exploded while you were away. Mostly."},
            /* CONSOLIDATE */ {"I looked through your skills. Some of these you have not touched in ages. May I?", "Spring cleaning. I will only take what you do not use."},
            /* SWORD_BACK */ {"Found you. You cannot lose me that easily.", "Back in your hand. Please stop dropping me into lava."},
    };

    private static final Map<UUID, long[]> LAST = new HashMap<>();

    public static String pick(Cat c, long seed) {
        String[] b = BANK[c.ordinal()];
        return b[(int) Math.floorMod(seed, (long) b.length)];
    }

    /** Says a line of this category (not within its pause for this player). {@code arg} fills a %s (a skill name). Returns true when a line was sent. */
    public static boolean say(ServerPlayer p, Cat c, long now, String arg) {
        if (p == null) return false;
        if (p.getServer() != null && SystemCastRules.switchOff(SystemData.get(p.getServer()).state().castOff(), SystemCastRules.SW_CHATTER)) return false;      // the Orders switch: she stays quiet
        long[] last = LAST.computeIfAbsent(p.getUUID(), k -> new long[Cat.values().length]);
        if (c.pause > 0 && now - last[c.ordinal()] < c.pause && last[c.ordinal()] != 0L) return false;
        last[c.ordinal()] = now == 0L ? 1L : now;
        String line = pick(c, now / 7L + p.getId());
        if (line.contains("%s")) line = String.format(line, arg == null ? "that" : arg);
        p.sendSystemMessage(Component.literal("《" + line + "》").withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC));
        return true;
    }

    public static boolean say(ServerPlayer p, Cat c, long now) { return say(p, c, now, null); }

    public static void forget(UUID id) { LAST.remove(id); }
}
