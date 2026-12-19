package com.adubs.beacontweaks.client.mixin;

import com.adubs.beacontweaks.client.BeamCap;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.state.BeaconRenderState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BeaconRenderer.class)
abstract class BeaconRendererMixin {
    @Inject(method = "extract", at = @At("TAIL"))
    private static void beaconTweaks$extract(BlockEntity entity, BeaconRenderState state, float delta,
                                             Vec3 camera, CallbackInfo ci) {
        BeamCap cap = (BeamCap) state;
        cap.beaconTweaks$setHeight(0);
        if (!(entity instanceof BeaconBlockEntity) || entity.getLevel() == null || state.sections.isEmpty()) return;
        int height = 0;
        for (var section : state.sections) height += section.height();
        if (entity.getLevel().getBlockState(entity.getBlockPos().above(height)).is(Blocks.TINTED_GLASS)) {
            cap.beaconTweaks$setHeight(state.sections.getLast().height() + 1);
        }
    }

    // Vanilla stretches only the last color section to the sky.
    @ModifyConstant(method = "submit", constant = @Constant(intValue = 2048))
    private int beaconTweaks$end(int original, BeaconRenderState state) {
        int height = ((BeamCap) state).beaconTweaks$height();
        return height == 0 ? original : height;
    }
}
