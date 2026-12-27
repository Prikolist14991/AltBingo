package com.zou.altbingo.bingo.theme;

import net.minecraft.resources.ResourceLocation;

import java.util.List;


public class ExplorerTheme extends BingoTheme {
    private static final List<ResourceLocation> MOB_POOL = List.of(
            new ResourceLocation("minecraft", "dolphin"), 
            new ResourceLocation("minecraft", "panda"),
            new ResourceLocation("minecraft", "polar_bear"),
            new ResourceLocation("minecraft", "fox"),
            new ResourceLocation("minecraft", "goat"),
            new ResourceLocation("minecraft", "camel"),
            new ResourceLocation("minecraft", "sniffer"),
            new ResourceLocation("minecraft", "axolotl"),
            new ResourceLocation("minecraft", "frog"),
            new ResourceLocation("minecraft", "sheep"),
            new ResourceLocation("minecraft", "horse"),
            new ResourceLocation("minecraft", "llama"),
            new ResourceLocation("minecraft", "glow_squid"),
            new ResourceLocation("minecraft", "strider"), //nether
            new ResourceLocation("minecraft", "mooshroom"),
            new ResourceLocation("minecraft", "wandering_trader"),
            new ResourceLocation("minecraft", "bat"),
            new ResourceLocation("minecraft", "bee"),
            new ResourceLocation("minecraft", "cat"),
            new ResourceLocation("minecraft", "cod"),
            new ResourceLocation("minecraft", "donkey"),
            new ResourceLocation("minecraft", "mule"),
            new ResourceLocation("minecraft", "ocelot"),
            new ResourceLocation("minecraft", "parrot"),
            new ResourceLocation("minecraft", "pig"),
            new ResourceLocation("minecraft", "rabbit"),
            new ResourceLocation("minecraft", "salmon"),
            new ResourceLocation("minecraft", "squid"),
            new ResourceLocation("minecraft", "tropical_fish"),
            new ResourceLocation("minecraft", "villager")
    );

    private static final List<ResourceLocation> ITEM_POOL = List.of(
            new ResourceLocation("minecraft", "compass"),
            new ResourceLocation("minecraft", "clock"),
            new ResourceLocation("minecraft", "spyglass"),
            new ResourceLocation("minecraft", "elytra"), //end
            new ResourceLocation("minecraft", "ender_pearl"),
            new ResourceLocation("minecraft", "ender_eye"), //nether
            new ResourceLocation("minecraft", "totem_of_undying"),
            new ResourceLocation("minecraft", "boat"),
            new ResourceLocation("minecraft", "scaffolding"),
            new ResourceLocation("minecraft", "campfire"),
            new ResourceLocation("minecraft", "filled_map"),
            new ResourceLocation("minecraft", "oak_boat"),
            new ResourceLocation("minecraft", "spruce_boat"),
            new ResourceLocation("minecraft", "map"),
            new ResourceLocation("minecraft", "lantern"),
            new ResourceLocation("minecraft", "recovery_compass"),
            new ResourceLocation("minecraft", "goat_horn"),
            new ResourceLocation("minecraft", "brush"),
            new ResourceLocation("minecraft", "heart_of_the_sea"),
            new ResourceLocation("minecraft", "nautilus_shell"),
            new ResourceLocation("minecraft", "phantom_membrane"),
            new ResourceLocation("minecraft", "rabbit_foot"),
            new ResourceLocation("minecraft", "rabbit_hide"),
            new ResourceLocation("minecraft", "trident"),
            new ResourceLocation("minecraft", "chorus_fruit"),
            new ResourceLocation("minecraft", "chorus_flower"),
            new ResourceLocation("minecraft", "shroomlight"),
            new ResourceLocation("minecraft", "mangrove_propagule"),
            new ResourceLocation("minecraft", "cherry_sapling"),
            new ResourceLocation("minecraft", "bamboo")
    );

    private static final List<ResourceLocation> ADVANCEMENT_POOL = List.of(
            ResourceLocation.tryParse("adventure/sleep_in_bed"),
            ResourceLocation.tryParse("altbingo:tomb_raider"),
            ResourceLocation.tryParse("altbingo:second_arrival"), //end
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
