package com.nisovin.shopkeepers.ui.editor;

import com.nisovin.shopkeepers.shopkeeper.AbstractShopkeeper;
import com.nisovin.shopkeepers.ui.SKAbstractUIType;
import com.nisovin.shopkeepers.ui.ShopkeeperViewContext;

public abstract class ShopkeeperEditorViewProvider extends AbstractEditorViewProvider {

	protected ShopkeeperEditorViewProvider(
			SKAbstractUIType uiType,
			AbstractShopkeeper shopkeeper,
			TradingRecipesAdapter tradingRecipesAdapter
	) {
		super(uiType, new ShopkeeperViewContext(shopkeeper), tradingRecipesAdapter);
	}

	@Override
	public ShopkeeperViewContext getContext() {
		return (ShopkeeperViewContext) super.getContext();
	}

	public AbstractShopkeeper getShopkeeper() {
		return this.getContext().getObject();
	}
}
