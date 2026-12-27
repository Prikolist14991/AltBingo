package com.zou.altbingo.mixin;

import com.zou.altbingo.data.PersistentDataAccess;
import com.zou.altbingo.events.ExplorerAdvancementHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.MushroomCow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityPersistentDataMixin implements PersistentDataAccess {
    @Unique
    private CompoundTag altbingo$persistentData = new CompoundTag();

    @Override
    public CompoundTag altbingo$getPersistentData() {
        return altbingo$persistentData;
    }

    @Inject(method = "saveWithoutId", at = @At("TAIL"))
    private void altbingo$savePersistentData(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        if (!altbingo$persistentData.isEmpty()) {
            tag.put("altbingo_data", altbingo$persistentData.copy());
        }
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void altbingo$loadPersistentData(CompoundTag tag, CallbackInfo ci) {
        altbingo$persistentData = tag.getCompound("altbingo_data").copy();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void altbingo$onEntityTick(CallbackInfo ci) {
        Entity entity = (Entity) (Object) this;
        if (entity instanceof MushroomCow && entity.level() instanceof ServerLevel level) {
            ExplorerAdvancementHandler.onEntityTick(entity, level);
        }
    }
}
