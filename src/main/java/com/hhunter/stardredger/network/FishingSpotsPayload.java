package com.hhunter.stardredger.network;

import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.client.ClientFishingSpots;
import com.hhunter.stardredger.fishing.FishingSpot;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/**
 * Server-to-client payload with the fishing spots near the receiving player.
 *
 * Atributes:
 *     TYPE: Payload type identifier.
 *     STREAM_CODEC: Network codec of the payload.
 *     spots: Spots the client should display, replacing any previous ones.
 */
public record FishingSpotsPayload(List<FishingSpot> spots) implements CustomPacketPayload {
    public static final Type<FishingSpotsPayload> TYPE = new Type<>(StarDredger.id("fishing_spots"));

    public static final StreamCodec<ByteBuf, FishingSpotsPayload> STREAM_CODEC = StreamCodec.composite(
            FishingSpot.STREAM_CODEC.apply(ByteBufCodecs.list()), FishingSpotsPayload::spots,
            FishingSpotsPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /**
     * Replaces the client's known spots with the received ones.
     *
     * Args:
     *     context: Network context of the received payload.
     */
    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> ClientFishingSpots.set(spots));
    }
}
