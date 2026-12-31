package com.zou.altbingo.mixin;

import com.zou.altbingo.events.WardenProjectileDistractionAdvancementHandler;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventDispatcher;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameEventDispatcher.class)
public abstract class GameEventDispatcherMixin {
    @Shadow
    @Final
    private ServerLevel level;

    @Inject(method = "post", at = @At("HEAD"))
    private void altbingo$onGameEvent(Holder<GameEvent> event, Vec3 position, GameEvent.Context context,
                                      CallbackInfo ci) {
        if (event.is(GameEvent.PROJECTILE_LAND) && context.sourceEntity() instanceof Projectile projectile) {
            WardenProjectileDistractionAdvancementHandler.onProjectileLand(level, projectile, position);
        }
    }
}
