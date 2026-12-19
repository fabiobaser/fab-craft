package dev.fabmods.core.ae2;

import appeng.api.AECapabilities;
import appeng.core.definitions.AEBlocks;
import com.lowdragmc.lowdraglib2.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib2.gui.texture.ItemStackTexture;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.registry.annotation.LDLRegister;
import com.lowdragmc.mbd2.api.blockentity.IMachineBlockEntity;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.definition.MBDMachineDefinition;
import com.lowdragmc.mbd2.common.trait.ITrait;
import com.lowdragmc.mbd2.common.trait.IUIProviderTrait;
import com.lowdragmc.mbd2.common.trait.RecipeCapabilityTraitDefinition;
import com.lowdragmc.mbd2.common.trait.TraitDefinition;
import com.lowdragmc.mbd2.common.trait.TraitDefinitionType;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * The MBD2 trait of the ME Stocking Input Hatch ({@code fabcore_me_stocking} in a definition): config slots whose
 * ingredients the hatch keeps in stock from the ME network for the machine. See {@link MeStockingTrait}.
 */
public class MeStockingTraitDefinition extends RecipeCapabilityTraitDefinition implements IUIProviderTrait {
    @LDLRegister(name = MeStockingTraitDefinition.NAME, registry = "mbd2:trait_definition_type", group = "trait", priority = -100)
    public static final TraitDefinitionType<MeStockingTraitDefinition> TYPE = new TraitDefinitionType<>(MeStockingTraitDefinition.NAME, "trait") {
        @Override
        public MeStockingTraitDefinition createDefinition() {
            return new MeStockingTraitDefinition();
        }

        /** A cable connects to the hatch: its grid node is in the world. */
        @Override
        public void registerCapabilities(MBDMachineDefinition definition, RegisterCapabilitiesEvent event) {
            event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, definition.blockEntityType(),
                    (be, context) -> be instanceof IMachineBlockEntity holder && holder.getMetaMachine() instanceof MBDMachine machine
                            ? MeHatchTrait.of(machine) : null);
        }
    };
    public static final String NAME = "fabcore_me_stocking";

    @Override
    public MeStockingTrait createTrait(MBDMachine machine) {
        return new MeStockingTrait(machine, this);
    }

    @Override
    public TraitDefinitionType<?> type() {
        return TYPE;
    }

    @Override
    public IGuiTexture getIcon() {
        return new ItemStackTexture(new Item[] {AEBlocks.ME_CHEST.asItem()});
    }

    @Override
    public boolean allowMultiple() {
        return false;
    }

    @Override
    public boolean isCompatibleWith(TraitDefinition other) {
        return !(other instanceof MeStockingTraitDefinition);
    }

    @Override
    public void createTraitUITemplate(UIElement container) {
        MeStockingScreen.template(container, uiId());
    }

    @Override
    public void initTraitUI(ITrait trait, UI ui) {
        if (trait instanceof MeStockingTrait stocking) {
            MeStockingScreen.init(stocking, ui, uiId());
        }
    }
}
