package dev.fabmods.core.gametest;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.fabmods.core.FabCore;
import dev.fabmods.core.compat.create.ShaftInputs;
import dev.fabmods.core.multiblock.HandWorked;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class HandWorkedGameTests {
    @GameTest(template = "gametest_empty")
    public static void woodenSluiceTurnsOnAShaftNotByHand(GameTestHelper helper) {
        // Right-click opened its screen with every click, so it takes Create rotation instead (a Hand Crank early on).
        helper.assertTrue(HandWorked.get(FabCore.id("wooden_sluice")) == null, "The Wooden Sluice should not be hand-worked");
        // Read the file itself: ShaftInputs loads it only with Create, which the development runs do not have.
        var file = helper.getLevel().getServer().getResourceManager().getResource(FabCore.id("shaft_inputs/wooden_sluice.json"));
        helper.assertTrue(file.isPresent(), "data/fabcore/shaft_inputs/wooden_sluice.json is missing");
        ShaftInputs.Settings s;
        try (var reader = file.get().openAsReader()) {
            s = ShaftInputs.Settings.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow();
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
        helper.assertTrue(s.input().equals(FabCore.id("wooden_sluice_input")), "The sluice's input should be wooden_sluice_input");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void aClickWorksTheMachineForAWhile(GameTestHelper helper) {
        helper.assertFalse(HandWorked.isWorked(null, 100), "A machine nobody clicked should not work");
        helper.assertTrue(HandWorked.isWorked(106L, 100), "A machine clicked 6 ticks ahead should work");
        helper.assertTrue(HandWorked.isWorked(106L, 106), "The last tick of a click should still work");
        helper.assertFalse(HandWorked.isWorked(106L, 107), "A machine should stop after the click runs out");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void shaftInputSettingsDefaultToTheCreateShaft(GameTestHelper helper) {
        var json = JsonParser.parseString("{\"machine\":\"fabcore:stamp_mill\",\"input\":\"fabcore:stamp_mill_input\"}");
        ShaftInputs.Settings s = ShaftInputs.Settings.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
        helper.assertTrue(s.shaft().equals(ResourceLocation.parse("create:shaft")), "The shaft should default to create:shaft");
        helper.assertTrue(s.input().equals(FabCore.id("stamp_mill_input")), "The input should be read");
        helper.succeed();
    }
}
