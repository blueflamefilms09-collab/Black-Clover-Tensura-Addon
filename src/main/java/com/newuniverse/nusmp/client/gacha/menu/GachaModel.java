package com.newuniverse.nusmp.client.gacha.menu;

import java.util.List;

/** What the menu shows: the last card the server sent, in plain numbers, and the player's own look and sound choices. No game class. */
final class GachaModel {
    static final int MANY = 10;
    boolean ultimate, wide, wip, free;
    int density = 1, best, rolls, rollCap = 1, order, selected, music = 2, sounds = 2;
    long shards;
    double mana, maxMana = 1, cost1, cost10;
    int tenPays = MANY;
    int[][] pity = {};            // rarity, rolls since, every N
    int[] rates = {};             // per 10000, E is what is left
    int[] stars = {}, recover = {};
    boolean[] active = {};
    int cooldown;                 // seconds left, counted down by the caller

    boolean owns(int card) { return card >= 0 && card < stars.length && stars[card] >= 0; }
    boolean out(int card) { return card >= 0 && card < active.length && active[card]; }
    int back(int card) { return card >= 0 && card < recover.length ? recover[card] : 0; }

    /** The line under a roll button when it cannot be pressed now, or null. */
    String blocked(int n) {
        if (rolls < n) return n > 1 && rolls > 0 ? "Only " + rolls + " left today" : "No rolls left today";
        if (cooldown > 0) return "Ready in " + time(cooldown);
        return !free && mana < cost(n) ? "Not enough magicule" : null;
    }
    double cost(int n) { return n > 1 ? cost10 : cost1; }
    String price(int n) { return free ? "Free in creative" : num(cost(n)) + " magicule"; }

    static String time(int s) { return s < 60 ? s + " s" : s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60; }
    /** 18,400 / 1.25M / 3.4B: short enough for the plates. */
    static String num(double v) {
        v = Math.max(0, Math.floor(v));
        if (v < 1_000_000) { String s = Long.toString((long) v); return s.length() > 3 ? s.substring(0, s.length() - 3) + "," + s.substring(s.length() - 3) : s; }
        String[] u = {"M", "B", "T", "Qa", "Qi"}; int i = 0; v /= 1_000_000;
        while (v >= 1000 && i < u.length - 1) { v /= 1000; i++; }
        long c = (long) (v * (v < 100 ? 100 : 10)); String s = v < 100 ? c / 100 + "." + (c % 100 < 10 ? "0" : "") + c % 100 : c / 10 + "." + c % 10;
        while (s.endsWith("0")) s = s.substring(0, s.length() - 1);
        return (s.endsWith(".") ? s.substring(0, s.length() - 1) : s) + u[i];
    }
    /** What a win is worth to this player, as the server's rules say: stars only for UR and up, else Fate Shards. */
    static String got(GachaWish.Win w, int[] shardTable) {
        return switch (w.got()) { case 0 -> "New"; case 1 -> "+1 star"; case 2 -> "+" + shardTable[Math.max(0, Math.min(shardTable.length - 1, w.rarity()))] + " Fate Shards"; default -> w.count() > 1 ? "x" + w.count() : ""; };
    }
    /** One group of the prize list. */
    record Group(String name, List<?> stacks) { }
}
