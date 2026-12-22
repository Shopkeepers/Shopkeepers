package com.nisovin.shopkeepers.naming;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.nisovin.shopkeepers.api.events.ShopkeeperEditedEvent;
import com.nisovin.shopkeepers.api.shopkeeper.Shopkeeper;
import com.nisovin.shopkeepers.lang.Messages;
import com.nisovin.shopkeepers.shopkeeper.AbstractShopkeeper;

import de.blablubbabc.commons.input.InputRequest;
import de.blablubbabc.commons.input.chat.ChatInput;
import de.blablubbabc.commons.logging.Log;
import de.blablubbabc.commons.text.Text;
import de.blablubbabc.commons.text.util.TextHelpers;
import de.blablubbabc.commons.util.bukkit.TextUtils;
import de.blablubbabc.commons.util.java.Validate;

public class ShopkeeperNaming {

	private class ShopkeeperNameRequest implements InputRequest<String> {

		private final Player player;
		private final Shopkeeper shopkeeper;

		ShopkeeperNameRequest(Player player, Shopkeeper shopkeeper) {
			assert player != null && shopkeeper != null;
			this.player = player;
			this.shopkeeper = shopkeeper;
		}

		@Override
		public void onInput(String message) {
			requestNameChange(player, shopkeeper, message);
		}
	}

	private final ChatInput chatInput;

	public ShopkeeperNaming(ChatInput chatInput) {
		Validate.notNull(chatInput, "chatInput is null");
		this.chatInput = chatInput;
	}

	public void onEnable() {
	}

	public void onDisable() {
	}

	public void startNaming(Player player, Shopkeeper shopkeeper) {
		Validate.notNull(player, "player is null");
		Validate.notNull(shopkeeper, "shopkeeper is null");
		chatInput.request(player, new ShopkeeperNameRequest(player, shopkeeper));
	}

	public void abortNaming(Player player) {
		Validate.notNull(player, "player is null");
		InputRequest<String> request = chatInput.getRequest(player);
		if (request instanceof ShopkeeperNameRequest) {
			chatInput.abortRequest(player, request);
		}
	}

	public boolean requestNameChange(Player player, Shopkeeper shopkeeper, String newName) {
		Validate.notNull(player, "player is null");
		Validate.notNull(shopkeeper, "shopkeeper is null");
		Validate.notNull(newName, "newName is null");
		if (!shopkeeper.isValid()) return false;

		// Prepare the new name:
		String preparedName = newName.trim();
		// Expand compact hex colors already here, so that the name validation (name regex and
		// length limit) applies to the expanded hex syntax:
		preparedName = TextUtils.convertHexColorsToBukkit(preparedName);

		// Update name:
		if (preparedName.isEmpty() || preparedName.equals("-")) {
			// Remove name:
			preparedName = "";
		} else {
			// Validate name:
			if (!((AbstractShopkeeper) shopkeeper).isValidName(preparedName)) {
				String newNameFinal = preparedName;
				Log.debug(() -> shopkeeper.getLogPrefix() + "Player " + player.getName()
						+ " tried to set an invalid name: '" + newNameFinal + "'");
				TextHelpers.sendMessage(player, Messages.nameInvalid, "name", preparedName);
				return false;
			}
		}

		// Apply the new name:
		String oldName = shopkeeper.getName();
		shopkeeper.setName(preparedName);
		// Get the actual new name that has been set, in case the shopkeeper modified it:
		String actualNewName = shopkeeper.getName();

		// Compare the new name to the previous name:
		if (oldName.equals(actualNewName)) {
			TextHelpers.sendMessage(player, Messages.nameHasNotChanged,
					"name", Text.parse(actualNewName)
			);
			return false;
		}

		// Inform player:
		TextHelpers.sendMessage(player, Messages.nameSet, "name", Text.parse(actualNewName));

		// Close all open windows:
		shopkeeper.abortUISessionsDelayed(); // TODO Really needed?

		// Call event:
		Bukkit.getPluginManager().callEvent(new ShopkeeperEditedEvent(shopkeeper, player));

		// Save:
		shopkeeper.save();
		return true;
	}
}
