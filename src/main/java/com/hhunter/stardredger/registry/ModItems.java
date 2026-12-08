package com.hhunter.stardredger.registry;

import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.economy.CalmingTeaItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Items added by StarDredger.
 *
 * Atributes:
 *     ITEMS: Deferred register of the mod's items.
 *     FISHING_STATION: Block item of the fishing station.
 *     REINFORCED_PLANKS: Block item of the reinforced planks.
 *     ABYSSAL_HULL_PLATING: Block item of the abyssal hull plating.
 *     ABYSSAL_SHRINE: Block item of the abyssal shrine.
 *     CALMING_TEA: Drink that soothes madness.
 *     SURGE_ENGINE: Block item of the surge engine.
 *     WARDING_LANTERN: Block item of the warding lantern.
 *     THREE_EYED_COD: Aberrant cod, caught at night in the ocean, likelier with madness.
 *     HOLLOW_SALMON: Aberrant salmon, same conditions.
 *     WEEPING_ANGELFISH: Aberrant tropical fish, same conditions.
 *     GRINNING_PUFFERFISH: Aberrant pufferfish, same conditions.
 *     LUMPY_SEA_BASS: Aberrant sea bass from Starcatcher, caught where it lives, at night.
 *     FANGED_HERRING: Aberrant deepjaw herring from Starcatcher, caught where it lives, at night.
 *     BROOD_SNAPPER: Aberrant dusktail snapper from Starcatcher, caught where it lives, at night.
 *     CYCLOPEAN_GLIMMERGILL: Aberrant glimmergill from Starcatcher, caught where it lives, at night.
 *     RIDDLED_HERRING: Aberrant ironjaw herring from Starcatcher, caught where it lives, at night.
 *     BLOODSKIN_TUNA: Aberrant redscaled tuna from Starcatcher, caught where it lives, at night.
 *     BARBED_CRYOSPINE: Aberrant cryospine from Starcatcher, caught where it lives, at night.
 *     SHARDBACK_HERRING: Aberrant blue herring from Starcatcher, caught where it lives, at night.
 *     INVERTED_JELLY: Aberrant frostbit jelly from Starcatcher, caught where it lives, at night.
 *     MANY_EYED_TUNA: Aberrant bigeye tuna from Starcatcher, caught where it lives, at night.
 *     MODDED_ABERRANT_FISH: Item of each entry of ModdedAberrantFish, in table order.
 *     SEA_MONSTER_SPAWN_EGG: Spawn egg of the sea monster.
 *     GHOST_SHIP_SPAWN_EGG: Spawn egg of the ghost ship.
 *     LURE_SHIP_SPAWN_EGG: Spawn egg of the lure ship.
 *     LEVIATHAN_SPAWN_EGG: Spawn egg of the leviathan; it passes by without attacking.
 */
public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(StarDredger.MOD_ID);

    public static final DeferredItem<BlockItem> FISHING_STATION = ITEMS.registerSimpleBlockItem(ModBlocks.FISHING_STATION);
    public static final DeferredItem<BlockItem> REINFORCED_PLANKS = ITEMS.registerSimpleBlockItem(ModBlocks.REINFORCED_PLANKS);
    public static final DeferredItem<BlockItem> ABYSSAL_HULL_PLATING = ITEMS.registerSimpleBlockItem(ModBlocks.ABYSSAL_HULL_PLATING);
    public static final DeferredItem<BlockItem> ABYSSAL_SHRINE = ITEMS.registerSimpleBlockItem(ModBlocks.ABYSSAL_SHRINE);
    public static final DeferredItem<BlockItem> SURGE_ENGINE = ITEMS.registerSimpleBlockItem(ModBlocks.SURGE_ENGINE);
    public static final DeferredItem<BlockItem> WARDING_LANTERN = ITEMS.registerSimpleBlockItem(ModBlocks.WARDING_LANTERN);

    public static final DeferredItem<CalmingTeaItem> CALMING_TEA = ITEMS.register("calming_tea",
            () -> new CalmingTeaItem(new Item.Properties().stacksTo(16), 35.0F));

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
    public static final DeferredItem<Item> LUMPY_SEA_BASS = registerAberrantFish("lumpy_sea_bass");
    public static final DeferredItem<Item> FANGED_HERRING = registerAberrantFish("fanged_herring");
    public static final DeferredItem<Item> BROOD_SNAPPER = registerAberrantFish("brood_snapper");
    public static final DeferredItem<Item> CYCLOPEAN_GLIMMERGILL = registerAberrantFish("cyclopean_glimmergill");
    public static final DeferredItem<Item> RIDDLED_HERRING = registerAberrantFish("riddled_herring");
    public static final DeferredItem<Item> BLOODSKIN_TUNA = registerAberrantFish("bloodskin_tuna");
    public static final DeferredItem<Item> BARBED_CRYOSPINE = registerAberrantFish("barbed_cryospine");
    public static final DeferredItem<Item> SHARDBACK_HERRING = registerAberrantFish("shardback_herring");
    public static final DeferredItem<Item> INVERTED_JELLY = registerAberrantFish("inverted_jelly");
    public static final DeferredItem<Item> MANY_EYED_TUNA = registerAberrantFish("many_eyed_tuna");
    // Generated aberrations of Starcatcher's and other fishing mods' fish; only catchable when that mod is loaded.
    private static final Map<ResourceLocation, String> REQUIRED_MOD_BY_ID = new HashMap<>();
    public static final Map<ModdedAberrantFish.Entry, DeferredItem<Item>> MODDED_ABERRANT_FISH = registerModdedAberrantFish();

    public static final DeferredItem<DeferredSpawnEggItem> SEA_MONSTER_SPAWN_EGG = ITEMS.register("sea_monster_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntityTypes.SEA_MONSTER, 0x2B3A4A, 0x7FE0C8, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> GHOST_SHIP_SPAWN_EGG = ITEMS.register("ghost_ship_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntityTypes.GHOST_SHIP, 0x3A3F2E, 0x9EF5E0, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> LURE_SHIP_SPAWN_EGG = ITEMS.register("lure_ship_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntityTypes.LURE_SHIP, 0xE8E4D8, 0x2A3F7A, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> LEVIATHAN_SPAWN_EGG = ITEMS.register("leviathan_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntityTypes.LEVIATHAN, 0x10141C, 0x4B6B7A, new Item.Properties()));

    private ModItems() {
    }

    private static DeferredItem<Item> registerAberrantFish(String name) {
        return ITEMS.registerSimpleItem(name, new Item.Properties().food(ABERRANT_FISH_FOOD));
    }

    private static Map<ModdedAberrantFish.Entry, DeferredItem<Item>> registerModdedAberrantFish() {
        Map<ModdedAberrantFish.Entry, DeferredItem<Item>> items = new LinkedHashMap<>();
        for (ModdedAberrantFish.Entry entry : ModdedAberrantFish.ENTRIES) {
            DeferredItem<Item> item = registerAberrantFish(entry.name());
            items.put(entry, item);
            REQUIRED_MOD_BY_ID.put(item.getId(), entry.requiredModId());
        }
        return Collections.unmodifiableMap(items);
    }

    /**
     * Tells whether an item can be obtained in this game: false only for aberrant fish whose base mod is missing.
     *
     * Args:
     *     item: Item to check.
     *
     * Returns:
     *     True unless the item is a modded aberrant fish and its required mod is not loaded.
     */
    public static boolean isAvailable(Item item) {
        String requiredModId = REQUIRED_MOD_BY_ID.get(BuiltInRegistries.ITEM.getKey(item));
        return requiredModId == null || ModList.get().isLoaded(requiredModId);
    }

    /**
     * Adds the mod's spawn eggs to the vanilla spawn egg tab; everything else lives in the mod's own tab.
     *
     * Args:
     *     event: Creative tab contents event.
     */
    public static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(SEA_MONSTER_SPAWN_EGG);
            event.accept(GHOST_SHIP_SPAWN_EGG);
            event.accept(LURE_SHIP_SPAWN_EGG);
            event.accept(LEVIATHAN_SPAWN_EGG);
        }
    }
}
