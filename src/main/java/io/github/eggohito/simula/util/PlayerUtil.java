package io.github.eggohito.simula.util;

import io.github.eggohito.simula.integration.CarpetIntegration;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.world.entity.player.Player;

public final class PlayerUtil {

	public static boolean isFake(Player player) {
		return player instanceof FakePlayer
			|| CarpetIntegration.isFake(player);
	}

}
