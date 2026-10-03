package com.hhunter.stardredger.monster;

import com.hhunter.stardredger.StarDredgerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Ghost ship drawn by madness. It appears far away and drifts, watching; when a player's ship
 * comes close it glides after it on the surface and rams it. Cannot be harmed by normal means.
 */
public class GhostShipEntity extends Monster implements Banishable {
    // Blocks per tick at full speed.
    private static final double GLIDE_SPEED = 0.35;
    private static final float MAX_TURN_PER_TICK = 6.0F;
    // How deep the hull sits in the water.
    private static final double DRAFT = 0.3;

    private final ShipHunterRetreat retreat = new ShipHunterRetreat();
    private Vec3 glideTarget;
    private double glideSpeed;

    /**
     * Creates the ghost ship.
     *
     * Args:
     *     entityType: Registered type of the ghost ship.
     *     level: Level the ghost ship is in.
     */
    public GhostShipEntity(EntityType<? extends GhostShipEntity> entityType, Level level) {
        super(entityType, level);
        setNoGravity(true);
        noPhysics = true;
    }

    /**
     * Returns:
     *     Attributes of the ghost ship.
     */
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 100.0)
                .add(Attributes.FOLLOW_RANGE, 96.0);
    }

    @Override
    protected void registerGoals() {
        ShipHunterMovement glide = new ShipHunterMovement() {
            @Override
            public void moveTowards(Vec3 aim, double speed) {
                glideTarget = aim;
                glideSpeed = GLIDE_SPEED * speed;
            }

            @Override
            public void stop() {
                glideTarget = null;
            }
        };
        goalSelector.addGoal(1, new RamShipGoal(this, glide, StarDredgerConfig.GHOST_SHIP_ENGAGE_RANGE::get,
                StarDredgerConfig.MONSTER_BLOCKS_PER_HIT::get, 1.0));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            spawnGhostlyParticles();
            return;
        }
        glide();
    }

    // Turns towards the target and sails forward, riding the water surface.
    private void glide() {
        float yaw = getYRot();
        double step = 0.0;
        if (glideTarget != null) {
            double dx = glideTarget.x - getX();
            double dz = glideTarget.z - getZ();
            float targetYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
            yaw = Mth.approachDegrees(yaw, targetYaw, MAX_TURN_PER_TICK);
            step = Math.min(glideSpeed, Math.sqrt(dx * dx + dz * dz));
        } else {
            Player watched = ShipTargets.closestPlayerOnShip(this, StarDredgerConfig.MONSTER_GIVE_UP_DISTANCE.get());
            if (watched != null) {
                float towardsPlayer = (float) (Mth.atan2(watched.getZ() - getZ(), watched.getX() - getX()) * Mth.RAD_TO_DEG) - 90.0F;
                yaw = Mth.approachDegrees(yaw, towardsPlayer, MAX_TURN_PER_TICK / 4);
            }
        }

        double radians = Math.toRadians(yaw);
        double x = getX() - Math.sin(radians) * step;
        double z = getZ() + Math.cos(radians) * step;
        setPos(x, surfaceY(x, z), z);
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
    }

    // Rides the water surface; keeps its height over land or unloaded chunks.
    private double surfaceY(double x, double z) {
        int blockX = Mth.floor(x);
        int blockZ = Mth.floor(z);
        if (!level().hasChunkAt(new BlockPos(blockX, 0, blockZ))) return getY();
        BlockPos surface = new BlockPos(blockX, level().getHeight(Heightmap.Types.WORLD_SURFACE, blockX, blockZ) - 1, blockZ);
        if (!level().getFluidState(surface).is(FluidTags.WATER)) return getY();
        return surface.getY() + 1 - DRAFT;
    }

    private void spawnGhostlyParticles() {
        if (random.nextInt(4) != 0) return;
        double x = getX() + (random.nextDouble() - 0.5) * getBbWidth();
        double z = getZ() + (random.nextDouble() - 0.5) * getBbWidth();
        level().addParticle(ParticleTypes.SOUL, x, getY() + random.nextDouble() * getBbHeight(), z, 0, 0.03, 0);
    }

    @Override
    protected void customServerAiStep() {
        if (tickCount % ShipHunterRetreat.CHECK_INTERVAL_TICKS == 0 && retreat.shouldLeave(this)) banish();
    }

    // Dissolves into wandering souls, then the ghost ship is gone.
    @Override
    public void banish() {
        if (level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SOUL, getX(), getY() + getBbHeight() / 2, getZ(), 50,
                    getBbWidth() / 2, getBbHeight() / 2, getBbWidth() / 2, 0.05);
            level.playSound(null, blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.HOSTILE, 2.0F, 0.5F);
        }
        discard();
    }

    @Override
    public void travel(Vec3 travelVector) {
        // Movement is driven by glide(); vanilla physics would sink or push it.
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BELL_RESONATE;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    @Override
    protected float getSoundVolume() {
        return 2.0F;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.SOUL_ESCAPE.value();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SOUL_ESCAPE.value();
    }
}
