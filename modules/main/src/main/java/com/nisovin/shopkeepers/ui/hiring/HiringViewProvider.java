package com.nisovin.shopkeepers.ui.hiring;

import org.bukkit.entity.Player;

import com.nisovin.shopkeepers.api.ShopkeepersPlugin;
import com.nisovin.shopkeepers.lang.Messages;
import com.nisovin.shopkeepers.shopkeeper.AbstractShopkeeper;
import com.nisovin.shopkeepers.ui.AbstractShopkeeperViewProvider;
import com.nisovin.shopkeepers.ui.SKAbstractUIType;

import de.blablubbabc.commons.text.util.TextHelpers;
import de.blablubbabc.commons.util.bukkit.PermissionUtils;
import de.blablubbabc.commons.util.java.Validate;

public abstract class HiringViewProvider extends AbstractShopkeeperViewProvider {

	protected HiringViewProvider(SKAbstractUIType uiType, AbstractShopkeeper shopkeeper) {
		super(uiType, shopkeeper);
	}

	@Override
	public boolean canAccess(Player player, boolean silent) {
		Validate.notNull(player, "player is null");
		// Check for hire permission:
		if (!PermissionUtils.hasPermission(player, ShopkeepersPlugin.HIRE_PERMISSION)) {
			if (!silent) {
				this.debugNotOpeningUI(player, "Player is missing the hire permission.");
				TextHelpers.sendMessage(player, Messages.missingHirePerm);
			}
			return false;
		}
		return true;
	}

	@Override
	public boolean canOpen(Player player, boolean silent) {
		Validate.notNull(player, "player is null");
		if (!super.canOpen(player, silent)) return false;

		AbstractShopkeeper shopkeeper = this.getShopkeeper();

		if (!shopkeeper.isOpen()) {
			if (!silent) {
				this.debugNotOpeningUI(player, "Shopkeeper is closed.");
				TextHelpers.sendMessage(player, Messages.shopCurrentlyClosed);
			}
			return false;
		}

		return true;
	}
}
