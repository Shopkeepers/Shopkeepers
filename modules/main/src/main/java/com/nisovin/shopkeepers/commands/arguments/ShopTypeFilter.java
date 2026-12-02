package com.nisovin.shopkeepers.commands.arguments;

import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.api.shopkeeper.ShopType;
import com.nisovin.shopkeepers.api.shopkeeper.admin.AdminShopType;
import com.nisovin.shopkeepers.api.shopkeeper.player.PlayerShopType;
import com.nisovin.shopkeepers.lang.Messages;

import de.blablubbabc.commons.commands.CommandInput;
import de.blablubbabc.commons.commands.argument.CommandArgument;
import de.blablubbabc.commons.commands.argument.filter.ArgumentFilter;
import de.blablubbabc.commons.commands.context.CommandContextView;
import de.blablubbabc.commons.text.Text;
import de.blablubbabc.commons.util.java.Validate;

public final class ShopTypeFilter {

	public static final ArgumentFilter<ShopType<?>> ANY = ArgumentFilter.acceptAny();

	public static final ArgumentFilter<@Nullable ShopType<?>> ADMIN = new ArgumentFilter<@Nullable ShopType<?>>() {
		@Override
		public boolean test(
				CommandInput input,
				CommandContextView context,
				@Nullable ShopType<?> shopType
		) {
			return (shopType instanceof AdminShopType);
		}

		@Override
		public Text getInvalidArgumentErrorMsg(
				CommandArgument<?> argument,
				String argumentInput,
				@Nullable ShopType<?> value
		) {
			Validate.notNull(argumentInput, "argumentInput is null");
			Text text = Messages.commandShopTypeArgumentNoAdminShop;
			text.setPlaceholderArguments(argument.getDefaultErrorMsgArgs());
			text.setPlaceholderArguments("argument", argumentInput);
			return text;
		}
	};

	public static final ArgumentFilter<@Nullable ShopType<?>> PLAYER = new ArgumentFilter<@Nullable ShopType<?>>() {
		@Override
		public boolean test(
				CommandInput input,
				CommandContextView context,
				@Nullable ShopType<?> shopType
		) {
			return (shopType instanceof PlayerShopType);
		}

		@Override
		public Text getInvalidArgumentErrorMsg(
				CommandArgument<?> argument,
				String argumentInput,
				@Nullable ShopType<?> value
		) {
			Validate.notNull(argumentInput, "argumentInput is null");
			Text text = Messages.commandShopTypeArgumentNoPlayerShop;
			text.setPlaceholderArguments(argument.getDefaultErrorMsgArgs());
			text.setPlaceholderArguments("argument", argumentInput);
			return text;
		}
	};

	private ShopTypeFilter() {
	}
}
