package dev.fabmods.crops.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import dev.fabmods.crops.FabCrops;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** The {@code /fabcrops} command. */
public final class FabCropsCommand {
    private FabCropsCommand() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("fabcrops")
                .then(Commands.literal("info").executes(FabCropsCommand::info)));
    }

    private static int info(CommandContext<CommandSourceStack> context) {
        String version = ModList.get().getModFileById(FabCrops.MOD_ID).versionString();
        context.getSource().sendSuccess(
                () -> Component.translatable("commands.fabcrops.info", version).withStyle(ChatFormatting.GREEN),
                false);
        return Command.SINGLE_SUCCESS;
    }
}
