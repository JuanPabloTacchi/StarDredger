package com.hhunter.stardredger.registry;

import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.hallucination.PhantomRockEntity;
import com.hhunter.stardredger.monster.GhostShipEntity;
import com.hhunter.stardredger.monster.LeviathanEntity;
import com.hhunter.stardredger.monster.LureShipEntity;
import com.hhunter.stardredger.monster.TentacleEntity;
import com.hhunter.stardredger.monster.SeaMonsterEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Entity types added by StarDredger.
 *
 * Atributes:
 *     ENTITY_TYPES: Deferred register of the mod's entity types.
 *     SEA_MONSTER: Monster that rams ships; sized like an Elder Guardian.
 *     GHOST_SHIP: Rare night sighting of a ghost ship that fades away when approached.
 *     LURE_SHIP: Fishing boat that is the lure of an abyssal angler, which rams players' ships.
 *     LEVIATHAN: Gigantic creature that passes by in the deep ocean and rarely charges ships.
 *     TENTACLE: Tentacle that grips and slams a maddened player's ship.
 *     PHANTOM_ROCK: Hallucinated rock only its player sees, which still damages their ship.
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

    public static final DeferredHolder<EntityType<?>, EntityType<GhostShipEntity>> GHOST_SHIP =
            ENTITY_TYPES.register("ghost_ship", () -> EntityType.Builder
                    .of(GhostShipEntity::new, MobCategory.MONSTER)
                    .sized(5.0F, 3.0F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build(StarDredger.id("ghost_ship").toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<LureShipEntity>> LURE_SHIP =
            ENTITY_TYPES.register("lure_ship", () -> EntityType.Builder
                    .of(LureShipEntity::new, MobCategory.MONSTER)
                    .sized(5.0F, 3.0F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build(StarDredger.id("lure_ship").toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<LeviathanEntity>> LEVIATHAN =
            ENTITY_TYPES.register("leviathan", () -> EntityType.Builder
                    .of(LeviathanEntity::new, MobCategory.MONSTER)
                    .sized(12.0F, 8.0F)
                    .eyeHeight(4.0F)
                    .fireImmune()
                    .clientTrackingRange(16)
                    .updateInterval(2)
                    .build(StarDredger.id("leviathan").toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<TentacleEntity>> TENTACLE =
            ENTITY_TYPES.register("tentacle", () -> EntityType.Builder
                    .<TentacleEntity>of(TentacleEntity::new, MobCategory.MISC)
                    .sized(1.5F, 8.0F)
                    .noSave()
                    .noSummon()
                    .fireImmune()
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .build(StarDredger.id("tentacle").toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<PhantomRockEntity>> PHANTOM_ROCK =
            ENTITY_TYPES.register("phantom_rock", () -> EntityType.Builder
                    .<PhantomRockEntity>of(PhantomRockEntity::new, MobCategory.MISC)
                    .sized(2.6F, 7.0F)
                    .noSave()
                    .noSummon()
                    .fireImmune()
                    .clientTrackingRange(8)
                    .updateInterval(20)
                    .build(StarDredger.id("phantom_rock").toString()));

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
        event.put(GHOST_SHIP.get(), GhostShipEntity.createAttributes().build());
        event.put(LURE_SHIP.get(), LureShipEntity.createAttributes().build());
        event.put(LEVIATHAN.get(), SeaMonsterEntity.createAttributes().add(Attributes.MAX_HEALTH, 1000.0).build());
    }
}
