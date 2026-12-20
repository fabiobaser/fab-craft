package dev.fabmods.core.sound;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.fabmods.core.FabCore;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

/**
 * How much quieter machine sounds are for a player who wears an item on the head: the data map
 * {@code fabcore:ear_protection} ({@code data/<namespace>/data_maps/item/ear_protection.json}), for example
 * {@code {"values": {"#fabcore:ear_protection": {"volume": 0.2}}}}. Fab Core puts the item tag
 * {@code fabcore:ear_protection} in it, which holds the Ear Defenders of Mekanism Diesel Generators (0.2, about
 * -14 dB, as that mod does for its own machines). The data map is synced, so the client knows it.
 */
public record EarProtection(float volume) {
    public static final Codec<EarProtection> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.floatRange(0, 1).fieldOf("volume").forGetter(EarProtection::volume)
    ).apply(i, EarProtection::new));

    public static final DataMapType<Item, EarProtection> DATA_MAP = DataMapType
            .builder(FabCore.id("ear_protection"), Registries.ITEM, CODEC)
            .synced(CODEC, false)
            .build();

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegisterDataMapTypesEvent.class, event -> event.register(DATA_MAP));
    }

    /** The factor for machine sound volume for this entity: 1 without ear protection on its head. */
    public static float volumeFactor(LivingEntity entity) {
        if (entity == null) {
            return 1;
        }
        ItemStack head = entity.getItemBySlot(EquipmentSlot.HEAD);
        if (head.isEmpty()) {
            return 1;
        }
        EarProtection protection = head.getItemHolder().getData(DATA_MAP);
        return protection == null ? 1 : protection.volume();
    }
}
