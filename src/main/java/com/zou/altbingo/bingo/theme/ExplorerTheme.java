package com.zou.altbingo.bingo.theme;

import net.minecraft.resources.ResourceLocation;

import java.util.List;


public class ExplorerTheme extends BingoTheme {
    private static final List<ResourceLocation> MOB_POOL = List.of(
            ResourceLocation.withDefaultNamespace("dolphin"), 
            ResourceLocation.withDefaultNamespace("panda"),
            ResourceLocation.withDefaultNamespace("polar_bear"),
            ResourceLocation.withDefaultNamespace("fox"),
            ResourceLocation.withDefaultNamespace("goat"),
            ResourceLocation.withDefaultNamespace("camel"),
            ResourceLocation.withDefaultNamespace("sniffer"),
            ResourceLocation.withDefaultNamespace("axolotl"),
            ResourceLocation.withDefaultNamespace("frog"),
            ResourceLocation.withDefaultNamespace("sheep"),
            ResourceLocation.withDefaultNamespace("horse"),
            ResourceLocation.withDefaultNamespace("llama"),
            ResourceLocation.withDefaultNamespace("glow_squid"),
            ResourceLocation.withDefaultNamespace("strider"), //nether
            ResourceLocation.withDefaultNamespace("mooshroom"),
            ResourceLocation.withDefaultNamespace("wandering_trader"),
            ResourceLocation.withDefaultNamespace("bat"),
            ResourceLocation.withDefaultNamespace("bee"),
            ResourceLocation.withDefaultNamespace("cat"),
            ResourceLocation.withDefaultNamespace("cod"),
            ResourceLocation.withDefaultNamespace("donkey"),
            ResourceLocation.withDefaultNamespace("mule"),
            ResourceLocation.withDefaultNamespace("ocelot"),
            ResourceLocation.withDefaultNamespace("parrot"),
            ResourceLocation.withDefaultNamespace("pig"),
            ResourceLocation.withDefaultNamespace("rabbit"),
            ResourceLocation.withDefaultNamespace("salmon"),
            ResourceLocation.withDefaultNamespace("squid"),
            ResourceLocation.withDefaultNamespace("tropical_fish"),
            ResourceLocation.withDefaultNamespace("villager")
    );

    private static final List<ResourceLocation> ITEM_POOL = List.of(
            ResourceLocation.withDefaultNamespace("compass"),
            ResourceLocation.withDefaultNamespace("clock"),
            ResourceLocation.withDefaultNamespace("spyglass"),
            ResourceLocation.withDefaultNamespace("elytra"), //end
            ResourceLocation.withDefaultNamespace("ender_pearl"),
            ResourceLocation.withDefaultNamespace("ender_eye"), //nether
            ResourceLocation.withDefaultNamespace("totem_of_undying"),
            ResourceLocation.withDefaultNamespace("boat"),
            ResourceLocation.withDefaultNamespace("scaffolding"),
            ResourceLocation.withDefaultNamespace("campfire"),
            ResourceLocation.withDefaultNamespace("filled_map"),
            ResourceLocation.withDefaultNamespace("oak_boat"),
            ResourceLocation.withDefaultNamespace("spruce_boat"),
            ResourceLocation.withDefaultNamespace("map"),
            ResourceLocation.withDefaultNamespace("lantern"),
            ResourceLocation.withDefaultNamespace("recovery_compass"),
            ResourceLocation.withDefaultNamespace("goat_horn"),
            ResourceLocation.withDefaultNamespace("brush"),
            ResourceLocation.withDefaultNamespace("heart_of_the_sea"),
            ResourceLocation.withDefaultNamespace("nautilus_shell"),
            ResourceLocation.withDefaultNamespace("phantom_membrane"),
            ResourceLocation.withDefaultNamespace("rabbit_foot"),
            ResourceLocation.withDefaultNamespace("rabbit_hide"),
            ResourceLocation.withDefaultNamespace("trident"),
            ResourceLocation.withDefaultNamespace("chorus_fruit"),
            ResourceLocation.withDefaultNamespace("chorus_flower"),
            ResourceLocation.withDefaultNamespace("shroomlight"),
            ResourceLocation.withDefaultNamespace("mangrove_propagule"),
            ResourceLocation.withDefaultNamespace("cherry_sapling"),
            ResourceLocation.withDefaultNamespace("bamboo")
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
