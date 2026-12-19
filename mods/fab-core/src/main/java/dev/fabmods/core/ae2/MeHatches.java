package dev.fabmods.core.ae2;

import appeng.me.cells.BasicCellInventory;
import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import dev.fabmods.core.multiblock.MachineTabs;

/** Hooks the ME hatches into the machine screens: what the Hatches tab says they hold. */
public final class MeHatches {
    private MeHatches() {
    }

    public static void register() {
        // "7 / 9 stocked" for an ME Stocking Input Hatch, the cell's bytes for an ME Output Hatch
        MachineTabs.addContentText((level, pos) -> IMachine.ofMachine(level, pos).map(m -> {
            if (!(m instanceof MBDMachine machine)) {
                return null;
            }
            MeStockingTrait stocking = MeStockingTrait.of(machine);
            if (stocking != null) {
                int[] stocked = stocking.stocked();
                return new MachineTabs.Amount(stocked[1], stocked[0], "stocked");
            }
            MeOutputTrait output = MeOutputTrait.of(machine);
            if (output != null && output.storage() instanceof BasicCellInventory cell) {
                return new MachineTabs.Amount(cell.getUsedBytes(), cell.getTotalBytes(), "bytes");
            }
            return null;
        }).orElse(null));
    }
}
