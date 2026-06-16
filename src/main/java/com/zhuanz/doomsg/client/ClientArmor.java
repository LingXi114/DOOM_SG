package com.zhuanz.doomsg.client;

/** Client-side mirror of the player's custom-armor value, fed by {@code ArmorPacket} for the HUD. */
public final class ClientArmor {

    private static float armor = 0f;
    private static float max = 0f;

    public static void set(float a, float m) {
        armor = a;
        max = m;
    }

    public static float armor() {
        return armor;
    }

    public static float max() {
        return max;
    }

    private ClientArmor() {}
}
