package com.nightmare;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;

/** Decides when the Hollow One comes. */
public class Director {
	private int countdown = 20 * 60;

	public void tick(MinecraftServer server) {
		if (--countdown > 0) return;
		countdown = 100;

		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			ServerLevel level = player.level();
			if (player.isSpectator() || !player.isAlive() || level.getDifficulty() == Difficulty.PEACEFUL) continue;
			if (!level.getEntitiesOfClass(HollowEntity.class, player.getBoundingBox().inflate(96)).isEmpty()) continue;

			BlockPos pos = player.blockPosition().offset(level.getRandom().nextInt(17) - 8, 0, 12);
			if (Nightmare.HOLLOW.spawn(level, pos, EntitySpawnReason.EVENT) != null) {
				// Next visit in 3 to 6 minutes (the visit itself lasts 2.5).
				countdown = 20 * (180 + level.getRandom().nextInt(180));
			}
		}
	}
}
