package com.hhunter.stardredger.registry;

import com.google.common.collect.ImmutableSet;
import com.hhunter.stardredger.StarDredger;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Villager professions and their job sites added by StarDredger.
 *
 * Atributes:
 *     POI_TYPES: Deferred register of points of interest.
 *     PROFESSIONS: Deferred register of villager professions.
 *     DEEP_ANGLER_POI: Job site of the Deep Angler: the abyssal shrine.
 *     DEEP_ANGLER: Lovecraftian fisherman who buys aberrant fish and sells reinforced blocks and calming tea.
 */
public final class ModVillagers {
    public static final DeferredRegister<PoiType> POI_TYPES = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, StarDredger.MOD_ID);
    public static final DeferredRegister<VillagerProfession> PROFESSIONS = DeferredRegister.create(Registries.VILLAGER_PROFESSION, StarDredger.MOD_ID);

    public static final DeferredHolder<PoiType, PoiType> DEEP_ANGLER_POI = POI_TYPES.register("deep_angler",
            () -> new PoiType(ImmutableSet.copyOf(ModBlocks.ABYSSAL_SHRINE.get().getStateDefinition().getPossibleStates()), 1, 1));

    public static final DeferredHolder<VillagerProfession, VillagerProfession> DEEP_ANGLER = PROFESSIONS.register("deep_angler",
            () -> new VillagerProfession("deep_angler",
                    poi -> poi.is(DEEP_ANGLER_POI.getKey()),
                    poi -> poi.is(DEEP_ANGLER_POI.getKey()),
                    ImmutableSet.of(), ImmutableSet.of(), SoundEvents.VILLAGER_WORK_FISHERMAN));

    private ModVillagers() {
    }
}
