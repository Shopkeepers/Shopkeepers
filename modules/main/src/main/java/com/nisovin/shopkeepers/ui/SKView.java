package com.nisovin.shopkeepers.ui;

import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.api.shopkeeper.Shopkeeper;
import com.nisovin.shopkeepers.shopkeeper.AbstractShopkeeper;

import de.blablubbabc.commons.ui.UIState;
import de.blablubbabc.commons.ui.View;
import de.blablubbabc.commons.ui.ViewProvider;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Base class for the {@link View}s of the Shopkeepers plugin.
 */
public abstract class SKView extends View {

	protected SKView(ViewProvider provider, Player player, UIState uiState) {
		super(provider, player, uiState);
	}

	/**
	 * Gets the {@link Shopkeeper} associated with the given {@link View}.
	 * 
	 * @param view
	 *            the view, not <code>null</code>
	 * @return the shopkeeper, or <code>null</code> if the view is not associated with any
	 *         shopkeeper
	 */
	public static @Nullable AbstractShopkeeper getShopkeeper(View view) {
		if (view.getContext().getObject() instanceof AbstractShopkeeper shopkeeper) {
			return shopkeeper;
		}

		return null;
	}

	/**
	 * Gets the {@link Shopkeeper} associated with this view.
	 * 
	 * @return the shopkeeper, or <code>null</code> if this view is not associated with any
	 *         shopkeeper
	 */
	public final @Nullable AbstractShopkeeper getShopkeeper() {
		return getShopkeeper(this);
	}

	/**
	 * Gets the {@link Shopkeeper} associated with this view.
	 * 
	 * @return the shopkeeper, not <code>null</code>
	 * @throws IllegalStateException
	 *             if there is no associated shopkeeper
	 */
	public AbstractShopkeeper getShopkeeperNonNull() {
		return Validate.State.notNull(this.getShopkeeper(), "Shopkeeper is null!");
	}
}
