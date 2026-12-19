package com.oilmod.oil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.server.level.ServerLevel;

/**
 * Deposits are not stored in the world. Each 64x64 region may contain one deposit,
 * decided by a hash of (world seed, region). Only the amount already pumped is saved.
 */
public final class OilDeposits {
	public static final int REGION = 64;
	/** Horizontal radius around the deposit centre where a derrick can pump. */
	public static final int RADIUS = 14;
	public static final int MAX_TOTAL = 1_000_000;

	public record Deposit(String key, int x, int z, int total, int remaining) {
	}

	private static long mix(long z) {
		z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
		z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
		return z ^ (z >>> 31);
	}

	private static boolean isOilBiome(Holder<Biome> b) {
		return b.is(Biomes.DESERT) || b.is(Biomes.BADLANDS) || b.is(Biomes.ERODED_BADLANDS)
				|| b.is(Biomes.WOODED_BADLANDS) || b.is(Biomes.SWAMP) || b.is(Biomes.MANGROVE_SWAMP);
	}

	private static Deposit at(ServerLevel level, OilData data, int rx, int rz) {
		long h = mix(level.getSeed() ^ mix(rx * 0x9E3779B97F4A7C15L + rz * 0xC2B2AE3D27D4EB4FL));
		double roll = ((h >>> 11) & 0xFFFFFL) / (double) 0x100000;
		int cx = rx * REGION + 8 + (int) Math.floorMod(h >>> 20, (long) (REGION - 16));
		int cz = rz * REGION + 8 + (int) Math.floorMod(h >>> 40, (long) (REGION - 16));

		double chance = isOilBiome(level.getBiome(new BlockPos(cx, 64, cz))) ? 0.30 : 0.06;
		if (roll > chance) {
			return null;
		}
		int total = 200_000 + (int) (((h >>> 56) & 0xFF) / 255.0 * (MAX_TOTAL - 200_000));
		String key = rx + "," + rz;
		int remaining = Math.max(0, total - data.getUsed(key));
		return new Deposit(key, cx, cz, total, remaining);
	}

	/** Nearest deposit with oil left within radiusBlocks (horizontal distance), or null. */
	public static Deposit nearest(ServerLevel level, BlockPos pos, int radiusBlocks) {
		OilData data = level.getDataStorage().computeIfAbsent(OilData.TYPE);
		int rxMin = Math.floorDiv(pos.getX() - radiusBlocks, REGION);
		int rxMax = Math.floorDiv(pos.getX() + radiusBlocks, REGION);
		int rzMin = Math.floorDiv(pos.getZ() - radiusBlocks, REGION);
		int rzMax = Math.floorDiv(pos.getZ() + radiusBlocks, REGION);

		Deposit best = null;
		double bestDist = Double.MAX_VALUE;
		for (int rx = rxMin; rx <= rxMax; rx++) {
			for (int rz = rzMin; rz <= rzMax; rz++) {
				Deposit d = at(level, data, rx, rz);
				if (d == null || d.remaining() <= 0) {
					continue;
				}
				double dx = d.x() - pos.getX();
				double dz = d.z() - pos.getZ();
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist <= radiusBlocks && dist < bestDist) {
					best = d;
					bestDist = dist;
				}
			}
		}
		return best;
	}

	public static void extract(ServerLevel level, Deposit d, int amount) {
		level.getDataStorage().computeIfAbsent(OilData.TYPE).addUsed(d.key(), amount);
	}
}
