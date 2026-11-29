package io.github.eggohito.simula.condition;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.condition.Condition;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.provider.custom.entity.EntityProvider;
import io.github.eggohito.simula.layer.manager.LayerManager;
import io.github.eggohito.simula.origin.entity.Origins;
import io.github.eggohito.simula.origin.manager.OriginManager;
import io.github.eggohito.simula.registry.condition.SimulaConditionTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

public record EntityHasOriginCondition(ResourceLocation origin, Optional<ResourceLocation> layer, EntityProvider entity) implements Condition {

	public static final MapCodec<EntityHasOriginCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		ResourceLocation.CODEC.fieldOf("origin").forGetter(EntityHasOriginCondition::origin),
		ResourceLocation.CODEC.optionalFieldOf("layer").forGetter(EntityHasOriginCondition::layer),
		EntityProvider.CODEC.fieldOf("entity").forGetter(EntityHasOriginCondition::entity)
	).apply(instance, EntityHasOriginCondition::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, EntityHasOriginCondition> STREAM_CODEC = StreamCodec.composite(
		ResourceLocation.STREAM_CODEC, EntityHasOriginCondition::origin,
		ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), EntityHasOriginCondition::layer,
		EntityProvider.STREAM_CODEC, EntityHasOriginCondition::entity,
		EntityHasOriginCondition::new
	);

	@Override
	public Type<?> getType() {
		return SimulaConditionTypes.ENTITY_HAS_ORIGIN;
	}

	@Override
	public boolean test(Context context) {
		return entity().getValue(context.forChild(".entity"))
			.map(entity -> Origins.hasOrigin(entity, origin(), layer()))
			.orElse(false);
	}

	@Override
	public void validate(ContextValidator validator) {
		Condition.super.validate(validator);
		entity().validate(validator.forChild(".entity"));
		OriginManager.getInstance().getAsResult(origin()).resultOrPartial(validator.forChild(".origin")::reportProblem);
		layer().ifPresent(layer -> LayerManager.getInstance().getAsResult(layer).resultOrPartial(validator.forChild(".layer")::reportProblem));
	}

}
