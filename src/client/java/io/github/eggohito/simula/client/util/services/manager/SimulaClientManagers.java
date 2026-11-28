package io.github.eggohito.simula.client.util.services.manager;

import io.github.eggohito.kaya.util.services.manager.AbstractManagers;
import io.github.eggohito.simula.client.layer.manager.ClientLayerManager;
import io.github.eggohito.simula.client.origin.manager.ClientOriginManager;
import io.github.eggohito.simula.registry.manager.SimulaManagerKeys;
import io.github.eggohito.simula.util.services.manager.SimulaManagers;

public final class SimulaClientManagers extends AbstractManagers implements SimulaManagers {

	public SimulaClientManagers() {
		super(builder -> builder
			.put(SimulaManagerKeys.ORIGIN, new ClientOriginManager())
			.put(SimulaManagerKeys.LAYER, new ClientLayerManager())
		);
	}

}
