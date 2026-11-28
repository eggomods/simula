package io.github.eggohito.simula.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.tree.CommandNode;
import io.github.eggohito.kaya.util.MiscUtil;
import io.github.eggohito.simula.command.argument.LayerArgument;
import io.github.eggohito.simula.command.argument.OriginArgument;
import io.github.eggohito.simula.layer.LayerHolder;
import io.github.eggohito.simula.layer.manager.LayerManager;
import io.github.eggohito.simula.origin.OriginHolder;
import io.github.eggohito.simula.origin.entity.MutableOrigins;
import io.github.eggohito.simula.origin.entity.Origins;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

import java.util.List;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public final class OriginCommand {

	private static final Dynamic2CommandExceptionType ORIGIN_NOT_REGISTERED_TO_LAYER = new Dynamic2CommandExceptionType(
		(a, b) -> Component.translatableEscape("commands.simula.origin.not_registered_to_layer", a, b)
	);

	private static final DynamicCommandExceptionType ORIGIN_NOT_ALLOWED = new DynamicCommandExceptionType(
		o -> Component.translatableEscape("commands.simula.origin.set.fail.origin_not_allowed", o)
	);

	public static void register(CommandNode<CommandSourceStack> rootNode) {

		var baseNode = literal("origin")
			.requires(source -> source.hasPermission(2))
			.build();

		baseNode.addChild(SetArgument.node());
		baseNode.addChild(RandomArgument.node());

		rootNode.addChild(baseNode);

	}

	private static final class SetArgument {

		private static CommandNode<CommandSourceStack> node() {

			var node = literal("set")
				.then(argument("targets", EntityArgument.entities())
					.then(argument("layer", LayerArgument.enabledLayer())
						.then(literal("empty")
							.executes(SetArgument::executeWithEmpty))
						.then(argument("origin", OriginArgument.fromLayer("layer"))
							.executes(SetArgument::executeWithOrigin))));

			return node.build();

		}

		private static int executeWithEmpty(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException {
			return execute(commandContext, true);
		}

		public static int executeWithOrigin(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException {
			return execute(commandContext, false);
		}

		private static int execute(CommandContext<CommandSourceStack> commandContext, boolean empty) throws CommandSyntaxException {

			LayerHolder layer = LayerArgument.getLayer(commandContext, "layer");
			OriginHolder origin = empty ? OriginHolder.EMPTY : OriginArgument.getOrigin(commandContext, "origin");

			if (origin.special() && origin != OriginHolder.EMPTY) {
				throw ORIGIN_NOT_ALLOWED.create(origin.display().name());
			}

			if (origin != OriginHolder.EMPTY && !layer.getOrigins().contains(origin)) {
				throw ORIGIN_NOT_REGISTERED_TO_LAYER.create(origin.display().name(), layer.display().name());
			}

			List<Entity> targets = new ObjectArrayList<>(EntityArgument.getEntities(commandContext, "targets"));
			List<Entity> processedTargets = new ObjectArrayList<>();

			for (var target : targets) {

				try (MutableOrigins mutable = MutableOrigins.create(target)) {

					boolean hadOriginsBefore = mutable.hadOriginsBefore();
					boolean changed = mutable.setOrigin(layer, origin);

					if (changed) {
						mutable.onPartiallyChosen(origin, hadOriginsBefore);
						processedTargets.add(target);
					}

				}

			}

			if (processedTargets.isEmpty()) {

				if (targets.size() == 1) {
					throw MiscUtil.createCommandException(Component.translatableEscape("commands.simula.origin.set.fail.single", targets.getFirst().getName(), layer.display().name(), origin.display().name()));
				}

				else {
					throw MiscUtil.createCommandException(Component.translatableEscape("commands.simula.origin.set.fail.multiple", targets.size(), layer.display().name(), origin.display().name()));
				}

			}

			else {

				if (processedTargets.size() == 1) {
					commandContext.getSource().sendSuccess(() -> Component.translatableEscape("commands.simula.origin.set.success.single", processedTargets.getFirst().getName(), layer.display().name(), origin.display().name()), true);
				}

				else {
					commandContext.getSource().sendSuccess(() -> Component.translatableEscape("commands.simula.origin.set.success.multiple", processedTargets.size(), layer.display().name(), origin.display().name()), true);
				}

			}

			return processedTargets.size();

		}

	}

	private static final class RandomArgument {

		private static CommandNode<CommandSourceStack> node() {

			var node = literal("random")
				.executes(context -> randomizeAll(context, true))
				.then(argument("targets", EntityArgument.players())
					.executes(context -> randomizeAll(context, false))
					.then(argument("layer", LayerArgument.enabledLayer())
						.executes(RandomArgument::randomizeSpecific)));

			return node.build();

		}

		private static int randomizeAll(CommandContext<CommandSourceStack> commandContext, boolean self) throws CommandSyntaxException {

			CommandSourceStack source = commandContext.getSource();

			List<Entity> targets = self ? ObjectArrayList.of(source.getEntityOrException()) : new ObjectArrayList<>(EntityArgument.getEntities(commandContext, "targets"));
			Object2IntMap<Entity> processedTargets = new Object2IntOpenHashMap<>();

			for (var target : targets) {

				try (MutableOrigins mutable = MutableOrigins.create(target)) {

					int processedLayers = 0;

					for (var layer : LayerManager.getInstance().values()) {

						if (mutable.setOriginRandomly(layer)) {
							processedLayers++;
						}

					}

					if (processedLayers != 0) {
						processedTargets.put(target, processedLayers);
					}

				}

			}

			int total = processedTargets.values()
				.intStream()
				.sum();

			if (processedTargets.isEmpty()) {

				if (targets.size() == 1) {
					throw MiscUtil.createCommandException(Component.translatableEscape("commands.simula.origin.random.fail.single", targets.getFirst().getName(), LayerManager.getInstance().size()));
				}

				else {
					throw MiscUtil.createCommandException(Component.translatableEscape("commands.simula.origin.random.fail.multiple", targets.size(), LayerManager.getInstance().size()));
				}

			}

			else {

				if (processedTargets.size() == 1) {

					var first = processedTargets.object2IntEntrySet()
						.iterator()
						.next();

					source.sendSuccess(() -> Component.translatableEscape("commands.simula.origin.random.success.single", first.getKey().getName(), first.getIntValue()), true);

				}

				else {
					source.sendSuccess(() -> Component.translatableEscape("commands.simula.origin.random.success.multiple", processedTargets.size(), total), true);
				}

			}

			return total;

		}

		private static int randomizeSpecific(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException {

			CommandSourceStack source = commandContext.getSource();
			LayerHolder layer = LayerArgument.getLayer(commandContext, "layer");

			List<Entity> targets = new ObjectArrayList<>(EntityArgument.getEntities(commandContext, "targets"));
			List<Entity> processedTargets = new ObjectArrayList<>();

			for (var target : targets) {

				try (MutableOrigins mutable = MutableOrigins.create(target)) {

					if (mutable.setOriginRandomly(layer)) {
						processedTargets.add(target);
					}

				}

			}

			if (processedTargets.isEmpty()) {

				if (targets.size() == 1) {
					throw MiscUtil.createCommandException(Component.translatableEscape("commands.simula.origin.random.layer.fail.single", targets.getFirst().getName(), layer.display().name()));
				}

				else {
					throw MiscUtil.createCommandException(Component.translatableEscape("commands.simula.origin.random.layer.fail.multiple", targets.size(), layer.display().name()));
				}

			}

			else {

				if (processedTargets.size() == 1) {
					Entity first = processedTargets.getFirst();
					source.sendSuccess(() -> Component.translatableEscape("commands.simula.origin.random.layer.success.single", Origins.getOrThrow(first).getOrigin(layer).display().name(), first.getName(), layer.display().name()), true);
				}

				else {
					source.sendSuccess(() -> Component.translatableEscape("commands.simula.origin.random.success.multiple", processedTargets.size(), layer.display().name()), true);
				}

			}

			return processedTargets.size();

		}

	}

}
