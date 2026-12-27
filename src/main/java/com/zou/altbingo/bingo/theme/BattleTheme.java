package com.zou.altbingo.bingo.theme;

import net.minecraft.resources.ResourceLocation;

import java.util.List;


public class BattleTheme extends BingoTheme {
    private static final List<ResourceLocation> MOB_POOL = List.of(
            ResourceLocation.withDefaultNamespace("zombie"),
            ResourceLocation.withDefaultNamespace("skeleton"),
            ResourceLocation.withDefaultNamespace("creeper"),
            ResourceLocation.withDefaultNamespace("spider"),
            ResourceLocation.withDefaultNamespace("cave_spider"),
            ResourceLocation.withDefaultNamespace("enderman"),
            ResourceLocation.withDefaultNamespace("witch"),
            ResourceLocation.withDefaultNamespace("slime"),
            ResourceLocation.withDefaultNamespace("pillager"),
            ResourceLocation.withDefaultNamespace("vindicator"),
            ResourceLocation.withDefaultNamespace("evoker"),
            ResourceLocation.withDefaultNamespace("ravager"),
            ResourceLocation.withDefaultNamespace("iron_golem"),
            ResourceLocation.withDefaultNamespace("stray"),
            ResourceLocation.withDefaultNamespace("phantom"),
            ResourceLocation.withDefaultNamespace("warden"),
            ResourceLocation.withDefaultNamespace("drowned"),
            ResourceLocation.withDefaultNamespace("zombie_villager"), 
            ResourceLocation.withDefaultNamespace("silverfish"),
            ResourceLocation.withDefaultNamespace("vex"),
            ResourceLocation.withDefaultNamespace("skeleton_horse"), // unq
            ResourceLocation.withDefaultNamespace("snow_golem"),
            ResourceLocation.withDefaultNamespace("guardian"),
            ResourceLocation.withDefaultNamespace("husk"),
            ResourceLocation.withDefaultNamespace("player"), //unq
            ResourceLocation.withDefaultNamespace("ghast"), //nether 
            ResourceLocation.withDefaultNamespace("magma_cube"), //nether
            ResourceLocation.withDefaultNamespace("blaze"), //nether
            ResourceLocation.withDefaultNamespace("hoglin"), //nether 
            ResourceLocation.withDefaultNamespace("zoglin"), //nether 
            ResourceLocation.withDefaultNamespace("elder_guardian"),
            ResourceLocation.withDefaultNamespace("wither_skeleton"),//nether
            ResourceLocation.withDefaultNamespace("piglin"), //nether
            ResourceLocation.withDefaultNamespace("piglin_brute"), //nether
            ResourceLocation.withDefaultNamespace("wither"), //nether
            ResourceLocation.withDefaultNamespace("zombified_piglin"), //nether
            ResourceLocation.withDefaultNamespace("shulker"), //end
            ResourceLocation.withDefaultNamespace("endermite"), //end
            ResourceLocation.withDefaultNamespace("ender_dragon") //end 
    );

    private static final List<ResourceLocation> ITEM_POOL = List.of(
        // 25
            ResourceLocation.withDefaultNamespace("iron_sword"),
            ResourceLocation.withDefaultNamespace("diamond_sword"),
            ResourceLocation.withDefaultNamespace("bow"),
            ResourceLocation.withDefaultNamespace("crossbow"),
            ResourceLocation.withDefaultNamespace("trident"),
            ResourceLocation.withDefaultNamespace("iron_axe"),
            ResourceLocation.withDefaultNamespace("shield"),
            ResourceLocation.withDefaultNamespace("iron_chestplate"),
            ResourceLocation.withDefaultNamespace("diamond_chestplate"),
            ResourceLocation.withDefaultNamespace("totem_of_undying"),
            ResourceLocation.withDefaultNamespace("golden_apple"),
            ResourceLocation.withDefaultNamespace("enchanted_golden_apple"),
            ResourceLocation.withDefaultNamespace("arrow"),
            ResourceLocation.withDefaultNamespace("golden_leggings"),
            ResourceLocation.withDefaultNamespace("diamond_boots"),
            ResourceLocation.withDefaultNamespace("diamond_helmet"),
            ResourceLocation.withDefaultNamespace("diamond"),
            ResourceLocation.withDefaultNamespace("emerald"),
            ResourceLocation.withDefaultNamespace("golden_carrot"),
            ResourceLocation.withDefaultNamespace("spectral_arrow"),
            ResourceLocation.withDefaultNamespace("echo_shard"),
            ResourceLocation.withDefaultNamespace("potato"),
            ResourceLocation.withDefaultNamespace("carrot"),
            ResourceLocation.withDefaultNamespace("poisonous_potato"),
            ResourceLocation.withDefaultNamespace("golden_boots"),
            ResourceLocation.withDefaultNamespace("tipped_arrow"),
            ResourceLocation.withDefaultNamespace("fireworks"),
            ResourceLocation.withDefaultNamespace("water_bucket"),
            ResourceLocation.withDefaultNamespace("fishing_rod"),
            ResourceLocation.withDefaultNamespace("wither_skeleton_skull"), //nether
            ResourceLocation.withDefaultNamespace("nether_wart"),//nether
            ResourceLocation.withDefaultNamespace("brewing_stand"), //nether
            ResourceLocation.withDefaultNamespace("ender_pearl"), //nether
            ResourceLocation.withDefaultNamespace("gold_block"), //nether
            ResourceLocation.withDefaultNamespace("netherite_upgrade_smithing_template"), //nether
            ResourceLocation.withDefaultNamespace("soul_speed"), //nether
            ResourceLocation.withDefaultNamespace("enchanting_table"), //nether
            ResourceLocation.withDefaultNamespace("nether_quartz"), //nether
            ResourceLocation.withDefaultNamespace("ender_eye"),//nether
            ResourceLocation.withDefaultNamespace("netherite_sword"), //nether
            ResourceLocation.withDefaultNamespace("elytra"), //end
             ResourceLocation.withDefaultNamespace("end_crystal"), //end
            ResourceLocation.withDefaultNamespace("chorus_fruit") //end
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
