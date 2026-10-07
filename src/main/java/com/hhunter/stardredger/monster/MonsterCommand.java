package com.hhunter.stardredger.monster;

import net.minecraft.tags.BiomeTags;
import dev.ryanhcode.sable.Sable;
import com.hhunter.stardredger.powers.Wards;
import com.hhunter.stardredger.madness.Madness;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * "/stardredger ambush|strike|leviathan|ghostship|debug" commands to trigger rare sea events on demand
 * and to inspect why they do or do not happen, for admins and testing.
 */
public final class MonsterCommand {
    private static final int PERMISSION_LEVEL = 2;

    private MonsterCommand() {
    }

    /**
     * Registers the commands.
     *
     * Args:
     *     event: Command registration event.
     */
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("stardredger")
                .requires(source -> source.hasPermission(PERMISSION_LEVEL))
                .then(Commands.literal("ambush")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(MonsterCommand::ambush)))
                .then(Commands.literal("strike")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(MonsterCommand::strike)))
                .then(Commands.literal("debug")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(MonsterCommand::debug)))
                .then(Commands.literal("ghostship")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(MonsterCommand::ghostShip)))
                .then(Commands.literal("leviathan")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(context -> leviathan(context, false))
                                .then(Commands.argument("aggressive", BoolArgumentType.bool())
                                        .executes(context -> leviathan(context, BoolArgumentType.getBool(context, "aggressive")))))));
    }

    private static int ambush(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        SubLevel ship = ShipTargets.huntableShipOf(player);
        if (ship == null) {
            context.getSource().sendFailure(Component.translatable("command.stardredger.not_on_ship", player.getDisplayName()));
            return 0;
        }
        int raised = TentacleSpawner.ambush(player.serverLevel(), player, ship);
        context.getSource().sendSuccess(() -> Component.translatable("command.stardredger.ambush", raised, player.getDisplayName()), true);
        return raised;
    }

    private static int strike(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        SubLevel ship = ShipTargets.huntableShipOf(player);
        if (ship == null) {
            context.getSource().sendFailure(Component.translatable("command.stardredger.not_on_ship", player.getDisplayName()));
            return 0;
        }
        int raised = TentacleSpawner.strike(player.serverLevel(), player, ship) ? 1 : 0;
        context.getSource().sendSuccess(() -> Component.translatable("command.stardredger.ambush", raised, player.getDisplayName()), true);
        return raised;
    }

    // Reports every condition the sea threats check, so a missing spawn can be traced.
    private static int debug(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        var level = player.serverLevel();
        var sableDirect = Sable.HELPER.getTrackingOrVehicleSubLevel(player);
        var biome = level.getBiome(player.blockPosition());
        String report = String.join("\n",
                "Madness: " + String.format("%.1f", Madness.get(player)),
                "Game mode: " + player.gameMode.getGameModeForPlayer().getName(),
                "On a ship per Sable directly: " + (sableDirect != null) + ", with bounds fallback: " + (ShipTargets.shipOf(player) != null),
                "Huntable on a ship (not creative/spectator): " + (ShipTargets.huntableShipOf(player) != null),
                "Vehicle: " + (player.getVehicle() == null ? "none" : player.getVehicle().getType().toShortString()),
                "Ocean biome: " + biome.is(BiomeTags.IS_OCEAN)
                        + ", deep ocean: " + biome.is(BiomeTags.IS_DEEP_OCEAN),
                "Inside a lit warding lantern: " + Wards.isWarded(level, player.position()),
                "Night: " + !level.isDay());
        context.getSource().sendSuccess(() -> Component.literal(report), false);
        return 1;
    }

    private static int ghostShip(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        if (!GhostShipSpawner.trySpawnSighting(player.serverLevel(), player)) {
            context.getSource().sendFailure(Component.translatable("command.stardredger.ghostship.failed"));
            return 0;
        }
        context.getSource().sendSuccess(() -> Component.translatable("command.stardredger.ghostship", player.getDisplayName()), true);
        return 1;
    }

    private static int leviathan(CommandContext<CommandSourceStack> context, boolean aggressive) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        if (!LeviathanSpawner.trySpawnPassingBy(player.serverLevel(), player, aggressive)) {
            context.getSource().sendFailure(Component.translatable("command.stardredger.leviathan.failed"));
            return 0;
        }
        context.getSource().sendSuccess(() -> Component.translatable("command.stardredger.leviathan", player.getDisplayName()), true);
        return 1;
    }
}
