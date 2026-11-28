package io.github.eggohito.simula.network;

import io.github.eggohito.kaya.network.HandshakeTask;
import io.github.eggohito.simula.Simula;

public final class SimulaServerboundPacketListener {

	public static void init() {
		HandshakeTask.enableFor(Simula.MOD_NAMESPACE);
	}

}
