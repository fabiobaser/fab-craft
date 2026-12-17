package dev.fabmods.core.gametest;

import dev.fabmods.core.FabCore;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FabCore.MOD_ID)
@PrefixGameTestTemplate(false)
public class SoundGameTests {
    /** Every entry of sounds.json is a registered sound event, so Multiblocked2 can play it as a machine sound. */
    @GameTest(template = "gametest_empty")
    public static void woodenSluiceSoundIsRegistered(GameTestHelper helper) {
        helper.assertTrue(BuiltInRegistries.SOUND_EVENT.containsKey(FabCore.id("machine.wooden_sluice")),
                "The sound event fabcore:machine.wooden_sluice from sounds.json is not registered");
        helper.succeed();
    }
}
