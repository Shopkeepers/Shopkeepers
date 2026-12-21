package com.nisovin.shopkeepers.commands.arguments;

import java.util.Arrays;
import java.util.List;

import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.api.shopkeeper.Shopkeeper;

import de.blablubbabc.commons.commands.CommandInput;
import de.blablubbabc.commons.commands.argument.ArgumentParseException;
import de.blablubbabc.commons.commands.argument.ArgumentsReader;
import de.blablubbabc.commons.commands.argument.CommandArgument;
import de.blablubbabc.commons.commands.argument.filter.ArgumentFilter;
import de.blablubbabc.commons.commands.argument.filter.ArgumentRejectedException;
import de.blablubbabc.commons.commands.arguments.TypedFirstOfArgument;
import de.blablubbabc.commons.commands.context.CommandContextView;

public class ShopkeeperArgument extends CommandArgument<Shopkeeper> {

	private final ShopkeeperByUUIDArgument shopUUIDArgument;
	private final ShopkeeperByIdArgument shopIdArgument;
	private final ShopkeeperByNameArgument shopNameArgument;
	private final TypedFirstOfArgument<Shopkeeper> firstOfArgument;

	public ShopkeeperArgument(String name) {
		this(name, ArgumentFilter.acceptAny());
	}

	public ShopkeeperArgument(String name, boolean joinRemainingArgs) {
		this(name, joinRemainingArgs, ArgumentFilter.acceptAny());
	}

	public ShopkeeperArgument(String name, ArgumentFilter<? super Shopkeeper> filter) {
		this(name, false, filter);
	}

	public ShopkeeperArgument(
			String name,
			boolean joinRemainingArgs,
			ArgumentFilter<? super Shopkeeper> filter
	) {
		this(
				name,
				joinRemainingArgs,
				filter,
				ShopkeeperNameArgument.DEFAULT_MINIMUM_COMPLETION_INPUT,
				ShopkeeperUUIDArgument.DEFAULT_MINIMUM_COMPLETION_INPUT
		);
	}

	public ShopkeeperArgument(
			String name,
			boolean joinRemainingArgs,
			ArgumentFilter<? super Shopkeeper> filter,
			int minimumNameCompletionInput,
			int minimumUUIDCompletionInput
	) {
		super(name);
		this.shopUUIDArgument = new ShopkeeperByUUIDArgument(
				name + ":uuid",
				filter,
				minimumUUIDCompletionInput
		);
		this.shopIdArgument = new ShopkeeperByIdArgument(name + ":id", filter);
		this.shopNameArgument = new ShopkeeperByNameArgument(
				name + ":name",
				joinRemainingArgs,
				filter,
				minimumNameCompletionInput
		) {
			@Override
			protected @Nullable Shopkeeper getObject(
					CommandInput input,
					CommandContextView context,
					String nameInput
			) throws ArgumentParseException {
				return ShopkeeperArgument.this.getShopkeeper(nameInput);
			}
		};
		this.firstOfArgument = new TypedFirstOfArgument<>(
				name + ":firstOf",
				Arrays.asList(shopUUIDArgument, shopIdArgument, shopNameArgument),
				false,
				false
		);
		firstOfArgument.setParent(this);
	}

	/**
	 * Gets a shopkeeper which matches the given name input.
	 * <p>
	 * This can be overridden if a different behavior is required.
	 * 
	 * @param nameInput
	 *            the raw name input
	 * @return the matched shopkeeper, or <code>null</code>
	 * @throws ArgumentRejectedException
	 *             if the name is ambiguous
	 */
	public @Nullable Shopkeeper getShopkeeper(String nameInput) throws ArgumentRejectedException {
		return shopNameArgument.getDefaultShopkeeperByName(nameInput);
	}

	@Override
	public Shopkeeper parseValue(
			CommandInput input,
			CommandContextView context,
			ArgumentsReader argsReader
	) throws ArgumentParseException {
		// Also handles argument exceptions:
		return firstOfArgument.parseValue(input, context, argsReader);
	}

	@Override
	protected void setMaxSuggestions(int maxSuggestions) {
		super.setMaxSuggestions(maxSuggestions);
		// Applied to the internal arguments:
		shopUUIDArgument.withMaxSuggestions(maxSuggestions);
		shopIdArgument.withMaxSuggestions(maxSuggestions);
		shopNameArgument.withMaxSuggestions(maxSuggestions);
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
