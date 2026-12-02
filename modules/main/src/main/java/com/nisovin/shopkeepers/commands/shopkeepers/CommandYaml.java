package com.nisovin.shopkeepers.commands.shopkeepers;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.checkerframework.checker.nullness.qual.NonNull;

import com.nisovin.shopkeepers.api.ShopkeepersPlugin;
import com.nisovin.shopkeepers.util.inventory.ItemData;

import de.blablubbabc.commons.commands.CommandException;
import de.blablubbabc.commons.commands.CommandInput;
import de.blablubbabc.commons.commands.PlayerCommand;
import de.blablubbabc.commons.commands.context.CommandContextView;
import de.blablubbabc.commons.logging.Log;
import de.blablubbabc.commons.text.Text;
import de.blablubbabc.commons.util.bukkit.ConfigUtils;
import de.blablubbabc.commons.util.inventory.ItemUtils;
import de.blablubbabc.commons.util.inventory.UnmodifiableItemStack;
import de.blablubbabc.commons.util.java.StringUtils;

class CommandYaml extends PlayerCommand {

	private static final int MAX_OUTPUT_LENGTH = 15;

	CommandYaml() {
		super("yaml");

		// Set permission:
		this.setPermission(ShopkeepersPlugin.DEBUG_PERMISSION);

		// Set description:
		this.setDescription(Text.of("Prints the YAML representation of the held item."));

		// Hidden debugging command:
		this.setHiddenInParentHelp(true);
	}

	@Override
	protected void execute(CommandInput input, CommandContextView context) throws CommandException {
		assert (input.getSender() instanceof Player);
		Player player = (Player) input.getSender();

		ItemStack itemInHand = player.getInventory().getItemInMainHand();
		if (ItemUtils.isEmpty(itemInHand)) {
			player.sendMessage(ChatColor.GRAY + "No item in hand!");
			return;
		}

		// Serialized ItemStack and ItemData:
		String itemStackYaml = ConfigUtils.toConfigYamlWithoutTrailingNewline(
				"item-in-hand", itemInHand
		);
		// This ItemData object is only used temporarily, so there is no need to copy the item
		// stack:
		Object itemDataSerialized = new ItemData(UnmodifiableItemStack.ofNonNull(itemInHand)).serialize();
		String itemDataYaml = ConfigUtils.toConfigYamlWithoutTrailingNewline(
				"item-in-hand-config-data", itemDataSerialized
		);

		@NonNull String[] itemStackYamlLines = StringUtils.splitLines(itemStackYaml);
		@NonNull String[] itemDataYamlLines = StringUtils.splitLines(itemDataYaml);

		// Print to player:
		player.sendMessage(ChatColor.YELLOW + "Serialized ItemStack:");
		if (itemStackYamlLines.length > MAX_OUTPUT_LENGTH) {
			player.sendMessage(ChatColor.GRAY + "The output is too large for the chat.");
		} else {
			for (String line : itemStackYamlLines) {
				player.sendMessage(line);
			}
		}

		player.sendMessage("");
		player.sendMessage(ChatColor.YELLOW + "Config item data:");
		if (itemDataYamlLines.length > MAX_OUTPUT_LENGTH) {
			player.sendMessage(ChatColor.GRAY + "The output is too large for the chat.");
		} else {
			for (String line : itemDataYamlLines) {
				player.sendMessage(line);
			}
		}

		player.sendMessage("");
		player.sendMessage(ChatColor.GRAY + "Note: The output is also logged to the console for easier copying.");

		// Print to console as multi-line messages:
		Log.info("Serialized ItemStack:\n" + itemStackYaml);
		Log.info("Config item data:\n" + itemDataYaml);
	}
}
