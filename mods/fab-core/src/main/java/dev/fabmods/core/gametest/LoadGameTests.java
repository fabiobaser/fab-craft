package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class LoadGameTests {
    @GameTest(template = "gametest_empty")
    public static void modIsLoaded(GameTestHelper helper) {
        helper.assertTrue(ModList.get().isLoaded(FabCore.MOD_ID), "Fab Core is not loaded");
        helper.succeed();
    }
}
