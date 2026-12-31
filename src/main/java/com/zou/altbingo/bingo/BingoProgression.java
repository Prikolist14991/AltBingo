package com.zou.altbingo.bingo;

import com.zou.altbingo.worldgen.BingoWorldConfig;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.Set;

public final class BingoProgression {
    private static final Set<ResourceLocation> NETHER_MOBS = targets(
            "strider", "blaze", "magma_cube", "ghast", "wither_skeleton", "piglin",
            "hoglin", "zombified_piglin", "wither", "zoglin", "piglin_brute");
    private static final Set<ResourceLocation> END_MOBS = targets("shulker", "ender_dragon", "endermite");

    private static final Set<ResourceLocation> NETHER_ITEMS = targets(
            "blaze_rod", "ender_eye", "lodestone", "netherite_sword", "nether_star", 
            "nether_wart", "wither_skeleton_skull", "brewing_stand", "ender_pearl", "gold_block",
            "netherite_upgrade_smithing_template","soul_speed",
            "enchanting_table","nether_quartz", "observer", "comparator", "repeater", "redstone_lamp", "sticky_piston",
            "experience_bottle", "magma_cream", "music_disc_pigstep");
    private static final Set<ResourceLocation> END_ITEMS = targets(
            "elytra", "dragon_breath", "shulker_shell", 
            "dragon_egg", "end_crystal","chorus_fruit");

    private static final Set<ResourceLocation> NETHER_ADVANCEMENTS = targets(
            "nether/uneasy_alliance", "nether/summon_wither", "adventure/whos_the_pillager_now",
            "adventure/who_is_cutting_onions", "nether/return_to_sender", "nether/cover_me_in_debris", 
            "nether/explore_nether", "story/follow_ender_eye", "nether/ride_strider", "nether/distract_piglin" , 
            "nether/charge_respawn_anchor", "story/enter_the_nether", "nether/obtain_blaze_rod",
            "nether/brew_potion", "nether/obtain_ancient_debris", "nether/find_fortress",
            "nether/ride_strider_in_overworld_lava", "nether/find_bastion", "nether/all_potions",
            "altbingo:explosive_revenge", "altbingo:sponge_in_nether");

    private static final Set<ResourceLocation> END_ADVANCEMENTS = targets(
            "end/kill_dragon", "end/dragon_egg", "end/respawn_dragon", "end/find_end_city",
            "husbandry/complete_catalogue", "husbandry/balanced_diet", "adventure/kill_all_mobs",
            "end/enter_end_gateway", "story/enter_the_end", "adventure/adventuring_time",
            "altbingo:wth_u_doing", "altbingo:pumpkinteam", "altbingo:nice_trim",
            "altbingo:second_arrival", "altbingo:catapult", "altbingo:fast_arrows");

    private BingoProgression() {
    }

    public static boolean canAccessDimension(BingoWorldConfig config, int boardsCompleted,
                                             ResourceKey<Level> dimension) {
        return boardsCompleted >= requiredBingos(config.bingoCount(), dimension);
    }

    public static int requiredBingos(int bingoCount, ResourceKey<Level> dimension) {
        int count = BingoWorldConfig.clampCount(bingoCount);
        if (dimension.equals(Level.NETHER)) {
            return count == 1 ? 0 : 1;
        }
        if (dimension.equals(Level.END)) {
            return count == 1 ? 1 : 2;
        }
        return 0;
    }

    public static boolean isTargetAvailable(BingoCardType type, ResourceLocation target,
                                            BingoWorldConfig config, int boardsCompleted) {
        if (requiresNether(type, target)
                && !canAccessDimension(config, boardsCompleted, Level.NETHER)) {
            return false;
        }
        return !requiresEnd(type, target)
                || canAccessDimension(config, boardsCompleted, Level.END);
    }

    private static boolean requiresNether(BingoCardType type, ResourceLocation target) {
        return switch (type) {
            case MOB_KILL -> NETHER_MOBS.contains(target);
            case ITEM -> NETHER_ITEMS.contains(target);
            case ADVANCEMENT -> NETHER_ADVANCEMENTS.contains(target);
        };
    }

    private static boolean requiresEnd(BingoCardType type, ResourceLocation target) {
        return switch (type) {
            case MOB_KILL -> END_MOBS.contains(target);
            case ITEM -> END_ITEMS.contains(target);
            case ADVANCEMENT -> END_ADVANCEMENTS.contains(target);
        };
    }

    private static Set<ResourceLocation> targets(String... paths) {
        return java.util.Arrays.stream(paths)
                .map(ResourceLocation::parse)
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
    }
}
