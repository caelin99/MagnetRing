package com.kjelm.magnet_ring.datagen;

import com.kjelm.magnet_ring.block.ModBlocks;
import com.kjelm.magnet_ring.item.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        super(recipes, advancements);
    }

    @Override
    protected void buildRecipes() {
        shaped(RecipeCategory.DECORATIONS, ModBlocks.CHARGING_STATION.get())
                .define('E', Items.ENDER_PEARL)
                .define('I', Items.IRON_INGOT)
                .define('R', Items.REDSTONE_BLOCK)
                .define('S', Items.SMOOTH_STONE_SLAB)
                .pattern(" E ")
                .pattern("IRI")
                .pattern("SSS")
                .unlockedBy("has_ender_pearl", has(Items.ENDER_PEARL))
                .save(output);
        shaped(RecipeCategory.TOOLS, ModItems.MAGNET_RING.get())
                .define('E', Items.ENDER_PEARL)
                .define('G', Items.GOLD_INGOT)
                .define('L', Items.LAPIS_LAZULI)
                .define('R', Items.REDSTONE)
                .pattern("RGR")
                .pattern("LEL")
                .pattern(" L ")
                .unlockedBy("has_ender_pearl_and_gold_ingot", inventoryTrigger(ItemPredicate.Builder.item().of(items, Items.ENDER_PEARL),
                        ItemPredicate.Builder.item().of(items, Items.GOLD_INGOT)))
                .save(output);
    }
}
