package dev.fabmods.core.compat.mdg;

import com.jambonbeurre78.mdg.exhaust.ExhaustNetwork;
import com.jambonbeurre78.mdg.exhaust.ExhaustStackBlock;
import dev.fabmods.core.multiblock.Exhaust;
import dev.fabmods.core.multiblock.ExhaustPortBlock;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The exhaust of Fab Core's burning machines through the exhaust system of Mekanism Diesel Generators (MDG): pipes,
 * silencers, wall bulkheads and stacks. Uses {@code ExhaustNetwork.trace}, which is not in MDG's API package, so check
 * it after MDG updates (game test {@code ExhaustGameTests}).
 */
public final class MdgExhaust implements Exhaust.Tracer {
    public static final String MOD_ID = "mekanismdieselgenerators";
    private MdgExhaust() {
    }

    public static void register() {
        Exhaust.setTracer(new MdgExhaust());
    }

    public static ExhaustPortBlock portBlock(BlockBehaviour.Properties properties) {
        return new MdgExhaustPortBlock(properties);
    }

    @Override
    public Exhaust.Result trace(ServerLevel level, BlockPos port) {
        ExhaustNetwork.Result r = ExhaustNetwork.trace(level, port);
        List<BlockPos> sources;
        if (r.connected() && r.leaks().isEmpty() && !r.stackOutside()) {
            sources = r.stacks(); // the fumes reach the stacks, but they are under a roof
        } else if (r.leaks().isEmpty()) {
            sources = List.of(port.above());
        } else {
            sources = r.leaks().stream().map(p -> p.equals(port) ? p.above() : p).toList();
        }
        return new Exhaust.Result(r.polluting(), sources, r.stacks());
    }

    @Override
    public void smoke(ServerLevel level, List<BlockPos> stacks, double load) {
        // MDG's smoke of a genset at that load
        int smoke = ExhaustStackBlock.smokeFor(load > 0, Math.min(1.0, load), false);
        for (BlockPos pos : stacks) {
            BlockState state = level.getBlockState(pos);
            if (state.hasProperty(ExhaustStackBlock.SMOKE) && state.getValue(ExhaustStackBlock.SMOKE) != smoke) {
                level.setBlock(pos, state.setValue(ExhaustStackBlock.SMOKE, smoke), 2);
            }
        }
    }
}
