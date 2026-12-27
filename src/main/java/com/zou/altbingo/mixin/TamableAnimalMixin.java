package com.zou.altbingo.mixin;

import com.zou.altbingo.events.DogLegion;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TamableAnimal.class)
public abstract class TamableAnimalMixin {
    @Inject(method = "tame", at = @At("TAIL"))
    private void altbingo$onTamed(Player player, CallbackInfo ci) {
        TamableAnimal animal = (TamableAnimal) (Object) this;
        if (animal instanceof Wolf wolf && wolf.isTame() && wolf.getOwner() == player) {
            DogLegion.onAnimalTamed(wolf, player);
        }
    }
}
