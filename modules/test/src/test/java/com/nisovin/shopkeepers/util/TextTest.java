package com.nisovin.shopkeepers.util;

import static org.junit.Assert.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.Set;
import java.util.logging.Logger;

import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.Test;

import com.nisovin.shopkeepers.lang.Messages;
import com.nisovin.shopkeepers.testutil.AbstractBukkitTest;

import de.blablubbabc.commons.text.Text;
import de.blablubbabc.commons.util.bukkit.TextUtils;
import de.blablubbabc.commons.util.java.ClassUtils;

public class TextTest extends AbstractBukkitTest {

	private static final Logger LOGGER = Logger.getLogger(TextTest.class.getCanonicalName());

	// Tests the Text parsing and backwards conversion with the actual messages of the default
	// language file
	@Test
	public void testRealMessageConversions() throws IOException {
		// Load default language file:
		Configuration config;
		String languageFilePath = Messages.getDefaultLanguageFilePath();
		InputStream languageFileResource = ClassUtils.getResource(this.getClass(), languageFilePath);
		try (Reader reader = new BufferedReader(new InputStreamReader(languageFileResource))) {
			config = YamlConfiguration.loadConfiguration(reader);
		}

		Set<String> configKeys = config.getKeys(false);
		int tested = 0;
		for (String key : configKeys) {
			Object value = config.get(key);
			if (!(value instanceof String)) continue;

			tested++;
			String formatText = (String) value;
			String colorizedText = TextUtils.colorize(formatText);
			Text text = Text.parse(formatText);
			assertEquals(
					"Format text does not match parsing input for: " + key,
					formatText, text.toFormat()
			);

			if (text.isPlainText()) {
				// Note: toPlainText is allowed to apply certain conversions (e.g. convert hex color
				// codes to Bukkit's format). But our default config is not expected to currently
				// use any features that are affected by such conversions.
				assertEquals(
						"Plain text does not match parsing input for: " + key,
						colorizedText, text.toPlainText()
				);
			}
		}
		LOGGER.info("Tested config messages: " + tested + " / " + configKeys.size()
				+ " (total config entries)");
		assertTrue("The test didn't actually test anything!", tested > 0);
	}
}
