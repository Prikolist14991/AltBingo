package com.zou.altbingo.bingo.theme;

import com.zou.altbingo.bingo.BingoCardType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;


public abstract class BingoTheme {
    private static final List<BingoTheme> ALL = new ArrayList<>();

    private final String id;
    private final List<ResourceLocation> mobPool;
    private final List<ResourceLocation> itemPool;
    private final List<ResourceLocation> advancementPool;

    protected BingoTheme(String id, List<ResourceLocation> mobs, List<ResourceLocation> items, List<ResourceLocation> advancements) {
        this.id = id;
        this.mobPool = List.copyOf(mobs);
        this.itemPool = List.copyOf(items);
        this.advancementPool = List.copyOf(advancements);
        ALL.add(this);
    }

    public String id() {
        return this.id;
    }

    public Component displayName() {
        return Component.translatable("bingo.theme." + this.id);
    }

    public Component description() {
        return Component.translatable("bingo.theme." + this.id + ".desc");
    }

    public List<ResourceLocation> poolFor(BingoCardType type) {
        return switch (type) {
            case MOB_KILL -> this.mobPool;
            case ITEM -> this.itemPool;
            case ADVANCEMENT -> this.advancementPool;
        };
    }

    public List<ResourceLocation> pickTargets(BingoCardType type, int count, RandomSource random) {
        return pickTargets(type, count, random, target -> true);
    }

    public List<ResourceLocation> pickTargets(BingoCardType type, int count, RandomSource random,
                                               Predicate<ResourceLocation> isValid) {
        return pickTargets(type, count, random, isValid, Set.of());
    }

    public List<ResourceLocation> pickTargets(BingoCardType type, int count, RandomSource random,
                                               Predicate<ResourceLocation> isValid,
                                               Set<ResourceLocation> excluded) {
        List<ResourceLocation> pool = poolFor(type).stream()
                .filter(target -> !excluded.contains(target) && isValid.test(target))
                .distinct()
                .toList();
        if (pool.isEmpty()) {
            throw new IllegalStateException("Theme " + this.id + " has no valid targets for " + type);
        }
        if (count > pool.size()) {
            throw new IllegalStateException("Theme " + this.id + " has only " + pool.size()
                    + " unique targets for " + type + ", but " + count + " are required");
        }
        List<ResourceLocation> copy = new ArrayList<>(pool);
        shuffle(copy, random);
        return new ArrayList<>(copy.subList(0, count));
    }

    protected static <T> void shuffle(List<T> list, RandomSource random) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            T tmp = list.get(i);
            list.set(i, list.get(j));
            list.set(j, tmp);
        }
    }

    public static List<BingoTheme> all() {
        return List.copyOf(ALL);
    }

    public static BingoTheme byId(String id) {
        for (BingoTheme theme : ALL) {
            if (theme.id.equals(id)) {
                return theme;
            }
        }
        return null;
    }
}
