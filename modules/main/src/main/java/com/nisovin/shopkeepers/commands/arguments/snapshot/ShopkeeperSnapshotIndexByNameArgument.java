package com.nisovin.shopkeepers.commands.arguments.snapshot;

import java.util.Collections;
import java.util.Locale;
import java.util.Objects;

import org.checkerframework.checker.initialization.qual.UnknownInitialization;
import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.api.shopkeeper.Shopkeeper;
import com.nisovin.shopkeepers.lang.Messages;

import de.blablubbabc.commons.commands.CommandInput;
import de.blablubbabc.commons.commands.argument.ArgumentParseException;
import de.blablubbabc.commons.commands.argument.CommandArgument;
import de.blablubbabc.commons.commands.argument.filter.ArgumentFilter;
import de.blablubbabc.commons.commands.arguments.ObjectByIdArgument;
import de.blablubbabc.commons.commands.arguments.ObjectIdArgument;
import de.blablubbabc.commons.commands.arguments.ObjectNameArgument;
import de.blablubbabc.commons.commands.context.CommandContext;
import de.blablubbabc.commons.commands.context.CommandContextView;
import de.blablubbabc.commons.text.Text;
import de.blablubbabc.commons.util.java.StringUtils;
import de.blablubbabc.commons.util.java.Unsafe;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Determines the index of a shopkeeper {@link Shopkeeper#getSnapshots() snapshot} by a given name
 * input.
 * <p>
 * The shopkeeper whose snapshots are considered is derived from the {@link CommandContext} using a
 * given command argument.
 */
public class ShopkeeperSnapshotIndexByNameArgument extends ObjectByIdArgument<String, Integer> {

	public static final int DEFAULT_MINIMUM_COMPLETION_INPUT = 0;

	private final CommandArgument<? extends Shopkeeper> shopkeeperArgument;

	public ShopkeeperSnapshotIndexByNameArgument(
			String name,
			CommandArgument<? extends Shopkeeper> shopkeeperArgument
	) {
		this(name, shopkeeperArgument, false, DEFAULT_MINIMUM_COMPLETION_INPUT);
	}

	public ShopkeeperSnapshotIndexByNameArgument(
			String name,
			CommandArgument<? extends Shopkeeper> shopkeeperArgument,
			boolean joinRemainingArgs,
			int minimumCompletionInput
	) {
		super(
				name,
				ArgumentFilter.acceptAny(),
				new IdArgumentArgs(minimumCompletionInput, joinRemainingArgs)
		);
		Validate.notNull(shopkeeperArgument, "shopkeeperArgument is null");
		this.shopkeeperArgument = shopkeeperArgument;
	}

	@Override
	protected ObjectIdArgument<String> createIdArgument(
			@UnknownInitialization ShopkeeperSnapshotIndexByNameArgument this,
			String name,
			IdArgumentArgs args
	) {
		return new ObjectNameArgument(
				name,
				args.joinRemainingArgs,
				ArgumentFilter.acceptAny(),
				args.minimumCompletionInput
		) {
			@Override
			protected Iterable<? extends String> getCompletionSuggestions(
					CommandInput input,
					CommandContextView context,
					String idPrefix
			) {
				return ShopkeeperSnapshotIndexByNameArgument.this.getCompletionSuggestions(
						input,
						context,
						minimumCompletionInput,
						idPrefix
				);
			}
		};
	}

	private @Nullable Shopkeeper getShopkeeperScope(
			CommandInput input,
			CommandContextView context
	) {
		Object shopkeeper = context.getOrNull(shopkeeperArgument.getName());
		if (shopkeeper instanceof Shopkeeper) return (Shopkeeper) shopkeeper;
		return null;
	}

	@Override
	protected Text getInvalidArgumentErrorMsgText() {
		return Messages.invalidSnapshotName;
	}

	@Override
	protected @Nullable Integer getObject(
			CommandInput input,
			CommandContextView context,
			String id
	) throws ArgumentParseException {
		assert id != null;
		if (id.isEmpty()) return null;
		Shopkeeper shopkeeper = this.getShopkeeperScope(input, context);
		if (shopkeeper == null) return null;
		int snapshotIndex = shopkeeper.getSnapshotIndex(id);
		return (snapshotIndex != -1) ? snapshotIndex : null;
	}

	@Override
	protected Iterable<? extends String> getCompletionSuggestions(
			CommandInput input,
			CommandContextView context,
			int minimumCompletionInput,
			String idPrefix
	) {
		// Only provide suggestions if there is a minimum length input:
		if (idPrefix.length() < minimumCompletionInput) {
			return Collections.emptyList();
		}

		Shopkeeper shopkeeper = this.getShopkeeperScope(input, context);
		if (shopkeeper == null) return Collections.emptyList();

		String normalizedNamePrefix = StringUtils.normalize(idPrefix);
		Iterable<String> suggestions = shopkeeper.getSnapshots().stream()
				.<@Nullable String>map(snapshot -> {
					String normalizedWithCase = StringUtils.normalizeKeepCase(snapshot.getName());
					String normalized = normalizedWithCase.toLowerCase(Locale.ROOT);
					if (normalized.startsWith(normalizedNamePrefix)) {
						return normalizedWithCase;
					} else {
						return null;
					}
				}).filter(Objects::nonNull)
				.map(Unsafe::assertNonNull)::iterator;
		return suggestions;
	}
}
