package com.zou.altbingo.bingo.theme;

import net.minecraft.resources.ResourceLocation;

import java.util.List;


public class BattleTheme extends BingoTheme {
    private static final List<ResourceLocation> MOB_POOL = List.of(
            ResourceLocation.fromNamespaceAndPath("minecraft", "zombie"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "skeleton"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "creeper"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "spider"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "cave_spider"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "enderman"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "witch"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "slime"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "pillager"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "vindicator"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "evoker"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "ravager"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "iron_golem"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "stray"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "phantom"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "warden"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "drowned"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "zombie_villager"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "silverfish"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "vex"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "skeleton_horse"), // unq
            ResourceLocation.fromNamespaceAndPath("minecraft", "snow_golem"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "guardian"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "husk"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "player"), //unq
            ResourceLocation.fromNamespaceAndPath("minecraft", "ghast"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "magma_cube"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "blaze"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "hoglin"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "zoglin"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "elder_guardian"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "wither_skeleton"),//nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "piglin"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "piglin_brute"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "wither"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "zombified_piglin"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "shulker"), //end
            ResourceLocation.fromNamespaceAndPath("minecraft", "endermite"), //end
            ResourceLocation.fromNamespaceAndPath("minecraft", "ender_dragon") //end
    );

    private static final List<ResourceLocation> ITEM_POOL = List.of(
            ResourceLocation.fromNamespaceAndPath("minecraft", "iron_sword"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "diamond_sword"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "bow"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "crossbow"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "trident"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "iron_axe"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "shield"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "iron_chestplate"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "diamond_chestplate"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "totem_of_undying"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "golden_apple"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "enchanted_golden_apple"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "arrow"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "golden_leggings"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "diamond_boots"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "diamond_helmet"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "diamond"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "emerald"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "golden_carrot"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "spectral_arrow"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "echo_shard"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "potato"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "carrot"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "poisonous_potato"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "golden_boots"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "tipped_arrow"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "fireworks"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "water_bucket"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "fishing_rod"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "wither_skeleton_skull"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "nether_wart"),//nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "brewing_stand"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "ender_pearl"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "gold_block"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "netherite_upgrade_smithing_template"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "soul_speed"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "enchanting_table"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "nether_quartz"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "ender_eye"),//nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "netherite_sword"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "elytra"), //end
             ResourceLocation.fromNamespaceAndPath("minecraft", "end_crystal"), //end
            ResourceLocation.fromNamespaceAndPath("minecraft", "chorus_fruit") //end
    );

    private static final List<ResourceLocation> ADVANCEMENT_POOL = List.of(
            ResourceLocation.tryParse("adventure/kill_a_mob"),
            ResourceLocation.tryParse("adventure/kill_all_mobs"),
            ResourceLocation.tryParse("adventure/hero_of_the_village"),
            ResourceLocation.tryParse("adventure/throw_trident"),
            ResourceLocation.tryParse("adventure/shoot_arrow"),
            ResourceLocation.tryParse("adventure/sniper_duel"),
            ResourceLocation.tryParse("adventure/very_very_frightening"),
            ResourceLocation.tryParse("adventure/two_birds_one_arrow"),
            ResourceLocation.tryParse("story/obtain_armor"),
            ResourceLocation.tryParse("story/iron_tools"),
            ResourceLocation.tryParse("husbandry/plant_seed"),
            ResourceLocation.tryParse("altbingo:dnt_shoot"),
            ResourceLocation.tryParse("altbingo:dogs_legion"),
            ResourceLocation.tryParse("altbingo:water_off_yourself"),
            ResourceLocation.tryParse("altbingo:equal_duel"),
            ResourceLocation.tryParse("story/enchant_item"),
            ResourceLocation.tryParse("story/deflect_arrow"),
            ResourceLocation.tryParse("adventure/totem_of_undying"),
            ResourceLocation.tryParse("nether/uneasy_alliance"), //nether
            ResourceLocation.tryParse("nether/summon_wither"), //nether 
            ResourceLocation.tryParse("story/follow_ender_eye"), //nether
            ResourceLocation.tryParse("adventure/whos_the_pillager_now"), //nether
            ResourceLocation.tryParse("adventure/who_is_cutting_onions"), //nether
            ResourceLocation.tryParse("nether/return_to_sender"), //nether
            ResourceLocation.tryParse("nether/cover_me_in_debris"), //nether
            ResourceLocation.tryParse("end/respawn_dragon"), //end
            ResourceLocation.tryParse("end/enter_end_gateway"), //end
            ResourceLocation.tryParse("end/kill_dragon"), //end
            ResourceLocation.tryParse("end/dragon_egg"), //end 
            ResourceLocation.tryParse("altbingo:wth_u_doing"), //end
            ResourceLocation.tryParse("altbingo:pumpkinteam") //end
    );

    public BattleTheme() {
        super("battle", MOB_POOL, ITEM_POOL, ADVANCEMENT_POOL);
    }
}
