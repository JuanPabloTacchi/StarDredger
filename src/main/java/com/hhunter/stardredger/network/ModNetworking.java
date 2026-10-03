package com.hhunter.stardredger.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Registers StarDredger's network payloads.
 */
public final class ModNetworking {
    private static final String PROTOCOL_VERSION = "1";

    private ModNetworking() {
    }

    /**
     * Registers every payload with its handler.
     *
     * Args:
     *     event: Payload registration event.
     */
    public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToClient(FishingSpotsPayload.TYPE, FishingSpotsPayload.STREAM_CODEC, FishingSpotsPayload::handle);
        registrar.playToClient(MadnessPayload.TYPE, MadnessPayload.STREAM_CODEC, MadnessPayload::handle);
        registrar.playToServer(ShipFishPayload.TYPE, ShipFishPayload.STREAM_CODEC, ShipFishPayload::handle);
        registrar.playToServer(ShipSurgePayload.TYPE, ShipSurgePayload.STREAM_CODEC, ShipSurgePayload::handle);
    }
}
