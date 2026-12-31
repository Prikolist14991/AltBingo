package com.zou.altbingo.mixin;

import com.zou.altbingo.events.AdvancementHandler;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerAdvancements.class)
public abstract class PlayerAdvancementsMixin {
    @Shadow
    private ServerPlayer player;

    @Inject(method = "award", at = @At("RETURN"))
    private void altbingo$onAdvancementEarn(AdvancementHolder advancement, String criterion,
                                             CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            AdvancementHandler.onAdvancementEarn(player, advancement);
        }
    }
}
