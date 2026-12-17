package com.kjelm.magnet_ring.block;

import com.kjelm.magnet_ring.MagnetRing;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final float HARDNESS = 3.5F;
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MagnetRing.MODID);

    public static final DeferredBlock<ChargingStationBlock> CHARGING_STATION = BLOCKS.registerBlock(
        "charging_station",
        ChargingStationBlock::new,
        properties -> properties
                .strength(HARDNESS)
                .sound(SoundType.LODESTONE)
                .requiresCorrectToolForDrops()
                .noOcclusion()
    );
}
