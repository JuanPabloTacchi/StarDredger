package com.hhunter.stardredger.registry;

import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.economy.ReinforcedBlock;
import com.hhunter.stardredger.powers.SurgeEngineBlock;
import com.hhunter.stardredger.powers.WardingLanternBlock;
import com.hhunter.stardredger.shipfishing.FishingStationBlock;
import net.minecraft.world.level.block.Block;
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
 *     REINFORCED_PLANKS: Ship planks that take 3 hits from sea threats.
 *     ABYSSAL_HULL_PLATING: Ship plating that takes 6 hits from sea threats.
 *     ABYSSAL_SHRINE: Job site of the Deep Angler villager.
 *     SURGE_ENGINE: Ship block that pushes the ship forward for a while, costing madness.
 *     WARDING_LANTERN: Block that banishes sea threats around it while lit, then recharges.
 */
public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(StarDredger.MOD_ID);

    public static final DeferredBlock<FishingStationBlock> FISHING_STATION = BLOCKS.register("fishing_station",
            () -> new FishingStationBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.0F)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .sound(SoundType.METAL)));

    public static final DeferredBlock<ReinforcedBlock> REINFORCED_PLANKS = BLOCKS.register("reinforced_planks",
            () -> new ReinforcedBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(3.0F, 12.0F)
                    .sound(SoundType.WOOD), 3));

    public static final DeferredBlock<ReinforcedBlock> ABYSSAL_HULL_PLATING = BLOCKS.register("abyssal_hull_plating",
            () -> new ReinforcedBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(5.0F, 24.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL), ReinforcedBlock.MAX_SUPPORTED_INTEGRITY));

    public static final DeferredBlock<Block> ABYSSAL_SHRINE = BLOCKS.registerSimpleBlock("abyssal_shrine",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(3.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 7)
                    .sound(SoundType.STONE));

    public static final DeferredBlock<SurgeEngineBlock> SURGE_ENGINE = BLOCKS.register("surge_engine",
            () -> new SurgeEngineBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));

    public static final DeferredBlock<WardingLanternBlock> WARDING_LANTERN = BLOCKS.register("warding_lantern",
            () -> new WardingLanternBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIAMOND)
                    .strength(2.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(WardingLanternBlock::lightLevel)
                    .sound(SoundType.GLASS)));

    private ModBlocks() {
    }
}
