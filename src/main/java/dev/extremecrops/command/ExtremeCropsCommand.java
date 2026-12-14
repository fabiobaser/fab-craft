package dev.extremecrops.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import dev.extremecrops.ExtremeCrops;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** The {@code /ecrops} command. */
public final class ExtremeCropsCommand {
    private ExtremeCropsCommand() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("ecrops")
                .then(Commands.literal("info").executes(ExtremeCropsCommand::info)));
    }

    private static int info(CommandContext<CommandSourceStack> context) {
        String version = ModList.get().getModFileById(ExtremeCrops.MOD_ID).versionString();
        context.getSource().sendSuccess(
                () -> Component.translatable("commands.extremecrops.info", version).withStyle(ChatFormatting.GREEN),
                false);
        return Command.SINGLE_SUCCESS;
    }
}
