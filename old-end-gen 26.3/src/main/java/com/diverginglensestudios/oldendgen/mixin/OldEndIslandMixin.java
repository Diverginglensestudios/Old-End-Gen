package com.diverginglensestudios.oldendgen.mixin;

import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

// Targets the nested static inner class inside DensityFunctions using the '$' delimiter
@Mixin(targets = "net.minecraft.world.level.levelgen.densityfunction.generator.EndIslandFunction")
public class OldEndIslandMixin {

	/**
	 * @author Diverging Lense Studios
	 * @reason Overwrites the Snapshot 6 math to restore the legacy 32-bit integer overflow ring bug.
	 */
	@Overwrite
	private static float getHeightValue(SimplexNoise islandNoise, int sectionX, int sectionZ) {
		int chunkX = sectionX / 2;
		int chunkZ = sectionZ / 2;
		int subSectionX = sectionX % 2;
		int subSectionZ = sectionZ % 2;

		float doffs = 100.0F - Mth.sqrt((float)(sectionX * sectionX + sectionZ * sectionZ)) * 8.0F;
		doffs = Mth.clamp(doffs, -100.0F, 80.0F);

		for (int xo = -12; xo <= 12; ++xo) {
			for (int zo = -12; zo <= 12; ++zo) {
				long totalChunkX = (long)(chunkX + xo);
				long totalChunkZ = (long)(chunkZ + zo);

				if (totalChunkX * totalChunkX + totalChunkZ * totalChunkZ > 4096L && islandNoise.get((double)totalChunkX, (double)totalChunkZ) < (double)-0.9F) {
					float islandSize = (Mth.abs((float)totalChunkX) * 3439.0F + Mth.abs((float)totalChunkZ) * 147.0F) % 13.0F + 9.0F;
					float xd = (float)(subSectionX - xo * 2);
					float zd = (float)(subSectionZ - zo * 2);
					float newDoffs = 100.0F - Mth.sqrt(xd * xd + zd * zd) * islandSize;
					newDoffs = Mth.clamp(newDoffs, -100.0F, 80.0F);
					doffs = Math.max(doffs, newDoffs);
				}
			}
		}

		return doffs;
	}
}
