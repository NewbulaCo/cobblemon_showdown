package com.newbulaco.showdown.client.gui.challenge;

import java.util.UUID;

// kept apart from ShowdownWheelOptions so the packet handler doesn't touch cobblemon classes
public final class WheelContext {
    private static UUID showdownBattler;

    private WheelContext() {}

    public static void set(UUID targetId, boolean showdownBattle) {
        showdownBattler = showdownBattle ? targetId : null;
    }

    public static boolean isInShowdownBattle(UUID targetId) {
        return targetId.equals(showdownBattler);
    }

    public static void clear() {
        showdownBattler = null;
    }
}
