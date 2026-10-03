package com.hhunter.stardredger.client;

import com.hhunter.stardredger.StarDredger;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

/**
 * Client-only entry point of StarDredger; never loaded on a dedicated server.
 */
@Mod(value = StarDredger.MOD_ID, dist = Dist.CLIENT)
public class StarDredgerClient {

    /**
     * Registers the mod's client-side listeners on the mod event bus.
     *
     * Args:
     *     modEventBus: Event bus of this mod, provided by NeoForge.
     *     modContainer: Container of this mod, provided by NeoForge.
     */
    public StarDredgerClient(IEventBus modEventBus, ModContainer modContainer) {
    }
}
