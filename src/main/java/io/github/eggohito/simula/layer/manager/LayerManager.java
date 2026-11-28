package io.github.eggohito.simula.layer.manager;

import io.github.eggohito.kaya.manager.ContentManager;
import io.github.eggohito.kaya.resource.DependencyList;
import io.github.eggohito.simula.Simula;
import io.github.eggohito.simula.layer.LayerHolder;
import io.github.eggohito.simula.registry.manager.SimulaManagerKeys;
import io.github.eggohito.simula.util.services.SimulaServices;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

import java.util.Collections;
import java.util.List;

@ApiStatus.NonExtendable
public interface LayerManager extends ContentManager<ResourceLocation, LayerHolder> {

	ResourceLocation ID = Simula.id("manager/layer");

	DependencyList DEPENDENCIES = new DependencyList(ID);

	default List<LayerHolder> getAllEnabled() {

		List<LayerHolder> result = new ObjectArrayList<>();

		for (var layer : this.values()) {

			if (layer.value().properties().enabled()) {
				result.add(layer);
			}

		}

		Collections.sort(result);
		return result;

	}

	@ApiStatus.Internal
	void init();

	static LayerManager getInstance() {
		return SimulaServices.MANAGERS.get(SimulaManagerKeys.LAYER);
	}

}
