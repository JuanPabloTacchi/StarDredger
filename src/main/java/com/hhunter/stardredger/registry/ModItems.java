package com.hhunter.stardredger.registry;

import com.hhunter.stardredger.StarDredger;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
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
 *     THREE_EYED_COD: Aberrant cod, caught at night in the ocean, likelier with madness.
 *     HOLLOW_SALMON: Aberrant salmon, same conditions.
 *     WEEPING_ANGELFISH: Aberrant tropical fish, same conditions.
 *     GRINNING_PUFFERFISH: Aberrant pufferfish, same conditions.
 *     SEA_MONSTER_SPAWN_EGG: Spawn egg of the sea monster.
 *     GHOST_SHIP_SPAWN_EGG: Spawn egg of the ghost ship.
 *     LEVIATHAN_SPAWN_EGG: Spawn egg of the leviathan; it passes by without attacking.
 */
public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(StarDredger.MOD_ID);

    public static final DeferredItem<BlockItem> FISHING_STATION = ITEMS.registerSimpleBlockItem(ModBlocks.FISHING_STATION);

    // Raw aberrant fish: barely nourishing and nauseating.
    private static final FoodProperties ABERRANT_FISH_FOOD = new FoodProperties.Builder()
            .nutrition(2)
            .saturationModifier(0.1F)
            .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 200), 0.8F)
            .build();

    public static final DeferredItem<Item> THREE_EYED_COD = registerAberrantFish("three_eyed_cod");
    public static final DeferredItem<Item> HOLLOW_SALMON = registerAberrantFish("hollow_salmon");
    public static final DeferredItem<Item> WEEPING_ANGELFISH = registerAberrantFish("weeping_angelfish");
    public static final DeferredItem<Item> GRINNING_PUFFERFISH = registerAberrantFish("grinning_pufferfish");

    public static final DeferredItem<DeferredSpawnEggItem> SEA_MONSTER_SPAWN_EGG = ITEMS.register("sea_monster_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntityTypes.SEA_MONSTER, 0x2B3A4A, 0x7FE0C8, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> GHOST_SHIP_SPAWN_EGG = ITEMS.register("ghost_ship_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntityTypes.GHOST_SHIP, 0x3A3F2E, 0x9EF5E0, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> LEVIATHAN_SPAWN_EGG = ITEMS.register("leviathan_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntityTypes.LEVIATHAN, 0x10141C, 0x4B6B7A, new Item.Properties()));

    private ModItems() {
    }

    private static DeferredItem<Item> registerAberrantFish(String name) {
        return ITEMS.registerSimpleItem(name, new Item.Properties().food(ABERRANT_FISH_FOOD));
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
        } else if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(THREE_EYED_COD);
            event.accept(HOLLOW_SALMON);
            event.accept(WEEPING_ANGELFISH);
            event.accept(GRINNING_PUFFERFISH);
        } else if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(SEA_MONSTER_SPAWN_EGG);
            event.accept(GHOST_SHIP_SPAWN_EGG);
            event.accept(LEVIATHAN_SPAWN_EGG);
        }
    }
}
