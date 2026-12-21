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
}
