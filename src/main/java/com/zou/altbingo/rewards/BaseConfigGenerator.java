package com.zou.altbingo.rewards;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.zou.altbingo.AltBingo;
import com.zou.altbingo.worldgen.BingoWorldConfig;
import com.zou.altbingo.worldgen.BingoWorldConfigHolder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class BaseConfigGenerator {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<String> SMALL_REWARD_ITEMS = List.of(
            "minecraft:iron_nugget", "minecraft:gold_nugget", "minecraft:coal", "minecraft:copper_ingot",
            "minecraft:iron_ingot", "minecraft:gold_ingot", "minecraft:emerald", "minecraft:diamond",
            "minecraft:raw_iron", "minecraft:raw_copper", "minecraft:raw_gold", "minecraft:amethyst_shard",
            "minecraft:string", "minecraft:gunpowder", "minecraft:bone", "minecraft:arrow",
            "minecraft:feather", "minecraft:leather", "minecraft:rabbit_hide", "minecraft:rotten_flesh",
            "minecraft:slime_ball", "minecraft:ender_pearl", "minecraft:blaze_rod", "minecraft:ghast_tear",
            "minecraft:magma_cream", "minecraft:prismarine_shard", "minecraft:prismarine_crystals",
            "minecraft:ink_sac", "minecraft:glow_ink_sac", "minecraft:honey_bottle", "minecraft:honeycomb",
            "minecraft:wheat", "minecraft:carrot", "minecraft:potato", "minecraft:beetroot",
            "minecraft:pumpkin_pie", "minecraft:bread", "minecraft:cooked_beef", "minecraft:cooked_porkchop",
            "minecraft:cooked_chicken", "minecraft:golden_apple", "minecraft:obsidian", "minecraft:lapis_lazuli",
            "minecraft:quartz", "minecraft:firework_rocket", "minecraft:experience_bottle", "minecraft:iron_pickaxe",
            "minecraft:cooked_mutton", "minecraft:cooked_rabbit", "minecraft:cooked_cod", "minecraft:cooked_salmon",
            "minecraft:baked_potato", "minecraft:cookie", "minecraft:melon_slice", "minecraft:sweet_berries",
            "minecraft:glow_berries", "minecraft:flint", "minecraft:brick", "minecraft:clay_ball",
            "minecraft:paper", "minecraft:book", "minecraft:bucket", "minecraft:water_bucket",
            "minecraft:lava_bucket", "minecraft:phantom_membrane", "minecraft:nautilus_shell",
            "minecraft:heart_of_the_sea", "minecraft:chorus_fruit", "minecraft:netherite_scrap",
            "minecraft:ancient_debris", "minecraft:prismarine", "minecraft:golden_carrot"
    );
    private static final List<String> LINE_REWARD_ITEMS = List.of(
            "minecraft:diamond_block", "minecraft:emerald_block", "minecraft:golden_apple",
            "minecraft:enchanted_golden_apple", "minecraft:netherite_ingot", "minecraft:beacon",
            "minecraft:totem_of_undying", "minecraft:elytra", "minecraft:shulker_shell",
            "minecraft:nether_star", "minecraft:trident", "minecraft:diamond"
    );

    private BaseConfigGenerator() {
    }

    public static void ensureBaseConfig() {
        Path directory = BingoWorldConfigHolder.rewardDir();
        Path baseFile = directory.resolve("base.json");
        if (Files.exists(baseFile)) {
            return;
        }

        JsonObject root = new JsonObject();
        JsonObject smallRewards = new JsonObject();
        for (int bingoCount = 1; bingoCount <= 3; bingoCount++) {
            List<String> shuffled = new ArrayList<>(SMALL_REWARD_ITEMS);
            Collections.shuffle(shuffled, new Random());
            smallRewards.add(Integer.toString(bingoCount),
                    toJsonArray(shuffled.subList(0, BingoWorldConfig.MAX_SIZE * BingoWorldConfig.MAX_SIZE)));
        }
        root.add("smallRewards", smallRewards);

        List<String> lineRewards = new ArrayList<>(LINE_REWARD_ITEMS);
        Collections.shuffle(lineRewards, new Random());
        root.add("lineRewards", toJsonArray(lineRewards));

        try {
            Files.writeString(baseFile, GSON.toJson(root));
            AltBingo.LOGGER.info("[AltBingo] generated default reward config at {}", baseFile);
        } catch (IOException e) {
            throw new IllegalStateException("Could not generate default reward config at " + baseFile, e);
        }
    }

    private static JsonArray toJsonArray(List<String> values) {
        JsonArray array = new JsonArray();
        values.forEach(array::add);
        return array;
    }
}
