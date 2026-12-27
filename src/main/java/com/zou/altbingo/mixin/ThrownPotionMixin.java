package com.zou.altbingo.mixin;

import com.zou.altbingo.events.WaterPotionExtinguishAdvancementHandler;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownPotion.class)
public abstract class ThrownPotionMixin {
    @Inject(method = "onHit", at = @At("TAIL"))
    private void altbingo$onPotionImpact(HitResult hit, CallbackInfo ci) {
        WaterPotionExtinguishAdvancementHandler.onPotionImpact((ThrownPotion) (Object) this, hit);
    }
}
