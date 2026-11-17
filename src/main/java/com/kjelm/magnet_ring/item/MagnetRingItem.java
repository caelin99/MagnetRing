package com.kjelm.magnet_ring.item;

import com.kjelm.magnet_ring.component.ModDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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

import javax.annotation.Nullable;
import java.util.List;

public class MagnetRingItem extends Item {

    private static final double PULL_RADIUS = 8.0;
    public MagnetRingItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        if (!(entity instanceof Player player)) return;
        if (!stack.getOrDefault(ModDataComponents.ACTIVE.get(), false)) return;

        if (player.isShiftKeyDown()) return;

        AABB searchBox = player.getBoundingBox().inflate(PULL_RADIUS);

        List<ItemEntity> nearbyItems = level.getEntitiesOfClass(ItemEntity.class, searchBox);

        Vec3 targetPos = player.position().add(0, player.getBbHeight() * 0.5, 0);

        for (ItemEntity itemEntity : nearbyItems) {
            if (itemEntity.hasPickUpDelay()) continue;

            Vec3 direction = targetPos.subtract(itemEntity.position());
            double distance = direction.length();

            if (distance > 0.1) {
                Vec3 desiredVelocity = direction.normalize().scale(0.45);
                Vec3 smoothVelocity = itemEntity.getDeltaMovement().scale(0.5).add(desiredVelocity.scale(0.5));
                if (itemEntity.onGround()) {
                    smoothVelocity = smoothVelocity.add(0, 0.11, 0);
                }

                itemEntity.setDeltaMovement(itemEntity.getDeltaMovement().add(smoothVelocity));
            }
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if(!level.isClientSide()) {
            boolean isCurrentlyActive = stack.getOrDefault(ModDataComponents.ACTIVE.get(), false);
            boolean newState = !isCurrentlyActive;

            stack.set(ModDataComponents.ACTIVE.get(), newState);

            level.playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP,
                    SoundSource.PLAYERS, 0.4f, newState ? 1.2f : 0.8f);
            player.sendOverlayMessage(Component.literal("Magnet Ring is " + (newState ? "ON" : "OFF")));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.ACTIVE.get(), false);
    }
}
