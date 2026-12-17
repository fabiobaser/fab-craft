package dev.fabmods.core.sound;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.fabmods.core.FabCore;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers a sound event for every entry of Fab Core's {@code assets/fabcore/sounds.json}.
 *
 * <p>The client only needs {@code sounds.json} to play a sound, but Multiblocked2 looks a machine sound up in the
 * sound event registry and stays silent if it is not there. Reading the file means a new sound needs no code: add it
 * to {@code sounds.json} and put the {@code .ogg} under {@code assets/fabcore/sounds/}.
 */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, FabCore.MOD_ID);

    private ModSounds() {
    }

    public static void register(IEventBus modEventBus, ModContainer container) {
        for (String name : eventNames(container)) {
            SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(FabCore.id(name)));
        }
        SOUND_EVENTS.register(modEventBus);
    }

    /** The keys of {@code assets/fabcore/sounds.json} in the mod's jar, or none if there is no such file. */
    static List<String> eventNames(ModContainer container) {
        Path file = container.getModInfo().getOwningFile().getFile()
                .findResource("assets", FabCore.MOD_ID, "sounds.json");
        if (!Files.isRegularFile(file)) {
            return List.of();
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            return json.keySet().stream().sorted().toList();
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("Cannot read assets/" + FabCore.MOD_ID + "/sounds.json", e);
        }
    }
}
