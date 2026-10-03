package com.hhunter.stardredger;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/**
 * Common entry point of StarDredger, loaded on both client and dedicated server.
 *
 * Atributes:
 *     MOD_ID: Mod identifier, must match "mod_id" in gradle.properties.
 *     LOGGER: Shared logger for the mod.
 */
@Mod(StarDredger.MOD_ID)
public class StarDredger {
    public static final String MOD_ID = "stardredger";
    public static final Logger LOGGER = LogUtils.getLogger();

    /**
     * Registers the mod's content and listeners on the mod event bus.
     *
     * Args:
     *     modEventBus: Event bus of this mod, provided by NeoForge.
     *     modContainer: Container of this mod, provided by NeoForge.
     */
    public StarDredger(IEventBus modEventBus, ModContainer modContainer) {
    }

    /**
     * Builds a resource location in the mod's namespace.
     *
     * Args:
     *     path: Path inside the "stardredger" namespace.
     *
     * Returns:
     *     The resource location "stardredger:path".
     */
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
