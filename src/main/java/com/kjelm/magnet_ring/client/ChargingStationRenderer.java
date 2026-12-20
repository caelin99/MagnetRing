package com.kjelm.magnet_ring.client;

import com.kjelm.magnet_ring.block.entity.ChargingStationBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class ChargingStationRenderer implements BlockEntityRenderer<ChargingStationBlockEntity, ChargingStationRenderState> {
    private final ItemModelResolver itemModelResolver;
    public ChargingStationRenderer(BlockEntityRendererProvider.Context context) {
        itemModelResolver = context.itemModelResolver();
    }

    @Override
    public ChargingStationRenderState createRenderState() {
        return new ChargingStationRenderState();
    }

    @Override
    public void extractRenderState(ChargingStationBlockEntity blockEntity, ChargingStationRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        itemModelResolver.updateForTopItem(state.ring, blockEntity.getRing(), ItemDisplayContext.FIXED, blockEntity.getLevel(), null, (int) blockEntity.getBlockPos().asLong());
        if (blockEntity.getLevel() != null) {
            state.bobTime = Math.floorMod(blockEntity.getLevel().getGameTime(), 80) + partialTicks;
        }
    }

    @Override
    public void submit(ChargingStationRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (state.ring.isEmpty()) return;
        float bob = Mth.sin(state.bobTime / 80.0F * Mth.TWO_PI) * 0.05F;
        poseStack.pushPose();
        poseStack.translate(0.5F, ChargingStationBlockEntity.RING_HEIGHT + bob, 0.5F);
        poseStack.rotate(camera.orientation);
        poseStack.scale(0.5F,0.5F, 0.5F);
        state.ring.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }
}
