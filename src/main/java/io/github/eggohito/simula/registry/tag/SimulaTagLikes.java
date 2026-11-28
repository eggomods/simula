package io.github.eggohito.simula.registry.tag;

import io.github.eggohito.kaya.util.tag.TagLike;
import io.github.eggohito.simula.origin.OriginHolder;
import io.github.eggohito.simula.origin.manager.OriginManager;

public final class SimulaTagLikes {

	public static final TagLike.Source<OriginHolder> ORIGIN = TagLike.Source.fromManager(OriginManager::getInstance);

}
