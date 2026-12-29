package com.newuniverse.nusmp.gacha;

/**
 * Why (6.26.0): the follower's four orders (0 follow, 1 guard, 2 assist, 3 stay) and Tensura's subordinate state (sit = stay, wandering = hold a post, neither = follow) must agree, because the owner can now change the order
 * with Tensura's own right-click (follow, wander, stay). Pure numbers, no game classes. The order is the source of truth; a change made by Tensura's click is read back when the Tensura state no longer matches the order.
 */
public final class GachaOrderMap {
    private GachaOrderMap() {}

    public static final int FOLLOW = 0, GUARD = 1, ASSIST = 2, STAY = 3;

    /** The Tensura state an order stands for: 0 follow, 1 wander (hold a post), 2 stay. */
    public static int stateOf(int order) { return order == STAY ? 2 : order == GUARD ? 1 : 0; }

    /** The Tensura state read from its flags. */
    public static int stateFrom(boolean orderedToSit, boolean wandering) { return orderedToSit ? 2 : wandering ? 1 : 0; }

    /** The order after Tensura's click: unchanged while the state still matches, else the closest order (assist is kept when the state is still follow). */
    public static int orderAfter(int order, boolean orderedToSit, boolean wandering) {
        int now = stateFrom(orderedToSit, wandering);
        if (now == stateOf(order)) return order;
        return now == 2 ? STAY : now == 1 ? GUARD : FOLLOW;
    }
}
