package com.nisovin.shopkeepers.commands.arguments;

import com.nisovin.shopkeepers.api.shopkeeper.Shopkeeper;
import com.nisovin.shopkeepers.commands.util.ShopkeeperArgumentUtils.TargetShopkeeperFilter;

import de.blablubbabc.commons.commands.argument.CommandArgument;
import de.blablubbabc.commons.commands.argument.fallback.FallbackArgument;
import de.blablubbabc.commons.commands.arguments.TypedFallbackArgument;
import de.blablubbabc.commons.util.java.Validate;

/**
 * A {@link FallbackArgument} that returns the targeted shopkeeper without consuming any arguments.
 * <p>
 * If the sender is not a player, the parsing exception of the original argument is thrown (the
 * original argument might get reevaluated if some parsing context has changed).
 * <p>
 * {@link #getMaxSuggestions()} and {@link #withMaxSuggestions(int)} get and set the limit of the
 * original argument.
 */
public class TargetShopkeeperFallback extends TypedFallbackArgument<Shopkeeper> {

	public TargetShopkeeperFallback(CommandArgument<Shopkeeper> argument) {
		this(argument, TargetShopkeeperFilter.ANY);
	}

	public TargetShopkeeperFallback(
			CommandArgument<Shopkeeper> argument,
			TargetShopkeeperFilter filter
	) {
		super(
				Validate.notNull(argument, "argument is null"),
				new TargetShopkeeperArgument(argument.getName(), filter)
		);
	}

	@Override
	public int getMaxSuggestions() {
		return this.getOriginalArgument().getMaxSuggestions();
	}

	@Override
	protected void setMaxSuggestions(int maxSuggestions) {
		this.getOriginalArgument().withMaxSuggestions(maxSuggestions);
	}
}
