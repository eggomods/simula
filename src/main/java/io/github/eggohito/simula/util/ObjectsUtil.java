package io.github.eggohito.simula.util;

import java.util.function.Supplier;

//  TODO: move to kaya
public final class ObjectsUtil {

	public static <A, T extends Throwable> A nonNullOrThrow(A object, Supplier<T> errorSupplier) throws T {

		if (object != null) {
			return object;
		}

		else {
			throw errorSupplier.get();
		}

	}

}
