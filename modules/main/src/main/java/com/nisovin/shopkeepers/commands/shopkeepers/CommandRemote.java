package com.nisovin.shopkeepers.commands.shopkeepers;

import java.util.Arrays;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.nisovin.shopkeepers.api.ShopkeepersPlugin;
import com.nisovin.shopkeepers.api.shopkeeper.Shopkeeper;
import com.nisovin.shopkeepers.commands.arguments.ShopkeeperArgument;
import com.nisovin.shopkeepers.commands.arguments.ShopkeeperFilter;
import com.nisovin.shopkeepers.commands.arguments.TargetShopkeeperFallback;
import com.nisovin.shopkeepers.commands.util.ShopkeeperArgumentUtils.TargetShopkeeperFilter;
import com.nisovin.shopkeepers.lang.Messages;
import com.nisovin.shopkeepers.ui.SKDefaultUITypes;

import de.blablubbabc.commons.commands.Command;
import de.blablubbabc.commons.commands.CommandException;
import de.blablubbabc.commons.commands.CommandInput;
import de.blablubbabc.commons.commands.arguments.PlayerArgument;
import de.blablubbabc.commons.commands.arguments.SenderPlayerFallback;
import de.blablubbabc.commons.commands.context.CommandContextView;

class CommandRemote extends Command {

	private static final String ARGUMENT_SHOPKEEPER = "shopkeeper";
	private static final String ARGUMENT_PLAYER = "player";

	CommandRemote() {
		super("remote", Arrays.asList("open"));

		// Set permission:
		this.setPermission(ShopkeepersPlugin.REMOTE_PERMISSION);

		// Set description:
		this.setDescription(Messages.commandDescriptionRemote);

		// Arguments:
		// Shopkeeper filter: Ignored for non-player command senders. Also, when opening the trading
		// UI for another player, the command only lists the shops that the executing player has
		// access to as well.
		this.addArgument(new TargetShopkeeperFallback(
				new ShopkeeperArgument(ARGUMENT_SHOPKEEPER,
						ShopkeeperFilter.withAccess(SKDefaultUITypes.TRADING())),
				TargetShopkeeperFilter.ANY
		));
		this.addArgument(new SenderPlayerFallback(new PlayerArgument(ARGUMENT_PLAYER)));
	}

	@Override
	protected void execute(CommandInput input, CommandContextView context) throws CommandException {
		CommandSender sender = input.getSender();

		Shopkeeper shopkeeper = context.get(ARGUMENT_SHOPKEEPER);
		Player targetPlayer = context.get(ARGUMENT_PLAYER);
		assert targetPlayer != null;
		if (targetPlayer != sender) {
			this.checkPermission(sender, ShopkeepersPlugin.REMOTE_OTHER_PLAYERS_PERMISSION);
		}

		// Try to open the shop trading window:
		// Fails if the user does not have the permission to trade with the shop.
		shopkeeper.openTradingWindow(targetPlayer);
	}
}
