package com.zou.altbingo.client.screens;

import com.zou.altbingo.bingo.theme.BingoTheme;
import com.zou.altbingo.bingo.theme.ThemeRegistry;
import com.zou.altbingo.client.ClientBingoState;
import com.zou.altbingo.client.BingoClientNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class BingoThemeScreen extends Screen {
    private final Screen parent;

    public BingoThemeScreen(Screen parent) {
        super(Component.translatable("bingo.theme.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int y = 50;

        for (BingoTheme theme : ThemeRegistry.all()) {
            if (ClientBingoState.playedThemes().contains(theme.id())) {
                continue;
            }
            this.addRenderableWidget(Button.builder(
                    theme.displayName(),
                    b -> chooseTheme(theme.id())
            ).bounds(centerX - 90, y, 180, 20).build());
            y += 24;
        }
    }

    private void chooseTheme(String id) {
        BingoClientNetworking.chooseTheme(id);
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 30, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        
    }
}
