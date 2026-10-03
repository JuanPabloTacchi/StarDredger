package com.hhunter.stardredger.client;

/**
 * Local player's madness, as last sent by the server.
 */
public final class ClientMadness {
    private static volatile float madness;

    private ClientMadness() {
    }

    /**
     * Returns:
     *     Madness between 0 and 100.
     */
    public static float get() {
        return madness;
    }

    /**
     * Returns:
     *     Madness between 0 and 1.
     */
    public static float fraction() {
        return madness / 100.0F;
    }

    /**
     * Stores the madness received from the server.
     *
     * Args:
     *     value: Madness between 0 and 100.
     */
    public static void set(float value) {
        madness = value;
    }
}
