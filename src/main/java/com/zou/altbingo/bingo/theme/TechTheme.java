package com.zou.altbingo.bingo.theme;

import net.minecraft.resources.ResourceLocation;

import java.util.List;


public class TechTheme extends BingoTheme {
    private static final List<ResourceLocation> MOB_POOL = List.of(
            ResourceLocation.fromNamespaceAndPath("minecraft", "blaze"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "magma_cube"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "ghast"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "wither_skeleton"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "enderman"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "creeper"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "silverfish"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "witch"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "husk"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "stray"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "piglin"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "hoglin"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "zombified_piglin"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "shulker"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "zombie"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "skeleton"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "spider"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "cave_spider"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "pillager"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "vindicator"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "allay"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "evoker"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "ravager"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "iron_golem"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "snow_golem"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "guardian"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "elder_guardian"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "drowned"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "piglin_brute"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "vex")
    );

    private static final List<ResourceLocation> ITEM_POOL = List.of(
            ResourceLocation.fromNamespaceAndPath("minecraft", "iron_ingot"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "gold_ingot"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "diamond"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "redstone"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "piston"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "hopper"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "dispenser"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "observer"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "comparator"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "repeater"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "blaze_rod"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "ender_eye"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "lodestone"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "smithing_table"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "enchanting_table"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "anvil"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "cauldron"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "furnace"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "blast_furnace"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "rail"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "copper_ingot"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "lightning_rod"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "redstone_torch"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "redstone_lamp"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "note_block"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "dropper"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "sticky_piston"), //nether
            ResourceLocation.fromNamespaceAndPath("minecraft", "target"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "minecart"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "powered_rail")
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
