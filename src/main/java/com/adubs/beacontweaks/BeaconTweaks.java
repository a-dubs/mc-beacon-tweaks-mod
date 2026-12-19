package com.adubs.beacontweaks;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.LockCode;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;

public final class BeaconTweaks implements ModInitializer {
    public interface Ward {
        boolean beaconTweaks$toggle();
    }

    // Server thread only. Store positions, never references back to the world.
    private static final Map<ServerLevel, Map<BlockPos, Integer>> ACTIVE = new WeakHashMap<>();

    public static void update(ServerLevel level, BlockPos pos, int tier) {
        if (tier > 0) {
            ACTIVE.computeIfAbsent(level, key -> new HashMap<>()).put(pos, 10 + tier * 10);
        } else {
            var wards = ACTIVE.get(level);
            if (wards != null) wards.remove(pos);
        }
    }

    public static boolean protects(ServerLevel level, BlockPos spawn) {
        var wards = ACTIVE.get(level);
        if (wards == null) return false;
        for (var entry : wards.entrySet()) {
            BlockPos origin = entry.getKey();
            int range = entry.getValue();
            // Vanilla beacon effects extend upwards to build height.
            if (Math.abs(origin.getX() - spawn.getX()) <= range
                    && Math.abs(origin.getZ() - spawn.getZ()) <= range
                    && spawn.getY() >= origin.getY() - range) return true;
        }
        return false;
    }

    @Override
    public void onInitialize() {
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            var stack = player.getItemInHand(hand);
            var pos = hit.getBlockPos();
            if (player.isSpectator() || !player.mayBuild() || !stack.is(Items.SLIME_BALL)
                    || !(level.getBlockEntity(pos) instanceof BeaconBlockEntity beacon)) {
                return InteractionResult.PASS;
            }
            if (level instanceof ServerLevel server) {
                var lock = beacon.collectComponents().getOrDefault(DataComponents.LOCK, LockCode.NO_LOCK);
                if (!server.mayInteract(player, pos) || !lock.canUnlock(player)) return InteractionResult.FAIL;
                boolean enabled = ((Ward) beacon).beaconTweaks$toggle();
                if (enabled) stack.consume(1, player);
                beacon.setChanged();
                String message = !enabled ? "Slime ward off" : beacon.getBeamSections().isEmpty()
                        ? "Slime ward enabled • waiting for beacon power" : "Slime ward active";
                player.displayClientMessage(Component.literal(message), true);
            }
            return InteractionResult.SUCCESS;
        });
    }
}
