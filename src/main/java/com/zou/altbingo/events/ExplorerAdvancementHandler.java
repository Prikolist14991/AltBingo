package com.zou.altbingo.events;

import com.zou.altbingo.data.PersistentEntityData;

import com.zou.altbingo.AltBingo;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ExplorerAdvancementHandler {
    private static final ResourceLocation TOMB_RAIDER =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MOD_ID, "tomb_raider");
    private static final ResourceLocation SECOND_ARRIVAL =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MOD_ID, "second_arrival");
    private static final ResourceLocation SPONGE_IN_NETHER =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MOD_ID, "sponge_in_nether");
    private static final ResourceLocation LATE_SETTLERS =
            ResourceLocation.fromNamespaceAndPath(AltBingo.MOD_ID, "late_settlers");

    private static final String TAG_DUNGEON_TYPES = "altbingo_explorer_dungeon_types";
    private static final String TAG_END_PORTALS = "altbingo_explorer_end_portals";
    private static final String TAG_PENDING_END_PORTAL = "altbingo_explorer_pending_end_portal";
    private static final String TAG_MOOSHROOM_IN_VILLAGE = "altbingo_explorer_mooshroom_in_village";
    private static final int REQUIRED_DUNGEON_TYPES = 5;
    private static final double MOOSHROOM_PLAYER_RADIUS = 16.0;
    private static final Map<UUID, Long> LAST_PLAYER_SECTIONS = new HashMap<>();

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

    public static void onPlayerTick(ServerPlayer player) {
        long section = SectionPos.of(player.blockPosition()).asLong();
        Long previous = LAST_PLAYER_SECTIONS.put(player.getUUID(), section);
        if (previous == null || previous != section) {
            recordDungeonVisit(player);
        }
    }

    public static void onEntityJoinLevel(Entity entity, ServerLevel level) {
        if (entity instanceof MushroomCow mooshroom) {
            PersistentEntityData.get(mooshroom).putBoolean(
                    TAG_MOOSHROOM_IN_VILLAGE, level.isVillage(mooshroom.blockPosition()));
        }
    }

    public static void onPlayerLogin(ServerPlayer player) {
        LAST_PLAYER_SECTIONS.remove(player.getUUID());
        recordDungeonVisit(player);
    }

    public static void onDimensionChange(ServerPlayer player, ResourceKey<Level> destination) {
        recordDungeonVisit(player);
        if (!destination.equals(Level.END)) {
            PersistentEntityData.get(player).remove(TAG_PENDING_END_PORTAL);
            return;
        }

        CompoundTag playerData = PersistentEntityData.get(player);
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

    public static void onTravelToDimension(ServerPlayer player, ResourceKey<Level> destination) {
        CompoundTag playerData = PersistentEntityData.get(player);
        playerData.remove(TAG_PENDING_END_PORTAL);
        if (!destination.equals(Level.END)
                || !(player.level() instanceof ServerLevel level)) {
            return;
        }

        String portalKey = findEndPortalKey(level, player.blockPosition());
        if (portalKey != null) {
            playerData.putString(TAG_PENDING_END_PORTAL, portalKey);
        }
    }

    public static void onBlockPlaced(ServerLevel level, ServerPlayer player, BlockState state) {
        if (!level.dimension().equals(Level.NETHER)
                || !(state.is(Blocks.SPONGE) || state.is(Blocks.WET_SPONGE))) {
            return;
        }

        award(player, SPONGE_IN_NETHER, "place_sponge_in_nether");
    }

    private static void recordDungeonVisit(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos position = player.blockPosition();
        CompoundTag playerData = PersistentEntityData.get(player);
        ListTag visited = playerData.getList(TAG_DUNGEON_TYPES, Tag.TAG_STRING);

        for (ResourceKey<Structure> structureKey : DUNGEON_STRUCTURES) {
            Structure structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(structureKey);
            if (structure == null) {
                continue;
            }
            StructureStart start = level.structureManager().getStructureWithPieceAt(position, structure);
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
        CompoundTag mooshroomData = PersistentEntityData.get(mooshroom);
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
        return ResourceKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath("minecraft", path));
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
        AdvancementHolder advancement = player.getServer().getAdvancements().get(advancementId);
        if (advancement == null) {
            AltBingo.LOGGER.error("[AltBingo] advancement {} is missing", advancementId);
            return;
        }

        player.getAdvancements().award(advancement, criterion);
    }

    public static void onEntityTick(Entity entity, ServerLevel level) {
        if (entity instanceof MushroomCow mooshroom) {
            checkMooshroomInVillage(level, mooshroom);
        }
    }

    public static void onPlayerLogout(ServerPlayer player) {
        LAST_PLAYER_SECTIONS.remove(player.getUUID());
    }
}
