package com.zou.altbingo.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public final class SpecialAdvancementData extends SavedData {
    private static final String DATA_NAME = "altbingo_special_advancements";
    private static final String TAG_DRAGON_KILLED = "dragonKilledInEnd";
    private static final String TAG_DRAGON_RESPAWNED = "dragonRespawnedInEnd";
    private static final String TAG_WITHER_IN_END = "witherSummonedInEnd";
    private static final Factory<SpecialAdvancementData> FACTORY =
            new Factory<>(SpecialAdvancementData::new, SpecialAdvancementData::load, null);

    private boolean dragonKilledInEnd;
    private boolean dragonRespawnedInEnd;
    private boolean witherSummonedInEnd;

    private SpecialAdvancementData() {
    }

    public static SpecialAdvancementData get(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        return overworld.getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    public boolean markDragonKilledInEnd() {
        if (this.dragonKilledInEnd) {
            return false;
        }
        this.dragonKilledInEnd = true;
        this.setDirty();
        return true;
    }

    public boolean markDragonRespawnedInEnd() {
        if (!this.dragonKilledInEnd || this.dragonRespawnedInEnd) {
            return false;
        }
        this.dragonRespawnedInEnd = true;
        this.setDirty();
        return true;
    }

    public boolean markWitherSummonedInEnd() {
        if (this.witherSummonedInEnd) {
            return false;
        }
        this.witherSummonedInEnd = true;
        this.setDirty();
        return true;
    }

    public boolean hasBothBossesInEnd() {
        return this.dragonRespawnedInEnd && this.witherSummonedInEnd;
    }

    public boolean hasDragonBeenKilled() {
        return this.dragonKilledInEnd;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putBoolean(TAG_DRAGON_KILLED, this.dragonKilledInEnd);
        tag.putBoolean(TAG_DRAGON_RESPAWNED, this.dragonRespawnedInEnd);
        tag.putBoolean(TAG_WITHER_IN_END, this.witherSummonedInEnd);
        return tag;
    }

    public static SpecialAdvancementData load(CompoundTag tag, HolderLookup.Provider provider) {
        SpecialAdvancementData data = new SpecialAdvancementData();
        data.dragonKilledInEnd = tag.getBoolean(TAG_DRAGON_KILLED);
        data.dragonRespawnedInEnd = tag.getBoolean(TAG_DRAGON_RESPAWNED);
        data.witherSummonedInEnd = tag.getBoolean(TAG_WITHER_IN_END);
        return data;
    }
}
