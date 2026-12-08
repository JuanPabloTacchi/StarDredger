package com.hhunter.stardredger.registry;

import com.hhunter.stardredger.StarDredger;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Creative mode tabs added by StarDredger.
 *
 * Atributes:
 *     CREATIVE_TABS: Deferred register of the mod's creative tabs.
 *     STARDREDGER: Tab with every StarDredger item, grouped by use.
 */
public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, StarDredger.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> STARDREDGER = CREATIVE_TABS.register("stardredger",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.stardredger"))
                    .icon(() -> new ItemStack(ModItems.THREE_EYED_COD.get()))
                    .displayItems((parameters, output) -> {
                        // Ship equipment.
                        output.accept(ModItems.FISHING_STATION);
                        output.accept(ModItems.SURGE_ENGINE);
                        output.accept(ModItems.WARDING_LANTERN);
                        output.accept(ModItems.REINFORCED_PLANKS);
                        output.accept(ModItems.ABYSSAL_HULL_PLATING);
                        // Trade.
                        output.accept(ModItems.ABYSSAL_SHRINE);
                        output.accept(ModItems.CALMING_TEA);
                        // Aberrant fish.
                        output.accept(ModItems.THREE_EYED_COD);
                        output.accept(ModItems.HOLLOW_SALMON);
                        output.accept(ModItems.WEEPING_ANGELFISH);
                        output.accept(ModItems.GRINNING_PUFFERFISH);
                        output.accept(ModItems.LUMPY_SEA_BASS);
                        output.accept(ModItems.FANGED_HERRING);
                        output.accept(ModItems.BROOD_SNAPPER);
                        output.accept(ModItems.CYCLOPEAN_GLIMMERGILL);
                        output.accept(ModItems.RIDDLED_HERRING);
                        output.accept(ModItems.BLOODSKIN_TUNA);
                        output.accept(ModItems.BARBED_CRYOSPINE);
                        output.accept(ModItems.SHARDBACK_HERRING);
                        output.accept(ModItems.INVERTED_JELLY);
                        output.accept(ModItems.MANY_EYED_TUNA);
                        // Aberrant fish of other fishing mods, shown only when that mod is loaded.
                        ModItems.ITEMS.getEntries().stream()
                                .filter(item -> ModItems.MODDED_ABERRANT_FISH.containsKey(item.getId()))
                                .filter(item -> ModItems.isAvailable(item.get()))
                                .forEach(item -> output.accept(item.get()));
                        // Sea threats.
                        output.accept(ModItems.LURE_SHIP_SPAWN_EGG);
                        output.accept(ModItems.GHOST_SHIP_SPAWN_EGG);
                        output.accept(ModItems.LEVIATHAN_SPAWN_EGG);
                        output.accept(ModItems.SEA_MONSTER_SPAWN_EGG);
                    })
                    .build());

    private ModCreativeTabs() {
    }
}
