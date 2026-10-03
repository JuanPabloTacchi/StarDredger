package com.hhunter.stardredger.powers;

import com.hhunter.stardredger.StarDredgerConfig;
import com.hhunter.stardredger.madness.Madness;
import com.hhunter.stardredger.registry.ModBlockEntityTypes;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Block entity of a surge engine: for a few seconds pushes its ship forward along the way it is
 * already going, at the price of the firing player's sanity.
 */
public class SurgeEngineBlockEntity extends BlockEntity {
    private static final String ACTIVE_TICKS_KEY = "active_ticks";
    private static final String COOLDOWN_TICKS_KEY = "cooldown_ticks";
    // Speed added per tick while below the surge speed, in blocks per second.
    private static final double ACCELERATION = 0.5;
    // The ship must already move at least this fast for a heading to exist, in blocks per second.
    private static final double MIN_HEADING_SPEED = 1.0;

    // Loaded server-side engines, so the surge keybind can find the one on the player's ship.
    private static final Set<SurgeEngineBlockEntity> LOADED_SERVER_ENGINES = ConcurrentHashMap.newKeySet();

    private int activeTicks;
    private int cooldownTicks;
    private final Vector3d heading = new Vector3d();

    /**
     * Creates the block entity.
     *
     * Args:
     *     pos: Position of the engine.
     *     state: Block state of the engine.
     */
    public SurgeEngineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.SURGE_ENGINE.get(), pos, state);
    }

    /**
     * Returns:
     *     Read-only view of the engines currently loaded on the server.
     */
    public static Set<SurgeEngineBlockEntity> loadedServerEngines() {
        return Collections.unmodifiableSet(LOADED_SERVER_ENGINES);
    }

    /**
     * Fires the engine if it is ready, its ship is moving and it is aboard a ship; tells the player why not otherwise.
     *
     * Args:
     *     player: Player firing the engine, who pays the madness cost.
     */
    public void tryFire(ServerPlayer player) {
        if (activeTicks > 0) return;
        if (cooldownTicks > 0) {
            player.displayClientMessage(Component.translatable("message.stardredger.surge.cooldown", (cooldownTicks + 19) / 20), true);
            return;
        }
        RigidBodyHandle body = shipBody();
        if (body == null) {
            player.displayClientMessage(Component.translatable("message.stardredger.surge.not_on_ship"), true);
            return;
        }
        Vector3d velocity = body.getLinearVelocity(new Vector3d());
        velocity.y = 0;
        if (velocity.length() < MIN_HEADING_SPEED) {
            player.displayClientMessage(Component.translatable("message.stardredger.surge.not_moving"), true);
            return;
        }

        heading.set(velocity).normalize();
        activeTicks = StarDredgerConfig.SURGE_DURATION.get();
        cooldownTicks = StarDredgerConfig.SURGE_COOLDOWN.get();
        Madness.set(player, Madness.get(player) + StarDredgerConfig.SURGE_MADNESS_COST.get().floatValue());
        level.playSound(null, worldPosition, SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.BLOCKS, 1.5F, 0.8F);
        setChanged();
    }

    /**
     * Pushes the ship while active and counts down the cooldown; runs every server tick.
     *
     * Args:
     *     level: Level of the engine.
     *     pos: Position of the engine.
     *     state: Block state of the engine.
     *     engine: The engine itself.
     */
    public static void serverTick(Level level, BlockPos pos, BlockState state, SurgeEngineBlockEntity engine) {
        if (engine.cooldownTicks > 0) engine.cooldownTicks--;
        if (engine.activeTicks <= 0) return;
        engine.activeTicks--;
        engine.setChanged();

        RigidBodyHandle body = engine.shipBody();
        if (body == null) {
            engine.activeTicks = 0;
            return;
        }

        Vector3d velocity = body.getLinearVelocity(new Vector3d());
        Vector3d horizontal = new Vector3d(velocity.x, 0, velocity.z);
        // Follow the ship as it turns; keep the last heading while it is too slow to have one.
        if (horizontal.length() >= MIN_HEADING_SPEED) engine.heading.set(horizontal).normalize();

        double speedAlongHeading = horizontal.dot(engine.heading);
        double missing = StarDredgerConfig.SURGE_SPEED.get() - speedAlongHeading;
        if (missing > 0) {
            body.addLinearAndAngularVelocity(new Vector3d(engine.heading).mul(Math.min(ACCELERATION, missing)), new Vector3d());
        }

        if (level instanceof ServerLevel serverLevel && engine.activeTicks % 2 == 0) {
            Vec3 center = Sable.HELPER.projectOutOfSubLevel(serverLevel, pos.getCenter());
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, center.x, center.y + 0.5, center.z, 4, 0.3, 0.2, 0.3, 0.02);
        }
    }

    private RigidBodyHandle shipBody() {
        if (level == null) return null;
        SubLevel ship = Sable.HELPER.getContaining(this);
        return ship instanceof ServerSubLevel serverShip ? RigidBodyHandle.of(serverShip) : null;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) LOADED_SERVER_ENGINES.add(this);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        LOADED_SERVER_ENGINES.remove(this);
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        LOADED_SERVER_ENGINES.remove(this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt(ACTIVE_TICKS_KEY, activeTicks);
        tag.putInt(COOLDOWN_TICKS_KEY, cooldownTicks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        activeTicks = tag.getInt(ACTIVE_TICKS_KEY);
        cooldownTicks = tag.getInt(COOLDOWN_TICKS_KEY);
    }
}
