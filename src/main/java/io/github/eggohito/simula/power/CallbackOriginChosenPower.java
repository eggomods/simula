package io.github.eggohito.simula.power;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.action.Action;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.power.Power;
import io.github.eggohito.kaya.power.custom.misc.CallbackPower;
import io.github.eggohito.simula.registry.power.SimulaPowerTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public record CallbackOriginChosenPower(Action action, Properties properties) implements CallbackPower {

	public static final MapCodec<CallbackOriginChosenPower> CODEC = CallbackPower.codec(CallbackOriginChosenPower::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, CallbackOriginChosenPower> STREAM_CODEC = CallbackPower.streamCodec(CallbackOriginChosenPower::new);

	@Override
	public Type<?> getType() {
		return SimulaPowerTypes.CALLBACK_ORIGIN_CHOSEN;
	}

	@Override
	public Power.Instance<?> createInstance() {
		return new Instance(this);
	}

	public static final class Instance extends Power.Instance<CallbackOriginChosenPower> {

		Instance(@NotNull CallbackOriginChosenPower power) {
			super(power);
		}

		public void onChosen(Entity holder) {

			Context context = this.createHolderContext(holder);

			if (this.isActive(context)) {
				power.action().execute(context.forChild(".action"));
			}

		}

	}

}
