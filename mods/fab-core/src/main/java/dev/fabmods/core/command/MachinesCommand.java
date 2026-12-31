package dev.fabmods.core.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.projector.MachineRow;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * {@code /fabcore machines <stage>} builds every machine of a stage in one row in front of the source, for testing. The
 * machines of a stage are the block tag {@code fabcore:machines/stage_<stage>}.
 */
public final class MachinesCommand {
    private MachinesCommand() {
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(FabCore.MOD_ID)
                .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("machines").then(Commands.argument("stage", IntegerArgumentType.integer(1))
                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                MachineRow.stages().stream().map(String::valueOf), builder))
                        .executes(MachinesCommand::machines))));
    }

    private static int machines(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        int stage = IntegerArgumentType.getInteger(context, "stage");
        List<Block> machines = MachineRow.machines(stage);
        if (machines.isEmpty()) {
            source.sendFailure(Component.translatable("commands.fabcore.machines.none", stage));
            return 0;
        }
        ServerLevel level = source.getLevel();
        Direction view = Direction.fromYRot(source.getRotation().y);
        MachineRow row = MachineRow.of(machines, BlockPos.containing(source.getPosition()), view);
        if (!row.insideWorld(level)) {
            source.sendFailure(Component.translatable("commands.fabcore.machines.height", row.height()));
            return 0;
        }
        BlockPos blocked = row.firstBlocked(level);
        if (blocked != null) {
            source.sendFailure(Component.translatable("commands.fabcore.machines.blocked", row.width(), row.depth(), row.height(),
                    level.getBlockState(blocked).getBlock().getName(), blocked.getX(), blocked.getY(), blocked.getZ()));
            return 0;
        }
        row.build(level, source.getPlayer());
        source.sendSuccess(() -> Component.translatable("commands.fabcore.machines", row.size(), stage), true);
        if (!row.skipped().isEmpty()) {
            Component names = ComponentUtils.formatList(row.skipped(), Block::getName);
            source.sendFailure(Component.translatable("commands.fabcore.machines.skipped", names));
        }
        return row.size();
    }
}
