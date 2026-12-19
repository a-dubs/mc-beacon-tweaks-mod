package com.adubs.beacontweaks.mixin;

import com.adubs.beacontweaks.BeaconTweaks;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BeaconBlockEntity.class)
abstract class BeaconMixin implements BeaconTweaks.Ward {
    @Shadow private int lastCheckY;
    @Shadow int levels;
    @Unique private boolean beaconTweaks$enabled;

    // Vanilla scans ten blocks per tick. Stop immediately below the first cap,
    // leaving all obstruction and stained glass checks below it to vanilla.
    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getHeight(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"))
    private static int beaconTweaks$limit(int top, Level level, BlockPos pos, BlockState state, BeaconBlockEntity beacon) {
        int start = ((BeaconMixin) (Object) beacon).lastCheckY + 1;
        var cursor = pos.mutable();
        for (int y = start; y <= top && y < start + 10; y++) {
            if (level.getBlockState(cursor.setY(y)).is(Blocks.TINTED_GLASS)) return y - 1;
        }
        return top;
    }

    @Override
    public boolean beaconTweaks$toggle() {
        beaconTweaks$enabled = !beaconTweaks$enabled;
        beaconTweaks$refresh((BeaconBlockEntity) (Object) this);
        return beaconTweaks$enabled;
    }

    @Unique
    private void beaconTweaks$refresh(BeaconBlockEntity beacon) {
        if (!(beacon.getLevel() instanceof ServerLevel server)) return;
        var pos = beacon.getBlockPos();
        boolean active = beaconTweaks$enabled && !beacon.getBeamSections().isEmpty();
        BeaconTweaks.update(server, pos, active ? levels : 0);
        if (active && server.getGameTime() % 20 == 0) {
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + .5, pos.getY() + .8,
                    pos.getZ() + .5, 4, .45, .3, .45, 0);
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private static void beaconTweaks$tick(Level level, BlockPos pos, BlockState state, BeaconBlockEntity beacon, CallbackInfo ci) {
        var self = (BeaconMixin) (Object) beacon;
        if (self.beaconTweaks$enabled) self.beaconTweaks$refresh(beacon);
    }

    @Inject(method = "setRemoved", at = @At("HEAD"))
    private void beaconTweaks$remove(CallbackInfo ci) {
        var beacon = (BeaconBlockEntity) (Object) this;
        if (beacon.getLevel() instanceof ServerLevel server) BeaconTweaks.update(server, beacon.getBlockPos(), 0);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void beaconTweaks$load(ValueInput input, CallbackInfo ci) {
        beaconTweaks$enabled = input.getBooleanOr("beacontweaks:ward", false);
        beaconTweaks$refresh((BeaconBlockEntity) (Object) this);
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void beaconTweaks$save(ValueOutput output, CallbackInfo ci) {
        if (beaconTweaks$enabled) output.putBoolean("beacontweaks:ward", true);
    }
}
