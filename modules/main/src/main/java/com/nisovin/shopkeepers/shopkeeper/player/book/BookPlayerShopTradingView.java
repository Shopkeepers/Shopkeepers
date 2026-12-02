package com.nisovin.shopkeepers.shopkeeper.player.book;

import java.util.function.Predicate;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.api.shopkeeper.offers.BookOffer;
import com.nisovin.shopkeepers.currency.CurrencyInventoryUtils;
import com.nisovin.shopkeepers.lang.Messages;
import com.nisovin.shopkeepers.shopkeeper.SKTradingRecipe;
import com.nisovin.shopkeepers.shopkeeper.player.PlayerShopTaxUtils;
import com.nisovin.shopkeepers.shopkeeper.player.PlayerShopTradingView;
import com.nisovin.shopkeepers.ui.trading.Trade;
import com.nisovin.shopkeepers.ui.trading.TradingContext;

import de.blablubbabc.commons.annotations.ReadOnly;
import de.blablubbabc.commons.text.util.TextHelpers;
import de.blablubbabc.commons.ui.UIState;
import de.blablubbabc.commons.util.inventory.BookItems;
import de.blablubbabc.commons.util.inventory.InventoryUtils;
import de.blablubbabc.commons.util.inventory.ItemUtils;
import de.blablubbabc.commons.util.inventory.UnmodifiableItemStack;
import de.blablubbabc.commons.util.java.Unsafe;

public class BookPlayerShopTradingView extends PlayerShopTradingView {

	private static final Predicate<@ReadOnly @Nullable ItemStack> WRITABLE_BOOK_MATCHER
			= ItemUtils.itemsOfType(Material.WRITABLE_BOOK);

	/**
	 * The offer corresponding to the currently processed trade.
	 */
	private @Nullable BookOffer currentOffer = null;

	protected BookPlayerShopTradingView(
			BookPlayerShopTradingViewProvider provider,
			Player player,
			UIState uiState
	) {
		super(provider, player, uiState);
	}

	@Override
	public SKBookPlayerShopkeeper getShopkeeperNonNull() {
		return (SKBookPlayerShopkeeper) super.getShopkeeperNonNull();
	}

	@Override
	protected boolean prepareTrade(Trade trade) {
		if (!super.prepareTrade(trade)) return false;

		SKBookPlayerShopkeeper shopkeeper = this.getShopkeeperNonNull();
		Player tradingPlayer = trade.getTradingPlayer();
		SKTradingRecipe tradingRecipe = trade.getTradingRecipe();

		UnmodifiableItemStack bookItem = tradingRecipe.getResultItem();
		BookMeta bookMeta = BookItems.getBookMeta(bookItem);
		if (bookMeta == null || !BookItems.isCopy(bookMeta)) {
			// Unexpected, because the recipes were created based on the shopkeeper's offers.
			TextHelpers.sendMessage(tradingPlayer, Messages.cannotTradeUnexpectedTrade);
			this.debugPreventedTrade("The traded item is no valid book copy!");
			return false;
		}

		String bookTitle = BookItems.getTitle(bookMeta);
		if (bookTitle == null) {
			// Unexpected, because the recipes were created based on the shopkeeper's offers.
			TextHelpers.sendMessage(tradingPlayer, Messages.cannotTradeUnexpectedTrade);
			this.debugPreventedTrade("Could not determine the book title of the traded item!");
			return false;
		}

		// Get the offer for this type of item:
		BookOffer offer = shopkeeper.getOffer(bookTitle);
		if (offer == null) {
			// Unexpected, but this might happen if the trades got modified while the player was
			// trading:
			TextHelpers.sendMessage(tradingPlayer, Messages.cannotTradeUnexpectedTrade);
			this.debugPreventedTrade(
					"Could not find the offer corresponding to the trading recipe!"
			);
			return false;
		}

		// Validate the found offer:
		// The offer's price might have changed while the trading UI was open:
		int recipePrice = CurrencyInventoryUtils.getCurrencyValue(tradingRecipe.getItem1())
				+ CurrencyInventoryUtils.getCurrencyValue(tradingRecipe.getItem2());
		if (recipePrice != offer.getPrice()) {
			TextHelpers.sendMessage(tradingPlayer, Messages.cannotTradeUnexpectedTrade);
			this.debugPreventedTrade("The price of the trading recipe does not match the offer!");
			return false;
		}

		this.currentOffer = offer;

		return true;
	}

	@Override
	protected boolean finalTradePreparation(Trade trade) {
		if (!super.finalTradePreparation(trade)) return false;

		Player tradingPlayer = trade.getTradingPlayer();
		BookOffer offer = Unsafe.assertNonNull(this.currentOffer);

		// Remove a blank book from the stock containers:
		if (InventoryUtils.removeItems(this.stockContents, WRITABLE_BOOK_MATCHER, 1) != 0) {
			TextHelpers.sendMessage(tradingPlayer, Messages.cannotTradeInsufficientWritableBooks);
			this.debugPreventedTrade(
					"The shop's containers do not contain any writable (book-and-quill) items."
			);
			return false;
		}

		// Add the earnings to the earnings containers:
		// Note: We always use the configured currency items here, ignoring any modifications to the
		// "received" items during the trade event.
		int amountAfterTaxes = PlayerShopTaxUtils.getAmountAfterTaxes(offer.getPrice());
		if (CurrencyInventoryUtils.addCurrency(this.earningsContents, amountAfterTaxes) != 0) {
			TextHelpers.sendMessage(tradingPlayer, Messages.cannotTradeInsufficientStorageSpace);
			this.debugPreventedTrade("The shop's containers cannot hold the traded items.");
			return false;
		}

		return true;
	}

	@Override
	protected void onTradeOver(TradingContext tradingContext) {
		super.onTradeOver(tradingContext);

		// Reset trade related state:
		this.currentOffer = null;
	}
}
