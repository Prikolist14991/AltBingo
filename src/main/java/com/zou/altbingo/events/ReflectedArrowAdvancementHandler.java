package com.zou.altbingo.events;

import com.zou.altbingo.AltBingo;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = AltBingo.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ReflectedArrowAdvancementHandler {
    private static final String REFLECTED_BY_TAG = "altbingo_reflected_by";
    private static final ResourceLocation ADVANCEMENT_ID =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MODID, "dnt_shoot");
    private static final String CRITERION = "reflected_arrow_kill";

    private ReflectedArrowAdvancementHandler() {
    }

    @SubscribeEvent
    public static void onShieldBlock(ShieldBlockEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!(event.getDamageSource().getDirectEntity() instanceof AbstractArrow arrow)) {
            return;
        }

        arrow.getPersistentData().putUUID(REFLECTED_BY_TAG, player.getUUID());
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide || event.getEntity() instanceof Player) {
            return;
        }
        if (!(event.getSource().getDirectEntity() instanceof AbstractArrow arrow)
                || !arrow.getPersistentData().hasUUID(REFLECTED_BY_TAG)) {
            return;
        }

        UUID reflectorId = arrow.getPersistentData().getUUID(REFLECTED_BY_TAG);
        ServerPlayer reflector = event.getEntity().level().getServer().getPlayerList().getPlayer(reflectorId);
        if (reflector == null) {
            return;
        }

        Advancement advancement = reflector.getServer().getAdvancements().getAdvancement(ADVANCEMENT_ID);
        if (advancement == null) {
            AltBingo.LOGGER.error("[AltBingo] advancement {} is missing", ADVANCEMENT_ID);
            return;
        }

        arrow.getPersistentData().remove(REFLECTED_BY_TAG);
        reflector.getAdvancements().award(advancement, CRITERION);
    }
}
