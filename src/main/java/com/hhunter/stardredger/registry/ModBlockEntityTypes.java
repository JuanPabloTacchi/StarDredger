package com.hhunter.stardredger.registry;

import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.shipfishing.FishingStationBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Block entity types added by StarDredger.
 *
 * Atributes:
 *     BLOCK_ENTITY_TYPES: Deferred register of the mod's block entity types.
 *     FISHING_STATION: Block entity of the fishing station, holding its rod.
 */
public final class ModBlockEntityTypes {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, StarDredger.MOD_ID);

    @SuppressWarnings("DataFlowIssue") // Data fixer type is unused by mods and may be null.
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FishingStationBlockEntity>> FISHING_STATION =
            BLOCK_ENTITY_TYPES.register("fishing_station", () -> BlockEntityType.Builder
                    .of(FishingStationBlockEntity::new, ModBlocks.FISHING_STATION.get())
                    .build(null));

    private ModBlockEntityTypes() {
    }
}
