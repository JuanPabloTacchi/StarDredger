package com.hhunter.stardredger.client;

import com.hhunter.stardredger.fishing.FishingSpot;

import java.util.List;

/**
 * Fishing spots known by the client, as last sent by the server.
 */
public final class ClientFishingSpots {
    private static volatile List<FishingSpot> spots = List.of();

    private ClientFishingSpots() {
    }

    /**
     * Returns:
     *     Spots near the local player.
     */
    public static List<FishingSpot> get() {
        return spots;
    }

    /**
     * Replaces the known spots.
     *
     * Args:
     *     newSpots: Spots received from the server.
     */
    public static void set(List<FishingSpot> newSpots) {
        spots = List.copyOf(newSpots);
    }

    /**
     * Forgets every known spot.
     */
    public static void clear() {
        spots = List.of();
    }
}
