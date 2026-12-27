package com.zou.altbingo.bingo.theme;

import net.minecraft.resources.ResourceLocation;

import java.util.List;


public class BattleTheme extends BingoTheme {
    private static final List<ResourceLocation> MOB_POOL = List.of(
            new ResourceLocation("minecraft", "zombie"),
            new ResourceLocation("minecraft", "skeleton"),
            new ResourceLocation("minecraft", "creeper"),
            new ResourceLocation("minecraft", "spider"),
            new ResourceLocation("minecraft", "cave_spider"),
            new ResourceLocation("minecraft", "enderman"),
            new ResourceLocation("minecraft", "witch"),
            new ResourceLocation("minecraft", "slime"),
            new ResourceLocation("minecraft", "pillager"),
            new ResourceLocation("minecraft", "vindicator"),
            new ResourceLocation("minecraft", "evoker"),
            new ResourceLocation("minecraft", "ravager"),
            new ResourceLocation("minecraft", "iron_golem"),
            new ResourceLocation("minecraft", "stray"),
            new ResourceLocation("minecraft", "phantom"),
            new ResourceLocation("minecraft", "warden"),
            new ResourceLocation("minecraft", "drowned"),
            new ResourceLocation("minecraft", "zombie_villager"), 
            new ResourceLocation("minecraft", "silverfish"),
            new ResourceLocation("minecraft", "vex"),
            new ResourceLocation("minecraft", "skeleton_horse"), // unq
            new ResourceLocation("minecraft", "snow_golem"),
            new ResourceLocation("minecraft", "guardian"),
            new ResourceLocation("minecraft", "husk"),
            new ResourceLocation("minecraft", "player"), //unq
            new ResourceLocation("minecraft", "ghast"), //nether 
            new ResourceLocation("minecraft", "magma_cube"), //nether
            new ResourceLocation("minecraft", "blaze"), //nether
            new ResourceLocation("minecraft", "hoglin"), //nether 
            new ResourceLocation("minecraft", "zoglin"), //nether 
            new ResourceLocation("minecraft", "elder_guardian"),
            new ResourceLocation("minecraft", "wither_skeleton"),//nether
            new ResourceLocation("minecraft", "piglin"), //nether
            new ResourceLocation("minecraft", "piglin_brute"), //nether
            new ResourceLocation("minecraft", "wither"), //nether
            new ResourceLocation("minecraft", "zombified_piglin"), //nether
            new ResourceLocation("minecraft", "shulker"), //end
            new ResourceLocation("minecraft", "endermite"), //end
            new ResourceLocation("minecraft", "ender_dragon") //end 
    );

    private static final List<ResourceLocation> ITEM_POOL = List.of(
        // 25
            new ResourceLocation("minecraft", "iron_sword"),
            new ResourceLocation("minecraft", "diamond_sword"),
            new ResourceLocation("minecraft", "bow"),
            new ResourceLocation("minecraft", "crossbow"),
            new ResourceLocation("minecraft", "trident"),
            new ResourceLocation("minecraft", "iron_axe"),
            new ResourceLocation("minecraft", "shield"),
            new ResourceLocation("minecraft", "iron_chestplate"),
            new ResourceLocation("minecraft", "diamond_chestplate"),
            new ResourceLocation("minecraft", "totem_of_undying"),
            new ResourceLocation("minecraft", "golden_apple"),
            new ResourceLocation("minecraft", "enchanted_golden_apple"),
            new ResourceLocation("minecraft", "arrow"),
            new ResourceLocation("minecraft", "golden_leggings"),
            new ResourceLocation("minecraft", "diamond_boots"),
            new ResourceLocation("minecraft", "diamond_helmet"),
            new ResourceLocation("minecraft", "diamond"),
            new ResourceLocation("minecraft", "emerald"),
            new ResourceLocation("minecraft", "golden_carrot"),
            new ResourceLocation("minecraft", "spectral_arrow"),
            new ResourceLocation("minecraft", "echo_shard"),
            new ResourceLocation("minecraft", "potato"),
            new ResourceLocation("minecraft", "carrot"),
            new ResourceLocation("minecraft", "poisonous_potato"),
            new ResourceLocation("minecraft", "golden_boots"),
            new ResourceLocation("minecraft", "tipped_arrow"),
            new ResourceLocation("minecraft", "fireworks"),
            new ResourceLocation("minecraft", "water_bucket"),
            new ResourceLocation("minecraft", "fishing_rod"),
            new ResourceLocation("minecraft", "wither_skeleton_skull"), //nether
            new ResourceLocation("minecraft", "nether_wart"),//nether
            new ResourceLocation("minecraft", "brewing_stand"), //nether
            new ResourceLocation("minecraft", "ender_pearl"), //nether
            new ResourceLocation("minecraft", "gold_block"), //nether
            new ResourceLocation("minecraft", "netherite_upgrade_smithing_template"), //nether
            new ResourceLocation("minecraft", "soul_speed"), //nether
            new ResourceLocation("minecraft", "enchanting_table"), //nether
            new ResourceLocation("minecraft", "nether_quartz"), //nether
            new ResourceLocation("minecraft", "ender_eye"),//nether
            new ResourceLocation("minecraft", "netherite_sword"), //nether
            new ResourceLocation("minecraft", "elytra"), //end
             new ResourceLocation("minecraft", "end_crystal"), //end
            new ResourceLocation("minecraft", "chorus_fruit") //end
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
