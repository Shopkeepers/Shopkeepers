package com.nisovin.shopkeepers.blacommons;

import org.bukkit.plugin.Plugin;

import com.nisovin.shopkeepers.config.values.ItemDataValue;
import com.nisovin.shopkeepers.debug.SKDebugOptions;
import com.nisovin.shopkeepers.util.inventory.ItemData;

import de.blablubbabc.commons.bootstrap.BlaCommons;
import de.blablubbabc.commons.commands.bootstrap.CommandsModule;
import de.blablubbabc.commons.config.bootstrap.ConfigModule;
import de.blablubbabc.commons.config.value.DefaultValueTypes;
import de.blablubbabc.commons.data.bootstrap.DataModule;
import de.blablubbabc.commons.debug.DebugOptions;
import de.blablubbabc.commons.input.bootstrap.InputModule;
import de.blablubbabc.commons.text.bootstrap.TextModule;
import de.blablubbabc.commons.ui.bootstrap.UIModule;

/**
 * Helper logic related to setting up the BlaCommons library for Shopkeepers.
 */
public class SKBlaCommons {

	/**
	 * Sets up the BlaCommons library.
	 * <p>
	 * Call this early during {@code onLoad}.
	 * 
	 * @param plugin
	 *            the plugin, not <code>null</code>
	 */
	public static void setupOnLoad(Plugin plugin) {
		BlaCommons.onLoad(
				plugin,
				new SKBlaCommonsCompatProvider(),
				TextModule.INSTANCE,
				DataModule.INSTANCE,
				ConfigModule.INSTANCE,
				CommandsModule.INSTANCE,
				UIModule.INSTANCE,
				InputModule.INSTANCE
		);
		DebugOptions.addAll(SKDebugOptions.getAll());
		DefaultValueTypes.register(ItemData.class, ItemDataValue.INSTANCE);
	}

	private SKBlaCommons() {
	}
}
