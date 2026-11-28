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
import io.github.eggohito.simula.origin.OriginHolder;
import io.github.eggohito.simula.origin.manager.OriginManager;
import io.github.eggohito.simula.util.ArgumentTypeUtil;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public record OriginArgument(Optional<String> layerArgumentName) implements ArgumentType<OriginHolder> {

	@Override
	public OriginHolder parse(StringReader reader) throws CommandSyntaxException {
		return OriginManager.getInstance().getForCommands(ResourceLocation.readNonEmpty(reader));
	}

	@Override
	public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {

		try {

			if (layerArgumentName().isPresent()) {
				return context.getArgument(layerArgumentName().orElseThrow(), LayerHolder.class).suggestIds(builder);
			}

			else {
				return OriginHolder.suggestIds(OriginManager.getInstance().values(), builder);
			}

		}

		catch (Exception ignored) {
			return Suggestions.empty();
		}

	}

	public static OriginArgument origin() {
		return new OriginArgument(Optional.empty());
	}

	public static OriginArgument fromLayer(@Nullable String name) {
		return new OriginArgument(Optional.ofNullable(name == null || name.isEmpty() ? null : name));
	}

	public static OriginHolder getOrigin(CommandContext<CommandSourceStack> context, String name) {
		return context.getArgument(name, OriginHolder.class);
	}

	public enum Info implements ArgumentTypeInfo<OriginArgument, Template> {

		INSTANCE;

		@Override
		public void serializeToNetwork(OriginArgument.Template template, FriendlyByteBuf buffer) {
			OriginArgument.Template.STREAM_CODEC.encode(buffer, template);
		}

		@Override
		public OriginArgument.@NotNull Template deserializeFromNetwork(FriendlyByteBuf buffer) {
			return OriginArgument.Template.STREAM_CODEC.decode(buffer);
		}

		@Override
		public void serializeToJson(OriginArgument.Template template, JsonObject properties) {
			ArgumentTypeUtil.encodeTemplate(OriginArgument.Template.CODEC, template, properties);
		}

		@Override
		public OriginArgument.@NotNull Template unpack(OriginArgument argument) {
			return new OriginArgument.Template(argument.layerArgumentName());
		}

	}

	public record Template(Optional<String> layerArgumentName) implements ArgumentTypeInfo.Template<OriginArgument> {

		public static final MapCodec<Template> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
			.group(Codec.STRING.optionalFieldOf("layer_argument_name").forGetter(Template::layerArgumentName))
			.apply(instance, Template::new)
		);

		public static final StreamCodec<FriendlyByteBuf, Template> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), Template::layerArgumentName,
			Template::new
		);

		@Override
		public @NotNull OriginArgument instantiate(CommandBuildContext context) {
			return new OriginArgument(this.layerArgumentName());
		}

		@Override
		public @NotNull ArgumentTypeInfo<OriginArgument, ?> type() {
			return Info.INSTANCE;
		}

	}

}
