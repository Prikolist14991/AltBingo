package com.zou.altbingo.mixin;

import com.zou.altbingo.events.ReflectedArrowAdvancementHandler;
import com.zou.altbingo.events.SpecialAdvancementHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "dropAllDeathLoot", at = @At("HEAD"))
    private void altbingo$beginLoot(ServerLevel level, DamageSource source, CallbackInfo ci) {
        SpecialAdvancementHandler.beginLoot((LivingEntity) (Object) this, source);
    }

    @Inject(method = "dropAllDeathLoot", at = @At("RETURN"))
    private void altbingo$endLoot(ServerLevel level, DamageSource source, CallbackInfo ci) {
        SpecialAdvancementHandler.endLoot();
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void altbingo$onShieldBlock(DamageSource source, float amount,
                                        CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()
                && (Object) this instanceof ServerPlayer player
                && player.isBlocking()
                && source.getDirectEntity() instanceof AbstractArrow) {
            ReflectedArrowAdvancementHandler.onShieldBlock(player, source);
        }
    }
}
