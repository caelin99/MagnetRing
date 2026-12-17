package com.kjelm.magnet_ring.item;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NullMarked;

import java.util.function.IntFunction;
@NullMarked
public enum MagnetMode implements StringRepresentable {
    ATTRACT("attract"),
    REPEL("repel"),
    XP_ONLY("xp_only");

    public static final Codec<MagnetMode> CODEC = StringRepresentable.fromEnum(MagnetMode::values);

    private static final IntFunction<MagnetMode> BY_ID =
            ByIdMap.continuous(MagnetMode::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, MagnetMode> STREAM_CODEC =
            ByteBufCodecs.idMapper(BY_ID, MagnetMode::ordinal);


    private final String name;

    MagnetMode(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public Component getDisplayName() {
        return Component.translatable("mode.magnet_ring." + name);
    }

    public MagnetMode next() {
        return values()[(ordinal() + 1) % values().length];
    }
}
