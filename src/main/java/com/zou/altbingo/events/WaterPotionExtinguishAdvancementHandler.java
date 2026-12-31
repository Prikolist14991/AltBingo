package com.zou.altbingo.events;

import com.zou.altbingo.AltBingo;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public final class WaterPotionExtinguishAdvancementHandler {
    private static final ResourceLocation ADVANCEMENT_ID =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MOD_ID, "water_off_yourself");
    private static final String CRITERION = "extinguish_self_with_water";
    private static final List<PendingDouse> PENDING_DOUSES = new ArrayList<>();

    private WaterPotionExtinguishAdvancementHandler() {
    }

    public static void onPotionImpact(ThrownPotion potion, HitResult hit) {
        if (!(potion.level() instanceof ServerLevel level)
                || !potion.getItem().is(Items.SPLASH_POTION)
                || !potion.getItem().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
                        .is(Potions.WATER)
                || !(potion.getOwner() instanceof ServerPlayer player)
                || !(hit instanceof BlockHitResult blockHit)) {
            return;
        }

        BlockPos blockPos = blockHit.getBlockPos();
        Direction direction = blockHit.getDirection();
        List<BlockPos> firePositions = new ArrayList<>();
        addFirePosition(level, firePositions, blockPos.relative(direction));
        addFirePosition(level, firePositions, blockPos);
        for (Direction horizontal : Direction.Plane.HORIZONTAL) {
            addFirePosition(level, firePositions, blockPos.relative(direction).relative(horizontal));
        }
        if (!firePositions.isEmpty()) {
            PENDING_DOUSES.add(new PendingDouse(level, player.getUUID(), firePositions));
        }
    }

    public static void onServerTick(MinecraftServer server) {
        Iterator<PendingDouse> pending = PENDING_DOUSES.iterator();
        while (pending.hasNext()) {
            PendingDouse douse = pending.next();
            pending.remove();
            boolean extinguishedFire = douse.firePositions().stream()
                    .anyMatch(position -> !douse.level().getBlockState(position).is(BlockTags.FIRE));
            if (extinguishedFire) {
                ServerPlayer player = server.getPlayerList().getPlayer(douse.playerId());
                if (player != null && !player.isRemoved()) {
                    awardAdvancement(player);
                }
            }
        }
    }

    public static void onServerStopped() {
        PENDING_DOUSES.clear();
    }

    private static void addFirePosition(ServerLevel level, List<BlockPos> positions, BlockPos position) {
        if (level.getBlockState(position).is(BlockTags.FIRE)) {
            positions.add(position.immutable());
        }
    }

    private static void awardAdvancement(ServerPlayer player) {
        AdvancementHolder advancement = player.getServer().getAdvancements().get(ADVANCEMENT_ID);
        if (advancement == null) {
            AltBingo.LOGGER.error("[AltBingo] advancement {} is missing", ADVANCEMENT_ID);
            return;
        }
        player.getAdvancements().award(advancement, CRITERION);
    }

    private record PendingDouse(ServerLevel level, UUID playerId, List<BlockPos> firePositions) {
    }
}
