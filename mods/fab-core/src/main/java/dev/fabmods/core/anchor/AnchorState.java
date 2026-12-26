package dev.fabmods.core.anchor;

import com.lowdragmc.mbd2.common.machine.MBDMachine;
import dev.fabmods.core.FabCore;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * How far an Orbital Anchor is. It is kept in Fab Core's part of the controller's custom data (under {@value #KEY}),
 * which MBD2 saves and syncs, and goes into the controller item when the block is broken. Numbers are long: the later
 * phases need far more FE than an MBD2 energy storage can hold.
 */
public final class AnchorState {
    public static final String KEY = "anchor";

    /** A capsule nobody has opened yet: where it is, and where the Anchor says it is. */
    public record Landed(BlockPos pos, String dimension, int nearX, int nearZ, int distance, int direction) {
    }

    /** Index of the phase the Anchor works on; the number of phases once all are done. */
    public int phase;
    /** Delivered items of this phase, by item ID. */
    public final Map<String, Integer> delivered = new TreeMap<>();
    /** FE charged for this phase. */
    public long charge;
    /** Phase whose capsule is being called again, or -1, and the FE charged for it. */
    public int calling = -1;
    public long callCharge;
    /** Finished phases whose first capsule was not called yet; it is free. */
    public final Set<Integer> free = new TreeSet<>();
    /** Phase whose capsule is on its way down, or -1. */
    public int landing = -1;
    /** Phase whose capsule the player chose to call, or -1 for the latest. */
    public int selected = -1;
    /** Game time at which the ship began to come down, or 0, and whether its arrival was announced. */
    public long ship;
    public boolean arrived;
    /** Whether it is charging, and with how much FE per tick. */
    public boolean charging;
    public long power;
    public final List<Landed> capsules = new ArrayList<>();

    public static AnchorState of(MBDMachine machine) {
        return read(machine.getCustomData().getCompound(FabCore.MOD_ID).getCompound(KEY));
    }

    public static AnchorState read(CompoundTag tag) {
        AnchorState s = new AnchorState();
        s.phase = tag.getInt("phase");
        CompoundTag items = tag.getCompound("delivered");
        items.getAllKeys().forEach(k -> s.delivered.put(k, items.getInt(k)));
        s.charge = tag.getLong("charge");
        s.calling = tag.getInt("calling") - 1;
        s.callCharge = tag.getLong("call_charge");
        for (int i : tag.getIntArray("free")) {
            s.free.add(i);
        }
        s.landing = tag.getInt("landing") - 1;
        s.selected = tag.getInt("selected") - 1;
        s.ship = tag.getLong("ship");
        s.arrived = tag.getBoolean("arrived");
        s.charging = tag.getBoolean("charging");
        s.power = tag.getLong("power");
        for (Tag t : tag.getList("capsules", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            s.capsules.add(new Landed(BlockPos.of(c.getLong("pos")), c.getString("dimension"), c.getInt("x"), c.getInt("z"),
                    c.getInt("distance"), c.getInt("direction")));
        }
        return s;
    }

    public CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("phase", phase);
        CompoundTag items = new CompoundTag();
        delivered.forEach(items::putInt);
        tag.put("delivered", items);
        tag.putLong("charge", charge);
        tag.putInt("calling", calling + 1); // so a missing value is "none"
        tag.putLong("call_charge", callCharge);
        tag.putIntArray("free", List.copyOf(free));
        tag.putInt("landing", landing + 1);
        tag.putInt("selected", selected + 1);
        tag.putLong("ship", ship);
        tag.putBoolean("arrived", arrived);
        tag.putBoolean("charging", charging);
        tag.putLong("power", power);
        ListTag list = new ListTag();
        for (Landed c : capsules) {
            CompoundTag t = new CompoundTag();
            t.putLong("pos", c.pos().asLong());
            t.putString("dimension", c.dimension());
            t.putInt("x", c.nearX());
            t.putInt("z", c.nearZ());
            t.putInt("distance", c.distance());
            t.putInt("direction", c.direction());
            list.add(t);
        }
        tag.put("capsules", list);
        return tag;
    }

    /** Whether there is anything to lose with the controller. */
    public boolean started() {
        return phase > 0 || !delivered.isEmpty() || charge > 0 || !capsules.isEmpty();
    }

    /** Puts the state into the machine's custom data, if it changed. */
    public void save(MBDMachine machine) {
        CompoundTag tag = write();
        if (tag.equals(machine.getCustomData().getCompound(FabCore.MOD_ID).getCompound(KEY))) {
            return;
        }
        CompoundTag copy = machine.getCustomData().copy();
        CompoundTag own = copy.getCompound(FabCore.MOD_ID);
        own.put(KEY, tag);
        copy.put(FabCore.MOD_ID, own);
        machine.setCustomData(copy);
    }
}
