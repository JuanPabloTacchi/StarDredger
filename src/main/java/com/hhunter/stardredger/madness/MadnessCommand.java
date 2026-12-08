package com.hhunter.stardredger.madness;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * "/stardredger madness get|set|enable|disable|status" command to inspect and change players' madness,
 * and to switch the whole mechanic off (and back on) for the world.
 */
public final class MadnessCommand {
    private static final int PERMISSION_LEVEL = 2;

    private MadnessCommand() {
    }

    /**
     * Registers the command.
     *
     * Args:
     *     event: Command registration event.
     */
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("stardredger")
                .requires(source -> source.hasPermission(PERMISSION_LEVEL))
                .then(Commands.literal("madness")
                        .then(Commands.literal("enable").executes(context -> toggle(context, true)))
                        .then(Commands.literal("disable").executes(context -> toggle(context, false)))
                        .then(Commands.literal("status").executes(MadnessCommand::status))
                        .then(Commands.literal("get")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(MadnessCommand::get)))
                        .then(Commands.literal("set")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("value", FloatArgumentType.floatArg(0.0F, Madness.MAX))
                                                .executes(MadnessCommand::set))))));
    }

    private static int get(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        float madness = Madness.get(player);
        context.getSource().sendSuccess(() -> Component.translatable("command.stardredger.madness.get",
                player.getDisplayName(), String.format("%.1f", madness)), false);
        return Math.round(madness);
    }

    private static int set(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        float value = FloatArgumentType.getFloat(context, "value");
        if (!Madness.isEnabled(context.getSource().getServer())) {
            context.getSource().sendFailure(Component.translatable("command.stardredger.madness.set.disabled"));
            return 0;
        }
        Madness.set(player, value);
        context.getSource().sendSuccess(() -> Component.translatable("command.stardredger.madness.set",
                player.getDisplayName(), String.format("%.1f", value)), true);
        return Math.round(value);
    }

    private static int toggle(CommandContext<CommandSourceStack> context, boolean enabled) {
        Madness.setEnabled(context.getSource().getServer(), enabled);
        String key = enabled ? "command.stardredger.madness.enabled" : "command.stardredger.madness.disabled";
        context.getSource().sendSuccess(() -> Component.translatable(key), true);
        return 1;
    }

    private static int status(CommandContext<CommandSourceStack> context) {
        boolean enabled = Madness.isEnabled(context.getSource().getServer());
        String key = enabled ? "command.stardredger.madness.status.on" : "command.stardredger.madness.status.off";
        context.getSource().sendSuccess(() -> Component.translatable(key), false);
        return enabled ? 1 : 0;
    }
}
