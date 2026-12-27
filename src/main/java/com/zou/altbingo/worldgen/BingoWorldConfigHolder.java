package com.zou.altbingo.worldgen;

import com.zou.altbingo.AltBingo;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public final class BingoWorldConfigHolder {
    public static final String CONFIG_DIR = "altbingo";
    private static final String REWARD_EXTENSION = ".json";


    private static BingoWorldConfig pending = new BingoWorldConfig();

    private BingoWorldConfigHolder() {
    }

    public static BingoWorldConfig pending() {
        return pending;
    }

    public static void setPending(BingoWorldConfig config) {
        pending = config == null ? new BingoWorldConfig() : config;
    }

    public static Path rewardDir() {
        Path dir = FMLPaths.CONFIGDIR.get().resolve(CONFIG_DIR);
        try {
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }
        } catch (IOException e) {
            AltBingo.LOGGER.warn("[AltBingo] failed to create reward config dir {}", dir, e);
        }
        return dir;
    }

    public static List<String> listRewardFiles() {
        List<String> result = new ArrayList<>();
        Path dir = rewardDir();
        if (Files.isDirectory(dir)) {
            try (Stream<Path> stream = Files.list(dir)) {
                stream.filter(Files::isRegularFile)
                        .map(path -> path.getFileName().toString().toLowerCase(Locale.ROOT))
                        .filter(name -> name.endsWith(REWARD_EXTENSION))
                        .map(name -> name.substring(0, name.length() - REWARD_EXTENSION.length()))
                        .distinct()
                        .sorted()
                        .forEach(result::add);
            } catch (IOException e) {
                AltBingo.LOGGER.warn("[AltBingo] failed to list reward files in {}", dir, e);
            }
        }
        if (result.isEmpty()) {
            result.add(BingoWorldConfig.DEFAULT_REWARD_FILE);
        }
        return result;
    }
}
