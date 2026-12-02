package com.nisovin.shopkeepers.util.trading;

import java.time.Instant;
import java.util.Objects;

import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.api.events.ShopkeeperTradeEvent;
import com.nisovin.shopkeepers.api.shopkeeper.TradingRecipe;
import com.nisovin.shopkeepers.util.inventory.SKItemUtils;

import de.blablubbabc.commons.util.inventory.ItemUtils;
import de.blablubbabc.commons.util.inventory.UnmodifiableItemStack;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Represents a number of consecutive trades that involved the same player, the same shopkeeper, and
 * the same traded items.
 */
public class MergedTrades {

	private final ShopkeeperTradeEvent initialTrade;
	private final Instant timestamp = Instant.now();
	private int tradeCount = 1;

	/**
	 * Creates a new {@link MergedTrades} for the given {@link ShopkeeperTradeEvent trade} with a
	 * {@link #getTradeCount() trade count} of one.
	 * 
	 * @param initialTrade
	 *            the initial trade, not <code>null</code>
	 */
	public MergedTrades(ShopkeeperTradeEvent initialTrade) {
		Validate.notNull(initialTrade, "initialTrade is null");
		this.initialTrade = initialTrade;
	}

	/**
	 * Gets the {@link ShopkeeperTradeEvent} of the initial trade.
	 * 
	 * @return the initial trade, not <code>null</code>
	 */
	public ShopkeeperTradeEvent getInitialTrade() {
		return initialTrade;
	}

	/**
	 * Gets the timestamp of the {@link #getInitialTrade() initial trade}.
	 * 
	 * @return the timestamp of the initial trade, not <code>null</code>
	 */
	public Instant getTimestamp() {
		return timestamp;
	}

	/**
	 * Gets the result item of the trades. See {@link ShopkeeperTradeEvent#getTradingRecipe()} and
	 * {@link TradingRecipe#getResultItem()}.
	 * 
	 * @return an unmodifiable view on the result item, not <code>null</code> or empty
	 */
	public UnmodifiableItemStack getResultItem() {
		return SKItemUtils.asLibNonNull(initialTrade.getTradingRecipe().getResultItem());
	}

	/**
	 * Gets the first offered item of the trades. See
	 * {@link ShopkeeperTradeEvent#getOfferedItem1()}.
	 * 
	 * @return an unmodifiable view on the first offered item, not <code>null</code> or empty
	 */
	public UnmodifiableItemStack getOfferedItem1() {
		return SKItemUtils.asLibNonNull(initialTrade.getOfferedItem1());
	}

	/**
	 * Gets the second offered item of the trades. See
	 * {@link ShopkeeperTradeEvent#getOfferedItem2()}.
	 * 
	 * @return an unmodifiable view on the second offered item, can be <code>null</code>
	 */
	public @Nullable UnmodifiableItemStack getOfferedItem2() {
		return SKItemUtils.asLib(initialTrade.getOfferedItem2());
	}

	/**
	 * Gets the number of equivalent trades that are represented by this {@link MergedTrades}.
	 * 
	 * @return the number of trades
	 */
	public int getTradeCount() {
		return tradeCount;
	}

	/**
	 * Adds the specified number of trades to this {@link MergedTrades}.
	 * 
	 * @param tradesToAdd
	 *            the number of trades to add
	 */
	public void addTrades(int tradesToAdd) {
		Validate.isTrue(tradesToAdd > 0, "tradesToAdd has to be positive");
		tradeCount += tradesToAdd;
	}

	/**
	 * Checks if the given trade event can be merged with this {@link MergedTrades}.
	 * <p>
	 * I.e. this checks if the trades involve the same player, shopkeeper, and items.
	 * 
	 * @param tradeEvent
	 *            the trade event, not <code>null</code>
	 * @param requireSameClickEvent
	 *            <code>true</code> to only merge the trades if they were triggered by the same
	 *            click event
	 * @return <code>true</code> if the trade event can be merged
	 */
	public boolean canMerge(ShopkeeperTradeEvent tradeEvent, boolean requireSameClickEvent) {
		Validate.notNull(tradeEvent, "tradeEvent is null");
		if (initialTrade.getClickEvent() != tradeEvent.getClickEvent()) {
			if (requireSameClickEvent) {
				return false;
			}

			if (initialTrade.getPlayer() != tradeEvent.getPlayer()) {
				return false;
			}

			if (initialTrade.getShopkeeper() != tradeEvent.getShopkeeper()) {
				return false;
			}

			// Note: We do not compare the trading recipes here, because the items offered by the
			// player might be different to those of the trading recipe, and therefore also among
			// trades that use the same trading recipe.
			// Items are compared with equals instead of isSimilar to also take stack sizes into
			// account:

			var tradeResultItem = SKItemUtils.asLib(tradeEvent.getTradingRecipe().getResultItem());
			if (!Objects.equals(this.getResultItem(), tradeResultItem)) {
				return false;
			}

			var tradeOfferedItem1 = SKItemUtils.asLib(tradeEvent.getOfferedItem1());
			if (!Objects.equals(this.getOfferedItem1(), tradeOfferedItem1)) {
				return false;
			}

			var tradeOfferedItem2 = SKItemUtils.asLib(tradeEvent.getOfferedItem2());
			if (!Objects.equals(this.getOfferedItem2(), tradeOfferedItem2)) {
				return false;
			}
		} else {
			// We assume that the player, shopkeeper, and the involved items (offered items and the
			// result item) remain the same throughout the same click event (this avoids costly item
			// comparisons). However, if the selected trading recipe changed throughout the trades
			// caused by the same click event, the item stack sizes of the involved trading recipes
			// (i.e. of the offered items and the result items) might have changed. We consider
			// these to be a separate kinds of trades then.
			int resultItemAmount = this.getResultItem().getAmount();
			int tradeResultItemAmount = tradeEvent.getTradingRecipe().getResultItem().getAmount();
			if (resultItemAmount != tradeResultItemAmount) {
				return false;
			}

			int offeredItem1Amount = this.getOfferedItem1().getAmount();
			int tradeOfferedItem1Amount = tradeEvent.getOfferedItem1().getAmount();
			if (offeredItem1Amount != tradeOfferedItem1Amount) {
				return false;
			}

			int offeredItem2Amount = ItemUtils.getItemStackAmount(this.getOfferedItem2());
			var tradeOfferedItem2 = SKItemUtils.asLib(tradeEvent.getOfferedItem2());
			int tradeOfferedItem2Amount = ItemUtils.getItemStackAmount(tradeOfferedItem2);
			if (offeredItem2Amount != tradeOfferedItem2Amount) {
				return false;
			}
		}
		return true;
	}
}
