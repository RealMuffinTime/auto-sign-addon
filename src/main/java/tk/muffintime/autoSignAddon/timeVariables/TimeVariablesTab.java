package tk.muffintime.autoSignAddon.timeVariables;

import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.tabs.Tab;
import meteordevelopment.meteorclient.gui.tabs.TabScreen;
import meteordevelopment.meteorclient.gui.tabs.WindowTabScreen;
import meteordevelopment.meteorclient.gui.widgets.containers.WTable;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import meteordevelopment.meteorclient.gui.widgets.pressable.WConfirmedMinus;
import meteordevelopment.meteorclient.settings.Settings;
import meteordevelopment.meteorclient.utils.misc.NbtUtils;
import net.minecraft.client.gui.screen.Screen;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public class TimeVariablesTab extends Tab {
    public TimeVariablesTab() {
        super("Time Variables");
    }

    @Override
    public TabScreen createScreen(GuiTheme theme) {
        return new TimeVariablesScreen(theme, this);
    }

    @Override
    public boolean isScreen(Screen screen) {
        return screen instanceof TimeVariablesScreen;
    }

    private static class TimeVariablesScreen extends WindowTabScreen {
        public TimeVariablesScreen(GuiTheme theme, Tab tab) {
            super(theme, tab);
        }

        @Override
        public void initWidgets() {
            WTable table = add(theme.table()).expandX().minWidth(400).widget();
            initTable(table);

            add(theme.horizontalSeparator()).expandX();

            WButton create = add(theme.button("Add time format")).expandX().widget();
            create.action = () -> mc.setScreen(new EditTimeVariableScreen(theme, null, this::reload));
        }

        private void initTable(WTable table) {
            table.clear();
            if (TimeVariables.get().isEmpty()) return;

            for (TimeVariable timeVariable : TimeVariables.get()) {
                String formated;
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(timeVariable.format.get(), Locale.US);
                    ZoneId zoneId = ZoneId.of(timeVariable.timezone.get());
                    formated = ZonedDateTime.now(zoneId).format(formatter);
                } catch (Exception e) {
                    formated = "Invalid format";
                }
                table.add(theme.label(formated + " (" + timeVariable.starscriptVariableName.get() + ")"));

                WButton edit = table.add(theme.button(GuiRenderer.EDIT)).expandCellX().right().widget();
                edit.action = () -> mc.setScreen(new EditTimeVariableScreen(theme, timeVariable, this::reload));

                WConfirmedMinus remove = table.add(theme.confirmedMinus()).widget();
                remove.action = () -> {
                    TimeVariables.get().remove(timeVariable);
                    reload();
                };

                table.row();
            }
        }

        @Override
        public boolean toClipboard() {
            return NbtUtils.toClipboard(TimeVariables.get());
        }

        @Override
        public boolean fromClipboard() {
            return NbtUtils.fromClipboard(TimeVariables.get());
        }
    }

    private static class EditTimeVariableScreen extends TimeVariablesEditScreen<TimeVariable> {
        public EditTimeVariableScreen(GuiTheme theme, TimeVariable value, Runnable reload) {
            super(theme, value, reload);
        }

        @Override
        public TimeVariable create() {
            return new TimeVariable();
        }

        @Override
        public boolean save() {
            if (value.format.get().isBlank()
                || value.starscriptVariableName.get().isEmpty()
            ) return false;

            try {
                DateTimeFormatter.ofPattern(value.format.get());
                ZoneId.of(value.timezone.get());
            } catch (Exception e) {
                return false;
            }

            if (isNew) {
                for (TimeVariable m : TimeVariables.get()) {
                    if (value.equals(m)) return false;
                }
            }

            if (isNew) TimeVariables.get().add(value);
            else TimeVariables.get().save();

            return true;
        }

        @Override
        public Settings getSettings() {
            return value.settings;
        }
    }
}
