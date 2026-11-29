package io.github.eggohito.simula.integration;

import carpet.patches.EntityPlayerMPFake;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.player.Player;

public final class CarpetIntegration {

	public static boolean isFake(Player player) {
		return FabricLoader.getInstance().isModLoaded("carpet")
			&& player instanceof EntityPlayerMPFake;
	}

}
