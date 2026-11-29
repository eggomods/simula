package io.github.eggohito.simula;

import io.github.eggohito.simula.command.OriginCommand;
import io.github.eggohito.simula.integration.SimulaPowerIntegrations;
import io.github.eggohito.simula.layer.manager.LayerManager;
import io.github.eggohito.simula.network.SimulaServerboundPacketListener;
import io.github.eggohito.simula.network.packet.SimulaPackets;
import io.github.eggohito.simula.origin.manager.OriginManager;
import io.github.eggohito.simula.registry.attachment.SimulaEntityAttachments;
import io.github.eggohito.simula.registry.command.SimulaArgumentTypes;
import io.github.eggohito.simula.registry.condition.SimulaConditionTypes;
import io.github.eggohito.simula.registry.power.SimulaPowerTypes;
import io.github.eggohito.simula.registry.predicate.SimulaLootItemConditionTypes;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Simula implements ModInitializer {

	public static final String MOD_NAMESPACE = "simula";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAMESPACE);

	@Override
	public void onInitialize() {

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {

			var rootNode = dispatcher.getRoot();
			var baseNode = Commands.literal(MOD_NAMESPACE).build();

			OriginCommand.register(rootNode);
			OriginCommand.register(baseNode);

			rootNode.addChild(baseNode);

		});

		SimulaPackets.registerAll();
		SimulaServerboundPacketListener.init();

		SimulaArgumentTypes.registerAll();
		SimulaEntityAttachments.registerAll();

		SimulaConditionTypes.registerAll();
		SimulaPowerTypes.registerAll();
		SimulaLootItemConditionTypes.registerAll();

		OriginManager.getInstance().init();
		LayerManager.getInstance().init();

		SimulaPowerIntegrations.init();

	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_NAMESPACE, path);
	}

}
