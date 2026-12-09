package com.hhunter.stardredger.client;

import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.client.model.AberrantFishModel;
import com.hhunter.stardredger.registry.ModItems;
import com.mojang.blaze3d.platform.NativeImage;
import com.wdiscute.starcatcher.fishentity.FishRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

/**
 * Gives every aberrant fish a 3D model in Starcatcher's aquariums, displays, plaques and fish entities.
 *
 * Starcatcher draws a fish with the model it maps to the fish's item and the texture
 * starcatcher:textures/entity/fishes/(item path).png, so each aberrant fish ships a texture there and gets an
 * AberrantFishModel built from it.
 */
public final class AberrantFishModels {
    private AberrantFishModels() {
    }

    /**
     * Adds a model for each aberrant fish to Starcatcher's fish model map, after every resource reload.
     *
     * Args:
     *     event: Fired once entity renderers are (re)created, with the baked entity models.
     */
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        // Fill Starcatcher's own models first: the map is only filled while it is empty.
        FishRenderer.createMap(event.getEntityModels());
        int added = 0;
        for (DeferredHolder<Item, ? extends Item> holder : ModItems.ITEMS.getEntries()) {
            String path = holder.getId().getPath();
            ResourceLocation texture = ResourceLocation.fromNamespaceAndPath("starcatcher", "textures/entity/fishes/" + path + ".png");
            Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(texture);
            if (resource.isEmpty()) {
                continue;
            }
            try (InputStream stream = resource.get().open(); NativeImage image = NativeImage.read(stream)) {
                AberrantFishModel model = AberrantFishModel.fromTexture(image, (path.hashCode() & 0xFFFF) / 1000.0F);
                if (model != null) {
                    FishRenderer.map.put(holder.get(), model);
                    added++;
                }
            } catch (IOException | IllegalArgumentException e) {
                StarDredger.LOGGER.warn("Could not build the 3D model of {}", holder.getId(), e);
            }
        }
        StarDredger.LOGGER.debug("Added {} aberrant fish models", added);
    }
}
