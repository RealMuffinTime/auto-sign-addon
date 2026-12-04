package tk.muffintime.autoSignAddon.timeVariables;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.systems.System;
import meteordevelopment.meteorclient.systems.Systems;
import meteordevelopment.meteorclient.utils.misc.NbtUtils;
import net.minecraft.nbt.NbtCompound;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class TimeVariables extends System<TimeVariables> implements Iterable<TimeVariable> {
    private List<TimeVariable> timeVariables = new ArrayList<>();

    public TimeVariables() {
        super("timeVariables");
    }

    public static TimeVariables get() {
        return Systems.get(TimeVariables.class);
    }

    public void add(TimeVariable timeVariable) {
        timeVariables.add(timeVariable);
        MeteorClient.EVENT_BUS.subscribe(timeVariable);
        save();
    }

    public TimeVariable get(String variableIdentifier) {
        for (TimeVariable timeVariable : timeVariables) {
            if (timeVariable.starscriptVariableName.get().equalsIgnoreCase(variableIdentifier)) return timeVariable;
        }

        return null;
    }

    public List<TimeVariable> getAll() {
        return timeVariables;
    }

    public void remove(TimeVariable timeVariable) {
        if (timeVariables.remove(timeVariable)) {
            MeteorClient.EVENT_BUS.unsubscribe(timeVariable);
            save();
        }
    }

    public boolean isEmpty() {
        return timeVariables.isEmpty();
    }

    @Override
    public @NotNull Iterator<TimeVariable> iterator() {
        return timeVariables.iterator();
    }

    @Override
    public NbtCompound toTag() {
        NbtCompound tag = new NbtCompound();
        tag.put("timeVariables", NbtUtils.listToTag(timeVariables));
        return tag;
    }

    @Override
    public TimeVariables fromTag(NbtCompound tag) {
        for (TimeVariable timeVariable : timeVariables) MeteorClient.EVENT_BUS.unsubscribe(timeVariable);

        timeVariables = NbtUtils.listFromTag(tag.getListOrEmpty("timeVariables"), TimeVariable::new);

        for (TimeVariable timeVariable : timeVariables) MeteorClient.EVENT_BUS.subscribe(timeVariable);
        return this;
    }
}
