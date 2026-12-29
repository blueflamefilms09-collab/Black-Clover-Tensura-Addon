package com.newuniverse.nusmp.skill.pact;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * A deal, as the server keeps it. Pure data and pure transitions (no Minecraft classes): {@link PactStore} saves it, {@link PactService} runs it, the tests drive it with plain numbers.
 * "target gives" = what the partner (who signs) gives the maker; "target gets" = what the maker gives the partner.
 */
public final class PactDeal {
    /** OPEN: a book is written and nobody has signed. RUNNING: signed, runs. KEPT: ran its time and ended as agreed. ENDED: ended by a way out or by an admin. BROKEN: the partner broke it. REFUSED / TAKEN_BACK: never ran. */
    public enum Status { OPEN, RUNNING, KEPT, ENDED, BROKEN, REFUSED, TAKEN_BACK }

    /** Who may end a running deal early: NONE = nobody (it runs its time), MAKER, TARGET or BOTH (each of them alone may end it; AGREED = only when both say yes). */
    public enum WayOut { AGREED, MAKER, TARGET, BOTH }

    public static final int MAX_GOODS = 8, MAX_TITLE = 48, MAX_PRINT = 400;

    public final UUID id;
    public UUID maker, target;           // target == null: for anybody
    public String makerName = "", targetName = "";
    public String title = "";
    public String print = "";             // the fine print: plain text, never a command, never a link
    public Status status = Status.OPEN;
    public WayOut wayOut = WayOut.AGREED;
    public boolean oneTime, noViolence, ultimate;
    public long createdAt, signedAt, endedAt;      // epoch milliseconds: the clock runs in real time, also while the server is off
    public long durationMillis;                    // 0 = for ever
    public int faults;                             // 0 = fine, 1 = warned, 2 = broken
    public long faultAt;                           // epoch milliseconds of the first fault
    public boolean red;                            // the server saw a very bad deal for the partner when it was written
    public boolean makerLocked;                    // the maker's items are inside the deal (taken from him when the book was written)
    public boolean makerWantsEnd, targetWantsEnd; // for WayOut.AGREED
    public String condMob = "";                  // a task the partner must do: defeat condN of this entity type ("" = none)
    public int condN, condDone;
    public double debt;                            // what the partner still owes the maker after BROKEN (points of magicule)
    public final List<PactGood> targetGives = new ArrayList<>();
    public final List<PactGood> targetGets = new ArrayList<>();

    public PactDeal(UUID id) { this.id = id; }

    public boolean party(UUID p) { return p != null && (p.equals(maker) || p.equals(target)); }
    public boolean running() { return status == Status.RUNNING; }
    public boolean finished() { return status == Status.KEPT || status == Status.ENDED || status == Status.BROKEN || status == Status.REFUSED || status == Status.TAKEN_BACK; }

    /** The book state that PactRules.whyNot reads. */
    public PactRules.Book book() {
        return switch (status) {
            case OPEN -> PactRules.Book.OPEN;
            case REFUSED -> PactRules.Book.REFUSED;
            case TAKEN_BACK -> PactRules.Book.TAKEN_BACK;
            default -> PactRules.Book.SIGNED;
        };
    }

    /** A short number for the book and the commands. */
    public String number() { return Long.toHexString(id.getMostSignificantBits() >>> 40).toUpperCase(java.util.Locale.ROOT); }

    /** Does this deal's time run out by now? */
    public boolean timeIsUp(long nowMillis) { return running() && durationMillis > 0 && nowMillis - signedAt >= durationMillis; }

    /** Marks a fault of the partner. Returns true when this one broke the deal. The maker can never break a deal ({@link PactRules#end}). */
    public boolean fault(long nowMillis, long graceTicks) {
        if (!running()) return false;
        if (faults == 0) { faults = 1; faultAt = nowMillis; }
        else faults = 2;
        long since = Math.max(0L, (nowMillis - faultAt) / 50L);
        return PactRules.broken(faults, since, graceTicks);
    }

    /** The partner repaired it in time: the warning is gone. */
    public void repaired() { if (running() && faults == 1) { faults = 0; faultAt = 0; } }

    /** True when the grace time of a first fault is over without a repair. */
    public boolean graceOver(long nowMillis, long graceTicks) { return running() && faults == 1 && PactRules.broken(1, Math.max(0L, (nowMillis - faultAt) / 50L), graceTicks); }

    /** Who may press End now? */
    public boolean mayEnd(UUID who) {
        if (!running() || !party(who)) return false;
        boolean isMaker = who.equals(maker);
        return switch (wayOut) {
            case BOTH -> true;
            case MAKER -> isMaker;
            case TARGET -> !isMaker;
            case AGREED -> true;     // pressing End is saying yes: the deal ends once both have
        };
    }

    /** Says yes to ending. Returns true when the deal ends by it. */
    public boolean sayEnd(UUID who) {
        if (!mayEnd(who)) return false;
        boolean isMaker = who.equals(maker);
        if (wayOut == WayOut.AGREED) {
            if (isMaker) makerWantsEnd = true; else targetWantsEnd = true;
            return makerWantsEnd && targetWantsEnd;
        }
        return true;
    }
}
