package com.zou.altbingo.mixin;

import com.zou.altbingo.events.WardenProjectileDistractionAdvancementHandler;
import net.minecraft.world.entity.monster.warden.Warden;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Warden.class)
public abstract class WardenMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void altbingo$onWardenTick(CallbackInfo ci) {
        WardenProjectileDistractionAdvancementHandler.onWardenTick((Warden) (Object) this);
    }
}
