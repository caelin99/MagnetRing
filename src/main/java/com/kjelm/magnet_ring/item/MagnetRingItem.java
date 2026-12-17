package com.kjelm.magnet_ring.item;

import com.kjelm.magnet_ring.component.ModDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;
import java.util.List;

public class MagnetRingItem extends Item {

    private static final double PULL_RADIUS = 8.0;
    public static final int MAX_CHARGE = 1500;
    public static final int INITIAL_CHARGE = MAX_CHARGE/4;
    public static final int DRAIN_INTERVAL_TICKS = 14;
    public static final double PULL_SPEED = 0.45;

    public MagnetRingItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        if (!(entity instanceof Player player)) return;
        if (!isActive(stack)) return;
        if (!(getCharge(stack) > 0)) {
            toggleRing(stack, level, player);
            return;
        }

        if (player.isShiftKeyDown()) return;

        AABB searchBox = player.getBoundingBox().inflate(PULL_RADIUS);

        List<ItemEntity> nearbyItems = level.getEntitiesOfClass(ItemEntity.class, searchBox);

        Vec3 targetPos = player.position().add(0, player.getBbHeight() * 0.5, 0);

        for (ItemEntity itemEntity : nearbyItems) {
            if (itemEntity.hasPickUpDelay()) continue;

            Vec3 direction = targetPos.subtract(itemEntity.position());
            double distance = direction.length();

            if (distance > 0.1) {
                Vec3 desiredVelocity = direction.normalize().scale(PULL_SPEED);
                Vec3 smoothVelocity = itemEntity.getDeltaMovement().scale(0.5).add(desiredVelocity.scale(0.5));
                if (itemEntity.onGround()) {
                    smoothVelocity = smoothVelocity.add(0, 0.11, 0);
                }

                itemEntity.setDeltaMovement(smoothVelocity);
            }
        }
        if (level.getGameTime() % DRAIN_INTERVAL_TICKS == 0) {
            stack.set(ModDataComponents.CHARGE.get(), getCharge(stack) - 1);
        }

//        player.sendOverlayMessage(Component.literal("Charge is now " + charge));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int charge = stack.getOrDefault(ModDataComponents.CHARGE.get(), 0);

        if (!(charge > 0)) return InteractionResult.SUCCESS;

        if(!level.isClientSide()) toggleRing(stack, level, player);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.ACTIVE.get(), false);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.CHARGE.get(), 0) < MagnetRingItem.MAX_CHARGE;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int charge = stack.getOrDefault(ModDataComponents.CHARGE.get(), 0);
        charge = Math.clamp(charge, 0, MAX_CHARGE);
        return (int) (13.0 * charge / MAX_CHARGE);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        float chargePercentage = Mth.clamp(getCharge(stack) / (float) MAX_CHARGE, 0.0F, 1.0F);
        return Mth.hsvToRgb(chargePercentage / 3.0F, 1.0F, 1.0F);
    }

    public void toggleRing(ItemStack stack, Level level, Player player) {
        boolean isCurrentlyActive = stack.getOrDefault(ModDataComponents.ACTIVE.get(), false);
        boolean newState = !isCurrentlyActive;

        stack.set(ModDataComponents.ACTIVE.get(), newState);

        level.playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP,
                SoundSource.PLAYERS, 0.4f, newState ? 1.2f : 0.8f);
        player.sendOverlayMessage(Component.literal("Magnet Ring is " + (newState ? "ON" : "OFF")));
    }

    public static int getCharge(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.CHARGE.get(), 0);
    }

    public static boolean isActive(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.ACTIVE.get(), false);
    }
}
