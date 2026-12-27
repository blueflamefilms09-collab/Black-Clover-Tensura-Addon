package com.newuniverse.nusmp.seal;

/** The four colours a player can give their Sealing Magic. The payload's colour tells the client which one it is, so the three blue ones differ in their last bit. No Minecraft class is named: the tests run it. */
public enum SealTint {
    GOLD("gold", "Gold", 0xE8C26A), BLUE("blue", "Blue", 0x4A9CFF), BLUE_GOLD("blue_gold", "Blue and gold", 0x4A9CFE), BLUE_SILVER("blue_silver", "Blue and silver", 0x4A9CFD);

    public final String id, label;
    private final int rgb;
    SealTint(String id, String label, int rgb) { this.id = id; this.label = label; this.rgb = rgb; }

    public int argb() { return 0xFF000000 | rgb; }

    /** The tint of this id, or null. */
    public static SealTint byId(String id) { for (SealTint t : values()) if (t.id.equals(id)) return t; return null; }

    /** The number of the tint an effect's colour stands for, or -1 = not a player's Sealing Magic. */
    public static int of(int argb) { for (SealTint t : values()) if (t.rgb == (argb & 0xFFFFFF)) return t.ordinal(); return -1; }
}
