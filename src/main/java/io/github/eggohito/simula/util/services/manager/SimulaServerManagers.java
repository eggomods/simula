package io.github.eggohito.simula.util.services.manager;

import io.github.eggohito.kaya.util.services.manager.AbstractManagers;
import io.github.eggohito.simula.layer.manager.ServerLayerManager;
import io.github.eggohito.simula.origin.manager.ServerOriginManager;
import io.github.eggohito.simula.registry.manager.SimulaManagerKeys;

public final class SimulaServerManagers extends AbstractManagers implements SimulaManagers {

	public SimulaServerManagers() {
		super(builder -> builder
			.put(SimulaManagerKeys.ORIGIN, new ServerOriginManager())
			.put(SimulaManagerKeys.LAYER, new ServerLayerManager())
		);
	}

}
