package com.hhunter.stardredger.monster;

import com.hhunter.stardredger.StarDredgerConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Sea monster that hunts players' ships and rams them. Not spawned naturally: kept as the base for
 * later monsters and available through its spawn egg.
 *
 * Placeholder built on the Elder Guardian: it reuses its model and movement but drops its laser,
 * mining fatigue curse and home restriction.
 */
public class SeaMonsterEntity extends ElderGuardian implements Banishable {
    private final ShipHunterRetreat retreat = new ShipHunterRetreat();

    /**
     * Creates the monster.
     *
     * Args:
     *     entityType: Registered type of the monster.
     *     level: Level the monster is in.
     */
    public SeaMonsterEntity(EntityType<? extends SeaMonsterEntity> entityType, Level level) {
        super(entityType, level);
    }

    /**
     * Returns:
     *     Attributes of the monster.
     */
    public static AttributeSupplier.Builder createAttributes() {
        return ElderGuardian.createAttributes()
                .add(Attributes.MAX_HEALTH, 100.0)
                .add(Attributes.FOLLOW_RANGE, 96.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new RamShipGoal(this, ShipHunterMovement.navigation(this),
                StarDredgerConfig.MONSTER_GIVE_UP_DISTANCE::get, StarDredgerConfig.MONSTER_BLOCKS_PER_HIT::get, 1.8));
        goalSelector.addGoal(7, new RandomSwimmingGoal(this, 1.0, 80));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 12.0F));
        goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    @Override
    protected void customServerAiStep() {
        // Skips the Elder Guardian's mining fatigue and home restriction on purpose.
        if (tickCount % ShipHunterRetreat.CHECK_INTERVAL_TICKS == 0 && retreat.shouldLeave(this)) banish();
    }

    // Sinks into the depths: a burst of bubbles, then the monster is gone.
    @Override
    public void banish() {
        if (level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, getX(), getY(), getZ(), 40,
                    getBbWidth() / 2, getBbHeight() / 2, getBbWidth() / 2, 0.1);
        }
        discard();
    }
}
