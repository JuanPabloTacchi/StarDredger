package com.hhunter.stardredger.shipfishing;

import com.hhunter.stardredger.fishing.FishingSpot;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.modifiers.catchmodifiers.AbstractCatchModifier;
import com.wdiscute.starcatcher.registry.tackleskin.AbstractTackleSkin;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Server-side Starcatcher bobber that sits still on a fishing spot and is driven by a fishing station.
 *
 * Unlike a cast bobber it does not need the rod in the player's hand: its catch modifiers come from
 * the station's rod, and it goes straight to the minigame instead of waiting for a bite.
 * Clients see it as a regular Starcatcher bobber.
 */
public class ShipFishingBobEntity extends FishingBobEntity {
    private static final double MAX_PLAYER_DISTANCE = 64.0;
    // Synced bobber state that makes the client hold it still, as during a minigame.
    private static final int STATE_FISHING = 4;

    private final FishingStationBlockEntity station;

    /**
     * Creates the bobber on a spot, ready to reel.
     *
     * Args:
     *     level: Level of the spot.
     *     player: Player who plays the minigame and receives the catch.
     *     station: Station whose rod is used.
     *     tackleSkin: Tackle skin of the station's rod.
     *     spot: Spot being fished.
     */
    public ShipFishingBobEntity(ServerLevel level, Player player, FishingStationBlockEntity station,
                                AbstractTackleSkin tackleSkin, FishingSpot spot) {
        super(level, player, station.getRod(), tackleSkin);
        this.station = station;

        // The parent takes modifiers from the player's hands; ship fishing uses the station's rod instead.
        List<AbstractCatchModifier> added = new ArrayList<>();
        Modifier.getModifiers(station.getRod()).stream()
                .filter(AbstractCatchModifier.class::isInstance)
                .map(AbstractCatchModifier.class::cast)
                .forEach(added::add);
        added.add(new ShipFishingModifier(level, station, spot.id()));

        modifiers.clear();
        modifiers.addAll(Modifier.getDefaultCatchModifiers());
        modifiers.addAll(added);
        added.forEach(modifier -> modifier.onAdd(this));

        Vec3 surface = spot.surfaceCenter();
        moveTo(surface.x, surface.y - 0.4, surface.z, 0.0F, 0.0F);
        setDeltaMovement(Vec3.ZERO);
        entityData.set(STATE, STATE_FISHING);
    }

    @Override
    public void tick() {
        baseTick();
        setDeltaMovement(Vec3.ZERO);

        Player owner = player;
        boolean ownerGone = owner == null || owner.isRemoved() || !owner.isAlive()
                || owner.distanceToSqr(this) > MAX_PLAYER_DISTANCE * MAX_PLAYER_DISTANCE;
        if (ownerGone || station.isRemoved() || !station.hasRod()) kill();
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
