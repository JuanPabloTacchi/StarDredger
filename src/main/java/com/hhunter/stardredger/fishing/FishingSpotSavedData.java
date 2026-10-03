package com.hhunter.stardredger.fishing;

import com.hhunter.stardredger.StarDredger;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Persistent store of the fishing spots of one level.
 *
 * Atributes:
 *     spots: Active spots by id, in insertion order.
 */
public class FishingSpotSavedData extends SavedData {
    private static final String DATA_NAME = StarDredger.MOD_ID + "_fishing_spots";
    private static final String SPOTS_KEY = "spots";

    private final Map<UUID, FishingSpot> spots = new LinkedHashMap<>();

    /**
     * Gets the spot store of a level, creating it when missing.
     *
     * Args:
     *     level: Level that owns the spots.
     *
     * Returns:
     *     The level's spot store.
     */
    public static FishingSpotSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(FishingSpotSavedData::new, FishingSpotSavedData::load, null),
                DATA_NAME);
    }

    private static FishingSpotSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        FishingSpotSavedData data = new FishingSpotSavedData();
        for (Tag entry : tag.getList(SPOTS_KEY, Tag.TAG_COMPOUND)) {
            FishingSpot.CODEC.parse(NbtOps.INSTANCE, entry)
                    .resultOrPartial(error -> StarDredger.LOGGER.warn("Skipping invalid fishing spot: {}", error))
                    .ifPresent(spot -> data.spots.put(spot.id(), spot));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (FishingSpot spot : spots.values()) {
            FishingSpot.CODEC.encodeStart(NbtOps.INSTANCE, spot).ifSuccess(list::add);
        }
        tag.put(SPOTS_KEY, list);
        return tag;
    }

    /**
     * Returns:
     *     Read-only view of the active spots.
     */
    public Collection<FishingSpot> spots() {
        return Collections.unmodifiableCollection(spots.values());
    }

    /**
     * Gets a spot by id.
     *
     * Args:
     *     id: Identifier of the spot.
     *
     * Returns:
     *     The spot, or null if it does not exist.
     */
    public FishingSpot get(UUID id) {
        return spots.get(id);
    }

    /**
     * Adds a spot.
     *
     * Args:
     *     spot: Spot to add.
     */
    public void add(FishingSpot spot) {
        spots.put(spot.id(), spot);
        setDirty();
    }

    /**
     * Removes a spot.
     *
     * Args:
     *     id: Identifier of the spot to remove.
     *
     * Returns:
     *     True if a spot was removed.
     */
    public boolean remove(UUID id) {
        boolean removed = spots.remove(id) != null;
        if (removed) setDirty();
        return removed;
    }
}
