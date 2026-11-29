package io.github.eggohito.simula.origin.entity;

import com.mojang.serialization.DataResult;
import io.github.eggohito.simula.Simula;
import io.github.eggohito.simula.layer.LayerHolder;
import io.github.eggohito.simula.layer.manager.LayerManager;
import io.github.eggohito.simula.origin.OriginHolder;
import io.github.eggohito.simula.origin.entity.impl.OriginsImpl;
import io.github.eggohito.simula.origin.manager.OriginManager;
import io.github.eggohito.simula.registry.attachment.SimulaEntityAttachments;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

@SuppressWarnings("UnstableApiUsage")
public interface Origins {

	ResourceLocation ID = Simula.id("origins");


	List<LayerHolder> getLayers();

	OriginHolder getOrigin(LayerHolder layer);


	boolean allLayersHaveOrigins();

	boolean hadOriginsBefore();

	boolean hasOrigin(LayerHolder layer);

	boolean hasOrigin(OriginHolder origin);


	static Optional<Origins> getOptional(Entity entity) {
		return Optional.ofNullable(entity)
			.filter(_entity -> _entity.hasAttached(SimulaEntityAttachments.ORIGINS))
			.map(_entity -> new OriginsImpl(_entity, _entity.getAttachedOrThrow(SimulaEntityAttachments.ORIGINS)));
	}

	@Nullable
	static Origins getNullable(Entity entity) {
		return getOptional(entity).orElse(null);
	}

	static Origins getOrThrow(Entity entity) {
		return getOptional(entity).orElseThrow(() -> new IllegalArgumentException("Entity " + (entity == null ? "???" : entity.getName().getString()) + " didn't have any origins"));
	}


	static OriginHolder getOrigin(Entity entity, LayerHolder layer) {
		return getOptional(entity)
			.map(origins -> origins.getOrigin(layer))
			.orElse(OriginHolder.EMPTY);
	}

	static boolean hasOrigin(Entity entity, OriginHolder origin) {
		return getOptional(entity)
			.map(origins -> origins.hasOrigin(origin))
			.orElse(false);
	}

	static boolean hasOrigin(Entity entity, ResourceLocation originId, Optional<ResourceLocation> layerId) {

		OriginHolder origin = OriginManager.getInstance().getAsResult(originId)
			.result()
			.orElse(null);

		if (origin == null) {
			return false;
		}

		LayerHolder layer = layerId.map(LayerManager.getInstance()::getAsResult)
			.flatMap(DataResult::result)
			.orElse(null);

		return layer == null
			? hasOrigin(entity, origin)
			: getOrigin(entity, layer).equals(origin);

	}

}
