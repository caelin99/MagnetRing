package com.kjelm.magnet_ring.item;

import com.kjelm.magnet_ring.MagnetRing;
import com.kjelm.magnet_ring.block.ModBlocks;
import com.kjelm.magnet_ring.component.ModDataComponents;
import net.minecraft.world.item.BlockItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MagnetRing.MODID);

    public static final DeferredItem<MagnetRingItem> MAGNET_RING = ITEMS.registerItem(
            "magnet_ring",
            MagnetRingItem::new,
            properties -> properties
                    .stacksTo(1)
                    .component(ModDataComponents.ACTIVE.get(), false)
                    .component(ModDataComponents.CHARGE.get(), MagnetRingItem.INITIAL_CHARGE)
                    .component(ModDataComponents.MODE.get(), MagnetMode.ATTRACT)
    );
    public static final DeferredItem<BlockItem> CHARGING_STATION_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.CHARGING_STATION);

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
