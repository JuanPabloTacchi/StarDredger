package com.hhunter.stardredger.client;

import com.hhunter.stardredger.network.ShipFishPayload;
import com.hhunter.stardredger.network.ShipSurgePayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Key bindings added by StarDredger.
 *
 * Atributes:
 *     SHIP_FISH: Starts fishing with a station on the player's ship.
 *     SHIP_SURGE: Fires a surge engine on the player's ship.
 */
public final class ModKeyMappings {
    private static final String CATEGORY = "key.categories.stardredger";

    public static final KeyMapping SHIP_FISH = new KeyMapping("key.stardredger.ship_fish",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);

    public static final KeyMapping SHIP_SURGE = new KeyMapping("key.stardredger.ship_surge",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, CATEGORY);

    private ModKeyMappings() {
    }

    /**
     * Registers the key bindings.
     *
     * Args:
     *     event: Key mapping registration event.
     */
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(SHIP_FISH);
        event.register(SHIP_SURGE);
    }

    /**
     * Sends the ship fishing and surge requests when their keys are pressed.
     *
     * Args:
     *     event: Post client tick event.
     */
    public static void onClientTick(ClientTickEvent.Post event) {
        while (SHIP_FISH.consumeClick()) {
            PacketDistributor.sendToServer(ShipFishPayload.INSTANCE);
        }
        while (SHIP_SURGE.consumeClick()) {
            PacketDistributor.sendToServer(ShipSurgePayload.INSTANCE);
        }
    }
}
