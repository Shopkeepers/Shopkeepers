package com.nisovin.shopkeepers.commands.shopkeepers;

import java.util.Arrays;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.nisovin.shopkeepers.SKShopkeepersPlugin;
import com.nisovin.shopkeepers.api.ShopkeepersPlugin;
import com.nisovin.shopkeepers.lang.Messages;
import com.nisovin.shopkeepers.tradenotifications.NotificationUserPreferences;

import de.blablubbabc.commons.commands.CommandException;
import de.blablubbabc.commons.commands.CommandInput;
import de.blablubbabc.commons.commands.PlayerCommand;
import de.blablubbabc.commons.commands.arguments.FirstOfArgument;
import de.blablubbabc.commons.commands.arguments.LiteralArgument;
import de.blablubbabc.commons.commands.context.CommandContextView;
import de.blablubbabc.commons.text.util.TextHelpers;
import de.blablubbabc.commons.util.bukkit.PermissionUtils;

class CommandNotify extends PlayerCommand {

	private static final String ARGUMENT_TRADES = "trades";

	CommandNotify() {
		super("notify");

		// Permission gets checked by testPermission and during execution.

		// Set description:
		this.setDescription(Messages.commandDescriptionNotify);

		// Arguments:
		this.addArgument(new FirstOfArgument("notification-type", Arrays.asList(
				new LiteralArgument(ARGUMENT_TRADES)
		))); // Join formats, but don't reverse
	}

	@Override
	public boolean testPermission(CommandSender sender) {
		if (!super.testPermission(sender)) return false;
		return PermissionUtils.hasPermission(sender, ShopkeepersPlugin.NOTIFY_TRADES_PERMISSION);
	}

	@Override
	protected void execute(CommandInput input, CommandContextView context) throws CommandException {
		Player sender = (Player) input.getSender();
		// This is the only kind of notification that can be toggled currently:
		assert context.has(ARGUMENT_TRADES);
		if (context.has(ARGUMENT_TRADES)) {
			NotificationUserPreferences userPreferences = SKShopkeepersPlugin.getInstance().getTradeNotifications().getUserPreferences();
			boolean newState = !userPreferences.isNotifyOnTrades(sender);
			userPreferences.setNotifyOnTrades(sender, newState);

			// Feedback message:
			if (newState) {
				TextHelpers.sendMessage(sender, Messages.tradeNotificationsEnabled);
			} else {
				TextHelpers.sendMessage(sender, Messages.tradeNotificationsDisabled);
			}
		}
	}
}
