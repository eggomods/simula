package io.github.eggohito.simula.integration;

import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.power.PowerHolder;
import io.github.eggohito.kaya.power.custom.ModifyPlayerSpawnPower;
import io.github.eggohito.kaya.power.custom.misc.PrioritizedPower;
import io.github.eggohito.kaya.power.entity.Powers;
import io.github.eggohito.simula.event.ChoseOriginEvents;
import io.github.eggohito.simula.origin.OriginHolder;
import io.github.eggohito.simula.power.CallbackOriginChosenPower;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.TeleportTransition;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class SimulaPowerIntegrations {

	public static void init() {

		ChoseOriginEvents.FULL.register(SimulaPowerIntegrations::teleportToModifiedSpawn);
		ChoseOriginEvents.FULL.register((entity, hadOriginsBefore) -> onOriginChosen(entity, null, hadOriginsBefore));

		ChoseOriginEvents.PARTIAL.register((entity, origin, hadOriginsBefore) -> teleportToModifiedSpawn(entity, hadOriginsBefore));
		ChoseOriginEvents.PARTIAL.register(SimulaPowerIntegrations::onOriginChosen);

	}

	private static void onOriginChosen(Entity owner, @Nullable OriginHolder origin, boolean hadOriginsBefore) {

		Powers powers = Powers.getOrCreate(owner);
		List<PowerHolder<?>> holders = origin != null
			? origin.value().powers().elements()
			: powers.getAll();

		for (var holder : holders) {

			if (powers.getNullableInstance(holder.id()) instanceof CallbackOriginChosenPower.Instance instance) {
				instance.onChosen(owner);
			}

		}

	}

	private static void teleportToModifiedSpawn(Entity owner, boolean hadOriginsBefore) {

		if (hadOriginsBefore || !(owner instanceof ServerPlayer serverPlayer)) {
			return;
		}

		MinecraftServer server = serverPlayer.server;

		for (var instance : new PrioritizedPower.InstanceCollection<>(serverPlayer, ModifyPlayerSpawnPower.Instance.class)) {

			Context context = instance.createHolderContext(serverPlayer);

			if (instance.isActive(context)) {

				instance
					.getOrFindRespawnLocation(serverPlayer)
					.thenAcceptAsync(teleportTransition -> actuallyTeleportTo(server, serverPlayer, teleportTransition), server);

				break;

			}

		}

	}

	private static void actuallyTeleportTo(MinecraftServer server, ServerPlayer player, TeleportTransition teleportTransition) {

		ServerLevel curLevel = player.serverLevel();
		ServerLevel newLevel = teleportTransition.newLevel();

		if (server.isLevelEnabled(newLevel) && (curLevel.dimension() == newLevel.dimension() || player.canTeleport(curLevel, newLevel))) {
			player.teleport(teleportTransition);
		}

	}

}
