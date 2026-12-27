package com.zou.altbingo.mixin;

import com.zou.altbingo.events.CollectorAdvancementHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SmithingMenu.class)
public abstract class SmithingMenuMixin {
    @Unique
    private ItemStack altbingo$trimTemplate;

    @Inject(method = "onTake", at = @At("HEAD"))
    private void altbingo$beforeTrimApply(Player player, ItemStack result, CallbackInfo ci) {
        Container inputs = ((ItemCombinerMenuAccessor) this).altbingo$getInputSlots();
        altbingo$trimTemplate = inputs.getItem(SmithingMenu.TEMPLATE_SLOT).copy();
    }

    @Inject(method = "onTake", at = @At("RETURN"))
    private void altbingo$afterTrimApply(Player player, ItemStack result, CallbackInfo ci) {
        ItemStack template = altbingo$trimTemplate;
        altbingo$trimTemplate = null;
        if (player instanceof ServerPlayer serverPlayer && template != null && !template.isEmpty()) {
            CollectorAdvancementHandler.onTrimApplied(serverPlayer, template);
        }
    }
}
