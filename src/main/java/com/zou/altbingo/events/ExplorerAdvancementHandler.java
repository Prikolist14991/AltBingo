package com.zou.altbingo.events;

import com.zou.altbingo.AltBingo;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Mod.EventBusSubscriber(modid = AltBingo.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ExplorerAdvancementHandler {
    private static final ResourceLocation TOMB_RAIDER =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MODID, "tomb_raider");
    private static final ResourceLocation SECOND_ARRIVAL =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MODID, "second_arrival");
    private static final ResourceLocation SPONGE_IN_NETHER =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MODID, "sponge_in_nether");
    private static final ResourceLocation LATE_SETTLERS =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MODID, "late_settlers");

    private static final String TAG_DUNGEON_TYPES = "altbingo_explorer_dungeon_types";
    private static final String TAG_END_PORTALS = "altbingo_explorer_end_portals";
    private static final String TAG_PENDING_END_PORTAL = "altbingo_explorer_pending_end_portal";
    private static final String TAG_MOOSHROOM_IN_VILLAGE = "altbingo_explorer_mooshroom_in_village";
    private static final int REQUIRED_DUNGEON_TYPES = 5;
    private static final double MOOSHROOM_PLAYER_RADIUS = 16.0;

    private static final List<ResourceKey<Structure>> DUNGEON_STRUCTURES = List.of(
            structure("ancient_city"),
            structure("bastion_remnant"),
            structure("buried_treasure"),
            structure("desert_pyramid"),
            structure("end_city"),
            structure("fortress"),
            structure("igloo"),
            structure("jungle_pyramid"),
            structure("mansion"),
            structure("mineshaft"),
            structure("monument"),
            structure("ocean_ruin"),
            structure("pillager_outpost"),
            structure("ruined_portal"),
            structure("shipwreck"),
            structure("stronghold"),
            structure("swamp_hut")
    );

    private ExplorerAdvancementHandler() {
    }

    @SubscribeEvent
    public static void onEnteringSection(EntityEvent.EnteringSection event) {
        Entity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }

        if (entity instanceof ServerPlayer player) {
            recordDungeonVisit(player);
        } else if (entity instanceof MushroomCow mooshroom) {
            checkMooshroomInVillage(level, mooshroom);
        }
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level
                && event.getEntity() instanceof MushroomCow mooshroom) {
            mooshroom.getPersistentData().putBoolean(
                    TAG_MOOSHROOM_IN_VILLAGE, level.isVillage(mooshroom.blockPosition()));
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            recordDungeonVisit(player);
        }
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        recordDungeonVisit(player);
        if (!event.getTo().equals(Level.END)) {
            player.getPersistentData().remove(TAG_PENDING_END_PORTAL);
            return;
        }

        CompoundTag playerData = player.getPersistentData();
        String portalKey = playerData.getString(TAG_PENDING_END_PORTAL);
        playerData.remove(TAG_PENDING_END_PORTAL);
        if (portalKey.isEmpty()) {
            return;
        }

        ListTag portals = playerData.getList(TAG_END_PORTALS, Tag.TAG_STRING);
        if (contains(portals, portalKey)) {
            return;
        }
        portals.add(StringTag.valueOf(portalKey));
        playerData.put(TAG_END_PORTALS, portals);
        if (portals.size() >= 2) {
            award(player, SECOND_ARRIVAL, "enter_second_end_portal");
        }
    }

    @SubscribeEvent
    public static void onTravelToDimension(EntityTravelToDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        CompoundTag playerData = player.getPersistentData();
        playerData.remove(TAG_PENDING_END_PORTAL);
        if (!event.getDimension().equals(Level.END)
                || !(player.level() instanceof ServerLevel level)) {
            return;
        }

        String portalKey = findEndPortalKey(level, player.blockPosition());
        if (portalKey != null) {
            playerData.putString(TAG_PENDING_END_PORTAL, portalKey);
        }
    }

    @SubscribeEvent
    public static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || !level.dimension().equals(Level.NETHER)
                || !(event.getEntity() instanceof ServerPlayer player)
                || !(event.getState().is(Blocks.SPONGE) || event.getState().is(Blocks.WET_SPONGE))) {
            return;
        }

        award(player, SPONGE_IN_NETHER, "place_sponge_in_nether");
    }

    private static void recordDungeonVisit(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos position = player.blockPosition();
        CompoundTag playerData = player.getPersistentData();
        ListTag visited = playerData.getList(TAG_DUNGEON_TYPES, Tag.TAG_STRING);

        for (ResourceKey<Structure> structureKey : DUNGEON_STRUCTURES) {
            StructureStart start = level.structureManager().getStructureWithPieceAt(position, structureKey);
            if (start.isValid()) {
                String structureId = structureKey.location().toString();
                if (!contains(visited, structureId)) {
                    visited.add(StringTag.valueOf(structureId));
                }
            }
        }

        playerData.put(TAG_DUNGEON_TYPES, visited);
        if (visited.size() >= REQUIRED_DUNGEON_TYPES) {
            award(player, TOMB_RAIDER, "visit_five_dungeon_types");
        }
    }

    private static void checkMooshroomInVillage(ServerLevel level, MushroomCow mooshroom) {
        boolean inVillage = level.isVillage(mooshroom.blockPosition());
        CompoundTag mooshroomData = mooshroom.getPersistentData();
        boolean wasInVillage = mooshroomData.getBoolean(TAG_MOOSHROOM_IN_VILLAGE);
        mooshroomData.putBoolean(TAG_MOOSHROOM_IN_VILLAGE, inVillage);
        if (!inVillage || wasInVillage) {
            return;
        }

        if (mooshroom.getLeashHolder() instanceof ServerPlayer player) {
            award(player, LATE_SETTLERS, "bring_mooshroom_to_village");
            return;
        }

        Player nearestPlayer = level.getNearestPlayer(mooshroom, MOOSHROOM_PLAYER_RADIUS);
        if (nearestPlayer instanceof ServerPlayer player) {
            award(player, LATE_SETTLERS, "bring_mooshroom_to_village");
        }
    }

    private static String findEndPortalKey(ServerLevel level, BlockPos entityPosition) {
        BlockPos portal = null;
        double closestDistance = Double.MAX_VALUE;
        for (int x = -2; x <= 2; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -2; z <= 2; z++) {
                    BlockPos candidate = entityPosition.offset(x, y, z);
                    if (!level.getBlockState(candidate).is(Blocks.END_PORTAL)) {
                        continue;
                    }
                    double distance = candidate.distToCenterSqr(entityPosition.getX(), entityPosition.getY(),
                            entityPosition.getZ());
                    if (distance < closestDistance) {
                        closestDistance = distance;
                        portal = candidate;
                    }
                }
            }
        }
        if (portal == null) {
            return null;
        }

        Set<BlockPos> portalBlocks = new HashSet<>();
        ArrayDeque<BlockPos> pending = new ArrayDeque<>();
        pending.add(portal);
        portalBlocks.add(portal);
        while (!pending.isEmpty()) {
            BlockPos current = pending.removeFirst();
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos neighbor = current.relative(direction);
                if (level.getBlockState(neighbor).is(Blocks.END_PORTAL) && portalBlocks.add(neighbor)) {
                    pending.addLast(neighbor);
                }
            }
        }

        BlockPos anchor = portalBlocks.stream().min(BlockPos::compareTo).orElse(portal);
        return level.dimension().location() + ":" + anchor.asLong();
    }

    private static ResourceKey<Structure> structure(String path) {
        return ResourceKey.create(Registries.STRUCTURE, ResourceLocation.withDefaultNamespace(path));
    }

    private static boolean contains(ListTag values, String expected) {
        for (int i = 0; i < values.size(); i++) {
            if (values.getString(i).equals(expected)) {
                return true;
            }
        }
        return false;
    }

    private static void award(ServerPlayer player, ResourceLocation advancementId, String criterion) {
        Advancement advancement = player.getServer().getAdvancements().getAdvancement(advancementId);
        if (advancement == null) {
            AltBingo.LOGGER.error("[AltBingo] advancement {} is missing", advancementId);
            return;
        }
        player.getAdvancements().award(advancement, criterion);
    }
}
