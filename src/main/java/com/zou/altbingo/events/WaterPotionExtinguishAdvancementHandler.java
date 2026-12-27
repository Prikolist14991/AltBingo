package com.zou.altbingo.events;

import com.zou.altbingo.AltBingo;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;

public final class WaterPotionExtinguishAdvancementHandler {
    private static final ResourceLocation ADVANCEMENT_ID =
            new ResourceLocation(AltBingo.MOD_ID, "water_off_yourself");
    private static final String CRITERION = "extinguish_self_with_water";

    private WaterPotionExtinguishAdvancementHandler() {
    }

    public static void onPotionImpact(ThrownPotion potion, HitResult hit) {
        if (potion.level().isClientSide
                || !potion.getItem().is(Items.SPLASH_POTION)
                || PotionUtils.getPotion(potion.getItem()) != Potions.WATER
                || !(potion.getOwner() instanceof ServerPlayer player)
                || !player.isOnFire()) {
            return;
        }

        var impact = hit.getLocation();
        AABB splashArea = new AABB(
                impact.x - 4.0, impact.y - 2.0, impact.z - 4.0,
                impact.x + 4.0, impact.y + 2.0, impact.z + 4.0);
        if (!splashArea.intersects(player.getBoundingBox())) {
            return;
        }

        player.getServer().execute(() -> {
            if (player.isRemoved() || player.isOnFire()) {
                return;
            }
            awardAdvancement(player);
        });
    }

    private static void awardAdvancement(ServerPlayer player) {
        Advancement advancement = player.getServer().getAdvancements().getAdvancement(ADVANCEMENT_ID);
        if (advancement == null) {
            AltBingo.LOGGER.error("[AltBingo] advancement {} is missing", ADVANCEMENT_ID);
            return;
        }
        player.getAdvancements().award(advancement, CRITERION);
    }
}
