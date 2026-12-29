package examples;

import com.newuniverse.nusmp.blackclover.ModeArmor;
import com.newuniverse.nusmp.client.mode.ModeArmorClient;

/** Spirit of Zephyr, the first spirit form, on Yuno: the left half of the overlay v2. */
public final class MwV2Half {
    private MwV2Half() {}

    public static void register() { MwV2Common.install(true, true); ModeArmorClient.MODE = ModeArmor.Mode.WIND_ZEPHYR_YUNO; }
}
