package com.zou.altbingo.bingo.theme;

import net.minecraft.resources.ResourceLocation;

import java.util.List;


public class ExplorerTheme extends BingoTheme {
    private static final List<ResourceLocation> MOB_POOL = List.of(
            ResourceLocation.fromNamespaceAndPath("minecraft", "dolphin"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "panda"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "polar_bear"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "fox"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "goat"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "camel"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "sniffer"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "axolotl"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "frog"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "sheep"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "horse"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "llama"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "glow_squid"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "strider"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "mooshroom"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "wandering_trader"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "bat"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "bee"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "cat"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "cod"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "donkey"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "mule"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "ocelot"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "parrot"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "pig"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "rabbit"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "salmon"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "squid"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "tropical_fish"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "villager")
    );

    private static final List<ResourceLocation> ITEM_POOL = List.of(
            ResourceLocation.fromNamespaceAndPath("minecraft", "compass"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "clock"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "spyglass"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "elytra"), //end
            ResourceLocation.fromNamespaceAndPath("minecraft", "ender_pearl"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "ender_eye"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "totem_of_undying"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "boat"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "scaffolding"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "campfire"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "filled_map"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "oak_boat"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "spruce_boat"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "map"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "lantern"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "recovery_compass"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "goat_horn"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "brush"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "heart_of_the_sea"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "nautilus_shell"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "phantom_membrane"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "rabbit_foot"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "rabbit_hide"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "trident"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "chorus_fruit"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "chorus_flower"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "shroomlight"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "mangrove_propagule"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "cherry_sapling"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "bamboo")
    );

    private static final List<ResourceLocation> ADVANCEMENT_POOL = List.of(
            ResourceLocation.tryParse("adventure/sleep_in_bed"),
            ResourceLocation.tryParse("altbingo:tomb_raider"),
            //ResourceLocation.tryParse("altbingo:second_arrival"), //end
            ResourceLocation.tryParse("altbingo:sponge_in_nether"), //nether
            ResourceLocation.tryParse("altbingo:late_settlers"),
            ResourceLocation.tryParse("adventure/voluntary_exile"),
            ResourceLocation.tryParse("adventure/hero_of_the_village"),
            ResourceLocation.tryParse("adventure/kill_a_mob"),
            ResourceLocation.tryParse("nether/ride_strider"), //nether
            ResourceLocation.tryParse("nether/explore_nether"), //nether
            ResourceLocation.tryParse("end/find_end_city"), //end
            ResourceLocation.tryParse("end/enter_end_gateway"), //end
            ResourceLocation.tryParse("adventure/adventuring_time"), //end
            ResourceLocation.tryParse("adventure/trade"),
            ResourceLocation.tryParse("adventure/ol_betsy"), 
            ResourceLocation.tryParse("adventure/spyglass_at_parrot"),
            ResourceLocation.tryParse("adventure/avoid_vibration"),
            ResourceLocation.tryParse("nether/ride_strider_in_overworld_lava"), //nether
            ResourceLocation.tryParse("nether/find_fortress"), //nether
            ResourceLocation.tryParse("nether/find_bastion"), //nether
            ResourceLocation.tryParse("end/kill_dragon"), //end
            ResourceLocation.tryParse("end/dragon_egg"), //end
            ResourceLocation.tryParse("story/iron_tools"),
            ResourceLocation.tryParse("altbingo:long_journey"),
            ResourceLocation.tryParse("husbandry/plant_seed") 
    );

    public ExplorerTheme() {
        super("explorer", MOB_POOL, ITEM_POOL, ADVANCEMENT_POOL);
    }
}
