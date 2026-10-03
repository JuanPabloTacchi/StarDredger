package com.hhunter.stardredger.registry;

import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.shipfishing.FishingStationBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Blocks added by StarDredger.
 *
 * Atributes:
 *     BLOCKS: Deferred register of the mod's blocks.
 *     FISHING_STATION: Ship block that fishes over fishing spots with a stored rod.
 */
public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(StarDredger.MOD_ID);

    public static final DeferredBlock<FishingStationBlock> FISHING_STATION = BLOCKS.register("fishing_station",
            () -> new FishingStationBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.5F)
                    .sound(SoundType.WOOD)));

    private ModBlocks() {
    }
}
