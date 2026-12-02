package com.nisovin.shopkeepers.config.migration;

import static de.blablubbabc.commons.config.migration.ConfigMigrationHelper.*;

import de.blablubbabc.commons.config.migration.ConfigMigration;
import de.blablubbabc.commons.data.container.DataContainer;

/**
 * Migrates the config from version 6 to version 7.
 */
public class ConfigMigration7 implements ConfigMigration {

	@Override
	public void apply(DataContainer configData) {
		// Remove the file-encoding setting: We always save and load as UTF-8.
		removeSetting(configData, "file-encoding");
	}
}
