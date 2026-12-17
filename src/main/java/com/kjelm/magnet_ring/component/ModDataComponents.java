package com.kjelm.magnet_ring.component;

import com.kjelm.magnet_ring.MagnetRing;
import com.kjelm.magnet_ring.item.MagnetMode;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;


public class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MagnetRing.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> ACTIVE =
            DATA_COMPONENTS.registerComponentType(
                    "active",
                    booleanBuilder -> booleanBuilder
                            .persistent(Codec.BOOL)
                            .networkSynchronized(ByteBufCodecs.BOOL)
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CHARGE =
            DATA_COMPONENTS.registerComponentType(
                    "charge",
                    integerBuilder -> integerBuilder
                            .persistent(Codec.INT)
                            .networkSynchronized(ByteBufCodecs.VAR_INT)
                            .ignoreSwapAnimation()
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MagnetMode>> MODE =
            DATA_COMPONENTS.registerComponentType(
                    "mode",
                    magnetModeBuilder -> magnetModeBuilder
                            .persistent(MagnetMode.CODEC)
                            .networkSynchronized(MagnetMode.STREAM_CODEC)
            );

    public static void register(IEventBus eventBus) {
        DATA_COMPONENTS.register(eventBus);
    }
}
