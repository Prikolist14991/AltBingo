package com.zou.altbingo.bingo.theme;

import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class CollectorTheme extends BingoTheme {
    private static final List<ResourceLocation> MOB_POOL = List.of(
            ResourceLocation.withDefaultNamespace("allay"),
            ResourceLocation.withDefaultNamespace("cow"),
            ResourceLocation.withDefaultNamespace("chicken"),
            ResourceLocation.withDefaultNamespace("horse"),
            ResourceLocation.withDefaultNamespace("panda"),
            ResourceLocation.withDefaultNamespace("fox"),
            ResourceLocation.withDefaultNamespace("ocelot"),
            ResourceLocation.withDefaultNamespace("parrot"),
            ResourceLocation.withDefaultNamespace("turtle"),
            ResourceLocation.withDefaultNamespace("axolotl"),
            ResourceLocation.withDefaultNamespace("pig"),
            ResourceLocation.withDefaultNamespace("glow_squid"),
            ResourceLocation.withDefaultNamespace("goat"),
            ResourceLocation.withDefaultNamespace("camel"),
            ResourceLocation.withDefaultNamespace("vindicator"),
            ResourceLocation.withDefaultNamespace("evoker"),
            ResourceLocation.withDefaultNamespace("sniffer"),
            ResourceLocation.withDefaultNamespace("armadillo"),
            ResourceLocation.withDefaultNamespace("frog"),
            ResourceLocation.withDefaultNamespace("iron_golem"),
            ResourceLocation.withDefaultNamespace("rabbit"),
            ResourceLocation.withDefaultNamespace("cat"), 
            ResourceLocation.withDefaultNamespace("donkey"),
            ResourceLocation.withDefaultNamespace("wolf"), 
            ResourceLocation.withDefaultNamespace("tropical_fish"), 
            ResourceLocation.withDefaultNamespace("strider"), //nether
            ResourceLocation.withDefaultNamespace("ghast"), //nether
            ResourceLocation.withDefaultNamespace("tadpole"),
            ResourceLocation.withDefaultNamespace("mooshroom"),
            ResourceLocation.withDefaultNamespace("endermite"), //end
            ResourceLocation.withDefaultNamespace("shulker") //end
    );

    private static final List<ResourceLocation> ITEM_POOL = List.of(
            ResourceLocation.withDefaultNamespace("music_disc_13"), 
            ResourceLocation.withDefaultNamespace("music_disc_cat"),
            ResourceLocation.withDefaultNamespace("name_tag"),
            ResourceLocation.withDefaultNamespace("saddle"),
            ResourceLocation.withDefaultNamespace("lead"),
            ResourceLocation.withDefaultNamespace("bone"),
            ResourceLocation.withDefaultNamespace("feather"),
            ResourceLocation.withDefaultNamespace("leather"),
            ResourceLocation.withDefaultNamespace("pink_wool"),
            ResourceLocation.withDefaultNamespace("amethyst_shard"),
            ResourceLocation.withDefaultNamespace("echo_shard"),
            ResourceLocation.withDefaultNamespace("heart_of_the_sea"),
            ResourceLocation.withDefaultNamespace("nautilus_shell"),
            ResourceLocation.withDefaultNamespace("turtle_scute"),
            ResourceLocation.withDefaultNamespace("dragon_breath"),
            ResourceLocation.withDefaultNamespace("shulker_shell"),
            ResourceLocation.withDefaultNamespace("totem_of_undying"),
            ResourceLocation.withDefaultNamespace("writable_book"),
            ResourceLocation.withDefaultNamespace("turtle_helmet"),
            ResourceLocation.withDefaultNamespace("goat_horn"),
            ResourceLocation.withDefaultNamespace("pumpkin_pie"),
            ResourceLocation.withDefaultNamespace("golden_horse_armor"),
            ResourceLocation.withDefaultNamespace("experience_bottle"), //nether
            ResourceLocation.withDefaultNamespace("magma_cream"), //nether
            ResourceLocation.withDefaultNamespace("music_disc_pigstep"), //nether
            ResourceLocation.withDefaultNamespace("nether_star"), //nether
            ResourceLocation.withDefaultNamespace("elytra"), //end
            ResourceLocation.withDefaultNamespace("dragon_egg"), //end
            ResourceLocation.withDefaultNamespace("enchanted_book")
    );

    private static final List<ResourceLocation> ADVANCEMENT_POOL = List.of(
            ResourceLocation.tryParse("husbandry/breed_all_animals"), 
            ResourceLocation.tryParse("adventure/cure_zombie_villager"),
            ResourceLocation.tryParse("husbandry/breed_an_animal"),
            ResourceLocation.tryParse("husbandry/tame_an_animal"),
            ResourceLocation.tryParse("husbandry/fishy_business"),
            ResourceLocation.tryParse("husbandry/a_seedy_place"),
            ResourceLocation.tryParse("husbandry/plant_seed"),
            ResourceLocation.tryParse("husbandry/tactical_fishing"),
            ResourceLocation.tryParse("husbandry/safely_harvest_honey"),
            ResourceLocation.tryParse("adventure/adventuring_time"),
            ResourceLocation.tryParse("adventure/trade"),
            ResourceLocation.tryParse("adventure/sleep_in_bed"),
            ResourceLocation.tryParse("altbingo:collector_showcase"),
            ResourceLocation.tryParse("altbingo:aquarium"),
            ResourceLocation.tryParse("altbingo:meloman"),
            ResourceLocation.tryParse("altbingo:flowers_everywhere"), 
            ResourceLocation.tryParse("altbingo:i_love_honey"),
            ResourceLocation.tryParse("altbingo:aquarium"),
            ResourceLocation.tryParse("nether/ride_strider"), //nether
            ResourceLocation.tryParse("nether/explore_nether"), //nether 
            ResourceLocation.tryParse("nether/distract_piglin"), //nether
            ResourceLocation.tryParse("nether/charge_respawn_anchor"), //netther
            ResourceLocation.tryParse("altbingo:nice_trim"), //end
            ResourceLocation.tryParse("end/find_end_city"), //end 
            ResourceLocation.tryParse("husbandry/complete_catalogue"), //end
            ResourceLocation.tryParse("husbandry/balanced_diet"), //end
            ResourceLocation.tryParse("adventure/kill_all_mobs"), //end
            ResourceLocation.tryParse("nether/all_potions"), //nether
            ResourceLocation.tryParse("end/dragon_egg") //end
    );

    public CollectorTheme() {
        super("collector", MOB_POOL, ITEM_POOL, ADVANCEMENT_POOL);
    }
}
