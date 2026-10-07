package com.hhunter.stardredger.monster;

import com.hhunter.stardredger.StarDredgerConfig;
import com.hhunter.stardredger.registry.ModEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Gigantic sea creature glimpsed in the deep ocean. It crosses the horizon in front of a player's
 * ship, its back breaking the surface, then dives and is gone. Rarely, it turns and charges the
 * ship instead, tearing a huge hole in it with a single hit. Cannot be harmed by normal means.
 *
 * Around thirty blocks long; swims deep enough that only its towering spined sail breaks the
 * surface while it passes.
 */
public class LeviathanEntity extends ElderGuardian implements Banishable {
    private static final double PASS_SPEED = 0.25;
    private static final double CHARGE_SPEED = 0.6;
    private static final double DIVE_SPEED = 0.12;
    private static final int PASS_DURATION_TICKS = 1200;
    private static final int CHARGE_DELAY_TICKS = 200;
    private static final int CHARGE_DURATION_TICKS = 600;
    private static final int DIVE_DURATION_TICKS = 80;
    private static final float MAX_TURN_PER_TICK = 3.0F;
    // While passing, the back rises close to the surface and sinks again in a slow wave.
    private static final double MEAN_DEPTH = 10.0;
    private static final double DEPTH_SWING = 3.0;
    private static final double DEPTH_WAVE_SPEED = 0.03;
    // How far the bellow of a leviathan carries: volume 12 is heard up to 192 blocks away.
    private static final float CALL_VOLUME = 12.0F;
    private static final float CALL_PITCH = 0.35F;

    private enum Phase { PASSING, CHARGING, DIVING }

    private Phase phase = Phase.PASSING;
    private int phaseTicks;
    private Vec3 heading = new Vec3(1, 0, 0);
    private boolean aggressive;
    private RamShipGoal ramGoal;
    private Vec3 chargeTarget;

    /**
     * Creates the leviathan; used by the entity type on both sides.
     *
     * Args:
     *     entityType: Registered type of the leviathan.
     *     level: Level the leviathan is in.
     */
    public LeviathanEntity(EntityType<? extends LeviathanEntity> entityType, Level level) {
        super(entityType, level);
        setNoGravity(true);
        noPhysics = true;
    }

    /**
     * Creates a leviathan that crosses the sea along a heading.
     *
     * Args:
     *     level: Level to place the leviathan in.
     *     pos: Starting position.
     *     heading: Horizontal direction it swims along.
     *     aggressive: Whether it will turn and charge the closest ship.
     *
     * Returns:
     *     The leviathan, not yet added to the level.
     */
    public static LeviathanEntity create(ServerLevel level, Vec3 pos, Vec3 heading, boolean aggressive) {
        LeviathanEntity leviathan = new LeviathanEntity(ModEntityTypes.LEVIATHAN.get(), level);
        leviathan.heading = new Vec3(heading.x, 0, heading.z).normalize();
        leviathan.aggressive = aggressive;
        float yaw = (float) (Mth.atan2(leviathan.heading.z, leviathan.heading.x) * Mth.RAD_TO_DEG) - 90.0F;
        leviathan.moveTo(pos.x, pos.y, pos.z, yaw, 0.0F);
        leviathan.yBodyRot = yaw;
        leviathan.yHeadRot = yaw;
        return leviathan;
    }

    @Override
    protected void registerGoals() {
        // No default goals: it follows its own script, and only gains a ram goal when it charges.
    }

    @Override
    protected void customServerAiStep() {
        phaseTicks++;
        if (phaseTicks == 1 || phaseTicks % 300 == 0) bellow();

        switch (phase) {
            case PASSING -> pass();
            case CHARGING -> charge();
            case DIVING -> dive();
        }
    }

    private void pass() {
        double depth = MEAN_DEPTH + Math.sin(phaseTicks * DEPTH_WAVE_SPEED) * DEPTH_SWING;
        Vec3 next = position().add(heading.scale(PASS_SPEED));
        swimTo(next.x, surfaceY(next.x, next.z) - depth, next.z, PASS_SPEED);

        if (aggressive && phaseTicks >= CHARGE_DELAY_TICKS) startCharge();
        else if (phaseTicks >= PASS_DURATION_TICKS) startPhase(Phase.DIVING);
    }

    private void startCharge() {
        ShipHunterMovement lunge = new ShipHunterMovement() {
            @Override
            public void moveTowards(Vec3 aim, double speed) {
                chargeTarget = aim;
            }

            @Override
            public void stop() {
                chargeTarget = null;
            }
        };
        double engageRange = StarDredgerConfig.MONSTER_GIVE_UP_DISTANCE.get() * 3.0;
        ramGoal = new RamShipGoal(this, lunge, () -> engageRange, StarDredgerConfig.LEVIATHAN_BLOCKS_PER_HIT::get, 1.0);
        goalSelector.addGoal(1, ramGoal);
        startPhase(Phase.CHARGING);
    }

    private void charge() {
        if (chargeTarget != null) {
            Vec3 toTarget = chargeTarget.subtract(position());
            double step = Math.min(CHARGE_SPEED, toTarget.length());
            Vec3 next = position().add(toTarget.normalize().scale(step));
            swimTo(next.x, next.y, next.z, CHARGE_SPEED);
            heading = new Vec3(toTarget.x, 0, toTarget.z).normalize();
        }

        // One devastating hit is enough; it also gives up if it never reaches the ship.
        if (ramGoal.rams() > 0 || phaseTicks >= CHARGE_DURATION_TICKS) {
            goalSelector.removeGoal(ramGoal);
            startPhase(Phase.DIVING);
        }
    }

    private void dive() {
        Vec3 next = position().add(heading.scale(PASS_SPEED));
        swimTo(next.x, getY() - DIVE_SPEED, next.z, PASS_SPEED);
        if (phaseTicks >= DIVE_DURATION_TICKS) discard();
    }

    // Abandons any charge and dives away.
    @Override
    public void banish() {
        if (phase == Phase.DIVING) return;
        if (ramGoal != null) goalSelector.removeGoal(ramGoal);
        startPhase(Phase.DIVING);
    }

    private void startPhase(Phase next) {
        phase = next;
        phaseTicks = 0;
    }

    // Moves to a point, turning the body gradually towards the direction of travel.
    private void swimTo(double x, double y, double z, double speed) {
        double dx = x - getX();
        double dz = z - getZ();
        if (dx * dx + dz * dz > 1.0E-4) {
            float targetYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
            float yaw = Mth.approachDegrees(getYRot(), targetYaw, MAX_TURN_PER_TICK);
            setYRot(yaw);
            yBodyRot = yaw;
            yHeadRot = yaw;
        }
        setXRot((float) Mth.clamp(-(y - getY()) / speed * 30.0, -30.0, 30.0));
        setPos(x, y, z);
    }

    private double surfaceY(double x, double z) {
        int blockX = Mth.floor(x);
        int blockZ = Mth.floor(z);
        if (!level().hasChunkAt(new BlockPos(blockX, 0, blockZ))) return getY() + MEAN_DEPTH;
        BlockPos surface = new BlockPos(blockX, level().getHeight(Heightmap.Types.WORLD_SURFACE, blockX, blockZ) - 1, blockZ);
        if (!level().getFluidState(surface).is(FluidTags.WATER)) return getY() + MEAN_DEPTH;
        return surface.getY() + 1;
    }

    private void bellow() {
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.ELDER_GUARDIAN_AMBIENT, SoundSource.HOSTILE, CALL_VOLUME, CALL_PITCH);
    }

    @Override
    public void travel(Vec3 travelVector) {
        // Movement is scripted in customServerAiStep; vanilla swimming would fight it.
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
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }
}
