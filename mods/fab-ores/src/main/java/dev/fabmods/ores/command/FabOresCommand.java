package dev.fabmods.ores.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.fabmods.ores.vein.PlacedVein;
import dev.fabmods.ores.vein.Vein;
import dev.fabmods.ores.vein.VeinFeature;
import dev.fabmods.ores.vein.VeinGrid;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * {@code /fabores place <vein>} puts a vein around the source, {@code /fabores locate <vein>} finds the nearest one, also
 * in land that does not exist yet.
 */
public final class FabOresCommand {
    private static final int LOCATE_CELLS = 40;

    private FabOresCommand() {
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("fabores")
                .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("place").then(Commands.argument("vein", ResourceArgument.resource(event.getBuildContext(), Vein.REGISTRY))
                        .executes(FabOresCommand::place)))
                .then(Commands.literal("locate").then(Commands.argument("vein", ResourceArgument.resource(event.getBuildContext(), Vein.REGISTRY))
                        .executes(FabOresCommand::locate))));
    }

    private static int place(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Holder.Reference<Vein> type = ResourceArgument.getResource(context, "vein", Vein.REGISTRY);
        ServerLevel level = context.getSource().getLevel();
        BlockPos pos = BlockPos.containing(context.getSource().getPosition());
        PlacedVein vein = new PlacedVein(type, pos.getX(), pos.getZ(), level.getRandom());
        int blocks = VeinFeature.place(level, vein, vein.box(), type.value().layer().value().replace());
        if (blocks == 0) {
            context.getSource().sendFailure(Component.translatable("commands.fabores.place.nothing", Vein.name(vein.id())));
            return 0;
        }
        context.getSource().sendSuccess(() -> Component.translatable("commands.fabores.place", Vein.name(vein.id()), blocks), true);
        return blocks;
    }

    private static int locate(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Holder.Reference<Vein> type = ResourceArgument.getResource(context, "vein", Vein.REGISTRY);
        ServerLevel level = context.getSource().getLevel();
        BlockPos pos = BlockPos.containing(context.getSource().getPosition());
        PlacedVein nearest = null;
        for (VeinGrid grid : VeinGrid.of(level)) {
            if (!type.value().layer().is(grid.layer().key())) {
                continue;
            }
            int cellX = grid.cell(pos.getX());
            int cellZ = grid.cell(pos.getZ());
            for (int x = cellX - LOCATE_CELLS; x <= cellX + LOCATE_CELLS; x++) {
                for (int z = cellZ - LOCATE_CELLS; z <= cellZ + LOCATE_CELLS; z++) {
                    PlacedVein vein = grid.vein(x, z);
                    if (vein != null && vein.vein().is(type.key())
                            && (nearest == null || distance(vein, pos) < distance(nearest, pos))) {
                        nearest = vein;
                    }
                }
            }
        }
        Component name = Vein.name(type.key().location());
        if (nearest == null) {
            int range = 16 * type.value().layer().value().spacing() * LOCATE_CELLS;
            context.getSource().sendFailure(Component.translatable("commands.fabores.locate.none", name, range));
            return 0;
        }
        BlockPos middle = nearest.middle();
        String coordinates = middle.getX() + " " + middle.getY() + " " + middle.getZ();
        Component link = ComponentUtils.wrapInSquareBrackets(Component.literal(coordinates)).withStyle(style -> style
                .withColor(ChatFormatting.GREEN)
                .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/tp @s " + coordinates)));
        int distance = (int) Math.sqrt(distance(nearest, pos));
        context.getSource().sendSuccess(() -> Component.translatable("commands.fabores.locate", name, link, distance), false);
        return Command.SINGLE_SUCCESS;
    }

    private static double distance(PlacedVein vein, BlockPos pos) {
        double x = vein.middle().getX() - pos.getX();
        double z = vein.middle().getZ() - pos.getZ();
        return x * x + z * z;
    }
}
