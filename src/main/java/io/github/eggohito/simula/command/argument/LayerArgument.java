package io.github.eggohito.simula.command.argument;

import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.simula.layer.LayerHolder;
import io.github.eggohito.simula.layer.manager.LayerManager;
import io.github.eggohito.simula.util.ArgumentTypeUtil;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public record LayerArgument(boolean enabledOnly) implements ArgumentType<LayerHolder> {

	@Override
	public LayerHolder parse(StringReader reader) throws CommandSyntaxException {

		ResourceLocation id = ResourceLocation.readNonEmpty(reader);
		LayerHolder layer = LayerManager.getInstance().getForCommands(id);

		if (this.isEnabled(layer)) {
			return layer;
		}

		else {
			throw LayerManager.DISABLED_LAYER_ERROR.create(id);
		}

	}

	@Override
	public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {

		SharedSuggestionProvider.filterResources(
			LayerManager.getInstance().values(),
			builder.getRemaining().toLowerCase(Locale.ROOT),
			LayerHolder::id,
			layer -> {

				if (this.isEnabled(layer)) {
					builder.suggest(layer.id().toString(), layer.display().name());
				}

			}
		);

		return builder.buildFuture();

	}

	public static LayerArgument enabledLayer() {
		return new LayerArgument(true);
	}

	public static LayerArgument layer() {
		return new LayerArgument(false);
	}

	public static LayerHolder getLayer(CommandContext<CommandSourceStack> context, String name) {
		return context.getArgument(name, LayerHolder.class);
	}

	private boolean isEnabled(LayerHolder layer) {
		return !this.enabledOnly()
			|| layer.value().properties().enabled();
	}

	public enum Info implements ArgumentTypeInfo<LayerArgument, Template> {

		INSTANCE;

		@Override
		public void serializeToNetwork(LayerArgument.Template template, FriendlyByteBuf buffer) {
			LayerArgument.Template.STREAM_CODEC.encode(buffer, template);
		}

		@Override
		public LayerArgument.@NotNull Template deserializeFromNetwork(FriendlyByteBuf buffer) {
			return LayerArgument.Template.STREAM_CODEC.decode(buffer);
		}

		@Override
		public void serializeToJson(LayerArgument.Template template, JsonObject properties) {
			ArgumentTypeUtil.encodeTemplate(LayerArgument.Template.CODEC, template, properties);
		}

		@Override
		public LayerArgument.@NotNull Template unpack(LayerArgument argument) {
			return new LayerArgument.Template(argument.enabledOnly());
		}

	}

	public record Template(boolean enabledOnly) implements ArgumentTypeInfo.Template<LayerArgument> {

		public static final MapCodec<Template> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
			.group(Codec.BOOL.fieldOf("enabled_only").forGetter(Template::enabledOnly))
			.apply(instance, Template::new)
		);

		public static final StreamCodec<FriendlyByteBuf, Template> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.BOOL, Template::enabledOnly,
			Template::new
		);

		@Override
		public @NotNull LayerArgument instantiate(CommandBuildContext context) {
			return new LayerArgument(enabledOnly());
		}

		@Override
		public @NotNull ArgumentTypeInfo<LayerArgument, ?> type() {
			return Info.INSTANCE;
		}

	}

}
