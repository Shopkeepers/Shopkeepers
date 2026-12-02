package com.nisovin.shopkeepers.ui;

import com.nisovin.shopkeepers.shopkeeper.AbstractShopkeeper;

import de.blablubbabc.commons.ui.ViewProvider;

/**
 * Base class for {@link ViewProvider}s that handle one specific type of UI for a particular
 * shopkeeper.
 * <p>
 * Note: Not all view providers that handle a UI type for a particular shopkeeper do necessarily
 * inherit from this base class. Check the {@link ViewProvider#getContext()} instead.
 */
public abstract class AbstractShopkeeperViewProvider extends ViewProvider {

	protected AbstractShopkeeperViewProvider(
			SKAbstractUIType uiType,
			AbstractShopkeeper shopkeeper
	) {
		super(uiType, new ShopkeeperViewContext(shopkeeper));
	}

	@Override
	public ShopkeeperViewContext getContext() {
		return (ShopkeeperViewContext) super.getContext();
	}

	public AbstractShopkeeper getShopkeeper() {
		return this.getContext().getObject();
	}
}
