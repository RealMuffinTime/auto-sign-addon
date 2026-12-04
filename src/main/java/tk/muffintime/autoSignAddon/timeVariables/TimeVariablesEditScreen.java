package tk.muffintime.autoSignAddon.timeVariables;

import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.screens.EditSystemScreen;
import meteordevelopment.meteorclient.gui.widgets.containers.WContainer;
import meteordevelopment.meteorclient.gui.widgets.containers.WVerticalList;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import net.minecraft.util.Util;

public abstract class TimeVariablesEditScreen<TimeVariables> extends EditSystemScreen<TimeVariables> {

    public TimeVariablesEditScreen(GuiTheme theme, TimeVariables value, Runnable reload) {
        super(theme, value, reload);
    }

    @Override
    public void initWidgets() {
        WContainer settingsContainer = add(theme.verticalList()).expandX().minWidth(400).widget();
        settingsContainer.add(theme.settings(getSettings())).expandX();

        add(theme.horizontalSeparator()).expandX();

        WVerticalList list = theme.verticalList();

        WButton dateTimeFormatterDoc = theme.button("Open DateTimeFormatter documentation.");
        dateTimeFormatterDoc.action = () -> Util.getOperatingSystem().open("https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html");
        list.add(dateTimeFormatterDoc);

        WButton timezoneList = theme.button("Open timezone examples.");
        timezoneList.action = () -> Util.getOperatingSystem().open("https://en.wikipedia.org/wiki/List_of_tz_database_time_zones");
        list.add(timezoneList);

        add(list).expandX();

        add(theme.horizontalSeparator()).expandX();

        WButton done = add(theme.button(isNew ? "Create" : "Save")).expandX().widget();
        done.action = () -> {
            if (save()) close();
        };

        enterAction = done.action;
    }
}
