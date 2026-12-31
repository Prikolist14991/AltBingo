package com.zou.altbingo.mixin;

import com.zou.altbingo.events.ExplorerAdvancementHandler;
import com.zou.altbingo.events.WorldLoadHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.DimensionTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "changeDimension", at = @At("HEAD"), cancellable = true)
    private void altbingo$beforeDimensionChange(DimensionTransition transition,
                                                CallbackInfoReturnable<Entity> cir) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        ServerLevel destination = transition.newLevel();
        if (!WorldLoadHandler.canTravelToDimension(player, destination.dimension())) {
            cir.setReturnValue(null);
            return;
        }
        ExplorerAdvancementHandler.onTravelToDimension(player, destination.dimension());
    }
}
