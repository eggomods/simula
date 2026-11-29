package io.github.eggohito.simula.predicate;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.simula.origin.entity.Origins;
import io.github.eggohito.simula.registry.predicate.SimulaLootItemConditionTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record OriginLootItemCondition(ResourceLocation origin, Optional<ResourceLocation> layer, LootContext.EntityTarget entity) implements LootItemCondition {

	public static final MapCodec<OriginLootItemCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		ResourceLocation.CODEC.fieldOf("origin").forGetter(OriginLootItemCondition::origin),
		ResourceLocation.CODEC.optionalFieldOf("layer").forGetter(OriginLootItemCondition::layer),
		LootContext.EntityTarget.CODEC.fieldOf("entity").forGetter(OriginLootItemCondition::entity)
	).apply(instance, OriginLootItemCondition::new));

	@Override
	public @NotNull LootItemConditionType getType() {
		return SimulaLootItemConditionTypes.ORIGIN;
	}

	@Override
	public boolean test(LootContext lootContext) {
		return Origins.hasOrigin(lootContext.getOptionalParameter(entity().getParam()), origin(), layer());
	}

}
