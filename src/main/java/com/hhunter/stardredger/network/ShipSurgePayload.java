package com.hhunter.stardredger.network;

import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.powers.SurgeEngineBlockEntity;
import com.hhunter.stardredger.shipfishing.ShipBlockEntities;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client-to-server payload sent when the player presses the ship surge key.
 *
 * Atributes:
 *     INSTANCE: The only instance; the payload carries no data.
 *     TYPE: Payload type identifier.
 *     STREAM_CODEC: Network codec of the payload.
 */
public record ShipSurgePayload() implements CustomPacketPayload {
    public static final ShipSurgePayload INSTANCE = new ShipSurgePayload();
    public static final Type<ShipSurgePayload> TYPE = new Type<>(StarDredger.id("ship_surge"));
    public static final StreamCodec<ByteBuf, ShipSurgePayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /**
     * Fires the closest surge engine on the sender's ship.
     *
     * Args:
     *     context: Network context of the received payload.
     */
    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            SurgeEngineBlockEntity engine = ShipBlockEntities.closestOnShipOf(player, SurgeEngineBlockEntity.loadedServerEngines());
            if (engine == null) player.displayClientMessage(Component.translatable("message.stardredger.surge.none_on_ship"), true);
            else engine.tryFire(player);
        });
    }
}
