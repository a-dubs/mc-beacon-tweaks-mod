package com.adubs.beacontweaks;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.phys.BlockHitResult;

public class BeaconTests {
    @GameTest
    public void slimeChunkSpawn(GameTestHelper test) {
        var level = test.getLevel();
        var origin = test.absolutePos(new BlockPos(2, 2, 2));
        // Find a real slime chunk, then replay identical spawn rolls with the ward on and off.
        for (int i = 0; i < 256; i++) {
            var pos = origin.offset((i % 16 - 8) * 16, 0, (i / 16 - 8) * 16);
            if (WorldgenRandom.seedSlimeChunk(pos.getX() >> 4, pos.getZ() >> 4,
                    level.getSeed(), 987234911L).nextInt(10) != 0) continue;
            var previous = level.getBlockState(pos.below());
            level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
            try {
                for (int seed = 0; seed < 256; seed++) {
                    if (!Slime.checkSlimeSpawnRules(EntityType.SLIME, level, EntitySpawnReason.NATURAL,
                            pos, RandomSource.create(seed))) continue;
                    BeaconTweaks.update(level, pos, 1);
                    test.assertTrue(!Slime.checkSlimeSpawnRules(EntityType.SLIME, level,
                            EntitySpawnReason.NATURAL, pos, RandomSource.create(seed)), "Ward should veto spawn");
                    test.assertTrue(Slime.checkSlimeSpawnRules(EntityType.SLIME, level,
                            EntitySpawnReason.SPAWNER, pos, RandomSource.create(seed)), "Spawner should work");
                    test.succeed();
                    return;
                }
            } finally {
                BeaconTweaks.update(level, pos, 0);
                level.setBlockAndUpdate(pos.below(), previous);
            }
            break;
        }
        test.fail("No successful vanilla spawn to compare");
    }

    @GameTest(maxTicks = 120)
    public void undergroundWard(GameTestHelper test) {
        var level = test.getLevel();
        var pos = test.absolutePos(new BlockPos(3, 2, 3));
        for (var p : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, -1, 1))) {
            level.setBlockAndUpdate(p, Blocks.IRON_BLOCK.defaultBlockState());
        }
        level.setBlockAndUpdate(pos, Blocks.BEACON.defaultBlockState());
        level.setBlockAndUpdate(pos.above(2), Blocks.TINTED_GLASS.defaultBlockState());
        level.setBlockAndUpdate(pos.above(3), Blocks.STONE.defaultBlockState());
        var beacon = (BeaconBlockEntity) level.getBlockEntity(pos);
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        var balls = new ItemStack(Items.SLIME_BALL, 3);
        player.setItemInHand(InteractionHand.MAIN_HAND, balls);
        var hit = new BlockHitResult(pos.getCenter(), Direction.UP, pos, false);
        Runnable click = () -> UseBlockCallback.EVENT.invoker().interact(player, level, InteractionHand.MAIN_HAND, hit);
        test.runAfterDelay(85, () -> {
            test.assertTrue(beacon.getBeamSections().getFirst().getHeight() == 2, "Beam should reach glass");
            click.run();
            test.assertTrue(balls.getCount() == 2, "Enable costs one slimeball");
            test.assertTrue(BeaconTweaks.protects(level, pos.offset(20, -20, -20)), "Tier one corner");
            test.assertTrue(!BeaconTweaks.protects(level, pos.east(21)), "Outside tier one");
            click.run();
            test.assertTrue(balls.getCount() == 2 && !BeaconTweaks.protects(level, pos), "Free disable");
            click.run();
            level.setBlockAndUpdate(pos.above(), Blocks.STONE.defaultBlockState());
        });
        test.runAfterDelay(90, () -> {
            test.assertTrue(!BeaconTweaks.protects(level, pos), "Blocked below cap");
            level.setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
        });
        test.runAfterDelay(95, () -> {
            test.assertTrue(BeaconTweaks.protects(level, pos), "Restored");
            level.destroyBlock(pos, false);
            test.assertTrue(!BeaconTweaks.protects(level, pos), "Removed");
            test.succeed();
        });
    }
}
