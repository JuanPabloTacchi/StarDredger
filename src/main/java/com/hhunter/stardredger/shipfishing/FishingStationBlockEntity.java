package com.hhunter.stardredger.shipfishing;

import com.hhunter.stardredger.registry.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Block entity of a fishing station: stores the Starcatcher rod used to fish from the ship.
 *
 * Atributes:
 *     rod: Stored rod, or empty. Fishing mutates it in place (bait, durability).
 */
public class FishingStationBlockEntity extends BlockEntity {
    private static final String ROD_KEY = "rod";

    // Loaded server-side stations, so the helm keybind can find the one on the player's ship.
    private static final Set<FishingStationBlockEntity> LOADED_SERVER_STATIONS = ConcurrentHashMap.newKeySet();

    private ItemStack rod = ItemStack.EMPTY;

    /**
     * Creates the block entity.
     *
     * Args:
     *     pos: Position of the station block.
     *     state: Block state of the station.
     */
    public FishingStationBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.FISHING_STATION.get(), pos, state);
    }

    /**
     * Returns:
     *     Read-only view of the stations currently loaded on the server.
     */
    public static Set<FishingStationBlockEntity> loadedServerStations() {
        return Collections.unmodifiableSet(LOADED_SERVER_STATIONS);
    }

    /**
     * Returns:
     *     The stored rod, or an empty stack.
     */
    public ItemStack getRod() {
        return rod;
    }

    /**
     * Returns:
     *     True if the station holds a rod.
     */
    public boolean hasRod() {
        return !rod.isEmpty();
    }

    /**
     * Stores a rod in the station.
     *
     * Args:
     *     newRod: Rod to store; the station keeps this exact stack.
     */
    public void setRod(ItemStack newRod) {
        rod = newRod;
        setChanged();
    }

    /**
     * Takes the stored rod out of the station.
     *
     * Returns:
     *     The rod that was stored, or an empty stack.
     */
    public ItemStack removeRod() {
        ItemStack removed = rod;
        rod = ItemStack.EMPTY;
        setChanged();
        return removed;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) LOADED_SERVER_STATIONS.add(this);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        LOADED_SERVER_STATIONS.remove(this);
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        LOADED_SERVER_STATIONS.remove(this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!rod.isEmpty()) tag.put(ROD_KEY, rod.save(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        rod = tag.contains(ROD_KEY) ? ItemStack.parseOptional(registries, tag.getCompound(ROD_KEY)) : ItemStack.EMPTY;
    }
}
