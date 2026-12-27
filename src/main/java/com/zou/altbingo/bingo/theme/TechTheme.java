package com.zou.altbingo.bingo.theme;

import net.minecraft.resources.ResourceLocation;

import java.util.List;


public class TechTheme extends BingoTheme {
    private static final List<ResourceLocation> MOB_POOL = List.of(
            ResourceLocation.withDefaultNamespace("blaze"),
            ResourceLocation.withDefaultNamespace("magma_cube"),
            ResourceLocation.withDefaultNamespace("ghast"),
            ResourceLocation.withDefaultNamespace("wither_skeleton"),
            ResourceLocation.withDefaultNamespace("enderman"),
            ResourceLocation.withDefaultNamespace("creeper"),
            ResourceLocation.withDefaultNamespace("silverfish"),
            ResourceLocation.withDefaultNamespace("witch"),
            ResourceLocation.withDefaultNamespace("husk"),
            ResourceLocation.withDefaultNamespace("stray"),
            ResourceLocation.withDefaultNamespace("piglin"),
            ResourceLocation.withDefaultNamespace("hoglin"),
            ResourceLocation.withDefaultNamespace("zombified_piglin"),
            ResourceLocation.withDefaultNamespace("shulker"),
            ResourceLocation.withDefaultNamespace("zombie"),
            ResourceLocation.withDefaultNamespace("skeleton"),
            ResourceLocation.withDefaultNamespace("spider"),
            ResourceLocation.withDefaultNamespace("cave_spider"),
            ResourceLocation.withDefaultNamespace("pillager"),
            ResourceLocation.withDefaultNamespace("vindicator"),
            ResourceLocation.withDefaultNamespace("allay"),
            ResourceLocation.withDefaultNamespace("evoker"),
            ResourceLocation.withDefaultNamespace("ravager"),
            ResourceLocation.withDefaultNamespace("iron_golem"),
            ResourceLocation.withDefaultNamespace("snow_golem"),
            ResourceLocation.withDefaultNamespace("guardian"),
            ResourceLocation.withDefaultNamespace("elder_guardian"),
            ResourceLocation.withDefaultNamespace("drowned"),
            ResourceLocation.withDefaultNamespace("piglin_brute"),
            ResourceLocation.withDefaultNamespace("vex")
    );

    private static final List<ResourceLocation> ITEM_POOL = List.of(
            ResourceLocation.withDefaultNamespace("iron_ingot"),
            ResourceLocation.withDefaultNamespace("gold_ingot"),
            ResourceLocation.withDefaultNamespace("diamond"),
            ResourceLocation.withDefaultNamespace("redstone"),
            ResourceLocation.withDefaultNamespace("piston"),
            ResourceLocation.withDefaultNamespace("hopper"),
            ResourceLocation.withDefaultNamespace("dispenser"),
            ResourceLocation.withDefaultNamespace("observer"), //nether
            ResourceLocation.withDefaultNamespace("comparator"), //nether
            ResourceLocation.withDefaultNamespace("repeater"),
            ResourceLocation.withDefaultNamespace("blaze_rod"), //nether
            ResourceLocation.withDefaultNamespace("ender_eye"), //nether
            ResourceLocation.withDefaultNamespace("lodestone"), //nether
            ResourceLocation.withDefaultNamespace("smithing_table"),
            ResourceLocation.withDefaultNamespace("enchanting_table"),
            ResourceLocation.withDefaultNamespace("anvil"),
            ResourceLocation.withDefaultNamespace("cauldron"), 
            ResourceLocation.withDefaultNamespace("furnace"),
            ResourceLocation.withDefaultNamespace("blast_furnace"),
            ResourceLocation.withDefaultNamespace("rail"),
            ResourceLocation.withDefaultNamespace("copper_ingot"),
            ResourceLocation.withDefaultNamespace("lightning_rod"),
            ResourceLocation.withDefaultNamespace("redstone_torch"),
            ResourceLocation.withDefaultNamespace("redstone_lamp"), //nether
            ResourceLocation.withDefaultNamespace("note_block"),
            ResourceLocation.withDefaultNamespace("dropper"),
            ResourceLocation.withDefaultNamespace("sticky_piston"), //nether
            ResourceLocation.withDefaultNamespace("target"),
            ResourceLocation.withDefaultNamespace("minecart"),
            ResourceLocation.withDefaultNamespace("powered_rail")
    );

    private static final List<ResourceLocation> ADVANCEMENT_POOL = List.of(
            ResourceLocation.tryParse("story/enchantments"),
            ResourceLocation.tryParse("story/mine_diamond"),
            ResourceLocation.tryParse("story/smelt_iron"),
            ResourceLocation.tryParse("story/iron_tools"),
            ResourceLocation.tryParse("story/form_obsidian"),
            ResourceLocation.tryParse("story/deflect_arrow"),
            ResourceLocation.tryParse("story/upgrade_tools"),
            ResourceLocation.tryParse("story/obtain_armor"),
            ResourceLocation.tryParse("story/shiny_gear"),
            ResourceLocation.tryParse("story/enchant_item"),
            ResourceLocation.tryParse("story/follow_ender_eye"),
            ResourceLocation.tryParse("altbingo:tech_farmer"),
            ResourceLocation.tryParse("story/enter_the_nether"), //nether
            ResourceLocation.tryParse("nether/obtain_blaze_rod"), //nether
            ResourceLocation.tryParse("nether/brew_potion"), //nether
            ResourceLocation.tryParse("nether/obtain_ancient_debris"), //nether
            ResourceLocation.tryParse("nether/distract_piglin"), //nether
            ResourceLocation.tryParse("nether/charge_respawn_anchor"), //nether
            ResourceLocation.tryParse("nether/find_fortress"), //nether
            ResourceLocation.tryParse("adventure/totem_of_undying"), 
            ResourceLocation.tryParse("story/enter_the_end"), //end
            ResourceLocation.tryParse("altbingo:catapult"), //end 
            ResourceLocation.tryParse("altbingo:explosive_revenge"), //nether
            ResourceLocation.tryParse("altbingo:fast_arrows"), //end
            ResourceLocation.tryParse("altbingo:nothing_there"),
            ResourceLocation.tryParse("altbingo:poehali"),
            ResourceLocation.tryParse("husbandry/plant_seed") 
    );

    public TechTheme() {
        super("tech", MOB_POOL, ITEM_POOL, ADVANCEMENT_POOL);
    }
}
