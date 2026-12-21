package com.nisovin.shopkeepers.compat;

import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.logging.Log;
import de.blablubbabc.commons.util.bukkit.ServerUtils;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Provides access to the {@link CompatProvider} implementation.
 */
public final class Compat {

	private static final Map<String, CompatVersion> COMPAT_VERSIONS = new LinkedHashMap<>();

	private static void register(CompatVersion version) {
		var compatVersion = version.getCompatVersion();
		if (COMPAT_VERSIONS.containsKey(compatVersion)) {
			throw new IllegalArgumentException("CompatVersion '" + compatVersion
					+ "' is already registered!");
		}

		COMPAT_VERSIONS.put(compatVersion, version);
	}

	// We have to update and rebuild our compat code whenever the mappings changed.
	// Changes to the mappings version do not necessarily align with a bump of the CraftBukkit
	// version. If the mappings changed without a bump of the CraftBukkit version, we only support
	// the latest mappings version: Our modules can only depend on specific CraftBukkit versions,
	// and building different build versions of CraftBukkit that share the same artifact version
	// overwrite each other inside the Maven repository. Also, we want to limit the number of
	// CraftBukkit versions we depend on and build.
	// Although they look similar, our compat versions do not necessarily match CraftBukkit's
	// 'Minecraft Version': Our revision number (behind the 'R') is incremented for every new compat
	// module for a specific major Minecraft version, which usually aligns with mappings updates for
	// new minor Minecraft updates, whereas CraftBukkit may increment its 'Minecraft Version' less
	// frequently. Also, our compat version may include additional tags, such as whether the module
	// is paper-specific.
	// Note: On Paper, since 1.21.6, the mappings version is no longer supported and we use the
	// Minecraft version instead.
	// Note: On Spigot, since 26.1, the mappings version no longer changes between Minecraft
	// versions. We therefore match both the Minecraft version and the mappings version.
	static {
		// Registered in the order from latest to oldest.
		// 26.4.1: Supersedes 26.4 (uses the same compat module).
		// 26.4: The Spigot mappings version has not changed, and the source code of the 26.3 compat
		// modules compiles unchanged. But LookControl changed from a class to an interface, so the
		// compiled 26.3 modules are not binary compatible with 26.4 and cannot be reused.
		register(new CompatVersion("26_4_R1_paper", Arrays.asList(
				new ServerVersion("26.4.1", "26.4.1"),
				new ServerVersion("26.4", "26.4")
		)));
		register(new CompatVersion("26_4_R1", Arrays.asList(
				new ServerVersion("26.4.1", "e8ece90188c951d866bd2fffc52c803e"),
				new ServerVersion("26.4", "e8ece90188c951d866bd2fffc52c803e")
		)));
		// 26.3: The Spigot mappings version has not changed.
		register(new CompatVersion("26_3_R1_paper", "26.3", "26.3"));
		register(new CompatVersion("26_3_R1", "26.3", "e8ece90188c951d866bd2fffc52c803e"));
		// 26.2: The Spigot mappings version has not changed. New compat module for SulfurCube
		// functionality.
		register(new CompatVersion("26_2_R1_paper", "26.2", "26.2"));
		register(new CompatVersion("26_2_R1", "26.2", "e8ece90188c951d866bd2fffc52c803e"));
		register(new CompatVersion("26_1_R1_paper", "26.1.2", "26.1.2"));
		register(new CompatVersion("26_1_R1", "26.1.2", "e8ece90188c951d866bd2fffc52c803e"));
		// 26.1 and 26.1.1: Not supported. Superseded by 26.1.2.
		register(new CompatVersion("1_21_R9_paper", "1.21.11", "1.21.11"));
		register(new CompatVersion("1_21_R9", "1.21.11", "e3cd927e07e6ff434793a0474c51b2b9"));
		// 1.21.9: Not supported. Superseded by 1.21.10.
		register(new CompatVersion("1_21_R8_paper", "1.21.10", "1.21.10"));
		register(new CompatVersion("1_21_R8", "1.21.10", "614efe5192cd0510bc2ddc5feefa155d"));
		// 1.21.8: Mappings version has not changed. We can reuse the 1.21.7 compat modules.
		register(new CompatVersion("1_21_R7_paper", Arrays.asList(
				new ServerVersion("1.21.8", "1.21.8"),
				new ServerVersion("1.21.7", "1.21.7")
		)));
		register(new CompatVersion("1_21_R7", Arrays.asList(
				new ServerVersion("1.21.8", "98b42190c84edaa346fd96106ee35d6f"),
				new ServerVersion("1.21.7", "98b42190c84edaa346fd96106ee35d6f")
		)));
		register(new CompatVersion("1_21_R6_paper", "1.21.6", "1.21.6"));
		register(new CompatVersion("1_21_R6", "1.21.6", "164f8e872cb3dff744982fca079642b2"));
		register(new CompatVersion("1_21_R5_paper", "1.21.5", "7ecad754373a5fbc43d381d7450c53a5"));
		register(new CompatVersion("1_21_R5", "1.21.5", "7ecad754373a5fbc43d381d7450c53a5"));
		register(new CompatVersion(
				FallbackCompatProvider.VERSION_ID,
				FallbackCompatProvider.VERSION_ID,
				FallbackCompatProvider.VERSION_ID
		));
	}

	public static @Nullable CompatVersion getCompatVersion(String compatVersion) {
		return COMPAT_VERSIONS.get(compatVersion); // Null if not found
	}

	// Only for tests.
	static Collection<CompatVersion> getCompatVersions() {
		return Collections.unmodifiableCollection(COMPAT_VERSIONS.values());
	}

	// Both Spigot (e.g. "26.4-R0.1-SNAPSHOT") and Paper (e.g. "26.4.build.53-alpha", previously
	// "1.21.5-R0.1-SNAPSHOT") start their Bukkit version with the Minecraft version.
	private static final Pattern MINECRAFT_VERSION_PATTERN = Pattern.compile("^\\d+(?:\\.\\d+)*");

	/**
	 * Gets the Minecraft version from the given Bukkit version.
	 * 
	 * @param bukkitVersion
	 *            the Bukkit version, as returned by {@link Bukkit#getBukkitVersion()}
	 * @return the Minecraft version, or the given Bukkit version if it does not start with a
	 *         Minecraft version
	 */
	static String getMinecraftVersion(String bukkitVersion) {
		var matcher = MINECRAFT_VERSION_PATTERN.matcher(bukkitVersion);
		return matcher.find() ? matcher.group() : bukkitVersion;
	}

	/**
	 * Searches for a matching {@link CompatVersion}.
	 * 
	 * @param minecraftVersion
	 *            the Minecraft version
	 * @param mappingsVersion
	 *            the mappings version
	 * @param variant
	 *            the variant, or an empty String
	 * @return the matched {@link CompatVersion}, or <code>null</code> if not suited
	 *         {@link CompatVersion} is found
	 */
	static @Nullable CompatVersion findCompatVersion(
			String minecraftVersion,
			String mappingsVersion,
			String variant
	) {
		var serverVersion = new ServerVersion(minecraftVersion, mappingsVersion);
		var compatVersion = COMPAT_VERSIONS.values().stream()
				.filter(x -> x.getVariant().equals(variant)
						&& x.getSupportedServerVersions().contains(serverVersion))
				.findFirst()
				.orElse(null);
		if (compatVersion == null && !variant.isEmpty()) {
			// Check again but also match compat versions without any variant:
			// This allows us to reuse the older compatible compat version implementations for Paper
			// servers without having to copy them.
			compatVersion = COMPAT_VERSIONS.values().stream()
					.filter(x -> !x.hasVariant()
							&& x.getSupportedServerVersions().contains(serverVersion))
					.findFirst()
					.orElse(null);
		}
		return compatVersion;
	}

	// ----

	private static @Nullable CompatProvider provider;

	public static boolean hasProvider() {
		return (provider != null);
	}

	public static CompatProvider getProvider() {
		return Validate.State.notNull(provider, "Compat provider is not set up!");
	}

	// Returns true if the compat or fallback provider has been successfully set up.
	public static boolean load(Plugin plugin) {
		if (provider != null) {
			throw new IllegalStateException("Provider already loaded!");
		}

		if (isForceFallback(plugin)) {
			Log.warning("Force fallback: Shopkeepers is trying to run in 'fallback mode'.");
		} else {
			var minecraftVersion = getMinecraftVersion(Bukkit.getBukkitVersion());
			var mappingsVersion = ServerUtils.getMappingsVersion();
			var variant = ServerUtils.isPaper() ? CompatVersion.VARIANT_PAPER : "";

			var compatVersion = findCompatVersion(minecraftVersion, mappingsVersion, variant);
			if (compatVersion != null) {
				String compatVersionString = compatVersion.getCompatVersion();
				try {
					Class<?> clazz = Class.forName(
							"com.nisovin.shopkeepers.compat.v" + compatVersionString + ".CompatProviderImpl"
					);
					provider = (CompatProvider) clazz.getConstructor().newInstance();
					Log.info("Compatibility provider loaded: " + compatVersionString);
					return true; // Success
				} catch (Exception e) {
					Log.severe("Failed to load compatibility provider for version '"
							+ compatVersionString + "'!", e);
					// Continue with fallback.
				}
			}

			// Incompatible server version detected:
			Log.warning("Incompatible server version: " + Bukkit.getBukkitVersion() + " (Minecraft: "
					+ minecraftVersion + ", mappings: " + mappingsVersion + ", variant: "
					+ (variant.isEmpty() ? "default" : variant) + ")");
			Log.warning("Shopkeepers is trying to run in 'fallback mode'.");
			Log.info("Check for updates at: " + plugin.getDescription().getWebsite());
		}

		try {
			provider = new FallbackCompatProvider();
			return true; // Success
		} catch (Exception e) {
			Log.severe("Failed to enable 'fallback mode'!", e);
		}
		return false;
	}

	private static boolean isForceFallback(Plugin plugin) {
		var pluginDataFolder = plugin.getDataFolder().toPath();
		var forceFallbackFile = pluginDataFolder.resolve(".force-fallback");
		return Files.exists(forceFallbackFile);
	}
}
