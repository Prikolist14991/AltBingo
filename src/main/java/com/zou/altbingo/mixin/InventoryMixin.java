package com.zou.altbingo.mixin;

import com.zou.altbingo.events.ContainerItemAcquisitionHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Inventory.class)
public abstract class InventoryMixin {
    @Inject(method = "setItem", at = @At("TAIL"))
    private void altbingo$onItemSet(int slot, ItemStack stack, CallbackInfo ci) {
        markPlayerInventoryChanged();
    }

    @Inject(method = "setChanged", at = @At("TAIL"))
    private void altbingo$onInventoryChanged(CallbackInfo ci) {
        markPlayerInventoryChanged();
    }

    private void markPlayerInventoryChanged() {
        Inventory inventory = (Inventory) (Object) this;
        if (inventory.player instanceof ServerPlayer player) {
            ContainerItemAcquisitionHandler.onInventoryChanged(player);
        }
    }
}
