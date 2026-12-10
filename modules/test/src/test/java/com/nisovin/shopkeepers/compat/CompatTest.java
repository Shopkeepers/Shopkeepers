package com.nisovin.shopkeepers.compat;

import static org.junit.Assert.*;

import org.junit.Test;

public class CompatTest {

	@Test
	public void testFindRegisteredCompatVersions() {
		for (CompatVersion compatVersion : Compat.getCompatVersions()) {
			for (ServerVersion serverVersion : compatVersion.getSupportedServerVersions()) {
				var minecraftVersion = serverVersion.getMinecraftVersion();
				var mappingsVersion = serverVersion.getMappingsVersion();
				var variant = compatVersion.getVariant();
				var found = Compat.findCompatVersion(minecraftVersion, mappingsVersion, variant);
				assertSame("Unexpected compat version for Minecraft " + minecraftVersion
						+ " (mappings: " + mappingsVersion + ", variant: " + variant + ")",
						compatVersion,
						found
				);
			}
		}
	}

	@Test
	public void testGetMinecraftVersion() {
		// Spigot:
		assertEquals("26.4", Compat.getMinecraftVersion("26.4-R0.1-SNAPSHOT"));
		assertEquals("26.1.2", Compat.getMinecraftVersion("26.1.2-R0.1-SNAPSHOT"));
		assertEquals("1.21.11", Compat.getMinecraftVersion("1.21.11-R0.2-SNAPSHOT"));
		// Paper:
		assertEquals("26.4", Compat.getMinecraftVersion("26.4.build.53-alpha"));
		assertEquals("26.3", Compat.getMinecraftVersion("26.3.build.273-stable"));
		assertEquals("1.21.5", Compat.getMinecraftVersion("1.21.5-R0.1-SNAPSHOT"));
	}
}
