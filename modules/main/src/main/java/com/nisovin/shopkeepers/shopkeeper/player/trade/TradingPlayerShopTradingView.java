package com.nisovin.shopkeepers.shopkeeper.player.trade;

import org.bukkit.entity.Player;

import com.nisovin.shopkeepers.api.events.ShopkeeperTradeEvent;
import com.nisovin.shopkeepers.api.shopkeeper.offers.TradeOffer;
import com.nisovin.shopkeepers.lang.Messages;
import com.nisovin.shopkeepers.shopkeeper.SKTradingRecipe;
import com.nisovin.shopkeepers.shopkeeper.player.PlayerShopTaxUtils;
import com.nisovin.shopkeepers.shopkeeper.player.PlayerShopTradingView;
import com.nisovin.shopkeepers.ui.trading.Trade;
import com.nisovin.shopkeepers.util.inventory.SKItemUtils;

import de.blablubbabc.commons.text.util.TextHelpers;
import de.blablubbabc.commons.ui.UIState;
import de.blablubbabc.commons.util.inventory.InventoryUtils;
import de.blablubbabc.commons.util.inventory.UnmodifiableItemStack;
import de.blablubbabc.commons.util.java.Unsafe;

public class TradingPlayerShopTradingView extends PlayerShopTradingView {

	protected TradingPlayerShopTradingView(
			TradingPlayerShopTradingViewProvider provider,
			Player player,
			UIState uiState
	) {
		super(provider, player, uiState);
	}

	@Override
	public SKTradingPlayerShopkeeper getShopkeeperNonNull() {
		return (SKTradingPlayerShopkeeper) super.getShopkeeperNonNull();
	}

	@Override
	protected boolean prepareTrade(Trade trade) {
		if (!super.prepareTrade(trade)) return false;

		SKTradingPlayerShopkeeper shopkeeper = this.getShopkeeperNonNull();
		Player tradingPlayer = trade.getTradingPlayer();
		SKTradingRecipe tradingRecipe = trade.getTradingRecipe();

		// Find offer:
		TradeOffer offer = shopkeeper.getOffer(tradingRecipe);
		if (offer == null) {
			// Unexpected, unless the offers were changed while the trading UI was open.
			TextHelpers.sendMessage(tradingPlayer, Messages.cannotTradeUnexpectedTrade);
			this.debugPreventedTrade("Could not find the offer corresponding to the trading recipe!");
			return false;
		}

		// Note: No additional validation of the found offer and the current trading recipe needed:
		// getOffer(recipe) already compares all items and their amounts.

		return true;
	}

	@Override
	protected boolean finalTradePreparation(Trade trade) {
		if (!super.finalTradePreparation(trade)) return false;

		Player tradingPlayer = trade.getTradingPlayer();
		SKTradingRecipe tradingRecipe = trade.getTradingRecipe();

		// Remove the result items from the stock containers:
		// Note: We always use the configured result item here, ignoring any modifications to the
		// "result" item during the trade event. The trading player will still receive the modified
		// result item.
		UnmodifiableItemStack resultItem = tradingRecipe.getResultItem();
		assert resultItem != null;
		if (InventoryUtils.removeItems(this.stockContents, resultItem) != 0) {
			TextHelpers.sendMessage(tradingPlayer, Messages.cannotTradeInsufficientStock);
			this.debugPreventedTrade("The shop's containers do not contain the required items.");
			return false;
		}

		// Add the received items to the earnings containers, taking modifications during the trade
		// event into account:
		// Note: Even if the received items were not altered by any plugins, depending on the used
		// item comparison logic and settings, the items that the trading player offered might
		// slightly differ the required items, but still be accepted.
		ShopkeeperTradeEvent tradeEvent = Unsafe.assertNonNull(trade.getTradeEvent());
		UnmodifiableItemStack receivedItem1 = SKItemUtils.asLib(tradeEvent.getReceivedItem1());
		UnmodifiableItemStack receivedItem2 = SKItemUtils.asLib(tradeEvent.getReceivedItem2());

		if (PlayerShopTaxUtils.addItemsAfterTaxes(this.earningsContents, receivedItem1) != 0
				|| PlayerShopTaxUtils.addItemsAfterTaxes(this.earningsContents, receivedItem2) != 0) {
			TextHelpers.sendMessage(tradingPlayer, Messages.cannotTradeInsufficientStorageSpace);
			this.debugPreventedTrade("The shop's containers cannot hold the received items.");
			return false;
		}

		return true;
	}
}
