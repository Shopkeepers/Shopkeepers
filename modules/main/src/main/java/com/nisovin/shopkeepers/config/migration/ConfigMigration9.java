package com.nisovin.shopkeepers.config.migration;

import java.util.Locale;

import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.compat.Compat;
import de.blablubbabc.commons.config.migration.ConfigMigration;
import de.blablubbabc.commons.data.container.DataContainer;
import de.blablubbabc.commons.logging.Log;
import de.blablubbabc.commons.util.bukkit.NamespacedKeyUtils;
import de.blablubbabc.commons.util.bukkit.RegistryUtils;

/**
 * Migrates the config from version 8 to version 9.
 */
public class ConfigMigration9 implements ConfigMigration {

	@Override
	public void apply(DataContainer configData) {
		// Migrate sound effects inside the config from enum names to namespaced keys:
		migrateSoundEffect(configData, "trade-succeeded-sound");
		migrateSoundEffect(configData, "trade-failed-sound");
		migrateSoundEffect(configData, "trade-notification-sound");
		migrateSoundEffect(configData, "shop-owner-trade-notification-sound");
	}

	private void migrateSoundEffect(DataContainer configData, String key) {
		var data = configData.get(key);
		if (data == null) {
			// Value not found: Nothing to migrate.
			Log.info("  Setting '" + key + "': Not found. Skipping migration.");
			return;
		}

		// The old sound enum names are no valid sound keys: Read the raw sound name.
		DataContainer soundEffectData = null;
		String soundName;
		if (data instanceof String) {
			// Compact representation:
			soundName = (String) data;
		} else {
			soundEffectData = DataContainer.of(data);
			soundName = (soundEffectData != null) ? soundEffectData.getString("sound") : null;
			if (soundName == null) {
				Log.warning("  Setting '" + key + "': Failed to load sound. Skipping migration.");
				return;
			}
		}

		if (soundName.isEmpty()) {
			// Empty sound name: Nothing to migrate.
			Log.info("  Setting '" + key + "': Empty sound name. Nothing to migrate.");
			return;
		}

		if (NamespacedKeyUtils.fromString(soundName, NamespacedKey.MINECRAFT) != null) {
			Log.info("  Setting '" + key + "': Sound key found. Nothing to migrate.");
			return;
		}

		// Try to get the sound by the old enum name:
		Sound sound = this.getSoundByEnumName(soundName);
		if (sound == null) {
			// Sound not found: Skipping migration.
			Log.info("  Setting '" + key + "': Sound enum value not found. Skipping migration.");
			return;
		}

		// Migrate to sound namespaced key:
		String soundKey = RegistryUtils.getKeyOrThrow(sound).toString();
		Log.info("  Migrating setting '" + key + "' from sound name '" + soundName
				+ "' to sound key '" + soundKey + "'.");
		if (soundEffectData != null) {
			soundEffectData.set("sound", soundKey);
			configData.set(key, soundEffectData.serialize());
		} else {
			configData.set(key, soundKey);
		}
	}

	private @Nullable Sound getSoundByEnumName(String name) {
		var key = NamespacedKey.fromString(name.toLowerCase(Locale.ROOT));
		if (key != null) {
			var sound = Compat.getProvider().getRegistry(Sound.class).get(key);
			if (sound != null) {
				return sound;
			}
		}

		// Sound keys can have dots in them which were converted to _ in the enum/field names.
		// Converting the _ back to dots would be to complex, because not all _ need to be converted
		// back. We therefore check for a matching field name.
		try {
			return (Sound) Sound.class.getField(name).get(null);
		} catch (NoSuchFieldException | IllegalAccessException e) {
			return null;
		}
	}
}
