package com.newuniverse.nusmp.skill.pact;

import java.util.Locale;

/**
 * One thing that is traded in a deal. Pure data (no Minecraft classes), so the rules and the tests can read it.
 * kind ITEM: id = item registry id, amount = count, extra = the whole stack as SNBT (so enchantments and names travel with it).
 * kind ATTRIBUTE: id = {@link Attr#name()} lower case, amount = percent of the giver's value, hours = how long (0 = for ever).
 * kind SKILL: id = skill registry id, how = COPY / LEND / GIVE, hours = how long (0 = for ever; GIVE is always for ever).
 * kind DEAL_POWER: amount = the share (percent) of the maker's power from deals the partner may use. Only the maker gives it.
 */
public record PactGood(Kind kind, String id, double amount, PactRules.How how, long hours, String extra) {
    public enum Kind { ITEM, ATTRIBUTE, SKILL, DEAL_POWER }

    /** The attributes of the desk: percent of the giver's own value. The first six are the game's own, the rest are Tensura's. (The pack lists 14; magic power, physical defence and resistance have no single Tensura attribute to move, so they are not offered.) */
    public enum Attr {
        HEALTH, ARMOR, TOUGHNESS, ATTACK, SPEED, LUCK, MAGICULE, AURA, MAGICULE_REGEN, AURA_REGEN, MAGIC_DEFENCE, SPIRITUAL_HEALTH;

        public String id() { return name().toLowerCase(Locale.ROOT); }

        public static Attr of(String id) {
            if (id == null) return null;
            for (Attr a : values()) if (a.id().equals(id)) return a;
            return null;
        }
    }

    public static final int MAX_ID = 100, MAX_EXTRA = 4000;

    public PactGood {
        if (kind == null) throw new IllegalArgumentException("kind");
        id = id == null ? "" : (id.length() > MAX_ID ? id.substring(0, MAX_ID) : id);
        amount = Double.isFinite(amount) ? Math.max(0.0, amount) : 0.0;
        how = how == null ? PactRules.How.COPY : how;
        hours = Math.max(0L, hours);
        extra = extra == null ? "" : (extra.length() > MAX_EXTRA ? "" : extra);
    }

    public static PactGood item(String id, int count, String snbt) { return new PactGood(Kind.ITEM, id, Math.max(1, count), PactRules.How.GIVE, 0L, snbt); }
    public static PactGood attribute(Attr a, double percent, long hours) { return new PactGood(Kind.ATTRIBUTE, a.id(), percent, PactRules.How.LEND, hours, ""); }
    public static PactGood skill(String id, PactRules.How how, long hours) { return new PactGood(Kind.SKILL, id, 1, how, how == PactRules.How.GIVE ? 0L : hours, ""); }
    public static PactGood dealPower(double percent) { return new PactGood(Kind.DEAL_POWER, "deal_power", percent, PactRules.How.LEND, 0L, ""); }

    /** A good that is gone for good once delivered (items, a given skill): it needs no clock and nothing is taken back. */
    public boolean permanent() { return kind == Kind.ITEM || kind == Kind.SKILL && how == PactRules.How.GIVE; }

    /** Is this good well formed (the server checks every good of a draft with this)? */
    public boolean valid() {
        return switch (kind) {
            case ITEM -> !id.isEmpty() && id.indexOf(':') > 0 && amount >= 1 && amount <= 2048;
            case ATTRIBUTE -> Attr.of(id) != null && amount > 0 && amount <= 50;
            case SKILL -> !id.isEmpty() && id.indexOf(':') > 0;
            case DEAL_POWER -> amount > 0 && amount <= 100;
        };
    }
}
