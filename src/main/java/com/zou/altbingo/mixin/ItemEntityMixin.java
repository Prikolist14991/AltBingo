package com.zou.altbingo.mixin;

import com.zou.altbingo.events.CollectorAdvancementHandler;
import com.zou.altbingo.events.ItemPickupHandler;
import com.zou.altbingo.events.SpecialAdvancementHandler;
import com.zou.altbingo.events.TechAdvancementHandler;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @Unique
    private ItemStack altbingo$stackBeforePickup;

    @Inject(method = "playerTouch", at = @At("HEAD"))
    private void altbingo$beforePickup(Player player, CallbackInfo ci) {
        altbingo$stackBeforePickup = ((ItemEntity) (Object) this).getItem().copy();
    }

    @Inject(method = "playerTouch", at = @At("RETURN"))
    private void altbingo$afterPickup(Player player, CallbackInfo ci) {
        ItemEntity itemEntity = (ItemEntity) (Object) this;
        ItemStack before = altbingo$stackBeforePickup;
        altbingo$stackBeforePickup = null;
        if (before == null || before.isEmpty() || !(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)) {
            return;
        }
        int pickedUpCount = before.getCount() - itemEntity.getItem().getCount();
        if (pickedUpCount <= 0) {
            return;
        }
        before.setCount(pickedUpCount);
        ItemPickupHandler.onItemAcquired(serverPlayer, before);
        TechAdvancementHandler.onItemAcquired(serverPlayer, before);
        CollectorAdvancementHandler.onItemAcquired(serverPlayer, before);
        SpecialAdvancementHandler.onItemPickup(serverPlayer, itemEntity, before);
    }
}
