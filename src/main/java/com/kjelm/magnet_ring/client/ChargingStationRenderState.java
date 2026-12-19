package com.kjelm.magnet_ring.client;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

public class ChargingStationRenderState extends BlockEntityRenderState {
    public final ItemStackRenderState ring = new ItemStackRenderState();
    public float bobTime;
}
