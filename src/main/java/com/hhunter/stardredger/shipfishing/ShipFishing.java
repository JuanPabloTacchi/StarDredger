package com.hhunter.stardredger.shipfishing;

import com.hhunter.stardredger.fishing.FishingSpot;
import com.hhunter.stardredger.fishing.FishingSpotManager;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.registry.SCDataAttachments;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.tackleskin.AbstractTackleSkin;
import com.wdiscute.utils.MaybeStack;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Starts Starcatcher minigames from fishing stations, either clicked directly or triggered from the helm.
 */
public final class ShipFishing {
    private ShipFishing() {
    }

    /**
     * Starts fishing with a station if it holds a usable rod and is over a fishing spot.
     * Tells the player why on failure.
     *
     * Args:
     *     player: Player who plays the minigame.
     *     station: Station to fish with.
     *
     * Returns:
     *     True if the minigame was started.
     */
    public static boolean tryStart(ServerPlayer player, FishingStationBlockEntity station) {
        if (!(station.getLevel() instanceof ServerLevel level)) return false;

        ItemStack rod = station.getRod();
        if (!rod.is(SCTags.RODS)) return fail(player, "message.stardredger.station.no_rod");
        if (!hasHookAndBobber(rod)) return fail(player, "gui.starcatcher.no_hook_or_bobber");
        if (!SCDataAttachments.get(player, SCDataAttachments.FISHING_BOB).isEmpty()) {
            return fail(player, "message.stardredger.station.already_fishing");
        }

        // Ship blocks live in Sable's plot grid; project them back to where the ship is in the world.
        Vec3 worldPos = Sable.HELPER.projectOutOfSubLevel(level, station.getBlockPos().getCenter());
        FishingSpot spot = FishingSpotManager.findSpotAt(level, worldPos);
        if (spot == null) return fail(player, "message.stardredger.station.no_spot");

        AbstractTackleSkin tackleSkin = SCDataComponents.getOrDefault(rod, SCDataComponents.TACKLE_SKIN,
                Starcatcher.TACKLE_SKIN_REGISTRY.get(Starcatcher.BASE));

        ShipFishingBobEntity bob = new ShipFishingBobEntity(level, player, station, tackleSkin, spot);
        level.addFreshEntity(bob);
        SCDataAttachments.get(player, SCDataAttachments.FISHING_BOB).setUuid(player, bob.getUUID());
        SCDataAttachments.set(bob, SCDataAttachments.TACKLE_SKIN.get(), Starcatcher.TACKLE_SKIN_REGISTRY.getKey(tackleSkin));

        tackleSkin.onCast(player);
        tackleSkin.onMinigameStarted(player);
        bob.reel();
        return true;
    }

    /**
     * Starts fishing with the closest station on the ship the player is aboard.
     *
     * Args:
     *     player: Player who pressed the ship fishing key.
     */
    public static void tryStartFromHelm(ServerPlayer player) {
        SubLevel ship = Sable.HELPER.getTrackingOrVehicleSubLevel(player);
        if (ship == null) {
            fail(player, "message.stardredger.station.not_on_ship");
            return;
        }

        FishingStationBlockEntity closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (FishingStationBlockEntity station : FishingStationBlockEntity.loadedServerStations()) {
            if (station.getLevel() != player.level() || station.isRemoved()) continue;
            if (Sable.HELPER.getContaining(station) != ship) continue;

            double distance = Sable.HELPER.distanceSquaredWithSubLevels(player.level(),
                    player.position(), station.getBlockPos().getCenter());
            if (distance < closestDistance) {
                closest = station;
                closestDistance = distance;
            }
        }

        if (closest == null) {
            fail(player, "message.stardredger.station.none_on_ship");
            return;
        }
        tryStart(player, closest);
    }

    private static boolean hasHookAndBobber(ItemStack rod) {
        return !SCDataComponents.getOrDefault(rod, SCDataComponents.HOOK, MaybeStack.EMPTY).toStack().isEmpty()
                && !SCDataComponents.getOrDefault(rod, SCDataComponents.BOBBER, MaybeStack.EMPTY).toStack().isEmpty();
    }

    private static boolean fail(ServerPlayer player, String translationKey) {
        player.displayClientMessage(Component.translatable(translationKey), true);
        return false;
    }
}
