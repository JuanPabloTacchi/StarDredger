package com.hhunter.stardredger.shipfishing;

import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.fishing.FishingSpotManager;
import com.mojang.serialization.MapCodec;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.modifiers.catchmodifiers.AbstractCatchModifier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

/**
 * Runtime-only catch modifier attached to ship fishing bobbers.
 *
 * Spends a catch of the fished spot on success and wears the station's rod, since Starcatcher
 * only damages rods held in the player's hand. Never serialized: its codec yields an inert instance.
 */
public class ShipFishingModifier extends AbstractCatchModifier {
    private static final ResourceLocation ID = StarDredger.id("ship_fishing");
    private static final MapCodec<ShipFishingModifier> CODEC = MapCodec.unit(() -> new ShipFishingModifier(null, null, null));

    private final ServerLevel level;
    private final FishingStationBlockEntity station;
    private final UUID spotId;

    /**
     * Creates the modifier for one fishing session.
     *
     * Args:
     *     level: Level of the fished spot, or null for an inert instance.
     *     station: Station whose rod is used, or null for an inert instance.
     *     spotId: Identifier of the fished spot, or null for an inert instance.
     */
    public ShipFishingModifier(ServerLevel level, FishingStationBlockEntity station, UUID spotId) {
        super("hide");
        this.level = level;
        this.station = station;
        this.spotId = spotId;
    }

    @Override
    public ResourceLocation getIdentifier() {
        return ID;
    }

    @Override
    public MapCodec<? extends Modifier> getCodec() {
        return CODEC;
    }

    @Override
    public void onSuccessfulMinigameCompletion(FishingBobEntity fbe, int time, boolean completedTreasure, boolean perfectCatch, int hits) {
        if (level == null) return;
        FishingSpotManager.consumeCatch(level, spotId);

        if (SCConfig.ENABLE_ROD_DURABILITY.get() && station.hasRod()) {
            ItemStack rod = station.getRod();
            rod.hurtAndBreak(1, level, fbe.player, item -> { });
            if (rod.isEmpty()) station.removeRod();
        }
        station.setChanged();
    }

    @Override
    public void onFailedMinigame(FishingBobEntity fbe) {
        // Bait is spent on failure too, mutating the station's rod.
        if (station != null) station.setChanged();
    }
}
