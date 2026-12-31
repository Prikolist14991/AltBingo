package com.zou.altbingo.bingo;

import com.zou.altbingo.bingo.theme.BingoTheme;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;

public final class BingoGenerator {
    private BingoGenerator() {
    }

    public static BingoBoard generate(BingoTheme theme, int size, RandomSource random) {
        return generate(theme, size, random, (type, target) -> true);
    }

    public static BingoBoard generate(BingoTheme theme, int size, RandomSource random,
                                      BiPredicate<BingoCardType, ResourceLocation> isValidTarget) {
        return generate(theme, size, random, isValidTarget, Map.of());
    }

    public static BingoBoard generate(BingoTheme theme, int size, RandomSource random,
                                      BiPredicate<BingoCardType, ResourceLocation> isValidTarget,
                                      Map<BingoCardType, Set<ResourceLocation>> excludedTargets) {
        int total = size * size;
        int base = total / BingoCardType.values().length;
        int remainder = total % BingoCardType.values().length;
        Map<BingoCardType, Integer> extraCardsByType = new EnumMap<>(BingoCardType.class);
        for (int i = 0; i < remainder; i++) {
            BingoCardType type = BingoCardType.values()[random.nextInt(BingoCardType.values().length)];
            extraCardsByType.merge(type, 1, Integer::sum);
        }

        List<BingoCard> cards = new ArrayList<>(total);
        for (BingoCardType type : BingoCardType.values()) {
            int count = base + extraCardsByType.getOrDefault(type, 0);
            List<ResourceLocation> targets = theme.pickTargets(type, count, random,
                    target -> isValidTarget.test(type, target),
                    excludedTargets.getOrDefault(type, Set.of()));
            for (ResourceLocation target : targets) {
                cards.add(new BingoCard(type, target, false, false));
            }
        }

        shuffle(cards, random);
        return new BingoBoard(size, cards);
    }

    private static void shuffle(List<BingoCard> list, RandomSource random) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            BingoCard tmp = list.get(i);
            list.set(i, list.get(j));
            list.set(j, tmp);
        }
    }
}
