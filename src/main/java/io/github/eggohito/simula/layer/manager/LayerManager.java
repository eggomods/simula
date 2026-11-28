package io.github.eggohito.simula.layer.manager;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import io.github.eggohito.kaya.manager.ContentManager;
import io.github.eggohito.kaya.resource.DependencyList;
import io.github.eggohito.simula.Simula;
import io.github.eggohito.simula.layer.LayerHolder;
import io.github.eggohito.simula.registry.manager.SimulaManagerKeys;
import io.github.eggohito.simula.util.services.SimulaServices;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

import java.util.Collections;
import java.util.List;

@ApiStatus.NonExtendable
public interface LayerManager extends ContentManager<ResourceLocation, LayerHolder> {

	DynamicCommandExceptionType DISABLED_LAYER_ERROR = new DynamicCommandExceptionType(o -> Component.translatableEscape("arguments.simula.layer.disabled", o));

	DynamicCommandExceptionType UNREGISTERED_LAYER_ERROR = new DynamicCommandExceptionType(o -> Component.translatableEscape("arguments.simula.layer.unregistered", o));

	ResourceLocation ID = Simula.id("manager/layer");

	DependencyList DEPENDENCIES = new DependencyList(ID);

	LayerHolder getForCommands(ResourceLocation key) throws CommandSyntaxException;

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
