package com.zou.altbingo.bingo.theme;

import net.minecraft.resources.ResourceLocation;

import java.util.List;


public class TechTheme extends BingoTheme {
    private static final List<ResourceLocation> MOB_POOL = List.of(
            new ResourceLocation("minecraft", "blaze"),
            new ResourceLocation("minecraft", "magma_cube"),
            new ResourceLocation("minecraft", "ghast"),
            new ResourceLocation("minecraft", "wither_skeleton"),
            new ResourceLocation("minecraft", "enderman"),
            new ResourceLocation("minecraft", "creeper"),
            new ResourceLocation("minecraft", "silverfish"),
            new ResourceLocation("minecraft", "witch"),
            new ResourceLocation("minecraft", "husk"),
            new ResourceLocation("minecraft", "stray"),
            new ResourceLocation("minecraft", "piglin"),
            new ResourceLocation("minecraft", "hoglin"),
            new ResourceLocation("minecraft", "zombified_piglin"),
            new ResourceLocation("minecraft", "shulker"),
            new ResourceLocation("minecraft", "zombie"),
            new ResourceLocation("minecraft", "skeleton"),
            new ResourceLocation("minecraft", "spider"),
            new ResourceLocation("minecraft", "cave_spider"),
            new ResourceLocation("minecraft", "pillager"),
            new ResourceLocation("minecraft", "vindicator"),
            new ResourceLocation("minecraft", "allay"),
            new ResourceLocation("minecraft", "evoker"),
            new ResourceLocation("minecraft", "ravager"),
            new ResourceLocation("minecraft", "iron_golem"),
            new ResourceLocation("minecraft", "snow_golem"),
            new ResourceLocation("minecraft", "guardian"),
            new ResourceLocation("minecraft", "elder_guardian"),
            new ResourceLocation("minecraft", "drowned"),
            new ResourceLocation("minecraft", "piglin_brute"),
            new ResourceLocation("minecraft", "vex")
    );

    private static final List<ResourceLocation> ITEM_POOL = List.of(
            new ResourceLocation("minecraft", "iron_ingot"),
            new ResourceLocation("minecraft", "gold_ingot"),
            new ResourceLocation("minecraft", "diamond"),
            new ResourceLocation("minecraft", "redstone"),
            new ResourceLocation("minecraft", "piston"),
            new ResourceLocation("minecraft", "hopper"),
            new ResourceLocation("minecraft", "dispenser"),
            new ResourceLocation("minecraft", "observer"), //nether
            new ResourceLocation("minecraft", "comparator"), //nether
            new ResourceLocation("minecraft", "repeater"),
            new ResourceLocation("minecraft", "blaze_rod"), //nether
            new ResourceLocation("minecraft", "ender_eye"), //nether
            new ResourceLocation("minecraft", "lodestone"), //nether
            new ResourceLocation("minecraft", "smithing_table"),
            new ResourceLocation("minecraft", "enchanting_table"),
            new ResourceLocation("minecraft", "anvil"),
            new ResourceLocation("minecraft", "cauldron"), 
            new ResourceLocation("minecraft", "furnace"),
            new ResourceLocation("minecraft", "blast_furnace"),
            new ResourceLocation("minecraft", "rail"),
            new ResourceLocation("minecraft", "copper_ingot"),
            new ResourceLocation("minecraft", "lightning_rod"),
            new ResourceLocation("minecraft", "redstone_torch"),
            new ResourceLocation("minecraft", "redstone_lamp"), //nether
            new ResourceLocation("minecraft", "note_block"),
            new ResourceLocation("minecraft", "dropper"),
            new ResourceLocation("minecraft", "sticky_piston"), //nether
            new ResourceLocation("minecraft", "target"),
            new ResourceLocation("minecraft", "minecart"),
            new ResourceLocation("minecraft", "powered_rail")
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
