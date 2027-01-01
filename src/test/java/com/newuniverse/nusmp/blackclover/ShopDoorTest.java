package com.newuniverse.nusmp.blackclover;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** 7.67.0: the RPG System's permit is found by its shape, opened for one player and skill, and closed again. */
class ShopDoorTest {
    /** Built like the add-on's own class (its version 0.1.91). */
    public static final class FakeShop {
        public enum Kind { SHOP, TEMPORARY_COPY }
        static String open = "";
        public static final class Scope implements AutoCloseable { @Override public void close() { open = ""; } }
        public static Scope open(UUID player, String skill, Kind kind) { open = skill + " " + kind; return new Scope(); }
    }

    @Test
    void opensAndCloses() throws Exception {
        ShopDoor door = ShopDoor.of(FakeShop.class.getName());
        assertNotNull(door);
        AutoCloseable permit = door.permit(UUID.randomUUID(), "book_eyeball", false);
        assertEquals("book_eyeball SHOP", FakeShop.open);
        permit.close();
        assertEquals("", FakeShop.open);
        door.permit(UUID.randomUUID(), "one_for_all", true);
        assertEquals("one_for_all TEMPORARY_COPY", FakeShop.open);
    }

    @Test
    void withoutTheAddOnNothingHappens() {
        assertNull(ShopDoor.of("com.example.NotThere"));
    }
}
