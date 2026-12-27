package com.zou.altbingo.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.zou.altbingo.AltBingo;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = AltBingo.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BingoKeyBindings {
    public static final KeyMapping OPEN_BOARD = new KeyMapping(
            "key.altbingo.open_board",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            "key.categories.altbingo"
    );

    private BingoKeyBindings() {
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(OPEN_BOARD);
    }
}
