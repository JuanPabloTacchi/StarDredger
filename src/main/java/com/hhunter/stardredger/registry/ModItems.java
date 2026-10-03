package com.hhunter.stardredger.registry;

import com.hhunter.stardredger.StarDredger;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Items added by StarDredger.
 *
 * Atributes:
 *     ITEMS: Deferred register of the mod's items.
 *     FISHING_STATION: Block item of the fishing station.
 */
public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(StarDredger.MOD_ID);

    public static final DeferredItem<BlockItem> FISHING_STATION = ITEMS.registerSimpleBlockItem(ModBlocks.FISHING_STATION);

    private ModItems() {
    }

    /**
     * Adds the mod's items to the vanilla creative tabs.
     *
     * Args:
     *     event: Creative tab contents event.
     */
    public static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(FISHING_STATION);
        }
    }
}
