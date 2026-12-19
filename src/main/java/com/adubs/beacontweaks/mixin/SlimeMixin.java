package com.adubs.beacontweaks.mixin;

import com.adubs.beacontweaks.BeaconTweaks;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Slime.class)
abstract class SlimeMixin {
    @ModifyReturnValue(method = "checkSlimeSpawnRules", at = @At("RETURN"))
    private static boolean beaconTweaks$allow(boolean allowed, EntityType<Slime> type, LevelAccessor world,
            EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        // Only the slime chunk branch of vanilla natural spawning succeeds below Y 40.
        return allowed && !(type == EntityType.SLIME && reason == EntitySpawnReason.NATURAL
                && pos.getY() < 40 && world instanceof ServerLevel server && BeaconTweaks.protects(server, pos));
    }
}
