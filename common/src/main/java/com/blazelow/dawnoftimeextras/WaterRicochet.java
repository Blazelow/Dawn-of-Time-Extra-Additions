package com.blazelow.dawnoftimeextras;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class WaterRicochet {
    private static final double[][] COLUMNS = {{0.5, 0.22}, {0.78, 0.5}, {0.5, 0.78}, {0.22, 0.5}, {0.5, 0.5}};

    private WaterRicochet() {
    }

    public static void spawn(Level level, BlockPos pos, boolean[] trickles, RandomSource random) {
        for (Player player : level.players()) {
            AABB box = player.getBoundingBox();
            if (box.maxY < pos.getY() || box.maxY >= pos.getY() + 1) {
                continue;
            }
            for (int i = 0; i < COLUMNS.length; i++) {
                if (!trickles[i]) {
                    continue;
                }
                double x = pos.getX() + COLUMNS[i][0];
                double z = pos.getZ() + COLUMNS[i][1];
                if (x < box.minX - 0.1 || x > box.maxX + 0.1 || z < box.minZ - 0.1 || z > box.maxZ + 0.1) {
                    continue;
                }
                for (int k = 0; k < 6; k++) {
                    double angle = random.nextDouble() * Math.PI * 2.0;
                    double speed = 0.05 + random.nextDouble() * 0.06;
                    level.addParticle(ParticleTypes.SPLASH, x, box.maxY + 0.02, z,
                            Math.cos(angle) * speed, 0.1 + random.nextDouble() * 0.1, Math.sin(angle) * speed);
                }
            }
        }
    }
}
