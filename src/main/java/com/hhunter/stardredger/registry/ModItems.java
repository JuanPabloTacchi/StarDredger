package com.hhunter.stardredger.registry;

import com.hhunter.stardredger.StarDredger;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Items added by StarDredger.
 *
 * Atributes:
 *     ITEMS: Deferred register of the mod's items.
 *     FISHING_STATION: Block item of the fishing station.
 *     SEA_MONSTER_SPAWN_EGG: Spawn egg of the sea monster.
 */
public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(StarDredger.MOD_ID);

    public static final DeferredItem<BlockItem> FISHING_STATION = ITEMS.registerSimpleBlockItem(ModBlocks.FISHING_STATION);

    public static final DeferredItem<DeferredSpawnEggItem> SEA_MONSTER_SPAWN_EGG = ITEMS.register("sea_monster_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntityTypes.SEA_MONSTER, 0x2B3A4A, 0x7FE0C8, new Item.Properties()));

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
        } else if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(SEA_MONSTER_SPAWN_EGG);
        }
    }
}
