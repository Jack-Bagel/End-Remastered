package com.teamremastered.endrem.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class ERCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("endrem")
            .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
            .then(Commands.literal("test")
                .then(Commands.literal("portal")
                    .executes(ERTestCommands::testPortal))
                .then(Commands.literal("loot_tables")
                    .executes(ERTestCommands::testEyesLootTables))));
    }
}