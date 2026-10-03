package com.hhunter.stardredger.network;

import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.shipfishing.ShipFishing;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client-to-server payload sent when the player presses the ship fishing key.
 *
 * Atributes:
 *     INSTANCE: The only instance; the payload carries no data.
 *     TYPE: Payload type identifier.
 *     STREAM_CODEC: Network codec of the payload.
 */
public record ShipFishPayload() implements CustomPacketPayload {
    public static final ShipFishPayload INSTANCE = new ShipFishPayload();
    public static final Type<ShipFishPayload> TYPE = new Type<>(StarDredger.id("ship_fish"));
    public static final StreamCodec<ByteBuf, ShipFishPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /**
     * Starts fishing with a station on the sender's ship.
     *
     * Args:
     *     context: Network context of the received payload.
     */
    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) ShipFishing.tryStartFromHelm(player);
        });
    }
}
