package com.hhunter.stardredger.client;

import com.hhunter.stardredger.network.ShipFishPayload;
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
 */
public final class ModKeyMappings {
    private static final String CATEGORY = "key.categories.stardredger";

    public static final KeyMapping SHIP_FISH = new KeyMapping("key.stardredger.ship_fish",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);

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
    }

    /**
     * Sends the ship fishing request when its key is pressed.
     *
     * Args:
     *     event: Post client tick event.
     */
    public static void onClientTick(ClientTickEvent.Post event) {
        while (SHIP_FISH.consumeClick()) {
            PacketDistributor.sendToServer(ShipFishPayload.INSTANCE);
        }
    }
}
