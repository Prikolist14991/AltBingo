package com.zou.altbingo.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

public final class PersistentEntityData {
    private PersistentEntityData() {
    }

    public static CompoundTag get(Entity entity) {
        return ((PersistentDataAccess) entity).altbingo$getPersistentData();
    }
}
