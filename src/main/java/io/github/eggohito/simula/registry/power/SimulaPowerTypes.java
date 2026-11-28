package io.github.eggohito.simula.registry.power;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.power.Power;
import io.github.eggohito.kaya.registry.KayaPowerTypes;
import io.github.eggohito.simula.Simula;
import io.github.eggohito.simula.power.CallbackOriginChosenPower;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.function.UnaryOperator;

public final class SimulaPowerTypes {

	public static final Power.Type<CallbackOriginChosenPower> CALLBACK_ORIGIN_CHOSEN = registerInternal(
		"callback/origin/chosen",
		CallbackOriginChosenPower.CODEC,
		CallbackOriginChosenPower.STREAM_CODEC,
		UnaryOperator.identity()
	);

	public static void registerAll() {

	}

	private static <P extends Power> Power.Type<P> registerInternal(String path, MapCodec<P> mapCodec, StreamCodec<RegistryFriendlyByteBuf, P> streamCodec, UnaryOperator<ContextValidator.Parameters.Builder> parametersBuilder) {
		return KayaPowerTypes.register(Simula.id(path), mapCodec, streamCodec, parametersBuilder);
	}

}
