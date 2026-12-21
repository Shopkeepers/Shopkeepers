package com.nisovin.shopkeepers.commands.arguments.snapshot;

import java.util.Arrays;
import java.util.List;

import com.nisovin.shopkeepers.api.shopkeeper.Shopkeeper;

import de.blablubbabc.commons.commands.CommandInput;
import de.blablubbabc.commons.commands.argument.ArgumentParseException;
import de.blablubbabc.commons.commands.argument.ArgumentsReader;
import de.blablubbabc.commons.commands.argument.CommandArgument;
import de.blablubbabc.commons.commands.arguments.TypedFirstOfArgument;
import de.blablubbabc.commons.commands.context.CommandContextView;

public class ShopkeeperSnapshotIndexArgument extends CommandArgument<Integer> {

	private final ShopkeeperSnapshotIndexByIdArgument snapshotIdArgument;
	private final ShopkeeperSnapshotIndexByNameArgument snapshotNameArgument;
	private final TypedFirstOfArgument<Integer> firstOfArgument;
	private final boolean inflateFormat;

	public ShopkeeperSnapshotIndexArgument(
			String name,
			CommandArgument<? extends Shopkeeper> shopkeeperArgument
	) {
		this(name, shopkeeperArgument, false);
	}

	public ShopkeeperSnapshotIndexArgument(
			String name,
			CommandArgument<? extends Shopkeeper> shopkeeperArgument,
			boolean joinRemainingArgs
	) {
		this(name, shopkeeperArgument, joinRemainingArgs, false);
	}

	public ShopkeeperSnapshotIndexArgument(
			String name,
			CommandArgument<? extends Shopkeeper> shopkeeperArgument,
			boolean joinRemainingArgs,
			boolean inflateFormat
	) {
		this(
				name,
				shopkeeperArgument,
				joinRemainingArgs,
				inflateFormat,
				ShopkeeperSnapshotIndexByIdArgument.DEFAULT_MINIMUM_COMPLETION_INPUT,
				ShopkeeperSnapshotIndexByNameArgument.DEFAULT_MINIMUM_COMPLETION_INPUT
		);
	}

	public ShopkeeperSnapshotIndexArgument(
			String name,
			CommandArgument<? extends Shopkeeper> shopkeeperArgument,
			boolean joinRemainingArgs,
			boolean inflateFormat,
			int minimumIdCompletionInput,
			int minimalNameCompletionInput
	) {
		super(name);
		this.inflateFormat = inflateFormat;
		this.snapshotIdArgument = new ShopkeeperSnapshotIndexByIdArgument(
				name + "-id",
				shopkeeperArgument,
				minimumIdCompletionInput
		);
		this.snapshotNameArgument = new ShopkeeperSnapshotIndexByNameArgument(
				name + "-name",
				shopkeeperArgument,
				joinRemainingArgs,
				minimalNameCompletionInput
		);
		this.firstOfArgument = new TypedFirstOfArgument<>(
				name + ":firstOf",
				Arrays.asList(snapshotIdArgument, snapshotNameArgument),
				true,
				false
		);
		firstOfArgument.setParent(this);
	}

	@Override
	public String getReducedFormat() {
		if (inflateFormat) {
			return firstOfArgument.getReducedFormat();
		} else {
			return super.getReducedFormat();
		}
	}

	@Override
	public Integer parseValue(
			CommandInput input,
			CommandContextView context,
			ArgumentsReader argsReader
	) throws ArgumentParseException {
		return firstOfArgument.parseValue(input, context, argsReader);
	}

	@Override
	protected void setMaxSuggestions(int maxSuggestions) {
		super.setMaxSuggestions(maxSuggestions);
		// Applied to the internal arguments:
		snapshotIdArgument.withMaxSuggestions(maxSuggestions);
		snapshotNameArgument.withMaxSuggestions(maxSuggestions);
	}

	@Override
	public List<? extends String> complete(
			CommandInput input,
			CommandContextView context,
			ArgumentsReader argsReader
	) {
		return this.limitSuggestions(firstOfArgument.complete(input, context, argsReader));
	}
}
