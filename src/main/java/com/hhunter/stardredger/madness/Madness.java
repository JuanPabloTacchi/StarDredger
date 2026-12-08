package com.hhunter.stardredger.madness;

import com.hhunter.stardredger.monster.ShipTargets;
import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.StarDredgerConfig;
import com.hhunter.stardredger.network.MadnessPayload;
import com.mojang.serialization.Codec;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Per-player madness: rises at sea at night, falls during the day and on land, and draws sea monsters.
 *
 * Atributes:
 *     MAX: Highest madness value.
 *     ATTACHMENT_TYPES: Deferred register of the mod's data attachments.
 *     MADNESS: Player attachment storing madness; resets on death.
 */
public final class Madness {
    public static final float MAX = 100.0F;
    private static final int UPDATE_INTERVAL_TICKS = 20;

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, StarDredger.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Float>> MADNESS =
            ATTACHMENT_TYPES.register("madness", () -> AttachmentType.builder(() -> 0.0F).serialize(Codec.FLOAT).build());

    private Madness() {
    }

    /**
     * Gets a player's madness.
     *
     * Args:
     *     player: Player to read.
     *
     * Returns:
     *     Madness between 0 and MAX.
     */
    public static float get(Player player) {
        return player.getData(MADNESS);
    }

    /**
     * Sets a player's madness and syncs it to that player's client.
     *
     * Args:
     *     player: Player to update.
     *     value: New madness; clamped between 0 and MAX.
     */
    public static void set(ServerPlayer player, float value) {
        // While the mechanic is off, every source of madness (sea, surge engine, commands) is pinned at zero.
        float clamped = isEnabled(player.server) ? Mth.clamp(value, 0.0F, MAX) : 0.0F;
        player.setData(MADNESS, clamped);
        PacketDistributor.sendToPlayer(player, new MadnessPayload(get(player)));
    }

    /**
     * Args:
     *     server: Running server.
     *
     * Returns:
     *     True if the madness mechanic is active in this world (toggled with "/stardredger madness enable|disable").
     */
    public static boolean isEnabled(MinecraftServer server) {
        return MadnessToggleSavedData.get(server).isEnabled();
    }

    /**
     * Turns the madness mechanic on or off for the whole world. Turning it off clears every online player's
     * madness; players who join later are cleared on their first update.
     *
     * Args:
     *     server: Running server.
     *     enabled: New state.
     */
    public static void setEnabled(MinecraftServer server, boolean enabled) {
        MadnessToggleSavedData.get(server).setEnabled(enabled);
        if (!enabled) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) set(player, 0.0F);
        }
    }

    /**
     * Returns:
     *     True if the player's madness draws sea monsters.
     */
    public static boolean attractsMonsters(Player player) {
        return get(player) >= StarDredgerConfig.MONSTER_MADNESS_THRESHOLD.get();
    }

    /**
     * Updates madness once per second for server players.
     *
     * Args:
     *     event: Post player tick event.
     */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount % UPDATE_INTERVAL_TICKS != 0) return;

        if (!isEnabled(player.server)) {
            set(player, 0.0F);
            return;
        }

        float perSecond;
        // Frozen for creative and spectator players, so values set by command stay put for testing.
        if (player.isCreative() || player.isSpectator()) perSecond = 0.0F;
        else if (!isAtSea(player)) perSecond = -StarDredgerConfig.MADNESS_LAND_FALL_PER_SECOND.get().floatValue();
        else if (player.level().isDay()) perSecond = -StarDredgerConfig.MADNESS_DAY_FALL_PER_SECOND.get().floatValue();
        else perSecond = StarDredgerConfig.MADNESS_RISE_PER_SECOND.get().floatValue();

        // Sent every second even when unchanged: tiny, and keeps the client right after respawns or dimension changes.
        set(player, get(player) + perSecond);
    }

    // At sea: in an ocean biome and not standing on solid ground (a ship deck counts as sea).
    private static boolean isAtSea(ServerPlayer player) {
        if (!player.level().getBiome(player.blockPosition()).is(BiomeTags.IS_OCEAN)) return false;
        boolean onShip = ShipTargets.shipOf(player) != null;
        boolean onLand = player.onGround() && !player.isInWater() && player.getVehicle() == null;
        return onShip || !onLand;
    }
}
