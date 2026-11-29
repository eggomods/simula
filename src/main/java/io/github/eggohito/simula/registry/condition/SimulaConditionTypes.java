package io.github.eggohito.simula.registry.condition;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.condition.Condition;
import io.github.eggohito.kaya.registry.KayaConditionTypes;
import io.github.eggohito.simula.Simula;
import io.github.eggohito.simula.condition.EntityHasOriginCondition;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public final class SimulaConditionTypes {

	public static final Condition.Type<EntityHasOriginCondition> ENTITY_HAS_ORIGIN = registerInternal("entity_has_origin", EntityHasOriginCondition.CODEC, EntityHasOriginCondition.STREAM_CODEC);

	public static void registerAll() {

	}

	private static <C extends Condition> Condition.Type<C> registerInternal(String path, MapCodec<C> mapCodec, StreamCodec<RegistryFriendlyByteBuf, C> streamCodec) {
		return KayaConditionTypes.register(Simula.id(path), mapCodec, streamCodec);
	}

}
