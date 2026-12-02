package com.nisovin.shopkeepers.config.migration;

import de.blablubbabc.commons.config.migration.ConfigMigration;
import de.blablubbabc.commons.config.migration.ConfigMigrationHelper;
import de.blablubbabc.commons.data.container.DataContainer;

/**
 * Migrates the config from version 9 to version 10.
 */
public class ConfigMigration10 implements ConfigMigration {

	@Override
	public void apply(DataContainer configData) {
		ConfigMigrationHelper.removeSetting(configData, "create-player-shop-with-command");
		ConfigMigrationHelper.migrateSetting(
				configData,
				"mob-behavior-tick-period",
				"entity-behavior-tick-period"
		);
		ConfigMigrationHelper.migrateSetting(
				configData,
				"silence-living-shop-entities",
				"silence-shop-entities"
		);
	}
}
