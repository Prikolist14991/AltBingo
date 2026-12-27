package com.zou.altbingo.rewards;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class RewardPool {
    private final List<ResourceLocation> remaining;

    public RewardPool(List<ResourceLocation> rewards) {
        this.remaining = new ArrayList<>(rewards);
    }

    public ResourceLocation takeRandom(RandomSource random) {
        return takeRandom(random, reward -> true);
    }

    public ResourceLocation takeRandom(RandomSource random, Predicate<ResourceLocation> isAvailable) {
        for (int i = this.remaining.size() - 1; i >= 0; i--) {
            if (!isAvailable.test(this.remaining.get(i))) {
                this.remaining.remove(i);
            }
        }
        if (this.remaining.isEmpty()) {
            return null;
        }
        return this.remaining.remove(random.nextInt(this.remaining.size()));
    }

    public List<ResourceLocation> remaining() {
        return List.copyOf(this.remaining);
    }

    public static RewardPool fromRemaining(List<ResourceLocation> rewards) {
        return new RewardPool(rewards);
    }
}
