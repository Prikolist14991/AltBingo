package com.zou.altbingo.events;

import com.zou.altbingo.data.PersistentEntityData;

import com.zou.altbingo.AltBingo;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;

public final class DogLegion {
    private static final String TAG_TAMED_WOLVES = "altbingo_tamed_wolves";
    private static final int REQUIRED_WOLVES = 50;
    private static final ResourceLocation ADVANCEMENT_ID =
            ResourceLocation.fromNamespaceAndPath("altbingo", "dogs_legion");
    private static final String CRITERION = "tame_50_wolves";

    private DogLegion() {
    }

    public static void onAnimalTamed(Wolf wolf, Player tamer) {
        if (!(tamer instanceof ServerPlayer player)) {
            return;
        }

        CompoundTag playerData = PersistentEntityData.get(player);
        ListTag tamedWolves = playerData.getList(TAG_TAMED_WOLVES, Tag.TAG_STRING);
        String wolfId = wolf.getUUID().toString();
        for (int i = 0; i < tamedWolves.size(); i++) {
            if (tamedWolves.getString(i).equals(wolfId)) {
                return;
            }
        }

        tamedWolves.add(StringTag.valueOf(wolfId));
        playerData.put(TAG_TAMED_WOLVES, tamedWolves);
        if (tamedWolves.size() < REQUIRED_WOLVES) {
            return;
        }

        AdvancementHolder advancement = player.getServer().getAdvancements().get(ADVANCEMENT_ID);
        if (advancement == null) {
            AltBingo.LOGGER.error("[AltBingo] advancement {} is missing", ADVANCEMENT_ID);
            return;
        }
        player.getAdvancements().award(advancement, CRITERION);
    }
}
