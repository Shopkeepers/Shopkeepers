package com.nisovin.shopkeepers.util.bukkit;

import java.util.UUID;

import org.checkerframework.checker.nullness.qual.Nullable;

import com.nisovin.shopkeepers.api.shopkeeper.Shopkeeper;
import com.nisovin.shopkeepers.api.user.User;
import com.nisovin.shopkeepers.tradelog.data.PlayerRecord;

import de.blablubbabc.commons.text.Text;
import de.blablubbabc.commons.text.util.TextHelpers;
import de.blablubbabc.commons.util.bukkit.TextUtils;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Shopkeepers specific text and messaging utilities.
 */
public final class SKTextUtils {

	/*
	 * PLAIN TEXT
	 */

	public static String getPlayerString(User user) {
		Validate.notNull(user, "user is null");
		return TextUtils.getPlayerString(user.getLastKnownName(), user.getUniqueId());
	}

	/*
	 * TEXT COMPONENTS
	 */

	public static Text getPlayerText(PlayerRecord playerRecord) {
		Validate.notNull(playerRecord, "playerRecord is null");
		return TextHelpers.getPlayerText(playerRecord.getName(), playerRecord.getUniqueId());
	}

	public static Text getPlayerText(User user) {
		Validate.notNull(user, "user is null");
		return TextHelpers.getPlayerText(user.getName(), user.getUniqueId());
	}

	public static Text getPlayerText(@Nullable User user, String fallback) {
		if (user != null) {
			return getPlayerText(user);
		} else {
			return TextHelpers.getPlayerText(fallback, null);
		}
	}

	public static Text getShopText(Shopkeeper shopkeeper) {
		return getShopText(Text.of(shopkeeper.getDisplayName()), shopkeeper.getUniqueId());
	}

	public static Text getShopText(Text displayName, UUID uniqueId) {
		var uniqueIdString = uniqueId.toString();
		return Text.hoverEvent(Text.of(uniqueIdString))
				.childInsertion(uniqueIdString)
				// Placeholder instead of child text: The given displayName Text is of unknown
				// origin. Adding it has child here assigns its parent which may cause issues down
				// the line (e.g. if the same Text instance is later reused). We either need to copy
				// it, or supply it as a placeholder argument.
				.childPlaceholder("displayName")
				.buildRoot()
				.setPlaceholderArguments("displayName", displayName);
	}

	private SKTextUtils() {
	}
}
