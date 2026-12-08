package com.hhunter.stardredger.madness;

import com.hhunter.stardredger.StarDredger;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Persistent, world-wide switch for the madness mechanic, stored with the overworld so it survives restarts.
 *
 * Atributes:
 *     enabled: True while madness rises and affects players; false freezes everyone at zero.
 */
public class MadnessToggleSavedData extends SavedData {
    private static final String DATA_NAME = StarDredger.MOD_ID + "_madness_toggle";
    private static final String ENABLED_KEY = "enabled";

    private boolean enabled = true;

    /**
     * Gets the world's madness switch, creating it (enabled) when missing.
     *
     * Args:
     *     server: Running server.
     *
     * Returns:
     *     The world's madness switch.
     */
    public static MadnessToggleSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(MadnessToggleSavedData::new, MadnessToggleSavedData::load, null),
                DATA_NAME);
    }

    private static MadnessToggleSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        MadnessToggleSavedData data = new MadnessToggleSavedData();
        data.enabled = !tag.contains(ENABLED_KEY) || tag.getBoolean(ENABLED_KEY);
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean(ENABLED_KEY, enabled);
        return tag;
    }

    /**
     * Returns:
     *     True if the madness mechanic is active in this world.
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Turns the madness mechanic on or off.
     *
     * Args:
     *     enabled: New state.
     */
    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        setDirty();
    }
}
