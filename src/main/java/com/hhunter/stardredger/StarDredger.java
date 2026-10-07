package com.hhunter.stardredger;

import com.hhunter.stardredger.economy.DeepAnglerRequests;
import com.hhunter.stardredger.economy.DeepAnglerTrades;
import com.hhunter.stardredger.fishing.FishingSpotManager;
import com.hhunter.stardredger.hallucination.PhantomRockSpawner;
import com.hhunter.stardredger.madness.Madness;
import com.hhunter.stardredger.madness.MadnessCommand;
import com.hhunter.stardredger.monster.GhostShipSpawner;
import com.hhunter.stardredger.monster.LeviathanSpawner;
import com.hhunter.stardredger.monster.MonsterCommand;
import com.hhunter.stardredger.monster.SeaMonsterSpawner;
import com.hhunter.stardredger.monster.TentacleSpawner;
import com.hhunter.stardredger.network.ModNetworking;
import com.hhunter.stardredger.registry.ModBlockEntityTypes;
import com.hhunter.stardredger.registry.ModBlocks;
import com.hhunter.stardredger.registry.ModCreativeTabs;
import com.hhunter.stardredger.registry.ModEntityTypes;
import com.hhunter.stardredger.registry.ModFishRestrictions;
import com.hhunter.stardredger.registry.ModItems;
import com.hhunter.stardredger.registry.ModParticles;
import com.hhunter.stardredger.registry.ModVillagers;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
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
     * Registers the mod's content, config and listeners.
     *
     * Args:
     *     modEventBus: Event bus of this mod, provided by NeoForge.
     *     modContainer: Container of this mod, provided by NeoForge.
     */
    public StarDredger(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);
        ModBlockEntityTypes.BLOCK_ENTITY_TYPES.register(modEventBus);
        ModEntityTypes.ENTITY_TYPES.register(modEventBus);
        ModParticles.PARTICLE_TYPES.register(modEventBus);
        Madness.ATTACHMENT_TYPES.register(modEventBus);
        ModFishRestrictions.FISH_RESTRICTIONS.register(modEventBus);
        ModVillagers.POI_TYPES.register(modEventBus);
        ModVillagers.PROFESSIONS.register(modEventBus);
        DeepAnglerRequests.ATTACHMENT_TYPES.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.SERVER, StarDredgerConfig.SPEC);

        modEventBus.addListener(ModNetworking::onRegisterPayloads);
        modEventBus.addListener(ModItems::onBuildCreativeTabs);
        modEventBus.addListener(ModEntityTypes::onCreateAttributes);

        NeoForge.EVENT_BUS.addListener(FishingSpotManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(SeaMonsterSpawner::onLevelTick);
        NeoForge.EVENT_BUS.addListener(LeviathanSpawner::onLevelTick);
        NeoForge.EVENT_BUS.addListener(GhostShipSpawner::onLevelTick);
        NeoForge.EVENT_BUS.addListener(TentacleSpawner::onLevelTick);
        NeoForge.EVENT_BUS.addListener(PhantomRockSpawner::onLevelTick);
        NeoForge.EVENT_BUS.addListener(Madness::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(MadnessCommand::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(MonsterCommand::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(DeepAnglerTrades::onVillagerTrades);
        NeoForge.EVENT_BUS.addListener(DeepAnglerRequests::onEntityInteract);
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
