package com.hhunter.stardredger.registry;

import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.monster.SeaMonsterEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Entity types added by StarDredger.
 *
 * Atributes:
 *     ENTITY_TYPES: Deferred register of the mod's entity types.
 *     SEA_MONSTER: Night monster that rams ships; sized like an Elder Guardian.
 */
public final class ModEntityTypes {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, StarDredger.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<SeaMonsterEntity>> SEA_MONSTER =
            ENTITY_TYPES.register("sea_monster", () -> EntityType.Builder
                    .of(SeaMonsterEntity::new, MobCategory.MONSTER)
                    .sized(1.9975F, 1.9975F)
                    .eyeHeight(0.99875F)
                    .clientTrackingRange(10)
                    .build(StarDredger.id("sea_monster").toString()));

    private ModEntityTypes() {
    }

    /**
     * Registers the attributes of the mod's living entities.
     *
     * Args:
     *     event: Attribute creation event.
     */
    public static void onCreateAttributes(EntityAttributeCreationEvent event) {
        event.put(SEA_MONSTER.get(), SeaMonsterEntity.createAttributes().build());
    }
}
