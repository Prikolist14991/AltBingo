package com.zou.altbingo.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class BingoKeyBindings {
    public static final KeyMapping OPEN_BOARD = new KeyMapping(
            "key.altbingo.open_board",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            "key.categories.altbingo"
    );

    private BingoKeyBindings() {
    }

    public static void register() {
        KeyBindingHelper.registerKeyBinding(OPEN_BOARD);
    }
}
