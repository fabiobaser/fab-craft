package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;
import java.util.List;
import dev.fabmods.core.sound.EarProtection;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.RegistryManager;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class SoundGameTests {
    /** The machines with a working sound in sounds.json. */
    private static final List<String> MACHINE_SOUNDS = List.of(
            "air_separator", "arc_furnace", "autoclave", "ball_mill", "bessemer_converter", "blast_furnace", "bloomery",
            "blowing_engine", "boiler", "cable_coater", "calciner", "carbon_oven", "chemical_reactor", "chlorinator", "clay_kiln",
            "coagulation_vat", "coking_oven", "crucible_furnace", "crystal_puller", "edge_runner_mill",
            "electrolytic_cell", "electrolyzer", "extrusion_press", "foundry", "haber_bosch_converter", "hammer_mill", "jaw_crusher", "jig_table",
            "kroll_reactor", "leaching_plant", "lime_kiln", "magnet_separator", "polymerization_reactor",
            "resin_reactor", "roasting_kiln", "rolling_mill", "rubber_mixing_mill", "siemens_reactor", "sinter_plant",
            "slag_furnace", "smelting_pit", "stamp_mill", "steam_cracker", "steam_hammer", "vacuum_remelter", "vulcanizer",
            "washing_trommel", "wooden_sluice");

    /** Every machine sound of sounds.json is a registered sound event, so Multiblocked2 can play it. */
    @GameTest(template = "gametest_empty")
    public static void machineSoundsAreRegistered(GameTestHelper helper) {
        for (String machine : MACHINE_SOUNDS) {
            helper.assertTrue(BuiltInRegistries.SOUND_EVENT.containsKey(FabCore.id("machine." + machine)),
                    "The sound event fabcore:machine." + machine + " from sounds.json is not registered");
        }
        helper.succeed();
    }

    /** Ear protection: no helmet keeps the volume; Mekanism Diesel Generators' Ear Defenders make it 0.2 if it is there. */
    @GameTest(template = "gametest_empty")
    public static void earProtectionMufflesMachineSounds(GameTestHelper helper) {
        helper.assertTrue(RegistryManager.getDataMap(Registries.ITEM, FabCore.id("ear_protection")) != null,
                "The data map fabcore:ear_protection is not registered");
        var zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 2, 1);
        helper.assertTrue(EarProtection.volumeFactor(zombie) == 1, "Without ear protection the volume should stay");
        zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        helper.assertTrue(EarProtection.volumeFactor(zombie) == 1, "An iron helmet is no ear protection");
        if (ModList.get().isLoaded("mekanismdieselgenerators")) {
            var defenders = BuiltInRegistries.ITEM.get(ResourceLocation.parse("mekanismdieselgenerators:ear_defenders"));
            zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(defenders));
            helper.assertTrue(EarProtection.volumeFactor(zombie) == 0.2f,
                    "Ear Defenders should make machine sounds 0.2 as loud, not " + EarProtection.volumeFactor(zombie));
        }
        helper.succeed();
    }
}
