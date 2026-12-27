package com.zou.altbingo.mixin;

import com.zou.altbingo.events.ContainerItemAcquisitionHandler;
import com.zou.altbingo.events.ExplorerAdvancementHandler;
import com.zou.altbingo.events.WorldLoadHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "initMenu", at = @At("TAIL"))
    private void altbingo$onMenuOpen(AbstractContainerMenu menu, CallbackInfo ci) {
        ContainerItemAcquisitionHandler.onContainerOpen((ServerPlayer) (Object) this, menu);
    }

    @Inject(method = "closeContainer", at = @At("HEAD"))
    private void altbingo$onMenuClose(CallbackInfo ci) {
        ContainerItemAcquisitionHandler.onContainerClose(
                ((ServerPlayer) (Object) this).containerMenu);
    }

    @Inject(method = "changeDimension", at = @At("HEAD"), cancellable = true)
    private void altbingo$beforeDimensionChange(ServerLevel destination,
                                                CallbackInfoReturnable<Entity> cir) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (!WorldLoadHandler.canTravelToDimension(player, destination.dimension())) {
            cir.setReturnValue(null);
            return;
        }
        ExplorerAdvancementHandler.onTravelToDimension(player, destination.dimension());
    }
}
