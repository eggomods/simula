package io.github.eggohito.simula.origin.manager;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.eggohito.kaya.manager.ContentAndTagManager;
import io.github.eggohito.kaya.resource.DependencyList;
import io.github.eggohito.simula.Simula;
import io.github.eggohito.simula.origin.OriginHolder;
import io.github.eggohito.simula.registry.manager.SimulaManagerKeys;
import io.github.eggohito.simula.util.services.SimulaServices;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

@ApiStatus.NonExtendable
public interface OriginManager extends ContentAndTagManager<ResourceLocation, OriginHolder> {

	DynamicCommandExceptionType UNREGISTERED_ORIGIN_ERROR = new DynamicCommandExceptionType(o -> Component.translatableEscape("arguments.simula.origin.unregistered", o));

	ResourceLocation ID = Simula.id("manager/origin");

	DependencyList DEPENDENCIES = new DependencyList(ID);

	OriginHolder getForCommands(ResourceLocation key) throws CommandSyntaxException;

	@ApiStatus.Internal
	void init();

	static OriginManager getInstance() {
		return SimulaServices.MANAGERS.getOrThrow(SimulaManagerKeys.ORIGIN);
	}

	static CompletableFuture<Suggestions> fillSuggestions(Iterable<OriginHolder> origins, SuggestionsBuilder builder, Predicate<OriginHolder> filter) {

		String input = builder.getRemaining().toLowerCase(Locale.ROOT);
		SharedSuggestionProvider.filterResources(
			origins,
			input,
			OriginHolder::id,
			origin -> {

				if (filter.test(origin)) {
					builder.suggest(origin.id().toString(), origin.display().name());
				}

			}
		);

		return builder.buildFuture();

	}

	static CompletableFuture<Suggestions> fillSuggestions(Iterable<OriginHolder> origins, SuggestionsBuilder builder) {
		return fillSuggestions(origins, builder, Predicate.not(OriginHolder::special));
	}

	static CompletableFuture<Suggestions> fillSuggestions(SuggestionsBuilder builder) {
		return fillSuggestions(getInstance().values(), builder);
	}

}
