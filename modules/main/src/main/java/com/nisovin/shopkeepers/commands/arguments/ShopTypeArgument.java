package com.nisovin.shopkeepers.commands.arguments;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.bukkit.entity.Player;

import com.nisovin.shopkeepers.api.ShopkeepersPlugin;
import com.nisovin.shopkeepers.api.shopkeeper.ShopType;
import com.nisovin.shopkeepers.lang.Messages;

import de.blablubbabc.commons.commands.CommandInput;
import de.blablubbabc.commons.commands.argument.ArgumentParseException;
import de.blablubbabc.commons.commands.argument.ArgumentsReader;
import de.blablubbabc.commons.commands.argument.CommandArgument;
import de.blablubbabc.commons.commands.argument.filter.ArgumentFilter;
import de.blablubbabc.commons.commands.context.CommandContextView;
import de.blablubbabc.commons.text.Text;
import de.blablubbabc.commons.util.java.ObjectUtils;
import de.blablubbabc.commons.util.java.StringUtils;
import de.blablubbabc.commons.util.java.Validate;

public class ShopTypeArgument extends CommandArgument<ShopType<?>> {

	private final ArgumentFilter<? super ShopType<?>> filter;

	public ShopTypeArgument(String name) {
		this(name, ShopTypeFilter.ANY);
	}

	public ShopTypeArgument(String name, ArgumentFilter<? super ShopType<?>> filter) {
		super(name);
		Validate.notNull(filter, "filter is null");
		this.filter = filter;
	}

	@Override
	protected Text getInvalidArgumentErrorMsgText() {
		return Messages.commandShopTypeArgumentInvalid;
	}

	@Override
	public ShopType<?> parseValue(
			CommandInput input,
			CommandContextView context,
			ArgumentsReader argsReader
	) throws ArgumentParseException {
		if (!argsReader.hasNext()) {
			throw this.missingArgumentError();
		}
		String argument = argsReader.next();
		ShopType<?> value = ShopkeepersPlugin.getInstance().getShopTypeRegistry().match(argument);
		if (value == null) {
			throw this.invalidArgumentError(argument);
		}

		if (!filter.test(input, context, value)) {
			// Rejected by the filter:
			throw filter.rejectedArgumentException(this, argument, value);
		}

		return value;
	}

	@Override
	public List<? extends String> complete(
			CommandInput input,
			CommandContextView context,
			ArgumentsReader argsReader
	) {
		if (argsReader.getRemainingSize() != 1) {
			return Collections.emptyList();
		}

		Player senderPlayer = ObjectUtils.castOrNull(input.getSender(), Player.class);
		List<String> suggestions = new ArrayList<>();
		String partialArg = StringUtils.normalize(argsReader.next());
		for (ShopType<?> shopType : ShopkeepersPlugin.getInstance().getShopTypeRegistry().getRegisteredTypes()) {
			if (suggestions.size() >= this.getMaxSuggestions()) break;
			if (!shopType.isEnabled()) continue;
			if (!filter.test(input, context, shopType)) continue;
			if (senderPlayer != null && !shopType.hasPermission(senderPlayer)) continue;

			String displayName = shopType.getDisplayName();
			displayName = StringUtils.normalizeKeepCase(displayName);
			String displayNameNorm = displayName.toLowerCase(Locale.ROOT);
			if (displayNameNorm.startsWith(partialArg)) {
				suggestions.add(displayName);
			} else {
				String identifier = shopType.getIdentifier();
				if (identifier.startsWith(partialArg)) {
					suggestions.add(identifier);
				}
			}
		}
		return Collections.unmodifiableList(suggestions);
	}
}
