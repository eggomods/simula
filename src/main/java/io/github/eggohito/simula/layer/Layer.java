package io.github.eggohito.simula.layer;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidatable;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.util.*;
import io.github.eggohito.kaya.util.tag.TagLike;
import io.github.eggohito.simula.Simula;
import io.github.eggohito.simula.origin.OriginHolder;
import io.github.eggohito.simula.origin.manager.OriginManager;
import io.github.eggohito.simula.registry.tag.SimulaTagLikes;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.Util;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

public record Layer(List<LayerEntry> origins, TagLike<OriginHolder> randomBlacklist, Optional<ResourceLocation> defaultOrigin, Properties properties) implements Comparable<Layer>, ContextValidatable {

	public static final MapCodec<Layer> MAP_CODEC = Template.MAP_CODEC.xmap(
		Template::toLayer,
		Layer::toTemplate
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, Layer> STREAM_CODEC = StreamCodec.composite(
		LayerEntry.STREAM_CODEC.apply(ByteBufCodecs.list()), Layer::origins,
		SimulaTagLikes.ORIGIN.streamCodec(), Layer::randomBlacklist,
		ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), Layer::defaultOrigin,
		Properties.STREAM_CODEC, Layer::properties,
		Layer::new
	);

	@Override
	public int compareTo(@NotNull Layer that) {
		return Integer.compare(this.properties().order(), that.properties().order());
	}

	@Override
	public void validate(ContextValidator validator) {
		toTemplate().validate(validator);
	}

	public Multimap<Context, OriginHolder> getOriginsAsMap(Context context) {

		Multimap<Context, OriginHolder> result = LinkedHashMultimap.create();
		MiscUtil.iterateList(
			origins(),
			(index, entry) -> {

				Context entryContext = context.forChild(".origins[" + index + "]");
				List<OriginHolder> values = entry.getOrigins(entryContext);

				result.putAll(entryContext, values);

			}
		);

		return result;

	}

	public List<OriginHolder> getOrigins(Context context) {

		List<OriginHolder> result = new ObjectArrayList<>();
		this.getOriginsAsMap(context).forEach((entryContext, origin) -> result.add(origin));

		result.sort(OriginHolder::compareTo);
		return result;

	}

	public List<OriginHolder> getOrigins() {

		List<OriginHolder> result = new ObjectArrayList<>();
		this.origins().forEach(entry -> result.addAll(entry.getOrigins()));

		result.sort(OriginHolder::compareTo);
		return result;

	}

	public Template toTemplate() {
		return new Template(
			new LayerEntry.File(origins()),
			new TagLike.File.Inline<>(randomBlacklist()),
			defaultOrigin(),
			properties()
		);
	}

	public boolean allowsRandom() {
		return this.properties().randomOption() != RandomOption.NONE;
	}

	public record Properties(Display display, RandomOption randomOption, boolean autoChoose, boolean enabled, boolean hidden, int order) {

		public static final MapCodec<Properties> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Display.CODEC.optionalFieldOf("display", Display.EMPTY).forGetter(Properties::display),
			RandomOption.CODEC.optionalFieldOf("random_option", RandomOption.EXCLUDE_HIDDEN).forGetter(Properties::randomOption),
			Codec.BOOL.optionalFieldOf("auto_choose", false).forGetter(Properties::autoChoose),
			Codec.BOOL.optionalFieldOf("enabled", true).forGetter(Properties::enabled),
			Codec.BOOL.optionalFieldOf("hidden", false).forGetter(Properties::hidden),
			Codec.INT.optionalFieldOf("order", 0).forGetter(Properties::order)
		).apply(instance, Properties::new));

		public static final StreamCodec<RegistryFriendlyByteBuf, Properties> STREAM_CODEC = StreamCodec.composite(
			Display.STREAM_CODEC, Properties::display,
			RandomOption.STREAM_CODEC, Properties::randomOption,
			ByteBufCodecs.BOOL, Properties::autoChoose,
			ByteBufCodecs.BOOL, Properties::enabled,
			ByteBufCodecs.BOOL, Properties::hidden,
			ByteBufCodecs.INT, Properties::order,
			Properties::new
		);

	}

	//  TODO: add fields for customizing GUI titles/textures
	public record Display(Component name, Component description) {

		public static final Display EMPTY = new Display(Component.empty(), Component.empty());

		public static final Codec<Display> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			ComponentSerialization.CODEC.optionalFieldOf("name", Component.empty()).forGetter(Display::name),
			ComponentSerialization.CODEC.optionalFieldOf("description", Component.empty()).forGetter(Display::description)
		).apply(instance, Display::new));

		public static final StreamCodec<RegistryFriendlyByteBuf, Display> STREAM_CODEC = StreamCodec.composite(
			ComponentSerialization.STREAM_CODEC, Display::name,
			ComponentSerialization.STREAM_CODEC, Display::description,
			Display::new
		);

		public Display withId(ResourceLocation id) {

			String translationKey = Util.makeDescriptionId("layer", id);

			var name = ComponentUtil.translatable(translationKey + ".name", name());
			var description = ComponentUtil.translatable(translationKey + ".description", description());

			return new Display(name, description);

		}

	}

	public enum RandomOption implements TriPredicate<Context, Layer, OriginHolder> {

		NONE {

			@Override
			public boolean test(Context context, Layer layer, OriginHolder origin) {
				return false;
			}

		},

		EXCLUDE_HIDDEN {

			@Override
			public boolean test(Context context, Layer layer, OriginHolder origin) {
				return !origin.value().hidden(context);
			}

		},

		INCLUDE_ALLOWED {

			@Override
			public boolean test(Context context, Layer layer, OriginHolder origin) {
				return !layer.randomBlacklist().contains(origin);
			}

		};

		public static final Codec<RandomOption> CODEC = CodecUtil.enumType(RandomOption.class);
		public static final StreamCodec<ByteBuf, RandomOption> STREAM_CODEC = StreamCodecUtil.enumType(RandomOption.class);

	}

	public record Template(LayerEntry.File origins, TagLike.File<OriginHolder> randomBlacklist, Optional<ResourceLocation> defaultOrigin, Properties properties) implements ContextValidatable {

		public static final MapCodec<Template> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			LayerEntry.File.INLINE_CODEC.fieldOf("origins").forGetter(Template::origins),
			SimulaTagLikes.ORIGIN.fileCodec().optionalFieldOf("random_blacklist", TagLike.File.empty()).forGetter(Template::randomBlacklist),
			ResourceLocation.CODEC.optionalFieldOf("default_origin").forGetter(Template::defaultOrigin),
			Properties.MAP_CODEC.forGetter(Template::properties)
		).apply(instance, Template::new));

		@Override
		public void validate(ContextValidator validator) {
			origins().validate(validator.forChild(".origins"));
			randomBlacklist().validate(validator.forChild(".random_blacklist"));
			defaultOrigin()
				.map(id -> OriginManager.getInstance().getAsResult(id))
				.ifPresent(result -> result.resultOrPartial(validator.forChild(".default_origin")::reportProblem));
		}

		public Layer toLayer() {
			return new Layer(
				origins().entries(),
				randomBlacklist().values(),
				defaultOrigin(),
				properties()
			);
		}

	}

	public record File(ResourceLocation id, String source, Template template) implements ContextValidatable {

		@Override
		public void validate(ContextValidator validator) {
			template().validate(validator);
		}

		public File merge(File that) {

			if (!this.id().equals(that.id())) {
				throw new IllegalStateException("Cannot merge layer files \"%s\" and \"%s\", as they have different IDs".formatted(this.id(), that.id()));
			}

			List<String> replacedFields = new ObjectArrayList<>();

			LayerEntry.File origins = this.template().origins().merge(that.template().origins());
			TagLike.File<OriginHolder> randomBlacklist = SimulaTagLikes.ORIGIN.merge(this.template().randomBlacklist(), that.template().randomBlacklist());

			if (origins.replace()) {
				replacedFields.add("origins");
			}

			if (randomBlacklist.replace()) {
				replacedFields.add("random_blacklist");
			}

			if (!replacedFields.isEmpty()) {
				Simula.LOGGER.warn(
					"The data of the {} {} of layer \"{}\" from data pack [{}] has been replaced with data from data pack [{}]!",
					MiscUtil.allKeys(replacedFields),
					replacedFields.size() > 1 ? "fields" : "field",
					this.id(),
					this.source(),
					that.source()
				);
			}

			return new File(
				that.id(),
				that.source(),
				new Template(
					origins,
					randomBlacklist,
					that.template().defaultOrigin(),
					that.template().properties()
				)
			);

		}

		public Layer toLayer() {
			return template().toLayer();
		}

	}

}
