package com.nisovin.shopkeepers.ui;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.nisovin.shopkeepers.api.events.PlayerOpenUIEvent;
import com.nisovin.shopkeepers.api.events.ShopkeeperOpenUIEvent;
import com.nisovin.shopkeepers.config.Settings;
import com.nisovin.shopkeepers.shopkeeper.AbstractShopkeeper;

import de.blablubbabc.commons.ui.UIState;
import de.blablubbabc.commons.ui.View;
import de.blablubbabc.commons.ui.ViewProvider;
import de.blablubbabc.commons.ui.UISessionManager.SessionHandler;
import de.blablubbabc.commons.util.java.Validate;

public final class SKUISessionHandler implements SessionHandler {

	private final SKUIRegistry uiRegistry;

	public SKUISessionHandler(SKUIRegistry uiRegistry) {
		Validate.notNull(uiRegistry, "uiRegistry is null");
		this.uiRegistry = uiRegistry;
	}

	@Override
	public boolean canOpenUI(
			ViewProvider viewProvider,
			Player player,
			boolean silentRequest,
			UIState uiState
	) {
		// Call event:
		PlayerOpenUIEvent openUIEvent = createPlayerOpenUIEvent(
				viewProvider,
				player,
				silentRequest
		);
		Bukkit.getPluginManager().callEvent(openUIEvent);
		return !openUIEvent.isCancelled();
	}

	private PlayerOpenUIEvent createPlayerOpenUIEvent(
			ViewProvider viewProvider,
			Player player,
			boolean silentRequest
	) {
		var uiType = SKUITypeUtils.toApi(viewProvider.getUIType());
		if (viewProvider.getContext().getObject() instanceof AbstractShopkeeper shopkeeper) {
			return new ShopkeeperOpenUIEvent(
					shopkeeper,
					uiType,
					player,
					silentRequest
			);
		} else {
			return new PlayerOpenUIEvent(uiType, player, silentRequest);
		}
	}

	@Override
	public void onSessionStarted(View view) {
		uiRegistry.onSessionStarted(view);
	}

	@Override
	public void onSessionEnded(View view) {
		uiRegistry.onSessionEnded(view);
	}

	@Override
	public boolean isInventoryVerificationDisabled() {
		return Settings.disableInventoryVerification;
	}
}