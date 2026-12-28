package com.newuniverse.nusmp.blackclover;

import java.lang.reflect.Method;
import java.util.UUID;

/** {@code open(player, skill, kind)} of the shop's permit, with its two kinds. */
record ShopDoor(Method open, Object shop, Object temporary) {
    /** Null when the class is not there or looks different (another version of the add-on). */
    static ShopDoor of(String context) {
        try {
            Class<?> kind = Class.forName(context + "$Kind");
            Method open = null;
            for (Method m : Class.forName(context).getMethods()) if (m.getName().equals("open") && m.getParameterCount() == 3 && m.getParameterTypes()[0] == UUID.class && m.getParameterTypes()[2] == kind) open = m;
            Object shop = null, temporary = null;
            for (Object k : kind.getEnumConstants()) { if (k.toString().equals("SHOP")) shop = k; else if (k.toString().equals("TEMPORARY_COPY")) temporary = k; }
            return open == null || shop == null || temporary == null || !AutoCloseable.class.isAssignableFrom(open.getReturnType()) ? null : new ShopDoor(open, shop, temporary);
        } catch (ClassNotFoundException | LinkageError notThere) { return null; }
    }

    AutoCloseable permit(UUID player, Object skill, boolean lent) throws ReflectiveOperationException { return (AutoCloseable) open.invoke(null, player, skill, lent ? temporary : shop); }
}
