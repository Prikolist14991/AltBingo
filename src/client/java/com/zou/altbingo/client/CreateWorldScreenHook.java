package com.zou.altbingo.client;

import com.zou.altbingo.AltBingo;
import com.zou.altbingo.client.screens.BingoSettingsTab;
import com.zou.altbingo.mixin.ScreenAccess;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;


public final class CreateWorldScreenHook {
    private CreateWorldScreenHook() {
    }

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof CreateWorldScreen createWorldScreen) {
                injectBingoTab(createWorldScreen);
            }
        });
    }

    private static void injectBingoTab(CreateWorldScreen screen) {
        try {
            injectBingoTabFields(screen);
        } catch (ReflectiveOperationException | RuntimeException e) {
            AltBingo.LOGGER.warn("[AltBingo] could not add the Bingo tab to the world creation screen", e);
        }
    }

    private static void injectBingoTabFields(CreateWorldScreen screen) throws ReflectiveOperationException {
        TabManager tabManager = readField(screen, TabManager.class);
        TabNavigationBar currentBar = readField(screen, TabNavigationBar.class);
        if (tabManager == null || currentBar == null) {
            AltBingo.LOGGER.warn("[AltBingo] TabManager/TabNavigationBar not found; Bingo tab skipped");
            return;
        }

        List<Tab> tabs = existingTabs(currentBar);
        if (tabs.isEmpty()) {
            AltBingo.LOGGER.warn("[AltBingo] no vanilla tabs exposed; Bingo tab skipped");
            return;
        }

        Tab selected = tabManager.getCurrentTab();
        tabs.add(new BingoSettingsTab());

        TabNavigationBar rebuilt = TabNavigationBar.builder(tabManager, screen.width)
                .addTabs(tabs.toArray(new Tab[0]))
                .build();

        if (!writeField(screen, TabNavigationBar.class, rebuilt)) {
            AltBingo.LOGGER.warn("[AltBingo] could not replace CreateWorldScreen.tabNavigationBar");
            return;
        }

        removeWidgetFromScreen(screen, currentBar);
        ((ScreenAccess) screen).altbingo$addRenderableWidget(rebuilt);
        int selectedIndex = tabs.indexOf(selected);
        rebuilt.selectTab(selectedIndex < 0 ? 0 : selectedIndex, false);
        screen.repositionElements();
    }


    private static List<Tab> existingTabs(TabNavigationBar bar) {
        List<Tab> tabs = new ArrayList<>();
        for (GuiEventListener child : bar.children()) {
            if (child instanceof TabButton button) {
                Tab tab = button.tab();
                if (tab != null && !(tab instanceof BingoSettingsTab)) {
                    tabs.add(tab);
                }
            }
        }
        return tabs;
    }

    private static <T> T readField(Object owner, Class<T> fieldType) throws ReflectiveOperationException {
        Field field = findField(owner.getClass(), fieldType);
        if (field == null) {
            return null;
        }
        field.setAccessible(true);
        return fieldType.cast(field.get(owner));
    }

    private static <T> boolean writeField(Object owner, Class<T> fieldType, T value) throws ReflectiveOperationException {
        Field field = findField(owner.getClass(), fieldType);
        if (field != null) {
            field.setAccessible(true);
            field.set(owner, value);
            return true;
        }
        return false;
    }

    private static Field findField(Class<?> type, Class<?> fieldType) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (field.getType() == fieldType) {
                    return field;
                }
            }
        }
        return null;
    }

    private static void removeWidgetFromScreen(CreateWorldScreen screen, GuiEventListener widget)
            throws ReflectiveOperationException {
        for (Class<?> type = screen.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!List.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                field.setAccessible(true);
                Object value = field.get(screen);
                if (value instanceof List<?> list) {
                    list.remove(widget);
                }
            }
        }
    }
}
