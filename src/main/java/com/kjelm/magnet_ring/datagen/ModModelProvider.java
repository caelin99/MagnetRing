package com.kjelm.magnet_ring.datagen;

import com.kjelm.magnet_ring.MagnetRing;
import com.kjelm.magnet_ring.block.ModBlocks;
import com.kjelm.magnet_ring.component.ModDataComponents;
import com.kjelm.magnet_ring.item.ModItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.renderer.item.properties.conditional.HasComponent;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, MagnetRing.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        Block station = ModBlocks.CHARGING_STATION.get();
        Identifier model = ModelTemplates.SLAB_BOTTOM.create(station, TextureMapping.column(Blocks.LODESTONE), blockModels.modelOutput);
        blockModels.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(station, BlockModelGenerators.plainVariant(model)));

        Item ring = ModItems.MAGNET_RING.get();
        Identifier off = itemModels.createFlatItemModel(ring, "_off", ModelTemplates.FLAT_ITEM);
        Identifier on = itemModels.createFlatItemModel(ring, "_on", ModelTemplates.FLAT_ITEM);

        itemModels.itemModelOutput.accept(ring, ItemModelUtils.conditional(
                new HasComponent(ModDataComponents.ACTIVE.get(), true),
                ItemModelUtils.plainModel(on),
                ItemModelUtils.plainModel(off)
        ));
    }
}
