package com.hhunter.stardredger.client.model;

import com.hhunter.stardredger.StarDredger;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Model layers of StarDredger's creatures.
 *
 * Atributes:
 *     TENTACLE: Layer of the tentacle model.
 *     LEVIATHAN: Layer of the leviathan model, also used by the sea monster.
 *     ANGLER: Layer of the abyssal angler hiding under the lure ship.
 */
public final class ModModelLayers {
    public static final ModelLayerLocation TENTACLE = new ModelLayerLocation(StarDredger.id("tentacle"), "main");
    public static final ModelLayerLocation LEVIATHAN = new ModelLayerLocation(StarDredger.id("leviathan"), "main");
    public static final ModelLayerLocation ANGLER = new ModelLayerLocation(StarDredger.id("angler"), "main");

    private ModModelLayers() {
    }

    /**
     * Registers the layer definitions.
     *
     * Args:
     *     event: Layer definition registration event.
     */
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(TENTACLE, TentacleModel::createBodyLayer);
        event.registerLayerDefinition(LEVIATHAN, LeviathanModel::createBodyLayer);
        event.registerLayerDefinition(ANGLER, AnglerModel::createBodyLayer);
    }
}
