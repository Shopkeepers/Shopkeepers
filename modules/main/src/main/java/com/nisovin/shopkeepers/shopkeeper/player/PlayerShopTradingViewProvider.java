package com.nisovin.shopkeepers.shopkeeper.player;

import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.api.ShopkeepersPlugin;
import com.nisovin.shopkeepers.config.Settings;
import com.nisovin.shopkeepers.lang.Messages;
import com.nisovin.shopkeepers.ui.trading.TradingViewProvider;

import de.blablubbabc.commons.text.util.TextHelpers;
import de.blablubbabc.commons.ui.UIState;
import de.blablubbabc.commons.ui.View;
import de.blablubbabc.commons.util.bukkit.PermissionUtils;
import de.blablubbabc.commons.util.java.Unsafe;

public abstract class PlayerShopTradingViewProvider extends TradingViewProvider {

	protected PlayerShopTradingViewProvider(AbstractPlayerShopkeeper shopkeeper) {
		super(shopkeeper);
	}

	@Override
	public AbstractPlayerShopkeeper getShopkeeper() {
		return (AbstractPlayerShopkeeper) super.getShopkeeper();
	}

	@Override
	public boolean canOpen(Player player, boolean silent) {
		if (!super.canOpen(player, silent)) return false;

		var shopkeeper = this.getShopkeeper();

		// A shop that is waiting to be hired cannot be traded with:
		// Interacting with such a shop opens the hiring UI instead. The check here ensures that the
		// shop can also not be traded with by other means, e.g. remotely via command. Since
		// for-hire shop's do not count towards the owner's shop limit, this ensures that the hire
		// state cannot be abused to circumvent the shop limit.
		if (shopkeeper.isForHire()) {
			if (!silent) {
				this.debugNotOpeningUI(player, "Shopkeeper is for hire.");
				TextHelpers.sendMessage(player, Messages.cannotTradeShopForHire);
			}
			return false;
		}

		// Stop opening if trading shall be prevented while a member is online:
		if (Settings.preventTradingWhileMemberIsOnline
				&& !PermissionUtils.hasPermission(player, ShopkeepersPlugin.BYPASS_PERMISSION)) {
			@Nullable Player memberPlayer = shopkeeper.getFirstOnlineMember();
			if (memberPlayer != null) {
				if (!silent) {
					this.debugNotOpeningUI(player, "Shop member is online: "
							+ Unsafe.assertNonNull(memberPlayer.getName()));
					TextHelpers.sendMessage(player, Messages.cannotTradeWhileMemberOnline,
							"member", Unsafe.assertNonNull(memberPlayer.getName())
					);
				}
				return false;
			}
		}

		return true;
	}

	@Override
	protected @Nullable View createView(Player player, UIState uiState) {
		return new PlayerShopTradingView(this, player, uiState);
	}
}
