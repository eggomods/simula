package io.github.eggohito.simula.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;

//  TODO: move to kaya
public final class ArgumentTypeUtil {

	public static <T extends ArgumentTypeInfo.Template<?>> void encodeTemplate(MapCodec<T> codec, T template, JsonObject properties) {
		DynamicOps<JsonElement> ops = JsonOps.INSTANCE;
		codec.encode(template, ops, ops.mapBuilder()).build(ops.empty())
			.resultOrPartial()
			.map(JsonElement::getAsJsonObject)
			.map(JsonObject::asMap)
			.ifPresent(map -> map.forEach(properties::add));
	}

}
