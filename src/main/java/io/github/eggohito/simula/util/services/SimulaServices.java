package io.github.eggohito.simula.util.services;

import io.github.eggohito.kaya.util.services.ServiceHelper;
import io.github.eggohito.simula.util.services.manager.SimulaManagers;
import io.github.eggohito.simula.util.services.manager.SimulaServerManagers;

public final class SimulaServices {

	public static final SimulaManagers MANAGERS  = ServiceHelper.loadOptionally(SimulaManagers.class).orElseGet(SimulaServerManagers::new);

}
