package com.nisovin.shopkeepers.commands.shopkeepers;

import java.util.concurrent.TimeUnit;

import org.bukkit.command.CommandSender;

import com.nisovin.shopkeepers.api.ShopkeepersAPI;
import com.nisovin.shopkeepers.api.ShopkeepersPlugin;
import com.nisovin.shopkeepers.debug.SKDebugOptions;
import com.nisovin.shopkeepers.lang.Messages;

import de.blablubbabc.commons.commands.Command;
import de.blablubbabc.commons.commands.CommandException;
import de.blablubbabc.commons.commands.CommandInput;
import de.blablubbabc.commons.commands.context.CommandContextView;
import de.blablubbabc.commons.logging.Log;
import de.blablubbabc.commons.text.util.TextHelpers;

class CommandUpdateItems extends Command {

	CommandUpdateItems() {
		super("updateItems");

		this.setPermission(ShopkeepersPlugin.UPDATE_ITEMS_PERMISSION);

		// Set description:
		this.setDescription(Messages.commandDescriptionUpdateItems);
	}

	@Override
	protected void execute(CommandInput input, CommandContextView context) throws CommandException {
		CommandSender sender = input.getSender();

		long startNanos = System.nanoTime();
		int updatedItems = ShopkeepersAPI.updateItems();
		long durationMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);

		Log.debug(SKDebugOptions.ITEM_UPDATES, "Updated " + updatedItems + " items ("
				+ durationMillis + " ms).");

		TextHelpers.sendMessage(sender, Messages.itemsUpdated, "count", updatedItems);
	}
}
