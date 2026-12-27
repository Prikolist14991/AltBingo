package com.zou.altbingo.client;

import com.zou.altbingo.AltBingo;
import com.zou.altbingo.client.screens.BingoSettingsTab;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;


@Mod.EventBusSubscriber(modid = AltBingo.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class CreateWorldScreenHook {
    private CreateWorldScreenHook() {
    }

    @SubscribeEvent
    public static void onCreateWorldScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof CreateWorldScreen screen)) {
            return;
        }
        try {
            injectBingoTab(event, screen);
        } catch (ReflectiveOperationException | RuntimeException e) {
            AltBingo.LOGGER.warn("[AltBingo] could not add the Bingo tab to the world creation screen", e);
        }
    }

    private static void injectBingoTab(ScreenEvent.Init.Post event, CreateWorldScreen screen) throws ReflectiveOperationException {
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

        event.removeListener(currentBar);
        event.addListener(rebuilt);
        if (!writeField(screen, TabNavigationBar.class, rebuilt)) {
            AltBingo.LOGGER.warn("[AltBingo] could not replace CreateWorldScreen.tabNavigationBar");
            event.removeListener(rebuilt);
            event.addListener(currentBar);
            return;
        }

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
}
