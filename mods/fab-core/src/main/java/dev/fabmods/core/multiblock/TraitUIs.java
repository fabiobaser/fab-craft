package dev.fabmods.core.multiblock;

import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.common.machine.definition.config.event.MachineUIEvent;
import com.lowdragmc.mbd2.common.trait.ITrait;
import com.lowdragmc.mbd2.common.trait.IUIProviderTrait;
import com.lowdragmc.mbd2.common.trait.item.ItemSlotCapabilityTraitDefinition;
import dev.fabmods.core.FabCore;
import java.util.regex.Pattern;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Gives every trait of a Fab Core machine a UI, also those the machine's UI template has no element for: Fab Core adds
 * the trait's own UI as MBD2's editor would make it ({@link IUIProviderTrait#createTraitUITemplate}, then
 * {@link IUIProviderTrait#initTraitUI}), so an energy storage gets MBD2's energy bar with its FE, heat its temperature
 * bar, AE2 its slots. A machine's UI puts them into the element with the ID {@value #TRAIT_BAR}; a hatch's under its title
 * ({@link Hatches}).
 */
public final class TraitUIs {
    public static final String TRAIT_BAR = "trait_bar";

    private TraitUIs() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(MachineUIEvent.class, TraitUIs::onUI);
    }

    private static void onUI(MachineUIEvent event) {
        MBDMachine machine = event.getMachine();
        if (event.getUi() == null || !machine.getDefinition().id().getNamespace().equals(FabCore.MOD_ID)
                || Hatches.get(machine.getDefinition().id()) != null) {
            return;
        }
        event.getUi().selectId(TRAIT_BAR).findFirst()
                .ifPresent(bar -> addMissing(machine, event.getUi(), bar, bar.getChildren().size()));
    }

    /**
     * Adds the UI of every trait of the machine that has no element in the UI yet into {@code parent}, from
     * {@code index} on; returns the index after the last one added.
     */
    public static int addMissing(MBDMachine machine, UI ui, UIElement parent, int index) {
        for (ITrait trait : machine.getAdditionalTraits()) {
            if (trait.getDefinition() instanceof IUIProviderTrait provider && !hasElements(ui, provider.uiId())) {
                UIElement element = new UIElement().setId(provider.uiId());
                if (trait.getDefinition() instanceof ItemSlotCapabilityTraitDefinition) {
                    element.lss("flex-direction", "row");
                    element.lss("flex-wrap", "wrap");
                    element.lss("width", "54"); // 3 slots a row
                }
                provider.createTraitUITemplate(element);
                parent.addChildAt(element, index++);
                provider.initTraitUI(trait, ui);
            }
        }
        return index;
    }

    /** Whether the UI has an element for the trait: one with its UI ID, or numbered ones ({@code <id>_0}, ...). */
    static boolean hasElements(UI ui, String uiId) {
        return ui.selectRegex("^" + Pattern.quote(uiId) + "(_[0-9]+)?$").findAny().isPresent();
    }
}
