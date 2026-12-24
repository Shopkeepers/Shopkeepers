package com.nisovin.shopkeepers.moving;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import com.nisovin.shopkeepers.api.events.ShopkeeperEditedEvent;
import com.nisovin.shopkeepers.api.shopkeeper.Shopkeeper;
import com.nisovin.shopkeepers.lang.Messages;
import com.nisovin.shopkeepers.shopcreation.ShopkeeperPlacement;
import com.nisovin.shopkeepers.shopkeeper.AbstractShopType;
import com.nisovin.shopkeepers.shopobjects.AbstractShopObjectType;
import com.nisovin.shopkeepers.shopobjects.block.base.BaseBlockShopObject;

import de.blablubbabc.commons.input.InputRequest;
import de.blablubbabc.commons.input.interaction.InteractionInput;
import de.blablubbabc.commons.logging.Log;
import de.blablubbabc.commons.text.util.TextHelpers;
import de.blablubbabc.commons.util.inventory.ItemUtils;
import de.blablubbabc.commons.util.java.Unsafe;
import de.blablubbabc.commons.util.java.Validate;

public class ShopkeeperMoving {

	private class ShopkeeperLocationRequest implements InteractionInput.Request {

		private final ShopkeeperPlacement shopkeeperPlacement;
		private final Player player;
		private final Shopkeeper shopkeeper;

		ShopkeeperLocationRequest(
				ShopkeeperPlacement shopkeeperPlacement,
				Player player,
				Shopkeeper shopkeeper
		) {
			assert shopkeeperPlacement != null;
			assert player != null;
			assert shopkeeper != null;
			this.shopkeeperPlacement = shopkeeperPlacement;
			this.player = player;
			this.shopkeeper = shopkeeper;
		}

		private boolean isAbortAction(Action action) {
			// Note: Right-click air is not called if the player is not holding any item in their
			// hand. We therefore completely ignore it.
			return action == Action.LEFT_CLICK_AIR
					|| action == Action.LEFT_CLICK_BLOCK;
		}

		@Override
		public boolean accepts(PlayerInteractEvent event) {
			Action action = event.getAction();
			if (this.isAbortAction(action)) {
				return true;
			}

			if (action != Action.RIGHT_CLICK_BLOCK) {
				return false;
			}

			// Ignore interactions with certain types of blocks:
			Block clickedBlock = Unsafe.assertNonNull(event.getClickedBlock());
			if (this.isInteractionIgnored(clickedBlock.getType())) {
				Log.debug(() -> "Shopkeeper moving: Ignoring interaction with block of type "
						+ clickedBlock.getType());
				return false;
			}

			return true;
		}

		private boolean isInteractionIgnored(Material clickedBlockType) {
			// We ignore interactions with some types of blocks that are relevant for navigation
			// (doors, buttons, etc.):
			// This only accounts for some interactable blocks. Plugin-implemented triggers, such as
			// command signs, or interactions with other types of interactable blocks, such as beds,
			// work benches, etc., although they are ignored in vanilla Minecraft, are not ignored
			// by us because we want shopkeepers to be placeable against those types of blocks.
			if (ItemUtils.isClickableDoor(clickedBlockType)) return true;
			if (ItemUtils.isClickableSwitch(clickedBlockType)) return true;
			return false;
		}

		@Override
		public void onInteract(PlayerInteractEvent event) {
			// Cancel the event, including when the move is aborted:
			event.setCancelled(true);

			if (this.isAbortAction(event.getAction())) {
				this.onAborted();
				return;
			}

			Player player = event.getPlayer();
			Block clickedBlock = Unsafe.assertNonNull(event.getClickedBlock());
			BlockFace clickedBlockFace = event.getBlockFace();
			Location spawnLocation = shopkeeperPlacement.determineSpawnLocation(
					player,
					clickedBlock,
					clickedBlockFace
			);

			boolean moved = requestMove(player, shopkeeper, spawnLocation, clickedBlockFace);
			// Workaround for SPIGOT-8167: Update the block after a 2 tick delay.
			if (moved && shopkeeper.getShopObject() instanceof BaseBlockShopObject blockShop) {
				blockShop.updateBlockDelayed();
			}
		}

		@Override
		public void onAborted() {
			if (!player.isValid()) return;

			TextHelpers.sendMessage(player, Messages.shopkeeperMoveAborted);
		}
	}

	private final InteractionInput interactionInput;
	private final ShopkeeperPlacement shopkeeperPlacement;

	public ShopkeeperMoving(
			InteractionInput interactionInput,
			ShopkeeperPlacement shopkeeperPlacement
	) {
		Validate.notNull(interactionInput, "interactionInput is null");
		Validate.notNull(shopkeeperPlacement, "shopkeeperPlacement is null");
		this.interactionInput = interactionInput;
		this.shopkeeperPlacement = shopkeeperPlacement;
	}

	public void onEnable() {
	}

	public void onDisable() {
	}

	public void startMoving(Player player, Shopkeeper shopkeeper) {
		Validate.notNull(player, "player is null");
		Validate.notNull(shopkeeper, "shopkeeper is null");
		interactionInput.request(
				player,
				new ShopkeeperLocationRequest(shopkeeperPlacement, player, shopkeeper)
		);
	}

	public void abortMoving(Player player) {
		Validate.notNull(player, "player is null");
		InputRequest<Event> request = interactionInput.getRequest(player);
		if (request instanceof ShopkeeperLocationRequest) {
			interactionInput.abortRequest(player, request);
		}
	}

	public boolean requestMove(
			Player player,
			Shopkeeper shopkeeper,
			Location newLocation,
			BlockFace blockFace
	) {
		Validate.notNull(player, "player is null");
		Validate.notNull(shopkeeper, "shopkeeper is null");
		Validate.notNull(newLocation, "newLocation is null");
		if (!shopkeeper.isValid()) return false;

		// Validate the new spawn location:
		boolean isSpawnLocationValid = shopkeeperPlacement.validateSpawnLocation(
				player,
				(AbstractShopType<?>) shopkeeper.getType(),
				(AbstractShopObjectType<?>) shopkeeper.getShopObject().getType(),
				newLocation,
				blockFace,
				null,
				shopkeeper
		);
		if (!isSpawnLocationValid) {
			TextHelpers.sendMessage(player, Messages.shopkeeperMoveAborted);
			return false;
		}

		// Move the shopkeeper:
		shopkeeper.teleport(newLocation, blockFace);

		// Inform the player:
		TextHelpers.sendMessage(player, Messages.shopkeeperMoved);

		// Call an event:
		Bukkit.getPluginManager().callEvent(new ShopkeeperEditedEvent(shopkeeper, player));

		// Save the shopkeeper:
		shopkeeper.save();
		return true;
	}
}
