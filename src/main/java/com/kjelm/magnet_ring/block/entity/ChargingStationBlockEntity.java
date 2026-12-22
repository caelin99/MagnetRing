package com.kjelm.magnet_ring.block.entity;

import com.kjelm.magnet_ring.MagnetRing;
import com.kjelm.magnet_ring.item.MagnetRingItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class ChargingStationBlockEntity extends BlockEntity implements GameEventListener.Provider<ChargingStationBlockEntity.LightningListener> {
    private ItemStack ring = ItemStack.EMPTY;
    private int storedCharge = 0;
    public static final float RING_HEIGHT = 0.85F;
    private static final int CHARGE_PER_SECOND = 5;
    private static final int CREEPER_CHARGE_PER_SECOND = 25;
    private static final int ELECTRIC_PARTICLE_AMOUNT = 3;
    private static final float ELECTRIC_PARTICLE_SPREAD = 0.2F;
    private static final float ELECTRIC_PARTICLE_SPEED = 0.05F;
    private static final SoundEvent CHARGE_SOUND = SoundEvents.BEACON_ACTIVATE;
    private static final SoundEvent CHARGE_FULL_SOUND = SoundEvents.PLAYER_LEVELUP;
    private static final int LIGHTNING_ROD_RANGE = 4;
    private static final int STRIKE_CHARGE = 1000;
    private static final int MAX_STORED_CHARGE = 3000;
    private static final int LIGHTNING_CHARGE_PER_SECOND = 100;


    private final LightningListener lightninglistener;

    public ChargingStationBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CHARGING_STATION.get(), pos, state);
        lightninglistener = new LightningListener(new BlockPositionSource(pos));
    }

    @Override
    public LightningListener getListener() {
        return lightninglistener;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!ring.isEmpty()) {
            output.store("Ring", ItemStack.CODEC, ring);
        }
        output.putInt("StoredCharge", storedCharge);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ring = input.read("Ring", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        storedCharge = input.getIntOr("StoredCharge", 0);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), ring);
        }
    }

    private static boolean hasCreeperHead(Level level, BlockPos pos) {
        for (BlockPos nearby : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, 1, 2))) {
            BlockState state = level.getBlockState(nearby);
            if (state.is(Blocks.CREEPER_HEAD) || state.is(Blocks.CREEPER_WALL_HEAD)) {
                return true;
            }
        }
        return false;
    }

    public ItemStack getRing() {
        return this.ring;
    }

    public void setRing(ItemStack newRing) {
        ring = newRing;
        this.setChanged();
        if (this.getLevel() != null) {
            this.getLevel().sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    public static void serverTick(Level level, BlockPos blockPos, BlockState ignoredBlockState, ChargingStationBlockEntity station) {
        var ring = station.getRing();
        if (!(level.getGameTime() % 20 == 0)) return;
        if (ring.isEmpty() || MagnetRingItem.getCharge(ring) >= MagnetRingItem.MAX_CHARGE) return;

        int chargeAmount = hasCreeperHead(level, blockPos) ? CREEPER_CHARGE_PER_SECOND: CHARGE_PER_SECOND;
        MagnetRingItem.addCharge(ring, chargeAmount);

        if (station.storedCharge > 0) {
            int chargeLeft = MagnetRingItem.MAX_CHARGE - MagnetRingItem.getCharge(ring);
            int extraChargeAmount = Math.min(LIGHTNING_CHARGE_PER_SECOND, Math.min(station.storedCharge, chargeLeft));
            MagnetRingItem.addCharge(ring, extraChargeAmount);
            station.storedCharge -= extraChargeAmount;
        }

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    blockPos.getX() + 0.5F, blockPos.getY() + RING_HEIGHT, blockPos.getZ() + 0.5F,
                    ELECTRIC_PARTICLE_AMOUNT,
                    ELECTRIC_PARTICLE_SPREAD, ELECTRIC_PARTICLE_SPREAD, ELECTRIC_PARTICLE_SPREAD,
                    ELECTRIC_PARTICLE_SPEED);
            if (level.getGameTime() % 40 == 0)
                level.playSound(null, blockPos, CHARGE_SOUND, SoundSource.BLOCKS, 0.6F, 1.5F);
        }

        if (MagnetRingItem.getCharge(ring) == MagnetRingItem.MAX_CHARGE) {
            level.playSound(null, blockPos, CHARGE_FULL_SOUND, SoundSource.BLOCKS, 1.5F, 0.75F);
            station.setRing(ring);
        }
        else station.setChanged();
    }

    public class LightningListener implements GameEventListener {
        private final PositionSource positionSource;

        private LightningListener(PositionSource source) {
            positionSource = source;
        }
        @Override
        public PositionSource getListenerSource() {
            return positionSource;
        }

        @Override
        public int getListenerRadius() {
            return 8;
        }

        @Override
        public boolean handleGameEvent(ServerLevel serverLevel, Holder<GameEvent> event, GameEvent.Context context, Vec3 vec3) {
            if (!event.is(GameEvent.LIGHTNING_STRIKE.key())) return false;

            BlockPos position = BlockPos.containing(vec3.x, vec3.y - 1.0E-6, vec3.z);
            BlockState stateBelow = serverLevel.getBlockState(position);
            if (!(stateBelow.getBlock() instanceof LightningRodBlock)) return false;

            if (position.distChessboard(worldPosition) > LIGHTNING_ROD_RANGE) return false;

            storedCharge = Math.min(storedCharge + STRIKE_CHARGE, MAX_STORED_CHARGE);
            setChanged();

            MagnetRing.LOGGER.info("Lightning hit {} at {}.\nCurrent charge is : {}", position, worldPosition, storedCharge);
            return true;
        }
    }
}
