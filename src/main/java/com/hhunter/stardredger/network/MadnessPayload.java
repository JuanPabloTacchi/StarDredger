package com.hhunter.stardredger.network;

import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.client.ClientMadness;
import com.hhunter.stardredger.madness.Madness;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Server-to-client payload with the receiving player's madness.
 *
 * Atributes:
 *     TYPE: Payload type identifier.
 *     STREAM_CODEC: Network codec of the payload.
 *     madness: Current madness of the player, between 0 and 100.
 */
public record MadnessPayload(float madness) implements CustomPacketPayload {
    public static final Type<MadnessPayload> TYPE = new Type<>(StarDredger.id("madness"));

    public static final StreamCodec<ByteBuf, MadnessPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, MadnessPayload::madness,
            MadnessPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /**
     * Stores the received madness on the client, also on the local player so shared code
     * (such as Starcatcher's fishing guide) reads the same value as the server.
     *
     * Args:
     *     context: Network context of the received payload.
     */
    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientMadness.set(madness);
            context.player().setData(Madness.MADNESS, madness);
        });
    }
}
