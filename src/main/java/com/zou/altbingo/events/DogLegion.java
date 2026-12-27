package com.zou.altbingo.events;

import com.zou.altbingo.AltBingo;
import net.minecraft.advancements.Advancement;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraftforge.event.entity.living.AnimalTameEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AltBingo.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DogLegion {
    private static final String TAG_TAMED_WOLVES = "altbingo_tamed_wolves";
    private static final int REQUIRED_WOLVES = 50;
    private static final ResourceLocation ADVANCEMENT_ID =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MODID, "dogs_legion");
    private static final String CRITERION = "tame_50_wolves";

    private DogLegion() {
    }

    @SubscribeEvent
    public static void onAnimalTamed(AnimalTameEvent event) {
        if (!(event.getAnimal() instanceof Wolf wolf)
                || !(event.getTamer() instanceof ServerPlayer player)) {
            return;
        }

        CompoundTag playerData = player.getPersistentData();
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

        Advancement advancement = player.getServer().getAdvancements().getAdvancement(ADVANCEMENT_ID);
        if (advancement == null) {
            AltBingo.LOGGER.error("[AltBingo] advancement {} is missing", ADVANCEMENT_ID);
            return;
        }
        player.getAdvancements().award(advancement, CRITERION);
    }
}
