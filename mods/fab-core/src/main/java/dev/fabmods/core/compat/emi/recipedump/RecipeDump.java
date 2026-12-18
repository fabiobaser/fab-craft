package dev.fabmods.core.compat.emi.recipedump;

import com.mojang.logging.LogUtils;
import dev.fabmods.core.FabCore;
import net.minecraft.commands.Commands;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/**
 * The client commands {@code /recipedump animated|static|noicons|stats|clear}: export every recipe EMI knows, with
 * rendered icons, to {@code <game dir>/recipe-dumps/}. The Fab Mods wiki imports such a dump for its Recipe Viewer and
 * item pages. Registered by {@link FabCore} only on the client and only when EMI is loaded.
 */
public final class RecipeDump {
    /** Written to the dump's {@code meta.exporter.id}; the version is Fab Core's. */
    public static final String EXPORTER_ID = FabCore.MOD_ID;
    public static final Logger LOGGER = LogUtils.getLogger();

    private RecipeDump() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(RecipeDump::onRegisterClientCommands);
        NeoForge.EVENT_BUS.addListener(RecipeDump::onClientTick);
    }

    private static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("recipedump")
                        .then(Commands.literal("animated").executes(ctx -> DumpJob.start(IconMode.ANIMATED)))
                        .then(Commands.literal("static").executes(ctx -> DumpJob.start(IconMode.STATIC)))
                        .then(Commands.literal("noicons").executes(ctx -> DumpJob.start(IconMode.NONE)))
                        .then(Commands.literal("stats").executes(ctx -> Stats.show()))
                        .then(Commands.literal("clear")
                                .executes(ctx -> DumpJob.clear(false))
                                .then(Commands.literal("old").executes(ctx -> DumpJob.clear(true)))));
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        DumpJob.tick();
    }
}
