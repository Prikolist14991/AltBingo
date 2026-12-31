package com.zou.altbingo.bingo.theme;

import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class CollectorTheme extends BingoTheme {
    private static final List<ResourceLocation> MOB_POOL = List.of(
            ResourceLocation.fromNamespaceAndPath("minecraft", "allay"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "cow"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "chicken"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "horse"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "panda"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "fox"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "ocelot"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "parrot"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "turtle"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "axolotl"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "pig"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "glow_squid"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "goat"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "camel"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "vindicator"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "evoker"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "sniffer"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "armadillo"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "frog"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "iron_golem"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "rabbit"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "cat"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "donkey"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "wolf"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "tropical_fish"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "strider"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "ghast"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "tadpole"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "mooshroom"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "endermite"), //end
            ResourceLocation.fromNamespaceAndPath("minecraft", "shulker") //end
    );

    private static final List<ResourceLocation> ITEM_POOL = List.of(
            ResourceLocation.fromNamespaceAndPath("minecraft", "music_disc_13"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "music_disc_cat"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "name_tag"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "saddle"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "lead"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "bone"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "feather"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "leather"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "pink_wool"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "amethyst_shard"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "echo_shard"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "heart_of_the_sea"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "nautilus_shell"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "turtle_scute"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "dragon_breath"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "shulker_shell"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "totem_of_undying"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "writable_book"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "turtle_helmet"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "goat_horn"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "pumpkin_pie"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "golden_horse_armor"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "experience_bottle"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "magma_cream"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "music_disc_pigstep"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "nether_star"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "elytra"), //end
            ResourceLocation.fromNamespaceAndPath("minecraft", "dragon_egg"), //end
            ResourceLocation.fromNamespaceAndPath("minecraft", "enchanted_book")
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
            //ResourceLocation.tryParse("altbingo:meloman"),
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
