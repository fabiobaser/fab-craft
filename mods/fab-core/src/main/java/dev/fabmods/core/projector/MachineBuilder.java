package dev.fabmods.core.projector;

import com.lowdragmc.mbd2.api.registry.MBDRegistries;
import com.lowdragmc.mbd2.common.machine.definition.MultiblockMachineDefinition;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.anchor.OrbitalAnchor;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.jetbrains.annotations.Nullable;

/** Creative Build of the Machine Projector: puts all blocks of a machine into the world. Server side. */
public final class MachineBuilder {
    /** How far from the player the controller may be, in blocks. */
    private static final double REACH = 64.0;

    private MachineBuilder() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegisterPayloadHandlersEvent.class, event ->
                event.registrar("1").playToServer(BuildMachinePayload.TYPE, BuildMachinePayload.CODEC,
                        (payload, context) -> context.enqueueWork(() -> {
                            if (context.player() instanceof ServerPlayer player) {
                                handle(player, payload);
                            }
                        })));
    }

    private static void handle(ServerPlayer player, BuildMachinePayload payload) {
        if (!player.isCreative() || !player.isAlive() || player.distanceToSqr(payload.pos().getCenter()) > REACH * REACH
                || !payload.facing().getAxis().isHorizontal()) {
            return;
        }
        ProjectorShape shape = shapeOf(payload.machine());
        if (shape == null) {
            return;
        }
        build((ServerLevel) player.level(), shape, payload.pos(), payload.facing(), player);
        player.displayClientMessage(Component.translatable("fabcore.projector.built", shape.name()), true);
    }

    @Nullable
    public static ProjectorShape shapeOf(net.minecraft.resources.ResourceLocation id) {
        String anchor = OrbitalAnchor.ID.getPath() + "/";
        if (id.getNamespace().equals(FabCore.MOD_ID) && id.getPath().startsWith(anchor)) {
            return ProjectorShape.all().stream().filter(shape -> shape.id().equals(id)).findFirst().orElse(null);
        }
        if (!id.getNamespace().equals(FabCore.MOD_ID)
                || !(MBDRegistries.MACHINE_DEFINITIONS.get(id) instanceof MultiblockMachineDefinition definition)) {
            return null;
        }
        return ProjectorShape.of(definition);
    }

    /**
     * Builds every block of the shape with the controller at {@code controllerPos} facing {@code facing}. Blocks that
     * stand there are replaced. The controller comes last, so that the machine forms when it is placed. A later phase of
     * the Orbital Anchor on its standing controller adds only the new blocks, so its progress and hatches stay.
     */
    public static void build(ServerLevel level, ProjectorShape shape, BlockPos controllerPos, Direction facing,
            @Nullable ServerPlayer player) {
        Rotation rotation = shape.rotationFor(facing);
        boolean extend = !shape.extension().isEmpty() && level.getBlockState(controllerPos).is(shape.definition().block());
        List<ProjectorShape.Cell> cells = new ArrayList<>(extend ? shape.extension() : shape.cells());
        cells.sort(Comparator.comparing(cell -> cell == shape.controller()));
        for (ProjectorShape.Cell cell : cells) {
            BlockPos pos = shape.worldPos(cell, controllerPos, rotation);
            BlockState state = cell.state().rotate(rotation);
            level.setBlock(pos, state, Block.UPDATE_ALL);
            if (cell == shape.controller() && player != null) {
                state.getBlock().setPlacedBy(level, pos, state, player, shape.definition().asStack());
            }
        }
    }
}
