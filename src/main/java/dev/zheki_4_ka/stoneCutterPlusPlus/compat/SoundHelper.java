package dev.zheki_4_ka.stoneCutterPlusPlus.compat;

import org.bukkit.Sound;

public final class SoundHelper {

    public static final Sound STONECUTTER_RESULT = resolve(
            "UI_STONECUTTER_TAKE_RESULT",
            "BLOCK_STONECUTTER_USE"
    );

    private SoundHelper() {
    }

    private static Sound resolve(String... names) {
        for (String name : names) {
            try {
                return Sound.valueOf(name);
            } catch (IllegalArgumentException ignored) {
            }
        }

        return Sound.BLOCK_STONE_BREAK;
    }
}
