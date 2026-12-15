package com.volchonok.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.volchonok.logic.WerewolfLogic;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * /werewolf become [игрок]
 * /werewolf cure [игрок]
 * /werewolf level <1-10> [игрок]
 * /werewolf xp <количество> [игрок]
 */
public final class WerewolfCommand {
    private WerewolfCommand() { }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("werewolf")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("become")
                        .executes(c -> become(c.getSource(), c.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(c -> become(c.getSource(), EntityArgument.getPlayer(c, "player")))))
                .then(Commands.literal("cure")
                        .executes(c -> cure(c.getSource(), c.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(c -> cure(c.getSource(), EntityArgument.getPlayer(c, "player")))))
                .then(Commands.literal("level")
                        .then(Commands.argument("value", IntegerArgumentType.integer(1, 10))
                                .executes(c -> level(c.getSource(), c.getSource().getPlayerOrException(),
                                        IntegerArgumentType.getInteger(c, "value")))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(c -> level(c.getSource(), EntityArgument.getPlayer(c, "player"),
                                                IntegerArgumentType.getInteger(c, "value"))))))
                .then(Commands.literal("xp")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 100000))
                                .executes(c -> xp(c.getSource(), c.getSource().getPlayerOrException(),
                                        IntegerArgumentType.getInteger(c, "amount")))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(c -> xp(c.getSource(), EntityArgument.getPlayer(c, "player"),
                                                IntegerArgumentType.getInteger(c, "amount")))))));
    }

    private static int become(CommandSourceStack src, ServerPlayer target) {
        boolean ok = WerewolfLogic.becomeWerewolf(target);
        src.sendSuccess(() -> Component.translatable(
                ok ? "commands.volchonok.become" : "commands.volchonok.already", target.getDisplayName()), true);
        return ok ? 1 : 0;
    }

    private static int cure(CommandSourceStack src, ServerPlayer target) {
        boolean ok = WerewolfLogic.cure(target);
        src.sendSuccess(() -> Component.translatable(
                ok ? "commands.volchonok.cure" : "commands.volchonok.not_werewolf", target.getDisplayName()), true);
        return ok ? 1 : 0;
    }

    private static int level(CommandSourceStack src, ServerPlayer target, int value) {
        WerewolfLogic.setLevel(target, value);
        src.sendSuccess(() -> Component.translatable("commands.volchonok.level", target.getDisplayName(), value), true);
        return value;
    }

    private static int xp(CommandSourceStack src, ServerPlayer target, int amount) {
        WerewolfLogic.addXp(target, amount);
        src.sendSuccess(() -> Component.translatable("commands.volchonok.xp", amount, target.getDisplayName()), true);
        return amount;
    }
}
