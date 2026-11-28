package io.github.eggohito.simula.registry.manager;

import io.github.eggohito.kaya.manager.Manager;
import io.github.eggohito.simula.Simula;
import io.github.eggohito.simula.layer.manager.LayerManager;
import io.github.eggohito.simula.origin.manager.OriginManager;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public final class SimulaManagerKeys {

	private static final ResourceLocation ROOT = Simula.id("manager");

	public static final ResourceKey<OriginManager> ORIGIN = create("origin");
	public static final ResourceKey<LayerManager> LAYER = create("layer");

	private static <M extends Manager> ResourceKey<M> create(String path) {
		return Manager.createKey(ROOT, Simula.id(path));
	}

}
