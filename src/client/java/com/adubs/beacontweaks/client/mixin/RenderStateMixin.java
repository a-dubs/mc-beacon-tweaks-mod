package com.adubs.beacontweaks.client.mixin;

import com.adubs.beacontweaks.client.BeamCap;
import net.minecraft.client.renderer.blockentity.state.BeaconRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BeaconRenderState.class)
abstract class RenderStateMixin implements BeamCap {
    @Unique private int beaconTweaks$height;

    public void beaconTweaks$setHeight(int height) {
        beaconTweaks$height = height;
    }

    public int beaconTweaks$height() {
        return beaconTweaks$height;
    }
}
