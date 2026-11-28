package io.github.eggohito.simula.origin.manager;

import io.github.eggohito.kaya.manager.ContentAndTagManager;
import io.github.eggohito.kaya.resource.DependencyList;
import io.github.eggohito.simula.Simula;
import io.github.eggohito.simula.origin.OriginHolder;
import io.github.eggohito.simula.registry.manager.SimulaManagerKeys;
import io.github.eggohito.simula.util.services.SimulaServices;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface OriginManager extends ContentAndTagManager<ResourceLocation, OriginHolder> {

	ResourceLocation ID = Simula.id("manager/origin");

	DependencyList DEPENDENCIES = new DependencyList(ID);

	@ApiStatus.Internal
	void init();

	static OriginManager getInstance() {
		return SimulaServices.MANAGERS.getOrThrow(SimulaManagerKeys.ORIGIN);
	}

}
