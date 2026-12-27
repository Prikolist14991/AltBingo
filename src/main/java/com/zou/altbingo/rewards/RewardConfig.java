package com.zou.altbingo.rewards;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.zou.altbingo.worldgen.BingoWorldConfig;
import com.zou.altbingo.worldgen.BingoWorldConfigHolder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public record RewardConfig(List<ResourceLocation> smallRewards, List<ResourceLocation> lineRewards) {
    private static final Pattern FILE_NAME = Pattern.compile("[a-zA-Z0-9_-]+");

    public RewardConfig {
        smallRewards = List.copyOf(smallRewards);
        lineRewards = List.copyOf(lineRewards);
    }

    public static RewardConfig load(String fileName, int bingoCount, RegistryAccess registryAccess) {
        if (fileName == null || !FILE_NAME.matcher(fileName).matches()) {
            throw new IllegalArgumentException("Invalid reward config name: " + fileName);
        }

        Path configFile = BingoWorldConfigHolder.rewardDir().resolve(fileName + ".json");
        try (Reader reader = Files.newBufferedReader(configFile)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            JsonObject byBingoCount = root.getAsJsonObject("smallRewards");
            if (byBingoCount == null) {
                throw new IllegalArgumentException("Missing smallRewards object in " + configFile);
            }

            List<ResourceLocation> small = readItems(byBingoCount.get(Integer.toString(bingoCount)),
                    "smallRewards." + bingoCount, configFile, registryAccess);
            List<ResourceLocation> lines = readItems(root.get("lineRewards"), "lineRewards", configFile, registryAccess);
            if (small.size() < BingoWorldConfig.MAX_SIZE * BingoWorldConfig.MAX_SIZE) {
                throw new IllegalArgumentException("smallRewards." + bingoCount
                        + " must contain at least " + (BingoWorldConfig.MAX_SIZE * BingoWorldConfig.MAX_SIZE)
                        + " unique items");
            }
            if (lines.isEmpty()) {
                throw new IllegalArgumentException("lineRewards must not be empty in " + configFile);
            }
            return new RewardConfig(small, lines);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read reward config " + configFile, e);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Invalid reward config " + configFile + ": " + e.getMessage(), e);
        }
    }

    private static List<ResourceLocation> readItems(JsonElement element, String field, Path configFile,
                                                    RegistryAccess registryAccess) {
        if (element == null || !element.isJsonArray()) {
            throw new IllegalArgumentException("Expected an item id array at " + field + " in " + configFile);
        }

        JsonArray array = element.getAsJsonArray();
        List<ResourceLocation> result = new ArrayList<>();
        Registry<Item> items = registryAccess.registryOrThrow(Registries.ITEM);
        for (JsonElement entry : array) {
            if (!entry.isJsonPrimitive() || !entry.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("Expected item id strings at " + field + " in " + configFile);
            }
            ResourceLocation id = ResourceLocation.tryParse(entry.getAsString());
            if (id == null || !items.containsKey(id) || items.get(id) == Items.AIR) {
                throw new IllegalArgumentException("Unknown item id at " + field + ": " + entry.getAsString());
            }
            if (result.contains(id)) {
                throw new IllegalArgumentException("Duplicate item id at " + field + ": " + id);
            }
            result.add(id);
        }
        return result;
    }
}
