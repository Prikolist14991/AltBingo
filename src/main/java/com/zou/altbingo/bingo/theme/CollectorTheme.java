package com.zou.altbingo.bingo.theme;

import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class CollectorTheme extends BingoTheme {
    private static final List<ResourceLocation> MOB_POOL = List.of(
            new ResourceLocation("minecraft", "allay"),
            new ResourceLocation("minecraft", "cow"),
            new ResourceLocation("minecraft", "chicken"),
            new ResourceLocation("minecraft", "horse"),
            new ResourceLocation("minecraft", "panda"),
            new ResourceLocation("minecraft", "fox"),
            new ResourceLocation("minecraft", "ocelot"),
            new ResourceLocation("minecraft", "parrot"),
            new ResourceLocation("minecraft", "turtle"),
            new ResourceLocation("minecraft", "axolotl"),
            new ResourceLocation("minecraft", "pig"),
            new ResourceLocation("minecraft", "glow_squid"),
            new ResourceLocation("minecraft", "goat"),
            new ResourceLocation("minecraft", "camel"),
            new ResourceLocation("minecraft", "vindicator"),
            new ResourceLocation("minecraft", "evoker"),
            new ResourceLocation("minecraft", "sniffer"),
            new ResourceLocation("minecraft", "armadillo"),
            new ResourceLocation("minecraft", "frog"),
            new ResourceLocation("minecraft", "iron_golem"),
            new ResourceLocation("minecraft", "rabbit"),
            new ResourceLocation("minecraft", "cat"), 
            new ResourceLocation("minecraft", "donkey"),
            new ResourceLocation("minecraft", "wolf"), 
            new ResourceLocation("minecraft", "tropical_fish"), 
            new ResourceLocation("minecraft", "strider"), //nether
            new ResourceLocation("minecraft", "ghast"), //nether
            new ResourceLocation("minecraft", "tadpole"),
            new ResourceLocation("minecraft", "mooshroom"),
            new ResourceLocation("minecraft", "endermite"), //end
            new ResourceLocation("minecraft", "shulker") //end
    );

    private static final List<ResourceLocation> ITEM_POOL = List.of(
            new ResourceLocation("minecraft", "music_disc_13"), 
            new ResourceLocation("minecraft", "music_disc_cat"),
            new ResourceLocation("minecraft", "name_tag"),
            new ResourceLocation("minecraft", "saddle"),
            new ResourceLocation("minecraft", "lead"),
            new ResourceLocation("minecraft", "bone"),
            new ResourceLocation("minecraft", "feather"),
            new ResourceLocation("minecraft", "leather"),
            new ResourceLocation("minecraft", "pink_wool"),
            new ResourceLocation("minecraft", "amethyst_shard"),
            new ResourceLocation("minecraft", "echo_shard"),
            new ResourceLocation("minecraft", "heart_of_the_sea"),
            new ResourceLocation("minecraft", "nautilus_shell"),
            new ResourceLocation("minecraft", "turtle_scute"),
            new ResourceLocation("minecraft", "dragon_breath"),
            new ResourceLocation("minecraft", "shulker_shell"),
            new ResourceLocation("minecraft", "totem_of_undying"),
            new ResourceLocation("minecraft", "writable_book"),
            new ResourceLocation("minecraft", "turtle_helmet"),
            new ResourceLocation("minecraft", "goat_horn"),
            new ResourceLocation("minecraft", "pumpkin_pie"),
            new ResourceLocation("minecraft", "golden_horse_armor"),
            new ResourceLocation("minecraft", "experience_bottle"), //nether
            new ResourceLocation("minecraft", "magma_cream"), //nether
            new ResourceLocation("minecraft", "music_disc_pigstep"), //nether
            new ResourceLocation("minecraft", "nether_star"), //nether
            new ResourceLocation("minecraft", "elytra"), //end
            new ResourceLocation("minecraft", "dragon_egg"), //end
            new ResourceLocation("minecraft", "enchanted_book")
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
