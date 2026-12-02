package com.nisovin.shopkeepers.config.migration;

import java.util.Arrays;

import de.blablubbabc.commons.config.migration.ConfigMigrator;

public class SKConfigMigrator extends ConfigMigrator {

	public static final SKConfigMigrator INSTANCE = new SKConfigMigrator();

	private SKConfigMigrator() {
		// Ordered migrations:
		super(Arrays.asList(
				new ConfigMigration1(),
				new ConfigMigration2(),
				new ConfigMigration3(),
				new ConfigMigration4(),
				new ConfigMigration5(),
				new ConfigMigration6(),
				new ConfigMigration7(),
				new ConfigMigration8(),
				new ConfigMigration9(),
				new ConfigMigration10(),
				new ConfigMigration11(),
				new ConfigMigration12()
		));
	}
}
