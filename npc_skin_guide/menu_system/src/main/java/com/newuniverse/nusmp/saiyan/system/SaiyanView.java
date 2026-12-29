package com.newuniverse.nusmp.saiyan.system;

import java.util.List;

/** Everything the Saiyan System window shows, filled by the server. The client never works anything out itself. */
public record SaiyanView(boolean open, String name, String rank, double bp, double nextBp, int ki, int kiMax, int stamina, int staminaMax, int points, int zenkai, String form,
                         String unique, String ultimate, boolean awakened, float mastery, List<Line> skills, List<Line> forms, List<Line> arts, List<Line> training, List<Line> paths, List<String> log, String comment) {
    /** state: 0 locked, 1 open, 2 in use, 3 mastered. part below 0 = no bar. */
    public record Line(String id, String name, String right, int state, float part, String tip) {}
    /** What a click asks for. The server checks every one again: owned? open? cooldown? points? */
    public static final int REQ_OPEN = 0, REQ_FORM = 1, REQ_ART = 2, REQ_UPGRADE = 3, REQ_AWAKEN = 4, REQ_SKILL = 5;
}
