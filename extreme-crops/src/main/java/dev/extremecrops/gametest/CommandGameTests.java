package dev.extremecrops.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.extremecrops.ExtremeCrops;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ExtremeCrops.MOD_ID)
@PrefixGameTestTemplate(false)
public class CommandGameTests {
    @GameTest(template = "gametest_empty")
    public static void infoCommandReportsMod(GameTestHelper helper) throws CommandSyntaxException {
        List<String> messages = new ArrayList<>();
        CommandSource recorder = new CommandSource() {
            @Override
            public void sendSystemMessage(Component message) {
                messages.add(message.getString());
            }

            @Override
            public boolean acceptsSuccess() {
                return true;
            }

            @Override
            public boolean acceptsFailure() {
                return true;
            }

            @Override
            public boolean shouldInformAdmins() {
                return false;
            }
        };

        MinecraftServer server = helper.getLevel().getServer();
        // Permission level 0: every player must be able to run the command.
        CommandSourceStack source = server.createCommandSourceStack().withSource(recorder).withPermission(0);
        server.getCommands().getDispatcher().execute("ecrops info", source);

        ExtremeCrops.LOGGER.info("/ecrops info replied: {}", messages);
        helper.assertTrue(
                messages.size() == 1 && messages.getFirst().startsWith("Extreme Crops "),
                "Unexpected reply: " + messages);
        helper.succeed();
    }
}
