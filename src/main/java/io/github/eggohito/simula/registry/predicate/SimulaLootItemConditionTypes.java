package io.github.eggohito.simula.registry.predicate;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.simula.Simula;
import io.github.eggohito.simula.predicate.OriginLootItemCondition;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public final class SimulaLootItemConditionTypes {

	public static final LootItemConditionType ORIGIN = registerInternal("origin", OriginLootItemCondition.CODEC);

	public static void registerAll() {

	}

	private static <C extends LootItemCondition> LootItemConditionType registerInternal(String path, MapCodec<C> codec) {
		return Registry.register(BuiltInRegistries.LOOT_CONDITION_TYPE, Simula.id(path), new LootItemConditionType(codec));
	}

}
