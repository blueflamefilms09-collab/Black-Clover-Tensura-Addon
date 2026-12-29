package examples;

import com.newuniverse.nusmp.blackclover.ModeArmor;
import com.newuniverse.nusmp.client.mode.ModeArmorClient;

/** Spirit of Zephyr, the first spirit form, on any other Wind mage: the left half of the classic overlay (cards; the game draws the wing and the crown from the model library). */
public final class MwV2HalfPlain {
    private MwV2HalfPlain() {}

    public static void register() { MwV2Common.install(false, true); ModeArmorClient.MODE = ModeArmor.Mode.WIND_ZEPHYR; }
}
