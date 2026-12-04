package tk.muffintime.autoSignAddon.timeVariables;

import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.Settings;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.utils.misc.ISerializable;
import meteordevelopment.meteorclient.utils.misc.MeteorStarscript;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import org.meteordev.starscript.value.Value;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;


public class TimeVariable implements ISerializable<TimeVariable> {
    public final Settings settings = new Settings();

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    public Setting<String> starscriptVariableName = sgGeneral.add(new StringSetting.Builder()
        .name("Starscript variable name")
        .description("The identifier of this Starscript variable.")
        .build()
    );

    public Setting<String> format = sgGeneral.add(new StringSetting.Builder()
        .name("Formatted time and date")
        .description("The formated being outputted by the time variable.")
        .onChanged(f -> updateVariable())
        .build()
    );

    public Setting<String> timezone = sgGeneral.add(new StringSetting.Builder()
        .name("Timezone")
        .description("Timezone in which this time variable is being outputted. Use a region-based timezone (e.g. Europe/Berlin) for DST support.")
        .onChanged(tz -> updateVariable())
        .build()
    );

    public TimeVariable() {}
    public TimeVariable(NbtElement tag) {
        fromTag((NbtCompound) tag);
    }

    private void updateVariable() {
        if (starscriptVariableName.get().isEmpty()) return;

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.get(), Locale.US);
            if (timezone.get().isEmpty()) timezone.set(ZoneId.systemDefault().getId());
            ZoneId zoneId = ZoneId.of(timezone.get());

            MeteorStarscript.ss.set(starscriptVariableName.get(), () -> Value.string(
                ZonedDateTime.now(zoneId).format(formatter)
            ));
        } catch (Exception e) {
            // Ignore
        }
    }

    @Override
    public NbtCompound toTag() {
        NbtCompound tag = new NbtCompound();

        tag.put("settings", settings.toTag());

        return tag;
    }

    @Override
    public TimeVariable fromTag(NbtCompound tag) {
        if (tag.contains("settings")) {
            settings.fromTag(tag.getCompoundOrEmpty("settings"));
        }

        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TimeVariable timeVariable = (TimeVariable) o;
        return Objects.equals(timeVariable.starscriptVariableName.get(), this.starscriptVariableName.get());
    }
}
