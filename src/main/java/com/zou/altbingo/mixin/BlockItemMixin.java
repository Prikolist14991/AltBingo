package com.zou.altbingo.mixin;

import com.zou.altbingo.events.CollectorAdvancementHandler;
import com.zou.altbingo.events.ExplorerAdvancementHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
    @Inject(method = "place", at = @At("RETURN"))
    private void altbingo$onBlockPlaced(BlockPlaceContext context,
                                        CallbackInfoReturnable<InteractionResult> cir) {
        if (!cir.getReturnValue().consumesAction()
                || !(context.getLevel() instanceof ServerLevel level)
                || !(context.getPlayer() instanceof ServerPlayer player)) {
            return;
        }
        var state = level.getBlockState(context.getClickedPos());
        CollectorAdvancementHandler.onBlockPlaced(level, player, state);
        ExplorerAdvancementHandler.onBlockPlaced(level, player, state);
    }
}
