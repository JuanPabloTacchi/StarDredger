package com.hhunter.stardredger.client;

import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.client.model.ModModelLayers;
import com.hhunter.stardredger.registry.ModEntityTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client-only entry point of StarDredger; never loaded on a dedicated server.
 */
@Mod(value = StarDredger.MOD_ID, dist = Dist.CLIENT)
public class StarDredgerClient {
    // The leviathan model is about 6.2 blocks long at scale 1, so 6.5 makes it about 40 blocks long.
    private static final float LEVIATHAN_SCALE = 6.5F;
    private static final float SEA_MONSTER_SCALE = 0.9F;

    /**
     * Registers the mod's client-side config, listeners and config screen.
     *
     * Args:
     *     modEventBus: Event bus of this mod, provided by NeoForge.
     *     modContainer: Container of this mod, provided by NeoForge.
     */
    public StarDredgerClient(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, StarDredgerClientConfig.SPEC);
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        modEventBus.addListener(ModKeyMappings::onRegisterKeyMappings);
        modEventBus.addListener(MadnessOverlay::onRegisterGuiLayers);
        modEventBus.addListener(ModModelLayers::onRegisterLayers);
        modEventBus.addListener(ModParticleProviders::onRegisterParticleProviders);
        modEventBus.addListener(AberrantFishModels::onAddLayers);
        modEventBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            event.registerEntityRenderer(ModEntityTypes.SEA_MONSTER.get(), context -> new AbyssalCreatureRenderer<>(context, SEA_MONSTER_SCALE));
            event.registerEntityRenderer(ModEntityTypes.PHANTOM_ROCK.get(), PhantomRockRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.GHOST_SHIP.get(), GhostShipRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.LURE_SHIP.get(), LureShipRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.LEVIATHAN.get(), context -> new AbyssalCreatureRenderer<>(context, LEVIATHAN_SCALE));
            event.registerEntityRenderer(ModEntityTypes.TENTACLE.get(), TentacleRenderer::new);
        });

        NeoForge.EVENT_BUS.addListener(ModKeyMappings::onClientTick);
        NeoForge.EVENT_BUS.addListener(FishingSpotRenderer::onClientTick);
        NeoForge.EVENT_BUS.addListener(MadnessSounds::onClientTick);
        NeoForge.EVENT_BUS.addListener(HallucinatedEyes::onClientTick);
        NeoForge.EVENT_BUS.addListener(PhantomMonsters::onClientTick);
        NeoForge.EVENT_BUS.addListener(MadnessFog::onRenderFog);
        NeoForge.EVENT_BUS.addListener(MadnessFog::onComputeFogColor);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> {
            ClientFishingSpots.clear();
            ClientMadness.set(0.0F);
            HallucinatedEyes.clear();
            PhantomMonsters.clear();
        });
    }
}
