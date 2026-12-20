package com.kjelm.magnet_ring.block;

import com.kjelm.magnet_ring.block.entity.ChargingStationBlockEntity;
import com.kjelm.magnet_ring.block.entity.ModBlockEntities;
import com.kjelm.magnet_ring.component.ModDataComponents;
import com.kjelm.magnet_ring.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class ChargingStationBlock extends BaseEntityBlock {

    public ChargingStationBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    private static final VoxelShape SHAPE = Block.column(16.0, 0.0, 8.0);

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new ChargingStationBlockEntity(blockPos, blockState);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (itemStack.is(ModItems.MAGNET_RING.get())
        && level.getBlockEntity(pos) instanceof ChargingStationBlockEntity station
        && station.getRing().isEmpty()) {
            if (!level.isClientSide()) {
                ItemStack placed = itemStack.split(1);
                placed.set(ModDataComponents.ACTIVE.get(), false);
                station.setRing(placed);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        // Not a station: stop here. Below this line, "station" is always valid.
        if (!(level.getBlockEntity(pos) instanceof ChargingStationBlockEntity station))
            return InteractionResult.PASS;
        // Nothing to take
        if (station.getRing().isEmpty())
            return InteractionResult.PASS;

        // Only the server may change items; the client just swings the arm
        if (!level.isClientSide()) {
            ItemStack ring = station.getRing();   // remember the ring
            station.setRing(ItemStack.EMPTY);     // empty the station

            if (player.getMainHandItem().isEmpty()) {
                player.setItemInHand(InteractionHand.MAIN_HAND, ring);
            } else {
                // Goes to a free slot, or drops at the player's feet if the inventory is full
                player.getInventory().placeItemBackInInventory(ring, Prediction.SERVER_ONLY);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return createTickerHelper(type, ModBlockEntities.CHARGING_STATION.get(), ChargingStationBlockEntity::serverTick);
    }
}
